package beispiel;

import static java.lang.Thread.sleep;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Z08_StatischerImport {
    void schlafen() throws Exception {
        sleep(10);
        MILLISECONDS.sleep(10);
    }
}
