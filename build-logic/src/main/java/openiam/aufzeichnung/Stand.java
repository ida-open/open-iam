package openiam.aufzeichnung;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Ein übersetzter Stand: je Projektklasse Aufbau, Verweise und Rümpfe, je Ressource Prüfsumme und Quelldatei, je
 * Tabelle des Schemas, je Dienst der Compose-Datei, je fremdem Archiv die Prüfsumme und je Datei des Build-Rahmens.
 * Als Text eine Zeile je Angabe in Byte-Ordnung; das Zeichen {@code ~} am Anfang eines Klassennamens steht für das
 * Paket der Projekte.
 */
final class Stand {
    private static final Pattern TABELLE = Pattern.compile("(?is)^\\s*(?:CREATE\\s+(?:UNLOGGED\\s+)?TABLE(?:\\s+IF\\s+NOT"
        + "\\s+EXISTS)?|ALTER\\s+TABLE(?:\\s+IF\\s+EXISTS)?(?:\\s+ONLY)?|DROP\\s+TABLE(?:\\s+IF\\s+EXISTS)?|TRUNCATE"
        + "(?:\\s+TABLE)?|INSERT\\s+INTO|UPDATE|DELETE\\s+FROM|COMMENT\\s+ON\\s+(?:TABLE|COLUMN)|CREATE\\s+(?:UNIQUE\\s+)?"
        + "INDEX\\b.*?\\bON(?:\\s+ONLY)?|(?:GRANT|REVOKE)\\b.*?\\bON(?:\\s+TABLE)?|CREATE\\s+(?:OR\\s+REPLACE\\s+)?"
        + "(?:CONSTRAINT\\s+)?TRIGGER\\b.*?\\bON)\\s+\"?([\\w]+(?:\"?\\.\"?[\\w]+)?)\"?");
    /** Eine Variable, die Docker Compose einsetzt; {@code $$} steht für ein Dollarzeichen. */
    private static final Pattern VARIABLE = Pattern.compile("(?<!\\$)\\$\\{?([A-Za-z_]\\w*)");
    /** Steht an der Stelle des Dienstes bei einer Variablen, die die Compose-Datei nennt. */
    static final String UMGEBUNG = "(Umgebung)";
    /** Dateien, deren Änderung allein über ihre Wirkung auf den Testprozess zählt; die Vorschau nennt sie als Ursache. */
    private static final List<String> RAHMEN = List.of("build-logic", "gradle", "settings.gradle.kts",
        "build.gradle.kts", "gradle.properties", "gradlew", "tools/repo/tool-pins.txt", "tools/repo/gradle.sh",
        "tools/repo/integration-test.sh");

    record Methode(String summe, Set<String> verweise) {
    }

    record Datei(String summe, String pfad) {
    }

    /** Ein fremdes Archiv: sein Inhalt und die Namen seiner Klassen, je als Prüfsumme. */
    record Archiv(String summe, String klassen) {
    }

    final Map<String, Set<String>> aufbau = new TreeMap<>();
    final Map<String, Set<String>> verweise = new TreeMap<>();
    final Map<String, Map<String, Methode>> methoden = new TreeMap<>();
    final Map<String, String> metadaten = new TreeMap<>();
    final Map<String, String> klassendateien = new TreeMap<>();
    final Map<String, Datei> ressourcen = new TreeMap<>();
    /** Ressource, dann Tabelle. */
    final Map<String, Map<String, String>> schema = new TreeMap<>();
    /** Dateiname, dann Archiv; ein weiteres Archiv desselben Namens trägt dahinter {@code #2} und so fort. */
    final Map<String, Archiv> bibliotheken = new TreeMap<>();
    final List<String> klassenpfad = new ArrayList<>();
    /** Datei, Dienst und Angabe, dann Wert. */
    final Map<String, String> dienste = new TreeMap<>();
    final Map<String, String> rahmen = new TreeMap<>();

    // --- Bilden -----------------------------------------------------------------------------------------------------

    /**
     * Der Stand unter {@code wurzel}: Verzeichnisse des Klassenpfads und Archive unter {@code build/} gehören den
     * Projekten, jedes andere Archiv ist fremd; von ihm zählen Inhalt, Klassennamen und jede Ressource. {@code compose}
     * ist die Compose-Datei der Einheit oder null, {@code schemata} sind erzeugte Schemas, die vor den Testprozessen
     * entstehen.
     */
    static Stand bilden(Path wurzel, List<Path> eintraege, Path compose, List<Path> schemata) throws IOException {
        return bilden(wurzel, eintraege, compose == null ? List.of() : List.of(compose), schemata);
    }

