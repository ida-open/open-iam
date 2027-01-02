package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.extension.Extension;

/** JUnit erzeugt sie vor dem Beginn der Testklasse; ihre Initialisierung setzt fremden Zustand. */
class VorbStatik implements Extension {
    static {
        VorbZustand.statisch = VorbRechnen.statisch();
    }
}
