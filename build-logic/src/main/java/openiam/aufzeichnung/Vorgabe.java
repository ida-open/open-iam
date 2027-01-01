package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Was ein Testprozess vom Aufruf bekommt, festgehalten vor seinem Start: JDK, Argumente, Systemeigenschaften und
 * Umgebung. Der Build schreibt die Vorgabe, bevor die Auswahl sie mit den Einträgen vergleicht; ein Wert steht allein
 * als Prüfsumme darin.
 *
 * <p>Werte, die je Lauf anders sind, nennt die {@link Werteliste} des Ziels. Jeder andere Name zählt mit seinem Wert;
 * der Pfad des Arbeitsbaums steht darin als {@code <wurzel>}.
 */
public final class Vorgabe {
    /** Umgebung, die das JDK, die C-Bibliothek, Docker oder PostgreSQL liest, ohne dass die Sonde es sieht. */
    private static final Pattern MUSTER = Pattern.compile(
        "JAVA_TOOL_OPTIONS|JDK_JAVA_OPTIONS|_JAVA_OPTIONS|LANG|LC_.*|TZ|DOCKER_.*|COMPOSE_.*|PG[A-Z]+|OPENIAM_.*");
    /** Variablen der Aufzeichnung und der Auswahl selbst. */
    private static final Pattern EIGENE = Pattern.compile("OPENIAM_(AUFZEICHNUNG|KLASSENAUSWAHL).*");

    /** Der Wert einer Variable; {@code muster} ist wahr, wenn sie auch ungelesen zählt. */
    record Variable(String wert, boolean muster) {
    }

    final Map<String, String> jvm = new TreeMap<>();
    final Map<String, Variable> variablen = new TreeMap<>();

    private Vorgabe() {
    }

    /**
     * Schreibt die Vorgabe eines Testprozesses. {@code argumente} sind seine Argumente ohne den Agenten, {@code fest}
     * Namen und Werte, die keine Geheimnisse sind, etwa die Version des JDK; {@code regeln} ist die Liste wechselnder
     * Werte.
     */
    public static void schreiben(Path ziel, Path eintraege, Path wurzel, Path regeln, Map<String, String> fest,
        List<String> argumente, Map<String, String> umgebung) throws IOException {
        Geheimnis geheimnis = Geheimnis.lesen(eintraege);
        Werteliste werte = Werteliste.lesen(regeln);
        Map<String, String> zeilen = new TreeMap<>();
        fest.forEach((name, wert) -> zeilen.put("JVM\t" + Text.einzeilig(name), Text.einzeilig(wert)));
        for (String argument : argumente) {
            int gleich = argument.indexOf('=');
            String links = gleich < 0 ? argument : argument.substring(0, gleich);
            String wert = gleich < 0 ? "" : argument.substring(gleich + 1);
            String name = links.startsWith("-D") ? "Systemeigenschaft " + links.substring(2) : "Argument " + links;
            String gezaehlt = werte.anwenden(links.startsWith("-D") ? links.substring(2) : links, wert, wurzel);
            if (gezaehlt != null) {
                // Ein Argument darf mehrfach stehen, und seine Folge zählt.
                zeilen.merge("JVM\t" + Text.einzeilig(name), geheimnis.summe(gezaehlt), (a, b) -> a + "," + b);
            }
        }
        umgebung.forEach((name, wert) -> {
            String gezaehlt = EIGENE.matcher(name).matches() ? null : werte.anwenden(name, wert, wurzel);
            if (gezaehlt != null) {
                zeilen.put("VARIABLE\t" + Text.einzeilig(name), geheimnis.summe(gezaehlt) + "\t"
                    + (MUSTER.matcher(name).matches() ? "muster" : "frei"));
            }
        });
        List<String> ausgabe = new ArrayList<>();
        zeilen.forEach((name, wert) -> ausgabe.add(name + "\t" + wert));
        Text.schreiben(ziel, ausgabe);
    }

    static Vorgabe lesen(Path datei) throws IOException {
        Vorgabe vorgabe = new Vorgabe();
        for (String zeile : Files.readAllLines(datei)) {
            String[] feld = zeile.split("\t", -1);
            if (feld.length == 3 && feld[0].equals("JVM")) {
                vorgabe.jvm.put(feld[1], feld[2]);
            } else if (feld.length == 4 && feld[0].equals("VARIABLE")) {
                vorgabe.variablen.put(feld[1], new Variable(feld[2], feld[3].equals("muster")));
            } else {
                throw new Befund(datei.getFileName() + ": unbekannte Zeile");
            }
        }
        if (vorgabe.jvm.isEmpty()) {
            throw new Befund(datei.getFileName() + " nennt keine JVM");
        }
        return vorgabe;
    }
}
