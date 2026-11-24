# ADR-0028: Persistenzschema und Schema-Migration des JDBC-Adapters

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0020](0020-persistenz-und-messagingprodukt.md), [ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)

**Schärft:** [`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-259`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-265`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung),
[`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter),
[`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)

## Kontext

[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt, dass das physische Schema
des Persistenzadapters aus den registrierten Typen abgeleitet und über ein versioniertes, wiederholbares
Migrationsverfahren eingespielt wird; beim Start prüft der Adapter die Version und startet bei Abweichung nicht. Das
Schema folgt den registrierten Typen ([ADR-0002](0002-code-first-objektmodell.md)): Eine Änderung eines Typs ändert die
Tabellen, Spalten, Indizes und Eindeutigkeiten. Eine eigene Persistenz anstelle des mitgelieferten Adapters erfüllt
dieselben Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wie sie ihr Schema anlegt
und migriert, legt das Framework nicht fest, und das ableitbare Schema liegt als Hilfsartefakt vor. Für jede Persistenz
gilt: Den Stand der Typen veröffentlicht nur die Schema-App; beim Start veröffentlicht und migriert das Framework
nichts, es prüft, ob die registrierten Typen zum veröffentlichten Stand passen, und verweigert sonst den Start
([`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) d)). Das
Projekt läuft Docker-only, und jedes Werkzeug im Build und im Betrieb ist per Digest bzw. SHA-256 gepinnt
([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)). Die Wahl
der Werkzeuge gehört nur in die Beispielimplementierung, die Referenzanwendung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)),
nicht in das Framework; für den Runner der Skripte legt [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)
das mit einem Port fest, und für den Generator der Skripte entscheidet es diese ADR (Teilentscheidung 5). Der Generator
der Referenzbestückung ist d-migrate. Zitiert ist d-migrate am Tag `v1.13.0` nach seinem Anwenderhandbuch (im
Folgenden AH), den Regeln seiner DDL-Erzeugung (im Folgenden DDL), seinem CHANGELOG und seinem Quelltext; seine
Grenzen sind Grenzen dieser Bestückung, nicht des Frameworks.

