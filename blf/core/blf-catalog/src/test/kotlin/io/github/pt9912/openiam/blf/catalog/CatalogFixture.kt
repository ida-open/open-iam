package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.ActivationParticipant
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
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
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
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.ApprovalTuple
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/** Datensätze im Speicher je Mandant und Tabelle; eine Transaktion wird gemeinsam sichtbar oder gar nicht. */
internal class MemoryRecords(private val keys: Map<String, List<String>>) : RecordStore {
    /**
     * So viele absteigende Abfragen lassen den jüngsten Datensatz aus, als hätte ein anderer Schreiber ihn nach dem
     * Lesen festgeschrieben.
     */
    var staleReads = 0
    var statePageSize: Int? = null

    var rows = mapOf<Pair<TenantId?, String>, Map<List<RecordValue>, Record>>()

    /** Ausnahme, die `get`, `find`, `count` oder `insertIfAbsent` auf einer Tabelle wirft, mit dem Namen der Operation. */
    var failure: (operation: String, table: String) -> RuntimeException? = { _, _ -> null }

    /** Tabellen der Installation führen keinen Mandanten, jede andere genau einen (SPEC-446 Nr. 3 a)). */
    private fun owner(tenantId: TenantId?, table: String): TenantId? =
        tenantId.also { check((it == null) == table.startsWith("blf_installation_")) { "Geltungsraum von $table" } }

    private fun keyOf(table: String, record: Record) = keys.getValue(table).map { record.fields.getValue(it)!! }

    override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
        failure("get", table)?.let { throw it } ?: rows[owner(tenantId, table) to table]?.get(key)

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        val current = rows[owner(tenantId, table) to table].orEmpty()
        check(keyOf(table, record) !in current) { "primary_key" }
        rows = rows + ((owner(tenantId, table) to table) to current + (keyOf(table, record) to record))
    }

    override fun update(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record): Boolean {
        val current = rows[owner(tenantId, table) to table].orEmpty()
        val stored = current[key] ?: return false
        if (expected.fields.any { (column, value) -> stored.fields[column] != value }) return false
        rows = rows + ((owner(tenantId, table) to table) to current + (key to Record(stored.fields + changes.fields)))
        return true
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        failure("insertIfAbsent", table)?.let { throw it }
        if (keyOf(table, record) in rows[owner(tenantId, table) to table].orEmpty()) return false
        insert(tx, tenantId, table, record)
        return true
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
    ): Boolean = throw UnsupportedOperationException()

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long {
        failure("count", table)?.let { throw it }
        check(query.index == null && query.from == null && query.to == null)
        return rows[owner(tenantId, table) to table].orEmpty()
            .keys.count { it.take(query.equals.size) == query.equals }.toLong()
    }


    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        throw UnsupportedOperationException()

    /**
     * Ohne `descending` in Einfügereihenfolge. Mit `descending` absteigend nach einem Schlüssel aus einer Ganzzahl, wie
     * die Tabelle der Allowlist ihn führt; einen anderen Schlüssel ordnet diese Abfrage nicht.
     */
    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        failure("find", table)?.let { throw it }
        check(query.index == null) { "Abfrage über einen Index nutzt der Katalog nicht" }
        val matching = rows[owner(tenantId, table) to table].orEmpty()
            .filterKeys { it.take(query.equals.size) == query.equals }
        val ordered = if (query.descending) {
            val newestFirst = matching.entries
                .sortedByDescending { (key, _) -> (key.single() as TypedValue.Integer).value }.map { it.value }
            if (staleReads > 0) newestFirst.drop(1).also { staleReads-- } else newestFirst
        } else {
            matching.values.toList()
        }
        val after = query.after?.let { cursor ->
            val position = ordered.indexOfFirst { keyOf(table, it) == cursor.position }
            check(position >= 0)
            position + 1
        } ?: 0
        val limit = if (table == RulePackageCatalog.STATE) minOf(query.limit, statePageSize ?: query.limit) else query.limit
        val remaining = ordered.drop(after)
        val page = remaining.take(limit)
        val next = if (remaining.size > page.size) RecordCursor(keyOf(table, page.last())) else null
        return RecordPage(page, next)

    }
}

