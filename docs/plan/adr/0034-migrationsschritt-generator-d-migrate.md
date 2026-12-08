# ADR-0034: Migrationsschritt der Referenzanwendung: d-migrate erzeugt die Schema-Skripte

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0035](0035-migrationsschritt-runner-flyway.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)

**Schärft:** [`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-261`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-282`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)

## Kontext

Das Framework leitet nur die Schemadatei ab und führt nie DDL aus
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)); wie eine Anwendung ihr Schema aktuell hält, bestimmt
sie selbst. Die Referenzanwendung des Projekts
([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung)) hält es mit einem
einfachen Migrationsschritt aktuell: Im Build entsteht aus der Schemadatei ein Skript je Stand, vor dem Start der
Anwendung wendet ein Runner die Skripte an
([`SPEC-282`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung)). Diese ADR wählt den
Generator, der die Skripte im Build erzeugt, und hält fest, wo seine Grenzen liegen. Sie gilt nur der Referenzanwendung:
Wer das Framework einsetzt, wählt seinen Generator selbst.

Das Format der Schemadatei legt das Framework fest
([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)). d-migrate beschreibt nach seinem
Anwenderhandbuch (Anhang F) ein eigenes neutrales Schemaformat mit derselben Versionskennung `1.0`; das Framework ist
daran nicht gebunden. Die Bestückung gibt d-migrate die Datei unverändert; liest es einen Teil nicht oder erzeugt es
daraus nicht, was `SPEC-470` nennt, überführt der Build der Referenzanwendung die Datei vor dem Aufruf. P11 zeigt eine
Abweichung in `1.16.1`: `schema migrate` lässt `ON DELETE RESTRICT` weg. Der Persistenzadapter behandelt beide
Abweisungscodes gleich. Die Zuordnung steht in
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3.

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
([`SPEC-261`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung)). Die Schemadatei führt
eine Werteliste als `text` mit eigenem CHECK `ck_<spalte>` und nicht als Inline-`enum`. Proben mit diesem Image am
2026-11-28 belegen das Verhalten Datei gegen Datei; Image, Ablage und Umfang jeder Probe stehen unter „Belege“ am Ende
dieses Abschnitts, und jede Aussage über das Verhalten von d-migrate nennt ihren Beleg (P1, P3, P5 und P7 bis P12 oder
eine Stelle des Quelltexts bzw. der Dokumentation am Tag `v1.16.1`); was nicht belegt ist, steht als nicht belegt.

Entscheidungsdruck: Der Generator läuft im Build und gehört nicht in das Image des Migrationsschritts. Jede Form des
Releases von d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter den Oracle Free Use Terms and Conditions, die
nicht in der Lizenzpolicy stehen; als Bestandteil eines Images des Builds unterläge er ihr
([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten)). Mit 1.16.1 endet jede Verengung von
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
Docker-Netz ohne Zugang nach außen, in P11 ganz ohne Netz; die Läufe Datei gegen Datei haben kein Netz.

| Beleg | Image von d-migrate (Form) | Gegenstelle | Unterverzeichnis | Was die Probe zeigt |
|---|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08` (JVM) | keine | [`belege/0034/p1-datei-gegen-datei-1.16.1/`](belege/0034/p1-datei-gegen-datei-1.16.1/) | Datei gegen Datei: Anfangsstand mit `schema generate --deterministic` (`in/V1.sql`, Kopfzeile „Generated by d-migrate 1.16.1“); geänderte Werteliste von `ck_a_state` in einer von zwei Tabellen mit diesem Namen ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` nur dort (`in/V2.sql`), der Rückweg das Spiegelbild (`in/V3.sql`, Rücknahme-Skript `in/R2.sql`), `V2` und `V3` mit `destructiveCount` 0; die Berichte `V2` bis `V4` mit `planHasImplicitCommitDdl: false`, in keinem Skript `NOT VALID` und `BEGIN`; umgeordnete Liste 0 Anweisungen (`in/Vrev.sql`); eine neue Tabelle mit einem dritten `ck_a_state` und eine neue Spalte mit CHECK (`in/V4.sql`); `V2` zweimal erzeugt byte-gleich, eine entfernte Spalte ohne `--allow-destructive` Exit 8, mit ihr Exit 0 (`gen.out`, `in/V5.sql`); Aufrufe in `run.sh`, das `gen.out` und jede abgelegte Datei byte-gleich erzeugt (`V3` und `V4` mit `--generate-rollback`); `R2.sql` trägt `"createdByVersion":"1.16.1"` und `"fingerprintAlgorithm":"schema-fingerprint-v25"` |
| P3 | wie P1 | keine | [`belege/0034/p3-namen-1.16.1/`](belege/0034/p3-namen-1.16.1/) | `--version` meldet `d-migrate version 1.16.1`. Namen mit 72 und 75 Byte: `schema validate` und `schema generate` enden mit Exit 0, ohne Warnung, ungekürzt (`in/long.sql`); `schema migrate --deterministic` endet mit „no such option --deterministic“ (`run.sh`, `run.out`) |
| P5 | wie P1 | keine | [`belege/0034/p5-typaenderung-1.16.1/`](belege/0034/p5-typaenderung-1.16.1/) | Spalte `decimal` (12, 4) nach (14, 4) und nach (14, 6): Exit 0 mit `ALTER COLUMN … TYPE DECIMAL(14,4)` bzw. `DECIMAL(14,6)` ohne `USING`; mit `--generate-rollback` für (14, 4) ein Rücknahme-Skript mit `TYPE DECIMAL(12,4)` und `downBlocked: false` (`in/V_d1_dw_rb.down.sql`); nach (10, 4), (12, 2) und (12, 6) sowie die Verengung (14, 4) nach (12, 4) und (14, 6) nach (12, 4): Exit 8 mit `PG_USING_OVERLAY_MISSING` (`in/V_dw_d1.report.yaml`). Text: `max_length` 64 nach 128 und der Wegfall der Länge ergeben `ALTER COLUMN … TYPE VARCHAR(128)` bzw. `TYPE TEXT` mit Exit 0 und `planFullyRollbackable: true`, das Rücknahme-Skript der Erweiterung verengt wieder auf 64 (`in/V_t1_tw_rb.down.sql`); 64 nach 32, ein Text ohne Länge nach 64 und die Rücknahme des Release (128 nach 64) enden mit Exit 8 und `PG_USING_OVERLAY_MISSING`. Aufrufe und Ergebnis: `run.sh`, `run.out`; die Eingaben `in/dp.yaml`, `in/ds.yaml` und `in/dsw.yaml` unterscheiden sich von `in/d1.yaml` nur in `a_amount`, und `destructiveCount` ist in jedem Fall 0 (`run.out`) |
| P7 | wie P1 | GitHub und `ghcr.io` | [`belege/0034/p7-release-metadaten-1.16.1/`](belege/0034/p7-release-metadaten-1.16.1/) | Abfrage am 2026-11-28 (`abfrage.out`): Release `v1.16.1` vom 2026-11-27 ohne Signaturdatei unter den Assets (nur `.sha256`-Dateien); die Attestations-API von GitHub kennt den Digest nicht (404), kein cosign-Tag `sha256-<digest>.sig`; der Index führt neben dem Manifest für `linux/amd64` ein `attestation-manifest` mit einer unsignierten SLSA-Provenienz (`application/vnd.in-toto+json`, `https://slsa.dev/provenance/v1`); SHA-256 von `THIRD-PARTY-NOTICES.md` `ea4590a9…876c7`; `oracleJdbcVersion=23.26.3.0.0` (`gradle.properties` am Tag `v1.16.1`); Aufruf `run.sh` (`abfrage.py`) |
| P8 | wie P1 | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p8-inline-enum-1.16.1/`](belege/0034/p8-inline-enum-1.16.1/) | Lauf am 2026-11-28, `--version` meldet `d-migrate version 1.16.1` (`run.out` Z. 2). Schemadatei mit zwei Tabellen, je mit einer Spalte `a_state` als `type: enum` mit `values` in Anführungszeichen (`in/e1.yaml`): `schema generate` legt je Spalte einen unbenannten CHECK an (`in/V1.sql`), PostgreSQL nennt ihn `obj_account_a_state_check` (Z. 41). Ein zusätzlicher Wert (`in/e2.yaml`) endet Datei gegen Datei mit Exit 8, `destructiveCount` 0, der Diagnose `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` und ohne Skript (Z. 19 bis 23, `in/V2.report.yaml`); mit `--generate-rollback` Exit 8 mit `downBlocked: true` und zusätzlich `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Z. 24 bis 28, `in/V2g.report.yaml`); der entfernte Wert endet ebenso mit Exit 8 (Z. 29 bis 33), die Umordnung (`in/e2r.yaml`) mit Exit 0 und 0 Anweisungen (Z. 34 bis 36). Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen (Exit 1, Z. 43 bis 60), `schema migrate --target db:` plant mit beiden Rollen 0 Anweisungen (Z. 61 bis 63 und 82 bis 84); `V2` und `V3` entstehen nicht, ihre Anwendung endet mit Exit 2 (Z. 85 bis 87 und 110 bis 114). Ungequotete Werte `[OFF, ON]` (`in/e1-ungequotet.yaml`): `schema validate` und `schema generate` enden mit Exit 7 (`ungequotet.out`). |
| P9 | wie P1 | keine | [`belege/0034/p9-konfiguration-und-bericht-1.16.1/`](belege/0034/p9-konfiguration-und-bericht-1.16.1/) | Datei gegen Datei, ohne Netz (`run.sh`, `run.out`). Eine `.d-migrate.yaml` mit `default_schema: app` im Arbeitsverzeichnis wirkt ohne `--config` (`CREATE TABLE "app"."select"`, Exit 0); `--config` mit einer Datei mit dem Inhalt `{}` und `D_MIGRATE_CONFIG` mit derselben Datei heben sie auf (`CREATE TABLE "select"`); eine leere Datei als `--config` endet mit Exit 7 (`top-level YAML must be a mapping`). `schema migrate` Datei gegen Datei: eine neue Tabelle ergibt `summary.operationsTotal` 1 und `summary.statementsTotal` 1; ein Plan mit entfallener Tabelle ohne `--allow-destructive` endet mit Exit 8, `blockers[].reason` `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit gehashter `operationIds` und `diagnostics: []`. `schema generate` mit `precision` 0 endet mit Exit 3 (`E010`) und `schema generate` ohne `precision` mit Exit 7, beide ohne Berichtsdatei; `schema migrate` mit `precision` 0 endet mit Exit 3 und schreibt einen Bericht (`status: validation_failed`). `schema generate` nennt den Fremdschlüssel `fk_<Tabelle>_<Spalte>`, `schema migrate` legt eine neue Tabelle mit unbenanntem `REFERENCES` an |
| P10 | wie P1 | PostgreSQL 18.7, lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0034/p10-values-constraint-1.16.1/`](belege/0034/p10-values-constraint-1.16.1/) | Eine Inline-`enum` mit `values_constraint: ck_a_state` (`in/e1.yaml`, zwei Tabellen mit demselben Namen): `schema generate` schreibt `TEXT CONSTRAINT "ck_a_state" CHECK (… IN (…))` (`in/V1.sql`). Ein zusätzlicher Wert (`in/e2.yaml`) ergibt Datei gegen Datei `DROP CONSTRAINT IF EXISTS` und `ADD CONSTRAINT` unter dem Namen, Exit 0, mit `--generate-rollback` ein Rücknahme-Skript mit `downBlocked: false` (`in/V2.sql`, `in/R2.sql`); der entfernte Wert ebenso (`in/V3.sql`), die Umordnung 0 Anweisungen, ein anderer Name `DROP` und `ADD` unter dem neuen Namen (`in/Vn.sql`). `schema validate` mit leerem Namen endet mit `E126` (Exit 3); mit `values_constraint` an einer Textspalte endet es mit Exit 0, ohne `E126`. Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen, `DIFFERENT` (Exit 1), auch unmittelbar nach `V1` und nach `V2`; `schema migrate --target db:` plant 0 Anweisungen. `V3` scheitert mit einer Zeile `LOCKED` in seiner Transaktion (Exit 3) und gelingt nach dem Löschen der Zeile (`run.sh`, `run.out`) |
| P11 | wie P1 | PostgreSQL 18.7, ohne Netz | [`belege/0034/p11-schemaformat-1.16.1/`](belege/0034/p11-schemaformat-1.16.1/) | Von Hand nach `SPEC-470` geschriebene Dateien mit jedem Typ und Schlüssel (`in/s1.yaml`, `in/s2.yaml`, `in/ablage.yaml`): `validate`, `generate` und `migrate` Exit 0; `out/V1.sql`, `out/ablage.sql` und der Folgestand als frisches `generate` ergeben in PostgreSQL den erwarteten Katalog; nach `out/V2.sql` fehlt vier neuen Fremdschlüsseln `ON DELETE RESTRICT`; ein Fremdschlüssel auf einen eindeutigen Index, den das Format nicht zulässt (`SPEC-470` Nr. 5 b)), macht das Skript von `generate` unanwendbar (`out/fkidx.sql`) und das von `migrate`, wenn Index und Verweis im selben Stand kommen (`out/fkidx-beides.sql`); unbekannte Schlüssel übergeht d-migrate ohne Meldung; Aufruf `run.sh`, Ergebnis `run.out` |
| P12 | wie P1 | keine | [`belege/0034/p12-bibliotheken-1.16.1/`](belege/0034/p12-bibliotheken-1.16.1/) | Dateinamen der Bibliotheken in `/opt/d-migrate/lib`: `kerby-asn1-2.0.3.jar` und sechs weitere Dateien von Apache Kerby in 2.0.3; Aufruf `run.sh`, Ergebnis `run.out` |

