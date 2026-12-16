# Soumission Google Play : liste de contrôle

Paquet `fr.lunaison`. Règles Google vérifiées le 16 décembre 2026 ; elles changent, relire la page liée en cas d'écart avec la console. Les écrans de déclaration se trouvent dans Play Console, rubrique « Contenu de l'application » (*Policy and programs > App content*).

## Avant de commencer

- [ ] Ne pas lancer le workflow « Promotion Google Play » tant que les sections ci-dessous ne sont pas remplies et acceptées.
- [ ] Captures de la fiche : les visuels de `fastlane/metadata/android/{fr-FR,en-US}/images/` montrent une ancienne interface (accueil avec bandeau « 7 derniers jours », saisie, schéma de la fiche douleurs avec des mots coupés). Les régénérer depuis la version réellement publiée avant la production (`pilmil-core/marketing/capture.sh`, qui demande un JDK, puis `generate.py` ; voir `pilmil-core/marketing/README.md`).
- [ ] Envoyer la fiche : workflow « Fiche Play Store », piste `alpha` (celle de `release.yml`), case images cochée. Les langues sans images (de, es, pl, uk) reprennent les visuels de la langue par défaut de la fiche.
- [ ] Relire les textes dans la console dans les six langues.

## Politique de confidentialité

- [ ] URL dans le champ prévu : `https://lunaison.pilmil.org/confidentialite.html` (version anglaise : `https://lunaison.pilmil.org/en/privacy.html`).
- [ ] Vérifier que le lien s'ouvre aussi depuis l'appli (Réglages) et depuis l'écran de justification Health Connect : ce doit être la même politique que celle de la fiche.

## Déclaration « Applis de santé »

