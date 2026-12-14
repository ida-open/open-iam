package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelFixture.CASE
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.checkContent
import io.github.pt9912.openiam.blf.policy.ModelFixture.edge
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.principal
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import org.junit.jupiter.api.Test

/**
 * Bericht der Modellprüfung je Verstoß (SPEC-387 Nr. 9 b) (4)): Die Prüfung läuft nach einem Verstoß weiter, der
 * Bericht nennt jeden in der Ordnung nach Nr. 10 c) und keinen Folgeverstoß. Die Erwartung jedes Falls steht ganz da,
 * mit Code, Regel und Feldpfad; ein zusätzlicher, ein fehlender und ein anders geordneter Verstoß machen ihn rot.
 *
 * @spec SPEC-387 Nr. 9 b) Verstöße und ihre Feldpfade
 */
class ModelViolationReportTest {
    private fun withRule(bad: Map<String, Any>) = check(model(rules = listOf(readRule(), bad)))

    private fun withState(state: Map<String, Any>) = check(model(cases = listOf(case(state = state))))

    /**
     * Zwei Regeln und ein Prüffall mit je einem Verstoß: alle drei, ein Verstoß ohne `ruleId` vor jedem mit, die mit
     * `ruleId` nach deren Bytefolge, nicht nach dem Feldpfad (Nr. 10 c)).
     *
     * @spec SPEC-387 Nr. 10 c)
     */
    @Test
    fun `Verstoesse mehrerer Regeln und eines Prueffalls stehen geordnet im Bericht`() {
        val rules = listOf(
            readRule(), rule("zeta", "nope"), rule("alpha", "object.read") + ("permission" to "a b"),
        )
        val cases = listOf(case(state = state(objects = listOf(obj("nope", DOCUMENT), obj("org_unit", UNIT)))))
        check(model(rules = rules, cases = cases)).rejected(
            violation("$STATE.objects[0].typeId"),
            violation("$.policyModel.rules[2].permission", "alpha"),
            violation("$.policyModel.rules[1].actions[0]", "zeta"),
        )
    }

    /** Eine Regel mit unbekannter Aktion und unbekanntem Attribut in `condition`: beide (SPEC-387 Nr. 9 b) (4)). */
    @Test
    fun `zwei Verstoesse einer Regel stehen beide im Bericht`() {
        withRule(rule("bad", "nope") + ("condition" to op("eq", attr("resource", "nope"), text("x")))).rejected(
            violation("$RULE.actions[0]", "bad"),
            violation("$RULE.condition.args[0]", "bad"),
        )
    }

    /** Zwei unbekannte Felder eines Objekts: jedes mit seinem Pfad (SPEC-387 Nr. 9 b) (1) und (4)). */
    @Test
    fun `zwei unbekannte Felder stehen beide im Bericht`() {
        withRule(rule("bad", "object.read") + mapOf("x" to "1", "y" to "2")).rejected(
            violation("$RULE.x", "bad"),
            violation("$RULE.y", "bad"),
        )
    }

    /**
     * Ausdruck: eine unzulässige Funktion in beiden Argumenten nennt beide `op`; `add` mit zwei Argumenten `TEXT` nennt
     * beide Argumente, weil jedes für sich nicht zur Funktion passt (SPEC-387 Nr. 9 b) (1) und (4)).
     */
    @Test
    fun `Verstoesse in mehreren Argumenten eines Ausdrucks stehen alle im Bericht`() {
        val matches = op("matches", attr("resource", "name"), text("a"))
        withRule(rule("bad", "object.read") + ("condition" to op("and", matches, matches))).rejected(
            violation("$RULE.condition.args[0].op", "bad"),
            violation("$RULE.condition.args[1].op", "bad"),
        )
        val sum = op("add", attr("resource", "name"), text("x"))
        withRule(rule("bad", "object.read") + ("condition" to op("eq", sum, integer("1")))).rejected(
            violation("$RULE.condition.args[0].args[0]", "bad"),
            violation("$RULE.condition.args[0].args[1]", "bad"),
        )
    }

