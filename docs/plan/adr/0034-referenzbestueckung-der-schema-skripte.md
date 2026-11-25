# ADR-0034: Referenzbestückung der Schema-Skripte: d-migrate als Generator

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)

**Schärft:** [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)

## Kontext

Das Framework legt den Generator der Schema-Skripte nicht fest, sondern einen Vertrag, den jeder Generator erfüllt
([ADR-0028](0028-persistenzschema-und-schema-migration.md) Teilentscheidung 5,
[`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)); wie beim Runner
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)) trifft die Wahl des Werkzeugs nur die
Beispielimplementierung, die Referenzanwendung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)). Diese ADR wählt den
Generator der Referenzbestückung und hält fest, wo seine Grenzen liegen. Sie gilt nur der Referenzanwendung: Wer das
Framework einsetzt, wählt seinen Generator selbst, und jeder Generator, der `GEN-01` bis `GEN-10` besteht, ist
zulässig.

Der Generator der Referenzbestückung ist d-migrate. Zitiert ist d-migrate am Tag `v1.14.0` nach seinem
Anwenderhandbuch (im Folgenden AH), den Regeln seiner DDL-Erzeugung (im Folgenden DDL) und seinem Quelltext; seine
Grenzen sind Grenzen dieser Bestückung, nicht des Frameworks.

Das Framework führt die Werteliste eines Aufzählungstyps als `text` mit einem benannten CHECK `ck_<spalte>`
([ADR-0028](0028-persistenzschema-und-schema-migration.md) Teilentscheidung 2). d-migrate leistet das für einen
benannten CHECK: Eine geänderte Liste ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` unter seinem Namen, der Rückweg
das Spiegelbild (DDL §3.6 „Wertevorrat einer Spalte: Spaltenänderung oder Constraint“; P1). Das gilt für einen CHECK,
der als Constraint der Schemadatei steht, und für eine Inline-`enum` mit `values_constraint` (P10). Eine Inline-`enum`
ohne diesen Namen blockiert bei geänderter Werteliste Datei gegen Datei mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit
8), denn die Datei des Ausgangsstands kennt den Namen nicht, den PostgreSQL dem CHECK gibt
(`PostgresEnumCheckUpName.kt`; P8).

`schema migrate` erzeugt die Erweiterung einer `decimal`-Spalte, bei der `scale` und `precision − scale` nicht kleiner
werden, als `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; jede andere Änderung von `precision` oder `scale` endet
mit Exit 8 (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`; P5). `schema compare` wertet eine Werteliste als
`IN`-Liste und als `= ANY (ARRAY[…])` mit gleichem Wertevorrat als gleich (`RawTextFolding.kt`; P2). Der Leser für
PostgreSQL liest CHECKs je Tabelle aus `pg_constraint` (`PostgresTableMetadataQueries.kt`); gegen eine Datenbank mit
demselben Namen `ck_a_state` in zwei Tabellen liest `schema compare` je Tabelle ihren eigenen Ausdruck, und `schema
migrate --target db:` plant keine Anweisung (P2). Ungequotete Werte, die YAML 1.1 als Wahrheitswert oder Zahl liest,
brechen das Lesen mit Exit 7 ab (AH 3.1; P8). Das Rücknahme-Skript nennt die Version von d-migrate als erzeugende (P1:
`1.14.0`) und den Fingerabdruck-Tag `schema-fingerprint-v25` (P1, `R2.sql`).

