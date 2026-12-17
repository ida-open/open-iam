**Vorgang:** slice-057
**Fund:** Das Sperrjournal des Testspeichers schrieb die Befehlsschlüssel nicht, deshalb konnte kein Sperrfall eine
  Vertauschung von Instanz und Schlüsseln der `commandId` rot machen (F-1). Das Fehlen von `trigger_causes` bei einem
  anderen Auslöser als `ObjectChanged.v2` (F-7) und der Vergleich des gesperrten Stands in der regulären und der
  erschöpften Übernahme (F-8) hatten keinen Fall. Davor fehlte im ersten Schnitt des Slice der negative Fall der
  Aktivierungsprüfung am öffentlichen Einstieg (Review vom 2026-12-09, F-2). Geschlossen mit Journal je Weg,
  Gegenfall `RoleAssignmentChanged.v1` und drei Vergleichsfällen; die Verifikation sah M1 und M2 rot.
**Quelle:** [Review vom 2026-12-09](../../../../../../reviews/2026-12-09-slice-057-code.md) F-2 ·
  [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-1, F-7, F-8 ·
  [Verifikation](../../../../../../reviews/2026-12-17-slice-057-verifikation.md), Negativbefund „Mutationen“.
