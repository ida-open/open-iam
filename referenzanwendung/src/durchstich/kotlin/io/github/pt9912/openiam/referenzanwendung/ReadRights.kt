package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.BACK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.MARK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.STATUS
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.TARGET
import java.util.UUID

/**
 * Rechte der Fälle zum Leserecht vor dem Ändern und zum Lesestand, einmal als Regeln des Mandantenmodells und einmal als
 * Antwort der eigenen Umsetzung ([decide], [decideByStatus]). Jede Berechtigung steht in `call.permissions`.
 */
internal object ReadRights {
    /** Anlegen, Ändern, Löschen, Attribute schreiben und Relationen beider Typen zu jedem Ziel. */
    const val WRITE = "schreiben"
    const val READ_ITEM = "objekt-lesen"

    /** `object.read` allein an dem [ITEM] mit `code` [ONE]. */
    const val READ_ONE = "eines-lesen"
    const val READ_TARGET = "ziel-lesen"
    const val READ_MARK = "a-lesen"

    /** `object.read` für jede Typkennung, auch eine, die kein Typ trägt; allein die eigene Umsetzung kennt es. */
    const val READ_ANY = "alles-lesen"
    const val ONE = "objekt-o"
    const val OPEN = "offen"
    const val SECRET = "geheim"
    private const val CONTROL = "steuern"
    val SETUP = setOf(CONTROL, WRITE, READ_ITEM, READ_TARGET, READ_MARK)
    private val RULE_PACKAGES = listOf("rulepackage.submit", "rulepackage.activate")
    private val WRITES = listOf("object.create", "object.update", "object.delete", "attribute.write")

    /** Dieselben Antworten wie [model] mit `HIDE`. */
    fun decide(view: PolicyReadView, request: PolicyRequest): Outcome = decide(view, request, Outcome.HIDE)

    fun decide(view: PolicyReadView, request: PolicyRequest, onDenied: Outcome): Outcome {
        val rights = request.call?.permissions.orEmpty()
        val resource = request.resource
        val allowed = when {
            request.action in RULE_PACKAGES -> CONTROL in rights
            request.action == "object.read" -> when (resource.typeId) {
                ITEM -> READ_ITEM in rights || READ_ONE in rights && view.value(resource.objectId, "code") == ONE
                TARGET -> READ_TARGET in rights
                else -> false
            } || READ_ANY in rights
            request.action == "attribute.read" -> resource.attributeId != MARK || READ_MARK in rights
            else -> WRITE in rights
        }
        return if (allowed) Outcome.ALLOW else if (request.action == "attribute.read") onDenied else Outcome.DENY
    }

    /**
     * Liest den Status in der Lesesicht: Ohne [READ_MARK] ist [MARK] allein bei [OPEN] lesbar, ein Ziel ohne
     * [READ_TARGET] ebenso. Eine Frage zum ganzen Typ nennt keinen Status und wird erlaubt.
     */
    fun decideByStatus(view: PolicyReadView, request: PolicyRequest): Outcome {
        val rights = request.call?.permissions.orEmpty()
        val resource = request.resource
        val open = resource.kind != ResourceKind.OBJECT ||
            view.find(checkNotNull(resource.typeId), checkNotNull(resource.objectId))?.properties?.get(STATUS) ==
            TypedValue.Text(OPEN)
        return when {
            request.action == "attribute.read" && resource.attributeId == MARK && READ_MARK !in rights ->
                if (open) Outcome.ALLOW else Outcome.HIDE
            request.action == "object.read" && resource.typeId == TARGET && READ_TARGET !in rights ->
                if (open) Outcome.ALLOW else Outcome.DENY
            else -> decide(view, request)
        }
    }

    private fun PolicyReadView.value(id: UUID?, name: String): String? =
        id?.let { (find(ITEM, it)?.properties?.get(name) as? TypedValue.Text)?.value }

    /** Modell zu [decide]; [onDenied] ist die Festlegung für [MARK]. */
    fun model(version: String, onDenied: String): ByteArray = model(version, onDenied, listOf(
        rule("mark", listOf("attribute.read"), ITEM, holds(READ_MARK)) + ("attributes" to listOf(MARK)),
        rule("ziel", listOf("object.read"), TARGET, holds(READ_TARGET)),
    ))

    /** Modell zu [decideByStatus]. */
    fun modelByStatus(version: String): ByteArray {
        val open = equal(STATUS, OPEN)
        return model(version, "HIDE", listOf(ITEM, TARGET).map { type ->
            rule("mark_$type", listOf("attribute.read"), type, call("or", holds(READ_MARK), open)) +
                ("attributes" to listOf(MARK))
        } + rule("ziel", listOf("object.read"), TARGET, call("or", holds(READ_TARGET), open)))
    }

