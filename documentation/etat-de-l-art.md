# État de l'art et choix fondés sur la recherche : Lunaison

> Synthèse établie en décembre 2026. Chaque référence scientifique citée est listée avec son DOI ou URL HTTPS dans [`documentation/sources.md`](sources.md) et dans `ResearchSources.kt` / `Sources.kt`. Ce document distingue les choix déjà implémentés dans le code des validations qui exigent encore une relecture médicale qualifiée ou une étude utilisatrice.

## 1. Paysage des applications et confidentialité

Le rapport *The High Stakes of Tracking Menstruation* du Minderoo Centre for Technology and Democracy (Université de Cambridge, Felsberger, 2025) rappelle que la collecte centralisée de données menstruelles expose les personnes à des risques juridiques, commerciaux et de surveillance sans équivalent dans les carnets papier. La majorité des applications commerciales reposent sur des comptes cloud, des traceurs publicitaires ou des modèles algorithmiques opaques qui affichent une date précise même sur des cycles variables.

Réponse de Lunaison : architecture strictement locale sans permission `INTERNET` ni `AD_ID`, zéro compte obligatoire, chiffrement local, export chiffré `.pilmil` facultatif et révocabilité complète des données.

## 2. Littérature scientifique sur le cycle menstruel

- **Variabilité physiologique réelle** : Bull et al. (2019, > 600 000 cycles) et Grieger & Norman (2020) montrent que le cycle de 28 jours ne représente qu'une minorité des cycles (13 % chez Bull et al.), que la phase folliculaire porte l'essentiel de la variance et que l'ovulation survient en moyenne 12 à 13 jours avant les règles suivantes.
- **Repères cliniques normaux et anomalies** : FIGO 2018 / 2023 (Munro, Critchley, Jain), ACOG n° 651 (adolescence, 21–45 j) et ACOG n° 760 (dysménorrhée et endométriose), ESHRE 2022 et Inserm (Kvaskoff, 2024 : délai diagnostic moyen de 7 à 12 ans pour l'endométriose).
- **Périménopause et transition ménopausique** : critères STRAW+10 (Harlow et al., 2012) distinguant les variations persistantes ≥ 7 j entre cycles consécutifs (stade -2) des intervalles sans règles ≥ 60 j (stade -1). Implémentés de façon strictement descriptive dans `CycleVariabilityAnalyzer`, `CycleVariabilityUi`, `ReportDocument` et `HealthReportScreen`.
- **Trouble dysphorique prémenstruel (TDPM) et biais rétrospectif** : le DSM-5 et l'outil C-PASS (Eisenlohr-Moul et al., 2017) exigent un suivi prospectif quotidien sur au moins deux cycles complets afin de comparer la phase lutéale tardive à la phase folliculaire. Implémenté dans `ClinicalReportAnalyzer.prospectivePremenstrual`, `ClinicalInsightsUi` et le bilan médical sans jamais poser de diagnostic.
- **Symptothermie et capteurs portables** : Frank-Herrmann et al. (2007) fonde la règle « 3 au-dessus de 6 » pour la température basale. Shilaih, Goodale et al. (2018) montrent que la température cutanée nocturne au poignet reflète la tendance biphasique mais subit davantage de bruit thermique ambiant : la fiche `symptothermie` distingue désormais explicitement les deux.

## 3. Soutien du partenaire et communication autour de la douleur

L'étude qualitative ENDOPART (Culley, Law, Hudson et al., *Human Reproduction*, 2017, 22 couples) décrit l'impact de l'endométriose sur les partenaires masculins : impuissance, inquiétude, retentissement quotidien et manque de ressources ou d'information dédiées. Par ailleurs, la synthèse de Cano & Williams (*Pain*, 2010) sur les interactions sociales face à la douleur souligne que la validation favorise la proximité émotionnelle, tandis que les réponses invalidantes ou la minimisation nuisent au soutien.

- **Points d'appui sourcés** : validation de la douleur et de la fatigue, reconnaissance de la charge émotionnelle et besoin de repères concrets pour les partenaires.
- **Choix de conception anti-contrôle coercitif (non issus d'ENDOPART)** : partage 100 % manuel (aucun serveur ni synchro silencieuse), possibilité de ne transmettre que la plage future sans historique, rappel explicite qu'aucune donnée intime/symptomatique/note n'entre dans le QR code, et compositeur « Ce qui m'aide aujourd'hui » (`PartnerNeedSection`) sans date de cycle ni donnée médicale, avec option d'écoute sans conseils **décochée par défaut**. Les repères « À éviter » figurent dans `ShareMessages.partnerGuide` (6 langues), dans `ShareScreen`, dans `PartnerSnapshotCard` et dans la fiche sourcée `entourage`.

## 4. Matrice des biais déconstruits dans Lunaison

| Biais ou mythe fréquent | Ce que dit la recherche | Réponse dans Lunaison |
|---|---|---|
| « La pilule règle toutes les douleurs » | Schroll et al. (Cochrane, 2023, 21 essais) : réduction modérée en moyenne, effets secondaires possibles, saignements de privation ≠ cycle ovulatoire ; une douleur persistante exige une réévaluation (ex. endométriose). | Nouvelle section sourcée dans `douleurs` (6 langues) ; distinction saignement de privation dans `transitions`. |
| « Le cycle normal dure 28 jours » | Bull et al. (2019) : 13 % seulement durent 28 j ; plage adulte FIGO 24–38 j. | Affichage en plage d'incertitude, jamais d'ovulation fixée au jour 14. |
| Banalisation de la douleur (*gender pain gap*) | ACOG 760, ESHRE 2022, Kvaskoff (2024) : 7 à 12 ans d'errance diagnostique. | Échelle de douleur par impact fonctionnel + synthèse `FunctionalPainImpact` dans le bilan médical. |
| Biais rétrospectif & attribution hormonale | C-PASS (Eisenlohr-Moul, 2017) : la mémoire amplifie les jours difficiles et masque les symptômes continus. | `prospectivePremenstrual` exige ≥ 2 cycles et compare fin vs début de cycle (une humeur basse constante ne déclenche pas de faux contraste). |
| *Cycle syncing* rigide (sport/alimentation) | McNulty et al. (2020) : effet moyen très faible sur la performance sportive et forte variabilité individuelle. | Nuance explicite dans `alimentation` (6 langues) et refus d'injonctions par phase. |
| Biais de données manquantes | Li, Urteaga, Elhadad et al. (2020) : dans les données auto-suivies, il faut filtrer l'adhérence et les périodes non enregistrées pour ne pas confondre un trou de saisie avec une variation physiologique. | `JournalCompleteness` dans le bilan médical + mention explicite « un jour sans saisie ne signifie pas absence de symptôme » ; `prospectivePremenstrual` exige humeur ou symptôme saisi (jamais un jour de flux seul). |
| Température portable = température basale | Shilaih et al. (2018) : signal cutané plus bruité. | Distinction ajoutée dans `symptothermie` (6 langues). |
| Fausse précision algorithmique et gamification | Worsfold et al. (2021) ; Homewood et al. (2020). | Plages honnêtes, zéro série quotidienne punitive, droit à la pause et mode cycles irréguliers centré sur les observations. |

## 5. HCI féministe et données patientes pour la consultation (PGHD)

Les travaux d'Epstein et al. (CHI 2017) montrent que les utilisatrices suivent leur cycle pour comprendre leur corps, s'organiser et préparer un échange médical, mais que les interfaces trop normatives ou bavardes augmentent la fatigue. Homewood, Karlsson & Vallgårda (ACM DIS 2020, *Removal as a Method*) soulignent la légitimité du retrait, de la pause et de la réduction de la charge mentale.

Lunaison traduit ces principes en :
- un mode pause explicite (grossesse, post-partum, contraception continue) qui masque aussi les graphiques de variabilité et de comparaison prémenstruelle ;
- une génération de bilan médical PDF/écran axée sur les critères cliniques attendus en consultation (FIGO, STRAW+10, retentissement fonctionnel, comparaison prospective 2 cycles, taux de complétude) sans aucune interprétation diagnostique ;
- une sobriété visuelle (zéro emoji, zéro carte superflue, zéro notification culpabilisante).

## 6. Limites honnêtes et validations restantes

- **Relecture médicale qualifiée** : les seuils descriptifs internes (contraste prémenstruel dans `ClinicalReportAnalyzer`, repères STRAW+10 présentés en interface, formulations `douleurs` / `transitions` / `spm`) sont des choix prudents et sourcés, mais n'ont pas encore fait l'objet d'une relecture clinique formelle par une sage-femme ou un gynécologue.
- **Évaluation utilisatrice** : aucune étude clinique ou de terrain n'a encore mesuré l'effet de `PartnerNeedSection`, du bilan PGHD ou de la synthèse prospective sur des patientes et praticiens réels.
- **Relecture linguistique native** : les nouveaux textes polonais, ukrainiens, espagnols et allemands sont complets et alignés structurellement, mais restent à relire par des locuteurs natifs.
- **Tests sur appareils physiques** : la recette TalkBack/VoiceOver, les interactions de partage SMS/WhatsApp/Signal et le rendu PDF réel sur Android et iPhone restent à valider hors émulateur et Paparazzi.
