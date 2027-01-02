package io.github.pt9912.openiam.probe;

import java.util.concurrent.CountDownLatch;

/** Zwei Testklassen, die aufeinander warten, laufen zugleich. */
final class Zugleich {
    private static final CountDownLatch BEIDE = new CountDownLatch(2);

    private Zugleich() {
    }

    static void treffen() throws InterruptedException {
        BEIDE.countDown();
        BEIDE.await();
    }
}
