package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.extension.Extension;
import org.junit.platform.commons.support.ReflectionSupport;

/** Ihr Konstruktor setzt fremden Zustand und lässt JUnit eine Klasse über den Namen laden. */
class VorbGebaut implements Extension {
    VorbGebaut() throws Exception {
        VorbZustand.gebaut = VorbRechnen.gebaut();
        VorbZustand.geholt = ReflectionSupport.tryToLoadClass("io.github.pt9912.openiam.probe.VorbGeholt").get();
    }
}
