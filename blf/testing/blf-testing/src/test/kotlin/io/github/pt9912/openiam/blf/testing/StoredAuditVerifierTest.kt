package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Befunde von `StoredAuditVerifier` über der Kette im Speicher ([AuditPruefBestand]).
 * Beschädigte Glieder und Prüfpunkte markiert dort eine Lesesicht; der Bestand bleibt dabei unverändert.
 */
class StoredAuditVerifierTest {
    /**
     * Vertragsfälle `AVR-SC-01` bis `AVR-SC-04` gegen `StoredAuditVerifier` über
     * [AuditPruefBestand]: Geltungsräume und Prüfbereich, Kopfversatz, fehlender jüngster Prüfpunkt bei bekannter
     * Sequenz, `CHECKPOINT_OVERDUE` als `NOTICE` und Nichtausführung ohne geladenen Schlüsselbestand.
     *
     * @spec SPEC-222 Nr. 4
     * @spec SPEC-482 Nr. 9
     * @spec SPEC-222 Nr. 4 i) Kette ohne Mandantensatz
     */
    @Test
    fun `Prüfoperation besteht die Vertragsfälle der Betreiberprüfung über der Kette im Speicher`() {
        val report = AuditVerifierContract.run("memory-chain-stored-audit-verifier") {
            val db = AuditPruefBestand()
            AuditVerifierSubject(db.verifier(), db)
        }
        report.assertPassed()
        assertEquals(setOf("AVR-SC-01", "AVR-SC-02", "AVR-SC-03", "AVR-SC-04"), report.cases.map { it.fixtureId }.toSet())
    }

    /**
     * Über mehr als eine Seite bis zum Kopf; Inhalt, Struktur und Verkettung je Glied.
     *
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-222 Nr. 4 e)
     */
    @Test
    fun `Seiten über hundert Glieder, geänderte und beschädigte Zeile und gelöschtes Glied ergeben OK, HASH_MISMATCH und CHAIN_BROKEN`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        (1L..103L).forEach { db.append(db.draft(scope, it), pruefZeit, archived = it == 100L) }
        val cp = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val expectedEnd = db.chain(scope).last().event.draft.auditId
        var pages = 0
        val counted = object : AuditChainStore by db.store {
            override fun verificationRecords(
                tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
            ): List<AuditVerificationRecord> = db.store.verificationRecords(tx, scope, after, limit).also { pages++ }
        }
        val report = db.verifier(counted).verifyChain(tenant, cp.sequence)
        assertTrue(pages > 1)
        assertEquals(VerificationResult.OK, report.result)
        assertEquals(UUID(0, 1), report.checkedFromAuditId)
        assertEquals(expectedEnd, report.checkedToAuditId)

        db.change(scope, UUID(0, 100)) { it.copy(correlationId = "changed") }
        assertEquals(listOf(FindingCode.HASH_MISMATCH), db.verifier().verifyChain(tenant, cp.sequence).codes())

        db.change(scope, UUID(0, 100)) { it.copy(correlationId = "synthetic-canary-100") }
        db.damageRecord(UUID(0, 100))
        val malformed = db.verifier().verifyChain(tenant, cp.sequence)
        assertEquals(VerificationResult.FINDINGS, malformed.result)
        assertEquals(listOf(FindingCode.HASH_MISMATCH), malformed.codes())
        assertEquals(UUID(0, 100), malformed.findings.single().auditId)
        assertEquals(expectedEnd, malformed.checkedToAuditId)

