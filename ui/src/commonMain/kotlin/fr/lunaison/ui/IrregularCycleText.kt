package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleMarkers
import fr.lunaison.core.cycle.IrregularCycleGuide
import fr.lunaison.core.cycle.ObservedRange
import fr.lunaison.core.cycle.ObservedRangePosition
import fr.lunaison.core.model.Language
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr

/**
 * Textes d'aide pour les cycles irréguliers : repères tirés de l'historique de la personne, jamais une prévision,
 * et repères cliniques (FIGO 2018, ACOG 2015 avant 18 ans) pour préparer une consultation, sans diagnostic.
 */
internal object IrregularCycleText {

    fun dayOfCycle(day: Int) = tr(
        "Jour $day depuis le début de vos dernières règles",
        "Day $day since your last period started",
        pl = "Dzień $day od początku ostatniej miesiączki",
        uk = "День $day від початку останньої менструації",
        es = "Día $day desde el inicio de tu última regla",
        de = "Tag $day seit Beginn deiner letzten Periode",
    )

    /** Plage tirée de l'historique ; [adult] autorise la mention d'un test de grossesse. */
    fun range(range: ObservedRange, adult: Boolean): String {
        val shortest = range.shortest
        val longest = Format.days(range.longest)
        val from = Format.dayMonth(range.from)
        val to = Format.dayMonth(range.to)
        if (range.position != ObservedRangePosition.BEYOND) {
            return tr(
                "Vos intervalles notés vont de $shortest à $longest : des règles entre le $from et le $to correspondraient à ce que vous avez déjà vécu.",
                "Your recorded intervals range from $shortest to $longest: a period between $from and $to would match what you have already experienced.",
                pl = "Twoje zapisane odstępy wynoszą od $shortest do $longest: miesiączka między $from a $to odpowiadałaby temu, czego już doświadczyłaś.",
                uk = "Ваші записані проміжки становлять від $shortest до $longest: менструація між $from і $to відповідала б тому, що ви вже мали.",
                es = "Tus intervalos anotados van de $shortest a $longest: una regla entre el $from y el $to coincidiría con lo que ya has vivido.",
                de = "Deine eingetragenen Abstände liegen zwischen $shortest und $longest: Eine Periode zwischen $from und $to entspräche dem, was du schon erlebt hast.",
            )
        }
        val beyond = tr(
            "Vous avez dépassé votre plus long intervalle noté ($longest). C'est fréquent avec des cycles irréguliers.",
            "You are past your longest recorded interval ($longest). This is common with irregular cycles.",
            pl = "Minął już Twój najdłuższy zapisany odstęp ($longest). To częste przy nieregularnych cyklach.",
            uk = "Ви вже перевищили свій найдовший записаний проміжок ($longest). Це часто буває за нерегулярних циклів.",
            es = "Has superado tu intervalo anotado más largo ($longest). Es frecuente con ciclos irregulares.",
            de = "Dein längster eingetragener Abstand ($longest) ist überschritten. Das ist bei unregelmäßigen Zyklen häufig.",
        )
        if (!adult) return beyond
        return beyond + " " + tr(
            "Si une grossesse est possible, un test peut lever le doute.",
            "If pregnancy is possible, a test can settle the question.",
            pl = "Jeśli ciąża jest możliwa, test może rozwiać wątpliwości.",
            uk = "Якщо вагітність можлива, тест допоможе розвіяти сумніви.",
            es = "Si es posible un embarazo, una prueba puede despejar la duda.",
            de = "Wenn eine Schwangerschaft möglich ist, kann ein Test Klarheit bringen.",
        )
    }

    fun rangeNote() = tr(
        "Repère tiré de votre historique, pas une prévision.",
        "Based on your history, not a prediction.",
        pl = "Punkt odniesienia z Twojej historii, a nie prognoza.",
        uk = "Орієнтир на основі вашої історії, а не прогноз.",
        es = "Referencia basada en tu historial, no una previsión.",
        de = "Anhaltspunkt aus deinem Verlauf, keine Vorhersage.",
    )

    /** En allemand, les noms gardent leur majuscule. */
    private fun names(signs: List<Symptom>) =
        signs.joinToString(", ") { if (Language.current() == Language.DE) it.label else it.label.lowercase() }

    fun warningSigns(signs: List<Symptom>): String {
        val list = names(signs)
        return tr(
            "Avant vos règles, vous avez souvent noté : $list.",
            "Before your periods, you have often logged: $list.",
            pl = "Przed miesiączką często zapisywałaś: $list.",
            uk = "Перед менструацією ви часто записували: $list.",
            es = "Antes de tu regla sueles anotar: $list.",
            de = "Vor deiner Periode hast du oft eingetragen: $list.",
        )
    }

