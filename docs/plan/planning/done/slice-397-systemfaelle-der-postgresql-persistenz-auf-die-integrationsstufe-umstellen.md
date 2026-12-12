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

**Ziel:** Die Vertragsfälle von `unit-of-work` (mit Fehlerinjektion) und `policy-data-source` (umgezogen aus dem
Durchstich) laufen im Integrations-Quellsatz der Persistenz gegen PostgreSQL ohne Komposition und stehen in `ports`;
die Paare `policydaten` und `satztabellen` liegen mit Ableitung in `make test` und in der Generator-Einheit;
`PERS-CT-04` prüft eine Version unter der gespeicherten; `DdlFixtureCoreTest` hält Snapshot und Modulkopien der
Persistenz gegen den Core.

**Übernimmt** aus [slice-387](../done/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
(Rückführung „zu groß“, §6 dort):

- die Vertragsfälle von `policy-data-source` (eigene Testtypen, eigenes Paar) und `unit-of-work` (Fehler beim
  Commit);
- das Paar `satztabellen` für die Vertragsfälle von `record-store`;
- die Zeile „Snapshot gegen den Core“ aus §6 dort: Kein Lauf hält den Snapshot (`DdlFixtureQuellen`, Modulkopien)
  gegen den Core; weicht er ab, prüft die Integration gegen einen alten Stand.

Die Persistenz bleibt in der Zeile „Teilweise umgestellte Adapter“: Ihre Einheit ist Pflicht, ein Diff in ihr fährt
die Durchstiche. Ab der Closure trägt die Integrationseinheit die JDBC-Klassen von `unit-of-work` und
`policy-data-source`; die von `record-store` trägt bis zur Closure von `slice-398` weiter der Durchstich.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`.
- Kein `eraseTenant` des Satzspeichers und keine Vertragsfälle von `record-store` in `ports` — Hauptcode; der Befund
  (§3) geht an [slice-398](../done/slice-398-erase-tenant-des-satzspeichers-umsetzen.md).
- Keine Systemfälle der Persistenz (rund 120 in 32 Klassen, §3) und kein Eintrag unter „Umgestellte Adapter“ — zu groß
  für einen Lauf; Träger ist [slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md), nach Paaren
  geschnitten.
- Kein Vertragsfall für die Sequenz von `audit-log` — kein Port macht sie sichtbar (§3, §6); ohne Träger.
- Keine Unit-Fälle der Persistenz gegen Fakes — `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Paare: `policydaten` und `satztabellen` liegen mit Ableitung in `make test` und in der Generator-Einheit.
- [x] Vertragsfälle: `unit-of-work` (mit Fehlerinjektion) und `policy-data-source` stehen in
      `src/integration/ports` mit der Menge des Fake-Laufs, je Port eine Mutationsprobe rot;
      `PostgresPolicyDataSourceDurchstichTest` ist entfernt; `PERS-CT-04` prüft eine veraltete Version.
- [x] Snapshot: `DdlFixtureCoreTest` in `make test` hält den Snapshot in jedem Feld außer `version` gegen die
      Typregistratur, `schema.yaml` und die Modulkopien gegen die Ableitung des Core.
- [x] `make gates` grün; die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für ihre Diff-Art.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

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

- Mutationsproben je Port: eine Mutation am Adapter macht einen Vertragsfall des Ports rot; je Snapshot macht eine
  Mutation an einem Testtyp den Snapshot-Fall rot.

### Plan des Laufs (Implementer, 2026-12-11)

**Umfang gemessen, Rückführung „zu groß“ eingetreten (vor dem Code der Systemfälle).** Nach der Tabelle von
[slice-383](../done/slice-383-durchstich-faelle-nach-teststufe-inventarisieren.md) (Stufe `I P`) abzüglich §3 von
[slice-387](../done/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md) liegen im Quellsatz
`durchstich` noch rund 120 Systemfälle der Persistenz in 32 Klassen mit zusammen rund 8000 Zeilen. Fast jede braucht
einen Ersatz für eine Kante nach §3 von `slice-383` (Kanten Nr. 1 bis 7: `ChainedAuditWriter`, Typen aus
`iam.provisioning` und `iam.identity`, Komposition und Schemaableitung, `ArchivePostgresFixture`) und mehrere
Migrations-DDL als eigene Paare. Der Planner hat sie nach
[slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md) geschnitten; bis dahin bleiben sie im Quellsatz
`durchstich`. Die Liste der offenen Fälle ist die Tabelle von `slice-383` mit Stufe `I P` ohne die Läufe der Tabelle in
§3 von `slice-387` und ohne `PostgresPolicyDataSourceDurchstichTest` (unten).

**Umfang dieses Slice:**

| Port / Gegenstand | Quelle | Paar | Ziel |
|---|---|---|---|
| `policy-data-source` | `PostgresPolicyDataSourceDurchstichTest` (ganz) | `policydaten` (neu, Snapshot der Testtypen) | umgezogen |
| `record-store` | — (lief nie gegen PostgreSQL) | `satztabellen` (neu, Modulressource der Satztabellen) | Befund, nicht in `ports` |
| `unit-of-work` | — (lief nie gegen PostgreSQL) | `referenzschema` | neu |
| Testkit `object-store` | `PERS-CT-04`: `update` und `delete` mit einer Version unter der gespeicherten | — | Fall ergänzt |
| Snapshot gegen den Core | Test in `make test` (Referenzanwendung) | — | neu |

Der Snapshot-Fall: `registryStoreTypes` und `policyDataTypes` gleichen in jedem Feld außer `version` den Snapshots der
Typregistratur für dieselben Testtypen; Typregistratur und Modulressourcen des Core ergeben `schema.yaml` von
`referenzschema` und `policydaten` byte-gleich, und jede Modulkopie gleicht der Ressource ihres Moduls. `version` ist
vom Vergleich ausgenommen, weil der Core sie als Hash über genau die übrigen Felder bildet (`SPEC-255` Nr. 2) und
die Gleichheit der übrigen Felder sie damit festlegt; der Snapshot der Persistenz führt sie leer. Die Referenzanwendung
sieht dafür die Testausgabe der Persistenz.

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): Die Vertragsfälle der drei
Ports sind Integration der Persistenz; der Snapshot-Fall ist Unit der Referenzanwendung (Core und Adapter ohne
Testumgebung). Kein Fall kommt in den Quellsatz `durchstich`.

