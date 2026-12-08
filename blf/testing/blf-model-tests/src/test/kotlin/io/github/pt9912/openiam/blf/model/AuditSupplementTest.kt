package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditAccountSearchValue
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class AuditSupplementTest {
    private val id = UUID(0, 7)
    private val actor = Actor("issuer", "principal")
    private val draft = AuditEventDraft(
        tenantId = TenantId("audit"), auditId = UUID(0, 1), actor = actor, action = "OBJECT_UPDATE",
        objectRef = ObjectRef("OBJECT", "identity", id.toString(), 1),
        occurredAt = Instant.parse("2026-07-08T09:10:11.123456789Z"), correlationId = "corr", outcome = "EXECUTED",
    )

    @Test
    fun `die leere Pflichtliste ausgewerteter Regeln geht in den Hash ein`() {
        val event = draft.copy(evaluations = listOf(AuditEvaluation("policy", "01.10", matchedRuleIds = emptyList())))
        val expected = """{"action":"OBJECT_UPDATE","actor":{"issuer":"issuer","principalId":"principal"},""" +
            """"auditId":"00000000-0000-0000-0000-000000000001","correlationId":"corr","""" +
            """"evaluations":[{"matchedRuleIds":[],"packageId":"policy","rulePackageVersion":"01.10"}],""" +
            """"objectRef":{"id":"00000000-0000-0000-0000-000000000007","kind":"OBJECT","typeId":"identity","version":1},""" +
            """"occurredAt":"2026-07-08T09:10:11.123Z","outcome":"EXECUTED","previousHash":"p","tenantId":"audit"}"""
        assertEquals(expected, CanonicalJson.write(AuditJson.eventContent(event, "p")))
        assertEquals(event, read(event, AuditJson.storedTenantSupplement(event)))
    }

    @Test
    fun `das Speichern erhält eine vorhandene leere optionale Liste beim Lebenszyklus`() {
        val event = draft.copy(
            action = "LIFECYCLE_CHANGE",
            actor = Actor("system", "lifecycle-scheduler"),
            objectRef = ObjectRef("IDENTITY_LIFECYCLE", null, id.toString(), 1),
            lifecycle = LifecycleChange(
                AuditLifecycleTransition.DELETE_DUE, AuditLifecycleState.DELETED, AuditLifecycleTrigger.SYSTEM_DELETE_DUE,
                fromState = AuditLifecycleState.DISABLED, deleteSkippedTargets = emptyList(),
            ),
        )
        val stored = """{"lifecycle":{"deleteSkippedTargets":[],"fromState":"DISABLED","toState":"DELETED",""" +
            """"transition":"DELETE_DUE","trigger":"SYSTEM_DELETE_DUE"}}"""
        val hash = """{"fromState":"DISABLED","toState":"DELETED","transition":"DELETE_DUE","trigger":"SYSTEM_DELETE_DUE"}"""
        assertEquals(stored, AuditJson.storedTenantSupplement(event))
        assertEquals(hash, CanonicalJson.write(AuditJson.eventContent(event, "p").getValue("lifecycle")))
        assertEquals(event, read(event, stored))
        val absent = event.copy(lifecycle = requireNotNull(event.lifecycle).copy(deleteSkippedTargets = null))
        assertEquals(absent, read(event, """{"lifecycle":$hash}"""))
    }

    @Test
    fun `der Kontosuchwert führt 32 Byte in genau einer Base64url-Form`() {
        val bytes = ByteArray(32) { it.toByte() }
        bytes[0] = 0xfb.toByte()
        bytes[1] = 0xff.toByte()
        val event = draft.copy(action = "INVENTORY_ACTION", inventory = AuditInventory(
            "REPLACED", "target", id, accountRef = AuditAccountSearchValue(bytes),
        ))
        val canonical = "-_8CAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8"
        val text = """{"inventory":{"accountRef":"$canonical","identityId":"$id","targetId":"target","transition":"REPLACED"}}"""
        assertEquals(text, AuditJson.storedTenantSupplement(event))
        assertEquals(event, read(event, text))
        val standard = "+/8CAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8"
        listOf("", canonical.dropLast(2), "$canonical=", canonical.dropLast(1) + "9", standard).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) { read(event, text.replace(canonical, invalid)) }
        }
    }

    private fun read(event: AuditEventDraft, payload: String): AuditEventDraft = AuditJson.readTenantDraft(
        AuditJson.StoredHeader(event.tenantId, null, event.auditId, event.action, event.occurredAt,
            event.correlationId, event.outcome),
        AuditJson.InstallationPayload(event.actor, event.objectRef, null, null, null, null, null, null),
        payload,
    )
}
