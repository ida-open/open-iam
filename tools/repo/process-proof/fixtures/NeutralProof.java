import java.util.Set;

/** Unabhängige technische Formen einer lokalen Farbsammlung. */
final class NeutralProof {
    record Colour(String name) { }
    interface Palette { void record(Colour colour); }
    interface Labels { void record(String label); }
    record Pair(Colour colour, Palette palette) {
        static Pair pair(Colour colour, Palette palette) { return new Pair(colour, palette); }
    }
    static final class MutableColour { String name; }

    static final class Bound {
        static boolean covered(Set<String> requested, Set<String> offered) { return offered.containsAll(requested); }
        static void publish(Pair pair) { pair.palette().record(pair.colour()); }
        static void install(Pair pair) { publish(pair); }
    }

    static final class Altered {
        static boolean covered(Set<String> requested, Set<String> offered) { return requested.containsAll(offered); }
        static void publish(Pair pair, Labels labels) { labels.record(pair.colour().name()); }
        static void another(Pair pair) { pair.palette().record(pair.colour()); }
        static void install(Pair pair) { Bound.publish(pair); Bound.publish(pair); }
    }

    static final class OtherFactory {
        static Pair pair(Colour colour, Palette palette) { return new Pair(colour, palette); }
    }
}
