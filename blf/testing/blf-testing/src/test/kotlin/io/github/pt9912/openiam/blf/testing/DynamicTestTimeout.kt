package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.extension.DynamicTestInvocationContext
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.InvocationInterceptor
import java.time.Duration

/**
 * Hält jeden dynamischen Test dieses Moduls an der Vorgabe `junit.jupiter.execution.timeout.default` (ADR-0106 Nr. 2),
 * die Jupiter allein an Methoden setzt. Der Test läuft in einem eigenen Faden und scheitert an der Vorgabe, auch wenn er
 * eine Unterbrechung nicht beachtet. Ohne Vorgabe läuft er ohne Schranke.
 */
class DynamicTestTimeout : InvocationInterceptor {
    override fun interceptDynamicTest(
        invocation: InvocationInterceptor.Invocation<Void?>,
        invocationContext: DynamicTestInvocationContext,
        extensionContext: ExtensionContext,
    ) {
        val limit = extensionContext.getConfigurationParameter(DEFAULT_TIMEOUT).map(::parse).orElse(null)
        if (limit == null) invocation.proceed() else assertTimeoutPreemptively(limit) { invocation.proceed() }
    }

    private fun parse(value: String): Duration {
        val match = requireNotNull(FORMAT.matchEntire(value.trim())) { "$DEFAULT_TIMEOUT: $value" }
        val amount = match.groupValues[1].toLong()
        return when (match.groupValues[2].lowercase()) {
            "ms" -> Duration.ofMillis(amount)
            "", "s" -> Duration.ofSeconds(amount)
            "m" -> Duration.ofMinutes(amount)
            "h" -> Duration.ofHours(amount)
            else -> Duration.ofDays(amount)
        }
    }

    private companion object {
        const val DEFAULT_TIMEOUT = "junit.jupiter.execution.timeout.default"
        val FORMAT = Regex("""(\d+)\s*(ms|s|m|h|d)?""", RegexOption.IGNORE_CASE)
    }
}
