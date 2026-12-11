# Slice slice-387: PostgreSQL-Persistenz auf die Integrationsstufe umstellen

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
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), Nr. 6, §Übergang Schritt 5) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 5, Nr. 8, Nr. 9 und Nr. 10 (Zeilen „Umgestellte Adapter“ und
„Teilweise umgestellte Adapter“) · `SPEC-256` · `SPEC-540`.

**Verantwortlich:** Claude (Zweig `slice-387`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-persistence-postgresql` hat einen Integrations-Quellsatz: Die Vertragsfälle des Testkits für seine
Ports, die mit Grundschema und Referenzschema aus
[slice-386](../done/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md) auskommen, laufen dort gegen
PostgreSQL ohne Komposition, mit gültigem Stempel und je Port der Datei `ports` der Menge der Vertragsfälle des
Fake-Laufs; sie verlassen den Durchstich. Der Adapter steht in der Zeile „Teilweise umgestellte Adapter“ der
Spezifikation (§3). Die JDBC-Klassen der zehn Ports aus §3 trägt ab hier die Integrationseinheit
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6); die von `record-store`, `unit-of-work` und
`policy-data-source` bleiben bei
[slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Systemfälle (Sperren, Konkurrenz, Abbruch, Schema, Fehlerantworten) und keine Migrations-DDL als Fixture —
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
  (Rückführung „zu groß“, §6).
- Keine Vertragsfälle, die ein eigenes Schema oder Fehler beim Commit brauchen (`policy-data-source`, `record-store`,
  `unit-of-work`) —
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
- Kein Eintrag in „Umgestellte Adapter“ und keine Ausnahme von den Durchstichen für einen Diff in der Persistenz —
  die Systemfälle liegen bis
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
  im Durchstich; erst dessen Closure verschiebt den Adapter.
- Keine Unit-Fälle der Persistenz gegen Fakes und keine Untergrenze — `slice-338` bis `slice-340` und `slice-347` bis
  `slice-350` (`wave-011-testabdeckung`).
- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`, der Fall
  prüft die Zusage.
- Keine zweite Datenbank und kein zweiter Dialekt — gebaut ist PostgreSQL
  ([ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Vertragsfälle: Jeder Port aus §3 fährt seine Vertragsfälle im Integrations-Quellsatz gegen PostgreSQL auf dem
      DDL aus [slice-386](../done/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md); die Menge je Port ist
      gleich der des Fake-Laufs im Bericht von `make contract-test`, und die umgezogenen Fälle stehen nicht mehr im
      Quellsatz `durchstich`; §3 nennt je Fall Quelle und Ziel.
- [x] Teilweise umgestellt: Die Einheit hat einen gültigen Stempel, der Adapter steht in der Zeile „Teilweise
      umgestellte Adapter“ mit Zeile in der Historie, `make stempel-check` hält beide Zeilen, und §7 nennt die
      JDBC-Klassen der zehn Ports aus §3, die [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7
      und Nr. 8 ausnimmt, mit der Integrationseinheit als Träger.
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
| `blf/adapters/driven/blf-persistence-postgresql/` (Integrations-Quellsatz, Compose-Datei der Einheit, Build-Datei) | neu, update | Vertragsfälle der zehn Ports gegen PostgreSQL |
| `referenzanwendung/src/durchstich/` (Fälle der Persistenz) | update, entfernt | Umzug ohne Doppelung |
| Konfiguration von a-check (`shapes`) | update | Allowlist der Projektkanten der Persistenz |
| `spec/specification.md` (`SPEC-542` Anm. 10, Historie) | update | Zeile „Teilweise umgestellte Adapter“ mit der Persistenz |
| `tools/repo/stempel.sh`, `tools/repo/integration-probe.sh` | update | `make stempel-check` hält beide Zeilen, Probe dazu |
| `.claude/agents/planner.md`, `.claude/agents/verifier.md`, `.claude/commands/implement-slice.md` | update | Ausnahme von den Durchstichen allein für „Umgestellte Adapter“ |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Target der Einheit |
| `stempel/` | update | Stempel der Läufe |

- Ports mit Vertragsfällen im Testkit nach Namen beim Planen (`blf-testing`): `ObjectStoreContract`,
  `RecordStoreContract`, `RelationStoreContract`, `CommandStoreContract`, `OutboxStoreContract`, `CounterStoreContract`,
  `RecalculationStoreContract`, `PolicyDataSourceContract`, `PseudonymVaultContract`, `PseudonymKeyContract`,
  `AuditChainStoreContract`, `TenantRegistryContract`, `UnitOfWorkContract`. Welche davon der Adapter umsetzt, sagt der
  Lauf am Start aus dem Code; die Liste ist der Ausgang, nicht die Grenze.
- Mutationsproben je Port: eine Mutation im Hauptcode des Adapters macht einen Vertragsfall des Ports rot.

### Plan des Laufs (Implementer, 2026-12-11)

**Ports aus dem Code.** Die Persistenz setzt mit Vertragsfällen im Testkit um: `object-store`, `relation-store`,
`record-store`, `command-store`, `outbox-store`, `counter-store`, `recalculation-store`, `policy-data-source`,
`pseudonym-vault`, `audit-chain-store`, `audit-log`, `tenant-registry`, `unit-of-work`. `PseudonymKeyProvider`,
`IssuerKeyRecordPort` und `AuditVerifier` setzt sie nicht um; ihre Läufe im Durchstich binden Klassen des Core. Dieser
Slice fährt die zehn Ports, die mit Grundschema und `Referenzschema` auskommen; `ports` nennt genau sie:

| Port | Quelle im Durchstich | Schema | Ziel |
|---|---|---|---|
| `tenant-registry` | `PostgresTenantRegistryDurchstichTest` (ganz; mit exakten Zeitpunkten) | Grundschema | umgezogen |
| `command-store` | `PostgresCommandStoreDurchstichTest` „CommandStore erfüllt …“ (mit Argumentprüfung) | Grundschema | umgezogen |
| `outbox-store` | `PostgresOutboxStoreDurchstichTest` „OutboxStore erfüllt …“ | Grundschema | umgezogen |
| `recalculation-store` | `PostgresRecalculationDurchstichTest` „öffentliche RecalculationStore Verträge …“ (mit exakten Werten) | Grundschema | umgezogen |
| `pseudonym-vault` | `PostgresPseudonymVaultDurchstichTest` „Tresor erfüllt VLT-CT …“ (eingeschränkter Login) | Grundschema | umgezogen |
| `audit-chain-store` | `AuditLesepfadDurchstichTest` „PostgreSQL hält die Kettenverträge …“ | Grundschema | umgezogen |
| `object-store`, `relation-store` | `RegistryStoreContractDurchstichTest` (ganz; mit und ohne `RESTRICT`) | `Referenzschema` | umgezogen |
| `counter-store`, `audit-log` | — (lief nie gegen PostgreSQL) | Grundschema | neu |

Im Durchstich bleiben zwei Läufe von Vertragsfällen, beide mit Träger
[slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md):
`policy-data-source` (`PostgresPolicyDataSourceDurchstichTest`, eigene Testtypen) und `recalculation-store` auf dem
additiven Referenzschema (`PostgresRecalculationDurchstichTest` „vorhandene Auftragszeile …“, Migrations-DDL).

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): jeder Fall der Tabelle ist
Integration der Persistenz (`slice-383` §3: `I P`); kein Fall kommt in den Quellsatz `durchstich`.

**Zeile „Teilweise umgestellte Adapter“** (Entscheidung nach Review F-1): Das Plugin `openiam.integration` macht das
Projekt zu einem mit Quellsatz `integration`, und `make stempel-check` verlangt jedes solche Projekt in einer Zeile
(`SPEC-542` Anm. 10 Nr. 5 und Nr. 9). Die Persistenz trägt nur einen Teil ihrer Fälle der Integration, deshalb steht sie
in der neuen Zeile „Teilweise umgestellte Adapter“: Ihre Einheit ist gestempelt und Pflicht wie die eines umgestellten
Adapters, die Ausnahme von den Durchstichen gilt nicht, ein Diff in der Persistenz fährt sie an der Closure weiter.
[slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
verschiebt sie nach „Umgestellte Adapter“. `stempel.sh check` hält beide Zeilen, `make stempel-probe` belegt sie,
und die Ausnahme in Planner, Verifier und `implement-slice` nennt allein „Umgestellte Adapter“.

**Bau:**

- Build-Datei: Plugin `openiam.integration` statt `sourceSets.test { … }`; `integrationImplementation` auf
  `:blf-testing`; der Quellsatz `integration` sieht die Ausgabe von `test`, damit die Fälle den Snapshot
  `DdlFixtureQuellen.registryStoreTypes` lesen statt ihn zu kopieren. Allowlist in `.a-check.yml` genau dazu.
- `src/integration/compose.yaml`: ein PostgreSQL mit demselben Image wie Durchstich und Archiv, `trust` allein auf
  127.0.0.1. `src/integration/ports`: die zehn Ports.
- Integrationsfälle unter `src/integration/kotlin/`: eine Testumgebung (Compose, Vorlagen-Datenbanken aus
  `ddl/grundschema/schema.sql` und `ddl/referenzschema/schema.sql`, je Lauf frische Kopien) und eine Klasse der
  Vertragsfälle, die den Bericht aller Läufe nach SPEC-081 ablegt.
- Durchstich: die umgezogenen Methoden und Klassen fallen weg, mit ihnen Hilfen, die allein sie nutzten.
- `spec/specification.md`: Zeile „Teilweise umgestellte Adapter“ und Historie; `repo.mk` (Hilfetext),
  `harness/README.md` §Sensors und `harness/sensors/integration-test.md`, `docs/developer/bauen-und-testen.md`,
  falls sie die Persistenz als reine Generator-Einheit nennen.

**Matrix der Zusagen** (`SPEC-542` Anm. 10):

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Vertragsfälle je Port | Bericht nennt genau die Ports aus `ports`, je Port die Menge des Fake-Laufs | Nr. 2 | Lauf der Einheit; Mutation: ein Port fehlt im Lauf → `FAIL` |
| Fall greift am Adapter | je Port wird ein Vertragsfall rot, wenn der Adapter die Zusage bricht | Nr. 1 b) | Mutation je Port im Hauptcode, ein Lauf |
| DDL als Fixture | Fälle installieren `ddl/*/schema.sql`, rufen keinen Generator | Nr. 8 | Lauf ohne Generator-Image; Mutation: Byte im DDL der Vorlage |
| Klassenpfad | ohne Core, Komposition, zweiten Adapter | Nr. 2 | Wächter des Plugins in jedem Gradle-Lauf |
| Zeilen | „Teilweise umgestellte Adapter“ nennt die Persistenz; fehlt sie in beiden Zeilen oder steht in beiden, ist `make stempel-check` rot | Nr. 5, Nr. 9, Nr. 10 | Mutation: Eintrag entfernt; Proben in `make stempel-probe` |
| Umzug ohne Doppelung | kein umgezogener Lauf im Quellsatz `durchstich` | Nr. 9 | `grep` auf die Läufe |

**Benannt statt gebaut:** Die Vertragsfälle von `policy-data-source`, `record-store` und `unit-of-work` laufen hier
nicht (§1, Träger
[slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md));
bis dahin nennt `ports` sie nicht, und der Vergleich nach Nr. 2 sieht sie nicht. Kriterien der `LH-*` im Bezug:
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) Negative „ein
fehlender, nicht ausgeführter Contract-Test“ hält der Vergleich der Vertragsfälle für die Ports der Datei `ports`;
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) hält jeder Port über seine
Fälle `ISO-*`; [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) hält weiter
[slice-386](../done/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md).

**Durchstiche: an der Closure** (Auftrag). Der Lauf belegt `make test`, `make integration-test`, die Mutationen und
`make gates`.

**Ergebnis des Laufs** (Mutationen in einem Wegwerf-Arbeitsbaum auf 180be04cc, danach entfernt):

- Einheit grün: `make integration-test-blf-persistence-postgresql` gelaufen `PASS`, `make integration-test` Stichprobe
  `PASS`; Bericht 91 Fälle über die zehn Ports, `object-store` und `relation-store` je zweimal (mit und ohne
  `RESTRICT`).
- Mutation je Port, je `FAIL` mit Fall: `tenant-registry` (Versionsprüfung `>=`, `PERS-CT-11`), `command-store`
  (`command_id <>`), `outbox-store` (Reihenfolge `DESC`, `PERS-CT-13`), `recalculation-store` (fällig `DESC`,
  `PERS-CT-12`), `pseudonym-vault` (`refCount > 1`), `audit-chain-store` (Prüfpunkte `DESC`, `PERS-CT-16`),
  `counter-store` (Wert `+ 1`), `relation-store` (Versionsprüfung beim Löschen `>=`, `PERS-CT-04`), `object-store`
  (Historie `DESC`, `PERS-CT-20`), `audit-log` (Kopf mit `previousHash`, `PERS-CT-01`, `PERS-CT-07`). Zwei Mutationen
  überlebten und sind ersetzt: `audit-log` mit Sequenz `+ 2` und `object-store` mit Versionsprüfung `>=` beim Ändern —
  kein Fall des Testkits prüft die Sequenznummer des Logs oder ein Ändern mit veralteter Version des Objekts.
- DDL der Vorlage: Primärschlüssel von `blf_package_counter` im `schema.sql` verkürzt → Generator-Einheit `FAIL` und
  `counter-store` `FAIL` (die Fälle lesen das Fixture).
- `ports` mit `record-store` ohne Lauf → `FAIL` „Ports des Berichts weichen … ab“.
- Liste ohne `blf-persistence-postgresql` → `stempel.sh check` Exit 1 mit „hat den Quellsatz integration und fehlt
  unter Umgestellte Adapter“ (Stand vor F-1).
- Nach F-1 (Wegwerf-Arbeitsbaum auf 1e90288ae): Persistenz aus beiden Zeilen entfernt → `stempel.sh check` Exit 1
  „fehlt unter Umgestellte Adapter und unter Teilweise umgestellte Adapter“; `stempel.sh` liest nur „Umgestellte
  Adapter“ → `make stempel-probe` rot, sieben Abweichungen der neuen Fälle (allein unter Teilweise, in beiden, Teilweise
  ohne Quellsatz, Zeile Teilweise fehlt).
- Doppelung: kein Lauf der zehn Verträge mehr im Quellsatz `durchstich` außer `recalculation-store` auf dem additiven
  Referenzschema (Träger
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-386` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` an
`blf-persistence-postgresql` und keiner aus `wave-004-kern` an demselben Modul liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vertrags- und Systemfälle passen nicht in einen Lauf; dann
  teilt der Planner in einen Slice der Vertragsfälle und einen der Systemfälle, und erst der zweite trägt den Eintrag in
  die Liste.
- `in-progress` → `open` (blockiert): Die Menge der Vertragsfälle weicht vom Fake-Lauf ab, weil ein Port im Adapter
  anders umgesetzt ist als im Fake; dann bekommt die Abweichung einen Träger, bevor der Adapter als umgestellt gilt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, das Aggregat endet mit Exit 0 und gültigen Stempeln, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Rückführung „zu groß“ eingetreten (2026-12-11, vor dem Code): Die Klassen brauchen Grundschema, `Referenzschema`
  und mindestens fünf Migrations-DDL als Fixtures. Geteilt: Dieser Slice trägt die Vertragsfälle auf Grundschema und
  `Referenzschema`;
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
  trägt die Systemfälle mit den Migrations-DDL, die übrigen Vertragsfälle und die Zeile „Snapshot gegen den Core“ aus
  [slice-386](../done/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md). Die Risiken „Systemfall braucht
  den Core“ und „Einheit wird lang“ gehen mit den Systemfällen dorthin.
- Liste vor den Systemfällen: entfallen. Die Persistenz steht in „Teilweise umgestellte Adapter“ (§3, Review F-1); ein
  Diff in ihr fährt die Durchstiche weiter.
- Ein Fall flackert unter der Last mehrerer paralleler Einheiten: entfallen (§7, alle Läufe der Closure grün).
- Lücken im Testkit (Lauf, §3): Kein Vertragsfall von `object-store` ändert mit veralteter Version, keiner von
  `audit-log` prüft die Sequenznummer; je eine Mutation dort blieb grün. Der Adapter ist nicht betroffen, die Fälle
  gelten für jeden Adapter des Ports. Ausgang: Träger (§6 dort)
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).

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

- **Was hat funktioniert:** Der Rahmen aus
  [slice-384](../done/slice-384-rahmen-der-integrationsstufe-mit-dem-archiv-bauen.md) und das DDL aus
  [slice-386](../done/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md) trugen zehn Ports ohne Umbau;
  die Mutation je Port machte je einen Vertragsfall rot (§3).
- **Was ging anders als geplant:** Rückführung „zu groß“ vor dem Code (§6); der Adapter steht nach Review F-1 nicht
  unter „Umgestellte Adapter“, sondern in der neuen Zeile „Teilweise umgestellte Adapter“ (`SPEC-542` Anm. 10).
- **Doku-Update:** `SPEC-542` Anm. 10 mit Historie; `harness/README.md` §Sensors,
  [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md); Ausnahme in Planner,
  Verifier und `implement-slice` allein für „Umgestellte Adapter“.
- **Review:** [Review](../../../reviews/2026-12-11-slice-387-review.md), Merge-blockierend wegen F-1 und F-2
  (MEDIUM), beide behoben; F-3 (LOW) behoben, F-4 (INFO) trägt
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
  Finding-Klassen: Pflichtlauf entfällt vor dem Umzug seiner Fälle · DoD sagt Träger für ausgeschlossenen Umfang zu ·
  Plan-Rest nach Teilung · Festlegung erzwingt Zustand vor seiner Bedingung.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-387-verifikation.md), bestätigt; ihre zwei LOW
  sind in der Closure behoben (`wave-012-teststufen` §5 auf die zehn Ports eingeschränkt, §3 „Bau“ angeglichen).
