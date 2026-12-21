# Verifikationsbericht · slice-308 · 2026-12-21

**Prüf-Art:** unabhängige DoD- und Spezifikationsprüfung gemäß `.claude/agents/verifier.md` und
`v7.0.0` · `regelwerk/modul-11-verification.md`.

**Prüfstand:** `599612565c05086700968e2e2e8ca3377ede21a3`; Produktbasis `43a88e2c2`.
Unveränderter Quellarchivstand, erzeugte Testberichte und separat eingefrorene Klassen der tatsächlich
gebauten Hauptartefakte. Die späteren gemeinsamen Integrations- und Closure-Läufe sind fällig.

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

**Maßstab:** slice-308 §1–§5, SPEC-186, SPEC-460 Nr. 1–11, SPEC-043, SPEC-253 Nr. 2, SPEC-383 Nr. 2 a),
SPEC-401 Nr. 1 e), SPEC-457 Nr. 5, [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
[ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md),
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).

## Tatsächlich gelesene Nachweise

Der vorherige vollständige Lauf auf `43a88e2c2` meldet 592 Vertragsfälle, fünf Integrationseinheiten,
2963 Fälle mit Kennung, null Formbefunde und gültigen Gate-Marker. Erzeugte Matrix und Stempel liegen in
`f1548c19e`. Die Korrektur der fünf Reviewbefunde liegt in `599612565`; `make docs-check-host solid-check test`
war grün, die jeweils tatsächlich erzeugten Stempel und XML-Berichte werden am aktuellen Stand gehalten.
Die vorliegenden Sensorlogs sind `/tmp/308-full-gates.log` und `/tmp/308-review-corrections.log`.

| Testklasse | `test` | `testJdk25` |
|---|---:|---:|
| CollectionDateExpressionsTest | 5/5 | 5/5 |
| RulePackageReaderTest | 16/16 | 16/16 |
| RuleCheckerTest | 22/22 | 22/22 |
| ModelExpressionTypesTest | 9/9 | 9/9 |
| ModelExpressionValuesTest | 9/9 | 9/9 |
| ModelCaseRecordsTest | 13/13 | 13/13 |
| MutationConditionReaderTest | 17/17 | 17/17 |
| EvaluatorPositionObservationTest | 6/6 | 6/6 |
| ObjectCommandLiteralUpdateTest | 1/1 | 1/1 |
| ObjectProcessObjectCommandsTest | 18/18 | 18/18 |
| ModelPathDecisionTest | 29/29 | 29/29 |
| ProcessOwnWritesTest | 9/9 | 9/9 |
| HistoryOriginProofTest | 5/5 | 5/5 |
| CandidateOriginStructureTest | 3/3 | 3/3 |

Die XML-Summen enthalten null Fehler und null übersprungene Fälle. Die Klassenaufzeichnungen sind in
`/tmp/verify-308-599612565-artifacts/` als unveränderte Klassen und mit dem gepinnten JDK21 gelesene
Disassemblierungen gesichert. SHA-256 der Datei `classes.sha256`:
`3e41c27c4cade2e0e3f08ca0a7b5b103d7a3dd7936f078d99e31778d5e43336a`.
Quelle und Klassenform sind unabhängig gegen die tatsächlichen Verbraucher gelesen. Die Klassenhashes
bezeichnen die untersuchte lokale Artefaktkopie. Der im Prüfbericht begründete endgültige gemeinsame
Lieferstand erhält seine eigene reale Prüfbasis.

## Lieferpunkte und unmittelbare Orakel

| Lieferpunkt | Tatsächliche Bindung und Beobachtung | Stand |
|---|---|---|
| Typprüfung und Namensform | Gemeinsamer Reader, acht Elementarten einschließlich typisierter leerer Liste, registrierte Skalar-/Enum-Domäne und Typen der echten Regel- und Policy-Funktionen; korrekte Paketfehlerpfade, gewöhnliche checkCandidate-Fallpaare. | Unit-/Vertragsbelege grün; die speziellen sechs Kausalaussagen gesondert beurteilt. |
| Auswertung | Zwei reguläre Auswertungspfade verwenden dieselben Sammlungs- und UTC-Funktionen. Leere/fehlende Werte, Wertgleichheit und Reihenfolge, vollendete Einheiten, normale Form-/Grenzfälle, Handler mit neu gelesenen drei typisierten Werten. | Unit-/Vertragsbelege grün; gemeinsamer Lieferstand noch fällig. |
| Durchstich/Policy | Tatsächliche PG-Träger mit gespeicherten Werten der leeren, mehrfachen, erneut berechneten Sammlung, Datumsausgabe und produktiver UTC-Zeitbedingung. | Code und konkrete Assertions nachvollzogen; tatsächliche Closure-Ausführung fällig. |