    /**
     * {@code umgebung} nennt, was die Dienste bestimmt: Compose-Dateien ({@code .yaml}) und Skripte, die sie starten;
     * ein Skript zählt mit seinem Inhalt. Die erste Compose-Datei gehört dem Projekt der Testklassen.
     */
    static Stand bilden(Path wurzel, List<Path> eintraege, List<Path> umgebung, List<Path> schemata) throws IOException {
        Stand stand = new Stand();
        Path verzeichnis = null;
        for (Path eintrag : eintraege) {
            boolean eigen = eintrag.startsWith(wurzel) && !eintrag.startsWith(wurzel.resolve(".cache-gradle"));
            if (Files.isDirectory(eintrag)) {
                stand.klassenpfad.add(relativ(wurzel, eintrag));
                stand.verzeichnis(wurzel, eintrag);
            } else if (Files.isRegularFile(eintrag) && eigen) {
                stand.klassenpfad.add(relativ(wurzel, eintrag));
                stand.archiv(eintrag, relativ(wurzel, eintrag), name -> quelle(wurzel, eintrag, name), false);
            } else if (Files.isRegularFile(eintrag)) {
                String name = eintrag.getFileName().toString();
                stand.klassenpfad.add(ohneVersion(name));
                String klassen = stand.archiv(eintrag, ohneVersion(name), teil -> name + "!/" + teil, true);
                String frei = name;
                for (int i = 2; stand.bibliotheken.containsKey(frei); i++) {
                    frei = name + " #" + i;
                }
                stand.bibliotheken.put(frei, new Archiv(Text.summe(Files.readAllBytes(eintrag)), klassen));
            }
        }
        for (Path datei : umgebung) {
            if (!datei.toString().endsWith(".yaml")) {
                stand.dienste.put(relativ(wurzel, datei) + "\t(Datei)\tInhalt", Text.summe(Files.readAllBytes(datei)));
                continue;
            }
            stand.compose(wurzel, datei);
            if (verzeichnis == null) {
                verzeichnis = datei.getParent().getParent().getParent();
            }
        }
        for (Path datei : schemata) {
            stand.schema("(erzeugt) " + datei.getFileName(), Files.readString(datei));
            stand.ressourcen.put("(erzeugt) " + datei.getFileName(),
                new Datei(Text.summe(Files.readAllBytes(datei)), relativ(wurzel, datei)));
        }
        List<Path> dateien = new ArrayList<>();
        for (String name : RAHMEN) {
            dateien.add(wurzel.resolve(name));
        }
        if (verzeichnis != null) {
            dateien.add(verzeichnis.resolve("build.gradle.kts"));
        }
        for (Path datei : dateien) {
            stand.dateien(datei, (name, pfad) -> {
                String relativ = relativ(wurzel, pfad);
                if (!("/" + relativ).contains("/build/") && !("/" + relativ).contains("/.")) {
                    stand.rahmen.put(relativ, summeVon(pfad));
                }
            });
        }
        return stand;
    }

    private static String relativ(Path wurzel, Path pfad) {
        return pfad.startsWith(wurzel) ? wurzel.relativize(pfad).toString().replace('\\', '/') : pfad.toString();
    }

    static String ohneVersion(String archiv) {
        return archiv.replaceFirst(" #\\d+$", "").replaceFirst("-\\d[^/]*\\.jar$", "");
    }

