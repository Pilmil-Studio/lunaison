# Contribuer à Lunaison

Merci de votre intérêt pour Lunaison. Le projet suit quelques principes simples : aucune permission réseau, aucun traceur, des informations de santé sourcées et un ton sobre.

## Signaler un bug ou une formulation

- **Bug technique ou problème d'accessibilité** (TalkBack, VoiceOver, grandes polices, contrastes) : ouvrez un ticket sur [GitHub Issues](https://github.com/Pilmil-Studio/lunaison/issues) avec le modèle d'appareil, la version d'Android ou d'iOS et les étapes pour reproduire le problème. N'incluez jamais de données personnelles réelles dans un ticket ou une capture.
- **Erreur médicale ou traduction ambiguë** : ouvrez un ticket ou écrivez à [contact@pilmil.org](mailto:contact@pilmil.org). Les fiches de contenu sont dans `core/content/src/commonMain/kotlin/fr/lunaison/core/content/` et leurs sources dans [documentation/sources.md](documentation/sources.md).

## Proposer une modification de code

1. Créez une branche à partir de `main` (`git submodule update --init --recursive` pour initialiser `pilmil-core`).
2. Utilisez uniquement des données fabriquées dans les tests et captures.
3. Ajoutez toute nouvelle chaîne d'interface via `tr()` dans les 6 langues (`fr`, `en`, `pl`, `uk`, `es`, `de`) et vérifiez avec `python3 scripts/couverture-langues.py --details`.
4. Lancez les vérifications avant d'ouvrir une pull request :

```sh
./gradlew test jvmTest --continue
./gradlew detekt :app:lintDebug
```

Toute contribution est placée sous licence [Mozilla Public License 2.0 (MPL-2.0)](LICENSE).
