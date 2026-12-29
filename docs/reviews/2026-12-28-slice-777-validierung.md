# Validierung von slice-777

**Rolle** Validator · **Stand** `602933726` · **Empfänger** Planner

**Bedarf.** Ein Betreiber betreut mehrere Mandanten derselben Installation. Scheitert bei einem Mandanten
die Übernahme fälliger Aufträge, brauchen die anderen ihre Rechteänderungen weiterhin. Der Betreiber muss erkennen,
bei wem er nacharbeiten muss und ob der Dienst selbst einen weiteren Versuch unternimmt.
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Nutzprobe.** Ich habe die Ergebnisdateien von `IamBackgroundWorkPortTest` und `TenantRunTest` auf JDK 21 und 25
gelesen. Je JDK liefen 20 und acht Fälle ohne Fehler oder Auslassung. Im Gesamtaufruf fällt der erste aktive Mandant
mit einem Fehler ohne Code aus. Beim späteren Mandanten bleibt kein fälliger Auftrag der Probe in `PENDING`.
Der Aufrufer erhält `PERSISTENCE_UNAVAILABLE`. Die Meldung nennt die Arbeit und den gestörten Mandanten und lässt
den vertraulichen Ausnahmetext weg. Ein gesperrter Mandant behält seinen Auftrag. Ein gezielter Einzelaufruf
bearbeitet allein die Aufträge seines Mandanten.

**Betriebsentscheidung.** Eine Fehlermeldung am Ende bedeutet, dass Teile schon erfolgreich sein können.
Bei wiederholtem Ausfall zählt jeder Versuch, auch wenn binnen fünf Minuten nur eine Warnung erscheint.
Der Betreiber kann am Zähler den fortgesetzten Ausfall erkennen und über die Warnung den Mandanten ermitteln.
Beim Schemafehler im Einzelaufruf bleibt der ursprüngliche Code für die Diagnose erhalten.
Die [Anleitung](../../docs/user/auftraege-und-warteschlangen.md#ausfall-in-einem-mandanten) trennt den automatischen
Wiederanlauf der Worker vom erneuten Aufruf der Provisionierung durch den Betreiber.

**Übergabe.** Bedarf für die Fortsetzung bei einem mandantenspezifischen Ausfall erfüllt. Der Beleg umfasst
den Port mit Testdoppeln und den gemeinsamen Mandantenlauf. Scheitert schon das Lesen der Mandantenliste, fehlt
die Grundlage für den Durchlauf. Die [Nachverifikation](2026-12-28-slice-777-nachverifikation.md) schließt V-1.
Die persönliche Betreiberabnahme steht aus. Beide Abschlussläufe auf dem zusammengeführten Stand liegen beim Planner.
