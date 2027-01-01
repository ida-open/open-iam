package io.github.pt9912.openiam.probe;

final class KotlinInit {
    static int wert;

    static {
        try {
            kotlin.gestellt.Lader.laden("io.github.pt9912.openiam.probe.Name".concat("Ziel"),
                KotlinInit.class.getClassLoader()).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private KotlinInit() {
    }
}
