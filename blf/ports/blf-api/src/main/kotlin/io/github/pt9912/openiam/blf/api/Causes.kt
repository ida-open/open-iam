package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Erzeuger eines Eintrags; die Menge ist abschließend (SPEC-402 Nr. 2, SPEC-121 Nr. 1). */
enum class CauseOrigin {
    COMMAND,
    APPROVAL,
    REQUEST_EXECUTION,
    DESIRED_STATE,
    PROVISIONING,
    DRIFT,
    RECALCULATION,
    ORDER_DECISION,
    REIDENTIFICATION,
    RECERTIFICATION,
    INVENTORY,
    SOURCE_RUN,
    SCHEDULE,
    DELETION,
    RESTRICTION,
    PROCESS,
    PROCESS_ABORT,
    CONFIRMATION,
    CAUSES_CONFIRMATION,
    ACTIVATION,
    TENANT,
    OPERATION,
}

/** Bindung eines Urhebers an die Handlung, die ihn allein trägt (SPEC-402 Nr. 9). */
sealed interface OnlyBy {
    data class OwnAssignment(val requestId: String) : OnlyBy

    data class Activation(val packageId: String) : OnlyBy

    data class TargetChange(val changeId: String) : OnlyBy
}

/** Ausnahme für eine Erlaubnis zu einer Identität und Beziehung (SPEC-402 Nr. 9 j)). */
data class ExemptAt(val identityId: UUID, val sourceId: UUID, val relationTypeId: String, val targetId: UUID)

/**
 * Stand einer Handlung (SPEC-348 Nr. 4) in der Form, die ein `CauseSet` trägt: Principal, die ihm zugeordnete Identität
 * und deren Person, wahlweise [onlyBy], [checked] und [exemptAt] (SPEC-402 Nr. 1). Die `causes` eines Eintrags
 * trägt der Typ nicht: Die `actors` eines `CauseSet` haben keine eigenen.
 */
data class ActorRecord(
    val issuer: String,
    val principalId: String,
    val identityId: UUID? = null,
    val personId: UUID? = null,
    val onlyBy: OnlyBy? = null,
    val checked: Boolean = false,
    val exemptAt: ExemptAt? = null,
)

/**
 * Urheber eines Eintrags (SPEC-402 Nr. 1): die Erzeuger [origins] und die Handelnden [actors]; [unknown] steht bei
 * einem Entzug ohne Angabe im Datensatz (Nr. 8). Ohne `origins` und mit leeren `actors` ohne `DRIFT`, `OPERATION` oder
 * [unknown] lässt er sich nicht bilden: `CAUSES_MISSING` (Nr. 5).
 */
class CauseSet private constructor(val origins: Set<CauseOrigin>, val actors: Set<ActorRecord>, val unknown: Boolean) {
    companion object {
        private val WITHOUT_ACTORS = setOf(CauseOrigin.DRIFT, CauseOrigin.OPERATION)

        fun of(origins: Set<CauseOrigin>, actors: Set<ActorRecord>, unknown: Boolean = false): CauseSet {
            if (origins.isEmpty()) throw BlfException(ErrorCode.CAUSES_MISSING, "ohne origins")
            if (actors.isEmpty() && !unknown && origins.none { it in WITHOUT_ACTORS })
                throw BlfException(ErrorCode.CAUSES_MISSING, "ohne actors")
            return CauseSet(origins, actors, unknown)
        }
    }

    override fun equals(other: Any?): Boolean =
        other is CauseSet && other.origins == origins && other.actors == actors && other.unknown == unknown

    override fun hashCode(): Int = listOf(origins, actors, unknown).hashCode()

    override fun toString(): String = "CauseSet(origins=$origins, actors=$actors, unknown=$unknown)"
}
