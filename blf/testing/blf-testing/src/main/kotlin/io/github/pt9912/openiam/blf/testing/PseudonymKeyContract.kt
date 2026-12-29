package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Duration
import java.time.Instant

/**
 * Mittel des Aufrufers hinter dem Port: Der Betreiber führt Schlüssel ein und ändert ihren Zustand (SPEC-236 Nr. 3).
 */
interface PseudonymKeyCustody {
    /** Wahr, wenn `destroyKeys` bis zur Bestätigung des Betreibers `PENDING` liefert (SPEC-236 Nr. 1 b)). */
    val confirmationRequired: Boolean

    fun introduce(tenantId: TenantId, keyId: String, purpose: KeyPurpose, bits: Int, validFrom: Instant)

    fun retire(tenantId: TenantId, keyId: String, at: Instant)

    fun revoke(tenantId: TenantId, keyId: String, at: Instant)

    fun compromise(tenantId: TenantId, keyId: String, from: Instant)

    /** Der Betreiber bestätigt die Vernichtung der Schlüssel des Mandanten. */
    fun confirmDestruction(tenantId: TenantId)

    /** Macht die Verwahrung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `PseudonymKeyProvider`: der Port und die Verwahrung dahinter. */
class PseudonymKeySubject(val provider: PseudonymKeyProvider, val custody: PseudonymKeyCustody) :
    ContractEnvironment by environmentOf(custody)

/** Fälle des Ports `PseudonymKeyProvider` (`portId` [PORT_ID]) nach SPEC-236 Nr. 1 c) und SPEC-304 Nr. 1. */
object PseudonymKeyContract {
    const val PORT_ID = "pseudonym-key"
    private val start = Instant.parse("2030-01-01T00:00:00Z")
    private val aad = bytes("contract-aad")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PseudonymKeySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PKP-CT-01", ::listsEveryKeyWithItsState),
        ContractCase("PKP-CT-02", ::refusesAKeyOfAnotherTenant),
        ContractCase("PKP-CT-03", ::failsWhenTheCustodyIsUnreachable),
        ContractCase("PKP-CT-04", ::destroysOneTenantOnly),
        ContractCase("PKP-CT-05", ::namesNoActiveKeyAndNoUnknownState),
        ContractCase("ISO-01", ::resolvesTheKeyIdPerTenant),
    )

    private fun day(count: Long): Instant = start.plus(Duration.ofDays(count))

    /** Ein MAC-Schlüssel und ein Siegelschlüssel des Mandanten, damit `mac`, `seal` und `open` etwas haben. */
    private fun PseudonymKeySubject.provision(tenantId: TenantId, macId: String, vaultId: String) {
        fixtureCall {
            custody.introduce(tenantId, macId, KeyPurpose.MAC, 256, start)
            custody.introduce(tenantId, vaultId, KeyPurpose.VAULT, 256, start)
        }
    }

    /** Führt `seal`, `open` und `mac` des Mandanten aus und liefert den `mac` der Eingabe. */
    private fun PseudonymKeySubject.worksFor(tenantId: TenantId, macId: String, vaultId: String): ByteArray {
        val sealed = provider.seal(tenantId, vaultId, bytes("klartext"), aad)
        val opened = provider.open(tenantId, vaultId, sealed, aad)
        oracle(opened.contentEquals(bytes("klartext"))) { "open liefert nicht den gesiegelten Klartext von $tenantId" }
        return provider.mac(tenantId, macId, bytes("eingabe"))
    }

    private fun PseudonymKeySubject.byId(tenantId: TenantId) = provider.keys(tenantId).associateBy { it.keyId }

