package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm.ED25519
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.time.Duration
import java.time.Instant

/** Mittel des Aufrufers hinter dem Port: Der Betreiber legt Schlüssel an und ändert ihren Zustand (SPEC-222 Nr. 6). */
interface AuditKeyCustody {
    /** Legt einen Schlüssel des Verfahrens [algorithm] im Geltungsraum an; der Adapter bildet das Schlüsselpaar. */
    fun introduce(
        scope: TransactionScope,
        keyId: String,
        algorithm: AuditKeyAlgorithm,
        validFrom: Instant,
        validUntil: Instant?,
    )

    fun revoke(scope: TransactionScope, keyId: String, at: Instant)

    fun compromise(scope: TransactionScope, keyId: String, from: Instant)

    /** Macht die Schlüsselverwaltung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `AuditKeyProvider`: der Port und die Schlüsselverwaltung dahinter. */
class AuditKeySubject(val provider: AuditKeyProvider, val custody: AuditKeyCustody) :
    ContractEnvironment by environmentOf(custody)

/**
 * Fälle des Ports `AuditKeyProvider` (`portId` [PORT_ID]) nach SPEC-458 Nr. 5 und SPEC-304 Nr. 1.
 * ECDSA-Signaturen prüft das Orakel in DER-Form nach SPEC-222 Nr. 2 c).
 */
object AuditKeyContract {
    const val PORT_ID = "audit-key"
    private val installation = TransactionScope.Installation
    private val scopeA = TransactionScope.Tenant(A)
    private val scopeB = TransactionScope.Tenant(B)
    private val start = Instant.parse("2030-01-01T00:00:00Z")
    private val payload = bytes("pruefpunkt-a")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AuditKeySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("AKP-CT-01", ::signsWithBothAlgorithms),
        ContractCase("AKP-CT-02", ::refusesAKeyOfAnotherScope),
        ContractCase("AKP-CT-03", ::failsWhenTheKeyManagementIsUnreachable),
        ContractCase("AKP-CT-04", ::listsEveryKeyWithItsState),
        ContractCase("ISO-01", ::resolvesTheKeyIdPerScope),
    )

    private fun day(count: Long): Instant = start.plus(Duration.ofDays(count))

    private fun AuditKeySubject.byId(scope: TransactionScope) = provider.keys(scope).associateBy { it.keyId }

    private fun verifies(key: AuditSigningKey, data: ByteArray, signature: ByteArray): Boolean {
        val scheme = when (key.algorithm) {
            AuditKeyAlgorithm.ED25519 -> "Ed25519"
            AuditKeyAlgorithm.ECDSA_P256 -> "SHA256withECDSA"
        }
        return try {
            Signature.getInstance(scheme).run {
                initVerify(key.publicKey)
                update(data)
                verify(signature)
            }
        } catch (_: GeneralSecurityException) {
            false
        }
    }

    private fun exchangeKey(key: AuditSigningKey): PublicKey {
        val supplied = key.publicKey
        val encoded = supplied.encoded
        oracle(supplied.format == "X.509" && encoded != null) { "publicKey hat keine X.509-Kodierung" }
        val algorithm = if (key.algorithm == ED25519) "Ed25519" else "EC"
        val decoded = try {
            KeyFactory.getInstance(algorithm).generatePublic(X509EncodedKeySpec(encoded))
        } catch (_: GeneralSecurityException) {
            throw ContractViolation("publicKey ist kein SubjectPublicKeyInfo für das Verfahren $algorithm")
        }
        if (key.algorithm == AuditKeyAlgorithm.ECDSA_P256) {
            val p256 = AlgorithmParameters.getInstance("EC").apply { init(ECGenParameterSpec("secp256r1")) }
                .getParameterSpec(ECParameterSpec::class.java)
            val actual = (decoded as ECPublicKey).params
            oracle(actual.curve == p256.curve && actual.generator == p256.generator &&
                actual.order == p256.order && actual.cofactor == p256.cofactor) { "publicKey bezeichnet nicht P-256" }
        }
        return decoded
    }

    private fun AuditKeySubject.expectSignature(
        scope: TransactionScope, keyId: String, data: ByteArray, exchanged: Boolean = false,
    ) {
        val key = byId(scope)[keyId] ?: throw ContractViolation("keys von $scope nennt $keyId nicht")
        val signature = provider.sign(scope, keyId, data)
        val verifiedKey = if (exchanged) key.copy(publicKey = exchangeKey(key)) else key
        oracle(verifies(verifiedKey, data, signature)) {
            "die Signatur von sign($scope, $keyId) über ${data.size} Byte besteht nicht gegen den publicKey"
        }
    }

