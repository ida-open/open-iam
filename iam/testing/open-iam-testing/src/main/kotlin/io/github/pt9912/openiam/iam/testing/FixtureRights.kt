package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import java.util.UUID

/** Gegenstand einer Fixture-Erlaubnis nach SPEC-299 Nr. 2 d) (2) f). */
sealed interface ResourceRef {
    data class Object(val id: UUID) : ResourceRef
    data class Relation(val sourceId: UUID, val relationTypeId: String, val targetId: UUID) : ResourceRef

    /** Vollständige Prüfer-Verknüpfungen des vorgeschlagenen Datensatzes `CAMPAIGN` im Zustand `DRAFT`. */
    data class CampaignProposal(val reviewers: List<CampaignReviewerRef>) : ResourceRef
}

/** Eine Verknüpfung des Kampagnenvorschlags nach SPEC-383 Nr. 2. */
data class CampaignReviewerRef(val identityId: UUID, val dormant: Boolean)

/** Die Berechtigungsmittel der Fixture nach SPEC-299 Nr. 2 d) (2) f). `reset` entfernt ihre Erlaubnisse. */
interface FixtureRights {
    /**
     * Erlaubt [actor] im gewählten Mandanten die Aktion [action] an [on]. Bei einem Kampagnenvorschlag vergleicht
     * die Fixture alle Paare aus Identität und Ruhezustand einschließlich ihrer Häufigkeiten, unabhängig von der
     * Reihenfolge.
     * Die Frage gilt dem vorgesehenen Prüfenden ohne `call` und `principalType` und mit seiner `REVIEWER`-
     * Verknüpfung zum selben Vorschlag in `assumed` (SPEC-312 Nr. 2 c)).
     */
    fun allow(actor: Actor, action: String, on: ResourceRef)
}
