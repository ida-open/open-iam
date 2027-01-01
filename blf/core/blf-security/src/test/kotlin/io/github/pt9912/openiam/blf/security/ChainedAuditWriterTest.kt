package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditAccountRelease
import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpening
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpeningTransition
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditPseudonymizationRun
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditReferenceRemoval
import io.github.pt9912.openiam.blf.api.AuditReidentification
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditSourceChange
import io.github.pt9912.openiam.blf.api.AuditSourceRun
import io.github.pt9912.openiam.blf.api.AuditSourceRunState
import io.github.pt9912.openiam.blf.api.AuditTargetChange
import io.github.pt9912.openiam.blf.api.AuditTargetSetting
import io.github.pt9912.openiam.blf.api.AuditZoneChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculationConfirmation
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantChange
import io.github.pt9912.openiam.blf.api.TenantChangeTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ChainedAuditWriterTest {
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(TenantId("a"))
    }

    /** @spec SPEC-123 Manipulationserkennung (Kettenwurzel) und a) */
    @Test
    fun `die Kette beginnt mit dem Hash der Mandantenkennung und verknuepft jedes Glied mit dem vorigen`() {
        var head = AuditHead(null, null)
        val records = mutableListOf<AuditRecord>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord =
                seal(head).also {
                    records += it
                    head = AuditHead(it.event.draft.auditId, it.event.eventHash)
                }
        }
        val drafts = (1..2).map {
            AuditEventDraft(
                TenantId("a"), UUID.randomUUID(), Actor("i", "p"), "OBJECT_CREATE",
                ObjectRef("OBJECT", "identity", "o", 1), Instant.EPOCH, "corr", "EXECUTED",
            )
        }
        ChainedAuditWriter(log) { Instant.EPOCH }.append(tx, tx.scope, drafts)
        assertEquals(Sha256.hex("a"), records[0].event.previousHash)
        assertEquals(records[0].event.eventHash, records[1].event.previousHash)
        records.forEach { assertEquals(ChainedAuditWriter.eventHash(it.event.draft, it.event.previousHash), it.event.eventHash) }
    }

    /** @spec SPEC-123 a) und Manipulationserkennung a) (1) */
    @Test
    fun `Stand der Regel im Ereignis nur mit Kennung und Version zugleich, beide im Hash`() {
        fun draft(id: String?, version: String?) = AuditEventDraft(
            TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "recalculation"),
            "OBJECT_UPDATE", ObjectRef("OBJECT", "identity", "o", 2), Instant.EPOCH, "corr", "EXECUTED",
            rulePackageId = id, rulePackageVersion = version,
        )
        assertThrows<IllegalArgumentException> { draft(null, "1.0.0") }
        assertThrows<IllegalArgumentException> { draft("anzeige", null) }
        val hashes = listOf(draft(null, null), draft("anzeige", "1.0.0"), draft("anzeige", "1.0.1"))
            .map { ChainedAuditWriter.eventHash(it, "h") }
        assertEquals(3, hashes.toSet().size)
    }

    private fun draft(
        occurredAt: Instant = Instant.EPOCH,
        drift: Drift? = null,
        governance: Governance? = null,
        ref: ObjectRef = ObjectRef("MAPPING", null, "kc", 1),
        outcome: String = "EXECUTED",
        reasonCode: String? = null,
        rulePackage: Pair<String, String>? = null,
    ) = AuditEventDraft(
        TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
        "DRIFT_REPORTED", ref, occurredAt, "corr", outcome, reasonCode, rulePackage?.first, rulePackage?.second,
        governance, drift,
    )

    /** @spec SPEC-123 a) und Manipulationserkennung a) (1) und (4) */
    @Test
    fun `ergänzte Audit-Inhalte werden versiegelt und unverändert übergeben`() {
        val existing = draft()
        val supplemented = listOf(
            existing.copy(action = "LIFECYCLE_CHANGE", lifecycle = LifecycleChange(
                AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
            )),
            existing.copy(action = "TENANT_CHANGE", tenantChange = TenantChange(
                TenantChangeTransition.CREATE, TenantState.ACTIVE,
            )),
            existing.copy(decisionId = UUID(0, 2)),
            existing.copy(evaluations = listOf(AuditEvaluation("policy", "1.0", matchedRuleIds = emptyList()))),
            existing.copy(action = "ALLOWLIST_CHANGE", allowlistChange =
                AllowlistChange(listOf("added"), emptyList(), emptyList())),
            existing.copy(action = "RULE_PACKAGE_CHANGE", ruleApproval =
                RuleApprovalChange(RuleApprovalTransition.RECEIVED, "1.0", "sha256:" + "a".repeat(64))),
            existing.copy(action = "AUDIT_RESTORE", chainMaintenance =
                AuditChainMaintenance(restoreId = "restore-1", gap = AuditGap(1, 2, Instant.EPOCH, Instant.EPOCH))),
            existing.copy(action = "CALCULATION_CONFIRMATION", confirmation = CalculationConfirmation("risk")),
        ) + identityChanges(existing) + sourceAndTargetChanges(existing)
        val appends = mutableListOf<AuditRecord>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
                seal(AuditHead(null, appends.lastOrNull()?.event?.eventHash)).also { appends += it }
        }
        val distinct = supplemented.mapIndexed { index, event -> event.copy(auditId = UUID(0, index + 10L)) }
        ChainedAuditWriter(log) { Instant.EPOCH }.append(tx, tx.scope, distinct)
        assertEquals(distinct, appends.map { it.event.draft })
        assertEquals(Sha256.hex("a"), appends.first().event.previousHash)
        appends.zipWithNext().forEach { (before, after) ->
            assertEquals(before.event.eventHash, after.event.previousHash)
        }
    }

    /**
     * @spec SPEC-123 a) und Manipulationserkennung a) (3)
     * @spec SPEC-352 Nr. 1 installationId statt tenantId
     */
    @Test
    fun `Richtlinienänderung trägt je Kette ihren Geltungsraum und numerische Bitlängen`() {
        val existing = draft().copy(action = "SECURITY_POLICY_RELAXED", policyChange = PolicyChange(
            PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:contract-issuer",
            PolicyChangeValue.RsaMinBits(3000), PolicyChangeValue.RsaMinBits(4096), "decision-12",
        ))
        val installation = existing.copy(tenantId = null, installationId = "contract-installation")
        val expected = mapOf(
            "parameter" to "TOKEN_RSA_MIN_BITS", "scope" to "issuer:contract-issuer",
            "previousValue" to 3000, "newValue" to 4096, "justification" to "decision-12",
        )
        val tenantContent = ChainedAuditWriter.content(existing, "previous")
        val installationContent = ChainedAuditWriter.content(installation, "previous")
        assertEquals(expected, tenantContent["policyChange"])
        assertEquals(expected, installationContent["policyChange"])
        assertEquals("a", tenantContent["tenantId"])
        assertEquals("contract-installation", installationContent["installationId"])
        assertFalse("tenantId" in installationContent)
        assertFalse("installationId" in tenantContent)
    }

    /**
     * @spec SPEC-440 Nr. 6 d)
     * @spec SPEC-123 Manipulationserkennung a) (1) bis (3)
     */
    @Test
    fun `Audit prüft alle I-JSON-Werte vor dem ersten Append eines Pakets`() {
        val max = 9_007_199_254_740_991L
        val valid = draft(ref = ObjectRef("MAPPING", null, "kc", max))
        val previous = "0".repeat(64)
        val log = RecordingAuditLog(AuditHead(UUID(0, 10), previous))
        val writer = ChainedAuditWriter(log) { Instant.EPOCH }
        writer.append(tx, tx.scope, listOf(valid))
        // Unabhängiger SHA-256-Vektor für die größte interoperable Ganzzahl als JSON-Zahl.
        val expected = "4fb78f87e7fd6746e708c7983838827e42757fbd266cc0285fd1970b26c209b7"
        assertEquals(expected, log.records.single().event.eventHash)
        val malformed = listOf(
            valid.copy(objectRef = valid.objectRef.copy(version = max + 1)),
            valid.copy(objectRef = valid.objectRef.copy(version = -max - 1)),
            valid.copy(actor = valid.actor.copy(issuer = "\uD800")),
            valid.copy(actor = valid.actor.copy(issuer = "a\uFDD0")),
            valid.copy(actor = valid.actor.copy(principalId = "a\uFDEF")),
            valid.copy(actor = valid.actor.copy(issuer = "\uFFFEa")),
            valid.copy(actor = valid.actor.copy(principalId = "a\uDBFF\uDFFF")),
            valid.copy(governance = Governance("CHANGE", before = mapOf("\uDC00" to emptyList<Long>()))),
            valid.copy(drift = Drift("target", "COUNT", count = max + 1)),
            valid.copy(action = "PSEUDONYMIZATION_RUN",
                objectRef = ObjectRef("PSEUDONYMIZATION_RUN", null, UUID(0, 3).toString(), null),
                pseudonymizationRun = AuditPseudonymizationRun(UUID(0, 3), max + 1, max + 1)),
        )
        val lower = valid.copy(
            objectRef = valid.objectRef.copy(version = -max),
            actor = valid.actor.copy(issuer = "supplementary-😀", principalId = "\uFDCF\uFDF0"),
        )
        writer.append(tx, tx.scope, listOf(lower))
        val accepted = listOf(valid, lower)
        assertEquals(accepted, log.records.map { it.event.draft })
        for (invalid in malformed) {
            val rejection = assertThrows<IllegalArgumentException> { writer.append(tx, tx.scope, listOf(valid, invalid)) }
            assertEquals(IllegalArgumentException::class, rejection::class)
            assertEquals(accepted.size, log.scopes.size)
            assertEquals(accepted, log.records.map { it.event.draft })
        }
        val legacy = valid.copy(objectRef = valid.objectRef.copy(version = max + 2))
        val legacyHash = "e35df0f2d9cd104370654073c47a84a15270b22ab19ea8e54773df4da3e02a68"
        assertEquals(legacyHash, ChainedAuditWriter.eventHash(legacy, previous))
    }

    private class RecordingAuditLog(private val head: AuditHead) : AuditLog {
        val scopes = mutableListOf<TransactionScope>()
        val records = mutableListOf<AuditRecord>()

        override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
            scopes += scope
            return seal(head).also { records += it }
        }
    }

    private fun identityChanges(existing: AuditEventDraft): List<AuditEventDraft> {
        val runId = UUID(0, 3)
        val tenantId = requireNotNull(existing.tenantId).value
        val objectRef = ObjectRef("OBJECT", "identity", runId.toString(), 1)
        return listOf(
            existing.copy(action = "ORGANISATION_CHANGE", objectRef = objectRef,
                organisation = AuditOrganisationChange("SET_MANAGER", identityId = runId)),
            existing.copy(action = "LIFECYCLE_TIME_ZONE_CHANGE",
                objectRef = ObjectRef("LIFECYCLE_SETTING", null, "time-zone", null),
                zoneChange = AuditZoneChange(ZoneId.of("Europe/Berlin"), ZoneId.of("UTC"))),
            existing.copy(action = "IDENTITY_CONTEXT_REJECTED", outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
                actor = Actor("issuer", "principal"), objectRef = ObjectRef("TENANT", null, tenantId, null),
                principalLink = AuditPrincipalLink.ContextRejected()),
            existing.copy(action = "PRINCIPAL_BOOTSTRAP_OPENING", actor = Actor("system", "operator"),
                objectRef = ObjectRef("PRINCIPAL_BOOTSTRAP", null, tenantId, null),
                principalOpening = AuditPrincipalOpening(AuditPrincipalOpeningTransition.OPENED, "opening", Instant.EPOCH)),
            existing.copy(
                action = "REIDENTIFICATION", actor = Actor("system", "provisioning-worker"),
                objectRef = ObjectRef("PROVISIONING_ORDER", null, runId.toString(), null),
                reidentification = AuditReidentification(
                    AuditReidentificationPhase.TARGET_APPLY, AuditReidentificationPurpose.TARGET_APPLY, listOf("protected"),
                ),
            ),
            existing.copy(action = "PSEUDONYMIZATION_RUN",
                objectRef = ObjectRef("PSEUDONYMIZATION_RUN", null, runId.toString(), null),
                pseudonymizationRun = AuditPseudonymizationRun(runId, 0, 1)),
            existing.copy(action = "OBJECT_UPDATE", objectRef = objectRef,
                rightsChange = AuditRightsChange(listOf("department"), emptyList())),
            existing.copy(action = "REFERENCE_REMOVAL", objectRef = ObjectRef("TARGET_REFERENCE", null, "-", null),
                outcome = "REJECTED", reasonCode = "ACCESS_DENIED", referenceRemoval = AuditReferenceRemoval("-", 1, false)),
        )
    }

    private fun sourceAndTargetChanges(existing: AuditEventDraft): List<AuditEventDraft> {
        val id = UUID(0, 3)
        val tenantId = requireNotNull(existing.tenantId).value
        val identity = ObjectRef("OBJECT", "identity", id.toString(), 1)
        return listOf(
            existing.copy(action = "OBJECT_UPDATE", actor = Actor("system", "source-scheduler"), objectRef = identity,
                source = AuditSourceChange(UUID(0, 4), id)),
            existing.copy(action = "SOURCE_RUN_CHANGE", objectRef = ObjectRef("SOURCE_RUN", null, id.toString(), null),
                sourceRun = AuditSourceRun("START", AuditSourceRunState.RUNNING)),
            existing.copy(action = "INVENTORY_RUN", objectRef = ObjectRef("INVENTORY_RUN", null, id.toString(), null),
                inventory = AuditInventory("REQUEST", "directory")),
            existing.copy(action = "TARGET_SETTING_CHANGE", objectRef = ObjectRef("TARGET_SETTING", null, "directory", null),
                targetSetting = AuditTargetSetting(false)),
            existing.copy(action = "MAPPING_CHANGE", objectRef = ObjectRef("MAPPING", null, "directory", 1),
                targetChange = AuditTargetChange("TARGET_REMOVED")),
            existing.copy(action = "OPERATOR_BINDING_CHANGE", actor = Actor("system", "operator-binding"),
                objectRef = ObjectRef("OPERATOR_BINDING", null, tenantId, null),
                bindingChange = AuditBindingChange(listOf("binding"), emptyList(), emptyList())),
            existing.copy(action = "ACCOUNT_RELEASE", actor = Actor("issuer", "principal"), objectRef = identity,
                accountRelease = AuditAccountRelease(listOf("directory"))),
            existing.copy(action = "PROCESS_STEP_SELECTION", actor = Actor("system", "process"),
                objectRef = ObjectRef("PROCESS_INSTANCE", null, id.toString(), null),
                processSelection = AuditProcessSelection("assign", AuditProcessSelection.Reason.FOREIGN_CHANGE, 1, 2,
                    ProcessDecisionBasis.Candidate.N)),
            existing.copy(action = "PROCESS_STEP_SELECTION", actor = Actor("system", "process"),
                objectRef = ObjectRef("PROCESS_INSTANCE", null, id.toString(), null),
                processSelection = AuditProcessSelection("assign", AuditProcessSelection.Reason.REJECTED_FALLBACK, 1, 2,
                    ProcessDecisionBasis.Candidate.O, rejectedCode = "OWN_ADVANTAGE_REJECTED", omitted = true)),
        )
    }

    /**
     * @spec SPEC-440 Nr. 6 d)
     * @spec SPEC-123 a)
     * @spec SPEC-352 Nr. 1
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `der übergebene Kettengeltungsraum gilt auch aus einer Installationstransaktion`() {
        val a = draft()
        val tenantB = TenantId("b")
        val b = a.copy(tenantId = tenantB)
        val scopeB = TransactionScope.Tenant(tenantB)
        val installationTx = object : Transaction {
            override val scope = TransactionScope.Installation
        }
        val log = RecordingAuditLog(AuditHead(null, null))
        val unconfigured = ChainedAuditWriter(log) { Instant.EPOCH }
        val configurationFailure = assertThrows<BlfException> {
            unconfigured.append(installationTx, TransactionScope.Installation, listOf(a))
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, configurationFailure.code)
        val writer = ChainedAuditWriter(log, "installation-a") { Instant.EPOCH }

        val installation = a.copy(tenantId = null, installationId = "installation-a")
        assertThrows<ScopeViolation> { writer.append(installationTx, scopeB, listOf(b, a)) }
        assertThrows<ScopeViolation> {
            writer.append(installationTx, TransactionScope.Installation, listOf(installation, a))
        }
        val foreign = installation.copy(auditId = UUID(0, 87), installationId = "installation-b")
        val failure = assertThrows<ScopeViolation> {
            writer.append(installationTx, TransactionScope.Installation, listOf(installation, foreign))
        }
        assertFalse(failure.message.orEmpty().contains("installation-a"))
        assertFalse(failure.message.orEmpty().contains("installation-b"))
        assertEquals(emptyList<TransactionScope>(), log.scopes)
        writer.append(installationTx, scopeB, listOf(b))
        val record = log.records.single()
        assertEquals(scopeB, log.scopes.single())
        assertEquals(b, record.event.draft)
        assertEquals(Sha256.hex(tenantB.value), record.event.previousHash)
        writer.append(installationTx, TransactionScope.Installation, listOf(installation))
        assertEquals(listOf(b, installation), log.records.map { it.event.draft })
        assertEquals(listOf(scopeB, TransactionScope.Installation), log.scopes)
    }

    /** @spec SPEC-123 Manipulationserkennung a) (1) und (2) */
    @Test
    fun `kanonischer Inhalt ohne optionale Felder gleicht dem festen Vektor, kein Schluessel ohne Wert`() {
        val without = draft()
        val canonical = "{\"action\":\"DRIFT_REPORTED\",\"actor\":{\"issuer\":\"system\"," +
            "\"principalId\":\"provisioning-worker\"},\"auditId\":\"00000000-0000-0000-0000-000000000001\"," +
            "\"correlationId\":\"corr\",\"objectRef\":{\"id\":\"kc\",\"kind\":\"MAPPING\",\"version\":1}," +
            "\"occurredAt\":\"1970-01-01T00:00:00.000Z\",\"outcome\":\"EXECUTED\",\"previousHash\":\"h\"," +
            "\"tenantId\":\"a\"}"
        assertEquals(canonical, String(CanonicalJson.bytes(ChainedAuditWriter.content(without, "h")), Charsets.UTF_8))
        assertEquals(
            "1269c091e2c81a60fa698957fead059c389a97f5f05e5f40a89ff0f167bab99d",
            ChainedAuditWriter.eventHash(without, "h"),
        )
    }

    /**
     * @spec SPEC-268 Zeitpunkte auf Millisekunden
     * @spec SPEC-123 Manipulationserkennung a) (1) bis (3)
     */
    @Test
    fun `kanonischer Inhalt mit allen Feldern gleicht dem festen Vektor, Zeit nach SPEC-268, Zahl und Kennzeichen typisiert`() {
        val full = draft(
            occurredAt = Instant.parse("2026-12-03T10:00:00.999999Z"),
            drift = Drift("kc", "OUTSIDE_MAPPING", count = 3, found = false),
            governance = Governance(
                transition = "CREATE",
                stage = 2,
                validFrom = Instant.parse("2026-12-03T10:00:00.123456Z"),
                approver = Approver("iss", "p", "i"),
                before = mapOf("approvalRequired" to false, "owners" to listOf("a\nb")),
                after = emptyMap(),
            ),
            ref = ObjectRef("MAPPING", "t", "kc", 1),
            outcome = "REJECTED",
            reasonCode = "X",
            rulePackage = "anzeige" to "1.0.0",
        )
        val canonical = "{\"action\":\"DRIFT_REPORTED\",\"actor\":{\"issuer\":\"system\"," +
            "\"principalId\":\"provisioning-worker\"},\"auditId\":\"00000000-0000-0000-0000-000000000001\"," +
            "\"correlationId\":\"corr\",\"drift\":{\"count\":3,\"finding\":\"OUTSIDE_MAPPING\",\"found\":false," +
            "\"targetId\":\"kc\"},\"governance\":{\"approver\":{\"identityId\":\"i\",\"issuer\":\"iss\"," +
            "\"principalId\":\"p\"},\"before\":{\"approvalRequired\":false,\"owners\":[\"a\\nb\"]},\"stage\":2," +
            "\"transition\":\"CREATE\",\"validFrom\":\"2026-12-03T10:00:00.123Z\"}," +
            "\"objectRef\":{\"id\":\"kc\",\"kind\":\"MAPPING\",\"typeId\":\"t\",\"version\":1}," +
            "\"occurredAt\":\"2026-12-03T10:00:00.999Z\",\"outcome\":\"REJECTED\",\"previousHash\":\"h\"," +
            "\"reasonCode\":\"X\",\"rulePackageId\":\"anzeige\",\"rulePackageVersion\":\"1.0.0\",\"tenantId\":\"a\"}"
        assertEquals(canonical, String(CanonicalJson.bytes(ChainedAuditWriter.content(full, "h")), Charsets.UTF_8))
        assertEquals(
            "657bdf65718cbebaa25fddbc9b6048e2ce5757c381773c913f7d88381cabc7b1",
            ChainedAuditWriter.eventHash(full, "h"),
        )
    }

    /** @spec SPEC-123 Manipulationserkennung a) (1) */
    @Test
    fun `drift und governance gehen in den Hash ein, jedes Feld aendert ihn`() {
        val base = draft(drift = Drift("kc", "ACCOUNT_REPLACED"))
        val variants = listOf(
            draft(),
            base,
            draft(drift = Drift("kc", "ACCOUNT_MISSING")),
            draft(drift = Drift("kc", "ACCOUNT_REPLACED", count = 1)),
            draft(drift = Drift("kc", "ACCOUNT_REPLACED", found = true)),
            draft(governance = Governance("CREATE")),
            draft(governance = Governance("END")),
            draft(governance = Governance("END", endReason = "REVOKED")),
        )
        assertEquals(variants.size, variants.map { ChainedAuditWriter.eventHash(it, "h") }.toSet().size)
    }

    /** @spec SPEC-314 Nr. 4 c) */
    @Test
    fun `before und after tragen nur JSON-Werte`() {
        val nested = mapOf("werte" to listOf("Text", 2L, mapOf("aktiv" to true)))
        val governance = Governance("CREATE", before = nested, after = nested)
        assertEquals(nested, governance.before)
        assertEquals(nested, governance.after)
        val cycle = mutableMapOf<String, Any>()
        cycle["self"] = cycle
        assertThrows<IllegalArgumentException> { Governance("CREATE", before = cycle) }
        assertThrows<IllegalArgumentException> { Governance("CREATE", before = mapOf("a" to 1.5)) }
        assertThrows<IllegalArgumentException> { Governance("CREATE", after = mapOf("a" to listOf(Any()))) }
    }
}
