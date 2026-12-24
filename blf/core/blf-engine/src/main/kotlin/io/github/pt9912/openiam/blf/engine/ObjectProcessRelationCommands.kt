package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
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
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.util.UUID

/**
 * Relationsbefehle eines Prozesses (SPEC-401 Nr. 1 und Nr. 3 b)) in der Transaktion des Schritts. Ein Befehl fragt den
 * Port nicht (SPEC-401 Nr. 2); er prüft verwaltete Typen und Relationen, die Enden, die Kardinalität, jeden
 * `MutationGuard` und die Vorteile der auslösenden Urheber (SPEC-386 Nr. 4, Nr. 8 c), SPEC-402 Nr. 9) und wirkt ganz
 * oder gar nicht. Handelnder des Audits ist [PROCESS_ACTOR] (SPEC-348 Nr. 11); die Ereignisse tragen die `causes` der
 * Prüfung: die des Kontexts, vereinigt mit den Mengen der Kantenmenge und von `$id` der Quelle und jedes genannten
 * Ziels und der Stände, die eine Validierung liest (SPEC-402 Nr. 7 f)). Mit `unknown` führt allein `DELETE_RELATION`
 * aus (SPEC-402 Nr. 8).
 *
 * Ein wirksamer Befehl wertet die aktiven Validierungen am Objekt der Quelle mit den vorgesehenen Beziehungen aus
 * (SPEC-461 Nr. 3), auch `DELETE_RELATION`. `prepare` liest und rechnet sie vor dem Rechtevergleich und meldet sie
 * danach; ein Fehler beim Laden der Stände und `PSEUDONYMIZATION_UNAVAILABLE` enden sofort.
 *
 * Bei der Standwahl (SPEC-401 Nr. 3 b)) führt `prepare` Sperren und alle Prüfungen samt Rechtevergleich aus und
 * schreibt nichts; `apply` schreibt Relationen, Ereignisse und Audit des vorbereiteten Befehls oder gibt das
 * vorbereitete `NO_EFFECT` zurück. `execute` ist `apply` nach `prepare` in derselben Transaktion.
 *
 * Eine Abweisung ist [CommandRejected] (SPEC-401 Nr. 3 e)); ein Ereignis `REJECTED` tragen die Abweisungen nach
 * SPEC-123 e) und `CAUSES_MISSING`; keines tragen `RELATION_INVALID`, auch aus einer Verletzung beim Einfügen,
 * `UNIQUENESS_VIOLATED` beim Einfügen, `OBJECT_VERSION_CONFLICT` beim Entfernen, `PSEUDONYMIZATION_UNAVAILABLE` und
 * eine Kennung außerhalb der Form.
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
    private val validation: CommandValidation,
    private val isManagedType: (String) -> Boolean,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val effectIds: () -> UUID,
) {
    private val checks = ProcessCommandChecks(catalog, clock, effectIds)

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
    fun mode(tx: Transaction, tenantId: TenantId, commandType: String, fields: Map<String, ObjectValue>): CounterMode? {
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
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult = apply(tx, prepare(tx, context, fields, emptyList()))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            val command = RelationCommand.of(commandType, fields)
            return rejected(tx, context) { prepare(tx, context, command, persons) }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            require(prepared is Prepared && prepared.owner === this@ObjectProcessRelationCommands) {
                "fremder vorbereiteter Befehl"
            }
            return rejected(tx, prepared.context) {
                prepared.noEffect?.also {
                    relationWriter.unchanged(tx, prepared.context.tenantId, prepared.stand, prepared.write.causes)
                }
                    ?: write(tx, prepared)
            }
        }
    }

    /** Übersetzt die Abweisungen von Vorbereitung und Schreiben in [CommandRejected] (SPEC-401 Nr. 3 e)). */
    private fun <T> rejected(tx: Transaction, context: ProcessCommandContext, work: () -> T): T = try {
        work()
    } catch (rejection: AuditedRejection) {
        val event = mutations.rejectionEvent(tx, context.tenantId, rejection.event)
        throw CommandRejected(rejection.code.name, event)
    } catch (failure: BlfException) {
        if (failure.code !in WITHOUT_EVENT) throw failure
        throw CommandRejected(failure.code.name)
    }

    /** Ein vorbereiteter Relationsbefehl; [noEffect] ist das Ergebnis ohne Wirkung, sonst schreibt [write]. */
    private inner class Prepared(
        val context: ProcessCommandContext,
        val stored: UUID,
        val plan: RelationPlan,
        val write: WriteContext,
        val checked: ObjectMutationRights.Checked?,
        val stand: StandKey.Edges,
        val noEffect: CommandResult?,
    ) : PreparedProcessCommand {
        val owner = this@ObjectProcessRelationCommands
        override val outcome = noEffect?.outcome ?: CommandResult.Outcome.APPLIED
    }

    private fun prepare(
        tx: Transaction, chosen: ProcessCommandContext, command: RelationCommand, persons: ActorPersons?,
    ): Prepared {
        val tenantId = chosen.tenantId
        val relationTypeId = command.relationTypeId
        if (!IDENTIFIER.matches(relationTypeId)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val rejection = rejectionTarget(chosen, command)
        checkKnown(chosen, command, rejection)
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
        val stand = StandKey.Edges(stored.typeId, stored.id, relationTypeId)
        val ends = locked.values.filterNotNull().map { StandKey.Position(it.typeId, it.id) }
        val context = checks.reading(tx, chosen, writer.requiredStandCauses(), listOf(stand) + ends)
        checkKnown(context, command, rejection)
        val write = WriteContext(
            tenantId, context.causes, checks.triggering(tx, context, persons), context.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
        mutations.rejection(tx, write) { plan.mutation(stored.id) }?.let { throw rejection.of(it) }
        if (!plan.changes) {
            val result = CommandResult(
                CommandResult.Outcome.NO_EFFECT, plan.requested.singleOrNull()?.second?.relationId,
            )
            return Prepared(context, stored.id, plan, write, null, stand, result)
        }
        val read = validation.read(tx, stored, plan)
        val validated = read?.stands(written = emptySet(), created = false).orEmpty()
        val judged = checks.reading(tx, context, writer.requiredStandCauses(), validated)
        checkKnown(judged, command, rejection)
        val judgedWrite = checks.judging(tx, write, judged, persons)
        val checked = checkRights(tx, judged, prepared, handle, judgedWrite, plan, stored.id, rejection)
        validation.report(read, rejection)
        val effective = judgedWrite.copy(evaluations = rejection.evaluated.entries())
        return Prepared(judged, stored.id, plan, effective, checked, stand, null)
    }

    /** Schreibt den vorbereiteten Befehl: Relationen, Teilnehmer, Ereignisse und Audit. */
    private fun write(tx: Transaction, prepared: Prepared): CommandResult {
        val (context, write, checked) = Triple(prepared.context, prepared.write, prepared.checked)
        val tenantId = context.tenantId
        val plan = prepared.plan
        val deletions = plan.removed.associateWith { writer.effects.beforeRelationDeletion(tx, it, write, null) }
        val applied = relationWriter.apply(tx, tenantId, prepared.stored, plan, write.causes)
        mutations.applied(tx, tenantId, applied.mutation(), write.causes, write.correlationId)
        val effects = writer.effects
        val events = applied.removed.map { effects.relation(tx, it, write, deletions.getValue(it), PROCESS_ACTOR) } +
            applied.added.map { effects.relation(tx, it, write, actor = PROCESS_ACTOR) }
        audit.append(tx, TransactionScope.Tenant(tenantId), events.map { checks.processed(context, it, checked) })
        val resource = applied.requested.singleOrNull() ?: applied.removed.single()
        return CommandResult(CommandResult.Outcome.APPLIED, resource.relationId)
    }

    /** Die Relation zum bisherigen Ziel: bei `DELETE_RELATION` `targetId`, sonst `previousTargetId`. */
    private fun previous(tx: Transaction, tenantId: TenantId, command: RelationCommand): RelationInstance? {
        val target = command.removedTargetId ?: return null
        return relationWriter.bySource(tx, tenantId, command.relationTypeId, command.sourceId)
            .firstOrNull { it.targetId == target }
    }

    /** Mit `unknown` führt allein `DELETE_RELATION` aus (SPEC-402 Nr. 8). */
    private fun checkKnown(
        context: ProcessCommandContext, command: RelationCommand, rejection: ObjectRejectionTarget,
    ) {
        if (context.causes.unknown && command.kind != Kind.DELETE) throw rejection.of(ErrorCode.CAUSES_MISSING)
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
            checks.checkActiveModel(tx, context, rejection)
            return null
        }
        return checkNotNull(rights).check(tx, prepared, checkNotNull(handle), clock.now(), write, emptyList(), plan,
            source, rejection, RightsCheckContext.PROCESSING)
    }

    private fun rejectionTarget(context: ProcessCommandContext, command: RelationCommand) = checks.rejectionTarget(
        context, if (command.kind == Kind.DELETE) "RELATION_DELETE" else "RELATION_CREATE", command.relationTypeId,
        null,
    )

    private enum class Kind { CREATE, DELETE, REPLACE }

    private class RelationCommand(
        val kind: Kind, val relationTypeId: String, val sourceId: UUID,
        val targetId: UUID?, val removedTargetId: UUID?,
    ) {
        companion object {
            fun of(commandType: String, fields: Map<String, ObjectValue>): RelationCommand {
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

            private fun text(fields: Map<String, ObjectValue>, name: String): String =
                (fields[name] as? TypedValue.Text)?.value
                    ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "$name fehlt")

            private fun uuid(fields: Map<String, ObjectValue>, name: String): UUID = try {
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
        private val WITHOUT_EVENT = setOf(
            ErrorCode.RELATION_INVALID, ErrorCode.SCHEMA_VALIDATION_FAILED, ErrorCode.OBJECT_VERSION_CONFLICT,
            ErrorCode.UNIQUENESS_VIOLATED, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
        )

        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
    }
}

/** Ob zwei Urhebereinträge nach dem Stand in der Transaktion dieselbe Person sind (SPEC-402 Nr. 9 e)). */
fun interface ActorPersons {
    fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord): Boolean
}
