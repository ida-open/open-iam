# Slice slice-148: Testkit-Modul `open-iam-testing` für die Ports von `open-iam-api`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom);
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung);
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md).

**Berührte Spec-Stellen:** `SPEC-107` · `SPEC-110` · `SPEC-279` · `SPEC-299` · `SPEC-076` · `SPEC-082` · `SPEC-081` ·
`SPEC-307`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-148`)

**Autor:** Claude Code (Architect, w1). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Modul `open-iam-testing` besteht nach `SPEC-110` und
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md): als Artefakt der IAM-Linie mit den Kanten der
Allowlist, in `settings.gradle.kts` und `.a-check.yml`, und `make contract-test` führt seine Tests neben denen von
`blf-testing` in einem Lauf mit einem Bericht — damit die Fälle der IAM-Ports (`slice-152`)
einen Ort
haben, den `blf-testing` nicht erreichen darf; die Fälle `TGT-CT`, `REF-CT`, `SRC-CT` trägt
[`slice-152`](../in-progress/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fälle und Doubles der IAM-Ports — `TGT-CT`, `REF-CT`, `SRC-CT`:
  [`slice-152`](../in-progress/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md); `ISO-08`/`ISO-09` für
  IAM-Driving-Adapter: ebenfalls `slice-152`; dieser Slice legt allein den Ort an.
- Die Vollständigkeit der Portliste gegen `SPEC-279` Nr. 1 für die Ports von `open-iam-api` — `slice-147`; bis dahin
  ist ein Lauf von `open-iam-testing` ohne Fall kein Fehler, solange der Bericht in Summe Fälle trägt.
- Der Beispiel-Adapter `OWN-ADAPTER-06` (`SPEC-299` Nr. 5) — er braucht `SRC-CT` aus `slice-152`; `slice-147` führt die
  Beispiel-Adapter.
- Veröffentlichung, BOM-Einträge und Release-Manifest — `wave-007-release`; die BOM-Datei trägt heute keine Einträge.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Modul angelegt: `iam/testing/open-iam-testing` mit Build-Datei (Plugin `openiam.library`, Kanten allein zu
      `open-iam-api`, `open-iam-domain`, `blf-api`, `blf-model`, `blf-testing`), Zeile in `settings.gradle.kts` und in
      `tools/repo/architecture-settings.gradle.kts`, in `.a-check.yml` Schicht `iam-werkzeug` (Rolle `app`, Kanten nach
      innen), Zone der Sperrliste, Wurzeln unter `resolution` und Zeile unter `shapes`; `make architecture-check` grün
      (`SPEC-076` h)).
- [x] Beispiele nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1: je ein
      Fall in `SPEC-082` (nächste freie Nummern) mit Aufbau und Gegenprobe — Build-Datei von `blf-testing` mit Kante auf
      `open-iam-api`, Build-Datei von `open-iam-testing` mit Kante auf `open-iam-identity`; `make architecture-fixtures`
      grün. Die Zeile in der Prüfmatrix von `SPEC-279` Nr. 4 und das Modulpaket in Nr. 2 f) trägt der Architect in
      der Spezifikation (erledigt, §3).
- [x] `make contract-test` führt die Tests beider Testkit-Module (`tools/repo/gradle.sh`, `contract-test.sh`) in einem
      Lauf, ein Bericht JSON und JUnit XML mit `modul` je Befund, der schlechtere Zweig bestimmt den Exit
      (`SPEC-299` Nr. 2, `SPEC-081`); `make contract-test-probe` deckt den Zweig „ein Modul rot“ ab; `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `docs/developer/bauen-und-testen.md` (Modultabelle, `make contract-test`), die Zeile von
      `make contract-test` in `harness/README.md` §Sensors im selben Commit.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/build.gradle.kts` | neu | Kanten nach `SPEC-110`; Allowlist der Zeile unter `shapes` |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ContractGateTest.kt` | neu | Quelle des Berichts des Moduls; ohne Port der Liste leer, bis `slice-152` Fälle bringt |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt` | update | schreibt den Bericht in das Unterverzeichnis `blf-testing`, nicht mehr in das Wurzelverzeichnis |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts` | update | Modul unter `iam/testing`; Sollform und Datei bleiben gleich (`exact`) |
