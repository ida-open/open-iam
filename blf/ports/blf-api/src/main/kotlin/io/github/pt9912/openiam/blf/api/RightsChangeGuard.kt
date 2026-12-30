package io.github.pt9912.openiam.blf.api

/** Undurchsichtiger Bezug für genau einen Vergleich in der Guard-Instanz und Transaktion, die ihn geöffnet haben. */
interface RightsChangeHandle

/** Ergebnis der Prüfung auf eigene Vorteile (SPEC-388 Nr. 1 a), SPEC-386 Nr. 5). */
sealed interface RightsCheck {
    /** Ausgewertetes Modell und Stände der Vorschau bis zur Antwort (SPEC-388 Nr. 1 a)). */
    val evaluations: List<AuditEvaluation>

    /** Nullbasierte Positionen der tatsächlich geprüften und bestandenen Akteurseinträge. */
    data class Allow(val evaluatedActorIndexes: Set<Int>, override val evaluations: List<AuditEvaluation>) : RightsCheck

    /** Ablehnung mit OWN_ADVANTAGE_REJECTED, POLICY_LIMIT_EXCEEDED oder POLICY_UNAVAILABLE. */
    data class Reject(val code: ErrorCode, override val evaluations: List<AuditEvaluation>) : RightsCheck {
        /** Unbekannte Abweisungen behandelt der Aufrufer wie einen Ausfall (SPEC-388 Nr. 1 a)). */
        fun reason(): ErrorCode = when (code) {
            ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED -> code
            else -> ErrorCode.POLICY_UNAVAILABLE
        }
    }
}

/** Lesender Vertrag der Prüfung auf eigene Vorteile in der Transaktion des Aufrufers (SPEC-388 Nr. 1 a), b)). */
interface RightsChangeGuard {
    /** Bindet die Sicht nach Erwerb des Rechtezählers und vor dem ersten Lesen von Objekten und Relationen. */
    fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle

    /**
     * Prüft [change] und verbraucht [handle] vor dem Schreiben. Die Reihenfolge von [actors] bestimmt die Positionen
     * in [RightsCheck.Allow]. Ohne aktives Modell ist die Menge leer; die Position eines Eintrags ohne zugeordnete
     * Identität vorher und nachher fehlt darin. Eine erforderliche fehlende Referenz ergibt POLICY_UNAVAILABLE
     * unabhängig davon, ob ein anderer Mandant sie führt. Eine Ausnahme beim Lesen durch die Sicht oder die übrigen
     * Verträge der Prüfung und ein Auswertungsfehler ergeben POLICY_UNAVAILABLE; [TransactionFailed], [ScopeViolation]
     * und ein `java.lang.Error` erreichen den Aufrufer.
     *
     * Bei abweichendem Geltungsraum oder einer fremden Objektinstanz gilt [ScopeViolation]. Eine andere Instanz,
     * eine andere Transaktion desselben Geltungsraums oder Wiederverwendung des Handles ergibt
     * [IllegalArgumentException]. Die Abweisungen erfolgen ohne Kennungen vor dem Datenzugriff.
     */
    fun check(
        tx: Transaction,
        handle: RightsChangeHandle,
        change: RightsChange,
        actors: List<ActorRecord>,
    ): RightsCheck
}
