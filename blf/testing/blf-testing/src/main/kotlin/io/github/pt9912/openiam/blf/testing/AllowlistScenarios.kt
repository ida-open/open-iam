package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.Base64

/**
 * Ein erfasstes Ereignis `ALLOWLIST_CHANGE` (SPEC-336 Nr. 3): [outcome] ist `EXECUTED` oder `REJECTED`; die übrigen
 * Felder gelten für `EXECUTED`: [actor], [objectId] (`tenantId` bzw. `installationId`), [version] des übernommenen
 * Stands und die Kennungen der hinzugefügten, entfernten und geänderten Schlüssel.
 */
data class AllowlistChange(
    val outcome: String,
    val actor: Actor,
    val objectId: String,
    val version: Long,
    val addedKeyIds: Set<String>,
    val removedKeyIds: Set<String>,
    val changedKeyIds: Set<String>,
)

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen und zu lesen: Initialisierung, Zustand eines
 * Mandanten, der übernommene Stand, die erfassten Ereignisse und ein Ausfall der Transaktion der Übernahme. Die
 * Mandanten [ContractTenants.A] und [ContractTenants.B] bestehen im Zustand `ACTIVE`; jeder andere ist unbekannt.
 */
interface AllowlistFixture {
    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch). */
    fun setReady(ready: Boolean)

    /** Setzt den Zustand des Mandanten (SPEC-301 Nr. 1). */
    fun setTenantState(tenantId: TenantId, state: TenantState)

    /** Der zuletzt übernommene Stand des Geltungsraums; vor der ersten Übernahme leer (SPEC-336 Nr. 2). */
    fun adopted(scope: TransactionScope): List<AllowlistEntry>

    /** Die Ereignisse `ALLOWLIST_CHANGE` des Geltungsraums in der Reihenfolge ihrer Erfassung. */
    fun changes(scope: TransactionScope): List<AllowlistChange>

    /** Die Transaktion der nächsten Übernahme scheitert; die folgende gelingt wieder (SPEC-087). */
    fun failNextAdoption()
}

/** Aufbau der Szenarien von `AllowlistPort`: der Driving Port und die Fixture dahinter. */
class AllowlistSubject(val port: AllowlistPort, val fixture: AllowlistFixture)

/**
 * Szenarien des Driving Ports `AllowlistPort` (SPEC-336 Nr. 1 bis Nr. 3 und Nr. 5, soweit am Port sichtbar); `portId`
 * [PORT_ID]. Die Fixture-Kennung `ALW-SC-nn` zählt die Szenarien des Abschnitts.
 */
