package io.github.pt9912.openiam.blf.api

/**
 * Installationsweite Schreibbindung unabhängig vom Verzeichniseintrag (SPEC-441 Nr. 2 i), PERS-CT-30).
 * Werkzeuge und schreibende Instanzen verwenden denselben Adapter und dieselbe Installation.
 */
interface ModuleUseStore {
    /**
     * Bindet alle Namen gemeinsam und geteilt, bis die Bindung schließt oder verloren geht. Bei einem Ausschluss
     * scheitert der Versuch ohne Warten mit [TransactionFailed.Kind.UNAVAILABLE] und gibt alle Teilsperren frei.
     */
    fun bind(artifacts: Set<String>): ModuleUse

    /**
     * Versucht ohne Warten, das Artefakt bis Commit oder Rollback auszuschließen. Bei Bindung oder Schutz einer
     * anderen Transaktion gilt false. Im Mandantenraum folgt vor dem Zugriff [ScopeViolation].
     */
    fun tryExclude(tx: Transaction, artifact: String): Boolean

    /**
     * Wahr allein bei nachgewiesenem Leerstand aller Tabellen auch früherer Layouts. Fehlender Nachweis, unbekanntes
     * Artefakt und Daten liefern false. Lesefehler brechen ab. Verlangt vor jedem Zugriff den Installationsraum
     * ([ScopeViolation]) und den erfolgreichen Ausschluss desselben Namens in [tx] ([IllegalStateException]).
     */
    fun provenEmpty(tx: Transaction, artifact: String): Boolean
}

/** Eine Bindung je Initialisierung. Eine zweite Bindung desselben Namens ist unabhängig von dieser. */
interface ModuleUse : AutoCloseable {
    /**
     * Schützt alle gebundenen Namen in [tx] vor fachlicher Arbeit bis zum Transaktionsende in beiden Räumen.
     * Bestätigt danach die ursprüngliche Bindung. Verlust und Schließen sind endgültig und führen zu
     * [TransactionFailed.Kind.UNAVAILABLE]. Bereits geschützte Arbeit kann enden.
     */
    fun protect(tx: Transaction)

    /** Gibt allein diese Bindung frei. Wiederholte Freigabe ist wirkungslos. */
    override fun close()
}
