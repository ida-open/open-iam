# Validierung von slice-645

**Rolle** Validator · **Stand** `7be96bec7` auf `slice-645` · **Empfänger** Planner

**Bedarf.** Wer Regeln veröffentlicht, braucht bei einer Ablehnung die Stelle, die er korrigieren muss.
Wer berechnete Werte nutzt, muss sich auf die gespeicherten Ergebnisse verlassen können.
Bei zwei Paketen muss der Betrieb nachvollziehen können, welches Paket welche Änderung ausgelöst hat.
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md)

**Beobachtung.** Die sechs Fälle im XML des gezielten Laufs der Basiskomposition bestanden.
Die [Verifikation](2026-12-28-slice-645-verifikation.md) belegt die Gegenproben.

- Bei sieben unzulässigen Ausdrücken erhält der Autor den Pfad zur Fehlerstelle. Der aktive Stand bleibt erhalten.
  Ein Ausdruck genau an der Tiefengrenze liefert einen gespeicherten Wert.
- Die gespeicherten Werte machen Rundung, Textlänge und Monatsende überprüfbar. Bei einem Überlauf bleiben
  Objekt und Outbox unverändert. Der offene Auftrag macht die ausstehende Berechnung sichtbar.
- Bei konkurrierender Aktivierung zweier gemeinsam zyklischer Pakete gewinnt genau eines.
  Bei zwei verträglichen Paketen nennt das Audit der auslösenden Änderung beide Auswertungen.
  Jede Rückschreibung lässt sich ihrem Paket zuordnen.

**Übergabe.** Der Bedarf für diese drei Szenarien in der Basiskomposition ist erfüllt.
Den Vergleich mit der verteilten Komposition übernimmt
[slice-512](../plan/planning/open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