    /** Je ein Schlüssel `ED25519` und `ECDSA_P256` im Mandanten und in der Installation; auch leere Daten. */
    private fun signsWithBothAlgorithms(subject: AuditKeySubject) = with(subject) {
        fixtureCall {
            custody.introduce(scopeA, "ed", AuditKeyAlgorithm.ED25519, start, null)
            custody.introduce(scopeA, "ec", AuditKeyAlgorithm.ECDSA_P256, start, null)
            custody.introduce(installation, "inst", AuditKeyAlgorithm.ED25519, start, null)
            custody.introduce(installation, "inst-ec", AuditKeyAlgorithm.ECDSA_P256, start, null)
        }
        for (keyId in listOf("ed", "ec")) {
            expectSignature(scopeA, keyId, payload, exchanged = true)
            expectSignature(scopeA, keyId, ByteArray(0))
        }
        expectSignature(installation, "inst", payload, exchanged = true)
        expectSignature(installation, "inst-ec", payload, exchanged = true)
        oracle(byId(scopeA).getValue("ed").algorithm == AuditKeyAlgorithm.ED25519) { "keys nennt das Verfahren von ed" }
        oracle(byId(scopeA).getValue("ec").algorithm == AuditKeyAlgorithm.ECDSA_P256) {
            "keys nennt das Verfahren von ec nicht"
        }
    }

    /** Der Schlüssel eines Mandanten steht nicht im Bestand eines anderen und der Installation, `sign` wirft dort. */
    private fun refusesAKeyOfAnotherScope(subject: AuditKeySubject) = with(subject) {
        fixtureCall {
            custody.introduce(scopeA, "key-a", AuditKeyAlgorithm.ED25519, start, null)
            custody.introduce(scopeB, "key-b", AuditKeyAlgorithm.ED25519, start, null)
            custody.introduce(installation, "key-i", AuditKeyAlgorithm.ED25519, start, null)
        }
        for ((owner, keyId) in listOf(scopeA to "key-a", scopeB to "key-b", installation to "key-i")) {
            for (other in listOf(scopeA, scopeB, installation).filter { it != owner }) {
                oracle(keyId !in byId(other)) { "keys von $other nennt den Schlüssel $keyId von $owner" }
                expectNeutralMissingKey(other, keyId)
            }
        }
        for ((scope, keyId) in listOf(scopeA to "key-a", scopeB to "key-b", installation to "key-i")) {
            expectSignature(scope, keyId, payload)
        }
    }

    private fun AuditKeySubject.expectNeutralMissingKey(scope: TransactionScope, keyId: String) {
        val unknownId = "fehlender-probe-key"
        val foreign = missingKey(scope, keyId)
        val unknown = missingKey(scope, unknownId)
        oracle(foreign.javaClass == unknown.javaClass && foreign.message == unknown.message) {
            "sign unterscheidet fremde und unbekannte Schlüssel"
        }
        val forbidden = listOf(keyId, unknownId, A.value, B.value)
        oracle(forbidden.none { foreign.message.orEmpty().contains(it) }) {
            "die Abweisung eines fehlenden Schlüssels enthält eine geschützte Kennung"
        }
    }

    private fun AuditKeySubject.missingKey(scope: TransactionScope, keyId: String): Exception {
        val thrown = runCatching {
            provider.sign(scope, keyId, payload)
        }.exceptionOrNull()
        oracle(thrown is Exception && thrown !is BlfException && thrown !is StoreViolation &&
            thrown !is TransactionFailed) { "sign weist den fehlenden Schlüssel nicht neutral ab" }
        return thrown as Exception
    }

    /** Ohne Schlüsselverwaltung wirft jeder Aufruf, für einen Mandanten und die Installation. */
    private fun failsWhenTheKeyManagementIsUnreachable(subject: AuditKeySubject) = with(subject) {
        fixtureCall {
            custody.introduce(scopeA, "key-a", AuditKeyAlgorithm.ED25519, start, null)
            custody.introduce(installation, "key-i", AuditKeyAlgorithm.ECDSA_P256, start, null)
        }
        oracle(byId(scopeA).keys == setOf("key-a") && byId(installation).keys == setOf("key-i")) {
            "keys nennt vor dem Ausfall nicht die angelegten Schlüssel"
        }
        duringOutage(custody::setReachable) {
            expectOutageFailure("keys($scopeA) bei nicht erreichbarer Schlüsselverwaltung") { provider.keys(scopeA) }
            expectOutageFailure("keys(Installation) bei nicht erreichbarer Schlüsselverwaltung") {
                provider.keys(installation)
            }
            expectOutageFailure("sign($scopeA) bei nicht erreichbarer Schlüsselverwaltung") {
                provider.sign(scopeA, "key-a", payload)
            }
            expectOutageFailure("sign(Installation) bei nicht erreichbarer Schlüsselverwaltung") {
                provider.sign(installation, "key-i", payload)
            }
        }
        expectSignature(scopeA, "key-a", payload)
    }

