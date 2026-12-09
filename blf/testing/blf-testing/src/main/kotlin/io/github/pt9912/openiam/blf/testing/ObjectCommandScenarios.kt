package io.github.pt9912.openiam.blf.testing

/**
 * Szenarien des Driving Ports `ObjectCommandPort` (SPEC-440 Nr. 1 bis Nr. 3 und Nr. 5, SPEC-125, SPEC-443), soweit sie
 * am Port sichtbar sind; `portId` [PORT_ID]. Die Fixture-Kennung `OCP-SC-nn` zählt die Szenarien des Abschnitts. Die
 * Szenarien laufen gegen [ObjectPortsSubject]: Der Port ändert, `ObjectQueryPort` liest den Stand, die Fixture stellt
 * Typen, Relationsarten, Principals und Kennungen bereit.
 */
object ObjectCommandScenarios {
    const val PORT_ID = "object-command"
    private const val SEEN = "ohne Audit-Ereignisse, Ereignisse der Outbox, Regeln und Entscheidungen (`decisions`), " +
        "verwaltete Typen, Eindeutigkeit, Pseudonymisierung, `MutationGuard` und Prüfungen auf eigene Vorteile; die " +
        "Berechtigung bei der Wiederholung einer commandId (SPEC-443 Nr. 4), `POLICY_UNAVAILABLE`, " +
        "`POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE`, `IDENTITY_CONTEXT_MISMATCH` und " +
        "`PRINCIPAL_KEY_UNAVAILABLE` (SPEC-440 Nr. 3) bleiben ungeprüft"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObjectPortsSubject): ContractReport =
        runCases(
            PORT_ID, adapterId, factory,
            scenarios.map { it.partial(SEEN) } + ObjectPseudonymScenarios.cases + ObjectPseudonymFailureScenarios.cases,
        )

    /** Die Vertragsfälle des allgemeinen Objekt- und Relationspfads (OCP-SC-01 bis OCP-SC-16). */
    fun runObjectAndRelations(adapterId: String, factory: () -> ObjectPortsSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios.map { it.partial(SEEN) })

    private val scenarios: List<ContractCase<ObjectPortsSubject>> =
        ObjectWriteScenarios.cases + ObjectRelationWriteScenarios.cases + ObjectCommandRuleScenarios.cases
}
