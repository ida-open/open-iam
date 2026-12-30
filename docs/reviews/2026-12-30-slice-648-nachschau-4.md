# Review-Report: slice-648 — vierte Nachschau vom 2026-12-30

**Review-Art:** Unabhängiges Code-Review der Korrektur von F-9, der Ergänzung zu Z3 und des Prozessnachweises.

**Gegenstand:** slice-648, Basis `fd878a861` auf `main`, eigener Archivabzug bis einschließlich
„Bestätigte Stempel und Abdeckungsmatrix für getrennte Wege und gleiche Ziele übernehmen“.
Gegenüber der dritten Nachschau ändern sich `OpenRoutes.kt`, `OpenRevocations.kt`,
`ProcessRevocationTest.kt`, der Plan, der Sensorindex, die Sensorbeschreibungen zu Test und
Prozessnachweis, `soll.tsv` des Prozessnachweises, die Abdeckungsmatrix und die Stempel.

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

- Erstbericht und drei Nachschauen zu slice-648, vierte Übergabe, Plan von slice-648,
  besonders Z3, Z7, Z16 und Z17.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004, ARC-086, ARC-087, SEC-53, SPEC-401
  Nr. 4 a) (5), e) und f),
  SPEC-462 Nr. 3, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md).
- `AGENTS.md`, `.claude/agents/reviewer.md`, `.claude/commands/implement-slice.md`,
  `harness/README.md` und die Beschreibungen von `make test` und `make process-proof-check`.

## Ausgang der bisherigen Befunde

| ID | Ausgang | Nachschau |
|---|---|---|
| F-9 | geschlossen | Bei `wahl` fehlt die Regel `zusatz` auf allen ankommenden Wegen. `OpenRevocations.decide` liefert eine leere Menge für `then`. `extend` gibt `otherwise` an `entzug` weiter. Der neue Prozessfall prüft den Wegwechsel, die einzige Folgeinstanz und den ausgeführten Entzug. |
| F-2, F-3 und F-7 | weiter geschlossen | Der gemeinsame Durchgang berücksichtigt übersprungene und bereits abgefragte Regeln, vereinigt die Ankünfte am Zusammenlauf und hält die Bindung an bereits ausgeführte Wirkungen für die Auswahl fest. |

## Findings

Keine neuen Befunde.

### Begründung und Belege

**Getrennte und zusammenlaufende Wege.** `OpenRoutes.visit` übergibt die Ziele der Definition.
`OpenRevocations.extend` bestimmt die möglichen Ankünfte und die zur Auswahl zugelassenen Ankünfte
je Kante. Die Bindung einer offenen Antwort bleibt bei wiederholter Abfrage bestehen.
`visible` beschränkt die übernommenen bekannten Ergebnisse auf die Wege zum jeweiligen Schritt.
`uncertain` erfasst offene Lesungen und auf einem Teil dieser Wege ausgelassene Regeln.
`OriginalStateRecording.inputs` erhält die Ergebnisse zum fälligen Befehl.

Die beiden roten Vorläufe zeigen den fehlenden Wegwechsel und Abweichungen von der direkten Ausführung.
Der Prozessfall prüft nach dem Wechsel das alleinige Ergebnis von `frage`, den Grund
`REVOKED_IN_DOUBT` und die einmalige Wirkung. Der Vergleich für 32 Varianten prüft die möglichen
Befehle, den ersten Entzugsweg und die Sichtbarkeit von `zusatz`. Die getrennte zusätzliche Probe
vergleicht 2048 deterministisch erzeugte Graphen mit der direkten Ausführung. Sie gehört zum
Übergabebeleg und ist kein dauerhafter Bestandteil des Testbestands.

**Z3.** Die erste offene Wahl zu identischen Zielen bindet die Antwort vor der nächsten Verzweigung.
Die gemeinsame Kante vereinigt beide Belegungen. Die spätere erneute Abfrage unterscheidet sie wieder.
Bei `frage = true`, `zweite = false` steht `loesen` vor dem mit `frage = false` erreichbaren
`entzug`. Der rote Vorlauf wählte `entzug`. Zwei neue Fälle prüfen die Reihenfolge gegen die
direkte Ausführung und die ausgeführte Auflösung der Relation. Die abschließende Mutationsprobe
zeigt zwölf rote Gegenfälle bei 38 grünen Kontrollen einschließlich des Graphvergleichs.

**Prozessnachweis.** Der erste vollständige Lauf meldete auf beiden JDKs die abweichende Form von
`OriginalStateRecording.inputs`. Der Methodenvergleich zeigt den Wechsel der Rückgabe von
`OpenRoutes.getResults` zu `Map` und des Abrufs zu `invokeinterface Map.get` mit den zugehörigen
Sprungversätzen. `getMatched` und der Aufbau von `OriginalInput.Result` bleiben erhalten.
Die alten und neuen Prüfsummen der vorgelegten Methodenkörper wurden für beide JDKs unabhängig
nachgerechnet. Sie stimmen jeweils mit der bisherigen und der neuen Sollzeile überein.
Die Auswahl der Formen, die Prüfregeln und die übrigen Sollzeilen bleiben unverändert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` · Kantenwahl, Sichtbarkeit, Zielreihenfolge und Prozessfälle | geprüft, ohne Befund |
| `tools/repo/process-proof` · Form von `OriginalStateRecording.inputs` | geprüft, ohne Befund |
| `docs/plan/planning` · Z3 und Z17 | geprüft, ohne Befund |
| `docs/developer` · Abdeckungsmatrix | geprüft, ohne Befund |
| `harness` · Sensorindex | geprüft, ohne Befund |
| `harness/sensors` · Fallbeschreibungen und Nachweisgrenze | geprüft, ohne Befund |
| `stempel` · Zuordnung der Testläufe | geprüft, ohne Befund |

Das Schlussprotokoll vom 30. Dezember, 12.15 bis 12.18 Uhr MEZ, belegt
`make -k docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates`
mit Exit 0. Die Prozessfälle waren auf JDK 21 und 25 im vorherigen Lauf erfolgreich.
Der Schlusslauf übernahm die passenden Teststempel. Je JDK wurden 3968 Quell- und JVM-Formen
ohne Befund geprüft. Alle 23 Module erreichen die Untergrenze. Die Matrix enthält 4871 Fälle
mit Kennung, 576 Festlegungen ohne Nachweis und keinen Befund. `git diff --check` gegen die
Basis blieb leer. Die Nachschau wertete die vorhandenen Testläufe aus. Die vollständigen
E2E-Läufe gehören zur Closure.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die in F-2 und F-9 beschriebene Klasse
„Wegwechsel ohne passende Regelresultate“ ist für die getrennten und zusammenlaufenden Wege geprüft.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Die unabhängige Verifikation kann folgen. Der Bericht enthält kein Urteil zur DoD.
