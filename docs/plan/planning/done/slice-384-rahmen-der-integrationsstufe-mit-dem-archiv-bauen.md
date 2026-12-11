# Slice slice-384: Rahmen der Integrationsstufe mit dem Archiv bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 bis 3, 4 a), §Übergang Schritt 3) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` (Liste der umgestellten Adapter) · `SPEC-513` Anm. 6 ·
`SPEC-411` (Ablage außerhalb der Datenhaltung) · `SPEC-136`.

**Verantwortlich:** Claude (Zweig `slice-384`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Integrationsstufe nach Nr. 1 b), 2 und 3 von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
steht und ist am Archiv erprobt: Quellsatz-Konvention in `build-logic`, Einheitenart in Stempel und
`make stempel-check`, Target je Einheit und Aggregat mit Stichprobe, Vergleich der Vertragsfälle und die Fitness
Functions der ADR; `blf-archive-postgresql` ist als erster Adapter umgestellt und in der Liste der Spezifikation
eingetragen, und die Träger der Closure-Pflicht folgen der Regel je Adapter.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein zweiter Adapter — die Persistenz tragen `slice-386` und `slice-387`, Keycloak `slice-388`; der Rahmen wird am
  Adapter mit dem kleinsten Bestand erprobt.
- Kein DDL-Fixture und keine Generator-Einheit nach Nr. 8 — `slice-386`. Installiert die Einheit des Archivs ein
  Generator-DDL, ist das eine Plan-Änderung und geht vor den Code.
- Keine Unit-Fälle des Archivs gegen Fakes — `slice-341` (`wave-011-testabdeckung`); die Integration ersetzt sie nicht
  und hebt keine Untergrenze.
- Keine Integration in `make gates` — Nr. 3 und Nr. 5 der ADR: ohne Docker und ohne Netz; dort laufen nur Übersetzen,
  die Proben ohne Docker und `make stempel-check`.
- Keine E2E-Targets und kein Nachzug von `.claude/commands/close-welle.md` — `slice-389`, mit der vollständigen
  Umstellung.
- Keine JDK-Spreizung der Integration und kein Release-Lauf — Nr. 1 b) und Nr. 4 d) der ADR; das Release-Gate entsteht
  in `wave-008-release`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Stufengrenzen: Die Konvention des Integrations-Quellsatzes in `build-logic` endet die Konfiguration mit Fehler,
      wenn der aufgelöste Klassenpfad `:referenzanwendung`, ein Projekt unter `blf/core/` oder `iam/application/` oder
      ein zweites Adapter- oder Connector-Projekt enthält; a-check `shapes` führt die Projektkanten des Archivs als
      Allowlist; die Test-Tasks von `make test` starten ohne `docker` im `PATH` und mit `DOCKER_HOST` auf einen Socket,
      den es nicht gibt. Je Regel wird eine gestellte Verletzung rot (`make stempel-probe` bzw.
      `make architecture-fixtures`).
- [x] Einheit und Aggregat: Der Stempel der Integrationseinheit trägt die Eingänge nach Nr. 2 a) bis e) unter
      `stempel/`; `make stempel-check` nimmt ihn an, nennt einen ungültigen, ohne rot zu sein, und weist einen Stempel
      eines E2E- oder Durchstich-Laufs ab; Target je Einheit und ein Aggregat mit Stichprobe nach Nr. 3 (Löschen des
      Stempels und Exit 1 bei Nicht-`PASS`) und mit dem Vergleich der Vertragsfälle gegen den Bericht von
      `make contract-test` (abweichende Menge Exit 1). Jeder Zweig hat eine Probe ohne Docker in `make stempel-probe`.
- [x] Archiv umgestellt: `blf-archive-postgresql` hat seinen Integrations-Quellsatz mit den Fällen, die `slice-383` ihm
      als Integration zuordnet, und einen gültigen Stempel; diese Fälle sind aus dem Quellsatz `durchstich` entfernt und
      behalten ihre Zusicherungen; der Adapter steht in der Liste der Spezifikation;
      `.claude/commands/implement-slice.md` und `.claude/agents/verifier.md` führen die Regel je Adapter nach §Übergang;
      `harness/README.md` §Sensors hat die Zeilen der neuen Targets samt Sensor-Beschreibung (`AGENTS.md` §4).
