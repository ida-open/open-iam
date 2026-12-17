**Vorgang:** slice-057
**Fund:** Die Auflösung von CO-008 R-15 setzte in `finishExpiredLease` die Instanzsperre vor das Entfernen der
  Befehlsschlüssel und kehrte so die Folge nach `SPEC-386` Nr. 6 um; vor dem Diff lag das Löschen vor dem Schreiben der
  Instanz. Szenario: Deadlock mit einem verspäteten Schritt derselben Instanz. Behoben mit Sperrfolge je Weg.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-1.
