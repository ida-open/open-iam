# Slice slice-629: Beiträge über berechnete Eingaben ablösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 a) (1) „Ablösen“ (Bedingung der Zwischenwerte) und „Auftrag“ (Satz zur
Berechnung, ausgelassene Aufgabe), (3) letzte Sätze, Nr. 9 c) · `SPEC-004` j) (Vorrang) · `POL-E2E-059` — gelesen, nicht
geändert.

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

**Ziel:** Liest ein unbestimmter Wert ein anderes berechnetes Attribut, wird er wieder bestimmt, sobald die nicht
berechneten Eingaben dahinter neu geschrieben und alle Zwischenwerte nachgerechnet sind.

**Warum gewartet wird:** Solange ein Zwischenwert noch mit der alten Eingabe gerechnet ist, steckt die abgelöste
Änderung noch in ihm. Entfiele der Beitrag vorher, gewänne die Person, deren Änderung abgelöst wurde.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ablösen ohne Zwischenwerte — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) hat es gebaut.
- Kein Teilfall (g) mit Bestätigen — [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Kein zweiter Aufbau aus einem Verwerfen für (b), (c) und (i) —
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md), sobald der Hauptcode
  Aufträge verwirft.
- Keine Sperre zwischen einer Änderung und einer Aktivierung — `SPEC-386` Nr. 6 ordnet beide über den Rechtezähler, eine
  wartet auf die andere. Es bleiben zwei Reihenfolgen; beide prüft W7. Die Sperre besteht schon und ändert sich hier
  nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Aktuell:** Ein abgelöster Beitrag entfällt erst, wenn jedes andere berechnete Attribut, das der Wert auch
      mittelbar liest, nach `SPEC-386` Nr. 9 a) (1) aktuell ist.
- [ ] **Warten:** Die Aufgabe des Vermerks läuft weiter, bis kein abgelöster Beitrag mehr an ihm steht, ohne Versuche
      zu verbrauchen; eine Berechnung, die einen zurücklässt, sorgt für eine Aufgabe am aktiven Stand, ebenso die
      Aufgabe selbst, wenn sie ihr Ergebnis nach dem Vorrang auslässt.