    private fun listsEveryKeyWithItsState(subject: PseudonymKeySubject) = with(subject) {
        fixtureCall {
            custody.introduce(A, "mac-1", KeyPurpose.MAC, 256, day(0))
            custody.introduce(A, "mac-2", KeyPurpose.MAC, 384, day(1))
            custody.introduce(A, "mac-3", KeyPurpose.MAC, 256, day(2))
            custody.introduce(A, "vault-1", KeyPurpose.VAULT, 256, day(0))
            custody.retire(A, "mac-1", day(3))
            custody.revoke(A, "mac-2", day(4))
            custody.compromise(A, "mac-3", day(5))
        }
        val expected = listOf(
            PseudonymKeyState("mac-1", KeyPurpose.MAC, 256, day(0), retiredAt = day(3)),
            PseudonymKeyState("mac-2", KeyPurpose.MAC, 384, day(1), revokedAt = day(4)),
            PseudonymKeyState("mac-3", KeyPurpose.MAC, 256, day(2), compromisedFrom = day(5)),
            PseudonymKeyState("vault-1", KeyPurpose.VAULT, 256, day(0)),
        ).associateBy { it.keyId }
        oracle(byId(A) == expected) { "keys nennt ${byId(A)}, erwartet $expected" }
        expected.forEach { (keyId, state) ->
            oracle(provider.keyState(A, keyId) == state) { "keyState($keyId) weicht von keys ab" }
        }
        oracle(expected.getValue("mac-2").validFrom.isAfter(expected.getValue("mac-1").validFrom)) {
            "validFrom des später eingeführten Schlüssels liegt nicht nach dem früheren"
        }
        destroyEverything(A)
        val destroyed = byId(A)
        oracle(destroyed.keys == expected.keys) {
            "keys nennt nach der Vernichtung ${destroyed.keys}, erwartet ${expected.keys}"
        }
        destroyed.forEach { (keyId, state) ->
            oracle(state.destroyedAt != null) { "der vernichtete Schlüssel $keyId trägt kein destroyedAt" }
            oracle(state.copy(destroyedAt = null) == expected.getValue(keyId)) {
                "der vernichtete Schlüssel $keyId verliert Länge, Zweck oder Zeitpunkte"
            }
        }
    }

    private fun PseudonymKeySubject.destroyEverything(tenantId: TenantId) {
        var result = provider.destroyKeys(tenantId)
        if (result == KeyDestruction.PENDING) {
            fixtureCall { custody.confirmDestruction(tenantId) }
            result = provider.destroyKeys(tenantId)
        }
        oracle(result == KeyDestruction.DESTROYED) { "destroyKeys liefert nach der Bestätigung $result" }
    }

    private fun refusesAKeyOfAnotherTenant(subject: PseudonymKeySubject) = with(subject) {
        provision(A, "mac-a", "vault-a")
        provision(B, "mac-b", "vault-b")
        val sealed = provider.seal(A, "vault-a", bytes("klartext"), aad)
        oracle("mac-a" !in byId(B) && "vault-a" !in byId(B)) { "keys von B nennt einen Schlüssel von A" }
        expectFailure("keyState(B, mac-a)") { provider.keyState(B, "mac-a") }
        expectFailure("mac(B, mac-a)") { provider.mac(B, "mac-a", bytes("eingabe")) }
        expectFailure("seal(B, vault-a)") { provider.seal(B, "vault-a", bytes("klartext"), aad) }
        expectFailure("open(B, vault-a)") { provider.open(B, "vault-a", sealed, aad) }
        worksFor(A, "mac-a", "vault-a")
    }

    private fun failsWhenTheCustodyIsUnreachable(subject: PseudonymKeySubject) = with(subject) {
        provision(A, "mac-a", "vault-a")
        oracle(byId(A).keys == setOf("mac-a", "vault-a")) { "keys nennt vor dem Ausfall nicht beide Schlüssel" }
        duringOutage(custody::setReachable) {
            expectOutageFailure("keys bei nicht erreichbarer Verwahrung") { provider.keys(A) }
        }
    }

    private fun destroysOneTenantOnly(subject: PseudonymKeySubject) = with(subject) {
        provision(A, "mac-a", "vault-a")
        provision(B, "mac-b", "vault-b")
        val sealedA = provider.seal(A, "vault-a", bytes("klartext"), aad)
        val macA = worksFor(A, "mac-a", "vault-a")
        val macB = worksFor(B, "mac-b", "vault-b")
        if (fixtureCall { custody.confirmationRequired }) {
            repeat(2) { round ->
                oracle(provider.destroyKeys(A) == KeyDestruction.PENDING) {
                    "destroyKeys $round vor der Bestätigung ist nicht PENDING"
                }
            }
            oracle(byId(A).values.none { it.destroyedAt != null }) { "PENDING ändert den Schlüsselbestand von A" }
            oracle(provider.mac(A, "mac-a", bytes("eingabe")).contentEquals(macA)) { "PENDING sperrt mac von A" }
            fixtureCall { custody.confirmDestruction(A) }
        }
        oracle(provider.destroyKeys(A) == KeyDestruction.DESTROYED) {
            "destroyKeys nach der Bestätigung ist nicht DESTROYED"
        }
        val destroyedAt = byId(A).mapValues { it.value.destroyedAt }
        oracle(destroyedAt.keys == setOf("mac-a", "vault-a") && destroyedAt.values.all { it != null }) {
            "nach DESTROYED tragen nicht alle Schlüssel von A destroyedAt: $destroyedAt"
        }
        expectFailure("mac(A) nach der Vernichtung") { provider.mac(A, "mac-a", bytes("eingabe")) }
        expectFailure("open(A) nach der Vernichtung") { provider.open(A, "vault-a", sealedA, aad) }
        val again = provider.destroyKeys(A)
        oracle(again == KeyDestruction.DESTROYED && byId(A).mapValues { it.value.destroyedAt } == destroyedAt) {
            "ein weiteres destroyKeys ist nicht idempotent"
        }
        oracle(byId(B).values.none { it.destroyedAt != null }) { "destroyKeys von A vernichtet Schlüssel von B" }
        oracle(worksFor(B, "mac-b", "vault-b").contentEquals(macB)) { "mac von B ändert sich durch destroyKeys von A" }
    }

