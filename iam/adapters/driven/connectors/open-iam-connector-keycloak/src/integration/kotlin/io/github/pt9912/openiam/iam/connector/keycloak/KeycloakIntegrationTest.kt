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
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.CreationProof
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
import io.github.pt9912.openiam.iam.testing.MatchComparison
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
 * (SPEC-212), Fehlerantworten des Ziels (SPEC-135), der abgewiesene Realm `master`, ein Realm, dessen Name im Pfad
 * kodiert werden muss, und der Selbsttest (SPEC-220 Nr. 9) mit der Pflichteinrichtung und mit einer weiteren Rolle.
 * Der Connector spricht allein mit dem Proxy aus [KeycloakZiel]; Aufbau und Kontrolle lesen Keycloak unmittelbar.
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

    private fun connector(secret: String = umgebung.provisioningSecret, clientId: String = "openiam-provisioning") =
        KeycloakTarget(SecretProvider {
            ziel.credentials.incrementAndGet()
            SecretValue.ClientCredentials(clientId, secret)
        }, ziel.anchors)

    /**
     * Keycloak führt `username` in Kleinschreibung und jedem Benutzer; für `email` hat der Connector keine Regel. Das
     * Ziel kennt keine zweite Regel.
     */
    private fun vergleich(): MatchComparison {
        val bound = ref()
        val email = bound.mapping.objects.map { it.copy(correlation = it.correlation.copy(target = "email")) }
        return MatchComparison(
            equal = listOf(TypedValue.Text("M-1") to TypedValue.Text("m-1")),
            different = listOf(TypedValue.Text("m-1") to TypedValue.Text("m-2")),
            invalid = TypedValue.Text(""),
            unproven = bound.copy(mapping = bound.mapping.copy(objects = email)),
            mandatory = true,
        )
    }

    /** Token und die drei Aufrufe des Selbsttests (SPEC-220 Nr. 9 f)) für [clientId], wie der Proxy sie sieht. */
    private fun selbsttest(clientId: String): List<String> {
        val admin = "GET /admin/realms/${KeycloakTestumgebung.REALM}"
        val management = umgebung.adminList("/clients?clientId=realm-management").single()["id"]
        val account = umgebung.adminList("/users?username=service-account-$clientId&exact=true").single()["id"]
        return listOf(
            "POST /realms/${KeycloakTestumgebung.REALM}/protocol/openid-connect/token",
            "$admin/clients?clientId=realm-management&first=0&max=100",
            "$admin/users?username=service-account-$clientId&exact=true&first=0&max=100",
            "$admin/users/$account/role-mappings/clients/$management/composite",
        )
    }

    /**
     * Mit der Pflichteinrichtung findet der Selbsttest Client und Service-Account und liest genau die vier Rollen: Der
     * Proxy sieht nach dem Token die drei Aufrufe in dieser Reihenfolge, danach die Suche nach `m-1`, und `readState`
     * liefert den Benutzer ohne Fehler.
     *
     * @spec SPEC-220 Nr. 9 f) mit der Pflichteinrichtung findet er Client und Service-Account und liest genau die vier Rollen
     * @spec SPEC-220 Nr. 9 h) Token vor dem Selbsttest, Selbsttest vor der Suche nach dem Benutzer
     */
    @Test
    fun `mit der Pflichteinrichtung besteht der Selbsttest an der Testinstanz`() {
        ziel.seed(listOf(TargetObjectSeed("ext-1", TypedValue.Text("m-1"))))
        ziel.log.clear()

        val state = connector().readState(ref(), vorgabe(null, null))

        assertEquals(null, state.failure)
        assertEquals(listOf("ext-1"), state.matches.map { it.externalId })
        val log = ziel.log.toList()
        assertEquals(selbsttest("openiam-provisioning"), log.take(4))
        assertEquals("GET /admin/realms/${KeycloakTestumgebung.REALM}/users?username=m-1&exact=true&first=0&max=100",
            log[4])
    }

    /**
     * Zwei Service-Accounts mit der Pflichteinrichtung und einer weiteren Rolle aus `realm-management`: unmittelbar
     * `view-realm` (`openiam-provisioning-view-realm`) und `view-events` aus der Gruppe `realm-zusatz`
     * (`openiam-provisioning-gruppe`); beide sieht die Berechtigung auf `realm-management`. `readState` und ein `apply`,
     * das `/g-a` entziehen würde, enden je mit `INSUFFICIENT_RIGHTS`; der Proxy sieht je allein Token und die drei
     * Aufrufe des Selbsttests, kein Schreiben, und `m-1` behält `/g-a`.
     *
     * @spec SPEC-220 Nr. 9 a) eine weitere Rolle, unmittelbar oder aus einer Gruppe, INSUFFICIENT_RIGHTS ohne weiteren Aufruf am Ziel
     * @spec SPEC-220 Nr. 9 b) eine zusätzliche Rolle wie view-realm zählt als Abweichung
     * @spec SPEC-220 Nr. 9 f) mit einer weiteren Rolle, auch aus einer Gruppe, weicht die Menge ab
     * @spec LH-FA-25 e) eine versehentlich vergebene Rolle aus realm-management legt den Connector still
     */
    @Test
    fun `eine weitere Rolle, auch aus einer Gruppe, legt den Connector an der Testinstanz still`() {
        val insufficient = ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")
        listOf("openiam-provisioning-view-realm", "openiam-provisioning-gruppe").forEach { clientId ->
            ziel.seed(listOf(TargetObjectSeed("ext-1", TypedValue.Text("m-1"), assignments = setOf(grantA))))
            val erwartet = selbsttest(clientId)
            ziel.log.clear()

            val state = connector(clientId = clientId).readState(ref(), vorgabe(null, null))
            val result = connector(clientId = clientId)
                .apply(ProvisioningCommand("cmd", "corr", ref(), vorgabe("ext-1", emptyList())), session)

            assertEquals(insufficient to emptyList<Any>(), state.failure to state.matches, clientId)
            assertEquals(ProvisioningResult.Outcome.FAILED to insufficient, result.outcome to result.failure, clientId)
            assertEquals(erwartet + erwartet, ziel.log.toList(), clientId)
            assertEquals(emptyList<TargetWrite>(), ziel.writes(), clientId)
            assertEquals(setOf(grantA), ziel.objects().single().assignments, clientId)
        }
    }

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
     * Der Testkit-Bericht umfasst TGT-CT-01 bis TGT-CT-06, TGT-CT-11, TGT-CT-12, TGT-CT-14 und TGT-CT-16, eine
     * Teilmenge des Katalogs TGT-CT-01 bis TGT-CT-17 (SPEC-450 Nr. 10). TGT-CT-11, TGT-CT-12 und TGT-CT-14 laufen jeweils mit einem
     * Teil des Katalogfalls (`teil`, SPEC-299 Nr. 2 c)).
     * Grenze: TGT-CT-07 bis TGT-CT-10, TGT-CT-13, TGT-CT-15, TGT-CT-17 und die übrigen Teile prüfen Operationen und Felder, die
     * `ProvisioningTarget` nicht führt. Träger: die Zeile `wave-006-adapter` der Roadmap, für TGT-CT-07 slice-250, für
     * TGT-CT-08 slice-247, für TGT-CT-17 slice-510.
     */
    @Test
    fun `die Vertragsfaelle von provisioning-target bestehen gegen Keycloak`() {
        val report = ProvisioningTargetContract.run("keycloak") {
            ProvisioningTargetSubject(connector(), ziel, ref(), vergleich(), grantA = grantA, grantB = grantB, grantC = grantC,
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

    /**
     * Realm [KeycloakTestumgebung.KODIERT] (`İzmir Ì 100%2F`): `apply` legt `m-1` an, Keycloak gibt ihm dabei seine
     * Standard-Rolle; `readState` findet ihn über die externe Kennung und über den Abgleichswert und liefert die
     * Standard-Rolle nicht. Admin API und Token-Endpunkt antworten also unter dem Segment
     * `%C4%B0zmir%20%C3%8C%20100%252F`, Keycloak dekodiert es einmal. Unter dem Namen `İzmir Ì 100%252F`, den Keycloak
     * nicht führt und den ein zweites Dekodieren in den Namen des Realms verwandelte, endet `readState` beim Token mit
     * `TARGET_DEFINITION_MISSING`.
     *
     * @spec SPEC-220 Nr. 1 c) · ein Name mit Zeichen außerhalb von ASCII, Leerzeichen und % geht als prozentkodiertes Pfadsegment an Admin API und Token-Endpunkt, und Keycloak dekodiert es vor der Suche nach dem Realm genau einmal; ein angenommener Name, den das Ziel nicht führt, endet beim ersten Aufruf mit TARGET_DEFINITION_MISSING
     * @spec SPEC-220 Nr. 6 a) · die Standard-Rolle, die Keycloak einem neuen Benutzer des Realms mit İ gibt, liefert readState nicht
     */
    @Test
    fun `ein Realm, dessen Name kodiert werden muss, wird ueber Admin API und Token-Endpunkt erreicht`() {
        val realm = KeycloakTestumgebung.KODIERT
        val target = ref(realm = realm, positive = emptyList())

        val created = connector().apply(ProvisioningCommand("cmd", "corr", target, vorgabe(null, emptyList())), session)
        val id = checkNotNull(created.externalId) { "keine Anlage: ${created.failure}" }
        val held = umgebung.adminList("/users/$id/role-mappings/realm", realm = realm).map { it["name"] as String }
        val byId = connector().readState(target, vorgabe(id, emptyList()))
        val byName = connector().readState(target, vorgabe(null, emptyList()))
        val missing = connector().readState(ref(realm = "\u0130zmir \u00CC 100%252F"), vorgabe(null, null))

        assertEquals(ProvisioningResult.Outcome.ACCEPTED, created.outcome)
        assertEquals(1, held.count { it.startsWith("default-roles-") }, "Keycloak gibt die Standard-Rolle: $held")
        assertEquals(null to null, byId.failure to byName.failure)
        assertEquals(listOf(id), byId.matches.map { it.externalId })
        assertEquals(listOf(id), byName.matches.map { it.externalId })
        assertEquals(emptyList<TargetGrant>(), byId.matches.single().assignments)
        assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "TARGET_DEFINITION_MISSING"), missing.failure)
    }

    /**
     * Ein Name aus 255 × `U+1D538`, den Keycloak nicht führt: Der Connector nimmt ihn an, das Segment hat 3060 Zeichen.
     * Keycloak antwortet am Token-Endpunkt mit 404, und `readState` endet mit `TARGET_DEFINITION_MISSING`; eine
     * Abweisung der Anfragezeile ergäbe 400 (`CREDENTIALS_INVALID`) oder 414 (`OPERATION_REJECTED`), eine Abweisung im
     * Connector `MAPPING_VIOLATION` ohne Anfrage. Der Proxy zählt die Anfrage.
     *
     * @spec SPEC-220 Nr. 1 c) (3) ein angenommener, nicht geführter Name aus 255 Codepunkten mit je vier Bytes in UTF-8 (kodiert 3060 Zeichen) endet am Token-Endpunkt mit 404, beim ersten Aufruf TARGET_DEFINITION_MISSING
     */
    @Test
    fun `ein nicht gefuehrter Realm aus 255 Codepunkten ausserhalb der BMP endet mit TARGET_DEFINITION_MISSING`() {
        val realm = String(Character.toChars(0x1D538)).repeat(255)
        val before = ziel.requests.get()

        val state = connector().readState(ref(realm = realm), vorgabe(null, null))

        assertEquals(255, realm.codePointCount(0, realm.length))
        assertEquals(3060, realm.toByteArray(Charsets.UTF_8).size * 3)
        assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "TARGET_DEFINITION_MISSING"), state.failure)
        assertEquals(before + 1, ziel.requests.get())
    }
}
