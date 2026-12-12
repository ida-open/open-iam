package beispiel;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

// Thread.sleep(1) im Kommentar
public class Z02_Wanduhr {
    String text = "latch.await(1, TimeUnit.SECONDS)";

    void schlafen(CountDownLatch latch) throws Exception {
        Thread.sleep(10);
        TimeUnit.SECONDS
            .sleep(1);
        settle(1);
        latch.await(Duration.ofSeconds(1).toMillis(), TimeUnit.MILLISECONDS);
        latch.await();
    }

    void settle(long millis) {
    }
}
