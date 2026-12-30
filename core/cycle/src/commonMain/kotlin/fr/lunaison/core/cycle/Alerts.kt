package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import kotlinx.datetime.LocalDate

/**
 * Signaux qui méritent d'en parler à un professionnel de santé. Jamais un diagnostic :
 * l'appli dit ce qu'elle a remarqué et pourquoi ça vaut un avis.
 */
enum class AlertKind(val articleId: String) {
    SEVERE_PAIN("consulter"),
    LONG_PERIOD("consulter"),
    HEAVY_FLOW("consulter"),
    CYCLE_LENGTH("consulter"),
    IRREGULAR("consulter"),
    NO_PERIOD("consulter"),
    SPOTTING("consulter"),
    CYCLIC_DISTRESS("consulter"),
    PREGNANCY_BLEEDING("consulter"),
    PCOS_SIGNS("sopk"),
    ;

    /** Si vrai, l'alerte reste masquée définitivement une fois fermée. */
    val permanentDismiss: Boolean get() = this == PCOS_SIGNS

    val title: String get() = when (this) {
        SEVERE_PAIN -> tr(
            fr = "Des douleurs fortes à plusieurs reprises",
            en = "Severe pain more than once",
            pl = "Silny ból, który się powtarza",
            uk = "Сильний біль, що повторюється",
            es = "Dolores fuertes en varias ocasiones",
            de = "Wiederholt starke Schmerzen",
        )
        PREGNANCY_BLEEDING -> tr(
            fr = "Saignements pendant la grossesse",
            en = "Bleeding during pregnancy",
            pl = "Krwawienie w ciąży",
            uk = "Кровотеча під час вагітності",
            es = "Sangrado durante el embarazo",
            de = "Blutungen in der Schwangerschaft",
        )
        LONG_PERIOD -> tr(
            fr = "Des règles de plus de 8 jours",
            en = "Periods lasting more than 8 days",
            pl = "Miesiączki trwające dłużej niż 8 dni",
            uk = "Менструації тривалістю понад 8 днів",
            es = "Reglas de más de 8 días",
            de = "Perioden von mehr als 8 Tagen",
        )
        HEAVY_FLOW -> tr(
            fr = "Des règles abondantes à plusieurs reprises",
            en = "Heavy periods more than once",
            pl = "Obfite miesiączki, które się powtarzają",
            uk = "Рясні менструації, що повторюються",
            es = "Reglas abundantes en varias ocasiones",
            de = "Wiederholt starke Perioden",
        )
        CYCLE_LENGTH -> tr(
            fr = "Des cycles hors des repères habituels",
            en = "Cycles outside the usual range",
            pl = "Cykle poza typowym zakresem",
            uk = "Цикли поза звичайними межами",
            es = "Ciclos fuera de los intervalos habituales",
            de = "Zyklen außerhalb des üblichen Bereichs",
        )
        IRREGULAR -> tr(
            fr = "Des cycles très variables",
            en = "Very variable cycles",
            pl = "Bardzo zmienne cykle",
            uk = "Дуже нестабільні цикли",
            es = "Ciclos muy variables",
            de = "Stark schwankende Zyklen",
        )
        NO_PERIOD -> tr(
            fr = "Aucune règle notée depuis plus de 90 jours",
            en = "No period logged for more than 90 days",
            pl = "Od ponad 90 dni nie zapisano miesiączki",
            uk = "Понад 90 днів не записано місячних",
            es = "Ninguna regla anotada desde hace más de 90 días",
            de = "Seit über 90 Tagen keine Periode eingetragen",
        )
        SPOTTING -> tr(
            fr = "Des saignements entre les règles",
            en = "Bleeding between periods",
            pl = "Krwawienia między miesiączkami",
            uk = "Кровотечі між менструаціями",
            es = "Sangrados entre reglas",
            de = "Blutungen zwischen den Perioden",
        )
        CYCLIC_DISTRESS -> tr(
            fr = "Un mal-être qui revient avant les règles",
            en = "Low mood that comes back before your period",
            pl = "Pogorszenie samopoczucia, które wraca przed miesiączką",
            uk = "Поганий емоційний стан, що повертається перед місячними",
            es = "Un malestar que vuelve antes de la regla",
            de = "Ein Stimmungstief, das vor der Periode wiederkommt",
        )
        PCOS_SIGNS -> tr(
            fr = "Cycles irréguliers et acné : une piste à évoquer",
            en = "Irregular cycles and acne: something worth mentioning",
            pl = "Nieregularne cykle i trądzik: warto o tym wspomnieć",
            uk = "Нерегулярні цикли та висипання: варто обговорити з лікарем",
            es = "Ciclos irregulares y acné: algo que comentar",
            de = "Unregelmäßige Zyklen und Akne: ein möglicher Hinweis",
        )
    }

