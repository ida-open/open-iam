package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.referenzanwendung.Basiskomposition

/** Beispiel: startet die Worker nach der Initialisierung und beendet sie vor der Komposition. */
class Hintergrundarbeit(anwendung: Basiskomposition) : AutoCloseable {
    private val neuberechnung = anwendung.worker()
    private val prozesse = anwendung.processWorker()

    fun starten() {
        neuberechnung.start()
        prozesse.start()
    }

    /** Die letzten Fehler der Worker, für Ihre Überwachung; ein Fehler hält keinen Worker an. */
    fun letzteFehler(): List<Throwable> =
        listOfNotNull(neuberechnung.lastFailure.get(), prozesse.lastFailure.get())

    /** Wartet, bis jeder Worker seinen laufenden Aufruf beendet hat. */
    override fun close() {
        prozesse.close()
        neuberechnung.close()
    }
}
