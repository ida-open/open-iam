package io.github.pt9912.openiam.probe;

final class RessourceInit {
    static boolean da = RessourceInit.class.getResource("/probe/eins.txt") != null;

    private RessourceInit() {
    }
}
