package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Löschen eines Objekts nach [LH-FA-02] Boundary und Negative: Die Löschung gibt je Version des Objekts jedes Token
 * seiner pseudonymisierten Attribute im Tresor frei und räumt die Daten der Neuberechnung des Objekts auf (SPEC-125 d),
 * SPEC-240 Nr. 1). Eine Form, die keinen Verweis nennen kann, oder ein nicht erreichbarer Tresor weist die Löschung mit
 * `PSEUDONYMIZATION_UNAVAILABLE` ab (SPEC-236 Nr. 8); eine fremde Kennung ist ein Fehler des Aufrufers (SPEC-388 Nr. 1).
 */
class ObjectDeletionCleanupTest {
    private val tenant = TenantId("a")
    private val other = TenantId("b")
    private val objectId = UUID.fromString("00000000-0000-0000-0000-0000000000a1")
    private val tx = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(tenant)
    }
    private val tokenA = "A".repeat(42) + "A"
    private val tokenB = "B".repeat(42) + "E"
    private val tokenC = "C".repeat(42) + "I"

    private val released = mutableListOf<Triple<String, String, String>>()
    private var releaseFailure: RuntimeException? = null
    private var versions = emptyList<ObjectInstance>()
    private val vault = object : PseudonymVault by NoVault {
        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
            releaseFailure?.let { throw it }
            check(tenantId == context.tenantId)
            released += Triple(context.typeId, context.attributeId, token)
        }
    }
    private val reads = object : ObjectStoreReads by InMemoryObjects(InMemoryState()) {
        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) = versions
    }
    private var openCausesRemoved = 0
    private val jobs = object : RecalculationStore by InMemoryJobs(InMemoryState()) {
        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = emptyList<Nothing>()

        override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) {
            openCausesRemoved++
        }
    }
    private val scheduler = RecalculationScheduler(
        RuleStands(StubCatalog(emptyList()), io.github.pt9912.openiam.blf.api.ProcessDeclarations(emptyList())), jobs,
        { Instant.EPOCH },
    )

    private fun version(number: Long, vararg forms: Pair<String, String>, owner: TenantId = tenant, id: UUID = objectId) =
        ObjectInstance(owner, id, "identity", "1", number,
            forms.associate { (attribute, form) -> attribute to PseudonymizedValue(form) })

    private fun remove(
        stored: ObjectInstance = version(2), scheduler: RecalculationScheduler? = this.scheduler,
        store: PseudonymVault? = vault, scope: TenantId = tenant,
    ) = ObjectDeletionCleanup(reads, store, scheduler).remove(
        object : Transaction { override val scope: TransactionScope = TransactionScope.Tenant(scope) }, tenant, stored,
    )

    private fun code(block: () -> Unit) = assertThrows<AuditableObjectWriteRejection> { block() }.code

    /** SPEC-240 Nr. 1: je gespeicherter Version ein `release`; dasselbe Token zweier Versionen zählt zweimal. */
    @Test
    fun `die Loeschung gibt je Version jedes Token frei und ein Token zweier Versionen zweimal`() {
        versions = listOf(
            version(1, "email" to "T1.$tokenB", "phone" to "T1.$tokenA"),
            version(2, "email" to "T1.$tokenB", "phone" to "T1.$tokenC"),
        )
        remove()
        assertEquals(
            listOf("email" to tokenB, "email" to tokenB, "phone" to tokenA, "phone" to tokenC),
            released.map { it.second to it.third },
        )
        assertTrue(released.all { it.first == "identity" })
    }

    /** SPEC-235 Nr. 3: Die deterministische Form `D1.` trägt keinen Tresorverweis. */
    @Test
    fun `eine deterministische Form traegt keinen Verweis und eine Loeschung ohne Verweis braucht keinen Tresor`() {
        versions = listOf(version(1, "email" to "D1.abc"))
        remove(store = null)
        assertEquals(emptyList<Any>(), released)
        assertEquals(1, openCausesRemoved)
    }

    @Test
    fun `eine Form ohne gueltiges Token weist die Loeschung ab und gibt nichts frei`() {
        for (form in listOf("T1.zu-kurz", "T1.${"A".repeat(42)}B", "X9.abc", "abc")) {
            versions = listOf(version(1, "email" to "T1.$tokenA", "phone" to form))
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { remove() }, form)
        }
        assertEquals(emptyList<Any>(), released)
    }

    @Test
    fun `ein Verweis ohne Tresor weist die Loeschung ab`() {
        versions = listOf(version(1, "email" to "T1.$tokenA"))
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { remove(store = null) })
        assertEquals(0, openCausesRemoved)
    }

    /** SPEC-236 Nr. 8: Ein Ausfall ohne definierten Ausnahmetyp und `UNAVAILABLE` sind `PSEUDONYMIZATION_UNAVAILABLE`. */
    @Test
    fun `der Ausfall des Tresors ist PSEUDONYMIZATION_UNAVAILABLE und ein Konflikt oder fremder Mandant bleibt er selbst`() {
        versions = listOf(version(1, "email" to "T1.$tokenA"))
        for (failure in listOf(IllegalStateException("aus"), TransactionFailed(TransactionFailed.Kind.UNAVAILABLE))) {
            releaseFailure = failure
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { remove() })
        }
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        releaseFailure = conflict
        assertTrue(assertThrows<TransactionFailed> { remove() } === conflict)
        val unknown = TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN)
        releaseFailure = unknown
        assertTrue(assertThrows<TransactionFailed> { remove() } === unknown)
        val scope = ScopeViolation()
        releaseFailure = scope
        assertTrue(assertThrows<ScopeViolation> { remove() } === scope)
    }

    /** SPEC-388 Nr. 1: Eine abweichende Mandantenkennung ist `ScopeViolation` vor jedem Datenzugriff. */
    @Test
    fun `eine fremde Mandantenkennung ist ScopeViolation vor dem Lesen der Versionen`() {
        versions = listOf(version(1, "email" to "T1.$tokenA"))
        assertThrows<ScopeViolation> { remove(scope = other) }
        assertThrows<ScopeViolation> { remove(stored = version(2, owner = other)) }
        versions = listOf(version(1, owner = other))
        assertThrows<ScopeViolation> { remove() }
        assertEquals(emptyList<Any>(), released)
        assertEquals(0, openCausesRemoved)
    }

    @Test
    fun `eine Version mit anderer Kennung oder anderem Typ ist ein Programmfehler`() {
        versions = listOf(version(1, id = UUID.randomUUID()))
        assertThrows<IllegalStateException> { remove() }
        versions = listOf(version(1).copy(typeId = "andere"))
        assertThrows<IllegalStateException> { remove() }
    }

    /** SPEC-125 d): Die Löschung entfernt die Vermerke der Neuberechnung und die offenen Urheber des Objekts. */
    @Test
    fun `die Loeschung raeumt die offenen Urheber der Neuberechnung auch ohne Tresorverweis`() {
        versions = emptyList()
        remove()
        assertEquals(1, openCausesRemoved)
        remove(scheduler = null)
        assertEquals(1, openCausesRemoved)
    }

    private object NoVault : PseudonymVault {
        override fun find(tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray) =
            error("nicht gebraucht")
        override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) = error("nicht gebraucht")
        override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun reseal(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String, sealKeyId: String,
            sealed: ByteArray, lookups: List<VaultLookup>,
        ) = error("nicht gebraucht")
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht gebraucht")
    }
}
