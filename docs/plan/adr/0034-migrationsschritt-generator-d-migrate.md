# ADR-0034: Migrationsschritt der Referenzanwendung: d-migrate erzeugt die Schema-Skripte

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0035](0035-migrationsschritt-runner-flyway.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)

**Schärft:** [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)

## Kontext

Das Framework leitet nur die Schemadatei ab und führt nie DDL aus
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)); wie eine Anwendung ihr Schema aktuell hält, bestimmt
sie selbst. Die Referenzanwendung des Projekts
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)), hält es mit einem
einfachen Migrationsschritt aktuell: Im Build entsteht aus der Schemadatei ein Skript je Stand, vor dem Start der
Anwendung wendet ein Runner die Skripte an
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)). Diese ADR wählt den
Generator, der die Skripte im Build erzeugt, und hält fest, wo seine Grenzen liegen. Sie gilt nur der Referenzanwendung:
Wer das Framework einsetzt, wählt seinen Generator selbst.

Der Generator ist d-migrate. Zitiert ist d-migrate am Tag `v1.16.1` nach seinem Anwenderhandbuch (im Folgenden AH), den
Regeln seiner DDL-Erzeugung (im Folgenden DDL) und seinem Quelltext; seine Grenzen sind Grenzen dieser Bestückung, nicht
des Frameworks.

