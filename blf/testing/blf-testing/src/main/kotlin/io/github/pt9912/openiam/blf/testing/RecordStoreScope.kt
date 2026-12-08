package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Der Fall `PERS-CT-18` von `RecordStore` (SPEC-441 Nr. 9, Nr. 2 g)). */
internal object RecordStoreScope {
    private const val SEED = "seed"

    private fun key(id: String) = listOf<TypedValue>(recText(id))

    private fun seed() = recRecord(SEED, "g1", 1, "n")

    /** Datensatzoperationen mit der angegebenen Kennung [t] und der Tabelle [name]. */
    private fun RecordStoreSubject.operations(
        t: TenantId?,
        name: String = table.name,
    ): Map<String, (Transaction) -> Any?> = linkedMapOf(
        "get" to { tx -> store.get(tx, t, name, key(SEED), LockMode.SHARED) },
        "insert" to { tx -> store.insert(tx, t, name, recRecord("i1", "g1", 2)) },
        "insertIfAbsent" to { tx -> store.insertIfAbsent(tx, t, name, recRecord("i2", "g1", 3)) },
        "update" to { tx -> store.update(tx, t, name, key(SEED), recNote("n"), recNote("n2")) },
        "delete" to { tx ->
            store.delete(tx, t, name, key("i1"), Record(mapOf("rank" to TypedValue.Integer(2))))
        },
        "find" to { tx -> store.find(tx, t, name, scopeQuery(name)) },
        "count" to { tx -> store.count(tx, t, name, scopeQuery(name)) },
    )

    private fun RecordStoreSubject.scopeQuery(name: String): RecordQuery =
        if (name == table.name) index("g1") else RecordQuery(limit = LIMIT)