Das interne Sammlungsmodell bewahrt seinen Elementtyp und die kanonischen Einzelwerte. Die verwendeten
Portausgaben führen allein die weiterhin zugelassenen portablen Objektwerte. Die gemeinsame Funktion
ordnet die acht Typen gemäß ihrer deklarierten Ordnung und vergleicht Zahlen nach Wert. Sie erhält bei der
Deduplikation das erste Vorkommen. Der Reader lehnt ungültige Textform und Elementform regulär ab. Die
neuen Datumsausdrücke folgen der geprüften Einheiten- und Typrelation und rechnen in UTC. Der direkte
Handlerträger beobachtet die gewöhnliche tatsächliche Auswertung, den gebundenen Handler, APPLIED und
anschließend den gespeicherten DATE-, DATETIME- und ENUM-Wert. Bestehende Fälle für die abgewiesene
schemafremde Konstante erhalten die geschuldete Paketfehlerform.

## Sechs ausdrücklich geschuldete Kausalaussagen

Die vier Datenintegritäts-/Korrektheits- und Sicherheitszusagen zur Domäne und zur echten Datensatzwertbindung
sowie die beiden fachlichen Namensformzusagen betreffen tatsächliche, geschützte Entscheidungsausgänge.
Die Domänenprüfung und Feldübermittlung sind hier sicherheitskritisch, weil ein falscher Modellwert eine
Berechtigungsentscheidung verfälschen kann. Die Namensform ist korrektheitskritisch, weil die Sprache zulässige
fachliche Daten sonst fehlerhaft abweisen kann. Die bisherige ausdrückliche Nachweisform in §2 bleibt bis zum
wirklichen Kausalbeleg und seiner verbindlichen Annahme abnahmebindend.

| Kausalaussage | Unabhängig gelesene konstruktive lokale Relation am wirklichen Artefakt | Reguläres Orakel |
|---|---|---|
| N1 · Attribut-/Quellname | Der Reader bindet die quellabhängige Namensform an den tatsächlich gelesenen Knoten; der frühere engere Name bleibt eigene Kennungssprache. | Gültige fachliche Namen je Quelle, unzulässige Form mit exaktem Pfad und ergänzende reine kontrastive Namensklassifikation. |
| N2 · Wirkungsattribut | Der wirkliche Reader bindet die Attributnamensform an das Wirkungsziel; die Wirkung enthält den gelesenen Wert. | Regulärer Paketfall mit gelesener camelCase-Kennung, exakter Formfehler und ergänzende reine Namensklassifikation. |
| D · ENUM-Datensatzdomäne | Die eine RecordFields-Tabelle liefert den Typ-Snapshot; die Typrelation bindet konkrete Art/Felddomäne und vollständige Werteliste. Die tatsächlich gebaute Vergleichsfunktion verlangt Zugehörigkeit zur gebundenen Domäne. | Übliche Modellannahme/-abweisung am Vergleichsknoten und ergänzende vollständige endliche Domänentabelle je Datensatzart. |
| F1 · state | Geltende Datensatzart und Kennung binden den realen Datensatz; seine Felder sind Teil der normalen Prüffallanfrage. Die Auswertung liest genau den dort benannten deklarierten Einzelwert. | Gleicher und anderer gespeicherter Testdatensatzwert; ergänzend normaler fehlender Wert und gewöhnliche falsche Test-Erwartung mit tatsächlichem fachlichem Ergebnis und `passed=false`. |
| F2 · offerId | Dieselbe vollständige Feldwertrelation, mit dem deklarierten UUID-Typ. | Wie F1 am eigenen tatsächlichen Feld und Typ. |
| F3 · relationTypeId | Dieselbe vollständige Feldwertrelation, mit dem deklarierten TEXT-Typ. | Wie F1 am eigenen tatsächlichen Feld und Typ. |