/** Schlüsselpaar, das der Testlauf erzeugt; der private Teil bleibt im Speicher. */
internal class TestKey(val algorithm: KeyAlgorithm = KeyAlgorithm.ED25519, curve: String = "secp256r1") {
    private val pair = when (algorithm) {
        KeyAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        KeyAlgorithm.ECDSA_P256 -> KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec(curve)) }.generateKeyPair()
    }
    val publicKey: String = Base64.getEncoder().encodeToString(pair.public.encoded)

    /**
     * Derselbe Ed25519-Schlüssel als `SubjectPublicKeyInfo` mit zusätzlichen NULL-Parametern im Algorithmus: andere Bytes,
     * von `KeyFactory` als derselbe Schlüssel gelesen.
     */
    val publicKeyWithNullParameters: String by lazy {
        check(algorithm == KeyAlgorithm.ED25519)
        val raw = pair.public.encoded.takeLast(32).toByteArray()
        val header = byteArrayOf(0x30, 0x2c, 0x30, 0x07, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x05, 0x00, 0x03, 0x21, 0x00)
        Base64.getEncoder().encodeToString(header + raw)
    }

    fun entry(
        keyId: String,
        principal: Actor?,
        validUntil: Instant = Instant.parse("2027-01-01T00:00:00Z"),
        revokedAt: Instant? = null,
        encoded: String = publicKey,
        validFrom: Instant = Instant.parse("2026-01-01T00:00:00Z"),
    ) = AllowlistEntry(keyId, algorithm, encoded, principal, validFrom, validUntil, revokedAt)

    fun sign(bytes: ByteArray): String = Signature.getInstance(if (algorithm == KeyAlgorithm.ED25519) "Ed25519" else "SHA256withECDSA").run {
        initSign(pair.private)
        update(bytes)
        Base64.getEncoder().encodeToString(sign())
    }
}

/** Abweichende Kodierungen eines Base64-Werts mit Auffüllzeichen, die `Base64.getDecoder` zu denselben Bytes liest. */
internal object Kodierung {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    /** Der Wert ohne seine Auffüllzeichen. */
    fun ohneAuffuellzeichen(wert: String): String = abweichung(wert, wert.trimEnd('='))

    /** Der Wert mit gesetztem niedrigsten Restbit im letzten Zeichen vor den Auffüllzeichen. */
    fun mitRestbits(wert: String): String {
        val koerper = wert.trimEnd('=')
        val letztes = ALPHABET[ALPHABET.indexOf(koerper.last()) xor 1]
        return abweichung(wert, koerper.dropLast(1) + letztes + "=".repeat(wert.length - koerper.length))
    }

    private fun abweichung(wert: String, form: String): String {
        check(wert.endsWith("=")) { "der Wert trägt keine Auffüllzeichen" }
        check(form != wert && Base64.getDecoder().decode(form).contentEquals(Base64.getDecoder().decode(wert))) { "keine Abweichung derselben Bytes" }
        return form
    }
}

/** Unterschrift einer Rolle mit [key] unter [keyId]. */
internal class Signer(val key: TestKey, val keyId: String, val signedAt: String = "2026-12-01T09:00:00.000Z")

/** Katalog eines Mandanten im Speicher mit Policy, Audit und Allowlist des Tests. */
internal class CatalogFixture {
    val tenant = TenantId("a")
    val records = MemoryRecords(
        mapOf(
            RulePackageCatalog.RECEIPT to listOf("package_id", "version", "digest"),
            RulePackageCatalog.LIFECYCLE to listOf("package_id", "version", "digest"),
            RulePackageCatalog.STATE to listOf("state_key"),
            RulePackageCatalog.SEQUENCE to listOf("counter_id"),
            ALLOWLIST_TABLE to listOf("version"),
            INSTALLATION_ALLOWLIST_TABLE to listOf("version"),
        ),
    )
    var audit = listOf<AuditEventDraft>()

