import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** Geschlossene Quell- und Hauptartefaktformen sowie technische Neutralbeispiele. */
public final class ProcessProofFitness {
    private ProcessProofFitness() { }

    public static void main(String[] args) {
        if (args.length != 4) {
            System.err.println("Aufruf: ProcessProofFitness <Eingabe> <Sollformverzeichnis> <Neutralbeispiele> <Bericht>");
            System.exit(2);
        }
        try {
            int exit = check(Path.of(args[0]), Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
            System.exit(exit);
        } catch (Exception failure) {
            System.err.println("process-proof: " + failure.getMessage());
            System.exit(2);
        }
    }

    private static int check(Path inputFile, Path expectedFile, Path fixtures, Path output) throws Exception {
        Files.createDirectories(output);
        Files.deleteIfExists(output.resolve("actual.tsv"));
        Files.deleteIfExists(output.resolve("findings.txt"));
        Files.deleteIfExists(output.resolve("neutral-findings.txt"));
        Files.deleteIfExists(output.resolve("neutral-forms.txt"));
        Files.deleteIfExists(output.resolve("expression-neutral-findings.txt"));
        Files.deleteIfExists(output.resolve("expression-neutral-forms.txt"));
        Files.deleteIfExists(output.resolve("authority-findings.txt"));
        Files.deleteIfExists(output.resolve("selection-findings.txt"));
        Files.deleteIfExists(output.resolve("selection-neutral-findings.txt"));
        Files.deleteIfExists(output.resolve("source-shapes.txt"));
        Files.deleteIfExists(output.resolve("jvm-bodies.txt"));
        ProofInput input = ProofInput.read(inputFile);
        Map<String, String> actual = new TreeMap<>(SourceShapes.read(input.sources(), input.classpath(), output.resolve("source-shapes.txt")));
        AuthorityRules rules = new AuthorityRules();
        List<JvmClassParser.ClassShape> types = new ArrayList<>();
        actual.putAll(JvmShapes.read(input, rules, types, output.resolve("jvm-bodies.txt")));
        Files.write(output.resolve("actual.tsv"), actual.entrySet().stream().map(e -> e.getKey() + "\t" + e.getValue()).toList());
        NeutralFixtures.run(fixtures, output);
        ExpressionNeutralFixtures.run(fixtures, output);
        SelectionNeutralFixtures.run(fixtures, output);
        int findings = report(output, types, rules.finish(), readExpected(expectedFile),
                actual, System.err);
        System.out.println("process-proof: " + actual.size() + " geprüfte Quell- und JVM-Formen; Befunde " + findings);
        return exit(findings);
    }

    static int exit(int findings) { return findings == 0 ? 0 : 1; }

    /** Der Bericht des Laufs mit den gebauten Listen. */
    static int report(Path output, List<JvmClassParser.ClassShape> types, List<String> boundary,
            Map<String, String> expected, Map<String, String> actual, PrintStream messages) throws IOException {
        return report(output, ProofSelection.built(), types, boundary, expected, actual, messages);
    }

    /** Schreibt und nennt die Befunde jeder Art nebeneinander und liefert ihre Zahl. */
    static int report(Path output, ProofSelection lists, List<JvmClassParser.ClassShape> types, List<String> boundary,
            Map<String, String> expected, Map<String, String> actual, PrintStream messages) throws IOException {
        List<String> selection = lists.unmatched(types);
        List<String> forms = compare(expected, actual);
        Files.write(output.resolve("selection-findings.txt"), selection);
        Files.write(output.resolve("authority-findings.txt"), boundary);
        Files.write(output.resolve("findings.txt"), forms);
        for (List<String> findings : List.of(selection, boundary, forms)) findings.forEach(messages::println);
        return selection.size() + boundary.size() + forms.size();
    }

    static List<String> compare(Map<String, String> expected, Map<String, String> actual) {
        List<String> findings = new ArrayList<>();
        TreeSet<String> keys = new TreeSet<>(expected.keySet());
        keys.addAll(actual.keySet());
        for (String key : keys) {
            if (!actual.containsKey(key)) findings.add("FEHLT " + key);
            else if (!expected.containsKey(key)) findings.add("ZUSATZ " + key);
            else if (!expected.get(key).equals(actual.get(key))) findings.add("FORM " + key);
        }
        return findings;
    }

    private static Map<String, String> readExpected(Path directory) throws IOException {
        Map<String, String> expected = readRows(directory.resolve("soll.tsv"));
        if (expected.isEmpty()) throw new IOException("Leere gemeinsame Sollform: " + directory);
        Path specific = directory.resolve("soll-jdk" + Runtime.version().feature() + ".tsv");
        for (var entry : readRows(specific).entrySet()) {
            if (expected.putIfAbsent(entry.getKey(), entry.getValue()) != null) {
                throw new IOException("Doppelte gemeinsame und JDK-spezifische Sollform: " + entry.getKey());
            }
        }
        return expected;
    }

    private static Map<String, String> readRows(Path expectedFile) throws IOException {
        Map<String, String> expected = new TreeMap<>();
        for (String line : Files.readAllLines(expectedFile)) {
            String[] parts = line.split("\t", -1);
            if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty() || expected.put(parts[0], parts[1]) != null) {
                throw new IOException("Ungültiger Sollformeintrag: " + line);
            }
        }
        return expected;
    }

    static String digest(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
