package openiam.abdeckung;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IBundleCoverage;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.analysis.ICounter;
import org.jacoco.core.data.ExecutionData;
import org.jacoco.core.data.ExecutionDataReader;
import org.jacoco.core.data.ExecutionDataStore;

/**
 * Ausführungsdaten von JaCoCo in Textform und ihre Auswertung je Modul (ADR-0099).
 *
 * <p>Aufruf: {@code umwandeln <exec> <aus> [<testklassen>...]} und
 * {@code auswerten <module> <aus> <jdbc-ausnahmen> <wurzel> <messdatei>...}. Exit 0 nach geschriebener Ausgabe;
 * Exit 2 bei falschem Aufruf, unlesbarer Eingabe ausserhalb einer Messdatei oder einem Fehler von JaCoCo.
 *
 * <p>Kopplung: Der Test-Task {@code test} ruft {@link #umwandeln} unter {@code make test} (openiam.stempel), und
 * tools/repo/stempel.sh setzt die Kopfzeilen davor; tools/repo/coverage-check.sh ruft {@code auswerten} und liest
 * dessen Ausgabe. Den Aufbau der Messdatei beschreibt harness/sensors/stempel-check.md.
 */
public final class Abdeckung {

    private static final Pattern KLASSE = Pattern.compile("klasse ([0-9a-f]{16}) (\\S+) ([01]*1[01]*)");
    private static final Set<String> JDBC_MODULE = Set.of(
        "blf-archive-postgresql", "blf-persistence-postgresql", "referenzanwendung");
    private static final String JDBC_GRUND = "trägt der Durchstich";
    private static final Pattern JDBC_QUELLE = Pattern.compile(
        "((?:[\\w.-]+/)*([\\w.-]+))/src/main/(?:kotlin|java)/((?:[\\w$]+/)*[\\w$]+)\\.(?:kt|java)");
    private static final Comparator<ExecutionData> ORDNUNG = Comparator
        .comparing((ExecutionData d) -> d.getName().getBytes(StandardCharsets.UTF_8), Arrays::compareUnsigned)
        .thenComparing(ExecutionData::getId, Long::compareUnsigned);

    private Abdeckung() {
    }