**Bau:**

- `DdlFixtureQuellen`: Kopien der Modulressourcen je Paar (`ddl/<Paar>/module/`); Paare `policydaten` und
  `satztabellen`; `make integration-ddl-schreiben-blf-persistence-postgresql` schreibt beide.
- Integrationsfälle: `unit-of-work` mit Fehlerinjektion des Aufrufers (SPEC-087): `UNAVAILABLE` lässt die nächste
  Verbindung mit `08001` scheitern, `OUTCOME_UNKNOWN` lässt `commit` der nächsten Verbindung nach dem Commit mit
  `08006` scheitern. Der Adapter ordnet einen Fehler von `commit` außerhalb der Konfliktzustände `OUTCOME_UNKNOWN` zu
  (SPEC-441 Nr. 2); ein `UNAVAILABLE` beim Commit selbst gibt es bei ihm nicht, die Injektion setzt deshalb vor der
  Transaktion an.
  `policy-data-source` mit der Übersetzung der Kennungen aus dem Durchstich-Fall; `unit-of-work` übersetzt den Typ
  `contract-object` des Vertrags in `contract_object`. `ports` nennt beide.
- **Befund `record-store` (Lauf):** Gegen `satztabellen` scheitern `PERS-CT-01`, `PERS-CT-10`, `PERS-CT-18` und `ISO-03`
  mit `UnsupportedOperationException: RecordStore.eraseTenant: die deklarierten Tabellen sind unbekannt`.
  `PostgresRecordStore.eraseTenant` setzt `SPEC-446` Nr. 3 i) nicht um (Hauptcode, §1 „Ausdrücklich NICHT“). Die
  übrigen fünf Fälle sind grün. `record-store` steht deshalb nicht in `ports`; das Paar `satztabellen` und die
  Vorlage der Testumgebung bleiben für den Lauf nach der Korrektur. Träger ist
  [slice-398](../done/slice-398-erase-tenant-des-satzspeichers-umsetzen.md).
