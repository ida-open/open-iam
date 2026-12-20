package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test

/**
 * Lese-Regeln einer Regel aus SPEC-387 Nr. 9 b) (4) in beiden Richtungen: Ohne Wert des gelesenen Felds entfällt die
 * Prüfung, die es liest, und jede Prüfung am selben Ort, die es nicht liest, läuft weiter. Jede Regel hat die Stände
 * aus [assertReadings], darunter je Nachbarfeld des Eintrags und je zwei Nachbarfelder zugleich einen mit Verstoß.
 *
 * @spec SPEC-387 Nr. 9 b) (4)
 */
class ModelRuleReadingTest {
    private fun r(path: String) = violation("$RULE.$path", "bad")

    private val missing = violation("$RULE.target", "bad", ErrorCode.POLICY_RELATION_TARGET_MISSING)

    private fun reading(
        name: String, cause: List<ModelContentError>, reads: List<ModelContentError>, free: List<ModelContentError>,
        near: List<Neighbor>, make: (Cell) -> Map<String, Any>,
    ) = Reading(name, cause, reads, free, near + Near.otherRule) { cell, neighbor ->
        check(model(rules = listOf(readRule(), make(cell).with(neighbor)) + neighbor?.rules.orEmpty()))
    }

    /** Der Teil `args[1]` der Bedingung als Nachbar: eine unzulässige Funktion unter dem Knoten daneben. */
    private val sibling = Neighbor(
        "$RULE.condition.args[1]", r("condition.args[1].op"), listOf("condition", "args", 1), matches(),
    )

    /** Felder einer Regel, die `process` liest: seine sechs und `effect` und `relationTypes` über `target`. */
    private val processReads = arrayOf(
        "process", "resource", "actions", "permission", "path", "condition", "target", "effect", "relationTypes",
    )

    private fun resource(cell: Cell, known: String = "document") = typed(if (cell.cause) "nope" else known)

    private fun extra(cell: Cell): Map<String, Any> = if (cell.free) mapOf("x" to "1") else emptyMap()

    /** [entries] und, im Stand mit freier Prüfung, ein Eintrag, der keine Zeichenkette ist. */
    private fun entries(cell: Cell, vararg entries: String): List<Any> =
        entries.toList() + if (cell.free) listOf(emptyMap<String, Any>()) else emptyList<Any>()

    private fun acts(vararg actions: String?) = actions.filterNotNull().toTypedArray()

    private fun relationRule(cell: Cell, resource: Any = resource(cell), effect: String = "ALLOWANCE") =
        rule("bad", "relation.create", resource = resource, effect = effect) + extra(cell)

    private fun matches(source: String = "resource") = op("matches", attr(source, "name"), text("a"))

    private fun equal(source: String, name: String) = op("eq", attr(source, name), text("x"))

    /**
     * Unter einem Feld, das fehlt, an seiner Stelle nicht stehen darf, unbekannt ist oder nicht die verlangte Art hat,
     * wird nichts geprüft; die Prüfungen daneben und an den übrigen Einträgen der Liste laufen weiter
     * (SPEC-387 Nr. 9 b) (4)).
     */
    @Test
    fun `neben einem Feld mit Verstoss laufen die uebrigen Pruefungen`() {
        val permission = "permission" to "a b"
        fun withRule(bad: Map<String, Any>) = check(model(rules = listOf(readRule(), bad)))
        withRule(rule("bad", "object.read") - "actions" + permission).rejected(r("actions"), r("permission"))
        withRule(rule("bad", "object.read") + permission + ("x" to mapOf("op" to "nope")))
            .rejected(r("permission"), r("x"))
        val tenant = rule("bad", "schema.read", resource = "TENANT") + permission + ("path" to listOf(step("nope")))
        withRule(tenant).rejected(r("path"), r("permission"))
        withRule(rule("bad", "object.read") + permission + ("actions" to "x")).rejected(r("actions"), r("permission"))
        check(model() + ("rules" to listOf(readRule(), "x", rule("bad", "nope")))).rejected(
            violation("$.policyModel.rules[1]"), violation("$.policyModel.rules[2].actions[0]", "bad"),
        )
    }

