package io.github.pt9912.openiam.probe;

final class Ressourcen {
    private Ressourcen() {
    }

    static void lesen(String name) throws java.io.IOException {
        try (var ein = Ressourcen.class.getResourceAsStream("/probe/" + name + ".txt")) {
            ein.readAllBytes();
        }
    }
}
