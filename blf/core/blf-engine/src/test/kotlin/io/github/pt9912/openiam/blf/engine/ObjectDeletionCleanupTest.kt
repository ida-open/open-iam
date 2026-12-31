package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.OpenInputCause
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
import io.github.pt9912.openiam.blf.model.checked
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Bereinigung bei der Objektlöschung: Freigabe je Token und Version, Entfernen offener Urheber und Abbruch
 * bei Tresor- oder Geltungsraumfehlern.
 */
class ObjectDeletionCleanupTest {
    private val tenant = TenantId("a")
    private val other = TenantId("b")
    private val objectId = UUID.fromString("00000000-0000-0000-0000-0000000000a1")
    private val state = InMemoryState()
    private val uow = InMemoryUnitOfWork(state)
    private val tokenA = "A".repeat(42) + "A"
    private val tokenB = "B".repeat(42) + "E"
    private val tokenC = "C".repeat(42) + "I"

    private val released = mutableListOf<Triple<String, String, String>>()
    /** Mandant jedes Aufrufs von `versions` und der Mandant, den `release` als Argument und im Kontext trägt. */
    private val readTenants = mutableListOf<TenantId>()
    private var versionReads = 0
    private val releaseTenants = mutableListOf<Pair<TenantId, TenantId>>()
    /** `release` ändert die Referenzzahl innerhalb der Transaktion (`SPEC-240` Nr. 1). */
    private var releaseFailure: RuntimeException? = null
    private var releaseReachedFailure = false
    private var versions = emptyList<ObjectInstance>()
    private val vault = object : PseudonymVault by NoVault {
        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
            requireOwnTenant(tx, tenantId)
            requireOwnTenant(tx, context.tenantId)
            check(tenantId == context.tenantId)
            (releaseFailure as? ScopeViolation)?.let { throw it }
            state.tokenReferences.computeIfPresent(context to token) { _, count ->
                (count - 1).takeIf { it > 0 }
            }
            releaseFailure?.let {
                releaseReachedFailure = true
                throw it
            }
            releaseTenants += tenantId to context.tenantId
            released += Triple(context.typeId, context.attributeId, token)
        }
    }
    private val reads = object : ObjectStoreReads by InMemoryObjects(state) {
        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
            versionReads++
            requireOwnTenant(tx, tenantId)
            readTenants += tenantId
            return versions
        }
    }
    private var openCausesRemoved = 0
    private val jobs = object : RecalculationStore by InMemoryJobs(state) {
        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = emptyList<Nothing>()

        override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) {
            requireOwnTenant(tx, tenantId)
            state.openCauses.removeAll { it.tenantId == tenantId && it.objectId == objectId }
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
    ) = uow.execute(TransactionScope.Tenant(scope)) { tx ->
        ObjectDeletionCleanup(reads.checked(), store, scheduler).remove(tx, tenant, stored)
    }

    private fun seedTokenAndCause(): InMemoryState.Snapshot {
        versions = listOf(version(1, "email" to "T1.$tokenA"))
        state.tokenReferences[AttributeContext(tenant, "identity", "email") to tokenA] = 1
        state.openCauses += OpenInputCause(
            tenant, UUID(0, 1), objectId, "email", null, null, objectId, 1, null,
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), null,
        )
        return state.snapshot()
    }

    private fun code(block: () -> Unit) = assertThrows<AuditableObjectWriteRejection> { block() }.code

    /**
     * Je gespeicherter Version erscheint für jedes Attribut mit Token genau eine Freigabe. Dasselbe Token
     * desselben Attributs in zwei Versionen erscheint zweimal.
     *
     * @spec SPEC-240 Nr. 1 Aufruf von release je Token und Version
     */
    @Test
    fun `die Loeschung gibt je Version jedes Token frei und ein Token zweier Versionen zweimal`() {
        versions = listOf(
            version(1, "email" to "T1.$tokenB", "phone" to "T1.$tokenA"),
            version(2, "email" to "T1.$tokenB", "phone" to "T1.$tokenC"),
        )
        remove()
        assertEquals(
            mapOf(
                Triple("identity", "email", tokenB) to 2,
                Triple("identity", "phone", tokenA) to 1,
                Triple("identity", "phone", tokenC) to 1,
            ),
            released.groupingBy { it }.eachCount(),
        )
    }

    /**
     * Die deterministische Form `D1.` trägt kein Token. Die Bereinigung kommt ohne Tresor aus und ruft das
     * Entfernen offener Urheber auf.
     *
     * @spec SPEC-235 Nr. 3 Deterministische Form ohne Token
     * @spec SPEC-240 Nr. 1 Freigabe allein für Token
     * @spec SPEC-388 Nr. 5 Aufruf zum Entfernen offener Urheber
     */
    @Test
    fun `eine deterministische Form traegt keinen Verweis und eine Loeschung ohne Verweis braucht keinen Tresor`() {
        versions = listOf(version(1, "email" to "D1.k1.YWJj"))
        remove(store = null)
        assertEquals(emptyList<Any>(), released)
        assertEquals(1, openCausesRemoved)
    }

    /**
     * Bei einem Token ohne konfigurierten Tresor bricht die Löschung mit `PSEUDONYMIZATION_UNAVAILABLE` ab.
     * Die Referenzzahl und offenen Urheber bleiben nach der Transaktion erhalten.
     *
     * @spec SPEC-235 Nr. 4 Abweisung bei fehlendem Tresor
     * @spec SPEC-441 Nr. 2 a) Erhalt der Referenzzahl und offenen Urheber nach Abbruch
     */
    @Test
    fun `ein Verweis ohne Tresor weist die Loeschung ab`() {
        val before = seedTokenAndCause()
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { remove(store = null) })
        assertEquals(before.openCauses, state.openCauses)
        assertEquals(before.tokenReferences, state.tokenReferences)
    }

    /**
     * Bei einem Fehler in der Freigabe bleiben Referenzzahl und offene Urheber nach der Löschtransaktion erhalten.
     * Ein Geltungsraumfehler und `TransactionFailed` am Tresor erreichen den Aufrufer unverändert, jeder andere Fehler
     * als `PSEUDONYMIZATION_UNAVAILABLE`.
     *
     * @spec SPEC-240 Nr. 1 Freigabe innerhalb der Löschtransaktion
     * @spec SPEC-441 Nr. 2 a) Rücknahme und g) Weitergabe von ScopeViolation
     * @spec SPEC-236 Nr. 8 `TransactionFailed` ist kein Ausfall der Pseudonymisierung
     */
    @Test
    fun `eine gescheiterte Freigabe bricht die Loeschung ab und raeumt nichts`() {
        val before = seedTokenAndCause()
        val failures = listOf(
            IllegalStateException("aus"), TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
            TransactionFailed(TransactionFailed.Kind.CONFLICT),
            TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN),
        )
        for (failure in failures) {
            releaseFailure = failure
            releaseReachedFailure = false
            val thrown = assertThrows<Exception> { remove() }
            if (failure is TransactionFailed) assertTrue(thrown === failure, "${failure.kind}")
            else assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, (thrown as BlfException).code)
            assertTrue(releaseReachedFailure)
            assertEquals(before.openCauses, state.openCauses)
            assertEquals(before.tokenReferences, state.tokenReferences)
        }
        val scope = ScopeViolation()
        releaseFailure = scope
        assertTrue(assertThrows<ScopeViolation> { remove() } === scope)
    }

    /**
     * Eine Löschung mit der Kennung eines anderen Mandanten, in der Transaktion oder am Objekt, ist `ScopeViolation`
     * und gibt nichts frei.
     *
     * @spec SPEC-441 Nr. 2 g) (1) ScopeViolation bei fremder Mandantenkennung
     */
    @Test
    fun `eine fremde Mandantenkennung ist ScopeViolation vor dem Lesen der Versionen`() {
        versions = listOf(version(1, "email" to "T1.$tokenA"))
        assertThrows<ScopeViolation> { remove(scope = other) }
        assertThrows<ScopeViolation> { remove(stored = version(2, owner = other)) }
        assertEquals(0, versionReads)
        assertEquals(emptyList<Any>(), released)
        assertEquals(0, openCausesRemoved)
    }

    /**
     * R7: Zwischen den eigenen Versionen liefert der Speicher eine eines anderen Mandanten mit eigenem Token. Die
     * Löschung gelingt und gibt allein die Token der eigenen frei.
     *
     * @spec SPEC-300 Nr. 5 Fremde Version beim Löschen
     * @spec SPEC-240 Nr. 1
     */
    @Test
    fun `eine Version eines anderen Mandanten gibt kein Token frei und haelt die Loeschung nicht auf`() {
        versions = listOf(
            version(1, "email" to "T1.$tokenA"), version(1, "email" to "T1.$tokenB", owner = other),
            version(2, "email" to "T1.$tokenC"),
        )
        remove()
        assertEquals(listOf(tokenA, tokenC), released.map { it.third })
        assertEquals(List(2) { tenant to tenant }, releaseTenants)
        assertEquals(1, openCausesRemoved)
    }

    /**
     * Die Bereinigung liest die Versionen des Mandanten `a` und ruft für jedes Token `release` mit diesem
     * Mandanten als Argument und im Attributkontext auf. Sie ruft außerdem das Entfernen offener Urheber auf.
     *
     * @spec SPEC-240 Nr. 1 Freigabe je gelesener Version
     * @spec SPEC-388 Nr. 5 Aufruf zum Entfernen offener Urheber
     * @spec SPEC-441 Nr. 2 g) Mandant bei Versionslesung und Freigabe
     */
    @Test
    fun `die Loeschung nennt Speicher und Tresor den Mandanten des Objekts`() {
        versions = listOf(version(1, "email" to "T1.$tokenA"), version(2, "email" to "T1.$tokenC"))
        remove()
        assertTrue(readTenants.isNotEmpty() && readTenants.all { it == tenant })
        assertEquals(listOf("email" to tokenA, "email" to tokenC), released.map { it.second to it.third })
        assertEquals(List(2) { tenant to tenant }, releaseTenants)
        assertEquals(1, openCausesRemoved)
    }

    /**
     * Die Bereinigung ruft das Entfernen der offenen Urheber auf, auch bei einer Löschung ohne Tresorverweis.
     *
     * @spec SPEC-388 Nr. 5 Aufruf zum Entfernen offener Urheber
     */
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
        override fun getForUpdate(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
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
