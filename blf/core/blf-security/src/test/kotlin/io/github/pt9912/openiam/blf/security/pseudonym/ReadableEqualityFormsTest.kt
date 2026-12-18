package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/**
 * Dekorator der Lesesicht der Policy für Gleichheitsformen (SPEC-388 Nr. 7 b)): Er nennt allein Formen lesbarer
 * `MAC`-Schlüssel, liest `keys` auf eigenem Thread mit Frist und macht aus Ausfall oder Ablauf `POLICY_UNAVAILABLE`.
 */
class ReadableEqualityFormsTest {
    private val tenant = TenantId("probe")
    private val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
    private val now = Instant.parse("2026-12-18T00:00:00Z")
    private val stored = listOf("k1", "k2", "k3", "k4").map { EqualityForm(it, "D1.$it.AAAA") }
    private val keys = Keys()
    private var clock = 0L

    private inner class Keys : PseudonymKeyProvider {
        var states = listOf(
            PseudonymKeyState("k1", KeyPurpose.MAC, 256, now),
            PseudonymKeyState("k2", KeyPurpose.MAC, 256, now, destroyedAt = now),
            PseudonymKeyState("k3", KeyPurpose.VAULT, 256, now),
            PseudonymKeyState("k5", KeyPurpose.MAC, 256, now, retiredAt = now),
        )
        var failure: (() -> Throwable)? = null
        var gate: CountDownLatch? = null
        private val caller = Thread.currentThread()
        val threads = mutableListOf<Thread>()
        private val counter = AtomicInteger()
        val calls get() = counter.get()

        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            check(tenantId == tenant)
            synchronized(threads) { threads += Thread.currentThread() }
            counter.incrementAndGet()
            gate?.let {
                check(Thread.currentThread() != caller) { "keys auf dem Thread des Aufrufs" }
                it.await()
            }
            failure?.let { throw it() }
            return states
        }

        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose) = error("nicht gelesen")
        override fun keyState(tenantId: TenantId, keyId: String) = error("nicht gelesen")
        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) = error("nicht gelesen")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("-")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("-")
        override fun randomBytes(n: Int) = error("nicht gelesen")
        override fun destroyKeys(tenantId: TenantId) = error("nicht gelesen")
    }

    private open class Source(private val tenantId: TenantId?, private val forms: List<EqualityForm>) : PolicyReadView {
        override val scope: TransactionScope =
            tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        override val transaction: Transaction = object : Transaction { override val scope = this@Source.scope }

        override fun find(typeId: String, objectId: UUID): ObjectInstance? = null

        override fun page(typeId: String, after: UUID?, limit: Int) = emptyList<ObjectInstance>()

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            emptyList<ViewRelation>()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = forms
    }

    private class Budgeted(tenantId: TenantId, forms: List<EqualityForm>) :
        Source(tenantId, forms), BudgetedPolicyReadView {
        val budgets = mutableListOf<Long>()

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
            budgets += timeoutMillis
            return work()
        }
    }

    private fun decorated(view: PolicyReadView, provider: PseudonymKeyProvider? = keys): PolicyReadView {
        val source = PolicyDataSource { _, _, _ -> view }
        val tx = object : Transaction { override val scope = view.scope }
        return ReadableEqualityForms(source, provider) { clock }.view(tx, view.scope, null)
    }

    private fun PolicyReadView.forms() = equalityForms("identity", id, "alias")

    private fun unavailable(read: () -> Unit) =
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { read() }.code)

    /**
     * P3v: Eine Form eines vernichteten Schlüssels, eines Schlüssels mit anderem Zweck und eines Schlüssels, den
     * `keys` nicht nennt, entfällt; die Form eines lesbaren `MAC`-Schlüssels bleibt. `keys` läuft auf einem anderen
     * Thread als der Aufruf und einmal je Sicht.
     *
     * @spec SPEC-388 Nr. 7 b) lesbar sind `MAC`-Schlüssel ohne `destroyedAt`
     * @spec SPEC-236 Nr. 3 a)
     */
    @Test
    fun `P3v nennt allein Formen lesbarer Schluessel`() {
        val view = decorated(Source(tenant, stored))
        assertEquals(listOf(stored[0]), view.forms())
        assertEquals(listOf(stored[0]), view.forms())
        assertEquals(1, keys.calls)
        assertNotEquals(Thread.currentThread(), keys.threads.single())
    }

    /**
     * P3v und `SEC-530` (d): Wirft `keys`, ist `equalityForms` `POLICY_UNAVAILABLE`; der Ausfall bleibt nicht stehen,
     * der nächste Abruf derselben Sicht liest `keys` neu. Ohne Provider ist jeder Abruf `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-388 Nr. 7 b) Ausfall von `keys` ergibt `POLICY_UNAVAILABLE` und wird nicht gehalten
     * @spec SEC-530 (d)
     */
    @Test
    fun `P3v Ausfall von keys ist POLICY_UNAVAILABLE und wird nicht gehalten`() {
        val view = decorated(Source(tenant, stored))
        keys.failure = { IllegalStateException("Verwahrung nicht erreichbar") }
        unavailable { view.forms() }
        keys.failure = null
        assertEquals(listOf(stored[0]), view.forms())
        assertEquals(2, keys.calls)
        unavailable { decorated(Source(tenant, stored), provider = null).forms() }
    }

    /**
     * Frist in einer Entscheidung: Die Sicht bleibt eine [BudgetedPolicyReadView] und reicht das Budget weiter. Ist
     * die Restfrist beim ersten Abruf verbraucht, ist `equalityForms` `POLICY_UNAVAILABLE`, ohne `keys` zu rufen;
     * innerhalb der Restfrist liefert sie die lesbaren Formen.
     *
     * @spec SPEC-388 Nr. 7 b) Frist ist die Restfrist der Entscheidung
     * @spec SPEC-388 Nr. 7 e)
     */
    @Test
    fun `Frist in der Entscheidung ist die Restfrist`() {
        val inner = Budgeted(tenant, stored)
        val view = decorated(inner) as BudgetedPolicyReadView
        unavailable { view.withinPolicyBudget(50) { clock += 50_000_000; view.forms() } }
        assertEquals(0, keys.calls)
        clock = 0
        assertEquals(listOf(stored[0]), view.withinPolicyBudget(50) { clock += 49_000_000; view.forms() })
        assertEquals(listOf(50L, 50L), inner.budgets)
        assertTrue(decorated(Source(tenant, stored)) !is BudgetedPolicyReadView)
    }

    /**
     * Ein `keys`, das über die Frist blockiert, ergibt `POLICY_UNAVAILABLE`, in der Entscheidung nach der Restfrist,
     * außerhalb nach `POLICY_MAX_DURATION` ab dem Aufruf.
     *
     * @spec SPEC-388 Nr. 7 b) Ablauf der Frist ergibt `POLICY_UNAVAILABLE`
     */
    @Test
    @Timeout(30)
    fun `blockierendes keys laeuft ueber die Frist`() {
        val gate = CountDownLatch(1).also { keys.gate = it }
        try {
            val budgeted = decorated(Budgeted(tenant, stored)) as BudgetedPolicyReadView
            unavailable { budgeted.withinPolicyBudget(20) { budgeted.forms() } }
            unavailable { decorated(Source(tenant, stored)).forms() }
        } finally {
            gate.countDown()
        }
    }

    /** Eine Sicht ohne Mandant liest `keys` nicht und reicht die Formen der Quelle durch. */
    @Test
    fun `Sicht ohne Mandant liest keys nicht`() {
        assertEquals(stored, decorated(Source(null, stored)).forms())
        assertEquals(0, keys.calls)
    }
}