Die Referenzbestückung pinnt 1.14.0, als Image der JVM (Manifest-Liste)
`ghcr.io/pt9912/d-migrate:1.14.0@sha256:844d5c475789934247959a23781e3eda437fcf3da6e0c4c47fd8829a9b6da162`
([`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Anm. 1). Die
Schemadatei führt eine Werteliste als `text` mit eigenem CHECK `ck_<spalte>` und nicht als Inline-`enum` (zweite
Teilentscheidung). Proben mit diesem Image am 2026-11-25 belegen das Verhalten Datei gegen Datei und im Vergleich
gegen eine Datenbank PostgreSQL 18; die Ausführung erzeugter Anweisungen dort belegt P4 mit den Skripten aus P1.
Image, Ablage und Umfang jeder Probe stehen unter „Belege“ am Ende dieses Abschnitts, und jede Aussage über das
Verhalten von d-migrate nennt ihren Beleg (P1 bis P10 oder eine Stelle des Quelltexts bzw. der Dokumentation am Tag
`v1.14.0`); was nicht belegt ist, steht als nicht belegt.

Entscheidungsdruck: Der Generator läuft im Build und gehört nicht ins Image der Schema-App. Jede Form des Releases von
d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter den Oracle Free Use Terms and Conditions, die nicht in der
Lizenzpolicy stehen
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 5); als
Bestandteil eines ausgelieferten Images unterläge er ihr
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Mit 1.14.0 endet jede Verengung von
`@Decimal` und jede neue oder kleinere Textlänge ohne Overlay mit Exit 8 (P5), und eine Inline-`enum` ohne
`values_constraint` blockiert bei geänderter Werteliste (P8). Die Grenzen wandern mit der Version des Werkzeugs;
deshalb stehen sie hier und nicht im Framework.

**Belege.** Quelltext und Dokumentation sind am Tag `v1.14.0` des Repositorys von d-migrate gelesen (`git show
v1.14.0:<pfad>`); eine Stelle ist mit Datei, Abschnitt oder Funktion benannt. AH ist
`v1.14.0:docs/user/anwenderhandbuch.md`, DDL ist `v1.14.0:spec/ddl-generation-rules.md` (§3.6, Abschnitt „Wertevorrat
einer Spalte“), CLI ist `v1.14.0:spec/cli-spec.md`; der Leser für PostgreSQL und der Erzeuger der Differenz liegen
unter `v1.14.0:adapters/driven/driver-postgresql/src/main/kotlin/dev/dmigrate/driver/postgresql/`
(`PostgresTableMetadataQueries.kt`, `PostgresDiffSqlBuilders.kt`, `PostgresDiffDdlGenerator.kt`,
`PostgresDiffTableOps.kt`, `PostgresEnumCheckUpName.kt`, `PostgresDiffRenderContext.kt`), die Regeln von `schema
compare` unter `v1.14.0:hexagon/` (`core/.../diff/RawTextFolding.kt`, `core/.../diff/ConstraintDiffContract.kt`,
`core/.../diff/EnumCheckFolding.kt`, `application/.../cli/commands/SchemaCompareSemantics.kt`) und die Prüfregeln für
Spalten und Tabellen unter `v1.14.0:hexagon/core/src/main/kotlin/dev/dmigrate/core/validation/`. Die Proben liegen
unter [`belege/0034/`](belege/0034/README.md), je Probe ein Verzeichnis mit den Skripten (`dm.sh`, `run.sh`), den
Eingaben, dem Protokoll und den Ausgaben, die dieser Abschnitt nennt; was ein Skript neu erzeugt und kein Text
zitiert, liegt nicht bei. PostgreSQL ist
`postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` (18.7) in einem internen
Docker-Netz ohne Zugang nach außen; die Läufe Datei gegen Datei haben kein Netz.

| Beleg | Image von d-migrate (Form) | Gegenstelle | Unterverzeichnis | Was die Probe zeigt |
|---|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.14.0@sha256:844d5c475789934247959a23781e3eda437fcf3da6e0c4c47fd8829a9b6da162` (JVM) | keine | [`belege/0034/p1-datei-gegen-datei/`](belege/0034/p1-datei-gegen-datei/) | Datei gegen Datei: Anfangsstand mit `schema generate --deterministic` (`in/V1.sql`, Kopfzeile „Generated by d-migrate 1.14.0“); geänderte Werteliste von `ck_a_state` in einer von zwei Tabellen mit diesem Namen ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` nur dort (`in/V2.sql`), der Rückweg das Spiegelbild (`in/V3.sql`, Rücknahme-Skript `in/R2.sql`), `V2` und `V3` mit `destructiveCount` 0; die Berichte `V2` bis `V4` mit `planHasImplicitCommitDdl: false`, in keinem Skript `NOT VALID` und `BEGIN`; umgeordnete Liste 0 Anweisungen (`in/Vrev.sql`); eine neue Tabelle mit einem dritten `ck_a_state` und eine neue Spalte mit CHECK (`in/V4.sql`); `V2` zweimal erzeugt byte-gleich, eine entfernte Spalte ohne `--allow-destructive` Exit 8, mit ihr Exit 0 (`gen.out`, `in/V5.sql`); Aufrufe in `run.sh`, das `gen.out` und jede abgelegte Datei byte-gleich erzeugt (`V3` und `V4` mit `--generate-rollback`); `R2.sql` trägt `"createdByVersion":"1.14.0"` und `"fingerprintAlgorithm":"schema-fingerprint-v25"` |
| P2 | wie P1 | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p2-datenbank/`](belege/0034/p2-datenbank/) | Datenbank aus `in/V1.sql` mit `ck_a_state` in zwei Tabellen und einem CHECK-Namen mit 45 Byte; `--version` meldet `d-migrate version 1.14.0` (`run.out`). Beide Rollen sehen alle drei CHECKs; `schema compare` gegen die Schemadatei `in/s1.yaml` meldet mit beiden Rollen `IDENTICAL` (Exit 0), gegen eine Datei ohne CHECKs (`in/s1.verify.yaml`) die drei CHECKs als hinzugekommen, in der Form `(<spalte> = ANY (ARRAY['<wert>'::text, …]))` (Exit 1); `schema migrate --target db:` plant gegen die unveränderte Datenbank mit beiden Rollen 0 Anweisungen. Die Spalten der `ENUM` stehen als `text` ohne `max_length` in der Datei (`in/s1.yaml`) |
| P3 | wie P1 | keine | [`belege/0034/p3-namen/`](belege/0034/p3-namen/) | `--version` meldet `d-migrate version 1.14.0`. Namen mit 72 und 75 Byte: `schema validate` und `schema generate` enden mit Exit 0, ohne Warnung, ungekürzt (`in/long.sql`); `schema migrate --deterministic` endet mit „no such option --deterministic“ (`run.sh`, `run.out`) |
| P4 | `V1.sql`, `V2.sql` und `R2.sql` aus P1, erzeugt mit `ghcr.io/pt9912/d-migrate:1.14.0@sha256:844d5c475789934247959a23781e3eda437fcf3da6e0c4c47fd8829a9b6da162` (JVM); das Image von d-migrate läuft in P4 nicht, `run.sh` spielt die abgelegten Skripte ein | PostgreSQL 18.7 | [`belege/0034/p4-ruecknahme-postgresql/`](belege/0034/p4-ruecknahme-postgresql/) | Nach `V1` und `V2` und einer Zeile mit `LOCKED` scheitert das Rücknahme-Skript `R2.sql`, das die Werteliste verengt, in seiner Transaktion („violated by some row“, Exit 3); der CHECK bleibt mit der alten Liste und lautet im Katalog `CHECK ((a_state = ANY (ARRAY[…])))` (`run.sh`, `run.out`) |
| P5 | wie P1 | keine | [`belege/0034/p5-typaenderung/`](belege/0034/p5-typaenderung/) | Spalte `decimal` (12, 4) nach (14, 4) und nach (14, 6): Exit 0 mit `ALTER COLUMN … TYPE DECIMAL(14,4)` bzw. `DECIMAL(14,6)` ohne `USING`; mit `--generate-rollback` für (14, 4) ein Rücknahme-Skript mit `TYPE DECIMAL(12,4)` und `downBlocked: false` (`in/V_d1_dw_rb.down.sql`); nach (10, 4), (12, 2) und (12, 6) sowie die Verengung (14, 4) nach (12, 4) und (14, 6) nach (12, 4): Exit 8 mit `PG_USING_OVERLAY_MISSING` (`in/V_dw_d1.report.yaml`). Text: `max_length` 64 nach 128 und der Wegfall der Länge ergeben `ALTER COLUMN … TYPE VARCHAR(128)` bzw. `TYPE TEXT` mit Exit 0 und `planFullyRollbackable: true`, das Rücknahme-Skript der Erweiterung verengt wieder auf 64 (`in/V_t1_tw_rb.down.sql`); 64 nach 32, ein Text ohne Länge nach 64 und die Rücknahme des Release (128 nach 64) enden mit Exit 8 und `PG_USING_OVERLAY_MISSING`. Aufrufe und Ergebnis: `run.sh`, `run.out`; die Eingaben `in/dp.yaml`, `in/ds.yaml` und `in/dsw.yaml` unterscheiden sich von `in/d1.yaml` nur in `a_amount`, und `destructiveCount` ist in jedem Fall 0 (`run.out`) |
| P7 | wie P1 | GitHub und `ghcr.io` | [`belege/0034/p7-release-metadaten/`](belege/0034/p7-release-metadaten/) | Abfrage am 2026-11-25 (`abfrage.out`): Release `v1.14.0` vom 2026-11-25 ohne Signaturdatei unter den Assets (nur `.sha256`-Dateien); die Attestations-API von GitHub kennt den Digest nicht (404), kein cosign-Tag `sha256-<digest>.sig`; der Index führt neben dem Manifest für `linux/amd64` ein `attestation-manifest` mit einer unsignierten SLSA-Provenienz (`application/vnd.in-toto+json`, `https://slsa.dev/provenance/v1`); SHA-256 von `THIRD-PARTY-NOTICES.md` `ea4590a9…876c7`; `oracleJdbcVersion=23.26.3.0.0` (`gradle.properties` am Tag `v1.14.0`); Aufruf `run.sh` (`abfrage.py`) |
| P8 | wie P1 | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p8-inline-enum/`](belege/0034/p8-inline-enum/) | Lauf am 2026-11-25, `--version` meldet `d-migrate version 1.14.0` (`run.out` Z. 2). Schemadatei mit zwei Tabellen, je mit einer Spalte `a_state` als `type: enum` mit `values` in Anführungszeichen (`in/e1.yaml`): `schema generate` legt je Spalte einen unbenannten CHECK an (`in/V1.sql`), PostgreSQL nennt ihn `obj_account_a_state_check` (Z. 41). Ein zusätzlicher Wert (`in/e2.yaml`) endet Datei gegen Datei mit Exit 8, `destructiveCount` 0, der Diagnose `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` und ohne Skript (Z. 19 bis 23, `in/V2.report.yaml`); mit `--generate-rollback` Exit 8 mit `downBlocked: true` und zusätzlich `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Z. 24 bis 28, `in/V2g.report.yaml`); der entfernte Wert endet ebenso mit Exit 8 (Z. 29 bis 33), die Umordnung (`in/e2r.yaml`) mit Exit 0 und 0 Anweisungen (Z. 34 bis 36). Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen (Exit 1, Z. 43 bis 60), `schema migrate --target db:` plant mit beiden Rollen 0 Anweisungen (Z. 61 bis 63 und 82 bis 84); `V2` und `V3` entstehen nicht, ihre Anwendung endet mit Exit 2 (Z. 85 bis 87 und 110 bis 114). Ungequotete Werte `[OFF, ON]` (`in/e1-ungequotet.yaml`): `schema validate` und `schema generate` enden mit Exit 7 (`ungequotet.out`). |
| P9 | wie P1 | keine | [`belege/0034/p9-konfiguration-und-bericht/`](belege/0034/p9-konfiguration-und-bericht/) | Datei gegen Datei, ohne Netz (`run.sh`, `run.out`). Eine `.d-migrate.yaml` mit `default_schema: app` im Arbeitsverzeichnis wirkt ohne `--config` (`CREATE TABLE "app"."select"`, Exit 0); `--config` mit einer Datei mit dem Inhalt `{}` und `D_MIGRATE_CONFIG` mit derselben Datei heben sie auf (`CREATE TABLE "select"`); eine leere Datei als `--config` endet mit Exit 7 (`top-level YAML must be a mapping`). `schema migrate` Datei gegen Datei: eine neue Tabelle ergibt `summary.operationsTotal` 1 und `summary.statementsTotal` 1; ein Plan mit entfallener Tabelle ohne `--allow-destructive` endet mit Exit 8, `blockers[].reason` `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit gehashter `operationIds` und `diagnostics: []`. `schema generate` mit `precision` 0 endet mit Exit 3 (`E010`) und `schema generate` ohne `precision` mit Exit 7, beide ohne Berichtsdatei; `schema migrate` mit `precision` 0 endet mit Exit 3 und schreibt einen Bericht (`status: validation_failed`). `schema generate` nennt den Fremdschlüssel `fk_<Tabelle>_<Spalte>`, `schema migrate` legt eine neue Tabelle mit unbenanntem `REFERENCES` an |
| P10 | wie P1 | PostgreSQL 18.7, lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p10-values-constraint/`](belege/0034/p10-values-constraint/) | Eine Inline-`enum` mit `values_constraint: ck_a_state` (`in/e1.yaml`, zwei Tabellen mit demselben Namen): `schema generate` schreibt `TEXT CONSTRAINT "ck_a_state" CHECK (… IN (…))` (`in/V1.sql`). Ein zusätzlicher Wert (`in/e2.yaml`) ergibt Datei gegen Datei `DROP CONSTRAINT IF EXISTS` und `ADD CONSTRAINT` unter dem Namen, Exit 0, mit `--generate-rollback` ein Rücknahme-Skript mit `downBlocked: false` (`in/V2.sql`, `in/R2.sql`); der entfernte Wert ebenso (`in/V3.sql`), die Umordnung 0 Anweisungen, ein anderer Name `DROP` und `ADD` unter dem neuen Namen (`in/Vn.sql`). `schema validate` mit leerem Namen endet mit `E126` (Exit 3); mit `values_constraint` an einer Textspalte endet es mit Exit 0, ohne `E126`. Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen, `DIFFERENT` (Exit 1), auch unmittelbar nach `V1` und nach `V2`; `schema migrate --target db:` plant 0 Anweisungen. `V3` scheitert mit einer Zeile `LOCKED` in seiner Transaktion (Exit 3) und gelingt nach dem Löschen der Zeile (`run.sh`, `run.out`) |