- [x] Befund R-3 aus `docs/reviews/2026-12-11-slice-382-review-r3.md`: Die Formprüfung der Compose-Datei weist `volumes`
      mit `type: image`, Fluss-Schreibweise und `${…}` in einer Quelle ab; den Nachzug von `SPEC-542` Anm. 10 Nr. 3
      schreibt der Architect vor dem Start.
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
| `build-logic/src/main/kotlin/` | neu, update | Konvention des Integrations-Quellsatzes mit Wächter des Klassenpfads (Nr. 1 b)); Eingänge des Stempels (Nr. 2 b)) |
| `tools/repo/gradle.sh` | update | Test-Tasks von `make test` ohne Docker (Nr. 1 a)) |
| `tools/repo/stempel.sh`, `tools/repo/integration-test.sh`, `tools/repo/integration/compose-generator.yaml` | update, neu | Einheitenart Integration und Generator, Formprüfung, `make stempel-check`, Aggregat, Stichprobe, Vergleich der Vertragsfälle |
| `tools/repo/integration-probe.sh` (aus `make stempel-probe`, nie übernommen) | neu | Proben der neuen Zweige ohne Docker, `gradle.sh test` gegen einen Stellvertreter von `gradlew`, Klassenpfad an einem gestellten Build |
| `repo.mk` | update | Target je Einheit und Aggregat, kein Gate |
| Konfiguration von a-check (`shapes`) und ihre Beispiele | update | Allowlist der Projektkanten des Adapters mit Integrations-Quellsatz |
| `blf/adapters/driven/blf-archive-postgresql/` (Build-Datei, Integrations-Quellsatz, Compose-Datei der Einheit) | update, neu | erster umgestellter Adapter |
| `referenzanwendung/src/durchstich/` (Archiv-Fälle) | update, entfernt | Fälle ziehen in die Integration; nichts doppelt |
| `spec/specification.md` (Liste der umgestellten Adapter, `ARCH-NEG-31`, Historie) | update | Eintrag des Archivs; Negativbeispiel der Allowlist |
| `docs/developer/bauen-und-testen.md` | update | Zeilen der neuen Targets |
| `.claude/commands/implement-slice.md`, `.claude/agents/verifier.md` | update | Closure-Pflicht je Adapter nach §Übergang der ADR |
| `harness/README.md` §Sensors, `harness/sensors/` | update, neu | Zeilen und Sensor-Beschreibung der neuen Targets |
| `stempel/` | update | Stempel, die die Läufe schreiben (`AGENTS.md` §3.8) |

- Bestand vor dem Wächter der Unit-Stufe (Regel aus `plan-welle.md` Schritt 6): Zählung am Stand `5ca89f22a` über alle
  Quellsätze `src/test/`: kein Treffer für `docker`, `DOCKER_HOST` oder Testcontainers; vier Dateien starten einen
  Prozess (`TestZertifikate` der Referenzanwendung, `TestTls`, `KeycloakTargetTest` und `KeycloakTargetRevocationTest`
  des Keycloak-Connectors). Der Lauf bestätigt am Start mit `make test` unter dem Wächter, dass keine Einheit rot wird;
  wird eine rot, entscheidet der Mensch vor dem Code über Umbau im Slice, Ausnahme mit Folge-Slice oder Carveout (§4).
- Der Rahmen entsteht zusammen mit seinem ersten Adapter, nicht davor: Jede Regel sieht beim Bau echten Bestand, nicht
  nur ihre Beispiele.
- Vertragsfälle des Archivs liegen im Testkit (`ArchiveContracts` in `blf-testing`); der Vergleich der Mengen läuft
  gegen den Fake-Lauf im Bericht von `make contract-test`.
- Ein PostgreSQL je Einheit und Lauf aus der Compose-Datei der Einheit, Image per Digest
  ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)).