    fun recentWarningSigns(signs: List<Symptom>): String {
        val list = names(signs)
        return tr(
            "Noté ces derniers jours : $list. Dans votre historique, cela a souvent précédé vos règles.",
            "Logged in the last few days: $list. In your history, this has often come before your period.",
            pl = "Zapisane w ostatnich dniach: $list. W Twojej historii często poprzedzało to miesiączkę.",
            uk = "Записано за останні дні: $list. У вашій історії це часто передувало менструації.",
            es = "Anotado estos últimos días: $list. En tu historial, esto suele preceder a la regla.",
            de = "In den letzten Tagen eingetragen: $list. In deinem Verlauf ging das oft deiner Periode voraus.",
        )
    }

    /** Lignes de l'accueil, dans l'ordre d'affichage. */
    fun homeLines(guide: IrregularCycleGuide, adult: Boolean): List<String> = buildList {
        if (!guide.inPeriod) guide.dayOfCycle?.let { add(dayOfCycle(it)) }
        guide.observedRange?.let { add(range(it, adult)) }
        if (guide.recentWarningSigns.isNotEmpty()) {
            add(recentWarningSigns(guide.recentWarningSigns))
        } else if (guide.warningSigns.isNotEmpty()) {
            add(warningSigns(guide.warningSigns))
        }
    }

    fun markersTitle() = tr(
        "Repères pour en parler avec un professionnel",
        "Reference points to discuss with a health professional",
        pl = "Punkty odniesienia do rozmowy z lekarzem",
        uk = "Орієнтири для розмови з лікарем",
        es = "Referencias para hablar con un profesional",
        de = "Anhaltspunkte für das Gespräch mit Fachleuten",
    )

    fun markerLines(markers: CycleMarkers): List<String> = buildList {
        val a = markers.usualRange.first
        val b = markers.usualRange.last
        val span = if (markers.shortest == markers.longest) {
            Format.days(markers.longest)
        } else {
            "${markers.shortest}–${Format.days(markers.longest)}"
        }
        add(
            ReportText.labelValue(
                tr(
                    "Intervalle le plus court et le plus long", "Shortest and longest interval",
                    pl = "Najkrótszy i najdłuższy odstęp", uk = "Найкоротший і найдовший проміжок",
                    es = "Intervalo más corto y más largo", de = "Kürzester und längster Abstand",
                ),
                span,
            ),
        )
        markers.variation?.let { variation ->
            add(
                ReportText.labelValue(
                    tr(
                        "Écart entre les deux", "Difference between them",
                        pl = "Różnica między nimi", uk = "Різниця між ними",
                        es = "Diferencia entre ambos", de = "Unterschied zwischen beiden",
                    ),
                    Format.days(variation),
                ),
            )
        }
        add(
            ReportText.labelValue(
                tr(
                    "Intervalles hors de la plage habituelle ($a à $b jours)",
                    "Intervals outside the usual range ($a to $b days)",
                    pl = "Odstępy poza typowym zakresem ($a–$b dni)",
                    uk = "Проміжки поза звичним діапазоном ($a–$b днів)",
                    es = "Intervalos fuera del rango habitual ($a a $b días)",
                    de = "Abstände außerhalb des üblichen Bereichs ($a bis $b Tage)",
                ),
                "${markers.shortIntervals + markers.longIntervals} / ${markers.intervalsCount}",
            ),
        )
        if (markers.longBleeds > 0) {
            add(
                ReportText.labelValue(
                    tr(
                        "Règles de plus de 8 jours", "Periods longer than 8 days",
                        pl = "Miesiączki dłuższe niż 8 dni", uk = "Менструації довші за 8 днів",
                        es = "Reglas de más de 8 días", de = "Perioden länger als 8 Tage",
                    ),
                    markers.longBleeds.toString(),
                ),
            )
        }
    }

