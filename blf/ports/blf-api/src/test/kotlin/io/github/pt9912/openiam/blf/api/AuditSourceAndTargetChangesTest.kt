package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AuditSourceAndTargetChangesTest {
    private val tenant = TenantId("audit-tenant")
    private val id = UUID(0, 1)
    private val sourceId = UUID(0, 2)
    private val runId = UUID(0, 3)
    private val actor = Actor("issuer", "principal")
    private val baseline = AuditEventDraft(
        tenant, id, actor, "OBJECT_UPDATE", ref("OBJECT"), Instant.EPOCH, "corr", "EXECUTED",
    )
    private val source = AuditSourceChange(sourceId, runId, Actor("issuer", "release-principal"))
    private val holdReason = AuditSourceHoldReason(AuditSourceHoldReasonCode.LOSS_THRESHOLD, 6, 10, 50, 5)
    private val counts = listOf(
        "CREATED", "CHANGED", "UNCHANGED", "REJECTED", "MISSING", "EXITED", "EXIT_PENDING",
        "INVALID", "CORRELATION_MISSING", "DUPLICATE", "AMBIGUOUS", "BLOCKED", "IDENTITY_KIND", "OTHER_SOURCE",
        "UNIT_REFERENCE", "MANAGER_REFERENCE", "CONFLICT",
        "LINKED", "HELD_BACK", "DATE_NOT_APPLIED", "STILL_DELIVERED", "EXIT_APPLIED",
    ).associateWith { if (it == "MISSING") 6L else 0L }
    private val sourceRun = AuditSourceRun("HOLD", AuditSourceRunState.HELD, listOf(holdReason), counts)
    private val inventory = AuditInventory("REQUEST", "directory")
    private val setting = AuditTargetSetting(false)
    private val releasedField = AuditReleasedField("employee", "department")
    private val target = AuditTargetChange("PROPOSE", changeId = id, state = "PENDING", releasedFields = listOf(releasedField))
    private val singleHolder = AuditSingleHolderChange(
        "binding", "directory", "User", AuditSingleHolderTransition.DECLARED, "record/42",
    )
    private val binding = AuditBindingChange(listOf("binding"), emptyList(), emptyList(), listOf(singleHolder))
    private val release = AuditAccountRelease(listOf("directory"))

    /**
     * @spec SPEC-123 a)
     * @spec SPEC-352 Nr. 6
     */
    @Test
    fun `jede Audit-Gruppe prüft Mandantenkette und Aktion unabhängig`() {
        val variants = listOf(
            baseline.copy(source = source),
            baseline.copy(action = "SOURCE_RUN_CHANGE", objectRef = ref("SOURCE_RUN", runId), sourceRun = sourceRun),
            baseline.copy(action = "INVENTORY_RUN", objectRef = ref("INVENTORY_RUN", runId), inventory = inventory),
            baseline.copy(action = "TARGET_SETTING_CHANGE", objectRef = ObjectRef("TARGET_SETTING", null, "directory", null),
                targetSetting = setting),
            baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), targetChange = target),
            baseline.copy(action = "OPERATOR_BINDING_CHANGE", objectRef = bindingRef(), bindingChange = binding),
            baseline.copy(action = "ACCOUNT_RELEASE", accountRelease = release),
        )
        variants.forEach { variant ->
            assertThrows<IllegalArgumentException>(variant.action) { variant.copy(action = "AUDIT_CHECKPOINT") }
            assertThrows<IllegalArgumentException>(variant.action) {
                variant.copy(tenantId = null, installationId = "installation")
            }
        }
    }

    /** @spec SPEC-366 Nr. 3 a) */
    @Test
    fun `Quellenherkunft stimmt mit den separat erfassten Quellenkennungen überein`() {
        val organisation = AuditOrganisationChange("SET_MANAGER", identityId = id, sourceId = sourceId)
        val organisationDraft = baseline.copy(action = "ORGANISATION_CHANGE", organisation = organisation, source = source)
        val lifecycle = LifecycleChange(
            AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
            sourceId = sourceId.toString(),
        )
        val lifecycleDraft = baseline.copy(action = "LIFECYCLE_CHANGE", lifecycle = lifecycle, source = source)

        assertEquals(Actor("issuer", "release-principal"), organisationDraft.source?.releasedBy)
        assertEquals(source, organisationDraft.source)
        assertEquals(source, lifecycleDraft.source)
        assertEquals(source, organisationDraft.copy(actor = Actor("system", "source-scheduler")).source)
        assertThrows<IllegalArgumentException> { organisationDraft.copy(source = source.copy(sourceId = runId)) }
        assertThrows<IllegalArgumentException> { lifecycleDraft.copy(source = source.copy(sourceId = runId)) }
        assertThrows<IllegalArgumentException> { organisationDraft.copy(actor = Actor("system", "provisioning-worker")) }
    }

    /**
     * @spec SPEC-366 Nr. 3 c) und d)
     * @spec SPEC-359 Nr. 10 b)
     */
    @Test
    fun `Quellenlauf bindet Laufreferenz und die Zahlen zum Anhaltegrund`() {
        val draft = baseline.copy(action = "SOURCE_RUN_CHANGE", objectRef = ref("SOURCE_RUN", runId), sourceRun = sourceRun)
        assertEquals(6L, draft.sourceRun?.counts?.get("MISSING"))
        assertThrows<IllegalArgumentException> { draft.copy(objectRef = ref("OBJECT")) }
        assertThrows<IllegalArgumentException> { draft.copy(objectRef = ObjectRef("SOURCE_RUN", null, "not-a-uuid", null)) }
        assertThrows<IllegalArgumentException> { draft.copy(outcome = "REJECTED") }
        assertThrows<IllegalArgumentException> { draft.copy(sourceRun = sourceRun.copy(state = AuditSourceRunState.RUNNING)) }
        assertThrows<IllegalArgumentException> { draft.copy(sourceRun = sourceRun.copy(holdReasons = null)) }
        assertThrows<IllegalArgumentException> { draft.copy(sourceRun = sourceRun.copy(counts = null)) }
        assertThrows<IllegalArgumentException> {
            draft.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED")
        }
        val denied = draft.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
            sourceRun = AuditSourceRun("RELEASE", AuditSourceRunState.HELD))
        assertEquals(AuditSourceRunState.HELD, denied.sourceRun?.state)
        assertThrows<IllegalArgumentException> { draft.copy(action = "SOURCE_VALUES_READ") }
        assertNull(draft.copy(action = "SOURCE_VALUES_READ", sourceRun = null).sourceRun)
        assertEquals(0L, draft.sourceRun?.counts?.get("CREATED"))
        assertThrows<IllegalArgumentException> { sourceRun.copy(counts = counts + ("MISSING" to -1L)) }
        assertThrows<IllegalArgumentException> { sourceRun.copy(counts = counts - "CREATED") }
        assertThrows<IllegalArgumentException> { sourceRun.copy(counts = counts + ("employee@example.test" to 1L)) }
        assertThrows<IllegalArgumentException> { holdReason.copy(affected = -1) }
    }

    /** @spec SPEC-366 Nr. 3 e) */
    @Test
    fun `Bestandsaufnahme unterscheidet Lauf Identität und Kontoausnahme`() {
        val run = baseline.copy(action = "INVENTORY_RUN", objectRef = ref("INVENTORY_RUN", runId), inventory = inventory)
        val identity = run.copy(action = "INVENTORY_ACTION", objectRef = ref("OBJECT"),
            inventory = inventory.copy(transition = "ASSIGNED", identityId = id))
        val exception = run.copy(action = "INVENTORY_ACTION", objectRef = ref("ACCOUNT_EXEMPTION"),
            inventory = inventory.copy(transition = "EXEMPTED", exemptionId = id))

        assertEquals(id, identity.inventory?.identityId)
        assertEquals(id, exception.inventory?.exemptionId)
        assertThrows<IllegalArgumentException> { run.copy(objectRef = ref("OBJECT")) }
        val assignment = requireNotNull(identity.inventory)
        val exemption = requireNotNull(exception.inventory)
        assertThrows<IllegalArgumentException> { identity.copy(inventory = assignment.copy(identityId = runId)) }
        assertThrows<IllegalArgumentException> { identity.copy(inventory = assignment.copy(exemptionId = id)) }
        assertThrows<IllegalArgumentException> { identity.copy(inventory = assignment.copy(identityId = null)) }
        assertThrows<IllegalArgumentException> { exception.copy(inventory = exemption.copy(exemptionId = runId)) }
        assertThrows<IllegalArgumentException> { run.copy(inventory = inventory.copy(transition = "ASSIGNED")) }
        val denied = run.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", inventory = null)
        assertNull(denied.inventory)
    }

    /** @spec SPEC-366 Nr. 3 e) · SPEC-364 Nr. 7 a) Handelnde und Ausgang der Übergänge einer Ausnehmung */
    @Test
    fun `Übergänge aus der Ablage nennen das System und Ausnehmen und Aufheben einen Principal`() {
        fun transition(name: String, by: Actor, outcome: String = "EXECUTED") = baseline.copy(action = "INVENTORY_ACTION",
            objectRef = ref("ACCOUNT_EXEMPTION"), actor = by, outcome = outcome,
            reasonCode = if (outcome == "EXECUTED") null else "ACCESS_DENIED",
            inventory = AuditInventory(name, "directory", exemptionId = id))
        val system = Actor("system", "bootstrap")

        for (name in listOf("RESTORED", "SUPPLEMENTED", "END_RESTORED")) {
            assertEquals(name, transition(name, system).inventory?.transition)
            assertThrows<IllegalArgumentException> { transition(name, actor) }
            assertThrows<IllegalArgumentException> { transition(name, system, "REJECTED") }
            assertThrows<IllegalArgumentException> { transition(name, system).copy(objectRef = ref("OBJECT")) }
        }
        for (name in listOf("EXEMPTED", "LIFTED")) {
            assertEquals(name, transition(name, actor).inventory?.transition)
            assertThrows<IllegalArgumentException> { transition(name, system) }
        }
        assertEquals("EXPIRED", transition("EXPIRED", Actor("system", "exemption-scheduler")).inventory?.transition)
    }

    /**
     * @spec SPEC-366 Nr. 3 e)
     * @spec SPEC-365 Nr. 5 f)
     */
    @Test
    fun `Ersetztes Konto nennt Identität Suchwert und bestätigenden Principal`() {
        val searchValue = AuditAccountSearchValue(ByteArray(32) { it.toByte() })
        val replaced = AuditInventory("REPLACED", "directory", identityId = id, accountRef = searchValue)
        val confirmed = baseline.copy(action = "INVENTORY_ACTION", inventory = replaced)
        val system = Actor("system", "inventory-worker")
        val denied = confirmed.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", actor = system,
            inventory = replaced.copy(accountRef = null))

        assertEquals(searchValue, confirmed.inventory?.accountRef)
        assertEquals("ACCESS_DENIED", denied.reasonCode)
        assertThrows<IllegalArgumentException> { confirmed.copy(action = "INVENTORY_RUN", objectRef = ref("INVENTORY_RUN")) }
        assertThrows<IllegalArgumentException> { confirmed.copy(objectRef = ref("ACCOUNT_EXEMPTION")) }
        assertThrows<IllegalArgumentException> { confirmed.copy(inventory = replaced.copy(accountRef = null)) }
        assertThrows<IllegalArgumentException> { confirmed.copy(actor = system) }
    }

    /**
     * Die getrennten Puffer für Ein- und Ausgabe gelten so im Code; die Stelle nennt die 32 Bytes des Suchwerts.
     *
     * @spec SPEC-366 Nr. 3 e)
     */
    @Test
    fun `Suchwert bleibt nach Änderungen am Eingabe- und Ausgabepuffer gleich`() {
        val input = ByteArray(32) { it.toByte() }
        val expected = input.copyOf()
        val searchValue = AuditAccountSearchValue(input)
        val draft = inventory.copy(accountRef = searchValue)
        input.fill(0)
        requireNotNull(draft.accountRef).toByteArray().fill(42)

        assertArrayEquals(expected, searchValue.toByteArray())
        val loaded = AuditAccountSearchValue(expected)
        assertEquals(loaded, searchValue)
        assertEquals(loaded.hashCode(), searchValue.hashCode())
        assertEquals(draft, draft.copy(accountRef = loaded))
        assertThrows<IllegalArgumentException> { AuditAccountSearchValue(ByteArray(31)) }
        assertThrows<IllegalArgumentException> { AuditAccountSearchValue(ByteArray(33)) }
    }

    /**
     * @spec SPEC-408 Nr. 9
     * @spec SPEC-366 Nr. 3 b)
     */
    @Test
    fun `Zieleinstellung und Abbildung tragen die zugehörigen Feldgruppen`() {
        val mapped = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), targetChange = target)
        val settingRef = ObjectRef("TARGET_SETTING", null, "directory", null)
        val enabled = baseline.copy(action = "TARGET_SETTING_CHANGE", objectRef = settingRef, targetSetting = setting,
            targetChange = AuditTargetChange("DISABLE"))

        assertEquals(listOf(releasedField), mapped.targetChange?.releasedFields)
        assertEquals(false, enabled.targetSetting?.enabled)
        assertThrows<IllegalArgumentException> { enabled.copy(objectRef = mappingRef(), targetChange = null) }
        assertThrows<IllegalArgumentException> { mapped.copy(objectRef = settingRef) }
        val unknownVersion = mappingRef().copy(version = null)
        assertThrows<IllegalArgumentException> { mapped.copy(objectRef = unknownVersion) }
        assertEquals("ACCESS_DENIED", mapped.copy(objectRef = unknownVersion, outcome = "REJECTED",
            reasonCode = "ACCESS_DENIED", targetChange = target.copy(releasedFields = null)).reasonCode)
        assertThrows<IllegalArgumentException> {
            mapped.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED")
        }
        assertThrows<IllegalArgumentException> { enabled.copy(targetChange = target) }
        val removed = AuditTargetChange("TARGET_REMOVED", changeId = id, state = "EXPIRED")
        assertEquals(removed, enabled.copy(targetChange = removed).targetChange)
        assertEquals(removed, mapped.copy(targetChange = removed).targetChange)
    }

    /**
     * Dass jeder andere Ausgang als `EXECUTED` und `REJECTED` abgewiesen wird, gilt so im Code; Nr. 3 c) nennt
     * allein `REJECTED`.
     *
     * @spec SPEC-366 Nr. 3 c)
     */
    @Test
    fun `Quellenlauf Bestandsaufnahme und gewöhnliche Zielaktionen prüfen ihre Ergebnisse`() {
        val settingRef = ObjectRef("TARGET_SETTING", null, "directory", null)
        val ordinary = listOf(
            baseline.copy(action = "SOURCE_RUN_CHANGE", objectRef = ref("SOURCE_RUN", runId), sourceRun = sourceRun),
            baseline.copy(action = "INVENTORY_RUN", objectRef = ref("INVENTORY_RUN", runId), inventory = inventory),
            baseline.copy(action = "INVENTORY_ACTION", inventory = inventory.copy(transition = "ASSIGNED", identityId = id)),
            baseline.copy(action = "TARGET_SETTING_CHANGE", objectRef = settingRef, targetSetting = setting),
            baseline.copy(action = "TARGET_SETTING_CHANGE", objectRef = settingRef,
                targetChange = AuditTargetChange("DISABLE")),
            baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), targetChange = target),
            baseline.copy(action = "OPERATOR_BINDING_CHANGE", objectRef = bindingRef(), bindingChange = binding),
        )
        ordinary.forEach { valid ->
            assertEquals("EXECUTED", valid.outcome)
            val denied = valid.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
                sourceRun = valid.sourceRun?.copy(holdReasons = null, counts = null),
                targetChange = valid.targetChange?.copy(releasedFields = null))
            assertEquals("ACCESS_DENIED", denied.reasonCode)
            assertThrows<IllegalArgumentException>(valid.action) { valid.copy(outcome = "REJECTED") }
            listOf("VERIFIED", "PERMANENT_FAILURE", "fixture-outcome").forEach { unrelated ->
                assertThrows<IllegalArgumentException>(valid.action) { valid.copy(outcome = unrelated) }
            }
        }
    }

    /** @spec SPEC-408 Nr. 9 a) und d) */
    @Test
    fun `Ausgeführtes APPROVE trägt die Kennung der Neuableitung`() {
        val details = AuditTargetChange("APPROVE", changeId = id, derivationId = runId, state = "APPLIED",
            releasedFields = listOf(releasedField))
        val approved = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), targetChange = details)
        val noDerivation = details.copy(derivationId = null)
        val unchanged = noDerivation.copy(state = "PENDING", releasedFields = null)
        val denied = approved.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", targetChange = unchanged)

        assertEquals(runId, approved.targetChange?.derivationId)
        assertEquals(unchanged, denied.targetChange)
        assertThrows<IllegalArgumentException> { approved.copy(targetChange = details.copy(state = "PENDING")) }
        assertThrows<IllegalArgumentException> { approved.copy(targetChange = noDerivation) }
    }

    /** @spec SPEC-408 Nr. 9 c) */
    @Test
    fun `Neuableitung bindet Fehleintrag und Wiederaufnahme an das Ereignis`() {
        val failed = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), outcome = "QUARANTINED",
            reasonCode = "TARGET_DERIVATION_FAILED",
            targetChange = AuditTargetChange("DERIVATION_FAILED", derivationId = runId, subjectId = id, state = "QUARANTINED"))
        val resumed = failed.copy(outcome = "RESUMED", reasonCode = null,
            targetChange = AuditTargetChange("RESUMED", derivationId = runId, state = "RUNNING"))
        val resumedSetting = resumed.copy(action = "TARGET_SETTING_CHANGE", targetSetting = setting,
            objectRef = ObjectRef("TARGET_SETTING", null, "directory", null))
        val denied = failed.copy(outcome = "REJECTED", reasonCode = "FOUR_EYES_VIOLATION",
            targetChange = AuditTargetChange("RESUME_DERIVATION", derivationId = runId, subjectId = id,
                state = "QUARANTINED"))

        assertEquals(runId, resumedSetting.targetChange?.derivationId)
        assertEquals(id, denied.targetChange?.subjectId)
        val failureDetails = requireNotNull(failed.targetChange)
        assertThrows<IllegalArgumentException> { failed.copy(targetChange = failureDetails.copy(derivationId = null)) }
        assertThrows<IllegalArgumentException> { failed.copy(targetChange = failureDetails.copy(subjectId = null)) }
        assertThrows<IllegalArgumentException> { failed.copy(outcome = "EXECUTED") }
        assertThrows<IllegalArgumentException> { failed.copy(reasonCode = "ACCESS_DENIED") }
        assertThrows<IllegalArgumentException> { failed.copy(targetChange = failureDetails.copy(state = "RUNNING")) }
        assertThrows<IllegalArgumentException> {
            resumed.copy(targetChange = resumed.targetChange?.copy(subjectId = id))
        }
        assertThrows<IllegalArgumentException> { resumed.copy(targetChange = AuditTargetChange("RESUMED")) }
        assertThrows<IllegalArgumentException> { resumed.copy(outcome = "EXECUTED") }
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = null) }
    }

    /** @spec SPEC-408 Nr. 9 d) */
    @Test
    fun `Abgewiesene Zielaktionen halten nur den bekannten Stand ihres Datensatzes`() {
        val attempt = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(),
            outcome = "REJECTED", reasonCode = "ACCESS_DENIED")
        val proposal = AuditTargetChange("PROPOSE", changeId = id, state = "PENDING")
        assertEquals(proposal, attempt.copy(targetChange = proposal).targetChange)
        assertThrows<IllegalArgumentException> { attempt.copy(targetChange = proposal.copy(derivationId = runId)) }
        assertThrows<IllegalArgumentException> { attempt.copy(targetChange = proposal.copy(state = "RUNNING")) }
        assertThrows<IllegalArgumentException> { attempt.copy(targetChange = proposal.copy(changeId = null)) }
        val resume = AuditTargetChange("RESUME_DERIVATION", derivationId = runId, state = "SUPERSEDED")
        assertEquals(resume, attempt.copy(targetChange = resume).targetChange)
        assertThrows<IllegalArgumentException> { attempt.copy(targetChange = resume.copy(state = "PENDING")) }
        assertThrows<IllegalArgumentException> { attempt.copy(targetChange = resume.copy(derivationId = null)) }
        val early = AuditTargetChange("RESUME_DERIVATION")
        assertEquals(early, attempt.copy(targetChange = early).targetChange)
    }

    /**
     * @spec SPEC-357 Nr. 2 und Nr. 7 a)
     * @spec SPEC-366 Nr. 3 b)
     */
    @Test
    fun `Bindungsänderung bindet Kennungen und Verweis an fachliche Erklärung`() {
        val draft = baseline.copy(action = "OPERATOR_BINDING_CHANGE", objectRef = bindingRef(), bindingChange = binding)
        val withdrawn = singleHolder.copy(change = AuditSingleHolderTransition.WITHDRAWN, justification = null)
        val changed = singleHolder.copy(change = AuditSingleHolderTransition.CHANGED, objectClass = "entity")
        assertEquals(listOf(withdrawn, changed),
            draft.copy(bindingChange = binding.copy(singleHolder = listOf(withdrawn, changed))).bindingChange?.singleHolder)
        assertThrows<IllegalArgumentException> { draft.copy(objectRef = bindingRef().copy(id = "other-tenant")) }
        assertThrows<IllegalArgumentException> { binding.copy(added = listOf("space forbidden")) }
        assertThrows<IllegalArgumentException> { binding.copy(removed = listOf("")) }
        assertThrows<IllegalArgumentException> { binding.copy(changed = listOf("a".repeat(65))) }
        assertEquals(listOf("a".repeat(64)), binding.copy(changed = listOf("a".repeat(64))).changed)
        assertThrows<IllegalArgumentException> { singleHolder.copy(objectClass = "Group") }
        assertThrows<IllegalArgumentException> { singleHolder.copy(change = AuditSingleHolderTransition.WITHDRAWN) }
        assertThrows<IllegalArgumentException> { singleHolder.copy(justification = "explanation with spaces") }
        assertThrows<IllegalArgumentException> { changed.copy(justification = null) }
        assertThrows<IllegalArgumentException> { singleHolder.copy(justification = "x".repeat(129)) }
        assertEquals("x".repeat(128), singleHolder.copy(justification = "x".repeat(128)).justification)
    }

    /**
     * Dass `actor` der ausgeführten Freigabe nicht der Systemkontext ist, gilt so im Code; die Stelle nennt den
     * bestätigenden Principal als `confirmedBy`.
     *
     * @spec SPEC-483 Nr. 9 b) und d)
     */
    @Test
    fun `Kontofreigabe unterscheidet bestätigte Ziele und Abweisung`() {
        val executed = baseline.copy(action = "ACCOUNT_RELEASE", accountRelease = release)
        val system = Actor("system", "provisioning-worker")
        val denied = executed.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", actor = system,
            accountRelease = AuditAccountRelease(emptyList()))
        assertEquals(listOf("directory"), executed.accountRelease?.targetIds)
        assertEquals(emptyList<String>(), denied.accountRelease?.targetIds)
        assertEquals(system, denied.actor)
        assertThrows<IllegalArgumentException> { executed.copy(actor = system) }
        assertThrows<IllegalArgumentException> { executed.copy(accountRelease = AuditAccountRelease(emptyList())) }
        assertThrows<IllegalArgumentException> { executed.copy(objectRef = ref("MAPPING")) }
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = null) }
    }

    /**
     * Kein Satz der Spezifikation nennt die JVM-Konstruktoren dieses Typs. `make port-signaturen-check` hält allein
     * den Quelltext und ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage.
     */
    @Test
    fun `JVM Defaultkonstruktor berücksichtigt frühere und neue Felder in zwei Masken`() {
        val draft = AuditEventDraft::class.java
        val historical = draft.constructors.single { it.parameterCount == 34 && !it.isSynthetic }
        val mask = Int::class.javaPrimitiveType!!
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val current = draft.getConstructor(
            *historical.parameterTypes, AuditSourceChange::class.java, AuditSourceRun::class.java,
            AuditInventory::class.java, AuditTargetSetting::class.java, AuditTargetChange::class.java,
            AuditBindingChange::class.java, AuditAccountRelease::class.java, AuditProcessSelection::class.java, mask,
            mask, marker,
        )
        val required = arrayOf(tenant, id, actor, baseline.action, baseline.objectRef, Instant.EPOCH, "corr", "EXECUTED")
        val arguments = Array<Any?>(42) { required.getOrNull(it) }
        val rights = AuditRightsChange(listOf("department"), emptyList())
        arguments[31] = AuditPseudonymizationRun(runId, 0, 1)
        arguments[32] = rights
        arguments[34] = source
        arguments[40] = release
        assertTrue(current.isSynthetic)
        assertEquals(baseline.copy(source = source, rightsChange = rights),
            current.newInstance(*arguments, -256, 1 shl 8, null))
    }

    private fun ref(kind: String, key: UUID = id) = ObjectRef(kind, null, key.toString(), null)
    private fun mappingRef() = ObjectRef("MAPPING", null, "directory", 1)
    private fun bindingRef() = ObjectRef("OPERATOR_BINDING", null, tenant.value, null)
}
