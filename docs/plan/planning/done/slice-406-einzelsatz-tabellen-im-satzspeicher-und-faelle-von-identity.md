# Slice slice-406: Einzelsatz-Tabellen im Satzspeicher und Fälle von Identity

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
(Nr. 2 a), Nr. 3, Nr. 4, Re-Evaluierungs-Trigger) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 9 (Probetabellen) · `SPEC-446` Nr. 2 · `SPEC-542` Anm. 10.

**Verantwortlich:** Claude (Zweig `slice-406`).

**Autor:** Claude (Implementer von `slice-394`, Folge-Slice nach §4 dort). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das gebundene Double des `RecordStore` lädt die Schemaressource von `open-iam-identity`. Heute weist
`RecordDeclarations` sie beim Laden ab: `iam_org_revision`, `iam_principal_state`, `iam_tenant_time_zone` und
`iam_source_revision` führen `primary_key: [tenant_id]`, einen Schlüssel ohne fachliche Spalte, für den keine
Probetabelle läuft. Danach ziehen die beiden Fälle von `PrincipalIdentityDurchstichTest`, die allein Logik von
`open-iam-identity` prüfen, in dessen Test-Task.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle, die neben `open-iam-identity` die Engine, die Komposition oder `open-iam-access` binden — nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit des Moduls; sie trägt
  [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) bzw.
  [slice-389](../open/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md).
- Keine weitere Form des Doubles — allein der Schlüssel aus `tenant_id`; jede weitere abgewiesene Form ist ein eigener
  Befund nach dem Re-Evaluierungs-Trigger der ADR.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Satzspeicher: Eine Probetabelle mit `primary_key: [tenant_id]` läuft in den Fällen des `RecordStore` gegen das
      Double (`make test`) und gegen den Persistenzadapter (`make integration-test-blf-persistence-postgresql`); eine
      eingespielte Verletzung (`Defect`) färbt einen Fall rot; `RecordDeclarations.load()` lädt die Schemaressource von
      `open-iam-identity`. Beleg: `blf_probe_single` in `PERS-CT-10`, zwei neue Defekte und fünf vorhandene mit
      `PERS-CT-10` in der Sollmenge, `ContractViolationTest` grün (Verifikation V-M0, V-M4); Integration gelaufen PASS
      an der Closure; Ladefall in `PrincipalReadsTest`, Mutation `M1` rot.
- [x] `open-iam-identity` führt die Kante `testImplementation(testFixtures(project(":blf-testing")))`; die Fälle aus
      §3 laufen in seinem Test-Task gegen die gebundenen Doubles und sind aus dem Quellsatz `durchstich` entfernt, mit
      Tabelle `### Fall → Ziel` und je Fall einer Mutation, die im Unit-Fall rot beobachtet ist. Beleg: Umzugsbilanz
      PASS mit zwei bilanzpflichtigen Fällen; Ruhensfall rot unter V-M1 und V-M2, Zonenfall unter V-M3 (Verifikation).
- [x] `make gates` grün; die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang. Beleg: §7, Belege mit Commit.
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
| `blf/testing/blf-testing/src/testFixtures/`, `src/main/` (Probe-Deklaration, Fälle) | update | Form „Schlüssel allein aus `tenant_id`“ mit Probetabelle und Verletzung |
| Integration von `blf-persistence-postgresql` | update | Probetabelle im DDL der Integration |
| `iam/application/open-iam-identity/build.gradle.kts`, `src/test/` | update, neu | Testkante und Unit-Fälle |
| `referenzanwendung/src/durchstich/` | update | verlagerte Fälle verlassen den Quellsatz |
| `stempel/` | update | Stempel der Test-Tasks |

