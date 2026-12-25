package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import java.time.Instant
import java.util.UUID

/**
 * Testaufbau einer Entscheidung über `PolicyPort.decide` (SPEC-382 Nr. 1): ein aktiver Stand je Mandant in kanonischer
 * Form, den der Katalog nach SPEC-388 Nr. 7 e) liefert, eine Lesesicht aus der Ausgangslage eines Prüffalls
 * (`ModelCaseState`) und eine Anfrage nach SPEC-382 Nr. 1. Die Typen sind die aus [ModelFixture] mit drei weiteren
 * Relationen ohne Obergrenze: `document_parent` (Dokument zu Dokument), `document_editor` (Dokument zu Identität) und
 * `org_unit_link` (Einheit zu Einheit).
 */
internal object DecisionFixture {
    val TENANT = TenantId("t1")
    val OTHER_TENANT = TenantId("t2")
    val AT: Instant = Instant.parse("2026-06-01T00:00:00Z")

    val snapshots: List<SchemaSnapshot> = ModelFixture.snapshots.map { type ->
        val extra = when (type.typeId) {
            "document" -> listOf(
                RelationDefinition("document_parent", "document", 0, null),
                RelationDefinition("document_editor", "identity", 0, null),
            )
            "org_unit" -> listOf(RelationDefinition("org_unit_link", "org_unit", 0, null))
            else -> emptyList()
        }
        type.copy(relationDefinitions = type.relationDefinitions + extra)
    }

    fun snapshot(typeId: String): SchemaSnapshot? = snapshots.firstOrNull { it.typeId == typeId }

    fun tx(tenant: TenantId = TENANT): Transaction = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    /** Modell mit den Regeln [rules] und den geschützten Attributen [protected], ohne Prüffälle. */
    fun model(vararg rules: Map<String, Any>, protected: List<Map<String, Any>> = emptyList()): Map<String, Any> =
        ModelFixture.model(rules.toList(), protected, emptyList())

    /** Stand des Modells [model] in kanonischer Form mit dem Digest dieser Form (SPEC-463 Nr. 4). */
    fun stand(model: Map<String, Any>, packageId: String = "model", version: String = "1", sequence: Long = 7):
        RuleStandContent {
        val content = CanonicalJson.write(
            mapOf("formatVersion" to "1", "packageId" to packageId, "version" to version, "policyModel" to model),
        )
        return RuleStandContent(RuleStand(packageId, version, "sha256:" + Sha256.hex(content), sequence), content)
    }

    fun RuleStandContent.ref() = PackageRef(stand.packageId, stand.version, stand.digest)

    /**
     * Katalog, dessen aktiver Stand je Geltungsraum aus [active] kommt; [asked] nennt jeden Geltungsraum, nach dem
     * gefragt wurde, mit dem Geltungsraum der Transaktion der Frage.
     */
    class Catalog(private val active: (TransactionScope) -> RuleStandContent?) : CatalogView {
        constructor(stands: Map<TenantId, RuleStandContent>) :
            this({ scope -> (scope as? TransactionScope.Tenant)?.let { stands[it.tenantId] } })

        val asked = mutableListOf<Pair<TransactionScope, TransactionScope>>()

        override fun snapshot(typeId: String) = DecisionFixture.snapshot(typeId)

        override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? {
            asked += scope to tx.scope
            return active(scope)
        }
    }

    fun policy(
        catalog: CatalogView,
        candidate: (Transaction, TransactionScope, PackageRef) -> String? = { _, _, _ -> null },
    ) = TenantModelPolicy({ catalog }, ::snapshot, candidate, snapshots)

    /** Policy, deren Zeitlimit auf [time] misst. */
    fun policy(catalog: CatalogView, time: SetNanos) =
        TenantModelPolicy.WithNanoTime.create({ catalog }, ::snapshot, { _, _, _ -> null }, snapshots, time::now)

    /** Ausgangslage: die Identität, das Dokument mit `name` = `offen` und die Einheit, ohne Beziehung. */
    class State {
        val objects = LinkedHashMap<Pair<String, UUID>, Map<String, ObjectValue>>()
        val edges = mutableListOf<CaseEdge>()

        init {
            put("identity", IDENTITY)
            put("document", DOCUMENT, "name" to TypedValue.Text("offen"))
            put("org_unit", UNIT)
        }

        fun put(typeId: String, id: UUID, vararg values: Pair<String, ObjectValue>) = apply {
            objects[typeId to id] = values.toMap()
        }

        fun link(type: String, source: UUID, target: UUID, dormant: Boolean = false) = apply {
            edges += CaseEdge(UUID(0, edges.size + 1L), type, source, target, dormant)
        }

        fun view(tenant: TenantId = TENANT): PolicyReadView = ModelCaseState(objects, edges).view(tx(tenant), tenant)
    }

