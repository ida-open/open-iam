package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.referenzanwendung.Basiskomposition

/** Beispiel: startet die Worker nach der Initialisierung und beendet sie vor der Komposition. */
class Hintergrundarbeit(anwendung: Basiskomposition) : AutoCloseable {
    private val neuberechnung = anwendung.worker()
    private val prozesse = anwendung.processWorker()

    /** Gleicht den Schlüsselbestand ab; ohne Schlüsselverwaltung gibt es ihn nicht. */
    private val schluessel = anwendung.pseudonymizationWorker()

    fun starten() {
        neuberechnung.start()
        prozesse.start()
        schluessel?.start()
    }

    /** Die letzten Fehler der Worker, für Ihre Überwachung; ein Fehler hält keinen Worker an. */
    fun letzteFehler(): List<Throwable> = listOfNotNull(
        neuberechnung.lastFailure.get(), prozesse.lastFailure.get(), schluessel?.lastFailure?.get(),
    )

    /**
     * Hält die Worker an und wartet auf ihre laufenden Aufrufe, bei den Prozessen höchstens 30 Sekunden. Rufen Sie
     * danach `close` der Komposition auf: Ab dann schreibt ein Schritt, der noch läuft, nichts mehr fest.
     */
    override fun close() {
        schluessel?.close()
        prozesse.close()
        neuberechnung.close()
    }
}
