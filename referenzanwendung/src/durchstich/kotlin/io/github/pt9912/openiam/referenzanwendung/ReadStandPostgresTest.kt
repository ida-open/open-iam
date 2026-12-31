package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.referenzanwendung.ReadRights.OPEN
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_TARGET
import io.github.pt9912.openiam.referenzanwendung.ReadRights.SECRET
import io.github.pt9912.openiam.referenzanwendung.ReadRights.SETUP
import io.github.pt9912.openiam.referenzanwendung.ReadRights.WRITE
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.MARK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.STATUS
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.TARGET
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.text
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * `SEC-132` an der Basiskomposition mit einem einzigen Objekt O, das auf ein Ziel zeigt. Ohne `a-lesen` ist A ([MARK])
 * allein bei `offen` lesbar, ohne `ziel-lesen` auch das Ziel ([ReadRights.decideByStatus]).
 *
 * Die eigene Umsetzung hält den Aufruf an seiner letzten Frage an. Mit dem Mandantenmodell hält ihn die erste Anweisung
 * an, die das geänderte Objekt unter dem Rechtezähler liest. S ([STATUS]) ist dort rechterelevant.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ReadStandPostgresTest {
    private val worlds = mutableListOf<World>()

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        for (own in listOf(true, false)) {
            val test = ReadRightsFixture("read_stand_$own", work.resolve("$own").also { it.toFile().mkdir() }, own)
            if (own) test.policy.answer = ReadRights::decideByStatus else test.activate(ReadRights.modelByStatus("1"))
            worlds += World(test)
        }
    }

    @AfterAll
    fun close() = worlds.forEach { it.test.close() }

    /**
     * @spec SEC-132 (a) get
     * @spec SPEC-382 Nr. 10 a) Entscheidung und Antwort aus einem Lesestand
     */
    @Test
    fun `get antwortet ganz nach dem Stand vor der Änderung`() = eachDirection(ITEM) { opened ->
        val before = if (opened) null else OLD
        stand({ test.app.queries.get(reader(), ITEM, id).properties.let { it[STATUS] to it[MARK] } },
            text(if (opened) SECRET else OPEN) to before?.let(::text),
            text(if (opened) OPEN else SECRET) to if (opened) text(NEW) else null)
    }

    /**
     * @spec SEC-132 (a) Gleichheitsauswahl über A
     * @spec SPEC-238 Nr. 3 c) Lesestand der Auswahl
     */
    @Test
    fun `die Gleichheitsauswahl sucht im Stand ihrer Entscheidungen`() = eachDirection(ITEM) { opened ->
        for (value in listOf(OLD, NEW)) {
            stand({ test.app.runtime.findByAttribute(reader(), test.query(value)).items.map { it.id } },
                if (opened) DENIED else listOf(id).filter { value == OLD },
                if (opened) listOf(id).filter { value == NEW } else DENIED)
            reset(ITEM, opened)
        }
    }

    /**
     * @spec SEC-132 (a) evaluate und validate mit einer Regel über A an O und an einem Objekt am Ende eines Pfads
     * @spec SPEC-456 Nr. 1 Lesestand der Laufzeit
     */
    @Test
    fun `evaluate und validate rechnen mit dem Stand ihrer Entscheidungen`() {
        for (type in listOf(ITEM, TARGET)) eachDirection(type) { opened ->
            val pack = if (type == ITEM) DIRECT else PATH
            stand({ test.app.runtime.evaluate(reader(READ_TARGET), test.evaluation(pack, id)).trace.matchedRuleIds },
                if (opened) DENIED else listOf(pack), if (opened) emptyList<String>() else DENIED)
        }
        eachDirection(ITEM) { opened ->
            val proposal = test.validation(id).copy(properties = mapOf("title" to text(REJECTED)))
            stand({ test.app.runtime.validate(reader(), proposal).rejections.map { it.ruleId } },
                if (opened) DENIED else listOf(REJECTION), if (opened) emptyList<String>() else DENIED)
        }
    }

    /**
     * @spec SEC-132 (a) getRelation und listRelations
     * @spec SPEC-440 Nr. 4 a) Lesestand der Objektports
     */
    @Test
    fun `die Lesbarkeit des Ziels folgt dem Stand vor der Änderung`() = eachDirection(TARGET) { opened ->
        stand({ test.app.queries.getRelation(reader(), LINK, relation).relationId },
            if (opened) DENIED else relation, if (opened) relation else DENIED, last = "object.read")
        reset(TARGET, opened)
        val listed = listOf(relation)
        stand({
            test.app.queries.listRelations(reader(), RelationQuery(LINK, sourceId = id)).items.map { it.relationId }
        }, if (opened) emptyList() else listed, if (opened) listed else emptyList<UUID>(), last = "object.read")
    }

    /**
     * @spec SEC-132 (a) eine nicht rechterelevante Änderung wartet auch mit dem Modell nicht
     * @spec SPEC-382 Nr. 10 b) keine Sperre einer Objektzeile
     */
    @Test
    fun `eine nicht rechterelevante Änderung wird während des Aufrufs bestätigt`() = each {
        reset(ITEM, opened = false)
        changed = ITEM
        change = { test.change(ITEM, id, "title" to "neu-${command()}") }
        val before = test.stored(ITEM, id).properties["title"]
        val answer = held(waits = false) { test.app.queries.get(reader(), ITEM, id).properties["title"] }
        assertEquals(before, answer)
        assertTrue(before != test.stored(ITEM, id).properties["title"])
    }

    /**
     * @spec SEC-132 (b) `update` von A gegen eine Änderung von S
     * @spec SPEC-382 Nr. 10 d) Reihenfolge zweier Schreibender
     */
    @Test
    fun `eine Änderung des Status wartet auf das update`() = each {
        reset(ITEM, opened = false)
        changed = ITEM
        val version = test.stored(ITEM, id).version
        change = {
            test.app.commands.update(test.caller(SETUP, "aufbau"),
                ObjectUpdate(command(), ITEM, id, version + 1, mapOf(STATUS to text(SECRET))))
        }
        val own = "zwischen-${command()}"
        held(waits = true, rights = !test.own, last = { it.action == "attribute.write" }) {
            test.app.commands.update(reader(), ObjectUpdate(command(), ITEM, id, version, mapOf(MARK to text(own))))
        }
        assertEquals(listOf(text(own), text(SECRET)),
            test.stored(ITEM, id).properties.let { listOf(it[MARK], it[STATUS]) })
    }

    /**
     * @spec SEC-132 (c) Wiederholung nach der bestätigten Änderung von S
     * @spec SPEC-443 Nr. 4 Berechtigung der Wiederholung nach dem geltenden Stand
     */
    @Test
    fun `die Wiederholung entscheidet nach dem geltenden Status`() = each {
        changed = ITEM
        change = { test.change(ITEM, id, STATUS to SECRET) }
        for (afterLock in listOf(false, true)) if (test.own || !afterLock) {
            reset(ITEM, opened = false)
            val command = ObjectUpdate(command(), ITEM, id, test.stored(ITEM, id).version,
                mapOf(MARK to text("wiederholt-${command()}")))
            val first = test.app.commands.update(reader(), command)
            assertEquals(first, test.app.commands.update(reader(), command))
            val repeat = { test.app.commands.update(reader(), command) }
            val answer = if (afterLock) held(waits = false, last = { it.action == "object.read" }, call = repeat)
            else beforeLease(repeat)
            assertEquals(DENIED, answer)
        }
    }

    /**
     * Die offene Transaktion hat den Rechtezähler erhöht. Eine zweite geliehene Verbindung scheitert am Fall, bevor sie
     * an der Sperre warten kann.
     * @spec SEC-132 Aufruf im Faden einer offenen Transaktion
     * @spec SPEC-441 Nr. 2 b) keine verschachtelte Transaktion über eine andere Instanz
     */
    @Test
    fun `ein Aufruf im Faden einer offenen Transaktion endet sofort`() = each {
        reset(ITEM, opened = false)
        val update = ObjectUpdate(command(), ITEM, id, test.stored(ITEM, id).version, mapOf("title" to text("Titel")))
        val calls = listOf<() -> Any?>(
            { test.app.queries.get(reader(), ITEM, id) },
            { test.app.runtime.findByAttribute(reader(), test.query(OLD)) },
            { test.app.runtime.evaluate(reader(), test.evaluation(DIRECT, id)) },
            { test.app.commands.update(reader(), update) },
            { test.app.unitOfWork.execute(test.scope) {} },
        )
        test.app.unitOfWork.execute(test.scope) { tx ->
            PostgresCounterStore().lock(tx, test.tenant, CounterKey.Rights, CounterMode.ADVANCE, null)
            test.onLease = { throw AssertionError("Der verschachtelte Aufruf leiht eine Verbindung") }
            try {
                for (call in calls) assertThrows<IllegalStateException> { call() }
            } finally {
                test.onLease = {}
            }
        }
        for (call in calls) call()
    }

    private fun each(case: World.() -> Unit) = worlds.forEach { world ->
        try {
            world.case()
        } catch (failure: Throwable) {
            throw AssertionError("eigene Umsetzung: ${world.test.own}: ${failure.message}", failure)
        }
    }

    /** Beide Richtungen am Objekt des Typs [type]: `true` ist `geheim` nach `offen`. */
    private fun eachDirection(type: String, case: World.(opened: Boolean) -> Unit) = each {
        for (opened in listOf(true, false)) {
            reset(type, opened)
            case(opened)
        }
    }

    /** Ein Mandant mit O, seinem Ziel und den Paketen, deren Regeln A lesen. */
    private class World(val test: ReadRightsFixture) {
        val id = test.create(ITEM, mapOf("title" to "Titel", STATUS to OPEN, MARK to OLD))
        val target = test.create(TARGET, mapOf("title" to "Ziel", STATUS to OPEN, MARK to OLD))
        val relation: UUID = test.app.commands.createRelation(
            test.caller(SETUP), RelationCreation(command(), LINK, id, target),
        ).relationId
        var changed = ITEM
        var change: () -> Unit = {}

        init {
            test.activate(ReadRights.rules(DIRECT, OLD))
            test.activate(ReadRights.rules(PATH, OLD, LINK))
            test.activate(ReadRights.rejection(REJECTION, OLD, REJECTED))
        }

        fun reader(vararg more: String) = test.caller(setOf(WRITE, READ_ITEM) + more, "leser")

        private fun subject() = if (changed == ITEM) id else target

        /** Stellt den Ausgangsstand her; die Änderung des Falls kehrt S um und setzt A auf [NEW]. */
        fun reset(type: String, opened: Boolean) {
            changed = type
            for ((other, key) in listOf(ITEM to id, TARGET to target)) {
                val secret = other == type && opened
                val wanted = mapOf(STATUS to if (secret) SECRET else OPEN, MARK to OLD)
                val stored = test.stored(other, key).properties
                if (wanted.any { (name, value) -> stored[name] != text(value) }) {
                    test.change(other, key, *wanted.toList().toTypedArray())
                }
            }
            change = { test.change(type, subject(), STATUS to if (opened) OPEN else SECRET, MARK to NEW) }
        }

        /** Der angehaltene [call] antwortet [before], der nächste nach der Änderung [after]. */
        fun stand(call: () -> Any?, before: Any?, after: Any?, last: String = "attribute.read") {
            assertEquals(before, held(waits = !test.own, last = { it.action == last }, call = call))
            assertEquals(after, answer(call))
        }

        /**
         * Hält [call] an und führt [change] in einem zweiten Faden aus. Mit [waits] wartet die Änderung auf das Ende von
         * [call], mit [rights] am Rechtezähler; sonst wird sie bestätigt, während [call] angehalten ist.
         */
        fun held(
            waits: Boolean, rights: Boolean = true,
            last: (PolicyRequest) -> Boolean = { it.action == "attribute.read" },
            call: () -> Any?,
        ): Any? {
            val halt = if (test.own) policyHalt(last) else statementHalt()
            val answer = inThread(READER) { answer(call) }
            val second: CompletableFuture<Any?>
            try {
                halt.await()
                second = inThread("aenderung", change)
                if (waits) {
                    assertEquals(rights, "rights:" in test.awaitBlocked())
                    assertFalse(second.isDone)
                } else {
                    second.get(LIMIT, TimeUnit.SECONDS)
                }
                assertFalse(answer.isDone)
            } finally {
                halt.resume()
                test.policy.before = {}
                test.statements = null
            }
            second.get(LIMIT, TimeUnit.SECONDS)
            return answer.get(LIMIT, TimeUnit.SECONDS)
        }

        /** [change] wird bestätigt, bevor [call] seine Verbindung erhält und damit den Rechtezähler sperrt. */
        fun beforeLease(call: () -> Any?): Any? {
            var pending = true
            test.onLease = {
                if (pending) {
                    pending = false
                    inThread("aenderung", change).get(LIMIT, TimeUnit.SECONDS)
                }
            }
            try {
                return answer(call).also { assertFalse(pending) }
            } finally {
                test.onLease = {}
            }
        }

        private fun policyHalt(last: (PolicyRequest) -> Boolean): Halt {
            val reached = CountDownLatch(1)
            val release = CountDownLatch(1)
            test.policy.before = { request ->
                val asked = Thread.currentThread().name == READER && request.resource.objectId == subject() &&
                    request.resource.attributeId in setOf(null, MARK) && last(request)
                if (asked && reached.count > 0) {
                    reached.countDown()
                    check(release.await(LIMIT, TimeUnit.SECONDS)) { "Der Haltepunkt wird nicht freigegeben" }
                }
            }
            return Halt({ assertTrue(reached.await(LIMIT, TimeUnit.SECONDS), "Die Frage bleibt aus") }, release::countDown)
        }

        private fun statementHalt(): Halt {
            val subject = subject().toString()
            val halt = Sperrhalt({ _, mode, values ->
                Thread.currentThread().name == READER && mode != null && values.any { it.toString() == subject }
            }).armed()
            test.statements = halt
            return Halt(halt::await, halt::resume)
        }

        private fun answer(call: () -> Any?): Any? = try {
            call()
        } catch (failure: BlfException) {
            failure.code
        }

        private fun inThread(name: String, work: () -> Any?) = CompletableFuture<Any?>().also { result ->
            thread(name = name, isDaemon = true) {
                try {
                    result.complete(work())
                } catch (failure: Throwable) {
                    result.completeExceptionally(failure)
                }
            }
        }
    }

    private class Halt(val await: () -> Unit, val resume: () -> Unit)

    private companion object {
        const val OLD = "canary-alt"
        const val NEW = "canary-neu"
        const val DIRECT = "direkt"
        const val PATH = "pfad"
        const val REJECTION = "abweisung"
        const val REJECTED = "abgewiesen"
        const val READER = "leser"
        const val LIMIT = 20L
        val DENIED = ErrorCode.ACCESS_DENIED
    }
}