Nachgezogen nach der Prüfung des Architects (§4), was die Form „Schlüssel allein aus `tenant_id`“ verlangt:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RecordDeclarations.kt` (Test-Fixtures von `blf-testing`) | update | Lässt in einer mandantengebundenen Tabelle `primary_key: [tenant_id]` zu, `key` ist dann leer; eine Installationstabelle ohne Schlüsselspalte und ein Fremdschlüssel auf eine solche Tabelle bleiben abgewiesen |
| `MemoryRecordStore.kt` | update | `get`, `update` und `delete` mit leerem Schlüssel; `find` und `count` über den Primärschlüssel liefern höchstens einen Satz je Mandant |
| `record-probe.yaml`, `RecordStoreProbes.kt` (Hauptquellen von `blf-testing`) | update | Probetabelle mit `primary_key: [tenant_id]` in `PERS-CT-10`: zweiter Satz desselben Mandanten verletzt den Schlüssel, `get` mit leerem Schlüssel, `find` und `count` höchstens eins, B unberührt, `eraseTenant` von A |
| `Defect.kt`, `ContractViolationTest` | update | Je eine Verletzung der Form mit Sollmenge, etwa ein zweiter Satz desselben Mandanten angenommen oder der Satz eines anderen Mandanten gelesen |
| `RecordProbeTest` | update | Die Form verlässt die Liste der abgewiesenen; die beiden Grenzen oben bleiben dort |
| `src/integration/fixtures/ddl/satztabellen/` von `blf-persistence-postgresql` | update | Probetabelle in Deklaration, `schema.yaml` und `schema.sql`, geschrieben mit `make integration-ddl-schreiben-blf-persistence-postgresql`; der Adapter bedient die Form schon (Tabellen von `open-iam-identity` im Durchstich) |
| `spec/specification.md` | update | `SPEC-441` Nr. 9: Formliste der Probetabellen um den Schlüssel allein aus der Mandantenspalte |
| `RecordIdentityDirectoryTest` in `open-iam-identity` | update | Die eigenen Fakes von `RecordStore` und `RelationStore` und die Uhr als Lambda weichen den gebundenen Doubles (`BEO-ALL/fake-eines-ports-ohne-vertragslauf`); die Fälle laufen in Transaktionen von `MemoryUnitOfWork` |

Nachgezogen vom Implementer vor dem Code (Lesen von `PostgresRecordStore.find` gegen die Probe):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresStores.kt` (Hauptquellen von `blf-persistence-postgresql`) | update | `find` ohne Index auf einer Tabelle mit Schlüssel allein aus `tenant_id` hat keine Spalte der Ordnung und schreibt heute `ORDER BY` ohne Ausdruck, ein SQL-Fehler. Ohne Spalte entfällt `ORDER BY`; höchstens ein Satz je Mandant. `get` und `update` mit leerem Schlüssel bedient der Adapter schon. Der Integrationslauf der Probe wird vor der Korrektur rot beobachtet |
| `Defect.kt` | update | `RECORD_SINGLE_SECOND_ACCEPTED` (ein zweiter Satz desselben Mandanten ersetzt den ersten ohne `RecordViolation`) und `RECORD_SINGLE_READS_OTHER_TENANT` (`get` mit leerem Schlüssel liefert ohne eigenen Satz den eines anderen Mandanten), Sollmenge je `PERS-CT-10`. Ein vorhandener Defekt, den die Probe zusätzlich erreicht, bekommt `PERS-CT-10` in seine Sollmenge |
| `RecordProbeTest` | update | Abgewiesen bleiben die Installationstabelle mit leerem Primärschlüssel und der Fremdschlüssel auf eine Einzelsatz-Tabelle; die Gegenprobe lädt eine Einzelsatz-Tabelle |
| `PrincipalReadsTest` (neu, `open-iam-identity`) | neu | Die zwei Fälle aus `### Fall → Ziel`; dazu ein Fall, dass `RecordDeclarations.load()` im Test-Task die vier Einzelsatz-Tabellen der Schemaressource lädt |

