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
 * Das verwaltete Konto einer Identität in einem Ziel als Objekt `account` mit der Relation `account_of` (SPEC-253 Nr.
 * 10 b)) und der Nachweis der Anlage je Paar (`AccountCreation`, SPEC-365 Nr. 3). Die Provisionierung schreibt
 * `account` allein in der Transaktion, in der ein Auftrag `VERIFIED` wird (SPEC-253 Nr. 10 c)). Die Kennung des
 * verwalteten Zielobjekts führt das Paar (`externalId`, `stableId`); das `account` spiegelt sie und ist kein Nachweis
 * des Eigentums (SPEC-365 Nr. 3 d)). Geltend ist ein `account`, wenn das Paar `everManaged` trägt, `account_of` auf die
 * Identität des Paars zeigt und `externalId` und, wo beide eine führen, `stableId` denen des Paars gleichen. `verified`
 * misst das am Stand vor der Transaktion: Ein geltendes `account` führt es nach, ein anderes oder fehlendes schreibt es
 * neu (alle Attribute nach SPEC-253 Nr. 10 b) aus Paar und Verifikation, Erweiterungsattribute bleiben, `account_of`
 * auf die Identität, Paar `everManaged`) und meldet das Ersetzen eines vorhandenen mit dem Rückgabewert.
 * Grenze: Der Nachweis der Anlage entfällt nicht mit dem Konto, der `RecordStore` kennt kein Löschen; `serviceAccount`
 * ist `false`, weil das Lesen es nicht meldet. Ein angelegtes `account` trägt [NO_CATALOG_VERSION] als `schemaVersion`.
 */
