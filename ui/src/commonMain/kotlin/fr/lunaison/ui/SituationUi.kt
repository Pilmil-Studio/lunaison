package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleConfig
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.tr

/*
 * Textes et choix proposés pour la situation. La dérivation vers les drapeaux du moteur est dans
 * core/data (SituationSettings.kt) ; ici, seulement ce que la personne lit.
 */

/** Libellé du choix. */
internal val Situation.label: String
    get() = when (this) {
        Situation.USUAL -> tr6("Suivi avec estimations", "Tracking with estimates", "Śledzenie z prognozami", "Відстеження з прогнозами", "Seguimiento con estimaciones", "Zyklus erfassen mit Schätzungen")
        Situation.IRREGULAR -> tr6("Cycles irréguliers", "Irregular cycles", "Nieregularne cykle", "Нерегулярні цикли", "Ciclos irregulares", "Unregelmäßige Zyklen")
        Situation.CONTINUOUS_CONTRACEPTION -> tr6(
            "Contraception en continu",
            "Continuous contraception",
            "Antykoncepcja ciągła",
            "Безперервна контрацепція",
            "Anticoncepción continua",
            "Durchgehende Verhütung",
        )
        Situation.PREGNANT -> tr6("Enceinte", "Pregnant", "W ciąży", "Вагітна", "Embarazada", "Schwanger")
        // Libellé neutre : la même situation suit une naissance, un allaitement ou une grossesse qui s'est arrêtée.
        Situation.POSTPARTUM -> tr6(
            "Après une grossesse",
            "After a pregnancy",
            "Po ciąży",
            "Після вагітності",
            "Después de un embarazo",
            "Nach einer Schwangerschaft",
        )
        Situation.JOURNAL_ONLY -> tr6("Journal sans prévisions", "Journal without predictions", "Dziennik bez prognoz", "Щоденник без прогнозів", "Diario sin previsiones", "Tagebuch ohne Prognosen")
        Situation.UNSPECIFIED -> tr6("Je préfère ne pas dire", "I prefer not to say", "Wolę nie mówić", "Волію не казати", "Prefiero no decirlo", "Möchte ich nicht sagen")
    }

