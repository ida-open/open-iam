package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Mittel des Aufrufers hinter dem Port: Der Betreiber setzt Schlüssel ein und macht die Verwahrung unerreichbar. */
interface LookupKeyCustody {
    /** Setzt den Schlüssel [keyId] des Zwecks als aktiven ein; die früheren bleiben lesbar. */
    fun activate(tenantId: TenantId, purpose: LookupPurpose, keyId: String)

    /** Macht die Verwahrung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `LookupKeyProvider`: der Port und die Verwahrung dahinter. */
class LookupKeySubject(val provider: LookupKeyProvider, val custody: LookupKeyCustody) :
    ContractEnvironment by environmentOf(custody)

/** Fälle des Ports `LookupKeyProvider` (`portId` [PORT_ID]) nach SPEC-500 (`LKP-CT`) und SPEC-304 Nr. 1. */
object LookupKeyContract {
    const val PORT_ID = "lookup-key"
    private const val MAC_BYTES = 32

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> LookupKeySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("LKP-CT-01", ::activeKeyIsReadableAndMacIsStable),
        ContractCase("LKP-CT-02", ::formerKeyStaysReadable),
        ContractCase("LKP-CT-03", ::refusesAForeignKeyAndAnOutage),
        ContractCase("ISO-01", ::resolvesTheKeyIdPerTenant),
    )

    private fun keyId(purpose: LookupPurpose, number: Int) = "lk-${purpose.name.lowercase()}-$number"

    /**
     * Je Zweck `activeKeyId`, `readableKeyIds` und zweimal `mac` derselben Eingabe: lesbar, 256 Bit, gleich,
     * verschieden.
     */
    private fun activeKeyIsReadableAndMacIsStable(subject: LookupKeySubject) = with(subject) {
        fixtureCall { for (purpose in LookupPurpose.entries) custody.activate(A, purpose, keyId(purpose, 1)) }
        for (purpose in LookupPurpose.entries) {
            val active = provider.activeKeyId(A, purpose)
            oracle(active == keyId(purpose, 1)) { "activeKeyId($purpose) ist $active, erwartet ${keyId(purpose, 1)}" }
            oracle(active in provider.readableKeyIds(A, purpose)) {
                "der aktive Schlüssel von $purpose ist nicht lesbar"
            }
            val first = provider.mac(A, active, bytes("eingabe-1"))
            oracle(first.size == MAC_BYTES) { "mac von $purpose hat ${first.size * 8} Bit, erwartet 256" }
            oracle(first.contentEquals(provider.mac(A, active, bytes("eingabe-1")))) {
                "mac von $purpose ist nicht stabil"
            }
            oracle(!first.contentEquals(provider.mac(A, active, bytes("eingabe-2")))) {
                "mac von $purpose ist für eine andere Eingabe gleich"
            }
        }
    }

    /** Neuer aktiver Schlüssel: der frühere bleibt lesbar, sein `mac` unverändert. */
    private fun formerKeyStaysReadable(subject: LookupKeySubject) = with(subject) {
        val purpose = LookupPurpose.PRINCIPAL_LINK
        fixtureCall { custody.activate(A, purpose, "lk-1") }
        val before = provider.mac(A, "lk-1", bytes("eingabe"))
        fixtureCall { custody.activate(A, purpose, "lk-2") }
        oracle(provider.activeKeyId(A, purpose) == "lk-2") {
            "activeKeyId nennt nach dem Wechsel nicht den neuen Schlüssel"
        }
        oracle(provider.readableKeyIds(A, purpose).toSet() == setOf("lk-1", "lk-2")) {
            "readableKeyIds nennt nach dem Wechsel ${provider.readableKeyIds(A, purpose)}"
        }
        oracle(before.contentEquals(provider.mac(A, "lk-1", bytes("eingabe")))) {
            "mac des früheren Schlüssels ändert sich"
        }
        oracle(!before.contentEquals(provider.mac(A, "lk-2", bytes("eingabe")))) {
            "beide Schlüssel bilden denselben mac"
        }
    }

    /** Schlüssel eines Mandanten, Aufruf für einen anderen; Verwahrung nicht erreichbar: nie ein leerer Bestand. */
    private fun refusesAForeignKeyAndAnOutage(subject: LookupKeySubject) = with(subject) {
        val purpose = LookupPurpose.SOURCE_CORRELATION
        fixtureCall {
            custody.activate(A, purpose, "lk-a")
            custody.activate(B, purpose, "lk-b")
        }
        oracle("lk-a" !in provider.readableKeyIds(B, purpose)) { "readableKeyIds von B nennt einen Schlüssel von A" }
        expectFailure("mac(B, lk-a)") { provider.mac(B, "lk-a", bytes("eingabe")) }
        duringOutage(custody::setReachable) {
            expectOutageFailure("readableKeyIds bei nicht erreichbarer Verwahrung") {
                provider.readableKeyIds(A, purpose)
            }
            val payload = bytes("eingabe")
            expectOutageFailure("mac bei nicht erreichbarer Verwahrung") { provider.mac(A, "lk-a", payload) }
        }
    }

    /**
     * Dieselbe `keyId` in A und B bezeichnet je den Schlüssel des eigenen Mandanten; ein Schlüssel nur in B ist in A
     * unlesbar.
     */
    private fun resolvesTheKeyIdPerTenant(subject: LookupKeySubject) = with(subject) {
        val purpose = LookupPurpose.ACCOUNT_EXEMPTION
        fixtureCall {
            custody.activate(A, purpose, "lk-shared")
            custody.activate(B, purpose, "lk-shared")
            custody.activate(B, purpose, "lk-only-b")
        }
        oracle("lk-only-b" !in provider.readableKeyIds(A, purpose)) {
            "readableKeyIds von A nennt einen Schlüssel nur von B"
        }
        expectFailure("mac(A, lk-only-b)") { provider.mac(A, "lk-only-b", bytes("eingabe")) }
        val macInA = provider.mac(A, "lk-shared", bytes("eingabe"))
        oracle(!macInA.contentEquals(provider.mac(B, "lk-shared", bytes("eingabe")))) {
            "dieselbe keyId bildet in A und B denselben mac"
        }
    }
}
