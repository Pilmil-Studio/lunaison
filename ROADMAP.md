# Feuille de route : Lunaison

> Dernière mise à jour : décembre 2026. Détails iOS : [documentation/ios.md](documentation/ios.md).

## 1. Fonctionnalités à venir
- **En cours** (branche `temperature`, pas encore compilée) : la température basale sert au moteur (montée « 3 au-dessus de 6 », phase lutéale personnelle après 2 cycles, date des prochaines règles affinée) ; fenêtre fertile proposée après 3 cycles notés, avec la raison quand elle est masquée ; fiche symptothermie complétée.
- **v1.x** :
  - Tout nouveau format d'import doit produire un `ImportPreview` et passer par `applyImport` (aperçu, confirmation, aucune journée notée écrasée) ; un test garde-fou le vérifie.
  - Imports, par ordre de priorité : Flo (export JSON demandé au support), export Apple Santé (`export.zip`, utile pour passer d'iPhone à Android), Health Connect étendu (température basale, glaire, test d'ovulation, saignement entre les règles), drip (CSV documenté), Natural Cycles (seulement avec un export réel pour valider le format).
  - Fait sur la branche `journal` (non compilé, à vérifier) : rappel de changement de protection (désactivé par défaut, bouton « Protection mise » pendant les règles, durée réglable par type, notification neutre ; Android par AlarmManager, iOS par notification à intervalle, non testé).
  - Fait sur la branche `journal` (non compilé) : étiquettes du jour, saisie, CSV, sauvegarde, bilan, propriété `disturbsTemperature`. Reste : brancher l'exclusion des relevés faussés dans `core/cycle`.
  - Partage partenaire : option « seulement la prochaine plage » (sans l'historique), transmission de la pause et du mode grossesse, date du partage bien visible côté partenaire.
  - Fait sur la branche `journal` (non compilé) : post-partum (pause gardée à la sortie du mode grossesse, `postpartumSince`, reprise proposée au premier saignement noté avec le mode cycles irréguliers).
  - À décider : brancher `AdaptiveCyclePredictor` (écrit et testé, pas utilisé) à la place de la médiane de `CycleAnalyzer`.
  - Plus tard, si demandé : glaire en deux critères (sensation, aspect) . Fait sur la branche `journal` : bouton « Je ne m'en souviens pas » sur la date des dernières règles à l'accueil.
  - Import depuis HealthKit sur iOS : l'interface commune (`HealthDataSource`) est prête, l'implémentation iOS reste à écrire.
  - Valider l'import Clue (aujourd'hui expérimental) sur un vrai export, puis ajuster `ClueKeyMapping`.
  - Intégration de `pilmil-core` (`BackupVault` `.pilmil` AES-256-GCM) pour mutualiser l'export chiffré.

## 2. Aspect visuel & UX
- Couleurs du calendrier : définir `tertiary` dans les 8 jeux (le trait « fertile » prend aujourd'hui le violet Material par défaut, 2,6:1 en thème clair) ; contour ou motif sur les « traces », à 1,2–1,4:1 du fond ; trois couleurs sémantiques (noté, prévu, fertile) indépendantes de la palette d'accent.
- Étendre `ThemeContrastTest` aux couleurs translucides et au thème dynamique Android.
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
