package io.github.pt9912.openiam.iam.testing

import java.time.Instant
import java.util.UUID

/**
 * Eine Regel der Funktionstrennung (SPEC-311 Nr. 1) in der Paketversion [packageVersion]: [roleIds] nennt die
 * unverträglichen Rollen. [active] falsch: die Regel ist bekannt, gehört aber zu keiner aktiven Paketversion.
 */
data class SodRuleSeed(
    val packageId: String,
    val sodRuleId: String,
    val roleIds: List<UUID>,
    val packageVersion: String,
    val active: Boolean = true,
)

/**
 * Die Mittel des Aufrufers für die Ports der Governance (SPEC-299 Nr. 2 d)) über [AccessFixture] hinaus: Er setzt die
 * Vorgesetzte einer Identität, legt Zuweisungen mit Gültigkeit an und führt Regeln der Funktionstrennung ein.
 * [reset] nimmt auch diesen Zustand zurück.
 */
interface GovernanceFixture : AccessFixture {
    /** Setzt [managerId] als wirksame Vorgesetzte von [identityId] im Mandanten A (SPEC-337 Nr. 5). */
    fun manager(identityId: UUID, managerId: UUID)

    /**
     * Legt eine Zuweisung der Rolle [roleId] an [identityId] im Mandanten A an, ohne den Aufruf des Ports: `SCHEDULED`
     * bei [validFrom] nach `now` und bei einer Identität, die nie `ACTIVE` war, sonst `ACTIVE`; Herkunft `DIRECT`,
     * `version` [version]. Ein [validTo] vor oder gleich `now` ist erlaubt: Der Datensatz steht dann in `ACTIVE`, bevor
     * die Zeitsteuerung ihn beendet (SPEC-315 Nr. 6).
     */
    fun assignment(
        identityId: UUID,
        roleId: UUID,
        validFrom: Instant? = null,
        validTo: Instant? = null,
        version: Long = 1L,
    ): UUID

    /** Beendet die Zuweisung mit `REVOKED`, wie der Entzug des Ports. */
    fun endAssignment(assignmentId: UUID)

    /** Beendet den Zugriff mit `REVOKED`, wie der Entzug des Ports. */
    fun endGrant(grantId: UUID)

    /** Die `version` des Datensatzes der Zuweisung; `null`, wenn er fehlt. */
    fun assignmentVersion(assignmentId: UUID): Long?

    /**
     * Führt die Regel ein. Eine aktive Regel meldet die bestehenden Konflikte der Identitäten (SPEC-311 Nr. 6) mit
     * `RULE_ACTIVATION` und der Paketversion als `causeRef`.
     */
    fun sodRule(rule: SodRuleSeed)
}
