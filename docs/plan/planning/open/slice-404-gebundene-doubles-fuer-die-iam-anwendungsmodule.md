# Slice slice-404: Gebundene Doubles für die IAM-Anwendungsmodule

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a)) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).

**Berührte Spec-Stellen:** `SPEC-061` (Matrix der Projektkanten) — nur, wenn die Entscheidung unter §3 eine neue
Kante setzt.

**Verantwortlich:** —

**Autor:** Claude (Implementer von `slice-394`, Rückführung „blockiert“). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Es gibt einen Test-Task in `make test`, der die Hauptklassen von `open-iam-identity` und `open-iam-access`
gegen Doubles fährt, die die Vertragsfälle des Testkits bestehen, und darunter ein Double von `RecordStore`, das die
IAM-Tabellen bedient, die diese Module lesen und schreiben. Damit wird `slice-394` startbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug von Durchstich-Fällen — den trägt `slice-394`; dieser Slice liefert nur die Doubles und ihren Ort.
- Keine Prozesstabellen im Double von `RecordStore` — die trägt der Folge-Slice von `slice-392` für die Prozessfälle;
  gemeinsam ist der Weg (Tabellen aus der Deklaration statt fester Vertragstabellen), und wer zuerst startet, legt ihn
  fest.
- Keine Fälle mit zwei Core-Modulen ohne gemeinsame Abhängigkeit — sie sind nach R-6 a) aus `slice-383` Unit von
  `referenzanwendung` und gehören zu `slice-395`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Ort ist entschieden: eine angenommene ADR (oder die Antwort des Architect auf eine bestehende) nennt den
      Test-Task, der `open-iam-identity` und `open-iam-access` mit den gebundenen Doubles fährt, und `.a-check.yml`
      sowie die Build-Dateien folgen ihr; `make architecture-check` grün.
- [ ] Ein Double von `RecordStore` bedient die IAM-Tabellen, die die beiden Module nutzen (Schlüssel, Indizes,
      Vergleich von `Text`, `Uuid` und `DateTime` wie die Deklaration), und besteht die Vertragsfälle des Testkits in
      `make test`; je neuer Tabellenart eine Mutation, die einen Vertragsfall rot färbt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` | neu (Architect) | Ort der Unit-Fälle der IAM-Anwendungsmodule mit gebundenen Doubles |
| `.a-check.yml`, Build-Dateien der gewählten Projekte | update | Kante nach der ADR |
| `blf/testing/blf-testing/src/test/` | update | Double von `RecordStore` mit deklarierten Tabellen |

Befund aus dem Lauf von `slice-394` (Stand `main` `c7473b645`), der diesen Slice trägt:

- **Ort.** Die gebundenen Doubles (`Memory*`, gefahren von `MemoryContracts`) liegen im Testquellsatz von
  `blf-testing` und sind nur in dessen Test-Task erreichbar. Die Allowlist in `.a-check.yml` lässt aus
  `open-iam-identity` und `open-iam-access` in jeder Konfiguration nur `open-iam-api`, `open-iam-domain`, `blf-api`
  und `blf-model` zu, aus `blf-testing` nur Projekte `blf-*`, aus `open-iam-testing` weder die beiden Module noch die
  Testausgabe von `blf-testing`. Allein `referenzanwendung` hat keine Zeile unter `shapes`; dort hinge der Fall an
  einer neuen Anweisung, die die Testausgabe von `blf-testing` in den Test-Klassenpfad legt, und wäre Unit von
  `referenzanwendung`. Beide Wege sind eine Eigenschaft des Builds über einen Slice hinaus und gehen an den Architect.
- **Satzspeicher.** `MemoryRecordStore` bedient allein die Tabellen des Vertrags (`id`, `(grp, rank)`, `code`) und
  weist jede andere mit „Tabelle nicht deklariert“ ab. Die Fälle von `slice-394` lesen und schreiben
  `iam_role_assignment`, `iam_access_grant`, `iam_principal_link`, `iam_principal_state`, `iam_dormant_link`,
  `iam_identity_lifecycle`, `iam_assignment_revision`, `iam_org_revision` und die Quelltabellen über Indizes nach
  `identity_id` und Schlüssel aus `Uuid`. Ein Fake im Testquellsatz eines Moduls wäre ein Fake eines Ports mit
  Vertragsfällen ohne Vertragslauf (Nr. 1 a)).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat den Ort entschieden (ADR `Accepted`), und kein Slice, der
`MemoryRecordStore` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ort und Satzspeicher passen nicht in einen Lauf; dann zuerst
  der Satzspeicher im Test-Task von `blf-testing`, der Ort danach.
- `in-progress` → `open` (blockiert): Die ADR lässt keinen der Wege zu; dann bleiben die Fälle von `slice-394` im
  Durchstich, und die Inventur von `slice-383` stuft sie neu.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert ADR, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Double weicht in Vergleich oder Reihenfolge von PostgreSQL ab (etwa UUID-Ordnung mit Vorzeichen), und ein Fall
  hält das Verhalten des Doubles statt der Zusage; die Vertragsfälle sehen es nur, wenn sie die Ordnung prüfen.
- Ein Weg über `referenzanwendung` stuft die Fälle von `slice-394` zu Unit von `referenzanwendung` um; dann gehen sie
  an `slice-395`, und `slice-394` entfällt.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Architekturregel, Build-Dateien und Testquellen dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen) — das Double ist die Bedingung dafür, dass der Umzug in
`slice-394` nichts verliert.

Alle berührten Sub-Areas GF.
