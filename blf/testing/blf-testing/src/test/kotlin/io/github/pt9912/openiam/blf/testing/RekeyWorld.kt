package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultReidentification
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymVault
import java.time.Instant
import java.util.UUID

/** Gespeicherte Versionen, Schlüsselstand, Lauf, Ledger und Audit teilen die Memory-Transaktion. */
internal class RekeyWorld(private val batch: Int = 2) {
    val source = AbgleichWelt()
    val db = source.welt
    val owner = TenantId("first").also(source::tenant)
    val context = AttributeContext(owner, "person", "phone")
    private val scope = TransactionScope.Tenant(owner)
    private val caller = SecurityContext(
        "operator", "USER", "issuer", owner.value, null, setOf("pseudonymization.run.resume", "pseudonymization.run.read"),
        Instant.EPOCH, "corr",
    )
    private val port = DefaultPseudonymizationRuns(
        db.unit, PermissionAuthorization(setOf(owner)), db.counters, db.writer, db.clock,
        DefaultCommandLedger(MemoryCommandStore(null), db.clock), db.records, { true }, CorrelationIdForm("128"),
    )
    private val objects = MemoryObjectStore(null)
    val vault = MemoryPseudonymVault(null)
    val keys = MemoryPseudonymKeys(null)
    val destroyed = mutableSetOf<String>()
    var missing: String? = null
    var hideDestruction = false
    var stale: String? = null
    var limit = false
    var beforeCall: (String) -> Unit = {}
    val queried = mutableSetOf<TenantId>()
    val opened = mutableListOf<String>()
    val pages = mutableListOf<Pair<Transaction, UUID?>>()
    val reads = mutableListOf<Transaction>()
    var beforeBind: (String) -> Unit = {}

