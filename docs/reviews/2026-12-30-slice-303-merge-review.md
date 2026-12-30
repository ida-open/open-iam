# Review-Report: slice-303 und slice-787 — Zusammenführung — 2026-12-30

**Review-Art:** Code, Zusammenführung gemäß §4 beider Pläne.

**Gegenstand:** Der gemeinsame Stand auf Basis von `170e47c9a` auf main umfasst die Änderungen beider Zweige
an den in §3 genannten Dateien. Die gemeinsame Probe steht in `ProcessOriginalPseudonymTest.kt` und
`ProcessPseudonymKernelWorld.kt`. Das Review umfasst die Übergänge zwischen den beiden Lieferungen und die
Auflösung der Überschneidungen. Die Nachschauen und Nachverifikationen der Einzelstände liegen getrennt vor.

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

- slice-303 und slice-787, §§1 bis 4, gemeinsames Planreview vom 29.12.2026, Einzelreviews und Korrekturen
  einschließlich der Nachschauen und Nachverifikationen beider Slices. Abgleich mit slice-448, slice-740,
  slice-788, slice-789 und den offenen Plänen zu ARC-004 und ARC-061 (slice-616, -621, -622, -699, -750).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler). ARC-004 und ARC-061.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md), [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) im geltenden Umfang,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) und
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) im geltenden
  Umfang.
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 18 bis 21.

## Findings

Keine Befunde am zusammengeführten Quellcode.

### Festlegungen und Übergänge

Gesucht wurden die Kennungen und die Begriffe `REQUEST_ACTION`, `EVALUATE_RULE`, `evaluatedAttributes`,
`evaluateRecorded`, `Ausgewertete Regeln`, `PROCESS_STEP_SELECTION`, `REG-E2E-013` und `PSEUDO-E2E-024`.
Gelesen wurden insbesondere SPEC-043, SPEC-123 a) bis c) zu den Auswertungen, SPEC-238 Nr. 1, SPEC-340 Nr. 3 d),
SPEC-401 Nr. 3 a) und Nr. 4 a) bis e), SPEC-457 Nr. 5 a) und Nr. 6 h), SPEC-461 Nr. 4 und 6, SPEC-462 Nr. 3 und 4,
der Prozessteil von REG-E2E-013 und PSEUDO-E2E-024 (f). Die Festlegungen zum gemeinsamen Fall stimmen überein.

Die bei der Wiederholung auf O ausgewerteten direkten Positionen erreichen über `CandidateSubject` beide
Pfadsichten. Für gespeicherte Eingaben reicht `RecordedFieldInputs` die Herkunft an `evaluateRecorded` weiter.
Ein Pfadziel behält in beiden Fällen die gespeicherte Form. `conditions` lässt jede Sicht mit eigenem Budget
auswerten. Die Felder des Befehls teilen weiter ein Budget. Lesungen beider Sichten fließen in das Ergebnis ein.

Bei einem Wegwechsel nach eigenem Vorteil erhält die Instanz den Zweig von O. Erst die Vorbereitung des
nächsten wirksamen Befehls übergibt die dafür gewählten Resultate an `commandContext`. Die neue Kennung und
die Trefferliste im Audit folgen diesen Resultaten. Abweisungen am Handler erhalten dieselben Kontextfelder.

### Gemeinsamer Fall R3/O6

Der Fall „nur die wirksame Aktion aus dem Vergleich auf O steht am Befehl“ vergleicht den aus der ersten
Eigenschreibung neu ermittelten Wert mit dem vor dem Schlüsselwechsel angelegten Partner. Beim gleichen
Wert stimmen beide Unicode-Schreibweisen überein. Bei anderem Wert und aktiver Beziehung trifft nur N.
Bei aktiver Beziehung führt N zum eigenen Vorteil und O zur Notiz. Bei ruhender Beziehung fehlt der
Partner in der zweiten Sicht. Beide Kandidaten führen zur Notiz. Bei Ausfall des Schlüsselabrufs bleiben
Wirkung und Versuchszähler unverändert. Beim Wegwechsel steht allein die Auswahl im Audit. Beim folgenden
Objektbefehl stimmen Kennung, Paketstand und Treffer mit der maßgeblichen Entscheidung überein.

Die JUnit-Berichte des unveränderten gemeinsamen Falls sind auf JDK 21 und 25 grün. Die Gegenproben
wurden am jeweiligen fachlichen Fehler im JUnit-Bericht abgelesen.