Ein Aufzählungstyp (`ENUM`) trägt eine Werteliste, die sich mit den Typen ändert. Setzt nur die UnitOfWork sie durch,
nimmt die Datenbank von einem Schreiber an ihr vorbei jeden Text an. Setzt die Datenbank sie mit einem CHECK durch, muss
jede Änderung der Liste als erzeugtes Skript den alten CHECK ersetzen, Datei gegen Datei ohne Blick auf eine Datenbank.
Bis 1.12.0 ging dabei ein benannter CHECK an einer Textspalte bei geänderter Werteliste still verloren: `schema migrate`
löste ihn und legte keinen neuen an, mit Exit 0 und ohne Diagnose
([d-migrate#76](https://github.com/pt9912/d-migrate/issues/76)). Version 1.12.1 behebt das: Der CHECK bleibt ein
gewöhnlicher Constraint, eine geänderte Liste ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` unter seinem Namen, der
Rückweg das Spiegelbild (CHANGELOG, Z. 119 bis 128; DDL §3.6 „Wertevorrat einer Spalte: Spaltenänderung oder
Constraint“, Z. 584 bis 605; P1). Version 1.12.2 behebt zwei weitere Fehler (CHANGELOG, Z. 88 bis 99). Der Leser für
PostgreSQL verband gleichnamige CHECKs verschiedener Tabellen nur über Name und Schema
([d-migrate#77](https://github.com/pt9912/d-migrate/issues/77)); er liest sie jetzt je Tabelle aus `pg_constraint`
(`PostgresTableMetadataQueries.kt`, Z. 247 bis 264), und gegen eine Datenbank mit demselben Namen `ck_a_state` in zwei
Tabellen liest `schema compare` je Tabelle ihren eigenen Ausdruck, während `schema migrate --target db:` keine Anweisung
plant (P2). Das Rücknahme-Skript nannte als erzeugende Version `d-migrate (dev)`
([d-migrate#78](https://github.com/pt9912/d-migrate/issues/78)); seither nennt es die Version (P1: `1.13.0`).

Version 1.13.0 behebt drei weitere Punkte und ändert einen vierten (CHANGELOG, Z. 24 bis 64). `schema migrate` erzeugt
die Erweiterung einer `decimal`-Spalte, bei der `scale` und `precision − scale` nicht kleiner werden, als `ALTER COLUMN
… TYPE DECIMAL(p',s')` ohne `USING`; bis 1.12.2 blockierte es jede Änderung von `precision` oder `scale` mit Exit 8
([d-migrate#79](https://github.com/pt9912/d-migrate/issues/79); `PostgresDiffSqlBuilders.kt`, Z. 235 bis 241; P5).
`schema compare` wertet eine Werteliste als `IN`-Liste und als `= ANY (ARRAY[…])` mit gleichem Wertevorrat als gleich;
bis 1.12.2 meldete es sie als geändert ([d-migrate#80](https://github.com/pt9912/d-migrate/issues/80);
`RawTextFolding.kt`, Z. 60 bis 66; P2). Eine geänderte Werteliste einer Inline-`enum` blockiert Datei gegen Datei mit
`POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit 8); bis 1.12.2 legte `schema migrate` dort nur einen zweiten CHECK an, mit Exit
0 und ohne Diagnose, sodass in PostgreSQL der alte CHECK den neuen Wert abwies
([d-migrate#81](https://github.com/pt9912/d-migrate/issues/81); `PostgresEnumCheckUpName.kt`, Z. 24 bis 56; P8 mit
1.13.0 und mit 1.12.2). Ungequotete Werte, die YAML 1.1 als Wahrheitswert oder Zahl liest, brechen das Lesen mit Exit 7
ab (AH 3.1, Z. 237; P8), und der Fingerabdruck-Tag steigt auf `schema-fingerprint-v25`: Rücknahme-Skripte und Pläne
einer früheren Version sind neu zu erzeugen (CHANGELOG, Z. 37 bis 43; P1, `R2.sql`). Deshalb pinnt die
Referenzbestückung 1.13.0, als Image der JVM (Manifest-Liste)
`ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d`
([`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Anm. 1), und die
Schemadatei führt eine Werteliste nicht als Inline-`enum`: Die Datei des Ausgangsstands kennt den Namen des alten CHECK
nicht. Proben mit diesem Image am 2026-11-24 belegen das Verhalten Datei gegen Datei und im Vergleich gegen eine
Datenbank PostgreSQL 18; die Ausführung erzeugter Anweisungen dort belegt P4 mit Skripten aus 1.12.1, deren Rumpf mit
1.13.0 derselbe ist (P1). Image, Ablage und Umfang jeder Probe stehen unter „Belege“ am Ende dieses Abschnitts, und jede
Aussage über das Verhalten von d-migrate nennt ihren Beleg (P1 bis P8 oder eine Stelle des Quelltexts bzw. der
Dokumentation am Tag `v1.13.0`); was nicht belegt ist, steht als nicht belegt.

Entscheidungsdruck: Ohne ein festgelegtes Verfahren entstünde in jeder Installation ein eigenes Schema, die Version von
Typen und Datenbank ließe sich nicht prüfen, und eine inkompatible Typänderung träfe die Datenbank erst im Betrieb. Eine
Fehlentscheidung betrifft Daten: Eine falsch erzeugte Migration kann Spalten entfernen oder die Datenbank in einem
Teilzustand lassen. Hinzu kommt, was ins ausgelieferte Image gehört: Ein Werkzeug, das die DDL nur erzeugt, braucht der
Lauf der Schema-App nicht, und jede Form des Releases von d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter
den Oracle Free Use Terms and Conditions, die nicht in der Lizenzpolicy stehen
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 5); als
Bestandteil eines ausgelieferten Images unterläge er ihr
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Wer den Generator im Framework festschreibt,
bindet zudem jede Installation an dessen Lieferkette und macht seine Grenzen zu Regeln des Frameworks: Mit d-migrate
1.12.2 wäre jede Änderung von `@Decimal` inkompatibel gewesen, weil es keine erzeugte, und der Vergleich gegen die
Datenbank hätte für jeden Stand mit `ENUM` mit einer Abweichung geendet
([d-migrate#79](https://github.com/pt9912/d-migrate/issues/79),
[d-migrate#80](https://github.com/pt9912/d-migrate/issues/80); beides behebt 1.13.0); mit 1.13.0 endet jede Verengung
von `@Decimal` und jede neue oder kleinere Textlänge ohne Overlay noch mit Exit 8 (P5). Die Grenzen wandern mit der
Version des Werkzeugs, und ein Framework, das sie zu seinen Regeln machte, trüge sie mit.

**Belege.** Quelltext und Dokumentation sind am Tag `v1.13.0` des Repositorys von d-migrate gelesen (`git show
v1.13.0:<pfad>`); die Zeilenangaben beziehen sich auf diesen Tag, und ein Skript hat jede Angabe mit `Z.` am 2026-11-24
gegen `git show` gehalten (Zeile und Inhalt). AH ist `v1.13.0:docs/user/anwenderhandbuch.md`, DDL ist
`v1.13.0:spec/ddl-generation-rules.md` (§3.6 ab Z. 498, Abschnitt „Wertevorrat einer Spalte“ Z. 584 bis 605), CLI ist
`v1.13.0:spec/cli-spec.md`, CHANGELOG ist `v1.13.0:CHANGELOG.md`, README ist `v1.13.0:README.md`; der Leser für
PostgreSQL und der Erzeuger der Differenz liegen unter
`v1.13.0:adapters/driven/driver-postgresql/src/main/kotlin/dev/dmigrate/driver/postgresql/`
(`PostgresTableMetadataQueries.kt`, `PostgresSchemaStructureReaders.kt`, `PostgresDiffSqlBuilders.kt`,
`PostgresDiffDdlGenerator.kt`, `PostgresDiffTableOps.kt`, `PostgresEnumCheckUpName.kt`,
`PostgresDiffRenderContext.kt`), die Regeln von `schema compare` unter `v1.13.0:hexagon/`
(`core/.../diff/RawTextFolding.kt`, `core/.../diff/ConstraintDiffContract.kt`, `core/.../diff/EnumCheckFolding.kt`,
`application/.../cli/commands/SchemaCompareSemantics.kt`) und die Prüfregeln für Spalten und Tabellen unter
`v1.13.0:hexagon/core/src/main/kotlin/dev/dmigrate/core/validation/`. Die Proben liegen unter
[`belege/0028/`](belege/0028/README.md), je Probe ein Unterverzeichnis nach Version des Images mit den Skripten
(`dm.sh`, `run.sh`), die das `README.md` dort je Probe nennt, den Eingaben, dem Protokoll und den Ausgaben, die dieser
Abschnitt nennt; was ein Skript neu erzeugt und kein Text zitiert, liegt nicht bei, und für P6 liegt kein Aufruf bei:
das `README.md` führt es dort unter „nicht abgelegt“. PostgreSQL ist
`postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` (18.7) in einem internen
Docker-Netz ohne Zugang nach außen; die Läufe Datei gegen Datei haben kein Netz.

| Beleg | Image von d-migrate (Form) | Gegenstelle | Unterverzeichnis | Was die Probe zeigt |
|---|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d` (JVM) | keine | [`belege/0028/v1.13.0/p1-datei-gegen-datei/`](belege/0028/v1.13.0/p1-datei-gegen-datei/) | Datei gegen Datei: Anfangsstand mit `schema generate --deterministic` (`in/V1.sql`, Kopfzeile „Generated by d-migrate 1.13.0“); geänderte Werteliste von `ck_a_state` in einer von zwei Tabellen mit diesem Namen ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` nur dort (`in/V2.sql`), der Rückweg das Spiegelbild (`in/V3.sql`, Rücknahme-Skript `in/R2.sql`), `V2` und `V3` mit `destructiveCount` 0; die Berichte `V2` bis `V4` mit `planHasImplicitCommitDdl: false`, in keinem Skript `NOT VALID` und `BEGIN`; umgeordnete Liste 0 Anweisungen (`in/Vrev.sql`); eine neue Tabelle mit einem dritten `ck_a_state` und eine neue Spalte mit CHECK (`in/V4.sql`); `V2` zweimal erzeugt byte-gleich, eine entfernte Spalte ohne `--allow-destructive` Exit 8, mit ihr Exit 0 (`gen.out`, `in/V5.sql`); Aufrufe in `run.sh`, das `gen.out` und jede abgelegte Datei byte-gleich erzeugt (`V3` und `V4` mit `--generate-rollback`); `R2.sql` trägt `"createdByVersion":"1.13.0"` und `"fingerprintAlgorithm":"schema-fingerprint-v25"` |
| P2 | wie P1 | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0028/v1.13.0/p2-datenbank/`](belege/0028/v1.13.0/p2-datenbank/) | Datenbank aus `in/V1.sql` mit `ck_a_state` in zwei Tabellen und einem CHECK-Namen mit 45 Byte; `--version` meldet `d-migrate version 1.13.0` (`run.out`). Beide Rollen sehen alle drei CHECKs; `schema compare` gegen die Schemadatei `in/s1.yaml` meldet mit beiden Rollen `IDENTICAL` (Exit 0), gegen eine Datei ohne CHECKs (`in/s1.verify.yaml`) die drei CHECKs als hinzugekommen, in der Form `(<spalte> = ANY (ARRAY['<wert>'::text, …]))` (Exit 1); `schema migrate --target db:` plant gegen die unveränderte Datenbank mit beiden Rollen 0 Anweisungen. Die Spalten der `ENUM` stehen als `text` ohne `max_length` in der Datei (`in/s1.yaml`) |
| P3 | wie P1 | keine | [`belege/0028/v1.13.0/p3-namen/`](belege/0028/v1.13.0/p3-namen/) | `--version` meldet `d-migrate version 1.13.0`. Namen mit 72 und 75 Byte: `schema validate` und `schema generate` enden mit Exit 0, ohne Warnung, ungekürzt (`in/long.sql`); `schema migrate --deterministic` endet mit „no such option --deterministic“ (`run.sh`, `run.out`) |
| P4 | `V1.sql`, `V2.sql` und `R2.sql`, erzeugt mit `ghcr.io/pt9912/d-migrate:1.12.1@sha256:9bf3e144ec8311c0ebe8c6c60ffb2081582f3c987f18a6ca5cd012e7b97bb604` (JVM); ihr Rumpf ohne Kopfzeilen ist mit 1.13.0 derselbe wie in P1, die Kopfzeile von `R2.sql` nennt `d-migrate (dev)` als erzeugende Version ([d-migrate#78](https://github.com/pt9912/d-migrate/issues/78)); das Image von d-migrate läuft in P4 nicht, `run.sh` spielt die abgelegten Skripte ein | PostgreSQL 18.7 | [`belege/0028/v1.12.1/p4-ruecknahme-postgresql/`](belege/0028/v1.12.1/p4-ruecknahme-postgresql/) | Nach `V1` und `V2` und einer Zeile mit `LOCKED` scheitert das Rücknahme-Skript `R2.sql`, das die Werteliste verengt, in seiner Transaktion („violated by some row“, Exit 3); der CHECK bleibt mit der alten Liste und lautet im Katalog `CHECK ((a_state = ANY (ARRAY[…])))` (`run.sh`, `run.out`) |
| P5 | wie P1 | keine | [`belege/0028/v1.13.0/p5-typaenderung/`](belege/0028/v1.13.0/p5-typaenderung/) | Spalte `decimal` (12, 4) nach (14, 4) und nach (14, 6): Exit 0 mit `ALTER COLUMN … TYPE DECIMAL(14,4)` bzw. `DECIMAL(14,6)` ohne `USING`; mit `--generate-rollback` für (14, 4) ein Rücknahme-Skript mit `TYPE DECIMAL(12,4)` und `downBlocked: false` (`in/V_d1_dw_rb.down.sql`); nach (10, 4), (12, 2) und (12, 6) sowie die Verengung (14, 4) nach (12, 4) und (14, 6) nach (12, 4): Exit 8 mit `PG_USING_OVERLAY_MISSING` (`in/V_dw_d1.report.yaml`). Text: `max_length` 64 nach 128 und der Wegfall der Länge ergeben `ALTER COLUMN … TYPE VARCHAR(128)` bzw. `TYPE TEXT` mit Exit 0 und `planFullyRollbackable: true`, das Rücknahme-Skript der Erweiterung verengt wieder auf 64 (`in/V_t1_tw_rb.down.sql`); 64 nach 32, ein Text ohne Länge nach 64 und die Rücknahme des Release (128 nach 64) enden mit Exit 8 und `PG_USING_OVERLAY_MISSING`. Aufrufe und Ergebnis: `run.sh`, `run.out`; die Eingaben `in/dp.yaml`, `in/ds.yaml` und `in/dsw.yaml` unterscheiden sich von `in/d1.yaml` nur in `a_amount`, und `destructiveCount` ist in jedem Fall 0 (`run.out`) |
| P6 | `ghcr.io/pt9912/d-migrate@sha256:308f27753036c9cc423f716b9fc4c9e68016543a8003ecd2f8282e05a2ee6491` (1.12.0, JVM) | keine | [`belege/0028/v1.12.0/p6-optionen-enum/`](belege/0028/v1.12.0/p6-optionen-enum/) | Optionen B bis D der zweiten Teilentscheidung, Datei gegen Datei: Eingaben und die aus den Ergebnissen gelesene Zusammenfassung (`ergebnisse.md`); ein Lauf in PostgreSQL ist dazu nicht abgelegt |
| P7 | wie P1 | GitHub und `ghcr.io` | [`belege/0028/v1.13.0/p7-release-metadaten/`](belege/0028/v1.13.0/p7-release-metadaten/) | Abfrage am 2026-11-24 (`abfrage.out`): Release `v1.13.0` vom 2026-11-24 ohne Signaturdatei unter den Assets (nur `.sha256`-Dateien); die Attestations-API von GitHub kennt den Digest nicht (404), kein cosign-Tag `sha256-<digest>.sig`; der Index führt neben dem Manifest für `linux/amd64` ein `attestation-manifest` mit einer unsignierten SLSA-Provenienz (`application/vnd.in-toto+json`, `https://slsa.dev/provenance/v1`); SHA-256 von `THIRD-PARTY-NOTICES.md` `ea4590a9…876c7`; `oracleJdbcVersion=23.26.3.0.0` (`gradle.properties` Z. 24 am Tag `v1.13.0`); Aufruf `run.sh` (`abfrage.py`) |
| P8 | wie P1 in `v1.13.0/`, `ghcr.io/pt9912/d-migrate:1.12.2@sha256:c77ba32b8de270514f74a845d203f51e0602e13bec01a37167b0f4833feb83d2` (JVM) in `v1.12.2/` | PostgreSQL 18.7, Eigentümerrolle und lesende Rolle mit `CONNECT`, `USAGE` und `REFERENCES` | [`belege/0028/v1.13.0/p8-inline-enum/`](belege/0028/v1.13.0/p8-inline-enum/) und [`belege/0028/v1.12.2/p8-inline-enum/`](belege/0028/v1.12.2/p8-inline-enum/) | Lauf am 2026-11-24 mit 1.13.0, `--version` meldet `d-migrate version 1.13.0` (`run.out` Z. 2). Schemadatei mit zwei Tabellen, je mit einer Spalte `a_state` als `type: enum` mit `values` in Anführungszeichen (`in/e1.yaml`): `schema generate` legt je Spalte einen unbenannten CHECK an (`in/V1.sql`), PostgreSQL nennt ihn `obj_account_a_state_check` (Z. 41). Ein zusätzlicher Wert (`in/e2.yaml`) endet Datei gegen Datei mit Exit 8, `destructiveCount` 0, der Diagnose `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` und ohne Skript (Z. 19 bis 23, `in/V2.report.yaml`); mit `--generate-rollback` Exit 8 mit `downBlocked: true` und zusätzlich `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Z. 24 bis 28, `in/V2g.report.yaml`); der entfernte Wert endet ebenso mit Exit 8 (Z. 29 bis 33), die Umordnung (`in/e2r.yaml`) mit Exit 0 und 0 Anweisungen (Z. 34 bis 36). Gegen die Datenbank aus `V1.sql`: `schema compare` meldet je Spalte `enum(…) -> text` und den CHECK als hinzugekommen (Exit 1, Z. 43 bis 60), `schema migrate --target db:` plant mit beiden Rollen 0 Anweisungen (Z. 61 bis 63 und 82 bis 84); `V2` und `V3` entstehen nicht, ihre Anwendung endet mit Exit 2 (Z. 85 bis 87 und 110 bis 114). Ungequotete Werte `[OFF, ON]` (`in/e1-ungequotet.yaml`): `schema validate` und `schema generate` enden mit Exit 7 (`ungequotet.out`). Mit 1.12.2 (`v1.12.2/p8-inline-enum/`, ohne Anführungszeichen in `in/e1.yaml`): ein zusätzlicher Wert ergibt nur `ALTER TABLE … ADD CHECK` mit der neuen Liste, Exit 0, `destructiveCount` 0, `diagnostics: []` (`in/V2.sql`, `in/V2.report.yaml`, `run.out` Z. 19 bis 23), die Werte `[OFF, ON]` liest es als `'false', 'true'` (`in/V1.sql`, `run.out` Z. 16); in PostgreSQL stehen danach zwei CHECKs (`…_check` mit der alten, `…_check1` mit der neuen Liste, Z. 87 f.), und eine Zeile mit dem neuen Wert weist der alte ab (Z. 110); der Rückweg blockiert mit `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Z. 24 bis 27). Dass `schema migrate --target db:` den alten CHECK unter seinem Katalognamen löst, belegen CHANGELOG, Z. 48 bis 50, und AH 3.14, Z. 1727 bis 1729; ein abgelegter Lauf dazu liegt nicht vor |
| P9 | wie P1 | keine | [`belege/0028/v1.13.0/p9-konfiguration-und-bericht/`](belege/0028/v1.13.0/p9-konfiguration-und-bericht/) | Datei gegen Datei, ohne Netz (`run.sh`, `run.out`). Eine `.d-migrate.yaml` mit `default_schema: app` im Arbeitsverzeichnis wirkt ohne `--config` (`CREATE TABLE "app"."select"`, Exit 0); `--config` mit einer Datei mit dem Inhalt `{}` und `D_MIGRATE_CONFIG` mit derselben Datei heben sie auf (`CREATE TABLE "select"`); eine leere Datei als `--config` endet mit Exit 7 (`top-level YAML must be a mapping`). `schema migrate` Datei gegen Datei: eine neue Tabelle ergibt `summary.operationsTotal` 1 und `summary.statementsTotal` 1; ein Plan mit entfallener Tabelle ohne `--allow-destructive` endet mit Exit 8, `blockers[].reason` `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit gehashter `operationIds` und `diagnostics: []`. `schema generate` mit `precision` 0 endet mit Exit 3 (`E010`) und `schema generate` ohne `precision` mit Exit 7, beide ohne Berichtsdatei; `schema migrate` mit `precision` 0 endet mit Exit 3 und schreibt einen Bericht (`status: validation_failed`). `schema generate` nennt den Fremdschlüssel `fk_<Tabelle>_<Spalte>`, `schema migrate` legt eine neue Tabelle mit unbenanntem `REFERENCES` an |

Nicht als Probe abgelegt ist das Verhalten der Optionen B und D der zweiten Teilentscheidung unter 1.12.1, 1.12.2 und
1.13.0 (P6 belegt nur 1.12.0), und das Verhalten von 1.12.2 bei der Erweiterung eines `decimal` und beim Vergleich der
CHECKs gegen eine Datenbank: Dafür stehen CHANGELOG, Z. 24 bis 28 und Z. 56 bis 64, und die Fehlerberichte
[d-migrate#79](https://github.com/pt9912/d-migrate/issues/79) und
[d-migrate#80](https://github.com/pt9912/d-migrate/issues/80). Option C belegt P8 mit 1.13.0 und 1.12.2.

**Belege der Festlegungen der Referenzbestückung.**
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) legt fest, was die
Bestückung mit d-migrate 1.13.0 tut; wofür die Festlegung sich auf das Verhalten von d-migrate stützt, zeigt die
Tabelle, mit Fundstelle am Tag `v1.13.0` oder Probe. Eine Zeile mit „Handbuch“ als einzigem Beleg ist eine Aussage des
Handbuchs, die keine abgelegte Probe prüft; die Vertragsfälle gegen die Bestückung
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 5) belegen, was sie festlegen.

| Festlegung der Bestückung | Beleg am Tag `v1.13.0` | Probe |
|---|---|---|
| Aufruf von `initial` (`schema generate` mit `--source`, `--target`, `--output`, `--report`, `--deterministic`) und `diff` (`schema migrate` mit `--source`, `--target file:`, `--dialect`, `--output`, `--report`, `--report-format`, `--allow-destructive`); `--deterministic` nur bei `schema generate` (Nr. 2 a)) | CLI, Optionstabellen von `schema generate` (Z. 421 bis 430) und `schema migrate` (Z. 1038 bis 1060); AH 3.2, Z. 315 bis 320; AH A.4, Z. 3764 bis 3770 | P1, P3 |
| Aufruf des Images mit `--user` bei eigener Persistenz (Nr. 2 a)) | AH 2.1, Z. 78 und 89 | Handbuch |
| Für Liquibase erzeugt d-migrate den Anfangsstand mit `export liquibase`, keinen Diff (Nr. 2 a)) | AH 3.11, Z. 1256 bis 1260 und 1272 | Handbuch |
| Vorrang der Konfiguration: `--config` vor `D_MIGRATE_CONFIG` vor `.d-migrate.yaml`; eine Datei mit `{}` hebt die Konfiguration des Arbeitsverzeichnisses auf; eine leere Datei endet mit Exit 7 (Nr. 2 a), `GEN-02`, `GEN-05`) | CLI, Optionstabelle Z. 34 und Prioritäten Z. 2586 | P9 (A bis D) |
| Exit-Codes: `0` `PASS`; `3`, `7`, `8` `BLOCKED`; `1`, `2`, `4`, `5`, `6`, `130` `ERROR`; `skipped_objects` ergibt Exit 8 (Nr. 2 b)) | AH Anhang B, Z. 4013 bis 4026; CLI §2, Z. 76 bis 89; CLI §2.1, Z. 109 bis 116 | P1 (`V5`), P9 (F bis I) |
| Bericht des Adapters aus `summary` des Plans: `statementsTotal` (nicht `operationsTotal`), `destructiveCount`, `planFullyRollbackable`, `blockers[].reason`, Diagnosen; Exit 3 und 7 bei `schema generate` ohne Bericht (Nr. 2 c)) | AH 3.5, Z. 795 bis 805; `planFullyRollbackable` meint nur, dass die Anweisungen transaktional laufen: AH 3.14, Z. 1717 bis 1720 | P9 (E bis I) |
| Das Rücknahme-Skript einer Erweiterung wird erzeugt, `planFullyRollbackable` ist `true`; die Rücknahme verengt und ist blockiert (Nr. 2 c) und d), `GEN-08`) | DDL §3.6, Z. 537 bis 549 („Der Rückweg einer Erweiterung ist eine Verengung“) | P5 |
| Typänderungen ohne Overlay: `text` ohne Verengung, ganzzahlige Erweiterung, Erweiterung eines `decimal` ohne Verlust; jede andere endet mit `PG_USING_OVERLAY_MISSING` (Nr. 2 d)) | DDL §3.6, Z. 537 bis 549; `PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`, Z. 224 bis 244 | P5 |
| `precision` und `scale` eines `decimal`: fehlt eine, Exit 7; `E010` bei `precision` kleiner oder gleich 0 und `scale` kleiner 0 (Nr. 2 d)) | CLI §4.2, Z. 257; `SchemaColumnValidationRules.kt`, Z. 46 bis 48 | P9 (G, H) |
| Tabelle ohne Primärschlüssel nur als Warnung `E008` (Nr. 2 d)) | `SchemaStructureValidationRules.kt`, Z. 47 | nicht abgelegt |
| Namen unverändert und ohne Prüfung der Länge; Name eines Fremdschlüssels `fk_<Tabelle>_<Spalte>` bei `schema generate`, unbenannt bei `schema migrate` (Nr. 2 d)) | DDL, Beispiel Z. 382 und 571 (`fk_orders_customer_id`, `fk_orders_product`) | P3, P9 (K) |
| Bezeichner in Anführungszeichen und unqualifiziert (Nr. 2 d)) | DDL §2.4, Z. 172 bis 176 | P9 (A, B), P1 |
| Support-Objekte mit dem Präfix `dmg_` (Nr. 2 d)) | CLI, Z. 486 (`E124`) | nicht abgelegt |
| CHECK ohne `NOT VALID` und `planRequiresExclusiveAccess` im Bericht (Nr. 2 d)) | `PostgresDiffRenderContext.kt`, Z. 93 bis 111 | P1, P9 (E) |
| Werteliste als Textspalte mit eigenem CHECK: `DROP CONSTRAINT` und `ADD CONSTRAINT`, gleicher Wertevorrat in anderer Schreibweise keine Änderung (Nr. 2 e), `GEN-04`) | DDL, „Wertevorrat einer Spalte“, Z. 584 bis 605; AH 3.14, Z. 1730 bis 1737; `EnumCheckFolding.kt`, Z. 7 bis 26 | P1, P2 |
| Eine Inline-`enum` mit geänderter Werteliste endet Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Nr. 2 e)) | DDL, „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“, Z. 2316 bis 2328; `PostgresEnumCheckUpName.kt`, Z. 24 bis 56; `PostgresDiffTableOps.kt`, Z. 215; AH 3.14, Z. 1721 bis 1729 | P8 |
| Ungequotete Werte, die YAML 1.1 als Wahrheitswert oder Zahl liest, brechen das Lesen mit Exit 7 ab (Nr. 2 e)) | AH 3.1, Z. 237 bis 243; `v1.13.0:spec/schema-reference.md`, „Textwerte in YAML“, Z. 31 bis 40 | P8 (`ungequotet.out`) |
| Jede Änderung der Werte eines benannten Typs endet mit Exit 8 (Nr. 2 e)) | `PostgresDiffDdlGenerator.kt`, Z. 23 f. und 176 f. (`AlterCustomType`) | P6 (1.12.0) |
| Nur Anweisungen in einer Transaktion ohne `--pg-concurrent-indexes` (Nr. 2 f), `GEN-07`) | AH 3.5, Z. 890 bis 905; `PostgresDiffRenderContext.kt`, Z. 93 bis 111 | P1 (`planHasImplicitCommitDdl: false`) |
| `schema compare` gegen die Datenbank mit `credentialRef`, nie im Klartext (Nr. 2 g)) | AH 4.4, Z. 3211 bis 3213; AH A.4 und CLI, Optionen `--source` und `--target`: CLI Z. 655 und 656 | P2 |
| `schema compare` wertet `IN (…)` und `= ANY (ARRAY[…])` mit gleichen Werten als gleich (Nr. 2 g) (b)) | AH 3.4, Z. 719 bis 731; `RawTextFolding.kt`, Z. 60 bis 66; `ConstraintDiffContract.kt`, Z. 70 bis 81; `SchemaCompareSemantics.kt`, Z. 57 | P2 |
| Leser von d-migrate: Tabellen und Spalten aus `information_schema`, Schlüssel und CHECKs aus `pg_constraint`, Indizes aus `pg_index`, je Tabelle, keine Zeile einer Tabelle (Nr. 2 g) (a)) | `PostgresTableMetadataQueries.kt`, Z. 12 bis 16 und 49 bis 83, 175 bis 184, 191 bis 206, 224 bis 238, 247 bis 264, 277 bis 317; `PostgresSchemaStructureReaders.kt`, Z. 15 und 48 bis 53 | P2 (beide Rollen); Sicht der Rolle auf `information_schema`, `pg_catalog` und `PUBLIC`: P1 der Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md) |
| Release und Image ohne Signatur und Attestierung; Index mit unsignierter SLSA-Provenienz (Nr. 4 (a)) | Release `v1.13.0` bei GitHub; Index von `ghcr.io/pt9912/d-migrate` | P7 |
| Digest der Manifest-Liste des Tags `1.13.0`, abgefragt am 2026-11-24 (Anm. 1) | Registry `ghcr.io`: `sha256:ea0b0cba…926db3d`, gleich dem Pin | P7 (Index), `belege/0032/p1-quellen-des-runners/registry.out` |
| Veröffentlichung von 1.13.0 am 2026-11-24 (Anm. 1) | README, Z. 52 und 164; CHANGELOG, Z. 10; Release (`published_at`) | P7 |
| d-migrate führt in jeder Form `ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions (Nr. 5) | `THIRD-PARTY-NOTICES.md`, Z. 9 bis 15, SHA-256 `ea4590a9…876c7`; `gradle.properties`, Z. 24 | P7 |

Nicht belegt ist, dass `schema migrate --target db:` den alten CHECK einer Inline-`enum` unter seinem Katalognamen löst
(kein abgelegter Lauf; CHANGELOG, Z. 48 bis 50, und AH 3.14, Z. 1721 bis 1729 sagen es), und das Verhalten von
d-migrate in einer anderen Form als dem Image der JVM (die Native-Variante und das Fat JAR liefen nicht).

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Schemaformat (Version `1.0`, Quelle: Anwenderhandbuch von
d-migrate, Anhang F) aus den Snapshots, die Erzeugung der DDL als versionierte Skripte im Build durch einen
austauschbaren Skriptgenerator hinter einem Vertrag des Frameworks (Container per Digest, ohne Datenbank und ohne Netz),
mit d-migrate als Generator nur der Referenzbestückung, und die Ausführung dieser Skripte über den austauschbaren Port
`SchemaMigrationRunner` im Image der Schema-App, die selbst migriert, mit einem Versionszeichen in der Datenbank, das
der Adapter beim Start und beim Nachladen prüft, ohne selbst DDL auszuführen**. Den Vertrag des Generators begründet
die fünfte Teilentscheidung unten
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)), den Port und die Wahl des
Runners [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md). Das Lesen der Struktur für die
Strukturprüfung liegt hinter einem Port mit Vertrag (sechste Teilentscheidung unten); der Dialekt der Persistenz ist ein
Parameter der Bestückung, in der Referenz PostgreSQL.

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Einen
Aufzählungstyp bildet sie nach der zweiten Teilentscheidung als Textspalte mit einem benannten CHECK ab, die Spalte
eines pseudonymisierten Attributs nach der vierten als `text` ohne `max_length`. Im Build
erzeugt der Generator die Skripte mit den Operationen des Vertrags: den Anfangsstand als vollständiges DDL der
Schemadatei mit `initial`, jeden Folgestand mit `diff` als Differenz gegen die Datei des Stands des letzten Skripts vor
dieser Phase (für `contract` gegen die Datei von `expand` desselben Release), Datei gegen Datei ohne Datenbank
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2, SPEC-295 Nr. 2). Dass
zwei Erzeugungen byte-gleiche Skripte und Berichte ergeben, verlangt `GEN-01`, und `make schema-check` prüft es in
jedem Lauf selbst ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)). In der
Referenzbestückung sind das `schema generate --deterministic` und `schema migrate` mit `--report-format yaml`;
`schema migrate` kennt `--deterministic` nicht (P3,
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 a)). Name
und Ablage der Skripte
(`V<n>__<d>.sql`) sind eine eigene Festlegung der Spezifikation, die `make schema-scripts` über die Ausgabepfade setzt;
ein Runner erhält Nummer, Name und Inhalt über den Port. Die Skripte liegen im Repository, sind im Pull Request
prüfbar und tragen ihren SHA-256 im Manifest und im Release-Nachweis
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält einen Runner
hinter dem Port, den JDBC-Treiber, die Skripte und das Manifest, aber keinen Skriptgenerator (SPEC-295 Nr. 1), in der
Referenzbestückung also kein d-migrate und damit keinen Oracle-Treiber; Artefakte und Images sind per SHA-256 bzw.
Digest gepinnt
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Die Werte der Referenzbestückung stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette); die Wahl des Runners
begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md), die des Generators die fünfte Teilentscheidung.
Die Schema-App prüft vor jeder Änderung die Skripte, den Verlauf des Runners und die Struktur, lässt den Runner
`migrate` ausführen und schreibt danach das Versionszeichen; der Verlauf des Runners ersetzt das Versionszeichen der
Anwendung nicht, denn dieses bindet den Digest des Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die
Rolle mit DDL-Rechten gehört der Schema-App. Das Framework führt im Prozess der Anwendung nie DDL aus und braucht dort
keine DDL-Rechte ([`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen)
a)); welche Rechte der Betreiber der Rolle gibt, mit der die Anwendung verbunden ist, legt das Framework nicht fest.
Destruktive Operationen sind ohne ausdrückliche Freigabe nicht ausführbar
([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Der Port kennt keinen Befehl zum Zurücknehmen von Skripten. Eine Rücknahme ist deshalb eine Vorwärtskorrektur: Ein
Release mit dem früheren Stand der Typmodule erzeugt die Differenz als neues Skript, wenn die Rücknahme zugelassen ist
([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)). Ob ein Stand früher ist, entscheiden die
Snapshot-Versionen der Typen, die das Manifest je Stand führt, nicht der Digest der Schemadatei
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2 und Nr. 7): Eine Rücknahme,
die nur Snapshots ändert, hat kein Skript, und ein Vorwärts-Release, dessen Schemadatei der eines früheren Stands
gleicht, ist keine Rücknahme. Die Rücknahme setzt den Stand voraus, den sie zurücknimmt: Steht außer ihrem Skript ein
weiteres aus, weist die Schema-App sie vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` ab
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 c)). Erst nach dem
erfolgreichen Skript und der Strukturprüfung setzt sie das Versionszeichen und veröffentlicht die Snapshots des früheren
Stands mit dem Grund `ROLLBACK` im Lebenszyklus des Snapshots, den das Nachladen liest. Bestand, der eine Bedingung des
früheren Stands verletzt, weist sie vor jeder Änderung ab: Was die Datenbank nicht selbst erzwingt, zählt sie vorab (Nr.
7 g)), eine verengte Länge eines pseudonymisierten Attributs weist sie stets ab (Nr. 7 h)), und scheitert das Skript an
Bestand, den die Datenbank prüft, bleiben Versionszeichen, Snapshots und Bestand unverändert (Nr. 7 d)). Eine Rücknahme,
deren Differenz der Generator nicht erzeugt, entsteht nicht: Er meldet `BLOCKED`, und Stufe 2 endet mit `FAIL` und
`SCHEMA_GENERATION_BLOCKED`, übernimmt Grund und Diagnosen des Generators und erzeugt kein Skript (Nr. 7 b) und Nr. 4,
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Welche
Gegenrichtung er nicht erzeugen wird, meldet der Generator schon beim Erzeugen des Vorwärtsskripts (`irreversible`,
`GEN-08`), und Manifest, `plan` und Bericht der Schema-App weisen das Skript damit vorab als nicht umkehrbar aus
([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4). In der Referenzbestückung betrifft das
jedes Skript, das eine Textlänge vergrößert oder entfernt oder `precision` oder `scale` eines `decimal` erweitert:
d-migrate erzeugt die Verengung ohne Overlay nicht (P5), und der Adapter der Bestückung meldet dafür
`TEXT_LENGTH_WIDENED` bzw. `DECIMAL_WIDENED` (Dokumentation der Referenzanwendung). Das Rücknahme-Skript des
Generators liegt als
Artefakt bei, die Schema-App führt es nie aus. Die Schema-App migriert das Schema des mitgelieferten Adapters; wie eine
eigene Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest, es verlangt nur die Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)), und die Skripte liegen
dafür als Hilfsartefakt vor.

