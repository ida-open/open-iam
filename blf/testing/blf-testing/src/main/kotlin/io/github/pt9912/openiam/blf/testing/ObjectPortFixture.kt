package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

/**
 * Berechtigungen eines Principals an den Objekt-Ports (SPEC-383). [readTypes] sind `object.read` für jedes Objekt des
 * Typs (`ALL_OF_TYPE`), [readObjects] `object.read` allein für diese Objekte. [create], [update] und [delete] nennen
 * Typen, [createRelation] und [deleteRelation] Relationsarten; ein Recht gilt für jedes Objekt des Typs bzw. jede
 * Relation der Art. `relation.create` für eine Relationsart ohne Deklaration ist auch dann verweigert, wenn
 * [createRelation] sie nennt (SPEC-382 Nr. 1 h)).
 *
 * Attribute folgen dem Recht am Objekt (SPEC-382 Nr. 9 d)): `attribute.read` dem Leserecht, `attribute.write` dem Recht
 * zum Ändern bzw. Anlegen. Ausgenommen sind je Kennung [hiddenAttributes] (`attribute.read` ist `HIDE`),
 * [deniedAttributes] (`attribute.read` ist `DENY`) und [unwritableAttributes] (`attribute.write` ist `DENY`).
 */
data class ObjectRights(
    val readTypes: Set<String> = emptySet(),
    val readObjects: Set<UUID> = emptySet(),
    val create: Set<String> = emptySet(),
    val update: Set<String> = emptySet(),
    val delete: Set<String> = emptySet(),
    val createRelation: Set<String> = emptySet(),
    val deleteRelation: Set<String> = emptySet(),
    val hiddenAttributes: Set<String> = emptySet(),
    val deniedAttributes: Set<String> = emptySet(),
    val unwritableAttributes: Set<String> = emptySet(),
)

/** Eine Relationsart der Installation (SPEC-253 Nr. 2): Quell- und Zieltyp, Kardinalität und Lesbarkeit. */
data class RelationDeclaration(
    val relationTypeId: String,
    val sourceTypeId: String,
    val targetTypeId: String,
    val min: Int = 0,
    val max: Int? = null,
    val readableViaObjectPorts: Boolean = true,
)

/**
 * Mittel des Aufrufers, den Zustand hinter den Driving Ports herzustellen, den die Ports nicht herstellen: die
 * Typen mit ihren Attributen, darunter die berechneten (SPEC-440 Nr. 2 g)) und die pseudonymisierten (SPEC-235
 * Nr. 1), die Relationsarten der Installation, die Kennungen der nächsten Anlagen, die Initialisierung, den Zustand
 * der Mandanten, den Schlüsselstand der Pseudonymisierung (SPEC-236 Nr. 3 und Nr. 4, SPEC-246) und die Principals.
 * Ein frischer Aufbau führt je Mandant einen aktiven, erfassten `MAC`-Schlüssel `mac-1` und einen aktiven, erfassten
 * `VAULT`-Schlüssel `vault-1`, je 256 Bit, ohne erreichte Siegelungsgrenze.
 */
interface ObjectPortFixture {
    /** Die Version des Snapshots der Installation (SPEC-440 Nr. 2 g)). */
    val schemaVersion: String

    /**
     * Legt den Typ [typeId] mit den Attributen [attributes] an, davon die berechneten in [calculated] und die
     * pseudonymisierten in [pseudonymized] mit ihrer Art.
     */
    fun declareType(
        typeId: String,
        attributes: Set<String>,
        calculated: Set<String> = emptySet(),
        pseudonymized: Map<String, PseudonymizationMode> = emptyMap(),
    )

    fun declareRelation(declaration: RelationDeclaration)

    /** Die nächsten Anlagen, von Objekt und Relation, tragen diese Kennungen in dieser Reihenfolge. */
    fun nextIds(vararg ids: UUID)

    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch). */
    fun setReady(ready: Boolean)

    /** Setzt den Zustand des Mandanten (SPEC-301 Nr. 1); ein nicht genannter Mandant ist `ACTIVE`. */
    fun setTenantState(tenantId: TenantId, state: TenantState)

    /**
     * Der Schlüsselsatz des Mandanten hinter dem Port der Schlüssel: [keys] nennt `keys`, [active] je Zweck das
     * Ergebnis von `activeKeyId`; fehlt ein Zweck, ist `activeKeyId` eine Ausnahme.
     */
    fun setKeys(tenantId: TenantId, keys: List<PseudonymKeyState>, active: Map<KeyPurpose, String>)

    /**
     * Der Abgleich des Frameworks mit dem Schlüsselsatz läuft (SPEC-236 Nr. 4): Was `keys` nennt, ist danach erfasst,
     * mit `activatedAt` für den aktiven Schlüssel und den Zeitpunkten des Zustands; erfasst bleibt auch, was `keys`
     * später nicht mehr nennt.
     */
    fun recordKeys(tenantId: TenantId)

    /**
     * Der Provider hat unter dem aktiven `VAULT`-Schlüssel des Mandanten noch [remaining] Siegelungen (SPEC-246):
     * Jede weitere Siegelung zählt, und ohne Rest verweigert `seal`. Ein Schlüssel, der später aktiv wird, beginnt mit
     * der Höchstzahl.
     */
    fun limitSeals(tenantId: TenantId, remaining: Long)

    /** Ein Principal `(issuer, principalId)` des Mandanten mit den Rechten [rights]. */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        rights: ObjectRights,
        issuer: String = "contract-issuer",
    ): SecurityContext
}

/** Aufbau der Szenarien der Objekt-Ports: die beiden Driving Ports und die Fixture dahinter. */
class ObjectPortsSubject(
    val commands: ObjectCommandPort,
    val queries: ObjectQueryPort,
    val fixture: ObjectPortFixture,
) {
    private val sequence = AtomicInteger()

    /** Eine `commandId`, die in diesem Aufbau noch nicht vergeben ist. */
    internal fun commandId(prefix: String = "c"): String = "$prefix-${sequence.incrementAndGet()}"
}
