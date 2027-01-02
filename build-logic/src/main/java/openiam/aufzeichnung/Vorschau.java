package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Sagt, welche Testklassen nach einer Änderung laufen müssten und warum. Der Unterschied zweier Stände wird auf den
 * Eingang jeder Testklasse aus einer Aufzeichnung angewandt; Einrichtung, Argumente und Umgebung vergleicht sie allein
 * zwischen zwei Aufzeichnungen. Übersprungen wird nichts.
 */
final class Vorschau {
    /** Ein Grund mit dem geänderten Gegenstand und der Datei, aus der die Änderung kommt, sonst {@code -}. */
    record Angabe(Grund grund, String gegenstand, String datei) {
        Angabe {
            if (grund == null || gegenstand == null || gegenstand.isBlank() || datei == null || datei.isBlank()) {
                throw new Befund("Grund ohne Gegenstand");
            }
        }
    }

    private record Ausnahme(String klasse, Grund grund, String ursache, String slice) {
    }

    private static final Pattern REIHENFOLGE = Pattern.compile("(?:ohne|mit) Reihenfolge ");
    private static final int GENANNTE_ANGABEN = 3;
    private static final int ANGABEN_JE_KLASSE = 3;
    private static final double JE_SEKUNDE = 1000.0;
    private static final Pattern SLICE = Pattern.compile("slice-[0-9]{3,}");

    private final Aufzeichnung alt;
    private final Aufzeichnung neu;
    private final Stand vorher;
    private final Stand nachher;
    private final List<Ausnahme> ausnahmen = new ArrayList<>();

    private final Map<String, Map<String, Angabe>> methoden = new HashMap<>();
    private final Map<String, Angabe> aufbau = new TreeMap<>();
    private final Map<String, Angabe> metadaten = new TreeMap<>();
    /** Ressource, dann ihre Änderung: beim Schema je Tabelle eine. */
    private final Map<String, List<Angabe>> ressourcen = new TreeMap<>();
    private final List<Angabe> fuerAlle = new ArrayList<>();
    private int geaendert;
    private final Set<String> fehlend = new TreeSet<>();
    private final Map<String, List<Angabe>> ergebnis = new TreeMap<>();
    private final List<String> uebernommen = new ArrayList<>();

    /** {@code neu} ist null, wenn allein zwei Stände verglichen werden. */
    Vorschau(Aufzeichnung alt, Stand vorher, Stand nachher, Aufzeichnung neu) {
        this.alt = alt;
        this.neu = neu;
        this.vorher = vorher;
        this.nachher = nachher;
    }

    // --- Ausnahmen --------------------------------------------------------------------------------------------------

    /** Liest die dauerhaften Ausnahmen; jede fehlerhafte Zeile beendet die Auswertung und steht in der Meldung. */
    void ausnahmenLesen(Path liste, Path planung) throws IOException {
        Collection<String> bekannt = klassen();
        Set<String> gesehen = new TreeSet<>();
        int nummer = 0;
        for (String zeile : Files.readAllLines(liste)) {
            nummer++;
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String stelle = liste.getFileName() + ":" + nummer + ": ";
            String[] feld = zeile.split("\t", -1);
            if (feld.length != 4) {
                throw new Befund(stelle + feld.length + " Felder, erwartet Testklasse, Kennung, Ursache und Slice");
            }
            Grund grund = Grund.zu(feld[1]);
            if (grund == null || !grund.unbestimmt) {
                throw new Befund(stelle + "unbekannte Kennung '" + feld[1] + "'");
            }
            if (feld[2].isBlank()) {
                throw new Befund(stelle + "ohne Ursache");
            }
            if (!bekannt.contains(feld[0])) {
                throw new Befund(stelle + "unbekannte Testklasse " + feld[0]);
            }
            sliceOffen(planung, feld[3], stelle);
            if (!gesehen.add(feld[0] + "\t" + feld[1])) {
                throw new Befund(stelle + "doppelte Zeile");
            }
            ausnahmen.add(new Ausnahme(feld[0], grund, feld[2], feld[3]));
        }
    }

