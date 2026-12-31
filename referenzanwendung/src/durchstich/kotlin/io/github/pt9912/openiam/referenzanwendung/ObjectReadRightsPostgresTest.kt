package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.A
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.CLOSED
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.SOURCE
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.TARGET
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.UNRULED
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.text
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.values
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Rejection
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.LABEL
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.OPEN_AREA
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.SECRET
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.SHARED_CODE
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID

/**
 * Rollenmatrix zu `SEC-29` am Objektport der Basiskomposition: (1) und (5) lesen jedes Objekt des Typs, (2) eine
 * Teilmenge mit O, (3) keines, (4) allein O ohne das geschützte Attribut A. Das Attribut B liest (5) allein an Objekten
 * der Abteilung X, jeder andere an jedem Objekt, das er lesen darf.
 *
 * O trägt den Canary in A. Jeder Fall aktiviert sein Modell mit eigener `version`, sammelt Antworten, Text der
 * Abweisungen und Ausgaben und vergleicht bei jeder Abweisung alle Tabellen außerhalb des Audits.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ObjectReadRightsPostgresTest {
    private lateinit var test: TenantIsolationFixture
    private lateinit var shared: UUID
    private val answers = mutableListOf<String>()

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        test = TenantIsolationFixture("object_read_rights", work)
        shared = test.create(A, ITEM, sharedValues + (SECRET to CANARY)).objectId
    }

    @AfterAll
    fun close() {
        if (::test.isInitialized) test.close()
    }

    /**
     * @spec SEC-29 (a) HIDE und DENY für das geschützte Attribut
     * @spec SEC-29 (g) Canary allein als erlaubter Wert einer Leseantwort
     * @spec SPEC-126 HIDE und DENY beim Lesen
     * @spec SPEC-385 Nr. 7 a) onDenied beim Lesen
     */
    @Test
    fun `das geschützte Attribut fehlt oder verweigert je nach Festlegung`() = withoutCanary {
        for ((version, onDenied) in listOf("2" to "HIDE", "3" to "DENY")) {
            test.activate(A, TenantIsolationModel.policy(version, onDenied))
            for (number in listOf(1, 2, 5)) assertComplete(number)
            assertDenied { read(3, ITEM, shared) }
            if (onDenied == "HIDE") assertEquals(sharedValues, read(4, ITEM, shared))
            else assertDenied { read(4, ITEM, shared) }
        }
    }

    /**
     * Das zweite Modell unterscheidet sich allein durch das fehlende Verbot: (4) erhält dann auch A.
     * @spec SEC-29 (a) Attribut ohne Festlegung mit einem Leseverbot
     * @spec SPEC-385 Nr. 7 b) Verbot für ein nicht geschütztes Attribut beim Lesen
     */
    @Test
    fun `ohne Festlegung lässt ein Leseverbot das Attribut weg`() = withoutCanary {
        test.activate(A, TenantIsolationModel.unprotected("4", TenantIsolationModel.readProhibition()))
        for (number in listOf(1, 2, 5)) assertComplete(number)
        assertDenied { read(3, ITEM, shared) }
        assertEquals(sharedValues, read(4, ITEM, shared))

        test.activate(A, TenantIsolationModel.unprotected("5"))
        assertDenied { read(3, ITEM, shared) }
        for (number in listOf(1, 2, 4, 5)) assertComplete(number)
    }

    /** @spec SPEC-385 Nr. 7 a) Schreiben ohne Erlaubnis für das geschützte Attribut */
    @Test
    fun `ohne Erlaubnis bleibt das geschützte Attribut unverändert`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("6"))
        for (number in PRINCIPALS) assertSecretUnchanged(number)
        write("title" to sharedValues.getValue("title"))
    }

    /**
     * Das zweite Modell unterscheidet sich allein durch das fehlende Schreibverbot: Wer A lesen darf, schreibt es dann.
     * (4) darf A in beiden nicht lesen und ändert allein das andere Attribut, (3) kein Attribut.
     * @spec SEC-29 (b) Attribut ohne Festlegung allein, zusammen mit einem erlaubten und erlaubtes Attribut allein
     * @spec SEC-29 (g) Ereignisse und Fehlermeldungen beim Schreiben ohne Canary, Abweisung ohne Wirkung
     * @spec SPEC-385 Nr. 7 b) Verbot für ein nicht geschütztes Attribut beim Schreiben
     */
    @Test
    fun `ohne Festlegung verweigert ein Schreibverbot die Änderung`() = withoutCanary {
        test.activate(A, TenantIsolationModel.unprotected("7", TenantIsolationModel.writeProhibition(),
            TenantIsolationModel.readProhibition()))
        for (number in PRINCIPALS) assertSecretUnchanged(number)

        test.activate(A, TenantIsolationModel.unprotected("8", TenantIsolationModel.readProhibition()))
        for (number in listOf(3, 4)) assertSecretUnchanged(number)
        for (number in listOf(1, 2, 5)) {
            val version = version()
            assertEquals(version + 1, change(number, version, SECRET to "$WRITTEN-$number"))
            assertEquals("$WRITTEN-$number", values(stored())[SECRET])
        }
        write(SECRET to CANARY)
        write("title" to sharedValues.getValue("title"))
    }

    private fun assertSecretUnchanged(number: Int) {
        val version = version()
        assertDenied { change(number, version, SECRET to WRITTEN) }
        assertDenied { change(number, version, SECRET to WRITTEN, "title" to "verworfen") }
        assertEquals(version, version())
        if (number == 3) {
            assertDenied { change(number, version, "title" to "verworfen") }
            assertEquals(version, version())
        } else {
            assertEquals(version + 1, change(number, version, "title" to "von $number"))
            assertEquals(CANARY to "von $number", values(stored()).let { it[SECRET] to it["title"] })
        }
    }

    /**
     * B steht mit demselben Wert an O in Abteilung X und an einem Objekt in Abteilung Y, mit einem anderen an einem
     * zweiten Objekt in X. In Y fehlt (5) allein B. Das Leserecht für den Typ bleibt: Eine fehlende Kennung ergibt
     * `OBJECT_NOT_FOUND`.
     * @spec SEC-29 (a) Attributregel, die je Objekt entscheidet
     * @spec SEC-29 (d) nicht vorhandene Kennung bei einer Attributregel je Objekt
     * @spec SPEC-385 Nr. 7 a) Erlaubnis für ein geschütztes Attribut nach einem Attribut des Objekts
     */
    @Test
    fun `eine Attributregel je Objekt blendet allein ihr Attribut aus`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("12"))
        val open = mapOf("title" to "offen", "area" to OPEN_AREA, LABEL to "w")
        val other = mapOf("title" to "andere", "area" to "Y", LABEL to sharedValues.getValue(LABEL))
        val openId = test.seed(A, ITEM, open)
        val otherId = test.seed(A, ITEM, other)

        for (number in listOf(1, 2, 5)) {
            assertComplete(number)
            assertEquals(open, read(number, ITEM, openId))
        }
        assertEquals(sharedValues, read(4, ITEM, shared))
        assertEquals(other, read(1, ITEM, otherId))
        assertEquals(other - LABEL, read(5, ITEM, otherId))
        assertEquals(Rejection(ErrorCode.OBJECT_NOT_FOUND), rejected { read(5, ITEM, UUID.randomUUID()) })
        for (number in listOf(2, 3, 4)) assertDenied { read(number, ITEM, otherId) }
        for (number in listOf(3, 4)) assertDenied { read(number, ITEM, openId) }
    }

    /**
     * Das Leseverbot trifft (4). Mit und ohne Vorschlag und bei beiden gespeicherten Werten erhält er dieselbe
     * Abweisung; (1) erfährt den Unterschied.
     * @spec SEC-79 Verbot für attribute.read auf ein ungeschütztes Attribut eines lesbaren Objekts
     * @spec SPEC-456 Nr. 6 a) Leserecht an jedem ausgewerteten Attribut
     */
    @Test
    fun `die Auswertung verlangt das Leserecht auch am ungeschützten Attribut`() = withoutCanary {
        test.activate(A, TenantIsolationModel.unprotected("13", TenantIsolationModel.readProhibition()))
        test.activate(A, TenantIsolationModel.secretRules("vergleich", CANARY, PROBE))
        val input = ValidationRequest(A, command(), ITEM, shared, null, mapOf("title" to text(PROBE)), emptyList(),
            emptyList())
        val evaluation = EvaluationRequest(A, command(), "vergleich", null, null, null, ITEM, shared)
        val simulation = evaluation.copy(simulate = true, change = ProposedChange(input.properties, emptyList(),
            emptyList()))
        for ((value, equal) in listOf(CANARY to true, "$CANARY-anders" to false, CANARY to true)) {
            write(SECRET to value)
            assertDenied { test.app.runtime.validate(caller(4), input) }
            for (request in listOf(evaluation, simulation)) {
                assertDenied { test.app.runtime.evaluate(caller(4), request) }
                val matched = test.app.runtime.evaluate(caller(1), request).trace.matchedRuleIds
                assertEquals(equal, "gleich" in matched)
            }
            val rejections = test.app.runtime.validate(caller(1), input).rejections
            assertEquals(listOf("abweisung").filter { equal }, rejections.map { it.ruleId })
        }
    }

    /** @spec SEC-29 (c) Objekt eines Typs ohne Regel im Modell */
    @Test
    fun `ein Typ ohne Regel ist für niemanden lesbar`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("9"))
        val unruled = test.seed(A, UNRULED, mapOf("title" to CANARY))
        for (number in PRINCIPALS) assertDenied { read(number, UNRULED, unruled) }
    }

    /**
     * @spec SEC-29 (d) nicht vorhandene Kennung und nicht lesbares Objekt
     * @spec SEC-29 (g) Fehlermeldung zu einem nicht lesbaren Objekt ohne Canary
     * @spec SPEC-126 OBJECT_NOT_FOUND allein bei Leserecht für den Typ
     */
    @Test
    fun `allein wer den Typ lesen darf erfährt vom fehlenden Objekt`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("10"))
        val hidden = test.seed(A, ITEM, mapOf("title" to CANARY, "area" to "Y", SECRET to CANARY))
        val closed = test.seed(A, CLOSED, mapOf("title" to CANARY))
        for (number in listOf(1, 5)) {
            assertEquals(Rejection(ErrorCode.OBJECT_NOT_FOUND), rejected { read(number, ITEM, UUID.randomUUID()) })
            assertDenied { read(number, CLOSED, closed) }
        }
        for (number in listOf(2, 3, 4)) {
            val absent = assertDenied { read(number, ITEM, UUID.randomUUID()) }
            assertEquals(absent, assertDenied { read(number, ITEM, hidden) })
        }
    }

    /**
     * Quelle und Ziele gehören zu eigenen Typen. (1), (2), (4) und (5) lesen und verknüpfen die offenen und löschen
     * Ziele. (3) liest keines und erhält in jedem Fall dieselbe Abweisung.
     * @spec SEC-29 (e) Relation auf fehlendes und verborgenes Ziel, Löschen bei lesbarer und verborgener Quelle
     * @spec SPEC-126 RELATION_INVALID und OBJECT_REFERENCED ohne Aussage über nicht lesbare Objekte
     */
    @Test
    fun `verborgene Enden ändern weder Code noch Text der Abweisung`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("11"))
        val (unread, target, referencedTarget) = Triple(open(SOURCE), open(TARGET), open(TARGET))
        test.link(A, unread, referencedTarget)
        val unreadable = listOf(UUID.randomUUID(), hidden(TARGET), target).map { { relate(3, unread, it) } } +
            { delete(3, referencedTarget) }
        for (call in unreadable) assertDenied { call() }
        for (number in listOf(1, 2, 4, 5)) {
            val source = open(SOURCE)
            val hiddenSource = hidden(SOURCE)
            val hiddenTarget = hidden(TARGET)
            val (linked, byOpen, byHidden, free) = List(4) { open(TARGET) }
            test.link(A, open(SOURCE).also { assertReadable(number, SOURCE, it) }, byOpen)
            test.link(A, hiddenSource, byHidden)
            assertReadable(number, SOURCE, source)
            for (target in listOf(linked, byOpen, byHidden, free)) assertReadable(number, TARGET, target)
            assertDenied { read(number, SOURCE, hiddenSource) }
            assertDenied { read(number, TARGET, hiddenTarget) }

            val absent = rejected { relate(number, source, UUID.randomUUID()) }
            assertEquals(Rejection(ErrorCode.RELATION_INVALID), absent)
            assertEquals(absent, rejected { relate(number, source, hiddenTarget) })
            relate(number, source, linked)

            val referenced = rejected { delete(number, byOpen) }
            assertEquals(Rejection(ErrorCode.OBJECT_REFERENCED), referenced)
            assertEquals(referenced, rejected { delete(number, byHidden) })
            // Je Ziel gibt es andere Kennungen. Gleicher Text ohne Typ und Ziffer nennt keine davon und keine Zahl.
            val message = referenced.message.orEmpty()
            assertTrue(listOf(SOURCE, LINK).none { it in message } && message.none { it.isDigit() }, message)
            delete(number, free)
        }
    }

    private fun open(type: String) = test.seed(A, type, mapOf("area" to OPEN_AREA))

    private fun hidden(type: String) = test.seed(A, type, mapOf("area" to CANARY))

    private fun assertReadable(number: Int, type: String, id: UUID) =
        assertEquals(mapOf("area" to OPEN_AREA), read(number, type, id))

    private fun caller(number: Int) = test.caller(A, TenantIsolationModel.query(number))

    private fun read(number: Int, type: String, id: UUID): Map<String, String> =
        values(test.app.queries.get(caller(number), type, id)).also { answers += it.toString() }

    /** Der gelieferte Wert von [SECRET] ist die Ausnahme aus SEC-29 (g); die übrige Antwort gehört zu [answers]. */
    private fun assertComplete(number: Int) {
        val found = values(test.app.queries.get(caller(number), ITEM, shared))
        assertEquals(sharedValues + (SECRET to CANARY), found)
        answers += (found - SECRET).toString()
    }

    private fun change(number: Int, version: Long, vararg values: Pair<String, String>): Long = answered(
        test.app.commands.update(caller(number), update(version, *values)),
    ).version

    private fun relate(number: Int, source: UUID, target: UUID) =
        answered(test.app.commands.createRelation(caller(number), RelationCreation(command(), LINK, source, target)))

    private fun delete(number: Int, target: UUID) =
        answered(test.app.commands.delete(caller(number), ObjectDeletion(command(), TARGET, target, 1)))

    private fun <T> answered(result: T): T = result.also { answers += it.toString() }

    private fun write(value: Pair<String, String>) {
        test.app.commands.update(test.caller(A), update(version(), value))
    }

    private fun update(version: Long, vararg values: Pair<String, String>) =
        ObjectUpdate(command(), ITEM, shared, version, values.toMap().mapValues { text(it.value) })

    private fun stored() = test.app.queries.get(test.caller(A), ITEM, shared)

    private fun version() = stored().version

    private fun assertDenied(call: () -> Unit): Rejection =
        rejected(call).also { assertEquals(Rejection(ErrorCode.ACCESS_DENIED), it) }

    private fun rejected(call: () -> Unit): Rejection {
        val before = test.rows()
        val rejection = TenantIsolationFixture.rejection(call)
        assertEquals(before, test.rows())
        assertFalse(CANARY in rejection.toString(), rejection.toString())
        answers += rejection.toString()
        return rejection
    }

    /**
     * Antworten, Ereignisse, Audit und Ausgaben von [work] nennen den Canary nicht. Abweisungen prüft [rejected].
     */
    private fun withoutCanary(work: () -> Unit) {
        answers.clear()
        val outputs = recordOutputs(work)
        assertTrue(answers.isNotEmpty())
        val events = test.outbox(A).map { "${it.headers} ${it.body.decodeToString()}" }
        assertTrue(events.isNotEmpty())
        val leaks = (answers + events + test.auditRows(A) + outputs).filter { CANARY in it }
        assertEquals(emptyList<String>(), leaks)
    }

    private companion object {
        val PRINCIPALS = 1..5
        const val CANARY = "canary-798"
        const val PROBE = "pruefung"
        const val WRITTEN = "$CANARY-geschrieben"
        val sharedValues = mapOf("title" to "O", "area" to OPEN_AREA, "code" to SHARED_CODE, LABEL to "v")
    }
}
