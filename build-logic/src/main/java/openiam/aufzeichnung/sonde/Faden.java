package openiam.aufzeichnung.sonde;

import java.util.ArrayDeque;

/** Zustand eines Fadens: offene Abschnitte und die Abschnitte, aus denen er gestartet wurde. */
final class Faden {
    static final Abschnitt[] OHNE = new Abschnitt[0];

    /** Tiefe der offenen statischen Initialisierungen und der Initialisierer eines {@code by lazy}. */
    int init;
    /** Tiefe der offenen Methoden mit einmaliger Arbeit. */
    int einmalig;
    /** Die offenen benannten Methoden, innerste zuerst. */
    final ArrayDeque<String> benannt = new ArrayDeque<>();
    Abschnitt[] herkunft;
    /** Wahr, solange die Sonde für diesen Faden arbeitet: Was sie selbst öffnet oder lädt, zählt nicht. */
    boolean arbeitet;
    /** Aufruf und ursprüngliche Argumente des Prozesses, den dieser Faden gerade startet. */
    ProcessBuilder startet;
    java.util.List<String> argumente;
    /** Was dieser Faden gerade zum Schreiben öffnet, anlegt oder umbenennt: Pfad, Art und früherer Name, oder null. */
    String[] schreibt;

    Faden(Abschnitt[] herkunft) {
        this.herkunft = herkunft;
    }
}
