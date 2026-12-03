package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate

/**
 * Importe les fichiers CSV exportés par l'application libre « drip. ».
 * Le format drip. utilise la virgule comme séparateur et des noms de colonnes pointés
 * (`date,temperature.value,...,bleeding.value,...,mood.note`).
 */
object DripCsvImporter {

    /** Indique si le contenu CSV correspond à un export drip. d'après son en-tête. */
    fun isDripCsv(content: String): Boolean {
        val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() } ?: return false
        val headers = parseCsvRow(firstLine.trimStart('\uFEFF')).map { it.trim() }.toSet()
        return "date" in headers && "bleeding.value" in headers &&
            ("bleeding.exclude" in headers || "temperature.value" in headers)
    }

    /** Analyse un export CSV drip. et retourne les [DayLog] non vides ainsi que le nombre de lignes ignorées. */
    fun parse(content: String): Pair<List<DayLog>, Int> {
        val rows = splitCsvRecords(content).dropWhile { it.isBlank() }
        if (rows.isEmpty()) return emptyList<DayLog>() to 0
        val headers = parseCsvRow(rows.first().trimStart('\uFEFF')).map { it.trim() }
        val indexByCol = headers.withIndex().associate { (i, name) -> name to i }

        val logs = linkedMapOf<LocalDate, DayLog>()
        var skipped = 0

        for (row in rows.drop(1)) {
            if (row.isBlank()) continue
            val cols = parseCsvRow(row)
            fun col(name: String): String = indexByCol[name]?.let { cols.getOrNull(it) }?.trim().orEmpty()
            fun isTrue(name: String): Boolean = col(name).equals("true", ignoreCase = true) || col(name) == "1"

            val date = col("date").let { runCatching { LocalDate.parse(it) }.getOrNull() }
            if (date == null) {
                skipped += 1
                continue
            }

            val flow = parseBleeding(col("bleeding.value")).takeUnless { isTrue("bleeding.exclude") }
            val temperature = col("temperature.value").replace(',', '.').toFloatOrNull()
                ?.takeIf { it in 34.0f..42.0f && !isTrue("temperature.exclude") }
            val mucus = parseMucus(col("mucus.texture"), col("mucus.feeling"))
                .takeUnless { isTrue("mucus.exclude") }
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
            ).filter { it.isNotEmpty() }.distinct()
            val note = noteParts.joinToString(" · ").take(500)

            val log = DayLog(
                date = date,
                flow = flow,
                symptoms = symptoms,
                moods = moods,
                note = note,
                intimacy = intimacy,
                libido = libido,
                mucus = mucus,
                basalTemperature = temperature,
            )
            if (!log.isEmpty) {
                logs[date] = log
            } else {
                skipped += 1
            }
        }
        return logs.values.toList() to skipped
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

    private fun parseCsvRow(line: String): List<String> {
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
                c == ',' && !inQuotes -> {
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