Nicht als Probe abgelegt ist das Verhalten eines benannten Typs (`custom_types`) und der Katalogform mit dem Namen von
PostgreSQL (Optionen D und B der zweiten Teilentscheidung von
[ADR-0028](0028-persistenzschema-und-schema-migration.md)); dafür stehen Quelltext und Dokumentation am Tag `v1.14.0`.
Die Inline-`enum` ohne Namen belegt P8, die mit `values_constraint` P10.

**Belege der Festlegungen der Referenzbestückung.**
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) legt fest, was die
Bestückung mit d-migrate 1.14.0 tut; wofür die Festlegung sich auf das Verhalten von d-migrate stützt, zeigt die
Tabelle, mit Fundstelle am Tag `v1.14.0` oder Probe. Eine Zeile mit „Handbuch“ als einzigem Beleg ist eine Aussage des
Handbuchs, die keine abgelegte Probe prüft; die Vertragsfälle gegen die Bestückung
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 5) belegen, was sie
festlegen.

| Festlegung der Bestückung | Beleg am Tag `v1.14.0` | Probe |
|---|---|---|
| Aufruf von `initial` (`schema generate` mit `--source`, `--target`, `--output`, `--report`, `--deterministic`) und `diff` (`schema migrate` mit `--source`, `--target file:`, `--dialect`, `--output`, `--report`, `--report-format`, `--allow-destructive`); `--deterministic` nur bei `schema generate` (Nr. 2 a)) | CLI, Optionstabellen von `schema generate` und `schema migrate`; AH 3.2; AH A.4 | P1, P3 |
| Aufruf des Images mit `--user` bei eigener Persistenz (Nr. 2 a)) | AH 2.1 | Handbuch |
| Für Liquibase erzeugt d-migrate den Anfangsstand mit `export liquibase`, keinen Diff (Nr. 2 a)) | AH 3.11 | Handbuch |
| Vorrang der Konfiguration: `--config` vor `D_MIGRATE_CONFIG` vor `.d-migrate.yaml`; eine Datei mit `{}` hebt die Konfiguration des Arbeitsverzeichnisses auf; eine leere Datei endet mit Exit 7 (Nr. 2 a), `GEN-02`, `GEN-05`) | CLI, Optionstabelle und Prioritäten | P9 (A bis D) |
| Exit-Codes: `0` `PASS`; `3`, `7`, `8` `BLOCKED`; `1`, `2`, `4`, `5`, `6`, `130` `ERROR`; `skipped_objects` ergibt Exit 8 (Nr. 2 b)) | AH Anhang B; CLI §2; CLI §2.1 | P1 (`V5`), P9 (F bis I) |
| Bericht des Adapters aus `summary` des Plans: `statementsTotal` (nicht `operationsTotal`), `destructiveCount`, `planFullyRollbackable`, `blockers[].reason`, Diagnosen; Exit 3 und 7 bei `schema generate` ohne Bericht (Nr. 2 c)) | AH 3.5; `planFullyRollbackable` meint nur, dass die Anweisungen transaktional laufen: AH 3.14 | P9 (E bis I) |
| Das Rücknahme-Skript einer Erweiterung wird erzeugt, `planFullyRollbackable` ist `true`; die Rücknahme verengt und ist blockiert (Nr. 2 c) und d), `GEN-08`) | DDL §3.6 („Der Rückweg einer Erweiterung ist eine Verengung“) | P5 |
| Typänderungen ohne Overlay: `text` ohne Verengung, ganzzahlige Erweiterung, Erweiterung eines `decimal` ohne Verlust; jede andere endet mit `PG_USING_OVERLAY_MISSING` (Nr. 2 d)) | DDL §3.6; `PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast` | P5 |
| `precision` und `scale` eines `decimal`: fehlt eine, Exit 7; `E010` bei `precision` kleiner oder gleich 0 und `scale` kleiner 0 (Nr. 2 d)) | CLI §4.2; `SchemaColumnValidationRules.kt` | P9 (G, H) |
| Tabelle ohne Primärschlüssel nur als Warnung `E008` (Nr. 2 d)) | `SchemaStructureValidationRules.kt` | nicht abgelegt |
| Namen unverändert und ohne Prüfung der Länge; Name eines Fremdschlüssels `fk_<Tabelle>_<Spalte>` bei `schema generate`, unbenannt bei `schema migrate` (Nr. 2 d)) | DDL, Beispiel (`fk_orders_customer_id`, `fk_orders_product`) | P3, P9 (K) |
| Bezeichner in Anführungszeichen und unqualifiziert (Nr. 2 d)) | DDL §2.4 | P9 (A, B), P1 |
| Support-Objekte mit dem Präfix `dmg_` (Nr. 2 d)) | CLI (`E124`) | nicht abgelegt |
| CHECK ohne `NOT VALID` und `planRequiresExclusiveAccess` im Bericht (Nr. 2 d)) | `PostgresDiffRenderContext.kt` | P1, P9 (E) |
| Werteliste als Textspalte mit eigenem CHECK: `DROP CONSTRAINT` und `ADD CONSTRAINT`, gleicher Wertevorrat in anderer Schreibweise keine Änderung (Nr. 2 e), `GEN-04`) | DDL, „Wertevorrat einer Spalte“; AH 3.14; `EnumCheckFolding.kt` | P1, P2 |
| Eine Inline-`enum` mit `values_constraint` erzeugt `CONSTRAINT <name> CHECK`; eine geänderte Werteliste oder ein anderer Name löst den alten CHECK unter dem Namen, Datei gegen Datei, auch im Down (Nr. 2 e)) | DDL, „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“; AH 3.14 | P10 |
| Eine Inline-`enum` mit geänderter Werteliste endet Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Nr. 2 e)) | DDL, „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“; `PostgresEnumCheckUpName.kt`; `PostgresDiffTableOps.kt`; AH 3.14 | P8 |
| Ungequotete Werte, die YAML 1.1 als Wahrheitswert oder Zahl liest, brechen das Lesen mit Exit 7 ab (Nr. 2 e)) | AH 3.1; `v1.14.0:spec/schema-reference.md`, „Textwerte in YAML“ | P8 (`ungequotet.out`) |
| Jede Änderung der Werte eines benannten Typs endet mit Exit 8 (Nr. 2 e)) | `PostgresDiffDdlGenerator.kt` (`AlterCustomType`) | nicht abgelegt |
| Nur Anweisungen in einer Transaktion ohne `--pg-concurrent-indexes` (Nr. 2 f), `GEN-07`) | AH 3.5; `PostgresDiffRenderContext.kt` | P1 (`planHasImplicitCommitDdl: false`) |
| `schema compare` gegen die Datenbank mit `credentialRef`, nie im Klartext (Nr. 2 g)) | AH 4.4; AH A.4 und CLI, Optionen `--source` und `--target`: CLI | P2 |
| `schema compare` wertet `IN (…)` und `= ANY (ARRAY[…])` mit gleichen Werten als gleich (Nr. 2 g) (b)) | AH 3.4; `RawTextFolding.kt`; `ConstraintDiffContract.kt`; `SchemaCompareSemantics.kt` | P2 |
| Leser von d-migrate: Tabellen und Spalten aus `information_schema`, Schlüssel und CHECKs aus `pg_constraint`, Indizes aus `pg_index`, je Tabelle, keine Zeile einer Tabelle (Nr. 2 g) (a)) | `PostgresTableMetadataQueries.kt`; `PostgresSchemaStructureReaders.kt` | P2 (beide Rollen); Sicht der Rolle auf `information_schema`, `pg_catalog` und `PUBLIC`: P1 der Ablage zu [ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md) |
| Release und Image ohne Signatur und Attestierung; Index mit unsignierter SLSA-Provenienz (Nr. 4 (a)) | Release `v1.14.0` bei GitHub; Index von `ghcr.io/pt9912/d-migrate` | P7 |
| Digest der Manifest-Liste des Tags `1.14.0`, abgefragt am 2026-11-25 (Anm. 1) | Registry `ghcr.io`: `sha256:844d5c47…da162`, gleich dem Pin | P7 (Index), `belege/0035/p1-quellen-des-runners/registry.out` |
| Veröffentlichung von 1.14.0 am 2026-11-25 (Anm. 1) | Release (`published_at`) | P7 |
| d-migrate führt in jeder Form `ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions (Nr. 5) | `THIRD-PARTY-NOTICES.md`, SHA-256 `ea4590a9…876c7`; `gradle.properties` | P7 |

Nicht belegt ist, dass `schema migrate --target db:` den alten CHECK einer Inline-`enum` unter seinem Katalognamen löst
(kein abgelegter Lauf; AH 3.14 sagt es), und das Verhalten von
d-migrate in einer anderen Form als dem Image der JVM (die Native-Variante und das Fat JAR liefen nicht).

## Entscheidung

Wir wählen **d-migrate 1.14.0 als Generator der Referenzbestückung, als Image der JVM per Digest, mit einem Adapter,
der die Operationen des Vertrags auf Kommandos von d-migrate und dessen Exit-Codes und Berichte auf das Ergebnis des
Vertrags abbildet, für den Dialekt PostgreSQL**. Die Werte der Bestückung stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette), der Pin in
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette).

`initial` ist `schema generate --deterministic`, `diff` ist `schema migrate` mit `--report-format yaml` gegen die
Datei des Ausgangsstands; `schema migrate` kennt `--deterministic` nicht (P3, SPEC-282 Nr. 2 a)). Weil d-migrate die
Byte-Gleichheit nur für `schema generate` mit `--deterministic` zusagt (AH 3.2), prüft `make schema-check` sie für
beide Operationen in jedem Lauf selbst (`GEN-01`,
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)). Das Image der Schema-App enthält
d-migrate nicht und damit keinen Oracle-Treiber; seine einzige Treiberabhängigkeit ist der JDBC-Treiber von
PostgreSQL.

**Aufzählungstyp.** Die Schemadatei führt eine Werteliste als `text` mit `ck_<spalte>` und nicht als Inline-`enum`
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 e)): Mit
dieser Form erzeugt d-migrate jede Änderung der Liste Datei gegen Datei (P1), und `schema compare` wertet den CHECK
gegen die Datenbank als gleich (P2). Die zweite Frage unten zeigt, warum die anderen Formen des Formats mit d-migrate
nicht tragen.

**Typänderungen.** `schema migrate` erzeugt ohne Overlay die Typänderung einer Spalte nur für `text` ohne neue oder
kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`, bei der `scale` und
`precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`; P5). Alles andere endet
mit Exit 8 (`PG_USING_OVERLAY_MISSING`); der Adapter bildet es auf `BLOCKED` ab, und Stufe 2 endet mit `FAIL` und
`SCHEMA_GENERATION_BLOCKED`
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 b) und d)).
Für die Erweiterung einer Textlänge oder eines `decimal` erzeugt d-migrate ein Rücknahme-Skript mit
`planFullyRollbackable: true`, aber kein `irreversible`; die Rücknahme verengt und ist blockiert (P5). Der Adapter
bestimmt `irreversible` aus den Dateien beider Stände und meldet `TEXT_LENGTH_WIDENED` mit den Längen bzw.
`DECIMAL_WIDENED` mit `precision` und `scale` beider Stände (Nr. 2 c)); Manifest, `plan` und Bericht der Schema-App
weisen das Skript damit vorab als nicht umkehrbar aus
([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4). Das betrifft jedes Skript, das eine
Textlänge vergrößert oder entfernt oder `precision` oder `scale` eines `decimal` erweitert, und die Pseudonymisierung
eines Attributs mit `@Size(max)`
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 b), `SCHEMA-E2E-011`,
`SCHEMA-E2E-031`).

