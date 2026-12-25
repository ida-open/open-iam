package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetObjectState.DISABLED
import java.util.UUID

/**
 * Was die Provisionierung zur Anlage eines Paars festhält (SPEC-365 Nr. 3): die Kennzeichen, die vom Ziel gelieferte
 * Kennung [deliveredId] und, ob das erste Aktivieren aussteht (SPEC-319 Nr. 6).
 */
internal data class CreationEvidence(
    val proofs: List<CreationProof>, val deliveredId: String?, val activationPending: Boolean,
)

/**
 * Was der Übergang nach `VERIFIED` schreibt: am Paar [followed] statt [pair], am `account` [properties] statt denen von
 * [existing] mit den benannten Positionen [named]. [own] und [other] sind die `account_of` auf die Identität des
 * Auftrags und auf andere. [replaced] ist wahr, wenn ein vorhandenes `account`, das nicht geltend war, neu geschrieben
 * wird.
 */
internal class AccountChange(
    val order: ProvisioningOrder,
    val pair: TargetPair,
    val followed: TargetPair,
    val existing: ObjectInstance?,
    val replaced: Boolean,
    val properties: Map<String, ObjectValue>,
    val named: Set<String>,
    val own: List<RelationInstance>,
    val other: List<RelationInstance>,
) {
    /** Das `account` entsteht oder wird ersetzt. */
    val rewritten = existing == null || replaced

    /** Das Schreiben ändert `account` oder `account_of` und verlangt die erhöhende Sperre (SPEC-386 Nr. 6). */
    val changesAccount = properties != existing?.properties || rewritten && (own.isEmpty() || other.isNotEmpty())
}

/**
 * Das verwaltete Konto einer Identität in einem Ziel als Objekt `account` mit der Relation `account_of` (SPEC-253 Nr.
 * 10 b)) und der Nachweis der Anlage je Paar (`AccountCreation`, SPEC-365 Nr. 3). Die Provisionierung schreibt
 * `account` allein in der Transaktion, in der ein Auftrag `VERIFIED` wird (SPEC-253 Nr. 10 c)). Die Kennung des
 * verwalteten Zielobjekts führt das Paar (`externalId`, `stableId`); das `account` spiegelt sie und ist kein Nachweis
 * des Eigentums (SPEC-365 Nr. 3 d)). Geltend ist ein `account`, wenn das Paar `everManaged` trägt, `account_of` auf die
 * Identität des Paars zeigt und `externalId` und, wo beide eine führen, `stableId` denen des Paars gleichen. [change]
 * misst das am Stand vor dem Schreiben: Ein geltendes `account` führt [write] nach, ein anderes oder fehlendes schreibt
 * es neu (alle Attribute nach SPEC-253 Nr. 10 b) aus Paar und Verifikation, Erweiterungsattribute bleiben, `account_of`
 * auf die Identität, Paar `everManaged`); das Ersetzen eines vorhandenen nennt [AccountChange.replaced].
 * Der Nachweis der Anlage entfällt mit dem `account`, das das angelegte Objekt führt. Grenze: `serviceAccount` ist
 * `false`, weil das Lesen es nicht meldet. Ein angelegtes `account` trägt [NO_CATALOG_VERSION] als `schemaVersion`.
 */