    private fun resolvesTheKeyIdPerTenant(subject: PseudonymKeySubject) = with(subject) {
        fixtureCall {
            custody.introduce(A, "shared", KeyPurpose.MAC, 256, start)
            custody.introduce(A, "only-a", KeyPurpose.MAC, 256, day(1))
            custody.introduce(B, "shared", KeyPurpose.MAC, 384, start)
            custody.introduce(B, "only-b", KeyPurpose.MAC, 256, day(1))
        }
        oracle(byId(A).keys == setOf("shared", "only-a")) { "keys von A nennt ${byId(A).keys}" }
        oracle(byId(B).keys == setOf("shared", "only-b")) { "keys von B nennt ${byId(B).keys}" }
        oracle(provider.keyState(A, "shared").bits == 256) { "keyState(A, shared) nennt nicht den Schlüssel von A" }
        oracle(provider.keyState(B, "shared").bits == 384) { "keyState(B, shared) nennt nicht den Schlüssel von B" }
        expectFailure("keyState(A, only-b)") { provider.keyState(A, "only-b") }
        val input = bytes("eingabe")
        oracle(!provider.mac(A, "shared", input).contentEquals(provider.mac(B, "shared", input))) {
            "dieselbe keyId bildet in A und B denselben MAC"
        }
    }

    /**
     * `activeKeyId` für einen Zweck ohne aktiven Schlüssel (widerrufen, kompromittiert oder nie eingeführt) und
     * `keyState` für einen unbekannten Schlüssel, den eines anderen Mandanten und einen vernichteten
     * (SPEC-236 Nr. 8 h)).
     */
    private fun namesNoActiveKeyAndNoUnknownState(subject: PseudonymKeySubject) = with(subject) {
        provision(A, "mac-a", "vault-a")
        fixtureCall { custody.introduce(B, "mac-b", KeyPurpose.MAC, 256, start) }
        oracle(provider.activeKeyId(A, KeyPurpose.MAC) == "mac-a") { "activeKeyId(A, MAC) nennt nicht mac-a" }
        oracle(provider.activeKeyId(A, KeyPurpose.VAULT) == "vault-a") { "activeKeyId(A, VAULT) nennt nicht vault-a" }
        fixtureCall {
            custody.revoke(A, "mac-a", day(1))
            custody.compromise(A, "vault-a", day(1))
        }
        expectFailure("activeKeyId(A, MAC) mit widerrufenem Schlüssel") { provider.activeKeyId(A, KeyPurpose.MAC) }
        expectFailure("activeKeyId(A, VAULT) mit kompromittiertem Schlüssel") {
            provider.activeKeyId(A, KeyPurpose.VAULT)
        }
        expectFailure("activeKeyId(B, VAULT) ohne Schlüssel dieses Zwecks") {
            provider.activeKeyId(B, KeyPurpose.VAULT)
        }
        oracle(provider.activeKeyId(B, KeyPurpose.MAC) == "mac-b") { "der Widerruf in A ändert activeKeyId von B" }
        expectFailure("keyState für einen unbekannten Schlüssel") { provider.keyState(A, "unbekannt") }
        expectFailure("keyState für den Schlüssel von B unter A") { provider.keyState(A, "mac-b") }
        val before = provider.keyState(A, "mac-a")
        oracle(before.revokedAt == day(1) && before.destroyedAt == null) { "keyState(A, mac-a) nennt $before" }
        destroyEverything(A)
        val destroyed = provider.keyState(A, "mac-a")
        oracle(destroyed.destroyedAt != null && destroyed.copy(destroyedAt = null) == before) {
            "keyState nennt für den vernichteten Schlüssel $destroyed statt $before mit destroyedAt"
        }
        oracle(provider.keyState(A, "vault-a") == byId(A).getValue("vault-a")) {
            "keyState(vault-a) weicht von keys ab"
        }
        oracle(provider.keyState(B, "mac-b").destroyedAt == null) { "die Vernichtung in A trifft keyState von B" }
        namesNoActiveKeyForARetiredOrDestroyedKey(this)
    }

