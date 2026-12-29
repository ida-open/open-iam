# Nachverifikation von slice-446 am 2026-12-29

**V-1 geschlossen.** Die vier beanstandeten Vertragskataloge reichen unerwartete Ausnahmen an die gemeinsame
Auswertung weiter. Die Lieferpunkte „Entscheidung“ und „Angleichung“ sind im Umfang von §1 bestätigt.

Geprüft im unabhängigen Verifier-Kontext ab `ba0d7988e` auf `main` bis einschließlich „Nachweise für Ausnahmen
in den Vertragskatalogen aktualisieren“ auf `slice-446`. Gegenstand dieser Runde sind der Nachtrag in §3,
die Änderungen seit der [Verifikation](2026-12-29-slice-446-verifikation.md) und die Laufbelege zu Nr. 4 und 8.
Maßgeblich sind `SPEC-087`, `SPEC-299` Nr. 2 c) und d) und die jeweiligen Orakel der Kataloge.

## Plan und Gegenproben

Der Testpatch in `red446v1` stimmt bytegenau mit dem Diff der Testquellen seit dem Erstbericht überein.
Der getrennte Lauf mit den bisherigen Verträgen endete laut `red446v1.log` mit Exit 2. Die JUnit-Berichte
für JDK 21 und 25 zeigen je drei rote Methoden in `EngineContractsTest` und `AdapterFailureTest`.
Die Gegenproben nutzen die öffentlichen Einstiege und prüfen das Ergebnis je Fall.

| Pfad | Beobachtung vor der Korrektur | Ergebnis der Nacharbeit |
|---|---|---|
| `MSG-CT-10`, `-12`, `-13`, `-14` | `verify liefert null` verdeckte auch Ausfälle der Transaktion. | `expectInvalid` wertet gezielt `MESSAGING_CONFIGURATION_INVALID` aus. Eine unerwartete Ausnahme oder ein Konflikt führt zu `FAIL` mit Klasse und Meldung, bei `-10` mit Teilvermerk. Beide Ausfallarten ergeben `ERROR` ohne Vermerk. |
| `MSG-CT-02`, `-13` | Der Ausfall der Transaktion bestand als erwarteter Versandfehler. Bei einer `IOException` fehlte die Ursache. | `publishFails` trennt den erwarteten Laufzeitfehler von Ausfällen. Die `IOException` erscheint als `FAIL` mit Meldung. |
| `OBS-CT-04` | Beim zweiten Abmelden blieb nur „das zweite unregister wirft“. | Die Ausnahme erreicht direkt den Bericht. Der Adapterfehler ergibt `FAIL`, der Transaktionsausfall `ERROR`. |
| `SRC-CT-02`, `-03`, `-04` | Die leere Grundmenge, der gestörte Leseaufruf und `fieldKeys` ergaben beim Transaktionsausfall `FAIL`. | `expectCode` behandelt nur den erwarteten fachlichen Code als Treffer. Beide Aufrufe von `fieldKeys` reichen Ausnahmen weiter. Der Teilvermerk für `-04` bleibt bei `FAIL` und entfällt bei `ERROR`. |
| `TGT-CT-06` | Ein Fehler des Schreibzählers führte zu `FAIL` wegen des leeren Zählers. Nach der Anlage bestand der Fall trotz Transaktionsausfall. | Beide Störungen ergeben `ERROR`. Eine verlorene Antwort per `IOException` lässt die Wiederholung mit dem festgehaltenen Nachweis bestehen. |

Beide Ausfallarten sind `TransactionFailed` mit `UNAVAILABLE` bzw. `OUTCOME_UNKNOWN`. Die Gegenproben betreffen
die vier genannten Kataloge. Sie ergeben keinen Einzelnachweis für alle weiteren Aufrufer von `expectCode`.
Die Abgrenzungen des Erstberichts gelten weiter. Insbesondere liegen die Löschanbindung bei slice-460 und
die Prüfung eigener Vorteile in Zielen bei slice-523.

## Sensoren und Übergabe

- Die JUnit-Berichte in `green446v1` zeigen auf beiden JDKs jeweils 19 und 3 bestandene Methoden der genannten
  Klassen ohne übersprungene Fälle. Die Fallliste führt die neuen Methoden mit den geprüften Kennungen.
  Sensorindex und Beschreibungen zu `make test` und `make contract-test` enthalten die geänderten Prüfungen.
- `green446v1.log` belegt `make test contract-test integration-test spec-abdeckung stempel-check gates`
  mit Exit 0. Beide Testkits liefen, 602 Vertragsfälle bestanden. Die Matrix nennt 4562 Fälle mit Kennung
  und null Formbefunde. Archiv, Persistenz und Keycloak liefen auf JDK 21. Beide DDL-Stempel wurden übernommen.
  Die Eingänge der zwölf geänderten Unit-Stempel und der drei Integrationsstempel stimmen mit dem Protokoll überein.
- Eigenes `make stempel-check` mit Exit 0 ohne Hinweis auf ungültige oder fehlende Integrations- oder
  Generatorstempel. `git diff --check` blieb ohne Befund.

**Keine offenen Verifikationsbefunde.** Übergabe an den Koordinator. Die Closure fährt `make e2e-embedded`
und `make keycloak-e2e-embedded` nacheinander auf dem Lieferstand. Der Planner ergänzt Stand und Exit je Lauf,
die Ausgänge der Risiken in §6, den Registerabgleich und den Lerneintrag. Die drei Paarungen prüft die Wellen-Closure.
