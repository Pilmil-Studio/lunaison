# Préparation d'une version iOS

La CI prévoit une compilation sur simulateur iOS. La publication sur l’App Store dépend du compte Apple Developer, de la signature et des essais sur appareil réel.

## État fonctionnel Android / iOS

| Domaine | Android | iOS |
|---|---|---|
| Moteur du cycle, contenus, profils | Disponible | Disponible |
| Interface Compose | Disponible | Disponible |
| Rappels locaux | Disponible (mode persistant anti-oubli inclus) | Disponible (relances programmées environ 9 jours à l’avance, 6 par jour au plus, renouvelées à l’ouverture ; aucune notification épinglée ; à vérifier sur appareil) |
| QR Code encoder/lecteur | Disponible | Disponible |
| Rapport PDF | Disponible | Disponible |
| Import de fichiers | Disponible (Calendrier, Clue, Flo JSON/CSV, CSV, Apple Santé XML/ZIP) | Disponible (Apple Santé XML, Clue JSON, Flo JSON/CSV, CSV ; 64 Mo au plus, ZIP à décompresser) |
| Import santé système | Health Connect (lecture seule) | HealthKit (lecture seule, intégré, à vérifier sur appareil ; capacité `com.apple.developer.healthkit` déclarée dans `iosApp/project.yml` ; vérifier qu’elle est activée sur l’identifiant d’application Apple avant la signature) |
| Sauvegarde `.pilmil` chiffrée | Disponible | Intégré, à vérifier sur appareil |
| Restauration `.pilmil` | Disponible | Intégrée, à vérifier sur appareil |
| Sauvegarde automatique vers un dossier | Disponible | Hors périmètre initial |
| Déverrouillage biométrique | Disponible | Face ID et Touch ID intégrés, à vérifier sur appareil |
| Widget d'écran d'accueil | Disponible (discret, saisie rapide 1 appui) | Non disponible dans cette version |
| Sélecteur de contacts | Disponible | Disponible |
| Distribution | Versions Android publiées | App Store à préparer |

## Audit de configuration iOS

