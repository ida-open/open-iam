# Verifikation zu Slice 307 — 2026-12-15

**Review-Art:** Verifikation gegen Definition of Done und Liefergrenzen.

**Gegenstand:** `slice-307`, veröffentlichte Basis `266e85fe7`, Implementer-Stand `31dac13bc`
und Prüfstand `8835458a6`. Der letzte Commit fügt den unabhängigen Reviewbericht hinzu.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-15.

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

- Slice 307 §1–3 und §5–7, [Review](2026-12-15-slice-307-review.md) und die Liefergrenze von Slice 306.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `SPEC-043`, `SPEC-186` Nr. 2, `SPEC-443` Nr. 3, `SPEC-460` Nr. 4–10, `SPEC-461` Nr. 2
  und `SPEC-542` Anm. 10 Nr. 6–7. `AGENTS.md` §3.8, §3.9 und §6.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Paketannahme | `RuleCheckerTest` beobachtet den Ergebnistyp, den Paketfehler und den Pfad der falschen Argumente. Der Modellleser hält die Liste erlaubter Operationen. |
| Gemeinsame Auswertung | `EvaluatorTest` und `ModelConditionMatrixTest` beobachten Textreihenfolge, Codepunktlänge, Teilstrings, literale Ersetzung und kanonische Werte. |
| Groß- und Kleinschreibung | Regel- und Policy-Fälle beobachten gebietsschemafreie Schreibweise und Unicode-Leerraum. Beide Wege verwenden `TextExpressions`. |
| Fehler | `EvaluatorTest` fordert `EVALUATION_ERROR` für negativen Beginn, vertauschte Intervallgrenzen und leeren Suchtext. Ein Grenzfall prüft UTF-8-Bytes. |
| PostgreSQL-Durchstich | `NeuberechnungTest` prüft Paketaktivierung, Auftrag, gleiches Intervall über die Textgrenze und unveränderte Objektversion bei fehlender Eingabe. E2E-Lauf offen. |
| Tags und Matrix | Die neuen und geänderten Fälle tragen Tags. Die nach dem Merge von `266e85fe7` erzeugte und committete Matrix hat null Formbefunde. |
| Doku und Umfang | Sensor-Index und Beschreibungen nennen die neuen Fälle. Die Zahlkonvertierung liegt weiter bei Slice 306. Plan und Diff halten den Textumfang ein. |

Der Quelltextabgleich bestätigt die geprüften Text- und Typzusagen. Die Unicode-Fälle unterscheiden
Codepunkte von UTF-16-Codeeinheiten und prüfen das exklusive Ende. Der Befund aus §6 ist damit auf
Unit-Ebene ausgeräumt. Die Closure hält den produktiven Lauf und den Risikoausgang fest.

## Laufbelege

- Der archivierte `make gates`-Lauf belegt Exit 0 auf `31dac13bc` mit 558 bestandenen Vertragsfällen und
  22 Modulen über oder auf ihrer Abdeckungsuntergrenze. Der Inhalt abgesehen vom Reviewbericht ist bytegleich.
- Die Prüflogs weisen für die Einheitsfälle aus Engine, Policy, Rules und Modell `PASS` auf JDK 21 und 25 aus.
  Die getrennte vorhandene Gegenprobe endet mit Exit 2. Die Codepunktlänge, kanonische Textform, Literalersetzung,
  Intervallabweisung und der Pakettyptest werden auf beiden JDKs beim gezielt abweichenden Stand rot.
- Das Integrationsarchiv führt fünf bestandene Integrations- und Generator-Einheiten. Drei Integrationen
  erzeugten ihre Stempel. Der Generator für die Persistenz lief als erfolgreiche Stichprobe.
- `make spec-abdeckung` meldet 2.106 Fälle mit Kennung und null Formbefunde. `git diff --check` ist grün.

- Der Verifier bestätigt auf `8835458a6` mit `make stempel-check` Exit 0 und gültige Integrations-
  und Generatorstempel. Der Lauf übernimmt 47 der 49 stempelbaren Einheiten und besteht zwei Stichproben.

## Ausstehende Closure-Belege

Der Diff enthält `referenzanwendung/src/durchstich/` und löst den Abschlusslauf nach `SPEC-542`
Anm. 10 Nr. 7 aus. Die Closure führt `make e2e-embedded` und `make keycloak-e2e-embedded` seriell auf
ihrem Lieferstand aus und verankert die beiden Exit-0-Belege mit Commit. Der geänderte Durchstichfall
gehört zum ersten Lauf. Der Verifier hat den Fall und seine Orakel am Quelltext geprüft.

Lerneintrag, Registerausgang und Risikoentscheidung gehören in §7. Die drei Paarungen prüft die Wellen-Closure.

## Verdikt

Die Quelltextprüfung und die archivierten Unit-Belege bestätigen die drei Lieferpunkte bis zur
produktiven Ausführung des Durchstichs. Die Closure verankert den PostgreSQL- und E2E-Beleg sowie das
Vollgate auf dem tatsächlichen Lieferstand vor dem Übergang nach `done/`.
