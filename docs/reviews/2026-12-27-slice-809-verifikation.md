# Verifikation von slice-809 am 27. Dezember 2026

**Rolle** Verifier · **Stand** `main` auf `82a61d70e` · **Basis** `1619049ea`

Die Lieferpunkte sind erfüllt. Die fachliche Prüfung ergibt keinen blockierenden Befund. Die Closure trägt noch
die Risikoausgänge, den Lerneintrag, die Beobachtungen, die Paarungen und die Laufbelege in den Plan ein.
Das [Review](2026-12-27-slice-809.md) und das [Nachreview](2026-12-27-slice-809-nachreview.md) liegen vor.
Zu F-1 schreibt die zweite Transaktion in `6c904236d` Mandant und Ereignis zwischen den Lesezugriffen.

## Plan, Entscheidungen und Gegenproben

Der Vergleich mit §1 bis §3 des Plans bestätigt die Abgrenzung. Die Prüfung meldet den fehlenden Satz beim
Lesen der Installation. Die Prüfung einer unbekannten Mandantenkette ergibt weiterhin `TENANT_UNKNOWN`.
Die elfte Portoperation liest über die bestehende Transaktion. Damit bleiben die Grenzen von
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) gewahrt.
Der Diff enthält zusätzlich die Prüfung des Befundtyps, die Sensorzuordnung in der
Harness-Übersicht und den Testaufbau für den Operator. Die Anleitungen erklären den Zugriff auf alle Zeilen,
den Befund ohne lesbare Kennung und das Vorgehen des Betreibers.

- **C1, C2** Fehlende Prüfpunkte verletzen PERS-CT-16, fehlende Bereichsprüfung PERS-CT-18. Der leere Kopf zählt
  beim Gegenversuch in PostgreSQL fälschlich mit. Das Double erzeugt beim Sperren keine leere Zeile.
- **C3–C5** Ohne Ereignisquelle fehlt die Liste, mit ICU-Sortierung steht contract-d vor contract-E, mit
  Typumwandlung scheitert der Adapter am Rohtext.
- **M1–M4** AVR-SC-04 erkennt den fehlenden Abgleich. Kopf und Prüfpunkt tragen je einzeln die Zuordnung. Die
  Einschränkung auf aktive Mandanten und das Auslassen gelöschter Mandanten fallen auf.
- **M5–M8** M5 und M6 verbinden zwei formwidrige und eine gültige Kennung mit einem Kettenbefund. Die Gegenproben
  treffen Reihenfolge, ungültige Form, Registerfehler und den Abgleich bei der Mandantenprüfung.
- **M9** Die zweite Lesesicht macht den Fall mit konkurrierender Änderung rot.
- **O1, O2** Fehlende Ausgabe der gültigen Kennung und Weitergabe der Fehlermeldung schlagen getrennt an. Erst der
  beschädigte Zustand in `82a61d70e` macht die Weitergabe des Rohtexts im Gegenversuch sichtbar.

Die Fallliste führt die neuen Prüfungen mit Festlegungskennungen. Die Matrix aus `make spec-abdeckung` meldet
4 312 Fälle mit Kennung, 599 Festlegungen ohne Nachweis und 0 Befunde. Die Protokolle des Implementers belegen
`make gates` und `make integration-test` mit gültigen Stempeln für alle fünf Integrationseinheiten.

## Eigene Läufe

| Target auf `82a61d70e` | Exit | Beleg |
|---|---|---|
| `make stempel-check` | 0 | Selbstprobe und Stempel gültig, alle Integrations- und Generatoreinheiten abgedeckt |
| `make e2e-embedded` | 0 | `durchstichTest`, sauberer Stand |
| `make keycloak-e2e-embedded` | 0 | `keycloakTest` und `ganzerWegTest`, beide auf sauberem Stand |
| `make e2e-report` | 2 | Skript-Exit 1 wegen offener Nachweise auf sauberem Stand |

Beim ersten Keycloak-Lauf lag das Nachreview im Arbeitsbaum. Der Bericht stoppte an der Prüfung des Stands.
Ich wiederholte beide Keycloak-Läufe und die Auswertung im sauberen Baum. Alle drei Laufnachweise nennen
`sauber=ja` und Exit 0.

## Offene Nachweise der E2E-Matrix

Die Slice-Abnahme verlangt nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b und
§2 des Plans die beiden E2E-Targets. Die zusätzliche
Auswertung nach `SPEC-283` Nr. 4 meldet bei 63 Anforderungen 49 fehlende Szenarionachweise, 317 Fälle ohne
Szenariokennung und zwei als unausgeführt geführte Fälle. Die Fallliste steht in `build/spec-abdeckung/faelle.tsv`,
die Zuordnung je Anforderung in `build/e2e-report/matrix.md`, die Ergebnisse in `build/e2e-report/berichte/`.

- In `AuditVerifierDurchstichTest` erscheinen M9 (neuer Mandant zwischen den Abfragen, SPEC-222), O1/O2
  (Installationsbefunde und Exit 2, SPEC-482) und der Vertragslauf (SPEC-482) als `ohne-szenario`.
  Die Fallliste liest SEC-13 (l) bei O1/O2 als Freitext. Die Zusammenführung der Teilfälle von SEC-13
  trägt `slice-766` in `wave-014-nachtraege-am-kern`. M9 und der Vertragslauf belegen technische Festlegungen.
- Die beiden Einträge `nicht-ausgefuehrt` betreffen `AuftragssperrfolgeDurchstichTest` mit angehaltenem
  Zielaufruf und mit Sperre nach der Auswahl. Die Zuordnung der Provisionierungsszenarien trägt `slice-710`.
- Die vollständige Matrix je Komposition bleibt bei `wave-007-kompositionen`, die Abnahme des
  Release-Nachweises bei `wave-008-release`.
