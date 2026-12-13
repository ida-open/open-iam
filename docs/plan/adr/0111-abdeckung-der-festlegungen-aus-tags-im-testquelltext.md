# ADR-0111: Abdeckung der Festlegungen aus Tags im Testquelltext, als Werkzeug ohne strengen Modus

**Status:** Accepted

**Datum:** 2026-12-13

**Autor:** Claude (Architect)

**Bezug:** keine Anforderung des Lastenhefts sagt die Matrix zu; sie ist ein Werkzeug der Entwicklung und misst, welche
Festlegung aus Lastenheft und Spezifikation ein bestandener Test nennt. Rahmen:
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Herkunft der Einheiten aus `make test`),
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) (Zeilenabdeckung, die diese ADR nicht berührt),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) (Teststufen und ihre Läufe),
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) (Bericht der Vertragsfälle aus dem
gestempelten Test-Task), [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel und übernommene Einheiten),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Testumgebung außerhalb von `make gates`),
[ADR-0109](0109-umzugsbilanz-als-gate.md) (Erkennung der Fälle über Text, Muster)

**Schärft:** `SPEC-545` Anm. 12 in
[`spec/specification.md` §7](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) für
`make spec-abdeckung` und `make spec-abdeckung-selbsttest`: Tag-Form, Eingänge, Matrix, Fallliste und Exit. Die
Schärfung steht im Zweig dieser ADR und gilt mit ihrer Annahme.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Kernidee (Modul 4).

---

## Kontext

Die Zeilenabdeckung ([ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md)) sagt, welche Zeilen ein Test ausführt. Sie sagt nicht, welche
Festlegung er meint. Dafür braucht es eine Kennzeichnung am Fall und einen Erzeuger, der sie gegen die Menge der
Festlegungen und gegen die Ergebnisse hält. Dieselbe Kennzeichnung braucht die Matrix Anforderung → Szenario der
E2E-Stufe nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) (Fitness Function „Abdeckungsmatrix“); sie muss
also auch ein Szenario und eine Katalog-Kennung der Spezifikation (`POL-E2E-019`, `OWN-ADAPTER-04`) tragen.

Gemessen (Implementer, Stand `f667c39ad`, Kotlin-Dateien unter `blf/`, `iam/` und `referenzanwendung/` außerhalb von
`src/main`):

- Die Spezifikation führt 494 verschiedene `SPEC`-Kennungen. Die Testquellen nennen 151 davon in 278 von 502 Dateien,
  dazu 14 Kennungen des Lastenhefts; 2015 Fälle.
- Keine Datei trägt eine Tag-Form. Die Kennungen stehen meist im KDoc der Klasse oder in einem Zeilenkommentar im
  Rumpf, oft mit Unterpunkt (`Nr. 9`, `Anm. 10 Nr. 8 a)`).