    val message: String get() = when (this) {
        PREGNANCY_BLEEDING -> tr(
            fr = "Tout saignement pendant la grossesse mérite un avis médical rapide (sage-femme, médecin ou maternité).",
            en = "Any bleeding during pregnancy warrants prompt medical advice (midwife, doctor, or maternity unit).",
            pl = "Każde krwawienie w ciąży wymaga szybkiej konsultacji medycznej.",
            uk = "Будь-яка кровотеча під час вагітності потребує швидкої медичної консультації.",
            es = "Cualquier sangrado durante el embarazo requiere una consulta médica rápida.",
            de = "Jede Blutung während der Schwangerschaft sollte rasch ärztlich abgeklärt werden.",
        )
        SEVERE_PAIN -> tr(
            fr = "Vous avez noté des douleurs qui vous empêchent de faire vos activités pendant plusieurs règles. " +
                "Une douleur invalidante ne doit pas être banalisée ni simplement supportée : prenez rendez-vous avec un médecin ou une sage-femme. " +
                "Elle ou il pourra en chercher la cause, par exemple une endométriose, et vous proposer un traitement.",
            en = "You have logged pain that stops you from doing your activities during several periods. " +
                "Disabling pain should not be brushed off or simply put up with: make an appointment with a doctor or a midwife. " +
                "They can look for the cause, such as endometriosis, and offer you treatment.",
            pl = "W Twoich zapisach pojawia się ból, który uniemożliwia codzienne aktywności podczas kilku miesiączek. " +
                "Bólu, który wyłącza z codzienności, nie wolno bagatelizować ani po prostu znosić: umów się na wizytę u lekarza lub położnej. " +
                "Taka osoba może poszukać przyczyny, na przykład endometriozy, i zaproponować leczenie.",
            uk = "Ви відзначили біль, який заважає виконувати звичні справи, під час кількох менструацій. " +
                "Біль, що виводить із ладу, не можна применшувати чи просто терпіти: запишіться на прийом до лікаря або акушерки. " +
                "Фахівець може пошукати причину, наприклад ендометріоз, і запропонувати лікування.",
            es = "Has anotado dolores que te impiden realizar tus actividades durante varias reglas. " +
                "Un dolor incapacitante no debe banalizarse ni aguantarse sin más: pide cita con un médico o una matrona. " +
                "Podrá buscar la causa, por ejemplo una endometriosis, y proponerte un tratamiento.",
            de = "Du hast Schmerzen eingetragen, die dich bei mehreren Perioden im Alltag einschränken. " +
                "Schmerzen, die den Alltag lahmlegen, sollten nicht kleingeredet oder einfach ausgehalten werden: Vereinbare einen Termin bei einer Ärztin, einem Arzt oder einer Hebamme. " +
                "Dort kann man nach der Ursache suchen, zum Beispiel einer Endometriose, und dir eine Behandlung anbieten.",
        )
        LONG_PERIOD -> tr(
            fr = "Des règles qui durent plus de 8 jours sortent des repères habituels. Ça vaut la peine d'en parler à un professionnel de santé.",
            en = "Periods that last more than 8 days are outside the usual range. It is worth talking to a health professional about it.",
            pl = "Miesiączki trwające dłużej niż 8 dni wykraczają poza typowy zakres. Warto porozmawiać o tym z osobą z personelu medycznego.",
            uk = "Менструації, що тривають понад 8 днів, виходять за межі звичайних значень. Варто поговорити про це з медичним працівником.",
            es = "Unas reglas que duran más de 8 días se salen de los intervalos habituales. Vale la pena hablarlo con un profesional sanitario.",
            de = "Perioden, die länger als 8 Tage dauern, liegen außerhalb des üblichen Bereichs. Es lohnt sich, mit medizinischem Fachpersonal darüber zu sprechen.",
        )
        HEAVY_FLOW -> tr(
            fr = "Des règles abondantes répétées peuvent fatiguer et faire baisser le fer. Si vous devez changer de protection toutes les 1 à 2 heures, " +
                "ou si vous perdez des caillots de plus de 2,5 cm environ, parlez-en à un professionnel de santé.",
            en = "Repeated heavy periods can make you tired and lower your iron levels. If you need to change your pad or tampon every 1 to 2 hours, " +
                "or if you pass clots larger than about 2.5 cm (1 inch), talk to a health professional.",
            pl = "Powtarzające się obfite miesiączki mogą powodować zmęczenie i obniżać poziom żelaza. Jeśli musisz zmieniać podpaskę lub tampon co 1 do 2 godzin " +
                "albo oddajesz skrzepy większe niż około 2,5 cm, porozmawiaj o tym z osobą z personelu medycznego.",
            uk = "Повторювані рясні менструації можуть викликати втому та знижувати рівень заліза. Якщо вам доводиться міняти прокладку чи тампон кожні 1-2 години " +
                "або якщо виходять згустки розміром понад 2,5 см приблизно, поговоріть про це з медичним працівником.",
            es = "Unas reglas abundantes repetidas pueden causar cansancio y bajar el hierro. Si tienes que cambiar de compresa o tampón cada 1 o 2 horas, " +
                "o si expulsas coágulos de más de 2,5 cm aproximadamente, habla con un profesional sanitario.",
            de = "Wiederholt starke Perioden können müde machen und den Eisenspiegel senken. Wenn du Binde oder Tampon alle 1 bis 2 Stunden wechseln musst " +
                "oder Blutgerinnsel von mehr als etwa 2,5 cm abgehen, sprich mit medizinischem Fachpersonal darüber.",
        )
        CYCLE_LENGTH -> tr(
            fr = "Vos deux derniers cycles étaient plus courts ou plus longs que la plupart des cycles. Ce n'est pas forcément inquiétant, " +
                "mais si ça continue, un avis médical permet d'en comprendre la raison.",
            en = "Your last two cycles were shorter or longer than most cycles. This is not necessarily a concern, " +
                "but if it continues, a medical opinion can help understand why.",
            pl = "Twoje dwa ostatnie cykle były krótsze lub dłuższe niż większość cykli. Niekoniecznie jest to powód do niepokoju, " +
                "ale jeśli się to utrzymuje, porada lekarska pomoże zrozumieć przyczynę.",
            uk = "Ваші два останні цикли були коротшими або довшими, ніж більшість циклів. Це не обов'язково привід для тривоги, " +
                "але якщо так триває й далі, консультація лікаря допоможе зрозуміти причину.",
            es = "Tus dos últimos ciclos fueron más cortos o más largos que la mayoría de los ciclos. No tiene por qué ser preocupante, " +
                "pero si continúa, una opinión médica ayuda a entender el motivo.",
            de = "Deine letzten beiden Zyklen waren kürzer oder länger als die meisten Zyklen. Das muss nicht beunruhigend sein, " +
                "aber wenn es anhält, kann eine ärztliche Einschätzung helfen, den Grund zu verstehen.",
        )
        IRREGULAR -> tr(
            fr = "L'écart entre votre cycle le plus court et le plus long dépasse 9 jours. Le stress, un voyage ou une maladie peuvent l'expliquer ; " +
                "si ça dure, parlez-en à un professionnel de santé.",
            en = "The difference between your shortest and longest cycle is more than 9 days. Stress, travel or illness can explain it; " +
                "if it lasts, talk to a health professional.",
            pl = "Różnica między Twoim najkrótszym a najdłuższym cyklem przekracza 9 dni. Może ją tłumaczyć stres, podróż lub choroba; " +
                "jeśli się to utrzymuje, porozmawiaj o tym z osobą z personelu medycznego.",
            uk = "Різниця між вашим найкоротшим і найдовшим циклом перевищує 9 днів. Це можуть пояснювати стрес, подорож або хвороба; " +
                "якщо так триває, поговоріть про це з медичним працівником.",
            es = "La diferencia entre tu ciclo más corto y el más largo supera los 9 días. El estrés, un viaje o una enfermedad pueden explicarlo; " +
                "si se mantiene, habla con un profesional sanitario.",
            de = "Der Unterschied zwischen deinem kürzesten und deinem längsten Zyklus beträgt mehr als 9 Tage. Stress, eine Reise oder eine Krankheit können das erklären; " +
                "wenn es anhält, sprich mit medizinischem Fachpersonal darüber.",
        )
        NO_PERIOD -> tr(
            fr = "Aucune règle n'est notée depuis plus de 90 jours. Si vous les avez simplement oubliées, ajoutez-les dans le calendrier. " +
                "Sinon, un avis médical est conseillé.",
            en = "No period has been logged for more than 90 days. If you simply forgot to log them, add them in the calendar. " +
                "Otherwise, seeing a doctor is advised.",
            pl = "Od ponad 90 dni nie zapisano żadnej miesiączki. Jeśli po prostu nie zostały jeszcze wpisane, uzupełnij je w kalendarzu. " +
                "W przeciwnym razie zalecana jest porada lekarska.",
            uk = "Понад 90 днів не записано жодної менструації. Якщо ви просто забули їх занотувати, додайте їх у календарі. " +
                "В іншому разі рекомендовано звернутися до лікаря.",
            es = "No hay ninguna regla anotada desde hace más de 90 días. Si simplemente las olvidaste, añádelas en el calendario. " +
                "Si no es así, se aconseja una opinión médica.",
            de = "Seit mehr als 90 Tagen ist keine Periode eingetragen. Falls du sie einfach vergessen hast, trage sie im Kalender nach. " +
                "Andernfalls wird eine ärztliche Abklärung empfohlen.",
        )
        SPOTTING -> tr(
            fr = "Vous avez noté plusieurs fois des traces de sang en dehors des règles. C'est souvent bénin, mais ça mérite d'en parler " +
                "à un professionnel de santé, surtout si ça se répète.",
            en = "You have logged spotting outside your periods several times. It is often harmless, but it is worth talking " +
                "to a health professional, especially if it keeps happening.",
            pl = "W Twoich zapisach kilka razy pojawiło się plamienie poza miesiączką. Najczęściej jest nieszkodliwe, ale warto porozmawiać o nim " +
                "z osobą z personelu medycznego, zwłaszcza jeśli się powtarza.",
            uk = "Ви кілька разів відзначили кров'янисті виділення поза менструацією. Найчастіше це нешкідливо, але варто поговорити про це " +
                "з медичним працівником, особливо якщо це повторюється.",
            es = "Has anotado varias veces manchas de sangre fuera de las reglas. A menudo es benigno, pero conviene hablarlo " +
                "con un profesional sanitario, sobre todo si se repite.",
            de = "Du hast mehrmals Schmierblutungen außerhalb der Periode eingetragen. Sie sind oft harmlos, aber es lohnt sich, mit medizinischem Fachpersonal " +
                "darüber zu sprechen, vor allem wenn sie sich wiederholen.",
        )
        CYCLIC_DISTRESS -> tr(
            fr = "Vous avez noté de la tristesse, de l'anxiété ou de l'irritabilité surtout dans les 10 jours avant vos règles, sur au moins 3 de vos 4 derniers cycles, et peu en dehors. " +
                "Ce n'est pas un diagnostic, mais ça vaut la peine d'en parler à un médecin, une sage-femme ou un ou une psychologue. " +
                "Plusieurs pistes existent (variations hormonales, sommeil, stress, parfois un trouble prémenstruel plus marqué comme le TDPM) et des solutions aussi. " +
                "Si ces moments deviennent très lourds ou si vous avez des idées noires, ne restez pas seul ou seule : parlez-en sans attendre.",
            en = "You have logged sadness, anxiety or irritability mostly in the 10 days before your period, in at least 3 of your last 4 cycles, and little outside that time. " +
                "This is not a diagnosis, but it is worth talking to a doctor, a midwife or a psychologist about it. " +
                "There are several possible explanations (hormonal changes, sleep, stress, sometimes a more marked premenstrual disorder such as PMDD) and there are solutions too. " +
                "If these times become very heavy or you have dark thoughts, do not stay alone with it: talk to someone without waiting.",
            pl = "W Twoich zapisach smutek, lęk lub drażliwość pojawiają się głównie w ciągu 10 dni przed miesiączką, w co najmniej 3 z Twoich 4 ostatnich cykli, a poza tym czasem rzadko. " +
                "To nie jest diagnoza, ale warto porozmawiać o tym z lekarzem, położną lub psychologiem. " +
                "Możliwych przyczyn jest kilka (zmiany hormonalne, sen, stres, czasem wyraźniejsze zaburzenie przedmiesiączkowe, takie jak PMDD) i istnieją też sposoby pomocy. " +
                "Jeśli te momenty stają się bardzo ciężkie lub pojawiają się czarne myśli, nie zostawaj z tym sama ani sam: porozmawiaj z kimś bez czekania.",
            uk = "Ви відзначили смуток, тривогу або дратівливість переважно протягом 10 днів перед місячними, щонайменше в 3 із ваших 4 останніх циклів, а поза цим періодом рідко. " +
                "Це не діагноз, але варто поговорити про це з лікарем, акушеркою або психологом. " +
                "Причин може бути кілька (гормональні зміни, сон, стрес, інколи виразніший передменструальний розлад, як-от ПМДР), і допомога теж існує. " +
                "Якщо ці періоди стають дуже важкими або з'являються похмурі думки, не залишайтеся з цим наодинці: поговоріть із кимось без зволікань.",
            es = "Has anotado tristeza, ansiedad o irritabilidad sobre todo en los 10 días previos a la regla, en al menos 3 de tus 4 últimos ciclos, y poco fuera de ese periodo. " +
                "No es un diagnóstico, pero vale la pena hablarlo con un médico, una matrona o un psicólogo. " +
                "Hay varias explicaciones posibles (cambios hormonales, sueño, estrés, a veces un trastorno premenstrual más marcado como el TDPM) y también hay soluciones. " +
                "Si esos momentos se vuelven muy pesados o tienes pensamientos oscuros, no te quedes a solas con ello: habla con alguien sin esperar.",
            de = "Du hast Traurigkeit, Angst oder Gereiztheit vor allem in den 10 Tagen vor der Periode eingetragen, in mindestens 3 deiner letzten 4 Zyklen, und außerhalb davon wenig. " +
                "Das ist keine Diagnose, aber es lohnt sich, mit einer Ärztin, einem Arzt, einer Hebamme oder einer Psychologin bzw. einem Psychologen darüber zu sprechen. " +
                "Es gibt mehrere mögliche Erklärungen (hormonelle Schwankungen, Schlaf, Stress, manchmal eine ausgeprägtere prämenstruelle Störung wie die PMDS) und es gibt auch Hilfe. " +
                "Wenn diese Zeiten sehr belastend werden oder du düstere Gedanken hast, bleib nicht allein damit: Sprich ohne Zögern mit jemandem.",
        )
        PCOS_SIGNS -> tr(
            fr = "Vos saisies montrent des cycles irréguliers ou longs associés à de l'acné récurrente. Ce sont des signes fréquents et souvent bénins, " +
                "qui peuvent parfois correspondre à un SOPK (syndrome des ovaires polykystiques). Si vous le souhaitez, vous pouvez en parler sereinement à un médecin, " +
                "une sage-femme ou un gynécologue.",
            en = "Your logs show irregular or long cycles along with recurring acne. These are common and often harmless signs, " +
                "which can sometimes be linked to PCOS (polycystic ovary syndrome). If you want, you can calmly mention it to a doctor, midwife or gynecologist.",
            pl = "Twoje zapisy pokazują nieregularne lub długie cykle oraz nawracający trądzik. To częste i zwykle łagodne objawy, " +
                "które czasem mogą wiązać się z PCOS (zespołem policystycznych jajników). Jeśli chcesz, możesz spokojnie wspomnieć o tym lekarzowi, położnej lub ginekologowi.",
            uk = "Ваші записи показують нерегулярні або довгі цикли разом із повторюваними висипаннями. Це поширені й часто нешкідливі ознаки, " +
                "які іноді можуть бути пов'язані із СПКЯ (синдромом полікістозних яєчників). За бажання ви можете спокійно обговорити це з лікарем, акушеркою або гінекологом.",
            es = "Tus registros muestran ciclos irregulares o largos junto con acné recurrente. Son signos frecuentes y a menudo benignos, " +
                "que a veces pueden corresponder a un SOP (síndrome de ovario poliquístico). Si quieres, puedes comentarlo con tranquilidad a un médico, matrona o ginecólogo.",
            de = "Deine Einträge zeigen unregelmäßige oder lange Zyklen zusammen mit wiederkehrender Akne. Das sind häufige und oft harmlose Anzeichen, " +
                "die manchmal mit einem PCOS (polyzystisches Ovarialsyndrom) zusammenhängen können. Wenn du möchtest, kannst du das in Ruhe mit einer Ärztin, einem Arzt, einer Hebamme oder einem Gynäkologen besprechen.",
        )
    }
}

