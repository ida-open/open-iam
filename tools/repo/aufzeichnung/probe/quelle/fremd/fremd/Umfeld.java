package fremd;

/** Steht für eine fremde Bibliothek, die in einem eigenen Faden die ganze Umgebung liest. */
public final class Umfeld {
    private Umfeld() {
    }

    public static void lesen() throws InterruptedException {
        Thread faden = new Thread(Umfeld::alles);
        faden.start();
        faden.join();
    }

    private static void alles() {
        System.getenv().forEach((name, wert) -> {
        });
    }
}
