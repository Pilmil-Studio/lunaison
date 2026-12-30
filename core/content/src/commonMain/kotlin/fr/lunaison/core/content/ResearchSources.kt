package fr.lunaison.core.content

/**
 * Références scientifiques complémentaires issues de la revue de littérature
 * (biais cliniques et cognitifs, STRAW+10, TDPM prospectif, soutien partenaire ENDOPART,
 * capteurs portables, HCI féministe et confidentialité femtech).
 *
 * Séparé de [Sources] pour limiter les conflits avec les évolutions documentaires en cours.
 */
object ResearchSources {
    val COCHRANE_COCP_2023 = Source(
        "Schroll JB et al., Combined oral contraceptive pill for primary dysmenorrhoea, Cochrane, 2023",
        "https://doi.org/10.1002/14651858.CD002120.pub4",
    )
    val STRAW10_2012 = Source(
        "Harlow SD et al., Executive summary of the Stages of Reproductive Aging Workshop + 10 (STRAW + 10), J Clin Endocrinol Metab, 2012",
        "https://doi.org/10.1210/jc.2011-3362",
    )
    val ENDOPART_2017 = Source(
        "Culley L, Law C, Hudson N et al., A qualitative study of the impact of endometriosis on male partners (ENDOPART), Human Reproduction, 2017",
        "https://doi.org/10.1093/humrep/dex221",
    )
    val CANO_WILLIAMS_PAIN_2010 = Source(
        "Cano A, Williams AC, Social interaction in pain: reinforcing pain behaviors or building intimacy?, Pain, 2010",
        "https://doi.org/10.1016/j.pain.2009.10.010",
    )
    val MCNULTY_EXERCISE_2020 = Source(
        "McNulty KL et al., The Effects of Menstrual Cycle Phase on Exercise Performance in Eumenorrheic Women, Sports Medicine, 2020",
        "https://doi.org/10.1007/s40279-020-01319-3",
    )
    val CPASS_PMDD_2017 = Source(
        "Eisenlohr-Moul TA et al., Toward the Reliable Diagnosis of DSM-5 Premenstrual Dysphoric Disorder (C-PASS), Am J Psychiatry, 2017",
        "https://doi.org/10.1176/appi.ajp.2016.15121510",
    )
    val SHILAIH_WEARABLE_2018 = Source(
        "Shilaih M, Goodale BM et al., Modern fertility awareness methods: wrist wearables capture the changes in temperature associated with the menstrual cycle, Bioscience Reports, 2018",
        "https://doi.org/10.1042/BSR20171279",
    )
    val LI_VARIATION_2020 = Source(
        "Li K, Urteaga I, Elhadad N et al., Characterizing physiological and symptomatic variation in menstrual cycles using self-tracked mobile-health data, npj Digital Medicine, 2020",
        "https://doi.org/10.1038/s41746-020-0269-8",
    )
    val GRIEGER_2020 = Source(
        "Grieger JA, Norman RJ, Menstrual Cycle Length and Patterns in a Global Cohort of Women Using a Mobile Phone App, JMIR, 2020",
        "https://doi.org/10.2196/17109",
    )
    val HOMEWOOD_REMOVAL_2020 = Source(
        "Homewood S, Karlsson A, Vallgårda A, Removal as a Method: A Fourth Wave HCI Approach to Understanding the Experience of Self-Tracking, ACM DIS, 2020",
        "https://doi.org/10.1145/3357236.3395425",
    )
    val MINDEROO_PRIVACY_2025 = Source(
        "Felsberger S (Minderoo Centre for Technology and Democracy, University of Cambridge), The High Stakes of Tracking Menstruation, 2025",
        "https://doi.org/10.17863/CAM.118325",
    )

    val all: List<Source> = listOf(
        COCHRANE_COCP_2023,
        STRAW10_2012,
        ENDOPART_2017,
        CANO_WILLIAMS_PAIN_2010,
        MCNULTY_EXERCISE_2020,
        CPASS_PMDD_2017,
        SHILAIH_WEARABLE_2018,
        LI_VARIATION_2020,
        GRIEGER_2020,
        HOMEWOOD_REMOVAL_2020,
        MINDEROO_PRIVACY_2025,
    )
}
