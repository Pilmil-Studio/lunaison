# Lunaison

[English](README.md) · **Français**

<p align="center">
  <img src="docs/marketing/out/fr/readme_banner.png" alt="Lunaison — Votre cycle reste chez vous. Sans compte, hors ligne." width="100%">
</p>

[![CI](https://github.com/Pilmil-Studio/lunaison/actions/workflows/ci.yml/badge.svg)](https://github.com/Pilmil-Studio/lunaison/actions/workflows/ci.yml)
[![Version](https://img.shields.io/github/v/release/Pilmil-Studio/lunaison?label=Version)](https://github.com/Pilmil-Studio/lunaison/releases/latest)
[![Licence : MPL 2.0](https://img.shields.io/badge/Licence-MPL_2.0-brightgreen.svg)](LICENSE)
[![Réseau : 100 % Hors ligne](https://img.shields.io/badge/R%C3%A9seau-100%25%20Hors%20ligne-4A2C4F.svg)](app/src/main/AndroidManifest.xml)
[![Plateformes : Android | iOS](https://img.shields.io/badge/Plateformes-Android%20%7C%20iOS-blue.svg)](https://lunaison.pilmil.org/)
[![Langues : 6](https://img.shields.io/badge/Langues-FR%20%7C%20EN%20%7C%20DE%20%7C%20ES%20%7C%20PL%20%7C%20UK-6B4C72.svg)](#couverture-par-langue)

Suivi du cycle menstruel, libre et sans compte. Pour noter ses règles, ses symptômes et son humeur, comprendre ce qui se passe à chaque phase, savoir quand arrivent les prochaines règles, et prévenir son ou sa partenaire si on le souhaite.

Lunaison est une appli gratuite et libre (MPL-2.0, Android et iOS), sans publicité, sans traceur et **sans accès à Internet**. Tout reste sur le téléphone.

**[Site de Lunaison](https://lunaison.pilmil.org/)** · **Google Play** (bientôt) · **App Store** (bientôt) · **[Télécharger l'APK](https://github.com/Pilmil-Studio/lunaison/releases/latest)** · [Pour les professionnels de santé](https://lunaison.pilmil.org/professionnels.html) · [Sources médicales](https://lunaison.pilmil.org/sources.html) · [Confidentialité](https://lunaison.pilmil.org/confidentialite.html) · [Contribuer](CONTRIBUTING.md) · [Sécurité](SECURITY.md)

**Avant la sortie sur Google Play :** [rejoindre le test interne](https://play.google.com/apps/internaltest/4699280816823618019) (réservé aux personnes déjà ajoutées à la liste de testeurs : [comment devenir testeur ou testeuse](https://lunaison.pilmil.org/testeur.html)).

[Aperçu](#aperçu) · [Ce que fait l'appli](#ce-que-fait-lappli) · [Parti pris](#parti-pris) · [Vie privée](#vie-privée) · [Technique](#technique)

## Ce que fait l'appli

- **Noter ses journées en quelques secondes** : flux, douleur (décrite par son effet), symptômes (8 symptômes courants affichés par défaut, plus symptômes cliniques dédiés aux douleurs pelviennes, à l'endométriose et à la périménopause), humeurs, prise de contraception, médicaments, glaires et pertes (dont des pertes inhabituelles à signaler en consultation), température basale et poids facultatifs, note personnelle. **Une saisie qui s'adapte à chacun** : Règles et Douleur sont toujours là, les autres sections s'activent ou se masquent via « Choisir ce que je note » (en bas de la saisie et dans Réglages > Ma situation), par profil. Sans choix, des valeurs par défaut tiennent compte de la situation, de l'âge, du suivi des signes d'ovulation et des rappels ; les sections se rangent dans l'ordre de ce que vous notez le plus sur 60 jours, et une section qui contient déjà une valeur n'est jamais cachée. **Ruban des 7 derniers jours sur l'accueil** pour visualiser ses journées récentes et compléter un jour oublié en un tap.
- **Prévoir les règles et s'adapter à chaque étape de vie** : une date estimée et une plage plausible calculées sur vos derniers cycles, une **situation** en choix unique, à l'accueil puis dans Réglages > Ma situation (cycle habituel, cycles irréguliers pour la périménopause, le SOPK ou l'arrêt de pilule, contraception en continu, enceinte, après une grossesse, ou « je préfère ne pas dire »), qui règle les prévisions : plages élargies sans alerte de retard, ou prévisions en pause. Une estimation de la fenêtre fertile existe pour les adultes qui l'activent dans les réglages. Elle est désactivée par défaut, n'est jamais proposée aux moins de 18 ans, est souvent fausse et ne remplace pas une contraception.
- **Contexte du jour, rappel de protection, après une grossesse** : étiquettes facultatives (malade ou fièvre, nuit courte, alcool la veille, voyage, stress inhabituel, réveil à une heure inhabituelle), comptées dans le bilan pour soignant, présentes dans le CSV (dernière colonne `tags`) et dans la sauvegarde `.pilmil` ; celles qui faussent une température sont signalées à la saisie, l'analyse de température est branchée à part. Rappel de changement de protection facultatif, désactivé par défaut (tampon 6 h, coupe ou disque 6 h, serviette 6 h, réglable de 2 à 12 h) : bouton « Protection mise » sur l'accueil pendant les règles, une seule notification neutre (« Lunaison », « Vous avez un rappel. »). À la fin du mode grossesse, Lunaison demande la date de fin (aujourd'hui par défaut, ni future ni antérieure à la date de départ), propose de garder les prévisions en pause jusqu'aux prochaines règles (avec un repère sur l'allaitement seulement après une naissance), puis de les reprendre avec le mode cycles irréguliers au premier saignement noté après cette date.
- **Comprendre la phase en cours et les quatre phases** : ce qui se passe dans le corps, ce qui aide, et ce qui revient chez soi pendant chacune des quatre phases d'après les cycles précédents.
- **Préparer un bilan de consultation à afficher ou à exporter en PDF** : accessible en un tap depuis l'onglet Calendrier, rubrique Bilan (`HealthReportPdf`). Durée médiane et régularité des 6 derniers cycles (repères FIGO/ACOG), durée des règles, jours de douleur modérée ou forte, saignements hors règles, **repères douleurs et endométriose sur 30, 60 ou 90 jours (les 5 « D »)** et symptômes récurrents, prêt à montrer ou partager en consultation.
- **Un conseil sourcé par jour et une minute de respiration guidée** : le conseil change chaque jour selon la phase et répond en priorité à ce qui a été noté ; un exercice de respiration abdominale (4 s / 6 s) aide à relâcher les crampes ou la tension prémenstruelle.
- **Repérer ce qui mérite un avis médical** : douleurs fortes répétées, règles de plus de 8 jours, règles abondantes répétées (repères du NHS), cycles hors des repères, saignements entre les règles, absence de règles, retard prolongé. Jamais un diagnostic.
- **Lire des fiches sourcées et schémas anatomiques** : cycle, douleurs, alimentation, syndrome prémenstruel, quand consulter, contraception, **endométriose, SOPK, adénomyose, périménopause**, limites des prévisions, fiche pour l'entourage, ainsi que des schémas anatomiques (appareil reproducteur et vulve).
- **Migration et import de données sans serveur** : import direct des sauvegardes de l'application *Calendrier des règles* (archives ZIP protégées par mot de passe ou JSON) et fichiers CSV Lunaison, analysés et reconstitués en local sans envoyer le moindre octet sur Internet. Deux sources s'y ajoutent, toujours à la demande : **Health Connect** (Android, lecture seule des règles écrites par d'autres applis) et l'**export Clue** (expérimental : archive ZIP protégée par ZipCrypto, fichier `.json` ou ancienne sauvegarde `.cluedata` ; une archive chiffrée en AES est refusée avec le conseil de la décompresser d'abord). **Tous les imports** (Calendrier des règles, CSV Lunaison, Health Connect, Clue) affichent d'abord un **aperçu** (jours, cycles, période couverte) et demandent confirmation ; ils **n'écrasent jamais** une journée déjà notée dans Lunaison, et la situation de départ du Calendrier ne complète que les champs encore vides. Seule la restauration volontaire d'une sauvegarde chiffrée `.pilmil`, qui demande une confirmation explicite, remplace les données du téléphone. Voir [documentation/pistes.md](documentation/pistes.md).
- **Rappels discrets** : avant les règles, pour noter sa journée, ou chaque jour pour sa contraception ou son traitement, toujours neutres sur l'écran verrouillé (« Lunaison »).
- **Partager avec un ou une partenaire, par message ou par QR Code** (18 ans et plus) : préparation de messages dans la messagerie choisie, conseils de soutien concrets pour le ou la partenaire, et partage direct des estimations par **QR Code** (affiché et scanné dans l'appli) ou par le menu de partage d'Android (SMS, Signal, WhatsApp…), d'un téléphone à l'autre sans passer par un serveur. Par défaut, le code partage la plage des prochaines règles sans historique ; vous pouvez y inclure vos dernières règles, et une pause des prévisions est transmise comme « en pause », sans raison. Une grossesse n'est indiquée que si vous activez l'interrupteur. Le ou la partenaire voit toujours la date du partage, et un avertissement quand elle est plus ancienne que votre durée de cycle habituelle. Cette option et la pause demandent une version récente de Lunaison chez le ou la partenaire.

- **Plusieurs profils sur un même téléphone** (jusqu'à 6, par exemple un parent et ses ados) : chaque personne a sa propre base de données locale, ses repères et son historique, avec un sélecteur discret sur l'accueil. Le code d’entrée dans l’application, le thème et les rappels sont communs. Chaque profil secondaire peut avoir son propre code supplémentaire. Tant qu’un tel code est actif, les copies manuelles sont individuelles. Les sauvegardes automatiques déjà configurées continuent à inclure tous les profils, sans leurs codes. Sur Android, la copie individuelle chiffrée permet de restaurer un seul journal dans un nouveau profil ou de remplacer le profil actif. Elle exclut les contacts et les calendriers partenaires. Utilisez les boutons dédiés aux profils pour la restaurer.
- **Mode grossesse** : semaines d'aménorrhée et trimestre, date prévue d'accouchement (41 semaines d'aménorrhée, SA, convention française ; 40 semaines dans les autres langues), saisie par la date des dernières règles ou par la date donnée par l'échographie, prochain repère du suivi en France (échographies, déclaration, streptocoque B, congé maternité). Les prévisions de règles sont en pause pendant la grossesse ; un saignement noté invite à demander un avis. La fin de grossesse se déclare en trois choix, avec une date de fin et sans rien enregistrer du motif.
- **Personnalisation, code PIN et widget d'accueil** : 4 palettes de couleurs (clair et sombre), verrouillage facultatif par code à 4 chiffres (avec masquage dans les applications récentes) et widget d'accueil discret. Deux codes facultatifs en plus : un **code leurre**, qui ouvre l'appli sur des données factices tenues en mémoire, et un **code d'effacement rapide**, qui efface toutes les données de tous les profils. Les trois codes sont forcément différents et ne figurent jamais dans une sauvegarde.

Lunaison n'est **ni un dispositif médical ni une méthode de contraception**.

## Aperçu

<table>
  <tr>
    <td align="center"><img src="docs/captures/accueil.png" width="220" alt="Accueil : phase du cycle, prochaines règles estimées, conseil du jour et bouton Noter aujourd'hui"><br>Accueil</td>
    <td align="center"><img src="docs/captures/journee.png" width="220" alt="Ma journée : pastilles pour le flux, la douleur, les symptômes et l'humeur"><br>Ma journée</td>
    <td align="center"><img src="docs/captures/calendrier.png" width="220" alt="Calendrier mensuel des règles et des journées notées"><br>Calendrier</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/comprendre.png" width="220" alt="Comprendre : bilan des cycles, quatre phases et fiches médicales sourcées"><br>Comprendre</td>
    <td align="center"><img src="docs/captures/fiche_douleurs.png" width="220" alt="Fiche sourcée sur les règles douloureuses avec niveau de preuve et références"><br>Fiche sourcée</td>
    <td align="center"><img src="docs/captures/partage.png" width="220" alt="Partage partenaire par message ou QR Code hors-ligne"><br>Partage partenaire</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/reglages.png" width="220" alt="Réglages : situation, rappels discrets, données et sauvegarde, apparence"><br>Réglages</td>
    <td align="center"><img src="docs/captures/accueil_sombre.png" width="220" alt="Accueil en thème sombre chaud"><br>Thème sombre</td>
    <td align="center"><img src="docs/captures/bienvenue.png" width="220" alt="Écran de bienvenue sans création de compte"><br>Bienvenue</td>
  </tr>
</table>

Les captures sont générées automatiquement à partir du code des écrans à chaque modification.

## Parti pris

- **Pas de permission Internet** : l'application ne demande aucun accès réseau à Android (seules la caméra, pour scanner un QR Code de partenaire, et la lecture des règles dans Health Connect, uniquement si vous lancez cet import, peuvent être demandées). Vos dates de règles, symptômes et notes restent sur votre téléphone.
- **Tout est inclus d'emblée** : le mode périménopause, le bilan de consultation, les signes d'ovulation et le partage partenaire sont accessibles sans abonnement.
- **Un ton posé, sans couleur rouge** : un retard ou un symptôme inhabituel est expliqué simplement avec ses références médicales.
- **Aucun compteur de régularité** : oublier de noter quelques jours est normal et n'empêche pas l'application de fonctionner.

## Pourquoi Lunaison est gratuite

Lunaison est née d'un besoin de ma compagne : suivre son cycle plus facilement, et me permettre de l'accompagner au quotidien. Les applications existantes réservent souvent leurs fonctions utiles à un abonnement, ou se financent avec les données de leurs utilisatrices, alors que ce sont parmi les plus intimes qui soient. Lunaison fait l'inverse : elle est gratuite, libre, fonctionne sans Internet et garde tout sur le téléphone.

L'appli reste au strict nécessaire. Ce qu'elle ne dit pas elle-même, d'où viennent ses repères et pourquoi elle est faite ainsi, est expliqué dans [Sources et choix de conception](https://lunaison.pilmil.org/sources.html).

## Vie privée

- Aucune permission Internet, aucun SDK tiers, aucun compte.
- **Aucune sauvegarde dans le nuage par défaut** (`pilmil-core`) : les données de santé ne passent par aucun serveur. La base Android est chiffrée au repos (SQLCipher, clé protégée par le Keystore, voir [documentation/chiffrement.md](documentation/chiffrement.md)) et ne part dans aucune sauvegarde ni aucun transfert. Sont disponibles l'export et l'import **CSV Lunaison** (en-tête et valeurs identiques dans toutes les langues), et, sur Android seulement, la **sauvegarde chiffrée complète `.pilmil`** (AES-256-GCM, mot de passe de votre choix : journal et réglages, sans le code PIN) avec restauration qui remplace les données du téléphone, une **sauvegarde automatique** de ce même fichier dans un dossier que vous choisissez (phrase secrète de votre choix, conservée sur le téléphone sous la protection du Keystore, sans Internet ni compte), et l'**import direct des archives de l'application Calendrier des règles**, traités 100 % localement. Sur Android 12 ou plus, vous pouvez en plus laisser Android copier ce seul fichier chiffré dans votre compte Google (désactivé par défaut) ; la base et les clés n'en font jamais partie.
- **Verrouillage par code PIN** avec temporisation anti-bruteforce (`PinThrottle`) et masquage dans les applications récentes.
- Le sélecteur de contacts du système donne accès au seul contact choisi, sans autorisation sur le carnet d'adresses.
- Effacement complet en un geste.

## Technique

Kotlin Multiplatform, Compose Multiplatform, Material 3, Room KMP (`sqlite-bundled`), WorkManager (Android), iOS (`iosApp/`). Android `minSdk 26`, `targetSdk 36`.

L'appli est disponible en **6 langues** (`fr`, `en`, `pl`, `uk`, `es`, `de`), selon la langue du téléphone. Les textes d'interface passent par `tr()` dans `:core:model`, et les fiches ont un fichier par langue dans `:core:content`, vérifié par les tests.

### Couverture par langue

<!-- couverture-langues:debut -->
| Langue | Textes de l'appli (`tr`) | Fiches Comprendre | Chaînes Android | Couverture |
|---|---|---|---|---|
| Français | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |
| Anglais | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |
| Polonais | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |
| Ukrainien | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |
| Espagnol | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |
| Allemand | 1517 / 1517 (100 %) | 10 / 10 | 4 / 4 | **100 %** |

1 texte(s) affiché(s) en dur hors `tr`, donc jamais traduit(s).
Un texte non traduit s'affiche en anglais. Tableau produit par `scripts/couverture-langues.py`.
<!-- couverture-langues:fin -->

Ce que le tableau ne mesure pas :

| | Français | Anglais | Polonais | Ukrainien | Espagnol | Allemand |
|---|---|---|---|---|---|---|
| Fiche Google Play | oui | oui | oui | oui | oui | oui |
| Site | complet | complet | accueil seul | accueil seul | accueil seul | accueil seul |
| Politique de confidentialité | oui | oui | non | non | non | non |
| Relecture par une personne native | oui | à faire | à faire | à faire | à faire | à faire |

Les traductions polonaise, ukrainienne, espagnole et allemande ont été écrites avec l'aide d'une IA et n'ont pas encore été relues par des natifs.

```
:app                 Coque Android, navigation, rappels WorkManager, widget, intégration pilmil-core
:ui                  Interface Compose Multiplatform partagée (Android + iOS : Accueil, Ma journée, Calendrier, Comprendre, Partage, Réglages, bilan PDF)
:core:model          Journée notée et langues supportées (KMP commonMain)
:core:cycle          Moteur : repérage des règles, prévision adaptative, corrélation de symptômes, phases, signaux, rappels (KMP commonMain, testé)
:core:content        Fiches (6 langues), conseils par phase, messages de partage, sources (KMP commonMain, testé)
:core:data           Base Room KMP locale (Android + iOS), migrations non destructives, chiffrement PIN + PinThrottle
:core:designsystem   Thème, 4 palettes WCAG AA, police Atkinson Hyperlegible, composants accessibles (KMP)
:screenshots         Tests de captures d'écran
iosApp               Coque Xcode / SwiftUI iOS
```

Les règles du moteur et leurs références sont dans [`CycleConfig.kt`](core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/CycleConfig.kt). Les sources des contenus et les choix de conception sont dans [documentation/sources.md](documentation/sources.md), publié sur le site : [Sources et choix de conception](https://lunaison.pilmil.org/sources.html). Après une modification, régénérer la page avec `python3 scripts/site-sources.py`.

Tests : `./gradlew test`. Construction : `./gradlew :app:assembleDebug`.

## Du même atelier (Pilmil Studio)

- **[Sommelle](https://github.com/Pilmil-Studio/sommelle)** : accompagnement de l'insomnie chronique par la TCC-I en 6 à 8 semaines, gratuit, libre et sans accès à Internet.
- **[Respire](https://github.com/Pilmil-Studio/respire)** : une courte pause de respiration avant les applications que l'on ouvre par réflexe, avec filtre des Reels et Shorts.
- **[Sauve](https://github.com/Pilmil-Studio/sauve)** : premiers secours « anti-panique », gratuit, libre et sans accès à Internet, avec guidage vocal et haptique mains libres.
- **[Sillon](https://github.com/Pilmil-Studio/sillon)** : potager vivant et calendrier agronomique indexé sur la date des dernières gelées, gratuit, libre et sans accès à Internet.
- **[Fredonne](https://github.com/Pilmil-Studio/fredonne)** : saisie mélodique, écoute acoustique hors-ligne et transposition, gratuit, libre et sans accès à Internet.

## Pistes envisagées

Les fonctions étudiées mais pas encore réalisées sont décrites dans [documentation/pistes.md](documentation/pistes.md).

## Contact et licence

Contact : [contact@pilmil.org](mailto:contact@pilmil.org). Distribuée sous licence [Mozilla Public License 2.0](LICENSE) (MPL-2.0) : vous pouvez l'utiliser, l'étudier, la modifier et la redistribuer ; les fichiers que vous modifiez doivent rester publiés sous la même licence, avec leur code source.

## Note sur le développement

Le code de Lunaison a été développé avec l'aide d'un assistant IA (Claude, d'Anthropic) : l'application elle-même n'embarque aucune intelligence artificielle, tous les contenus de santé sont rédigés et vérifiés à partir des sources publiques (HAS, NHS, CNGOF, INSERM), le moteur du cycle est purement déterministe et couvert par des tests automatiques, et je maintiens personnellement le projet en répondant moi-même aux tickets et aux messages.