    /**
     * Kopf: Jeder Verstoß an `formatVersion` und `packageId` steht im Bericht, und die Prüfung endet vor dem Abgleich;
     * der fremde Stand nennt `$` nicht (SPEC-387 Nr. 9 b) (3) und (4)).
     */
    @Test
    fun `jeder Verstoss im Kopf steht vor dem Abgleich im Bericht`() {
        val text = CanonicalJson.write(
            mapOf("formatVersion" to "2", "packageId" to "a b", "version" to "1", "policyModel" to model()),
        )
        checkContent(text, PackageRef("other", "1", "sha256:" + Sha256.hex(text))).rejected(
            violation("$.formatVersion"),
            violation("$.packageId"),
        )
    }

    /**
     * Form der Datei: Ohne lesbares JSON und bei einem doppelten Schlüssel ist der Verstoß der Form der einzige, auch
     * wenn eine Regel verletzt ist (SPEC-387 Nr. 9 b) (4), SPEC-463 Nr. 1 und Nr. 2).
     *
     * @spec SPEC-463 Nr. 1 und 2 unlesbares JSON und doppelte Schlüssel
     */
    @Test
    fun `ein Verstoss der Form ist der einzige im Bericht`() {
        val ref = PackageRef("model", "1", "sha256:" + Sha256.hex("{"))
        checkContent("{", ref).rejected(violation("$"))
        val broken = CanonicalJson.write(
            mapOf(
                "formatVersion" to "1", "packageId" to "model", "version" to "1",
                "policyModel" to model(rules = listOf(readRule(), rule("bad", "nope"))),
            ),
        )
        val doubled = broken.replace("\"policyModel\":{", "\"policyModel\":{\"protectedAttributes\":[],")
        checkContent(doubled, ref).rejected(violation("$.policyModel.protectedAttributes"))
    }

    /**
     * Zwei Bedingungen über die Felder der Anfrage, beide verletzt (Principal und Prozess, Relation ohne Ziel): Der
     * gleiche Verstoß an `request` steht einmal im Bericht (SPEC-387 Nr. 9 b) (4)).
     */
    @Test
    fun `ein gleicher Verstoss steht einmal im Bericht`() {
        val flow = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        val both = request("relation.create") + mapOf("process" to flow, "relationTypeId" to "document_unit")
        check(model(cases = listOf(case(request = both)))).rejected(violation(REQUEST))
    }

    /** Ein Verstoß in `principals` steht im Bericht, auch bei einer Anfrage mit Prozess (SPEC-387 Nr. 9 b) (4)). */
    @Test
    fun `Ausgangslage wird auch bei einer Anfrage mit Prozess geprueft`() {
        val flow = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        val process = request(subject = mapOf("process" to flow))
        val state = state(principals = listOf(principal(systemRoles = listOf("admin"))))
        check(model(cases = listOf(case(state = state, request = process))))
            .rejected(violation("$STATE.principals[0].systemRoles[0]"))
    }

    /** Je ein Verstoß in `rules`, `protectedAttributes` und `testCases`: alle drei (SPEC-387 Nr. 9 b) (4)). */
    @Test
    fun `Verstoesse in jeder Liste des Modells stehen alle im Bericht`() {
        val protected = listOf(mapOf("typeId" to "nope", "attributeId" to "name", "onDenied" to "HIDE"))
        val cases = listOf(case(state = state(objects = listOf(obj("nope", DOCUMENT), obj("org_unit", UNIT)))))
        check(model(rules = listOf(readRule(), rule("bad", "nope")), protected = protected, cases = cases)).rejected(
            violation("$.policyModel.protectedAttributes[0].typeId"),
            violation("$STATE.objects[0].typeId"),
            violation("$RULE.actions[0]", "bad"),
        )
    }

