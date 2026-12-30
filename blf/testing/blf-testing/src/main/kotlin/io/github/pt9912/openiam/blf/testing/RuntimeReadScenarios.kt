package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.RuleDependencies
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.PACKAGE
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.activeRules
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.dependencies
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.earlierRules
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.evaluation
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.full
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.id
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.query
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.text
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.validation
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.world
import java.util.UUID

/** Szenarien `BLR-SC-09` bis `BLR-SC-12` von `BusinessLogicRuntime`: Abhängigkeiten, Schreiben, Gleichheitsauswahl. */
internal object RuntimeReadScenarios {
    private const val MAX_LIMIT = 1000
    private const val DEFAULT_LIMIT = 100
    private const val OTHER_PACKAGE = "contract-package-b"
    private val high = UUID(Long.MIN_VALUE, 5L)
    private val higher = UUID(Long.MIN_VALUE, 6L)

    private fun RuntimeSubject.twoPackages() {
        world()
        fixture.installPackage(
            A,
            RuntimePackageSeed(
                OTHER_PACKAGE,
                listOf(RuntimeVersionSeed("1", listOf(RuntimeRuleSeed("b1", EffectKind.DECIDE, decision = "X",
                    explanation = "other")))),
                "1",
            ),
        )
    }

    /** Was die Spezifikation für eine Regel nennt: gelesen wird allein `FLAG` bei `FLAG_SET`, geschrieben `SET`. */
    private fun expected(packageId: String, version: String, rules: List<RuntimeRuleSeed>) =
        rules.sortedBy { it.ruleId }.map { rule ->
            val reads = if (rule.condition == RuleCondition.FLAG_SET) {
                listOf(AttributeRead(RuntimeWorld.TYPE, RuntimeWorld.FLAG, emptyList()))
            } else {
                emptyList()
            }
            val writes = rule.attributeId?.takeIf { rule.kind == EffectKind.SET_CALCULATED_ATTRIBUTE }
                ?.let { AttributeWrite(RuntimeWorld.TYPE, it) }
            RuleDependencies(packageId, version, rule.ruleId, reads, writes)
        }

    /** `analyzeDependencies`: Auswahl der Stände, Ordnung nach `packageId` und `ruleId`, `writes` allein bei `SET`. */
    fun analyzesDependencies(subject: RuntimeSubject) = with(subject) {
        twoPackages()
        val context = full()
        val active = expected(PACKAGE, "2", activeRules)
        val other = expected(OTHER_PACKAGE, "1", listOf(RuntimeRuleSeed("b1", EffectKind.DECIDE, decision = "X",
                    explanation = "other")))
        oracle(port.analyzeDependencies(context, dependencies()).rules == active + other) {
            "analyzeDependencies ohne packageId nennt nicht die Regeln aller aktiven Stände in der Ordnung"
        }
        oracle(port.analyzeDependencies(context, dependencies(PACKAGE)).rules == active) {
            "analyzeDependencies mit packageId nennt nicht allein die Regeln des aktiven Stands des Pakets"
        }
        val earlier = port.analyzeDependencies(context, dependencies(PACKAGE, "1")).rules
        oracle(earlier == expected(PACKAGE, "1", earlierRules)) {
            "analyzeDependencies mit einem früher aktivierten Stand nennt nicht dessen Regeln"
        }
        oracle(port.analyzeDependencies(context, dependencies(PACKAGE, "2")).rules == active) {
            "analyzeDependencies mit dem aktiven Stand nennt nicht dessen Regeln"
        }
        expectCode(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "analyzeDependencies mit einem nie aktiven Stand") {
            port.analyzeDependencies(context, dependencies(PACKAGE, "3"))
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "analyzeDependencies mit rulePackageVersion ohne packageId") {
            port.analyzeDependencies(context, dependencies(version = "2"))
        }
    }

    /** Keine Operation schreibt Zustand, Ereignis der Outbox oder Auftrag, auch die Simulation nicht. */
    fun writesNothing(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val before = fixture.writes(A) to fixture.writes(B)
        val flagged = mapOf(RuntimeWorld.FLAG to TypedValue.Bool(true))
        port.validate(context, validation(properties = flagged))
        port.validate(context, validation(objectId = id(1), properties = flagged))
        port.evaluate(context, evaluation())
        port.evaluate(context, evaluation(simulate = true, change = flagged))
        port.analyzeDependencies(context, dependencies())
        port.findByAttribute(context, query(text("r1"), fixture.schemaVersion()))
        oracle(fixture.writes(A) to fixture.writes(B) == before) {
            "eine Operation schreibt Zustand, Outbox oder Aufträge"
        }
    }

