# Slice slice-328: Abdeckungsziel mit Durchstichen entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und Nr. 9 ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 3. Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** `SPEC-537` Anm. 8 Nr. 6 und Nr. 9 · `SPEC-538` · `SPEC-539`.

**Verantwortlich:** Claude (Zweig `slice-328`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet mit einer Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) für **jedes Modul mit
Hauptcode** außer den Testkits, woran die Welle das Zeilenziel nach `SPEC-538` misst und wie sie die Messung der
Durchstiche hält; die Spezifikation trägt die Entscheidung. Gebaut wird allein die Nachrüstung von
`make coverage-check`, mit der das Gate die Fitness Function der ADR hält: Eine Kennung der Herkunft gilt nur, wenn
sie eine Einheit des letzten `make test` ist und auf dem Übersetzungsziel ihres Projekts gemessen; das entscheidet
`tools/repo/stempel.sh gemessen`. Die
zweite Messgröße der Welle, die Abdeckung der Festlegungen aus Spezifikation und Lastenheft durch Tests, entscheidet und
baut [slice-342](../open/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md). Die ADR beantwortet:

**Vorgaben des Operators (2026-12-10)** — die Folge-ADR hält sie fest und begründet sie, sie entscheidet sie nicht neu:

- **zu a):** Das Ziel von 80 % misst allein die Unit-Tests aus `make test`. Dass Module vor allem über die Durchstiche
  getestet sind, ist historisch bedingt und wird mit Unit-Tests aufgeholt, nicht über die Durchstiche angerechnet.
- **zu b):** `make durchstich-abdeckung` ist ein Diagnosewerkzeug: Es zeigt, welche Zeilen bisher allein die
  Durchstiche erreichen, läuft bei Bedarf und hat keinen Pflichtlauf an der Closure nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3; die Folge-ADR schärft dafür
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- **zu d):** Das Skript aus slice-327 bleibt; kein Umbau auf `JacocoReport` und `org.jacoco.ant`. Es rechnet mit
  derselben Auswertung wie das Gate.

**Aus der Closure von slice-327** (Reports unter `docs/reviews/`): Der Bericht nennt je Modul Zählwerte, nicht die
Zeilen selbst; die Folge-ADR beschreibt das Werkzeug wie `harness/sensors/durchstich-abdeckung.md` („zeigt je Modul, wie
viele Zeilen die Durchstiche über `make test` hinaus erreichen“) und übernimmt „welche Zeilen“ aus der Vorgabe zu b)
nicht (V-6 in `2026-12-10-slice-327-verifikation-r2.md`). Der Haken der Messung liegt in `openiam.stempel.gradle.kts`
und `tools/repo/gradle.sh`, Eingängen jeder Einheit: Jede Änderung am Messlauf lässt alle Einheiten fahren; die
Folge-ADR nennt diese Kosten bei Frage d) (F-8 in `2026-12-10-slice-327-code.md`).

- **a) Bezugsgröße.** Bezieht sich das Ziel von 80 % nach `SPEC-538` auf die Abdeckung durch `make test` zusammen mit
  den Durchstichen?
- **b) Regelmäßiger Lauf.** Wann wird die Messung der Durchstiche gefahren und woran gehalten, etwa an jeder
  Welle-Closure mit eigener Untergrenze, weiterhin außerhalb von `make gates`
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md))?
- **c) Gate — gesetzt, nicht zu entscheiden.** `make coverage-check` bleibt in `make gates` die Sperrklinke der Tests
  ohne Testumgebung und liest die Messdateien der gestempelten Einheiten
  ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)); ohne Stempel dauert `make gates` zu lange.
  Die ADR nennt, wie sich die Untergrenzen nach `SPEC-539` zur Bezugsgröße aus a) verhalten.