    /**
     * Unter einem fehlenden Feld, einem Feld an unzulässiger Stelle, einem unbekannten Feld und einem Feld falscher
     * Art wird nichts geprüft; der Bericht nennt allein das Feld (SPEC-387 Nr. 9 b) (4) erster Punkt).
     */
    @Test
    fun `unter einem Feld mit Verstoss wird nichts geprueft`() {
        check(model(cases = listOf(case() - "state"))).rejected(violation("$CASE.state"))
        val tenant = rule("bad", "schema.read", resource = "TENANT") + ("path" to listOf(step("nope")))
        withRule(tenant).rejected(violation("$RULE.path", "bad"))
        withRule(rule("bad", "object.read") + ("x" to mapOf("op" to "nope"))).rejected(violation("$RULE.x", "bad"))
        check(model() + ("rules" to "x")).rejected(violation("$.policyModel.rules"))
    }

    /**
     * Ein unbekannter Typ der Ressource nimmt `resource` den Wert: ein unbekanntes Attribut, ein Schritt, der nicht am
     * Typ beginnt, und `attr` mit der Quelle `resource` sind kein Verstoß, ebenso eine Aktion, die zu einer Art von
     * Ressource passt (SPEC-387 Nr. 9 b) (4) dritter Punkt).
     */
    @Test
    fun `ohne Wert der Ressource entfallen die Pruefungen die sie lesen`() {
        val bad = rule("bad", "attribute.read", "schema.read", resource = typed("nope")) + mapOf(
            "attributes" to listOf("nope"),
            "path" to listOf(step("org_unit_parent")),
            "condition" to op("eq", attr("resource", "nope"), text("x")),
        )
        withRule(bad).rejected(violation("$RULE.resource.typeId", "bad"))
    }

    /** Ohne Wert der Ressource ist eine Aktion, die zu keiner Art passt, ein Verstoß (SPEC-387 Nr. 9 b) (4)). */
    @Test
    fun `ohne Wert der Ressource bleibt eine Aktion keiner Art ein Verstoss`() {
        withRule(rule("bad", "nope", resource = typed("nope"))).rejected(
            violation("$RULE.actions[0]", "bad"),
            violation("$RULE.resource.typeId", "bad"),
        )
    }

    /**
     * Nach einem Schritt mit unbekannter Relation entfallen die Prüfung der folgenden Schritte gegen den Typ und das
     * Ende bei `identity` (SPEC-387 Nr. 9 b) (4) vierter Punkt).
     */
    @Test
    fun `nach einem Schritt mit Verstoss entfallen Anschluss und Ende des Wegs`() {
        withRule(rule("bad", "object.read") + ("path" to listOf(step("nope"), step("org_unit_parent"))))
            .rejected(violation("$RULE.path[0].relation", "bad"))
    }

    /** Ein Argument mit Verstoß nimmt `and` den Typ; die Prüfung von `and` entfällt (SPEC-387 Nr. 9 b) (4)). */
    @Test
    fun `ein Argument mit Verstoss nimmt dem Knoten darueber den Typ`() {
        val condition = op("and", op("eq", attr("resource", "nope"), text("x")), bool(true))
        withRule(rule("bad", "object.read") + ("condition" to condition))
            .rejected(violation("$RULE.condition.args[0].args[0]", "bad"))
    }

    /**
     * Ein Doppel liest die Werte: Zwei leere `caseId` sind je ein Verstoß, kein Doppel an `$.policyModel` (SPEC-387
     * Nr. 9 b) (1) und (4)). Bei `ruleId` fiele der Doppel auf den Pfad des Verstoßes selbst und ist im Bericht nicht
     * zu unterscheiden.
     */
    @Test
    fun `ungueltige Kennungen sind kein Doppel`() {
        check(model(cases = listOf(case(id = ""), case(id = "")))).rejected(
            violation("$CASE.caseId"),
            violation("$.policyModel.testCases[1].caseId"),
        )
    }

