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
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import java.security.interfaces.ECPublicKey
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Grenzen und Rangfolge der Prüfoperation von `StoredAuditVerifier` über der Kette
 * im Speicher ([AuditPruefBestand]).
 */
class AuditPruefoperationTest {
    /**
     * Das Intervall ist bis höchstens 24 h konfigurierbar, ein größerer Wert ist
     * `AUDIT_CONFIGURATION_INVALID`; die Prüfoperation prüft den Wert, mit dem sie eingerichtet wird, und entsteht mit
     * einem abgewiesenen nicht.
     *
     * @spec SPEC-193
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
     * Ein Abstand zweier Prüfpunkte gleich dem konfigurierten Intervall ist kein
     * Befund; eine Nanosekunde darüber ergibt `FINDINGS` mit genau `CHECKPOINT_OVERDUE` als `NOTICE`. Nr. 4 b): Für
     * einen Mandanten in `DELETED`, dessen Löschung nach beiden Prüfpunkten liegt, gilt dasselbe.
     *
     * @spec SPEC-222 Nr. 3
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-222 Nr. 4 f)
     * @spec SPEC-222 Nr. 4 g)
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
     * Eine `lastKnownSequence` gleich der jüngsten vorhandenen `sequence` ist kein Befund; eine
     * größere ohne Ausweis nach Nr. 5 ergibt genau `CHECKPOINT_NEWEST_MISSING` als `MANIPULATION`.
     *
     * @spec SPEC-222 Nr. 4 e)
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
     * Ein Kettenkopf, der ein anderes Ereignis als das letzte vorhandene nennt oder für dieses
     * einen anderen Hash als dessen `eventHash`, ist eine Entfernung oder Einfügung am Ende der Kette, genau
     * `CHAIN_BROKEN`.
     *
     * @spec SPEC-222 Nr. 4 b) (2)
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
     * Ein Prüfpunkt, dessen Kopf vor dem eines älteren mit gültiger Signatur und passendem
     * Kopf an seiner Position liegt, ist `CHECKPOINT_HEAD_MISMATCH`; Nr. 4 e): die Stelle ist seine `sequence`.
     *
     * @spec SPEC-222 Nr. 4 b) (1)
     * @spec SPEC-222 Nr. 4 e)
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
     * Beim Prüfen eines lesbaren Prüfpunkts mit einer unzulässigen Zeichenkette lautet der Befund
     * `CHECKPOINT_SIGNATURE_INVALID`; hier eine `keyId` mit einzelnem Surrogat. Unzulässig ist auch ein `headHash` oder
     * `anchorHash` außerhalb der Form des Absatzes, 64 Hexziffern in Kleinbuchstaben; Nr. 4 e): die Stelle ist die
     * `sequence` des Prüfpunkts.
     *
     * @spec SPEC-222 Nr. 2 c)
     * @spec SPEC-222 Nr. 4 e)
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
     * `ECDSA_P256` ist ECDSA auf P-256. Ein Schlüssel dieses Verfahrens, dessen
     * Schlüsselpaar auf P-384 liegt, verifiziert keinen Prüfpunkt, auch nicht den mit seinem privaten Schlüssel
     * signierten: `CHECKPOINT_SIGNATURE_INVALID`. Derselbe Aufbau auf P-256 ist `OK`. Das Paar auf P-384 liefert das
     * gebundene Double mit `KEY_INSTALLATION_WRONG_CURVE` für den Installationsschlüssel `inst-ec`.
     *
     * @spec SPEC-222 Nr. 6 a)
     * @spec SPEC-207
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

    /** @spec SPEC-222 Nr. 4 e) Das letzte Glied trägt trotz passendem Hash die Kennung einer fremden Installation. */
    @Test
    fun `fremde Installation am letzten Glied ergibt genau einen Kettenbruch an diesem Ereignis`() {
        val db = AuditPruefBestand()
        val installation = TransactionScope.Installation
        db.append(db.draft(installation, 1), pruefZeit)
        val last = db.append(db.draft(installation, 2), pruefZeit).event.draft.auditId
        db.forge(installation, last) { it.copy(installationId = "foreign-installation") }
        val report = db.verifier().verifyInstallationChain(null)
        assertEquals(VerificationResult.FINDINGS, report.result)
        assertEquals(listOf(FindingCode.CHAIN_BROKEN to last), report.findings.map { it.code to it.auditId })
    }

