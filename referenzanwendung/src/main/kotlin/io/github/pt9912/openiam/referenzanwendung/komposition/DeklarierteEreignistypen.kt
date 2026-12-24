package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InitializationFailed

/**
 * Ereignistypen, die die Anwendung deklariert (SPEC-005 Nr. 5 a)): Jeder Name entspricht als Ganzes [NAME], steht einmal
 * und gleicht keinem aus [FRAMEWORK]; sonst endet [of] mit `EVENT_CONFIGURATION_INVALID`.
 */
internal object DeklarierteEreignistypen {
    private const val PARAMETER = "declaredEventTypes"
    private val NAME = Regex("[A-Za-z0-9]+\\.v[1-9][0-9]*")

    /**
     * Alle Ereignisse des Frameworks nach SPEC-465 Nr. 4, auch die der Module, die diese Komposition nicht einbindet.
     * Kopplung: Ein neuer Typ in SPEC-465 Nr. 4 kommt hier hinzu.
     */
    val FRAMEWORK = setOf(
        "ObjectChanged.v2", "RelationChanged.v2", "IdentityLifecycleChanged.v1", "RoleChanged.v1",
        "RoleAssignmentChanged.v1", "AccessRequestChanged.v1", "SodConflictDetected.v1",
        "RecertificationCampaignChanged.v1", "RecertificationEscalated.v1", "DeputyshipChanged.v1",
        "AccessOfferChanged.v1", "AccessGrantChanged.v1", "ServiceIdentityResponsibilityLost.v1", "SourceRunHeld.v1",
    )

    fun of(types: List<String>): List<EventTypeDeclaration> {
        val valid = types.all { NAME.matches(it) && it !in FRAMEWORK } && types.toSet().size == types.size
        if (!valid) throw InitializationFailed(ErrorCode.EVENT_CONFIGURATION_INVALID, parameter = PARAMETER)
        return types.map { EventTypeDeclaration(it, declared = true) }
    }
}
