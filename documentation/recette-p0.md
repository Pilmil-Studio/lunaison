# Vérifier la reprise des données et les prévisions

## Préparer les essais

Depuis la racine, lancer `python3 scripts/recette-p0.py /tmp/lunaison-recette` avec un chemin neuf. Les six fichiers reprennent les données fictives de `PilmilInteropVectorsTest`. La phrase publique de ces exemples est `phrase-interop-été`. Ne jamais la réutiliser pour une vraie sauvegarde.

Utiliser exclusivement des installations de test sans données personnelles. Copier les fichiers dans un dossier accessible via le sélecteur système. Créer sur la cible un profil principal avec une note « Témoin », un profil secondaire et un code local. Avant chaque échec, relever le profil actif, les journées et les réglages. Après chaque essai, fermer et rouvrir l’application et comparer ces repères, y compris le verrouillage.

## Essayer sur chaque plateforme

| Fichier ou action | Résultat attendu |
|---|---|
| Annuler la sélection puis la confirmation de remplacement | Aucun changement dans les deux cas |
| complet avec une phrase erronée | Refus sans modification |
| altere, tronque, version-inconnue | Chaque fichier est refusé sans modification |
| individuel en restauration globale | Refus du mauvais type de sauvegarde sans remplacement |
| complet avec confirmation | Note « Essai été 2026 », profil « Léa été » avec une journée, code local conservé |
| ancien après le fichier complet | Note « Ancienne sauvegarde » dans le profil principal, profil secondaire préservé |

Vérifier que le lecteur d’écran annonce le remplacement et que le bouton d’annulation reste atteignable en grande police. Noter tout message qui expose une phrase ou un chemin privé.

## Vérifier les échanges réels

Sur Android, restaurer le fichier complet sur une installation de test, ajouter une note « Départ Android » à une nouvelle date et créer une nouvelle copie complète depuis l’application. Ouvrir cette copie sur iPhone et vérifier la note, les accents et le profil secondaire. Ajouter une autre journée « Retour iPhone » et sauvegarder depuis iOS. Restaurer sur Android et retrouver les deux journées et le profil secondaire. Vérifier le code propre à chaque appareil. Les fichiers fournis seuls ne prouvent pas que les sélecteurs et les écritures natives fonctionnent.

Pour chaque essai, consigner version de l’application, système, appareil, sens, résultat observé et verdict (réussi, échoué ou non essayé). Garder séparés les résultats sur simulateur et appareil physique. Voir [la recette iOS](ios.md) pour les protections système.

## Dossier pour la relecture des prévisions

Rejouer les tests ci-dessous. Conserver les résultats du [protocole de simulation](cycle-engine-v2.md) avec la version testée. Sur des historiques fictifs, relever le texte exact de l’accueil, de Tendances et du calendrier pour les cas suivants.

| Situation | Question à trancher en relecture |
|---|---|
| Premier cycle et historique court | La personne peut-elle distinguer une hypothèse initiale d’une observation ? |
| Cycles variables, mode irrégulier actif puis inactif | La plage passée et la prévision sont-elles distinguées sur les trois écrans ? |
| Retard et mesure thermique perturbée | L’absence d’estimation est-elle comprise sans déduction de sécurité contraceptive ? |
| Grossesse et reprise du suivi | Les messages restent-ils cohérents avec la suspension et la reprise des prévisions ? |

Faire consigner séparément par la personne qualifiée en santé les formulations acceptées ou à corriger et par le conseil juridique la finalité revendiquée, les écrans et les mentions publiques examinés. Pour chaque décision, conserver la date, la langue, la version, le motif et les vérifications à refaire. Une simulation ne valide ni la précision clinique ni la qualification réglementaire.

## Contrôles automatisés depuis la racine

```sh
./gradlew \
  :core:cycle:jvmTest --tests '*AdaptiveCycleBacktestTest' --tests '*PredictionExplanationTest' --tests '*CyclePredictionEdgeCasesTest' \
  :core:data:testDebugUnitTest --tests '*BackupRestoreTest' --tests '*ProfileRestoreRecoveryTest' --tests '*BackupDocumentTest' \
  :ui:testDebugUnitTest --tests '*PilmilInteropVectorsTest' --tests '*ManualBackupTest' --max-workers=2
```

Les tests ciblent le contenu des sauvegardes, les vecteurs communs, la reprise après interruption, les explications et les simulations. Ils ne pilotent aucun téléphone.