Der Adapter führt die Werteliste eines Aufzählungstyps als `text` mit einem benannten CHECK `ck_<spalte>`
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md) Teilentscheidung 2). d-migrate leistet das für einen
benannten CHECK: Eine geänderte Liste ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` unter seinem Namen (DDL §3.6
„Wertevorrat einer Spalte: Spaltenänderung oder Constraint“; P1). Das gilt für einen CHECK, der als Constraint der
Schemadatei steht, und für eine Inline-`enum` mit `values_constraint` (P10). Eine Inline-`enum` ohne diesen Namen
blockiert bei geänderter Werteliste Datei gegen Datei mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit 8), denn die Datei
des Ausgangsstands kennt den Namen nicht, den PostgreSQL dem CHECK gibt (`PostgresEnumCheckUpName.kt`; P8).

`schema migrate` erzeugt die Erweiterung einer `decimal`-Spalte, bei der `scale` und `precision − scale` nicht kleiner
werden, als `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; jede andere Änderung von `precision` oder `scale` endet
mit Exit 8 (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`; P5). Ungequotete Werte, die YAML 1.1 als Wahrheitswert
oder Zahl liest, brechen das Lesen mit Exit 7 ab (AH 3.1; P8).

Die Bestückung pinnt 1.16.1, als Image der JVM (Manifest-Liste)
`ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08`
([`SPEC-261`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)). Die Schemadatei führt
eine Werteliste als `text` mit eigenem CHECK `ck_<spalte>` und nicht als Inline-`enum`. Proben mit diesem Image am
2026-11-28 belegen das Verhalten Datei gegen Datei; Image, Ablage und Umfang jeder Probe stehen unter „Belege“ am Ende
dieses Abschnitts, und jede Aussage über das Verhalten von d-migrate nennt ihren Beleg (P1, P3, P5 und P7 bis P10 oder
eine Stelle des Quelltexts bzw. der Dokumentation am Tag `v1.16.1`); was nicht belegt ist, steht als nicht belegt.

Entscheidungsdruck: Der Generator läuft im Build und gehört nicht in das Image des Migrationsschritts. Jede Form des
Releases von d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter den Oracle Free Use Terms and Conditions, die
nicht in der Lizenzpolicy stehen; als Bestandteil eines Images des Builds unterläge er ihr
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Mit 1.16.1 endet jede Verengung von
`@Decimal` und jede neue oder kleinere Textlänge ohne Overlay mit Exit 8 (P5), und eine Inline-`enum` ohne
`values_constraint` blockiert bei geänderter Werteliste (P8). Die Grenzen wandern mit der Version des Werkzeugs;
deshalb stehen sie hier und nicht im Framework.

**Belege.** Quelltext und Dokumentation sind am Tag `v1.16.1` des Repositorys von d-migrate gelesen (`git show
v1.16.1:<pfad>`); eine Stelle ist mit Datei, Abschnitt oder Funktion benannt. AH ist
`v1.16.1:docs/user/anwenderhandbuch.md`, DDL ist `v1.16.1:spec/ddl-generation-rules.md` (§3.6, Abschnitt „Wertevorrat
einer Spalte“), CLI ist `v1.16.1:spec/cli-spec.md`; der Erzeuger der Differenz liegt unter
`v1.16.1:adapters/driven/driver-postgresql/src/main/kotlin/dev/dmigrate/driver/postgresql/`
(`PostgresDiffSqlBuilders.kt`, `PostgresDiffDdlGenerator.kt`, `PostgresDiffTableOps.kt`,
`PostgresEnumCheckUpName.kt`, `PostgresDiffRenderContext.kt`), die Prüfregeln für Spalten und Tabellen unter
`v1.16.1:hexagon/core/src/main/kotlin/dev/dmigrate/core/validation/`. Die Proben liegen unter
[`belege/0034/`](belege/0034/README.md), je Probe ein Verzeichnis mit den Skripten (`dm.sh`, `run.sh`), den Eingaben,
dem Protokoll und den Ausgaben, die dieser Abschnitt nennt; was ein Skript neu erzeugt und kein Text zitiert, liegt
nicht bei. PostgreSQL ist
`postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` (18.7) in einem internen
Docker-Netz ohne Zugang nach außen; die Läufe Datei gegen Datei haben kein Netz.

| Beleg | Image von d-migrate (Form) | Gegenstelle | Unterverzeichnis | Was die Probe zeigt |
|---|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08` (JVM) | keine | [`belege/0034/p1-datei-gegen-datei-1.16.1/`](belege/0034/p1-datei-gegen-datei-1.16.1/) | Datei gegen Datei: Anfangsstand mit `schema generate --deterministic` (`in/V1.sql`, Kopfzeile „Generated by d-migrate 1.16.1“); geänderte Werteliste von `ck_a_state` in einer von zwei Tabellen mit diesem Namen ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` nur dort (`in/V2.sql`), der Rückweg das Spiegelbild (`in/V3.sql`, Rücknahme-Skript `in/R2.sql`), `V2` und `V3` mit `destructiveCount` 0; die Berichte `V2` bis `V4` mit `planHasImplicitCommitDdl: false`, in keinem Skript `NOT VALID` und `BEGIN`; umgeordnete Liste 0 Anweisungen (`in/Vrev.sql`); eine neue Tabelle mit einem dritten `ck_a_state` und eine neue Spalte mit CHECK (`in/V4.sql`); `V2` zweimal erzeugt byte-gleich, eine entfernte Spalte ohne `--allow-destructive` Exit 8, mit ihr Exit 0 (`gen.out`, `in/V5.sql`); Aufrufe in `run.sh`, das `gen.out` und jede abgelegte Datei byte-gleich erzeugt (`V3` und `V4` mit `--generate-rollback`); `R2.sql` trägt `"createdByVersion":"1.16.1"` und `"fingerprintAlgorithm":"schema-fingerprint-v25"` |
| P3 | wie P1 | keine | [`belege/0034/p3-namen-1.16.1/`](belege/0034/p3-namen-1.16.1/) | `--version` meldet `d-migrate version 1.16.1`. Namen mit 72 und 75 Byte: `schema validate` und `schema generate` enden mit Exit 0, ohne Warnung, ungekürzt (`in/long.sql`); `schema migrate --deterministic` endet mit „no such option --deterministic“ (`run.sh`, `run.out`) |
| P5 | wie P1 | keine | [`belege/0034/p5-typaenderung-1.16.1/`](belege/0034/p5-typaenderung-1.16.1/) | Spalte `decimal` (12, 4) nach (14, 4) und nach (14, 6): Exit 0 mit `ALTER COLUMN … TYPE DECIMAL(14,4)` bzw. `DECIMAL(14,6)` ohne `USING`; mit `--generate-rollback` für (14, 4) ein Rücknahme-Skript mit `TYPE DECIMAL(12,4)` und `downBlocked: false` (`in/V_d1_dw_rb.down.sql`); nach (10, 4), (12, 2) und (12, 6) sowie die Verengung (14, 4) nach (12, 4) und (14, 6) nach (12, 4): Exit 8 mit `PG_USING_OVERLAY_MISSING` (`in/V_dw_d1.report.yaml`). Text: `max_length` 64 nach 128 und der Wegfall der Länge ergeben `ALTER COLUMN … TYPE VARCHAR(128)` bzw. `TYPE TEXT` mit Exit 0 und `planFullyRollbackable: true`, das Rücknahme-Skript der Erweiterung verengt wieder auf 64 (`in/V_t1_tw_rb.down.sql`); 64 nach 32, ein Text ohne Länge nach 64 und die Rücknahme des Release (128 nach 64) enden mit Exit 8 und `PG_USING_OVERLAY_MISSING`. Aufrufe und Ergebnis: `run.sh`, `run.out`; die Eingaben `in/dp.yaml`, `in/ds.yaml` und `in/dsw.yaml` unterscheiden sich von `in/d1.yaml` nur in `a_amount`, und `destructiveCount` ist in jedem Fall 0 (`run.out`) |
| P7 | wie P1 | GitHub und `ghcr.io` | [`belege/0034/p7-release-metadaten-1.16.1/`](belege/0034/p7-release-metadaten-1.16.1/) | Abfrage am 2026-11-28 (`abfrage.out`): Release `v1.16.1` vom 2026-11-27 ohne Signaturdatei unter den Assets (nur `.sha256`-Dateien); die Attestations-API von GitHub kennt den Digest nicht (404), kein cosign-Tag `sha256-<digest>.sig`; der Index führt neben dem Manifest für `linux/amd64` ein `attestation-manifest` mit einer unsignierten SLSA-Provenienz (`application/vnd.in-toto+json`, `https://slsa.dev/provenance/v1`); SHA-256 von `THIRD-PARTY-NOTICES.md` `ea4590a9…876c7`; `oracleJdbcVersion=23.26.3.0.0` (`gradle.properties` am Tag `v1.16.1`); Aufruf `run.sh` (`abfrage.py`) |
| P8 | wie P1 | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p8-inline-enum-1.16.1/`](belege/0034/p8-inline-enum-1.16.1/) | Lauf am 2026-11-28, `--version` meldet `d-migrate version 1.16.1` (`run.out` Z. 2). Schemadatei mit zwei Tabellen, je mit einer Spalte `a_state` als `type: enum` mit `values` in Anführungszeichen (`in/e1.yaml`): `schema generate` legt je Spalte einen unbenannten CHECK an (`in/V1.sql`), PostgreSQL nennt ihn `obj_account_a_state_check` (Z. 41). Ein zusätzlicher Wert (`in/e2.yaml`) endet Datei gegen Datei mit Exit 8, `destructiveCount` 0, der Diagnose `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` und ohne Skript (Z. 19 bis 23, `in/V2.report.yaml`); mit `--generate-rollback` Exit 8 mit `downBlocked: true` und zusätzlich `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Z. 24 bis 28, `in/V2g.report.yaml`); der entfernte Wert endet ebenso mit Exit 8 (Z. 29 bis 33), die Umordnung (`in/e2r.yaml`) mit Exit 0 und 0 Anweisungen (Z. 34 bis 36). Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen (Exit 1, Z. 43 bis 60), `schema migrate --target db:` plant mit beiden Rollen 0 Anweisungen (Z. 61 bis 63 und 82 bis 84); `V2` und `V3` entstehen nicht, ihre Anwendung endet mit Exit 2 (Z. 85 bis 87 und 110 bis 114). Ungequotete Werte `[OFF, ON]` (`in/e1-ungequotet.yaml`): `schema validate` und `schema generate` enden mit Exit 7 (`ungequotet.out`). |
| P9 | wie P1 | keine | [`belege/0034/p9-konfiguration-und-bericht-1.16.1/`](belege/0034/p9-konfiguration-und-bericht-1.16.1/) | Datei gegen Datei, ohne Netz (`run.sh`, `run.out`). Eine `.d-migrate.yaml` mit `default_schema: app` im Arbeitsverzeichnis wirkt ohne `--config` (`CREATE TABLE "app"."select"`, Exit 0); `--config` mit einer Datei mit dem Inhalt `{}` und `D_MIGRATE_CONFIG` mit derselben Datei heben sie auf (`CREATE TABLE "select"`); eine leere Datei als `--config` endet mit Exit 7 (`top-level YAML must be a mapping`). `schema migrate` Datei gegen Datei: eine neue Tabelle ergibt `summary.operationsTotal` 1 und `summary.statementsTotal` 1; ein Plan mit entfallener Tabelle ohne `--allow-destructive` endet mit Exit 8, `blockers[].reason` `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit gehashter `operationIds` und `diagnostics: []`. `schema generate` mit `precision` 0 endet mit Exit 3 (`E010`) und `schema generate` ohne `precision` mit Exit 7, beide ohne Berichtsdatei; `schema migrate` mit `precision` 0 endet mit Exit 3 und schreibt einen Bericht (`status: validation_failed`). `schema generate` nennt den Fremdschlüssel `fk_<Tabelle>_<Spalte>`, `schema migrate` legt eine neue Tabelle mit unbenanntem `REFERENCES` an |
| P10 | wie P1 | PostgreSQL 18.7, lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p10-values-constraint-1.16.1/`](belege/0034/p10-values-constraint-1.16.1/) | Eine Inline-`enum` mit `values_constraint: ck_a_state` (`in/e1.yaml`, zwei Tabellen mit demselben Namen): `schema generate` schreibt `TEXT CONSTRAINT "ck_a_state" CHECK (… IN (…))` (`in/V1.sql`). Ein zusätzlicher Wert (`in/e2.yaml`) ergibt Datei gegen Datei `DROP CONSTRAINT IF EXISTS` und `ADD CONSTRAINT` unter dem Namen, Exit 0, mit `--generate-rollback` ein Rücknahme-Skript mit `downBlocked: false` (`in/V2.sql`, `in/R2.sql`); der entfernte Wert ebenso (`in/V3.sql`), die Umordnung 0 Anweisungen, ein anderer Name `DROP` und `ADD` unter dem neuen Namen (`in/Vn.sql`). `schema validate` mit leerem Namen endet mit `E126` (Exit 3); mit `values_constraint` an einer Textspalte endet es mit Exit 0, ohne `E126`. Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen, `DIFFERENT` (Exit 1), auch unmittelbar nach `V1` und nach `V2`; `schema migrate --target db:` plant 0 Anweisungen. `V3` scheitert mit einer Zeile `LOCKED` in seiner Transaktion (Exit 3) und gelingt nach dem Löschen der Zeile (`run.sh`, `run.out`) |

