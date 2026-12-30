# Review-Report: slice-787 — Verifikation — 2026-12-30

**Review-Art:** Verifikation der Lieferpunkte, Entscheidungen und Sensorbelege mit Planabgleich.

**Gegenstand:** Basis `5a043f04a` auf `main` und die Änderungen aus §3 auf dem Zweig `slice-787` bis
„JVM-Sollformen und Laufbelege für die korrigierten Vergleiche nachziehen“.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Slice-787 §§1–8, Grenzen der Slices 635 und 641, [Planreview zur Aufteilung](2026-12-29-slice-303-787-planreview.md),
  erster Reviewbericht, Korrekturen und Nachschau vom 30. Dezember.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  SPEC-238 Nr. 1, SPEC-241 Nr. 1, SPEC-242 (PSEUDO-E2E-024 f), SPEC-401 Nr. 4 a) und SPEC-457 Nr. 5 a) und 6 h).
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 1 bis 6,
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 1 bis 3,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md`,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Für O19 fehlt der Rotbeleg zu „fehlende Form gilt als fehlender Wert“. Die Probe mit nicht entscheidbarem Selbstvergleich scheitert bereits bei `eq`, bevor der Fall `exists` und `isNull` erreicht. | Slice-787 §§2 und 3, O19 | `ProcessOriginalPseudonymTest.kt` · „ein tokenisierter Wert ohne Eintrag ist vorhanden und sich selbst gleich“ | ja, `make test` mit als fehlend behandeltem ausgerechnetem Token bei der Existenzprüfung | Mutation ohne Rotbeleg |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan und Grenzen | Die Lieferpunkte betreffen den Vergleich auf O und den Ausfall vor der Wahl. Die Satztabelle trennt gespeicherte Eingaben (P9), Ausgänge bei offenen Positionen und berechnete Attribute ab. Die Slices 699 und 780 sind offen, A15 ist damit nicht fällig. |
| Ports und Prozesskern | `OriginalStateValues.directValue` und `ProcessVersionHistory` führen die Herkunft an beide Pflichtfelder weiter. `ProcessStandwahl` lässt sie für N und das vorige N leer. In `ProcessKernel.kt` ändern sich nur `StandwahlPorts` und dessen Bindung. |
| Engine | `Evaluator.readFrom` erhält die Herkunft nur bei direkter Lesung. `ProcessStepEvaluation.evaluateRecorded` reicht sie für frühere Einträge durch. `ProtectedEquality.operand` weist übrigen Klartext am geschützten Feld ab. |
| Formen und Bindung | `ProcessEqualityViews` liest die gespeicherten stabilen Formen über die Mandantensicht. Die Komposition bindet `ruleForms` für den Prozess. `KeysWithinDeadline.read` begrenzt den Abruf auf 1000 ms, eine kürzere Restfrist bleibt wirksam. Auswahl und Quellenführung behalten ihren Leseweg. |
| Schreibziel und Einträge | `OriginalStateRecording.prepare` grenzt das Ziel vor `OpenRoutes.uncertainOnBypass` ein. `origin` hält die Version oder die Eingaben fest. `samePseudonym` behandelt einen unentscheidbaren Vergleich hier als verschieden und gibt den Ausfall weiter. |
| Plan gegen Diff | Die Hauptquellen, Pflichtargumente der Testaufrufer, neuen Testfälle, Signaturen, Sollformen, Matrix, Sensorbeschreibungen und Stempel entsprechen §3. Kein Eingriff in die Auswertung von `REQUEST_ACTION` oder das Audit von slice-303. |

### Lieferpunkte und Gegenproben

| Zelle | Geprüfte Aussage und Rotbeleg |
|---|---|
| O2 | Gleicher gespeicherter Klartext führt zum Auswertungsfehler und zur offenen Position. Wird er als ausgerechnet behandelt, fehlt die Ausnahme in `ProcessEqualityTest` und der Prozess bleibt fälschlich in `RUNNING`. |
| O4 | Ausfall von Schlüsselliste oder Tresorsuche und verspätete Liste lassen Wirkung und Wahl unverändert. Die Instanz wartet mit null Versuchen und einer Verschiebung. Nach Freigabe endet die Rolle einmal. Offen, ungleich und unmittelbarer Abruf verletzen diese Zustandsprüfung. |
| O6 | Beide Schutzarten unterscheiden gleiche und verschiedene Werte. Die Gleichheit umfasst zwei Unicode-Kodierungen. Pauschale Ungleichheit und Verlust von mac-1 verhindern den erwarteten Weg. Die Vorprobe `303-joint-Nvalue.xml` trifft auch den eigenständigen Fall bei `revoke` mit `END` statt `beenden`. Die Kontrolle `303-joint2.xml` ist grün. |
| O14 | Unit und Durchstich belegen den einmaligen Entzug samt Folgeinstanz und Verweisen. Ohne Entscheidung fehlt der Abschluss. Bei Schreibung während der Auswertung stehen zwei Einträge im Tresor. |
| O19 | Die vier Operationen liefern im regulären Test die erwarteten Ergebnisse. Der nicht entscheidbare Selbstvergleich verletzt den Abschluss bei `eq`. Zum zweiten Bruch siehe V-1. |
| O20 und O20 b | Der Vergleich wahrt beide Urheber. Pauschale Ungleichheit ergibt `open` statt Version, Gleichheit ohne gemeinsamen Schlüssel die Version statt `open`. Beim fremden Ziel scheitern die Gegenproben am Abschluss bzw. am unveränderten Eintrag. |
| O21 | Ohne die Herkunft an `RecordedFieldInputs` fehlt der Weg zum Entzug nach der erneuten Auswertung. |
| O22 | `signals` umfasst Instanz, Audit, Outbox, Beobachtungen, Fehler und exportierte Meldungen. Klartext und die zusätzliche, ausschließlich ermittelte Form unter mac-2 treffen die Prüfung. |
| O23 | Die Version 1 trägt den Wert nach der Löschung des Partners. Bei pauschaler Ungleichheit nennt der Eintrag fälschlich die Eingaben. |

Die Gegenproben beruhen auf den Änderungen und JUnit-Berichten aus `787-mut1a`, `787-mut2`, `787-mut3`
sowie `787-revred.xml`, `787-revbase.xml` und `787-revfix.xml`. Damit sind F-1 bis F-3 aus dem Review geschlossen.
Bei den gefilterten Läufen zählt das JUnit-Ergebnis. Der Stempelabschluss der Teilläufe bleibt unvollständig.

### Sensoren und ausstehende Pflichten

`787-reviewgate.log` belegt Exit 0 für
`make -k test contract-test integration-test spec-abdeckung port-signaturen-check gates`.
Die JUnit-Berichte beider JDKs führen die zehn Klassenfälle ohne Fehler. 626 Vertragsfälle bestanden.
Die Matrix weist 4717 Fälle mit Kennung und null Befunde aus. Beide Prüfungen der 3954 Quell- und JVM-Formen
sind ohne Befund. `787-reviewhead.log` belegt die Wiederholung von `make port-signaturen-check gates` mit Exit 0.
Der darin enthaltene `make stempel-check` nennt keine fehlende Einheit. Die drei Integrations- und zwei
Generatorstempel stimmen mit den fünf PASS-Hashes überein. Mein separater Aufruf erreichte die Stempelprüfung
wegen des schreibgeschützten Arbeitsbaums beim vorgeschalteten Testziel nicht.

Die zusätzlichen Durchstiche des Implementers vor Review und Nachschau endeten jeweils mit Exit 0
(`787e2e2.log`, `787e2ereview2.log`). Die zweite Fallliste enthält O14. Danach änderten sich nur Planumbruch,
Matrix, Sollformen und Stempel. Die Abschlussläufe auf dem Stand für `main` bleiben der Closure vorbehalten.
Der später integrierende Slice trägt R3/O6 und die Zusammenführung nach §4. Die Vorprobe ersetzt diesen Nachweis
nicht. Die Ablage der Berichte, §7 mit Lerneintrag, Register und Ausgang des Laufzeitrisikos sowie die Prüfung
der drei Paarungen durch die Wellen-Closure stehen aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Mutation ohne Rotbeleg

## Verdikt

**Merge-blockierend:** ja. Beide fachlichen Lieferpunkte sind im geprüften Stand nachvollziehbar.
Die Abnahmepflicht zum bewussten Brechen bleibt für O19 offen.

**Übergabe:** V-1 an den Implementer zur Ergänzung des Rotbelegs und anschließenden Nachverifikation.
Die Klasse geht an die Closure von slice-787.
