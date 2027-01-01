package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectProcessObjectCommands
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.process.ProcessCommandModes
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditChainStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.access.AssignmentGate
import io.github.pt9912.openiam.iam.access.AssignmentPeople
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.identity.IdentityLifecycleRecorder
import io.github.pt9912.openiam.iam.identity.RecordAssignmentRevision
import io.github.pt9912.openiam.iam.identity.RecordIdentityDirectory
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.opentest4j.AssertionFailedError

class ProzessHerkunftSpeicherTest {
    /**
     * @spec CNF-03 Die frühere Abteilung trägt vor und nach W unknown. W ist bei Wahl von O mit der
     * begünstigten Identität verbunden. Bei N schreibt er ohne diesen Bezug.
     * @spec SPEC-994 Nr. 7 Bestätigung ab der zweiten Version und Rollenwirkung am AssignmentGate.
     */
    @Test
    fun `die Bestätigung der neuen Wunschrolle erlaubt allein den neuen Stand`() {
        for (path in listOf(false, true)) for (original in listOf(true, false)) for (newFirst in listOf(false, true)) {
            val composition = HerkunftsKomposition(wechsel = true, neuZuerst = newFirst, rueckweg = path)
            val expected = composition.anlegen()
            composition.unbekannteAbteilung(expected)
            composition.wechseln(expected, original)
            composition.bestaetigen(expected)
            val execution = ProcessExecutionRef(expected.tenantId, expected.instanceId, expected.correlation)
            assertEquals(ProcessNext.CONTINUE, composition.advance(execution))
            composition.advance(execution)
            val name = "O=$original, N zuerst=$newFirst, Rückweg=$path"
            assertEquals(1, composition.spur.audits.size, name)
            if (path) {
                val versions = composition.rollenLesungen
                val old = if (newFirst) listOf(2L, 1L) else listOf(1L, 2L)
                assertEquals(true, old in versions, name)
                assertEquals(true, listOf(2L, 2L) in versions, name)
            }
            val audit = composition.spur.audits.single().value
            if (original) {
                assertEquals("CAUSES_MISSING", audit.reasonCode)
                assertEquals(0L, composition.zuweisungen())
            } else {
                assertEquals("EXECUTED", audit.outcome)
                assertEquals(1L, composition.zuweisungen())
                val prepared = composition.spur.preparations.single()
                assertEquals(TypedValue.Text(composition.neueRolle.toString()), prepared.fields["roleId"])
                assertEquals(false, prepared.context.causes.unknown)
                val actors = prepared.context.causes.actors.map { it.principalId }
                assertEquals(true, actors.containsAll(listOf("W", "V", "F")))
                assertEquals(path, "K" in actors)
            }
        }
    }

    /**
     * O nennt die auslösende Identität, N aktualisiert eine andere. O rechnet aus dem gespeicherten
     * Eingang die dritte Abteilung aus. Allein der Eintrag bringt E an die Rollenzuweisung.
     *
     * @spec SPEC-401 Nr. 4 a) (1) bis (3) Erneute Auswertung des Felds aus originalState.
     * @spec CNF-03 Der Eintrag gilt mit Version 2 bei Ereignisversion 1 und Bestätigung ab Version 2 oder 3.
     */
    @Test
    fun `der ausgerechnete Eintrag bringt seine Version und seinen Urheber an die Rolle`() {
        for (version in listOf(2L, 3L)) pruefeEintrag(version)
    }

