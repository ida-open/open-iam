# Review-Report: slice-171 — Verifikation — 2026-12-04

**Review-Art:** Verifikation (Modul 11): Konformität gegen DoD, Plan, Spec und Hard Rules, nicht Code-Review.

**Gegenstand:** `slice-171` auf `origin/main` `85c6f395` (Wegwerf-Worktree, detached). Die Commits des Slice sind
`6c29ef4c`, `29bee972`, `147e363f` (Stempel), `8a603907` (Review-Report), `a96a1f29` (Nacharbeit) und `85c6f395`
(Stempel).

**Skill:** Verifier (Modul 11) · **Modell:** Sonnet 5.5 · **Datum:** 2026-12-04
**Maschine:** andere Maschine als der Bauer — der Bauer ist w3, die Verifikation läuft auf w1.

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Plan `slice-171` §1 bis §3, §6 bis §8. DoD-Häkchen und Closure §7 sind bewusst offen.
- `SPEC-299` Nr. 2 b) und Nr. 5, `SPEC-025`, `SPEC-456`, `SPEC-336`, `SPEC-357`, `SPEC-403`, `SPEC-443`, `SPEC-238`
  Nr. 3, `SPEC-288`, `SPEC-300`, `SPEC-302`.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework).
- [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4 und §6.
- Review-Report `2026-12-04-slice-171-review` (0 HIGH, 7 MEDIUM, 3 LOW, 4 INFO).
- Ausgenommen: `make gates`, Docker und die Durchstich-Targets (Auftrag).

**Eigene Läufe** (Wegwerf-Worktree, `bash tools/repo/gradle.sh contract`, kein Docker):

- **Lauf 1, Stand `85c6f395` unverändert:** Exit 0, 26 Tasks ausgeführt.
  - `DrivingViolationTest`: 703 Fälle grün.
  - `ContractGateTest`: 5 Fälle grün.
  - Bericht von `blf-testing`: 330 PASS, davon 43 Szenarien (BLR 12, ALW 10, OBP 10, UVP 11). Bericht von
    `open-iam-testing`: 54 PASS. Zusammen 384, das stimmt mit der Meldung von w3 überein.
- **Lauf 2, fünf Mutationen am vertragskonformen Double, ein Lauf:** rot wie erwartet (siehe Negativbefunde).
- Der Worktree ist entfernt. Es gab keinen Commit und keinen Push.
- Gradle gab beim Übersetzen Warnungen mit dem Pfad `/Development/open-iam-ver178/...` aus. Der gemeinsame
  Gradle-Cache hat sie vermutlich vom Nachbar-Worktree übernommen. Die Testtasks liefen im eigenen Baum.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v<X.Y.Z>` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill
— Tag einsetzen, denn diese Zeile wandert in den eingefrorenen Report.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `ErrorCode` führt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED` nicht. Die Spezifikation legt alle drei fest (`SPEC-302`, `SPEC-292`, Fehlertabelle, `SPEC-238` Nr. 3). Ein Adapter kann sie nicht werfen, und kein Szenario prüft sie. G-171-7 nennt als Träger „Architect-Frage, Träger offen“. Das passt nicht: Die Codes sind entschieden, es fehlt der Enum-Eintrag. `grep` über `docs/plan` findet die Codes außerhalb von `slice-171` nirgends, auch nicht in `slice-167`, `-173` oder `-185`. Damit hat G-171-7 keinen Träger. | `AGENTS.md` §3.7 (Kommentar sagt, was da ist); Modul 8 „Kein Pfeil ohne benennbares Artefakt“ | Plan §3 · `G-171-7 ErrorCode führt`; `Errors.kt` · `enum class ErrorCode`; `spec/specification.md` · `SPEC-302`, `SPEC-292` | ja, `grep` auf den Enum und die Plan-Dateien | Spec-Lücke ohne Träger (Enum-Eintrag fehlt) |
| V-2 | MEDIUM | `harness/README.md` §„Nicht behauptet“ sagt, die Szenarien der vier Ports trügen „im Bericht je einen Teil-Vermerk“, der auch „das Testprojekt von `OWN-ADAPTER-02`“ nennt. Das stimmt nicht. `git grep OWN-ADAPTER` in `blf` und `iam` hat keinen Treffer. Die vier `SEEN`-Konstanten und der JSON-Teil von `allowlist` und `business-logic-runtime` nennen es nicht. Dasselbe fiel schon in F-11 des Reviews als INFO auf. In der README ist es eine Aussage, die der Code nicht trägt. | `AGENTS.md` §4 (Zeile und Beschreibung folgen dem, was das Target fährt); §3.7 | `harness/README.md` · `tragen im Bericht je einen Teil-Vermerk`; `RuntimeScenarios.kt` · `private const val SEEN`; Bericht `blf-testing/contract-test.json`, Feld `teil` | ja, JSON-Bericht lesen | Beschreibung sagt mehr als der Fall |
| V-3 | MEDIUM | Der Beleg der drei Durchstich-Targets liegt nur als Zusage von w3 vor (Exit 0 auf `627a663f`). Es gibt keinen Artefakt-Beleg; die Closure-Notiz §7 ist noch offen. Ich konnte die Läufe nicht wiederholen, weil der Auftrag Docker untersagt. Die Belegform nach `AGENTS.md` §6 trägt, soweit prüfbar: `627a663f` ist Vorfahre von `85c6f395` und liegt auf `main`. `627a663f` enthält bereits `6c29ef4c` und `29bee972`, also den Hauptcode des Slice. Danach (19 Commits) ändern nur `blf-testing`, `open-iam-testing`, Doku und Stempel. Kein Modul außer den beiden Testkits und `settings.gradle.kts` hängt an ihnen. Die Aussage „kein Durchstich-Code seit `627a663f`“ stimmt also. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit) | `git diff --name-only 627a663f..HEAD` (nur Testkit-Pfade außerhalb von `docs/`, `spec/`, `stempel/`); Plan §7 · `offen bis zur Closure` | nein, Docker; Operator oder w3 | Behauptung ohne Beleg-Artefakt |
| V-4 | LOW | Die DoD verlangt je Szenario eine Verletzung, die „es und nur die Szenarien färbt, die dieselbe Zusage prüfen“. Plan §3 und das KDoc von `DrivingViolationTest` erlauben zusätzlich Kopplungen („deren Aufbau die Operation ruft“). Die DoD ist enger als das Gelieferte. Sechs Szenarien haben keine Verletzung, die nur sie färbt: `ALW-SC-02`, `ALW-SC-09`, `OBP-SC-07`, `OBP-SC-09`, `UVP-SC-04`, `UVP-SC-05`. Jede ihrer Verletzungen färbt mindestens ein zweites Szenario. Das KDoc zählt die Kopplungen nur allgemein auf. | Plan §2 (DoD Zeile 1) gegen Plan §3 | Plan §2 · `die es und nur die Szenarien färbt`; `DrivingViolationTest.kt` · `Eine Kopplung ist gewollt` | ja, Mengen im Test | DoD enger als Plan |
| V-5 | LOW | `evaluate` und `validate` wählen nach SPEC-456 Nr. 3 „die Regeln des Stands zum Typ“. Die Fixture hat nur einen Typ (`RuntimeWorld.TYPE`), und das Double ignoriert `typeId` bei der Regelauswahl. Kein Szenario trennt Regeln nach Typ, und `SEEN` nennt das nicht. Eine Mutation, die den Typ ignoriert, kann daher nicht rot werden. | Plan §2 (Teil-Vermerk Pflicht); `SPEC-456` Nr. 3 | `RuntimeFixture.kt` · `RuntimeRuleSeed` (kein `typeId`); `MemoryRuntime.kt` · `val chosen = used.rules.filter` | ja, Mutation am Double | Zusage ohne Fall und ohne Teil-Vermerk |
| V-6 | INFO | Die Folge-Slices zu den Plan-Lücken stehen noch nicht in `wave-002-ports`. Gemeint sind G-171-1 bis -6 und -8 (Architect-Fragen) und das Testprojekt von `OWN-ADAPTER-02`. Für G-171-7 braucht V-1 einen eigenen Slice. Die Form „Architect-Frage, Träger offen, Trigger: seine Antwort“ ist Repo-Praxis (`slice-151`, `slice-152`, `slice-178`). Der Slice ist offen, die Pflicht liegt in der Closure (DoD „drei Paarungen“, §7 „Folge-Slices“). | DoD letzte Zeile; `wave-002-ports.md` §„Aus der Closure von …“ | Plan §7 · `Folge-Slices: offen bis zur Closure` | nein | Paarung Folge-Slice noch offen |
| V-7 | INFO | Die Fälle der Gleichheitsauswahl prüfen das Attributrecht nur für das nicht deklarierte Attribut (`ACCESS_DENIED`). Geschützte Attribute und Attributregeln (SPEC-238 Nr. 3 c) (2)) stehen jetzt im Teil-Vermerk `SEEN`. Das ist ehrlich benannt, aber ein Rest der Zusage [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) bleibt ohne Fall. Eine Zusage der DoD ist es nicht. | `SPEC-238` Nr. 3 c) (2) | `RuntimeScenarios.kt` · `das Attributrecht der Gleichheitsauswahl außer dem nicht deklarierten Attribut` | nein | Teil-Vermerk benennt Lücke, Fall fehlt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD Zeile 1 (Szenarien je Port) | geprüft, belegt. 43 Szenarien mit Kennung und `portId` laufen grün im Bericht (Lauf 1). Die Verletzungen färben die Szenarien nach Menge gleich (`DrivingViolationTest` 703 Fälle grün). Teil-Vermerk je Port gesetzt. Das Wording prüft V-4. |
| DoD Zeile 2 (Orakel `OWN-ADAPTER-02`) | geprüft. Zugesagt ist nur das Orakel („Double vertragskonform grün, Abweichung färbt rot“): `ContractGateTest` und `DrivingViolationTest`. Das Testprojekt mit veröffentlichten Artefakten steht in „Benannt statt gebaut“, Träger `slice-147`, Trigger „`slice-147` beginnt“. `slice-147` nennt `OWN-ADAPTER-02` in Ziel und DoD (Z. 39, 68). Keine DoD-Zeile verlangt das Testprojekt. Die Spec liest sich so, dass es ein Testprojekt ist (`SPEC-299` Nr. 5). Das Orakel liefert nur die Hälfte davon; das benennt Plan §3 und G-171-6. |
| Szenarien lesen nur, was die Spec sagt | Stichprobe gegen `SPEC-456`, `SPEC-336`, `SPEC-357`, `SPEC-403`, `SPEC-443`, `SPEC-238` Nr. 3 c), `SPEC-302`: ohne Erfindung. Gesetzte Lesarten stehen als G-171-1 bis -8 im Plan: Reihenfolge `OBP-SC-02`, `rejections` ohne `simulate`, Stände `""` und `"0"`, Cursor `<objectId>/`, Urheber des Ereignisses, Wert der ersten `version`, Code der gescheiterten Transaktion. Die Nacharbeit hat die Orakel auf `expectFailure` zurückgenommen (`ALW-SC-10`, `OBP-SC-10`). Eine Spec-Abweichung wurde nicht gefunden. |
| Lücken G-171-1 bis -8 | Alle stehen ehrlich offen mit Nummer und Präfix. Träger „Architect-Frage, Träger offen“ gilt für G-171-1 bis -6 und -8 als Repo-Praxis. G-171-7 hat keinen Träger (V-1). |
| Review-Findings F-1 bis F-7, F-9, F-12, F-13 | behoben. F-1: `world()` legt ein Paket in B an und der Katalog führt `RT_PACKAGES_ACROSS_TENANTS`. F-3, F-4, F-5: Fälle und Meldungen ergänzt. F-6, F-7: G-171-n mit Präfix. F-12: keine Compiler-Warnung zu `holder?.value`. F-8: keine Zeile über 120 Zeichen in den geänderten Kotlin-Dateien. F-10 teilweise (KDoc nennt mehr Kopplungen, nicht alle einzeln, siehe V-4). F-11, F-14 INFO unverändert. F-2 bleibt als V-7 ehrlich benannt. |
| Mutationsstichprobe (Lauf 2, Stand ohne `DrivingViolationTest`) | alle fünf Eingriffe lagen am vertragskonformen Double und wurden im selben Lauf gefärbt oder blieben wie erwartet grün. R1 `analyzeDependencies` Ordnung `ruleId` vor `packageId` färbt `BLR-SC-09` (nur dieses Szenario). R2 `ALLOWLIST_INVALID` erhöht `version` färbt `ALW-SC-06`. R3 `OperatorBindingPort` prüft Belegung auch beim eigenen Mandanten färbt `OBP-SC-01` bis `-03`, `-05` bis `-08`. R4 `UndeterminedValuePort.list` ordnet nach `attributeId` vor `objectId` färbt `UVP-SC-01` (Meldung nennt die erwartete und die gelieferte Folge). H: konstante `decisionId` färbt kein Szenario. Das stimmt mit dem Teil-Vermerk „Eindeutigkeit der `decisionId`“ überein. Damit ist der Teil-Vermerk an dieser Stelle ehrlich. |
| `AGENTS.md` §3.2, §3.6, §3.7, §3.8 | geprüft, ohne Befund. Kein `@Suppress` im Diff. Keine Schwelle gelockert. Kommentare im Indikativ ohne Chronik (Muster-Grep). Stempel entstehen nur durch den Lauf (Commits `147e363f`, `85c6f395`; ich habe die Hashes nicht neu berechnet). |
| `AGENTS.md` §4 (Gate-Zeile) | `make contract-test` und `docs/developer/bauen-und-testen.md` nennen die vier Ports im selben Commit. Keine Bestandszahl in den Zeilen. Eine Behauptung der README stimmt nicht: V-2. |
| `make gates` grün | nicht geprüft (Auftrag). Der Stempel-Commit `85c6f395` spricht dafür, ersetzt aber den Lauf nicht. Eigene Teilbelege: Lauf 1 und die Prüfung der Zeilenlänge und der Suppression. |
| Spec und `blf-api` | unverändert, ohne Befund. |
| Vorgänger-Grenzen (`slice-140`) | `slice-140` führt die vier Ports als „kein Träger“. `slice-171` übernimmt sie vollständig. `slice-185` trägt sie nicht doppelt. `ISO-08` und `ISO-09` bleiben bei `slice-152`. Kein Widerspruch. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Spec-Lücke ohne Träger (Enum-Eintrag fehlt) · Beschreibung sagt mehr als der Fall ·
Behauptung ohne Beleg-Artefakt · DoD enger als Plan · Zusage ohne Fall und ohne Teil-Vermerk · Paarung Folge-Slice
offen

