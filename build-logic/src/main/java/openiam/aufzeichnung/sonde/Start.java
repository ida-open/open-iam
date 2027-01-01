package openiam.aufzeichnung.sonde;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.jar.JarFile;

/**
 * Einstieg des Agenten. Das Argument nennt die Konfiguration (Properties): {@code kern} (Archiv mit {@link Sonde}, für
 * den obersten Klassenlader), {@code werkzeug} (Klassenpfad des Umbaus samt ASM, in einem eigenen Klassenlader),
 * {@code ablage}, {@code wurzel}, {@code einmalig}, {@code klassenpfad} und in einer weiteren JVM {@code kind} (ihre
 * Trefferdatei). Ein Fehler hier beendet die JVM vor dem ersten Test.
 */
public final class Start {
    private Start() {
    }

    public static void premain(String argument, Instrumentation instrumentation) throws Exception {
        Properties konfiguration = new Properties();
        try (var ein = Files.newBufferedReader(Path.of(argument))) {
            konfiguration.load(ein);
        }
        instrumentation.appendToBootstrapClassLoaderSearch(new JarFile(konfiguration.getProperty("kern")));
        String eigenes = Path.of(Start.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        Sonde.beginnen(konfiguration, eigenes);
        String[] teile = konfiguration.getProperty("werkzeug").split(java.io.File.pathSeparator);
        URL[] urls = new URL[teile.length];
        for (int i = 0; i < teile.length; i++) {
            urls[i] = Path.of(teile[i]).toUri().toURL();
        }
        Class<?> umbau = new URLClassLoader(urls, null).loadClass("openiam.aufzeichnung.Umbau");
        ClassFileTransformer wandler = (ClassFileTransformer) umbau.getConstructor(Path.class)
            .newInstance(Path.of(konfiguration.getProperty("einmalig")));
        instrumentation.addTransformer(wandler, true);
        String[] stellen = (String[]) umbau.getMethod("stellen").invoke(wandler);
        for (String stelle : stellen) {
            instrumentation.retransformClasses(Class.forName(stelle));
        }
        umbau.getMethod("pruefen").invoke(wandler);
        Sonde.bereit();
    }
}
