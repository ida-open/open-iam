package io.github.pt9912.openiam.probe;

final class KindInit {
    static int wert;

    static {
        try {
            Kind.starten("regulaer", 0);
        } catch (java.io.IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private KindInit() {
    }
}
