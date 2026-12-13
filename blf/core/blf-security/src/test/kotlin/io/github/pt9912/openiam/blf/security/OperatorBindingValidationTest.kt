package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TenantId
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/**
 * Prüfung einer Übergabe, soweit die Szenarien `OBP-SC-*` sie nicht prüfen: Jede Zeile
 * ist entweder gültig oder wirft `InvalidOperatorBinding`, die Übernahme macht daraus `OPERATOR_BINDING_INVALID`.
 */
class OperatorBindingValidationTest {
    private val validation = OperatorBindingValidation(mapOf("eigen" to ANY_LOCATION))

    /**
     * Jede `SecretRef` trägt `scope` und `name`, auch in `referenceSecretRefs`.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-095 f)
     */
    @Test
    fun `SecretRef ohne scope oder name ist ungueltig in beiden Rollen`() {
        val leer = listOf(SecretRef("", "name"), SecretRef("scope", ""))
        assertAll(leer.flatMap { ref ->
            listOf(
                { rejected(target().copy(secretRefs = listOf(ref))) },
                { rejected(target().copy(referenceSecretRefs = listOf(ref))) },
            )
        })
        accepted(target().copy(referenceSecretRefs = listOf(SecretRef("scope", "ref"))))
    }

    /**
     * Eine Quellbindung mit Erklärung zur Eindeutigkeit ist ungültig.
     *
     * @spec SPEC-357 Nr. 7 a)
     */
    @Test
    fun `Quellbindung mit Erklaerung ist ungueltig`() {
        accepted(source())
        rejected(source().copy(singleHolder = SingleHolder("User", "DEC-1")))
    }

    /**
     * Zulässig allein `User` bei `kubernetes` und `entity` bei `vault`, Begründung aus 1 bis 128
     * Zeichen `[A-Za-z0-9._:/-]`; jede andere Paarung und jede Begründung außerhalb davon ist ungültig.
     *
     * @spec SPEC-357 Nr. 7 a)
     */
    @Test
    fun `Erklaerung gilt allein fuer die zwei Paarungen und eine Begruendung aus 1 bis 128 erlaubten Zeichen`() {
        val alleArten = "Az09._:/-"
        val zulaessig = listOf(
            declared("kubernetes", "User", "a"),
            declared("vault", "entity", "a".repeat(MAX_JUSTIFICATION)),
            declared("kubernetes", "User", alleArten),
        )
        val unzulaessig = listOf(
            declared("kubernetes", "entity", "a"),
            declared("vault", "User", "a"),
            declared("keycloak", "User", "a"),
            declared("kubernetes", "User", ""),
            declared("kubernetes", "User", "a".repeat(MAX_JUSTIFICATION + 1)),
            declared("kubernetes", "User", "a b"),
            declared("kubernetes", "User", "ä"),
        )
        assertAll(
            zulaessig.map { binding -> { accepted(binding) } } + unzulaessig.map { binding -> { rejected(binding) } },
        )
    }

    /**
     * `location` einer SuccessFactors-Quelle ist `https://<Host>/<companyId>`;
     * Abfrage, Fragment, Benutzerangabe, Port, fehlender Host und eine nicht lesbare Adresse sind ungültig.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-506 Nr. 1
     */
    @Test
    fun `SuccessFactors-Ort ausserhalb der Form https Host companyId ist ungueltig`() {
        val quelle = source().copy(
            adapterType = "successfactors", location = "https://sf.example/company",
            endpoints = listOf(Endpoint("https", "sf.example", HTTPS)), secretRefs = listOf(SecretRef("sf", "key")),
        )
        accepted(quelle)
        val formen = listOf(
            "https://sf.example/company?x=1", "https://sf.example/company#teil", "https://nutzer@sf.example/company",
            "https://sf.example:443/company", "https:/company", "https://sf example/company",
        )
        assertAll(formen.map { form -> { rejected(quelle.copy(location = form)) } })
    }

