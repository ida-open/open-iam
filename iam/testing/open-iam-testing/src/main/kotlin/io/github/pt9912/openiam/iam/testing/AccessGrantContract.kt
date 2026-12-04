package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccessGrantPort
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.time.Duration
import java.util.UUID

/** Aufbau der Szenarien von `AccessGrantPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class AccessGrantSubject(val port: AccessGrantPort, val fixture: AccessFixture)

private const val DELETE = "relation.delete"

/** Szenarien für den Driving Port `AccessGrantPort` (`portId` [PORT_ID]) nach SPEC-424 Nr. 4 a) und SPEC-314. */
object AccessGrantContract {
    const val PORT_ID = "access-grant"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AccessGrantSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("GRT-SC-01", ::revokesExactlyTheGrant).partial(
                "ohne SPEC-386 (Prüfung auf eigene Vorteile), ohne ACCESS_GRANT_CHANGE im Audit, ohne die " +
                    "Beziehung des Zugriffs (SPEC-424 Nr. 1 d)), ohne die Zugriffsschranke beim Anlegen einer " +
                    "Beziehung (Nr. 2 und 3) und ohne die version 1 bei der Anlage, die die Fixture legt",
            ),
            ContractCase("GRT-SC-02", ::refusesWithoutAnOpenGrant).partial(
                "ohne den Fall eines Zugriffs im Mandanten B (SPEC-300 Nr. 6); $CODE_NOT_LISTED",
            ),
            ContractCase("GRT-SC-03", ::needsThePermission).partial(
                "mit relation.delete als Berechtigung des Kontexts, ohne deren Bindung an Quellobjekt, Art und Ziel",
            ),
            ContractCase("GRT-SC-04", ::checksTheVersion).partial(CODE_NOT_LISTED),
            ContractCase("GRT-SC-05", ::repeatsByCommandId).partial("ohne die Form der commandId (SPEC-443 Nr. 1)"),
        ),
    )

    private class Run(subject: AccessGrantSubject) {
        val fixture = subject.fixture
        val port = subject.port
        val cast: Cast
        var counter = 0

        init {
            fixture.reset()
            cast = Cast(fixture)
        }

        val deleting: SecurityContext = cast.proposer.context(DELETE)
        val target = uuid(0x6000)

        fun grant(
            identity: Member = cast.third,
            relation: String = "rel.a",
            at: UUID = target,
            scheduled: Boolean = false,
        ) = fixture.grant(identity.identityId, relation, at, FIXED_NOW.plus(Duration.ofDays(1)).takeIf { scheduled })

        fun record(id: UUID) = fixture.grantRecord(id) ?: throw IllegalStateException("kein Zugriff $id")

        fun revoke(id: UUID, version: Long = record(id).version, ctx: SecurityContext = deleting,
            commandId: String = "cmd-${++counter}") = port.revoke(ctx, id, version, commandId)
    }

    /** SPEC-424 Nr. 4 a): beendet den Datensatz mit `REVOKED`, je Identität, Beziehungsart und Zielobjekt genau ihn. */
    private fun revokesExactlyTheGrant(subject: AccessGrantSubject) {
        val run = Run(subject)
        val grant = run.grant()
        val siblings = mapOf(
            "einer anderen Identität" to run.grant(identity = run.cast.approver),
            "einer anderen Beziehungsart" to run.grant(relation = "rel.b"),
            "eines anderen Zielobjekts" to run.grant(at = uuid(0x6001)),
        )
        val before = run.record(grant)
        run.revoke(grant)
        val after = run.record(grant)
        oracle(after.state == AssignmentState.ENDED && after.endReason == "REVOKED" &&
            after.version == before.version + 1) {
            "Zugriff nach revoke: $after"
        }
        for ((label, id) in siblings) {
            oracle(run.record(id).state == AssignmentState.ACTIVE && run.record(id).endReason == null) {
                "revoke beendet den Zugriff $label"
            }
        }
        val scheduled = run.grant(relation = "rel.c", scheduled = true)
        oracle(run.record(scheduled).state == AssignmentState.SCHEDULED) { "Aufbau: vorgemerkter Zugriff" }
        run.revoke(scheduled)
        oracle(run.record(scheduled).state == AssignmentState.ENDED && run.record(scheduled).endReason == "REVOKED") {
            "revoke eines vorgemerkten Zugriffs: ${run.record(scheduled)}"
        }
    }

    /** SPEC-424 Nr. 4 a): ohne nicht beendeten Datensatz keine Wirkung. */
    private fun refusesWithoutAnOpenGrant(subject: AccessGrantSubject) {
        val run = Run(subject)
        val grant = run.grant()
        run.revoke(grant)
        val ended = run.record(grant)
        expectRejected("revoke eines beendeten Zugriffs") { run.revoke(grant, version = ended.version) }
        expectRejected("revoke einer unbekannten Kennung") { run.revoke(uuid(0x778), version = 1) }
        oracle(run.record(grant) == ended) { "revoke eines beendeten Zugriffs ändert ihn" }
    }

    /** SPEC-314 Nr. 2, SPEC-424 Nr. 4 a): ohne `relation.delete` keine Wirkung. */
    private fun needsThePermission(subject: AccessGrantSubject) {
        val run = Run(subject)
        val grant = run.grant()
        val without = run.cast.proposer.context("access.report.read", "role.revoke")
        expectCode(ErrorCode.ACCESS_DENIED, "revoke ohne relation.delete") { run.revoke(grant, ctx = without) }
        expectCode(ErrorCode.ACCESS_DENIED, "revoke einer unbekannten Kennung ohne relation.delete") {
            run.revoke(uuid(0x778), version = 1, ctx = without)
        }
        oracle(run.record(grant).state == AssignmentState.ACTIVE) { "die Abweisung ändert den Zugriff" }
        run.revoke(grant)
        oracle(run.record(grant).state == AssignmentState.ENDED) { "revoke mit relation.delete" }
    }

    /** SPEC-126: Berechtigung vor Versionsprüfung; eine falsche `expectedVersion` ändert nichts. */
    private fun checksTheVersion(subject: AccessGrantSubject) {
        val run = Run(subject)
        val grant = run.grant()
        val version = run.record(grant).version
        expectRejected("revoke mit falscher Version") { run.revoke(grant, version = version + 1) }
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "revoke mit kleinerer Version") {
            run.revoke(grant, version = version - 1)
        }
        oracle(run.record(grant).state == AssignmentState.ACTIVE && run.record(grant).version == version) {
            "revoke mit falscher Version ändert den Zugriff"
        }
        val without = run.cast.proposer.context("access.report.read")
        expectCode(ErrorCode.ACCESS_DENIED, "revoke ohne Berechtigung mit falscher Version") {
            run.revoke(grant, version = version + 1, ctx = without)
        }
        run.revoke(grant, version = version)
        oracle(run.record(grant).version == version + 1) { "revoke mit richtiger Version" }
    }

    /** SPEC-443 Nr. 2 bis 4: die Wiederholung wirkt nicht erneut, anderer Inhalt ist `COMMAND_ID_CONFLICT`. */
    private fun repeatsByCommandId(subject: AccessGrantSubject) {
        val run = Run(subject)
        val grant = run.grant()
        val version = run.record(grant).version
        run.revoke(grant, version, commandId = "dup")
        val ended = run.record(grant)
        run.revoke(grant, version, commandId = "dup")
        oracle(run.record(grant) == ended) { "Wiederholung von revoke ändert den Zugriff: ${run.record(grant)}" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "revoke mit anderer Version") {
            run.revoke(grant, version + 7, commandId = "dup")
        }
        val other = run.grant(relation = "rel.z")
        run.revoke(other, ctx = run.cast.other.context(DELETE), commandId = "dup")
        oracle(run.record(other).state == AssignmentState.ENDED) {
            "dieselbe commandId eines anderen Principals ist unabhängig"
        }
    }
}
