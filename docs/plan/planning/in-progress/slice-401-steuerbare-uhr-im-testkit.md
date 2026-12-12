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

- [x] Uhr und Scheduler nach [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 1 und 2 in der öffentlichen
      API von `blf-testing`; alle schlafenden Fälle und Doubles in der Zone umgestellt; Spec-Stellen aus `Schärft:`
      nachgezogen. Tests binden an die Akzeptanzkriterien von
      [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); die Fälle gegen die
      echten Adapter in der Integrationsstufe bleiben grün.
- [x] `SOLID-ZEIT-01` in `make solid-check` mit Beispiel `ARCH-NEG-32` in `make solid-fixtures`; Mutationsprobe in
      einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6): ein eingefügtes `Thread.sleep` im Testkit und
      ein `await(1, SECONDS)` in einer Testquelle → Exit 1. Keine Ausnahme ohne Grund; §7 nennt jede.
- [x] Messung vorher (Stand des Slice-Starts) und nachher, gleicher Rechner, je zwei Läufe: Dauer von `blf-testing` je
      JDK als Summe der JUnit-Berichte, und `make gates` mit geänderter Testquelle in `blf-testing`. Nachher braucht
      `blf-testing` je JDK höchstens 30 s; §7 nennt die Dauern.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags (Testkit-Dokumentation, `harness/sensors/solid-check.md`,
      `harness/README.md` §Sensors).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

- **Was hat funktioniert:** Die Unit-Stufe schläft nicht mehr. `blf-testing` braucht je JDK rund 17 s statt rund
  285 s, `make gates` mit geänderter Testquelle in `blf-testing` rund drei Minuten statt rund 700 s. Uhr, Testkit und
  Doubles wurden in einem Commit umgestellt (§3); `ContractViolationTest` (645 Fälle) und
  `EngineContractViolationTest` (113 Fälle) treffen ihre Sollmenge weiter, und die Mutationen der Verifikation an der
  Uhr (ohne Schranke, ohne Wecken) machen die Fälle von `ManualContractClockTest` rot, ohne die Test-JVM hängen zu
  lassen. `SOLID-ZEIT-01` hält neue Wartezeiten auf der Wanduhr fern.
- **Was ging anders als geplant:** Die Wandzeit-Schranke der manuellen Uhr stand zuerst bei 5 s und ließ
  `EngineContractsTest` „voller Puffer“ einmal unter Gate-Last fallen; sie steht bei 20 s (Review F-4). Die
  Testserver von `open-iam-connector-keycloak` halten ihre Antwort bis zum Testende statt fester Wandzeit; das zog
  den Konnektor in den Diff (§3).
- **Ausnahme:** `ZEIT-POLICY-BUDGET` in `tools/repo/solid/ausnahmen.txt` deckt `Thread.sleep(1_100)` in
  `TenantModelPolicyTest` (`blf-policy`): Der Fall prüft das Budget des Produktivcodes, das ohne Parameter auf der
  Wanduhr misst ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3 d)). Ablauf 2027-06-30. Weitere
  Ausnahmen gibt es nicht.
- **Messung (DoD-Zeile 3):** gleicher Rechner, Summe der JUnit-Berichte von `blf-testing`.
  - Vorher (Stand des Slice-Starts `15cd2caa5`, Kommentar in `ContractReportTest`): JDK 21 286,3 s und 284,1 s,
    JDK 25 282,4 s und 281,8 s; `make gates` 780 s und 692 s.
  - Nachher, Endstand (`dfc49f2cc` mit Kommentar in `ContractReportTest`, je ein Lauf von `make gates` mit 12G):
    JDK 21 17,3 s und 17,4 s, JDK 25 14,9 s und 15,4 s; `make gates` Exit 0 in 174 s und 183 s. Beide Läufe neben
    einem fremden `make gates` in einem anderen Arbeitsbaum. Die frühere Nachher-Messung (12,7 / 9,5 s und
    13,5 / 11,6 s) lag vor `0f5b27085` bis `8608a5408` und gilt nicht für den Endstand (V-2).
- **Doku-Update:** `docs/user/eigenen-adapter-schreiben.md` (Wahl der Uhr), `harness/sensors/solid-check.md` (Regel,
  `Z01` bis `Z10`, Grenze), `harness/README.md` §Sensors, Hilfetext von `make solid-check`; `SPEC-299` Nr. 2 d),
  `SPEC-087`, `SPEC-111` und `SPEC-082` mit Historie.
