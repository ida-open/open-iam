package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.model.checked
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Rückschreiben berechneter Versionen im Systemkontext: Objekt, Ereignis und Mitschreibende gehören zur
 * Transaktion des Aufrufers, das Audit ist der letzte Schritt; eine Abweisung trägt `REJECTED` mit ihrem Code ohne
 * Werte.
 */
class ObjectWriteBackTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val audit = InMemoryAudit(state)
    private val counter = intArrayOf(0)
    private val ids = { UUID(0, 100L + counter[0]++) }
    private val effectCounter = intArrayOf(0)
    private val effectIds = { UUID(0, 900L + effectCounter[0]++) }
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val writer = EngineObjectWriter(
        InMemoryObjects(state), StubCatalog(emptyList()), OutboxEventWriter(InMemoryOutbox(state)), { now }, ids, null, standCauses = InMemoryStandCauses(state),
    )
    private val participantContext = mutableListOf<Triple<TenantId, CauseSet, String>>()
    private val participant = object : MutationParticipant {
        private val recording = RecordingParticipant(state)
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = recording.apply(tx, tenantId, changes)
        override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
            requireOwnTenant(tx, tenantId)
            participantContext += Triple(tenantId, causes, correlationId)
            super.applied(tx, tenantId, change, causes, correlationId)
        }
    }
    private val writeBack = ObjectWriteBack(
        InMemoryObjects(state), writer, ObjectMutationHooks(listOf(participant), emptyList()), audit,
        { now }, ids, effectIds,
    )
    private val objectId = UUID(0, 7)
    private val jobId = UUID(0, 8)
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "anleger")))
    private val job = RecalculationJob(
        tenant, jobId, objectId, "note", RuleVersion("calc", "1.0.0"), RecalculationCause.Change(objectId), 1, causes,
        RecalculationStatus.IN_PROGRESS, 0, Instant.EPOCH, 1, null,
    )
    private val stored = ObjectInstance(tenant, objectId, "note", "1", 3, mapOf("title" to TypedValue.Text("t")))
    private val changed = stored.copy(version = 4, properties = stored.properties + ("summary" to TypedValue.Text("neu")))
    private val tx = object : Transaction { override val scope: TransactionScope = TransactionScope.Tenant(tenant) }

    private fun seed() {
        state.objects[Triple(tenant, "note", objectId)] = stored
    }

    /** @spec SPEC-402 Nr. 7 c) (2) · Zuordnung allein zu tatsächlich geschriebener oder bestätigter Ausgabe. */
    @Test
    fun standInputFailureBelongsOnlyToItsOwnWrittenOutput() {
        val inputs = mapOf("summary" to emptySet<StandKey>())
        val errors = mapOf("other" to PathFailure(BlfException(ErrorCode.EVALUATION_ERROR)))
        assertEquals(mapOf("summary" to job.causes), writeBack.causes(tx, job, setOf("summary"), inputs, errors))
        val failure = assertThrows<BlfException> { writeBack.causes(tx, job, setOf("other"), inputs, errors) }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        val conflict = mapOf("other" to PathFailure(TransactionFailed(TransactionFailed.Kind.CONFLICT)))
        val retried = assertThrows<TransactionFailed> { writeBack.causes(tx, job, setOf("other"), inputs, conflict) }
        assertEquals(TransactionFailed.Kind.CONFLICT, retried.kind)
        assertEquals(emptyList<Any>(), state.history)
        assertEquals(emptyList<Any>(), state.outbox)
    }

    /** Zwei Vorbereitungen gleichen sich, wenn ihr Pfadfehler nach Art und Code derselbe ist. */
    @Test
    fun `Pfadfehler vergleichen Art und Code`() {
        fun conflict() = PathFailure(TransactionFailed(TransactionFailed.Kind.CONFLICT))
        fun code(code: ErrorCode) = PathFailure(BlfException(code))
        assertEquals(conflict(), conflict())
        assertEquals(code(ErrorCode.EVALUATION_ERROR), code(ErrorCode.EVALUATION_ERROR))
        val others = listOf(code(ErrorCode.EVALUATION_ERROR), code(ErrorCode.PERSISTENCE_UNAVAILABLE), conflict(),
            PathFailure(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)))
        assertEquals(others.size, others.toSet().size)
    }

    /** @spec SPEC-441 Nr. 4 f) (3) Der fehlende Herkunftsport beendet die Rückschreibung vor der ersten Wirkung. */
    @Test
    fun `Nachberechnung braucht einen Herkunftsport für die neue Version`() {
        seed()
        val objects = InMemoryObjects(state)
        val unbound = EngineObjectWriter(objects, StubCatalog(emptyList()), OutboxEventWriter(InMemoryOutbox(state)),
            { now }, ids, null, versionProvenance = null)
        val path = ObjectWriteBack(objects, unbound, ObjectMutationHooks(emptyList(), emptyList()), audit, { now },
            ids, effectIds)
        val error = assertThrows<BlfException> { path.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes }) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, error.code)
        assertEquals(stored, state.objects[Triple(tenant, "note", objectId)])
        assertEquals(emptyList<Any>(), state.outbox)
        assertEquals(emptyList<Any>(), state.history)
    }

    /**
     * Objekt, Ereignis, Mitschreibende und Aufruferschritt wirken je einmal. Das Audit folgt als letzter Schritt
     * mit der Neuberechnung als Handelndem und der Kennung des Auftrags als Korrelation.
     *
     * @spec SPEC-004 j)
     * @spec SPEC-042 e)
     * @spec SPEC-440 Nr. 5 l) und n)
     */
    @Test
    fun `das Rueckschreiben schreibt Objekt, Ereignis und Mitschreibende vor dem Audit`() {
        seed()
        val key = tenant to jobId
        state.jobs[key] = job
        val completed = job.copy(status = RecalculationStatus.COMPLETED)
        InMemoryUnitOfWork(state).execute(tx.scope) { transaction ->
            writeBack.write(transaction, job, stored, changed, changed.properties.keys.associateWith { job.causes }, finish = {
                state.jobs[key] = completed
                state.writes += "finish"
            })
        }
        assertEquals(completed, state.jobs[key])
        assertEquals("audit", state.writes.last())
        assertEquals(mapOf("object" to 1, "outbox" to 1, "participant" to 1, "finish" to 1),
            state.writes.dropLast(1).groupingBy { it }.eachCount())
        assertEquals(changed, state.objects.getValue(Triple(tenant, "note", objectId)))
        val event = state.audit.single()
        assertEquals(Actor("system", "recalculation"), event.actor)
        assertEquals("OBJECT_UPDATE", event.action)
        assertEquals(ObjectRef("OBJECT", "note", objectId.toString(), 4), event.objectRef)
        assertEquals(jobId.toString(), event.correlationId)
        assertEquals("EXECUTED", event.outcome)
        assertNull(event.reasonCode)
        assertEquals("calc", event.rulePackageId)
        assertEquals("1.0.0", event.rulePackageVersion)
        assertEquals(now, event.occurredAt)
        assertEquals(tenant, event.tenantId)
        assertEquals(listOf(stored to changed), state.participated.map { it.second.before to it.second.after })
        assertEquals(causes, state.outbox.single().second.causes)
        assertEquals(Triple(tenant, causes, job.jobId.toString()), participantContext.single())
        val body = io.github.pt9912.openiam.blf.model.JsonReader.read(state.outbox.single().second.body.decodeToString()) as Map<*, *>
        assertEquals(event.correlationId, body["correlationId"])

        assertEquals(4L, state.outbox.single().second.let { entry ->
            Regex("\"aggregateVersion\":(\\d+)").find(entry.body.decodeToString())!!.groupValues[1].toLong()
        })
    }

    /**
     * Jede geschriebene Version zählt jedes Token ihrer Attribute im Tresor, auch die einer Neuberechnung.
     *
     * @spec SPEC-236 Nr. 2
     */
    @Test
    fun `eine zurueckgeschriebene Version zaehlt ihr Token im Tresor`() {
        seed()
        val added = mutableListOf<Pair<String, String>>()
        val vault = object : PseudonymVault {
            override fun addRef(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                token: String,
            ) {
                requireOwnTenant(tx, tenantId)
                requireOwnTenant(tx, context.tenantId)
                added += context.attributeId to token
            }
            override fun find(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                keyId: String, mac: ByteArray,
            ) = error("nicht gebraucht")
            override fun get(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                token: String,
            ) = error("nicht gebraucht")
            override fun getForUpdate(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                token: String,
            ) = error("nicht gebraucht")
            override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) =
                error("nicht gebraucht")
            override fun release(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                token: String,
            ) = error("nicht gebraucht")
            override fun reseal(
                tx: Transaction, tenantId: TenantId, context: AttributeContext,
                token: String, sealKeyId: String, sealed: ByteArray,
                lookups: List<VaultLookup>,
            ) = error("nicht gebraucht")
            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
        }
        val token = "A".repeat(42) + "A"
        val withVault = ObjectWriteBack(
            InMemoryObjects(state),
            EngineObjectWriter(
                InMemoryObjects(state), StubCatalog(emptyList()), OutboxEventWriter(InMemoryOutbox(state)), { now },
                ids, null, vault = vault, standCauses = InMemoryStandCauses(state),
            ),
            ObjectMutationHooks(listOf(RecordingParticipant(state)), emptyList()), audit, { now }, ids, effectIds,
        )
        val tokenized = changed.copy(properties = changed.properties + ("phone" to PseudonymizedValue("T1.$token")))
        withVault.write(tx, job, stored, tokenized, tokenized.properties.keys.associateWith { job.causes })
        assertEquals(listOf("phone" to token), added)
    }

    /**
     * `rightsChange` nennt jede rechterelevante Attributkennung einmal, ohne Werte; ohne Kennungen fehlt das Feld.
     *
     * @spec SPEC-123 a)
     * @spec SPEC-388 Nr. 3
     */
    @Test
    fun `rechterelevante Attribute stehen im Audit ohne Werte und ohne sie fehlt rightsChange`() {
        seed()
        writeBack.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes })
        assertNull(state.audit.single().rightsChange)
        state.audit.clear()
        state.objects[Triple(tenant, "note", objectId)] = stored
        val evaluated = listOf(AuditEvaluation("calc", "1.0.0", matchedRuleIds = listOf("r1")))
        writeBack.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes }, relevant = setOf("summary", "owner"), evaluations = evaluated)
        val event = state.audit.single()
        assertRightsChange(event.rightsChange, setOf("owner", "summary"))
        assertEquals(evaluated, event.evaluations)
    }

    /**
     * Bei `OWN_ADVANTAGE_REJECTED` ist die Version geschrieben und das Audit `REJECTED` mit dem Code.
     *
     * @spec SPEC-386 Nr. 9 a) (3) Audit REJECTED bei OWN_ADVANTAGE_REJECTED
     */
    @Test
    fun `eine Abweisung schreibt die Version und meldet im Audit REJECTED mit ihrem Code`() {
        seed()
        writeBack.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes }, rejection = ErrorCode.OWN_ADVANTAGE_REJECTED)
        val event = state.audit.single()
        assertEquals("REJECTED", event.outcome)
        assertEquals("OWN_ADVANTAGE_REJECTED", event.reasonCode)
        assertEquals("OBJECT_UPDATE", event.action)
        assertEquals(changed, state.objects.getValue(Triple(tenant, "note", objectId)))
    }

    /**
     * Nach einem verlorenen Compare-and-Set bleiben die bestätigte Version, Historie, Outbox, Mitschreibstand und
     * Audit erhalten.
     *
     * @spec SPEC-441 Nr. 2 a) und Nr. 4 b)
     */
    @Test
    fun `ein Rueckschreiben an eine inzwischen geaenderte Version schreibt weder Ereignis noch Audit`() {
        seed()
        val uow = InMemoryUnitOfWork(state)
        val current = changed.copy(properties = changed.properties + ("summary" to TypedValue.Text("neuer")))
        uow.execute(tx.scope) { writeBack.write(it, job, stored, current, current.properties.keys.associateWith { job.causes }) }
        val before = state.snapshot()
        assertThrows<RuntimeException> { uow.execute(tx.scope) { writeBack.write(it, job, stored, changed, changed.properties.keys.associateWith { job.causes }) } }
        assertEquals(before.objects, state.objects)
        assertEquals(before.history, state.history)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.participated, state.participated)
        assertEquals(before.audit, state.audit)
    }

    /**
     * S1 beim Rückschreiben: `UNIQUENESS_VIOLATED` behält seinen Code, jeder andere ist ein Ausfall des Speichers. Nach
     * keinem stehen Ereignis oder Audit.
     *
     * @spec SPEC-441 Nr. 4 c) Code der meldenden Operation beim Rückschreiben
     */
    @Test
    fun `eine Verletzung beim Rueckschreiben gilt mit ihrem Code allein an ihrer Operation`() {
        seed()
        for (code in StoreViolationCode.entries) {
            val failing = object : ObjectStore by InMemoryObjects(state) {
                override fun update(
                    tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
                    equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
                    causes: StandCauses,
                ): Boolean = throw StoreViolation(code)
            }.checked()
            val path = ObjectWriteBack(failing, writer, ObjectMutationHooks(emptyList(), emptyList()), audit, { now },
                ids, effectIds)
            val failure = assertThrows<BlfException> {
                path.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes })
            }
            val expected = if (code == StoreViolationCode.UNIQUENESS_VIOLATED) ErrorCode.UNIQUENESS_VIOLATED
                else ErrorCode.PERSISTENCE_UNAVAILABLE
            assertEquals(expected, failure.code, "$code")
        }
        assertEquals(emptyList<Any>(), state.outbox.toList() + state.audit)
    }

    /**
     * Eine abgewiesene Rückschreibung ohne Fachschreibvorgang schreibt allein das Audit der Abweisung, mit den
     * rechterelevanten Attributen ohne Werte.
     *
     * @spec SPEC-042 e) Systemhandelnder der Neuberechnung im Abweisungsaudit
     * @spec SPEC-123 a)
     * @spec SPEC-388 Nr. 3 Audit REJECTED bei POLICY_LIMIT_EXCEEDED mit rechterelevanten Attributen
     */
    @Test
    fun `die abgewiesene Rueckschreibung schreibt allein das Audit der Abweisung`() {
        seed()
        writeBack.auditRejectedWrite(tx, job, stored, setOf("summary", "owner"), ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
        assertEquals(listOf("audit"), state.writes)
        val event = state.audit.single()
        assertEquals(Actor("system", "recalculation"), event.actor)
        assertEquals("OBJECT_UPDATE", event.action)
        assertEquals(ObjectRef("OBJECT", "note", objectId.toString(), 3), event.objectRef)
        assertEquals("REJECTED", event.outcome)
        assertEquals("POLICY_LIMIT_EXCEEDED", event.reasonCode)
        assertEquals(jobId.toString(), event.correlationId)
        assertRightsChange(event.rightsChange, setOf("owner", "summary"))
        assertEquals(UUID(0, 900), event.auditId)
        assertEquals(now, event.occurredAt)
        assertEquals(stored, state.objects.getValue(Triple(tenant, "note", objectId)))
    }

    private fun assertRightsChange(change: AuditRightsChange?, attributes: Set<String>) {
        val recorded = checkNotNull(change)
        assertEquals(attributes, recorded.attributeIds.toSet())
        assertEquals(attributes.size, recorded.attributeIds.size)
        assertEquals(emptyList<String>(), recorded.relationTypeIds)
    }

    /**
     * Jedes Audit-Ereignis des Rückschreibens geht in den Geltungsraum des Mandanten des Auftrags: das der Version,
     * das der Abweisung mit Schreibvorgang, das der Abweisung ohne ihn und das des abgewiesenen Stands. Rot, wenn ein
     * Aufruf den Geltungsraum der Installation oder eines anderen Mandanten nennt.
     *
     * @spec SPEC-042 e) Audit im Geltungsraum des Auftrags
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `das Audit des Rueckschreibens geht in den Geltungsraum des Mandanten des Auftrags`() {
        seed()
        writeBack.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes })
        seed()
        writeBack.write(tx, job, stored, changed, changed.properties.keys.associateWith { job.causes }, rejection = ErrorCode.OWN_ADVANTAGE_REJECTED)
        writeBack.auditRejectedWrite(tx, job, stored, setOf("summary"), ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
        val stand = RejectedStand("calc", "1.0.0", "sha256:x")
        writeBack.auditRejectedStand(tx, job, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        assertEquals(List(4) { TransactionScope.Tenant(tenant) }, audit.scopes)
    }

    /**
     * Das Rückschreiben eines Auftrags des Mandanten `b` schreibt die Version unter dem Mandanten `b` und meldet die
     * Änderung den Mitschreibenden dieses Mandanten; das Objekt gleicher Kennung des Mandanten `a` bleibt unberührt.
     * Der Aufbau des Falls nimmt allein den Mandanten des Geltungsraums an (`ScopeViolation` sonst).
     *
     * @spec SPEC-042 e) Mandant des Auftrags beim Rückschreiben
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `das Rueckschreiben nennt dem Speicher und den Mitschreibenden den Mandanten des Auftrags`() {
        val own = TenantId("b")
        state.tenants += own
        val ownStored = stored.copy(tenantId = own)
        val ownChanged = changed.copy(tenantId = own)
        val ownJob = job.copy(tenantId = own)
        seed()
        state.objects[Triple(own, "note", objectId)] = ownStored
        val inOwn = object : Transaction { override val scope: TransactionScope = TransactionScope.Tenant(own) }
        writeBack.write(inOwn, ownJob, ownStored, ownChanged, ownChanged.properties.keys.associateWith { ownJob.causes })
        assertEquals(ownChanged, state.objects.getValue(Triple(own, "note", objectId)))
        assertEquals(stored, state.objects.getValue(Triple(tenant, "note", objectId)))
        assertEquals(listOf(own), state.participated.map { it.first })
        assertEquals(listOf(own), state.history.map { it.first })
        assertEquals(listOf(TransactionScope.Tenant(own)), audit.scopes)
        assertEquals(listOf(own), state.audit.map { it.tenantId })
    }

    /**
     * Scheitert die Prüfung eines gespeicherten Stands beim Laden, steht `RULE_PACKAGE_CHANGE` mit `REJECTED`, dem
     * Code und der Kennung des Auftrags im Audit des Mandanten.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-042 e) Mandant des Auftrags im Regelstand-Audit
     */
    @Test
    fun `die Abweisung eines Regelstandes steht mit Auftrag und Code im Audit`() {
        val stand = RejectedStand("calc", "1.0.0", "sha256:x")
        writeBack.auditRejectedStand(tx, job, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val event = state.audit.single()
        assertEquals(tenant, event.tenantId)
        assertEquals(jobId.toString(), event.correlationId)
        assertEquals("REJECTED", event.outcome)
        assertEquals("RULE_PACKAGE_INTEGRITY_FAILED", event.reasonCode)
        assertEquals(ObjectRef("RULE_PACKAGE", null, "calc", null), event.objectRef)
        assertEquals(UUID(0, 100), event.auditId)
        assertEquals(now, event.occurredAt)
    }
}