    /** Der auflösende Slice liegt in open/, next/ oder in-progress/; ein Plan in done/ schließt ihn ab (SPEC-080). */
    private static void sliceOffen(Path planung, String slice, String stelle) throws IOException {
        if (!SLICE.matcher(slice).matches()) {
            throw new Befund(stelle + "Slice '" + slice + "' hat nicht die Form slice-<Nummer>");
        }
        if (planLiegtIn(planung.resolve("done"), slice)) {
            throw new Befund(stelle + slice + " ist abgeschlossen");
        }
        for (String ordner : List.of("open", "next", "in-progress")) {
            if (planLiegtIn(planung.resolve(ordner), slice)) {
                return;
            }
        }
        throw new Befund(stelle + "der Plan von " + slice + " fehlt");
    }

    private static boolean planLiegtIn(Path ordner, String slice) throws IOException {
        if (!Files.isDirectory(ordner)) {
            return false;
        }
        try (Stream<Path> alle = Files.walk(ordner)) {
            return alle.map(p -> p.getFileName().toString())
                .anyMatch(n -> n.equals(slice + ".md") || n.startsWith(slice + "-") && n.endsWith(".md"));
        }
    }

    // --- Unterschied ------------------------------------------------------------------------------------------------

    private void unterscheiden() {
        vorher.methoden.forEach((klasse, alle) -> {
            Map<String, Stand.Methode> jetzt = nachher.methoden.getOrDefault(klasse, Map.of());
            alle.forEach((methode, rumpf) -> {
                Stand.Methode neuer = jetzt.get(methode);
                if (neuer == null || !neuer.summe().equals(rumpf.summe())) {
                    String name = klasse.replace('/', '.') + "." + methode;
                    methoden.computeIfAbsent(klasse, k -> new TreeMap<>()).put(methode, new Angabe(Grund.METHODE,
                        name + (neuer == null ? " entfernt" : " geändert"), "-"));
                    zaehlen(alt.stand.methoden.getOrDefault(klasse, Map.of()).containsKey(methode), name);
                }
            });
        });
        Set<String> klassen = new TreeSet<>(vorher.aufbau.keySet());
        klassen.addAll(nachher.aufbau.keySet());
        for (String klasse : klassen) {
            Set<String> a = vorher.aufbau.get(klasse);
            Set<String> b = nachher.aufbau.get(klasse);
            String name = klasse.replace('/', '.');
            if (a == null) {
                aufbau.put(klasse, new Angabe(Grund.AUFBAU, name + " angelegt", "-"));
            } else if (!a.equals(b)) {
                aufbau.put(klasse, new Angabe(Grund.AUFBAU, name + (b == null ? " entfernt" : ": " + angaben(a, b)), "-"));
                zaehlen(alt.stand.aufbau.containsKey(klasse), name);
            } else if (!vorher.metadaten.get(klasse).equals(nachher.metadaten.get(klasse))) {
                metadaten.put(klasse, new Angabe(Grund.AUFBAU, name + ": kotlin.Metadata", "-"));
            }
        }
        ressourcenUnterscheiden();
        gemeinsamesUnterscheiden();
        if (neu != null) {
            laeufeUnterscheiden();
        }
    }

    private void zaehlen(boolean vorhanden, String name) {
        geaendert++;
        if (!vorhanden) {
            fehlend.add(name);
        }
    }

    private static String angaben(Set<String> a, Set<String> b) {
        List<String> texte = new ArrayList<>();
        a.stream().filter(x -> !b.contains(x)).forEach(x -> texte.add("ohne " + x));
        b.stream().filter(x -> !a.contains(x)).forEach(x -> texte.add("mit " + x));
        // Eine geänderte Reihenfolge steht allein da, wenn kein Eintrag hinzukam oder wegfiel.
        if (texte.stream().anyMatch(t -> !REIHENFOLGE.matcher(t).lookingAt())) {
            texte.removeIf(t -> REIHENFOLGE.matcher(t).lookingAt());
        }
        String text = String.join("; ", texte.subList(0, Math.min(GENANNTE_ANGABEN, texte.size())));
        return texte.size() > GENANNTE_ANGABEN ? text + "; und " + (texte.size() - GENANNTE_ANGABEN) + " weitere" : text;
    }