Nachgezogen vom Implementer im Lauf und nach dem Review (in `RecordDormancy.isDormant` blieben gegen den verlagerten
Fall grün: der Vergleich des Principal-Schlüssels und die Prüfung, dass jeder Schlüssel der Einträge lesbar ist; der
Durchstich prüfte beides nicht):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PrincipalReadsTest` | neu | Der Ruhensfall prüft zusätzlich: `role-a` ist für einen anderen Principal nicht ruhend; die Stellung `role-c` mit einem passenden Eintrag unter `active` (vordere `entry_id`) und einem unter dem nicht lesbaren Schlüssel `retired` ergibt `PRINCIPAL_KEY_UNAVAILABLE`, nicht `true` |
| `RecordStoreQueries.kt` | update | KDoc der Abfragefälle nennt den Schlüssel allein aus `tenant_id` |
| `harness/sensors/durchstich.md` | update | Ruhenssicht und Mandantenzeitzone verlassen die Beschreibung der Principal-Probe und stehen bei `PrincipalReadsTest` |
| `docs/user/eigenen-adapter-schreiben.md` | update | Formliste der Probetabellen und leerer `key` bei Schlüssel allein aus `tenant_id` |
| `ContractViolationTest` | update | Fünf vorhandene Defekte erreichen die Probe und führen `PERS-CT-10` in der Sollmenge: `STALE_VERSION_ACCEPTED`, `IGNORES_TENANT_READ`, `DELETE_NOTHING`, `RECORD_PK_NOT_ENFORCED`, `RECORD_INSERT_IF_ABSENT_OVERWRITES` |

**Stufen** nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1: Die beiden Fälle aus
`### Fall → Ziel` sind Unit `open-iam-identity`. Die Probe ist ein Vertragsfall von `RecordStore`: Unit gegen das Double
in `make test`, Integration gegen PostgreSQL in `make integration-test-blf-persistence-postgresql`.

**Matrix der Probe** (Tabelle `blf_probe_single`, Spalten `revision biginteger required` und `note text`, Schlüssel
`[tenant_id]`; `SPEC-446` Nr. 3 a), b), e), g), i), `SPEC-441` Nr. 9 `PERS-CT-10`; Sperren nach Nr. 3 d) nicht
geprobt, siehe §6):

| Stand | Aufruf in A | Erwartung |
|---|---|---|
| A und B mit je einem Satz | `get` mit leerem Schlüssel; `find` ohne Index, `limit` 10; `count` | der Satz von A; genau dieser eine Satz, ohne `next`; 1 |
| A mit Satz | `insert` eines zweiten Satzes; `insertIfAbsent` | `RecordViolation` mit `primary_key`, ohne Wirkung; `false`, der Satz bleibt |
| A mit Satz | `update` mit veraltetem `expected`; mit passendem | `false` ohne Wirkung; `true`, der neue Wert |
| A und B mit Satz | `delete` mit passendem `expected`, danach `get`, `find`, `count` | `true`; `null`, leer, 0 — nicht der Satz von B |
| A ohne Satz | `insertIfAbsent` | `true` |
| A und B mit Satz | `eraseTenant` von A bis 0 | `get` in A `null`, B unverändert |

**Boundary und Negative der `LH-*` im Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Negative („verletzt die
vereinbarte Fehler- oder Idempotenzsemantik … blockiert das Gate“): die beiden Defekte färben `PERS-CT-10` rot;
Boundary „eigener Adapter … schlagen bei einer Verletzung fehl“: dieselben Fälle laufen gegen PostgreSQL.
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) führt kein Boundary- oder
Negative-Kriterium.

Gelesen wurden: `SPEC-441` Nr. 9 mit der Tabelle der Fälle, `SPEC-446` Nr. 2 und Nr. 3 a) bis j), `SPEC-470` Nr. 3,
`SPEC-542` Anm. 10.

### Fall → Ziel