**Aufzählungstyp (Teilentscheidung 2).** Die Schemadatei führt die Spalte eines `ENUM` als `type: text` und in
`constraints` ihrer Tabelle genau einen benannten CHECK `{ name: ck_<spalte>, type: check, expression: "<spalte> IN
('A', 'B')" }`, also `ck_a_<attributeId>`, mit den Werten aufsteigend nach der Bytefolge ihrer Namen in UTF-8; `type:
enum` und `custom_types` führt sie nicht
([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 a); Gründe in
Option C und D unten und in der fünften Teilentscheidung). Die Reihenfolge der Deklaration führt nur der Snapshot
(`enumValues`), und die UnitOfWork prüft die Werteliste zusätzlich. Den Namen legt die Ableitung fest, nicht der
Dialekt: Er ist je Tabelle eindeutig, weil `attributeId` je Typ eindeutig ist, und hat höchstens 45 Byte (für die
Referenz verlangt PostgreSQL keine Eindeutigkeit über Tabellen hinweg, P2; SPEC-282;
([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Weil der Ausdruck die Namen der Konstanten
als Zeichenketten in SQL trägt, entsprechen sie `[A-Za-z][A-Za-z0-9_]*`
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 2). Jeder Generator
behandelt diesen CHECK als Werteliste der Spalte (`GEN-04`): Eine geänderte Liste ergibt in Stufe 2 `DROP CONSTRAINT`
und `ADD CONSTRAINT` unter dem Namen, das Rücknahme-Skript dasselbe mit der alten Liste, beides mit `destructiveCount`
0 (mit der Referenzbestückung P1); eine reine Umordnung der Konstanten ändert die Datei nicht und erzeugt kein Skript,
nur einen neuen Snapshot (Nr. 11 b) und c)). Die Datei eines Stands unter `schema/states/`, gegen die Stufe 2 das
nächste Skript erzeugt, ist byte-gleich `schema.yaml` dieses Stands; ihr SHA-256 ist der `persistenceSchemaDigest`
ihres Skripts, sie liegt im Image der Schema-App, und die Schema-App prüft sie vor jedem Datenbankzugriff gegen diesen
Digest ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4 (a)). Die
Strukturprüfung der Schema-App liest je `ENUM`-Spalte den CHECK `ck_<spalte>` mit seiner Wertemenge über den Port
`SchemaStructureReader` (Teilentscheidung 6) und vergleicht sie mit der Datei des Stands als Menge, weil ein Katalog
die Liste in anderer Schreibweise wiedergeben kann (der Leser der Referenz liest PostgreSQL, das sie als `= ANY
(ARRAY[…])` liefert: P2, P4); ein fehlender CHECK, einer mit anderer Wertemenge und einer, den die Datei nicht führt,
sind eine Abweichung (Nr. 4 (d)).

