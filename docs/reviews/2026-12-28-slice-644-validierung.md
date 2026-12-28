# Validierung von slice-644

**Rolle** Validator · **Empfänger** Planner · **Ergebnis** bestanden für den eingebetteten Prozess mit PostgreSQL.

Wer einen Fehler behebt, soll eine unabhängig vergebene Rolle erhalten können. Wer selbst den Weg zur eigenen Rolle
bestimmt oder das erwartete Ereignis auslöst, darf sich damit keinen Zugriff verschaffen.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h)

Ich habe die Erwartungen von `ProzessHindernisDurchstichTest` mit diesem Bedarf und den Ergebnissen der
[Verifikation](2026-12-28-slice-644-verifikation.md) abgeglichen.

- U korrigiert einen Teiler oder räumt einen Platz in einer Einheit frei. Die unabhängige Zuweisung gelingt in
  beiden Fällen vor dem ersten Versuch ebenso wie nach einem Fehlversuch. Als Urheber der Zuweisung stehen V und X fest.
- Entscheidet das Rechenergebnis über den Zweig oder liest die Zuweisung die neue Beziehung, bleibt U ohne Rolle.
  Das Audit nennt jeweils `OWN_ADVANTAGE_REJECTED`.
- Beendet U das Warten durch eine Änderung an einem fremden Objekt, greift derselbe Schutz. Handelt X bei gleicher
  Korrelation, erhält U die Rolle. Die Instanz führt neben V jeweils die Person, die das Ereignis herbeigeführt hat.

Der Slice liefert automatisierte Nachweise für bestehendes Verhalten. Die Verwendung des Regelresultats in einem Feld
liegt bei slice-312, die verteilte Ausführung bei slice-512.