- Referenzanwendung: `RegistryStoreTestTypes` und die Testtypen des PDS-Falls liegen unter `src/test/`; der
  Quellsatz `durchstich` sieht die Ausgabe von `test`.
- Durchstich: `PostgresPolicyDataSourceDurchstichTest` fällt weg.

**Matrix der Zusagen:**

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Vertragsfälle je Port | Bericht nennt die Ports aus `ports`, je Port die Menge des Fake-Laufs | `SPEC-542` Anm. 10 Nr. 2 | Lauf der Einheit |
| Fall greift am Adapter | je neuer Port wird ein Vertragsfall rot, wenn der Adapter die Zusage bricht | Nr. 1 b) | Mutation je Port |
| Veraltete Version | `update`/`delete` mit Version unter der gespeicherten ist `false`, `find` liefert den Stand unverändert | `PERS-CT-04` | Mutation `>=` |
| DDL als Fixture | jedes Paar mit Ableitung in `make test` und Generator-Einheit | Nr. 8 | `DdlFixtureTest`, Generator |
| Snapshot gegen den Core | Snapshot außer `version` gleich Typregistratur; Ableitung gleich `schema.yaml` | Nr. 8 a) | Mutation an Testtyp und Kopie |

**Benannt statt gebaut:** die Vertragsfälle von `record-store` (Befund oben, `slice-398`), die Systemfälle und der
Eintrag unter „Umgestellte Adapter“ (`slice-399`); die Persistenz bleibt unter „Teilweise umgestellte Adapter“. Lücke
`audit-log` (§6): Die Sequenznummer des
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
- Snapshot nach dem Review (F-1), Mutationen ohne Spur in `schema.yaml`, ein Lauf von `make test` je Probe in einem
  Wegwerf-Arbeitsbaum auf f6bf036e3, rot auf JDK 21 und 25 allein im Snapshot-Fall, die Fälle über `schema.yaml` blieben
  grün: `@Size(max = 1)` → `max = 2` an `glyph` von `RegistryStoreTestTypes` → Referenzschema-Snapshot;
  `List<String>` → `List<Long>` an `labels` (`elementType`) und `@Size(max = 50)` an `name` von
  `PolicyDatenTestTypes` in einem Lauf → beide Snapshot-Fälle.
- Der erste Lauf des Testkits zeigte, dass `HISTORY_NOT_WRITTEN_ON_UPDATE` und `HISTORY_KEEPS_LATEST_ONLY` den
  ergänzten Schritt rot färbten; der Schritt prüft deshalb allein den Stand, nicht die Zahl der Versionen, und die
  Sollmenge von `ContractViolationTest` bleibt.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-387` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next` (zu groß): Vertragsfälle, Paare und Snapshot-Fall passen nicht in einen Lauf.
- `in-progress` → `open` (blockiert): Ein Vertragsfall scheitert am Hauptcode des Adapters; der Befund bekommt einen
  Träger in `open/`, der Fall bleibt bis dahin außerhalb von `ports`.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Stempel der Persistenz sind gültig, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- Rückführung „zu groß“ eingetreten (Lauf, 2026-12-11, vor dem Code der Systemfälle; §3 „Plan des Laufs“): Die
  Systemfälle sind aus diesem Slice genommen. Ausgang: eingetreten, Träger ist
  [slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Befund `record-store` (§3): `eraseTenant` setzt `SPEC-446` Nr. 3 i) nicht um. Ausgang: eingetreten, Träger ist
  [slice-398](../done/slice-398-erase-tenant-des-satzspeichers-umsetzen.md).
- Ein Systemfall braucht Worker oder Prozess des Core; die Einheit wird lang, weil sie je Fall eine Datenbank anlegt.
  Ausgang: entfallen für diesen Slice, beide Risiken stehen in §6 von `slice-399`.
