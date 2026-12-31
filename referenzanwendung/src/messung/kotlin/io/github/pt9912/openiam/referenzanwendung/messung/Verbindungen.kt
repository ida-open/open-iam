package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CounterMode
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.time.Instant
import java.util.concurrent.ConcurrentLinkedQueue

/** Zeitpunkte in Nanosekunden seit der Epoche, über Prozesse desselben Rechners vergleichbar. */
object Uhr {
    private val versatz: Long = Instant.now().let { it.epochSecond * 1_000_000_000L + it.nano } - System.nanoTime()

    fun jetzt(): Long = System.nanoTime() + versatz
}

/** Eine erfolgreiche Antwort auf der Sitzung mit den Modulsperren gehört zur Ausleihe desselben Fadens. */
class Messbindung(private val quelle: () -> Connection) : () -> Connection {
    private val arbeit = ThreadLocal<Ausleihe>()
    private val sitzungen = java.util.concurrent.atomic.AtomicInteger()

    override fun invoke(): Connection {
        val verbindung = quelle()
        return object : Connection by verbindung {
            private var gebunden = false

            override fun prepareStatement(sql: String): PreparedStatement {
                if (!gebunden && sql == "SELECT pg_try_advisory_lock_shared(?)") {
                    sitzungen.incrementAndGet()
                    gebunden = true
                }
                return verbindung.prepareStatement(sql)
            }

            override fun isValid(timeout: Int): Boolean = verbindung.isValid(timeout).also { gueltig ->
                if (gebunden && gueltig) arbeit.get()?.bestaetigt = true
            }
        }
    }

    fun beginnen(ausleihe: Ausleihe) = arbeit.set(ausleihe)
    fun beenden() = arbeit.remove()

    fun nachweis(ausleihen: Collection<Ausleihe>): String {
        val schreiben = ausleihen.filter { it.schreibtOutbox && it.festgeschrieben }
        check(sitzungen.get() == 1 && schreiben.all { it.bestaetigt }) { "Modulbindung nicht bestätigt" }
        return "bindungssitzungen=${sitzungen.get()} bestaetigte_schreibvorgaenge=${schreiben.size}"
    }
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
    @Volatile var rechteModus: CounterMode? = null
    @Volatile var rechteAngefragt = 0L
    @Volatile var rechteErhalten = 0L
    @Volatile var commitBeginn = 0L
    @Volatile var commitEnde = 0L
    @Volatile var rollbackBeginn = 0L
    @Volatile var rollbackEnde = 0L
    @Volatile var schreibtOutbox = false
    @Volatile var geschlossen = 0L
    @Volatile var festgeschrieben = false
    @Volatile var uebernahme = false
    @Volatile var bestaetigt = false

    val art: Art
        get() = when {
            uebernahme -> Art.UEBERNAHME
            schreibtOutbox -> Art.SCHREIBEN
            else -> Art.SONSTIGE
        }

    fun zeile(replikat: Int): String = listOf(
        replikat, art, angefordert, erhalten, kopfAngefragt, kopfErhalten, commitBeginn, commitEnde, geschlossen,
        if (festgeschrieben) 1 else 0, rechteModus?.name.orEmpty(), rechteAngefragt, rechteErhalten,
        rollbackBeginn, rollbackEnde,
    ).joinToString(",")

    companion object {
        const val KOPF = "replikat,art,angefordert,erhalten,kopf_angefragt,kopf_erhalten,commit_beginn,commit_ende," +
            "geschlossen,festgeschrieben,rechte_modus,rechte_angefragt,rechte_erhalten,rollback_beginn,rollback_ende"
    }
}

