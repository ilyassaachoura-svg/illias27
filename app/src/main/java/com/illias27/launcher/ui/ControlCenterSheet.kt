package com.illias27.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illias27.launcher.data.NetworkStatus
import com.illias27.launcher.ui.theme.CristalThemes
import com.illias27.launcher.ui.theme.GlassDarkSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlCenterSheet(
    activeThemeId: String,
    networkStatus: NetworkStatus,
    torchEnabled: Boolean,
    clockScale: Float,
    onDismiss: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenInternet: () -> Unit,
    onOpenMobileData: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenDisplay: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onChangeClockScale: (Float) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B1220),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Centre de contrôle — Illias 27",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // Real Android Quick Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    active = networkStatus.wifiConnected,
                    activeColor = Color(0xFF0EA5E9),
                    onClick = onOpenInternet,
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.SignalCellular4Bar,
                    label = "5G",
                    active = networkStatus.cellularConnected && !networkStatus.airplaneMode,
                    activeColor = Color(0xFF10B981),
                    onClick = onOpenMobileData,
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Bluetooth,
                    label = "BT",
                    active = true,
                    activeColor = Color(0xFF3B82F6),
                    onClick = onOpenBluetooth,
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.AirplanemodeActive,
                    label = "Avion",
                    active = networkStatus.airplaneMode,
                    activeColor = Color(0xFFF59E0B),
                    onClick = onOpenAirplane,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = if (torchEnabled) "Torche ON" else "Torche",
                    active = torchEnabled,
                    activeColor = Color(0xFFFBBF24),
                    onClick = onToggleTorch,
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Brightness6,
                    label = "Luminosité",
                    active = false,
                    activeColor = Color(0xFF38BDF8),
                    onClick = onOpenDisplay,
                    modifier = Modifier.weight(1f)
                )
            }

            // Clock Size Slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Taille de l’horloge", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("${(clockScale * 100).toInt()}%", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                }
                Slider(
                    value = clockScale,
                    onValueChange = onChangeClockScale,
                    valueRange = 0.8f..1.35f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color(0xFF38BDF8)
                    )
                )
            }

            // Wallpaper Theme Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Thème Effet Cristal", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.8f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CristalThemes.forEach { spec ->
                        val selected = spec.id == activeThemeId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(spec.backgroundBrush)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) spec.accent else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectTheme(spec.id) },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Text(
                                text = spec.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) activeColor.copy(alpha = 0.90f) else GlassDarkSurface)
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (active) 0.22f else 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}
