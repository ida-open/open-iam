package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.referenzanwendung.Basiskomposition

/** Beispiel: startet die Worker nach der Initialisierung; geschlossen wird es vor der Komposition. */
class Hintergrundarbeit(anwendung: Basiskomposition) : AutoCloseable {
    private val neuberechnung = anwendung.worker()
    private val prozesse = anwendung.processWorker()
    private val abweisungen = anwendung.issuerRejectionWorker()

    /** Gleicht den Schlüsselbestand ab; ohne Schlüsselverwaltung gibt es ihn nicht. */
    private val schluessel = anwendung.pseudonymizationWorker()

    fun starten() {
        neuberechnung.start()
        prozesse.start()
        schluessel?.start()
        abweisungen.start()
    }

    /**
     * Die letzten Ausnahmen der Worker, für Ihre Überwachung. Nach einer Ausnahme arbeitet der Worker weiter.
     * Ein `Error` steht hier nicht. Ihn nennt das Protokoll, eine angehaltene Arbeit die Metrik `blf.work.halted`.
     */
    fun letzteFehler(): List<Throwable> = listOfNotNull(
        neuberechnung.lastFailure.get(), prozesse.lastFailure.get(), schluessel?.lastFailure?.get(),
        abweisungen.lastFailure,
    )

    /**
     * Beendet Neuberechnung, Schlüsselabgleich und Sammelarbeit. Die Prozesse beendet danach
     * `close` der Komposition, mit einer Frist von 30 Sekunden.
     */
    override fun close() {
        abweisungen.close()
        schluessel?.close()
        neuberechnung.close()
    }
}