**Spalte eines pseudonymisierten Attributs.** Die Spalte ist `text` ohne `max_length`
([ADR-0028](0028-persistenzschema-und-schema-migration.md) Teilentscheidung 4). Was ein zulässiger Wechsel von
`pseudonymization` mit ihr tut (unverändert lassen oder die `max_length` entfernen), erzeugt d-migrate ohne Overlay:
`isSafeImplicitCast` lässt zwischen zwei Texten jede Änderung ohne neue oder kleinere Länge zu
(`PostgresDiffSqlBuilders.kt`), und der Wegfall der Länge ergibt `ALTER COLUMN … TYPE` mit Exit 0 (P5). Eine Spalte
mit Länge bekäme beim Wechsel eines Textes ohne `@Size(max)` eine neue `max_length`, und die erzeugt d-migrate ohne
Overlay nicht (P5).

**Betreiberschritt `make schema-verify`.** Der Schritt ist `schema compare` von d-migrate; er prüft auch die Typen der
Spalten. Die Rolle hat dort nur `CONNECT` auf die Datenbank, `USAGE` auf das Schema und `REFERENCES` auf die Tabellen
der Schemadatei: kein `SELECT`, kein Schreibrecht, kein `CREATE` und keine Mitgliedschaft in einer anderen Rolle
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 g) (a)). Der
Leser von d-migrate liest Tabellen und Spalten aus `information_schema` (`PostgresTableMetadataQueries.kt`), Schlüssel
und CHECKs aus `pg_constraint` und Indizes aus `pg_index`, je Tabelle in dieser Folge
(`PostgresSchemaStructureReaders.kt`), und keine Zeile einer Tabelle. `information_schema` zeigt eine Tabelle und ihre
Spalten nur mit einem Recht an ihr (Dokumentation der Referenzanwendung); `REFERENCES` ist ein solches Recht, ohne
Daten lesbar oder änderbar zu machen. Mit dieser Rolle sieht d-migrate auch die CHECKs (P2). `schema compare` wertet
den CHECK einer `ENUM`-Spalte nach seinem Wertevorrat: `IN (…)` in der Datei und `= ANY (ARRAY[…])` aus PostgreSQL mit
gleichen Werten sind gleich (`RawTextFolding.kt`; `ConstraintDiffContract.kt`, `sameValueList`;
`SchemaCompareSemantics.kt`; P2 mit beiden Rollen: `IDENTICAL`). Für einen Stand mit `ENUM`-Spalten endet `make
schema-verify` mit dieser Bestückung bei passender Struktur deshalb mit `PASS` (Dokumentation der Referenzanwendung).
Damit hat d-migrate dort, anders als im Build, eine Verbindung zur Datenbank der Installation, aber kein Recht auf
deren Daten.

