package fr.lunaison.core.model

import kotlinx.datetime.LocalDate

/** Une période de règles résumée pour le partage décentralisé avec un ou une partenaire. */
data class PartnerPeriod(
    val start: LocalDate,
    val length: Int,
)

/** Ce que le code transporte : le cycle complet (v2/v3), ou l'un des états du format v4. */
enum class PartnerMode {
    /** Dates de règles passées : le ou la partenaire recalcule les estimations (v2 et v3). */
    CYCLE,

    /** Aucune règle passée : seulement la plage des prochaines règles estimées, calculée chez l'émettrice. */
    RANGE_ONLY,

    /** Prévisions en pause, sans raison. */
    PAUSED,

    /** Grossesse indiquée explicitement par la personne : seul le terme estimé est transporté. */
    PREGNANCY,
}

/**
 * Empreinte compacte et hors ligne du cycle (sans aucune note personnelle),
 * encodable en QR Code ou dans un SMS sous la forme `LUNA1:...`.
 */
data class PartnerSnapshot(
    val partnerName: String,
    val sharedAt: LocalDate,
    val periods: List<PartnerPeriod>,
    val usualCycleLength: Int = 28,
    val showFertility: Boolean = false,
    /** Tendance de douleur, partagée seulement si la personne l'a choisi (jamais une date précise). */
    val pain: PartnerPain? = null,
    /** État transporté : tout autre que [PartnerMode.CYCLE] est émis en format `v4`. */
    val mode: PartnerMode = PartnerMode.CYCLE,
    /** Mode [PartnerMode.RANGE_ONLY] : début des règles au plus tôt et au plus tard. */
    val rangeEarliest: LocalDate? = null,
    val rangeLatest: LocalDate? = null,
    /** Mode [PartnerMode.PREGNANCY] : terme estimé. */
    val dueDate: LocalDate? = null,
) {
    /**
     * Reconstruit une liste minimale de journées de règles pour alimenter [CycleAnalyzer].
     */
    fun toDayLogs(): List<DayLog> = periods.flatMap { period ->
        val safeLength = period.length.coerceIn(1, 15)
        (0 until safeLength).map { offset ->
            DayLog(date = period.start.plusDays(offset.toLong()), flow = Flow.MEDIUM)
        }
    }

    /** Reconstruit la base de départ au cas où moins de deux cycles sont présents. */
    fun toBaseline(): Baseline = Baseline(
        ageGroup = AgeGroup.ADULT,
        lastPeriodStart = periods.maxByOrNull { it.start }?.start,
        usualCycleLength = usualCycleLength.coerceIn(21, 45),
    )

    /**
     * Fusionne cet historique avec un QR Code ou SMS de mise à jour plus récent :
     * les règles déjà connues dont le début est très proche (à 2 jours près) sont remplacées
     * par la version mise à jour, et les nouvelles règles sont ajoutées (jusqu'aux 6 dernières).
     * L'état (cycle, plage seule, pause, grossesse) est celui de la mise à jour ; l'historique déjà connu
     * est gardé même quand la mise à jour n'en transporte pas (le code v4 n'en émet jamais).
     */
    fun mergeWith(update: PartnerSnapshot): PartnerSnapshot {
        val merged = periods.toMutableList()
        for (incoming in update.periods) {
            val existingIdx = merged.indexOfFirst { kotlin.math.abs(it.start.toEpochDay() - incoming.start.toEpochDay()) <= 2 }
            if (existingIdx >= 0) {
                merged[existingIdx] = incoming
            } else {
                merged.add(incoming)
            }
        }
        val sorted = merged.sortedBy { it.start }.takeLast(6)
        return update.copy(
            partnerName = update.partnerName.ifBlank { partnerName },
            periods = sorted,
            pain = update.pain,
        )
    }

    /** Vérifie que le snapshot ne contient pas de dates aberrantes avant toute exploitation. */
    fun isPlausible(today: LocalDate = LocalDate.now()): Boolean = runCatching {
        if (sharedAt.isBefore(EARLIEST_SHARE) || sharedAt.isAfter(today.plusDays(SHARE_CLOCK_SKEW_DAYS))) return@runCatching false
        if (periods.size > MAX_PERIODS) return@runCatching false
        val earliest = sharedAt.minusYears(PERIOD_HISTORY_YEARS)
        val latest = sharedAt.plusDays(PERIOD_AFTER_SHARE_DAYS)
        periods.all { !it.start.isBefore(earliest) && !it.start.isAfter(latest) && it.length in 1..15 } &&
            modeFieldsPlausible()
    }.getOrDefault(false)

    /**
     * La grossesse partagée est-elle encore à afficher ? Au-delà de [PREGNANCY_SHOWN_AFTER_DUE_DAYS] jours après le terme,
     * la grossesse est terminée, quelle qu'en soit l'issue : l'appli du ou de la partenaire affiche alors « Prévisions en
     * pause », comme un code de pause, au lieu d'une « grossesse en cours » qui ne l'est plus.
     */
    fun showsPregnancy(today: LocalDate): Boolean {
        val due = dueDate ?: return false
        return mode == PartnerMode.PREGNANCY && !today.isAfter(due.plusDays(PREGNANCY_SHOWN_AFTER_DUE_DAYS))
    }

    /** Les champs propres au mode sont présents et dans leurs bornes (jamais de plage ou de terme hors mode). */
    private fun modeFieldsPlausible(): Boolean = when (mode) {
        PartnerMode.CYCLE -> rangeEarliest == null && rangeLatest == null && dueDate == null
        PartnerMode.RANGE_ONLY -> rangeInBounds(sharedAt, rangeEarliest, rangeLatest) && dueDate == null
        PartnerMode.PAUSED -> rangeEarliest == null && rangeLatest == null && dueDate == null
        PartnerMode.PREGNANCY -> dueInBounds(sharedAt, dueDate) && rangeEarliest == null && rangeLatest == null
    }

    /**
     * Encode l'empreinte sous la forme d'une chaîne courte `LUNA1:...` compatible QR Code et SMS.
     * La charge utile est en version `v2` : un contrôle d'intégrité (CRC32 tronqué sur 4 caractères hexadécimaux)
     * permet de refuser un code tronqué ou altéré. Si la tendance de douleur est partagée, la charge est en `v3`
     * (v2 plus un champ douleur avant le contrôle d'intégrité) ; sinon le format `v2` reste exactement inchangé,
     * pour que les anciennes versions de l'appli chez le ou la partenaire continuent de lire le code.
     *
     * Si l'état n'est pas [PartnerMode.CYCLE], la charge est en `v4` (une ancienne version la refuse comme invalide) :
     * `v4|prénom|partagé le|durée habituelle|0|périodes|mode|a|b|douleur|contrôle`, où les dates sont en jours
     * depuis 1970, le mode vaut `R` (plage seule : a = début au plus tôt, b = au plus tard), `P` (pause : a et b vides)
     * ou `G` (grossesse : a = terme estimé, b vide). Le champ des périodes est vide à l'émission ; il n'est rempli
     * que pour conserver l'historique d'un ou d'une partenaire déjà suivi(e). La douleur (vide si absente) n'est
     * transportée qu'avec la plage seule. La fenêtre fertile n'est jamais transportée en `v4` (le champ vaut `0`).
     */
    fun encode(): String {
        val periodsPart = periods
            .takeLast(MAX_PERIODS)
            .joinToString(",") { "${it.start.toEpochDay()}:${it.length.coerceIn(1, 15)}" }
        if (mode != PartnerMode.CYCLE) {
            val (letter, a, b) = when (mode) {
                PartnerMode.RANGE_ONLY -> Triple("R", rangeEarliest?.toEpochDay()?.toString().orEmpty(), rangeLatest?.toEpochDay()?.toString().orEmpty())
                PartnerMode.PREGNANCY -> Triple("G", dueDate?.toEpochDay()?.toString().orEmpty(), "")
                else -> Triple("P", "", "")
            }
            val v4 = listOf(
                "v4",
                sanitizeName(partnerName),
                sharedAt.toEpochDay().toString(),
                usualCycleLength.coerceIn(21, 45).toString(),
                "0",
                periodsPart,
                letter,
                a,
                b,
                if (mode == PartnerMode.RANGE_ONLY) pain?.encodeField().orEmpty() else "",
            ).joinToString("|")
            return PREFIX + Base64Url.encode("$v4|${checksum(v4)}".encodeToByteArray())
        }
        val fields = listOf(
            if (pain == null) "v2" else "v3",
            sanitizeName(partnerName),
            sharedAt.toEpochDay().toString(),
            usualCycleLength.coerceIn(21, 45).toString(),
            if (showFertility) "1" else "0",
            periodsPart,
        )
        val body = (if (pain == null) fields else fields + pain.encodeField()).joinToString("|")
        val payload = "$body|${checksum(body)}"
        val b64 = Base64Url.encode(payload.encodeToByteArray())
        return "$PREFIX$b64"
    }

    companion object {
        const val PREFIX = "LUNA1:"
        private val TOKEN_REGEX = Regex("""LUNA1:[A-Za-z0-9_-]+""")

        /** Nombre maximal de périodes transportées. */
        const val MAX_PERIODS = 6

        /** Jours après le terme estimé pendant lesquels une grossesse partagée reste affichée chez le ou la partenaire. */
        const val PREGNANCY_SHOWN_AFTER_DUE_DAYS = 28L

        /** Longueur maximale du texte examiné (un SMS autour du code), pour ne pas lire un texte démesuré. */
        const val MAX_RAW_LENGTH = 2000

        private const val MAX_NAME_LENGTH = 30
        private val EARLIEST_SHARE: LocalDate = LocalDate.of(2020, 1, 1)

        /** Tolérance sur la date de partage : l'horloge de l'émetteur peut avoir un peu d'avance. */
        private const val SHARE_CLOCK_SKEW_DAYS = 2L
        private const val PERIOD_HISTORY_YEARS = 5L
        /** Une période déclarée peut démarrer légèrement après le partage (décalage de fuseau). */
        private const val PERIOD_AFTER_SHARE_DAYS = 1L

        /** Plage des prochaines règles (v4) : début au plus tôt entre 60 jours avant et 120 jours après le partage, étalement d'au plus 60 jours. */
        private const val RANGE_BEFORE_SHARE_DAYS = 60L
        private const val RANGE_AFTER_SHARE_DAYS = 120L
        private const val RANGE_MAX_SPAN_DAYS = 60L

        /** Terme estimé (v4) : au plus 35 jours avant le partage (retard de terme) et 45 semaines après. */
        private const val DUE_BEFORE_SHARE_DAYS = 35L
        private const val DUE_AFTER_SHARE_DAYS = 315L

        private fun rangeInBounds(sharedAt: LocalDate, earliest: LocalDate?, latest: LocalDate?): Boolean {
            if (earliest == null || latest == null) return false
            val shared = sharedAt.toEpochDay()
            val e = earliest.toEpochDay()
            val l = latest.toEpochDay()
            return e >= shared - RANGE_BEFORE_SHARE_DAYS && e <= shared + RANGE_AFTER_SHARE_DAYS && l >= e && l - e <= RANGE_MAX_SPAN_DAYS
        }

        private fun dueInBounds(sharedAt: LocalDate, due: LocalDate?): Boolean {
            if (due == null) return false
            val offset = due.toEpochDay() - sharedAt.toEpochDay()
            return offset >= -DUE_BEFORE_SHARE_DAYS && offset <= DUE_AFTER_SHARE_DAYS
        }

        private fun checksum(body: String): String {
            val low16 = Crc32.of(body.encodeToByteArray()) and 0xFFFF
            return low16.toString(16).padStart(4, '0')
        }

        /** Nettoie le nom d'un partage non fiable (le séparateur `|` casserait le format) et borne sa longueur. */
        private fun sanitizeName(name: String): String {
            val trimmed = name.withoutInvisibleCharacters().trim()
            return trimmed.takeCodePoints(MAX_NAME_LENGTH).trim()
        }

        /** Décode de l'UTF-8 en refusant toute séquence invalide (une entrée altérée ne doit jamais passer). */
        private fun decodeUtf8Strict(bytes: ByteArray): String = bytes.decodeToString(throwOnInvalidSequence = true)

        /**
         * Décode une chaîne `LUNA1:...` ou extrait automatiquement le code s'il est entouré du texte d'un SMS.
         * Renvoie `null` si le code est invalide, tronqué, trop volumineux ou hors des bornes plausibles :
         * le partage d'une autre personne est une entrée non fiable.
         *
         * @param fallbackName nom repris si le code n'en contient pas (par ex. celui du partenaire déjà suivi).
         * @param today horloge, injectable pour les tests.
         */
        fun decode(
            raw: String,
            fallbackName: String? = null,
            today: LocalDate = LocalDate.now(),
        ): PartnerSnapshot? = runCatching {
            if (raw.length > MAX_RAW_LENGTH) return null
            val match = TOKEN_REGEX.find(raw.trim())?.value ?: return null
            val b64 = match.removePrefix(PREFIX)
            val decoded = decodeUtf8Strict(Base64Url.decode(b64))
            val parts = decoded.split("|")
            var pain: PartnerPain? = null
            var mode = PartnerMode.CYCLE
            when (parts.firstOrNull()) {
                // Un code v1 n'a pas de contrôle d'intégrité : on exige au moins une période, ce qui écarte
                // un code coupé juste avant le champ des périodes (le partage n'en émet jamais sans période).
                "v1" -> if (parts.size != 6 || parts[5].isEmpty()) return null
                "v2" -> {
                    if (parts.size != 7) return null
                    val body = decoded.substring(0, decoded.lastIndexOf('|'))
                    if (parts[6] != checksum(body)) return null
                }
                "v3" -> {
                    if (parts.size != 8) return null
                    val body = decoded.substring(0, decoded.lastIndexOf('|'))
                    if (parts[7] != checksum(body)) return null
                    pain = PartnerPain.decodeField(parts[6]) ?: return null
                }
                "v4" -> {
                    if (parts.size != 11) return null
                    val body = decoded.substring(0, decoded.lastIndexOf('|'))
                    if (parts[10] != checksum(body)) return null
                    mode = when (parts[6]) {
                        "R" -> PartnerMode.RANGE_ONLY
                        "P" -> PartnerMode.PAUSED
                        "G" -> PartnerMode.PREGNANCY
                        else -> return null
                    }
                    if (parts[9].isNotEmpty()) pain = PartnerPain.decodeField(parts[9]) ?: return null
                    if (pain != null && mode != PartnerMode.RANGE_ONLY) return null
                }
                else -> return null
            }
            val name = sanitizeName(parts[1]).ifEmpty { fallbackName?.let(::sanitizeName).orEmpty() }
                .ifEmpty { tr(fr = "Partenaire", en = "Partner", pl = "Partner", uk = "Партнер", es = "Pareja", de = "Partner") }
            val sharedDay = parts[2].toLongOrNull() ?: return null
            if (sharedDay < EARLIEST_SHARE.toEpochDay() || sharedDay > today.plusDays(SHARE_CLOCK_SKEW_DAYS).toEpochDay()) return null
            val sharedAt = LocalDate.ofEpochDay(sharedDay)
            val usualLength = (parts[3].toIntOrNull() ?: return null).coerceIn(21, 45)
            val showFertility = when (parts[4]) {
                "1" -> true
                "0" -> false
                else -> return null
            }
            if (mode != PartnerMode.CYCLE && showFertility) return null
            var rangeEarliest: LocalDate? = null
            var rangeLatest: LocalDate? = null
            var dueDate: LocalDate? = null
            when (mode) {
                PartnerMode.RANGE_ONLY -> {
                    rangeEarliest = LocalDate.ofEpochDay(parts[7].toLongOrNull() ?: return null)
                    rangeLatest = LocalDate.ofEpochDay(parts[8].toLongOrNull() ?: return null)
                    if (!rangeInBounds(sharedAt, rangeEarliest, rangeLatest)) return null
                }
                PartnerMode.PAUSED -> if (parts[7].isNotEmpty() || parts[8].isNotEmpty()) return null
                PartnerMode.PREGNANCY -> {
                    dueDate = LocalDate.ofEpochDay(parts[7].toLongOrNull() ?: return null)
                    if (!dueInBounds(sharedAt, dueDate) || parts[8].isNotEmpty()) return null
                }
                PartnerMode.CYCLE -> Unit
            }
            val earliestStart = sharedAt.minusYears(PERIOD_HISTORY_YEARS).toEpochDay()
            val latestStart = sharedAt.plusDays(PERIOD_AFTER_SHARE_DAYS).toEpochDay()
            val periods = if (parts[5].isEmpty()) {
                emptyList()
            } else {
                val items = parts[5].split(",")
                if (items.size > MAX_PERIODS) return null
                items.map { item ->
                    val sub = item.split(":")
                    if (sub.size != 2) return null
                    val startDay = sub[0].toLongOrNull() ?: return null
                    if (startDay < earliestStart || startDay > latestStart) return null
                    PartnerPeriod(
                        start = LocalDate.ofEpochDay(startDay),
                        length = (sub[1].toIntOrNull() ?: return null).coerceIn(1, 15),
                    )
                }.sortedBy { it.start }.distinctBy { it.start }
            }
            PartnerSnapshot(
                partnerName = name,
                sharedAt = sharedAt,
                periods = periods,
                usualCycleLength = usualLength,
                showFertility = showFertility,
                pain = pain,
                mode = mode,
                rangeEarliest = rangeEarliest,
                rangeLatest = rangeLatest,
                dueDate = dueDate,
            )
        }.getOrNull()
    }
}
