**Vorgang:** slice-279
**Fund:** Der ursprüngliche Test erkannte einen erneuten Commit beim Wiederholen des Befehls nicht.
  Die Probe zählt nun die Commits und prüft die gespeicherten Rechtefragen. Der Ausgabefall beobachtet den
  Befehlsspeicher sowie Standardausgabe und Fehlerkanal.
  G5 zählt jetzt erfolgreiche Ausführungen für genau diese Freigabe und diesen Mandanten.
  Bei zwei Erfolgsereignissen schlägt die Prüfung trotz gleicher Antworten fehl.
**Quelle:**
  [Review](../../../../../../reviews/2026-12-28-slice-279.md) F-1, F-2 und F-6,
  [Verifikation](../../../../../../reviews/2026-12-28-slice-279-verifikation.md) V-1 und
  [Nachverifikation](../../../../../../reviews/2026-12-28-slice-279-nachverifikation.md) V-1.
