// Gemeinsame Werkzeuge von Anwendung und Lastgenerator: JSON, Datenbankzugang, Token, Perzentile.
package beleg

import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.Base64
import java.util.concurrent.ArrayBlockingQueue

const val MANDANT = "00000000-0000-0000-0000-000000000001"

// ---------------------------------------------------------------------------------------------------------------
// JSON: kleiner Leser und Schreiber fuer die Koerper der Ports; Objekte, Listen, Texte, Zahlen, Wahrheitswerte.

object Json {
    fun lesen(text: String): Any? = Leser(text).wert()

    fun schreiben(wert: Any?): String = StringBuilder().also { schreiben(wert, it) }.toString()

    private fun schreiben(wert: Any?, aus: StringBuilder) {
        when (wert) {
            null -> aus.append("null")
            is String -> text(wert, aus)
            is Number, is Boolean -> aus.append(wert.toString())
            is Map<*, *> -> {
                aus.append('{')
                var erstes = true
                for ((k, v) in wert) {
                    if (!erstes) aus.append(',')
                    erstes = false
                    text(k.toString(), aus)
                    aus.append(':')
                    schreiben(v, aus)
                }
                aus.append('}')
            }
            is Iterable<*> -> {
                aus.append('[')
                var erstes = true
                for (v in wert) {
                    if (!erstes) aus.append(',')
                    erstes = false
                    schreiben(v, aus)
                }
                aus.append(']')
            }
            else -> text(wert.toString(), aus)
        }
    }

    private fun text(s: String, aus: StringBuilder) {
        aus.append('"')
        for (c in s) {
            when (c) {
                '"' -> aus.append("\\\"")
                '\\' -> aus.append("\\\\")
                '\n' -> aus.append("\\n")
                else -> if (c < ' ') aus.append(String.format("\\u%04x", c.code)) else aus.append(c)
            }
        }
        aus.append('"')
    }

    private class Leser(val s: String) {
        var i = 0

        fun wert(): Any? {
            leer()
            return when (s[i]) {
                '{' -> objekt()
                '[' -> liste()
                '"' -> text()
                't' -> { i += 4; true }
                'f' -> { i += 5; false }
                'n' -> { i += 4; null }
                else -> zahl()
            }
        }

        private fun leer() {
            while (i < s.length && s[i].isWhitespace()) i++
        }

        private fun objekt(): Map<String, Any?> {
            val m = LinkedHashMap<String, Any?>()
            i++
            leer()
            if (s[i] == '}') { i++; return m }
            while (true) {
                leer()
                val k = text()
                leer()
                i++ // ':'
                m[k] = wert()
                leer()
                if (s[i++] == '}') return m
            }
        }

        private fun liste(): List<Any?> {
            val l = ArrayList<Any?>()
            i++
            leer()
            if (s[i] == ']') { i++; return l }
            while (true) {
                l.add(wert())
                leer()
                if (s[i++] == ']') return l
            }
        }

        private fun text(): String {
            val aus = StringBuilder()
            i++
            while (s[i] != '"') {
                if (s[i] == '\\') {
                    i++
                    when (s[i]) {
                        'n' -> aus.append('\n')
                        'u' -> { aus.append(s.substring(i + 1, i + 5).toInt(16).toChar()); i += 4 }
                        else -> aus.append(s[i])
                    }
                } else {
                    aus.append(s[i])
                }
                i++
            }
            i++
            return aus.toString()
        }

        private fun zahl(): Number {
            val anfang = i
            while (i < s.length && (s[i].isDigit() || s[i] in "-+.eE")) i++
            val t = s.substring(anfang, i)
            return if (t.any { it in ".eE" }) t.toDouble() else t.toLong()
        }
    }
}

fun Any?.alsObjekt(): Map<String, Any?> = (this as Map<*, *>).entries.associate { it.key.toString() to it.value }

fun Any?.alsLong(): Long = (this as Number).toLong()

// ---------------------------------------------------------------------------------------------------------------
// Datenbank: eine Verbindung je Faden aus einem festen Pool, vorbereitete Anweisungen je Verbindung.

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

    fun commit() = verbindung.commit()

    fun rollback() = verbindung.rollback()
}