- **Review:** [Review](../../../reviews/2026-12-12-slice-401-review.md), nicht merge-blockierend.
  - F-1 (MEDIUM, `sleep` nach statischem Import ohne Befund): behoben in `8608a5408`, Beispiele `Z07` bis `Z10`.
  - F-2 (MEDIUM, Spezifikation sagt die Schranke für jedes Warten zu): behoben, `SPEC-087` nennt allein das Warten
    fremder Fäden, ein Fall in `ManualContractClockTest` zeigt das Warten eines gestarteten Fadens.
  - F-3 (LOW, KDoc-Zeilen über 120 Zeichen): behoben.
  - F-4 (INFO, Schranke koppelt an Last und Taktzahl): angenommen, Evidenz im Register (unten).
  - F-5 (INFO, Takt der Wanduhr 1 ms statt 5 ms): angenommen ohne Änderung; die Integrationseinheit der Persistenz
    braucht für 135 Fälle 83,5 s Testzeit, wie in der Closure von `slice-399` (83 s).
  - F-6 (INFO, fremder Faden stellt die manuelle Uhr vor): angenommen ohne Änderung, Verhalten nach
    [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 1 b); `docs/user/eigenen-adapter-schreiben.md`
    nennt die Bedingung.
  - F-7 (INFO, Hilfetext von `make solid-check`): behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-401-verifikation.md), DoD am Code erfüllt.
  - V-1 (Integrations- und DDL-Stempel ungültig): behoben. `make integration-test` auf `e530a6481` fuhr alle fünf
    Einheiten, die Stempel stehen in `dfc49f2cc`; `make stempel-check` danach ohne ungültigen Stempel.
  - V-2 (Nachher-Messung vor dem letzten Stand der Uhr): behoben, die Messung oben ist auf dem Endstand gefahren.
- **Belege mit Commit:** `git merge --no-ff main` brachte `slice-399` (Konflikt allein in der Historie der
  Spezifikation, beide Zeilen bleiben), Merge `5aa7f88f9`. Darauf `make gates` Exit 0 in 250 s (`contract-test`
  556 Fälle PASS, `solid-check` 0 FAIL, `coverage-check` 0 Module unter der Untergrenze), Stempel in `e530a6481`. Auf
  `e530a6481` nacheinander, je mit 8G: `make durchstich` Exit 0 in 635 s (304 Fälle, 0 rot),
  `make durchstich-keycloak` Exit 0 in 104 s (12 Fälle, 0 rot), `make durchstich-ganzer-weg` Exit 0 in 63 s (1 Fall),
  `make contract-test` Exit 0 in 20 s (556 Fälle PASS, übernommen), `make integration-test` Exit 0 in 215 s (fünf
  Einheiten gelaufen PASS; Integration Archiv 6, Persistenz 135, Keycloak-Konnektor 6 Fälle, dazu die zwei
  DDL-Einheiten), `make stempel-check` Exit 0 in 26 s ohne ungültigen Stempel. `dfc49f2cc` ändert gegenüber
  `e530a6481` allein `stempel/`.
- **Risiken aus §6:**
  - Ruheerkennung verfehlt einen Faden außerhalb der Uhr: **entfallen** — kein Double des Bestands blockiert
    außerhalb der Uhr (Review, Negativbefunde zu den Doubles), die längste Suite braucht 3,4 s. Der einmalige Ausfall
    unter Last war die Schranke unter Last, kein Faden außerhalb der Uhr (F-4); er steht im Register.
  - Ein Fall verliert beim Umbau seine Aussage: **entfallen** — `ContractViolationTest` und
    `EngineContractViolationTest` treffen auf dem Endstand je JDK ihre Sollmenge (645 und 113 Fälle, 0 rot); die
    Mutationen M1 und M2 der Verifikation zeigen, dass die Fälle der Uhr ihre Aussage tragen.
- **Lerneintrag (geschärfte Regel, Review und Verifikation):** Die Nachher-Messung der DoD lief vor vier Commits, die
  Uhr, Schranke und Fälle noch änderten; die Werte lagen unter denen des Endstands (V-2). Daraus: Eine Messung, die
  eine DoD-Zeile belegt, läuft auf dem Stand, der nach `main` geht; ändert ein späterer Commit den gemessenen Code,
  läuft sie neu, und §7 nennt den Commit des gemessenen Stands. Durchsetzung: Review und Verifikation.
- **Beobachtungs-Register:** Evidenz `slice-401` zu `BEO-ALL/flackernder-fall-unter-last`
  ([Eintrag](../observations/BEO-ALL/flackernder-fall-unter-last/observation.md)), viertes Auftreten; der Eintrag ist
  schon verkörpert (`.harness/skills/reviewer.md` §Prüfungen), der Stand bleibt. Kein offener Eintrag erreicht mit
  diesem Slice die Schwelle 3.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testkit,
Testquellen, Prüfer und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen; Treffer
`BEO-ALL/flackernder-fall-unter-last` (Fälle, die bis zur Zeitgrenze warten). Der Slice schreibt dort fort, wenn ein
umgestellter Fall dazugehört.

Alle berührten Sub-Areas GF.