    private fun model(version: String, onDenied: String, reads: List<Map<String, Any>>): ByteArray {
        val rules = listOf(mapOf("ruleId" to "steuern", "effect" to "ALLOWANCE", "actions" to RULE_PACKAGES,
            "resource" to "TENANT", "condition" to holds(CONTROL))) +
            listOf(ITEM to LINK, TARGET to BACK).flatMap { (type, link) -> listOf(
                rule("write_$type", WRITES - "attribute.write", type, holds(WRITE)),
                rule("write_mark_$type", listOf("attribute.write"), type, holds(WRITE)) + ("attributes" to listOf(MARK)),
                rule("link_$type", listOf("relation.create", "relation.delete"), type, holds(WRITE)) +
                    mapOf("relationTypes" to listOf(link), "target" to "ANY"),
            ) } +
            rule("objekt", listOf("object.read"), ITEM, holds(READ_ITEM)) +
            rule("eines", listOf("object.read"), ITEM, call("and", holds(READ_ONE), equal("code", ONE))) + reads
        return content("leserechte", version, "policyModel" to mapOf(
            "rules" to rules, "testCases" to listOf(updateCase()),
            "protectedAttributes" to protectedTypes(reads).map {
                mapOf("typeId" to it, "attributeId" to MARK, "onDenied" to onDenied)
            },
        ))
    }

    private fun protectedTypes(reads: List<Map<String, Any>>): List<String> = reads.filter { "attributes" in it }
        .map { (it.getValue("resource") as Map<*, *>)["typeId"] as String }

    /** Regelpaket [id] mit einer Entscheidung, wenn [MARK] am Objekt oder über [path] den Wert [value] trägt. */
    fun rules(id: String, value: String, vararg path: String): ByteArray {
        val mark = mapOf("op" to "attr", "source" to "resource", "name" to MARK) +
            if (path.isEmpty()) emptyMap() else mapOf("path" to path.toList())
        return content(id, "1", "schemaRefs" to listOf(ITEM), "rules" to listOf(mapOf(
            "ruleId" to id, "typeId" to ITEM, "when" to call(if (path.isEmpty()) "eq" else "containsItem", mark, text(value)),
            "effect" to mapOf("kind" to "DECIDE", "decision" to "JA", "explanation" to "Treffer"),
        )))
    }

    /** Regelpaket [id], das [title] am Objekt abweist, solange [MARK] den Wert [value] trägt. */
    fun rejection(id: String, value: String, title: String): ByteArray =
        content(id, "1", "schemaRefs" to listOf(ITEM), "rules" to listOf(mapOf(
            "ruleId" to id, "typeId" to ITEM, "when" to call("and", equal(MARK, value), equal("title", title)),
            "effect" to mapOf("kind" to "REJECT", "code" to "Treffer"),
        )))

    private fun content(id: String, version: String, vararg parts: Pair<String, Any>): ByteArray = CanonicalJson.write(
        mapOf("formatVersion" to "1", "packageId" to id, "version" to version) + parts,
    ).toByteArray()

    private fun rule(id: String, actions: List<String>, type: String, condition: Any): Map<String, Any> = mapOf(
        "ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to mapOf("typeId" to type),
        "condition" to condition,
    )

    private fun holds(permission: String) = call("containsItem", attribute("call", "permissions"), text(permission))

    private fun equal(name: String, value: String) = call("eq", attribute("resource", name), text(value))

    private fun call(op: String, vararg args: Any) = mapOf("op" to op, "args" to args.toList())

    private fun attribute(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

    private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

    private fun updateCase(): Map<String, Any> {
        val item = mapOf("typeId" to ITEM, "objectId" to "00000000-0000-0000-0000-000000000820")
        val none = emptyList<Any>()
        return mapOf(
            "caseId" to "aendern", "expected" to "ALLOW",
            "state" to mapOf("identities" to none, "principals" to none, "relations" to none, "roles" to none,
                "records" to none, "objects" to listOf(item + mapOf("attributes" to emptyMap<String, Any>(),
                    "undetermined" to none))),
            "request" to mapOf(
                "principal" to mapOf("issuer" to TenantIsolationFixture.ISSUER, "principalId" to "aufbau"),
                "action" to "object.update", "resource" to item + ("kind" to "OBJECT"),
            ),
            "call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to listOf(WRITE)),
        )
    }
}
