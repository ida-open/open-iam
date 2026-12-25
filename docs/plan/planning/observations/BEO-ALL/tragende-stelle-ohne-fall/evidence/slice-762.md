**Vorgang:** slice-762
**Fund:** `decideForAuthorization` setzt die Hülle gegen fremde Zeilen in zwei Zweigen, mit und ohne Zeitgrenze. Fehlte
  sie allein im Zweig mit Zeitgrenze, den der PostgreSQL-Adapter immer nimmt, blieb `blf-policy` grün. Behoben mit P10.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-25-slice-762-verifikation.md) V-1.
