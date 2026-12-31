package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Gemeinsame Prüfungen der Objekt- und Relationsbefehle eines Prozesses (SPEC-401 Nr. 2, Nr. 3 e)): die auslösenden
 * Urhebereinträge, das Audit eines Befehls mit dem Paket der Instanz und die Abweisung durch ein aktives Modell ohne
 * gebundene Prüfung.
 */
internal class ProcessCommandChecks(
    private val catalog: CatalogView,
    private val clock: Clock,
    private val effectIds: () -> UUID,
) {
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
    fun triggering(tx: Transaction, context: ProcessCommandContext, persons: ActorPersons?): List<ActorRecord> {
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

    /**
     * [context] mit den Urhebern der Stände, die der Befehl vor der Wirkung prüft (SPEC-402 Nr. 7 f)); [checked] nennt
     * sie nach der Lesung ihrer Werte unter der Objektsperre.
     */
    fun reading(
        tx: Transaction, context: ProcessCommandContext, store: StandCauseStore, checked: List<StandKey>,
    ): ProcessCommandContext = context.copy(causes = checked.fold(context.causes) { causes, stand ->
        val read = store.read(tx, context.tenantId, stand, null)
        CauseSet.of(causes.origins + read.origins, causes.actors + read.actors, causes.unknown || read.unknown)
    })

    /** Schutzlage und Wächterstände vor der ersten Prüfung (SPEC-366 Nr. 1 a)). */
    fun guarded(
        tx: Transaction, context: ProcessCommandContext, store: StandCauseStore, hooks: ObjectMutationHooks,
        change: MutationChange, validation: List<StandKey>, persons: ActorPersons?, rejection: ObjectRejectionTarget,
        protection: List<StandKey.Protection>, withdrawing: Boolean = false,
    ): Pair<ProcessCommandContext, WriteContext> {
        val keys = (protection + hooks.declared(context.tenantId, change)).distinct()
        val initial = keys.associateWith { key -> store.read(tx, context.tenantId, key, null) }
        val checked = reading(tx, context, store, validation.filterNot { it in initial })
        val causes = initial.values.fold(checked.causes) { causes, next ->
            CauseSet.of(causes.origins + next.origins, causes.actors + next.actors, causes.unknown || next.unknown)
        }
        if (causes.unknown && !withdrawing) throw rejection.of(ErrorCode.CAUSES_MISSING)
        val judged = checked.copy(causes = causes)
        val write = WriteContext(
            context.tenantId, causes, triggering(tx, judged, persons), context.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
        hooks.processRejection(tx, write, change, store, initial)?.let { throw rejection.of(it) }
        return judged to write
    }

    /** [write] mit den Urhebern und den auslösenden Einträgen von [context]. */
    fun judging(
        tx: Transaction, write: WriteContext, context: ProcessCommandContext, persons: ActorPersons?,
    ): WriteContext = write.copy(causes = context.causes, actors = triggering(tx, context, persons))

    /** Mindestens zwei Einträge, von denen nach [persons] keine zwei dieselbe Person sind. */
    private fun distinctPersons(
        tx: Transaction, tenantId: TenantId, group: List<ActorRecord>, persons: ActorPersons,
    ): Boolean = group.size >= 2 && group.withIndex().none { (index, first) ->
        group.drop(index + 1).any { persons.samePerson(tx, tenantId, first, it) }
    }

    /** Ohne gebundene Prüfung weist ein aktives Modell ab (SPEC-386 Nr. 5). */
    fun checkActiveModel(tx: Transaction, context: ProcessCommandContext, rejection: ObjectRejectionTarget) {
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

    /** Ein Abweisungsziel mit dem Handelnden [PROCESS_ACTOR] und dem Paket der Instanz (SPEC-348 Nr. 11). */
    fun rejectionTarget(context: ProcessCommandContext, action: String, typeId: String, objectId: UUID?) =
        ObjectRejectionTarget(
            context.tenantId, PROCESS_ACTOR, context.correlationId, clock, effectIds, action, typeId, objectId,
            EvaluatedStands(context.evaluations),
        ) { processed(context, it, null) }

    /** Das Ereignis mit Paket, Fassung und `decisionId` der Instanz und dem Rechtevermerk der Prüfung. */
    fun processed(
        context: ProcessCommandContext, event: AuditEventDraft, checked: ObjectMutationRights.Checked?,
    ): AuditEventDraft = event.copy(
        rulePackageId = context.process.packageId,
        rulePackageVersion = context.process.definitionVersion,
        decisionId = context.decisionId,
        rightsChange = checked?.audit ?: event.rightsChange,
    )

    companion object {
        /** Handelnder eines Prozessschritts (SPEC-348 Nr. 11). */
        val PROCESS_ACTOR = ObjectProcessRelationCommands.PROCESS_ACTOR
    }
}
