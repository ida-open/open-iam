# Slice slice-342: Abdeckung der Festlegungen durch Tests belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Proposed). Keine Anforderung des
Lastenhefts: Die Abdeckung ist ein Werkzeug der Entwicklung; gemessen wird, welche Festlegungen aus Lastenheft und
Spezifikation ein Test nachweist.

**Berührte Spec-Stellen:** `specification.md` §7 (Festlegungen der Harness-Werkzeuge; neue `SPEC-<NNN>`).

**Verantwortlich:** Claude (Zweig `slice-342`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Matrix zeigt je Festlegung aus Spezifikation (`SPEC-<NNN>`) und Lastenheft (`LH-FA-<NN>`,
`LH-QA-<NN>`, bei Bedarf je Kriterium Happy, Boundary, Negative), welche bestandenen Tests sie nachweisen und welche
ohne Nachweis sind. Die Welle braucht beide Messgrößen: Die Zeilenabdeckung
([slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)) sagt, was ausgeführt wird; die
Matrix sagt, welche Festlegung ein Test meint. Aus ihren Festlegungen ohne Nachweis schneidet der Planner eigene
Fall-Slices; die Modul-Slices der Welle warten nicht auf sie.

Die Form entscheidet [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Proposed):

- a) Tag `@spec <Kennung>` im KDoc von Klasse oder Fall (Nr. 1);
- b) `make spec-abdeckung` als Werkzeug, `make spec-abdeckung-selbsttest` in `make gates` (Nr. 2, Nr. 4);
- c) Ergebnisse aus der Herkunft der Einheiten und dem Bericht der Vertragsfälle des letzten `make test`, ohne Umbau
  der Stempel (Nr. 3);
- d) kein strenger Modus (Nr. 4);
- e) Probe am Bestand hier, Nachtaggen des Rests in
  [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md) (Nr. 5);
- f) Zeilenabdeckung unberührt, Urteil über den Tag im Review (Nr. 6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle für Festlegungen ohne Nachweis — die Matrix nennt sie; die Fälle tragen Fall-Slices, die der
  Planner nach der Matrix schneidet.
- Keine Zeilenabdeckung und keine Entscheidung über die Messung der Durchstiche — das trägt
  [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md).
- Kein Wegfall der Stempel und kein Lauf der E2E-Targets in `make gates` — die Laufzeit von `make gates` hängt an den
  Stempeln ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), die Testumgebung bleibt außerhalb
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)).
- Keine Änderung an Lastenheft oder Wortlaut der Festlegungen — die Matrix liest Kennungen; eine Festlegung ohne
  prüfbares Kriterium ist eine benannte Spec-Lücke, kein Gegenstand dieses Slice.
- Kein Schnitt von Fall-Slices — ihn macht der Planner nach der Matrix; die Modul-Slices sind schon geschnitten
  ([Welle](../wave-011-testabdeckung.md) §5).
- Kein Nachtaggen des Bestands über die Probe hinaus — es trägt
  [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); so wartet der Abnehmer der
  Form nicht auf das Review hunderter Kommentare.
- Kein strenger Modus und keine Formprüfung der Tags in `make gates` — erst über einem getaggten Bestand zu entscheiden
  (Re-Evaluierungs-Trigger der [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)).
- Kein Umbau von `tools/repo/stempel.sh` und keine Ablage „Fall und Ergebnis“ neben dem Stempel — die Ergebnisse kommen
  aus dem, was `make test` schon ablegt
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3).
- Kein Ergebnis für Integration und E2E — ihre Läufe liegen außerhalb von `make gates`; die Matrix zählt ihre Fälle als
  getaggt ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 c)).

## 2. Definition of Done


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine ADR ist `Accepted` und beantwortet a) bis f) aus §1, je Frage mit mindestens drei verglichenen Wegen und
      einer Fitness Function; die Spezifikation trägt Tag-Form, Matrix und Ausgänge des Erzeugers als `SPEC-<NNN>` mit
      Zeile in der Historie; der ADR-Index nennt die ADR.
- [x] Erzeuger und Selbsttest sind nach der ADR gebaut, mit Zeile in `harness/README.md` §Sensors und Beschreibung
      unter `harness/sensors/`; der Selbsttest wird mit jeder Mutation des Erzeugers rot.
