# Slice slice-240: Freigabe und Ausführung der Rückführung prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-239` Nr. 3–4 · `SPEC-236` Nr. 5 · `SPEC-348` Nr. 1, 4–5 und 8 · `SPEC-383` ·
`SPEC-484` Nr. 1

**Verantwortlich:** Codex (Zweig `slice-240`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Fälle der Rückführung prüfen Selbst-`REJECT`, die Reihenfolge von Freigabezustand und Auflösung und den
Stand der Handelnden ohne angebundene Identitätsverwaltung.

**Übernimmt:** `G-167-3` und `G-167-4` sowie die zugehörigen Punkte 6 und 7 aus `slice-216` §1.

- `G-167-3`: Nach `SPEC-484` Nr. 1 darf ein berechtigter Anfordernder seine offene Rückführungsanfrage vor Ablauf
  der Frist mit `REJECT` ablehnen. Bei eingebundener Identitätsverwaltung darf dies auch ein berechtigter Principal
  derselben Person.
  Die Gegenproben halten dieselben Aufrufer bei `APPROVE` gegen die Vier-Augen-Regel aus `SPEC-239` Nr. 3 c).
- `G-167-4`: `SPEC-239` Nr. 4 b) bindet den Provider- und Tresoraufruf nach die Berechtigungs- und Zustandsprüfung.
  Ein gültiges Grant mit injiziertem Ausfall und ein ungültiges Grant bei demselben Ausfall zeigen beide Wege.
- `G-217-3`: `requestedBy` und `approvedBy` führen ohne Identitätsverwaltung allein Aussteller und `principalId`.
  Ein Fall liest beide Werte nach den erfolgreichen Aufrufen und weist künstliche Identitätsfelder ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Mandanten- und Identitätskontext vor der Freigabe — `slice-239`.
- Form der `commandId` und Aufbewahrungsrand — `slice-216`.
- Audit oder Seeder einer produktiven Rückführung — `slice-168` und `wave-004-kern`.

**Spec-Beleg:** `58888604` trägt die Reihenfolge der Auflösung und bestand `make gates` mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-216-spec-review-g4-g5.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Selbst-`REJECT` durch den Principal und durch dieselbe Person folgt der Festlegung. Die Gegenproben
      und der Fall der Freigabe prüfen die tatsächlich geltenden Unterschiede.
- [x] `PSEUDO-E2E-006.16` beobachtet Zustand vor Auflösung und den Ausfall bei einem freigegebenen Grant.
- [x] Ein Fall liest beide vollständigen Actor-Records ohne Identitätsverwaltung. Mutationskatalog und Teil-Vermerk
      spiegeln die beobachtbaren Zusagen.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ReidentificationScenarios.kt`, `ReidentificationPersonScenarios.kt` | update | Entscheidungsfälle und Actor-Records |
| `ReidentificationCodeScenarios.kt`, `MemoryReidentification.kt` | update | Ausfälle, Aufrufe und Zustandsfolge |
| `PseudonymDefect.kt`, `PseudonymViolationTest.kt`, `ContractGateTest.kt` | update | Gegenproben und Bestandsfixture |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Sensor-Bindung und optionale Aufrufbeobachtung |
| `stempel/` | update | Der Prüflauf schreibt gültige Belege |

- `.2` verwendet den berechtigten Anfordernden für beide Entscheidungen. Nach der abgewiesenen Freigabe kann er
  dieselbe offene Anfrage ablehnen. Ohne Berechtigung und am Fristende wird auch seine Ablehnung abgewiesen.
- `.19` verwendet getrennte Principals mit derselben aktiven Personenidentität. `APPROVE` bleibt abgewiesen,
  `REJECT` ist erlaubt. Die vorhandenen Fälle mit einer anderen Person bleiben erhalten.
- `.16` kombiniert die Zustände `REQUESTED` und `USED` mit beiden Ausfällen. Nur ein gültiges Grant erreicht die
  Auflösung. Der getrennte Aufrufzähler deckt frühe Backend-Aufrufe auch bei gleichbleibendem Fehlercode ab.
  Eine optionale Beobachtungs-Facette hält die bisherige Fixture verwendbar.
- `.1` liest die vollständigen Actor-Records nach Anforderung und Freigabe mit unterschiedlichen Ausstellern
  und ohne Identitätsverwaltung. Künstlich ergänzte Identitäts- oder Personenkennungen färben den Fall rot.

Die Fälle behalten Mandantentrennung, einmalige Herausgabe und irreversible Zustandsübergänge als bestehende
Kontrollen. Klartext außerhalb der Rückführungsantwort, Audit-Ereignisse und Scanner bleiben bei den vorgesehenen
E2E-Nachweisen der Umsetzung. Quellen sind `SPEC-239` Nr. 3–5, `SPEC-236` Nr. 5, `SPEC-348` Nr. 4–5,
`SPEC-484` Nr. 1–2 und die Verifikation von `slice-239`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-176` und `slice-217` liegen in `done/`. Die Spezifikation auf `main` bindet
Selbst-`REJECT` und die Reihenfolge der Auflösung.
Kein anderer Slice ändert gleichzeitig dieselben Dateien in `blf-testing`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Fall braucht eine zweite eigenständige Portfamilie.
- `in-progress` → `open`: Eine in §1 genannte Festlegung wird vor dem Nachweis wieder geöffnet.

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

