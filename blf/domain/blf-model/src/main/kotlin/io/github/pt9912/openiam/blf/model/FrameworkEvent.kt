package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.ProcessDeclarations

/** Ereignisse mit festem oder ohne Objekt (SPEC-465 Nr. 4). [field] bezeichnet das Feld in `payload`. */
enum class FrameworkEvent(val type: String, val field: String? = null, val subjectType: String? = null) {
    LIFECYCLE("IdentityLifecycleChanged.v1", "identityId", "identity"),
    ROLE("RoleChanged.v1", "roleId", "role"),
    ASSIGNMENT(RulePackageReader.ROLE_ASSIGNMENT_CHANGED, "identityId", RulePackageReader.ROLE_ASSIGNMENT_SUBJECT_TYPE),
    REQUEST("AccessRequestChanged.v1", "identityId", "identity"),
    CONFLICT("SodConflictDetected.v1", "identityId", "identity"),
    CAMPAIGN("RecertificationCampaignChanged.v1"),
    ESCALATION("RecertificationEscalated.v1"),
    DEPUTYSHIP("DeputyshipChanged.v1", "representedIdentityId", "identity"),
    OFFER("AccessOfferChanged.v1", "offerId", "access_offer"),
    GRANT("AccessGrantChanged.v1", "identityId", "identity"),
    RESPONSIBILITY("ServiceIdentityResponsibilityLost.v1", "serviceIdentityId", "identity"),
    SOURCE_HELD("SourceRunHeld.v1"),
    ;

    companion object {
        private val byType = entries.associateBy { it.type }
        fun of(type: String): FrameworkEvent? = byType[type]
    }
}

/** Beim Warten gilt für Framework-Ereignisse die Bindung des Moduls, für eigene Typen die Deklaration. */
internal fun ProcessDeclarations.acceptsWait(type: String): Boolean =
    if (FrameworkEvent.of(type) != null) emitsFrameworkEvent(type)
    else eventTypes.any { it.type == type && it.declared }
