package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.api.DirectoryReason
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
 * [reset] nimmt auch diesen Zustand zurück. Der frische Aufbau verwendet `ACCESS_REQUEST_PERIOD` mit dem Standard
 * von 14 Tagen (SPEC-323). Zeitsteuerung und Ausführungs-Worker bleiben während der Szenarien angehalten. Die Uhr
 * bestimmt den Zeitpunkt am Port, ohne Hintergrundarbeit zu starten (SPEC-310 Nr. 4 und 6, SPEC-315 Nr. 5 und 6).
 * [FixtureRights.allow] bindet die Erlaubnis eines Prüfenden an den Kampagnenvorschlag.
 */
interface GovernanceFixture : AccessFixture {
    /** Setzt [managerId] als wirksame Vorgesetzte von [identityId] im Mandanten A (SPEC-337 Nr. 5). */
    fun manager(identityId: UUID, managerId: UUID)

    /**
     * Wie [AccessFixture.assignment], mit Ende [validTo] und `version` [version]; `SCHEDULED` auch bei einer Identität,
     * die nie `ACTIVE` war. Ein [validTo] vor oder gleich `now` ist erlaubt: Der Datensatz steht dann in `ACTIVE`,
     * bevor die Zeitsteuerung ihn beendet (SPEC-315 Nr. 6).
     */
    fun assignmentWith(
        identityId: UUID,
        roleId: UUID,
        validFrom: Instant? = null,
        validTo: Instant? = null,
        version: Long = 1L,
    ): UUID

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

/** Auslöser im Mandanten A (SPEC-299 Nr. 2 d) (2) e)), jeweils bis zum Commit der ausgelösten Änderung. */
interface GovernanceTriggers {
    /** Löst `DEACTIVATE` am Lebenszyklus der Identität aus. */
    fun deactivate(identityId: UUID, reason: DirectoryReason)

    /** Stellt die Rückkehr einer ausgetretenen oder die Reaktivierung einer gesperrten Identität her. */
    fun returnToActive(identityId: UUID)

    /** Ändert die wirksame Vorgesetzte über den Weg der Identitätsverwaltung (SPEC-337 Nr. 5). */
    fun changeManager(identityId: UUID, managerId: UUID)
}

/** Mittel für Governance-Fälle, die einen Anlass der Identitätsverwaltung auslösen (SPEC-299 Nr. 2 d)). */
interface GovernanceChangeFixture : GovernanceFixture, GovernanceTriggers