internal class Accounts(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val clock: Clock,
    private val standCauses: StandCauseStore? = null,
) {
    private fun pair(tx: Transaction, tenantId: TenantId, targetId: String, identityId: UUID, lock: LockMode) =
        records.get(
            tx,
            tenantId,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.pairKey(targetId, identityId),
            lock,
        )?.let(ProvisioningRecords::pair)

    /** Das Paar des Auftrags unter ausschließender Sperre; im Lauf des Workers vor dem Auftrag (SPEC-386 Nr. 6). */
    fun lockPair(tx: Transaction, order: ProvisioningOrder): TargetPair? =
        pair(tx, order.tenantId, order.targetId, order.subjectId, LockMode.EXCLUSIVE)

    /**
     * Was der Übergang nach `VERIFIED` am Paar und am `account` schreibt, gemessen am gelesenen Stand; [forUpdate]
     * sperrt zuerst die Zeile des `account`, danach das Paar. Trägt die Verifikation keine `externalId`, gilt die des
     * Paars; trägt auch das Paar keine oder fehlt es, ist nichts zu schreiben: `null`.
     */
    fun change(tx: Transaction, order: ProvisioningOrder, forUpdate: Boolean): AccountChange? {
        val verification = order.verification ?: return null
        val id = accountId(order.targetId, order.subjectId)
        val existing = objects.find(tx, order.tenantId, ACCOUNT, id, forUpdate)
        val lock = if (forUpdate) LockMode.EXCLUSIVE else LockMode.NONE
        val pair = pair(tx, order.tenantId, order.targetId, order.subjectId, lock) ?: return null
        val externalId = verification.externalId ?: pair.externalId ?: return null
        val (own, other) = accountOf(tx, order.tenantId, id).partition { it.targetId == order.subjectId }
        val replaced = existing != null && !valid(existing, pair, own)
        val followed =
            (if (externalId == pair.externalId) pair
            else pair.copy(externalId = externalId, stableId = verification.stableId))
                .copy(activationPending = pair.activationPending && order.desired?.state != DISABLED)
        val written = account(order, followed, state(order, verification))
        val removed = if (existing == null || replaced) MANAGED else setOf(STABLE_ID, ACTIVATION_PENDING)
        return AccountChange(
            order, pair, followed, existing, replaced,
            properties = (existing?.properties.orEmpty() - removed) + written,
            named = removed.intersect(existing?.properties?.keys.orEmpty()) + written.keys, own, other,
        )
    }

    /**
     * Schreibt [change] im Paar und im `account` nach; mit dem Anlegen oder Neuschreiben des `account` wird
     * `everManaged` des Paars wahr. Zeile und Paar sind gesperrt.
     */
    fun write(tx: Transaction, change: AccountChange) {
        val order = change.order
        writeAccount(tx, change)
        if (change.rewritten) ensureAccountOf(tx, change)
        writePair(tx, order.tenantId, order.subjectId, change.pair,
            change.followed.copy(everManaged = change.pair.everManaged || change.rewritten))
        order.verification?.externalId?.let { dropCreation(tx, order, it) }
    }

    /** Der verifizierte Zustand; ohne Zielobjekt in der Verifikation `DISABLED`, wenn der Sollzustand es verlangt. */
    private fun state(order: ProvisioningOrder, verification: Verification): TargetObjectState? =
        verification.state
            ?: if (verification.externalId == null && order.desired?.state == DISABLED) DISABLED else null

    /** Die benannte Menge enthält die gelieferten Positionen und tatsächlich entfernten vorhandenen Eigenschaften. */
    private fun writeAccount(tx: Transaction, change: AccountChange) {
        val order = change.order
        val existing = change.existing
        val properties = change.properties
        if (existing == null) {
            val id = accountId(order.targetId, order.subjectId)
            objects.insert(
                tx,
                order.tenantId,
                ObjectInstance(order.tenantId, id, ACCOUNT, NO_CATALOG_VERSION, 1, properties),
                causes = (properties.keys + "\$id").associateWith { order.causes },
            )
        } else {
            val named = change.named.associateWith { properties[it] }
            val causes = named.keys.associateWith { order.causes }
            if (properties != existing.properties) {
                check(objects.update(tx, order.tenantId,
                    existing.copy(version = existing.version + 1, properties = properties), existing.version,
                    emptyMap(), named, causes)) { "Konto änderte sich trotz Sperre" }
            } else {
                val store = standCauses ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
                for ((attribute, cause) in causes.toSortedMap()) {
                    store.unite(tx, order.tenantId, StandKey.Position(ACCOUNT, existing.id, attribute), cause)
                }
            }
        }
    }

    /** Geltend ist [existing] bei `everManaged`, `account_of` auf die Identität ([own]) und gleicher Kennung. */
    private fun valid(existing: ObjectInstance, pair: TargetPair, own: List<RelationInstance>): Boolean =
        pair.everManaged &&
            pair.externalId != null &&
            text(existing, EXTERNAL_ID) == pair.externalId &&
            sameStableId(text(existing, STABLE_ID), pair.stableId) &&
            own.isNotEmpty()

    private fun accountOf(tx: Transaction, tenantId: TenantId, accountId: UUID): List<RelationInstance> =
        relations.bySource(tx, tenantId, ACCOUNT_OF, accountId, null, ACCOUNT_OF_LIMIT)

    private fun sameStableId(account: String?, pair: String?) = account == null || pair == null || account == pair

    private fun text(account: ObjectInstance, name: String): String? =
        (account.properties[name] as TypedValue.Text?)?.value

    /** Der gespeicherte Nachweis der Anlage des Paars; leer, solange keiner gemeldet ist. */
    fun creations(tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID): List<CreationProof> =
        creation(tx, tenantId, targetId, subjectId, LockMode.NONE).proofs()

    fun evidence(tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID): CreationEvidence {
        val creation = creation(tx, tenantId, targetId, subjectId, LockMode.NONE)
        val pair = pair(tx, tenantId, targetId, subjectId, LockMode.NONE)
        return CreationEvidence(creation.proofs(), creation?.text(DELIVERED_ID), pair?.activationPending == true)
    }

    private fun creation(
        tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID, lock: LockMode,
    ): Record? =
        records.get(tx, tenantId, ProvisioningRecords.CREATION_TABLE, creationKey(targetId, subjectId), lock)

    private fun Record?.proofs(): List<CreationProof> =
        this?.text(MARKER)?.let { listOf(CreationProof(it)) }.orEmpty()

    private fun Record.text(name: String): String? = (fields[name] as TypedValue.Text?)?.value

    /**
     * Legt den Satz `AccountCreation` vor dem ersten anlegenden Aufruf an, wo er fehlt (SPEC-365 Nr. 3), auch ohne
     * Kennzeichen; der Rückgabewert ist die schon eingetragene gelieferte Kennung.
     */
    fun prepareCreation(tx: Transaction, order: ProvisioningOrder): String? {
        val existing = creation(tx, order.tenantId, order.targetId, order.subjectId, LockMode.EXCLUSIVE)
        if (existing == null) insertCreation(tx, order.tenantId, order.targetId, order.subjectId, emptyMap())
        return existing?.text(DELIVERED_ID)
    }

    /** Der Satz entfällt, sobald ein `account` das Objekt [externalId] führt; einer mit anderer Kennung bleibt. */
    private fun dropCreation(tx: Transaction, order: ProvisioningOrder, externalId: String) {
        val existing = creation(tx, order.tenantId, order.targetId, order.subjectId, LockMode.EXCLUSIVE) ?: return
        val delivered = existing.text(DELIVERED_ID)
        if (delivered != null && delivered != externalId) return
        check(records.delete(tx, order.tenantId, ProvisioningRecords.CREATION_TABLE,
            creationKey(order.targetId, order.subjectId), Record(emptyMap()))) { "Nachweis änderte sich trotz Sperre" }
    }

    /** Speichert den Nachweis vor dem anlegenden Aufruf; ein bestehendes, anderes Kennzeichen wird nie ersetzt. */
    fun recordCreation(tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID, proof: CreationProof) {
        val existing = creation(tx, tenantId, targetId, subjectId, LockMode.EXCLUSIVE)
        val marker = existing?.text(MARKER)
        check(marker == null || marker == proof.marker) { "für das Paar besteht schon ein anderer Nachweis der Anlage" }
        val value = MARKER to TypedValue.Text(proof.marker)
        if (existing == null) insertCreation(tx, tenantId, targetId, subjectId, mapOf(value))
        else if (marker == null) updateCreation(tx, tenantId, targetId, subjectId, existing, value)
    }

    /**
     * Hält die gelieferte Kennung [externalId] am bestehenden Satz `AccountCreation` des Paars fest, auch ohne gültige
     * Lease (SPEC-365 Nr. 3 a)), und bei Active Directory `activationPending` (SPEC-319 Nr. 6). Ohne Wirkung bleibt sie
     * ohne den Satz oder ohne das gesperrte [pair], und bei [leased] falsch auch, wenn der Satz eine andere Kennung
     * trägt als [before], die beim Aufruf eingetragene.
     */
    fun delivered(
        tx: Transaction, order: ProvisioningOrder, pair: TargetPair?, externalId: String, before: String?,
        leased: Boolean,
    ) {
        if (pair == null) return
        val tenantId = order.tenantId
        val existing = creation(tx, tenantId, order.targetId, order.subjectId, LockMode.EXCLUSIVE) ?: return
        val stored = existing.text(DELIVERED_ID)
        if (stored != externalId) {
            if (!leased && stored != before) return
            updateCreation(tx, tenantId, order.targetId, order.subjectId, existing,
                DELIVERED_ID to TypedValue.Text(externalId))
        }
        startActivationPending(tx, order, pair)
    }

    /** Das Kennzeichen wies die Anlage nach: Bei Active Directory steht das erste Aktivieren aus (SPEC-319 Nr. 6). */
    fun foundByMarker(tx: Transaction, order: ProvisioningOrder, pair: TargetPair?) {
        pair?.let { startActivationPending(tx, order, it) }
    }

    private fun startActivationPending(tx: Transaction, order: ProvisioningOrder, pair: TargetPair) {
        if (pair.targetType == ACTIVE_DIRECTORY)
            writePair(tx, order.tenantId, order.subjectId, pair, pair.copy(activationPending = true))
    }

    private fun updateCreation(
        tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID, existing: Record,
        value: Pair<String, TypedValue>,
    ) {
        val expected = Record(mapOf(value.first to existing.fields[value.first]))
        check(records.update(tx, tenantId, ProvisioningRecords.CREATION_TABLE, creationKey(targetId, subjectId),
            expected, Record(mapOf(value)))) { "Nachweis änderte sich trotz Sperre" }
    }

    private fun insertCreation(
        tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID, values: Map<String, TypedValue>,
    ) = records.insert(tx, tenantId, ProvisioningRecords.CREATION_TABLE, Record(linkedMapOf(
        "target_id" to TypedValue.Text(targetId),
        "object_id" to TypedValue.Text(subjectId.toString()),
        DELIVERED_ID to null,
        MARKER to null,
        "created_at" to RecordValue.DateTime(clock.now()),
    ) + values))

    /** Die Attribute nach SPEC-253 Nr. 10 b), die das Paar und die Verifikation tragen; was keinen Wert hat, fehlt. */
    private fun account(
        order: ProvisioningOrder,
        pair: TargetPair,
        state: TargetObjectState?,
    ): Map<String, TypedValue> =
        listOfNotNull(
            TARGET_ID to TypedValue.Text(order.targetId),
            EXTERNAL_ID to TypedValue.Text(checkNotNull(pair.externalId)),
            state?.let { STATE to TypedValue.Text(it.name) },
            SERVICE_ACCOUNT to TypedValue.Bool(false),
            pair.stableId?.let { STABLE_ID to TypedValue.Text(it) },
            (ACTIVATION_PENDING to TypedValue.Bool(pair.activationPending))
            .takeIf { pair.targetType == ACTIVE_DIRECTORY },
        ).toMap()

    /** `account_of` des `account` zeigt auf die Identität des Auftrags und nur auf sie (`min` 1, `max` 1). */
    private fun ensureAccountOf(tx: Transaction, change: AccountChange) {
        val order = change.order
        val accountId = accountId(order.targetId, order.subjectId)
        change.other.forEach {
            val removed = relations.delete(tx, order.tenantId, ACCOUNT_OF, it.relationId, it.version, order.causes)
            check(removed) {
                "Relation account_of änderte sich trotz Sperre"
            }
        }
        if (change.own.isEmpty()) {
            relations.insert(
                tx,
                order.tenantId,
                RelationInstance(order.tenantId, accountId, ACCOUNT_OF, accountId, order.subjectId, 1),
                order.causes,
            )
        } else {
            val store = standCauses ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
            store.unite(tx, order.tenantId, StandKey.Edges(ACCOUNT, accountId, ACCOUNT_OF), order.causes)
        }
    }

    private fun writePair(tx: Transaction, tenantId: TenantId, subjectId: UUID, before: TargetPair, after: TargetPair) {
        if (after == before) return
        check(
            records.update(
                tx,
                tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.pairKey(before.targetId, subjectId),
                Record(mapOf("version" to TypedValue.Integer(before.version))),
                Record(
                    mapOf(
                        "external_id" to after.externalId?.let(TypedValue::Text),
                        "stable_id" to after.stableId?.let(TypedValue::Text),
                        "ever_managed" to TypedValue.Bool(after.everManaged),
                        "activation_pending" to TypedValue.Bool(after.activationPending),
                        "version" to TypedValue.Integer(before.version + 1),
                    ),
                ),
            ),
        ) { "Paar änderte sich trotz Sperre" }
    }

    companion object {
        /** `schemaVersion` des angelegten `account`: Das Modul liest keinen Katalog und kennt keinen Snapshot. */
        const val NO_CATALOG_VERSION = ""
        const val ACCOUNT = "account"
        const val ACCOUNT_OF = "account_of"
        const val TARGET_ID = "target_id"
        const val EXTERNAL_ID = "external_id"
        const val STATE = "state"
        const val SERVICE_ACCOUNT = "service_account"
        const val STABLE_ID = "stable_id"
        private const val ACTIVATION_PENDING = "activation_pending"
        private const val ACCOUNT_OF_LIMIT = 100

        /** Die Attribute, die das Paar und die Verifikation bestimmen; alle anderen sind Erweiterungsattribute. */
        private val MANAGED = setOf(TARGET_ID, EXTERNAL_ID, STATE, SERVICE_ACCOUNT, STABLE_ID, ACTIVATION_PENDING)
        private const val MARKER = "marker"
        private const val DELIVERED_ID = "delivered_id"

        /** `targetType` des Ziels mit ausstehendem erstem Aktivieren (SPEC-319 Nr. 6). */
        const val ACTIVE_DIRECTORY = "active-directory"

        /** Höchstens ein Konto je Identität und Ziel (SPEC-253 Nr. 10 b)): die Kennung folgt aus beiden. */
        fun accountId(targetId: String, identityId: UUID): UUID =
            UUID.nameUUIDFromBytes("account:$targetId:$identityId".toByteArray(Charsets.UTF_8))

        private fun creationKey(targetId: String, subjectId: UUID) =
            listOf(TypedValue.Text(targetId), TypedValue.Text(subjectId.toString()))
    }
}