- **d) Werkzeug des Messlaufs.** Ersetzt Standard-Gradle das Skript aus slice-327 — das Plugin `jacoco` an den Tasks
  der Durchstiche mit `JacocoReport` und `org.jacoco.ant`, das nach
  [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 3 ohne neue ADR hinzukommen darf? Nur für
  die Messung der Durchstiche zu prüfen: Sie sind nie gestempelt; das Gate bleibt bei Agent und Core.
- **Teil von b) — Einordnung gegenüber den Closure-Pflichten.** Ist der Messlauf ein Target nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 mit Pflichtlauf an der Closure
  nach Nr. 3, oder ein Messwerkzeug wie in Nr. 4, das allein `make skalierungsmessung` beim Namen nennt? Der Lauf fährt
  dieselben Durchstiche und endet bei einem roten mit Exit 2, er prüft also mit. Bis zur Entscheidung gilt Nr. 3
  wörtlich. Anlass ist der Befund F-1 im Code-Review von slice-327 (Report vom 2026-12-10 unter `docs/reviews/`,
  liegt mit dessen Merge auf `main`); die Folge-ADR schärft dafür
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), nicht nur
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).

**Grundlage** ist der erste Bericht von `make durchstich-abdeckung` aus
[slice-327](../done/slice-327-abdeckung-durch-die-durchstiche-messen.md), `bericht.tsv` im Verzeichnis
`durchstiche` der Belege zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
(Stand `0999b2e7d`, mit dem Merge `f1dc964a1` auf `main`). Zeilen, zusammen mit den Durchstichen gegen
`make test` allein, auf ein Zehntel abgeschnitten wie der Bericht: Jedes Modul mit Hauptcode liegt zusammen über 80 %
außer `open-iam-api` (71,9 % gegen 71,7 %, die Durchstiche decken dort fast nichts dazu); etwa `blf-policy` 84,7 % gegen
15,1 %, `blf-security` 96,1 % gegen 29,1 %, `open-iam-identity` 94,5 % gegen 9,6 %, `blf-persistence-postgresql` 95,5 %
gegen 23,2 %, `blf-archive-postgresql` 87,0 % gegen 0,0 %, `referenzanwendung` 84,4 % gegen 19,0 %, `blf-engine` 91,3 %
gegen 64,2 %. Nach der Vorgabe zu a) zählt allein die zweite Zahl; was die Durchstiche schon ausführen, holen Fälle
ohne Testumgebung auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Abdeckung der Festlegungen (Tag-Form, Erzeuger, Matrix) und keine Antwort darauf, wo die Durchstiche Code nur
  ausführen, statt Kriterien zu prüfen — das trägt slice-342; die Zeilenabdeckung misst Ausführung.
- Keine Fälle für Module und kein Umbau von `make coverage-check` — Fälle schreiben die Modul-Slices; das Gate bleibt
  nach c). Ausgenommen ist allein die Nachrüstung aus dem Ziel: Eine Kennung der Herkunft, die keine Einheit des
  letzten `make test` ist oder nicht auf dem Übersetzungsziel ihres Projekts gemessen, endet mit Exit 2, mit Fällen in
  `make coverage-fixtures` (Design-Review der ADR, F-1, F-11, F-12).
- Keine Ausnahme vom Pflichtlauf der Durchstiche für Diffs allein unter `src/test/` oder in den Untergrenzen und kein
  neues Gate dafür — Entscheid des Operators vom 2026-12-11; die ADR führt die Ausnahme als verworfene Option T3,
  `SPEC-054` und die Träger in `.claude/` bleiben unverändert.
- Keine Änderung an den offenen Modul-Slices außer zwei Angleichungen (§3) — die DoD-Zeile zu den Durchstichen
  folgt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), und die Pläne mit
  JDBC-Rand folgen Nr. 7 und Nr. 8 der ADR; Liefer-Punkte, Gegenstand und Reihenfolge bleiben, wie der Planner sie
  geschnitten hat.
- Kein Neuschnitt der Fall-Slices — ihn hat der Planner gemacht ([Welle](../wave-011-testabdeckung.md) §5); die
  Modul-Slices setzen allein die Folge-ADR aus diesem Slice als `Accepted` voraus, nicht slice-342.
