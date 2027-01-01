package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorDescriptor
import io.github.pt9912.openiam.blf.provisioning.api.EmptyMeaning
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadAfterWrite
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.RetrySafety
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import io.github.pt9912.openiam.blf.provisioning.api.WriteGuard
import io.github.pt9912.openiam.blf.provisioning.api.WriteOperation
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/** Läufe der Fälle von `TargetConnector` gegen den Fake-Connector und die Regeln für Zeile, Fall und Nachweis. */
class TargetConnectorContractTest {
    private fun ConnectorContractRun.rows(check: ConnectorCheck, resourceClass: String? = null, field: String? = null) =
        checkNotNull(evidence).rows.filter {
            it.row == check.label && (resourceClass == null || it.resourceClass == resourceClass) &&
                (field == null || it.field == field)
        }

    private fun ConnectorContractRun.case(fixtureId: String) = report.cases.single { it.fixtureId == fixtureId }

    /**
     * Ein Connector, der bedingt schreibt, einer, der nach einem Konflikt neu liest, und einer ohne Versionsstand
     * bestehen jeden Fall; ohne `VERSION_TAG` entfällt die Änderung zwischen Lesen und Schreiben mit Grund.
     *
     * @spec SPEC-682 Nr. 2 c)
     * @spec PTC-CT-12 Ohne VERSION_TAG entfällt die Zeile
     */
    @TestFactory
    fun `jede zulässige Bauform besteht jeden Fall`(): List<DynamicTest> = listOf(
        FakeConnectorWorld(concurrency = FakeConcurrency.CONDITIONAL_WRITE) to RowResult.PASS,
        FakeConnectorWorld(concurrency = FakeConcurrency.READ_AGAIN) to RowResult.PASS,
        FakeConnectorWorld(tagged = false) to RowResult.OMITTED,
    ).mapIndexed { index, (world, between) ->
        dynamicTest("Bauform $index") {
            val run = world.run()
            run.report.assertPassed()
            val rows = run.rows(ConnectorCheck.CHANGE_BETWEEN, FakeConnectorWorld.GROUP)
            assertEquals(List(2) { between }, rows.map { it.result })
            assertTrue(rows.all { it.detail.isNullOrBlank() == (between == RowResult.PASS) })
        }
    }

    /**
     * Der Nachweis nennt Connector und Kontext und keine Garantie, auch wenn der Deskriptor mehr angibt.
     *
     * @spec SPEC-682 Nr. 2 a)
     * @spec PTC-CT-07
     */
    @Test
    fun `der Nachweis nennt seinen Kontext und allein belegte Garantien`() {
        val world = FakeConnectorWorld()
        val evidence = checkNotNull(world.run(world.setup(configurationDigest = "sha256:1")).evidence)
        val expected = EvidenceContext(
            world.descriptor.connectorId, world.descriptor.connectorVersion, "Synthetisches Ziel", "7.1", "sha256:1",
        )
        assertEquals(expected, evidence.context)
        assertEquals(EvidenceGuarantees(RetrySafety.NONE, null, ReadAfterWrite.NONE), evidence.guarantees)
        assertNotEquals(RetrySafety.NONE, world.descriptor.retrySafety)
        assertNotEquals(ReadAfterWrite.NONE, world.descriptor.readAfterWrite)
        assertNotEquals(null, world.descriptor.lateEffectBound)
    }

    /** @spec PTC-CT-06 Vollständige Version nach SemVer 2.0 */
    @Test
    fun `die Versionsform ist die vollständige nach SemVer 2_0`() {
        val valid = listOf("0.0.0", "1.2.3", "1.0.0-alpha.1", "1.0.0-0a.x-y", "1.0.0+001", "1.0.0-rc.1+b.007")
        val invalid = listOf("", "1", "1.0", "01.0.0", "1.0.0-01", "1.0.0-", "1.0.0+", "v1.0.0", "1.0.0 ", "1.0.0-a..b")
        assertEquals(valid, (valid + invalid).filter(SEMVER::matches))
    }

