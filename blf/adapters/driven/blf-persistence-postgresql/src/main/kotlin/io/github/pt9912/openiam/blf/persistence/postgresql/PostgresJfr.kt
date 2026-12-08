package io.github.pt9912.openiam.blf.persistence.postgresql

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicLongArray
import jdk.jfr.Enabled
import jdk.jfr.Event
import jdk.jfr.Name
import jdk.jfr.StackTrace

@Name("openiam.RecalculationPostgres")
@Enabled(false)
@StackTrace(false)
internal class PostgresMarkenereignis : Event() {
    @JvmField var lauf: String = ""
    @JvmField var replikat: Int = 0
    @JvmField var folge: Long = 0
    @JvmField var marke: String = ""
    @JvmField var detail: String = ""
    @JvmField var faden: Long = 0
    @JvmField var start: Long = 0
    @JvmField var dauer: Long = 0
    @JvmField var status: String = ""
    @JvmField var anzahl: Int = -1
}

/** Sollzählung und Zeitbasis des aktivierten Recorders leben außerhalb der Aufnahme. */
internal object PostgresJfr {
    private val basis = System.getProperty("openiam.recalculation.diagnostics.origin").toLong()
    private val lauf = System.getProperty("openiam.recalculation.diagnostics.run")
    private val replikat = System.getProperty("openiam.recalculation.diagnostics.replica").toInt()
    private val reihe = AtomicLong()
    private val jeMarke = AtomicLongArray(PostgresMarke.entries.size)
    private val ungueltig = AtomicBoolean()

    fun melden(marke: PostgresMarke, detail: String, start: Long, status: String, anzahl: Int) {
        val ende = System.nanoTime()
        val folge = reihe.incrementAndGet()
        jeMarke.incrementAndGet(marke.ordinal)
        try {
            PostgresMarkenereignis().apply {
                this.lauf = PostgresJfr.lauf
                this.replikat = PostgresJfr.replikat
                this.folge = folge
                this.marke = marke.name
                this.detail = detail
                this.faden = Thread.currentThread().threadId()
                this.start = start - basis
                this.dauer = ende - start
                this.status = status
                this.anzahl = anzahl
                if (isEnabled) commit() else ungueltig.set(true)
            }
        } catch (_: RuntimeException) {
            ungueltig.set(true)
        }
    }

    /** Der Messstarter liest nach Ende der Worker den vollständigen Sollbereich. */
    @JvmStatic
    fun manifest(): String = buildString {
        appendLine(reihe.get())
        appendLine(if (ungueltig.get()) "FEHLER" else "OK")
        PostgresMarke.entries.forEach { appendLine("${it.name}=${jeMarke.get(it.ordinal)}") }
    }
}
