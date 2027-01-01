package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.ApprovalTuple
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationStore
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/**
 * Katalog und Allowlist (`RulePackageCatalog`, `TenantAllowlist`) über der Datenhaltung im Speicher ([SatzWelt]):
 * Tabellen von `blf-catalog` im Satzspeicher, Mandanten, Rechtezähler, Aufträge und Kette über die gebundenen Fakes.
 * Eine [Instanz] ist eine Komposition; zwei Instanzen über derselben Welt teilen die Daten, nicht ihren Zustand im
 * Speicher.
 */
internal class KatalogWelt(val clock: Clock = Clock { NOW }) {
    val welt = SatzWelt(INSTALLATION, clock)
    val unit get() = welt.unit
    val historie = HistorienLesen()

    /** Aufträge der Aktivierung, gebunden an die Fälle von `RecalculationStore` (`MemoryContracts`). */
    val jobs = MemoryRecalculationStore(null)

    /** Satzspeicher, der jedes Lesen der Tabelle `blf_allowlist` in [historie] zählt. */
    val records: RecordStore = object : RecordStore by welt.records {
        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? = welt.records.get(tx, tenantId, table, key, lock).also { if (table == ALLOWLIST) historie.gelesen() }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
            welt.records.find(tx, tenantId, table, query).also { if (table == ALLOWLIST) historie.gelesen() }
    }

    /** Ein Anhängen an die Kette, das [scheitertAuditBei] trifft, scheitert mit dessen Fehler. */
    var scheitertAuditBei: ((AuditEventDraft) -> RuntimeException?)? = null
    val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            events.firstNotNullOfOrNull { scheitertAuditBei?.invoke(it) }?.let { throw it }
            welt.writer.append(tx, scope, events)
        }
    }

    fun tenant(state: TenantState = TenantState.ACTIVE): TransactionScope.Tenant {
        val scope = scope()
        welt.tenant(scope.tenantId, state)
        return scope
    }

    fun scope() = TransactionScope.Tenant(TenantId("allowlist-" + UUID.randomUUID().toString().take(12)))

    /** Komposition über dieser Welt; [legacyKeys] prüft unversionierte Belege. */
    inner class Instanz(
        legacyKeys: List<AllowlistEntry> = emptyList(),
        declarations: ProcessDeclarations? = null,
        snapshots: List<SchemaSnapshot> = listOf(IDENTITY),
    ) {
        var initialized = true
        val allowlist = TenantAllowlist(unit, records, welt.tenants, audit, clock, INSTALLATION) { initialized }
        private val participant = declarations?.let { declared ->
            object : ActivationParticipant {
                override fun declarations() = declared

                override fun activated(publication: RegularPublication) = Unit
            }
        }
        val catalog = RulePackageCatalog(
            unit, records, Berechtigung, audit, snapshots, participant, clock, INSTALLATION, allowlist,
            welt.counters, legacyKeys = { legacyKeys }, activationJobs = zugang(jobs),
        )
        val view: CatalogView get() = catalog

        fun submit(scope: TransactionScope.Tenant, file: ByteArray, approval: PackageApproval): RuleStand =
            catalog.submit(context(scope), file, approval).stand

        fun activate(scope: TransactionScope.Tenant, stand: RuleStand): RuleStand =
            catalog.activate(context(scope), stand.packageId, stand.version, stand.digest)

        fun load(scope: TransactionScope.Tenant, stand: RuleStand): RuleStand = unit.execute(scope) { tx ->
            checkNotNull(catalog.standContent(tx, scope.tenantId, stand.packageId, stand.version)).stand
        }
    }

    fun context(scope: TransactionScope.Tenant) = SecurityContext(
        principalId = "admin", principalType = "USER", issuer = ISSUER,
        tenantId = scope.tenantId.value, identityId = null, permissions = setOf("iam-admin"),
        authenticatedAt = NOW, correlationId = UUID.randomUUID().toString(),
    )

    fun events(scope: TransactionScope.Tenant): List<AuditEventDraft> = welt.records(scope).map { it.event.draft }

    fun allowlistEvents(scope: TransactionScope.Tenant) = events(scope).filter { it.action == "ALLOWLIST_CHANGE" }

    /** Prüfung der Kette von [scope] durch `StoredAuditVerifier` ohne Prüfpunkte. */
    fun verify(scope: TransactionScope.Tenant) =
        StoredAuditVerifier(unit, welt.chain, welt.tenants, MemoryAuditKeys(null), INSTALLATION) { true }
            .verifyChain(scope.tenantId, null)

    /** Die Spalte [column] der Quittung von [stand], ersetzt durch [change]; liefert den vorigen Wert. */
    fun changeReceipt(scope: TransactionScope.Tenant, stand: RuleStand, column: String, change: (String) -> String) =
        unit.execute(scope) { tx ->
            val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
            val old = checkNotNull(welt.records.get(tx, scope.tenantId, RECEIPT, key, LockMode.EXCLUSIVE))
                .fields.getValue(column) as TypedValue.Text
            val updated = TypedValue.Text(change(old.value))
            check(old != updated)
            check(welt.records.update(tx, scope.tenantId, RECEIPT, key, Record(mapOf(column to old)),
                Record(mapOf(column to updated))))
            old.value
        }

    /** Die gespeicherte Quittung von [stand] mit ihrem Text der Spalte `signatures`. */
    fun receipt(scope: TransactionScope.Tenant, stand: RuleStand): String = unit.execute(scope) { tx ->
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val row = checkNotNull(welt.records.get(tx, scope.tenantId, RECEIPT, key, LockMode.NONE))
        (row.fields.getValue("signatures") as TypedValue.Text).value
    }

    /** Erlaubt jede Frage eines Mandanten; der Aufrufer ist der Principal des Kontexts. */
    object Berechtigung : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(checkNotNull(context.tenantId)),
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> =
            questions.map { PolicyDecision(PolicyDecision.Outcome.ALLOW) }
    }

    /** Zählt Lesezugriffe auf die Schlüsselhistorie; [afterRead] erhält die Zahl nach jedem Lesen. */
    class HistorienLesen {
        private val reads = AtomicInteger()
        var afterRead: ((Int) -> Unit)? = null
        var count: Int
            get() = reads.get()
            set(value) = reads.set(value)

        fun gelesen() {
            val read = reads.incrementAndGet()
            afterRead?.invoke(read)
        }
    }

    companion object {
        const val INSTALLATION = "iam-test"
        const val ISSUER = "https://idp.example"
        const val ALLOWLIST = "blf_allowlist"
        const val RECEIPT = "blf_rule_package_receipt"
        val NOW: Instant = Instant.parse("2026-12-08T12:00:00Z")
        val SYSTEM = Actor("system", "allowlist")

        val IDENTITY = SchemaSnapshot(
            "identity",
            listOf(
                AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
            ).associateBy { it.attributeId },
        )

        /** Paket, das `display_name` aus `given_name` rechnet; [source] ersetzt die gelesene Spalte. */
        fun paket(version: String = "1.0.0", source: String = "given_name", packageId: String = "anzeige") =
            """{"formatVersion": "1", "packageId": "$packageId", "version": "$version", "schemaRefs": ["identity"],
               "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE",
                 "attributeId": "display_name", "value": {"op": "trim", "args": [{"op": "attr", "source": "resource",
                 "name": "$source"}]}}}]}""".toByteArray()

        /** Zugang der Aktivierung zu den Aufträgen in [jobs]. */
        fun zugang(jobs: RecalculationStoreInputs) =
            ActivationJobAccess(jobs::insertActivation, jobs::openActivations, jobs::updateActivation)

        fun assertCode(code: ErrorCode, work: () -> Any?) {
            assertEquals(code, assertThrows<BlfException> { work() }.code)
        }
    }
}