Übernommen aus `slice-394`. Ein Entwurf beider Fälle lag im Lauf von `slice-394` vor und scheiterte allein am Laden der
Schemaressource. Die Rest-Zellen nennen in Klammern, was der genannte Fall vom alten hält.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PrincipalIdentityDurchstichTest` „Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge“ | `PrincipalReadsTest` „Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge“ | `PrincipalIdentityDurchstichTest` „gewöhnliche Relation wartet auf Revision und legt den Ruheeintrag im Commit ab“ (`restricted` über die Komposition auf PostgreSQL) · `AccessReadDurchstichTest` „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ (`isDormant` über die Komposition auf PostgreSQL) · `PrincipalIdentityDurchstichTest` „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ (Principal-Auflösung über die Komposition) · `PrincipalIdentityDurchstichTest` „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ (Objektlesepfad der Komposition ohne Schlüssel des Mandanten, PRINCIPAL_KEY_UNAVAILABLE) · `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource“ (PostgreSQL mit leerem Schlüssel) |
| `PrincipalIdentityDurchstichTest` „Objektlesepfad verlangt die erfasste Mandantenzeitzone“ | `PrincipalReadsTest` „Principal-Auflösung verlangt die erfasste Mandantenzeitzone“ | `PrincipalIdentityDurchstichTest` „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ (der Objektlesepfad gibt eine Abweisung außer IDENTITY_CONTEXT_MISMATCH und ACCESS_DENIED unverändert und ohne Audit weiter) · `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource“ (PostgreSQL liefert ohne Satz null) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-394` liegt in `done/`, und der Architect hat den Re-Evaluierungs-Trigger von
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
(„Ein drittes Mal weist das Double eine Form ab, die ein Modul deklariert“) für diese Form geprüft.

**Ergebnis der Prüfung (Architect, 2026-12-12): Trigger nicht erreicht, keine Folge-ADR.** Das Double lud alle acht
Schemaressourcen `META-INF/open-iam/schema/*.yaml` des Repos und die Probe-Deklaration einzeln (`RecordDeclarations.of`,
Stand `435960fd1`). Es weist zwei Dateien ab, mit drei Formen:

1. `durchstich-record-values.yaml` im Quellsatz `durchstich` der Referenzanwendung, Index über `json` ohne
   `type: equality` (`blf_record_values`): gültig nach `SPEC-470` Nr. 6, abgewiesen nach der Closure von
   [slice-404](../done/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md). **Erste Abweisung**, gezählt,
   obwohl die Datei eine Probe des Adapters ist und keine Ressource eines Moduls mit Datensätzen.
2. `open-iam-identity.yaml`, Schlüssel allein aus `tenant_id` (`iam_org_revision`, `iam_principal_state`,
   `iam_tenant_time_zone`, `iam_source_revision`; ohne diese vier lädt die Datei): gültig nach `SPEC-470` Nr. 3 und
   `SPEC-256` Nr. 11. **Zweite Abweisung.**
3. Dieselbe Datei wie unter 1., `tenant_id` ohne `max_length: 64` in allen sechs Tabellen: **nicht gezählt**. Die
   Deklaration verletzt `SPEC-256` Nr. 11; das Double weist eine ungültige Deklaration ab, keine gültige Form ohne
   Probe. Den Befund trägt
   [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) mit der Frage zu 1.

