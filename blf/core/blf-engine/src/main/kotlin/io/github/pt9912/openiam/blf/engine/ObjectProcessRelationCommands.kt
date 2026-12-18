package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Relationsbefehle eines Prozesses (SPEC-401 Nr. 1 und Nr. 3 b)) in der Transaktion des Schritts. Ein Befehl fragt den
 * Port nicht (SPEC-401 Nr. 2); er prüft verwaltete Typen und Relationen, die Enden, die Kardinalität, jeden
 * `MutationGuard` und die Vorteile der auslösenden Urheber (SPEC-386 Nr. 4, Nr. 8 c), SPEC-402 Nr. 9) und wirkt ganz
 * oder gar nicht. Handelnder des Audits ist [PROCESS_ACTOR] (SPEC-348 Nr. 11); die Ereignisse tragen die `causes` der
 * Instanz. Mit `unknown` führt allein `DELETE_RELATION` aus (SPEC-402 Nr. 8).
 *
 * Bei der Standwahl (SPEC-401 Nr. 3 b)) führt `prepare` Sperren und alle Prüfungen bis zum Rechtevergleich aus und
 * schreibt nichts; `apply` schreibt Relationen, Ereignisse und Audit des vorbereiteten Befehls oder gibt das
 * vorbereitete `NO_EFFECT` zurück. `execute` ist `apply` nach `prepare` in derselben Transaktion.
 *
 * Eine Abweisung ist [CommandRejected] (SPEC-401 Nr. 3 e)); ein Ereignis `REJECTED` tragen die Abweisungen nach
 * SPEC-123 e) und `CAUSES_MISSING`, `RELATION_INVALID` und eine Kennung außerhalb der Form keines.
 * `PERSISTENCE_UNAVAILABLE`, `ACCESS_DENIED` und `TransactionFailed` reichen unverändert durch.
 *
 * Grenze: Die Frage an den Port bei einem geschützten Merkmal (SPEC-382 Nr. 5 f)) und die Prüfung nach SPEC-404 laufen
 * hier nicht.
 */