| Eingriff | Ausgang im gemeinsamen Fall |
|---|---|
| Resultat von N am Handler | Die Kennung am Ereignis weicht von der Kennung des auf O festgehaltenen Ergebnisses ab. |
| Allein die erste Pfadsicht | Bei ruhender Beziehung erscheint N anstelle von O als Grundlage des Ergebnisses. |
| Ausfall der Formen als Ungleichheit | Die Instanz wechselt mit einem Versuch in `FAILED`. Erwartet wird `RUNNING` mit einer Verschiebung und keinem Versuch. |
| Wert von N im Evaluator | Nach Ende des Schlüsselausfalls scheitert die Instanz in `behalten` mit einem Versuch. Erwartet wird der Wegwechsel zu `beenden` ohne gezählten Versuch. |

Die zusätzliche Mutation am gemeinsamen Formenabruf scheitert bereits bei der Herkunft der ersten Schreibung
(`"inputs" in origin("secret")`). Sie belegt diesen früheren Schritt. Der Befund zum N-Wert im Vergleich
stammt ausschließlich aus der getrennten Mutation im Evaluator.

### Bindung und Prüfstand

`Basiskomposition` übergibt die Ruhenssicht und die befristete Quelle `ruleForms` an dieselbe
`ProcessStepEvaluation`. Diese bindet die Auswertung und `samePseudonym` an die Standwahl. Die Auswahl
verwendet `forms`. Der Tresorlauf und der Regelvergleich erhalten denselben Tresor. Schreibpfad und
Weitergabe der Unterbrechung in `PseudonymKeyWork` entsprechen dem Stand von main.

Der Vergleich der Portsignaturen mit den Änderungen beider Zweige ergab dieselbe Zeilenmenge mit denselben
Häufigkeiten. Bei der Übernahme der JVM-Sollformen bleiben beide Aufrufe aus `commandContext` und die
neue Form von `ProcessStandwahl.recording` erhalten. Die Ortsregel verlangt die einzelne Kante
von `ProcessKernel$commands$3` nach `insertInstance`. Am Hauptkonstruktor von `Basiskomposition` ändern
beide Zweige denselben Eintrag. Der erste Vergleich mit `make process-proof-check` meldet allein dort
eine Abweichung. Für den gemeinsamen Stand bleibt der Abgleich der gebauten Formen beider JDKs vor der
Übernahme des Sollwerts offen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-catalog` | R1 und R2 am Katalog geprüft, ohne Befund |
| `blf/domain/blf-model` | Wirkungsform geprüft, ohne Befund |
| `blf/core/blf-rules` | Typ und Zulassung geprüft, ohne Befund |
| `blf/ports/blf-api` | Kontext und Herkunft geprüft, ohne Befund |
| `blf/core/blf-engine` | Pfade, Budgets, Herkunft und Vergleich geprüft, ohne Befund |
| `blf/core/blf-process` | Standwahl, Aufzeichnung, Kandidatenbindung und Audit geprüft, ohne Befund |
| `blf/core/blf-security` | Befristung beim Regelvergleich und Trennung der Auswahl geprüft, ohne Befund |
| `blf/testing/blf-testing` | R3/O6, R3a und R3b sowie Übergabe an den Handler geprüft, ohne Befund |
| `iam/application/open-iam-access` | Übernahme der Auswertungen geprüft, ohne Befund |
| `referenzanwendung/src/main` | Vereinigung der Bindungen geprüft, ohne Befund |
| `referenzanwendung/src/durchstich` | Erhalt der Fälle für D4, O14 und der Sperrfolge geprüft, ohne Befund |
| `tools/repo/ports` | Zusammengeführte Signaturen geprüft, ohne Befund |
| `tools/repo/process-proof` | Auflösung der Kanten im Quellstand geprüft, ohne Befund |
| `harness` | Sensorzeilen geprüft, ohne Befund |
| `harness/sensors` | Beschreibung beider Fallgruppen geprüft, ohne Befund |
| `docs/plan/planning` | Aufteilung und gemeinsamer Fall geprüft, ohne Befund |
| `spec` | Abgleich der Festlegungen zum gemeinsamen Fall geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** Kein Befund am Quellcode. Die abschließende Prüfung der gemeinsamen Laufbelege steht aus.

**Übergabe:** Der Implementer übergibt den Stand mit bestätigten JVM-Formen für beide JDKs, Matrix und Stempeln
sowie den Belegen für die gemeinsamen Tests, Integration, `make gates` und `make e2e-embedded` zur Nachschau.
Der Verifier beurteilt die Lieferpunkte separat. Die E2E-Abschlussläufe und deren Aufnahme in §7 liegen
bei der Closure.