/** Une ou deux phrases sous le choix actif : ce que la situation change dans l'appli. */
internal val Situation.explanation: String
    get() = when (this) {
        Situation.USUAL -> tr6(
            "Lunaison estime vos prochaines règles d'après vos cycles.",
            "Lunaison estimates your next periods from your cycles.",
            "Lunaison szacuje Twoje następne miesiączki na podstawie cykli.",
            "Lunaison оцінює ваші наступні місячні за вашими циклами.",
            "Lunaison estima tus próximas reglas a partir de tus ciclos.",
            "Lunaison schätzt deine nächsten Perioden anhand deiner Zyklen.",
        )
        Situation.IRREGULAR -> tr6(
            "L’accueil présente votre journal de saignements. Le calendrier affiche les dates estimées.",
            "Your home screen shows your bleeding diary. The calendar shows estimated dates.",
            "Ekran główny pokazuje dziennik krwawień. Kalendarz zawiera szacowane daty.",
            "На головному екрані відображається щоденник кровотеч. У календарі є орієнтовні дати.",
            "El inicio muestra tu diario de sangrados. El calendario muestra fechas estimadas.",
            "Auf dem Startbildschirm siehst du dein Blutungstagebuch. Im Kalender stehen geschätzte Termine.",
        )
        Situation.CONTINUOUS_CONTRACEPTION -> tr6(
            "Les prévisions de règles sont en pause. Le journal reste accessible pour noter les saignements ou les symptômes.",
            "Period predictions are paused. You can use the diary to log bleeding or symptoms.",
            "Prognozy miesiączki są wstrzymane. W dzienniku możesz zapisywać krwawienia lub objawy.",
            "Прогнози місячних призупинено. У щоденнику можна записувати кровотечі або симптоми.",
            "Las previsiones de la regla están en pausa. Puedes usar el diario para anotar sangrados o síntomas.",
            "Die Periodenvorhersage ist pausiert. Im Tagebuch kannst du Blutungen oder Beschwerden eintragen.",
        )
        Situation.PREGNANT -> tr6(
            "Pendant la grossesse, les prévisions de règles et la fenêtre fertile sont en pause.",
            "During pregnancy, period predictions and the fertile window are paused.",
            "W czasie ciąży prognozy miesiączki i dni płodne są wstrzymane.",
            "Під час вагітності прогнози місячних і фертильне вікно призупинено.",
            "Durante el embarazo, las previsiones de la regla y la ventana fértil están en pausa.",
            "In der Schwangerschaft sind die Periodenvorhersagen und das fruchtbare Fenster pausiert.",
        )
        Situation.POSTPARTUM -> tr6(
            "Les prévisions sont en pause jusqu'au retour de vos règles. Au premier saignement noté, Lunaison vous propose de les reprendre.",
            "Predictions are paused until your periods return. When you log the first bleeding, Lunaison offers to resume them.",
            "Prognozy są wstrzymane do powrotu miesiączek. Gdy zanotujesz pierwsze krwawienie, Lunaison zaproponuje ich wznowienie.",
            "Прогнози призупинено до повернення місячних. Коли ви запишете першу кровотечу, Lunaison запропонує їх відновити.",
            "Las previsiones están en pausa hasta que vuelva la regla. Cuando anotes el primer sangrado, Lunaison te propondrá reanudarlas.",
            "Die Vorhersagen sind pausiert, bis deine Periode zurückkehrt. Sobald du die erste Blutung einträgst, schlägt Lunaison vor, sie wieder aufzunehmen.",
        )
        Situation.JOURNAL_ONLY -> tr6(
            "Vous pouvez noter vos symptômes, par exemple après la ménopause, sans estimation des prochaines règles. Les alertes liées au cycle sont en pause.",
            "Log symptoms, for example after menopause, without period predictions. Cycle alerts are paused.",
            "Zapisuj objawy, na przykład po menopauzie, bez prognoz miesiączki. Alerty cyklu są wstrzymane.",
            "Записуйте симптоми, наприклад після менопаузи, без прогнозів місячних. Сповіщення про цикл призупинено.",
            "Registra síntomas, por ejemplo tras la menopausia, sin previsiones de regla. Las alertas del ciclo están en pausa.",
            "Erfasse Beschwerden, etwa nach der Menopause, ohne Periodenvorhersage. Zyklushinweise sind pausiert.",
        )
        Situation.UNSPECIFIED -> tr6(
            "Les estimations sont activées par défaut. Vous pouvez modifier ce choix dans les réglages.",
            "Estimates are on by default. You can change this in Settings.",
            "Prognozy są domyślnie włączone. Możesz to zmienić w ustawieniach.",
            "Орієнтовні дати ввімкнено за замовчуванням. Це можна змінити в налаштуваннях.",
            "Las estimaciones están activadas por defecto. Puedes cambiarlo en Ajustes.",
            "Schätzungen sind standardmäßig aktiviert. Du kannst diese Auswahl in den Einstellungen ändern.",
        )
    }

/** Les situations, dans l'ordre d'affichage des réglages. */
internal val SettingsSituations: List<Situation> = listOf(
    Situation.USUAL,
    Situation.IRREGULAR,
    Situation.CONTINUOUS_CONTRACEPTION,
    Situation.PREGNANT,
    Situation.POSTPARTUM,
    Situation.JOURNAL_ONLY,
    Situation.UNSPECIFIED,
)

/**
 * Situations proposées à l'accueil. Avant 18 ans : cycle habituel, cycles irréguliers, contraception en continu,
 * ou ne pas dire. Grossesse et post-partum restent disponibles plus tard dans les réglages.
 */
internal fun onboardingSituations(ageGroup: AgeGroup?): List<Situation> =
    if (ageGroup == AgeGroup.UNDER_18) {
        listOf(Situation.USUAL, Situation.IRREGULAR, Situation.CONTINUOUS_CONTRACEPTION, Situation.UNSPECIFIED)
    } else {
        SettingsSituations
    }

/** Plage de cycle courante avant 18 ans, la même que celle du moteur ([CycleConfig.normalCycleRange]). */
internal val UnderEighteenCycleRange: IntRange get() = CycleConfig.normalCycleRange(AgeGroup.UNDER_18)