## Verdikt

**Merge-blockierend:** nein für den Stand von `main`: Der Code ist konform zu Plan und Spec, 43 Szenarien und 384 Fälle
sind belegt, und die Mutationen färben wie erwartet. Der Slice darf **noch nicht nach `done/`**. Vorher sind drei
Punkte zu schließen:

1. **V-1:** G-171-7 braucht einen Träger. Vorschlag: ein Slice in `open/` von `wave-002-ports` mit dem Ziel
   „Enum-Einträge `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED`, `PSEUDONYM_QUERY_UNSUPPORTED` in
   `blf-api` samt Signaturstand“. Danach folgen Fälle in `BLR-SC-02` und `-12` und, wo
   `PSEUDONYM_QUERY_UNSUPPORTED` Pseudonymisierte trifft, bei `slice-167` oder dessen Folge. In der Closure von
   `slice-171` unter „Folge-Slices“ nennen. Der Eintrag „Architect-Frage“ in G-171-7 entfällt, weil die Spec die Codes
   schon entscheidet.
2. **V-2:** Entweder nennt der Teil-Vermerk der vier Ports `OWN-ADAPTER-02`, oder der README-Satz verliert den
   Halbsatz. Das ist ein Nachzug im Plan-Diff, nicht in der DoD.
3. **V-3:** Die Closure-Notiz nennt den Beleg der drei Durchstich-Targets mit Commit `627a663f` und der Dateiliste bis
   `85c6f395` (nur `blf-testing`, `open-iam-testing`, Doku, Stempel). Ein Lauf auf dem Stand nach der Nacharbeit
   schließt V-3 ganz. Den kann w3, der Operator oder ein anderer Lauf mit Docker fahren.

Die Closure übernimmt außerdem V-4 bis V-7 (V-4 als Nachzug der DoD-Formulierung, V-5 als Teil-Vermerk oder Fall, V-6
als Paarung Folge-Slice).

**Übergabe:** Der Bericht geht an den Planner. DoD-Häkchen und Closure §7 bleiben offen, bis V-1 bis V-3 geschlossen
sind. Die **Finding-Klassen** gehen in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst ist ein
**Lauf-Beleg** (Audit: dieser Stand, dieser Skill, dieses Modell, dieses Verdikt) — er wird über Läufe hinweg nicht
wieder gelesen, und muss es nicht.

**Offene Fragen an den Planner:**

- G-171-7: Soll der Enum-Slice vor oder nach `slice-147` laufen?
- V-5: Reicht ein Teil-Vermerk, oder soll `slice-173` den Typ-Fall tragen?