| `.a-check.yml` | update | Schicht `iam-werkzeug`, Kanten, Zone der Sperrliste, Wurzeln, Zeile unter `shapes`; Kopf-Kommentar bleibt |
| `tools/repo/architecture/beispiele/` | neu | `B30` (`blf-testing` mit Kante auf `open-iam-api`), `B31` (`open-iam-testing` mit Kante auf `open-iam-identity`); Erwartung in `erwartet.txt` |
| `tools/repo/architecture-fixtures.sh` | update | `beispiele_soll` und Kopfzeile nennen B30 und B31 |
| `harness/sensors/architecture-check.md` | update | Tabelle der Beispiele um Nr. 30 und 31 |
| `tools/repo/gradle.sh`, `tools/repo/contract-test.sh`, `tools/repo/contract-test-probe.sh` | update | Lauf beider Module (`--continue`), Berichte je Modul, Zusammenführung zu einem Bericht, Proben |
| `repo.mk`, `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md` | update | Kommentar und Zeilen von `make contract-test`, Modultabelle |
| `spec/specification.md` | update | Fälle `ARCH-NEG-27` und `ARCH-NEG-28` in `SPEC-082` mit Aufbau und Gegenprobe, Bereich `ARCH-NEG-14` bis `-28` in zwei Zeilen der Rückverfolgbarkeit, Zeile in der Historie |
| `stempel/` | Lauf | Stempel von `test-open-iam-testing-jdk21` und `-jdk25` und die geänderten Stempel schreibt `make gates` |

- Lesung vor dem Code: der Wortlaut von `SPEC-076` h), `SPEC-110` (Zeile `open-iam-testing`) und `SPEC-299` Nr. 2 steht;
  der Slice schreibt ihn nicht um. Was der Bau verlangt und die Spezifikation nicht führt, steht im Bericht als
  benannte Spec-Lücke.
- Wie die Berichte beider Module zusammenkommen, ist festgelegt (kleinste Form, die das Format von `SPEC-081`
  unverändert lässt): Jedes Modul schreibt seinen Bericht in `<OPENIAM_CONTRACT_BERICHT>/<modul>/contract-test.json`
  und `.xml`; `contract-test.sh` verlangt beide Berichte, führt die Befunde zu `contract-test.json` und die Testfälle
  zu `contract-test.xml` zusammen und rechnet `status` aus der Summe der Befunde (`ERROR` vor `FAIL` vor `PASS`, ohne
  Befund `ERROR`), nicht aus dem Kopf eines Moduls. Ein Modul ohne Fall ist so kein Fehler, solange die Summe Fälle
  trägt; ein fehlender Bericht eines Moduls ist Exit `2`. Gradle fährt mit `--continue`, damit der Bericht des zweiten
  Moduls auch bei rotem ersten entsteht.
