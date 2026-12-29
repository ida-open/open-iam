# Nachverifikation zu slice-777 am 2026-12-28

**Rolle:** Verifier, OpenAI Codex. Geprüft ist der Diff von `91e3741e8` bis `e322f13c4` gegen
[Verifikation V-1](2026-12-28-slice-777-verifikation.md), Plan §3 M8 und `SPEC-486` Nr. 1 b) und c).

## V-1 geschlossen

`IamBackgroundWorkPortTest` führt den Fall für alle Mandanten und den neuen Einzelaufruf getrennt aus.
Der Einzelaufruf erreicht über `WorkScope.Tenant(broken)` den produktiven Port für `PROVISIONING_ORDER`.
Der Mandant ist aktiv. Erst seine eigene Abfrage wirft `SCHEMA_VALIDATION_FAILED`. Die Probe verlangt
`PERSISTENCE_UNAVAILABLE` am Port und den ursprünglichen Code an der Ursache. Sie vergleicht den vollständigen
Zählerbestand samt Arbeit und Code sowie genau eine Meldung mit Operation, Mandant und ursprünglichem Code.

Ich habe beide Diffs und Fehlerprotokolle der isolierten Gegenproben des Implementers abgeglichen.
Auf JDK 21 und 25 schlägt jeweils der neue Einzelaufruf an der betroffenen Prüfung fehl.

| Eingriff nur bei Einzelprovisionierung | Roter Beleg |
|---|---|
| Fachfehler direkt durchreichen | `/tmp/777-vcode.log`, Portcode in Zeile 347 |
| Beobachtungsport am Mandantenlauf abklemmen | `/tmp/777-vsignal.log`, Zähler in Zeile 351 |

Die zweite Probe endet am Zähler. Die anschließende Feldprüfung ist im grünen Lauf erreicht.
Die Änderung betrifft allein die Testklasse. Der Produktionsstand und die übrigen Nachweise der Erstprüfung gelten
weiter. Das Gateprotokoll `/tmp/777-vgates.log` endet mit gültigen Stempeln.

**Urteil:** DoD der Lieferung bestätigt. Übergabe an die unabhängige Validierung.
Die ausstehenden Closure-Pflichten aus dem Erstbericht bleiben beim Planner.
