package io.github.pt9912.openiam.probe;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Ruft im gepinnten PostgreSQL-Treiber die beiden Klassen, die {@code System.getenv()} ohne Namen rufen. */
class TreiberUmgebungTest {
    @Test
    void fall() throws Exception {
        URL ort = Path.of(System.getProperty("probe.treiber")).toUri().toURL();
        try (URLClassLoader lader = new URLClassLoader(new URL[] {ort}, ClassLoader.getPlatformClassLoader())) {
            String paket = "org.postgresql.jdbcurlresolver.";
            lader.loadClass(paket + "PgPassParser").getMethod("getPassword", String.class, String.class, String.class,
                String.class).invoke(null, "rechner", "1", "daten", "name");
            lader.loadClass(paket + "PgServiceConfParser").getMethod("getServiceProperties", String.class)
                .invoke(null, "dienst");
        }
    }
}
