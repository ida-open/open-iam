package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.archive.postgresql.startProbeArchive
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.LookupKeyContract
import io.github.pt9912.openiam.blf.testing.LookupKeyCustody
import io.github.pt9912.openiam.blf.testing.LookupKeySubject
import io.github.pt9912.openiam.blf.testing.SecretProviderContract
import io.github.pt9912.openiam.blf.testing.SecretProviderSubject
import io.github.pt9912.openiam.blf.testing.SecretVault
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.referenzanwendung.Referenzschema
import io.github.pt9912.openiam.referenzanwendung.TabellenDatenbank
import io.github.pt9912.openiam.referenzanwendung.ZielKonfiguration
import java.security.MessageDigest
import java.time.Instant
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Führt die Beispiele der Anleitung zur Komposition ohne Testumgebung aus; Speicher ist der Tabellenbestand.
 * `Hintergrundarbeit` und `prozessinstanzen` führen `NeuberechnungTest` und `ProzessTest` gegen PostgreSQL aus.
 */
class BeispieleTest {
    /**
     * Die Verdrahtung mit eigenem Typ startet, nimmt eine Korrelationskennung bis zur festgelegten Länge an und bindet
     * die Auditschlüssel, die ein Start mit Restore-Angabe verlangt. Sie führt die genannte Installationskennung und
     * allein die genannten Rechte.
     *
     * @spec SPEC-101
     * @spec SPEC-494
     * @spec SPEC-354
     * @spec SPEC-428 Nr. 6
     */
    @Test
    fun `die verdrahtete Anwendung startet auch mit Restore-Angabe und nimmt die festgelegte Korrelationskennung an`() {
        val installation = Installation()
        installation.starten(rechte = emptyList()).use { app ->
            val abgewiesen = assertThrows<BlfException> {
                Personen(app.commands).anlegen(installation.kontext(), "anlage-0", "Ada", "Lovelace")
            }
            assertEquals(ErrorCode.ACCESS_DENIED, abgewiesen.code)
        }
        installation.starten().use { app ->
            val kontext = installation.kontext().copy(correlationId = "auftrag:" + "1".repeat(56))
            assertEquals(1, Personen(app.commands).anlegen(kontext, "anlage-1", "Ada", "Lovelace").version)
        }
        installation.starten(restore = RestoreNotice("restore-1", JETZT, emptyMap())).use { app ->
            assertNotNull(app.auditVerification)
            val erstes = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.auditChain.records(tx, TransactionScope.Installation, null, 1).single()
            }
            assertEquals(INSTALLATION, erstes.event.draft.installationId)
        }
    }

    /** @spec SPEC-253 Nr. 2 und Nr. 4 */
    @Test
    fun `die Registratur fuehrt den eigenen Typ mit seinen Feldern und seiner Relation`() {
        val typ = checkNotNull(typenMitGeraet().snapshot("device"))
        assertEquals(setOf("serial_number", "location"), typ.propertyDefinitions.map { it.attributeId }.toSet())
        assertEquals(listOf("serial_number"), typ.propertyDefinitions.filter { it.unique }.map { it.attributeId })
        assertEquals(listOf("device_user" to 1), typ.relationDefinitions.map { it.relationId to it.max })
        assertNotNull(typenMitGeraet().snapshot("identity"))
    }

    /** @spec SPEC-095 f) */
    @Test
    fun `der SecretProvider des Beispiels besteht seinen Vertrag`() {
        SecretProviderContract.run("beispiel-tresor") {
            val tresor = ProbeTresor()
            SecretProviderSubject(TresorSecretProvider(tresor::lesen), tresor)
        }.assertPassed()
    }

    /** @spec SPEC-346 Nr. 2 */
    @Test
    fun `der LookupKeyProvider des Beispiels besteht seinen Vertrag`() {
        LookupKeyContract.run("beispiel-bestand") {
            val verwahrung = ProbeVerwahrung()
            LookupKeySubject(BestandLookupKeyProvider(verwahrung::lesen), verwahrung)
        }.assertPassed()
    }

    /**
     * Die Wiederholung mit derselben Kennung liefert das erste Ergebnis und ändert nichts; mit einer neuen Kennung
     * scheitert sie an der erwarteten Version.
     *
     * @spec SPEC-443
     */
    @Test
    fun `eine Person wird angelegt und geaendert und die wiederholte Aenderung wirkt einmal`() {
        val installation = Installation()
        installation.starten().use { app ->
            val personen = Personen(app.commands)
            val person = personen.anlegen(installation.kontext(), "anlage-1", "Ada", "Byron")
            val geaendert = personen.umbenennen(installation.kontext(), "heirat-1", person, "Lovelace")
            assertEquals(2, geaendert.version)
            val bestand = installation.datenbank.rows("blf_audit").size

            assertEquals(geaendert, personen.umbenennen(installation.kontext(), "heirat-1", person, "Lovelace"))

            val gelesen = app.queries.get(installation.kontext(), "identity", person.objectId)
            assertEquals(TypedValue.Text("Lovelace"), gelesen.properties["x_family_name"])
            assertEquals(2, gelesen.version)
            assertEquals(bestand, installation.datenbank.rows("blf_audit").size)
            val konflikt = assertThrows<BlfException> {
                personen.umbenennen(installation.kontext(), "heirat-2", person, "Lovelace")
            }
            assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, konflikt.code)
        }
    }

    /**
     * Die Übergabe nennt Ziel, Referenz und Handelnden; danach gibt die Übernahme die Bindung für das Ziel heraus.
     *
     * @spec SPEC-357 Nr. 1
     * @spec SPEC-357 Nr. 3
     */
    @Test
    fun `die Betreiberbindung zum Keycloak-Ziel gilt nach der Uebergabe`() {
        val installation = Installation()
        val keycloak = KeycloakAnbindung(MANDANT, Endpoint("https", "idm.invalid", 443))
        val betreiber = Actor("https://idp.example", "betrieb-1")
        installation.starten(listOf(keycloak.ziel())).use { app ->
            assertEquals(MANDANT to "idm-west", app.targetBindings.single().let { it.tenantId to it.targetId })
            keycloak.uebergeben(app, betreiber)

            val bindung = app.operatorBindings.activeTarget(MANDANT, "idm-west", "idm-west", "keycloak")
            assertEquals(listOf(SecretRef("standort-west", "idm-client")), bindung?.secretRefs)
        }
        assertEquals(listOf(betreiber.principalId), installation.datenbank.rows("blf_audit")
            .filter { it["action"] == "OPERATOR_BINDING_CHANGE" }.map { it["actor_principal_id"] })
    }

    /** Tabellenbestand aus dem abgeleiteten Schema mit einem Mandanten und den Schlüsseln der Beispiele. */
    private class Installation {
        private val schema = Referenzschema.registry(typenMitGeraet())
        val datenbank = TabellenDatenbank(schema.toByteArray())
        private val suchschluessel = SuchschluesselImSpeicher().apply {
            for (zweck in LookupPurpose.entries) aktivieren(MANDANT, zweck, "such-${zweck.ordinal}")
        }
        private val auditschluessel = MemoryAuditKeys(null).apply {
            for (raum in listOf(TransactionScope.Tenant(MANDANT), TransactionScope.Installation)) {
                introduce(raum, "audit-1", AuditKeyAlgorithm.ED25519, JETZT.minusSeconds(60), null)
            }
        }

        init {
            val manifest = checkNotNull(schema.replayInventory).manifest
            val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(manifest.toByteArray()))
            datenbank.open().use { connection ->
                connection.prepareStatement(
                    "INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest) VALUES (TRUE, ?, ?)",
                ).use {
                    it.setString(1, manifest)
                    it.setString(2, digest)
                    it.executeUpdate()
                }
            }
            PostgresUnitOfWork(datenbank::open).execute(TransactionScope.Installation) { tx ->
                PostgresTenantRegistry().insert(tx, Tenant(MANDANT, TenantState.ACTIVE, 1, JETZT))
            }
        }

        fun starten(
            ziele: List<ZielKonfiguration> = emptyList(), restore: RestoreNotice? = null,
            rechte: List<Grant> = listOf("object.create", "object.update", "object.read")
                .map { Grant("iam-admin", it, "identity") },
        ) = verdrahten(
            INSTALLATION, datenbank::open, startProbeArchive(), typenMitGeraet(), rechte, TresorSecretProvider { null },
            BestandLookupKeyProvider(suchschluessel::bestand), auditschluessel, ziele, restore,
        )

        fun kontext() = sicherheitskontext(MANDANT, JETZT)
    }

    /** Tresor hinter dem Beispiel; nicht erreichbar wirft er wie eine gescheiterte Verbindung. */
    private class ProbeTresor : SecretVault {
        private val werte = HashMap<SecretRef, SecretValue>()
        private var erreichbar = true

        override fun put(ref: SecretRef, value: SecretValue) { werte[ref] = value }
        override fun setReachable(reachable: Boolean) { erreichbar = reachable }
        fun lesen(ref: SecretRef): SecretValue? {
            check(erreichbar) { "Tresor nicht erreichbar" }
            return werte[ref]
        }
    }

    private class ProbeVerwahrung : LookupKeyCustody {
        private val speicher = SuchschluesselImSpeicher()
        private var erreichbar = true

        override fun activate(tenantId: TenantId, purpose: LookupPurpose, keyId: String) =
            speicher.aktivieren(tenantId, purpose, keyId)

        override fun setReachable(reachable: Boolean) { erreichbar = reachable }
        fun lesen(): List<Suchschluessel> {
            check(erreichbar) { "Schlüsselverwaltung nicht erreichbar" }
            return speicher.bestand()
        }
    }

    private companion object {
        const val INSTALLATION = "beispiel-installation"
        val MANDANT = TenantId("werkstatt")
        val JETZT: Instant = Instant.parse("2026-02-03T04:05:06Z")
    }
}
