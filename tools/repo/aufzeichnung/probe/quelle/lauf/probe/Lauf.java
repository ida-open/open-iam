package probe;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.Arrays;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** Fährt die genannten Testklassen in dieser Reihenfolge und nennt je Fall sein Ergebnis. */
public final class Lauf {
    private Lauf() {
    }

    public static void main(String[] klassen) {
        try {
            Class.forName(System.getProperty("probe.vorab", "java.lang.Object"));
        } catch (ClassNotFoundException e) {
            System.out.println("VORAB " + e.getMessage());
        }
        if (Boolean.getBoolean("probe.umfeld")) {
            System.getenv().forEach((name, wert) -> {
            });
        }
        Launcher launcher = LauncherFactory.create();
        boolean[] rot = new boolean[1];
        launcher.execute(LauncherDiscoveryRequestBuilder.request().selectors(Arrays.stream(klassen)
            .map(k -> selectClass("io.github.pt9912.openiam.probe." + k)).toList()).build(),
            new TestExecutionListener() {
                @Override
                public void executionFinished(TestIdentifier stelle, TestExecutionResult ergebnis) {
                    if (stelle.isTest() || ergebnis.getStatus() != TestExecutionResult.Status.SUCCESSFUL) {
                        System.out.println("FALL " + stelle.getUniqueId() + " " + ergebnis.getStatus()
                            + ergebnis.getThrowable().map(t -> " " + t).orElse(""));
                        rot[0] |= ergebnis.getStatus() != TestExecutionResult.Status.SUCCESSFUL;
                    }
                }
            });
        System.exit(rot[0] ? 1 : 0);
    }
}
