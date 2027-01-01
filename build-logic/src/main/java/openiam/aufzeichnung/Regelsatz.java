package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Die Regeln, nach denen eine Gruppe von Zielen auswählt, aus einer Datei im Repository. Je Zeile Name und Wert, durch
 * Tabulator getrennt; jeder Name steht genau einmal. Eine Liste nennt ihren Dateinamen neben dem Regelsatz:
 *
 * <ul>
 * <li>{@code diensteintraege}: {@code alle}, wenn ein Diensteintrag der Projekte für jede Testklasse zählt, oder
 * {@code benutzt}, wenn er allein für die zählt, die ihn lasen oder suchten
 * <li>{@code vorgaenger}: {@code ja}, wenn nach einem roten Lauf die Testklassen mitfahren, die vor der roten liefen,
 * sonst {@code nein}
 * <li>{@code einmalig}: Liste einmaliger Arbeit, dieselbe, mit der die Sonde aufzeichnet
 * <li>{@code wechselnd}: Liste der Werte, die je Lauf anders sind ({@link openiam.aufzeichnung.sonde.Wechselnd})
 * <li>{@code ausnahmen}: Liste der Testklassen, die immer fahren
 * <li>{@code grenze-zeit}: Grenze der Zeit mit Übernahme in Prozent der vollen Läufe, oder {@code keine}; dann verlangt
 * die Freigabe auch keine gefahrenen Änderungen
 * </ul>
 */
record Regelsatz(boolean diensteFuerAlle, boolean vorgaenger, Path einmalig, Path wechselnd, Path ausnahmen, double grenzeZeit) {
    private static final Set<String> NAMEN =
        Set.of("diensteintraege", "vorgaenger", "einmalig", "wechselnd", "ausnahmen", "grenze-zeit");
    /** Abschnitt der Liste einmaliger Arbeit, der allein für Benutzer der Klasse zählen soll. */
    private static final String NUR_BENUTZT = "initialisierung";

    static Regelsatz lesen(Path datei) throws IOException {
        Map<String, String> werte = new TreeMap<>();
        for (String zeile : Files.readAllLines(datei)) {
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split("\t", -1);
            if (feld.length != 2 || !NAMEN.contains(feld[0]) || feld[1].isBlank()
                || werte.put(feld[0], feld[1]) != null) {
                throw new Befund(datei.getFileName() + ": unbekannte oder doppelte Zeile '" + zeile + "'");
            }
        }
        if (!werte.keySet().equals(NAMEN)) {
            throw new Befund(datei.getFileName() + " nennt nicht jede Regel " + new java.util.TreeSet<>(NAMEN));
        }
        String dienste = werte.get("diensteintraege");
        if (!dienste.equals("alle") && !dienste.equals("benutzt")) {
            throw new Befund(datei.getFileName() + ": diensteintraege ist alle oder benutzt");
        }
        String vorgaenger = werte.get("vorgaenger");
        if (!vorgaenger.equals("ja") && !vorgaenger.equals("nein")) {
            throw new Befund(datei.getFileName() + ": vorgaenger ist ja oder nein");
        }
        Path einmalig = neben(datei, werte.get("einmalig"));
        for (String zeile : Files.readAllLines(einmalig)) {
            String[] feld = zeile.split("\t", -1);
            // Die Sonde kennt den Abschnitt nicht; sie zählte die Arbeit allein der Testklasse zu, die sie auslöste.
            if (!zeile.startsWith("#") && feld.length > 2 && feld[2].equals(NUR_BENUTZT)) {
                throw new Befund(einmalig.getFileName() + ": Abschnitt " + NUR_BENUTZT + " ist der Sonde unbekannt");
            }
        }
        return new Regelsatz(dienste.equals("alle"), vorgaenger.equals("ja"), einmalig, neben(datei, werte.get("wechselnd")),
            neben(datei, werte.get("ausnahmen")), werte.get("grenze-zeit").equals("keine") ? Double.POSITIVE_INFINITY : Double.parseDouble(werte.get("grenze-zeit")));
    }

    private static Path neben(Path datei, String name) {
        Path liste = datei.toAbsolutePath().resolveSibling(name);
        if (!Files.isRegularFile(liste)) {
            throw new Befund(datei.getFileName() + ": Liste " + name + " fehlt");
        }
        return liste;
    }
}
