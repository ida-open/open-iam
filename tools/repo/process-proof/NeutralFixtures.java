import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.tools.ToolProvider;

/** Dieselben Quell-/JVM-Prüfformen an kleinen eigenständigen technischen Beispielen. */
final class NeutralFixtures {
    private NeutralFixtures() { }

    static void run(Path fixtures, Path output) throws IOException, InterruptedException {
        Path source = fixtures.resolve("NeutralProof.java");
        Path classes = Files.createTempDirectory(output, "neutral-classes-");
        try {
            int status = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "--release", "21", "-proc:none", "-d", classes.toString(), source.toString());
            if (status != 0) throw new IOException("Neutrale Quellprobe kompiliert nicht");
            Map<String, String> shapes = SourceShapes.read(List.of(source), List.of(classes));
            String base = shape(shapes, "NeutralProof.Bound.covered(");
            String changed = shape(shapes, "NeutralProof.Altered.covered(");
            List<String> findings = new java.util.ArrayList<>();
            prove("SOURCE-RELATION NeutralProof.covered", base, changed, findings);
            List<JvmClassParser.ClassShape> compiled = JvmShapes.inspect(List.of(classes), List.of(
                    "NeutralProof$Bound", "NeutralProof$Altered", "NeutralProof$OtherFactory", "NeutralProof$Pair",
                    "NeutralProof$Colour", "NeutralProof$MutableColour"));
            var good = method(compiled, "NeutralProof$Bound", "publish");
            var bad = method(compiled, "NeutralProof$Altered", "publish");
            requireCall(good, "NeutralProof$Palette.record:(LNeutralProof$Colour;)V");
            requireCall(bad, "NeutralProof$Labels.record:(Ljava/lang/String;)V");
            prove("JVM-CONTEXT NeutralProof.publish", good.descriptor(), bad.descriptor(), findings);
            prove("JVM-WRITER NeutralProof.publish", String.join("\n", good.calls()), String.join("\n", bad.calls()), findings);
            directBoundary(good, method(compiled, "NeutralProof$Altered", "another"), findings);
            var one = method(compiled, "NeutralProof$Bound", "install");
            var two = method(compiled, "NeutralProof$Altered", "install");
            prove("JVM-INVOCATION NeutralProof.install", Integer.toString(one.calls().size()), Integer.toString(two.calls().size()), findings);
            var declaredFactory = method(compiled, "NeutralProof$Pair", "pair");
            requireCall(declaredFactory, "NeutralProof$Pair.\"<init>\":(LNeutralProof$Colour;LNeutralProof$Palette;)V");
            var factory = method(compiled, "NeutralProof$OtherFactory", "pair");
            requireCall(factory, "NeutralProof$Pair.\"<init>\":(LNeutralProof$Colour;LNeutralProof$Palette;)V");
            prove("JVM-FACTORY NeutralProof.Pair", declaredFactory.owner(), factory.owner(), findings);
            var immutable = method(compiled, "NeutralProof$Colour", "name", false);
            var mutable = method(compiled, "NeutralProof$MutableColour", "name", false);
            prove("JVM-FIELD NeutralProof.name", immutable.shape(), mutable.shape(), findings);
            Files.write(output.resolve("neutral-findings.txt"), findings);
        } finally {
            try (var files = Files.walk(classes)) {
                for (Path file : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void directBoundary(
            JvmClassParser.Method good, JvmClassParser.Method other, List<String> findings) {
        var edge = new AuthorityRules.Edge("NeutralProof$Bound", "publish", "NeutralProof$Palette", "record", 1);
        var correct = new AuthorityRules(List.of(edge), Set.of());
        for (String call : good.calls()) correct.call("fixture", good, call);
        if (!correct.finish().isEmpty()) throw new IllegalStateException("Neutrale gebundene Senke");
        var misplaced = new AuthorityRules(List.of(edge), Set.of());
        for (String call : other.calls()) misplaced.call("fixture", other, call);
        List<String> expected = List.of("ANZAHL " + edge + ": 0",
                "WIRKUNGSORT " + other.identity() + " -> NeutralProof$Palette.record:(LNeutralProof$Colour;)V");
        List<String> actual = misplaced.finish();
        if (!actual.equals(expected)) throw new IllegalStateException("Neutrale fremde Senke: " + actual);
        findings.addAll(actual);
    }

    private static String shape(Map<String, String> sourceShapes, String prefix) {
        List<String> found = sourceShapes.entrySet().stream().filter(e -> e.getKey().startsWith("SOURCE-METHOD " + prefix))
                .map(Map.Entry::getValue).toList();
        if (found.size() != 1) throw new IllegalStateException("Neutrale Methodenform fehlt: " + prefix);
        return found.getFirst();
    }

    private static JvmClassParser.Method method(List<JvmClassParser.ClassShape> classes, String owner, String name) {
        return method(classes, owner, name, true);
    }

    private static JvmClassParser.Method method(List<JvmClassParser.ClassShape> classes, String owner, String name, boolean method) {
        List<JvmClassParser.Method> found = classes.stream().filter(c -> c.owner().equals(owner))
                .flatMap(c -> c.members().stream()).filter(m -> m.name().equals(name) && m.descriptor().startsWith("(") == method).toList();
        if (found.size() != 1) throw new IllegalStateException("Neutrales JVM-Symbol fehlt: " + owner + "." + name);
        return found.getFirst();
    }

    private static void requireCall(JvmClassParser.Method method, String target) {
        if (!method.calls().contains(target)) throw new IllegalStateException("Neutrales Ziel fehlt: " + target);
    }

    private static void prove(String key, String good, String altered, List<String> findings) {
        if (!ProcessProofFitness.compare(Map.of(key, good), Map.of(key, good)).isEmpty()) {
            throw new IllegalStateException("Neutrale zulässige Form: " + key);
        }
        List<String> expected = List.of("FORM " + key);
        List<String> actual = ProcessProofFitness.compare(Map.of(key, good), Map.of(key, altered));
        if (!actual.equals(expected)) throw new IllegalStateException("Neutrale Abweichung " + key + ": " + actual);
        findings.addAll(actual);
    }
}
