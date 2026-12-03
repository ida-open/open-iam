# Slice slice-051: Provisionierung schreibt ihr Audit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-451`

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-051.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Ausgang eines Provisionierungsauftrags auf dem Weg steht als Audit-Ereignis in der Kette des Mandanten
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) c)), und der Nachweis eines Auftrags führt allein
Zuordnungen der Positivliste.

Löst [CO-005](../../carveouts/CO-005-provisionierung-ohne-audit.md) auf. Befunde: Verifikation von `slice-044` V-7,
Verifikation von `slice-041` V-1; [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-9.
Dazu N-M-8 der Nachschau zu `slice-031` (Rest von H-4 des Reviews zu `slice-015`): `SPEC-123` g) bindet die Meldung
`ACCOUNT_MISSING` an eine Identität, und ein verschwundenes Konto kann zu einem Quellobjekt ohne Identität gehören.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Manuelle Entscheidung über einen quarantänierten Auftrag, Neustellen, Änderung der Abbildung, Erstübernahme und Drift
  (`SPEC-123` e) bis g), soweit manuell) — der Weg hat dafür keine Operation; `wave-005-iam` baut
  `open-iam-provisioning` vollständig.
- Die Umsetzung der Meldung `ACCOUNT_MISSING` für ein Quellobjekt ohne Identität im Code — sie gehört zum Drift
  (`SPEC-123` e) bis g)) und liegt bei `wave-005-iam`; dieser Slice legt nur den Satz in der Spezifikation fest.
- Feldmenge und Form des Hashes eines Audit-Ereignisses — ein anderer Vorgang: Die Spezifikation legt sie fest, dieser
  Slice schreibt in der Form, die dort gilt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jeder Ausgang, den der Code kennt — `VERIFIED`, `PERMANENT_FAILURE`, `QUARANTINED` und das Verwerfen als
      überholt —, schreibt atomar mit der Zustandsänderung genau ein Ereignis nach `SPEC-123`, ohne Zugangsdaten,
      Attributwerte und Zielantworttexte. Jeden Ausgang belegt ein Fall der Provisionierung, rot unter Mutation; der
      ganze Weg erreicht allein `VERIFIED`, und `make durchstich-ganzer-weg` prüft dessen Ereignisse für Zuweisung und
      Entzug in der nachgerechneten Kette.
- [ ] `verification.assignments` führt allein gelesene Zuordnungen innerhalb der Positivliste (`SPEC-451` Nr. 3); Fall
      mit einer Rolle außerhalb im Ziel. Ob eine Zuordnung zur Positivliste gehört, entscheiden die Vergleichsregeln des
      Ziels (`SPEC-452` Nr. 2 e)), nicht die Gleichheit von `TargetGrant`, auch vor dem Aufruf.
- [ ] `SPEC-123` g) nennt, was die Meldung `ACCOUNT_MISSING` für ein Quellobjekt ohne Identität trägt (N-M-8); eigener,
      reviewter Commit an `spec/`. Die Umsetzung im Code gehört zum Drift und liegt bei `wave-005-iam`.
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
| `open-iam-provisioning` (`OrderProcessor`, `OrderStateMachine`) | update | Ereignis je Ausgang in der Transaktion des Zustands; Nachweis gefiltert |
| Basiskomposition der Referenzanwendung | update | `AuditWriter` an die Provisionierung |
| `GanzerWegTest`, Tests der Provisionierung | update | Fälle je Ausgang und zum Nachweis |
| `spec/specification.md` | update | `SPEC-123` g): Inhalt der Meldung `ACCOUNT_MISSING` ohne Identität (eigener Commit) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`), und `slice-048` liegt in `done/`; beide ändern `OrderProcessor.kt` und die Basiskomposition.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Ereignis verlangt eine Änderung an `AuditWriter` oder
  einer anderen Deklaration in `blf-api`; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation nennt für ein Ereignis der Provisionierung keinen
  Handelnden, den ein Worker ohne Principal setzen kann.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
