# Nachschau zu F-1 (2026-12-25)

**Gegenstand:** allein die Behebung von F-1 auf `54c6de901`, im Code `ee28c3aa5`: `RuleGraphCalculationPreview`,
`RuleGraphCalculationPreviewTest`, `PendingValueRightsTest`, Zelle A5. Reviewer: claude-opus-5-6. Nur gelesen, kein
eigener Lauf.

**Verdikt:** frei. F-1 ist behoben, kein neuer blockierender Befund.

- **Behebung vollständig?** Ja. `pendingInputs` wirft den am Pfad festgehaltenen Fehler, bevor es die Eingaben bildet;
  das gilt auch für verschachtelte berechnete Eingaben, weil `pending` dieselbe Stelle durchläuft. `TransactionFailed`
  verlässt die Vorschau jetzt ebenfalls.
- **Am ausgelieferten Rechtevergleich:** `PendingValueRightsTest` baut `ModelRightsChangeGuard` über
  `RuleGraphCalculationPreview`, dieselben Klassen wie die Komposition. Mit heiler Sicht kommt
  `OWN_ADVANTAGE_REJECTED`, bei umgekehrter Seite und anderer Kennung `POLICY_UNAVAILABLE`. Der Fall trennt also den
  behobenen vom fehlerhaften Stand. Damit ist die Grenze zu F-1 oben geschlossen. Die roten Mutationen stehen im Plan;
  ich habe sie nicht wiederholt.
- **Ausnahme für `EVALUATION_ERROR` und `EVALUATION_BUDGET_EXCEEDED`:** richtig. Die Grundlage ist SPEC-386 Nr. 4 f),
  auf den SPEC-388 Nr. 1 d) verweist: „Scheitert eine Regel im Speicher, zählt der bisherige Wert, und die Berechnung
  prüft später“. SPEC-401 regelt das nicht. Ein Vorteil geht dadurch nicht unbemerkt durch:
  - Liest der Ausdruck den gescheiterten Pfad, scheitert auch die Neuberechnung an ihm, und der Wert bleibt.
  - Liest er ihn nicht, findet `pendingInputs` offene Eingaben an den übrigen Pfaden weiterhin.
  - Macht die Änderung selbst den Pfad wieder lesbar, ist der Wert betroffen und wird unabhängig von `pending`
    verglichen. Macht ihn eine spätere Änderung lesbar, prüft die Berechnung mit ihren Urhebern (SPEC-386 Nr. 9 a)).
  - Eine Seite außer der Ordnung, eine doppelte Zeile und ein Objekt anderer Kennung ergeben `POLICY_UNAVAILABLE`,
    fallen also nicht unter die Ausnahme.
- **Suche nach weiteren Lesern:** stimmt. Alle sechs Aufrufe von `resolve` und alle Zugriffe auf `targets` und
  `failure` eines Pfads in `blf-engine` stehen in der Tabelle des Plans; einen weiteren habe ich nicht gefunden.

**Grenze:** Die Vorschau endet auch, wenn der Ausdruck den gescheiterten Pfad in dieser Auswertung nicht läse. Das
weist nur mehr ab und tritt allein bei einem Verstoß der Lesesicht, einem fehlenden Port oder einem Fehler der
Transaktion ein. Ob eine Eingabe dort offen ist, lässt sich dann nicht bestimmen.

**Träger der übrigen Befunde** (Pläne auf `800219d94`):

- **F-2: vollständig getragen.** `blf-process` in slice-791 (V1 bis V4), die sechs genannten IAM-Klassen in slice-794
  (I1, I3 bis I8). Beide Pläne nennen darüber hinaus weitere Leser, und beide müssen vor dem Ende von `wave-004-kern`
  in `done/` liegen. Der Plan von slice-434 nennt sie noch nicht; die Closure-Notiz soll es tun.
- **F-3: nicht getragen.** Weder slice-791 noch slice-794 nennt den Aufwand beim Nachlesen. Der Befund ist INFO und die
  Abhilfe freiwillig, er blockiert nicht. Entweder nimmt slice-791 diesen Satz in §6 auf, oder die Closure-Notiz von
  slice-434 nimmt den Aufwand ausdrücklich hin:

```text
- **Aufwand beim Nachlesen:** Fehlt einer Seite eine Zeile, liest die Hülle auch nur eine nach; jede weitere fremde
  Zeile kostet dann eine Abfrage und einen Logeintrag. Das trifft allein bei einem Verstoß des Adapters zu und endet
  immer. Abhilfe: stets `limit` Zeilen lesen und das Ergebnis begrenzen — **Ausgang:** bei der Closure.
```

**Summary der Nachschau:** 0 HIGH, 0 MEDIUM, 0 LOW, F-3 weiter offen als INFO.