Zwei Abweisungen; der Trigger verlangt die dritte. Der Schlüssel allein aus der Mandantenspalte ist ein Primärschlüssel
nach `SPEC-470`, also eine Form nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 3,
und Nr. 4 verlangt für sie eine Probetabelle; dieser Slice baut sie (§3). Zählte man 3. mit, ergäbe der Neuschnitt
dasselbe: `json` im Index ohne `type: equality` bleibt nach slice-404 abgewiesen, `tenant_id` ohne Länge ist ungültig,
und die Liste wächst um diese eine Form, ohne dass Nr. 4 sich ändert. Akzeptiertes Negativ: Ein Fremdschlüssel auf
eine Einzelsatz-Tabelle bleibt ohne Probe abgewiesen; kein Modul deklariert ihn.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Form verlangt eine Folge-ADR; dann trägt sie der Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Läufe nach §Übergang enden mit Exit 0, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Schemaressource von `open-iam-identity` trägt neben dieser Form eine weitere, die das Double abweist; dann gilt
  die Rückführung aus §4. Die Prüfung in §4 fand keine: Ohne die vier Einzelsatz-Tabellen lädt die Datei.
  **Ausgang: entfallen** — `RecordDeclarations.load()` lädt die Schemaressource im Test-Task von `open-iam-identity`
  (Ladefall in `PrincipalReadsTest`).
- Auf der Einzelsatz-Tabelle sind die Sperre über `get` mit `lock` und eine Seite mit `after` nicht geprobt; Double
  und Adapter verhalten sich dort gelesen gleich, und `open-iam-identity` sperrt `iam_principal_state` mit `SHARED`.
  **Ausgang: weiter offen** — ohne Träger; Review F-5 las Double und Adapter gleich. Ein Fall entsteht, wenn
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 4
  die Liste der Probeformen neu schneidet oder ein Modul die Sperre auf einer Einzelsatz-Tabelle anders nutzt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Das gebundene Double bedient den Primärschlüssel allein aus `tenant_id` mit leerem `key`;
  die Probetabelle `blf_probe_single` läuft in `PERS-CT-10` gegen das Double und gegen PostgreSQL, zwei neue Defekte
  (`RECORD_SINGLE_SECOND_ACCEPTED`, `RECORD_SINGLE_READS_OTHER_TENANT`) färben sie rot, fünf vorhandene führen
  `PERS-CT-10` zusätzlich in der Sollmenge. `RecordDeclarations.load()` lädt die Schemaressource von
  `open-iam-identity`; die beiden Fälle aus `### Fall → Ziel` laufen in `PrincipalReadsTest` und haben den Quellsatz
  `durchstich` verlassen. `RecordIdentityDirectoryTest` läuft gegen die gebundenen Doubles statt gegen eigene Fakes.
- **Was ging anders als geplant:** Das Lesen von `PostgresRecordStore.find` gegen die Probe fand vor dem Code einen
  Fehler im Adapter: `find` ohne Index schrieb auf einer Einzelsatz-Tabelle `ORDER BY` ohne Ausdruck. §3 nahm die
  Korrektur vor dem Code auf; der Integrationslauf war vor ihr rot, danach grün. Nach Review F-1 kam der Ruhensfall
  um den Vergleich des Principal-Schlüssels und die Lesbarkeit aller Schlüssel einer Stellung hinzu.
- **Doku-Update:** `SPEC-441` Nr. 9 (Formliste der Probetabellen, Zeile `PERS-CT-10`),
  `docs/user/eigenen-adapter-schreiben.md`, `harness/sensors/durchstich.md`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-406-review.md), ein MEDIUM, zwei LOW, zwei INFO. F-1 (MEDIUM,
  Lesbarkeitsprüfung in `RecordDormancy.isDormant` ohne Fall, der unter ihrem Bruch rot wird) behoben in `18cc01d65`;
  F-2 (Rest-Zelle nannte mehr, als ihr Halter prüft) behoben; F-3 (Nachzüge im Folge-Commit) als Lerneintrag unten;
  F-4 ohne Forderung; F-5 als Risiko in §6.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-406-verifikation.md), DoD bis zur Closure
  erfüllt, F-1 durch eigene Mutation V-M1 bestätigt behoben. V-1 (zwei Integrationsstempel ungültig) erledigt durch
  `make integration-test` an der Closure, Stempel in `77204676f`; V-2 (Kopf der Matrix nannte `SPEC-446` Nr. 3 d)
  ohne sperrende Zeile) behoben, der Kopf verweist für die Sperren auf §6; V-3 erledigt durch die Durchstiche unten.