    /**
     * Ein Prüfpunkt mit `tenantId` eines anderen Mandanten in der Kette
     * von A, signiert mit dem Schlüssel von A, ist genau ein Befund `MANIPULATION` von A an seiner `sequence`
     * (Nr. 4 e)). Nr. 4 e): Ein Ereignis eines anderen Mandanten in der Kette von A, hier mit nachgezogenem Hash, ist
     * eine Einfügung, genau `CHAIN_BROKEN` an seiner `auditId`.
     *
     * @spec SPEC-222 Nr. 2 c)
     * @spec SPEC-222 Nr. 4 e)
     * @spec SPEC-222 Nr. 4 h)
     * @spec LH-FA-36 b)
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
        assertEquals(listOf(FindingCode.CHAIN_BROKEN to inserted), eventReport.findings.map { it.code to it.auditId })
    }

    /**
     * Ist die Datenhaltung zwischen zwei Seiten nicht lesbar (Cursor entfernt oder Lesen
     * gescheitert), ist die Prüfung nicht ausführbar: `NOT_EXECUTED`, die übrigen Felder außer `tenantId` fehlen und
     * `findings` ist leer, auch wenn die erste Seite einen Befund trug.
     *
     * @spec SPEC-222 Nr. 4 g)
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

    /**
     * Jeder Befund ergibt `FINDINGS`; `MANIPULATION` und `NOTICE` stehen nebeneinander.
     *
     * @spec SPEC-222 Nr. 4 g)
     */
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
     * Ein strukturell beschädigter Prüfpunkt ergibt `CHECKPOINT_SIGNATURE_INVALID` mit seiner
     * `sequence`; Nr. 4 b): Folgt seine `sequence` lückenlos, steht kein `CHECKPOINT_SEQUENCE_GAP`.
     *
     * @spec SPEC-222 Nr. 4 b)
     * @spec SPEC-222 Nr. 4 e)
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
     * Einen Sprung der `sequence`, den kein `gap` mit demselben Bereich erklärt, weist
     * die Prüfung als `CHECKPOINT_SEQUENCE_GAP` aus, mit falschem Anfang wie mit falschem Ende; der Bereich r + 1 bis n
     * - 1 ergibt `RESTORE_GAP`. Ohne Sprung (n = r + 1) gilt allein der leere Bereich r + 1 bis r mit `from` nicht nach
     * `to`: Ein `toSequence` unter r oder gleich n, ein anderes `fromSequence` und ein umgekehrter Zeitraum sind je
     * `CHECKPOINT_SEQUENCE_GAP`.
     *
     * @spec SPEC-222 Nr. 5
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
        val end = pruefZeit.plusSeconds(10)
        for ((name, gap) in listOf(
            "exact" to AuditGap(3, 2, headTime, end),
            "below" to AuditGap(3, 1, headTime, end),
            "above" to AuditGap(3, 3, headTime, end),
            "start" to AuditGap(2, 2, headTime, end),
            "reversed" to AuditGap(3, 2, end.plusNanos(1), end),
        )) {
            db.replaceCheckpoints(restored) { it.take(2) }
            db.save(restored, db.checkpoint(restored, 3, pruefZeit.plusSeconds(11), signer, gap = gap))
            val expected = if (name == "exact") FindingCode.RESTORE_GAP to FindingSeverity.NOTICE
            else FindingCode.CHECKPOINT_SEQUENCE_GAP to FindingSeverity.MANIPULATION
            val report = db.verifier().verifyChain(restored.tenantId, 3)
            assertEquals(listOf(expected), report.findings.map { it.code to it.severity }, name)
        }
    }

    /**
     * Das Intervall ist über null konfigurierbar; ein Wert von null oder darunter ist
     * `AUDIT_CONFIGURATION_INVALID`, und die Prüfoperation entsteht damit nicht. Eine Nanosekunde gilt.
     *
     * @spec SPEC-193
     */
    @Test
    fun `ein Signaturintervall von null oder darunter ist AUDIT_CONFIGURATION_INVALID, eine Nanosekunde gilt`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        for (invalid in listOf(Duration.ZERO, Duration.ofNanos(-1))) {
            val failure = assertThrows(BlfException::class.java) { db.verifier(signingInterval = invalid) }
            assertEquals(ErrorCode.AUDIT_CONFIGURATION_INVALID, failure.code, "$invalid")
        }
        val smallest = db.verifier(signingInterval = Duration.ofNanos(1))
        assertEquals(VerificationResult.OK, smallest.verifyChain(tenant, null).result)
    }

    /**
     * Bei einem Mandanten in `DELETED` endet der Abstand spätestens mit dem Übergang nach
     * `DELETED` (`since` des Mandantensatzes). Liegt der Übergang zwischen zwei Prüfpunkten im Abstand von 10 h,
     * misst die Prüfung vom älteren bis zum Übergang: gleich dem Intervall von 1 h kein Befund, eine Nanosekunde
     * darüber genau `CHECKPOINT_OVERDUE` mit dem Fenster vom älteren Prüfpunkt bis zum Übergang. Liegt der Übergang
     * vor beiden, ist der Abstand kein Befund.
     *
     * @spec SPEC-222 Nr. 4 f)
     */
    @Test
    fun `nach einer Löschung zwischen zwei Prüfpunkten endet das Fenster von CHECKPOINT_OVERDUE mit der Löschung`() {
        val interval = Duration.ofHours(1)
        val db = AuditPruefBestand()
        val start = pruefZeit.minus(Duration.ofHours(20))
        for ((name, offset, overdue) in listOf(
            Triple("equal", interval, false),
            Triple("above", interval.plusNanos(1), true),
            Triple("before", Duration.ofSeconds(-2), false),
        )) {
            val id = TenantId("deleted-between-$name")
            val tested = TransactionScope.Tenant(id)
            val firstAt = start.plusSeconds(1)
            val deletedAt = firstAt.plus(offset)
            db.tenant(id, TenantState.DELETED, since = deletedAt)
            db.append(db.draft(tested, 1, start), start)
            val first = db.appendCheckpoint(tested, firstAt)
            val second = db.appendCheckpoint(tested, firstAt.plus(Duration.ofHours(10)))
            val report = db.verifier(signingInterval = interval).verifyChain(id, second.sequence)
            val expected = if (overdue) {
                listOf(Triple(FindingCode.CHECKPOINT_OVERDUE, first.signedAt, deletedAt))
            } else {
                emptyList()
            }
            assertEquals(expected, report.findings.map { Triple(it.code, it.windowFrom, it.windowTo) }, name)
        }
    }

    /**
     * Ist das letzte vorhandene Ereignis strukturell beschädigt, ist sein Hash
     * nicht bekannt, und die Prüfung vergleicht den Kettenkopf allein über die `auditId`: Nennt der Kopf dieses
     * Ereignis, steht allein `HASH_MISMATCH` an ihm; nennt er eine andere `auditId`, kommt `CHAIN_BROKEN` hinzu.
     *
     * @spec SPEC-222 Nr. 4 b) (2)
     * @spec SPEC-222 Nr. 4 e)
     */
    @Test
    fun `ist das letzte Ereignis beschädigt, prüft die Prüfung den Kettenkopf allein über die auditId`() {
        val db = AuditPruefBestand()
        val tested = prepared(db, "damaged-last")
        val last = db.append(db.draft(tested, 2), pruefZeit).event
        db.damageRecord(last.draft.auditId)
        assertEquals(
            listOf(FindingCode.HASH_MISMATCH to last.draft.auditId),
            db.verifier().verifyChain(tested.tenantId, null).findings.map { it.code to it.auditId },
        )
        db.setHead(tested, AuditHead(UUID(7, 7), last.eventHash))
        assertEquals(
            listOf(FindingCode.HASH_MISMATCH to last.draft.auditId, FindingCode.CHAIN_BROKEN to UUID(7, 7)),
            db.verifier().verifyChain(tested.tenantId, null).findings.map { it.code to it.auditId },
        )
    }

    /**
     * Das Aufbewahrungsverfahren entfernt nur den Kopf eines Prüfpunkts, dem kein
     * Prüfpunkt mit gültiger Signatur und passendem Kopf an seiner Position vorangeht und der nicht der jüngste ist.
     * Fehlt der Kopf eines Prüfpunkts nach einem solchen oder der des jüngsten, ist das `CHECKPOINT_HEAD_MISMATCH` an
     * seiner `sequence`; fehlt er beim ältesten vor einem geschützten, ist das kein Befund. Derselbe Kopf wie der des
     * älteren ist kein Befund. Jüngster ist der jüngste lesbare: Ist der Prüfpunkt nach dem ohne Kopf strukturell
     * beschädigt, ist der ohne Kopf der jüngste, und es kommt `CHECKPOINT_HEAD_MISMATCH` an ihm hinzu.
     *
     * @spec SPEC-222 Nr. 4 b) (1)
     */
    @Test
    fun `ein fehlender Kopf nach einem geschützten Prüfpunkt oder beim jüngsten ist CHECKPOINT_HEAD_MISMATCH`() {
        val db = AuditPruefBestand()
        val missing = AuditHead(UUID(9, 9), "ab".repeat(32))
        val headMismatch = FindingCode.CHECKPOINT_HEAD_MISMATCH
        val cases = listOf<Triple<String, (List<AuditHead>) -> List<AuditHead>, List<Pair<FindingCode, Long?>>>>(
            Triple("after-protected", { listOf(it[0], missing, it[2]) }, listOf(headMismatch to 2L)),
            Triple("latest", { listOf(missing) }, listOf(headMismatch to 1L)),
            Triple("oldest", { listOf(missing, it[2]) }, emptyList()),
            Triple("same-head", { listOf(it[1], it[1]) }, emptyList()),
        )
        for ((name, heads, expected) in cases) {
            val tested = prepared(db, "head-$name")
            db.append(db.draft(tested, 2), pruefZeit)
            db.append(db.draft(tested, 3), pruefZeit)
            val present = db.chain(tested).map { AuditHead(it.event.draft.auditId, it.event.eventHash) }
            val signer = db.signer(tested)
            heads(present).forEachIndexed { index, head ->
                db.save(tested, db.checkpoint(tested, index + 1L, pruefZeit.plusSeconds(index + 1L), signer, head))
            }
            assertEquals(expected, db.verifier().verifyChain(tested.tenantId, null).pairs(), name)
        }
        val damagedDb = AuditPruefBestand()
        val tested = prepared(damagedDb, "head-damaged-latest")
        damagedDb.append(damagedDb.draft(tested, 2), pruefZeit)
        val present = damagedDb.chain(tested).last().event.let { AuditHead(it.draft.auditId, it.eventHash) }
        val signer = damagedDb.signer(tested)
        damagedDb.save(tested, damagedDb.checkpoint(tested, 1, pruefZeit.plusSeconds(1), signer, missing))
        damagedDb.save(tested, damagedDb.checkpoint(tested, 2, pruefZeit.plusSeconds(2), signer, present))
        assertEquals(VerificationResult.OK, damagedDb.verifier().verifyChain(tested.tenantId, null).result)
        damagedDb.damageCheckpoint(2)
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID to 2L, headMismatch to 1L),
            damagedDb.verifier().verifyChain(tested.tenantId, null).pairs(),
        )
    }

    /**
     * Ein `signedAt` oder `gap.to`, dessen Jahr vor 0000 oder nach 9999 liegt, hat keine
     * RFC-3339-Darstellung mit neun Nachkommastellen und ist beim Prüfen `CHECKPOINT_SIGNATURE_INVALID` an der
     * `sequence`; der erste Zeitpunkt des Jahres 0000 und der letzte des Jahres 9999 sind kein Befund. Nr. 5: Ein
     * Ausweis mit ungültiger Signatur erklärt den Sprung nicht, dazu `CHECKPOINT_SEQUENCE_GAP` an derselben Stelle.
     *
     * @spec SPEC-222 Nr. 2 c)
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `eine Zeit außerhalb der Jahre 0000 bis 9999 ist CHECKPOINT_SIGNATURE_INVALID`() {
        val db = AuditPruefBestand()
        listOf(
            "+10000-01-01T00:00:00Z" to listOf(SIGNATURE_INVALID_AT_1),
            "-0001-12-31T23:59:59.999999999Z" to listOf(SIGNATURE_INVALID_AT_1),
            "0000-01-01T00:00:00Z" to emptyList(),
            "9999-12-31T23:59:59.999999999Z" to emptyList(),
        ).forEachIndexed { index, (at, expected) ->
            val tested = prepared(db, "time-$index")
            db.save(tested, db.checkpoint(tested, 1, Instant.parse(at), db.signer(tested)))
            assertEquals(expected, db.verifier().verifyChain(tested.tenantId, 1).pairs(), at)
        }
        val gapped = prepared(db, "time-gap")
        db.appendCheckpoint(gapped, pruefZeit.plusSeconds(1))
        val headTime = db.chain(gapped).last().event.draft.occurredAt
        val gap = AuditGap(2, 2, headTime, Instant.parse("+10000-01-01T00:00:00Z"))
        db.save(gapped, db.checkpoint(gapped, 3, pruefZeit.plusSeconds(2), db.signer(gapped), gap = gap))
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID to 3L, FindingCode.CHECKPOINT_SEQUENCE_GAP to 3L),
            db.verifier().verifyChain(gapped.tenantId, 3).pairs(),
        )
    }

    /**
     * Lässt sich der `eventHash` eines lesbaren Ereignisses aus seinem Inhalt nicht bilden,
     * ergibt das `HASH_MISMATCH` an seiner `auditId`. Das letzte Glied trägt in `governance` eine Liste, die nach dem
     * Schreiben mit nachgezogenem Hash einen Wert außerhalb von JSON erhält; die Datenhaltung liefert es lesbar.
     *
     * @spec SPEC-222 Nr. 4 e)
     */
    @Test
    fun `ein lesbares Ereignis ohne bildbaren Hash ist HASH_MISMATCH`() {
        val db = AuditPruefBestand()
        val tested = prepared(db, "unhashable")
        val id = db.append(db.draft(tested, 2), pruefZeit).event.draft.auditId
        val values = mutableListOf<Any>("value")
        db.forge(tested, id) { it.copy(governance = Governance("t", before = mapOf("values" to values))) }
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(tested.tenantId, null).result)
        values += 1.5
        assertEquals(
            listOf(FindingCode.HASH_MISMATCH to id),
            db.verifier().verifyChain(tested.tenantId, null).findings.map { it.code to it.auditId },
        )
    }

    /**
     * Ein strukturell beschädigter Prüfpunkt zählt mit seiner `sequence` als vorhanden, auch als
     * jüngster für `CHECKPOINT_NEWEST_MISSING`: Eine `lastKnownSequence` gleich seiner ist kein weiterer Befund, eine
     * darüber ergibt `CHECKPOINT_NEWEST_MISSING`.
     *
     * @spec SPEC-222 Nr. 4 e)
     */
    @Test
    fun `ein beschädigter jüngster Prüfpunkt zählt mit seiner Sequenz für CHECKPOINT_NEWEST_MISSING`() {
        val db = AuditPruefBestand()
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), pruefZeit)
        db.appendCheckpoint(scope, pruefZeit.plusSeconds(1))
        val damaged = db.appendCheckpoint(scope, pruefZeit.plusSeconds(2))
        db.damageCheckpoint(damaged.sequence)
        val invalid = FindingCode.CHECKPOINT_SIGNATURE_INVALID to damaged.sequence
        assertEquals(listOf(invalid), db.verifier().verifyChain(tenant, damaged.sequence).pairs())
        assertEquals(
            listOf(invalid, FindingCode.CHECKPOINT_NEWEST_MISSING to damaged.sequence + 1),
            db.verifier().verifyChain(tenant, damaged.sequence + 1).pairs(),
        )
    }

    /**
     * Führt der geladene Bestand des Mandanten dieselbe `keyId` zweimal, ist die Signatur des
     * Prüfpunkts mit ihr `CHECKPOINT_SIGNATURE_INVALID`. Nr. 5: Ein `gap`, dessen `from` eine Nanosekunde nach `to`
     * liegt, erklärt den Sprung nicht (`CHECKPOINT_SEQUENCE_GAP`), mit `from` gleich `to` ist er `RESTORE_GAP`; ein
     * Prüfpunkt mit `sequence` −1 oder 0 ist `CHECKPOINT_SEQUENCE_GAP`, die 1 danach nicht, auch wenn der mit 0
     * strukturell beschädigt ist.
     *
     * @spec SPEC-222 Nr. 4 h)
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `doppelte keyId, Ausweis mit from nach to und sequence bis 0 sind je ein Befund`() {
        val db = AuditPruefBestand()
        val doubled = prepared(db, "doubled-key")
        val signer = db.signer(doubled)
        db.save(doubled, db.checkpoint(doubled, 1, pruefZeit.plusSeconds(1), signer))
        assertEquals(VerificationResult.OK, db.verifier().verifyChain(doubled.tenantId, 1).result)
        db.keys.doubled += doubled.tenantId to signer.keyId
        assertEquals(listOf(SIGNATURE_INVALID_AT_1), db.verifier().verifyChain(doubled.tenantId, 1).pairs())

        val to = pruefZeit.plusSeconds(3)
        for ((name, from, expected) in listOf(
            Triple("reversed", to.plusNanos(1), FindingCode.CHECKPOINT_SEQUENCE_GAP),
            Triple("instant", to, FindingCode.RESTORE_GAP),
        )) {
            val tested = prepared(db, "gap-$name")
            db.appendCheckpoint(tested, pruefZeit.plusSeconds(1))
            val gap = AuditGap(2, 4, from, to)
            db.save(tested, db.checkpoint(tested, 5, pruefZeit.plusSeconds(4), db.signer(tested), gap = gap))
            assertEquals(listOf(expected), db.verifier().verifyChain(tested.tenantId, 5).codes(), name)
        }

        val numbered = prepared(db, "sequence-zero")
        listOf(-1L, 0L, 1L).forEach {
            db.save(numbered, db.checkpoint(numbered, it, pruefZeit.plusSeconds(it + 2), db.signer(numbered)))
        }
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SEQUENCE_GAP to -1L, FindingCode.CHECKPOINT_SEQUENCE_GAP to 0L),
            db.verifier().verifyChain(numbered.tenantId, null).pairs(),
        )

        val damagedDb = AuditPruefBestand()
        val damaged = prepared(damagedDb, "sequence-zero-damaged")
        val damagedSigner = damagedDb.signer(damaged)
        listOf(-1L, 0L, 1L).forEach {
            damagedDb.save(damaged, damagedDb.checkpoint(damaged, it, pruefZeit.plusSeconds(it + 2), damagedSigner))
        }
        damagedDb.damageCheckpoint(0)
        assertEquals(
            listOf(
                FindingCode.CHECKPOINT_SEQUENCE_GAP to -1L,
                FindingCode.CHECKPOINT_SIGNATURE_INVALID to 0L,
                FindingCode.CHECKPOINT_SEQUENCE_GAP to 0L,
            ),
            damagedDb.verifier().verifyChain(damaged.tenantId, null).pairs(),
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
