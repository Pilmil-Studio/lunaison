package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt

/**
 * Importe les fichiers CSV exportés par l'application libre « drip. ».
 * Le format drip. utilise la virgule comme séparateur (ou le point-virgule selon la locale du tableur)
 * et des noms de colonnes pointés (`date,temperature.value,...,bleeding.value,...,mood.note`).
 */
object DripCsvImporter {
    private const val MAX_NOTE_LENGTH = 500
    private val PLAUSIBLE_YEARS = 1990..2100

    private fun detectDelimiter(firstLine: String): Char =
        if (firstLine.count { it == ';' } > firstLine.count { it == ',' }) ';' else ','

    /** Indique si le contenu CSV correspond à un export drip. d'après son en-tête. */
    fun isDripCsv(content: String): Boolean {
        val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() } ?: return false
        val cleaned = firstLine.trimStart('\uFEFF')
        val delimiter = detectDelimiter(cleaned)
        val headers = parseCsvRow(cleaned, delimiter).map { it.trim() }.toSet()
        return "date" in headers && "bleeding.value" in headers &&
            ("bleeding.exclude" in headers || "temperature.value" in headers)
    }

    /** Analyse un export CSV drip. et retourne les [DayLog] non vides ainsi que le nombre de lignes ignorées. */
    fun parse(content: String): Pair<List<DayLog>, Int> {
        val rows = splitCsvRecords(content).dropWhile { it.isBlank() }
        if (rows.isEmpty()) return emptyList<DayLog>() to 0
        val headerLine = rows.first().trimStart('\uFEFF')
        val delimiter = detectDelimiter(headerLine)
        val headers = parseCsvRow(headerLine, delimiter).map { it.trim() }
        val indexByCol = headers.withIndex().associate { (i, name) -> name to i }

        val logs = linkedMapOf<LocalDate, DayLog>()
        var skipped = 0

        for (row in rows.drop(1)) {
            if (row.isBlank()) continue
            val cols = parseCsvRow(row, delimiter)
            fun col(name: String): String = indexByCol[name]?.let { cols.getOrNull(it) }?.trim().orEmpty()
            fun isTrue(name: String): Boolean = col(name).equals("true", ignoreCase = true) || col(name) == "1"

            val date = col("date").let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ?.takeIf { it.year in PLAUSIBLE_YEARS }
            if (date == null) {
                skipped += 1
                continue
            }

            val flow = parseBleeding(col("bleeding.value")).takeUnless { isTrue("bleeding.exclude") }
            val temperature = parseTemperature(col("temperature.value"))
                .takeUnless { isTrue("temperature.exclude") }
            val mucusExcluded = isTrue("mucus.exclude")
            val mucus = parseMucus(col("mucus.texture"), col("mucus.feeling"))
                .takeUnless { mucusExcluded }
            val mucusFeeling = parseMucusFeeling(col("mucus.feeling"))
                .takeUnless { mucusExcluded }
            val libido = parseDesire(col("desire.value"))

            val intimacy = buildSet {
                if (isTrue("sex.solo")) add(IntimacyKind.NON_PENETRATIVE)
                if (isTrue("sex.partner")) {
                    when {
                        isTrue("sex.condom") -> add(IntimacyKind.PROTECTED)
                        isTrue("sex.none") -> add(IntimacyKind.UNPROTECTED)
                    }
                }
            }

            val symptoms = buildSet {
                if (isTrue("pain.cramps")) add(Symptom.CRAMPS)
                if (isTrue("pain.ovulationPain")) add(Symptom.PELVIC_PAIN)
                if (isTrue("pain.headache") || isTrue("pain.migraine")) add(Symptom.HEADACHE)
                if (isTrue("pain.backache")) add(Symptom.BACK_PAIN)
                if (isTrue("pain.nausea")) add(Symptom.NAUSEA)
                if (isTrue("pain.tenderBreasts")) add(Symptom.BREAST_TENDERNESS)
                if (isTrue("mood.fatigue")) add(Symptom.FATIGUE)
            }

            val moods = buildSet {
                if (isTrue("mood.happy") || isTrue("mood.fine")) add(Mood.HAPPY)
                if (isTrue("mood.balanced")) add(Mood.CALM)
                if (isTrue("mood.energetic")) add(Mood.ENERGETIC)
                if (isTrue("mood.stressed")) add(Mood.STRESSED)
                if (isTrue("mood.anxious")) add(Mood.ANXIOUS)
                if (isTrue("mood.sad")) add(Mood.SAD)
                if (isTrue("mood.angry")) add(Mood.IRRITABLE)
                if (isTrue("mood.fatigue")) add(Mood.LOW_ENERGY)
            }

            val noteParts = listOf(
                col("note.value"),
                col("temperature.note"),
                col("pain.note"),
                col("mood.note"),
                col("sex.note"),
            ).map { it.filter { c -> c >= ' ' || c == '\n' || c == '\t' }.trim() }
                .filter { it.isNotEmpty() }.distinct()
            val note = noteParts.joinToString(" · ").take(MAX_NOTE_LENGTH)

            val log = DayLog(
                date = date,
                flow = flow,
                symptoms = symptoms,
                moods = moods,
                note = note,
                intimacy = intimacy,
                libido = libido,
                mucus = mucus,
                mucusFeeling = mucusFeeling,
                basalTemperature = temperature,
            )
            if (!log.isEmpty) {
                val previous = logs[date]
                logs[date] = if (previous == null) log else mergeLogs(previous, log)
            } else {
                skipped += 1
            }
        }
        return logs.values.toList() to skipped
    }

    private fun mergeLogs(existing: DayLog, incoming: DayLog): DayLog {
        val mergedFlow = listOfNotNull(existing.flow, incoming.flow).maxByOrNull { it.ordinal }
        val mergedNote = listOf(existing.note, incoming.note)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" · ")
            .take(MAX_NOTE_LENGTH)
        return existing.copy(
            flow = mergedFlow,
            symptoms = existing.symptoms + incoming.symptoms,
            moods = existing.moods + incoming.moods,
            note = mergedNote,
            intimacy = existing.intimacy + incoming.intimacy,
            libido = existing.libido ?: incoming.libido,
            mucus = existing.mucus ?: incoming.mucus,
            mucusFeeling = existing.mucusFeeling ?: incoming.mucusFeeling,
            basalTemperature = existing.basalTemperature ?: incoming.basalTemperature,
        )
    }

    private fun parseTemperature(raw: String): Float? {
        val value = raw.replace(',', '.').toFloatOrNull() ?: return null
        if (value.isNaN() || value.isInfinite()) return null
        return when {
            value in 34.0f..42.0f -> value
            value in 93.0f..108.0f -> (((value - 32.0f) * 5.0f / 9.0f) * 10f).roundToInt() / 10f
            else -> null
        }
    }

    private fun parseBleeding(raw: String): Flow? = when (raw.lowercase()) {
        "0", "spotting" -> Flow.SPOTTING
        "1", "light" -> Flow.LIGHT
        "2", "medium" -> Flow.MEDIUM
        "3", "heavy" -> Flow.HEAVY
        else -> null
    }

    private fun parseMucus(texture: String, feeling: String): CervicalMucus? = when (texture) {
        "2" -> CervicalMucus.EGG_WHITE
        "1" -> CervicalMucus.CREAMY
        "0" -> CervicalMucus.DRY
        else -> CervicalMucus.DRY.takeIf { feeling == "0" || feeling == "1" }
    }

    private fun parseMucusFeeling(raw: String): MucusFeeling? = when (raw.trim().lowercase()) {
        "0", "dry" -> MucusFeeling.DRY
        "1", "nothing" -> MucusFeeling.NOTHING
        "2", "moist", "wet" -> MucusFeeling.MOIST
        "3", "slippery", "lubricated" -> MucusFeeling.SLIPPERY
        else -> null
    }

    private fun parseDesire(raw: String): Libido? = when (raw.lowercase()) {
        "0", "low" -> Libido.LOW
        "1", "medium", "normal" -> Libido.NORMAL
        "2", "high" -> Libido.HIGH
        else -> null
    }

    /** Découpe le CSV en enregistrements logiques en respectant les guillemets RFC-4180. */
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
                    // En début de champ, chaque paire représente un guillemet littéral. Un guillemet en plus ouvre le champ.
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
