package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import java.security.interfaces.ECPublicKey
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Grenzen und Rangfolge der Prüfoperation von `StoredAuditVerifier` (`SPEC-222` Nr. 2 bis 6, `SPEC-193`) über der Kette
 * im Speicher ([AuditPruefBestand]). Legt die Stelle das Ergebnis nicht wörtlich fest, nennt das KDoc des Falls die
 * Lesart, auf der seine Erwartung steht.
 */
class AuditPruefoperationTest {
    /**
     * `SPEC-193`: das Intervall ist bis höchstens 24 h konfigurierbar, ein größerer Wert ist
     * `AUDIT_CONFIGURATION_INVALID`. Lesart: Die Konfigurationsprüfung der Prüfoperation ist die Konstruktion.
     */
    @Test
    fun `ein Signaturintervall von genau 24 h gilt, eine Nanosekunde darüber ist AUDIT_CONFIGURATION_INVALID`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val atLimit = db.verifier(signingInterval = Duration.ofHours(24))
        assertEquals(VerificationResult.OK, atLimit.verifyChain(tenant, null).result)
        val above = assertThrows(BlfException::class.java) {
            db.verifier(signingInterval = Duration.ofHours(24).plusNanos(1))
        }
        assertEquals(ErrorCode.AUDIT_CONFIGURATION_INVALID, above.code)
    }

    /**
     * `SPEC-222` Nr. 3, Nr. 4 f) und g): Ein Abstand zweier Prüfpunkte gleich dem konfigurierten Intervall ist kein
     * Befund; eine Nanosekunde darüber ergibt `FINDINGS` mit genau `CHECKPOINT_OVERDUE` als `NOTICE`. Nr. 4 b): Für
     * einen Mandanten in `DELETED`, dessen Löschung nach beiden Prüfpunkten liegt, gilt dasselbe.
     */
    @Test
    fun `Abstand gleich dem Intervall ist OK, eine Nanosekunde darüber CHECKPOINT_OVERDUE, aktiv und gelöscht`() {
        val interval = Duration.ofHours(1)
        val db = AuditPruefBestand()
        val start = pruefZeit.minus(Duration.ofHours(3))
        for (state in listOf(TenantState.ACTIVE, TenantState.DELETED)) {
            for ((distance, expected) in listOf(
                interval to emptyList(),
                interval.plusNanos(1) to listOf(FindingCode.CHECKPOINT_OVERDUE to FindingSeverity.NOTICE),
            )) {
                val id = TenantId("overdue-${state.name}-${distance.toNanos()}")
                val tested = TransactionScope.Tenant(id)
                db.tenant(id, state, since = pruefZeit)
                db.append(db.draft(tested, 1, start), start)
                val first = db.appendCheckpoint(tested, start.plusSeconds(1))
                val second = db.appendCheckpoint(tested, first.signedAt.plus(distance))
                assertTrue(second.signedAt < pruefZeit)
                val report = db.verifier(signingInterval = interval).verifyChain(id, second.sequence)
                assertEquals(expected, report.findings.map { it.code to it.severity }, "$state, $distance")
                val result = if (expected.isEmpty()) VerificationResult.OK else VerificationResult.FINDINGS
                assertEquals(result, report.result, "$state, $distance")
            }
        }
    }

    /**
     * `SPEC-222` Nr. 4 e): Eine `lastKnownSequence` gleich der jüngsten vorhandenen `sequence` ist kein Befund; eine
     * größere ohne Ausweis nach Nr. 5 ergibt genau `CHECKPOINT_NEWEST_MISSING` als `MANIPULATION`.
     */
    @Test
    fun `bekannte Sequenz gleich der jüngsten ist OK, eine darüber CHECKPOINT_NEWEST_MISSING`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        val newest = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val equal = db.verifier().verifyChain(tenant, newest.sequence)
        assertEquals(VerificationResult.OK, equal.result)
        assertEquals(emptyList<FindingCode>(), equal.codes())
        val above = db.verifier().verifyChain(tenant, newest.sequence + 1)
        assertEquals(VerificationResult.FINDINGS, above.result)
        assertEquals(
            listOf(FindingCode.CHECKPOINT_NEWEST_MISSING to FindingSeverity.MANIPULATION),
            above.findings.map { it.code to it.severity },
        )
    }

    /**
     * `SPEC-222` Nr. 4 b) und e), Lesart: Ein Kettenkopf, der ein anderes als das letzte vorhandene Glied nennt oder
     * für es einen anderen Hash, ist eine Entfernung oder Einfügung am Ende der Kette und ergibt genau `CHAIN_BROKEN`.
     */
    @Test
    fun `Kettenkopf mit abweichender auditId oder abweichendem Hash ergibt CHAIN_BROKEN`() {
        val db = AuditPruefBestand()
        val removed = TenantId("head-removed")
        val replaced = TenantId("head-replaced")
        val renamed = TenantId("head-renamed")
        for (id in listOf(removed, replaced, renamed)) {
            db.tenant(id, TenantState.ACTIVE)
            val tested = TransactionScope.Tenant(id)
            db.append(db.draft(tested, 1), pruefZeit)
            db.append(db.draft(tested, 2), pruefZeit)
            assertEquals(VerificationResult.OK, db.verifier().verifyChain(id, null).result)
        }
        db.delete(TransactionScope.Tenant(removed), UUID(0, 2))
        assertEquals(listOf(FindingCode.CHAIN_BROKEN), db.verifier().verifyChain(removed, null).codes())
        val replacedScope = TransactionScope.Tenant(replaced)
        val last = db.chain(replacedScope).last().event
        db.setHead(replacedScope, AuditHead(last.draft.auditId, "0".repeat(64)))
        assertNotEquals("0".repeat(64), last.eventHash)
        assertEquals(listOf(FindingCode.CHAIN_BROKEN), db.verifier().verifyChain(replaced, null).codes())
        val renamedScope = TransactionScope.Tenant(renamed)
        val renamedLast = db.chain(renamedScope).last().event
        db.setHead(renamedScope, AuditHead(UUID(7, 7), renamedLast.eventHash))
        assertNotEquals(UUID(7, 7), renamedLast.draft.auditId)
        assertEquals(listOf(FindingCode.CHAIN_BROKEN), db.verifier().verifyChain(renamed, null).codes())
    }

    /**
     * `SPEC-222` Nr. 4 b): Jeder Prüfpunkt mit vorhandenem Kopf wird gegen seine Position geprüft. Lesart: Ein
     * Prüfpunkt, dessen Kopf vor dem des älteren geschützten liegt, ergibt `CHECKPOINT_HEAD_MISMATCH`, der einzige Code
     * der Kopfprüfung in der geschlossenen Menge (Nr. 4 d)), und die Stelle des Befunds (Nr. 4 e)) ist seine
     * `sequence`.
     */
    @Test
    fun `ein Prüfpunkt vor der Position des älteren ist CHECKPOINT_HEAD_MISMATCH an seiner Sequenz`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        val first = db.append(db.draft(scope, 1), pruefZeit).event
        db.append(db.draft(scope, 2), pruefZeit)
        db.append(db.draft(scope, 3), pruefZeit)
        val signer = db.signer(scope)
        db.save(scope, db.checkpoint(scope, 1, pruefZeit.plusSeconds(1), signer))
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tenant, 1).result)
        val earlier = AuditHead(first.draft.auditId, first.eventHash)
        db.save(scope, db.checkpoint(scope, 2, pruefZeit.plusSeconds(2), signer, head = earlier))
        val report = db.verifier().verifyChain(tenant, 2)
        assertEquals(listOf(FindingCode.CHECKPOINT_HEAD_MISMATCH to 2L), report.findings.map { it.code to it.sequence })
    }

    /**
     * `SPEC-222` Nr. 2 c): Beim Prüfen eines lesbaren Prüfpunkts mit einer unzulässigen Zeichenkette lautet der Befund
     * `CHECKPOINT_SIGNATURE_INVALID`; hier eine `keyId` mit einzelnem Surrogat. Lesart: Unzulässig sind auch
     * `anchorHash` und `headHash` außerhalb von 64 Hexziffern in Kleinbuchstaben, die derselbe Absatz festlegt; die
     * Stelle des Befunds (Nr. 4 e)) ist seine `sequence`.
     */
    @Test
    fun `unzulässige keyId, anchorHash und headHash ergeben CHECKPOINT_SIGNATURE_INVALID an der Sequenz`() {
        val db = AuditPruefBestand()
        val surrogate = prepared(db, "form-key")
        val surrogateSigner = db.introduce(surrogate, "Schlüssel-\uD800", AuditKeyAlgorithm.ED25519)
        db.save(surrogate, db.checkpoint(surrogate, 1, pruefZeit.plusSeconds(1), surrogateSigner))
        assertEquals(listOf(SIGNATURE_INVALID_AT_1), db.verifier().verifyChain(surrogate.tenantId, 1).pairs())

        val anchor = prepared(db, "form-anchor")
        val anchorSigner = db.signer(anchor)
        val anchored = db.checkpoint(anchor, 1, pruefZeit.plusSeconds(1), anchorSigner)
        assertNotEquals(anchored.anchorHash, anchored.anchorHash.uppercase())
        db.save(anchor, anchorSigner.sign(anchored.copy(anchorHash = anchored.anchorHash.uppercase())))
        assertEquals(listOf(SIGNATURE_INVALID_AT_1), db.verifier().verifyChain(anchor.tenantId, 1).pairs())

        val head = prepared(db, "form-head")
        val headSigner = db.signer(head)
        val headed = db.checkpoint(head, 1, pruefZeit.plusSeconds(1), headSigner)
        assertNotEquals(headed.headHash, headed.headHash.uppercase())
        db.save(head, headSigner.sign(headed.copy(headHash = headed.headHash.uppercase())))
        assertTrue(SIGNATURE_INVALID_AT_1 in db.verifier().verifyChain(head.tenantId, 1).pairs())
    }

    /**
     * `SPEC-222` Nr. 6 a) mit `SPEC-207`: `ECDSA_P256` ist ECDSA auf P-256. Ein Schlüssel dieses Verfahrens, dessen
     * Schlüsselpaar auf P-384 liegt, verifiziert keinen Prüfpunkt, auch nicht den mit seinem privaten Schlüssel
     * signierten: `CHECKPOINT_SIGNATURE_INVALID`. Derselbe Aufbau auf P-256 ist `OK`. Das Paar auf P-384 liefert das
     * gebundene Double mit `KEY_INSTALLATION_WRONG_CURVE` für den Installationsschlüssel `inst-ec`.
     */
    @Test
    fun `ein ECDSA_P256-Schlüssel auf P-384 verifiziert nicht, auf P-256 schon`() {
        val installation = TransactionScope.Installation
        for ((defect, expected) in listOf(
            null to Pair(256, emptyList()),
            AuditDefect.KEY_INSTALLATION_WRONG_CURVE to Pair(384, listOf(SIGNATURE_INVALID_AT_1)),
        )) {
            val db = AuditPruefBestand(defect)
            db.append(db.draft(installation, 1), pruefZeit)
            val signer = db.introduce(installation, "inst-ec", AuditKeyAlgorithm.ECDSA_P256)
            val key = db.keys.keys(installation).single()
            assertEquals(AuditKeyAlgorithm.ECDSA_P256, key.algorithm)
            assertEquals(expected.first, (key.publicKey as ECPublicKey).params.curve.field.fieldSize)
            db.save(installation, db.checkpoint(installation, 1, pruefZeit.plusSeconds(1), signer))
            assertEquals(expected.second, db.verifier().verifyInstallationChain(1).pairs(), "$defect")
        }
    }

    /**
     * `SPEC-222` Nr. 2 c) und Nr. 4 h) mit LH-FA-36: Ein Prüfpunkt mit `tenantId` eines anderen Mandanten in der Kette
     * von A, signiert mit dem Schlüssel von A, ist genau ein Befund `MANIPULATION` von A; Lesart: die Stelle des
     * Befunds (Nr. 4 e)) ist seine `sequence`. Nr. 4 e), Lesart: Ein Ereignis eines anderen Mandanten mit
     * nachgezogenem Hash in der Kette von A ist eine Einfügung, genau ein Befund `MANIPULATION` an seiner `auditId`.
     */
    @Test
    fun `Prüfpunkt und Ereignis eines anderen Mandanten in der Kette sind je eine MANIPULATION des Mandanten`() {
        val db = AuditPruefBestand()
        val foreign = TenantId("audit-foreign")
        db.tenant(foreign, TenantState.ACTIVE)
        val checkpointed = prepared(db, "foreign-checkpoint")
        val signer = db.signer(checkpointed)
        val own = db.checkpoint(checkpointed, 1, pruefZeit.plusSeconds(1), signer)
        db.replaceCheckpoints(checkpointed) { it + signer.sign(own.copy(tenantId = foreign)) }
        val checkpointReport = db.verifier().verifyChain(checkpointed.tenantId, 1)
        assertEquals(
            listOf(FindingSeverity.MANIPULATION to 1L),
            checkpointReport.findings.map { it.severity to it.sequence },
        )

        val evented = prepared(db, "foreign-event")
        val inserted = db.append(db.draft(evented, 2), pruefZeit).event.draft.auditId
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(evented.tenantId, null).result)
        db.forge(evented, inserted) { it.copy(tenantId = foreign) }
        val eventReport = db.verifier().verifyChain(evented.tenantId, null)
        assertEquals(
            listOf(FindingSeverity.MANIPULATION to inserted),
            eventReport.findings.map { it.severity to it.auditId },
        )
    }

    /**
     * `SPEC-222` Nr. 4 g): Ist die Datenhaltung zwischen zwei Seiten nicht lesbar (Cursor entfernt oder Lesen
     * gescheitert), ist die Prüfung nicht ausführbar: `NOT_EXECUTED`, die übrigen Felder außer `tenantId` fehlen und
     * `findings` ist leer, auch wenn die erste Seite einen Befund trug.
     */
    @Test
    fun `nicht lesbare Datenhaltung zwischen zwei Seiten ergibt NOT_EXECUTED ohne den Befund der ersten Seite`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        (1L..101L).forEach { db.append(db.draft(scope, it), pruefZeit) }
        db.change(scope, UUID(0, 1)) { it.copy(correlationId = "changed-first-page") }
        assertEquals(listOf(FindingCode.HASH_MISMATCH), db.verifier().verifyChain(tenant, null).codes())
        val failures = listOf<() -> Nothing>(
            { throw AuditCursorNotFound() },
            { throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) },
        )
        for (failure in failures) {
            val secondPageFails = object : AuditChainStore by db.store {
                override fun verificationRecords(
                    tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
                ): List<AuditVerificationRecord> =
                    if (after == null) db.store.verificationRecords(tx, scope, null, limit) else failure()
            }
            assertEquals(
                ChainVerification(tenant, VerificationResult.NOT_EXECUTED),
                db.verifier(secondPageFails).verifyChain(tenant, null),
            )
        }
    }

    /** `SPEC-222` Nr. 4 g): Jeder Befund ergibt `FINDINGS`; `MANIPULATION` und `NOTICE` stehen nebeneinander. */
    @Test
    fun `HASH_MISMATCH und CHECKPOINT_OVERDUE zugleich ergeben FINDINGS mit beiden Stufen`() {
        val interval = Duration.ofHours(1)
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        val first = db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val second = db.appendCheckpoint(scope, first.signedAt.plus(interval).plusNanos(1))
        db.change(scope, UUID(0, 1)) { it.copy(correlationId = "changed-content") }
        val report = db.verifier(signingInterval = interval).verifyChain(tenant, second.sequence)
        assertEquals(VerificationResult.FINDINGS, report.result)
        assertEquals(
            setOf(
                FindingCode.HASH_MISMATCH to FindingSeverity.MANIPULATION,
                FindingCode.CHECKPOINT_OVERDUE to FindingSeverity.NOTICE,
            ),
            report.findings.map { it.code to it.severity }.toSet(),
        )
        assertEquals(2, report.findings.size)
    }

    /**
     * `SPEC-222` Nr. 4 e): Ein strukturell beschädigter Prüfpunkt ergibt `CHECKPOINT_SIGNATURE_INVALID` mit seiner
     * `sequence`; Nr. 4 b): Folgt seine `sequence` lückenlos, steht kein `CHECKPOINT_SEQUENCE_GAP`.
     */
    @Test
    fun `ein beschädigter Prüfpunkt ohne Sprung ist allein CHECKPOINT_SIGNATURE_INVALID`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val damaged = db.appendCheckpoint(scope, pruefZeit.plusSeconds(2))
        db.damageCheckpoint(damaged.sequence)
        val report = db.verifier().verifyChain(tenant, damaged.sequence)
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID to damaged.sequence),
            report.findings.map { it.code to it.sequence },
        )
    }

    /**
     * `SPEC-222` Nr. 5, Schlusssatz: Einen Sprung der `sequence`, den kein `gap` mit demselben Bereich erklärt, weist
     * die Prüfung als `CHECKPOINT_SEQUENCE_GAP` aus, mit falschem Anfang wie mit falschem Ende; der Bereich r + 1 bis n
     * - 1 ergibt `RESTORE_GAP`. Nr. 5 b) und d): Nennt der Betreiber L kleiner als r, ist n = r + 1 und der Ausweis
     * `fromSequence` r + 1, `toSequence` L; die so ausgewiesene Lücke ist `RESTORE_GAP`.
     */
    @Test
    fun `Ausweis mit falschem Bereich ist CHECKPOINT_SEQUENCE_GAP, ein Restore mit kleinerer bekannter Sequenz RESTORE_GAP`() {
        val db = AuditPruefBestand()
        val from = pruefZeit.plusSeconds(2)
        val to = pruefZeit.plusSeconds(3)
        for ((name, gap) in listOf(
            "start" to AuditGap(3, 4, from, to),
            "end" to AuditGap(2, 3, from, to),
            "exact" to AuditGap(2, 4, from, to),
        )) {
            val tested = prepared(db, "gap-$name")
            db.appendCheckpoint(tested, pruefZeit.plusSeconds(1))
            val signer = db.signer(tested)
            db.save(tested, db.checkpoint(tested, 5, pruefZeit.plusSeconds(4), signer, gap = gap))
            val expected = if (name == "exact") FindingCode.RESTORE_GAP else FindingCode.CHECKPOINT_SEQUENCE_GAP
            assertEquals(listOf(expected), db.verifier().verifyChain(tested.tenantId, 5).codes(), name)
        }

        val restored = prepared(db, "gap-restore")
        db.appendCheckpoint(restored, pruefZeit.plusSeconds(1))
        db.appendCheckpoint(restored, pruefZeit.plusSeconds(2))
        val signer = db.signer(restored)
        val headTime = db.chain(restored).last().event.draft.occurredAt
        val known = 1L
        val restoreGap = AuditGap(3, known, headTime, pruefZeit.plusSeconds(10))
        db.save(restored, db.checkpoint(restored, 3, pruefZeit.plusSeconds(11), signer, gap = restoreGap))
        val report = db.verifier().verifyChain(restored.tenantId, known)
        assertEquals(
            listOf(FindingCode.RESTORE_GAP to FindingSeverity.NOTICE),
            report.findings.map { it.code to it.severity },
        )
    }

    /** Ein Mandant in `ACTIVE` mit einem Glied; der Geltungsraum seiner Kette. */
    private fun prepared(db: AuditPruefBestand, name: String): TransactionScope.Tenant {
        val id = TenantId("audit-$name")
        db.tenant(id, TenantState.ACTIVE)
        val tested = TransactionScope.Tenant(id)
        db.append(db.draft(tested, 1), pruefZeit)
        return tested
    }

    private fun ChainVerification.codes(): List<FindingCode> = findings.map { it.code }

    private fun ChainVerification.pairs(): List<Pair<FindingCode, Long?>> = findings.map { it.code to it.sequence }

    private companion object {
        val tenant = TenantId("audit-operation")
        val scope = TransactionScope.Tenant(tenant)
        val SIGNATURE_INVALID_AT_1 = FindingCode.CHECKPOINT_SIGNATURE_INVALID to 1L
    }
}
