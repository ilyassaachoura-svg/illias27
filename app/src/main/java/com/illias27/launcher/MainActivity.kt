package com.illias27.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.illias27.launcher.data.AppEntry
import com.illias27.launcher.data.LauncherRepository
import com.illias27.launcher.data.NetworkStatus
import com.illias27.launcher.data.PreferencesRepository
import com.illias27.launcher.service.IlliasNotificationService
import com.illias27.launcher.ui.ControlCenterSheet
import com.illias27.launcher.ui.HomeScreen
import com.illias27.launcher.ui.NotificationCenterSheet
import com.illias27.launcher.ui.theme.Illias27Theme
import com.illias27.launcher.ui.theme.themeById
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repo: LauncherRepository
    private lateinit var prefsRepo: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repo = LauncherRepository(this)
        prefsRepo = PreferencesRepository(this)

        setContent {
            Illias27Theme {
                val scope = rememberCoroutineScope()
                val prefs by prefsRepo.preferencesFlow.collectAsState(
                    initial = com.illias27.launcher.data.IlliasPreferences()
                )
                val notifications by IlliasNotificationService.notifications.collectAsState()

                var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
                var networkStatus by remember { mutableStateOf(NetworkStatus()) }
                var hasNotifPermission by remember { mutableStateOf(repo.isNotificationAccessGranted()) }
                var showControlCenter by remember { mutableStateOf(false) }
                var showNotificationCenter by remember { mutableStateOf(false) }
                var torchEnabled by remember { mutableStateOf(false) }
                var selectedAppForOptions by remember { mutableStateOf<AppEntry?>(null) }

                fun refreshSystem() {
                    networkStatus = repo.readNetworkStatus()
                    hasNotifPermission = repo.isNotificationAccessGranted()
                }

                LaunchedEffect(Unit) {
                    apps = repo.loadInstalledApps()
                    refreshSystem()
                }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    refreshSystem()
                    scope.launch {
                        apps = repo.loadInstalledApps()
                    }
                }

                val dockApps = remember(apps, prefs.dockPackages) {
                    val pinned = prefs.dockPackages.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
                    if (pinned.isNotEmpty()) pinned else apps.take(4)
                }

                HomeScreen(
                    theme = themeById(prefs.themeId),
                    apps = apps,
                    dockApps = dockApps,
                    networkStatus = networkStatus,
                    notificationCount = notifications.size,
                    clockScale = prefs.clockScale,
                    onLaunchApp = { repo.launchApp(it) },
                    onAppLongPress = { selectedAppForOptions = it },
                    onOpenNotifications = {
                        refreshSystem()
                        showNotificationCenter = true
                    },
                    onOpenControlCenter = {
                        refreshSystem()
                        showControlCenter = true
                    }
                )

                if (showControlCenter) {
                    ControlCenterSheet(
                        activeThemeId = prefs.themeId,
                        networkStatus = networkStatus,
                        torchEnabled = torchEnabled,
                        clockScale = prefs.clockScale,
                        onDismiss = { showControlCenter = false },
                        onToggleTorch = {
                            val next = !torchEnabled
                            if (repo.setTorchEnabled(next)) torchEnabled = next
                        },
                        onOpenInternet = { repo.openInternetPanel() },
                        onOpenMobileData = { repo.openMobileDataSettings() },
                        onOpenBluetooth = { repo.openBluetoothSettings() },
                        onOpenAirplane = { repo.openAirplaneSettings() },
                        onOpenDisplay = { repo.openDisplaySettings() },
                        onSelectTheme = { id -> scope.launch { prefsRepo.setTheme(id) } },
                        onChangeClockScale = { scale -> scope.launch { prefsRepo.setClockScale(scale) } }
                    )
                }

                if (showNotificationCenter) {
                    NotificationCenterSheet(
                        hasPermission = hasNotifPermission,
                        notifications = notifications,
                        onDismiss = { showNotificationCenter = false },
                        onRequestPermission = { repo.openNotificationAccessSettings() },
                        onOpenNotification = { notif ->
                            runCatching { notif.contentIntent?.send() }
                                .onFailure { repo.launchApp(notif.packageName) }
                            showNotificationCenter = false
                        },
                        onDismissNotification = { key -> IlliasNotificationService.dismiss(key) },
                        onClearAll = { IlliasNotificationService.clearAll() }
                    )
                }

                selectedAppForOptions?.let { app ->
                    val inDock = prefs.dockPackages.contains(app.packageName)
                    AlertDialog(
                        onDismissRequest = { selectedAppForOptions = null },
                        title = { Text(app.label) },
                        text = { Text("Que veux-tu faire avec cette application ?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    scope.launch { prefsRepo.toggleDockPackage(app.packageName) }
                                    selectedAppForOptions = null
                                }
                            ) {
                                Text(if (inDock) "Retirer du dock" else "Ajouter au dock")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    repo.openAppInfo(app.packageName)
                                    selectedAppForOptions = null
                                }
                            ) {
                                Text("Infos appli")
                            }
                        }
                    )
                }
            }
        }
    }
}