    private fun items(vararg entries: Pair<UUID, Long>) = entries.map { ObjectPageItem(it.first, it.second) }

    private fun RuntimeSubject.find(
        context: SecurityContext,
        value: String,
        limit: Int? = null,
        cursor: String? = null,
    ) =
        port.findByAttribute(context, query(text(value), fixture.schemaVersion(), limit = limit, cursor = cursor))

    private fun RuntimeSubject.pages(context: SecurityContext, limit: Int?): List<ObjectPage> {
        val pages = ArrayList<ObjectPage>()
        var cursor: String? = null
        do {
            val page = find(context, "r1", limit, cursor)
            pages += page
            cursor = page.nextCursor
            oracle(pages.size <= MAX_LIMIT + 2) { "die Seiten von findByAttribute enden nicht" }
        } while (cursor != null)
        return pages
    }

    /** Die Gleichheitsauswahl nennt Kennung und `version` der lesbaren Objekte des Mandanten, aufsteigend. */
    fun selectsByEquality(subject: RuntimeSubject) = with(subject) {
        world()
        val ids = listOf(higher to 1L, high to 2L, id(4) to 1L, id(3) to 7L, id(2) to 4L)
        for ((objectId, version) in ids) {
            fixture.seedObject(A, objectId, version, mapOf(RuntimeWorld.REF to text("r1")))
        }
        fixture.seedObject(A, id(6), 1L, mapOf(RuntimeWorld.REF to text("r2")))
        fixture.seedObject(A, id(8), 5L, mapOf(RuntimeWorld.KEY to text("k9")))
        fixture.seedObject(B, id(7), 1L, mapOf(RuntimeWorld.REF to text("r1")))
        val readable = setOf(id(1), id(3), high, id(6), id(7), id(8))
        val context = fixture.principal(A, "limited", readable)
        val expectedItems = items(id(1) to 3L, id(3) to 7L, high to 2L)
        oracle(pages(context, null) == listOf(ObjectPage(expectedItems, null))) {
            "findByAttribute nennt ${pages(context, null)} statt die lesbaren Objekte des Mandanten aufsteigend"
        }
        val byTwo = pages(context, 2)
        val expectedPages = listOf(
            ObjectPage(expectedItems.take(2), "${id(3)}"), ObjectPage(expectedItems.drop(2), null),
        )
        oracle(byTwo == expectedPages) {
            "findByAttribute mit limit 2 nennt $byTwo (nicht lesbare Objekte zählen nicht, nextCursor bei Folgendem)"
        }
        val byOne = pages(context, 1)
        oracle(byOne.map { it.nextCursor } == listOf("${id(1)}", "${id(3)}", null)) {
            "nextCursor bei limit 1 ist ${byOne.map { it.nextCursor }}; er nennt die Kennung des letzten Treffers"
        }
        oracle(find(context, "r1", cursor = "${id(1)}").items == expectedItems.drop(1)) {
            "findByAttribute ab dem Cursor nennt den Treffer des Cursors oder lässt einen folgenden aus"
        }
        oracle(find(context, "nope") == ObjectPage(emptyList(), null)) {
            "findByAttribute ohne Treffer nennt einen Eintrag"
        }
        oracle(find(context, "r2").items == items(id(6) to 1L)) {
            "findByAttribute nennt für r2 nicht allein das eine Objekt"
        }
        val byKey = port.findByAttribute(context, query(text("k9"), fixture.schemaVersion(), RuntimeWorld.KEY))
        oracle(byKey.items == items(id(8) to 5L)) {
            "findByAttribute über das eindeutige Attribut nennt ${byKey.items}"
        }
    }

