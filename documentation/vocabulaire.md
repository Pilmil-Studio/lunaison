# Guide de vocabulaire — Lunaison

Ce guide fixe le registre de mots à utiliser selon la surface, dans la continuité de `core/content/.../PhaseLabels.kt`.

## Les 4 niveaux

1. **Grand public** (Google Play, App Store, accueil du site, saisie quotidienne, onboarding) : langage courant uniquement, phrases courtes orientées usage concret. Zéro acronyme médical ni cryptographique.
2. **Pédagogie et réglages** (guides, FAQ, réglages, sauvegarde, symptothermie) : langage courant **en premier**, terme médical ou technique **entre parenthèses** quand il aide la personne à reconnaître le mot chez un médecin ou ailleurs.
3. **Soignants et bilan médical** (`docs/professionnels.html`, `ReportText.kt`, PDF de consultation, `references.html`) : vocabulaire clinique exact (FIGO, ACOG, ESHRE, HAS, les 5 « D », dysménorrhée, phase lutéale), avec une glose courte pour que la patiente puisse relire son propre bilan.
4. **Public technique et mentions légales** (GitHub, F-Droid, Show HN, pied de page, bloc technique de `confidentialite.html`) : `logiciel libre (open source, MPL-2.0)`, `AES-256-GCM`, `INTERNET`, `CSV/JSON/ZIP`.

## Transparence : « code ouvert », « open source » ou « libre »

- **Accroche grand public** : toujours commencer par le bénéfice concret (*« Sans compte, sans pub, sans Internet. Vos notes restent sur votre téléphone. »*).
- **Site et boutiques (FR)** : *« code ouvert (open source) : tout le monde peut vérifier ce qu'elle fait »*.
- **Boutiques et site (EN)** : *« open source »*.
- **À propos, GitHub, F-Droid, mentions légales** : *« logiciel libre (open source, licence MPL-2.0) »*.
- **Éviter en grand public** : `auditable`, `déterministe`, `zéro pisteur`, `permission réseau`, `MPL-2.0` seul, `FOSS`.

## Sécurité et fichiers

| À éviter en grand public | À utiliser |
|---|---|
| `Code PIN leurre` | `Code discret (ouvre un faux journal)` |
| `Code d'effacement rapide` | `Code d'urgence (efface tout)` |
| `phrase secrète` | `mot de passe` |
| `chiffré AES-256-GCM (format v1)` | `protégé par mot de passe` (précision technique en second niveau) |
| `Tableau CSV (en clair)` | `Fichier tableur CSV (non protégé)` |
| `Health Connect / HealthKit` seul | `Données Santé (Health Connect / Apple Santé)` |

## Santé et cycle

| À éviter seul en Niveau 1 / 2 | À utiliser |
|---|---|
| `phase folliculaire` / `phase lutéale` | `après les règles` / `avant les règles` (terme médical entre parenthèses dans les titres) |
| `involution du corps jaune` / `maturation folliculaire` | description simple de l'évolution jour par jour |
| `endomètre` / `muqueuse utérine` seul | `paroi de l'utérus (endomètre)` |
| `glaire cervicale` seul | `pertes blanches (glaire cervicale)` |
| `température basale` seul | `température au réveil` |
| `symptothermie` seul | `suivi température et glaire (symptothermie)` |
| `douleurs pelviennes` seul | `douleurs du bas-ventre (pelviennes)` |
| `les 5 « D »` / `FIGO/ACOG` en fiche boutique | `bilan des 90 derniers jours (douleurs, saignements, impact quotidien)` |

Les mentions légales obligatoires (`dispositif médical`, `contraception`, `moins de 18 ans`, lecture seule `Health Connect`) restent exactes.
