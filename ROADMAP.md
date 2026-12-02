# Feuille de route : Lunaison

> Dernière mise à jour : décembre 2026. Détails iOS : [documentation/ios.md](documentation/ios.md).

## 1. Fonctionnalités à venir
- **En cours** (branche `temperature` ; `core/cycle` compilé et testé, le reste pas encore) : la température basale sert au moteur (montée « 3 au-dessus de 6 », phase lutéale personnelle après 2 cycles, date des prochaines règles affinée) ; la longueur du cycle est prévue par `AdaptiveCyclePredictor` (récence, cycles atypiques, a priori doux) à la place de la médiane ; fenêtre fertile proposée après 3 cycles notés, avec la raison quand elle est masquée ; fiche symptothermie complétée.
- **v1.x** :
  - Tout nouveau format d'import doit produire un `ImportPreview` et passer par `applyImport` (aperçu, confirmation, aucune journée notée écrasée) ; un test garde-fou le vérifie.
  - Imports, par ordre de priorité : Flo (export JSON demandé au support), export Apple Santé (`export.zip`, utile pour passer d'iPhone à Android), Health Connect étendu (température basale, glaire, test d'ovulation, saignement entre les règles), drip (CSV documenté), Natural Cycles (seulement avec un export réel pour valider le format).
  - Fait sur cette branche (non compilé hors `core/cycle`) : rappel de changement de protection (désactivé par défaut, bouton « Protection mise » pendant les règles, 6 h pour tampon et coupe d'après l'Anses, Android par AlarmManager, iOS non testé) ; étiquettes du jour (saisie, CSV, sauvegarde, bilan, exclusion des relevés de température faussés) ; partage partenaire en format `v4` (plage seule, pause, grossesse sur option explicite, date du partage visible) ; post-partum (pause jusqu'au premier saignement noté, puis reprise proposée avec le mode cycles irréguliers) ; bouton « Je ne m'en souviens pas » à l'accueil.
  - Grossesse, d'après les attentes relevées : fin de grossesse datée (fait : date de fin modifiable jusqu'au retour des règles, l'issue n'est volontairement jamais enregistrée), texte neutre pendant l'attente du retour des règles (fait), aucun rappel de règles ni de protection pendant la grossesse ni après la fin du mode (fait), alertes de cycle qui ne comparent pas le premier cycle d'après à ceux d'avant (fait) ; reste à faire : saisie de grossesses passées, effacement séparé des données de grossesse.
  - Plus tard, si demandé : glaire en deux critères (sensation, aspect).
  - Import depuis HealthKit sur iOS : l'interface commune (`HealthDataSource`) est prête, l'implémentation iOS reste à écrire.
  - Valider l'import Clue (aujourd'hui expérimental) sur un vrai export, puis ajuster `ClueKeyMapping`.
  - Intégration de `pilmil-core` (`BackupVault` `.pilmil` AES-256-GCM) pour mutualiser l'export chiffré.

## 2. Aspect visuel & UX
- ~~Couleurs du calendrier : `tertiary` défini dans les 8 jeux, contour sur les « traces », rôles sémantiques regroupés dans `CalendarColors`~~ (fait sur la branche `couleurs`, non compilé).
- ~~Étendre `ThemeContrastTest` : `tertiary`, contour des traces, mélange alpha~~ (fait sur la branche `couleurs`, non exécuté ; thème dynamique Android à contrôler sur appareil).
- Respecter le réglage système « réduire les animations » (durées d'animation nommées et centralisées).
- Audit visuel des écrans secondaires en mode nuit et avec grandes polices système (TalkBack / contraste AA-AAA).
- Maintien des captures d'écran Paparazzi à jour pour les fiches stores (6 langues).

## 3. Qualité de code & sécurité
- **En cours** (branche `chiffrement-base`) : base Room chiffrée au repos par SQLCipher sur Android, conversion des bases existantes, protection de fichier sur iOS, sauvegarde automatique du fichier `.pilmil` vers un dossier choisi, restauration au premier lancement, copie facultative de ce seul fichier dans le compte Google ([documentation/chiffrement.md](documentation/chiffrement.md)). Reste : sauvegarde automatique et pilote chiffré pour iOS.
- Sauvegarde système Android : `allowBackup` actif, l'agent de sauvegarde applique le choix de la personne. Rien ne part dans le compte Google sans son accord, jamais sans chiffrement de bout en bout, et seul le dernier fichier `.pilmil` chiffré par sa phrase secrète est concerné (jamais la base ni les clés) ; le transfert direct vers un nouveau téléphone emporte ce même fichier.
- Renforcement des tests unitaires sur les parcours critiques (verrou PIN, temporisation `PinThrottle`, import/export, calculs de cycle) et suivi `lintDebug` en CI.
- À faire : ajouter `ktlint` (detekt tourne déjà en CI) et déplacer les tests sans `java.util.Locale` vers `commonTest`.

## 4. Feuille de route iOS
- **État actuel** : tous les modules KMP (`core:model`, `core:cycle`, `core:content`, `core:data` avec Room 2.7, `core:designsystem`, `ui`) compilent pour iOS en CI.
- **Ce qu'il reste** :
  1. Implémenter le pont natif encore absent dans `iosMain` : le déverrouillage biométrique.
  2. Vérifier VoiceOver, texte dynamique et réglage d'exclusion iCloud sur appareil réel, puis publier via TestFlight / App Store.
