package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedAssignmentChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.policy.DecisionFixture.AT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import java.time.Instant
import java.util.UUID

/**
 * Testaufbau der Prüfung auf eigene Vorteile über `RightsChangeGuard.open` und `check` (SPEC-388 Nr. 1 a), b)): eine
 * [ModelRightsChangeGuard] mit einer [TenantModelPolicy] über einem Katalog, dessen aktiver Stand im Mandanten
 * [TENANT] das Modell aus [rules] ist, und einer Lesesicht aus [DecisionFixture.State]. Die Typen sind die aus
 * [DecisionFixture] mit zwei berechneten Attributen: `score` (ganze Zahl) am Dokument und `clearance` (Text) an der
 * Identität.
 *
 * Die Doubles: `identitiesOfActors` liefert je Eintrag die Identitäten aus [identities] unter der Person des Eintrags,
 * vor der Änderung die aus [identitiesBefore], wo es einen Eintrag führt; `unended` liefert je Identität die
 * Zuweisungen und Anfragen aus [assignments]; `planned` die vorgemerkten Beziehungen aus [access]; die Vorschau
 * antwortet mit [preview] und hält jede Auswahl in [selections] fest; mit [failure] scheitern `find` und
 * `relations` der Sicht, mit [roleFailure] `unended`. Ein Mandant aus [others] liest seinen eigenen Stand.
 * [reads] zählt jeden Zugriff auf Identitäten, Rollen, Vorschau, vorgemerkte Beziehungen und die Datenhaltung.
 *
 * Ohne [snapshots] gelten die Typen aus [GuardFixture.snapshots]; ein Fall mit eigenen Typen gibt sie mit.
 *
 * Die Sicht führt die Identitäten [IDENTITY] und [OTHER_IDENTITY], das Dokument [DOCUMENT] und die Einheit [UNIT],
 * soweit [state] sie nicht schon mit Werten führt: Jede bestehende Referenz der Fälle liegt in der Mandantensicht
 * (SPEC-388 Nr. 1 a)).
 */
