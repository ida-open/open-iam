package io.github.pt9912.openiam.blf.engine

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
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.model.LoadRejections
import java.math.BigDecimal
import java.util.UUID

/**
 * Objektbefehle eines Prozesses (SPEC-401 Nr. 1 und Nr. 1 e)) in der Transaktion des Schritts. Ein Befehl fragt den
 * Port nicht (SPEC-401 Nr. 2); er prüft verwaltete Typen, das Schema von `typeId`, jeden `MutationGuard` und die
 * Vorteile der auslösenden Urheber (SPEC-386 Nr. 4, Nr. 8 c), SPEC-402 Nr. 9) und wirkt ganz oder gar nicht.
 * Handelnder von Objektereignis und Audit ist [ProcessCommandChecks.PROCESS_ACTOR] (SPEC-348 Nr. 11); beide tragen
 * die `causes` der Prüfung: die des Kontexts, der Schutzlagen, der Wächter und der Validierungen, bei
 * `UPDATE_OBJECT` mit der Menge von `$id` des Objekts (SPEC-402 Nr. 7 f)). Mit `unknown` führt kein Objektbefehl aus
 * (SPEC-402 Nr. 8).
 *
 * Ein Feld `properties.<attributeId>` nennt ein Attribut. `UPDATE_OBJECT` schreibt mit der unter der Objektsperre
 * gelesenen Version, beide Befehle mit der `schemaVersion` des Snapshots (SPEC-401 Nr. 1 e) (3)). Ein
 * `TypedValue.Integer` an einem `DECIMAL`-Attribut ist `DECIMAL` desselben Zahlenwerts (Nr. 1 e) (5)). Nennt der
 * Befehl ein pseudonymisiertes Attribut, schreibt er stets eine Version (Nr. 1 e) (2)). `NO_EFFECT` ist ein
 * `UPDATE_OBJECT`, dessen Werte den gespeicherten gleichen; er vereinigt die Urheber jeder genannten Position
 * (SPEC-402 Nr. 7 b)).
 *
 * Die Formen neuer pseudonymisierter Werte bildet `prepare` nach Version und Schema vor jeder weiteren Prüfung, ohne
 * zu schreiben: Eigene Vorteile und Eindeutigkeit prüft es mit genau der Form, die `apply` schreibt; ein
 * `MutationGuard` sieht bei gleichem Klartext die gespeicherte (SPEC-401 Nr. 3 b), SPEC-366 Nr. 1 a)). Abweisung und
 * Ausfall der Prüfung auf eigene Vorteile gehen einem vergebenen Wert vor, auch in `execute` (SPEC-401 Nr. 4 d)).
 *
 * Ein wirksamer Befehl wertet die aktiven Validierungen des Typs am vorgesehenen Stand aus (SPEC-461 Nr. 3). `prepare`
 * liest und rechnet sie vor dem Rechtevergleich und meldet sie nach der Eindeutigkeit; ein Fehler beim Laden der Stände
 * endet sofort. Die Auswertung meldet Pseudonymisierungsfehler nach den Wächtern vor dem Rechtevergleich.
 *
 * Bei der Standwahl (SPEC-401 Nr. 3 b)) führt `prepare` Sperren und alle Prüfungen samt Rechtevergleich aus und
 * schreibt nichts; der Rechtevergleich läuft auch vor `NO_EFFECT` (Nr. 4 d)). `apply` schreibt Objekt, Ereignis und
 * Audit des vorbereiteten Befehls oder gibt das vorbereitete `NO_EFFECT` zurück. `execute` ist `apply` nach
 * `prepare` in derselben Transaktion.
 *
 * Eine Abweisung ist [CommandRejected] (SPEC-401 Nr. 3 e)). Ein Ereignis `REJECTED` tragen `CAUSES_MISSING`,
 * `MANAGED_TYPE_WRITE_REJECTED`, `OBJECT_NOT_FOUND`, ein unbekannter Typ, ein unbekanntes oder berechnetes Attribut,
 * die Abweisung eines Guards und die Prüfung auf Vorteile (SPEC-123 e)). Ohne Ereignis weisen ab:
 * `SCHEMA_VALIDATION_FAILED` für Felder außerhalb der Form und für Werte, die nicht zum Attribut passen, sowie
 * `UNIQUENESS_VIOLATED`, `OBJECT_VERSION_CONFLICT` und `PSEUDONYMIZATION_UNAVAILABLE`, die der Objektport beim Prüfen
 * oder Schreiben meldet (SPEC-440 Nr. 3). `PERSISTENCE_UNAVAILABLE` und `TransactionFailed` reichen unverändert durch.
 *
 * Grenze: Die Frage an den Port bei einem geschützten Merkmal (SPEC-382 Nr. 5 f)) und die Prüfung nach SPEC-404 laufen
 * hier nicht.
 */