    private fun pruefeEintrag(version: Long) {
        val composition = HerkunftsKomposition(wechsel = true, berechnung = true)
        val expected = composition.anlegen()
        composition.wechseln(expected, original = false)
        val execution = ProcessExecutionRef(expected.tenantId, expected.instanceId, expected.correlation)
        assertEquals(ProcessNext.CONTINUE, composition.advance(execution))
        assertEquals(ProcessNext.CONTINUE, composition.advance(execution))
        if (version == 3L) composition.weitereVersion(expected)
        composition.unbekannteAbteilung(expected)
        composition.bestaetigen(expected, version)
        composition.advance(execution)
        val attribute = ProzessHerkunftPruefer.ATTRIBUTE
        val read = composition.spur.evaluations.first {
            it.ref.stepId == "assign" && it.subject.inputObjectVersion == 1L
        }
        assertEquals(setOf(attribute), read.subject.evaluatedAttributes)
        assertEquals(TypedValue.Text("projekt"), read.subject.instance.properties[attribute])
        assertEquals(2L, read.observed.fieldReads.getValue("roleId").single().version)
        if (version == 3L) {
            assertEquals("CAUSES_MISSING", composition.spur.audits.single().value.reasonCode)
            assertEquals(0L, composition.zuweisungen())
            return
        }
        assertEquals("EXECUTED", composition.spur.audits.single().value.outcome)
        val prepared = composition.spur.preparations.single()
        assertEquals(TypedValue.Text(composition.neueRolle.toString()), prepared.fields["roleId"])
        assertEquals(false, prepared.context.causes.unknown)
        val actors = prepared.context.causes.actors.map { it.principalId }
        assertEquals(true, actors.containsAll(listOf("W", "V", "F", "E")), actors.toString())
        assertEquals(1L, composition.zuweisungen())
    }

    /**
     * @spec SPEC-542 Anm. 10 Nr. 1 a) speichergebundene Kompositionsprobe auf beiden JDKs
     * @spec SPEC-457 Nr. 5 d) tatsächlich beobachtete Kandidatenpositionen
     * @spec SPEC-441 Nr. 4 f) Versionsbeleg derselben legitimen Ausführung
     * @spec SPEC-456 Nr. 5 gebundene Entscheidungsgrundlage der ausgeführten Zuweisung
     * @spec SPEC-401 Nr. 3 b) real ausgeführter Rollenbefehl und gespeicherter Zustand
     * @spec SPEC-309 Nr. 3 k) reguläre Gleichwertwirkung vereinigt den Stand ohne weitere Rollenwirkung
     */
    @Test
    fun `regulaere Speicherkomposition belegt die Position bis zur festgeschriebenen Rollenwirkung`() {
        val composition = HerkunftsKomposition()
        val expected = composition.anlegen()
        val execution = ProcessExecutionRef(expected.tenantId, expected.instanceId, expected.correlation)
        assertEquals(ProcessNext.CONTINUE, composition.advance(execution))
        assertEquals(ProcessNext.CONTINUE, composition.advance(execution))
        val stored = composition.lesen(expected)
        ProzessHerkunftPruefer.pruefen(expected, composition.spur, stored)

        val sourceRun = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), stored.assignmentCauses.actors)
        assertEquals(CommandResult.Outcome.NO_EFFECT, composition.wiederholen(sourceRun))
        val repeated = composition.lesen(expected)
        val united = CauseSet.of(stored.assignmentCauses.origins + sourceRun.origins, stored.assignmentCauses.actors)
        assertEquals(united, repeated.assignmentCauses)
        assertEquals(stored.assignment, repeated.assignment)
        assertEquals(stored.relation, repeated.relation)
        assertEquals(stored.revision, repeated.revision)
        assertEquals(stored.audit, repeated.audit)
        assertEquals(1, composition.spur.notifications.size)
        assertEquals(ProcessNext.DONE, composition.advance(execution))
        assertEquals(1L, composition.zuweisungen())
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 a) eindeutige neutrale Belegzuordnung im technischen Kompositionsprüfer */
    @Test
    fun `eindeutiger neutraler Positionsbezug wird bestaetigt`() {
        val read = CandidateRead("note", UUID(0, 1), 1, "title")
        assertEquals(read, ProzessHerkunftPruefer.eindeutig(listOf(read)) { it == read })
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 a) fehlende neutrale Belegzuordnung im technischen Kompositionsprüfer */
    @Test
    fun `fehlender neutraler Positionsbezug wird erkannt`() {
        val read = CandidateRead("note", UUID(0, 1), 1, "title")
        assertThrows<AssertionFailedError> {
            ProzessHerkunftPruefer.eindeutig(emptyList<CandidateRead>()) { it == read }
        }
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 a) mehrdeutige neutrale Belegzuordnung im technischen Kompositionsprüfer */
    @Test
    fun `mehrdeutiger neutraler Positionsbezug wird erkannt`() {
        val read = CandidateRead("note", UUID(0, 1), 1, "title")
        assertThrows<AssertionFailedError> {
            ProzessHerkunftPruefer.eindeutig(listOf(read, read)) { it == read }
        }
    }
}