    /**
     * `keys` nennt jeden Schlüssel mit seinem Zustand, auch den abgelaufenen, widerrufenen und kompromittierten
     * (SPEC-222 Nr. 6 a)); `tenantId` ist der Mandant des Geltungsraums, in der Installation fehlt sie.
     */
    private fun listsEveryKeyWithItsState(subject: AuditKeySubject) = with(subject) {
        oracle(provider.keys(scopeB).isEmpty() && provider.keys(installation).isEmpty()) {
            "keys eines Geltungsraums ohne angelegten Schlüssel ist nicht die leere Liste"
        }
        fixtureCall {
            custody.introduce(scopeA, "expired", AuditKeyAlgorithm.ED25519, day(0), day(2))
            custody.introduce(scopeA, "revoked", AuditKeyAlgorithm.ECDSA_P256, day(1), null)
            custody.introduce(scopeA, "compromised", AuditKeyAlgorithm.ED25519, day(2), null)
            custody.introduce(scopeA, "current", AuditKeyAlgorithm.ECDSA_P256, day(3), day(9))
            custody.introduce(installation, "inst", AuditKeyAlgorithm.ED25519, day(0), null)
            custody.revoke(scopeA, "revoked", day(4))
            custody.compromise(scopeA, "compromised", day(5))
            custody.compromise(installation, "inst", day(6))
        }
        val expected = listOf(
            Triple("expired", day(0), day(2)),
            Triple("revoked", day(1), null),
            Triple("compromised", day(2), null),
            Triple("current", day(3), day(9)),
        )
        val listed = byId(scopeA)
        oracle(listed.keys == expected.map { it.first }.toSet()) { "keys von A nennt ${listed.keys}" }
        for ((keyId, validFrom, validUntil) in expected) {
            val key = listed.getValue(keyId)
            oracle(key.tenantId == A && key.keyId == keyId) { "keys nennt für $keyId die tenantId ${key.tenantId}" }
            oracle(key.validFrom == validFrom && key.validUntil == validUntil) {
                "keys nennt die Gültigkeit von $keyId falsch"
            }
        }
        val revoked = listed.getValue("revoked")
        oracle(revoked.revokedAt == day(4) && revoked.compromisedFrom == null) {
            "keys nennt den Widerruf von revoked nicht: $revoked"
        }
        val compromised = listed.getValue("compromised")
        oracle(compromised.compromisedFrom == day(5) && compromised.revokedAt == null) {
            "keys nennt die Kompromittierung von compromised nicht: $compromised"
        }
        oracle(listed.getValue("current").let { it.revokedAt == null && it.compromisedFrom == null }) {
            "keys nennt für current einen Widerruf oder eine Kompromittierung"
        }
        oracle(listed.getValue("expired").let { it.revokedAt == null && it.compromisedFrom == null }) {
            "keys nennt für expired einen Widerruf oder eine Kompromittierung"
        }
        oracle(listed.getValue("revoked").algorithm == AuditKeyAlgorithm.ECDSA_P256) { "revoked ist ECDSA_P256" }
        oracle(listed.getValue("compromised").algorithm == AuditKeyAlgorithm.ED25519) { "compromised ist ED25519" }
        val inst = byId(installation).getValue("inst")
        oracle(inst.tenantId == null && inst.compromisedFrom == day(6) && inst.algorithm == ED25519) {
            "keys der Installation nennt $inst"
        }
        expectSignature(scopeA, "current", payload)
    }

    /** Dieselbe `keyId` in A, B und der Installation bezeichnet drei Schlüssel (SPEC-222 Nr. 6). */
    private fun resolvesTheKeyIdPerScope(subject: AuditKeySubject) = with(subject) {
        val scopes = listOf(scopeA, scopeB, installation)
        fixtureCall { scopes.forEach { custody.introduce(it, "shared", AuditKeyAlgorithm.ED25519, start, null) } }
        fixtureCall { custody.introduce(scopeA, "only-a", AuditKeyAlgorithm.ED25519, start, null) }
        oracle(byId(scopeA).keys == setOf("shared", "only-a")) { "keys von A nennt ${byId(scopeA).keys}" }
        oracle(byId(scopeB).keys == setOf("shared")) { "keys von B nennt ${byId(scopeB).keys}" }
        oracle(byId(installation).keys == setOf("shared")) { "keys der Installation nennt ${byId(installation).keys}" }
        expectNeutralMissingKey(scopeB, "only-a")
        expectNeutralMissingKey(installation, "only-a")
        val keys = scopes.map { byId(it).getValue("shared") }
        oracle(keys.map { it.publicKey }.toSet().size == scopes.size) {
            "dieselbe keyId nennt in zwei Geltungsräumen denselben publicKey"
        }
        for ((scope, key) in scopes.zip(keys)) {
            val signature = provider.sign(scope, "shared", payload)
            oracle(verifies(key, payload, signature)) {
                "sign($scope, shared) besteht nicht gegen den Schlüssel von $scope"
            }
            for ((otherScope, other) in scopes.zip(keys).filter { it.first != scope }) {
                oracle(!verifies(other, payload, signature)) {
                    "sign($scope, shared) besteht gegen den Schlüssel von $otherScope"
                }
            }
        }
    }
}
