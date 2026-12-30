package fr.lunaison.core.content

import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.model.Language
import fr.lunaison.core.model.tr

/**
 * Messages proposés pour le partage avec un ou une partenaire. La personne choisit, relit et modifie le texte,
 * puis l'envoie elle-même depuis sa messagerie : rien ne part automatiquement.
 */
enum class ShareKind {
    PERIOD_STARTED,
    PAIN,
    REST,
    HELP,
    PERIOD_SOON,
    PHASE_UPDATE,
    LISTEN,
    SPACE,
    COMPANY,
    CHECK_IN,
    FEELING_BETTER,
    ;

    val label: String get() = when (this) {
        PERIOD_STARTED -> tr(
            fr = "Mes règles ont commencé",
            en = "My period has started",
            pl = "Zaczęła mi się miesiączka",
            uk = "У мене почалася менструація",
            es = "Me ha venido la regla",
            de = "Meine Periode hat begonnen",
        )
        PAIN -> tr(
            fr = "J'ai mal aujourd'hui",
            en = "I'm in pain today",
            pl = "Dziś odczuwam ból",
            uk = "Сьогодні мені боляче",
            es = "Hoy tengo dolor",
            de = "Ich habe heute Schmerzen",
        )
        LISTEN -> tr(
            fr = "Écoute",
            en = "Listening",
            pl = "Rozmowa",
            uk = "Вислухати",
            es = "Escucha",
            de = "Zuhören",
        )
        SPACE -> tr(
            fr = "Un moment pour moi",
            en = "Time alone",
            pl = "Czas dla siebie",
            uk = "Час для себе",
            es = "Tiempo para mí",
            de = "Zeit für mich",
        )
        COMPANY -> tr(
            fr = "Rendez-vous",
            en = "Appointment",
            pl = "Wizyta",
            uk = "Прийом",
            es = "Consulta",
            de = "Termin",
        )
        CHECK_IN -> tr(
            fr = "Donner des nouvelles",
            en = "Check in",
            pl = "Wiadomość",
            uk = "Повідомлення",
            es = "Contar cómo estoy",
            de = "Kurze Nachricht",
        )
        REST -> tr(
            fr = "J'ai besoin de calme",
            en = "I need some quiet",
            pl = "Potrzebuję spokoju",
            uk = "Мені потрібен спокій",
            es = "Necesito calma",
            de = "Ich brauche Ruhe",
        )
        HELP -> tr(
            fr = "Un coup de main ?",
            en = "Can you help?",
            pl = "Pomożesz mi?",
            uk = "Допоможеш?",
            es = "¿Me echas una mano?",
            de = "Kannst du mir helfen?",
        )
        PERIOD_SOON -> tr(
            fr = "Mes règles arrivent bientôt",
            en = "My period is coming soon",
            pl = "Miesiączka zbliża się",
            uk = "Менструація скоро почнеться",
            es = "Mi regla llegará pronto",
            de = "Meine Periode kommt bald",
        )
        PHASE_UPDATE -> tr(
            fr = "Expliquer ma phase actuelle",
            en = "Explain my current phase",
            pl = "Wyjaśnić moją obecną fazę",
            uk = "Пояснити мою поточну фазу",
            es = "Explicar mi fase actual",
            de = "Meine aktuelle Phase erklären",
        )
        FEELING_BETTER -> tr(
            fr = "Ça va mieux",
            en = "Feeling better",
            pl = "Czuję się lepiej",
            uk = "Мені краще",
            es = "Me encuentro mejor",
            de = "Mir geht es besser",
        )
    }
}

/** Repères pour le ou la partenaire : comprendre la phase en cours, soutenir concrètement et éviter les maladresses fréquentes. */
data class PartnerSupportGuide(
    val phaseTitle: String,
    val whatPartnerShouldKnow: String,
    val supportTips: List<String>,
    val avoidTips: List<String> = emptyList(),
)

/** Besoin concret exprimable sans partager aucune donnée médicale, date de cycle ni note intime. */
enum class PartnerNeed {
    QUIET_REST,
    WARMTH,
    CHORES_RELAY,
    LISTEN_NO_FIX,
    LIGHTEN_PLANS,
    NO_DECISIONS,
    ;

    val label: String get() = when (this) {
        QUIET_REST -> tr(
            fr = "Calme et repos",
            en = "Quiet and rest",
            pl = "Cisza i odpoczynek",
            uk = "Спокій і відпочинок",
            es = "Calma y descanso",
            de = "Ruhe und Pause",
        )
        WARMTH -> tr(
            fr = "Bouillotte",
            en = "Hot water bottle",
            pl = "Termofor",
            uk = "Грілка",
            es = "Bolsa caliente",
            de = "Wärmflasche",
        )
        CHORES_RELAY -> tr(
            fr = "Relais tâches",
            en = "Take over chores",
            pl = "Przejęcie obowiązków",
            uk = "Допомога з побутом",
            es = "Relevo en tareas",
            de = "Aufgaben abnehmen",
        )
        LISTEN_NO_FIX -> tr(
            fr = "Écoute simple",
            en = "Just listen",
            pl = "Samo wysłuchanie",
            uk = "Просто вислухати",
            es = "Solo escuchar",
            de = "Einfach zuhören",
        )
        LIGHTEN_PLANS -> tr(
            fr = "Alléger le programme",
            en = "Lighter plans",
            pl = "Lżejszy plan",
            uk = "Легші плани",
            es = "Aligerar planes",
            de = "Weniger Programm",
        )
        NO_DECISIONS -> tr(
            fr = "Pas de décision ce soir",
            en = "No decisions tonight",
            pl = "Bez decyzji dziś",
            uk = "Без рішень сьогодні",
            es = "Sin decisiones hoy",
            de = "Keine Entscheidungen",
        )
    }

