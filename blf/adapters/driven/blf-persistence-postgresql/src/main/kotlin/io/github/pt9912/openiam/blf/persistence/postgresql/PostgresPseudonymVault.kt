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
class PostgresPseudonymVault : PseudonymVault {
    override fun find(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray,
    ): VaultEntry? = tx.vaultConnection(tenantId, context).vaultQuery(
        "SELECT * FROM $VAULT_SCHEMA.find_entry(?, ?, ?, ?, ?)",
        {
            bindContext(context)
            setString(4, keyId)
            setString(5, encode(mac))
        },
        { readEntry(context) },
    )

    override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? =
        tx.vaultConnection(tenantId, context).vaultQuery(
            "SELECT * FROM $VAULT_SCHEMA.get_entry(?, ?, ?, ?)",
            { bindToken(context, token) },
            { readEntry(context) },
        )

    override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) {
        val connection = tx.vaultConnection(tenantId, entry.context)
        require(entry.refCount > 0) { "refCount muss positiv sein" }
        val added = connection.vaultQuery(
            "SELECT $VAULT_SCHEMA.insert_entry(?, ?, ?, ?, ?, ?, ?, ?, ?)",
            {
                bindToken(entry.context, entry.token)
                setString(5, entry.sealKeyId)
                setString(6, encode(entry.sealed))
                setLong(7, entry.refCount)
                bindLookups(8, entry.lookups)
            },
            { check(next()); getBoolean(1) },
        )
        if (!added) throw duplicate(entry.context)
    }

    override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        val added = changeReference {
            tx.vaultConnection(tenantId, context).vaultQuery(
                "SELECT $VAULT_SCHEMA.add_ref(?, ?, ?, ?)",
                { bindToken(context, token) },
                { check(next()); getBoolean(1) },
            )
        }
        check(added) { "Tresorverweis kann nicht erhöht werden" }
    }

    override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
        changeReference {
            tx.vaultConnection(tenantId, context).vaultQuery(
                "SELECT $VAULT_SCHEMA.release_ref(?, ?, ?, ?)",
                { bindToken(context, token) },
                {},
            )
        }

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
        val changed = tx.vaultConnection(tenantId, context).vaultQuery(
            "SELECT $VAULT_SCHEMA.reseal_entry(?, ?, ?, ?, ?, ?, ?, ?)",
            {
                bindToken(context, token)
                setString(5, sealKeyId)
                setString(6, encode(sealed))
                bindLookups(7, lookups)
            },
            { check(next()); getObject(1, Boolean::class.javaObjectType) },
        )
        checkNotNull(changed) { "Tresoreintrag fehlt" }
        if (!changed) throw duplicate(context)
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        return connection.vaultQuery(
            "SELECT $VAULT_SCHEMA.erase_tenant(?, ?)",
            {
                setString(1, tenantId.value)
                setInt(2, limit)
            },
            { check(next()); getInt(1) },
        )
    }

    private fun Transaction.vaultConnection(tenantId: TenantId, context: AttributeContext): Connection {
        if (context.tenantId != tenantId) throw ScopeViolation()
        return jdbc(tenantId)
    }

    private fun PreparedStatement.bindContext(context: AttributeContext) {
        setString(1, context.tenantId.value)
        setString(2, context.typeId)
        setString(3, context.attributeId)
    }

    private fun PreparedStatement.bindToken(context: AttributeContext, token: String) {
        bindContext(context)
        setString(4, token)
    }

    private fun PreparedStatement.bindLookups(start: Int, lookups: List<VaultLookup>) {
        setArray(start, connection.createArrayOf("text", lookups.map { it.keyId }.toTypedArray()))
        setArray(start + 1, connection.createArrayOf("text", lookups.map { encode(it.mac) }.toTypedArray()))
    }

    private fun ResultSet.readEntry(context: AttributeContext): VaultEntry? {
        if (!next()) return null
        val token = getString(1)
        val sealKeyId = getString(2)
        val sealed = decode(getString(3))
        val refCount = getLong(4)
        val lookups = buildList {
            do {
                getString(5)?.let { add(VaultLookup(it, decode(getString(6)))) }
            } while (next())
        }
        return VaultEntry(context, token, lookups, sealKeyId, sealed, refCount)
    }

    private fun duplicate(context: AttributeContext) =
        StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, context.typeId, context.attributeId)

    private fun encode(value: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(value)

    private fun decode(value: String): ByteArray = try {
        Base64.getUrlDecoder().decode(value)
    } catch (failure: IllegalArgumentException) {
        throw IllegalStateException("Ungültige Kodierung im Tresorspeicher")
    }

    /** Die Klassifikation der UnitOfWork braucht den SQLSTATE, die Meldung bleibt frei von PostgreSQL-Werten. */
    private fun <T> Connection.vaultQuery(
        sql: String, bind: PreparedStatement.() -> Unit, read: ResultSet.() -> T,
    ): T = try {
        prepareStatement(sql).use { statement ->
            statement.bind()
            statement.executeQuery().use { it.read() }
        }
    } catch (failure: SQLException) {
        throw SQLException("Tresorspeicher konnte die Operation nicht ausführen", failure.sqlState)
    }
}
