# Cycle Engine V2 — plan de validation

Intégration globale : branche feature/cycle-engine-v2, PR #80, sans fusion automatique.

## Hypothèses et limites
Le modèle actuel utilise un a priori de poids 1,5, une décroissance de 0,82 et une pondération robuste MAD. Ces paramètres sont des choix d'ingénierie, pas des seuils cliniquement validés. La montée thermique est un indice rétrospectif compatible avec une ovulation, pas une confirmation médicale. Aucune estimation ne constitue un diagnostic ou une méthode contraceptive.

## Lots
- [x] Cohérence de durée ancrée et historique, validation des ancrages, tests de régression ajoutés.
- [ ] Fertilité indéterminée et revue des textes dans six langues.
- [ ] Calibration des intervalles et confiance tenant compte de la dispersion.
- [ ] Détection des changements persistants, distinction des absences de saisie.
- [ ] Backtesting chronologique du moteur Kotlin, comparaison à la version main.
- [ ] Explication des prévisions, tendances et symptômes avec couverture minimale.
- [ ] Revue scientifique, CI Android/iOS et validation appareil.

## Protocole
Pour chaque historique synthétique, prédire le cycle suivant uniquement à partir des cycles terminés précédents. Séparer scénarios de réglage et de validation, utiliser des graines fixes. Comparer MAE, erreur médiane, biais signé, couverture et largeur des intervalles, par scénario (régulier, irrégulier, rupture durable, atypique isolé, données manquantes). Tester séparément la détection thermique avec relevés perturbés et les situations où les prévisions doivent être suspendues. Les simulations ne prouvent pas la validité clinique. Ne pas adopter de nouveaux paramètres sans résultats reproductibles.

Références à vérifier avant publication : Bull et al. 2019, Frank-Herrmann et al. 2007, documentation/sources.md. Ne pas déduire une probabilité individuelle de grossesse d'un calendrier.