    /** @spec SPEC-682 Nr. 2 a) */
    @Test
    fun `jede abweichende Angabe ist ein anderer Kontext`() {
        val context = EvidenceContext("c", "1.0.0", "Produkt", "7", null)
        assertEquals(context, EvidenceContext("c", "1.0.0", "Produkt", "7", null))
        val others = listOf(
            context.copy(connectorId = "d"), context.copy(connectorVersion = "1.0.0+b"),
            context.copy(targetProduct = "Anderes"), context.copy(targetProductVersion = "8"),
            context.copy(configurationDigest = "sha256:1"),
        )
        others.forEach { assertNotEquals(context, it) }
        assertNotEquals(others.last(), context.copy(configurationDigest = "sha256:2"))
    }

    /** @spec SPEC-682 Nr. 2 a) */
    @Test
    fun `ohne Zielprodukt oder Produktversion ist der Prüfaufbau fehlerhaft`() {
        val world = FakeConnectorWorld()
        for (blank in listOf("", " ")) {
            assertThrows(IllegalArgumentException::class.java) { world.setup(targetProduct = blank) }
            assertThrows(IllegalArgumentException::class.java) { world.setup(targetProductVersion = blank) }
            assertThrows(IllegalArgumentException::class.java) { EvidenceContext("c", "1.0.0", blank, "7", null) }
            assertThrows(IllegalArgumentException::class.java) { EvidenceContext("c", "1.0.0", "Produkt", blank, null) }
        }
    }

    /**
     * Die sechs Paare aus Angabe des Deskriptors und Wirkung am Ziel, für ein Feld und für die Mitglieder. Allein
     * `NOT_UNRESTRICTED` an einem öffnenden Inhalt scheitert; die Zeile zum Lesen des Felds bleibt bestanden.
     *
     * @spec SPEC-682 Nr. 2 d)
     * @spec PTC-CT-01 Wirkung eines leeren Felds und einer leeren Mitgliedermenge
     */
    @TestFactory
    fun `was leer am Ziel bewirkt, widerlegt allein NOT_UNRESTRICTED`(): List<DynamicTest> =
        listOf(
            Triple(FakeTarget.ALL, ConnectorCheck.FIELD_WHEN_EMPTY, FakeConnectorWorld.RULE),
            Triple(FakeConnectorWorld.MEMBERS, ConnectorCheck.MEMBERS_WHEN_EMPTY, FakeConnectorWorld.GROUP),
        ).flatMap { (subject, check, resourceClass) ->
            EmptyMeaning.entries.flatMap { meaning ->
                listOf(true, false).map { opens ->
                    dynamicTest("$subject $meaning öffnet=$opens") {
                        val world = FakeConnectorWorld(
                            meanings = mapOf(FakeTarget.ALL to EmptyMeaning.UNKNOWN) + (subject to meaning),
                            opening = if (opens) setOf(subject) else emptySet(),
                        )
                        val run = world.run()
                        val field = subject.takeIf { check == ConnectorCheck.FIELD_WHEN_EMPTY }
                        val row = run.rows(check, resourceClass, field).single()
                        val refuted = opens && meaning == EmptyMeaning.NOT_UNRESTRICTED
                        assertEquals(if (refuted) RowResult.FAIL else RowResult.PASS, row.result, row.detail)
                        val observed = if (opens) EmptyObservation.OPENS else EmptyObservation.OPENS_NOTHING
                        assertEquals(observed, row.whenEmpty)
                        assertEquals(if (refuted) Verdict.FAIL else Verdict.PASS, run.case("PTC-CT-01").verdict)
                        assertTrue(run.rows(ConnectorCheck.FIELD_READ).all { it.result == RowResult.PASS })
                        assertEquals(if (refuted) 1 else 0, failed(run).size)
                    }
                }
            }
        }

    private fun failed(run: ConnectorContractRun) =
        checkNotNull(run.evidence).rows.filter { it.result == RowResult.FAIL || it.result == RowResult.ERROR }

