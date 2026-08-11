# KRYPTON X — Application Android native

Application personnelle : Dashboard, Dev (snippets), Réseau (ping/DNS/CIDR natifs),
Moto (entretien + rappels), Clients (maintenance informatique), Vault (notes PIN).

Stack : Kotlin + Jetpack Compose + Room + Navigation Compose. minSdk 26 (Android 8+).

## 🚀 Obtenir le .apk SANS Android Studio ni câble USB (recommandé)

Ce projet contient un fichier `.github/workflows/build-apk.yml` qui compile
automatiquement l'APK sur les serveurs de GitHub (gratuit). Tout se fait depuis
un navigateur — même depuis ton téléphone.

1. Va sur https://github.com et crée un compte gratuit si tu n'en as pas.
2. Clique sur **"New repository"**, donne-lui un nom (ex: `krypton-x`), laisse-le
   en **Public** (ou Private, peu importe), ne coche aucune case d'initialisation,
   puis **"Create repository"**.
3. Sur la page du repo vide, clique **"uploading an existing file"**
   (ou `Add file > Upload files`).
4. Ouvre le dossier `KryptonX` décompressé sur ton PC, **sélectionne tout son
   contenu** (tous les fichiers ET dossiers, y compris le dossier caché
   `.github`) et glisse-dépose dans la zone d'upload de GitHub.
   → Si `.github` n'apparaît pas dans ton explorateur de fichiers, active
   l'affichage des fichiers cachés (Windows : `Affichage > Éléments masqués`).
5. Clique **"Commit changes"** en bas de page.
6. Va dans l'onglet **"Actions"** du repo. Le build démarre automatiquement
   (sinon clique sur le workflow puis **"Run workflow"**).
7. Attends 8 à 15 minutes (la première fois, GitHub télécharge le SDK Android).
   Un ✅ vert apparaît quand c'est fini.
8. Clique sur le run terminé → descends jusqu'à **"Artifacts"** → télécharge
   `krypton-x-apk.zip`. Il contient `app-debug.apk`.
9. Transfère ce fichier sur ton téléphone : Google Drive, Telegram (message à
   toi-même), email, ou directement en ouvrant github.com depuis Chrome sur
   ton téléphone et en téléchargeant l'artifact de là — aucun câble requis.
10. Ouvre `app-debug.apk` sur ton téléphone, autorise "Installer des sources
    inconnues" si demandé, et installe.

## Alternative : compiler avec Android Studio (si tu changes d'avis)

1. Installe **Android Studio** : https://developer.android.com/studio
2. `File > Open` → sélectionne le dossier `KryptonX`
3. Laisse Android Studio synchroniser le projet
4. `Build > Build Bundle(s) / APK(s) > Build APK(s)`
5. Le fichier apparaît dans `app/build/outputs/apk/debug/app-debug.apk`

## Notes importantes

- **Vault** : protection par PIN + obfuscation locale, pas un vrai chiffrement
  cryptographique. Ne stocke pas d'informations ultra-sensibles dedans.
- **Réseau** : le ping utilise `InetAddress.isReachable()` avec un repli HTTP HEAD
  si l'ICMP est bloqué (fréquent sur réseaux mobiles) — normal si les résultats varient.
- Les données sont stockées localement dans une base Room (SQLite) sur l'appareil,
  pas de synchronisation cloud pour l'instant.
- Icône de lancement minimaliste (vecteur) — remplace `ic_launcher_foreground.xml`
  par ton propre logo si tu veux personnaliser.

## Prochaines étapes possibles
- Chiffrement réel du Vault (EncryptedSharedPreferences / Tink)
- Export PDF des factures clients
- Widget écran d'accueil pour le prochain entretien moto
- Synchronisation optionnelle via un backend (Supabase, Firebase, ou API perso)
