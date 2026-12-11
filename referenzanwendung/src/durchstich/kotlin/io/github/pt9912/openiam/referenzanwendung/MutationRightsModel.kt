package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.UUID

internal object MutationRightsModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val OTHER_LINK = "rights_probe_other"
    const val PERMISSION = "probe:read"
    const val GROUP = "rights_group"
    const val GROUP_OWNS = "rights_group_owns"
    const val GROUP_MEMBER = "rights_group_member"
    const val REPORT = "rights_report"
    const val REPORT_EMPLOYEE = "rights_report_employee"
    const val REPORT_MANAGER = "rights_report_manager"

    /** Berechtigung der Rolle [TEAM_ROLE]; die Regel `team` aus [background] nennt sie. */
    const val TEAM_PERMISSION = "probe:team"

    /** Wert von `x_department`, aus dem [backgroundRules] den Anzeigenamen, `summary` und die Entscheidung ableitet. */
    const val TEAM_VALUE = "berichte"

    /** Prozess aus [backgroundRules]. */
    const val TEAM_PROCESS = "team_nach_berechnung"

    /** Rolle mit [TEAM_PERMISSION], die der Prozess aus [backgroundRules] zuweist. */
    val TEAM_ROLE: UUID = UUID.fromString("6c1d2e3f-4a5b-4c6d-8e7f-90a1b2c3d4e5")

    /** Quelle eines abgeleiteten Rechts; [bytes] setzt ihre Regel `source`. */
    enum class Source { GROUP, MANAGER, DEPARTMENT }

    /**
     * Regelpaket des Prüftyps. [readAllowedAfter] setzt eine Leseregel über [LINK] mit Bedingung auf `summary`,
     * [plainRead] eine ohne Wertbedingung; [group] erlaubt `object.update` an einer Identität über ein Objekt des
     * Prüftyps, das über [LINK] auf sie und über [OTHER_LINK] auf den Handelnden zeigt. [prohibitions] setzt zwei
     * Verbote: Lesen eines Objekts des Prüftyps, das über [LINK] auf den Handelnden zeigt, und Ändern einer Identität
     * über ein Objekt wie bei [group]. [source] setzt die Regel `source` der Quelle, mit [prohibition] als Verbot,
     * sonst als Erlaubnis, dazu die Regeln aus [support].
     */
    fun bytes(
        version: String, readAllowedAfter: Boolean?, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false, source: Source? = null, prohibition: Boolean = false,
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
            if (source != null) {
                add(sourceRule(source, if (prohibition) "PROHIBITION" else "ALLOWANCE"))
                addAll(support(source))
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
     * Regel `source` mit der Berechtigung [PERMISSION] und dem Effekt [effect]: [Source.GROUP] betrifft `object.read`
     * am Objekt des Prüftyps, das eine Gruppe über [GROUP_OWNS] hält, deren [GROUP_MEMBER] die Identität ist;
     * [Source.MANAGER] betrifft `object.update` an einer Identität, auf die eine Unterstellung über [REPORT_EMPLOYEE]
     * zeigt, deren [REPORT_MANAGER] die Identität ist; [Source.DEPARTMENT] betrifft `object.read` am Objekt des
     * Prüftyps, wenn `subject.x_department` bei der Erlaubnis `review`, beim Verbot `gesperrt` ist.
     */
    private fun sourceRule(source: Source, effect: String): Map<String, Any> = when (source) {
        Source.GROUP -> rule("source", listOf("object.read"), resource(), effect) + mapOf(
            "permission" to PERMISSION, "path" to listOf(step(GROUP_OWNS, "REVERSE"), step(GROUP_MEMBER, "FORWARD")),
        )
        Source.MANAGER -> rule("source", listOf("object.update"), mapOf("typeId" to "identity"), effect) + mapOf(
            "permission" to PERMISSION,
            "path" to listOf(step(REPORT_EMPLOYEE, "REVERSE"), step(REPORT_MANAGER, "FORWARD")),
        )
        Source.DEPARTMENT -> rule("source", listOf("object.read"), resource(), effect) + mapOf(
            "permission" to PERMISSION,
            "condition" to mapOf("op" to "eq", "args" to listOf(
                mapOf("op" to "attr", "source" to "subject", "name" to "x_department"),
                mapOf("op" to "literal", "type" to "TEXT",
                    "value" to if (effect == "PROHIBITION") "gesperrt" else "review"),
            )),
        )
    }

    /**
     * Erlaubnisse ohne Berechtigung: an Gruppe und Unterstellung Ändern, Attributschreiben, Löschen sowie Anlegen und
     * Entfernen von Relationen zu jedem Ziel, bei [Source.DEPARTMENT] dazu Ändern und Attributschreiben an `identity`.
     */
    private fun support(source: Source): List<Map<String, Any>> = buildList {
        for (type in listOf(GROUP, REPORT)) {
            val actions = listOf("object.update", "object.delete", "attribute.write")
            add(rule("write_$type", actions, mapOf("typeId" to type)))
            add(rule("link_$type", listOf("relation.create", "relation.delete"), mapOf("typeId" to type)) +
                mapOf("target" to "ANY"))
        }
        if (source == Source.DEPARTMENT) {
            add(rule("identity_write", listOf("object.update", "attribute.write"), mapOf("typeId" to "identity")))
        }
    }

    /**
     * Regelpaket der Quellen: `summary` der Gruppe aus `x_given_name` über [GROUP_MEMBER], `summary` der Unterstellung
     * über [REPORT_MANAGER] und `x_display_name` der Identität aus `x_department`.
     */
    fun sourceCalculation(): ByteArray = """
        {"formatVersion":"1","packageId":"source-preview","version":"1","schemaRefs":["$GROUP","$REPORT","identity"],
         "rules":[{"ruleId":"group","typeId":"$GROUP","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$GROUP_MEMBER"]}
         }},{"ruleId":"report","typeId":"$REPORT","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$REPORT_MANAGER"]}
         }},{"ruleId":"department","typeId":"identity","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"x_display_name",
           "value":{"op":"attr","source":"resource","name":"x_department"}
         }}]}
    """.trimIndent().toByteArray()

    /**
     * Modell der Hintergrundverarbeitung: Steuerung der Regelpakete, Lesen und Ändern von Identitäten ohne
     * Berechtigung und die Regel `team`: `object.read` am Objekt des Prüftyps mit [TEAM_PERMISSION], dessen [LINK] auf
     * die Identität zeigt und dessen `summary` [TEAM_VALUE] ist. Keine Regel nennt den Prüftyp mit einer schreibenden
     * Aktion oder eine Zuweisung.
     */
    fun background(): ByteArray {
        val identity = mapOf("typeId" to "identity")
        val rules = listOf(
            rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
            rule("identity", listOf("object.read", "object.update", "attribute.write"), identity),
            rule("team", listOf("object.read"), resource()) + mapOf(
                "permission" to TEAM_PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
                "condition" to mapOf("op" to "eq", "args" to listOf(
                    mapOf("op" to "attr", "source" to "resource", "name" to "summary"),
                    mapOf("op" to "literal", "type" to "TEXT", "value" to TEAM_VALUE),
                )),
            ),
        )
        val objectId = "00000000-0000-0000-0000-000000000323"
        val case = mapOf("caseId" to "identity", "expected" to "ALLOW",
            "state" to mapOf("objects" to listOf(identity + mapOf("objectId" to objectId,
                "attributes" to mapOf("x_department" to "vertrieb")))),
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
     * aus `x_display_name` über [LINK] und der Prozess [TEAM_PROCESS], der bei jedem `ObjectChanged.v2` `UPDATED` einer
     * Identität, deren gespeichertes `x_display_name` [TEAM_VALUE] ist, ihr [TEAM_ROLE] zuweist.
     */
    fun backgroundRules(): ByteArray = """
        {"formatVersion":"1","packageId":"background","version":"1","schemaRefs":["$TYPE","identity"],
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
         "processes":[{"id":"$TEAM_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"in_team"},
             {"stepId":"route","type":"BRANCH","on":"check","then":"assign","otherwise":"END"},
             {"stepId":"assign","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
               "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
               "roleId":{"op":"literal","type":"UUID","value":"$TEAM_ROLE"}}}]}]}
    """.trimIndent().toByteArray()

    private fun resource() = mapOf("typeId" to TYPE)

    private fun step(relation: String, direction: String) =
        mapOf("relation" to relation, "direction" to direction, "repeat" to "ONCE")

    private fun rule(id: String, actions: List<String>, resource: Any, effect: String = "ALLOWANCE") =
        mapOf("ruleId" to id, "effect" to effect, "actions" to actions, "resource" to resource)

    private fun writeCase(): Map<String, Any> {
        val objectId = "00000000-0000-0000-0000-000000000075"
        val state = mapOf("objects" to listOf(resource() + mapOf("objectId" to objectId, "attributes" to
            mapOf("name" to "vorher"))))
        val request = mapOf(
            "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
            "action" to "object.update",
            "resource" to resource() + mapOf("kind" to "OBJECT", "objectId" to objectId),
        )
        return mapOf("caseId" to "write", "expected" to "ALLOW", "state" to state, "request" to request)
    }
}