**Lieferkette.** Das Release `v1.14.0` von d-migrate trägt keine Signatur: keine Signaturdatei unter den Assets, keine
Attestierung bei GitHub und keine cosign-Tags am Digest. Der Index des Images führt eine unsignierte SLSA-Provenienz
von BuildKit; sie ist keine Signatur und sichert nicht gegen ein beim Erstbezug kompromittiertes Image
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 4 (a); Abfrage
P7). Die erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft. Der Fingerabdruck-Tag von d-migrate
ist `schema-fingerprint-v25`; Rücknahme-Skripte und Pläne einer anderen Version scheitern an der Prüfung des
Algorithmus und sind neu zu erzeugen (die Kopfzeile des Rücknahme-Skripts trägt Version und Tag, P1, `R2.sql`). Die
Schema-App führt nie ein Rücknahme-Skript aus
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 a)); bei einem Wechsel
der Version sind die beigelegten Rücknahme-Skripte der betroffenen Skripte neu zu erzeugen.

## Verglichene Alternativen

Frage 1: Welcher Generator erzeugt die Skripte der Referenzbestückung? Grundlage sind der Vertrag
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)) und die Proben P1 bis P10.

| Option | Pro | Contra |
|---|---|---|
| **A — d-migrate 1.14.0 mit einem Adapter (gewählt)** | Liest das neutrale Format der Schemadatei selbst, ohne Übersetzung; erzeugt Datei gegen Datei Skripte und Rücknahme-Skripte, Berichte mit Umfang, destruktiven Operationen und Umkehrbarkeit und vergleicht die Datenbank mit einer Datei (`schema compare`) mit einer Rolle ohne Recht auf Zeilen (P2); hinter dem Vertrag austauschbar | Junge Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.14.0 am 2026-11-25); der Autor ist nach dem Namen des Repository-Eigentümers derselbe wie der dieses Projekts (Bus-Faktor, Interessenkonflikt); Release ohne Signatur (P7); jede Form enthält `ojdbc11`; Grenzen bei Typänderungen und der Inline-`enum` (P5, P8, P10); die Byte-Gleichheit sagt es nur für `schema generate --deterministic` zu (P3); ein Adapter ist zu pflegen |
| B — Eigener Generator in der Referenzanwendung | Keine Fremdabhängigkeit; die Grenzen liegen in eigener Hand; `irreversible` entsteht dort, wo die Differenz entsteht | Wir bauen und warten Planung, Differenz, DDL und Risikoklassifikation selbst; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant; die Referenz zeigte nur, dass der eigene Generator den Vertrag besteht |
| C — Handgeschriebene Skripte im Format von Flyway oder Liquibase | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht den Typen, und `initial` und `diff` des Vertrags aus der Schemadatei blieben ungeprüft; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben; die Referenz zeigte das Verfahren des Frameworks nicht |

