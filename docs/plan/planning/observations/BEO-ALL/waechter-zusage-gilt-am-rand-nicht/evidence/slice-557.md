**Vorgang:** slice-557
**Fund:** Die Beobachtung der Verbindung erkannte eine `SQLException` allein an Verbindung, Anweisung und Ergebnis;
  Metadaten, Array, LOB, Savepoint und Objekte über `unwrap` oder `getObject` trugen sie am Abbruch vorbei
  (Code-Review F-2). Geschlossen im Slice: jedes Ergebnis mit einer Schnittstelle aus `java.sql` wird beobachtet.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-19-slice-557-review-code.md) F-2.