**Geänderte Werteliste (Teilentscheidung 3).** Ein zusätzlicher Wert ist kompatibel (ein Skript ohne destruktive
Operation, ohne Freigabe); eine andere Reihenfolge ergibt eine neue Version des Snapshots und kein Skript, weil die
Schemadatei die Werte sortiert führt. Ein entfernter oder umbenannter Wert ist inkompatibel und braucht in der
Migrationsstrategie den Schritt `REPLACE_VALUE(attributeId, von, nach)`, der Bestandswerte auf einen Wert der neuen
Liste setzt, oder `DROP` des Attributs; ohne beides ist er `SCHEMA_INCOMPATIBLE`
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
Nr. 3 und Nr. 4). `REPLACE_VALUE` läuft als Migrationslauf zwischen `expand`, dessen CHECK die Vereinigung beider Listen
führt, und `contract`, der verengt (SPEC-256 Nr. 9). Ein entfernter Wert ist nicht destruktiv im Sinn von
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen): Trägt Bestand ihn noch, etwa bei
einer Rücknahme, scheitert das Skript, wird in seiner Transaktion zurückgerollt und endet mit
`SCHEMA_MIGRATION_BLOCKED`; der alte CHECK bleibt stehen (P4).

**`compare` als optionaler Betreiberschritt.** Außerhalb der fünf Stufen kann der Betreiber die Datenbank mit
`make schema-verify` gegen die Datei des aktiven Stands vergleichen, wenn der Generator der Bestückung die optionale
Fähigkeit `compare` des Vertrags anbietet (SPEC-295 Nr. 2); die Datei (`states/S<n>__<d>.yaml`, byte-gleich
`schema.yaml`) erhält er als Release-Artefakt
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2 und Nr. 6). Der Schritt
ist optional, gehört nicht zum Lauf der Schema-App, ist keine Prüfung des Frameworks und hat eine eigene
Vertrauensgrenze: Er ruft das per Digest gepinnte Image des Generators in einem eigenen Container auf, mit
Zugangsdaten über eine Referenz, nie im Klartext, und mit einer eigenen Rolle, die nur liest (`GEN-10`, SPEC-257
Nr. 2 a)). Die Prüfung des Frameworks bleibt die Strukturprüfung der Schema-App (Nr. 4 (d)), die die Wertelisten als
Menge vergleicht. In der Referenzbestückung ist der Schritt `schema compare` von d-migrate; er prüft auch die Typen der
Spalten und ist darin genauer als die Strukturprüfung. Die Rolle hat dort nur `CONNECT` auf die Datenbank, `USAGE` auf
das Schema und `REFERENCES` auf die Tabellen der Schemadatei: kein `SELECT`, kein Schreibrecht, kein `CREATE` und keine
Mitgliedschaft in einer anderen Rolle
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 g) (a)).
Der Leser von d-migrate 1.13.0 liest Tabellen und Spalten aus `information_schema` (`PostgresTableMetadataQueries.kt`,
Z. 12 bis 16 und 49 bis 83), Schlüssel und CHECKs aus `pg_constraint` (Z. 175 bis 184, 191 bis 206, 224 bis 238 und 247
bis 264) und Indizes aus `pg_index` (Z. 277 bis 317), je Tabelle in dieser Folge (`PostgresSchemaStructureReaders.kt`,
Z. 15 und 48 bis 53), und keine Zeile einer Tabelle. `information_schema` zeigt eine Tabelle und ihre Spalten nur mit
einem Recht an ihr (Dokumentation der Referenzanwendung); `REFERENCES` ist ein solches Recht, ohne Daten lesbar oder
änderbar zu
machen. Mit dieser Rolle sieht d-migrate auch die CHECKs (P2). `schema compare` wertet den CHECK einer `ENUM`-Spalte
nach seinem Wertevorrat: `IN (…)` in der Datei und `= ANY (ARRAY[…])` aus PostgreSQL mit gleichen Werten sind gleich
(`RawTextFolding.kt`, Z. 60 bis 66; `ConstraintDiffContract.kt`, `sameValueList`, Z. 70 bis 81;
`SchemaCompareSemantics.kt`, Z. 57; P2 mit beiden Rollen: `IDENTICAL`). Für einen Stand mit `ENUM`-Spalten endet `make
schema-verify` mit dieser Bestückung bei passender Struktur deshalb mit `PASS` (Dokumentation der Referenzanwendung);
bis 1.12.2
meldete `schema compare` jeden solchen CHECK als geändert
([d-migrate#80](https://github.com/pt9912/d-migrate/issues/80), behoben in 1.13.0, CHANGELOG Z. 56 bis 64). Damit hat
der Generator der Referenzbestückung dort, anders als im Build, eine Verbindung zur Datenbank der Installation, aber
kein Recht auf deren Daten.

**Spalte eines pseudonymisierten Attributs (Teilentscheidung 4).** Die Spalte eines pseudonymisierten Attributs ist
`text` ohne `max_length`, auch bei `@Size(max)` am Attribut
([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)). Sie trägt nur die Form, deren
Länge ihr Format auf höchstens 111 Zeichen begrenzt; `PSEUDONYM_COLUMN_MAX_LENGTH` gilt nur für die Spalte `form` der
Formtabelle ([`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 10), und `@Size`
prüft die UnitOfWork am Klartext (SPEC-254 Nr. 2). Ein zulässiger Wechsel von `pseudonymization`
([`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel) Nr.
1) lässt die Spalte damit unverändert oder entfernt die `max_length` eines vorigen `@Size(max)`. Beides erzeugt der
Generator der Referenzbestückung ohne Overlay (Dokumentation der Referenzanwendung): `isSafeImplicitCast` von
d-migrate lässt zwischen
zwei Texten jede Änderung ohne neue oder kleinere Länge zu (`PostgresDiffSqlBuilders.kt`, Z. 227 bis 231), und der
Wegfall der Länge ergibt `ALTER COLUMN … TYPE` mit Exit 0 (P5). Eine Spalte mit Länge bekäme beim Wechsel eines Textes
ohne `@Size(max)` eine neue `max_length`, und die erzeugt d-migrate ohne Overlay nicht (P5). Die Wahl hängt nicht an
diesem Generator: Eine Spalte, die beim Wechsel unverändert bleibt oder nur ihre Länge verliert, verlangt von keinem
Generator eine verengende Typänderung.

**Generator hinter einem Vertrag (Teilentscheidung 5).** Das Framework legt den Generator der Skripte nicht fest,
sondern einen Vertrag, den jeder Generator erfüllt
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)): ein Schritt des Builds in einem
Container per Digest, ohne Datenbank und ohne Netz (Nr. 1), mit den Operationen `initial` und `diff` und der
optionalen Fähigkeit `compare` (Nr. 2), einem Bericht mit festen Feldern, darunter `operationsTotal`,
`destructiveCount`, `planFullyRollbackable` und `irreversible` (Nr. 3), dem Ergebnis `PASS`, `BLOCKED` oder `ERROR`
und der geschlossenen Regelmenge `GEN-01` bis `GEN-10` (Nr. 4). Die Fälle der Regeln laufen in `make contract-test`
gegen den Generator der Bestückung und gegen einen Test-Generator aus `blf-testing` (Nr. 5 und Nr. 6), und
`SCHEMA-E2E-032` zeigt mit beiden Generatoren für dieselben Typmodule eine Datenbank ohne Unterschied in der
Strukturprüfung, mit gleichem `persistenceSchemaDigest`, gleichen Snapshots und gleicher `version`
([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)). Meldet der Generator
`BLOCKED`, endet Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, ohne Skript und mit unverändertem Manifest
(SPEC-257 Nr. 4, SPEC-120). Die Wahl des Werkzeugs trifft wie beim Runner
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)) nur die Bestückung der Referenzanwendung: d-migrate
1.13.0 mit einem Adapter, der die Operationen auf Kommandos und die Exit-Codes und Berichte auf das Ergebnis des
Vertrags abbildet (Dokumentation der Referenzanwendung, bis c)). Die Betriebsadapter-Artefakte und die übrigen
veröffentlichten
Artefakte legen keinen Generator fest (Dokumentation der Referenzanwendung).

