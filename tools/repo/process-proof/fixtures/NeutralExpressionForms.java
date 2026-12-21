/** Eigenständige technische Anzeigeformen mit zwei gleichartigen Farbwerten und Formattern. */
final class NeutralExpressionForms {
    record Colour(String label) { }

    interface Formatter {
        String display(String value);
        String display(CharSequence value);
    }

    static String chosen(Colour first, Colour second, Formatter main, Formatter spare) {
        String label = first.label();
        return main.display(label);
    }

    static String extraReceiver(Colour first, Colour second, Formatter main, Formatter spare) {
        String label = first.label();
        return spare.display(label);
    }

    static String wideDescriptor(Colour first, Colour second, Formatter main, Formatter spare) {
        String label = first.label();
        return main.display((CharSequence) label);
    }

    static String otherColour(Colour first, Colour second, Formatter main, Formatter spare) {
        String label = second.label();
        return main.display(label);
    }

    static String unformatted(Colour first, Colour second, Formatter main, Formatter spare) {
        String label = first.label();
        main.display(label);
        return label;
    }
}
