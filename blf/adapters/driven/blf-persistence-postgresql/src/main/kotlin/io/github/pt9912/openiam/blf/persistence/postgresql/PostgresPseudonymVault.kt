package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.Base64

/** Tresor-Port über die freigegebenen Funktionen derselben JDBC-Transaktion (SPEC-236 Nr. 1 und 8). */
class PostgresPseudonymVault internal constructor(
    private val openAccess: (Transaction, TenantId) -> VaultAccess,
) : PseudonymVault {
    constructor() : this({ tx, tenant -> JdbcVaultAccess(tx.jdbc(tenant), tenant) })

    override fun find(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray,
    ): VaultEntry? = accessFor(tx, tenantId, context).find(context, keyId, encode(mac))?.let { entry(context, it) }

    override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? =
        accessFor(tx, tenantId, context).get(context, token)?.let { entry(context, it) }

    override fun getForUpdate(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String,
    ): VaultEntry? = accessFor(tx, tenantId, context).getForUpdate(context, token)?.let { entry(context, it) }

    override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) {
        val access = accessFor(tx, tenantId, entry.context)
        require(entry.refCount > 0) { "refCount muss positiv sein" }
        val values = VaultEntryValues(entry.token, entry.sealKeyId, encode(entry.sealed), entry.refCount,
            storedLookups(entry.lookups))
        if (!access.insert(entry.context, values)) throw duplicate(entry.context)
    }

    override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        val added = changeReference { accessFor(tx, tenantId, context).addRef(context, token) }
        check(added) { "Tresorverweis kann nicht erhöht werden" }
    }

    override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
        changeReference { accessFor(tx, tenantId, context).release(context, token) }

    /** Konflikte erreichen die Unit of Work mit SQLSTATE. Andere SQL-Fehler beenden die Referenzänderung wertfrei. */
    private inline fun <T> changeReference(operation: () -> T): T = try {
        operation()
    } catch (failure: SQLException) {
        if (PostgresUnitOfWork.classify(failure).kind == TransactionFailed.Kind.CONFLICT) throw failure
        throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
    }

    override fun reseal(
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
        sealKeyId: String,
        sealed: ByteArray,
        lookups: List<VaultLookup>,
    ) {
        val changed = accessFor(tx, tenantId, context)
            .reseal(context, token, sealKeyId, encode(sealed), storedLookups(lookups))
        checkNotNull(changed) { "Tresoreintrag fehlt" }
        if (!changed) throw duplicate(context)
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val access = openAccess(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        return access.eraseTenant(limit)
    }

    private fun accessFor(tx: Transaction, tenantId: TenantId, context: AttributeContext): VaultAccess {
        if (context.tenantId != tenantId) throw ScopeViolation()
        return openAccess(tx, tenantId)
    }

    private fun entry(context: AttributeContext, values: VaultEntryValues): VaultEntry {
        val sealed = decode(values.sealed)
        val lookups = values.lookups.map { VaultLookup(it.keyId, decode(it.mac)) }
        return VaultEntry(context, values.token, lookups, values.sealKeyId, sealed, values.refCount)
    }

    private fun storedLookups(lookups: List<VaultLookup>): List<VaultLookupValues> =
        lookups.map { VaultLookupValues(it.keyId, encode(it.mac)) }

    private fun duplicate(context: AttributeContext) =
        StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, context.typeId, context.attributeId)

    private fun encode(value: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(value)

    private fun decode(value: String): ByteArray = try {
        Base64.getUrlDecoder().decode(value)
    } catch (_: IllegalArgumentException) {
        throw IllegalStateException("Ungültige Kodierung im Tresorspeicher")
    }
}

internal data class VaultLookupValues(val keyId: String, val mac: String)

internal data class VaultEntryValues(
    val token: String,
    val sealKeyId: String,
    val sealed: String,
    val refCount: Long,
    val lookups: List<VaultLookupValues>,
)

internal interface VaultAccess {
    fun find(context: AttributeContext, keyId: String, mac: String): VaultEntryValues?
    fun get(context: AttributeContext, token: String): VaultEntryValues?
    fun getForUpdate(context: AttributeContext, token: String): VaultEntryValues?
    fun insert(context: AttributeContext, values: VaultEntryValues): Boolean
    fun addRef(context: AttributeContext, token: String): Boolean
    fun release(context: AttributeContext, token: String)
    fun reseal(
        context: AttributeContext, token: String, sealKeyId: String, sealed: String, lookups: List<VaultLookupValues>,
    ): Boolean?
    fun eraseTenant(limit: Int): Int
}

