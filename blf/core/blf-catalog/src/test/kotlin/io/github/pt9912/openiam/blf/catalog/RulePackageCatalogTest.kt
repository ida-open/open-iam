package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Datensätze im Speicher je Mandant und Tabelle; eine Transaktion wird gemeinsam sichtbar oder gar nicht. */
private class MemoryRecords(private val keys: Map<String, List<String>>) : RecordStore {
    var rows = mapOf<Pair<TenantId, String>, Map<List<TypedValue>, Record>>()

    private fun keyOf(table: String, record: Record) = keys.getValue(table).map { record.fields.getValue(it)!! }

    override fun get(tx: Transaction, tenantId: TenantId, table: String, key: List<TypedValue>, lock: LockMode) =
        rows[tenantId to table]?.get(key)

    override fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record) {
        val current = rows[tenantId to table].orEmpty()
        check(keyOf(table, record) !in current) { "primary_key" }
        rows = rows + ((tenantId to table) to current + (keyOf(table, record) to record))
    }

    override fun update(tx: Transaction, tenantId: TenantId, table: String, key: List<TypedValue>, expected: Record, changes: Record): Boolean {
        val current = rows[tenantId to table].orEmpty()
        val stored = current[key] ?: return false
        if (expected.fields.any { (column, value) -> stored.fields[column] != value }) return false
        rows = rows + ((tenantId to table) to current + (key to Record(stored.fields + changes.fields)))
        return true
    }

    override fun find(tx: Transaction, tenantId: TenantId, table: String, equals: List<TypedValue>, limit: Int) =
        rows[tenantId to table].orEmpty().filterKeys { it.take(equals.size) == equals }.values.take(limit)

    /** Der Katalog fragt über keinen Index; ein Aufruf ist ein Fehler des Tests. */
    override fun find(tx: Transaction, tenantId: TenantId, table: String, query: RecordQuery): RecordPage =
        error("Abfrage über einen Index nutzt der Katalog nicht")
}

class RulePackageCatalogTest {
    private val tenant = TenantId("a")
    private val records = MemoryRecords(
        mapOf(
            RulePackageCatalog.RECEIPT to listOf("package_id", "version", "digest"),
            RulePackageCatalog.LIFECYCLE to listOf("package_id", "version", "digest"),
            RulePackageCatalog.STATE to listOf("state_key"),
            RulePackageCatalog.SEQUENCE to listOf("counter_id"),
        ),
    )
    private var audit = listOf<AuditEventDraft>()