    /**
     * Eine CSV-Quelle nennt einen absoluten Dateipfad; ein Pfad mit U+0000 ist keiner.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `CSV-Pfad mit Nullzeichen ist ungueltig`() {
        rejected(source().copy(location = "/data/a\u0000b.csv"))
    }

    /**
     * Jede Bindung nennt den `adapterType` ihres Adapters, eine Zielbindung ihre `targetId`; eine
     * Zielbindung mit leerer Zeichenkette als Angabe ist ungültig.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Zielbindung mit leerem adapterType oder leerer targetId ist ungueltig`() {
        rejected(target().copy(adapterType = ""))
        rejected(target().copy(targetId = ""))
    }

    /**
     * Jede Kennung in `removedBindingIds` hat die Form einer `bindingId`, 1 bis 64 Zeichen
     * `[A-Za-z0-9_-]`; eine andere ist ungültig, auch wenn sie kein Ziel nennt.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Kennung ausserhalb der Form in removedBindingIds ist ungueltig`() {
        accepted(target(), setOf("weg"))
        accepted(target(), setOf("a".repeat(MAX_ID)))
        rejected(target(), setOf("a".repeat(MAX_ID + 1)))
        rejected(target(), setOf("a.b"))
        rejected(target(), setOf(""))
    }

    /**
     * Jeder Eintrag in `endpoints` nennt `scheme` und `host` und einen `port` von 1 bis 65535.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Endpunkt nennt Schema und Host und einen Port von 1 bis 65535`() {
        val bindungen = listOf(target(), source().copy(adapterType = "eigen"))
        assertAll(bindungen.flatMap { binding ->
            val mit = { endpoint: Endpoint -> binding.copy(endpoints = listOf(endpoint)) }
            listOf(
                { accepted(mit(Endpoint("https", "h.example", 1))) },
                { accepted(mit(Endpoint("https", "h.example", MAX_PORT))) },
                { rejected(mit(Endpoint("https", "h.example", 0))) },
                { rejected(mit(Endpoint("https", "h.example", MAX_PORT + 1))) },
                { rejected(mit(Endpoint("https", "h.example", -1))) },
                { rejected(mit(Endpoint("", "h.example", HTTPS))) },
                { rejected(mit(Endpoint(" ", "h.example", HTTPS))) },
                { rejected(mit(Endpoint("https", "", HTTPS))) },
                { rejected(mit(Endpoint("https", " ", HTTPS))) },
            )
        })
    }

    /**
     * `adapterType`, `targetId`, `scope` und `name` einer `SecretRef` in beiden Rollen, `scheme` und
     * `host` nennen nichts, wenn sie leer sind oder allein aus Leerraum bestehen, den Zeichen U+0009 bis U+000D, U+001C
     * bis U+001F und denen der Kategorien Zs, Zl und Zp; ein Zeichen außerhalb dieser Menge nennt etwas.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Angabe aus Leerraum nennt nichts und ein Zeichen ausserhalb der Menge nennt etwas`() {
        val felder = angaben()
        val quelle = { wert: String -> source().copy(adapterType = wert) }
        assertAll(
            felder.flatMap { (feld, binding) ->
                LEERRAUM.map { wert -> { rejected(binding(wert), "$feld: ${wert.codes()}") } } +
                    KEIN_LEERRAUM.map { wert -> { accepted(binding(wert), "$feld: ${wert.codes()}") } }
            } + LEERRAUM.map { wert -> { rejected(quelle(wert), "Quelle: ${wert.codes()}") } },
        )
    }

    /**
     * Ein einzelnes Surrogat in `adapterType`, `targetId`, `scheme` oder `host`, `scope` oder `name`
     * einer `SecretRef` beider Rollen, `workloadIdentity`, einem Eintrag von `technicalAccounts` oder einem Schlüssel
     * oder Wert von `settings` macht die Bindung ungültig; dasselbe mit einem vollständigen Paar ist gültig.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `einzelnes Surrogat in einer Angabe ist ungueltig und ein vollstaendiges Paar gueltig`() {
        val felder = angaben() + mapOf(
            "workloadIdentity" to { wert: String -> target().copy(workloadIdentity = wert) },
            "technicalAccounts" to { wert: String -> target().copy(technicalAccounts = listOf("k", wert)) },
            "settings.key" to { wert: String -> target().copy(settings = mapOf(wert to listOf("v"))) },
            "settings.value" to { wert: String -> target().copy(settings = mapOf("k" to listOf("v", wert))) },
        )
        assertAll(felder.flatMap { (feld, binding) ->
            listOf(
                { rejected(binding("a$LONE_SURROGATE"), feld) },
                { accepted(binding("a$SURROGATE_PAIR"), feld) },
            )
        })
    }

    /**
     * Eine Quellbindung führt `referenceSecretRefs` nicht, auch nicht als leere Liste.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Quellbindung mit leerer Liste referenceSecretRefs ist ungueltig`() {
        accepted(source())
        rejected(source().copy(referenceSecretRefs = emptyList()))
    }

    /**
     * Ein einzelnes Surrogat in `location` macht die Bindung ungültig; derselbe Ort mit einem
     * vollständigen Paar ist gültig.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `einzelnes Surrogat in location ist ungueltig und ein vollstaendiges Paar gueltig`() {
        rejected(source().copy(adapterType = "eigen", location = "ort-$LONE_SURROGATE"))
        accepted(source().copy(adapterType = "eigen", location = "ort-$SURROGATE_PAIR"))
    }

    private fun accepted(binding: OperatorBinding, removed: Set<String> = emptySet()) =
        assertDoesNotThrow { validation.check(TENANT, listOf(binding), removed) }

    private fun accepted(binding: OperatorBinding, message: String) =
        assertDoesNotThrow(message) { validation.check(TENANT, listOf(binding), emptySet()) }

    private fun rejected(binding: OperatorBinding, removed: Set<String> = emptySet()) {
        assertThrows<InvalidOperatorBinding> { validation.check(TENANT, listOf(binding), removed) }
    }

    private fun rejected(binding: OperatorBinding, message: String) {
        assertThrows<InvalidOperatorBinding>(message) { validation.check(TENANT, listOf(binding), emptySet()) }
    }

    /** Je Angabe, die leer oder allein aus Leerraum nichts nennt, eine Zielbindung mit dem Wert an dieser Stelle. */
    private fun angaben(): Map<String, (String) -> OperatorBinding> = mapOf(
        "adapterType" to { wert -> target().copy(adapterType = wert) },
        "targetId" to { wert -> target().copy(targetId = wert) },
        "secretRefs.scope" to { wert -> target().copy(secretRefs = listOf(SecretRef(wert, "name"))) },
        "secretRefs.name" to { wert -> target().copy(secretRefs = listOf(SecretRef("scope", wert))) },
        "referenceSecretRefs.scope" to { wert -> target().copy(referenceSecretRefs = listOf(SecretRef(wert, "r"))) },
        "referenceSecretRefs.name" to { wert -> target().copy(referenceSecretRefs = listOf(SecretRef("r", wert))) },
        "scheme" to { wert -> target().copy(endpoints = listOf(Endpoint(wert, "ziel.example", HTTPS))) },
        "host" to { wert -> target().copy(endpoints = listOf(Endpoint("https", wert, HTTPS))) },
    )