/**
 * Ersteller und Freigebender: je ein Ed25519-Schlüsselpaar dieser Instanz. [eintraege] führt beide öffentlichen
 * Schlüssel mit ihren Principals; [nachweis] unterschreibt ein Paket für einen Mandanten der Installation
 * [KatalogWelt.INSTALLATION] mit der festen Zeit [SIGNED_AT].
 */
internal class Freigabe {
    private val ersteller = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
    private val freigebender = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()

    val eintraege: List<AllowlistEntry> = listOf(eintrag(ERSTELLER, ersteller), eintrag(FREIGEBER, freigebender))

    /** Nachweis für [paket] im Mandanten [tenantId]; [freigabe] falsch lässt die Unterschrift des Freigebenden weg. */
    fun nachweis(tenantId: TenantId, paket: ByteArray, freigabe: Boolean = true): PackageApproval {
        val read = PackageEnvelope.read(paket)
        val scope = TransactionScope.Tenant(tenantId)
        val tuple = ApprovalTuple(KatalogWelt.INSTALLATION, scope, read.packageId, read.version, read.digest, POLICY)
        fun sign(role: ApprovalRole, keys: KeyPair, keyId: String) = PackageSignature(
            keyId, SIGNED_AT,
            Signature.getInstance("Ed25519").run {
                initSign(keys.private)
                update(tuple.bytes(role, SIGNED_AT))
                Base64.getEncoder().encodeToString(sign())
            },
        )
        return PackageApproval(
            KatalogWelt.INSTALLATION, scope, tuple.packageId, tuple.version, tuple.digest, POLICY,
            sign(ApprovalRole.AUTHOR, ersteller, ERSTELLER),
            if (freigabe) sign(ApprovalRole.APPROVER, freigebender, FREIGEBER) else null,
        )
    }

    /** Ein ECDSA-Eintrag auf [curve] mit der Kennung `ec` und dem Principal des Erstellers. */
    fun ecKey(curve: String = "secp256r1"): AllowlistEntry {
        val key = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec(curve)) }.generateKeyPair()
        return eintraege.first().copy(
            keyId = "ec", algorithm = KeyAlgorithm.ECDSA_P256,
            publicKey = Base64.getEncoder().encodeToString(key.public.encoded),
        )
    }

    private fun eintrag(keyId: String, keys: KeyPair) = AllowlistEntry(
        keyId, KeyAlgorithm.ED25519, Base64.getEncoder().encodeToString(keys.public.encoded),
        Actor(KatalogWelt.ISSUER, keyId), GUELTIG_AB, GUELTIG_BIS,
    )

    companion object {
        const val ERSTELLER = "ersteller"
        const val FREIGEBER = "freigeber"
        const val POLICY = "referenzanwendung-1"
        const val SIGNED_AT = "2026-12-08T11:00:00.000Z"
        val GUELTIG_AB: Instant = Instant.parse("2020-01-01T00:00:00Z")
        val GUELTIG_BIS: Instant = Instant.parse("2100-01-01T00:00:00Z")
    }
}