object CycleAlerts {

    /** Jours qui précèdent les règles où l'on cherche une humeur qui revient d'un cycle à l'autre. */
    internal const val DISTRESS_WINDOW_DAYS = 10

    /** Nombre de cycles examinés et nombre minimal parmi eux où le schéma doit apparaître. */
    internal const val DISTRESS_CYCLES = 4
    internal const val DISTRESS_MIN_MATCHING = 3

    /** Acné récurrente (SOPK) : cycles examinés, jours minimum et nombre minimal de cycles concernés. */
    internal const val ACNE_CYCLES = 6
    internal const val ACNE_MIN_DAYS = 3
    internal const val ACNE_MIN_CYCLES = 2

    /** Durée pendant laquelle un saignement noté déclenche l'alerte de grossesse. */
    internal const val PREGNANCY_BLEEDING_WINDOW_DAYS = 14L

    private val negativeMoods = setOf(Mood.SAD, Mood.ANXIOUS, Mood.IRRITABLE)

    /**
     * @param logs journées notées, nécessaires seulement pour repérer l'humeur qui revient avant les règles
     * (sans elles, [AlertKind.CYCLIC_DISTRESS] n'est jamais proposée).
     */
    fun evaluate(state: CycleState.Known, ageGroup: AgeGroup, logs: List<DayLog> = emptyList()): List<AlertKind> {
        val alerts = mutableListOf<AlertKind>()
        val recentPeriods = state.periods.takeLast(3)

        if (recentPeriods.count { it.hasSeverePain } >= 2) alerts += AlertKind.SEVERE_PAIN
        if (recentPeriods.any { it.length > CycleConfig.MAX_NORMAL_PERIOD }) alerts += AlertKind.LONG_PERIOD
        if (recentPeriods.count { it.heavyDays >= 3 } >= 2) alerts += AlertKind.HEAVY_FLOW

        // Les cycles comparés se suivent : un cycle de plus de 90 jours (oubli de saisie, grossesse) coupe la série,
        // pour ne pas comparer le premier cycle d'après à un cycle d'avant.
        val recentRun = state.cycles.takeLastWhile { it.isPlausible }
        val range = CycleConfig.normalCycleRange(ageGroup)
        if (recentRun.size >= 2 && recentRun.takeLast(2).all { it.length !in range }) alerts += AlertKind.CYCLE_LENGTH

        // À l'adolescence, des cycles irréguliers sont habituels les premières années (ACOG, 2015).
        val lastSix = recentRun.takeLast(CycleConfig.CYCLES_FOR_PREDICTION).map { it.length }
        if (ageGroup == AgeGroup.ADULT && lastSix.size >= 4 && lastSix.max() - lastSix.min() > CycleConfig.MAX_NORMAL_VARIATION) {
            alerts += AlertKind.IRREGULAR
        }

        if (state.dayOfCycle - 1 > CycleConfig.LONG_ABSENCE_DAYS) alerts += AlertKind.NO_PERIOD

        // Traces isolées depuis le début de l'avant-dernier cycle, sans remonter au-delà d'une coupure non plausible.
        val lastGapEnd = state.cycles.lastOrNull { !it.isPlausible }?.nextStart
        val spottingPeriods = if (lastGapEnd != null) {
            state.periods.filter { !it.start.isBefore(lastGapEnd) }
        } else {
            state.periods
        }
        val since = spottingPeriods.takeLast(3).firstOrNull()?.start
        if (since != null && state.spotting.count { !it.isBefore(since) } >= 2) alerts += AlertKind.SPOTTING

        if (hasCyclicDistress(state, logs)) alerts += AlertKind.CYCLIC_DISTRESS
        val hasCyclePattern = AlertKind.IRREGULAR in alerts || AlertKind.CYCLE_LENGTH in alerts
        if (ageGroup == AgeGroup.ADULT && hasCyclePattern && hasRecurringAcne(state, logs)) {
            alerts += AlertKind.PCOS_SIGNS
        }

        return alerts
    }

