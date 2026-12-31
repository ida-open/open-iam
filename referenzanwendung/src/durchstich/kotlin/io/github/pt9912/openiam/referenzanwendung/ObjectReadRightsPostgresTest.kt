package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationCreation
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
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.OPEN_AREA
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.SECRET
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationModel.SHARED_CODE
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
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
 * Teilmenge mit O, (3) keines, (4) allein O ohne das geschützte Attribut A.
 *
 * O trägt den Canary allein, solange ein Principal ohne Leserecht an A handelt. Jeder Fall aktiviert sein Modell mit
 * eigener `version`, sammelt Antworten, Text der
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
     * Grenze: Das Modell nennt A stets in `protectedAttributes`; ein Verbot ohne Eintrag prüft der Fall nicht.
     * @spec SEC-29 (a) HIDE und DENY für das geschützte Attribut
     * @spec SPEC-126 HIDE und DENY beim Lesen
     * @spec SPEC-385 Nr. 7 a) onDenied beim Lesen
     */
    @Test
    fun `das geschützte Attribut fehlt oder verweigert je nach Festlegung`() = withoutCanary {
        for ((version, onDenied) in listOf("2" to "HIDE", "3" to "DENY")) {
            test.activate(A, TenantIsolationModel.policy(version, onDenied))
            write(SECRET to CANARY)
            assertRestricted(onDenied)
            write(SECRET to RELEASED)
            assertRestricted(onDenied)
            val complete = sharedValues + (SECRET to RELEASED)
            for (number in listOf(1, 2, 5)) assertEquals(complete, read(number, ITEM, shared))
        }
        write(SECRET to CANARY)
    }

    private fun assertRestricted(onDenied: String) {
        assertDenied { read(3, ITEM, shared) }
        if (onDenied == "HIDE") assertEquals(sharedValues, read(4, ITEM, shared))
        else assertDenied { read(4, ITEM, shared) }
    }

    /**
     * Grenze: Das Modell nennt A in `protectedAttributes`; ein Verbot ohne Eintrag prüft der Fall nicht.
     * @spec SEC-29 (b) geschütztes Attribut allein, zusammen mit einem erlaubten und erlaubtes Attribut allein
     * @spec SPEC-385 Nr. 7 a) Schreiben ohne Erlaubnis für das Attribut
     */
    @Test
    fun `ohne Erlaubnis bleibt das geschützte Attribut unverändert`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("4"))
        for (number in PRINCIPALS) {
            val version = version()
            assertDenied { change(number, version, SECRET to WRITTEN) }
            assertDenied { change(number, version, SECRET to WRITTEN, "title" to "verworfen") }
            assertEquals(version, version())
            assertEquals(version + 1, change(number, version, "title" to "von $number"))
            assertEquals(CANARY to "von $number", values(stored()).let { it[SECRET] to it["title"] })
        }
        write("title" to sharedValues.getValue("title"))
    }

    /** @spec SEC-29 (c) Objekt eines Typs ohne Regel im Modell */
    @Test
    fun `ein Typ ohne Regel ist für niemanden lesbar`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("5"))
        val unruled = test.seed(A, UNRULED, mapOf("title" to CANARY))
        for (number in PRINCIPALS) assertDenied { read(number, UNRULED, unruled) }
    }

    /**
     * @spec SEC-29 (d) nicht vorhandene Kennung und nicht lesbares Objekt
     * @spec SPEC-126 OBJECT_NOT_FOUND allein bei Leserecht für den Typ
     */
    @Test
    fun `allein wer den Typ lesen darf erfährt vom fehlenden Objekt`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("6"))
        val hidden = test.seed(A, ITEM, mapOf("title" to CANARY, "area" to "Y"))
        val closed = test.seed(A, CLOSED, mapOf("title" to CANARY))
        for (number in listOf(1, 5)) {
            assertEquals(ErrorCode.OBJECT_NOT_FOUND, rejected { read(number, ITEM, UUID.randomUUID()) }.code)
            assertDenied { read(number, CLOSED, closed) }
        }
        for (number in listOf(2, 3, 4)) {
            val absent = assertDenied { read(number, ITEM, UUID.randomUUID()) }
            assertEquals(absent, assertDenied { read(number, ITEM, hidden) })
        }
    }

    /**
     * Quelle und Ziele gehören zu eigenen Typen. Jeder Principal liest und verknüpft die offenen und löscht Ziele.
     * @spec SEC-29 (e) Relation auf fehlendes und verborgenes Ziel, Löschen bei lesbarer und verborgener Quelle
     * @spec SPEC-126 RELATION_INVALID und OBJECT_REFERENCED ohne Aussage über nicht lesbare Objekte
     */
    @Test
    fun `verborgene Enden ändern weder Code noch Text der Abweisung`() = withoutCanary {
        test.activate(A, TenantIsolationModel.policy("7"))
        for (number in PRINCIPALS) {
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
            assertEquals(ErrorCode.RELATION_INVALID, absent.code)
            assertEquals(absent, rejected { relate(number, source, hiddenTarget) })
            relate(number, source, linked)

            val referenced = rejected { delete(number, byOpen) }
            assertEquals(ErrorCode.OBJECT_REFERENCED, referenced.code)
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
        rejected(call).also { assertEquals(ErrorCode.ACCESS_DENIED, it.code) }

    private fun rejected(call: () -> Unit): Rejection {
        val before = test.rows()
        val rejection = TenantIsolationFixture.rejection(call)
        assertEquals(before, test.rows())
        answers += rejection.toString()
        return rejection
    }

    /**
     * Antworten, Abweisungen, Ereignisse, Audit und Ausgaben von [work] nennen den Canary nicht.
     * @spec SEC-29 (g) Antworten, Ereignisse, Fehlermeldungen und Ausgaben ohne Canary, keine Wirkung einer Abweisung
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
        const val WRITTEN = "$CANARY-geschrieben"
        const val RELEASED = "freigegeben"
        val sharedValues = mapOf("title" to "O", "area" to OPEN_AREA, "code" to SHARED_CODE)
    }
}
