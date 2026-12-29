package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CursorKey
import io.github.pt9912.openiam.blf.api.CursorKeyProvider
import io.github.pt9912.openiam.blf.api.TenantId

/** Mittel des Aufrufers hinter dem Port: die Verwahrung der Schlüssel und ihre Erreichbarkeit. */
interface CursorKeyVault {
    /** Legt [key] in die Verwahrung des Mandanten; er ist danach der aktuelle, frühere bleiben abrufbar. */
    fun put(tenantId: TenantId, key: CursorKey)

    /** Macht die Verwahrung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `CursorKeyProvider`: der Port und die Verwahrung dahinter. */
class CursorKeySubject(val provider: CursorKeyProvider, val vault: CursorKeyVault) :
    ContractEnvironment by environmentOf(vault)

/**
 * Fälle des Ports `CursorKeyProvider` (`portId` [PORT_ID]) nach SPEC-500 (`CKP-CT`), SPEC-387 Nr. 7 c) und
 * SPEC-304 Nr. 1 (`ISO-01`, `ISO-03`).
 */
object CursorKeyContract {
    const val PORT_ID = "cursor-key"
    private const val KEY_BYTES = 32
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val WITHOUT_KEYS = TenantId("contract-without-keys")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> CursorKeySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("CKP-CT-01", ::keepsEarlierKeysAfterARotation),
        ContractCase("CKP-CT-02", ::knowsNoForeignKey),
        ContractCase("CKP-CT-03", ::neverSubstitutesAKey),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", ::rotationStaysInTheTenant),
    )

    private fun key(id: String, seed: Int) = CursorKey(id, ByteArray(KEY_BYTES) { (seed * 31 + it).toByte() })

    private fun same(read: CursorKey?, expected: CursorKey) =
        read != null && read.keyId == expected.keyId && read.key.contentEquals(expected.key)

    private fun CursorKeySubject.expectById(tenantId: TenantId, expected: CursorKey) {
        val read = provider.byId(tenantId, expected.keyId)
        oracle(same(read, expected)) { "byId($tenantId, ${expected.keyId}) liefert $read, nicht den abgelegten" }
        oracle(read!!.key.size == KEY_BYTES) { "byId($tenantId, ${expected.keyId}) liefert ${read.key.size * 8} Bit" }
    }

    /** `current`, danach Wechsel: `byId` liefert den früheren und den neuen mit je 256 Bit, `current` den neuen. */
    private fun keepsEarlierKeysAfterARotation(subject: CursorKeySubject) = with(subject) {
        val first = key("key-1", 1)
        val second = key("key-2", 2)
        fixtureCall { vault.put(A, first) }
        oracle(same(provider.current(A), first)) { "current liefert nicht den abgelegten Schlüssel" }
        fixtureCall { vault.put(A, second) }
        expectById(A, first)
        expectById(A, second)
        oracle(same(provider.current(A), second)) { "current nennt nach dem Wechsel nicht den neuen Schlüssel" }
    }

    /** Unbekannte `keyId`; `keyId` eines anderen Mandanten, in beide Richtungen: kein Schlüssel. */
    private fun knowsNoForeignKey(subject: CursorKeySubject) = with(subject) {
        val ofA = key("key-a", 3)
        val ofB = key("key-b", 4)
        fixtureCall {
            vault.put(A, ofA)
            vault.put(B, ofB)
        }
        expectById(A, ofA)
        expectById(B, ofB)
        oracle(provider.byId(A, "key-unknown") == null) { "byId mit unbekannter keyId liefert einen Schlüssel" }
        oracle(provider.byId(A, ofB.keyId) == null) { "byId($A) liefert den Schlüssel von $B" }
        oracle(provider.byId(B, ofA.keyId) == null) { "byId($B) liefert den Schlüssel von $A" }
        oracle(same(provider.current(B), ofB)) { "current($B) nennt nicht den Schlüssel von $B" }
    }

    /**
     * Verwahrung nicht erreichbar: eine `Exception` je Aufruf,
     * für einen gelesenen und einen nie gelesenen Schlüssel.
     */
    private fun neverSubstitutesAKey(subject: CursorKeySubject) = with(subject) {
        val read = key("key-read", 5)
        val unread = key("key-unread", 6)
        fixtureCall { vault.put(A, read) }
        expectById(A, read)
        fixtureCall { vault.put(A, unread) }
        duringOutage(vault::setReachable) {
            refuses("current($A)") { provider.current(A) }
            refuses("byId($A, ${read.keyId})") { provider.byId(A, read.keyId) }
            refuses("byId($A, ${unread.keyId})") { provider.byId(A, unread.keyId) }
        }
    }