- **Träger der JDBC-Klassen:** `PostgresTenantRegistry`, `PostgresCommandStore`, `PostgresOutboxStore`,
  `PostgresRecalculationStore`, `PostgresPseudonymVault`, `PostgresAuditChainStore`, `PostgresObjectStore`,
  `PostgresRelationStore`, `PostgresCounterStore` und `PostgresAuditLog` nimmt
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und Nr. 8 aus; ihr Träger ist die Einheit
  `integration-blf-persistence-postgresql-jdk21`. Die Klassen von `record-store`, `unit-of-work` und
  `policy-data-source` trägt weiter der Durchstich, bis
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
- **Belege mit Commit:** Auf `a6690a50e`, der `main` (`f23d4a069`) enthält (Merge „Bereits aktuell“), lief
  `make gates` (Exit 0, 146 s, ohne neue Stempel); danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang `make durchstich` (Exit 0, 423 Fälle, 636 s),
  `make durchstich-keycloak` (Exit 0, 13 Fälle, 64 s), `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 56 s) und
  `make integration-test` (Exit 0, 4 Einheiten `PASS`, `ddl-blf-archive-postgresql` per Stichprobe, 3 s), je ohne
  Fehlschlag. `make stempel-check` danach grün, ohne Einheit ohne gültigen Stempel; kein Stempel geändert. Danach
  ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:** „zu groß“ **eingetreten**, geteilt mit Träger
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md);
  „Liste vor den Systemfällen“ **entfallen**; „Flackern unter Last“ **entfallen**, alle Läufe grün; „Lücken im
  Testkit“ **weiter offen**, Träger
  [slice-397](../in-progress/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md).
- **Lerneintrag (geschärfte Spezifikation):** Eine Zeile, die einen Pflichtlauf abschaltet, braucht einen
  Zwischenstand, wenn der Umzug geteilt wird. `SPEC-542` Anm. 10 kannte nur „umgestellt“ und erzwang den Eintrag vor
  seiner Bedingung (F-1, F-4); die Zeile „Teilweise umgestellte Adapter“ stempelt die Einheit, ohne die Durchstiche
  abzuschalten, und `make stempel-check` hält beide Zeilen.
- **Beobachtungs-Register:** neu `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (1×, F-1,
  [Beobachtung](../observations/BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle/observation.md));
  F-2 als Vorgang zu `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert,
  [Beobachtung](../observations/BEO-ALL/dod-sagt-ungebautes-zu/observation.md)).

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
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 8×; Ausgang steht aus, nicht Gegenstand dieses Slice) —
der Vergleich der Vertragsfälle zählt eine solche Lücke dort; `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen,
1×) — zweiter Liefer-Punkt; verkörpert und zu beachten: `BEO-ALL/flackernder-fall-unter-last`.

Alle berührten Sub-Areas GF.
