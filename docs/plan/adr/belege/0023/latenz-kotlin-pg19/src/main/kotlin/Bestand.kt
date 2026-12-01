// Bestand nach PERF_LOAD_PROFILE und PERF_POLICY_PROFILE (SPEC-189, SPEC-400 Anm. 4), als Formeln ueber Kennungen.
// Der Lastgenerator laedt ihn ueber die Ports und waehlt daraus berechtigte Principals; die Anwendung kennt die
// Formeln nicht und entscheidet allein aus der Datenhaltung.
package beleg

import kotlin.random.Random

object Bestand {
    const val EINHEITEN = 1000
    const val GRUPPE_ERSTE = 2001L
    const val GRUPPEN = 100
    const val GRUPPE_GESPERRT = 2100L
    const val ROLLE_ERSTE = 3001L
    const val ROLLEN = 20
    const val IDENTITAET_ERSTE = 10001L
    const val IDENTITAETEN = 10000
    const val OBJEKT_ERSTES = 1_000_001L
    const val TYPEN = 5

    /** Einheit 1..1000: zehn Baeume zu je 100 Einheiten, Tiefe 4 (1 + 3 + 12 + 84). */
    fun einheitEltern(u: Long): Long? {
        val t = (u - 1) / 100
        val k = (u - 1) % 100
        return when {
            k == 0L -> null
            k <= 3 -> t * 100 + 1
            k <= 15 -> t * 100 + 2 + (k - 4) / 4
            else -> t * 100 + 5 + (k - 16) / 7
        }
    }

    /** Zehn obere Gruppen (je Eigentuemerin einer Wurzel), 90 untere (je Eigentuemerin einer Einheit der Ebene 3). */
    fun gruppeEltern(g: Long): Long? = if (g < GRUPPE_ERSTE + 10) null else GRUPPE_ERSTE + (g - GRUPPE_ERSTE - 10) / 9

    fun gruppeBesitzt(g: Long): Long {
        val i = g - GRUPPE_ERSTE
        if (i < 10) return i * 100 + 1
        val s = i - 10
        return (s / 9) * 100 + 5 + s % 9
    }

    /** Rollen 1..10 verleihen das Lesen je eines Typs, 11..20 das Aendern. */
    fun rollenRecht(r: Long): String {
        val k = (r - ROLLE_ERSTE + 1).toInt()
        return if (k <= 10) "lesen:T${(k - 1) % TYPEN}" else "objekt.aendern"
    }

    fun identitaetGruppe(j: Int): Long = GRUPPE_ERSTE + 10 + j % 90

    fun identitaetAbteilung(j: Int): String = "a${(j / 90) % 10}"

    fun identitaetRollen(j: Int): List<Long> = listOf(ROLLE_ERSTE + j % 20, ROLLE_ERSTE + 10 + j % 10)

    fun principal(j: Int): String = "p-$j"

    fun objektTyp(o: Long): String = "T${o % TYPEN}"

    fun objektEinheit(o: Long): Long = 1 + o % EINHEITEN

    fun objektAbteilung(o: Long): String = "a${(o / 1000) % 10}"

    fun objektStufe(o: Long): Int = (o % 100).toInt()

    /** Das berechnete Sperrkennzeichen; die Anwendung bestimmt es mit derselben Regel (Anwendung.gesperrtAus). */
    fun objektGesperrt(o: Long): Boolean = objektStufe(o) == 99

    fun objektEigentuemer(o: Long): Long? = if (o % 50 == 0L) IDENTITAET_ERSTE + (o / 50) % IDENTITAETEN else null

    fun objektEigenschaften(o: Long): Map<String, Any?> = linkedMapOf(
        "name" to "objekt-$o",
        "beschreibung" to "Messobjekt $o mit einem Text fester Laenge fuer das Lastprofil",
        "kategorie" to "k${o % 10}",
        "standort" to "s${o % 37}",
        "kostenstelle" to "${4000 + o % 300}",
        "abteilung" to objektAbteilung(o),
        "stufe" to objektStufe(o),
        "wert" to o % 1000,
        "zielrelevant" to (o % 10 == 0L),
    )

    /** Ein Principal, dem das Modell das Lesen erlaubt: eine Rolle 1..10 fuer den Typ des Objekts. */
    fun lesePrincipal(o: Long, zufall: Random): Int {
        val t = (o % TYPEN).toInt()
        return 20 * zufall.nextInt(500) + t + (if (zufall.nextBoolean()) 5 else 0)
    }

    /**
     * Ein Principal, dem das Modell das Aendern erlaubt (Erlaubnis E1): Mitglied einer unteren Gruppe unter der oberen
     * Gruppe, der die Wurzel des Baums gehoert, gleiche Abteilung, nicht in der gesperrten Gruppe.
     */
    fun aenderPrincipal(o: Long, zufall: Random): Int {
        val t = ((objektEinheit(o) - 1) / 100).toInt()
        val d = ((o / 1000) % 10).toInt()
        val s = 9 * t + zufall.nextInt(if (t == 9) 8 else 9)
        val k = d + 10 * zufall.nextInt(10)
        return s + 90 * k
    }
}