    private void ressourcenUnterscheiden() {
        Set<String> namen = new TreeSet<>(vorher.ressourcen.keySet());
        namen.addAll(nachher.ressourcen.keySet());
        for (String name : namen) {
            Stand.Datei a = vorher.ressourcen.get(name);
            Stand.Datei b = nachher.ressourcen.get(name);
            if (a != null && b != null && a.summe().equals(b.summe())) {
                continue;
            }
            String datei = b == null ? a.pfad() : b.pfad();
            List<Angabe> angaben = new ArrayList<>();
            if (a != null && b != null && vorher.schema.containsKey(name) && nachher.schema.containsKey(name)) {
                angaben.addAll(tabellen(vorher.schema.get(name), nachher.schema.get(name), datei));
                // Welche Tabelle eine Testklasse berührt, ist nicht aufgezeichnet: Eine Änderung trifft alle.
                fuerAlle.addAll(angaben);
            }
            if (angaben.isEmpty()) {
                angaben.add(new Angabe(Grund.RESSOURCE,
                    name + (a == null ? " angelegt" : b == null ? " entfernt" : " geändert"), datei));
            }
            ressourcen.put(name, angaben);
            // Eine Klasse außerhalb des Pakets der Projekte: Wer sie vergeblich suchte, ist nicht aufgezeichnet.
            if (name.startsWith("META-INF/services/") && !name.endsWith("/") || name.equals("junit-platform.properties")
                || name.startsWith("(erzeugt) ") || name.endsWith(".class") && (a == null || b == null)) {
                fuerAlle.addAll(angaben);
            }
        }
        unterschiede(vorher.klassendateien, nachher.klassendateien, (klasse, wie) ->
            ressourcen.put(klasse + ".class", List.of(new Angabe(Grund.RESSOURCE, klasse + ".class " + wie.wort(), "-"))));
    }

    private static List<Angabe> tabellen(Map<String, String> a, Map<String, String> b, String datei) {
        Set<String> namen = new TreeSet<>(a.keySet());
        namen.addAll(b.keySet());
        List<Angabe> angaben = new ArrayList<>();
        for (String name : namen) {
            if (!java.util.Objects.equals(a.get(name), b.get(name))) {
                String art = !a.containsKey(name) ? " angelegt" : !b.containsKey(name) ? " entfernt" : " geändert";
                angaben.add(new Angabe(Grund.SCHEMA, "Tabelle " + name + art, datei));
            }
        }
        return angaben;
    }

    private void gemeinsamesUnterscheiden() {
        archiveUnterscheiden();
        List<String> folgeVorher = gemeinsame(vorher.klassenpfad, nachher.klassenpfad);
        List<String> folgeNachher = gemeinsame(nachher.klassenpfad, vorher.klassenpfad);
        if (!folgeVorher.equals(folgeNachher)) {
            fuerAlle.add(new Angabe(Grund.JVM, "Reihenfolge des Klassenpfads", ursache()));
        }
        unterschiede(vorher.dienste, nachher.dienste, (name, wie) -> {
            String[] teil = name.split("\t", -1);
            fuerAlle.add(new Angabe(Grund.DIENST, teil[1] + " " + teil[2] + ": " + wie, teil[0]));
        });
    }

