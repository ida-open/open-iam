package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.WriteDecision
import io.github.pt9912.openiam.iam.testing.ProvisioningTargetContract
import io.github.pt9912.openiam.iam.testing.ProvisioningTargetSubject
import io.github.pt9912.openiam.iam.testing.TargetAction
import io.github.pt9912.openiam.iam.testing.TargetObjectSeed
import io.github.pt9912.openiam.iam.testing.TargetWrite
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Integrationsfälle des Keycloak-Connectors gegen Keycloak ohne Komposition (SPEC-542 Anm. 10 Nr. 1 b), SPEC-220):
 * die Vertragsfälle von `provisioning-target` mit den Fähigkeiten `uniqueMatchKey` und `targetDerivedReasonCode`
 * (SPEC-450 Nr. 10), deren Bericht der Lauf gegen den Fake-Lauf vergleicht; dazu die Rechtegrenze des Service-Accounts
 * (SPEC-212), Fehlerantworten des Ziels (SPEC-135) und der abgewiesene Realm `master`. Der Connector spricht allein mit
 * dem Proxy aus [KeycloakZiel]; Aufbau und Kontrolle lesen Keycloak unmittelbar.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KeycloakIntegrationTest {
    private lateinit var umgebung: KeycloakTestumgebung
    private lateinit var ziel: KeycloakZiel
    private val grantA = TargetGrant(KeycloakTarget.GROUP, "/g-a")
    private val grantB = TargetGrant(KeycloakTarget.GROUP, "/g-b")
    private val grantC = TargetGrant(KeycloakTarget.GROUP, "/g-c")
    private val foreign = TargetGrant(KeycloakTarget.GROUP, "/g-foreign")
    private val secretRef = SecretRef("integration", "keycloak")

    @BeforeAll
    fun prepare() {
        umgebung = KeycloakTestumgebung()
        ziel = KeycloakZiel(umgebung)
    }

    @AfterAll
    fun shutdown() {
        if (::ziel.isInitialized) ziel.close()
        if (::umgebung.isInitialized) umgebung.close()
    }

    private fun connector(secret: String = umgebung.provisioningSecret) = KeycloakTarget(
        SecretProvider { SecretValue.ClientCredentials("openiam-provisioning", secret) },
        ziel.anchors,
    )

    private fun ref(
        realm: String = KeycloakTestumgebung.REALM,
        positive: List<TargetGrant> = listOf(grantA, grantB, grantC),
    ) =
        TargetRef(
            TenantId("integration"),
            "keycloak",
            1,
            TargetMapping(
                scope = mapOf("realm" to listOf(realm)),
                objects = listOf(
                    ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ENTITLED),
                        Correlation("username", "email"), ownershipMarker = KeycloakZiel.MARKER),
                ),
                entitlements = emptyList(),
                positiveList = positive,
            ),
            TargetAccess("integration", listOf(Endpoint("https", "127.0.0.1", ziel.port)), listOf(secretRef)),
        )

    private fun vorgabe(externalId: String?, assignments: List<TargetGrant>?) = TargetObject(
        UUID.nameUUIDFromBytes("subjekt".toByteArray()), "user", TypedValue.Text("m-1"), externalId,
        TargetObjectState.ACTIVE, assignments,
    )

    private val session = object : ApplySession {
        override fun beforeWrite() = WriteDecision.PROCEED

        override fun recordDelivered(externalId: String) = Unit

        override fun recordCreation(proof: CreationProof) = Unit
    }

    /**
     * Der Testkit-Bericht umfasst TGT-CT-01 bis TGT-CT-06, TGT-CT-11, TGT-CT-12 und TGT-CT-14, eine Teilmenge des
     * Katalogs TGT-CT-01 bis TGT-CT-15 (SPEC-450 Nr. 10). TGT-CT-11, TGT-CT-12 und TGT-CT-14 laufen jeweils mit einem
     * Teil des Katalogfalls (`teil`, SPEC-299 Nr. 2 c)).
     * Grenze: TGT-CT-07 bis TGT-CT-10, TGT-CT-13, TGT-CT-15 und die übrigen Teile prüfen Operationen und Felder, die
     * `ProvisioningTarget` nicht führt. Träger: die Zeile `wave-006-adapter` der Roadmap, für TGT-CT-07 slice-250, für
     * TGT-CT-08 slice-247.
     */
    @Test
    fun `die Vertragsfaelle von provisioning-target bestehen gegen Keycloak`() {
        val report = ProvisioningTargetContract.run("keycloak") {
            ProvisioningTargetSubject(connector(), ziel, ref(), grantA = grantA, grantB = grantB, grantC = grantC,
                foreign = foreign, uniqueMatchKey = true, targetDerivedReasonCode = true)
        }
        System.getProperty("openiam.integration.bericht")?.let { verzeichnis ->
            Files.writeString(Path.of(verzeichnis, "contract-test.json"), report.toJson())
            Files.writeString(Path.of(verzeichnis, "contract-test.xml"), report.toJUnitXml())
        }
        report.assertPassed()
    }

    /** @spec SPEC-212 Pflichteinrichtung Keycloak · Rollen des Service-Accounts */
    @Test
    fun `der Service-Account traegt aus realm-management allein die Rollen der Pflichteinrichtung`() {
        val account = umgebung.adminList("/users?username=service-account-openiam-provisioning&exact=true").single()
        val management = umgebung.adminList("/clients?clientId=realm-management").single()
        val roles = umgebung.adminList("/users/${account["id"]}/role-mappings/clients/${management["id"]}/composite")
            .map { it["name"] as String }.toSet()

        assertEquals(setOf("query-users", "query-clients", "query-groups", "view-users"), roles)
    }

    /**
     * @spec SPEC-212 Grenzen je Ziel · Abweisung einer Zuordnung außerhalb der Zielrechte
     * @spec SPEC-135 · dauerhafte Abweisung als INSUFFICIENT_RIGHTS
     */
    @Test
    fun `eine Zuordnung ausserhalb der Rechte des Service-Accounts weist Keycloak mit INSUFFICIENT_RIGHTS ab`() {
        ziel.seed(listOf(TargetObjectSeed("ext-1", TypedValue.Text("m-1"))))

        val result = connector().apply(ProvisioningCommand("cmd", "corr", ref(), vorgabe("ext-1", listOf(foreign))),
            session)

        assertEquals(ProvisioningResult.Outcome.FAILED, result.outcome)
        assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS"), result.failure)
        assertEquals(emptySet<TargetGrant>(), ziel.objects().single().assignments)
        assertEquals(listOf(TargetWrite(TargetAction.ASSIGN, foreign, false)), ziel.writes())
    }

    /** @spec SPEC-135 · dauerhafte Abweisung als CREDENTIALS_INVALID */
    @Test
    fun `ein falsches Client-Geheimnis endet mit CREDENTIALS_INVALID ohne Treffer`() {
        ziel.seed(listOf(TargetObjectSeed("ext-1", TypedValue.Text("m-1"))))

        val state = connector(secret = "falsch-${UUID.randomUUID()}").readState(ref(), vorgabe(null, null))

        assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "CREDENTIALS_INVALID"), state.failure)
        assertEquals(emptyList<Any>(), state.matches)
    }

    /** @spec SPEC-135 · fehlende Gruppe als TARGET_DEFINITION_MISSING ohne Schreiben */
    @Test
    fun `eine Gruppe, die das Ziel nicht fuehrt, endet mit TARGET_DEFINITION_MISSING ohne Schreiben`() {
        val missing = TargetGrant(KeycloakTarget.GROUP, "/g-gibt-es-nicht")
        ziel.seed(listOf(TargetObjectSeed("ext-1", TypedValue.Text("m-1"))))

        val result = connector().apply(
            ProvisioningCommand("cmd", "corr", ref(positive = listOf(grantA, missing)),
                vorgabe("ext-1", listOf(missing))),
            session,
        )

        assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "TARGET_DEFINITION_MISSING"), result.failure)
        assertEquals(emptyList<TargetWrite>(), ziel.writes())
    }

    /**
     * `readState` und `apply` je mit `master`, `Master` und `MASTER` enden dauerhaft mit `MAPPING_VIOLATION`;
     * der Proxy zählt keine Anfrage, auch keine an den Token-Endpunkt.
     * Grenze: Die Abweisung in `checkMapping`, beim Vorlegen und beim Freigeben prüft der Fall nicht, der Port führt
     * `checkMapping` nicht; Träger: slice-247.
     *
     * @spec SPEC-220 Nr. 1 a) · readState und apply mit dem Realm master in jeder Schreibweise dauerhaft MAPPING_VIOLATION, ohne Anfrage am Ziel
     */
    @Test
    fun `der Realm master wird in jeder Schreibweise ohne Anfrage an das Ziel abgewiesen`() {
        ziel.seed(emptyList())
        val before = ziel.requests.get()

        val states = listOf("master", "Master", "MASTER")
            .map { connector().readState(ref(realm = it), vorgabe(null, null)) }
        val applied = listOf("master", "Master", "MASTER")
            .map { connector().apply(ProvisioningCommand("cmd", "corr", ref(realm = it), vorgabe(null, listOf(grantA))),
                session) }

        assertEquals(List(3) { ConnectorFailure(ErrorClass.PERMANENT, "MAPPING_VIOLATION") }, states.map { it.failure })
        assertEquals(List(3) { ConnectorFailure(ErrorClass.PERMANENT, "MAPPING_VIOLATION") }, applied.map { it.failure })
        assertEquals(before, ziel.requests.get())
    }
}