    private static String summeVon(Path datei) {
        try {
            return Text.summe(Files.readAllBytes(datei));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Jede Datei unter {@code pfad} mit ihrem Namen relativ zu ihm, oder {@code pfad} selbst. */
    private void dateien(Path pfad, BiConsumer<String, Path> ziel) throws IOException {
        if (!Files.exists(pfad)) {
            return;
        }
        try (Stream<Path> alle = Files.walk(pfad)) {
            alle.filter(Files::isRegularFile).sorted().forEach(d -> ziel.accept(relativ(pfad, d), d));
        }
    }

    private void verzeichnis(Path wurzel, Path eintrag) throws IOException {
        dateien(eintrag, (name, datei) -> {
            try {
                inhalt(name, Files.readAllBytes(datei), n -> quelle(wurzel, eintrag, n));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        // Ein Test kann ein Verzeichnis des Klassenpfads auflisten; sein Wert sind die Namen darin.
        try (Stream<Path> alle = Files.walk(eintrag)) {
            for (Path teil : alle.filter(Files::isDirectory).sorted().toList()) {
                try (Stream<Path> darin = Files.list(teil)) {
                    String namen = String.join("\n", darin.map(p -> p.getFileName().toString()).sorted().toList());
                    ressource(relativ(eintrag, teil) + "/", Text.summe(namen), relativ(wurzel, teil));
                }
            }
        }
    }

    /**
     * Die Einträge eines Archivs, seine Verzeichnisse und es selbst als Ressourcen; eine Klasse eines fremden zählt
     * allein mit ihrem Namen. Rückgabe ist die Prüfsumme der Klassennamen.
     */
    private String archiv(Path eintrag, String genannt, Quelle quelle, boolean fremd) throws IOException {
        Map<String, Set<String>> ordner = new TreeMap<>();
        Set<String> klassen = new TreeSet<>();
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(eintrag))) {
            for (ZipEntry teil = zip.getNextEntry(); teil != null; teil = zip.getNextEntry()) {
                String name = teil.getName();
                String rest = teil.isDirectory() ? name.substring(0, name.length() - 1) : name;
                for (int i = rest.lastIndexOf('/'); i >= 0; i = rest.lastIndexOf('/')) {
                    ordner.computeIfAbsent(rest.substring(0, i + 1), o -> new TreeSet<>()).add(rest.substring(i + 1));
                    rest = rest.substring(0, i);
                }
                if (teil.isDirectory()) {
                    ordner.computeIfAbsent(name, o -> new TreeSet<>());
                } else if (fremd && name.endsWith(".class")) {
                    klassen.add(name);
                } else {
                    inhalt(name, zip.readAllBytes(), quelle);
                }
            }
        }
        ordner.forEach((name, darin) -> ressource(name, Text.summe(String.join("\n", darin)), quelle.nennen(name)));
        // Kopplung: Unter diesem Namen verzeichnet die Sonde ein Archiv, das ein Test selbst öffnet.
        ressource("(Archiv) " + genannt, Text.summe(Files.readAllBytes(eintrag)), genannt);
        return Text.summe(String.join("\n", klassen));
    }

    private interface Quelle {
        String nennen(String name);
    }

    private void inhalt(String name, byte[] bytes, Quelle quelle) {
        if (name.endsWith(".class")) {
            if (!name.startsWith(Umbau.PROJEKT)) {
                ressource(name, Text.summe(bytes), quelle.nennen(name));
                return;
            }
            Klassenbild bild = Klassenbild.lesen(bytes);
            if (aufbau.putIfAbsent(bild.name, bild.aufbau) == null) {
                klassendateien.put(bild.name, Text.summe(bytes));
                verweise.put(bild.name, bild.verweise);
                metadaten.put(bild.name, bild.metadaten);
                Map<String, Methode> eigene = new TreeMap<>();
                bild.methoden.forEach((m, r) -> eigene.put(m, new Methode(r.summe(), r.verweise())));
                methoden.put(bild.name, eigene);
            }
            return;
        }
        String pfad = quelle.nennen(name);
        ressource(name, Text.summe(bytes), pfad);
        if (name.endsWith(".sql")) {
            schema(name, new String(bytes, StandardCharsets.UTF_8));
        }
    }

    /** Derselbe Name in mehreren Einträgen des Klassenpfads ergibt einen Wert aus allen, in ihrer Reihenfolge. */
    private void ressource(String name, String summe, String pfad) {
        ressourcen.merge(name, new Datei(summe, pfad),
            (a, b) -> new Datei(a.summe() + "," + b.summe(), a.pfad() + "," + b.pfad()));
    }

    /** Die Quelldatei einer Ressource, sonst ihr Ort im Klassenpfad. */
    private static String quelle(Path wurzel, Path eintrag, String name) {
        String ort = relativ(wurzel, eintrag);
        int build = ort.indexOf("/build/");
        String projekt = build < 0 ? "" : ort.substring(0, build);
        List<String> saetze = ort.contains("/build/resources/")
            ? List.of(ort.substring(ort.lastIndexOf('/') + 1)) : List.of("main", "testFixtures");
        for (String satz : saetze) {
            for (String art : List.of("resources", "fixtures")) {
                Path datei = wurzel.resolve(projekt).resolve("src").resolve(satz).resolve(art).resolve(name);
                if (build >= 0 && Files.isRegularFile(datei)) {
                    return relativ(wurzel, datei);
                }
            }
        }
        return ort + (Files.isDirectory(eintrag) ? "/" : "!/") + name;
    }

    /** Die Anweisungen je Tabelle, in ihrer Reihenfolge; Übriges steht unter seinem ersten Wort. */
    private void schema(String name, String sql) {
        Map<String, StringBuilder> tabellen = new TreeMap<>();
        StringBuilder folge = new StringBuilder();
        for (String anweisung : sql.replaceAll("(?m)^\\s*--.*$", "").split(";[ \\t]*(?:\\r?\\n|$)")) {
            String text = anweisung.strip();
            if (text.isEmpty()) {
                continue;
            }
            Matcher treffer = TABELLE.matcher(text);
            String tabelle = treffer.find() ? treffer.group(1).replace("\"", "")
                : "(" + text.split("\\s+")[0].toUpperCase(java.util.Locale.ROOT) + ")";
            tabellen.computeIfAbsent(tabelle, t -> new StringBuilder()).append(text).append(";\n");
            folge.append(tabelle).append('\n');
        }
        Map<String, String> summen = new TreeMap<>();
        tabellen.forEach((tabelle, text) -> summen.put(tabelle, Text.summe(text.toString())));
        summen.put("(Reihenfolge)", Text.summe(folge.toString()));
        schema.put(name, summen);
    }

    /**
     * Je Dienst das Image und die übrigen Angaben, die Abschnitte außerhalb der Dienste und jede Datei oder jedes
     * Verzeichnis, auf das ein Wert der Compose-Datei zeigt.
     */
    private void compose(Path wurzel, Path datei) throws IOException {
        String ort = relativ(wurzel, datei);
        Map<String, StringBuilder> teile = new TreeMap<>();
        String bereich = "";
        String dienst = "";
        for (String zeile : Files.readAllLines(datei)) {
            String ohne = zeile.replaceFirst("^\\s*#.*$", "").stripTrailing();
            if (ohne.isBlank()) {
                continue;
            }
            int ein = ohne.length() - ohne.stripLeading().length();
            if (ein == 0) {
                bereich = ohne.replaceFirst(":.*", "");
                dienst = "";
            } else if (ein == 2 && bereich.equals("services")) {
                dienst = ohne.strip().replaceFirst(":.*", "");
            }
            String stelle = bereich.equals("services") && !dienst.isEmpty() ? dienst : "(" + bereich + ")";
            if (ohne.strip().startsWith("image:")) {
                dienste.put(ort + "\t" + stelle + "\tImage", ohne.strip().substring("image:".length()).strip());
            } else {
                teile.computeIfAbsent(stelle, s -> new StringBuilder()).append(ohne).append('\n');
            }
            Matcher variable = VARIABLE.matcher(ohne);
            while (variable.find()) {
                dienste.put(ort + "\t" + UMGEBUNG + "\t" + variable.group(1), "genannt");
            }
            for (String wort : ohne.strip().split("[\\s:,\"']+")) {
                if (wort.isEmpty() || wort.startsWith("/")) {
                    continue;
                }
                Path ziel = datei.getParent().resolve(wort).normalize();
                if (!ziel.equals(datei.getParent()) && Files.exists(ziel) && ziel.startsWith(wurzel)) {
                    dateien(ziel, (name, pfad) -> dienste.put(relativ(wurzel, pfad) + "\t" + "(Datei)\tInhalt",
                        summeVon(pfad)));
                }
            }
        }
        // Docker Compose liest sie ungefragt; eine Prüfsumme nennt ihren Inhalt nicht.
        Path umgebung = datei.resolveSibling(".env");
        if (Files.isRegularFile(umgebung)) {
            dienste.put(relativ(wurzel, umgebung) + "\t(Datei)\tInhalt", summeVon(umgebung));
        }
        teile.forEach((stelle, text) -> dienste.put(ort + "\t" + stelle + "\tAngaben", Text.summe(text.toString())));
    }

    // --- Text -------------------------------------------------------------------------------------------------------

    private static String kurz(String klasse) {
        return klasse.startsWith(Umbau.PROJEKT) ? "~" + klasse.substring(Umbau.PROJEKT.length()) : klasse;
    }

    private static String lang(String klasse) {
        return klasse.startsWith("~") ? Umbau.PROJEKT + klasse.substring(1) : klasse;
    }

    List<String> zeilen() {
        Set<String> zeilen = new TreeSet<>();
        aufbau.forEach((k, angaben) -> angaben.forEach(a -> zeilen.add("a\t" + kurz(k) + "\t" + a)));
        verweise.forEach((k, ziele) -> ziele.forEach(z -> zeilen.add("v\t" + kurz(k) + "\t" + kurz(z))));
        methoden.forEach((k, alle) -> alle.forEach((m, r) -> zeilen.add("m\t" + kurz(k) + "\t" + m + "\t" + r.summe()
            + "\t" + String.join(" ", r.verweise().stream().map(Stand::kurz).toList()))));
        klassendateien.forEach((k, s) -> zeilen.add("c\t" + kurz(k) + "\t" + s + "\t" + metadaten.get(k)));
        ressourcen.forEach((n, d) -> zeilen.add("r\t" + n + "\t" + d.summe() + "\t" + d.pfad()));
        schema.forEach((n, t) -> t.forEach((tabelle, s) -> zeilen.add("s\t" + n + "\t" + tabelle + "\t" + s)));
        bibliotheken.forEach((n, s) -> zeilen.add("b\t" + n + "\t" + s.summe() + "\t" + s.klassen()));
        for (int i = 0; i < klassenpfad.size(); i++) {
            zeilen.add(String.format("p\t%04d\t%s", i, klassenpfad.get(i)));
        }
        dienste.forEach((n, w) -> zeilen.add("d\t" + n + "\t" + w));
        rahmen.forEach((n, s) -> zeilen.add("f\t" + n + "\t" + s));
        return List.copyOf(zeilen);
    }

    static Stand lesen(Path datei) throws IOException {
        return lesen(Files.readAllLines(datei), datei.toString());
    }

    /** Der Stand aus seinen Zeilen; {@code datei} nennt ihre Herkunft in einer Meldung. */
    static Stand lesen(List<String> zeilen, String datei) {
        Stand stand = new Stand();
        int nummer = 0;
        for (String zeile : zeilen) {
            nummer++;
            String[] feld = zeile.split("\t", -1);
            int soll = switch (feld[0]) {
                case "a", "v", "p", "f" -> 3;
                case "b", "c", "r", "s" -> 4;
                case "m", "d" -> 5;
                default -> throw new Befund(datei + ":" + nummer + ": unbekannte Angabe " + feld[0]);
            };
            if (feld.length != soll) {
                throw new Befund(datei + ":" + nummer + ": " + feld.length + " Felder, erwartet " + soll);
            }
            String eins = lang(feld[1]);
            switch (feld[0]) {
                case "a" -> stand.aufbau.computeIfAbsent(eins, k -> new TreeSet<>()).add(feld[2]);
                case "v" -> stand.verweise.computeIfAbsent(eins, k -> new TreeSet<>()).add(lang(feld[2]));
                case "m" -> {
                    Set<String> ziele = new TreeSet<>();
                    for (String ziel : feld[4].split(" ")) {
                        if (!ziel.isEmpty()) {
                            ziele.add(lang(ziel));
                        }
                    }
                    stand.methoden.computeIfAbsent(eins, k -> new TreeMap<>()).put(feld[2], new Methode(feld[3], ziele));
                }
                case "c" -> {
                    stand.klassendateien.put(eins, feld[2]);
                    stand.metadaten.put(eins, feld[3]);
                }
                case "r" -> stand.ressourcen.put(feld[1], new Datei(feld[2], feld[3]));
                case "s" -> stand.schema.computeIfAbsent(feld[1], k -> new TreeMap<>()).put(feld[2], feld[3]);
                case "b" -> stand.bibliotheken.put(feld[1], new Archiv(feld[2], feld[3]));
                case "p" -> stand.klassenpfad.add(feld[2]);
                case "d" -> stand.dienste.put(feld[1] + "\t" + feld[2] + "\t" + feld[3], feld[4]);
                default -> stand.rahmen.put(feld[1], feld[2]);
            }
        }
        return stand;
    }
}
