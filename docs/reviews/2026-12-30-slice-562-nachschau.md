# Review-Report: slice-562 — Nachschau — 2026-12-30

**Review-Art:** Unabhängige Nachschau zum Code-Review gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-562 ab `c329ab5252e225b9e4fe488e1c22a5902869a48a` auf `main`.
Die Nachschau betrifft die Änderungen seit dem Erstbericht auf dem Zweig `slice-562`.
Prüfstände des archivierten Zweigs vor der Zusammenführung sind

- Erstbericht bei `68ee71c73392a7b8273644b279c8dffb573378d6`,
- Korrekturen bei `bb5a83412c47e48910af0d8a4d5da9e2b24efe40`,
- beide Operandenfolgen und Gate-Lauf bei `c7af7c9436e5f3ea6556f218e8e8351225231b89`,
- Lieferung mit Matrix und Stempeln bei `0366d902fe862603cb0063ecd44c21e11ab41ee9`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-562 §§1 bis 4, besonders B1 bis B9, Erstbericht F-1 bis F-7 und Übergabe zur Nachschau vom 30.12.
  [Planreview](2026-12-25-slice-562-plan-review.md), [Parallelstart](2026-12-30-slice-562-plan-review-parallel.md),
  [Spec-Review](2026-12-25-spec-994-unbekannte-urheber-review.md) und Nachbarberichte zu slice-561 und slice-563.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) „eigener Adapter“,
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c).
  [Architektur](../../spec/architecture.md) ARC-004, ARC-072 und ARC-085 bis ARC-088.
  Schnitt zu slice-583, slice-616, slice-621, slice-622, slice-750, slice-792 und slice-793.
- [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 6 bis 8 und CNF-03,
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6,
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) Nr. 1 bis 3.
  Dazu [ADR-0021](../plan/adr/0021-workflow-engine.md), [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 17 bis 22.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-8 | MEDIUM | Ein eigener Adapter kann nach einem Konflikt weitere Lesungen und den Commit mit einer eigenen Ausnahme ohne Fehlercode abweisen. Der gemeinsame Vertragsfall meldet dann einen Fehler, weil er genau die Ausnahmefamilie der mitgelieferten Adapter verlangt. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) „eigener Adapter“, SPEC-299 Nr. 2 c), SPEC-441 Nr. 2 a), SPEC-446 Nr. 3 h) | `StandCauseConfirmationCases.kt` Z. 139, 147, 292, 298 · `oracle(read.exceptionOrNull() is IllegalStateException)` | nein, beide mitgelieferten Adapter werfen die erwartete Klasse | Vertragsfall verlangt engere Ausnahme als der Port |
