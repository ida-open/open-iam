package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.net.URLEncoder
import java.security.cert.CertificateException
import java.sql.SQLException
import javax.net.ssl.SSLException

/** Rollenauflösung, Verbindungsparameter und Transaktionsrahmen der Ablage. */
internal class ArchiveConnection(
    private val configuration: ArchiveDatabaseConfiguration,
    private val secrets: SecretProvider,
    sessions: () -> ArchiveSessions,
) {
    init { configuration.check() }

    private val connections = sessions()

    fun checkDatabase() = transaction(configuration.writer, startup = true) { session ->
        if (!session.isArchiveDatabase()) throw BlfException(ErrorCode.ARCHIVE_CONFIGURATION_INVALID)
        session.checkDeletionTable()
        session.checkMarkTable()
    }

    fun <T> writer(work: (ArchiveRecords) -> T): T = transaction(configuration.writer, work = work)

    fun purge(tenantId: TenantId) = transaction(configuration.purger) { session ->
        session.purgeMarks(tenantId)
    }

    private fun <T> transaction(
        role: SecretRef,
        startup: Boolean = false,
        work: (ArchiveSession) -> T,
    ): T = try {
        connections.open(login(role, startup)).use { session ->
            session.begin()
            try {
                val result = work(session)
                session.commit()
                result
            } catch (failure: Throwable) {
                runCatching { session.rollback() }
                throw failure
            }
        }
    } catch (failure: SQLException) {
        throw BlfException(classify(failure, startup))
    }

    private fun login(role: SecretRef, startup: Boolean): ArchiveLogin {
        val credential = resolve(role, startup)
        val host = configuration.server.let { if (':' in it) "[$it]" else it }
        val database = URLEncoder.encode(configuration.database, Charsets.UTF_8).replace("+", "%20")
        return ArchiveLogin(
            "jdbc:postgresql://$host:${configuration.port}/$database",
            credential,
            configuration.connectTimeout,
            configuration.statementTimeout,
            "verify-full",
        )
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

    private companion object {
        val CONFIGURATION_STATES = setOf("28", "3D", "3F", "42")
    }
}
