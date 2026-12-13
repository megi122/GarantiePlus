# GarantiePlus Android

Prototype natif Android en Java, thème noir et or.

## Fonctionnalités présentes
- Ajout d'un achat : produit, vendeur, prix, date, durée de garantie.
- Calcul indicatif de la date de fin de garantie.
- Liste des achats et suppression.
- Données enregistrées localement sur le téléphone.

## Compiler l'APK avec GitHub Actions
1. Ouvrir l'onglet **Actions** du dépôt.
2. Choisir **Build GarantiePlus APK** puis **Run workflow**.
3. À la fin, ouvrir l'exécution réussie et télécharger l'artifact **GarantiePlus-debug-apk**.
4. Décompresser l'archive téléchargée et installer `app-debug.apk` sur Android.

Cette version est un prototype. Elle n'inclut pas encore OCR réel, sauvegarde cloud, comptes, notifications ni paiements.
