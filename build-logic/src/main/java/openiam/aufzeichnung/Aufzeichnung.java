package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Die abgeschlossene Aufzeichnung eines Laufs: {@code kopf}, {@code stand.tsv} und je Testprozess ein Verzeichnis
 * {@code jvm-<n>}. Der Kopf nennt jede Testklasse mit ihrem Testprozess und die Prüfsumme jeder Datei.
 */
final class Aufzeichnung {
    static final String FORMAT = "3";
    private static final Set<String> ERGEBNISSE = Set.of("PASS", "FAIL", "SKIP");

    /** Was in einem Abschnitt steht; {@code metadaten} ist wahr, wenn die JVM die Kotlin-Reflexion geladen hat. */
    static final class Inhalt {
        /** Klasse, dann Methode mit Deskriptor. */
        final Map<String, Set<String>> methoden = new TreeMap<>();
        final Set<String> geladen = new TreeSet<>();
        /** Die benutzten Klassen; aus der Datei zuerst die geladenen und gesuchten, nach {@link #benutzen} alle. */
        final Set<String> benutzt = new TreeSet<>();
        final Set<String> ressourcen = new TreeSet<>();
        final Set<String> dateien = new TreeSet<>();
        /** Art und Pfad einer Datei außerhalb des Arbeitsbaums, dann die Prüfsummen ihres Inhalts. */
        final Map<String, Set<String>> aussen = new TreeMap<>();
        boolean kindFehlt;
        String ergebnis = "-";

        void vereinigen(Inhalt anderer) {
            anderer.methoden.forEach((k, m) -> methoden.computeIfAbsent(k, n -> new TreeSet<>()).addAll(m));
            geladen.addAll(anderer.geladen);
            benutzt.addAll(anderer.benutzt);
            ressourcen.addAll(anderer.ressourcen);
            dateien.addAll(anderer.dateien);
            anderer.aussen.forEach((n, s) -> aussen.computeIfAbsent(n, x -> new TreeSet<>()).addAll(s));
            kindFehlt |= anderer.kindFehlt;
        }
    }

    final Path ort;
    /** Testklasse, dann Name ihres Testprozesses. */
    final Map<String, String> klassen = new TreeMap<>();
    /** Testklasse, dann warum ihre Aufzeichnung nicht gilt. */
    final Map<String, String> ungueltig = new TreeMap<>();
    final Map<String, Inhalt> inhalte = new TreeMap<>();
    final Map<String, Long> laufzeit = new TreeMap<>();
    /** Eine Variable der Umgebung: Prüfsumme, {@code -} ohne Wert, und {@code muster}, {@code gelesen} oder {@code frei}. */
    record Variable(String wert, String art) {
    }

    final Map<String, Variable> variablen = new TreeMap<>();
    /** Die Kennungen der Schlüssel, mit denen die Prüfsummen der Werte entstanden. */
    final Set<String> schluessel = new TreeSet<>();
    boolean ganzeUmgebung;
    /** Art, Gegenstand und Wert der übrigen gemeinsamen Eingänge aller Testprozesse. */
    final List<String[]> gemeinsam = new ArrayList<>();
    boolean metadaten;
    Stand stand;
    /** Warum die ganze Aufzeichnung nicht gilt, oder null. */
    String beschaedigt;

    private Aufzeichnung(Path ort) {
        this.ort = ort;
    }

