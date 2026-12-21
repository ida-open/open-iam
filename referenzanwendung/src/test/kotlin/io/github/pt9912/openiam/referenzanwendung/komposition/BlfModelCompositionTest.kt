package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.IdentityFreeAuthorization
import java.sql.SQLException
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class BlfModelCompositionTest {
    private val tenant = TenantId("werkstatt")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val instant = Instant.parse("2026-03-05T07:00:00Z")
    private val auditTime = instant.plusSeconds(5)
    private val principal = Principal("https://idp.example", "modell-leserin", "USER")
    private val call = Call(instant, setOf("object.read"), "f8c33299-170e-42ed-aec9-3c3a96032dc6")
    private val caller = Caller(tenant, principal, call)
    private val context = SecurityContext(
        principal.principalId, requireNotNull(principal.principalType), principal.issuer, tenant.value, null,
        call.permissions, instant.minusSeconds(30), call.correlationId,
    )
    private val resolver = ResolveProbe(caller)
    private val authorization = IdentityFreeAuthorization(resolver, Clock { auditTime })

    /** @spec SPEC-494 Die Standardform und beide zulässigen Grenzen passieren die Prüfung vor dem Verbindungsbezug. */
    @Test
    fun `Standardform und zulässige Grenzwerte erreichen den Verbindungsbezug`() {
        for (length in listOf(null, "36", "128")) {
            val stopped = SQLException("Test endet beim ersten Verbindungsbezug")
            var opens = 0

            val failure = assertThrows<SQLException> {
                BlfModelComposition({
                    opens++
                    throw stopped
                }, "modellprofil", correlationIdTokenMaxLength = length)
            }

            assertSame(stopped, failure)
            assertEquals(1, opens)
        }
    }

    /**
     * @spec SPEC-256 Nr. 2 Die Schemadatei verwendet die registrierte Tabelle und die abgeleiteten Attributspalten.
     * @spec SPEC-440 Nr. 6 g) Die Modellkomposition enthält keinen Prozesskern.
     */
    @Test
    fun `Das neutrale Profil registriert nur den Messpersonentyp`() {
        val fields = setOf("x_given_name", "x_family_name", "x_email", "x_display_name")
        val schema = BlfModelComposition.schema().toByteArray().decodeToString()

        assertEquals("blf_messperson", BlfModelComposition.snapshot.typeId)
        assertEquals(fields, BlfModelComposition.snapshot.attributes.keys)
        assertTrue(schema.contains("obj_blf_messperson"))
        assertFalse(schema.contains("obj_identity"))
        listOf("blf_process_instance", "blf_process_effective", "blf_process_abort").forEach {
            assertFalse(schema.contains(it))
        }
        fields.forEach { assertTrue(Regex("\\ba_$it\\b").containsMatchIn(schema), it) }
    }

    /** @spec SPEC-346 Nr. 3 f) Ohne Identitätsbestand und ohne Angabe bleibt der aufgelöste Caller ohne Identität. */
    @Test
    fun `Ohne Identitätsangabe bleibt die aufgelöste Identität leer`() {
        val found = authorization.resolve(tx, context, LockMode.SHARED)

        assertEquals(listOf(Resolution(tx, context, LockMode.SHARED)), resolver.requests)
        assertEquals(caller, found)
        assertNull(found.identity)
    }

    /**
     * @spec SPEC-346 Nr. 3 f) Eine angegebene Identität wird im neutralen Profil abgewiesen.
     * @spec SPEC-349 Nr. 3 c), SPEC-341 Nr. 10 Der Auditentwurf hält allein eine kanonische Identitätskennung fest.
     */
    @Test
    fun `Abgewiesene Identitätsangaben erzeugen einen Auditentwurf mit optionaler kanonischer UUID`() {
        val canonical = UUID.fromString("a1000000-1b01-4199-8c11-000000000001")

        for ((claim, recorded) in listOf(canonical.toString() to canonical, "keine-kennung" to null)) {
            val request = context.copy(identityId = claim)
            val failure = assertThrows<AuditedAuthorizationRejection> {
                authorization.resolve(tx, request, LockMode.SHARED)
            }

            assertEquals(ErrorCode.IDENTITY_CONTEXT_MISMATCH, failure.code)
            assertEquals(Resolution(tx, request, LockMode.SHARED), resolver.requests.last())
            val event = failure.event
            assertEquals(tenant, event.tenantId)
            assertEquals(Actor(principal.issuer, principal.principalId), event.actor)
            assertEquals("IDENTITY_CONTEXT_REJECTED", event.action)
            assertEquals(ObjectRef("TENANT", null, tenant.value, null), event.objectRef)
            assertEquals(auditTime, event.occurredAt)
            assertEquals(call.correlationId, event.correlationId)
            assertEquals("REJECTED", event.outcome)
            assertEquals(ErrorCode.IDENTITY_CONTEXT_MISMATCH.name, event.reasonCode)
            assertEquals(AuditPrincipalLink.ContextRejected(recorded), event.principalLink)
        }
    }

    private data class Resolution(val tx: Transaction, val context: SecurityContext, val lock: LockMode)

    private class ResolveProbe(private val caller: Caller) : AuthorizationStep {
        val requests = mutableListOf<Resolution>()

        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            requests += Resolution(tx, context, lock)
            return caller
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): Nothing =
            throw AssertionError("Die Probe ruft nur den Auflösungsschritt auf")
    }
}