Frage 2: Trägt d-migrate die Form der Werteliste, die das Framework wählt
([ADR-0028](0028-persistenzschema-und-schema-migration.md) Teilentscheidung 2)? Die Tabelle bewertet nicht die Wahl
des Frameworks, sondern wie die Bestückung mit den Formen des Formats umgeht; die Optionen tragen die Buchstaben der
Teilentscheidung.

| Form in der Schemadatei | Verhalten von d-migrate 1.14.0 | Folge für die Bestückung |
|---|---|---|
| **A — `text` mit benanntem CHECK `ck_<spalte>` (Form des Frameworks)** | Eine geänderte Liste ergibt Datei gegen Datei `DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, der Rückweg das Spiegelbild, `destructiveCount` 0 (P1); `schema compare` wertet `IN (…)` und `= ANY (ARRAY[…])` mit gleichem Wertevorrat als gleich, auch mit demselben Namen in zwei Tabellen (P2) | Gewählt; das Anlegen eines CHECK prüft jede Zeile und hält die Sperre `ACCESS EXCLUSIVE`, d-migrate erzeugt kein `NOT VALID` (P1) |
| C — `type: enum` mit `values` (Inline), ohne Namen des CHECK | Eine geänderte oder entfernte Liste endet Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`, ohne Skript; der Rückweg blockiert mit `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN`; `schema compare` meldet `enum(…) -> text` (P8); ungequotete Werte wie `OFF` und `ON` brechen das Lesen mit Exit 7 ab (`ungequotet.out`) | Trägt nicht |
| D — benannter Typ (`custom_types`, `CREATE TYPE … AS ENUM`) | Jede Änderung der Werte endet mit Exit 8 (`AlterCustomType`; `PostgresDiffDdlGenerator.kt` rendert die Operation nicht); nicht als Probe abgelegt | Trägt nicht |
| F — `type: enum` mit `values` (Inline) und `values_constraint: ck_<spalte>` | Datei gegen Datei ohne Blockade, im Up, im Down und bei anderem Namen (P10); `schema compare` meldet gegen die Datenbank `enum(…) -> text` mit hinzugekommenem CHECK, `DIFFERENT` (Exit 1), auch unmittelbar nach dem Anlegen (P10); `schema validate` weist `values_constraint` an einer Textspalte nicht ab (P10) | Der Betreiberschritt `make schema-verify` meldete bei passender Datenbank stets eine Abweichung; trägt nicht |