- **Belege mit Commit:** `main` (`3380d28c3`, slice-402 und Anspruch von slice-403) in `1b3b0c7ad` gemergt, ohne
  Konflikt außerhalb von `stempel/`. Auf `1b3b0c7ad`: `make gates` Exit 0, 3 min 11 s; Stempel in `50dd35915`. Auf
  `50dd35915` nacheinander nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 a), kein anderer Durchstich lief: `make durchstich` Exit 0, 193 Fälle, 0 rot, 4 min 14 s;
  `make durchstich-keycloak` Exit 0, 12 Fälle, 1 min 21 s; `make durchstich-ganzer-weg` Exit 0, 1 Fall, 1 min 7 s;
  `make contract-test` Exit 0 (556 Fälle PASS, 30 s); `make integration-test` Exit 0 (5 Einheiten PASS, Archiv,
  Persistenz und Keycloak-Connector gelaufen, 3 min 33 s). Auf `77204676f`: `make stempel-check` Exit 0 (37 s), es
  nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel. `make gates` auf dem Endstand im Commit
  danach.
- **Risiken aus §6:** Ausgänge stehen dort — weitere abgewiesene Form **entfallen**, Sperre und Seite auf der
  Einzelsatz-Tabelle **weiter offen**.
- **Lerneintrag (benannte Regel-Lücke, Review statt Lauf):** Zwei Nachzüge, die Sensor-Beschreibung des Durchstichs und
  eine Zeile der Spezifikation über 120 Zeichen, standen erst im Folge-Commit statt im Commit ihrer Änderung (Review
  F-3); `AGENTS.md` §4 verlangt den Nachzug im selben Commit, und kein Lauf prüft das je Commit. Dazu die Grenze der
  Matrix: Ein Kopf, der eine Spec-Stelle nennt, sagt deren Prüfung zu; eine Stelle ohne Zeile gehört nach §6, nicht in
  den Kopf (V-2, dieselbe Klasse wie F-2).
- **Beobachtungs-Register:**
  - Evidenz `slice-406` zu `BEO-ALL/tragende-stelle-ohne-fall`
    ([Eintrag](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md)) für F-1.
  - Evidenz `slice-406` zu `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
    ([Eintrag](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/observation.md)) für `ORDER BY`
    ohne Ausdruck im Adapter.
  - `BEO-ALL/double-weist-deklarierte-form-ab`
    ([Eintrag](../observations/BEO-ALL/double-weist-deklarierte-form-ab/observation.md)) **gestrichen**: Die Form hat
    eine Probe, jede weitere zählt der Re-Evaluierungs-Trigger der ADR.
  - `BEO-ALL/fake-eines-ports-ohne-vertragslauf`
    ([Eintrag](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/observation.md)) bleibt offen; der Beleg
    aus slice-394 ist behoben, die Fakes in `open-iam-identity` sind ersetzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** gesichtet im Register `BEO-ALL` am 2026-12-12.

- `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (offen): Die Fälle laufen gegen die gebundenen Doubles; ein eigener
  Fake des `RecordStore` entsteht nicht. Der vorhandene Fake in `RecordIdentityDirectoryTest` von
  `open-iam-identity` ist ein Beleg dieser Beobachtung; nimmt ihn dieser Slice nicht mit, nennt §7 ihn.
- `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (offen): Der Slice schaltet keinen Pflichtlauf ab; die
  beiden Fälle verlassen den Durchstich erst, wenn sie in `make test` grün sind.
- `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` (offen): Der Satzspeicher ändert sein
  Verhalten nur für eine Form, die bisher abgewiesen wird; §3 nennt den Quellsatz `durchstich` im Schnitt.
- `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (verkörpert): `make umzugsbilanz` hält die Zeilen
  `### Fall → Ziel`.

Alle berührten Sub-Areas GF.
