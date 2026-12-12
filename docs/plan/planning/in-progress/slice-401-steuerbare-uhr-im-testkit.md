# Slice slice-401: Steuerbare Uhr im Testkit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** `SPEC-299` (Nr. 2 d)) · `SPEC-087` · `SPEC-111` · `SPEC-082`.

**Verantwortlich:** Claude (Zweig `slice-401`).

**Autor:** Claude (Architect). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Unit-Stufe schläft nicht mehr. Das Testkit führt die Uhr der Fälle nach
[ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 1, Fälle und Doubles warten auf ihr, und
`SOLID-ZEIT-01` hält neue Wartezeiten auf der Wanduhr fern.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umstellung von Fällen gegen echte Adapter (`src/integration`, Durchstiche, Messung) — sie behalten die Wanduhr
  ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 2).
- Keine Wartezeit im Produktivcode (Worker) — außerhalb der Zone der Regel, Nr. 3 a) der ADR.
- Keine Regel in a-check — a-check erreicht die Testquellen nicht und kennt keine Ausnahme (§Kontext der ADR).
- Keine weiteren Test-JVMs je Task — Alternative B der ADR.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Uhr und Scheduler nach [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 1 und 2 in der öffentlichen
      API von `blf-testing`; alle schlafenden Fälle und Doubles in der Zone umgestellt; Spec-Stellen aus `Schärft:`
      nachgezogen. Tests binden an die Akzeptanzkriterien von
      [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); die Fälle gegen die
      echten Adapter in der Integrationsstufe bleiben grün.
- [ ] `SOLID-ZEIT-01` in `make solid-check` mit Beispiel `ARCH-NEG-32` in `make solid-fixtures`; Mutationsprobe in
      einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6): ein eingefügtes `Thread.sleep` im Testkit und
      ein `await(1, SECONDS)` in einer Testquelle → Exit 1. Keine Ausnahme ohne Grund; §7 nennt jede.
- [ ] Messung vorher (Stand des Slice-Starts) und nachher, gleicher Rechner, je zwei Läufe: Dauer von `blf-testing` je
      JDK als Summe der JUnit-Berichte, und `make gates` mit geänderter Testquelle in `blf-testing`. Nachher braucht
      `blf-testing` je JDK höchstens 30 s; §7 nennt die Dauern.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (Testkit-Dokumentation, `harness/sensors/solid-check.md`,
      `harness/README.md` §Sensors).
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
| `blf/testing/blf-testing/src/main/` (`ContractSupport.kt`, `EngineContractSupport.kt`, Szenarien, `pki/TestPki.kt`) | neu, update | Uhr der Fälle, Nr. 1 a) und b) der ADR |
| `blf/testing/blf-testing/src/test/` (Doubles unter `memory/`, Fälle, `ManualContractClockTest`, `DynamicTestTimeout` mit `junit-platform.properties`) | update | Nr. 1 c); Schranke jedes Wartens auf der Uhr; die Vorgabe nach Nr. 2 auch an dynamischen Tests, die Jupiter allein an Methoden setzt |
| `src/test` weiterer Module mit Treffern (`blf-process`, `blf-security`, `open-iam-provisioning`, `open-iam-connector-keycloak`) | update | Zone der Regel: Warten ohne Frist, `settle` umbenannt; die Testserver des Konnektors halten ihre Antwort bis zum Ende des Tests statt fester Wandzeit |
| `tools/repo/solid/ausnahmen.txt` | update | Ausnahme nach Nr. 3 d) der ADR für `blf-policy`: Der Fall prüft das Budget des Produktivcodes, das ohne Parameter auf der Wanduhr misst |
| `build-logic/` (Test-Task) | update | Vorgabe gegen Hänger, Nr. 2: `junit.jupiter.execution.timeout.default` = 2 min, der längste Fall des Bestands braucht rund 17 s |
| `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh`, `tools/repo/gradle.sh`, Prüfer unter `tools/repo/solid/pruefer/`, `tools/repo/solid/fixtures/` | update | Regel und Beispiel `Z01` bis `Z06`, Nr. 3; die Zone reicht als Liste an den Prüfer |
| `spec/specification.md` | update | `Schärft:` der ADR |
| `harness/sensors/solid-check.md`, `harness/README.md` §Sensors, `docs/user/eigenen-adapter-schreiben.md` | update | Regel, Beispiel und Wahl der Uhr für eigene Adapter |
| `stempel/` | update | Stempel der Läufe |