    val phrase: String get() = when (this) {
        QUIET_REST -> tr(
            fr = "du calme et du repos",
            en = "quiet and rest",
            pl = "cisza i odpoczynek",
            uk = "спокій і відпочинок",
            es = "calma y descanso",
            de = "Ruhe und Erholung",
        )
        WARMTH -> tr(
            fr = "une bouillotte ou de la chaleur",
            en = "a hot water bottle or warmth",
            pl = "termofor lub trochę ciepła",
            uk = "грілка або трохи тепла",
            es = "una bolsa de agua caliente o calor",
            de = "eine Wärmflasche oder Wärme",
        )
        CHORES_RELAY -> tr(
            fr = "que tu prennes le relais sur le repas ou les tâches quotidiennes",
            en = "for you to take over dinner or everyday chores",
            pl = "przejęcie kolacji lub codziennych obowiązków",
            uk = "щоб ти взяв або взяла на себе вечерю чи побутові справи",
            es = "que te encargues de la cena o de las tareas diarias",
            de = "dass du das Essen oder Alltagsaufgaben übernimmst",
        )
        LISTEN_NO_FIX -> tr(
            fr = "une écoute attentive sans chercher de solution",
            en = "listening without trying to fix things",
            pl = "uważne wysłuchanie bez szukania rozwiązań",
            uk = "уважно вислухати без пошуку рішень",
            es = "escuchar sin buscar soluciones",
            de = "zuhören, ohne sofort Lösungen vorzuschlagen",
        )
        LIGHTEN_PLANS -> tr(
            fr = "qu'on allège ce qui était prévu",
            en = "to lighten what we had planned",
            pl = "odpuszczenie części planów",
            uk = "спростити те, що планувалося",
            es = "aligerar lo que teníamos previsto",
            de = "dass wir das Geplante leichter machen",
        )
        NO_DECISIONS -> tr(
            fr = "ne pas avoir de décision à prendre ce soir",
            en = "not having to make decisions tonight",
            pl = "nie podejmować dziś żadnych decyzji",
            uk = "не ухвалювати жодних рішень сьогодні ввечері",
            es = "no tener que tomar decisiones esta noche",
            de = "heute Abend keine Entscheidungen treffen zu müssen",
        )
    }
}

object ShareMessages {

    /** Compose un message de besoin concret sans donnée de cycle, symptôme ni note intime. */
    fun composeNeedsMessage(needs: Set<PartnerNeed>, noUnsolicitedAdvice: Boolean = true): String {
        if (needs.isEmpty()) return ""
        val ordered = PartnerNeed.entries.filter { it in needs }
        val joined = ordered.joinToString(", ") { it.phrase }
        val lead = tr(
            fr = "Ce qui m'aiderait aujourd'hui : $joined.",
            en = "What would help me today: $joined.",
            pl = "Co mi dziś pomoże: $joined.",
            uk = "Що мені сьогодні допоможе: $joined.",
            es = "Lo que me ayudaría hoy: $joined.",
            de = "Was mir heute helfen würde: $joined.",
        )
        val extra = if (noUnsolicitedAdvice && PartnerNeed.LISTEN_NO_FIX !in needs) {
            " " + tr(
                fr = "Je préfère juste être écoutée, sans conseils pour le moment.",
                en = "I just prefer to be listened to, without advice for now.",
                pl = "Wolę teraz samo wysłuchanie, bez rad.",
                uk = "Зараз мені краще просто бути почутою, без порад.",
                es = "Prefiero solo escucha, sin consejos por ahora.",
                de = "Ich möchte gerade nur gehört werden, ohne Ratschläge.",
            )
        } else {
            ""
        }
        return lead + extra
    }

    /** Les modèles proposés aujourd'hui, du plus probable au moins probable. */
    fun suggestions(state: CycleState): List<ShareKind> {
        val known = state as? CycleState.Known
        return when {
            known == null -> listOf(ShareKind.PAIN, ShareKind.REST, ShareKind.HELP, ShareKind.PERIOD_STARTED)
            known.inPeriod -> listOf(ShareKind.PAIN, ShareKind.REST, ShareKind.HELP, ShareKind.PERIOD_STARTED, ShareKind.PHASE_UPDATE, ShareKind.FEELING_BETTER)
            known.daysUntilNext in 0..5 || known.daysLate > 0 ->
                listOf(ShareKind.PERIOD_SOON, ShareKind.PHASE_UPDATE, ShareKind.PERIOD_STARTED, ShareKind.REST, ShareKind.PAIN, ShareKind.HELP)
            else -> listOf(ShareKind.PHASE_UPDATE, ShareKind.REST, ShareKind.PAIN, ShareKind.HELP, ShareKind.FEELING_BETTER)
        } + listOf(ShareKind.LISTEN, ShareKind.SPACE, ShareKind.COMPANY, ShareKind.CHECK_IN)
    }