Obligatoire pour toutes les applis, pistes de test fermé comprises ([aide Google](https://support.google.com/googleplay/android-developer/answer/14738291)).

- [ ] Cocher **Period tracking** (suivi du cycle).
- [ ] Cocher **Reproductive and sexual health**, **Medical reference and education** (fiches), **Medication and treatment management** (rappel de pilule ou de traitement) et **Stress management, relaxation, mental acuity** (exercice de respiration). Retirer toute fonction absente de la version envoyée.
- [ ] Ne pas cocher **Medical device apps** : l'appli ne diagnostique ni ne traite rien.
- [ ] Vérifier que la description garde l'avertissement « pas un dispositif médical, ne diagnostique, ne traite, ne guérit ni ne prévient » et le renvoi vers un professionnel de santé ([règle](https://support.google.com/googleplay/android-developer/answer/16679511)).

## Déclaration Health Connect

Elle fait partie du même formulaire « Applis de santé ». Les données de santé reproductive sont examinées de plus près ([aide Google](https://support.google.com/googleplay/android-developer/answer/12991134)). Déclarer exactement les deux autorisations du manifeste, en lecture seule, et aucune autre.

- [ ] `android.permission.health.READ_MENSTRUATION` (périodes et flux).
- [ ] `android.permission.health.READ_HEALTH_DATA_HISTORY` (données de plus de 30 jours avant l'autorisation).

Texte à copier pour `READ_MENSTRUATION` (anglais) :

> Lunaison is a menstrual cycle tracker. When the user taps Settings > My data > Import my history > Health Connect, the app reads menstruation period and flow records written by other apps, so the user does not have to re-enter their history and cycle estimates are based on it. A preview is shown and nothing is saved until the user confirms; days already logged are never overwritten. Access is read-only, happens only on this user action, never in the background. The app has no Internet permission: the data is stored on the device and is not sent to the developer or any third party, and is not used for advertising.

Traduction française :

> Lunaison est une appli de suivi du cycle menstruel. Quand la personne choisit Réglages > Mes données > Importer mon historique > Health Connect, l'appli lit les périodes et le flux de règles enregistrés par d'autres applis, pour éviter de ressaisir l'historique et fonder les estimations du cycle dessus. Un aperçu s'affiche et rien n'est enregistré sans confirmation ; les journées déjà notées ne sont jamais écrasées. L'accès est en lecture seule, uniquement à cette demande, jamais en arrière-plan. L'appli n'a pas la permission Internet : les données restent sur le téléphone, ne sont envoyées ni au développeur ni à un tiers et ne servent pas à la publicité.

Texte à copier pour `READ_HEALTH_DATA_HISTORY` (anglais) :

> Cycle estimates need several past cycles. Without history access, Health Connect only returns the 30 days before the permission was granted, which is usually a single period. History access is used only for the user-initiated import of menstruation records described above. It is optional: if the user declines, the import still works on the last 30 days.

Traduction française :

> Les estimations du cycle demandent plusieurs cycles passés. Sans accès à l'historique, Health Connect ne donne que les 30 jours qui précèdent l'autorisation, soit en général une seule période de règles. Cet accès ne sert qu'à l'import des règles demandé par la personne, décrit ci-dessus. Il est facultatif : en cas de refus, l'import fonctionne sur les 30 derniers jours.

- [x] L'écran de justification (`HealthRationaleScreen.kt`) décrit bien les deux autorisations (règles et historique facultatif au-delà de 30 jours), en lecture seule et à la demande, en cohérence avec la déclaration ci-dessus.

### Vidéo de démonstration

La documentation consultée ne l'exige pas ; la préparer quand même, au cas où la console ou l'examinateur la demande. Une minute environ, téléphone de test, données inventées uniquement, lien YouTube non répertorié.

1. Montrer dans une appli source (ou l'outil Health Connect Toolbox) trois ou quatre périodes de règles fictives, dont une de plus de 30 jours.
2. Ouvrir Lunaison, puis Réglages > Mes données > Importer mon historique > Health Connect.
3. Montrer la demande d'autorisation (lecture des règles, puis historique) et l'accepter.
4. Montrer l'aperçu, confirmer, puis les périodes importées dans le calendrier.
5. Ouvrir Health Connect, ouvrir le lien de confidentialité de Lunaison, puis retirer l'autorisation.

## Sécurité des données

- [ ] « L'appli collecte-t-elle ou partage-t-elle des données utilisateur ? » : **Non**. Le formulaire et l'URL de confidentialité restent obligatoires.
- [ ] Ce qui justifie ce « non » ([définitions Google](https://support.google.com/googleplay/android-developer/answer/10787469)) : pas de permission Internet ; les données Health Connect sont traitées sur l'appareil ; le partage et les exports sont déclenchés par la personne.
- [ ] Sauvegarde : désactivée par défaut, le fichier est chiffré par une phrase secrète que seule la personne détient avant d'aller dans le dossier choisi ou dans son compte Google (Android 12 ou plus). Google ne demande pas de déclarer les données chiffrées de bout en bout.
- [ ] Revoir cette réponse si une bibliothèque avec accès réseau est ajoutée. Vérifier dans l'App Bundle Explorer, onglet des autorisations, qu'aucune autorisation `INTERNET` ou `AD_ID` n'apparaît.

## Public cible et contenu

- [ ] Tranches d'âge : **13 à 15, 16 à 17, 18 ans et plus**.
- [ ] Ne cocher aucune tranche de moins de 13 ans : cela soumettrait l'appli au règlement Familles ([aide Google](https://support.google.com/googleplay/android-developer/answer/9867159)), alors qu'elle n'est pas conçue pour des enfants. Garder une fiche sans codes enfantins.
- [ ] Classification du contenu (questionnaire IARC) : répondre fidèlement. L'appli contient des schémas anatomiques (dont la vulve), des informations sur la contraception et le suivi de la vie intime, à visée éducative ; pas de violence, de jeux d'argent, d'achats, d'échanges entre utilisateurs dans l'appli ni de partage de position.
- [ ] Publicités : **Non**. Identifiant publicitaire : **Non**. Accès à l'appli : tout est accessible sans compte ni code. Appli gouvernementale et fonctions financières : **Non**.

## Pages mémoire de 16 Ko

À partir du 1er février 2027, les mises à jour qui ne les prennent pas en charge ne pourront plus être publiées ([guide Android](https://developer.android.com/guide/practices/page-sizes)). L'appli embarque des bibliothèques natives (SQLCipher, CameraX).

- [ ] Play Console > App Bundle Explorer > choisir le dernier bundle : aucune alerte sur les pages de 16 Ko.
- [ ] En cas d'alerte, relever la bibliothèque citée avant toute promotion.

## Test fermé avant la production

- [ ] Compte développeur **personnel** créé après le 13 novembre 2023 : au moins 12 testeurs inscrits sans interruption pendant les 14 derniers jours, puis demande d'accès à la production depuis le tableau de bord (examen en 7 jours ou moins en général) ([aide Google](https://support.google.com/googleplay/android-developer/answer/14151465)).
- [ ] Compte **organisation** : la page de Google ne vise que les comptes personnels ; vérifier le type de compte dans la console.
