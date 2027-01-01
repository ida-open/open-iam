package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/**
 * Schreibt die Testklassen eines Testprozesses, wie JUnit sie findet, ohne einen Fall zu fahren. Aufruf auf dem
 * Klassenpfad der Tests: {@code <aus> <ordner mit Testklassen>...}. Exit 2, wenn die Suche scheitert.
 */
public final class Bestand {
    private Bestand() {
    }

    public static void main(String[] args) {
        try {
            Set<Path> ordner = Arrays.stream(args).skip(1).map(Path::of).collect(Collectors.toSet());
            TestPlan plan = LauncherFactory.create().discover(LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClasspathRoots(ordner)).build());
            Set<String> klassen = new TreeSet<>();
            for (TestIdentifier engine : plan.getRoots()) {
                for (TestIdentifier stelle : plan.getChildren(engine)) {
                    if (!(stelle.getSource().orElse(null) instanceof ClassSource quelle)) {
                        throw new IllegalStateException(stelle.getUniqueId() + " ist keine Testklasse");
                    }
                    klassen.add(quelle.getClassName());
                }
            }
            Text.schreiben(Path.of(args[0]), klassen);
        } catch (IOException | RuntimeException e) {
            System.err.println("Bestand: " + e);
            System.exit(2);
        }
    }
}
