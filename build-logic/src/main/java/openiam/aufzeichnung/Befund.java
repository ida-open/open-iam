package openiam.aufzeichnung;

/** Ein Fehler der Eingabe oder des Werkzeugs, der die Auswertung mit Exit 2 beendet. */
final class Befund extends RuntimeException {
    private static final long serialVersionUID = 1L;

    Befund(String meldung) {
        super(meldung);
    }
}
