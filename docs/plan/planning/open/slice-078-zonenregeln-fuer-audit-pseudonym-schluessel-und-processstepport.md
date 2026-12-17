# Slice slice-078: Zonenregeln für Audit, Pseudonym-Schlüssel und ProcessStepPort

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-013-architekturregeln` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(Scope); [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

**Berührte Spec-Stellen:** `SPEC-082` · `SPEC-076` · `SPEC-454`
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-279`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Drei Regeln, die bis heute das Review hält, stehen als Zeilen in `.a-check.yml`, je mit einem Beispiel:
(1) kein Zugriff auf `PseudonymKeyProvider` oder `PseudonymVault` aus einem Connector oder IAM-Modul (`ARCH-NEG-11`),
(2) kein Zugriff auf `AuditLog` oder `AuditChainStore` außerhalb der Audit-Kette,
(3) kein Import von `ProcessStepPort` außer in den Paketen eines Prozess-Adapters (`ARCH-NEG-20`).
a-check v0.25.0 drückt sie über `forbidden_constructs` je Schicht bzw. `constructs` mit Zonen aus; welche Form je
Regel trägt, entscheidet der Plan nach einer Probe am gepinnten Image. Für `ProcessStepPort` zeigt die Probe zur
Folge-Entscheidung zu a-check: `forbidden_constructs` nimmt `composition_root` aus, und dort liegt der REST-Adapter des
Falls; die Regel braucht `constructs` mit `composition_root: forbid`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ARCH-NEG-19` (Kein Modul einer Activity importiert einen Driving Port) — die Regel erreicht Anwendungen über das
  Testkit, nicht über `.a-check.yml` dieses Repos.
- Logik im Typmodul — ein Test, Träger ist ein eigener Slice.
- Die Zonen der Typmodule und die Kantenprüfung aus Build-Dateien — Gegenstand der Umsetzung der Folge-Entscheidung zu
  a-check v0.25.0.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Regel eine Zeile in `.a-check.yml` und ein Beispiel unter `tools/repo/architecture-fixtures/` mit Eintrag in
      `erwartet.txt`; jedes Beispiel trifft genau seine Zeile
      ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1), rot unter Mutation.
- [ ] Die Sperren gegen echten Code bestehen: `make architecture-check` meldet im Bestand keinen Befund; eine Regel,
      die der Bestand verletzt, steht mit Befund und Ausgang in §6, nicht als stille Ausnahme.
- [ ] Die Zeilen von SPEC-082 für `-11`, `-19`/`-20` und der Skill nennen die Regeln als geprüft; die Zeile im
      Reviewer-Skill „Regel, die kein Gate hält“ verliert die Regeln, die jetzt ein Gate hält.
- [ ] `SPEC-279` ist mit der Regel ARCH-NEG-20 ganz gehalten: §7 nennt je Regel der Stelle die Prüfung (Gate,
      Vertragsfall oder Review), die sie hält.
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
| `.a-check.yml` | update | Drei Zeilen, je eine Regel |
| Beispielbaum der Architektur-Beispiele, `erwartet.txt` | neu / update | Je Regel ein Beispiel, das nur ihre Zeile trifft |
| `harness/sensors/architecture-check.md`, `.harness/skills/reviewer.md` | update | Grenze und Skill-Zeile folgen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Folge-Entscheidung zu a-check v0.25.0 ist angenommen, und die Typen, die die
Regeln nennen (`AuditLog`, `AuditChainStore`, `PseudonymKeyProvider`, `PseudonymVault`, `ProcessStepPort`), liegen als
Ports vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine der drei Regeln braucht eine andere Form als `forbidden_constructs` je Schicht;
  sie gehört dann in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Die Ports, die die Regeln nennen, liegen noch nicht im Code.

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

- Eine Regel trifft im Bestand legitimen Code (etwa die Audit-Kette selbst) — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall`; dieser Slice gibt drei
Zusagen, die das Review hält, ihren Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
