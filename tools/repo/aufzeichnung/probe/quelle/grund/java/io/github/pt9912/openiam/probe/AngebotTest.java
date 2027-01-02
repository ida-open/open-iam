package io.github.pt9912.openiam.probe;

import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;

/** Sucht als Einzige die Einträge des Dienstes {@link Angebot}. */
class AngebotTest {
    @Test
    void fall() {
        ServiceLoader.load(Angebot.class).findFirst();
    }

    /** Ein Dienst ohne Anbieter; die Probe legt einen Eintrag an. */
    public interface Angebot {
    }
}
