**Vorgang:** slice-543
**Fund:** Die Korrektur von F-4 durch den Architect ließ eine Instanz unter `ObjectChanged.v2` ohne
  Ereignisgrundlage auf `execute`. Der Satz widersprach dem Verweis auf die fehlende Herkunft in der Spezifikation und
  [ADR-0098](../../../../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 7 (Nachschau N-6) und wurde
  zurückgenommen; die Instanz endet am frischen Befehl mit `PROVENANCE_MISSING`.
  Zweites Auftreten: Die Korrektur von V-5 stellte die Instanz vor dem Löschen auf `assign` und löschte die Identität
  über den Objektbefehl. Die Basiskomposition führt dafür keinen Löschbefehl, der Objektbefehl weist den Typ mit
  Pflichtteilnehmer ab, und der Fall endete mit `BlfException` in `make e2e-embedded` des ersten Closure-Anlaufs
  (`9877dafee`). Behoben in `ddb9b8748` mit der Löschung im Speicher; die Mutationen sind in `9ad1540d2` rot gesehen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-543-code.md) F-4, Nachschau N-6;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-543-verifikation.md) V-5;
  [Closure-Notiz](../../../../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md#7-closure-notiz) von slice-543.
