# Cycle Engine V2 — plan de validation

Intégration globale : branche feature/cycle-engine-v2, PR #80, sans fusion automatique.

## Hypothèses et limites
Le modèle actuel utilise un a priori de poids 1,5, une décroissance de 0,82 et une pondération robuste MAD. Ces paramètres sont des choix d'ingénierie, pas des seuils cliniquement validés. La montée thermique est un indice rétrospectif compatible avec une ovulation, pas une confirmation médicale. Aucune estimation ne constitue un diagnostic ou une méthode contraceptive.

## Lots
- [x] Cohérence de durée ancrée et historique, validation des ancrages, tests de régression ajoutés.
- [x] Conservation de la dispersion historique pour les cycles projetés au-delà de l’ancrage thermique courant.
- [x] Fenêtre fertile indéterminée selon l’historique, le mode irrégulier, le retard ou l’indice thermique, avec textes dans les six langues.
- [ ] Relecture native et scientifique de ces textes.
- [x] Confiance faible lorsque la dispersion historique atteint le plafond de la marge, y compris si un indice thermique resserre la plage du cycle en cours.
- [x] Calibration des intervalles selon la couverture mesurée (maintien du facteur 1,28 après essai des facteurs 1,45 / 1,35 qui élargissaient inutilement les cycles réguliers).
- [x] Détection des changements persistants (au moins 3 cycles consécutifs cohérents décalés dans le même sens, hors historique déjà trop variable), distincte des atypiques isolés et des absences de saisie. Après détection, seuls les derniers cycles plus proches de la nouvelle médiane que de l'ancienne sont retenus, et jamais moins de 3.
- [x] Backtesting chronologique des dates de règles, comparaison à la version main.
- [x] Rejeu journalier avec spotting, mesures thermiques perturbées et entrées futures.
- [x] Rejeu des situations de suspension des prévisions et vérification des ancrages thermiques (propres vs perturbés).
- [x] Explication des prévisions dans `Mes cycles` (`PredictionExplanation`, six langues).
- [ ] Revue scientifique humaine, validation sur appareils physiques.

## Protocole
Pour chaque historique synthétique, prédire le cycle suivant uniquement à partir des cycles terminés précédents. Séparer scénarios de réglage et de validation, utiliser des graines fixes. Comparer MAE, erreur médiane, biais signé, couverture et largeur des intervalles, par scénario (régulier, irrégulier, rupture durable, atypique isolé, données manquantes). Tester séparément la détection thermique avec relevés perturbés et les situations où les prévisions doivent être suspendues. Les simulations ne prouvent pas la validité clinique. Ne pas adopter de nouveaux paramètres sans résultats reproductibles.

Références à vérifier avant publication : Bull et al. 2019, Frank-Herrmann et al. 2007, documentation/sources.md. Ne pas déduire une probabilité individuelle de grossesse d'un calendrier.

## Mesures de référence sur historiques synthétiques

Lancer `./gradlew :core:cycle:jvmTest --tests '*AdaptiveCycleBacktestTest' --info` pour reproduire les mesures. Les jeux de réglage (`20261205`) et de validation (`20261206`) utilisent chacun huit historiques de 32 cycles par scénario. Le rejeu appelle le prédicteur Kotlin à chaque début de règles saisi, avec les cycles déjà terminés. Pour le scénario avec saisies manquantes, il masque quatre débuts par historique et compare chaque prévision au début réel suivant dans la simulation, même lorsque celui-ci a été masqué.

Les mesures des deux jeux sont identiques sur `main` (`61e4d533`) et sur le brouillon d’intégration (`c7a3f2b9`) pour ce rejeu sans température. Le tableau présente le jeu de validation. Le biais est la date prévue moins la date réelle. La largeur est l’écart entre les deux bornes, en jours. La couverture est la part des dates réelles comprises entre les bornes, incluses.

| Scénario | Prévisions | Erreur absolue moyenne (j) | Erreur absolue médiane (j) | Biais (j) | Couverture | Largeur moyenne (j) |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Régulier | 256 | 1,18 | 1 | +0,25 | 98,4 % | 5,84 |
| Irrégulier | 256 | 4,95 | 5 | +0,24 | 63,3 % | 11,63 |
| Rupture durable | 256 | 2,16 | 1 | −1,55 | 84,4 % | 6,52 |
| Atypique isolé | 256 | 1,74 | 1 | −0,24 | 96,1 % | 6,78 |
| Données manquantes | 224 | 1,38 | 1 | +0,84 | 99,6 % | 11,08 |

Par rapport à la mesure de référence sur `main` (`61e4d533`), la détection de changement durable ramène l'erreur absolue moyenne du scénario « Rupture durable » de 2,69 à 2,16 j (médiane de 2 à 1 j, biais de −2,19 à −1,55 j, couverture de 80,9 % à 84,4 %, largeur de 7,34 à 6,52 j) sans changer d'un centième les scénarios régulier, atypique isolé ni données manquantes. Sur le scénario « Irrégulier », la couverture passe de 64,5 % à 63,3 % (3 prévisions d'écart sur 256) pour une largeur moyenne ramenée de 11,85 à 11,63 j.
