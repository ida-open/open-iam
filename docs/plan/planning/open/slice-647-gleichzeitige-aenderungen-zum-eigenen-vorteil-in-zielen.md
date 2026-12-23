# Slice slice-647: Gleichzeitige Änderungen zum eigenen Vorteil in Zielen abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) (Fitness Function, Zeile „Autorisierungs-E2E“)

**Berührte Spec-Stellen:** `SPEC-399` (`POL-E2E-046`) · `SPEC-386` · `SPEC-404` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Zwei Änderungen, die erst zusammen einen eigenen Vorteil ergeben, gelingen auch gleichzeitig nicht beide.
Das gilt für zwei Befehle derselben Person, für zwei Prozesse und für eine Änderung neben einer Aktivierung oder
Freigabe.

**Herkunft:** [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) verlangt `POL-E2E-046`; kein Plan nannte
einen Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.
- Keine übrigen Szenarien aus der Zeile der ADR — sie prüfen andere Regeln; sie sammelt
  [slice-649](slice-649-offene-szenarien-zu-eigenen-vorteilen-belegen.md).
- Kein eigenes Target für diese Szenarien: Das in der ADR genannte gibt es nicht; die Fälle laufen in `make
  e2e-embedded`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Szenario:** `POL-E2E-046` läuft in der Basiskomposition grün, je mit beiden Reihenfolgen des Commits.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Testklasse; Fixture für Abbildung und Gruppe im Ziel) | neu | Zellen G1 bis G6 |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 2 bis 3 Kotlin-Dateien.

**Matrix nach Klassen** (alle in `make e2e-embedded`): Die Regel der Abbildung verlangt eine Gruppe, wenn
`identity.abteilung == einheit.kennzeichen`. Zwischen Prüfung und Commit hält der Fall die erste Transaktion an.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | zwei gleichzeitige Befehle derselben Person: eigene Abteilung und Kennzeichen der Einheit, jeder allein ohne Gewinn | höchstens einer gelingt, der andere `OWN_ADVANTAGE_REJECTED`; keine Gruppe im Ziel; kein Deadlock | E2E | Prüfung liest vor der Sperre |
| G2 | dieselben Änderungen durch zwei Prozesse, ohne aktives Modell und mit eigener Policy | wie G1 | E2E | Schutz hängt am aktiven Modell; Prozessweg prüft nicht |
| G3 | Änderung eines Attributs, während ein Paket aktiviert wird, das es erst zur Eingabe macht; Änderung zuerst | Änderung festgeschrieben, danach Aktivierung | E2E | Aktivierung übergeht die wartende Änderung |
| G4 | G3, Aktivierung zuerst | Änderung mit dem neuen Stand geprüft, `OWN_ADVANTAGE_REJECTED` | E2E | Änderung prüft mit dem alten Stand |
| G5 | G3 und G4 mit Freigabe einer Abbildung statt der Aktivierung | wie dort | E2E | Freigabe nimmt die Sperre nicht |
| G6 | Gegenprobe: dieselben gleichzeitigen Änderungen durch zwei verschiedene, nicht begünstigte Personen | beide gelingen | E2E | jede Gleichzeitigkeit führt zur Abweisung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `POL-E2E-046`: zwei Commands derselben Person | G1 |
| ohne aktives Modell und mit eigener Policy durch zwei Prozesse | G2 |
| Command neben Aktivierung oder Freigabe | G3 bis G5 |
| Orakel: höchstens eine gelingt; vor oder nach der Aktivierung; kein Deadlock | G1 bis G5 |
| „beide Kompositionen“ | Ausnahme für die verteilte: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), Fitness Function, Zeile „Autorisierungs-E2E“, Teil `POL-E2E-046` | G1 bis G6 |
| DoD Szenario | G1 bis G6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) (Freigabe der Abbildung) und
[slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) (Prüfung eigener Vorteile in
Zielen) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): G3 bis G5 gehen in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall wird am gebauten Code rot; der Befund bekommt einen eigenen Slice.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die übrigen Szenarien der Zeile sammelt
  [slice-649](slice-649-offene-szenarien-zu-eigenen-vorteilen-belegen.md); prüft einer seiner Teile gleichzeitige
  Änderungen im selben Aufbau,
  entsteht der Fall doppelt. Der Schnitt von slice-649 gleicht das ab — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Durchstiche der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/folgepflicht-einer-adr-ohne-traeger`.

Alle berührten Sub-Areas GF.