    fun state() = State()

    fun grant(vararg permissions: String = arrayOf(PERMISSION)) = RoleGrant("role", "assignment", permissions.toSet())

    /**
     * Principal vom Typ [type] mit Identität [identity], den Rollen [roles] und den Systemrollen [systemRoles]; ohne
     * Identität hat er weder Rolle noch Identität.
     */
    fun subject(
        identity: UUID? = IDENTITY, active: Boolean = true, roles: List<RoleGrant> = listOf(grant()),
        type: String? = "USER", systemRoles: Set<SystemRole> = emptySet(),
    ) = Subject(
        Principal(ISSUER, PRINCIPAL, type), systemRoles,
        identity?.let { CallerIdentity(it.toString(), IdentityKind.PERSON, active) }, roles,
    )

    fun process(definition: String = "approve") =
        Subject(null, emptySet(), process = PolicyProcess("flow.v1", definition))

    fun call(vararg permissions: String, time: Instant = AT) = Call(time, permissions.toSet(), "korrelation")

    fun objectResource(typeId: String = "document", id: UUID = DOCUMENT) = Resource(ResourceKind.OBJECT, typeId, id)

    fun relationResource(relation: String = "document_unit", target: UUID = UNIT, explicit: Boolean = false) =
        Resource(
            ResourceKind.OBJECT, "document", DOCUMENT, relationTypeId = relation, targetId = target,
            explicit = explicit,
        )

    fun request(
        action: String = "object.read", resource: Resource = objectResource(), subject: Subject = subject(),
        call: Call? = null, tenant: TenantId = TENANT,
    ) = PolicyRequest(tenant, action, subject, call, resource)

    /** Entscheidung über [request] mit dem aktiven Stand von [model] im Mandanten der Anfrage. */
    fun decide(
        model: Map<String, Any>, request: PolicyRequest = request(), view: PolicyReadView = state().view(),
    ): PolicyDecision = policy(Catalog(mapOf(request.tenantId to stand(model)))).decide(view, request)

    fun outcome(model: Map<String, Any>, request: PolicyRequest = request(), state: State = state()): Outcome =
        decide(model, request, state.view(request.tenantId)).outcome

    /**
     * Sicht, die jede Seite von `relations` als Knoten und Ende protokolliert; [counts] ersetzt die Zahl einzelner
     * Knoten, damit die Wahl der Seite nach SPEC-385 Nr. 5 beobachtbar ist.
     */
    class Recording(
        private val inner: PolicyReadView,
        private val counts: Map<UUID, Long> = emptyMap(),
    ) : PolicyReadView by inner {
        val expanded = mutableListOf<Pair<UUID, RelationEnd>>()

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long =
            counts[nodeId] ?: inner.count(relationTypeId, nodeId, end)

        override fun relations(
            relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<ViewRelation> {
            if (after == null) expanded += nodeId to end
            return inner.relations(relationTypeId, nodeId, end, after, limit)
        }
    }

    /**
     * Sicht außerhalb eines Prüffalls: `equalityForms` nennt die Formen aus [forms] je Typ, Objekt und Attribut und
     * wirft, solange [failure] gesetzt ist; [asked] hält jeden Abruf fest.
     */
    class WithForms(
        private val inner: PolicyReadView,
        private val forms: Map<Triple<String, UUID, String>, List<EqualityForm>>,
    ) : PolicyReadView by inner {
        var failure: (() -> Throwable)? = null
        val asked = mutableListOf<Triple<String, UUID, String>>()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> {
            asked += Triple(typeId, objectId, attributeId)
            failure?.let { throw it() }
            return forms[Triple(typeId, objectId, attributeId)].orEmpty()
        }
    }

    /**
     * Gestellte Zeit in Nanosekunden: Sie steht ab [start], bis eine Sicht aus [advancing] sie vorstellt; [advances]
     * zählt, wie oft.
     */
    class SetNanos(start: Long) {
        private var current = start
        var advances = 0
            private set

        fun now(): Long = current

        /** Sicht wie [inner], die beim Lesen des Dokuments die Zeit um [nanos] vorstellt. */
        fun advancing(inner: PolicyReadView, nanos: Long): PolicyReadView = object : PolicyReadView by inner {
            override fun find(typeId: String, objectId: UUID): ObjectInstance? {
                if (typeId == "document") {
                    current += nanos
                    advances++
                }
                return inner.find(typeId, objectId)
            }
        }
    }

    /** Sicht, deren Lesen von Objekten [failure] wirft. */
    class Failing(private val inner: PolicyReadView, private val failure: () -> Throwable) : PolicyReadView by inner {
        override fun find(typeId: String, objectId: UUID): ObjectInstance? = throw failure()
    }
}