Nicht als Probe abgelegt ist das Verhalten eines benannten Typs (`custom_types`; Option C der zweiten Teilentscheidung
von [ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)); dafür stehen Quelltext und Dokumentation am Tag
`v1.16.1`. Die Inline-`enum` ohne Namen belegt P8, die mit `values_constraint` P10.

**Belege der Festlegungen.**
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung) legt fest, was der
Migrationsschritt mit d-migrate 1.16.1 tut; wofür sich die Bestückung auf das Verhalten von d-migrate stützt, zeigt die
Tabelle, mit Fundstelle am Tag `v1.16.1` oder Probe. Eine Zeile mit „nicht abgelegt“ als Probe ist eine Aussage der
Dokumentation oder des Quelltexts, die keine abgelegte Probe prüft.

| Aussage über d-migrate 1.16.1 | Beleg am Tag `v1.16.1` | Probe |
|---|---|---|
| Aufruf des Anfangsstands (`schema generate` mit `--source`, `--target`, `--output`, `--report`, `--deterministic`) und jedes Folgestands (`schema migrate` mit `--source`, `--target file:`, `--dialect`, `--output`, `--report`, `--report-format`, `--allow-destructive`); `--deterministic` nur bei `schema generate` | CLI, Optionstabellen von `schema generate` und `schema migrate`; AH 3.2; AH A.4 | P1, P3 |
| Vorrang der Konfiguration: `--config` vor `D_MIGRATE_CONFIG` vor `.d-migrate.yaml`; eine Datei mit `{}` hebt die Konfiguration des Arbeitsverzeichnisses auf; eine leere Datei endet mit Exit 7 | CLI, Optionstabelle und Prioritäten | P9 (A bis D) |
| Exit-Codes: `0` Erfolg; `3`, `7`, `8` blockiert; `1`, `2`, `4`, `5`, `6`, `130` Fehler; `skipped_objects` ergibt Exit 8 | AH Anhang B; CLI §2; CLI §2.1 | P1 (`V5`), P9 (F bis I) |
| Der Bericht trägt aus `summary` des Plans `statementsTotal`, `destructiveCount`, `planFullyRollbackable`, `blockers[].reason` und Diagnosen; `schema generate` schreibt bei Exit 3 und 7 keinen Bericht | AH 3.5; `planFullyRollbackable` meint nur, dass die Anweisungen transaktional laufen: AH 3.14 | P9 (E bis I) |
| Typänderungen ohne Overlay: `text` ohne Verengung, ganzzahlige Erweiterung, Erweiterung eines `decimal` ohne Verlust; jede andere endet mit `PG_USING_OVERLAY_MISSING` | DDL §3.6; `PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast` | P5 |
| `precision` und `scale` eines `decimal`: fehlt eine, Exit 7; `E010` bei `precision` kleiner oder gleich 0 und `scale` kleiner 0 | CLI §4.2; `SchemaColumnValidationRules.kt` | P9 (G, H) |
| Tabelle ohne Primärschlüssel nur als Warnung `E008` | `SchemaStructureValidationRules.kt` | nicht abgelegt |
| Namen unverändert und ohne Prüfung der Länge; Name eines Fremdschlüssels `fk_<Tabelle>_<Spalte>` bei `schema generate`, unbenannt bei `schema migrate` | DDL, Beispiel (`fk_orders_customer_id`, `fk_orders_product`) | P3, P9 (K) |
| Bezeichner in Anführungszeichen und unqualifiziert | DDL §2.4 | P9 (A, B), P1 |
| Support-Objekte mit dem Präfix `dmg_` | CLI (`E124`) | nicht abgelegt |
| CHECK ohne `NOT VALID`, `planRequiresExclusiveAccess` im Bericht | `PostgresDiffRenderContext.kt` | P1, P9 (E) |
| Werteliste als Textspalte mit eigenem CHECK: `DROP CONSTRAINT` und `ADD CONSTRAINT`, gleicher Wertevorrat in anderer Schreibweise keine Änderung | DDL, „Wertevorrat einer Spalte“; AH 3.14; `EnumCheckFolding.kt` | P1 |
| Eine Inline-`enum` mit `values_constraint` erzeugt `CONSTRAINT <name> CHECK`; eine geänderte Werteliste oder ein anderer Name löst den alten CHECK unter dem Namen, Datei gegen Datei | DDL, „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“; AH 3.14 | P10 |
| Eine Inline-`enum` mit geänderter Werteliste endet Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` | DDL, „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“; `PostgresEnumCheckUpName.kt`; `PostgresDiffTableOps.kt`; AH 3.14 | P8 |
| Ungequotete Werte, die YAML 1.1 als Wahrheitswert oder Zahl liest, brechen das Lesen mit Exit 7 ab | AH 3.1; `v1.16.1:spec/schema-reference.md`, „Textwerte in YAML“ | P8 (`ungequotet.out`) |
| Jede Änderung der Werte eines benannten Typs endet mit Exit 8 | `PostgresDiffDdlGenerator.kt` (`AlterCustomType`) | nicht abgelegt |
| Nur Anweisungen in einer Transaktion ohne `--pg-concurrent-indexes` | AH 3.5; `PostgresDiffRenderContext.kt` | P1 (`planHasImplicitCommitDdl: false`) |
| Release und Image ohne Signatur und Attestierung; Index mit unsignierter SLSA-Provenienz | Release `v1.16.1` bei GitHub; Index von `ghcr.io/pt9912/d-migrate` | P7 |
| Digest der Manifest-Liste des Tags `1.16.1`, abgefragt am 2026-11-28: `sha256:b6fb10d2…9cb08`, gleich dem Pin | Registry `ghcr.io` | P7 (Tag und Index) |
| Veröffentlichung von 1.16.1 am 2026-11-27 | Release (`published_at`) | P7 |
| d-migrate führt in jeder Form `ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions | `THIRD-PARTY-NOTICES.md`, SHA-256 `ea4590a9…876c7`; `gradle.properties` | P7 |

