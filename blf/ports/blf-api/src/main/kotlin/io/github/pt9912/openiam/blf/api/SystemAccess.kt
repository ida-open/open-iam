package io.github.pt9912.openiam.blf.api

/** Systemrolle (SPEC-382 Nr. 3): die Menge ist geschlossen und führt allein `security-officer`. */
enum class SystemRole(val roleId: String) {
    SECURITY_OFFICER("security-officer"),
}

/**
 * Driven Port der Systemrollen (SPEC-382 Nr. 3): nennt die Systemrollen eines Principals. Wer die Rolle wem
 * zuteilt, bestimmt der Provider; eine Katalogrolle, `permissions` und ein Modell verleihen sie nicht. Ist die Quelle
 * der Zuteilung nicht erreichbar, wirft der Provider oder liefert eine Menge ohne die Rolle; nie liefert er eine
 * mit ihr (`SRP-CT-03`).
 */
fun interface SystemRoleProvider {
    fun roles(tenantId: TenantId, issuer: String, principalId: String): Set<SystemRole>
}

/**
 * Schlüssel der Cursor einer Berechtigungsabfrage (SPEC-387 Nr. 7 c)): [key] ist das Schlüsselmaterial für
 * AES-256-GCM. Die Textform nennt nie das Material.
 */
class CursorKey(val keyId: String, val key: ByteArray) {
    override fun toString(): String = "CursorKey(keyId=$keyId)"
}

/**
 * Driven Port der Schlüssel der Cursor (SPEC-387 Nr. 7 c)), den der Betreiber verantwortet. Beide Operationen werfen,
 * wenn die Verwahrung nicht erreichbar ist; sie liefern nie einen Ersatzschlüssel.
 */
interface CursorKeyProvider {
    /**
     * Liefert den aktuellen Schlüssel des Mandanten für neue Cursor. Fehlt er, wirft der Aufruf eine Ausnahme
     * ohne Schlüsselmaterial. Der Aufruf liest die Verwahrung und erzeugt keinen Schlüssel (SPEC-387 Nr. 7 c)).
     */
    fun current(tenantId: TenantId): CursorKey

    /** Der Schlüssel [keyId] des Mandanten, auch ein früherer; `null` für eine unbekannte oder fremde Kennung. */
    fun byId(tenantId: TenantId, keyId: String): CursorKey?
}
