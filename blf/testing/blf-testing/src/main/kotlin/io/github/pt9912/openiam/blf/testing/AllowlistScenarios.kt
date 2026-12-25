package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.time.Instant
import java.util.Base64

/**
 * Ein erfasstes Ereignis `ALLOWLIST_CHANGE` (SPEC-336 Nr. 1 und Nr. 3): [outcome] ist `EXECUTED` oder `REJECTED`. Für
 * beide Ausgänge ist [actor] `changedBy`, wenn es einen handelnden Principal nennt, sonst `system/allowlist`, und
 * [objectId] `tenantId` bzw. `installationId`.
 * Bei `EXECUTED` ist [version] die des übernommenen Stands, und die drei Mengen nennen die Kennungen der hinzugefügten,
 * entfernten und geänderten Schlüssel; bei `REJECTED` ist [version] die des weiter geltenden Stands, vor der ersten
 * Übernahme 0, und die drei Mengen sind leer.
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
 * Der frische Aufbau hat eine gültige `INSTALLATION_ID`.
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

/** Optionaler Aufbau für den Installations-Scope im Zustand `READY` (SPEC-336 Nr. 1). */
interface AllowlistInstallationFixture : AllowlistFixture {
    /** Legt den Wert von `INSTALLATION_ID` für den nächsten Aufruf fest; `null` bedeutet fehlend. */
    fun setInstallationId(installationId: String?)
}

/** Aufbau der Szenarien von `AllowlistPort`: der Driving Port und die Fixture dahinter. */
class AllowlistSubject(val port: AllowlistPort, val fixture: AllowlistFixture)

/**
 * Szenarien des Driving Ports `AllowlistPort` (SPEC-336 Nr. 1 bis Nr. 3 und Nr. 5, soweit am Port sichtbar); `portId`
 * [PORT_ID]. Die Fixture-Kennung `ALW-SC-nn` zählt die Szenarien des Abschnitts.
 */
