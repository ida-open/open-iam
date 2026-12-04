package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.iam.api.TargetChangeKind

private const val NO_CODES = "ohne die Codes TARGET_CHANGE_PENDING und TARGET_CHANGE_STATE_INVALID, die ErrorCode " +
    "nicht führt; ohne Audit (MAPPING_CHANGE, TARGET_SETTING_CHANGE) und Abweisungen im Audit"

private const val NO_STATES = "ohne decidedBy, decidedAt und die Zustände der beendeten Änderung: openChange nennt " +
    "die offene (Lesart offen, Architect-Frage 3)"

private const val NO_CONTENT = "ohne den Inhalt der Abbildung (SPEC-452), releasedFields, Kreislauf (SPEC-509), " +
    "Klassenwechsel und Streichen einer Client-Rolle"

private const val NO_PLAIN = "ohne die Prüfung ohne Identitätsverwaltung (SPEC-408 Nr. 6 b)) und ohne Systemkontext " +
    "(SPEC-382 Nr. 4)"

/** Die Szenarien von `TargetMappingPort` und `TargetAdoptionPort`, die beide Arten gleich verlangen. */
internal fun targetChangeCases(prefix: String, kind: TargetChangeKind): List<IamCase<TargetConfigSubject>> {
    fun scenarios(s: TargetConfigSubject) = TargetChangeScenarios(s, kind)
    val content = if (kind == TargetChangeKind.MAPPING) "; $NO_CONTENT" else ""
    return listOf(
        IamCase<TargetConfigSubject>("$prefix-01") { scenarios(it).proposesPending() }
            .partial("$NO_CODES; $NO_STATES; ohne Audit der Vorlage$content"),
        IamCase<TargetConfigSubject>("$prefix-02") { scenarios(it).appliesOrRejects() }
            .partial("$NO_STATES; ohne Rechtezähler, causes (APPROVAL) und bindingId (SPEC-408 Nr. 7 a), c)); " +
                "ohne den Verbrauch der Neuableitung durch Aufträge$content"),
        IamCase<TargetConfigSubject>("$prefix-03") { scenarios(it).needsASecondPerson() }
            .partial("$NO_PLAIN; ohne REJECT durch den Vorlegenden (Architect-Frage 4), ohne die vorlegende Person " +
                "nach SPEC-348 Nr. 12 und ohne die Bedingung bei Wiederholung (SPEC-443 Nr. 4)"),
        IamCase<TargetConfigSubject>("$prefix-04") { scenarios(it).needsThePermission() }
            .partial("ohne die Reihenfolge von Berechtigung und Existenz bei resumeDerivation (Architect-Frage 2)"),
        IamCase<TargetConfigSubject>("$prefix-05") { scenarios(it).keepsTheStates() }
            .partial("$NO_CODES; die Version der beendeten Änderung ist nicht lesbar: der Fall nutzt die Version " +
                "der Änderung und die nächsthöhere"),
        IamCase<TargetConfigSubject>("$prefix-06") { scenarios(it).allowsOnePendingChange() }
            .partial(NO_CODES),
        IamCase<TargetConfigSubject>("$prefix-07") { scenarios(it).checksTheOrder() }
            .partial("$NO_CODES; ohne die unveränderte baseVersion (kein Weg über die Ports) und die Prüfung des " +
                "Inhalts bei approve$content"),
        IamCase<TargetConfigSubject>("$prefix-08") { scenarios(it).repeatsByCommandId() }
            .partial("ohne die Bedingung nach SPEC-348 Nr. 2 bei der Wiederholung von approve und reject " +
                "(SPEC-443 Nr. 4), ohne Wiederholung von resumeDerivation (ohne Wirkung am Aufbau) und " +
                "ohne die Wiederholung nach einer Abweisung (SPEC-443 Nr. 5)"),
        IamCase<TargetConfigSubject>("$prefix-09") { scenarios(it).readsTheDerivation() }
            .partial("ohne die Ablösung durch eine spätere Freigabe: nur die jüngste ist lesbar; ohne Fehleinträge: " +
                "failures, failedCount ungleich 0, restrictedToReadable, nextCursor, Seitengröße und die Wirkung von " +
                "resumeDerivation (SPEC-408 Nr. 7 d) (5) bis (7)); ohne die Reihenfolge von Berechtigung, limit und " +
                "Existenz bei readDerivation (Architect-Frage 1)"),
    )
}

/** Szenarien für den Driving Port `TargetMappingPort` (`portId` [PORT_ID]) nach SPEC-408. */
object TargetMappingContract {
    const val PORT_ID = "target-mapping"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TargetConfigSubject): ContractReport =
        runIamCases(PORT_ID, adapterId, factory, targetChangeCases("MAP-SC", TargetChangeKind.MAPPING))
}

/** Szenarien für den Driving Port `TargetAdoptionPort` (`portId` [PORT_ID]) nach SPEC-408. */
object TargetAdoptionContract {
    const val PORT_ID = "target-adoption"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TargetConfigSubject): ContractReport = runIamCases(
        PORT_ID,
        adapterId,
        factory,
        targetChangeCases("ADP-SC", TargetChangeKind.AUTO_ADOPT) + listOf(
            IamCase<TargetConfigSubject>("ADP-SC-10") {
                TargetChangeScenarios(it, TargetChangeKind.AUTO_ADOPT).disables()
            }.partial("ohne SCOPE_VIOLATION eines Auftrags nach dem Ausschalten, ohne Audit und ohne die " +
                    "Neuableitung bei Entfernen und Restore (SPEC-408 Nr. 4 a), Nr. 8); der Fall nimmt an, dass die " +
                    "offene Änderung auch bei ausgeschalteter Einstellung verfällt (Lesart, Architect-Frage 8); " +
                    NO_STATES),
            IamCase<TargetConfigSubject>("ADP-SC-11") {
                TargetChangeScenarios(it, TargetChangeKind.AUTO_ADOPT).refusesTargetsWithoutAdoption()
            }.partial("ohne die Prüfung bei approve (SPEC-408 Nr. 5 f)): kein Weg über die Ports legt die Änderung an"),
        ),
    )
}
