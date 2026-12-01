package io.github.pt9912.openiam.referenzanwendung.messung

import java.lang.reflect.InvocationHandler
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentLinkedQueue

/** Woher ein Replikat seine Verbindungen nimmt; die Referenzanwendung legt es nicht fest. */
enum class Variante {
    /** Jede Transaktion öffnet eine eigene Verbindung, wie der Durchstich die `Basiskomposition` verdrahtet. */
    JE_TRANSAKTION,

    /** Ein Vorrat fester Größe, gefüllt vor dem Start; eine Transaktion leiht eine Verbindung und gibt sie zurück. */
    VORRAT,
}

/** Zeitpunkte in Nanosekunden seit der Epoche, über Prozesse desselben Rechners vergleichbar. */
object Uhr {
    private val versatz: Long = Instant.now().let { it.epochSecond * 1_000_000_000L + it.nano } - System.nanoTime()

    fun jetzt(): Long = System.nanoTime() + versatz
}

/** Art einer Ausleihe, erkannt an ihren Anweisungen. */
enum class Art { UEBERNAHME, SCHREIBEN, SONSTIGE }

/**
 * Eine Ausleihe einer Verbindung, vom Anfordern bis zum Schließen. Eine Transaktion von `PostgresUnitOfWork` ist genau
 * eine Ausleihe. Ein Zeitpunkt ist 0, wenn der Schritt nicht vorkam.
 */
class Ausleihe(val angefordert: Long) {
    @Volatile var erhalten = 0L
    @Volatile var kopfAngefragt = 0L
    @Volatile var kopfErhalten = 0L
    @Volatile var commitBeginn = 0L
    @Volatile var commitEnde = 0L
    @Volatile var geschlossen = 0L
    @Volatile var festgeschrieben = false
    @Volatile var uebernahme = false

    val art: Art
        get() = when {
            uebernahme -> Art.UEBERNAHME
            kopfErhalten != 0L -> Art.SCHREIBEN
            else -> Art.SONSTIGE
        }

    fun zeile(replikat: Int): String = listOf(
        replikat, art, angefordert, erhalten, kopfAngefragt, kopfErhalten, commitBeginn, commitEnde, geschlossen,
        if (festgeschrieben) 1 else 0,
    ).joinToString(",")

    companion object {
        const val KOPF = "replikat,art,angefordert,erhalten,kopf_angefragt,kopf_erhalten,commit_beginn,commit_ende," +
            "geschlossen,festgeschrieben"
    }
}

/**
 * Lieferant von Verbindungen, der jede Ausleihe mit ihren Zeitpunkten in [ausleihen] ablegt. Die Verbindung selbst und
 * ihre Anweisungen bleiben unverändert; gemessen wird am Aufrufer, jeder Zeitpunkt schließt einen Umlauf zur Datenbank
 * ein.
 *
 * Kopplung: Die Sperre am Kettenkopf erkennt die Messung an der Anweisung `FROM blf_audit_head ... FOR UPDATE` aus
 * `PostgresAuditLog`, die Übernahme an `SKIP LOCKED` aus `PostgresRecalculationStore.due`. Ändert sich eine der
 * beiden, zählt die Messung die Transaktion als `SONSTIGE`.
 */
class MessendeVerbindungen(private val quelle: () -> Connection) : () -> Connection {
    val ausleihen = ConcurrentLinkedQueue<Ausleihe>()

    override fun invoke(): Connection {
        val ausleihe = Ausleihe(Uhr.jetzt())
        val verbindung = quelle()
        ausleihe.erhalten = Uhr.jetzt()
        return proxy(verbindung, ausleihe)
    }

    private fun proxy(verbindung: Connection, ausleihe: Ausleihe): Connection =
        Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, args ->
            when (method.name) {
                "prepareStatement" -> {
                    val sql = args!![0] as String
                    if (sql.contains("SKIP LOCKED")) ausleihe.uebernahme = true
                    val anweisung = aufrufen(method, verbindung, args) as PreparedStatement
                    if (sql.contains("FROM blf_audit_head") && sql.contains("FOR UPDATE")) kopf(anweisung, ausleihe) else anweisung
                }
                "commit" -> {
                    ausleihe.commitBeginn = Uhr.jetzt()
                    aufrufen(method, verbindung, args)
                    ausleihe.commitEnde = Uhr.jetzt()
                    ausleihe.festgeschrieben = true
                    null
                }
                "close" -> {
                    try {
                        aufrufen(method, verbindung, args)
                    } finally {
                        ausleihe.geschlossen = Uhr.jetzt()
                        ausleihen += ausleihe
                    }
                }
                else -> aufrufen(method, verbindung, args)
            }
        } as Connection

    private fun kopf(anweisung: PreparedStatement, ausleihe: Ausleihe): PreparedStatement =
        Proxy.newProxyInstance(PreparedStatement::class.java.classLoader, arrayOf(PreparedStatement::class.java)) { _, method, args ->
            if (method.name == "executeQuery") {
                ausleihe.kopfAngefragt = Uhr.jetzt()
                val ergebnis = aufrufen(method, anweisung, args)
                ausleihe.kopfErhalten = Uhr.jetzt()
                ergebnis
            } else {
                aufrufen(method, anweisung, args)
            }
        } as PreparedStatement
}

/** Ruft [method] am Ziel auf und gibt eine Ausnahme des Ziels unverändert weiter. */
private fun aufrufen(method: Method, ziel: Any, args: Array<out Any?>?): Any? = try {
    method.invoke(ziel, *(args ?: emptyArray()))
} catch (fehler: InvocationTargetException) {
    throw fehler.targetException
}

/**
 * Vorrat fester Größe: [groesse] Verbindungen, geöffnet beim Bau. Eine geliehene Verbindung kehrt mit `close` zurück;
 * eine Transaktion, die nicht beendet ist, rollt dabei zurück.
 */
class Verbindungsvorrat(url: String, groesse: Int) : () -> Connection, AutoCloseable {
    private val frei = ArrayBlockingQueue<Connection>(groesse)
    private val alle = List(groesse) { DriverManager.getConnection(url) }

    init {
        frei.addAll(alle)
    }

    override fun invoke(): Connection {
        val verbindung = frei.take()
        return Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java), Rueckgabe(verbindung)) as Connection
    }

    private inner class Rueckgabe(private val verbindung: Connection) : InvocationHandler {
        private var zurueck = false

        override fun invoke(proxy: Any, method: Method, args: Array<out Any?>?): Any? = when (method.name) {
            "close" -> {
                if (!zurueck) {
                    zurueck = true
                    if (!verbindung.autoCommit) verbindung.rollback()
                    frei.put(verbindung)
                }
                null
            }
            "isClosed" -> zurueck
            else -> aufrufen(method, verbindung, args)
        }
    }

    override fun close() {
        alle.forEach { it.close() }
    }
}
