package fr.lunaison.core.content

import fr.lunaison.core.model.Language
import kotlinx.datetime.LocalDate

data class Section(val heading: String, val paragraphs: List<String>)

data class Article(
    val id: String,
    val title: String,
    val summary: String,
    val sections: List<Section>,
    val sources: List<Source>,
    /** Date de la relecture de cette fiche ; `null` tant qu'aucune n'a eu lieu. */
    val verifiedOn: LocalDate? = null,
)

/** Fiches de la rubrique « Comprendre », dans la langue de l'appli. */
object Articles {
    val all: List<Article> get() = forLanguage(Language.current())

    fun forLanguage(language: Language): List<Article> = when (language) {
        Language.FR -> ArticlesFr.all
        Language.EN -> ArticlesEn.all
        Language.ES -> ArticlesEs.all
        Language.DE -> ArticlesDe.all
        Language.PL -> ArticlesPl.all
        Language.UK -> ArticlesUk.all
    }

    fun byId(id: String): Article? = all.firstOrNull { it.id == id }
}

/** Fiches en français. Vouvoiement, phrases courtes, langage courant d'abord, pas de tiret cadratin. */
internal object ArticlesFr {

    val cycle = Article(
        id = "cycle",
        title = "Comprendre son cycle",
        summary = "Ce qui se passe pendant un cycle, et pourquoi le vôtre ne ressemble pas forcément à celui des manuels.",
        sections = listOf(
            Section(
                "Un cycle, c'est quoi ?",
                listOf(
                    "Un cycle va du premier jour des règles au premier jour des règles suivantes. Le premier jour, c'est le premier jour de vrai saignement : de simples traces ne comptent pas.",
                    "Pendant un cycle, deux hormones fabriquées par les ovaires, les œstrogènes et la progestérone, montent et descendent. Elles préparent la paroi de l'utérus (endomètre) à une éventuelle grossesse. Sans grossesse, cette paroi s'élimine : ce sont les règles.",
                ),
            ),
            Section(
                "Les quatre phases",
                listOf(
                    "Pendant les règles : la paroi de l'utérus s'élimine. Les hormones sont au plus bas.",
                    "Après les règles (phase folliculaire) : un ovule se prépare dans un ovaire et les œstrogènes montent.",
                    "L'ovulation : l'ovaire libère un ovule. Elle n'a pas lieu à date fixe.",
                    "Avant les règles (phase lutéale) : la progestérone prend le relais jusqu'aux règles suivantes. Les gênes avant les règles apparaissent souvent à la fin de cette période.",
                ),
            ),
            Section(
                "Le cycle de 28 jours est une moyenne, pas une norme",
                listOf(
                    "Une étude sur plus de 600 000 cycles a trouvé une durée moyenne de 29,3 jours, et seulement 13 % de cycles de 28 jours exactement. L'ovulation n'a pas lieu au 14e jour pour tout le monde : c'est surtout le temps avant l'ovulation qui varie d'une personne à l'autre.",
                    "Chez l'adulte, un cycle de 24 à 38 jours et des règles de 8 jours au plus sont dans les repères habituels. D'un cycle à l'autre, un écart de quelques jours est normal.",
                    "À l'adolescence, les premières années après les premières règles, le corps trouve encore son rythme. Certains cycles se font sans ovulation, et des durées de 21 à 45 jours restent normales à cet âge.",
                ),
            ),
            Section(
                "Sport et phases du cycle",
                listOf(
                    "Les études qui regroupent beaucoup de résultats montrent que la performance sportive varie très peu selon la phase du cycle. Adapter votre effort à votre énergie réelle du jour est plus utile qu'un programme rigide par phase.",
                ),
            ),
            Section(
                "Comment Lunaison fait ses estimations",
                listOf(
                    "Lunaison observe vos règles et calcule la durée habituelle de vos derniers cycles. Plus vous notez de cycles, plus l'estimation devient fiable. L'ovulation est estimée environ 13 jours avant les règles suivantes, car cette dernière partie du cycle varie peu.",
                    "Ces estimations aident à s'organiser. Elles ne permettent pas d'éviter une grossesse.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.FIGO_2018, Sources.ACOG_ADOLESCENTS_2015, ResearchSources.MCNULTY_EXERCISE_2020),
    )

    val pain = Article(
        id = "douleurs",
        title = "Soulager les douleurs de règles",
        summary = "Ce qui a fait ses preuves, ce qui peut aider, et quand la douleur doit amener à consulter.",
        sections = listOf(
            Section(
                "D'où vient la douleur",
                listOf(
                    "Pendant les règles, l'utérus se contracte pour évacuer sa paroi (endomètre), sous l'effet de substances naturelles appelées prostaglandines. Ces contractions serrent un peu les vaisseaux sanguins, et le muscle manque brièvement d'oxygène, comme lors d'une crampe. C'est pour cela que les anti-inflammatoires (qui freinent ces substances) et la chaleur (qui détend le muscle) soulagent bien.",
                ),
            ),
            Section(
                "Les anti-inflammatoires",
                listOf(
                    "Les anti-inflammatoires, comme l'ibuprofène, soulagent souvent mieux que le paracétamol. Dans les essais, ils apportaient un soulagement net à environ la moitié des personnes, contre moins d'une sur cinq avec un placebo.",
                    "Ils marchent mieux pris dès le début des douleurs, voire dès le début des règles. Respectez la notice. Demandez conseil à un pharmacien ou un médecin en cas de problème d'estomac, de rein, d'asthme, de grossesse possible ou d'autre traitement.",
                ),
            ),
            Section(
                "La chaleur",
                listOf(
                    "Une bouillotte ou un patch chauffant sur le bas du ventre soulage les douleurs. Dans les études, l'effet était proche de celui des anti-inflammatoires, même si les essais restent peu nombreux. Attention aux brûlures : jamais de chaleur trop forte directement sur la peau.",
                ),
            ),
            Section(
                "Bouger",
                listOf(
                    "Une activité physique régulière, environ trois séances de 45 minutes à une heure par semaine, pourrait réduire nettement les douleurs de règles. Les preuves restent modestes, mais le risque est faible et les autres bienfaits sont nombreux. Marche, natation, yoga : choisissez ce qui vous convient.",
                ),
            ),
            Section(
                "Le gingembre",
                listOf(
                    "Quelques petits essais suggèrent que le gingembre en poudre, pris les premiers jours des règles, réduit la douleur. Les preuves sont faibles. Ça peut valoir un essai, sans remplacer un traitement efficace.",
                ),
            ),
            Section(
                "La pilule et les douleurs",
                listOf(
                    "La pilule combinée réduit en moyenne modérément les douleurs de règles, mais ne les supprime pas chez tout le monde. Elle peut aussi entraîner des effets indésirables (saignements irréguliers, maux de tête, nausées).",
                    "Les saignements pendant la pause entre deux plaquettes ne sont pas de vraies règles : ils viennent de l'arrêt des hormones pendant quelques jours. Si la douleur persiste sous pilule, elle mérite un avis médical pour ne pas masquer une cause comme l'endométriose.",
                ),
            ),
            Section(
                "Quand consulter",
                listOf(
                    "Des règles douloureuses sont fréquentes, mais une douleur qui vous empêche d'aller en cours ou au travail, qui résiste aux anti-inflammatoires ou qui s'aggrave avec les années n'est pas normale. Elle peut révéler une endométriose ou une autre cause qui se soigne.",
                    "Parlez-en à votre médecin, une sage-femme ou un gynécologue. Notez vos douleurs dans Lunaison : un historique précis aide beaucoup en consultation.",
                ),
            ),
        ),
        sources = listOf(
            Sources.COCHRANE_NSAIDS_2015,
            Sources.HEAT_2018,
            Sources.COCHRANE_EXERCISE_2019,
            Sources.GINGER_2015,
            Sources.ACOG_DYSMENORRHEA_2018,
            Sources.ESHRE_ENDOMETRIOSIS_2022,
            ResearchSources.COCHRANE_COCP_2023,
        ),
    )

    val food = Article(
        id = "alimentation",
        title = "Alimentation et règles",
        summary = "Le fer avant tout. Pour le reste, des pistes modestes et pas de régime miracle.",
        sections = listOf(
            Section(
                "Le fer",
                listOf(
                    "Les règles font perdre du fer. Chez les personnes réglées, les besoins sont plus élevés : 16 mg par jour comme apport de référence en Europe. Des règles abondantes peuvent vider vos réserves de fer (ferritine), parfois même sans anémie, ce qui fatigue et essouffle.",
                    "Le fer le mieux absorbé se trouve dans la viande, le poisson et les fruits de mer. Les légumineuses (lentilles, pois chiches), le tofu, les céréales complètes et les légumes verts en contiennent aussi. Associez-les à de la vitamine C (agrumes, poivron, kiwi) pour mieux l'absorber, et évitez le thé ou le café pendant ces repas.",
                    "Ne prenez pas de complément de fer sans avis médical : une simple prise de sang dit s'il en faut.",
                ),
            ),
            Section(
                "Les oméga-3",
                listOf(
                    "Les oméga-3, présents dans les poissons gras (sardine, maquereau, saumon), les noix et l'huile de colza, ont un peu réduit les douleurs de règles dans plusieurs essais. Les inclure dans une alimentation variée est simple et sans risque.",
                ),
            ),
            Section(
                "Le calcium",
                listOf(
                    "Un essai a montré qu'un bon apport en calcium réduisait les gênes avant les règles. Produits laitiers, eaux riches en calcium, amandes, légumes verts et tofu en sont de bonnes sources.",
                ),
            ),
            Section(
                "Ce qu'on ne sait pas",
                listOf(
                    "Aucun aliment ne fait disparaître les règles douloureuses, et les régimes qui changent tout votre menu à chaque phase du cycle ne reposent pas sur des études solides. Une alimentation variée, assez d'eau et des repas réguliers restent la meilleure base.",
                ),
            ),
        ),
        sources = listOf(Sources.EFSA_IRON_2015, Sources.OMEGA3_2022, Sources.CALCIUM_PMS_1998, Sources.GINGER_2015),
    )

    val pms = Article(
        id = "spm",
        title = "Le syndrome prémenstruel",
        summary = "Les symptômes des jours qui précèdent les règles, ce qui peut aider et quand demander de l'aide.",
        sections = listOf(
            Section(
                "De quoi parle-t-on",
                listOf(
                    "Dans les jours avant les règles, beaucoup de personnes ressentent des seins sensibles, un ventre gonflé, de la fatigue, de l'irritabilité ou un moral plus bas. Ces gênes disparaissent en général dans les premiers jours des règles.",
                    "Les noter dans Lunaison permet de voir si elles reviennent à chaque cycle. L'accueil vous montre ce qui revient souvent pendant la phase en cours.",
                ),
            ),
            Section(
                "Ce qui peut aider",
                listOf(
                    "Une activité physique régulière, un sommeil suffisant et des repas réguliers aident souvent. Un bon apport en calcium a aussi réduit ces gênes dans un essai. Si vous êtes très fatiguée ou abattue, un manque de fer peut s'y ajouter : une prise de sang peut le vérifier.",
                    "Savoir que la période arrive aide aussi : prévoir moins de choses ces jours-là, ou prévenir son entourage, évite bien des tensions.",
                ),
            ),
            Section(
                "Quand demander de l'aide",
                listOf(
                    "Si ces jours-là votre moral s'effondre, ou si l'anxiété et la colère abîment vos relations ou votre travail, parlez-en à un médecin. Il existe une forme très forte (trouble dysphorique prémenstruel) qui donne une grande tristesse ou de la colère avant les règles, et elle se soigne. Si des idées noires apparaissent, n'attendez pas : appelez le 3114 (en France), le 0800 32 123 (en Belgique), le 143 (en Suisse), ou le 112 en Europe.",
                ),
            ),
            Section(
                "Noter au jour le jour sur deux cycles",
                listOf(
                    "De mémoire, on retient surtout les jours difficiles, et il est facile de tout mettre sur le compte des hormones. Noter ce que vous ressentez chaque jour pendant au moins deux cycles complets aide à comparer la fin du cycle au début du cycle.",
                    "Ce repère est très utile en consultation pour évaluer des symptômes marqués. Un jour sans saisie ne veut jamais dire absence de symptôme.",
                ),
            ),
        ),
        sources = listOf(Sources.CALCIUM_PMS_1998, Sources.COCHRANE_EXERCISE_2019, Sources.EFSA_IRON_2015, ResearchSources.CPASS_PMDD_2017, ResearchSources.LI_VARIATION_2020),
    )

    val consult = Article(
        id = "consulter",
        title = "Quand consulter",
        summary = "Les repères qui doivent amener à demander un avis médical, et comment se faire écouter en rendez-vous.",
        sections = listOf(
            Section(
                "Prendre rendez-vous",
                listOf(
                    "Avec votre médecin, une sage-femme ou un gynécologue, si vous remarquez :",
                    "des douleurs qui vous empêchent de faire vos activités ou qui résistent aux anti-inflammatoires ;",
                    "des règles qui durent plus de 8 jours, ou si abondantes que vous devez changer de protection toutes les 1 à 2 heures, ou avec des caillots de plus de 2,5 cm environ ;",
                    "des cycles régulièrement plus courts que 24 jours ou plus longs que 38 jours chez l'adulte (21 et 45 jours à l'adolescence) ;",
                    "plus de trois mois sans règles, hors grossesse ;",
                    "des saignements entre les règles ou après un rapport, ou des pertes inhabituelles (odeur forte, démangeaisons, brûlures, couleur jaune ou verte) ;",
                    "une fatigue inhabituelle ou un essoufflement avec des règles abondantes, signe possible d'un manque de fer (même sans anémie).",
                ),
            ),
            Section(
                "Préparer son rendez-vous",
                listOf(
                    "Si vous craignez qu'on ne prenne pas vos douleurs au sérieux, préparez une phrase courte à partir de vos notes : « Voici mes trois derniers cycles. Cette douleur m'empêche d'aller travailler deux jours par mois. »",
                    "Vous pouvez aussi demander simplement : « Quelles causes vérifie-t-on, et est-ce qu'une prise de sang pour le fer (ferritine) est utile ? » Si vous ne vous sentez pas écoutée, demander un deuxième avis est votre droit.",
                ),
            ),
            Section(
                "L'endométriose",
                listOf(
                    "L'endométriose touche environ une personne réglée sur dix. Il faut encore en moyenne 7 à 12 ans pour la diagnostiquer, souvent parce que la douleur est banalisée. Règles très douloureuses, douleurs pendant les rapports ou en allant aux toilettes pendant les règles : ces signes méritent qu'on vous écoute.",
                ),
            ),
            Section(
                "Appeler le 15 ou le 112, ou aller aux urgences",
                listOf(
                    "Une douleur brutale et très forte dans le bas du ventre, surtout si une grossesse est possible.",
                    "Un saignement très abondant avec malaise, vertiges ou pâleur.",
                    "De la fièvre avec des douleurs dans le bas du ventre.",
                    "Une fièvre brutale, des vomissements, une éruption sur la peau ou un malaise pendant le port d'un tampon ou d'une coupe : retirez-le et appelez le 15 ou le 112, c'est peut-être un choc toxique.",
                ),
            ),
        ),
        sources = listOf(
            Sources.FIGO_2018,
            Sources.MSD_PARAMETERS,
            Sources.NHS_HEAVY_PERIODS,
            Sources.NHS_DISCHARGE,
            Sources.ACOG_ADOLESCENTS_2015,
            Sources.ENDOMETRIOSIS_2024,
            Sources.ACOG_DYSMENORRHEA_2018,
            Sources.ESHRE_ENDOMETRIOSIS_2022,
            Sources.PTGIP_ENDOMETRIOSIS_2024,
            Sources.AWMF_DGGG_ENDOMETRIOSIS_2020,
            Sources.SANIDAD_ES_ENDOMETRIOSIS_2013,
            Sources.MOZ_UA_ENDOMETRIOSIS_2016,
        ),
    )

    val heavyBleedingCauses = Article(
        id = "fibromes",
        title = "Règles très abondantes : fibromes et autres causes",
        summary = "Ce qui peut expliquer des règles trop abondantes ou très longues, et pourquoi des solutions existent.",
        sections = listOf(
            Section(
                "Quand parle-t-on de règles trop abondantes ?",
                listOf(
                    "Des règles qui durent plus de 8 jours, qui obligent à changer de protection toutes les 1 à 2 heures, à se lever la nuit ou qui laissent des caillots plus gros qu'une pièce de 2 euros méritent un avis médical. Vous n'avez pas à supporter cela comme une fatalité.",
                ),
            ),
            Section(
                "Les causes fréquentes",
                listOf(
                    "Les fibromes : ce sont des masses bénignes (non cancéreuses) dans le muscle de l'utérus. Ils sont très fréquents et peuvent rendre les règles plus abondantes ou donner une sensation de poids dans le bas-ventre.",
                    "Les polypes : de petites excroissances bénignes sur la paroi de l'utérus, qui peuvent provoquer des saignements entre les règles ou des flux plus importants.",
                    "Un trouble de la coagulation (comme la maladie de von Willebrand) : le sang coagule un peu moins bien. Si vos règles sont très abondantes depuis les toutes premières règles, ou si vous avez souvent des bleus ou des saignements de nez, parlez-en au médecin.",
                ),
            ),
            Section(
                "Le fer et les examens",
                listOf(
                    "Des saignements abondants vident peu à peu les réserves de fer (ferritine), ce qui cause fatigue, irritabilité et essoufflement, parfois même avant une vraie anémie.",
                    "En consultation, une simple prise de sang et, si besoin, une échographie permettent souvent de trouver la cause. Des traitements existent pour réduire le flux et recharger le fer.",
                ),
            ),
        ),
        sources = listOf(Sources.FIGO_2018, Sources.FIGO_2023, Sources.NHS_HEAVY_PERIODS, Sources.EFSA_IRON_2015),
    )

    val discharge = Article(
        id = "pertes",
        title = "Pertes blanches ou infection : comment faire la différence",
        summary = "Reconnaître les pertes normales qui changent au fil du cycle et les signes qui doivent faire consulter.",
        sections = listOf(
            Section(
                "Les pertes normales",
                listOf(
                    "Avoir des pertes blanches ou transparentes (glaire cervicale) est tout à fait normal : elles nettoient et protègent le vagin. Leur texture change selon le cycle, d'une texture plus sèche à plus fluide et élastique autour de l'ovulation.",
                    "Elles ne sentent pas mauvais et ne provoquent ni démangeaisons ni brûlures.",
                ),
            ),
            Section(
                "Les signes qui peuvent indiquer une infection",
                listOf(
                    "Consultez un médecin, une sage-femme ou un centre de santé sexuelle si vous remarquez un changement inhabituel : odeur forte, couleur jaune, verte ou grise, ou aspect épais comme du lait caillé.",
                    "Des démangeaisons, des brûlures en urinant, des douleurs dans le bas-ventre ou des saignements entre les règles sont aussi des motifs de consulter. Certaines infections sexuellement transmissibles (IST) peuvent en être la cause, et elles se dépistent et se soignent bien.",
                ),
            ),
            Section(
                "Prendre soin de soi au quotidien",
                listOf(
                    "Lavez seulement l'extérieur avec de l'eau tiède et un savon doux sans parfum. Évitez les gels parfumés, les lingettes parfumées et les lavages à l'intérieur du vagin : ils déséquilibrent la flore naturelle.",
                    "Si vous êtes enceinte et que vos pertes changent d'aspect ou d'odeur, demandez avis à votre sage-femme ou votre médecin en cas de doute.",
                ),
            ),
        ),
        sources = listOf(Sources.NHS_DISCHARGE),
    )

    val protection = Article(
        id = "protections",
        title = "Protections et choc toxique",
        summary = "Bien utiliser tampons et coupes pour limiter un risque rare mais grave.",
        sections = listOf(
            Section(
                "Le choc toxique menstruel",
                listOf(
                    "C'est une infection rare, due à une toxine fabriquée par une bactérie, le staphylocoque doré. Elle est liée au port trop long d'une protection interne, tampon ou coupe.",
                ),
            ),
            Section(
                "Les bons gestes",
                listOf(
                    "Lavez-vous les mains avant et après avoir changé de protection.",
                    "Respectez la durée de port maximale indiquée sur la notice, et ne la dépassez pas la nuit : préférez une serviette ou une culotte menstruelle pour dormir si besoin.",
                    "Choisissez l'absorption la plus faible adaptée à votre flux, et n'utilisez les tampons que pendant les règles.",
                ),
            ),
            Section(
                "Les signes d'alerte",
                listOf(
                    "Fièvre brutale, vomissements ou diarrhée, éruption qui ressemble à un coup de soleil, malaise ou vertiges pendant le port d'une protection interne : retirez-la et appelez le 15 ou le 112.",
                ),
            ),
        ),
        sources = listOf(Sources.ANSES_TSS_2025),
    )

    val predictions = Article(
        id = "previsions",
        title = "Ce que les prévisions peuvent dire",
        summary = "Des estimations utiles pour s'organiser, pas une méthode de contraception.",
        sections = listOf(
            Section(
                "Une plage, pas une date",
                listOf(
                    "Même chez une personne réglée comme une horloge, la durée du cycle varie de quelques jours. Lunaison affiche donc une plage de dates probable, qui se resserre à mesure que vous notez des cycles.",
                ),
            ),
            Section(
                "Pas une contraception",
                listOf(
                    "L'ovulation ne se voit pas : Lunaison l'estime à partir de vos règles, avec une marge d'erreur. Les méthodes fondées sur le calendrier échouent souvent en pratique : jusqu'à environ une personne sur quatre tombe enceinte en un an. Après un accouchement, une ovulation peut aussi survenir avant le retour des règles. Pour éviter une grossesse, parlez-en à un professionnel de santé ou à un centre de santé sexuelle.",
                ),
            ),
            Section(
                "Un retard",
                listOf(
                    "Un retard peut avoir de nombreuses causes : stress, voyage, maladie, changement de poids, sport intense, allaitement, grossesse. Si une grossesse est possible, un test urinaire est en général fiable à partir du jour où les règles étaient attendues, et encore plus quelques jours après.",
                ),
            ),
            Section(
                "Des cycles qui bougent",
                listOf(
                    "Les études sur des milliers de personnes montrent que chaque cycle change un peu d'un mois à l'autre. Un jour sans saisie dans l'appli ne veut jamais dire absence de symptôme ou de saignement.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, ResearchSources.GRIEGER_2020, ResearchSources.LI_VARIATION_2020),
    )

    val partners = Article(
        id = "entourage",
        title = "Pour l'entourage",
        summary = "Comprendre ce que vit une personne pendant son cycle, et comment l'aider sans être intrusif.",
        sections = listOf(
            Section(
                "Ce qu'il faut savoir",
                listOf(
                    "Les règles et les jours qui les précèdent peuvent s'accompagner de douleurs, de fatigue et de changements d'humeur bien réels. Ils ne sont ni exagérés ni « dans la tête ».",
                    "Chaque cycle est différent, et chaque personne aussi. La seule façon de savoir ce qui aide, c'est de demander. Vous pouvez aussi lire les fiches sur les douleurs de règles et le syndrome prémenstruel pour mieux comprendre ce qui se passe.",
                ),
            ),
            Section(
                "Ce qui aide souvent",
                listOf(
                    "Prendre le relais sur les tâches du quotidien, sans attendre qu'on vous le demande.",
                    "Proposer une bouillotte, un repas, du calme, ou simplement de la présence.",
                    "Ne pas commenter l'humeur : « tu dois avoir tes règles » blesse plus qu'il n'aide.",
                ),
            ),
            Section(
                "Ce qui peut blesser sans le vouloir",
                listOf(
                    "Beaucoup de partenaires se sentent démunis, inquiets ou peu informés. Dire simplement « je te crois » et « qu'est-ce qui t'aiderait ? » soutient la confiance. À l'inverse, minimiser la douleur ou dire « tu exagères » isole davantage.",
                    "Demander le besoin concret, accepter un changement de plan sans reproche, éviter les conseils médicaux non demandés et ne pas réclamer ni surveiller le partage dans l'application aident à préserver la sérénité.",
                ),
            ),
            Section(
                "Ce que vous recevez",
                listOf(
                    "Si une personne vous envoie un message depuis Lunaison, c'est qu'elle a choisi de le faire, à ce moment-là. Rien n'est partagé automatiquement. Respectez aussi le jour où elle ne partage plus rien : c'est son droit.",
                ),
            ),
        ),
        sources = listOf(ResearchSources.ENDOPART_2017, ResearchSources.CANO_WILLIAMS_PAIN_2010),
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Observer ses pertes (glaire) et sa température",
        summary = "Comment suivre les signes d'ovulation dans Lunaison, ce qui peut fausser les mesures et leurs limites.",
        sections = listOf(
            Section(
                "Les pertes blanches (glaire cervicale)",
                listOf(
                    "Sous l'effet des œstrogènes, les pertes du col de l'utérus changent au fil du cycle. Après les règles, la sensation est souvent sèche ou peu humide, puis les pertes deviennent crémeuses ou collantes.",
                    "À l'approche de l'ovulation, elles deviennent plus abondantes, claires et élastiques, comme du blanc d'œuf cru. Après l'ovulation, sous l'effet de la progestérone, elles redeviennent vite sèches ou épaisses. Si une perte sent fort ou démange, consultez la fiche « Pertes blanches ou infection ».",
                ),
            ),
            Section(
                "La température au réveil (température basale)",
                listOf(
                    "La température se prend le matin au réveil, avant de se lever, si possible à la même heure avec le même thermomètre. Après l'ovulation, la progestérone la fait monter d'environ 0,2 à 0,5 °C jusqu'aux règles suivantes.",
                    "Plusieurs choses peuvent fausser une mesure isolée : fièvre ou infection, nuit très courte ou agitée, alcool la veille, voyage ou réveil très décalé. Notez ce contexte en commentaire si besoin.",
                ),
            ),
            Section(
                "Ce que Lunaison fait de votre température",
                listOf(
                    "Lunaison cherche une montée durable : trois relevés de suite au-dessus des six précédents, le troisième d'au moins 0,2 °C au-dessus. Il faut donc au moins six relevés avant la montée ; les jours sans relevé ne gênent pas.",
                    "Une montée suggère après coup qu'une ovulation a probablement eu lieu, sans pouvoir la dater avec précision ; elle ne la prévoit pas. Les règles suivent en général 10 à 16 jours plus tard. Lunaison compte 13 jours tant qu'elle n'a pas mesuré au moins deux de vos cycles, puis utilise votre propre valeur.",
                    "Un relevé faussé (fièvre, nuit courte, alcool, réveil décalé) peut créer une fausse montée : mieux vaut ne pas le noter, ou l'effacer. Les valeurs hors de 35,0–37,8 °C sont ignorées.",
                    "Ce calcul ne remplace pas une méthode apprise avec une formatrice ou un formateur, et il n'est pas une contraception.",
                ),
            ),
            Section(
                "À quoi sert ce suivi",
                listOf(
                    "Ces deux repères suggèrent après coup qu'une ovulation a probablement eu lieu, et aident à repérer la période fertile dans un projet de grossesse. En revanche, l'observation seule sans apprentissage ne remplace pas une contraception fiable.",
                ),
            ),
            Section(
                "Thermomètre ou montre connectée",
                listOf(
                    "Les montres et bagues mesurent la température de la peau pendant la nuit. Elle montre souvent la tendance en deux paliers (plus bas puis plus haut), mais varie davantage avec la chaleur de la pièce ou le sommeil. Elle ne remplace pas la température prise au réveil.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, Sources.FRANK_HERRMANN_2007, ResearchSources.SHILAIH_WEARABLE_2018),
    )

    val transitions = Article(
        id = "transitions",
        title = "Premières règles, arrêt de pilule et post-partum",
        summary = "Pourquoi les cycles sont irréguliers lors des grandes transitions et comment adapter Lunaison.",
        sections = listOf(
            Section(
                "Les premières années (adolescence)",
                listOf(
                    "Pendant les deux à trois ans après les premières règles, le corps met progressivement son rythme en place. Des cycles de 21 à 45 jours, parfois sans ovulation, sont normaux à cet âge.",
                ),
            ),
            Section(
                "Après l'arrêt d'une contraception hormonale",
                listOf(
                    "Les saignements sous pilule combinée ne sont pas de vraies règles, mais des saignements liés à la pause entre deux plaquettes. À l'arrêt, le cycle naturel peut mettre quelques semaines à quelques mois à retrouver son rythme.",
                ),
            ),
            Section(
                "Post-partum et allaitement",
                listOf(
                    "Après un accouchement, le retour des règles varie beaucoup d'une personne à l'autre. L'allaitement exclusif et fréquent freine souvent la reprise de l'ovulation, mais une première ovulation peut arriver avant même le retour des règles.",
                    "Pendant une grossesse, l'allaitement ou une contraception en continu, choisissez la situation correspondante dans Réglages > Ma situation : les prévisions sont alors mises en pause. Quand les cycles reprennent de façon irrégulière, choisissez plutôt « Cycles irréguliers ».",
                ),
            ),
            Section(
                "Périménopause",
                listOf(
                    "Dans les années avant la ménopause, la durée des cycles devient souvent plus changeante : des écarts d'une semaine ou plus entre deux cycles, puis des pauses de deux mois ou plus sans règles, sont fréquents, parfois avec des bouffées de chaleur, des sueurs nocturnes ou un sommeil agité.",
                    "Lunaison ne pose pas de diagnostic de périménopause. Si vos cycles deviennent très variables, activer « Cycles irréguliers » évite des dates prévues trompeuses tout en gardant un historique clair pour la consultation.",
                ),
            ),
        ),
        sources = listOf(Sources.ACOG_ADOLESCENTS_2015, Sources.FIGO_2018, Sources.BULL_2019, ResearchSources.STRAW10_2012),
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Pilule : alléger la charge mentale",
        summary = "Pourquoi la peur d'oublier est si fréquente, quels repères garder sous la main, et comment alléger ce poids au quotidien.",
        sections = listOf(
            Section(
                "Pourquoi cette inquiétude est si fréquente",
                listOf(
                    "Penser à un comprimé chaque jour à heure régulière, toute l'année, demande beaucoup d'attention. Douter d'avoir pris celui d'aujourd'hui ou d'hier est très courant : oublier arrive à tout le monde, ce n'est pas un manque de sérieux.",
                    "L'angoisse naît surtout du flou. Quand on ne connaît pas la marge de tolérance de sa pilule, un simple retard de vingt minutes peut suffire à vous inquiéter.",
                ),
            ),
            Section(
                "Garder ses repères au calme",
                listOf(
                    "Relisez une fois la notice de votre pilule au calme pour retenir un seul chiffre : son délai de tolérance. En général, la protection reste assurée pour un retard de moins de 12 heures avec une pilule combinée, et de 3, 12 ou 24 heures (drospirénone) avec une pilule progestative seule selon le nom sur la boîte. Demandez à votre pharmacien si vous doutez : la notice fait foi.",
                    "Si le délai est dépassé, une marche à suivre claire existe : consultez la fiche « Contraception & règles » pour le détail. Et en cas de rapport à risque, une contraception d'urgence reste possible pendant 3 à 5 jours selon la méthode.",
                ),
            ),
            Section(
                "Alléger la charge mentale au quotidien",
                listOf(
                    "Appuyez-vous sur vos habitudes plutôt que sur votre seule mémoire. Associez la prise à un geste déjà automatique (brossage de dents, café du matin, téléphone mis en charge le soir) et laissez la plaquette en vue à cet endroit.",
                    "Les jours imprimés sur la plaquette lèvent le doute en un coup d'œil. Dans Lunaison, sur Android, le rappel persistant reste affiché jusqu'à ce que vous indiquiez « C'est pris » ou « Pas prise », pour qu'un geste par réflexe ne fasse pas oublier la prise.",
                    "Si vous êtes en couple, cette charge n'a pas à reposer sur une seule personne. Partager un rappel, avoir des préservatifs d'appoint ou venir ensemble aux rendez-vous aide à répartir ce poids.",
                ),
            ),
            Section(
                "Si le stress reste trop lourd",
                listOf(
                    "Prendre la pilule ne devrait pas rimer avec inquiétude permanente. Si la peur d'oublier vous pèse encore, en parler avec une sage-femme, un médecin ou un gynécologue est tout à fait légitime.",
                    "Changer d'horaire ou explorer une autre méthode moins exigeante au quotidien (patch, anneau, implant, stérilet, préservatifs ou autre) apporte souvent un vrai soulagement. La bonne contraception est celle qui s'accorde avec votre vie.",
                ),
            ),
        ),
        sources = listOf(Sources.AMELI_CONTRACEPTION, Sources.TRUSSELL_2011),
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, heavyBleedingCauses, discharge, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
