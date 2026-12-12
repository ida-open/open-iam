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
 * Prüfung einer Übergabe nach SPEC-357 Nr. 2 und Nr. 7 a), soweit die Szenarien `OBP-SC-*` sie nicht prüfen: Jede Zeile
 * ist entweder gültig oder wirft `InvalidOperatorBinding`, die Übernahme macht daraus `OPERATOR_BINDING_INVALID`.
 */
class OperatorBindingValidationTest {
    private val validation = OperatorBindingValidation(mapOf("eigen" to ANY_LOCATION))

    /** SPEC-357 Nr. 2 mit SPEC-095 f): Jede `SecretRef` trägt `scope` und `name`, auch in `referenceSecretRefs`. */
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

    /** SPEC-357 Nr. 7 a): Eine Quellbindung mit Erklärung zur Eindeutigkeit ist ungültig. */
    @Test
    fun `Quellbindung mit Erklaerung ist ungueltig`() {
        accepted(source())
        rejected(source().copy(singleHolder = SingleHolder("User", "DEC-1")))
    }

    /**
     * SPEC-357 Nr. 7 a): zulässig allein `User` bei `kubernetes` und `entity` bei `vault`, Begründung aus 1 bis 128
     * Zeichen `[A-Za-z0-9._:/-]`; jede andere Paarung und jede Begründung außerhalb davon ist ungültig.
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
     * SPEC-357 Nr. 2 mit SPEC-506 Nr. 1: `location` einer SuccessFactors-Quelle ist `https://<Host>/<companyId>`;
     * Abfrage, Fragment, Benutzerangabe, Port, fehlender Host und eine nicht lesbare Adresse sind ungültig.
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

    /** SPEC-357 Nr. 2: Eine CSV-Quelle nennt einen absoluten Dateipfad; ein Pfad mit U+0000 ist keiner. */
    @Test
    fun `CSV-Pfad mit Nullzeichen ist ungueltig`() {
        rejected(source().copy(location = "/data/a\u0000b.csv"))
    }

    /**
     * SPEC-357 Nr. 2: Jede Bindung nennt den `adapterType` ihres Adapters, eine Zielbindung ihre `targetId`; eine
     * Zielbindung mit leerer Angabe ist ungültig.
     */
    @Test
    fun `Zielbindung mit leerem adapterType oder leerer targetId ist ungueltig`() {
        assertAll(listOf("", " ").flatMap { leer ->
            listOf({ rejected(target().copy(adapterType = leer)) }, { rejected(target().copy(targetId = leer)) })
        })
    }

    /** SPEC-357 Nr. 2: Auch eine Kennung in `removedBindingIds` hat die Form einer `bindingId`. */
    @Test
    fun `Kennung ausserhalb der Form in removedBindingIds ist ungueltig`() {
        accepted(target(), setOf("weg"))
        rejected(target(), setOf("a.b"))
        rejected(target(), setOf(""))
    }

    /** SPEC-357 Nr. 2: Die Kennungen ausgelieferter Quelladapter und die leere Kennung trägt kein eigenes Profil. */
    @Test
    fun `eigenes Quellprofil unter einer vorbehaltenen oder leeren Kennung wird nicht angenommen`() {
        assertAll(listOf("csv", "successfactors", "", " ").map { id ->
            { assertThrows<IllegalArgumentException> { OperatorBindingValidation(mapOf(id to ANY_LOCATION)) } }
        })
    }

    /**
     * SPEC-357 Nr. 2 a) und `AGENTS.md` §3.9: Ohne kanonische Form (einzelnes Surrogat) ist eine Bindung ungültig;
     * derselbe Text mit einem vollständigen Paar ist gültig.
     */
    @Test
    fun `einzelnes Surrogat in einem Textfeld ist ungueltig und ein vollstaendiges Paar gueltig`() {
        val felder = listOf<(String) -> OperatorBinding>(
            { text -> source().copy(adapterType = "eigen", location = "ort-$text") },
            { text -> target().copy(technicalAccounts = listOf("konto-$text")) },
            { text -> target().copy(settings = mapOf("schluessel" to listOf("wert-$text"))) },
        )
        assertAll(felder.flatMap { feld ->
            listOf({ rejected(feld(LONE_SURROGATE)) }, { accepted(feld(SURROGATE_PAIR)) })
        })
    }

    private fun accepted(binding: OperatorBinding, removed: Set<String> = emptySet()) =
        assertDoesNotThrow { validation.check(TENANT, listOf(binding), removed) }

    private fun rejected(binding: OperatorBinding, removed: Set<String> = emptySet()) {
        assertThrows<InvalidOperatorBinding> { validation.check(TENANT, listOf(binding), removed) }
    }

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
    }
}
