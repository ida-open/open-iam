package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.UUID

internal object MutationRightsModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val OTHER_LINK = "rights_probe_other"
    const val PERMISSION = "probe:read"

    /** Angabe im Sicherheitskontext von [MutationRightsFixture.contextOf]. */
    const val CHANGER = "iam-admin"

    /** Prüftyp der Neuberechnung nach einem Restore und seine Beziehungen. */
    const val RESTORE_TYPE = "rights_restore"
    const val RESTORE_OWNER = "rights_restore_owner"
    const val RESTORE_KEEPER = "rights_restore_keeper"
    const val RESTORE_PEER = "rights_restore_peer"
    const val RESTORE_BLOCKER = "rights_restore_blocker"

    /** Typ hinter [RESTORE_BLOCKER]; sein `name` hält jedes berechnete Attribut des Prüftyps auf [LOCKED]. */
    const val BLOCKER_TYPE = "rights_blocker"
    const val LOCKED = "gesperrt"
    const val FREE = "frei"

    /** Attribut, dessen Regel über einen vorgemerkten Zugriff zur Identität führt. */
    const val PLANNED = "via_planned"

    /** Berechnete Attribute von [RESTORE_TYPE], je eines mit eigenem Regelpaket und eigener Regel. */
    val RESTORE_ATTRIBUTES = listOf("via_path", "neutral", "pathless", "via_target", PLANNED)

    /** Berechtigung der Rolle [TEAM_ROLE]; die Regel `team` aus [background] nennt sie. */
    const val TEAM_PERMISSION = "probe:team"

    /** Wert von `x_department`, aus dem [backgroundRules] den Anzeigenamen, `summary` und die Entscheidung ableitet. */
    const val TEAM_VALUE = "berichte"

    /** Prozess aus [backgroundRules]. */
    const val TEAM_PROCESS = "team_nach_berechnung"

    /** Prozess aus [revocationRules], der [TEAM_ROLE] beendet. */
    const val REVOKE_PROCESS = "rolle_entziehen"

    /** Wert von `x_given_name`, bei dem [revocationRules] die Rolle zuweist. */
    const val GRANT_VALUE = "geben"

    /** Prozess aus [backgroundLinkRules]. */
    const val LINK_PROCESS = "link_nach_berechnung"

    /** Prozess aus [backgroundObjectRules]. */
    const val OBJECT_PROCESS = "objekt_nach_berechnung"

    /** Prozesse aus [emittedLinkRules] und der Ereignistyp zwischen ihnen. */
    const val EMIT_PROCESS = "melden"
    const val EMITTED_LINK_PROCESS = "link_nach_meldung"
    const val DECLARED_EVENT = "Gemeldet.v1"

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
        prohibitions: Boolean = false, catchupPermission: String? = null,
    ): ByteArray {
        val rules = buildList {
            add(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"))
            add(rule("write", listOf("object.create", "object.update", "object.delete", "attribute.write"), resource()))
            add(rule("link", listOf("relation.create", "relation.delete"), resource()) + mapOf("target" to "ANY"))
            add(readForChange(TYPE))
            add(rule("target", listOf("object.read"), mapOf("typeId" to "identity")))
            if (catchupPermission != null) add(rule("input", listOf("object.update", "attribute.write"), mapOf("typeId" to "identity")))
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
                val condition = mapOf("op" to "eq", "args" to listOf(
                    mapOf("op" to "attr", "source" to "resource", "name" to "summary"),
                    mapOf("op" to "literal", "type" to "TEXT", "value" to expected),
                ))
                val read = rule("read", listOf("object.read"), resource())
                if (catchupPermission == null) {
                    add(read + mapOf(
                        "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")), "condition" to condition,
                    ))
                } else {
                    val supplied = mapOf("op" to "containsItem", "args" to listOf(
                        mapOf("op" to "attr", "source" to "call", "name" to "permissions"),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to catchupPermission),
                    ))
                    add(read + ("condition" to mapOf("op" to "and", "args" to listOf(supplied, condition))))
                }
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
     * schreibenden Aktion oder eine Zuweisung. Mit [ownName] erlaubt die Regel
     * `eigen` Inhabern von [TEAM_PERMISSION] das Löschen einer Identität, deren `x_display_name` [TEAM_VALUE] ist. Mit
     * [probeUpdate] erlaubt die Regel `pruefobjekt` das Ändern des Prüftyps, dazu Aufrufern mit [CHANGER] sein Lesen; eine
     * Beziehung erlaubt auch sie nicht.
     */
    fun background(
        teamAttribute: String = "summary", ownName: Boolean = false, probeUpdate: Boolean = false,
    ): ByteArray {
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
        ) + listOfNotNull((rule("eigen", listOf("object.delete"), identity) + mapOf(
            "permission" to TEAM_PERMISSION,
            "condition" to mapOf("op" to "eq", "args" to listOf(
                mapOf("op" to "attr", "source" to "resource", "name" to "x_display_name"),
                mapOf("op" to "literal", "type" to "TEXT", "value" to TEAM_VALUE),
            )),
        )).takeIf { ownName }) + if (probeUpdate) listOf(
            rule("pruefobjekt", listOf("object.update", "attribute.write"), resource()), readForChange(TYPE),
        ) else emptyList()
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

    /** Regelpaket allein mit der Berechnung von `x_display_name` einer Identität aus [input]. */
    fun nameCalculation(version: String, input: String): ByteArray = """
        {"formatVersion":"1","packageId":"name-berechnung","version":"$version","schemaRefs":["identity"],
         "rules":[{"ruleId":"name","typeId":"identity","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"x_display_name",
           "value":{"op":"attr","source":"resource","name":"$input"}}}]}
    """.trimIndent().toByteArray()

    /**
     * Regelpaket mit zwei Prozessen bei jedem `ObjectChanged.v2` `UPDATED` einer Identität: Der erste weist ihr
     * [TEAM_ROLE] zu, wenn `x_given_name` [GRANT_VALUE] ist. [REVOKE_PROCESS] beendet die Rolle, außer
     * `x_given_name` ist [GRANT_VALUE] oder das berechnete `x_display_name` ist [TEAM_VALUE].
     */
    fun revocationRules(): ByteArray {
        fun equal(name: String, value: String) = """{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"$name"},{"op":"literal","type":"TEXT","value":"$value"}]}"""
        fun decide(id: String, condition: String) = """{"ruleId":"$id","typeId":"identity","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"trifft zu"}}"""
        fun process(id: String, rule: String, then: String, otherwise: String, step: String, command: String) = """
            {"id":"$id","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
             "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"$rule"},
               {"stepId":"route","type":"BRANCH","on":"check","then":"$then","otherwise":"$otherwise"},
               {"stepId":"$step","type":"APPLY_COMMAND","commandType":"$command","fields":{
                 "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "roleId":{"op":"literal","type":"UUID","value":"$TEAM_ROLE"}}}]}"""
        val grant = equal("x_given_name", GRANT_VALUE)
        val keep = """{"op":"or","args":[$grant,${equal("x_display_name", TEAM_VALUE)}]}"""
        return """{"formatVersion":"1","packageId":"rollen-entzug","version":"1","schemaRefs":["identity"],
            "rules":[${decide("geben", grant)},${decide("bleibt", keep)}],
            "processes":[${process("rolle_geben", "geben", "assign", "END", "assign", "ASSIGN_ROLE")},
              ${process(REVOKE_PROCESS, "bleibt", "END", "revoke", "revoke", "END_ASSIGNMENT")}]}""".toByteArray()
    }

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

    /** Jede Änderung einer Identität setzt beim Rolleninhaber [holder] die Abteilung auf [TEAM_VALUE]. */
    fun linkCommand(holder: UUID): ByteArray = """
        {"formatVersion":"1","packageId":"abteilung","version":"1","schemaRefs":["identity"],
         "rules":[],"processes":[{"id":"abteilung_setzen",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
             "typeId":{"op":"literal","type":"TEXT","value":"identity"},
             "objectId":{"op":"literal","type":"UUID","value":"$holder"},
             "properties":{"x_department":{"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}}}}]}]}
    """.trimIndent().toByteArray()

    enum class PathToLink { START, RECALCULATE, WAIT, COMMAND }

    /** Die Quelle und das Ziel des Befehls sind Literale. Die Urheber erreichen ihn allein über den Auslöser. */
    fun benefitRules(path: PathToLink, link: UUID, recipient: UUID, person: UUID): ByteArray {
        val probeChange = """{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"UPDATED"}"""
        val identityChange = """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"}"""
        val first = if (path == PathToLink.COMMAND) """
            {"id":"abteilung_setzen","trigger":$probeChange,"steps":[{
             "stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
               "typeId":{"op":"literal","type":"TEXT","value":"identity"},
               "objectId":{"op":"literal","type":"UUID","value":"$person"},
               "properties":{"x_department":{"op":"literal","type":"TEXT","value":"$TEAM_VALUE"}}}}]},
        """ else ""
        val wait = if (path == PathToLink.WAIT) """
            {"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
             "change":"UPDATED","timeoutSeconds":"3600"},
        """ else ""
        val rule = if (path == PathToLink.RECALCULATE) """
            {"ruleId":"summary","typeId":"$TYPE","effect":{
              "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
              "value":{"op":"attr","source":"resource","name":"x_department","path":["$LINK"]}}}
        """ else ""
        val start = if (path == PathToLink.WAIT || path == PathToLink.RECALCULATE) probeChange else identityChange
        return """
            {"formatVersion":"1","packageId":"vorteil","version":"1","schemaRefs":["$TYPE","identity"],
             "rules":[$rule],"processes":[$first
               {"id":"vorteil","trigger":$start,"steps":[$wait
                 {"stepId":"link","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
                   "relationTypeId":{"op":"literal","type":"TEXT","value":"$LINK"},
                   "sourceId":{"op":"literal","type":"UUID","value":"$link"},
                   "targetId":{"op":"literal","type":"UUID","value":"$recipient"}}},
                 {"stepId":"danach","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT","fields":{
                   "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},
                   "properties":{"name":{"op":"literal","type":"TEXT","value":"$CREATED_NAME"}}}}]}]}
        """.trimIndent().toByteArray()
    }

    /**
     * Zwei Prozesse, verbunden allein über [DECLARED_EVENT]: [EMIT_PROCESS] erzeugt es bei der Änderung einer Identität,
     * [EMITTED_LINK_PROCESS] wartet ab der Änderung eines Objekts des Prüftyps darauf und legt danach [LINK] von [probe]
     * zu [target] an. Beide Kennungen sind Literale; kein Schritt liest einen Wert eines Objekts.
     */
    fun emittedLinkRules(probe: UUID, target: UUID): ByteArray = """
        {"formatVersion":"1","packageId":"emitted-link","version":"1","schemaRefs":["$TYPE","identity"],"rules":[],
         "processes":[{"id":"$EMIT_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
           "steps":[{"stepId":"melden","type":"EMIT_EVENT","eventType":"$DECLARED_EVENT"}]},
          {"id":"$EMITTED_LINK_PROCESS",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"UPDATED"},
           "steps":[{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$DECLARED_EVENT","timeoutSeconds":"3600"},
             {"stepId":"link","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
               "relationTypeId":{"op":"literal","type":"TEXT","value":"$LINK"},
               "sourceId":{"op":"literal","type":"UUID","value":"$probe"},
               "targetId":{"op":"literal","type":"UUID","value":"$target"}}}]}]}
    """.trimIndent().toByteArray()

    /**
     * Modell der Neuberechnung nach einem Restore: je Attribut von [RESTORE_ATTRIBUTES] eine Regel mit [PERMISSION],
     * deren Bedingung [FREE] verlangt. `via_path` liest die Identität hinter [RESTORE_OWNER]; `neutral` verlangt einen Wert,
     * den die Berechnung nie ergibt; `pathless` hat keinen `path`; `via_target` liest das Ziel von [RESTORE_PEER] ohne
     * `path` in `target`, die Regel selbst führt über [RESTORE_KEEPER]; `via_planned` endet mit der Beziehung einer
     * Dienstidentität zu ihrem Verantwortlichen. [commands] erlaubt jedem Ändern des Prüftyps und seiner Beziehungen,
     * dazu Aufrufern mit [CHANGER] sein Lesen.
     */
    fun restorePolicy(commands: Boolean): ByteArray {
        val probe = mapOf("typeId" to RESTORE_TYPE)
        fun reading(attribute: String, value: String = FREE, source: String = "resource") = mapOf(
            "op" to "eq",
            "args" to listOf(
                mapOf("op" to "attr", "source" to source, "name" to attribute),
                mapOf("op" to "literal", "type" to "TEXT", "value" to value),
            ),
        )
        fun gaining(id: String, action: String, vararg path: Map<String, String>) =
            rule(id, listOf(action), probe) + mapOf("permission" to PERMISSION) +
                if (path.isEmpty()) emptyMap() else mapOf("path" to path.toList())
        val owner = step(RESTORE_OWNER, "FORWARD")
        val rules = buildList {
            add(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"))
            add(rule("blocker", listOf("object.read"), mapOf("typeId" to BLOCKER_TYPE)))
            if (commands) {
                add(rule("write", listOf("object.update", "attribute.write"), probe))
                add(readForChange(RESTORE_TYPE))
                add(rule("link", listOf("relation.create", "relation.delete"), probe) + mapOf("target" to "ANY"))
            }
            add(gaining("via_path", "object.read", owner) + mapOf("condition" to reading("via_path")))
            add(gaining("neutral", "object.read", owner) + mapOf("condition" to reading("neutral", "niemals")))
            add(gaining("pathless", "object.update") + mapOf("condition" to reading("pathless")))
            add(gaining("via_target", "relation.create", step(RESTORE_KEEPER, "FORWARD")) + mapOf(
                "relationTypes" to listOf(RESTORE_PEER),
                "target" to probe + mapOf("condition" to reading("via_target", source = "target")),
            ))
            add(gaining("via_planned", "object.delete", owner, step("identity_responsible", "REVERSE")) +
                mapOf("condition" to reading("via_planned")))
        }
        val objectId = "00000000-0000-0000-0000-000000000582"
        val blocker = mapOf("typeId" to BLOCKER_TYPE)
        val case = mapOf("caseId" to "blocker", "expected" to "ALLOW",
            "state" to mapOf(
                "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "relations" to emptyList<Any>(),
                "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                "objects" to listOf(blocker + mapOf("objectId" to objectId,
                    "attributes" to mapOf("name" to LOCKED), "undetermined" to emptyList<String>())),
            ),
            "request" to mapOf(
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                "action" to "object.read", "resource" to blocker + mapOf("kind" to "OBJECT", "objectId" to objectId),
            ))
        val model = mapOf("rules" to rules, "testCases" to listOf(case), "protectedAttributes" to emptyList<String>())
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "restore-policy", "version" to "1", "policyModel" to model,
        )).toByteArray()
    }

    /** Regelpaket allein für [attribute]: `name` des Objekts hinter [RESTORE_BLOCKER], ohne diese Beziehung [FREE]. */
    fun restoreCalculation(attribute: String): ByteArray = """
        {"formatVersion":"1","packageId":"restore-${attribute.replace('_', '-')}","version":"1",
         "schemaRefs":["$RESTORE_TYPE","$BLOCKER_TYPE"],
         "rules":[{"ruleId":"$attribute","typeId":"$RESTORE_TYPE","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$attribute",
           "value":{"op":"coalesce","args":[
             {"op":"attr","source":"resource","name":"name","path":["$RESTORE_BLOCKER"]},
             {"op":"literal","type":"TEXT","value":"$FREE"}]}
         }}]}
    """.trimIndent().toByteArray()

    /** Leserecht der Graphabfrage für den Kontext der Administrationsprobe. */
    fun schemaPolicy(): ByteArray {
        val grant = mapOf("op" to "containsItem", "args" to listOf(
            mapOf("op" to "attr", "source" to "call", "name" to "permissions"),
            mapOf("op" to "literal", "type" to "TEXT", "value" to "iam-admin"),
        ))
        val actions = listOf("rulepackage.submit", "rulepackage.activate", "schema.read")
        val reader = rule("graph", actions, "TENANT") + ("condition" to grant)
        val probe = mapOf(
            "caseId" to "zugriff", "expected" to "ALLOW",
            "request" to mapOf(
                "action" to "schema.read", "resource" to mapOf("kind" to "TENANT"),
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
            ),
            "call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to listOf("iam-admin")),
            "state" to listOf("identities", "principals", "relations", "objects", "roles", "records")
                .associateWith { emptyList<Any>() },
        )
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "schema-policy", "version" to "1",
            "policyModel" to mapOf("rules" to listOf(reader), "testCases" to listOf(probe),
                "protectedAttributes" to emptyList<String>()),
        )).toByteArray()
    }

    private fun resource() = mapOf("typeId" to TYPE)

    private fun step(relation: String, direction: String) =
        mapOf("relation" to relation, "direction" to direction, "repeat" to "ONCE")

    /**
     * `object.read` an jedem Objekt des Typs für einen Aufrufer mit [CHANGER] in `call.permissions`, damit er es ändern
     * darf. Die Regel nennt weder Attribut noch Pfad; keine Änderung am Bestand gibt oder nimmt dieses Recht.
     */
    private fun readForChange(type: String) =
        rule("lesen_zum_aendern", listOf("object.read"), mapOf("typeId" to type)) + ("condition" to mapOf(
            "op" to "containsItem", "args" to listOf(
                mapOf("op" to "attr", "source" to "call", "name" to "permissions"),
                mapOf("op" to "literal", "type" to "TEXT", "value" to CHANGER),
            )))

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