    public static void main(String[] args) {
        try {
            if (args.length >= 2 && args[0].equals("umwandeln")) {
                List<Path> test = Arrays.stream(args, 3, args.length).map(Path::of).toList();
                umwandeln(Path.of(args[1]), Path.of(args[2]), test);
            } else if (args.length >= 6 && args[0].equals("auswerten")) {
                List<Path> dateien = Arrays.stream(args, 5, args.length).map(Path::of).toList();
                auswerten(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]), Path.of(args[4]), dateien);
            } else {
                System.err.println("Abdeckung: Aufruf umwandeln <exec> <aus> [<testklassen>...]"
                    + " | auswerten <module> <aus> <jdbc-ausnahmen> <wurzel> <messdatei>...");
                System.exit(2);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Abdeckung: " + e);
            System.exit(2);
        }
    }

    /**
     * Schreibt nach {@code aus} je Klasse mit mindestens einer ausgeführten Probe eine Zeile
     * {@code klasse <Kennung> <Name> <Proben>}, in Byte-Ordnung des Namens, dann der Kennung. Die Sitzungen fallen weg,
     * ebenso jede Klasse, die als Datei unter einem der Verzeichnisse {@code testKlassen} liegt.
     */
    public static void umwandeln(Path exec, Path aus, Collection<Path> testKlassen) throws IOException {
        ExecutionDataStore store = new ExecutionDataStore();
        try (InputStream in = new BufferedInputStream(Files.newInputStream(exec))) {
            ExecutionDataReader reader = new ExecutionDataReader(in);
            reader.setExecutionDataVisitor(store);
            reader.setSessionInfoVisitor(info -> { });
            reader.read();
        }
        Set<String> test = klassenNamen(testKlassen);
        List<ExecutionData> daten = new ArrayList<>(store.getContents());
        daten.removeIf(d -> !d.hasHits() || test.contains(d.getName()));
        daten.sort(ORDNUNG);
        Path neu = aus.resolveSibling(aus.getFileName() + ".neu");
        try (Writer w = Files.newBufferedWriter(neu, StandardCharsets.UTF_8)) {
            for (ExecutionData d : daten) {
                w.write(String.format("klasse %016x %s %s%n", d.getId(), d.getName(), proben(d.getProbes())));
            }
        }
        Files.move(neu, aus, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Liest {@code module} (Name, Projekt- und Klassenverzeichnisse je Zeile, Tabulatoren) und die Messdateien und
     * schreibt nach {@code aus} je Modul {@code modul <Name> <Zeilen gedeckt> <Zeilen gesamt> <Zweige gedeckt>
     * <Zweige gesamt>}, je JDBC-Ausnahme {@code jdbc-ausnahme} mit Modul, Quelle, Grund und denselben
     * vier Zählern und je Befund {@code befund <Text>}, alle Felder durch Tabulator getrennt. Befunde sind eine
     * unlesbare Messdatei, Messdaten mit der Kennung einer übersetzten Klasse gleichen Namens, die nicht deren Kennung
     * ist, unverträgliche Messdaten zweier Dateien und eine Klasse in zwei Modulen. Gezählt wird mit den Zählern des
     * Bündels je Modul; eine Probe gilt als ausgeführt, wenn eine Messdatei sie ausgeführt nennt.
     */
    public static void auswerten(Path module, Path aus, Path jdbc, Path wurzel, List<Path> messdateien)
        throws IOException {
        Map<String, JdbcAusnahme> jdbcAusnahmen = leseJdbcAusnahmen(jdbc, wurzel.toRealPath());
        List<String> befunde = new ArrayList<>();
        Map<Path, List<ExecutionData>> jeDatei = new LinkedHashMap<>();
        ExecutionDataStore store = new ExecutionDataStore();
        for (Path datei : messdateien) {
            List<ExecutionData> daten;
            try {
                daten = lesen(datei);
            } catch (Unlesbar e) {
                befunde.add("unlesbar\t" + datei + "\t" + e.getMessage());
                continue;
            }
            jeDatei.put(datei, daten);
            for (ExecutionData d : daten) {
                try {
                    store.put(new ExecutionData(d.getId(), d.getName(), d.getProbes().clone()));
                } catch (IllegalStateException e) {
                    befunde.add("unvertraeglich\t" + datei + "\t" + d.getName() + "\t" + e.getMessage());
                }
            }
        }
        Map<String, Long> kennungen = new HashMap<>();
        Map<String, String> modulDerKlasse = new HashMap<>();
        List<String> zeilen = new ArrayList<>();
        List<String> ausnahmen = new ArrayList<>();
        for (Map.Entry<String, Modul> modul : leseModule(module).entrySet()) {
            CoverageBuilder builder = new CoverageBuilder();
            Analyzer analyzer = new Analyzer(store, builder);
            for (Path verz : modul.getValue().klassen()) {
                if (Files.isDirectory(verz)) {
                    analyzer.analyzeAll(verz.toFile());
                }
            }
            CoverageBuilder zaehlung = new CoverageBuilder();
            for (IClassCoverage klasse : builder.getClasses()) {
                String vorher = modulDerKlasse.putIfAbsent(klasse.getName(), modul.getKey());
                if (vorher != null) {
                    befunde.add("doppelt\t" + klasse.getName() + "\t" + vorher + "\t" + modul.getKey());
                }
                kennungen.put(klasse.getName(), klasse.getId());
                JdbcAusnahme ausnahme = jdbcAusnahmen.get(klasse.getName());
                if (ausnahme == null || !zaehleJdbcAusnahme(
                    ausnahme, modul.getKey(), modul.getValue().projekt(), klasse, ausnahmen, befunde)) {
                    zaehlung.visitCoverage(klasse);
                }
            }
            IBundleCoverage buendel = zaehlung.getBundle(modul.getKey());
            ICounter z = buendel.getLineCounter();
            ICounter v = buendel.getBranchCounter();
            zeilen.add(String.join("\t", "modul", modul.getKey(), Integer.toString(z.getCoveredCount()),
                Integer.toString(z.getTotalCount()), Integer.toString(v.getCoveredCount()),
                Integer.toString(v.getTotalCount())));
        }
        jdbcAusnahmen.forEach((name, ausnahme) -> {
            if (!kennungen.containsKey(name)) {
                befunde.add("jdbc-klasse-fehlt\t" + ausnahme.modul() + "\t" + ausnahme.quelle());
            }
        });
        for (Map.Entry<Path, List<ExecutionData>> datei : jeDatei.entrySet()) {
            for (ExecutionData d : datei.getValue()) {
                Long kennung = kennungen.get(d.getName());
                if (kennung != null && kennung != d.getId()) {
                    befunde.add(String.format("fremde-kennung\t%s\t%s\t%016x\t%016x", datei.getKey(), d.getName(),
                        d.getId(), kennung));
                }
            }
        }
        Path neu = aus.resolveSibling(aus.getFileName() + ".neu");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(neu, StandardCharsets.UTF_8))) {
            zeilen.forEach(w::println);
            ausnahmen.stream().sorted().forEach(w::println);
            befunde.forEach(b -> w.println("befund\t" + b));
        }
        Files.move(neu, aus, StandardCopyOption.REPLACE_EXISTING);
    }

    private record JdbcAusnahme(String modul, Path projekt, String quelle) { }

    private static Map<String, JdbcAusnahme> leseJdbcAusnahmen(Path datei, Path wurzel) throws IOException {
        Map<String, JdbcAusnahme> ausnahmen = new LinkedHashMap<>();
        for (String zeile : Files.readAllLines(datei, StandardCharsets.UTF_8)) {
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] teile = zeile.split("\t", -1);
            if (teile.length != 3 || !JDBC_GRUND.equals(teile[2])) {
                throw new IOException("JDBC-Ausnahme: Modul, Quelldatei und Grund erwartet in " + datei);
            }
            String modul = teile[0];
            String quelle = teile[1];
            if (!JDBC_MODULE.contains(modul)) {
                throw new IOException("jdbc-modul-unzulaessig\t" + modul);
            }
            var pfad = JDBC_QUELLE.matcher(quelle);
            if (!pfad.matches() || !modul.equals(pfad.group(2)) || !Path.of(quelle).normalize().toString().equals(quelle)) {
                throw new IOException("jdbc-quellpfad-ungueltig\t" + modul + "\t" + quelle);
            }
            Path quelldatei = wurzel.resolve(quelle);
            if (!Files.isRegularFile(quelldatei) || !quelldatei.equals(quelldatei.toRealPath())) {
                throw new IOException("jdbc-quelldatei-ungueltig\t" + quelle);
            }
            JdbcAusnahme ausnahme = new JdbcAusnahme(modul, Path.of(pfad.group(1)), quelle);
            if (ausnahmen.putIfAbsent(pfad.group(3), ausnahme) != null) {
                throw new IOException("jdbc-klasse-doppelt\t" + quelle);
            }
        }
        return ausnahmen;
    }

    private static boolean zaehleJdbcAusnahme(JdbcAusnahme ausnahme, String modul, Path projekt,
                                             IClassCoverage klasse, List<String> ausnahmen, List<String> befunde) {
        String quelle = ausnahme.quelle();
        if (!ausnahme.modul().equals(modul)) {
            befunde.add("jdbc-modul-falsch\t" + ausnahme.modul() + "\t" + modul + "\t" + quelle);
            return false;
        }
        if (!ausnahme.projekt().equals(projekt)) {
            befunde.add("jdbc-projektpfad-falsch\t" + projekt + "\t" + quelle);
            return false;
        }
        if (!Path.of(quelle).getFileName().toString().equals(klasse.getSourceFileName())) {
            befunde.add("jdbc-quellname-falsch\t" + quelle);
            return false;
        }
        ICounter zweige = klasse.getBranchCounter();
        if (zweige.getTotalCount() != 0) {
            befunde.add("jdbc-klasse-hat-zweig\t" + quelle);
            return false;
        }
        ICounter zeilen = klasse.getLineCounter();
        ausnahmen.add(String.join("\t", "jdbc-ausnahme", modul, quelle, JDBC_GRUND,
            Integer.toString(zeilen.getCoveredCount()), Integer.toString(zeilen.getTotalCount()),
            Integer.toString(zweige.getCoveredCount()), Integer.toString(zweige.getTotalCount())));
        return true;
    }

    /** Die Klassen einer Messdatei; jede Zeile endet mit LF, die drei Kopfzeilen prüft hier allein ihre Form. */
    static List<ExecutionData> lesen(Path datei) throws IOException {
        if (!Files.isRegularFile(datei)) {
            throw new Unlesbar("keine Datei");
        }
        String text = Files.readString(datei, StandardCharsets.UTF_8);
        if (!text.endsWith("\n")) {
            throw new Unlesbar("letzte Zeile ohne LF");
        }
        List<String> zeilen = Arrays.asList(text.substring(0, text.length() - 1).split("\n", -1));
        if (zeilen.size() < 3 || !zeilen.get(0).equals("format 1") || !zeilen.get(1).startsWith("einheit ")
            || !zeilen.get(2).startsWith("hash ")) {
            throw new Unlesbar("Kopf ist nicht format 1, einheit, hash");
        }
        List<ExecutionData> daten = new ArrayList<>();
        for (int i = 3; i < zeilen.size(); i++) {
            var m = KLASSE.matcher(zeilen.get(i));
            if (!m.matches()) {
                throw new Unlesbar("Zeile " + (i + 1) + " ist keine Klasse mit ausgeführter Probe");
            }
            ExecutionData d = new ExecutionData(Long.parseUnsignedLong(m.group(1), 16), m.group(2),
                probenLesen(m.group(3)));
            if (!daten.isEmpty() && ORDNUNG.compare(daten.get(daten.size() - 1), d) >= 0) {
                throw new Unlesbar("Zeile " + (i + 1) + " steht nicht in Byte-Ordnung nach der vorigen");
            }
            daten.add(d);
        }
        return daten;
    }

    private record Modul(Path projekt, List<Path> klassen) { }

    private static Map<String, Modul> leseModule(Path module) throws IOException {
        Map<String, Modul> ergebnis = new LinkedHashMap<>();
        for (String zeile : Files.readAllLines(module, StandardCharsets.UTF_8)) {
            String[] teile = zeile.split("\t", -1);
            if (teile.length < 2 || teile[0].isEmpty() || teile[1].isEmpty() || ergebnis.containsKey(teile[0])) {
                throw new IOException("Liste der Module: leeres Feld oder doppelter Name in '" + zeile + "'");
            }
            List<Path> klassen = Arrays.stream(teile, 2, teile.length).map(Path::of).toList();
            ergebnis.put(teile[0], new Modul(Path.of(teile[1]), klassen));
        }
        return ergebnis;
    }

    private static Set<String> klassenNamen(Collection<Path> verzeichnisse) throws IOException {
        Set<String> namen = new HashSet<>();
        for (Path verz : verzeichnisse) {
            if (!Files.isDirectory(verz)) {
                continue;
            }
            try (Stream<Path> pfade = Files.walk(verz)) {
                for (Path p : (Iterable<Path>) pfade::iterator) {
                    String rel = verz.relativize(p).toString().replace('\\', '/');
                    if (Files.isRegularFile(p) && rel.endsWith(".class")) {
                        namen.add(rel.substring(0, rel.length() - ".class".length()));
                    }
                }
            }
        }
        return namen;
    }

    private static String proben(boolean[] proben) {
        char[] zeichen = new char[proben.length];
        for (int i = 0; i < proben.length; i++) {
            zeichen[i] = proben[i] ? '1' : '0';
        }
        return new String(zeichen);
    }

    private static boolean[] probenLesen(String text) {
        boolean[] proben = new boolean[text.length()];
        for (int i = 0; i < proben.length; i++) {
            proben[i] = text.charAt(i) == '1';
        }
        return proben;
    }

    /** Eine nach SPEC-537 Anm. 8 Nr. 2 ungültige Messdatei. */
    static final class Unlesbar extends IOException {
        Unlesbar(String grund) {
            super(grund);
        }
    }
}
