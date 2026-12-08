# Slice slice-244: Prozessstart aus Rollenzuweisung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-004-kern` (Zeile der [Roadmap](../in-progress/roadmap.md), zur Eröffnung aufzunehmen).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5 a).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 1–3 und 5 · `SPEC-462` Nr. 2 · `SPEC-465` Nr. 4
(`RoleAssignmentChanged.v1`).

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Im lokalen Pfad startet `RoleAssignmentChanged.v1` aus der Outbox eine Prozessinstanz aus einer passenden
wirksamen Prozessdefinition am auslösenden Objekt `identity`.

**Übernimmt:** [slice-071](../done/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) §2 und §6, Instanzanlage mit passender wirksamer Definition
aus [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-31b.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Start über `MessageIntakePort` bleibt bei `wave-006-adapter`. R-31b betrifft den Aufruf des `ProcessStarter`
  durch `EventWriter` in der Transaktion ohne Messaging-Adapter.
- Die übrigen Ereignistypen und ihre Filter, die Felder `schemaVersion` und `validTo?` aus R-44 sowie allgemeine
  Fehlformen in `EventTrigger.of` folgen den Trägern in §6 von `slice-071`. Der Teilumfang von R-31b betrifft die
  Aufnahme des festen Typs `identity` in den Lade- und Startpfad.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Reader und der Checker lassen `RoleAssignmentChanged.v1` nach `SPEC-005` Nr. 5 und `SPEC-462` Nr. 2
      bei eingebundenem Erzeugermodul mit ausgelassenem `typeId` oder dem festen Typ `identity` zu. Ein fremder
      Typ, `relationTypeId`, `change` und der Typ ohne eingebundenes Erzeugermodul werden wie spezifiziert mit
      `PROCESS_DEFINITION_INVALID` abgewiesen. Die Fälle prüfen die Übergabe der Definition an den Ladepfad,
      einschließlich einer Definition, die am festen Objekttyp eine Regel auswertet.
- [ ] Ein lokaler Fall lädt eine passende Definition aus einem wirksamen Regelpaket und führt die gespeicherte
      Outbox-Zeile über `EventWriter` und den echten `ProcessStarter` zur Instanz. Er prüft die Bindung an
      `(packageId, version, digest)` und `payload.identityId` bei davon verschiedener `aggregateId`. Eine
      erneuter Aufruf des `ProcessStarter` mit derselben Outbox-Zeile erzeugt für dieselbe Definition keine
      weitere Instanz. Ein Fall mit der Definition ausschließlich in einem unwirksamen Stand belegt die Auswahlgrenze.

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update zum lokalen Ereignisstart, falls die öffentliche Beschreibung berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model` · `RulePackageReader` | update | Definition mit festem Objekttyp einlesen und eventbezogene Filter prüfen (`SPEC-462` Nr. 2 a)). |
| `blf-rules` · `RuleChecker` und Übergabe des Eingabestands | update | Fester Typ bei der Prüfung der Definition und Verfügbarkeit des Ereignistyps aus der Modulkomposition (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2 b)). |
| `blf-process` · `EventTrigger` und `ProcessKernel` | prüfen, bei Bedarf update | Auswahl und Bindung der wirksamen Definition am Objekt der Outbox-Zeile (`SPEC-005` Nr. 3 und 5, `SPEC-465` Nr. 4). |
| `RulePackageReaderTest.kt`, `RuleCheckerTest.kt` | update | Positive und negative Fälle der Lade- und Prüfregeln (`SPEC-462` Nr. 2, `SPEC-005` Nr. 5). |
| Lokaler Startpfad im Test von `blf-engine`, bestehende Prozess- und Paket-Fixtures | update | Outbox-Zeile → wirksame Definition → konkrete Instanz, mit festem Objekttyp und Wiederholfall (`SPEC-005` Nr. 1–3 und 5, `SPEC-465` Nr. 4). |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet und
[slice-071](../done/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) liegt in `done/`. Der Planner stimmt Datei-Berührungen mit
[slice-061](slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-062](slice-062-pruefungen-von-kern-und-regelpaket.md) ab.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Modulprüfung erfordert den Ausweis weiterer Ereignistypen
  über die Definition zu `RoleAssignmentChanged.v1` hinaus.
- `in-progress` → `open` (blockiert — Carveout?): Der verbindliche Weg zur Ermittlung der eingebundenen
  Erzeugermodule kann aus dem vorhandenen Initialisierungsstand nicht abgeleitet werden. Der Architect entscheidet den
  Vertrag vor der Implementierung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die zwei Liefer-Punkte sind auf dem Prüfstand in §2 mit ihren Fällen belegt und die Gates auf dem Hauptzweig grün.
Die unabhängige Verifikation bestätigt die Instanzanlage und die Grenzen der Definitionsauswahl. Der Lerneintrag steht in
§7 und das Review belegt die Auflösung von R-31b.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall mit direkt konstruierter Definition umgeht den Reader oder Checker und bestätigt nur den bereits
  vorhandenen Startmechanismus (`BEO-ALL/pruefumfang-kleiner-als-die-zusage`). **Ausgang:** offen bis zur Closure.
- Die Prüfung des festen Objekttyps kann dieselbe Vorgabe für `ObjectChanged.v2` aufweichen.
  **Ausgang:** offen bis zur Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).
Die Unterscheidung der Module begründet für den gemeinsamen Lade- und Startvertrag keine eigene Konvention und keinen
eigenen Reconciliation-Bestand.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (5× beim Zuschnitt) in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