- Keine Änderung an [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) oder
  [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) — alle sind `Accepted`; die Entscheidung ist eine
  Folge-ADR mit `Supersedes` oder einer Schärfung, `AGENTS.md` §3.5.
- Keine andere Zahl als 80 % — das wäre eine Lockerung nach `AGENTS.md` §3.6 und gehört nicht zu den Fragen a) bis
  d). Die Ausnahme je JDBC-Klasse ist eine Vorgabe des Operators, die
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 als die nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 8 verlangte ADR festhält;
  gebaut wird sie nicht hier, sondern mit dem ersten Slice, der eine Klasse ausnimmt
  ([slice-347](../open/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist
      `Accepted` und beantwortet a), b) und d) aus §1 für jedes Modul mit Hauptcode außer den Testkits, mit c) als
      gesetzter Randbedingung. Je Frage vergleicht sie mindestens drei Wege, mit Beleg aus dem Bericht von slice-327, wo
      die Frage eine Zahl hat. Sie nennt je Modul, woran sein Ziel gemessen wird, und eine Fitness Function.
- [ ] Die Spezifikation trägt die Entscheidung in `SPEC-537` bis `SPEC-539` oder der `SPEC-<NNN>` des Messlaufs, mit
      Zeile in der Historie; der ADR-Index nennt die neue ADR.
- [ ] `make coverage-check` weist eine Kennung der Herkunft, die keine Einheit des letzten `make test` ist oder nicht
      auf dem Übersetzungsziel ihres Projekts gemessen (`tools/repo/stempel.sh gemessen`), mit Exit 2 ab, mit Fällen in
      `make coverage-fixtures` und je einer Mutation, die sie rot macht; die Beschreibungen von
      `make coverage-check` und `make durchstich-abdeckung` unter `harness/sensors/` und ihre Zeilen in
      `harness/README.md` §Sensors nennen die Folge-ADR.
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
| `docs/plan/adr/` (neue ADR, Index) | neu | Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md); Rolle: Architect |
| `spec/specification.md` | update | Festlegung der Entscheidung, Historie |
| `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh`, `tools/repo/stempel.sh` | update | Herkunftszeile nur für eine Einheit des letzten `make test` (`build/stempel/einheiten`), die gemessen ist; das entscheidet `stempel.sh gemessen` mit wählbarer Zieldatei, keine Kopie; Fälle mit eigener Liste und Zieldatei |
| `docs/plan/planning/open/slice-330-…` bis `slice-353-…` ohne slice-342 | update | DoD: die Closure fährt die drei Durchstiche nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review (Review r4, F-31); slice-329 gleicht sein eigener Zweig an |
| `docs/plan/planning/open/slice-338-…` bis `slice-341-…`, `slice-347-…` bis `slice-353-…` | update | JDBC-Rand nach Nr. 7 und Nr. 8 der ADR (Review r4, F-32); in slice-347 zusätzlich die Ausnahme je JDBC-Klasse |
| `docs/plan/planning/wave-011-testabdeckung.md` | update | §5: Werte abgeschnitten statt gerundet |
| `stempel/fixtures-coverage-check` | update | schreibt allein der Lauf von `make gates` fort (`AGENTS.md` §3.8) |
| `harness/README.md`, `harness/sensors/durchstich-abdeckung.md`, `harness/sensors/coverage-check.md` | update | Bindung an die Folge-ADR, Exit-2-Zweig des Gates |

- Der Architect liest den Bericht aus slice-327, die Grenzen „Negativ, akzeptiert“ aus
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Adapter mit Durchstichen;
  Ausführung ist nicht Prüfung) und die Grenze des Messlaufs in seiner Beschreibung unter `harness/sensors/`: Prozesse,
  die ein Durchstich startet, laufen ohne Agent.
- Für a) und b): Eine Messung der Durchstiche im Gate verlangt eine Antwort auf
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); die ADR nennt beides, auch wenn sie den Lauf
  außerhalb lässt.
