# Slice slice-205: Lücken der Ports von Provisionierung und Zielkonfiguration – Architect-Entscheid, danach Fälle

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
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-408` · `SPEC-483` · `SPEC-119` · `SPEC-348` · `SPEC-288` · `SPEC-314` · `SPEC-126`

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

**Ziel:** Die Lücken, die `slice-195` bei `TargetMappingPort`, `TargetAdoptionPort` und `ProvisioningOrderPort` als
„Architect-Frage, Träger offen“ führte, stehen — soweit sie Lücken sind — in der Spezifikation fest, und Fälle, Doubles
und Teil-Vermerke in `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der Architect
entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wo es schweigt, schärft die
Spezifikation und kennzeichnet die Lesart. Quelle ist §3 „Architect-Fragen“ von `slice-195` samt der Verifikation
(V-2, V-3, V-4); die Nummern sind die dort geführten, der Wortlaut ist übernommen:

1. Reihenfolge von Berechtigung, `limit` und Existenz bei `list` und `readDerivation` (`SPEC-288` führt diese Listen
   nicht, `SPEC-314` Nr. 8 e) gilt für die Ports der Governance); `POR-SC-02` und `-03` halten sie als Teil-Vermerk.
3. `openChange` liefert allein die `PENDING`-Änderung der Art; die Spezifikation nennt „offen“ nur in `open_target_id`
   (`SPEC-408` Nr. 2 d)).
4. `REJECT` durch den Vorlegenden: `SPEC-408` Nr. 5 c) nennt keinen Personenvergleich, `SPEC-348` Nr. 8 nennt
   „Freigebender“.
5. `version` einer beendeten Änderung nach einem Übergang: nicht lesbar, die Zustandsabweisung nutzt die Version und
   die nächsthöhere.
6. `TARGET_CHANGE_PENDING`, `TARGET_CHANGE_STATE_INVALID`, `PROVISIONING_ORDER_STATE_INVALID`,
   `PROVISIONING_RESUME_REJECTED`: `ErrorCode` führt sie nicht; die Fälle prüfen die Abweisung ohne Code.
7. `decide` erhöht die `version` des Auftrags: `SPEC-483` Nr. 5 nennt es nicht, es folgt aus dem Compare-and-Set;
   `POR-SC-04` nimmt es an.
8. Eine offene Änderung der Erstübernahme verfällt auch bei schon ausgeschalteter Einstellung: `SPEC-408` Nr. 4 a)
   nennt für diesen Fall allein, dass die Version bleibt; `ADP-SC-10` nimmt es an.
9. Zweite `PERSON`-Identität derselben Person bei `ProvisioningOrderPort.decide` auf einen Auftrag zur eigenen Person
   (Verifikation von `slice-195`, V-4): Schließt `SPEC-348` Nr. 13 („jede Regel, die zwei Handelnde unterscheidet oder
   einen Betroffenen ausschließt“) die Regel von `SPEC-119` Nr. 3 e) ein, oder gilt allein die Aufzählung, die
   `SPEC-119` nicht nennt? Für Abbildung und Erstübernahme ist der Fall gebaut (`SPEC-408` Nr. 6); bei `decide` prüft
   `POR-SC-05` allein die Identität des Aufrufers.
10. Die übrigen Zeilen „Architect-Frage, Träger offen“ aus §3 von `slice-195`: Fehleinträge der Neuableitung
    (`failures`, `QUARANTINED`, `resumeDerivation` mit Wirkung), Audit, Ereignisse, Systemkontext, Wiederholung nach
    Abweisung, Berechtigung je Auftrag am Quellobjekt bei `decide`. Der Architect nennt je Punkt, ob die Spezifikation
    ihn schon festlegt (dann fehlt nur der Fall) oder eine Lücke bleibt.

Die Nummer 2 der Fragen aus `slice-195` ist **von der Spezifikation entschieden** (`SPEC-126`, `SPEC-483` Nr. 5:
Berechtigung vor Existenz): Kein Architect-Anlass, der Fall für `decide` und `resumeDerivation` — eine unbekannte
Kennung ohne Berechtigung ist `ACCESS_DENIED`, vor jeder Aussage über Existenz — gehört in die Fälle (Punkt 2 der DoD).
Baut `slice-195` den Fall in seiner Nacharbeit schon (Verifikation V-3), entfällt er hier.

**Vorprüfung gegen die Spezifikation** (Lesung des Planners, keine Entscheidung; der Architect bestätigt oder
verwirft die Lesart in seinem Entscheid, eine bestätigte Lesart ist keine Lücke mehr und bleibt ein Fall): Alle
übrigen Fragen sind Lücken im Sinn von `slice-194` und `slice-200`: Die genannten Stellen schweigen zum Gefragten.
Frage 9 entscheidet erst die Lesart des Architects; der Planner schlägt keine vor, weil die Aufzählung in
`SPEC-348` Nr. 13 auch Fälle nennt, die ihr erster Satz allein schon trüge.

**Geprüft vor dem Schnitt, nicht doppelt getragen:**

