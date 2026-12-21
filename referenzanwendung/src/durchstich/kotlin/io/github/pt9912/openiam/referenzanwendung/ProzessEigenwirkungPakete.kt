package io.github.pt9912.openiam.referenzanwendung

/** Prozessdefinitionen zur Standwahl bei eigenen Objektänderungen. */
internal object ProzessEigenwirkungPakete {
    /** Zwei gewöhnliche Objektbefehle: Identitätsbezug kopieren und am ausgewählten Ziel einen Text setzen. */
    val EIGENKOPIE = eigenkopie("""
              {"stepId": "wirken", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "x_copy"},
                "properties": {"x_marker": {"op": "literal", "type": "TEXT", "value": "verstanden"}}}}
    """)

    /** Nach der Eigenkopie erhält der ausgewählte Delegat die im Prüfmandanten hinterlegte Rolle. */
    val EIGENKOPIE_ROLLE = eigenkopie("""
              {"stepId": "wirken", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
                "identityId": {"op": "attr", "source": "resource", "name": "x_copy"},
                "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}}}
    """)

    private fun eigenkopie(effect: String) = """
        {
          "formatVersion": "1", "packageId": "eigenkopie", "version": "1", "schemaRefs": ["identity"],
          "rules": [{"ruleId": "ist_belegt", "typeId": "identity", "when": {"op": "eq", "args": [
            {"op": "attr", "source": "resource", "name": "x_marker"},
            {"op": "literal", "type": "TEXT", "value": "belegt"}]},
            "effect": {"kind": "DECIDE", "decision": "BELEGT", "explanation": "Positionsbeleg"}}],
          "processes": [{"id": "eigenkopie",
            "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
            "steps": [
              {"stepId": "kopieren", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                "properties": {
                  "x_copy": {"op": "attr", "source": "resource", "name": "x_delegate"},
                  "x_marker": {"op": "literal", "type": "TEXT", "value": "belegt"}}}},
              {"stepId": "pruefen", "type": "EVALUATE_RULE", "ruleId": "ist_belegt"},
              {"stepId": "wahl", "type": "BRANCH", "on": "pruefen", "then": "wirken", "otherwise": "END"},
$effect
            ]}]
        }
    """.trimIndent().toByteArray()

    /** Der rechte Zweig markiert den Delegaten, der linke verändert das vom Branch gelesene Textfeld am Auslöser. */
    val EIGENGRENZE = """
        {
          "formatVersion": "1", "packageId": "eigengrenze", "version": "1", "schemaRefs": ["identity"],
          "rules": [{"ruleId": "rechts", "typeId": "identity", "when": {"op": "and", "args": [
            {"op": "eq", "args": [{"op": "attr", "source": "resource", "name": "x_department"},
              {"op": "literal", "type": "TEXT", "value": "berichte"}]},
            {"op": "exists", "args": [{"op": "attr", "source": "resource", "name": "x_marker"}]}]},
            "effect": {"kind": "DECIDE", "decision": "RECHTS", "explanation": "Abteilung mit Marker"}}],
          "processes": [{"id": "eigengrenze",
            "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
            "steps": [
              {"stepId": "pruefen", "type": "EVALUATE_RULE", "ruleId": "rechts"},
              {"stepId": "wahl", "type": "BRANCH", "on": "pruefen", "then": "rechts", "otherwise": "links"},
              {"stepId": "rechts", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "next": "END", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "x_delegate"},
                "properties": {"x_marker": {"op": "literal", "type": "TEXT", "value": "rechts"}}}},
              {"stepId": "links", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                "properties": {"x_marker": {"op": "literal", "type": "TEXT", "value": "zwei"}}}},
              {"stepId": "fertig", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                "properties": {"x_marker": {"op": "literal", "type": "TEXT", "value": "zwei"}}}}
            ]}]
        }
    """.trimIndent().toByteArray()

    /** Der eigene Schreibschritt ist allein nach dem Wechsel des Delegaten erreichbar. */
    val N_LITERAL = """
        {
          "formatVersion": "1", "packageId": "literal", "version": "1", "schemaRefs": ["identity"],
          "rules": [{"ruleId": "anderer", "typeId": "identity", "when": {"op": "ne", "args": [
            {"op": "attr", "source": "resource", "name": "x_delegate"},
            {"op": "attr", "source": "resource", "name": "${'$'}id"}]},
            "effect": {"kind": "DECIDE", "decision": "WECHSEL", "explanation": "anderer Delegat"}}],
          "processes": [{"id": "literal",
            "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
            "steps": [
              {"stepId": "pruefen", "type": "EVALUATE_RULE", "ruleId": "anderer"},
              {"stepId": "wahl", "type": "BRANCH", "on": "pruefen", "then": "schreiben", "otherwise": "lesen"},
              {"stepId": "schreiben", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                "properties": {"x_marker": {"op": "literal", "type": "TEXT", "value": "belegt"}}}},
              {"stepId": "lesen", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
                "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
                "objectId": {"op": "attr", "source": "resource", "name": "x_delegate"},
                "properties": {"x_marker": {"op": "attr", "source": "resource", "name": "x_marker"}}}}
            ]}]
        }
    """.trimIndent().toByteArray()

}
