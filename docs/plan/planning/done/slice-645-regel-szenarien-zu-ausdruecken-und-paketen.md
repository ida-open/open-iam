# Slice slice-645: Regel-Szenarien zu Ausdrücken und Paketen in der Basiskomposition

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) (Fitness Function, Zeile „Regel-E2E“)

**Berührte Spec-Stellen:** `SPEC-466` (`REG-E2E-003`, `REG-E2E-004`, `REG-E2E-007`) · `SPEC-460` · `SPEC-463` ·
`SPEC-123` („Ausgewertete Regeln“) —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-645)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Drei Regel-Szenarien der Spezifikation laufen mit PostgreSQL: unzulässige Ausdrücke werden bei der Übergabe
abgewiesen, Rechenergebnisse stimmen bis zur letzten Stelle, und zwei Pakete kommen sich nicht in die Quere.

**Herkunft:** [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) verlangt `REG-E2E-003` bis `-007` und
`-014`. Für 003 bis 007 nannte kein Plan einen Träger; 005 und 006 trägt
[slice-646](../in-progress/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein `REG-E2E-005` und `-006` —
  [slice-646](../in-progress/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md),
  der eigene Aufbauten braucht.
- Kein `REG-E2E-014` — es prüft Entzüge über Quellen, Anfragen und Kampagnen, die erst die IAM-Wellen bauen; Träger ist
  [slice-706](../open/slice-706-entzugswege-unter-validierungen-im-e2e-belegen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md),
  das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Abweisung:** `REG-E2E-003` läuft grün, je Ausdrucksfehler mit Ausdruckspfad und unverändertem Stand.
- [x] **Rechnen:** `REG-E2E-004` läuft grün, jeder Wert aus der Zeile einzeln.
- [x] **Zwei Pakete:** `REG-E2E-007` läuft grün, auch bei gleichzeitiger Aktivierung.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (`AusdruckAbweisungDurchstichTest.kt`, `AusdruckWerteDurchstichTest.kt`, `RegelpaketeDurchstichTest.kt`, `AusdruckFixture.kt`; eigener Typ mit berechneten Attributen `DECIMAL`, `INTEGER`, `TEXT` und `DATE`; Aufbau wie `MultiRelationPathDurchstichTest.kt`) | neu | Zellen A1 bis A9 |
| `blf/core/blf-rules/src/test/` oder `blf/core/blf-engine/src/test/` | update, soweit der Fall fehlt | A3: Code zu `scale` |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 3 bis 4 Kotlin-Dateien.

**Matrix nach Klassen** (E2E heißt `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | 003: unbekannter `op`; falsche Zahl von Argumenten; unpassender Typ; `subject` in einer Regel; unbekanntes Attribut; Pfad über nicht deklarierte Relation; Tiefe genau an und über `MAX_EXPRESSION_DEPTH` | je Abweisung mit Ausdruckspfad, nichts ausgeführt, aktiver Stand gleich; an der Grenze angenommen | E2E | je Fehler: Prüfung entfällt; Pfad fehlt |
| A2 | 004: `div(1,3)`; `round(2.5)`, `round(-2.5)`; `floor(-1.5)` | `0.333333333333333333`; `3`, `-3`; `-2` | E2E | andere Rundung oder Stellenzahl |
| A3 | 004: `add` an der 64-Bit-Grenze; `DECIMAL` mit mehr als 38 Stellen; Wert über `scale`; je als berechnetes Attribut. Die ersten beiden dazu im `when` einer Validierung. Gegenprobe im selben Aufbau: Werte genau an der Grenze | Auftrag `PENDING`, `attempts` 1, Objekt, Version und Outbox unverändert, auch kein anderes Attribut des Pakets; an der Validierung `EVALUATION_ERROR` am Objektbefehl; Gegenprobe `COMPLETED`, Wert geschrieben | E2E; Code zu `scale`: Unit | Überlauf läuft um; Wert wird gekürzt; ein Attribut des Pakets bleibt geschrieben |
| A4 | 004: `length` eines Zeichens außerhalb der Basisebene und eines `e` mit kombinierendem Akzent; `substring` hinter dem Ende | 1 und 2; gekürzt | E2E | Zählung nach UTF-16; Normalisierung |
| A5 | 004: `dateAdd` am 31. Januar, `dateDiff` bis 28. Februar | `2026-02-28`; `0` | E2E | Tage laufen über; Monat wird aufgerundet |
| A6 | 007: zweites Paket führt dasselbe berechnete Attribut | `RULE_PACKAGE_REJECTED` | E2E | Prüfung nur im selben Paket |
| A7 | 007: zwei Pakete bilden erst zusammen einen Zyklus, nacheinander | `RULE_CYCLE_DETECTED` | E2E | Graph je Paket |
| A8 | A7 gleichzeitig: Eine Verbindung hält den Rechtezähler, bis beide Aktivierungen in der Datenbank darauf warten, und gibt ihn dann frei; aus zwei Kompositionen | genau eine aktiv, die andere `RULE_CYCLE_DETECTED`; kein Deadlock | E2E | Zyklus vor der Sperre geprüft |
| A9 | 007: zwei Pakete mit je einem berechneten Attribut desselben Typs und je einer erfüllten Validierung, die dessen Eingabe liest; eine Änderung beider Eingaben | je Paket ein Auftrag und ein Auditereignis mit seiner `rulePackageId`; das der Änderung ohne `rulePackageId`, mit beiden Paketen in `evaluations`, aufsteigend | E2E | ein gemeinsames Ereignis; `evaluations` nennt eines; `rulePackageId` an der Änderung |

A9 trägt je Paket eine Validierung: Die Änderung selbst wertet allein Validierungen und das Berechtigungsmodell aus;
die berechneten Attribute folgen im Auftrag. Bestimmt das Framework sie schon vor dem Schreiben
(`SPEC-123`, „Ausgewertete Regeln“ a)), nennt `evaluations` ihre Stände heute nicht; das trägt
[slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `REG-E2E-003` | A1 |
| `REG-E2E-004`: jeder Wert | A2 bis A5; „in beiden Läufen gleich“ [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `REG-E2E-007` | A6 bis A9 |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function, Zeile „Regel-E2E“ | A1 bis A9; `REG-E2E-005`, `-006` [slice-646](../in-progress/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md); verteilter Lauf [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Abweisung / Rechnen / Zwei Pakete | A1 / A2 bis A5 / A6 bis A9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Keine offene Bedingung;
[slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) liegt in
`done/`. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben. Der Slice legt neue Testklassen
an und läuft neben jedem anderen; wer später auf `main` geht, erzeugt die Matrix neu. Das
[Planreview](../../../reviews/2026-12-25-slice-645-plan-review.md) ist eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `REG-E2E-007` geht mit A6 bis A9 in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall wird am heutigen Code rot; der Befund bekommt einen eigenen Slice.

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

- Die Dauer von `make e2e-embedded` wächst; die Fälle zu A1 und A2 bis A5 teilen sich je eine Komposition —
  **Ausgang:** eingetreten. [wave-004-kern](../wave-004-kern.md) prüft T3 nach ADR-0101 mit dem Beleg aus §7.
- `REG-E2E-014` läuft erst in `wave-005-iam`; Träger ist
  [slice-706](../open/slice-706-entzugswege-unter-validierungen-im-e2e-belegen.md).
  **Ausgang:** weiter offen bei slice-706, da der Entzug die IAM-Komposition braucht.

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

**Lieferung.** Die Basiskomposition belegt die Ausdruckspfade und die Tiefengrenze, die gespeicherten
Rechenergebnisse und den gemeinsamen Graphen zweier Regelpakete. A8 wartet mit der Freigabe des Rechtezählers,
bis beide Aktivierungen darauf warten. A9 prüft am Änderungsereignis die geordnete Liste beider Pakete und an
jeder Rückschreibung die einzelne Paketkennung. Die vier Durchstichdateien und der Unitfall zur Skala ergeben
fünf Kotlin-Dateien. Die verteilte Wiederholung liegt bei
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

[Review](../../../reviews/2026-12-28-slice-645.md),
[Verifikation](../../../reviews/2026-12-28-slice-645-verifikation.md) und
[Validierung](../../../reviews/2026-12-28-slice-645-validierung.md) belegen die Lieferpunkte und Gegenproben.
Die Verifikation bestätigt die Integrations- und Generatorstempel. Auf `1f93c3d2a` lief
`make gates spec-abdeckung` mit 4494 Fällen mit Kennung und null Befunden. Die Teststempel stehen in
`e58b98887`. Auf `main` bestand `make gates` auf `d40b98192` mit Exit 0.

**Abschlussläufe.** Der Rechner hat 20 logische CPUs und 31 GiB RAM. Zwei CPUs und 2 GiB blieben reserviert.
Je Target galten 300 % CPU, 3 GiB RAM, kein Swap und 3600 Sekunden, für PostgreSQL 200 % und 1 GiB,
für vier Archivplätze je 100 % und 512 MiB. Nach [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
waren beide Plätze vor dem Start reserviert. Embedded lief parallel zu Embedded von slice-644 auf `ac161c8a8`
in getrennten Bäumen mit eigenen Gradle-Verzeichnissen und Compose-Projekten. Zusammen belegten die Profile
18 CPUs und 12 GiB. Keycloak lief als einziger Durchstich mit zusätzlich 200 % und 1,5 GiB für Keycloak.

| Ziel | Commit | Exit | Laufzeit |
|---|---|---:|---|
| `make e2e-embedded` | `d40b98192` | 0 | 21:04:25 bis 21:25:35, 1270 s, 376 Fälle |
| `make keycloak-e2e-embedded` | `d40b98192` | 0 | 21:26:54 bis 21:29:56, 182 s, 15 Fälle |

**Beobachtung.** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` hat einen
[Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-645.md).
1452 Sekunden überschreiten die Schwelle von 1200 Sekunden aus ADR-0101 um 252 Sekunden.
Die Wellen-Closure prüft T3 und die drei Paarungen.

**Steering-Loop.** Neuer Sensor für gleichzeitige Paketaktivierungen. Die Freigabe nach zwei
beobachteten Wartenden macht den gemeinsamen Sperrpunkt zur Testbedingung. Die Gegenprobe mit vorgezogener Prüfung
verletzt die Eindeutigkeit des Gewinners.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

Alle berührten Sub-Areas GF.