- Für eine übernommene Einheit fährt Gradle nicht; ein JUnit-Bericht liegt dann nicht vor. Einen Bericht neben dem
  Stempel legen allein die zwei Testkit-Einheiten ab
  ([ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2).
- Der Name `make e2e-abdeckung` gehört dem Fragment, das `ai-harness-init` bei jedem Lauf neu schreibt. Es liest die
  Stufen-Deklarationen eines Shell-Skripts, nicht Testquelltext.

Zusätzlich gemessen (Architect, Stand `7812f377c`): Jeder `make test` schreibt `build/stempel/abdeckung/herkunft` mit
Kennung, Entscheidung (`gelaufen`, `stichprobe`, `uebernommen`) und Ergebnis je gemessener Einheit
`test-<projekt>-jdk<z>`, auch für übernommene
([ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 4 und 5). Jede Einheit mit Fällen
unter `src/test` hat dort eine Zeile, außer den Verbraucher-Beispielen der zwei Testkits. Ein Test-Task mit Ergebnis
`PASS` hat keinen roten Fall. Der Bericht von `make contract-test` trägt je Vertragsfall `ruleId` und `ergebnis`, auch
aus übernommenen Einheiten. Der Bestand hat keinen Fall mit `@Disabled` und einen mit `assumeTrue`.

Annahmen, mit denen die Entscheidung kippt:

- Testfälle tragen eine der drei Annotationen `@Test`, `@TestFactory` und `@ParameterizedTest` wie in
  [ADR-0109](0109-umzugsbilanz-als-gate.md) Nr. 2 c); der Bestand hat keine `@Nested`-Klasse.
- Ein Fall, der übersprungen wird, ist mit `@Disabled` im Quelltext erkennbar; Annahmen im Rumpf sind die Ausnahme.
- Die Matrix wird gelesen, um Fall-Slices zu schneiden und Lücken zu sehen, nicht um einen Merge zu sperren.

## Entscheidung

Wir wählen **Tags im KDoc des Testquelltexts, einen eigenen Erzeuger `make spec-abdeckung` als Werkzeug ohne strengen
Modus, Ergebnisse allein aus dem, was `make test` schon ablegt, und das Nachtaggen des Bestands in einem eigenen
Slice** (a: A1, b: B1, c: C1, d: D2, e: E3, f: F1).

1. **Tag-Form (a).**
   - a) **Ort:** eine Zeile `@spec <Kennung>` im KDoc (`/** … */`) unmittelbar vor einer Testklasse oder vor einem
     Fall. Die Zeile beginnt nach dem `*` und Leerraum mit `@spec`. Je Zeile genau eine Kennung; mehrere Kennungen
     stehen in mehreren Zeilen.
   - b) **Kennung:** `SPEC-<NNN>`, `LH-FA-<NN>`, `LH-QA-<NN>`, `LH-RB-<NN>`, eine Verfeinerung `LH-FA-<NN>.<a>` oder
     eine Katalog-Kennung. Katalog-Kennung ist ein Wert der Form `<PRÄFIX>-<Nummer>` in der ersten Spalte einer
     Tabelle der Spezifikation (`POL-E2E-019`, `OWN-ADAPTER-04`, `PERS-CT-01`, `E2E-004`). Eine Kennung, die weder im
     Lastenheft noch in der Spezifikation definiert ist, ist ein Befund.
   - c) **Kriterium:** Nach einer Kennung `LH-FA-<NN>` darf eines der Wörter `Happy`, `Boundary`, `Negative` folgen.
     Es wird Teil der Zeile der Matrix. Nach jeder anderen Kennung ist ein solches Wort Freitext.
   - d) **Unterpunkt:** Was nach Kennung und Kriterium steht, ist Freitext für den Leser (`Nr. 9`, `Anm. 10 Nr. 8 a)`).
     Die Matrix zählt je Kennung; der Freitext steht in der Fallliste. Ein Unterpunkt ist nicht Teil der Festlegung,
     die gezählt wird.
   - e) **Klasse:** Ein Tag am KDoc der Klasse gilt für jeden Fall der Klasse. Die Kennungen eines Falls sind die
     Vereinigung aus Tags der Klasse und des Falls. Eine Kennung in einem Zeilenkommentar, im Rumpf oder im Namen
     zählt nicht.
   - f) **Szenario:** Ein Fall der E2E-Stufe trägt dieselbe Form, mit der Anforderung (`@spec LH-FA-<NN>`, mit
     Kriterium nach c)) und der Katalog-Kennung seines Szenarios. Ein Erzeuger der Matrix Anforderung → Szenario liest
     die Fallliste nach Nr. 2 b) oder dieselbe Form; eine zweite Kennzeichnung entsteht nicht.