    /**
     * Ein Archiv, das hinzukommt, wegfällt oder andere Klassennamen trägt, kann jede Suche anders beantworten und zählt
     * für alle; ein anderer Inhalt zählt, wenn die JVM eine Klasse daraus lud. Seine Ressourcen zählen einzeln.
     */
    private void archiveUnterscheiden() {
        Set<String> geladen = new TreeSet<>();
        for (String[] feld : alt.gemeinsam) {
            if (feld[0].equals("BIBLIOTHEK") && feld[2].equals("geladen")) {
                geladen.add(Stand.ohneVersion(feld[1]));
            }
        }
        Map<String, List<String>> a = nachNamen(vorher);
        Map<String, List<String>> b = nachNamen(nachher);
        Set<String> namen = new TreeSet<>(a.keySet());
        namen.addAll(b.keySet());
        for (String name : namen) {
            List<String> links = a.getOrDefault(name, List.of());
            List<String> rechts = b.getOrDefault(name, List.of());
            for (int i = 0; i < Math.max(links.size(), rechts.size()); i++) {
                String von = i < links.size() ? links.get(i) : null;
                String nach = i < rechts.size() ? rechts.get(i) : null;
                Stand.Archiv archiv = von == null ? null : vorher.bibliotheken.get(von);
                Stand.Archiv neues = nach == null ? null : nachher.bibliotheken.get(nach);
                if (archiv == null || neues == null || !archiv.klassen().equals(neues.klassen())
                    || geladen.contains(name) && !archiv.equals(neues)) {
                    fuerAlle.add(new Angabe(Grund.BIBLIOTHEK, von == null ? nach + " neu" : von + " -> "
                        + (nach == null ? "fehlt" : nach), ursache()));
                }
            }
        }
    }

    private static Map<String, List<String>> nachNamen(Stand stand) {
        Map<String, List<String>> namen = new TreeMap<>();
        stand.bibliotheken.keySet().forEach(n ->
            namen.computeIfAbsent(Stand.ohneVersion(n), x -> new ArrayList<>()).add(n));
        return namen;
    }

    private static List<String> gemeinsame(List<String> a, List<String> b) {
        return a.stream().filter(b::contains).toList();
    }

    /** Zwei Werte desselben Gegenstands; null, wo er fehlt. */
    private record Wechsel(String von, String nach) {
        String wort() {
            return von == null ? "neu" : nach == null ? "entfallen" : "geändert";
        }

        @Override
        public String toString() {
            return (von == null ? "(fehlt)" : von) + " -> " + (nach == null ? "(fehlt)" : nach);
        }
    }

    private interface Ziel {
        void melden(String name, Wechsel wie);
    }

    private static void unterschiede(Map<String, String> a, Map<String, String> b, Ziel ziel) {
        Set<String> namen = new TreeSet<>(a.keySet());
        namen.addAll(b.keySet());
        for (String name : namen) {
            Wechsel wie = new Wechsel(a.get(name), b.get(name));
            if (!java.util.Objects.equals(wie.von(), wie.nach())) {
                ziel.melden(name, wie);
            }
        }
    }

    /**
     * Argumente, Umgebung, Einrichtung und Gradle: allein zwei Aufzeichnungen nennen sie. Ihre Werte sind Prüfsummen;
     * die Angabe nennt den Namen und ob er neu, entfallen oder geändert ist.
     */
    private void laeufeUnterscheiden() {
        unterschiede(gemeinsame(alt), gemeinsame(neu), (name, wie) -> {
            String[] teil = name.split("\t", -1);
            Grund grund = Grund.zu(teil[0]);
            if (grund == null || grund.unbestimmt) {
                throw new Befund("nicht zuzuordnender Unterschied " + name.replace('\t', ' ') + ": " + wie.wort()
                    + " bei " + String.join(", ", klassen()));
            }
            if (grund == Grund.EINRICHTUNG) {
                fuerAlle.add(new Angabe(grund, teil[2] + ": " + wie.wort(), teil[1]));
            } else {
                fuerAlle.add(new Angabe(grund, teil[1] + ": " + wie.wort(), ursache()));
            }
        });
        Set<String> gezaehlt = new TreeSet<>();
        // Was allein der neue Lauf liest, las keine Testklasse der alten Aufzeichnung.
        alt.variablen.forEach((name, v) -> {
            if (alt.ganzeUmgebung || !v.art().equals("frei")) {
                gezaehlt.add(name);
            }
        });
        neu.variablen.forEach((name, v) -> {
            if (alt.ganzeUmgebung || v.art().equals("muster")) {
                gezaehlt.add(name);
            }
        });
        for (Stand stand : List.of(vorher, nachher)) {
            stand.dienste.keySet().stream().map(n -> n.split("\t", -1)).filter(t -> t[1].equals(Stand.UMGEBUNG))
                .forEach(t -> gezaehlt.add(t[2]));
        }
        unterschiede(werte(alt, gezaehlt), werte(neu, gezaehlt), (name, wie) ->
            fuerAlle.add(new Angabe(Grund.UMGEBUNG, name + ": " + wie.wort(), ursache())));
    }