    static Aufzeichnung lesen(Path ort) throws IOException {
        Aufzeichnung a = new Aufzeichnung(ort);
        Map<String, String> summen = new TreeMap<>();
        if (!Files.isRegularFile(ort.resolve("kopf"))) {
            a.beschaedigt = "kopf fehlt";
            return a;
        }
        for (String zeile : Files.readAllLines(ort.resolve("kopf"))) {
            String[] feld = zeile.split("\t", -1);
            switch (feld[0]) {
                case "format" -> {
                    if (!feld[1].equals(FORMAT)) {
                        a.beschaedigt = "kopf: format " + feld[1] + ", erwartet " + FORMAT;
                        return a;
                    }
                }
                case "klasse" -> a.klassen.put(feld[1], feld[2]);
                case "summe" -> summen.put(feld[1], feld[2]);
                case "lauf", "commit", "arbeitsbaum", "ergebnis" -> { }
                default -> {
                    a.beschaedigt = "kopf: unbekannte Angabe " + feld[0];
                    return a;
                }
            }
        }
        if (summen.isEmpty()) {
            a.beschaedigt = "kopf: keine Prüfsumme";
        }
        // Eine Datei ohne Prüfsumme im Kopf gilt wie eine beschädigte.
        Set<String> defekt = new HashSet<>();
        for (Map.Entry<String, String> klasse : a.klassen.entrySet()) {
            for (String name : List.of("init.tsv", "einmalig.tsv", "gemeinsam.tsv", "laufzeit.tsv",
                "klasse-" + klasse.getKey() + ".tsv")) {
                defekt.add(klasse.getValue() + "/" + name);
            }
        }
        defekt.add("stand.tsv");
        defekt.removeAll(summen.keySet());
        for (Map.Entry<String, String> summe : summen.entrySet()) {
            Path datei = ort.resolve(summe.getKey());
            if (!Files.isRegularFile(datei) || !Text.summe(Files.readAllBytes(datei)).equals(summe.getValue())) {
                defekt.add(summe.getKey());
            }
        }
        if (defekt.contains("stand.tsv")) {
            a.beschaedigt = "stand.tsv beschädigt";
        }
        if (a.beschaedigt == null) {
            a.stand = Stand.lesen(ort.resolve("stand.tsv"));
            a.prozesseLesen(defekt);
        }
        return a;
    }

    private void prozesseLesen(Set<String> defekt) throws IOException {
        for (String jvm : new TreeSet<>(klassen.values())) {
            List<String> eigene = klassen.keySet().stream().filter(k -> klassen.get(k).equals(jvm)).toList();
            String grund = null;
            for (String name : List.of("init.tsv", "einmalig.tsv", "gemeinsam.tsv", "laufzeit.tsv")) {
                if (defekt.contains(jvm + "/" + name)) {
                    grund = jvm + "/" + name + " beschädigt";
                }
            }
            Inhalt alle = new Inhalt();
            Map<String, Set<String>> init = new TreeMap<>();
            if (grund == null) {
                Inhalt initialisierung = inhalt(ort.resolve(jvm).resolve("init.tsv"), "init");
                init.putAll(initialisierung.methoden);
                initialisierung.methoden.clear();
                alle.vereinigen(initialisierung);
                alle.vereinigen(inhalt(ort.resolve(jvm).resolve("einmalig.tsv"), "einmalig"));
                for (String zeile : Files.readAllLines(ort.resolve(jvm).resolve("gemeinsam.tsv"))) {
                    String[] feld = zeile.split("\t", -1);
                    if (feld[0].equals("metadaten")) {
                        metadaten |= feld[1].equals("ja");
                    } else if (feld[0].equals("fehler")) {
                        grund = feld[1] + ": " + feld[2];
                    } else if (feld[0].equals("schluessel")) {
                        schluessel.add(feld[1]);
                    } else if (feld[0].equals("umgebung")) {
                        ganzeUmgebung |= feld[1].equals("ganz");
                    } else if (feld[0].equals("VARIABLE")) {
                        variablen.merge(feld[1], new Variable(feld[2], feld[3]), (a, b) -> a.art().equals("frei") ? b : a);
                    } else {
                        gemeinsam.add(feld);
                    }
                }
                for (String zeile : Files.readAllLines(ort.resolve(jvm).resolve("laufzeit.tsv"))) {
                    String[] feld = zeile.split("\t", -1);
                    laufzeit.put(feld[0], Long.parseLong(feld[1]));
                }
            }
            for (String klasse : eigene) {
                String datei = jvm + "/klasse-" + klasse + ".tsv";
                String warum = grund != null ? grund : defekt.contains(datei) ? datei + " beschädigt" : null;
                if (warum != null) {
                    ungueltig.put(klasse, warum);
                    continue;
                }
                Inhalt inhalt = inhalt(ort.resolve(datei), klasse);
                inhalt.vereinigen(alle);
                inhalt.benutzt.add(klasse.replace('.', '/'));
                benutzen(inhalt, init);
                inhalte.put(klasse, inhalt);
            }
        }
    }