private class JdbcVaultAccess(private val connection: Connection, private val tenantId: TenantId) : VaultAccess {
    override fun find(context: AttributeContext, keyId: String, mac: String): VaultEntryValues? = vaultQuery(
        "SELECT * FROM $VAULT_SCHEMA.find_entry(?, ?, ?, ?, ?)",
        {
            bindContext(context)
            setString(4, keyId)
            setString(5, mac)
        },
        { readEntry() },
    )

    override fun get(context: AttributeContext, token: String): VaultEntryValues? = vaultQuery(
        "SELECT * FROM $VAULT_SCHEMA.get_entry(?, ?, ?, ?)", { bindToken(context, token) }, { readEntry() },
    )

    override fun getForUpdate(context: AttributeContext, token: String): VaultEntryValues? = vaultQuery(
        "SELECT * FROM $VAULT_SCHEMA.get_entry_for_update(?, ?, ?, ?)", { bindToken(context, token) }, { readEntry() },
    )

    override fun insert(context: AttributeContext, values: VaultEntryValues): Boolean = vaultQuery(
        "SELECT $VAULT_SCHEMA.insert_entry(?, ?, ?, ?, ?, ?, ?, ?, ?)",
        {
            bindToken(context, values.token)
            setString(5, values.sealKeyId)
            setString(6, values.sealed)
            setLong(7, values.refCount)
            bindLookups(8, values.lookups)
        },
        { check(next()); getBoolean(1) },
    )

    override fun addRef(context: AttributeContext, token: String): Boolean = vaultQuery(
        "SELECT $VAULT_SCHEMA.add_ref(?, ?, ?, ?)", { bindToken(context, token) }, { check(next()); getBoolean(1) },
    )

    override fun release(context: AttributeContext, token: String) = vaultQuery(
        "SELECT $VAULT_SCHEMA.release_ref(?, ?, ?, ?)", { bindToken(context, token) }, {},
    )

    override fun reseal(
        context: AttributeContext, token: String, sealKeyId: String, sealed: String, lookups: List<VaultLookupValues>,
    ): Boolean? = vaultQuery(
        "SELECT $VAULT_SCHEMA.reseal_entry(?, ?, ?, ?, ?, ?, ?, ?)",
        {
            bindToken(context, token)
            setString(5, sealKeyId)
            setString(6, sealed)
            bindLookups(7, lookups)
        },
        { check(next()); getObject(1, Boolean::class.javaObjectType) },
    )

    override fun eraseTenant(limit: Int): Int = vaultQuery(
        "SELECT $VAULT_SCHEMA.erase_tenant(?, ?)",
        {
            setString(1, tenantId.value)
            setInt(2, limit)
        },
        { check(next()); getInt(1) },
    )

    private fun PreparedStatement.bindContext(context: AttributeContext) {
        setString(1, context.tenantId.value)
        setString(2, context.typeId)
        setString(3, context.attributeId)
    }

    private fun PreparedStatement.bindToken(context: AttributeContext, token: String) {
        bindContext(context)
        setString(4, token)
    }

    private fun PreparedStatement.bindLookups(start: Int, lookups: List<VaultLookupValues>) {
        setArray(start, connection.createArrayOf("text", lookups.map { it.keyId }.toTypedArray()))
        setArray(start + 1, connection.createArrayOf("text", lookups.map { it.mac }.toTypedArray()))
    }

    private fun ResultSet.readEntry(): VaultEntryValues? {
        if (!next()) return null
        val token = getString(1)
        val sealKeyId = getString(2)
        val sealed = getString(3)
        val refCount = getLong(4)
        val lookups = buildList {
            do {
                getString(5)?.let { add(VaultLookupValues(it, getString(6))) }
            } while (next())
        }
        return VaultEntryValues(token, sealKeyId, sealed, refCount, lookups)
    }

    /** Die Klassifikation der UnitOfWork braucht den SQLSTATE, die Meldung bleibt frei von PostgreSQL-Werten. */
    private fun <T> vaultQuery(sql: String, bind: PreparedStatement.() -> Unit, read: ResultSet.() -> T): T = try {
        connection.prepareStatement(sql).use { statement ->
            statement.bind()
            statement.executeQuery().use { it.read() }
        }
    } catch (failure: SQLException) {
        throw SQLException("Tresorspeicher konnte die Operation nicht ausführen", failure.sqlState)
    }
}
