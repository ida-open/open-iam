# Slice slice-173: Lücken der Einstiegs-Ports: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Scope);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-428` · `SPEC-486` · `SPEC-357` · `SPEC-403` · `SPEC-456` · `SPEC-299` ·
`SPEC-301` · `SPEC-489`

**Verantwortlich:** Codex (Zweig `slice-173`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-140` bei den Einstiegs-Ports benannt statt gebaut hat, stehen in der
Spezifikation fest, und Typen, Doubles und Fälle von `BusinessLogicRuntime`, `FrameworkLifecycle`,
`OperatorBindingPort`, `UndeterminedValuePort` und `BackgroundWorkPort` folgen ihr, soweit die
Festlegung am Port sichtbar ist. Die Typen der Driving Ports bleiben erhalten. Die Festlegungen tragen:

- **G-3** `RestoreNotice.lastKnownSequences: Map<String, Long>` verwendet die textuelle `tenantId` als Schlüssel.
  Für die Installationskette gilt allein `installationSequence` (SPEC-428 Nr. 6).
- **G-4** `InitializationReport` verwendet `Long` für `pendingArchiveEntries`, Portnamen als `List<String>` für
  `unreachable` und `String` für `scope`, `value` und `defaultValue` in TLS-Abweichungen. Die Berichtvarianten und
  fehlenden Angaben folgen SPEC-428 Nr. 1. `ShutdownReport.unfinished` und `Endpoint.port` sind `Int` (SPEC-428 Nr. 7,
  SPEC-357 Nr. 1).
- **G-5** `InitializationFailed` meldet den Bootstrap-Code des Fachabschnitts bzw. aus „Defaults und Konstanten“ und den
  Parameter (SPEC-428 Nr. 3 a), SPEC-129). Der Teilnehmerfall für `OIDC_CONFIGURATION_INVALID` gehört zu
  `slice-172`.
- **G-6** `OperatorBinding` verwendet `List<String>` für `technicalAccounts`, optionalen `String` für
  `workloadIdentity` und `List<SecretRef>` für `secretRefs`. Bei abweichender `tenantId` bleibt der Stand erhalten,
  der Port meldet `OPERATOR_BINDING_INVALID` und erfasst die Abweisung ohne die andere Kennung (SPEC-357 Nr. 2).
- **G-7** Die Nachweise in SPEC-486, SPEC-489 und SPEC-428 führen die bestehenden Szenariokennungen
  `background-work` und `BGW-SC-nn`, `recalculation-job` und `RJP-SC-nn` sowie `framework-lifecycle` und `FLC-SC-nn`.
- **G-9** `UndeterminedPreview.previewDigest` ist ein SHA-256-Digest als Text aus 64 kleingeschriebenen
  Hexadezimalzeichen, `blockVersion` ist `Long`. `value` fehlt, wenn die Regel das Attribut nicht setzt (SPEC-403).
- **G-10** `schemaViolations[].code` bleibt `String`. Der Fall prüft `UNKNOWN_ATTRIBUTE`, `TYPE_MISMATCH` und
  jeweils den Attributpfad (SPEC-456 Nr. 2 a)).
- **G-12** `WorkResult.more` zeigt nach der Bearbeitung weitere fällige und bearbeitbare Einheiten an.
  `BGW-SC-04` prüft `WorkResult(0, false)` bei fälliger Arbeit, die vollständig ruht (SPEC-486 Nr. 1).
- **G-13** Eine syntaktisch ungültige `restoreId` wirft beim Erzeugen von `RestoreNotice` die
  `IllegalArgumentException` (SPEC-428 Nr. 6). Der Fall prüft die Wertkonstruktion.
- **G-14** `initialize` wirft bei `INITIALIZATION_STATE_INVALID` eine `BlfException` außerhalb des Typs
  `InitializationFailed`; der Zustand bleibt erhalten (SPEC-428 Nr. 5).
- **V-4** `makeDue(PSEUDONYMIZATION_RUN)` bereitet Läufe vor. Eine zusätzliche Fixture-Schnittstelle bereitet den
  fälligen Abgleich des Schlüsselbestands unabhängig vor und beobachtet ihn. `BGW-SC-04` prüft beide Einheiten
  in `SUSPENDED` und in `DELETION_PENDING` ohne `erasureStartedAt` (SPEC-486 Nr. 4 a), SPEC-236 Nr. 4 a)).

Nicht hier: **G-1** (`InitializationParticipant`) — `slice-172`; **G-2** (`ChainVerification` im Bericht) —
`slice-136`; **G-8** (`DISCARDED` in der Port-Sicht) trägt
[`slice-241`](../done/slice-241-verworfene-neuberechnungsauftraege-in-der-liste-pruefen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- `InitializationParticipant` und `auditVerification` — `slice-172`, `slice-136` (siehe §1).
- Fälle zu `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und `PERSISTENCE_UNAVAILABLE` an
  `RecalculationJobPort`, und die Engine-Anteile von `E2E-028` bis `E2E-052` und `SEC-93` bis `SEC-101` —
  `wave-004-kern`; sie brauchen die Umsetzung.
- Eine Wahl, die die Festlegung hinter den Port legt: ein Fall am Port wäre nicht herstellbar. Der Slice nennt sie
  dann in §7, statt einen Fall zuzusagen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Typen, KDoc und Szenarien der Einstiegs-Ports entsprechen der Festlegung zu den Lücken der Liste in §1; jede
      Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist belegt (Kennung der Stelle im Bericht).
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall, grün gegen ein vertragskonformes Testdouble und rot gegen
      eines mit Verletzung (Katalog `EntryDefect`); darunter die Art der Ausnahme bei `INITIALIZATION_STATE_INVALID`
      (G-14), `more` im gesperrten Mandanten (G-12) und die Einheit von `PSEUDONYMIZATION_RUN` (V-4).
      Eine Festlegung, die der Architect hinter den Port legt, steht mit dieser Angabe in §7.
- [x] `make gates` grün; Doku-Update (`docs/user/eigenen-adapter-schreiben.md`), soweit die Festlegung die Form für
      Adapter-Autoren ändert.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`Lifecycle.kt`, `OperatorBindings.kt`, `UndeterminedValues.kt`, `Runtime.kt`, `Work.kt`, `Errors.kt`) | update | Formen und Codes nach der Festlegung; KDoc |
