# Belege zu ADR-0031

Lauf vom 2026-11-24, ohne Netz.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` (18.7), Container ohne Netz | [`p1-verengen-in-postgresql/`](p1-verengen-in-postgresql/) | Was PostgreSQL beim Verengen einer Spalte mit Bestand tut: `numeric(15,6)` auf `numeric(15,4)` rundet still (1.234567 wird 1.2346, 1.234500 bleibt 1.2345); weniger Stellen vor dem Komma mit einer Zeile, die sie braucht, endet mit „numeric field overflow“; eine kürzere Länge von `varchar` unter die einer Zeile endet mit „value too long“; Aufruf `run.sh`, Ergebnis `run.out` |

## Was nicht belegt ist

- Die Probe zeigt das Verhalten für PostgreSQL 18.7 und die Anweisungsform `ALTER COLUMN … TYPE`; ein anderer Dialekt kann
  anders runden oder abweisen. Das Framework nimmt darüber nichts an
  ([`ADR-0031`](../../0031-schema-app-und-veroeffentlichung-ohne-neustart.md), Teilentscheidung 5).
