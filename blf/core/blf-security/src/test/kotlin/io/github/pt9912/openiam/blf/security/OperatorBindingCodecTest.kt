package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TenantId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

/** Gespeicherte Form einer Bindung: Lesen nach Schreiben liefert dieselbe Bindung. */
class OperatorBindingCodecTest {
    /**
     * Jedes Feld der Bindung kommt unverändert zurück, auch jeder Eintrag einer Liste; ein Wert, der
     * sich in genau einem Feld unterscheidet, ergibt eine andere gespeicherte Form.
     *
     * @spec SPEC-357 Nr. 1
     */
    @Test
    fun `jedes Feld uebersteht den Rundweg und aendert die gespeicherte Form`() {
        val voll = full()
        assertEquals(voll, roundTrip(voll))
        val abweichend = mapOf(
            "kind" to voll.copy(kind = BindingKind.SOURCE),
            "adapterType" to voll.copy(adapterType = "vault"),
            "targetId" to voll.copy(targetId = "anderes"),
            "location" to voll.copy(location = "/anders"),
            "endpoints.scheme" to voll.copy(endpoints = listOf(Endpoint("http", "a.example", PORT), voll.endpoints[1])),
            "endpoints.host" to voll.copy(endpoints = listOf(Endpoint("https", "c.example", PORT), voll.endpoints[1])),
            "endpoints.port" to
                voll.copy(endpoints = listOf(Endpoint("https", "a.example", PORT + 1), voll.endpoints[1])),
            "secretRefs.scope" to voll.copy(secretRefs = listOf(SecretRef("anders", "s1"))),
            "secretRefs.name" to voll.copy(secretRefs = listOf(SecretRef("scope", "anders"))),
            "workloadIdentity" to voll.copy(workloadIdentity = "anders"),
            "technicalAccounts" to voll.copy(technicalAccounts = listOf("k1")),
            "referenceSecretRefs" to voll.copy(referenceSecretRefs = listOf(SecretRef("ref", "anders"))),
            "singleHolder.objectClass" to voll.copy(singleHolder = SingleHolder("entity", "DEC-1")),
            "singleHolder.justification" to voll.copy(singleHolder = SingleHolder("User", "DEC-2")),
            "settings" to voll.copy(settings = mapOf("a" to listOf("1", "3"), "b" to emptyList())),
        )
        assertAll(abweichend.map { (feld, binding) ->
            {
                assertEquals(binding, roundTrip(binding), feld)
                assertNotEquals(OperatorBindingCodec.write(voll), OperatorBindingCodec.write(binding), feld)
            }
        })
    }

    /**
     * Optionale Angaben fehlen oder sind leer, und beides bleibt getrennt: `referenceSecretRefs` und
     * `settings` als `null` und als leere Sammlung, die Pflichtlisten leer.
     *
     * @spec SPEC-357 Nr. 1
     */
    @Test
    fun `fehlende und leere optionale Gruppen bleiben getrennt`() {
        val ohne = OperatorBinding(TENANT, "q", BindingKind.SOURCE, "csv", location = "/q.csv")
        val leer = ohne.copy(referenceSecretRefs = emptyList(), settings = emptyMap())
        assertEquals(ohne, roundTrip(ohne))
        assertEquals(leer, roundTrip(leer))
        assertNotEquals(OperatorBindingCodec.write(ohne), OperatorBindingCodec.write(leer))
        val leereListe = ohne.copy(settings = mapOf("a" to emptyList()))
        assertEquals(leereListe, roundTrip(leereListe))
    }

    /**
     * Die gespeicherte Form hängt allein vom Wert ab, die Reihenfolge der Schlüssel von `settings` gehört
     * nicht zum Wert; zwei Einfügereihenfolgen derselben `settings` ergeben dieselbe gespeicherte Form.
     *
     * @spec SPEC-357 Nr. 1
     */
    @Test
    fun `settings in anderer Reihenfolge ergeben dieselbe gespeicherte Form`() {
        val vorwaerts = full().copy(settings = linkedMapOf("a" to listOf("1"), "b" to listOf("2")))
        val rueckwaerts = full().copy(settings = linkedMapOf("b" to listOf("2"), "a" to listOf("1")))
        assertEquals(vorwaerts, rueckwaerts)
        assertEquals(OperatorBindingCodec.write(vorwaerts), OperatorBindingCodec.write(rueckwaerts))
    }

    private fun roundTrip(binding: OperatorBinding) =
        OperatorBindingCodec.read(binding.tenantId, binding.bindingId, OperatorBindingCodec.write(binding))

    private fun full() = OperatorBinding(
        TENANT, "ziel", BindingKind.TARGET, "kubernetes",
        targetId = "cluster",
        location = "/ort",
        endpoints = listOf(Endpoint("https", "a.example", PORT), Endpoint("ldaps", "b.example", LDAPS)),
        secretRefs = listOf(SecretRef("scope", "s1")),
        workloadIdentity = "workload",
        technicalAccounts = listOf("k1", "k2"),
        referenceSecretRefs = listOf(SecretRef("ref", "r1")),
        singleHolder = SingleHolder("User", "DEC-1"),
        settings = mapOf("a" to listOf("1", "2"), "b" to emptyList()),
    )

    private companion object {
        val TENANT = TenantId("kodierung")
        const val PORT = 443
        const val LDAPS = 636
    }
}