    /** Liest einen Abschnitt; eine unbekannte Angabe beendet die Auswertung und nennt die Testklasse. */
    static Inhalt inhalt(Path datei, String klasse) throws IOException {
        Inhalt inhalt = new Inhalt();
        boolean init = datei.getFileName().toString().equals("init.tsv");
        for (String zeile : Files.readAllLines(datei)) {
            String[] feld = zeile.split("\t", -1);
            switch (feld[0]) {
                case "ergebnis" -> {
                    if (!ERGEBNISSE.contains(feld[1])) {
                        throw new Befund(klasse + ": unbekanntes Ergebnis " + feld[1] + " in " + datei.getFileName());
                    }
                    inhalt.ergebnis = feld[1];
                }
                case "m" -> inhalt.methoden.computeIfAbsent(feld[1], k -> new TreeSet<>()).add(feld[2]);
                // Dass init oder die Suche nach Testklassen eine Klasse lud oder fand, zählt für sich nicht.
                case "c" -> {
                    inhalt.geladen.add(feld[1]);
                    if (!init && !(feld.length > 2 && feld[2].equals("suche"))) {
                        inhalt.benutzt.add(feld[1]);
                    }
                }
                case "n" -> {
                    if (feld[2].equals("fehlt") || !init && !(feld.length > 3 && feld[3].equals("suche"))) {
                        inhalt.benutzt.add(feld[1]);
                    }
                }
                case "r" -> inhalt.ressourcen.add(feld[1]);
                case "d" -> inhalt.dateien.add(feld[1]);
                case "o" -> inhalt.aussen.computeIfAbsent(feld[1], n -> new TreeSet<>()).add(feld[2]);
                case "k" -> inhalt.kindFehlt |= !feld[2].equals("vollstaendig");
                default -> throw new Befund(klasse + ": unbekannte Angabe " + zeile);
            }
        }
        return inhalt;
    }

    /**
     * Ergänzt die benutzten Klassen und die Methoden aus {@code init}, bis nichts hinzukommt. Benutzt ist auch, was eine
     * gezählte Methode nennt, und zu jeder benutzten Klasse Oberklasse, Schnittstellen, innere und äußere Klassen und
     * die in Feldern, Signaturen und Annotationen genannten. Eine Methode aus {@code init} zählt mit ihrer Klasse.
     */
    private void benutzen(Inhalt inhalt, Map<String, Set<String>> init) {
        ArrayDeque<String> offen = new ArrayDeque<>(inhalt.benutzt);
        inhalt.benutzt.clear();
        inhalt.methoden.forEach((klasse, methoden) -> {
            offen.add(klasse);
            methoden.forEach(m -> offen.addAll(genannt(klasse, m)));
        });
        while (!offen.isEmpty()) {
            String klasse = offen.pop();
            if (!inhalt.benutzt.add(klasse)) {
                continue;
            }
            offen.addAll(stand.verweise.getOrDefault(klasse, Set.of()));
            for (String methode : init.getOrDefault(klasse, Set.of())) {
                inhalt.methoden.computeIfAbsent(klasse, k -> new TreeSet<>()).add(methode);
                offen.addAll(genannt(klasse, methode));
            }
        }
    }

    private Set<String> genannt(String klasse, String methode) {
        Stand.Methode rumpf = stand.methoden.getOrDefault(klasse, Map.of()).get(methode);
        return rumpf == null ? Set.of() : rumpf.verweise();
    }

    /** Vom Laden durch die JVM ist ein solcher Aufruf in {@code init} nicht zu unterscheiden. */
    private static void ladenPruefen(Inhalt init, Stand stand) {
        init.methoden.forEach((klasse, methoden) -> methoden.forEach(m -> {
            Stand.Methode rumpf = stand.methoden.getOrDefault(klasse, Map.of()).get(m);
            if (rumpf != null && rumpf.verweise().contains(Klassenbild.LADEN)) {
                throw new Befund(klasse.replace('/', '.') + "." + m + " ruft ClassLoader.loadClass in init;"
                    + " bestimmbar ist allein Class.forName");
            }
        }));
    }

    /**
     * Jede Zeile nennt ihre Einheit, das Verzeichnis eines Projekts. Die Zeile einer Einheit, deren Klassenverzeichnisse
     * im Klassenpfad stehen, nennt eine Klasse des Stands; jede Klasse, die der Stand kennt, hat die genannte Methode.
     */
    private static void einmaligPruefen(Path liste, Stand stand, Path wurzel) throws IOException {
        int nummer = 0;
        for (String zeile : Files.readAllLines(liste)) {
            nummer++;
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split("\t", -1);
            String stelle = liste.getFileName() + ":" + nummer + ": ";
            if (feld.length != 5) {
                throw new Befund(stelle + feld.length + " Felder, erwartet Klasse, Methode, Abschnitt, Einheit und Grund");
            }
            String einheit = feld[3];
            if (!Files.isRegularFile(wurzel.resolve(einheit).resolve("build.gradle.kts"))) {
                throw new Befund(stelle + "unbekannte Einheit " + einheit);
            }
            Map<String, Stand.Methode> methoden = stand.methoden.get(feld[0].replace('.', '/'));
            if (methoden == null && stand.klassenpfad.stream().anyMatch(e -> e.startsWith(einheit + "/build/classes/"))) {
                throw new Befund(stelle + einheit + " hat keine Klasse " + feld[0]);
            }
            if (methoden != null && methoden.keySet().stream()
                .noneMatch(m -> m.equals(feld[1]) || m.startsWith(feld[1] + "("))) {
                throw new Befund(stelle + feld[0] + " hat keine Methode " + feld[1]);
            }
        }
    }