Die unabhängige Strukturlesung der tatsächlichen Hauptklassen bestätigt die konkreten Reader-Aufrufe und
Feld-/Domänenverknüpfungen. `RecordFields` enthält eine feste vollständige Zuordnung der Felder je Art und
liefert denselben Typ-Snapshot, den die gebundene Modellprüfung verwendet. Die Domänenrelation prüft die
Bindung der konkreten Eigenschaft und die Zugehörigkeit aller literalen Werte. Das gewöhnliche Prüffallmodell
bindet seinen Datensatz über Art und ID, führt die Felder in `Resource` und nutzt dieselbe Deklaration für die
fachliche Wertlesung. Das Modellprüfergebnis enthält den tatsächlichen fachlichen Ausgang, die Erwartung und
ihre Gleichheit als Status. Die reinen Namensklassifikationen, die vollständige endliche Domänentabelle und
je Feld die fehlende/abweichende Eingabe sowie falsche Prüffall-Erwartung sind als konkrete Ergänzungen im
selben Slice beauftragt. Deren tatsächliche Ausführung und der abschließende unabhängige Deltaabgleich
bleiben Voraussetzung für ein endgültiges Verdikt der konstruktiven Nachweisform.

## Erhaltung früherer zugelassener Nachweise

slice-377 · [Schlussverifikation](2026-12-21-slice-377-schlussverifikation-r2.md).
Die Relationsauflösung `ModelPath` und die Buchungsorte der gespeicherten und vorgeschlagenen Beziehungen
sind im Diff unverändert. Die tatsächlich gebaute `ModelEvaluation` bindet weiterhin den Graphen und seine
eigene Schrittbuchung, der reguläre Port erzeugt weiterhin seine Evaluation. Die bisherigen regulären
Port-/Graphfälle bestehen auf beiden JDKs. Die neue gemeinsame Listenfunktion trägt die Listengrößenbuchung
über den bestehenden Evaluation-Callback. Die frühere Invariante für gespeicherte/vorgeschlagene
Relationsvorkommen bleibt am geprüften Stand nachvollziehbar und in den XML-Berichten grün.

slice-545 · [Abschlussverifikation](2026-12-21-slice-545-adr-0146-abschlussverifikation.md).
Die neue interne Wertform bleibt innerhalb desselben Auswertungsaufrufs. `evaluateCandidate` übernimmt
weiterhin den Wert, dieselben tatsächlich gelesenen Positionen und Wegbezüge aus der gebundenen Auswertung.
Neue Literalformen führen keine Leseposition; normale neue Operatorfälle behalten ihre tatsächlichen
Nachweise. Die bisherige geschlossene Herkunftsrelation und der geprüfte Vorbereitungskreis bleiben durch
die vorhandenen unveränderten Produktträger und die tatsächlich grünen Struktur-/Herkunfts-/Positionsfälle
getragen. Der reguläre PostgreSQL-Fall der angenommenen Fitness bleibt am endgültigen Lieferstand erforderlich.

Der zu integrierende Reader-Bezug von 289 (tatsächliche gebaute Quellen- und Verbraucherform) ist beim
letzten Main-Merge von 308 erneut abzugleichen und unabhängig zu bestätigen. Alle betroffenen tatsächlichen
Sensorzeilen und Matrix-/Stempel-/E2E-Belege bleiben am späteren gemeinsamen Stand fällig.

## DoD-Status und Übergabe

Keine bestätigte neue fachliche Produktabweichung am geprüften Stand. Die vorherigen fünf Reviewbefunde
sind am regulären Testkorrekturstand sachlich adressiert. Die speziellen Namens- und G1-Kausalpflichten
haben eine konkrete konstruktive Belegkette; die beauftragten sechs ergänzenden gewöhnlichen Orakel und
ihre unabhängige Nachverifikation sind noch offen. Gegebenenfalls ist ihre ausdrücklich bindende technische
Nachweisform nach vollständig positiver tatsächlicher Beurteilung gemeinsam zu prüfen und anzunehmen.

Die fachliche Closure setzt die gemeinsame Integration, den reellen PG-/Keycloak-E2E-Nachweis, gültige
Integrations-/Generatorstempel, erneuerte Matrix, Bericht und die Closure-Notiz mit §6-Risikofolgen und
Beobachtungsbelegen voraus. Der restliche Slice- und Wellenzyklus bleibt nach den geschriebenen Bedingungen.
