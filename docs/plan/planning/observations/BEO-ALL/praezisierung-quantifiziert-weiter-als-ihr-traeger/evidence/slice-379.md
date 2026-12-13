**Vorgang:** slice-379
**Fund:** Der neue Satz in `SPEC-441` Nr. 6 i) sagte, die Engine lese und schreibe Vermerke einschließlich des Löschens
  eines Objekts über den portablen Zugang; das Entfernen läuft über `removeBlock`, und der Nachweis der Erstbestimmung
  stand nicht in der Klammer (Verifikation V-1, LOW). Behoben in der Spezifikation: Lesen und Schreiben über den
  portablen Zugang, Entfernen allein mit `removeBlock`.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-13-slice-379-verifikation.md) V-1.
