// Einstieg: Anwendung, Lastgenerator oder Erzeugen des Schluesselpaars der Token.
package beleg

import java.nio.file.Path

fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "anwendung" -> Anwendung(Path.of("/schluessel"), (System.getenv("POOL") ?: "16").toInt()).starten()
        "last" -> {
            Last(Path.of("/schluessel")).ausfuehren(args.drop(1))
            System.exit(0) // Beendet die JVM; die Faeden des HTTP-Clients sind keine Daemons.
        }
        "schluessel" -> Token.schluesselErzeugen(Path.of(args[1]))
        else -> error("Aufruf: anwendung | last <phase>... | schluessel <verzeichnis>")
    }
}
