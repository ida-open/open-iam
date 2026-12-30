# Verifikation von slice-303 am 30.12.2026

**Gegenstand** ist der Lieferzweig `slice-303` ab `5a043f04a` auf main mit den Änderungen an
Regelkatalog, Auswertung, Prozesskern, Befehlen, Komposition, Fällen und Anleitungen bis einschließlich
der korrigierten Matrix und Stempel. Geprüft wurde der Stand vor der Nacharbeit zu V-1.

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

## Eingangs-Kontext

Slice-303 §§1 bis 6, Implementer-Übergabe, Review, Nacharbeit und Nachschau zu F-1 bis F-4,
`AGENTS.md` §§3 bis 6, `.claude/commands/implement-slice.md` Schritte 13 und 17 bis 22 sowie
`v7.0.0` · `regelwerk/modul-11-verification.md`. Maßgeblich sind
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
und [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz).
Gelesen wurden insbesondere SPEC-043, SPEC-123, SPEC-340 Nr. 3 d), SPEC-401 Nr. 3 und 4,
SPEC-456 Nr. 5, SPEC-457, SPEC-460 Nr. 10 und 11, SPEC-461, SPEC-462, SPEC-466 und SPEC-491 Nr. 2.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | Die zweite Sicht einer Aktion verbraucht das Restbudget der ersten. Zwei zulässige Durchläufe können den Schritt mit einem Budgetfehler oder Timeout beenden. | SPEC-340 Nr. 3 d) und SPEC-043 | `ProcessStepEvaluation.kt` · `val budget = stands.limits.budget()` in `inputs`, Zeilen 272, 283, 288 und 328 bis 331 | ja, R3a mit enger Grenze am Objekt und Kandidaten | Budget mehrerer Durchläufe zusammengezählt |
| V-2 | MEDIUM | §3 nennt für ganz R2 die Katalogübergabe und bei D2 eine Abweisung nach erneuter Auswertung. Der Typfall prüft direkt den Regelprüfer, der Kernfall der Abweisung läuft ohne Standwahl. | Plan §3, Schritt 17 | `RequestedActionTest.kt` Zeilen 92 bis 97, `ProcessRuleAuditTest.kt` Zeilen 102 bis 117 | ja, Aufrufwege der Fälle | Plan nennt mehr als der Fall prüft |

**V-1 lässt sich am Aufbau von R3a nachrechnen.** Bei ruhender Beziehung `member` liefert
`exists(attr("name", MEMBER))` mit Ziel den Wert wahr und ohne Ziel falsch. Die Aktion hat damit keinen
Treffer. Bei `maxSteps = 3` kosten Aufruf, Attributknoten und Wertlesung im ersten Durchlauf drei Schritte.
Der zweite benötigt zwei. Schon sein Aufruf trifft in `ExpressionBudget.step` auf `steps >= maxSteps`.
`start` setzt den Zeitbeginn, `finish` speichert die verbrauchte Zeit. Schritte, Eingabebytes und Zeit
bleiben über die Sichten erhalten. Die getrennten Budgets der Pfadvorbereitung ändern daran nichts.
Das ist ein Befund aus dem Code und der Schrittzählung. Der bisherige R3a-Lauf nutzt Standardgrenzen.
Die Nachverifikation benötigt den roten und grünen Grenzfall an beiden Eingängen. Die Felder eines
einzelnen Befehls teilen nach SPEC-460 Nr. 11 weiterhin ein Budget. Für Validierungen unterscheidet
bereits slice-302 S4 die beiden Durchläufe.

**Zu V-2** führt der Katalog bei der Übergabe denselben `RuleChecker.check` aus. Der Fall zum falschen
Typ erreicht ihn mit zwei Snapshots direkt. D2 übergibt den Handlern feste Einträge und verwendet im
Kern `Trigger.RELATION`. Bei Standwahl übergibt `ProcessCommandStep.prepare` die Resultate des gewählten
Kandidaten auch vor einer Abweisung. Der tatsächliche Test der neuen Kennung in D3 führt zur Wirkung.

## Lieferpunkte und Entscheidungen

**Wirkung ist wegen V-1 offen.** Die korrekte Verzweigung ist sicherheitskritisch, weil ein Prozess nach dem
Regelschritt unter anderem eine Zuweisung beenden kann. Ein fehlerhafter Abbruch kann den Entzug verhindern.

- R1 und R2 prüfen Aktionsnamen der Längen 1 und 64, den leeren, fehlenden, zu langen oder ungültigen
  Namen, eine zweite Wirkung, den Typ von `when`, die unzulässige Verwendung eines pseudonymisierten
  Attributs sowie Wirkung und Auslösertyp am Schritt. `RulePackageReader.rule` und `RuleChecker` wahren
  die geschlossene Ausdruckssprache nach [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md).
  Die Budgetbindung aus dieser Entscheidung bleibt von V-1 betroffen.
- R3 hält für wahr, falsch, fehlenden Wert und fehlende Bedingung die Folge wahr, falsch, falsch, wahr.
  Der Vergleich vor dem Befehl umfasst Fachdaten, Aufträge, Outbox und Audit. Schritt und Resultat
  ändern sich an der Instanz. R3a prüft die vier Kombinationen der beiden Sichten und den Beitrag des
  gelesenen Ziels. Die Komposition übergibt die Ruhenssicht auch an die Validierungen.
