package io.github.pt9912.openiam.probe;

import java.util.ServiceLoader;

final class DienstInit {
    static int wert = ServiceLoader.load(Dienst.class).findFirst().orElseThrow().wert();

    private DienstInit() {
    }
}