Die Messung „vorher“ läuft vor dem ersten Code. Die Doubles teilen sich `ContractTiming` der Fälle; ein Paar allein auf
der manuellen Uhr bliebe neben den übrigen auf der Wanduhr nicht stehen. Darum ein Commit für Uhr, Testkit und Doubles,
einer für die weiteren Module und die Vorgabe gegen Hänger, einer für Regel und Beispiel, einer für Spec und Doku.

Nach dem [Review](../../../reviews/2026-12-12-slice-401-review.md): F-1 bis F-3 und F-7 behebt ein Commit. `sleep` auf
einer statisch importierten Einheit und ohne Empfänger nach statischem Import aus `Thread` treffen die Regel, mit
`Z07` bis `Z10`. `SPEC-087` schränkt die Wandzeit-Schranke auf das Warten fremder Fäden ein. Ein Fall in
`ManualContractClockTest` zeigt das Warten eines gestarteten Fadens ohne eigene Schranke. F-4 bis F-6 sind angenommen,
ohne Änderung am Code: F-4 geht an der Closure ins Register, F-5 und F-6 beschreiben das Verhalten nach der ADR.
Belege auf `8608a5408`: `make solid-fixtures` Exit 0 (29 Beispiele, 56 Befunde), `make gates` Exit 0 in 119 s
(`contract-test` 556 `PASS`, `coverage-check` 0 Module unter der Untergrenze), der neue Fall braucht 0,3 s je JDK.
Gegenprobe im Wegwerfbaum: Prüfer und Skript von `9993db45d` mit den neuen Beispielen, `make solid-fixtures` Exit 2,
es fehlen die vier Befunde aus `Z07` und `Z08`. Last: ein fremder `make gates` lief daneben, ohne Wartezeit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) ist `Accepted` — erfüllt
am 2026-12-12. Startet vor `slice-389` und den übrigen offenen Slices der Welle; `slice-396` darf daneben laufen.
`open-iam-connector-keycloak` fasst der Slice erst nach der Closure von `slice-388` an.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- Zu groß: Der Implementer schneidet im selben Slice weiter nach Paaren aus Double und Fällen (§3); kein neuer Slice.
- `in-progress` → `open` (blockiert): Ein Double lässt sich nicht auf die Uhr stellen, ohne außerhalb von ihr zu
  blockieren (Nr. 1 b) der ADR); dann geht die Frage an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Messung, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Ruheerkennung von `advance` verfehlt einen Faden, der außerhalb der Uhr blockiert; der Fall endet erst an der
  Wandzeit-Schranke. Die Messung zeigt es.
- Ein Fall verliert beim Umbau seine Aussage (Abwesenheit nur behauptet). Die Mutationsprobe der Fälle in
  `ContractViolationTest` und `EngineContractViolationTest` muss vorher und nachher dieselbe Sollmenge treffen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register · `grundlagen-traceability.md` §Herkunfts-Anker.

Die Closure-Notiz entsteht aus den Lauf-, Mess-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testkit,
Testquellen, Prüfer und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen; Treffer
`BEO-ALL/flackernder-fall-unter-last` (Fälle, die bis zur Zeitgrenze warten). Der Slice schreibt dort fort, wenn ein
umgestellter Fall dazugehört.

Alle berührten Sub-Areas GF.