- [x] Probe am Bestand nach Nr. 5 der ADR: je Art Unit, Integration und E2E mindestens eine Testklasse in Tag-Form,
      außerhalb von `blf-policy` und `blf-security`; die erste Matrix liegt mit Commit vor, mit den Blöcken nach
      Nr. 2 c) und ohne Befund der Form.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags (`docs/developer/bauen-und-testen.md`).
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
| `docs/plan/adr/` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), Index) | neu | Form der Matrix nach a) bis f); Rolle: Architect; liegt vor |
| `spec/specification.md` §7 und Historie | update | neue `SPEC-<NNN>`: Tag-Form, Eingänge, Ausgänge und Exit des Erzeugers |
| `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung-selbsttest.sh`, `tools/repo/spec-abdeckung/beispiele.sh`, `repo.mk` | neu, update | Nr. 2 und 4 der ADR; Selbsttest in `GATE_CHECKS`, `spec-abdeckung` nach `make test` |
| `tools/repo/umzugsbilanz.sh` | update | nur Kommentar: Kopplung, `spec-abdeckung.sh` liest das Programm der Erkennung der Fälle (Anm. 12 Nr. 1: Fall wie in Anm. 11 Nr. 2) |
| `tools/repo/environment-inventory.txt` | update | Zeile `xargs`: genutzt von `spec-abdeckung.sh` |
| `spec-abdeckung.md` unter `docs/developer/` | neu | Matrix, erzeugt, mit Commit (Nr. 2 b)) |
| `SecretValueTest` (`blf-api`, Unit), `PostgresCounterStoreIntegrationTest` (`blf-persistence-postgresql`, Integration), `MultiRelationPathDurchstichTest` (`referenzanwendung`, E2E) | update | Probe nach Nr. 5, nur KDoc; unten |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |
| `harness/README.md`, `harness/sensors/spec-abdeckung.md`, `docs/developer/bauen-und-testen.md` | update, neu | Zeile, Vertrag, Grenze |

**Optional: Ansatz als Liste, wenn eine Zeile pro Datei nicht trägt** — z. B.
eine Schnittstellenänderung über viele gleichrangige Dateien mit derselben
Begründung, oder ein Ansatz, der sich nicht auf eine Datei herunterbrechen
lässt. Ergänzt die Tabelle, ersetzt sie nicht:

- Probe nach Nr. 5, außerhalb von `blf-policy` und `blf-security`, je Tag gegen den Wortlaut der Stelle gelesen; der
  Reviewer liest ihn erneut (`AGENTS.md` §3.7, letzter Absatz):
  - Unit: `SecretValueTest` trägt an der Klasse `@spec SPEC-095 f)` (vier Arten und ihre Felder), an den vier Fällen
    der Textform `@spec SPEC-095 f) (3)` (kein Wert in der Textform); die Probe übt damit Klasse, Fall und doppelte
    Kennung am Bestand. `ErrorCodeTest` statt dessen nicht: Seine Klasse nennt sechs Stellen, jeder Fall prüft die
    Codes einer Liste, und welche Stelle die Codes eines Falls festlegt, ist je Fall erst zu lesen; das trägt
    [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md).
  - Integration: `PostgresCounterStoreIntegrationTest` trägt an der Klasse `@spec SPEC-441 Nr. 3` (Mandantensatz,
    Sperren und Zähler); die Klasse trägt Annotationen zwischen KDoc und Deklaration.
  - E2E: Der Fall „REG-E2E-016 sortiert Werte …“ von `MultiRelationPathDurchstichTest` trägt `@spec REG-E2E-016`
    (Szenario in `SPEC-466`), `@spec SPEC-460 Nr. 3 c)` (Ordnung der Elemente eines Pfads mit Mehrfachschritt, dort
    mit Nachweis REG-E2E-016) und einen Tag mit
    [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Zeile
    der Rückverfolgung). Der zweite
    Fall der Klasse prüft anderes und bleibt ohne Tag.
- Anm. 12 Nr. 3 b) sagt nach dem Review ausdrücklich: Die Tabelle hat eine Zeile je genannter Kennung; eine
  Festlegung ohne Fall steht unter *Ohne Nachweis* bzw. *Festlegungen eines Werkzeugs*, `LH-FA-<NN>` je Kriterium.
  So steht jede Festlegung genau einmal.
- Nacharbeit nach dem Review (`docs/reviews/2026-12-13-slice-342-review.md`): *Ohne Nachweis* je Kriterium (F-1);
  `gueltig` liest allein die Definitionen, je Form der Kennung und der Definition ein rotes Beispiel samt Mutation
  (F-2); Fallname in Backticks und Rest der Schlusszeile einer mehrzeiligen Annotation erkannt, mit Beispiel (F-3);
  `Schärft:` der ADR auf `SPEC-545` (F-4); Nr. 3 b) präzisiert (F-5); Sensor-Doku zur Herkunft allein bei Unit (F-6);
  jeder scheiternde Schritt mit Exit 2, Beispiel mit scheiterndem `tr` (F-7).
