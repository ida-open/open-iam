package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.security.AuditCheckpointSignatures
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyPairGenerator
import java.security.Signature
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

class AuditOfflinePruefungTest {
    @TempDir
    lateinit var directory: Path

    private val laborId = TenantId("labor")
    private val workshopId = TenantId("werkstatt")
    private val laborScope = TransactionScope.Tenant(laborId)
    private val workshopScope = TransactionScope.Tenant(workshopId)
    private val installation = TransactionScope.Installation
    private val fromAudit = UUID.fromString("a1000000-1b01-4199-8c11-000000000001")
    private val toAudit = UUID.fromString("a1000000-1b01-4199-8c11-000000000002")
    private val unprotected = UUID.fromString("a1000000-1b01-4199-8c11-000000000003")
    private val labEvent = UUID.fromString("a1000000-1b01-4199-8c11-000000000004")
    private val installationFrom = UUID.fromString("a1000000-1b01-4199-8c11-000000000005")
    private val installationTo = UUID.fromString("a1000000-1b01-4199-8c11-000000000006")
    private val windowFrom = Instant.parse("2026-03-05T07:00:00Z")
    private val windowTo = Instant.parse("2026-03-06T19:00:00Z")

    /**
     * @spec SPEC-222 Nr. 4 a), f) und g) Geprüfte Bereiche, Befundfenster und NOTICE ohne Fehlerstatus.
     * @spec SPEC-352 Nr. 4 Die Installationskette hat einen eigenen Prüfaufruf und eine eigene JSON-Zeile.
     */
    @Test
    fun `Der Operator übernimmt bekannte Sequenzen Geltungsräume und Befundfenster`() {
        val window = Finding(FindingCode.CHECKPOINT_OVERDUE, sequence = 3, windowFrom = windowFrom, windowTo = windowTo)
        val workshop = ChainVerification(
            workshopId, VerificationResult.FINDINGS, fromAudit, toAudit, unprotected, listOf(window),
        )

        val run = evaluate(workshop = { workshop })

        assertEquals(0, run.code)
        val expected = setOf(
            VerificationCall(laborScope, null), VerificationCall(workshopScope, 9), VerificationCall(installation, 4),
        )
        assertEquals(expected.size, run.calls.size)
        assertEquals(expected, run.calls.toSet())
        assertEquals(3, run.output.size)
        assertEquals(
            setOf(
                mapOf(
                    "scope" to "tenant", "tenantId" to "labor", "result" to "OK",
                    "checkedFromAuditId" to labEvent.toString(), "checkedToAuditId" to labEvent.toString(),
                    "unprotectedFromAuditId" to labEvent.toString(), "findings" to emptyList<Any>(),
                ),
                mapOf(
                    "scope" to "tenant", "tenantId" to "werkstatt", "result" to "FINDINGS",
                    "checkedFromAuditId" to fromAudit.toString(), "checkedToAuditId" to toAudit.toString(),
                    "unprotectedFromAuditId" to unprotected.toString(),
                    "findings" to listOf(mapOf(
                        "code" to "CHECKPOINT_OVERDUE", "severity" to "NOTICE", "sequence" to 3L,
                        "windowFrom" to windowFrom.toString(), "windowTo" to windowTo.toString(),
                    )),
                ),
                mapOf(
                    "scope" to "installation", "result" to "OK",
                    "checkedFromAuditId" to installationFrom.toString(), "checkedToAuditId" to installationTo.toString(),
                    "findings" to emptyList<Any>(),
                ),
            ),
            run.output.toSet(),
        )
    }

    /** @spec SPEC-222 Nr. 4 g) Eine nicht ausführbare Prüfung liefert Status 2, leere Befunde und keine Prüfgrenzen. */
    @Test
    fun `Ein ungelaufener Geltungsraum ergibt Status zwei mit leerer Befundliste`() {
        val run = evaluate(lab = { ChainVerification(laborId, VerificationResult.NOT_EXECUTED) })

        assertEquals(2, run.code)
        assertEquals(notExecuted("tenant") + ("tenantId" to "labor"), run.report(laborId))
        assertEquals(3, run.output.size)
    }

    /** @spec SPEC-222 Nr. 4 e) und g) Ein vom Prüfport gemeldeter Manipulationsbefund ergibt vorrangig Status 1. */
    @Test
    fun `Ein gemeldeter Prüfungsbefund mit Fehlerstatus hat Vorrang vor Nichtausführung`() {
        val finding = Finding(FindingCode.HASH_MISMATCH, auditId = toAudit)
        val run = evaluate(
            lab = { ChainVerification(laborId, VerificationResult.NOT_EXECUTED) },
            workshop = {
                ChainVerification(workshopId, VerificationResult.FINDINGS, fromAudit, toAudit, findings = listOf(finding))
            },
        )

        assertEquals(1, run.code)
        assertEquals(notExecuted("tenant") + ("tenantId" to "labor"), run.report(laborId))
        assertEquals(
            listOf(mapOf("code" to "HASH_MISMATCH", "severity" to "MANIPULATION", "auditId" to toAudit.toString())),
            run.report(workshopId)["findings"],
        )
    }