2. **Erzeuger (b).**
   - a) **Name und Ort:** `make spec-abdeckung` in `repo.mk`, Skript `tools/repo/spec-abdeckung.sh`. Es liest Quelltext,
     Lastenheft, Spezifikation und die Ablagen nach Nr. 3 mit den Werkzeugen des Inventars (bash, awk, sed, git),
     ohne Gradle und ohne Parser. `make e2e-abdeckung` aus `ai-harness-init` bleibt unberührt; seine Variablen
     werden nicht belegt.
   - b) **Ausgaben:** die Matrix als `spec-abdeckung.md` unter `docs/developer/` und die Fallliste
     `build/spec-abdeckung/faelle.tsv`, je Fall und Kennung eine Zeile: Datei, Klasse, Fall, Quellsatz, Art, Kennung,
     Kriterium, Freitext, Ergebnis. Beide sind bei gleichem Eingang byte-gleich; die Matrix trägt kein Datum.
   - c) **Matrix:** eine Tabelle mit einer Zeile je Kennung, die ein Fall oder der Bericht der Vertragsfälle nennt
     (`LH-FA` je Kriterium), mit den Spalten der Arten nach Nr. 3, danach fünf Blöcke. *Ohne Nachweis:* jede
     Festlegung (`SPEC`, `LH-FA` je Kriterium, `LH-QA`) ohne jeden Fall. *Allein außerhalb von `make test`:*
     Festlegungen, die allein Integration oder E2E nennen. *Festlegungen eines Werkzeugs:* die Kennungen der Tabelle
     in §7 der Spezifikation, die kein Fall nennt; sie stehen nicht unter *Ohne Nachweis*. *Getaggt, nicht bestanden.*
     *Befunde* nach Nr. 4. Katalog-Kennungen und `LH-RB` erscheinen allein, wenn ein Fall oder der Bericht der
     Vertragsfälle sie nennt; einen Block ohne Nachweis haben sie nicht.
   - d) **Selbsttest:** `make spec-abdeckung-selbsttest` fährt den Erzeuger über gestellte Bäume (Quelltexte,
     Spec-Ausschnitte, Herkunft, Bericht der Vertragsfälle) und vergleicht Matrix, Fallliste und Exit mit dem Soll. Je
     Form aus Nr. 1, je Art aus Nr. 3 und je Befund aus Nr. 4 gibt es ein Beispiel. Danach fährt er eine feste Liste
     von Mutationen des Erzeugers; jede muss mindestens ein Beispiel rot machen, sonst Exit 1.
3. **Ergebnisse (c).** Die Art folgt dem Quellsatz nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1.
   - a) **Unit** (`src/test`): Ergebnis der Einheit `test-<projekt>-jdk<z>` aus `build/stempel/abdeckung/herkunft` des
     letzten `make test`, gleich ob gelaufen oder übernommen. Ist es `PASS`, gilt jeder Fall der Einheit als
     bestanden, außer einem Fall mit `@Disabled`, der als nicht gelaufen zählt. Fehlt die Herkunft, endet der Lauf mit
     Exit 2. Ein Fall eines Projekts ohne Zeile in der Herkunft zählt nicht und steht als Hinweis.
   - b) **Contract:** je `ruleId` und `ergebnis` des Berichts unter `build/reports/contract-test/<modul>/` desselben
     `make test` ([ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 3). Die `ruleId`
     ist die Kennung; ein Tag ist dafür nicht nötig.
   - c) **Integration** (`src/integration`) und **E2E** (`src/durchstich` und der E2E-Quellsatz, der ihn ablöst):
     gezählt wird der getaggte Fall, das Ergebnis heißt `nicht bewertet`. Er zählt nicht als bestanden, denn sein Lauf
     liegt außerhalb von `make gates` ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1,
     [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4).
   - d) **Andere Quellsätze** (`src/messung`) haben keine Art. Ein Tag dort steht als Hinweis.
   - e) **Keine Ablage „Fall und Ergebnis“ neben dem Stempel.** `tools/repo/stempel.sh`, die Gradle-Konvention und
     die Stempel bleiben unverändert.