internal class Accounts(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val clock: Clock,
    private val standCauses: StandCauseStore? = null,
) {
    /** Die externe Kennung des verwalteten Zielobjekts des Paars, `null` ohne Kennung am Paar. */
    fun externalId(tx: Transaction, tenantId: TenantId, targetId: String, identityId: UUID): String? =
        pair(tx, tenantId, targetId, identityId, LockMode.NONE)?.externalId

    private fun pair(tx: Transaction, tenantId: TenantId, targetId: String, identityId: UUID, lock: LockMode) =
        records.get(
            tx,
            tenantId,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.pairKey(targetId, identityId),
            lock,
        )?.let(ProvisioningRecords::pair)

    /**
     * Führt Kennung und Zustand des verifizierten Zielobjekts im Paar und im `account` nach; mit dem Anlegen oder
     * Neuschreiben des `account` wird `everManaged` des Paars wahr. Trägt die Verifikation keine `externalId`, gilt die
     * des Paars; trägt auch das Paar keine, schreibt es nichts. Ohne Paar schreibt es nichts. Der Rückgabewert ist
     * wahr, wenn ein vorhandenes `account`, das nicht geltend war, neu geschrieben wurde.
     */
    fun verified(tx: Transaction, order: ProvisioningOrder): Boolean {
        val verification = order.verification ?: return false
        val pair = pair(tx, order.tenantId, order.targetId, order.subjectId, LockMode.EXCLUSIVE) ?: return false
        val externalId = verification.externalId ?: pair.externalId ?: return false
        val id = accountId(order.targetId, order.subjectId)
        val existing = objects.find(tx, order.tenantId, ACCOUNT, id, forUpdate = true)
        val replaced = existing != null && !valid(tx, order, existing, pair)
        val followed =
            if (externalId == pair.externalId) pair
            else pair.copy(externalId = externalId, stableId = verification.stableId)
        val written = account(order, followed, state(order, verification))
        write(tx, order, existing, written, existing == null || replaced)
        if (existing == null || replaced) ensureAccountOf(tx, order, id)
        writePair(tx, order, pair, followed.copy(everManaged = pair.everManaged || existing == null || replaced))
        return replaced
    }

    /** Der verifizierte Zustand; ohne Zielobjekt in der Verifikation `DISABLED`, wenn der Sollzustand es verlangt. */
    private fun state(order: ProvisioningOrder, verification: Verification): TargetObjectState? =
        verification.state
            ?: if (verification.externalId == null && order.desired.state == DISABLED) DISABLED else null

    /** [all] streicht die vorhandenen verwalteten Attribute, danach schreibt [written] die Werte des Paars.
     * Die benannte Menge enthält die gelieferten Positionen und tatsächlich entfernten vorhandenen Eigenschaften.
     */
    private fun write(
        tx: Transaction,
        order: ProvisioningOrder,
        existing: ObjectInstance?,
        written: Map<String, TypedValue>,
        all: Boolean,
    ) {
        val replaced = if (all) MANAGED else setOf(STABLE_ID)
        val properties = (existing?.properties.orEmpty() - replaced) + written
        if (existing == null) {
            val id = accountId(order.targetId, order.subjectId)
            objects.insert(
                tx,
                order.tenantId,
                ObjectInstance(order.tenantId, id, ACCOUNT, NO_CATALOG_VERSION, 1, properties),
                causes = (properties.keys + "\$id").associateWith { order.causes },
            )
        } else {
            val named = (replaced.intersect(existing.properties.keys) + written.keys).associateWith { properties[it] }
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

    /** Geltend ist [existing] bei `everManaged`, `account_of` auf die Identität des Auftrags und gleicher Kennung. */
    private fun valid(tx: Transaction, order: ProvisioningOrder, existing: ObjectInstance, pair: TargetPair): Boolean =
        pair.everManaged &&
            pair.externalId != null &&
            text(existing, EXTERNAL_ID) == pair.externalId &&
            sameStableId(text(existing, STABLE_ID), pair.stableId) &&
            accountOf(tx, order.tenantId, existing.id).any { it.targetId == order.subjectId }

    private fun accountOf(tx: Transaction, tenantId: TenantId, accountId: UUID): List<RelationInstance> =
        relations.bySource(tx, tenantId, ACCOUNT_OF, accountId, null, ACCOUNT_OF_LIMIT)

    private fun sameStableId(account: String?, pair: String?) = account == null || pair == null || account == pair

    private fun text(account: ObjectInstance, name: String): String? =
        (account.properties[name] as TypedValue.Text?)?.value

    /** Der gespeicherte Nachweis der Anlage des Paars; leer, solange keiner gemeldet ist. */
    fun creations(tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID): List<CreationProof> =
        records.get(tx, tenantId, ProvisioningRecords.CREATION_TABLE, creationKey(targetId, subjectId), LockMode.NONE)
            ?.let { listOf(CreationProof((it.fields.getValue(MARKER) as TypedValue.Text).value)) }
            .orEmpty()

    /** Speichert den Nachweis vor dem anlegenden Aufruf; ein bestehender, anderer Nachweis wird nie ersetzt. */
    fun recordCreation(tx: Transaction, tenantId: TenantId, targetId: String, subjectId: UUID, proof: CreationProof) {
        val existing = creations(tx, tenantId, targetId, subjectId).singleOrNull()
        if (existing != null) {
            check(existing == proof) { "für das Paar besteht schon ein anderer Nachweis der Anlage" }
            return
        }
        records.insert(
            tx,
            tenantId,
            ProvisioningRecords.CREATION_TABLE,
            Record(
                linkedMapOf(
                    "target_id" to TypedValue.Text(targetId),
                    "object_id" to TypedValue.Text(subjectId.toString()),
                    MARKER to TypedValue.Text(proof.marker),
                    "created_at" to RecordValue.DateTime(clock.now()),
                ),
            ),
        )
    }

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
        ).toMap()

    /** `account_of` des `account` zeigt auf die Identität des Auftrags und nur auf sie (`min` 1, `max` 1). */
    private fun ensureAccountOf(tx: Transaction, order: ProvisioningOrder, accountId: UUID) {
        val (own, other) = accountOf(tx, order.tenantId, accountId).partition { it.targetId == order.subjectId }
        other.forEach {
            val removed = relations.delete(tx, order.tenantId, ACCOUNT_OF, it.relationId, it.version, order.causes)
            check(removed) {
                "Relation account_of änderte sich trotz Sperre"
            }
        }
        if (own.isEmpty()) {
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

    private fun writePair(tx: Transaction, order: ProvisioningOrder, before: TargetPair, after: TargetPair) {
        if (after == before) return
        check(
            records.update(
                tx,
                order.tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.pairKey(order.targetId, order.subjectId),
                Record(mapOf("version" to TypedValue.Integer(before.version))),
                Record(
                    mapOf(
                        "external_id" to after.externalId?.let(TypedValue::Text),
                        "stable_id" to after.stableId?.let(TypedValue::Text),
                        "ever_managed" to TypedValue.Bool(after.everManaged),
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

        /** Höchstens ein Konto je Identität und Ziel (SPEC-253 Nr. 10 b)): die Kennung folgt aus beiden. */
        fun accountId(targetId: String, identityId: UUID): UUID =
            UUID.nameUUIDFromBytes("account:$targetId:$identityId".toByteArray(Charsets.UTF_8))

        private fun creationKey(targetId: String, subjectId: UUID) =
            listOf(TypedValue.Text(targetId), TypedValue.Text(subjectId.toString()))
    }
}
