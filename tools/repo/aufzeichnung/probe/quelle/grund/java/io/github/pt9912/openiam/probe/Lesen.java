package io.github.pt9912.openiam.probe;

import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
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
            case "protokoll" -> LogManager.getLogManager().readConfiguration();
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
            case "kind" -> Kind.starten("pfad", 0);
            default -> throw new IllegalArgumentException(was);
        }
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