| F-9 | MEDIUM | Im Rollenfall entsteht das unbekannte Attribut erst nach dem Schreiben von W. Verliert der Schreibweg das vorhandene `unknown` der früheren Wunschrolle, führt die Probe es vor der Bestätigung selbst wieder ein und kann trotzdem bestehen. | SPEC-994 Nr. 11 CNF-03 Z. 9074, [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Z. 251, B9, Schritt 18 Z. 275–282 | `ProzessHerkunftSpeicherTest.kt` Z. 114–115, 381–387, 403–407 · `composition.wechseln(expected, original)` vor `composition.bestaetigen(expected)` | nein, auch `ProcessStepReadCausesTest.kt` Z. 385–386 führt `unknown` nach W ein | Reihenfolge des Pflichtfalls weicht von der Festlegung ab |

### Ausgang je Erstbefund

- **F-1 behoben.** `ProcessStepReadCausesTest.kt` Z. 396–425 delegiert unverändert an den Speicher aus
  `EngineWorld.kt` Z. 53. `MemoryContracts.kt` Z. 47–48 bindet dessen Vertrag. Bei Wiederholung in beiden
  Reihenfolgen sind 1 und 2 je einmal und beim aktuellen Objekt genau einmal `null` beobachtet.
  `CandidateReadsTest.kt` Z. 53–57 beschränkt den lokalen Zähler auf aktuelle Lesungen.
- **F-2 behoben.** `MemoryStandCauseStore.kt` Z. 91–96 ruft vor der Schleife `tx.memory()` auf.
  `MemoryStores.kt` Z. 22 prüft dabei auch für eine leere Liste die offene Transaktion.
  Die Konflikte bei Vergleich, Trägeranlage und Objektanlage werden im Auftrag abgefangen.
  Der Test prüft leere und belegte Listen und die Rückkehr aus dem Auftrag. F-8 betrifft das Orakel.
- **F-3 behoben.** `StandCauseConfirmationCases.kt` Z. 160–199 vergleicht Anzahl und Menge. Nach der
  zweiten Bestätigung muss die Position allein V, F und G liefern, die Kante V und F. Die gemeinsame Abfrage
  läuft in beiden Reihenfolgen. Auch die Urheber samt Schreiber und die erneuerte Versionsgrenze sind geprüft.
- **F-4 behoben.** In derselben Datei Z. 213–261 ist der Anker bekannt. Der Nachbar allein bringt das Objekt
  zurück auf die erste Seite. Die unbestimmte Position bringt ihr Objekt auf die Seite nach dem Cursor.
  Nach der Bestätigung bleiben Wert und Historie erhalten und das Objekt fehlt in der Liste.
- **F-5 behoben.** `ProzessHerkunftSpeicherTest.kt` Z. 110–141, 466–485 und 547–559 vergleicht direkte Position
  und Ziel im selben Rollenausdruck. O liest 1 und 2 oder 2 und 1, N zweimal 2. Der Fall beobachtet bei O
  `CAUSES_MISSING` und keine Wirkung, bei N die neue Rolle samt K an der Kante. F-9 betrifft die Vorgeschichte.
- **F-6 behoben.** Dieselbe Datei Z. 144–185, 319–330, 381–417 und 562–572 führt den Objektbefehl aus.
  Für O ist der ausgerechnete Wert „projekt“ mit Eintragsversion 2 bei Ereignisversion 1 belegt.
  E fehlt am Zielträger und erreicht die Vorbereitung. Bestätigung ab 2 führt zur Zuweisung, ab 3 zur Abweisung.
- **F-7 behoben.** `StandCauseTimeTest.kt` Z. 22–44 prüft die gespeicherten Träger nach dem Commit.
  `StandCauseUpgradeIntegrationTest.kt` Z. 203–240 liest die Zeiten nach dem erneuten Upgrade über SQL.
  Kante, Zuweisung, Verknüpfung, Angebot und Schutz haben unterscheidbare Zeitpunkte.

### Prüfung der neuen Befunde

F-8 betrifft auch die Annahmen im selben neuen Vertragsfall zu Sperre und Versionsangabe in Z. 132 und 221.
Bei fehlender Sperre erzwingt er `IllegalStateException`, bei der Version an der Kante `IllegalArgumentException`.
Ein Adapter mit eigener `RuntimeException` ohne Code für diese Programmfehler erfüllt die fachliche Vorgabe.
Für die Abbruchprüfung trennt `AbortedTransactions.kt` Z. 25–40 Fehler des Falls von der Ausnahme des Adapters.
`ContractCases.kt` Z. 10–15 und 166–176 unterscheidet den Vertragsbruch und Programmfehler.
Der explizite Typ beim fremden Mandanten ist in SPEC-441 Nr. 2 g) (1) gesondert festgelegt.

F-9 betrifft den Grundfall mit und ohne Rückpfad. `objectPort.create` in Z. 373 legt eine reguläre Identität an.
W ersetzt die Abteilung in Z. 384–385. Erst Z. 406 bringt `unknown` an die Position. Die zeitliche Folge in
CNF-03 beginnt mit der unbekannten früheren Wunschrolle. Der gesonderte Fall zum ausgerechneten Eintrag
prüft eine andere Folge. Der Speichervertrag prüft die Ersatzmenge nach der Einrichtung separat.

### Prüfweg und Laufbelege