- Für d): Vergleich auf demselben Stand — gleiche Zahlen je Modul, Laufzeit, neue Artefakte mit Herkunft, und was das
  Skript prüft, das `JacocoReport` nicht prüft (Exit 2 bei rotem Durchstich, Kopf der Messdateien, `PASS` der
  Herkunft).

**Stand des Architect (2026-12-10, fortgeschrieben 2026-12-11).** Die Folge-ADR ist
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md), `Proposed`; sie hält die Vorgaben des Operators zu
a), b) und d) fest und begründet sie, c) ist Randbedingung:

- a) Das Ziel misst allein die Zusammenführung der Messdateien aus `make test`, für jedes Modul mit Hauptcode außer
  den Testkits, auch für die Adapter; die Untergrenzen nach `SPEC-539` liegen auf derselben Größe. Je Modul nennt die
  ADR die Werte aus dem Bericht von slice-327 (`make test` allein, vereinigt, Untergrenze).
- b) `make durchstich-abdeckung` ist Messwerkzeug wie in Nr. 4 der
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), ohne Pflichtlauf an der Closure und
  ohne Untergrenze. Weil Nr. 3 ihn wörtlich trifft, löst die ADR dort genau diese Stelle ab (`Supersedes`, §Umfang
  der Ablösung); [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) präzisiert
  sie nur. Der Pflichtlauf der drei Durchstich-Targets bleibt; ihre Träger in `.claude/` ändern sich nicht.
- d) Das Skript aus slice-327 bleibt; der Vergleich mit `JacocoReport` auf demselben Stand entfällt mit der Vorgabe.
- Spezifikation: `SPEC-538` nennt die Bezugsgröße, `SPEC-539` dieselbe Größe für die Untergrenze; `SPEC-537` Anm. 8
  Nr. 6 und Nr. 9 nennen den Exit 2 für eine Kennung der Herkunft, die keine gemessene Einheit des letzten
  `make test` ist, und die Fälle; je eine Zeile in der Historie. Die Festlegung des Messlaufs (`SPEC-540`) trägt die
  Entscheidung unverändert.
- JDBC-Rand (Nr. 7, Nr. 8 der ADR, Vorgabe des Operators): Logik über dem JDBC-Zugriff wird gegen Fakes schmaler
  Interfaces getestet, Doubles von JDBC für Logik sind verworfen; fehlt eine Naht, zieht der jeweilige Adapter-Slice
  sie als Testnaht ein und fährt an der Closure die Durchstiche. Ausnahme je verzweigungsfreier JDBC-Klasse mit Pfad
  und „trägt der Durchstich“. Die Konfiguration des Gates kann heute keine
  Klasse ausnehmen (Einträge je Modul, allein `testkit`); Eintrag, Auswertung, Exit 2 bei einem Zweig und Fälle baut
  der erste Slice mit einer Ausnahme. a-check hält „keine Verzweigung“ nicht genau: Es prüft Text je Pfadzone und
  Build-Dateien, kein Bytecode, und nimmt `src/test/` aus; ein Textmuster für `if`, `when`, `?:` verfehlte vom
  Compiler erzeugte Zweige. Die Regel hält deshalb die Zählung der Zweige durch JaCoCo im Gate; „nur Abfrage und
  Zuordnung“ darüber hinaus hält der Reviewer.
- JDBC-Rand in den Plänen, angeglichen in diesem Slice an Nr. 7 und Nr. 8 der ADR (Review r4, F-32). Geprüft je Slice
  am Hauptcode des Gegenstands, ob Logik selbst auf JDBC zugreift:
  - Mit Testnaht in §1 und Zeile `src/main/` in §3: slice-338, slice-339, slice-340, slice-347, slice-348, slice-349
    und slice-350 (`blf-persistence-postgresql` führt kein Interface vor JDBC, die Speicher rufen JDBC selbst);
    slice-341 (`PostgresArchive`, `ArchiveConnection`); slice-353 (`RegistryTextUpgrade`,
    `ObjectVersionProvenanceUpgrade`).
  - Ohne Testnaht: slice-351 und slice-352. Ihre Kompositionen reichen `() -> Connection` an die Adapter durch und
    greifen nicht selbst auf JDBC zu; ihre Pläne verlieren allein die Doubles von JDBC.
  - Die bestehenden Fälle gegen Doubles von JDBC in `blf-persistence-postgresql` bleiben erlaubt; ob slice-347 sie
    umzieht, entscheidet slice-347 (Review r4, F-34).
