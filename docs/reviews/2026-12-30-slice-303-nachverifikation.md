# Nachverifikation von slice-303 am 30.12.2026

**Beide Lieferpunkte sind für den Einzelstand bestätigt.** V-1 und V-2 sind geschlossen. Für D4 liegt
auch der rote Nachweis zur Bestimmung des Stands beim Lesen vor.

**Gegenstand** ist die Nacharbeit zur Erstverifikation auf dem Zweig `slice-303` ab `5a043f04a` auf main.
Sie umfasst `ProcessStepEvaluation.kt`, `ProcessStepReadCausesTest.kt`, den Plan mit R3b, Sensoren,
Matrix und Stempel. Geprüft wurde der Stand vor der Zusammenführung mit slice-787.

**Rolle** Verifier · `.claude/agents/verifier.md` · GPT-6 (Codex) · 2026-12-30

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

## V-1 und Wirkung

`ProcessStepEvaluation.inputs` erzeugt das Budget innerhalb des Aufrufs für jede Sicht der Regel.
Die Auswertung am gespeicherten Objekt und am Kandidaten erhält es über denselben Parameter. Die
Lesungen beider Sichten fließen weiter in den gemeinsamen Beitrag ein. Die Felder eines Befehls
verwenden gemeinsam das einmal vor `commanded` erzeugte Budget. Das entspricht SPEC-340 Nr. 3 d)
letzter Absatz, SPEC-043 und SPEC-460 Nr. 11 sowie
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) und
[LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).

| R3b | Mit ruhender Beziehung | Ohne ruhende Beziehung | Grenze je Sicht |
|---|---|---|---|
| Schritte | Aufruf, Attribut und Wertlesung ergeben 3 | Aufruf und Attribut ergeben 2 | 3 |
| Eingabebytes | 1 am Objekt und je 8 an beiden Zielen ergeben 17 | 1 am Objekt und 8 am ersten Ziel ergeben 9 | 17 |
| Testuhr | 3 Schritte und Abschluss dauern 4 ms | 2 Schritte und Abschluss dauern 3 ms | 4 ms |

Die JUnit-Berichte zeigen vor der Korrektur bei der zweiten Sicht alle drei Fehler
`maxSteps`, `maxInputBytes` und `EVALUATION_TIMEOUT`. Die Stapel führen über `evaluateStep` auf
JDK 21 und 25 und in der getrennten Kandidatenprobe über `evaluateCandidate` auf JDK 21.
Nach der Korrektur bestehen alle 16 Fälle der Klasse auf beiden JDKs. Bei den drei Grenzwerten
prüft jeder neue Fall beide Eingänge, den ausbleibenden Treffer und die Urheber. Mit nur zwei
erlaubten Schritten meldet bereits der erste Aufruf am gespeicherten Objekt `maxSteps`.
Die Gegenprobe mit einem Budget je Befehlsfeld lässt den Befehl trotz 25 Eingabebytes bei einer
Grenze von 24 durch. Genau der Fall zum gemeinsamen Eingabebudget scheitert.

## V-2 und Audit

§3 nennt für R2 die Katalogübergabe bei Validierung und Berechnung sowie die direkte Prüfung des
Typfehlers durch `RuleChecker.check` mit zwei Snapshots. D2 verwendet im Kern den Relationsauslöser
ohne Standwahl und an den Handlern feste Kontexte. D3 prüft die neue Kennung bei Wirkung.
Die Aussage zur Abweisung nach erneuter Auswertung folgt aus `ProcessCommandStep.prepare`.
Dort erhält `commandContext` die gewählten Resultate vor dem Aufruf des Handlers.

Die D4-Gegenprobe ersetzte beim Lesen in `PostgresAuditChainStore.records` die gespeicherte
Paketversion durch die aktive Version. Der JUnit-Bericht zeigt am Vergleich des früheren Ereignisses
in `ValidierungDurchstichTest.kt` Zeile 337 für `process-request` Version 2 statt 1 bei identischer
`decisionId`. Der Paketwechsel liegt nach abgeschlossener Auswertung. Der Fehler der Laufhülle
beim Auswerten des roten Durchstichs ist vom fachlichen JUnit-Befund getrennt.

## Laufbelege und Übergabe

Der vollständige Lauf mit `make test`, `make contract-test`, `make integration-test`,
`make spec-abdeckung` und `make gates` endete mit Exit 0. Die Protokolle zeigen 626 bestandene
Vertragsfälle, 3955 geprüfte Formen je JDK und 4722 gekennzeichnete Fälle bei 579 Festlegungen
ohne Nachweis im Gesamtbestand. Die Fallliste führt die drei neuen Fälle mit PASS.
Die beiden Generatoren wurden übernommen, die drei Integrationen neu ausgeführt. Alle fünf Hashes
entsprechen den PASS-Stempeln. Nach Übernahme der Matrix und Stempel endete `make gates` erneut mit
Exit 0. `make stempel-check` nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel.

Kein offener Lieferbefund am Einzelstand. Der später integrierende Slice trägt den Abgleich
einschließlich R3b und R3/O6 nach §4. Die Closure prüft den integrierten Stand, führt die ausgelösten
E2E-Läufe aus und hält den Ausgang des Risikos aus §6 fest. Die Nachverifikation verwendete vorhandene
Laufbelege und startete keine E2E-Läufe.
