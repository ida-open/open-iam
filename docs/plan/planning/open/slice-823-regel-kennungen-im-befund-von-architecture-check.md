# Slice slice-823: Regel-Kennungen im Befund von `architecture-check`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) ·
[ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md) ·
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (Satz der Beispiele) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel des Satzes)

**Berührte Spec-Stellen:** `SPEC-075` · `SPEC-076` · `SPEC-080` · `SPEC-081` · `SPEC-082` · `SPEC-279` Nr. 2 c), Nr. 3
und Nr. 4 — die Texte sind mit der ADR angenommen; der Slice baut sie und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Befund von `make architecture-check` nennt neben dem Regelnamen von a-check genau eine Kennung der
Regel in der Spezifikation, und `make architecture-fixtures` vergleicht sie mit.

**Anlass.** Folgepflicht „Umsetzung nach Annahme, ein Slice“ aus
[ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md) §Konsequenzen; der Auftraggeber hat sie am 2027-01-01
angenommen. Bis zur Closure beschreiben die genannten Spec-Stellen den Soll-Stand, und der Befund trägt noch keine
Kennung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bericht in JSON oder JUnit: [ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md)
  Nr. 3 lässt die Textausgabe und nennt den Trigger.
- Keine Ausnahme über `exceptions`: Nr. 4 derselben ADR; die Abweisung bleibt, wie sie ist.
- Kein neues Beispiel und keine neue verbietende Zeile: Eine Zuordnung verbietet nichts
  ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1). `beispiele_soll`
  und der Beispielbaum bleiben.
- Keine feinere Kennung an Build-Dateien und keine eigene Regel statt `ARCH-NEG-<nn>`: in der ADR akzeptiert.
- Kein Skript, das Befunde abbildet oder umschreibt: Die Kennung schreibt a-check aus `.a-check.yml`.
- Kein Muster für Reflection (`SPEC-076.i`): Das Muster
  baut [slice-598](slice-598-reflection-nur-in-der-zone-pruefen.md); zum `id` siehe §4.
- Keine Änderung an `repo.mk`, `a-check.mk` und `docs/developer/bauen-und-testen.md`: Hilfetexte und Anleitung nennen
  keine Form des Befunds und bleiben richtig.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Zuordnung:** `.a-check.yml` führt `rule_ids` mit den 19 Einträgen aus dem
      [Beleg der ADR](../../adr/belege/0245/README.md) in dieser Reihenfolge, ein `id` an jedem Eintrag unter
      `constructs` und `id: SPEC-076` an der Sollform von `blf-model-tests`, sonst an keiner Zeile unter `shapes` und an
      keiner unter `tech`. Das Aufrufskript lässt `rule_ids` auf oberster Ebene zu. Der Bestand ist ohne Befund.
- [ ] **Beispiele:** `erwartet.txt` führt je Befund die Kennung, und der Lauf vergleicht die Multimenge der Zeilen
      `pfad:zeile: regel kennung`. Eine fehlende Kennung und eine Zeile der Ausgabe, die nicht die Form nach `SPEC-081`
      hat, machen den Lauf rot. Datei, Zeile und Regelname jedes Befunds bleiben.
- [ ] **Beschreibung:** `harness/sensors/architecture-check.md` und die zwei Zeilen in `harness/README.md` §Sensors
      beschreiben Form, Zuordnung, Pflicht zum `id` an einem neuen Muster und die Grenzen nach
      [ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md) §Konsequenzen; keine nennt eine Zahl,
      die kein Lauf hält.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 wird unter jeder ihrer Mutationen rot, und die Meldung nennt den Befund, um den es geht. Die
      Mutationen laufen in Wegwerfkopien des committeten Stands.
