package probe;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** Fährt Testklassen und schreibt je Klasse einen Bericht in der Form von Gradle: {@code <ordner> <klasse>...}. */
public final class Faelle {
    private static final Map<String, StringBuilder> BERICHTE = new TreeMap<>();
    private static boolean rot;

    private Faelle() {
    }

    public static void main(String[] args) throws Exception {
        LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request().selectors(
            Arrays.stream(args).skip(1).map(k -> selectClass(k)).toList()).build(), new TestExecutionListener() {
                @Override
                public void executionSkipped(TestIdentifier stelle, String grund) {
                    fall(stelle, "<skipped/>");
                }

                @Override
                public void executionFinished(TestIdentifier stelle, TestExecutionResult ergebnis) {
                    boolean gut = ergebnis.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                    rot |= !gut;
                    if (stelle.isTest() || !gut) {
                        fall(stelle, gut ? "" : "<failure/>");
                    }
                }
            });
        for (Map.Entry<String, StringBuilder> bericht : BERICHTE.entrySet()) {
            Files.writeString(Path.of(args[0], "TEST-" + bericht.getKey() + ".xml"),
                "<testsuite>" + bericht.getValue() + "</testsuite>");
        }
        System.exit(rot ? 1 : 0);
    }

    private static void fall(TestIdentifier stelle, String inhalt) {
        String klasse = stelle.getSource().map(q -> q instanceof MethodSource m ? m.getClassName()
            : q instanceof ClassSource c ? c.getClassName() : "?").orElse("?");
        BERICHTE.computeIfAbsent(klasse, k -> new StringBuilder()).append("<testcase classname=\"").append(klasse)
            .append("\" name=\"").append(stelle.getLegacyReportingName()).append("\" time=\"0.1\">").append(inhalt)
            .append("</testcase>");
    }
}
