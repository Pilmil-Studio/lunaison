# Guide utilisateur — Lunaison

Lunaison est une application de suivi du cycle menstruel et de santé gynécologique 100 % hors-ligne, sans compte, sans publicité et sans accès réseau.

---

## 1. Premier lancement (`OnboardingScreen`)

L'accueil se déroule en **6 étapes** :
1. **Bienvenue** (`WELCOME`) : une phrase de confidentialité (*« Vos données restent sur ce téléphone : pas de compte, pas de serveur. »*) suivie de *En savoir plus*, qui déplie les trois puces détaillées. L'avertissement « ni un dispositif médical ni une méthode de contraception » reste visible sans dépliage, en petit. Puis la question *« Que voulez-vous faire ? »* avec trois grands choix :
   - *Suivre mon cycle* ;
   - *J'ai déjà des données*, qui ouvre un petit choix entre *importer depuis une autre appli* (CSV Lunaison ou sauvegarde ZIP chiffrée / JSON de *Calendrier des règles*) et *restaurer une sauvegarde* Lunaison (`.pilmil`) ;
   - *Je suis partenaire* (scan d'un QR Code ou lecture d'un jeton `LUNA1:...` par SMS).
   Une sauvegarde retrouvée automatiquement sur le téléphone reste proposée d'emblée (*Restaurer la sauvegarde retrouvée*).
