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
baut [slice-342](../done/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md). Die ADR beantwortet:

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
- Keine Änderung an den offenen Modul-Slices außer drei Angleichungen (§3) — die DoD-Zeile zu den Durchstichen
  folgt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), die Pläne mit
  JDBC-Rand folgen Nr. 7 und Nr. 8 der ADR, und der Satz zu `make durchstich-abdeckung` folgt Nr. 4 der ADR („je
  Modul, wie viele Zeilen …“, F-13 im Design-Review); Liefer-Punkte, Gegenstand und Reihenfolge bleiben, wie der
  Planner sie geschnitten hat.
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
  ([slice-347](../in-progress/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist
      `Accepted` und beantwortet a), b) und d) aus §1 für jedes Modul mit Hauptcode außer den Testkits, mit c) als
      gesetzter Randbedingung. Je Frage vergleicht sie mindestens drei Wege, mit Beleg aus dem Bericht von slice-327, wo
      die Frage eine Zahl hat. Sie nennt je Modul, woran sein Ziel gemessen wird, und eine Fitness Function.
- [x] Die Spezifikation trägt die Entscheidung in `SPEC-537` bis `SPEC-539` oder der `SPEC-<NNN>` des Messlaufs, mit
      Zeile in der Historie; der ADR-Index nennt die neue ADR.
- [x] `make coverage-check` weist eine Kennung der Herkunft, die keine Einheit des letzten `make test` ist oder nicht
      auf dem Übersetzungsziel ihres Projekts gemessen (`tools/repo/stempel.sh gemessen`), mit Exit 2 ab, mit Fällen in
      `make coverage-fixtures` und je einer Mutation, die sie rot macht; die Beschreibungen von
      `make coverage-check` und `make durchstich-abdeckung` unter `harness/sensors/` und ihre Zeilen in
      `harness/README.md` §Sensors nennen die Folge-ADR.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `docs/plan/adr/` (neue ADR, Index) | neu | Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md); Rolle: Architect |
| `spec/specification.md` | update | Festlegung der Entscheidung, Historie |
| `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh`, `tools/repo/stempel.sh` | update | Herkunftszeile nur für eine Einheit des letzten `make test` (`build/stempel/einheiten`), die gemessen ist; das entscheidet `stempel.sh gemessen` mit wählbarer Zieldatei, keine Kopie; Fälle mit eigener Liste und Zieldatei |
| `docs/plan/planning/open/slice-330-…` bis `slice-353-…` ohne slice-342 | update | DoD: die Closure fährt die drei Durchstiche nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review (Review r4, F-31); slice-329 gleicht sein eigener Zweig an |
| `docs/plan/planning/open/slice-338-…` bis `slice-341-…`, `slice-347-…` bis `slice-353-…` | update | JDBC-Rand nach Nr. 7 und Nr. 8 der ADR (Review r4, F-32); in slice-347 zusätzlich die Ausnahme je JDBC-Klasse |
| `docs/plan/planning/open/slice-330-…` bis `slice-353-…` ohne slice-342, dazu slice-329 | update | Satz zu `make durchstich-abdeckung`: „je Modul, wie viele Zeilen die Durchstiche über `make test` hinaus erreichen; welche es sind, zeigt er nicht“, nach Nr. 4 der ADR (Design-Review F-13; V-6 der Verifikation von slice-327) |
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
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md), `Accepted` auf Entscheid des Operators vom
2026-12-11; sie hält die Vorgaben des Operators zu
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
  `make gates` von Docker abhängig. — **Ausgang:** entfallen:
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 4 lässt den Messlauf außerhalb von `make gates`,
  das Gate liest allein die Messdateien aus `make test` (Nr. 1, Nr. 2); `repo.mk` ist gegen die Merge-Basis unverändert
  (Verifikation, „Was der Diff ändert“).
- Ein Messlauf außerhalb von `make gates` ohne festen Anlass läuft nicht wieder, und die Bezugsgröße aus a) veraltet
  gegen den Code. — **Ausgang:** entfallen: Die Bezugsgröße ist allein `make test` (Nr. 1) und wird in jedem
  `make gates` gemessen; am Bericht des Messlaufs hängt kein Ziel und keine Schwelle (Konsequenz „Negativ,
  akzeptiert“ der ADR). Verlangt ein Slice ihn als Beleg, greift ihr dritter Re-Evaluierungs-Trigger.
