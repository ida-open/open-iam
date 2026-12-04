package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.api.TargetAdoptionPort
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetMappingPort

/**
 * Die Mittel des Aufrufers für `TargetMappingPort` und `TargetAdoptionPort` (SPEC-299 Nr. 2 d), SPEC-408 Nr. 11):
 * Identitäten und Zuordnung der Principals stellt [AccessFixture] her; Abbildung und Erstübernahme entstehen allein
 * über Vorlegen und Freigeben der Ports. [reset] stellt die Mandanten A und B bereit, ohne Ziel und ohne wirksamen
 * Stand.
 * Der Aufbau führt keinen Worker: Eine Neuableitung (SPEC-408 Nr. 7 d)) bleibt `RUNNING`, bis eine Ablösung sie setzt.
 */
interface TargetConfigFixture : AccessFixture {
    /**
     * Legt das Ziel [targetId] im Mandanten A an, ohne freigegebene Abbildung und mit ausgeschalteter Erstübernahme.
     * [autoAdoption] falsch: Ziel einer Familie ohne automatische Erstübernahme (SPEC-408 Nr. 5 f)).
     */
    fun target(targetId: String, autoAdoption: Boolean = true)

    /** Eine Abbildung, die das Ziel annimmt; verschiedene [n] ergeben verschiedene Abbildungen. */
    fun mapping(n: Int): TargetMapping
}

/** Aufbau der Szenarien von `TargetMappingPort` und `TargetAdoptionPort`: beide Ports teilen ihr Ziel (SPEC-408). */
class TargetConfigSubject(
    val mapping: TargetMappingPort,
    val adoption: TargetAdoptionPort,
    val fixture: TargetConfigFixture,
)