    /**
     * Die Einträge von `attributes` und `relationTypes` lesen allein `resource`: Ohne Wert von `actions` entfällt ihre
     * Prüfung nicht; die Prüfung von `target.typeId` an `relationTypes` entfällt mit `actions`, weil `relationTypes`
     * `actions` liest (SPEC-387 Nr. 9 b) (4)).
     */
    @Test
    fun `Eintraege lesen actions nicht und die Passung des Ziels liest es ueber relationTypes`() {
        check(model(rules = listOf(readRule(), rule("bad", "nope") + ("attributes" to listOf("nope")))))
            .rejected(r("actions[0]"), r("attributes[0]"))
        check(model(rules = listOf(readRule(), rule("bad", "nope") + ("relationTypes" to listOf("nope")))))
            .rejected(r("actions[0]"), r("relationTypes[0]"))
        val target = mapOf("typeId" to "org_unit")
        check(model(rules = listOf(readRule(), rule("bad", "nope") +
            mapOf("relationTypes" to listOf("document_owner"), "target" to target))))
            .rejected(r("actions[0]"))
    }

    /** Ohne Wert von `effect` hat ein leeres `target` keinen Wert, und `process`, das es liest, entfällt. */
    @Test
    fun `ein leeres Ziel ohne Wert des Effekts hat keinen Wert fuer process`() {
        val rule = rule("bad", "relation.create", effect = "MAYBE") +
            mapOf(
                "target" to emptyMap<String, Any>(), "permission" to "doc.read",
                "process" to flow(Cell(cause = false, reads = false, free = false)),
            )
        check(model(rules = listOf(readRule(), rule))).rejected(r("effect"))
    }

    /**
     * Ohne Wert von `resource` läuft unter `target` die Prüfung der Bedingung, die `resource` nicht liest, und der Weg
     * der Regel liest `resource`, nicht `actions` (SPEC-387 Nr. 9 b) (4)).
     */
    @Test
    fun `Bedingung des Ziels und Weg der Regel laufen ohne Wert der Aktionen oder der Ressource`() {
        val target = mapOf("typeId" to "org_unit", "condition" to matches("target"))
        check(model(rules = listOf(readRule(), rule("bad", "relation.create", resource = typed("nope")) +
            ("target" to target)))).rejected(r("resource.typeId"), r("target.condition.op"))
        check(model(rules = listOf(readRule(), rule("bad", "nope") + ("path" to listOf(step("nope"))))))
            .rejected(r("actions[0]"), r("path[0].relation"))
        val tenant = rule("bad", "nope", resource = "TENANT") + ("path" to listOf(step("document_owner")))
        check(model(rules = listOf(readRule(), tenant))).rejected(r("actions[0]"), r("path"))
    }

    /** Ein `target` mit einem `path` falscher Art ist nicht leer; gemeldet wird allein der `path`. */
    @Test
    fun `ein Ziel mit einem Weg falscher Art ist nicht leer`() {
        check(model(rules = listOf(readRule(), rule("bad", "relation.create") + ("target" to mapOf("path" to "x")))))
            .rejected(r("target.path"))
    }

    /** Ein Knoten mit gültiger Funktion und einem Verstoß an sich nimmt den Teilen unter ihm den Typ nicht. */
    @Test
    fun `die Teile unter einem Knoten mit Verstoss an sich werden geprueft`() {
        val unknownField = mapOf("op" to "and", "x" to "1", "args" to listOf(
            equal("resource", "nope"), equal("resource", "nope2"),
        ))
        check(model(rules = listOf(readRule(), rule("bad", "object.read") + ("condition" to unknownField))))
            .rejected(r("condition.args[0].args[0]"), r("condition.args[1].args[0]"), r("condition.x"))
        val arity = op("eq", attr("resource", "nope"), attr("resource", "nope2"), text("x"))
        check(model(rules = listOf(readRule(), rule("bad", "object.read") + ("condition" to arity))))
            .rejected(r("condition.args"), r("condition.args[0]"), r("condition.args[1]"))
    }

