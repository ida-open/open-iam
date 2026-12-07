package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.testing.SecretVault
import java.time.Instant

/** Verwahrung im Speicher mit dem `SecretProvider` davor. */
class MemorySecrets(private val defect: Defect?) : SecretVault {
    private val stored = HashMap<SecretRef, SecretValue>()
    private val cache = HashMap<SecretRef, SecretValue>()
    private var reachable = true

    @Synchronized
    override fun put(ref: SecretRef, value: SecretValue) {
        stored[ref] = value
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun lookup(ref: SecretRef) =
        if (defect == Defect.SCOPE_IGNORED) stored.entries.firstOrNull { it.key.name == ref.name }?.value else stored[ref]

    private fun describe(value: SecretValue?) = when (value) {
        is SecretValue.Password -> value.password
        is SecretValue.BearerToken -> value.token
        is SecretValue.ClientCredentials -> value.clientSecret
        else -> "?"
    }

    @Synchronized
    private fun resolveValue(ref: SecretRef): SecretValue {
        if (defect == Defect.VALUE_CACHED) cache[ref]?.let { return it }
        if (!reachable) {
            if (defect == Defect.SECRET_ERROR_ON_UNREACHABLE) throw AssertionError(describe(stored[ref]))
            if (defect == Defect.EMPTY_ON_UNREACHABLE) return SecretValue.Password("")
            val detail = if (defect == Defect.UNREACHABLE_VALUE_IN_MESSAGE) ": ${describe(stored[ref])}" else ""
            throw IllegalStateException("Verwahrung nicht erreichbar$detail")
        }
        val found = lookup(ref)
        if (found == null) {
            if (defect == Defect.EMPTY_ON_UNKNOWN) return SecretValue.Password("")
            val detail = if (defect == Defect.VALUE_IN_MESSAGE) ": bekannt ${stored.values.map(::describe)}" else ""
            throw NoSuchElementException("unbekannte Referenz $ref$detail")
        }
        if (defect == Defect.VALUE_CACHED) cache[ref] = found
        return found
    }

    val provider = SecretProvider(this::resolveValue)
}

/** `Clock` im Speicher; die Zeitquelle stellt der Fall. */
class MemoryClock(private val defect: Defect?) {
    @Volatile
    private var source: Instant = Instant.EPOCH
    private var cached: Instant? = null

    fun setSource(time: Instant) {
        source = time
    }

    val clock = Clock {
        if (defect == Defect.CLOCK_CACHED) cached ?: source.also { cached = it } else source
    }
}
