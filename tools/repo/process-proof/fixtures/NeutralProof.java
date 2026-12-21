import java.util.Set;
import java.util.function.Function;

/** Unabhängige technische Formen einer lokalen Farbsammlung. */
final class NeutralProof {
    record Colour(String name) { }
    interface Palette { void record(Colour colour); }
    interface Labels { void record(String label); }
    interface Formats { void record(Colour colour, String format); }
    record ColourFormat(Colour chosen, Colour spare, String format) { }
    record RestoredPalette(ColourFormat current, ColourFormat earlier) { }
    record Pair(Colour colour, Palette palette) {
        static Pair pair(Colour colour, Palette palette) { return new Pair(colour, palette); }
    }
    static final class MutableColour { String name; }

    static final class Bound {
        static boolean covered(Set<String> requested, Set<String> offered) { return offered.containsAll(requested); }
        static void publish(Pair pair) { pair.palette().record(pair.colour()); }
        static void install(Pair pair) { publish(pair); }
        static String branch(int number) { return switch (number) { case -1 -> "blue"; case 2 -> "green"; default -> "red"; }; }
        static Function<Colour, String> mapper() { return Colour::name; }
        static void project(ColourFormat value, Formats target) { target.record(value.chosen(), value.format()); }
        static ColourFormat restored(RestoredPalette source) { return source.current(); }
    }

    static final class Altered {
        static boolean covered(Set<String> requested, Set<String> offered) { return requested.containsAll(offered); }
        static void publish(Pair pair, Labels labels) { labels.record(pair.colour().name()); }
        static void another(Pair pair) { pair.palette().record(pair.colour()); }
        static void install(Pair pair) { Bound.publish(pair); Bound.publish(pair); }
        static String branch(int number) { return switch (number) { case -1 -> "blue"; case 2 -> "red"; default -> "green"; }; }
        static Function<Colour, String> mapper() { return Colour::toString; }
        static void project(ColourFormat value, Formats target) { target.record(value.spare(), value.format()); }
        static ColourFormat restored(RestoredPalette source) { return source.earlier(); }
    }

    static final class OtherFactory {
        static Pair pair(Colour colour, Palette palette) { return new Pair(colour, palette); }
    }
}
