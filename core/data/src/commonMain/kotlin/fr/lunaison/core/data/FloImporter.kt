package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.daysTo
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.math.roundToInt

/** Résultat d'analyse d'un export Flo (JSON ou CSV). */
data class FloParseResult(
    val dayLogs: List<DayLog>,
    val skippedCount: Int,
    val unknownValues: Int = 0,
    val validDocument: Boolean = true,
)

/**
 * Importeur tolérant et 100 % local pour les exports Flo (JSON GDPR ou CSV).
 * Le schéma d'export Flo évoluant selon les versions, les correspondances sont limitées aux
 * champs non ambigus ; les valeurs inconnues sont comptées dans [FloParseResult.unknownValues]
 * sans être inventées. Aucune écriture : passe toujours par [ImportPreview] puis [applyImport].
 */
object FloImporter {
    private const val MAX_DEPTH = 40
    private const val MAX_RANGE_DAYS = 31
    private const val MAX_DAYS = 20_000
    private const val MAX_NOTE_LENGTH = 500
    private val PLAUSIBLE_YEARS = 1990..2100

    private val json = Json
    private val isoDate = Regex("""^\s*(\d{4})[-/](\d{2})[-/](\d{2})(?:$|[T ].*)""")

    private val HEALTH_FIELD_KEYS = setOf(
        "flow",
        "bleeding",
        "menstrual_flow",
        "basal_temperature",
        "temperature",
        "bbt",
        "discharge",
        "mucus",
        "cervical_mucus",
        "symptoms",
        "symptom",
        "moods",
        "mood",
    )

    private val PERIOD_TYPES = setOf("period", "bleeding", "menstrual_flow", "menstruation", "period_range")
    private val KNOWN_EVENT_TYPES = PERIOD_TYPES + setOf(
        "spotting",
        "period_start",
        "temperature",
        "basal_temperature",
        "bbt",
        "discharge",
        "mucus",
        "cervical_mucus",
        "symptom",
        "symptoms",
        "pain",
        "mood",
        "moods",
        "note",
        "notes",
    )

    private val jsonMarkers = setOf(
        "operational_data",
        "point_events_manual_v2",
        "flo_version",
        "flo_export",
        "period_start",
        "period_end",
        "cycle_days",
        "user_cycles",
    )

    /**
     * Reconnaît un JSON Flo sans capturer les exports du Calendrier des règles (`entryList`/`entrydatekey`)
     * ni les fichiers Clue génériques.
     */
    fun isFloJson(text: String): Boolean {
        val cleaned = text.trimStart('\uFEFF').trim()
        if (!cleaned.startsWith("{") && !cleaned.startsWith("[")) return false
        val lower = cleaned.lowercase()
        if ("\"entrylist\"" in lower || "\"entrydatekey\"" in lower) return false
        val hasStrongMarker = jsonMarkers.any { marker ->
            marker !in setOf("period_start", "period_end") && "\"$marker\"" in lower
        }
        val hasPeriodRange = "\"period_start\"" in lower && "\"period_end\"" in lower
        return hasStrongMarker || hasPeriodRange
    }

