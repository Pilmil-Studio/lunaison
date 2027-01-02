# Sources et choix de conception

L'appli reste au strict nécessaire : ce document explique ce qu'elle ne dit pas elle-même, à savoir d'où viennent ses repères et pourquoi elle est faite ainsi. Il est publié sur le site : [Sources et choix de conception](https://lunaison.pilmil.org/references.html).

Chaque affirmation de santé de l'appli renvoie à l'une de ces références. Elles sont aussi déclarées dans [`Sources.kt`](../core/content/src/commonMain/kotlin/fr/lunaison/core/content/Sources.kt) et [`ResearchSources.kt`](../core/content/src/commonMain/kotlin/fr/lunaison/core/content/ResearchSources.kt), et un test vérifie que chaque fiche en cite au moins une.

## Le cycle et ses repères

| Référence | Utilisée pour |
|---|---|
| Munro MG, Critchley HOD, Fraser IS (FIGO). *The two FIGO systems for normal and abnormal uterine bleeding symptoms and classification of causes of abnormal uterine bleeding in the reproductive years: 2018 revisions.* Int J Gynaecol Obstet, 2018;143(3):393-408. [doi:10.1002/ijgo.12666](https://doi.org/10.1002/ijgo.12666) | Repères adultes : cycle de 24 à 38 jours, règles de 8 jours au plus, écart entre cycles de 7 à 9 jours au plus |
| Manuel MSD, *Normal Menstrual Parameters* (d'après la FIGO). [Lien](https://www.msdmanuals.com/professional/multimedia/table/normal-menstrual-parameters) | Paramètres menstruels normaux (durée, volume) |
| NHS, *Heavy periods*, page revue le 2 juillet 2026. [Lien](https://www.nhs.uk/conditions/heavy-periods/) | Signes de règles abondantes : protection à changer toutes les 1 à 2 heures, coupe à vider plus souvent que prévu, caillots de plus de 2,5 cm environ |
| NHS, *Vaginal discharge*. [Lien](https://www.nhs.uk/conditions/vaginal-discharge/) | Différence entre pertes normales et signes d'infection ou d'IST |
| Bull JR et al. *Real-world menstrual cycle characteristics of more than 600,000 menstrual cycles.* npj Digital Medicine, 2019;2:83. [doi:10.1038/s41746-019-0152-7](https://doi.org/10.1038/s41746-019-0152-7) | Cycle moyen de 29,3 jours, 13 % de cycles de 28 jours, phase lutéale moyenne de 12,4 jours, variation moyenne de 2,6 jours d'un cycle à l'autre. Étude financée par Natural Cycles |
| Frank-Herrmann P et al. *The effectiveness of a fertility awareness based method to avoid pregnancy in relation to a couple's sexual behaviour during the fertile time: a prospective longitudinal study.* Human Reproduction, 2007;22(5):1310-1319. [doi:10.1093/humrep/dem003](https://doi.org/10.1093/humrep/dem003) | Règle « 3 au-dessus de 6 » de la méthode symptothermique, reprise sans ses règles d'exception pour repérer la montée de température |
| ACOG, Committee Opinion n° 651. *Menstruation in Girls and Adolescents: Using the Menstrual Cycle as a Vital Sign*, 2015. [Lien](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign) | Repères à l'adolescence : cycles de 21 à 45 jours, avis après 90 jours sans règles |

## Douleurs

| Référence | Utilisée pour |
|---|---|
| Marjoribanks J et al. *Nonsteroidal anti-inflammatory drugs for dysmenorrhoea.* Cochrane, 2015. [doi:10.1002/14651858.CD001751.pub3](https://doi.org/10.1002/14651858.CD001751.pub3) | Anti-inflammatoires plus efficaces que le placebo (45 à 53 % de soulagement contre 18 %) et que le paracétamol |
| Jo J, Lee SH. *Heat therapy for primary dysmenorrhea.* Scientific Reports, 2018;8:16252. [doi:10.1038/s41598-018-34303-z](https://doi.org/10.1038/s41598-018-34303-z) | Chaleur efficace, effet comparable aux anti-inflammatoires, preuves limitées |
| Armour M et al. *Exercise for dysmenorrhoea.* Cochrane, 2019. [doi:10.1002/14651858.CD004142.pub4](https://doi.org/10.1002/14651858.CD004142.pub4) | Activité physique régulière (45 à 60 minutes, trois fois par semaine) |
| Daily JW et al. *Efficacy of ginger for alleviating the symptoms of primary dysmenorrhea.* Pain Medicine, 2015;16(12):2243-55. [PubMed 26177393](https://pubmed.ncbi.nlm.nih.gov/26177393/) | Gingembre, preuves faibles |
| ACOG, Committee Opinion n° 760. *Dysmenorrhea and Endometriosis in the Adolescent*, 2018. [Lien](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2018/12/dysmenorrhea-and-endometriosis-in-the-adolescent) | Douleur qui empêche les activités ou résiste aux traitements : consulter |
| Kvaskoff M (Inserm). *Endométriose : état des connaissances épidémiologiques.* Questions de santé publique n° 48, 2024. [doi:10.1051/qsp/2024048](https://doi.org/10.1051/qsp/2024048) | Environ 10 % des personnes réglées, délai de diagnostic de 7 à 12 ans |
| Becker CM et al. (ESHRE). *ESHRE guideline: management of women with endometriosis.* Hum Reprod Open, 2022. [doi:10.1093/hropen/hoac009](https://doi.org/10.1093/hropen/hoac009) | Recommandations européennes (ESHRE) sur le repérage clinique et la prise en charge des douleurs pelviennes et de l'endométriose |
| Kędzia M et al. (PTGiP, *Polskie Towarzystwo Ginekologów i Położników*). *Rekomendacje PTGiP dotyczące postępowania u kobiet z endometriozą.* Ginekologia Polska, 2024;95(9):729-758. [doi:10.5603/gpl.100261](https://doi.org/10.5603/gpl.100261) | Recommandations polonaises : douleurs de règles sévères et endométriose, repérage dès l'adolescence |
| DGGG / OEGGG / SGGG (AWMF). *S2k-Leitlinie Diagnostik und Therapie der Endometriose (015-045)*, 2020. [Lien](https://register.awmf.org/de/leitlinien/detail/015-045) | Recommandations germano-autrichiennes-suisses sur le repérage et le suivi des douleurs menstruelles invalidantes |
| Ministerio de Sanidad (Espagne), avec la SEGO. *Guía de atención a las mujeres con endometriosis en el Sistema Nacional de Salud*, 2013. [PDF](https://www.sanidad.gob.es/organizacion/sns/planCalidadSNS/pdf/equidad/ENDOMETRIOSIS.pdf) | Guide espagnol : dysménorrhée secondaire, signes qui doivent faire consulter |
| МОЗ України (ministère de la Santé d'Ukraine). Arrêté n° 319 du 06.04.2016, protocole clinique unifié *Тактика ведення пацієнток з генітальним ендометріозом*. [Registre DEC](https://www.dec.gov.ua/cat_mtd/galuzevi-standarti-ta-klinichni-nastanovi/) | Protocole ukrainien sur l'endométriose (adapté des recommandations ESHRE) |
| Schroll JB, Black AY, Farquhar C, Chen I. *Combined oral contraceptive pill for primary dysmenorrhoea.* Cochrane, 2023. [doi:10.1002/14651858.CD002120.pub4](https://doi.org/10.1002/14651858.CD002120.pub4) | Pilule combinée et dysménorrhée primaire : réduction modérée en moyenne (21 essais), effets indésirables possibles, douleur persistante à réévaluer |

## Alimentation et syndrome prémenstruel

| Référence | Utilisée pour |
|---|---|
| EFSA. *Scientific Opinion on Dietary Reference Values for iron.* EFSA Journal, 2015;13(10):4254. [Lien](https://www.efsa.europa.eu/en/efsajournal/pub/4254) | Apport de référence en fer de 16 mg par jour avant la ménopause |
| Mohammadi MM et al. *The impact of omega-3 polyunsaturated fatty acids on primary dysmenorrhea.* Eur J Clin Pharmacol, 2022. [PubMed 35059756](https://pubmed.ncbi.nlm.nih.gov/35059756/) | Oméga-3, effet modeste |
| Thys-Jacobs S et al. *Calcium carbonate and the premenstrual syndrome.* Am J Obstet Gynecol, 1998;179(2):444-52. [doi:10.1016/S0002-9378(98)70377-1](https://doi.org/10.1016/S0002-9378(98)70377-1) | Calcium et symptômes prémenstruels |

## Protections et contraception

| Référence | Utilisée pour |
|---|---|
| Anses. *Protections intimes : composition et choc toxique, toutes nos recommandations*, 2025. [Lien](https://www.anses.fr/fr/content/protections-intimes-composition-et-choc-toxique-toutes-nos-recommandations) | Bons gestes avec tampons et coupes |
| Trussell J. *Contraceptive failure in the United States.* Contraception, 2011;83(5):397-404. [doi:10.1016/j.contraception.2011.01.021](https://doi.org/10.1016/j.contraception.2011.01.021) | Méthodes fondées sur le calendrier (environ une grossesse sur quatre en un an d'usage courant) et écart entre usage parfait et usage courant de la pilule |
| Assurance Maladie. *Contraception hormonale : pilule, patch, anneau vaginal, implant, injection intramusculaire*, consulté en décembre 2026. [ameli.fr](https://www.ameli.fr/assure/sante/themes/contraception/methodes-contraception-hormonale) | Délai de rattrapage en cas d'oubli de pilule : moins de 12 h pour les estroprogestatives et le désogestrel, moins de 3 h pour le lévonorgestrel |

## Entourage, biais cognitifs et conception centrée utilisatrice

| Référence | Utilisée pour |
|---|---|
| Harlow SD et al. *Executive summary of the Stages of Reproductive Aging Workshop + 10 (STRAW + 10).* J Clin Endocrinol Metab, 2012. [doi:10.1210/jc.2011-3362](https://doi.org/10.1210/jc.2011-3362) | Repères descriptifs de transition ménopausique : écarts >= 7 j entre cycles (stade -2) et intervalles >= 60 j sans règles (stade -1) |
| Culley L, Law C, Hudson N et al. *A qualitative study of the impact of endometriosis on male partners (ENDOPART).* Human Reproduction, 2017;32(8):1667-1673. [doi:10.1093/humrep/dex221](https://doi.org/10.1093/humrep/dex221) | Impact émotionnel, sentiment d'impuissance, inquiétude et manque d'information des partenaires |
| Cano A, Williams AC. *Social interaction in pain: reinforcing pain behaviors or building intimacy?* Pain, 2010;149(1):9-11. [doi:10.1016/j.pain.2009.10.010](https://doi.org/10.1016/j.pain.2009.10.010) | Effet de la validation vs invalidation/minimisation dans la communication autour de la douleur en couple |
| McNulty KL et al. *The Effects of Menstrual Cycle Phase on Exercise Performance in Eumenorrheic Women.* Sports Medicine, 2020;50(10):1813-1827. [doi:10.1007/s40279-020-01319-3](https://doi.org/10.1007/s40279-020-01319-3) | Effet moyen trivial de la phase du cycle sur la performance sportive : nuance sur les programmes rigides par phase |
| Eisenlohr-Moul TA et al. *Toward the Reliable Diagnosis of DSM-5 Premenstrual Dysphoric Disorder: The Carolina Premenstrual Assessment Scoring System (C-PASS).* Am J Psychiatry, 2017;174(1):51-59. [doi:10.1176/appi.ajp.2016.15121510](https://doi.org/10.1176/appi.ajp.2016.15121510) | Intérêt du suivi prospectif au jour le jour sur au moins deux cycles complets face au biais rétrospectif |
| Shilaih M, Goodale BM et al. *Modern fertility awareness methods: wrist wearables capture the changes in temperature associated with the menstrual cycle.* Bioscience Reports, 2018. [doi:10.1042/BSR20171279](https://doi.org/10.1042/BSR20171279) | Distinction entre température cutanée nocturne (capteur portable) et température basale au réveil |
| Li K, Urteaga I, Elhadad N et al. *Characterizing physiological and symptomatic variation in menstrual cycles using self-tracked mobile-health data.* npj Digital Medicine, 2020. [doi:10.1038/s41746-020-0269-8](https://doi.org/10.1038/s41746-020-0269-8) | Distinction entre vraie variabilité physiologique et artefacts liés à l'adhérence ou aux périodes non enregistrées |
| Grieger JA, Norman RJ. *Menstrual Cycle Length and Patterns in a Global Cohort of Women Using a Mobile Phone App.* JMIR, 2020;22(6):e17109. [doi:10.2196/17109](https://doi.org/10.2196/17109) | Variabilité interindividuelle de la durée du cycle sur grande cohorte |
| Worsfold L, Marriott L, Johnson S, Harper JC. *Period tracker applications: What menstrual cycle information are they giving women?* Women's Health, 2021. [doi:10.1177/17455065211049905](https://doi.org/10.1177/17455065211049905) | Limites et erreurs de prévision des applications commerciales sur profils variables ou irréguliers |
| Epstein DA et al. *Examining Menstrual Tracking to Inform the Design of Personal Informatics Tools.* ACM CHI, 2017. [doi:10.1145/3025453.3025635](https://doi.org/10.1145/3025453.3025635) | Motivations du suivi menstruel et préparation des échanges médicaux |
| Homewood S, Karlsson A, Vallgårda A. *Removal as a Method: A Fourth Wave HCI Approach to Understanding the Experience of Self-Tracking.* ACM DIS, 2020. [doi:10.1145/3357236.3395425](https://doi.org/10.1145/3357236.3395425) | Droit à la pause et réduction des injonctions dans le suivi de soi |
| Felsberger S (Minderoo Centre for Technology and Democracy, University of Cambridge). *The High Stakes of Tracking Menstruation*, 2025. [doi:10.17863/CAM.118325](https://doi.org/10.17863/CAM.118325) | Risques liés aux données menstruelles hébergées et justification du stockage strictement local |

## Grossesse

- Date prévue à 41 SA en France : « En France, la DPA est fixée par convention à 41 semaines d'aménorrhée », et l'échographie de datation du premier trimestre devient la référence ([sante.fr](https://www.sante.fr/node/1068443)). Dans les autres langues, 40 semaines (règle de Naegele).
- Trimestres : jusqu'à 13 SA + 6 j, de 14 à 27 SA + 6 j, puis à partir de 28 SA ([MSD Manuals](https://www.msdmanuals.com/fr/accueil/problèmes-de-santé-de-la-femme/grossesse-normale/tests-de-grossesse-et-terme)). Aucune source officielle française trouvée sur ce découpage.
- Repères du suivi : échographies à 11 à 13 SA + 6 j, 20 à 25 SA et 30 à 35 SA, dépistage du streptocoque B à 35 à 38 SA ([HAS](https://www.has-sante.fr/jcms/c_547976/fr/suivi-et-accompagnement-des-grossesses-normales)) ; 7 examens prénataux et déclaration de grossesse dans les 14 premières semaines ([service-public](https://www.service-public.gouv.fr/particuliers/vosdroits/R41832)) ; congé maternité de 16 semaines dont 6 avant la date prévue pour un 1er ou 2e enfant ([service-public](https://www.service-public.gouv.fr/particuliers/vosdroits/F2265)).
- Le seuil de l'alerte de saignement (tout saignement noté dans les 14 derniers jours) et l'alerte SOPK (acné sur au moins deux cycles avec des cycles irréguliers ou longs) sont des choix prudents de l'appli, pas des critères cliniques. Ces repères restent à faire relire par une sage-femme.

## Ce qui n'est pas tiré d'une étude

- Quelques conseils du jour relèvent du bon sens ou de l'usage de l'appli : prévoir une protection en fin de cycle, alléger les jours chargés, parler à un médecin si le moral s'effondre avant les règles, noter son humeur, ajouter des règles oubliées, faire un test de grossesse en cas de retard. Ils sont marqués `withoutStudy` dans [`PhaseGuides.kt`](../core/content/src/commonMain/kotlin/fr/lunaison/core/content/PhaseGuides.kt) ; un test vérifie que tous les autres citent une source.
- Les seuils des signaux (deux règles sur les trois dernières avec des douleurs fortes, trois jours abondants ou plus) sont des choix prudents de l'appli, pas des critères cliniques. Ils servent à suggérer un avis, jamais à poser un diagnostic.

## Sources par fiche

Dans l'appli, chaque fiche renvoie vers cette partie, sans liste de références dans le texte.

### Comprendre son cycle {#fiche-cycle}

- [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7)
- [Munro MG et al. (FIGO), 2018](https://doi.org/10.1002/ijgo.12666)
- [ACOG n° 651, 2015](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign)
- [McNulty KL et al., 2020](https://doi.org/10.1007/s40279-020-01319-3)

### Soulager les douleurs de règles {#fiche-douleurs}

- [Marjoribanks J et al., 2015](https://doi.org/10.1002/14651858.CD001751.pub3)
- [Jo J et Lee SH, 2018](https://doi.org/10.1038/s41598-018-34303-z)
- [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4)
- [Daily JW et al., 2015](https://pubmed.ncbi.nlm.nih.gov/26177393/)
- [ACOG n° 760, 2018](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2018/12/dysmenorrhea-and-endometriosis-in-the-adolescent)
- [Becker CM et al. (ESHRE), 2022](https://doi.org/10.1093/hropen/hoac009)
- [Schroll JB et al. (Cochrane), 2023](https://doi.org/10.1002/14651858.CD002120.pub4)

### Alimentation et règles {#fiche-alimentation}

- [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254)
- [Mohammadi MM et al., 2022](https://pubmed.ncbi.nlm.nih.gov/35059756/)
- [Thys-Jacobs S et al., 1998](https://doi.org/10.1016/S0002-9378(98)70377-1)
- [Daily JW et al., 2015](https://pubmed.ncbi.nlm.nih.gov/26177393/)

### Le syndrome prémenstruel {#fiche-spm}

- [Thys-Jacobs S et al., 1998](https://doi.org/10.1016/S0002-9378(98)70377-1)
- [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4)
- [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254)
- [Eisenlohr-Moul TA et al. (C-PASS), 2017](https://doi.org/10.1176/appi.ajp.2016.15121510)
- [Li K et al., 2020](https://doi.org/10.1038/s41746-020-0269-8)

### Quand consulter {#fiche-consulter}

- [Munro MG et al. (FIGO), 2018](https://doi.org/10.1002/ijgo.12666)
- [Manuel MSD](https://www.msdmanuals.com/professional/multimedia/table/normal-menstrual-parameters)
- [NHS, Heavy periods](https://www.nhs.uk/conditions/heavy-periods/)
- [NHS, Vaginal discharge](https://www.nhs.uk/conditions/vaginal-discharge/)
- [ACOG n° 651, 2015](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign)
- [Kvaskoff M (Inserm), 2024](https://doi.org/10.1051/qsp/2024048)
- [ACOG n° 760, 2018](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2018/12/dysmenorrhea-and-endometriosis-in-the-adolescent)
- [Becker CM et al. (ESHRE), 2022](https://doi.org/10.1093/hropen/hoac009)
- [Kędzia M et al. (PTGiP, Pologne), 2024](https://doi.org/10.5603/gpl.100261)
- [AWMF / DGGG (Allemagne), 2020](https://register.awmf.org/de/leitlinien/detail/015-045)
- [Ministerio de Sanidad (Espagne), 2013](https://www.sanidad.gob.es/organizacion/sns/planCalidadSNS/pdf/equidad/ENDOMETRIOSIS.pdf)
- [МОЗ України, arrêté n° 319, 2016](https://www.dec.gov.ua/cat_mtd/galuzevi-standarti-ta-klinichni-nastanovi/)

### Règles très abondantes : fibromes et autres causes {#fiche-fibromes}

- [Munro MG et al. (FIGO), 2018](https://doi.org/10.1002/ijgo.12666)
- [Jain V, Munro MG, Critchley HOD (FIGO), 2023](https://doi.org/10.1002/ijgo.14946)
- [NHS, Heavy periods](https://www.nhs.uk/conditions/heavy-periods/)
- [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254)

### Pertes blanches ou infection : comment faire la différence {#fiche-pertes}

- [NHS, Vaginal discharge](https://www.nhs.uk/conditions/vaginal-discharge/)

### Protections et choc toxique {#fiche-protections}

- [Anses, 2025](https://www.anses.fr/fr/content/protections-intimes-composition-et-choc-toxique-toutes-nos-recommandations)

### Ce que les prévisions peuvent dire {#fiche-previsions}

- [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7)
- [Trussell J, 2011](https://doi.org/10.1016/j.contraception.2011.01.021)
- [Grieger JA et Norman RJ, 2020](https://doi.org/10.2196/17109)
- [Li K et al., 2020](https://doi.org/10.1038/s41746-020-0269-8)

### Pour l'entourage {#fiche-entourage}

- [Culley L, Law C, Hudson N et al. (ENDOPART), 2017](https://doi.org/10.1093/humrep/dex221)
- [Cano A et Williams AC, 2010](https://doi.org/10.1016/j.pain.2009.10.010)

### Observer ses pertes (glaire) et sa température {#fiche-symptothermie}

- [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7)
- [Trussell J, 2011](https://doi.org/10.1016/j.contraception.2011.01.021)
- [Frank-Herrmann P et al., 2007](https://doi.org/10.1093/humrep/dem003)
- [Shilaih M et al., 2018](https://doi.org/10.1042/BSR20171279)

### Premières règles, arrêt de pilule et post-partum {#fiche-transitions}

- [ACOG, Committee Opinion n° 651, 2015](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign)
- [Munro MG et al. (FIGO), 2018](https://doi.org/10.1002/ijgo.12666)
- [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7)
- [Harlow SD et al. (STRAW+10), 2012](https://doi.org/10.1210/jc.2011-3362)

### Pilule : alléger la charge mentale {#fiche-pilule-serenite}

- [Assurance Maladie, Contraception hormonale](https://www.ameli.fr/assure/sante/themes/contraception/methodes-contraception-hormonale)
- [Trussell J, 2011](https://doi.org/10.1016/j.contraception.2011.01.021)

## Sources des conseils du jour

L'accueil affiche un conseil par jour, sans sa source. Les voici toutes, phase par phase.

### Règles {#conseils-regles}

| Conseil | Source |
|---|---|
| La chaleur sur le bas du ventre peut soulager les douleurs de règles. Attention aux brûlures : jamais de chaleur trop forte directement sur la peau. | [Jo J et Lee SH, 2018](https://doi.org/10.1038/s41598-018-34303-z) |
| Un anti-inflammatoire comme l'ibuprofène soulage mieux que le paracétamol, surtout pris dès le début des douleurs. Respectez la notice. | [Marjoribanks J et al., 2015](https://doi.org/10.1002/14651858.CD001751.pub3) |
| Une douleur qui vous empêche de faire vos activités n'est pas à supporter : elle mérite un avis médical. | [ACOG n° 760, 2018](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2018/12/dysmenorrhea-and-endometriosis-in-the-adolescent) |
| Les règles font perdre du fer. Légumineuses, viande ou poisson, avec une source de vitamine C comme un agrume ou un kiwi, aident à le compenser. | [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254) |
| Le thé et le café gênent l'absorption du fer : mieux vaut les prendre à distance des repas. | [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254) |
| Si vous devez changer de protection toutes les 1 à 2 heures, ou vider votre coupe plus souvent que prévu, ou si vous perdez des caillots de plus de 2,5 cm environ, parlez-en à un professionnel de santé. | [NHS, Heavy periods](https://www.nhs.uk/conditions/heavy-periods/) |
| Tampon ou coupe : respectez la durée de port indiquée sur la notice. Pour la nuit, une serviette ou une culotte menstruelle évite de la dépasser. | [Anses, 2025](https://www.anses.fr/fr/content/protections-intimes-composition-et-choc-toxique-toutes-nos-recommandations) |
| Quelques petits essais suggèrent que le gingembre en poudre réduit la douleur les premiers jours. Les preuves sont faibles. | [Daily JW et al., 2015](https://pubmed.ncbi.nlm.nih.gov/26177393/) |

### Phase folliculaire {#conseils-folliculaire}

| Conseil | Source |
|---|---|
| Une activité physique régulière, environ trois séances par semaine, peut réduire les douleurs des règles suivantes. Les études sont modestes, mais le risque est faible. | [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4) |
| Marche, natation, yoga : l'effet sur les douleurs de règles a été observé avec des activités variées. Choisissez celle qui vous convient. | [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4) |
| Les poissons gras, les noix et l'huile de colza apportent des oméga-3, qui ont un peu réduit les douleurs de règles dans plusieurs essais. | [Mohammadi MM et al., 2022](https://pubmed.ncbi.nlm.nih.gov/35059756/) |
| Après des règles abondantes, des repas riches en fer aident à refaire ses réserves. Un complément ne se prend que sur avis médical. | [EFSA, 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4254) |
| Le cycle de 28 jours est une moyenne : dans une étude de plus de 600 000 cycles, seuls 13 % duraient exactement 28 jours. | [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7) |
| Notez votre humeur et votre énergie quelques jours : Lunaison vous montrera ce qui revient vraiment d'un cycle à l'autre. | Sans étude : bon sens ou usage de l’appli |

### Autour de l'ovulation {#conseils-ovulation}

| Conseil | Source |
|---|---|
| Cette période est estimée à partir de vos règles, avec une marge d'erreur : elle ne permet pas d'éviter une grossesse. | [Trussell J, 2011](https://doi.org/10.1016/j.contraception.2011.01.021) |
| L'ovulation n'a pas lieu au 14e jour pour tout le monde : elle arrive en général 12 à 13 jours avant les règles suivantes. | [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7) |
| La durée du cycle varie en moyenne de 2 à 3 jours d'un mois à l'autre, même chez une personne régulière. L'estimation de l'ovulation varie d'autant. | [Bull JR et al., 2019](https://doi.org/10.1038/s41746-019-0152-7) |
| Les méthodes fondées sur le calendrier du cycle échouent souvent : jusqu'à environ une personne sur quatre tombe enceinte en un an. Un centre de santé sexuelle peut vous aider à choisir une contraception. | [Trussell J, 2011](https://doi.org/10.1016/j.contraception.2011.01.021) |
| Une activité physique régulière peut réduire les douleurs des règles à venir. Il n'est jamais trop tard dans le cycle pour s'y mettre. | [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4) |

### Phase lutéale {#conseils-luteale}

| Conseil | Source |
|---|---|
| Produits laitiers, eaux riches en calcium ou amandes : un apport suffisant en calcium a réduit les symptômes prémenstruels dans un essai. | [Thys-Jacobs S et al., 1998](https://doi.org/10.1016/S0002-9378(98)70377-1) |
| Si vos règles sont douloureuses, un anti-inflammatoire marche mieux pris dès les premières douleurs : prévoyez-en un à portée de main. | [Marjoribanks J et al., 2015](https://doi.org/10.1002/14651858.CD001751.pub3) |
| Une activité physique régulière peut aussi atténuer les douleurs des règles qui arrivent. | [Armour M et al., 2019](https://doi.org/10.1002/14651858.CD004142.pub4) |
| Les oméga-3 des poissons gras, des noix ou de l'huile de colza ont un peu réduit les douleurs de règles dans plusieurs essais. | [Mohammadi MM et al., 2022](https://pubmed.ncbi.nlm.nih.gov/35059756/) |
| Si les jours qui viennent s'annoncent chargés, allégez ce qui peut l'être, ou prévenez votre entourage. | Sans étude : bon sens ou usage de l’appli |
| Si ces jours-là votre moral s'effondre ou si l'anxiété abîme vos relations, parlez-en à un médecin : une forme sévère du syndrome prémenstruel se soigne. | Sans étude : bon sens ou usage de l’appli |
| Vos règles sont attendues dans une plage de dates : gardez une protection sur vous les derniers jours. | Sans étude : bon sens ou usage de l’appli |

### Règles en retard {#conseils-retard}

| Conseil | Source |
|---|---|
| Si elles ont commencé et que vous l'avez oublié, ajoutez-les dans le calendrier. | Sans étude : bon sens ou usage de l’appli |
| Si une grossesse est possible, un test urinaire peut être fait dès le premier jour de retard. Un résultat négatif est moins fiable : refaites le test après quelques jours. | Sans étude : bon sens ou usage de l’appli |
| Sans règles depuis plus de trois mois, demandez un avis médical. | [ACOG n° 651, 2015](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign) |

## Choix de conception

Certains s'appuient sur une des références ci-dessus, d'autres sur le bon sens. Aucun n'a été évalué dans l'appli elle-même, et ils peuvent changer si les retours montrent qu'ils gênent.

- **Une plage plutôt qu'une date.** La durée du cycle varie de quelques jours d'un mois à l'autre, même chez une personne régulière (Bull et al., 2019). L'appli affiche donc une plage calculée à partir de l'historique et de sa variabilité (voir « Prévision de la longueur du cycle » plus bas).
- **L'ovulation estimée à partir des règles suivantes, pas au 14e jour.** La phase après l'ovulation est assez stable alors que celle d'avant varie beaucoup (Bull et al., 2019). L'appli indique cette période pour comprendre son cycle, jamais comme des jours « sans risque » : les méthodes fondées sur le calendrier échouent souvent (Trussell, 2011).
- **La douleur décrite par son effet, pas par une note sur 10.** « Légère », « Gênante », « Forte : elle m'empêche de faire mes activités ». Le niveau « Forte » reprend le critère qui justifie un avis médical : une douleur qui empêche les activités (ACOG, 2018). Une note chiffrée varie d'une personne à l'autre et ne dit pas ce que la douleur empêche.
- **Des conseils par phase sans injonction.** L'appli dit ce qui se passe et ce qui aide. Elle ne dit pas qu'une phase « doit » se vivre d'une certaine façon : adapter tout son quotidien à chaque phase ne repose pas sur des études solides.
- **Des repères adaptés avant 18 ans.** Les cycles sont plus variables les premières années (ACOG, 2015) : les seuils des signaux en tiennent compte.
- **Le partage réservé aux 18 ans et plus, et envoyé par la personne.** Il s'agit d'informations intimes : l'appli prépare un message, la personne le relit et appuie elle-même sur Envoyer. Il n'y a ni serveur, ni envoi automatique.
- **Aucune sauvegarde dans le nuage par défaut.** Les données de santé ne passent par aucun serveur. Pour changer de téléphone ou se prémunir d'une perte, l'appli peut écrire chaque jour, dans un dossier que la personne choisit, une sauvegarde chiffrée .pilmil protégée par une phrase secrète qu'elle définit ; elle se restaure sur le nouvel appareil sans passer par le nuage. Sur Android 12 ou plus, la personne peut aussi laisser Android copier ce seul fichier chiffré dans son compte Google (`LunaisonBackupAgent`, désactivé par défaut). Un export au format tableur permet aussi de les garder ailleurs, à l'endroit choisi par la personne.
- **Des rappels discrets.** Sur l'écran verrouillé, seul le nom de l'appli s'affiche.
- **Un seul conseil par jour.** L'accueil montre un conseil, tiré de la banque de la phase en cours (5 à 8 conseils sourcés par phase). Il change chaque jour et ne revient qu'après tous les autres : un message répété perd son effet (Nahum-Shani et al., 2018). Quand la personne a noté une douleur, une fatigue ou un symptôme prémenstruel, un conseil qui y répond passe en premier.

## Température basale, phase lutéale et fenêtre fertile

Les seuils sont dans [`CycleConfig.kt`](../core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/CycleConfig.kt), la détection dans [`TemperatureShift.kt`](../core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/TemperatureShift.kt). Ce sont des choix de conception prudents : mieux vaut ne rien détecter que détecter à tort.

- **Relevés pris en compte** (`TEMP_MIN`, `TEMP_MAX`) : de 35,0 à 37,8 °C. En dehors, erreur de saisie ou fièvre : le relevé est ignoré.
- **Montée de température** : trois relevés de suite au-dessus des six précédents, le troisième d'au moins 0,2 °C au-dessus du plus haut des six, les trois dans cinq jours (règle « 3 au-dessus de 6 », Frank-Herrmann et al., 2007, sans règles d'exception). L'ovulation est placée la veille du premier relevé haut, et pas avant le 7e jour du cycle (`MIN_OVULATION_DAY_OFFSET`).
- **Phase lutéale personnelle** (`LUTEAL_PLAUSIBLE`, `MIN_CYCLES_FOR_PERSONAL_LUTEAL`) : médiane des phases mesurées sur les six derniers cycles complets avec montée, à partir de deux cycles ; sinon 13 jours. Seules les valeurs de 9 à 18 jours sont gardées : la phase lutéale dure 12,4 jours en moyenne, de 7 à 17 jours chez la plupart des personnes (Bull et al., 2019), et ce qui sort de cet intervalle relève plus probablement d'une erreur de détection.
- **Fenêtre fertile** (`MIN_CYCLES_FOR_FERTILITY`) : estimation de calendrier pour le cycle en cours, après trois cycles complets notés. Elle reste indéterminée si l'historique récent est trop variable, si le mode cycles irréguliers est actif, en cas de retard ou lorsqu'une montée thermique est repérée. L'appli présente alors le motif applicable. La montée thermique est un indice rétrospectif compatible avec une ovulation. Hors montée thermique, l'ovulation n'est pas datée d'un seul jour : sa plage probable est celle des prochaines règles (au plus tôt, au plus tard) reculée de la durée de la phase lutéale, et la fenêtre fertile va de 5 jours avant le début de cette plage au lendemain de sa fin (`ovulationRange`, `fertileWindow`).
- **Prévision de la longueur du cycle** ([`AdaptiveCyclePredictor.kt`](../core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/AdaptiveCyclePredictor.kt)) : les douze derniers cycles plausibles sont pondérés (les récents comptent davantage), avec un a priori léger sur la longueur habituelle déclarée (28 jours à défaut). Un cycle très éloigné de la médiane (plus de 2,5 écarts robustes, à partir de quatre cycles) pèse cinq fois moins. La marge vient de la dispersion pondérée. Un indice thermique valide combine la date d'ovulation estimée et le délai lutéal pour affiner la plage du cycle en cours. Les projections suivantes utilisent la dispersion historique. Le [rapport de simulation](cycle-engine-v2.md) documente la couverture sur des données synthétiques.

## Suivi des cycles irréguliers

- La FIGO propose de décrire la fréquence, la régularité, la durée et l’abondance du flux, ainsi que les saignements entre les règles. Le journal de Lunaison présente les débuts relevés, les intervalles entre deux débuts consignés et les jours de saignement notés, dont ceux à flux abondant. Il compte à part les jours avec traces et les jours avec douleur gênante ou forte, qui peuvent survenir à différents moments. [Jain, Munro et Critchley, FIGO, 2023](https://doi.org/10.1002/ijgo.14946)
- Le filtre de plausibilité du prédicteur est une règle de calcul. Le journal conserve les intervalles longs observés dans les six derniers mois et indique le nombre de journées renseignées. Un intervalle peut inclure des règles absentes des saisies. Les jours de saignement sont comptés à partir des entrées, y compris si un épisode comporte des trous. Le même journal est proposé dans le bilan lorsque la rubrique historique est sélectionnée.
- Des personnes déclarent tenir un journal menstruel pour comprendre leur expérience et préparer un échange avec un soignant. Une comparaison de dix applications sur cinq profils simulés a aussi relevé des erreurs de prévision, dont des estimations trop tardives sur le profil irrégulier. Ces résultats soutiennent le choix d’un accueil centré sur les observations, sans mesurer le bénéfice clinique du journal de Lunaison. [Epstein et al., 2017](https://doi.org/10.1145/3025453.3025635), [Worsfold et al., 2021](https://doi.org/10.1177/17455065211049905)
- L’interprétation d’une absence de règles dépend notamment du rythme habituel et du contexte. Les seuils de la recommandation internationale sur le SOPK dépendent aussi du temps écoulé depuis les premières règles. Le journal restitue les écarts entre saisies sans appliquer ces critères de diagnostic. [ASRM, 2024](https://pubmed.ncbi.nlm.nih.gov/38456861/), [Teede et al., 2023](https://doi.org/10.1210/clinem/dgad463)
- L’accueil du mode irrégulier indique le jour écoulé depuis le dernier début noté et, à partir de deux intervalles notés sur douze mois, la plage formée par le plus court et le plus long de ces intervalles. Ce n’est pas une prévision : la plage montre seulement ce que la personne a déjà vécu, et le texte le dit. Au-delà du plus long intervalle, l’accueil rappelle que c’est fréquent avec des cycles irréguliers et, pour les adultes, qu’un test peut lever le doute si une grossesse est possible. Choix de conception de l’appli, [`IrregularCycleGuide.kt`](../core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/IrregularCycleGuide.kt).
- Signes annonciateurs personnels : un symptôme est retenu s’il a été noté dans les cinq jours précédant au moins la moitié des débuts observés (et au moins deux), et s’il y est au moins deux fois plus fréquent que le reste du temps (`PATTERN_ENRICHMENT`, même règle que les motifs de phase). Avec des cycles irréguliers, les signes du corps renseignent davantage qu’un calendrier ; le moment d’apparition des symptômes de fin de cycle est la partie la plus stable du cycle (Bull et al., 2019). Ce seuil est un choix de l’appli, à faire relire par une sage-femme.
- Repères pour une consultation (analyse et bilan) : plus court et plus long intervalle, écart entre les deux, intervalles hors de 24 à 38 jours (21 à 45 avant 18 ans) et règles de plus de 8 jours. Avant 18 ans, l’écart n’est pas comparé, la variabilité étant habituelle. [Munro et al., FIGO, 2018](https://doi.org/10.1002/ijgo.12666), [ACOG n° 651, 2015](https://www.acog.org/clinical/clinical-guidance/committee-opinion/articles/2015/12/menstruation-in-girls-and-adolescents-using-the-menstrual-cycle-as-a-vital-sign)
- Si une donnée sort de ces repères, l’appli propose d’en parler à un professionnel et liste des éléments utiles à signaler, sans les relier à un diagnostic : arrêt récent d’une contraception, allaitement, variation de poids, sport intense ou stress, acné ou pilosité nouvelles, écoulement par les mamelons, bouffées de chaleur. Ils correspondent aux causes de troubles de l’ovulation décrites par la FIGO (SOPK, troubles thyroïdiens, hyperprolactinémie, causes hypothalamiques liées au stress, au poids ou à l’exercice, allaitement, transition ménopausique) et aux signes d’hyperandrogénie du SOPK. [Munro et al., FIGO, 2018](https://doi.org/10.1002/ijgo.12666), [Teede et al., 2023](https://doi.org/10.1210/clinem/dgad463)

## Statistiques personnelles

Lunaison calcule, sur le téléphone, ce que les journées notées disent du cycle de la personne. Ces statistiques décrivent ; elles ne posent pas de diagnostic. Les règles sont dans [`CycleInsights.kt`](../core/cycle/src/main/kotlin/fr/lunaison/core/cycle/CycleInsights.kt) et [`PhasePatterns.kt`](../core/cycle/src/main/kotlin/fr/lunaison/core/cycle/PhasePatterns.kt), les seuils dans [`CycleConfig.kt`](../core/cycle/src/main/kotlin/fr/lunaison/core/cycle/CycleConfig.kt), le tout couvert par des tests.

**Ce qui est calculé**

- Durée habituelle des cycles et des règles, plus court et plus long cycle, sur les six derniers cycles, et comparaison aux repères FIGO (ou ACOG avant 18 ans).
- Justesse des prévisions : pour chaque cycle, la durée que l'appli aurait prévue avec les cycles précédents, comparée à la durée réelle. L'écart habituel n'est annoncé qu'après trois prévisions vérifiables.
- Ce qui revient pendant une phase : symptômes et humeurs, affichés en comptes (« 3 cycles sur 4 »), jamais en pourcentages.
- Moment d'apparition des symptômes de fin de cycle, compté à rebours depuis les règles suivantes, parce que cette partie du cycle est la plus stable (Bull et al., 2019).
- Un bilan du cycle terminé, visible les sept premiers jours du cycle suivant, et une ligne qui annonce la phase suivante quand quelque chose y revient d'habitude.

**Les garde-fous**

- Rien avant deux cycles complets. C'est aussi le minimum des critères cliniques du syndrome prémenstruel, qui demandent un suivi au jour le jour sur au moins deux cycles.
- Un jour vide n'est pas un jour sans symptôme : seuls les jours où un symptôme, une humeur ou une douleur a été noté comptent.
- Un élément n'est lié à une phase que s'il revient dans au moins la moitié des cycles où cette phase a été renseignée, et, quand assez de jours sont renseignés ailleurs, s'il y est au moins deux fois plus fréquent qu'en dehors. Une fatigue présente tout le mois n'est pas un symptôme prémenstruel.
- Aucune interprétation : quand une durée sort des repères, l'appli renvoie vers la fiche « Quand consulter ».

Ces seuils sont des choix de conception prudents, pas des critères validés.

| Référence | Utilisée pour |
|---|---|
| Nahum-Shani I. et al. *Just-in-Time Adaptive Interventions (JITAIs) in Mobile Health: Key Components and Design Principles for Ongoing Health Behavior Support.* Ann Behav Med, 2018;52(6):446-462. [PMC5364076](https://pmc.ncbi.nlm.nih.gov/articles/PMC5364076/) | Varier les messages contre l'usure, ne rien afficher quand rien n'est pertinent |
| Epstein D.A. et al. *Examining Menstrual Tracking to Inform the Design of Personal Informatics Tools.* CHI 2017. [PMC5432133](https://pmc.ncbi.nlm.nih.gov/articles/PMC5432133/) | Raisons du suivi (se préparer, comprendre son corps, informer son médecin) et attentes envers les prévisions |

