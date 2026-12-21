import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.tools.ToolProvider;

/** Die vollständige JVM-Form unterscheidet Empfänger, Deskriptor, Datenprojektion und Rückgabeverbrauch. */
final class ExpressionNeutralFixtures {
    private static final String DESCRIPTOR = "(LNeutralExpressionForms$Colour;LNeutralExpressionForms$Colour;"
            + "LNeutralExpressionForms$Formatter;LNeutralExpressionForms$Formatter;)Ljava/lang/String;";
    private static final String FORMAT = "invokeinterface #, 2 // InterfaceMethod "
            + "NeutralExpressionForms$Formatter.display:";
    private static final String BASE = """
            flags: (0x0008) ACC_STATIC
            0: aload_0
            1: invokevirtual # // Method NeutralExpressionForms$Colour.label:()Ljava/lang/String;
            4: astore 4
            6: aload_2
            7: aload 4
            9: %s(Ljava/lang/String;)Ljava/lang/String;
            14: areturn
            """.formatted(FORMAT);

    private ExpressionNeutralFixtures() { }

    static void run(Path fixtures, Path output) throws IOException, InterruptedException {
        Path source = fixtures.resolve("NeutralExpressionForms.java");
        Path classes = Files.createTempDirectory(output, "expression-neutral-");
        try {
            int status = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "--release", "21", "-proc:none", "-d", classes.toString(), source.toString());
            if (status != 0) throw new IOException("Neutrale Anzeigeformen kompilieren nicht");
            var compiled = JvmShapes.inspect(List.of(classes), List.of("NeutralExpressionForms"));
            checkForms(compiled.getFirst().members(), output);
        } finally {
            try (var files = Files.walk(classes)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void checkForms(List<JvmClassParser.Method> methods, Path output) throws IOException {
        var baseline = method(methods, "chosen");
        String accepted = ProcessProofFitness.digest(BASE);
        String key = "JVM-MEMBER " + baseline.identity();
        if (!ProcessProofFitness.compare(Map.of(key, accepted),
                Map.of(key, ProcessProofFitness.digest(baseline.shape()))).isEmpty()) {
            throw new IllegalStateException("Neutrale passende Anzeigeform fehlt");
        }
        List<Map.Entry<String, String>> cases = List.of(
                Map.entry("extraReceiver", BASE.replace("6: aload_2", "6: aload_3")),
                Map.entry("wideDescriptor",
                        BASE.replace(FORMAT + "(Ljava/lang/String;)", FORMAT + "(Ljava/lang/CharSequence;)")),
                Map.entry("otherColour", BASE.replace("0: aload_0", "0: aload_1")),
                Map.entry("unformatted", BASE.replace("14: areturn", "14: pop\n15: aload 4\n17: areturn")));
        var findings = new ArrayList<String>();
        var forms = new StringBuilder(baseline.identity()).append('\n').append(baseline.shape()).append('\n');
        for (var entry : cases) {
            var observation = method(methods, entry.getKey());
            if (!entry.getValue().equals(observation.shape())) {
                throw new IllegalStateException("Unerwartete neutrale Anzeigeform: " + observation.identity());
            }
            String symbol = "JVM-MEMBER " + observation.identity();
            List<String> actual = ProcessProofFitness.compare(Map.of(symbol, accepted),
                    Map.of(symbol, ProcessProofFitness.digest(observation.shape())));
            if (!actual.equals(List.of("FORM " + symbol))) {
                throw new IllegalStateException("Neutrale abweichende Anzeigeform: " + actual);
            }
            findings.addAll(actual);
            forms.append(observation.identity()).append('\n').append(observation.shape()).append('\n');
        }
        Files.write(output.resolve("expression-neutral-findings.txt"), findings);
        Files.writeString(output.resolve("expression-neutral-forms.txt"), forms);
    }

    private static JvmClassParser.Method method(List<JvmClassParser.Method> methods, String name) {
        List<JvmClassParser.Method> found = methods.stream()
                .filter(m -> m.name().equals(name) && m.descriptor().equals(DESCRIPTOR)).toList();
        if (found.size() != 1) throw new IllegalStateException("Neutrale Anzeigeform fehlt: " + name);
        return found.getFirst();
    }
}