- Nacharbeit nach der Verifikation (`docs/reviews/2026-12-13-slice-342-verifikation.md`): Satz „genau einmal“ in
  Anm. 12 Nr. 3 b) berichtigt, der Block *Allein außerhalb von `make test`* wiederholt Zeilen der Tabelle (V-1; die
  ADR trägt den Satz nicht); Beispiele `bericht_ohne_eintrag` und `maskierung` mit den Mutationen
  `bericht-ohne-eintrag` und `zelle-ohne-maskierung` (V-2).
- Weil die Probe nur Kommentare ändert, ändert sich der Hash ihrer Einheiten; der Slice committet die Stempel, die
  `make gates` schreibt (`AGENTS.md` §3.8). Die Integrationseinheit fährt dann vor der Closure neu
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)), der E2E-Quellsatz löst die E2E-Läufe aus
  (Nr. 4 b) dort).
- Der Selbsttest stellt Bäume mit Quelltext, Spec-Ausschnitt, Herkunft und Bericht der Vertragsfälle; je Form, Art und
  Befund ein Beispiel; die Mutationen des Erzeugers stehen als feste Liste im Selbsttest.

### Abgleich vor dem Code (Implementer, Stand `f667c39ad`)

**Halt vor dem Code.** Die ADR zu a) bis f) liegt nicht vor; der ADR-Index endet bei
[ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md). a) bis d) legen fest, welche Berichte `make gates`
ablegt, ob ein neues Gate in `make gates` läuft und welche Form jeder künftige Test trägt; das wirkt über den Slice
hinaus und gehört nach Schritt 13 von `implement-slice` in eine ADR, nicht in Code. Dieser Lauf schreibt keinen Code,
keine ADR (Rolle Architect) und keine `SPEC-<NNN>`; er hält die Messung fest, die §3 für c) vor der ADR verlangt, und
die Drift seit dem Schreiben des Plans.

**Messung am Bestand** (Kotlin-Dateien unter `blf/`, `iam/` und `referenzanwendung/` außerhalb von `src/main`):

- Die Spezifikation führt 494 verschiedene `SPEC-<NNN>`, nicht rund 278. Die Testquellen nennen 151 verschiedene
  `SPEC-<NNN>` in 278 von 502 Dateien, nicht 212, dazu 14 verschiedene Kennungen `LH-FA-<NN>` und `LH-QA-<NN>`. Die
  Quellsätze außerhalb von `src/main` sind `test`, `testFixtures`, `integration`, `messung` und `durchstich` (dieser
  allein in der Referenzanwendung). Gezählt sind 2015 Fälle (`@Test`, `@TestFactory`, `@ParameterizedTest`).
- Keine Datei trägt eine Tag-Form (`@spec` o. ä.). Die Kennungen stehen meist im KDoc der Klasse oder in einem
  Zeilenkommentar im Rumpf, oft mit Unterpunkt (`Nr. 9`, `Anm. 10 Nr. 8 a)`); am KDoc der Testfunktion stehen wenige.
  e) muss entscheiden, ob eine Kennung am KDoc der Klasse für jeden ihrer Fälle zählt und ob der Unterpunkt zur
  Festlegung gehört; ohne diese Antwort ist das Nachtaggen ein Umschreiben, kein Umformen.
- Neben `SPEC-<NNN>` tragen Fälle Kennungen aus Katalogen der Spezifikation (`OWN-ADAPTER-04`, `POL-E2E-019`,
  `ARCH-NEG-32`). a) muss sagen, ob sie Zeilen der Matrix sind.
