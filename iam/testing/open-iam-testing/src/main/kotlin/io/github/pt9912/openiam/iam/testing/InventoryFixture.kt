package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.InventoryEntryView
import io.github.pt9912.openiam.iam.api.InventoryPort
import io.github.pt9912.openiam.iam.api.InventoryRunView
import io.github.pt9912.openiam.iam.api.TargetGrant
import java.util.UUID

/** Der aktuelle Zustand eines Zielfelds und sein Sollwert für die Erstübernahme (SPEC-364 Nr. 3). */
data class InventoryFieldSeed(
    val name: String,
    val sourceAttribute: String,
    val actual: List<TypedValue>?,
    val desired: List<TypedValue>?,
)

/**
 * Ein gefundenes Konto und die Eingaben seiner Sollzustandsdifferenz. [match] nennt die eindeutig getroffene
 * Identität, falls vorhanden. [active] ist sein Zielzustand vor einer Maßnahme (SPEC-363, SPEC-364).
 */
data class InventoryAccountSeed(
    val externalId: String,
    val match: UUID?,
    val fields: List<InventoryFieldSeed> = emptyList(),
    val actualGrants: Set<TargetGrant> = emptySet(),
    val desiredGrants: Set<TargetGrant> = emptySet(),
    val technical: Boolean = false,
    val managed: Boolean = false,
    val serviceAccount: Boolean = false,
    val administrativeRights: Boolean = false,
    val active: Boolean = true,
    val desiredActive: Boolean = true,
    val desiredPresent: Boolean = true,
    val adoptionInProgress: Boolean = false,
    val stableId: String? = null,
)

/** Einzelner gespeicherter Berichtseintrag. [sourceAttributes] bildet Zielfelder auf Quellattribute ab. */
data class InventoryReportEntrySeed(
    val view: InventoryEntryView,
    val sourceAttributes: Map<String, String> = emptyMap(),
)

/** Art und Name eines gespeicherten Änderungspostens (SPEC-364 Nr. 1). */
data class InventoryAdoptionChange(val kind: DifferenceKind, val name: String)

/** Ein gespeicherter AccountAdoption mit seiner Auftragsreferenz, unabhängig vom Zielzustand. */
data class InventoryAdoptionRecord(
    val identityId: UUID,
    val externalId: String,
    val orderId: UUID,
    val desiredVersion: Long,
    val previewDigest: String,
    val confirmedBy: ActorRecord,
    val changes: List<InventoryAdoptionChange>,
)

/** Minimale Sicht eines für die Zuordnung gespeicherten Auftrags. */
data class InventoryOrderRecord(val orderId: UUID, val identityId: UUID, val desiredVersion: Long)

/** Die unabhängig gespeicherten Versionen der Identität und ihres Lebenszyklus (SPEC-364 Nr. 3). */
data class InventoryIdentityVersions(val identity: Long, val lifecycle: Long)

/** Aufbaumittel für externe Daten und gespeicherte Anfangszustände der Bestandsaufnahme (SPEC-299 Nr. 2 d)). */
interface InventorySetup {
    /** Legt ein Ziel mit einer Standardabbildung an oder ändert deren Version. Null steht für keine Abbildung. */
    fun target(targetId: String, mappingVersion: Long?)

    /** Legt ein Konto im Ziel an oder ersetzt seinen Zustand anhand der externen Kennung. */
    fun account(targetId: String, seed: InventoryAccountSeed)

    /** Bereitet einen Lauf vor. Bei COMPLETED kann sein gespeicherter Bericht mitgegeben werden. */
    fun storedRun(run: InventoryRunView, report: List<InventoryReportEntrySeed> = emptyList())

    /** Legt eine Ausnehmung als Anfangszustand an, auch als wiederhergestellte Sicht. */
    fun storedExemption(exemption: AccountExemptionView)

    /** Bereitet die Sollversion eines Identität-Ziel-Paars ohne offenen Auftrag vor. */
    fun storedDesiredVersion(targetId: String, identityId: UUID, version: Long)

    /** Setzt die Versionen einer vorhandenen Identität, ohne Daten oder Lebenszykluszustand zu ändern. */
    fun storedIdentityVersions(identityId: UUID, versions: InventoryIdentityVersions)

    /** Stellt die Verantwortung der PERSON für die Dienstidentität her (SPEC-348 Nr. 5). */
    fun responsible(serviceId: UUID, personId: UUID)
}

/** Lesemittel für gemeinschaftliche und ausbleibende Wirkungen von Anforderung und Zuordnung. */
interface InventoryReads {
    fun runs(targetId: String): List<InventoryRunView>
    fun account(targetId: String, externalId: String): InventoryAccountSeed?
    fun adoptions(targetId: String): List<InventoryAdoptionRecord>
    fun orders(targetId: String): List<InventoryOrderRecord>
    fun desiredVersion(targetId: String, identityId: UUID): Long
}

/** Ressourcenbezogene Leseberechtigung am Quellattribut einer bestimmten Identität (SPEC-126). */
interface InventoryRights {
    fun allowAttributeRead(actor: Actor, identityId: UUID, attributeId: String)
}

/** Aufbau, Beobachtung, Mandant, Uhr und Rechte für die sieben Operationen von InventoryPort. */
interface InventoryFixture : AccessFixture, InventorySetup, InventoryReads, InventoryRights {
    override fun forTenant(tenantId: String): InventoryFixture
}

/** Der Driving Port des Aufrufers und seine Aufbaumittel (SPEC-299 Nr. 2 d)). */
class InventorySubject(val port: InventoryPort, val fixture: InventoryFixture)
