package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant

/**
 * Aufbau der Fälle von `CommandStore`: die `UnitOfWork` und der Speicher. Der Aufrufer legt die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] in seiner Datenhaltung an.
 */
class CommandStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: CommandStore,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `CommandStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 8 und Nr. 9, SPEC-443 und SPEC-304 Nr. 1. */
object CommandStoreContract {
    const val PORT_ID = "command-store"
    private val NOW = Instant.parse("2030-01-02T03:04:05Z")

    /** Nach der Grenze, die `purge` im Fall nennt: Die Gleichheit mit der Grenze regelt die Spezifikation nicht. */
    private val AFTER_LIMIT = NOW.plusSeconds(60)
    private val principal = CommandCaller.Principal("https://idp", "contract-principal")
    private val otherPrincipal = CommandCaller.Principal("https://idp", "contract-other")
    private val process = CommandCaller.Process(contractId(70))
    private val sourceRun = CommandCaller.SourceRun(contractId(71))

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> CommandStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-08", ::waitsForTheKeyWithoutRecord),
        ContractCase("PERS-CT-17", ::purgeAndDropDigests),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("PERS-CT-19", ::tenantInTheArgumentMatches),
        ContractCase("ISO-01", ::readsNeverCrossTenants),
        ContractCase("ISO-03", ::changesNeverCrossTenants),
    )

    private fun key(tenantId: TenantId, caller: CommandCaller, commandId: String, operation: String = "op") =
        CommandKey(tenantId, caller, operation, commandId)

    private fun record(
        key: CommandKey,
        createdAt: Instant = AFTER_LIMIT,
        subjects: List<java.util.UUID> = emptyList(),
        result: String = """{"outcome":"APPLIED"}""",
    ) = CommandRecord(
        key = key,
        createdAt = createdAt,
        digest = "digest-${key.commandId}",
        macKeyId = "mac-key",
        questions = listOf(Question("object.update", Resource(ResourceKind.OBJECT, "contract-object", contractId(72)))),
        result = result,
        subjects = subjects,
    )

    private fun CommandStoreSubject.put(vararg records: CommandRecord) = records.groupBy { it.key.tenantId }
        .forEach { (tenantId, group) ->
            unitOfWork.inTenant(tenantId) { tx -> group.forEach { store.put(tx, tenantId, it) } }
        }

    private fun CommandStoreSubject.read(key: CommandKey): CommandRecord? =
        unitOfWork.read(key.tenantId) { tx -> store.lock(tx, key.tenantId, key) }

    /** Abbruch nach `put`, `dropDigests` und `removeByCaller` lässt die Aufzeichnungen unverändert. */
    private fun abortKeepsNothing(subject: CommandStoreSubject) = with(subject) {
        val kept = record(key(A, principal, "kept"), subjects = listOf(contractId(73)))
        val created = record(key(A, principal, "created"))
        abortAfterEachWrite(
            unitOfWork,
            TransactionScope.Tenant(A),
            listOf({ tx: Transaction -> store.put(tx, A, created) }),
            PORT_ID,
        ) { read(created.key) == null }
        put(kept)
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> store.dropDigests(tx, A, contractId(73)) },
            { tx -> store.removeByCaller(tx, A, principal) },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, PORT_ID) { read(kept.key) == kept }
        put(created)
        oracle(read(created.key) == created) { "die festgeschriebene Aufzeichnung ist nicht unverändert sichtbar" }
    }

    /**
     * Zwei Transaktionen sperren denselben Schlüssel ohne Aufzeichnung, die erste schreibt eine: Die zweite wartet und
     * erhält sie oder ist `CONFLICT`.
     */
    private fun waitsForTheKeyWithoutRecord(subject: CommandStoreSubject) = with(subject) {
        val slot = key(A, principal, "contended")
        val written = record(slot)
        val locked = Signal(timing)
        val commit = Signal(timing)
        val first = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                oracle(store.lock(tx, A, slot) == null) { "der Schlüssel ohne Aufzeichnung lieferte eine" }
                locked.release()
                commit.await()
                store.put(tx, A, written)
            }
        }
        try {
            locked.await()
            val second = Background(timing) { arrival ->
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    arrival.reached()
                    store.lock(tx, A, slot)
                }
            }
            val waits = second.stillWaiting()
            oracle(waits || second.isConflict()) { "lock erhielt einen Schlüssel ohne Aufzeichnung, den ein lock hält" }
            commit.release()
            first.result()
            if (waits) {
                oracle(second.result() == written) {
                    "die zweite Transaktion erhielt nach dem Commit nicht die Aufzeichnung"
                }
            }
        } finally {
            commit.release()
        }
    }

    /** `ISO-01`: derselbe Schlüssel in A und B, einer nur in B; `lock` unter A. */
    private fun readsNeverCrossTenants(subject: CommandStoreSubject) = with(subject) {
        val shared = "shared"
        put(
            record(key(A, principal, shared), result = """{"tenant":"A"}"""),
            record(key(B, principal, shared), result = """{"tenant":"B"}"""),
            record(key(B, principal, "only-b")),
        )
        oracle(read(key(A, principal, shared))?.result == """{"tenant":"A"}""") {
            "lock unter A liefert nicht die Aufzeichnung von A"
        }
        oracle(read(key(B, principal, shared))?.result == """{"tenant":"B"}""") {
            "lock unter B liefert nicht die Aufzeichnung von B"
        }
        oracle(read(key(A, principal, "only-b")) == null) {
            "ein Schlüssel, den nur B trägt, liefert unter A eine Aufzeichnung"
        }
    }

    /**
     * `ISO-03`: `dropDigests`, `removeByCaller`, `purge` und `eraseTenant` unter A wirken in A und lassen B
     * unverändert, auch wo B dieselben Schlüssel und Objekte trägt. `purge` entfernt allein Aufzeichnungen eines
     * Principals und nur ältere, höchstens `limit`; `eraseTenant` nennt die Zahl der entfernten.
     */
    private fun changesNeverCrossTenants(subject: CommandStoreSubject) = with(subject) {
        val subjectId = contractId(74)
        val old = NOW.minusSeconds(3600)
        val digestA = record(key(A, principal, "digest"), subjects = listOf(subjectId))
        val digestB = record(key(B, principal, "digest"), subjects = listOf(subjectId))
        put(digestA, digestB)
        unitOfWork.inTenant(A) { tx -> store.dropDigests(tx, A, subjectId) }
        oracle(read(digestA.key) == digestA.copy(digest = null, macKeyId = null)) {
            "dropDigests entfernte nicht allein digest und macKeyId der Aufzeichnung unter A: ${read(digestA.key)}"
        }
        oracle(read(digestB.key) == digestB) { "dropDigests unter A änderte die Aufzeichnung von B" }

        removeByCaller(subject)
        purge(subject, old)
        erase(subject, old)
    }

    private fun removeByCaller(subject: CommandStoreSubject) = with(subject) {
        val mineA = record(key(A, principal, "by-caller"))
        val otherA = record(key(A, otherPrincipal, "by-caller"))
        val mineB = record(key(B, principal, "by-caller"))
        put(mineA, otherA, mineB)
        unitOfWork.inTenant(A) { tx -> store.removeByCaller(tx, A, principal) }
        oracle(read(mineA.key) == null) { "removeByCaller entfernte die Aufzeichnung des Aufrufers nicht" }
        oracle(read(otherA.key) == otherA) { "removeByCaller entfernte die Aufzeichnung eines anderen Aufrufers" }
        oracle(read(mineB.key) == mineB) { "removeByCaller unter A entfernte die Aufzeichnung von B" }
    }

    private fun purge(subject: CommandStoreSubject, old: Instant) = with(subject) {
        val expired = (1..3).map { record(key(A, principal, "expired-$it"), createdAt = old.plusSeconds(it.toLong())) }
        val fresh = record(key(A, principal, "fresh"), createdAt = NOW.plusSeconds(3600))
        val byProcess = record(key(A, process, "process", "execute"), createdAt = old)
        val byRun = record(key(A, sourceRun, "run"), createdAt = old)
        val expiredB = record(key(B, principal, "expired-1"), createdAt = old)
        put(*expired.toTypedArray(), fresh, byProcess, byRun, expiredB)
        val removed = (0..2).map {
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> store.purge(tx, A, NOW, 2) }
        }
        oracle(removed == listOf(2, 1, 0)) { "purge mit limit 2 über drei abgelaufene Aufzeichnungen nannte $removed" }
        oracle(expired.all { read(it.key) == null }) {
            "purge ließ eine abgelaufene Aufzeichnung eines Principals stehen"
        }
        oracle(read(fresh.key) == fresh) { "purge entfernte eine Aufzeichnung, die nicht älter ist als die Grenze" }
        oracle(read(byProcess.key) == byProcess && read(byRun.key) == byRun) {
            "purge entfernte die Aufzeichnung einer Prozessinstanz oder eines Quellenlaufs"
        }
        oracle(read(expiredB.key) == expiredB) { "purge unter A entfernte die abgelaufene Aufzeichnung von B" }
    }

    private fun erase(subject: CommandStoreSubject, old: Instant) = with(subject) {
        val inB = record(key(B, principal, "erase-b"), createdAt = old)
        put(inB, record(key(A, otherPrincipal, "extra")))
        val erased = (0..4).map {
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> store.eraseTenant(tx, A, 2) }
        }
        oracle(erased == listOf(2, 2, 1, 0, 0)) {
            "eraseTenant mit limit 2 über fünf Aufzeichnungen nannte $erased statt [2, 2, 1, 0, 0]"
        }
        oracle(read(key(A, principal, "fresh")) == null && read(key(A, process, "process", "execute")) == null) {
            "eraseTenant ließ eine Aufzeichnung von A stehen"
        }
        oracle(read(inB.key) == inB) { "eraseTenant unter A entfernte die Aufzeichnung von B" }
    }

    private val base = Instant.parse("2030-01-02T10:00:00Z")

    private fun CommandStoreSubject.purged(tenantId: TenantId, until: Instant, limit: Int) =
        unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx -> store.purge(tx, tenantId, until, limit) }

    /**
     * `PERS-CT-17`: `purge` entfernt allein Aufzeichnungen eines Principals vor `createdUntil`, eine von genau
     * `createdUntil` bleibt, `limit` gilt auf der Grenze; `dropDigests` entfernt `digest` und `macKeyId` der
     * Aufzeichnungen, die das Objekt nennen, und ändert nichts sonst.
     */
    private fun purgeAndDropDigests(subject: CommandStoreSubject) = with(subject) {
        val r0 = record(key(A, principal, "r0"), createdAt = base.minusNanos(1_000))
        val r1 = record(key(A, principal, "r1"), createdAt = base)
        val r2 = record(key(A, principal, "r2"), createdAt = base.plusNanos(1_000))
        val byProcess = record(key(A, process, "p", "execute"), createdAt = base.minusSeconds(7200))
        val byRun = record(key(A, sourceRun, "s"), createdAt = base.minusSeconds(7200))
        val o1 = contractId(81)
        val o2 = contractId(82)
        val o3 = contractId(83)
        val inB = record(key(B, principal, "b"), createdAt = base.minusSeconds(7200), subjects = listOf(o2))
        put(r0, r1, r2, byProcess, byRun, inB)
        oracle(purged(A, base, 10) == 1) { "purge bis 10:00:00 entfernte nicht genau r0" }
        oracle(read(r0.key) == null && read(r1.key) == r1 && read(r2.key) == r2) { "purge entfernte nicht allein r0" }
        oracle(purged(A, base.plusNanos(1_000), 10) == 1) { "purge bis 10:00:00.000001 entfernte nicht genau r1" }
        oracle(read(r1.key) == null && read(r2.key) == r2) { "purge entfernte nicht allein r1, oder r2 mit der Grenze" }
        val early = (1..2).map { record(key(A, principal, "early-$it"), createdAt = base.minusSeconds(3600)) }
        put(*early.toTypedArray())
        val counts = (1..3).map { purged(A, base, 1) }
        oracle(counts == listOf(1, 1, 0)) {
            "purge mit limit 1 über zwei Aufzeichnungen nannte $counts statt [1, 1, 0]"
        }
        oracle(read(byProcess.key) == byProcess && read(byRun.key) == byRun && read(inB.key) == inB) {
            "purge entfernte die Aufzeichnung einer Prozessinstanz, eines Quellenlaufs oder von B"
        }
        dropDigests(subject, o1, o2, o3, inB)
    }

    private fun dropDigests(
        subject: CommandStoreSubject,
        o1: java.util.UUID,
        o2: java.util.UUID,
        o3: java.util.UUID,
        inB: CommandRecord,
    ) =
        with(subject) {
            val first = record(key(A, principal, "d1"), subjects = listOf(o1, o2))
            val second = record(key(A, principal, "d2"), subjects = listOf(o2))
            val third = record(key(A, principal, "d3"), subjects = listOf(o3))
            put(first, second, third)
            fun drop(tenantId: TenantId, objectId: java.util.UUID) =
                unitOfWork.inTenant(tenantId) { tx -> store.dropDigests(tx, tenantId, objectId) }
            val stripped = first.copy(digest = null, macKeyId = null)
            drop(A, o1)
            oracle(read(first.key) == stripped && read(second.key) == second && read(third.key) == third) {
                "dropDigests für o1 änderte nicht allein digest und macKeyId der ersten Aufzeichnung"
            }
            drop(A, o1)
            oracle(read(first.key) == stripped) { "die Wiederholung von dropDigests wirkte" }
            drop(A, o2)
            oracle(read(first.key) == stripped && read(second.key) == second.copy(digest = null, macKeyId = null)) {
                "dropDigests für o2 entfernte nicht auch den Digest der zweiten Aufzeichnung"
            }
            oracle(read(third.key) == third) { "dropDigests für o2 änderte die dritte Aufzeichnung" }
            oracle(read(inB.key) == inB) { "dropDigests unter A änderte die Aufzeichnung von B" }
            drop(B, o1)
            oracle(read(inB.key) == inB && read(third.key) == third) { "dropDigests für o1 in B änderte etwas" }
        }

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung in der
     * Meldung, und die Transaktion rollt zurück; in der Installation gelingt jeder Aufruf, ebenso die Aufrufe mit A.
     */
    private fun scopeIsChecked(subject: CommandStoreSubject) = with(subject) {
        val inB = record(key(B, principal, "b"))
        val inA = record(key(A, principal, "a"))
        put(inB)
        val calls: Map<String, (Transaction) -> Unit> = linkedMapOf(
            "lock" to { tx -> store.lock(tx, B, inB.key) },
            "put" to { tx -> store.put(tx, B, inB) },
            "dropDigests" to { tx -> store.dropDigests(tx, B, contractId(84)) },
            "removeByCaller" to { tx -> store.removeByCaller(tx, B, principal) },
            "purge" to { tx -> store.purge(tx, B, NOW, 1) },
            "eraseTenant" to { tx -> store.eraseTenant(tx, B, 1) },
        )
        for ((name, call) in calls) {
            expectScopeViolation("$name in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.put(tx, A, inA)
                    call(tx)
                }
            }
            oracle(read(inA.key) == null) { "$name in TENANT(A) rollte die Transaktion nicht zurück" }
            oracle(read(inB.key) == inB) { "$name in TENANT(A) änderte B" }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            oracle(store.lock(tx, B, inB.key) == inB) { "lock von B in der Installation" }
            store.purge(tx, B, NOW, 1)
        }
        unitOfWork.inTenant(A) { tx -> store.put(tx, A, inA) }
        oracle(read(inA.key) == inA) { "der Aufruf mit A in TENANT(A) gelang nicht" }
    }

    /**
     * `PERS-CT-19`: Ein Schlüssel oder eine Aufzeichnung mit dem Mandanten B bei `tenantId` A ist in `TENANT(A)` wie in
     * der Installation eine `ScopeViolation` ohne Kennung in der Meldung; nichts wird gelesen oder geändert, die
     * Transaktion rollt zurück. In der Installation gelingen `lock` und `put` mit `tenantId` B und dem Schlüssel bzw.
     * der Aufzeichnung von B.
     */
    private fun tenantInTheArgumentMatches(subject: CommandStoreSubject) = with(subject) {
        val inB = record(key(B, principal, "b"))
        val inA = record(key(A, principal, "a"))
        val scopes = mapOf("TENANT(A)" to TransactionScope.Tenant(A), "INSTALLATION" to TransactionScope.Installation)
        for ((scopeName, scope) in scopes) {
            val calls: Map<String, (Transaction) -> Unit> = linkedMapOf(
                "lock mit dem Schlüssel von B" to { tx -> store.lock(tx, A, inB.key) },
                "put mit der Aufzeichnung von B" to { tx -> store.put(tx, A, inB) },
            )
            for ((name, call) in calls) {
                expectScopeViolation("$name in $scopeName", listOf(B.value)) {
                    unitOfWork.execute(scope) { tx ->
                        store.put(tx, A, inA)
                        call(tx)
                    }
                }
                oracle(read(inA.key) == null && read(inB.key) == null) {
                    "$name in $scopeName rollte die Transaktion nicht zurück oder schrieb"
                }
            }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            store.put(tx, B, inB)
            oracle(store.lock(tx, B, inB.key) == inB) { "lock mit B in der Installation liefert sie nicht" }
        }
        oracle(read(inB.key) == inB) { "put mit B in der Installation fehlt" }
    }
}
