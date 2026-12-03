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
        Situation.USUAL -> tr6("Cycle habituel", "Usual cycle", "Zwykły cykl", "Звичайний цикл", "Ciclo habitual", "Üblicher Zyklus")
        Situation.IRREGULAR -> tr6(
            "Cycles irréguliers (périménopause, SOPK, arrêt de pilule)",
            "Irregular cycles (perimenopause, PCOS, after stopping the pill)",
            "Nieregularne cykle (perimenopauza, PCOS, odstawienie tabletek)",
            "Нерегулярні цикли (перименопауза, СПКЯ, припинення прийому таблеток)",
            "Ciclos irregulares (perimenopausia, SOP, abandono de la píldora)",
            "Unregelmäßige Zyklen (Perimenopause, PCOS, nach dem Absetzen der Pille)",
        )
        Situation.CONTINUOUS_CONTRACEPTION -> tr6(
            "Contraception en continu (pas de règles attendues)",
            "Continuous contraception (no periods expected)",
            "Antykoncepcja ciągła (miesiączki nie są oczekiwane)",
            "Безперервна контрацепція (місячних не очікується)",
            "Anticoncepción continua (no se esperan reglas)",
            "Dauerhafte Verhütung (keine Periode erwartet)",
        )
        Situation.PREGNANT -> tr6("Enceinte", "Pregnant", "W ciąży", "Вагітна", "Embarazada", "Schwanger")
        Situation.POSTPARTUM -> tr6(
            "Après une naissance ou allaitement",
            "After a birth or while breastfeeding",
            "Po porodzie lub w czasie karmienia piersią",
            "Після пологів або під час годування груддю",
            "Después de un parto o durante la lactancia",
            "Nach einer Geburt oder in der Stillzeit",
        )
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
            "Élargit les plages prévisionnelles sans alertes de retard anxiogènes (syndrome des ovaires polykystiques, arrêt de pilule, périménopause).",
            "Widens predicted ranges without alarming alerts (polycystic ovary syndrome, post-pill, perimenopause).",
            "Poszerza przedziały prognoz bez niepokojących alertów o opóźnieniu (zespół policystycznych jajników, odstawienie tabletek, perimenopauza).",
            "Розширює діапазони прогнозів без тривожних сповіщень про затримку (синдром полікістозних яєчників, припинення прийому таблеток, перименопауза).",
            "Amplía los intervalos de previsión sin alertas de retraso que generen ansiedad (síndrome de ovario poliquístico, abandono de la píldora, perimenopausia).",
            "Erweitert die Vorhersagebereiche ohne beunruhigende Verspätungswarnungen (polyzystisches Ovarialsyndrom, nach dem Absetzen der Pille, Perimenopause).",
        )
        Situation.CONTINUOUS_CONTRACEPTION -> tr6(
            "Aucune règle n'est attendue : les prévisions et les alertes de retard sont en pause. Vous pouvez continuer à noter vos journées.",
            "No period is expected: predictions and late alerts are paused. You can keep logging your days.",
            "Nie spodziewasz się miesiączek: prognozy i alerty o opóźnieniu są wstrzymane. Nadal możesz notować swoje dni.",
            "Місячних не очікується: прогнози та сповіщення про затримку призупинено. Ви й надалі можете записувати свої дні.",
            "No se esperan reglas: las previsiones y las alertas de retraso están en pausa. Puedes seguir anotando tus días.",
            "Es wird keine Periode erwartet: Vorhersagen und Verspätungswarnungen sind pausiert. Du kannst deine Tage weiter eintragen.",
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
        Situation.UNSPECIFIED -> tr6(
            "Lunaison fonctionne comme pour un cycle habituel. Vous pourrez préciser plus tard.",
            "Lunaison works as for a usual cycle. You can say more later.",
            "Lunaison działa jak przy zwykłym cyklu. Możesz to doprecyzować później.",
            "Lunaison працює як для звичайного циклу. Ви зможете уточнити пізніше.",
            "Lunaison funciona como con un ciclo habitual. Puedes precisarlo más tarde.",
            "Lunaison funktioniert wie bei einem üblichen Zyklus. Du kannst es später präzisieren.",
        )
    }

/** Les six situations, dans l'ordre d'affichage des réglages. */
internal val SettingsSituations: List<Situation> = listOf(
    Situation.USUAL,
    Situation.IRREGULAR,
    Situation.CONTINUOUS_CONTRACEPTION,
    Situation.PREGNANT,
    Situation.POSTPARTUM,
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

/** Titre et phrase d'aide de la date demandée quand on choisit « Après une naissance ou allaitement ». */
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
 * Fiche à mettre en avant pour la situation : cycles irréguliers vers la périménopause (avant 18 ans, vers les premières
 * années), contraception en continu vers « Contraception et règles », post-partum vers la fiche la plus proche
 * (« transitions » : premières règles, arrêt de pilule et post-partum). Avant 18 ans, la fiche des premières années
 * passe aussi pour un cycle habituel. Aucune fiche pour la grossesse : l'accueil a sa propre carte.
 */
internal fun situationGuideId(situation: Situation, ageGroup: AgeGroup): String? = when (situation) {
    Situation.IRREGULAR -> if (ageGroup == AgeGroup.UNDER_18) "transitions" else "perimenopause"
    Situation.CONTINUOUS_CONTRACEPTION -> "contraception"
    Situation.POSTPARTUM -> "transitions"
    Situation.PREGNANT -> null
    Situation.USUAL, Situation.UNSPECIFIED -> if (ageGroup == AgeGroup.UNDER_18) "transitions" else null
}

/** Titre et résumé de la fiche « Contraception et règles » (même texte que dans Comprendre). */
internal fun contraceptionGuideTitle(): String = tr("Contraception & règles : ce qui change", "Contraception & periods: what changes", pl = "Antykoncepcja a miesiączka: co się zmienia", uk = "Контрацепція та менструація: що змінюється", es = "Anticoncepción y regla: qué cambia", de = "Verhütung und Periode: was sich ändert")

internal fun contraceptionGuideSummary(): String = tr("Pilule, stérilet au cuivre ou hormonal, implant : pourquoi les saignements sont différents et comment ils fonctionnent.", "Pill, copper or hormonal IUD, implant: why bleeding differs and how it works.", pl = "Tabletka, wkładka miedziana lub hormonalna, implant: dlaczego krwawienia są inne i jak działają te metody.", uk = "Таблетка, мідна чи гормональна спіраль, імплант: чому кровотечі інші та як ці методи діють.", es = "Píldora, DIU de cobre u hormonal, implante: por qué los sangrados son distintos y cómo funcionan.", de = "Pille, Kupfer- oder Hormonspirale, Implantat: warum die Blutungen anders sind und wie sie funktionieren.")