    /**
     * @spec SPEC-222 Nr. 4 g) Beim regulären Datenhaltungsausfall gibt die Auswertung NOT_EXECUTED aus.
     * @spec SPEC-352 Nr. 4 Auch ein Ausfall der Installationsprüfung erhält seine eigene JSON-Zeile.
     */
    @Test
    fun `Ausfälle der Mandantenprüfung und der Installationsprüfung behalten ihre Geltungsräume`() {
        val run = evaluate(
            lab = { throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE) },
            verifyInstallation = { throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE) },
        )

        assertEquals(2, run.code)
        assertEquals(notExecuted("tenant") + ("tenantId" to "labor"), run.report(laborId))
        assertEquals(notExecuted("installation"), run.report(null))
        assertEquals("OK", run.report(workshopId)["result"])
    }

    /** Der TSV-Dateivertrag unterscheidet leere geladene und ungeladene Schlüsselbestände. */
    @Test
    fun `Eine geladene leere Sicht ist von einer fehlenden Sicht unterscheidbar`() {
        val keys = loadKeys("scope\tTENANT\tlabor\t-\n")

        assertEquals(emptyList<Any>(), keys.keys(laborScope))
        assertThrows<RuntimeException> { keys.keys(workshopScope) }
        assertNull(keys.lastKnownSequence(laborScope))
        assertNull(keys.lastKnownSequence(workshopScope))
    }

    /**
     * @spec SPEC-458 Nr. 1 Der Bestand liefert Schlüssel als PublicKey des abgefragten Geltungsraums.
     * @spec SPEC-352 Nr. 3 Der Installationsbestand führt seinen eigenen Schlüssel ohne Mandant.
     */
    @Test
    fun `Dateibestand liefert je Geltungsraum den gebundenen öffentlichen Schlüssel`() {
        val generator = KeyPairGenerator.getInstance("Ed25519")
        val workshopKey = generator.generateKeyPair().public
        val installationKey = generator.generateKeyPair().public
        val encoder = Base64.getEncoder()
        val workshopPublic = encoder.encodeToString(workshopKey.encoded)
        val installationPublic = encoder.encodeToString(installationKey.encoded)
        val until = Instant.parse("2028-03-05T07:00:00Z")
        val keyFile = listOf(
            "scope\tTENANT\tlabor\t-",
            "scope\tTENANT\twerkstatt\t9",
            "scope\tINSTALLATION\t-\t4",
            "key\tTENANT\twerkstatt\twerkstatt-1\tED25519\t$workshopPublic\t$windowFrom\t$until\t-\t-",
            "key\tINSTALLATION\t-\tinstallation-1\tED25519\t$installationPublic\t$windowFrom\t-\t-\t-",
        )
        val keys = loadKeys(keyFile.joinToString("\n"))

        val tenantKey = keys.keys(workshopScope).single()
        val separate = keys.keys(installation).single()
        assertEquals(workshopId, tenantKey.tenantId)
        assertEquals("werkstatt-1", tenantKey.keyId)
        assertEquals(AuditKeyAlgorithm.ED25519, tenantKey.algorithm)
        assertArrayEquals(workshopKey.encoded, tenantKey.publicKey.encoded)
        assertEquals(windowFrom, tenantKey.validFrom)
        assertEquals(until, tenantKey.validUntil)
        assertEquals(9L, keys.lastKnownSequence(workshopScope))
        assertEquals(4L, keys.lastKnownSequence(installation))
        assertNull(separate.tenantId)
        assertEquals("installation-1", separate.keyId)
        assertArrayEquals(installationKey.encoded, separate.publicKey.encoded)
        assertEquals(emptyList<Any>(), keys.keys(laborScope))
    }

    /** @spec SPEC-458 Nr. 1 Der Bestand liefert den öffentlichen P-256-Schlüssel mit seiner Geltung im Mandanten. */
    @Test
    fun `Ein öffentlicher P-256-Schlüssel aus dem Betreiberbestand verifiziert den Prüfpunkt seines Mandanten`() {
        val vectors = checkNotNull(javaClass.getResource("/kern/audit-checkpoint-signatures.tsv")).readText()
        val vector = vectors.lineSequence().map { it.split('\t') }
            .single { it.take(3) == listOf("ECDSA_P256", "true", "false") }
        val encoded = vector[3]
        val tenant = TenantId("audit-a")
        val keyId = "Schlüssel-😀"
        val validFrom = Instant.parse("2026-12-10T00:00:00Z")
        val validUntil = Instant.parse("2026-12-11T00:00:00Z")
        val keys = loadKeys(listOf(
            "scope\tTENANT\t${tenant.value}\t-",
            "scope\tINSTALLATION\t-\t-",
            "key\tTENANT\t${tenant.value}\t$keyId\tECDSA_P256\t$encoded\t$validFrom\t$validUntil\t-\t-",
        ).joinToString("\n"))
        val checkpoint = AuditCheckpoint(
            tenantId = tenant, sequence = 9_007_199_254_740_993L, headAuditId = UUID(0, 8),
            headHash = "1".repeat(64), anchorHash = "2".repeat(64),
            signedAt = Instant.parse("2026-12-10T00:00:02.123456789Z"), keyId = keyId,
            gap = null, signature = vector[4],
        )

        val key = keys.keys(TransactionScope.Tenant(tenant)).single()
        val verification = Signature.getInstance("SHA256withECDSA")
        verification.initVerify(key.publicKey)
        verification.update(AuditCheckpointSignatures.bytes(checkpoint))

        assertEquals(tenant, key.tenantId)
        assertEquals(keyId, key.keyId)
        assertEquals(AuditKeyAlgorithm.ECDSA_P256, key.algorithm)
        assertEquals(validFrom, key.validFrom)
        assertEquals(validUntil, key.validUntil)
        assertArrayEquals(Base64.getDecoder().decode(encoded), key.publicKey.encoded)
        assertTrue(keys.keys(TransactionScope.Installation).isEmpty())
        assertTrue(verification.verify(Base64.getUrlDecoder().decode(checkpoint.signature)))
    }

    /** Der TSV-Dateivertrag behandelt einen Eintrag ohne gültige Sequenz als ungeladenen Gesamtbestand. */
    @Test
    fun `Ein ungültiger Sequenzwert verhindert die teilweise Übernahme des Schlüsselbestands`() {
        val keys = loadKeys("scope\tTENANT\tlabor\t3\nscope\tINSTALLATION\t-\tkeine-sequenz\n")

        assertThrows<RuntimeException> { keys.keys(laborScope) }
        assertThrows<RuntimeException> { keys.keys(installation) }
        assertNull(keys.lastKnownSequence(laborScope))
    }

    private fun loadKeys(contents: String): AuditOperatorKeyFile {
        val file = directory.resolve("audit-public.tsv")
        Files.writeString(file, contents)
        return AuditOperatorKeyFile.load(file)
    }

    private fun evaluate(
        lab: () -> ChainVerification = { ChainVerification(laborId, VerificationResult.OK, labEvent, labEvent, labEvent) },
        workshop: () -> ChainVerification = {
            ChainVerification(workshopId, VerificationResult.OK, fromAudit, toAudit, unprotected)
        },
        verifyInstallation: () -> ChainVerification = {
            ChainVerification(null, VerificationResult.OK, installationFrom, installationTo)
        },
    ): OperatorRun {
        val generator = KeyPairGenerator.getInstance("Ed25519")
        val encoder = Base64.getEncoder()
        val workshopPublic = encoder.encodeToString(generator.generateKeyPair().public.encoded)
        val installationPublic = encoder.encodeToString(generator.generateKeyPair().public.encoded)
        val rows = listOf(
            "scope\tTENANT\tlabor\t-",
            "scope\tTENANT\twerkstatt\t9",
            "scope\tINSTALLATION\t-\t4",
            "key\tTENANT\twerkstatt\twerkstatt-1\tED25519\t$workshopPublic\t$windowFrom\t-\t-\t-",
            "key\tINSTALLATION\t-\tinstallation-1\tED25519\t$installationPublic\t$windowFrom\t-\t-\t-",
        )
        val keys = loadKeys(rows.joinToString("\n"))
        val output = mutableListOf<Map<*, *>>()
        val port = RecordingVerifier(
            mapOf(laborScope to lab, workshopScope to workshop, installation to verifyInstallation),
        )
        val status = AuditChainVerification.evaluate(listOf(laborId, workshopId), port, keys) {
            output += JsonReader.read(it) as Map<*, *>
        }
        return OperatorRun(status, output, port.calls)
    }

    private fun notExecuted(scope: String) =
        mapOf("scope" to scope, "result" to "NOT_EXECUTED", "findings" to emptyList<Any>())

    private data class VerificationCall(val scope: TransactionScope, val lastKnownSequence: Long?)
    private data class OperatorRun(val code: Int, val output: List<Map<*, *>>, val calls: List<VerificationCall>) {
        fun report(tenant: TenantId?) = output.single { line ->
            line["tenantId"] == tenant?.value && line["scope"] == if (tenant == null) "installation" else "tenant"
        }
    }

    private class RecordingVerifier(
        private val reports: Map<TransactionScope, () -> ChainVerification>,
    ) : AuditVerifier {
        val calls = mutableListOf<VerificationCall>()

        override fun verifyChain(tenantId: TenantId, lastKnownSequence: Long?): ChainVerification =
            report(TransactionScope.Tenant(tenantId), lastKnownSequence)

        override fun verifyInstallationChain(lastKnownSequence: Long?): ChainVerification =
            report(TransactionScope.Installation, lastKnownSequence)

        private fun report(scope: TransactionScope, lastKnownSequence: Long?): ChainVerification {
            calls += VerificationCall(scope, lastKnownSequence)
            return reports.getValue(scope)()
        }
    }
}