/**
 * Gemeinsamer regulärer GrantPolicy-Referenzmodus mit echter Objektanlage, Freigabe und Prozess-Rollenteilnehmer.
 * Die Speicherports tragen die Verträge aus MemoryContracts, MemoryPersistence und PolicyMemoryContracts:
 * UnitOfWork, Objekt samt Versionsherkunft, Record, Relation, Mandant, Counter, Command, AuditLog/AuditChainStore,
 * Outbox, RecalculationStore, PolicyDataSource und Clock. Die Sollzustandsbenachrichtigung ist testlokal.
 */
private class HerkunftsKomposition(
    private val wechsel: Boolean = false, private val neuZuerst: Boolean = false,
    private val rueckweg: Boolean = false, private val berechnung: Boolean = false,
) {
    val neueRolle = UUID(0, 22)
    val spur = HerkunftsSpur()
    val rollenLesungen = mutableListOf<List<Long>>()
    private val tenant = TenantId("herkunft-speicher")
    private val scope = TransactionScope.Tenant(tenant)
    private val role = UUID(0, 21)
    private val zweiteIdentitaet = UUID(0, 23)
    private val declarations = AssignmentGate.DECLARATIONS.let {
        if (berechnung) it.copy(commands = it.commands + ObjectProcessObjectCommands.DECLARATIONS) else it
    }
    private val freigabe = Freigabe(deklarationen = declarations)
    private val file = paket(role)
    private val approval = freigabe.nachweis(tenant, file)
    private val now = Instant.parse(checkNotNull(approval.approver).signedAt)
    private val clock = MemoryClock(null).apply { setSource(now) }.clock
    private val database = MemoryDatabase()
    private val unit = MemoryUnitOfWork(database)
    private val objects = MemoryObjectStore(null)
    private val standCauses = MemoryStandCauseStore()
    private val relations = MemoryRelationStore(null)
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val tenants = MemoryTenantRegistry(null)
    private val counters = MemoryCounterStore(null)
    private val commands = MemoryCommandStore(null)
    private val outbox = MemoryOutboxStore(database)
    private val auditChain = MemoryAuditChainStore(database)
    private val audit = ChainedAuditWriter(
        MemoryAuditLog(database, Basiskomposition.INSTALLATION_ID), Basiskomposition.INSTALLATION_ID, clock,
    )
    private val stepAudit = ProcessStepAudit(beobachtetesAudit())
    private val ledger = DefaultCommandLedger(beobachteteBefehle(), clock)
    private val allowlist = TenantAllowlist(
        unit, records, tenants, audit, clock, Basiskomposition.INSTALLATION_ID,
    ) { true }
    private val roleSchema = checkNotNull(Basiskomposition.registry(listOf(AccessTypeModule())).snapshot("role"))
    private val policy = GrantPolicy(Basiskomposition.GRANTS)
    private val authorization = DefaultAuthorizationStep(
        tenants, policy, MemoryPolicyData(null, MemoryDeterminations()), clock,
    )
    private val jobs = MemoryRecalculationStore(null)
    private val identity = Basiskomposition.IDENTITY.let {
        if (rueckweg) SnapshotForm.derive(it.typeId, it.propertyDefinitions,
            it.relationDefinitions + RelationDefinition("zurueck", "identity", 0, 1)) else it
    }
    private val catalog: RulePackageCatalog = RulePackageCatalog(
        unit, records, authorization, audit, listOf(identity, roleSchema),
        object : ActivationParticipant {
            override fun declarations() = processes.declarations()
            override fun activated(publication: RegularPublication) = processes.activated(publication)
        }, clock,
        Basiskomposition.INSTALLATION_ID, allowlist, counters,
        activationJobs = ActivationJobAccess(jobs::insertActivation, jobs::openActivations, jobs::updateActivation),
    )
    private val directory = RecordIdentityDirectory(records, relations)
    private val evaluation = ProcessStepEvaluation(
        RuleStands(catalog, declarations), objects, relations, standCauses,
    )
    private val events = OutboxEventWriter(outbox, ProcessStarter { tx, tenantId, entry ->
        processes.start(tx, tenantId, entry)
    })
    private val assignment = AssignmentGate(
        objects, relations, beobachteteSaetze(), events, stepAudit, meldungen(), clock, directory,
        RecordAssignmentRevision(records), AssignmentPeople.recorded(directory),
        standCauses = standCauses,
    )
    private val processes: ProcessKernel by lazy {
        ProcessKernel(
            unit, tenants, records, catalog, evaluation,
            listOf(beobachteteZuweisung(assignment.assign), assignment.end) +
                if (berechnung) objectPort.processCommands.objects.handlers(null) else emptyList(),
            stepAudit, clock, ledger = ledger, counters = counters, eventTypes = declarations.eventTypes,
            commandModes = ProcessCommandModes { tx, tenantId, type, fields ->
                objectPort.processCommands.objects.mode(tx, tenantId, type, fields)
            },
            standwahl = StandwahlPorts(
                { tx, tenantId, typeId, objectId -> objects.find(tx, tenantId, typeId, objectId, forUpdate = true) },
                beobachteteHistorie(), beobachteteAuswertung(),
            ),
            state = { LifecycleState.READY },
        )
    }
    private val writers = object : AuthorizationStep by authorization, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller =
            authorization.resolve(tx, context, LockMode.SHARED)

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller) =
            MutationCaller(caller, ActorRecord(context.issuer, context.principalId,
                context.identityId?.let(UUID::fromString)))
    }

    private val objectPort: ObjectComponent = ObjectComponent(
        unit, objects, events, if (wechsel) writers else authorization, audit, catalog,
        listOf(IdentityLifecycleRecorder(records, clock)),
        clock, ledger = ledger, counters = counters, relations = relations,
        standCauses = standCauses, validations = ObjectValidations(RuleStands(catalog, declarations)),
    )

    fun anlegen(): HerkunftsSoll {
        unit.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        unit.execute(scope) { tx ->
            // Berechtigungsneutraler vorhandener Rollenkatalog-Eintrag, ohne Permissions und mit aktiver Personenform.
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, role, "role", roleSchema.version, 1, roleProperties()))
        }
        if (wechsel) unit.execute(scope) { tx ->
            val values = roleProperties() + ("name" to TypedValue.Text("Zweite Gruppe"))
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, neueRolle, "role", roleSchema.version, 1, values))
        }
        if (berechnung) unit.execute(scope) { tx ->
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, zweiteIdentitaet, "identity",
                identity.version, 1, emptyMap()))
        }
        allowlist.apply(scope, freigabe.eintraege)
        val submitted = catalog.submit(context(), file, approval).stand
        val active = catalog.activate(context(), submitted.packageId, submitted.version, submitted.digest)
        val correlation = UUID.randomUUID().toString()
        val values = mutableMapOf(ProzessHerkunftPruefer.ATTRIBUTE to TypedValue.Text("dokumentation"))
        if (berechnung) values["x_given_name"] = TypedValue.Text("projekt")
        val created = objectPort.create(context(correlation), ObjectCreation("anlage", "identity", values))
        val instance = unit.execute(scope) { tx ->
            records.find(tx, tenant, ProcessKernel.TABLE, RecordQuery(limit = 2)).records.single()
        }
        val instanceId = (instance.fields.getValue("instance_id") as RecordValue.Uuid).value
        return HerkunftsSoll(tenant, active, created.objectId, created.version, instanceId, role, correlation)
    }

    fun wechseln(soll: HerkunftsSoll, original: Boolean) {
        val attribute = ProzessHerkunftPruefer.ATTRIBUTE
        val writer = context().copy(principalId = "W", identityId = if (original) soll.subject.toString() else null)
        objectPort.update(writer, ObjectUpdate("wechsel", "identity", soll.subject, soll.version,
            mapOf(attribute to TypedValue.Text("vertrieb"))))
        if (berechnung) unit.execute(scope) { tx ->
            standCauses.unite(tx, tenant, StandKey.Position("identity", soll.subject, "x_given_name"),
                CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(Freigabe.ISSUER, "E"))))
        }
        if (rueckweg) unit.execute(scope) { tx ->
            val edge = RelationInstance(tenant, UUID(0, 24), "zurueck", soll.subject, soll.subject, 1)
            relations.insert(tx, tenant, edge,
                CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(Freigabe.ISSUER, "K"))))
        }
    }

    fun weitereVersion(soll: HerkunftsSoll) {
        val writer = context().copy(principalId = "W")
        objectPort.update(writer, ObjectUpdate("erneut", "identity", soll.subject, 2,
            mapOf(ProzessHerkunftPruefer.ATTRIBUTE to TypedValue.Text("einkauf"))))
    }

    fun unbekannteAbteilung(soll: HerkunftsSoll) {
        val stand = StandKey.Position("identity", soll.subject, ProzessHerkunftPruefer.ATTRIBUTE)
        unit.execute(scope) { tx ->
            standCauses.unite(tx, tenant, stand, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true))
            assertEquals(true, standCauses.read(tx, tenant, stand, null).unknown)
        }
    }

    fun bestaetigen(soll: HerkunftsSoll, version: Long = 2L) {
        val stand = StandKey.Position("identity", soll.subject, ProzessHerkunftPruefer.ATTRIBUTE)
        unit.execute(scope) { tx ->
            val current = checkNotNull(objects.find(tx, tenant, "identity", soll.subject, true))
            val expected = standCauses.lockForConfirm(tx, tenant, listOf(stand)).getValue(stand)
            assertEquals(version, current.version)
            assertEquals(true, expected.unknown, "unbekannte Herkunft vor der Bestätigung")
            assertEquals(true, expected.actors.any { it.principalId == "W" })
            assertEquals(false, expected.actors.any { it.principalId == "E" })
            val actors = CauseSet.of(setOf(CauseOrigin.CAUSES_CONFIRMATION),
                setOf(ActorRecord(Freigabe.ISSUER, "V"), ActorRecord(Freigabe.ISSUER, "F")))
            standCauses.confirm(tx, tenant, stand, actors, ConfirmedFrom.Version(current.version), expected)
        }
    }

    fun advance(execution: ProcessExecutionRef) = processes.advance(execution).next

    /** Die bestehende Zuweisung wird in einer weiteren gebundenen Transaktion regulär geprüft und angewendet. */
    fun wiederholen(causes: CauseSet): CommandResult.Outcome = unit.execute(scope) { tx ->
        val first = spur.preparations.single()
        val context = first.context.copy(commandId = first.context.commandId.substringBeforeLast(':') + ":1", causes = causes)
        val prepared = assignment.assign.prepare(tx, context, first.fields, emptyList())
        assertEquals(CommandResult.Outcome.NO_EFFECT, prepared.outcome)
        assignment.assign.apply(tx, prepared).outcome
    }

    fun zuweisungen(): Long = unit.execute(scope) { tx ->
        records.count(tx, tenant, AssignmentGate.TABLE, RecordQuery(limit = 2))
    }

    fun lesen(soll: HerkunftsSoll): HerkunftsSpeicherstand = unit.execute(scope) { tx ->
        val assignment = records.find(tx, tenant, AssignmentGate.TABLE, RecordQuery(limit = 2)).records.single()
        val assignmentId = UUID.fromString((assignment.fields.getValue("assignment_id") as TypedValue.Text).value)
        val command = spur.commands.single().value
        val version = objects.read(tx, tenant, "identity", soll.subject, soll.version, soll.version).single()
        val event = outbox.unsent(tx, tenant, null, 20).single { it.type == "ObjectChanged.v2" }
        val storedAudit = auditChain.records(tx, scope, null, 20).map { it.event.draft }
            .single { it.action == AssignmentGate.ROLE_ASSIGNMENT_CHANGE }
        HerkunftsSpeicherstand(tx, version, event,
            checkNotNull(records.get(tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(soll.instanceId)),
                LockMode.NONE)), assignment,
            checkNotNull(relations.find(tx, tenant, AssignmentGate.ROLE_ASSIGNMENT, assignmentId)),
            checkNotNull(commands.lock(tx, tenant, command.key)), storedAudit,
            checkNotNull(records.get(tx, tenant, "iam_assignment_revision", listOf(RecordValue.Uuid(soll.subject)),
                LockMode.NONE)),
            standCauses.read(tx, tenant, StandKey.Assignments(soll.subject, soll.role), null))
    }

    private fun context(correlation: String = UUID.randomUUID().toString()) = SecurityContext(
        "dokumentations-administration", "USER", Freigabe.ISSUER, tenant.value, null,
        setOf("iam-admin"), now, correlation,
    )

    private fun roleProperties(): Map<String, ObjectValue> = mapOf(
        "name" to TypedValue.Text("Dokumentationsgruppe"), "description" to TypedValue.Text("Neutraler Testbestand"),
        "permissions" to ObjectValue.TextList(emptyList()),
        "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"dokumentation-owner\"]")),
        "approvalRequired" to TypedValue.Bool(false),
        "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
        "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
    )

    private fun beobachteteAuswertung() = object :
        ProcessCandidateCauseEvaluation, ObservedProcessCandidateEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses {
            if (neuZuerst && subject.inputObjectVersion == 1L) {
                val current = checkNotNull(objects.find(tx, tenantId, "identity", subject.instance.id, false))
                val candidate = CandidateSubject(current, current.version, evaluatedAttributes = emptySet())
                evaluation.evaluateWithCauses(tx, tenantId, step, candidate, results, correlationId)
            }
            return evaluation.evaluateWithCauses(tx, tenantId, step, subject, results, correlationId).also {
                it.fieldNodes["roleId"]?.let { nodes ->
                    rollenLesungen += nodes.flatMap { node -> node.reads }.map { read -> read.version }
                }
                spur.evaluations += HerkunftsSpur.Auswertung(
                    tx, tenantId, step, subject, correlationId, checkNotNull(it.observed),
                )
            }
        }

        override fun evaluateRecorded(
            tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
        ) = evaluation.evaluateRecorded(tx, tenantId, step, field, inputs)

        override fun calculationInputs(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
        ) = evaluation.calculationInputs(tx, tenantId, typeId, attributeIds)
    }

    private fun beobachteteHistorie() = object : ObjectVersionProvenanceStore by objects {
        override fun read(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
            throughVersion: Long,
        ) = objects.read(tx, tenantId, typeId, objectId, fromVersion, throughVersion).also {
            spur.histories += HerkunftsSpur.Historie(tx, tenantId, typeId, objectId, fromVersion, throughVersion, it)
        }
    }

    private fun beobachteteZuweisung(handler: ProcessCandidateCommandHandler) =
        object : ProcessCandidateCommandHandler by handler {
            override fun prepare(
                tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
                fieldProvenance: List<ProcessFieldProvenance>,
            ) = handler.prepare(tx, context, fields, fieldProvenance).also {
                spur.preparations += HerkunftsSpur.Vorbereitung(tx, context, fields, it)
            }

            override fun apply(tx: Transaction, prepared: PreparedProcessCommand) = handler.apply(tx, prepared).also {
                spur.applications += HerkunftsSpur.Anwendung(tx, prepared, it)
            }
        }

    private fun beobachteteSaetze() = object : RecordStore by records {
        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            records.insert(tx, tenantId, table, record)
            if (table == AssignmentGate.TABLE) {
                spur.assignments += HerkunftsSpur.Schreibung(tx, checkNotNull(tenantId), record)
            }
        }
    }

    private fun beobachteteBefehle() = object : CommandStore by commands {
        override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
            commands.put(tx, tenantId, record)
            if (record.key.caller is CommandCaller.Process) {
                spur.commands += HerkunftsSpur.Schreibung(tx, tenantId, record)
            }
        }
    }

    private fun beobachtetesAudit() = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            audit.append(tx, scope, events)
            events.filter { it.action == AssignmentGate.ROLE_ASSIGNMENT_CHANGE }.forEach {
                spur.audits += HerkunftsSpur.Schreibung(tx, checkNotNull(it.tenantId), it)
            }
        }
    }

    private fun meldungen() = DesiredStateParticipant { tx, tenantId, identities, causes, correlation ->
        spur.notifications += HerkunftsSpur.Schreibung(tx, tenantId,
            HerkunftsSpur.Meldung(identities, causes, correlation))
    }

    private fun rolle(role: UUID): String {
        val original = """{"op":"literal","type":"UUID","value":"$role"}"""
        if (!wechsel) return original
        if (rueckweg) {
            val direkt = """{"op":"attr","source":"resource","name":"x_department"}"""
            val pfad = """{"op":"attr","source":"resource","name":"x_department","path":["zurueck"]}"""
            val vergleich = if (neuZuerst) "$pfad,$direkt" else "$direkt,$pfad"
            return """{"op":"if","args":[{"op":"eq","args":[$vergleich]},
                {"op":"literal","type":"UUID","value":"$neueRolle"},$original]}"""
        }
        return """{"op":"if","args":[{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"x_department"},
            {"op":"literal","type":"TEXT","value":"dokumentation"}]},$original,
            {"op":"literal","type":"UUID","value":"$neueRolle"}]}"""
    }

    private fun berechnen() = if (!berechnung) "" else """
        {"stepId":"write","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
          "typeId":{"op":"literal","type":"TEXT","value":"identity"},
          "objectId":{"op":"if","args":[{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"x_department"},
            {"op":"literal","type":"TEXT","value":"dokumentation"}]},
            {"op":"attr","source":"resource","name":"${'$'}id"},
            {"op":"literal","type":"UUID","value":"$zweiteIdentitaet"}]},
          "properties":{"x_department":{"op":"attr","source":"resource","name":"x_given_name"}}
        }},
    """

    private fun paket(role: UUID): ByteArray = """
        {
          "formatVersion":"1", "packageId":"dokumentation", "version":"1.0.0",
          "metadata": {"beschreibung":"Legitime Zuweisung einer Dokumentationsgruppe"},
          "schemaRefs":["identity"], "rules":[{
            "ruleId":"dokumentation", "typeId":"identity",
            "when":${if (wechsel) """{"op":"literal","type":"BOOLEAN","value":true}""" else
              """{"op":"eq", "args":[{"op":"attr","source":"resource","name":"x_department"},
              {"op":"literal","type":"TEXT","value":"dokumentation"}]}"""}, "effect":{"kind":"DECIDE","decision":"DOKUMENTATION","explanation":"Dokumentationsabteilung"}
          }], "processes":[{
            "id":"regular_assignment",
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
            "steps":[
              {"stepId":"check","type":"EVALUATE_RULE","ruleId":"dokumentation"},
              {"stepId":"route","type":"BRANCH","on":"check","then":"${if (berechnung) "write" else "assign"}",
                "otherwise":"END"},
              ${berechnen()}
              {"stepId":"assign","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
                "roleId":${rolle(role)}
              }},
              {"stepId":"confirm","type":"EVALUATE_RULE","ruleId":"dokumentation"}
            ]
          }]
        }
    """.trimIndent().toByteArray()
}
