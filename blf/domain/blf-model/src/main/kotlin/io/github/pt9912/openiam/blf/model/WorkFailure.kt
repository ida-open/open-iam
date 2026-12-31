package io.github.pt9912.openiam.blf.model

/**
 * Kennzeichnung eines einzelnen Aufrufs von runDue (SPEC-486 Nr. 5). Nur der Worker richtet sie ein.
 * Nach dem Ende hat auch dasselbe Fehlerobjekt in einem neuen Aufruf keine Kennzeichnung.
 */
object WorkFailure {
    private class Call {
        var counted: Error? = null
        var uncounted = false
    }

    private val current = ThreadLocal<Call>()

    /** Auch ein verschachtelter Aufruf des Workers hat seinen eigenen Geltungsbereich. */
    internal fun <T> observe(onError: (Error, Boolean) -> T, run: () -> T): T {
        val outer = current.get()
        val call = Call()
        current.set(call)
        try {
            return run()
        } catch (failure: Error) {
            return onError(failure, !call.uncounted && call.counted === failure)
        } finally {
            if (outer == null) current.remove() else current.set(outer)
        }
    }

    /** [work] läuft unter einer eigenen zählenden Lease oder prüft nach Nr. 5 f). */
    fun <T> counted(work: () -> T): T = try {
        work()
    } catch (failure: Error) {
        current.get()?.counted = failure
        throw failure
    }

    /** Ein eingebetteter Schritt ohne Zählung oder eine Meldung nach dem Commit. */
    fun <T> uncounted(work: () -> T): T = try {
        work()
    } catch (failure: Error) {
        current.get()?.uncounted = true
        throw failure
    }

    /** Verbraucht die Kennzeichnung des Mandanten, auch wenn der nächste denselben Fehler wirft. */
    internal fun tenantFailed(failure: Error) {
        val call = current.get() ?: return
        if (call.counted !== failure) call.uncounted = true
        call.counted = null
    }

    /** Der erste Fehler steht für die Folge. Ein ungezählter in der Folge behält Vorrang. */
    internal fun rethrow(first: Error): Nothing {
        current.get()?.counted = first
        throw first
    }
}