2. **Âge** (`AGE`) : *Moins de 18 ans* ou *18 ans ou plus* (adapte les repères de durée normale de cycle — 21 à 45 j à l'adolescence vs 24 à 38 j à l'âge adulte — et réserve le partage partenaire aux personnes majeures).
3. **Situation** (`SITUATION`, facultative) : choix unique entre *Cycle habituel*, *Cycles irréguliers (périménopause, SOPK, arrêt de pilule)*, *Contraception en continu (pas de règles attendues)*, *Enceinte*, *Après une grossesse* et *Je préfère ne pas dire*. *Passer* vaut *Je préfère ne pas dire* au premier lancement. Avant 18 ans, seuls *Cycle habituel*, *Cycles irréguliers*, *Contraception en continu* et *Je préfère ne pas dire* sont proposés, avec la phrase *« Les premières années, des cycles de 21 à 45 jours sont courants. »* (la plage du moteur pour les moins de 18 ans). *Enceinte* demande la date de départ (dernières règles ou date prévue), *Après une grossesse* la date de la naissance ou de la fin de grossesse. *Enceinte* et *Contraception en continu* sautent l'écran suivant, comme un historique importé.
4. **Cycle habituel** (`CYCLE`) : date des dernières règles (jusqu'à 120 jours en arrière), durée habituelle du cycle (18–60 j, défaut 28 j) et des règles (2–10 j, défaut 5 j), avec option *« Je ne sais pas »*. Sans date, un bouton *« Je ne m'en souviens pas »* passe l'étape (comme *« Passer »*) ; l'accueil invite alors à noter les prochaines règles.
5. **Verrouillage par code PIN** (`LOCK`) : création facultative d'un code à 4 chiffres (`PinSetupDialog`). Lorsqu'il est actif, les captures d'écran et l'aperçu dans les applications récentes sont bloqués (`FLAG_SECURE`).
6. **Rappels** (`REMINDERS`) : activation des notifications locales discrètes (intitulé neutre « Lunaison » sur écran verrouillé).

---

## 2. Navigation principale (4 onglets dans `LunaisonApp`)

### 1. Aujourd'hui (`HomeScreen`)
- **Ruban des 7 derniers jours** (`RecentDaysStrip`) : accès direct pour compléter ou relire une journée récente.
- **Carte centrale du cycle** (`CycleCard`) : jour du cycle, phase en cours en langage courant (*Règles*, *Après les règles*, *Ovulation*, *Avant les règles* ; le terme médical n'apparaît qu'entre parenthèses dans les titres de fiches et dans le bilan pour un soignant), estimation des prochaines règles (ou jours de retard), fenêtre fertile et niveau de probabilité estimée si l'option est activée.
- **Mode partenaire** : si l'appareil suit le cycle d'une partenaire, affiche la phase actuelle et des conseils d'accompagnement adaptés.
- **Mode grossesse** (`PregnancyUi`, `PregnancyCalculator`) : carte avec les semaines d'aménorrhée (SA, écrit en entier à l'écran, + jours), le trimestre (à partir de 14 et 28 SA), la date prévue (41 SA en français, 40 semaines sinon) et le prochain repère du suivi en France. Actions *« Modifier la date »* et *« Fin de grossesse »* (naissance, grossesse arrêtée, simple désactivation ; aucun motif enregistré). Chaque fin demande une date de fin, préremplie à aujourd'hui, refusée si elle est future ou antérieure à la date de départ (`PregnancyEndDateDialog`). Pendant la grossesse, l'interrupteur de pause des prévisions est remplacé par une phrase, le rappel de protection n'est pas proposé et celui déjà posé est annulé. Au-delà de 45 SA, la carte demande si la grossesse est terminée. Seule l'alerte de saignement (14 derniers jours) est évaluée pendant la grossesse.
- **Après une grossesse** : après *« La grossesse s'est arrêtée »*, un message de soutien puis la question *« Garder les prévisions en pause jusqu'à vos prochaines règles ? »* ; après *« Mon bébé est né »*, la même proposition avec un repère sur l'allaitement (HAS, 2019). Si la pause est gardée, `postpartumSince` reçoit la date de fin, et la carte *« Prévisions en pause »* (texte neutre, sans allaitement : le retour des règles varie, l'ovulation peut précéder les premières règles) offre *« Modifier la date »*. Pendant la pause, ni prévision, ni phase, ni fenêtre fertile, ni alerte de cycle, ni rappel de règles (accueil, calendrier, bilan, widget, notifications). Au premier saignement noté strictement après cette date (hors traces), l'accueil propose de reprendre les prévisions avec le mode cycles irréguliers (*« Pas encore »* possible).
- **Protection mise** : bouton discret, visible seulement pendant les règles et si le rappel est activé dans les réglages ; il demande le type (tampon, coupe ou disque, serviette) puis programme une notification neutre. *« Retirée »* l'annule.
- **Actions rapides** : *« Mes règles ont commencé »*, *« Noter ma journée »* (`LogScreen`), *« Partager »* ou *« Prévenir <prénom> »* (`ShareScreen`, adultes, en pleine largeur). Le bouton *« Respirer »* n'est plus permanent : il apparaît dans la carte *« Journée difficile »*, et l'exercice reste accessible dans Comprendre, rubrique *« Soulagement et bien-être »* (carte *« Exercice de respiration »*). Le suivi d'un ou d'une partenaire se démarre depuis Partager (*« Scanner un QR Code (ou SMS) »*) ; les pastilles des partenaires suivis restent en haut de l'accueil.
- **Carrousel à 3 volets** : *« Ma phase »* (la phase en cours et son conseil), *« À venir »* (prévisions sur 7 jours, `UpcomingForecastCard`) et *« Hormones »* (courbes hormonales pédagogiques, `PhaseHormonesCard`).
- **Fiabilité de l'estimation** : la carte du cycle n'affiche qu'une phrase, qui combine le niveau de confiance et le nombre de cycles notés (par exemple « Estimation fondée sur 3 cycles notés ; elle se fiabilise à chaque cycle. »). Le lien discret *« Pourquoi cette plage ? »* ouvre la fiche sur les prévisions. L'analyse des cycles s'ouvre depuis Calendrier > Analyse.
- **Alertes et récapitulatifs** (`AlertCard`, `RecapCard`) : signale les anomalies éventuelles et récapitule le cycle terminé.

