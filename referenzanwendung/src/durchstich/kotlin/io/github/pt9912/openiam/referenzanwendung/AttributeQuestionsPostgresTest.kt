package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome.ALLOW
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome.DENY
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome.HIDE
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.MARK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.text
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Die Läufe (a) bis (e) aus `SEC-130` an der Basiskomposition mit einer eigenen, aufzeichnenden Umsetzung des
 * Policy-Ports. Sie erlaubt alles außer den Fragen zu A ([MARK]), die der Lauf festlegt, und nennt nichts geschützt.
 * T ist `title`. Der gespeicherte Wert von A und jeder neue Wert beginnen mit dem Canary.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AttributeQuestionsPostgresTest {
    private lateinit var test: ReadRightsFixture
    private lateinit var id: UUID
    private val caller by lazy { test.caller(emptySet()) }
    private val answers = mutableListOf<String>()

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        test = ReadRightsFixture("attribute_questions", work, own = true)
        id = test.create(ITEM, mapOf("title" to TITLE, MARK to CANARY))
        test.activate(ReadRights.rules(PACK, CANARY))
    }

    @AfterAll
    fun close() {
        if (::test.isInitialized) test.close()
    }

    /**
     * @spec SEC-130 (a) HIDE beim Lesen und DENY beim Schreiben
     * @spec SPEC-382 Nr. 9 a) und b) Fragen je Attribut an eine eigene Umsetzung
     * @spec LH-QA-07 Attribut ohne Leserecht
     */
    @Test
    fun `HIDE beim Lesen und DENY beim Schreiben lassen allein get ohne A zu`() = run(HIDE, DENY) {
        assertEquals(mapOf("title" to text(TITLE)), read())
        for (update in updates()) deniedByRead(update)
        denied { create() }
        denied { evaluate() }
        denied { select() }
    }

    /** @spec SEC-130 (b) DENY beim Lesen und beim Schreiben */
    @Test
    fun `DENY beim Lesen verweigert jeden Aufruf`() = run(DENY, DENY) {
        denied { read() }
        for (update in updates()) deniedByRead(update)
        denied { create() }
        denied { evaluate() }
        denied { select() }
    }

    /**
     * Der Lauf ändert O und stellt den gespeicherten Wert danach wieder her.
     * @spec SEC-130 (c) ALLOW beim Lesen und beim Schreiben
     */
    @Test
    fun `mit beiden Rechten gelingt jeder Aufruf`() = run(ALLOW, ALLOW, leaks = true, changes = true) {
        assertEquals(mapOf("title" to text(TITLE), MARK to text(CANARY)), read())
        assertEquals(listOf(PACK), evaluate())
        assertEquals(listOf(id), select())
        for (update in updates()) assertEquals(READ_THEN_WRITE, markQuestions { update() })
        create()
        test.change(ITEM, id, MARK to CANARY)
    }

    /** @spec SEC-130 (d) ALLOW beim Lesen und DENY beim Schreiben */
    @Test
    fun `ohne Schreibrecht gelingen allein die Leseaufrufe`() = run(ALLOW, DENY, leaks = true) {
        assertEquals(mapOf("title" to text(TITLE), MARK to text(CANARY)), read())
        assertEquals(listOf(PACK), evaluate())
        assertEquals(listOf(id), select())
        for (update in updates()) assertEquals(READ_THEN_WRITE, markQuestions { denied(update) })
        denied { create() }
    }

    /** @spec SEC-130 (e) HIDE beim Lesen und ALLOW beim Schreiben */
    @Test
    fun `das Schreibrecht ersetzt das Leserecht allein beim Anlegen`() = run(HIDE, ALLOW, creates = true) {
        assertEquals(mapOf("title" to text(TITLE)), read())
        for (update in updates()) deniedByRead(update)
        create()
        denied { evaluate() }
        denied { select() }
    }

    /**
     * Fährt [calls] mit [reading] und [writing] als Antwort zu A. Ohne [changes] bleibt O unverändert, ohne [creates]
     * und [changes] entsteht kein Objekt, ohne [leaks] nennt nichts den Canary.
     */
    private fun run(
        reading: Outcome, writing: Outcome, leaks: Boolean = false, changes: Boolean = false, creates: Boolean = false,
        calls: () -> Unit,
    ) {
        val stored = test.stored(ITEM, id)
        val before = test.rows()
        val audited = test.auditRows().size
        answers.clear()
        test.policy.answer = { view, request ->
            when {
                ReadRights.SETUP == request.call?.permissions -> ReadRights.decide(view, request)
                request.resource.attributeId != MARK -> ALLOW
                request.action == "attribute.read" -> reading
                else -> writing
            }
        }
        val outputs = try {
            recordOutputs(calls)
        } finally {
            test.policy.answer = ReadRights::decide
        }
        assertEquals(stored.properties, test.stored(ITEM, id).properties)
        if (!changes) assertEquals(stored.version, test.stored(ITEM, id).version)
        if (!changes && !creates) assertEquals(before, test.rows())
        assertTrue(answers.isNotEmpty())
        if (!leaks) {
            val found = (answers + outputs + test.auditRows().drop(audited)).filter { CANARY in it }
            assertEquals(emptyList<String>(), found)
        }
    }

    private fun read() = markQuestions(listOf(READ)) { answered(test.app.queries.get(caller, ITEM, id).properties) }

    /** `update` mit dem gespeicherten Wert, mit einem neuen und ohne Wert für A, je am geltenden Stand. */
    private fun updates(): List<() -> Unit> = listOf(CANARY, "$CANARY-neu", null).map { value ->
        {
            answered(test.app.commands.update(caller, ObjectUpdate(
                command(), ITEM, id, test.stored(ITEM, id).version, mapOf(MARK to value?.let(::text)),
            )))
        }
    }

    /** Die Anlage fragt für A allein `attribute.write`. */
    private fun create() = markQuestions(listOf(WRITE)) {
        val values = mapOf("title" to text("neu"), MARK to text("$CANARY-${command()}"))
        answered(test.app.commands.create(caller, ObjectCreation(command(), ITEM, values)))
    }

    private fun evaluate(): List<String> =
        answered(test.app.runtime.evaluate(caller, test.evaluation(PACK, id)).trace.matchedRuleIds)

    private fun select(): List<UUID> =
        answered(test.app.runtime.findByAttribute(caller, test.query(CANARY)).items.map { it.id })

    /** Jedes `update` endet an `attribute.read` für A, ohne `attribute.write` für A. */
    private fun deniedByRead(call: () -> Unit) = assertEquals(listOf(READ), markQuestions { denied(call) })

    private fun denied(call: () -> Unit) {
        val rejection = TenantIsolationFixture.rejection(call)
        assertEquals(TenantIsolationFixture.Rejection(ErrorCode.ACCESS_DENIED), rejection)
        answers += rejection.toString()
    }

    private fun <T> answered(result: T): T = result.also { answers += it.toString() }

    /** Führt [call] aus und verlangt [expected] als Fragen zu A, auch wenn [call] abweist. */
    private fun <T> markQuestions(expected: List<String>, call: () -> T): T {
        var result: Result<T>? = null
        assertEquals(expected, markQuestions { result = runCatching(call) })
        return checkNotNull(result).getOrThrow()
    }

    private fun markQuestions(call: () -> Unit): List<String> {
        val requests: List<PolicyRequest> = test.policy.during(call)
        assertFalse(requests.any { it.resource.explicit })
        return requests.filter { it.resource.attributeId == MARK }.map { it.action }
    }

    private companion object {
        const val CANARY = "canary-820"
        const val TITLE = "Titel"
        const val PACK = "direkt"
        const val READ = "attribute.read"
        const val WRITE = "attribute.write"
        val READ_THEN_WRITE = listOf(READ, WRITE)
    }
}
