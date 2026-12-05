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
- [ ] Calibration des intervalles selon la qualité des données et la couverture mesurée.
- [ ] Détection des changements persistants, distinction des absences de saisie.
- [x] Backtesting chronologique des dates de règles, comparaison à la version main.
- [x] Rejeu journalier avec spotting, mesures thermiques perturbées et entrées futures.
- [ ] Rejeu des situations de suspension des prévisions et étalonnage des ancrages thermiques.
- [ ] Explication des prévisions, tendances et symptômes avec couverture minimale.
- [ ] Revue scientifique, CI Android/iOS et validation appareil.

## Protocole
Pour chaque historique synthétique, prédire le cycle suivant uniquement à partir des cycles terminés précédents. Séparer scénarios de réglage et de validation, utiliser des graines fixes. Comparer MAE, erreur médiane, biais signé, couverture et largeur des intervalles, par scénario (régulier, irrégulier, rupture durable, atypique isolé, données manquantes). Tester séparément la détection thermique avec relevés perturbés et les situations où les prévisions doivent être suspendues. Les simulations ne prouvent pas la validité clinique. Ne pas adopter de nouveaux paramètres sans résultats reproductibles.

Références à vérifier avant publication : Bull et al. 2019, Frank-Herrmann et al. 2007, documentation/sources.md. Ne pas déduire une probabilité individuelle de grossesse d'un calendrier.

## Mesures de référence sur historiques synthétiques

Lancer `./gradlew :core:cycle:jvmTest --tests '*AdaptiveCycleBacktestTest' --info` pour reproduire les mesures. Les jeux de réglage (`20261205`) et de validation (`20261206`) utilisent chacun huit historiques de 32 cycles par scénario. Le rejeu appelle le prédicteur Kotlin à chaque début de règles saisi, avec les cycles déjà terminés. Pour le scénario avec saisies manquantes, il masque quatre débuts par historique et compare chaque prévision au début réel suivant dans la simulation, même lorsque celui-ci a été masqué.

Les mesures des deux jeux sont identiques sur `main` (`61e4d533`) et sur le brouillon d’intégration (`c7a3f2b9`) pour ce rejeu sans température. Le tableau présente le jeu de validation. Le biais est la date prévue moins la date réelle. La largeur est l’écart entre les deux bornes, en jours. La couverture est la part des dates réelles comprises entre les bornes, incluses.

| Scénario | Prévisions | Erreur absolue moyenne (j) | Erreur absolue médiane (j) | Biais (j) | Couverture | Largeur moyenne (j) |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Régulier | 256 | 1,18 | 1 | +0,25 | 98,4 % | 5,84 |
| Irrégulier | 256 | 4,93 | 5 | +0,25 | 64,5 % | 11,85 |
| Rupture durable | 256 | 2,69 | 2 | −2,19 | 80,9 % | 7,34 |
| Atypique isolé | 256 | 1,74 | 1 | −0,24 | 96,1 % | 6,78 |
| Données manquantes | 224 | 1,38 | 1 | +0,84 | 99,6 % | 11,08 |