    /**
     * Weist das Ziel das Leeren ab oder ist das Feld nicht änderbar, ist die Zeile bestanden und nennt das.
     *
     * @spec SPEC-682 Nr. 2 d)
     */
    @Test
    fun `ein abgewiesenes Leeren und ein festes Feld belegen die Angabe`() {
        val run = FakeConnectorWorld(lastMemberRemovable = false).run()
        run.report.assertPassed()
        fun observed(check: ConnectorCheck, field: String?) =
            run.rows(check, field = field).filter { it.result != RowResult.OMITTED }.map { it.result to it.whenEmpty }
        val rejected = listOf(RowResult.PASS to EmptyObservation.EMPTYING_REJECTED)
        assertEquals(rejected, observed(ConnectorCheck.FIELD_WHEN_EMPTY, FakeConnectorWorld.KEPT_FIELD))
        assertEquals(rejected, observed(ConnectorCheck.MEMBERS_WHEN_EMPTY, null))
        assertEquals(
            listOf(RowResult.PASS to EmptyObservation.IMMUTABLE),
            observed(ConnectorCheck.FIELD_WHEN_EMPTY, FakeConnectorWorld.FIXED_FIELD),
        )
        val others = checkNotNull(run.evidence).rows.filter {
            it.row != ConnectorCheck.FIELD_WHEN_EMPTY.label && it.row != ConnectorCheck.MEMBERS_WHEN_EMPTY.label
        }
        assertTrue(others.all { it.whenEmpty == null })
    }

    /**
     * Ein Fehler an einer Klasse lässt die Zeilen der anderen und die übrigen der eigenen laufen.
     *
     * @spec SPEC-682 Nr. 2 b)
     */
    @Test
    fun `eine gescheiterte Zeile hält die übrigen nicht auf`() {
        val regular = checkNotNull(FakeConnectorWorld().run().evidence).rows
        val run = FakeConnectorWorld(ConnectorDefect.DISABLE_WITHOUT_EFFECT).run()
        val rows = checkNotNull(run.evidence).rows
        fun List<EvidenceRow>.subjects() =
            map { listOf(it.fixtureId, it.row, it.resourceClass, it.operation, it.field) }
        assertEquals(regular.subjects(), rows.subjects())
        val bad = rows.single { it.result != RowResult.PASS && it !in regular }
        assertEquals(
            listOf(RowResult.FAIL, FakeConnectorWorld.RULE, Operation.DISABLE),
            listOf(bad.result, bad.resourceClass, bad.operation),
        )
        assertEquals(Verdict.FAIL, run.case("PTC-CT-01").verdict)
    }

    /** @spec SPEC-682 Nr. 2 e) */
    @Test
    fun `eine nicht ausführbare Zeile geht einer gescheiterten vor`() {
        val world = FakeConnectorWorld(ConnectorDefect.DISABLE_WITHOUT_EFFECT)
        val run = world.run {
            world.subject(access = { real ->
                object : ConnectorTargetAccess by real {
                    override fun opensWhenEmpty(resourceClass: String, externalKey: String, field: String?) =
                        throw IllegalStateException("synthetisch")
                }
            })
        }
        assertEquals(setOf(RowResult.FAIL, RowResult.ERROR), failed(run).map { it.result }.toSet())
        val case = run.case("PTC-CT-01")
        assertEquals(Verdict.ERROR, case.verdict)
        assertNull(case.partial)
    }

