package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Legt im Store der Wurzel etwas ab, das JUnit erst nach der letzten Testklasse schließt. */
@ExtendWith(DanachTest.Ablage.class)
class DanachTest {
    static class Ablage implements ParameterResolver {
        @Override
        public boolean supportsParameter(ParameterContext parameter, ExtensionContext kontext) {
            return true;
        }

        @Override
        public Object resolveParameter(ParameterContext parameter, ExtensionContext kontext) {
            AutoCloseable schluss = Werk::danach;
            kontext.getRoot().getStore(ExtensionContext.Namespace.GLOBAL).put("danach", schluss);
            return schluss;
        }
    }

    @Test
    void fall(AutoCloseable schluss) {
        Werk.eins();
    }
}