    /** Zahl der nächsten Transaktionen, die mit `CONFLICT` scheitern, ohne `work` auszuführen. */
    private var conflicts = 0
    private var executions = 0
    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            executions++
            if (conflicts > 0) {
                conflicts--
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            val (savedRows, savedAudit) = records.rows to audit
            try {
                return work(object : Transaction {
                    override val scope = scope
                })
            } catch (failure: Throwable) {
                records.rows = savedRows
                audit = savedAudit
                throw failure
            }
        }
    }
    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(context.tenantId!!),
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> = questions.map {
            check(it.resource.kind == ResourceKind.TENANT)
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }
    private val writer = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            audit = audit + events
        }
    }
    private val catalog = RulePackageCatalog(
        unitOfWork, records, authorization, writer,
        listOf(
            SchemaSnapshot(
                "identity",
                listOf(
                    AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                    AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
                    AttributeDeclaration("sort_name", AttributeType.TEXT, required = false, calculated = true),
                ).associateBy { it.attributeId },
            ),
        ),
        { Instant.parse("2026-12-01T10:00:00Z") },
    )

    private fun context(vararg permissions: String = arrayOf("rulepackage.submit", "rulepackage.activate")) = SecurityContext(
        "p1", "USER", "https://idp.example", tenant.value, null, permissions.toSet(), Instant.EPOCH, UUID.randomUUID().toString(),
    )

    private fun pkg(packageId: String = "anzeige", version: String = "1", target: String = "display_name", source: String = "given_name") =
        """{"formatVersion": "1", "packageId": "$packageId", "version": "$version", "schemaRefs": ["identity"],
           "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE",
             "attributeId": "$target", "value": {"op": "trim", "args": [{"op": "attr", "source": "resource", "name": "$source"}]}}}]}"""
            .toByteArray()

    private fun code(block: () -> Unit) = assertThrows<BlfException> { block() }.code

    private fun stored() = records.rows.values.sumOf { it.size }

    @Test
    fun `Uebergabe vergibt sequence und speichert, Aktivierung macht den Stand aktiv`() {
        val first = catalog.submit(context(), pkg()).stand
        assertEquals(first, catalog.submit(context(), pkg()).stand)
        val second = catalog.submit(context(), pkg(version = "2")).stand
        assertEquals(listOf(1L, 2L), listOf(first.sequence, second.sequence))

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> assertEquals(emptyList<Any>(), catalog.activeStands(tx, tenant)) }
        catalog.activate(context(), "anzeige", "1", first.digest)
        catalog.activate(context(), "anzeige", "2", second.digest)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(second), catalog.activeStands(tx, tenant))
            assertEquals(first, catalog.standContent(tx, tenant, "anzeige", "1")!!.stand)
        }
        val status = records.rows.getValue(tenant to RulePackageCatalog.LIFECYCLE).values.map { it.fields["status"] }
        assertEquals(listOf(TypedValue.Text("RETIRED"), TypedValue.Text("PUBLISHED")), status)
        assertEquals(List(5) { "EXECUTED" }, audit.map { it.outcome })
        assertEquals(ErrorCode.RULE_PACKAGE_SUPERSEDED, code { catalog.activate(context(), "anzeige", "1", first.digest) })
    }

    @Test
    fun `ein fehlerhaftes Paket wird abgewiesen, ohne dass etwas gespeichert wird, und die Abweisung ist erfasst`() {
        val broken = listOf(
            pkg().decodeToString().replace("\"version\": \"1\"", "\"version\": 1").toByteArray() to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(source = "unknown") to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(target = "given_name") to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(target = "display_name", source = "display_name") to ErrorCode.RULE_CYCLE_DETECTED,
            "{\"packageId\": \"a b\"}".toByteArray() to ErrorCode.RULE_PACKAGE_REJECTED,
        )
        assertEquals(broken.map { it.second }, broken.map { (file, _) -> code { catalog.submit(context(), file) } })
        assertEquals(0, stored())
        assertEquals(List(5) { "REJECTED" }, audit.map { it.outcome })
        assertEquals(broken.map { it.second.name }, audit.map { it.reasonCode })
        assertEquals(listOf("", "anzeige", "anzeige", "anzeige", ""), audit.map { it.objectRef.id })
    }

    @Test
    fun `ohne Berechtigung keine Wirkung und kein Ereignis`() {
        assertEquals(ErrorCode.ACCESS_DENIED, code { catalog.submit(context("rulepackage.activate"), pkg()) })
        val stand = catalog.submit(context(), pkg()).stand
        assertEquals(ErrorCode.ACCESS_DENIED, code { catalog.activate(context("rulepackage.submit"), "anzeige", "1", stand.digest) })
        assertEquals(listOf("EXECUTED"), audit.map { it.outcome })
    }

    @Test
    fun `Aktivierung prueft mit den aktiven Staenden anderer Pakete und den Digest`() {
        val first = catalog.submit(context(), pkg()).stand
        catalog.activate(context(), "anzeige", "1", first.digest)
        val sameTarget = catalog.submit(context(), pkg(packageId = "zweites")).stand
        val closing = catalog.submit(context(), pkg(packageId = "drittes", target = "sort_name", source = "display_name")).stand
        val before = records.rows
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code { catalog.activate(context(), "zweites", "1", sameTarget.digest) })
        assertEquals(before, records.rows)
        catalog.activate(context(), "drittes", "1", closing.digest)

        val other = "sha256:" + "0".repeat(64)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.activate(context(), "anzeige", "1", other) })
        val changed = pkg().decodeToString().replace("\"trim\"", "\"lower\"").toByteArray()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.submit(context(), changed) })
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code { catalog.activate(context(), "an zeige", "1", first.digest) })
        assertEquals(listOf("REJECTED", "EXECUTED", "REJECTED", "REJECTED"), audit.takeLast(4).map { it.outcome })
    }

    @Test
    fun `ein zweiter Digest derselben Version wird nach der Aktivierung des ersten nicht aktiviert`() {
        val first = catalog.submit(context(), pkg()).stand
        val second = catalog.submit(context(), pkg().decodeToString().replace("\"trim\"", "\"lower\"").toByteArray()).stand
        assertEquals(listOf(1L, 2L), listOf(first.sequence, second.sequence))
        catalog.activate(context(), "anzeige", "1", first.digest)
        val before = records.rows
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.activate(context(), "anzeige", "1", second.digest) })
        assertEquals(before, records.rows)
        assertEquals(listOf("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED"), audit.takeLast(1).map { it.outcome to it.reasonCode })
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(first), catalog.activeStands(tx, tenant))
            assertEquals(first, catalog.standContent(tx, tenant, "anzeige", "1")!!.stand)
        }
    }

    @Test
    fun `bei CONFLICT laeuft die Transaktion erneut, hoechstens TRANSACTION_MAX_ATTEMPTS mal`() {
        conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS - 1
        assertEquals(1L, catalog.submit(context(), pkg()).stand.sequence)
        assertEquals(RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS, executions)
        conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
        executions = 0
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { catalog.submit(context(), pkg(version = "2")) })
        assertEquals(RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS, executions)
        assertEquals(listOf("EXECUTED"), audit.map { it.outcome })
    }
}
