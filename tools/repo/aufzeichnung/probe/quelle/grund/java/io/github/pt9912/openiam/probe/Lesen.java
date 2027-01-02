package io.github.pt9912.openiam.probe;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.logging.LogManager;
import java.util.stream.Stream;

/** Je Name ein Weg, auf dem eine Testklasse oder eine Bibliothek für sie Dateien, Programme oder Umgebung liest. */
final class Lesen {
    private Lesen() {
    }

    static void tun(String was) throws Exception {
        Path aussen = Path.of(System.getProperty("probe.aussen"));
        switch (was) {
            case "nichts" -> {
            }
            case "merker" -> fremd.Merker.wert();
            case "initialisierung" -> kotlin.gestellt.Merker.wert();
            case "rufer" -> fremd.Rufer.ausgabe();
            case "protokoll" -> {
                // Die Initialisierung des JDK liest seine eigene Datei, erst der Aufruf danach diese.
                LogManager protokoll = LogManager.getLogManager();
                System.setProperty("java.util.logging.config.file", aussen.resolve("protokoll").toString());
                protokoll.readConfiguration();
            }
            case "baum" -> baum(aussen.resolve("baum"));
            case "umfeld" -> fremd.Umfeld.lesen();
            case "gradle-umfeld" -> org.gradle.gestellt.Umfeld.lesen();
            case "junit-umfeld" -> org.junit.gestellt.Umfeld.lesen();
            case "gradle-lader" -> org.gradle.gestellt.Lader.laden("../.cache-gradle");
            case "heim" -> Files.readString(Path.of(System.getProperty("user.home"), "datei"));
            case "lader-archiv" -> lader(aussen.resolve("eigen.jar"), "fremd/text");
            case "lader-ordner" -> lader(aussen.resolve("ordner"), "text");
            case "lader-arbeitsbaum" -> lader(Path.of("dateien"), "strom");
            case "lader-klassenpfad" -> lader(Path.of(System.getProperty("probe.cache")), "fremd/text");
            case "adresse" -> URI.create("jar:" + aussen.resolve("eigen.jar").toUri() + "!/fremd/text").toURL().openStream()
                .close();
            case "schreiben" -> schreiben(aussen);
            case "schreiben-einmalig" -> einmal(aussen);
            case "schreiben-lesen" -> {
                schreiben(aussen);
                geteilt(aussen);
            }
            case "wege" -> {
                Wege.vorbereiten(aussen.resolve("neu"));
                if (Files.readString(aussen.resolve("merker")).strip().equals("eins")) {
                    Wege.eingreifen(aussen.resolve("neu"));
                }
            }
            case "wege-selbst" -> {
                tun("wege");
                tun("wege-nachsehen");
            }
            case "wege-nachsehen" -> Wege.nachsehen(aussen.resolve("neu"));
            case "fragen" -> Wege.fragen(aussen.resolve("fragen"));
            case "gehen", "suchen" -> Wege.gehen(aussen.resolve("fragen"), was.equals("suchen"));
            case "namen" -> {
                // Ordner und Datei heißen nach dem gelesenen Inhalt.
                Path ordner = Files.createDirectory(aussen.resolve("neu"));
                Path innen = Files.createDirectory(ordner.resolve(Files.readString(aussen.resolve("merker")).strip()));
                Files.createFile(innen.resolve("leer"));
                baum(ordner);
            }
            case "schreiben-kind" -> {
                schreiben(aussen);
                Kind.starten("geteilt", 0);
            }
            case "kind-schreibt" -> {
                Kind.starten("schreiben", 0);
                geteilt(aussen);
            }
            case "geteilt" -> geteilt(aussen);
            case "programm-schreibt" -> {
                Files.createDirectory(aussen.resolve("neu"));
                new ProcessBuilder("sh", "-c", "cp merker neu/$(cat merker)").directory(aussen.toFile()).start().waitFor();
                try (Stream<Path> alle = Files.list(aussen.resolve("neu"))) {
                    Files.readString(alle.findFirst().orElseThrow());
                }
                Files.readString(aussen.resolve("merker"));
            }
            case "programm-ersetzt" -> {
                Files.writeString(Gemeinsam.ziel(), "eigen");
                new ProcessBuilder("sh", "-c", "cp merker ziel.neu && mv ziel.neu ziel").directory(aussen.toFile()).start()
                    .waitFor();
                Files.readString(Gemeinsam.ziel());
                Files.readString(aussen.resolve("merker"));
            }
            case "vorher-lesen" -> {
                Files.readString(aussen.resolve("vorher"));
                Files.writeString(aussen.resolve("vorher"), "neu");
                Files.readString(aussen.resolve("vorher"));
                Files.readString(aussen.resolve("merker"));
            }
            case "vorher-anhaengen" -> {
                Files.writeString(aussen.resolve("vorher"), "neu", StandardOpenOption.APPEND);
                Files.readString(aussen.resolve("vorher"));
                Files.readString(aussen.resolve("merker"));
            }
            case "vorher-umbenennen" -> {
                Files.createDirectory(aussen.resolve("neu"));
                Files.move(aussen.resolve("vorher"), aussen.resolve("neu/datei"));
                Files.readString(aussen.resolve("neu/datei"));
                Files.readString(aussen.resolve("merker"));
            }
            case "ziel" -> Files.readString(Gemeinsam.ziel());
            case "ziel-faden" -> {
                Gemeinsam.LOS.countDown();
                Gemeinsam.DA.await();
                Files.readString(Gemeinsam.ziel());
            }
            case "ziel-pool" -> {
                String inhalt = Files.readString(aussen.resolve("merker"));
                Gemeinsam.da("").faden.submit(() -> Files.writeString(Gemeinsam.ziel(), inhalt)).get();
            }
            case "ziel-kind" -> Gemeinsam.da("kind").kindSchreibt(Files.readString(aussen.resolve("merker")).strip());
            case "kind-hinterlassen" -> {
                Gemeinsam.inhalt = Files.readString(aussen.resolve("merker")).strip();
                Gemeinsam.hinterlassen = Gemeinsam.kindStarten();
            }
            case "ziel-zurufen" -> {
                Gemeinsam.zurufen(Gemeinsam.hinterlassen, Gemeinsam.inhalt);
                Files.readString(Gemeinsam.ziel());
            }
            case "ziel-wahlfrei" -> {
                Gemeinsam.da("datei");
                try (RandomAccessFile datei = new RandomAccessFile(Gemeinsam.ziel().toFile(), "rw")) {
                    datei.write(Files.readAllBytes(aussen.resolve("merker")));
                }
            }
            case "ziel-eigener-faden" -> {
                String inhalt = Files.readString(aussen.resolve("merker"));
                new Thread(() -> spaeter(inhalt)).start();
            }
            case "vorher-gesperrt" -> {
                aussen.resolve("vorher").toFile().setReadOnly();
                try {
                    new FileOutputStream(aussen.resolve("vorher").toFile()).close();
                    throw new IllegalStateException("beschreibbar");
                } catch (FileNotFoundException e) {
                    Files.readString(aussen.resolve("vorher"));
                }
                Files.readString(aussen.resolve("merker"));
            }
            case "verweis" -> {
                Files.writeString(Gemeinsam.ziel(), "eigen");
                Files.delete(Gemeinsam.ziel());
                Files.createSymbolicLink(Gemeinsam.ziel(), aussen.resolve("merker"));
                Files.readString(Gemeinsam.ziel());
                Files.readString(aussen.resolve("merker"));
            }
            case "anmelden" -> anmelden(aussen);
            case "kind" -> Kind.starten("pfad", 0);
            case "kind-ohne-lesen" -> Kind.starten("nichts", 0);
            default -> throw new IllegalArgumentException(was);
        }
    }