- [ ] **Nachweis:** `POL-E2E-059` (a) bis (f) und (h) bis (k) bestehen im Aufbau mit Vorteil.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt` | update | Bedingung vor dem Entfernen; eine ausgelassene Berechnung entfernt nichts |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt` | update | Aufgabe des Vermerks zurück nach `PENDING`; neue Aufgabe am aktiven Stand |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPreparation.kt` | update | mittelbar gelesene berechnete Attribute und ihre Aufträge |
| `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/` (`RecalculationBlockJobsTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen |
| `referenzanwendung/src/durchstich/` | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| G1 | Zwischenwert mit Auftrag in `PENDING`; `IN_PROGRESS`; `QUARANTINED`; abgeschlossen; verworfen | nicht aktuell, dreimal; aktuell, zweimal | je Zustand eine: allein `PENDING` zählt | U |
| G2 | Offener Eintrag ohne `jobs` an einer Eingabe des Zwischenwerts; an einer fremden Eingabe | nicht aktuell; aktuell | aktuell allein nach Aufträgen | U |
| G3 | Zwischenwert zwei Stufen entfernt; an einem anderen Objekt; vom selben Auftrag gerechnet | zählt; zählt; zählt nicht | allein unmittelbar gelesene Zwischenwerte | U |
| G4 | Offen ist allein die Aufgabe eines Vermerks am Zwischenwert (i) | aktuell | die Aufgabe eines Vermerks zählt als Auftrag des Zwischenwerts | U |
| G5 | C entfernt die Relation zum Objekt der Eingabe, der Zwischenwert ist noch nicht gerechnet (h) | nicht aktuell | aktuell allein nach offenen Einträgen derselben Stelle | U |
| G6 | Berechnung, deren Ergebnis der Vorrang auslässt; alle Zwischenwerte aktuell | abgelöste Beiträge bleiben am Vermerk | auch eine ausgelassene entfernt sie | U |
| W1 | Aufgabe des Vermerks gerechnet, abgelöster Beitrag bleibt, `version` gleich `causeVersion` | `PENDING`, `attempts` unverändert, Backoff wie nach `POLICY_LIMIT_EXCEEDED`; `blf.recalculation.deferred` 0 | die Aufgabe endet (c); ein Versuch wird gezählt; der Durchlauf zählt als Fehler | U |
| W2 | wie W1, `version` ist höher | `COMPLETED`, die jüngere Aufgabe wartet | beide warten | U |
| W3 | Gewöhnlicher Auftrag ändert den Vermerk und lässt einen abgelösten Beitrag | neue Aufgabe am aktiven Stand mit neuer `version` | keine Aufgabe, der Vermerk bleibt stehen | U |
| W4 | Zwei Vermerke lesen den Wert des jeweils anderen Objekts | beide enden | Aufgaben warten aufeinander | U |
| W5 | Aufgabe des Vermerks am älteren Stand lässt ihr Ergebnis aus; `version` des Vermerks gleich `causeVersion`; höher; je mit und ohne abgelösten Beitrag | `COMPLETED`, `version` steigt, neue Aufgabe am aktiven Stand | neue Aufgabe allein bei gleicher `version`; allein mit abgelöstem Beitrag | U |
| W6 | wie W5, der aktive Stand führt das Attribut nicht | `COMPLETED`, keine neue Aufgabe | neue Aufgabe ohne Blick auf den aktiven Stand | U |
| W7 | Die Aufgabe des Vermerks wartet; C schreibt eine Eingabe neu, während ein neuerer Stand desselben Pakets aktiviert wird: Änderung zuerst festgeschrieben; Aktivierung zuerst | in beiden Reihenfolgen A bestimmt, Vermerk entfernt, kein Auftrag mehr fällig | die neue Aufgabe erhält den Stand der wartenden | U |
| W8 | Gewöhnlicher Auftrag am älteren Stand lässt sein Ergebnis aus, ein Vermerk besteht | Vermerk und `version` unverändert, keine neue Aufgabe | jede ausgelassene Berechnung legt eine Aufgabe an | U |
| Z1 | `POL-E2E-059` (a) bis (f), (h) bis (k), je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| D1 | (b) und (d) über Befehle und Worker gegen PostgreSQL | wie dort | wie Z1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (1) Ablösen erst, wenn jedes andere berechnete Attribut aktuell ist, auch mittelbar, und nicht derselbe Auftrag es rechnet | G1 bis G3 |
| (1) Aktuell: kein Auftrag in `PENDING`, `IN_PROGRESS`, `QUARANTINED`, ohne die Aufgaben eines Vermerks; kein offener Eintrag ohne `jobs` | G1, G2, G4, G5 |
| (1) Ablösen allein durch eine Berechnung, deren Ergebnis der Vorrang nicht auslässt | G6 |
| (1) Bis dahin zählen abgelöste Beiträge weiter mit | Z1 (d), (h) |
| (1) Auftrag: jede Berechnung, die den Vermerk ändert und einen abgelösten Beitrag lässt; Aufgabe am aktiven Stand | W3, W7 |
| (1) Auftrag: ausgelassene Aufgabe eines Vermerks, gleich welche `version` und ob ein abgelöster Beitrag besteht; keine, wenn der aktive Stand das Attribut nicht führt | W5, W6 |
| (3) Ausgelassene Berechnung schreibt den Vermerk nicht; Ausnahme ist seine Aufgabe | W5, W8 |
| (3) Ausgelassene Aufgabe ist `COMPLETED` | W5 |
| `SPEC-004` j) Aufgabe des Vermerks geht auf den aktiven Stand über | W5, W7, Z1 (j), (k) |
| `SPEC-386` Nr. 6: Änderung und Aktivierung laufen nacheinander | W7 für beide Reihenfolgen; Sperre: Ausnahme, besteht und bleibt unverändert (§1) |
| (3) Allein die Aufgabe des Vermerks wartet; höhere `version` überlässt der jüngeren | W1, W2 |
| Nr. 9 c): Rückweg bei einer berechneten Eingabe über deren nicht berechnete Eingaben | Z1 (b), (c) |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function `POL-E2E-059` | Z1; (g): [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md); zweiter Aufbau von (b), (c), (i): [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| DoD Aktuell / Warten / Nachweis | G1 bis G6 / W1 bis W8 / Z1, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) liegt in `done/`, und kein Slice in `in-progress/`
nennt in §3 `RecalculationRunner.kt`, `RecalculationBlockNotes.kt` oder `RecalculationPreparation.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die mittelbar gelesenen Zwischenwerte lassen sich nicht aus dem geladenen
  Abhängigkeitsgraphen bestimmen; die Lesung geht dann als eigener Slice voraus.
- `in-progress` → `open` (blockiert): W4 endet nach dem Wortlaut nicht; dann ist die Festlegung lückenhaft.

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

- Ein Zwischenwert in `QUARANTINED` hält den Vermerk an, bis jemand ihn wiederaufnimmt oder verwirft; das ist die
  Zusage der Spezifikation — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle G4).

Alle berührten Sub-Areas GF.