    /**
     * Prüfreihenfolge nach SPEC-238 Nr. 3 c): Berechtigung, dann Attribut ohne Zusage (`QUERY_ATTRIBUTE_NOT_INDEXED`),
     * dann Eingabe; `limit` nach SPEC-288.
     */
    fun checksTheQuery(subject: RuntimeSubject) = with(subject) {
        world()
        for (number in 100L..100L + DEFAULT_LIMIT) {
            fixture.seedObject(A, id(number), 1L, mapOf(RuntimeWorld.REF to text("bulk")))
        }
        fixture.seedObject(A, id(250), 1L, mapOf(RuntimeWorld.NOTE to text("bulk")))
        val context = full()
        val schema = fixture.schemaVersion()
        val writes = fixture.writes(A)
        oracle(pages(context, null).size == 1) { "findByAttribute für r1 nennt mehr als ein Objekt" }
        oracle(sizes(context, "bulk", null) == listOf(DEFAULT_LIMIT, 1)) {
            "findByAttribute ohne limit bildet nicht die Seiten zu 100 und 1 Treffer (Voreinstellung 100)"
        }
        oracle(
            sizes(context, "bulk", MAX_LIMIT) == listOf(DEFAULT_LIMIT + 1) &&
                sizes(context, "bulk", 1).size == 101,
        ) {
            "findByAttribute mit limit 1000 oder 1 bildet nicht eine Seite bzw. eine Seite je Treffer"
        }
        val invalid = ErrorCode.SCHEMA_VALIDATION_FAILED
        for (limit in listOf(0, MAX_LIMIT + 1, -1)) {
            expectCode(invalid, "findByAttribute mit limit $limit") { find(context, "bulk", limit) }
        }
        expectCode(invalid, "findByAttribute mit cursor ohne Kennung") { find(context, "bulk", cursor = "not-a-uuid") }
        expectCode(invalid, "findByAttribute mit einem Wert falschen Typs") {
            port.findByAttribute(context, query(TypedValue.Bool(true), schema))
        }
        expectCode(invalid, "findByAttribute mit addressUse OTHER") {
            port.findByAttribute(context, query(text("bulk"), schema, addressUse = AddressUse.OTHER))
        }
        for (use in listOf(AddressUse.NONE, AddressUse.VALUE)) {
            port.findByAttribute(context, query(text("bulk"), schema, addressUse = use))
        }
        val blind = fixture.principal(A, "blind", (1L..200L).map(::id).toSet(), mayReadType = false)
        expectCode(ErrorCode.ACCESS_DENIED, "findByAttribute ohne Leseberechtigung für den Typ") { find(blind, "bulk") }
        expectCode(ErrorCode.ACCESS_DENIED, "findByAttribute ohne Leseberechtigung, limit 0 (Reihenfolge)") {
            find(blind, "bulk", 0)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "findByAttribute über ein nicht deklariertes Attribut") {
            port.findByAttribute(context, query(text("bulk"), schema, "undeclared"))
        }
        checksTheIndexRule(context, blind)
        oracle(fixture.writes(A) == writes) { "findByAttribute schreibt" }
    }

    /** `NOTE` hat keinen Index. Die Prüfung folgt Leserecht und Adressverwendung. */
    private fun RuntimeSubject.checksTheIndexRule(context: SecurityContext, blind: SecurityContext) {
        val schema = fixture.schemaVersion()
        val notIndexed = ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED
        fun byNote(
            caller: SecurityContext,
            value: TypedValue = text("bulk"),
            limit: Int? = null,
            cursor: String? = null,
            addressUse: AddressUse = AddressUse.NONE,
        ) = port.findByAttribute(caller, query(value, schema, RuntimeWorld.NOTE, limit, cursor, addressUse))
        expectCode(notIndexed, "findByAttribute über ein Attribut ohne Index") { byNote(context) }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "findByAttribute mit OTHER und ohne Index") {
            byNote(context, addressUse = AddressUse.OTHER)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "findByAttribute mit OTHER und ohne Index oder Typ-Leserecht") {
            byNote(blind, addressUse = AddressUse.OTHER)
        }
        expectCode(notIndexed, "findByAttribute ohne Index mit limit 0") { byNote(context, limit = 0) }
        expectCode(notIndexed, "findByAttribute ohne Index mit limit ${MAX_LIMIT + 1}") {
            byNote(context, limit = MAX_LIMIT + 1)
        }
        expectCode(notIndexed, "findByAttribute ohne Index mit cursor ohne Kennung") {
            byNote(context, cursor = "not-a-uuid")
        }
        expectCode(notIndexed, "findByAttribute ohne Index mit einem Wert falschen Typs") {
            byNote(context, TypedValue.Bool(true))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "findByAttribute ohne Index und ohne Leseberechtigung für den Typ") {
            byNote(blind)
        }
    }

    private fun RuntimeSubject.sizes(context: SecurityContext, value: String, limit: Int?): List<Int> {
        val sizes = ArrayList<Int>()
        var cursor: String? = null
        do {
            val page = find(context, value, limit, cursor)
            sizes += page.items.size
            cursor = page.nextCursor
            oracle(sizes.size <= 2 * MAX_LIMIT) { "die Seiten von findByAttribute enden nicht" }
        } while (cursor != null)
        return sizes
    }
}