**P11 mit d-migrate `1.17.0`.** Das [Release](https://github.com/pt9912/d-migrate/releases/tag/v1.17.0) enthält die
Korrekturen zu [#90](https://github.com/pt9912/d-migrate/issues/90) und
[#91](https://github.com/pt9912/d-migrate/issues/91).
Der [Wiederholungslauf](belege/0034/p11-schemaformat-1.17.0/run.sh) verwendet das per Digest gepinnte JVM-Image und
PostgreSQL 18.7 ohne Netz. Migration und Neuaufbau des Folgestands ergeben denselben erwarteten Katalog einschließlich
`ON DELETE RESTRICT`. Das Löschen eines frisch referenzierten Ziels scheitert mit SQLSTATE `23001`. `validate`,
`generate` und `migrate` nennen unbekannte Schlüssel mit Pfad und `UNKNOWN_SCHEMA_KEY`. Mit `--strict` enden die drei
Befehle mit Exit 3. Im Standardmodus enthalten auch die Berichte von `generate` und `migrate` die Meldung.
Der [Laufbeleg](belege/0034/p11-schemaformat-1.17.0/run.out) führt die Ausgaben.

**Versionswechsel auf `1.17.0`.** P1, P3, P5 und P7 bis P12 wurden wiederholt. Benannte Wertevorrat-CHECKs,
Namensgrenzen, Typänderungen, Konfigurationsvorrang und Berichte verhalten sich in den Fällen der Referenz wie in
`1.16.1`. Eine geänderte namenlose Inline-`enum` bleibt bei Datei gegen Datei blockiert (P8). In P10 meldet
`validate` mit `UNKNOWN_SCHEMA_KEY` jetzt auch `values_constraint` an einer Textspalte. P12 findet im JVM-Image
keine Kerby-Jars. P7 bestätigt den Digest des veröffentlichten Tags. Die Assets führen keine Signaturdatei,
die GitHub-Attestations-API und der cosign-Tag liefern für den Digest HTTP 404. Der OCI-Index enthält eine
unsignierte SLSA-Provenienz. Die [Laufbelege](belege/0034/versionswechsel-1.17.0/) führen die Ergebnisse je Probe.

Nicht als Probe abgelegt ist das Verhalten eines benannten Typs (`custom_types`; Option C der zweiten Teilentscheidung
von [ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)); dafür stehen Quelltext und Dokumentation am Tag
`v1.16.1`. Die Inline-`enum` ohne Namen belegt P8, die mit `values_constraint` P10.

**Belege der Festlegungen.**
[`SPEC-282`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) legt fest, was der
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
| Namen unverändert und ohne Prüfung der Länge; Name eines Fremdschlüssels `fk_<Tabelle>_<Spalte>` bei `schema generate`, unbenannt bei `schema migrate` | DDL, Beispiel (`fk_orders_customer_id`, `fk_orders_product`) | P3, P9 (K); gilt für Verweise an der Spalte |
| Eine Datei nach `SPEC-470` mit Fremdschlüsseln auf Primärschlüssel wird ohne Überführung gelesen; `schema generate` erzeugt die Spaltentypen nach `SPEC-470` Nr. 4, die Primärschlüssel, Indizes, CHECKs und benannten Fremdschlüssel mit `ON DELETE RESTRICT` | nicht gelesen | P11 |
| `schema migrate` behält den Namen eines Fremdschlüssels aus `constraints`, lässt aber `ON DELETE RESTRICT` weg, ohne Meldung | nicht gelesen | P11 |
| Unbekannte Schlüssel der Schemadatei werden ohne Meldung übergangen | nicht gelesen | P11 |
| Die Distribution enthält Apache Kerby (`kerby-asn1` 2.0.3) | Dateinamen im Image | P12 |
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

**Schemadatei nach `SPEC-470` (P11).** d-migrate liest eine so geschriebene Datei unverändert, mit jedem Typ und
Schlüssel des Formats, auch die Schemadatei der Ablage. `schema generate` erzeugt daraus anwendbares DDL mit den
Spaltentypen, Primärschlüsseln, Indizes, CHECKs und Fremdschlüsseln des Formats; ein Fremdschlüssel des Formats verweist
allein auf den Primärschlüssel der Zieltabelle
([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) Nr. 5 b)), so leitet der Adapter
ihn ab
([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3 und Nr. 9).
An einer Stelle erzeugt d-migrate nicht, was das Format nennt: `schema migrate` legt Fremdschlüssel ohne
`ON DELETE RESTRICT` an. Eine referenzierte Zeile lässt sich auch dann nicht löschen, PostgreSQL meldet SQLSTATE 23503
statt 23001. Der Persistenzadapter behandelt beide Codes gleich und entscheidet nach der Operation
([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3). Eine
Überführung der Datei, die das Weglassen behebt, ist nicht belegt.

Nicht belegt sind ein aus Typen abgeleiteter Bestand (die Eingaben von P11 sind von Hand geschrieben), das Anwenden
dieser Skripte mit Flyway, ein Folgestand der Schemadatei der Ablage, ein neues Pflichtattribut an einem Bestand und
Namen an der Längengrenze. Die Proben P1 bis P10 liefen mit Eingaben, die von diesem Format abweichen.

## Entscheidung

Wir wählen **d-migrate 1.16.1 als Generator des Migrationsschritts der Referenzanwendung, als Image der JVM per Digest,
das im Build aus der Schemadatei die Skripte für den Dialekt PostgreSQL erzeugt**. Die Werte der Bestückung stehen in
[`SPEC-282`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung), der Pin in
[`SPEC-261`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung).

Für die nächste Bestückung ist `1.17.0` mit dem in P7 belegten Digest vorgesehen. Die Umstellung des Pins hängt an
der reviewten Harness-Konfiguration und den E2E-Läufen nach SPEC-282 Nr. 2. Der Lauf verwendet die aus registrierten
Typen abgeleitete Datei, einen Folgestand und den Runner.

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
erzeugten Skripte sind lesbares SQL. Sie stehen in keinem Diff; das Review des Slice, der die Schemadatei oder den
Digest des Generators ändert, prüft die Skripte, die der Build dieses Slice erzeugt. Der Generator hat im Build weder
eine Verbindung zu einer Datenbank noch zum Netz.

## Verglichene Alternativen

Frage 1: Welcher Generator erzeugt die Skripte des Migrationsschritts? Grundlage sind das Format der Schemadatei
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)) und die Proben P1 bis P10.

| Option | Pro | Contra |
|---|---|---|
| **A — d-migrate 1.16.1 (gewählt)** | Liest eine Schemadatei nach `SPEC-470` ohne Überführung (P11); erzeugt Datei gegen Datei Skripte und Berichte mit Umfang, destruktiven Operationen und Transaktionalität | Junge Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.16.1 am 2026-11-27); der Autor ist nach dem Namen des Repository-Eigentümers derselbe wie der dieses Projekts (Bus-Faktor, Interessenkonflikt); Release ohne Signatur (P7); jede Form enthält `ojdbc11`; Grenzen bei Typänderungen und der Inline-`enum` (P5, P8, P10); `schema migrate` ohne `ON DELETE RESTRICT`, unbekannte Schlüssel ohne Meldung (P11); die Byte-Gleichheit sagt es nur für `schema generate --deterministic` zu (P3) |
| B — Eigener Generator in der Referenzanwendung | Keine Fremdabhängigkeit; die Grenzen liegen in eigener Hand | Wir bauen und warten Planung, Differenz, DDL und Risikoklassifikation selbst; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| C — Handgeschriebene Skripte im Format von Flyway oder Liquibase | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht den Typen und nicht der Schemadatei; kein Plan mit Risikoklassifikation; die Referenz zeigte das Ableiten der Schemadatei ohne Verwendung |

Frage 2: Trägt d-migrate die Form der Werteliste, die der Adapter ableitet
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md) Teilentscheidung 2)? Die Tabelle bewertet nicht die Wahl
des Frameworks, sondern wie d-migrate mit den Formen umgeht, die zur Wahl standen (B, C und E gehören nicht zum Format
des Frameworks); die Optionen tragen die Buchstaben der Teilentscheidung.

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
  Adapters ([`SPEC-262`](../../../spec/specification.md#3-defaults-und-konstanten)).
- Negativ (Grenze der Bestückung): Ohne Overlay erzeugt d-migrate die Typänderung einer Spalte nur für `text` ohne neue
  oder kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`, bei der `scale`
  und `precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`, Zweig `decimal`;
  `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; P5). Jede Verengung eines `decimal`, jede andere Änderung von
  `precision` oder `scale` und jede neue oder kleinere `max_length` endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`, P5);
  der Build erzeugt dann kein Skript.
- Negativ: Die Distribution der gepinnten Version enthält Apache Kerby (`kerby-asn1` 2.0.3; P12), zu dem CVE-2026-57914
  geführt wird; betroffen sind Versionen vor 2.1.2, eingestuft als moderat
  (<https://app.opencve.io/cve/CVE-2026-57914>, nicht als Beleg abgelegt). Der Generator läuft allein im Build und liegt
  in keinem erzeugten Image; Schwere und eine etwaige Ausnahme bewertet die Supply-Chain-Prüfung des Release, in deren
  Geltungsbereich die Werkzeuge des Migrationsschritts liegen
  ([`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1).
