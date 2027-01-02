package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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
 * <li>{@code einmalig}: Listen einmaliger Arbeit, durch Komma getrennt, dieselben, mit denen die Sonde aufzeichnet
 * <li>{@code wechselnd}: Liste der Werte, die je Lauf anders sind ({@link openiam.aufzeichnung.sonde.Wechselnd})
 * <li>{@code ausnahmen}: Liste der Testklassen, die immer fahren
 * <li>{@code erzeugt}: Liste der Dateien, die ein gestartetes Programm im Test erzeugt ({@link Laufort}), oder
 * {@code keine}
 * <li>{@code skripte}: was die Auswahl für diese Ziele aufruft und ihr Angaben übergibt, durch Komma getrennt, je Pfad ab
 * der Wurzel des Repositorys
 * <li>{@code grenze-zeit}: Grenze der Zeit mit Übernahme in Prozent der vollen Läufe, oder {@code keine}; dann verlangt
 * die Freigabe auch keine gefahrenen Änderungen
 * </ul>
 */
record Regelsatz(Path datei, boolean diensteFuerAlle, boolean vorgaenger, List<Path> einmalig, Path wechselnd, Path ausnahmen,
    Path erzeugt, List<Path> skripte, double grenzeZeit) {
    private static final Set<String> NAMEN =
        Set.of("diensteintraege", "vorgaenger", "einmalig", "wechselnd", "ausnahmen", "erzeugt", "skripte",
            "grenze-zeit");

    /** Ein Regelsatz liegt in {@code tools/repo/aufzeichnung}. */
    private static final String TIEFE = "../../../";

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
        List<Path> einmalig = new ArrayList<>();
        for (String name : werte.get("einmalig").split(",", -1)) {
            einmalig.add(neben(datei, name));
        }
        List<Path> skripte = new ArrayList<>();
        for (String name : werte.get("skripte").split(",", -1)) {
            skripte.add(neben(datei, TIEFE + name));
        }
        String erzeugt = werte.get("erzeugt");
        String grenze = werte.get("grenze-zeit");
        return new Regelsatz(datei.toAbsolutePath(), dienste.equals("alle"), vorgaenger.equals("ja"), List.copyOf(einmalig),
            neben(datei, werte.get("wechselnd")), neben(datei, werte.get("ausnahmen")),
            erzeugt.equals("keine") ? null : neben(datei, erzeugt), List.copyOf(skripte),
            grenze.equals("keine") ? Double.POSITIVE_INFINITY : Double.parseDouble(grenze));
    }

    /** Der Regelsatz, jede Liste und jedes Skript, das er nennt. */
    List<Path> dateien() {
        List<Path> alle = new ArrayList<>(List.of(datei, wechselnd, ausnahmen));
        alle.addAll(einmalig);
        alle.addAll(skripte);
        if (erzeugt != null) {
            alle.add(erzeugt);
        }
        return alle;
    }

    private static Path neben(Path datei, String name) {
        Path liste = datei.toAbsolutePath().resolveSibling(name).normalize();
        if (!Files.isRegularFile(liste)) {
            throw new Befund(datei.getFileName() + ": " + liste.getFileName() + " fehlt");
        }
        return liste;
    }
}