Vier Festlegungen gehören dazu. Erstens bleibt das Format der Schemadatei das neutrale Schemaformat von d-migrate,
Version `1.0`, als Format des Frameworks mit seiner Quelle
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)); ein eigenes Format
brauchte einen eigenen Generator oder eine Übersetzung in ein Format, das ein Generator liest. Innerhalb des Formats
führt die Schemadatei eine Werteliste als `text` mit `ck_<spalte>` (Teilentscheidung 2), weil die beiden anderen Formen
des Formats mit dem Generator der Referenzbestückung nicht tragen: Eine Inline-`enum` blockiert er bei geänderter
Werteliste Datei gegen Datei, weil die Datei den Namen des alten CHECK nicht kennt (P8,
[d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)), und einen benannten Typ (`custom_types`) rendert
d-migrate bei geänderten Werten nicht (`AlterCustomType` in der Kategorie `UNSUPPORTED`, `PostgresDiffDdlGenerator.kt`
am Tag `v1.13.0`, Z. 23 f. und 176 f.; Exit 8 mit 1.12.0, P6). Der Vertrag macht die gewählte Form für jeden Generator
verbindlich (`GEN-04`). Zweitens ist die Kompatibilität eine fachliche Regel der Ableitung, keine Fähigkeit des
Generators
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie) Nr.
3): Eine Erweiterung von `@Decimal`, bei der `scale` nicht kleiner wird und die Stellen vor dem Komma (`precision −
scale`) nicht weniger werden, ist kompatibel, jede andere Änderung von `@Decimal` inkompatibel. Erzeugt der Generator
eine kompatible Änderung nicht, meldet er `BLOCKED` (`GEN-06`); mit der Referenzbestückung ist das mit 1.13.0 für keine
kompatible Änderung bekannt: d-migrate erzeugt die Erweiterung von `@Decimal` (P5,
[d-migrate#79](https://github.com/pt9912/d-migrate/issues/79); Dokumentation der Referenzanwendung), blockiert aber
ihre Rücknahme, und
das Skript trägt deshalb `irreversible` mit dem Grund `DECIMAL_WIDENED` (`GEN-08`). `SCHEMA-E2E-031` prüft es mit
`@Decimal(12, 4)` nach `@Decimal(14, 4)` samt Rücknahme und mit der Verengung von `@Decimal(14, 4)` auf `@Decimal(12,
4)`, die Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` beendet. Drittens meldet der Generator die Umkehrbarkeit
(`irreversible`, `GEN-08`), nicht eine eigene Vorprüfung von Stufe 2; Stufe 2 übernimmt Grund und Diagnose des
Generators und ergänzt Typ und Attribut aus der Zuordnung der Ableitung (SPEC-257 Nr. 4). Viertens ist `compare`
optional, und `make schema-verify` nutzt es nur, wenn der Generator der Bestückung es anbietet (oben).

**Strukturleser hinter einem Port (Teilentscheidung 6).** Das Framework legt fest, was die Strukturprüfung der
Schema-App prüft: Tabellen, Spalten mit Nullbarkeit, Primärschlüssel, Indizes `ux_` und `ix_` und die CHECKs mit Namen
und Wertemenge, verglichen mit der Datei des Stands
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4 (d)). Wie die Struktur
einer Datenbank gelesen wird, legt es nicht fest, sondern einen Port `SchemaStructureReader` des Persistenzadapters
([`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung)):
`read(connection, tablePrefixes)` liefert eine `StructureDescription`, und sechs geschlossene Regeln (`STRUCT-01` bis
`STRUCT-06`) legen Umfang, Spalten, Schlüssel und Indizes, CHECKs, nur lesenden Zugriff und das Verbot eines
Teilergebnisses fest. Ihre Fälle laufen in `make contract-test` gegen den Leser der Bestückung und gegen einen
Test-Leser aus `blf-testing`, mit dem die Strukturprüfung ohne Katalog läuft. Jeder Dialekt hat einen Leser; der
Dialekt ist ein Parameter der Bestückung (`PERSISTENCE_DIALECT`,
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), und die Referenz setzt `postgresql`
([`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)). Ihr Leser liest
Tabellen, Spalten, Primärschlüssel und Indizes über die Metadaten der JDBC-Verbindung und die CHECKs aus dem Katalog
`pg_constraint` mit `contype = 'c'`, weil die Metadaten der JDBC-Verbindung keine Methode zu CHECK-Constraints haben
(P2 der Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md)). PostgreSQL 18 führt dort auch `NOT NULL` als
Zeilen mit `contype = 'n'`, die keine CHECKs sind, und gibt die Werteliste als `= ANY (ARRAY[…])` wieder, sodass der
Leser die Wertemenge bildet (P1 der Ablage zu ADR-0020, P2 und P4;
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 7 f)). Die Wahl
ändert Schemaformat, Prüfung und Befunde nicht; ein anderer Dialekt bringt seinen Leser und besteht dieselben Fälle.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Start des Frameworks, mit den
Akteuren und der Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

Teilentscheidung 1: Wie entsteht die Migration, und wo läuft sie?

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, ein Skriptgenerator hinter einem Vertrag erzeugt im Build die Skripte, ein Runner führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Erzeugungswerkzeug, in der Referenzbestückung also keinen Oracle-Treiber, nur den JDBC-Treiber des Persistenzprodukts; Generator und Runner sind austauschbar (Teilentscheidung 5, ADR-0032); bei eigener Persistenz liegen die Skripte als Hilfsartefakt vor; im Lauf der Schema-App hat der Generator keine Verbindung zur Datenbank | Zwei Werkzeuge in der Kette, je hinter einem Vertrag bzw. Port; das Format ist das eines fremden Werkzeugs (`schema_format: "1.0"`, AH Anhang F.1, Z. 4118 bis 4122) und kann sich ändern; keine Rücknahme durch den Port; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; was der Generator der Bestückung nicht erzeugt, endet in Stufe 2 mit `FAIL` (mit der Referenz jede Verengung von `@Decimal` und jede neue oder kleinere Textlänge, P5; eine kompatible Änderung, die sie nicht erzeugt, ist mit 1.13.0 nicht bekannt), und eine Gegenrichtung, die er nicht erzeugt, macht das Skript nicht umkehrbar (mit der Referenz die Rücknahme einer Erweiterung von Textlänge oder `@Decimal`); die Strukturprüfung der Schema-App prüft keine Typen (Typen prüft nur der optionale Betreiberschritt `make schema-verify`); die Byte-Gleichheit verlangt der Vertrag (`GEN-01`), und `make schema-check` prüft sie in jedem Lauf selbst, weil die Referenz sie nur für `schema generate` mit `--deterministic` zusagt (AH 3.2, Z. 315 bis 320) und `schema migrate` die Option nicht kennt (P3); die Werkzeugrisiken des Generators der Referenz (Bus-Faktor, junge Versionsgeschichte, Lizenz, Erstbezug) stehen bei Teilentscheidung 5 |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben |
| C — Dieselbe Erzeugung, ein bestimmtes Ausführungswerkzeug (Flyway oder Liquibase) fest im Framework | Ein Werkzeug, kein Port | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; Vergleich und Begründung der Port-Lösung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) |
| D — Den Generator im Image der Schema-App ausführen (mit der Referenz d-migrate als Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das privilegierte Image trüge den Generator; mit der Referenz d-migrate mit seinen Abhängigkeiten, darunter `ojdbc11` unter den Oracle Free Use Terms, die nicht in der Lizenzpolicy stehen und als Bestandteil eines ausgelieferten Images unter sie fielen (SPEC-196); zwei Artefaktformen (Native Binary für Linux nur `linux-x64`, gegen glibc gelinkt, README Z. 440 bis 446; Fat JAR) mit eigenen E2E-Läufen; ein Werkzeug mit junger Versionsgeschichte und ohne Signatur des Releases (Dokumentation der Referenzanwendung) im privilegierten Betrieb |
| E — Den Generator als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Teilentscheidung 2: Wie bildet die Schemadatei einen Aufzählungstyp ab? Grundlage sind Quelltext, CHANGELOG und
DDL-Regeln von d-migrate am Tag `v1.13.0` und die Proben P1 bis P4: P1 bis P3 vom 2026-11-24 mit dem gepinnten Image
(JVM), P4 vom 2026-11-23 mit den Skripten aus 1.12.1, deren Rumpf P1 mit 1.13.0 gleich zeigt; Datei gegen Datei, im
Vergleich gegen eine Datenbank PostgreSQL 18 und mit den erzeugten Anweisungen in PostgreSQL 18 (derselbe Name in zwei
Tabellen, Rücknahme gegen Bestand in einer Transaktion). Die Optionen B und D stützen sich auf die Probe P6 mit 1.12.0,
Option C auf P8 mit 1.13.0 und 1.12.2 und P6. Der CHANGELOG von 1.12.1 sagt, ein `enum` im Soll verhalte sich wie bisher
(Z. 127 f.); einen benannten Typ (`custom_types`) nennt er nicht. Dass sich die Optionen B und D unter 1.13.0 wie unter
1.12.0 verhalten, ist nicht belegt; für D zeigt der Quelltext am Tag `v1.13.0`, dass d-migrate `AlterCustomType` nicht
rendert (`PostgresDiffDdlGenerator.kt`, Z. 23 f. und 176 f.), und für B gilt die Änderung von 1.13.0 an einer Ist-Datei
ohne Namen des CHECK nicht, weil die Katalogform den Namen führt (nicht belegt). Die Option betrifft das Format, das
jeder Generator liest; die Belege sind die der Referenzbestückung, und `GEN-04` macht die gewählte Behandlung für jeden
Generator verbindlich.

| Option | Pro | Contra |
|---|---|---|
| **A — `text` mit genau einem benannten CHECK `ck_<spalte>` in `constraints` der Schemadatei, Werte sortiert (gewählt)** | Die Datenbank setzt die Werteliste durch, auch gegen einen Schreiber an der UnitOfWork vorbei; den Namen legt die Ableitung fest, er ist je Tabelle eindeutig und kurz (höchstens 45 Byte), kein Name von PostgreSQL; die Datei eines Stands ist sein `schema.yaml`, ohne zweite Form und ohne eigenen SHA-256; der Generator erzeugt alle Anweisungen nach `GEN-04` (`DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, Rückweg spiegelbildlich, `destructiveCount` 0), das Framework kein eigenes DDL (Referenz: P1); derselbe Wertevorrat in der Schreibweise von PostgreSQL (`= ANY (ARRAY[…])`) ergibt mit der Referenz in `schema migrate` gegen die Datenbank keine Anweisung und in `schema compare` keinen Unterschied, auch mit demselben Namen in zwei Tabellen (P2; DDL „Wertevorrat einer Spalte“, Z. 601 f.); ein zusätzlicher Wert braucht keine Freigabe, eine Umordnung erzeugt kein Skript | Verlangt von jedem Generator die Regel `GEN-04`; die Referenz erfüllt sie ab d-migrate 1.12.1 (bis 1.12.0 ging der CHECK still verloren, [d-migrate#76](https://github.com/pt9912/d-migrate/issues/76)); der CHECK trägt einen SQL-Ausdruck (`<spalte> IN (…)`), der vom Dialekt abhängt, eine Ausnahme von der Regel „Prüfung statt Constraint“ (SPEC-254 Nr. 2); die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*` begrenzt; das Anlegen eines CHECK prüft jede Zeile der Tabelle und kann je nach Dialekt Zugriffe sperren (PostgreSQL: Sperre `ACCESS EXCLUSIVE`, P1 der Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md)), und die Referenz erzeugt kein `NOT VALID` (P1) |
| B — `type: enum` mit `values` (Inline) und eine Katalogform je Stand mit dem Namen, den PostgreSQL dem unbenannten CHECK gibt | Lief schon mit d-migrate 1.12.0; die Schemadatei bleibt frei von SQL-Ausdrücken | Zwei Formen je Stand (`schema.yaml` und Katalogform mit eigenem SHA-256); stützt sich auf eine Regel der DDL-Dokumentation („steht in der Ist-Seite ein alter Wertevorrat-CHECK mit Namen, gilt das als Beleg“, DDL, Z. 2325) und auf den Namen `obj_<typeId>_a_<attributeId>_check`, den PostgreSQL vergibt; dieser Name passt nur mit höchstens 50 Byte für `typeId` und `attributeId` in 63 Byte und ist nicht kollisionsfrei: Typ `foo` mit Attribut `a_bar` und Typ `foo_a` mit Attribut `bar` ergeben denselben Namen, PostgreSQL nummeriert den zweiten (`…_check1`), das Up-Skript löst dann mit `DROP CONSTRAINT IF EXISTS` nichts und legt einen zweiten CHECK an, und die Rücknahme blockiert mit Exit 8 (`POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN`); Up-Skript und blockierte Rücknahme belegt P6, die Nummerierung durch PostgreSQL und den zweiten CHECK belegt kein abgelegter Lauf |
| C — `type: enum` mit `values` (Inline), Ist-Datei ohne Namen des CHECK | Eine Datei je Stand; die Datenbank setzt die Liste beim Anfangsstand durch | Eine geänderte Liste blockiert d-migrate 1.13.0 Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`, weil die Datei den Namen des alten CHECK nicht kennt, und schreibt kein Skript (P8); ein entfernter Wert ebenso (P8); bis 1.12.2 legte es Datei gegen Datei nur den neuen, unbenannten CHECK an (`ADD CHECK`), ohne den alten zu lösen, mit Exit 0 und ohne Diagnose, und in PostgreSQL galten danach beide, der alte wies den zusätzlichen Wert ab (P8 mit 1.12.2, [d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)); gegen die Datenbank löst es den alten CHECK unter seinem Katalognamen (CHANGELOG, Z. 44 bis 50; AH 3.14, Z. 1721 bis 1729; `PostgresEnumCheckUpName.kt`, Z. 45 bis 53; kein abgelegter Lauf), das ist aber ein Plan gegen eine Datenbank und gehört nicht in den Build, der ohne Datenbank läuft; der Rückweg blockiert mit `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` (Exit 8, P8; mit 1.12.0 `ROLLBACK_NOT_POSSIBLE`, P6); `schema compare` meldet die Spalte als `enum(…) -> text` (P8); ungequotete Werte wie `OFF` und `ON` brechen das Lesen mit Exit 7 ab (P8, `ungequotet.out`), mit 1.12.2 las d-migrate sie als `'false'` und `'true'` (P8 mit 1.12.2, `V1.sql`) |
| D — Benannter Typ (`custom_types` mit `kind: enum` und `ref_type`, in PostgreSQL `CREATE TYPE … AS ENUM`) | Ein Typ der Datenbank, die Werteliste steht im Katalog | d-migrate beendet jede Änderung der Werte mit Exit 8 (`AlterCustomType`; P6 mit 1.12.0; am Tag `v1.13.0` rendert `PostgresDiffDdlGenerator.kt` die Operation nicht, Z. 23 f. und 176 f.); jede Änderung der Liste bliebe DDL von Hand, außerhalb von Stufe 2 und Manifest; ein versionierter Typname endet ebenfalls mit Exit 8, neben `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit `MANUAL_ACTION_REQUIRED`, `ROLLBACK_NOT_POSSIBLE` und `PG_USING_OVERLAY_MISSING` (P6); dass eine Freigabe (`--allow-destructive`) sie nicht auflöst, ist nicht abgelegt |
| E — `text` ohne CHECK, nur die UnitOfWork prüft die Liste | Kein CHECK, kein Name, keine Sperre beim Anlegen; jede Änderung der Liste ohne Skript | Keine Durchsetzung in der Datenbank: Ein Schreiber an der UnitOfWork vorbei setzt jeden Text, und ein Abzug trägt die Liste nicht |
| F — Eigenes DDL für den CHECK neben den erzeugten Skripten | Volle Kontrolle über Name, `NOT VALID` und Reihenfolge | Das Framework erzeugte selbst DDL, das nicht aus derselben Schemadatei stammt; eigener Code für Ersetzen und Rücknahme in jedem Dialekt (wie Option G der ersten Teilentscheidung, im Kleinen) |

Teilentscheidung 3: Wie wird ein entfernter oder umbenannter Wert eines Aufzählungstyps migriert?

| Option | Pro | Contra |
|---|---|---|
| **A — Strategieschritt `REPLACE_VALUE(attributeId, von, nach)` zwischen `expand` und `contract` (gewählt)** | Bestandswerte werden in Gruppen umgesetzt, wiederaufnehmbar wie jeder Migrationslauf; alter und neuer Stand bleiben bis zum Abschluss lesbar; keine Daten anderer Werte gehen verloren, keine Freigabe nötig | Ein weiterer Schritt in der geschlossenen Menge; zwei Läufe der Schema-App und ein Migrationslauf dazwischen |
| B — Nur `DROP` des Attributs und ein neues Attribut | Kein neuer Schritt | Entfernt die Werte aller Objekte, nicht nur die des entfernten Werts; destruktiv und freigabepflichtig für eine Änderung, die keine Daten verlieren muss |
| C — Ein entfernter Wert ist nie zulässig, Listen wachsen nur | Kein Bestand scheitert je am CHECK | Ein Umbenennen ist unmöglich, und ein fachlich weggefallener Wert bleibt für neue Objekte wählbar |
| D — Das Skript scheitert am Bestand, der Betreiber bereinigt vorher von Hand | Kein Schritt im Framework | Eine Änderung der Daten außerhalb des Verfahrens, ohne Audit und nicht reproduzierbar; der Lauf der Schema-App hängt von einem Schritt ab, den kein Nachweis erfasst |

Teilentscheidung 4: Welchen Typ hat die Spalte eines pseudonymisierten Attributs? Grundlage sind P5 und
`isSafeImplicitCast` am Tag `v1.13.0`, also der Generator der Referenzbestückung.

| Option | Pro | Contra |
|---|---|---|
| **A — `text` ohne `max_length`, auch bei `@Size(max)` am Attribut (gewählt)** | Jeder zulässige Wechsel nach SPEC-241 Nr. 1 lässt die Spalte unverändert oder entfernt ihre Länge, und beides erzeugt der Generator der Referenz ohne Overlay (P5, `isSafeImplicitCast`); kein Overlay und kein eigenes DDL; die Pseudonymisierung eines bestehenden Textes ist mit jeder Höchstlänge und ohne Höchstlänge baubar ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b)) | Die Datenbank begrenzt die Länge der Spalte nicht; ein Schreiber an der UnitOfWork vorbei kann längeren Text setzen, wie bei jeder Prüfung statt Constraint (SPEC-254 Nr. 2); der Wechsel eines Attributs mit `@Size(max)` entfernt die Länge der Spalte und ist mit der Referenz nicht umkehrbar (`irreversible`, SPEC-278 Anm. 4, SPEC-282; `SCHEMA-E2E-011`) |
| B — `text` mit `max_length` gleich `PSEUDONYM_COLUMN_MAX_LENGTH` (128) und ein Overlay mit `USING` für den Wechsel | Die Datenbank begrenzt die Länge der Form | Ein Overlay ist ein SQL-Fragment des Frameworks neben der Schemadatei, nicht aus ihr erzeugt und je Dialekt zu pflegen (wie Option F der zweiten Teilentscheidung); ohne Overlay endet der Wechsel eines Textes ohne `@Size(max)` oder mit größerer Höchstlänge mit Exit 8 (neue bzw. kleinere `max_length`, P5) |
| C — `text` mit `max_length` 128 wie bei der Formtabelle, der Wechsel nur für Attribute mit `@Size(max)` von höchstens 128 | Die Datenbank begrenzt die Länge; der Wechsel ist eine größere Länge, die der Generator der Referenz ohne Overlay erzeugt (P5, `isSafeImplicitCast`) | Ein Text ohne `@Size(max)` oder mit größerer Höchstlänge ließe sich nicht pseudonymisieren, obwohl [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b) die Pseudonymisierung eines bestehenden Attributs zusagt; die größere Länge ist wie bei A nicht umkehrbar |
| D — `max_length` der Spalte gleich `@Size(max)` des Attributs | Beim Wechsel ändert sich die Spalte nicht, solange `@Size(max)` bleibt | Die Form (bis 111 Zeichen, SPEC-263) passt nicht in eine kürzere Spalte; die Länge der Spalte folgte dem Klartext, den sie nicht trägt |

Teilentscheidung 5: Legt das Framework den Generator der Skripte fest? Grundlage ist der Auftrag, die Wahl der
Werkzeuge nur in der Referenzanwendung zu treffen (SPEC-187), die Port-Lösung für den Runner
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)) und die Proben P1 bis P8 der Referenzbestückung.

