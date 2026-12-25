import java.util.List;
import java.util.Set;

/**
 * Ein Eintrag einer Auswahlliste; Auswahl und Trefferprüfung vergleichen Klasse und Name gleich. Ein Treffer verlangt
 * eine Methode, die Auswahl nimmt auch ein gleichnamiges Feld.
 */
record SelectionEntry(Scope scope, String owner, String part, Set<String> names) {
    static final String BASE = "io/github/pt9912/openiam/";

    /** Welche Klassen ein Eintrag meint. */
    enum Scope {
        /** Die Klasse und alles, was in ihr verschachtelt ist. */
        OUTER,
        /** Genau diese Klasse. */
        EXACT,
        /** Klassen nach Anfang und enthaltenem Teil ihres Namens. */
        PART,
        /** Die auch verschachtelte Klasse und alles in ihr. */
        FAMILY,
        /** Felder und genannte Methoden der Klasse samt den nach ihnen benannten verschachtelten Klassen. */
        RELATION,
        /** Genau diese Klasse als Ziel beobachteter Aufrufe. */
        CALL
    }

    static SelectionEntry whole(Scope scope, String owner) { return new SelectionEntry(scope, owner, "", Set.of()); }

    static SelectionEntry named(Scope scope, String owner, Set<String> names) {
        return new SelectionEntry(scope, owner, "", names);
    }

    static SelectionEntry part(String prefix, String part) {
        return new SelectionEntry(Scope.PART, prefix, part, Set.of());
    }

    /** Ob der Eintrag die Klassenform selbst hält. */
    boolean type(String type) {
        String relative = relative(type);
        return covers(type) && (scope != Scope.RELATION || relative.equals(owner) || nested(relative, names));
    }

    boolean body(JvmClassParser.Method member) {
        if (!type(member.owner())) return false;
        if (names.isEmpty()) return true;
        if (scope == Scope.RELATION && !method(member)) return true;
        return names.stream().anyMatch(name -> matches(name, member));
    }

    boolean call(String type, String name) {
        return covers(type) && (names.isEmpty() || names.stream().anyMatch(expected -> named(name, expected)));
    }

    /** Was an diesem Eintrag in den gelesenen Klassen fehlt: die Klasse oder jeder Name ohne Methode. */
    List<String> unmatched(List<JvmClassParser.ClassShape> types) {
        List<JvmClassParser.ClassShape> covered = types.stream().filter(type -> covers(type.owner())).toList();
        if (covered.isEmpty()) return List.of(part.isEmpty() ? owner : owner + " mit " + part);
        return names.stream().filter(name -> covered.stream().flatMap(type -> type.members().stream())
                .noneMatch(member -> method(member) && matches(name, member))).map(name -> owner + "." + name).toList();
    }

    private boolean covers(String type) {
        String relative = relative(type);
        return switch (scope) {
            case OUTER -> outer(relative).equals(owner);
            case EXACT, CALL -> relative.equals(owner);
            case PART -> relative.startsWith(owner) && relative.contains(part);
            case FAMILY -> relative.equals(owner) || relative.startsWith(owner + "$");
            case RELATION -> relative.equals(owner) || outer(relative).equals(owner);
        };
    }

    private boolean matches(String name, JvmClassParser.Method member) {
        if (scope != Scope.RELATION) return named(member.name(), name);
        String relative = relative(member.owner());
        if (!relative.equals(owner)) return nested(relative, Set.of(name));
        return named(member.name().replaceFirst("^access\\$", ""), name);
    }

    private boolean nested(String relative, Set<String> expected) {
        String segment = relative.substring(owner.length() + 1);
        return expected.stream().anyMatch(name -> named(segment, name));
    }

    private static boolean method(JvmClassParser.Method member) { return member.descriptor().startsWith("("); }

    private static boolean named(String name, String expected) {
        return name.equals(expected) || name.startsWith(expected + "-") || name.startsWith(expected + "$");
    }

    static String outer(String name) { int i = name.indexOf('$'); return i < 0 ? name : name.substring(0, i); }

    static String relative(String owner) { return owner.startsWith(BASE) ? owner.substring(BASE.length()) : owner; }
}
