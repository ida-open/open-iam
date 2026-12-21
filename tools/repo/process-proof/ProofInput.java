import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Die vom Gradle-Main-Quellsatz gelieferten tatsächlichen Eingänge. */
record ProofInput(List<Path> sources, List<Module> modules, List<Path> classpath) {
    record Module(String name, List<Path> classes) { }

    static ProofInput read(Path input) throws IOException {
        List<Path> sources = new ArrayList<>();
        List<Path> classpath = new ArrayList<>();
        List<Module> modules = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String line : Files.readAllLines(input)) {
            String[] parts = line.split("\t", -1);
            switch (parts[0]) {
                case "source" -> sources.add(existing(parts[1]));
                case "classpath" -> classpath.add(existing(parts[1]));
                case "module" -> {
                    if (parts.length < 3 || !seen.add(parts[1])) throw new IOException("Ungültiger Moduleingang: " + line);
                    List<Path> directories = new ArrayList<>();
                    for (int i = 2; i < parts.length; i++) directories.add(existing(parts[i]));
                    modules.add(new Module(parts[1], List.copyOf(directories)));
                    classpath.addAll(directories);
                }
                default -> throw new IOException("Unbekannte Eingangsart: " + parts[0]);
            }
        }
        Set<String> expected = Set.of("blf-api", "blf-model", "blf-catalog", "blf-process", "blf-engine",
                "blf-persistence-postgresql", "referenzanwendung", "blf-rules", "blf-policy");
        if (!seen.equals(expected)) throw new IOException("Unvollständige Hauptmodulmenge: " + seen);
        Set<String> actualSources = new HashSet<>();
        List<Path> selected = new ArrayList<>();
        for (Path source : sources) {
            String name = source.getFileName().toString();
            if (Set.of("ProcessStateFacts.java", "CreateOnlyProcessSchema.java", "ProcessActivationInstallation.java").contains(name)) {
                if (!actualSources.add(name)) throw new IOException("Mehrdeutige Hauptquelle: " + source);
                selected.add(source);
            }
        }
        if (actualSources.size() != 3) throw new IOException("Autoritative Hauptquellen fehlen: " + actualSources);
        return new ProofInput(List.copyOf(selected), List.copyOf(modules), classpath.stream().distinct().toList());
    }

    private static Path existing(String text) throws IOException {
        Path path = Path.of(text).toAbsolutePath().normalize();
        if (!Files.exists(path)) throw new IOException("Prüfeingang fehlt: " + path);
        return path;
    }
}
