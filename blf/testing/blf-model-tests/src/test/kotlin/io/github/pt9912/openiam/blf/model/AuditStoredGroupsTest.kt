package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AuditApprovalSigner
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.AuditRetentionRange
import io.github.pt9912.openiam.blf.api.CalculationConfirmation
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.TenantChange
import io.github.pt9912.openiam.blf.api.TenantChangeTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/**
 * Gespeicherte Feldgruppen eines Audit-Ereignisses nach SPEC-123 Manipulationserkennung a) (2) bis (4): Die Kette
 * speichert jedes Feld, das in den kanonischen Inhalt eingeht, und die Prüfoperation bildet diesen Inhalt aus dem
 * gespeicherten Ereignis neu.
 */
class AuditStoredGroupsTest {
    private val at = Instant.parse("2026-07-08T09:10:11.123456789Z")
    private val draft = AuditEventDraft(
        tenantId = TenantId("audit"), auditId = UUID(0, 1), actor = Actor("issuer", "principal"), action = "X",
        objectRef = ObjectRef("OBJECT", null, "o", null), occurredAt = at, correlationId = "corr", outcome = "EXECUTED",
    )
    private val hash = "ab".repeat(32)

    private fun header(event: AuditEventDraft) = AuditJson.StoredHeader(
        event.tenantId, event.installationId, event.auditId, event.action, event.occurredAt, event.correlationId,
        event.outcome,
    )

    private fun readTenant(event: AuditEventDraft, text: String) = AuditJson.readTenantDraft(
        header(event),
        AuditJson.InstallationPayload(
            event.actor, event.objectRef, event.reasonCode, event.rulePackageId, event.rulePackageVersion, event.governance,
            event.drift, event.policyChange,
        ),
        text,
    )

    /** Je Kerngruppe der Mandantenkette ein Ereignis der Aktion, bei der SPEC-123 sie führt. */
    private val events = listOf(
        draft.copy(action = "ALLOWLIST_CHANGE", allowlistChange = AllowlistChange(listOf("k-c"), emptyList(), listOf("k-b"))),
        draft.copy(
            action = "RULE_PACKAGE_CHANGE", rulePackageId = "anzeige", rulePackageVersion = "1",
            ruleApproval = RuleApprovalChange(
                RuleApprovalTransition.ACTIVATED, "1", "sha256:" + "0".repeat(64),
                AuditApprovalSigner("i", "autorin", "k-a"), AuditApprovalSigner("i", "freigeber", "k-f"),
            ),
        ),
        draft.copy(
            action = "RULE_PACKAGE_CHANGE", outcome = "REJECTED", reasonCode = "RULE_PACKAGE_INTEGRITY_FAILED",
            ruleApproval = RuleApprovalChange(RuleApprovalTransition.LOADED, "2", "sha256:" + "1".repeat(64)),
        ),
        draft.copy(
            action = "TENANT_CHANGE",
            tenantChange = TenantChange(TenantChangeTransition.SUSPEND, TenantState.SUSPENDED, TenantState.ACTIVE),
        ),
        draft.copy(action = "TENANT_CHANGE", tenantChange = TenantChange(TenantChangeTransition.CREATE, TenantState.ACTIVE)),
        draft.copy(
            action = "AUDIT_RETENTION", chainMaintenance = AuditChainMaintenance(
                transferred = AuditRetentionRange(3, at, at.plusSeconds(60)),
                removed = AuditRetentionRange(2, at, at.plusSeconds(30)), lastRemovedHash = hash,
            ),
        ),
        draft.copy(
            action = "AUDIT_RESTORE", chainMaintenance = AuditChainMaintenance(
                restoreId = "restore-1", gap = AuditGap(4, 9, at, at.plusMillis(1)), headAuditId = UUID(0, 9),
            ),
        ),
        draft.copy(action = "CALCULATION_CONFIRMATION", confirmation = CalculationConfirmation("display_name"), decisionId = UUID(0, 0xabc)),
    )

    /**
     * SPEC-123 a) (4): Das gespeicherte Ereignis trägt jedes Feld seiner Gruppe, Zeitpunkte exakt; das gelesene Ereignis
     * gleicht dem geschriebenen und ergibt denselben kanonischen Inhalt.
     *
     * @spec SPEC-123 Manipulationserkennung a) (4) Rekonstruktion aus gespeicherten Mandantengruppen
     */
    @Test
    fun `jede Kerngruppe liest zurueck, was die Spalte schrieb`() {
        events.forEach { event ->
            val read = readTenant(event, AuditJson.storedTenantSupplement(event))
            assertEquals(event, read, event.action)
            assertEquals(AuditJson.eventContent(event, "p"), AuditJson.eventContent(read, "p"), event.action)
        }
    }

