package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Listet die Wurzel der Ressourcen auf. */
class ListeWurzelTest {
    @Test
    void fall() throws Exception {
        Path zwei = Path.of(getClass().getResource("/probe/zwei.txt").toURI());
        Files.list(zwei.getParent().getParent()).close();
    }
}
