# Slice slice-303: Entscheidungswirkungen an die produktive Laufzeit anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-123` („Ausgewertete Regeln“) · `SPEC-401` Nr. 3 · `SPEC-456` · `SPEC-461` Nr. 1, 4 und
5 · `SPEC-462` Nr. 3 · `SPEC-466` (`REG-E2E-013`) — im Slice nicht geändert; den Satz zu `SPEC-401` Nr. 3 legt der
Architect vorher fest (§4).

**Verantwortlich:** Codex (slice-303)

**Autor:** Codex (Planner). **Datum:** 2026-12-09; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess wertet mit `EVALUATE_RULE` auch eine Regel `REQUEST_ACTION` aus und verzweigt danach. Das
Audit jedes Befehls, den ein Prozess ausführt, nennt die Regeln, die er davor ausgewertet hat, mit ihrer
`decisionId`.

**Ist:** `DECIDE` ist angebunden. `REQUEST_ACTION` weist das Lesen des Pakets ab. `evaluations` nennt an einem
Prozessbefehl allein Validierungen und Berechtigungsmodell, an `ASSIGN_ROLE` und `END_ASSIGNMENT` nichts.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md), F-2): Die Stände
der Vorschau und das Modell an `END_ASSIGNMENT` trägt
[slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md).

**Entscheidung des Architects** (Frage 1; `SPEC-401` Nr. 3 a), `SPEC-123` a)): `ProcessCommandContext` trägt
`evaluations[]` ohne Vorgabewert. Es zählen die Resultate, die für den Befehl gelten, also nicht die eines verlassenen
Wegs oder des verworfenen Kandidaten. Ein im Zweifel festgehaltenes Resultat ergibt einen Eintrag ohne `decisionId` und
ohne Treffer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine `effects` und kein Decision Trace nach außen —
  [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md); der Prozess hält allein Treffer und
  `decisionId`.
- Keine Stände der Vorschau und kein Modell an `END_ASSIGNMENT` —
  [slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md); dafür ändern sich zwei Port-Verträge.
