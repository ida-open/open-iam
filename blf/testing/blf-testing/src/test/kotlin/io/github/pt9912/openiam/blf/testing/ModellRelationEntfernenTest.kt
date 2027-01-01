package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT_LINK
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.PARENT
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.REGISTRY
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Entfernen einer Relation, die an der Quelle nicht vorhanden ist, über `ObjectComponent` mit
 * `DefaultAuthorizationStep` und `TenantModelPolicy` ([ModellWelt]): Die Existenzaussage entscheidet allein die
 * Typfrage `object.read` auf `ALL_OF_TYPE` des Quell- und des Zieltyps; eine Frage `relation.delete` ohne Ziel entsteht nicht. Jeder
 * Stand hat einen eigenen Mandanten mit dem Dokument [DOCUMENT_ID], der Einheit [PARENT], einem zweiten Dokument
 * [OTHER] und dessen Relation [FOREIGN] zur Einheit.
 */
class ModellRelationEntfernenTest {
    private val welt = ModellWelt()
    private val keys = Freigabe()

    /**
     * `deleteRelation` mit einer `relationId`, die im Mandanten fehlt: Mit Lesen beider Typen ohne Bedingung ist es
     * `OBJECT_NOT_FOUND` mit Audit der Abweisung, mit und ohne Erlaubnis von `relation.delete`; mit eingeschränktem
     * Lesen und ohne Lesen eines der beiden Typen ist es `ACCESS_DENIED`, auch wenn `relation.delete` erlaubt ist. Eine nicht deklarierte
     * `relationTypeId` entscheidet die Typfrage über einen Typ ohne Erlaubnis: `ACCESS_DENIED`.
     *
     * @spec SPEC-440 Nr. 4 e) deleteRelation einer nicht vorhandenen relationId
     * @spec SPEC-126 Existenzaussage auf Typebene
     * @spec SPEC-382 Nr. 1 h) keine Relationsfrage ohne Ziel
     */
    @Test
    fun `deleteRelation einer unbekannten Relation entscheidet die Typfrage`() {
        val unknown = UUID(7, 1)
        assertRejected(ErrorCode.OBJECT_NOT_FOUND, listOf(READ, READ_UNIT, DELETE)) { deleteRelation(it, unknown) }
        assertRejected(ErrorCode.OBJECT_NOT_FOUND, listOf(READ, READ_UNIT)) { deleteRelation(it, unknown) }
        for (rules in listOf(listOf(READ_RESTRICTED, READ_UNIT, DELETE), listOf(READ, DELETE), listOf(READ_UNIT))) {
            assertRejected(ErrorCode.ACCESS_DENIED, rules) { deleteRelation(it, unknown) }
        }
        assertRejected(ErrorCode.ACCESS_DENIED, listOf(DELETE)) { deleteRelation(it, unknown) }
        assertRejected(ErrorCode.ACCESS_DENIED, listOf(READ, READ_UNIT, DELETE)) {
            deleteRelation(it, unknown, relationTypeId = "document_nowhere")
        }
    }

    /**
     * `update` mit einer `removeRelations`-Kennung, die im Mandanten fehlt oder an einer anderen Quelle hängt, gilt an
     * dieser Quelle als unbekannt: Mit Lesen beider Typen ist es `OBJECT_NOT_FOUND` mit Audit der Abweisung, mit und ohne
     * Erlaubnis von `relation.delete`; ohne Lesen ist es `ACCESS_DENIED`.
     *
     * @spec SPEC-440 Nr. 2 c) removeRelations mit Kennung, die zur Quelle nicht gehört
     * @spec SPEC-126 Existenzaussage auf Typebene
     */
    @Test
    fun `update mit unbekannter Relation in removeRelations entscheidet die Typfrage`() {
        for (relationId in listOf(UUID(7, 2), FOREIGN)) {
            assertRejected(ErrorCode.OBJECT_NOT_FOUND, listOf(UPDATE, READ, READ_UNIT, DELETE)) {
                removeOnUpdate(it, relationId)
            }
            assertRejected(ErrorCode.OBJECT_NOT_FOUND, listOf(UPDATE, READ, READ_UNIT)) { removeOnUpdate(it, relationId) }
            assertRejected(ErrorCode.ACCESS_DENIED, listOf(UPDATE, READ, DELETE)) { removeOnUpdate(it, relationId) }
        }
        assertRejected(ErrorCode.ACCESS_DENIED, listOf(UPDATE, DELETE)) { removeOnUpdate(it, UUID(7, 2)) }
    }

    /**
     * Gegenprobe: Für eine vorhandene Relation fragt `deleteRelation` `relation.delete` mit dem Ziel. Ohne Erlaubnis
     * dafür ist es `ACCESS_DENIED`; mit ihr besteht die Frage, und der Port weist erst danach ab, weil die Welt keine
     * Rechteprüfung bindet und ein Modell aktiv ist (`POLICY_UNAVAILABLE` mit Audit).
     *
     * @spec SPEC-382 Nr. 1 h) Relationsfrage mit Ziel
     * @spec SPEC-440 Nr. 5 e) und k) Fragen vor der Prüfung auf eigene Vorteile
     */
    @Test
    fun `deleteRelation einer vorhandenen Relation fragt mit Ziel`() {
        assertRejected(ErrorCode.ACCESS_DENIED, listOf(READ, READ_UNIT), own = true) { deleteRelation(it, OWN) }
        assertRejected(ErrorCode.POLICY_UNAVAILABLE, listOf(READ, READ_UNIT, DELETE), own = true) {
            deleteRelation(it, OWN)
        }
    }

