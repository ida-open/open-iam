package io.github.pt9912.openiam.probe;

import java.net.URL;
import java.net.URLClassLoader;

final class UrlLadenInit {
    static int wert;

    static {
        try (URLClassLoader lader = new URLClassLoader(new URL[0], UrlLadenInit.class.getClassLoader())) {
            lader.loadClass("io.github.pt9912.openiam.probe.NameZiel");
        } catch (java.io.IOException | ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private UrlLadenInit() {
    }
}
