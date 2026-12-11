package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.checkPackage
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.time
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Lesen des Modellpakets über `PolicyModelCompiler.checkCandidate` (SPEC-388 Nr. 1 c)): Struktur nach SPEC-384 Nr. 1
 * und Nr. 2, Inhaltsprüfung nach SPEC-384 Nr. 3, Datei nach SPEC-463 und Ausdrücke nach SPEC-460. Beobachtet wird
 * allein der Bericht nach SPEC-387 Nr. 9 b).
 *
 * Grenze: Die Form des Feldpfads legt die Spezifikation nicht fest; die Fälle prüfen, dass er den Schlüssel des
 * verletzten Felds nennt und dessen Wert nicht. Bei einem Verstoß außerhalb einer einzelnen Regel ist die `ruleId`
 * nicht geprüft, weil die Spezifikation sie dort nicht festlegt (Spec-Lücke im Plan, §6).
 */
class ModelPackageReadTest {
    private fun withRule(bad: Map<String, Any>): ModelCheckReport = check(model(rules = listOf(readRule(), bad)))

    private fun readCondition(id: String, condition: Map<String, Any>) =
        rule(id, "object.read") + ("condition" to condition)

    private fun processRule(id: String = "proc", vararg actions: String = arrayOf("attribute.write")): Map<String, Any> =
        rule(id, *actions) + ("process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"))

    private val target = mapOf("typeId" to "org_unit", "condition" to op("eq", attr("target", "name"), text("oben")))

    /**
     * Ein Modell mit jedem Teil einer Regel nach SPEC-384 Nr. 1 und Nr. 2 a) bis g), geschützten Attributen mit `HIDE`
     * und `DENY`, `metadata` aus Zeichenketten (SPEC-463 Nr. 1 d)) und bekannten `schemaRefs` hat keinen Verstoß, und
     * sein Fall besteht.
     */
    @Test
    fun `gueltiges Modell mit jedem Regelteil hat keinen Verstoss`() {
        val rules = listOf(
            readRule(),
            rule("path_read", "object.read") + ("path" to listOf(
                step("document_unit"), step("org_unit_parent", repeat = "ONE_OR_MORE"),
                step("identity_unit", "REVERSE"),
            )),
            rule("attr_read", "attribute.read", "attribute.write") + mapOf(
                "attributes" to listOf("name"), "condition" to op("eq", attr("subject", "department"), text("review")),
            ),
            rule("relate_typed", "relation.create") + mapOf("relationTypes" to listOf("document_unit"), "target" to target),
            rule("relate_type", "relation.create") +
                mapOf("relationTypes" to listOf("document_unit"), "target" to mapOf("typeId" to "org_unit")),
            rule("relate_path", "relation.create") +
                ("target" to mapOf("path" to listOf(step("identity_unit", "REVERSE")))),
            rule("relate_cond", "relation.create") + mapOf(
                "relationTypes" to listOf("document_owner"),
                "target" to mapOf("condition" to op("eq", attr("target", "department"), text("review"))),
            ),
            rule("relate_any", "relation.delete") + ("target" to "ANY"),
            rule("block_delete", "relation.delete", effect = "PROHIBITION"),
            processRule("proc_write") + mapOf(
                "attributes" to listOf("name"), "condition" to op("eq", attr("resource", "name"), text("offen")),
            ),
            processRule("proc_relate", "relation.create", "relation.delete") + ("target" to target),
            rule("tenant_schema", "schema.read", "policy.model.simulate", resource = "TENANT") +
                ("condition" to op("containsItem", attr("call", "permissions"), text("schema"))),
        )
        val protected = listOf(
            mapOf("typeId" to "document", "attributeId" to "secret", "onDenied" to "HIDE"),
            mapOf("typeId" to "identity", "attributeId" to "alias", "onDenied" to "DENY"),
        )
        check(
            model(rules = rules, protected = protected),
            mapOf("metadata" to mapOf("author" to "team"), "schemaRefs" to listOf("document", "identity")),
        ).accepted()
    }

    /**
     * Ein Schritt mit `ZERO_OR_MORE` lässt den erreichten Typ stehen: Der folgende Schritt darf vom Typ davor ausgehen
     * (SPEC-384 Nr. 1 `PathStep`, Nr. 3 Schritte passend zu den Typen). Mit `ONCE` passt derselbe Schritt nicht.
     */
    @Test
    fun `ein Schritt ZERO_OR_MORE behaelt den Typ davor`() {
        fun path(repeat: String) = rule("zero_path", "object.read") +
            ("path" to listOf(step("document_unit", repeat = repeat), step("document_owner")))
        check(model(rules = listOf(readRule(), path("ZERO_OR_MORE")))).accepted()
        withRule(path("ONCE")).rejected("relation", "zero_path")
    }

    /**
     * Die Quellen nach SPEC-384 Nr. 2 d) mit ihren Typen nach SPEC-460 Nr. 3 b) und die Signaturen nach Nr. 6.
     * Grenze: `principal.principalId`, `principal.principalType` und `principal.systemRoles` fehlen, weil der
     * Ausdruck sie gegen SPEC-460 Nr. 3 b) nicht annimmt (Abweichung im Plan, §6).
     */
    @Test
    fun `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen`() {
        val at = "2026-01-01T00:00:00Z"
        val conditions = listOf(
            op("eq", attr("principal", "issuer"), text("i")),
            op("containsItem", attr("call", "permissions"), text("x")),
            op("ge", attr("call", "time"), time(at)),
            op("eq", attr("subject", "level"), integer("1")),
            op("eq", attr("resource", "open"), bool(true)),
            op("lt", attr("resource", "due"), time(at)),
            op("lt", attr("resource", "name"), text("m")),
            op("eq", attr("resource", "rank"), decimal("1.5")),
            op("lt", attr("resource", "rank"), attr("resource", "amount")),
            op("eq", op("add", attr("resource", "rank"), integer("1")), integer("2")),
            op("eq", op("min", attr("resource", "codes")), integer("1")),
            op("eq", op("coalesce", op("max", attr("resource", "rates")), decimal("1.5")), decimal("2.5")),
            op("eq", op("coalesce", attr("resource", "name"), text("x")), text("y")),
            op("exists", attr("resource", "name")),
            op("isNull", attr("resource", "rank")),
            op("and", op("not", op("ne", attr("resource", "name"), text("x"))), op("or", bool(true), bool(false))),
        )
        val rules = listOf(readRule()) + conditions.mapIndexed { i, condition -> readCondition("c$i", condition) }
        check(model(rules = rules)).accepted()
    }

    /**
     * Abweisung eines Ausdrucks ohne boolsches Ergebnis, mit unzulässiger Quelle oder mit Argumenten außerhalb der
     * Signaturen nach SPEC-460 Nr. 5 und Nr. 6 (SPEC-384 Nr. 2 d), Nr. 3); `target.*` steht allein in `target`
     * (Nr. 2 f)), ein pseudonymisiertes Attribut nicht im Vergleich mit einem Literal (SPEC-186 Nr. 5).
     */
    @Test
    fun `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen`() {
        val cases = mapOf(
            "kein BOOLEAN" to text("x"),
            "eq ungleicher Typen" to op("eq", attr("resource", "name"), integer("1")),
            "eq zweier Sammlungen" to op("eq", attr("call", "permissions"), attr("call", "permissions")),
            "lt über BOOLEAN" to op("lt", attr("resource", "open"), bool(true)),
            "lt ungleicher Typen" to op("lt", attr("resource", "name"), attr("resource", "due")),
            "and mit TEXT" to op("and", bool(true), text("x")),
            "not mit TEXT" to op("not", text("x")),
            "containsItem mit INTEGER" to op("containsItem", attr("call", "permissions"), integer("1")),
            "exists ohne attr" to op("exists", text("x")),
            "coalesce ungleicher Typen" to op("eq", op("coalesce", attr("resource", "name"), integer("1")), text("x")),
            "add über TEXT" to op("eq", op("add", attr("resource", "name"), integer("1")), integer("1")),
            "principal.name ist keine Quelle, obwohl document name führt" to op("eq", attr("principal", "name"), text("x")),
            "unbekanntes Attribut der Identität" to op("eq", attr("subject", "nope"), text("x")),
            "unbekanntes Attribut der Ressource" to op("eq", attr("resource", "nope"), text("x")),
            "target außerhalb von target" to op("eq", attr("target", "name"), text("x")),
            "pseudonymisiert gegen Literal" to op("eq", attr("resource", "secret"), text("x")),
        )
        for ((name, condition) in cases) {
            withRule(readCondition("bad", condition)).also { report ->
                runCatching { report.rejected("condition", "bad") }.onFailure { throw AssertionError(name, it) }
            }
        }
    }

    /**
     * Ein Ausdruck mit einer Funktion außerhalb der geschlossenen Mengen von SPEC-186 Nr. 2 und Nr. 3 ist ein Verstoß
     * (SPEC-384 Nr. 3, Nr. 2 d)), auch als Argument eines zulässigen Operators.
     *
     * Grenze: Eine Funktion aus SPEC-186 Nr. 2 außerhalb der Teilmenge, die der Code im Modell liest, ist nicht
     * geprüft (Abweichung im Plan, §6).
     */
    @Test
    fun `Ausdruck mit unzulaessiger Funktion wird mit Regel abgewiesen`() {
        val cases = mapOf(
            "oben" to op("matches", attr("resource", "name"), text("a")),
            "als Argument" to op("and", bool(true), op("matches", attr("resource", "name"), text("a"))),
        )
        for ((name, condition) in cases) {
            withRule(readCondition("bad", condition)).also { report ->
                runCatching { report.rejected("condition", "bad") }.onFailure { throw AssertionError(name, it) }
            }
        }
    }

    /**
     * Die Tiefe eines Knotens ist 1 plus die seines tiefsten Arguments (SPEC-460 Nr. 11); ein Ausdruck tiefer als
     * `MAX_EXPRESSION_DEPTH` = 32 (SPEC-006) ist ein Verstoß (SPEC-384 Nr. 3), einer mit genau dieser Tiefe nicht.
     */
    @Test
    fun `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen`() {
        val maxExpressionDepth = 32
        fun nested(depth: Int): Map<String, Any> =
            (2..depth).fold<Int, Map<String, Any>>(bool(true)) { inner, _ -> op("not", inner) }
        check(model(rules = listOf(readRule(), readCondition("deep", nested(maxExpressionDepth))))).accepted()
        withRule(readCondition("bad", nested(maxExpressionDepth + 1))).rejected("condition", "bad")
    }

    /** `resource.*` ist bei der Ressource `TENANT` ein Verstoß (SPEC-384 Nr. 3). */
    @Test
    fun `resource-Attribut bei TENANT wird abgewiesen`() {
        withRule(
            rule("bad", "schema.read", resource = "TENANT") +
                ("condition" to op("eq", attr("resource", "name"), text("x"))),
        ).rejected("condition", "bad")
    }

    /** Ein Paket mit `policyModel` führt weder `rules` noch `processes` noch `segregationRules` (SPEC-027, SPEC-384 Nr. 1). */
    @Test
    fun `Modellpaket mit Regeln Prozessen oder Funktionstrennung wird abgewiesen`() {
        for (key in listOf("rules", "processes", "segregationRules")) {
            check(model(), mapOf(key to emptyList<Any>())).rejected(key, value = null)
        }
    }

    /** Ein unbekanntes Feld ist an jeder Stelle des Modells ein Verstoß mit seinem Pfad (SPEC-463 Nr. 2). */
    @Test
    fun `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen`() {
        val extra = "extra" to "x"
        check(model(), mapOf(extra)).rejected("extra")
        check(model() + extra).rejected("extra")
        withRule(readRule() + ("ruleId" to "bad") + extra).rejected("extra", "bad")
        withRule(rule("bad", "object.read", resource = typed("document") + extra)).rejected("extra", "bad")
        withRule(rule("bad", "relation.create") + ("target" to target + extra)).rejected("extra", "bad")
        withRule(rule("bad", "object.read") + ("path" to listOf(step("document_owner") + extra)))
            .rejected("extra", "bad")
        withRule(rule("bad", "attribute.write") + ("process" to mapOf("packageId" to "p", "definitionId" to "d", extra)))
            .rejected("extra", "bad")
        check(model(protected = listOf(mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "DENY", extra))))
            .rejected("extra")
    }

    /** `metadata` ist ein Objekt aus Zeichenketten (SPEC-463 Nr. 1 d)); `schemaRefs` nennt bekannte Typen (SPEC-384 Nr. 3). */
    @Test
    fun `metadata und schemaRefs folgen ihrer Form`() {
        check(model(), mapOf("metadata" to mapOf("author" to true))).rejected("author")
        check(model(), mapOf("metadata" to "team")).rejected("metadata", value = "team")
        check(model(), mapOf("schemaRefs" to listOf("nope"))).rejected("schemaRefs", value = "nope")
        check(model(), mapOf("schemaRefs" to "document")).rejected("schemaRefs")
    }

    /**
     * Jedes Feld, das die Struktur in SPEC-463 Nr. 1 bzw. SPEC-384 Nr. 1 ohne `?` führt, fehlt einzeln und ist ein
     * Verstoß mit seinem Schlüssel im Feldpfad: der Kopf der Datei (SPEC-463 Nr. 1), `policyModel` mit `rules` und
     * `protectedAttributes`, ein geschütztes Attribut, eine Regel mit `resource.typeId`, ein Pfadschritt und `process`
     * (SPEC-384 Nr. 1). In einer Regel nennt
     * der Verstoß ihre `ruleId` (Nr. 3), außer wenn `ruleId` selbst fehlt.
     * Grenze: `testCases` fehlt in keinem Fall, weil der Code es gegen die Struktur optional liest (Abweichung im Plan,
     * §6).
     */
    @Test
    fun `jedes Pflichtfeld des Modells fehlt und wird abgewiesen`() {
        fun missing(key: String, report: ModelCheckReport, ruleId: String? = null) =
            runCatching { report.rejected(key, ruleId) }.onFailure { throw AssertionError(key, it) }
        val pkg = mapOf("formatVersion" to "1", "packageId" to "model", "version" to "1", "policyModel" to model())
        for (key in pkg.keys) missing(key, checkPackage(pkg - key))
        for (key in listOf("rules", "protectedAttributes")) missing(key, check(model() - key))
        val entry = mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE")
        for (key in entry.keys) missing(key, check(model(protected = listOf(entry - key))))
        val full = rule("bad", "object.read")
        missing("ruleId", withRule(full - "ruleId"))
        for (key in listOf("effect", "actions", "resource")) missing(key, withRule(full - key), "bad")
        missing("typeId", withRule(rule("bad", "object.read", resource = emptyMap<String, Any>())), "bad")
        val step = step("document_owner")
        for (key in step.keys) missing(key, withRule(full + ("path" to listOf(step - key))), "bad")
        val process = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        for (key in process.keys) {
            missing(key, withRule(rule("bad", "attribute.write") + ("process" to process - key)), "bad")
        }
    }

    /** Eine doppelte `ruleId` ist ein Verstoß (SPEC-384 Nr. 3). Welche `ruleId` er nennt, legt die Spezifikation nicht fest. */
    @Test
    fun `doppelte ruleId wird abgewiesen`() {
        val report = check(model(rules = listOf(readRule(), readRule())))
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, report.contentErrors.single().code)
    }

    /** `effect` ist `ALLOWANCE` oder `PROHIBITION`, `resource` `TENANT` oder `{ typeId }` mit bekanntem Typ (SPEC-384 Nr. 1, Nr. 3). */
    @Test
    fun `Wirkung und Ressource ausserhalb der Struktur werden abgewiesen`() {
        withRule(rule("bad", "object.read", effect = "MAYBE")).rejected("effect", "bad", "MAYBE")
        withRule(rule("bad", "object.read", resource = "ALL")).rejected("resource", "bad", "ALL")
        withRule(rule("bad", "object.read", resource = typed("nope"))).rejected("typeId", "bad", "nope")
    }

    /** Eine Aktion außerhalb von SPEC-383 und eine, die nicht zur Ressource passt, ist ein Verstoß (SPEC-384 Nr. 3). */
    @Test
    fun `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen`() {
        withRule(rule("bad", "object.frobnicate")).rejected("actions", "bad", "frobnicate")
        withRule(rule("bad", "schema.read")).rejected("actions", "bad", "schema")
        withRule(rule("bad", "object.read", resource = "TENANT")).rejected("actions", "bad", "object.read")
    }

    /** `attributes` allein bei Regeln für `attribute.*`, mit bekannten Attributen (SPEC-384 Nr. 2 e), Nr. 3). */
    @Test
    fun `attributes ausserhalb von attribute-Regeln oder unbekannt wird abgewiesen`() {
        val names = "attributes" to listOf("name")
        withRule(rule("bad", "object.read") + names).rejected("attributes", "bad")
        withRule(rule("bad", "attribute.read", "object.read") + names).rejected("attributes", "bad")
        withRule(rule("bad", "attribute.read") + ("attributes" to listOf("nope"))).rejected("attributes", "bad", "nope")
    }

    /** `permission` ist ein Name nach SPEC-308 Nr. 1 a): `[A-Za-z0-9_.:-]` mit 1 bis 128 Zeichen (SPEC-384 Nr. 2 a)). */
    @Test
    fun `permission folgt dem Namensmuster bis 128 Zeichen`() {
        fun withPermission(name: String) = withRule(rule("named", "object.read") + ("permission" to name))
        assertEquals(emptyList<Any>(), withPermission("A".repeat(128)).contentErrors)
        assertEquals(emptyList<Any>(), withPermission("aZ09_.:-").contentErrors)
        withPermission("A".repeat(129)).rejected("permission", "named")
        withPermission("").rejected("permission", "named")
        withPermission("a b").rejected("permission", "named", "a b")
    }

    /**
     * `relationTypes` allein bei `relation.*` mit einer Relationsart des Ressourcentyps (SPEC-384 Nr. 2 e), Nr. 3).
     */
    @Test
    fun `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen`() {
        val any = "target" to "ANY"
        withRule(rule("bad", "object.read") + ("relationTypes" to listOf("document_unit"))).rejected("relationTypes", "bad")
        withRule(rule("bad", "relation.create", "object.read") + ("relationTypes" to listOf("document_unit")))
            .rejected("relationTypes", "bad")
        withRule(rule("bad", "relation.create") + any + ("relationTypes" to listOf("org_unit_parent")))
            .rejected("relationTypes", "bad", "org_unit_parent")
        withRule(rule("bad", "relation.create") + any + ("relationTypes" to listOf("nope")))
            .rejected("relationTypes", "bad", "nope")
    }

    /**
     * Ziel einer Relationsregel (SPEC-384 Nr. 2 f), Nr. 3): Einer Erlaubnis für `relation.*`, auch neben anderen
     * Aktionen, ohne `target` oder mit
     * leerem `target` (kein `typeId`, kein nicht leerer `path`, keine `condition`) fehlt das Ziel
     * (`POLICY_RELATION_TARGET_MISSING` mit `ruleId`); ein Verbot mit leerem `target` ist `RULE_PACKAGE_REJECTED`, ein
     * Verbot ohne `target` gilt für jedes. `target` steht allein bei `relation.*`.
     */
    @Test
    fun `Ziel einer Relationsregel fehlt leer oder unpassend`() {
        val missing = ErrorCode.POLICY_RELATION_TARGET_MISSING
        withRule(rule("bad", "relation.create")).rejected("target", "bad", code = missing)
        withRule(rule("bad", "relation.create", "object.read")).rejected("target", "bad", code = missing)
        withRule(rule("bad", "relation.create") + ("target" to emptyMap<String, Any>()))
            .rejected("target", "bad", code = missing)
        withRule(rule("bad", "relation.create") + ("target" to mapOf("path" to emptyList<Any>())))
            .rejected("target", "bad", code = missing)
        withRule(rule("bad", "relation.create", effect = "PROHIBITION") + ("target" to emptyMap<String, Any>()))
            .rejected("target", "bad")
        assertEquals(emptyList<Any>(), withRule(rule("deny", "relation.create", effect = "PROHIBITION")).contentErrors)
        withRule(rule("bad", "object.read") + ("target" to "ANY")).rejected("target", "bad")
        withRule(rule("bad", "relation.create", "object.read") + ("target" to "ANY")).rejected("target", "bad")
        withRule(rule("bad", "relation.create") + ("target" to mapOf("typeId" to "nope"))).rejected("typeId", "bad", "nope")
        withRule(rule("bad", "relation.create") + ("target" to mapOf("condition" to text("x"))))
            .rejected("condition", "bad")
    }

    /**
     * Ein Pfad, dessen Schritte nicht zu den Typen passen, der nicht bei `identity` endet, eine unbekannte
     * Relation, `role_assignment`, `account_of`, `path` bei `TENANT` und eine Richtung oder Wiederholung außerhalb der
     * Struktur sind Verstöße (SPEC-384 Nr. 1, Nr. 2 c), Nr. 3).
     */
    @Test
    fun `Pfad ausserhalb der Typen und Relationen wird abgewiesen`() {
        fun path(vararg steps: Map<String, Any>, resource: Any = typed("document")) =
            withRule(rule("bad", if (resource == "TENANT") "schema.read" else "object.read", resource = resource) +
                ("path" to steps.toList()))
        path(step("document_unit")).rejected("path", "bad")
        path(step("org_unit_parent"), step("identity_unit", "REVERSE")).rejected("relation", "bad", "org_unit_parent")
        path(step("nope")).rejected("relation", "bad", "nope")
        path(step("role_assignment", "REVERSE"), resource = typed("role")).rejected("relation", "bad", "role_assignment")
        path(step("account_of"), resource = typed("account")).rejected("relation", "bad", "account_of")
        path(step("identity_unit", "REVERSE"), resource = "TENANT").rejected("relation", "bad")
        path(step("document_owner", "SIDEWAYS")).rejected("direction", "bad", "SIDEWAYS")
        path(step("document_owner", repeat = "TWICE")).rejected("repeat", "bad", "TWICE")
    }

    /**
     * Eine Regel mit `process` steht allein bei `attribute.write`, `relation.create` und `relation.delete` mit
     * `{ typeId }`, ohne `permission` und `path`; `condition` liest allein `resource.*`, `target` allein `target.*`
     * (SPEC-384 Nr. 2 g), Nr. 3). Jede Abweichung wird mit der Regel abgewiesen.
     */
    @Test
    fun `Prozessregel ausserhalb von Nr 2 g wird abgewiesen`() {
        val subject = op("eq", attr("subject", "department"), text("x"))
        val resource = op("eq", attr("resource", "name"), text("x"))
        val cases = mapOf(
            "TENANT" to processRule("bad", "schema.read") - "resource" + ("resource" to "TENANT"),
            "object.read" to processRule("bad", "object.read"),
            "gemischte Aktionen" to processRule("bad", "attribute.write", "object.read"),
            "permission" to processRule("bad") + ("permission" to "p"),
            "path" to processRule("bad") + ("path" to listOf(step("document_owner"))),
            "Pfad im Ziel" to processRule("bad", "relation.create") +
                ("target" to mapOf("path" to listOf(step("identity_unit", "REVERSE")))),
            "Bedingung über subject" to processRule("bad") + ("condition" to subject),
            "Bedingung über call" to processRule("bad") +
                ("condition" to op("ge", attr("call", "time"), time("2026-01-01T00:00:00Z"))),
            "subject in and" to processRule("bad") + ("condition" to op("and", resource, subject)),
            "Ziel liest resource" to processRule("bad", "relation.create") +
                ("target" to mapOf("typeId" to "org_unit", "condition" to resource)),
        )
        for ((name, bad) in cases) {
            runCatching { withRule(bad).rejected("process", "bad") }.onFailure { throw AssertionError(name, it) }
        }
    }

    /** `process.packageId` ist eine Paketkennung nach SPEC-463 Nr. 1 a): `[A-Za-z0-9._-]` mit 1 bis 64 Zeichen. */
    @Test
    fun `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen`() {
        fun withPackage(id: String) =
            withRule(rule("proc", "attribute.write") + ("process" to mapOf("packageId" to id, "definitionId" to "approve")))
        assertEquals(emptyList<Any>(), withPackage("a".repeat(64)).contentErrors)
        assertEquals(emptyList<Any>(), withPackage("Az09._-").contentErrors)
        withPackage("a".repeat(65)).rejected("packageId", "proc")
        withPackage("a b").rejected("packageId", "proc", "a b")
        withPackage("").rejected("packageId", "proc")
    }

    /**
     * `protectedAttributes` nennt bekannte Typ- und Attributkennungen und `onDenied` `HIDE` oder `DENY` (SPEC-384 Nr. 1,
     * Nr. 3); `onDenied` ist Pflicht.
     * Grenze: Beim unbekannten Typ nennt der Feldpfad den Eintrag, nicht `typeId`; die Form legt die Spezifikation
     * nicht fest (Spec-Lücke im Plan, §6).
     */
    @Test
    fun `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen`() {
        fun withProtected(entry: Map<String, Any>) = check(model(protected = listOf(entry)))
        val valid = mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE")
        assertEquals(emptyList<Any>(), withProtected(valid).contentErrors)
        withProtected(valid + ("typeId" to "nope")).rejected("protectedAttributes", value = "nope")
        withProtected(valid + ("attributeId" to "nope")).rejected("attributeId", value = "nope")
        withProtected(valid + ("onDenied" to "ALLOW")).rejected("onDenied", value = "ALLOW")
        withProtected(valid - "onDenied").rejected("onDenied")
    }
}
