package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Prozesskern mit Datensätzen im Speicher: Anlage, Übernahme mit Lease, Schritte, Wiederholung und Abweisung. */
class ProcessKernelTest : ProcessKernelFixture() {
    /**
     * @spec SPEC-454 Nr. 3 c) und Nr. 11
     * @spec SPEC-441 Nr. 3 b) Geteilte Katalogeintragssperre des gebundenen Pakets
     */
    @Test
    fun `eine abgelaufene Uebernahme fuehrt keinen Schritt aus, die neue schon`() {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val stale = kernel.claim(tenant).single()
        now = now.plus(Duration.ofSeconds(301))
        val current = kernel.claim(tenant).single()

        assertEquals(StepOutcome.DISCARDED, kernel.step(stale))
        assertEquals(0, evaluations, "ohne gültige Lease keine Auswertung")
        assertEquals(TypedValue.Text("check"), rows.values.single().fields["current_step"])
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, kernel.step(current))
        assertEquals(listOf("SHARED", "tenant", "package:p"), lockOrder)
        assertEquals(TypedValue.Text("COMPLETED"), rows.values.single().fields["status"])
        assertEquals(listOf("c"), correlations, "die Auswertung erhält die correlationId der Instanz")
    }

    /**
     * @spec SPEC-041 d) beim Laden sind packageId und version des Inhalts die des Stands
     * @spec SPEC-041 e) Abweichung ist RULE_PACKAGE_INTEGRITY_FAILED
     */
    @Test
    fun `ein Stand mit anderem Paket oder anderer Version als sein Inhalt wird beim Laden abgewiesen`() {
        for (other in listOf(stand.copy(packageId = "q"), stand.copy(version = "2"))) {
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            val failure = assertThrows<RejectedRulePackageLoad> {
                unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel(loaded = other).start(tx, tenant, event) }
            }
            assertEquals(
                RejectedStand(other.packageId, other.version, other.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code,
            )
        }
        assertEquals(emptyMap<String, Record>(), rows)
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel(loaded = stand).start(tx, tenant, event) }
        assertEquals(1, rows.size, "derselbe Inhalt unter seinem Stand legt die Instanz an")
    }

    /**
     * (O): Eine Operation eines Feldausdrucks, die an dieser Stelle nicht zugelassen ist (`result` aus der
     * geschlossenen Menge, eine unbekannte), wird beim Laden wie ein falscher Digest abgewiesen, auch wenn der Digest
     * des Stands zur kanonischen Form passt: `RejectedRulePackageLoad` mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED`.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation beim Laden wie falscher digest
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `eine nicht zugelassene Operation wird beim Laden mit Stand abgewiesen`() {
        val literal = """{"op":"literal","type":"UUID","value":"00000000-0000-0000-0000-000000000001"}"""
        for (op in listOf("result", "unbekannt")) {
            val (loaded, stored) = digested(read.canonical.replaceFirst(literal, """{"args":[],"op":"$op"}"""))
            val failure = assertThrows<RejectedRulePackageLoad> { startWith(loaded, stored) }
            assertEquals(
                RejectedStand("p", "1", loaded.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code, op,
            )
        }
        assertEquals(emptyMap<String, Record>(), rows)
    }

    /**
     * N-1: Eine nicht zugelassene Operation entscheidet neben einem anderen Verstoß, gleich welcher zuerst gelesen
     * wird. „davor“: Der Befehl `FREMD` fehlt in den Deklarationen, der Leser weist ihn vor dem Feldausdruck mit
     * `result` ab. „danach“: Die Regel `r` mit `result` steht vor dem Prozess mit `FREMD`. Ohne Operation ist
     * derselbe fehlende Befehl nicht ladbar.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation neben anderem Verstoß
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `eine nicht zugelassene Operation neben anderem Verstoss wird mit Stand abgewiesen`() {
        val step = """"commandType":"TEST_CMD","fields":{}"""
        fun foreign(field: String) = """"commandType":"FREMD","fields":{"x":$field}"""
        val text = """{"op":"literal","type":"TEXT","value":"x"}"""
        val cells = mapOf(
            "davor" to read.canonical.replaceFirst(step, foreign("""{"args":[],"op":"result"}""")),
            "danach" to read.canonical.replaceFirst(step, foreign(text)).replace(
                """"ruleId":"r","typeId":"identity"}""",
                """"ruleId":"r","typeId":"identity","when":{"args":[],"op":"result"}}""",
            ),
        )
        for ((cell, changed) in cells) {
            check(changed.contains("result") && changed.contains("FREMD")) { cell }
            val (loaded, stored) = digested(changed)
            val failure = assertThrows<RejectedRulePackageLoad> { startWith(loaded, stored) }
            assertEquals(
                RejectedStand("p", "1", loaded.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code, cell,
            )
        }
        val (loaded, stored) = digested(read.canonical.replaceFirst(step, foreign(text)))
        val failure = assertThrows<BlfException> { startWith(loaded, stored) }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertEquals(false, failure is RejectedRulePackageLoad)
    }

    /**
     * Der Konstruktor der Form ohne Standwahl liegt mit seiner Parameterliste und dem synthetischen Konstruktor mit
     * Standardwerten vor, ebenso die Form ohne `ObservabilityPort`. Ein Kern ohne Standwahl führt keine Befehlsart als
     * `candidate`.
     *
     * Kein Satz der Spezifikation nennt die JVM-Signatur des Kerns.
     */
    @Test
    fun `der Kern behaelt den Konstruktor der Form ohne Standwahl`() {
        fun <T> port(type: Class<T>): T = type.cast(
            java.lang.reflect.Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ ->
                error("nicht erwartet")
            },
        )
        val types = arrayOf<Class<*>>(
            UnitOfWork::class.java, TenantRegistry::class.java, RecordStore::class.java, CatalogView::class.java,
            StepEvaluation::class.java, List::class.java, ProcessStepAudit::class.java, Clock::class.java,
            Int::class.javaPrimitiveType!!, kotlin.random.Random::class.java, Int::class.javaPrimitiveType!!,
            CommandLedger::class.java, CounterStore::class.java, List::class.java, ProcessExecution::class.java,
            Duration::class.java, ProcessCommandModes::class.java,
        )
        val handlers = listOf(handler("ASSIGN_ROLE", assignmentFields))
        val values = arrayOf<Any?>(
            unitOfWork, port(TenantRegistry::class.java), records, port(CatalogView::class.java),
            port(StepCauseEvaluation::class.java), handlers, ProcessStepAudit(port(AuditWriter::class.java)), Clock { now },
            1, kotlin.random.Random.Default, 1, ledger, counters, emptyList<EventTypeDeclaration>(), null,
            Duration.ofDays(1), ProcessCommandModes { _, _, _, _ -> null },
        )
        val type = ProcessKernel::class.java
        val previous = type.getConstructor(*types)
        assertEquals(true, previous.isSynthetic, "verborgen für neuen Quelltext, bindbar für bestehende Aufrufer")
        val built = previous.newInstance(*values)
        assertEquals(false, built.declarations.command("ASSIGN_ROLE")?.candidate)

        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val defaults = type.getConstructor(*types, Int::class.javaPrimitiveType!!, marker)
        assertEquals(true, defaults.isSynthetic)
        val defaulted = listOf(8, 9, 10, 14, 15, 16)
        val withDefaults = values.copyOf()
        defaulted.forEach { withDefaults[it] = if (it == 8 || it == 10) 0 else null }
        val mask = defaulted.fold(0) { bits, index -> bits or (1 shl index) }
        val fromDefaults = defaults.newInstance(*withDefaults, mask, null)
        assertEquals(false, fromDefaults.declarations.command("ASSIGN_ROLE")?.candidate)

        val withStandwahl = arrayOf(*types, StandwahlPorts::class.java)
        assertEquals(true, type.getConstructor(*withStandwahl).isSynthetic)
        type.getConstructor(*withStandwahl).newInstance(*values, null)
        type.getConstructor(*withStandwahl, Int::class.javaPrimitiveType!!, marker)
            .newInstance(*withDefaults, null, mask or (1 shl types.size), null)
    }

    /** Ein Paket mit einer Definition unter [trigger], deren einziger Schritt `ASSIGN_ROLE` anwendet. */
    private fun assigning(trigger: String): Pair<RuleStand, String> {
        val envelope = PackageEnvelope.read("""{"formatVersion": "1", "packageId": "p", "version": "1",
            "schemaRefs": ["identity"], "rules": [], "processes": [{"id": "a", "trigger": $trigger,
            "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
              "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
              "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}]}]}"""
            .toByteArray())
        return RuleStand("p", "1", envelope.digest, 1) to envelope.canonical
    }

    /** `ASSIGN_ROLE` allein mit `execute`, ohne Vorbereitung und Anwendung. */
    private val plainAssign = object : ProcessCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = assignmentFields

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>):
            CommandResult {
            handlerInputs += commandType to fields
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    /**
     * Unter `ObjectChanged.v2` lädt der Kern eine Definition mit `APPLY_COMMAND` allein mit Standwahl und
     * Kandidaten-Handler. Mit einem Handler allein für `execute` oder ohne Standwahl ist die Befehlsart nicht
     * `candidate`, das Lesen weist die Definition mit `processDefinition` ab, und der Stand ist nicht ladbar; es entsteht
     * keine Instanz, und kein Handler läuft. Mit beidem entsteht die Instanz.
     *
     * @spec SPEC-401 Nr. 3 b) fehlende Bindung des Kandidaten-Handlers ist PROCESS_DEFINITION_INVALID
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     */
    @Test
    fun `unter ObjectChanged laedt der Kern einen Befehl allein mit Standwahl und Kandidaten-Handler`() {
        val (loaded, stored) = assigning("""{"eventType": "ObjectChanged.v2", "typeId": "identity"}""")
        val simple = kernel(loaded = loaded, stored = stored, bound = listOf(plainAssign))
        val without = kernel(loaded = loaded, stored = stored, ports = null)
        for (bound in listOf(simple, without)) {
            assertEquals(false, bound.declarations.command("ASSIGN_ROLE")?.candidate)
            val read = assertThrows<PackageFormatException> {
                RulePackageReader.read(stored.toByteArray(), bound.declarations)
            }
            assertEquals("$.processes[0].steps[0].commandType" to true, read.path to read.processDefinition)
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            val failure = assertThrows<BlfException> {
                unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> bound.start(tx, tenant, event) }
            }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        }
        assertEquals(emptyMap<String, Record>(), rows)

        val candidate = kernel(loaded = loaded, stored = stored)
        assertEquals(true, candidate.declarations.command("ASSIGN_ROLE")?.candidate)
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> candidate.start(tx, tenant, event) }
        assertEquals(1, rows.size)
        assertEquals(emptyList<Pair<String, Map<String, ObjectValue>>>(), handlerInputs)
    }

    /**
     * Unter einem anderen Auslöser lädt der Kern ohne Standwahl dieselbe Definition mit einem Handler allein für
     * `execute`, und der Schritt ruft `execute`.
     *
     * @spec SPEC-401 Nr. 4 Regeln anderer Auslöser gelten weiter
     */
    @Test
    fun `unter einem anderen Ausloeser laedt und fuehrt der Kern einen Befehl ohne Standwahl mit execute aus`() {
        val roleEvent = EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)
        val (loaded, stored) = assigning("""{"eventType": "RoleAssignmentChanged.v1"}""")
        val bound = kernel(loaded = loaded, stored = stored, ports = null, bound = listOf(plainAssign),
            events = listOf(roleEvent))
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to UUID(0, 9).toString()), "c", now,
        )
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> bound.start(tx, tenant, entry) }

        assertEquals(StepOutcome.STEPPED, bound.step(bound.claim(tenant).single()))
        val effect = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf("ASSIGN_ROLE" to effect), handlerInputs)
    }

    /**
     * (U): Weist das Lesen den Inhalt aus einem Grund außerhalb der Prüfung beim Laden ab (ein Ereignistyp, den die
     * Deklarationen nicht führen), ist der Stand nicht ladbar: `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand.
     *
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `ein Ereignistyp ohne Deklaration macht den Stand nicht ladbar`() {
        val (loaded, stored) = digested(read.canonical.replace(
            """"change":"UPDATED","eventType":"ObjectChanged.v2","stepId":"first"""",
            """"eventType":"Fremd.v1","stepId":"first"""",
        ))
        val failure = assertThrows<BlfException> { startWith(loaded, stored) }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertEquals(false, failure is RejectedRulePackageLoad)
    }

    /**
     * (F): Ein gespeicherter Text, der nicht in kanonischer Form vorliegt, wird beim Laden wie ein falscher Digest
     * abgewiesen, obwohl seine kanonische Form den Digest des Stands hat.
     *
     * @spec SPEC-041 d) kanonische Form gehört zur Prüfung beim Laden
     * @spec LH-FA-14 Negative · nach Freigabe manipulierter Stand wird beim Laden abgelehnt
     */
    @Test
    fun `ein gespeicherter Text ausser kanonischer Form wird beim Laden mit Stand abgewiesen`() {
        val spaced = read.canonical.replaceFirst(":", ": ")
        val failure = assertThrows<RejectedRulePackageLoad> { startWith(stand, spaced) }
        assertEquals(
            RejectedStand("p", "1", stand.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            failure.rejectedStand to failure.code,
        )
    }

    /**
     * Klasse fremder Ausnahmen im Schritt: Eine `RejectedRulePackageLoad` oder eine `BlfException` mit dem Code
     * `OWN_ADVANTAGE_REJECTED` aus einem anderen Vertrag (hier dem Rechtezähler) trägt weder Stand noch Code: Der
     * Schritt erfasst kein Ladeaudit, zählt den Versuch und wird wiederholt.
     *
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `Stand oder Code aus einem fremden Vertrag entscheiden den Schritt nicht`() {
        val failures = listOf(
            RejectedRulePackageLoad(RejectedStand("p", "1", stand.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED),
        )
        for (failure in failures) {
            rows.clear()
            appended.clear()
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
            val claimed = kernel.claim(tenant).single()
            counterFailure = failure

            assertEquals(StepOutcome.RETRY, kernel.step(claimed), "${failure.code}")

            assertEquals(emptyList<AuditEventDraft>(), appended, "${failure.code}")
            val row = rows.values.single().fields
            assertEquals(TypedValue.Text("RUNNING"), row["status"], "${failure.code}")
            assertEquals(TypedValue.Integer(1), row["step_attempts"], "${failure.code}")
        }
    }

    /**
     * @spec SPEC-124
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `die Instanz haelt das Objekt, das Ereignis und den Zeitpunkt aus der Zeile`() {
        val objectId = UUID.randomUUID()
        val entry = Events.objectChanged(objectId, "identity", "CREATED", "corr-1", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        val fields = rows.values.single().fields
        assertEquals(
            listOf(RecordValue.Uuid(objectId), RecordValue.Uuid(entry.eventId), RecordValue.DateTime(now), TypedValue.Text("corr-1")),
            listOf("subject_id", "trigger_event_id", "trigger_occurred_at", "correlation_id").map(fields::getValue),
        )
    }

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `ein Ereignis eines anderen Typs und eines anderen Objekttyps legen keine Instanz an`() {
        val otherEvent = Events.entry("RecertificationEscalated.v1", UUID.randomUUID(), mapOf("campaignId" to "x"), "c", now)
        val otherType = Events.objectChanged(UUID.randomUUID(), "device", "CREATED", "c", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, otherEvent)
            kernel.start(tx, tenant, otherType)
        }

        assertEquals(emptyMap<String, Record>(), rows)
    }

    /**
     * @spec SPEC-462 Nr. 2 a)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `ein RoleAssignmentChanged erreicht den Typfilter und legt keine Instanz einer ObjectChanged-Definition an`() {
        val identityId = UUID.randomUUID()
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to identityId.toString()), "c", now,
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(emptyMap<String, Record>(), rows, "Objekt identity und kein change: allein der Typ hält es ab")
    }

    /**
     * @spec SPEC-462 Nr. 6 c)
     * @spec SPEC-124
     */
    @Test
    fun `trigger_occurred_at kommt unverkuerzt aus dem Feld der Zeile, nicht aus dem Umschlag`() {
        val exact = Instant.parse("2026-12-01T10:00:00.123456Z")
        val entry = Events.entry(
            "ObjectChanged.v2", UUID.randomUUID(), mapOf("typeId" to "identity", "change" to "CREATED"), "c", exact,
            envelopeOccurredAt = Instant.parse("2026-12-01T10:00:00.123Z"),
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(RecordValue.DateTime(exact), rows.values.single().fields["trigger_occurred_at"])
    }

    /**
     * Je eine fällige Instanz in einem Mandanten in `ACTIVE`, `SUSPENDED` und `DELETED`: `PROCESS_STEP` über alle
     * Mandanten ändert allein die Instanz des aktiven; welche Zustände der Kern dafür abfragt, prüft der Fall nicht.
     *
     * @spec SPEC-486 Nr. 1 a)
     * @spec SPEC-301 Nr. 6 a)
     */
    @Test
    fun `der Lauf ueber alle Mandanten fuehrt allein die Instanz des aktiven aus`() {
        val suspended = TenantId("t2")
        val deleted = TenantId("t3")
        tenantStates += mapOf(suspended to TenantState.SUSPENDED, deleted to TenantState.DELETED)
        for (each in listOf(tenant, suspended, deleted)) {
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c-${each.value}", now)
            unitOfWork.execute(TransactionScope.Tenant(each)) { tx -> kernel.start(tx, each, event) }
        }
        val before = rows.toMap()

        kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants)

        val changed = rows.filter { (id, row) -> before[id] != row }.values
        assertEquals(listOf(TypedValue.Text("c-t1")), changed.map { it.fields["correlation_id"] })
    }

    /**
     * Ohne Messaging-Adapter ist eine Zeile `ObjectChanged.v2` mit `change` außerhalb der Form nicht lesbar: `start`
     * wirft in der Transaktion des Schreibers `UnreadableEvent`, eine Ausnahme ohne Fehlercode, und legt keine Instanz
     * an.
     *
     * @spec SPEC-440 Nr. 6 h)
     */
    @Test
    fun `eine nicht lesbare Zeile legt keine Instanz an und erreicht den Schreiber`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "MOVED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            val failure = assertThrows<UnreadableEvent> { kernel.start(tx, tenant, entry) }
            assertEquals("change", failure.field)
            assertEquals(emptyMap<String, Record>(), rows)
        }
    }

    /** @spec SPEC-454 Nr. 3 b), c) und d) */
    @Test
    fun `advance beendet nur die adressierte faellige Instanz und setzt keine Timerlease`() {
        val timer = Events.objectChanged(UUID.randomUUID(), "timer", "CREATED", "timer-1", now)
        val unrelated = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "other", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, timer)
            kernel.start(tx, tenant, unrelated)
        }
        val ref = ref("timer")
        val response = kernel.advance(ref)
        assertEquals(ProcessNext.WAIT, response.next)
        assertEquals(Duration.ofSeconds(3), response.delay)
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("lease_version"))
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("step_attempts"))
        now = now.plusSeconds(3)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
        assertEquals(TypedValue.Text("RUNNING"), rows[ref("d").instanceId.toString()]?.fields?.get("status"))
        assertEquals(0, evaluations)
    }

    /** @spec SPEC-462 Nr. 6 a), b) und c) */
    @Test
    fun `vorgemerktes Ereignis wird einmal verbraucht und Wiederzustellung weckt nicht erneut`() {
        val trigger = Events.objectChanged(UUID.randomUUID(), "awaits", "CREATED", "events", now)
        val awaited = Events.objectChanged(UUID.randomUUID(), "identity", "UPDATED", "events", now.plusSeconds(1))
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.process(tx, tenant, awaited)
            kernel.start(tx, tenant, trigger)
        }
        val ref = ref("awaits")
        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref).next)
        val wait = kernel.advance(ref)
        assertEquals(ProcessNext.WAIT, wait.next)
        assertEquals(Duration.ofSeconds(5), wait.delay)
        now = now.plusSeconds(1)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.process(tx, tenant, awaited) }
        assertEquals(Duration.ofSeconds(4), kernel.advance(ref).delay)
        now = now.plusSeconds(4)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
        assertEquals(TypedValue.Text("FAILED"), rows[ref.instanceId.toString()]?.fields?.get("status"))
    }

    /**
     * Der Fall deckt `POLICY_UNAVAILABLE`, nicht `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-454 Nr. 3 c)
     * @spec SPEC-124
     */
    @Test
    fun `voruebergehend unlesbare Policy verbraucht keinen Schrittversuch`() {
        val trigger = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "policy", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, trigger) }
        val ref = ref("d")
        evaluationFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        assertEquals(ProcessNext.WAIT, kernel.advance(ref).next)
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("step_attempts"))
        evaluationFailure = null
        now = now.plusSeconds(3)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
    }

    private fun ref(definitionId: String): ProcessExecutionRef {
        val row = rows.values.single { it.fields["definition_id"] == TypedValue.Text(definitionId) }
        return ProcessExecutionRef(tenant, (row.fields["instance_id"] as RecordValue.Uuid).value,
            (row.fields["correlation_id"] as TypedValue.Text).value)
    }

    /**
     * Das Beenden einer Zuweisung durch einen Prozess sperrt den Rechtezähler erhöhend, vor dem Mandantensatz und der
     * Aufzeichnung der `commandId`. Die Wiederholung findet die Aufzeichnung, beginnt mit geteilter Sperre neu, liefert
     * das erste Ergebnis ohne zweiten Handleraufruf und ohne weiteren Rechtestand; der Abschlusscommit entfernt die
     * Aufzeichnung.
     *
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-443 Nr. 6 a) und c)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `END_ASSIGNMENT wiederholt unter SHARED und entfernt die Aufzeichnung im Abschlusscommit`() =
        assertCommandReplay(
            "group", "END_ASSIGNMENT", firstMode = "ADVANCE", expectedRevision = 1L,
            replayLocks = listOf("ADVANCE", "tenant", "ledger", "SHARED", "tenant", "ledger", "package:p"),
        )

    /**
     * Eine Rollenzuweisung ohne verlangte Sperre sperrt den Rechtezähler geteilt, vor dem Mandantensatz und der
     * Aufzeichnung der `commandId`. Die Wiederholung sperrt ebenso, liefert das erste Ergebnis ohne zweiten
     * Handleraufruf; der Abschlusscommit entfernt die Aufzeichnung.
     *
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-443 Nr. 6 a) und c)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `ASSIGN_ROLE wiederholt ohne zweiten Handler und entfernt die Aufzeichnung im Abschlusscommit`() =
        assertCommandReplay(
            "role", "ASSIGN_ROLE", firstMode = "SHARED", expectedRevision = 0L,
            replayLocks = listOf("SHARED", "tenant", "ledger", "package:p"),
        )

    private fun assertCommandReplay(
        typeId: String,
        commandType: String,
        firstMode: String,
        expectedRevision: Long,
        replayLocks: List<String>,
    ) {
        thrown = null
        val event = Events.objectChanged(UUID.randomUUID(), typeId, "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val first = kernel.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, kernel.step(first))
        assertEquals(listOf(firstMode, "tenant", "ledger", "package:p"), lockOrder)
        assertEquals(expectedRevision, revision)
        val command = CommandKey(tenant, CommandCaller.Process(first.instanceId),
            "ProcessCommands.execute", "${first.instanceId}:apply:0")
        val expected = CommandReplay(emptyList(),
            """{"outcome":"APPLIED","resourceId":"00000000-0000-0000-0000-000000000005"}""")
        assertEquals(mapOf(command to expected), commands)
        val effect = commandType to mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf(effect), handlerInputs)

        reopenApply(first)
        roleId = UUID(0, 3)
        thrown = IllegalStateException("bereits ausgeführter Handler")
        val retry = kernel.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, kernel.step(retry))
        assertEquals(replayLocks, lockOrder)
        assertEquals(expectedRevision, revision, "die Wiederholung schreibt keinen weiteren Rechtestand")
        assertEquals(listOf(effect), handlerInputs)
        assertEquals(2, evaluations, "O und N je einmal im ersten Lauf, die Wiederholung wertet nicht aus")
        assertEquals(mapOf(command to expected), commands)

        thrown = null
        assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single()))
        assertEquals(listOf(effect, "TEST_CMD" to emptyMap<String, ObjectValue>()), handlerInputs)
        assertEquals(TypedValue.Text("COMPLETED"), rows.getValue(first.instanceId.toString()).fields["status"])
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertSame(completedTransactions.single(), cleanupTransactions.single())
    }

    /** Die Fixture macht denselben Systembefehl nach belegter Erstwirkung erneut fällig. */
    private fun reopenApply(first: ProcessInstance) {
        val id = first.instanceId.toString()
        rows[id] = Record(rows.getValue(id).fields + ("current_step" to TypedValue.Text("apply")))
    }

    /**
     * Verlangt die Sperrwahl für einen Befehl mit seinen ausgewerteten Feldern `ADVANCE`, beginnt der Schritt nach der
     * geteilten Sperre neu und erhöht den Rechtezähler als erste Anweisung; der Handler läuft einmal. Die Wiederholung
     * mit Aufzeichnung wertet nichts aus und sperrt geteilt.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-401 Nr. 3 c)
     */
    @Test
    fun `ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal`() {
        thrown = null
        val asked = mutableListOf<Pair<String, Map<String, ObjectValue>>>()
        val advancing = kernel(modes = { _, tenantId, commandType, fields ->
            assertEquals(tenant, tenantId)
            asked += commandType to fields
            if (commandType == "ASSIGN_ROLE") CounterMode.ADVANCE else null
        })
        val event = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> advancing.start(tx, tenant, event) }
        val first = advancing.claim(tenant).single()
        lockOrder.clear()

        assertEquals(StepOutcome.STEPPED, advancing.step(first))

        assertEquals(
            listOf("SHARED", "tenant", "ledger", "package:p", "ADVANCE", "tenant", "ledger", "package:p"), lockOrder,
        )
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
        val fields = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf("ASSIGN_ROLE" to fields, "ASSIGN_ROLE" to fields), asked)

        reopenApply(first)
        val retry = advancing.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, advancing.step(retry))
        assertEquals(listOf("SHARED", "tenant", "ledger", "package:p"), lockOrder)
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
    }

    /**
     * Ein Feldwert in der Form nach SPEC-001, hier ein `DECIMAL` eines Felds `properties.<attributeId>`, erreicht
     * Sperrwahl und Handler unverändert als `ObjectValue.Decimal`.
     *
     * @spec SPEC-401 Nr. 1 e) (5)
     * @spec SPEC-457 Nr. 1
     */
    @Test
    fun `der Kern reicht einen Wert in der Form nach SPEC-001 an Sperrwahl und Handler`() {
        thrown = null
        val amount = ObjectValue.Decimal(BigDecimal("2.50"))
        extraValues = mapOf("properties.amount" to amount)
        val asked = mutableListOf<Map<String, ObjectValue>>()
        val bound = kernel(modes = { _, _, _, fields -> asked += fields; null })
        val event = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> bound.start(tx, tenant, event) }

        assertEquals(StepOutcome.STEPPED, bound.step(bound.claim(tenant).single()))

        val (_, fields) = handlerInputs.single()
        assertEquals(amount, fields["properties.amount"])
        assertEquals(amount, asked.single()["properties.amount"])
    }

    /**
     * Bei höchstens zwei Versuchen: Ein Konflikt unter der erhöhenden Sperre, dann der Neubeginn mit geteilter Sperre
     * nach gefundener Aufzeichnung, der keinen Versuch zählt, dann ein Konflikt unter der geteilten Sperre erschöpfen
     * das Limit gemeinsam: Der Schritt endet mit `RETRY` und bleibt bei `apply`, ohne zweiten Handleraufruf und ohne
     * weiteren Rechtestand. Die Grenze der Wechsel je Ausführung prüft der Fall „nach `transactionAttempts` Wechseln
     * der Sperre endet der Schritt als Konflikt mit gezähltem Versuch“.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-401 Nr. 3 c)
     */
    @Test
    fun `Konflikte vor und nach Replay-Umschalten teilen das Limit von zwei Versuchen`() {
        val limited = kernel(attempts = 2)
        thrown = null
        val event = Events.objectChanged(UUID.randomUUID(), "group", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> limited.start(tx, tenant, event) }
        val first = limited.claim(tenant).single()
        assertEquals(StepOutcome.STEPPED, limited.step(first))
        reopenApply(first)
        val retry = limited.claim(tenant).single()
        lockOrder.clear()
        conflictsAt += listOf(CounterMode.ADVANCE, CounterMode.SHARED)

        assertEquals(StepOutcome.RETRY, limited.step(retry))
        assertEquals(listOf("ADVANCE", "ADVANCE", "tenant", "ledger", "SHARED", "SHARED", "tenant", "package:p"), lockOrder)
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
        assertEquals(TypedValue.Text("apply"), rows.getValue(first.instanceId.toString()).fields["current_step"])
    }

    /**
     * Die Sperrwahl verlangt abwechselnd `ADVANCE` und `SHARED`, sodass jede Ausführung des Befehls einen Wechsel
     * verlangt, in beide Richtungen. `TRANSACTION_MAX_ATTEMPTS` Wechsel beginnen neu; den nächsten verlangt die Sperrwahl
     * beim Aufruf Nr. `TRANSACTION_MAX_ATTEMPTS + 1`, danach fragt der Kern sie nicht mehr. Der Schritt endet ohne
     * Handleraufruf und ohne Rechtestand mit `RETRY`, bleibt bei `apply` und zählt einen Versuch.
     *
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-462 Nr. 7
     */
    @Test
    fun `nach transactionAttempts Wechseln der Sperre endet der Schritt als Konflikt mit gezaehltem Versuch`() {
        var asked = 0
        val switching = kernel(modes = { _, _, _, _ -> if (++asked % 2 == 1) CounterMode.ADVANCE else null })
        val event = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> switching.start(tx, tenant, event) }
        val claimed = switching.claim(tenant).single()

        assertEquals(StepOutcome.RETRY, switching.step(claimed))

        assertEquals(ProcessKernel.TRANSACTION_MAX_ATTEMPTS + 1, asked)
        assertEquals(0, handlerCalls)
        assertEquals(0L, revision)
        val row = rows.getValue(claimed.instanceId.toString()).fields
        assertEquals(TypedValue.Text("apply"), row["current_step"])
        assertEquals(TypedValue.Integer(1), row["step_attempts"])
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine Abweisung mit Ereignis erfasst es in eigener Transaktion, der Schritt wird wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND", rejection)

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(listOf(rejection), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine Abweisung ohne Ereignis erfasst keines, der Schritt wird dennoch wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine andere Ausnahme des Handlers erfasst kein Ereignis`() {
        thrown = IllegalStateException("Ausfall")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
    }

    /**
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-402 Nr. 8
     * @spec SPEC-124
     */
    @Test
    fun `eine Abweisung wegen eigener Vorteile oder fehlender Urheber fuehrt ohne Wiederholung nach FAILED`() {
        for (code in listOf("OWN_ADVANTAGE_REJECTED", "CAUSES_MISSING")) {
            rows.clear()
            appended.clear()
            thrown = CommandRejected(code, rejection)

            assertEquals(StepOutcome.FAILED, rejectedAttempt(), code)

            assertEquals(listOf(rejection), appended, code)
            val row = rows.values.single().fields
            assertEquals(TypedValue.Text("FAILED"), row["status"], code)
            assertEquals(TypedValue.Integer(1), row["step_attempts"], "ein einziger Versuch: $code")
        }
    }

    /** @spec SPEC-445 */
    @Test
    fun `Transaktionsbudget unter eins ist ein Installationsfehler`() {
        for (budget in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> {
                kernel(attempts = budget)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("TRANSACTION_MAX_ATTEMPTS", failure.parameter)
            assertEquals(0, commands.size)
            assertEquals(0, appended.size)
            assertEquals(0, rows.size)
        }
        kernel(attempts = 1)
    }
}
