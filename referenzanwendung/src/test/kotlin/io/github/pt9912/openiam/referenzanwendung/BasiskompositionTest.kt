package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.connector.keycloak.KeycloakTarget
import io.github.pt9912.openiam.iam.connector.keycloak.RevocationCheck
import java.nio.file.Path
import java.sql.Connection
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Konfiguration der Basiskomposition ohne Datenbank. */
class BasiskompositionTest {
    private val endpoint = Endpoint("https", "ziel.invalid", 443)
    private val provider = SecretProvider { _ -> error("nicht aufgerufen") }
    private val untouched: () -> Connection = { error("Datenhaltung berührt") }

    @Test
    fun `jedes Attribut der Erweiterung von identity traegt das Praefix x_ und ist kein Pflichtattribut`() {
        val attributes = Basiskomposition.IDENTITY.attributes.values

        assertEquals(setOf("x_given_name", "x_family_name", "x_email", "x_department", "x_display_name"), attributes.map { it.attributeId }.toSet())
        assertEquals(emptyList<String>(), attributes.filter { !it.attributeId.startsWith("x_") || it.required }.map { it.attributeId })
    }

    @Test
    fun `die Spalten der Tabelle und die Namen im Regelpaket sind die der Erweiterung`() {
        val schema = Basiskomposition.schema()
        val rule = Basiskomposition.anzeigename().decodeToString()

        Basiskomposition.IDENTITY.attributes.keys.forEach { assertEquals(true, Regex("\\b$it\\b").containsMatchIn(schema), it) }
        assertEquals(emptyList<String>(), listOf("given_name", "family_name", "email", "department", "display_name")
            .filter { Regex("(?<![\\w])$it\\s+text").containsMatchIn(schema) || Regex("\"(attributeId|name)\": \"$it\"").containsMatchIn(rule) })
    }

    @Test
    fun `das Schreibbudget des Ziels keycloak folgt den Zeitgrenzen seines Connectors`() {
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(2), request = Duration.ofSeconds(200))

        val binding = Basiskomposition.keycloak(TenantId("t-1"), endpoint, timeouts = timeouts).bind(provider)

        assertSame(timeouts, binding.timeouts)
    }

    @Test
    fun `das Ziel keycloak gilt in dem Mandanten, den die Zielkonfiguration nennt`() {
        val first = Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(provider)
        val second = Basiskomposition.keycloak(TenantId("t-2"), endpoint).bind(provider)

        assertEquals(TenantId("t-1"), first.tenantId)
        assertEquals(TenantId("t-1"), first.ref().tenantId)
        assertEquals(TenantId("t-2"), second.tenantId)
        assertEquals(TenantId("t-2"), second.ref().tenantId)
    }

    @Test
    fun `Command-Aufbewahrung unter einem Tag endet vor der Datenhaltung`() {
        val problem = assertThrows<BlfException> { Basiskomposition(untouched, commandRetentionDays = 0) }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, problem.code)
    }

    @Test
    fun `eine Referenz ohne angebundenen Provider endet den Bau mit PORT_NOT_CONFIGURED vor der Datenhaltung`() {
        val failure = assertThrows<BlfException> {
            Basiskomposition(untouched, targets = listOf(Basiskomposition.keycloak(TenantId("t-1"), endpoint)))
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("Referenz referenzanwendung/keycloak-ziel ohne Provider", failure.message)
    }

    @Test
    fun `ein Ziel ohne Referenz braucht keinen Provider`() {
        val bound = Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(provider)
        val withoutReference = ZielKonfiguration(emptyList()) { bound }

        assertEquals(listOf(bound), Basiskomposition.binden(listOf(withoutReference), null))
    }

    @Test
    fun `die Komposition reicht ihren Provider an die Zielkonfiguration`() {
        var received: SecretProvider? = null
        val target = ZielKonfiguration(listOf(Basiskomposition.KEYCLOAK_SECRET)) {
            received = it
            Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(it)
        }

        Basiskomposition.binden(listOf(target), provider)

        assertSame(provider, received)
    }

    @Test
    fun `eine Referenz ohne Pfad im Provider der Referenzanwendung endet den Bau mit PORT_NOT_CONFIGURED`() {
        val files = DateiSecretProvider(emptyMap())

        val failure = assertThrows<BlfException> {
            Basiskomposition(
                untouched,
                secrets = files,
                targets = listOf(Basiskomposition.keycloak(TenantId("t-1"), endpoint)),
            )
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
    }

    @Test
    fun `eine Referenz mit Pfad im Provider der Referenzanwendung bindet das Ziel`() {
        val file = SecretFile(Path.of("zugang.json"), SecretKind.CLIENT_CREDENTIALS)
        val files = DateiSecretProvider(mapOf(Basiskomposition.KEYCLOAK_SECRET to file))

        val bindings = Basiskomposition.binden(listOf(Basiskomposition.keycloak(TenantId("t-1"), endpoint)), files)

        assertEquals(listOf(TenantId("t-1")), bindings.map { it.tenantId })
    }

    @Test
    fun `der Rueckruf des Ziels keycloak ist ohne Angabe REQUIRE und folgt der Angabe`() {
        val tenant = TenantId("t-1")
        val standard = Basiskomposition.keycloak(tenant, endpoint).bind(provider).target as KeycloakTarget
        val lockerung = Basiskomposition.keycloak(tenant, endpoint, revocation = RevocationCheck.OFF).bind(provider)
            .target as KeycloakTarget

        assertEquals(RevocationCheck.REQUIRE, standard.revocation)
        assertEquals(RevocationCheck.OFF, lockerung.revocation)
    }

    @Test
    fun `eine abgeleitete Zielkonfiguration nennt dieselben Referenzen und braucht denselben Provider`() {
        val derived = Basiskomposition.keycloak(TenantId("t-1"), endpoint).mit { it.copy(targetId = "anders") }

        assertEquals(listOf(Basiskomposition.KEYCLOAK_SECRET), derived.secretRefs)
        val failure = assertThrows<BlfException> { Basiskomposition.binden(listOf(derived), null) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("anders", derived.bind(provider).targetId)
    }

    @Test
    fun `die Referenz des Ziels keycloak steht in der Konfiguration und in der Bindung`() {
        val own = SecretRef("test", "anderes-ziel")

        val configuration = Basiskomposition.keycloak(TenantId("t-1"), endpoint, secret = own)

        assertEquals(listOf(own), configuration.secretRefs)
        assertEquals(listOf(own), configuration.bind(provider).access.secretRefs)
        val file = SecretFile(Path.of("x"), SecretKind.PASSWORD)
        val files = DateiSecretProvider(mapOf(Basiskomposition.KEYCLOAK_SECRET to file))
        assertThrows<BlfException> { Basiskomposition.binden(listOf(configuration), files) }
    }
}
