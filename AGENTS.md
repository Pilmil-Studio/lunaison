# AGENTS.md — Lunaison

Suivi du cycle menstruel libre, sans compte ni Internet, Android et iOS. Données de santé intimes : la confidentialité prime sur tout.

## Structure

```
core/model         modèle de données
core/cycle         prédiction du cycle
core/content       fiches de contenu (sourcées, docs/sources.html)
core/data          Room ; schémas exportés dans core/data/schemas/
core/designsystem, ui, app   interface
screenshots/       captures Paparazzi (sortie dans screenshots/src/test/snapshots/images, copiée dans docs/captures par screenshots.yml)
docs/              site multilingue (fr, de, en, es, pl, uk) ; scripts/couverture-langues.py
specs/             spécifications
```

## Vérification

```sh
./gradlew :core:cycle:jvmTest                     # ciblé : core:model, core:cycle, core:content
./gradlew :core:data:testDebugUnitTest            # ciblé : core:data, core:designsystem, ui
./gradlew test jvmTest --continue                  # comme la CI
./gradlew detekt :app:lintDebug
```

Publication : étiquette `vX.Y.Z`, uniquement sur demande.

## Pièges

- Changement de schéma Room : incrémenter la version, écrire la migration et son test, exporter le schéma. Ne jamais éditer un JSON de `core/data/schemas/` à la main.
- Tests et captures sur données fabriquées uniquement.
- Toute affirmation de santé ajoutée au contenu cite sa source.
- `docs/references.html` est généré depuis `documentation/sources.md` par `python3 scripts/site-sources.py` : ne pas l'éditer à la main.
- Captures : régénérées par `:screenshots:recordPaparazziDebug`, pas à la main.

## Règles du dépôt

- Hors ligne par principe : aucune permission réseau, aucun traceur, aucun compte, aucune bibliothèque qui en ajoute.
- Données de test fabriquées uniquement, jamais de données réelles d'utilisateur, ni dans les tests ni dans les captures.
- `pilmil-core/` est un sous-module (`git submodule update --init --recursive` avant tout Gradle). Ne pas le modifier depuis ce dépôt : changer `Pilmil-Studio/pilmil-core`, puis faire avancer le sous-module dans un commit dédié (`Sous-module pilmil-core : …`).
- Pas de build complet en local (la machine de dev chauffe) : lancer la tâche de test ciblée ci-dessus, sinon s'en remettre à la CI.
- Ce dépôt est développé avec l'aide d'agents, et c'est assumé ; l'auteur des commits reste le mainteneur : pas de ligne `Co-Authored-By` ni de signature d'outil dans les commits, le code ou les PR.
- Messages de commit en français : `Domaine : ce qui change`.
- Markdown : un paragraphe par ligne.

## Travail à plusieurs agents

- Une tâche = une branche = un worktree frère (`git worktree add ../<dépôt>-<tâche> -b <type>/<tâche>`). Jamais deux agents dans le même dossier ; personne n'écrit directement sur `main`.
- Si `../.orchestration/<dépôt>/TODO.md` existe (fichier hors git, partagé entre worktrees ; `<dépôt>` = nom du checkout principal), le lire avant de commencer, y réserver sa tâche et son périmètre de fichiers, et ne toucher qu'à ce périmètre.
- Une tâche se termine par la commande de vérification (résultat noté dans `TODO.md`) et un commit sur sa branche ; la fusion dans `main` se fait après relecture.
