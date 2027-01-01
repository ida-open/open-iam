package org.gradle.gestellt;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Steht für Gradle, das im eigenen Faden Klassen aus seinem Cache lädt und dort eine Datei liest. */
public final class Lader {
    private Lader() {
    }

    public static void laden(String cache) throws InterruptedException {
        Thread faden = new Thread(() -> lesen(Path.of(cache)));
        faden.start();
        faden.join();
    }

    private static void lesen(Path cache) {
        try (URLClassLoader lader = new URLClassLoader(new URL[] {cache.resolve("arbeiter.jar").toUri().toURL()}, null)) {
            lader.loadClass("fremd.Leser");
            Files.readString(cache.resolve("daneben"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