object AllowlistScenarios {
    const val PORT_ID = "allowlist"
    private const val SEEN = "ohne die Wirkung auf die Aktivierung (SPEC-336 Nr. 4 und Nr. 5) und " +
        "gleichzeitige Übergaben (Compare-and-Set); Fälle zur Umsetzung in blf-catalog: UebernommeneAllowlistTest, " +
        "TenantAllowlistOrderTest und TenantAllowlistInstallationPostgresTest; Aktivierung in der Installation: slice-712"
    private const val INSTALLATION_ID = "contract-installation"
    private val keySeeds = listOf(1, 2, 3, 4, 5, 9)
    private val ed25519Keys by lazy { keySeeds.associateWith { encode(newEd25519Key()) } }
    private val p256Key by lazy { encode(newEcKey("secp256r1")) }
    private val p384Key by lazy { encode(newEcKey("secp384r1")) }
    private val tenant = TransactionScope.Tenant(A)
    private val other = TransactionScope.Tenant(B)
    private val installation = TransactionScope.Installation
    private val from = Instant.parse("2030-01-01T00:00:00Z")
    private val until = Instant.parse("2031-01-01T00:00:00Z")
    private val issuerOne = Actor("contract-issuer", "signer-1")
    private val issuerTwo = Actor("contract-issuer", "signer-2")
    private val systemActor = Actor("system", "allowlist")
    private val systemContext = Actor("system", "provisioning-worker")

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
        ContractCase("ALW-SC-09", ::installationCoverage, ::keepsScopesApart),
        ContractCase("ALW-SC-10", SEEN, ::keepsTheStateWhenTheTransactionFails),
    )

    private fun installationCoverage(subject: AllowlistSubject): String =
        if (subject.fixture is AllowlistInstallationFixture) SEEN
        else "$SEEN; ohne fehlende oder ungültige INSTALLATION_ID und den Gegenstand des Installationsereignisses, " +
            "bis der Aufbau AllowlistInstallationFixture anbietet"

    /** Ein Eintrag mit dem Ed25519-Schlüssel für die Fixture-Rolle [seed] als Base64-kodiertem DER-SPKI. */
    private fun entry(
        keyId: String,
        seed: Int,
        principal: Actor? = issuerOne,
    ) = AllowlistEntry(keyId, KeyAlgorithm.ED25519, publicKey(seed), principal, from, until)

    private fun withKey(keyId: String, publicKey: String) = entry(keyId, 2).copy(publicKey = publicKey)

    private fun publicKey(seed: Int) = ed25519Keys.getValue(seed)

    private fun encode(key: ByteArray) = Base64.getEncoder().encodeToString(key)

    private fun newEd25519Key() = KeyPairGenerator.getInstance("Ed25519").generateKeyPair().public.encoded

    private fun newEcKey(curve: String) = KeyPairGenerator.getInstance("EC").run {
        initialize(ECGenParameterSpec(curve))
        generateKeyPair().public.encoded
    }

    private fun p256Entry(keyId: String) = entry(keyId, 2).copy(
        algorithm = KeyAlgorithm.ECDSA_P256,
        publicKey = p256Key,
    )

    /** Dieselben Bytes mit gesetzten Restbits im letzten Zeichen: dekodierbar, aber nicht der erneut kodierte Wert. */
    private fun withTrailingBits(key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val last = key.trimEnd('=').last()
        return key.dropLast(2) + alphabet[alphabet.indexOf(last) + 1] + "="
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
        oracle(!emptyFirst.changed && emptyFirst.version == 0L) {
            "der ungespeicherte Anfangsstand liefert changed=${emptyFirst.changed}, version ${emptyFirst.version}"
        }
        oracle(fixture.changes(tenant).isEmpty()) { "die leere Liste gegen den leeren Stand erfasst ein Ereignis" }
        val first = apply(tenant, entry("k1", 1), entry("k2", 2))
        oracle(first.changed && first.version == 1L) {
            "die erste Übernahme liefert changed=${first.changed}, version ${first.version}"
        }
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
        val events = fixture.changes(tenant).toList()
        val repeated = apply(tenant)
        oracle(!repeated.changed && repeated.version == third.version && fixture.changes(tenant) == events) {
            "wiederholt leer ändert den Stand, seine Version oder die Ereignisse"
        }
    }

    /** Gleicht die Liste dem Stand, auch umgeordnet: `changed` falsch, gleiche `version`, kein Ereignis. */
    private fun doesNothingForAnEqualList(subject: AllowlistSubject) = with(subject) {
        val first = apply(tenant, entry("k1", 1), entry("k2", 2))
        val events = fixture.changes(tenant).toList().size
        for (list in listOf(listOf(entry("k1", 1), entry("k2", 2)), listOf(entry("k2", 2), entry("k1", 1)))) {
            val again = port.apply(tenant, list)
            oracle(!again.changed && again.version == first.version) {
                "eine gleiche Liste liefert changed=${again.changed}, version ${again.version}"
            }
        }
        oracle(fixture.changes(tenant).size == events) { "eine gleiche Liste erfasst ein Ereignis" }
    }

    /** Vergleich je `keyId` mit allen Feldern; mit dem Algorithmus wechselt auch der passende SPKI. */
    private fun comparesEveryField(subject: AllowlistSubject) = with(subject) {
        val base = entry("k1", 1)
        val variants = mapOf(
            "validFrom" to base.copy(validFrom = from.plusSeconds(1)),
            "validUntil" to base.copy(validUntil = until.plusSeconds(1)),
            "revokedAt" to base.copy(revokedAt = from.plusSeconds(5)),
            "algorithm und SPKI" to base.copy(algorithm = KeyAlgorithm.ECDSA_P256, publicKey = p256Key),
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
        for ((scope, seed) in mapOf(tenant to 2, installation to 9)) {
            val stand = fixture.adopted(scope)
            val adopted = port.apply(scope, stand + entry("k5", seed), systemContext)
            oracle(adopted.changed && "k5" in keyIds(scope)) { "changedBy $systemContext verhindert die Übernahme" }
            oracle(executed(scope).last().actor == systemActor) {
                "die Übernahme für $scope mit changedBy $systemContext nennt ${executed(scope).last().actor}"
            }
        }
    }

    /**
     * Eine ungültige Liste wird nicht übernommen: `ALLOWLIST_INVALID`, `REJECTED` erfasst, der Stand gilt weiter. Das
     * Ereignis nennt `changedBy`, wenn es einen handelnden Principal nennt, sonst `system/allowlist`, den Gegenstand —
     * die `tenantId`, in der Installation denselben wie die Übernahme —, die `version` des weiter geltenden Stands (vor
     * der ersten Übernahme 0) und keine Schlüssel.
     */
    private fun refusesAnInvalidList(subject: AllowlistSubject) = with(subject) {
        val kept = entry("keep", 1)
        val unchecked = Actor("any-issuer", "any-person")
        for (scope in listOf(tenant, installation)) {
            val duplicate = invalidLists(kept).getValue("doppelte keyId")
            rejects(scope, "doppelter keyId vor der ersten Übernahme", duplicate, null, 0)
            rejects(scope, "doppelter keyId und changedBy vor der ersten Übernahme", duplicate, unchecked, 0)
            val version = apply(scope, kept).version
            for ((what, list) in invalidLists(kept)) rejects(scope, what, list, null, version)
            rejects(scope, "doppelter keyId und changedBy", duplicate, unchecked, version)
            rejects(scope, "doppelter keyId und changedBy system", duplicate, systemContext, version, systemActor)
            val unchanged = apply(scope, kept)
            oracle(!unchanged.changed && unchanged.version == version) {
                "der Stand gilt nach der Abweisung nicht weiter"
            }
            val ids = fixture.changes(scope).map { it.objectId }.toSet()
            oracle(ids == setOf(executed(scope).single().objectId)) {
                "die Abweisungen für $scope nennen den Gegenstand $ids statt den der Übernahme"
            }
        }
    }

    private fun AllowlistSubject.rejects(
        scope: TransactionScope,
        what: String,
        list: List<AllowlistEntry>,
        by: Actor?,
        version: Long,
        actor: Actor = by ?: systemActor,
    ) {
        val adopted = fixture.adopted(scope)
        val executed = executed(scope).size
        val rejected = rejected(scope)
        expectCode(ErrorCode.ALLOWLIST_INVALID, "apply für $scope mit $what") { port.apply(scope, list, by) }
        oracle(fixture.adopted(scope) == adopted && executed(scope).size == executed) {
            "apply für $scope mit $what ändert den übernommenen Stand"
        }
        oracle(rejected(scope) == rejected + 1) { "apply für $scope mit $what erfasst kein REJECTED" }
        val seen = fixture.changes(scope).last()
        oracle(seen.actor == actor) {
            "die Abweisung für $scope mit $what nennt den Urheber ${seen.actor} statt $actor"
        }
        if (scope is TransactionScope.Tenant) {
            oracle(seen.objectId == scope.tenantId.value) {
                "die Abweisung für $scope mit $what nennt den Gegenstand ${seen.objectId} statt ${scope.tenantId.value}"
            }
        }
        oracle(seen.version == version) {
            "die Abweisung für $scope mit $what nennt version ${seen.version} statt $version des geltenden Stands"
        }
        oracle(seen.addedKeyIds.isEmpty() && seen.removedKeyIds.isEmpty() && seen.changedKeyIds.isEmpty()) {
            "die Abweisung für $scope mit $what nennt Schlüssel"
        }
    }

    private fun invalidLists(kept: AllowlistEntry) = mapOf(
        "doppelte keyId" to listOf(kept, entry("dup", 2), entry("dup", 3)),
        "Nichtzeichen in keyId" to listOf(kept, entry("key-\uFFFF", 2)),
        "Nichtzeichen in principal" to listOf(kept, entry("person", 2, Actor("contract-issuer", "signer-\uFFFF"))),
        "ein Schlüssel unter zwei Principals" to listOf(entry("a", 2, issuerOne), entry("b", 2, issuerTwo)),
        "ein Schlüssel mit und ohne Principal" to listOf(entry("a", 2, issuerOne), entry("b", 2, null)),
        "Schlüssel ohne Auffüllzeichen" to listOf(kept, withKey("pad", publicKey(2).trimEnd('='))),
        "Schlüssel mit Restbits" to listOf(kept, withKey("bits", withTrailingBits(publicKey(2)))),
        "kein Base64" to listOf(kept, withKey("text", "kein base64!")),
        "Base64 aus rohen Schlüsselbytes" to listOf(kept, withKey("raw", encode(ByteArray(32) { 2 }))),
        "SPKI mit angehängtem Byte" to listOf(
            kept, withKey("tail", encode(Base64.getDecoder().decode(publicKey(2)) + byteArrayOf(0))),
        ),
        "Ed25519 als P-256" to listOf(kept, p256Entry("ed-as-ec").copy(publicKey = publicKey(2))),
        "P-256 als Ed25519" to listOf(kept, withKey("ec-as-ed", p256Key)),
        "P-384 als P-256" to listOf(kept, p256Entry("p384").copy(publicKey = p384Key)),
    )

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
        val installKeys = listOf(
            entry("a", 1, issuerTwo), entry("b", 3, issuerOne), entry("c", 3, issuerOne), p256Entry("d"),
        )
        port.apply(installation, installKeys)
        oracle(fixture.adopted(installation).toSet() == installKeys.toSet()) {
            "die Installation übernimmt die Ed25519- und P-256-Schlüssel nicht vollständig"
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
        for (scope in listOf(tenant, other)) {
            val empty = apply(scope)
            oracle(!empty.changed && empty.version == 0L && fixture.changes(scope).isEmpty()) {
                "der Anfangsstand von $scope ist nicht leer mit Version 0"
            }
            val first = apply(scope, entry("k1", if (scope == tenant) 1 else 2))
            oracle(first.changed && first.version == 1L) { "die erste Übernahme für $scope hat nicht Version 1" }
            oracle(fixture.adopted(installation).isEmpty()) { "die Übernahme für $scope erscheint in der Installation" }
        }
        firstInstallationAdoption()
        oracle(fixture.adopted(tenant) == listOf(entry("k1", 1)) && fixture.adopted(other) == listOf(entry("k1", 2))) {
            "ein Stand wird durch die Übernahme eines anderen Geltungsraums berührt"
        }
        oracle(executed(tenant).size == 1 && executed(other).size == 1 && executed(installation).size == 1) {
            "ein Ereignis steht in der Kette eines anderen Geltungsraums"
        }
    }

    private fun AllowlistSubject.firstInstallationAdoption() {
        val configuration = fixture as? AllowlistInstallationFixture
        val valid = entry("k9", 9)
        val invalid = valid.copy(publicKey = "kein base64!")
        if (configuration != null) {
            for (id in listOf(null, "bad/id")) {
                configuration.setInstallationId(id)
                for (list in listOf(valid, invalid)) {
                    expectCode(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, "apply für Installation mit Kennung $id") {
                        apply(installation, list)
                    }
                }
                oracle(fixture.adopted(installation).isEmpty() && fixture.changes(installation).isEmpty()) {
                    "die ungültige Installationskennung hinterlässt Stand oder Ereignis"
                }
            }
            configuration.setInstallationId(INSTALLATION_ID)
        }
        val empty = apply(installation)
        oracle(!empty.changed && empty.version == 0L && fixture.changes(installation).isEmpty()) {
            "der Installations-Anfangsstand ist nicht leer mit Version 0"
        }
        val first = apply(installation, valid)
        oracle(first.changed && first.version == 1L && fixture.adopted(installation) == listOf(valid)) {
            "die Installation übernimmt ihren ersten Stand nicht mit Version 1"
        }
        if (configuration != null) {
            oracle(executed(installation).single().objectId == INSTALLATION_ID) {
                "das Ereignis nennt die konfigurierte Kennung der Installation nicht"
            }
            expectCode(ErrorCode.ALLOWLIST_INVALID, "ungültige Liste bei gültiger Installationskennung") {
                apply(installation, invalid)
            }
        }
    }

    /** Scheitert die Transaktion, bleibt der Stand, die Übergabe meldet den Fehler, und die nächste gelingt. */
    private fun keepsTheStateWhenTheTransactionFails(subject: AllowlistSubject) = with(subject) {
        fixture.failNextAdoption()
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "Erstübernahme mit scheiternder Transaktion") {
            apply(tenant, entry("k1", 1))
        }
        oracle(fixture.adopted(tenant).isEmpty() && fixture.changes(tenant).isEmpty()) {
            "die gescheiterte Übernahme hinterlässt Stand oder Ereignis"
        }
        val first = apply(tenant, entry("k1", 1))
        oracle(first.changed && first.version == 1L) { "ein fehlgeschlagener Erstlauf verbraucht eine Version" }
        val events = fixture.changes(tenant).toList()
        fixture.failNextAdoption()
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "Änderung mit scheiternder Transaktion") {
            apply(tenant, entry("k1", 1), entry("k2", 2))
        }
        oracle(fixture.adopted(tenant) == listOf(entry("k1", 1)) && fixture.changes(tenant) == events) {
            "die gescheiterte Übernahme ändert den bestehenden Stand"
        }
        val retried = listOf(entry("k1", 1), entry("k2", 2))
        val next = port.apply(tenant, retried)
        oracle(next.changed && next.version == first.version + 1) {
            "die Übernahme nach dem Fehler liefert version ${next.version} statt ${first.version + 1}"
        }
        oracle(fixture.adopted(tenant).sortedBy { it.keyId } == retried) {
            "die erfolgreiche Wiederholung übernimmt die beantragte Liste nicht"
        }
        val commits = executed(tenant)
        oracle(commits.size == 2 && commits.last().version == next.version) {
            "die beiden erfolgreichen Schreibgänge schreiben je ein Ereignis mit der übernommenen Version"
        }
        val change = commits.last()
        oracle(change.addedKeyIds == setOf("k2") && change.removedKeyIds.isEmpty() && change.changedKeyIds.isEmpty()) {
            "das Ereignis der erfolgreichen Wiederholung nennt die hinzugefügte Schlüsselkennung nicht eindeutig"
        }
    }
}