/** Fester Pool; ein Aufruf haelt seine Verbindung bis zum Ende der Arbeit. */
class Pool(groesse: Int, autoCommit: Boolean) {
    private val frei = ArrayBlockingQueue<Sql>(groesse)

    init {
        repeat(groesse) { frei.add(Sql(verbinden(autoCommit))) }
    }

    fun <T> mit(arbeit: (Sql) -> T): T {
        val sql = frei.take()
        try {
            return arbeit(sql)
        } finally {
            frei.add(sql)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------
// Token: RS256 ueber Kopf und Nutzlast, wie ein Zugriffstoken eines Ausstellers; der Lastgenerator signiert.

object Token {
    private val b64 = Base64.getUrlEncoder().withoutPadding()
    private val b64lesen = Base64.getUrlDecoder()
    private const val KOPF = """{"alg":"RS256","typ":"JWT"}"""

    fun schluesselErzeugen(verzeichnis: Path) {
        val paar = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        Files.write(verzeichnis.resolve("privat.der"), paar.private.encoded)
        Files.write(verzeichnis.resolve("oeffentlich.der"), paar.public.encoded)
    }

    fun privat(verzeichnis: Path): PrivateKey =
        KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(Files.readAllBytes(verzeichnis.resolve("privat.der"))))

    fun oeffentlich(verzeichnis: Path): PublicKey =
        KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Files.readAllBytes(verzeichnis.resolve("oeffentlich.der"))))

    fun signieren(schluessel: PrivateKey, principal: String, ablaufSekunden: Long): String {
        val nutzlast = """{"iss":"messung","sub":"$principal","aud":"open-iam","exp":$ablaufSekunden}"""
        val rumpf = b64.encodeToString(KOPF.toByteArray()) + "." + b64.encodeToString(nutzlast.toByteArray())
        val sig = Signature.getInstance("SHA256withRSA").apply { initSign(schluessel); update(rumpf.toByteArray()) }.sign()
        return rumpf + "." + b64.encodeToString(sig)
    }

    /** Liefert den Principal oder null; geprueft sind Signatur, Aussteller, Zielgruppe und Ablauf. */
    fun pruefen(schluessel: PublicKey, token: String, jetztSekunden: Long): String? {
        val teile = token.split('.')
        if (teile.size != 3) return null
        val ok = Signature.getInstance("SHA256withRSA").run {
            initVerify(schluessel)
            update((teile[0] + "." + teile[1]).toByteArray())
            verify(b64lesen.decode(teile[2]))
        }
        if (!ok) return null
        val nutzlast = Json.lesen(String(b64lesen.decode(teile[1]))).alsObjekt()
        if (nutzlast["iss"] != "messung" || nutzlast["aud"] != "open-iam") return null
        if (nutzlast["exp"].alsLong() <= jetztSekunden) return null
        return nutzlast["sub"] as String
    }
}

// ---------------------------------------------------------------------------------------------------------------
// Perzentile ueber Mikrosekunden; Rang nach der Methode "naechster Rang".

class Reihe(val name: String) {
    private val werte = ArrayList<Long>()
    var fehler = 0
        private set

    @Synchronized
    fun add(mikro: Long, fehlerhaft: Boolean = false) {
        werte.add(mikro)
        if (fehlerhaft) fehler++
    }

    @Synchronized
    fun anzahl() = werte.size

    @Synchronized
    fun zusammenfassung(): Map<String, Any?> {
        val s = werte.sorted()
        fun p(q: Double): Double = if (s.isEmpty()) Double.NaN else s[maxOf(0, Math.ceil(q * s.size).toInt() - 1)] / 1000.0
        return linkedMapOf(
            "name" to name, "n" to s.size, "fehler" to fehler,
            "p50_ms" to p(0.50), "p95_ms" to p(0.95), "p99_ms" to p(0.99),
            "max_ms" to (if (s.isEmpty()) Double.NaN else s.last() / 1000.0),
        )
    }
}

fun mikroSeit(nanos: Long): Long = (System.nanoTime() - nanos) / 1000
