package io.github.pt9912.openiam.probe;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Hauptklasse der weiteren JVM und ihr Start. */
final class Kind {
    private Kind() {
    }

    public static void main(String[] args) {
        if (args[0].equals("hart")) {
            hart();
            Runtime.getRuntime().halt(3);
        }
        regulaer();
    }

    private static void regulaer() {
    }

    private static void hart() {
    }

    static void starten(String art, int erwartet) throws IOException, InterruptedException {
        List<String> aufruf = List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp",
            System.getProperty("java.class.path"), "io.github.pt9912.openiam.probe.Kind", art);
        ProcessBuilder erbauer = new ProcessBuilder(aufruf).inheritIO();
        int ende = erbauer.start().waitFor();
        if (ende != erwartet || !erbauer.command().equals(aufruf)) {
            throw new IllegalStateException("Exit " + ende + ", Aufruf " + erbauer.command());
        }
    }
}
