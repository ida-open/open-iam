package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import java.net.URLEncoder
import java.security.cert.CertificateException
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.Properties
import javax.net.ssl.SSLException

/** Rollenauflösung, Verbindungsaufbau und Transaktionsrahmen der Ablage. */
internal class ArchiveConnection(
    private val configuration: ArchiveDatabaseConfiguration,
    private val secrets: SecretProvider,
    tls: ArchiveTlsProfile,
) {
    init { configuration.check() }

    private val context = tls.context()

    fun table(name: String): String = "\"${configuration.schema.replace("\"", "\"\"")}\".\"$name\""

    fun checkDatabase(tables: List<Pair<String, String>>) = transaction(configuration.writer, startup = true) { c ->
        c.createStatement().use { statement ->
            val probe = "SELECT current_setting('server_encoding') = 'UTF8' AND NOT EXISTS (" +
                "SELECT 1 FROM pg_catalog.pg_class WHERE relname = 'blf_tenant' AND relkind IN ('r', 'p'))"
            statement.executeQuery(probe).use { rows ->
                if (!rows.next() || !rows.getBoolean(1)) throw BlfException(ErrorCode.ARCHIVE_CONFIGURATION_INVALID)
            }
            tables.forEach { (table, columns) -> statement.executeQuery("SELECT $columns FROM $table LIMIT 0").close() }
        }
    }

    fun write(sql: String, bind: (PreparedStatement) -> Unit) = update(configuration.writer, sql, bind)

    fun purge(sql: String, bind: (PreparedStatement) -> Unit) = update(configuration.purger, sql, bind)

    private fun update(role: SecretRef, sql: String, bind: (PreparedStatement) -> Unit) {
        transaction(role) { c ->
            c.prepareStatement(sql).use { statement ->
                bind(statement)
                statement.executeUpdate()
            }
        }
    }

    fun <T> read(sql: String, bind: (PreparedStatement) -> Unit, row: (ResultSet) -> T): List<T> =
        transaction(configuration.writer) { c ->
            c.prepareStatement(sql).use { statement ->
                bind(statement)
                statement.executeQuery().use { rows -> buildList { while (rows.next()) add(row(rows)) } }
            }
        }

    private fun <T> transaction(role: SecretRef, startup: Boolean = false, work: (Connection) -> T): T = try {
        connect(role, startup).use { c ->
            c.autoCommit = false
            try {
                val result = work(c)
                c.commit()
                result
            } catch (failure: Throwable) {
                runCatching { c.rollback() }
                throw failure
            }
        }
    } catch (failure: SQLException) {
        throw BlfException(classify(failure, startup))
    }

    private fun connect(role: SecretRef, startup: Boolean): Connection {
        val credential = resolve(role, startup)
        val host = configuration.server.let { if (':' in it) "[$it]" else it }
        val database = URLEncoder.encode(configuration.database, Charsets.UTF_8).replace("+", "%20")
        val url = "jdbc:postgresql://$host:${configuration.port}/$database"
        return ArchiveJdbcSocketFactory.bound(context) { token ->
            val connect = configuration.connectTimeout.toMillis()
            val statement = configuration.statementTimeout.toMillis()
            DriverManager.getConnection(url, Properties().apply {
                setProperty("user", credential.clientId)
                setProperty("password", credential.clientSecret)
                setProperty("sslmode", "verify-full")
                setProperty("sslfactory", ArchiveJdbcSocketFactory::class.java.name)
                setProperty("sslfactoryarg", token)
                setProperty("loginTimeout", (connect / MILLIS_PER_SECOND.toDouble()).toString())
                setProperty("connectTimeout", ceilSeconds(connect).toString())
                setProperty("sslResponseTimeout", connect.toString())
                setProperty("socketTimeout", ceilSeconds(maxOf(connect, statement) + MILLIS_PER_SECOND).toString())
                setProperty("options", "-c statement_timeout=$statement")
            })
        }
    }

    private fun resolve(role: SecretRef, startup: Boolean): SecretValue.ClientCredentials = try {
        val value = secrets.resolve(role) as SecretValue.ClientCredentials
        require(value.clientId.isNotBlank() && value.clientSecret.isNotEmpty())
        value
    } catch (_: Exception) {
        val code = if (startup) ErrorCode.ARCHIVE_CONFIGURATION_INVALID else ErrorCode.ARCHIVE_UNAVAILABLE
        throw BlfException(code)
    }

    private fun classify(failure: SQLException, startup: Boolean): ErrorCode {
        if (failure.sqlState == "08004" || generateSequence<Throwable>(failure) { it.cause }
                .any { it is SSLException || it is CertificateException }
        ) return ErrorCode.TRANSPORT_NOT_SECURED
        return if (startup && failure.sqlState?.take(2) in CONFIGURATION_STATES) {
            ErrorCode.ARCHIVE_CONFIGURATION_INVALID
        } else ErrorCode.ARCHIVE_UNAVAILABLE
    }

    private fun ceilSeconds(millis: Long) = (millis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND

    private companion object {
        const val MILLIS_PER_SECOND = 1000L
        val CONFIGURATION_STATES = setOf("28", "3D", "3F", "42")
    }
}