4. **Werkzeug, kein strenger Modus (d).** `make spec-abdeckung` läuft außerhalb von `make gates`. Exit 0 auch bei
   Festlegungen ohne Nachweis. Exit 1 bei einem Befund der Form: `@spec` ohne Kennung, Kennung nach Nr. 1 b) nicht
   definiert, Tag an einer Stelle, die weder Klasse noch Fall ist. Exit 2 bei fehlendem oder ungültigem Eingang. Exit
   folgt [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4.
   `make spec-abdeckung-selbsttest` läuft in `make gates`, ohne Docker, Netz und Gradle und ohne Stempel. Er prüft
   allein gestellte Eingänge und wird vom Bestand nie rot.
5. **Bestand (e).** Der Slice, der den Erzeuger baut, taggt den Bestand nicht nach. Als Probe am Bestand bringt er je
   Art Unit, Integration und E2E mindestens eine Testklasse in Tag-Form, außerhalb der Module, die ein laufender Slice
   ändert. Das Nachtaggen des Rests trägt ein eigener Slice. Er formt um und schreibt nicht um:
   - Eine Kennung im KDoc der Klasse oder des Falls wird `@spec`. Der Unterpunkt bleibt Freitext.
   - Eine Kennung in einem Zeilenkommentar im Rumpf wandert als `@spec` an das KDoc des Falls.
   - Eine Kennung, die der Fall nicht prüft, bekommt keinen Tag.

   Ab der Annahme trägt ein neuer Fall seine Kennungen in Tag-Form. Ebenso jeder Fall, dessen KDoc ein Slice ohnehin
   ändert.
6. **Zeilenabdeckung unberührt (f).** Tags sind Kommentare im Testquelltext. Messung, Ziel und Untergrenzen nach
   [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
   [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) bleiben gleich. Kein Wert der Matrix hebt oder senkt eine
   Untergrenze, und eine Festlegung ohne Nachweis ist kein Befund von `make coverage-check`. Ein Tag ändert den Hash
   seiner Einheit: Sie fährt neu, die Zeilen der Hauptquellen bleiben dieselben. Ob ein Fall die Festlegung prüft,
   die sein Tag nennt, urteilt das Review gegen ihren Wortlaut (`AGENTS.md` §3.7, letzter Absatz), nicht der
   Erzeuger.

## Verglichene Alternativen

**a) Tag-Form**

| Option | Pro | Contra |
|---|---|---|
| **A1 — `@spec` im KDoc, Klasse gilt für ihre Fälle (gewählt)** | Nur Kommentare, kein Testcode; nimmt die Stelle auf, an der die Kennungen heute stehen; trägt Szenario und Katalog-Kennung | Erkennung über Text; ein Tag an der Klasse behauptet für jeden Fall, auch für einen, der die Festlegung nicht prüft |
| A2 — Annotation `@Spec("SPEC-123")` aus einem Testkit | Maschinell genau; zur Laufzeit lesbar, also mit dem Ergebnis je Fall verknüpfbar | Ändert Testcode und Abhängigkeiten jedes Testprojekts; ein neues Artefakt; der JUnit-Bericht trägt sie trotzdem nicht |
| A3 — JUnit-`@Tag` | Ohne eigene Abhängigkeit | Der JUnit-Bericht führt Tags nicht; `@Tag` wählt im Bestand schon Fälle für Targets aus, zwei Bedeutungen an einer Stelle |
| A4 — Kennung im Namen des Falls | Steht im JUnit-Bericht | Umbenennen jedes Falls; jede Umbenennung ist für [ADR-0109](0109-umzugsbilanz-als-gate.md) ein Wegfall; Namen werden lang |
| A1′ — wie A1, aber nur am Fall | Keine Behauptung über Fälle, die nichts prüfen | Das Nachtaggen wird Umschreiben: die Kennungen stehen meist an der Klasse |
| A1″ — wie A1, mit Unterpunkt als Teil der Kennung | Feinere Matrix | Unterpunkte haben keine Kennung, werden umnummeriert und sind keine geschlossene Menge |

**b) Name und Ort des Erzeugers**

| Option | Pro | Contra |
|---|---|---|
| **B1 — `make spec-abdeckung` in `repo.mk`, Skript in `tools/repo/` (gewählt)** | Keine Kollision; Muster des Schwesterrepos; Werkzeuge des Inventars | Ein weiteres Skript mit Textmustern |
| B2 — Variablen von `make e2e-abdeckung` belegen | Kein neues Target | Anderer Gegenstand (Stufen eines Shell-Skripts); das Fragment wird bei jedem Lauf des Werkzeugs neu geschrieben |
| B3 — als Teil von `make coverage-check` | Ein Bericht für beide Größen | Vermischt ein Gate mit Schwelle mit einem Werkzeug ohne; berührt [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) |
| B4 — Erzeuger in `build-logic` (Kotlin) | Echter Parser | Braucht einen Gradle-Lauf; mehr Code als die Aufgabe |

