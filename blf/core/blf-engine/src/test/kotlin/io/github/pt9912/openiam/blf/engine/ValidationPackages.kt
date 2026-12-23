package io.github.pt9912.openiam.blf.engine

/** Regelpakete für die Sperre der Prozessbefehle; keine Bedingung ihrer Validierungen trifft in den Fällen zu. */
internal object ValidationPackages {
    /** Validierung für [typeId], die am Text [attribute] allein `verboten` abweist. */
    fun reject(typeId: String, attribute: String) = """
        {"formatVersion":"1","packageId":"check-$typeId","version":"1","schemaRefs":["$typeId"],
         "rules":[{"ruleId":"check","typeId":"$typeId","when":{"op":"eq","args":[
           {"op":"attr","source":"resource","name":"$attribute"},
           {"op":"literal","type":"TEXT","value":"verboten"}]},
           "effect":{"kind":"REJECT","code":"Denied"}}]}
    """.trimIndent()

    /** Entscheidung für [typeId] ohne Validierung; die Stände stehen in der Folge ihrer Pakete. */
    fun decide(typeId: String, packageId: String = "decide-$typeId") = """
        {"formatVersion":"1","packageId":"$packageId","version":"1","schemaRefs":["$typeId"],
         "rules":[{"ruleId":"decide","typeId":"$typeId",
           "effect":{"kind":"DECIDE","decision":"JA","explanation":"immer"}}]}
    """.trimIndent()

    /** Regel für das berechnete Textattribut [target] aus [source] an [typeId], ohne Validierung. */
    fun calculate(typeId: String, target: String, source: String) = """
        {"formatVersion":"1","packageId":"calculate-$typeId","version":"1","schemaRefs":["$typeId"],
         "rules":[{"ruleId":"calculate","typeId":"$typeId","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$target",
           "value":{"op":"attr","source":"resource","name":"$source"}}}]}
    """.trimIndent()
}
