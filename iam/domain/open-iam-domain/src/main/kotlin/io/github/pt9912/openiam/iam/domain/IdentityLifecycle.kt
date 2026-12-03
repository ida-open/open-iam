package io.github.pt9912.openiam.iam.domain

import java.time.Instant
import java.util.UUID

/** Identitätsart (SPEC-338 Nr. 1); kein Attribut des Typs `identity`. */
enum class IdentityKind { PERSON, SERVICE }

/** Zustand des Lebenszyklus (SPEC-224 Nr. 1). */
enum class LifecycleState { PLANNED, ACTIVE, DISABLED, DELETED }

/** Grund des Lebenszyklus (SPEC-224 Nr. 1), geschlossene Menge. */
enum class LifecycleReason { LEFT, TEMPORARY_ABSENCE, SECURITY_HOLD }

/**
 * Datensatz des Lebenszyklus einer Identität (SPEC-224 Nr. 1), soweit die Anlage über die Objektports ihn setzt. Die
 * Attribute des Objekts `identity`, auch die eine Anwendung ergänzt, gehören nicht dazu und bleiben unberührt.
 */
data class IdentityLifecycle(
    val identityId: UUID,
    val kind: IdentityKind,
    val state: LifecycleState,
    val everActive: Boolean,
    val since: Instant,
    val version: Long,
    val reason: LifecycleReason? = null,
) {
    init {
        require(version >= 1) { "version beginnt bei 1" }
        val carriesReason = state == LifecycleState.DISABLED || state == LifecycleState.DELETED
        require((reason != null) == carriesReason) { "reason steht bei DISABLED und DELETED, sonst nicht" }
        require(state != LifecycleState.DELETED || reason == LifecycleReason.LEFT) {
            "DELETED hat stets den Grund LEFT"
        }
        require(!(everActive && state == LifecycleState.PLANNED)) { "eine Identität mit everActive ist nie PLANNED" }
    }

    companion object {
        /** Typ der Identität (SPEC-110, `open-iam-identity-types`). */
        const val IDENTITY_TYPE_ID = "identity"

        /** Anlage über die Objektports: `PERSON`, `ACTIVE`, ohne Datum, Version 1 (SPEC-338 Nr. 2, SPEC-224 Nr. 2). */
        fun createdViaObjectPorts(identityId: UUID, now: Instant): IdentityLifecycle =
            IdentityLifecycle(
                identityId,
                IdentityKind.PERSON,
                LifecycleState.ACTIVE,
                everActive = true,
                since = now,
                version = 1,
            )
    }
}
