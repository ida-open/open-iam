package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.UUID

internal object MutationRightsModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val OTHER_LINK = "rights_probe_other"
    const val PERMISSION = "probe:read"

    /** Berechtigung der Rolle [TEAM_ROLE]; die Regel `team` aus [background] nennt sie. */
    const val TEAM_PERMISSION = "probe:team"

    /** Wert von `x_department`, aus dem [backgroundRules] den Anzeigenamen, `summary` und die Entscheidung ableitet. */
    const val TEAM_VALUE = "berichte"

    /** Prozess aus [backgroundRules]. */
    const val TEAM_PROCESS = "team_nach_berechnung"

    /** Prozess aus [backgroundLinkRules]. */
    const val LINK_PROCESS = "link_nach_berechnung"

    /** Prozess aus [backgroundObjectRules]. */
    const val OBJECT_PROCESS = "objekt_nach_berechnung"

    /** `name` des Objekts, das [OBJECT_PROCESS] anlegt. */
    const val CREATED_NAME = "angelegt"

    /** Rolle mit [TEAM_PERMISSION], die der Prozess aus [backgroundRules] zuweist. */
    val TEAM_ROLE: UUID = UUID.fromString("6c1d2e3f-4a5b-4c6d-8e7f-90a1b2c3d4e5")

    /**
     * Regelpaket des Prüftyps. [readAllowedAfter] setzt eine Leseregel über [LINK] mit Bedingung auf `summary`,
     * [plainRead] eine ohne Wertbedingung; [group] erlaubt `object.update` an einer Identität über ein Objekt des
     * Prüftyps, das über [LINK] auf sie und über [OTHER_LINK] auf den Handelnden zeigt. [prohibitions] setzt zwei
     * Verbote: Lesen eines Objekts des Prüftyps, das über [LINK] auf den Handelnden zeigt, und Ändern einer Identität
     * über ein Objekt wie bei [group].
     */
    fun bytes(
        version: String, readAllowedAfter: Boolean?, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false,
    ): ByteArray {
        val rules = buildList {
            add(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"))
            add(rule("write", listOf("object.create", "object.update", "object.delete", "attribute.write"), resource()))
            add(rule("link", listOf("relation.create", "relation.delete"), resource()) + mapOf("target" to "ANY"))
            add(rule("target", listOf("object.read"), mapOf("typeId" to "identity")))
            if (plainRead) add(rule("plain", listOf("object.read"), resource()) + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
            ))
            if (group) add(rule("group", listOf("object.update"), mapOf("typeId" to "identity")) + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
            ))
            if (prohibitions) {
                add(rule("deny_link", listOf("object.read"), resource(), "PROHIBITION") + mapOf(
                    "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
                ))
                add(rule("deny_group", listOf("object.update"), mapOf("typeId" to "identity"), "PROHIBITION") + mapOf(
                    "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
                ))
            }
            if (readAllowedAfter != null) {
                val expected = if (readAllowedAfter) "nachher" else "niemals"
                add(rule("read", listOf("object.read"), resource()) + mapOf(
                    "permission" to PERMISSION,
                    "path" to listOf(mapOf("relation" to LINK, "direction" to "FORWARD", "repeat" to "ONCE")),
                    "condition" to mapOf("op" to "eq", "args" to listOf(
                        mapOf("op" to "attr", "source" to "resource", "name" to "summary"),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to expected),
                    )),
                ))
            }
        }
        val model = mapOf("rules" to rules, "testCases" to listOf(writeCase()), "protectedAttributes" to emptyList<String>())
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "mutation-policy", "version" to version, "policyModel" to model,
        )).toByteArray()
    }

    fun calculation(): ByteArray = """
        {"formatVersion":"1","packageId":"relation-preview","version":"1","schemaRefs":["$TYPE","identity"],
         "rules":[{"ruleId":"summary","typeId":"$TYPE","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$LINK"]}
         }}]}
    """.trimIndent().toByteArray()

    /**
     * Modell der Hintergrundverarbeitung: Steuerung der Regelpakete, Lesen und Ändern von Identitäten ohne
     * Berechtigung und die Regel `team`: `object.read` am Objekt des Prüftyps mit [TEAM_PERMISSION], dessen [LINK] auf
     * die Identität zeigt und dessen Attribut [teamAttribute] [TEAM_VALUE] ist. Keine Regel nennt den Prüftyp mit einer
     * schreibenden Aktion oder eine Zuweisung.
     */
    fun background(teamAttribute: String = "summary"): ByteArray {
        val identity = mapOf("typeId" to "identity")
        val rules = listOf(
            rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
            rule("identity", listOf("object.read", "object.update", "attribute.write"), identity),
            rule("team", listOf("object.read"), resource()) + mapOf(
                "permission" to TEAM_PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
                "condition" to mapOf("op" to "eq", "args" to listOf(
                    mapOf("op" to "attr", "source" to "resource", "name" to teamAttribute),
                    mapOf("op" to "literal", "type" to "TEXT", "value" to TEAM_VALUE),
                )),
            ),
        )
        val objectId = "00000000-0000-0000-0000-000000000323"
        val case = mapOf("caseId" to "identity", "expected" to "ALLOW",
            "state" to mapOf(
                "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "relations" to emptyList<Any>(),
                "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                "objects" to listOf(identity + mapOf("objectId" to objectId,
                    "attributes" to mapOf("x_department" to "vertrieb"), "undetermined" to emptyList<String>())),
            ),
            "request" to mapOf(
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                "action" to "object.update", "resource" to identity + mapOf("kind" to "OBJECT", "objectId" to objectId),
            ))
        val model = mapOf("rules" to rules, "testCases" to listOf(case), "protectedAttributes" to emptyList<String>())
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "background-policy", "version" to "1", "policyModel" to model,
        )).toByteArray()
    }

    /**
     * Regelpaket der Hintergrundverarbeitung: `x_display_name` der Identität aus `x_department`, `summary` des Prüftyps
     * aus [summaryInput] über [LINK] und der Prozess [TEAM_PROCESS], der bei jedem `ObjectChanged.v2` `UPDATED` einer
     * Identität, deren gespeichertes `x_display_name` [TEAM_VALUE] ist, ihr [TEAM_ROLE] zuweist.
     */
    fun backgroundRules(version: String = "1", summaryInput: String = "x_display_name"): ByteArray = """
        {"formatVersion":"1","packageId":"background","version":"$version","schemaRefs":["$TYPE","identity"],
         "rules":[{"ruleId":"team_name","typeId":"identity","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"x_display_name",
           "value":{"op":"attr","source":"resource","name":"x_department"}
         }},{"ruleId":"summary","typeId":"$TYPE","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"$summaryInput","path":["$LINK"]}
         }},{"ruleId":"in_team","typeId":"identity","when":{"op":"eq","args":[
           {"op":"attr","source":"resource","name":"x_display_name"},
           {"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}
         ]},"effect":{"kind":"DECIDE","decision":"TEAM","explanation":"Anzeigename ist $TEAM_VALUE"}}],
         "processes":[{"id":"$TEAM_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"in_team"},
             {"stepId":"route","type":"BRANCH","on":"check","then":"assign","otherwise":"END"},
             {"stepId":"assign","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
               "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
               "roleId":{"op":"literal","type":"UUID","value":"$TEAM_ROLE"}}}]}]}
    """.trimIndent().toByteArray()

    /**
     * Regelpaket der Hintergrundverarbeitung mit Relationsbefehl: die Rechenregeln aus [backgroundRules] und der Prozess
     * [LINK_PROCESS], der bei jedem `ObjectChanged.v2` `UPDATED` einer Identität, deren gespeichertes `x_display_name`
     * [TEAM_VALUE] ist, [LINK] vom Objekt [probe] des Prüftyps zu ihr anlegt.
     */
    fun backgroundLinkRules(probe: UUID): ByteArray = """
        {"formatVersion":"1","packageId":"background-link","version":"1","schemaRefs":["$TYPE","identity"],
         "rules":[{"ruleId":"team_name","typeId":"identity","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"x_display_name",
           "value":{"op":"attr","source":"resource","name":"x_department"}
         }},{"ruleId":"summary","typeId":"$TYPE","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"x_display_name","path":["$LINK"]}
         }},{"ruleId":"in_team","typeId":"identity","when":{"op":"eq","args":[
           {"op":"attr","source":"resource","name":"x_display_name"},
           {"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}
         ]},"effect":{"kind":"DECIDE","decision":"TEAM","explanation":"Anzeigename ist $TEAM_VALUE"}}],
         "processes":[{"id":"$LINK_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"in_team"},
             {"stepId":"route","type":"BRANCH","on":"check","then":"link","otherwise":"END"},
             {"stepId":"link","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
               "relationTypeId":{"op":"literal","type":"TEXT","value":"$LINK"},
               "sourceId":{"op":"literal","type":"UUID","value":"$probe"},
               "targetId":{"op":"attr","source":"resource","name":"${'$'}id"}}}]}]}
    """.trimIndent().toByteArray()

    /**
     * Regelpaket der Hintergrundverarbeitung mit Objektbefehlen: `x_display_name` der Identität aus `x_department` und
     * der Prozess [OBJECT_PROCESS] bei jedem `ObjectChanged.v2` `UPDATED` einer Identität. Sein zweiter Schritt legt mit
     * `CREATE_OBJECT` ein Objekt des Prüftyps mit `name` [CREATED_NAME] an, vor dem `BRANCH`, wie SPEC-462 Nr. 1 a) es
     * für eine Anlage verlangt; ist das gespeicherte `x_display_name` [TEAM_VALUE], setzt der letzte mit
     * `UPDATE_OBJECT` `name` des Objekts [probe] des Prüftyps auf [TEAM_VALUE].
     */
    fun backgroundObjectRules(probe: UUID): ByteArray = """
        {"formatVersion":"1","packageId":"background-object","version":"1","schemaRefs":["$TYPE","identity"],
         "rules":[{"ruleId":"team_name","typeId":"identity","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"x_display_name",
           "value":{"op":"attr","source":"resource","name":"x_department"}
         }},{"ruleId":"in_team","typeId":"identity","when":{"op":"eq","args":[
           {"op":"attr","source":"resource","name":"x_display_name"},
           {"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}
         ]},"effect":{"kind":"DECIDE","decision":"TEAM","explanation":"Anzeigename ist $TEAM_VALUE"}}],
         "processes":[{"id":"$OBJECT_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"in_team"},
             {"stepId":"create","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT","fields":{
               "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},
               "properties":{"name":{"op":"literal","type":"TEXT","value":"$CREATED_NAME"}}}},
             {"stepId":"route","type":"BRANCH","on":"check","then":"update","otherwise":"END"},
             {"stepId":"update","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
               "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},
               "objectId":{"op":"literal","type":"UUID","value":"$probe"},
               "properties":{"name":{"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}}}}]}]}
    """.trimIndent().toByteArray()

    private fun resource() = mapOf("typeId" to TYPE)

    private fun step(relation: String, direction: String) =
        mapOf("relation" to relation, "direction" to direction, "repeat" to "ONCE")

    private fun rule(id: String, actions: List<String>, resource: Any, effect: String = "ALLOWANCE") =
        mapOf("ruleId" to id, "effect" to effect, "actions" to actions, "resource" to resource)

    private fun writeCase(): Map<String, Any> {
        val objectId = "00000000-0000-0000-0000-000000000075"
        val state = mapOf(
            "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "relations" to emptyList<Any>(),
            "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
            "objects" to listOf(resource() + mapOf("objectId" to objectId, "attributes" to
                mapOf("name" to "vorher"), "undetermined" to emptyList<String>())),
        )
        val request = mapOf(
            "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
            "action" to "object.update",
            "resource" to resource() + mapOf("kind" to "OBJECT", "objectId" to objectId),
        )
        return mapOf("caseId" to "write", "expected" to "ALLOW", "state" to state, "request" to request)
    }
}