- **c) am Bestand:** `stempel/` führt 53 Einheiten, davon 44 Test-Tasks von `make test`. Für eine übernommene Einheit
  fährt Gradle nicht; `tools/repo/stempel.sh` löscht `build/test-results/<task>` allein vor einem Lauf. In einem
  frischen Klon liegt für eine übernommene Einheit also kein JUnit-Bericht vor, in einer Arbeitskopie der vom letzten
  eigenen Lauf, der nicht zum Stempel gehören muss. Einen Bericht neben dem Stempel legen heute allein die zwei
  Testkit-Einheiten ab ([ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2).
  Die JUnit-Berichte des JDK `default` von 21 Projekten messen in der Hauptarbeitskopie rund 3,7 MB, vor allem
  Standardausgabe. Eine Matrix aus Bestanden-Ergebnissen übernommener Einheiten braucht also eine Ablage je Einheit
  neben dem Stempel nach dem Muster der 0094, voll oder verkürzt auf Fall und Ergebnis; das ist ein Umbau von
  `tools/repo/stempel.sh` und der Gradle-Konvention.

**Drift seit dem Plan:**

- Seit slice-389 gibt es kein `make durchstich*` mehr. Die E2E-Targets sind `make e2e-embedded` und
  `make keycloak-e2e-embedded` ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4, `SPEC-542`
  Anm. 10); die Arten in c) heißen Unit, Integration, E2E und Contract nach dieser ADR. E2E fährt nach Nr. 4 b) an der
  Closure, nicht in `make gates`; ein JUnit-Bericht der E2E-Läufe liegt in keinem `make gates` vor.
- Der Name `make e2e-abdeckung` aus b) ist belegt: `harness/mk/e2e-abdeckung.mk` und `tools/harness/e2e-abdeckung.sh`
  kommen aus `ai-harness-init` und schreiben eine Sicht aus den Stufen-Deklarationen eines Shell-Skripts. Das Werkzeug
  schreibt das Fragment neu; ein eigenes Target gleichen Namens in `repo.mk` scheidet aus. b) braucht einen anderen
  Namen oder die Belegung der Variablen des Fragments.
- [slice-390](../done/wave-012-teststufen/slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md) wartet auf diesen Slice und nimmt
  dessen
  Kennzeichnung der Fälle für die Matrix Anforderung → Szenario. a) legt darum eine Form fest, die auch ein
  E2E-Szenario tragen kann; sonst greift dort die Rückführung nach `open/`.
- Lesarten und Lücken der Modul-Slices tragen
  [slice-408](../done/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md) und
  [slice-409](../done/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md).
  Ein Fall, der dort ein Ist ohne
  Festlegung zeigt, bekommt keinen Tag auf die Festlegung, neben der das Ist liegt; die Matrix führt diese Lücken nicht
  ein zweites Mal.
- Parallel laufen [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md)
  (`blf-policy`) und
  slice-409 (`blf-security`). Das Nachtaggen der Testdateien dieser zwei Module wartet auf deren Closure oder steht hier
  mit Datei, bevor es geschieht.

**Rückführung.** §4 nennt `in-progress` → `next`, wenn c) einen Umbau von `openiam.stempel` braucht. Die Messung oben
zeigt diesen Umbau, sobald die Matrix Ergebnisse übernommener Einheiten zählen soll. Ob die ADR diesen Weg wählt oder
einen ohne Umbau (die Matrix zählt allein Tags, oder sie liest allein gelaufene Einheiten), entscheidet sie; über die
Zerlegung entscheidet der Planner nach der Annahme.

### Entscheidung (Architect, Stand `7812f377c`)

[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Proposed) wählt den Weg ohne Umbau:
Die Ergebnisse der Stufe Unit kommen aus `build/stempel/abdeckung/herkunft` des letzten `make test`, das für jede
gemessene Einheit Entscheidung und Ergebnis trägt, auch für übernommene; die Vertragsfälle aus dem Bericht von
`make contract-test`. Ein `PASS` der Einheit gilt für jeden ihrer Fälle außer `@Disabled`; der eine Fall mit
`assumeTrue` im Bestand ist ein akzeptiertes Negativ der ADR. Damit entfällt die Rückführung nach `next` wegen eines
Umbaus. Die Namenskollision löst `make spec-abdeckung`; das Fragment `make e2e-abdeckung` bleibt unberührt. Der
Unterpunkt ist Freitext, ein Tag an der Klasse gilt für jeden ihrer Fälle. Das Nachtaggen des Rests ist
[slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md); dieser Slice liefert Form, Erzeuger,
Selbsttest und Probe. Nach der Annahme schreibt der Architect den `SPEC`-Eintrag in §7; erst dann beginnt der Code.

**Geänderte Reihenfolge (Planner, Closure):** Anm. 12 und der Code entstanden mit der ADR im Zustand `Proposed`, nicht
nach ihrer Annahme. Grund: [slice-390](../done/wave-012-teststufen/slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md) wartet auf
die
Form der Tags. `Schärft:` der ADR sagt „gilt mit ihrer Annahme“; die Annahme bleibt Bedingung der Closure (DoD 1, §5).
Ändert der Mensch bei der Annahme Nr. 1 bis 4, zieht ein Lauf Spezifikation, Werkzeug, Selbsttest und Matrix nach,
bevor dieser Slice nach `done/` geht.