    /**
     * SPEC-123 a) (3): Im kanonischen Inhalt stehen Zeitpunkte der Gruppen auf Millisekunden abgeschnitten nach SPEC-268,
     * Anzahlen als Zahl; gespeichert wird der Zeitpunkt exakt.
     *
     * @spec SPEC-268 Millisekunden im kanonischen Inhalt
     * @spec SPEC-123 Manipulationserkennung a) (3) Millisekunden und Anzahl in rejectionSummary
     */
    @Test
    fun `Zeitpunkte einer Gruppe stehen im Inhalt abgeschnitten und im Speicher exakt`() {
        val event = installationEvents.single { it.action == "ISSUER_REJECTION_SUMMARY" }
        assertEquals(
            mapOf("count" to 5L, "from" to "2026-07-08T09:10:11.123Z", "to" to "2026-07-08T09:10:12.123Z"),
            AuditJson.eventContent(event, "p")["rejectionSummary"],
        )
        assertEquals(
            mapOf("count" to 5L, "from" to "2026-07-08T09:10:11.123456789Z", "to" to "2026-07-08T09:10:12.123456789Z"),
            AuditJson.storedInstallationPayload(event)["rejectionSummary"],
        )
    }

    /**
     * SPEC-123 a) (2) bis (4): Ein Schlüssel, den keine Gruppe führt, ein fehlendes Pflichtfeld und eine UUID außerhalb der
     * Form 8-4-4-4-12 in Kleinbuchstaben gehen in keinen neu gebildeten Inhalt ein; das Lesen weist sie ab.
     *
     * @spec SPEC-123 Manipulationserkennung a) (3) und (4) UUID-Form und lesbare gespeicherte Gruppenfelder
     */
    @Test
    fun `ein fremder Schluessel, ein fehlendes Pflichtfeld und eine nicht kanonische UUID sind unlesbar`() {
        val allowlist = events.first()
        val stored = AuditJson.storedTenantSupplement(allowlist)
        val confirmation = events.last()
        val uuid = UUID(0, 0xabc).toString()
        listOf(
            allowlist to stored.replace("\"changedKeyIds\"", "\"otherKeyIds\""),
            allowlist to stored.replace(""","changedKeyIds":["k-b"]""", ""),
            allowlist to stored.dropLast(1) + ""","zusatz":"x"}""",
            confirmation to AuditJson.storedTenantSupplement(confirmation).replace(uuid, uuid.uppercase()),
        ).forEach { (event, text) ->
            assertThrows<IllegalArgumentException>(text) { readTenant(event, text) }
        }
    }

