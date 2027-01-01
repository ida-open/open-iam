package io.github.pt9912.openiam.probe;

final class Init {
    static final int[] WERT = bauen();

    private Init() {
    }

    private static int[] bauen() {
        return new int[] {InitHilfe.mittelbar()};
    }

    static int lesen() {
        return WERT[0];
    }
}
