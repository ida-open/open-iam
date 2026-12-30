package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.checkContent
import io.github.pt9912.openiam.blf.policy.ModelFixture.checkPackage
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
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
 * allein der Bericht nach SPEC-387 Nr. 9 b): je Verstoß Code, Feldpfad nach (1) und `ruleId` nach (2).
 *
 * @spec SPEC-388 Nr. 1 c) Bericht der Inhaltsprüfung aus checkCandidate
 */
class ModelPackageReadTest {
    private fun withRule(bad: Map<String, Any>): ModelCheckReport = check(model(rules = listOf(readRule(), bad)))

    private fun readCondition(id: String, condition: Map<String, Any>) =
        rule(id, "object.read") + ("condition" to condition)

    private fun processRule(id: String = "proc", vararg actions: String = arrayOf("attribute.write")): Map<String, Any> =
        rule(id, *actions) + ("process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"))

    /** @spec SPEC-460 Nr. 2 */
    @Test
    fun `Regelresultate sind in Modellbedingungen auch als Argument unzulässig`() {
        val expression = op("not", mapOf("op" to "result", "stepId" to "r1"))
        withRule(readCondition("bad", expression)).rejected("$RULE.condition.args[0].op", "bad")
    }

    private val target = mapOf("typeId" to "org_unit", "condition" to op("eq", attr("target", "name"), text("oben")))

    /**
     * Ein Modell mit jedem Teil einer Regel nach SPEC-384 Nr. 1 und Nr. 2 a) bis g), geschützten Attributen mit `HIDE`
     * und `DENY`, `metadata` aus Zeichenketten (SPEC-463 Nr. 1 d)) und bekannten `schemaRefs` hat keinen Verstoß, und
     * sein Fall besteht.
     *
     * @spec SPEC-384 Nr. 1 und 2 Annahme der im gültigen Paket ausgefüllten Regelteile
     * @spec SPEC-463 Nr. 1 d) Annahme von metadata als Objekt aus Zeichenketten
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
     *
     * @spec SPEC-384 Nr. 1 und 3
     */
    @Test
    fun `ein Schritt ZERO_OR_MORE behaelt den Typ davor`() {
        fun path(repeat: String) = rule("zero_path", "object.read") +
            ("path" to listOf(step("document_unit", repeat = repeat), step("document_owner")))
        check(model(rules = listOf(readRule(), path("ZERO_OR_MORE")))).accepted()
        withRule(path("ONCE")).rejected("$RULE.path[1].relation", "zero_path")
    }

    /**
     * Die Quellen nach SPEC-384 Nr. 2 d) mit ihren Typen nach SPEC-460 Nr. 3 b) und die Signaturen nach Nr. 6.
     *
     * @spec SPEC-384 Nr. 2 d) Annahme der im Aufbau vertretenen Quellen
     * @spec SPEC-460 Nr. 3 b) und Nr. 6 Annahme der im Aufbau vertretenen Quellen und Signaturen
     */
    @Test
    fun `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen`() {
        val at = "2026-01-01T00:00:00Z"
        val conditions = listOf(
            op("eq", attr("principal", "issuer"), text("i")),
            op("eq", attr("principal", "principalId"), text("user")),
            op("eq", attr("principal", "principalType"), text("USER")),
            op("containsItem", attr("principal", "systemRoles"), text("security-officer")),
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
     * (Nr. 2 f)), ein pseudonymisiertes Attribut nicht im Vergleich mit einem Literal (SPEC-186 Nr. 5). Der Feldpfad
     * nennt bei `add` das Argument, dessen Typ nicht passt, bei jeder anderen Funktion ihren Knoten und bei `attr`
     * dessen Knoten (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-460 Nr. 5 und 6
     * @spec SPEC-384 Nr. 2 d) und f), Nr. 3
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen`() {
        val node = "$RULE.condition"
        val first = "$node.args[0]"
        val cases = mapOf(
            "kein BOOLEAN" to (text("x") to node),
            "eq ungleicher Typen" to (op("eq", attr("resource", "name"), integer("1")) to node),
            "eq zweier Sammlungen" to (op("eq", attr("call", "permissions"), attr("call", "permissions")) to node),
            "lt über BOOLEAN" to (op("lt", attr("resource", "open"), bool(true)) to node),
            "lt ungleicher Typen" to (op("lt", attr("resource", "name"), attr("resource", "due")) to node),
            "and mit TEXT" to (op("and", bool(true), text("x")) to node),
            "not mit TEXT" to (op("not", text("x")) to node),
            "containsItem mit INTEGER" to (op("containsItem", attr("call", "permissions"), integer("1")) to node),
            "exists ohne attr" to (op("exists", text("x")) to node),
            "coalesce ungleicher Typen" to
                (op("eq", op("coalesce", attr("resource", "name"), integer("1")), text("x")) to first),
            "add über TEXT" to
                (op("eq", op("add", attr("resource", "name"), integer("1")), integer("1")) to "$first.args[0]"),
            "principal.name ist keine Quelle, obwohl document name führt" to
                (op("eq", attr("principal", "name"), text("x")) to first),
            "unbekanntes Attribut der Identität" to (op("eq", attr("subject", "nope"), text("x")) to first),
            "unbekanntes Attribut der Ressource" to (op("eq", attr("resource", "nope"), text("x")) to first),
            "target außerhalb von target" to (op("eq", attr("target", "name"), text("x")) to first),
            "pseudonymisiert gegen Literal" to (op("eq", attr("resource", "secret"), text("x")) to first),
        )
        for ((name, case) in cases) {
            val (condition, path) = case
            withRule(readCondition("bad", condition)).also { report ->
                runCatching { report.rejected(path, "bad") }.onFailure { throw AssertionError(name, it) }
            }
        }
    }

    /**
     * Ein Ausdruck mit einer Funktion außerhalb der geschlossenen Mengen von SPEC-186 Nr. 2 und Nr. 3 ist ein Verstoß
     * (SPEC-384 Nr. 3, Nr. 2 d)), auch als Argument eines zulässigen Operators; der Feldpfad nennt `op` ihres Knotens
     * (SPEC-387 Nr. 9 b) (1)).
     *
     * Grenze: Eine Funktion aus SPEC-186 Nr. 2 außerhalb der Teilmenge, die der Code im Modell liest, ist nicht
     * geprüft (Abweichung im Plan, §6).
     *
     * @spec SPEC-186 Nr. 2 und 3
     * @spec SPEC-384 Nr. 2 d) und Nr. 3
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Ausdruck mit unzulaessiger Funktion wird mit Regel abgewiesen`() {
        val cases = mapOf(
            "oben" to (op("matches", attr("resource", "name"), text("a")) to "$RULE.condition.op"),
            "als Argument" to (op("and", bool(true), op("matches", attr("resource", "name"), text("a"))) to
                "$RULE.condition.args[1].op"),
        )
        for ((name, case) in cases) {
            val (condition, path) = case
            withRule(readCondition("bad", condition)).also { report ->
                runCatching { report.rejected(path, "bad") }.onFailure { throw AssertionError(name, it) }
            }
        }
    }

    /**
     * Die Tiefe eines Knotens ist 1 plus die seines tiefsten Arguments (SPEC-460 Nr. 11); ein Ausdruck tiefer als
     * `MAX_EXPRESSION_DEPTH` = 32 (SPEC-006) ist ein Verstoß (SPEC-384 Nr. 3), einer mit genau dieser Tiefe nicht. Der
     * Feldpfad nennt den ersten Knoten jenseits dieser Tiefe (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-460 Nr. 11
     * @spec SPEC-006 MAX_EXPRESSION_DEPTH
     * @spec SPEC-384 Nr. 3
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen`() {
        val maxExpressionDepth = 32
        fun nested(depth: Int): Map<String, Any> =
            (2..depth).fold<Int, Map<String, Any>>(bool(true)) { inner, _ -> op("not", inner) }
        check(model(rules = listOf(readRule(), readCondition("deep", nested(maxExpressionDepth))))).accepted()
        withRule(readCondition("bad", nested(maxExpressionDepth + 1)))
            .rejected("$RULE.condition" + ".args[0]".repeat(maxExpressionDepth), "bad")
    }

    /**
     * `resource.*` ist bei der Ressource `TENANT` ein Verstoß am Knoten der Quelle (SPEC-384 Nr. 3, SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 3
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `resource-Attribut bei TENANT wird abgewiesen`() {
        withRule(
            rule("bad", "schema.read", resource = "TENANT") +
                ("condition" to op("eq", attr("resource", "name"), text("x"))),
        ).rejected("$RULE.condition.args[0]", "bad")
    }

    /**
     * Ein Paket mit `policyModel` führt weder `rules` noch `processes` noch `segregationRules` (SPEC-027, SPEC-384 Nr. 1).
     *
     * @spec SPEC-027 Ausschluss anderer Inhaltsarten im Modellpaket
     * @spec SPEC-384 Nr. 1
     */
    @Test
    fun `Modellpaket mit Regeln Prozessen oder Funktionstrennung wird abgewiesen`() {
        for (key in listOf("rules", "processes", "segregationRules")) {
            check(model(), mapOf(key to emptyList<Any>())).rejected("$.$key")
        }
    }

    /**
     * Ein unbekanntes Feld ist an jeder Stelle des Modells ein Verstoß mit seinem Pfad (SPEC-463 Nr. 2).
     *
     * @spec SPEC-463 Nr. 2
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen`() {
        val extra = "extra" to "x"
        check(model(), mapOf(extra)).rejected("$.extra")
        check(model() + extra).rejected("$.policyModel.extra")
        withRule(readRule() + ("ruleId" to "bad") + extra).rejected("$RULE.extra", "bad")
        withRule(rule("bad", "object.read", resource = typed("document") + extra)).rejected("$RULE.resource.extra", "bad")
        withRule(rule("bad", "relation.create") + ("target" to target + extra)).rejected("$RULE.target.extra", "bad")
        withRule(rule("bad", "object.read") + ("path" to listOf(step("document_owner") + extra)))
            .rejected("$RULE.path[0].extra", "bad")
        withRule(rule("bad", "attribute.write") + ("process" to mapOf("packageId" to "p", "definitionId" to "d", extra)))
            .rejected("$RULE.process.extra", "bad")
        check(model(protected = listOf(mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "DENY", extra))))
            .rejected("$.policyModel.protectedAttributes[0].extra")
    }

    /**
     * `metadata` ist ein Objekt aus Zeichenketten (SPEC-463 Nr. 1 d)); `schemaRefs` nennt bekannte Typen (SPEC-384 Nr. 3).
     *
     * @spec SPEC-463 Nr. 1 d)
     * @spec SPEC-384 Nr. 3
     */
    @Test
    fun `metadata und schemaRefs folgen ihrer Form`() {
        check(model(), mapOf("metadata" to mapOf("author" to true))).rejected("$.metadata.author")
        check(model(), mapOf("metadata" to "team")).rejected("$.metadata")
        check(model(), mapOf("schemaRefs" to listOf("document", "nope"))).rejected("$.schemaRefs[1]")
        check(model(), mapOf("schemaRefs" to "document")).rejected("$.schemaRefs")
    }

    /**
     * Jedes Feld, das die Struktur in SPEC-463 Nr. 1 bzw. SPEC-384 Nr. 1 ohne `?` führt, fehlt einzeln und ist ein
     * Verstoß, dessen Feldpfad das fehlende Feld nennt, auch einen Behälter (SPEC-387 Nr. 9 b) (1)): der Kopf der Datei
     * (SPEC-463 Nr. 1), `policyModel` mit `rules`, `protectedAttributes` und `testCases`, ein geschütztes Attribut,
     * eine Regel mit `resource.typeId`, ein Pfadschritt und `process` (SPEC-384 Nr. 1). In einer Regel nennt der
     * Verstoß ihre `ruleId`, außer wenn `ruleId` selbst fehlt, außerhalb einer Regel keine (SPEC-387 Nr. 9 b) (2)).
     * Der Bericht nennt allein das fehlende Feld (SPEC-387 Nr. 9 b) (4)).
     *
     * @spec SPEC-384 Nr. 1
     * @spec SPEC-463 Nr. 1
     * @spec SPEC-387 Nr. 9 b) (1), (2) und (4)
     */
    @Test
    fun `jedes Pflichtfeld des Modells fehlt und wird abgewiesen`() {
        fun missing(path: String, report: ModelCheckReport, ruleId: String? = null) =
            runCatching { report.rejected(path, ruleId) }.onFailure { throw AssertionError(path, it) }
        val pkg = mapOf("formatVersion" to "1", "packageId" to "model", "version" to "1", "policyModel" to model())
        for (key in pkg.keys) missing("$.$key", checkPackage(pkg - key))
        for (key in listOf("rules", "protectedAttributes", "testCases")) missing("$.policyModel.$key", check(model() - key))
        val entry = mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE")
        for (key in entry.keys) {
            missing("$.policyModel.protectedAttributes[0].$key", check(model(protected = listOf(entry - key))))
        }
        val full = rule("bad", "object.read")
        missing("$RULE.ruleId", withRule(full - "ruleId"))
        for (key in listOf("effect", "actions", "resource")) missing("$RULE.$key", withRule(full - key), "bad")
        missing("$RULE.resource.typeId", withRule(rule("bad", "object.read", resource = emptyMap<String, Any>())), "bad")
        val step = step("document_owner")
        for (key in step.keys) missing("$RULE.path[0].$key", withRule(full + ("path" to listOf(step - key))), "bad")
        val process = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        for (key in process.keys) {
            missing("$RULE.process.$key", withRule(rule("bad", "attribute.write") + ("process" to process - key)), "bad")
        }
    }

    /**
     * Eine doppelte `ruleId` ist ein Verstoß (SPEC-384 Nr. 3); er nennt die doppelte Kennung und den Feldpfad ihres
     * späteren Vorkommens (SPEC-387 Nr. 9 b) (1) und (2)).
     *
     * @spec SPEC-384 Nr. 3
     * @spec SPEC-387 Nr. 9 b) (1) und (2)
     */
    @Test
    fun `doppelte ruleId nennt die Kennung an ihrem spaeteren Vorkommen`() {
        val other = rule("other", "object.read")
        check(model(rules = listOf(readRule(), other, readRule())))
            .rejected("$.policyModel.rules[2].ruleId", "read_doc")
    }

    /**
     * Ohne `ruleId` als Zeichenkette nennt ein Verstoß keine Regel: an `$.policyModel.rules` selbst, an einem Eintrag
     * von `rules`, der kein Objekt ist, und an einer `ruleId`, die keine Zeichenkette ist (SPEC-387 Nr. 9 b) (2)).
     *
     * @spec SPEC-387 Nr. 9 b) (2)
     */
    @Test
    fun `ein Verstoss ohne ruleId als Zeichenkette nennt keine Regel`() {
        check(model() + ("rules" to readRule())).rejected("$.policyModel.rules")
        check(model() + ("rules" to listOf(readRule(), "x"))).rejected(RULE)
        withRule(rule("bad", "object.read") + ("ruleId" to listOf("bad"))).rejected("$RULE.ruleId")
    }

    /**
     * `effect` ist `ALLOWANCE` oder `PROHIBITION`, `resource` `TENANT` oder `{ typeId }` mit bekanntem Typ (SPEC-384 Nr. 1, Nr. 3).
     *
     * @spec SPEC-384 Nr. 1 und 3
     */
    @Test
    fun `Wirkung und Ressource ausserhalb der Struktur werden abgewiesen`() {
        withRule(rule("bad", "object.read", effect = "MAYBE")).rejected("$RULE.effect", "bad")
        withRule(rule("bad", "object.read", resource = "ALL")).rejected("$RULE.resource", "bad")
        withRule(rule("bad", "object.read", resource = typed("nope"))).rejected("$RULE.resource.typeId", "bad")
    }

    /**
     * Eine Aktion außerhalb von SPEC-383 und eine, die nicht zur Ressource passt, ist ein Verstoß (SPEC-384 Nr. 3).
     *
     * @spec SPEC-383 Aktionen und ihre Ressourcen
     * @spec SPEC-384 Nr. 3
     */
    @Test
    fun `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen`() {
        withRule(rule("bad", "object.read", "object.frobnicate")).rejected("$RULE.actions[1]", "bad")
        withRule(rule("bad", "schema.read")).rejected("$RULE.actions[0]", "bad")
        withRule(rule("bad", "object.read", resource = "TENANT")).rejected("$RULE.actions[0]", "bad")
    }

    /**
     * `attributes` allein bei Regeln für `attribute.*`, mit bekannten Attributen (SPEC-384 Nr. 2 e), Nr. 3).
     *
     * @spec SPEC-384 Nr. 2 e) und Nr. 3
     */
    @Test
    fun `attributes ausserhalb von attribute-Regeln oder unbekannt wird abgewiesen`() {
        val names = "attributes" to listOf("name")
        withRule(rule("bad", "object.read") + names).rejected("$RULE.attributes", "bad")
        withRule(rule("bad", "attribute.read", "object.read") + names).rejected("$RULE.attributes", "bad")
        withRule(rule("bad", "attribute.read") + ("attributes" to listOf("name", "nope")))
            .rejected("$RULE.attributes[1]", "bad")
    }

    /**
     * `permission` ist ein Name nach SPEC-308 Nr. 1 a): `[A-Za-z0-9_.:-]` mit 1 bis 128 Zeichen (SPEC-384 Nr. 2 a)).
     *
     * @spec SPEC-308 Nr. 1 a) Namensform
     * @spec SPEC-384 Nr. 2 a)
     */
    @Test
    fun `permission folgt dem Namensmuster bis 128 Zeichen`() {
        fun withPermission(name: String) = withRule(rule("named", "object.read") + ("permission" to name))
        assertEquals(emptyList<Any>(), withPermission("A".repeat(128)).contentErrors)
        assertEquals(emptyList<Any>(), withPermission("aZ09_.:-").contentErrors)
        withPermission("A".repeat(129)).rejected("$RULE.permission", "named")
        withPermission("").rejected("$RULE.permission", "named")
        withPermission("a b").rejected("$RULE.permission", "named")
    }

    /**
     * `relationTypes` allein bei `relation.*` mit einer Relationsart des Ressourcentyps (SPEC-384 Nr. 2 e), Nr. 3).
     *
     * @spec SPEC-384 Nr. 2 e) und Nr. 3
     */
    @Test
    fun `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen`() {
        val any = "target" to "ANY"
        withRule(rule("bad", "object.read") + ("relationTypes" to listOf("document_unit")))
            .rejected("$RULE.relationTypes", "bad")
        withRule(rule("bad", "relation.create", "object.read") + ("relationTypes" to listOf("document_unit")))
            .rejected(
                violation("$RULE.relationTypes", "bad"),
                violation("$RULE.target", "bad", ErrorCode.POLICY_RELATION_TARGET_MISSING),
            )
        withRule(rule("bad", "relation.create") + any + ("relationTypes" to listOf("document_unit", "org_unit_parent")))
            .rejected("$RULE.relationTypes[1]", "bad")
        withRule(rule("bad", "relation.create") + any + ("relationTypes" to listOf("nope")))
            .rejected("$RULE.relationTypes[0]", "bad")
    }

    /**
     * Ziel einer Relationsregel (SPEC-384 Nr. 2 f), Nr. 3): Einer Erlaubnis für `relation.*`, auch neben anderen
     * Aktionen, ohne `target` oder mit
     * leerem `target` (kein `typeId`, kein nicht leerer `path`, keine `condition`) fehlt das Ziel
     * (`POLICY_RELATION_TARGET_MISSING` mit `ruleId`); ein Verbot mit leerem `target` ist `RULE_PACKAGE_REJECTED`, ein
     * Verbot ohne `target` gilt für jedes. `target` steht allein bei `relation.*`.
     *
     * @spec SPEC-384 Nr. 2 f) und Nr. 3
     */
    @Test
    fun `Ziel einer Relationsregel fehlt leer oder unpassend`() {
        val missing = ErrorCode.POLICY_RELATION_TARGET_MISSING
        val target = "$RULE.target"
        withRule(rule("bad", "relation.create")).rejected(target, "bad", code = missing)
        withRule(rule("bad", "relation.create", "object.read")).rejected(target, "bad", code = missing)
        withRule(rule("bad", "relation.create") + ("target" to emptyMap<String, Any>()))
            .rejected(target, "bad", code = missing)
        withRule(rule("bad", "relation.create") + ("target" to mapOf("path" to emptyList<Any>())))
            .rejected(target, "bad", code = missing)
        withRule(rule("bad", "relation.create", effect = "PROHIBITION") + ("target" to emptyMap<String, Any>()))
            .rejected(target, "bad")
        assertEquals(emptyList<Any>(), withRule(rule("deny", "relation.create", effect = "PROHIBITION")).contentErrors)
        withRule(rule("bad", "object.read") + ("target" to "ANY")).rejected(target, "bad")
        withRule(rule("bad", "relation.create", "object.read") + ("target" to "ANY")).rejected(target, "bad")
        withRule(rule("bad", "relation.create") + ("target" to mapOf("typeId" to "nope"))).rejected("$target.typeId", "bad")
        withRule(rule("bad", "relation.create") + ("target" to mapOf("condition" to text("x"))))
            .rejected("$target.condition", "bad")
    }

    /**
     * Ein Pfad, dessen Schritte nicht zu den Typen passen, der nicht bei `identity` endet, eine unbekannte
     * Relation, `role_assignment`, `account_of`, `path` bei `TENANT` und eine Richtung oder Wiederholung außerhalb der
     * Struktur sind Verstöße (SPEC-384 Nr. 1, Nr. 2 c), Nr. 3). Der Feldpfad nennt den Schritt mit dem verletzten Feld,
     * bei einem Weg, der nicht bei `identity` endet, und bei `TENANT` `path` (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 1, Nr. 2 c) und Nr. 3
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Pfad ausserhalb der Typen und Relationen wird abgewiesen`() {
        fun path(vararg steps: Map<String, Any>, resource: Any = typed("document")) =
            withRule(rule("bad", if (resource == "TENANT") "schema.read" else "object.read", resource = resource) +
                ("path" to steps.toList()))
        path(step("document_unit")).rejected("$RULE.path", "bad")
        path(step("org_unit_parent"), step("identity_unit", "REVERSE")).rejected("$RULE.path[0].relation", "bad")
        path(step("document_unit"), step("nope")).rejected("$RULE.path[1].relation", "bad")
        path(step("role_assignment", "REVERSE"), resource = typed("role")).rejected("$RULE.path[0].relation", "bad")
        path(step("account_of"), resource = typed("account")).rejected("$RULE.path[0].relation", "bad")
        path(step("identity_unit", "REVERSE"), resource = "TENANT").rejected("$RULE.path", "bad")
        path(step("document_owner", "SIDEWAYS")).rejected("$RULE.path[0].direction", "bad")
        path(step("document_owner", repeat = "TWICE")).rejected("$RULE.path[0].repeat", "bad")
    }

    /**
     * Eine Regel mit `process` steht allein bei `attribute.write`, `relation.create` und `relation.delete` mit
     * `{ typeId }`, ohne `permission` und `path`; `condition` liest allein `resource.*`, `target` allein `target.*`
     * (SPEC-384 Nr. 2 g), Nr. 3). Jede Abweichung wird mit der Regel abgewiesen.
     *
     * @spec SPEC-384 Nr. 2 g) und Nr. 3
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
            runCatching { withRule(bad).rejected("$RULE.process", "bad") }.onFailure { throw AssertionError(name, it) }
        }
    }

    /**
     * `process.packageId` ist eine Paketkennung nach SPEC-463 Nr. 1 a): `[A-Za-z0-9._-]` mit 1 bis 64 Zeichen.
     *
     * @spec SPEC-463 Nr. 1 a)
     */
    @Test
    fun `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen`() {
        fun withPackage(id: String) =
            withRule(rule("proc", "attribute.write") + ("process" to mapOf("packageId" to id, "definitionId" to "approve")))
        assertEquals(emptyList<Any>(), withPackage("a".repeat(64)).contentErrors)
        assertEquals(emptyList<Any>(), withPackage("Az09._-").contentErrors)
        withPackage("a".repeat(65)).rejected("$RULE.process.packageId", "proc")
        withPackage("a b").rejected("$RULE.process.packageId", "proc")
        withPackage("").rejected("$RULE.process.packageId", "proc")
    }

    /**
     * `protectedAttributes` nennt bekannte Typ- und Attributkennungen und `onDenied` `HIDE` oder `DENY` (SPEC-384 Nr. 1,
     * Nr. 3); `onDenied` ist Pflicht. Der Feldpfad nennt das Feld des Eintrags, keine `ruleId` (SPEC-387 Nr. 9 b) (1)
     * und (2)).
     *
     * @spec SPEC-384 Nr. 1 und 3
     * @spec SPEC-387 Nr. 9 b) (1) und (2)
     */
    @Test
    fun `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen`() {
        fun withProtected(entry: Map<String, Any>) = check(model(protected = listOf(entry)))
        val valid = mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE")
        assertEquals(emptyList<Any>(), withProtected(valid).contentErrors)
        val entry = "$.policyModel.protectedAttributes[0]"
        withProtected(valid + ("typeId" to "nope")).rejected("$entry.typeId")
        withProtected(valid + ("attributeId" to "nope")).rejected("$entry.attributeId")
        withProtected(valid + ("onDenied" to "ALLOW")).rejected("$entry.onDenied")
        withProtected(valid - "onDenied").rejected("$entry.onDenied")
    }

    /**
     * `ruleId` entspricht `[a-z][a-z0-9_]{0,63}`: `a` und 64 Zeichen werden angenommen; 65 Zeichen, leer, eine Ziffer
     * oder ein Großbuchstabe am Anfang und ein Bindestrich sind ein Verstoß am Feld `ruleId`, der dessen Wert als
     * `ruleId` nennt (SPEC-387 Nr. 9 b) (2)).
     *
     * @spec SPEC-384 Nr. 1
     * @spec SPEC-387 Nr. 9 b) (2)
     */
    @Test
    fun `ruleId folgt der Form der Regelpakete bis 64 Zeichen`() {
        fun withId(id: String) = withRule(rule(id, "object.read"))
        assertEquals(emptyList<Any>(), withId("a").contentErrors)
        assertEquals(emptyList<Any>(), withId("a" + "b0_".repeat(21)).contentErrors)
        for (id in listOf("a" + "b".repeat(64), "", "1a", "Ab", "a-b")) {
            withId(id).rejected("$RULE.ruleId", id)
        }
    }

    /**
     * `process.definitionId` entspricht `[a-z][a-z0-9_]{0,63}` wie `id` einer Prozessdefinition: `a` und 64 Zeichen
     * werden angenommen; 65 Zeichen, leer, eine Ziffer oder ein Großbuchstabe am Anfang sind ein Verstoß an
     * `process.definitionId`.
     *
     * @spec SPEC-384 Nr. 1
     */
    @Test
    fun `definitionId folgt der Form einer Prozessdefinition bis 64 Zeichen`() {
        fun withDefinition(id: String) = withRule(
            rule("proc", "attribute.write") + ("process" to mapOf("packageId" to "flow.v1", "definitionId" to id)),
        )
        assertEquals(emptyList<Any>(), withDefinition("a").contentErrors)
        assertEquals(emptyList<Any>(), withDefinition("a" + "b0_".repeat(21)).contentErrors)
        for (id in listOf("a" + "b".repeat(64), "", "1a", "Ab")) {
            withDefinition(id).rejected("$RULE.process.definitionId", "proc")
        }
    }

    /**
     * `actions` nennt mindestens eine Aktion und keine zweimal: Ein leeres `actions` nennt sich selbst, eine doppelte
     * Aktion ihren späteren Eintrag (SPEC-387 Nr. 9 b) (1)); zwei verschiedene Aktionen werden angenommen.
     *
     * @spec SPEC-384 Nr. 1
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `leere und doppelte Aktion werden abgewiesen`() {
        assertEquals(emptyList<Any>(), withRule(rule("two", "object.read", "object.update")).contentErrors)
        withRule(rule("bad")).rejected("$RULE.actions", "bad")
        withRule(rule("bad", "object.read", "object.update", "object.read")).rejected("$RULE.actions[2]", "bad")
    }

    /**
     * Ein Eintrag von `protectedAttributes` mit demselben `typeId` und `attributeId` wie ein früherer ist ein Verstoß
     * am späteren Eintrag, auch bei anderem `onDenied` und mit einem anderen Eintrag dazwischen (SPEC-387 Nr. 9 b)
     * (1)). Gleicher Typ mit anderem Attribut und anderer Typ mit gleichem Attribut werden angenommen.
     *
     * @spec SPEC-384 Nr. 1
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `doppeltes geschuetztes Attribut nennt den spaeteren Eintrag`() {
        fun entry(type: String, attribute: String, onDenied: String = "HIDE") =
            mapOf("typeId" to type, "attributeId" to attribute, "onDenied" to onDenied)
        val entries = "$.policyModel.protectedAttributes"
        val distinct = listOf(entry("document", "name"), entry("document", "rank"), entry("org_unit", "name"))
        assertEquals(emptyList<Any>(), check(model(protected = distinct)).contentErrors)
        check(model(protected = listOf(entry("document", "name"), entry("document", "name", "DENY"))))
            .rejected("$entries[1]")
        val between = listOf(entry("document", "name"), entry("document", "rank"), entry("document", "name"))
        check(model(protected = between)).rejected("$entries[2]")
    }

    /**
     * Ein leerer `path` einer Regel ist ein Verstoß an `path`, an einer Ressource vom Typ `document` wie vom Typ
     * `identity`; im `target` zählt ein leerer `path` wie ein fehlender, und ein `target` mit `typeId` und leerem
     * `path` wird angenommen.
     *
     * @spec SPEC-384 Nr. 2 b) und f)
     */
    @Test
    fun `leerer Weg einer Regel wird abgewiesen und zaehlt im Ziel wie ein fehlender`() {
        withRule(rule("bad", "object.read") + ("path" to emptyList<Any>())).rejected("$RULE.path", "bad")
        withRule(rule("bad", "object.read", resource = typed("identity")) + ("path" to emptyList<Any>()))
            .rejected("$RULE.path", "bad")
        val target = mapOf("typeId" to "org_unit", "path" to emptyList<Any>())
        assertEquals(emptyList<Any>(), withRule(rule("ok", "relation.create") + ("target" to target)).contentErrors)
    }

    /**
     * Zieltypen einer Regel sind die Zieltypen der Relationsarten in `relationTypes`, ohne `relationTypes` die aller
     * Relationsarten des Ressourcentyps; `target.typeId` ist einer davon, sonst ein Verstoß an `target.typeId`. Bei
     * `document` sind das ohne `relationTypes` `org_unit` und `identity`, mit `document_owner` allein `identity`.
     *
     * @spec SPEC-384 Nr. 2 f)
     */
    @Test
    fun `Zieltyp eines Ziels ist ein Zieltyp der Regel`() {
        fun withTarget(typeId: String, vararg relations: String) = withRule(
            rule("rel", "relation.create") + ("target" to mapOf("typeId" to typeId)) +
                (if (relations.isEmpty()) emptyMap() else mapOf("relationTypes" to relations.toList())),
        )
        assertEquals(emptyList<Any>(), withTarget("org_unit").contentErrors)
        assertEquals(emptyList<Any>(), withTarget("identity").contentErrors)
        assertEquals(emptyList<Any>(), withTarget("identity", "document_owner").contentErrors)
        withTarget("role").rejected("$RULE.target.typeId", "rel")
        withTarget("org_unit", "document_owner").rejected("$RULE.target.typeId", "rel")
    }

    /**
     * Ohne `target.typeId` beginnt `target.path` an einem Zieltyp der Regel: Bei `document` ohne `relationTypes` sind
     * das `org_unit` und `identity`, nicht `document`; ein Weg, der bei `document` beginnt, ist ein Verstoß an der
     * Relation seines ersten Schritts und sonst keiner.
     *
     * @spec SPEC-384 Nr. 2 f)
     */
    @Test
    fun `Weg des Ziels ohne Zieltyp beginnt an einem Zieltyp der Regel`() {
        val steps = listOf(step("document_unit"), step("identity_unit", "REVERSE"))
        withRule(rule("rel", "relation.create") + ("target" to mapOf("path" to steps)))
            .rejected("$RULE.target.path[0].relation", "rel")
    }

    /**
     * Ohne `target.typeId` verlangt `target.<attributeId>` genau einen Zieltyp der Regel: Bei `org_unit` (allein
     * `org_unit_parent`) und bei `document` mit `relationTypes` `document_owner` wird die Bedingung angenommen, bei
     * `document` ohne `relationTypes` (`org_unit` und `identity`) ist sie ein Verstoß am Knoten des `attr`
     * (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 2 f)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Attribut des Ziels verlangt genau einen Zieltyp`() {
        fun targetName(attribute: String) =
            mapOf("condition" to op("eq", attr("target", attribute), text("oben")))
        val unit = rule("unit", "relation.create", resource = typed("org_unit")) + ("target" to targetName("name"))
        assertEquals(emptyList<Any>(), withRule(unit).contentErrors)
        val owner = rule("owner", "relation.create") +
            mapOf("relationTypes" to listOf("document_owner"), "target" to targetName("department"))
        assertEquals(emptyList<Any>(), withRule(owner).contentErrors)
        withRule(rule("bad", "relation.create") + ("target" to targetName("name")))
            .rejected("$RULE.target.condition.args[0]", "bad")
    }

    /**
     * Passt der Inhalt nicht zu `packageRef` (anderes `packageId`, andere `version`, anderer `digest`, ein Text, der
     * nicht die kanonische Form ist), nennt der Bericht allein `RULE_PACKAGE_REJECTED` mit dem Feldpfad `$` ohne
     * `ruleId`, ohne Ergebnis eines Prüffalls und mit leeren Listen in `rightsRelevant`, auch wenn eine Regel des
     * Inhalts verletzt ist (SPEC-387 Nr. 9 b) (3)). Derselbe Inhalt mit passendem Stand hat keinen Verstoß.
     *
     * @spec SPEC-387 Nr. 9 b) (3)
     */
    @Test
    fun `Inhalt der nicht zum Stand passt nennt allein die Wurzel`() {
        fun content(model: Map<String, Any>) = CanonicalJson.write(
            mapOf("formatVersion" to "1", "packageId" to "model", "version" to "1", "policyModel" to model),
        )
        val valid = content(model())
        val digest = "sha256:" + Sha256.hex(valid)
        checkContent(valid, PackageRef("model", "1", digest)).accepted()
        val broken = content(model(rules = listOf(readRule(), rule("bad", "object.read", effect = "MAYBE"))))
        val cases = mapOf(
            "packageId" to (valid to PackageRef("other", "1", digest)),
            "version" to (valid to PackageRef("model", "2", digest)),
            "digest" to (valid to PackageRef("model", "1", "sha256:" + Sha256.hex(broken))),
            "nicht kanonisch" to ("{ " + valid.substring(1) to PackageRef("model", "1", digest)),
            "verletzte Regel und anderer digest" to (broken to PackageRef("model", "1", digest)),
        )
        val root = ModelCheckReport(
            listOf(ModelContentError(ErrorCode.RULE_PACKAGE_REJECTED, null, "$")), emptyList(),
            RightsRelevant(emptyList(), emptyList(), emptyList()),
        )
        for ((name, case) in cases) {
            val (text, ref) = case
            assertEquals(root, checkContent(text, ref), name)
        }
    }

    /**
     * Vor dem Abgleich mit `packageRef` liest die Prüfung den Kopf der Datei: Fehlt `formatVersion`, nennt der Verstoß
     * dieses Feld, auch wenn der Stand nicht passt (SPEC-387 Nr. 9 b) (3)).
     *
     * @spec SPEC-387 Nr. 9 b) (3)
     */
    @Test
    fun `Kopf der Datei wird vor dem Abgleich mit dem Stand geprueft`() {
        val text = CanonicalJson.write(mapOf("packageId" to "model", "version" to "1", "policyModel" to model()))
        checkContent(text, PackageRef("other", "1", "sha256:" + Sha256.hex(text))).rejected("$.formatVersion")
    }

    /**
     * Vor dem Abgleich mit `packageRef` liest die Prüfung die Form der Datei ohne das unbekannte Feld: Eine JSON-Zahl
     * nennt ihren Feldpfad auch bei fremdem Stand, ein unbekanntes Feld nur bei passendem; bei fremdem Stand steht
     * allein der Verstoß an `$` im Bericht (SPEC-387 Nr. 9 b) (3)).
     *
     * @spec SPEC-387 Nr. 9 b) (3)
     */
    @Test
    fun `unbekanntes Feld wird erst nach dem Abgleich mit dem Stand geprueft`() {
        val text = CanonicalJson.write(
            mapOf("extra" to "x", "formatVersion" to "1", "packageId" to "model", "version" to "1",
                "policyModel" to model()),
        )
        val digest = "sha256:" + Sha256.hex(text)
        checkContent(text, PackageRef("model", "1", digest)).rejected("$.extra")
        assertEquals(
            ModelCheckReport(
                listOf(ModelContentError(ErrorCode.RULE_PACKAGE_REJECTED, null, "$")), emptyList(),
                RightsRelevant(emptyList(), emptyList(), emptyList()),
            ),
            checkContent(text, PackageRef("other", "1", digest)),
        )
        val number = text.replace("\"extra\":\"x\"", "\"extra\":1")
        checkContent(number, PackageRef("other", "1", digest)).rejected("$.extra")
    }
}