| Option | Pro | Contra |
|---|---|---|
| **A — Vertrag des Frameworks (SPEC-295) mit d-migrate als Generator der Referenzbestückung (gewählt)** | Die Werkzeugwahl trifft nur die Beispielimplementierung, wie beim Runner; kein veröffentlichtes Artefakt des Frameworks und kein Betriebsadapter trägt einen Generator in seiner Lieferkette; die Grenzen der Referenz (P5 und P8, [d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)) werden keine Regeln des Frameworks, und die Fehler [d-migrate#79](https://github.com/pt9912/d-migrate/issues/79) und [d-migrate#80](https://github.com/pt9912/d-migrate/issues/80), die 1.13.0 behebt, hätten es werden müssen; die Kompatibilität bleibt fachlich (SPEC-255 Nr. 3); Determinismus, Abgeschlossenheit, destruktiv nur mit Freigabe, Werteliste, kein Teilergebnis und Umkehrbarkeit sind mit jedem Generator prüfbar (`GEN-01` bis `GEN-10`, `SCHEMA-E2E-032`); ein Wechsel ändert nur die Dokumentation der Referenzanwendung | Ein Vertrag mit zehn Regeln, ein Test-Generator und ein Adapter der Bestückung sind zu pflegen; der Vertrag ist der kleinste gemeinsame Nenner, eine Fähigkeit eines Werkzeugs darüber hinaus nutzt das Framework nicht; Kompatibilität und Erzeugbarkeit können auseinanderfallen: Mit der Referenz erzeugt d-migrate seit 1.13.0 die Erweiterung von `@Decimal`, aber nicht ihre Rücknahme; `irreversible` meldet d-migrate nicht, der Adapter bestimmt es aus beiden Dateien (`TEXT_LENGTH_WIDENED`, `DECIMAL_WIDENED`; SPEC-282); das Format bleibt das eines fremden Werkzeugs, das ein anderer Generator lesen muss; den Wechsel des Generators bei einem Repository mit bestehenden Skripten legt das Framework nicht fest (SPEC-295 Nr. 7) |
| B — d-migrate fest im Framework (bisheriger Stand) | Kein Vertrag, kein Adapter, kein Test-Generator; Kommandos, Optionen und Exit-Codes stehen unmittelbar in der Spezifikation; eine Abbildung weniger | Jede Installation erbt d-migrate mit seiner Lieferkette: ein Release ohne Signatur (P7), eine junge Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.13.0 am 2026-11-24, CHANGELOG Z. 6580 und Z. 10) und ein Autor, der nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt); die Grenzen des Werkzeugs würden Regeln des Frameworks (bis 1.12.2 jede Änderung von `@Decimal` inkompatibel und `make schema-verify` mit `ENUM` stets `FAIL`, mit 1.13.0 weiterhin jede Verengung von `@Decimal` und jede neue oder kleinere Textlänge, P5); ein Wechsel ist eine Änderung des Frameworks; die Zusagen der Erzeugung sind nur mit diesem Werkzeug prüfbar; widerspricht der Regel, die Werkzeugwahl nur in der Referenzanwendung zu treffen, die ADR-0032 für den Runner umsetzt |
| C — Eigener Generator im Framework | Keine Fremdabhängigkeit; Grenzen wie bei `decimal`, Textlänge und Inline-`enum` liegen in eigener Hand; `irreversible` entsteht dort, wo die Differenz entsteht | Wir bauen und warten Planung, Differenz, DDL je Dialekt und Risikoklassifikation selbst (wie Option G der ersten Teilentscheidung); jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant; auch dieser Generator bindet jede Installation an eine Wahl des Frameworks |
| D — Nur das Format ohne Vertrag des Generators (das Framework legt Schemadatei, Form der Skripte und Manifest fest, wie die Skripte entstehen, bleibt der Bestückung) | Kleinste Festlegung; jede Bestückung ist frei | Die Felder `operationsTotal`, `destructiveCount`, `planFullyRollbackable` und `irreversible` im Manifest hätten keine festgelegte Bedeutung; Determinismus, destruktiv nur mit Freigabe, die Werteliste unter `ck_<spalte>` und das Verbot eines Teilergebnisses wären nicht prüfbar, und ein still falsches Skript wie das der Inline-`enum` (P8) fiele keinem Fall auf; Stufe 2 könnte das Ergebnis eines Generators nicht einheitlich auf `PASS`, `FAIL` und `ERROR` abbilden; der Austausch ließe sich nicht belegen |