/** « Les premières années, des cycles de 21 à 45 jours sont courants. » : bornes lues dans le moteur. */
internal fun underEighteenReassurance(): String {
    val range = UnderEighteenCycleRange
    val low = range.first
    val high = range.last
    return tr6(
        "Les premières années, des cycles de $low à $high jours sont courants.",
        "In the first years, cycles of $low to $high days are common.",
        "W pierwszych latach cykle trwające od $low do $high dni są częste.",
        "У перші роки цикли тривалістю від $low до $high днів є звичайними.",
        "Los primeros años, los ciclos de $low a $high días son frecuentes.",
        "In den ersten Jahren sind Zyklen von $low bis $high Tagen häufig.",
    )
}

/** Titre et phrase d'aide de la date demandée quand on choisit « Après une grossesse ». */
internal fun postpartumDateTitle(): String = tr6(
    "Date de la naissance ou de la fin de grossesse",
    "Date of birth or end of pregnancy",
    "Data porodu lub zakończenia ciąży",
    "Дата пологів або завершення вагітності",
    "Fecha del parto o del fin del embarazo",
    "Datum der Geburt oder des Endes der Schwangerschaft",
)

internal fun postpartumDateMessage(): String = tr6(
    "Une date approximative suffit. Elle sert à adapter l'accueil jusqu'au retour de vos règles.",
    "An approximate date is enough. It is used to adapt the home screen until your periods return.",
    "Wystarczy przybliżona data. Służy do dostosowania ekranu głównego do czasu powrotu miesiączek.",
    "Достатньо приблизної дати. Вона потрібна, щоб адаптувати головний екран до повернення місячних.",
    "Basta con una fecha aproximada. Sirve para adaptar el inicio hasta que vuelva la regla.",
    "Ein ungefähres Datum genügt. Es dient dazu, den Startbildschirm bis zur Rückkehr deiner Periode anzupassen.",
)

/**
 * Fiche à mettre en avant pour la situation : cycles irréguliers vers les repères de consultation (avant 18 ans, vers les premières
 * années), contraception en continu vers « Contraception et règles », post-partum vers la fiche la plus proche
 * (« transitions » : premières règles, arrêt de pilule et post-partum). Avant 18 ans, la fiche des premières années
 * passe aussi pour un cycle habituel. Aucune fiche pour la grossesse : l'accueil a sa propre carte.
 */
internal fun situationGuideId(situation: Situation, ageGroup: AgeGroup): String? = when (situation) {
    Situation.IRREGULAR -> if (ageGroup == AgeGroup.UNDER_18) "transitions" else "consulter"
    Situation.CONTINUOUS_CONTRACEPTION -> "contraception"
    Situation.POSTPARTUM -> "transitions"
    Situation.JOURNAL_ONLY -> "consulter"
    Situation.PREGNANT -> null
    Situation.USUAL, Situation.UNSPECIFIED -> if (ageGroup == AgeGroup.UNDER_18) "transitions" else null
}

/** Titre et résumé de la fiche « Contraception et règles » (même texte que dans Comprendre). */
internal fun contraceptionGuideTitle(): String = tr("Contraception & règles : ce qui change", "Contraception & periods: what changes", pl = "Antykoncepcja a miesiączka: co się zmienia", uk = "Контрацепція та менструація: що змінюється", es = "Anticoncepción y regla: qué cambia", de = "Verhütung und Periode: was sich ändert")

internal fun contraceptionGuideSummary(): String = tr("Pilule, stérilet au cuivre ou hormonal, implant : pourquoi les saignements sont différents et comment ils fonctionnent.", "Pill, copper or hormonal IUD, implant: why bleeding differs and how it works.", pl = "Tabletka, wkładka miedziana lub hormonalna, implant: dlaczego krwawienia są inne i jak działają te metody.", uk = "Таблетка, мідна чи гормональна спіраль, імплант: чому кровотечі інші та як ці методи діють.", es = "Píldora, DIU de cobre u hormonal, implante: por qué los sangrados son distintos y cómo funcionan.", de = "Pille, Kupfer- oder Hormonspirale, Implantat: warum die Blutungen anders sind und wie sie funktionieren.")
