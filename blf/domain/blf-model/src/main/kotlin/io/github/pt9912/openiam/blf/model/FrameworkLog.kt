package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.TreeMap

/**
 * Logeinträge und Zähler des Frameworks: mit [observer] an den Port, ohne ihn gehen Einträge an `System.Logger` unter
 * [name], und Zähler entfallen (SPEC-455 Nr. 5). `message` ist ein fester Text, die Felder tragen allein Kennungen.
 * Eine Ausnahme von [observer] bleibt ohne Wirkung (SPEC-455 Nr. 4), ein `java.lang.Error` nicht.
 */
class FrameworkLog(private val observer: ObservabilityPort?, private val clock: Clock, private val name: String) {
    fun count(metric: String, attributes: Map<String, String>) {
        discarding { observer?.count(metric, 1, attributes) }
    }

    /** Ohne Adapter oder bei Anmeldefehler bleibt die Abmeldung wirkungslos. */
    fun gauge(metric: String, read: () -> List<Sample>): Registration {
        var handle: Registration? = null
        discarding { handle = observer?.gauge(metric, read) }
        return Registration { discarding { handle?.unregister() } }
    }

    fun log(level: LogLevel, message: String, fields: Map<String, String>) {
        if (observer != null) return discarding { observer.log(LogEntry(level, clock.now(), message, fields)) }
        val text = TreeMap(fields).entries.joinToString(" ", "$message ") { "${it.key}=${it.value}" }
        System.getLogger(name).log(SYSTEM_LEVELS.getValue(level), text)
    }

    private inline fun discarding(signal: () -> Unit) {
        try {
            signal()
        } catch (_: Exception) {
            return
        }
    }

    companion object {
        private val SYSTEM_LEVELS = mapOf(
            LogLevel.DEBUG to System.Logger.Level.DEBUG, LogLevel.INFO to System.Logger.Level.INFO,
            LogLevel.WARN to System.Logger.Level.WARNING, LogLevel.ERROR to System.Logger.Level.ERROR,
        )

        /** `tenant_id` eines Mandanten, für die Installation `scope` gleich `installation` (SPEC-128). */
        fun scopeFields(scope: TransactionScope): Map<String, String> = when (scope) {
            is TransactionScope.Tenant -> mapOf("tenant_id" to scope.tenantId.value)
            TransactionScope.Installation -> mapOf("scope" to "installation")
        }
    }
}