Teilentscheidung 6: Wie liest die Schema-App die Struktur der Datenbank für die Strukturprüfung? Grundlage sind die
Entscheidung, Produkte nur in der Referenzbestückung zu wählen
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)),
die Proben P1 und P2 der Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md) und P2 und P4 dieser Ablage.

| Option | Pro | Contra |
|---|---|---|
| **A — Port `SchemaStructureReader` mit Vertrag (`STRUCT-01` bis `STRUCT-06`), ein Leser je Dialekt als Adapter, der Leser der Referenz für PostgreSQL (gewählt)** | Das Framework bleibt dialektneutral; was die Schema-App prüft, steht im Framework, wie ein Dialekt es liest, in der Bestückung; jeder Leser besteht dieselben Fälle (Katalogform wie `contype = 'n'` oder `= ANY (ARRAY[…])` ist durch `STRUCT-02` und `STRUCT-04` geprüft, nicht Regel des Frameworks); ein Test-Leser führt die Strukturprüfung ohne Katalog aus; ein Wechsel oder ein weiterer Dialekt ändert nur die Bestückung | Ein Port mit sechs Regeln, ein Test-Leser und ein Leser je Dialekt sind zu pflegen; der Port ist der kleinste gemeinsame Nenner (er führt keine Typen, die vergleicht nur `compare`); die Fälle brauchen eine Testdatenbank des Dialekts |
| B — Katalogabfrage für PostgreSQL fest im Persistenzadapter, ohne Port | Kein Port, kein Test-Leser, ein Code; der Katalog ist für PostgreSQL ausgelesen und belegt (P1 der Ablage zu ADR-0020) | PostgreSQL wird Festlegung des Frameworks, obwohl Produkte nur in der Referenz stehen; jeder weitere Dialekt ändert das Framework; Katalogformen von PostgreSQL (`contype = 'n'` ab 18, `= ANY (ARRAY[…])`) würden Regeln des Frameworks ohne Vertragsfall; die Strukturprüfung ließe sich ohne Katalog nicht prüfen |
| C — Nur die Metadaten der JDBC-Verbindung (`DatabaseMetaData`), ohne CHECKs | Dialektneutral, kein Katalog, kein eigener Leser | `DatabaseMetaData` hat keine Methode zu CHECK-Constraints (P2 der Ablage zu ADR-0020, `javap`): Die Wertemenge eines `ENUM` (Teilentscheidung 2) bliebe ungeprüft, ein fehlender oder abweichender `ck_<spalte>` fiele nicht auf, und gerade die Durchsetzung in der Datenbank wäre die Lücke der Strukturprüfung |
| D — Vergleich über `compare` des Generators (Fähigkeit des Vertrags, [`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 2) statt eines eigenen Lesers | Kein Leser im Framework; `compare` prüft auch die Typen | `compare` ist optional, nicht jeder Generator bietet es; der Lauf der privilegierten Schema-App riefe einen Container mit dem Generator und einer Verbindung zur Datenbank auf (Option E der ersten Teilentscheidung: ein Container-Daemon im Image der Schema-App, eine zusätzliche Vertrauensgrenze); mit der Referenz ein Werkzeug ohne Signatur des Releases im privilegierten Betrieb (Dokumentation der Referenzanwendung); das Ergebnis hängt an der Berichtsform des Werkzeugs, nicht an einem Vertrag des Frameworks |

Das Ausführungswerkzeug, seine Form in der Schema-App (Bibliothek im Prozess statt Container), seine Alternativen und
die Quellen und Vertrauensgrenzen der Artefakte der Referenzbestückung stehen in
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze).
Das Release `v1.13.0` von d-migrate trägt keine Signatur: keine Signaturdatei unter den Assets, keine Attestierung bei
GitHub und keine cosign-Tags am Digest. Der Index des Images führt eine unsignierte SLSA-Provenienz von BuildKit; sie
ist keine Signatur und sichert nicht gegen ein beim Erstbezug kompromittiertes Image
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 4 (a); Abfrage
P7). Die erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft. Das betrifft nur die
Referenzbestückung.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht des Generators und im Manifest, die Umkehrbarkeit dort mit der Angabe `irreversible`, die der
  Generator meldet (`GEN-08`), und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4, SPEC-295 Nr. 3).
- Positiv: Das Framework in der laufenden Anwendung führt nie DDL aus; beim Start prüft es, ob die registrierten Typen
  zum veröffentlichten Stand passen, mit `blf-persistence-jdbc` dazu das Versionszeichen, und verweigert sonst den
  Start. Das ausgelieferte Image enthält keinen Skriptgenerator, in der Referenzbestückung also kein d-migrate und
  keinen Oracle-Treiber; seine einzige Treiberabhängigkeit ist der JDBC-Treiber des Persistenzprodukts.
- Positiv: Die Wahl des Generators gilt nur für die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks,
  auch kein Betriebsadapter, legt einen fest. Ein anderer Generator ist zulässig, wenn er `GEN-01` bis `GEN-10` besteht;
  Schemaformat, Form der Skripte, Manifest, Prüfungen und Betriebsregel bleiben gleich
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 6). Die
  Kompatibilität einer Typänderung ist eine fachliche Regel und hängt nicht an seinen Grenzen (SPEC-255 Nr. 3).
- Positiv: Die Datenbank setzt die Werteliste eines `ENUM` unter einem Namen durch, den die Ableitung festlegt, und
  jede Änderung der Liste ist ein erzeugtes, transaktionales Skript mit Rücknahme-Skript; ein zusätzlicher Wert braucht
  keine Freigabe, ein entfernter keinen Datenverlust (`REPLACE_VALUE`), eine Umordnung kein Skript. Die Datei eines
  Stands ist seine Schemadatei; sie braucht keine eigene Form und keinen eigenen SHA-256, und `make schema-verify`
  vergleicht gegen dieselbe Datei.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette, je hinter einem Vertrag bzw. Port
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); ein Vertrag mit zehn Regeln, ein
  Test-Generator und der Adapter der Referenzbestückung sind zu pflegen, und der Vertrag erfasst kein Verhalten
  außerhalb seiner Regeln. Pins, Supply-Chain-Prüfung und der ungesicherte Erstbezug der Referenzbestückung stehen für
  den Runner in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md), für den Generator in der Dokumentation
  der Referenzanwendung
  und Nr. 5.
- Negativ (Referenzbestückung): Der Betreiberschritt `make schema-verify` gibt einem Werkzeug ohne Signatur des Releases
  eine Verbindung zur Datenbank der Installation. Mit der Rolle aus `CONNECT`, `USAGE` und `REFERENCES` liest ein beim
  Erstbezug kompromittiertes Image dort den Katalog, aber keine Zeile einer Tabelle, auch nicht die Formtabellen und den
  Tresor, und ändert nichts. Das Restrisiko steht in `THR-031`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); wer es nicht tragen will, lässt den
  optionalen Schritt aus, und die Strukturprüfung der Schema-App bleibt.
- Positiv: Die Strukturprüfung der Schema-App kennt keinen Dialekt: Das Framework legt fest, was sie prüft, und der
  Port `SchemaStructureReader` (`STRUCT-01` bis `STRUCT-06`) trennt das Lesen vom Vergleich; ein Test-Leser aus
  `blf-testing` führt sie ohne Katalog aus, und ein weiterer Dialekt bringt seinen Leser und besteht dieselben Fälle
  ([`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung)).
- Negativ: Ein Leser je Dialekt, ein Test-Leser und sechs Vertragsfälle sind zu pflegen; der Port führt keine Typen,
  die Strukturprüfung der Schema-App prüft sie nicht, und ein Katalog, den ein Leser falsch deutet (`STRUCT-06`
  verlangt einen Fehler statt eines Teilergebnisses), fiele erst im Vertragsfall auf. Der Leser der Referenz liest
  CHECKs aus `pg_constraint` mit `contype = 'c'`; eine künftige Version von PostgreSQL, die dort weitere Arten von
  Zeilen führt (18: `contype = 'n'` für `NOT NULL`), ändert nur diesen Leser, wenn `STRUCT-04` es anzeigt (P1 der
  Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md)).
