// Wegwerf-Prototyp: gemeinsame Typen und Hilfen. Keine Vorlage fuer Ports, Schema oder Policy des Frameworks.
package beleg

import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID

val MANDANT: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")

/** Sperrschluessel des Rechtezaehlers; die Sperrverwaltung stellt eine wartende ausschliessliche Sperre vorn an. */
const val ZAEHLERSPERRE = 4711L

/**
 * Parameter eines Laufs. `k` Zielobjekte je Auswertung, `cpuUs` Rechenzeit der Auswertung ausserhalb der
 * Transaktion, `n` einzeln gelesene Zuweisungen und `vk` Zielobjekte des Vorabwerts in der Vorteilspruefung,
 * `nebensperre`: Uebernahme und Abschluss sperren den Rechtezaehler geteilt. `innenUs` zusaetzliche Rechenzeit in
 * der schreibenden Transaktion. `form`: `drei` Commits je Auftrag, `async` (Uebernahme und Abschluss mit
 * `synchronous_commit=off`) oder `zwei` (Abschluss in der schreibenden Transaktion). `buendel` Auftraege je Commit der
 * Uebernahme, `faeden` gleichzeitig bearbeitende Faeden je Replikat. `ohne-commit` ist die Gegenprobe zur
 * Sichtbarkeit der Uebernahme.
 */
data class Lauf(
    val id: Int,
    val worker: Int,
    val relevant: Boolean,
    val k: Int,
    val cpuUs: Int,
    val n: Int,
    val vk: Int,
    val nebensperre: Boolean,
    val innenUs: Int,
    val form: String,
    val buendel: Int,
    val faeden: Int,
)

fun verbinden(autoCommit: Boolean): Connection {
    val url = "jdbc:postgresql://db:5432/messung?prepareThreshold=1&ApplicationName=prototyp"
    val verbindung = DriverManager.getConnection(url, "postgres", "")
    verbindung.autoCommit = autoCommit
    return verbindung
}

/** Vorbereitete Anweisungen je Verbindung; jede Ausfuehrung ist ein Umlauf. */
class Sql(val verbindung: Connection) {
    private val anweisungen = HashMap<String, PreparedStatement>()

    private fun vorbereitet(text: String, werte: Array<out Any?>): PreparedStatement {
        val anweisung = anweisungen.getOrPut(text) { verbindung.prepareStatement(text) }
        werte.forEachIndexed { i, wert ->
            when (wert) {
                is LongArray -> anweisung.setArray(i + 1, verbindung.createArrayOf("bigint", wert.toTypedArray()))
                is List<*> -> anweisung.setArray(i + 1, verbindung.createArrayOf("text", wert.toTypedArray()))
                else -> anweisung.setObject(i + 1, wert)
            }
        }
        return anweisung
    }

    fun <T> lesen(text: String, vararg werte: Any?, zeile: (ResultSet) -> T): List<T> =
        vorbereitet(text, werte).executeQuery().use { ergebnis ->
            val liste = ArrayList<T>()
            while (ergebnis.next()) liste.add(zeile(ergebnis))
            liste
        }

    fun schreiben(text: String, vararg werte: Any?): Int = vorbereitet(text, werte).executeUpdate()

    fun rufen(text: String, vararg werte: Any?) {
        vorbereitet(text, werte).execute()
    }
}

/** Kleiner Ausdrucksbaum: Stellvertreter fuer die deklarative Sprache, nicht deren Semantik. */
sealed interface Ausdruck {
    fun wert(umgebung: LongArray): Long
}

data class Zahl(val zahl: Long) : Ausdruck {
    override fun wert(umgebung: LongArray): Long = zahl
}

data class Feld(val index: Int) : Ausdruck {
    override fun wert(umgebung: LongArray): Long = umgebung[index % umgebung.size]
}

data class Summe(val links: Ausdruck, val rechts: Ausdruck) : Ausdruck {
    override fun wert(umgebung: LongArray): Long = links.wert(umgebung) + rechts.wert(umgebung)
}

data class Groesser(val links: Ausdruck, val rechts: Ausdruck) : Ausdruck {
    override fun wert(umgebung: LongArray): Long = if (links.wert(umgebung) > rechts.wert(umgebung)) 1 else 0
}

/** Vollstaendiger Binaerbaum der Hoehe `tiefe` ueber die Werte der Umgebung. */
fun baum(tiefe: Int, index: Int): Ausdruck = when {
    tiefe == 0 -> if (index % 2 == 0) Feld(index) else Zahl(index.toLong())
    tiefe % 3 == 0 -> Groesser(baum(tiefe - 1, 2 * index), baum(tiefe - 1, 2 * index + 1))
    else -> Summe(baum(tiefe - 1, 2 * index), baum(tiefe - 1, 2 * index + 1))
}

/**
 * Rechenlast mit fester Zahl an Auswertungen je Mikrosekunde, beim Start geeicht: Unter CPU-Mangel dauert sie
 * laenger, statt weniger zu rechnen.
 */
object Rechenlast {
    private val regel = baum(6, 1)
    private var jeMikrosekunde = 1.0

    @Volatile
    var senke = 0L

    private fun rechnen(auswertungen: Long) {
        val umgebung = longArrayOf(1, 2, 3, 5, 8, 13, 21)
        var summe = 0L
        for (i in 0 until auswertungen) {
            umgebung[0] = i
            summe += regel.wert(umgebung)
        }
        senke = summe
    }

    fun eichen(): Double {
        var beste = 0.0
        repeat(30) {
            val start = System.nanoTime()
            rechnen(20_000)
            val rate = 20_000.0 / ((System.nanoTime() - start) / 1000.0)
            beste = maxOf(beste, rate)
        }
        jeMikrosekunde = beste
        return beste
    }

    fun last(mikrosekunden: Int) = rechnen((mikrosekunden * jeMikrosekunde).toLong())
}

fun main(argumente: Array<String>) {
    when (argumente[0]) {
        "worker" -> Replikat(argumente[1].toInt()).dienen()
        "steuerung" -> Steuerung(argumente[1]).fahren()
        else -> error("Rolle: worker <nr> oder steuerung <plan>")
    }
}
