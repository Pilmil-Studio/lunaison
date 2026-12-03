package fr.lunaison.ui

import fr.lunaison.core.cycle.Confidence
import fr.lunaison.core.cycle.CycleConfig
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.FertilityStatus
import fr.lunaison.core.content.PhaseLabels
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.model.Language
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/** Mise en forme des dates et des phrases de prévision, dans la langue de l'appli. */
object Format {
    /** Noms de mois et de jours d'une langue (données CLDR), identiques sur Android et iOS. */
    private class Names(
        val monthsNominative: List<String>,
        val monthsGenitive: List<String>,
        val weekdays: List<String>,
        /** Initiales autonomes, du lundi au dimanche. */
        val narrowWeekdays: String,
        val dayMonth: (day: Int, month: Int, names: Names) -> String,
        val weekday: (weekday: String, dayMonth: String) -> String,
    )

    private val frenchMonths = listOf("janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre")
    private val spanishMonths = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
    private val polishNominative = listOf("styczeń", "luty", "marzec", "kwiecień", "maj", "czerwiec", "lipiec", "sierpień", "wrzesień", "październik", "listopad", "grudzień")
    private val polishGenitive = listOf("stycznia", "lutego", "marca", "kwietnia", "maja", "czerwca", "lipca", "sierpnia", "września", "października", "listopada", "grudnia")
    private val ukrainianNominative = listOf("січень", "лютий", "березень", "квітень", "травень", "червень", "липень", "серпень", "вересень", "жовтень", "листопад", "грудень")
    private val ukrainianGenitive = listOf("січня", "лютого", "березня", "квітня", "травня", "червня", "липня", "серпня", "вересня", "жовтня", "листопада", "грудня")
    private val germanMonths = listOf("Januar", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember")
    private val englishMonths = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    private val french = Names(
        frenchMonths, frenchMonths,
        listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"),
        "LMMJVSD",
        { day, month, n -> "$day ${n.monthsGenitive[month - 1]}" },
        { weekday, dayMonth -> "$weekday $dayMonth" },
    )
    private val english = Names(
        englishMonths, englishMonths,
        listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
        "MTWTFSS",
        { day, month, n -> "${n.monthsGenitive[month - 1]} $day" },
        { weekday, dayMonth -> "$weekday, $dayMonth" },
    )
    private val polish = Names(
        polishNominative, polishGenitive,
        listOf("poniedziałek", "wtorek", "środa", "czwartek", "piątek", "sobota", "niedziela"),
        "PWŚCPSN",
        { day, month, n -> "$day ${n.monthsGenitive[month - 1]}" },
        { weekday, dayMonth -> "$weekday, $dayMonth" },
    )
    private val ukrainian = Names(
        ukrainianNominative, ukrainianGenitive,
        listOf("понеділок", "вівторок", "середа", "четвер", "пʼятниця", "субота", "неділя"),
        "ПВСЧПСН",
        { day, month, n -> "$day ${n.monthsGenitive[month - 1]}" },
        { weekday, dayMonth -> "$weekday, $dayMonth" },
    )
    private val spanish = Names(
        spanishMonths, spanishMonths,
        listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"),
        "LMXJVSD",
        { day, month, n -> "$day de ${n.monthsGenitive[month - 1]}" },
        { weekday, dayMonth -> "$weekday, $dayMonth" },
    )
    private val german = Names(
        germanMonths, germanMonths,
        listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag"),
        "MDMDFSS",
        { day, month, n -> "$day. ${n.monthsGenitive[month - 1]}" },
        { weekday, dayMonth -> "$weekday, $dayMonth" },
    )

    private val current: Names
        get() = when (Language.current()) {
            Language.FR -> french
            Language.EN -> english
            Language.PL -> polish
            Language.UK -> ukrainian
            Language.ES -> spanish
            Language.DE -> german
        }

    private fun String.capitalized(): String = replaceFirstChar { it.uppercase() }

    private fun rawDayMonth(date: LocalDate, names: Names) = names.dayMonth(date.dayOfMonth, date.monthNumber, names)

    private fun rawDayOfWeek(date: LocalDate, names: Names) = names.weekdays[date.dayOfWeek.ordinal]

    fun narrowWeekday(date: LocalDate): String = current.narrowWeekdays[date.dayOfWeek.ordinal].toString().uppercase()

    /** Jour de la semaine abrégé sur trois lettres (« Jeu », « Thu »), pour les frises étroites. */
    fun shortWeekday(date: LocalDate): String = rawDayOfWeek(date, current).take(3).capitalized()

    /** Jour de la semaine à l'intérieur d'une phrase (« jeudi » en français, « Donnerstag » en allemand). */
    fun weekdayInSentence(date: LocalDate): String = rawDayOfWeek(date, current)

    fun dayMonth(date: LocalDate): String = rawDayMonth(date, current)

    /** Date complète avec l'année (« 5 décembre 2026 »), pour une échéance qui peut tomber l'an prochain. */
    fun dayMonthYear(date: LocalDate): String = when (Language.current()) {
        Language.EN -> "${dayMonth(date)}, ${date.year}"
        Language.ES -> "${dayMonth(date)} de ${date.year}"
        else -> "${dayMonth(date)} ${date.year}"
    }

    fun dayOfWeek(date: LocalDate): String = rawDayOfWeek(date, current).capitalized()

    fun weekday(date: LocalDate): String {
        val names = current
        return names.weekday(rawDayOfWeek(date, names), rawDayMonth(date, names)).capitalized()
    }

    fun monthYear(date: LocalDate): String = "${current.monthsNominative[date.monthNumber - 1]} ${date.year}".capitalized()

    /** Nombre de jours, avec l'accord de chaque langue : en français 0 et 1 restent au singulier, en anglais « 0 days ». */
    fun days(count: Int): String {
        val n = kotlin.math.abs(count)
        val fr = if (n <= 1) "jour" else "jours"
        val en = if (n == 1) "day" else "days"
        val es = if (n == 1) "día" else "días"
        val de = if (n == 1) "Tag" else "Tage"
        val pl = if (n == 1) "dzień" else "dni"
        val lastTwo = n % 100
        val last = n % 10
        val uk = when {
            last == 1 && lastTwo != 11 -> "день"
            last in 2..4 && lastTwo !in 12..14 -> "дні"
            else -> "днів"
        }
        return tr(fr = "$count $fr", en = "$count $en", pl = "$count $pl", uk = "$count $uk", es = "$count $es", de = "$count $de")
    }

    /** « 1 cycle », « 2 cycles » : le français met 0 et 1 au singulier (les autres langues gardent leur tournure « n of N cycles »). */
    fun cyclesFr(count: Int): String = if (count <= 1) "$count cycle" else "$count cycles"

    fun relativeDay(date: LocalDate, today: LocalDate): String = when (date) {
        today -> tr("Aujourd'hui", "Today", "Dzisiaj", "Сьогодні", "Hoy", "Heute")
        today.minusDays(1) -> tr("Hier", "Yesterday", "Wczoraj", "Вчора", "Ayer", "Gestern")
        else -> weekday(date)
    }

    /** Nom court de la phase en langage courant, pour les endroits serrés (anneau, légende, pastilles, calendrier). */
    fun phaseShort(phase: Phase): String = PhaseLabels.short(phase)

    /** Nom complet de la phase, avec le terme médical entre parenthèses, pour les titres de fiches et de cartes. */
    fun phaseTitle(phase: Phase): String = PhaseLabels.title(phase)

    /**
     * Vocabulaire médical des phases, réservé au bilan pour un soignant (ReportDocument, HealthReportScreen).
     * Ailleurs dans l'interface, utiliser [phaseShort] ou [phaseTitle].
     */
    fun phaseName(phase: Phase): String = when (phase) {
        Phase.MENSTRUAL -> tr("Règles", "Period", "Miesiączka", "Менструація", "Menstruación", "Periode")
        Phase.FOLLICULAR -> tr("Phase folliculaire", "Follicular phase", "Faza folikularna", "Фолікулярна фаза", "Fase folicular", "Follikelphase")
        Phase.OVULATION -> tr("Autour de l'ovulation", "Around ovulation", "Wokół owulacji", "Навколо овуляції", "En torno a la ovulación", "Rund um den Eisprung")
        Phase.LUTEAL -> tr("Phase lutéale", "Luteal phase", "Faza lutealna", "Лютеїнова фаза", "Fase lútea", "Lutealphase")
        Phase.LATE -> tr("Règles en retard", "Period late", "Spóźniona miesiączka", "Затримка менструації", "Retraso menstrual", "Periode verspätet")
    }

    /** Phrase principale de prévision, sans fausse précision. */
    fun nextPeriod(state: CycleState.Known): String {
        val next = state.next
        return when {
            state.inPeriod -> tr(
                fr = "Règles en cours, jour ${state.dayOfCycle}.",
                en = "Period in progress, day ${state.dayOfCycle}.",
                pl = "Trwa miesiączka, dzień ${state.dayOfCycle}.",
                uk = "Триває менструація, день ${state.dayOfCycle}.",
                es = "Menstruación en curso, día ${state.dayOfCycle}.",
                de = "Periode läuft, Tag ${state.dayOfCycle}.",
            )
            state.daysLate > 0 -> tr(
                fr = "Vos règles avaient été estimées vers le ${dayMonth(next.start)}. ${days(state.daysLate)} de retard.",
                en = "Your period was expected around ${dayMonth(next.start)}. ${days(state.daysLate)} late.",
                pl = "Miesiączka była przewidywana około ${dayMonth(next.start)}. Opóźnienie: ${days(state.daysLate)}.",
                uk = "Менструація очікувалася близько ${dayMonth(next.start)}. Затримка: ${days(state.daysLate)}.",
                es = "Se estimaba hacia el ${dayMonth(next.start)}. ${days(state.daysLate)} de retraso.",
                de = "Periode wurde um den ${dayMonth(next.start)} erwartet. ${days(state.daysLate)} überfällig.",
            )
            state.daysUntilNext <= 0 -> tr(
                fr = "Vos règles peuvent arriver d'un jour à l'autre.",
                en = "Your period may arrive any day now.",
                pl = "Miesiączka może pojawić się lada dzień.",
                uk = "Менструація може початися з дня на день.",
                es = "Tu menstruación puede llegar en cualquier momento.",
                de = "Deine Periode kann jeden Tag einsetzen.",
            )
            state.daysUntilNext == 1 -> tr(
                fr = "Prochaines règles probablement demain.",
                en = "Next period probably tomorrow.",
                pl = "Następna miesiączka prawdopodobnie jutro.",
                uk = "Наступна менструація, ймовірно, завтра.",
                es = "Próxima menstruación probablemente mañana.",
                de = "Nächste Periode wahrscheinlich morgen.",
            )
            else -> tr(
                fr = "Prochaines règles dans ${days(state.daysUntilNext)} environ, vers le ${dayMonth(next.start)}.",
                en = "Next period in about ${days(state.daysUntilNext)}, around ${dayMonth(next.start)}.",
                pl = "Następna miesiączka za około ${days(state.daysUntilNext)}, około ${dayMonth(next.start)}.",
                uk = "Наступна менструація приблизно через ${days(state.daysUntilNext)}, близько ${dayMonth(next.start)}.",
                es = "Próxima menstruación en unos ${days(state.daysUntilNext)}, hacia el ${dayMonth(next.start)}.",
                de = "Nächste Periode in etwa ${days(state.daysUntilNext)}, um den ${dayMonth(next.start)}.",
            )
        }
    }

    fun range(state: CycleState.Known): String {
        val margin = state.next.uncertaintyDays
        val marginSuffix = if (margin > 0) " (± $margin j)" else ""
        val marginSuffixEn = if (margin > 0) " (± $margin d)" else ""
        return tr(
            fr = "Plage probable : du ${dayMonth(state.next.earliest)} au ${dayMonth(state.next.latest)}$marginSuffix.",
            en = "Likely range: ${dayMonth(state.next.earliest)} to ${dayMonth(state.next.latest)}$marginSuffixEn.",
            pl = "Prawdopodobny przedział: od ${dayMonth(state.next.earliest)} do ${dayMonth(state.next.latest)}$marginSuffixEn.",
            uk = "Ймовірний проміжок: з ${dayMonth(state.next.earliest)} до ${dayMonth(state.next.latest)}$marginSuffixEn.",
            es = "Rango probable: del ${dayMonth(state.next.earliest)} al ${dayMonth(state.next.latest)}$marginSuffixEn.",
            de = "Wahrscheinlicher Zeitraum: ${dayMonth(state.next.earliest)} bis ${dayMonth(state.next.latest)}$marginSuffixEn.",
        )
    }

    fun fertileWindow(state: CycleState.Known): String = tr(
        fr = "Fenêtre fertile estimée : du ${dayMonth(state.fertileWindow.start)} au ${dayMonth(state.fertileWindow.endInclusive)} (ovulation estimée vers le ${dayMonth(state.ovulationDate)}).",
        en = "Estimated fertile window: ${dayMonth(state.fertileWindow.start)} to ${dayMonth(state.fertileWindow.endInclusive)} (estimated ovulation around ${dayMonth(state.ovulationDate)}).",
        pl = "Szacowane dni płodne: od ${dayMonth(state.fertileWindow.start)} do ${dayMonth(state.fertileWindow.endInclusive)} (szacowana owulacja około ${dayMonth(state.ovulationDate)}).",
        uk = "Орієнтовне фертильне вікно: з ${dayMonth(state.fertileWindow.start)} до ${dayMonth(state.fertileWindow.endInclusive)} (овуляція близько ${dayMonth(state.ovulationDate)}).",
        es = "Ventana fértil estimada: del ${dayMonth(state.fertileWindow.start)} al ${dayMonth(state.fertileWindow.endInclusive)} (ovulación estimada hacia el ${dayMonth(state.ovulationDate)}).",
        de = "Geschätztes fruchtbares Fenster: ${dayMonth(state.fertileWindow.start)} bis ${dayMonth(state.fertileWindow.endInclusive)} (geschätzter Eisprung um den ${dayMonth(state.ovulationDate)}).",
    )

    /**
     * Une seule phrase de fiabilité : niveau de confiance et nombre de cycles notés ([cycles]).
     * Sans cycle noté, la phrase ne cite aucun nombre.
     */
    fun reliability(confidence: Confidence, cycles: Int): String {
        val n = cycles
        val one = n == 1
        return when (confidence) {
            Confidence.PROVISIONAL -> if (n <= 0) tr(
                fr = "Estimation provisoire : elle s'affinera dès vos prochains cycles.",
                en = "Provisional estimate: it will get more precise with your next cycles.",
                pl = "Szacunek wstępny: stanie się dokładniejszy z kolejnymi cyklami.",
                uk = "Попередня оцінка: вона стане точнішою з наступними циклами.",
                es = "Estimación provisional: se afinará con tus próximos ciclos.",
                de = "Vorläufige Schätzung: wird mit den nächsten Zyklen genauer.",
            ) else tr(
                fr = "Estimation provisoire, fondée sur $n cycle${if (one) "" else "s"} noté${if (one) "" else "s"} : elle se fiabilise à chaque cycle.",
                en = "Provisional estimate, based on $n logged cycle${if (one) "" else "s"}: it becomes more reliable with each cycle.",
                pl = "Szacunek wstępny, oparty na $n zapisanych cyklach: z każdym cyklem staje się wiarygodniejszy.".let { if (one) it.replace("zapisanych cyklach", "zapisanym cyklu") else it },
                uk = "Попередня оцінка на основі $n записаних циклів: з кожним циклом вона стає надійнішою.".let { if (one) it.replace("записаних циклів", "записаного циклу") else it },
                es = "Estimación provisional, basada en $n ciclo${if (one) "" else "s"} anotado${if (one) "" else "s"}: se vuelve más fiable con cada ciclo.",
                de = "Vorläufige Schätzung, basierend auf $n eingetragenen ${if (one) "Zyklus" else "Zyklen"}: wird mit jedem Zyklus verlässlicher.",
            )
            Confidence.LOW -> if (n <= 0) tr(
                fr = "Estimation encore approximative : elle s'appuie sur peu de cycles.",
                en = "Still a rough estimate: it is based on only a few cycles.",
                pl = "Szacunek orientacyjny: opiera się na niewielu cyklach.",
                uk = "Ще приблизна оцінка: базується лише на кількох циклах.",
                es = "Estimación aún aproximada: se basa en pocos ciclos.",
                de = "Noch ungefähre Schätzung: basiert auf wenigen Zyklen.",
            ) else tr(
                fr = "Estimation encore approximative, fondée sur $n cycle${if (one) "" else "s"} noté${if (one) "" else "s"} : elle se fiabilise à chaque cycle.",
                en = "Still a rough estimate, based on $n logged cycle${if (one) "" else "s"}: it becomes more reliable with each cycle.",
                pl = "Szacunek orientacyjny, oparty na $n zapisanych cyklach: z każdym cyklem staje się wiarygodniejszy.".let { if (one) it.replace("zapisanych cyklach", "zapisanym cyklu") else it },
                uk = "Ще приблизна оцінка на основі $n записаних циклів: з кожним циклом вона стає надійнішою.".let { if (one) it.replace("записаних циклів", "записаного циклу") else it },
                es = "Estimación aún aproximada, basada en $n ciclo${if (one) "" else "s"} anotado${if (one) "" else "s"}: se vuelve más fiable con cada ciclo.",
                de = "Noch ungefähre Schätzung, basierend auf $n eingetragenen ${if (one) "Zyklus" else "Zyklen"}: wird mit jedem Zyklus verlässlicher.",
            )
            Confidence.GOOD -> if (n <= 0) tr(
                fr = "Estimation fondée sur vos derniers cycles.",
                en = "Estimate based on your recent cycles.",
                pl = "Szacunek oparty na Twoich ostatnich cyklach.",
                uk = "Оцінка на основі ваших останніх циклів.",
                es = "Estimación basada en tus últimos ciclos.",
                de = "Schätzung auf Basis deiner letzten Zyklen.",
            ) else tr(
                fr = "Estimation fondée sur $n cycle${if (one) "" else "s"} noté${if (one) "" else "s"} ; elle se fiabilise à chaque cycle.",
                en = "Estimate based on $n logged cycle${if (one) "" else "s"}; it becomes more reliable with each cycle.",
                pl = "Szacunek oparty na $n zapisanych cyklach; z każdym cyklem staje się wiarygodniejszy.".let { if (one) it.replace("zapisanych cyklach", "zapisanym cyklu") else it },
                uk = "Оцінка на основі $n записаних циклів; з кожним циклом вона стає надійнішою.".let { if (one) it.replace("записаних циклів", "записаного циклу") else it },
                es = "Estimación basada en $n ciclo${if (one) "" else "s"} anotado${if (one) "" else "s"}; se vuelve más fiable con cada ciclo.",
                de = "Schätzung auf Basis von $n eingetragenen ${if (one) "Zyklus" else "Zyklen"}; wird mit jedem Zyklus verlässlicher.",
            )
        }
    }

    /** Vrai si la fenêtre fertile et ses repères (anneau, calendrier) sont affichés : réglage actif, estimation disponible, cycles réguliers. */
    fun showsFertileWindow(state: CycleState.Known, showFertility: Boolean, irregular: Boolean): Boolean =
        showFertility && !irregular && state.fertilityStatus == FertilityStatus.AVAILABLE

    /** Pourquoi la fenêtre fertile n'est pas affichée, ou ce qui la remplace ; null si elle est affichée. */
    fun fertilityNote(state: CycleState.Known, irregular: Boolean): String? = when (state.fertilityStatus) {
        FertilityStatus.AVAILABLE -> if (irregular) tr(
            fr = "Fenêtre fertile masquée : avec des cycles irréguliers, elle serait trop incertaine.",
            en = "Fertile window hidden: with irregular cycles, it would be too uncertain.",
            pl = "Okno płodne ukryte: przy nieregularnych cyklach byłoby zbyt niepewne.",
            uk = "Фертильне вікно приховано: за нерегулярних циклів воно було б надто непевним.",
            es = "Ventana fértil oculta: con ciclos irregulares sería demasiado incierta.",
            de = "Fruchtbares Fenster ausgeblendet: bei unregelmäßigen Zyklen wäre es zu unsicher.",
        ) else null
        FertilityStatus.NEEDS_MORE_CYCLES -> {
            val missing = (CycleConfig.MIN_CYCLES_FOR_FERTILITY - state.stats.completedCycles).coerceAtLeast(1)
            tr(
                fr = "Fenêtre fertile : estimation proposée après ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} cycles notés (encore $missing). D'ici là, elle serait trop souvent fausse.",
                en = "Fertile window: an estimate is offered after ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} logged cycles ($missing to go). Until then, it would be wrong too often.",
                pl = "Okno płodne: szacunek pojawi się po ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} zapisanych cyklach (jeszcze $missing). Do tego czasu zbyt często byłby błędny.",
                uk = "Фертильне вікно: оцінка з'явиться після ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} записаних циклів (ще $missing). До того вона надто часто помилялася б.",
                es = "Ventana fértil: se propondrá una estimación tras ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} ciclos anotados (${if (missing == 1) "falta 1" else "faltan $missing"}). Hasta entonces, fallaría demasiado a menudo.",
                de = "Fruchtbares Fenster: Eine Schätzung gibt es nach ${CycleConfig.MIN_CYCLES_FOR_FERTILITY} eingetragenen Zyklen (noch $missing). Bis dahin wäre sie zu oft falsch.",
            )
        }
        FertilityStatus.LATE -> tr(
            fr = "Fenêtre fertile masquée : vos règles sont en retard, l'estimation de ce cycle ne tient plus.",
            en = "Fertile window hidden: your period is late, so this cycle's estimate no longer holds.",
            pl = "Okno płodne ukryte: miesiączka się spóźnia, szacunek dla tego cyklu przestaje obowiązywać.",
            uk = "Фертильне вікно приховано: місячні запізнюються, оцінка для цього циклу вже не діє.",
            es = "Ventana fértil oculta: la regla se retrasa y la estimación de este ciclo ya no es válida.",
            de = "Fruchtbares Fenster ausgeblendet: Deine Periode ist verspätet, die Schätzung für diesen Zyklus gilt nicht mehr.",
        )
        FertilityStatus.OVULATION_CONFIRMED -> {
            val date = dayMonth(state.ovulationDate)
            tr(
                fr = "Ovulation probable vers le $date, d'après votre température.",
                en = "Ovulation likely around $date, based on your temperature.",
                pl = "Owulacja prawdopodobnie około $date, według Twojej temperatury.",
                uk = "Овуляція, ймовірно, близько $date, за вашою температурою.",
                es = "Ovulación probable hacia el $date, según tu temperatura.",
                de = "Eisprung wahrscheinlich um den $date, laut deiner Temperatur.",
            )
        }
    }

    /** Transparence de la prévision : comment la température l'a précisée (la fiabilité par nombre de cycles est dans [reliability]). */
    /** [showOvulation] : réglage de la fenêtre fertile actif et adulte ; sinon, aucune date d'ovulation n'est montrée. */
    fun forecastBasis(state: CycleState.Known, showOvulation: Boolean): List<String> = buildList {
        if (state.stats.temperatureAnchored && !showOvulation) {
            add(
                tr(
                    fr = "Date affinée par la montée de votre température ; elle se précisera encore au fil des cycles avec relevés.",
                    en = "Date refined by the rise in your temperature; it will get more precise over cycles with readings.",
                    pl = "Data doprecyzowana dzięki wzrostowi temperatury; z kolejnymi cyklami z pomiarami będzie jeszcze dokładniejsza.",
                    uk = "Дату уточнено за підвищенням вашої температури; з кожним циклом із вимірюваннями вона ставатиме точнішою.",
                    es = "Fecha afinada por la subida de tu temperatura; se precisará más con los ciclos con registros.",
                    de = "Datum anhand des Temperaturanstiegs präzisiert; mit weiteren Zyklen mit Messwerten wird es noch genauer.",
                ),
            )
        }
        if (state.stats.temperatureAnchored && showOvulation) {
            val date = dayMonth(state.ovulationDate)
            val l = state.lutealDays
            val k = state.lutealCyclesObserved
            val measured = k >= CycleConfig.MIN_CYCLES_FOR_PERSONAL_LUTEAL
            add(
                tr(
                    fr = "Date affinée par votre température : ovulation probable vers le $date, règles en général $l jours plus tard. " +
                        if (measured) "(valeur mesurée sur vos $k derniers cycles)" else "($l jours est une valeur moyenne ; elle deviendra la vôtre après 2 cycles avec des relevés de température.)",
                    en = "Date refined by your temperature: ovulation likely around $date, period usually $l days later. " +
                        if (measured) "(value measured over your last $k cycles)" else "($l days is an average value; it will become yours after 2 cycles with temperature readings.)",
                    pl = "Data doprecyzowana na podstawie temperatury: owulacja prawdopodobnie około $date, miesiączka zwykle $l dni później. " +
                        if (measured) "(wartość zmierzona na podstawie Twoich ostatnich $k cykli)" else "($l dni to wartość średnia; stanie się Twoją po 2 cyklach z pomiarami temperatury.)",
                    uk = "Дату уточнено за вашою температурою: овуляція, ймовірно, близько $date, місячні зазвичай через $l днів. " +
                        if (measured) "(значення виміряно за вашими останніми $k циклами)" else "($l днів — усереднене значення; воно стане вашим після 2 циклів із записами температури.)",
                    es = "Fecha afinada con tu temperatura: ovulación probable hacia el $date, la regla suele llegar $l días después. " +
                        if (measured) "(valor medido en tus últimos $k ciclos)" else "($l días es un valor medio; pasará a ser el tuyo tras 2 ciclos con registros de temperatura.)",
                    de = "Datum anhand deiner Temperatur präzisiert: Eisprung wahrscheinlich um den $date, Periode meist $l Tage später. " +
                        if (measured) "(gemessen an deinen letzten $k Zyklen)" else "($l Tage ist ein Durchschnittswert; nach 2 Zyklen mit Temperaturwerten wird es dein eigener Wert.)",
                ),
            )
        }
    }
}
