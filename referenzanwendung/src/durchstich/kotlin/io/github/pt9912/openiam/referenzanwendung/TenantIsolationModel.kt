package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.CLOSED
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.SOURCE
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.TARGET

/**
 * Berechtigungsmodell der Fälle zu Mandantengrenze und Leserechten. Jede Regel nennt den Handelnden über
 * `call.permissions`: [SETUP] darf alles außer an [TenantIsolationFixture.UNRULED], `query-1` bis `query-5` haben die
 * Leserechte der Rollenmatrix zu `SEC-29`; `query-3` liest nichts. In jedem Modell ist [LABEL] geschützt, und
 * `query-5` darf es allein an
 * Objekten mit [OPEN_AREA] lesen.
 */
internal object TenantIsolationModel {
    const val SETUP = "setup"

    /** Merkmal des Objekts, das `query-2` lesen darf, und der lesbaren Quellen und Ziele. */
    const val OPEN_AREA = "X"

    /** `code` des einzigen Objekts, das `query-4` lesen darf. */
    const val SHARED_CODE = "objekt-o"

    /** Geschütztes Attribut von [ITEM]. */
    const val SECRET = "secret"

    /** Attribut von [ITEM], über das für `query-5` das einzelne Objekt entscheidet. */
    const val LABEL = "label"

    fun query(number: Int) = "query-$number"

    /** [onDenied] ist die Festlegung für [SECRET]. Eine Erlaubnis zum Lesen von [SECRET] trifft `query-4` nicht. */
    fun policy(version: String, onDenied: String = "HIDE"): ByteArray = model(version, secretRules(),
        listOf(protection(SECRET, onDenied)))

    /** Modell ohne Festlegung für [SECRET]: Das Attribut folgt dem Objekt, soweit [prohibitions] es nicht sperren. */
    fun unprotected(version: String, vararg prohibitions: Map<String, Any>): ByteArray =
        model(version, prohibitions.toList(), emptyList())

    fun readProhibition() = prohibition("forbid_read", "attribute.read", permitted(4))

    fun writeProhibition() = prohibition("forbid_write", "attribute.write", permitted(1, 2, 3, 4, 5))

    private fun model(version: String, secret: List<Map<String, Any>>, protected: List<Map<String, Any>>): ByteArray =
        content("grenzmodell", version, "policyModel" to mapOf(
            "rules" to setupRules() + itemRules() + secret + labelRules() + relationRules(),
            "testCases" to listOf(updateCase()),
            "protectedAttributes" to protected + protection(LABEL, "HIDE"),
        ))

    /** Regelpaket mit einer Entscheidung ohne Bezug zum Mandanten. */
    fun rules(): ByteArray = content("grenzregeln", "1",
        "schemaRefs" to listOf(ITEM),
        "rules" to listOf(mapOf("ruleId" to "entscheidung", "typeId" to ITEM, "effect" to mapOf(
            "kind" to "DECIDE", "decision" to "JA", "explanation" to "immer",
        ))),
    )

    /** Entscheidung [id], wenn [SECRET] den Wert [value] trägt, und eine Abweisung, wenn dazu der Titel [title] gilt. */
    fun secretRules(id: String, value: String, title: String): ByteArray {
        val same = equal(SECRET, value)
        return content(id, "1", "schemaRefs" to listOf(ITEM), "rules" to listOf(
            mapOf("ruleId" to "gleich", "typeId" to ITEM, "when" to same,
                "effect" to mapOf("kind" to "DECIDE", "decision" to "JA", "explanation" to "gleich")),
            mapOf("ruleId" to "abweisung", "typeId" to ITEM, "when" to both(same, equal("title", title)),
                "effect" to mapOf("kind" to "REJECT", "code" to "Gleich")),
        ))
    }

