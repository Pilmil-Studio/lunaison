package fr.lunaison.core.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PartnerSnapshotTest {

    private val today = LocalDate.of(2026, 6, 15)

    private fun sampleSnapshot() = PartnerSnapshot(
        partnerName = "Camille",
        sharedAt = today,
        periods = listOf(
            PartnerPeriod(LocalDate.of(2026, 4, 10), 5),
            PartnerPeriod(LocalDate.of(2026, 5, 8), 4),
            PartnerPeriod(LocalDate.of(2026, 6, 5), 5),
        ),
        usualCycleLength = 28,
        showFertility = true,
    )

    @Test
    fun `encode et decode v2 preservent toutes les donnees`() {
        val original = sampleSnapshot()
        val code = original.encode()
        assertTrue(code.startsWith(PartnerSnapshot.PREFIX))

        val decoded = PartnerSnapshot.decode("Coucou voici mon cycle : $code !", today = today)
        assertEquals(original, decoded)
    }

    @Test
    fun `decode accepte un code v1 valide sans checksum`() {
        val p1 = LocalDate.of(2026, 5, 10).toEpochDay()
        val payload = "v1|Alex|${today.toEpochDay()}|29|0|$p1:5"
        val code = PartnerSnapshot.PREFIX + Base64Url.encode(payload.encodeToByteArray())

        val decoded = PartnerSnapshot.decode(code, today = today)
        assertNotNull(decoded)
        assertEquals("Alex", decoded.partnerName)
        assertEquals(29, decoded.usualCycleLength)
        assertFalse(decoded.showFertility)
        assertEquals(listOf(PartnerPeriod(LocalDate.of(2026, 5, 10), 5)), decoded.periods)
    }

    @Test
    fun `decode refuse code v2 altere tronque ou trop long`() {
        val code = sampleSnapshot().encode()
        // Altération d'un caractère dans le Base64
        val tampered = code.dropLast(1) + if (code.last() == 'A') 'B' else 'A'
        assertNull(PartnerSnapshot.decode(tampered, today = today))

        // Troncature
        assertNull(PartnerSnapshot.decode(code.dropLast(4), today = today))

        // Dépassement de MAX_RAW_LENGTH
        val tooLong = "x".repeat(PartnerSnapshot.MAX_RAW_LENGTH + 1) + code
        assertNull(PartnerSnapshot.decode(tooLong, today = today))

        // Absence de préfixe
        assertNull(PartnerSnapshot.decode("bonjour sans code", today = today))
    }

    @Test
    fun `decode nettoie le nom et utilise fallbackName si vide`() {
        val noName = sampleSnapshot().copy(partnerName = "|\u200B  ")
        val code = noName.encode()

        val withFallback = PartnerSnapshot.decode(code, fallbackName = "Sam", today = today)
        assertEquals("Sam", withFallback?.partnerName)

        val withDefault = PartnerSnapshot.decode(code, fallbackName = null, today = today)
        assertNotNull(withDefault)
        assertTrue(withDefault.partnerName.isNotBlank())
    }

    @Test
    fun `decode refuse dates hors bornes et trop de periodes`() {
        val tooFuture = sampleSnapshot().copy(sharedAt = today.plusDays(3))
        assertNull(PartnerSnapshot.decode(tooFuture.encode(), today = today))

        val tooOld = sampleSnapshot().copy(sharedAt = LocalDate.of(2019, 12, 31))
        assertNull(PartnerSnapshot.decode(tooOld.encode(), today = today))

        val sevenPeriods = (0 until 7).map { i ->
            "${today.minusDays((i * 28L + 5)).toEpochDay()}:5"
        }.joinToString(",")
        val body = "v2|Lou|${today.toEpochDay()}|28|0|$sevenPeriods"
        val crc = (Crc32.of(body.encodeToByteArray()) and 0xFFFF).toString(16).padStart(4, '0')
        val code = PartnerSnapshot.PREFIX + Base64Url.encode("$body|$crc".encodeToByteArray())
        assertNull(PartnerSnapshot.decode(code, today = today))
    }

    @Test
    fun `isPlausible verifie les limites du snapshot`() {
        assertTrue(sampleSnapshot().isPlausible(today))
        assertFalse(sampleSnapshot().copy(sharedAt = today.plusDays(5)).isPlausible(today))
        assertFalse(
            sampleSnapshot().copy(
                periods = listOf(PartnerPeriod(today.minusYears(6), 5)),
            ).isPlausible(today),
        )
        assertFalse(
            sampleSnapshot().copy(
                periods = listOf(PartnerPeriod(today, 16)),
            ).isPlausible(today),
        )
    }

    @Test
    fun `mergeWith remplace les regles proches ajoute les nouvelles et garde les 6 dernieres`() {
        val base = PartnerSnapshot(
            partnerName = "Camille",
            sharedAt = LocalDate.of(2026, 5, 1),
            periods = (1..5).map { m -> PartnerPeriod(LocalDate.of(2026, m, 1), 4) },
            usualCycleLength = 28,
        )
        val update = PartnerSnapshot(
            partnerName = "",
            sharedAt = LocalDate.of(2026, 7, 1),
            periods = listOf(
                PartnerPeriod(LocalDate.of(2026, 5, 2), 6), // à 1 jour du 1er mai -> remplace
                PartnerPeriod(LocalDate.of(2026, 6, 1), 5),
                PartnerPeriod(LocalDate.of(2026, 7, 1), 5),
            ),
            usualCycleLength = 29,
            showFertility = true,
        )
        val merged = base.mergeWith(update)
        assertEquals("Camille", merged.partnerName)
        assertEquals(6, merged.periods.size)
        assertEquals(LocalDate.of(2026, 2, 1), merged.periods.first().start)
        assertEquals(6, merged.periods.first { it.start == LocalDate.of(2026, 5, 2) }.length)
        assertEquals(LocalDate.of(2026, 7, 1), merged.periods.last().start)
        assertTrue(merged.showFertility)
    }

    @Test
    fun `toDayLogs et toBaseline reconstruisent les donnees du cycle`() {
        val snap = sampleSnapshot()
        val logs = snap.toDayLogs()
        assertEquals(14, logs.size)
        assertTrue(logs.all { it.flow == Flow.MEDIUM })

        val baseline = snap.toBaseline()
        assertEquals(LocalDate.of(2026, 6, 5), baseline.lastPeriodStart)
        assertEquals(28, baseline.usualCycleLength)
    }

    private fun withPain(level: PainTendencyLevel = PainTendencyLevel.OFTEN, days: Int = 2) =
        sampleSnapshot().copy(pain = PartnerPain(level, days))

    private fun reencode(payload: String) = PartnerSnapshot.PREFIX + Base64Url.encode(payload.encodeToByteArray())

    private fun payloadOf(code: String) = Base64Url.decode(code.removePrefix(PartnerSnapshot.PREFIX)).decodeToString()

    @Test
    fun `sans tendance de douleur le code reste en v2 exactement comme avant`() {
        val payload = payloadOf(sampleSnapshot().encode())
        assertTrue(payload.startsWith("v2|"))
        assertEquals(7, payload.split("|").size)
        assertNull(PartnerSnapshot.decode(sampleSnapshot().encode(), today = today)?.pain)
    }

    @Test
    fun `avec tendance de douleur le code passe en v3 et fait l'aller-retour`() {
        PainTendencyLevel.entries.forEach { level ->
            (1..PartnerPain.MAX_DAYS).forEach { days ->
                val original = withPain(level, days)
                val code = original.encode()
                assertTrue(payloadOf(code).startsWith("v3|"))
                assertEquals(original, PartnerSnapshot.decode(code, today = today))
            }
        }
    }

    @Test
    fun `decode refuse un code v3 altere ou dont le champ douleur est invalide`() {
        val code = withPain().encode()
        val tampered = code.dropLast(1) + if (code.last() == 'A') 'B' else 'A'
        assertNull(PartnerSnapshot.decode(tampered, today = today))
        assertNull(PartnerSnapshot.decode(code.dropLast(4), today = today))

        // Champ douleur modifié sans recalculer le contrôle d'intégrité.
        val parts = payloadOf(code).split("|").toMutableList()
        parts[6] = "S1"
        assertNull(PartnerSnapshot.decode(reencode(parts.joinToString("|")), today = today))

        // Champ douleur invalide, même avec un contrôle d'intégrité correct : on refuse quand même.
        listOf("", "O", "O0", "O6", "X2", "o2", "O22", "O٣", "2O").forEach { bad ->
            val body = parts.take(6).plus(bad).joinToString("|")
            val crc = Crc32.of(body.encodeToByteArray()) and 0xFFFF
            val payload = body + "|" + crc.toString(16).padStart(4, '0')
            assertNull(PartnerSnapshot.decode(reencode(payload), today = today), "champ « $bad » accepté")
        }

        // Un v3 sans champ douleur ou avec un champ de trop n'est pas un v3.
        val noField = parts.take(6).joinToString("|")
        val crcNoField = (Crc32.of(noField.encodeToByteArray()) and 0xFFFF).toString(16).padStart(4, '0')
        assertNull(PartnerSnapshot.decode(reencode("v3|" + noField.removePrefix("v3|") + "|" + crcNoField), today = today))
    }

    @Test
    fun `mergeWith reprend la tendance de la mise a jour`() {
        val old = withPain(PainTendencyLevel.SOMETIMES, 1)
        val updateWithout = sampleSnapshot().copy(sharedAt = today.plusDays(10))
        assertNull(old.mergeWith(updateWithout).pain)
        val updateWith = withPain(PainTendencyLevel.OFTEN, 3).copy(sharedAt = today.plusDays(10))
        assertEquals(PartnerPain(PainTendencyLevel.OFTEN, 3), sampleSnapshot().mergeWith(updateWith).pain)
    }

    @Test
    fun `les phrases de douleur ne contiennent ni date ni tiret cadratin`() {
        PainTendencyLevel.entries.forEach { level ->
            val pain = PartnerPain(level, 2)
            listOf(pain.ownSentence(), pain.partnerSentence("Sam"), pain.messageSentence(), *pain.supportTips().toTypedArray()).forEach {
                assertTrue('\u2014' !in it, it)
                assertTrue(it.isNotBlank())
            }
        }
        assertTrue("2" in PartnerPain(PainTendencyLevel.OFTEN, 2).ownSentence())
        assertTrue("2" !in PartnerPain(PainTendencyLevel.OFTEN, 1).ownSentence())
    }

    // --- Format v4 : plage seule, pause, grossesse ---

    private fun rangeSnapshot() = PartnerSnapshot(
        partnerName = "Camille",
        sharedAt = today,
        periods = emptyList(),
        usualCycleLength = 29,
        mode = PartnerMode.RANGE_ONLY,
        rangeEarliest = today.plusDays(10),
        rangeLatest = today.plusDays(14),
    )

    private fun pausedSnapshot() = PartnerSnapshot(
        partnerName = "Camille",
        sharedAt = today,
        periods = emptyList(),
        mode = PartnerMode.PAUSED,
    )

    private fun pregnancySnapshot() = PartnerSnapshot(
        partnerName = "Camille",
        sharedAt = today,
        periods = emptyList(),
        mode = PartnerMode.PREGNANCY,
        dueDate = today.plusDays(200),
    )

    /** Reconstruit un code avec un contrôle d'intégrité correct, pour tester les champs un à un. */
    private fun v4Code(parts: List<String>): String {
        val body = parts.joinToString("|")
        val crc = (Crc32.of(body.encodeToByteArray()) and 0xFFFF).toString(16).padStart(4, '0')
        return reencode("$body|$crc")
    }

    @Test
    fun `v2 et v3 restent identiques octet pour octet`() {
        val v2 = payloadOf(sampleSnapshot().encode())
        val body2 = "v2|Camille|${today.toEpochDay()}|28|1|" + sampleSnapshot().periods.joinToString(",") { "${it.start.toEpochDay()}:${it.length}" }
        val crc2 = (Crc32.of(body2.encodeToByteArray()) and 0xFFFF).toString(16).padStart(4, '0')
        assertEquals("$body2|$crc2", v2)

        val v3 = payloadOf(withPain(PainTendencyLevel.OFTEN, 2).encode())
        val body3 = body2.replaceFirst("v2|", "v3|") + "|O2"
        val crc3 = (Crc32.of(body3.encodeToByteArray()) and 0xFFFF).toString(16).padStart(4, '0')
        assertEquals("$body3|$crc3", v3)
    }

    @Test
    fun `aller-retour v4 pour la plage seule la pause et la grossesse`() {
        listOf(rangeSnapshot(), pausedSnapshot(), pregnancySnapshot()).forEach { original ->
            val code = original.encode()
            assertTrue(payloadOf(code).startsWith("v4|"))
            assertEquals(11, payloadOf(code).split("|").size)
            assertEquals(original, PartnerSnapshot.decode(code, today = today))
            assertTrue(original.isPlausible(today))
        }
        val withPain = rangeSnapshot().copy(pain = PartnerPain(PainTendencyLevel.OFTEN, 3))
        assertEquals(withPain, PartnerSnapshot.decode(withPain.encode(), today = today))
    }

    @Test
    fun `la plage seule ne transporte aucune regle passee ni fenetre fertile`() {
        val noisy = rangeSnapshot().copy(periods = emptyList(), showFertility = true)
        val payload = payloadOf(noisy.encode()).split("|")
        assertEquals("", payload[5])
        assertEquals("0", payload[4])
        assertTrue(PartnerSnapshot.decode(noisy.encode(), today = today)?.periods?.isEmpty() == true)
    }

    @Test
    fun `la pause et la grossesse ne transportent pas la douleur`() {
        val paused = pausedSnapshot().copy(pain = PartnerPain(PainTendencyLevel.OFTEN, 2))
        assertNull(PartnerSnapshot.decode(paused.encode(), today = today)?.pain)
        assertEquals("", payloadOf(paused.encode()).split("|")[9])
    }

    @Test
    fun `decode refuse un code v4 altere ou tronque`() {
        listOf(rangeSnapshot(), pausedSnapshot(), pregnancySnapshot()).forEach { original ->
            val code = original.encode()
            // Caractère du milieu : le dernier caractère base64 peut ne porter que des bits de remplissage.
            val i = PartnerSnapshot.PREFIX.length + (code.length - PartnerSnapshot.PREFIX.length) / 2
            val tampered = code.substring(0, i) + (if (code[i] == 'A') 'B' else 'A') + code.substring(i + 1)
            assertNull(PartnerSnapshot.decode(tampered, today = today))
            assertNull(PartnerSnapshot.decode(code.dropLast(4), today = today))
            // Mode modifié sans recalculer le contrôle d'intégrité.
            val parts = payloadOf(code).split("|").toMutableList()
            parts[6] = if (parts[6] == "P") "G" else "P"
            assertNull(PartnerSnapshot.decode(reencode(parts.joinToString("|")), today = today))
        }
    }

    @Test
    fun `decode refuse les champs v4 incoherents meme avec un controle correct`() {
        val shared = today.toEpochDay().toString()
        fun v4(mode: String, a: String, b: String, pain: String = "", fert: String = "0", periods: String = "") =
            v4Code(listOf("v4", "Lou", shared, "28", fert, periods, mode, a, b, pain))
        val ok = today.plusDays(10).toEpochDay().toString()
        val ok2 = today.plusDays(13).toEpochDay().toString()
        assertNotNull(PartnerSnapshot.decode(v4("R", ok, ok2), today = today))
        assertNotNull(PartnerSnapshot.decode(v4("P", "", ""), today = today))
        assertNotNull(PartnerSnapshot.decode(v4("G", today.plusDays(100).toEpochDay().toString(), ""), today = today))

        assertNull(PartnerSnapshot.decode(v4("X", "", ""), today = today))
        assertNull(PartnerSnapshot.decode(v4("R", ok2, ok), today = today)) // fin avant le début
        assertNull(PartnerSnapshot.decode(v4("R", ok, today.plusDays(200).toEpochDay().toString()), today = today)) // plage trop large
        assertNull(PartnerSnapshot.decode(v4("R", today.minusDays(100).toEpochDay().toString(), ok), today = today))
        assertNull(PartnerSnapshot.decode(v4("R", "", ""), today = today))
        assertNull(PartnerSnapshot.decode(v4("P", ok, ""), today = today))
        assertNull(PartnerSnapshot.decode(v4("G", today.plusDays(100).toEpochDay().toString(), ok), today = today))
        assertNull(PartnerSnapshot.decode(v4("R", ok, ok2, fert = "1"), today = today))
        assertNull(PartnerSnapshot.decode(v4("P", "", "", pain = "O2"), today = today))
        // Un code v4 avec un nombre de champs inattendu.
        assertNull(PartnerSnapshot.decode(v4Code(listOf("v4", "Lou", shared, "28", "0", "", "P", "", "")), today = today))
    }

    @Test
    fun `decode refuse un terme hors des 45 semaines`() {
        fun gestation(offsetDays: Long) = pregnancySnapshot().copy(dueDate = today.plusDays(offsetDays))
        assertNotNull(PartnerSnapshot.decode(gestation(315).encode(), today = today))
        assertNull(PartnerSnapshot.decode(gestation(316).encode(), today = today))
        assertNull(PartnerSnapshot.decode(gestation(-36).encode(), today = today))
        assertFalse(gestation(316).isPlausible(today))
        assertTrue(gestation(-35).isPlausible(today))
    }

    @Test
    fun `mergeWith un v4 remplace l'etat et garde l'historique sans l'afficher`() {
        val old = sampleSnapshot() // v2 : 3 règles, fenêtre fertile
        val later = today.plusDays(20)
        listOf(
            rangeSnapshot().copy(sharedAt = later, rangeEarliest = later.plusDays(5), rangeLatest = later.plusDays(9)),
            pausedSnapshot().copy(sharedAt = later),
            pregnancySnapshot().copy(sharedAt = later, dueDate = later.plusDays(150)),
        ).forEach { update ->
            val merged = old.mergeWith(update)
            assertEquals(update.mode, merged.mode)
            assertEquals(update.rangeEarliest, merged.rangeEarliest)
            assertEquals(update.dueDate, merged.dueDate)
            assertEquals(old.periods, merged.periods)
            assertEquals("Camille", merged.partnerName)
            // L'état fusionné survit à l'enregistrement (encode puis decode), historique compris.
            assertEquals(merged, PartnerSnapshot.decode(merged.encode(), today = later))
        }
    }

    @Test
    fun `mergeWith un v2 apres un v4 revient au cycle`() {
        val paused = pausedSnapshot()
        val update = sampleSnapshot().copy(sharedAt = today.plusDays(30))
        val merged = paused.mergeWith(update)
        assertEquals(PartnerMode.CYCLE, merged.mode)
        assertNull(merged.dueDate)
        assertNull(merged.rangeEarliest)
        assertEquals(update.periods, merged.periods)
        assertTrue(payloadOf(merged.encode()).startsWith("v2|"))
    }

    @Test
    fun `une grossesse partagee cesse d etre affichee quatre semaines apres le terme`() {
        val shared = LocalDate.of(2026, 3, 1)
        val due = LocalDate.of(2026, 9, 1)
        val snapshot = PartnerSnapshot("Alex", shared, emptyList(), mode = PartnerMode.PREGNANCY, dueDate = due)
        assertTrue(snapshot.showsPregnancy(shared))
        assertTrue(snapshot.showsPregnancy(due.plusDays(PartnerSnapshot.PREGNANCY_SHOWN_AFTER_DUE_DAYS)))
        assertFalse(snapshot.showsPregnancy(due.plusDays(PartnerSnapshot.PREGNANCY_SHOWN_AFTER_DUE_DAYS + 1)))
        // Hors mode grossesse, rien à afficher.
        assertFalse(PartnerSnapshot("Alex", shared, emptyList(), mode = PartnerMode.PAUSED).showsPregnancy(shared))
    }
}