    /**
     * Schließt die Ablage eines Laufs ab: prüft jeden Testprozess, bildet den Stand und schreibt den Kopf. Ein
     * Testprozess ohne {@code fertig} ist ein Abbruch, eine Zeile von {@code einmalig} ohne ihre Klasse oder Methode ein Fehler.
     */
    static void abschliessen(Path ort, Stand stand, Path wurzel, Path einmalig, String lauf, String commit, String arbeitsbaum,
        String ergebnis) throws IOException {
        einmaligPruefen(einmalig, stand, wurzel);
        List<Path> prozesse;
        try (Stream<Path> alle = Files.list(ort)) {
            prozesse = alle.filter(p -> p.getFileName().toString().startsWith("jvm-")).sorted().toList();
        }
        if (prozesse.isEmpty()) {
            throw new Befund("kein Testprozess hat aufgezeichnet");
        }
        Map<String, String> klassen = new TreeMap<>();
        for (Path prozess : prozesse) {
            String jvm = prozess.getFileName().toString();
            if (!Files.exists(prozess.resolve("fertig"))) {
                throw new Befund(jvm + " ist abgebrochen");
            }
            Set<String> fremd = new TreeSet<>();
            try (Stream<Path> alle = Files.list(prozess)) {
                for (Path datei : alle.sorted().toList()) {
                    String name = datei.getFileName().toString();
                    if (name.startsWith("kind-") || name.equals("fertig")) {
                        Files.delete(datei);
                    } else if (name.startsWith("klasse-")) {
                        String klasse = name.substring("klasse-".length(), name.length() - ".tsv".length());
                        String vorher = klassen.put(klasse, jvm);
                        if (vorher != null) {
                            throw new Befund(klasse + " lief in " + vorher + " und in " + jvm);
                        }
                    }
                    if (name.startsWith("klasse-") || name.equals("init.tsv") || name.equals("einmalig.tsv")) {
                        Inhalt inhalt = inhalt(datei, name);
                        fremd.addAll(inhalt.geladen);
                        if (name.equals("init.tsv")) {
                            ladenPruefen(inhalt, stand);
                        }
                    }
                }
            }
            fremd.removeAll(stand.aufbau.keySet());
            if (!fremd.isEmpty()) {
                Set<String> zeilen = new TreeSet<>(Files.readAllLines(prozess.resolve("gemeinsam.tsv")));
                fremd.forEach(k -> zeilen.add("fehler\t" + k + "\tsteht nicht im Klassenpfad der Projekte"));
                Text.schreiben(prozess.resolve("gemeinsam.tsv"), zeilen);
            }
        }
        if (klassen.isEmpty()) {
            throw new Befund("keine Testklasse ist gelaufen");
        }
        Text.schreiben(ort.resolve("stand.tsv"), stand.zeilen());
        List<String> kopf = new ArrayList<>(Arrays.asList("format\t" + FORMAT, "lauf\t" + lauf, "commit\t" + commit,
            "arbeitsbaum\t" + arbeitsbaum, "ergebnis\t" + ergebnis));
        klassen.forEach((klasse, jvm) -> kopf.add("klasse\t" + klasse + "\t" + jvm));
        kopf.add("summe\tstand.tsv\t" + Text.summe(Files.readAllBytes(ort.resolve("stand.tsv"))));
        for (Path prozess : prozesse) {
            try (Stream<Path> alle = Files.list(prozess)) {
                for (Path datei : alle.sorted().toList()) {
                    kopf.add("summe\t" + prozess.getFileName() + "/" + datei.getFileName() + "\t"
                        + Text.summe(Files.readAllBytes(datei)));
                }
            }
        }
        Text.schreiben(ort.resolve("kopf"), kopf);
    }
}