    private fun deleteRelation(scope: TransactionScope.Tenant, id: UUID, relationTypeId: String = DOCUMENT_LINK) =
        welt.objectPort.deleteRelation(welt.context(scope), RelationDeletion("loeschen", relationTypeId, id, 1))

    private fun removeOnUpdate(scope: TransactionScope.Tenant, id: UUID) = welt.objectPort.update(
        welt.context(scope),
        ObjectUpdate("aendern", DOCUMENT, DOCUMENT_ID, 1, emptyMap(), removeRelations = listOf(
            RelationToRemove(DOCUMENT_LINK, id, 1),
        )),
    )

    /** Abweisung mit [code]; ausser bei `ACCESS_DENIED` aus der Policy steht sie als Audit `REJECTED` in der Kette. */
    private fun assertRejected(
        code: ErrorCode, rules: List<Map<String, Any>>, own: Boolean = false, call: (TransactionScope.Tenant) -> Any,
    ) {
        val scope = prepared(rules, own)
        val failure = assertThrows<BlfException> { call(scope) }
        assertEquals(code, failure.code, "Regeln ${rules.map { it["ruleId"] }}")
        val audited = welt.events(scope).filter { it.outcome == "REJECTED" }.map { it.reasonCode }
        assertEquals(if (code == ErrorCode.ACCESS_DENIED) emptyList() else listOf(code.name), audited)
    }

    private fun prepared(rules: List<Map<String, Any>>, own: Boolean = false): TransactionScope.Tenant {
        val scope = welt.tenant(keys)
        welt.install(scope, keys, model(rules))
        val tenant = scope.tenantId
        val document = checkNotNull(REGISTRY.snapshot(DOCUMENT)).version
        val unit = checkNotNull(REGISTRY.snapshot("org_unit")).version
        val name = mapOf("name" to TypedValue.Text("sichtbar"))
        val links = listOfNotNull(
            RelationInstance(tenant, FOREIGN, DOCUMENT_LINK, OTHER, PARENT, 1),
            RelationInstance(tenant, OWN, DOCUMENT_LINK, DOCUMENT_ID, PARENT, 1).takeIf { own },
        )
        welt.put(scope, listOf(
            ObjectInstance(tenant, DOCUMENT_ID, DOCUMENT, document, 1, name),
            ObjectInstance(tenant, OTHER, DOCUMENT, document, 1, name),
            ObjectInstance(tenant, PARENT, "org_unit", unit, 1, mapOf("name" to TypedValue.Text("oben"))),
        ), links)
        return scope
    }

    private companion object {
        val OTHER: UUID = UUID(0, 40)
        val FOREIGN: UUID = UUID(0, 41)
        val OWN: UUID = UUID(0, 42)

        val READ = rule("lesen", "object.read")
        val READ_RESTRICTED = rule("lesen_eingeschraenkt", "object.read") + ("condition" to mapOf(
            "op" to "eq", "args" to listOf(
                mapOf("op" to "attr", "source" to "resource", "name" to "name"),
                mapOf("op" to "literal", "type" to "TEXT", "value" to "sichtbar"),
            ),
        ))
        val READ_UNIT = rule("einheit_lesen", "object.read", "org_unit")
        val UPDATE = rule("aendern", "object.update")
        val DELETE = rule("entfernen", "relation.delete") + ("target" to "ANY")

        fun rule(id: String, action: String, typeId: String = DOCUMENT): Map<String, Any> = mapOf(
            "ruleId" to id, "actions" to listOf(action), "effect" to "ALLOWANCE",
            "resource" to mapOf("typeId" to typeId),
        )

        /** Modell mit [rules] und einem Prüffall `object.delete`, den keine Regel erlaubt. */
        fun model(rules: List<Map<String, Any>>): ByteArray {
            val document = mapOf("typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString(),
                "attributes" to mapOf("name" to "sichtbar"), "undetermined" to emptyList<String>())
            val request = mapOf(
                "action" to "object.delete",
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "operator"),
                "resource" to mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString()),
            )
            val state = mapOf(
                "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "objects" to listOf(document),
                "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
            )
            val case = mapOf("caseId" to "control", "expected" to "DENY", "request" to request, "state" to state)
            val pkg = mapOf("formatVersion" to "1", "packageId" to "relation-entfernen", "version" to "1",
                "policyModel" to mapOf(
                    "rules" to rules, "protectedAttributes" to emptyList<Any>(), "testCases" to listOf(case),
                ))
            return CanonicalJson.write(pkg).toByteArray()
        }
    }
}
