package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.time.Duration
import java.time.Instant

/**
 * Sicht einer Instanz auf den Schlüsselbestand: [keys] und die Antworten von `activeKeyId` je Zweck stellt der Fall
 * frei, auch solche, die ein Provider nach Vertrag nicht gibt. Ein Zweck ohne Antwort und `keys` ohne Bestand werfen.
 * Mehrere Antworten eines Zwecks gelten der Reihe nach, die letzte bleibt.
 */
internal class GestellteSicht : PseudonymKeyProvider by MemoryPseudonymKeys(null) {
    var keys: List<PseudonymKeyState>? = emptyList()
    private val named = HashMap<KeyPurpose, ArrayDeque<String>>()

    fun names(purpose: KeyPurpose, vararg keyIds: String) {
        named[purpose] = ArrayDeque(keyIds.toList())
    }

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> = checkNotNull(keys) { "keys nicht erreichbar" }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        val answers = named[purpose].orEmpty()
        check(answers.isNotEmpty()) { "kein aktiver Schlüssel" }
        return if (answers.size > 1) named.getValue(purpose).removeFirst() else answers.first()
    }
}

/** Abgleich über [SatzWelt] mit gesteuerter Uhr; je [work] eine Instanz mit eigener Fälligkeit. */
internal class AbgleichWelt {
    var now: Instant = Instant.parse("2030-05-06T07:08:09Z")
    var ready = true
    val welt = SatzWelt(clock = { now })
    val store = RecordPseudonymKeyStore(welt.records)

    fun work(
        keys: PseudonymKeyProvider, records: RecordStore = welt.records, unit: UnitOfWork = welt.unit,
        interval: Duration = PseudonymKeyWork.PSEUDONYM_KEY_CHECK_INTERVAL,
        tenants: TenantRegistry = welt.tenants, counters: CounterStore = welt.counters, clock: Clock = Clock { now },
        checks: TenantFailureChecks? = null,
    ) = PseudonymKeyWork(
        unit, checks?.failing(tenants) ?: tenants,
        counters, records, TYPES, keys, welt.writer, clock, { ready }, interval,
        observability = checks,
    )

    /** Ein Abgleich von [tenantId] durch eine frische Instanz mit der Sicht [keys]. */
    fun reconcile(tenantId: TenantId, keys: PseudonymKeyProvider): WorkResult =
        work(keys).runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenantId))

    fun tenant(tenantId: TenantId, state: TenantState = TenantState.ACTIVE, erasureStartedAt: Instant? = null) =
        welt.unit.execute(TransactionScope.Installation) { tx ->
            welt.tenants.insert(tx, Tenant(tenantId, state, 1, Instant.EPOCH, erasureStartedAt = erasureStartedAt))
        }

    fun recorded(tenantId: TenantId): List<PseudonymKeyRecord> =
        welt.unit.execute(TransactionScope.Tenant(tenantId)) { store.readKeys(it, tenantId) }

    fun seal(tenantId: TenantId): PseudonymSealState? =
        welt.unit.execute(TransactionScope.Tenant(tenantId)) { store.readSeal(it, tenantId) }

    /** Die Ereignisse des Mandanten als Paare aus `objectRef.id` und `reasonCode`, in der Reihenfolge der Kette. */
    fun events(tenantId: TenantId): List<Pair<String, String?>> =
        welt.records(TransactionScope.Tenant(tenantId)).map { it.event.draft.objectRef.id to it.event.draft.reasonCode }

    /** Die Läufe des Mandanten ohne `run_id`, geordnet nach Art, Typ, Attribut und Schlüssel. */
    fun runs(tenantId: TenantId): List<Map<String, RecordValue?>> = welt.unit.execute(
        TransactionScope.Tenant(tenantId),
    ) {
        welt.records.find(it, tenantId, "blf_pseudonymization_run", RecordQuery(limit = 100)).records
    }.map { row -> row.fields.filterValues { it != null } - "run_id" }
        .sortedBy { row -> RUN_ORDER.joinToString("|") { row[it].toString() } }

    companion object {
        private val RUN_ORDER = listOf("kind", "type_id", "attribute_id", "destroyed_key_id", "seal_key_id")

        /** Zwei Typen mit `TOKENIZED`- und `DETERMINISTIC`-Attributen und einem ohne Pseudonymisierung. */
        val TYPES = listOf(
            SchemaSnapshot("person", "1", listOf(
                PropertyDefinition("mail", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("name", DataType.TEXT),
                PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            ), emptyList()),
            SchemaSnapshot("vehicle", "1", listOf(
                PropertyDefinition("plate", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
                PropertyDefinition("vin", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
            ), emptyList()),
        )
    }
}