    private static void spaeter(String inhalt) {
        try {
            Gemeinsam.LOS.await();
            Files.writeString(Gemeinsam.ziel(), inhalt);
            Gemeinsam.DA.countDown();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void schreiben(Path aussen) throws Exception {
        String inhalt = Files.readString(aussen.resolve("merker"));
        Files.writeString(Path.of("build/geteilt"), inhalt);
        Path ordner = Files.createDirectory(aussen.resolve("neu"));
        Path entwurf = Files.writeString(ordner.resolve("entwurf"), inhalt);
        Files.move(entwurf, ordner.resolve("datei"), StandardCopyOption.ATOMIC_MOVE);
    }

    static void geteilt(Path aussen) throws Exception {
        Files.readString(Path.of("build/geteilt"));
        Files.readString(aussen.resolve("neu/datei"));
        try (Stream<Path> alle = Files.list(aussen.resolve("neu"))) {
            alle.forEach(Path::getFileName);
        }
    }

    /** Steht in der Liste einmaliger Arbeit. */
    private static void einmal(Path aussen) throws Exception {
        schreiben(aussen);
    }

    /** Steht in der Liste einmaliger Arbeit. */
    private static void anmelden(Path aussen) throws Exception {
        new ProcessBuilder(aussen + "/docker", "login", "--password", "wort-4711", "rechner").start().waitFor();
    }

    private static void baum(Path ordner) throws Exception {
        try (Stream<Path> alle = Files.walk(ordner)) {
            alle.filter(Files::isRegularFile).forEach(Path::getFileName);
        }
    }

    private static void lader(Path ort, String name) throws Exception {
        try (URLClassLoader lader = new URLClassLoader(new URL[] {ort.toUri().toURL()}, null)) {
            lader.getResourceAsStream(name).close();
        }
    }
}