    private fun setupRules(): List<Map<String, Any>> {
        val setup = permitted(SETUP)
        val writes = listOf("object.create", "object.read", "object.update", "object.delete")
        return listOf(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT", setup)) +
            listOf(ITEM, SOURCE, TARGET, CLOSED).map { rule("setup_$it", writes, type(it), setup) } +
            (rule("setup_link", listOf("relation.create", "relation.delete"), type(SOURCE), setup) + anyTarget())
    }

    /** Erlaubnisse für das geschützte [SECRET]. Zum Schreiben hat sie allein [SETUP]. */
    private fun secretRules(): List<Map<String, Any>> = listOf(
        rule("setup_secret", listOf("attribute.read", "attribute.write"), type(ITEM), permitted(SETUP)) + secretOnly(),
        rule("read_secret", listOf("attribute.read"), type(ITEM), permitted(1, 2, 5)) + secretOnly(),
    )

    /** Erlaubnisse für [LABEL]. Zum Schreiben hat sie allein [SETUP]. */
    private fun labelRules(): List<Map<String, Any>> = listOf(
        rule("setup_label", listOf("attribute.read", "attribute.write"), type(ITEM), permitted(SETUP)) + labelOnly(),
        rule("read_label", listOf("attribute.read"), type(ITEM), permitted(1, 2, 3, 4)) + labelOnly(),
        rule("read_label_area", listOf("attribute.read"), type(ITEM), both(permitted(5), equal("area", OPEN_AREA))) +
            labelOnly(),
    )

    private fun protection(attribute: String, onDenied: String): Map<String, Any> =
        mapOf("typeId" to ITEM, "attributeId" to attribute, "onDenied" to onDenied)

    private fun prohibition(id: String, action: String, condition: Any): Map<String, Any> =
        rule(id, listOf(action), type(ITEM), condition) + secretOnly() + ("effect" to "PROHIBITION")

    /** Lesen und Ändern von [ITEM]. */
    private fun itemRules(): List<Map<String, Any>> = listOf(
        rule("read_all", listOf("object.read"), type(ITEM), permitted(1, 5)),
        rule("read_area", listOf("object.read"), type(ITEM), both(permitted(2), equal("area", OPEN_AREA))),
        rule("read_one", listOf("object.read"), type(ITEM), both(permitted(4), equal("code", SHARED_CODE))),
        rule("update_all", listOf("object.update"), type(ITEM), permitted(1, 2, 3, 4, 5)),
    )

    private fun relationRules(): List<Map<String, Any>> {
        val all = permitted(1, 2, 3, 4, 5)
        val readers = permitted(1, 2, 4, 5)
        val open = both(readers, equal("area", OPEN_AREA))
        return listOf(
            rule("read_source", listOf("object.read"), type(SOURCE), open),
            rule("read_target", listOf("object.read"), type(TARGET), open),
            rule("link", listOf("relation.create"), type(SOURCE), all) + anyTarget(),
            rule("delete_target", listOf("object.delete"), type(TARGET), all),
        )
    }

    private fun content(id: String, version: String, vararg parts: Pair<String, Any>): ByteArray = CanonicalJson.write(
        mapOf("formatVersion" to "1", "packageId" to id, "version" to version) + parts,
    ).toByteArray()

    private fun rule(id: String, actions: List<String>, resource: Any, condition: Any): Map<String, Any> = mapOf(
        "ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource, "condition" to condition,
    )

    private fun type(id: String) = mapOf("typeId" to id)

    private fun secretOnly() = mapOf("attributes" to listOf(SECRET))

    private fun labelOnly() = mapOf("attributes" to listOf(LABEL))

    private fun anyTarget() = mapOf("relationTypes" to listOf(LINK), "target" to "ANY")

    private fun permitted(vararg numbers: Int): Any {
        val each = numbers.map { permitted(query(it)) }
        return each.singleOrNull() ?: mapOf("op" to "or", "args" to each)
    }

    private fun permitted(permission: String): Any =
        mapOf("op" to "containsItem", "args" to listOf(attribute("call", "permissions"), text(permission)))

    private fun both(left: Any, right: Any) = mapOf("op" to "and", "args" to listOf(left, right))

    private fun equal(name: String, value: String) =
        mapOf("op" to "eq", "args" to listOf(attribute("resource", name), text(value)))

    private fun attribute(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

    private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

    private fun updateCase(): Map<String, Any> {
        val item = type(ITEM) + ("objectId" to "00000000-0000-0000-0000-000000000798")
        val none = emptyList<Any>()
        val stored = item + mapOf("attributes" to mapOf("title" to "vorher"), "undetermined" to none)
        return mapOf(
            "caseId" to "aendern", "expected" to "ALLOW",
            "state" to mapOf("identities" to none, "principals" to none, "relations" to none, "roles" to none,
                "records" to none, "objects" to listOf(stored)),
            "request" to mapOf(
                "principal" to mapOf("issuer" to TenantIsolationFixture.ISSUER, "principalId" to SETUP),
                "action" to "object.update", "resource" to item + ("kind" to "OBJECT"),
            ),
            "call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to listOf(SETUP)),
        )
    }
}
