package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Der Digest kanonischer Eingaben und die dafür benutzte MAC-Schlüsselkennung (SPEC-443 Nr. 3). */
data class CommandDigest(val digest: String, val macKeyId: String? = null)

/** Gespeicherte erlaubte Fragen mit Ressourcenkennungen und kanonisches Ergebnis (SPEC-443 Nr. 4 und 5). */
data class CommandReplay(val questions: List<Question>, val result: String)

/** Gebundener Modulvertrag des Ledgers (SPEC-440 Nr. 6). Der Aufrufer führt die Transaktion. */
interface CommandLedger {
    /** Sperrt den Schlüssel. Für einen gültigen Principal-Treffer bildet [digest] den Vergleichswert mit seiner keyId. */
    fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)? = null): CommandReplay?

    /** Schreibt das Ergebnis in derselben Transaktion wie die Wirkung. */
    fun record(tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>)

    /** Entfernt die gespeicherten Digests zu den Werten des gelöschten Objekts (SPEC-443 Nr. 7). */
    fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID)

    /** Entfernt im Abschluss-Commit die Aufzeichnungen dieses Systemaufrufers (SPEC-443 Nr. 6 c)). */
    fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller)
}