internal class GuardWorld(
    private val rules: List<Map<String, Any>>?,
    val state: DecisionFixture.State = DecisionFixture.state(),
    private val snapshots: List<SchemaSnapshot> = GuardFixture.snapshots,
) {
    init {
        listOf("identity" to IDENTITY, "identity" to OTHER_IDENTITY, "document" to DOCUMENT, "org_unit" to UNIT)
            .filter { it !in state.objects }.forEach { (type, id) -> state.put(type, id) }
    }

    val identities = mutableMapOf(OWN to setOf(IDENTITY), THIRD to setOf(OTHER_IDENTITY))
    val identitiesBefore = mutableMapOf<ActorRecord, Set<UUID>>()
    val access = mutableMapOf<UUID, List<RelationRef>>()
    var accessUntil: Instant? = null
    val assignments = mutableMapOf<UUID, List<RoleAssignmentCandidate>>(
        IDENTITY to listOf(assignment(PERMISSION)), OTHER_IDENTITY to listOf(assignment(PERMISSION)),
    )
    var preview: (PreviewSelection) -> PreviewResult = { PreviewResult.Values(emptyList(), 0, emptyList()) }

    /** Ist er gesetzt, wirft das Lesen eines Objekts durch die Sicht, was er liefert. */
    var failure: (() -> Throwable)? = null

    /** Gespeicherte Gleichheitsformen je Typ, Objekt und Attribut, die `equalityForms` der Sicht nennt. */
    val forms = mutableMapOf<Triple<String, UUID, String>, List<EqualityForm>>()

    /** Ist er gesetzt, wirft `equalityForms` der Sicht, was er liefert. */
    var formsFailure: (() -> Throwable)? = null

    /** Ist er gesetzt, wirft das Bilden der Sicht (`PolicyDataSource.view`), was er liefert. */
    var viewFailure: (() -> Throwable)? = null

    /** Ist er gesetzt, wirft die Sperre der Zuweisungen in `open`, was er liefert. */
    var lockFailure: (() -> Throwable)? = null

    /** Ist er gesetzt, wirft `EffectiveRoleSource.unended`, was er liefert. */
    var roleFailure: (() -> Throwable)? = null

    /** Verändert die Sicht, die `PolicyDataSource.view` liefert. */
    var mixed: (PolicyReadView) -> PolicyReadView = { it }

    /** Lesestand je anderem Mandanten; ohne Eintrag liest ein Mandant [state]. */
    val others = mutableMapOf<TenantId, DecisionFixture.State>()
    val selections = mutableListOf<PreviewSelection>()
    val locks = mutableListOf<Pair<Transaction, TenantId>>()
    var reads = 0
        private set

    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = snapshots.firstOrNull { it.typeId == typeId }

        override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? =
            rules?.takeIf { scope == TransactionScope.Tenant(TENANT) }
                ?.let { DecisionFixture.stand(DecisionFixture.model(*it.toTypedArray())) }
    }

    val policy = TenantModelPolicy({ catalog }, catalog::snapshot, { _, _, _ -> null }, snapshots)

    private val data = PolicyDataSource { tx, scope, _ ->
        reads++
        viewFailure?.let { throw it() }
        val tenant = (scope as TransactionScope.Tenant).tenantId
        val view = (others[tenant] ?: state).view(tenant).also { check(it.scope == tx.scope) }
        mixed(object : PolicyReadView by view {
            override fun find(typeId: String, objectId: UUID): ObjectInstance? =
                failure?.let { throw it() } ?: view.find(typeId, objectId)

            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ): List<ViewRelation> =
                failure?.let { throw it() } ?: view.relations(relationTypeId, nodeId, end, after, limit)

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> =
                formsFailure?.let { throw it() } ?: forms[Triple(typeId, objectId, attributeId)].orEmpty()
        })
    }

    private val principals = object : PrincipalIdentity {
        override fun identitiesOfActors(
            tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
        ): List<ActorIdentities> {
            reads++
            return actors.map { actor ->
                val after = identities[actor].orEmpty()
                val before = identitiesBefore[actor] ?: after
                fun byPerson(owned: Set<UUID>) =
                    if (owned.isEmpty()) emptyMap() else mapOf(checkNotNull(actor.personId) to owned)
                ActorIdentities(byPerson(before), byPerson(after))
            }
        }

        override fun resolve(tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?,
            at: Instant): CallerIdentity? = error("nicht Teil der Prüfung")

        override fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant): ActorRecord =
            error("nicht Teil der Prüfung")

        override fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) =
            error("nicht Teil der Prüfung")

        override fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord) =
            error("nicht Teil der Prüfung")

        override fun belongsTo(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID,
            previousPersonId: UUID?): Boolean = error("nicht Teil der Prüfung")
    }

    private val roles = object : EffectiveRoleSource {
        override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> =
            error("nicht Teil der Prüfung")

        override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> {
            reads++
            roleFailure?.let { throw it() }
            return assignments[identityId].orEmpty()
        }
    }

    private val planned = object : PlannedRelationSource {
        override fun planned(
            tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?, at: Instant,
        ): List<RelationRef> {
            reads++
            if (accessUntil?.let { it <= at } == true) return emptyList()
            return access[identityId].orEmpty()
        }
    }

    private val values = object : CalculatedValuePreview {
        override fun preview(tx: Transaction, tenantId: TenantId, change: PlannedChange, selection: PreviewSelection):
            PreviewResult {
            reads++
            selections += selection
            return preview(selection)
        }
    }

    /** Wächter mit der Grenze [limit]; ohne Angabe die des Wächters. */
    fun guard(limit: Long? = null): ModelRightsChangeGuard {
        val lock = { tx: Transaction, tenant: TenantId ->
            lockFailure?.let { throw it() }
            locks += tx to tenant
        }
        return if (limit == null) {
            ModelRightsChangeGuard(policy, data, principals, values, roles, planned, { _, _, r -> r.map { false } },
                lockAssignments = lock)
        } else {
            ModelRightsChangeGuard(policy, data, principals, values, roles, planned, { _, _, r -> r.map { false } },
                limit, lock)
        }
    }

    /** Öffnet und prüft in einer Transaktion des Mandanten [TENANT]. */
    fun check(change: RightsChange, vararg actors: ActorRecord, limit: Long? = null): RightsCheck {
        val guard = guard(limit)
        val tx = DecisionFixture.tx()
        return guard.check(tx, guard.open(tx, TENANT), change, actors.toList())
    }

    /**
     * Kleinste Grenze, bei der das Ergebnis von [change] mit [actor] [passes] erfüllt, ohne Angabe `Allow`; die
     * Vorschau meldet dabei, was [preview] liefert.
     */
    fun need(
        change: RightsChange, actor: ActorRecord, upper: Long = 10_000,
        passes: (RightsCheck) -> Boolean = { it is RightsCheck.Allow },
    ): Long {
        var low = 0L
        var high = upper
        check(passes(check(change, actor, limit = high))) { "besteht nicht bei $high" }
        while (low < high) {
            val middle = (low + high) / 2
            if (passes(check(change, actor, limit = middle))) high = middle else low = middle + 1
        }
        return low
    }

    companion object {
        val PERSON: UUID = UUID.fromString("00000000-0000-4000-8000-0000000000a1")
        val OTHER_PERSON: UUID = UUID.fromString("00000000-0000-4000-8000-0000000000a2")

        /** Handelnder, dessen Person [IDENTITY] trägt. */
        val OWN = ActorRecord(ISSUER, "own", IDENTITY, PERSON)

        /** Handelnder, dessen Person allein [OTHER_IDENTITY] trägt. */
        val THIRD = ActorRecord(ISSUER, "third", OTHER_IDENTITY, OTHER_PERSON)

        fun assignment(vararg permissions: String, id: String = "assignment") = RoleAssignmentCandidate.Assignment(
            id, "role", permissions.toSet(), Instant.parse("2026-01-01T00:00:00Z"), null,
        )
    }
}

