package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AuditIdentityChangesTest {
    private val tenant = TenantId("t")
    private val id = UUID(0, 1)
    private val actor = Actor("iss", "p")
    private val objectRef = ObjectRef("OBJECT", "identity", id.toString(), 1)
    private val baseline = AuditEventDraft(
        tenant, id, actor, "OBJECT_UPDATE", objectRef, Instant.EPOCH, "corr", "EXECUTED",
    )
    private val sourceId = UUID(0, 2)
    private val organisation = AuditOrganisationChange("SET_MANAGER", identityId = id)
    private val zone = AuditZoneChange(ZoneId.of("Europe/Berlin"), ZoneId.of("UTC"))
    private val opening = AuditPrincipalOpening(AuditPrincipalOpeningTransition.OPENED, "opening", Instant.EPOCH)
    private val link = AuditPrincipalLink.Change(AuditPrincipalLinkTransition.LINKED, linkId = id)
    private val reidentification = AuditReidentification(
        AuditReidentificationPhase.EXECUTED, AuditReidentificationPurpose.SECURITY_INCIDENT, listOf("protected"),
    )
    private val removalEntry = AuditReferenceRemovalEntry("entry-search-value", "value-search-value")
    private val removal = AuditReferenceRemoval(
        targetId = "directory", count = 1, includeHeld = false, phase = AuditReferenceRemovalPhase.STARTED,
        keyId = "key", references = listOf(removalEntry),
    )

    /**
     * @spec SPEC-123 a)
     * @spec SPEC-352 Nr. 6
     */
    @Test
    fun `acht Feldgruppen bleiben an Mandantenkette und Audit-Aktion gebunden`() {
        val variants = listOf(
            baseline.copy(action = "ORGANISATION_CHANGE", organisation = organisation),
            baseline.copy(action = "LIFECYCLE_TIME_ZONE_CHANGE", objectRef = ref("LIFECYCLE_SETTING", "time-zone"),
                zoneChange = zone),
            baseline.copy(action = "PRINCIPAL_LINK_CHANGE", objectRef = ref("PRINCIPAL_LINK"), principalLink = link),
            baseline.copy(action = "PRINCIPAL_BOOTSTRAP_OPENING", objectRef = ref("PRINCIPAL_BOOTSTRAP", tenant.value),
                actor = Actor("system", "operator"), principalOpening = opening),
            baseline.copy(action = "REIDENTIFICATION", reidentification = reidentification),
            baseline.copy(action = "PSEUDONYMIZATION_RUN", objectRef = ref("PSEUDONYMIZATION_RUN"),
                pseudonymizationRun = AuditPseudonymizationRun(id, 1, 2)),
            baseline.copy(rightsChange = AuditRightsChange(listOf("department"), listOf("membership"))),
            baseline.copy(action = "REFERENCE_REMOVAL", objectRef = ref("TARGET_REFERENCE", "directory"),
                referenceRemoval = removal),
        )
        variants.forEach { variant ->
            assertThrows<IllegalArgumentException>(variant.action) { variant.copy(action = "AUDIT_CHECKPOINT") }
            assertThrows<IllegalArgumentException>(variant.action) {
                variant.copy(tenantId = null, installationId = "installation")
            }
        }
        assertNull(baseline.organisation)
        assertNull(baseline.referenceRemoval)
    }

    /**
     * @spec SPEC-341 Nr. 3
     * @spec SPEC-123 c)
     */
    @Test
    fun `Organisationsgruppen und Zeitzonenwechsel haben ihren eigenen Bezug`() {
        val variants = mapOf(
            "ORGANISATION_CHANGE" to organisation,
            "RESPONSIBLE_CHANGE" to AuditOrganisationChange("ASSIGN_RESPONSIBLE", identityId = id, responsibleId = sourceId),
            "RESPONSIBLE_LOST" to AuditOrganisationChange("RESPONSIBILITY_LOST", identityId = id,
                previousResponsibleId = sourceId),
            "DORMANT_LINK_CHANGE" to AuditOrganisationChange("CONFIRM", identityId = id,
                linkKind = AuditDormantLinkKind.ROLE_OWNER, linkRef = sourceId.toString()),
        )
        for ((action, change) in variants) {
            val draft = baseline.copy(action = action, organisation = change)
            assertEquals(id, draft.organisation?.identityId)
            assertThrows<IllegalArgumentException> { draft.copy(objectRef = ref("TENANT", tenant.value)) }
        }
        val zoneDraft = baseline.copy(action = "LIFECYCLE_TIME_ZONE_CHANGE", objectRef = ref("LIFECYCLE_SETTING", "time-zone"),
            zoneChange = zone)
        assertThrows<IllegalArgumentException> { zoneDraft.copy(objectRef = ref("LIFECYCLE_SETTING", "other")) }
    }

    /**
     * `linkRef` führt die Rollen-, Angebots- oder Kampagnenkennung als UUID-Text.
     *
     * @spec SPEC-341 Nr. 3 a)
     * @spec SPEC-314 Nr. 8 b)
     */
    @Test
    fun `Ruhende Stellungen und Relationen behalten ihre eigene Referenzform`() {
        val position = AuditOrganisationChange("CONFIRM", identityId = id, linkKind = AuditDormantLinkKind.REVIEWER,
            linkRef = sourceId.toString())
        val dormant = baseline.copy(action = "DORMANT_LINK_CHANGE", organisation = position)
        assertEquals(sourceId.toString(), dormant.organisation?.linkRef)
        assertThrows<IllegalArgumentException> { dormant.copy(organisation = position.copy(linkRef = "campaign-1")) }
        val denied = dormant.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
            organisation = position.copy(linkRef = null))
        assertThrows<IllegalArgumentException> { denied.copy(organisation = position.copy(linkRef = "1-2-3-4-5")) }
        val relation = position.copy(linkKind = AuditDormantLinkKind.RELATION, linkRef = null,
            relationTypeId = "identity_manager", linkSourceId = id, linkTargetId = sourceId)
        assertEquals(relation, dormant.copy(organisation = relation).organisation)
        assertThrows<IllegalArgumentException> { dormant.copy(organisation = relation.copy(linkRef = sourceId.toString())) }
        assertThrows<IllegalArgumentException> { dormant.copy(organisation = position.copy(relationTypeId = "manager")) }
        assertThrows<IllegalArgumentException> { dormant.copy(organisation = position.copy(linkRef = null)) }
        assertThrows<IllegalArgumentException> { dormant.copy(organisation = relation.copy(linkTargetId = null)) }
    }

    /** @spec SPEC-341 Nr. 3 b) */
    @Test
    fun `Eine Abweisung übernimmt keinen angestrebten Organisationsstand`() {
        val attempted = AuditOrganisationChange("MANAGED_WRITE", identityId = id)
        val denied = baseline.copy(action = "ORGANISATION_CHANGE", outcome = "REJECTED",
            reasonCode = "MANAGED_TYPE_WRITE_REJECTED", objectRef = objectRef.copy(typeId = null), organisation = attempted)
        assertEquals(attempted, denied.organisation)
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = "ACCESS_DENIED") }
        assertThrows<IllegalArgumentException> { denied.copy(organisation = attempted.copy(managerId = sourceId)) }
        assertThrows<IllegalArgumentException> { denied.copy(outcome = "EXECUTED") }
        val responsibleWrite = attempted.copy(relationTypeId = "identity_responsible", linkSourceId = id)
        assertEquals(responsibleWrite, denied.copy(action = "RESPONSIBLE_CHANGE", organisation = responsibleWrite).organisation)
        assertThrows<IllegalArgumentException> { denied.copy(organisation = responsibleWrite) }
        assertThrows<IllegalArgumentException> {
            denied.copy(action = "RESPONSIBLE_CHANGE", organisation = responsibleWrite.copy(relationTypeId = "identity_manager"))
        }
        val moving = AuditOrganisationChange("MOVE_UNIT", unitId = id, previousParentUnitId = sourceId)
        val failedMove = denied.copy(reasonCode = "ACCESS_DENIED", organisation = moving)
        assertEquals(moving, failedMove.organisation)
        assertThrows<IllegalArgumentException> { failedMove.copy(organisation = moving.copy(parentUnitId = sourceId)) }
        assertThrows<IllegalArgumentException> { failedMove.copy(organisation = moving.copy(unitId = sourceId)) }
        assertEquals(id, failedMove.copy(outcome = "EXECUTED", reasonCode = null).organisation?.unitId)
    }

    /** @spec SPEC-341 Nr. 3 b) */
    @Test
    fun `Verwalteter Schreibversuch gehört nur zur Aktion seiner bekannten Art`() {
        val attempted = AuditOrganisationChange("MANAGED_WRITE")
        val denied = baseline.copy(action = "ORGANISATION_CHANGE", outcome = "REJECTED",
            reasonCode = "MANAGED_TYPE_WRITE_REJECTED", objectRef = objectRef.copy(typeId = null), organisation = attempted)
        val unit = denied.copy(objectRef = objectRef.copy(typeId = "org_unit"), organisation = attempted.copy(unitId = id))
        assertEquals(id, unit.organisation?.unitId)
        assertThrows<IllegalArgumentException> { unit.copy(action = "RESPONSIBLE_CHANGE", objectRef = objectRef.copy(typeId = null)) }
        assertThrows<IllegalArgumentException> { unit.copy(action = "RESPONSIBLE_CHANGE", organisation = attempted) }
        assertThrows<IllegalArgumentException> {
            denied.copy(organisation = attempted.copy(relationTypeId = "account_of"))
        }
        assertThrows<IllegalArgumentException> { denied.copy(objectRef = objectRef.copy(typeId = "account_of")) }
        assertThrows<IllegalArgumentException> {
            unit.copy(organisation = attempted.copy(relationTypeId = "identity_manager"))
        }
        assertThrows<IllegalArgumentException> {
            denied.copy(objectRef = objectRef.copy(typeId = "identity_manager"),
                organisation = attempted.copy(relationTypeId = "identity_unit"))
        }
        for (relation in listOf("org_unit_parent", "identity_unit", "identity_manager")) {
            assertEquals(attempted, denied.copy(objectRef = objectRef.copy(typeId = relation)).organisation)
        }
        val responsible = objectRef.copy(typeId = "identity_responsible")
        assertEquals(attempted, denied.copy(action = "RESPONSIBLE_CHANGE", objectRef = responsible).organisation)
        assertThrows<IllegalArgumentException> { denied.copy(objectRef = responsible) }
    }

    /** @spec SPEC-349 Nr. 3 a) und c) */
    @Test
    fun `Zuordnungsabweisung ohne Zeile und Identitätskontextabweisung nutzen verschiedene Formen`() {
        val denied = baseline.copy(
            action = "PRINCIPAL_LINK_CHANGE", outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
            objectRef = ref("TENANT", tenant.value),
            principalLink = AuditPrincipalLink.Change(AuditPrincipalLinkTransition.REQUESTED),
        )
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = null) }
        val context = denied.copy(action = "IDENTITY_CONTEXT_REJECTED", principalLink = AuditPrincipalLink.ContextRejected(id))
        assertEquals(id, (context.principalLink as AuditPrincipalLink.ContextRejected).identityId)
        assertThrows<IllegalArgumentException> { context.copy(reasonCode = "PRINCIPAL_LINK_INVALID") }
        assertThrows<IllegalArgumentException> { context.copy(actor = Actor("system", "worker")) }
        assertThrows<IllegalArgumentException> { context.copy(principalLink = denied.principalLink) }
    }

    /** @spec SPEC-349 Nr. 3 a) */
    @Test
    fun `Endzustände von Zuordnungen schützen Principal-Angaben und Fristübergänge nennen ihren Auslöser`() {
        for (transition in listOf(AuditPrincipalLinkTransition.DETACHED, AuditPrincipalLinkTransition.REJECTED,
            AuditPrincipalLinkTransition.WITHDRAWN, AuditPrincipalLinkTransition.EXPIRED, AuditPrincipalLinkTransition.LAPSED)) {
            assertThrows<IllegalArgumentException> { link.copy(transition = transition, issuer = "iss") }
            assertThrows<IllegalArgumentException> { link.copy(transition = transition, principalId = "p") }
        }
        val scheduled = baseline.copy(
            action = "PRINCIPAL_LINK_CHANGE", objectRef = ref("PRINCIPAL_CHANGE_REQUEST"),
            principalLink = AuditPrincipalLink.Change(AuditPrincipalLinkTransition.EXPIRED, requestId = id),
            actor = Actor("system", "principal-link-scheduler"),
        )
        assertThrows<IllegalArgumentException> { scheduled.copy(actor = actor) }
        assertThrows<IllegalArgumentException> { scheduled.copy(outcome = "VERIFIED") }
    }

    /** @spec SPEC-349 Nr. 3 b) */
    @Test
    fun `Bootstrap-Abweisung und Restore-Schließung behalten den Bezug des Mandanten`() {
        val denied = baseline.copy(action = "PRINCIPAL_BOOTSTRAP_OPENING", outcome = "REJECTED",
            actor = Actor("system", "operator"), objectRef = ref("PRINCIPAL_BOOTSTRAP", tenant.value),
            principalOpening = opening)
        val closed = denied.copy(outcome = "EXECUTED", actor = Actor("system", "restore"),
            principalOpening = opening.copy(transition = AuditPrincipalOpeningTransition.CLOSED))
        assertThrows<IllegalArgumentException> { closed.copy(principalOpening = opening) }
        assertThrows<IllegalArgumentException> { closed.copy(outcome = "VERIFIED") }
        assertThrows<IllegalArgumentException> { denied.copy(objectRef = ref("PRINCIPAL_BOOTSTRAP", "other")) }
    }

    /**
     * Die vier fachlichen Phasen können eine Freigabe führen, die beiden technischen Phasen nicht.
     *
     * @spec SPEC-239 Nr. 5 und Nr. 7 b)
     * @spec SPEC-239 Nr. 2 und Nr. 7 (Systemkontext der technischen Phasen)
     */
    @Test
    fun `Rückführung bindet Zweck und Bezug an die Phase und zählt Objekte allein bei Migration`() {
        val rejectedGrant = baseline.copy(action = "REIDENTIFICATION",
            reidentification = reidentification.copy(phase = AuditReidentificationPhase.REJECTED))
        val target = rejectedGrant.copy(
            objectRef = ref("PROVISIONING_ORDER"), actor = Actor("system", "provisioning-worker"),
            reidentification = reidentification.copy(
                phase = AuditReidentificationPhase.TARGET_APPLY, purpose = AuditReidentificationPurpose.TARGET_APPLY,
            ),
        )
        val migration = rejectedGrant.copy(
            objectRef = ref("PSEUDONYMIZATION_RUN"), actor = Actor("system", "pseudonymization-run"),
            reidentification = reidentification.copy(
                phase = AuditReidentificationPhase.MIGRATION, purpose = AuditReidentificationPurpose.MIGRATION,
                objectCount = 0,
            ),
        )
        assertThrows<IllegalArgumentException> { rejectedGrant.copy(outcome = "REJECTED") }
        assertThrows<IllegalArgumentException> { target.copy(objectRef = objectRef) }
        assertThrows<IllegalArgumentException> { target.copy(actor = actor) }
        assertThrows<IllegalArgumentException> { migration.copy(actor = actor) }
        listOf(target, migration).forEach { technical ->
            val change = requireNotNull(technical.reidentification)
            assertThrows<IllegalArgumentException> { change.copy(grantId = id) }
        }
        val business = listOf(
            AuditReidentificationPhase.REQUESTED, AuditReidentificationPhase.APPROVED,
            AuditReidentificationPhase.REJECTED, AuditReidentificationPhase.EXECUTED,
        )
        for (phase in business) {
            assertEquals(id, reidentification.copy(phase = phase, grantId = id).grantId)
        }
        assertThrows<IllegalArgumentException> { reidentification.copy(purpose = AuditReidentificationPurpose.MIGRATION) }
        assertThrows<IllegalArgumentException> { reidentification.copy(objectCount = 1) }
        assertEquals(0L, migration.reidentification?.objectCount)
        assertThrows<IllegalArgumentException> {
            migration.copy(outcome = "REJECTED", reasonCode = "PSEUDONYMIZATION_UNAVAILABLE")
        }
    }

    /**
     * @spec SPEC-241 Nr. 2 c)
     * @spec SPEC-484 Nr. 4
     */
    @Test
    fun `Lauf-Fortschritt gehört zum bezeichneten Lauf und kann bei Abweisung fehlen`() {
        val running = baseline.copy(action = "PSEUDONYMIZATION_RUN", objectRef = ref("PSEUDONYMIZATION_RUN"),
            outcome = "RESUMED", pseudonymizationRun = AuditPseudonymizationRun(id, 0, 1))
        assertThrows<IllegalArgumentException> {
            running.copy(pseudonymizationRun = AuditPseudonymizationRun(UUID(0, 2), 0, 1))
        }
        assertThrows<IllegalArgumentException> { running.copy(outcome = "VERIFIED") }
        assertThrows<IllegalArgumentException> { running.copy(outcome = "PERMANENT_FAILURE") }
        assertThrows<IllegalArgumentException> { running.copy(outcome = "DISCARDED") }
        val denied = running.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", pseudonymizationRun = null)
        assertNull(denied.pseudonymizationRun)
        val denialWithProgress = denied.copy(pseudonymizationRun = running.pseudonymizationRun)
        assertThrows<IllegalArgumentException> { denialWithProgress.copy(reasonCode = null) }
        val quarantined = running.copy(outcome = "QUARANTINED", reasonCode = "PSEUDONYMIZATION_UNAVAILABLE")
        assertEquals("PSEUDONYMIZATION_UNAVAILABLE", quarantined.reasonCode)
        val exhausted = quarantined.copy(reasonCode = "RECALCULATION_ATTEMPTS_EXHAUSTED")
        assertEquals("RECALCULATION_ATTEMPTS_EXHAUSTED", exhausted.reasonCode)
        assertThrows<IllegalArgumentException> { quarantined.copy(reasonCode = null) }
        assertThrows<IllegalArgumentException> { quarantined.copy(reasonCode = "interner Fehler: private Angabe") }
        assertThrows<IllegalArgumentException> { quarantined.copy(reasonCode = "INTERNAL_PROVIDER_DETAIL") }
        assertThrows<IllegalArgumentException> { quarantined.copy(pseudonymizationRun = null) }
    }

    /**
     * Die Abweisung hält den Systemakteur fest. Beginn und Abschluss schließen ihn aus.
     *
     * @spec SPEC-501 Nr. 7 a), b) und d) Akteur, Anzahl und Abweisung ohne Suchwerte
     */
    @Test
    fun `Verweisentfernung unterscheidet Abschluss und Abweisung ohne Suchwerte`() {
        val start = baseline.copy(action = "REFERENCE_REMOVAL", objectRef = ref("TARGET_REFERENCE", "directory"),
            referenceRemoval = removal)
        val completed = removal.copy(phase = AuditReferenceRemovalPhase.COMPLETED,
            references = listOf(removalEntry.copy(attribute = "member", outcome = AuditReferenceRemovalOutcome.REMOVED)))
        assertEquals(completed, start.copy(referenceRemoval = completed).referenceRemoval)
        val system = Actor("system", "worker")
        assertThrows<IllegalArgumentException> { start.copy(actor = system) }
        assertThrows<IllegalArgumentException> { start.copy(referenceRemoval = completed, actor = system) }
        assertThrows<IllegalArgumentException> { removal.copy(count = 0) }
        assertThrows<IllegalArgumentException> { completed.copy(count = 0) }
        val notRemoved = removalEntry.copy(outcome = AuditReferenceRemovalOutcome.NOT_FOUND)
        assertEquals(0L, completed.copy(count = 0, references = listOf(notRemoved)).count)
        assertThrows<IllegalArgumentException> { removal.copy(phase = AuditReferenceRemovalPhase.COMPLETED) }
        assertThrows<IllegalArgumentException> { removal.copy(keyId = null) }
        assertThrows<IllegalArgumentException> { start.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED") }
        val denied = start.copy(
            outcome = "REJECTED", reasonCode = "ACCESS_DENIED", actor = system, objectRef = ref("TARGET_REFERENCE", "-"),
            referenceRemoval = AuditReferenceRemoval("-", 1, false),
        )
        assertEquals(system, denied.actor)
        assertNull(denied.referenceRemoval?.references)
    }

    /**
     * Der Fall prüft `rightsChange` an `AUDIT_RESTORE`; ein Restore ändert keinen rechterelevanten Wert.
     *
     * @spec SPEC-123 a)
     */
    @Test
    fun `Restore-Marker trägt keine Rechteänderung`() {
        val restore = baseline.copy(
            action = "AUDIT_RESTORE", objectRef = ref("AUDIT_CHAIN", tenant.value),
            chainMaintenance = AuditChainMaintenance(restoreId = "restore", gap = AuditGap(1, 2, Instant.EPOCH, Instant.EPOCH)),
        )
        val rightsChange = AuditRightsChange(listOf("department"), emptyList())
        assertThrows<IllegalArgumentException> { restore.copy(rightsChange = rightsChange) }
    }

    /**
     * Kein Satz der Spezifikation nennt die JVM-Konstruktoren dieses Typs. `make port-signaturen-check` hält allein
     * den Quelltext und ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage.
     */
    @Test
    fun `frühere JVM-Konstruktoren und beide neuen Defaultmasken bleiben aufrufbar`() {
        val types = arrayOf(
            TenantId::class.java, UUID::class.java, Actor::class.java, String::class.java, ObjectRef::class.java,
            Instant::class.java, String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Governance::class.java, Drift::class.java, String::class.java, LifecycleChange::class.java,
            PolicyChange::class.java, TenantChange::class.java, List::class.java, UUID::class.java,
            AllowlistChange::class.java, RuleApprovalChange::class.java, AuditDecisionJustification::class.java,
            AuditDecisionJustification::class.java, AuditChainMaintenance::class.java, IssuerRejectionSummary::class.java,
            CalculationConfirmation::class.java,
        )
        val draft = AuditEventDraft::class.java
        val required = arrayOf(tenant, id, actor, baseline.action, objectRef, Instant.EPOCH, "corr", "EXECUTED")
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        for (size in listOf(13, 17, 26)) {
            val signature = types.copyOfRange(0, size)
            val arguments = Array<Any?>(size) { required.getOrNull(it) }
            assertEquals(baseline, draft.getConstructor(*signature).newInstance(*arguments))
            if (size > 13) {
                val defaultConstructor = draft.getConstructor(*signature, Int::class.javaPrimitiveType!!, marker)
                assertTrue(defaultConstructor.isSynthetic)
                assertEquals(baseline, defaultConstructor.newInstance(*arguments, -256, null))
            }
        }
        val current = draft.getConstructor(
            *previousIdentitySignature(types),
            Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!, marker,
        )
        val rights = AuditRightsChange(listOf("attribute"), emptyList())
        val arguments = Array<Any?>(34) { required.getOrNull(it) }
        arguments[31] = AuditPseudonymizationRun(id, 0, 1)
        arguments[32] = rights
        arguments[33] = removal
        assertTrue(current.isSynthetic)
        assertEquals(baseline.copy(rightsChange = rights), current.newInstance(*arguments, -256, 2, null))
        val historical = draft.getConstructor(*previousIdentitySignature(types))
        arguments[31] = null
        arguments[33] = null
        assertEquals(baseline.copy(rightsChange = rights), historical.newInstance(*arguments))
        val positional = AuditEventDraft(
            tenant, id, actor, baseline.action, objectRef, Instant.EPOCH, "corr", "EXECUTED",
            null, null, null, null, null, null, null, null, null, null, null, null,
            null, null, null, null, null, null, null, null, null, null, null, null, rights, null,
        )
        assertEquals(baseline.copy(rightsChange = rights), positional)
    }

    private fun previousIdentitySignature(types: Array<out Class<*>>): Array<Class<*>> = arrayOf(
        *types, AuditOrganisationChange::class.java, AuditZoneChange::class.java, AuditPrincipalLink::class.java,
        AuditPrincipalOpening::class.java, AuditReidentification::class.java, AuditPseudonymizationRun::class.java,
        AuditRightsChange::class.java, AuditReferenceRemoval::class.java,
    )

    private fun ref(kind: String, key: String = id.toString()) = ObjectRef(kind, null, key, null)
}
