package fr.lunaison.core.cycle

import fr.lunaison.core.model.tr

/**
 * Explique simplement sur quoi repose l'estimation du prochain cycle, sans diagnostic ni fausse certitude.
 */
object PredictionExplanation {

    fun lines(state: CycleState.Known): List<String> = buildList {
        val stats = state.stats
        when (stats.confidence) {
            Confidence.PROVISIONAL -> add(
                tr(
                    "Estimation provisoire : elle repose sur vos réponses de départ, en attendant un premier cycle complet.",
                    "Provisional estimate: based on your initial answers until a first complete cycle is logged.",
                    pl = "Wstępne szacowanie: opiera się na początkowych odpowiedziach, do czasu zapisania pierwszego pełnego cyklu.",
                    uk = "Попередній прогноз: базується на початкових відповідях, доки не буде записано перший повний цикл.",
                    es = "Estimación provisional: se basa en tus respuestas iniciales hasta registrar un primer ciclo completo.",
                    de = "Vorläufige Schätzung: basiert auf deinen Startangaben, bis ein erster vollständiger Zyklus eingetragen ist.",
                ),
            )
            Confidence.LOW -> {
                val count = stats.completedCycles
                add(
                    tr(
                        "Estimation prudente basée sur $count cycle(s) complet(s) : l'intervalle reste large tant que l'historique est court ou variable.",
                        "Cautious estimate based on $count complete cycle(s): the range stays wide while history is short or variable.",
                        pl = "Ostrożne szacowanie na podstawie pełnych cykli ($count): przedział pozostaje szeroki, gdy historia jest krótka lub zmienna.",
                        uk = "Обережний прогноз на основі повних циклів ($count): діапазон залишається широким, поки історія коротка або мінлива.",
                        es = "Estimación prudente basada en $count ciclo(s) completo(s): el rango sigue siendo amplio mientras el historial sea corto o variable.",
                        de = "Vorsichtige Schätzung aus $count vollständigen Zyklus/Zyklen: Der Bereich bleibt breit, solange die Historie kurz oder schwankend ist.",
                    ),
                )
            }
            Confidence.GOOD -> {
                val count = stats.completedCycles
                add(
                    tr(
                        "Calculé à partir de $count cycles complets récents, en donnant davantage de poids aux derniers.",
                        "Calculated from $count recent complete cycles, giving more weight to the most recent ones.",
                        pl = "Obliczono na podstawie $count ostatnich pełnych cykli z większą wagą dla najnowszych.",
                        uk = "Розраховано за $count останніми повними циклами з більшою вагою для найновіших.",
                        es = "Calculado a partir de $count ciclos completos recientes, dando más peso a los últimos.",
                        de = "Berechnet aus $count jüngsten vollständigen Zyklen, wobei die neuesten stärker gewichtet werden.",
                    ),
                )
            }
        }
        if (stats.temperatureAnchored) {
            val luteal = state.lutealDays
            add(
                tr(
                    "Une montée de température basale a été repérée sur ce cycle : la date est resserrée autour de votre phase lutéale habituelle ($luteal jours).",
                    "A basal temperature shift was detected in this cycle: the date is narrowed around your usual luteal phase ($luteal days).",
                    pl = "W tym cyklu wykryto skok temperatury podstawowej: data jest zawężona wokół typowej fazy lutealnej ($luteal dni).",
                    uk = "У цьому циклі виявлено підйом базальної температури: дату уточнено за вашою звичною лютеїновою фазою ($luteal дн.).",
                    es = "Se detectó una subida de temperatura basal en este ciclo: la fecha se ajusta a tu fase lútea habitual ($luteal días).",
                    de = "In diesem Zyklus wurde ein Anstieg der Basaltemperatur erkannt: Das Datum wird anhand deiner üblichen Lutealphase ($luteal Tage) eingegrenzt.",
                ),
            )
        }
        if (stats.sustainedShiftDetected) {
            add(
                tr(
                    "Un changement durable de durée semble s'installer sur les derniers cycles : la prévision s'adapte à ce nouveau rythme.",
                    "A lasting shift in cycle length appears across your recent cycles: the forecast adapts to this new rhythm.",
                    pl = "W ostatnich cyklach widać trwałą zmianę długości: prognoza dopasowuje się do nowego rytmu.",
                    uk = "В останніх циклах помітна тривала зміна тривалості: прогноз адаптується до нового ритму.",
                    es = "Se aprecia un cambio duradero de duración en los últimos ciclos: la previsión se adapta a este nuevo ritmo.",
                    de = "In den letzten Zyklen zeigt sich eine anhaltende Veränderung der Dauer: Die Prognose passt sich dem neuen Rhythmus an.",
                ),
            )
        } else if (stats.outlierCyclesCount > 0) {
            val n = stats.outlierCyclesCount
            add(
                tr(
                    "$n cycle(s) atypique(s) a/ont été pondéré(s) à la baisse pour éviter de fausser la fenêtre.",
                    "$n outlier cycle(s) were downweighted to avoid skewing the window.",
                    pl = "Nietypowe cykle ($n) otrzymały mniejszą wagę, aby nie zniekształcać przedziału.",
                    uk = "Нетипові цикли ($n) отримали меншу вагу, щоб не спотворювати діапазон.",
                    es = "Se redujo el peso de $n ciclo(s) atípico(s) para no desviar la ventana.",
                    de = "$n Ausreißer-Zyklus/Zyklen wurden geringer gewichtet, um das Fenster nicht zu verzerren.",
                ),
            )
        }
    }
}
