package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.InventoryRunState
import io.github.pt9912.openiam.iam.api.InventoryRunView
import java.time.Instant
import java.util.UUID

/** Driving-Contract von InventoryPort (SPEC-363, SPEC-364 und SPEC-366 Nr. 11). */
object InventoryContract {
    const val PORT_ID = "inventory"

    /** Führt jedes Szenario gegen einen frischen Adapteraufbau von [factory] aus. */
    fun run(adapterId: String, factory: () -> InventorySubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("INV-SC-01", InventoryRunScenarios::request).partial(
                "$CODE_NOT_LISTED. Worker, Connector-Seiten, Wiederanlauf und konkurrierende Replikate " +
                    "bleiben offen (SPEC-363 Nr. 2–3)",
            ),
            ContractCase("INV-SC-02", InventoryRunScenarios::report).partial(
                "Bericht als Anfangszustand. Klassifizierung, Pseudonymisierung beim Speichern, " +
                    "atomarer Wechsel, Entfernen und konkurrierende Revisionen bleiben offen (SPEC-363 Nr. 6–9)",
            ),
            ContractCase("INV-SC-03", InventoryAssignmentScenarios::preview).partial(
                "$CODE_NOT_LISTED. Ablösen, zielabhängige Normalisierung und Pseudonymisierung bleiben offen " +
                    "(SPEC-364 Nr. 2–3). Die Digest-Proben ändern Konto, Abbildungsversion, Sollversion, " +
                    "Identitätsversion, Lebenszyklusversion und Solländerungen einzeln. Der Nachweis zum " +
                    "Ausnehmungsstand folgt mit dem produktiven ID- und MATCH-Abgleich in wave-005-iam.",
            ),
            ContractCase("INV-SC-04", InventoryAssignmentScenarios::assign).partial(
                "$CODE_NOT_LISTED. Ablösen, Genehmigungspflicht bereits zugeteilter Rollen, " +
                    "Rechtezähler, physische Transaktion und fälliger Austritt vor der Entscheidung " +
                    "bleiben offen (SPEC-364 Nr. 2 und 4, SPEC-348 Nr. 2). Die Verarbeitung der gespeicherten " +
                    "Änderungsposten durch den produktiven Auftrag folgt in wave-005-iam.",
            ),
            ContractCase("INV-SC-05", InventoryExemptionScenarios::exempt).partial(
                "$CODE_NOT_LISTED. HMAC, NFC, konkurrierende Sperren und Ablage bleiben offen " +
                    "(SPEC-364 Nr. 5, SPEC-362)",
            ),
            ContractCase("INV-SC-06", InventoryExemptionScenarios::lift).partial(
                "$CODE_NOT_LISTED. Fälligkeit, Systemakteur, Wiederanlauf und CLEAR in der Ablage " +
                    "bleiben offen (SPEC-364 Nr. 6)",
            ),
            ContractCase("INV-SC-07", InventoryExemptionScenarios::list).partial(
                "Wiederhergestellte Sicht als Anfangszustand. Die Restore-Verarbeitung bleibt offen (SPEC-364 Nr. 7)",
            ),
        ),
    )
}

internal const val INVENTORY_RUN = "inventory.run"
internal const val INVENTORY_READ = "inventory.read"
internal const val INVENTORY_ASSIGN = "inventory.assign"
internal const val INVENTORY_EXEMPT = "inventory.exempt"
internal const val INVENTORY_LIFT = "inventory.exemption.lift"
internal const val INVENTORY_TARGET = "directory"
internal const val INVENTORY_OTHER = "directory-other"
internal const val INVENTORY_FOREIGN = "directory-foreign"
internal const val MAPPING_VERSION = 17L

internal class InventoryCase(subject: InventorySubject) {
    val port = subject.port
    val fixture = subject.fixture
    val cast: Cast

    init {
        fixture.reset()
        cast = Cast(fixture, aliasesShareIdentity = true)
        fixture.target(INVENTORY_TARGET, MAPPING_VERSION)
    }

    val caller: Member get() = cast.approver

    fun foreignTarget() {
        fixture.forTenant(TENANT_B).target(INVENTORY_FOREIGN, MAPPING_VERSION)
    }

    fun runSeed(
        id: Long,
        state: InventoryRunState,
        startedAt: Instant = FIXED_NOW.minusSeconds(30),
        targetId: String = INVENTORY_TARGET,
    ) = InventoryRunView(
        uuid(id), targetId, MAPPING_VERSION, state, actorRecord(caller), startedAt,
        if (state == InventoryRunState.RUNNING) null else startedAt.plusSeconds(5),
        if (state == InventoryRunState.FAILED) "INVENTORY_FAILED" else null,
        causes(caller), 1L,
    )

    fun exemptionSeed(
        id: UUID,
        targetId: String = INVENTORY_TARGET,
        state: ExemptionState = ExemptionState.ACTIVE,
        externalId: String? = "exempt-$id",
        justification: String? = if (state == ExemptionState.ACTIVE) "approved reason" else null,
    ) = AccountExemptionView(
        id, targetId, externalId, justification, null, state, actorRecord(caller), causes(caller), 7L,
    )

    fun executed(transition: String): List<AuditEventDraft> =
        fixture.auditEvents().filter { it.inventory?.transition == transition && it.outcome == "EXECUTED" }

    fun deniedWithoutTarget(member: Member, call: () -> Any?) {
        val count = fixture.auditEvents().size
        expectCode(ErrorCode.ACCESS_DENIED, "fehlende Berechtigung vor unbekanntem Ziel", call)
        val audit = fixture.auditEvents().drop(count).singleOrNull()
        oracle(audit?.actor == member.actor && audit.outcome == "REJECTED" &&
            audit.reasonCode == ErrorCode.ACCESS_DENIED.name && audit.inventory == null &&
            audit.objectRef.id != INVENTORY_FOREIGN) { "Abweisung ohne verifiziertes Ziel: $audit" }
    }
}

private fun causes(member: Member) = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actorRecord(member)))

internal fun actorRecord(member: Member) =
    ActorRecord(member.actor.issuer, member.actor.principalId, member.identityId, member.identityId)

internal fun AuditEventDraft.matchesInventory(
    member: Member,
    action: String,
    kind: String,
    id: UUID,
    targetId: String = INVENTORY_TARGET,
): Boolean = actor == member.actor && this.action == action && objectRef.kind == kind &&
    objectRef.id == id.toString() && inventory?.targetId == targetId
