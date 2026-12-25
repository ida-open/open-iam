package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Ereignisgrundlage der Instanz (SPEC-124) und Instanzsperre der Übernahme (SPEC-454 Nr. 11) am Prozesskern mit
 * Datensätzen im Speicher; der Speicher führt je Lesen einer Instanz ihren Sperrmodus.
 */
class ProcessKernelGrundlageTest {
    private val tenant = TenantId("t1")
    private var now = Instant.parse("2026-12-01T10:00:00Z")
    private val rows = mutableMapOf<String, Record>()

    /** Stand, auf den ein Rollback zurücksetzt. */
    private var committed = mapOf<String, Record>()

    /** Nebenläufig festgeschriebene Änderung, die das erste `get` mit `EXCLUSIVE` vorfindet. */
    private var concurrent: Map<String, RecordValue?>? = null
    private val exclusiveIds = mutableListOf<String>()
    private val expectedEvents = mutableMapOf<UUID, Record>()
    private val commands = mutableMapOf<CommandKey, CommandReplay>()
    private val lockOrder = mutableListOf<String>()

    /**
     * Sperrmodus je `get` einer Instanz. `lockOrder` führt Zählersperren mit ihrem Modus, `tenant`, `commands` je
     * Zugriff auf das Ledger, `instance` je Instanzsperre `EXCLUSIVE` und `audit`.
     */
    private val instanceLocks = mutableListOf<LockMode>()
    private val appended = mutableListOf<AuditEventDraft>()
    private var evaluationFailure: RuntimeException? = null

    /** Ist es wahr, wirft die Auswertung eine Ladeabweisung aus einem vermerkenden Ladevertrag (`RuleStands`). */
    private var evaluationNoted = true