**c) Quelle der Ergebnisse**

| Option | Pro | Contra |
|---|---|---|
| **C1 — Herkunft der Einheiten und Bericht der Vertragsfälle (gewählt)** | Liegt nach jedem `make test` vor, auch für übernommene Einheiten; kein Umbau | Ergebnis je Einheit, nicht je Fall: ein im Rumpf übersprungener Fall gilt als bestanden |
| C2 — Ablage „Fall und Ergebnis“ je Einheit neben dem Stempel nach [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) | Ergebnis je Fall | Umbau von `stempel.sh` und der Gradle-Konvention; eigener Slice vor der Matrix |
| C3 — JUnit-Berichte unter `build/test-results` | Ergebnis je Fall | Für übernommene Einheiten fehlen sie oder gehören zu einem anderen Stand |
| C4 — jede Einheit fahren | Frische Ergebnisse je Fall | Hebt die Stempel auf; `make gates` dauert zu lange |
| C5 — nur Tags, keine Ergebnisse | Kein Eingang außer Quelltext | Ein roter Fall zählte als Nachweis |

**d) Gate oder Werkzeug**

| Option | Pro | Contra |
|---|---|---|
| D1 — Matrix als Gate mit strengem Modus | Lücken sperren den Merge | Der Bestand ist ungetaggt; das Gate wäre rot über einem Bestand ohne Entscheidung |
| **D2 — Werkzeug, Selbsttest in `make gates` (gewählt)** | Kein roter Bestand; der Erzeuger veraltet nicht still | Die Matrix im Repo kann gegen den Quelltext driften, bis ein Slice sie neu erzeugt |
| D3 — Werkzeug und Selbsttest außerhalb von `make gates` | Am wenigsten Gate-Zeit | Der Selbsttest liefe nur, wenn jemand daran denkt; ein Werkzeug ohne Lauf veraltet |
| D4 — Formprüfung der Tags als Gate | Tippfehler in Kennungen fallen sofort auf | Prüft einen Bestand, der noch fast keine Tags hat; besser mit dem strengen Modus entscheiden |

**e) Bestand**

| Option | Pro | Contra |
|---|---|---|
| E1 — ganzer Bestand im Slice des Erzeugers | Erste Matrix sofort aussagekräftig | Hunderte Dateien, Review gegen den Wortlaut jeder Kennung; Konflikte mit laufenden Slices; hält den Abnehmer auf |
| E2 — kein Nachtaggen, nur neue Fälle | Kein Aufwand | Die Matrix zeigt jahrelang fast alles als ohne Nachweis |
| **E3 — Probe je Art im Slice des Erzeugers, Rest in einem eigenen Slice, neue Fälle sofort (gewählt)** | Form am Bestand erprobt; Abnehmer nicht aufgehalten; Nachtaggen ohne Zeitdruck reviewbar | Bis zu dessen Closure ist die Matrix unvollständig |
| E4 — Nachtaggen in den Modul-Slices | Kein eigener Slice | Die Modul-Slices sind nach Zeilen geschnitten, nicht nach Dateien mit Kennungen; Module ohne Slice blieben ungetaggt |

**f) Verhältnis zur Zeilenabdeckung und Urteil über den Tag**

| Option | Pro | Contra |
|---|---|---|
| **F1 — getrennte Größen, Urteil im Review (gewählt)** | Keine Wirkung auf Untergrenzen; keine neue Prüfung | Ein falscher Tag fällt nur im Review auf |
| F2 — Untergrenzen zusätzlich aus der Matrix | Eine Zahl je Modul | Mischt zwei Größen; Lockerung oder Verschärfung ohne Messung von Zeilen |
| F3 — Mutationsproben je Modul als Beleg der Tags | Prüft, ob die Assertions die Festlegung halten | Teuer; gehört in die Fall-Slices, nicht in die Form |

## Konsequenzen

- Positiv: Die Form ist festgelegt, bevor neue Fälle und das Nachtaggen entstehen. Die Matrix Anforderung → Szenario
  baut auf ihr auf, ohne zweite Kennzeichnung.