    /** Die Werte der genannten Variablen; eine nicht gesetzte fehlt, gleich ob der Lauf sie las. */
    private static Map<String, String> werte(Aufzeichnung aufzeichnung, Set<String> namen) {
        Map<String, String> werte = new TreeMap<>();
        for (String name : namen) {
            Aufzeichnung.Variable variable = aufzeichnung.variablen.get(name);
            if (variable != null && !variable.wert().equals("-")) {
                werte.put(name, variable.wert());
            }
        }
        return werte;
    }

    /** Ein Gegenstand mit verschiedenen Werten in mehreren Testprozessen trägt sie alle. */
    private static Map<String, String> gemeinsame(Aufzeichnung aufzeichnung) {
        Map<String, Set<String>> angaben = new TreeMap<>();
        for (String[] feld : aufzeichnung.gemeinsam) {
            if (feld[0].equals("EINRICHTUNG")) {
                angaben.put(String.join("\t", feld), Set.of("aufgerufen"));
            } else if (!feld[0].equals("BIBLIOTHEK") || !feld[2].equals("geladen")) {
                angaben.computeIfAbsent(feld[0] + "\t" + feld[1], k -> new TreeSet<>()).add(feld[2]);
            }
        }
        Map<String, String> werte = new TreeMap<>();
        angaben.forEach((name, alle) -> werte.put(name, String.join(" und ", alle)));
        return werte;
    }

    /** Die geänderten Dateien des Build-Rahmens; aus einer von ihnen kommt ein anderer gemeinsamer Wert. */
    private String ursache() {
        List<String> dateien = new ArrayList<>();
        unterschiede(vorher.rahmen, nachher.rahmen, (name, wie) -> dateien.add(name));
        return dateien.isEmpty() ? "(Aufruf; keine Datei des Build-Rahmens geändert)" : String.join(",", dateien);
    }

    // --- Testklassen ------------------------------------------------------------------------------------------------

    private Collection<String> klassen() {
        return neu == null ? alt.klassen.keySet() : neu.klassen.keySet();
    }

    private long laufzeit(String klasse) {
        Long eigene = neu == null ? null : neu.laufzeit.get(klasse);
        return eigene != null ? eigene : alt.laufzeit.getOrDefault(klasse, 0L);
    }

    void rechnen() {
        if (neu != null && alt.beschaedigt == null && !alt.schluessel.equals(neu.schluessel)) {
            alt.beschaedigt = "Prüfsummen mit einem anderen Schlüssel";
        }
        if (alt.beschaedigt == null) {
            unterscheiden();
        }
        for (String klasse : klassen()) {
            List<Angabe> angaben = new ArrayList<>(eingang(klasse));
            for (Ausnahme ausnahme : ausnahmen) {
                if (ausnahme.klasse().equals(klasse)) {
                    angaben.add(new Angabe(ausnahme.grund(), "Ausnahme: " + ausnahme.ursache(), ausnahme.slice()));
                }
            }
            if (angaben.isEmpty()) {
                uebernommen.add(klasse);
            } else {
                ergebnis.put(klasse, angaben);
            }
        }
    }

