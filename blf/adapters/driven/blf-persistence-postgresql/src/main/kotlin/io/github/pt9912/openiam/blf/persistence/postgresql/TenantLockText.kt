package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantLock
import java.time.Instant

/**
 * Textform der Spalte `locks` von `blf_tenant`: je Sperre `from|until` mit leerem `until` für eine offene, getrennt
 * durch `;`. Eine leere Liste ist der leere Text; `null` liest sich wie er.
 */
internal object TenantLockText {
    fun encode(locks: List<TenantLock>): String = locks.joinToString(";") { "${it.from}|${it.until ?: ""}" }

    fun decode(text: String?): List<TenantLock> =
        if (text.isNullOrEmpty()) emptyList() else text.split(";").map { entry ->
            val (from, until) = entry.split("|")
            TenantLock(Instant.parse(from), until.takeIf { it.isNotEmpty() }?.let(Instant::parse))
        }
}