### 2. Calendrier (`CalendarScreen`)
- Vue mensuelle navigable par flèches ou balayage tactile (règles, spotting, prévisions en pointillés, indicateurs de saisie).
- Onglets **Analyse** (analyse des cycles, `InsightsScreen`) et **Bilan** (bilan soignant exportable en PDF, `HealthReportScreen`) : c'est le point d'entrée du bilan.

### 3. Comprendre (`LearnScreens`)
- **Schémas anatomiques interactifs** : `CycleVisualGuide`, `HormoneCurvesDiagram`, `InteractiveUterusDiagram`, `VulvaDiagram`.
- **Guides cliniques spécialisés** : Contraception, Endométriose (repères des 5 « D »), SOPK (critères de Rotterdam), Adénomyose, Périménopause (STRAW+10).
- **Fiches documentaires** : douleurs, alimentation, SPM, quand consulter, limites des prévisions. Les quatre filtres (Tout, Cycle & hormones, Douleurs & bien-être, Santé & quotidien) tiennent sur une seule rangée défilante.
- **Exercice de respiration** : carte de la rubrique *« Soulagement et bien-être »* qui ouvre `BreathingScreen`.
- **Vos droits** : fiches du pays choisi, avec un sélecteur compact en tête (*« Pays : France »*, *« Changer »* ; options *« Selon le téléphone »*, pays pris en charge, *« Un autre pays »*). Rien n'est envoyé.