## Konsequenzen

- Positiv: Das Image der Schema-App enthält kein d-migrate und keinen Oracle-Treiber; seine einzige
  Treiberabhängigkeit ist der JDBC-Treiber von PostgreSQL. Der Generator läuft nur im Build, ohne Datenbank und ohne
  Netz.
- Negativ (Referenzbestückung): Der Betreiberschritt `make schema-verify` gibt einem Werkzeug ohne Signatur des
  Releases eine Verbindung zur Datenbank der Installation. Mit der Rolle aus `CONNECT`, `USAGE` und `REFERENCES` liest
  ein beim Erstbezug kompromittiertes Image dort den Katalog, aber keine Zeile einer Tabelle, auch nicht die
  Formtabellen und den Tresor, und ändert nichts. Das Restrisiko steht in `THR-031`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); wer es nicht tragen will, lässt den
  optionalen Schritt aus und prüft das Schema auf anderem Weg.
- Positiv (Referenzbestückung): Die Rolle von `make schema-verify` sieht die CHECKs, und `schema compare` von d-migrate
  1.14.0 wertet den CHECK einer `ENUM`-Spalte in der Schreibweise von PostgreSQL (`= ANY (ARRAY[…])`) als gleich, wenn
  er denselben Wertevorrat wie `IN (…)` in der Datei aufzählt (`RawTextFolding.kt`;
  `ConstraintDiffContract.kt`, `sameValueList`; P2). Der Schritt endet bei passender Struktur mit `PASS`,
  auch für einen Stand mit `ENUM`-Spalte; ein anderer Wertevorrat, ein fehlender und ein zusätzlicher CHECK sind eine
  Abweichung (Exit 1, `SCHEMA_VERSION_MISMATCH`,
  [`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 g) (b)).
- Positiv: d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in einer Transaktion
  laufen (AH 3.5; `PostgresDiffRenderContext.kt`; in P1 `planHasImplicitCommitDdl: false` in jedem Bericht von `schema
  migrate`; [`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)).
  Scheitert ein Skript, hinterlässt es damit keinen Teilzustand.
- Negativ (Grenze der Referenzbestückung): Eine geänderte Werteliste einer Inline-`enum` blockiert d-migrate Datei
  gegen Datei mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit 8, kein Skript), weil die Datei den Namen des alten CHECK
  nicht kennt (`PostgresEnumCheckUpName.kt`; P8); mit `values_constraint` entfällt die Blockade, aber `schema compare`
  meldet dann auch bei passender Datenbank einen Unterschied (Option F der zweiten Teilentscheidung, P10). Die
  Schemadatei verwendet die Form ohne `values_constraint` deshalb nicht
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 e)), und
  ein Generator, der die Werteliste unter `ck_<spalte>` so behandelte, fiele im Vertragsfall `GEN-04` durch.
- Negativ: Ändert ein Skript die Werteliste eines `ENUM`, prüft PostgreSQL beim Anlegen des CHECK jede Zeile der
  Tabelle und hält dabei die Sperre `ACCESS EXCLUSIVE` (P1 der Ablage zu
  [ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)); d-migrate erzeugt kein `NOT VALID` (P1). Für die
  Dauer der Prüfung einer großen Tabelle sind Zugriffe auf sie blockiert
  ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 d)).