- Ein Fall flackert unter der Last mehrerer paralleler Einheiten. Ausgang: entfallen, alle Läufe der Closure grün (§7).
- Lücke im Testkit, `object-store`: Kein Vertragsfall ändert ein Objekt mit veralteter Version; im Lauf von `slice-387`
  blieb die Versionsprüfung `>=` beim Ändern grün. Gilt für jeden Adapter des Ports. Im Lauf geschlossen: `PERS-CT-04`
  prüft `update` und `delete` mit einer Version unter der gespeicherten (§3). Ausgang: entfallen.
- Lücke im Testkit, `audit-log`: Kein Vertragsfall prüft die Sequenznummer des Logs; im Lauf von `slice-387` blieb die
  Sequenz `+ 2` grün. Gilt für jeden Adapter des Ports. Im Lauf geprüft: Die Sequenznummer ist über keinen Port
  sichtbar, die Mutation ist für den Port gleichwertig (§3, „Benannt statt gebaut“). Ausgang: entfallen.

## 7. Closure-Notiz

- **Was hat funktioniert:** `unit-of-work` und `policy-data-source` liefen im Rahmen der Integrationsstufe ohne Umbau;
  je Port und für den Snapshot machte eine Mutation einen Fall rot (§3).
- **Was ging anders als geplant:** Rückführung „zu groß“ vor dem Code; die Systemfälle trägt
  [slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md), der Befund `eraseTenant` von `record-store`
  [slice-398](../done/slice-398-erase-tenant-des-satzspeichers-umsetzen.md) (§6).
- **Doku-Update:** [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md).
- **Review:** [Review](../../../reviews/2026-12-12-slice-397-review.md), Merge-blockierend wegen F-1 (MEDIUM),
  behoben; F-2 bis F-4 (LOW) behoben; F-5 und F-6 (INFO). Finding-Klassen: Snapshot-Feld ohne Bindung an
  `schema.yaml` · Kommentar sagt mehr als der Code · Plan-Rest nach Teilung (zweites Auftreten) · Injektion an anderer
  Stelle als der Vertrag des Testkits.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-397-verifikation.md), bestätigt; V-1 und V-2
  (LOW, ohne Auflage).
- **Belege mit Commit:** Auf `4a9e76d7e`, der `main` enthält (Merge „Bereits aktuell“), lief `make gates` (Exit 0,
  ohne neue Stempel); danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang `make durchstich` (Exit 0, 422 Fälle, 637 s),
  `make durchstich-keycloak` (Exit 0, 13 Fälle, 65 s), `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 56 s) und
  `make integration-test` (Exit 0, 4 Einheiten `PASS`, `integration-blf-archive-postgresql-jdk21` per Stichprobe,
  40 s), je ohne Fehlschlag. `make stempel-check` danach grün, ohne Integrations- oder Generator-Einheit ohne gültigen
  Stempel; kein Stempel geändert. Danach ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:** „zu groß“ **eingetreten**, Träger slice-399; Befund `record-store` **eingetreten**, Träger
  slice-398; „Worker und Laufzeit“ **entfallen** (in slice-399); „Flackern unter Last“ **entfallen**, alle Läufe grün;
  „Lücke `object-store`“ und „Lücke `audit-log`“ **entfallen**.
- **Lerneintrag (geschärfte Regel, benannt):** Eine Teilung ändert mehr als DoD und §1: Jede Zeile von §1 bis §6
  wird gegen den verbleibenden Umfang gelesen, sonst nennt der Plan Fälle und Proben, die ein anderer Slice trägt
  (F-4, zweites Auftreten nach slice-387). Ein Snapshot-Vergleich bindet nur die Felder, die er gegen eine Quelle hält;
  der Fall hält jetzt jedes Feld außer `version` gegen die Typregistratur (F-1).
- **Beobachtungs-Register:** F-4 als Vorgang zu `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge`
  (5×, [Beobachtung](../observations/BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge/observation.md));
  keine neue Beobachtung.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
