package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.process.ProcessCommandModes
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Prozesskern mit der echten Auswertung: Beim Ereignis ist `k` der Person „nein“ und ihre Abteilung heißt `vertrieb`,
 * danach wird `k` unbestimmt. Die Regel `pruefen` verlangt beides und führt zum Entzug. [between] läuft einmal nach der
 * ersten Auswertung von [observed] am genannten Stand, in einer anderen Transaktion.
 *
 * @spec SPEC-457 Nr. 5 a)
 * @spec SPEC-401 Nr. 4 a) (7)
 */
internal class ProcessUndeterminedReadStandTest {
    private enum class Stand { EVENT, LOCKED }

    private val world = EngineWorld(TENANT)
    private val department = UUID(0, 2)
    private var now: Instant = Instant.EPOCH
    private val records = MemoryRecordStore(null, SatzWelt.deklarationen)
    private val prepared = mutableListOf<CauseSet>()
    private var applied = 0
    private var observed = Stand.EVENT to "pruefen"
    private var between: (() -> Unit)? = null

    /** Handelnder, dem der Entzug nützt. */
    private var gaining: String? = null
    private val end = object : ProcessCandidateCommandHandler {
        override val commandType = "END_ASSIGNMENT"
        override val fields = listOf(FieldDeclaration("assignmentId", AttributeType.UUID, required = true))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            prepared += context.causes
            if (gaining in context.causes.names()) throw BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED)
            return object : PreparedProcessCommand {
                override val outcome = CommandResult.Outcome.APPLIED
            }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            applied++
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
            error("END_ASSIGNMENT folgt der Standwahl")
    }
    private val declarations = ProcessDeclarations.of(listOf(end))
    private val catalog = PackageCatalog(SNAPSHOTS, declarations)
    private val evaluation = ProcessStepEvaluation(
        RuleStands(catalog, declarations), world.objects, world.relations, world.standCauses,
    )
    private val candidates = object : ProcessCandidateCauseEvaluation by evaluation,
        ObservedProcessCandidateEvaluation by evaluation {
        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ) = evaluation.evaluate(tx, tenantId, step, subject, results, correlationId)

        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses = try {
            evaluation.evaluateWithCauses(tx, tenantId, step, subject, results, correlationId)
        } finally {
            val stand = if (subject.inputObjectVersion == EVENT_VERSION) Stand.EVENT else Stand.LOCKED
            if (stand to step.stepId == observed) between.also { between = null }?.let(::inPeer)
        }
    }
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now }, ledger = world.ledger { now }, counters = world.counters,
        relations = world.relations, standCauses = world.standCauses,
        validations = ObjectValidations(RuleStands(catalog, declarations)),
    )
    private val kernel = ProcessKernel(
        world.memoryUnitOfWork, world.tenants, records, catalog, evaluation, listOf(end), ProcessStepAudit(world.audit),
        { now }, ledger = world.ledger { now }, counters = world.counters,
        commandModes = ProcessCommandModes { _, _, _, _ -> null },
        standwahl = StandwahlPorts(
            { tx, tenantId, typeId, id -> world.objects.find(tx, tenantId, typeId, id, forUpdate = true) },
            world.objects, candidates,
        ),
        state = { LifecycleState.READY },
    )
    private val person: UUID
    private val instance: ProcessExecutionRef

    init {
        catalog.activate(TENANT, PACKAGE)
        in_ { tx ->
            kernel.activated(RegularPublication.checked(
                PackageLockAuthority.exclusive(world.counters, tx, TENANT, PACKAGE_ID),
                catalog.active.getValue(TENANT).single(), now, Actor("iss", "aktivierung"),
                CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(ActorRecord("iss", "aktivierung"))), emptyList(),
                PublicationParticipation.read(kernel),
            ))
        }
        person = component.create(CONTEXT, ObjectCreation("anlage", PERSON, mapOf("label" to text("a")))).objectId
        in_ { tx ->
            world.objects.insert(tx, TENANT, ObjectInstance(TENANT, department, DEPARTMENT, "", 1,
                mapOf("name" to text("vertrieb"))),
                emptyMap(), listOf("${'$'}id", "name").associateWith { causes("d") })
            world.relations.insert(
                tx, TENANT, RelationInstance(TENANT, EDGE, MEMBER, person, department, 1), causes("kante"),
            )
        }
        calculated(text("nein"), "berechnung")
        component.update(CONTEXT, ObjectUpdate("ereignis", PERSON, person, 2, mapOf("label" to text("b"))))
        val event = world.state.outbox.last { it.aggregateId == person }
        in_ { tx ->
            kernel.start(tx, TENANT, OutboxEntry(event.eventId, event.aggregateId, now, event.type, event.key,
                emptyMap(), null, event.body.toByteArray(), event.messageDigest, event.causes))
        }
        val row = row()
        instance = ProcessExecutionRef(TENANT, (row.getValue("instance_id") as RecordValue.Uuid).value,
            (row.getValue("correlation_id") as TypedValue.Text).value)
    }

    /**
     * V12: Der Name der Abteilung ändert sich bzw. die Kante fällt weg, nachdem der erste Kandidat sie las. Am Befehl
     * ist das der Stand des Ereignisses, am Regelschritt der gesperrte. Der andere Kandidat liest denselben Stand, und
     * der Entzug wirkt.
     */
    @Test
    fun `beide Kandidaten lesen das Zielobjekt und die Kante im selben Stand`() {
        val changes = listOf<ProcessUndeterminedReadStandTest.() -> Unit>({ rename() }, { disconnect() })
        for (change in changes) for (atRule in listOf(true, false)) ProcessUndeterminedReadStandTest().run {
            advance("pruefen")
            if (!atRule) advance("entzug")
            calculated(UndeterminedValue, "dritter")
            observed = (if (atRule) Stand.LOCKED else Stand.EVENT) to "pruefen"
            between = { change() }
            advance(if (atRule) "entzug" else "ende")
            assertEquals(null, between, "die andere Transaktion lief, atRule=$atRule")
            assertEquals(listOf(AuditProcessSelection.Reason.UNDETERMINED_ATTRIBUTE), reasons())
            assertEquals(0L, attempts())
            if (!atRule) assertEquals(1, applied)
        }
    }

    /**
     * V12: `vorher` hat auf beiden Kandidaten ein Ergebnis. Die Menge der Kante wächst, nachdem der Stand des
     * Ereignisses sie las; der Befehl trägt den Nachtrag nicht.
     *
     * @spec SPEC-402 Nr. 7 d)
     */
    @Test
    fun `eine dazwischen gewachsene Urhebermenge bleibt die zuerst gelesene`() {
        advance("pruefen", "entzug")
        calculated(UndeterminedValue, "dritter")
        observed = Stand.EVENT to "vorher"
        between = { unite(StandKey.Edges(PERSON, person, MEMBER)) }
        advance("ende")
        assertEquals(null, between)
        assertTrue("kante" in prepared.single().names() && "nachtrag" !in prepared.single().names(), "$prepared")
    }

    /**
     * V12: Am Regelschritt las der gesperrte Stand wegen des unbestimmten `k` keine Urhebermenge; der Stand des
     * Ereignisses nimmt die neueste, schon im Resultat dieses Schritts.
     *
     * @spec SPEC-402 Nr. 7 d)
     */
    @Test
    fun `eine nicht gelesene Urhebermenge gilt im neuesten Stand`() {
        advance("pruefen")
        calculated(UndeterminedValue, "dritter")
        observed = Stand.LOCKED to "pruefen"
        between = { unite(StandKey.Position(PERSON, person, "k")) }
        advance("entzug")
        assertEquals(null, between)
        assertTrue("nachtrag" in results(), results())
        advance("ende")
        assertTrue("nachtrag" in prepared.single().names(), "$prepared")
    }

    /**
     * V9: `v` machte `k` unbestimmt, nachdem ein Dritter es auf „ja“ gebracht hatte. Der Stand des Ereignisses liest
     * `k` in seiner Version und trägt dennoch die neueste Urhebermenge: Der Befehl nützte `v` und wirkt nicht.
     *
     * @spec SPEC-401 Nr. 4 h) zwölftens
     */
    @Test
    fun `der eigene Vorteil des letzten Urhebers weist den Entzug ab`() {
        advance("pruefen", "entzug")
        gaining = "v"
        calculated(text("ja"), "dritter")
        calculated(UndeterminedValue, "v")
        now = now.plus(Duration.ofHours(1))
        kernel.advance(instance)
        assertEquals(ProcessKernel.FAILED, (row().getValue("status") as TypedValue.Text).value)
        assertTrue("v" in prepared.single().names())
        assertEquals(0, applied)
    }

    /** Führt je Aufruf einen Schritt aus und erwartet danach die genannten Schritte. */
    private fun advance(vararg steps: String) {
        for (step in steps) {
            now = now.plus(Duration.ofHours(1))
            kernel.advance(instance)
            assertEquals(step, (row().getValue("current_step") as TypedValue.Text).value)
        }
    }

    private fun attempts() = (row().getValue("step_attempts") as TypedValue.Integer).value

    private fun results() = "${row()["results"]}"

    private fun reasons() = world.state.audit.mapNotNull { it.processSelection?.basisReason }

    private fun row() = in_ { tx ->
        records.find(tx, TENANT, ProcessKernel.TABLE, RecordQuery(limit = 2)).records.single().fields
    }

    /** Schreibt `k` als neue Version mit Beleg. */
    private fun calculated(value: ObjectValue, actor: String) = in_ { tx ->
        val old = checkNotNull(world.objects.find(tx, TENANT, PERSON, person, forUpdate = true))
        val next = old.copy(version = old.version + 1, properties = old.properties + ("k" to value))
        check(world.objects.update(tx, TENANT, next, old.version, emptyMap(), mapOf("k" to value),
            mapOf("k" to causes(actor))))
        world.objects.record(tx, TENANT, PERSON, person, next.version,
            ObjectVersionProvenance(causes(actor), changedAttributeIds = setOf("k")))
    }

    private fun rename() = in_ { tx ->
        val old = checkNotNull(world.objects.find(tx, TENANT, DEPARTMENT, department, forUpdate = true))
        check(world.objects.updateFixture(tx, TENANT,
            old.copy(version = 2, properties = mapOf("name" to text("einkauf"))), old.version))
    }

    private fun disconnect() = in_ { tx -> check(world.relations.delete(tx, TENANT, MEMBER, EDGE, 1, causes("x"))) }

    private fun unite(stand: StandKey) =
        in_ { tx -> world.standCauses.unite(tx, TENANT, stand, causes("nachtrag")) }

    private fun <T> in_(work: (Transaction) -> T): T =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT), work)

    private companion object {
        const val PERSON = "person"
        const val DEPARTMENT = "department"
        const val MEMBER = "member_of"
        const val PACKAGE_ID = "unbestimmt"
        const val EVENT_VERSION = 3L
        val EDGE = UUID(0, 9)
        val TENANT = TenantId("unbestimmt")
        val CONTEXT = SecurityContext("ausloesend", "USER", "iss", TENANT.value, null,
            setOf("object.create", "object.read", "object.update"), Instant.EPOCH, UUID(0, 8).toString())
        val SNAPSHOTS = listOf(
            SchemaSnapshot(PERSON, "", listOf(PropertyDefinition("label", DataType.TEXT),
                PropertyDefinition("k", DataType.TEXT, calculated = true)),
                listOf(RelationDefinition(MEMBER, DEPARTMENT, 0, 1))),
            SchemaSnapshot(DEPARTMENT, "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList()),
        )

        fun text(value: String) = TypedValue.Text(value)

        fun causes(actor: String) = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", actor)))

        fun CauseSet.names() = actors.map { it.principalId }.toSet()

        fun equal(name: String, value: String, path: String = "") = """{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"$name"$path},{"op":"literal","type":"TEXT","value":"$value"}]}"""

        fun decide(id: String, condition: String) = """{"ruleId":"$id","typeId":"$PERSON","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"geprüft"}}"""

        val VERTRIEB = equal("name", "vertrieb", ""","path":["$MEMBER"]""")
        val PACKAGE = """{"formatVersion":"1","packageId":"$PACKAGE_ID","version":"1",
            "schemaRefs":["$PERSON","$DEPARTMENT"],"rules":[${decide("vorher", VERTRIEB)},
              ${decide("pruefen", """{"op":"and","args":[${equal("k", "nein")},$VERTRIEB]}""")}],
            "processes":[{"id":"entziehen",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"$PERSON","change":"UPDATED"},
              "steps":[{"stepId":"vorher","type":"EVALUATE_RULE","ruleId":"vorher"},
                {"stepId":"vorweg","type":"BRANCH","on":"vorher","then":"pruefen","otherwise":"END"},
                {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"pruefen"},
                {"stepId":"weg","type":"BRANCH","on":"pruefen","then":"entzug","otherwise":"END"},
                {"stepId":"entzug","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","fields":{
                  "assignmentId":{"op":"literal","type":"UUID","value":"${UUID(0, 7)}"}}},
                {"stepId":"ende","type":"WAIT_FOR_TIMER","durationSeconds":"86400"}]}]}"""
    }
}
