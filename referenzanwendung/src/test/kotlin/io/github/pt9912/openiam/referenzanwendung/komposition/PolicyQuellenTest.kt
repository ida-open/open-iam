package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/**
 * Die Lesesichten der Policy, die die Basiskomposition an Autorisierung, Vergleich vorher und nachher und Vorschau
 * übergibt: Die Quelle nennt eine Form unter einem lesbaren Schlüssel (`k1`) und eine unter einem vernichteten
 * (`k2`), dessen Vernichtung die Quelle noch nicht erfasst hat. Jede übergebene Sicht nennt allein die lesbare.
 */
class PolicyQuellenTest {
    private val tenant = TenantId("mandant")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = object : Transaction { override val scope = this@PolicyQuellenTest.scope }
    private val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
    private val now = Instant.parse("2026-12-18T00:00:00Z")
    private val readable = EqualityForm("k1", "D1.k1.AAAA")
    private val destroyed = EqualityForm("k2", "D1.k2.BBBB")
    private val dormancy = RestrictedRelationSource { _, _, relations -> relations.map { false } }
    private val restricted = mutableListOf<RestrictedRelationSource?>()

    private val keys = proxy<PseudonymKeyProvider> { name ->
        check(name == "keys") { name }
        listOf(
            PseudonymKeyState("k1", KeyPurpose.MAC, 256, now),
            PseudonymKeyState("k2", KeyPurpose.MAC, 256, now, destroyedAt = now),
        )
    }

    private val base = PolicyDataSource { _, _, source ->
        restricted += source
        proxy<PolicyReadView> { name ->
            when (name) {
                "getScope" -> scope
                "equalityForms" -> listOf(readable, destroyed)
                else -> error(name)
            }
        }
    }

    private val sources = PolicyQuellen(base, keys, modelPolicyBound = true) { dormancy }

    private inline fun <reified T> proxy(crossinline answer: (String) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
            answer(method.name)
        } as T

    private fun PolicyDataSource.forms() = view(tx, scope, null).equalityForms("identity", id, "alias")

    /**
     * Die Sicht der Autorisierung nennt allein die Form des lesbaren Schlüssels und liest ruhende Beziehungen aus der
     * Quelle der Komposition.
     *
     * @spec SPEC-388 Nr. 7 b) Dekorator um die Quelle der Policy
     * @spec SPEC-240 Nr. 3
     */
    @Test
    fun `die Sicht der Autorisierung nennt allein lesbare Formen`() {
        assertEquals(listOf(readable), sources.policy.forms())
        assertSame(dormancy, restricted.single())
    }

    /**
     * Die Sicht des Vergleichs vorher und nachher nennt allein die Form des lesbaren Schlüssels.
     *
     * @spec SPEC-388 Nr. 7 b) Dekorator um die Quelle des Vergleichs vorher und nachher
     * @spec SPEC-240 Nr. 3
     */
    @Test
    fun `die Sicht des Vergleichs vorher und nachher nennt allein lesbare Formen`() {
        assertEquals(listOf(readable), checkNotNull(sources.comparison).forms())
    }

    /**
     * Die Sicht der Vorschau nennt allein die Form des lesbaren Schlüssels.
     *
     * @spec SPEC-388 Nr. 7 b) Dekorator um die Quelle der Vorschau
     * @spec SPEC-240 Nr. 3
     */
    @Test
    fun `die Sicht der Vorschau nennt allein lesbare Formen`() {
        assertEquals(listOf(readable), checkNotNull(sources.preview).forms())
    }

    /**
     * Die Sicht der Auswertung nennt mit und ohne ausgelieferte Policy allein die Form des lesbaren Schlüssels.
     *
     * @spec SPEC-388 Nr. 1 Quelle der Engine im Dekorator, auch ohne `blf-policy`
     * @spec SPEC-240 Nr. 3
     */
    @Test
    fun `die Sicht der Auswertung nennt mit und ohne Policy allein lesbare Formen`() {
        for (bound in listOf(true, false)) {
            val evaluation = PolicyQuellen(base, keys, modelPolicyBound = bound) { dormancy }.evaluation
            assertEquals(listOf(readable), checkNotNull(evaluation).forms(), "Policy gebunden: $bound")
        }
    }

    /**
     * Ohne ausgelieferte Policy gibt es weder Vergleich noch Vorschau, und die Sicht der Autorisierung liest die für
     * die Engine gebundene Quelle nicht.
     *
     * @spec SPEC-388 Nr. 1 getrennte Bindung von Policy und Auswertung
     */
    @Test
    fun `ohne Policy fehlen Vergleich und Vorschau und die Autorisierung liest die Quelle nicht`() {
        val engineOnly = PolicyQuellen(base, keys, modelPolicyBound = false) { dormancy }
        assertNull(engineOnly.comparison)
        assertNull(engineOnly.preview)
        assertEquals(emptyList<EqualityForm>(), engineOnly.policy.forms())
        assertEquals(emptyList<RestrictedRelationSource?>(), restricted)
    }

    /**
     * Ohne Quelle fehlen Vergleich, Vorschau und die Sicht der Auswertung.
     *
     * @spec SPEC-388 Nr. 1 ohne gebundene Quelle entsteht keine Sicht
     */
    @Test
    fun `ohne Quelle fehlen Vergleich und Vorschau`() {
        val none = PolicyQuellen(null, keys, modelPolicyBound = false) { dormancy }
        assertNull(none.comparison)
        assertNull(none.preview)
        assertNull(none.evaluation)
    }
}