    /** Jeder Teil einer Bedingung ohne Verstoß der Form wird geprüft, nicht nur der erste. */
    @Test
    fun `alle Teile neben einem Verstoss der Form werden geprueft`() {
        val condition = op("and", equal("resource", "nope"), equal("resource", "nope2"), matches())
        check(model(rules = listOf(readRule(), rule("bad", "object.read") + ("condition" to condition))))
            .rejected(r("condition.args[0].args[0]"), r("condition.args[1].args[0]"), r("condition.args[2].op"))
    }

    /** `resource`, `actions` und `effect` als Quelle der Aktions-, Attribut- und Relationsfrage der Regel. */
    @Test
    fun `Aktionen und Fragen der Regel lesen resource und actions`() = assertReadings(listOf(
        reading("Aktion liest resource", listOf(r("resource.typeId")), listOf(r("actions[1]")),
            listOf(r("actions[1]")),
            Near.rule("actions", "resource") +
            Near.listed("$RULE.actions", listOf("actions"), 2, "nope", "bad")) { c ->
            rule("bad", *acts("object.read", c.pick("schema.read", "nope", null)), resource = resource(c))
        },
        reading("attributes liest resource", listOf(r("resource.typeId")), listOf(r("attributes")),
            listOf(r("attributes[1]")),
            Near.rule("attributes", "resource", "actions")) { c ->
            rule("bad", if (c.reads) "object.read" else "attribute.read", resource = resource(c)) +
                ("attributes" to entries(c, "name"))
        },
        reading("Eintrag von attributes liest resource", listOf(r("resource.typeId")), listOf(r("attributes[0]")),
            listOf(r("attributes[1]")),
            Near.rule("attributes", "resource") +
            Near.listed("$RULE.attributes", listOf("attributes"), 1, ruleId = "bad")) { c ->
            val entries: List<Any> = listOf(if (c.reads) "nope" else "name") +
                if (c.free) listOf(emptyMap<String, Any>()) else emptyList<Any>()
            rule("bad", "attribute.read", resource = resource(c)) + ("attributes" to entries)
        },
        reading("attributes liest actions", listOf(r("actions[0]")), listOf(r("attributes")),
            listOf(r("attributes[1]")),
            Near.rule("attributes", "resource", "actions")) { c ->
            rule("bad", if (c.cause) "nope" else if (c.reads) "object.read" else "attribute.read") +
                ("attributes" to entries(c, "name"))
        },
        reading("relationTypes liest resource", listOf(r("resource.typeId")), listOf(r("relationTypes")),
            listOf(r("relationTypes[1]")),
            Near.rule("relationTypes", "resource", "actions")) { c ->
            val base = rule("bad", if (c.reads) "object.read" else "relation.create", resource = resource(c)) +
                ("relationTypes" to entries(c, "document_unit"))
            if (c.reads) base else base + ("target" to "ANY")
        },
        reading("relationTypes liest actions", listOf(r("actions[0]")), listOf(r("relationTypes")),
            listOf(r("relationTypes[1]")),
            Near.rule("relationTypes", "resource", "actions")) { c ->
            val base = rule("bad", if (c.cause) "nope" else if (c.reads) "object.read" else "relation.create") +
                ("relationTypes" to entries(c, "document_unit"))
            if (c.reads && !c.cause) base else base + ("target" to "ANY")
        },
        reading("Eintrag von relationTypes liest resource", listOf(r("resource.typeId")),
            listOf(r("relationTypes[1]")), listOf(r("relationTypes[1]")),
            Near.rule("relationTypes", "resource") +
            Near.listed("$RULE.relationTypes", listOf("relationTypes"), 2, ruleId = "bad")) { c ->
            val second: List<Any> = c.pick(listOf("nope"), listOf(emptyMap<String, Any>()), emptyList())
            relationRule(c.copy(free = false)) +
                mapOf("target" to "ANY", "relationTypes" to listOf<Any>("document_unit") + second)
        },
    ))

