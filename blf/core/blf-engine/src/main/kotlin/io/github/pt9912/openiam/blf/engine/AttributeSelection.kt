package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID

/** Liest die Formen des Klartexts im selben Stand wie die Seite. */
fun interface QueryForms {
    fun forms(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, text: TypedValue.Text,
    ): Set<PseudonymizedValue>
}

/**
 * Gleichheitsauswahl nach SPEC-238 Nr. 3. Berechtigungen und Auswahl sehen denselben Datenstand.
 * Aus dem Suchwert entstehen allein die Kandidaten des Speicherports.
 */
class AttributeSelection(
    unitOfWork: UnitOfWork,
    store: ObjectStore,
    private val catalog: CatalogView,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    private val counters: CounterStore,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val readUnitOfWork: UnitOfWork = unitOfWork,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
    private val modelAttributeChecks: Boolean = true,
    private val forms: QueryForms? = null,
) {
    private val objects = store.checked()
    private val transactions = ObjectTransactions(
        unitOfWork, counters, audit, ObjectMutationHooks(emptyList(), emptyList()),
        ObjectComponent.TRANSACTION_MAX_ATTEMPTS, clock, UUID::randomUUID,
    )

    fun findByAttribute(context: SecurityContext, query: AttributeQuery): ObjectPage {
        val tenant = admit(context, query)
        val snapshot = catalog.snapshot(query.typeId)
        val property = snapshot?.propertyDefinitions?.find { it.attributeId == query.attributeId }
        val sensitive = property != null && property.pseudonymization != Pseudonymization.NONE
        val page = try {
            transactions.execute(tenant, context.correlationId, readUnitOfWork) { tx ->
                if (modelAttributeChecks) counters.lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED)
                val caller = authorization.resolve(tx, context, LockMode.SHARED)
                val access = QueryAccess(tx, caller, objects, authorization, modelAttributeChecks)
                access.requireRead(query, property)
                if (snapshot?.version != query.schemaVersion) fail(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
                select(tx, query, checkNotNull(property), access)
            }
        } catch (failure: BlfException) {
            if (sensitive && failure.code !in withoutQueryAudit) {
                record(context, query, failure.code)
            }
            throw failure
        }
        if (sensitive) record(context, query, null)
        return page
    }

    private fun admit(context: SecurityContext, query: AttributeQuery): TenantId {
        if (!initialized()) fail(ErrorCode.NOT_INITIALIZED)
        val tenant = context.tenantId ?: fail(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) fail(ErrorCode.TENANT_UNKNOWN)
        if (tenant != query.tenantId.value) fail(ErrorCode.TENANT_CONTEXT_AMBIGUOUS)
        correlationIds.check(context.correlationId)
        correlationIds.check(query.correlationId)
        return query.tenantId
    }

    private fun record(context: SecurityContext, query: AttributeQuery, code: ErrorCode?) {
        val event = queryEvent(context, query.tenantId, query.correlationId, query.typeId,
            query.attributeId, clock, code)
        transactions.execute(query.tenantId, query.correlationId) { tx ->
            counters.lock(tx, query.tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(query.tenantId), listOf(event))
        }
    }

    private fun select(
        tx: Transaction, query: AttributeQuery, property: PropertyDefinition, access: QueryAccess,
    ): ObjectPage {
        val mode = property.pseudonymization
        val sensitive = mode != Pseudonymization.NONE
        if (sensitive && query.addressUse != AddressUse.NONE) fail(ErrorCode.PSEUDONYM_QUERY_UNSUPPORTED)
        if (query.addressUse == AddressUse.OTHER) fail(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (!sensitive && !property.indexed && !property.unique) fail(ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED)
        val value = query.value
        if (value is PseudonymizedValue || value === UndeterminedValue || !property.matchesType(value)) {
            fail(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val page = PageParameters.parse(query.cursor, query.limit)
        val match = if (mode == Pseudonymization.DETERMINISTIC) ValueMatch.FORM_TABLE else ValueMatch.COLUMN
        val values = if (sensitive) searchForms(tx, query, mode) else listOf(normalizeObjectValue(value) ?: value)
        if (values.isEmpty()) return ObjectPage(emptyList())
        val result = visiblePage(
            page,
            idOf = { entry -> entry.id },
            fetch = { after, size ->
                objects.pageByValue(tx, query.tenantId, query.typeId, query.attributeId, match, values, after, size)
            },
            visible = { access.readable(query.typeId, it.id) },
        )
        return ObjectPage(result.items.map { ObjectPageItem(it.id, it.version) }, result.cursor)
    }

    private fun searchForms(tx: Transaction, query: AttributeQuery, mode: Pseudonymization): List<ObjectValue> {
        val text = query.value as? TypedValue.Text ?: fail(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val lookup = forms ?: fail(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        return lookup.forms(tx, AttributeContext(query.tenantId, query.typeId, query.attributeId), mode, text).toList()
    }
}

/** Vor jeder Suche prüft die Policy auch bei nicht passenden, lesbaren Objekten das ausgewählte Attribut. */
private class QueryAccess(
    private val tx: Transaction,
    private val caller: Caller,
    private val objects: ObjectStore,
    private val authorization: AuthorizationStep,
    private val modelAttributeChecks: Boolean,
) {
    fun requireRead(query: AttributeQuery, property: PropertyDefinition?) {
        val type = Resource(ResourceKind.ANY_OF_TYPE, query.typeId)
        ask(ObjectComponent.OBJECT_READ, type)
        if (property == null) fail(ErrorCode.ACCESS_DENIED)
        if (modelAttributeChecks) checkAttribute(query)
        if (property.pseudonymization != Pseudonymization.NONE) {
            ask("pseudonym.query", Resource(ResourceKind.ALL_OF_TYPE, query.typeId, attributeId = query.attributeId))
        }
    }

    private fun checkAttribute(query: AttributeQuery) {
        val attribute = query.attributeId
        ask("attribute.read", Resource(ResourceKind.ANY_OF_TYPE, query.typeId, attributeId = attribute))
        var after: UUID? = null
        do {
            val entries = objects.page(tx, caller.tenantId, query.typeId, after, BATCH)
            for (entry in entries) {
                if (readable(query.typeId, entry.id)) {
                    ask("attribute.read", Resource(ResourceKind.OBJECT, query.typeId, entry.id, attributeId = attribute))
                }
            }
            after = entries.lastOrNull()?.id
        } while (entries.size == BATCH)
    }

    fun readable(typeId: String, id: UUID): Boolean = try {
        ask(ObjectComponent.OBJECT_READ, Resource(ResourceKind.OBJECT, typeId, id))
        true
    } catch (failure: BlfException) {
        if (failure.code != ErrorCode.ACCESS_DENIED) throw failure
        false
    }

    private fun ask(action: String, resource: Resource) {
        val decision = authorization.authorize(tx, caller, listOf(Question(action, resource))).single()
        if (decision.outcome != PolicyDecision.Outcome.ALLOW) fail(ErrorCode.ACCESS_DENIED)
    }

    private companion object {
        const val BATCH = 100
    }
}

/** Keine Abweisung eines zugelassenen Mandanten bzw. Ausfall der Datenhaltung (SPEC-238 Nr. 3 e)). */
private val withoutQueryAudit = setOf(
    ErrorCode.PERSISTENCE_UNAVAILABLE, ErrorCode.TENANT_UNKNOWN, ErrorCode.TENANT_SUSPENDED,
)

private fun fail(code: ErrorCode): Nothing = throw BlfException(code)

internal fun queryEvent(
    context: SecurityContext, tenant: TenantId, correlation: String, type: String, attribute: String, clock: Clock,
    code: ErrorCode?,
) = AuditEventDraft(
    tenantId = tenant, auditId = UUID.randomUUID(), actor = Actor(context.issuer, context.principalId),
    action = "PSEUDONYM_QUERY", objectRef = ObjectRef("ATTRIBUTE", type, attribute, null), occurredAt = clock.now(),
    correlationId = correlation, outcome = if (code == null) "EXECUTED" else "REJECTED", reasonCode = code?.name,
)
