package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM-Formen von `AuditEventDraft`, `DecisionTrace` und `CommandDeclaration` vor `processSelection`, `processBasis` und
 * `candidate`: Konstruktor, `copy` und `copy$default` der bisherigen Parameterliste liegen vor, bei `AuditEventDraft`
 * auch der synthetische Konstruktor mit Standardwerten; die Kopie lässt das neue Feld unverändert.
 *
 * Kein Satz der Spezifikation nennt die JVM-Signaturen dieser Typen. `make port-signaturen-check` hält allein den
 * Quelltext und ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage.
 */
class BisherigeJvmFormenTest {
    private val mask = Int::class.javaPrimitiveType!!
    private val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
    private val selection = AuditProcessSelection(
        "apply", AuditProcessSelection.Reason.FOREIGN_CHANGE, 3, 4, ProcessDecisionBasis.Candidate.N,
    )
    private val draft = AuditEventDraft(
        TenantId("t"), UUID(0, 1), Actor("system", "process"), "PROCESS_STEP_SELECTION",
        ObjectRef("PROCESS_INSTANCE", null, UUID(0, 7).toString(), null), Instant.EPOCH, "corr", "EXECUTED",
        processSelection = selection,
    )

    @Test
    fun `AuditEventDraft behaelt Konstruktoren und Kopie der Form bis accountRelease`() {
        val type = AuditEventDraft::class.java
        val current = type.constructors.single { it.parameterCount == 42 && !it.isSynthetic }
        val previous = current.parameterTypes.dropLast(1).toTypedArray()
        val required = listOf(
            draft.tenantId, draft.auditId, draft.actor, "OBJECT_UPDATE", draft.objectRef, draft.occurredAt,
            draft.correlationId, draft.outcome,
        )
        val arguments = Array(41) { required.getOrNull(it) }

        val built = type.getConstructor(*previous).newInstance(*arguments) as AuditEventDraft
        assertNull(built.processSelection)
        assertEquals("OBJECT_UPDATE", built.action)
        val defaults = type.getConstructor(*previous, mask, mask, marker)
        assertTrue(defaults.isSynthetic)
        assertEquals(built, defaults.newInstance(*arguments, -256, 0x1ff, null))

        val copy = type.getMethod("copy", *previous)
        val copied = copy.invoke(draft, *draft.previousValues()) as AuditEventDraft
        assertEquals(draft, copied)
        val copyDefaults = type.getMethod("copy\$default", type, *previous, mask, mask, Any::class.java)
        val renamed = copyDefaults.invoke(
            null, draft, *arrayOfNulls<Any?>(6), "corr-2", *arrayOfNulls<Any?>(34), -1 xor (1 shl 6), 0x1ff, null,
        ) as AuditEventDraft
        assertEquals(draft.copy(correlationId = "corr-2"), renamed)
        assertEquals(selection, renamed.processSelection)
    }

    @Test
    fun `DecisionTrace behaelt Konstruktor und Kopie der Form ohne processBasis`() {
        val type = DecisionTrace::class.java
        val previous = arrayOf(
            UUID::class.java, String::class.java, String::class.java, Long::class.javaPrimitiveType!!,
            List::class.java, List::class.java, String::class.java, Boolean::class.javaPrimitiveType!!,
        )
        val basis = ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 4, emptyList(), 4)
        val trace = DecisionTrace(UUID(0, 2), "p", "1", 4, listOf("r"), emptyList(), "corr", false, basis)
        val values = arrayOf<Any?>(
            trace.decisionId, trace.packageId, trace.rulePackageVersion, trace.inputObjectVersion,
            trace.matchedRuleIds, trace.effects, trace.correlationId, trace.persisted,
        )

        assertEquals(trace.copy(processBasis = null), type.getConstructor(*previous).newInstance(*values))
        assertFalse(type.getConstructor(*previous).isSynthetic)
        assertEquals(trace, type.getMethod("copy", *previous).invoke(trace, *values))
        val copyDefaults = type.getMethod("copy\$default", type, *previous, mask, Any::class.java)
        assertEquals(
            trace.copy(correlationId = "corr-2"),
            copyDefaults.invoke(null, trace, *values.copyOf().also { it[6] = "corr-2" }, 0xff xor (1 shl 6), null),
        )
    }

    @Test
    fun `CommandDeclaration behaelt Konstruktor und Kopie der Form ohne candidate`() {
        val type = CommandDeclaration::class.java
        val previous = arrayOf(String::class.java, List::class.java)
        val fields = listOf(FieldDeclaration("typeId", AttributeType.TEXT, true))
        val declared = CommandDeclaration("CREATE_OBJECT", fields, candidate = true)

        assertEquals(declared.copy(candidate = false), type.getConstructor(*previous).newInstance("CREATE_OBJECT", fields))
        assertFalse(type.getConstructor(*previous).isSynthetic)
        assertEquals(declared.copy(commandType = "X"), type.getMethod("copy", *previous).invoke(declared, "X", fields))
        val copyDefaults = type.getMethod("copy\$default", type, *previous, mask, Any::class.java)
        assertEquals(declared.copy(commandType = "X"), copyDefaults.invoke(null, declared, "X", null, 0b10, null))
    }

    private fun AuditEventDraft.previousValues(): Array<Any?> = arrayOf(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome, reasonCode, rulePackageId,
        rulePackageVersion, governance, drift, installationId, lifecycle, policyChange, tenantChange, evaluations,
        decisionId, allowlistChange, ruleApproval, archiveChange, messagingChange, chainMaintenance, rejectionSummary,
        confirmation, organisation, zoneChange, principalLink, principalOpening, reidentification, pseudonymizationRun,
        rightsChange, referenceRemoval, source, sourceRun, inventory, targetSetting, targetChange, bindingChange,
        accountRelease,
    )
}
