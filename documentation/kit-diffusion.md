# Kit de diffusion

Textes prêts à adapter. Rien n'a été envoyé ni publié. Ton sobre, faits vérifiables dans le dépôt. Voir le [plan](plan-notoriete.md).

## Faits vérifiables

- Android (iOS en préparation, App Store pas encore ouvert) ; gratuit, sans publicité ; licence MPL-2.0 ; code : <https://github.com/Pilmil-Studio/lunaison>.
- Aucune permission Internet dans le manifeste Android (`app/src/main/AndroidManifest.xml`), aucun traceur, aucun compte. Les données restent sur l'appareil.
- Six langues : français, anglais, allemand, espagnol, polonais, ukrainien.
- Sur Android : sauvegarde chiffrée `.pilmil` (AES-256-GCM), import depuis Period Calendar, CSV, Health Connect et Clue (expérimental), toujours avec aperçu et confirmation.
- Rapport de consultation en PDF ; guides sourcés ([références](https://lunaison.pilmil.org/references.html)).
- Pas un dispositif médical : ne diagnostique ni ne traite. L'estimation de la fenêtre fertile est désactivée par défaut, jamais proposée aux moins de 18 ans, et ne remplace pas la contraception.
- Contact : contact@pilmil.org. Site : <https://lunaison.pilmil.org/>.
- Visuels : `docs/marketing/out/{fr,en}/`, icône `fastlane/metadata/android/fr-FR/images/icon.png`, vidéo site `docs/video/lunaison-presentation.mp4`, scripts réseaux courts `docs/marketing/scripts-videos-social.md`.

## Texte court (une ligne, 140 caractères)

fr : Lunaison, suivi du cycle gratuit à code ouvert (open source) : sans compte, sans Internet, vos données restent sur votre téléphone.

en: Lunaison is a free, open source period tracker with no account and no Internet permission. Your data stays on your phone.

## Texte moyen (annuaires)

fr : Lunaison permet de noter ses règles, symptômes et humeurs, d'estimer la date des prochaines règles avec une fourchette, et de lire des fiches sourcées sur chaque étape du cycle. L'appli n'a pas accès à Internet, pas de compte et pas de suivi ; son code est ouvert (open source, licence MPL-2.0). Elle produit un bilan PDF d'une page à montrer en consultation et sauvegarde ses données dans un fichier protégé par mot de passe que la personne garde. Disponible en six langues.

en: Lunaison lets you log periods, symptoms and mood, estimate your next period with a range, and read referenced guides on each phase. The app has no Internet permission, no account and no trackers; it is open source (MPL-2.0). It generates a one-page PDF report for medical appointments and backs up to an encrypted file you keep. Six languages.

## Message pour un forum technique (Show HN, r/privacy)

Titre : Show HN: Lunaison, an open source period tracker with no Internet permission

Corps : We built a cycle tracker where the privacy claim is checkable: the Android manifest declares no INTERNET permission, there is no account, and the source is MPL-2.0. Backups are an encrypted file the user stores themselves. Predictions are local and show a range, not a single date. Limits: estimates are statistical and the fertile window is off by default. We would value feedback on the threat model and on the backup format. Code and docs: https://github.com/Pilmil-Studio/lunaison

## Message pour un professionnel de santé

Objet : Un rapport de cycle d'une page, issu d'une appli sans collecte de données

Bonjour, Lunaison est une appli libre de suivi du cycle qui produit, à la demande de la personne, un rapport d'une page : durée et régularité des derniers cycles, durée des saignements, jours de douleur, symptômes récurrents. Les plages de référence sont citées (FIGO, ACOG). Aucune donnée ne quitte le téléphone ; vous ne recevez que ce que la personne vous montre. Je cherche des retours de praticiens sur la lisibilité et l'utilité du rapport. Exemple et sources : https://lunaison.pilmil.org/professionnels.html. Aucune contrepartie n'est demandée.

## Message pour une association

Bonjour, nous publions des guides sourcés sur le cycle, les règles douloureuses, l'endométriose et le SOPK, intégrés à une appli gratuite sans compte ni collecte de données. Si ces fiches peuvent servir à vos membres, vous pouvez les citer ou les relire ; vos corrections sont bienvenues (références : https://lunaison.pilmil.org/references.html). Aucune publicité, aucune vente ni partage de données.

## Réponses aux questions fréquentes

- **Comment vivez-vous ?** Financement par le studio ; dons ou subventions possibles, jamais de publicité ni de revente de données.
- **Et si je perds mon téléphone ?** La sauvegarde chiffrée `.pilmil` est à conserver soi-même ; sans elle, rien n'est récupérable, par conception.
- **Est-ce une contraception ?** Non.
- **Pourquoi pas de compte ?** Pour qu'il n'existe aucun serveur à pirater, à saisir ou à revendre.
