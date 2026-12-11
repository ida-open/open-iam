# Slice slice-397: Systemfälle der PostgreSQL-Persistenz auf die Integrationsstufe umstellen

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
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), Nr. 8, §Übergang Schritt 5) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 8 (Paare der Migrations-DDL) · `SPEC-256`.

**Verantwortlich:** Claude (Zweig `slice-397`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der erste tragfähige Teil der Systemfälle der Persistenz läuft in ihrem Integrations-Quellsatz gegen
PostgreSQL ohne Komposition: die Paare `policydaten` und `satztabellen` mit Ableitung in `make test` und in der
Generator-Einheit; die Vertragsfälle von `unit-of-work` mit Fehlerinjektion und von `policy-data-source` (umgezogen aus
dem Durchstich) in `ports`; `PERS-CT-04` mit einer veralteten Version im Testkit; `DdlFixtureCoreTest` bindet Snapshot
und Modulkopien an die Ableitung des Core. Der Lauf nutzte die Rückführung „zu groß“ (§3, „Plan des Laufs“).

**Übernimmt** aus [slice-387](../done/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
(Rückführung „zu groß“, §6 dort):

- die Systemfälle samt Migrations-DDL;
- die Vertragsfälle von `policy-data-source` (eigene Testtypen, eigenes Paar), `record-store` (Satztabellen des
  Vertrags) und `unit-of-work` (Fehler beim Commit);
- die Zeile „Snapshot gegen den Core“ aus §6 dort: Kein Lauf hält den Snapshot (`DdlFixtureQuellen`, Modulkopien)
  gegen den Core; weicht er ab, prüft die Integration gegen einen alten Stand. Dieser Slice entscheidet, ob ein Fall
  den Snapshot gegen die Ableitung des Core hält, oder nennt den Träger.

Die Persistenz bleibt in der Zeile „Teilweise umgestellte Adapter“: Ihre Einheit ist Pflicht, ein Diff in ihr fährt
die Durchstiche. Ab der Closure trägt die Integrationseinheit die JDBC-Klassen von `unit-of-work` und
`policy-data-source`; die von `record-store` trägt bis zur Closure von `slice-398` weiter der Durchstich.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`.
- Kein `eraseTenant` des Satzspeichers und keine Vertragsfälle von `record-store` in `ports` — Hauptcode; der Befund
  (§3) geht an [slice-398](../open/slice-398-erase-tenant-des-satzspeichers-umsetzen.md).
- Keine übrigen Systemfälle (rund 120 in 32 Klassen, §3) und kein Eintrag unter „Umgestellte Adapter“ — zu groß für
  einen Lauf; Träger ist [slice-399](../open/slice-399-systemfaelle-der-persistenz-umstellen.md),
  nach Paaren geschnitten.
- Kein Vertragsfall für die Sequenz von `audit-log` — kein Port macht sie sichtbar (§3, §6); ohne Träger.
- Keine Unit-Fälle der Persistenz gegen Fakes — `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Paare: `policydaten` und `satztabellen` liegen mit Ableitung in `make test` und in der Generator-Einheit.
- [ ] Vertragsfälle: `unit-of-work` (mit Fehlerinjektion) und `policy-data-source` stehen in
      `src/integration/ports` mit der Menge des Fake-Laufs, je Port eine Mutationsprobe rot;
      `PostgresPolicyDataSourceDurchstichTest` ist entfernt; `PERS-CT-04` prüft eine veraltete Version.
- [ ] Snapshot: `DdlFixtureCoreTest` in `make test` hält Snapshot und Modulkopien gegen die Ableitung des Core.
- [ ] `make gates` grün; die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für ihre Diff-Art.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/` (Integrations-Quellsatz, Paare, `ports`, `DdlFixtureQuellen`) | neu, update | Vertragsfälle, Paare `policydaten` und `satztabellen` |
| `blf/testing/blf-testing/` (`ObjectStoreContract`) | update | Lücke `object-store` in `PERS-CT-04` |
| `referenzanwendung/` (`build.gradle.kts`, `src/test/`, `src/durchstich/`) | neu, update, entfernt | Snapshot-Fall, Testtypen, Umzug des PDS-Falls |
| `harness/sensors/integration-test.md` | update | Inhalt der Einheit, Grenze des Snapshots |
| `stempel/` | update | Stempel der Läufe |

- Die Fälle nennt die Zuordnungstabelle von `slice-383` (Stufe `I P`), abzüglich der Liste in §3 von `slice-387`.
- Mutationsproben je Systemfall: eine Mutation, die den Durchstich-Fall rot machte, wird im Integrationsfall rot.

### Plan des Laufs (Implementer, 2026-12-11)

**Umfang gemessen, Rückführung „zu groß“ eingetreten (vor dem Code der Systemfälle).** Nach der Tabelle von
[slice-383](../done/slice-383-durchstich-faelle-nach-teststufe-inventarisieren.md) (Stufe `I P`) abzüglich §3 von
[slice-387](../done/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md) liegen im Quellsatz
`durchstich` noch rund 120 Systemfälle der Persistenz in 32 Klassen mit zusammen rund 8000 Zeilen. Fast jede braucht
einen Ersatz für eine Kante nach §3 von `slice-383` (Kanten Nr. 1 bis 7: `ChainedAuditWriter`, Typen aus
`iam.provisioning` und `iam.identity`, Komposition und Schemaableitung, `ArchivePostgresFixture`) und mehrere
Migrations-DDL als eigene Paare. Das passt nicht in einen Lauf. Dieser Lauf liefert den ersten tragfähigen Teil und
hält danach an; die Systemfälle bleiben **alle** im Quellsatz `durchstich`, bis der Planner sie nach Paaren schneidet
(§4). Kein Fall geht verloren: Die Liste der offenen Fälle ist die Tabelle von `slice-383` mit Stufe `I P` ohne die
Läufe der Tabelle in §3 von `slice-387` und ohne `PostgresPolicyDataSourceDurchstichTest` (unten).

**Erster Teil, dieser Lauf:**

| Port / Gegenstand | Quelle | Paar | Ziel |
|---|---|---|---|
| `policy-data-source` | `PostgresPolicyDataSourceDurchstichTest` (ganz) | `policydaten` (neu, Snapshot der Testtypen) | umgezogen |
| `record-store` | — (lief nie gegen PostgreSQL) | `satztabellen` (neu, Modulressource der Satztabellen) | Befund, nicht in `ports` |
| `unit-of-work` | — (lief nie gegen PostgreSQL) | `referenzschema` | neu |
| Testkit `object-store` | `PERS-CT-04`: `update` und `delete` mit einer Version unter der gespeicherten | — | Fall ergänzt |
| Snapshot gegen den Core | Test in `make test` (Referenzanwendung) | — | neu |

Der Snapshot-Fall: Typregistratur und Modulressourcen des Core ergeben `schema.yaml` von `referenzschema` und
`policydaten` byte-gleich, und jede Modulkopie gleicht der Ressource ihres Moduls.

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): Die Vertragsfälle der drei
Ports sind Integration der Persistenz; der Snapshot-Fall ist Unit der Referenzanwendung (Core und Adapter ohne
Testumgebung). Kein Fall kommt in den Quellsatz `durchstich`.

**Bau:**

- `DdlFixtureQuellen`: Kopien der Modulressourcen je Paar (`ddl/<Paar>/module/`); Paare `policydaten` und
  `satztabellen`; `make integration-ddl-schreiben-blf-persistence-postgresql` schreibt beide.
- Integrationsfälle: `unit-of-work` mit Fehlerinjektion des Aufrufers (SPEC-087): `UNAVAILABLE` lässt die nächste
  Verbindung mit `08001` scheitern, `OUTCOME_UNKNOWN` lässt `commit` der nächsten Verbindung nach dem Commit mit
  `08006` scheitern. Der Adapter ordnet jeden Fehler von `commit` `OUTCOME_UNKNOWN` zu (SPEC-441 Nr. 2); ein
  `UNAVAILABLE` beim Commit selbst gibt es bei ihm nicht, die Injektion setzt deshalb vor der Transaktion an.
  `policy-data-source` mit der Übersetzung der Kennungen aus dem Durchstich-Fall; `unit-of-work` übersetzt den Typ
  `contract-object` des Vertrags in `contract_object`. `ports` nennt beide.
- **Befund `record-store` (Lauf):** Gegen `satztabellen` scheitern `PERS-CT-01`, `PERS-CT-10`, `PERS-CT-18` und `ISO-03`
  mit `UnsupportedOperationException: RecordStore.eraseTenant: die deklarierten Tabellen sind unbekannt`.
  `PostgresRecordStore.eraseTenant` setzt `SPEC-446` Nr. 3 i) nicht um (Hauptcode, §1 „Ausdrücklich NICHT“). Die
  übrigen fünf Fälle sind grün. `record-store` steht deshalb nicht in `ports`; das Paar `satztabellen` und die
  Vorlage der Testumgebung bleiben für den Lauf nach der Korrektur. Der Befund braucht einen Träger in `open/`
  (Planner).
- Referenzanwendung: `RegistryStoreTestTypes` und die Testtypen des PDS-Falls liegen unter `src/test/`; der
  Quellsatz `durchstich` sieht die Ausgabe von `test`.
- Durchstich: `PostgresPolicyDataSourceDurchstichTest` fällt weg.

**Matrix der Zusagen:**

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Vertragsfälle je Port | Bericht nennt die Ports aus `ports`, je Port die Menge des Fake-Laufs | `SPEC-542` Anm. 10 Nr. 2 | Lauf der Einheit |
| Fall greift am Adapter | je neuer Port wird ein Vertragsfall rot, wenn der Adapter die Zusage bricht | Nr. 1 b) | Mutation je Port |
| Veraltete Version | `update`/`delete` mit Version unter der gespeicherten ist `false` ohne Wirkung | `PERS-CT-04` | Mutation `>=` |
| DDL als Fixture | jedes Paar mit Ableitung in `make test` und Generator-Einheit | Nr. 8 | `DdlFixtureTest`, Generator |
| Snapshot gegen den Core | Ableitung aus dem Core gleich `schema.yaml` | Nr. 8 a) | Mutation an Testtyp und Kopie |

**Benannt statt gebaut:** die Vertragsfälle von `record-store` (Befund oben), die Systemfälle (DoD Punkt 1) und der
Eintrag unter „Umgestellte Adapter“ (DoD Punkt 2, letzter Satz) — alle drei mit der Rückführung „zu groß“ zum
Planner; die Persistenz bleibt unter „Teilweise umgestellte Adapter“. Lücke `audit-log` (§6): Die Sequenznummer des
Logs ist über keinen Port sichtbar — `AuditLog` und `AuditChainStore` geben sie nicht heraus, `records` ordnet nach
ihr; eine Sequenz `+ 2` ändert kein Ergebnis eines Ports. Ein Vertragsfall kann sie nicht prüfen; die Mutation ist für
den Port gleichwertig.

**Ergebnis des Laufs** (Mutationen in einem Wegwerf-Arbeitsbaum auf 9cffe8b08, danach entfernt):

- Einheit grün auf 9cffe8b08: `make integration-test` Exit 0, `integration-blf-persistence-postgresql-jdk21` und
  `integration-blf-archive-postgresql-jdk21` gelaufen `PASS`; Bericht der Persistenz 100 Fälle über 12 Ports
  (`policy-data-source` 6, `unit-of-work` 3). `make test` und `make gates` Exit 0.
- Mutation je Port im Hauptcode, ein Lauf der Einheit, je `FAIL` mit Fall: `unit-of-work` (Fehler beim Commit
  `UNAVAILABLE` statt `OUTCOME_UNKNOWN`, `PERS-CT-03`), `policy-data-source` (`count` `+ 1`, `PDS-CT-02`, `PDS-CT-05`,
  `ISO-01`), `object-store` (Versionsprüfung `>=` beim Ändern, `PERS-CT-04` „update mit einer Version unter der
  gespeicherten ist true“; im Lauf von `slice-387` grün).
- Snapshot, ein Lauf von `make test`, je Fall rot auf JDK 21 und 25: `@Indexed` an `amount` von
  `RegistryStoreTestTypes` entfernt → Referenzschema-Fall; `@Calculated` an `calculated` von `PolicyDatenTestTypes`
  entfernt → Policydaten-Fall; eine Kommentarzeile in der Kopie `blf-catalog.yaml` → Fall der Modulkopien.
- Der erste Lauf des Testkits zeigte, dass `HISTORY_NOT_WRITTEN_ON_UPDATE` und `HISTORY_KEEPS_LATEST_ONLY` den
  ergänzten Schritt rot färbten; der Schritt prüft deshalb allein den Stand, nicht die Zahl der Versionen, und die
  Sollmenge von `ContractViolationTest` bleibt.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-387` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next` (zu groß): Systemfälle und Paare passen nicht in einen Lauf; dann teilt der Planner nach
  Paaren.
- `in-progress` → `open` (blockiert): Ein Systemfall braucht Worker oder Prozess des Core; er gehört dann in die E2E,
  und seine Zusicherung über den Adapter bekommt einen Träger.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Stempel der Persistenz sind gültig, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- Rückführung „zu groß“ eingetreten (Lauf, 2026-12-11, vor dem Code der Systemfälle; §3 „Plan des Laufs“): Dieser
  Lauf liefert die Vertragsfälle von `policy-data-source` und `unit-of-work` (`record-store`: Befund, §3), die Paare
  `policydaten` und `satztabellen`, die Lücke `object-store` und den Snapshot-Fall. Die Systemfälle bleiben im
  Quellsatz `durchstich`; Träger ist
  [slice-399](../open/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Befund `record-store` (§3): `eraseTenant` setzt `SPEC-446` Nr. 3 i) nicht um. Träger ist
  [slice-398](../open/slice-398-erase-tenant-des-satzspeichers-umsetzen.md).
- Ein Systemfall braucht Worker oder Prozess des Core (Neuberechnung unter Sperre); Nr. 1 b) schließt den Core aus.
  Geht an [slice-399](../open/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Die Einheit wird lang, weil sie je Fall eine Datenbank anlegt; dann trifft der Trigger der ADR „Aggregat länger als
  alle E2E-Targets“. Geht an
  [slice-399](../open/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Ein Fall flackert unter der Last mehrerer paralleler Einheiten.
- Lücke im Testkit, `object-store`: Kein Vertragsfall ändert ein Objekt mit veralteter Version; im Lauf von `slice-387`
  blieb die Versionsprüfung `>=` beim Ändern grün. Gilt für jeden Adapter des Ports. Im Lauf geschlossen: `PERS-CT-04`
  prüft `update` und `delete` mit einer Version unter der gespeicherten (§3).
- Lücke im Testkit, `audit-log`: Kein Vertragsfall prüft die Sequenznummer des Logs; im Lauf von `slice-387` blieb die
  Sequenz `+ 2` grün. Gilt für jeden Adapter des Ports. Im Lauf geprüft: Die Sequenznummer ist über keinen Port
  sichtbar, die Mutation ist für den Port gleichwertig (§3, „Benannt statt gebaut“).

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