    private val read = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity", "timer", "awaits"],
        "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
        "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
        "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]},
        {"id": "rolle", "trigger": {"eventType": "RoleAssignmentChanged.v1", "typeId": "identity"},
        "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]},
        {"id": "timer", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "timer"},
        "steps": [{"stepId": "wait", "type": "WAIT_FOR_TIMER", "durationSeconds": "3"}]},
        {"id": "awaits", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "awaits", "change": "CREATED"},
        "steps": [{"stepId": "first", "type": "WAIT_FOR_EVENT", "eventType": "ObjectChanged.v2",
                   "change": "UPDATED", "timeoutSeconds": "5"},
                  {"stepId": "second", "type": "WAIT_FOR_EVENT", "eventType": "ObjectChanged.v2",
                   "change": "UPDATED", "timeoutSeconds": "5"}]}]}""".toByteArray(),
        ProcessDeclarations(emptyList(), ROLE_EVENTS),
    )
    private val stand = RuleStand("p", "1", read.digest, 1)

    private val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            if (table == ProcessActivation.EFFECTIVE) {
                Record(mapOf(
                    "package_id" to key[0], "definition_id" to key[1],
                    "effective_from" to TypedValue.Text(Instant.EPOCH.toString()),
                ))
            } else if (table == ProcessKernel.TABLE) {
                val id = (key.single() as RecordValue.Uuid).value.toString()
                instanceLocks += lock
                if (lock == LockMode.EXCLUSIVE) {
                    lockOrder += "instance"
                    exclusiveIds += id
                    concurrent?.let { changes ->
                        concurrent = null
                        rows[id] = Record(rows.getValue(id).fields + changes)
                        committed = committed + (id to rows.getValue(id))
                    }
                }
                rows[id]
            } else null

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            rows[(record.fields.getValue("instance_id") as RecordValue.Uuid).value.toString()] = record
        }

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            changes: Record,
        ): Boolean {
            val id = (key.single() as RecordValue.Uuid).value.toString()
            val row = rows[id] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows[id] = Record(row.fields + changes.fields)
            return true
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            expectedEvents.putIfAbsent((record.fields["event_id"] as RecordValue.Uuid).value, record) == null

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ): Boolean = throw UnsupportedOperationException()

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            if (table == ProcessActivation.ABORT) return RecordPage(emptyList())
            val matching = when (query.index) {
                null -> rows.values.sortedBy { (it.fields["instance_id"] as RecordValue.Uuid).value.toString() }
                "blf_process_instance_pending" -> rows.values.filter {
                    it.fields["execution_pending"] == query.equals.single() &&
                        (it.fields.getValue("execution_retry_at") as RecordValue.DateTime).value <=
                            (query.to!!.value as RecordValue.DateTime).value
                }
                "blf_process_instance_correlation" -> rows.values.filter {
                    listOf(it.fields["correlation_id"], it.fields["status"]) == query.equals
                }
                "blf_expected_event_correlation" -> expectedEvents.values.filter {
                    listOf(it.fields["correlation_id"]) == query.equals
                }
                else -> rows.values.filter {
                    it.fields["status"] == query.equals.single() &&
                        (it.fields.getValue("next_run_at") as RecordValue.DateTime).value <=
                            (query.to!!.value as RecordValue.DateTime).value
                }
            }
            return RecordPage(matching.take(query.limit))
        }
    }

    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            committed = rows.toMap()
            try {
                return work(object : Transaction {
                    override val scope = scope
                })
            } catch (failure: Throwable) {
                rows.clear()
                rows.putAll(committed)
                throw failure
            }
        }
    }

    private val kernel = kernel()

    private fun kernel(execution: ProcessExecution? = null) = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = object : TenantRegistry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant {
                lockOrder += "tenant"
                return Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH)
            }

            override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

            override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean =
                error("nicht gebraucht")

            override fun list(tx: Transaction, state: TenantState?): List<Tenant> =
                listOf(Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        },
        records = records,
        catalog = object : CatalogView {
            override fun snapshot(typeId: String): SchemaSnapshot? = null

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(stand)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                RuleStandContent(stand, read.canonical)
        },
        evaluation = withCauses({ _, _, _, _, _, _ ->
            evaluationFailure?.let { failure ->
                if (evaluationNoted && failure is RejectedRulePackageLoad) LoadRejections.rules { throw failure }
                throw failure
            }
            StepInputs(true, UUID.randomUUID(), emptyMap())
        }) { ref -> subjectReads(read.content.stepOf(ref)) },
        handlers = emptyList(),
        audit = ProcessStepAudit(object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                lockOrder += "audit"
                appended += events
            }
        }),
        clock = Clock { now },
        ledger = object : CommandLedger {
            override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? {
                lockOrder += "commands"
                return commands[key]
            }

            override fun record(
                tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
            ) {
                commands[key] = replay
            }

            override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("nicht gebraucht")

            override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
                lockOrder += "commands"
                commands.keys.removeAll { it.tenantId == tenantId && it.caller == caller }
            }
        },
        counters = object : CounterStore {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long {
                lockOrder += if (counter is CounterKey.Package) "package" else mode.name
                return 0
            }

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
        },
        eventTypes = ROLE_EVENTS,
        execution = execution,
        state = { LifecycleState.READY },
    )

    /**
     * Die Anlage aus `ObjectChanged.v2` schreibt die Ereignisgrundlage, den gewöhnlichen Startschlüssel und die
     * Anfangswerte von Wegwechselzahl und Rückwechseln; eine Folgeanlage gibt es dabei nicht.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die Anlage aus ObjectChanged bindet Ereignisgrundlage, Startschluessel und Anfangswerte`() {
        val entry =
            Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "grundlage", now, aggregateVersion = 7)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        val fields = rows.values.single().fields
        assertEquals(TypedValue.Integer(7), fields["trigger_object_version"])
        assertEquals(TypedValue.Text(CauseSetCodec.write(Events.CAUSES)), fields["trigger_causes"])
        assertEquals(TypedValue.Integer(0), fields["path_changes"])
        assertEquals(TypedValue.Integer(0), fields["step_deferrals"])
        assertEquals(RecordValue.Json("[]"), fields["branch_returns"])
        assertEquals(RecordValue.Json("[]"), fields["original_state"])
        assertEquals(TypedValue.Text("""["ordinary","d","${entry.eventId}"]"""), fields["start_key"])
        assertFalse("follow_up_of" in fields)
        val instance = decode(rows.values.single())
        assertEquals(7L, instance.triggerObjectVersion)
        assertEquals(Events.CAUSES, instance.triggerCauses)
        assertEquals(0L, instance.pathChanges)
        assertEquals(emptyList<ProcessInstance.BranchReturn>(), instance.branchReturns)
        assertNull(instance.followUpOf)
    }

    /** @spec SPEC-124 */
    @Test
    fun `eine erneut zugestellte Ausloesung legt keine zweite Instanz an und laesst die erste unveraendert`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "doppelt", now, aggregateVersion = 2)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        val id = rows.keys.single()
        rows[id] = Record(rows.getValue(id).fields + ("step_attempts" to TypedValue.Integer(3)))
        val first = rows.getValue(id)
        expectedEvents.clear()

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(mapOf(id to first), rows)
    }

    /**
     * Ein verbrauchtes Ereignis mit einem weiteren Urheber erweitert `causes`; Ereignisversion und ursprüngliche
     * Urheber bleiben.
     *
     * @spec SPEC-124
     */
    @Test
    fun `die Ereignisgrundlage bleibt beim Verbrauch eines Ereignisses mit weiteren Urhebern fest`() {
        val other = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "y")))
        val trigger = Events.objectChanged(UUID.randomUUID(), "awaits", "CREATED", "fest", now, aggregateVersion = 4)
        val awaited = Events.objectChanged(
            UUID.randomUUID(), "identity", "UPDATED", "fest", now.plusSeconds(1), causes = other,
        )
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.process(tx, tenant, awaited)
            kernel.start(tx, tenant, trigger)
        }
        val ref = ref("awaits")

        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref).next)

        val instance = decode(rows.getValue(ref.instanceId.toString()))
        assertEquals("second", instance.currentStep)
        assertEquals(setOf(ActorRecord("test", "x"), ActorRecord("test", "y")), instance.causes.actors)
        assertEquals(Events.CAUSES, instance.triggerCauses)
        assertEquals(4L, instance.triggerObjectVersion)
    }

    /**
     * Beginn der Wartezeit, Verbrauch eines Ereignisses und Ablauf der Frist lassen `originalState`, `ownWrites`,
     * `startRevision` und `blockWaits` einer Instanz stehen.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die Belegfelder ueberstehen Warten, Ereignis und Fristablauf`() {
        val trigger = Events.objectChanged(UUID.randomUUID(), "awaits", "CREATED", "beleg", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, trigger) }
        val ref = ref("awaits")
        val id = ref.instanceId.toString()
        val beleg = belegfelder()
        rows[id] = Record(rows.getValue(id).fields + beleg)
        fun check(step: String, status: String) {
            val row = rows.getValue(id).fields
            assertEquals(listOf(step, status), listOf(row["current_step"], row["status"]).map {
                (it as TypedValue.Text).value
            })
            assertEquals(beleg, row.filterKeys { it in beleg })
        }

        kernel.advance(ref)
        check("first", ProcessKernel.RUNNING)
        val awaited = Events.objectChanged(UUID.randomUUID(), "identity", "UPDATED", "beleg", now.plusSeconds(1))
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.process(tx, tenant, awaited) }
        kernel.advance(ref)
        check("second", ProcessKernel.RUNNING)
        kernel.advance(ref)
        now = now.plus(Duration.ofSeconds(301))
        kernel.advance(ref)
        check("second", ProcessKernel.FAILED)
    }

    /**
     * Nach einer abgelaufenen Lease setzt die neue Übernahme mit gespeicherter Entscheidungsgrundlage, Wegwechselzahl
     * und Rückwechseln fort; der Schritt hängt sein Ergebnis an und lässt sie unverändert.
     *
     * @spec SPEC-124
     */
    @Test
    fun `Entscheidungsgrundlage, Wegwechsel und Rueckwechsel ueberstehen Schritt und neue Uebernahme`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "absturz", now, aggregateVersion = 5)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        val id = rows.keys.single()
        val basis = ProcessDecisionBasis(
            ProcessDecisionBasis.Candidate.N, 5, listOf(ProcessDecisionBasis.OwnOverlay(6, listOf("name"))), 7,
        )
        val earlier = ProcessInstance.StepResult("vorher", true, UUID(0, 9), basis)
        val returns = listOf(ProcessInstance.BranchReturn("b", "n", 6))
        rows[id] = Record(rows.getValue(id).fields + mapOf(
            "results" to ProcessInstances.encodeResults(listOf(earlier)),
            "path_changes" to TypedValue.Integer(2),
            "branch_returns" to ProcessInstances.encodeBranchReturns(returns),
        ))
        val stale = kernel.claim(tenant).single()
        now = now.plus(Duration.ofSeconds(301))
        val current = kernel.claim(tenant).single()

        assertEquals(StepOutcome.DISCARDED, kernel.step(stale))
        assertEquals(StepOutcome.STEPPED, kernel.step(current))

        val instance = decode(rows.getValue(id))
        assertEquals("COMPLETED", instance.status)
        assertEquals(listOf("vorher", "check"), instance.results.map { it.stepId })
        assertEquals(earlier, instance.results.first())
        assertNull(instance.results.last().processBasis)
        assertEquals(2L, instance.pathChanges)
        assertEquals(returns, instance.branchReturns)
        assertEquals(5L, instance.triggerObjectVersion)
    }

    /**
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die regulaere Uebernahme sperrt die Instanz EXCLUSIVE nach Rechtezaehler und Mandant`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "lease", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        instanceLocks.clear()
        lockOrder.clear()

        assertEquals(1, kernel.claim(tenant).size)

        assertEquals(listOf(LockMode.EXCLUSIVE), instanceLocks)
        assertEquals(listOf("SHARED", "tenant", "package", "instance"), lockOrder)
    }

    /**
     * Die Befehlsschlüssel der beendeten Instanz entfernt die Übernahme vor der Instanzsperre.
     *
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die Uebernahme einer erschoepften Instanz entfernt die Befehlsschluessel vor der Sperre und endet FAILED`() {
        val id = exhaustedInstance("erschoepft")
        instanceLocks.clear()
        lockOrder.clear()

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))

        assertEquals(listOf(LockMode.EXCLUSIVE), instanceLocks)
        assertEquals(listOf("SHARED", "tenant", "commands", "package", "instance"), lockOrder)
        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id).fields["status"])
    }

    /**
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die Uebernahme eines Warteschritts sperrt die Instanz EXCLUSIVE`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "timer", "CREATED", "warten", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        instanceLocks.clear()
        lockOrder.clear()

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))

        assertEquals(listOf(LockMode.EXCLUSIVE), instanceLocks)
        assertEquals(listOf("SHARED", "tenant", "package", "instance"), lockOrder)
    }

    /**
     * Der Speicher liefert die fälligen Instanzen absteigend; die Übernahme sperrt sie aufsteigend nach `instanceId`.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die Uebernahme mehrerer Instanzen sperrt sie aufsteigend nach instanceId`() {
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "eins", now))
            kernel.start(tx, tenant, Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "zwei", now))
        }
        val descending = rows.toSortedMap(Comparator.reverseOrder())
        rows.clear()
        rows.putAll(descending)

        assertEquals(2, kernel.claim(tenant).size)

        assertEquals(descending.keys.reversed(), exclusiveIds)
    }

    /**
     * Am Ende des Versuchsbudgets mit abgelaufener Lease weist die Leseprobe den Stand ab; die Folge-Transaktion
     * entfernt die Befehlsschlüssel, sperrt die Instanz `EXCLUSIVE` und beendet sie vor dem Audit. Davor liegt die
     * abgewiesene Übernahme, danach die lesende Transaktion des Rests.
     *
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `eine erschoepfte Instanz mit abgelaufener Lease und abgewiesenem Stand endet unter EXCLUSIVE`() {
        val id = expiredInstance("abgelaufen")
        instanceLocks.clear()
        lockOrder.clear()

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))

        assertEquals(listOf(LockMode.NONE, LockMode.EXCLUSIVE), instanceLocks)
        val finish = listOf("SHARED", "tenant", "commands", "package", "instance", "audit")
        assertEquals(listOf("SHARED", "tenant") + finish + "tenant", lockOrder)
        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id).fields["status"])
        assertEquals(1, appended.size)
    }

    /**
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `advance einer erschoepften Instanz entfernt die Befehlsschluessel vor der Instanzsperre`() {
        val id = exhaustedInstance("vorruecken")
        lockOrder.clear()

        assertEquals(ProcessNext.DONE, kernel.advance(ref("d")).next)

        assertEquals(listOf("SHARED", "tenant", "commands", "package", "instance"), lockOrder)
        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id).fields["status"])
    }

    /** @spec SPEC-454 Nr. 11 */
    @Test
    fun `die Vormerkung des Abbruchs liest die Instanz unter EXCLUSIVE`() {
        val dispatching = kernel(object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit

            override fun cancel(execution: ProcessExecutionRef) = Unit
        })
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "abbruch", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.start(tx, tenant, entry) }
        val id = rows.keys.single()
        rows[id] = Record(rows.getValue(id).fields + ("status" to TypedValue.Text("ABORTED")))
        instanceLocks.clear()
        lockOrder.clear()

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.enqueueCancellation(tx, ref("d")) }

        assertEquals(listOf(LockMode.EXCLUSIVE), instanceLocks)
        assertEquals(listOf("instance"), lockOrder)
        assertEquals(TypedValue.Text(ProcessDispatch.CANCEL), rows.getValue(id).fields["execution_pending"])
    }

    /**
     * Übernahme und Quittung eines fälligen Adapteraufrufs sperren je zuerst den Rechtezähler geteilt, die Übernahme
     * danach den Mandantensatz, und lesen die Instanz vor dem Schreiben `EXCLUSIVE`; der Lesestand davor liest ohne
     * Sperre.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `der Adapteraufruf sperrt Rechtezaehler, Mandant und Instanz vor dem Schreiben`() {
        val woken = mutableListOf<ProcessExecutionRef>()
        val dispatching = kernel(object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                woken += execution
            }

            override fun cancel(execution: ProcessExecutionRef) = Unit
        })
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "weckruf", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.start(tx, tenant, entry) }
        val id = rows.keys.single()
        instanceLocks.clear()
        lockOrder.clear()

        dispatching.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(tenant))

        assertEquals(listOf(ref("d")), woken)
        assertEquals(listOf("tenant", "SHARED", "tenant", "instance", "SHARED", "instance"), lockOrder)
        assertEquals(listOf(LockMode.EXCLUSIVE, LockMode.EXCLUSIVE), instanceLocks)
        assertNull(rows.getValue(id).fields["execution_pending"])
    }

    /**
     * Übernahme, Fehlversuch und Quittung eines Adapteraufrufs, die Vormerkung beim Start und die eines Abbruchs lassen
     * `originalState`, `ownWrites`, `startRevision` und `blockWaits` stehen.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die Belegfelder ueberstehen Vormerkung und Adapteraufruf`() {
        var failing = true
        val dispatching = kernel(object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = check(!failing) { "eingespielt" }

            override fun cancel(execution: ProcessExecutionRef) = Unit
        })
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "beleg", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.start(tx, tenant, entry) }
        val id = rows.keys.single()
        val beleg = belegfelder()
        rows[id] = Record(rows.getValue(id).fields + beleg)
        fun check(pending: String?) {
            val row = rows.getValue(id).fields
            assertEquals(pending?.let { TypedValue.Text(it) }, row["execution_pending"])
            assertEquals(beleg, row.filterKeys { it in beleg })
        }

        dispatching.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(tenant))
        check(ProcessDispatch.WAKE)
        failing = false
        now = now.plus(Duration.ofHours(1))
        dispatching.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(tenant))
        check(null)
        dispatching.restoreExecutions()
        check(ProcessDispatch.WAKE)
        rows[id] = Record(rows.getValue(id).fields + ("status" to TypedValue.Text("ABORTED")))
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.enqueueCancellation(tx, ref("d")) }
        check(ProcessDispatch.CANCEL)
    }

    /** `original_state` und `own_writes` als leere Liste, `start_revision` 5 und `block_waits` 0. */
    private fun belegfelder() = mapOf(
        "original_state" to RecordValue.Json("[]"), "own_writes" to RecordValue.Json("[]"),
        "start_revision" to TypedValue.Integer(5), "block_waits" to TypedValue.Integer(0),
    )

    /**
     * Die Vormerkung beim Start sperrt den Rechtezähler geteilt und liest jede vorgemerkte Instanz vor dem Schreiben
     * `EXCLUSIVE`.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die Vormerkung beim Start sperrt Rechtezaehler und Instanz vor dem Schreiben`() {
        val dispatching = kernel(object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit

            override fun cancel(execution: ProcessExecutionRef) = Unit
        })
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "wiederanlauf", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> dispatching.start(tx, tenant, entry) }
        val id = rows.keys.single()
        rows[id] = Record(rows.getValue(id).fields + ("execution_pending" to null))
        instanceLocks.clear()
        lockOrder.clear()

        dispatching.restoreExecutions()

        assertEquals(listOf("SHARED", "instance"), lockOrder)
        assertEquals(listOf(LockMode.EXCLUSIVE), instanceLocks)
        assertEquals(TypedValue.Text(ProcessDispatch.WAKE), rows.getValue(id).fields["execution_pending"])
    }

    /**
     * Zwischen Lesen und Sperre steht `step_attempts` auf der Versuchsgrenze, `lease_version`, `status` und
     * `current_step` bleiben; der Vergleich erkennt den abweichenden Stand, und die Wiederholung beendet die Instanz.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `weicht der gesperrte Stand der regulaeren Uebernahme ab, beginnt sie neu`() {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "neu", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        val id = rows.keys.single()
        concurrent = mapOf("step_attempts" to TypedValue.Integer(ProcessKernel.MAX_ATTEMPTS.toLong()))

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))

        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id).fields["status"])
        assertEquals(TypedValue.Integer(ProcessKernel.MAX_ATTEMPTS.toLong()), rows.getValue(id).fields["step_attempts"])
    }

    /**
     * Zwischen Lesen und Sperre steht `step_attempts` der erschöpften Instanz wieder auf 0, die Felder des
     * Compare-and-Set bleiben; der Vergleich erkennt den abweichenden Stand, und die Wiederholung übernimmt sie.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `weicht der gesperrte Stand der erschoepften Uebernahme ab, beginnt sie neu`() {
        val id = exhaustedInstance("zurueck")
        concurrent = mapOf("step_attempts" to TypedValue.Integer(0))

        assertEquals(1, kernel.claim(tenant).size)

        assertEquals(TypedValue.Text("RUNNING"), rows.getValue(id).fields["status"])
        assertEquals(TypedValue.Integer(1), rows.getValue(id).fields["step_attempts"])
    }

    /**
     * Zwischen Lesen und Sperre steht `lease_until` in der Zukunft, die Felder des Compare-and-Set bleiben; der
     * Vergleich erkennt den abweichenden Stand, und die Wiederholung findet die Lease nicht mehr abgelaufen.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `weicht der gesperrte Stand beim Abschluss nach abgelaufener Lease ab, endet die Instanz nicht`() {
        val id = expiredInstance("verlaengert")
        concurrent = mapOf("lease_until" to RecordValue.DateTime(now.plusSeconds(60)))

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))

        assertEquals(TypedValue.Text("RUNNING"), rows.getValue(id).fields["status"])
        assertEquals(0, appended.size)
    }

    /**
     * Die Anlage aus einem anderen Typ als `ObjectChanged.v2` trägt weder Ereignisversion noch ursprüngliche Urheber.
     *
     * @spec SPEC-124
     */
    @Test
    fun `die Anlage aus RoleAssignmentChanged bindet weder Ereignisversion noch Urheber`() {
        val identityId = UUID.randomUUID()
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to identityId.toString()), "rolle", now,
            aggregateVersion = 3,
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        val fields = rows.values.single().fields
        assertEquals(TypedValue.Text("rolle"), fields["definition_id"])
        assertNull(fields["trigger_causes"])
        assertNull(fields["trigger_object_version"])
        assertEquals(TypedValue.Text("""["ordinary","rolle","${entry.eventId}"]"""), fields["start_key"])
        assertEquals(RecordValue.Json("[]"), fields["original_state"])
    }

    /**
     * C4: Am Ende des Versuchsbudgets mit abgelaufener Lease wirft die Leseprobe eine Ausnahme eines anderen Vertrags
     * (in der Auswertung etwa `ObjectStoreReads`), auch vom Typ einer Ladeabweisung. Sie trägt keinen Stand: Die
     * Übernahme scheitert mit `PERSISTENCE_UNAVAILABLE` ohne Ereignis, die Instanz bleibt `RUNNING`. Eine Ausnahme
     * ohne Code erreicht den Aufrufer unverändert.
     *
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     * @spec SPEC-441 Nr. 2 a) Fehler unverändert weitergegeben
     */
    @Test
    fun `eine Ausnahme eines anderen Vertrags in der Leseprobe der Uebernahme traegt keinen Stand`() {
        val stand = RejectedStand("p", "1", read.digest)
        val failures = listOf(
            RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            IllegalArgumentException("fremd"),
        )
        for (failure in failures) {
            rows.clear()
            appended.clear()
            val id = expiredInstance(UUID.randomUUID().toString())
            evaluationFailure = failure
            evaluationNoted = false
            val cell = "${failure::class.simpleName}"

            val thrown = assertThrows<RuntimeException> { kernel.claim(tenant) }

            if (failure is BlfException) {
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (thrown as BlfException).code, cell)
            } else {
                assertSame(failure, thrown, cell)
            }
            assertEquals(emptyList<AuditEventDraft>(), appended, cell)
            assertEquals(TypedValue.Text("RUNNING"), rows.getValue(id).fields["status"], cell)
        }
    }

    private fun exhaustedInstance(correlation: String): String {
        val entry = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", correlation, now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        val id = rows.keys.single()
        val exhausted = TypedValue.Integer(ProcessKernel.MAX_ATTEMPTS.toLong())
        rows[id] = Record(rows.getValue(id).fields + ("step_attempts" to exhausted))
        return id
    }

    private fun expiredInstance(correlation: String): String {
        val id = exhaustedInstance(correlation)
        rows[id] = Record(rows.getValue(id).fields + ("lease_until" to RecordValue.DateTime(now.minusSeconds(1))))
        evaluationFailure = RejectedRulePackageLoad(
            RejectedStand("p", "1", read.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
        )
        return id
    }

    private fun decode(row: Record) = ProcessInstances(records).decode(tenant, row)

    private fun ref(definitionId: String): ProcessExecutionRef {
        val row = rows.values.single { it.fields["definition_id"] == TypedValue.Text(definitionId) }
        return ProcessExecutionRef(tenant, (row.fields["instance_id"] as RecordValue.Uuid).value,
            (row.fields["correlation_id"] as TypedValue.Text).value)
    }

    private companion object {
        val ROLE_EVENTS = listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false))
    }
}