    /** Die Frage nach `target`, sein Fehlen und seine Leere lesen `resource`, `actions` und `effect`. */
    @Test
    fun `target liest resource actions und effect`() = assertReadings(listOf(
        reading("target liest resource", listOf(r("resource.typeId")), listOf(r("target")),
            listOf(r("target.typeId")),
            Near.rule("target", "resource", "actions")) { c ->
            rule("bad", if (c.reads) "object.read" else "relation.create", resource = resource(c)) +
                ("target" to mapOf("typeId" to if (c.free) "nope2" else "org_unit"))
        },
        reading("target liest actions", listOf(r("actions[0]")), listOf(r("target")),
            listOf(r("target.typeId")),
            Near.rule("target", "resource", "actions")) { c ->
            rule("bad", if (c.cause) "nope" else if (c.reads) "object.read" else "relation.create") +
                ("target" to mapOf("typeId" to if (c.free) "nope2" else "org_unit"))
        },
        reading("fehlendes target liest resource", listOf(r("resource.typeId")), listOf(missing),
            listOf(r("x")),
            Near.rule("target", "resource", "actions", "effect")) { c ->
            relationRule(c) + if (c.reads) emptyMap() else mapOf("target" to "ANY")
        },
        reading("fehlendes target liest actions", listOf(r("actions[1]")), listOf(missing), listOf(r("x")),
            Near.rule("target", "resource", "actions", "effect")) { c ->
            rule("bad", *acts("relation.create", if (c.cause) "nope" else null)) + extra(c) +
                if (c.reads) emptyMap() else mapOf("target" to "ANY")
        },
        reading("fehlendes target liest effect", listOf(r("effect")), listOf(missing), listOf(r("x")),
            Near.rule("target", "resource", "actions", "effect")) { c ->
            relationRule(c, typed("document"), if (c.cause) "MAYBE" else "ALLOWANCE") +
                if (c.reads) emptyMap() else mapOf("target" to "ANY")
        },
        reading("leeres target liest resource", listOf(r("resource.typeId")), listOf(missing), listOf(r("x")),
            Near.rule("target", "resource", "effect") + Near.target("typeId", "path", "condition")) { c ->
            relationRule(c) + ("target" to if (c.reads) emptyMap() else mapOf("typeId" to "org_unit"))
        },
        reading("leeres target liest effect", listOf(r("effect")), listOf(missing), listOf(r("x")),
            Near.rule("target", "resource", "effect") + Near.target("typeId", "path", "condition")) { c ->
            relationRule(c, typed("document"), if (c.cause) "MAYBE" else "ALLOWANCE") +
                ("target" to if (c.reads) emptyMap() else mapOf("typeId" to "org_unit"))
        },
    ))

    /** `typeId`, `path` und `condition` unter `target` lesen `relationTypes` und `resource`, sonst nichts. */
    @Test
    fun `der Typ des Ziels liest relationTypes und resource`() = assertReadings(listOf(
        reading("typeId von target passt liest relationTypes", listOf(r("relationTypes[0]")),
            listOf(r("target.typeId")), listOf(r("target.path[0].relation")),
            Near.rule("target", "relationTypes", "resource", "actions") + Near.target("typeId")) { c ->
            rule("bad", "relation.create") + mapOf(
                "relationTypes" to listOf(if (c.cause) "nope" else if (c.reads) "document_owner" else "document_unit"),
                "target" to mapOf("typeId" to if (c.cause) "role" else "org_unit") +
                    if (c.free) mapOf("path" to listOf(step("nope"))) else emptyMap(),
            )
        },
        reading("typeId von target passt liest resource", listOf(r("resource.typeId")),
            listOf(r("target.typeId")), listOf(r("target.path[0].relation")),
            Near.rule("target", "relationTypes", "resource", "actions") + Near.target("typeId")) { c ->
            val type = if (c.cause) "nope" else if (c.reads) "org_unit" else "document"
            rule("bad", "relation.create", resource = typed(type)) + ("target" to mapOf(
                "typeId" to if (c.reads) "role" else "org_unit",
            ) + if (c.free) mapOf("path" to listOf(step("nope"))) else emptyMap())
        },
    ))