    private List<Angabe> eingang(String klasse) {
        if (alt.beschaedigt != null) {
            return List.of(new Angabe(Grund.UNGUELTIG, alt.beschaedigt, "-"));
        }
        if (!alt.klassen.containsKey(klasse)) {
            return List.of(new Angabe(Grund.NEU, "ohne Aufzeichnung", "-"));
        }
        if (alt.ungueltig.containsKey(klasse)) {
            return List.of(new Angabe(Grund.UNGUELTIG, alt.ungueltig.get(klasse), "-"));
        }
        Aufzeichnung.Inhalt inhalt = alt.inhalte.get(klasse);
        List<Angabe> angaben = new ArrayList<>();
        if (!inhalt.ergebnis.equals("PASS")) {
            angaben.add(new Angabe(Grund.NICHT_BESTANDEN, "Ergebnis " + inhalt.ergebnis, "-"));
        }
        if (inhalt.kindFehlt) {
            angaben.add(new Angabe(Grund.KIND_UNVOLLSTAENDIG, "Trefferdatei einer weiteren JVM fehlt", "-"));
        }
        for (String datei : inhalt.dateien) {
            angaben.add(new Angabe(Grund.DATEI, "liest " + datei, datei));
        }
        methoden.forEach((k, alle) -> {
            Set<String> gelaufen = inhalt.methoden.getOrDefault(k, Set.of());
            alle.forEach((methode, angabe) -> {
                if (gelaufen.contains(methode)) {
                    angaben.add(angabe);
                }
            });
        });
        Set<String> typen = inhalt.benutzt;
        aufbau.forEach((k, angabe) -> {
            if (typen.contains(k)) {
                angaben.add(angabe);
            }
        });
        if (alt.metadaten) {
            metadaten.forEach((k, angabe) -> {
                if (typen.contains(k)) {
                    angaben.add(angabe);
                }
            });
        }
        for (String name : inhalt.ressourcen) {
            for (String form : List.of(name, name.endsWith("/") ? name.substring(0, name.length() - 1) : name + "/")) {
                ressourcen.getOrDefault(form, List.of()).stream().filter(a -> !fuerAlle.contains(a)).forEach(angaben::add);
            }
        }
        if (neu != null) {
            inhalt.aussen.forEach((name, werte) -> {
                Set<String> jetzt = aussenJetzt(klasse, name);
                if (!werte.equals(jetzt)) {
                    angaben.add(new Angabe(Grund.RESSOURCE, name + (jetzt.isEmpty() ? " entfallen" : " geändert"), "-"));
                }
            });
        }
        if (neu != null && angaben.isEmpty() && neu.inhalte.get(klasse) != null) {
            // Ihr Code ist gleich: Nur ein anderer kann geändert haben, was sie findet.
            neu.inhalte.get(klasse).aussen.keySet().stream()
                .filter(n -> alt.inhalte.values().stream().noneMatch(i -> i.aussen.containsKey(n)))
                .forEach(n -> angaben.add(new Angabe(Grund.RESSOURCE, n + " neu", "-")));
        }
        angaben.addAll(fuerAlle);
        return angaben;
    }

    /** Der Inhalt einer Datei außerhalb des Arbeitsbaums im neuen Lauf, so wie ihn die Testklasse oder sonst eine las. */
    private Set<String> aussenJetzt(String klasse, String name) {
        Aufzeichnung.Inhalt eigener = neu.inhalte.get(klasse);
        if (eigener != null && eigener.aussen.containsKey(name)) {
            return eigener.aussen.get(name);
        }
        Set<String> alle = new TreeSet<>();
        neu.inhalte.values().forEach(i -> alle.addAll(i.aussen.getOrDefault(name, Set.of())));
        return alle;
    }

    // --- Ausgabe ----------------------------------------------------------------------------------------------------