- `Info.plist` : orientations portrait et paysage activées (`UISupportedInterfaceOrientations`), chiffrement exempté (`ITSAppUsesNonExemptEncryption = false`), descriptions de permissions présentes.
- `InfoPlist.strings` (6 langues : `fr`, `en`, `de`, `es`, `pl`, `uk`) : `NSCameraUsageDescription`, `NSFaceIDUsageDescription` et `NSHealthShareUsageDescription` alignées dans les 6 langues.
- `PrivacyInfo.xcprivacy` : `NSPrivacyTracking = false`, aucun domaine ni type de donnée collecté, raisons API requises déclarées (`CA92.1` pour `UserDefaults`, `35F9.1` pour `systemUptime`, `C617.1` pour `attributesOfItemAtPath`).
- `project.yml` : `DEVELOPMENT_LANGUAGE: fr` défini explicitement ; capacité `com.apple.developer.healthkit` déclarée (à activer sur l'identifiant Apple Developer avant signature réelle).
- Matrice de parité exposée directement dans l'application (« Réglages > À propos > Parité ») et indisponibilité de la sauvegarde automatique vers un dossier signalée explicitement dans « Mes données ».

> Ce qui reste à prouver sur iPhone physique : Face ID / Touch ID, HealthKit réel, caméra QR, rappels locaux et relances, sélecteur Fichiers / `.pilmil` aller-retour, VoiceOver, texte dynamique et exclusion iCloud.

## Sauvegarde chiffrée iOS

Dans Réglages, choisissez « Sauvegarder mes données », créez un mot de passe et choisissez une destination dans Fichiers. Conservez le mot de passe séparément. Pour récupérer la copie, choisissez « Restaurer une sauvegarde » au premier lancement ou « Récupérer une sauvegarde » dans les réglages. Le même fichier s’ouvre sur Android et iOS.

### Comportement

1. Activer `encryptedBackupAvailable` sur iOS.
2. Exporter toutes les données du gestionnaire de profils dans un fichier `.pilmil` protégé par une phrase secrète compatible avec Android.
3. Importer un fichier depuis l'application Fichiers via le sélecteur documentaire iOS.
4. Vérifier avant restauration : signature `PILMIL`, structure, version et intégrité du conteneur.
5. Demander la phrase secrète puis, si les données actuelles seront remplacées, une confirmation explicite.
6. Déchiffrer le fichier hors du fil principal avec `IosBackupVault` déjà disponible dans `pilmil-core`.
7. Valider le JSON Lunaison avant tout remplacement de la base.
8. Conserver les codes PIN, codes leurre et réglages locaux du téléphone lorsque le document restauré ne les contient pas.
9. Préserver les données existantes en cas de mot de passe incorrect, fichier altéré ou version inconnue.
10. Ne jamais proposer une restauration depuis le mode leurre.

### Limites

- Synchronisation iCloud automatique ; iCloud reste un choix de sauvegarde système contrôlé par la personne.
- Sauvegarde automatique quotidienne dans un dossier iOS.
- Publication TestFlight / App Store.

## Contrat technique

- Le conteneur reste au format `.pilmil` v1 : GZIP, PBKDF2-HMAC-SHA256, AES-256-GCM.
- `IosBackupVault` doit rester strictement compatible avec `AndroidBackupVault`.
- Le document JSON intérieur reste vérifié par `LunaisonBackup.decode` avant toute écriture.
- Une restauration complète peut remplacer les profils secondaires ; une ancienne sauvegarde sans la clé `profiles` restaure uniquement le profil principal.
- La restauration complète prépare les bases secondaires avant de remplacer ensemble, dans une transaction Room, les données principales et le registre. Une annulation ou une erreur pendant cette préparation conserve les profils actifs. Une fermeture forcée peut laisser un fichier temporairement hors registre. L’effacement intégral ou la prochaine restauration complète supprime ces fichiers.
- Les erreurs fonctionnelles doivent rester lisibles et ne jamais exposer la phrase, le chemin du fichier ou le contenu des données.

## Tests attendus

Le test de la CI macOS couvre la lecture d’un vecteur fixe au format v1 par `IosBackupVault`, le décodage du document Lunaison, un aller-retour sur iOS et les refus pour phrase incorrecte, fichier altéré ou version de conteneur inconnue. Les échanges entre applications et la préservation des données après un échec restent à vérifier par les parcours ci-dessous.


- Sauvegarde créée sur Android, restauration sur iOS.
- Sauvegarde créée sur iOS, restauration sur Android.
- Mot de passe incorrect.
- Fichier tronqué, fichier modifié et fichier avec une version inconnue.
- Ancienne sauvegarde sans profils.
- Sauvegarde récente avec profils multiples.
- Conservation du code PIN du téléphone après restauration.
- Annulation du sélecteur de fichier.
- Annulation ou désactivation de la confirmation de remplacement.
- Aucun changement de base avant validation complète du JSON.

## Vérifications sur appareil

- Sélecteur de fichiers, ouverture sécurisée des ressources, sauvegarde dans Fichiers.
- Visualisation VoiceOver du dialogue de phrase secrète.
- Texte dynamique et clavier, notamment sur petit iPhone.
- Face ID et Touch ID activés depuis les réglages avec un code Lunaison. Annulation, refus ou échec de la biométrie avec retour au code.
- Sortie d'application pendant le déchiffrement ou la restauration.
- Restauration avec une grande sauvegarde proche des limites définies.
- Exclusion ou inclusion iCloud et comportement après restauration du téléphone.

## Publication iOS

Avant une publication réelle :

1. Vérifier toutes les permissions et descriptions dans `Info.plist`.
2. Vérifier les textes de confidentialité de la fiche App Store, dont la sauvegarde manuelle et la sauvegarde système facultative.
3. Vérifier les mentions App Store, TestFlight, identifiant de bundle et compte Apple Developer.
4. Terminer les essais VoiceOver et texte dynamique.
5. Ajouter les tests d'interopérabilité `.pilmil` à la CI macOS.
