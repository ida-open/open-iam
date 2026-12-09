package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/** Erfasste, gebrauchte und noch nicht vernichtete MAC-Schlüssel des Mandanten (SPEC-236 Nr. 5). */
fun interface RecordedMacKeys {
    fun read(tx: Transaction, tenantId: TenantId): Set<String>
}
