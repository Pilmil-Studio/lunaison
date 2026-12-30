package fr.lunaison.core.model

import kotlinx.datetime.LocalDate

/** Flux du jour. Les traces seules ne marquent pas le début des règles. */
enum class Flow(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    SPOTTING("Traces", "Spotting", "Plamienie", "Мажучі виділення", "Manchado", "Schmierblutung"),
    LIGHT("Léger", "Light", "Skąpe", "Легкі", "Ligero", "Leicht"),
    MEDIUM("Moyen", "Medium", "Umiarkowane", "Помірні", "Medio", "Mittel"),
    HEAVY("Abondant", "Heavy", "Obfite", "Рясні", "Abundante", "Stark"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)

    /** Un vrai saignement, par opposition à de simples traces. */
    val isBleeding: Boolean get() = this != SPOTTING
}

/** Douleur ressentie, décrite par son effet plutôt que par un chiffre. */
enum class Pain(
    private val fr: String,
    private val en: String,
    private val frDescription: String,
    private val enDescription: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
    private val plDescription: String,
    private val ukDescription: String,
    private val esDescription: String,
    private val deDescription: String,
) {
    NONE(
        "Aucune", "None",
        "Pas de douleur", "No pain",
        "Brak", "Немає", "Ninguno", "Keine",
        "Brak bólu", "Без болю", "Sin dolor", "Keine Schmerzen",
    ),
    MILD(
        "Légère", "Mild",
        "Je la sens, sans que ça me gêne", "I can feel it, but it doesn't bother me",
        "Łagodny", "Легкий", "Leve", "Leicht",
        "Odczuwalny, ale nie przeszkadza", "Відчувається, але не заважає", "Lo noto, pero no me impide nada", "Spürbar, aber nicht störend",
    ),
    MODERATE(
        "Gênante", "Bothersome",
        "Elle me gêne, mais je fais ce que j'avais prévu", "It bothers me, but I still do what I had planned",
        "Dokuczliwy", "Помірний", "Molesto", "Mäßig",
        "Przeszkadza, ale robię swoje", "Заважає, але я роблю заплановане", "Molesta, pero sigo con mis planes", "Störend, aber Alltag möglich",
    ),
    SEVERE(
        "Forte", "Severe",
        "Elle m'empêche de faire mes activités", "It stops me from doing my usual activities",
        "Silny", "Сильний", "Fuerte", "Stark",
        "Uniemożliwia codzienne zajęcia", "Заважає звичайним справам", "Me impide hacer mis actividades", "Verhindert normale Aktivitäten",
    ),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
    val description: String get() = tr(frDescription, enDescription, plDescription, ukDescription, esDescription, deDescription)
}