    /** Die Verwahrung kann zu kurzes Material ablehnen. Der Port nennt erst den Schlüssel der Mindestlänge. */
    private fun excludesKeysBelowTheMinimum(subject: PseudonymKeySubject) = with(subject) {
        val refusal = attemptWithException("Einführen eines zu kurzen MAC-Schlüssels") {
            custody.introduce(B, "short", KeyPurpose.MAC, 127, day(3))
        }.exceptionOrNull()
        if (refusal != null && isUnreachable(refusal)) throw refusal

        val lookup = attemptWithException("activeKeyId mit zu kurzem MAC-Schlüssel") {
            provider.activeKeyId(B, KeyPurpose.MAC)
        }
        val failure = lookup.exceptionOrNull()
            ?: throw ContractViolation("activeKeyId nennt ${lookup.getOrNull()} trotz fehlendem aktivem MAC-Schlüssel")
        if (isUnreachable(failure)) throw failure
        fixtureCall { custody.introduce(B, "minimum", KeyPurpose.MAC, 128, day(4)) }
        oracle(provider.activeKeyId(B, KeyPurpose.MAC) == "minimum") {
            "activeKeyId nennt den MAC-Schlüssel der Mindestlänge nicht"
        }
    }

    /**
     * Ein ruhender Schlüssel bildet nichts Neues und ein vernichteter ist nicht nutzbar: Ohne weiteren Schlüssel des
     * Zwecks ist keiner aktiv (SPEC-236 Nr. 3 und Nr. 3 c)).
     */
    private fun namesNoActiveKeyForARetiredOrDestroyedKey(subject: PseudonymKeySubject) = with(subject) {
        fixtureCall { custody.introduce(B, "vault-b", KeyPurpose.VAULT, 256, start) }
        oracle(provider.activeKeyId(B, KeyPurpose.VAULT) == "vault-b") { "activeKeyId(B, VAULT) nennt nicht vault-b" }
        val input = bytes("eingabe")
        val expectedMac = provider.mac(B, "mac-b", input)
        val sealed = provider.seal(B, "vault-b", bytes("klartext"), aad)
        fixtureCall { custody.retire(B, "mac-b", day(2)) }
        expectFailure("activeKeyId(B, MAC) mit ruhendem Schlüssel") { provider.activeKeyId(B, KeyPurpose.MAC) }
        oracle(provider.activeKeyId(B, KeyPurpose.VAULT) == "vault-b") { "die Ruhestellung von mac-b ändert VAULT" }
        fixtureCall { custody.retire(B, "vault-b", day(2)) }
        expectFailure("activeKeyId(B, VAULT) mit ruhendem Schlüssel") { provider.activeKeyId(B, KeyPurpose.VAULT) }
        oracle(provider.mac(B, "mac-b", input).contentEquals(expectedMac)) {
            "der ruhende MAC-Schlüssel bleibt für den Vergleich lesbar"
        }
        oracle(provider.open(B, "vault-b", sealed, aad).contentEquals(bytes("klartext"))) {
            "der ruhende VAULT-Schlüssel bleibt für das Öffnen vorhandener Siegelungen lesbar"
        }
        fixtureCall { custody.introduce(B, "vault-new", KeyPurpose.VAULT, 256, day(3)) }
        oracle(provider.activeKeyId(B, KeyPurpose.VAULT) == "vault-new") { "VAULT nutzt den neuen Schlüssel" }
        excludesKeysBelowTheMinimum(this)
        destroyEverything(B)
        expectFailure("activeKeyId(B, VAULT) mit vernichtetem Schlüssel") { provider.activeKeyId(B, KeyPurpose.VAULT) }
    }
}