- Die Prozessführung bleibt im Kern nach [ADR-0021](../plan/adr/0021-workflow-engine.md). Die Auswertung
  läuft in der Transaktion des Aufrufers nach
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md). Der Handler führt die Fachänderung aus.

**Audit ist im Code für die gebauten Handler umgesetzt.** Dieser Punkt ist korrektheitskritisch, weil falsche
Kennungen die Nachvollziehbarkeit einer gewährten oder abgewiesenen Änderung verfälschen.

- D1 bis D3 folgen SPEC-401 Nr. 3 a). `commandContext` erhält die Resultate aus `ProcessStandwahl.taken`
  oder `chosen.results`. Die Schritte vor dem Befehl bleiben in Wegfolge. Bei einem vorgegebenen Resultat
  ohne Entscheidung fehlen Kennung und Treffer. Der Test zur erneuten Wahl bei unbestimmtem N vergleicht
  die neu ermittelte Kennung von O mit Instanz, Kontext und Eintrag.
- `EvaluatedStands.entries` ordnet die Einträge mit Prüfungen und Modell nach Paket und Version.
  `ProcessCommandChecks` und `AssignmentGate.event` geben die Einträge an die Ereignisse weiter.
  Die Fälle prüfen beide Ereignisse beim Relationswechsel, Zuweisung und Ende, die eigene Aktion eines
  Wächters, zwei abgewiesene Versuche bei Validierung und das sofortige Scheitern bei eigenem Vorteil.
- D4 prüft bei Ausführung des Befehls Modell, zwei Validierungspakete, Prozesspaket und die Kennung.
  Nach Veröffentlichung der zweiten Version vergleicht der Fall die früheren Auditzeilen und das
  Befehlsereignis mit dem ersten Stand. Der Wechsel findet nach abgeschlossener Auswertung statt.

## Belege und Grenzen

Die vorhandenen Protokolle enthalten für den geprüften Stand `make gates` mit Exit 0, 53 übernommene
Testeinheiten, 626 bestandene Vertragsfälle, 3955 geprüfte Formen je JDK, keine Unterschreitung der
Abdeckungsgrenzen und keine Befunde der Umzugsbilanz. `make stempel-check` nennt keine Integrations-
oder Generatoreinheit ohne gültigen Stempel. Die fünf Hashes des Integrationslaufs stimmen mit den
PASS-Stempeln überein ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).

`make spec-abdeckung` meldet 4719 gekennzeichnete Fälle, 579 Festlegungen ohne Nachweis und keine
Formbefunde. Die Fallliste führt D4 mit der Anforderung ohne Kriterium. Die Matrix lässt den Grenzfall
offen ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)).
Die Nachschau hat F-1 bis F-4 geschlossen. Die Anleitungen trennen die maßgebliche Entscheidung im
Audit von der Instanzansicht und der ausbleibenden Übernahme bei Abweisung.

Die negativen Unit-Läufe zeigen Fehler der Namens-, Typ- und Wirkungsprüfung, des fehlenden Werts,
der Schreibfreiheit und der zweiten Sicht sowie ausgelassene, gefilterte oder falsch gewählte Einträge.
Die JUnit-Berichte der Nacharbeit trennen den falschen Treffer ohne Kennung von der alten Kennung im
Kontext und der alten Kennung allein im Eintrag. Der vorgezogene eingebettete Lauf des Implementers
bestand mit 419 Fällen und Exit 0. Die beiden roten Durchstiche treffen den fehlenden Eintrag und den
fälschlichen Treffer. Für die zusätzliche D4-Mutation zur Bestimmung des Stands beim Lesen liegt in den
übergebenen Protokollen kein gesondertes Rot vor. Die Verifikation hat keine E2E-Läufe gestartet.

## Verdikt und Übergabe

**DoD nicht bestätigt.** V-1 und V-2 gehen an den Implementer. Die Nachverifikation prüft die Korrekturen,
die Reichweite der Gegenproben und die Laufbelege am neuen Stand.

Die Abgrenzungen aus slice-302, slice-566, slice-635 und slice-696 bleiben gewahrt. Der mittelbare
Pfad über berechnete Attribute liegt bei slice-643, die Entstehung des Resultats im Zweifel bei
slice-648 und slice-790 Z11. Weitere Grenzen in §§1 und 3 sind die externe Erklärung, Prozessausdrücke
mit `result`, die Vorschau, das Modell beim Beenden und die noch ausstehenden Handler und Activities.
R3/O6 und die Zusammenführung nach §4 trägt der später integrierende Slice. Die Probe im getrennten
Arbeitsbaum zählt dafür nicht als Abnahme.

An der Closure bleiben die Gates auf main, die E2E-Läufe nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md), die Ablage der
Berichte, der Lerneintrag, das Register und der Ausgang des Wachstumsrisikos aus §6 offen.
Die Wellen-Closure prüft die drei Paarungen.
