package probe;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import openiam.aufzeichnung.Vorgabe;

/**
 * Schreibt die Vorgabe wie der Build: {@code <ziel> <eintraege> <wurzel> <regeln> <jdk> <argument>...}. Die Variablen
 * {@code PROBE_OS_NAME}, {@code PROBE_OS_ARCH} und {@code PROBE_ETC} stellen einen anderen Rechner dar.
 */
public final class Vorgaben {
    private Vorgaben() {
    }

    public static void main(String[] a) throws Exception {
        for (String name : new String[] {"os.name", "os.arch"}) {
            String anders = System.getenv("PROBE_" + name.toUpperCase(java.util.Locale.ROOT).replace('.', '_'));
            if (anders != null) {
                System.setProperty(name, anders);
            }
        }
        Vorgabe.schreiben(Path.of(a[0]), Path.of(a[1]), Path.of(a[2]), Path.of(a[3]), Map.of("JDK", a[4]),
            Arrays.asList(a).subList(5, a.length), System.getenv(),
            Path.of(System.getenv().getOrDefault("PROBE_ETC", "/etc")));
    }
}
