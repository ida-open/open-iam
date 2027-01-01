package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

/**
 * Was der Wächter über ein genanntes pseudonymisiertes Attribut erfährt, je nachdem, ob sein Klartext der gespeicherten
 * Form gleicht, von ihr abweicht oder der Vergleich kein Ergebnis hat: an Objektport und Prozessbefehl das
 * Vergleichsergebnis und die Form im Nachher.
 *
 * @spec SPEC-366 Nr. 1 a) Vergleichsergebnis und Form im Nachher an Objektport und Prozessbefehl
 * @spec SPEC-356 Nr. 7
 */
internal class GuardedPseudonymTest : ObjectCommandsFixture() {
    private val formed = mapOf("secret" to FormedPseudonym(PROPOSED, emptyList()))
    private val forms = object : PseudonymVersionForms {
        override fun propose(tx: Transaction, version: PseudonymVersion) = object : ProposedVersionForms {
            override val formed = this@GuardedPseudonymTest.formed
            override fun record(tx: Transaction) = Unit
        }
    }

    /** Der MAC-Schlüssel, den der Prüfwert eines Befehls mit geschütztem Attribut braucht. */
    private val keys = object : PseudonymKeyProvider {
        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose) = "key-1"
        override fun keyState(tenantId: TenantId, keyId: String) =
            PseudonymKeyState(keyId, KeyPurpose.MAC, 256, Instant.EPOCH)

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) = ByteArray(32)
        override fun keys(tenantId: TenantId) = error("nicht gebraucht")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) =
            error("nicht gebraucht")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) =
            error("nicht gebraucht")
        override fun randomBytes(n: Int) = error("nicht gebraucht")
        override fun destroyKeys(tenantId: TenantId) = error("nicht gebraucht")
    }
    private val kept = PseudonymizedValue(STORED_SECRET)
    private val reference = MutationObjectReference("note", stored.id)
    private val named = mapOf(reference to setOf("secret"))

    private fun seedSecret() {
        seed("note", stored.id, mapOf("secret" to kept))
        guarded.clear()
    }

    /** Das Nachher trägt in jeder Lage eine Form, die gespeicherte allein bei Gleichheit. */
    private val expected = mapOf("geheim" to (named to kept), "anders" to (named to PROPOSED),
        UNCOMPARED to (emptyMap<MutationObjectReference, Set<String>>() to PROPOSED))

    private fun assertGuarded(text: String) {
        val change = guarded.single().second
        val planned = change.objects.single()
        val seen = change.comparedPseudonymAttributes to planned.after?.properties?.get("secret")
        assertEquals(expected.getValue(text), seen, text)
        assertEquals(kept, planned.before?.properties?.get("secret"), text)
    }

    /** Am Prozessbefehl. */
    @Test
    fun `am Prozessbefehl nennt der Waechter den Vergleich und traegt die Form`() {
        for (text in expected.keys) {
            seedSecret()
            run(UPDATE, update("secret" to TypedValue.Text(text)), component(forms = forms))
            assertGuarded(text)
        }
    }

    /** Am Objektport gilt dasselbe wie am Prozessbefehl; geschrieben wird auch bei Gleichheit die vorgesehene Form. */
    @Test
    fun `am Objektport nennt der Waechter allein ein verglichenes Attribut`() {
        val port = component(forms = forms, counters = PortCounter, keys = keys)
        for (text in expected.keys) {
            seedSecret()
            val change = ObjectUpdate("aendern-$text", "note", stored.id, 1, mapOf("secret" to TypedValue.Text(text)))
            port.update(portCaller(tenant), change)
            assertGuarded(text)
            assertEquals(PROPOSED, current().properties["secret"], text)
        }
    }
}