class ObjectProcessObjectCommands internal constructor(
    private val objects: ObjectStore,
    private val catalog: CatalogView,
    private val writer: EngineObjectWriter,
    private val mutations: ObjectMutationHooks,
    private val rights: ObjectMutationRights?,
    private val validation: CommandValidation,
    private val isManagedType: (String) -> Boolean,
    private val audit: AuditWriter,
    private val clock: Clock,
    effectIds: () -> UUID,
) {
    private val checks = ProcessCommandChecks(catalog, clock, effectIds)

    /**
     * Die Handler der beiden Befehle; [persons] vergleicht die Personen der Einträge mit `ACTIVATION` und
     * `TARGET_CHANGE` nach dem Stand der Prüfung (SPEC-402 Nr. 9 e)), ohne sie zählen diese Einträge.
     */
    fun handlers(persons: ActorPersons?): List<ProcessCommandHandler> = DECLARATIONS.map { Handler(it, persons) }

    /**
     * Sperrart des Rechtezählers für einen Objektbefehl (SPEC-386 Nr. 6): `ADVANCE`, wenn der Befehl ein gezähltes
     * Attribut des Typs nennt oder ein Objekt eines Typs mit gezähltem Attribut anlegt; sonst `SHARED`. Für eine andere
     * Befehlsart `null`.
     */
    fun mode(tx: Transaction, tenantId: TenantId, commandType: String, fields: Map<String, ObjectValue>): CounterMode? {
        if (DECLARATIONS.none { it.commandType == commandType }) return null
        val command = try {
            ObjectCommand.of(commandType, fields)
        } catch (_: BlfException) {
            return CounterMode.SHARED
        }
        return writer.prepareMutation(tx, tenantId, listOf(command.change(null, 0)), emptySet())?.mode
            ?: CounterMode.SHARED
    }

    private inner class Handler(
        declaration: CommandDeclaration, private val persons: ActorPersons?,
    ) : ProcessCandidateCommandHandler {
        override val commandType = declaration.commandType
        override val fields = declaration.fields

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult = apply(tx, rejected(tx, context) {
            prepare(tx, context, ObjectCommand.of(commandType, fields), persons, null)
        })

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = rejected(tx, context) {
            prepare(tx, context, ObjectCommand.of(commandType, fields), persons, fieldProvenance)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            require(prepared is Prepared && prepared.owner === this@ObjectProcessObjectCommands && prepared.tx === tx) {
                "fremder vorbereiteter Befehl"
            }
            return rejected(tx, prepared.context) {
                prepared.noEffect?.also {
                    writer.unitePositions(tx, checkNotNull(prepared.change.before), prepared.positions)
                } ?: write(tx, prepared)
            }
        }
    }

    /** Ein in [tx] vorbereiteter Objektbefehl; [noEffect] ist das Ergebnis ohne Wirkung, sonst schreibt [write]. */
    private inner class Prepared(
        val tx: Transaction,
        val context: ProcessCommandContext,
        val handle: WriteHandle,
        val write: WriteContext,
        val checked: ObjectMutationRights.Checked?,
        val rejection: ObjectRejectionTarget,
        val processWrite: ProcessWriteProvenance?,
        val noEffect: CommandResult?,
        val change: PlannedObjectChange,
        val positions: StandCauses,
    ) : PreparedProcessCommand {
        val owner = this@ObjectProcessObjectCommands
        override val outcome = noEffect?.outcome ?: CommandResult.Outcome.APPLIED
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

    private fun prepare(
        tx: Transaction, chosen: ProcessCommandContext, command: ObjectCommand, persons: ActorPersons?,
        fieldProvenance: List<ProcessFieldProvenance>?,
    ): Prepared {
        val tenantId = chosen.tenantId
        val typeId = command.typeId
        val rejection = checks.rejectionTarget(chosen, command.action, typeId, command.objectId)
        if (chosen.causes.unknown) throw rejection.of(ErrorCode.CAUSES_MISSING)
        if (isManagedType(typeId)) throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        val snapshot = catalog.snapshot(typeId)
        val probe = listOf(command.change(snapshot, 0))
        val prepared = writer.prepareMutation(tx, tenantId, probe, emptySet())
        mutations.lock(tx, tenantId, MutationTargets(typeId, createsObject = command.objectId == null))
        val guard = prepared?.let { LoadRejections.model { checkNotNull(rights).guard.open(tx, tenantId) } }
        val target = command.objectId?.takeIf { snapshot != null }
        val version = target?.let { id -> version(tx, tenantId, typeId, id, rejection) } ?: 0
        val own = target?.let { listOf(StandKey.Position(typeId, it)) }.orEmpty()
        val stored = reading(tx, chosen, own, rejection)
        val opened = WriteContext(
            tenantId, stored.causes, checks.triggering(tx, stored, persons), stored.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
        val handle = writer.open(tx, opened.copy(actors = listOf(PROCESS_RECORD)),
            listOf(command.change(snapshot, version)))
        val change = plan(handle, rejection)
        val unchanged = change.before != null && change.before == change.after
        val read = if (unchanged) null else validation.read(
            tx, checkNotNull(change.after), NO_RELATIONS, change.afterEqualityForms,
        )
        val validated = read?.stands(command.properties.keys, created = change.before == null).orEmpty()
        val proposed = objectMutation(handle, writer.guardedPlan(handle), command.properties.keys)
        val (context, write) = checks.guarded(
            tx, stored, writer.requiredStandCauses(), mutations, proposed, validated, persons, rejection,
            protection = command.properties.keys.map { StandKey.Protection(typeId, it) },
        )
        read?.requireBoundReaders()
        if (prepared == null && !unchanged) checks.checkActiveModel(tx, context, rejection)
        val checked = prepared?.let { checkRights(tx, it, checkNotNull(guard), write, change, rejection) }
        writer.requireUnique(handle)
        validation.report(read, rejection)
        val noEffect = if (unchanged) CommandResult(CommandResult.Outcome.NO_EFFECT, change.before?.id) else null
        val processWrite = fieldProvenance?.let {
            ProcessWriteProvenance(context.instanceId, context.stepId, context.commandId, it)
        }
        return Prepared(
            tx, context, handle, write.copy(evaluations = rejection.evaluated.entries()), checked, rejection,
            processWrite, noEffect, change,
            command.properties.mapValues { context.causes },
        )
    }

    /** Gespeicherte Version unter der Objektsperre; ein fehlendes Objekt weist den Befehl ab. */
    private fun version(
        tx: Transaction, tenantId: TenantId, typeId: String, id: UUID, rejection: ObjectRejectionTarget,
    ): Long = objects.find(tx, tenantId, typeId, id, forUpdate = true)?.version
        ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)

    /**
     * Plan nach Version, Schema und vorgesehenen Formen; eine Verletzung weist den Befehl mit
     * ihrem Code ab.
     */
    private fun plan(
        handle: WriteHandle, rejection: ObjectRejectionTarget,
    ): PlannedObjectChange {
        try {
            writer.validateVersion(handle)
            writer.validate(handle)
        } catch (failure: AuditableObjectWriteRejection) {
            throw rejection.of(failure.code)
        }
        writer.proposeVersion(handle)
        return writer.plan(handle)
    }

    private fun checkRights(
        tx: Transaction, prepared: ObjectMutationRights.Prepared, handle: RightsChangeHandle, write: WriteContext,
        change: PlannedObjectChange, rejection: ObjectRejectionTarget,
    ): ObjectMutationRights.Checked = checkNotNull(rights).check(
        tx, prepared, handle, clock.now(), write, listOf(change), NO_RELATIONS,
        checkNotNull(change.after).id, rejection, RightsCheckContext.PROCESSING,
    )

    /** Kontext mit den Urhebern der Stände [read]; mit `unknown` weist der Befehl ab (SPEC-402 Nr. 7 f)). */
    private fun reading(
        tx: Transaction, chosen: ProcessCommandContext, read: List<StandKey>, rejection: ObjectRejectionTarget,
    ): ProcessCommandContext {
        if (read.isEmpty()) return chosen
        val context = checks.reading(tx, chosen, writer.requiredStandCauses(), read)
        if (context.causes.unknown) throw rejection.of(ErrorCode.CAUSES_MISSING)
        return context
    }

    /** Schreibt den vorbereiteten Befehl: Objekt, Ereignis, Teilnehmer und Audit. */
    private fun write(tx: Transaction, prepared: Prepared): CommandResult {
        val (context, checked) = prepared.context to prepared.checked
        val effective = prepared.write.copy(actors = listOf(PROCESS_RECORD))
        val applied = try {
            writer.afterObjectWrite(
                prepared.handle, effective, checked?.audit, checked != null, prepared.processWrite,
            ) { }.first
        } catch (failure: AuditableObjectWriteRejection) {
            throw prepared.rejection.of(failure.code)
        }
        val tenantId = context.tenantId
        mutations.applied(tx, tenantId, MutationChange(
            objects = applied.changes.map {
                PlannedObjectChange(it.before, it.after, prepared.change.afterEqualityForms)
            },
        ), effective.causes, effective.correlationId)
        audit.append(tx, TransactionScope.Tenant(tenantId), applied.auditEvents.map {
            checks.processed(context, it, checked)
        })
        return CommandResult(CommandResult.Outcome.APPLIED, applied.results.single().result.objectId)
    }

    private fun objectMutation(
        handle: WriteHandle, change: PlannedObjectChange, named: Set<String>,
    ): MutationChange {
        val after = checkNotNull(change.after)
        val compared = writer.comparedPseudonyms(handle)
        val attributes = if (compared.isEmpty()) emptyMap()
            else mapOf(MutationObjectReference(after.typeId, after.id) to compared)
        return MutationChange(
            objects = listOf(change), comparedPseudonymAttributes = attributes,
            requestedAttributes = mapOf(MutationObjectReference(after.typeId, after.id) to named.toSet()),
        )
    }

    /** Ein Objektbefehl nach der Form aus SPEC-401 Nr. 1 e); ein Verstoß ist `SCHEMA_VALIDATION_FAILED`. */
    private class ObjectCommand(val typeId: String, val objectId: UUID?, val properties: Map<String, ObjectValue>) {
        val action get() = if (objectId == null) ObjectComponent.AUDIT_CREATE else ObjectComponent.AUDIT_UPDATE

        /** Die Änderung an `ObjectWriter`; ein `INTEGER` an einem `DECIMAL`-Attribut von [snapshot] wird `DECIMAL`. */
        fun change(snapshot: SchemaSnapshot?, version: Long): ObjectWriteChange {
            val decimals = snapshot?.propertyDefinitions.orEmpty()
                .filter { it.dataType == DataType.DECIMAL }.mapTo(mutableSetOf()) { it.attributeId }
            val values = properties.mapValues { (attributeId, value) ->
                if (attributeId in decimals && value is TypedValue.Integer) {
                    ObjectValue.Decimal(BigDecimal.valueOf(value.value))
                } else value
            }
            return if (objectId == null) ObjectWriteChange.Create(typeId, snapshot?.version, values)
                else ObjectWriteChange.Update(typeId, objectId, version, snapshot?.version, values)
        }

        companion object {
            fun of(commandType: String, fields: Map<String, ObjectValue>): ObjectCommand {
                val update = commandType == UPDATE_OBJECT
                val named = if (update) setOf(TYPE_ID, OBJECT_ID) else setOf(TYPE_ID)
                val properties = fields.filterKeys { it.startsWith(PROPERTY_PREFIX) }
                    .mapKeys { (name, _) -> name.removePrefix(PROPERTY_PREFIX) }
                val form = fields.keys.all { it in named || it.startsWith(PROPERTY_PREFIX) } &&
                    properties.isNotEmpty() && properties.keys.all(ATTRIBUTE_ID::matches)
                val typeId = (fields[TYPE_ID] as? TypedValue.Text)?.value?.takeIf(IDENTIFIER::matches)
                val objectId = (fields[OBJECT_ID] as? TypedValue.Text)?.value?.takeIf(UUID_FORM::matches)
                if (!form || typeId == null || update && objectId == null) {
                    throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
                }
                return ObjectCommand(typeId, objectId?.let(UUID::fromString), properties)
            }
        }
    }

    companion object {
        const val CREATE_OBJECT = "CREATE_OBJECT"
        const val UPDATE_OBJECT = "UPDATE_OBJECT"
        const val TYPE_ID = "typeId"
        const val OBJECT_ID = "objectId"
        private val NO_RELATIONS = RelationPlan(emptyList(), emptyList())

        /** Präfix eines Felds aus `properties` (SPEC-401 Nr. 1 e) (4)). */
        const val PROPERTY_PREFIX = "properties."

        private val PROCESS_RECORD = ActorRecord(
            ProcessCommandChecks.PROCESS_ACTOR.issuer, ProcessCommandChecks.PROCESS_ACTOR.principalId,
        )

        private fun field(name: String, type: AttributeType) = FieldDeclaration(name, type, required = true)

        /** Die Befehle mit ihren deklarierten Feldern; `properties` ist kein deklariertes Feld (SPEC-401 Nr. 1 e)). */
        val DECLARATIONS = listOf(
            CommandDeclaration(CREATE_OBJECT, listOf(field(TYPE_ID, AttributeType.TEXT)), candidate = true),
            CommandDeclaration(UPDATE_OBJECT,
                listOf(field(TYPE_ID, AttributeType.TEXT), field(OBJECT_ID, AttributeType.UUID)), candidate = true),
        )

        /** Codes einer Abweisung ohne Ereignis (SPEC-123 e) und f)). */
        private val WITHOUT_EVENT = setOf(
            ErrorCode.SCHEMA_VALIDATION_FAILED, ErrorCode.UNIQUENESS_VIOLATED, ErrorCode.OBJECT_VERSION_CONFLICT,
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
        )

        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
        private val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")
        private val UUID_FORM = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}