- Selbst-`REJECT` verlangt eine andere fachliche Reichweite als die Freigabe — **Ausgang:** eingetreten und
  belegt. `SPEC-484` Nr. 1 erlaubt die Ablehnung, und `.2` sowie `.19` prüfen beide Entscheidungen.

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

- **Was hat funktioniert:** `PSEUDO-E2E-006.2` und `.19` unterscheiden Selbst-`REJECT` und `APPROVE` beim
  berechtigten Anfordernden und einem zweiten Principal derselben Person. `.16` prüft Zustand und Berechtigung vor
  Schlüsselprovider und Tresor sowie die tatsächliche Auflösung eines gültigen Grants. `.1` prüft beide vollständigen
  Actor-Records ohne IAM. Gegenmutanten färben die zugehörigen Fälle.
- **Was ging anders als geplant:** Der Erstreview fand einen zu früh gelesenen Startwert der Positivmessung. Die
  Messung umschließt jetzt allein die gültige Ausführung. Bestehende Adapteraufbauten erhalten einen Teil-Vermerk,
  falls sie die Aufrufe von Provider und Tresor nicht beobachten können.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten am Code-Stand `e9df26de` mit Exit 0.
  [Erstreview](../../../reviews/2026-12-08-slice-240-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-240-code-review-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-240-verifikation.md).
- **Steering-Loop-Eintrag:** Der Startwert einer Positivkontrolle folgt den Leseproben, damit ein Zugriff der
  beobachteten Operation zugerechnet werden kann. Die Negativkontrolle misst die abgewiesenen Ausführungen separat.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt einen neuen Beleg zur Messgrenze.
- **Folge-Slices:** `slice-216` trägt die Form und Aufbewahrung der Befehlskennung. Die produktive Prüfung des
  Rückführungspfads folgt nach §1 in `wave-004-kern`.
- **Risiken aus §6:** Die Fälle sichern die unterschiedliche Fachentscheidung und die gemeinsamen Eingangskontrollen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` trägt
die Prüfung der Fallorakel gegen §1. `BEO-ALL/spec-luecke-ohne-traeger` trägt den offenen Nachweis.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Der Testkit-Bestand führt einheitliche
Fallkennungen und gezielte Gegenproben. Die Spezifikation bindet die drei Lieferpunkte. Fehlercode, Zustand und
optionale Aufrufbeobachtung belegen die Zusagen am Port. Die Fixture-Erweiterung ist optional und hält den Aufwand
für Bestandsadapter klein.