    fun partnerGuide(phase: Phase): PartnerSupportGuide = when (phase) {
        Phase.MENSTRUAL -> PartnerSupportGuide(
            phaseTitle = PhaseLabels.title(Phase.MENSTRUAL),
            whatPartnerShouldKnow = tr(
                fr = "Les hormones sont au plus bas et l'utérus se contracte. La fatigue et les crampes peuvent être intenses les premiers jours.",
                en = "Hormones are at their lowest and the uterus contracts. Fatigue and cramps can be intense in the first days.",
                pl = "Poziom hormonów jest najniższy, a macica się kurczy. Zmęczenie i skurcze mogą być intensywne w pierwszych dniach.",
                uk = "Рівень гормонів найнижчий, а матка скорочується. Втома й спазми можуть бути інтенсивними в перші дні.",
                es = "Las hormonas están en su nivel más bajo y el útero se contrae. El cansancio y los calambres pueden ser intensos los primeros días.",
                de = "Die Hormone sind auf ihrem Tiefststand und die Gebärmutter zieht sich zusammen. Müdigkeit und Krämpfe können in den ersten Tagen stark sein.",
            ),
            supportTips = listOf(
                tr(
                    fr = "Préparer une bouillotte chaude ou vérifier qu'il reste un antalgique adapté.",
                    en = "Prepare a hot water bottle or check that suitable pain relief is on hand.",
                    pl = "Przygotować ciepły termofor lub sprawdzić, czy jest w domu odpowiedni lek przeciwbólowy.",
                    uk = "Підготувати теплу грілку або перевірити, чи залишилися відповідні знеболювальні.",
                    es = "Preparar una bolsa de agua caliente o comprobar que queda un analgésico adecuado.",
                    de = "Eine Wärmflasche vorbereiten oder nachsehen, ob noch ein passendes Schmerzmittel da ist.",
                ),
                tr(
                    fr = "Prendre spontanément le relais sur les repas, les courses ou les tâches lourdes.",
                    en = "Proactively take over meals, grocery shopping or heavy chores.",
                    pl = "Z własnej inicjatywy przejąć posiłki, zakupy lub cięższe obowiązki.",
                    uk = "З власної ініціативи взяти на себе приготування їжі, покупки чи важкі справи.",
                    es = "Hacerse cargo por iniciativa propia de las comidas, la compra o las tareas pesadas.",
                    de = "Von sich aus Mahlzeiten, Einkäufe oder schwere Aufgaben übernehmen.",
                ),
                tr(
                    fr = "Proposer une soirée calme sans pression sociale si l'énergie est basse.",
                    en = "Offer a quiet evening without social pressure if energy is low.",
                    pl = "Zaproponować spokojny wieczór bez presji towarzyskiej, jeśli brakuje energii.",
                    uk = "Запропонувати спокійний вечір без соціального тиску, якщо сил мало.",
                    es = "Proponer una noche tranquila sin presión social si hay poca energía.",
                    de = "Einen ruhigen Abend ohne gesellschaftlichen Druck vorschlagen, wenn die Energie niedrig ist.",
                ),
            ),
            avoidTips = listOf(
                tr(
                    fr = "Éviter de minimiser la douleur (« ça passe vite ») ou de proposer des remèdes non demandés.",
                    en = "Avoid minimizing pain (\"it passes quickly\") or offering unsolicited remedies.",
                    pl = "Unikaj bagatelizowania bólu („szybko minie”) i nieproszonych rad.",
                    uk = "Уникайте применшення болю («це швидко мине») та непроханих порад.",
                    es = "Evita minimizar el dolor («pasa rápido») o dar remedios sin que te los pidan.",
                    de = "Schmerzen nicht herunterspielen („geht bald vorbei“) und keine ungebetenen Tipps geben.",
                ),
                tr(
                    fr = "Éviter la surprotection ou le reproche si des plans doivent être annulés.",
                    en = "Avoid overprotecting or showing resentment if plans need to be cancelled.",
                    pl = "Unikaj nadopiekuńczości i żalu, gdy trzeba odwołać plany.",
                    uk = "Уникайте гіперопіки або образи, якщо плани доводиться скасовувати.",
                    es = "Evita sobreproteger o reprochar si hay que cancelar planes.",
                    de = "Nicht überbehüten und keine Vorwürfe machen, wenn Pläne ausfallen.",
                ),
            ),
        )
        Phase.FOLLICULAR -> PartnerSupportGuide(
            phaseTitle = PhaseLabels.title(Phase.FOLLICULAR),
            whatPartnerShouldKnow = tr(
                fr = "Après les règles, les œstrogènes remontent progressivement. L'énergie et l'élan reviennent souvent pendant cette période.",
                en = "After the period, estrogen gradually rises. Energy and drive often return during this time.",
                pl = "Po miesiączce poziom estrogenów stopniowo rośnie. W tym okresie często wracają energia i chęć do działania.",
                uk = "Після менструації рівень естрогенів поступово зростає. У цей період часто повертаються енергія та натхнення.",
                es = "Después de la regla, los estrógenos vuelven a subir poco a poco. La energía y el impulso suelen volver durante este periodo.",
                de = "Nach der Periode steigt das Östrogen allmählich wieder an. In dieser Zeit kehren Energie und Antrieb oft zurück.",
            ),
            supportTips = listOf(
                tr(
                    fr = "Bon moment pour planifier des sorties, du sport ou des projets à deux.",
                    en = "A good time to plan outings, exercise or projects together.",
                    pl = "Dobry moment na planowanie wyjść, sportu lub wspólnych projektów.",
                    uk = "Слушний час, щоб планувати виходи, спорт або спільні проєкти.",
                    es = "Buen momento para planificar salidas, deporte o proyectos en pareja.",
                    de = "Eine gute Zeit, um Ausflüge, Sport oder gemeinsame Projekte zu planen.",
                ),
                tr(
                    fr = "Après des règles abondantes, privilégier des repas riches en fer et vitamine C.",
                    en = "After heavy periods, favor meals rich in iron and vitamin C.",
                    pl = "Po obfitych miesiączkach wybierać posiłki bogate w żelazo i witaminę C.",
                    uk = "Після рясних менструацій віддавати перевагу стравам, багатим на залізо та вітамін C.",
                    es = "Tras unas reglas abundantes, dar preferencia a comidas ricas en hierro y vitamina C.",
                    de = "Nach starken Perioden eisen- und vitamin-C-reiche Mahlzeiten bevorzugen.",
                ),
                tr(
                    fr = "Rester à l'écoute : chaque cycle est différent et la fatigue peut parfois persister.",
                    en = "Stay attentive: every cycle is different and tiredness can sometimes linger.",
                    pl = "Zachować uważność: każdy cykl jest inny, a zmęczenie czasem się utrzymuje.",
                    uk = "Зберігати уважність: кожен цикл різний, а втома іноді може зберігатися.",
                    es = "Mantener la atención: cada ciclo es distinto y a veces el cansancio puede persistir.",
                    de = "Aufmerksam bleiben: Jeder Zyklus ist anders, und die Müdigkeit kann manchmal anhalten.",
                ),
            ),
            avoidTips = listOf(
                tr(
                    fr = "Éviter d'attendre automatiquement un regain d'énergie ou de bonne humeur.",
                    en = "Avoid automatically expecting a burst of energy or good mood.",
                    pl = "Nie zakładaj z góry przypływu energii ani lepszego nastroju.",
                    uk = "Не очікуйте автоматичного припливу енергії чи гарного настрою.",
                    es = "Evita esperar automáticamente más energía o buen humor.",
                    de = "Nicht automatisch mehr Energie oder gute Laune erwarten.",
                ),
                tr(
                    fr = "Éviter de suivre ou réclamer des mises à jour de l'application sans accord explicite.",
                    en = "Avoid monitoring or asking for app updates without explicit consent.",
                    pl = "Unikaj sprawdzania aplikacji i dopytywania o aktualizacje bez zgody.",
                    uk = "Уникайте контролю застосунку чи прохань про оновлення без згоди.",
                    es = "Evita vigilar la aplicación o pedir actualizaciones sin permiso.",
                    de = "Die App nicht überwachen und nicht ungefragt nach Aktualisierungen fragen.",
                ),
            ),
        )
        Phase.OVULATION -> PartnerSupportGuide(
            phaseTitle = PhaseLabels.title(Phase.OVULATION),
            whatPartnerShouldKnow = tr(
                fr = "Les œstrogènes atteignent leur pic au milieu du cycle. Une gêne passagère d'un côté du bas-ventre est possible.",
                en = "Estrogen reaches its peak mid-cycle. Mild temporary discomfort on one side of the lower belly is possible.",
                pl = "Estrogeny osiągają szczyt w połowie cyklu. Możliwy jest przemijający dyskomfort po jednej stronie podbrzusza.",
                uk = "Естрогени досягають піку в середині циклу. Можливий короткочасний дискомфорт з одного боку внизу живота.",
                es = "Los estrógenos alcanzan su pico a mitad del ciclo. Es posible una molestia pasajera en un lado del bajo vientre.",
                de = "Das Östrogen erreicht in der Zyklusmitte seinen Höhepunkt. Ein vorübergehendes Unbehagen auf einer Seite des Unterbauchs ist möglich.",
            ),
            supportTips = listOf(
                tr(
                    fr = "Les ressentis varient d'une personne à l'autre : le plus simple est de demander ce qui aiderait.",
                    en = "How this phase feels varies from person to person: the simplest thing is to ask what would help.",
                    pl = "Odczucia w tej fazie są różne u różnych osób: najprościej zapytać, co by pomogło.",
                    uk = "Відчуття в цій фазі в усіх різні: найпростіше запитати, що допомогло б.",
                    es = "Las sensaciones de esta fase cambian de una persona a otra: lo más sencillo es preguntar qué ayudaría.",
                    de = "Wie sich diese Phase anfühlt, ist von Person zu Person verschieden: Am einfachsten ist es, zu fragen, was helfen würde.",
                ),
                tr(
                    fr = "Si une douleur pelvienne ou un mal de tête survient, un peu de repos aide.",
                    en = "If pelvic discomfort or a headache occurs, a bit of rest helps.",
                    pl = "Jeśli pojawi się ból miednicy lub ból głowy, pomaga trochę odpoczynku.",
                    uk = "Якщо з'явиться тазовий біль чи головний біль, допоможе трохи відпочинку.",
                    es = "Si aparece dolor pélvico o dolor de cabeza, un poco de descanso ayuda.",
                    de = "Wenn Beckenschmerzen oder Kopfschmerzen auftreten, hilft etwas Ruhe.",
                ),
                tr(
                    fr = "Rappel : l'estimation par calendrier ne protège pas d'une grossesse.",
                    en = "Reminder: calendar estimates do not protect against pregnancy.",
                    pl = "Przypomnienie: szacowanie na podstawie kalendarza nie chroni przed ciążą.",
                    uk = "Нагадування: календарні оцінки не захищають від вагітності.",
                    es = "Recordatorio: la estimación por calendario no protege de un embarazo.",
                    de = "Zur Erinnerung: Die Schätzung per Kalender schützt nicht vor einer Schwangerschaft.",
                ),
            ),
            avoidTips = listOf(
                tr(
                    fr = "Éviter de supposer ce que la personne ressent ou souhaite à partir de la phase affichée.",
                    en = "Avoid assuming what someone feels or wants from the displayed phase.",
                    pl = "Nie zgaduj cudzych uczuć ani potrzeb na podstawie wyświetlanej fazy.",
                    uk = "Не припускайте, що людина відчуває або хоче, лише за фазою.",
                    es = "Evita suponer qué siente o desea la otra persona según la fase.",
                    de = "Nicht von der angezeigten Phase auf Gefühle oder Wünsche schließen.",
                ),
                tr(
                    fr = "Éviter d'utiliser une date estimée comme argument contraceptif.",
                    en = "Avoid treating an estimated date as reliable contraception.",
                    pl = "Nie traktuj szacowanej daty jako metody antykoncepcji.",
                    uk = "Не сприймайте орієнтовну дату як метод контрацепції.",
                    es = "Evita usar una fecha estimada como método anticonceptivo.",
                    de = "Eine geschätzte Angabe nicht als Verhütungsmethode betrachten.",
                ),
            ),
        )
        Phase.LUTEAL -> PartnerSupportGuide(
            phaseTitle = PhaseLabels.title(Phase.LUTEAL),
            whatPartnerShouldKnow = tr(
                fr = "La progestérone domine puis chute avant les règles. Fatigue, seins sensibles, sommeil perturbé ou irritabilité (SPM) sont fréquents en fin de cycle.",
                en = "Progesterone dominates and then drops before the period. Fatigue, tender breasts, poor sleep or irritability (PMS) are common late in the cycle.",
                pl = "Dominuje progesteron, a przed miesiączką jego poziom spada. Zmęczenie, tkliwe piersi, zaburzony sen lub drażliwość (PMS) są częste pod koniec cyklu.",
                uk = "Переважає прогестерон, а перед менструацією його рівень падає. Втома, чутливі груди, порушений сон або дратівливість (ПМС) часті наприкінці циклу.",
                es = "La progesterona predomina y luego baja antes de la regla. Cansancio, pechos sensibles, sueño alterado o irritabilidad (SPM) son frecuentes al final del ciclo.",
                de = "Progesteron dominiert und fällt dann vor der Periode ab. Müdigkeit, empfindliche Brüste, gestörter Schlaf oder Reizbarkeit (PMS) sind am Zyklusende häufig.",
            ),
            supportTips = listOf(
                tr(
                    fr = "Alléger la charge mentale du quotidien sans attendre qu'on vous le demande.",
                    en = "Lighten the daily mental load without waiting to be asked.",
                    pl = "Zmniejszyć codzienne obciążenie mentalne, nie czekając na prośbę.",
                    uk = "Зменшити щоденне ментальне навантаження, не чекаючи, поки про це попросять.",
                    es = "Aligerar la carga mental del día a día sin esperar a que lo pidan.",
                    de = "Den Mental Load im Alltag verringern, ohne auf eine Bitte zu warten.",
                ),
                tr(
                    fr = "Faire preuve de patience et de douceur si la sensibilité ou la fatigue augmente.",
                    en = "Show patience and gentleness if sensitivity or tiredness increases.",
                    pl = "Okazać cierpliwość i łagodność, jeśli wzrasta wrażliwość lub zmęczenie.",
                    uk = "Виявляти терпіння та м'якість, якщо зростає чутливість або втома.",
                    es = "Mostrar paciencia y delicadeza si aumentan la sensibilidad o el cansancio.",
                    de = "Geduld und Einfühlungsvermögen zeigen, wenn Empfindlichkeit oder Müdigkeit zunehmen.",
                ),
                tr(
                    fr = "Éviter de minimiser ce qui est ressenti (« c'est juste tes règles »).",
                    en = "Avoid dismissing feelings (\"it's just your period\").",
                    pl = "Nie umniejszać tego, co jest odczuwane („to tylko twoja miesiączka”).",
                    uk = "Не применшувати те, що відчувається («це ж просто менструація»).",
                    es = "Evitar quitar importancia a lo que se siente («solo es tu regla»).",
                    de = "Vermeiden, das Empfundene herunterzuspielen („Das ist doch nur deine Periode“).",
                ),
            ),
            avoidTips = listOf(
                tr(
                    fr = "Éviter d'attribuer toute contrariété ou fatigue aux hormones.",
                    en = "Avoid blaming every frustration or tiredness on hormones.",
                    pl = "Nie zrzucaj każdej frustracji ani zmęczenia na hormony.",
                    uk = "Не пояснюйте будь-яке роздратування чи втому лише гормонами.",
                    es = "Evita atribuir cualquier molestia o cansancio a las hormonas.",
                    de = "Nicht jede Gereiztheit oder Müdigkeit auf Hormone schieben.",
                ),
                tr(
                    fr = "Éviter de vouloir réparer la situation immédiatement au lieu d'écouter.",
                    en = "Avoid rushing to fix things instead of listening first.",
                    pl = "Unikaj natychmiastowego naprawiania problemu zamiast wysłuchania.",
                    uk = "Не поспішайте одразу все вирішувати замість того, щоб вислухати.",
                    es = "Evita intentar arreglarlo todo al instante en lugar de escuchar.",
                    de = "Nicht sofort alles lösen wollen, statt erst zuzuhören.",
                ),
            ),
        )
        Phase.LATE -> PartnerSupportGuide(
            phaseTitle = PhaseLabels.title(Phase.LATE),
            whatPartnerShouldKnow = tr(
                fr = "Les règles dépassent la plage attendue. Cela peut venir du stress, d'un changement de rythme ou d'une grossesse.",
                en = "The period is past the expected range. This can come from stress, a change in routine or pregnancy.",
                pl = "Miesiączka przekracza oczekiwany przedział. Może to wynikać ze stresu, zmiany trybu życia lub ciąży.",
                uk = "Менструація виходить за межі очікуваного діапазону. Причиною може бути стрес, зміна ритму життя або вагітність.",
                es = "La regla se sale del intervalo esperado. Puede deberse al estrés, a un cambio de ritmo o a un embarazo.",
                de = "Die Periode liegt außerhalb des erwarteten Zeitraums. Das kann an Stress, einer Veränderung des Alltagsrhythmus oder an einer Schwangerschaft liegen.",
            ),
            supportTips = listOf(
                tr(
                    fr = "Être présent et rassurant, sans ajouter de stress ni de questions insistantes.",
                    en = "Be present and reassuring, without adding stress or insistent questions.",
                    pl = "Okazać obecność i wsparcie, nie dokładając stresu ani natarczywych pytań.",
                    uk = "Бути поруч і підтримувати, не додаючи стресу та настирливих запитань.",
                    es = "Estar presente y transmitir calma, sin añadir estrés ni preguntas insistentes.",
                    de = "Da sein und Ruhe vermitteln, ohne zusätzlichen Stress oder bohrende Fragen.",
                ),
                tr(
                    fr = "Proposer d'aller chercher un test en pharmacie si vous le souhaitez tous les deux.",
                    en = "Offer to pick up a test at the pharmacy if you both want to.",
                    pl = "Zaproponować kupienie testu w aptece, jeśli oboje tego chcecie.",
                    uk = "Запропонувати купити тест в аптеці, якщо ви обоє цього хочете.",
                    es = "Proponer ir a comprar un test a la farmacia si ambos lo desean.",
                    de = "Anbieten, in der Apotheke einen Test zu holen, wenn ihr beide das möchtet.",
                ),
                tr(
                    fr = "Laisser de l'espace et du calme en attendant la suite.",
                    en = "Allow space and calm while waiting to see what happens next.",
                    pl = "Zostawić przestrzeń i spokój w oczekiwaniu na dalszy rozwój sytuacji.",
                    uk = "Залишити простір і спокій, поки з'ясується, що буде далі.",
                    es = "Dejar espacio y calma mientras se espera a ver qué pasa.",
                    de = "Raum und Ruhe lassen, bis sich zeigt, wie es weitergeht.",
                ),
            ),
            avoidTips = listOf(
                tr(
                    fr = "Éviter de multiplier les hypothèses ou de demander un nouveau code sans qu'il soit proposé.",
                    en = "Avoid piling up guesses or asking for a new code unprompted.",
                    pl = "Unikaj snucia domysłów i proszenia o nowy kod bez propozycji.",
                    uk = "Уникайте зайвих припущень і не просіть новий код, якщо його не пропонують.",
                    es = "Evita multiplicar suposiciones o pedir un nuevo código sin que surja.",
                    de = "Keine Spekulationen häufen und nicht ungefragt nach einem neuen Code fragen.",
                ),
                tr(
                    fr = "Éviter de mettre la pression pour faire un test avant que la personne ne se sente prête.",
                    en = "Avoid pressuring someone to take a test before they feel ready.",
                    pl = "Nie wywieraj presji na zrobienie testu przed gotowością.",
                    uk = "Не тисніть щодо тесту, доки людина сама не буде готова.",
                    es = "Evita presionar para hacer un test antes de que se sienta lista.",
                    de = "Keinen Druck für einen Test machen, bevor die Person bereit ist.",
                ),
            ),
        )
    }