    /** Geltungsraum, in dessen Kette das Ereignis steht, je `auditId`. */
    val auditScopes = mutableMapOf<UUID, TransactionScope>()
    var now: Instant = Instant.parse("2026-12-01T10:00:00Z")

    /** Zahl der nächsten Transaktionen, die mit `CONFLICT` scheitern, ohne `work` auszuführen. */
    var conflicts = 0
    var executions = 0

    /** Fehler, mit dem der nächste Commit scheitert, nachdem `work` gelungen ist; danach wieder ohne Fehler. */
    var commitFailure: TransactionFailed? = null

    /** Fehler, mit dem das nächste Anhängen an das Audit scheitert; danach wieder ohne Fehler. */
    var auditFailure: RuntimeException? = null

    /** Zustand je Mandant im Mandantensatz; ein Mandant ohne Eintrag ist dort unbekannt. */
    var tenantStates = mapOf(tenant to TenantState.ACTIVE)

    val authorKey = TestKey()
    val approverKey = TestKey()
    val author = Signer(authorKey, "k-author")
    val approver = Signer(approverKey, "k-approver")
    /** Ist er gesetzt, wirft das Lesen der Schlüssel des Mandanten im Katalog aus [catalog] diese Ausnahme. */
    var keysFailure: RuntimeException? = null

    var allowlist = listOf(authorKey.entry("k-author", Actor(ISSUER, "autorin")), approverKey.entry("k-approver", Actor(ISSUER, "freigeber")))

