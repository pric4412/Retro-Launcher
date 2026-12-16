# Retro Launcher

Écran d'accueil Android au style des téléphones à touches des années 2000, avec à terme une commande vocale hors ligne pour ouvrir les applis et les menus. Testé sur Galaxy S25.

## État (v0.2.0)

- Écran LCD en haut, clavier de téléphone dessiné en bas (touches contextuelles, appel, raccrocher, pavé directionnel, 0-9, * et #), avec vibration
- Accueil : date, heure, batterie
- « Aller à » : Internet, Appareil photo, Snake (bientôt), Personnaliser (3 thèmes LCD), Quitter le launcher
- « Menu » : grille d'icônes de toutes les applis, navigation au pavé
- Recherche T9 : taper des chiffres filtre les applis ; touche verte = ouvrir, ou composer le numéro si aucune appli
- Retour : remonte d'un niveau, ne quitte jamais l'accueil

## Installer sur le téléphone

1. Télécharger `retro-launcher.apk` depuis la release **latest** du dépôt.
2. Toucher le fichier pour l'installer. Sur Samsung, il faudra peut-être désactiver temporairement Auto Blocker (Paramètres > Sécurité et confidentialité > Auto Blocker), puis le réactiver.
3. Appuyer sur la touche Accueil et choisir **Retro Launcher**.

Plan B : `adb install -r retro-launcher.apk` (débogage sans fil + Termux).

## Revenir à l'écran Samsung

Paramètres > Applications > Choisir les applications par défaut > Écran d'accueil > One UI Home.
Ou désinstaller : `adb uninstall fr.retrolauncher.app`.

## Compiler

La compilation se fait automatiquement sur GitHub Actions à chaque push sur `main` (tests unitaires, puis APK, puis release `latest`).

En local (Android SDK et JDK 17 requis) :

```bash
gradle testDebugUnitTest   # tests
gradle assembleDebug       # APK dans app/build/outputs/apk/debug/
```

## Feuille de route

1. Squelette, CI, release automatique (fait)
2. Écran rétro complet : clavier, menus, grille, T9 (fait)
3. Menus, raccourcis réglages, lampe torche
4. Recherche T9
5. Commande vocale v1 (reconnaissance Android)
6. Snake
7. Commande vocale v2 (Vosk, hors ligne)
