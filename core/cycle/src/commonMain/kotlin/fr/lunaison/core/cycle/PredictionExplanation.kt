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
                val one = count == 1
                val plOne = if (one) "pełnego cyklu" else "pełnych cykli"
                val ukOne = if (count % 10 == 1 && count % 100 != 11) "повного циклу" else "повних циклів"
                add(
                    tr(
                        "Estimation prudente basée sur $count ${if (one) "cycle complet" else "cycles complets"} : l'intervalle reste large tant que l'historique est court ou variable.",
                        "Cautious estimate based on $count complete ${if (one) "cycle" else "cycles"}: the range stays wide while history is short or variable.",
                        pl = "Ostrożne szacowanie na podstawie $count $plOne: przedział pozostaje szeroki, gdy historia jest krótka lub zmienna.",
                        uk = "Обережний прогноз на основі $count $ukOne: діапазон залишається широким, поки історія коротка або мінлива.",
                        es = "Estimación prudente basada en $count ${if (one) "ciclo completo" else "ciclos completos"}: el rango sigue siendo amplio mientras el historial sea corto o variable.",
                        de = "Vorsichtige Schätzung aus $count ${if (one) "vollständigen Zyklus" else "vollständigen Zyklen"}: Der Bereich bleibt breit, solange die Historie kurz oder schwankend ist.",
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
            val one = n == 1
            val pl = when {
                one -> "nietypowy cykl otrzymał"
                n % 10 in 2..4 && n % 100 !in 12..14 -> "nietypowe cykle otrzymały"
                else -> "nietypowych cykli otrzymało"
            }
            val uk = when {
                n % 10 == 1 && n % 100 != 11 -> "нетиповий цикл отримав"
                n % 10 in 2..4 && n % 100 !in 12..14 -> "нетипові цикли отримали"
                else -> "нетипових циклів отримали"
            }
            add(
                tr(
                    "$n ${if (one) "cycle atypique a été pondéré" else "cycles atypiques ont été pondérés"} à la baisse pour éviter de fausser la fenêtre.",
                    "$n ${if (one) "outlier cycle was" else "outlier cycles were"} downweighted to avoid skewing the window.",
                    pl = "$n $pl mniejszą wagę, aby nie zniekształcać przedziału.",
                    uk = "$n $uk меншу вагу, щоб не спотворювати діапазон.",
                    es = "Se redujo el peso de $n ${if (one) "ciclo atípico" else "ciclos atípicos"} para no desviar la ventana.",
                    de = "$n ${if (one) "Ausreißer-Zyklus wurde" else "Ausreißer-Zyklen wurden"} geringer gewichtet, um das Fenster nicht zu verzerren.",
                ),
            )
        }
    }
}
