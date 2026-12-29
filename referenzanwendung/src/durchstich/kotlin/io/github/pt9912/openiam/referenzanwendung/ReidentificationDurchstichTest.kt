package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import java.nio.file.Path
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Rückführung über den Port der Basiskomposition in der Beispieldomäne ohne Identitätsverwaltung.
 *
 * @spec PSEUDO-E2E-006
 * @spec SPEC-242 Scanner und gesteuerte Uhr
 * @spec LH-QA-33 Rückführung auf Anforderung in der Basiskomposition
 * @spec LH-RB-12 Audit und Ausgaben
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class ReidentificationDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("grant_probe", Referenzschema.registry(ProtectedValuesFixture.registry), work)
        ProtectedValuesFixture.install(url)
    }

    private fun scenario(name: String, run: Attempts.() -> Unit) = ProtectedValuesFixture(url, name).use { world ->
        var next = 0
        world.keys.tokenBytes = { length -> ByteArray(length) { (++next).toByte() } }
        val scanner = ReidentificationScanner(world)
        val outputs = recordOutputs { Attempts(world, scanner).run() }
        scanner.checkOutputs(outputs)
    }

    /**
     * @spec LH-FA-33 Happy Rückführung auf Anforderung
     * @spec LH-FA-33 Negative Selbstfreigabe, fehlende Berechtigung, Wiederverwendung und stabiles Attribut
     * @spec SEC-24 (a), (b), (c) Wiederverwendung und (f)
     * @spec SPEC-239 Nr. 3 c) bis e), Nr. 4 und 5
     * @spec SPEC-484 Nr. 1 und 2
     */
    @Test
    fun `jede Phase auch die abgewiesene hat ihr Ereignis und nur eine Ausführung liefert Klartext`() =
        scenario("grant-attempts") {
            denied(ErrorCode.ACCESS_DENIED, first, c, AuditReidentificationPhase.REQUESTED) { request(first, c) }
            val stable = first.copy(attributes = listOf("mail"))
            denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, stable, a, AuditReidentificationPhase.REQUESTED) {
                request(stable, a)
            }
            val pending = requested(first)
            deniedDecision(pending, a, GrantDecision.APPROVE, ErrorCode.REIDENTIFICATION_DENIED)
            deniedDecision(pending, c, GrantDecision.APPROVE, ErrorCode.ACCESS_DENIED)
            approve(pending)
            deniedExecution(pending, c, ErrorCode.ACCESS_DENIED)
            execute(pending)
            deniedExecution(pending, a, ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        }

    /**
     * @spec LH-FA-33 Happy Freigabe je Objekt
     * @spec SEC-24 (d) Umfang am Port
     * @spec SPEC-239 Nr. 3 b), Nr. 5
     */
    @Test
    fun `von zwei Freigaben desselben Anfordernden liefert die erste nur ihr Attribut ihres Objekts`() =
        scenario("grant-scope") {
            val other = Scope(scanner.create(2), listOf("phone", "pin"), ReidentificationPurpose.LEGAL_OBLIGATION)
            val one = requested(first)
            val two = requested(other)
            approve(one)
            approve(two)
            inspect(one, GrantStatus.APPROVED)
            execute(one)
            inspect(two, GrantStatus.APPROVED)
        }

    /**
     * @spec LH-FA-33 Negative abgelaufene Freigabe und fehlende Berechtigung
     * @spec SEC-24 (a) und (c) Ablauf
     * @spec SPEC-239 Nr. 3 g), Nr. 4 und 5
     * @spec SPEC-446 Nr. 5 Zeile in der Freigabetabelle
     */
    @Test
    fun `erst der berechtigte Aufruf schreibt den Ablauf fest auch wenn die Uhr zurückgeht`() =
        scenario("grant-expiry") {
            for (state in listOf(GrantStatus.REQUESTED, GrantStatus.APPROVED)) {
                for (operation in Operation.entries) {
                    val grant = requested(first)
                    if (state == GrantStatus.APPROVED) approve(grant)
                    val before = world.now
                    val end = checkNotNull(port.read(a, grant.id).expiresAt)
                    world.now = end.plusMillis(1)
                    expiredCall(grant, operation, false)
                    assertEquals(state.name, world.grantStatus(grant.id), operation.name)
                    expiredCall(grant, operation, true)
                    assertEquals(GrantStatus.EXPIRED.name, world.grantStatus(grant.id), operation.name)
                    world.now = before
                    assertEquals(GrantStatus.EXPIRED.name, world.grantStatus(grant.id), operation.name)
                    inspect(grant, GrantStatus.EXPIRED)
                }
            }
        }

    /**
     * @spec LH-FA-33 Rückführung ohne Klartext in Fehlermeldungen
     * @spec SPEC-239 Nr. 3 d) und e) abgebrochene Ausführung
     */
    @Test
    fun `ein Abbruch vor dem Commit gibt den geöffneten Wert nicht preis`() = scenario("grant-abort") {
        val grant = requested(first)
        approve(grant)
        var interrupted = false
        val error = assertThrows<BlfException> {
            world.observed({ kind, _ ->
                if (kind == "commit") {
                    interrupted = true
                    throw SQLException("Abbruch", "08000")
                }
            }) { port.execute(a, grant.id) }
        }
        assertTrue(interrupted)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        scanner.error(error)
        inspect(grant, GrantStatus.APPROVED)
        execute(grant)
    }

    private enum class Operation { READ, APPROVE, REJECT, EXECUTE }

    private data class Scope(
        val target: UUID,
        val attributes: List<String> = listOf("phone"),
        val purpose: ReidentificationPurpose = ReidentificationPurpose.DATA_SUBJECT_REQUEST,
    )

    private data class Grant(val scope: Scope, val id: UUID)

    /** Jeder erfolgreiche und fachlich abgewiesene Versuch erhöht die Zahl der Phasen in der Kette um eins. */
    private class Attempts(val world: ProtectedValuesFixture, val scanner: ReidentificationScanner) {
        val port = world.app.reidentification
        val first = Scope(scanner.create(1))
        val a = world.caller.copy(principalId = "a", permissions = setOf("ask", "readValues", "approve"))
        val b = world.caller.copy(principalId = "b", permissions = setOf("approve"))
        val c = world.caller.copy(principalId = "c", permissions = emptySet())
        private var commands = 0
        private var phases = 0

        fun request(scope: Scope, caller: SecurityContext) = port.request(
            caller, TYPE, scope.target, scope.attributes, scope.purpose, "request-${++commands}",
        )

        fun requested(scope: Scope): Grant {
            val grant = Grant(scope, request(scope, a))
            event(scope, a, AuditReidentificationPhase.REQUESTED, grant.id)
            inspect(grant, GrantStatus.REQUESTED)
            return grant
        }

        fun approve(grant: Grant) {
            port.decide(b, grant.id, GrantDecision.APPROVE, "approve-${++commands}")
            event(grant.scope, b, AuditReidentificationPhase.APPROVED, grant.id)
            inspect(grant, GrantStatus.APPROVED)
        }

        fun execute(grant: Grant) {
            val result = port.execute(a, grant.id)
            assertEquals(mapOf("phone" to ClearValue(scanner.phone(grant.scope.target))), result.values)
            event(grant.scope, a, AuditReidentificationPhase.EXECUTED, grant.id)
            inspect(grant, GrantStatus.USED)
        }

        fun inspect(grant: Grant, status: GrantStatus) {
            val read = port.read(a, grant.id)
            assertEquals(grant.id, read.grantId)
            assertEquals(status, read.status)
            assertEquals(GrantObject(TYPE, grant.scope.target), read.objectRef)
            assertEquals(grant.scope.attributes.sorted(), read.attributeIds.sorted())
            assertEquals(grant.scope.purpose, read.purpose)
        }

        fun expiredCall(grant: Grant, operation: Operation, authorized: Boolean) {
            val code = if (authorized) ErrorCode.REIDENTIFICATION_GRANT_INVALID else ErrorCode.ACCESS_DENIED
            when (operation) {
                Operation.READ -> if (authorized) inspect(grant, GrantStatus.EXPIRED) else {
                    val error = assertThrows<BlfException> { port.read(c, grant.id) }
                    assertEquals(code, error.code)
                    scanner.error(error)
                }
                Operation.EXECUTE -> deniedExecution(grant, if (authorized) a else c, code)
                Operation.APPROVE, Operation.REJECT ->
                    deniedDecision(grant, if (authorized) b else c, GrantDecision.valueOf(operation.name), code)
            }
        }

        fun deniedExecution(grant: Grant, caller: SecurityContext, code: ErrorCode) =
            denied(code, grant.scope, caller, AuditReidentificationPhase.EXECUTED, grant.id) {
                port.execute(caller, grant.id)
            }

        fun deniedDecision(grant: Grant, caller: SecurityContext, decision: GrantDecision, code: ErrorCode) {
            val phase = if (decision == GrantDecision.APPROVE) AuditReidentificationPhase.APPROVED
                else AuditReidentificationPhase.REJECTED
            denied(code, grant.scope, caller, phase, grant.id) {
                port.decide(caller, grant.id, decision, "denied-${++commands}")
            }
        }

        fun denied(
            expected: ErrorCode, scope: Scope, caller: SecurityContext,
            phase: AuditReidentificationPhase, id: UUID? = null, call: () -> Unit,
        ) {
            val error = assertThrows<BlfException> { call() }
            scanner.error(error)
            assertEquals(expected, error.code)
            event(scope, caller, phase, id, expected)
        }

        private fun event(
            scope: Scope, caller: SecurityContext, phase: AuditReidentificationPhase, id: UUID?, error: ErrorCode? = null,
        ) {
            world.signals()
            val events = world.grantEvents()
            assertEquals(++phases, events.size, phase.name)
            val draft = events.last()
            assertEquals(Actor(caller.issuer, caller.principalId), draft.actor)
            assertEquals(ObjectRef("OBJECT", TYPE, scope.target.toString(), null), draft.objectRef)
            assertEquals(if (error == null) "EXECUTED" else "REJECTED", draft.outcome)
            assertEquals(error?.name, draft.reasonCode)
            val details = checkNotNull(draft.reidentification)
            assertEquals(phase, details.phase)
            assertEquals(scope.purpose.name, details.purpose.name)
            assertEquals(scope.attributes.sorted(), details.attributeIds.sorted())
            assertTrue(details.grantId != null)
            if (id != null) assertEquals(id, details.grantId)
        }
    }
}