internal object GuardFixture {
    val snapshots: List<SchemaSnapshot> = DecisionFixture.snapshots.map { type ->
        when (type.typeId) {
            "document" -> type.copy(
                propertyDefinitions = type.propertyDefinitions +
                    PropertyDefinition("score", DataType.INTEGER, calculated = true),
            )
            "identity" -> type.copy(
                propertyDefinitions = type.propertyDefinitions +
                    PropertyDefinition("clearance", DataType.TEXT, calculated = true),
            )
            else -> type
        }
    }

    fun snapshot(typeId: String): SchemaSnapshot? = snapshots.firstOrNull { it.typeId == typeId }

    fun instance(typeId: String, id: UUID, vararg values: Pair<String, ObjectValue>, tenant: TenantId = TENANT) =
        ObjectInstance(tenant, id, typeId, "", 1, values.toMap())

    fun document(vararg values: Pair<String, ObjectValue>) = instance("document", DOCUMENT, *values)

    fun identity(vararg values: Pair<String, ObjectValue>, id: UUID = IDENTITY) = instance("identity", id, *values)

    fun updated(before: ObjectInstance, after: ObjectInstance) = PlannedObjectChange(before, after, emptyMap())

    fun added(type: String, source: UUID, target: UUID) =
        PlannedRelationChange(RelationRef(type, source, target), null, RelationState(false))

    fun removed(type: String, source: UUID, target: UUID) =
        PlannedRelationChange(RelationRef(type, source, target), RelationState(false), null)

    fun change(
        objects: List<PlannedObjectChange> = emptyList(),
        relations: List<PlannedRelationChange> = emptyList(),
        context: RightsCheckContext = RightsCheckContext.COMMAND,
        assignments: List<PlannedAssignmentChange> = emptyList(),
        unknown: Boolean = false,
    ) = RightsChange(
        AT, context, unknown, PlannedChange(objects, relations), emptyList(), assignments, emptyList(),
        IdentityMembershipChange(emptyList(), emptyList()), null, null,
    )
}

internal val guardModel = listOf(AuditEvaluation("model", "1", matchedRuleIds = emptyList()))