- Positiv: Kein Umbau an Stempeln, Gradle oder Gates. Der Slice des Erzeugers bleibt bei Form, Skript, Selbsttest und
  Probe.
- Negativ, akzeptiert: Das Ergebnis gilt je Einheit (Nr. 3 a)). Ein Fall, der eine Annahme im Rumpf abbricht, zählt als
  bestanden; der Bestand hat genau einen solchen Fall. Ein Ergebnis je Fall bräuchte C2; die Kosten tragen sich erst,
  wenn ein Beleg zeigt, dass ein übersprungener Fall eine Lücke verdeckt (Trigger).
- Negativ, akzeptiert: Integration und E2E zählen getaggt, nicht bestanden (Nr. 3 c)). An jeder Slice-Closure ist jeder
  Integrationsstempel gültig ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Bericht der E2E-Läufe
  entsteht in seinem eigenen Erzeuger.
- Negativ, akzeptiert: Ein Tag an der Klasse behauptet für jeden ihrer Fälle. Das Review liest ihn gegen den Wortlaut
  der Festlegung wie jeden KDoc (`AGENTS.md` §3.7).
- Negativ, akzeptiert: Die Matrix im Repo zeigt den Stand ihres Commits, nicht den des Quelltexts danach. Kein Gate
  hält sie gleich; ein Slice, der sie liest, erzeugt sie neu.
- Negativ: Bis das Nachtaggen geschlossen ist, steht die Mehrzahl der Festlegungen unter *Ohne Nachweis*, obwohl ein
  Kommentar sie nennt. Wer daraus Fall-Slices schneidet, wartet auf das Nachtaggen.
- Lastenheft: Ein Change Request ist nicht nötig; die Matrix ist ein Werkzeug der Entwicklung.
- Folgepflicht (Architect, nach Annahme): der neue `SPEC`-Eintrag in §7 mit Nr. 1 bis 4 und Historienzeile.
- Folgepflicht (Planner): der Slice für das Nachtaggen nach Nr. 5.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Selbsttest mit gestellten Bäumen | Hält Nr. 1 bis 4: Tag-Form, Arten, Blöcke und Exit des Erzeugers je Beispiel | `make spec-abdeckung-selbsttest` (in `make gates`) |
| Mutationen im Selbsttest | Jede Mutation der festen Liste macht mindestens ein Beispiel rot | `make spec-abdeckung-selbsttest` |
| Erzeuger über dem Bestand | Exit 1 bei Befunden der Form nach Nr. 4; Lauf an der Closure jedes Slice, der Tags setzt | `make spec-abdeckung` (Werkzeug) |
| Grenze, kein Gate | Ob der Fall die Festlegung seines Tags prüft (Nr. 6): Review | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Slice für das Nachtaggen geschlossen ist. Dann ist der strenge Modus zu entscheiden: ob die Matrix oder ihre
  Formprüfung ein Gate wird und welche Festlegungen dafür eine eigene Klasse brauchen
  (`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`);
- ein übersprungener oder abgebrochener Fall als bestanden zählt und dadurch eine Lücke verdeckt (ein Fall). Dann ist C2
  zu wägen;
- die Ergebnisse von Integration oder E2E ohne Testumgebung lesbar werden, etwa als Bericht der E2E-Läufe nach
  `SPEC-089`. Dann zählt die Spalte bestanden statt getaggt;
- `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` einen Beleg mit einem Tag bekommt. Dann ist F3 zu wägen;
- der Selbsttest `make gates` spürbar verlängert. Dann wird er ein Fixture-Satz mit Stempel nach
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c);
- der Bestand eine weitere Annotation, eine `@Nested`-Klasse oder ein Testwerkzeug außer JUnit bekommt;
- `ai-harness-init` einen Namen `spec-abdeckung` belegt, oder das Format der Herkunft
  ([ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)) oder des Berichts der Vertragsfälle
  ([ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)) sich ändert.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-13 | Proposed | slice-342, §3 „Abgleich vor dem Code“ |
| 2026-12-13 | Accepted | Annahme durch den Menschen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