object AllowlistScenarios {
    const val PORT_ID = "allowlist"
    private const val SEEN = "ohne die Wirkung auf die Aktivierung (SPEC-336 Nr. 4 und Nr. 5), die Kennung des " +
        "Ereignisses der Installation, INSTALLATION_CONFIGURATION_INVALID (Auslöser nicht genannt), gleichzeitige " +
        "Übergaben (Compare-and-Set) und die Eignung eines Schlüssels je Algorithmus"
    private val tenant = TransactionScope.Tenant(A)
    private val other = TransactionScope.Tenant(B)
    private val installation = TransactionScope.Installation
    private val from = Instant.parse("2030-01-01T00:00:00Z")
    private val until = Instant.parse("2031-01-01T00:00:00Z")
    private val issuerOne = Actor("contract-issuer", "signer-1")
    private val issuerTwo = Actor("contract-issuer", "signer-2")

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AllowlistSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("ALW-SC-01", SEEN, ::refusesBeforeReady),
        ContractCase("ALW-SC-02", SEEN, ::adoptsTheWholeListAndCountsVersions),
        ContractCase("ALW-SC-03", SEEN, ::doesNothingForAnEqualList),
        ContractCase("ALW-SC-04", SEEN, ::comparesEveryField),
        ContractCase("ALW-SC-05", SEEN, ::recordsTheChange),
        ContractCase("ALW-SC-06", SEEN, ::refusesAnInvalidList),
        ContractCase("ALW-SC-07", SEEN, ::acceptsWhatTheCheckLeavesOpen),
        ContractCase("ALW-SC-08", SEEN, ::refusesAnUnavailableTenant),
        ContractCase("ALW-SC-09", SEEN, ::keepsScopesApart),
        ContractCase("ALW-SC-10", SEEN, ::keepsTheStateWhenTheTransactionFails),
    )

    /** Ein Eintrag mit dem Schlüssel Nummer [seed]: 32 Bytes in Base64 mit Auffüllzeichen, kanonisch. */
    private fun entry(
        keyId: String,
        seed: Int,
        principal: Actor? = issuerOne,
        algorithm: KeyAlgorithm = KeyAlgorithm.ED25519,
        revokedAt: Instant? = null,
    ) = AllowlistEntry(keyId, algorithm, publicKey(seed), principal, from, until, revokedAt)

    private fun withKey(keyId: String, publicKey: String) = entry(keyId, 2).copy(publicKey = publicKey)

    private fun publicKey(seed: Int) = Base64.getEncoder().encodeToString(ByteArray(32) { seed.toByte() })

    /** Dieselben Bytes mit gesetzten Restbits im letzten Zeichen: dekodierbar, aber nicht der erneut kodierte Wert. */
    private fun withTrailingBits(key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val last = key.trimEnd('=').last()
        return key.replace(last.toString() + "=", alphabet[alphabet.indexOf(last) + 1].toString() + "=")
    }

    private fun AllowlistSubject.apply(scope: TransactionScope, vararg entries: AllowlistEntry, by: Actor? = null) =
        port.apply(scope, entries.toList(), by)

    private fun AllowlistSubject.keyIds(scope: TransactionScope) = fixture.adopted(scope).map { it.keyId }.toSet()

    private fun AllowlistSubject.executed(scope: TransactionScope) =
        fixture.changes(scope).filter { it.outcome == "EXECUTED" }

    private fun AllowlistSubject.rejected(scope: TransactionScope) =
        fixture.changes(scope).count { it.outcome == "REJECTED" }

    /** Vor `READY` ist jede Übergabe `NOT_INITIALIZED` und übernimmt nichts. */
    private fun refusesBeforeReady(subject: AllowlistSubject) = with(subject) {
        fixture.setReady(false)
        for (scope in listOf(tenant, installation)) {
            expectCode(ErrorCode.NOT_INITIALIZED, "apply für $scope vor READY") { apply(scope, entry("k1", 1)) }
            oracle(fixture.adopted(scope).isEmpty() && fixture.changes(scope).isEmpty()) {
                "apply vor READY übernimmt oder erfasst etwas"
            }
        }
        fixture.setReady(true)
        oracle(apply(tenant, entry("k1", 1)).changed) { "apply nach READY übernimmt nicht" }
    }

    /** Die Übergabe ist die vollständige Liste: Sie ersetzt den Stand, die nächste `version` folgt, die leere leert. */
    private fun adoptsTheWholeListAndCountsVersions(subject: AllowlistSubject) = with(subject) {
        oracle(fixture.adopted(tenant).isEmpty()) { "vor der ersten Übernahme ist der Stand nicht leer" }
        val emptyFirst = apply(tenant)
        oracle(!emptyFirst.changed) { "die leere Liste gegen den leeren Stand ändert ihn" }
        oracle(fixture.changes(tenant).isEmpty()) { "die leere Liste gegen den leeren Stand erfasst ein Ereignis" }
        val first = apply(tenant, entry("k1", 1), entry("k2", 2))
        oracle(first.changed) { "die erste Liste ändert den Stand nicht" }
        oracle(fixture.adopted(tenant).toSet() == setOf(entry("k1", 1), entry("k2", 2))) {
            "der übernommene Stand ist nicht die übergebene Liste"
        }
        val second = apply(tenant, entry("k1", 1))
        oracle(second.changed && second.version == first.version + 1) {
            "die Liste ohne k2 liefert version ${second.version} statt ${first.version + 1} oder ändert nicht"
        }
        oracle(keyIds(tenant) == setOf("k1")) { "k2 bleibt im Stand, obwohl die vollständige Liste ihn nicht nennt" }
        val third = apply(tenant)
        oracle(third.changed && third.version == second.version + 1 && fixture.adopted(tenant).isEmpty()) {
            "die leere Liste leert den Stand nicht mit der nächsten version"
        }
    }

    /** Gleicht die Liste dem Stand, auch umgeordnet: `changed` falsch, gleiche `version`, kein Ereignis. */
    private fun doesNothingForAnEqualList(subject: AllowlistSubject) = with(subject) {
        val first = apply(tenant, entry("k1", 1), entry("k2", 2))
        val events = fixture.changes(tenant).size
        for (list in listOf(listOf(entry("k1", 1), entry("k2", 2)), listOf(entry("k2", 2), entry("k1", 1)))) {
            val again = port.apply(tenant, list)
            oracle(!again.changed && again.version == first.version) {
                "eine gleiche Liste liefert changed=${again.changed}, version ${again.version} statt ${first.version}"
            }
        }
        oracle(fixture.changes(tenant).size == events) { "eine gleiche Liste erfasst ein Ereignis" }
    }

    /** Verglichen werden die Einträge je `keyId` mit allen Feldern: Jede Änderung eines Felds ändert den Stand. */
    private fun comparesEveryField(subject: AllowlistSubject) = with(subject) {
        val base = entry("k1", 1)
        val variants = mapOf(
            "validFrom" to base.copy(validFrom = from.plusSeconds(1)),
            "validUntil" to base.copy(validUntil = until.plusSeconds(1)),
            "revokedAt" to base.copy(revokedAt = from.plusSeconds(5)),
            "algorithm" to base.copy(algorithm = KeyAlgorithm.ECDSA_P256),
            "publicKey" to base.copy(publicKey = publicKey(9)),
            "principal" to base.copy(principal = issuerTwo),
            "principal entfernt" to base.copy(principal = null),
        )
        var version = apply(tenant, base).version
        for ((field, variant) in variants) {
            val state = apply(tenant, variant)
            oracle(state.changed && state.version == version + 1) { "die Änderung von $field ändert den Stand nicht" }
            version = state.version
            oracle(executed(tenant).last().changedKeyIds == setOf("k1")) { "die Änderung von $field nennt k1 nicht" }
            oracle(fixture.adopted(tenant) == listOf(variant)) { "der Stand nach der Änderung von $field weicht ab" }
            version = apply(tenant, base).version
        }
    }

    /** Das Ereignis nennt Ausgang, Urheber, Gegenstand, `version` und die drei Mengen der Schlüssel. */
    private fun recordsTheChange(subject: AllowlistSubject) = with(subject) {
        val first = apply(tenant, entry("k1", 1), entry("k2", 2), entry("k3", 3))
        val seen = executed(tenant).single()
        oracle(seen.actor == Actor("system", "allowlist")) { "ohne changedBy ist der Urheber ${seen.actor}" }
        oracle(seen.objectId == A.value && seen.version == first.version) {
            "das Ereignis nennt Gegenstand ${seen.objectId} und version ${seen.version}"
        }
        oracle(seen.addedKeyIds == setOf("k1", "k2", "k3") && seen.removedKeyIds.isEmpty()) {
            "das erste Ereignis nennt hinzugefügt ${seen.addedKeyIds}, entfernt ${seen.removedKeyIds}"
        }
        val unchecked = Actor("any-issuer", "any-person")
        val list = arrayOf(entry("k1", 1), entry("k3", 3, principal = issuerTwo), entry("k4", 4))
        val second = apply(tenant, *list, by = unchecked)
        val change = executed(tenant).last()
        oracle(change.actor == unchecked) { "mit changedBy ist der Urheber ${change.actor} statt $unchecked" }
        oracle(change.addedKeyIds == setOf("k4") && change.removedKeyIds == setOf("k2")) {
            "das Ereignis nennt hinzugefügt ${change.addedKeyIds}, entfernt ${change.removedKeyIds}"
        }
        oracle(change.changedKeyIds == setOf("k3") && change.version == second.version) {
            "das Ereignis nennt geändert ${change.changedKeyIds} (Principal von k3) oder version ${change.version}"
        }
        apply(installation, entry("i1", 5), by = unchecked)
        oracle(executed(tenant).size == 2) { "ein Ereignis der Installation steht in der Kette des Mandanten" }
        oracle(executed(installation).single().actor == unchecked) {
            "das Ereignis der Installation nennt changedBy nicht"
        }
    }

    /** Eine ungültige Liste wird nicht übernommen: `ALLOWLIST_INVALID`, `REJECTED` erfasst, der Stand gilt weiter. */
    private fun refusesAnInvalidList(subject: AllowlistSubject) = with(subject) {
        val kept = entry("keep", 1)
        for (scope in listOf(tenant, installation)) {
            val version = apply(scope, kept).version
            val invalid = mapOf(
                "doppelte keyId" to listOf(kept, entry("dup", 2), entry("dup", 3)),
                "ein Schlüssel unter zwei Principals" to listOf(entry("a", 2, issuerOne), entry("b", 2, issuerTwo)),
                "ein Schlüssel mit und ohne Principal" to listOf(entry("a", 2, issuerOne), entry("b", 2, null)),
                "Schlüssel ohne Auffüllzeichen" to listOf(kept, withKey("pad", publicKey(2).trimEnd('='))),
                "Schlüssel mit Restbits" to listOf(kept, withKey("bits", withTrailingBits(publicKey(2)))),
                "kein Base64" to listOf(kept, withKey("text", "kein base64!")),
            )
            for ((what, list) in invalid) {
                val rejected = rejected(scope)
                expectCode(ErrorCode.ALLOWLIST_INVALID, "apply für $scope mit $what") { port.apply(scope, list) }
                oracle(fixture.adopted(scope) == listOf(kept) && executed(scope).size == 1) {
                    "apply für $scope mit $what ändert den übernommenen Stand"
                }
                oracle(rejected(scope) == rejected + 1) { "apply für $scope mit $what erfasst kein REJECTED" }
            }
            val unchanged = apply(scope, kept)
            oracle(!unchanged.changed && unchanged.version == version) {
                "der Stand gilt nach der Abweisung nicht weiter"
            }
        }
    }

    /** Was die Prüfung nicht ausschließt, wird übernommen: derselbe Schlüssel mit demselben oder ohne Principal. */
    private fun acceptsWhatTheCheckLeavesOpen(subject: AllowlistSubject) = with(subject) {
        apply(tenant, entry("a", 1, issuerOne), entry("b", 1, issuerOne))
        oracle(keyIds(tenant) == setOf("a", "b")) {
            "derselbe Schlüssel unter zwei keyId mit demselben Principal wird abgewiesen"
        }
        apply(other, entry("a", 2, null), entry("b", 2, null))
        oracle(keyIds(other) == setOf("a", "b")) {
            "derselbe Schlüssel unter zwei keyId ohne Principal wird abgewiesen"
        }
        apply(installation, entry("a", 1, issuerTwo), entry("b", 3, issuerOne), entry("c", 3, issuerOne))
        oracle(keyIds(installation) == setOf("a", "b", "c")) {
            "derselbe Schlüssel mit einem anderen Principal in einem anderen Geltungsraum wird abgewiesen"
        }
        oracle(executed(tenant).size == 1 && rejected(tenant) == 0) { "die gültigen Listen erfassen ein REJECTED" }
    }

    /** Unbekannt oder gelöscht ist `TENANT_UNKNOWN`, gesperrt oder zur Löschung vorgemerkt `TENANT_SUSPENDED`. */
    private fun refusesAnUnavailableTenant(subject: AllowlistSubject) = with(subject) {
        val unknown = TransactionScope.Tenant(TenantId("contract-unknown"))
        expectCode(ErrorCode.TENANT_UNKNOWN, "apply für einen unbekannten Mandanten") { apply(unknown, entry("k1", 1)) }
        val states = mapOf(
            TenantState.SUSPENDED to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETION_PENDING to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETED to ErrorCode.TENANT_UNKNOWN,
        )
        for ((state, code) in states) {
            fixture.setTenantState(A, state)
            expectCode(code, "apply für einen Mandanten im Zustand $state") { apply(tenant, entry("k1", 1)) }
            oracle(fixture.adopted(tenant).isEmpty() && fixture.changes(tenant).isEmpty()) {
                "apply für einen Mandanten im Zustand $state übernimmt oder erfasst etwas"
            }
        }
        fixture.setTenantState(A, TenantState.ACTIVE)
        oracle(apply(tenant, entry("k1", 1)).changed) { "apply im wieder aktiven Mandanten übernimmt nicht" }
    }

    /** Jeder Mandant und die Installation führen ihren eigenen Stand mit eigener `version`. */
    private fun keepsScopesApart(subject: AllowlistSubject) = with(subject) {
        val inTenant = apply(tenant, entry("k1", 1))
        oracle(fixture.adopted(other).isEmpty() && fixture.adopted(installation).isEmpty()) {
            "die Übernahme für A erscheint in B oder in der Installation"
        }
        val inOther = apply(other, entry("k1", 2))
        oracle(inOther.changed && inOther.version == inTenant.version) {
            "die erste Übernahme für B hat nicht die erste version von A (${inOther.version})"
        }
        apply(installation, entry("k9", 9))
        oracle(fixture.adopted(tenant) == listOf(entry("k1", 1)) && fixture.adopted(other) == listOf(entry("k1", 2))) {
            "ein Stand wird durch die Übernahme eines anderen Geltungsraums berührt"
        }
        oracle(executed(tenant).size == 1 && executed(other).size == 1 && executed(installation).size == 1) {
            "ein Ereignis steht in der Kette eines anderen Geltungsraums"
        }
    }

    /** Scheitert die Transaktion, bleibt der Stand, die Übergabe meldet den Fehler, und die nächste gelingt. */
    private fun keepsTheStateWhenTheTransactionFails(subject: AllowlistSubject) = with(subject) {
        fixture.failNextAdoption()
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "apply mit scheiternder Transaktion") {
            apply(tenant, entry("k1", 1))
        }
        oracle(fixture.adopted(tenant).isEmpty() && fixture.changes(tenant).isEmpty()) {
            "die gescheiterte Übernahme hinterlässt Stand oder Ereignis"
        }
        val first = apply(tenant, entry("k1", 1))
        fixture.failNextAdoption()
        val failure = runCatching { apply(tenant, entry("k1", 1), entry("k2", 2)) }.exceptionOrNull()
        oracle(failure is BlfException) { "apply mit scheiternder Transaktion endet mit $failure statt BlfException" }
        oracle(fixture.adopted(tenant) == listOf(entry("k1", 1)) && executed(tenant).size == 1) {
            "die gescheiterte Übernahme ändert den bestehenden Stand"
        }
        val next = apply(tenant, entry("k1", 1), entry("k2", 2))
        oracle(next.changed && next.version == first.version + 1) {
            "die Übernahme nach dem Fehler liefert version ${next.version} statt ${first.version + 1}"
        }
    }
}