    /**
     * Ein Objekt mit unbekanntem Typ hat keinen Wert: Die Verweise der Ressource und einer Beziehung auf geführte
     * Objekte entfallen (SPEC-387 Nr. 9 b) (4) sechster Punkt).
     */
    @Test
    fun `ein Objekt ohne Wert nimmt den Verweisen darauf die Pruefung`() {
        val objects = listOf(obj("nope", DOCUMENT), obj("org_unit", UNIT))
        val cases = listOf(
            case(
                state = state(objects = objects, relations = listOf(edge("document_unit", DOCUMENT, UNIT))),
                request = request(resource = objectResource()),
            ),
        )
        check(model(cases = cases)).rejected(violation("$STATE.objects[0].typeId"))
    }

    /** Eine Beziehung mit unbekannter Relationsart: Die Verweise ihrer Enden entfallen (Nr. 9 b) (4)). */
    @Test
    fun `eine Beziehung ohne Relationsart prueft ihre Enden nicht`() {
        withState(state(relations = listOf(edge("nope", PARENT, PARENT))))
            .rejected(violation("$STATE.relations[0].relationTypeId"))
    }

    /** Eine Identität ohne Wert der Kennung nimmt `assignedTo` und `identityId` eines Principals die Prüfung. */
    @Test
    fun `eine Identitaet ohne Kennung nimmt den Verweisen darauf die Pruefung`() {
        val identities = listOf(identity() + ("identityId" to "x"))
        withState(state(identities = identities, principals = listOf(principal(IDENTITY))))
            .rejected(violation("$STATE.identities[0].identityId"))
    }

    /** Ein ungültiger Effekt: Ob `target` fehlen darf, entfällt (SPEC-387 Nr. 9 b) (4) dritter Punkt). */
    @Test
    fun `ohne Wert des Effekts entfaellt die Pruefung des fehlenden Ziels`() {
        withRule(rule("bad", "relation.create", effect = "MAYBE")).rejected(violation("$RULE.effect", "bad"))
    }

    private fun expect(cases: Map<String, Pair<() -> ModelCheckReport, List<ModelContentError>>>) {
        for ((name, case) in cases) {
            val (report, expected) = case
            runCatching { report().rejected(*expected.toTypedArray()) }.onFailure { throw AssertionError(name, it) }
        }
    }

    private fun bad(
        vararg extra: Pair<String, Any>, actions: Array<String> = arrayOf("object.read"),
        resource: Any = typed("document"), effect: String = "ALLOWANCE",
    ) = rule("bad", *actions, resource = resource, effect = effect) + extra.toMap()

