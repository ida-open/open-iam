package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.AccessOfferView
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.api.RoleView
import java.time.Instant
import java.util.UUID

/** Der Zeitpunkt `now` der Fälle von Zugriff und Rollen, nach [AccessFixture.reset]. */
val FIXED_NOW: Instant = Instant.parse("2026-01-15T10:00:00Z")

/**
 * Eine Identität des Mandanten A. [person] ist der Marker für die Personenzuordnung, wo der Fixture-Vertrag diese
 * Zuordnung über den Marker abbildet (SPEC-348 Nr. 5). In [ProvisioningOrderContract] gilt für PERSON die kanonische
 * Identitätskennung mit Principal-Zuordnung. Eigenständige Kennungen können dort denselben Marker tragen.
 * [everActive] falsch: die Identität war nie `ACTIVE` (SPEC-309 Nr. 2). [assignable] falsch: die Identität ist
 * `DISABLED` mit `LEFT` (SPEC-309 Nr. 3 b)).
 */
data class IdentitySeed(
    val identityId: UUID,
    val person: String,
    val kind: IdentityKind = IdentityKind.PERSON,
    val everActive: Boolean = true,
    val assignable: Boolean = true,
)

/** Eine nicht verwaltete Beziehungsart zwischen `identity` und der Zielart [targetType] (SPEC-423 Nr. 1 a)). */
data class AccessRelation(val relationTypeId: String, val targetType: String)

/** Der Datensatz eines Zugriffs nach dem Aufruf (SPEC-424 Nr. 1); [endReason] nennt den Grund, etwa `REVOKED`. */
data class GrantRecord(val state: AssignmentState, val endReason: String?, val version: Long)

/**
 * Die Mittel des Aufrufers für die Ports von Zugriff und Rollen (SPEC-299 Nr. 2 d)): Er stellt Identitäten, Rollen,
 * Angebote, Zuweisungen und Zugriffe her und liest den Zustand eines Zugriffs. [reset] stellt die Mandanten A und B
 * ([io.github.pt9912.openiam.blf.testing.ContractTenants]) und nichts sonst bereit, stellt die Uhr auf [FIXED_NOW]
 * und nimmt jede Zuordnung zurück. Die Berechtigungen eines Aufrufs teilt `SecurityContext.permissions` zu.
 */
interface AccessFixture : FixtureClock, FixtureReads, FixtureTenants, FixtureRights {
    fun reset()

    /** Bereitet [seed] im gewählten Mandanten vor. Dieselbe Kennung ersetzt den vorhandenen Fixture-Eintrag direkt. */
    fun identity(seed: IdentitySeed)

    /** Ordnet dem Principal [actor] im gewählten Mandanten die Identität zu (SPEC-346). */
    fun link(actor: Actor, identityId: UUID)

    /** Legt eine Rolle im gewählten Mandanten an, ohne Vorschlag; sie ist lesbar und zuweisbar. */
    fun role(definition: RoleDefinition): RoleView

    /** Legt die Beziehungsart als deklariert, nicht verwaltet und entfernbar an. */
    fun declareRelation(relation: AccessRelation)

    /** Legt ein Zugriffsangebot im gewählten Mandanten an, ohne Vorschlag; seine `relationTypeId` ist deklariert. */
    fun offer(definition: AccessOfferDefinition): AccessOfferView

    /**
     * Legt einen Zugriff mit [validFrom] und [validTo] an. Der Datensatz ist `SCHEDULED`, wenn der Beginn nach `now`
     * liegt oder die Identität nie `ACTIVE` war. Sonst ist er `ACTIVE` und die Beziehung besteht.
     */
    fun grant(
        identityId: UUID,
        relationTypeId: String,
        targetId: UUID,
        validFrom: Instant? = null,
        validTo: Instant? = null,
    ): UUID

    /**
     * Legt eine direkte Zuweisung der Rolle an die Identität im gewählten Mandanten an. Sie ist `SCHEDULED` bei
     * [validFrom] nach `now`, sonst `ACTIVE`; liefert die `assignmentId`.
     */
    fun assignment(identityId: UUID, roleId: UUID, validFrom: Instant? = null): UUID

    /** Beendet die Zuweisung mit `REVOKED`; sie ist danach nicht mehr `SCHEDULED` oder `ACTIVE`. */
    fun endAssignment(assignmentId: UUID)
}
