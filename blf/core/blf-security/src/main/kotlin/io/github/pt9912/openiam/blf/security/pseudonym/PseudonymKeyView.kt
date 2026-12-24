package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId

/** `PSEUDONYM_KEY_BITS` (SPEC-244): Mindestlänge eines aktiven Schlüssels. */
private const val MIN_KEY_BITS = 128

/** Ob der Zustand den Schlüssel als aktiven von [purpose] zulässt: Form, Zweck, Länge, keine Marke (SPEC-236 Nr. 5). */
internal fun PseudonymKeyState.canBeActive(purpose: KeyPurpose): Boolean =
    validKeyId(keyId) && this.purpose == purpose && bits >= MIN_KEY_BITS &&
        listOf(retiredAt, revokedAt, compromisedFrom, destroyedAt).all { it == null }

/**
 * Sicht einer Instanz auf den Schlüsselbestand eines Mandanten für den Abgleich: [keys] mit höchstens einem Zustand je
 * Kennung, [active] je Zweck allein der bestimmbare aktive Schlüssel (SPEC-236 Nr. 4 b) (3)).
 */
internal class PseudonymKeyView(val keys: List<PseudonymKeyState>, val active: Map<KeyPurpose, PseudonymKeyState>) {
    companion object {
        /**
         * Liest die Sicht; ohne Ergebnis, wenn `keys` scheitert. Einen Zustand, dessen Kennung die Form verletzt oder
         * mehrfach vorkommt, führt die Sicht nicht. `VAULT` ist nur bestimmbar, wenn `activeKeyId` vor und nach `keys`
         * denselben Schlüssel nennt (SPEC-236 Nr. 5).
         */
        fun read(provider: PseudonymKeyProvider, tenantId: TenantId): PseudonymKeyView? {
            val named = KeyPurpose.entries.associateWith { activeKeyId(provider, tenantId, it) }
            val listed = attempt { provider.keys(tenantId) } ?: return null
            val keys = listed.groupBy { it.keyId }.filterKeys(::validKeyId).values.mapNotNull { it.singleOrNull() }
            val active = keys.filter { key ->
                key.keyId == named[key.purpose] && key.canBeActive(key.purpose) &&
                    (key.purpose != KeyPurpose.VAULT || activeKeyId(provider, tenantId, key.purpose) == key.keyId)
            }
            return PseudonymKeyView(keys, active.associateBy { it.purpose })
        }

        private fun activeKeyId(provider: PseudonymKeyProvider, tenantId: TenantId, purpose: KeyPurpose): String? =
            attempt { provider.activeKeyId(tenantId, purpose) }

        /**
         * Der Port legt keinen Ausnahmetyp fest; jede Ausnahme ist der Ausfall des Aufrufs (SPEC-236 Nr. 8). Eine
         * [InterruptedException] lässt den Faden zusätzlich unterbrochen.
         */
        private fun <T> attempt(call: () -> T): T? = try {
            call()
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            null
        } catch (_: Exception) {
            null
        }
    }
}
