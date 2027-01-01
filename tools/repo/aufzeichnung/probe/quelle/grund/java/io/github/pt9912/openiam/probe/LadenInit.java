package io.github.pt9912.openiam.probe;

final class LadenInit {
    static int wert;

    static {
        try {
            LadenInit.class.getClassLoader().loadClass("io.github.pt9912.openiam.probe.NameZiel");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private LadenInit() {
    }
}
