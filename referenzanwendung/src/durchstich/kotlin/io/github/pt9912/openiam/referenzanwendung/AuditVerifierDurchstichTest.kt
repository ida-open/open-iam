package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.AuditVerifierContract
import io.github.pt9912.openiam.blf.testing.AuditVerifierSubject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.Base64
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Der Betreiber-Port liest echte PostgreSQL-Zeilen und prüft öffentlich verifizierbare Signaturen. */
class AuditVerifierDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `die produktive Prüfung erfüllt die drei Fahrszenarien gegen PostgreSQL`() {
        val db = derived("audit_verify_contract")
        val report = AuditVerifierContract.run("postgres-audit-verifier") {
            db.clear()
            AuditVerifierSubject(db.verifier(), db)
        }
        assertEquals(setOf("AVR-SC-01", "AVR-SC-02", "AVR-SC-03"), report.cases.map { it.fixtureId }.toSet())
        report.assertPassed()
    }

    @Test
    fun `Seiten und Schlusskopf bleiben bei gleichzeitigem Append und Archivwechsel in demselben Lesebild`() {
        val db = derived("audit_verify_snapshot")
        db.tenant(tenant, TenantState.ACTIVE)
        (1L..103L).forEach { db.append(db.draft(scope, it), auditVerifyTime, archived = it == 100L) }
        val cp = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val expectedEnd = db.chain(scope).last().event.draft.auditId
        var pages = 0
        val observed = object : AuditChainStore by db.storage {
            override fun verificationRecords(
                tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
            ): List<AuditVerificationRecord> = db.storage.verificationRecords(tx, scope, after, limit).also {
                if (pages++ == 0) db.append(db.draft(scope, 500), auditVerifyTime, archived = true)
            }
        }
        val report = db.verifier(observed).verifyChain(tenant, cp.sequence)
        assertTrue(pages > 1)
        assertEquals(VerificationResult.OK, report.result)
        assertEquals(UUID(0, 1), report.checkedFromAuditId)
        assertEquals(expectedEnd, report.checkedToAuditId)
        assertEquals(UUID(0, 500), db.verifier().verifyChain(tenant, cp.sequence).checkedToAuditId)
        db.execute("UPDATE blf_audit SET correlation_id = 'changed' WHERE tenant_id = 'audit-records' AND sequence = 100")
        assertEquals(
            listOf(FindingCode.HASH_MISMATCH), db.verifier().verifyChain(tenant, cp.sequence).codes(),
        )
        db.execute(
            "UPDATE blf_audit SET correlation_id = 'synthetic-canary-100', payload = '[false]' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 100",
        )
        val malformed = db.verifier().verifyChain(tenant, cp.sequence)
        assertEquals(VerificationResult.FINDINGS, malformed.result)
        assertEquals(listOf(FindingCode.HASH_MISMATCH), malformed.codes())
        assertEquals(UUID(0, 100), malformed.findings.single().auditId)
        assertEquals(UUID(0, 500), malformed.checkedToAuditId)
        val ordinaryReadFailed = assertThrows(TransactionFailed::class.java) { db.chain(scope) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, ordinaryReadFailed.kind)
        db.execute("DELETE FROM blf_audit WHERE tenant_id = 'audit-records' AND sequence = 100")
        assertEquals(listOf(FindingCode.CHAIN_BROKEN), db.verifier().verifyChain(tenant, cp.sequence).codes())
    }

    @Test
    fun `leere Ketten bleiben unverändert und der schreibfreie Adapter weist Kopf-Anlage ab`() {
        val db = derived("audit_verify_empty")
        db.tenant(tenant, TenantState.ACTIVE)
        val installation = TransactionScope.Installation
        assertEquals(ChainVerification(tenant, VerificationResult.OK), db.verifier().verifyChain(tenant, null))
        assertEquals(ChainVerification(null, VerificationResult.OK), db.verifier().verifyInstallationChain(null))
        assertEquals(0, db.countHeads())
        assertThrows(TransactionFailed::class.java) {
            PostgresUnitOfWork.readOnlySnapshot(db::connect).execute(installation) {
                db.storage.lockHead(it, installation)
            }
        }
        assertEquals(0, db.countHeads())
        val unknown = assertThrows(BlfException::class.java) { db.verifier().verifyChain(TenantId("unknown"), null) }
        assertEquals(ErrorCode.TENANT_UNKNOWN, unknown.code)
        val notInitialized = assertThrows(BlfException::class.java) {
            db.verifier(initialized = false).verifyChain(tenant, null)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, notInitialized.code)
    }

    @Test
    fun `geladener leerer Schlüsselbestand eigener Scope und Nichtausführung sind unterscheidbar`() {
        val db = derived("audit_verify_keys")
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val checkpoint = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val foreignScope = TransactionScope.Tenant(TenantId("foreign-tenant"))
        val foreign = FixtureSigner.create(foreignScope, checkpoint.keyId, AuditKeyAlgorithm.ED25519)
        db.keys.set(scope, foreign)
        assertEquals(listOf(FindingCode.CHECKPOINT_KEY_UNKNOWN), db.verifier().verifyChain(tenant, null).codes())
        db.keys.set(scope, FixtureSigner.create(scope, checkpoint.keyId, AuditKeyAlgorithm.ED25519))
        assertEquals(listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID), db.verifier().verifyChain(tenant, null).codes())
        db.keys.set(scope)
        assertEquals(listOf(FindingCode.CHECKPOINT_KEY_UNKNOWN), db.verifier().verifyChain(tenant, null).codes())
        db.setVerificationKeysLoaded(scope, false)
        val unavailable = ChainVerification(tenant, VerificationResult.NOT_EXECUTED)
        assertEquals(unavailable, db.verifier().verifyChain(tenant, null))
        db.setVerificationKeysLoaded(scope, true)
        db.execute("ALTER TABLE blf_audit RENAME TO blf_audit_unreadable")
        assertEquals(unavailable, db.verifier().verifyChain(tenant, null))
    }

    @Test
    fun `ein beschädigtes Gap bleibt als Manipulation seiner Sequenz sichtbar`() {
        val db = derived("audit_verify_malformed_gap")
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val signer = db.keys.signers(scope).single()
        val signed = db.checkpoint(scope, 3, auditVerifyTime.plusSeconds(3), signer,
            gap = AuditGap(2, 2, auditVerifyTime, auditVerifyTime.plusSeconds(2)))
        db.save(scope, signed)
        assertEquals(listOf(FindingCode.RESTORE_GAP), db.verifier().verifyChain(tenant, 3).codes())

        db.execute("UPDATE blf_audit_checkpoint SET gap = '[]' WHERE tenant_id = 'audit-records' AND sequence = 3")
        val malformed = db.verifier().verifyChain(tenant, 3)
        assertEquals(VerificationResult.FINDINGS, malformed.result)
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID, FindingCode.CHECKPOINT_SEQUENCE_GAP),
            malformed.codes(),
        )
        assertEquals(listOf(3L, 3L), malformed.findings.map { it.sequence })
        assertTrue(malformed.findings.all { it.auditId == null && it.severity == FindingSeverity.MANIPULATION })
        val ordinaryReadFailed = assertThrows(TransactionFailed::class.java) { db.checkpoints(scope) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, ordinaryReadFailed.kind)
    }

    @Test
    fun `ein jüngerer falscher Prüfpunkt schließt das nach dem gültigen Prüfpunkt offene Fenster nicht`() {
        val db = derived("audit_verify_protection_boundary")
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val older = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val unprotected = db.chain(scope).last().event.draft.auditId
        val head = db.append(db.draft(scope, 2), auditVerifyTime.plusSeconds(2)).event.draft.auditId
        val signer = db.keys.signers(scope).single()
        val latest = db.checkpoint(scope, 2, auditVerifyTime.plusSeconds(3), signer)
        assertEquals(head, latest.headAuditId)
        assertEquals(unprotected, db.verifier().verifyChain(tenant, older.sequence).unprotectedFromAuditId)

        db.save(scope, latest.copy(signature = "corrupted"))
        val badSignature = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID), badSignature.codes())
        assertEquals(unprotected, badSignature.unprotectedFromAuditId)

        db.execute("DELETE FROM blf_audit_checkpoint WHERE tenant_id = 'audit-records' AND sequence = 2")
        db.save(scope, signer.sign(latest.copy(headHash = "9".repeat(64))))
        val wrongHead = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.CHECKPOINT_HEAD_MISMATCH), wrongHead.codes())
        assertEquals(unprotected, wrongHead.unprotectedFromAuditId)

        db.execute("DELETE FROM blf_audit_checkpoint WHERE tenant_id = 'audit-records' AND sequence = 2")
        db.save(scope, latest)
        val validHead = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(VerificationResult.OK, validHead.result)
        assertEquals(null, validHead.unprotectedFromAuditId)

        db.execute(
            "UPDATE blf_audit SET correlation_id = 'changed-earlier-content' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 2",
        )
        val earlierDamage = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.HASH_MISMATCH), earlierDamage.codes())
        assertEquals(unprotected, earlierDamage.findings.single().auditId)
        assertEquals(null, earlierDamage.unprotectedFromAuditId)

        db.execute(
            "UPDATE blf_audit SET correlation_id = 'changed-head-content' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 3",
        )
        val headDamage = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(List(2) { FindingCode.HASH_MISMATCH }, headDamage.codes())
        assertEquals(listOf(unprotected, head), headDamage.findings.map { it.auditId })
        assertEquals(unprotected, headDamage.unprotectedFromAuditId)
    }

    @Test
    fun `gültig signierter Restore-Gap und regulär gekürzter Anfang bleiben prüfbar`() {
        val db = derived("audit_verify_restore")
        val installation = TransactionScope.Installation
        db.append(db.draft(installation, 1), auditVerifyTime)
        val removed = db.append(db.draft(installation, 2), auditVerifyTime)
        val head = db.append(db.draft(installation, 3), auditVerifyTime)
        val signer = FixtureSigner.create(installation, "restore", AuditKeyAlgorithm.ECDSA_P256)
        db.keys.set(installation, signer)
        val first = db.checkpoint(installation, 1, auditVerifyTime.plusSeconds(1), signer)
        db.save(installation, signer.sign(first.copy(
            headAuditId = removed.event.draft.auditId, headHash = removed.event.eventHash,
        )))
        val gap = AuditGap(2, 99, auditVerifyTime, auditVerifyTime.plusSeconds(10))
        val newest = db.checkpoint(installation, 100, auditVerifyTime.plusSeconds(11), signer, gap = gap)
        val retained = signer.sign(newest.copy(anchorHash = removed.event.eventHash))
        db.unit.execute(installation) { tx ->
            db.storage.remove(tx, installation, removed.event.draft.auditId)
            db.storage.saveCheckpoint(tx, installation, retained)
        }
        val report = db.verifier().verifyInstallationChain(99)
        assertEquals(head.event.draft.auditId, report.checkedFromAuditId)
        assertEquals(listOf(FindingCode.RESTORE_GAP), report.codes())
        assertEquals(gap.from to gap.to, report.findings.single().let { it.windowFrom to it.windowTo })

        db.execute("DELETE FROM blf_installation_audit_checkpoint WHERE sequence = 100")
        db.save(installation, signer.sign(retained.copy(headHash = "9".repeat(64))))
        val wrongHead = db.verifier().verifyInstallationChain(99)
        assertEquals(head.event.draft.auditId, wrongHead.checkedFromAuditId)
        assertEquals(head.event.draft.auditId, wrongHead.unprotectedFromAuditId)
        assertEquals(listOf(FindingCode.RESTORE_GAP, FindingCode.CHECKPOINT_HEAD_MISMATCH), wrongHead.codes())

        db.execute(
            "UPDATE blf_installation_audit_checkpoint SET signature = 'broken' WHERE sequence = 100",
        )
        val changed = db.verifier().verifyInstallationChain(99)
        assertTrue(FindingCode.CHECKPOINT_SEQUENCE_GAP in changed.codes())
        assertFalse(FindingCode.RESTORE_GAP in changed.codes())
    }

    @Test
    fun `PostgreSQL erhält Signaturzeit und große Sequenzen für beide Verfahren exakt`() {
        val db = derived("audit_verify_long_values")
        for (algorithm in AuditKeyAlgorithm.entries) {
            for ((index, sequence) in listOf(9_007_199_254_740_992L, 9_007_199_254_740_993L, Long.MAX_VALUE)
                .withIndex()
            ) {
                val tenantId = TenantId("audit-${algorithm.name}-$index")
                val testedScope = TransactionScope.Tenant(tenantId)
                db.tenant(tenantId, TenantState.ACTIVE)
                db.append(db.draft(testedScope, 1), auditVerifyTime)
                val signer = FixtureSigner.create(testedScope, "Prüfschlüssel-😀", algorithm)
                db.keys.set(testedScope, signer)
                val first = db.checkpoint(testedScope, sequence, auditVerifyTime.plusNanos(2), signer,
                    gap = AuditGap(1, sequence - 1, auditVerifyTime, auditVerifyTime.plusNanos(1)))
                db.save(testedScope, first)
                assertEquals(first, db.checkpoints(testedScope).single())
                assertEquals(listOf(FindingCode.RESTORE_GAP), db.verifier().verifyChain(tenantId, sequence).codes())
                if (index == 1) checkNextLargeGap(db, testedScope, first, signer)
            }
        }
    }

    private fun checkNextLargeGap(
        db: AuditVerifierPostgresFixture,
        testedScope: TransactionScope.Tenant,
        first: io.github.pt9912.openiam.blf.api.AuditCheckpoint,
        signer: FixtureSigner,
    ) {
        db.append(db.draft(testedScope, 2), auditVerifyTime.plusNanos(3))
        val next = first.sequence + 2
        val second = db.checkpoint(testedScope, next, auditVerifyTime.plusNanos(6), signer,
            gap = AuditGap(next - 1, next - 1, auditVerifyTime.plusNanos(4), auditVerifyTime.plusNanos(5)))
        db.save(testedScope, second)
        assertEquals(second, db.checkpoints(testedScope).last())
        assertEquals(List(2) { FindingCode.RESTORE_GAP }, db.verifier().verifyChain(testedScope.tenantId, next).codes())
    }

    @Test
    fun `Kompromittierter Prüfpunkt nennt das Fenster zwischen den unbetroffenen Prüfpunkten`() {
        val db = derived("audit_verify_compromise")
        db.tenant(tenant, TenantState.ACTIVE)
        val signer = FixtureSigner.create(scope, "prior", AuditKeyAlgorithm.ED25519)
        val parallel = FixtureSigner.create(scope, "parallel", AuditKeyAlgorithm.ED25519)
        val successor = FixtureSigner.create(scope, "new", AuditKeyAlgorithm.ECDSA_P256)
        val beforeCompromise = auditVerifyTime.plusSeconds(1).plusNanos(1)
        val compromise = auditVerifyTime.plusSeconds(2)
        val affected = auditVerifyTime.plusSeconds(3)
        val replacement = auditVerifyTime.plusSeconds(4)
        db.keys.set(scope, signer)
        db.append(db.draft(scope, 1), auditVerifyTime)
        db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        db.keys.set(scope, parallel, signer)
        db.appendCheckpoint(scope, beforeCompromise)
        db.appendCheckpoint(scope, compromise.plusNanos(1))
        db.keys.set(scope, signer, parallel)
        val atRisk = db.appendCheckpoint(scope, affected)
        db.keys.set(scope, successor, parallel, signer.compromised(compromise))
        db.appendCheckpoint(scope, replacement)
        val finding = db.verifier().verifyChain(tenant, null).findings.single()
        assertEquals(FindingCode.KEY_COMPROMISED_WINDOW, finding.code)
        assertEquals(FindingSeverity.NOTICE, finding.severity)
        assertEquals(atRisk.sequence, finding.sequence)
        assertEquals(beforeCompromise to replacement, finding.windowFrom to finding.windowTo)
    }

    @Test
    fun `beide gespeicherten Governance-Rohformen führen zu festen Projektionsbytes`() {
        val db = derived("audit_verify_governance")
        db.tenant(tenant, TenantState.ACTIVE)
        val fields = mapOf(
            "approvalRequired" to true, "approvalStages" to listOf(mapOf("approvals" to 1L, "kind" to "OWNERS")),
            "identityKinds" to listOf("PERSON"), "owners" to listOf(listOf("issuer", "owner")),
            "permissions" to emptyList<String>(),
        )
        val draft = db.draft(scope, 1).copy(action = "ROLE_CHANGE", governance = Governance("ACTIVATE", after = fields))
        db.append(draft, auditVerifyTime, archived = true)
        val cp = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tenant, cp.sequence).result)
        val stored = db.chain(scope).first().event
        assertTrue(stored.draft.governance!!.after!!.containsKey("permissions"))
        val expected = "7cc05a6aa4f223d0bcba786b439ca1cb0dfa378907edc51a5f1f39f577fdde1e"
        fun digest(): String {
            val event = db.chain(scope).first().event
            val projection = ChainedAuditWriter.content(event.draft, event.previousHash).getValue("governance")
            return Sha256.hex(CanonicalJson.bytes(projection))
        }
        assertEquals(expected, digest())
        // Die aus PostgreSQL gelesene Rohform trennt vorhandene leere Felder und fehlende Felder.
        db.execute(
            "UPDATE blf_audit SET governance = (governance::jsonb #- '{after,permissions}')::text " +
                "WHERE tenant_id = 'audit-records' AND sequence = 1",
        )
        assertFalse(db.chain(scope).first().event.draft.governance!!.after!!.containsKey("permissions"))
        assertEquals(expected, digest())
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tenant, cp.sequence).result)
    }

    @Test
    fun `Operator-JVM meldet 0 1 und 2 über PostgreSQL und reale konfigurierbare Prüf-Schlüssel`() {
        val db = derived("audit_verify_operator")
        db.tenant(tenant, TenantState.ACTIVE)
        val other = TenantId("audit-other")
        db.tenant(other, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val checkpoint = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val keyFile = work.resolve("operator-keys.tsv")
        val emptyScopes = "scope\tINSTALLATION\t-\t-\nscope\tTENANT\t${other.value}\t-\n"
        val tenantConfig = "scope\tTENANT\t${tenant.value}\t${checkpoint.sequence}\n"
        Files.writeString(keyFile, emptyScopes + tenantConfig + keyLine(db.keys.keys(scope).single()))
        val healthy = operator(db, keyFile)
        assertEquals(0, healthy.first, healthy.second)
        assertTrue(healthy.second.contains("\"scope\":\"installation\""))
        assertTrue(healthy.second.contains("\"tenantId\":\"audit-other\""))
        val shared = db.keys.keys(scope).single().copy(tenantId = other)
        val unpadded = keyLine(shared).split('\t').mapIndexed { index, field ->
            if (index == 5) field.trimEnd('=') else field
        }.joinToString("\t")
        Files.writeString(keyFile, emptyScopes + tenantConfig + keyLine(db.keys.keys(scope).single()) + unpadded)
        val duplicate = operator(db, keyFile)
        assertEquals(2, duplicate.first, duplicate.second)
        assertFalse(duplicate.second.contains("\"result\":\"OK\""))
        Files.writeString(keyFile, emptyScopes)
        val unavailable = operator(db, keyFile)
        assertEquals(2, unavailable.first, unavailable.second)
        assertTrue(unavailable.second.lineSequence().any {
            it.contains("\"tenantId\":\"audit-records\"") && it.contains("\"result\":\"NOT_EXECUTED\"")
        })
        val newestExpected = checkpoint.sequence + 1
        val newerScope = "scope\tTENANT\t${tenant.value}\t$newestExpected\n"
        Files.writeString(keyFile, emptyScopes + newerScope + keyLine(db.keys.keys(scope).single()))
        db.execute(
            "UPDATE blf_audit SET payload = '[\"synthetic-malformed-payload\"]' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 1",
        )
        val damaged = operator(db, keyFile)
        assertEquals(1, damaged.first, damaged.second)
        assertTrue(damaged.second.contains(
            "\"code\":\"CHECKPOINT_NEWEST_MISSING\",\"sequence\":$newestExpected,\"severity\":\"MANIPULATION\"",
        ))
        val findings = damaged.second.lineSequence().filter { it.contains("HASH_MISMATCH") }.toList()
        assertEquals(1, findings.size)
        assertTrue(findings.single().contains("\"tenantId\":\"audit-records\""))
        assertFalse(damaged.second.contains("synthetic-canary"))
        assertFalse(damaged.second.contains("synthetic-malformed-payload"))

        db.execute("ALTER TABLE blf_audit RENAME TO blf_audit_unreadable")
        val sqlFailure = operator(db, keyFile)
        assertEquals(2, sqlFailure.first, sqlFailure.second)
        assertTrue(sqlFailure.second.lineSequence().any {
            it.contains("\"tenantId\":\"audit-records\"") && it.contains("\"result\":\"NOT_EXECUTED\"")
        })
        assertFalse(sqlFailure.second.contains("HASH_MISMATCH"))
    }

    @Test
    fun `Operator-JVM meldet allein die Prüfpunktverspätung mit Fenster und Exit 0`() {
        val db = derived("audit_verify_operator_notice")
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val first = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(5))
        val next = db.appendCheckpoint(scope, first.signedAt.plus(Duration.ofHours(24)).plusNanos(1))
        val keyFile = work.resolve("operator-notice-keys.tsv")
        val scopes = "scope\tINSTALLATION\t-\t-\nscope\tTENANT\t${tenant.value}\t${next.sequence}\n"
        Files.writeString(keyFile, scopes + keyLine(db.keys.keys(scope).single()))

        val (exit, output) = operator(db, keyFile)
        assertEquals(0, exit, output)
        val reports = output.lineSequence().filter { it.isNotBlank() }.map { JsonReader.read(it) as Map<*, *> }.toList()
        assertEquals(listOf("tenant", "installation"), reports.map { it["scope"] })
        val (tenantReport, installationReport) = reports
        assertEquals(tenant.value, tenantReport["tenantId"])
        assertEquals("FINDINGS", tenantReport["result"])
        assertEquals(listOf(mapOf(
            "auditId" to next.headAuditId.toString(),
            "code" to "CHECKPOINT_OVERDUE",
            "sequence" to next.sequence,
            "severity" to "NOTICE",
            "windowFrom" to first.signedAt.toString(),
            "windowTo" to next.signedAt.toString(),
        )), tenantReport["findings"])
        assertEquals("OK", installationReport["result"])
        assertEquals(emptyList<Any>(), installationReport["findings"])
    }

    private fun keyLine(key: io.github.pt9912.openiam.blf.api.AuditSigningKey): String =
        listOf(
            "key", "TENANT", checkNotNull(key.tenantId).value, key.keyId, key.algorithm.name,
            Base64.getEncoder().encodeToString(key.publicKey.encoded), key.validFrom.toString(), "-", "-", "-",
        ).joinToString("\t", postfix = "\n")

    private fun operator(db: AuditVerifierPostgresFixture, file: Path): Pair<Int, String> {
        val javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val classpath = checkNotNull(System.getProperty("openiam.audit.verify.classpath"))
        val output = Files.createTempFile(work, "operator", ".log")
        val process = ProcessBuilder(
            javaBin, "-cp", classpath, "io.github.pt9912.openiam.referenzanwendung.AuditChainVerification",
        ).redirectErrorStream(true).redirectOutput(output.toFile()).apply {
            environment()["OPENIAM_AUDIT_VERIFY_JDBC_URL"] = db.url
            environment()["OPENIAM_AUDIT_VERIFY_INSTALLATION_ID"] = AUDIT_VERIFY_INSTALLATION
            environment()["OPENIAM_AUDIT_VERIFY_KEYS"] = file.toString()
            environment()["OPENIAM_AUDIT_VERIFY_SIGNING_INTERVAL"] = Duration.ofHours(24).toString()
        }.start()
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            error("Die Operator-JVM antwortet nicht")
        }
        return process.exitValue() to Files.readString(output)
    }

    private fun ChainVerification.codes(): List<FindingCode> = findings.map { it.code }

    private fun derived(database: String): AuditVerifierPostgresFixture {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        return AuditVerifierPostgresFixture(installDerivedSchema(database, schema, work))
    }

    private companion object {
        val tenant = TenantId("audit-records")
        val scope = TransactionScope.Tenant(tenant)
    }
}
