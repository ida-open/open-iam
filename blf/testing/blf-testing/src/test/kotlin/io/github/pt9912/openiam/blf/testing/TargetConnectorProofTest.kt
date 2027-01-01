package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.InventoryCoverage
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import io.github.pt9912.openiam.blf.provisioning.api.WriteGuard
import io.github.pt9912.openiam.blf.provisioning.api.WriteOperation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/** Keine Zeile ist `PASS`, wenn der geprüfte Vorgang nicht lief: je Grund das Ergebnis der betroffenen Zeilen. */
class TargetConnectorProofTest {
    private fun ConnectorContractRun.results(check: ConnectorCheck, resourceClass: String = FakeConnectorWorld.RULE) =
        checkNotNull(evidence).rows.filter { it.row == check.label && it.resourceClass == resourceClass }

    private fun ConnectorContractRun.labels(result: RowResult) =
        checkNotNull(evidence).rows.filter { it.result == result }.map { it.row }.toSet()

    private fun omitted(run: ConnectorContractRun, check: ConnectorCheck, reason: String, resourceClass: String) {
        val rows = run.results(check, resourceClass)
        assertTrue(rows.isNotEmpty() && rows.all { it.result == RowResult.OMITTED }, "$rows")
        assertTrue(rows.any { reason in it.detail.orEmpty() }, "$rows")
    }

    /**
     * Liefert das Ziel Bestand und Einträge je auf einer Seite, lief kein Seitenwechsel: Die Zeilen sind `OMITTED`.
     *
     * @spec SPEC-682 Nr. 2 g)
     * @spec PTC-CT-04 Bestand auf einer Seite
     * @spec PTC-CT-01 Einträge auf einer Seite
     */
    @Test
    fun `ohne zweite Seite ist die Zeile zum Seitenwechsel entfallen`() {
        val run = FakeConnectorWorld(page = 100).run()
        run.report.assertPassed()
        for (name in listOf(FakeConnectorWorld.RULE, FakeConnectorWorld.GROUP)) {
            omitted(run, ConnectorCheck.INVENTORY_PAGES, "auf einer Seite", name)
        }
        omitted(run, ConnectorCheck.ENTRY_PAGE, "genannten Einträge auf einer Seite", FakeConnectorWorld.RULE)
        val regular = FakeConnectorWorld().run()
        assertTrue(regular.results(ConnectorCheck.INVENTORY_PAGES).all { it.result == RowResult.PASS })
        assertTrue(regular.results(ConnectorCheck.ENTRY_PAGE).any { it.result == RowResult.PASS })
        val early = FakeConnectorWorld(ConnectorDefect.NEVER_COMPLETE, page = 100).run()
        assertEquals(RowResult.FAIL, early.results(ConnectorCheck.INVENTORY_PAGES).single().result)
    }

    /**
     * Die Zahl der Objekte, die über eine Seite hinausgeht, nennt der Aufrufer.
     *
     * @spec SPEC-682 Nr. 2 g)
     */
    @Test
    fun `mit genug Objekten des Aufrufers läuft der Seitenwechsel`() {
        val world = FakeConnectorWorld(page = 6)
        val run = world.run(world.setup(classes = world.setup().classes.map { enlarged(it) }))
        run.report.assertPassed()
        assertEquals(RowResult.PASS, run.results(ConnectorCheck.INVENTORY_PAGES).single().result)
        omitted(world.run(), ConnectorCheck.INVENTORY_PAGES, "auf einer Seite", FakeConnectorWorld.RULE)
    }

    private fun enlarged(sample: ConnectorClassSample) = ConnectorClassSample(
        sample.resourceClass, sample.fields, sample.members, sample.lastMemberRemovable, sample.unlisted,
        sample.documentedFields, inventoryObjects = 7,
    )

    /** @spec SPEC-682 Nr. 2 g) Bestand mit PARTIAL */
    @Test
    fun `ein nie vollständiger Bestand belegt die Störung nicht`() {
        val partial = FakeConnectorWorld(ConnectorDefect.NEVER_COMPLETE, inventory = InventoryCoverage.PARTIAL).run()
        partial.report.assertPassed()
        omitted(partial, ConnectorCheck.INVENTORY_INCOMPLETE, "auch sonst unvollständig", FakeConnectorWorld.RULE)
        assertEquals(RowResult.PASS, partial.results(ConnectorCheck.INVENTORY_PAGES).single().result)
        val able = FakeConnectorWorld(inventory = InventoryCoverage.PARTIAL).run()
        assertEquals(RowResult.PASS, able.results(ConnectorCheck.INVENTORY_INCOMPLETE).single().result)
    }