- Kriterien der `LH-*` im Bezug gegen den Weg:
  - [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
    und [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)
    (Messmethode: eine bewusst eingeführte verbotene Abhängigkeit lässt den Check fehlschlagen): `B30` und `B31`, je
    mit Gegenprobe in derselben Build-Datei; dazu eine Mutationsprobe je neuer Zeile von `.a-check.yml` in einer
    Wegwerfkopie (Bericht).
  - [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Negative (ein Fall
    verletzt den Vertrag, `make contract-test` blockiert): Die Exit-Zweige belegt `make contract-test-probe`
    einschließlich „ein Modul rot“; der Fall selbst gehört `slice-152`.
  - [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Boundary (eigener
    Adapter) und [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) b) (Testkit
    optional, BOM): ungehalten in diesem Slice, siehe unten.

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Fälle, Doubles und Einstiege je IAM-Port (`TGT-CT`, `REF-CT`, `SRC-CT`, Use-Case-Ports, `ISO-08`, `ISO-09`):
  `slice-152`, `slice-142`; Fälle der Ports aus `slice-143`: `slice-178`. Der Bericht von `open-iam-testing` ist heute
  leer.
- Die Prüfung „Port der geschlossenen Liste ohne Fall in dem Modul seiner Linie“ (`SPEC-299` Nr. 1 b)): `slice-147`;
  die Zuordnung Port zu Modul steht in keiner maschinenlesbaren Form.
- `OWN-ADAPTER-06` und das Testprojekt mit nur den veröffentlichten Artefakten (`SPEC-299` Nr. 5): `slice-147` bzw.
  `slice-152`.
- Spalte „Modul der Fälle“ je Port in der Anwenderdokumentation (`SPEC-299` Nr. 4, `docs/user/`): kommt mit den Fällen;
  heute liegt kein Fall in `open-iam-testing`.
- Ein Beispiel für die Kanten der Schicht `iam-werkzeug` im Quelltext (`edges`):
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1
  verlangt für `edges`, `layers` und `resolution` keines je Zeile; die Mutationsproben stehen im Bericht.
- Veröffentlichung, BOM-Eintrag, Release-Manifest: `wave-007-release`.
- `--continue` im Lauf von Gradle (Träger: der nächste Slice, der `contract-test.sh` ändert; Trigger: Start dieses
  Slice): Mit `org.gradle.parallel=true` starten beide Test-Tasks zugleich; das Entfernen des
  Schalters färbte in einer Wegwerfkopie keinen Lauf rot (rotes `blf-testing`, rotes `open-iam-testing`). Er schützt
  den Lauf mit einem Worker und ist unbelegt; die Probe fährt einen Stub.

**Spec-Lücken (benannt, nicht geraten; erledigt):** Der Architect hat sie in der Spezifikation geschlossen (Commits
`37ea12ec`, `5303ae80`); der Slice hat die Spezifikation dazu nicht geändert.

- Prüfmatrix von `SPEC-279` Nr. 4: die Zeile von `HEX-01` nennt `ARCH-NEG-27` und `ARCH-NEG-28`.
- `SPEC-279` Nr. 2 f): `open-iam-testing` führt sein Modulpaket.
- `SPEC-081`: `modul` im Bericht des Testkits ist im Wortlaut der Spezifikation festgelegt.
- Rückverfolgbarkeit: `ARCH-NEG-27` und `-28` stehen in der Zeile von
  [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).

**Gelesen wurden:** `SPEC-081` (Bericht), `SPEC-279` Nr. 4 (Prüfmatrix), die Kriterien von
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) und
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
Nr. 1.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
`.a-check.yml`, `settings.gradle.kts` oder `tools/repo/contract-test.sh` ändert, liegt in `in-progress/`.
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; ihr Bau trägt das Risiko
`BEO-ALL/abweichung-gedeckt-von-proposed-adr`. Der Slice geht `slice-152` (Fälle `TGT-CT`, `REF-CT`, `SRC-CT`,
`ISO-08`, `ISO-09`) voraus; `slice-142` und `slice-143` liefern keinen Fall; `slice-152` nennt ihn als Voraussetzung,
er nennt `slice-152` nur als Folge.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Zusammenführen der Berichte verlangt mehr als einen
  Schritt in `contract-test.sh`; es geht in einen eigenen Slice davor, und das Modul bleibt hier.
- `in-progress` → `open` (blockiert — Carveout?): [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)
  wird anders angenommen, etwa mit einer Kante, die die Allowlist nicht nennt.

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