enum class Symptom(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    HEADACHE("Maux de tête", "Headache", "Ból głowy", "Головний біль", "Dolor de cabeza", "Kopfschmerzen"),
    BACK_PAIN("Mal de dos", "Back pain", "Ból pleców", "Біль у спині", "Dolor de espalda", "Rückenschmerzen"),
    BLOATING("Ventre gonflé", "Bloating", "Wzdęcia", "Здуття живота", "Hinchazón", "Blähbauch"),
    BREAST_TENDERNESS("Seins sensibles", "Tender breasts", "Tkliwość piersi", "Чутливість грудей", "Sensibilidad mamaria", "Brustspannen"),
    DIGESTIVE("Troubles digestifs", "Digestive issues", "Problemy trawienne", "Травний дискомфорт", "Molestias digestivas", "Verdauungsbeschwerden"),
    NAUSEA("Nausées", "Nausea", "Nudności", "Нудота", "Náuseas", "Übelkeit"),
    FATIGUE("Fatigue", "Fatigue", "Zmęczenie", "Втома", "Fatiga", "Müdigkeit"),
    SLEEP("Sommeil perturbé", "Poor sleep", "Zaburzenia snu", "Порушений сон", "Sueño alterado", "Schlafstörungen"),
    CRAVINGS("Fringales", "Cravings", "Zachcianki", "Підвищений апетит", "Antojos", "Heißhunger"),
    ACNE("Boutons", "Acne", "Trądzik", "Висипання", "Acné", "Hautunreinheiten"),
    PELVIC_PAIN("Douleur pelvienne", "Pelvic pain", "Ból miednicy", "Тазовий біль", "Dolor pélvico", "Unterleibsschmerzen"),
    HOT_FLASHES("Bouffées de chaleur", "Hot flashes", "Uderzenia gorąca", "Припливи жару", "Sofocos", "Hitzewallungen"),
    NIGHT_SWEATS("Sueurs nocturnes", "Night sweats", "Nocne poty", "Нічна пітливість", "Sudores nocturnos", "Nachtschweiß"),
    BRAIN_FOG("Brouillard mental", "Brain fog", "Mgła mózgowa", "Туман у голові", "Niebla mental", "Konzentrationsprobleme"),
    CRAMPS("Crampes", "Cramps", "Skurcze", "Спазми", "Cólicos", "Krämpfe"),
    DIZZINESS("Vertiges", "Dizziness", "Zawroty głowy", "Запаморочення", "Mareos", "Schwindel"),
    DYSPAREUNIA("Douleurs aux rapports", "Pain during sex", "Ból przy stosunku", "Біль під час сексу", "Dolor en las relaciones", "Schmerzen beim Sex"),
    DIGESTIVE_PAIN("Douleur défécation / transit", "Painful bowel movement", "Ból przy wypróżnianiu", "Біль під час дефекації", "Dolor al defecar", "Schmerzen beim Stuhlgang"),
    URINARY_PAIN("Douleur en urinant", "Painful urination", "Ból przy mikcji", "Біль при сечовипусканні", "Dolor al orinar", "Schmerzen beim Wasserlassen"),
    RADIATING_PAIN("Douleurs irradiantes (dos/jambes)", "Radiating pain (back/legs)", "Ból promieniujący", "Біль, що віддає у ноги/спину", "Dolor irradiado", "Ausstrahlende Schmerzen"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/**
 * Observation facultative de la glaire cervicale ou des pertes (suivi symptothermique / signes d'ovulation).
 * [UNUSUAL] n'est pas un signe de fertilité : c'est un repère de santé (odeur, couleur, démangeaisons).
 */
enum class CervicalMucus(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    DRY("Sec ou absent", "Dry or none", "Suchy lub brak", "Сухо або немає", "Seco o ausente", "Trocken oder kein"),
    STICKY("Collant ou épais", "Sticky or thick", "Lepki lub gęsty", "Липкий або густий", "Pegajoso o espeso", "Klebrig oder dicklich"),
    CREAMY("Crémeux ou laiteux", "Creamy or lotion-like", "Kremowy lub mleczny", "Кремоподібний", "Cremoso o lechoso", "Cremig oder milchig"),
    EGG_WHITE("Fluide, transparent (très fertile)", "Clear, stretchy (very fertile)", "Przejrzysty, rozciągliwy (płodny)", "Прозорий, тягучий (плідний)", "Transparente y elástico (fértil)", "Klar, spinnbar (fruchtbar)"),
    UNUSUAL(
        "Inhabituelles : odeur, couleur ou démangeaisons", "Unusual: smell, colour or itching",
        "Nietypowe: zapach, kolor lub swędzenie", "Незвичні: запах, колір або свербіж",
        "Inusuales: olor, color o picor", "Ungewöhnlich: Geruch, Farbe oder Juckreiz",
    ),
    ;

    /** Vrai pour les seuls aspects qui renseignent sur la fertilité (jamais [UNUSUAL], ni [DRY]). */
    val isFertilitySign: Boolean get() = this == EGG_WHITE

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/**
 * Sensation vulvaire facultative (2e critère de la méthode symptothermique, en complément de [CervicalMucus]).
 * [SLIPPERY] correspond à une sensation lubrifiée ou glissante ; [MOIST] à une sensation humide.
 */
enum class MucusFeeling(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    DRY("Sèche", "Dry", "Sucho", "Сухо", "Seca", "Trocken"),
    NOTHING("Rien de particulier", "Nothing", "Brak odczucia", "Нічого", "Nada", "Nichts"),
    MOIST("Humide", "Moist", "Wilgotno", "Волого", "Húmeda", "Feucht"),
    SLIPPERY("Glissante / lubrifiée", "Slippery / lubricated", "Ślisko", "Слизько", "Resbaladiza / lubricada", "Rutschig / schlüpfrig"),
    ;

    val isPeakFeeling: Boolean get() = this == SLIPPERY
    val isFertileFeeling: Boolean get() = this == MOIST || this == SLIPPERY

    val label: String get() = tr(fr, en, pl, uk, es, de)

    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Humeurs du jour, plusieurs possibles, notées à part des symptômes physiques. Libellés non genrés. */
enum class Mood(
    private val fr: String,
    private val en: String,
    val positive: Boolean,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    CALM("Calme", "Calm", true, "Spokój", "Спокій", "Calma", "Ruhig"),
    HAPPY("De bonne humeur", "In a good mood", true, "Dobry nastrój", "Гарний настрій", "Buen humor", "Gute Laune"),
    ENERGETIC("Énergie haute", "High energy", true, "Dużo energii", "Висока енергія", "Mucha energía", "Viel Energie"),
    MOTIVATED("Motivation", "Motivated", true, "Motywacja", "Мотивація", "Motivación", "Motiviert"),
    SENSITIVE("À fleur de peau", "Sensitive", false, "Wrażliwość", "Чутливість", "Sensible", "Empfindlich"),
    IRRITABLE("Irritable", "Irritable", false, "Drażliwość", "Дратівливість", "Irritable", "Gereizt"),
    ANXIOUS("Anxiété", "Anxious", false, "Niepokój", "Тривожність", "Ansiedad", "Ängstlich"),
    STRESSED("Stress", "Stressed", false, "Stres", "Стрес", "Estrés", "Gestresst"),
    SAD("Triste", "Sad", false, "Smutek", "Смуток", "Tristeza", "Traurig"),
    LOW_ENERGY("Énergie basse", "Low energy", false, "Mało energii", "Низька енергія", "Poca energía", "Wenig Energie"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Statut précis de la pilule ou contraception orale pour la journée. */
enum class PillStatus(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    TAKEN("Prise", "Taken", "Przyjęta", "Прийнято", "Tomada", "Eingenommen"),
    MISSED("Oubliée", "Missed", "Pominięta", "Пропущено", "Olvidada", "Vergessen"),
    LATE("En retard", "Late", "Spóźniona", "З запізненням", "Con retraso", "Verspätet"),
    PLACEBO("Placebo / Pause", "Placebo / Break", "Placebo / Przerwa", "Плацебо / Перерва", "Placebo / Pausa", "Placebo / Pause"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Catégories de médicaments ou traitements courants pris dans la journée. */
enum class MedicationKind(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    PAINKILLER("Antidouleur (paracétamol)", "Painkiller (paracetamol)", "Przeciwbólowy", "Знеболювальне", "Analgésico", "Schmerzmittel"),
    ANTI_INFLAMMATORY("Anti-inflammatoire (ibuprofène)", "Anti-inflammatory (ibuprofen)", "Przeciwzapalny", "Протизапальне", "Antiinflamatorio", "Entzündungshemmer"),
    ANTISPASMODIC("Antispasmodique (Spasfon)", "Antispasmodic", "Rozkurczowy", "Спазмолітик", "Antiespasmódico", "Krampflöser"),
    ANTIBIOTIC("Antibiotique", "Antibiotic", "Antybiotyk", "Антибіотик", "Antibiótico", "Antibiotikum"),
    SUPPLEMENT("Vitamines / Compléments", "Vitamins / Supplements", "Witaminy / Suplementy", "Вітаміни / Добавки", "Vitaminas / Suplementos", "Vitamine / Nahrungsergänzung"),
    OTHER("Autre traitement", "Other medication", "Inny lek", "Інші ліки", "Otro tratamiento", "Anderes Medikament"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Activité sexuelle notée dans l'intimité, sans aucun jugement ni transmission cloud. */
enum class IntimacyKind(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    PROTECTED("Rapport protégé", "Protected sex", "Stosunek zabezpieczony", "Захищений секс", "Relación protegida", "Geschützter Verkehr"),
    UNPROTECTED("Rapport non protégé", "Unprotected sex", "Stosunek niezabezpieczony", "Незахищений секс", "Relación sin protección", "Ungeschützter Verkehr"),
    NON_PENETRATIVE("Sans pénétration / solo", "Non-penetrative / solo", "Bez penetracji / solo", "Без проникнення / соло", "Sin penetración / a solas", "Ohne Penetration / Solo"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Niveau de désir ressenti au cours du cycle. */
enum class Libido(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    LOW("Désir doux / bas", "Low desire", "Niskie pożądanie", "Знижене лібідо", "Deseo suave", "Geringe Libido"),
    NORMAL("Désir modéré", "Moderate desire", "Umiarkowane pożądanie", "Помірне лібідо", "Deseo moderado", "Mäßige Libido"),
    HIGH("Désir vif / élevé", "High desire", "Wysokie pożądanie", "Високе лібідо", "Deseo intenso", "Hohe Libido"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/**
 * Contexte du jour, noté librement. Une étiquette n'est jamais un diagnostic.
 * [disturbsTemperature] : la température prise ce jour-là n'est pas représentative, elle est écartée de l'analyse.
 */
enum class DayTag(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
    val disturbsTemperature: Boolean,
    val painGroup: PainDetailGroup? = null,
) {
    ILLNESS(
        "Malade ou fièvre", "Ill or feverish", "Choroba lub gorączka", "Хвороба або температура", "Enfermedad o fiebre", "Krank oder Fieber",
        true,
    ),
    SHORT_NIGHT(
        "Nuit courte ou agitée", "Short or restless night", "Krótka lub niespokojna noc", "Коротка або неспокійна ніч", "Noche corta o agitada", "Kurze oder unruhige Nacht",
        true,
    ),
    ALCOHOL(
        "Alcool la veille", "Alcohol the day before", "Alkohol dzień wcześniej", "Алкоголь напередодні", "Alcohol el día anterior", "Alkohol am Vortag",
        true,
    ),
    TRAVEL(
        "Voyage ou décalage horaire", "Travel or jet lag", "Podróż lub zmiana strefy czasowej", "Подорож або зміна часового поясу", "Viaje o cambio de horario", "Reise oder Jetlag",
        true,
    ),
    STRESS(
        "Stress inhabituel", "Unusual stress", "Nietypowy stres", "Незвичний стрес", "Estrés inusual", "Ungewöhnlicher Stress",
        false,
    ),
    LATE_WAKE(
        "Réveil à une heure inhabituelle", "Woke at an unusual time", "Pobudka o nietypowej porze", "Незвичний час пробудження", "Despertar a una hora inusual", "Ungewöhnliche Aufwachzeit",
        true,
    ),
    IMPACT_WORK(
        "Travail ou études perturbés", "Work or studies disrupted", "Utrudniona praca lub nauka", "Труднощі з роботою або навчанням", "Trabajo o estudios afectados", "Arbeit oder Studium beeinträchtigt",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_SLEEP(
        "Sommeil perturbé", "Sleep disrupted", "Zaburzony sen", "Порушення сну", "Sueño interrumpido", "Schlaf gestört",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_CANCEL(
        "Activité annulée", "Activity cancelled", "Odwołane zajęcia", "Скасована активність", "Actividad cancelada", "Aktivität abgesagt",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_MOVE(
        "Déplacements difficiles", "Difficulty moving around", "Trudności z poruszaniem się", "Важко пересуватися", "Dificultad para moverse", "Bewegung eingeschränkt",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_FOCUS(
        "Concentration difficile", "Difficulty concentrating", "Trudności z koncentracją", "Важко зосередитися", "Dificultad para concentrarme", "Konzentration erschwert",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_REST(
        "Besoin de m’allonger", "Needed to lie down", "Potrzeba położenia się", "Потреба прилягти", "Necesidad de tumbarme", "Hinlegen nötig",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_DAILY(
        "Activités quotidiennes limitées", "Daily activities limited", "Ograniczone codzienne czynności", "Обмеження щоденних справ", "Actividades diarias limitadas", "Alltag eingeschränkt",
        false, PainDetailGroup.IMPACT,
    ),
    IMPACT_NONE(
        "Aucune gêne déclarée", "No disruption reported", "Brak utrudnień", "Без обмежень", "Sin limitaciones", "Keine Einschränkungen",
        false, PainDetailGroup.IMPACT,
    ),
    LOCATION_HEAD(
        "Tête", "Head", "Głowa", "Голова", "Cabeza", "Kopf",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_CHEST(
        "Poitrine", "Chest", "Klatka piersiowa", "Груди", "Pecho", "Brust",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_ABDOMEN(
        "Abdomen", "Abdomen", "Brzuch", "Живіт", "Abdomen", "Bauch",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_LOWER(
        "Bas-ventre", "Lower abdomen", "Podbrzusze", "Низ живота", "Bajo vientre", "Unterbauch",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_PELVIS(
        "Bassin", "Pelvis", "Miednica", "Таз", "Pelvis", "Becken",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_LEFT(
        "Côté gauche", "Left side", "Lewa strona", "Лівий бік", "Lado izquierdo", "Linke Seite",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_RIGHT(
        "Côté droit", "Right side", "Prawa strona", "Правий бік", "Lado derecho", "Rechte Seite",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_BACK(
        "Bas du dos", "Lower back", "Lędźwie", "Поперек", "Zona lumbar", "Unterer Rücken",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_LEGS(
        "Jambes", "Legs", "Nogi", "Ноги", "Piernas", "Beine",
        false, PainDetailGroup.LOCATION,
    ),
    LOCATION_OTHER(
        "Autre zone", "Other area", "Inna okolica", "Інша ділянка", "Otra zona", "Andere Stelle",
        false, PainDetailGroup.LOCATION,
    ),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)

    /** Le libellé dans les six langues : les anciens exports CSV portent celui de la langue du téléphone d'alors. */
    val allLabels: List<String> get() = listOf(fr, en, pl, uk, es, de)
}

/** Ce que la personne a noté pour une journée. Tout est facultatif. */
data class DayLog(
    val date: LocalDate,
    val flow: Flow? = null,
    val pain: Pain? = null,
    val symptoms: Set<Symptom> = emptySet(),
    val moods: Set<Mood> = emptySet(),
    val note: String = "",
    /** Prise de contraception, traitement ou complément notée ce jour-là. */
    val medicationTaken: Boolean = false,
    /** Statut précis de la pilule/contraception si renseigné. */
    val pillStatus: PillStatus? = null,
    /** Médicaments ou traitements pris le jour même. */
    val medications: Set<MedicationKind> = emptySet(),
    /** Poids du jour en kg (ex. 58.4f). */
    val weight: Float? = null,
    /** Activité sexuelle notée ce jour-là. */
    val intimacy: Set<IntimacyKind> = emptySet(),
    /** Niveau de désir / libido du jour. */
    val libido: Libido? = null,
    /** Aspect de la glaire cervicale, si le suivi des signes d'ovulation est activé. */
    val mucus: CervicalMucus? = null,
    /** Sensation vulvaire (2e critère symptothermique, facultatif). */
    val mucusFeeling: MucusFeeling? = null,
    /** Température basale au réveil en °C (ex. 36.6f), si le suivi des signes d'ovulation est activé. */
    val basalTemperature: Float? = null,
    /** Contexte du jour (maladie, nuit courte...), noté librement. */
    val tags: Set<DayTag> = emptySet(),
    val wellbeing: Map<Wellbeing, Int> = emptyMap(),
) {
    val isEmpty: Boolean
        get() = flow == null && pain == null && symptoms.isEmpty() && moods.isEmpty() &&
            note.isBlank() && !medicationTaken && pillStatus == null && medications.isEmpty() &&
            weight == null && intimacy.isEmpty() && libido == null && mucus == null && mucusFeeling == null &&
            basalTemperature == null && tags.isEmpty() && wellbeing.isEmpty()
}

/** Palette de couleurs de l'interface, toutes conformes au contraste WCAG AA. */
enum class ThemePalette {
    PLUM,
    SAGE,
    OCEAN,
    TERRACOTTA,

    /** Couleurs du fond d'écran (Android 12 et plus). Là où elles ne sont pas disponibles, le thème retombe sur Prune. */
    DYNAMIC,
    ;

    val label: String get() = when (this) {
        PLUM -> tr(
            fr = "Nuit de lune (Prune)",
            en = "Moonlight (Plum)",
            pl = "Noc księżycowa (Śliwka)",
            uk = "Місячна ніч (Слива)",
            es = "Noche de luna (Ciruela)",
            de = "Mondnacht (Pflaume)",
        )
        SAGE -> tr(
            fr = "Forêt calme (Sauge)",
            en = "Calm forest (Sage)",
            pl = "Spokojny las (Szałwia)",
            uk = "Тихий ліс (Шавлія)",
            es = "Bosque en calma (Salvia)",
            de = "Ruhiger Wald (Salbei)",
        )
        OCEAN -> tr(
            fr = "Marée (Océan)",
            en = "Tide (Ocean)",
            pl = "Przypływ (Ocean)",
            uk = "Приплив (Океан)",
            es = "Marea (Océano)",
            de = "Gezeiten (Ozean)",
        )
        TERRACOTTA -> tr(
            fr = "Terre chaude (Terracotta)",
            en = "Warm earth (Terracotta)",
            pl = "Ciepła ziemia (Terakota)",
            uk = "Тепла земля (Теракота)",
            es = "Tierra cálida (Terracota)",
            de = "Warme Erde (Terrakotta)",
        )
        DYNAMIC -> tr(
            fr = "Couleurs du téléphone",
            en = "Phone colors",
            pl = "Kolory telefonu",
            uk = "Кольори телефону",
            es = "Colores del teléfono",
            de = "Farben des Telefons",
        )
    }
}

/** Tranche d'âge déclarée : elle règle les repères de cycle et l'accès au partage. */
enum class AgeGroup {
    /** Moins de 18 ans : repères adaptés aux premières années de cycle, partage désactivé. */
    UNDER_18,
    ADULT,
}

/** Ce que la personne a indiqué au démarrage, avant d'avoir un historique. */
data class Baseline(
    val ageGroup: AgeGroup,
    val lastPeriodStart: LocalDate? = null,
    val usualCycleLength: Int? = null,
    val usualPeriodLength: Int? = null,
)


enum class Wellbeing { ENERGY, SLEEP, STRESS, MENTAL_LOAD }

fun DayLog.rate(metric: Wellbeing, value: Int?): DayLog {
    require(value == null || value in 1..5)
    return copy(wellbeing = if (value == null) wellbeing - metric else wellbeing + (metric to value))
}

enum class PainDetailGroup { IMPACT, LOCATION }

/** Les détails de douleur sont stockés avec les étiquettes, sans modifier les anciennes entrées. */
fun DayLog.togglePainDetail(tag: DayTag): DayLog {
    require(tag.painGroup != null)
    val updated = when {
        tag in tags -> tags - tag
        tag == DayTag.IMPACT_NONE -> tags.filterNot { it.painGroup == PainDetailGroup.IMPACT }.toSet() + tag
        tag.painGroup == PainDetailGroup.IMPACT -> tags - DayTag.IMPACT_NONE + tag
        else -> tags + tag
    }
    return copy(tags = updated)
}
