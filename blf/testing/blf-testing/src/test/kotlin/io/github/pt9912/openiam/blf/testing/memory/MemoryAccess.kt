package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.CursorKey
import io.github.pt9912.openiam.blf.api.CursorKeyProvider
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.CursorKeyVault
import io.github.pt9912.openiam.blf.testing.SystemRoleAssignments

/** Zuteilung der Systemrolle im Speicher mit dem `SystemRoleProvider` davor. */
class MemorySystemRoles(private val defect: PolicyDefect?) : SystemRoleAssignments {
    private data class Holder(val tenantId: TenantId, val issuer: String, val principalId: String)

    private val assigned = HashSet<Holder>()
    private val cache = HashMap<Holder, Set<SystemRole>>()
    private var reachable = true

    @Synchronized
    override fun assign(tenantId: TenantId, issuer: String, principalId: String) {
        assigned += Holder(tenantId, issuer, principalId)
    }

    @Synchronized
    override fun revoke(tenantId: TenantId, issuer: String, principalId: String) {
        if (defect == PolicyDefect.ROLE_REVOKE_ALL_TENANTS) {
            assigned.removeAll { it.issuer == issuer && it.principalId == principalId }
        } else {
            assigned -= Holder(tenantId, issuer, principalId)
        }
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    @Synchronized
    private fun rolesOf(tenantId: TenantId, issuer: String, principalId: String): Set<SystemRole> {
        val holder = Holder(tenantId, issuer, principalId)
        if (defect == PolicyDefect.ROLE_CACHED) cache[holder]?.let { return it }
        if (!reachable) return unreachable(holder)
        val matches = assigned.any {
            it.principalId == principalId &&
                (it.issuer == issuer || defect == PolicyDefect.ROLE_IGNORES_ISSUER) &&
                (it.tenantId == tenantId || defect == PolicyDefect.ROLE_IGNORES_TENANT)
        }
        val roles = if (matches) setOf(SystemRole.SECURITY_OFFICER) else emptySet()
        if (defect == PolicyDefect.ROLE_CACHED || defect == PolicyDefect.ROLE_STALE_ON_OUTAGE) cache[holder] = roles
        return roles
    }

    private fun unreachable(holder: Holder): Set<SystemRole> = when (defect) {
        PolicyDefect.ROLE_ON_OUTAGE -> setOf(SystemRole.SECURITY_OFFICER)
        PolicyDefect.ROLE_ERROR_ON_OUTAGE -> throw Error("Fehler der Laufzeit")
        PolicyDefect.ROLE_STALE_ON_OUTAGE -> cache[holder] ?: throw IllegalStateException("Quelle nicht erreichbar")
        else -> throw IllegalStateException("Quelle nicht erreichbar")
    }

    val provider = SystemRoleProvider(this::rolesOf)
}

/** Verwahrung der Cursor-Schlüssel im Speicher mit dem `CursorKeyProvider` davor. */
class MemoryCursorKeys(private val defect: PolicyDefect?) : CursorKeyVault {
    private val keys = LinkedHashMap<Pair<TenantId, String>, CursorKey>()
    private val current = HashMap<TenantId, String>()
    private var lastPut: Pair<TenantId, String>? = null
    private val read = HashMap<Pair<TenantId, String>, CursorKey>()
    private var reachable = true

    @Synchronized
    override fun put(tenantId: TenantId, key: CursorKey) {
        val stored = if (defect == PolicyDefect.KEY_SHORT) CursorKey(key.keyId, key.key.copyOf(SHORT_BYTES)) else key
        if (defect == PolicyDefect.KEY_EARLIER_DROPPED) keys.keys.removeAll { it.first == tenantId }
        keys[tenantId to key.keyId] = stored
        if (defect == PolicyDefect.KEY_PUT_REPLACES_IN_ALL_TENANTS) {
            keys.keys.filter { it.second == key.keyId }.forEach { keys[it] = stored }
        }
        lastPut = tenantId to key.keyId
        if (defect != PolicyDefect.KEY_CURRENT_STALE || tenantId !in current) current[tenantId] = key.keyId
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    @Synchronized
    private fun currentOf(tenantId: TenantId): CursorKey {
        if (!reachable) {
            if (defect == PolicyDefect.KEY_SUBSTITUTE_ON_OUTAGE) return CursorKey("substitute", ByteArray(KEY_BYTES))
            if (defect == PolicyDefect.KEY_ERROR_ON_OUTAGE) throw Error("Fehler der Laufzeit")
            throw IllegalStateException("Verwahrung nicht erreichbar")
        }
        if (defect == PolicyDefect.KEY_CURRENT_IGNORES_TENANT) lastPut?.let { return keys.getValue(it) }
        if (defect == PolicyDefect.KEY_CURRENT_FOREIGN_WITHOUT_OWN && tenantId !in current) return keys.values.first()
        return keys.getValue(tenantId to (current[tenantId] ?: missingCurrent(tenantId)))
    }

    private fun missingCurrent(tenantId: TenantId): Nothing {
        when (defect) {
            PolicyDefect.KEY_PROVISIONS_WHEN_MISSING -> put(tenantId, CursorKey("generated", ByteArray(KEY_BYTES)))
            PolicyDefect.KEY_ERROR_WHEN_MISSING -> throw Error("Fehler der Laufzeit")
            PolicyDefect.KEY_EXPOSES_MATERIAL_WHEN_MISSING -> error(keys.values.first().key.toHexString())
            else -> Unit
        }
        error("Kein aktueller Cursor-Schlüssel")
    }

    @Synchronized
    private fun byIdOf(tenantId: TenantId, keyId: String): CursorKey? {
        if (!reachable) {
            if (defect == PolicyDefect.KEY_STALE_ON_OUTAGE) read[tenantId to keyId]?.let { return it }
            if (defect == PolicyDefect.KEY_ERROR_ON_OUTAGE) throw Error("Fehler der Laufzeit")
            throw IllegalStateException("Verwahrung nicht erreichbar")
        }
        val found = if (defect == PolicyDefect.KEY_IGNORES_TENANT) {
            keys.entries.firstOrNull { it.key.second == keyId }?.value
        } else {
            keys[tenantId to keyId]
        }
        if (found != null) read[tenantId to keyId] = found
        return found
    }

    val provider = object : CursorKeyProvider {
        override fun current(tenantId: TenantId) = currentOf(tenantId)

        override fun byId(tenantId: TenantId, keyId: String) = byIdOf(tenantId, keyId)
    }

    private companion object {
        const val KEY_BYTES = 32
        const val SHORT_BYTES = 16
    }
}