    /** `path` und `condition` unter `target` lesen den Typ des Ziels. */
    @Test
    fun `path und condition von target lesen den Typ`() = assertReadings(listOf(
        reading("path von target ohne typeId liest relationTypes", listOf(r("relationTypes[0]")),
            listOf(r("target.path[0].relation")), listOf(r("target.path[0].direction")),
            Near.rule("target", "relationTypes", "resource", "actions") + Near.target("typeId", "path") +
            Near.later(1, "target")) { c ->
            val path = if (c.free) step("identity_unit", "SIDEWAYS")
                else if (c.reads) step("document_owner") else step("identity_unit", "REVERSE")
            rule("bad", "relation.create") + mapOf(
                "relationTypes" to listOf(if (c.cause) "nope" else "document_unit"),
                "target" to mapOf("path" to listOf(path)),
            )
        },
        reading("target.* liest den Typ aus typeId", listOf(r("target.typeId")),
            listOf(r("target.condition.args[0]")), listOf(r("target.condition.op")),
            Near.rule("target") + Near.target("typeId", "condition")) { c ->
            rule("bad", "relation.create") + ("target" to mapOf(
                "typeId" to if (c.cause) "nope2" else "org_unit",
                "condition" to if (c.free) matches("target") else equal("target", if (c.reads) "nope" else "name"),
            ))
        },
        reading("target.* ohne typeId liest relationTypes", listOf(r("relationTypes[0]")),
            listOf(r("target.condition.args[0]")), listOf(r("target.condition.op")),
            Near.rule("target", "relationTypes", "resource", "actions") + Near.target("typeId", "condition")) { c ->
            val types = if (c.cause) listOf("nope") else if (c.reads) listOf("document_unit", "document_owner")
                else listOf("document_unit")
            rule("bad", "relation.create") + mapOf(
                "relationTypes" to types,
                "target" to mapOf("condition" to if (c.free) matches("target") else equal("target", "name")),
            )
        },
    ))

    /** `path` der Regel und `attr` mit der Quelle `resource` lesen `resource`; ein Schritt liest die davor. */
    @Test
    fun `Weg und Quelle der Regel lesen resource`() = assertReadings(listOf(
        reading("path liest resource", listOf(r("resource.typeId")), listOf(r("path[0].relation")),
            listOf(r("path[0].relation")),
            Near.rule("path", "resource") + Near.later(1)) { c ->
            rule("bad", "object.read", resource = resource(c)) + ("path" to listOf(
                if (c.free) step("nope") else if (c.reads) step("org_unit_parent") else step("document_owner"),
            ))
        },
        reading("attr mit Quelle resource liest resource", listOf(r("resource.typeId")),
            listOf(r("condition.args[0].args[0]")), listOf(r("condition.args[1].op")),
            Near.rule("condition", "resource") + sibling) { c ->
            rule("bad", "object.read", resource = resource(c)) + ("condition" to op(
                "and", equal("resource", if (c.reads) "nope" else "name"), if (c.free) matches() else bool(true),
            ))
        },
        reading("Schritt liest die Schritte davor", listOf(r("path[0].relation")), listOf(r("path[1].relation")),
            listOf(r("path[0].repeat")),
            Near.rule("path", "resource") + Near.later(2)) { c ->
            val first = step(if (c.cause) "nope" else "document_owner", repeat = if (c.free) "BAD" else "ONCE")
            rule("bad", "object.read") +
                ("path" to listOf(first) + if (c.reads) listOf(step("org_unit_parent")) else emptyList())
        },
        reading("Ende bei identity liest alle Schritte", listOf(r("path[1].relation")), listOf(r("path")),
            listOf(r("path[0].repeat")),
            Near.rule("path", "resource")) { c ->
            val first = step(if (c.reads) "document_unit" else "document_owner", repeat = if (c.free) "BAD" else "ONCE")
            rule("bad", "object.read") +
                ("path" to listOf(first) + if (c.cause) listOf(step("nope")) else emptyList())
        },
    ))