- Mutationsproben je Wächter: Klassenpfad mit `:blf-engine`, Kante außerhalb der Allowlist, Unit-Test mit Docker-Aufruf,
  Stempel mit fehlendem Eingang, Vertragsfall im Fake-Lauf ohne Gegenstück in der Integration; je eine wird rot, Tabelle
  hier im Lauf.

### Plan des Laufs (Implementer, 2026-12-11)

**Start-Bedingung.** Zählung auf `8eb651445` bestätigt: kein Treffer für `docker`, `DOCKER_HOST` oder Testcontainers in
einem `src/test/`; die vier Dateien mit Prozessstart rufen `keytool` bzw. `java` über den absoluten Pfad `java.home`.
Der Lauf von `make test` unter dem Wächter folgt als erster Code-Schritt; wird eine Einheit rot, geht der Slice nach §4
zurück, bevor weiterer Code entsteht (Entscheidung des Menschen, 2026-12-11).

**Antwort des Architect zu R-3 und zum Bestand des Archivs** (geschrieben vom Implementer im Auftrag des Menschen, ohne
eigenen Durchgang; Commit `c76c0ab87`): Nr. 3 von `SPEC-542` Anm. 10 weist Fluss-Schreibweise, Anker, Aliase, Tags und
jede Interpolation (`$` außer `$$`) ab, unter `volumes` eines Dienstes in langer Form `type: image`; `mem_limit` und
`cpus` sind als skalare Werte erlaubt, weil die Testumgebung des Archivs ihren Speicher begrenzt; Material, das ein Lauf
erzeugt, kommt über `docker compose cp` nach `up --no-start` in den Container und ist kein Eingang, statisches Material
liegt eingecheckt unter `src/integration/`. Die Proben in Nr. 10 nennen die drei Formen aus R-3.

**Nr. 8 für das Archiv in diesem Slice** (Entscheidung des Menschen, 2026-12-11): Die Einheit des Archivs installiert
ein DDL des Schema-Generators. Neutrales Schema und DDL liegen als Fixture unter `src/integration/fixtures/ddl/` des
Adapters; Nr. 8 a) ist für das Archiv der Vergleich des Fixtures mit der ausgelieferten Ressource
`PostgresArchive.schema()`, weil das Archiv sein neutrales Schema nicht aus Typen ableitet; Nr. 8 b) ist die Einheit
`ddl-blf-archive-postgresql`. `slice-386` wendet die Mechanik auf die Persistenz an. Die DoD trägt damit fünf
Liefer-Punkte statt höchstens drei; bewusst so entschieden, damit der Rahmen mit seinem ersten Nutzer entsteht.

**Stufe je Fall** (Nr. 1 der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)): Die sechs Fälle von
`ArchiveDurchstichTest` sind Integration des Archivs (`slice-383` §3) und ziehen in den Quellsatz `integration` des
Adapters; der Vergleich des Fixtures nach Nr. 8 a) ist Unit im Test-Task des Adapters. Kein neuer Fall kommt in den
Quellsatz `durchstich`; `ArchivePostgresFixture` bleibt dort, weil zehn Klassen anderer Stufen sie als Startbedingung
nutzen (`slice-383` §3, Kante 5).

**Bau** (die Datei-Tabelle oben gilt mit diesen Pfaden):

- Unit-Wächter: `tools/repo/gradle.sh test` startet Gradle mit `PATH` auf ein Verzeichnis im Laufverzeichnis, das jede
  ausführbare Datei des `PATH` außer `docker*` verlinkt, und `DOCKER_HOST` auf einen Socket dort, den es nicht gibt.
- Plugin `openiam.integration` in `build-logic`: Quellsatz `integration` (Kotlin, Ressourcen, `src/integration/fixtures`
  auch für `test`), Task `integrationTest` auf dem Übersetzungsziel, `jvmMatrixTest` übersetzt den Quellsatz. Nach der
  Auswertung aller Projekte löst es `integrationCompileClasspath` und `integrationRuntimeClasspath` auf und endet mit
  Fehler, der jedes Projekt und jede verbotene Kante nennt. Unter `make test` schreibt es die Hülle der Einheit ins
  Laufverzeichnis; `stempel.sh abschluss` legt sie unter `build/stempel/integration/` ab.