    /** Début de phrase en minuscules, sauf en allemand où les noms et les infinitifs substantivés gardent leur majuscule. */
    private fun lowerFirst(text: String): String =
        if (Language.current() == Language.DE) text else text.replaceFirstChar { it.lowercase() }

    fun text(kind: ShareKind, state: CycleState): String = when (kind) {
        ShareKind.PERIOD_STARTED -> tr(
            fr = "Mes règles ont commencé aujourd'hui. Je risque d'avoir moins d'énergie et d'avoir mal les prochains jours.",
            en = "My period started today. I may have less energy and be in pain over the next few days.",
            pl = "Dziś zaczęła mi się miesiączka. Przez najbliższe dni mogę mieć mniej energii i odczuwać ból.",
            uk = "Сьогодні в мене почалася менструація. Найближчими днями я можу мати менше сил і відчувати біль.",
            es = "Hoy me ha venido la regla. Es posible que tenga menos energía y dolor los próximos días.",
            de = "Meine Periode hat heute angefangen. In den nächsten Tagen habe ich vielleicht weniger Energie und Schmerzen.",
        )
        ShareKind.PAIN -> tr(
            fr = "J'ai mal aujourd'hui (règles). Une bouillotte et un peu de calme me feraient du bien.",
            en = "I'm in pain today (period). A hot water bottle and a bit of quiet would do me good.",
            pl = "Dziś odczuwam ból (miesiączka). Termofor i trochę spokoju by mi pomogły.",
            uk = "Сьогодні мені боляче (менструація). Грілка й трохи спокою мені б допомогли.",
            es = "Hoy tengo dolor (regla). Una bolsa de agua caliente y un poco de calma me vendrían bien.",
            de = "Ich habe heute Schmerzen (Periode). Eine Wärmflasche und etwas Ruhe würden mir guttun.",
        )
        ShareKind.LISTEN -> tr(
            fr = "J’aimerais que tu m’écoutes un moment. Est-ce possible pour toi ?",
            en = "Could you listen for a little while? I’d like to talk.",
            pl = "Czy możesz mnie przez chwilę wysłuchać?",
            uk = "Можеш трохи мене послухати?",
            es = "¿Podrías escucharme un momento?",
            de = "Könntest du mir kurz zuhören?",
        )
        ShareKind.SPACE -> tr(
            fr = "J’ai besoin d’un moment pour moi. Je te recontacte plus tard.",
            en = "I need a little time to myself. I’ll be in touch later.",
            pl = "Potrzebuję chwili dla siebie. Odezwę się później.",
            uk = "Мені потрібен час для себе. Напишу пізніше.",
            es = "Necesito un rato para mí. Te escribo luego.",
            de = "Ich brauche etwas Zeit für mich. Ich melde mich später.",
        )
        ShareKind.COMPANY -> tr(
            fr = "Est-ce que tu pourrais m’accompagner à mon prochain rendez-vous ?",
            en = "Could you come with me to my next appointment?",
            pl = "Czy możesz pójść ze mną na następną wizytę?",
            uk = "Можеш піти зі мною на наступний прийом?",
            es = "¿Podrías acompañarme a mi próxima cita?",
            de = "Könntest du mich zu meinem nächsten Termin begleiten?",
        )
        ShareKind.CHECK_IN -> tr(
            fr = "Je voulais juste te dire comment je me sens aujourd’hui. Je n’attends rien de particulier.",
            en = "I just wanted to tell you how I feel today. I don’t need anything in particular.",
            pl = "Chcę tylko powiedzieć, jak się dziś czuję. Niczego nie oczekuję.",
            uk = "Просто хочу розповісти, як я сьогодні почуваюся. Мені нічого не потрібно.",
            es = "Solo quería contarte cómo me siento hoy. No necesito nada en especial.",
            de = "Ich möchte dir nur sagen, wie es mir heute geht. Ich brauche nichts Besonderes.",
        )
        ShareKind.REST -> tr(
            fr = "J'ai besoin d'une soirée calme aujourd'hui.",
            en = "I need a quiet evening today.",
            pl = "Potrzebuję dziś spokojnego wieczoru.",
            uk = "Мені сьогодні потрібен спокійний вечір.",
            es = "Hoy necesito una noche tranquila.",
            de = "Ich brauche heute einen ruhigen Abend.",
        )
        ShareKind.HELP -> tr(
            fr = "Je suis à plat aujourd'hui. Tu pourrais prendre le relais pour le repas ou les courses ?",
            en = "I'm worn out today. Could you take over dinner or the shopping?",
            pl = "Nie mam dziś siły. Czy możesz przejąć gotowanie albo zakupy?",
            uk = "Сьогодні в мене зовсім немає сил. Чи можеш ти взяти на себе приготування їжі чи покупки?",
            es = "Hoy estoy sin fuerzas. ¿Podrías encargarte tú de la comida o de la compra?",
            de = "Ich bin heute ziemlich erschöpft. Könntest du das Essen oder den Einkauf übernehmen?",
        )
        ShareKind.PERIOD_SOON -> {
            val days = (state as? CycleState.Known)?.daysUntilNext
            when {
                days == null || days <= 0 -> tr(
                    fr = "Mes règles devraient arriver d'un jour à l'autre.",
                    en = "My period should arrive any day now.",
                    pl = "Miesiączka powinna zacząć się lada dzień.",
                    uk = "Менструація має початися будь-якого дня.",
                    es = "La regla debería llegar de un día para otro.",
                    de = "Meine Periode müsste jeden Tag kommen.",
                )
                days == 1 -> tr(
                    fr = "Mes règles devraient arriver demain.",
                    en = "My period should arrive tomorrow.",
                    pl = "Miesiączka powinna zacząć się jutro.",
                    uk = "Менструація має початися завтра.",
                    es = "La regla debería llegar mañana.",
                    de = "Meine Periode müsste morgen kommen.",
                )
                else -> tr(
                    fr = "Mes règles devraient arriver dans $days jours environ.",
                    en = "My period should arrive in about $days days.",
                    pl = "Miesiączka powinna zacząć się za około $days dni.",
                    uk = "Менструація має початися приблизно через $days дн.",
                    es = "La regla debería llegar dentro de unos $days días.",
                    de = "Meine Periode müsste in etwa $days Tagen kommen.",
                )
            }
        }
        ShareKind.PHASE_UPDATE -> {
            val phase = (state as? CycleState.Known)?.phase ?: Phase.MENSTRUAL
            val guide = partnerGuide(phase)
            val title = lowerFirst(guide.phaseTitle)
            val know = guide.whatPartnerShouldKnow
            val tip = lowerFirst(guide.supportTips.first())
            tr(
                fr = "Petit point cycle ($title) : $know Ce qui m'aiderait en ce moment : $tip",
                en = "Quick cycle update ($title): $know What would help me right now: $tip",
                pl = "Krótka informacja o cyklu ($title): $know Co by mi teraz pomogło: $tip",
                uk = "Коротко про мій цикл ($title): $know Що мені зараз допомогло б: $tip",
                es = "Pequeña actualización del ciclo ($title): $know Lo que me ayudaría ahora: $tip",
                de = "Kurzes Zyklus-Update ($title): $know Was mir gerade helfen würde: $tip",
            )
        }
        ShareKind.FEELING_BETTER -> tr(
            fr = "Ça va mieux aujourd'hui, merci d'avoir été là.",
            en = "I'm feeling better today, thanks for being there.",
            pl = "Czuję się dziś lepiej, dziękuję za wsparcie.",
            uk = "Сьогодні мені краще, дякую за підтримку.",
            es = "Hoy me encuentro mejor, gracias por haber estado ahí.",
            de = "Mir geht es heute besser, danke, dass du da warst.",
        )
    }