- [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; wird sie anders
  angenommen, ist das Nacharbeit an Modul und Beispielen (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) —
  **Ausgang:** weiter offen; Träger: die Annahme der ADR; Trigger: ihre Annahme oder Änderung.
- Ein Lauf von `open-iam-testing` ohne Fall lässt `make contract-test` rot werden (Exit `2`, „kein Fall lief“), obwohl
  `blf-testing` Fälle trägt; die Zusammenführung muss „kein Fall“ über die Summe beider Berichte prüfen —
  **Ausgang:** entfallen; die Zusammenführung prüft die Summe, die Probe belegt den Zweig „Modul ohne Fall“.
- Ein neues Modul ohne Eintrag in Sollform, Schicht oder Wurzeln prüft das Gate nicht (`SPEC-279` Nr. 2); die
  Kopplungs-Zeile am Kopf von `.a-check.yml` ist die Liste, und der Beispiel-Lauf (Beispiel 2) belegt die Zeile unter
  `shapes` — **Ausgang:** eingetreten und benannt; die Grenze steht in `harness/sensors/architecture-check.md`, für ein
  Modul ohne Beispiel hält sie kein Gate.
- Der unbelegte `--continue` (Gradle startet beide Test-Tasks parallel, sein Entfernen färbte keinen Lauf rot) —
  **Ausgang:** weiter offen; Träger: der nächste Slice, der `contract-test.sh` ändert; Trigger: Start dieses Slice.
- Die Kante `iam-werkzeug` → `iam-types` und die Zone der Sperrliste für `iam/testing/` folgen
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und gehen
  über den Wortlaut von `SPEC-076` h) hinaus (Verifikation F-V6, F-V7) — **Ausgang:** weiter offen; Träger: die
  Annahme von [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md); Trigger: ihre Annahme.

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

Gegenstand: Die Fälle und Doubles der IAM-Ports gehen an `slice-152` (`TGT-CT`, `REF-CT`, `SRC-CT`) und `slice-178`
(Fälle der 13 Ports von `slice-143`), die Prüfung der Portliste gegen die Fälle und `OWN-ADAPTER-06` an `slice-147`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt beide Testkit-Module in einem Lauf
  mit einem Bericht (223 Fälle PASS in `blf-testing`, 0 in `open-iam-testing`), `make contract-test-probe` deckt den
  Zweig je Modul ab (18 Fälle); 25 von 27 Mutationen der Verifikation waren rot, die zwei überlebenden (Altbericht,
  Zählattribute im XML) haben jetzt eigene Probe-Fälle. Beleg: Die drei Durchstich-Targets enden auf `main`
  (c8863a7f) mit Exit 0; der Slice berührt keinen Code des Durchstichs. `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Die Spezifikation trug die Matrixzeile und das Modulpaket, die die DoD dem Slice
  zuschrieb, erst nach dem Bau (Architect); die DoD ist angeglichen. Der Review fand eine Zusage zu `--continue`
  ohne Beleg, Doku, die Fälle in `open-iam-testing` behauptete, und Spec-Lücken ohne Träger; die Verifikation fand zwei
  Zweige der Probe ohne unterscheidenden Fall. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-148-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-148-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Slice, der
  ein Skript mit mehreren Zweigen ändert, bringt je Zweig einen Probe-Fall, der unter dem Bruch dieses Zweigs allein
  rot wird (Altbericht, Zählattribut, fehlende Datei je Format), und eine Zusage zu einem Schalter steht im Kommentar
  nur, wenn ein Lauf sie belegt. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Review F-1, Verifikation F-V1)
  und `BEO-ALL/tragende-stelle-ohne-fall` (Verifikation F-V3, F-V4) traten wieder auf; die Funde stehen als Datei unter
  `evidence/`. `BEO-ALL/abweichung-gedeckt-von-proposed-adr` trat mit
  [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) auf (Risiko in §6).
- **Folge-Slices:** `slice-152`, `slice-178`, `slice-147`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Das Register führt `BEO-ALL` mit vielen Einträgen; für diesen Slice
gesichtet: `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (Risiko in §6),
`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (höchstens drei Liefer-Punkte, gezählt in §2). Ob ein weiterer
Eintrag mit diesem Slice die Zahl 3 erreicht, zählt die
Sichtung bei Start.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
