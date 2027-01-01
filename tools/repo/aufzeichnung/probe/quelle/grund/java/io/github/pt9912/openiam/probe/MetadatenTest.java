package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class MetadatenTest {
    @Test
    void fall() throws Exception {
        new Metadaten().lesen(java.util.List.of());
    }
}
