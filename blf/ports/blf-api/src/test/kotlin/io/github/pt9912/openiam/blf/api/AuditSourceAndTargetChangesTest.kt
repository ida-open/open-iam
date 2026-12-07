package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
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
    private val sourceRun = AuditSourceRun("fixture-code", AuditSourceRunState.HELD, listOf(holdReason), mapOf("MISSING" to 6))
    private val inventory = AuditInventory("fixture-code", "directory")
    private val setting = AuditTargetSetting(false)
    private val releasedField = AuditReleasedField("employee", "department")
    private val target = AuditTargetChange("fixture-code", releasedFields = listOf(releasedField))
    private val singleHolder = AuditSingleHolderChange(
        "binding", "directory", "User", AuditSingleHolderTransition.DECLARED, "record/42",
    )
    private val binding = AuditBindingChange(listOf("binding"), emptyList(), emptyList(), listOf(singleHolder))
    private val release = AuditAccountRelease(listOf("directory"))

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

    @Test
    fun `Quellenherkunft stimmt mit den separat erfassten Quellenkennungen überein`() {
        val organisation = AuditOrganisationChange("fixture-code", identityId = id, sourceId = sourceId)
        val organisationDraft = baseline.copy(action = "ORGANISATION_CHANGE", organisation = organisation, source = source)
        val lifecycle = LifecycleChange(
            AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
            sourceId = sourceId.toString(),
        )
        val lifecycleDraft = baseline.copy(action = "LIFECYCLE_CHANGE", lifecycle = lifecycle, source = source)

        assertEquals(source, organisationDraft.source)
        assertEquals(source, lifecycleDraft.source)
        assertEquals(source, organisationDraft.copy(actor = Actor("system", "source-scheduler")).source)
        assertThrows<IllegalArgumentException> { organisationDraft.copy(source = source.copy(sourceId = runId)) }
        assertThrows<IllegalArgumentException> { lifecycleDraft.copy(source = source.copy(sourceId = runId)) }
        assertThrows<IllegalArgumentException> { organisationDraft.copy(actor = Actor("system", "provisioning-worker")) }
    }

    @Test
    fun `Quellenlauf bindet Laufreferenz und die Zahlen zum Anhaltegrund`() {
        val draft = baseline.copy(action = "SOURCE_RUN_CHANGE", objectRef = ref("SOURCE_RUN", runId), sourceRun = sourceRun)
        assertEquals(6L, draft.sourceRun?.counts?.get("MISSING"))
        assertThrows<IllegalArgumentException> { draft.copy(objectRef = ref("OBJECT")) }
        assertThrows<IllegalArgumentException> { draft.copy(objectRef = ObjectRef("SOURCE_RUN", null, "not-a-uuid", null)) }
        assertThrows<IllegalArgumentException> { draft.copy(outcome = "REJECTED") }
        assertThrows<IllegalArgumentException> { sourceRun.copy(counts = mapOf("MISSING" to -1)) }
        assertThrows<IllegalArgumentException> { holdReason.copy(affected = -1) }
    }

    @Test
    fun `Bestandsaufnahme unterscheidet Lauf Identität und Kontoausnahme`() {
        val run = baseline.copy(action = "INVENTORY_RUN", objectRef = ref("INVENTORY_RUN", runId), inventory = inventory)
        val identity = run.copy(action = "INVENTORY_ACTION", objectRef = ref("OBJECT"),
            inventory = inventory.copy(identityId = id))
        val exception = run.copy(action = "INVENTORY_ACTION", objectRef = ref("ACCOUNT_EXEMPTION"),
            inventory = inventory.copy(exemptionId = id))

        assertEquals(id, identity.inventory?.identityId)
        assertEquals(id, exception.inventory?.exemptionId)
        assertThrows<IllegalArgumentException> { run.copy(objectRef = ref("OBJECT")) }
        assertThrows<IllegalArgumentException> { identity.copy(inventory = inventory.copy(identityId = runId)) }
        assertThrows<IllegalArgumentException> { exception.copy(inventory = inventory.copy(exemptionId = runId)) }
    }

    @Test
    fun `Zieleinstellung und Abbildung tragen die zugehörigen Feldgruppen`() {
        val mapped = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), targetChange = target)
        val settingRef = ObjectRef("TARGET_SETTING", null, "directory", null)
        val enabled = baseline.copy(action = "TARGET_SETTING_CHANGE", objectRef = settingRef, targetSetting = setting,
            targetChange = AuditTargetChange("fixture-code"))

        assertEquals(listOf(releasedField), mapped.targetChange?.releasedFields)
        assertEquals(false, enabled.targetSetting?.enabled)
        assertThrows<IllegalArgumentException> { enabled.copy(objectRef = mappingRef(), targetChange = null) }
        assertThrows<IllegalArgumentException> { mapped.copy(objectRef = settingRef) }
        assertThrows<IllegalArgumentException> { enabled.copy(targetChange = target) }
        assertThrows<IllegalArgumentException> { enabled.copy(targetChange = AuditTargetChange("TARGET_REMOVED")) }
    }

    @Test
    fun `Neuableitung trägt bei Fehler und Wiederaufnahme ihre Kennung`() {
        val failed = baseline.copy(action = "MAPPING_CHANGE", objectRef = mappingRef(), outcome = "QUARANTINED",
            targetChange = AuditTargetChange("DERIVATION_FAILED", derivationId = runId))
        val resumed = failed.copy(outcome = "RESUMED", targetChange = AuditTargetChange("RESUMED", derivationId = runId))
        val denied = failed.copy(outcome = "REJECTED", reasonCode = "FOUR_EYES_VIOLATION",
            targetChange = AuditTargetChange("fixture-code", subjectId = id))

        assertEquals(runId, resumed.targetChange?.derivationId)
        assertEquals(id, denied.targetChange?.subjectId)
        assertThrows<IllegalArgumentException> { failed.copy(targetChange = AuditTargetChange("DERIVATION_FAILED")) }
        assertThrows<IllegalArgumentException> { failed.copy(outcome = "EXECUTED") }
        assertThrows<IllegalArgumentException> { resumed.copy(targetChange = AuditTargetChange("RESUMED")) }
        assertThrows<IllegalArgumentException> { resumed.copy(outcome = "EXECUTED") }
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = null) }
    }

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

    @Test
    fun `Kontofreigabe unterscheidet bestätigte Ziele und Abweisung`() {
        val executed = baseline.copy(action = "ACCOUNT_RELEASE", accountRelease = release)
        val denied = executed.copy(outcome = "REJECTED", reasonCode = "ACCOUNT_RELEASE_INVALID",
            accountRelease = AuditAccountRelease(emptyList()))
        assertEquals(listOf("directory"), executed.accountRelease?.targetIds)
        assertEquals(emptyList<String>(), denied.accountRelease?.targetIds)
        assertThrows<IllegalArgumentException> { executed.copy(accountRelease = AuditAccountRelease(emptyList())) }
        assertThrows<IllegalArgumentException> { executed.copy(objectRef = ref("MAPPING")) }
        assertThrows<IllegalArgumentException> { denied.copy(reasonCode = null) }
    }

    @Test
    fun `JVM Defaultkonstruktor berücksichtigt frühere und neue Felder in zwei Masken`() {
        val draft = AuditEventDraft::class.java
        val historical = draft.constructors.single { it.parameterCount == 34 && !it.isSynthetic }
        val mask = Int::class.javaPrimitiveType!!
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val current = draft.getConstructor(
            *historical.parameterTypes, AuditSourceChange::class.java, AuditSourceRun::class.java,
            AuditInventory::class.java, AuditTargetSetting::class.java, AuditTargetChange::class.java,
            AuditBindingChange::class.java, AuditAccountRelease::class.java, mask, mask, marker,
        )
        val required = arrayOf(tenant, id, actor, baseline.action, baseline.objectRef, Instant.EPOCH, "corr", "EXECUTED")
        val arguments = Array<Any?>(41) { required.getOrNull(it) }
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
