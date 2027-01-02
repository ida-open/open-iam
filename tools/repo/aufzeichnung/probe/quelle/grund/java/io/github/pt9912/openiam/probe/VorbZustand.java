package io.github.pt9912.openiam.probe;

/** Zustand des Testprozesses; seine eigene Initialisierung rechnet nichts. */
final class VorbZustand {
    static int statisch;
    static int gebaut;
    static Class<?> geholt;

    private VorbZustand() {
    }
}
