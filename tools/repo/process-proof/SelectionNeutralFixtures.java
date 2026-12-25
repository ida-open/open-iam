import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.tools.ToolProvider;

/** Auswahllisten ohne Treffer (PROCESS-STRUCTURE-06) an gebauten neutralen Klassen vor und nach Umbenennungen. */
final class SelectionNeutralFixtures {
    private static final String KIND = "PROCESS-STRUCTURE-06 ";
    private static final String PROCESS = KIND + "JvmProofPolicy ";
    private static final String CALL = KIND + "JvmProofPolicy-Aufruf ";
    private static final String EXPRESSION = KIND + "ExpressionProofPolicy ";

    private static final SelectionEntry STORE = outer("NeutralStore", "stow", "count");
    private static final SelectionEntry LEDGER = outer("NeutralLedger", "open", "close");
    private static final SelectionEntry PREFIX = SelectionEntry.part("NeutralStore$lift$", "");
    private static final SelectionEntry PART = SelectionEntry.part("NeutralStore$", "$rack$");
    private static final SelectionEntry FORMS = outer("NeutralStore", "weigh", "label");
    private static final SelectionEntry RELATION =
            SelectionEntry.named(SelectionEntry.Scope.RELATION, "NeutralStore", Set.of("count", "seal", "raise"));
    private static final SelectionEntry FAMILY = SelectionEntry.whole(SelectionEntry.Scope.FAMILY, "NeutralLedger");
    private static final SelectionEntry SCALE =
            SelectionEntry.named(SelectionEntry.Scope.CALL, "NeutralScale", Set.of("weigh", "discard"));
    private static final SelectionEntry GATE = SelectionEntry.whole(SelectionEntry.Scope.CALL, "NeutralGate");

    private SelectionNeutralFixtures() { }

