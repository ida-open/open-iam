package io.github.pt9912.openiam.probe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Hauptklasse der weiteren JVM und ihr Start. */
final class Kind {
    private Kind() {
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("hart")) {
            hart();
            Runtime.getRuntime().halt(3);
        }
        if (args[0].equals("gross")) {
            Gross.rechnen();
        }
        if (args[0].equals("ueberlauf")) {
            String lang = "x".repeat(1 << 20);
            for (int i = 0; i < 70; i++) {
                Kind.class.getResource("/" + i + lang);
            }
        }
        if (args[0].equals("umfeld")) {
            umfeld();
        }
        if (args[0].equals("wechsel")) {
            System.getenv("PROBE_JDBC");
        }
        if (args[0].equals("schreiben")) {
            Lesen.schreiben(Path.of(System.getProperty("probe.aussen")));
        }
        if (args[0].equals("geteilt")) {
            Lesen.geteilt(Path.of(System.getProperty("probe.aussen")));
        }
        if (args[0].equals("zuruf")) {
            Files.writeString(Gemeinsam.ziel(), new BufferedReader(new InputStreamReader(System.in)).readLine());
            System.out.println("da");
        }
        if (args[0].equals("pfad")) {
            Kind.class.getResourceAsStream("/fremd/text").close();
        }
        regulaer();
    }

    private static void regulaer() {
    }

    private static void hart() {
    }

    private static void umfeld() throws Exception {
        System.getenv("PROBE_KIND");
        System.getenv("PROBE_ANDERS");
        Path aussen = Path.of(System.getProperty("probe.aussen"));
        fremd.Leser.lesen(aussen.resolve("datei").toString());
        new ProcessBuilder(aussen.resolve("docker").toString(), "kind", "" + System.getenv("PGPASSWORD")).start().waitFor();
    }

    static void starten(String art, int erwartet) throws IOException, InterruptedException {
        List<String> aufruf = List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"),
            "-Dprobe.aussen=" + System.getProperty("probe.aussen"), "-cp", System.getProperty("probe.kindpfad", System.getProperty("java.class.path")),
            "io.github.pt9912.openiam.probe.Kind", art);
        ProcessBuilder erbauer = new ProcessBuilder(aufruf).inheritIO();
        erbauer.environment().put("PROBE_ANDERS", "anders");
        erbauer.environment().put("PROBE_JDBC", "jdbc:x://127.0.0.1:" + ProcessHandle.current().pid() + "/"
            + System.getProperty("probe.projekt") + "_db");
        int ende = erbauer.start().waitFor();
        if (ende != erwartet || !erbauer.command().equals(aufruf)) {
            throw new IllegalStateException("Exit " + ende + ", Aufruf " + erbauer.command());
        }
    }
}
