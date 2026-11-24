# Belege zu ADR-0028

Proben vom 2026-11-23 und 2026-11-24. d-migrate läuft in jedem Unterverzeichnis über `dm.sh`, das sein
Unterverzeichnis `in` als `/w` einhängt. PostgreSQL ist
`postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71`
(18.7), in einem internen Docker-Netz ohne Zugang nach außen. Container und Netze entfernt das Skript am Ende.

| Probe | Image von d-migrate (Form) | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.12.2@sha256:c77ba32b8de270514f74a845d203f51e0602e13bec01a37167b0f4833feb83d2` (JVM) | [`p1-datei-gegen-datei/`](p1-datei-gegen-datei/) | Datei gegen Datei, ohne Datenbank und ohne Netz; Aufrufe und Exit-Codes in `gen.out` |
| P2 | wie P1 | [`p2-datenbank/`](p2-datenbank/) | Gegen PostgreSQL mit Eigentümerrolle und lesender Rolle; Ablauf in `run.sh`, Ergebnis in `run.out`; Reproduktion für d-migrate#80 in `rep/` |
| P3 | wie P1 | [`p3-namen/`](p3-namen/) | Namen über 63 Byte; `schema migrate` ohne `--deterministic`; `run.out` |
| P4 | Skripte aus P1 mit 1.12.1 | [`p4-ruecknahme-postgresql/`](p4-ruecknahme-postgresql/) | Rücknahme-Skript, das die Werteliste verengt, in PostgreSQL gegen eine Zeile mit dem entfernten Wert; `run.out` |
| P5 | `ghcr.io/pt9912/d-migrate:1.12.1@sha256:9bf3e144ec8311c0ebe8c6c60ffb2081582f3c987f18a6ca5cd012e7b97bb604` (JVM) und wie P1 | [`p5-typaenderung/`](p5-typaenderung/) | Änderung von `precision`/`scale` und von `max_length`, Datei gegen Datei; Reproduktion für d-migrate#79 |
| P6 | `ghcr.io/pt9912/d-migrate@sha256:308f27753036c9cc423f716b9fc4c9e68016543a8003ecd2f8282e05a2ee6491` (1.12.0, JVM) | [`p6-optionen-enum-1.12.0/`](p6-optionen-enum-1.12.0/) | Optionen B bis D der zweiten Teilentscheidung, Datei gegen Datei, ohne Lauf in PostgreSQL |
| P7 | wie P1 | [`p7-release-metadaten/`](p7-release-metadaten/) | Release, Attestierungen, Index des Images, Notices und Treiberversion; Abfrage am 2026-11-24 in `abfrage.out` |
| P8 | wie P1 | [`p8-inline-enum/`](p8-inline-enum/) | Inline-`enum` (`type: enum`) Datei gegen Datei und gegen PostgreSQL; `run.out`; Reproduktion für d-migrate#81 in `rep/` |

## Ergebnisse

- **P1:** Die Skripte `V2` bis `V5` und `Vrev` sind byte-gleich mit denen von 1.12.1. `V1` und die Rücknahme-Skripte
  unterscheiden sich nur in der Version in der Kopfzeile bzw. in `createdByVersion` (jetzt `1.12.2`). `V2` zweimal
  erzeugt ist byte-gleich. `V5` (entfernte Spalte) endet ohne `--allow-destructive` mit Exit 8 und mit ihr mit
  Exit 0.
- **P2:** `schema migrate --target db:` plant gegen die unveränderte Datenbank 0 Anweisungen, mit der
  Eigentümerrolle wie mit der lesenden Rolle (`CONNECT`, `USAGE`, `REFERENCES`). Beide Rollen sehen die CHECKs.
  `schema compare` meldet jeden CHECK einer Werteliste als geändert (`IN (…)` gegen `= ANY (ARRAY[…])`, Exit 1), gegen
  die Schemadatei wie gegen eine Datei ohne CHECKs (`+ constraint`).
- **P3:** `schema validate` und `schema generate` enden bei Namen mit 72 und 75 Byte mit Exit 0, ohne Warnung und
  ohne Kürzung. `schema migrate --deterministic` endet mit „no such option --deterministic“.
- **P4:** Das Skript scheitert in seiner Transaktion („violated by some row“, Exit 3), der CHECK behält die alte
  Liste. Der Rumpf des Skripts ist mit 1.12.2 derselbe (P1).
- **P5:** Jede Änderung von `precision` oder `scale` einer `decimal`-Spalte, auch eine Erweiterung, und jede
  kleinere `max_length` endet mit Exit 8 und `PG_USING_OVERLAY_MISSING`, in 1.12.1 und 1.12.2 gleich; ebenso mit
  1.12.2 eine neue `max_length` an einem Text ohne Länge (`run.out`). Eine größere `max_length` und der Wegfall von
  `max_length` ergeben `ALTER COLUMN … TYPE` mit Exit 0, in 1.12.1 (`v1.12.1/in/V_tw.sql`, `V_tu.sql`) und
  1.12.2 (`v1.12.2/in/Vtw.sql`, `Vtu.sql`); das Release der Rücknahme von 128 auf 64 endet mit 1.12.2 mit Exit 8,
  obwohl d-migrate für die Erweiterung ein Rücknahme-Skript erzeugt (`Rtw.sql`). Der Quelltext
  (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`) ist zwischen beiden Tags unverändert.
- **P8:** Ändert sich die Werteliste einer Inline-`enum`, enthält das Up-Skript Datei gegen Datei nur `ADD CHECK` mit
  der neuen Liste, kein `DROP` des alten (Exit 0, keine Diagnose); in PostgreSQL stehen danach zwei CHECKs, und der
  alte weist den neuen Wert ab. Der Rückweg blockiert mit `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Exit 8).
  `schema compare` meldet die Spalte als `enum(…) -> text` mit einem zusätzlichen CHECK; `schema migrate --target
  db:` plant 0 Anweisungen. Ohne Anführungszeichen liest d-migrate `[OFF, ON]` als `'false', 'true'` (`V1.sql`).

## Änderungen beim Ablegen

- `p2-datenbank/run.sh` und `rep/run.sh` erzeugen die Passwörter der Probe-Container zur Laufzeit. Der erste Lauf
  hatte feste Werte; `run.out` stammt aus dem Lauf mit erzeugten Passwörtern und gleicht dem ersten.
- In `p6-optionen-enum-1.12.0/r5b/in/` liegen nur die Dateien der Option mit Spalte (`col*`) aus der damaligen Probe.
