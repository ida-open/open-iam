package io.github.pt9912.openiam.probe;

/** Dienst, den allein {@code DienstTest} sucht. */
public interface Dienst {
    String name();

    /** Eingetragener Anbieter. */
    final class Erster implements Dienst {
        @Override
        public String name() {
            return "erster";
        }
    }

    /** Anbieter, den eine Probe einträgt. */
    final class Zweiter implements Dienst {
        @Override
        public String name() {
            return "zweiter";
        }
    }
}