- `tools/repo/stempel.sh`: Formprüfung der Compose-Datei, Hash der Integrations- und der Generator-Einheit, Unterbefehl
  `integration` (Vorbedingungen, Plan, Stichprobe, Stempel, Löschen) und die Erweiterung von `check`; ein neues
  Laufskript unter `tools/repo/` fährt eine Einheit (Compose-Projekt je Lauf, Gradle, Vergleich der Vertragsfälle, bei
  der Generator-Einheit Erzeugen und Vergleichen samt Gegenprobe).
- `repo.mk`: `make integration-test`, `make integration-test-blf-archive-postgresql`, `make
  integration-ddl-schreiben-blf-archive-postgresql`; keines in `make gates`.
- a-check: Zeile des Archivs unter `shapes` mit den Kanten des Quellsatzes, `**/src/integration/**` ausgenommen wie
  `**/src/test/**`, Beispiel mit einer Kante außerhalb der Allowlist.
- Archiv: Build-Datei, `src/integration/compose.yaml` mit zwei Diensten (Ablage mit TLS, eine zweite Datenbank als
  fremde Datenhaltung für den TLS-Fall), `src/integration/pg_hba.conf`, die Fälle samt Aufbau ohne `:referenzanwendung`
  (eigener `SecretProvider` statt `DateiSecretProvider`), Unit-Test nach Nr. 8 a).

**Matrix der Zusagen** — je Zelle Erwartung, Spec-Stelle (`SPEC-542` Anm. 10) und Probe bzw. Mutation:

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Docker im Test-Task | ein Aufruf von `docker` scheitert, `DOCKER_HOST` zeigt ins Leere | Nr. 1 a) | Probe in `make stempel-probe`; Mutation: Unit-Test mit Aufruf von `docker` in `make test` rot |
| Klassenpfad `integration` | `:referenzanwendung`, Core direkt, Core über die Kante eines anderen Projekts, zweiter Adapter: Konfiguration mit Fehler; erlaubte Kanten: grün | Nr. 2 | gestellte Builds in `make stempel-probe` |
| Allowlist der Kanten | Kante außerhalb in einer Konfiguration des Quellsatzes ist Befund | Nr. 2 | Beispiel in `make architecture-fixtures` |
| Vergleich der Vertragsfälle | gleich `PASS`; ein Fall fehlt, ein Fall zu viel `FAIL` | Nr. 2 | Probe; Mutation: Fall aus dem Lauf des Archivs entfernt |
| Vorbedingungen | ohne Hülle, ohne Bericht, fremde Kennung in `STICHPROBE_INTEGRATION`: Exit 2 vor Docker; `STICHPROBE` mit Kennung nach Nr. 2 in `make test`: Exit 2 | Nr. 4 | Proben |
| Eingänge | je Form nach Nr. 3 c) ändert ein Byte der eingebrachten Datei den Hash | Nr. 3 c) | Probe je Form |
| Form | `build`, `extends`, `include`, fremder Dienst-Schlüssel, `driver_opts`, `type: image`, Fluss-Schreibweise, `${…}`: Exit 2 vor Docker | Nr. 3 | Probe je Form |
| Stichprobe | nicht `PASS` löscht den Stempel, Exit 1 | Nr. 4 | Probe mit gestelltem Lauf |
| `make stempel-check` | ungültiger Integrationsstempel genannt, Exit 0; rot für `durchstich`, `e2e-embedded`, Form verletzt, Zeile ohne Quellsatz, Quellsatz ohne Zeile | Nr. 5, Nr. 9 | Proben |
| Nr. 8 a) | Fixture gleich der Ressource; geändertes Byte ungleich | Nr. 8 a) | Unit-Test mit Gegenprobe |
| Nr. 8 b) | DDL des Images gleich dem Fixture; Kopie mit geändertem Byte Exit 1, sonst Exit 2 | Nr. 8 b) | Lauf des Aggregats |

