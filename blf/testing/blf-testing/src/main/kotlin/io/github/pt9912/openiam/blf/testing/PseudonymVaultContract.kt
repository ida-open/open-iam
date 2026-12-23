package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Aufbau der Fälle von `PseudonymVault`: die `UnitOfWork` und der Tresor. Den Zustand stellt jeder Fall über die
 * Operationen des Ports her und liest ihn über `get` und `find`; der Aufrufer legt die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] an.
 * [timing] gilt für die gleichzeitigen Transaktionen von `VLT-CT-07`.
 */
class PseudonymVaultSubject(
    val unitOfWork: UnitOfWork,
    val vault: PseudonymVault,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `PseudonymVault` (`portId` [PORT_ID]) nach SPEC-500 und SPEC-304 Nr. 1. */
object PseudonymVaultContract {
    const val PORT_ID = "pseudonym-vault"
    private const val ERASE_ALL = 10

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PseudonymVaultSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("VLT-CT-01", ::readsWhatWasInserted),
        ContractCase("VLT-CT-02", ::rejectsADuplicate),
        ContractCase("VLT-CT-03", ::removesTheEntryAtRefCountZero),
        ContractCase("VLT-CT-04", ::resealReplacesSealAndLookups),
        ContractCase("VLT-CT-05", ::abortAndEraseTenant),
        ContractCase("VLT-CT-06", ::unknownEntriesAndTheLimitOfErase),
        ContractCase("VLT-CT-07") { subject -> PseudonymVaultBinding(subject).check() },
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-02", ::lookupStaysInTheTenant),
        ContractCase("ISO-03", ::changesStayInTheTenant),
        ContractCase("ISO-04", ::keysAreUniquePerTenant),
        ContractCase("ISO-06", ::entriesOfOneTenantAreNotFindableInTheOther),
    )

    /** Siegelung und Suchschlüssel, die keine Meldung einer Ausnahme nennt (SPEC-236 Nr. 8). */
    private const val SECRET_SEAL = "geheime-siegelung"
    private const val SECRET_MAC = "geheimer-suchschluessel"

    private fun context(tenantId: TenantId, attribute: String = "attr-1") =
        AttributeContext(tenantId, "contract-type", attribute)

    private fun entry(
        tenantId: TenantId,
        token: String,
        mac: String,
        attribute: String = "attr-1",
        sealed: String = "sealed-$token",
        refCount: Long = 1,
    ) = VaultEntry(
        context(tenantId, attribute), token, listOf(VaultLookup("k1", bytes(mac))), "vk-1", bytes(sealed), refCount,
    )

    internal fun same(left: VaultEntry?, right: VaultEntry?): Boolean = when {
        left == null || right == null -> left == null && right == null
        else -> left.context == right.context && left.token == right.token && left.sealKeyId == right.sealKeyId &&
            left.refCount == right.refCount && left.sealed.contentEquals(right.sealed) &&
            left.lookups.size == right.lookups.size &&
            left.lookups.zip(right.lookups).all { (a, b) -> a.keyId == b.keyId && a.mac.contentEquals(b.mac) }
    }

    private fun PseudonymVaultSubject.insert(tenantId: TenantId, vararg entries: VaultEntry) =
        unitOfWork.inTenant(tenantId) { tx -> entries.forEach { vault.insert(tx, tenantId, it) } }

    private fun PseudonymVaultSubject.get(tenantId: TenantId, context: AttributeContext, token: String) =
        unitOfWork.read(tenantId) { tx -> vault.get(tx, tenantId, context, token) }

    private fun PseudonymVaultSubject.find(tenantId: TenantId, context: AttributeContext, keyId: String, mac: String) =
        unitOfWork.read(tenantId) { tx -> vault.find(tx, tenantId, context, keyId, bytes(mac)) }

    /** Wie [get], für einen Aufruf ohne Eintrag: Das Ergebnis ist `null`; eine Ausnahme bricht den Fall. */
    private fun PseudonymVaultSubject.expectNone(
        what: String,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
    ) =
        oracle(get(tenantId, context, token) == null) { "$what liefert einen Eintrag statt null" }

    private fun PseudonymVaultSubject.expectEntry(what: String, expected: VaultEntry, actual: VaultEntry?) =
        oracle(same(expected, actual)) { "$what liefert nicht den eingefügten Eintrag ${expected.token}" }

    /**
     * Der Aufruf in eigener Transaktion endet mit `StoreViolation` `UNIQUENESS_VIOLATED`, `typeId` und `attributeId`
     * des Kontexts [context] (SPEC-236 Nr. 8 c)); ein Erfolg oder eine andere Ausnahme ist eine Verletzung.
     */
    private fun PseudonymVaultSubject.expectUniqueness(
        what: String,
        tenantId: TenantId,
        context: AttributeContext,
        work: (PseudonymVault, Transaction) -> Unit,
    ) {
        checkUniqueness(what, context, runCatching { unitOfWork.inTenant(tenantId) { tx -> work(vault, tx) } })
    }

    /** Wie [expectUniqueness], für den Ausgang [outcome] eines Aufrufs. */
    private fun checkUniqueness(what: String, context: AttributeContext, outcome: Result<Unit>) {
        val failure = outcome.exceptionOrNull()
        val found = failure?.let { it::class.java.simpleName } ?: "kein Fehler"
        val violation = failure as? StoreViolation ?: throw ContractViolation("$what: $found statt StoreViolation")
        oracle(violation.code == StoreViolationCode.UNIQUENESS_VIOLATED) { "$what: Code ${violation.code}" }
        oracle(violation.typeId == context.typeId && violation.attributeId == context.attributeId) {
            "$what: typeId ${violation.typeId} und attributeId ${violation.attributeId} nennen nicht den Kontext"
        }
    }

    /** `insert`, dann `get` nach `(context, token)` und `find` nach `(context, keyId, mac)`: derselbe Eintrag. */
    private fun readsWhatWasInserted(subject: PseudonymVaultSubject) = with(subject) {
        val inserted = VaultEntry(
            context(A), "t1", listOf(VaultLookup("k1", bytes("m1")), VaultLookup("k2", bytes("m2"))),
            "vk-1", bytes("siegel"), 1,
        )
        insert(A, inserted)
        expectEntry("get", inserted, get(A, context(A), "t1"))
        expectEntry("find k1", inserted, unitOfWork.read(A) { tx -> vault.find(tx, A, context(A), "k1", bytes("m1")) })
        expectEntry("find k2", inserted, unitOfWork.read(A) { tx -> vault.find(tx, A, context(A), "k2", bytes("m2")) })
        oracle(find(A, context(A), "k1", "m2") == null) {
            "find mit dem MAC eines anderen Schlüssels liefert einen Eintrag"
        }
        oracle(find(A, context(A), "k1", "unbekannt") == null) { "find mit unbekanntem MAC liefert einen Eintrag" }
        oracle(get(A, context(A), "t2") == null) { "get eines unbekannten Tokens liefert einen Eintrag" }
        oracle(get(A, context(A, "attr-2"), "t1") == null) { "get unter einem anderen Kontext liefert den Eintrag" }
    }

    /**
     * In einer Transaktion ein zweiter Eintrag mit gleichem `(context, token)`, einer mit gleichem Suchschlüssel und
     * `reseal` eines anderen Eintrags auf den Suchschlüssel des ersten: je `StoreViolation` `UNIQUENESS_VIOLATED` mit
     * dem Kontext. Nach jeder Verletzung gelingt in derselben Transaktion ein `insert` mit neuem Token und neuem
     * Suchschlüssel, und der Commit gelingt (SPEC-441 Nr. 2 a)). Danach sind der erste und der andere Eintrag
     * unverändert, der abgewiesene fehlt, und `get` liefert jeden folgenden Eintrag. Dasselbe Token in einem anderen
     * Kontext wird angenommen und dort ein zweites Mal abgewiesen.
     */
    private fun rejectsADuplicate(subject: PseudonymVaultSubject) = with(subject) {
        val first = entry(A, "t1", "m1")
        val other = entry(A, "t3", "m3")
        insert(A, first, other)
        val violations = listOf<Pair<String, (Transaction) -> Unit>>(
            "insert mit gleichem Token" to { tx -> vault.insert(tx, A, entry(A, "t1", "m2", sealed = "zweiter")) },
            "insert mit gleichem Suchschlüssel" to { tx -> vault.insert(tx, A, entry(A, "t2", "m1")) },
            "reseal auf den Suchschlüssel des ersten" to { tx ->
                vault.reseal(tx, A, context(A), "t3", "vk-2", bytes("neu"), listOf(VaultLookup("k1", bytes("m1"))))
            },
        )
        val followers = listOf(entry(A, "n1", "f1"), entry(A, "n2", "f2"), entry(A, "n3", "f3"))
        val committed = runCatching {
            unitOfWork.inTenant(A) { tx ->
                violations.zip(followers).forEach { (violation, follower) ->
                    val (what, work) = violation
                    checkUniqueness(what, context(A), runCatching { work(tx) })
                    val inserted = runCatching { vault.insert(tx, A, follower) }.exceptionOrNull()
                    oracle(inserted == null) {
                        "insert nach $what in derselben Transaktion: ${inserted?.let { it::class.java.simpleName }}"
                    }
                }
            }
        }.exceptionOrNull()
        if (committed is ContractViolation || committed is ContractError) throw committed
        oracle(committed == null) {
            "der Commit nach den Verletzungen des Tresors endet mit ${committed?.let { it::class.java.simpleName }}"
        }
        expectEntry("get des ersten nach den Abweisungen", first, get(A, context(A), "t1"))
        expectEntry("find des ersten nach den Abweisungen", first, find(A, context(A), "k1", "m1"))
        expectEntry("get des anderen nach dem abgewiesenen reseal", other, get(A, context(A), "t3"))
        expectEntry("find des anderen nach dem abgewiesenen reseal", other, find(A, context(A), "k1", "m3"))
        oracle(get(A, context(A), "t2") == null) { "der abgewiesene Eintrag t2 ist sichtbar" }
        followers.forEach { expectEntry("get nach dem Commit", it, get(A, it.context, it.token)) }
        insert(A, entry(A, "t1", "m1", attribute = "attr-2"))
        oracle(get(A, context(A, "attr-2"), "t1") != null) { "dasselbe Token in einem anderen Kontext wird abgewiesen" }
        expectUniqueness("insert mit gleichem Token im Kontext attr-2", A, context(A, "attr-2")) { v, tx ->
            v.insert(tx, A, entry(A, "t1", "m9", attribute = "attr-2"))
        }
    }

    /** `addRef`, dann `release` bis `refCount` 0: der Eintrag ist entfernt, vorher vorhanden. */
    private fun removesTheEntryAtRefCountZero(subject: PseudonymVaultSubject) = with(subject) {
        insert(A, entry(A, "t1", "m1"))
        fun refCount() = get(A, context(A), "t1")?.refCount
        unitOfWork.inTenant(A) { tx -> vault.addRef(tx, A, context(A), "t1") }
        oracle(refCount() == 2L) { "refCount nach addRef ist ${refCount()}, erwartet 2" }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, context(A), "t1") }
        oracle(refCount() == 1L) { "refCount nach dem ersten release ist ${refCount()}, erwartet 1" }
        oracle(find(A, context(A), "k1", "m1") != null) { "der Eintrag mit refCount 1 ist nicht auffindbar" }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, context(A), "t1") }
        oracle(get(A, context(A), "t1") == null) { "der Eintrag mit refCount 0 ist über get sichtbar" }
        oracle(find(A, context(A), "k1", "m1") == null) { "der Eintrag mit refCount 0 ist über find sichtbar" }
    }

    /** `reseal` mit neuer Siegelung und neuen Suchschlüsseln: `find` allein unter den neuen. */
    private fun resealReplacesSealAndLookups(subject: PseudonymVaultSubject) = with(subject) {
        insert(A, entry(A, "t1", "m1", refCount = 2))
        val resealed = VaultEntry(context(A), "t1", listOf(VaultLookup("k2", bytes("m2"))), "vk-2", bytes("neu"), 2)
        unitOfWork.inTenant(A) { tx ->
            vault.reseal(tx, A, context(A), "t1", "vk-2", bytes("neu"), listOf(VaultLookup("k2", bytes("m2"))))
        }
        expectEntry("get nach reseal", resealed, get(A, context(A), "t1"))
        expectEntry("find unter dem neuen Suchschlüssel", resealed, find(A, context(A), "k2", "m2"))
        oracle(find(A, context(A), "k1", "m1") == null) { "find unter dem alten Suchschlüssel liefert den Eintrag" }
        keepsAnOwnLookup()
    }

    /** `reseal` mit einem behaltenen eigenen und einem neuen Suchschlüssel: `find` unter beiden (SPEC-241 Nr. 2 b)). */
    private fun PseudonymVaultSubject.keepsAnOwnLookup() {
        val kept = VaultLookup("k2", bytes("m2"))
        val added = VaultLookup("k3", bytes("m3"))
        unitOfWork.inTenant(A) { tx ->
            vault.reseal(tx, A, context(A), "t1", "vk-3", bytes("dritte"), listOf(kept, added))
        }
        val resealed = VaultEntry(context(A), "t1", listOf(kept, added), "vk-3", bytes("dritte"), 2)
        expectEntry("get nach reseal mit behaltenem Suchschlüssel", resealed, get(A, context(A), "t1"))
        expectEntry("find unter dem behaltenen Suchschlüssel", resealed, find(A, context(A), "k2", "m2"))
        expectEntry("find unter dem hinzugekommenen Suchschlüssel", resealed, find(A, context(A), "k3", "m3"))
    }

    /**
     * Abbruch der Transaktion des Aufrufers nach `insert`: kein Eintrag; `eraseTenant` von A: A leer, B unverändert.
     */
    private fun abortAndEraseTenant(subject: PseudonymVaultSubject) = with(subject) {
        val aborted = entry(A, "t-abort", "m-abort")
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx -> vault.insert(tx, A, aborted) }
        oracle(get(A, context(A), "t-abort") == null) {
            "ein Eintrag der abgebrochenen Transaktion ist über get sichtbar"
        }
        oracle(find(A, context(A), "k1", "m-abort") == null) {
            "ein Eintrag der abgebrochenen Transaktion ist über find sichtbar"
        }
        val inB = entry(B, "t1", "m1")
        insert(A, entry(A, "t1", "m1"), entry(A, "t2", "m2", attribute = "attr-2"))
        insert(B, inB)
        val erased = unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> vault.eraseTenant(tx, A, ERASE_ALL) }
        oracle(erased == 2) { "eraseTenant nannte $erased entfernte Einträge von A, erwartet 2" }
        oracle(get(A, context(A), "t1") == null && get(A, context(A, "attr-2"), "t2") == null) {
            "eraseTenant lässt Einträge von A"
        }
        oracle(find(A, context(A), "k1", "m1") == null) { "eraseTenant lässt einen Suchschlüssel von A" }
        expectEntry("get in B nach eraseTenant von A", inB, get(B, context(B), "t1"))
        expectEntry("find in B nach eraseTenant von A", inB, find(B, context(B), "k1", "m1"))
    }

    /**
     * Unbekannter Eintrag: `find` und `get` liefern `null`, `addRef` und `reseal` eine Ausnahme ohne Änderung (die
     * Meldung von `reseal` nennt weder Siegelung noch Suchschlüssel), `release` einen Erfolg ohne Wirkung; `reseal`
     * auf den Suchschlüssel eines anderen Eintrags ist `UNIQUENESS_VIOLATED` ohne Änderung; `eraseTenant` entfernt
     * höchstens `limit` Einträge und nennt ihre Zahl (SPEC-236 Nr. 8).
     */
    private fun unknownEntriesAndTheLimitOfErase(subject: PseudonymVaultSubject) = with(subject) {
        oracle(get(A, context(A), "t-x") == null && find(A, context(A), "k1", "m-x") == null) {
            "get oder find für einen unbekannten Eintrag im leeren Tresor liefert einen Eintrag"
        }
        rejectsNonPositiveBounds()
        unknownEntryChangesNothing()
        resealOntoALookupOfAnotherEntry()
        eraseTenantHonoursTheLimit()
    }

    private fun PseudonymVaultSubject.rejectsNonPositiveBounds() {
        val existing = entry(A, "t-bound", "m-bound", refCount = 1)
        insert(A, existing)
        for (invalid in listOf(0, -1)) {
            val rejected = entry(A, "t-invalid", "m-invalid", refCount = invalid.toLong())
            expectInvalidBound("insert mit refCount $invalid") { insert(A, rejected) }
            expectInvalidBound("eraseTenant mit limit $invalid") { erase(A, invalid) }
            expectEntry("Eintrag nach abgewiesenen Grenzen", existing, get(A, context(A), existing.token))
            expectNone("Token mit abgewiesenem refCount", A, context(A), rejected.token)
            oracle(find(A, context(A), "k1", "m-invalid") == null) {
                "insert legt den Suchschlüssel zu einer abgewiesenen Anzahl an"
            }
        }
        val removed = erase(A, 1)
        oracle(removed == 1) { "eraseTenant mit limit 1 nennt $removed bei einem Eintrag" }
        expectNone("Eintrag nach eraseTenant mit limit 1", A, context(A), existing.token)
    }

    private fun expectInvalidBound(what: String, call: () -> Unit) {
        val failure = runCatching(call).exceptionOrNull()
        oracle(failure is IllegalArgumentException && failure !is ScopeViolation) {
            "$what: ${failure?.javaClass?.simpleName ?: "Erfolg"} statt IllegalArgumentException"
        }
    }

    /**
     * Der Aufruf in eigener Transaktion endet mit einer Ausnahme; ihre Meldung nennt weder die Siegelung noch den
     * MAC, die `reseal` übergibt (`addRef` übergibt keinen von beiden).
     */
    private fun PseudonymVaultSubject.expectUnknown(what: String, work: (PseudonymVault, Transaction) -> Unit) {
        val failure = runCatching { unitOfWork.inTenant(A) { tx -> work(vault, tx) } }.exceptionOrNull()
        oracle(failure is Exception && failure !is ScopeViolation) { "$what für Unbekanntes endet mit $failure" }
        val message = failure?.message.orEmpty()
        oracle(!message.contains(SECRET_SEAL) && !message.contains(SECRET_MAC)) {
            "$what: die Meldung nennt Siegelung oder Suchschlüssel"
        }
    }

    private fun PseudonymVaultSubject.unknownEntryChangesNothing() {
        val known = entry(A, "t1", "m1", refCount = 2)
        insert(A, known)
        val other = context(A, "attr-2")
        oracle(get(A, context(A), "t-x") == null && find(A, context(A), "k1", "m-x") == null) {
            "get oder find für einen unbekannten Eintrag liefert einen Eintrag"
        }
        val newLookups = listOf(VaultLookup("k2", bytes(SECRET_MAC)))
        expectUnknown("addRef") { v, tx -> v.addRef(tx, A, context(A), "t-x") }
        expectUnknown("addRef im Kontext eines anderen Attributs") { v, tx -> v.addRef(tx, A, other, "t1") }
        expectUnknown("reseal") { v, tx ->
            v.reseal(tx, A, context(A), "t-x", "vk-2", bytes(SECRET_SEAL), newLookups)
        }
        expectUnknown("reseal im Kontext eines anderen Attributs") { v, tx ->
            v.reseal(tx, A, other, "t1", "vk-2", bytes(SECRET_SEAL), newLookups)
        }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, context(A), "t-x") }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, other, "t1") }
        expectEntry("get nach den Aufrufen für Unbekanntes", known, get(A, context(A), "t1"))
        expectEntry("find nach den Aufrufen für Unbekanntes", known, find(A, context(A), "k1", "m1"))
        oracle(get(A, context(A), "t-x") == null && find(A, context(A), "k2", SECRET_MAC) == null) {
            "ein Aufruf für einen unbekannten Eintrag legt einen Eintrag an"
        }
        repeat(2) { unitOfWork.inTenant(A) { tx -> vault.release(tx, A, context(A), "t1") } }
        oracle(get(A, context(A), "t1") == null) { "der Eintrag mit refCount 0 ist nicht entfernt" }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, context(A), "t1") }
        oracle(get(A, context(A), "t1") == null) { "release für den entfernten Eintrag legt ihn an" }
    }

    private fun PseudonymVaultSubject.resealOntoALookupOfAnotherEntry() {
        val first = entry(A, "t1", "m1")
        val second = entry(A, "t2", "m2")
        insert(A, first, second)
        expectUniqueness("reseal auf den Suchschlüssel eines anderen Eintrags", A, context(A)) { v, tx ->
            v.reseal(
                tx, A, context(A), "t2", "vk-2", bytes("neu"),
                listOf(VaultLookup("k3", bytes("m3")), VaultLookup("k1", bytes("m1"))),
            )
        }
        expectEntry("get von t1 nach dem abgewiesenen reseal", first, get(A, context(A), "t1"))
        expectEntry("get von t2 nach dem abgewiesenen reseal", second, get(A, context(A), "t2"))
        expectEntry("find von t1 nach dem abgewiesenen reseal", first, find(A, context(A), "k1", "m1"))
        oracle(find(A, context(A), "k3", "m3") == null) { "der abgewiesene reseal legt einen Suchschlüssel an" }
        unitOfWork.inTenant(A) { tx -> vault.eraseTenant(tx, A, ERASE_ALL) }
    }

    private fun PseudonymVaultSubject.seed(tenantId: TenantId, count: Int) =
        insert(tenantId, *(1..count).map { entry(tenantId, "t-$it", "m-$it") }.toTypedArray())

    private fun PseudonymVaultSubject.held(tenantId: TenantId, count: Int) =
        (1..count).count { get(tenantId, context(tenantId), "t-$it") != null }

    private fun PseudonymVaultSubject.erase(tenantId: TenantId, limit: Int) =
        unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx -> vault.eraseTenant(tx, tenantId, limit) }

    /** Einer unter, genau und einer über der Zahl der Einträge; je Aufruf entfernt und nennt `eraseTenant` die Zahl. */
    private fun PseudonymVaultSubject.eraseTenantHonoursTheLimit() {
        val inB = entry(B, "t-b", "m-b")
        insert(B, inB)
        seed(A, 3)
        for ((erasedExpected, leftExpected) in listOf(2 to 1, 1 to 0, 0 to 0)) {
            val erased = erase(A, 2)
            val left = held(A, 3)
            oracle(erased == erasedExpected && left == leftExpected) {
                "eraseTenant mit limit 2 nannte $erased und ließ $left Einträge, erwartet $erasedExpected und " +
                    "$leftExpected"
            }
        }
        for (limit in listOf(3, 4)) {
            seed(A, 3)
            val erased = erase(A, limit)
            oracle(erased == 3 && held(A, 3) == 0) {
                "eraseTenant mit limit $limit bei 3 Einträgen nannte $erased und ließ ${held(A, 3)}"
            }
            oracle(erase(A, limit) == 0) { "eraseTenant mit limit $limit nannte nach dem letzten Eintrag nicht 0" }
        }
        expectEntry("get in B nach eraseTenant von A", inB, get(B, context(B), "t-b"))
    }

    /**
     * Ein Eintrag nur in B, einer mit derselben Kennung in A und B: unter A nur der eigene, der andere wie nicht
     * vorhanden.
     */
    private fun readsStayInTheTenant(subject: PseudonymVaultSubject) = with(subject) {
        val inA = entry(A, "t-shared", "m-a")
        insert(A, inA)
        insert(B, entry(B, "t-shared", "m-b"), entry(B, "t-only-b", "m-only-b"))
        expectEntry("get unter A", inA, get(A, context(A), "t-shared"))
        expectNone("get unter A eines Tokens nur in B", A, context(A), "t-only-b")
        expectNone("get unter A eines Tokens nur in einem anderen Kontext", A, context(A, "attr-2"), "t-shared")
        expectVaultScope("get unter A mit dem Kontext von B") { get(A, context(B), "t-only-b") }
        expectVaultScope("get unter A mit dem Kontext von B, Token in beiden") { get(A, context(B), "t-shared") }
    }

    /** Dieselben Suchschlüssel in A und B: unter A nur der Treffer aus A. */
    private fun lookupStaysInTheTenant(subject: PseudonymVaultSubject) = with(subject) {
        val inA = entry(A, "t-a", "m-same")
        val inB = entry(B, "t-b", "m-same")
        insert(A, inA)
        insert(B, inB)
        expectEntry("find unter A", inA, find(A, context(A), "k1", "m-same"))
        expectEntry("find unter B", inB, find(B, context(B), "k1", "m-same"))
        expectVaultScope("find unter A mit dem Kontext von B") {
            unitOfWork.read(A) { tx -> vault.find(tx, A, context(B), "k1", bytes("m-same")) }
        }
    }

    /** Ein fehlender Eintrag und ein `ScopeViolation` für widersprüchliche Mandanten bleiben unterscheidbar. */
    private fun changesStayInTheTenant(subject: PseudonymVaultSubject) = with(subject) {
        val inB = entry(B, "t-only-b", "m-b", refCount = 2)
        insert(B, inB)
        val own = context(A)
        expectUnknown("addRef unter A für unbekannten Eintrag") { v, tx -> v.addRef(tx, A, own, inB.token) }
        expectUnknown("reseal unter A für unbekannten Eintrag") { v, tx -> resealForeign(v, tx, A, own, inB.token) }
        unitOfWork.inTenant(A) { tx -> vault.release(tx, A, own, inB.token) }
        rejectsDifferentContext(inB)
        rejectsDifferentTransactionTenant(inB)
        expectEntry("get in B nach abgewiesenen Aufrufen", inB, get(B, inB.context, inB.token))
        expectEntry("find in B nach abgewiesenen Aufrufen", inB, find(B, inB.context, "k1", "m-b"))
        expectNone("passender Aufruf unter A nach Abweisungen", A, own, inB.token)
    }

    private fun PseudonymVaultSubject.rejectsDifferentContext(inB: VaultEntry) {
        val extra = entry(B, "t-forbidden", "m-forbidden")
        val operations: Map<String, (Transaction) -> Unit> = mapOf(
            "get" to { vault.get(it, A, inB.context, inB.token) },
            "getForUpdate" to { vault.getForUpdate(it, A, inB.context, inB.token) },
            "find" to { vault.find(it, A, inB.context, "k1", bytes("m-b")) },
            "insert" to { vault.insert(it, A, extra) },
            "addRef" to { vault.addRef(it, A, inB.context, inB.token) },
            "release" to { vault.release(it, A, inB.context, inB.token) },
            "reseal" to { resealForeign(vault, it, A, inB.context, inB.token) },
        )
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            for ((name, operation) in operations) expectVaultScope("$name mit Kontext B unter A in $scope") {
                unitOfWork.execute(scope, operation)
            }
        }
        expectNone("Token der abgewiesenen Anlage in A", A, context(A), extra.token)
        expectNone("Token der abgewiesenen Anlage in B", B, inB.context, extra.token)
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            expectEntry("passender Aufruf in INSTALLATION", inB, vault.get(tx, B, inB.context, inB.token))
        }
    }

    private fun PseudonymVaultSubject.rejectsDifferentTransactionTenant(inB: VaultEntry) {
        val operations: Map<String, (Transaction) -> Unit> = mapOf(
            "get" to { vault.get(it, B, inB.context, inB.token) },
            "getForUpdate" to { vault.getForUpdate(it, B, inB.context, inB.token) },
            "find" to { vault.find(it, B, inB.context, "k1", bytes("m-b")) },
            "insert" to { vault.insert(it, B, entry(B, "t-forbidden", "m-forbidden")) },
            "addRef" to { vault.addRef(it, B, inB.context, inB.token) },
            "release" to { vault.release(it, B, inB.context, inB.token) },
            "reseal" to { resealForeign(vault, it, B, inB.context, inB.token) },
            "eraseTenant" to { vault.eraseTenant(it, B, 1) },
        )
        for ((name, operation) in operations) expectVaultScope("$name mit Aufrufmandant B in TENANT(A)") {
            unitOfWork.inTenant(A, operation)
        }
    }

    private fun resealForeign(
        vault: PseudonymVault,
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
    ) = vault.reseal(
        tx, tenantId, context, token, "vk-private", bytes(SECRET_SEAL),
        listOf(VaultLookup("k-private", bytes(SECRET_MAC))),
    )

    private fun expectVaultScope(what: String, call: () -> Unit) = expectScopeViolation(
        what,
        listOf(
            A.value, B.value, "t-only-b", "t-forbidden", "m-b", "m-forbidden", "vk-private", "k-private",
            SECRET_SEAL, SECRET_MAC,
        ),
        call,
    )

    /** Dieselben Werte in A und B sind je Mandant einmal zulässig; das zweite Mal in A wird abgewiesen. */
    private fun keysAreUniquePerTenant(subject: PseudonymVaultSubject) = with(subject) {
        val inA = entry(A, "t1", "m1")
        val inB = entry(B, "t1", "m1")
        insert(A, inA)
        insert(B, inB)
        expectUniqueness("zweites insert mit gleichem Token in A", A, context(A)) { v, tx ->
            v.insert(tx, A, entry(A, "t1", "m2"))
        }
        expectUniqueness("zweites insert mit gleichem Suchschlüssel in A", A, context(A)) { v, tx ->
            v.insert(tx, A, entry(A, "t2", "m1"))
        }
        expectEntry("Eintrag in A", inA, get(A, context(A), "t1"))
        expectEntry("Eintrag in B", inB, get(B, context(B), "t1"))
    }

    /** Einträge, Tokens und Suchschlüssel von A in mehreren Kontexten sind unter B nicht auffindbar. */
    private fun entriesOfOneTenantAreNotFindableInTheOther(subject: PseudonymVaultSubject) = with(subject) {
        val attributes = listOf("attr-1", "attr-2", "attr-3")
        insert(A, *attributes.map { entry(A, "t-$it", "m-$it", attribute = it) }.toTypedArray())
        insert(B, entry(B, "t-own", "m-own"))
        for (attribute in attributes) {
            for (c in listOf(context(A, attribute), context(B, attribute))) {
                val find = { unitOfWork.read(B) { tx -> vault.find(tx, B, c, "k1", bytes("m-$attribute")) } }
                if (c.tenantId == B) {
                    expectNone("get unter B von t-$attribute", B, c, "t-$attribute")
                    oracle(find() == null) { "find unter B von m-$attribute liefert einen Eintrag statt null" }
                } else {
                    expectVaultScope("get unter B von t-$attribute") { get(B, c, "t-$attribute") }
                    expectVaultScope("find unter B von m-$attribute") { find() }
                }
            }
        }
        oracle(get(B, context(B), "t-own") != null) { "der eigene Eintrag von B ist nicht auffindbar" }
    }
}
