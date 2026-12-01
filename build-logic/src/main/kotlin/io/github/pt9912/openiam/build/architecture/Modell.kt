package io.github.pt9912.openiam.build.architecture

/** Hauptrolle eines Moduls bzw. Rolle eines Pakets nach SPEC-279 Nr. 2. */
enum class Rolle(val bezeichnung: String) {
    KERN("Kern"),
    ANWENDUNG("Anwendungsschicht"),
    DRIVING("Driving Adapter"),
    DRIVEN("Driven Adapter"),
    KOMPOSITION("Komposition"),
    WERKZEUG("Werkzeug"),
    DEKLARATION("Deklaration"),
    OHNE("Ohne Laufzeitrolle");

    val hexagon: Boolean get() = this == KERN || this == ANWENDUNG
    val adapter: Boolean get() = this == DRIVING || this == DRIVEN

    companion object {
        fun von(text: String): Rolle? = entries.firstOrNull { it.bezeichnung == text }
    }
}

/** Art eines Moduls innerhalb von Kern und Anwendungsschicht (SPEC-279 Nr. 2 e)). */
enum class Art(val bezeichnung: String) {
    PORT("Port-Modul"),
    DOMAIN("Domain-Modell"),
    KEINE("-");

    companion object {
        fun von(text: String): Art? = entries.firstOrNull { it.bezeichnung == text }
    }
}

/** Zeile aus rollen.txt. zweiteRolle ist das Paket `adapter.driving` oder `adapter.driven`, sonst null. */
data class ModulRolle(val modul: String, val rolle: Rolle, val art: Art, val zweiteRolle: String?)

/** Eine deklarierte Abhaengigkeit eines Gradle-Projekts: Projekt (ziel = Projektname) oder Fremdkoordinate. */
data class Kante(val konfiguration: String, val projekt: Boolean, val ziel: String)

/** Was der Aufbau je Gradle-Projekt erhebt. verzeichnis ist relativ zur Wurzel, mit `/`. */
data class GradleModul(
    val name: String,
    val verzeichnis: String,
    val kanten: List<Kante>,
    val klassenVerzeichnisse: List<java.io.File>,
)

/** Ein Endpunkt einer Abhaengigkeit: Modul samt Rolle des Pakets (die zweite Rolle, falls das Paket sie traegt). */
data class Endpunkt(val modul: ModulRolle, val paketRolle: Rolle?) {
    val wirksam: Rolle get() = paketRolle ?: modul.rolle
}

/**
 * Technik aus technik.txt. besitzer leer und nirgends falsch: verboten in Kern, Anwendungsschicht und Typmodulen, frei in
 * Adaptern; nirgends wahr: in keinem Modul ausser der Komposition.
 */
data class Technik(
    val name: String,
    val gruppen: List<String>,
    val pakete: List<String>,
    val besitzer: Set<String>,
    val nirgends: Boolean,
)

/** Ausnahme nach SPEC-080; pfad ist der optionale Pfad-Praefix des Scopes. */
data class Ausnahme(
    val exceptionId: String,
    val ruleId: String,
    val modul: String,
    val pfad: String?,
    val ablauf: java.time.LocalDate,
    val zeile: Int,
)

/**
 * Ein Befund nach SPEC-075: Regel-ID, Modul, Datei und verletzte Abhaengigkeit. quelle nennt den Pruefer
 * (gradle, a-check, quelltext, bytecode, ausnahme).
 */
data class Befund(
    val ruleId: String,
    val modul: String,
    val datei: String,
    val zeile: Int?,
    val abhaengigkeit: String,
    val quelle: String,
    val meldung: String,
    val exceptionId: String? = null,
    val gedeckt: Boolean = false,
)

/** Die geschlossene Menge der Regel-IDs dieses Gates; ausser HEX-01 bis HEX-05 die Adresse der Festlegung. */
val REGELN = listOf("HEX-01", "HEX-02", "HEX-03", "HEX-04", "HEX-05", "SPEC-061", "SPEC-076.d", "SPEC-076.e",
    "SPEC-076.f", "SPEC-076.g", "SPEC-080")

const val BASISPAKET = "io.github.pt9912.openiam."