- Negativ: d-migrate übernimmt Namen unverändert (`GEN-05`) und prüft keine Namenslänge (P3); die Längen hält die eigene
  Festlegung ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
- Negativ (Grenze der Referenzbestückung): Ohne Overlay erzeugt d-migrate die Typänderung einer Spalte nur für `text`
  ohne neue oder kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`, bei
  der `scale` und `precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`, Zweig
  `decimal`; `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; P5). Jede Verengung eines `decimal`, jede andere
  Änderung von `precision` oder `scale` und jede neue oder kleinere `max_length` endet mit Exit 8
  (`PG_USING_OVERLAY_MISSING`, P5), also mit `BLOCKED` und in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 b) und
  d)). Im Framework ist die Erweiterung von `@Decimal` kompatibel und mit d-migrate erzeugbar; die Verengung und jede
  andere Änderung von `@Decimal` ist inkompatibel
  ([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
  Nr. 3; `SCHEMA-E2E-031`).
- Negativ (Grenze der Referenzbestückung): Eine Migration, deren Skript die `max_length` einer Spalte vergrößert oder
  entfernt oder `precision` oder `scale` eines `decimal` erweitert, ist mit dieser Bestückung nicht umkehrbar: Ihre
  Rücknahme verengte die Länge bzw. `precision` oder `scale`, die d-migrate nicht erzeugt, und endet in Stufe 2 mit
  `FAIL` und `SCHEMA_GENERATION_BLOCKED`
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 b)). d-migrate meldet für
  die Erweiterung `planFullyRollbackable: true` und erzeugt dafür ein Rücknahme-Skript (P5: `V_t1_tw_rb.down.sql` und
  `V_d1_dw_rb.down.sql`, `run.out`), aber kein `irreversible`; der Adapter der Bestückung bestimmt es aus den Dateien
  beider Stände und meldet `TEXT_LENGTH_WIDENED` mit den Längen bzw. `DECIMAL_WIDENED` mit `precision` und `scale`
  beider Stände ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr.
  2 c)). Manifest, `plan` und Bericht der Schema-App weisen das Skript damit vorab als nicht umkehrbar aus, mit Tabelle,
  Spalte, Typ und Attribut; `planFullyRollbackable` behält die Bedeutung, die der Vertrag ihm gibt (`GEN-07`,
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4,
  [`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 2 b)). Das
  betrifft auch die Pseudonymisierung eines Attributs mit `@Size(max)` (Teilentscheidung 4, `SCHEMA-E2E-011`).
- Folgepflicht: Wer den Generator der Referenz austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung)
  und besteht dieselben Fälle ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr.
  5); ein Wechsel der Version von d-migrate wiederholt die Proben P1 bis P10.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Generator-Contract-Test | `GEN-01` bis `GEN-10` gegen den Adapter von d-migrate und den Test-Generator, `GEN-10` für `compare`; ein fehlender, doppelter oder nicht ausführbarer Fall blockiert ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 5) | `make contract-test` |
| Schema-Prüfung | Skripte zweimal erzeugt byte-gleich, Pin des Images per Digest und SHA-256 der Artefakte ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Betriebsprüfung | `schema compare` gegen die Datei des aktiven Stands mit einer nur lesenden Rolle (`CONNECT`, `USAGE`, `REFERENCES`): `PASS` bei passender Struktur, auch für einen Stand mit `ENUM` ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Schema-E2E | `SCHEMA-E2E-011`, `SCHEMA-E2E-028`, `SCHEMA-E2E-029`, `SCHEMA-E2E-031` und `SCHEMA-E2E-032` mit d-migrate als Generator ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein anderer Generator als d-migrate `GEN-01` bis `GEN-10` und `SCHEMA-E2E-032` besteht und für die Referenz in Frage
  kommt: dann die Wahl der ersten Frage erneut bewerten (ein Wechsel ändert nur die Dokumentation der
  Referenzanwendung); ebenso, wenn ein Vertragsfall gegen die Bestückung fehlschlägt;
- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert, zwei Erzeugungen derselben
  Skripte nicht mehr byte-gleich sind (`make schema-check` schlägt bei zweimaliger Erzeugung fehl) oder für PostgreSQL
  eine Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes` gesetzt ist;
- d-migrate den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte ändert (Ersetzen unter seinem Namen,
  Rückweg, derselbe Wertevorrat in anderer Schreibweise, `NOT VALID`) oder der Vertragsfall `GEN-04`, `SCHEMA-E2E-028`
  bzw. `SCHEMA-E2E-029` nach einem Versionssprung fehlschlägt: dann die zweite Frage erneut bewerten, bei `NOT VALID`
  auch die Sperre beim Anlegen des CHECK;
- d-migrate eine geänderte Inline-`enum` Datei gegen Datei erzeugt, statt sie mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`
  zu blockieren ([d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)), und das Skript den alten CHECK löst,
  oder `schema compare` eine Inline-`enum` mit `values_constraint` gegen eine passende Datenbank als gleich wertet:
  dann die zweite Frage und die Teilentscheidung 2 von [ADR-0028](0028-persistenzschema-und-schema-migration.md)
  erneut bewerten;
- d-migrate eine neue oder kleinere `max_length` oder die Verengung eines `decimal` ohne Overlay erzeugt oder die
  Rücknahme einer Erweiterung nicht mehr blockiert: dann die Gründe `TEXT_LENGTH_WIDENED` und `DECIMAL_WIDENED` der
  Bestückung ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2
  c)) erneut bewerten;
- die Referenzbestückung auf eine Version von d-migrate wechselt: dann die Proben P1 bis P10 mit dem neuen Image
  wiederholen;
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt (die
  unsignierte SLSA-Provenienz im Index des Images leistet das nicht), oder der Vergleich in `make schema-verify` mehr
  Rechte als `CONNECT`, `USAGE` und `REFERENCES` braucht, etwa weil eine Version von d-migrate Zeilen liest.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