    private fun process(rule: Map<String, Any>) =
        rule + ("process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"))

    /**
     * Jede Lese-Regel einer Regel aus (4) dritter Punkt und der Typprüfung des obersten Knotens: Ohne Wert des
     * gelesenen Felds entfällt die Prüfung, der Bericht nennt allein den Verstoß, der den Wert nimmt (SPEC-387 Nr. 9 b)
     * (4)). Ein Feld, dessen Prüfung entfällt, hat keinen Wert; was es liest, entfällt ebenso.
     */
    @Test
    fun `jede Lese-Regel einer Regel schliesst ihren Folgeverstoss aus`() {
        val unknown = typed("nope")
        val relation = arrayOf("relation.create")
        expect(mapOf(
            "attributes liest actions" to
                ({ withRule(bad("attributes" to listOf("name"), actions = arrayOf("nope"))) } to
                    listOf(violation("$RULE.actions[0]", "bad"))),
            "relationTypes liest resource" to
                ({ withRule(bad("relationTypes" to listOf("document_unit"), resource = unknown)) } to
                    listOf(violation("$RULE.resource.typeId", "bad"))),
            "relationTypes liest actions" to
                ({ withRule(bad("relationTypes" to listOf("document_unit"), actions = arrayOf("nope"))) } to
                    listOf(violation("$RULE.actions[0]", "bad"))),
            "Eintrag von relationTypes liest resource" to
                ({ withRule(bad("relationTypes" to listOf("nope"), "target" to "ANY", actions = relation,
                    resource = unknown)) } to listOf(violation("$RULE.resource.typeId", "bad"))),
            "target liest resource" to
                ({ withRule(bad("target" to mapOf("typeId" to "role"), resource = unknown)) } to
                    listOf(violation("$RULE.resource.typeId", "bad"))),
            "target liest actions" to
                ({ withRule(bad("target" to "ANY", actions = arrayOf("nope"))) } to
                    listOf(violation("$RULE.actions[0]", "bad"))),
            "fehlendes target liest resource" to
                ({ withRule(bad(actions = relation, resource = unknown)) } to
                    listOf(violation("$RULE.resource.typeId", "bad"))),
            "fehlendes target liest actions" to
                ({ withRule(bad(actions = arrayOf("relation.create", "nope"))) } to
                    listOf(violation("$RULE.actions[1]", "bad"))),
            "leeres target liest effect" to
                ({ withRule(bad("target" to emptyMap<String, Any>(), actions = relation, effect = "MAYBE")) } to
                    listOf(violation("$RULE.effect", "bad"))),
            "typeId von target liest relationTypes" to
                ({ withRule(bad("relationTypes" to listOf("nope"), "target" to mapOf("typeId" to "role"),
                    actions = relation)) } to listOf(violation("$RULE.relationTypes[0]", "bad"))),
            "path von target liest relationTypes" to
                ({ withRule(bad("relationTypes" to listOf("nope"),
                    "target" to mapOf("path" to listOf(step("document_owner"))), actions = relation)) } to
                    listOf(violation("$RULE.relationTypes[0]", "bad"))),
            "target.* liest relationTypes" to
                ({ withRule(bad("relationTypes" to listOf("nope"),
                    "target" to mapOf("condition" to op("eq", attr("target", "nope"), text("x"))),
                    actions = relation)) } to
                    listOf(violation("$RULE.relationTypes[0]", "bad"))),
            "path liest resource" to
                ({ withRule(bad("path" to listOf(step("org_unit_parent")), resource = unknown)) } to
                    listOf(violation("$RULE.resource.typeId", "bad"))),
        ))
    }

    /** Wie oben für `process`, das jedes seiner sechs Felder liest, und für die Prüfung des obersten Knotens. */
    @Test
    fun `jede Lese-Regel des Prozesses und des Ausdrucks schliesst ihren Folgeverstoss aus`() {
        val unknown = typed("nope")
        val write = "attribute.write"
        val relation = arrayOf("relation.create")
        expect(mapOf(
            "process liest resource" to
                ({ withRule(process(bad(actions = arrayOf(write), resource = unknown))) } to
                    listOf(violation("$RULE.resource.typeId", "bad"))),
            "process liest actions" to
                ({ withRule(process(bad(actions = arrayOf("nope")))) } to listOf(violation("$RULE.actions[0]", "bad"))),
            "process liest permission" to
                ({ withRule(process(bad("permission" to "a b", actions = arrayOf(write)))) } to
                    listOf(violation("$RULE.permission", "bad"))),
            "process liest path" to
                ({ withRule(process(bad("path" to listOf(step("nope")), actions = arrayOf(write)))) } to
                    listOf(violation("$RULE.path[0].relation", "bad"))),
            "process liest condition" to
                ({ withRule(process(bad("condition" to op("eq", attr("subject", "nope"), text("x")),
                    actions = arrayOf(write)))) } to listOf(violation("$RULE.condition.args[0]", "bad"))),
            "process liest target" to
                ({ withRule(process(bad("target" to mapOf("path" to listOf(step("nope"))), actions = relation))) } to
                    listOf(violation("$RULE.target.path[0].relation", "bad"))),
            "attributeId eines geschuetzten Attributs liest typeId" to
                ({ check(model(protected = listOf(mapOf("typeId" to "nope", "attributeId" to "nope",
                    "onDenied" to "HIDE")))) } to listOf(violation("$.policyModel.protectedAttributes[0].typeId"))),
            "boolesches Ergebnis liest den obersten Knoten" to
                ({ withRule(bad("condition" to op("add", attr("resource", "nope"), integer("1")))) } to
                    listOf(violation("$RULE.condition.args[0]", "bad"))),
        ))
    }

    /**
     * Jede Lese-Regel eines Prüffalls aus (4) fünfter und sechster Punkt: Doppel, Verweise, `attributes` und
     * `undetermined`, die Felder der Ressource und `action` (SPEC-387 Nr. 9 b) (4)). Ein Feld, dessen Prüfung entfällt,
     * hat keinen Wert: `relationTypeId` der Anfrage ohne Typ der Ressource nimmt `targetRef` und `action` die Prüfung.
     */
    @Test
    fun `jede Lese-Regel eines Prueffalls schliesst ihren Folgeverstoss aus`() {
        val unit = obj("org_unit", UNIT)
        val resource = "$REQUEST.resource"
        val create = listOf(readRule(), rule("create", "object.create"))
        fun asking(request: Map<String, Any>, rules: List<Map<String, Any>> = listOf(readRule())) =
            check(model(rules = rules, cases = listOf(case(request = request))))
        val thing = mapOf("kind" to "THING", "typeId" to "document", "objectId" to DOCUMENT.toString(),
            "proposed" to mapOf("rank" to "2"))
        expect(mapOf(
            "Doppel von Objekten liest typeId" to
                ({ withState(state(objects = listOf(obj("nope", DOCUMENT), obj("nope", DOCUMENT), unit))) } to
                    listOf(violation("$STATE.objects[0].typeId"), violation("$STATE.objects[1].typeId"))),
            "Doppel von Beziehungen liest die Enden" to
                ({ withState(state(relations = List(2) { edge("document_unit", PARENT, UNIT) })) } to
                    listOf(violation("$STATE.relations[0].sourceId"), violation("$STATE.relations[1].sourceId"))),
            "attributes und undetermined lesen typeId" to
                ({ withState(state(objects = listOf(obj("nope", DOCUMENT, mapOf("x" to "1"), listOf("y")), unit))) } to
                    listOf(violation("$STATE.objects[0].typeId"))),
            "undetermined liest attributes" to
                ({ withState(state(objects = listOf(obj("document", DOCUMENT, mapOf("rank" to "x"), listOf("rank")),
                    unit))) } to listOf(violation("$STATE.objects[0].attributes.rank"))),
            "objectId liest typeId" to
                ({ asking(request(resource = objectResource("nope"))) } to listOf(violation("$resource.typeId"))),
            "targetRef liest relationTypeId" to
                ({ asking(request("relation.create") +
                    mapOf("relationTypeId" to "nope", "targetRef" to PARENT.toString())) } to
                    listOf(violation("$REQUEST.relationTypeId"))),
            "targetId einer vorgeschlagenen Beziehung liest relationTypeId" to
                ({ asking(request("object.create", mapOf("kind" to "NEW", "typeId" to "document", "proposedRelations" to
                    listOf(mapOf("relationTypeId" to "nope", "targetId" to PARENT.toString())))), create) } to
                    listOf(violation("$resource.proposedRelations[0].relationTypeId"))),
            "Felder der Ressource und action lesen kind" to
                ({ asking(request("attribute.read", thing)) } to listOf(violation("$resource.kind"))),
            "proposed liest typeId" to
                ({ asking(request("object.create", mapOf("kind" to "NEW", "typeId" to "nope",
                    "proposed" to mapOf("rank" to "x"))), create) } to listOf(violation("$resource.typeId"))),
            "attributeId liest typeId" to
                ({ asking(request("attribute.read", objectResource("nope")) + ("attributeId" to "nope")) } to
                    listOf(violation("$resource.typeId"))),
            "action liest attributeId" to
                ({ asking(request() + ("attributeId" to "nope")) } to listOf(violation("$REQUEST.attributeId"))),
            "action liest relationTypeId" to
                ({ asking(request() + mapOf("relationTypeId" to "nope", "targetRef" to UNIT.toString())) } to
                    listOf(violation("$REQUEST.relationTypeId"))),
            "relationTypeId ohne Typ der Ressource hat keinen Wert" to
                ({ asking(request(resource = objectResource("nope")) +
                    mapOf("relationTypeId" to "foo", "targetRef" to UNIT.toString())) } to
                    listOf(violation("$resource.typeId"))),
        ))
    }
}