- Das Zeilenziel wird auf der Vereinigung erreicht, bevor slice-342 die Abdeckung der Festlegungen misst; bis dahin
  verdeckt die Prozentzahl Code, den die Durchstiche nur ausführen. — **Ausgang:** entfallen: Nach Nr. 1 zählt die
  Vereinigung nicht; `make coverage-check` weist eine Messdatei der Durchstiche mit Exit 2 ab (DoD 3).
- `open-iam-api` liegt auch zusammen unter dem Ziel; die ADR behandelt es eigens. — **Ausgang:** entfallen: Die ADR
  führt es als „Negativ, akzeptiert“ (nur Fälle ohne Testumgebung decken es); das Ziel von 80 % für `open-iam-api` trägt
  [slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) in Ziel und DoD.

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

- **Was hat funktioniert:** Die Vorgaben des Operators zu a), b) und d) standen vor der ADR; der Architect hielt sie
  fest und begründete sie, statt sie neu zu entscheiden. Gebaut wurde allein die Nachrüstung von `make coverage-check`,
  die die Fitness Function der ADR hält: Eine Kennung der Herkunft gilt nur als gemessene Einheit des letzten
  `make test` auf dem Übersetzungsziel ihres Projekts, entschieden von derselben Funktion `stempel.sh gemessen`, die die
  Messdateien ablegt. Jeder neue Fall hat eine Mutation, die ihn rot macht (V1 bis V7 der Verifikation, C1 bis C10 und
  S1 bis S7 der r3, M2 bis M4, N1 bis N5 und F1 der r4). Der Abgleich der 24 offenen Modul-Slices an Nr. 3 a) von
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und an den JDBC-Rand ist vor ihrem
  Start gemacht.
- **Was ging anders als geplant:** Der Plan schloss eine Ausnahme vom Pflichtlauf der Durchstiche nicht aus; der Lauf
  nahm sie als Nr. 9 in die `Proposed`-ADR auf und baute dazu ein Gate (`make durchstich-kante-check`, ein Skript mit
  Probe in Wegwerf-Bäumen, eine `SPEC-<NNN>`, Zeilen in `repo.mk`, `harness/README.md` und den Trägern in `.claude/`),
  bevor die ADR angenommen war. Die r3 fand daran vier MEDIUM (F-20 bis F-23) und ein LOW (F-26), die Nachbesserung
  wuchs weiter. Der Operator hat die Ausnahme am 2026-12-11 zurückgenommen; die ADR führt sie als verworfene Option T3
  („ein Gate, das die Ausnahme hielte, kostet mehr Pflege, als es spart“), das Gate ist netto spurlos (r4,
  Verifikation). Der Rückbau ließ die gleichlautende Ausnahme in der DoD der 24 Modul-Slices stehen (F-31) und die
  Aufzählung des JDBC-Rands kleiner als Nr. 7 (F-32); beides ist in `a268a929c` angeglichen.
- **Review:** [Design](../../../reviews/2026-12-10-slice-328-adr.md) ·
  [Nachschau](../../../reviews/2026-12-10-slice-328-adr-r2.md) · [zweite
  Nachschau](../../../reviews/2026-12-10-slice-328-adr-r3.md) · [dritte
  Nachschau](../../../reviews/2026-12-11-slice-328-adr-r4.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-328-verifikation.md); DoD-konform auf dem Zweig,
  Freigabe mit Auflagen V-1 und V-2.
- **Belege mit Commit** (Auflage V-1, `AGENTS.md` §6): Der Merge `00f94e0ff` führt den Zweig nach `main`; beim Konflikt
  in der Historie der Spezifikation blieben beide Zeilen. `make gates` lief auf `00f94e0ff` mit Exit 0; der
  Stempel-Commit `4ee2173d9` ändert allein Dateien unter `stempel/`. Auf `4ee2173d9` liefen nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0, 372
  Fälle, 450 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 67 s) und `make durchstich-ganzer-weg` (Exit 0, 1 Fall,
  47 s), je ohne Fehlschlag; zusammen 564 s. Die Verifikation fuhr dieselben drei und `make gates` grün auf `981bf2c49`,
  einem Vorfahren von `main`. Die Änderung an `slice-329` aus `684e00cac` liegt nach dem Merge unter `in-progress/`
  (Satz zu `make durchstich-abdeckung` in §3), nicht unter `open/`.