**Ports der Einheit:** Der Vergleich der Vertragsfälle sieht allein die Ports im Bericht der Einheit; ein ganz
fehlender Port bliebe unbemerkt. Jede Einheit führt deshalb `src/integration/ports` (je Zeile eine `portId`, Eingang
über die Hülle), und der Bericht muss genau diese Ports nennen; Präzisierung von Nr. 2, keine neue Zusage.

**Durchstiche: an der Closure** (Entscheidung des Menschen, 2026-12-11): Die drei Durchstich-Targets laufen einmal
auf dem Stand, der gemergt wird; der Lauf belegt `make test`, die Integrationseinheit des Archivs, Mutationen und
`make gates`.

**Benannt statt gebaut:** keine Proben mit echtem Docker in `make gates`; die Stichprobe der Integration wählt unter den
Einheiten mit passendem Stempel nach dem Hash des Arbeitsbaums, ihr Treffer ist bei zwei Einheiten Zufall des Stands.
Kriterien der `LH-*` im Bezug:
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) Negative „ein
fehlender, nicht ausgeführter Contract-Test“ hält der Vergleich der Vertragsfälle (Probe oben); im Release ohne Stempel
ist `wave-008-release`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-382` und `slice-383` liegen in `done/`; die Zählung aus §3 ist am Start
bestätigt oder die Entscheidung des Menschen über roten Bestand liegt vor; `slice-341` aus `wave-011-testabdeckung`
liegt nicht in `in-progress/`, und keiner aus `wave-004-kern`, der `blf-archive-postgresql` ändert (`slice-315`,
`slice-316`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt passt nicht in den Lauf; dann teilt der
  Planner die Stufengrenzen (erster Punkt) in einen eigenen Slice vor diesem und lässt Einheit, Aggregat und Archiv
  zusammen.
- `in-progress` → `open` (blockiert): Ein Wächter wird am Bestand rot, und der Mensch hat nicht entschieden; oder ein
  Fall des Archivs braucht den Core im Klassenpfad. Dann geht der Slice zurück, bis die Entscheidung bzw. die Zuordnung
  in `slice-383` steht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, das Aggregat endet mit Exit 0 und schreibt einen gültigen Stempel
des Archivs, die Spezifikation führt das Archiv als umgestellt, und die Closure-Notiz verankert Review und Verifikation.
Ab dieser Closure gilt die Regel je Adapter für Core-Slices (ADR §Übergang).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Core-Slice fährt ab dieser Closure keine Durchstiche mehr, solange Core-Logik dort noch allein geprüft ist (ADR
  §Konsequenzen, Entscheidung des Menschen); bis `slice-385` sie nach `make test` zieht, fällt ein solcher Bruch erst am
  nächsten Slice mit Durchstich-Pflicht oder an der Welle-Closure auf.
- Der Eingang des Stempels ist unvollständig (eine Datei der Compose-Datei, ein Fixture), und die Stichprobe findet eine
  Einheit nicht `PASS`, deren Stempel passte — Trigger der ADR.
- Die Konvention kollidiert mit den Stempeln der Test-Tasks nach `SPEC-513`, weil der Integrations-Quellsatz im selben
  Projekt liegt und dessen Eingang ändert.
- Die Träger in `.claude/` sagen mehr oder weniger als §Übergang; Core-Slices verlassen sich auf eine Regel, die die
  Spezifikation nicht trägt.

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

- **Was hat funktioniert:** Der Rahmen stand am Archiv in einem Lauf; die sechs Fälle aus `ArchiveDurchstichTest`
  laufen als Integrationseinheit mit Generator-Einheit, beide mit gültigem Stempel, und der Durchstich verlor genau
  diese sechs.
- **Was ging anders als geplant:** Das DDL-Fixture nach Nr. 8 kam per Entscheidung des Menschen in den Slice (Plan des
  Laufs, vor dem Code); die DoD trägt fünf Liefer-Punkte statt drei (Verifikation LOW-1). Beim Merge von `main` lagen
  die Träger in `.claude/` im Konflikt: `main` legte die Durchstiche allein an die Closure. Aufgelöst mit der Regel von
  `main` und der Ausnahme je Adapter dieses Slice; die Ausnahme fehlte im Träger der Closure,
  `.claude/agents/planner.md`, und ist dort nachgezogen.
- **Doku-Update:** `SPEC-542` Anm. 10 Nr. 2, 3, 8 a), 9 und 10, `SPEC-082` mit Zeilen in der Historie;
  `docs/developer/bauen-und-testen.md`; `harness/README.md` §Sensors und
  [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md).
- **Review:** [Review](../../../reviews/2026-12-11-slice-384-review.md), Merge-blockierend wegen F-1 bis F-4, alle
  behoben (F-2 entfiel mit F-1). Finding-Klassen: Einheit ohne Eintrag in der geschlossenen Liste · Eingang eines
  Stempels unvollständig · Tragende Stelle ohne Fall · Move und Inhalt im selben Commit · Träger enger als die
  Spezifikation · Wächter-Rand ohne benannte Grenze.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-384-verifikation.md), bestätigt; F-1 bis F-4
  erledigt.
- **Belege mit Commit:** Auf `6318f1f69`, nach dem letzten Merge von `main` in den Zweig (`3c4a080ce`), lief
  `make gates` (Exit 0, 704 s); danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang `make durchstich` (Exit 0, 430 Fälle, 677 s),
  `make durchstich-keycloak` (Exit 0, 13 Fälle, 64 s), `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 55 s) und
  `make integration-test` (Exit 0, 2 Einheiten `PASS`: Integration des Archivs mit 6 Fällen gelaufen, Generator-Einheit
  per Stichprobe, 40 s), je ohne Fehlschlag. `make stempel-check` danach grün, ohne Einheit ohne gültigen Stempel;
  Stempel in `20a0faa10`. Danach ändern die Commits des Zweigs allein `docs/` und `.claude/`.
