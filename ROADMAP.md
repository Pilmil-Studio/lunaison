# Feuille de route : Lunaison

> Mise à jour : décembre 2026. Cette feuille de route distingue les fonctions déjà présentes, les travaux en cours et les pistes à valider. Les priorités produit ci-dessous sont des orientations à confirmer par des tests utilisateurs ; elles ne supposent pas de collecte de données de santé.
>
> Détails techniques iOS : [documentation/ios.md](documentation/ios.md). Pistes d'import : [documentation/pistes.md](documentation/pistes.md). Analyse concurrentielle : [documentation/analyse-concurrents.md](documentation/analyse-concurrents.md). État de l'art scientifique : [documentation/etat-de-l-art.md](documentation/etat-de-l-art.md).

## Backlog de consolidation

- P1 : [sauvegardes Android/iOS](https://github.com/Pilmil-Studio/lunaison/issues/64), [recette UX](https://github.com/Pilmil-Studio/lunaison/issues/65), [parité iOS](https://github.com/Pilmil-Studio/lunaison/issues/66), [sécurité et migrations](https://github.com/Pilmil-Studio/lunaison/issues/67).
- P2 : [contenus et traductions](https://github.com/Pilmil-Studio/lunaison/issues/68), [imports](https://github.com/Pilmil-Studio/lunaison/issues/69).
- Maintenance : [branches historiques](https://github.com/Pilmil-Studio/lunaison/issues/70).
- P3 : [diffusion et financement](https://github.com/Pilmil-Studio/lunaison/issues/71).

La PR #63 de relecture du site a été fusionnée le 4 décembre 2026. Les issues suivent les validations restantes ; une fusion ne vaut pas recette sur appareil réel.

## Principes produit

- **La confidentialité est une fonction centrale** : pas de publicité, de traceur ni de monétisation des données de santé. Toute option de sauvegarde ou de partage reste explicite et compréhensible.
- **La simplicité avant l'accumulation** : rendre le suivi de base rapide, puis laisser chaque personne activer les fonctions avancées dont elle a besoin.
- **Des informations de santé prudentes et vérifiables** : expliquer l'incertitude, distinguer les observations personnelles des repères généraux et ne jamais présenter l'application comme un diagnostic ou une contraception.
- **Pas de culpabilisation** : pas de série quotidienne à maintenir ; les oublis et les interruptions doivent rester des parcours normaux.

## 1. Priorité produit : simplifier la prise en main

- **Implémenté** : rappel quotidien de prise de pilule persistant facultatif (notification épinglée avec relances limitées au même jour, boutons « C'est pris » / « +X min » / « Pas prise », respect du mode discret et du code PIN, carte de confirmation sur l'accueil, réglage son/priorité du canal Android) et fiche « Pilule : alléger la charge mentale » (`pilule-serenite`, six langues, sourcée OMS 2016 et Trussell 2011).
- **Implémentation fusionnée le 3 décembre 2026 — audit de lisibilité** : les PR #54 à #57 sont intégrées à `main`. La recette sur appareils, l’accessibilité et la compatibilité des migrations restent à valider (issue #65).
- Faire tester les parcours essentiels par des personnes aux profils variés : première utilisation, historique importé, cycles irréguliers, jeune utilisatrice, grossesse/post-partum et usage avec plusieurs profils.
- Associer des utilisatrices concernées à la relecture des parcours. Observer si les libellés les aident à choisir leur suivi, à reprendre après une interruption et à comprendre les suggestions de lecture.
- La démonstration accessible depuis l’accueil initial et les réglages propose trois historiques fictifs. L’accueil, le calendrier, l’analyse et la saisie y fonctionnent avec une session en mémoire qui se ferme en arrière-plan. Vérifier les transitions et la lisibilité sur appareil (#65, #79).
- Garder une action principale évidente sur l'accueil : noter la journée ou déclarer le début des règles. N'afficher les informations contextuelles qu'en fonction de leur utilité et sans créer de cartes redondantes.
- Maintenir une saisie courte par défaut : règles et douleur accessibles immédiatement ; sections avancées activables, personnalisables et jamais masquées si elles contiennent déjà une donnée.
- Regrouper les réglages par intention (« Ma situation », « Rappels », « Discrétion », « Mes données », « Apparence ») et expliquer les conséquences avant de demander une permission système.
- Vérifier les écrans sur appareil avec grandes tailles de texte, contraste renforcé et lecteurs d'écran ; respecter le réglage système de réduction des animations.
- Garder les captures Paparazzi et les fiches des stores représentatives des parcours réels et des six langues.

## 2. Priorité produit : confiance et qualité des contenus

- Organiser une relecture des contenus médicaux par des personnes qualifiées, en particulier les repères liés aux alertes, à la grossesse et au post-partum, à la température et à la symptothermie.
- **Implémenté** : mesure séparée de la couverture des textes de l'application, du site (`docs/`) et de la politique de confidentialité via `python3 scripts/couverture-langues.py --site`. Reste à faire relire par des personnes natives les traductions polonaises, ukrainiennes, espagnoles et allemandes.
- **Implémenté** : affichage des dates de vérification (`Article.verifiedOn`) et bouton de signalement d'erreur ou de traduction (`ContentFeedbackButton`, sans envoi automatique ni donnée jointe) sur chaque fiche dans les six langues.
- Avant chaque publication, contrôler la cohérence entre le comportement effectif des sauvegardes, les textes de l'application, la politique de confidentialité et les fiches des stores.
- Conserver les limites médicales visibles et compréhensibles : les prévisions sont des estimations ; l'application n'est ni un dispositif médical ni une méthode de contraception.

## 3. Priorité produit : continuité Android / iOS

- **État à confirmer avant publication** : le dépôt annonce un socle et une interface Kotlin Multiplatform, mais les capacités natives et la publication iOS ne sont pas encore nécessairement au même niveau qu'Android.
- **Implémenté (code et tests)** : matrice de parité interactive dans l'application (« Réglages > À propos > Parité ») signalant les écarts Android/iOS et avis explicite lorsque la sauvegarde automatique vers un dossier est indisponible (iOS). Audit de configuration effectué sur `Info.plist` (orientations portrait et paysage), `PrivacyInfo.xcprivacy` (ajout des raisons `35F9.1` et `C617.1`), `project.yml` (`DEVELOPMENT_LANGUAGE: fr`) et `InfoPlist.strings` (ajout de `NSCameraUsageDescription` dans les 6 langues). **À valider sur iPhone réel** : biométrie, HealthKit, caméra QR, rappels locaux et VoiceOver.
- Vérifier sur appareil les rappels locaux, les QR codes, l’export PDF et l’import de fichiers déjà raccordés sur iOS.
- Raccorder en priorité l’export et la restauration manuels de fichiers chiffrés `.pilmil` sur iOS. Vérifier les échanges dans les deux sens avec Android et les échecs sans écriture avant d’exposer les boutons. Suivre la matrice et les essais décrits dans [la préparation iOS](documentation/ios.md).
- Traiter ensuite le déverrouillage Face ID et Touch ID. Étudier séparément la sauvegarde automatique vers un dossier.
- Vérifier VoiceOver, le texte dynamique, la protection des fichiers et le comportement de la sauvegarde iCloud sur un appareil réel.
- Clarifier la décision de publication iOS, les exigences de compte Apple Developer et le budget récurrent avant d'annoncer une date ou une disponibilité iOS.
- **Avant publication iOS** : mettre à jour la politique de confidentialité et les pages de distribution pour refléter précisément la sauvegarde iCloud et les choix proposés.

## 4. Priorité produit : migration et portabilité des données

- Tout nouvel import doit produire un `ImportPreview` et passer par `applyImport` : aperçu, confirmation, fusion non destructive et aucune journée déjà saisie écrasée. Ajouter un test garde-fou pour chaque nouveau format.
- Valider l'import Clue (expérimental) sur des exports réels et ajuster `ClueKeyMapping` sans envoyer de fichier à un serveur.
- **Implémenté** : import Apple Santé XML (`export.xml` / archive `.zip` sur Android, XML sur iOS) via `AppleHealthImporter`, import **Flo (JSON et CSV)** via `FloImporter`, et durcissement de **drip. (CSV)** (2 critères de glaire, séparateur `;`, °F, dates hors borne, fusion doublons) et **Clue (JSON)** (synonymes, intervalles epoch, gardes NaN/taille), tous via `ImportPreview` et `applyImport` sans écrasement (`ImportNeverOverwritesTest`). Raccordement HealthKit en lecture seule sur iOS (`IosHealthKitSource`, `NSHealthShareUsageDescription` dans les six langues). **À valider sur appareil physique** : HealthKit réel et exports réels anonymisés Flo/Clue.
- Étudier l'import de température basale et des autres données de santé avec consentement explicite et permissions minimales ; ne lire aucune donnée sans action de la personne.
- Intégrer `pilmil-core` (`BackupVault`, format `.pilmil` AES-256-GCM) si cela réduit la duplication sans fragiliser la compatibilité des sauvegardes existantes.
- **Implémenté (code et tests)** : vecteurs d'interopérabilité `.pilmil` v1 en `commonTest` (`PilmilInteropVectorsTest`, exécutés sur Android et simulateur iOS en CI), nettoyage automatique des bases secondaires orphelines au démarrage et avant restauration complète (`cleanupOrphanedStores`, testé dans `ProfileRestoreRecoveryTest`), et comparatif clair dans l'application (`.pilmil` chiffré vs CSV en clair vs sauvegarde système, « Réglages > Mes données > Comparer »). **À vérifier sur appareils physiques** : échanges `.pilmil` réels entre un téléphone Android et un iPhone et coupure brutale du processus en cours d'écriture.

## 5. Priorité produit : faire connaître Lunaison sans compromettre la confiance

- Renforcer les pages d'aide et de présentation pour expliquer en termes simples la confidentialité, les prévisions, l'import, le rapport médical et les limites de l'application.
- Proposer le rapport de consultation et les guides aux sages-femmes, médecins, associations et structures de santé pour obtenir des retours volontaires ; aucun partenaire ne reçoit les données individuelles.
- Plan détaillé : [documentation/plan-notoriete.md](documentation/plan-notoriete.md) ; textes prêts à adapter : [documentation/kit-diffusion.md](documentation/kit-diffusion.md).
- Étudier des canaux de financement compatibles avec le produit : dons volontaires, subventions, mécénat ou partenariats de diffusion avec indépendance éditoriale. Ne pas introduire de publicité ni de vente ou partage de données de santé.
- Expliquer publiquement comment sont financés la maintenance, la relecture médicale et les traductions, même si le financement reste principalement assuré par le studio.
- Valider toute nouvelle fonction par un besoin utilisateur identifié et la capacité réelle de la maintenir, de la traduire et d'en vérifier les contenus.

## 6. Pistes fonctionnelles à prioriser selon les retours

- **Réalisé selon le dépôt** : température basale prise en compte par le moteur, prédiction adaptative, rappel de changement de protection facultatif, parcours grossesse et post-partum, partage avec options explicites, imports avec aperçu et confirmation. Vérifier les versions publiées et la documentation associée avant de replanifier ces éléments.
- Importer de nouveaux formats uniquement si les demandes le justifient et si un export d'exemple peut être testé de façon sûre.
- **Implémenté (opt-in, hors ligne, sans culpabilisation)** :
  - Symptothermie en deux critères (aspect + sensation vulvaire, stockage rétrocompatible sans changement de schéma Room) et synthèse croisée avec la montée thermique (`SymptothermalAnalyzer`, `SymptothermalUi`).
  - Vue descriptive de la variabilité sur 6 à 12 cycles (`CycleVariabilityAnalyzer`, `CycleVariabilityUi`) incluant les repères descriptifs STRAW+10 (écarts ≥ 7 j et intervalles ≥ 60 j sans règles), utile en périménopause ou avec des cycles irréguliers, sans diagnostic médical ni alarme.
  - Synthèse PGHD pour la consultation (`ClinicalReportAnalyzer`, `ClinicalInsightsUi`, `ReportDocument`, `HealthReportScreen`) : taux de complétude explicite contre le biais de données manquantes, retentissement fonctionnel structuré de la douleur et comparaison prospective prémenstruelle sur ≥ 2 cycles (inspirée de C-PASS / DSM-5, non diagnostique).
  - Soutien du partenaire fondé sur ENDOPART (Culley et al., 2017) et le *dyadic coping* : compositeur « Ce qui m'aide aujourd'hui » (`PartnerNeedSection`) sans divulgation de date de cycle ni donnée intime, repères « À éviter » dans `ShareMessages.partnerGuide` et `PartnerSnapshotCard`, et fiche `entourage` désormais sourcée.
  - Déconstruction sourcée dans les 6 langues : pilule et douleurs (Cochrane Schroll 2023), sport et phases du cycle (McNulty 2020), suivi prospectif TDPM (C-PASS 2017), capteur portable vs température basale (Shilaih 2018), périménopause STRAW+10 (Harlow 2012), variabilité et données manquantes (Grieger 2020, Li 2020).
  - Widget d'écran d'accueil Android discret avec saisie rapide en 1 appui respectant strictement le mode discret, le code PIN et le verrouillage système (`WidgetState`, `LunaisonWidgetLogicTest`).
- **Hors périmètre actuel** : position/fermeté du col, widget iOS, relecture médicale qualifiée des contenus et textes symptothermiques/périménopause.
- Ne pas ajouter de suivi ou de notification par défaut au seul motif qu'il est techniquement possible ; chaque nouvelle collecte doit avoir un bénéfice expliqué et une option de désactivation claire.

## 7. Qualité, sécurité et accessibilité

- **Implémenté** : tests sécurité dédiés (`PinSecurityTest` : sel aléatoire PBKDF2-HMAC-SHA256, compatibilité anciens hash SHA-256, priorité `WIPE`/`DECOY`/`PRIMARY`, escalade `PinThrottle`), migration Room v17 → v18 testée (`DatabaseMigrationTest`), et déplacement des suites portables vers `commonTest` (`core:cycle` et `ui`, exécutées aussi sur simulateur iOS en CI).
- Vérifier sur appareils réels les conversions de base existantes, les restaurations, les rappels (dont le mode persistant) et les parcours de discrétion ; une compilation CI ne remplace pas ces essais.
- Maintenir `detekt` et `lintDebug` en CI. Évaluation `ktlint` : non activé dans ce lot afin d'éviter un reformatage massif entrant en conflit avec les PR ouvertes (#104 à #108) et l'absence du plugin en cache local ; à réévaluer après fusion de ces PR.
- **Implémenté** : tests automatisés WCAG 2.2 AA (`PilmilAccessibilityAuditTest`), audit statique UI Pilmil et configuration iOS (`AccessibilityStaticAuditTest`), et captures Paparazzi des nouveaux écrans dans les 6 langues + sombre + `fontScale = 2.0` (`RoadmapFeaturesScreensTest`). **Reste à faire sur appareils physiques** : recette complète TalkBack/VoiceOver, grandes polices et réduction des animations.
- Le [plan moteur V2](documentation/cycle-engine-v2.md) trace les mesures synthétiques actualisées (détection de changement durable, calibration, rejeu des suspensions et ancrages thermiques, `PredictionExplanation` dans `Mes cycles`). Restent la revue scientifique humaine et les essais sur appareils physiques.
- Pour les branches historiques de #70, les guides, pages de droits, canonique, sitemap et tests d’import Period Calendar sont déjà présents sur `main`. La suppression des branches distantes reste à valider avec le mainteneur.
- Compléter l'audit accessibilité sur appareil réel : TalkBack et VoiceOver, grandes polices, contrastes AA/AAA, cibles tactiles et réglage système de réduction des animations.
- **Implémenté** : limites explicites de la sécurité (mémoire flash, sauvegardes système, appareil déverrouillé/compromis, phrase en mémoire, notifications) documentées dans `documentation/chiffrement.md` (§ 8 bis).

## 8. Mesure du progrès, sans télémétrie de santé

- Évaluer les parcours par des tests d'utilisabilité consentis : réussite de la première saisie, compréhension de la plage de prévision, import sans écrasement et création du rapport.
- Suivre la durée des tâches et les problèmes observés en étude, sans enregistrer le cycle, les symptômes, les humeurs ou d'autres données de santé.
- Suivre la parité des fonctions par plateforme, les erreurs de traduction signalées, les problèmes d'accessibilité corrigés et les retours volontaires sur le rapport.
- Ne pas ajouter d'analytique embarquée ou de suivi d'usage qui contredirait la promesse de confidentialité ; documenter les méthodes de recherche utilisateur employées.