- **Notizen mit Ausgang:**
  - V-2 (Plan schloss die dritte Angleichung aus): behoben in dieser Closure, §1 und §3 nennen den Satz zu
    `make durchstich-abdeckung` mit Grund F-13.
  - F-1 bis F-19: behoben laut r2 und r3, F-15 ohne Aktion (INFO). F-20 bis F-23 und F-26: entfallen mit dem
    Rückbau des Gates. F-24, F-25, F-27, F-31, F-32: behoben laut r4 und Verifikation.
  - F-28 (INFO, Plan nach dem Code): ohne Aktion, keine Wiederkehr laut r4.
  - F-29, F-35 (Mutation C5/M1 bleibt grün): hingenommen; für die realen Kennungen äquivalent, ein Fall bräuchte eine
    Kennung, die Teilzeichenkette einer Einheit ist.
  - F-30 (Träger vor der Annahme wirksam): entfallen, die Träger in `.claude/` sind gegen die Merge-Basis unverändert.
  - F-33 (Trigger „länger als 20 Minuten“ ohne Messort): hingenommen, die ADR ist `Accepted` und wird nicht geändert.
    Messort ist jetzt §3 der [Welle](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt): Jede Closure eines
    Slice der Welle nennt die Dauern ihrer Durchstiche, das Trigger-Audit liest sie; Ausgangswert 564 s oben.
  - F-34 (Bestand an Fällen gegen Doubles von JDBC): hingenommen; Nr. 7 lässt sie stehen, ob sie auf Fakes umziehen,
    entscheidet [slice-347](../in-progress/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md)
    (§3 dort).
  - H-1 (Kontext der ADR zitiert die Vorgabe „welche Zeilen“): hingenommen; als Zitat einer Vorgabe kein Widerspruch,
    Nr. 4 entscheidet „Zählwerte je Modul“, nach `Accepted` nur per Folge-ADR zu ändern.
  - H-2 (`slice-329` trägt in der DoD noch „Pflicht-Durchstiche entfallen“): hingenommen für diesen Slice; Träger ist
    [slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) auf seinem
    Zweig, dessen Startvermerk die Durchstiche an der Closure schon nennt.
  - H-3: hingenommen, wie F-33 bis F-35 oben.
  - H-4 (keine Sensor-Belege des Implementers): hingenommen; die Belege dieser Notiz stammen aus Läufen mit Commit auf
    `main` (oben).
- **Folgepflichten der [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) mit Träger:** Spezifikation,
  Gate und Sensor-Beschreibungen: erfüllt mit diesem Slice (DoD 2, 3). Abgleich der offenen Slices an Nr. 7: erfüllt in
  `a268a929c`. Index bei [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): erfüllt.
  Ausnahme je JDBC-Klasse nach Nr. 8:
  [slice-347](../in-progress/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md), der erste Slice
  mit JDBC-Rand in der Reihenfolge der Welle; der Satz stand dort nur in §3. Die DoD-Zeile „Reiner Test-Slice“
  schloss den Bau aus. In dieser Closure nennen Ziel und DoD von slice-347 die Folgepflicht, und [Welle
  §5](../wave-011-testabdeckung.md#5-abhängigkeiten) gibt sie an den nächsten Slice weiter, wenn slice-347 keine Klasse
  ausnimmt.
- **Steering-Loop-Eintrag (benannte Lücke im Schnitt):** Eine Ausnahme von einer Pflicht einer `Accepted`-ADR wurde in
  der `Proposed`-Folge-ADR vorgeschlagen und im selben Lauf mit eigenem Gate gebaut. Das Gate wuchs mit jeder Nachschau
  (r3: vier MEDIUM), der Gewinn blieb gleich (rund 9 Minuten Durchstiche je reinem Test-Slice, parallel zum Review), und
  der Operator nahm die Ausnahme zurück. Lehre für den Plan: Bevor ein Lauf einen Wächter für eine Ausnahme baut, legt
  der Plan Pflegeumfang und Ersparnis nebeneinander dem Operator vor, und der Bau wartet auf die angenommene ADR.
  Verkörpert ist nichts mit diesem Slice: Die Klasse `BEO-ALL/umsetzung-vor-der-abloesenden-adr` erreicht mit ihm 3× und
  geht in den Lese-Schritt der Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md); der Abwägungsteil ist
  neu als `BEO-ALL/waechter-kostet-mehr-als-die-ausnahme-spart` gezählt.
