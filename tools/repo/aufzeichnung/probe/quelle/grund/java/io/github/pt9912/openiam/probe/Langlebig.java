package io.github.pt9912.openiam.probe;

import java.util.concurrent.CountDownLatch;

/** Ein Faden, der über das Ende seiner Testklasse hinaus lebt und erst auf ein Zeichen weiterarbeitet. */
final class Langlebig {
    private static final CountDownLatch ZEICHEN = new CountDownLatch(1);
    private static final CountDownLatch FERTIG = new CountDownLatch(1);

    private Langlebig() {
    }

    static void starten() {
        Thread faden = new Thread(Langlebig::arbeiten);
        faden.setDaemon(true);
        faden.start();
    }

    private static void arbeiten() {
        try {
            ZEICHEN.await();
        } catch (InterruptedException e) {
            return;
        }
        Werk.spaet();
        FERTIG.countDown();
    }

    static void abwarten() throws InterruptedException {
        ZEICHEN.countDown();
        FERTIG.await();
    }
}