Nicht belegt ist, dass `schema migrate --target db:` den alten CHECK einer Inline-`enum` unter seinem Katalognamen löst
(kein abgelegter Lauf; AH 3.14 sagt es), und das Verhalten von d-migrate in einer anderen Form als dem Image der JVM
(die Native-Variante und das Fat JAR liefen nicht). Der Migrationsschritt nutzt `schema migrate` nur Datei gegen Datei.

## Entscheidung

Wir wählen **d-migrate 1.16.1 als Generator des Migrationsschritts der Referenzanwendung, als Image der JVM per Digest,
das im Build aus der Schemadatei die Skripte für den Dialekt PostgreSQL erzeugt**. Die Werte der Bestückung stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung), der Pin in
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung).

Den Anfangsstand erzeugt `schema generate --deterministic`, jeden weiteren Stand `schema migrate` mit
`--report-format yaml` gegen die Schemadatei des Ausgangsstands; `schema migrate` kennt `--deterministic` nicht (P3).
Weil d-migrate die Byte-Gleichheit nur für `schema generate` mit `--deterministic` zusagt (AH 3.2), ist sie für
`schema migrate` nicht zugesagt. Das Image des Migrationsschritts enthält d-migrate nicht und damit keinen
Oracle-Treiber; seine einzige Treiberabhängigkeit ist der JDBC-Treiber von PostgreSQL.