    /**
     * Humeurs négatives (tristesse, anxiété, irritabilité) dans les 10 jours avant les règles pour au moins
     * 3 des 4 derniers cycles complets, et peu ou pas le reste du cycle. Un cycle compte s'il a au moins
     * 2 jours concernés avant les règles et au plus la moitié de ce nombre en dehors.
     */
    internal fun hasCyclicDistress(state: CycleState.Known, logs: List<DayLog>): Boolean {
        val cycles = state.cycles.takeLastWhile { it.isPlausible }.takeLast(DISTRESS_CYCLES)
        if (cycles.size < DISTRESS_CYCLES) return false
        val negativeDays = logs
            .filter { !it.date.isAfter(state.today) && it.moods.any { mood -> mood in negativeMoods } }
            .map { it.date }
        val matching = cycles.count { cycle ->
            val windowStart = cycle.nextStart.minusDays(DISTRESS_WINDOW_DAYS.toLong())
            val inCycle = negativeDays.filter { !it.isBefore(cycle.start) && it.isBefore(cycle.nextStart) }
            val before = inCycle.count { !it.isBefore(windowStart) }
            val outside = inCycle.size - before
            before >= 2 && outside * 2 <= before
        }
        return matching >= DISTRESS_MIN_MATCHING
    }

    /**
     * Acné notée sur au moins 3 jours répartis dans au moins 2 des 6 derniers cycles (le cycle en cours compte).
     * Une poussée isolée dans un seul cycle n'est pas un signal.
     */
    internal fun hasRecurringAcne(state: CycleState.Known, logs: List<DayLog>): Boolean {
        val recent = state.cycles.takeLastWhile { it.isPlausible }.takeLast(ACNE_CYCLES)
        if (recent.isEmpty()) return false
        val starts = recent.map { it.start } + recent.last().nextStart
        val acneDays = logs
            .filter { Symptom.ACNE in it.symptoms && !it.date.isBefore(starts.first()) && !it.date.isAfter(state.today) }
            .map { it.date }
        if (acneDays.size < ACNE_MIN_DAYS) return false
        val cyclesWithAcne = acneDays.map { day -> starts.indexOfLast { !it.isAfter(day) } }.toSet()
        return cyclesWithAcne.size >= ACNE_MIN_CYCLES
    }

    /**
     * Signaux spécifiques au mode grossesse : saignement ou traces notés pendant les 14 derniers jours
     * (de [today] - 13 jours à [today]) et après la DDR. Un saignement plus ancien n'est pas rappelé indéfiniment.
     */
    fun evaluatePregnancy(lmpDate: LocalDate, logs: List<DayLog>, today: LocalDate): List<AlertKind> {
        val since = today.minusDays(PREGNANCY_BLEEDING_WINDOW_DAYS - 1)
        val hasBleeding = logs.any {
            it.flow != null && !it.date.isBefore(since) && !it.date.isAfter(today) && !it.date.isBefore(lmpDate)
        }
        return if (hasBleeding) listOf(AlertKind.PREGNANCY_BLEEDING) else emptyList()
    }
}