### 4. Réglages (`SettingsScreen`)
- **Ma situation** (en tête des réglages) : tranche d'âge, puis la **situation**, en choix unique, qui remplace les anciens interrupteurs « cycles naturellement irréguliers », « mettre les prévisions en pause » et « mode grossesse ». Le texte explicatif court s'affiche sous le choix actif. *Enceinte* demande la date de départ (dernières règles ou date prévue donnée par l'échographie) et propose ensuite *Modifier la date de départ* et *Terminer le suivi* ; quitter *Enceinte* passe par la date de fin, comme avant. *Après une grossesse* demande la date de naissance ou de fin de grossesse (modifiable) et garde les prévisions en pause jusqu'au premier saignement noté, où l'accueil propose de les reprendre en mode cycles irréguliers. Viennent ensuite l'affichage de la fenêtre fertile (adultes), le suivi des signes d'ovulation (glaire + température basale) et la ligne **Choisir ce que je note**, qui ouvre la fenêtre de choix des sections de la saisie du jour.
- **Rappels** : alerte avant les règles (0 à 7 j), rappel de notation, rappel pilule/traitement.
- **Protections périodiques** : rappel de changement de protection (désactivé par défaut), durée réglable de 2 à 12 h pour le tampon, la coupe ou disque et la serviette ; rappel de la recommandation de l'Anses et lien vers la fiche sur le choc toxique.
- **Discrétion** : code PIN et déverrouillage biométrique ; avec un code actif, **code leurre** (ouvre 4 cycles factices dans une base en mémoire, sans profils ni sauvegarde automatique, oubliés au verrouillage) et **code d'effacement rapide** (même effet que « Tout effacer », tous profils compris, sans confirmation à la saisie ; une explication est à confirmer avant de le choisir). Les trois codes doivent être différents ; couper le code principal coupe les deux autres. Notifications et widget discrets.
- **Mes données** : un seul bloc **Sauvegarde** (sauvegarde chiffrée `.pilmil` et sa restauration, puis sauvegarde automatique vers un dossier de votre choix avec une phrase secrète jamais envoyée nulle part), puis *Venir d'une autre appli* (import CSV, ZIP chiffré, `.pilmil`), l'export CSV (`lunaison.csv`) et, en dernier, *Tout effacer* (irréversible).
- **Profils** : liste, ajout, renommage, suppression.
- **Apparence et langue** : 4 thèmes (*Prune*, *Sauge*, *Océan*, *Terracotta*) ; la langue suit celle du téléphone.
- **À propos** : version, licence, liens, revoir l'accueil, et *Dans la même démarche* (Respire, Sommelle).

---

## 3. Écrans spécialisés

- **Saisie « Ma journée » (`LogScreen`)** : le titre devient *« Journée de Léa »* dès qu'il existe au moins deux profils. *Règles* (*Traces* à *Abondant*) et *Douleur* (évaluée par son impact fonctionnel) sont toujours affichées et en tête. Viennent ensuite, dans l'ordre de ce que la personne note le plus sur les 60 derniers jours (à égalité, l'ordre habituel) : symptômes (courants, puis spécifiques endométriose/périménopause), humeurs, glaires / pertes (courte aide sous le titre, option « Inhabituelles »), pilule & contraception, vie intime et désir, **médicaments** (section à part, utile pour les douleurs), **mesures** (température basale et poids, ensemble), **contexte du jour** (étiquettes : malade ou fièvre, nuit courte, alcool la veille, voyage, stress, réveil inhabituel ; elles servent de contexte au bilan et signalent qu'un relevé de température sera écarté de l'analyse) et note libre (500 car.).
- **« Choisir ce que je note »** : lien discret en bas de la saisie, et ligne équivalente dans Réglages > Ma situation. Une fenêtre propose un interrupteur par section (symptômes, humeur, glaires / pertes, pilule & contraception, vie intime & désir, médicaments, température basale, poids, contexte du jour, note personnelle). Le choix est propre à chaque profil, compris dans la sauvegarde `.pilmil` et dans la base (colonne `logSections`, migration 14 vers 15) ; *Revenir aux valeurs par défaut* efface les choix. Tant qu'une section n'a pas reçu de choix, elle suit une valeur par défaut :
  - *Glaires / pertes* : toujours visible, pour repérer des pertes inhabituelles ;
  - *Température basale* : visible si le suivi des signes d'ovulation est actif ;
  - *Pilule & contraception* : visible en situation « contraception en continu », avec un rappel de pilule ou de traitement actif (profil principal), ou si une contraception a déjà été notée ;
  - *Vie intime & désir* : masquée par défaut avant 18 ans ;
  - *Poids* : masqué par défaut ;
  - les autres sections : visibles.
  Une section qui a une valeur pour le jour affiché est toujours montrée, même masquée : la saisie ne cache jamais une donnée existante, et la fenêtre l'indique. Rien n'est supprimé en masquant une section, ni du CSV, ni du bilan, ni de la sauvegarde.
- **Bilan de santé pour un soignant (`HealthReportScreen`)** : synthèse 1 page exportable en **PDF** avec cases à cocher pour choisir exactement les rubriques partagées en consultation. La rubrique des notes affiche aussi un comptage par étiquette du jour (par exemple « Nuit courte ou agitée : 4 jours »), sans interprétation.
- **Respirer et relâcher (`BreathingScreen`)** : accessible depuis la carte *« Journée difficile »* de l'accueil et depuis Comprendre ; respiration guidée 4 s / 6 s pour la détente pelvienne.
- **Partager (`ShareScreen`)** : messages types, ou onglet *« Mise à jour du suivi »* (synchronisation P2P hors-ligne) par **QR Code / SMS** (`LUNA1:...`, jusqu'à 6 cycles sans aucune note intime). Deux options sont désactivées par défaut : *Seulement la prochaine plage* (aucune règle passée, seulement la plage estimée des prochaines règles) et *Indiquer ma grossesse* (grossesse en cours et terme estimé, proposée seulement en mode grossesse). Chez le ou la partenaire, une grossesse partagée s'affiche comme *« Prévisions en pause »* passé 28 jours après le terme ; après une grossesse, l'écran Partager rappelle qu'un nouveau code la remplace par cette même pause, sans explication. Si vos prévisions sont en pause, le code transmet « Prévisions en pause », sans raison. Ces trois états demandent une version récente de Lunaison chez le ou la partenaire, qui voit toujours la date du partage.