    fun markersReference(markers: CycleMarkers): String {
        val a = markers.usualRange.first
        val b = markers.usualRange.last
        return if (markers.variationApplies) {
            tr(
                "Repères habituels : cycles de $a à $b jours, écart d'au plus 7 à 9 jours entre le plus court et le plus long, règles d'au plus 8 jours (FIGO 2018).",
                "Usual reference points: cycles of $a to $b days, at most 7 to 9 days between the shortest and longest, periods of at most 8 days (FIGO 2018).",
                pl = "Typowe punkty odniesienia: cykle od $a do $b dni, różnica najwyżej 7–9 dni między najkrótszym a najdłuższym, miesiączka najwyżej 8 dni (FIGO 2018).",
                uk = "Звичні орієнтири: цикли від $a до $b днів, різниця між найкоротшим і найдовшим не більше 7–9 днів, менструація не довше 8 днів (FIGO 2018).",
                es = "Referencias habituales: ciclos de $a a $b días, como máximo 7 a 9 días entre el más corto y el más largo, reglas de 8 días como máximo (FIGO 2018).",
                de = "Übliche Anhaltspunkte: Zyklen von $a bis $b Tagen, höchstens 7 bis 9 Tage zwischen dem kürzesten und dem längsten, Perioden von höchstens 8 Tagen (FIGO 2018).",
            )
        } else {
            tr(
                "Avant 18 ans : cycles de $a à $b jours ; des variations d'un cycle à l'autre sont habituelles (ACOG 2015).",
                "Under 18: cycles of $a to $b days; variation from one cycle to the next is common (ACOG 2015).",
                pl = "Przed 18. rokiem życia: cykle od $a do $b dni; różnice między cyklami są częste (ACOG 2015).",
                uk = "До 18 років: цикли від $a до $b днів; різниця між циклами є звичною (ACOG 2015).",
                es = "Antes de los 18 años: ciclos de $a a $b días; las variaciones entre ciclos son habituales (ACOG 2015).",
                de = "Unter 18: Zyklen von $a bis $b Tagen; Schwankungen von Zyklus zu Zyklus sind häufig (ACOG 2015).",
            )
        }
    }

    fun outsideAdvice() = tr(
        "Certaines données notées sortent de ces repères. Si ce n'est pas déjà fait, vous pouvez en parler à un professionnel de santé : des cycles irréguliers ont des causes variées, souvent simples à explorer.",
        "Some of your recorded data falls outside these reference points. If you have not done so yet, you can talk to a health professional about it: irregular cycles have many possible causes, often easy to look into.",
        pl = "Część zapisanych danych wykracza poza te punkty odniesienia. Jeśli jeszcze tego nie zrobiłaś, możesz porozmawiać o tym z lekarzem: nieregularne cykle mają wiele możliwych przyczyn, często łatwych do sprawdzenia.",
        uk = "Частина записаних даних виходить за ці орієнтири. Якщо ви ще цього не зробили, можете поговорити про це з лікарем: нерегулярні цикли мають багато можливих причин, які часто легко перевірити.",
        es = "Algunos datos anotados quedan fuera de estas referencias. Si aún no lo has hecho, puedes hablarlo con un profesional de la salud: los ciclos irregulares tienen muchas causas posibles, a menudo fáciles de estudiar.",
        de = "Einige eingetragene Daten liegen außerhalb dieser Anhaltspunkte. Falls noch nicht geschehen, kannst du mit einer Ärztin oder einem Arzt darüber sprechen: Unregelmäßige Zyklen haben viele mögliche Ursachen, die sich oft einfach abklären lassen.",
    )

    fun worthMentioning(): String = ReportText.labelValue(
        tr(
            "Utile à signaler lors d'un rendez-vous", "Worth mentioning at an appointment",
            pl = "Warto wspomnieć podczas wizyty", uk = "Варто згадати на прийомі",
            es = "Conviene mencionar en la consulta", de = "Beim Termin erwähnenswert",
        ),
        tr(
            "arrêt récent d'une contraception, allaitement, variation de poids, sport intense ou stress, acné ou pilosité nouvelles, écoulement par les mamelons, bouffées de chaleur",
            "recently stopping contraception, breastfeeding, weight change, intense exercise or stress, new acne or hair growth, nipple discharge, hot flashes",
            pl = "niedawne odstawienie antykoncepcji, karmienie piersią, zmiana masy ciała, intensywny sport lub stres, nowy trądzik lub owłosienie, wydzielina z brodawek, uderzenia gorąca",
            uk = "нещодавнє припинення контрацепції, грудне вигодовування, зміна ваги, інтенсивний спорт або стрес, нові висипання чи ріст волосся, виділення із сосків, припливи жару",
            es = "haber dejado hace poco un anticonceptivo, lactancia, cambio de peso, deporte intenso o estrés, acné o vello nuevos, secreción por los pezones, sofocos",
            de = "kürzlich abgesetzte Verhütung, Stillen, Gewichtsveränderung, intensiver Sport oder Stress, neue Akne oder Behaarung, Absonderung aus den Brustwarzen, Hitzewallungen",
        ),
    )

    /** Toutes les lignes du bloc « repères », pour l'écran comme pour le bilan exporté. */
    fun markerBlock(markers: CycleMarkers): List<String> = buildList {
        addAll(markerLines(markers))
        add(markersReference(markers))
        if (markers.outsideUsualMarkers) {
            add(outsideAdvice())
            add(worthMentioning())
        }
    }
}
