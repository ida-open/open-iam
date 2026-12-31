package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ObjectModel.GHOST
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.ObjectModel.NOTE
import io.github.pt9912.openiam.blf.testing.ObjectModel.OTHER
import java.util.UUID

/**
 * Szenarien des Driving Ports `ObjectQueryPort` (SPEC-440 Nr. 1 und Nr. 4, SPEC-126, SPEC-288, SPEC-238 Nr. 3 c) (1)
 * und (5)), soweit sie am Port sichtbar sind; `portId` [PORT_ID]. Die Fixture-Kennung `OQP-SC-nn` zählt die Szenarien
 * des Abschnitts.
 */
object ObjectQueryScenarios {
    const val PORT_ID = "object-query"
    private const val MAX_LIMIT = 1000
    private const val DEFAULT_LIMIT = 100
    private const val SEEN = "ohne geschützte (`explicit`) und pseudonymisierte Attribute, " +
        "`POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE`, `IDENTITY_CONTEXT_MISMATCH` und " +
        "`PRINCIPAL_KEY_UNAVAILABLE` (SPEC-440 Nr. 3)"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObjectPortsSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios.map { it.partial(SEEN) })

    private val scenarios: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OQP-SC-01", ::getsWithTheExistenceStatements),
        ContractCase("OQP-SC-02", ::listsAscendingInPages),
        ContractCase("OQP-SC-03", ::limitsThePage),
        ContractCase("OQP-SC-04", ::listsWhatThePrincipalMayRead),
    ) + RelationQueryScenarios.cases

    /**
     * `get` fragt `attribute.read` je Attribut: Bei `HIDE` fehlt es, die übrigen und die Version stehen; bei `DENY` ist
     * der ganze Abruf `ACCESS_DENIED`; ein Attribut, das das Objekt nicht trägt, ändert nichts (SPEC-440 Nr. 4 a),
     * SPEC-126, SPEC-382 Nr. 9 a)).
     */
    private fun ObjectPortsSubject.asksPerAttribute(admin: SecurityContext) {
        val creation = ObjectCreation(commandId(), ITEM, named("a") + (NOTE to text("x")))
        val both = commands.create(admin, creation).objectId
        val plain = create(admin, "b").objectId
        val hides = fixture.principal(A, "hides", everything.copy(hiddenAttributes = setOf(NOTE)))
        val denies = fixture.principal(A, "denies", everything.copy(deniedAttributes = setOf(NOTE)))
        val read = queries.get(hides, ITEM, both)
        oracle(read.properties == named("a") && read.version == 1L && read.id == both) {
            "get mit HIDE für ein Attribut nennt nicht genau die übrigen: $read"
        }
        expectCode(ErrorCode.ACCESS_DENIED, "get mit DENY für ein Attribut") { queries.get(denies, ITEM, both) }
        for (who in listOf(hides, denies)) {
            oracle(queries.get(who, ITEM, plain).properties == named("b")) {
                "get eines Objekts ohne das Attribut nennt nicht seine Werte, ${who.principalId}"
            }
        }
        oracle(queries.get(admin, ITEM, both).properties == creation.properties) {
            "get mit allen Rechten nennt nicht alle Attribute"
        }
    }

    /**
     * `get` nennt Mandant, Kennung, Typ, Version und Werte; die Berechtigung kommt vor jeder Aussage über die Existenz:
     * ein Objekt, das der Principal nicht lesen darf, und eine fehlende Kennung bei eingeschränkter Berechtigung sind
     * `ACCESS_DENIED` ohne Unterschied, bei uneingeschränkter Berechtigung für den Typ ist die fehlende Kennung
     * `OBJECT_NOT_FOUND` (SPEC-126 Existenzaussagen, SPEC-440 Nr. 4 a)).
     */
    private fun getsWithTheExistenceStatements(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val readable = create(admin, "a").objectId
        val hidden = create(admin, "b").objectId
        val other = create(admin, "o", typeId = OTHER).objectId
        commands.update(admin, ObjectUpdate(commandId(), ITEM, readable, 1, mapOf(NOTE to text("x"))))
        val read = queries.get(admin, ITEM, readable)
        oracle(read.tenantId == A && read.id == readable && read.typeId == ITEM && read.version == 2L) {
            "get nennt nicht Mandant, Kennung, Typ und version 2: $read"
        }
        oracle(read.schemaVersion == fixture.schemaVersion && read.properties == named("a") + (NOTE to text("x"))) {
            "get nennt nicht die schemaVersion der Installation und die Werte: $read"
        }
        val narrow = fixture.principal(A, "narrow", ObjectRights(readObjects = setOf(readable)))
        val nobody = fixture.principal(A, "nobody", ObjectRights())
        val itemReader = fixture.principal(A, "item-reader", ObjectRights(readTypes = setOf(ITEM)))
        oracle(queries.get(narrow, ITEM, readable).id == readable) {
            "get eines lesbaren Objekts allein mit Recht am Objekt"
        }
        val inB = create(admin(B), "b").objectId
        val denied = listOf(
            "ein nicht lesbares Objekt" to { queries.get(narrow, ITEM, hidden) },
            "eine fehlende Kennung bei Recht allein an einzelnen Objekten" to { queries.get(narrow, ITEM, lowId(404)) },
            "ein Objekt ohne jedes Recht" to { queries.get(nobody, ITEM, readable) },
            "eine fehlende Kennung ohne jedes Recht" to { queries.get(nobody, ITEM, lowId(404)) },
            "ein Objekt des Mandanten B ohne Recht am Typ" to { queries.get(nobody, ITEM, inB) },
        )
        val messages = denied.map { (what, call) ->
            val failure = runCatching { call() }.exceptionOrNull()
            oracle(failure is BlfException && failure.code == ErrorCode.ACCESS_DENIED) {
                "get auf $what endet mit $failure, erwartet ACCESS_DENIED"
            }
            failure?.message
        }
        oracle(messages.toSet().size == 1) { "die Meldungen der Abweisungen von get unterscheiden sich: $messages" }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer fehlenden Kennung mit Recht am Typ") {
            queries.get(itemReader, ITEM, lowId(404))
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get eines Objekts des Mandanten B im Mandanten A") {
            queries.get(itemReader, ITEM, inB)
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer Kennung unter einem anderen Typ") {
            queries.get(itemReader, ITEM, other)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "get eines Typs ohne Deklaration mit Recht") {
            queries.get(fixture.principal(A, "ghost", ObjectRights(readTypes = setOf(GHOST))), GHOST, lowId(1))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "get eines Typs ohne Deklaration ohne Recht") {
            queries.get(nobody, GHOST, lowId(1))
        }
        asksPerAttribute(admin)
    }

    /**
     * `list` nennt Kennung und `version` aufsteigend nach der vorzeichenlosen Folge der Kennung; die Seiten enden mit
     * `nextCursor` allein, wenn eine weitere folgt, und der Cursor muss kein Objekt nennen; gelöschte Objekte, Objekte
     * anderer Typen und anderer Mandanten fehlen (SPEC-440 Nr. 4 b), SPEC-441 Nr. 4 e)).
     */
    private fun listsAscendingInPages(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val ids = listOf(lowId(3), highId(1), lowId(1), lowId(2))
        ids.forEach { fixture.nextIds(it); create(admin, "n") }
        commands.update(admin, ObjectUpdate(commandId(), ITEM, lowId(2), 1, mapOf(NOTE to text("x"))))
        val expected = listOf(ObjectPageItem(lowId(1), 1), ObjectPageItem(lowId(2), 2), ObjectPageItem(lowId(3), 1))
        val all = expected + ObjectPageItem(highId(1), 1)
        val pages = pagesOf(admin, ITEM, 2)
        oracle(pages.map { it.items } == listOf(all.take(2), all.drop(2))) {
            "list mit limit 2 bildet nicht die Seiten [1, 2] und [3, hohe Kennung] mit ihren Versionen: $pages"
        }
        oracle(pages.map { it.nextCursor } == listOf(lowId(2).toString(), null)) {
            "nextCursor ist nicht die Kennung des letzten Eintrags der ersten Seite und fehlt nicht auf der letzten"
        }
        val whole = pagesOf(admin, ITEM, all.size).map { it.items } + pagesOf(admin).map { it.items }
        oracle(whole == listOf(all, all)) {
            "list mit limit gleich der Zahl der Objekte oder ohne limit bildet nicht genau eine Seite"
        }
        oracle(pagesOf(admin, ITEM, 1).map { it.items.size } == listOf(1, 1, 1, 1)) {
            "list mit limit 1 bildet nicht vier Seiten"
        }
        val after = mapOf(UUID(0L, 5L) to listOf(all[3]), lowId(3) to listOf(all[3]), highId(1) to emptyList())
        for ((cursor, rest) in after) {
            val page = queries.list(admin, ITEM, cursor.toString(), null)
            oracle(page.items == rest && page.nextCursor == null) {
                "list nach dem Cursor $cursor nennt: ${page.items}"
            }
        }
        excludesWhatDoesNotBelong(admin)
    }

    private fun ObjectPortsSubject.excludesWhatDoesNotBelong(admin: SecurityContext) {
        create(admin(B), "b")
        create(admin, "o", typeId = OTHER)
        commands.delete(admin, ObjectDeletion(commandId(), ITEM, lowId(1), 1))
        oracle(listAll(admin).map { it.id } == listOf(lowId(2), lowId(3), highId(1))) {
            "list nennt ein gelöschtes Objekt, ein Objekt eines anderen Typs oder Mandanten oder lässt eines aus"
        }
    }

    /**
     * `limit` nach SPEC-288: 1 und 1000 gelten, 0, 1001 und -1 sind `SCHEMA_VALIDATION_FAILED`, ohne Angabe gilt 100;
     * ein `cursor` ohne die Form einer Kennung ist `SCHEMA_VALIDATION_FAILED`.
     */
    private fun limitsThePage(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        repeat(DEFAULT_LIMIT + 1) { create(admin, "n$it") }
        oracle(pagesOf(admin, ITEM, null).map { it.items.size } == listOf(DEFAULT_LIMIT, 1)) {
            "list ohne limit bildet nicht die Seiten zu 100 und 1 Objekt (Voreinstellung 100, SPEC-288)"
        }
        oracle(pagesOf(admin, ITEM, MAX_LIMIT).map { it.items.size } == listOf(DEFAULT_LIMIT + 1)) {
            "list mit limit $MAX_LIMIT weist ab oder verkürzt"
        }
        oracle(queries.list(admin, ITEM, null, 1).let { it.items.size == 1 && it.nextCursor != null }) {
            "list mit limit 1 bildet nicht eine Seite zu einem Objekt mit nextCursor"
        }
        for (limit in listOf(0, MAX_LIMIT + 1, -1)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit limit $limit") {
                queries.list(admin, ITEM, null, limit)
            }
        }
        for (cursor in listOf("", "x", "0000-0000", "00000000-0000-0000-0000-00000000000g")) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit cursor '$cursor'") {
                queries.list(admin, ITEM, cursor, null)
            }
        }
    }

    /**
     * Ohne `object.read` für den Typ ist `list` `ACCESS_DENIED`; ein Objekt, das der Principal nicht lesen darf, fehlt,
     * zählt weder gegen `limit` noch geht es in den Cursor ein, und `nextCursor` steht allein, wenn ein weiteres
     * lesbares Objekt folgt (SPEC-440 Nr. 4 b), SPEC-238 Nr. 3 c) (1) und (5)).
     */
    private fun listsWhatThePrincipalMayRead(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        (1L..5L).forEach { fixture.nextIds(lowId(it)); create(admin, "n$it") }
        val odd = fixture.principal(A, "odd", ObjectRights(readObjects = setOf(lowId(1), lowId(3), lowId(5))))
        val pages = pagesOf(odd, ITEM, 2)
        oracle(pages.map { page -> page.items.map { it.id } } == listOf(listOf(lowId(1), lowId(3)), listOf(lowId(5)))) {
            "list mit limit 2 für Recht an drei Objekten bildet nicht die Seiten [1, 3] und [5]: $pages"
        }
        oracle(pages.map { it.nextCursor } == listOf(lowId(3).toString(), null)) {
            "nextCursor nennt nicht das letzte lesbare Objekt der Seite, und nur dort, wo ein lesbares folgt"
        }
        val early = fixture.principal(A, "early", ObjectRights(readObjects = setOf(lowId(1), lowId(3))))
        val single = queries.list(early, ITEM, null, 2)
        oracle(single.items.map { it.id } == listOf(lowId(1), lowId(3)) && single.nextCursor == null) {
            "nextCursor steht, obwohl allein nicht lesbare Objekte folgen: $single"
        }
        val nobody = fixture.principal(A, "nobody", ObjectRights(readTypes = setOf(OTHER)))
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Recht am Typ") { queries.list(nobody, ITEM, null, null) }
        checksListAdmission(nobody)
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne jedes Recht") {
            queries.list(fixture.principal(A, "none", ObjectRights()), ITEM, null, null)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list eines Typs ohne Deklaration mit Recht") {
            queries.list(fixture.principal(A, "ghost", ObjectRights(readTypes = setOf(GHOST))), GHOST, null, null)
        }
    }

    private fun ObjectPortsSubject.checksListAdmission(nobody: SecurityContext) {
        for (invalidType in listOf("", "ITEM", "1item", "a".repeat(41))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit ungültiger Typkennung ohne Recht") {
                queries.list(nobody, invalidType, null, null)
            }
        }
        val boundary = "a".repeat(40)
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Recht für eine gültig geformte Typkennung mit 40 Zeichen") {
            queries.list(nobody, boundary, null, null)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Recht für einen nicht deklarierten Typ") {
            queries.list(nobody, GHOST, null, null)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Recht mit ungültigem cursor") {
            queries.list(nobody, ITEM, "x", null)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Recht mit ungültigem limit") {
            queries.list(nobody, ITEM, null, 0)
        }
    }
}
