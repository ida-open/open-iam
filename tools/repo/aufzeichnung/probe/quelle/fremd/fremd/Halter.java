package fremd;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.ReflectionSupport;

/**
 * Steht für eine fremde Erweiterung, die eine Klasse des Projekts einmal über JUnit lädt und für den ganzen Testprozess
 * behält. {@code probe.halter} nennt, ob ihr Konstruktor oder {@code beforeAll} lädt.
 */
public final class Halter implements BeforeAllCallback {
    private static Class<?> gemerkt;

    public Halter() {
        laden("konstruktor");
    }

    @Override
    public void beforeAll(ExtensionContext kontext) {
        laden("beforeAll");
    }

    public static int felder() {
        return gemerkt.getDeclaredFields().length;
    }

    private static void laden(String wo) {
        if (gemerkt == null && wo.equals(System.getProperty("probe.halter"))) {
            gemerkt = ReflectionSupport.tryToLoadClass("io.github.pt9912.openiam.probe.GegBib")
                .getOrThrow(IllegalStateException::new);
        }
    }
}