- Keine Validierungen — [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) haben sie gebaut.
- Keine Prozessausdrücke mit `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Wirkung:** Eine Regel `REQUEST_ACTION` ist im Paket zulässig und im Schritt auswertbar; sie schreibt nichts.
- [ ] **Audit:** Jedes Ereignis eines Prozessbefehls nennt die vorher ausgeführten `EVALUATE_RULE` der Instanz.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackage.kt` (`blf-model`), `RuleChecker.kt` (`blf-rules`), `ProcessStepEvaluation.kt` (`blf-engine`) | update | R1 bis R3 |
| `Process.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | Feld an `ProcessCommandContext`, ohne Vorgabewert; dazu die Testdateien, die ihn bilden |
| `ProcessKernel.kt`, `ProcessCommandStep.kt` (`blf-process`) | update | Einträge aus den Resultaten der Instanz bzw. des Kandidaten |
| `ProcessCommandChecks.kt`, `ObjectTransactions.kt` (`blf-engine`), `AssignmentGate.kt` (`open-iam-access`) | update | Einträge in jedes Ereignis |
| Einheitsfälle dieser Module; neue Durchstichklasse | update / neu | R1 bis R3, D1 bis D4 |
| `docs/user/regelpakete.md`, `docs/user/betrieb-audit.md` | update | `REQUEST_ACTION`; was `evaluations` bei einem Prozess nennt |
| `tools/repo/process-proof/soll.tsv`, `harness/sensors/`, `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Sollform, Beschreibung der neuen Fälle, Matrix, Stempel |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R1 | Paket mit `REQUEST_ACTION`: gültig, mit und ohne `when`; `action` leer, mit 65 Zeichen, mit unzulässigem Zeichen; Feld `decision` daneben; `when` nicht `BOOLEAN`; `when` mit unzulässig verwendetem pseudonymisiertem Attribut | gültig gelesen; sonst `RULE_PACKAGE_REJECTED` mit Regel und Feldpfad | Unit | Form ungeprüft; `when` ohne Typprüfung |
| R2 | `EVALUATE_RULE` nennt `REQUEST_ACTION`; nennt `REJECT` bzw. `SET_CALCULATED_ATTRIBUTE`; Regel eines anderen Typs | zulässig; je `PROCESS_DEFINITION_INVALID` | Unit | jede Wirkung zulässig |
| R3 | `REQUEST_ACTION` mit `when` wahr, falsch, ohne Wert, ohne `when`; danach `BRANCH` | trifft zu, nicht, nicht, zu; der Weg folgt; `decisionId` an der Instanz; keine Version, keine Zeile der Outbox, kein Auftrag, kein Audit aus der Auswertung | Unit, E2E | fehlender Wert trifft zu; Auswertung erzeugt eine Wirkung |
| D1 | zwei `EVALUATE_RULE`, eine zutreffend, danach je Befehlsart mit gebautem Handler: Objekt, Relation, `REPLACE_RELATION`, `ASSIGN_ROLE`, `END_ASSIGNMENT`; ein dritter Regelschritt hinter dem Befehl, ein vierter auf dem nicht genommenen Zweig | zwei Einträge mit Paket, Version und eigener `decisionId`; `matchedRuleIds` nennt die zutreffende, sonst leer; dritter und vierter fehlen; untereinander in der Reihenfolge der Schritte, im Ereignis nach `SPEC-123` | Unit | nur der letzte Schritt; nur zutreffende; Rollenbefehle ohne Einträge |
| D2 | derselbe Befehl wird abgewiesen: Validierung, eigener Vorteil, Wächter mit eigener Aktion; je zwei Versuche | jedes Ereignis `REJECTED` nennt dieselben Einträge | Unit | Einträge allein bei `EXECUTED` |
| D3 | Standwahl: N wirkt; Rückgriff auf O; Wegwechsel, danach ein Befehl auf dem neuen Weg; im Zweifel festgehaltenes Resultat, danach der Entzug | die Einträge gehören zum gewählten Kandidaten und gleichen den Resultaten der Instanz; ohne neue Auswertung ein Eintrag ohne `decisionId`, `matchedRuleIds` leer | Unit | Resultate des gelaufenen Wegs; Resultate von N nach dem Rückgriff; Resultat im Zweifel als Treffer genannt |
| D4 | `REG-E2E-013`, Prozessteil: Befehl nach `EVALUATE_RULE` unter zwei Validierungspaketen und einem Modell; danach ein neuer Stand des Prozesspakets | das Ereignis nennt alle Stände und die `decisionId`; das frühere nennt weiter den früheren Stand; kein Attributwert | E2E | `evaluations` ohne den Regelschritt; Stand zur Lesezeit bestimmt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-461` Nr. 1 und 4 zu `REQUEST_ACTION` | R1, R3; zu `DECIDE` gebaut |
| `SPEC-461` Nr. 5: `effects` | Ausnahme: [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| `SPEC-462` Nr. 3 Satz 1 bis 3 | R2, R3 |
| `SPEC-123` „Ausgewertete Regeln“ a), `SPEC-401` Nr. 3 a): `evaluations` | D1 bis D3; im Zweifel festgehaltenes Resultat: Ausnahme, [slice-648](../open/slice-648-entzug-im-zweifel.md), soweit dort erst gebaut |
| `SPEC-462` Nr. 5 g): dieselben Einträge an jedem Befehl einer Activity | Ausnahme: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) (V7); liegt er vorher auf `main`, trägt dieser Slice die Zelle |
| `REQUEST_ASSIGNMENT` | Ausnahme: [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md), der seinen Handler baut |
| ebenda: Bestimmung vor dem Schreiben; Modell an `END_ASSIGNMENT` | Ausnahme: [slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) |
| ebenda: Funktionstrennungsregeln | Ausnahme: [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) |
| ebenda b), c) | D1, D2 |
| `REG-E2E-013` | Prozessteil D4; Objektteil gebaut (`ValidierungDurchstichTest`) |
| DoD Wirkung / Audit | R1 bis R3 / D1 bis D4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegen in `done/`.
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md),
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) und
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegen auf
`main`. Der Satz zu `evaluations` steht seit dem 2026-12-25 auf
`main`. Kein Slice in `in-progress/`
nennt in §3 `ProcessStepEvaluation.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in
`in-progress/`).
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)
sind keine Vorgänger: Wer von den dreien
später kommt, gleicht `RuleChecker.kt` und `ProcessStepEvaluation.kt` ab. Das
[Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnt.

**Berührung:** [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md) ändert `RulePackage.kt`, `RuleChecker.kt`
und `ProcessStepEvaluation.kt` ebenso; er ist weder Vorgänger noch Nachfolger und läuft nicht daneben.
[slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) ist ebenso kein Nachfolger: Wer als
Zweiter auf `main` geht, führt in `AssignmentGate.kt` die Einträge des Kontexts und des Wächters zusammen, geordnet nach
`SPEC-123`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Audit (D1 bis D4) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Die Resultate des gewählten Kandidaten sind beim Befehl nicht verfügbar; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `evaluations` wächst mit der Zahl der `EVALUATE_RULE` einer Instanz und vergrößert jedes Ereignis — **Ausgang:** bei
  der Closure.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-model`, `blf-rules`,
`blf-engine`, `blf-process`, `blf-api`, `open-iam-access` und die Durchstiche der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
