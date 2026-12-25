/** Eigenständige technische Lagerformen, auf die jeder neutrale Eintrag passt. */
final class NeutralStore {
    static int stow(int number) { return number + 1; }
    static int count(int number) { return number + 2; }
    static int weigh_kilo(int number) { return number + 3; }
    static int label$print(int number) { return number + 4; }
    static int access$seal(int number) { return number + 5; }

    static final class lift$first { static int run() { return 6; } }
    static final class Row$rack$top { static int run() { return 7; } }
    static final class raise$first { static int run() { return 8; } }
}

final class NeutralLedger {
    static int open(int number) { return number + 9; }
    static int close(int number) { return number + 10; }
}

interface NeutralScale {
    int weigh(int number);
    int discard(int number);
}

interface NeutralGate { int pass(int number); }

final class NeutralCaller {
    static int carry;

    static int weigh(NeutralScale scale) { return scale.weigh(11); }
}
