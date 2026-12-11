# Slice slice-386: DDL der PostgreSQL-Persistenz als Fixture prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 2, Nr. 8) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` (DDL-Fixture, Ableitung, Generator-Einheit) ·
`SPEC-256` · `SPEC-470` · `SPEC-513` Anm. 6.

**Verantwortlich:** Claude (Zweig `slice-386`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das DDL, das die Integrationseinheit von `blf-persistence-postgresql` installiert, liegt mit dem neutralen
Schema daneben als eingecheckte Datei in ihrem Integrations-Quellsatz; ein Unit-Test in `make test` hält die Ableitung
(Nr. 8 a) von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)), eine gestempelte Generator-Einheit hält
das DDL gegen das gepinnte Image (Nr. 8 b)), und ein Schreibtarget erzeugt beide Dateien neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine eigene Mechanik der Generator-Einheit, der Formprüfung und des Schreibtargets — `slice-384` baut sie am Archiv;
  dieser Slice wendet sie auf die Persistenz an.

- Keine Vertrags- und Systemfälle der Persistenz in der Integration — `slice-387`; dieser Slice legt den Quellsatz mit
  seinen Fixtures an.
- Kein Generator in `make gates` und keiner in der Integrationseinheit — Nr. 8 der ADR, Grund dort.
- Kein Wechsel von Generator oder Pin — der Pin steht nach
  [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md); ein Wechsel fährt die Generator-Einheit, er ist
  hier nicht Gegenstand.
- Kein Umbau der Schema-Ableitung im Durchstich — die Durchstiche rufen den Generator je Testklasse, bis `slice-389` sie
  in die E2E überführt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Fixture und Ableitung: Neutrales Schema und DDL liegen im Integrations-Quellsatz von `blf-persistence-postgresql`;
      ein Unit-Test des Adapters leitet aus den Testtypen der Einheit, als Snapshot gegeben, das neutrale Schema ab und
      vergleicht es byte-gleich mit dem Fixture; er braucht allein `blf-model`, keinen Core und kein Docker, und wird
      rot, wenn ein Byte des Fixtures oder ein Feld der Testtypen abweicht.
- [ ] Generator-Einheit: Ein Lauf außerhalb von `make gates` erzeugt ohne Netz mit dem gepinnten Image aus dem neutralen
      Schema das DDL und vergleicht es byte-gleich mit dem Fixture, Exit 1 bei Abweichung; er ist eine gestempelte
      Einheit mit den Eingängen neutrales Schema, DDL, Digest des Images, Aufruf- und Laufskript und Hash-Funktion und
      fährt im Aggregat vor den Einheiten, die das DDL lesen. Proben von Abweichung und Übernahme ohne Docker in
      `make stempel-probe`.
- [ ] Schreibtarget: Ein Target außerhalb von `make gates` erzeugt neutrales Schema und DDL neu; Zeilen in
      `harness/README.md` §Sensors (Werkzeug) samt Sensor-Beschreibung.
- [ ] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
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
| `blf/adapters/driven/blf-persistence-postgresql/` (Integrations-Quellsatz mit Fixtures, Unit-Test der Ableitung) | neu | Nr. 8 a) der ADR |
| `tools/repo/` (Generator-Einheit, Schreibtarget), `repo.mk` | neu, update | Nr. 8 b) der ADR; Targets ohne Gate |
| `tools/repo/stempel-probe.sh` | update | Proben der Generator-Einheit ohne Docker |
| `harness/README.md` §Sensors, `harness/sensors/` | update, neu | Zeilen und Beschreibung |
| `stempel/` | update | Stempel der Läufe |

- Die Testtypen der Einheit nennt die Inventur (`slice-383`), Kandidat `RegistryStoreTestTypes` des Quellsatzes
  `durchstich`; der Snapshot liegt im Integrations-Quellsatz, die Durchstich-Kopie bleibt bis `slice-389`.
- Das Image des Generators ist das, das `tools/repo/durchstich-schema.sh` heute ruft; Aufruf und Digest übernimmt die
  Einheit, sie ruft es ohne Netz.
- Mutationsproben: ein Byte im DDL, ein Feld der Testtypen, ein anderer Digest; je eine wird rot.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-384` und `slice-383` liegen in `done/`; kein Slice aus
`wave-011-testabdeckung` an `blf-persistence-postgresql` (`slice-338` bis `slice-340`, `slice-347` bis `slice-350`) und
keiner aus `wave-004-kern` an demselben Modul liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Generator-Einheit und Ableitung passen nicht in einen Lauf;
  dann teilt der Planner die Generator-Einheit ab.
- `in-progress` → `open` (blockiert): Die Ableitung braucht mehr als `blf-model` (etwa den Katalog des Core); dann
  entscheidet der Architect, weil Nr. 8 a) der ADR das ausschließt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Generator-Einheit endet im Aggregat mit Exit 0 und gültigem
Stempel, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das neutrale Schema hängt von mehr ab als den Testtypen (Version des Katalogs, Optionen der Ableitung); der
  byte-gleiche Vergleich wird dann zufällig grün oder rot.
- Der Generator schreibt nicht byte-stabil (Zeitstempel, Reihenfolge); Nr. 8 b) ist dann ohne Normalisierung nicht
  haltbar.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/eingabe-eines-gates-ohne-integritaetspruefung` (offen, 1×) — Digest des Images im Eingang;
`BEO-ALL/gestellter-lauf-meldet-wie-ein-befund` (offen, 1×) — Proben trennen Abweichung und Abbruch; verkörpert und zu
beachten: `BEO-ALL/werkzeug-eines-skripts-ohne-inventar`.

Alle berührten Sub-Areas GF.