    /** Schreibt {@code vorschau.tsv} und {@code summen.tsv} nach {@code ziel} und die Kurzfassung nach {@code aus}. */
    void schreiben(Path ziel, Appendable aus) throws IOException {
        Files.createDirectories(ziel);
        List<String> zeilen = new ArrayList<>();
        Map<Grund, Set<String>> jeGrund = new EnumMap<>(Grund.class);
        Map<Grund, Set<String>> allein = new EnumMap<>(Grund.class);
        ergebnis.forEach((klasse, angaben) -> {
            Set<Grund> gruende = new TreeSet<>();
            for (Angabe angabe : angaben) {
                zeilen.add(klasse + "\t" + angabe.grund().kennung + "\t" + angabe.gegenstand() + "\t" + angabe.datei());
                gruende.add(angabe.grund());
            }
            gruende.forEach(g -> jeGrund.computeIfAbsent(g, x -> new TreeSet<>()).add(klasse));
            if (gruende.size() == 1) {
                allein.computeIfAbsent(gruende.iterator().next(), x -> new TreeSet<>()).add(klasse);
            }
        });
        uebernommen.forEach(klasse -> zeilen.add(klasse + "\t-\twäre übernommen\t-"));
        Text.schreiben(ziel.resolve("vorschau.tsv"), zeilen);

        List<String> summen = new ArrayList<>();
        summen.add("grund\tklassen\tms\tallein-klassen\tallein-ms");
        for (Map.Entry<Grund, Set<String>> eintrag : jeGrund.entrySet()) {
            Set<String> einzige = allein.getOrDefault(eintrag.getKey(), Set.of());
            summen.add(eintrag.getKey().kennung + "\t" + eintrag.getValue().size() + "\t" + zeit(eintrag.getValue())
                + "\t" + einzige.size() + "\t" + zeit(einzige));
        }
        summen.add("laufen\t" + ergebnis.size() + "\t" + zeit(ergebnis.keySet()) + "\t-\t-");
        summen.add("gesamt\t" + klassen().size() + "\t" + zeit(klassen()) + "\t-\t-");
        summen.add("geaendert\t" + geaendert + "\t-\t-\t-");
        summen.add("fehlend\t" + fehlend.size() + "\t-\t-\t-");
        Text.schreiben(ziel.resolve("summen.tsv"), summen);
        Text.schreiben(ziel.resolve("fehlend.tsv"), fehlend);

        for (Map.Entry<String, List<Angabe>> eintrag : ergebnis.entrySet()) {
            Map<Grund, List<Angabe>> nach = new EnumMap<>(Grund.class);
            eintrag.getValue().forEach(a -> nach.computeIfAbsent(a.grund(), g -> new ArrayList<>()).add(a));
            aus.append(eintrag.getKey()).append(" läuft:\n");
            for (Map.Entry<Grund, List<Angabe>> g : nach.entrySet()) {
                List<Angabe> alle = g.getValue();
                for (Angabe a : alle.subList(0, Math.min(ANGABEN_JE_KLASSE, alle.size()))) {
                    aus.append("  ").append(g.getKey().kennung).append(' ').append(a.gegenstand())
                        .append(a.datei().equals("-") ? "" : " (" + a.datei() + ")").append('\n');
                }
                if (alle.size() > ANGABEN_JE_KLASSE) {
                    aus.append("  ").append(g.getKey().kennung).append(" und ")
                        .append(String.valueOf(alle.size() - ANGABEN_JE_KLASSE)).append(" weitere\n");
                }
            }
        }
        for (String klasse : uebernommen) {
            aus.append(klasse).append(" wäre übernommen\n");
        }
        for (Map.Entry<Grund, Set<String>> eintrag : jeGrund.entrySet()) {
            Set<String> einzige = allein.getOrDefault(eintrag.getKey(), Set.of());
            aus.append(String.format("Grund %s: %d Klassen, %.1f s; allein deshalb %d, %.1f s. %s%n",
                eintrag.getKey().kennung, eintrag.getValue().size(), zeit(eintrag.getValue()) / JE_SEKUNDE,
                einzige.size(), zeit(einzige) / JE_SEKUNDE, eintrag.getKey().satz).replace(". \n", ".\n"));
        }
        aus.append(String.format("Gesamt: %d von %d Klassen laufen, %.1f von %.1f s%n", ergebnis.size(),
            klassen().size(), zeit(ergebnis.keySet()) / JE_SEKUNDE, zeit(klassen()) / JE_SEKUNDE));
        if (!fehlend.isEmpty()) {
            aus.append(String.format("Nicht am Stand der Aufzeichnung: %d von %d geänderten Methoden und Klassen%n",
                fehlend.size(), geaendert));
        }
    }

    private long zeit(Collection<String> klassen) {
        return klassen.stream().mapToLong(this::laufzeit).sum();
    }
}