- `slice-200` trägt die elf Fragen der Governance-Ports; Frage 9 dort (Voreinstellung und Obergrenze von `limit`,
  `SPEC-288`) und Frage 1 hier fallen in dieselbe Klasse (Listen mit `limit`), und der Entscheid kann beide zugleich
  beantworten. `slice-200` Frage 3 (Code bei unbekannter Kennung) ist verwandt mit der Klärung am Ende der Fragen,
  die Kennungen sind verschieden.
- `slice-197` (`done/`) hat Frage 7 (Beginn und Schritt von `version`) und Frage 10 (`SPEC-288`) für die Ports von
  Zugriff und Rollen behandelt: Der Architect liest dort zuerst, ob dieselbe Regel die Fragen 5 und 7
  (`version` einer beendeten Änderung, `version` nach `decide`) und Frage 1 trägt, bevor er eine zweite Regel setzt.
- `slice-204` trägt `InventoryPort` und die übrigen Operationen von `ProvisioningOrderPort` und schließt diese Fragen
  ausdrücklich aus; was der Lauf dort an Lücken findet, steht in dessen §7.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Szenarien, die `slice-195` gebaut hat — sie bleiben; dieser Slice trägt nur, was dort mangels Festlegung als
  Teil-Vermerk steht, und den Fall der Berechtigung vor Existenz bei `decide` und `resumeDerivation`.
- Die Szenarien von `InventoryPort`, `resumeTarget`, `releasableTargets` und `confirmAccountRelease` — `slice-204`.
- Fehlercodes, die `ErrorCode` nicht führt, und die Umsetzung der Ports in `open-iam-provisioning` — `wave-005-iam`;
  ein Fall nennt nur Codes, die `ErrorCode` führt (Frage 6 entscheidet, ob die Fälle bei der Abweisung ohne Code
  bleiben).
- Szenarien zu den Punkten aus Frage 10, die die Spezifikation schon festlegt — sie sind neue Szenarien, keine Fälle zu
  einer Lücke; der Planner legt dafür bei der Closure einen Folge-Slice an (Datei in `open/`), sobald der Architect
  sie benennt.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Fragen 1, 3 bis 10 aus §1 sind entschieden — als Festlegung in `SPEC-408`, `SPEC-483`, `SPEC-119`,
      `SPEC-348`, `SPEC-288` und `SPEC-314` oder als bestätigte Lesart (Architect, Lastenheft zuerst, mit
      Lesart-Kennzeichnung je Lücke); eine Lücke, die der Architect hinter den Port legt, steht mit dieser Angabe in
      §7. Frage 2 ist von der Spezifikation entschieden (`SPEC-126`, `SPEC-483` Nr. 5) und braucht keinen Entscheid.
- [ ] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls (`MAP-SC`, `ADP-SC`, `POR-SC`)
      in `open-iam-testing` mit einer Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen; dazu
      der Fall „unbekannte Kennung ohne Berechtigung ist `ACCESS_DENIED`“ für `decide` und `resumeDerivation`; die
      Teil-Vermerke und Lesarten von `slice-195` fallen weg, wo die Festlegung sie schließt.
- [ ] Doku und Register: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
- [ ] `make gates` grün.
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
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-408`, `SPEC-483`, `SPEC-119`, `SPEC-348`, `SPEC-288`, `SPEC-314`; nicht dieser Lauf |
| `iam/testing/open-iam-testing/src/main` | update | Szenarien `MAP-SC`, `ADP-SC`, `POR-SC` und die Fixtures, soweit eine Festlegung sie ändert; Teil-Vermerke |
| `iam/testing/open-iam-testing/src/test` | update | Doubles der drei Ports, Kataloge und Mengengleichheit in `ViolationTests` je Festlegung |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

## 4. Trigger

<!-- BEDIENHINWEIS: Beispiele — "Wenn Welle X done." / "Wenn Carveout CO-NN
aufgeloest." -->

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` entscheidet die Fragen 1, 3 bis 10,
`slice-195` und `slice-204` liegen in `done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` ändert
(`slice-199`, `slice-200`, `slice-201`, `slice-202`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit
der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als einen der drei Ports in der
  Form des Aufbaus; der Slice teilt sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-195` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle, oder `slice-143` ändert eine
  Signatur nach.

## 5. Closure-Trigger

<!-- BEDIENHINWEIS: z.B. "DoD vollstaendig + PR gemerged + Closure-Notiz
geschrieben." -->

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als ein Szenario von `slice-195` sie liest (etwa `ADP-SC-10` zu
  Frage 8 oder `POR-SC-04` zu Frage 7); Fälle und Doubles von `slice-195` sind dann nachzuziehen — **Ausgang:** bei
  Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa die Version einer beendeten Änderung, wenn das Double sie fest
  setzt); sie steht als Teil-Vermerk statt als Fall — **Ausgang:** bei Closure.
- Die Entscheide zu den Fragen 1, 5 und 7 fallen von denen zu `slice-197` und `slice-200` auseinander (verschiedene
  Muster für dieselbe Klasse von Datensätzen und Listen) — **Ausgang:** bei Closure.
- Der Fall „unbekannte Kennung ohne Berechtigung“ liegt schon in `slice-195` gebaut vor, und Punkt 2 der DoD nennt ihn
  zusätzlich — **Ausgang:** bei Closure (der Fall wird nicht doppelt gebaut).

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Fragen aus
`slice-195` stehen hier, nicht als „Architect-Frage, Träger offen“; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
