package io.github.pt9912.openiam.iam.provisioning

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
import java.util.UUID

/**
 * Das verwaltete Konto einer Identität in einem Ziel als Objekt `account` mit der Relation `account_of` (SPEC-253 Nr.
 * 10 b)) und der Nachweis der Anlage je Paar (`AccountCreation`, SPEC-365 Nr. 3). Die Provisionierung schreibt
 * `account` allein in der Transaktion, in der ein Auftrag `VERIFIED` wird (SPEC-253 Nr. 10 c)); legt sie das `account`
 * an, setzt dieselbe Transaktion `account_of` und `everManaged` des Paars. Besteht das `account` unter der festen
 * Kennung schon, überschreibt `verified` dessen `external_id` mit der Kennung des eigenen Zielobjekts und setzt weder
 * `account_of` noch `everManaged`: Ein vorhandenes `account` macht der Auftrag nicht zum verwalteten. Eine Kennung aus
 * `account` gilt allein bei einem Paar mit `everManaged`.
 * Grenze: Der Nachweis der Anlage entfällt nicht mit dem Konto, der `RecordStore` kennt kein Löschen; `serviceAccount`
 * ist `false`, weil das Lesen es nicht meldet. Zwei Grenzen gelten, weil kein Weg `account` schreibt: Ein `account` mit
 * fremder `external_id` bei einem verwalteten Paar führt den Auftrag auf das fremde Objekt, und ein vorhandenes
 * `account` ohne `everManaged` lässt nach einer Änderung des Abgleichsmerkmals ein zweites Zielobjekt entstehen, das
 * erste bleibt aktiv. Trigger: ein Weg kann `account` schreiben; Träger: die Zeile `wave-005-iam` der Roadmap
 * (Eigentumsnachweis bei einem vorhandenen `account`, `MANAGED_TYPE_WRITE_REJECTED`, SPEC-253 Nr. 10 d)).
 */
internal class Accounts(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val clock: Clock,
) {
    /**
     * Die externe Kennung des verwalteten Kontos der Identität im Ziel, `null` ohne Konto und bei einem Paar ohne
     * `everManaged`.
     */
    fun externalId(tx: Transaction, tenantId: TenantId, targetId: String, identityId: UUID): String? =
        if (everManaged(tx, tenantId, targetId, identityId)) {
            objects.find(tx, tenantId, ACCOUNT, accountId(targetId, identityId), forUpdate = false)
                ?.properties?.get(EXTERNAL_ID)?.let { (it as TypedValue.Text).value }
        } else {
            null
        }

    private fun everManaged(tx: Transaction, tenantId: TenantId, targetId: String, identityId: UUID): Boolean =
        records.get(
            tx,
            tenantId,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.pairKey(targetId, identityId),
            LockMode.NONE,
        )
            ?.let(ProvisioningRecords::pair)?.everManaged == true

    /**
     * Legt das Konto an, sobald das Zielobjekt verwaltet ist, und führt `externalId` und `state` nach dem verifizierten
     * Zustand nach; mit dem Konto wird `everManaged` des Paars wahr. Ohne Zielobjekt (`externalId` fehlt) schreibt es
     * nichts.
     */
    fun verified(tx: Transaction, order: ProvisioningOrder) {
        val verification = order.verification ?: return
        val externalId = verification.externalId ?: return
        val id = accountId(order.targetId, order.subjectId)
        val existing = objects.find(tx, order.tenantId, ACCOUNT, id, forUpdate = true)
        val properties = (existing?.properties.orEmpty() + account(order, externalId, verification.state))
        if (existing == null) {
            objects.insert(tx, order.tenantId, ObjectInstance(ACCOUNT, id, 1, properties))
            relations.insert(
                tx,
                order.tenantId,
                RelationInstance(order.tenantId, id, ACCOUNT_OF, id, order.subjectId, 1),
            )
            markEverManaged(tx, order)
        } else if (properties != existing.properties) {
            check(
                objects.update(
                    tx,
                    order.tenantId,
                    existing.copy(version = existing.version + 1, properties = properties),
                    existing.version,
                ),
            ) {
                "Konto änderte sich trotz Sperre"
            }
        }
    }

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
                    "created_at" to TypedValue.Integer(clock.now().toEpochMilli()),
                ),
            ),
        )
    }

    private fun account(
        order: ProvisioningOrder,
        externalId: String,
        state: TargetObjectState?,
    ): Map<String, TypedValue> =
        listOfNotNull(
            TARGET_ID to TypedValue.Text(order.targetId),
            EXTERNAL_ID to TypedValue.Text(externalId),
            state?.let { STATE to TypedValue.Text(it.name) },
            SERVICE_ACCOUNT to TypedValue.Bool(false),
        ).toMap()

    private fun markEverManaged(tx: Transaction, order: ProvisioningOrder) {
        val key = ProvisioningRecords.pairKey(order.targetId, order.subjectId)
        val pair = records.get(tx, order.tenantId, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE)
            ?.let(ProvisioningRecords::pair) ?: return
        if (pair.everManaged) return
        check(
            records.update(
                tx,
                order.tenantId,
                ProvisioningRecords.PAIR_TABLE,
                key,
                Record(mapOf("version" to TypedValue.Integer(pair.version))),
                Record(
                    mapOf("ever_managed" to TypedValue.Bool(true), "version" to TypedValue.Integer(pair.version + 1)),
                ),
            ),
        ) { "Paar änderte sich trotz Sperre" }
    }

    companion object {
        const val ACCOUNT = "account"
        const val ACCOUNT_OF = "account_of"
        const val TARGET_ID = "target_id"
        const val EXTERNAL_ID = "external_id"
        const val STATE = "state"
        const val SERVICE_ACCOUNT = "service_account"
        private const val MARKER = "marker"

        /** Höchstens ein Konto je Identität und Ziel (SPEC-253 Nr. 10 b)): die Kennung folgt aus beiden. */
        fun accountId(targetId: String, identityId: UUID): UUID =
            UUID.nameUUIDFromBytes("account:$targetId:$identityId".toByteArray(Charsets.UTF_8))

        private fun creationKey(targetId: String, subjectId: UUID) =
            listOf(TypedValue.Text(targetId), TypedValue.Text(subjectId.toString()))
    }
}