- Positiv (Referenzbestückung): Die Rolle von `make schema-verify` sieht die CHECKs, und `schema compare` von d-migrate
  1.13.0 wertet den CHECK einer `ENUM`-Spalte in der Schreibweise von PostgreSQL (`= ANY (ARRAY[…])`) als gleich, wenn
  er denselben Wertevorrat wie `IN (…)` in der Datei aufzählt (`RawTextFolding.kt`, Z. 60 bis 66;
  `ConstraintDiffContract.kt`, `sameValueList`, Z. 70 bis 81; P2). Der Schritt endet bei passender Struktur mit `PASS`,
  auch für einen Stand mit `ENUM`-Spalte; ein anderer Wertevorrat, ein fehlender und ein zusätzlicher CHECK sind eine
  Abweichung (Exit 1, `SCHEMA_VERSION_MISMATCH`,
  [`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 g) (b)). Bis
  1.12.2 meldete `schema compare` jeden solchen CHECK als geändert, sodass der Schritt für einen Stand mit `ENUM` stets
  mit `FAIL` endete ([d-migrate#80](https://github.com/pt9912/d-migrate/issues/80), behoben in 1.13.0; CHANGELOG, Z. 56
  bis 64).
- Negativ: Die Rücknahme ist eine Vorwärtskorrektur; eine Rücknahme mit Prüfung des Zielzustands durch das Werkzeug
  und ein signiertes Plan-Artefakt gibt es nicht. Die Strukturprüfung der Schema-App prüft keine Typen; Typen vergleicht
  nur `compare`, wenn der Generator der Bestückung es anbietet.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es. Scheitert ein Skript, bleiben früher angewendete Skripte des Laufs
  angewendet; das fehlgeschlagene hinterlässt keinen Teilzustand, wenn der Generator für das Skript
  `planFullyRollbackable` `true` meldet (`GEN-07`,
  [`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4). Die Referenzbestückung
  erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in einer Transaktion laufen (AH 3.5, Z.
  890 bis 905; PostgresDiffRenderContext.kt, Z. 93 bis 111; in P1 `planHasImplicitCommitDdl: false` in jedem Bericht
  von `schema migrate`; SPEC-282).
- Negativ: Die Abbildung des `ENUM` verlangt von jedem Generator `GEN-04`; die Referenz erfüllt sie ab d-migrate 1.12.1
  für einen benannten CHECK an einer Textspalte. Der Vertragsfall `GEN-04` und die Fälle `SCHEMA-E2E-028` und
  `SCHEMA-E2E-029` prüfen sie in jedem Lauf gegen echtes PostgreSQL. Der CHECK trägt einen SQL-Ausdruck (`<spalte> IN
  (…)`, SPEC-254 Nr. 2), und die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*` begrenzt.
- Negativ (Grenze der Referenzbestückung): Eine geänderte Werteliste einer Inline-`enum` blockiert d-migrate 1.13.0
  Datei gegen Datei mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Exit 8, kein Skript), weil die Datei den Namen des alten
  CHECK nicht kennt (`PostgresEnumCheckUpName.kt`, Z. 24 bis 56; P8); bis 1.12.2 legte es still einen zweiten CHECK an,
  mit Exit 0 und ohne Diagnose (P8 mit 1.12.2, [d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)). Die
  Schemadatei verwendet die Form deshalb nicht
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 e)), und ein
  Generator, der die Werteliste unter `ck_<spalte>` so behandelte, fiele im Vertragsfall `GEN-04` durch.
- Negativ: Nicht jede Phase hat ein eigenes Skript. Ein Skript trägt die Phase, in der es entsteht, eine Phase ohne
  Änderung erzeugt keines, und ein Release nur mit neuen Snapshots migriert nichts. Prüfung des Digests und Ziel des
  Runners einer Phase beziehen sich deshalb auf das maßgebliche Skript: das letzte bis einschließlich dieser Phase
  dieses Release, ohne eigenes Skript das letzte davor; gleicht sein `persistenceSchemaDigest` der Datei der Phase
  nicht, gehört das Image nicht zu den Typmodulen (Exit 2). `contract` entsteht gegen die Datei von `expand` desselben
  Release ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2,
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4).
- Negativ (Referenzbestückung): Ändert ein Skript die Werteliste eines `ENUM`, prüft PostgreSQL beim Anlegen des CHECK
  jede Zeile der Tabelle und hält dabei die Sperre `ACCESS EXCLUSIVE` (P1 der Ablage zu
  [ADR-0020](0020-persistenz-und-messagingprodukt.md)); der Generator der Referenz erzeugt kein `NOT VALID` (P1). Für
  die Dauer der Prüfung einer großen Tabelle sind Zugriffe auf sie blockiert
  ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 d)).
- Negativ: Der Generator übernimmt Namen unverändert (`GEN-05`); die Referenz prüft keine Namenslänge (P3), und das
  neutrale Format drückt weder Namensräume noch Rollen aus. Die Längen hält die eigene Festlegung
  ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), Namensraum und Rolle des Tresors legt der
  Betreiber an ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr.
  7).
- Negativ (Grenze der Referenzbestückung): Ohne Overlay erzeugt d-migrate 1.13.0 die Typänderung einer Spalte nur für
  `text` ohne neue oder kleinere Länge, für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal`,
  bei der `scale` und `precision − scale` nicht kleiner werden (`PostgresDiffSqlBuilders.kt`, `isSafeImplicitCast`, Z.
  224 bis 244, Zweig `decimal` Z. 235 bis 241; `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; P5; bis 1.12.2
  blockierte es auch diese Erweiterung, [d-migrate#79](https://github.com/pt9912/d-migrate/issues/79), CHANGELOG Z. 24
  bis 28). Jede Verengung eines `decimal`, jede andere Änderung von `precision` oder `scale` und jede neue oder kleinere
  `max_length` endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`, P5), also mit `BLOCKED` und in Stufe 2 mit `FAIL` und
  `SCHEMA_GENERATION_BLOCKED`
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 b) und d)).
  Im Framework ist die Erweiterung von `@Decimal` kompatibel und mit der Referenz erzeugbar; die Verengung und jede
  andere Änderung von `@Decimal` ist inkompatibel und kein Schritt der Strategie deckt sie ab: Die Schema-App
  klassifiziert sie als `SCHEMA_INCOMPATIBLE`, Stufe 2 ruft den Generator mit der Differenz, und der meldet `BLOCKED`
  ([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 3 (g)); eine
  kleinere Länge und ein neues `@Size(max)` sind inkompatibel
  ([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie) Nr.
  3; `SCHEMA-E2E-031`).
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
- Negativ (Referenzbestückung): Der Fingerabdruck-Tag von d-migrate steigt mit 1.13.0 auf `schema-fingerprint-v25`;
  Rücknahme-Skripte und Pläne einer früheren Version scheitern an der Prüfung des Algorithmus und sind neu zu erzeugen
  (CHANGELOG, Z. 37 bis 43; die Kopfzeile des Rücknahme-Skripts trägt Version und Tag, P1, `R2.sql`). Die Schema-App
  führt nie ein Rücknahme-Skript aus
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 a)); bei einem Wechsel
  der Version sind die beigelegten Rücknahme-Skripte der betroffenen Skripte neu zu erzeugen.
- Negativ: Die Datenbank begrenzt die Länge der Spalte eines pseudonymisierten Attributs nicht; die Länge der Form
  hält ihr Format (höchstens 111 Zeichen,
  [`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), `@Size` prüft die UnitOfWork am Klartext.
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)). Wer den
  Generator austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung) und besteht dieselben Fälle
  (SPEC-295 Nr. 5).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte zweimal erzeugt byte-gleich, Prüfung der Schemadatei gegen das Schemaformat, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Generator-Contract-Test | `GEN-01` bis `GEN-10` gegen den Generator der Bestückung und den Test-Generator, `GEN-10` nur bei `compare`; ein fehlender, doppelter oder nicht ausführbarer Fall blockiert ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 5) | `make contract-test` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023`, `SCHEMA-E2E-024`, `SCHEMA-E2E-026`, `SCHEMA-E2E-028`, `SCHEMA-E2E-029`, `SCHEMA-E2E-031` und `SCHEMA-E2E-032` laufen in beiden Runtimes gegen eine echte Testdatenbank bzw. in Stufe 2 Datei gegen Datei: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, auch mit einem weiteren ausstehenden Skript, destruktive Änderung, Abweichung, Prüfsummenabweichung auch einer veränderten oder fehlenden Datei eines Stands im Image, Versionszeichen, Plan, Spalte eines pseudonymisierten Attributs ohne Länge, `ENUM` mit zusätzlichem Wert, mit Umordnung ohne Skript, mit Rücknahme gegen Bestand und mit entferntem Wert im Fixture nach `SCHEMA-E2E-019` (in beiden Fällen prüft die Strukturprüfung aus dem Katalog genau den CHECK `ck_a_state` mit der neuen Wertemenge), dessen Phase `expand` kein eigenes Skript hat, Erweiterung von `@Decimal` mit Skript und `irreversible` (`DECIMAL_WIDENED`), deren Rücknahme mit `SCHEMA_GENERATION_BLOCKED` endet, Verengung von `@Decimal`, die in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` endet, nicht umkehrbare Erweiterung einer Textlänge, deren Rücknahme mit `SCHEMA_GENERATION_BLOCKED` endet, und Austausch des Generators gegen den Test-Generator mit gleichem Ergebnis ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Strukturprüfung der Schema-App ohne Unterschied, je `ENUM`-Spalte genau der CHECK `ck_<spalte>` mit der Wertemenge des Stands und kein weiterer; optional `compare` des Generators der Bestückung gegen die Datei des aktiven Stands mit einer nur lesenden Rolle, mit der Referenz und der Rolle mit `REFERENCES` `PASS` bei passender Struktur, auch für einen Stand mit `ENUM` (Dokumentation der Referenzanwendung) ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen jeden Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)); `STRUCT-01` bis `STRUCT-06` gegen den Strukturleser der Bestückung und den Test-Leser, ein fehlender, doppelter oder nicht ausführbarer Fall blockiert ([`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung) Nr. 3) | `make contract-test` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein anderer Generator als der der Referenzbestückung `GEN-01` bis `GEN-10` und `SCHEMA-E2E-032` besteht und für die
  Referenz in Frage kommt: dann die Wahl der fünften Teilentscheidung für die Bestückung erneut bewerten (ein Wechsel
  ändert nur die Dokumentation der Referenzanwendung); ebenso, wenn ein Vertragsfall gegen die Bestückung fehlschlägt;
- ein Generator verlangt wird, der eine der Regeln `GEN-01` bis `GEN-10` nicht erfüllen kann, oder ein Generator eine
  Fähigkeit bietet, die das Framework nutzen soll und die der Vertrag nicht kennt: dann den Vertrag erneut bewerten;
- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert, zwei Erzeugungen derselben
  Skripte nicht mehr byte-gleich sind (`make schema-check` schlägt bei zweimaliger Erzeugung fehl) oder für PostgreSQL
  eine Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes` gesetzt ist; bei einer
  inkompatiblen Änderung des Formats auch die Festlegung auf das neutrale Schemaformat (fünfte Teilentscheidung);
- d-migrate den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte ändert (Ersetzen unter seinem Namen,
  Rückweg, derselbe Wertevorrat in anderer Schreibweise, `NOT VALID`) oder der Vertragsfall `GEN-04`, `SCHEMA-E2E-028`
  bzw. `SCHEMA-E2E-029` nach einem Versionssprung fehlschlägt: dann die zweite Teilentscheidung erneut bewerten, bei
  `NOT VALID` auch die Sperre beim Anlegen des CHECK;
- d-migrate eine geänderte Inline-`enum` Datei gegen Datei erzeugt, statt sie mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` zu
  blockieren ([d-migrate#81](https://github.com/pt9912/d-migrate/issues/81)), und das Skript den alten CHECK löst (der
  Name läge dann in der Datei oder in einer Form, die der Generator ohne Datenbank kennt): dann Option C der zweiten
  Teilentscheidung erneut bewerten;
- d-migrate eine neue oder kleinere `max_length` oder die Verengung eines `decimal` ohne Overlay erzeugt oder die
  Rücknahme einer Erweiterung nicht mehr blockiert: dann die vierte Teilentscheidung und die Gründe
  `TEXT_LENGTH_WIDENED` und `DECIMAL_WIDENED` der Bestückung
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 c)) erneut
  bewerten;
- die Referenzbestückung auf eine Version von d-migrate wechselt oder die Optionen B bis D der zweiten Teilentscheidung
  erneut bewertet werden: dann die Proben P1 bis P8 mit dem neuen Image wiederholen, weil P6 nur 1.12.0 belegt und P4
  Skripte aus 1.12.1;
- ein weiterer Dialekt neben dem der Referenzbestückung verlangt wird
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)): dann braucht er einen Strukturleser, der
  `STRUCT-01` bis `STRUCT-06` besteht (Teilentscheidung 6), und einen Generator, der `GEN-01` bis `GEN-10` besteht; der
  CHECK `ck_<spalte>` trägt den Ausdruck `<spalte> IN (…)`, den nicht jeder Dialekt gleich wiedergibt;
- ein Fall `STRUCT-01` bis `STRUCT-06` gegen den Leser der Bestückung fehlschlägt, etwa weil PostgreSQL im Katalog eine
  weitere Art von Zeilen führt, oder `DatabaseMetaData` eine Methode zu CHECK-Constraints erhält: dann Teilentscheidung
  6 erneut bewerten (Option C);
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (der Port kennt sie nicht,
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md));
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt (die
  unsignierte SLSA-Provenienz im Index des Images von 1.13.0 leistet das nicht), oder der Vergleich in `make
  schema-verify` mehr Rechte als `CONNECT`, `USAGE` und `REFERENCES` braucht, etwa weil eine Version von d-migrate
  Zeilen liest.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
