# Nachverifikation slice-256 — CommandStore in PostgreSQL

**Rolle:** Verifier · **Datum:** 2026-12-08 · **Stand:** `02a86cb82eb0afd04b76cba8a2928f312c2bf0ab` auf `main`.

**Gegenstand:** `slice-256`, Nacharbeit zu V-1 in `d3aecbee`, `99695527` und `a7dc9cb2`, gemeinsame
ISO-UTC-Testdaten in `1482ec9d`. DoD und Risiken nach §§2, 5 und 6 des Slice-Plans, `SPEC-441` Nr. 8,
`SPEC-443` Nr. 4 und 6 bis 9 sowie [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr.
3 a).

## Plan-vs-Code und DoD

| Zusage | Nachweis am integrierten Stand |
|---|---|
| Feldtreue über Commit und Ersetzen | `PostgresCommandStore` schreibt den auf Mikrosekunden abgeschnittenen Zeitpunkt und den Rest von 0 bis 999 Nanosekunden getrennt, liest beide und fügt sie zum ursprünglichen `Instant` zusammen. Der PostgreSQL-Fall vergleicht den vollständigen Datensatz nach Commit für `1969-12-31T23:59:59.999999999Z` und einen positiven Zeitpunkt mit Rest. Der Ersatz durch einen exakten Mikrosekundenwert löscht den vorherigen Rest. |
| Strikte Zeitgrenze, Batchlimit und vorhandene Zeilen | `purge` verwendet strikt `<` auf dem Tupel aus Mikrosekundenzeit und Rest; die Batchordnung folgt demselben Tupel. Der Fall setzt die Kennungen entgegen der Zeitfolge und prüft drei begrenzte Löschungen, eine leere Ergebnismenge und den Bestand an und nach der Grenze. `NULL` bedeutet Rest 0 beim Lesen, Vergleichen und Sortieren. Die ältere Zeile bleibt als Datensatz lesbar und wird als älteste gelöscht. |
| Vollständiger Schlüssel, Geltungsraum und weitere Felder | Der externe Port und seine Scope-Grenze sind gleich. Das Testkit hält `PERS-CT-08`, `PERS-CT-17` und `PERS-CT-19`. Die beiden zusätzlichen Sperrfälle prüfen direktes Schreiben unter anfangs unbelegtem Schlüssel und unabhängige Schlüssel je Mandant, Aufrufer, Operation und Kennung. Der PostgreSQL-Pfad bewahrt Fragen, Ergebnis und betroffene Kennungen beim Digestentzug. |
| Abgrenzung | Inhaltsvergleich, `CommandLedger` und die erneute Berechtigung bleiben bei `slice-053`. Schemaanpassungen im Migrationsschritt der Referenzanwendung gehören nach Wave 003 §6 zu `wave-007-kompositionen`. |

## Vorliegende Gegenproben und unabhängiger Review

- Die unabhängige Nachschau r3 schließt den Befund fachlich. Das Zurücknehmen des gespeicherten Rests lässt
  den Rundlauf und die Löschprobe scheitern. Die Mutation der Zeitgrenze scheitert am ersten Löschbatch,
  die Mutation der Ordnung an der Kennung des zuerst gelöschten Datensatzes.
- Die drei positiven Implementer-Durchstiche ergeben Erfolg. Das gemeinsame Grundschema und die
  Sensorzeile von `make durchstich` beschreiben die Zeitgrenze. `1482ec9d` setzt für die Prüfmandanten eine
  ISO-UTC-Konstante und hält den Test mit dem integrierten Mandanten-Grundschema lauffähig.

## Integrierte Nachweise auf `02a86cb8`

- `make gates` endete mit Exit 0. Die Vertragsmatrix meldet 556 von 556 Fällen. Der Stempelcheck ist grün.
- `make durchstich` endete mit Exit 0 und 90 Fällen. `make durchstich-keycloak` endete mit Exit 0 und
  13 Fällen. `make durchstich-ganzer-weg` endete mit Exit 0 und 1 Fall. Die XML-Berichte
  enthalten keine Ausfälle und keine übersprungenen Tests.

## Verdikt

V-1 ist am integrierten Stand behoben. Die Durchstiche und Gegenproben belegen die Lieferpunkte des Slice.