    /** Repères pratiques et bienveillants pour choisir et acheter des protections. */
    fun periodProductsGuide(): List<String> = listOf(
        tr(
            fr = "Si vous achetez pour quelqu'un d'autre, le plus simple est de demander la référence ou de prendre une photo de la boîte habituelle.",
            en = "If you are buying for someone else, the easiest way is to ask for the usual product or take a photo of the box.",
            pl = "Jeśli kupujesz dla kogoś innego, najprościej zapytać o ulubiony produkt lub zrobić zdjęcie opakowania.",
            uk = "Якщо купуєте для когось іншого, найпростіше запитати звичний засіб або сфотографувати упаковку.",
            es = "Si compras para otra persona, lo más sencillo es preguntar la referencia o hacer una foto a la caja habitual.",
            de = "Wenn du für jemand anderen einkaufst, hilft am besten ein Foto der gewohnten Packung.",
        ),
        tr(
            fr = "Les gouttes sur l'emballage indiquent la capacité d'absorption (flux léger, normal, abondant ou nuit).",
            en = "The droplets on the pack show absorbency (light, regular, heavy or night).",
            pl = "Kropelki na opakowaniu oznaczają chłonność (lekki, normalny, obfity lub na noc).",
            uk = "Крапельки на упаковці позначають поглинання (легке, звичайне, сильне або нічне).",
            es = "Las gotas del envase indican la absorción (flujo ligero, normal, abundante o noche).",
            de = "Die Tropfen auf der Packung zeigen die Saugstärke (leicht, normal, stark oder Nacht).",
        ),
        tr(
            fr = "En cas d'hésitation, les serviettes sans parfum (flux normal ou nuit, avec ailettes) conviennent à la plupart des situations.",
            en = "If unsure, unscented pads (regular or night, with wings) work well in most situations.",
            pl = "W razie wątpliwości bezzapachowe podpaski (normalne lub na noc, ze skrzydełkami) sprawdzą się w większości sytuacji.",
            uk = "Якщо сумніваєтеся, прокладки без ароматизаторів (звичайні або нічні, з крильцями) підійдуть у більшості випадків.",
            es = "Si dudas, las compresas sin perfume (flujo normal o noche, con alas) funcionan bien en la mayoría de casos.",
            de = "Bei Unsicherheit sind unparfümierte Binden (normal oder Nacht, mit Flügeln) meist eine gute Wahl.",
        ),
        tr(
            fr = "Pour les tampons, coupes ou culottes menstruelles, mieux vaut vérifier ensemble la taille, la matière ou le flux souhaité.",
            en = "For tampons, cups or period underwear, it helps to check the preferred size, material or flow level together.",
            pl = "W przypadku tamponów, kubeczków lub majtek menstruacyjnych warto wspólnie sprawdzić rozmiar, materiał i chłonność.",
            uk = "Для тампонів, чаш чи менструальної білизни варто разом уточнити розмір, матеріал і рівень поглинання.",
            es = "Para tampones, copas o bragas menstruales, conviene confirmar juntos la talla, el material o el flujo.",
            de = "Bei Tampons, Tassen oder Periodenunterwäsche lohnt es sich, Größe, Material und Saugstärke gemeinsam abzustimmen.",
        ),
    )
}