    /**
     * `ISO-01`: Dieselbe `keyId` in A und B mit verschiedenem Schlüssel, ein Schlüssel nur in B, `current` je Mandant
     * in der Reihenfolge, in der die Schlüssel abgelegt sind. `current` ohne Schlüssel endet auch wiederholt mit
     * einer gewöhnlichen Ausnahme ohne Schlüsselmaterial (SPEC-387 Nr. 7 c)).
     */
    private fun readsStayInTheTenant(subject: CursorKeySubject) = with(subject) {
        val sharedInA = key("key-shared", 7)
        val sharedInB = key("key-shared", 8)
        val onlyInB = key("key-only-b", 9)
        fixtureCall {
            vault.put(A, sharedInA)
            vault.put(B, sharedInB)
            vault.put(B, onlyInB)
        }
        expectById(A, sharedInA)
        expectById(B, sharedInB)
        expectById(B, onlyInB)
        oracle(provider.byId(A, onlyInB.keyId) == null) { "byId($A) liefert den Schlüssel nur in $B" }
        oracle(same(provider.current(A), sharedInA)) { "current($A) nennt nicht den Schlüssel von $A" }
        oracle(same(provider.current(B), onlyInB)) { "current($B) nennt nicht den zuletzt abgelegten von $B" }
        val foreignKeys = listOf(sharedInA, sharedInB, onlyInB)
        repeat(2) {
            val what = "current($WITHOUT_KEYS), Versuch ${it + 1}"
            val failure = runCatching { provider.current(WITHOUT_KEYS) }.exceptionOrNull()
            oracle(failure is Exception) {
                val actual = failure?.let { it::class.java.simpleName } ?: "einen Schlüssel"
                "$what liefert $actual statt einer gewöhnlichen Ausnahme"
            }
            val diagnostic = failure?.stackTraceToString().orEmpty()
            oracle(foreignKeys.none { containsKeyMaterial(diagnostic, it) }) {
                "$what nennt Schlüsselmaterial in der Ausnahme"
            }
        }
    }

    /**
     * `ISO-03`: Wechsel unter A, danach unter B, bei gleicher Kennung des ersten Schlüssels in beiden Mandanten: Der
     * jeweils andere Mandant behält `current` und seine Schlüssel, und die neue `keyId` ist dort unbekannt.
     */
    private fun rotationStaysInTheTenant(subject: CursorKeySubject) = with(subject) {
        val firstInA = key("key-1", 10)
        val firstInB = key("key-1", 11)
        fixtureCall {
            vault.put(A, firstInA)
            vault.put(B, firstInB)
        }
        val secondInA = key("key-2", 12)
        fixtureCall { vault.put(A, secondInA) }
        oracle(same(provider.current(A), secondInA)) { "current($A) nennt nach dem Wechsel nicht den neuen Schlüssel" }
        oracle(same(provider.current(B), firstInB)) { "current($B) ändert sich mit dem Wechsel unter $A" }
        expectById(A, firstInA)
        expectById(B, firstInB)
        oracle(provider.byId(B, secondInA.keyId) == null) { "byId($B) kennt den neuen Schlüssel von $A" }
        val thirdInB = key("key-3", 13)
        fixtureCall { vault.put(B, thirdInB) }
        oracle(same(provider.current(B), thirdInB)) { "current($B) nennt nach dem Wechsel nicht den neuen Schlüssel" }
        oracle(same(provider.current(A), secondInA)) { "current($A) ändert sich mit dem Wechsel unter $B" }
        expectById(A, secondInA)
        oracle(provider.byId(A, thirdInB.keyId) == null) { "byId($A) kennt den neuen Schlüssel von $B" }
    }

    private fun containsKeyMaterial(diagnostic: String, key: CursorKey): Boolean =
        diagnostic.contains(key.key.contentToString()) ||
            diagnostic.contains(key.key.toHexString(), ignoreCase = true) ||
            diagnostic.contains(java.util.Base64.getEncoder().encodeToString(key.key))

    /** Bei nicht erreichbarer Verwahrung endet der Aufruf mit einer `Exception`; `Error` ergibt `ERROR` (SPEC-087). */
    private fun refuses(what: String, call: () -> CursorKey?) {
        val attempt = attemptWithException(what, call)
        oracle(attempt.isFailure) { "$what liefert bei nicht erreichbarer Verwahrung ${attempt.getOrNull()}" }
    }
}
