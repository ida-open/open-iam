package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretRef
import java.time.Duration

/** Betriebskonfiguration der separaten PostgreSQL-Ablage (SPEC-411 Nr. 7). */
data class ArchiveDatabaseConfiguration(
    val server: String,
    val port: Int,
    val database: String,
    val schema: String,
    val writer: SecretRef,
    val purger: SecretRef,
    val connectTimeout: Duration = Duration.ofSeconds(5),
    val statementTimeout: Duration = Duration.ofSeconds(30),
) {
    internal fun check() {
        if ((!HOST.matches(server) && !IPV6.matches(server)) || port !in 1..MAX_PORT ||
            !database.postgresName() || !schema.postgresName() || writer == purger ||
            listOf(writer, purger).any { it.scope.isBlank() || it.name.isBlank() } ||
            listOf(connectTimeout, statementTimeout).any { it < MIN_TIMEOUT || it > MAX_TIMEOUT }
        ) throw BlfException(ErrorCode.ARCHIVE_CONFIGURATION_INVALID)
    }

    private fun String.postgresName() =
        isNotBlank() && '\u0000' !in this && toByteArray(Charsets.UTF_8).size <= MAX_NAME

    private companion object {
        val HOST = Regex("[A-Za-z0-9._-]+")
        val IPV6 = Regex("[0-9A-Fa-f:.]*:[0-9A-Fa-f:.]+")
        val MIN_TIMEOUT: Duration = Duration.ofSeconds(1)
        val MAX_TIMEOUT: Duration = Duration.ofMillis(Int.MAX_VALUE.toLong())
        const val MAX_PORT = 65535
        const val MAX_NAME = 63
    }
}