    private fun String.codes() = map { "U+%04X".format(it.code) }.toString()

    private fun source() = OperatorBinding(TENANT, "quelle", BindingKind.SOURCE, "csv", location = "/data/quelle.csv")

    private fun target() = OperatorBinding(TENANT, "ziel", BindingKind.TARGET, "keycloak", targetId = "ziel",
        endpoints = listOf(Endpoint("https", "ziel.example", HTTPS)), secretRefs = listOf(SecretRef("scope", "name")))

    private fun declared(adapterType: String, objectClass: String, justification: String) =
        target().copy(adapterType = adapterType, singleHolder = SingleHolder(objectClass, justification))

    private companion object {
        val TENANT = TenantId("pruefung")
        val ANY_LOCATION = OperatorSourceProfile(false) { true }
        const val HTTPS = 443
        const val MAX_JUSTIFICATION = 128
        const val LONE_SURROGATE = "\uD800"
        const val SURROGATE_PAIR = "😀"
        const val MAX_ID = 64
        const val MAX_PORT = 65_535

        /** Leer und je ein Zeichen an den Rändern der Bereiche und aus jeder Kategorie der Leerraum-Menge. */
        val LEERRAUM = listOf(
            "", "\u0009", "\u000D", "\u001C", "\u001F", " ", "\u00A0", "\u3000", "\u2028", "\u2029", " \t",
        )

        /** Je ein Zeichen neben den Bereichen der Menge, U+0085 (`White_Space`, nicht in der Menge) und U+200B (Cf). */
        val KEIN_LEERRAUM = listOf("\u0008", "\u000E", "\u001B", "!", "\u0085", "\u200B")
    }
}
