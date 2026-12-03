# Architecture & Choix Techniques — Lunaison

## 1. Structure du projet et modules

Lunaison repose sur une architecture **Kotlin Multiplatform (KMP)** modulaire avec build composite `pilmil-core` :
- `:core:model` (pur Kotlin `commonMain`) : entités du domaine (`DayLog`, `Flow`, `Pain`, `Symptom`, `Mood`, `PartnerSnapshot`, etc.) et traductions `tr()`.
- `:core:cycle` (pur Kotlin `commonMain`) : moteurs d'analyse (`CycleAnalyzer`, `AdaptiveCyclePredictor`, `PeriodDetector`, `SymptomCorrelationEngine`, `Alerts`, `ReminderPlanner`).
- `:core:content` (pur Kotlin `commonMain`) : contenus cliniques et éducatifs en 6 langues (`Articles`).
- `:core:data` (KMP) : Room (`LunaisonDatabase`, `LunaisonDao`, migrations 1 à 7), `LunaisonRepository`, `PeriodCalendarImporter`, `Sha256`.
- `:core:designsystem` : `LunaisonTheme`, typographie *Atkinson Hyperlegible*, palettes WCAG AA.
- `:ui` : écrans Compose Multiplatform 1.7.3.
- `:app` : point d'entrée Android (`MainActivity`), `WorkManager` (`ReminderScheduler`, `ReminderWorker`), `ReminderActionReceiver`, `LunaisonWidget`, `FileProvider`.
- `:screenshots` : tests de captures Paparazzi.

---

## 2. Manifeste, permissions et confidentialité

Dans `app/src/main/AndroidManifest.xml` :
- **Permissions déclarées** :
  - `POST_NOTIFICATIONS` : rappels locaux discrets.
  - `CAMERA` (`android:required="false"`) : scan du QR Code partenaire uniquement.
- **Aucune permission `INTERNET`** : aucune connexion réseau possible.
- **`android:allowBackup`** actif (`true` par défaut) avec `LunaisonBackupAgent` et `data_extraction_rules.xml` : seul le dossier privé `sauvegarde-privee` (le dernier `.pilmil`, déjà chiffré par la phrase secrète) peut être copié, ni la base chiffrée ni les clés. La copie dans le compte Google est désactivée par défaut, à la demande, et refusée sans chiffrement de bout en bout (voir `chiffrement.md`).
- **`<queries>`** : `com.whatsapp`, `com.whatsapp.w4b`, `org.thoughtcrime.securesms` (Signal) et `smsto` pour le partage explicite vers messagerie.

---

## 3. Choix techniques vérifiés dans le code

### Base de données & sécurité du code PIN
- **Room 2.7.2** sur SQLite natif (`lunaison.db`), stocké dans le bac à sable privé de l'application (sans SQLCipher actuellement).
- **Plusieurs profils** : une base Room par profil. Le profil principal garde `lunaison.db` (id implicite `main`) et porte le registre (table `profiles`, migration 9 vers 10) ; chaque profil supplémentaire a `lunaison-<id>.db`, même schéma, ouvert par `ProfileManager` (une seule base secondaire active à la fois, le principal au démarrage). Code PIN, thème, rappels, widget et notifications restent lus dans la base principale. La sauvegarde `.pilmil` (format `version` 1, clé facultative `profiles`) contient tous les profils ; une ancienne sauvegarde se restaure dans le profil principal.
- **Sections de la saisie du jour** : le modèle `LogSection` (`core/model`) donne des identifiants stables aux dix sections activables ; le choix de la personne est stocké par profil dans `settings.logSections` (jetons séparés par des virgules, `-` devant une section masquée, vide pour les valeurs par défaut ; migration 14 vers 15, schéma exporté `15.json`, champ `logSections` de la sauvegarde `.pilmil`, absent des anciens fichiers). Les valeurs par défaut, l'ordre d'usage sur 60 jours et la règle « une donnée existante n'est jamais cachée » sont des fonctions pures de `core/data` (`LogSections.kt`) ; `LogScreen` et la fenêtre `LogSectionsDialog` (aussi ouverte depuis Réglages) ne font que les afficher.
- **Code PIN** : haché en **SHA-256** (`Sha256.kt`) dans la table `settings`, avec temporisation anti-bruteforce (`PinThrottle.kt`).
- **Protection d'écran** : `FLAG_SECURE` activé dynamiquement dans `MainActivity` dès qu'un PIN est configuré ; widget et actions rapides de notification masqués tant que l'app est verrouillée.

### Import, export et partage P2P
- **Bilan soignant PDF** : généré localement via `android.graphics.pdf.PdfDocument` (`HealthReportPdf.kt`) et partagé via `FileProvider`.
- **Import *Calendrier des règles*** : déchiffreur **ZipCrypto** autonome en Kotlin pur (`PeriodCalendarImporter.kt`).
- **Synchronisation partenaire P2P** : jeton compact `LUNA1:<base64url>` avec contrôle d'intégrité **CRC32 (`v2`)**, généré en QR Code via **ZXing** et lu via **CameraX** sans serveur.
- **Coffre-fort `.pilmil`** : `AndroidBackupVault` (`pilmil-core`, AES-256-GCM + PBKDF2-HMAC-SHA256 600 000 itérations + GZIP) est branché dans `SettingsScreen` (export chiffré `lunaison.pilmil`) et `ImportDialogs` (déchiffrement et restauration locale).
