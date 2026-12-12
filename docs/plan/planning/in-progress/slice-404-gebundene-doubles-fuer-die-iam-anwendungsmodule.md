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

**Bezug:**
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
(Ort A2, Satzspeicher S1, `Accepted`) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a)) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).

**Berührte Spec-Stellen:** `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-111`, `SPEC-299` Nr. 2 f), `SPEC-441` Nr. 9,
`SPEC-446` Nr. 2 und Nr. 3 f), `SPEC-542` Anm. 10 Nr. 1 a) nach dem `Schärft:` der ADR, vom Architect geschrieben ·
`SPEC-082` (Beispiele) zieht der Slice nach (§3).

**Verantwortlich:** Claude (Zweig `slice-404`).

**Autor:** Claude (Implementer von `slice-394`, Rückführung „blockiert“). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die gebundenen Doubles liegen als Test-Fixtures von `blf-testing` und bestehen dort weiter die
Vertragsfälle; die Allowlist lässt die Testkante der vier IAM-Anwendungsmodule darauf zu; das Double von `RecordStore`
bedient jede deklarierte Tabelle der Schemaressourcen, gebunden über Probetabellen an den Vertrag, darunter die
IAM-Tabellen, die `open-iam-identity` und `open-iam-access` lesen und schreiben, nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 1 bis 6.
Damit wird `slice-394` startbar: Er setzt die Kante in die Build-Dateien der beiden Module, wenn er ihre Fälle umzieht
(Nr. 2 a)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug von Durchstich-Fällen — den trägt `slice-394`; dieser Slice liefert nur die Doubles und ihren Ort.
- Keine Kante in einer Build-Datei eines IAM-Anwendungsmoduls — sie kommt nach der ADR (Nr. 2 a)) mit dem Slice, der
  die Fälle des Moduls umzieht; dieser Slice öffnet die Allowlist und belegt sie mit Beispielen.
- Kein Umzug der Prozessfälle — das Double bedient die Prozesstabellen aus ihrer Deklaration mit (Nr. 3); die Fälle
  zieht der Folge-Slice von `slice-392` um.
- Keine Fälle mit zwei Core-Modulen ohne gemeinsame Abhängigkeit — sie sind nach R-6 a) aus `slice-383` Unit von
  `referenzanwendung` und gehören zu `slice-395`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ort nach der ADR Nr. 1, 5 und 6: Doubles unter `src/testFixtures/` von `blf-testing`, nicht veröffentlicht;
      Allowlist in `.a-check.yml` für die vier IAM-Anwendungsmodule und `blf-testing` mit je einem Beispiel je
      geänderter Zeile, darunter `implementation(testFixtures(project(":blf-testing")))` als Befund; Zone von
      `SOLID-ZEIT-01` mit Beispiel in `src/testFixtures/`; `make architecture-check`, `make architecture-fixtures`,
      `make solid-fixtures` grün.
- [ ] Satzspeicher nach der ADR Nr. 3 und 4: Das Double von `RecordStore` liest die Schemaressourcen und bedient die
      deklarierten Tabellen; die Fälle des `RecordStore` laufen über die Probetabellen gegen das Double in `make test`
      und gegen den Persistenzadapter in `make integration-test-blf-persistence-postgresql`; je Form eine Mutation
      (`Defect`), die einen Fall rot färbt; eine Deklaration mit einer Form ohne Probe scheitert beim Laden.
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
| [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md), `spec/specification.md` | neu, update | Ort und Satzspeicher (Architect), erledigt |
| `blf/testing/blf-testing/build.gradle.kts` | update | Plugin `java-test-fixtures`, `testFixturesImplementation(libs.snakeyaml.engine)`, Test-Fixtures aus der Komponente `java` heraus (Nr. 1, 3, 5) |
| `blf/testing/blf-testing/src/test/…/memory/` → `src/testFixtures/` | move, update | Doubles und `Defect`; Move und Inhalt in zwei Commits (`AGENTS.md` §3.3) |
| `blf/testing/blf-testing/src/testFixtures/` | update | Double von `RecordStore` über deklarierte Tabellen (Nr. 3) |
| `blf/testing/blf-testing/src/test/`, Probe-Deklaration als Ressource | neu, update | Probetabellen und Fälle des `RecordStore` (Nr. 4) |
| Integration von `blf-persistence-postgresql` | update | Probetabellen im Paar der DDL, Gleichheitsprüfung vor dem ersten Fall (Nr. 4) |
| `.a-check.yml`, `tools/repo/architecture/beispiele/` | update, neu | Allowlist und Beispiele (Nr. 6) |
| `tools/repo/solid/`, `tools/repo/solid/fixtures/` | update | Zone von `SOLID-ZEIT-01` und Beispiel (Nr. 5) |
| `spec/specification.md` `SPEC-082` | update | Spec-Stelle zieht der Slice nach: Beispiel der Testkante und Beispiel von `ARCH-NEG-32` in `src/testFixtures/` |

Befund aus dem Lauf von `slice-394` (Stand `main` `c7473b645`), der diesen Slice trägt:

- **Ort.** Die gebundenen Doubles (`Memory*`, gefahren von `MemoryContracts`) liegen im Testquellsatz von
  `blf-testing` und sind nur in dessen Test-Task erreichbar. Die Allowlist in `.a-check.yml` lässt aus
  `open-iam-identity` und `open-iam-access` in jeder Konfiguration nur `open-iam-api`, `open-iam-domain`, `blf-api`
  und `blf-model` zu, aus `blf-testing` nur Projekte `blf-*`, aus `open-iam-testing` weder die beiden Module noch die
  Testausgabe von `blf-testing`. Allein `referenzanwendung` hat keine Zeile unter `shapes`; dort hinge der Fall an
  einer neuen Anweisung, die die Testausgabe von `blf-testing` in den Test-Klassenpfad legt, und wäre Unit von
  `referenzanwendung`. Entschieden in
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):
  Test-Fixtures von `blf-testing` mit Testkante der IAM-Anwendungsmodule (A2), nicht `referenzanwendung`.
- **Satzspeicher.** `MemoryRecordStore` bedient allein die Tabellen des Vertrags (`id`, `(grp, rank)`, `code`) und
  weist jede andere mit „Tabelle nicht deklariert“ ab. Die Fälle von `slice-394` lesen und schreiben
  `iam_role_assignment`, `iam_access_grant`, `iam_principal_link`, `iam_principal_state`, `iam_dormant_link`,
  `iam_identity_lifecycle`, `iam_assignment_revision`, `iam_org_revision` und die Quelltabellen über Indizes nach
  `identity_id` und Schlüssel aus `Uuid`. Ein Fake im Testquellsatz eines Moduls wäre ein Fake eines Ports mit
  Vertragsfällen ohne Vertragslauf (Nr. 1 a)). Entschieden in der ADR: S1, Deklaration aus den Schemaressourcen,
  Formen über Probetabellen.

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
  an `slice-395`, und `slice-394` entfällt. Die ADR wählt A2; Ausgang an der Closure.
- Die Kante auf die Test-Fixtures löst Gradle erst in `slice-394` aus einem IAM-Modul auf; dieser Slice belegt allein
  die Allowlist. Scheitert die Auflösung dort, geht sie an den Architect zurück.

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
