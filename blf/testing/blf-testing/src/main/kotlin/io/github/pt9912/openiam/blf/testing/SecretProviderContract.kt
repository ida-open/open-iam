package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import java.security.KeyPairGenerator

/** Mittel des Aufrufers hinter dem Port: Verwahrung, in die die Fälle Werte legen, und ihre Erreichbarkeit. */
interface SecretVault {
    /** Legt [value] unter [ref] in die Verwahrung; ein vorhandener Wert wird ersetzt. */
    fun put(ref: SecretRef, value: SecretValue)

    /** Macht die Verwahrung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `SecretProvider`: der Port und die Verwahrung dahinter. */
class SecretProviderSubject(val provider: SecretProvider, val vault: SecretVault) :
    ContractEnvironment by environmentOf(vault)

/** Fälle des Ports `SecretProvider` (`portId` [PORT_ID]) nach SPEC-500 (`SPV-CT`). */
object SecretProviderContract {
    const val PORT_ID = "secret"
    private val password = SecretRef("contract-scope-1", "password")
    private val otherScope = SecretRef("contract-scope-2", "password")
    private val token = SecretRef("contract-scope-1", "token")
    private val client = SecretRef("contract-scope-1", "client")
    private val key = SecretRef("contract-scope-1", "key")
    private val pair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
    private val chain = listOf(ContractCertificates.selfSigned(pair))

    private val values = mapOf(
        password to SecretValue.Password("pw-1-0f3a9c"),
        otherScope to SecretValue.Password("pw-2-71be4d"),
        token to SecretValue.BearerToken("tok-8c21d0"),
        client to SecretValue.ClientCredentials("cid-5e07aa", "csec-39b1f6"),
        key to SecretValue.KeyAndCertificateChain(pair.private, chain),
    )

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> SecretProviderSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("SPV-CT-01", ::resolvesEachReference),
        ContractCase("SPV-CT-02", ::resolvesTheChangedValue),
        ContractCase("SPV-CT-03", ::refusesWithoutLeaking),
    )

    private fun same(left: SecretValue, right: SecretValue): Boolean = when {
        left is SecretValue.Password && right is SecretValue.Password -> left.password == right.password
        left is SecretValue.BearerToken && right is SecretValue.BearerToken -> left.token == right.token
        left is SecretValue.ClientCredentials && right is SecretValue.ClientCredentials ->
            left.clientId == right.clientId && left.clientSecret == right.clientSecret
        left is SecretValue.KeyAndCertificateChain && right is SecretValue.KeyAndCertificateChain ->
            left.privateKey.encoded.contentEquals(right.privateKey.encoded) &&
                left.certificateChain.map { it.encoded.toList() } == right.certificateChain.map { it.encoded.toList() }
        else -> false
    }

    private fun SecretProviderSubject.expect(ref: SecretRef, expected: SecretValue) {
        val read = provider.resolve(ref)
        oracle(same(read, expected)) { "resolve($ref) liefert $read, erwartet $expected" }
    }

    /** Je ein Wert der vier Arten, derselbe `name` in zwei `scope`: `resolve` liefert je Referenz ihren Wert. */
    private fun resolvesEachReference(subject: SecretProviderSubject) = with(subject) {
        fixtureCall { values.forEach { (ref, value) -> vault.put(ref, value) } }
        values.forEach { (ref, value) -> expect(ref, value) }
    }

    /** Ein Wert hinter dem Port gewechselt: der nächste `resolve` liefert den neuen, auch zurück zum ersten. */
    private fun resolvesTheChangedValue(subject: SecretProviderSubject) = with(subject) {
        val first = SecretValue.Password("pw-a-1c44")
        val second = SecretValue.Password("pw-b-92e0")
        fixtureCall { vault.put(password, first) }
        expect(password, first)
        fixtureCall { vault.put(password, second) }
        expect(password, second)
        fixtureCall { vault.put(password, first) }
        expect(password, first)
    }

    /** Unbekannte Referenz, nicht erreichbare Verwahrung: eine Ausnahme ohne Wert in der Meldung, nie ein Leerwert. */
    private fun refusesWithoutLeaking(subject: SecretProviderSubject) = with(subject) {
        fixtureCall { values.forEach { (ref, value) -> vault.put(ref, value) } }
        val secrets = listOf("pw-1-0f3a9c", "pw-2-71be4d", "tok-8c21d0", "cid-5e07aa", "csec-39b1f6")
        val unknown = SecretRef("contract-scope-1", "unknown")
        refuses(runCatching { provider.resolve(unknown) }, "die unbekannte Referenz", secrets)
        val unread = SecretRef("contract-scope-3", "never-read")
        fixtureCall { vault.put(unread, SecretValue.Password("pw-3-aa6d08")) }
        duringOutage(vault::setReachable) {
            val what = "resolve bei nicht erreichbarer Verwahrung"
            val attempt = attemptWithException(what, includeErrorMessage = false) {
                provider.resolve(unread)
            }
            refuses(attempt, "die Referenz bei nicht erreichbarer Verwahrung", secrets + "pw-3-aa6d08")
        }
    }

    private fun refuses(attempt: Result<SecretValue>, what: String, secrets: List<String>) {
        val failure = attempt.exceptionOrNull()
            ?: throw ContractViolation("$what liefert ${attempt.getOrNull()} statt einer Ausnahme")
        val messages = generateSequence<Throwable>(failure) { it.cause }.mapNotNull { it.message }.toList()
        val leaked = secrets.filter { secret -> messages.any { it.contains(secret) } }
        oracle(leaked.isEmpty()) { "die Meldung zu $what trägt einen Wert: $leaked" }
    }
}