    /** `process` liest `resource`, `actions`, `permission`, `path`, `condition` und `target`, je Teil der Bedingung. */
    @Test
    fun `process liest jedes seiner sechs Felder`() = assertReadings(listOf(
        reading("process liest resource", listOf(r("resource.typeId")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            val tenant = c.reads && !c.cause
            rule("bad", if (tenant) "schema.read" else "attribute.write",
                resource = if (tenant) "TENANT" else resource(c)) + ("process" to flow(c)) + rival(c)
        },
        reading("process liest actions", listOf(r("actions[0]")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            rule("bad", if (c.cause) "nope" else if (c.reads) "object.read" else "attribute.write") +
                ("process" to flow(c)) + rival(c)
        },
        reading("process liest permission", listOf(r("permission")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            val permission = if (c.cause) "a b" else "doc.read"
            rule("bad", "attribute.write") + ("process" to flow(c)) +
                (if (c.cause) mapOf("path" to listOf(step("document_owner"))) else emptyMap()) +
                if (c.cause || c.reads) mapOf("permission" to permission) else emptyMap()
        },
    ))

    /** `process` liest `path` und `condition` der Regel. */
    @Test
    fun `process liest path und condition`() = assertReadings(listOf(
        reading("process liest path", listOf(r("path[0].relation")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            rule("bad", "attribute.write") + ("process" to flow(c)) + rival(c) + if (c.cause) {
                mapOf("path" to listOf(step("nope")))
            } else if (c.reads) mapOf("path" to listOf(step("document_owner"))) else emptyMap()
        },
        reading("process liest condition", listOf(r("condition.args[0]")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            rule("bad", "attribute.write") + ("process" to flow(c)) + rival(c) + if (c.cause) {
                mapOf("condition" to equal("subject", "nope"))
            } else if (c.reads) mapOf("condition" to equal("subject", "department")) else emptyMap()
        },
    ))

    /**
     * Bei Regel und Ziel hängt der Ansatz allein von Relation, Starttyp und Richtung ab.
     * @spec SPEC-387 Nr. 9 b) (4)
     */
    @Test
    fun `Ansatz eines Schritts liest die Richtung auch neben anderen Feldverstoessen`() {
        fun verify(target: Boolean, entry: Map<String, String>, vararg errors: String) {
            val path = listOf(entry)
            val candidate = if (target) {
                rule("bad", "relation.create") + ("target" to mapOf("typeId" to "org_unit", "path" to path))
            } else rule("bad", "object.read") + ("path" to path)
            val report = check(model(rules = listOf(readRule(), candidate)))
            val prefix = if (target) "target.path[0]" else "path[0]"
            if (errors.isEmpty()) report.accepted() else report.rejected(*errors.map { r("$prefix.$it") }.toTypedArray())
        }
        fun verifyPath(target: Boolean) {
            val right = if (target) step("identity_unit", "REVERSE") else step("document_owner", "FORWARD")
            val wrong = right + ("direction" to if (target) "FORWARD" else "REVERSE")
            verify(target, right)
            verify(target, wrong, "relation")
            verify(target, wrong + ("direction" to "SIDEWAYS"), "direction")
            verify(target, wrong + ("repeat" to "OTHER"), "relation", "repeat")
            verify(target, wrong + ("x" to "1"), "relation", "x")
            verify(target, wrong + mapOf("repeat" to "OTHER", "x" to "1"), "relation", "repeat", "x")
            verify(target, wrong + mapOf("relation" to "unknown", "direction" to "SIDEWAYS"), "direction", "relation")
        }
        assertAll({ verifyPath(target = false) }, { verifyPath(target = true) })
    }

    /** `process` liest den Weg und die Bedingung unter `target`. */
    @Test
    fun `process liest den Weg und die Bedingung des Ziels`() = assertReadings(listOf(
        reading("process liest target.path", listOf(r("target.path[0].relation")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            val target: Any = if (c.cause) mapOf("path" to listOf(step("nope")))
                else if (c.reads) mapOf("typeId" to "org_unit", "path" to listOf(step("identity_unit", "REVERSE")))
                else "ANY"
            rule("bad", "relation.create") + ("process" to flow(c)) + ("target" to target) + rival(c)
        },
        reading("process liest target.condition", listOf(r("target.condition.args[0]")), listOf(r("process")),
            listOf(r("process.definitionId")),
            Near.rule(*processReads)) { c ->
            val target: Any = if (c.cause) mapOf("typeId" to "org_unit", "condition" to equal("target", "nope"))
                else if (c.reads) mapOf("typeId" to "org_unit", "condition" to equal("resource", "name"))
                else "ANY"
            rule("bad", "relation.create") + ("process" to flow(c)) + ("target" to target) + rival(c)
        },
    ))

    /**
     * Mit der Ursache steht eine zweite Prüfung von `process` bereit, die einen Verstoß fände (`permission` gesetzt);
     * ohne Wert des gelesenen Felds entfällt `process` ganz, und der Bericht nennt allein die Ursache.
     */
    private fun rival(cell: Cell): Map<String, Any> =
        if (cell.cause) mapOf("permission" to "doc.read") else emptyMap()

    private fun flow(cell: Cell) = mapOf(
        "packageId" to "flow.v1", "definitionId" to if (cell.free) "A b" else "approve",
    )

    /** `attributeId` eines geschützten Attributs liest dessen `typeId`. */
    @Test
    fun `attributeId eines geschuetzten Attributs liest typeId`() = assertReadings(listOf(
        Reading(
            "attributeId eines geschuetzten Attributs liest typeId", listOf(entry("typeId")),
            listOf(entry("attributeId")), listOf(entry("onDenied")), Near.protectedEntry("typeId", "attributeId"),
        ) { c, neighbor ->
            val protected = mapOf(
                "typeId" to if (c.cause) "nope" else "document", "attributeId" to if (c.reads) "nope" else "name",
                "onDenied" to if (c.free) "MAYBE" else "HIDE",
            )
            check(model(protected = listOf(protected.with(neighbor))))
        },
    ))

    private fun entry(field: String) = violation("$.policyModel.protectedAttributes[0].$field")

    /** Die Typprüfung eines Knotens liest die Typen seiner Argumente, die Prüfung auf `boolean` den obersten Knoten. */
    @Test
    fun `Ausdruck liest die Typen der Argumente und des obersten Knotens`() = assertReadings(listOf(
        reading("Typprüfung eines Knotens liest die Argumente", listOf(r("condition.args[0].args[0]")),
            listOf(r("condition.args[0]")), listOf(r("condition.args[1].op")),
            Near.rule("condition", "resource") + sibling) { c ->
            val first = op("eq", attr("resource", if (c.cause) "nope" else "name"),
                if (c.reads) integer("1") else text("x"))
            rule("bad", "object.read") + ("condition" to op("and", first, if (c.free) matches() else bool(true)))
        },
        reading("boolesches Ergebnis liest den obersten Knoten", listOf(r("condition.args[0]")),
            listOf(r("condition")), listOf(r("x")),
            Near.rule("condition", "resource")) { c ->
            val name = if (c.cause) "nope" else "name"
            rule("bad", "object.read") + extra(c) + ("condition" to if (c.reads) {
                op("coalesce", attr("resource", name), text("x"))
            } else equal("resource", name))
        },
    ))
}