## 4. Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-327 liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`.
Unabhängig von slice-328.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Erzeuger und Selbsttest passen nicht in einen Lauf; dann
  teilt der Planner den Selbsttest mit seinen Mutationen ab. Ein Umbau von `openiam.stempel` ist nach
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 e) nicht Teil
  dieses Slice.
- `in-progress` → `open` (blockiert): Ein Slice außerhalb dieser Welle ändert dieselben Testdateien in großem Umfang
  (`in-progress/`); das Nachtaggen wartet auf dessen Closure.

## 5. Closure-Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die ADR ist `Accepted`, die Spezifikation trägt sie, die erste Matrix liegt mit Commit vor, der Selbsttest ist grün,
und `make gates` ist grün.

## 6. Risiken und offene Punkte


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Matrix zählt Tags, nicht Prüfungen: Ein Tag an einem Test, der die Festlegung nicht prüft, meldet einen Nachweis,
  den es nicht gibt.
- Übernommene Stempel liefern keinen frischen JUnit-Bericht; ohne Antwort auf c) zählt die Matrix nur, was zuletzt
  gefahren ist, oder `make gates` muss jede Einheit fahren.
- Rund 278 Festlegungen gegen 212 genannte Kennungen: Viele Festlegungen sind Defaults oder Werkzeug-Festlegungen, die
  ein Gate statt eines Tests nachweist; ohne Klasse dafür (tdswire: „Gate-Festlegung, ungemessen“) erscheinen sie als
  Lücke.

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

- **Annahme:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ist seit
  2026-12-13 `Accepted` (Annahme durch den Menschen, ohne Änderung an Nr. 1 bis 4).
- **Was hat funktioniert:** Form, Erzeuger und Selbsttest nach
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), ohne Umbau der Stempel: Die
  Ergebnisse der Stufe Unit kommen aus der Herkunft des letzten `make test`, die Vertragsfälle aus ihrem Bericht.
  `make spec-abdeckung` schreibt nach frischem `make test` eine Matrix byte-gleich mit der committeten (Verifikation).
  Die Probe trägt Tags in `SecretValueTest` (Unit), `PostgresCounterStoreIntegrationTest` (Integration) und
  `MultiRelationPathDurchstichTest` (E2E); die Matrix hat keinen Befund. `make spec-abdeckung-selbsttest` läuft in
  `make gates`.
- **Was ging anders als geplant:** Die Reihenfolge. §3 sagte „erst dann beginnt der Code“ nach der Annahme; Anm. 12 und
  Code entstanden mit der ADR im Zustand `Proposed`, weil
  [slice-390](../done/wave-012-teststufen/slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md) auf die Form der Tags wartet (§3
  „Geänderte Reihenfolge“, Verifikation V-4). Folge: Ändert die Annahme Nr. 1 bis 4, wird nachgezogen.
- **Doku-Update:** `docs/developer/bauen-und-testen.md` (Targets, Abschnitt „Festlegungen am Testfall“),
  `harness/README.md` §Sensors, `harness/sensors/spec-abdeckung.md`.
- **Review:** [Review](../../../reviews/2026-12-13-slice-342-review.md), merge-blockierend wegen F-1 bis F-4 (MEDIUM),
  kein HIGH. Die Nachschau schließt F-1 bis F-3 und F-5 bis F-7; F-4 ist im Text geschlossen, offen bleibt allein die
  Annahme der ADR. F-8 und F-9 (INFO) verlangen nichts.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-342-verifikation.md), DoD bis zur Closure erfüllt.
  V-1 behoben: Anm. 12 Nr. 3 b) nennt die drei Orte, an denen jede Festlegung genau einmal steht, der Block *Allein
  außerhalb von `make test`* wiederholt Zeilen der Tabelle;
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) trägt den Satz nicht und bleibt
  unverändert. V-2 behoben: Beispiele `bericht_ohne_eintrag` und `maskierung`, Mutationen `bericht-ohne-eintrag` und
  `zelle-ohne-maskierung`, je in ihrem Beispiel rot; damit hat jeder Abbruch im `awk` des Berichts ein eigenes Beispiel.
  V-3: Läufe unten. V-4: oben unter „anders als geplant“.
