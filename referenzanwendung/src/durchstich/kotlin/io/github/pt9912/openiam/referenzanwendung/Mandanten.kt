package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/**
 * Mandanten der Fälle eines Durchstich-Tests, im Voraus gebunden: Die Komposition nimmt die Zielkonfiguration je Mandant
 * beim Bau (SPEC-453 Nr. 1), darum stehen die Kennungen in [all] vor ihr fest. [next] gibt jedem Fall einen eigenen, noch
 * unbenutzten Mandanten, [unbound] einen, den keine Bindung nennt.
 */
class Mandanten(count: Int) {
    val all: List<TenantId> = List(count) { fresh() }
    private val free = ArrayDeque(all)

    fun next(): TenantId = checkNotNull(free.removeFirstOrNull()) { "Der Vorrat der Mandanten ist erschöpft" }

    fun unbound(): TenantId = fresh()

    private fun fresh() = TenantId("t-" + UUID.randomUUID().toString().take(8))
}
