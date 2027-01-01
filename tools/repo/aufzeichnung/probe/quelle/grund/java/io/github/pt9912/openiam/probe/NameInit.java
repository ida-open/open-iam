package io.github.pt9912.openiam.probe;

final class NameInit {
    static int wert;

    static {
        try {
            Class.forName("io.github.pt9912.openiam.probe.Name".concat("Ziel")).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private NameInit() {
    }
}