| `blf/testing/blf-testing/src/main` | update | Fälle zu den festgelegten Formen, Teil-Vermerke angepasst |
| `blf/testing/blf-testing/src/test` | update | Doubles folgen der Festlegung; Katalog `EntryDefect` |
| `docs/user/eigenen-adapter-schreiben.md` | update | öffentlicher Vertrag für Adapter-Autoren, soweit die Form sich ändert |
| `harness/README.md` | update | Berichtsgrenzen und zusätzliche Einstiegsszenarien im Sensor-Vertrag |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Die zusätzliche Fixture-Schnittstelle für den Schlüsselabgleich lässt bestehende Fixture-Implementierungen
weiter zu. Die übrigen Arbeiten ergänzen Verhalten, KDoc und Fälle in den bestehenden Einstiegen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-3 bis G-7, G-9, G-10, G-12 bis
G-14 und V-4 (Architect hat sie festgelegt oder als am Port nicht beobachtbar erklärt). `slice-140` liegt in `done/`,
und kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus: Der Signaturstand legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen wachsen auseinander; sie teilen sich dann
  nach Port in zwei Slices (Lebenszyklus und Betreiberbindung; Hintergrundarbeit und unbestimmte Werte).
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegung ändert den bereits abgelegten Signaturstand — **Ausgang:** entfallen. `slice-147` schreibt
  ihn nach den Einstiegs-Slices. Neue Fehlercodes und Fixture-Fähigkeiten gehen in die jeweiligen öffentlichen Module.
- Eine Sicherung hält ohne rote Gegenprobe — **Ausgang:** eingetreten und behoben für die beobachteten Fälle.
  Die produktiven Konfigurationsschritte, die vollständige Digest-Berechnung und weitere Hintergrundarbeit
  bleiben gemäß den Teil-Vermerken beim Bau der Laufzeit.
- Der Slice wächst über drei Liefer-Punkte — **Ausgang:** entfallen. Die bereits spezifizierten Typen, davon
  abhängigen Orakel und Dokumentation bilden den geplanten Lieferumfang.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Restore-Bericht, Ausnahmeform, wechselseitige Mandantenprüfung und Digest-Textform
  stehen als tatsächlich beobachtete Werte in den Fällen. Der getrennt vorbereitete Abgleich läuft, wenn die
  zusätzliche Fixture ihn bereitstellt, auch bei ruhenden Läufen. Die Fälle prüfen die getroffenen Zustände
  und Codes ohne eine Rangfolge unabhängiger Konfigurationsfehler vorauszusetzen.
- **Was ging anders als geplant:** Die Nachschau trennte das Archiv-Orakel von der Broker-Konfiguration und
  die Basisfixture von der zusätzlichen Broker-Fixture. Die Betreiber-Abweisung vergleicht den vollständigen
  Stand nach Bindungskennung. Bei zwei alten Mutanten reagiert zusätzlich `OBP-SC-11`, weil er denselben
  Änderungs- oder Audit-Verstoß beobachtet.
- **Nachweis:** `make gates` endete auf `3b4c6ea7` mit Exit 0. Die drei Durchstiche waren auf `90e7fc3c` grün.
  Bis zum Gate-Stand änderte sich nur die Erwartungsmenge in `ObjectPortViolationTest.kt`.
  [Erstreview](../../../reviews/2026-12-08-slice-173-code-review.md) ·
  [Letzte Nachschau](../../../reviews/2026-12-08-slice-173-code-review-r5.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-173-verifikation.md).
- **Steering-Loop-Eintrag:** Bei zwei unabhängig fehlerfähigen Parametern erhält der jeweils andere Parameter
  einen nachweislich gültigen Aufbau. Ein Basisadapter bekommt nur die Anfragen seiner belegten Fähigkeiten.
- **Beobachtungs-Register:** Neuer Beleg in `BEO-ALL/pflichtfall-widerspricht-der-zusage`.
- **Folge-Slices:** G-8 steht in
  [`slice-241`](../done/slice-241-verworfene-neuberechnungsauftraege-in-der-liste-pruefen.md).
  `wave-004-kern` trägt die produktiven Initialisierungsschritte und die kanonischen Bytes von `previewDigest`
  beim Bau von `UndeterminedValuePort`. Die echte Zielkonfiguration folgt in `wave-005-iam`.
- **Risiken aus §6:** Die noch nicht am Port beobachtbaren Anteile stehen in den Teil-Vermerken. Die tatsächliche
  Wirkung weiterer Hintergrundarbeitsarten gehört zu ihren jeweiligen Laufzeitpfaden.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was die Festlegung trägt und am Port sichtbar ist;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Festlegung ein Fall mit Einbau im Katalog;
`BEO-ALL/randwert-ohne-fall` (verkörpert): Ränder der festgelegten Formen bekommen einen Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