    private val appliedChecks = listOf(ConnectorCheck.CREDENTIAL_APPLY, ConnectorCheck.CREDENTIAL_ERROR_APPLY)

    /**
     * Für jede Operation, die eine Klasse als einzige beschreibt, läuft ein schreibender Aufruf mit Zugangsdaten in der
     * Antwort und im Fehlertext; der Connector, der sie übernimmt, fällt dabei auf.
     *
     * @spec PTC-CT-05 Je einzig beschriebener Operation
     * @spec SPEC-682 Nr. 2 g)
     */
    @TestFactory
    fun `jede beschriebene Operation trägt die Prüfung der Zugangsdaten`(): List<DynamicTest> =
        Operation.entries.map { op ->
            dynamicTest(op.name) {
                val member = op in ConnectorCase.MEMBER_OPERATIONS
                val name = if (member) FakeConnectorWorld.GROUP else FakeConnectorWorld.RULE
                fun run(defect: ConnectorDefect?) =
                    if (member) FakeConnectorWorld(defect, groupOperations = setOf(op)).run()
                    else FakeConnectorWorld(defect, ruleOperations = setOf(op)).run()
                fun results(defect: ConnectorDefect?) =
                    run(defect).let { run -> appliedChecks.map { run.results(it, name).single().result } }
                val regular = run(null)
                regular.report.assertPassed()
                assertEquals(listOf(RowResult.PASS, RowResult.PASS), results(null))
                assertEquals(listOf(RowResult.FAIL, RowResult.FAIL), results(ConnectorDefect.CREDENTIAL_IN_APPLY))
                assertEquals(listOf(RowResult.PASS, RowResult.FAIL), results(ConnectorDefect.CREDENTIAL_IN_REASON))
            }
        }