- Testquellen (Entscheid des Operators vom 2026-12-11): Die Liste der Dateien in
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) bleibt; die ADR führt die
  Ausnahme für `src/test/` und die Untergrenzen als verworfene Option T3. `SPEC-054` und die Träger in `.claude/`
  bleiben unverändert.
- Gebaut wird nach b) und d) nichts: kein Anlass, keine Untergrenze, kein neues Werkzeug; `gradle/`, `build-logic/`
  und `tools/repo/durchstich-abdeckung.sh` bleiben unberührt. Gebaut wird allein die Nachrüstung des Gates
  aus dem Design-Review der ADR (F-1): Die Fitness Function sagt zu, dass `make coverage-check` keine Messdatei der
  Durchstiche liest; das Gate prüfte die Kennung der Herkunftszeile nicht. Die Mechanik trägt
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 4 und Nr. 6 („je
  gemessener Einheit“); die Zeile der Fitness Function der Folge-ADR reicht, eine eigene Entscheidung braucht es nicht.
  `nicht-stempelbar` bleibt als Entscheidung zulässig (`SPEC-537` Anm. 8 Nr. 3), geprüft wird die Kennung.
- Nach dem Merge von slice-327 nachgezogen: Die Beschreibung von `make durchstich-abdeckung` und seine Zeile in
  `harness/README.md` §Sensors nennen [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) als Bindung.
- Bei Annahme der ADR: ADR-Index vermerkt die Teilablösung der
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), Geschichte der ADR die Annahme.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-327 liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`. Der
Bericht aus slice-327 liegt mit Commit auf `main` vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): d) braucht einen eigenen Vergleich der Werkzeuge mit
  Probelauf, oder der Bau des Messlaufs wächst über einen Liefer-Punkt; dann trägt ein eigener Slice den Bau, und die
  Fall-Slices warten weiter auf die ADR.
- `in-progress` → `open` (blockiert): Der Bericht aus slice-327 trägt eine der verglichenen Optionen nicht, weil ein
  Durchstich rot ist oder ein Modul nicht misst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Folge-ADR ist `Accepted`, die Spezifikation trägt sie, `make coverage-check` weist eine Herkunftszeile ab, deren
Kennung keine Einheit des letzten `make test` auf dem Übersetzungsziel ihres Projekts ist, `make coverage-fixtures`
hält die Fälle, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Entscheidung kehrt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) um und macht
  `make gates` von Docker abhängig.
- Ein Messlauf außerhalb von `make gates` ohne festen Anlass läuft nicht wieder, und die Bezugsgröße aus a) veraltet
  gegen den Code.
- Das Zeilenziel wird auf der Vereinigung erreicht, bevor slice-342 die Abdeckung der Festlegungen misst; bis dahin
  verdeckt die Prozentzahl Code, den die Durchstiche nur ausführen.
- `open-iam-api` liegt auch zusammen unter dem Ziel; die ADR behandelt es eigens.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt ADR, Spezifikation und
Pläne.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — die ADR entscheidet vor dem Gate;
`BEO-ALL/verhalten-erst-im-ganzen-weg` — die Adapter zeigen ihr Verhalten erst mit Testumgebung;
`BEO-ALL/umsetzung-vor-der-abloesenden-adr` — der Bau der Adapter-Slices folgt der angenommenen ADR, nicht umgekehrt.

Alle berührten Sub-Areas GF.
