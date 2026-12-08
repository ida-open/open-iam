package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Duration
import java.util.UUID

/**
 * Die Szenarien von `PseudonymizationRunPort` zur Wiederholung einer `commandId` von `resume` bei gesperrtem Mandanten
 * und zur Aufbewahrung der Aufzeichnung (SPEC-443 Nr. 4, Nr. 5, Nr. 7; SPEC-300 Nr. 3 b) und d)); den Mandantenzustand
 * stellt `TenantStateFixture.setTenantState` her, die Uhr `PseudonymizationRunFixture.advance`.
 */
internal object PseudonymizationRunRepetitionScenarios {
    private const val READ = "pseudonymization.run.read"
    private const val RESUME = "pseudonymization.run.resume"
    private val locked = listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)
    private val day = Duration.ofDays(1)
    private val quarterDay = day.dividedBy(4)

    private val millisecond = Duration.ofMillis(1)

    fun cases(seen: String) = listOf(
        ContractCase("PSEUDO-E2E-009.10", seen, ::repeatsInALockedTenant),
        ContractCase("PSEUDO-E2E-009.11", seen, ::repeatsWithinTheRetention),
    )

    private fun id(number: Long) = UUID(0L, number)

    private fun PseudonymizationRunSubject.seedQuarantined(tenantId: TenantId, vararg numbers: Long) =
        numbers.forEach {
            fixture.seed(tenantId, PseudonymizationRunScenarios.run(it, PseudonymizationRunStatus.QUARANTINED))
        }

    private fun PseudonymizationRunSubject.statusOf(context: SecurityContext, number: Long) =
        port.read(context, id(number)).status

    /**
     * Die Wiederholung von `resume` prüft zuerst den Mandantenzustand, vor dem Vergleich des Inhalts und vor der
     * Berechtigung (SPEC-443 Nr. 4, SPEC-300 Nr. 3 b)): in `SUSPENDED` und `DELETION_PENDING` ist jeder Aufruf
     * `TENANT_SUSPENDED`, in `DELETED` `TENANT_UNKNOWN`; die Abweisung zeichnet nichts auf und ändert keinen Lauf
     * (SPEC-300 Nr. 3 d), SPEC-443 Nr. 5); ein anderer Mandant bleibt unberührt, und mit `ACTIVE` gilt die
     * Aufzeichnung wieder.
     */
    private fun repeatsInALockedTenant(subject: PseudonymizationRunSubject) = with(subject) {
        seedQuarantined(A, 1, 2, 3, 4)
        seedQuarantined(B, 5)
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        val inB = fixture.principal(B, "resumer", setOf(RESUME, READ))
        port.resume(resumer, id(1), "rep.s")
        port.resume(inB, id(5), "b.rep")
        for (state in locked) {
            fixture.setTenantState(A, state)
            refusesEveryCall(ErrorCode.TENANT_SUSPENDED, resumer, "im Zustand $state")
            port.resume(inB, id(5), "b.rep")
            oracle(statusOf(inB, 5) == PseudonymizationRunStatus.PENDING) {
                "die Sperre von A im Zustand $state ändert die Wiederholung von resume in B"
            }
        }
        fixture.setTenantState(A, TenantState.ACTIVE)
        val untouched = listOf(2L, 3L, 4L).map { statusOf(resumer, it) }
        oracle(untouched.all { it == PseudonymizationRunStatus.QUARANTINED }) {
            "ein abgewiesener Aufruf von resume im gesperrten Mandanten ändert einen Lauf"
        }
        port.resume(resumer, id(1), "rep.s")
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit anderem Inhalt nach der Sperre") {
            port.resume(resumer, id(2), "rep.s")
        }
        port.resume(resumer, id(4), "new.s")
        oracle(statusOf(resumer, 4) == PseudonymizationRunStatus.PENDING) {
            "resume mit der Kennung eines abgewiesenen Aufrufs und anderem Lauf wirkt nicht"
        }
        fixture.setTenantState(A, TenantState.DELETED)
        refusesEveryCall(ErrorCode.TENANT_UNKNOWN, resumer, "im Zustand DELETED")
    }

    private fun PseudonymizationRunSubject.refusesEveryCall(code: ErrorCode, resumer: SecurityContext, state: String) {
        val noResume = fixture.principal(A, "resumer", setOf(READ))
        expectCode(code, "Wiederholung von resume $state") { port.resume(resumer, id(1), "rep.s") }
        expectCode(code, "Wiederholung von resume mit anderem Inhalt $state") { port.resume(resumer, id(2), "rep.s") }
        expectCode(code, "Wiederholung von resume ohne Berechtigung $state") { port.resume(noResume, id(1), "rep.s") }
        expectCode(code, "erstes resume $state") { port.resume(resumer, id(3), "new.s") }
        expectCode(code, "list $state") { port.list(resumer, null, null) }
        expectCode(code, "read $state") { port.read(resumer, id(1)) }
    }

    /**
     * Bis einschließlich `createdAt + COMMAND_ID_RETENTION` liefert die Wiederholung das gespeicherte Ergebnis
     * (SPEC-443 Nr. 4 und 7). Danach prüft der Port den Zustand erneut. Die jüngere Aufzeichnung bleibt gültig.
     */
    private fun repeatsWithinTheRetention(subject: PseudonymizationRunSubject) = with(subject) {
        seedQuarantined(A, 1, 2, 3)
        val first = fixture.principal(A, "first", setOf(RESUME, READ))
        val second = fixture.principal(A, "second", setOf(RESUME, READ))
        port.resume(first, id(1), "ret.id")
        fixture.advance(fixture.commandIdRetention.minus(quarterDay))
        port.resume(first, id(1), "ret.id")
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit anderem Inhalt vor dem Ablauf der Aufbewahrung") {
            port.resume(first, id(2), "ret.id")
        }
        port.resume(second, id(2), "ret.id")
        fixture.advance(quarterDay)
        checkRetentionBoundary(first)
        fixture.advance(millisecond)
        expectCode(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID, "resume nach dem Ablauf der älteren Aufzeichnung") {
            port.resume(first, id(1), "ret.id")
        }
        port.resume(second, id(2), "ret.id")
        oracle(statusOf(second, 2) == PseudonymizationRunStatus.PENDING) { "die jüngere Aufzeichnung gilt nicht" }
        fixture.advance(day.minus(millisecond))
        port.resume(first, id(3), "ret.id")
        oracle(statusOf(first, 3) == PseudonymizationRunStatus.PENDING) { "die Kennung wirkt nach dem Ablauf nicht neu" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit anderem Inhalt nach der neuen Aufzeichnung") {
            port.resume(first, id(1), "ret.id")
        }
    }

    private fun PseudonymizationRunSubject.checkRetentionBoundary(first: SecurityContext) {
        val pending = port.read(first, id(1))
        oracle(pending.status == PseudonymizationRunStatus.PENDING) { "der Lauf ist vor dem Rand nicht PENDING" }
        port.resume(first, id(1), "ret.id")
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit anderem Inhalt genau am Aufbewahrungsrand") {
            port.resume(first, id(2), "ret.id")
        }
        oracle(port.read(first, id(1)) == pending) { "die Wiederholung am Aufbewahrungsrand ändert den Lauf" }
    }
}