- **Beobachtungs-Register:** `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (Gate und Träger vor der Annahme, F-20 bis
  F-23, F-30; [Beleg](../observations/BEO-ALL/umsetzung-vor-der-abloesenden-adr/evidence/slice-328.md); 3×) ·
  `BEO-ALL/trigger-nicht-beobachtbar` (F-8, F-33;
  [Beleg](../observations/BEO-ALL/trigger-nicht-beobachtbar/evidence/slice-328.md); 3×) ·
  `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (F-3, F-14, F-24, V-2;
  [Beleg](../observations/BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge/evidence/slice-328.md); 4×) ·
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (F-5, F-16, V-1, H-4;
  [Beleg](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-328.md)) ·
  `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (F-1, F-12, F-22;
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-328.md)) ·
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (F-11, F-21;
  [Beleg](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-328.md)) ·
  `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (F-13, H-1;
  [Beleg](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/evidence/slice-328.md)) · `BEO-ALL/plan-nach-code`
  (F-15, F-28; [Beleg](../observations/BEO-ALL/plan-nach-code/evidence/slice-328.md); 2×) ·
  `BEO-ALL/target-zeile-hinter-dem-inhalt` (F-19;
  [Beleg](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-328.md)) ·
  `BEO-ALL/werkzeug-eines-skripts-ohne-inventar` (F-23;
  [Beleg](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/evidence/slice-328.md)) ·
  `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (F-20, F-31, H-2;
  [Beleg](../observations/BEO-ALL/folgestelle-der-zusage-nicht-benannt/evidence/slice-328.md); 2×) ·
  `BEO-ALL/abschliessende-liste-unvollstaendig` (F-26, F-32;
  [Beleg](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/evidence/slice-328.md)) ·
  `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (F-25, Träger von Nr. 8;
  [Beleg](../observations/BEO-ALL/folgepflicht-einer-adr-ohne-traeger/evidence/slice-328.md)) · neu
  `BEO-ALL/waechter-kostet-mehr-als-die-ausnahme-spart` (Rückbau des Gates;
  [Beleg](../observations/BEO-ALL/waechter-kostet-mehr-als-die-ausnahme-spart/evidence/slice-328.md); 1×) · neu
  `BEO-ALL/kopf-der-adr-nennt-die-abloesung-ungenau` (F-2, F-4, F-27;
  [Beleg](../observations/BEO-ALL/kopf-der-adr-nennt-die-abloesung-ungenau/evidence/slice-328.md); 1×) · neu
  `BEO-ALL/zahl-in-zwei-rundungen` (F-10, F-18;
  [Beleg](../observations/BEO-ALL/zahl-in-zwei-rundungen/evidence/slice-328.md); 1×) · neu
  `BEO-ALL/start-vor-erfuelltem-trigger` (F-6, F-7;
  [Beleg](../observations/BEO-ALL/start-vor-erfuelltem-trigger/evidence/slice-328.md); 1×). Ohne Register-Eintrag, weil
  sie keine Klasse über den Befund hinaus zeigen: F-9 (Herkunft einer Zahl, behoben), F-17 (Kopplung der Fixtures,
  behoben), F-29 und F-35 (äquivalente Mutation), F-34 (Bestand, Träger slice-347). Lese-Schritt:
  `umsetzung-vor-der-abloesenden-adr` und `trigger-nicht-beobachtbar` erreichen mit diesem Slice 3× und wandern in die
  Steering-Loop-Einträge der Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md); der Ausgang steht
  danach in ihrer `state.md`. `plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (4×) liest schon die Closure von
  `wave-004-kern` (slice-300).
- **Folge-Slices:** keiner neu. Die Modul-Slices der Welle können starten (Welle §5); `slice-329` läuft mit
  Startvermerk.
- **Risiken aus §6:** Alle vier entfallen, siehe §6.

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
