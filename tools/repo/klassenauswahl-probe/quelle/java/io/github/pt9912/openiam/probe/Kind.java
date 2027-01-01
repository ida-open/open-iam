package io.github.pt9912.openiam.probe;

/** Hauptklasse einer weiteren JVM, die länger läuft als ihre Testklasse. */
final class Kind {
    private Kind() {
    }

    public static void main(String[] args) throws InterruptedException {
        Thread.sleep(5_000);
    }
}