    /**
     * SPEC-123 a) (2) bis (4): `null` kommt im Inhalt nicht vor, auch nicht verschachtelt oder als Element; eine Gruppe ist
     * ein Objekt und eine Liste eine Liste. Ein gespeichertes Ereignis in anderer Form ist unlesbar.
     *
     * @spec SPEC-123 Manipulationserkennung a) (2) und (4) null und unlesbare Gruppenform
     */
    @Test
    fun `ein verschachteltes null und eine falsche Wertform sind unlesbar`() {
        val allowlist = events.first()
        val stored = AuditJson.storedTenantSupplement(allowlist)
        val suspended = events.single { it.tenantChange?.fromState != null }
        val tenantStored = AuditJson.storedTenantSupplement(suspended)
        listOf(
            suspended to tenantStored.replace(""""fromState":"ACTIVE"""", """"fromState":null"""),
            allowlist to stored.replace(""""addedKeyIds":["k-c"]""", """"addedKeyIds":[null]"""),
            allowlist to stored.replace(""""addedKeyIds":["k-c"]""", """"addedKeyIds":"k-c""""),
            allowlist to """{"allowlistChange":["k-c"]}""",
            events.last() to AuditJson.storedTenantSupplement(events.last())
                .replace(""""confirmation":{"attributeId":"display_name"}""", """"confirmation":{}"""),
        ).forEach { (event, text) ->
            assertTrue(text != AuditJson.storedTenantSupplement(event), text)
            assertThrows<IllegalArgumentException>(text) { readTenant(event, text) }
        }
    }

    /**
     * SPEC-123 a) (2) und (4): Eine leere optionale Liste fehlt im Inhalt samt Schlüssel, auch verschachtelt; der aus dem
     * gespeicherten Ereignis neu gebildete Inhalt gleicht dem des geschriebenen.
     *
     * @spec SPEC-123 Manipulationserkennung a) (2) und (4) leere optionale Liste im Vergleich nach dem Lesen
     */
    @Test
    fun `eine leere optionale Liste fehlt im Inhalt, auch nach dem Ruecklesen`() {
        val due = draft.copy(
            action = "LIFECYCLE_CHANGE",
            lifecycle = LifecycleChange(
                AuditLifecycleTransition.DELETE_DUE, AuditLifecycleState.DELETED, AuditLifecycleTrigger.SYSTEM_DELETE_DUE,
                fromState = AuditLifecycleState.DISABLED, deleteSkippedTargets = emptyList(),
            ),
        )
        val content = AuditJson.eventContent(due, "p")
        val lifecycle = content["lifecycle"] as Map<*, *>
        assertTrue(!lifecycle.containsKey("deleteSkippedTargets"), lifecycle.toString())
        val read = readTenant(due, AuditJson.storedTenantSupplement(due))
        assertEquals(content, AuditJson.eventContent(read, "p"))
    }

    /**
     * Der Codec liest die Werteformen von `policyChange` je Parameter zurück. Die Token-Einstellung hält der Fall
     * zusätzlich als JSON fest. Der Aufruf bildet kein Audit-Ereignis.
     *
     * @spec SPEC-123 Sicherheitsrichtlinie Feldform von policyChange
     */
    @Test
    fun `policyChange liest je Parameter die Werteform zurueck`() {
        listOf(
            PolicyChange(PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "token", PolicyChangeValue.RsaMinBits(4096),
                PolicyChangeValue.RsaMinBits(2048), "ADR-1"),
            PolicyChange(PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS, "kc", PolicyChangeValue.RsaMinBits(3072),
                PolicyChangeValue.RsaMinBits(2048), "ADR-2"),
            PolicyChange(PolicyChangeParameter.TRANSPORT_TLS_CERT_PKCS1, "kc", PolicyChangeValue.CertificatePkcs1.DENY,
                PolicyChangeValue.CertificatePkcs1.ALLOW, "ADR-3"),
            PolicyChange(PolicyChangeParameter.TRANSPORT_TLS_REVOCATION_CHECK, "kc", PolicyChangeValue.RevocationCheck.REQUIRE,
                PolicyChangeValue.RevocationCheck.OFF, "ADR-4"),
        ).forEach { change ->
            assertEquals(change, AuditJson.readPolicyChange(AuditJson.policyChangeText(change)), change.parameter.name)
        }
        assertEquals(
            """{"justification":"ADR-1","newValue":2048,"parameter":"TOKEN_RSA_MIN_BITS","previousValue":4096,"scope":"token"}""",
            AuditJson.policyChangeText(PolicyChange(PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "token",
                PolicyChangeValue.RsaMinBits(4096), PolicyChangeValue.RsaMinBits(2048), "ADR-1")),
        )
        assertNull(AuditJson.policyChangeText(null))
        assertNull(AuditJson.readPolicyChange(null))
    }

    /**
     * SPEC-123 a), SPEC-352: Ein Ereignis der Installation trägt `installationId` statt `tenantId`; seine gespeicherte
     * Payload trägt die Stammfelder und Gruppen und ergibt beim Lesen dasselbe Ereignis; `null` kommt nicht vor.
     *
     * @spec SPEC-352 Nr. 1 Rekonstruktion mit installationId aus dem gespeicherten Kopf
     * @spec SPEC-123 Manipulationserkennung a) (4) Rekonstruktion der gespeicherten Installationspayload
     */
    @Test
    fun `ein Ereignis der Installation liest aus seiner Payload zurueck`() {
        installationEvents.forEach { event ->
            val text = CanonicalJson.write(AuditJson.storedInstallationPayload(event))
            val read = AuditJson.readInstallationDraft(header(event), text)
            assertEquals(event, read, event.action)
            assertEquals(AuditJson.eventContent(event, "p"), AuditJson.eventContent(read, "p"), event.action)
            assertEquals(event.policyChange, AuditJson.readInstallationPayload(text).policyChange, event.action)
        }
        val relaxed = installationEvents.first()
        val text = CanonicalJson.write(AuditJson.storedInstallationPayload(relaxed))
        assertThrows<IllegalArgumentException> {
            AuditJson.readInstallationDraft(header(relaxed), text.replace(""""reasonCode":"CODE"""", """"reasonCode":null"""))
        }
    }

    /** Je Gruppe der Installationskette ein Ereignis der Aktion, bei der SPEC-123 sie führt. */
    private val installationEvents = listOf(
        draft.copy(
            tenantId = null, installationId = "iam-test", action = "SECURITY_POLICY_RELAXED",
            actor = Actor("system", "tls"), objectRef = ObjectRef("INSTALLATION", null, "iam-test", 3),
            reasonCode = "CODE", policyChange = PolicyChange(PolicyChangeParameter.TRANSPORT_TLS_CERT_PKCS1, "kc",
                PolicyChangeValue.CertificatePkcs1.DENY, PolicyChangeValue.CertificatePkcs1.ALLOW, "ADR-3"),
        ),
        draft.copy(
            tenantId = null, installationId = "iam-test", action = "RULE_PACKAGE_CHANGE",
            objectRef = ObjectRef("RULE_PACKAGE", "model", "paket", 2), rulePackageId = "paket", rulePackageVersion = "2",
            ruleApproval = RuleApprovalChange(RuleApprovalTransition.RECEIVED, "2", "sha256:" + "2".repeat(64)),
        ),
        draft.copy(
            tenantId = null, installationId = "iam-test", action = "ARCHIVE_DISABLED",
            archiveChange = AuditDecisionJustification("ADR-7"),
        ),
        draft.copy(
            tenantId = null, installationId = "iam-test", action = "MESSAGING_DURABILITY_DEVIATION",
            messagingChange = AuditDecisionJustification("ticket:42"),
        ),
        draft.copy(
            tenantId = null, installationId = "iam-test", action = "ISSUER_REJECTION_SUMMARY", outcome = "REJECTED",
            rejectionSummary = IssuerRejectionSummary(5, at, at.plusSeconds(1)),
        ),
    )
}