/**
 * Umhüllung der Leihe des Vorrats der Verbindungen, die jede Ausleihe mit ihren Zeitpunkten in [ausleihen] ablegt. Die Verbindung selbst und
 * ihre Anweisungen bleiben unverändert; gemessen wird am Aufrufer, jeder Zeitpunkt schließt einen Umlauf zur Datenbank
 * ein.
 *
 * Kopplung: Die Sperre am Kettenkopf erkennt die Messung an der Anweisung `FROM blf_audit_head ... FOR UPDATE` aus
 * `PostgresAuditLog`, die Übernahme an `SKIP LOCKED` und das Zurückschreiben am Outbox-Insert.
 * Bei fachlich vollständigem Stand bricht eine fehlende Sperrmarke die Messung ab.
 * Den ersten Rechtezähler und seinen Modus erkennt sie
 * am Kommentar `rights:MODUS` aus `PostgresCounterStore`. `rechte_erhalten` bleibt bei einer gescheiterten
 * Sperranforderung 0. `festgeschrieben` bestätigt den Commit der Ausleihe.
 */
class MessendeVerbindungen(private val quelle: () -> Connection, private val bindung: Messbindung) : () -> Connection {
    val ausleihen = ConcurrentLinkedQueue<Ausleihe>()

    override fun invoke(): Connection {
        val ausleihe = Ausleihe(Uhr.jetzt())
        val verbindung = quelle()
        ausleihe.erhalten = Uhr.jetzt()
        bindung.beginnen(ausleihe)
        return proxy(verbindung, ausleihe)
    }

    private fun proxy(verbindung: Connection, ausleihe: Ausleihe): Connection =
        Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, args ->
            when (method.name) {
                "prepareStatement" -> {
                    val sql = args!![0] as String
                    if (sql.contains("SKIP LOCKED")) ausleihe.uebernahme = true
                    if (sql.startsWith("INSERT INTO blf_outbox")) ausleihe.schreibtOutbox = true
                    val anweisung = aufrufen(method, verbindung, args) as PreparedStatement
                    val modus = RECHTE_MARKER.find(sql)?.groupValues?.get(1)?.let(CounterMode::valueOf)
                    when {
                        modus != null -> rechte(anweisung, ausleihe, modus)
                        sql.contains("FROM blf_audit_head") && sql.contains("FOR UPDATE") -> kopf(anweisung, ausleihe)
                        else -> anweisung
                    }
                }
                "commit" -> {
                    ausleihe.commitBeginn = Uhr.jetzt()
                    aufrufen(method, verbindung, args)
                    ausleihe.commitEnde = Uhr.jetzt()
                    ausleihe.festgeschrieben = true
                    null
                }
                "rollback" -> {
                    ausleihe.rollbackBeginn = Uhr.jetzt()
                    aufrufen(method, verbindung, args).also { ausleihe.rollbackEnde = Uhr.jetzt() }
                }
                "close" -> {
                    try {
                        aufrufen(method, verbindung, args)
                    } finally {
                        bindung.beenden()
                        ausleihe.geschlossen = Uhr.jetzt()
                        ausleihen += ausleihe
                    }
                }
                else -> aufrufen(method, verbindung, args)
            }
        } as Connection

    private fun rechte(anweisung: PreparedStatement, ausleihe: Ausleihe, modus: CounterMode): PreparedStatement =
        Proxy.newProxyInstance(PreparedStatement::class.java.classLoader, arrayOf(PreparedStatement::class.java)) { _, method, args ->
            if (method.name == "execute" && ausleihe.rechteModus == null) {
                ausleihe.rechteModus = modus
                ausleihe.rechteAngefragt = Uhr.jetzt()
                aufrufen(method, anweisung, args).also { ausleihe.rechteErhalten = Uhr.jetzt() }
            } else {
                aufrufen(method, anweisung, args)
            }
        } as PreparedStatement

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
    private companion object {
        val RECHTE_MARKER = Regex("""\/\* rights:(SHARED|EXCLUSIVE|ADVANCE) \*/$""")
    }
}

/** Ruft [method] am Ziel auf und gibt eine Ausnahme des Ziels unverändert weiter. */
private fun aufrufen(method: Method, ziel: Any, args: Array<out Any?>?): Any? = try {
    method.invoke(ziel, *(args ?: emptyArray()))
} catch (fehler: InvocationTargetException) {
    throw fehler.targetException
}