        db.delete(scope, UUID(0, 100))
        assertEquals(listOf(FindingCode.CHAIN_BROKEN), db.verifier().verifyChain(tenant, cp.sequence).codes())
    }

    /**
     * Die Prüfung sperrt und legt keinen Kopf an.
     *
     * @spec SPEC-222 Nr. 4 g)
     * @spec SPEC-482 Nr. 7
     */
    @Test
    fun `leere Ketten sind OK ohne Kopf-Anlage, ein unbekannter Mandant ist TENANT_UNKNOWN und vor der Initialisierung NOT_INITIALIZED`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val withoutLock = object : AuditChainStore by db.store {
            override fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead =
                throw AssertionError("Die Prüfung sperrt oder legt einen Kettenkopf an")
        }
        val verifier = db.verifier(withoutLock)
        assertEquals(ChainVerification(tenant, VerificationResult.OK), verifier.verifyChain(tenant, null))
        assertEquals(ChainVerification(null, VerificationResult.OK), verifier.verifyInstallationChain(null))
        assertEquals(0, db.heads())
        val unknown = assertThrows(BlfException::class.java) { db.verifier().verifyChain(TenantId("unknown"), null) }
        assertEquals(ErrorCode.TENANT_UNKNOWN, unknown.code)
        val notInitialized = assertThrows(BlfException::class.java) {
            db.verifier(initialized = false).verifyChain(tenant, null)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, notInitialized.code)
    }

    /**
     * @spec SPEC-222 Nr. 4 g)
     * @spec SPEC-222 Nr. 4 h)
     */
    @Test
    fun `geladener leerer Schlüsselbestand eigener Scope und Nichtausführung sind unterscheidbar`() {
        val db = AuditPruefBestand(AuditDefect.KEYS_IGNORE_SCOPE)
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        val checkpoint = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val foreign = TenantId("foreign-tenant")
        db.introduce(TransactionScope.Tenant(foreign), checkpoint.keyId, AuditKeyAlgorithm.ED25519)
        db.keys.hidden += tenant to checkpoint.keyId
        assertEquals(listOf(foreign), db.keys.keys(scope).map { it.tenantId })
        assertEquals(listOf(FindingCode.CHECKPOINT_KEY_UNKNOWN), db.verifier().verifyChain(tenant, null).codes())
        db.keys.hidden -= tenant to checkpoint.keyId
        db.introduce(scope, checkpoint.keyId, AuditKeyAlgorithm.ED25519)
        assertEquals(listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID), db.verifier().verifyChain(tenant, null).codes())
        db.keys.hidden += listOf(tenant to checkpoint.keyId, foreign to checkpoint.keyId)
        assertEquals(emptyList<Any>(), db.keys.keys(scope))
        assertEquals(listOf(FindingCode.CHECKPOINT_KEY_UNKNOWN), db.verifier().verifyChain(tenant, null).codes())
        db.keys.missing += scope
        val unavailable = ChainVerification(tenant, VerificationResult.NOT_EXECUTED)
        assertEquals(unavailable, db.verifier().verifyChain(tenant, null))
        db.keys.missing -= scope
        db.setReadable(scope, false)
        assertEquals(unavailable, db.verifier().verifyChain(tenant, null))
    }

    /**
     * Ein strukturell beschädigter Prüfpunkt an seiner Sequenz.
     *
     * @spec SPEC-222 Nr. 4 e)
     * @spec SPEC-222 Nr. 4 f)
     * @spec SPEC-222 Nr. 5 d)
     */
    @Test
    fun `ein beschädigtes Gap bleibt als Manipulation seiner Sequenz sichtbar`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val signer = db.signer(scope)
        val signed = db.checkpoint(scope, 3, pruefZeit.plusSeconds(3), signer,
            gap = AuditGap(2, 2, pruefZeit, pruefZeit.plusSeconds(2)))
        db.save(scope, signed)
        assertEquals(listOf(FindingCode.RESTORE_GAP), db.verifier().verifyChain(tenant, 3).codes())

        db.damageCheckpoint(3)
        val malformed = db.verifier().verifyChain(tenant, 3)
        assertEquals(VerificationResult.FINDINGS, malformed.result)
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID, FindingCode.CHECKPOINT_SEQUENCE_GAP),
            malformed.codes(),
        )
        assertEquals(listOf(3L, 3L), malformed.findings.map { it.sequence })
        assertTrue(malformed.findings.all { it.auditId == null && it.severity == FindingSeverity.MANIPULATION })
    }

    /**
     * Das Fenster beginnt nach dem jüngsten gültigen Prüfpunkt an seiner Position.
     *
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-222 Nr. 4 c)
     */
    @Test
    fun `ein jüngerer falscher Prüfpunkt schließt das nach dem gültigen Prüfpunkt offene Fenster nicht`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        val older = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val unprotected = db.chain(scope).last().event.draft.auditId
        val head = db.append(db.draft(scope, 2), pruefZeit.plusSeconds(2)).event.draft.auditId
        val signer = db.signer(scope)
        val latest = db.checkpoint(scope, 2, pruefZeit.plusSeconds(3), signer)
        assertEquals(head, latest.headAuditId)
        assertEquals(unprotected, db.verifier().verifyChain(tenant, older.sequence).unprotectedFromAuditId)

        db.save(scope, latest.copy(signature = "corrupted"))
        val badSignature = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID), badSignature.codes())
        assertEquals(unprotected, badSignature.unprotectedFromAuditId)

        db.replaceCheckpoints(scope) { all -> all.filter { it.sequence != 2L } }
        db.save(scope, signer.sign(latest.copy(headHash = "9".repeat(64))))
        val wrongHead = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.CHECKPOINT_HEAD_MISMATCH), wrongHead.codes())
        assertEquals(unprotected, wrongHead.unprotectedFromAuditId)

        db.replaceCheckpoints(scope) { all -> all.filter { it.sequence != 2L } }
        db.save(scope, latest)
        val validHead = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(VerificationResult.OK, validHead.result)
        assertEquals(null, validHead.unprotectedFromAuditId)

        db.change(scope, unprotected) { it.copy(correlationId = "changed-earlier-content") }
        val earlierDamage = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(listOf(FindingCode.HASH_MISMATCH), earlierDamage.codes())
        assertEquals(unprotected, earlierDamage.findings.single().auditId)
        assertEquals(null, earlierDamage.unprotectedFromAuditId)

        db.change(scope, head) { it.copy(correlationId = "changed-head-content") }
        val headDamage = db.verifier().verifyChain(tenant, latest.sequence)
        assertEquals(List(2) { FindingCode.HASH_MISMATCH }, headDamage.codes())
        assertEquals(listOf(unprotected, head), headDamage.findings.map { it.auditId })
        assertEquals(unprotected, headDamage.unprotectedFromAuditId)
    }

    /**
     * Restore-Lücke nach regulär gekürztem Anfang der Installationskette.
     *
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-222 Nr. 5 d)
     * @spec SPEC-222 Nr. 6
     */
    @Test
    fun `gültig signierter Restore-Gap und regulär gekürzter Anfang bleiben prüfbar`() {
        val db = AuditPruefBestand()
        val installation = TransactionScope.Installation
        db.append(db.draft(installation, 1), pruefZeit)
        val removed = db.append(db.draft(installation, 2), pruefZeit)
        val head = db.append(db.draft(installation, 3), pruefZeit)
        val signer = db.introduce(installation, "restore", AuditKeyAlgorithm.ECDSA_P256)
        val first = db.checkpoint(installation, 1, pruefZeit.plusSeconds(1), signer)
        db.save(installation, signer.sign(first.copy(
            headAuditId = removed.event.draft.auditId, headHash = removed.event.eventHash,
        )))
        val gap = AuditGap(2, 99, pruefZeit, pruefZeit.plusSeconds(10))
        val newest = db.checkpoint(installation, 100, pruefZeit.plusSeconds(11), signer, gap = gap)
        val retained = signer.sign(newest.copy(anchorHash = removed.event.eventHash))
        db.unit.execute(installation) { tx ->
            db.chainStore.remove(tx, installation, removed.event.draft.auditId)
            db.chainStore.saveCheckpoint(tx, installation, retained)
        }
        val report = db.verifier().verifyInstallationChain(99)
        assertEquals(head.event.draft.auditId, report.checkedFromAuditId)
        assertEquals(listOf(FindingCode.RESTORE_GAP), report.codes())
        assertEquals(gap.from to gap.to, report.findings.single().let { it.windowFrom to it.windowTo })

        db.replaceCheckpoints(installation) { all -> all.filter { it.sequence != 100L } }
        db.save(installation, signer.sign(retained.copy(headHash = "9".repeat(64))))
        val wrongHead = db.verifier().verifyInstallationChain(99)
        assertEquals(head.event.draft.auditId, wrongHead.checkedFromAuditId)
        assertEquals(head.event.draft.auditId, wrongHead.unprotectedFromAuditId)
        assertEquals(listOf(FindingCode.RESTORE_GAP, FindingCode.CHECKPOINT_HEAD_MISMATCH), wrongHead.codes())

        db.replaceCheckpoints(installation) { all ->
            all.map { if (it.sequence == 100L) it.copy(signature = "broken") else it }
        }
        val changed = db.verifier().verifyInstallationChain(99)
        assertTrue(FindingCode.CHECKPOINT_SEQUENCE_GAP in changed.codes())
        assertFalse(FindingCode.RESTORE_GAP in changed.codes())
    }

    /**
     * Sequenzen ab 2^53 und Signaturzeit in Nanosekunden, je Verfahren nach Nr. 6.
     *
     * @spec SPEC-222 Nr. 5 d)
     * @spec SPEC-222 Nr. 6
     */
    @Test
    fun `große Sequenzen und Signaturzeit in Nanosekunden ergeben für beide Verfahren je ausgewiesener Lücke RESTORE_GAP`() {
        val db = AuditPruefBestand()
        for (algorithm in AuditKeyAlgorithm.entries) {
            for ((index, sequence) in listOf(9_007_199_254_740_992L, 9_007_199_254_740_993L, Long.MAX_VALUE)
                .withIndex()
            ) {
                val tenantId = TenantId("audit-${algorithm.name}-$index")
                val tested = TransactionScope.Tenant(tenantId)
                db.tenant(tenantId, TenantState.ACTIVE)
                db.append(db.draft(tested, 1), pruefZeit)
                val signer = db.introduce(tested, "Prüfschlüssel-😀", algorithm)
                val first = db.checkpoint(tested, sequence, pruefZeit.plusNanos(2), signer,
                    gap = AuditGap(1, sequence - 1, pruefZeit, pruefZeit.plusNanos(1)))
                db.save(tested, first)
                assertEquals(listOf(FindingCode.RESTORE_GAP), db.verifier().verifyChain(tenantId, sequence).codes())
                if (index == 1) {
                    db.append(db.draft(tested, 2), pruefZeit.plusNanos(3))
                    val next = first.sequence + 2
                    val second = db.checkpoint(tested, next, pruefZeit.plusNanos(6), signer,
                        gap = AuditGap(next - 1, next - 1, pruefZeit.plusNanos(4), pruefZeit.plusNanos(5)))
                    db.save(tested, second)
                    assertEquals(
                        List(2) { FindingCode.RESTORE_GAP }, db.verifier().verifyChain(tenantId, next).codes(),
                    )
                }
            }
        }
    }

    /**
     * Fenster zwischen dem letzten unbetroffenen Prüfpunkt und seinem Ersatz.
     *
     * @spec SPEC-222 Nr. 4 f)
     * @spec SPEC-222 Nr. 6
     */
    @Test
    fun `Kompromittierter Prüfpunkt nennt das Fenster zwischen den unbetroffenen Prüfpunkten`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val signer = db.introduce(scope, "prior", AuditKeyAlgorithm.ED25519)
        val parallel = db.introduce(scope, "parallel", AuditKeyAlgorithm.ED25519)
        val successor = db.introduce(scope, "new", AuditKeyAlgorithm.ECDSA_P256)
        val beforeCompromise = pruefZeit.plusSeconds(1).plusNanos(1)
        val compromise = pruefZeit.plusSeconds(2)
        val affected = pruefZeit.plusSeconds(3)
        val replacement = pruefZeit.plusSeconds(4)
        db.signWith(scope, signer)
        db.append(db.draft(scope, 1), pruefZeit)
        db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        db.signWith(scope, parallel)
        db.appendCheckpoint(scope, beforeCompromise)
        db.appendCheckpoint(scope, compromise.plusNanos(1))
        db.signWith(scope, signer)
        val atRisk = db.appendCheckpoint(scope, affected)
        db.signWith(scope, successor)
        db.custody.compromise(scope, signer.keyId, compromise)
        db.appendCheckpoint(scope, replacement)
        val finding = db.verifier().verifyChain(tenant, null).findings.single()
        assertEquals(FindingCode.KEY_COMPROMISED_WINDOW, finding.code)
        assertEquals(FindingSeverity.NOTICE, finding.severity)
        assertEquals(atRisk.sequence, finding.sequence)
        assertEquals(beforeCompromise to replacement, finding.windowFrom to finding.windowTo)
    }

    /**
     * Ein leeres und ein fehlendes Feld der Governance ergeben dieselben Projektionsbytes.
     *
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-314 Nr. 4 c)
     */
    @Test
    fun `beide gespeicherten Governance-Rohformen führen zu festen Projektionsbytes`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val fields = mapOf(
            "approvalRequired" to true, "approvalStages" to listOf(mapOf("approvals" to 1L, "kind" to "OWNERS")),
            "identityKinds" to listOf("PERSON"), "owners" to listOf(listOf("issuer", "owner")),
            "permissions" to emptyList<String>(),
        )
        val draft = db.draft(scope, 1).copy(action = "ROLE_CHANGE", governance = Governance("ACTIVATE", after = fields))
        db.append(draft, pruefZeit, archived = true)
        val cp = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tenant, cp.sequence).result)
        assertTrue(checkNotNull(db.chain(scope).first().event.draft.governance?.after).containsKey("permissions"))
        val expected = "7cc05a6aa4f223d0bcba786b439ca1cb0dfa378907edc51a5f1f39f577fdde1e"
        fun digest(): String {
            val event = db.chain(scope).first().event
            val projection = ChainedAuditWriter.content(event.draft, event.previousHash).getValue("governance")
            return Sha256.hex(CanonicalJson.bytes(projection))
        }
        assertEquals(expected, digest())
        db.change(scope, UUID(0, 1)) { stored ->
            val governance = checkNotNull(stored.governance)
            stored.copy(governance = governance.copy(after = checkNotNull(governance.after) - "permissions"))
        }
        assertFalse(checkNotNull(db.chain(scope).first().event.draft.governance?.after).containsKey("permissions"))
        assertEquals(expected, digest())
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tenant, cp.sequence).result)
    }

    /** @spec SPEC-222 Nr. 4 i) Die Installation meldet jede ungültige Kennung einzeln ohne Rohtext. */
    @Test
    fun `Befunde ohne gültige Kennung bleiben getrennt und folgen den Befunden der Kette`() {
        val db = AuditPruefBestand()
        val probe = object : AuditChainStore by db.store {
            override fun chainTenantIds(tx: Transaction) = listOf("invalid one", "invalid two", tenant.value)
        }
        val result = db.verifier(probe).verifyInstallationChain(1L)
        assertEquals(listOf(FindingCode.CHECKPOINT_NEWEST_MISSING) +
            List(3) { FindingCode.TENANT_RECORD_MISSING }, result.codes())
        assertEquals(listOf(null, null, null, tenant), result.findings.map { it.tenantId })
    }

    /** @spec SPEC-222 Nr. 4 i) Ein Lesefehler verwirft auch die schon ermittelten Kettenbefunde. */
    @Test
    fun `Beschädigte Mandantensätze beenden allein die Installationsprüfung ohne Befunde`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val failures = listOf(
            TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
            IllegalArgumentException("ungültige Kennung"),
            IllegalStateException("Rohtext"),
        )
        for (failure in failures) {
            val registry = object : TenantRegistry by db.tenants {
                override fun list(tx: Transaction, state: TenantState?): List<Tenant> = throw failure
            }
            val verifier = db.verifier(registry = registry)
            assertEquals(ChainVerification(null, VerificationResult.NOT_EXECUTED), verifier.verifyInstallationChain(1))
            assertEquals(VerificationResult.OK, verifier.verifyChain(tenant, null).result)
        }
    }

    /** @spec SPEC-222 Nr. 4 i) Der Kopf allein genügt bei leerem Register für einen Befund. */
    @Test
    fun `ein verbliebener Kopf bei leerer Mandantenliste ergibt einen Befund`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val event = db.append(db.draft(scope, 1), pruefZeit)
        val verifier = db.verifier()
        assertEquals(VerificationResult.OK, verifier.verifyInstallationChain(null).result)
        db.unit.execute(scope) { tx ->
            db.chainStore.archive(tx, scope, event.event.draft.auditId)
            db.chainStore.remove(tx, scope, event.event.draft.auditId)
        }
        val empty = object : TenantRegistry by db.tenants {
            override fun list(tx: Transaction, state: TenantState?) = emptyList<Tenant>()
        }
        val report = db.verifier(registry = empty).verifyInstallationChain(null)
        assertEquals(listOf(FindingCode.TENANT_RECORD_MISSING), report.codes())
        assertEquals(tenant, report.findings.single().tenantId)
    }

    /** @spec SPEC-222 Nr. 4 i) Ein Prüfpunkt trägt die Zuordnung auch ohne Ereignisse und Kopf. */
    @Test
    fun `ein einzelner Prüfpunkt ohne Mandantensatz ergibt einen Befund`() {
        val db = AuditPruefBestand()
        db.append(db.draft(scope, 1), pruefZeit)
        val checkpoint = db.checkpoint(scope, 1, pruefZeit.plusSeconds(1), db.signer(scope))
        val isolated = AuditPruefBestand()
        isolated.save(scope, checkpoint)
        val report = isolated.verifier().verifyInstallationChain(null)
        assertEquals(listOf(FindingCode.TENANT_RECORD_MISSING), report.codes())
        assertEquals(tenant, report.findings.single().tenantId)
    }

    /** @spec SPEC-222 Nr. 4 i) Die Zuordnung gilt in jedem Zustand des Mandanten. */
    @Test
    fun `geführte Mandanten mit und ohne Kette bleiben in der Installationsprüfung befundfrei`() {
        val db = AuditPruefBestand()
        TenantState.entries.forEachIndexed { index, state ->
            val owner = TenantId("known-$index")
            db.tenant(owner, state)
            db.append(db.draft(TransactionScope.Tenant(owner), index + 1L), pruefZeit)
        }
        db.tenant(tenant, TenantState.DELETED)
        db.unit.execute(scope) { tx -> db.chainStore.lockHead(tx, scope) }
        assertEquals(VerificationResult.OK, db.verifier().verifyInstallationChain(null).result)
    }

    private fun ChainVerification.codes(): List<FindingCode> = findings.map { it.code }

    private companion object {
        val tenant = TenantId("audit-records")
        val scope = TransactionScope.Tenant(tenant)
    }
}