- Negativ (Grenze der Bestückung): Fremdschlüssel, die `schema migrate` anlegt, tragen kein `ON DELETE RESTRICT`
  in `1.16.1` (P11, [d-migrate#90](https://github.com/pt9912/d-migrate/issues/90)).
  Die Datenbank weist das Löschen einer referenzierten Zeile weiter ab, mit SQLSTATE 23503, bei Fremdschlüsseln aus dem
  Anfangsstand mit 23001; beide Codes kommen in einer Datenbank nebeneinander vor. Das Verhalten über die Ports ist
  gleich, weil der Persistenzadapter beide gleich behandelt
  ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3); wer an ihm
  vorbei auf den Code prüft, sieht beide.
- Negativ: d-migrate `1.16.1` übergeht unbekannte Schlüssel ohne Meldung (P11,
  [d-migrate#91](https://github.com/pt9912/d-migrate/issues/91)); ein Schlüssel, den eine neue Formatversion
  hinzufügt, bräche den Build nicht ab, und Exit 0 belegt nicht, dass jeder Teil der Datei im Skript steht.
- Negativ: Die Skripte erzeugt ein Werkzeug ohne signiertes Release. Die Grenze des Erstbezugs nennt
  [`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister); die Skripte sind
  lesbares SQL und werden im Review des Slice geprüft, der Schemadatei oder Digest des Generators ändert.
- Folgepflicht: Wer den Generator der Referenz austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung);
  ein Wechsel der Version von d-migrate wiederholt die Proben P1, P3, P5 und P7 bis P12.
- Folgepflicht: Vor dem ersten Release der Referenzanwendung läuft eine Probe mit der nächsten freien Nummer an einer
  aus den Typen abgeleiteten Datei, mit Folgestand und Runner; scheitert ein Teil, baut der Build die Überführung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Pin-Prüfung der Referenzanwendung | Der Digest des Images von d-migrate gleicht dem Pin `REF_MIGRATION_GENERATOR_IMAGE` der Harness-Konfiguration; bei Abweichung bricht der Lauf mit Exit 2 ab, bevor das Artefakt verwendet wird ([`SPEC-282`](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) Nr. 2) | Lauf der Referenzanwendung, kein Target des Frameworks |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Build der Referenzanwendung für einen Stand ihrer Typen kein Skript erzeugt und weder Überführung noch Overlay
  einen Weg öffnet (Messgröße: ein Fall): dann die erste Frage erneut bewerten;
- d-migrate nicht mehr gepflegt wird, seine CLI inkompatibel ändert, eine Schemadatei nach `SPEC-470` nicht mehr
  liest oder für PostgreSQL eine Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes`
  gesetzt ist;
- `SPEC-470` eine neue Formatversion bekommt;
- d-migrate den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte ändert (Ersetzen unter seinem Namen,
  derselbe Wertevorrat in anderer Schreibweise, `NOT VALID`): dann die zweite Frage erneut bewerten, bei `NOT VALID`
  auch die Sperre beim Anlegen des CHECK;
- d-migrate eine geänderte Inline-`enum` Datei gegen Datei erzeugt, statt sie mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` zu
  blockieren ([d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)), und das Skript den alten CHECK löst: dann
  die zweite Frage und die Teilentscheidung 2 von [ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md) erneut
  bewerten;
- d-migrate eine neue oder kleinere `max_length` oder die Verengung eines `decimal` ohne Overlay erzeugt;
- die Referenzanwendung auf eine Version von d-migrate wechselt: dann die Proben P1, P3, P5 und P7 bis P12 mit dem neuen
  Image wiederholen;
- ein Release die Erzeugung von Referenzaktionen an Fremdschlüsseln oder die Diagnose unbekannter Schemaschlüssel
  ändert: dann P11 mit diesem Release wiederholen und die jeweilige Grenze der Bestückung neu bewerten;
- der Persistenzadapter die Abweisungen mit `23001` und `23503` nicht mehr gleich behandelt
  ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3 ändert sich):
  dann die Grenze bei `ON DELETE RESTRICT` erneut bewerten;
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt (die
  unsignierte SLSA-Provenienz im Index des Images leistet das nicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
| 2026-12-02 | Ort der Prüfung der erzeugten Skripte: Review des Slice, der Schemadatei oder Digest des Generators ändert, weiter Proposed | — |
| 2026-12-08 | P11 mit d-migrate `1.17.0` wiederholt, Korrekturen zu #90 und #91 bestätigt | [Laufbeleg](belege/0034/p11-schemaformat-1.17.0/run.out) |
| 2026-12-08 | Übrige Proben zum Versionswechsel wiederholt, `1.17.0` für die nächste Bestückung vorgesehen | [Laufbelege](belege/0034/versionswechsel-1.17.0/) |