    private fun RecordStoreSubject.stateOf(tenantId: TenantId) =
        listOf(getRecord(tenantId, SEED), getRecord(tenantId, "marker"), count(tenantId, index()))

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung in der
     * Meldung, ohne Wirkung auf B und ohne Spur in A, und sie sperrt nichts in B. In der Installation gelingt jede
     * Operation mit B, ebenso die Aufrufe mit A in `TENANT(A)`. Ohne Mandant weist die Mandantentabelle in der
     * Installation alle Datensatzoperationen ab. Die Installationstabelle nimmt Aufrufe ohne Mandanten in beiden
     * Geltungsräumen an und weist Aufrufe mit Mandanten ab.
     */
    fun scopeIsChecked(subject: RecordStoreSubject) = with(subject) {
        insert(A, seed())
        insert(B, seed())
        val beforeA = stateOf(A)
        val beforeB = stateOf(B)
        val tenantCalls = operations(B) + ("eraseTenant" to { tx: Transaction -> store.eraseTenant(tx, B, LIMIT) })
        for ((name, call) in tenantCalls) {
            expectScopeViolation("$name mit B in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.insert(tx, A, table.name, recRecord("marker"))
                    call(tx)
                }
            }
            oracle(stateOf(A) == beforeA) { "$name mit B in TENANT(A) rollte die Transaktion nicht zurück" }
            oracle(stateOf(B) == beforeB) { "$name mit B in TENANT(A) änderte B" }
        }
        for ((name, call) in operations(null)) {
            expectScopeViolation("$name ohne Mandanten", emptyList()) {
                unitOfWork.execute(TransactionScope.Installation, call)
            }
        }
        expectNothingLocked(subject)
        succeeds(TransactionScope.Installation, B)
        succeeds(TransactionScope.Tenant(A), A)
        checkInstallation()
    }

    private fun RecordStoreSubject.checkInstallation() {
        val name = table.installationName
        for ((operation, call) in operations(A, name)) {
            expectScopeViolation("$operation mit Mandanten auf der Installationstabelle", listOf(A.value)) {
                unitOfWork.execute(TransactionScope.Installation, call)
            }
        }
        unitOfWork.inTenant(A) { tx ->
            store.insert(tx, null, name, seed())
            oracle(store.insertIfAbsent(tx, null, name, recRecord("i2"))) { "Installation: insertIfAbsent ist false" }
            oracle(store.update(tx, null, name, key(SEED), recNote("n"), recNote("n2"))) {
                "Installation: update ist false"
            }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            val saved = store.get(tx, null, name, key(SEED), LockMode.NONE)
            oracle(saved?.fields?.get("note") == recText("n2")) { "Installation: Änderung fehlt in get" }
            val query = RecordQuery(limit = LIMIT)
            val ids = store.find(tx, null, name, query).records.map { it.fields["id"] }
            oracle(ids == listOf(recText("i2"), recText(SEED))) { "Installation: find liefert abweichende Sätze" }
            oracle(store.count(tx, null, name, query) == 2L) { "Installation: count liefert nicht zwei Sätze" }
            oracle(store.delete(tx, null, name, key("i2"), Record(emptyMap()))) { "Installation: delete ist false" }
        }
        unitOfWork.inTenant(B) { tx ->
            oracle(store.get(tx, null, name, key(SEED), LockMode.NONE) != null) {
                "Installation: Datensatz fehlt in TENANT(B)"
            }
            oracle(store.get(tx, null, name, key("i2"), LockMode.NONE) == null) {
                "Installation: Löschung fehlt in TENANT(B)"
            }
        }
    }

    /**
     * Jede Operation mit [tenantId] gelingt in [scope]: erst alle bis auf `eraseTenant`, mit sichtbarer Wirkung, danach
     * `eraseTenant`, das den Mandanten leert.
     */
    private fun RecordStoreSubject.succeeds(scope: TransactionScope, tenantId: TenantId) {
        unitOfWork.execute(scope) { tx -> operations(tenantId).values.forEach { call -> call(tx) } }
        oracle(getRecord(tenantId, SEED)?.get("note") == recText("n2") && getRecord(tenantId, "i2") != null) {
            "die Aufrufe mit $tenantId in $scope wirkten nicht"
        }
        oracle(getRecord(tenantId, "i1") == null) { "delete mit $tenantId in $scope entfernte den Datensatz nicht" }
        unitOfWork.execute(scope) { tx -> store.eraseTenant(tx, tenantId, LIMIT) }
        oracle(count(tenantId, index()) == 0L) { "eraseTenant mit $tenantId in $scope ließ Datensätze stehen" }
    }

    /** Ein abgewiesener Aufruf mit Sperre sperrt nichts in B: eine Transaktion in B erhält den Satz ohne Warten. */
    private fun expectNothingLocked(subject: RecordStoreSubject) = with(subject) {
        val calls: Map<String, (Transaction) -> Any?> = linkedMapOf(
            "get" to { tx -> store.get(tx, B, table.name, key(SEED), LockMode.EXCLUSIVE) },
            "find" to { tx ->
                val query = RecordQuery(null, listOf(recText(SEED)), limit = 1, lock = LockMode.EXCLUSIVE)
                store.find(tx, B, table.name, query)
            },
        )
        for ((name, call) in calls) {
            val held = Signal(timing)
            val finish = Signal(timing.holding())
            val holder = Background(timing) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    oracle(runCatching { call(tx) }.exceptionOrNull() is ScopeViolation) {
                        "$name mit Sperre und B in TENANT(A) ist keine ScopeViolation"
                    }
                    held.release()
                    finish.await()
                }
            }
            try {
                held.await()
                val other = Background(timing) {
                    unitOfWork.inTenant(B) { tx -> store.get(tx, B, table.name, key(SEED), LockMode.EXCLUSIVE) }
                }
                oracle(other.outcomeWhileHeld("$name mit B in TENANT(A) sperrt den Satz von B").isSuccess) {
                    "get mit Sperre in B endete mit einem Fehler"
                }
            } finally {
                finish.release()
            }
            holder.result()
        }
    }

    private const val LIMIT = 100
}
