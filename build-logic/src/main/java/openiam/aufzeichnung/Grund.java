package openiam.aufzeichnung;

/** Die geschlossene Liste der Gründe, aus denen eine Testklasse läuft. Einen Auffanggrund gibt es nicht. */
enum Grund {
    METHODE("METHODE", false, ""),
    AUFBAU("AUFBAU", false, ""),
    RESSOURCE("RESSOURCE", false, ""),
    SCHEMA("SCHEMA", false, "Welche Tabelle eine Testklasse berührt, ist nicht aufgezeichnet."),
    EINRICHTUNG("EINRICHTUNG", false, "Die Einrichtung baut die Testumgebung, die jede Testklasse benutzt."),
    BIBLIOTHEK("BIBLIOTHEK", false, "Die Sonde setzt nur in Projektklassen an."),
    DIENST("DIENST", false, "Jede Testklasse der Einheit benutzt ihre Testumgebung."),
    JVM("JVM", false, "Argumente und Eigenschaften gelten für die ganze JVM."),
    UMGEBUNG("UMGEBUNG", false, "Die Umgebung gilt für die ganze JVM."),
    NEU("NEU", true, "Kein Lauf zeigt ihren Eingang."),
    NICHT_BESTANDEN("NICHT-BESTANDEN", true, "Ein abgebrochener Fall führte nicht alles aus."),
    UNGUELTIG("UNGUELTIG", true, "Der gespeicherte Eingang ist unvollständig."),
    KIND_UNVOLLSTAENDIG("KIND-UNVOLLSTAENDIG", true, "Der in der weiteren JVM ausgeführte Code ist unbekannt."),
    DATEI("DATEI", true, "Die Datei gehört nicht zum Klassenpfad; ihr Inhalt ist nicht aufgezeichnet.");

    final String kennung;
    /** Wahr, wenn der Eingang nicht bestimmbar ist; allein solche Gründe trägt die Liste der Ausnahmen. */
    final boolean unbestimmt;
    final String satz;

    Grund(String kennung, boolean unbestimmt, String satz) {
        this.kennung = kennung;
        this.unbestimmt = unbestimmt;
        this.satz = satz;
    }

    /** Der Grund mit dieser Kennung, oder null. */
    static Grund zu(String kennung) {
        for (Grund grund : values()) {
            if (grund.kennung.equals(kennung)) {
                return grund;
            }
        }
        return null;
    }
}
