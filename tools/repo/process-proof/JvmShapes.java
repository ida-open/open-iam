import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/** Inventar der tatsächlichen Hauptklassen einschließlich verschachtelter Klassen und MethodHandles. */
final class JvmShapes {
    private JvmShapes() { }

    static Map<String, String> read(
            ProofInput input, AuthorityRules rules, List<JvmClassParser.ClassShape> types, Path details) throws IOException, InterruptedException {
        Map<String, String> result = new TreeMap<>();
        StringBuilder description = new StringBuilder();
        for (ProofInput.Module module : input.modules()) {
            List<String> names = names(module.classes());
            if (names.isEmpty()) throw new IOException("Keine Hauptklassen: " + module.name());
            Set<String> visited = new HashSet<>();
            for (int first = 0; first < names.size(); first += 32) {
                List<String> batch = names.subList(first, Math.min(names.size(), first + 32));
                for (JvmClassParser.ClassShape type : inspect(module.classes(), batch)) {
                    if (!visited.add(type.owner().replace('/', '.'))) throw new IOException("Klasse doppelt gelesen: " + type.owner());
                    types.add(type.outline());
                    addShape(module.name(), type, result, rules, description);
                }
            }
            if (!visited.equals(Set.copyOf(names))) throw new IOException("Unvollständiges JVM-Inventar: " + module.name());
        }
        Files.writeString(details, description);
        return result;
    }

    private static List<String> names(List<Path> directories) throws IOException {
        Set<String> result = new HashSet<>();
        for (Path directory : directories) {
            try (var files = Files.walk(directory)) {
                for (Path path : files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".class")).toList()) {
                    String name = directory.relativize(path).toString().replace(java.io.File.separatorChar, '.');
                    if (!result.add(name.substring(0, name.length() - 6))) throw new IOException("Klasse doppelt im Main: " + name);
                }
            }
        }
        return result.stream().sorted().toList();
    }

    static List<JvmClassParser.ClassShape> inspect(List<Path> directories, List<String> names) throws IOException, InterruptedException {
        Path output = Files.createTempFile("process-proof-javap-", ".txt");
        try {
            Path javap = Path.of(System.getProperty("java.home"), "bin", "javap");
            String cp = String.join(java.io.File.pathSeparator, directories.stream().map(Path::toString).toList());
            List<String> command = new ArrayList<>(List.of(javap.toString(), "-J-Xmx256m", "-v", "-p", "-c", "-s", "-classpath", cp));
            command.addAll(names);
            var process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile()).start();
            if (!process.waitFor(90, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IOException("JVM-Ausgabe überschreitet Laufzeitgrenze");
            }
            if (process.exitValue() != 0) throw new IOException("javap fehlgeschlagen: " + Files.readString(output));
            return JvmClassParser.parse(Files.readAllLines(output));
        } finally {
            Files.deleteIfExists(output);
        }
    }

    private static void addShape(String module, JvmClassParser.ClassShape type, Map<String, String> result, AuthorityRules rules, StringBuilder description) {
        rules.type(type);
        if (JvmProofPolicy.closed(type.owner()) || ExpressionProofPolicy.classShape(type.owner())) {
            result.put("JVM-CLASS " + type.owner(), ProcessProofFitness.digest(type.declaration()));
            description.append("CLASS ").append(type.owner()).append('\n').append(type.declaration()).append('\n');
        }
        for (JvmClassParser.Method member : type.members()) {
            if (JvmProofPolicy.body(member) || ExpressionProofPolicy.body(member)) {
                result.put("JVM-MEMBER " + member.identity(), ProcessProofFitness.digest(member.shape()));
                description.append("MEMBER ").append(member.identity()).append('\n').append(member.shape()).append('\n');
            }
            if (JvmProofPolicy.authorityField(member)) result.put("JVM-FIELD " + member.identity(), ProcessProofFitness.digest(member.shape()));
            for (String target : member.calls()) {
                rules.call(module, member, target);
                if (JvmProofPolicy.observedCall(module, target)) addCount(result, "JVM-CALL " + member.identity() + " -> " + target);
            }
        }
        for (String handle : type.bootstrap()) {
            String symbol = handle.substring(handle.indexOf(' ') + 1);
            rules.handle(module, type.owner(), symbol);
            if (JvmProofPolicy.observedCall(module, symbol) || JvmProofPolicy.closed(type.owner())) {
                addCount(result, "JVM-HANDLE " + type.owner() + " -> " + handle);
            }
        }
    }

    private static void addCount(Map<String, String> values, String key) {
        values.merge(key, "1", (old, one) -> Integer.toString(Integer.parseInt(old) + 1));
    }
}