**Aufzählungstyp.** Die Schemadatei führt eine Werteliste als `text` mit `ck_<spalte>` und nicht als Inline-`enum`: Mit
dieser Form erzeugt d-migrate jede Änderung der Liste Datei gegen Datei (P1). Die zweite Frage unten zeigt, warum die
anderen Formen des Formats mit d-migrate nicht tragen.

**Typänderungen.** `schema migrate` erzeugt ohne Overlay die Typänderung einer Spalte nur für `text` ohne neue oder
kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`, bei der `scale` und
`precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`; P5). Alles andere endet
mit Exit 8 (`PG_USING_OVERLAY_MISSING`), und der Build endet ohne Skript. Für die Erweiterung einer Textlänge oder eines
`decimal` erzeugt d-migrate ein Rücknahme-Skript mit `planFullyRollbackable: true`, das die Länge bzw. `precision` oder
`scale` wieder verengt und blockiert ist (P5); die Referenzanwendung nimmt keine Änderung zurück und führt kein
Rücknahme-Skript aus, sie korrigiert vorwärts.

**Lieferkette.** Das Release `v1.16.1` von d-migrate trägt keine Signatur: keine Signaturdatei unter den Assets, keine
Attestierung bei GitHub und keine cosign-Tags am Digest. Der Index des Images führt eine unsignierte SLSA-Provenienz
von BuildKit; sie ist keine Signatur und sichert nicht gegen ein beim Erstbezug kompromittiertes Image (P7). Die
erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft; der Generator hat im Build weder eine
Verbindung zu einer Datenbank noch zum Netz.

## Verglichene Alternativen

Frage 1: Welcher Generator erzeugt die Skripte des Migrationsschritts? Grundlage sind das Format der Schemadatei
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)) und die Proben P1 bis P10.

| Option | Pro | Contra |
|---|---|---|
| **A — d-migrate 1.16.1 (gewählt)** | Liest das neutrale Format der Schemadatei selbst, ohne Übersetzung; erzeugt Datei gegen Datei Skripte und Berichte mit Umfang, destruktiven Operationen und Transaktionalität | Junge Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.16.1 am 2026-11-27); der Autor ist nach dem Namen des Repository-Eigentümers derselbe wie der dieses Projekts (Bus-Faktor, Interessenkonflikt); Release ohne Signatur (P7); jede Form enthält `ojdbc11`; Grenzen bei Typänderungen und der Inline-`enum` (P5, P8, P10); die Byte-Gleichheit sagt es nur für `schema generate --deterministic` zu (P3) |
| B — Eigener Generator in der Referenzanwendung | Keine Fremdabhängigkeit; die Grenzen liegen in eigener Hand | Wir bauen und warten Planung, Differenz, DDL und Risikoklassifikation selbst; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| C — Handgeschriebene Skripte im Format von Flyway oder Liquibase | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht den Typen und nicht der Schemadatei; kein Plan mit Risikoklassifikation; die Referenz zeigte das Ableiten der Schemadatei ohne Verwendung |

Frage 2: Trägt d-migrate die Form der Werteliste, die der Adapter ableitet
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md) Teilentscheidung 2)? Die Tabelle bewertet nicht die Wahl
des Frameworks, sondern wie d-migrate mit den Formen des Formats umgeht; die Optionen tragen die Buchstaben der
Teilentscheidung.

| Form in der Schemadatei | Verhalten von d-migrate 1.16.1 | Folge für die Bestückung |
|---|---|---|
| **A — `text` mit benanntem CHECK `ck_<spalte>` (Form des Adapters)** | Eine geänderte Liste ergibt Datei gegen Datei `DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, `destructiveCount` 0, auch mit demselben Namen in zwei Tabellen (P1) | Gewählt; das Anlegen eines CHECK prüft jede Zeile und hält die Sperre `ACCESS EXCLUSIVE`, d-migrate erzeugt kein `NOT VALID` (P1) |
| B — `type: enum` mit `values` (Inline), ohne Namen des CHECK | Eine geänderte oder entfernte Liste endet Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`, ohne Skript (P8); ungequotete Werte wie `OFF` und `ON` brechen das Lesen mit Exit 7 ab (`ungequotet.out`) | Trägt nicht |
| C — benannter Typ (`custom_types`, `CREATE TYPE … AS ENUM`) | Jede Änderung der Werte endet mit Exit 8 (`AlterCustomType`; `PostgresDiffDdlGenerator.kt` rendert die Operation nicht); nicht als Probe abgelegt | Trägt nicht |
| E — `type: enum` mit `values` (Inline) und `values_constraint: ck_<spalte>` | Datei gegen Datei ohne Blockade, im Up, im Down und bei anderem Namen (P10) | Trägt, ist aber nicht die Form, die der Adapter ableitet |

## Konsequenzen

- Positiv: Das Image des Migrationsschritts enthält kein d-migrate und keinen Oracle-Treiber; seine einzige
  Treiberabhängigkeit ist der JDBC-Treiber von PostgreSQL. Der Generator läuft nur im Build, ohne Datenbank und ohne
  Netz.
- Positiv: d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in einer Transaktion
  laufen (AH 3.5; `PostgresDiffRenderContext.kt`; in P1 `planHasImplicitCommitDdl: false` in jedem Bericht von `schema
  migrate`). Scheitert ein Skript, hinterlässt es damit keinen Teilzustand.
- Negativ (Grenze der Bestückung): Eine geänderte Werteliste einer Inline-`enum` blockiert d-migrate Datei gegen Datei
  mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit 8, kein Skript), weil die Datei den Namen des alten CHECK nicht kennt
  (`PostgresEnumCheckUpName.kt`; P8). Die Schemadatei verwendet die Form ohne `values_constraint` deshalb nicht.
- Negativ: Ändert ein Skript die Werteliste eines `ENUM`, prüft PostgreSQL beim Anlegen des CHECK jede Zeile der
  Tabelle und hält dabei die Sperre `ACCESS EXCLUSIVE` (P1 der Ablage zu
  [ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)); d-migrate erzeugt kein `NOT VALID` (P1). Für die
  Dauer der Prüfung einer großen Tabelle sind Zugriffe auf sie blockiert.
- Negativ: d-migrate übernimmt Namen unverändert und prüft keine Namenslänge (P3); die Längen hält die Ableitung des
  Adapters ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
- Negativ (Grenze der Bestückung): Ohne Overlay erzeugt d-migrate die Typänderung einer Spalte nur für `text` ohne neue
  oder kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`, bei der `scale`
  und `precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`, Zweig `decimal`;
  `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; P5). Jede Verengung eines `decimal`, jede andere Änderung von
  `precision` oder `scale` und jede neue oder kleinere `max_length` endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`, P5);
  der Build erzeugt dann kein Skript.