- [ ] Die Probe für die Einträge ohne Beispiel (§3) ist gefahren; §7 nennt je Eintrag die gemeldete Kennung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die dort verlangten E2E-Targets.
      Die Datei-Tabelle in §3 enthält keinen; §7 belegt das am Diff.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier geprüft,
      im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.a-check.yml` | update | `rule_ids`, `id` an `constructs` und an der Sollform von `blf-model-tests`; Kopfkommentar nennt die Zuordnung und ihre Reihenfolge |
| `tools/repo/architecture-check.sh` | update | `rule_ids` in `oberste_schluessel`; Kopfkommentar mit der Form der Zeile |
| `tools/repo/architecture-fixtures.sh` | update | Auswertung liest die Kennung aus dem Ende der Zeile, der Vergleich nimmt sie auf, auch in der Ersetzung für B39; jede Zeile der Ausgabe muss lesbar sein; Kopfkommentar |
| `tools/repo/architecture/beispiele/erwartet.txt` | update | Kennung je Befundzeile nach [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) und [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); Zeilen `ohne-befund` bleiben; Kopfkommentar mit der neuen Form |
| `harness/sensors/architecture-check.md` | update | §Vertrag (Bericht), §Prüfer und Regelquellen, §Ein Modul oder eine Kante nachtragen, §Beispiele, §Grenze |
| `harness/README.md` §Sensors | update | Zeilen `make architecture-check` und `make architecture-fixtures`: Form mit Kennung und Bindung an [ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md); Zellenlänge prüft `make docs-check` |
| `stempel/fixtures-architecture-check` | update | allein durch `make gates` (`AGENTS.md` §3.8) |
| `.harness/skills/reviewer.md`, `repo.mk`, `tools/repo/stempel.sh` | read | keine Änderung: Der Skill verlangt das Lesen jedes Diffs an der Regelquelle schon, Target und Eingänge des Stempels bleiben |

### Bestand, gemessen am 2027-01-01

Probe mit a-check v0.29.1 (Digest aus `a-check.mk`) auf einer Wegwerfkopie des Stands `3e171bf53` (Merge von `main`
`ec2af1723` in den Zweig der ADR), Beispielbaum darüber, Zuordnung aus dem [Beleg der
ADR](../../adr/belege/0245/README.md):

- 107 Befunde, Exit 1, jeder mit Kennung, dieselbe Verteilung wie im Beleg. Zusammen mit der erwarteten Menge, die
  ebenso viele Zeilen führt, heißt das: Der Bestand selbst trägt keinen Befund bei. Ein Umbau von Code ist nicht nötig.
- Ein Befund, den kein Eintrag trifft, endet auf `[id=- quelle=… ziel=…]`; die Zeile fehlt nicht.
- Mit einer eigenen Kennung je Eintrag feuern 15 der 19 Einträge unter `rule_ids` und 11 der 15 Muster. Ohne Befund
  bleiben `shape-unlisted` an `iam-domain`, `port-impurity`, die Rückfalleinträge `app` und `port`, die Deklaration
  eines Pakets der zweiten Rolle, `javax.sql`, `javax.naming`, `com.sun.jndi` und das `id` an `blf-model-tests`. Die ADR
  nennt davon vier unter „Zuordnung ohne Beispiel“, zwei belegt ihr Beleg mit einer Probe; die drei Namen der
  JDK-Technik stehen dort nicht.
- Entfällt `{rule: forbidden-construct}`, `{rule: wrong-direction}`, das `id` der Nennung eines Pakets der zweiten Rolle
  oder das einer Sperrliste der Typmodule, bleibt jede Kennung gleich, weil ein späterer Eintrag dieselbe gibt. Rot wird
  dort allein ein falscher Wert. Die Einträge bleiben, weil `SPEC-279` Nr. 3 den Punkt nennt.

### Matrix

Teststufe ist für jede Zelle außer C1 und C2 der Lauf `make architecture-fixtures`. „Wert“ heißt: Die Kennung des
Eintrags wird durch eine andere ersetzt.

| Zelle | Eingang | Erwartung (Spec-Stelle) | Rote Mutation |
|---|---|---|---|
| R1 | B06, Kern zu Adapter | `HEX-01` (`SPEC-279` Nr. 3) | `{to: adapter, id: HEX-01}` entfernt: B06 trägt `HEX-02` |
| R2 | B09, Driven zu Driving Adapter | `HEX-04` | `{from: driven}` hinter `{from: adapter}` gestellt: B09 trägt `HEX-03` |
| R3 | B16, Connector zu Fachmodul | `HEX-04` | `{from: iam-driven}` entfernt: `HEX-03` |
| R4 | B08, Driving zu Driven Adapter | `HEX-03` | `{from: adapter}` entfernt: `HEX-01` |
| R5 | B07, Kern zu IAM-Modul | `HEX-01` | Wert |
| R6 | B15, `open-iam-domain` zum Kern | `SPEC-076.g` | Eintrag entfernt: `HEX-01` |
| R7 | B01 bis B05, B13, B17, B27, Technik | `HEX-02` | `{rule: app-impurity}` entfernt: `HEX-01` |
| R8 | B20 bis B26 und `B43WorkerProcess.kt`, Driven Port im Worker | `HEX-03` | Wert |
| R9 | B44 und B46, Import und Build-Datei eines Typmoduls | `SPEC-076.d` | `{from: iam-types}` entfernt: `HEX-01` und `SPEC-076` |
| R10 | B30 und B38 an `blf-testing`, B31 an `open-iam-testing` | `SPEC-076.h` | je Eintrag `werkzeug` und `iam-werkzeug` entfernt: `SPEC-076` |
| R11 | B11, B12, B14, B28, B36, B37, übrige Build-Dateien | `SPEC-076` | `{rule: shape-unlisted}` entfernt: `HEX-01` oder `HEX-04` |
| R12 | B41 `shape-differs`, B39 `shape-unused`, B45 `layer-unassigned` | `SPEC-076`, `SPEC-076`, `SPEC-279.2` | je Eintrag entfernt: `-` |
| M1 | B10, B29, B32, Port-Namen | `HEX-05` | `id` am Muster entfernt: `HEX-01` |
| M2 | B33 und B35, `AuditChainStore` | `ARCH-NEG-29` | `id` entfernt: `HEX-01` und `-` |
| M3 | B34 und B35, `AuditLog` | `ARCH-NEG-30` | `id` entfernt: `HEX-01` und `-` |
| M4 | B42, Pseudonym-Schlüssel und Tresor; B47, Aufruf von `keys` | `ARCH-NEG-11` | je Muster das `id` entfernt: `HEX-01`, `HEX-04` und `-` |
| M5 | B43, `ProcessStepPort` | `HEX-03` | `id` entfernt: `HEX-01` und `-` |
| M6 | B17, ausgeschriebener Name aus `java.sql` | `HEX-02` | `id` entfernt: `HEX-01` |
| M7 | B40, Abgabe an einen Thread | `ARCH-NEG-40` | `id` entfernt: `HEX-01` |
| M8 | B19, Nennung eines Pakets der zweiten Rolle; B18, beide Sperrlisten | `HEX-01`; `SPEC-076.d` | Wert, je Muster |
| A1 | Auswertung einer Befundzeile | `pfad:zeile: regel kennung` (`SPEC-082`) | Der Ausdruck liest die Kennung nicht mit |
| A2 | Befund mit `id=-` | Abweichung, Exit 1 | wie R12; Gegenmutation: Die Auswertung lässt Zeilen mit `-` weg |
| A3 | Zeile der Ausgabe ohne lesbare Form, neben allen erwarteten Befunden | Abweichung, Exit 1, die Zeile steht in der Meldung | Die Auswertung verwirft unlesbare Zeilen still |
| A4 | Meldung, die selbst `[id=` enthält | gelesen wird der Teil am Zeilenende (`SPEC-081`) | Der Ausdruck nimmt das erste Vorkommen |
| K1 | `rule_ids` auf oberster Ebene | a-check startet (`SPEC-080`) | `rule_ids` aus `oberste_schluessel` entfernt: Exit 2 im Lauf der Beispiele |
| K2 | `cycles: fail` und `exceptions`, in jeder geführten Form | Exit 2 vor dem Start mit der Meldung der Prüfung (`SPEC-080`) | `cycles` in die Liste aufgenommen; Suche nach `exceptions` entfernt |
| C1 | Bestand | `make architecture-check` Exit 0 ohne Befund | Import von `org.springframework` in `blf-rules`: Exit 1, Zeile mit `id=HEX-02` auf stdout und in `a-check.txt` |
| C2 | Doku | `make docs-check` Exit 0 | Ausnahme: Inhalt hält das Review |

A3 und A4 brauchen eine gestellte Ausgabe. Der Implementer stellt sie in der Wegwerfkopie vor die Auswertung; ein
dauerhafter Selbsttest entsteht nicht, weil die Auswertung ein Ausdruck ist und jede Änderung an ihr A1 trifft.

**Einträge ohne Beispiel.** Eine Probe in der Wegwerfkopie löst je einen Befund aus: fremde Kante in der Build-Datei von
`open-iam-domain` (`SPEC-076.g`) und von `blf-model-tests` (`SPEC-076`), Technik in `blf-api` (`port-impurity`,
`HEX-02`), Paket `adapter.driving` in `blf-policy` (`HEX-01`), ausgeschriebene Namen aus `javax.sql`, `javax.naming` und
`com.sun.jndi` im Kern (`HEX-02`). Für die Rückfalleinträge `app` und `port` gibt es im Bestand keine Regel, die sie
auslöst; sie hält das Review gegen den [Beleg der ADR](../../adr/belege/0245/README.md).

### Satztabelle

| Satz | Träger |
|---|---|
| DoD 1 „`rule_ids` mit den 19 Einträgen … in dieser Reihenfolge“ | R1 bis R12; Einträge ohne Beispiel: Probe und Review |
| DoD 1 „ein `id` an jedem Eintrag unter `constructs`“ | M1 bis M8; Deklaration und drei Namen der JDK-Technik: Probe |
| DoD 1 „`id: SPEC-076` an … `blf-model-tests`“ | Probe; „sonst an keiner Zeile unter `shapes` und … `tech`“: Review |
| DoD 1 „lässt `rule_ids` auf oberster Ebene zu“ | K1 |
| DoD 1 „Der Bestand ist ohne Befund“ | C1 |
| DoD 2 „führt je Befund die Kennung, und der Lauf vergleicht“ | A1, dazu R1 bis M8 |
| DoD 2 „fehlende Kennung … Zeile …, die nicht die Form hat“ | A2, A3, A4 |
| DoD 2 „Datei, Zeile und Regelname jedes Befunds bleiben“ | Vergleich von `erwartet.txt` ohne die neue Spalte mit dem Stand davor; Ausnahme ist allein die Zeilennummer hinter B39, die der Lauf selbst bestimmt |
| DoD 3 | C2; Ausnahme: Inhalt hält das Review |
| `SPEC-075` „nennt Datei, Zeile, den Regelnamen …, den Import, das Muster oder den Block … und als Regel-ID die Kennung“ | C1, A1; „Schicht der Datei und, bei einer Kante, die Zielschicht“: schreibt a-check, gesehen an R1 in der Wegwerfkopie |
| `SPEC-076` „welche Kennung ein Befund trägt, steht in `SPEC-279` Nr. 3“ | R1 bis M8 |
| `SPEC-080` „`shapes`, `resolution` und `rule_ids` (geschlossene Menge)“, „jeder andere Schlüssel … Exit `2`“ | K1, K2 |
| `SPEC-081` Form der Zeile, `-` für eine fehlende Schicht, Ablage unter `build/reports/architecture-check/` | C1, A4; `-` an R12 |
| `SPEC-082` „Multimenge der Zeilen `pfad:zeile: regel kennung`“, „Fehlende und überzählige Befunde“ | A1, A2, A3 |
| `SPEC-082` Zeilenform `pfad:zeile: regel` bei `ARCH-NEG-41` und `ARCH-NEG-42` | Ausnahme: anderer Prüfer in `make test`, unverändert |
| `SPEC-279` Nr. 2 c) Regel `HEX-01` | Probe „Paket `adapter.driving` in `blf-policy`“ |
| `SPEC-279` Nr. 3, Punkt Textmuster | M1 bis M8; `SPEC-076.i`: Ausnahme, das Muster gibt es noch nicht (§1) |
| `SPEC-279` Nr. 3, Punkte Typmodul, Testkit, `open-iam-domain`, jede andere Build-Datei | R9, R10, Probe, R11 und R12 |
| `SPEC-279` Nr. 3, Punkte ohne Schicht, Worker, Kante von `open-iam-domain` | R12, R8, R6 |
| `SPEC-279` Nr. 3, Punkte Driven und Driving Adapter, Kante aus anderer Schicht, Technik | R2 und R3, R4, R1 und R5, R7 |
| `SPEC-279` Nr. 4, `ARCH-NEG-09` bei `HEX-01` | R5 |
| [ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md), Fitness Function „Beispiele, ein Lauf“ | `make architecture-fixtures`: R1, R2, M1 |
| [ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md), Fitness Function „Schlüsselprobe“ | `make architecture-check`, `make architecture-fixtures`: K1, K2 |
| [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), Fitness Function „Befundmenge“ und „Bestand der Kennungen“ | `make architecture-fixtures`: A1 und A2; der Bestand B01 bis `beispiele_soll` läuft unverändert mit |
| [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), Fitness Function | `make stempel-check`, unverändert; der Satz fährt nach der Änderung neu, weil `.a-check.yml`, beide Skripte und `erwartet.txt` sein Eingang sind. „Stichprobe“: abgelöst |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md),
[slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (erfüllt) und
[slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt) liegen in
`done/`,
[ADR-0245](../../adr/0245-regel-kennungen-aus-a-check.md) steht auf `main` auf `Accepted`, und kein Slice in
`in-progress/` ändert nach seinem §3 `.a-check.yml`, `tools/repo/architecture-check.sh`,
`tools/repo/architecture-fixtures.sh` oder `tools/repo/architecture/beispiele/`.

**Reihenfolge zu Slices mit denselben Dateien.** Mehrere Pläne in `open/` ändern `.a-check.yml`, etwa
[slice-781](slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md),
[slice-598](slice-598-reflection-nur-in-der-zone-pruefen.md),
[slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) und
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
mit slice-839. Keiner wartet auf diesen Slice.
Schließt einer vorher, ordnet dieser Slice dessen Muster, Schichten und Beispiele mit zu und misst den Bestand neu;
schließt er danach, bringt er das `id` und die Kennung in `erwartet.txt` selbst mit. Ohne sie ist
`make architecture-fixtures` rot, sobald ein Beispiel den Eintrag trifft.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung braucht am
  Bau-Stand eigenen Code neben `.a-check.yml` und der Auswertung der Beispiele.
- `in-progress` → `open` (blockiert — Carveout?): Ein Befund bekommt eine Kennung, die `SPEC-279` Nr. 3
  widerspricht, und keine Reihenfolge der Einträge behebt es; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` ist auf dem Stand für `main` grün, Review und Verifikation liegen ohne
offenen blockierenden Befund vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Falsche Kennung ohne Beispiel:** Ein Eintrag, den kein Beispiel auslöst, kann falsch sein; der Exit bleibt richtig,
  der Leser landet bei der falschen Regel. Die Probe in §3 trifft den Bau-Stand, danach hält es das Review —
  **Ausgang:** offen bis zur Closure.
- **Neues Muster ohne `id`:** Der Befund fällt auf die Kennung seiner Rolle, etwa `HEX-01` (M1 bis M7). Ein Beispiel
  zeigt das, weil `erwartet.txt` die richtige Kennung führt; ohne Beispiel zeigt es niemand. Die Sensor-Beschreibung
  nennt die Pflicht — **Ausgang:** offen bis zur Closure.
- **Zellenlänge in `harness/README.md`:** Beide Zeilen wachsen um Form und ADR
  ([Beobachtung](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/observation.md)); `make docs-check` prüft sie.
  Einzelheiten stehen in der Sensor-Beschreibung — **Ausgang:** offen bis zur Closure.
- **Wechsel des Pins:** Ein neues a-check kann die Form am Zeilenende ändern. A1 und A3 machen den Lauf der Beispiele
  dann rot, weil `A_CHECK_REF` Eingang des Stempels ist — **Ausgang:** offen bis zur Closure.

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

Offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice
ändert die Architekturprüfung und ihre Beschreibung. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im
[Register](../observations/README.md) gesichtet, beim Start zu wiederholen:

- [sensorzelle-nach-merge-zu-lang](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/observation.md), 4 Belege,
  offen: Risiko in §6.
- [fall-rot-an-anderer-stelle](../observations/BEO-ALL/fall-rot-an-anderer-stelle/observation.md), 7 Belege, offen: Die
  DoD verlangt die Meldung je Mutation; K1 ist absichtlich am Exit 2 rot, seine Meldung nennt `rule_ids`.
- [tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md), verkörpert: Einträge
  ohne Beispiel und solche, deren Wegfall niemand sieht, stehen in §3.
- [treffer-hinter-grep-q](../observations/BEO-ALL/treffer-hinter-grep-q-unter-pipefail-verloren/observation.md), 1
  Beleg, offen: Die Auswertung sucht ohne `grep -q` hinter einer Pipe.
- [abschliessende-liste-unvollstaendig](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/observation.md),
  verkörpert: Die Liste der Schlüssel steht in `SPEC-080` und im Skript; K1 und K2 halten die geänderte Stelle.

**Modus-Begründungsblock — Umfang.** Pflicht, sobald mindestens eine berührte
Sub-Area BF oder Hybrid ist — einer pro Sub-Area. Bei reinem GF genügt der
Hinweis *"alle berührten Sub-Areas GF"*; bei reinem Refactor ohne neue
Sub-Area-Berührung entfällt **er** — nicht der Abschnitt.

Alle berührten Sub-Areas GF.
