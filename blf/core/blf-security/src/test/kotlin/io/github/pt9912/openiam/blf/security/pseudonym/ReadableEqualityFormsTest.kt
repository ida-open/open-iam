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
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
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
    private val other = TenantId("andere")
    private val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
    private val now = Instant.parse("2026-12-18T00:00:00Z")
    private val stored = listOf("k1", "k2", "k3", "k4", "k5", "k6", "k7").map { EqualityForm(it, "D1.$it.AAAA") }
    private val readable = stored.filter { it.keyId in setOf("k1", "k5", "k6", "k7") }
    private val keys = Keys()
    private var clock = 0L

    private inner class Keys : PseudonymKeyProvider {
        var states = listOf(
            PseudonymKeyState("k1", KeyPurpose.MAC, 256, now),
            PseudonymKeyState("k2", KeyPurpose.MAC, 256, now, destroyedAt = now),
            PseudonymKeyState("k3", KeyPurpose.VAULT, 256, now),
            PseudonymKeyState("k5", KeyPurpose.MAC, 256, now, retiredAt = now),
            PseudonymKeyState("k6", KeyPurpose.MAC, 256, now, revokedAt = now),
            PseudonymKeyState("k7", KeyPurpose.MAC, 256, now, compromisedFrom = now),
        )
        /** Schlüsselbestand von [other]: `k1` ist dort vernichtet, `k2` und `k4` sind lesbar. */
        private val foreign = listOf(
            PseudonymKeyState("k1", KeyPurpose.MAC, 256, now, destroyedAt = now),
            PseudonymKeyState("k2", KeyPurpose.MAC, 256, now),
            PseudonymKeyState("k4", KeyPurpose.MAC, 256, now),
        )
        var failure: (() -> Throwable)? = null
        var gate: CountDownLatch? = null
        private val caller = Thread.currentThread()
        val threads = mutableListOf<Thread>()
        private val counter = AtomicInteger()
        val calls get() = counter.get()

        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            check(tenantId == tenant || tenantId == other)
            synchronized(threads) { threads += Thread.currentThread() }
            counter.incrementAndGet()
            gate?.let {
                check(Thread.currentThread() != caller) { "keys auf dem Thread des Aufrufs" }
                it.await()
            }
            failure?.let { throw it() }
            return if (tenantId == other) foreign else states
        }

        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose) = error("nicht gelesen")
        override fun keyState(tenantId: TenantId, keyId: String) = error("nicht gelesen")
        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) = error("nicht gelesen")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("-")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("-")
        override fun randomBytes(n: Int) = error("nicht gelesen")
        override fun destroyKeys(tenantId: TenantId) = error("nicht gelesen")
    }

    private open class Source(
        private val tenantId: TenantId?, private val forms: List<EqualityForm>,
        private val valueForms: List<EqualityForm>? = forms,
    ) : PolicyReadView {
        val asked = mutableListOf<List<Any>>()

        override val scope: TransactionScope =
            tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        override val transaction: Transaction = object : Transaction { override val scope = this@Source.scope }

        override fun find(typeId: String, objectId: UUID): ObjectInstance? = null

        override fun page(typeId: String, after: UUID?, limit: Int) = emptyList<ObjectInstance>()

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            emptyList<ViewRelation>()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = forms

        override fun valueEqualityForms(
            typeId: String, objectId: UUID, attributeId: String, form: String,
        ): List<EqualityForm>? {
            asked += listOf(typeId, objectId, attributeId, form)
            return valueForms
        }
    }

    private class Budgeted(tenantId: TenantId, forms: List<EqualityForm>) :
        Source(tenantId, forms), BudgetedPolicyReadView {
        val budgets = mutableListOf<Long>()

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
            budgets += timeoutMillis
            return work()
        }
    }

    /** Bildet je Aufruf einen neuen Dekorator mit einer Sicht über [view]. */
    private fun decorated(view: PolicyReadView, provider: PseudonymKeyProvider? = keys): PolicyReadView {
        val source = PolicyDataSource { _, _, _ -> view }
        val tx = object : Transaction { override val scope = view.scope }
        return ReadableEqualityForms(source, provider) { clock }.view(tx, view.scope, null)
    }

    private fun PolicyReadView.forms() = equalityForms("identity", id, "alias")

    private fun PolicyReadView.valueForms() = valueEqualityForms("identity", id, "alias", "D1.k2.AAAA")

    private fun unavailable(read: () -> Unit) =
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { read() }.code)

    /**
     * P3v: Eine Form eines vernichteten Schlüssels (`k2`), eines Schlüssels mit anderem Zweck (`k3`) und eines
     * Schlüssels, den `keys` nicht nennt (`k4`), entfällt. Die Form eines `MAC`-Schlüssels ohne `destroyedAt` bleibt,
     * auch mit `retiredAt` (`k5`), `revokedAt` (`k6`) oder `compromisedFrom` (`k7`). `keys` läuft auf einem anderen
     * Thread als der Aufruf und einmal je Sicht.
     *
     * @spec SPEC-388 Nr. 7 b) lesbar sind `MAC`-Schlüssel ohne `destroyedAt`
     * @spec SPEC-236 Nr. 3 a)
     */
    @Test
    fun `P3v nennt allein Formen lesbarer Schluessel`() {
        val view = decorated(Source(tenant, stored))
        val named = view.forms().map { it.keyId }.toSet()
        for ((keyId, kept) in mapOf(
            "k1" to true, "k2" to false, "k3" to false, "k4" to false, "k5" to true, "k6" to true, "k7" to true,
        )) {
            assertEquals(kept, keyId in named, keyId)
        }
        assertEquals(readable, view.forms())
        assertEquals(readable, view.forms())
        assertEquals(1, keys.calls)
        assertNotEquals(Thread.currentThread(), keys.threads.single())
    }

    /**
     * Gleichheit über einen Schlüsselwechsel: Ein Wert, gespeichert vor dem Wechsel allein unter dem früheren
     * Schlüssel, und derselbe Klartext, gespeichert danach unter dem neuen Schlüssel mit der Gleichheitsform auch unter
     * dem früheren, behalten ihre gemeinsame Form, solange der frühere Schlüssel lesbar ist: mit `retiredAt` (`k5`),
     * `revokedAt` (`k6`) oder `compromisedFrom` (`k7`). Mit `destroyedAt` (`k2`) entfällt sie.
     *
     * @spec SPEC-236 Nr. 3 a) lesbar ist jeder Schlüssel, den `keys` ohne `destroyedAt` nennt
     * @spec SPEC-388 Nr. 7 b)
     * @spec SPEC-240 Nr. 3
     */
    @Test
    fun `Gleichheit ueber einen Schluesselwechsel bleibt mit lesbarem frueheren Schluessel`() {
        val later = UUID.fromString("00000000-0000-4000-8000-000000000002")
        for ((previous, shared) in mapOf("k5" to true, "k6" to true, "k7" to true, "k2" to false)) {
            val old = EqualityForm(previous, "D1.$previous.ALT")
            val forms = mapOf(id to listOf(old), later to listOf(EqualityForm("k1", "D1.k1.NEU"), old))
            val source = object : Source(tenant, emptyList()) {
                override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
                    forms.getValue(objectId)
            }
            val view = decorated(source)
            val common = view.forms().toSet() intersect view.equalityForms("identity", later, "alias").toSet()
            assertEquals(if (shared) setOf(old) else emptySet(), common, previous)
        }
    }

    /**
     * P3v: Liefert `keys` keine Liste (ein Provider außerhalb von Kotlin gibt `null` zurück), ist `equalityForms`
     * `POLICY_UNAVAILABLE`, nie die leere Liste.
     *
     * @spec SPEC-388 Nr. 7 b) liefert `keys` keine Liste, `POLICY_UNAVAILABLE`
     */
    @Test
    fun `P3v keys ohne Liste ist POLICY_UNAVAILABLE`() {
        val calls = AtomicInteger()
        val nothing = Proxy.newProxyInstance(
            PseudonymKeyProvider::class.java.classLoader, arrayOf(PseudonymKeyProvider::class.java),
        ) { _, method, _ ->
            check(method.name == "keys") { method.name }
            calls.incrementAndGet()
            null
        } as PseudonymKeyProvider
        unavailable { decorated(Source(tenant, stored), nothing).forms() }
        assertEquals(1, calls.get())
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
        assertEquals(readable, view.forms())
        assertEquals(2, keys.calls)
        unavailable { decorated(Source(tenant, stored), provider = null).forms() }
    }

    /**
     * Frist in einer Entscheidung über einer budgetierten Quelle: Die Sicht reicht das Budget weiter. Ist
     * die Restfrist beim ersten Abruf verbraucht, ist `equalityForms` `POLICY_UNAVAILABLE`, ohne `keys` zu rufen;
     * innerhalb der Restfrist liefert sie die lesbaren Formen. Budget und gestellte Uhr lassen dem Aufruf von `keys`
     * die echte Zeit bis `POLICY_MAX_DURATION`.
     *
     * @spec SPEC-388 Nr. 7 b) Frist ist die Restfrist der Entscheidung
     * @spec SPEC-388 Nr. 7 e)
     */
    @Test
    fun `Frist in der Entscheidung ist die Restfrist`() {
        val inner = Budgeted(tenant, stored)
        val view = decorated(inner) as BudgetedPolicyReadView
        unavailable { view.withinPolicyBudget(50_000) { clock += 50_000_000_000; view.forms() } }
        assertEquals(0, keys.calls)
        clock = 0
        assertEquals(readable, view.withinPolicyBudget(50_000) { clock += 49_000_000_000; view.forms() })
        assertEquals(listOf(50_000L, 50_000L), inner.budgets)
    }

    /**
     * Die Restfrist gilt allein, solange `withinPolicyBudget` läuft: Eine spätere Entscheidung über dieselbe Sicht
     * erhält ihre eigene Restfrist, nicht den Rest der früheren. In einer geschachtelten Entscheidung gilt die kürzere
     * der beiden Fristen.
     *
     * @spec SPEC-388 Nr. 7 b) Frist ist die Restfrist der Entscheidung
     */
    @Test
    fun `Restfrist endet mit der Entscheidung und folgt der kuerzeren Frist`() {
        val later = decorated(Source(tenant, stored)) as BudgetedPolicyReadView
        later.withinPolicyBudget(50_000) { clock += 40_000_000_000 }
        assertEquals(readable, later.withinPolicyBudget(50_000) { clock += 45_000_000_000; later.forms() })
        assertEquals(1, keys.calls)
        clock = 0
        val nested = decorated(Source(tenant, stored)) as BudgetedPolicyReadView
        unavailable {
            nested.withinPolicyBudget(50_000) { nested.withinPolicyBudget(1_000_000) { clock += 60_000_000_000; nested.forms() } }
        }
        assertEquals(1, keys.calls)
    }

    /**
     * Wirft `keys` einen Laufzeitfehler (`java.lang.Error`), wirft `equalityForms` denselben Fehler weiter, nicht
     * `POLICY_UNAVAILABLE`; so erreicht er den Aufrufer der Entscheidung unverändert.
     *
     * @spec SPEC-388 Nr. 7 b) wirft `keys`, wirft `equalityForms`
     * @spec SPEC-382 Nr. 1 b) Laufzeitfehler erreicht den Aufrufer unverändert
     */
    @Test
    fun `Error aus keys bleibt ein Error`() {
        val thrown = KeysError()
        keys.failure = { thrown }
        val view = decorated(Source(tenant, stored))
        assertTrue(thrown === assertThrows<KeysError> { view.forms() })
    }

    private class KeysError : Error("Verwahrung im Zustand eines Fehlers der Laufzeit")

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

    /**
     * P3r: Auch über einer Quelle ohne [BudgetedPolicyReadView] ist die Sicht des Dekorators budgetiert. Ist die
     * Restfrist beim ersten Abruf verbraucht, ist `equalityForms` `POLICY_UNAVAILABLE`, ohne `keys` zu rufen;
     * innerhalb der Restfrist liefert sie die lesbaren Formen. Die Arbeit in `withinPolicyBudget` läuft je Aufruf
     * genau einmal und gibt ihr Ergebnis unverändert zurück, auch `null`. Außerhalb von `withinPolicyBudget` gilt
     * `POLICY_MAX_DURATION` ab dem Aufruf.
     *
     * @spec SPEC-388 Nr. 7 b) Restfrist auch über einer Quelle ohne Budget
     * @spec SPEC-388 Nr. 7 e) Dekorator mit blockierendem Zugriff ist budgetiert
     */
    @Test
    fun `Restfrist gilt auch ueber einer Quelle ohne Budget`() {
        val view = decorated(Source(tenant, stored))
        assertTrue(view is BudgetedPolicyReadView, "$view")
        val budgeted = view as BudgetedPolicyReadView
        var runs = 0
        unavailable { budgeted.withinPolicyBudget(50_000) { runs++; clock += 50_000_000_000; budgeted.forms() } }
        assertEquals(0, keys.calls)
        clock = 0
        assertEquals(readable, budgeted.withinPolicyBudget(50_000) { runs++; clock += 49_000_000_000; budgeted.forms() })
        assertNull(budgeted.withinPolicyBudget<String?>(50_000) { runs++; null })
        assertEquals(3, runs)
        clock += 10_000_000_000
        assertEquals(readable, decorated(Source(tenant, stored)).forms())
    }

    /**
     * P3m: Eine Sicht ohne Mandant (Bereich `INSTALLATION`) nennt keine Gleichheitsformen, auch wenn die Quelle
     * entgegen `SPEC-388` Nr. 7 d) welche nennt, und liest `keys` nicht; ohne Schlüssel-Provider ebenso, ohne
     * `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-388 Nr. 7 b) Sicht ohne Mandant liefert die leere Liste, ohne `keys` zu lesen
     */
    @Test
    fun `Sicht ohne Mandant nennt keine Gleichheitsformen`() {
        assertEquals(emptyList<EqualityForm>(), decorated(Source(null, stored)).forms())
        assertEquals(0, keys.calls)
        assertEquals(emptyList<EqualityForm>(), decorated(Source(null, stored), provider = null).forms())
    }

    /**
     * L8: Zu einer genannten Form bleiben die Gleichheitsformen unter einem aktiven, abgelösten, widerrufenen und
     * kompromittierten `MAC`-Schlüssel in der Reihenfolge der Quelle. Die unter dem vernichteten (`k2`), dem mit Zweck
     * `VAULT` (`k3`) und dem in `keys` fehlenden Schlüssel (`k4`) entfallen, auch wenn die genannte Form selbst unter
     * dem vernichteten steht. Die Quelle erhält Typ, Objekt, Attribut und Form unverändert.
     *
     * @spec SPEC-388 Nr. 7 b) `valueEqualityForms` nennt allein Formen unter lesbaren `MAC`-Schlüsseln
     * @spec SPEC-236 Nr. 3 a)
     */
    @Test
    fun `valueEqualityForms nennt allein Formen lesbarer Schluessel`() {
        val source = Source(tenant, emptyList(), stored)
        assertEquals(listOf("k1", "k5", "k6", "k7"), decorated(source).valueForms()?.map { it.keyId })
        assertEquals(listOf(listOf<Any>("identity", id, "alias", "D1.k2.AAAA")), source.asked)
        val destroyed = stored.filter { it.keyId == "k2" }
        assertEquals(emptyList<EqualityForm>(), decorated(Source(tenant, emptyList(), destroyed)).valueForms())
    }

    /**
     * L9: Wirft `keys`, liefert es keine Liste oder fehlt der Provider, wirft `valueEqualityForms`
     * `POLICY_UNAVAILABLE`, auch wenn die Quelle das Objekt nicht führt. Danach lesen dieselbe und eine neue Sicht
     * `keys` erneut. Ein `Error` aus `keys` erreicht den Aufrufer unverändert.
     *
     * @spec SPEC-388 Nr. 7 b) Ausfall von `keys` lässt `valueEqualityForms` werfen und wird nicht gehalten
     */
    @Test
    fun `valueEqualityForms wirft bei einem Ausfall von keys und liest danach neu`() {
        val source = Source(tenant, stored)
        val view = decorated(source)
        keys.failure = { IllegalStateException("Verwahrung nicht erreichbar") }
        unavailable { view.valueForms() }
        unavailable { decorated(Source(tenant, emptyList(), null)).valueForms() }
        unavailable { decorated(source, provider = null).valueForms() }
        unavailable { decorated(source, keysWithoutList()).valueForms() }
        val thrown = KeysError()
        keys.failure = { thrown }
        assertTrue(thrown === assertThrows<KeysError> { view.valueForms() })
        keys.failure = null
        assertEquals(readable, decorated(source).valueForms())
        assertEquals(readable, view.valueForms())
        assertEquals(5, keys.calls)
    }

    /**
     * L9: Ein blockierendes `keys` endet für `valueEqualityForms` außerhalb einer Entscheidung nach
     * `POLICY_MAX_DURATION`, darin nach der Restfrist; die nächste Sicht liest neu.
     *
     * @spec SPEC-388 Nr. 7 b) Ablauf der Frist lässt `valueEqualityForms` werfen
     * @spec SPEC-393 `POLICY_MAX_DURATION` als Frist des Aufrufs von `keys`
     */
    @Test
    @Timeout(30)
    fun `valueEqualityForms wartet hoechstens die Frist auf keys`() {
        val gate = CountDownLatch(1).also { keys.gate = it }
        try {
            unavailable { decorated(Source(tenant, stored)).valueForms() }
            val budgeted = decorated(Budgeted(tenant, stored)) as BudgetedPolicyReadView
            unavailable { budgeted.withinPolicyBudget(20) { budgeted.valueForms() } }
        } finally {
            gate.countDown()
        }
        keys.gate = null
        assertEquals(readable, decorated(Source(tenant, stored)).valueForms())
    }

    /**
     * L10: Beide Operationen einer Sicht teilen eine Lesung von `keys`, gleich welche zuerst ruft, auch über mehrere
     * Objekte. `null` der Quelle bleibt `null`, die leere Liste bleibt leer.
     *
     * @spec SPEC-388 Nr. 7 b) `keys` beim ersten Abruf einer der beiden Operationen
     */
    @Test
    fun `beide Operationen einer Sicht lesen keys einmal und null bleibt null`() {
        val view = decorated(Source(tenant, stored))
        assertEquals(readable, view.valueForms())
        assertEquals(readable, view.forms())
        assertEquals(readable, view.valueEqualityForms("identity", UUID(0, 2), "alias", "D1.k1.AAAA"))
        assertEquals(1, keys.calls)
        val missing = decorated(Source(tenant, stored, null))
        assertEquals(readable, missing.forms())
        assertNull(missing.valueForms())
        assertEquals(2, keys.calls)
        assertEquals(emptyList<EqualityForm>(), decorated(Source(tenant, stored, emptyList())).valueForms())
    }

    /**
     * L10a: Ein Dekorator bildet nacheinander mehrere Sichten, je Operation als einzige der Sicht. Die Sicht nach der
     * Vernichtung von `k5` nennt dessen Form nicht mehr. Eine Sicht eines zweiten Mandanten folgt allein dessen
     * Schlüsselbestand (`k2`, `k4`), die nächste Sicht des ersten wieder dem eigenen. Jede Sicht liest `keys` einmal.
     *
     * @spec SPEC-388 Nr. 7 b) lesbare Schlüssel je Sicht und Mandant, `destroyedAt` ab der Vernichtung
     */
    @Test
    fun `jede Sicht eines Dekorators liest den Schluesselbestand ihres Mandanten neu`() {
        val initial = keys.states
        val operations = mapOf<String, (PolicyReadView) -> List<EqualityForm>?>(
            "equalityForms" to { it.forms() }, "valueEqualityForms" to { it.valueForms() },
        )
        for ((operation, read) in operations) {
            keys.states = initial
            val calls = keys.calls
            val decorator = ReadableEqualityForms(
                { _, scope, _ -> Source((scope as TransactionScope.Tenant).tenantId, stored) }, keys,
            ) { clock }
            fun next(tenantId: TenantId): List<EqualityForm>? {
                val scope = TransactionScope.Tenant(tenantId)
                return read(decorator.view(object : Transaction { override val scope = scope }, scope, null))
            }
            assertEquals(readable, next(tenant), operation)
            keys.states = initial.map { if (it.keyId == "k5") it.copy(destroyedAt = now) else it }
            val remaining = readable.filter { it.keyId != "k5" }
            assertEquals(remaining, next(tenant), "$operation nach der Vernichtung")
            val foreign = stored.filter { it.keyId in setOf("k2", "k4") }
            assertEquals(foreign, next(other), "$operation im anderen Mandanten")
            assertEquals(remaining, next(tenant), "$operation wieder im ersten Mandanten")
            assertEquals(4, keys.calls - calls, operation)
        }
    }

    /**
     * L7: Eine Sicht mit Bereich `INSTALLATION` liefert `null`, auch wenn die Quelle Formen nennt, ohne `keys` zu lesen
     * und ohne Provider.
     *
     * @spec SPEC-388 Nr. 7 b) `valueEqualityForms` einer Sicht mit `INSTALLATION` ist `null`, ohne `keys` zu lesen
     */
    @Test
    fun `valueEqualityForms einer Sicht ohne Mandant ist null`() {
        assertNull(decorated(Source(null, stored)).valueForms())
        assertEquals(0, keys.calls)
        assertNull(decorated(Source(null, stored), provider = null).valueForms())
    }

    private fun keysWithoutList() = Proxy.newProxyInstance(
        PseudonymKeyProvider::class.java.classLoader, arrayOf(PseudonymKeyProvider::class.java),
    ) { _, method, _ ->
        check(method.name == "keys") { method.name }
        null
    } as PseudonymKeyProvider
}