- Negativ: Die Distribution der gepinnten Version enthält Apache Kerby (`kerby-asn1` 2.0.3) mit CVE-2026-57914; der
  Generator läuft allein im Build und liegt in keinem erzeugten Image. Nach dem Änderungsprotokoll des Herstellers
  entfällt die Bibliothek mit dem nächsten Release.
- Negativ: Die Skripte erzeugt ein Werkzeug ohne signiertes Release. Das Restrisiko steht in `THR-031`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); die Skripte sind lesbares SQL und
  werden im Pull Request geprüft.
- Folgepflicht: Wer den Generator der Referenz austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung);
  ein Wechsel der Version von d-migrate wiederholt die Proben P1, P3, P5 und P7 bis P10.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Pin-Prüfung der Referenzanwendung | Der Digest des Images von d-migrate gleicht dem Pin `REF_MIGRATION_GENERATOR_IMAGE` der Harness-Konfiguration; bei Abweichung bricht der Lauf mit Exit 2 ab, bevor das Artefakt verwendet wird ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung) Nr. 2) | Lauf der Referenzanwendung, kein Target des Frameworks |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein anderer Generator für die Referenz in Frage kommt: dann die Wahl der ersten Frage erneut bewerten (ein Wechsel
  ändert nur die Dokumentation der Referenzanwendung);
- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert oder für PostgreSQL eine
  Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes` gesetzt ist;
- d-migrate den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte ändert (Ersetzen unter seinem Namen,
  derselbe Wertevorrat in anderer Schreibweise, `NOT VALID`): dann die zweite Frage erneut bewerten, bei `NOT VALID`
  auch die Sperre beim Anlegen des CHECK;
- d-migrate eine geänderte Inline-`enum` Datei gegen Datei erzeugt, statt sie mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` zu
  blockieren ([d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)), und das Skript den alten CHECK löst: dann
  die zweite Frage und die Teilentscheidung 2 von [ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md) erneut
  bewerten;
- d-migrate eine neue oder kleinere `max_length` oder die Verengung eines `decimal` ohne Overlay erzeugt;
- die Referenzanwendung auf eine Version von d-migrate wechselt: dann die Proben P1, P3, P5 und P7 bis P10 mit dem neuen
  Image wiederholen;
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt (die
  unsignierte SLSA-Provenienz im Index des Images leistet das nicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