Die Suche in der [Spezifikation](../../spec/specification.md) umfasste `SPEC-441`, `SPEC-994`, `SPEC-457`,
`PERS-CT-28`, `PERS-CT-29`, `CNF-03`, `StandCauseStore`, `unknownSubjects`, `unknownStands`, `lockForConfirm`,
`confirmedFrom`, `confirmers`, `usedVersion`, `positionVersions`, `inputObjectVersion`, `CAUSES_CONFIRMATION`,
`IllegalStateException` und „Ausnahme ohne Fehlercode“. Gelesen wurden insbesondere SPEC-078, SPEC-299 Nr. 2,
SPEC-441 Nr. 2 a), g), 4 g) und 9, SPEC-446 Nr. 3 h), SPEC-401 Nr. 4 a), SPEC-402 Nr. 7 d), h) und j),
SPEC-403 Nr. 4, SPEC-457 Nr. 5 a) und SPEC-994 Nr. 1, 6 bis 8 und 11.

Eigene Archivkopie des Lieferstands. Beide Pfadlisten stimmen mit den Diffs überein. `git diff --check`
gegen die Basis blieb ohne Befund. Die Gegenbeispiele F-8 und F-9 folgen aus dem Codevergleich.
Die nachstehenden Läufe stammen vom Implementer. In der Nachschau lief kein weiterer Build.

- `r1-unit.txt` Z. 3–22 und 25–34 belegt die roten Varianten zur Versionsweitergabe, zum Abbruch,
  zum Verlust des ersten Bestätigenden, zur Suche und zur Zeitangabe auf beiden JDKs.
- `r1-pg.txt` Z. 3–13 und `r1-pg-parts.txt` Z. 3–7 belegen die Gegenproben auf PostgreSQL einschließlich
  Duplikaten, verlorener zweiter Bestätigung und um eine Nanosekunde verschobener Zeit am Link.
  `boundary` am Träger bleibt dort grün. `JdbcStandCauses.kt` Z. 72–75 bindet die Grenze aus dem Argument.
  Die Änderung an der SQL-Bindung scheitert laut `r1-pg-boundary.xml` Z. 7 an der Grenze der Position `name`.
- `r1-order.txt` Z. 3–14 zeigt auf JDK 21 und 25 für die Kürzung auf die erste oder letzte Version
  `OWN_ADVANTAGE_REJECTED` statt `CAUSES_MISSING`. Die weiteren Varianten verlieren E, verwerfen die zulässige
  Zuweisung bei Ereignisversion oder lassen die Abweisung bei Verwendung der neuesten Version entfallen.
- `r1-full.log` Z. 831, 893, 952 und 1027 weist die ausgeführten Verträge und Integrationen aus.
  `r1-final.log` Z. 1, 7, 14, 777–790, 891–892 und 951–953 belegt `make gates` und die Zusatzprüfungen mit Exit 0.
  Die Referenzfälle liefen auf beiden JDKs erneut. 637 Vertragsfälle und fünf Integrationseinheiten wurden
  übernommen. Die Fallbilanz, die Matrix und die Prozessprüfung melden keine Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine` | geprüft, ohne Befund an Zähler und Delegation |
| `blf/testing/blf-testing/src/testFixtures` | geprüft, ohne Befund an der Abbruchprüfung |
| `blf/testing/blf-testing/src/main` | geprüft, abgesehen von F-8 ohne Befund |
| `blf/testing/blf-testing/src/test` | geprüft, abgesehen von der Reihenfolge aus F-9 ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql` | geprüft, ohne Befund am Zeitvergleich |
| `referenzanwendung/src/test` | geprüft, abgesehen von F-9 ohne Befund |
| `harness`, `docs`, `stempel` | geprüft, ohne Befund am Nachtrag, den Sensoren und den Laufbelegen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Vertragsfall verlangt engere Ausnahme als der Port ·
Reihenfolge des Pflichtfalls weicht von der Festlegung ab

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-7 sind behoben. F-8 kann einen vertragskonformen Adapter ablehnen.
F-9 lässt im vorgeschriebenen Rollenfall den Verlust der unbekannten Herkunft beim Überschreiben unentdeckt.

**Übergabe:** F-8 und F-9 gehen an den Implementer. Die Klassen gehen in die Closure.
Die Verifikation prüft die Lieferung anschließend in eigenem Kontext.