    static void run(Path fixtures, Path output) throws IOException, InterruptedException {
        Path work = Files.createTempDirectory(output, "selection-neutral-");
        try {
            var before = compile(fixtures.resolve("NeutralSelection.java"), work.resolve("before"));
            var after = compile(fixtures.resolve("NeutralSelectionRenamed.java"), work.resolve("after"));
            List<String> observed = new ArrayList<>();
            entries(before, after, observed);
            lists(before, work, observed);
            reports(before, after, work, observed);
            Files.write(output.resolve("selection-neutral-findings.txt"), observed);
        } finally {
            try (var files = Files.walk(work)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void entries(
            List<JvmClassParser.ClassShape> before, List<JvmClassParser.ClassShape> after, List<String> observed) {
        var all = new ProofSelection(
                List.of(STORE, LEDGER, PREFIX, PART, FORMS), List.of(SCALE, GATE), List.of(RELATION, FAMILY));
        expect("Bestand", List.of(), all.unmatched(before), observed);
        expect("ein Name von mehreren", List.of(PROCESS + "NeutralStore.stow"), process(STORE).unmatched(after), observed);
        expect("fehlende Klasse", List.of(PROCESS + "NeutralLedger"), process(LEDGER).unmatched(after), observed);
        expect("Klassen nach Anfang und Teil",
                List.of(PROCESS + "NeutralStore$ mit $rack$", PROCESS + "NeutralStore$lift$"),
                process(PREFIX, PART).unmatched(after), observed);
        expect("Zusätze nach dem Namen", List.of(), process(FORMS).unmatched(after), observed);
        expect("Zugang und benannte Klasse", List.of(), expression(RELATION).unmatched(after), observed);
        expect("beobachteter Aufruf", List.of(CALL + "NeutralGate", CALL + "NeutralScale.discard"),
                new ProofSelection(List.of(), List.of(SCALE, GATE), List.of()).unmatched(after), observed);
    }

    /** Einträge allein in einer Liste; das Feld carry trägt den Namen, eine Methode carry fehlt. */
    private static void lists(
            List<JvmClassParser.ClassShape> types, Path output, List<String> observed) throws IOException {
        SelectionEntry missing = outer("NeutralCaller", "carry");
        expect("allein Prozessliste", List.of(PROCESS + "NeutralCaller.carry"),
                new ProofSelection(List.of(missing), List.of(), List.of(RELATION)).unmatched(types), observed);
        expect("allein Ausdrucksliste", List.of(EXPRESSION + "NeutralCaller.carry"),
                new ProofSelection(List.of(STORE), List.of(), List.of(missing)).unmatched(types), observed);
        ProcessProofFitness.report(output, types, List.of(), Map.of(), Map.of(), new PrintStream(new ByteArrayOutputStream()));
        List<String> foreign = Files.readAllLines(output.resolve("selection-findings.txt"));
        for (String sample : List.of(PROCESS + "blf/process/ProcessActivation", PROCESS + "blf/process/ProcessKernel",
                CALL + "blf/api/RecordStore", EXPRESSION + "blf/rules/RuleChecker", EXPRESSION + "blf/policy/ModelRule")) {
            if (!foreign.contains(sample)) throw new IllegalStateException("Neutrale Auswahl, gebaute Listen: " + sample);
        }
    }

    /** Der ganze Bericht eines Laufs, dessen Listen den Stand vor der Umbenennung nennen. */
    private static void reports(List<JvmClassParser.ClassShape> before, List<JvmClassParser.ClassShape> after,
            Path output, List<String> observed) throws IOException {
        List<String> missing = List.of(PROCESS + "NeutralStore.stow");
        List<String> forms = List.of("FEHLT JVM-MEMBER NeutralStore.stow:(I)I");
        report("Umbenennung mit alter Sollform", output, before, after, List.of(), missing, forms, observed);
        report("Umbenennung mit neuer Sollform", output, after, after, List.of(), missing, List.of(), observed);
        report("neben anderen Befunden", output, before, after, List.of("ANZAHL neutral: 0"), missing, forms, observed);
        report("Bestand", output, before, before, List.of(), List.of(), List.of(), observed);
    }

    private static void report(String title, Path output, List<JvmClassParser.ClassShape> expected,
            List<JvmClassParser.ClassShape> types, List<String> boundary, List<String> selection, List<String> forms,
            List<String> observed) throws IOException {
        var messages = new ByteArrayOutputStream();
        int count = ProcessProofFitness.report(output, process(STORE), types, boundary, held(expected), held(types),
                new PrintStream(messages, true, StandardCharsets.UTF_8));
        expect(title + ", Auswahl", selection, Files.readAllLines(output.resolve("selection-findings.txt")), observed);
        expect(title + ", Ort", boundary, Files.readAllLines(output.resolve("authority-findings.txt")), observed);
        expect(title + ", Sollform", forms, Files.readAllLines(output.resolve("findings.txt")), observed);
        List<String> all = Stream.of(selection, boundary, forms).flatMap(List::stream).toList();
        expect(title + ", Meldung", all, messages.toString(StandardCharsets.UTF_8).lines().toList(), new ArrayList<>());
        int exit = all.isEmpty() ? 0 : 1;
        if (count != all.size() || ProcessProofFitness.exit(count) != exit) {
            throw new IllegalStateException("Neutrale Auswahl " + title + ": Exit " + ProcessProofFitness.exit(count));
        }
    }

    /** Die von [STORE] ausgewählten Körper der Klassen als Formen. */
    private static Map<String, String> held(List<JvmClassParser.ClassShape> types) {
        Map<String, String> forms = new TreeMap<>();
        types.stream().flatMap(type -> type.members().stream()).filter(STORE::body)
                .forEach(member -> forms.put("JVM-MEMBER " + member.identity(), ProcessProofFitness.digest(member.shape())));
        return forms;
    }

    /** Baut die Quelle; aus dem Unterstrich in weigh_kilo wird der Bindestrich, den allein Kotlin-Bytecode trägt. */
    private static List<JvmClassParser.ClassShape> compile(Path source, Path classes) throws IOException, InterruptedException {
        Files.createDirectories(classes);
        int status = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "--release", "21", "-proc:none", "-d", classes.toString(), source.toString());
        if (status != 0) throw new IOException("Neutrale Lagerformen kompilieren nicht: " + source);
        Path store = classes.resolve("NeutralStore.class");
        String content = Files.readString(store, StandardCharsets.ISO_8859_1);
        Files.writeString(store, content.replace("weigh_kilo", "weigh-kilo"), StandardCharsets.ISO_8859_1);
        try (var files = Files.list(classes)) {
            List<String> names = files.map(file -> file.getFileName().toString().replaceFirst("\\.class$", "")).sorted().toList();
            return JvmShapes.inspect(List.of(classes), names);
        }
    }

    private static void expect(String title, List<String> expected, List<String> actual, List<String> observed) {
        if (!actual.equals(expected)) throw new IllegalStateException("Neutrale Auswahl " + title + ": " + actual);
        actual.forEach(finding -> observed.add(title + ": " + finding));
    }

    private static ProofSelection process(SelectionEntry... entries) {
        return new ProofSelection(List.of(entries), List.of(), List.of());
    }

    private static ProofSelection expression(SelectionEntry... entries) {
        return new ProofSelection(List.of(), List.of(), List.of(entries));
    }

    private static SelectionEntry outer(String owner, String... names) {
        return SelectionEntry.named(SelectionEntry.Scope.OUTER, owner, Set.of(names));
    }
}
