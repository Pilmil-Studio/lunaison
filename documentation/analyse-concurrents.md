# Analyse concurrentielle : Euki, drip., Clue et Flo

Ce document compare factuellement le positionnement produit, la confidentialité et les fonctionnalités de Lunaison face à quatre applications de référence : Euki, drip., Clue et Flo.

Aucun chiffre de part de marché non sourcé n'est repris ici. La comparaison porte uniquement sur les capacités publiques et les choix d'architecture vérifiables.

## Synthèse comparative

| Domaine | Lunaison | Euki | drip. | Clue | Flo |
|---|---|---|---|---|---|
| Modèle économique | Libre (MPL-2.0), gratuit, sans publicité | Libre / associatif, gratuit | Libre (GPL-3.0), gratuit | Freemium / abonnement | Freemium / abonnement |
| Compte et Internet | Aucun compte, zéro permission réseau | Aucun compte, stockage local | Aucun compte, stockage local | Compte requis, synchronisation serveur | Compte requis, synchronisation serveur |
| Chiffrement local | SQLCipher (Android), FileProtection Complete (iOS), sauvegarde `.pilmil` AES-256-GCM | PIN et contenu local | Données locales sans serveur | Chiffrement côté serveur selon politique éditeur | Chiffrement côté serveur et mode anonyme limité |
| Symptothermie (2 critères glaire + température) | Aspect + sensation vulvaire + température basale (opt-in, sans valeur contraceptive) | Suivi basique des symptômes | Suivi symptothermique complet (température, glaire 2 critères, col) | Température optionnelle selon offre | Température et symptômes, orienté prévision |
| Cycles irréguliers / variabilité | Mode irrégulier sans prévision forcée + vue descriptive 6 à 12 cycles | Suivi simple sans algorithme prédictif intrusif | Suivi libre sans prédiction imposée | Mode périménopause / suivi dédié payant | Rapports et contenus périménopause payants |
| Discrétion / widget | PIN principal, leurre, effacement rapide, mode discret, widget discret 1 appui respectant le PIN | Écran d'effacement rapide / leurre | Notifications discrètes | Widget standard | Widget et notifications personnalisables |
| Portabilité et imports | Export `.pilmil` chiffré (Android ↔ iOS) et CSV ; import Calendrier, Clue, Flo (JSON/CSV), drip. (CSV), Apple Santé, Health Connect | Export local limité | Export/import CSV | Export GDPR / JSON | Export GDPR / JSON ou CSV |
| Ton éditorial | Sobre, prudent, non culpabilisant, aucune série à maintenir | Inclusif, neutre, informatif | Sobre, scientifique, sans injonction | Scientifique, incitations abonnement | Éducatif mais forte incitation commerciale |

## Forces retenues et écarts comblés

Face à **drip.**, l'écart principal concernait l'observation symptothermique complète : Lunaison propose désormais la saisie facultative de la glaire cervicale sur deux critères (aspect et sensation vulvaire), stockée de manière rétrocompatible sans rupture de schéma, croisée avec la montée thermique dans une synthèse prudente et non contraceptive.

Face à **Clue** et **Flo**, l'écart principal concernait la lecture de la variabilité sur plusieurs cycles (notamment en périménopause ou avec des cycles naturellement irréguliers) : Lunaison affiche une vue descriptive sur 6 ou 12 cycles (plage min–max, médiane, écarts consécutifs ≥ 7 jours, tendance sobre, comptage des symptômes vasomoteurs déclarés) sans poser de diagnostic ni imposer de prévision trompeuse.

Face à **Euki**, Lunaison conserve un positionnement exigeant sur la confidentialité locale (code PIN principal, code leurre en mémoire, effacement rapide, notifications neutres, absence de permission réseau) et y ajoute un widget d'écran d'accueil discret avec saisie rapide en 1 appui qui masque toute donnée intime et refuse toute écriture directe dès que le verrouillage PIN, le mode discret ou le verrouillage système est actif.

Sur la **portabilité**, Lunaison complète les importeurs existants (Calendrier des règles, drip. CSV, Clue JSON/ZIP, Apple Santé XML/ZIP, Health Connect, HealthKit) par un importeur Flo (JSON et CSV) 100 % local passant systématiquement par `ImportPreview` et `applyImport` sans écrasement des journées déjà notées.

## Limites assumées et ce qui reste hors périmètre

- Lunaison n'est ni un dispositif médical ni une méthode de contraception : aucune règle d'exception symptothermique n'est automatisée (volontairement conservateur).
- La position et la fermeté du col de l'utérus (présentes dans drip.) restent hors périmètre tant qu'un besoin utilisateur concret et une relecture dédiée ne les justifient pas.
- Aucune communauté sociale, aucun chatbot médical ni aucune synchronisation cloud propriétaire ne sont ajoutés : ces fonctions contrediraient le principe strict hors ligne.
- La parité iOS reste à confirmer sur iPhone physique pour la biométrie, HealthKit, la caméra QR, les rappels locaux et les échanges `.pilmil` ; la sauvegarde automatique vers un dossier et le widget d'écran d'accueil ne sont pas encore disponibles sur iOS.
