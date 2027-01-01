package io.github.pt9912.openiam.probe;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Testumgebung, die einmal je JVM entsteht: ein Faden und eine weitere JVM, die auf Zuruf schreiben, und eine Datei. */
final class Gemeinsam {
    static final CountDownLatch LOS = new CountDownLatch(1);
    static final CountDownLatch DA = new CountDownLatch(1);
    /** Was die erste Testklasse der zweiten hinterlässt. */
    static Process hinterlassen;
    static String inhalt;
    private static Gemeinsam da;
    final ExecutorService faden = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });
    private final Process kind;

    /** Steht in der Liste einmaliger Arbeit. */
    private Gemeinsam(String art) throws Exception {
        faden.submit(() -> 1).get();
        if (art.equals("datei")) {
            Files.writeString(ziel(), "null");
        }
        kind = art.equals("kind") ? kindStarten() : null;
    }

    /** Eine weitere JVM, die den Inhalt schreibt, den ihr jemand später zuruft. */
    static Process kindStarten() throws IOException {
        return new ProcessBuilder(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"),
            "-Dprobe.aussen=" + System.getProperty("probe.aussen"), "-cp", System.getProperty("java.class.path"),
            "io.github.pt9912.openiam.probe.Kind", "zuruf")).start();
    }

    static Gemeinsam da(String art) throws Exception {
        if (da == null) {
            da = new Gemeinsam(art);
        }
        return da;
    }

    static Path ziel() {
        return Path.of(System.getProperty("probe.aussen"), "ziel");
    }

    void kindSchreibt(String inhalt) throws IOException, InterruptedException {
        zurufen(kind, inhalt);
    }

    static void zurufen(Process kind, String inhalt) throws IOException, InterruptedException {
        try (BufferedWriter ein = kind.outputWriter(); BufferedReader aus = kind.inputReader()) {
            ein.write(inhalt + "\n");
            ein.flush();
            aus.readLine();
        }
        kind.waitFor();
    }
}