    val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            executions++
            if (conflicts > 0) {
                conflicts--
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            val (savedRows, savedAudit) = records.rows to audit
            try {
                val result = work(object : Transaction {
                    override val scope = scope
                })
                commitFailure?.let {
                    commitFailure = null
                    throw it
                }
                return result
            } catch (failure: Throwable) {
                records.rows = savedRows
                audit = savedAudit
                throw failure
            }
        }
    }
    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(context.tenantId!!),
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> = questions.map {
            check(it.resource.kind == ResourceKind.TENANT)
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }
    val writer = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            auditFailure?.let {
                auditFailure = null
                throw it
            }
            events.forEach(AuditJson::requireAppendable)
            events.forEach { auditScopes[it.auditId] = scope }
            audit = audit + events
        }
    }

    val tenants = object : TenantRegistry {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
            tenantStates[tenantId]?.let { Tenant(tenantId, it, 1, Instant.EPOCH) }

        override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

        override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long) = error("nicht gebraucht")

        override fun list(tx: Transaction, state: TenantState?) = error("nicht gebraucht")
    }

    /** Übernahme der Freigeberschlüssel über Transaktion, Datensätze, Mandantensatz und Audit dieses Aufbaus. */
    fun allowlistPort(installationId: String? = INSTALLATION, initialized: () -> Boolean = { true }) =
        TenantAllowlist(unitOfWork, records, tenants, writer, { now }, installationId, initialized)

    /** Katalog, der Empfang, Aktivierung und Laden gegen den übernommenen Stand von [adopted] prüft. */
    fun catalog(adopted: TenantAllowlist) = RulePackageCatalog(
        unitOfWork, records, authorization, writer, listOf(IDENTITY), null, { now }, INSTALLATION, adopted, counters,
        activationJobs = ActivationJobAccess({ _, _, _ -> }, { _, _ -> emptyList() }, { _, _, _, _ -> true }),
    )

    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            if (counter is CounterKey.Package) check(mode == CounterMode.EXCLUSIVE)
            return 0
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /** Katalog mit [installationId]; die Allowlist liest er bei jedem Zugriff aus [allowlist]. */
    fun catalog(
        installationId: String = INSTALLATION,
        declarations: ProcessDeclarations? = null,
        identity: SchemaSnapshot = IDENTITY,
        maxAttempts: Int = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS,
        activationParticipant: ActivationParticipant? = declarations?.let { declared ->
            // Katalogfälle halten die Deklarationssicht; Prozessdatensätze prüfen die gebundenen Durchstiche.
            object : ActivationParticipant {
                override fun declarations() = declared

                override fun activated(publication: RegularPublication) = Unit
            }
        },
        clock: Clock = Clock { now },
        maxDepth: Int = 32,
    ) = RulePackageCatalog(
        unitOfWork, records, authorization, writer, listOf(identity), activationParticipant, clock, installationId,
        { tenantId ->
            keysFailure?.let { throw it }
            allowlist.takeIf { tenantId in tenantStates }.orEmpty()
        },
        counters,
        maxAttempts = maxAttempts, maxDepth = maxDepth,
        activationJobs = ActivationJobAccess({ _, _, _ -> }, { _, _ -> emptyList() }, { _, _, _, _ -> true }),
    )

    fun context(vararg permissions: String = arrayOf("rulepackage.submit", "rulepackage.activate")) = SecurityContext(
        "p1", "USER", ISSUER, tenant.value, null, permissions.toSet(), Instant.EPOCH, UUID.randomUUID().toString(),
    )

    /**
     * Nachweis zu [file] mit den Unterschriften von [by] und [approvedBy]; ist die Datei unlesbar, nennt er einen
     * erfundenen Stand. [packageId] und [version] ersetzen die der Datei, die Unterschriften gelten dann dem ersetzten Stand.
     */
    fun approval(
        file: ByteArray,
        by: Signer? = author,
        approvedBy: Signer? = approver,
        scope: TransactionScope = TransactionScope.Tenant(tenant),
        installationId: String = INSTALLATION,
        packageId: String? = null,
        version: String? = null,
    ): PackageApproval {
        val read = runCatching { PackageEnvelope.read(file) }.getOrNull()
        val tuple = ApprovalTuple(
            installationId, scope, packageId ?: read?.packageId ?: "unlesbar", version ?: read?.version ?: "1",
            read?.digest ?: ("sha256:" + "0".repeat(64)), "p1",
        )
        fun sign(role: ApprovalRole, signer: Signer?) =
            signer?.let { PackageSignature(it.keyId, it.signedAt, it.key.sign(tuple.bytes(role, it.signedAt))) }
        return PackageApproval(
            installationId, scope, tuple.packageId, tuple.version, tuple.digest, tuple.approvalPolicyVersion,
            sign(ApprovalRole.AUTHOR, by), sign(ApprovalRole.APPROVER, approvedBy),
        )
    }

    fun pkg(packageId: String = "anzeige", version: String = "1", target: String = "display_name", source: String = "given_name") =
        """{"formatVersion": "1", "packageId": "$packageId", "version": "$version", "schemaRefs": ["identity"],
           "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE",
             "attributeId": "$target", "value": {"op": "trim", "args": [{"op": "attr", "source": "resource", "name": "$source"}]}}}]}"""
            .toByteArray()

    fun code(block: () -> Unit) = assertThrows<BlfException> { block() }.code

    /**
     * Fehlercode einer abgewiesenen oder gescheiterten Übergabe der Freigeberschlüssel. Ihre Meldung ist allein der Name
     * des Codes und nennt weder Schlüsselkennung noch Principal.
     */
    fun handoverCode(block: () -> Unit) = assertThrows<BlfException> { block() }.let { failure ->
        assertEquals(failure.code.name, failure.message)
        failure.code
    }

    fun stored() = records.rows.values.sumOf { it.size }

    fun <T> read(scope: TransactionScope = TransactionScope.Tenant(tenant), work: (Transaction) -> T): T =
        unitOfWork.execute(scope, work)

    companion object {
        const val INSTALLATION = "iam-test"
        const val ISSUER = "https://idp.example"
        const val ALLOWLIST_TABLE = "blf_allowlist"
        const val INSTALLATION_ALLOWLIST_TABLE = "blf_installation_allowlist"

        val IDENTITY = SchemaSnapshot(
            "identity",
            listOf(
                AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
                AttributeDeclaration("sort_name", AttributeType.TEXT, required = false, calculated = true),
            ).associateBy { it.attributeId },
        )
    }
}
