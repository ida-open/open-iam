import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.analysis.ICounter;
import org.jacoco.core.analysis.IMethodCoverage;
import org.jacoco.core.data.ExecutionData;
import org.jacoco.core.data.ExecutionDataStore;

/**
 * Zeilen je Quelldatei und Methode eines Moduls aus Messdateien nach SPEC-537 Anm. 8 Nr. 2.
 *
 * <p>Aufruf: {@code java -cp <klassenpfad aus build/stempel/abdeckung/werkzeug> KlassenAbdeckung.java
 * <klassenverzeichnis> <jdbc-ausnahmen> <messdatei>...}. Eine Probe gilt als ausgeführt, wenn eine Messdatei sie
 * ausgeführt nennt; ausgenommen ist je Eintrag der Ausnahmeliste die Klasse, deren JVM-Name Paketpfad und Dateistamm
 * ist, wie in der Auswertung des Gates. Eine Quellzeile zählt je Datei einmal und ist gedeckt, wenn eine Klasse der
 * Datei eine Anweisung auf ihr ausführte, wie im Bündel von JaCoCo. Ausgabe, durch Tabulator getrennt: je Quelldatei
 * {@code datei <Pfad> <Zeilen gedeckt> <Zeilen gesamt> <Zweige gedeckt> <Zweige gesamt> <ungedeckte Zeilen>} ohne
 * die ausgenommenen Klassen, je ausgenommener Klasse {@code ausgenommen <Klasse> <Zeilen gesamt> <Zweige gesamt>},
 * je Methode mit ungedeckter Zeile {@code methode <Klasse> <Methode> <ungedeckt> <Zweige gesamt> <ungedeckte
 * Zeilen>}, zuletzt {@code summe} mit den vier Zählern ohne die ausgenommenen Klassen.
 */
public final class KlassenAbdeckung {

    private KlassenAbdeckung() {
    }

    public static void main(String[] args) throws IOException {
        Set<String> ausgenommen = new HashSet<>();
        for (String zeile : Files.readAllLines(Path.of(args[1]), StandardCharsets.UTF_8)) {
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String quelle = zeile.split("\t")[1];
            String rest = quelle.substring(quelle.indexOf("/src/main/kotlin/") + "/src/main/kotlin/".length());
            ausgenommen.add(rest.substring(0, rest.lastIndexOf('.')));
        }
        ExecutionDataStore store = new ExecutionDataStore();
        for (int a = 2; a < args.length; a++) {
            List<String> zeilen = Files.readAllLines(Path.of(args[a]), StandardCharsets.UTF_8);
            for (int i = 3; i < zeilen.size(); i++) {
                String[] t = zeilen.get(i).split(" ");
                boolean[] p = new boolean[t[3].length()];
                for (int j = 0; j < p.length; j++) {
                    p[j] = t[3].charAt(j) == '1';
                }
                store.put(new ExecutionData(Long.parseUnsignedLong(t[1], 16), t[2], p));
            }
        }
        CoverageBuilder builder = new CoverageBuilder();
        new Analyzer(store, builder).analyzeAll(Path.of(args[0]).toFile());
        List<IClassCoverage> klassen = new ArrayList<>(builder.getClasses());
        klassen.sort(Comparator.comparing(IClassCoverage::getName));
        Map<String, Map<Integer, Boolean>> zeilenJeDatei = new TreeMap<>();
        Map<String, int[]> zweigeJeDatei = new TreeMap<>();
        for (IClassCoverage k : klassen) {
            if (ausgenommen.contains(k.getName())) {
                System.out.println(String.join("\t", "ausgenommen", k.getName(),
                    Integer.toString(k.getLineCounter().getTotalCount()),
                    Integer.toString(k.getBranchCounter().getTotalCount())));
                continue;
            }
            System.out.println(String.join("\t", "klasse", k.getName(), k.getSourceFileName(),
                Integer.toString(k.getLineCounter().getCoveredCount()), Integer.toString(k.getLineCounter().getTotalCount()),
                Integer.toString(k.getBranchCounter().getCoveredCount()),
                Integer.toString(k.getBranchCounter().getTotalCount())));
            String datei = k.getPackageName() + "/" + k.getSourceFileName();
            int[] zw = zweigeJeDatei.computeIfAbsent(datei, d -> new int[2]);
            zw[0] += k.getBranchCounter().getCoveredCount();
            zw[1] += k.getBranchCounter().getTotalCount();
            Map<Integer, Boolean> l = zeilenJeDatei.computeIfAbsent(datei, d -> new TreeMap<>());
            for (int n = k.getFirstLine(); n <= k.getLastLine() && k.getFirstLine() > 0; n++) {
                ICounter instr = k.getLine(n).getInstructionCounter();
                if (instr.getTotalCount() > 0) {
                    l.merge(n, instr.getCoveredCount() > 0, Boolean::logicalOr);
                }
            }
        }
        int[] summe = new int[4];
        for (var e : zeilenJeDatei.entrySet()) {
            TreeSet<Integer> offen = new TreeSet<>();
            int gedeckt = 0;
            for (var zeile : e.getValue().entrySet()) {
                if (zeile.getValue()) {
                    gedeckt++;
                } else {
                    offen.add(zeile.getKey());
                }
            }
            int[] zw = zweigeJeDatei.get(e.getKey());
            summe[0] += gedeckt;
            summe[1] += e.getValue().size();
            summe[2] += zw[0];
            summe[3] += zw[1];
            System.out.println(String.join("\t", "datei", e.getKey(), Integer.toString(gedeckt),
                Integer.toString(e.getValue().size()), Integer.toString(zw[0]), Integer.toString(zw[1]),
                liste(offen)));
        }
        for (IClassCoverage k : klassen) {
            if (ausgenommen.contains(k.getName())) {
                continue;
            }
            for (IMethodCoverage m : k.getMethods()) {
                if (m.getLineCounter().getMissedCount() == 0) {
                    continue;
                }
                TreeSet<Integer> offen = new TreeSet<>();
                for (int n = m.getFirstLine(); n <= m.getLastLine() && m.getFirstLine() > 0; n++) {
                    if (m.getLine(n).getStatus() == ICounter.NOT_COVERED) {
                        offen.add(n);
                    }
                }
                System.out.println(String.join("\t", "methode", k.getName(), m.getName(),
                    Integer.toString(m.getLineCounter().getMissedCount()),
                    Integer.toString(m.getBranchCounter().getTotalCount()), liste(offen)));
            }
        }
        System.out.println(String.join("\t", "summe", Integer.toString(summe[0]), Integer.toString(summe[1]),
            Integer.toString(summe[2]), Integer.toString(summe[3])));
    }

    private static String liste(TreeSet<Integer> zeilen) {
        if (zeilen.isEmpty()) {
            return "-";
        }
        StringBuilder b = new StringBuilder();
        for (int n : zeilen) {
            b.append(b.length() == 0 ? "" : ",").append(n);
        }
        return b.toString();
    }
}
