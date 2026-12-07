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

**Berührte Spec-Stellen:** `SPEC-428` · `SPEC-486` · `SPEC-489` · `SPEC-357` · `SPEC-403` · `SPEC-456` · `SPEC-299` ·
`SPEC-301`

**Verantwortlich:** —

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
`RecalculationJobPort`, `OperatorBindingPort`, `UndeterminedValuePort` und `BackgroundWorkPort` folgen ihr, soweit die
Festlegung am Port sichtbar ist. Gewählt sind heute die Formen in Klammern; der Architect bestätigt oder legt anders
fest:

- **G-3** `RestoreNotice.lastKnownSequences`: Elementform (`Map<String, Long>`, Schlüssel `tenantId`).
- **G-4** `InitializationReport`: Elementtypen von `unreachable[]` (`List<String>`, Namen der Ports), `value` und
  `defaultValue` von `tlsDeviations` und `scope` (`String`), `pendingArchiveEntries` (`Long`), `Endpoint.port` (`Int`)
  und `ShutdownReport.unfinished` (`Int`).
- **G-5** `InitializationFailed.code`: die übrigen Codes `…_CONFIGURATION_INVALID` nennt `SPEC-428` Nr. 3 a)
  offen. `OIDC_CONFIGURATION_INVALID` ist durch SPEC-480 Nr. 1 b) und SPEC-120 bestimmt und gehört zum
  Teilnehmerfall in `slice-172`.
- **G-6** `OperatorBinding`: Elementtypen von `technicalAccounts[]` und `workloadIdentity` (`String`), Verhältnis von
  `apply(tenantId, …)` zu `OperatorBinding.tenantId` (Abweisung bei Abweichung ohne Code), Elementform von `secretRefs`
  (`SecretRef`).
- **G-7** Kennungen der Szenarien der Driving Ports (`SPEC-102`, `SPEC-299` Nr. 2 b)): gewählt `background-work` und
  `BGW-SC-nn`, `recalculation-job` und `RJP-SC-nn`, `framework-lifecycle` und `FLC-SC-nn`; Vorschlag: Zeilen in
  `SPEC-299` Nr. 6.
- **G-8** `DISCARDED` in `RecalculationJobPort`: Der Typ `RecalculationStatus` führt den Wert (`slice-150`); Fixture,
  Szenarien und Double führen ihn nach `SPEC-489` Nr. 2 (`list` ohne `status` führt auch `DISCARDED`; Entscheid
  `67ac02a1` steht, eine weitere Festlegung braucht G-8 nicht).
- **G-9** `UndeterminedPreview`: Kodierung von `previewDigest` (`String`), `blockVersion` (`Long`), Lesart von `value`
  (nullbar; fehlt `value`, ist das Attribut nicht gesetzt).
- **G-10** `ValidationResult.schemaViolations[].code`: Menge der Codes (`String`).
- **G-12** `WorkResult.more` im gesperrten Mandanten: `SPEC-486` Nr. 1 nennt allein `processed` 0; `BGW-SC-04` prüft
  `more` dort nicht.
- **G-13** Form von `RestoreNotice.restoreId` (`SPEC-428` Nr. 6): Die Spezifikation nennt keinen Code für eine ungültige
  Angabe; der Typ weist sie mit `IllegalArgumentException` ab.
- **G-14** Art der Ausnahme bei `INITIALIZATION_STATE_INVALID` (`SPEC-428` Nr. 5): gewählt `BlfException` ohne Änderung
  von `state`, nicht `InitializationFailed`; kein Fall prüft die Art (Verifikation V-6 von `slice-140`).
- **V-4** `PSEUDONYMIZATION_RUN` im gesperrten Mandanten: `SPEC-486` nennt für die Arbeit zwei Einheiten, die Läufe
  (ruhen) und den fälligen Abgleich des Schlüsselbestands (läuft, `SPEC-301` Nr. 6 a)); `BGW-SC-04` verlangt das Ruhen
  der ganzen Arbeit. Frage: Welche Einheit trägt `makeDue(PSEUDONYMIZATION_RUN)`?

Nicht hier: **G-1** (`InitializationParticipant`) — `slice-172`; **G-2** (`ChainVerification` im Bericht) —
`slice-136`.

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

- [ ] Typen, KDoc und Szenarien der Einstiegs-Ports entsprechen der Festlegung zu den Lücken der Liste in §1; jede
      Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist belegt (Kennung der Stelle im Bericht).
- [ ] Je Festlegung, die am Port sichtbar ist, ein Fall, grün gegen ein vertragskonformes Testdouble und rot gegen
      eines mit Verletzung (Katalog `EntryDefect`); darunter die Art der Ausnahme bei `INITIALIZATION_STATE_INVALID`
      (G-14), `more` im gesperrten Mandanten (G-12), die Einheit von `PSEUDONYMIZATION_RUN` (V-4) und `DISCARDED` in
      Fixture, Szenarien und Double von `RecalculationJobPort` (G-8: `list` ohne `status` führt ihn). Eine Festlegung,
      die der Architect hinter den Port legt, steht mit dieser Angabe in §7.
- [ ] `make gates` grün; Doku-Update (`docs/user/eigenen-adapter-schreiben.md`), soweit die Festlegung die Form für
      Adapter-Autoren ändert.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`Lifecycle.kt`, `OperatorBindings.kt`, `UndeterminedValues.kt`, `Runtime.kt`, `Errors.kt`) | update | Formen und Codes nach der Festlegung; KDoc |
| `blf/testing/blf-testing/src/main` | update | Fälle zu den festgelegten Formen, Teil-Vermerke angepasst; Fixture und Szenarien von `RecalculationJobPort` (G-8) |
| `blf/testing/blf-testing/src/test` | update | Doubles folgen der Festlegung (`list` des Doubles von `RecalculationJobPort` führt `DISCARDED`); Katalog `EntryDefect` |
| `docs/user/eigenen-adapter-schreiben.md` | update | öffentlicher Vertrag für Adapter-Autoren, soweit die Form sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen, sobald die Festlegung steht: Welche der Lücken eine Signatur ändert und welche
allein ein Verhalten festlegt, sagt erst sie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-3 bis G-7, G-9, G-10, G-12 bis
G-14 und V-4 (G-8 braucht keine; Architect hat sie festgelegt oder als am Port nicht beobachtbar erklärt), `slice-140`
liegt in `done/`, und kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus: Der Signaturstand legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen wachsen auseinander; sie teilen sich dann
  nach Port in zwei Slices (Lebenszyklus und Betreiberbindung; Neuberechnung, Arbeit und unbestimmte Werte).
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

- Die Festlegung ändert die Signatur einer Operation oder eines Typs, nachdem `slice-147` den Signaturstand abgelegt
  hat — **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Der Slice wächst über drei Liefer-Punkte, weil die Lücken mehrere Ports treffen — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