    /**
     * Reconnaît un CSV Flo d'après son en-tête, en excluant explicitement Lunaison (`;` 15 col.)
     * et drip. (colonnes pointées `bleeding.value`).
     */
    fun isFloCsv(content: String): Boolean {
        if (DripCsvImporter.isDripCsv(content)) return false
        val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() } ?: return false
        val cleaned = firstLine.trimStart('\uFEFF')
        if (cleaned.trim() == LunaisonRepository.CSV_HEADER) return false
        val delimiter = detectDelimiter(cleaned)
        val headers = parseCsvRow(cleaned, delimiter).map { normalizeHeader(it) }.toSet()
        val lunaisonSignature = setOf("date", "flow", "pain", "symptoms", "moods")
        if (lunaisonSignature.all { it in headers }) return false
        if ("date" !in headers && "day" !in headers && "period start" !in headers && "period_start" !in headers && "start date" !in headers && "start_date" !in headers) {
            return false
        }
        val hasFloColumns = "cycle day" in headers || "cycle_day" in headers ||
            ("period start" in headers && "period end" in headers) ||
            ("period_start" in headers && "period_end" in headers) ||
            ("start date" in headers && "end date" in headers && "flow" in headers) ||
            "flo" in headers ||
            ("date" in headers && ("flow" in headers || "bleeding" in headers || "period" in headers || "menstrual flow" in headers || "menstrual_flow" in headers) &&
                ("symptoms" in headers || "mood" in headers || "discharge" in headers || "basal temperature" in headers || "temperature" in headers || "notes" in headers || "cycle day" in headers))
        return hasFloColumns
    }

    fun toPreviewJson(text: String): ImportPreview {
        val result = parseJson(text)
        if (!result.validDocument) throw UnreadableImportException()
        if (result.dayLogs.isEmpty()) throw NothingToImportException()
        return ImportPreview.of(
            source = ImportSource.FLO,
            dayLogs = result.dayLogs,
            skippedCount = result.skippedCount,
            unknownValues = result.unknownValues,
        )
    }

    fun toPreviewCsv(content: String): ImportPreview {
        val result = parseCsv(content)
        if (!result.validDocument) throw UnreadableImportException()
        if (result.dayLogs.isEmpty()) throw NothingToImportException()
        return ImportPreview.of(
            source = ImportSource.FLO,
            dayLogs = result.dayLogs,
            skippedCount = result.skippedCount,
            unknownValues = result.unknownValues,
        )
    }

    fun parseJson(raw: String): FloParseResult {
        val text = raw.trimStart('\uFEFF').trim()
        if (text.isEmpty()) return FloParseResult(emptyList(), 0, 0, validDocument = false)
        val root = try {
            json.parseToJsonElement(text)
        } catch (_: SerializationException) {
            return FloParseResult(emptyList(), 0, 0, validDocument = false)
        } catch (_: IllegalArgumentException) {
            return FloParseResult(emptyList(), 0, 0, validDocument = false)
        }
        val collector = Collector()
        collector.walk(root, inheritedDate = null, depth = 0)
        return FloParseResult(
            dayLogs = collector.logs(),
            skippedCount = collector.skipped,
            unknownValues = collector.unknown,
            validDocument = true,
        )
    }

    fun parseCsv(content: String): FloParseResult {
        val records = splitCsvRecords(content).dropWhile { it.isBlank() }
        if (records.isEmpty()) return FloParseResult(emptyList(), 0, 0, validDocument = false)
        val headerLine = records.first().trimStart('\uFEFF')
        val delimiter = detectDelimiter(headerLine)
        val headers = parseCsvRow(headerLine, delimiter).map { normalizeHeader(it) }
        val indexByCol = headers.withIndex().associate { (i, name) -> name to i }
        val collector = Collector()

        for (row in records.drop(1)) {
            if (row.isBlank()) continue
            val cols = parseCsvRow(row, delimiter)
            fun col(vararg names: String): String =
                names.firstNotNullOfOrNull { name -> indexByCol[name]?.let { cols.getOrNull(it)?.trim() }?.takeIf { it.isNotEmpty() } }.orEmpty()

            val explicitPeriodStart = col("period_start", "period start").takeIf { it.isNotEmpty() }
            val explicitPeriodEnd = col("period_end", "period end").takeIf { it.isNotEmpty() }
            val genericStart = col("start_date", "start date").takeIf { it.isNotEmpty() }
            val genericEnd = col("end_date", "end date").takeIf { it.isNotEmpty() }
            val rawFlow = col("flow", "bleeding", "period", "menstrual_flow", "menstrual flow")
            val isExplicitPeriodRange = explicitPeriodStart != null && explicitPeriodEnd != null
            val isTypedGenericRange = genericStart != null && genericEnd != null && rawFlow.isNotEmpty()
            if (isExplicitPeriodRange || isTypedGenericRange) {
                val start = readDate(explicitPeriodStart ?: genericStart!!)
                val end = readDate(explicitPeriodEnd ?: genericEnd!!)
                if (start == null || end == null || end < start) {
                    collector.skipped++
                    continue
                }
                val flow = if (rawFlow.isNotEmpty()) {
                    val parsed = parseFlow(rawFlow, collector)
                    if (parsed == null) {
                        collector.skipped++
                        continue
                    }
                    parsed
                } else {
                    Flow.MEDIUM
                }
                val count = minOf(start.daysTo(end) + 1, MAX_RANGE_DAYS)
                repeat(count) { collector.add(DayLog(start.plusDays(it), flow = flow)) }
                continue
            }

            val rawDate = col("date", "day", "start_date", "start date", "period_start", "period start")
            val date = readDate(rawDate)
            if (date == null) {
                collector.skipped++
                continue
            }

            val flow = if (rawFlow.isEmpty()) null else parseFlow(rawFlow, collector)
            val rawTemp = col("basal_temperature", "basal temperature", "temperature", "bbt")
            val temp = if (rawTemp.isEmpty()) null else parseTemperature(rawTemp, collector)
            val rawMucus = col("discharge", "mucus", "cervical_mucus", "cervical mucus")
            val mucus = if (rawMucus.isEmpty()) null else parseMucus(rawMucus, collector)
            val symptoms = parseList(col("symptoms", "symptom"), collector, ::parseSymptom)
            val moods = parseList(col("moods", "mood"), collector, ::parseMood)
            val note = cleanNote(col("notes", "note", "comment"))

            val log = DayLog(
                date = date,
                flow = flow,
                symptoms = symptoms,
                moods = moods,
                mucus = mucus,
                basalTemperature = temp,
                note = note,
            )
            if (log.isEmpty) {
                collector.skipped++
            } else {
                collector.add(log)
            }
        }
        return FloParseResult(
            dayLogs = collector.logs(),
            skippedCount = collector.skipped,
            unknownValues = collector.unknown,
            validDocument = true,
        )
    }

    private class Collector {
        private val byDate = linkedMapOf<LocalDate, DayLog>()
        var skipped = 0
        var unknown = 0

        fun add(incoming: DayLog) {
            if (incoming.isEmpty) return
            val existing = byDate[incoming.date]
            if (existing == null) {
                if (byDate.size >= MAX_DAYS) {
                    skipped++
                    return
                }
                byDate[incoming.date] = incoming
                return
            }
            val mergedFlow = listOfNotNull(existing.flow, incoming.flow).maxByOrNull { it.ordinal }
            val mergedNote = listOf(existing.note, incoming.note)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString(" · ")
                .take(MAX_NOTE_LENGTH)
            byDate[incoming.date] = existing.copy(
                flow = mergedFlow,
                pain = existing.pain ?: incoming.pain,
                symptoms = existing.symptoms + incoming.symptoms,
                moods = existing.moods + incoming.moods,
                mucus = existing.mucus ?: incoming.mucus,
                mucusFeeling = existing.mucusFeeling ?: incoming.mucusFeeling,
                basalTemperature = existing.basalTemperature ?: incoming.basalTemperature,
                note = mergedNote,
            )
        }

        fun logs(): List<DayLog> = byDate.values.sortedBy { it.date }

        fun walk(element: JsonElement, inheritedDate: LocalDate?, depth: Int) {
            if (depth > MAX_DEPTH) return
            when (element) {
                is JsonArray -> element.forEach { walk(it, inheritedDate, depth + 1) }
                is JsonObject -> walkObject(element, inheritedDate, depth)
                is JsonPrimitive -> Unit
            }
        }

        private fun walkObject(obj: JsonObject, inheritedDate: LocalDate?, depth: Int) {
            val typeText = extractTypeText(obj)
            val flowEl = obj["flow"] ?: obj["intensity"] ?: obj["bleeding"]
            val hasExplicitFlow = flowEl != null && flowEl !is JsonNull
            val explicitPeriodRange = obj["period_start"] is JsonPrimitive && obj["period_end"] is JsonPrimitive
            val genericStart = obj["start_date"] ?: obj["start"]
            val genericEnd = obj["end_date"] ?: obj["end"]
            val typedGenericRange = genericStart is JsonPrimitive && genericEnd is JsonPrimitive &&
                (typeText in PERIOD_TYPES || hasExplicitFlow)
            if (explicitPeriodRange || typedGenericRange) {
                val start = readDate((if (explicitPeriodRange) obj["period_start"] else genericStart) as JsonPrimitive)
                val end = readDate((if (explicitPeriodRange) obj["period_end"] else genericEnd) as JsonPrimitive)
                if (start != null && end != null) {
                    if (end < start) {
                        skipped++
                    } else {
                        val flow = if (hasExplicitFlow) {
                            val parsed = readFlowElement(flowEl)
                            if (parsed == null) {
                                skipped++
                                return
                            }
                            parsed
                        } else {
                            Flow.MEDIUM
                        }
                        val length = minOf(start.daysTo(end) + 1, MAX_RANGE_DAYS)
                        repeat(length) { add(DayLog(start.plusDays(it), flow = flow)) }
                    }
                    return
                }
            }

            val ownDate = readOwnDate(obj, typeText)
            val date = ownDate ?: inheritedDate
            if (date != null) {
                readDayFields(obj, date, typeText)
            } else if ((obj["timestamp"] is JsonPrimitive || obj["created_at"] is JsonPrimitive) &&
                HEALTH_FIELD_KEYS.any { key -> obj[key]?.let { it !is JsonNull } == true }
            ) {
                skipped++
            }

            for ((key, value) in obj) {
                if (value is JsonPrimitive) continue
                val keyDate = readDate(key)
                walk(value, keyDate ?: date, depth + 1)
            }
        }

        private fun extractTypeText(obj: JsonObject): String =
            (obj["type"] ?: obj["category"] ?: obj["subcategory"] ?: obj["event_type"])
                ?.let { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
                ?.lowercase()
                .orEmpty()

        private fun readOwnDate(obj: JsonObject, typeText: String): LocalDate? {
            val primaryKeys = listOf("date", "day", "datetime", "event_date", "period_start")
            val dateKeys = if (typeText in KNOWN_EVENT_TYPES) {
                primaryKeys + listOf("timestamp", "created_at")
            } else {
                primaryKeys
            }
            for (key in dateKeys) {
                val primitive = obj[key] as? JsonPrimitive ?: continue
                val parsed = readDate(primitive)
                if (parsed != null) return parsed
                if (primitive.isString && looksLikeDate(primitive.content)) skipped++
            }
            return null
        }

        private fun readDayFields(obj: JsonObject, date: LocalDate, typeText: String) {
            val valueEl = obj["value"] ?: obj["values"]
            val explicitFlowEl = obj["flow"] ?: obj["bleeding"] ?: obj["menstrual_flow"] ?: obj["period"]

            val flow = if (explicitFlowEl != null && explicitFlowEl !is JsonNull) {
                readFlowElement(explicitFlowEl)
            } else if (typeText in PERIOD_TYPES || typeText == "spotting" || typeText == "period_start") {
                when {
                    typeText == "spotting" -> Flow.SPOTTING
                    valueEl == null || valueEl is JsonNull -> Flow.MEDIUM
                    else -> readFlowElement(valueEl)
                }
            } else {
                null
            }

            val tempEl = obj["basal_temperature"] ?: obj["temperature"] ?: obj["bbt"]
                ?: valueEl.takeIf { typeText in setOf("temperature", "basal_temperature", "bbt") }
            val temp = tempEl?.let { readTemperatureElement(it) }

            val mucusEl = obj["discharge"] ?: obj["mucus"] ?: obj["cervical_mucus"]
                ?: valueEl.takeIf { typeText in setOf("discharge", "mucus", "cervical_mucus") }
            val mucus = mucusEl?.let { readMucusElement(it) }

            val symptoms = buildSet {
                addAll(readMappedList(obj["symptoms"] ?: obj["symptom"], ::parseSymptom))
                if (typeText in setOf("symptom", "symptoms", "pain")) {
                    addAll(readMappedList(valueEl, ::parseSymptom))
                }
            }
            val moods = buildSet {
                addAll(readMappedList(obj["moods"] ?: obj["mood"], ::parseMood))
                if (typeText in setOf("mood", "moods")) {
                    addAll(readMappedList(valueEl, ::parseMood))
                }
            }
            val note = cleanNote(
                (obj["note"] ?: obj["notes"] ?: obj["comment"] ?: valueEl.takeIf { typeText == "note" || typeText == "notes" })
                    ?.let { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
                    .orEmpty(),
            )
            val log = DayLog(
                date = date,
                flow = flow,
                symptoms = symptoms,
                moods = moods,
                mucus = mucus,
                basalTemperature = temp,
                note = note,
            )
            if (log.isEmpty) {
                if (typeText.isNotEmpty() && typeText !in KNOWN_EVENT_TYPES) unknown++
            } else {
                add(log)
            }
        }

        private fun readFlowElement(el: JsonElement?): Flow? {
            if (el == null || el is JsonNull) return null
            return when (el) {
                is JsonPrimitive -> {
                    if (el.isString) {
                        parseFlow(el.content, this)
                    } else if (el.content.equals("true", ignoreCase = true)) {
                        Flow.MEDIUM
                    } else if (el.content.equals("false", ignoreCase = true)) {
                        null
                    } else {
                        when (el.doubleOrNull) {
                            1.0 -> Flow.LIGHT
                            2.0 -> Flow.MEDIUM
                            3.0 -> Flow.HEAVY
                            0.0 -> null
                            else -> null
                        }
                    }
                }
                is JsonObject -> readFlowElement(el["value"] ?: el["level"] ?: el["intensity"])
                is JsonArray -> el.mapNotNull { readFlowElement(it) }.maxByOrNull { it.ordinal }
            }
        }

        private fun readTemperatureElement(el: JsonElement): Float? = when (el) {
            is JsonPrimitive -> parseTemperature(el.content, this)
            is JsonObject -> (el["value"] ?: el["celsius"] ?: el["fahrenheit"])?.let { readTemperatureElement(it) }
            is JsonArray -> null
        }

        private fun readMucusElement(el: JsonElement): CervicalMucus? = when (el) {
            is JsonPrimitive -> if (el.isString) parseMucus(el.content, this) else null
            is JsonObject -> (el["value"] ?: el["type"])?.let { readMucusElement(it) }
            is JsonArray -> el.firstNotNullOfOrNull { readMucusElement(it) }
        }

        private fun <T> readMappedList(el: JsonElement?, mapper: (String) -> T?): Set<T> {
            if (el == null || el is JsonNull) return emptySet()
            return when (el) {
                is JsonPrimitive -> if (el.isString) parseList(el.content, this, mapper) else emptySet()
                is JsonArray -> el.flatMap { readMappedList(it, mapper) }.toSet()
                is JsonObject -> readMappedList(el["value"] ?: el["name"] ?: el["type"], mapper)
            }
        }
    }

    private fun readDate(primitive: JsonPrimitive): LocalDate? =
        if (primitive.isString) readDate(primitive.content) else primitive.longOrNull?.let(::readEpoch)

    private fun readDate(raw: String): LocalDate? {
        val text = raw.trim()
        val match = isoDate.matchEntire(text)
        if (match != null) {
            val (y, m, d) = match.destructured
            val parsed = runCatching { LocalDate(y.toInt(), m.toInt(), d.toInt()) }.getOrNull() ?: return null
            return parsed.takeIf { it.year in PLAUSIBLE_YEARS }
        }
        if (text.length in 9..13 && text.all { it.isDigit() }) {
            return text.toLongOrNull()?.let(::readEpoch)
        }
        return null
    }

    private fun looksLikeDate(raw: String): Boolean =
        raw.trim().let { it.length >= 8 && (it.contains('-') || it.contains('/')) }

    private fun readEpoch(value: Long): LocalDate? {
        val seconds = if (value >= 100_000_000_000L) value / 1000L else value
        val date = runCatching { LocalDate.ofEpochDay(seconds / 86_400L) }.getOrNull() ?: return null
        return date.takeIf { it.year in PLAUSIBLE_YEARS }
    }

    private fun parseFlow(raw: String, collector: Collector? = null): Flow? {
        val normalized = raw.trim().lowercase().replace('-', '_').replace(' ', '_')
        if (normalized.isEmpty() || normalized in setOf("none", "no", "false", "0", "null")) return null
        return when (normalized) {
            "spotting", "spot", "spots" -> Flow.SPOTTING
            "light", "low", "1" -> Flow.LIGHT
            "medium", "moderate", "normal", "2", "true", "yes", "period" -> Flow.MEDIUM
            "heavy", "very_heavy", "super_heavy", "high", "3" -> Flow.HEAVY
            else -> {
                collector?.let { it.unknown++ }
                null
            }
        }
    }

    private fun parseTemperature(raw: String, collector: Collector): Float? {
        val value = raw.trim().replace(',', '.').toFloatOrNull()
        if (value == null || value.isNaN() || value.isInfinite()) {
            collector.unknown++
            return null
        }
        val celsius = when {
            value in 34.0f..42.0f -> value
            value in 93.0f..108.0f -> ((value - 32.0f) * 5.0f / 9.0f)
            else -> {
                collector.unknown++
                return null
            }
        }
        return (celsius * 10f).roundToInt() / 10f
    }

    private fun parseMucus(raw: String, collector: Collector): CervicalMucus? {
        val normalized = raw.trim().lowercase().replace('-', '_').replace(' ', '_')
        if (normalized.isEmpty() || normalized == "none") return null
        return when (normalized) {
            "dry", "no_discharge", "nothing" -> CervicalMucus.DRY
            "sticky", "thick", "tacky" -> CervicalMucus.STICKY
            "creamy", "lotion", "milky", "white" -> CervicalMucus.CREAMY
            "egg_white", "eggwhite", "watery", "clear", "stretchy" -> CervicalMucus.EGG_WHITE
            "unusual", "unusual_discharge", "itching", "odor" -> CervicalMucus.UNUSUAL
            else -> {
                collector.unknown++
                null
            }
        }
    }

    private fun <T> parseList(raw: String, collector: Collector, mapper: (String) -> T?): Set<T> {
        if (raw.isBlank()) return emptySet()
        return raw.split(',', '|').map { it.trim() }.filter { it.isNotEmpty() }
            .mapNotNull { token ->
                val mapped = mapper(token)
                if (mapped == null) collector.unknown++
                mapped
            }.toSet()
    }

    private fun parseSymptom(raw: String): Symptom? = when (raw.trim().lowercase().replace('-', '_').replace(' ', '_')) {
        "cramps", "cramp" -> Symptom.CRAMPS
        "headache", "migraine" -> Symptom.HEADACHE
        "backache", "back_pain", "lower_back_pain" -> Symptom.BACK_PAIN
        "bloating", "bloated" -> Symptom.BLOATING
        "tender_breasts", "breast_tenderness", "sore_breasts" -> Symptom.BREAST_TENDERNESS
        "fatigue", "tired" -> Symptom.FATIGUE
        "nausea" -> Symptom.NAUSEA
        "acne", "pimples" -> Symptom.ACNE
        "cravings", "increased_appetite" -> Symptom.CRAVINGS
        "insomnia", "poor_sleep" -> Symptom.SLEEP
        "pelvic_pain", "ovulation_pain" -> Symptom.PELVIC_PAIN
        "hot_flashes", "hot_flushes" -> Symptom.HOT_FLASHES
        "night_sweats" -> Symptom.NIGHT_SWEATS
        "dizziness", "dizzy" -> Symptom.DIZZINESS
        "brain_fog" -> Symptom.BRAIN_FOG
        else -> null
    }

    private fun parseMood(raw: String): Mood? = when (raw.trim().lowercase().replace('-', '_').replace(' ', '_')) {
        "calm", "peaceful" -> Mood.CALM
        "happy", "fine", "good" -> Mood.HAPPY
        "energetic", "high_energy" -> Mood.ENERGETIC
        "motivated" -> Mood.MOTIVATED
        "sensitive", "mood_swings" -> Mood.SENSITIVE
        "irritable", "angry", "irritated" -> Mood.IRRITABLE
        "anxious", "anxiety" -> Mood.ANXIOUS
        "stressed", "stress" -> Mood.STRESSED
        "sad", "depressed" -> Mood.SAD
        "low_energy", "apathetic" -> Mood.LOW_ENERGY
        else -> null
    }

    private fun cleanNote(raw: String): String =
        raw.filter { it >= ' ' || it == '\n' || it == '\t' }.trim().take(MAX_NOTE_LENGTH)

    private fun normalizeHeader(raw: String): String =
        raw.trim().trim('"').lowercase().replace(Regex("""\s+"""), " ")

    private fun detectDelimiter(header: String): Char =
        if (header.count { it == ';' } > header.count { it == ',' }) ';' else ','

    private fun splitCsvRecords(content: String): List<String> {
        val records = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < content.length) {
            val c = content[i]
            when {
                c == '"' -> {
                    inQuotes = !inQuotes
                    current.append(c)
                }
                (c == '\n' || c == '\r') && !inQuotes -> {
                    if (c == '\r' && i + 1 < content.length && content[i + 1] == '\n') i++
                    if (current.isNotEmpty()) {
                        records.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(c)
            }
            i++
        }
        if (current.isNotEmpty()) records.add(current.toString())
        return records
    }

    private fun parseCsvRow(line: String, delimiter: Char): List<String> {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && !inQuotes && current.isEmpty() -> {
                    var end = i + 1
                    while (line.getOrNull(end) == '"') end++
                    val count = end - i
                    repeat(count / 2) { current.append('"') }
                    inQuotes = count % 2 != 0
                    i = end - 1
                }
                c == '"' -> {
                    if (line.getOrNull(i + 1) == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                }
                c == delimiter && !inQuotes -> {
                    cells.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        cells.add(current.toString())
        return cells
    }
}