    /** Antwort auf `versions` und `page`, wie der Lauf sie vom Speicher erhält. */
    var history: (List<ObjectInstance>) -> List<ObjectInstance> = { it }
    var listed: (List<ObjectEntry>) -> List<ObjectEntry> = { it }
    private val provider = object : PseudonymKeyProvider by keys {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            queried += tenantId
            return keys.keys(tenantId).filterNot { it.keyId == missing }.map {
                if (!hideDestruction && it.keyId in destroyed) it.copy(destroyedAt = source.now) else it
            }
        }

        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String =
            stale?.takeIf { keys.keyState(tenantId, it).purpose == purpose } ?: keys.activeKeyId(tenantId, purpose)

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            beforeCall("mac")
            return keys.mac(tenantId, keyId, input)
        }

        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
            check(!limit) { "geheime Siegelungsgrenze" }
            beforeCall("seal")
            return keys.seal(tenantId, keyId, plaintext, aad)
        }

        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray {
            beforeCall("open")
            opened += keyId
            return keys.open(tenantId, keyId, sealed, aad)
        }
    }
    private val tracing = object : ObjectStore by objects {
        override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
            pages += tx to after
            return listed(objects.page(tx, tenantId, typeId, after, limit))
        }

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
            reads += tx
            return history(objects.versions(tx, tenantId, typeId, objectId))
        }
    }
    private val bound = object : PseudonymVault by vault {
        override fun getForUpdate(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
            beforeCall("getForUpdate")
            beforeBind(token)
            return vault.getForUpdate(tx, tenantId, context, token)
        }

        override fun reseal(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String,
            sealKeyId: String, sealed: ByteArray, lookups: List<VaultLookup>,
        ) {
            beforeCall("reseal")
            vault.reseal(tx, tenantId, context, token, sealKeyId, sealed, lookups)
        }
    }
    private val writer = PseudonymWriteForms(provider, vault, source.store)
    val unit = ObservedUnitOfWork(db.unit)
    private val work = PseudonymKeyWork(
        unit, db.tenants, db.counters, db.records, emptyList(), provider, db.writer, db.clock, { true },
        objects = tracing, batchSize = batch, vault = bound,
    )

    init {
        introduce("m0", KeyPurpose.MAC, 0)
        introduce("v0", KeyPurpose.VAULT, 0)
        reconcile()
    }

    fun introduce(id: String, purpose: KeyPurpose, minute: Long) =
        keys.introduce(owner, id, purpose, 256, Instant.EPOCH.plusSeconds(60 * minute))

    fun reconcile(start: Boolean = false, tenant: TenantId = owner) {
        val types = if (start) AbgleichWelt.TYPES.take(1) else emptyList()
        PseudonymKeyWork(
            db.unit, db.tenants, db.counters, db.records, types, provider, db.writer, db.clock, { true },
        ).runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant))
    }

    fun nextTenant(): TenantId {
        val next = TenantId("second")
        source.tenant(next)
        keys.introduce(next, "mac", KeyPurpose.MAC, 256, Instant.EPOCH)
        keys.introduce(next, "old", KeyPurpose.VAULT, 256, Instant.EPOCH)
        reconcile(tenant = next)
        keys.introduce(next, "new", KeyPurpose.VAULT, 256, Instant.EPOCH.plusSeconds(60))
        reconcile(start = true, tenant = next)
        queried.clear()
        return next
    }

    fun rotate() {
        introduce("v2", KeyPurpose.VAULT, 2)
        introduce("m2", KeyPurpose.MAC, 2)
        reconcile(start = true)
    }

    fun put(number: Long, value: String? = "synthetic-$number"): String? = db.unit.execute(scope) { tx ->
        val id = UUID(0, number)
        val old = objects.find(tx, owner, "person", id, true)
        val form = value?.let {
            writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text(it)).value
        }
        val props = if (form == null) emptyMap() else mapOf("phone" to form)
        val next = ObjectInstance(owner, id, "person", "1", (old?.version ?: 0L) + 1, props)
        val cause = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        if (old == null) {
            objects.insert(tx, owner, next, causes = (props.keys + "\$id").associateWith { cause })
        } else {
            check(objects.update(tx, owner, next, old.version, writtenProperties = props, causes = props.mapValues { cause }))
        }
        form?.form?.removePrefix("T1.")
    }

    fun remove(number: Long) = db.unit.execute(scope) { tx ->
        check(objects.delete(tx, owner, "person", UUID(0, number), 1))
    }

    fun entry(token: String) = db.unit.execute(scope) { tx -> checkNotNull(vault.get(tx, owner, context, token)) }

    fun group() = work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(owner))

    fun all() = work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants)

    fun recover(number: Long) = with(DefaultReidentification(
        db.unit, PermissionAuthorization(setOf(owner), attributesFollowObject = false), objects, null, db.counters, db.writer, db.clock,
        DefaultCommandLedger(MemoryCommandStore(null), db.clock), db.records,
        PackageCatalog(AbgleichWelt.TYPES), vault, provider, { true }, CorrelationIdForm("128"), null,
    )) {
        val requester = caller.copy(permissions = setOf("pseudonym.reidentify.request", "attribute.read"))
        val approver = caller.copy(principalId = "second-operator", permissions = setOf("pseudonym.reidentify.approve"))
        val grant = request(requester, context.typeId, UUID(0, number), listOf(context.attributeId),
            ReidentificationPurpose.DATA_SUBJECT_REQUEST, UUID.randomUUID().toString())
        decide(approver, grant, GrantDecision.APPROVE, UUID.randomUUID().toString())
        execute(requester, grant).values.getValue(context.attributeId)
    }

    fun current() = port.list(caller, null, null).items.single()

    fun resume() = port.resume(caller, current().runId, "resume")

    fun advance() {
        source.now = source.now.plusSeconds(301)
    }

    fun exhaust() = repeat(8) {
        group()
        advance()
    }

    fun events() = db.records(scope).map { it.event.draft }.filter { it.objectRef.kind == "PSEUDONYMIZATION_RUN" }

    fun migrations() = events().mapNotNull { it.reidentification?.objectCount }

    fun row() = source.runs(owner).single()
    fun attempts() = (row().getValue("attempts") as TypedValue.Integer).value
}
