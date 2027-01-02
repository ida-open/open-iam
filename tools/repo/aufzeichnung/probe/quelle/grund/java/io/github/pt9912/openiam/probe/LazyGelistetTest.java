package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class LazyGelistetTest {
    @Test
    void fall() {
        GelistetB.INSTANCE.getWert();
    }
}