    /** Ein Connector, der in jedem Aufruf von [operation] wirft. */
    private class Throwing(
        private val real: TargetConnector,
        private val operation: String,
        private val failure: () -> Throwable,
    ) : TargetConnector {
        private fun raise(name: String) {
            if (name == operation) throw failure()
        }

        override fun descriptor(): ConnectorDescriptor {
            raise("descriptor")
            return real.descriptor()
        }

        override fun read(session: TargetSession, resource: ResourceRef): ReadResult {
            raise("read")
            return real.read(session, resource)
        }

        override fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage {
            raise("list")
            return real.list(session, resourceClass, cursor)
        }

        override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard): WriteOutcome {
            raise("apply")
            return real.apply(session, operation, guard)
        }
    }

    private fun throwing(operation: String, failure: () -> Throwable): ConnectorContractRun {
        val world = FakeConnectorWorld()
        return world.run { world.subject { Throwing(it, operation, failure) } }
    }

    /**
     * Je Operation des Ports ist eine unerwartete `Exception` und ein `java.lang.Error` ohne ausgelösten Ausfall
     * `FAIL`; eine Ausnahme, die nicht erreichbare Infrastruktur anzeigt, ist `ERROR`.
     *
     * @spec SPEC-087 Ausnahmen an den Aufrufen von TargetConnector
     */
    @TestFactory
    fun `eine Ausnahme des Connectors ist FAIL, ein angezeigter Ausfall ERROR`(): List<DynamicTest> =
        listOf<Triple<String, () -> Throwable, RowResult>>(
            Triple("Exception", { java.io.IOException("synthetisch") }, RowResult.FAIL),
            Triple("Error", { LinkageError("synthetisch") }, RowResult.FAIL),
            Triple("Ausfall", { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }, RowResult.ERROR),
        ).flatMap { (name, failure, expected) ->
            listOf("read" to "PTC-CT-12", "list" to "PTC-CT-04", "apply" to "PTC-CT-12").map { (operation, fixtureId) ->
                dynamicTest("$name in $operation") {
                    val rows = checkNotNull(throwing(operation, failure).evidence).rows
                    val regular = setOf(ConnectorCheck.ADD_ONE_MEMBER.label, ConnectorCheck.INVENTORY_PAGES.label)
                    val hit = rows.filter {
                        it.fixtureId == fixtureId && it.row in regular && it.result != RowResult.OMITTED
                    }
                    assertTrue(hit.isNotEmpty() && hit.all { it.result == expected }, "$hit")
                }
            } + dynamicTest("$name in descriptor") {
                val run = throwing("descriptor", failure)
                assertNull(run.evidence)
                val verdict = if (expected == RowResult.ERROR) Verdict.ERROR else Verdict.FAIL
                assertTrue(run.report.cases.all { it.verdict == verdict })
            }
        }

    /**
     * Hat der Fall einen Ausfall ausgelöst, ist ein `java.lang.Error` `ERROR` und eine `Exception` `FAIL`.
     *
     * @spec SPEC-087 Ausfallaufrufe von TargetConnector
     */
    @TestFactory
    fun `ein Error am Aufruf mit ausgelöstem Ausfall ist ERROR`(): List<DynamicTest> = listOf(
        Triple("read", ConnectorFault.ENTRY_PAGE_LOST, ConnectorCheck.ENTRY_PAGE),
        Triple("list", ConnectorFault.INVENTORY_INCOMPLETE, ConnectorCheck.INVENTORY_INCOMPLETE),
        Triple("list", ConnectorFault.INVENTORY_UNREADABLE, ConnectorCheck.INVENTORY_UNREADABLE),
        Triple("apply", ConnectorFault.WRITE_DELAYED, ConnectorCheck.CREATE_LATE),
    ).flatMap { (operation, fault, check) ->
        listOf<Pair<() -> Throwable, RowResult>>(
            { LinkageError("synthetisch") } to RowResult.ERROR,
            { IllegalStateException("synthetisch") } to RowResult.FAIL,
        ).map { (failure, expected) ->
            dynamicTest("$check $expected") {
                val rows = duringFault(fault, operation, failure).rows(check).filter { it.result != RowResult.OMITTED }
                assertTrue(rows.isNotEmpty() && rows.all { it.result == expected }, "$rows")
            }
        }
    }

    private fun duringFault(imposed: ConnectorFault, raising: String, failure: () -> Throwable): ConnectorContractRun {
        val world = FakeConnectorWorld()
        return world.run {
            var active = false
            world.subject(
                access = { real ->
                    object : ConnectorTargetAccess by real {
                        override fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?) =
                            real.impose(fault, resourceClass, externalKey).let { scope ->
                                active = fault == imposed
                                AutoCloseable {
                                    active = false
                                    scope.close()
                                }
                            }
                    }
                },
            ) { real ->
                val broken = Throwing(real, raising, failure)
                object : TargetConnector by real {
                    private fun current() = if (active) broken else real

                    override fun read(session: TargetSession, resource: ResourceRef) = current().read(session, resource)

                    override fun list(session: TargetSession, resourceClass: String, cursor: String?) =
                        current().list(session, resourceClass, cursor)

                    override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard) =
                        current().apply(session, operation, guard)
                }
            }
        }
    }

    /** Ein Mittel, das in der Methode [means] wirft. */
    private class BrokenAccess(
        private val real: ConnectorTargetAccess,
        private val means: String,
        private val failure: () -> Throwable,
    ) : ConnectorTargetAccess {
        private fun <T> call(name: String, body: () -> T): T = if (name == means) throw failure() else body()

        private fun closing(name: String, scope: AutoCloseable) = AutoCloseable {
            scope.close()
            call("$name, Ende") {}
        }

        override fun session() = call("session") { real.session() }

        override fun newKey(resourceClass: String) = call("newKey") { real.newKey(resourceClass) }

        override fun put(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
            call("put") { real.put(resourceClass, externalKey, content) }

        override fun snapshot(resourceClass: String, externalKey: String) =
            call("snapshot") { real.snapshot(resourceClass, externalKey) }

        override fun calls() = call("calls") { real.calls() }

        override fun beforeNextWrite(action: () -> Unit) =
            call("beforeNextWrite") { closing("beforeNextWrite", real.beforeNextWrite(action)) }

        override fun beforeNextLock(action: () -> Unit) =
            call("beforeNextLock") { closing("beforeNextLock", real.beforeNextLock(action)) }

        override fun intervene(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
            call("intervene") { real.intervene(resourceClass, externalKey, content) }

        override fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?) =
            call("impose") { closing("impose", real.impose(fault, resourceClass, externalKey)) }

        override fun exposeCredential(refused: IntRange) =
            call("exposeCredential") { closing("exposeCredential", real.exposeCredential(refused)) }

        override fun opensWhenEmpty(resourceClass: String, externalKey: String, field: String?) =
            call("opensWhenEmpty") { real.opensWhenEmpty(resourceClass, externalKey, field) }

        override fun log() = call("log") { real.log() }
    }

    private val means = listOf(
        "session", "newKey", "put", "snapshot", "calls", "beforeNextWrite", "beforeNextWrite, Ende",
        "beforeNextLock", "beforeNextLock, Ende", "intervene", "impose", "impose, Ende",
        "exposeCredential", "exposeCredential, Ende", "opensWhenEmpty", "log",
    )

    private fun withBroken(means: String, failure: () -> Throwable): ConnectorContractRun {
        val world = FakeConnectorWorld()
        return world.run { world.subject(access = { BrokenAccess(it, means, failure) }) }
    }

    /** @spec SPEC-087 Mittel des Aufrufers von TargetConnector */
    @TestFactory
    fun `eine Ausnahme aus einem Mittel ist ERROR`(): List<DynamicTest> = means.map { name ->
        dynamicTest(name) {
            val bad = failed(withBroken(name) { ContractViolation("synthetisch") })
            assertTrue(bad.isNotEmpty() && bad.all { it.result == RowResult.ERROR }, "$bad")
            assertTrue(bad.all { "Mittel $name: ContractViolation in " in it.detail.orEmpty() }, "$bad")
        }
    }

    /** Eine Ausnahme des Eingriffs bleibt `ERROR`, auch wenn der Connector sie abfängt. */
    @Test
    fun `ein gescheiterter Eingriff geht der Antwort des Connectors vor`() {
        val world = FakeConnectorWorld()
        val run = world.run {
            var armed = false
            world.subject(
                access = { real ->
                    object : ConnectorTargetAccess by real {
                        override fun beforeNextWrite(action: () -> Unit) = real.beforeNextWrite {
                            armed = true
                            try {
                                action()
                            } finally {
                                armed = false
                            }
                        }

                        override fun intervene(
                            resourceClass: String,
                            externalKey: String,
                            content: ConnectorTargetObject,
                        ): ConnectorIntervention {
                            check(!armed) { "synthetisch" }
                            return real.intervene(resourceClass, externalKey, content)
                        }
                    }
                },
            ) { real ->
                object : TargetConnector by real {
                    override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard) =
                        runCatching { real.apply(session, operation, guard) }.getOrDefault(WriteOutcome.AlreadyPresent)
                }
            }
        }
        val rows = run.rows(ConnectorCheck.CREATE_BETWEEN)
        assertEquals(listOf(RowResult.ERROR, RowResult.ERROR), rows.map { it.result }, "$rows")
    }

    /**
     * Fabrik, Probe und Schließen machen den Fall nicht beobachtbar; ein gescheiterter bleibt `FAIL` und nennt es.
     *
     * @spec SPEC-087 Fabrik, Probe und Schließen bei TargetConnector
     * @spec SPEC-682 Nr. 2 e)
     */
    @TestFactory
    fun `ohne beobachtbaren Aufbau ist ein Fall ERROR und ein gescheiterter bleibt FAIL`(): List<DynamicTest> {
        class Probe(private val answers: MutableList<Boolean>) : ContractEnvironment {
            override fun reachable() = answers.removeFirst()
        }
        val subjects = listOf<Triple<String, String, (FakeConnectorWorld) -> ConnectorSubject>>(
            Triple("Fabrik", "Fabrik des Aufbaus: IllegalStateException in ") { error("synthetisch") },
            Triple("Probe davor", "Testinstanz vor dem Fall") { it.subject(Probe(mutableListOf(false))) },
            Triple("Probe danach", "Testinstanz nach dem Fall") { it.subject(Probe(mutableListOf(true, false))) },
            Triple("Probe wirft", "Testinstanz nach dem Fall") { it.subject(Probe(mutableListOf(true))) },
            Triple("Schließen", "Schließen des Aufbaus: IllegalStateException in ") {
                it.subject(onClose = { error("synthetisch") })
            },
        )
        return subjects.flatMap { (name, text, factory) ->
            listOf(null, ConnectorDefect.DISABLE_WITHOUT_EFFECT).map { defect ->
                dynamicTest("$name ${defect ?: "ohne Verletzung"}") {
                    val world = FakeConnectorWorld(defect)
                    val run = world.run { factory(world) }
                    val stays = defect != null && name != "Fabrik" && name != "Probe davor"
                    val case = run.case("PTC-CT-01")
                    assertEquals(if (stays) Verdict.FAIL else Verdict.ERROR, case.verdict)
                    assertTrue(text in case.detail.orEmpty(), case.detail)
                    assertEquals(if (stays) "active nicht wie verlangt" in case.detail.orEmpty() else false, stays)
                    val other = run.case("PTC-CT-02")
                    assertEquals(Verdict.ERROR, other.verdict)
                    assertNull(other.partial)
                    val rows = run.evidence?.rows.orEmpty().filter { it.fixtureId == "PTC-CT-02" }
                    assertTrue(rows.none { it.result == RowResult.PASS }, "$rows")
                }
            }
        }
    }

    /**
     * `NOT_APPLICABLE` und `OMITTED` lassen den Fall bestehen und stehen mit Zeile und Grund in `teil`.
     *
     * @spec SPEC-682 Nr. 2 c)
     * @spec SPEC-682 Nr. 2 e)
     * @spec SPEC-299 Nr. 2 c)
     */
    @Test
    fun `nicht anwendbare und entfallene Zeilen stehen mit Grund im Bericht`() {
        for (defect in listOf(null, ConnectorDefect.KEPT_VALUE_APPLIED)) {
            val case = FakeConnectorWorld(defect).run().case("PTC-CT-19")
            assertEquals(if (defect == null) Verdict.PASS else Verdict.FAIL, case.verdict)
            val reason = "${ConnectorCheck.KEPT_REPLACED.label} (group, UPDATE): ${FakeConnectorWorld.NOT_KEPT}"
            assertTrue(reason in case.partial.orEmpty(), case.partial)
            assertFalse("ganzer Fall" in case.partial.orEmpty(), case.partial)
        }
        val run = FakeConnectorWorld(ConnectorDefect.REMOVES_FOREIGN_MEMBER).run()
        val case = run.case("PTC-CT-12")
        assertEquals(Verdict.FAIL, case.verdict)
        val reason = "${ConnectorCheck.ADD_ONE_MEMBER.label} (rule, ADD_MEMBER): Operation ADD_MEMBER nicht beschrieben"
        assertTrue(reason in case.partial.orEmpty(), case.partial)
        val memberless = run.rows(ConnectorCheck.ADD_ONE_MEMBER, FakeConnectorWorld.RULE).single()
        assertEquals(RowResult.OMITTED, memberless.result)
        assertTrue("\"teil\":\"${ConnectorCheck.ADD_ONE_MEMBER.label} (rule" in run.report.toJson())
    }

    private val creation =
        listOf(ConnectorCheck.CREATE_AFTER_READ, ConnectorCheck.CREATE_BETWEEN, ConnectorCheck.CREATE_LATE)

    private fun withCreationReason(reason: String?): ConnectorContractRun {
        val world = FakeConnectorWorld()
        val lacking = creation.map { ConnectorNotApplicable(it, null, reason) }
        return world.run(world.setup(FakeConnectorWorld.NOT_APPLICABLE + lacking))
    }

    /**
     * Vergibt das Ziel die Kennung selbst, ist jede Zeile nicht anwendbar; der Fall steht dennoch im Bericht.
     *
     * @spec PTC-CT-22 Ziel vergibt die Kennung
     * @spec SPEC-682 Nr. 2 e)
     */
    @Test
    fun `ein ganz nicht anwendbarer Fall bleibt im Bericht`() {
        val reason = "das Ziel vergibt die Kennung"
        val run = withCreationReason(reason)
        run.report.assertPassed()
        val partial = run.case("PTC-CT-22").partial.orEmpty()
        assertTrue(partial.startsWith("ganzer Fall: ") && reason in partial, partial)
        val rows = creation.flatMap { run.rows(it) }
        assertEquals(List(6) { RowResult.NOT_APPLICABLE to reason }, rows.map { it.result to it.detail })
    }

    /** @spec SPEC-682 Nr. 2 c) */
    @TestFactory
    fun `ohne Grund ist die Zeile FAIL`(): List<DynamicTest> = listOf(null, "", " ").map { reason ->
        dynamicTest("Grund '$reason'") {
            val run = withCreationReason(reason)
            assertEquals(Verdict.FAIL, run.case("PTC-CT-22").verdict)
            assertTrue(creation.flatMap { run.rows(it) }.all { it.result == RowResult.FAIL })
            for (result in listOf(RowResult.NOT_APPLICABLE, RowResult.OMITTED)) {
                val row = EvidenceRow("PTC-CT-22", "Zeile", null, null, null, result, null, reason)
                assertEquals(RowResult.FAIL, withReason(row).result)
                assertEquals(row.copy(detail = "Grund"), withReason(row.copy(detail = "Grund")))
            }
        }
    }

    /**
     * Führt eine Klasse kein Feld, dessen Wert das Ziel behält, verlangt `PTC-CT-19` dafür den Grund des Aufrufers.
     *
     * @spec PTC-CT-19 Ziel ohne ein solches Feld
     */
    @Test
    fun `ein Ziel ohne behaltenen Wert nennt dafür einen Grund`() {
        val world = FakeConnectorWorld()
        val silent = world.run(world.setup(notApplicable = emptyList()))
        assertEquals(listOf("PTC-CT-19"), silent.report.failures.map { it.fixtureId })
        assertEquals(setOf(FakeConnectorWorld.GROUP), failed(silent).map { it.resourceClass }.toSet())
        val whole = FakeConnectorWorld.NOT_APPLICABLE.map { it.copy(resourceClass = null) }
        val run = world.run(world.setup(notApplicable = whole))
        run.report.assertPassed()
        assertTrue(run.case("PTC-CT-19").partial.orEmpty().startsWith("ganzer Fall: "))
    }

    /** Eine Prüfung, deren Gegenstand jedes Ziel hat, kann der Aufrufer nicht abwählen. */
    @Test
    fun `eine Prüfung mit Gegenstand an jedem Ziel ist nicht abwählbar`() {
        val world = FakeConnectorWorld()
        for (check in ConnectorCheck.entries.filterNot { it.mayLackSubject }) {
            assertThrows(IllegalArgumentException::class.java) {
                world.setup(listOf(ConnectorNotApplicable(check, null, "Grund")))
            }
        }
    }

    /** Ohne Beispielwerte einer Klasse ist jede Zeile zu ihr nicht ausführbar, nicht bestanden. */
    @Test
    fun `fehlende Beispielwerte sind ERROR`() {
        val world = FakeConnectorWorld()
        val run = world.run(world.setup(classes = emptyList()))
        assertEquals(Verdict.ERROR, run.case("PTC-CT-01").verdict)
        assertTrue("keine Beispielwerte der Klasse" in run.case("PTC-CT-01").detail.orEmpty())
    }

    private val hidden = listOf(
        FakeConnectorWorld.SECRET, FakeConnectorWorld.NEXT_SECRET, FakeConnectorWorld.CREDENTIAL, "text des ziels",
    )

    private fun cause() = IllegalArgumentException("$hidden in der Ursache")

    private val carriers = listOf<Pair<String, () -> Throwable>>(
        "IllegalStateException" to { IllegalStateException("$hidden", cause()) },
        "LinkageError" to { LinkageError("$hidden", cause()) },
        "ContractViolation" to { ContractViolation("$hidden").apply { initCause(cause()) } },
        "ContractError" to { ContractError("$hidden", cause()) },
    )

    private fun expectPlace(run: ConnectorContractRun, where: String, name: String, evident: Boolean = true) {
        val message = assertThrows(AssertionError::class.java) { run.report.assertPassed() }.message.orEmpty()
        val xml = run.report.toJUnitXml()
        val details = run.evidence?.rows.orEmpty().mapNotNull { it.detail }
        for (value in hidden) {
            for (text in details + message + xml + run.report.toJson()) assertFalse(value in text, text)
        }
        val place = Regex(
            Regex.escape(where) + ": $name in [\\w.$-]+:\\d+, Ursache IllegalArgumentException in [\\w.$-]+:\\d+",
        )
        assertTrue(place.containsMatchIn(message), message)
        assertTrue(place.containsMatchIn(xml), xml)
        if (evident) assertTrue(details.any(place::containsMatchIn), "$details")
    }

    /**
     * Zu einer Ausnahme nennen Nachweis und Bericht je Weg Operation oder Mittel und die Stelle, auch der Ursache, und
     * nie ihren Text.
     *
     * @spec SPEC-682 Nr. 2 f)
     */
    @TestFactory
    fun `keine Ausnahme bringt ihren Text in Nachweis oder Bericht`(): List<DynamicTest> =
        carriers.flatMap { (name, failure) ->
            listOf("descriptor", "read", "list", "apply").map { operation ->
                dynamicTest("$name in $operation") {
                    expectPlace(throwing(operation, failure), "Operation $operation", name, operation != "descriptor")
                }
            } + means.map { mean ->
                dynamicTest("$name in $mean") {
                    expectPlace(withBroken(mean, failure), "Mittel $mean", name)
                }
            } + listOf(
                dynamicTest("$name in der Fabrik") {
                    expectPlace(FakeConnectorWorld().run { throw failure() }, "Fabrik des Aufbaus", name, false)
                },
                dynamicTest("$name beim Schließen") {
                    val world = FakeConnectorWorld()
                    val run = world.run { world.subject(onClose = { throw failure() }) }
                    expectPlace(run, "Schließen des Aufbaus", name)
                },
            )
        }

    /**
     * Auch eine Ausnahme, die erst beim Auswerten einer Antwort entsteht, steht ohne Text im Nachweis und Bericht.
     *
     * @spec SPEC-682 Nr. 2 f)
     */
    @TestFactory
    fun `eine Ausnahme beim Auswerten nennt ihre Stelle`(): List<DynamicTest> = carriers.map { (name, failure) ->
        dynamicTest(name) {
            val late = object : Map<String, List<TypedValue>> by emptyMap() {
                override fun get(key: String): List<TypedValue>? = throw failure()
            }
            val world = FakeConnectorWorld()
            val run = world.run {
                world.subject(access = { real ->
                    object : ConnectorTargetAccess by real {
                        override fun snapshot(resourceClass: String, externalKey: String) =
                            real.snapshot(resourceClass, externalKey)?.copy(fields = late)
                    }
                })
            }
            expectPlace(run, "Prüfaufbau", name)
        }
    }

    /**
     * Gegenprobe: Ein anderer Port nennt im Bericht weiter Klasse und Meldung der Ausnahme.
     *
     * @spec SPEC-087 Detail des Berichts
     */
    @Test
    fun `die Meldung eines anderen Ports bleibt im Bericht`() {
        val report = runCases("anderer-port", "memory", { Any() }, listOf(ContractCase("X-01") { error("klartext") }))
        assertEquals("IllegalStateException: klartext", report.cases.single().detail)
    }
}
