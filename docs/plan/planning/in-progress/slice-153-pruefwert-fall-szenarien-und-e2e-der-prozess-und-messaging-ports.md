# Slice slice-153: Prüfwert-Fall, Szenarien und E2E der Prozess- und Messaging-Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).

**Berührte Spec-Stellen:** `SPEC-429` Nr. 11 · `SPEC-454` Nr. 12 · `SPEC-491` Nr. 5 · `SPEC-299` Nr. 2 · `SPEC-081`

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-153`

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle und Szenarien, die
[`slice-139`](../done/wave-002-ports/slice-139-prozess-messaging-und-observability-ports.md) als „Benannt statt
gebaut“ führt,
laufen gegen die Umsetzungen des Kerns: der Prüfwert-Fall `MSG-CT-15` (`SPEC-429` Nr. 11 f)) gegen `MessageIntakePort`
aus `blf-engine`, die Szenarien `REG-E2E-018` und `SEC-95` gegen `ProcessStepPort` und `E2E-040` und `SEC-93` gegen
`ProcessInstanceQueryPort` aus `blf-process` (`SPEC-454` Nr. 12 e)).

**Herkunft:** `slice-139`, §3 „Benannt statt gebaut“ und Review F-1 bis F-3. Der Fall und die Szenarien brauchen die
Umsetzungen; der Testkit-Ersatz von `slice-139` ist keine (`SPEC-454` Nr. 12 e)), und kein anderer Slice nennt sie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzungen von `MessageIntakePort`, `ProcessStepPort` und `ProcessInstanceQueryPort` selbst — `wave-004-kern`;
  dieser Slice schreibt Fall und Szenarien dagegen und startet erst, wenn sie in `done/` liegen.
- `MSG-CT` und `PRC-CT` gegen Kafka, NATS und Temporal sowie `MSG-E2E-009`, `MSG-E2E-010` und `PRC-E2E-001` —
  `wave-006-adapter`; sie brauchen die Adapter und ihre Testumgebungen.
- Die Angleichung der Typen in `Process.kt` an `SPEC-457` und `SPEC-401` (`StepInputs.trace`, `ProcessDeclarations`,
  `ProcessCommands`) — Zeile `wave-004-kern` der Roadmap, mit Trigger.
- Die Zahlen, Orakel und Typen der Fälle von `slice-139` nach der Festlegung der Spezifikation (`delay`, Untergrenzen,
  `end(result)`, `Registration`) — sie gehören in `slice-139` selbst.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `MSG-CT-15` (`SPEC-429` Nr. 11 f) und i)) steht im Testkit mit den Mitteln des Aufrufers (Umsetzung von
      `MessageIntakePort`, anstehende Verarbeitung unter einer `eventId`), läuft in `blf-engine` grün gegen die
      Umsetzung und rot gegen eine, die ein verändertes `type` oder Byte in `body` nicht abweist; ohne die Mittel führt
      der Bericht den Fall nicht als bestanden (`SPEC-081`).
- [ ] `REG-E2E-018` und `SEC-95` laufen gegen `ProcessStepPort`, `E2E-040` und `SEC-93` gegen
      `ProcessInstanceQueryPort`, je gegen die Umsetzung in `blf-process`, grün; was ein Lauf braucht, das es noch nicht
      gibt, steht im Bericht als Lücke, nicht als bestanden.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf-testing` (`main`) | update | `MSG-CT-15` mit den Mitteln des Aufrufers; Soll-Liste führt die Kennung |
| `blf-engine` (`test`) | neu | Lauf von `MSG-CT-15` gegen die Umsetzung von `MessageIntakePort`, mit Verletzung |
| `blf-process` (`test`) | neu | Szenarien `REG-E2E-018`, `SEC-95`, `E2E-040`, `SEC-93` gegen die Umsetzungen der beiden Driving Ports |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-139`](../done/wave-002-ports/slice-139-prozess-messaging-und-observability-ports.md)
liegt in `done/`. [slice-277](../done/slice-277-produktiven-nachrichteneingang-anbinden.md) und
[slice-278](../done/slice-278-produktive-prozessports-anbinden.md) liegen in `done/` und liefern
`MessageIntakePort` in
`blf-engine` sowie `ProcessStepPort` und `ProcessInstanceQueryPort` in `blf-process`. Kein Slice in `in-progress/`
ändert `MessagingContract` oder die Szenarien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Szenario braucht die Referenzanwendung oder PostgreSQL;
  der Slice schneidet es ab und führt es mit dem E2E-Gerüst.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-429` Nr. 11 oder `SPEC-454` Nr. 12 ändert Aufbau oder Orakel.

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

- `MSG-CT-15` braucht eine anstehende Verarbeitung unter einer `eventId`, die nur der Kern herstellt; der Aufbau ist
  nicht über eine Operation des Ports herstellbar (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`) — **Ausgang:** bei
  Closure.
- Die Umsetzungen entstehen in mehreren Slices von `wave-004-kern`; der Start wartet auf die letzte von ihnen —
  **Ausgang:** bei Closure.
- Die Mittel des Aufrufers der Fälle von `ProcessExecution` (Neustart von Engine und Worker, Erreichbarkeit der
  Engine, Ersatz von `ProcessStepPort` mit Aufrufjournal, Wartezeit) stehen im Testkit (`ProcessExecutionSubject`,
  `ScriptedStepPort`), nicht in `SPEC-454` Nr. 12
  (`BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`); der Architect legt sie vor dem Start in Nr. 12 fest,
  wie `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7 sie führen — **Ausgang:** bei Closure.
- Ein Szenario ist nach Lesung äquivalent zu einem, das der Kern schon trägt (`REG-E2E-018` und `SEC-95` überlappen) —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`: der Aufbau von `MSG-CT-15` über die
Mittel des Aufrufers; `BEO-ALL/abschliessende-liste-unvollstaendig` (offen): die Menge der Szenarien ist die aus
`SPEC-454` Nr. 12 e) und `SPEC-491` Nr. 5.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
