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

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` (`SPEC-542` Anm. 10 Nr. 8: DDL-Fixture, Ableitung,
Generator-Einheit) ·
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

- [x] Fixture und Ableitung: Neutrales Schema und DDL liegen im Integrations-Quellsatz von `blf-persistence-postgresql`;
      ein Unit-Test des Adapters leitet aus den Testtypen der Einheit, als Snapshot gegeben, das neutrale Schema ab und
      vergleicht es byte-gleich mit dem Fixture; er braucht allein `blf-model`, keinen Core und kein Docker, und wird
      rot, wenn ein Byte des Fixtures oder ein Feld der Testtypen abweicht.
- [x] Generator-Einheit: Ein Lauf außerhalb von `make gates` erzeugt ohne Netz mit dem gepinnten Image aus dem neutralen
      Schema das DDL und vergleicht es byte-gleich mit dem Fixture, Exit 1 bei Abweichung; er ist eine gestempelte
      Einheit mit den Eingängen neutrales Schema, DDL, Digest des Images, Aufruf- und Laufskript und Hash-Funktion und
      fährt im Aggregat vor den Einheiten, die das DDL lesen. Proben von Abweichung und Übernahme ohne Docker in
      `make stempel-probe`.
- [x] Schreibtarget: Ein Target außerhalb von `make gates` erzeugt neutrales Schema und DDL neu; Zeilen in
      `harness/README.md` §Sensors (Werkzeug) samt Sensor-Beschreibung.
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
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
| `blf/adapters/driven/blf-persistence-postgresql/` (Fixtures unter `src/integration/fixtures/ddl/`, Build-Datei, Unit-Test der Ableitung) | neu, update | Nr. 8 a) der ADR |
| `tools/repo/stempel.sh`, `tools/repo/integration-test.sh`, `tools/repo/gradle.sh`, `repo.mk` | update | Nr. 8 b) der ADR; Targets ohne Gate |
| `tools/repo/integration-probe.sh` | update | Proben der Generator-Einheit ohne Docker (`make stempel-probe`) |
| `.a-check.yml` | update | Allowlist der Build-Datei der Persistenz |
| `spec/specification.md` (`SPEC-542` Anm. 10 Nr. 8, Historie) | update | mehrere DDL je Projekt, Einheit ohne Quellsatz |
| `harness/README.md` §Sensors, `harness/sensors/` | update, neu | Zeilen und Beschreibung |
| `stempel/` | update | Stempel der Läufe |

- Die Testtypen der Einheit nennt die Inventur (`slice-383`), Kandidat `RegistryStoreTestTypes` des Quellsatzes
  `durchstich`; der Snapshot liegt im Integrations-Quellsatz, die Durchstich-Kopie bleibt bis `slice-389`.
- Das Image des Generators ist das, das `tools/repo/durchstich-schema.sh` heute ruft; Aufruf und Digest übernimmt die
  Einheit, sie ruft es ohne Netz.
- Mutationsproben: ein Byte im DDL, ein Feld der Testtypen, ein anderer Digest; je eine wird rot.

### Plan des Laufs (Implementer, 2026-12-11)

**Umfang** (Festlegung des Koordinators, 2026-12-11, weil `slice-387` darauf aufbaut): zwei DDL in einer gemeinsamen
Mechanik unter `src/integration/fixtures/ddl/` der Persistenz, je mit Ableitung nach Nr. 8 a) und in der
Generator-Einheit nach Nr. 8 b):

- `grundschema/` — `PostgresSchema.derive(emptyList(), …, emptyList())`, das Grundschema des Adapters ohne Typen und
  Module;
- `referenzschema/` — das Schema, das `Referenzschema.registry` (Referenzanwendung) für die Typen von
  `RegistryStoreTestTypes` liefert: Typen und Schema-Ressourcen der sechs Core-Module als Snapshot. Die Typen stehen als
  `SchemaSnapshot` im Testquelltext des Adapters, die sechs Ressourcen als Kopie unter `referenzschema/module/`.

Die Migrations-DDL (`generatePostgresMigration`) sind nicht Gegenstand; sie kommen mit den Systemfällen. Ein weiteres
DDL ist ein weiteres Verzeichnis mit `schema.yaml` und `schema.sql` und ein Eintrag in der Liste der Ableitung, ohne
Umbau von Einheit, Schreibtarget oder Stempel.

**Gebaut** (die Datei-Tabelle oben gilt mit diesen Pfaden):

- Generator-Einheit ohne Quellsatz `integration`: `tools/repo/stempel.sh` (`integration_einheiten`) findet
  `ddl-<Projekt>` an jedem Projekt mit einer versionierten `schema.yaml` unter `src/integration/fixtures/ddl/`, auch
  ohne Hülle; Projektname ist der Name des Verzeichnisses (`settings.gradle.kts`). Ohne Hülle gibt es keine
  Integrationseinheit, und die Zeile „Umgestellte Adapter“ bleibt ohne die Persistenz, bis `slice-387` sie umstellt.
  Eingang der Einheit sind alle Paare `schema.yaml`/`schema.sql` darunter; beim Archiv ist es dasselbe eine Paar.
- `tools/repo/integration-test.sh`: `ddl` erzeugt und vergleicht jedes Paar samt Gegenprobe; `ddl-schreiben` nimmt
  eine Datei (ein Paar, Archiv) oder ein Verzeichnis mit `<name>/schema.yaml` (je ein Paar) und schreibt erst, wenn
  alle erzeugt sind.
- Persistenz: Build-Datei mit `src/integration/fixtures` als Ressourcen von `test` (dasselbe, das `openiam.integration`
  tut; `slice-387` ersetzt die Zeile durch das Plugin) und Task `ddlAbleitung` (JavaExec über den Klassenpfad von
  `test`) für das Schreibtarget; Allowlist der Build-Datei in `.a-check.yml` um genau diese zwei Anweisungen.
  Testquelltext: `DdlFixtureQuellen` (Snapshot, Ableitung je DDL, `main` für den Task), `DdlFixtureTest` (Nr. 8 a)).
- `tools/repo/gradle.sh ddl-ableitung <projekt> <ausgabe>`; `repo.mk`:
  `make integration-test-blf-persistence-postgresql` und `make integration-ddl-schreiben-blf-persistence-postgresql`,
  kein Gate.
- `SPEC-542` Anm. 10 Nr. 8: mehrere Paare je Projekt und die Einheit ohne Quellsatz; Historie.
- Proben in `tools/repo/integration-probe.sh` (aus `make stempel-probe`): Einheit ohne Hülle gefunden, gefahren,
  gestempelt, übernommen; Eingang je Paar; `integration-test.sh ddl` gegen einen Stellvertreter von `docker`: zwei Paare
  gleich Exit 0, Abweichung im zweiten Exit 1, Gegenprobe; `ddl-schreiben` aus einem Verzeichnis.

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): `DdlFixtureTest` ist Unit im
Test-Task des Adapters; kein Fall kommt in den Quellsatz `durchstich`.

**Matrix der Zusagen** (`SPEC-542` Anm. 10):

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Nr. 8 a) je DDL | Ableitung gleich dem Fixture; Kopie mit geändertem Byte ungleich | Nr. 8 a), Nr. 10 | `DdlFixtureTest`; Mutation: Byte im Fixture, Feld im Snapshot, Byte einer Modulkopie |
| Nr. 8 b) je Paar | Erzeugnis gleich `schema.sql`, sonst Exit 1; Gegenprobe greift nicht: Exit 2 | Nr. 8 b), Nr. 10 | Probe mit Stellvertreter; Lauf des Targets; Mutation: Byte im DDL |
| Einheit ohne Hülle | `ddl-blf-persistence-postgresql` in der Liste, Lauf, Stempel, Übernahme; keine Integrationseinheit | Nr. 8 b), Nr. 9 | Proben |
| Eingänge | jedes Paar und der Digest ändern den Hash, eine Modulkopie nicht | Nr. 8 b) | Proben; Mutation: anderer Digest |
| Schreibtarget | beide Dateien je DDL neu, bei Exit 2 unverändert | Nr. 8 | Probe `ddl-schreiben`; Lauf des Targets |

**Benannt statt gebaut:** Kein Lauf hält den Snapshot gegen den Core: Typen und Modulkopien können vom Core abweichen,
ohne dass `make test` rot wird; dann prüft die Integration die Persistenz gegen einen alten Stand, der Durchstich
leitet weiter frisch ab. Die Gleichheit bei Anlage belegt ein einmaliger Vergleich mit der Ableitung des Core
(Belege des Laufs unten).
Kriterien der `LH-*` im Bezug:
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) — die Ableitung zweimal
byte-gleich hält weiter der bestehende Fall nach `SPEC-024`; dieser Slice fügt die Bindung des Fixtures hinzu.

**Durchstiche: an der Closure** (Auftrag). Der Lauf belegt `make test`, die Proben, die Mutationen und `make gates`.

**Entscheidungen des Laufs:**

- Die Build-Datei der Persistenz trägt zwei Anweisungen mehr (Ressourcen von `test`, Task `ddlAbleitung`); die
  Allowlist in `.a-check.yml` nennt genau diese. Unter `make test` läuft ein Test-Task in einem leeren Verzeichnis
  außerhalb des Baums, ein Fixture erreicht ihn deshalb allein über den Klassenpfad.
- `SPEC-542` Anm. 10 Nr. 10: Die Gegenprobe der Generator-Einheit verlangt Ungleichheit der Kopie mit dem Erzeugnis,
  so wie das Laufskript sie seit dem Archiv prüft, nicht Exit 1; der Satz ist nachgezogen.
- Eine Modulkopie geht nicht in den Hash der Generator-Einheit ein; sie ist Eingang der Ableitung in `make test`
  (Verzeichnis des Projekts in der Hülle des Test-Tasks).

**Belege des Laufs:**

- Einmaliger Vergleich mit dem Core (Wegwerf-Profil in `Referenzschema`, nicht committet): `Referenzschema.registry`
  über `TypeRegistry` mit einer Kopie von `RegistryStoreTestTypes` und `PostgresSchema.derive(emptyList(), …)` sind
  byte-gleich mit der Ableitung aus Snapshot und Modulkopien (`cmp`, beide gleich).
- Byte-Stabilität des Generators: `make integration-ddl-schreiben-blf-persistence-postgresql` nach dem ersten Schreiben
  erneut, Fixtures unverändert (`sha256sum` vor und nach); `make integration-ddl-schreiben-blf-archive-postgresql`
  lässt das Archiv unverändert.
- `make gates` auf `b197353dd`: Exit 0; `DdlFixtureTest` 5 Fälle grün je JDK. Stempel in `d204a3132`.
- `make integration-test`: Exit 0, `ddl-blf-archive-postgresql`, `ddl-blf-persistence-postgresql` und
  `integration-blf-archive-postgresql-jdk21` gelaufen `PASS`; `make integration-test-blf-persistence-postgresql`
  danach Exit 0, übernommen.
- `tools/repo/integration-probe.sh`: 207 Fälle, 0 anders.
- Nach Review F-1 bis F-3 (`b72e517a8`): `make gates` Exit 0, `DdlFixtureTest` 6 Fälle grün; Stempel der
  Integration weiter gültig.

**Mutationen** (Wegwerf-Arbeitsbaum, entfernt):

| Mutation | Sensor | Ergebnis |
|---|---|---|
| ein Byte in `referenzschema/schema.sql`, eines in `grundschema/schema.sql` | `integration-test.sh ddl` | je Exit 1 mit Nennung des Paars |
| anderer Digest in `compose-generator.yaml` | Hash von `ddl-blf-persistence-postgresql` | anderer Hash |
| Feld `tag` des Snapshots `UUID` → `TEXT` | `make test` | `DdlFixtureTest` `referenzschema` rot |
| ein Byte in `grundschema/schema.yaml` | `make test` | `DdlFixtureTest` `grundschema` rot |
| Spaltentyp in der Kopie `blf-security.yaml` | `make test` | `DdlFixtureTest` `referenzschema` rot; ein YAML-Kommentar dort bleibt grün, die Ableitung liest Tabellen, nicht Bytes |
| Einheit ohne Hülle nicht gefunden (`stempel.sh`) | `integration-probe.sh` | Exit 2, „keine Einheit ddl-persistenz“ |
| nur das erste Paar verglichen (`integration-test.sh`) | `integration-probe.sh` | „Abweichung im zweiten Paar“ rot |
| nur das erste Paar im Eingang (`stempel.sh`) | `integration-probe.sh` | „Eingang ohne Hülle zwei/…“ rot |
| Allowlist ohne die zwei Anweisungen | `make architecture-check` | Exit 1, zwei `shape-unlisted` |
| Paar `fremd/` ohne Eintrag in `ableitungen` (Review F-1, auf `b72e517a8`) | `make test` | `DdlFixtureTest` „jedes Paar unter ddl hat eine Ableitung …“ rot, allein dieser Fall |

**Für `slice-387`:** Der Snapshot `DdlFixtureQuellen.registryStoreTypes` liegt im Testquelltext; die Fälle der
Integration erreichen ihn, wenn der Quellsatz `integration` die Ausgabe von `test` sieht oder der Snapshot dorthin
zieht. Mit dem Plugin `openiam.integration` entfällt die Anweisung `sourceSets.test { … }` der Build-Datei samt
Allowlist.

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

- **Was hat funktioniert:** Die Mechanik aus
  [slice-384](../done/slice-384-rahmen-der-integrationsstufe-mit-dem-archiv-bauen.md) trug zwei DDL der
  Persistenz ohne Umbau; ein weiteres DDL ist ein Verzeichnis und ein Eintrag.
- **Was ging anders als geplant:** Zwei DDL statt eines (Festlegung des Koordinators, §3); die Generator-Einheit kam
  ohne Quellsatz `integration` aus, `SPEC-542` Anm. 10 Nr. 8 und Nr. 10 sind nachgezogen.
- **Doku-Update:** `SPEC-542` Anm. 10 Nr. 8 und Nr. 10 mit Historie; `harness/README.md` §Sensors und
  [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md).
- **Review:** [Review](../../../reviews/2026-12-11-slice-386-review.md), Merge-blockierend wegen F-1 (MEDIUM),
  behoben; F-2 (LOW) und F-3 (INFO) angenommen. Finding-Klassen: Geschlossene Menge nur in einer Richtung geprüft ·
  Historie unvollständig · Festlegung nur im Plan.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-386-verifikation.md), bestätigt.
- **Belege mit Commit:** Auf `daa3f043c`, dem letzten Merge von `main` in den Zweig, lief `make gates` (Exit 0, 103 s,
  ohne neue Stempel); danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang `make durchstich` (Exit 0, 430 Fälle, 674 s),
  `make durchstich-keycloak` (Exit 0, 13 Fälle, 62 s), `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 53 s) und
  `make integration-test` (Exit 0, 3 Einheiten `PASS`, `ddl-blf-persistence-postgresql` per Stichprobe, 4 s), je ohne
  Fehlschlag. `make stempel-check` danach grün, ohne Einheit ohne gültigen Stempel; kein Stempel geändert. Danach
  ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:**
  - Neutrales Schema hängt von mehr ab als den Testtypen: **entfallen** — die Ableitung aus Snapshot und Modulkopien
    ist byte-gleich mit der des Core (Belege des Laufs, §3); was sie liest, hält `DdlFixtureTest`.
  - Generator nicht byte-stabil: **entfallen** — zweimaliges Schreiben ließ die Fixtures unverändert (`sha256sum`),
    die Stichprobe der Generator-Einheit fand `PASS`.
  - Snapshot gegen den Core (benannt in §3, Restrisiko): **weiter offen** — Träger §6 von
    [slice-387](../in-progress/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
- **Lerneintrag (benannte Spec-Lücke):** Eine Ableitung aus einem Snapshot hält das Fixture gegen den Snapshot, nicht
  den Snapshot gegen seine Quelle. Nr. 8 a) von `SPEC-542` Anm. 10 nennt allein die Testtypen als Snapshot und sagt
  nicht, was ihn an den Core bindet; das entscheidet der Neustart von
  [slice-387](../in-progress/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
- **Beobachtungs-Register:** F-1 als Vorgang zu
  [`BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung`](../observations/BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung/observation.md)
  (2×); keine neue Beobachtung.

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
