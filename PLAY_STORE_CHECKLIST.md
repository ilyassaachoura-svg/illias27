# Illias 27 Launcher — Guide de publication Google Play

## 1. Ce qui est déjà inclus dans ce projet
- **Identité originale** : `Illias 27` (`com.illias27.launcher`), thème **Effet Cristal**, icône adaptative `I27`, **Pilule Live** (aucune marque ni copie d'Apple).
- **Vrai Launcher Android (Kotlin + Jetpack Compose)** :
  - Détecte et lance les **vraies applications installées** sur le téléphone (déclaration `<queries>` compatible Google Play au lieu de `QUERY_ALL_PACKAGES`).
  - **Grande horloge verticale** réglable (80 % à 135 %) + date en français.
  - **Barre de recherche** instantanée parmi tes applis.
  - **Dock personnalisable** (appui long sur une appli pour l'épingler / la retirer ou ouvrir ses infos).
  - **Centre de contrôle natif** : accès direct Wi-Fi, **Données mobiles (5G)**, Bluetooth, Mode avion, Luminosité, **Lampe torche réelle** (`CameraManager`), choix des 4 thèmes (Aurore, Océan, Solaire, Nuit) et taille de l'horloge.
  - **Centre de notifications natif** (`NotificationListenerService`, activé uniquement sur choix de l'utilisateur) : lire, ouvrir, supprimer une alerte ou tout effacer.
  - **Aucune collecte de données** et aucun accès Internet requis.

## 2. Compiler l'APK / AAB signé
Ouvre le dossier `illias-27-launcher` dans **Android Studio** (JDK 17, Android SDK 35) :
1. Laisse Gradle synchroniser les dépendances.
2. Teste sur un émulateur ou téléphone Android (`Run`).
3. Pour Google Play : **Build > Generate Signed App Bundle / APK > Android App Bundle (`.aab`)**.
4. Crée et **sauvegarde précieusement** ton keystore (`.jks`) et ses mots de passe.

## 3. Checklist Google Play Console
- [ ] **Compte développeur Google Play** (25 $ en paiement unique) + vérification d'identité.
- [ ] **Politique de confidentialité** hébergée en HTTPS (expliquant que l'accès aux notifications est local uniquement, sans serveur ni partage).
- [ ] **Formulaire Sécurité des données** : cocher qu'aucune donnée personnelle n'est collectée ni partagée.
- [ ] **Visuels originaux** : icône 512×512 PNG, bannière 1024×500 PNG et 4 à 8 captures d'écran téléphone.
- [ ] **Monétisation** : choisir soit un **prix d'achat unique**, soit gratuit + **Google Play Billing** (version Pro pour thèmes/widgets supplémentaires).
- [ ] **Nom & description** : ne mentionner ni « iOS » ni « Apple » ni « Dynamic Island » dans le titre ou la fiche Store.

## 4. Compiler SANS ordinateur (GitHub Actions gratuit)
Ce projet inclut `.github/workflows/build.yml` pour générer automatiquement l'APK et l'AAB sur les serveurs de GitHub :
1. Crée un compte et un nouveau dépôt gratuit sur [github.com](https://github.com) depuis ton téléphone.
2. Envoie tous les fichiers du dossier `Documents/Illias27Launcher` (en incluant bien le dossier caché `.github/workflows/build.yml`).
3. Va dans l'onglet **Actions** de ton dépôt : le build **Build Illias 27 Launcher** démarre automatiquement (ou clique sur **Run workflow**).
4. Une fois terminé, télécharge **illias-27-debug-apk** (décompresse le ZIP pour obtenir le `.apk`) — tu pourras l'installer directement sur ton téléphone.
5. **illias-27-release-aab** te donne le bundle à signer avant l'envoi sur Google Play Console.
