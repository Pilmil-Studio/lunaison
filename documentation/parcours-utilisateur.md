# Parcours utilisateur

Référence pour concevoir et relire les écrans. L'état actuel a été relevé dans `ui/src/commonMain` le 30 décembre 2026 ; les cibles ne sont pas encore implémentées sauf mention contraire.

## Carte

Quatre onglets : Aujourd'hui (`accueil`), Calendrier (`calendrier`), Comprendre (`comprendre`), Réglages (`reglages`). Écrans secondaires : Noter (`jour/{date}`), Tendances (`cycles`), Bilan (`bilan`), Partage (`partage`), Fiche (`fiche/{id}`), Respirer (`respirer`). Le verrou par code et le premier lancement encadrent l'ensemble.

## Trois couches

1. Visible sans défiler : un repère et une action principale.
2. Sur demande, dans la page : section repliée, avec une ligne de résumé factuelle.
3. Écran dédié : analyse, export, réglage fin, sources.

## Écran par écran

| Écran | Couche 1 (cible) | Couche 2 | Couche 3 |
|---|---|---|---|
| Aujourd'hui | Anneau du cycle, une phrase, bouton Noter | Contexte du jour, rappels | Partage, Tendances, Respirer |
| Noter | Règles et Douleur (déjà ouvertes d'office) | Sections activables (déjà repliées, ouvertes si une valeur existe) | Réglage des sections suivies |
| Calendrier | Grille du mois, légende courte | Jour choisi | Tendances, Bilan |
| Tendances | Synthèse des cycles enregistrés | Variabilité et suivi prémenstruel (en `DisclosureSection`), symptothermie (affichée à part, sans repli de ce type) | Bilan, fiches |
| Bilan | Motif et export | Réglages du bilan (déjà en `DisclosureSection`) | Fichier exporté |
| Partage | Besoin à communiquer et aperçu | Détails du partage (besoin du jour en `DisclosureSection`, options repliées par un autre en-tête) | Fiche entourage |
| Comprendre | Accès par situation (cible) | Fiches courtes | Fiche complète, Respirer |
| Réglages | Cinq thèmes : Profil et suivi, Confidentialité, Mes données, Affichage et rappels, À propos | Options du thème | Imports, sauvegardes, comparatif des formats |

## Premières fois

Le premier lancement pose peu de questions et chacune doit pouvoir être passée. Les options avancées restent dans les Réglages. Les états vides disent ce qui manque en une phrase et proposent une action.

## Inspirations

Ces applications servent de repères de conception, pas de modèles à reproduire : Things 3 pour le calme et la hiérarchie typographique, le suivi de cycle d'Apple Santé pour le détail obtenu à la demande, Day One pour la saisie rapide, iA Writer pour la typographie comme structure, Gentler Streak pour le ton sans reproche, Euki et drip pour l'autonomie et la sobriété.

Sont écartés : séries, badges et récompenses, fenêtres promotionnelles, alertes anxiogènes, compte ou service en ligne obligatoire.

## Règles de ton et de forme

Décrire sans diagnostiquer. Ne jamais présenter une pause de saisie ou une irrégularité comme un échec. Pas de rouge d'alarme. Renvoyer vers un soignant ou la fiche « Quand consulter » quand un repère le justifie. Les règles d'interface Pilmil s'appliquent : surfaces plates sans carte ni ombre, rayons de 4 dp au plus, cibles de 48 dp, texte lisible à `fontScale=2.0`.

## Chantier ergonomie

| Étape | Contenu | Terminé quand |
|---|---|---|
| 1. Réglages | Cinq thèmes repliés, `LunaCard` remplacées par des surfaces séparées par des filets | Aucune option perdue, captures claire, sombre et grande police relues |
| 2. Aujourd'hui | Première hauteur limitée à l'anneau, la phrase et Noter | Vérifié sur un écran de 360 × 640 dp |
| 3. Noter | Vérifier que le bouton Enregistrer reste entier au-dessus de la barre de gestes | Capture sur émulateur avec navigation par gestes |

À vérifier aussi avant l'étape 2 : la disposition réelle d'Aujourd'hui sur petit écran, qui n'a pas été mesurée pour ce document.