- **Risiken aus §6:**
  - Core-Slices ohne Durchstiche bis `slice-385`: **weiter offen** — Träger `slice-385`.
  - Eingang des Stempels unvollständig: **entfallen** — die Stichprobe fand die Generator-Einheit `PASS`; der Fall
    bleibt Re-Evaluierungs-Trigger der ADR.
  - Kollision mit den Stempeln der Test-Tasks: **entfallen** — `make gates` grün, die Stempel von
    `test-blf-archive-postgresql` gültig.
  - Träger in `.claude/` weichen von §Übergang ab: **eingetreten** — nach dem Merge fehlte die Ausnahme im Träger der
    Closure; nachgezogen in `.claude/agents/planner.md`.
- **Lerneintrag (geschärfte Regel):** Wandert eine Pflicht in den Träger einer anderen Rolle, wandern ihre Ausnahmen
  mit. Hier verlegte `main` die Durchstiche an die Closure, die Ausnahme je Adapter blieb bei Implementer und Verifier.
  Die Regel liegt in `liegt in .claude/agents/planner.md` · seit slice-384.
- **Beobachtungs-Register:** neue Beobachtung
  [`BEO-ALL/ausnahme-bleibt-beim-alten-traeger`](../observations/BEO-ALL/ausnahme-bleibt-beim-alten-traeger/observation.md)
  (1×).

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
`BEO-ALL/waechter-vor-dem-bestand` (offen, 2×) — der Rahmen entsteht mit dem Archiv, nicht davor;
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Zählung in §3 und die Start-Bedingung;
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — je Wächter eine Mutationsprobe, die rot wird;
`BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung` (offen, 2×) — der Klassenpfad-Wächter bricht die Konfiguration, er
meldet nicht nur; `BEO-ALL/eingabe-eines-gates-ohne-integritaetspruefung` (offen, 1×) — der Bericht von
`make contract-test` ist Eingang des Vergleichs; verkörpert und zu beachten: `BEO-ALL/target-zeile-hinter-dem-inhalt`,
`BEO-ALL/folgepflicht-einer-adr-ohne-traeger`.

Alle berührten Sub-Areas GF.