class ObjectProcessRelationCommands internal constructor(
    private val objects: ObjectStore,
    private val catalog: CatalogView,
    private val relationWriter: ObjectRelationWriter,
    private val writer: EngineObjectWriter,
    private val mutations: ObjectMutationHooks,
    private val rights: ObjectMutationRights?,
    private val isManagedType: (String) -> Boolean,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val effectIds: () -> UUID,
) {
    /**
     * Die Handler der drei Befehle; [persons] vergleicht die Personen der Einträge mit `ACTIVATION` und `TARGET_CHANGE`
     * nach dem Stand der Prüfung (SPEC-402 Nr. 9 e)), ohne sie zählen diese Einträge.
     */
    fun handlers(persons: ActorPersons?): List<ProcessCommandHandler> = DECLARATIONS.map { Handler(it, persons) }

    /**
     * Sperrart des Rechtezählers für einen Relationsbefehl (SPEC-386 Nr. 6): `ADVANCE`, wenn die Relationsart auf einem
     * Weg des aktiven Modells oder einem Leseweg einer Regel liegt, die ein gezähltes Attribut schreibt; sonst
     * `SHARED`. Für eine andere Befehlsart `null`.
     */
    fun mode(tx: Transaction, tenantId: TenantId, commandType: String, fields: Map<String, TypedValue>): CounterMode? {
        if (DECLARATIONS.none { it.commandType == commandType }) return null
        val relationTypeId = (fields[RELATION_TYPE_ID] as? TypedValue.Text)?.value
        if (relationTypeId == null || !IDENTIFIER.matches(relationTypeId)) return CounterMode.SHARED
        return writer.prepareRelation(tx, tenantId, relationTypeId)?.mode ?: CounterMode.SHARED
    }

    private inner class Handler(
        declaration: CommandDeclaration, private val persons: ActorPersons?,
    ) : ProcessCandidateCommandHandler {
        override val commandType = declaration.commandType
        override val fields = declaration.fields

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>,
        ): CommandResult = apply(tx, prepare(tx, context, fields, emptyList()))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            val command = RelationCommand.of(commandType, fields)
            return try {
                prepare(tx, context, command, persons)
            } catch (rejection: AuditedRejection) {
                val event = mutations.rejectionEvent(tx, context.tenantId, rejection.event)
                throw CommandRejected(rejection.code.name, event)
            } catch (failure: BlfException) {
                if (failure.code !in WITHOUT_EVENT) throw failure
                throw CommandRejected(failure.code.name)
            }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            require(prepared is Prepared && prepared.owner === this@ObjectProcessRelationCommands) {
                "fremder vorbereiteter Befehl"
            }
            return prepared.noEffect ?: write(tx, prepared)
        }
    }

    /** Ein vorbereiteter Relationsbefehl; [noEffect] ist das Ergebnis ohne Wirkung, sonst schreibt [write]. */
    private inner class Prepared(
        val context: ProcessCommandContext,
        val stored: UUID,
        val plan: RelationPlan,
        val write: WriteContext,
        val checked: ObjectMutationRights.Checked?,
        val noEffect: CommandResult?,
    ) : PreparedProcessCommand {
        val owner = this@ObjectProcessRelationCommands
        override val outcome = noEffect?.outcome ?: CommandResult.Outcome.APPLIED
    }

    private fun prepare(
        tx: Transaction, context: ProcessCommandContext, command: RelationCommand, persons: ActorPersons?,
    ): Prepared {
        val tenantId = context.tenantId
        val relationTypeId = command.relationTypeId
        if (!IDENTIFIER.matches(relationTypeId)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val rejection = rejectionTarget(context, command)
        if (context.causes.unknown && command.kind != Kind.DELETE) throw rejection.of(ErrorCode.CAUSES_MISSING)
        val prepared = writer.prepareRelation(tx, tenantId, relationTypeId)
        mutations.lock(tx, tenantId, MutationTargets(null, setOf(relationTypeId)))
        val handle = prepared?.let { LoadRejections.model { checkNotNull(rights).guard.open(tx, tenantId) } }
        val declaration = catalog.relation(relationTypeId)
        val sourceType = objects.typeOf(tx, tenantId, command.sourceId)
        val observed = declaration?.let { previous(tx, tenantId, command) }
        val source = sourceType?.let { RelationEnd(it, command.sourceId) }
        val additions = command.targetId?.let { listOf(RelationAddition(relationTypeId, it)) }.orEmpty()
        val locked = relationWriter.lockCommandObjects(tx, tenantId, source, additions, listOfNotNull(observed))
        val current = declaration?.let { previous(tx, tenantId, command) }
        if (current != observed) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        checkManaged(declaration, rejection)
        if (declaration == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val stored = source?.let(locked::get) ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
        checkEnds(tx, tenantId, declaration, stored.typeId, additions)
        val plan = relationWriter.plan(tx, tenantId, stored.id, listOf(declaration.definition), additions,
            listOfNotNull(current))
        val write = WriteContext(
            tenantId, context.causes, triggering(tx, context, persons), context.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
        mutations.rejection(tx, write) { plan.mutation(stored.id) }?.let { throw rejection.of(it) }
        if (!plan.changes) {
            val result = CommandResult(
                CommandResult.Outcome.NO_EFFECT, plan.requested.singleOrNull()?.second?.relationId,
            )
            return Prepared(context, stored.id, plan, write, null, result)
        }
        val checked = checkRights(tx, context, prepared, handle, write, plan, stored.id, rejection)
        return Prepared(context, stored.id, plan, write, checked, null)
    }

    /** Schreibt den vorbereiteten Befehl: Relationen, Teilnehmer, Ereignisse und Audit. */
    private fun write(tx: Transaction, prepared: Prepared): CommandResult {
        val (context, write, checked) = Triple(prepared.context, prepared.write, prepared.checked)
        val tenantId = context.tenantId
        val plan = prepared.plan
        val deletions = plan.removed.associateWith { writer.effects.beforeRelationDeletion(tx, it, write, null) }
        val applied = relationWriter.apply(tx, tenantId, prepared.stored, plan)
        mutations.applied(tx, tenantId, applied.mutation())
        val effects = writer.effects
        val events = applied.removed.map { effects.relation(tx, it, write, deletions.getValue(it), PROCESS_ACTOR) } +
            applied.added.map { effects.relation(tx, it, write, actor = PROCESS_ACTOR) }
        audit.append(tx, TransactionScope.Tenant(tenantId), events.map { processed(context, it, checked) })
        val resource = applied.requested.singleOrNull() ?: applied.removed.single()
        return CommandResult(CommandResult.Outcome.APPLIED, resource.relationId)
    }

    /** Die Relation zum bisherigen Ziel: bei `DELETE_RELATION` `targetId`, sonst `previousTargetId`. */
    private fun previous(tx: Transaction, tenantId: TenantId, command: RelationCommand): RelationInstance? {
        val target = command.removedTargetId ?: return null
        return relationWriter.bySource(tx, tenantId, command.relationTypeId, command.sourceId)
            .firstOrNull { it.targetId == target }
    }

    private fun checkManaged(declaration: RegisteredRelation?, rejection: ObjectRejectionTarget) {
        if (declaration == null) return
        if (isManagedType(declaration.sourceTypeId)) throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        if (relationWriter.managed(declaration)) {
            throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED, declaration.definition.relationId)
        }
    }

    /** Typ der Quelle und jedes neuen Ziels (`RELATION_INVALID`). */
    private fun checkEnds(
        tx: Transaction, tenantId: TenantId, declaration: RegisteredRelation, sourceTypeId: String,
        additions: List<RelationAddition>,
    ) {
        if (sourceTypeId != declaration.sourceTypeId) throw BlfException(ErrorCode.RELATION_INVALID)
        val targetType = declaration.definition.targetTypeId
        if (additions.any { objects.typeOf(tx, tenantId, it.targetId) != targetType }) {
            throw BlfException(ErrorCode.RELATION_INVALID)
        }
    }

    /**
     * Vorteile der auslösenden Urheber im Kontext `PROCESSING` (SPEC-386 Nr. 4 f), Nr. 8 c)); ohne gebundene Prüfung
     * die Prüfung des aktiven Modells.
     */
    private fun checkRights(
        tx: Transaction, context: ProcessCommandContext, prepared: ObjectMutationRights.Prepared?,
        handle: RightsChangeHandle?, write: WriteContext, plan: RelationPlan, source: UUID,
        rejection: ObjectRejectionTarget,
    ): ObjectMutationRights.Checked? {
        if (prepared == null) {
            checkActiveModel(tx, context, rejection)
            return null
        }
        return checkNotNull(rights).check(tx, prepared, checkNotNull(handle), clock.now(), write, emptyList(), plan,
            source, rejection, RightsCheckContext.PROCESSING)
    }

    /** Ohne gebundene Prüfung weist ein aktives Modell ab (SPEC-386 Nr. 5). */
    private fun checkActiveModel(tx: Transaction, context: ProcessCommandContext, rejection: ObjectRejectionTarget) {
        try {
            if (catalog.activeModel(tx, TransactionScope.Tenant(context.tenantId)) != null) {
                throw rejection.of(ErrorCode.POLICY_UNAVAILABLE)
            }
        } catch (failure: RejectedModelLoad) {
            val event = failure.stand.loadRejection(
                context.tenantId, context.correlationId, failure.code, clock.now(), effectIds(),
            )
            throw CommandRejected(ErrorCode.POLICY_UNAVAILABLE.name, event)
        }
    }

    private fun rejectionTarget(context: ProcessCommandContext, command: RelationCommand) = ObjectRejectionTarget(
        context.tenantId, PROCESS_ACTOR, context.correlationId, clock, effectIds,
        if (command.kind == Kind.DELETE) "RELATION_DELETE" else "RELATION_CREATE", command.relationTypeId, null,
    ) { processed(context, it, null) }

    private fun processed(
        context: ProcessCommandContext, event: AuditEventDraft, checked: ObjectMutationRights.Checked?,
    ): AuditEventDraft = event.copy(
        rulePackageId = context.process.packageId,
        rulePackageVersion = context.process.definitionVersion,
        decisionId = context.decisionId,
        rightsChange = checked?.audit ?: event.rightsChange,
    )

    /**
     * Die auslösenden Urhebereinträge (SPEC-402 Nr. 9 e) und g)). Ein Eintrag mit `OWN_ASSIGNMENT` zählt nicht. Ein
     * Eintrag mit `ACTIVATION` oder `TARGET_CHANGE` zählt nicht, wenn mindestens ein zweiter Eintrag denselben Bezug
     * trägt und nach [persons] keine zwei Einträge dieses Bezugs dieselbe Person sind; sonst zählt er. Jeder Eintrag
     * ohne `onlyBy` zählt.
     *
     * Grenze: Die Einträge nennen ihre Rolle nicht. SPEC-402 Nr. 9 e) knüpft die Ausnahme bei `ACTIVATION` an Ersteller
     * und Freigebenden; verglichen wird hier jedes Paar mit demselben Bezug, auch mit dem Eintrag des Aktivierenden. Ob
     * die zählenden Zustimmenden einer Anfrage nach dem Stand der Prüfung dieselbe Person wie der Antragsteller sind,
     * prüft der Handler nicht. Träger beider Grenzen: slice-530.
     */
    private fun triggering(
        tx: Transaction, context: ProcessCommandContext, persons: ActorPersons?,
    ): List<ActorRecord> {
        val actors = context.causes.actors.toList()
        return actors.filterNot { actor ->
            when (val bond = actor.onlyBy) {
                null -> false
                is OnlyBy.OwnAssignment -> true
                is OnlyBy.Activation, is OnlyBy.TargetChange -> persons != null &&
                    distinctPersons(tx, context.tenantId, actors.filter { it.onlyBy == bond }, persons)
            }
        }
    }

    /** Mindestens zwei Einträge, von denen nach [persons] keine zwei dieselbe Person sind. */
    private fun distinctPersons(
        tx: Transaction, tenantId: TenantId, group: List<ActorRecord>, persons: ActorPersons,
    ): Boolean = group.size >= 2 && group.withIndex().none { (index, first) ->
        group.drop(index + 1).any { persons.samePerson(tx, tenantId, first, it) }
    }

    private enum class Kind { CREATE, DELETE, REPLACE }

    private class RelationCommand(
        val kind: Kind, val relationTypeId: String, val sourceId: UUID,
        val targetId: UUID?, val removedTargetId: UUID?,
    ) {
        companion object {
            fun of(commandType: String, fields: Map<String, TypedValue>): RelationCommand {
                val relationTypeId = text(fields, RELATION_TYPE_ID)
                val sourceId = uuid(fields, SOURCE_ID)
                val targetId = uuid(fields, TARGET_ID)
                return when (commandType) {
                    CREATE_RELATION -> RelationCommand(Kind.CREATE, relationTypeId, sourceId, targetId, null)
                    DELETE_RELATION -> RelationCommand(Kind.DELETE, relationTypeId, sourceId, null, targetId)
                    else -> RelationCommand(Kind.REPLACE, relationTypeId, sourceId, targetId,
                        uuid(fields, PREVIOUS_TARGET_ID))
                }
            }

            private fun text(fields: Map<String, TypedValue>, name: String): String =
                (fields[name] as? TypedValue.Text)?.value
                    ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "$name fehlt")

            private fun uuid(fields: Map<String, TypedValue>, name: String): UUID = try {
                UUID.fromString(text(fields, name))
            } catch (_: IllegalArgumentException) {
                throw BlfException(ErrorCode.EVALUATION_ERROR, "$name ist keine UUID")
            }
        }
    }

    companion object {
        const val CREATE_RELATION = "CREATE_RELATION"
        const val DELETE_RELATION = "DELETE_RELATION"
        const val REPLACE_RELATION = "REPLACE_RELATION"
        const val RELATION_TYPE_ID = "relationTypeId"
        const val SOURCE_ID = "sourceId"
        const val TARGET_ID = "targetId"
        const val PREVIOUS_TARGET_ID = "previousTargetId"

        /** Handelnder eines Prozessschritts (SPEC-348 Nr. 11). */
        val PROCESS_ACTOR = Actor("system", "process")

        private fun field(name: String, type: AttributeType) = FieldDeclaration(name, type, required = true)

        private val ENDS = listOf(field(RELATION_TYPE_ID, AttributeType.TEXT), field(SOURCE_ID, AttributeType.UUID))

        /** Die Befehle mit ihren Feldern nach der Tabelle in SPEC-401 Nr. 1. */
        val DECLARATIONS = listOf(
            CommandDeclaration(CREATE_RELATION, ENDS + field(TARGET_ID, AttributeType.UUID), candidate = true),
            CommandDeclaration(DELETE_RELATION, ENDS + field(TARGET_ID, AttributeType.UUID), candidate = true),
            CommandDeclaration(REPLACE_RELATION,
                ENDS + field(PREVIOUS_TARGET_ID, AttributeType.UUID) + field(TARGET_ID, AttributeType.UUID),
                candidate = true),
        )

        /** Codes einer Abweisung ohne Ereignis (SPEC-123 e) und f)). */
        private val WITHOUT_EVENT = setOf(ErrorCode.RELATION_INVALID, ErrorCode.SCHEMA_VALIDATION_FAILED)

        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
    }
}

/** Ob zwei Urhebereinträge nach dem Stand in der Transaktion dieselbe Person sind (SPEC-402 Nr. 9 e)). */
fun interface ActorPersons {
    fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord): Boolean
}