- **Belege mit Commit:** `git merge main` auf `83ae3eac1`: bereits aktuell, `main` steht auf `f667c39ad`. Auf
  `b5ca6682c` (Code und Spezifikation des Stands für `main`; danach ändern sich allein dieser Plan und das Register),
  nacheinander, mit `MemoryMax`: `make gates` Exit 0 (12G; Selbsttest PASS mit 24 Beispielen und 47 Mutationen,
  `make stempel-check` gültig, keine Stempel geändert); `make e2e-embedded` Exit 0, 171 Fälle, 0 rot, 4 min 33 s;
  `make keycloak-e2e-embedded` Exit 0, 12 Fälle Keycloak und 1 Fall ganzer Weg, 0 rot, 2 min 29 s
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), weil der Diff
  `referenzanwendung/src/durchstich/` ändert); `make contract-test` Exit 0, 556 Fälle PASS, 21 s; `make stempel-check`
  Exit 0, 36 s, es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel, `make integration-test` war
  darum nicht fällig (Nr. 4 a)). `make gates` und `make docs-check-host` auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - Die Matrix zählt Tags, nicht Prüfungen: **weiter offen**, akzeptiert nach
    [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6; das Urteil über einen Tag
    fällt im Review, beim Nachtaggen in
    [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md). Die Probe-Tags hat das Review
    gegen ihre Stellen gelesen.
  - Übernommene Stempel ohne frischen JUnit-Bericht: **entfallen** — die Herkunft trägt das Ergebnis jeder gemessenen
    Einheit, auch der übernommenen ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
    Nr. 3); die Matrix nach frischem `make test` ist byte-gleich.
  - Werkzeug-Festlegungen erscheinen als Lücke: **entfallen** — die Kennungen der Tabelle in §7 der Spezifikation stehen
    im Block *Festlegungen eines Werkzeugs*, nicht unter *Ohne Nachweis* (Anm. 12 Nr. 3 b)).
- **Lerneintrag (neuer Sensor):** `make spec-abdeckung-selbsttest` in `make gates` hält Erkennung, Arten, Blöcke und
  Exit des Werkzeugs mit Beispielen und einer festen Liste von Mutationen (Zeile in `harness/README.md` §Sensors). Die
  Matrix macht zum ersten Mal sichtbar, welche Festlegung ein Test meint: Am Bestand stehen 674 Festlegungen ohne
  Nachweis, weil der Bestand erst die Probe in Tag-Form trägt; das Nachtaggen ist slice-410, die Fall-Slices schneidet
  der Planner danach aus *Ohne Nachweis*. Dazu die Grenze aus Review und Verifikation: Anm. 12 Nr. 5 verlangt ein
  Beispiel je Grund für Exit 2, nicht je Zweig; zweimal fand erst eine eigene Mutation einen Zweig ohne Beispiel
  (Nachschau, V-2). Weitere `|| die` derselben Bauart hält kein Beispiel einzeln; das ist nach der Nachschau kein
  Befund.
- **Beobachtungs-Register:** Evidenz `slice-342` in `BEO-ALL/tragende-stelle-ohne-fall` (F-2, V-2),
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (F-3), `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (F-4, V-4; viertes
  Auftreten, Ausgang bei der Closure der Welle), `BEO-ALL/lesart-ohne-kennzeichnung-im-text` (F-5),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-6, Sensor-Beschreibung),
  `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht` (F-7) und `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle`
  (V-1; drittes Auftreten, Ausgang bei der Closure der Welle). Neu: `BEO-ALL/soll-menge-groeber-als-ihre-festlegung`
  (F-1). F-8 und F-9 (INFO) ohne Eintrag.
- **Paarungen (vorgeprüft):** Kein Steering-Loop-Eintrag trägt `liegt in`, (a) ist leer. Folge-Slices slice-410 und
  slice-390 liegen in `open/` (b). Jede genannte `BEO-ALL/<slug>` existiert mit nicht leerem `evidence/` (c). Das
  Kästchen der DoD setzt die Closure von [wave-011](../wave-011-testabdeckung.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt ADR, Spezifikation,
Werkzeuge und Kommentare in Tests.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, f) beantwortet sie;
`BEO-ALL/zusage-ohne-prueffall` und `BEO-ALL/tragende-stelle-ohne-fall` — genau diese Lücken soll die Matrix sichtbar
machen; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — wird die Matrix ein Gate mit strengem Modus, entscheidet
die ADR vor dem Gate über die Festlegungen ohne Nachweis.

Alle berührten Sub-Areas GF.
