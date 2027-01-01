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
    static final String FORMAT = "1";
    private static final Set<String> ERGEBNISSE = Set.of("PASS", "FAIL", "SKIP");

    /** Was in einem Abschnitt steht; {@code metadaten} ist wahr, wenn die JVM die Kotlin-Reflexion geladen hat. */
    static final class Inhalt {
        /** Klasse, dann Methode mit Deskriptor. */
        final Map<String, Set<String>> methoden = new TreeMap<>();
        final Set<String> geladen = new TreeSet<>();
        final Set<String> namen = new TreeSet<>();
        final Set<String> ressourcen = new TreeSet<>();
        final Set<String> dateien = new TreeSet<>();
        boolean kindFehlt;
        String ergebnis = "-";

        void vereinigen(Inhalt anderer) {
            anderer.methoden.forEach((k, m) -> methoden.computeIfAbsent(k, n -> new TreeSet<>()).addAll(m));
            geladen.addAll(anderer.geladen);
            namen.addAll(anderer.namen);
            ressourcen.addAll(anderer.ressourcen);
            dateien.addAll(anderer.dateien);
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
    /** Art, Gegenstand und Wert der gemeinsamen Eingänge aller Testprozesse. */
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
        Set<String> defekt = new HashSet<>();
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
            if (grund == null) {
                alle.vereinigen(inhalt(ort.resolve(jvm).resolve("init.tsv"), "init"));
                alle.vereinigen(inhalt(ort.resolve(jvm).resolve("einmalig.tsv"), "einmalig"));
                for (String zeile : Files.readAllLines(ort.resolve(jvm).resolve("gemeinsam.tsv"))) {
                    String[] feld = zeile.split("\t", -1);
                    if (feld[0].equals("metadaten")) {
                        metadaten |= feld[1].equals("ja");
                    } else if (feld[0].equals("fehler")) {
                        grund = feld[1] + ": " + feld[2];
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
                inhalte.put(klasse, inhalt);
            }
        }
    }

    /** Liest einen Abschnitt; eine unbekannte Angabe beendet die Auswertung und nennt die Testklasse. */
    static Inhalt inhalt(Path datei, String klasse) throws IOException {
        Inhalt inhalt = new Inhalt();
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
                // Was allein die Suche nach Testklassen fand, zählt nur bei Testklassen, die es benutzen: typen().
                case "c" -> {
                    if (feld.length < 3) {
                        inhalt.geladen.add(feld[1]);
                    }
                }
                case "n" -> {
                    if (feld.length < 4 || feld[2].equals("fehlt")) {
                        inhalt.namen.add(feld[1]);
                    }
                }
                case "r" -> inhalt.ressourcen.add(feld[1]);
                case "d" -> inhalt.dateien.add(feld[1]);
                case "k" -> inhalt.kindFehlt |= !feld[2].equals("vollstaendig");
                default -> throw new Befund(klasse + ": unbekannte Angabe " + zeile);
            }
        }
        return inhalt;
    }

    /**
     * Die Projektklassen, deren Aufbau für die Testklasse zählt: geladene, gesuchte, von einem ausgeführten Rumpf
     * genannte, und über Oberklassen, Schnittstellen, innere Klassen, Felder, Signaturen und Annotationen alle
     * weiteren.
     */
    Set<String> typen(String klasse) {
        Inhalt inhalt = inhalte.get(klasse);
        Set<String> typen = new HashSet<>();
        ArrayDeque<String> offen = new ArrayDeque<>(inhalt.geladen);
        offen.addAll(inhalt.namen);
        offen.add(klasse.replace('.', '/'));
        inhalt.methoden.forEach((k, methoden) -> {
            offen.add(k);
            Map<String, Stand.Methode> alle = stand.methoden.getOrDefault(k, Map.of());
            for (String methode : methoden) {
                Stand.Methode rumpf = alle.get(methode);
                if (rumpf != null) {
                    offen.addAll(rumpf.verweise());
                }
            }
        });
        while (!offen.isEmpty()) {
            String typ = offen.pop();
            if (typen.add(typ)) {
                offen.addAll(stand.verweise.getOrDefault(typ, Set.of()));
            }
        }
        return typen;
    }

    /** Eine Klasse, die der Stand nicht kennt, gehört zu einer anderen Einheit. */
    private static void einmaligPruefen(Path liste, Stand stand) throws IOException {
        int nummer = 0;
        for (String zeile : Files.readAllLines(liste)) {
            nummer++;
            String[] feld = zeile.split("\t", -1);
            if (zeile.isBlank() || zeile.startsWith("#") || feld.length < 2) {
                continue;
            }
            Map<String, Stand.Methode> methoden = stand.methoden.get(feld[0].replace('.', '/'));
            if (methoden != null && methoden.keySet().stream()
                .noneMatch(m -> m.equals(feld[1]) || m.startsWith(feld[1] + "("))) {
                throw new Befund(liste.getFileName() + ":" + nummer + ": " + feld[0] + " hat keine Methode " + feld[1]);
            }
        }
    }

    /**
     * Schließt die Ablage eines Laufs ab: prüft jeden Testprozess, bildet den Stand und schreibt den Kopf. Ein
     * Testprozess ohne {@code fertig} ist ein Abbruch, eine Zeile von {@code einmalig} ohne ihre Methode ein Fehler.
     */
    static void abschliessen(Path ort, Stand stand, Path einmalig, String lauf, String commit, String arbeitsbaum,
        String ergebnis) throws IOException {
        einmaligPruefen(einmalig, stand);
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
                        fremd.addAll(inhalt(datei, name).geladen);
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