    /**
     * Jeder Aufruf gilt einem Objekt, an dem die Operation etwas ändert: Ein zu entfernendes Mitglied steht am Ziel,
     * ein hinzuzufügendes nicht, ein zu aktivierendes Objekt ist inaktiv, ein zu deaktivierendes aktiv.
     *
     * @spec SPEC-682 Nr. 2 g) Operation, die am Objekt möglich ist
     */
    @TestFactory
    fun `jede Operation trifft ein Objekt, an dem sie möglich ist`(): List<DynamicTest> = listOf(
        Operation.ADD_MEMBER, Operation.REMOVE_MEMBER, Operation.DISABLE, Operation.ENABLE,
    ).map { op ->
        dynamicTest(op.name) {
            val member = op in ConnectorCase.MEMBER_OPERATIONS
            val name = if (member) FakeConnectorWorld.GROUP else FakeConnectorWorld.RULE
            val world = if (member) FakeConnectorWorld(groupOperations = setOf(op))
            else FakeConnectorWorld(ruleOperations = setOf(op))
            val possible = mutableListOf<Boolean>()
            val run = world.run {
                lateinit var target: ConnectorTargetAccess
                world.subject(access = { real -> real.also { target = it } }) { real ->
                    object : TargetConnector by real {
                        override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard) =
                            target.snapshot(operation.resource.resourceClass, operation.resource.externalKey).let {
                                val own = operation.op == op && operation.resource.resourceClass == name
                                if (own && it != null) possible += possible(operation, it)
                                real.apply(session, operation, guard)
                            }
                    }
                }
            }
            assertTrue(run.labels(RowResult.PASS).containsAll(appliedChecks.map { it.label }))
            assertTrue(possible.isNotEmpty() && possible.all { it }, "$possible")
        }
    }

    private fun possible(operation: WriteOperation, present: ConnectorTargetObject) = when (operation.op) {
        Operation.ADD_MEMBER -> operation.members.none { it in present.members }
        Operation.REMOVE_MEMBER -> present.members.containsAll(operation.members)
        else -> present.active == (operation.op == Operation.DISABLE)
    }

    /**
     * Ein Connector, der eine Sperre nimmt, unter ihr liest, einen Entwurf füllt und ihn übernimmt, besteht: Sperren
     * und Füllen zählen lesend, und verzögert wird allein die Übernahme. Weist die Sperre den Eingriff des Tests ab,
     * nennt es die Zeile. Ein abgelehntes Füllen trägt die Zugangsdaten ohne schreibenden Zielaufruf.
     *
     * @spec SPEC-682 Nr. 2 g) Eingriff unter einer Sperre
     * @spec PTC-CT-05 Zugangsdaten zum Füllen eines Entwurfs
     * @spec PTC-CT-12 Eingriff unter einer Sperre
     * @spec PTC-CT-22 Eingriff unter einer Sperre
     */
    @TestFactory
    fun `ein Connector mit Sperre und Entwurf besteht`(): List<DynamicTest> = FakeConcurrency.entries.map { way ->
        dynamicTest(way.name) {
            val run = FakeConnectorWorld(concurrency = way, locking = true).run()
            run.report.assertPassed()
            val passed = appliedChecks + ConnectorCheck.ENTRY_LIMIT + besideOthers + ConnectorCheck.CREATE_LATE
            assertTrue(run.labels(RowResult.PASS).containsAll(passed.map { it.label }))
            val rejected = checkNotNull(run.evidence).rows
                .filter { "wegen der Sperre abgewiesen" in it.detail.orEmpty() }
            val expected = (besideOthers + ConnectorCheck.CREATE_LATE).map { it.label }.toSet()
            assertEquals(expected, rejected.map { it.row }.toSet())
            assertTrue(rejected.all { it.result == RowResult.PASS }, "$rejected")
            val telling = FakeConnectorWorld(ConnectorDefect.CREDENTIAL_IN_WRITE_REASON, way, locking = true).run()
            assertEquals(setOf(ConnectorCheck.CREDENTIAL_ERROR_APPLY.label), telling.labels(RowResult.FAIL))
        }
    }

    /** @spec SPEC-682 Nr. 2 g) Klasse ohne mögliche Operation */
    @Test
    fun `ohne mögliche Operation entfallen die Zeilen zu apply`() {
        val run = FakeConnectorWorld(ruleOperations = emptySet()).run()
        run.report.assertPassed()
        for (check in appliedChecks) omitted(run, check, "ohne Operation", FakeConnectorWorld.RULE)
        omitted(run, ConnectorCheck.SECRET_WRITTEN, "ohne Operation", FakeConnectorWorld.RULE)
        omitted(run, ConnectorCheck.FIELD_WHEN_EMPTY, "UPDATE nicht beschrieben", FakeConnectorWorld.RULE)
        omitted(run, ConnectorCheck.SECRET_FIELD, "ohne Feld mit secret", FakeConnectorWorld.GROUP)
        omitted(run, ConnectorCheck.SECRET_WRITTEN, "ohne Feld mit secret", FakeConnectorWorld.GROUP)
    }

    /** Ein Feld mit `secret` schreibt auch eine Klasse, die es allein bei der Anlage setzt. */
    @Test
    fun `ein Feld mit secret wird auch bei der Anlage geprüft`() {
        val operations = setOf(Operation.CREATE)
        val results = listOf(null, ConnectorDefect.CREATE_WITHOUT_EFFECT).map { defect ->
            FakeConnectorWorld(defect, ruleOperations = operations).run().results(ConnectorCheck.SECRET_WRITTEN)
        }
        assertEquals(listOf(RowResult.PASS, RowResult.FAIL), results.map { it.single().result })
    }

    /** Hält je `apply` fest, welche Kennung das Testkit übergab. */
    private class Identities(private val real: TargetConnector) : TargetConnector by real {
        val passed = mutableListOf<WriteOperation>()

        override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard) =
            real.apply(session, operation, guard).also { passed += operation }
    }

    /**
     * Jedes `apply` nennt die zuletzt gelesene Kennung der Klasse mit `identityField`, bei `CREATE` und ohne
     * `identityField` keine.
     *
     * @spec SPEC-678 Nr. 1 Stabile Kennung in targetIdentity
     * @spec SPEC-682 Nr. 2 g)
     */
    @TestFactory
    fun `das Testkit übergibt die gelesene Kennung`(): List<DynamicTest> = listOf(true, false).map { tagged ->
        dynamicTest("VERSION_TAG=$tagged") {
            val world = FakeConnectorWorld(tagged = tagged)
            val seen = mutableListOf<Identities>()
            val run = world.run { world.subject { Identities(it).also(seen::add) } }
            run.report.assertPassed()
            val calls = seen.flatMap { it.passed }
            assertEquals(Operation.entries.toSet(), calls.map { it.op }.toSet())
            for (operation in calls) {
                val (_, _, resourceClass, key) = operation.resource
                val carries = resourceClass == FakeConnectorWorld.RULE && operation.op != Operation.CREATE
                assertEquals("id-$key".takeIf { carries }, operation.targetIdentity, "${operation.op}")
            }
        }
    }

    /** Ein Mittel mit einem Mangel und die Meldung der Zeilen, die es nicht ausführbar macht. */
    private class Flaw(
        val name: String,
        val message: String,
        val checks: Set<ConnectorCheck>,
        val locking: Boolean = false,
        val access: (ConnectorTargetAccess) -> ConnectorTargetAccess,
    )

    private abstract class Changed(private val real: ConnectorTargetAccess) : ConnectorTargetAccess by real

    private fun putting(change: (ConnectorTargetObject) -> ConnectorTargetObject) = { real: ConnectorTargetAccess ->
        object : Changed(real) {
            override fun put(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
                real.put(resourceClass, externalKey, change(content))
        }
    }

    private fun counting(change: (ConnectorTargetCalls) -> ConnectorTargetCalls) = { real: ConnectorTargetAccess ->
        object : Changed(real) {
            override fun calls() = change(real.calls())
        }
    }

    private fun intervening(result: ConnectorIntervention, effective: Boolean) = { real: ConnectorTargetAccess ->
        object : Changed(real) {
            override fun intervene(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
                result.also { if (effective) real.put(resourceClass, externalKey, content) }
        }
    }

    private fun announcing(scope: (ConnectorTargetAccess, () -> Unit) -> AutoCloseable) =
        { real: ConnectorTargetAccess ->
            object : Changed(real) {
                override fun beforeNextLock(action: () -> Unit) = scope(real, action)
            }
        }

    private val besideOthers = setOf(ConnectorCheck.CHANGE_BETWEEN, ConnectorCheck.CREATE_BETWEEN)
    private val beforeLock = setOf(ConnectorCheck.CHANGE_BEFORE_LOCK, ConnectorCheck.CREATE_BEFORE_LOCK)
    private val put = "Das Mittel put setzt nicht den verlangten Inhalt"
    private val delayed = "Die Störung führt den Aufruf nicht erst mit ihrem Ende aus"

    private val uncarried = "Die Störung versieht nicht jede Antwort des Ziels mit Zugangsdaten"
    private val answers =
        setOf(ConnectorCheck.CREDENTIAL_READ, ConnectorCheck.CREDENTIAL_LIST, ConnectorCheck.CREDENTIAL_APPLY)
    private val refusals = setOf(
        ConnectorCheck.CREDENTIAL_ERROR_READ, ConnectorCheck.CREDENTIAL_ERROR_LIST,
        ConnectorCheck.CREDENTIAL_ERROR_APPLY,
    )

    private val flaws = listOf(
        Flaw(
            "put verliert das doppelte Vorkommen", put, setOf(ConnectorCheck.DUPLICATE_ENTRY),
            access = putting { content ->
                content.copy(fields = content.fields.mapValues { it.value.distinct() })
            },
        ),
        Flaw(
            "put verliert das Feld außerhalb des Deskriptors", put,
            setOf(ConnectorCheck.UNLISTED_FIELD, ConnectorCheck.CREATE_AFTER_READ),
            access = putting { it.copy(unlisted = emptyMap()) },
        ),
        Flaw(
            "put setzt jedes Objekt aktiv", put,
            setOf(
                ConnectorCheck.OPERATION, ConnectorCheck.CREDENTIAL_APPLY, ConnectorCheck.CREDENTIAL_ERROR_APPLY,
                ConnectorCheck.CREATE_AFTER_READ,
            ),
            access = putting { it.copy(active = true) },
        ),
        Flaw(
            "put verliert Mitglieder", put,
            answers + refusals + setOf(
                ConnectorCheck.OPERATION, ConnectorCheck.LAST_MEMBER, ConnectorCheck.MEMBERS_WHEN_EMPTY,
                ConnectorCheck.ADD_ONE_MEMBER, ConnectorCheck.REMOVE_ONE_MEMBER, ConnectorCheck.CHANGE_BETWEEN,
                ConnectorCheck.CHANGE_BEFORE_LOCK, ConnectorCheck.CREATE_AFTER_READ,
            ),
            access = putting { it.copy(members = emptySet()) },
        ),
        Flaw(
            "calls zählt nicht lesend", "calls zählt einen lesenden Zielaufruf nicht",
            setOf(ConnectorCheck.UNDESCRIBED), access = counting { it.copy(reading = 0) },
        ),
        Flaw(
            "calls zählt nicht schreibend", "calls zählt einen schreibenden Zielaufruf nicht",
            setOf(ConnectorCheck.ENTRY_LIMIT), access = counting { it.copy(writing = 0) },
        ),
        Flaw(
            "keine Antwort trägt Zugangsdaten", uncarried, answers + refusals,
            access = counting { it.copy(withCredential = 0) },
        ),
        Flaw(
            "intervene wirkt nicht", "Das Mittel intervene setzt nicht den verlangten Inhalt",
            besideOthers + ConnectorCheck.CREATE_LATE,
            access = intervening(ConnectorIntervention.EFFECTIVE, effective = false),
        ),
        Flaw(
            "intervene meldet eine Abweisung trotz Wirkung", "meldet eine Abweisung, der Inhalt ist aber ein anderer",
            besideOthers + ConnectorCheck.CREATE_LATE,
            access = intervening(ConnectorIntervention.LOCKED_OUT, effective = true),
        ),
        Flaw(
            "beforeNextLock löst nicht aus", "Das Mittel beforeNextLock löst vor der Sperre nicht aus", beforeLock,
            locking = true, announcing { _, _ -> AutoCloseable {} },
        ),
        Flaw(
            "beforeNextLock löst erst unter der Sperre aus", "Der Eingriff vor der Sperre ist abgewiesen", beforeLock,
            locking = true, announcing { real, action -> real.beforeNextWrite(action) },
        ),
        Flaw("ein abgewiesener Aufruf trägt keine Zugangsdaten", uncarried, refusals) { real ->
            var missing = 0
            object : Changed(real) {
                override fun exposeCredential(refused: IntRange) =
                    real.exposeCredential(refused).also { missing = if (refused.isEmpty()) 0 else 1 }

                override fun calls() = real.calls().let { it.copy(withCredential = it.withCredential - missing) }
            }
        },
        Flaw(
            "exposeCredential weist nichts ab", "Die Störung weist die Zielaufrufe nicht ab",
            setOf(ConnectorCheck.CREDENTIAL_ERROR_APPLY),
        ) { real ->
            object : Changed(real) {
                override fun exposeCredential(refused: IntRange) = real.exposeCredential(IntRange.EMPTY)
            }
        },
        Flaw("die verzögerte Anlage wirkt nie", delayed, setOf(ConnectorCheck.CREATE_LATE)) { real ->
            var hidden: String? = null
            object : Changed(real) {
                override fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?): AutoCloseable {
                    if (fault == ConnectorFault.WRITE_DELAYED) hidden = externalKey
                    return real.impose(fault, resourceClass, externalKey)
                }

                override fun snapshot(resourceClass: String, externalKey: String) =
                    real.snapshot(resourceClass, externalKey).takeUnless { externalKey == hidden }
            }
        },
        Flaw("die verzögerte Anlage wirkt sofort", delayed, setOf(ConnectorCheck.CREATE_LATE)) { real ->
            var early: AutoCloseable? = null
            object : Changed(real) {
                override fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?) =
                    real.impose(fault, resourceClass, externalKey).also {
                        if (fault == ConnectorFault.WRITE_DELAYED) early = it
                    }

                override fun snapshot(resourceClass: String, externalKey: String): ConnectorTargetObject? {
                    early?.also { early = null }?.close()
                    return real.snapshot(resourceClass, externalKey)
                }
            }
        },
    )

    /**
     * Ein Mittel, das den verlangten Stand nicht setzt, einen Aufruf nicht zählt oder eine Störung nicht herstellt,
     * macht genau die Zeilen `ERROR`, die darauf beruhen, nie `PASS`.
     *
     * @spec SPEC-682 Nr. 2 g)
     */
    @TestFactory
    fun `ein Mittel ohne Wirkung ist ERROR`(): List<DynamicTest> = flaws.map { flaw ->
        dynamicTest(flaw.name) {
            val world = FakeConnectorWorld(locking = flaw.locking)
            val run = world.run { world.subject(access = flaw.access) }
            val rows = checkNotNull(run.evidence).rows.filter { it.result == RowResult.ERROR }
            assertEquals(flaw.checks.map { it.label }.toSet(), rows.map { it.row }.toSet(), "$rows")
            assertTrue(rows.all { flaw.message in it.detail.orEmpty() }, "$rows")
        }
    }

    /** Ein belegter Schlüssel aus `newKey` trägt keine Anlage. */
    @Test
    fun `ein belegter Schlüssel ist ERROR`() {
        val world = FakeConnectorWorld()
        val run = world.run {
            world.subject(access = { real ->
                object : Changed(real) {
                    override fun newKey(resourceClass: String) = "belegt".also {
                        val content = ConnectorTargetObject(emptyMap(), emptySet(), active = true)
                        real.put(resourceClass, it, content)
                    }
                }
            })
        }
        val rows = run.results(ConnectorCheck.OPERATION)
        assertTrue(rows.all { it.result == RowResult.ERROR }, "$rows")
        assertTrue(rows.all { "newKey nennt einen belegten Schlüssel" in it.detail.orEmpty() }, "$rows")
    }

    /** Zwei gleiche Einträge oder zwei eingesetzte Werte eines Felds belegten keine Änderung. */
    @Test
    fun `gleiche Beispielwerte weist der Prüfaufbau ab`() {
        val (one, other) = listOf("a", "b").map { TypedValue.Text(it) }
        assertThrows(IllegalArgumentException::class.java) { ConnectorFieldSample("f", one, one) }
        assertThrows(IllegalArgumentException::class.java) {
            ConnectorFieldSample("f", one, other, insertedForAll = one, insertedForNone = other)
        }
    }

    private val carriers = listOf<Pair<String, () -> Throwable>>(
        "IllegalStateException" to { IllegalStateException("synthetisch") },
        "ContractViolation" to { ContractViolation("synthetisch") },
        "LinkageError" to { LinkageError("synthetisch") },
    )

    private class Lazy(private val failure: () -> Throwable) : AbstractSet<String>() {
        override val size: Int get() = throw failure()

        override fun iterator(): Iterator<String> = throw failure()
    }

    private fun lazyConnector(real: TargetConnector, from: String, failure: () -> Throwable) =
        object : TargetConnector by real {
            override fun read(session: TargetSession, resource: ResourceRef): ReadResult {
                val result = real.read(session, resource)
                if (from != "read" || result !is ReadResult.Found) return result
                return result.copy(members = Lazy(failure))
            }

            override fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage {
                val page = real.list(session, resourceClass, cursor)
                if (from != "list" || page !is InventoryPage.Page) return page
                return page.copy(items = object : AbstractList<Nothing>() {
                    override val size: Int get() = throw failure()

                    override fun get(index: Int): Nothing = throw failure()
                })
            }
        }

    private fun lazySnapshot(real: ConnectorTargetAccess, failure: () -> Throwable) = object : Changed(real) {
        override fun snapshot(resourceClass: String, externalKey: String) =
            real.snapshot(resourceClass, externalKey)?.copy(members = Lazy(failure))
    }

    /**
     * Eine Ausnahme aus einer träge gebildeten Menge der Antwort von `read`, von `list` oder eines Mittels macht die
     * Zeile `ERROR`, gleich welche Klasse sie hat, und nennt `Prüfaufbau` und die Stelle.
     *
     * @spec SPEC-087 Ausnahme beim Auswerten einer Antwort von TargetConnector
     * @spec SPEC-682 Nr. 2 f)
     */
    @TestFactory
    fun `eine Ausnahme beim Auswerten einer Antwort ist ERROR`(): List<DynamicTest> = listOf(
        "read" to ConnectorCheck.OPERATION, "list" to ConnectorCheck.INVENTORY_PAGES,
        "snapshot" to ConnectorCheck.FIELD_READ,
    ).flatMap { (from, check) ->
        carriers.map { (name, failure) ->
            dynamicTest("$name aus $from") {
                val world = FakeConnectorWorld()
                val run = world.run {
                    if (from == "snapshot") world.subject(access = { lazySnapshot(it, failure) })
                    else world.subject { lazyConnector(it, from, failure) }
                }
                assertTrue(run.results(check).any { it.result == RowResult.ERROR })
                assertEquals(emptySet<String>(), run.labels(RowResult.FAIL))
                val rows = checkNotNull(run.evidence).rows.filter { it.result == RowResult.ERROR }
                assertTrue(rows.all { it.detail.orEmpty().startsWith("Prüfaufbau: $name in ") }, "$rows")
                assertTrue(rows.none { "synthetisch" in it.detail.orEmpty() }, "$rows")
            }
        }
    }
}
