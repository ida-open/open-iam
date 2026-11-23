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
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)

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
([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)). Zitiert ist
d-migrate am Tag `v1.12.1` nach seinem Anwenderhandbuch (im Folgenden AH), den Regeln seiner DDL-Erzeugung (im
Folgenden DDL) und seinem Quelltext.

Ein Aufzählungstyp (`ENUM`) trägt eine Werteliste, die sich mit den Typen ändert. Setzt nur die UnitOfWork sie durch,
nimmt die Datenbank von einem Schreiber an ihr vorbei jeden Text an. Setzt die Datenbank sie mit einem CHECK durch,
muss jede Änderung der Liste als erzeugtes Skript den alten CHECK ersetzen, Datei gegen Datei ohne Blick auf eine
Datenbank. Bis 1.12.0 ging dabei ein benannter CHECK an einer Textspalte bei geänderter Werteliste still verloren:
`schema migrate` löste ihn und legte keinen neuen an, mit Exit 0 und ohne Diagnose
([d-migrate#76](https://github.com/pt9912/d-migrate/issues/76)). Version 1.12.1 behebt das: Der CHECK bleibt ein
gewöhnlicher Constraint, eine geänderte Liste ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` unter seinem Namen, der
Rückweg das Spiegelbild (CHANGELOG des Tags, Abschnitt „Fixed“; DDL §3.6 „Wertevorrat einer Spalte: Spaltenänderung
oder Constraint“). Deshalb pinnt die Werkzeugkette 1.12.1, als Image der JVM
`ghcr.io/pt9912/d-migrate:1.12.1@sha256:9bf3e144ec8311c0ebe8c6c60ffb2081582f3c987f18a6ca5cd012e7b97bb604`
([`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)). Proben mit
diesem Image am 2026-11-23 belegen das Verhalten Datei gegen Datei, im Vergleich gegen eine Datenbank PostgreSQL 18 und
bei der Ausführung der erzeugten Anweisungen dort; Image, Ablage und Umfang jeder Probe stehen unter „Belege“ am Ende
dieses Abschnitts, und jede Aussage über das Verhalten von d-migrate nennt ihren Beleg (P1 bis P4 oder eine Stelle des
Quelltexts bzw. der Dokumentation am Tag).

Entscheidungsdruck: Ohne ein festgelegtes Verfahren entstünde in jeder Installation ein eigenes Schema, die Version von
Typen und Datenbank ließe sich nicht prüfen, und eine inkompatible Typänderung träfe die Datenbank erst im Betrieb. Eine
Fehlentscheidung betrifft Daten: Eine falsch erzeugte Migration kann Spalten entfernen oder die Datenbank in einem
Teilzustand lassen. Hinzu kommt, was ins ausgelieferte Image gehört: Ein Werkzeug, das die DDL nur erzeugt, braucht der
Lauf der Schema-App nicht, und jede Form des Releases von d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter
den Oracle Free Use Terms and Conditions, die nicht in der Lizenzpolicy stehen
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 5); als
Bestandteil eines ausgelieferten Images unterläge er ihr
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

**Belege.** Quelltext und Dokumentation sind am Tag `v1.12.1` des Repositorys von d-migrate gelesen
(`git show v1.12.1:<pfad>`): AH ist `v1.12.1:docs/user/anwenderhandbuch.md`, DDL ist
`v1.12.1:spec/ddl-generation-rules.md` (§3.6 ab Z. 498, Abschnitt „Wertevorrat einer Spalte“ ab Z. 568), der Leser
für PostgreSQL ist
`v1.12.1:adapters/driven/driver-postgresql/src/main/kotlin/dev/dmigrate/driver/postgresql/PostgresTableMetadataQueries.kt`.
Die Proben liegen nicht im Repository, sondern in der Arbeitsablage der Korrekturläufe vom 2026-11-23, je Probe ein
Verzeichnis mit den Ein- und Ausgaben; P1 bis P3 enthalten den Aufruf (`dm.sh`), P1 und P3 eine `README.txt`.
PostgreSQL lief dort ohne Verbindung nach außen.

| Beleg | Image (Form) | Gegenstelle | Ablage | Was die Probe zeigt |
|---|---|---|---|---|
| P1 | `ghcr.io/pt9912/d-migrate:1.12.1@sha256:9bf3e144ec8311c0ebe8c6c60ffb2081582f3c987f18a6ca5cd012e7b97bb604` (JVM) | `postgres:18-alpine` (18.7) | `r6b-probe/` | Datei gegen Datei: Anfangsstand mit `schema generate --deterministic`; geänderte Werteliste in einer von drei Tabellen mit `ck_a_state` ergibt `DROP CONSTRAINT` und `ADD CONSTRAINT` nur dort, Rückweg spiegelbildlich, `destructiveCount` 0, `planHasImplicitCommitDdl: false`, kein `NOT VALID`, kein `BEGIN`; umgeordnete Liste 0 Anweisungen; zweimal erzeugt byte-gleich. In PostgreSQL (`pg_constraint.out`): derselbe Name in drei Tabellen und ein Name mit 45 Byte ungekürzt angelegt. `schema compare` mit der Rolle aus `CONNECT`, `USAGE` und `REFERENCES` gegen die Vergleichsform meldet keinen CHECK, obwohl die Datenbank sie führt (`cmp-verifier.out`). Mit der Eigentümerrolle (`cmp-owner.out`, `Vdb.sql`) vertauscht `schema compare` die Ausdrücke gleichnamiger CHECKs, und `schema migrate --target db:` plant gegen die unveränderte Datenbank für jede der drei Tabellen `DROP` und `ADD`. Das Rücknahme-Skript trägt `"createdByVersion":"d-migrate (dev)"` |
| P2 | wie P1 | `postgres:18-alpine` | `issue-ck/`, als Reproduktion in [d-migrate#77](https://github.com/pt9912/d-migrate/issues/77) | Zwei Tabellen mit CHECK gleichen Namens und verschiedenen Listen, aus derselben Datei angelegt: `schema migrate --target db:` plant 4 Anweisungen, bei jedem Lauf wieder; mit verschiedenen Namen 0 |
| P3 | wie P1; PostgreSQL `postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` | PostgreSQL 18.7 | `k6adr/` | `--version` meldet `d-migrate version 1.12.1`. Namen mit 72 und 75 Byte: `schema validate` und `schema generate` enden mit Exit 0, ohne Warnung, ungekürzt; `schema migrate` kennt `--deterministic` nicht. In PostgreSQL (`pg/run.out`): das Rücknahme-Skript aus P1, das die Werteliste verengt, scheitert an einer Zeile mit dem entfernten Wert in seiner Transaktion („violated by some row“), der CHECK bleibt mit der alten Liste, und `pg_get_constraintdef` gibt sie als `= ANY (ARRAY[…])` wieder |
| P4 | `ghcr.io/pt9912/d-migrate:1.12.0@sha256:308f27753036c9cc423f716b9fc4c9e68016543a8003ecd2f8282e05a2ee6491` (JVM) | keine | `enumprobe/`, `r5b-probe/in/col*` | Optionen B bis D der zweiten Teilentscheidung, Datei gegen Datei; ein Lauf in PostgreSQL ist dazu nicht abgelegt |

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Format von d-migrate aus den Snapshots, die Erzeugung der DDL
als versionierte Skripte durch d-migrate im Build (Container per Digest, ohne Datenbank) und die Ausführung dieser
Skripte über den austauschbaren Port `SchemaMigrationRunner` im Image der Schema-App, die selbst migriert, mit einem
Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen prüft, ohne selbst DDL auszuführen**.
Den Port und die Wahl des Werkzeugs dahinter begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Einen
Aufzählungstyp bildet sie nach der Teilentscheidung unten als Textspalte mit einem benannten CHECK ab. Im Build
erzeugt d-migrate die Skripte: den Anfangsstand als vollständiges DDL der Schemadatei mit
`schema generate --deterministic`, jeden Folgestand mit `schema migrate` und `--report-format yaml` als Differenz
gegen die Datei des Stands des letzten Skripts vor dieser Phase (für `contract` gegen die Datei von `expand` desselben
Release), Datei gegen Datei ohne Datenbank. `schema migrate` kennt `--deterministic` nicht; dass zwei
Erzeugungen byte-gleiche Skripte und Berichte ergeben, prüft `make schema-check` in jedem Lauf
([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)). Name und Ablage der Skripte
(`V<n>__<d>.sql`) sind eine eigene Festlegung der Spezifikation, die `make schema-scripts` über die Ausgabepfade setzt;
ein Runner erhält Nummer, Name und Inhalt über den Port. Die Skripte liegen im Repository, sind im Pull Request
prüfbar und tragen ihren SHA-256 im Manifest und im Release-Nachweis
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält einen Runner
hinter dem Port, den JDBC-Treiber, die Skripte und das Manifest, aber kein d-migrate und damit keinen Oracle-Treiber;
Artefakte und Images sind per SHA-256 bzw. Digest gepinnt
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Die Werte der Referenzbestückung stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette); ihre Wahl und ihre
Folgen begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md). Die Schema-App prüft vor jeder Änderung
die Skripte, den Verlauf des Runners und die Struktur, lässt den Runner `migrate` ausführen und schreibt danach das
Versionszeichen; der Verlauf des Runners ersetzt das Versionszeichen der Anwendung nicht, denn dieses bindet den Digest
des Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die Rolle mit DDL-Rechten gehört der Schema-App. Das
Framework führt im Prozess der Anwendung nie DDL aus und braucht dort keine DDL-Rechte
([`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a)); welche
Rechte der Betreiber der Rolle gibt, mit der die Anwendung verbunden ist, legt das Framework nicht fest. Destruktive
Operationen sind ohne ausdrückliche Freigabe nicht ausführbar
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
erfolgreichen Skript und der Strukturprüfung setzt sie das Versionszeichen und veröffentlicht die Snapshots des
früheren Stands mit dem Grund `ROLLBACK` im Lebenszyklus des Snapshots, den das Nachladen liest. Bestand, der eine
Bedingung des früheren Stands verletzt, weist sie vor jeder Änderung ab: Was die Datenbank nicht selbst erzwingt,
zählt sie vorab (Nr. 7 g)), eine verengte Länge eines pseudonymisierten Attributs weist sie stets ab (Nr. 7 h)), und
scheitert das Skript an Bestand, den die Datenbank prüft, bleiben Versionszeichen, Snapshots und Bestand unverändert
(Nr. 7 d)). Das von d-migrate erzeugte
Rücknahme-Skript liegt als Artefakt
bei, die Schema-App führt es nie aus. Die Schema-App migriert das Schema des mitgelieferten Adapters; wie
eine eigene Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest, es verlangt nur die
Port-Verträge ([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)), und die
Skripte liegen dafür als Hilfsartefakt vor.

**Aufzählungstyp (Teilentscheidung 2).** Die Schemadatei führt die Spalte eines `ENUM` als `type: text` und in
`constraints` ihrer Tabelle genau einen benannten CHECK
`{ name: ck_<spalte>, type: check, expression: "<spalte> IN ('A', 'B')" }`, also `ck_a_<attributeId>`, mit den Werten
aufsteigend nach der Bytefolge ihrer Namen in UTF-8; `type: enum` und `custom_types` führt sie nicht
([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 a)). Die
Reihenfolge der Deklaration führt nur der Snapshot (`enumValues`), und die UnitOfWork prüft die Werteliste zusätzlich.
Den Namen legt die Ableitung fest, nicht PostgreSQL: Er ist je Tabelle eindeutig, weil `attributeId` je Typ eindeutig
ist, PostgreSQL verlangt für ihn über Tabellen hinweg keine Eindeutigkeit, und er hat höchstens 45 Byte
([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Weil der Ausdruck die Namen der Konstanten als
Zeichenketten in SQL trägt, entsprechen sie `[A-Za-z][A-Za-z0-9_]*`
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 2). Eine geänderte Liste
ergibt in Stufe 2 `DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, das Rücknahme-Skript dasselbe mit der alten
Liste, beides mit `destructiveCount` 0 (P1); eine reine Umordnung der Konstanten ändert die Datei nicht und erzeugt kein
Skript, nur einen neuen Snapshot (Nr. 11 b) und c)). Die Datei eines Stands unter `schema/states/`, gegen die Stufe 2
das nächste Skript erzeugt, ist byte-gleich `schema.yaml` dieses Stands; ihr SHA-256 ist der `persistenceSchemaDigest`
ihres Skripts, sie liegt im Image der Schema-App, und die Schema-App prüft sie vor jedem Datenbankzugriff gegen diesen
Digest ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4 (a)). Die
Strukturprüfung der Schema-App liest je `ENUM`-Spalte den CHECK `ck_<spalte>` aus dem Katalog von PostgreSQL, weil die
Metadaten der JDBC-Verbindung keine CHECKs führen, und vergleicht seine Werte mit der Datei des Stands als Menge, weil
PostgreSQL die Liste in der Form `= ANY (ARRAY[…])` wiedergibt (P3); ein fehlender CHECK, einer mit anderer Wertemenge
und einer, den die Datei nicht führt, sind eine Abweichung (Nr. 4 (d)).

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
`SCHEMA_MIGRATION_BLOCKED`; der alte CHECK bleibt stehen (P3).

**Zweiter Einsatzort von d-migrate.** Außerhalb der fünf Stufen kann der Betreiber die Datenbank mit
`make schema-verify` gegen die Vergleichsform des aktiven Stands vergleichen (`schema compare`); der Vergleich prüft
auch die Typen der Spalten und ist darin genauer als die Strukturprüfung der Schema-App
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2). Der Schritt ist
optional, gehört nicht zum Lauf der Schema-App und hat eine eigene Vertrauensgrenze: Er ruft dasselbe per Digest
gepinnte Image in einem eigenen Container auf, mit Zugangsdaten über `credentialRef`, nie im Klartext, und mit einer
eigenen Rolle, die nur `CONNECT` auf die Datenbank, `USAGE` auf das Schema und `REFERENCES` auf die Tabellen der
Schemadatei hat: kein `SELECT`, kein Schreibrecht, kein `CREATE` und keine Mitgliedschaft in einer anderen Rolle
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2 a)). Der Leser von
d-migrate liest für den Vergleich nur `information_schema` und `pg_catalog` und keine Zeile einer Tabelle (Quelltext
des Lesers); ohne ein Recht außer `SELECT` zeigte `information_schema` die Constraints nicht. Die CHECKs der
`ENUM`-Spalten sieht diese Rolle nicht, weil `information_schema` sie nur dem Eigentümer zeigt (P1); deshalb ist die
Vergleichsform `schema.yaml` des Stands ohne diese CHECKs, mit eigenem SHA-256 im Manifest
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 d)), und die
Wertelisten prüft die Strukturprüfung der Schema-App. Damit hat d-migrate dort, anders als im Build, eine Verbindung
zur Datenbank der Installation, aber kein Recht auf deren Daten.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Start des Frameworks, mit den
Akteuren und der Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

Teilentscheidung 1: Wie entsteht die Migration, und wo läuft sie?

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, d-migrate erzeugt im Build die Skripte, ein Runner führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Erzeugungswerkzeug und keinen Oracle-Treiber, nur den JDBC-Treiber des Persistenzprodukts; der Runner ist austauschbar (ADR-0032); bei eigener Persistenz liegen die Skripte als Hilfsartefakt vor; im Lauf der Schema-App hat d-migrate keine Verbindung zur Datenbank | Zwei Werkzeuge in der Kette; Abhängigkeit von d-migrate, dessen Autor nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt), mit junger Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.12.1 am 2026-11-23, laut CHANGELOG des Tags) und einem Format `schema_format: "1.0"` (AH Anhang F.1), das sich ändern kann; keine Rücknahme durch den Port; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; die Strukturprüfung der Schema-App ist enger als der Vergleich von d-migrate (Typen prüft nur der Betreiberschritt `make schema-verify`, der d-migrate mit einer Verbindung zur Datenbank aufruft); die Byte-Gleichheit der Skripte sagt das Werkzeug nur für `schema generate` mit `--deterministic` zu (Laufzeit-Zeitstempel entfallen, AH 3.2); `schema migrate` kennt die Option nicht, und `make schema-check` prüft die Gleichheit zweier Erzeugungen in jedem Lauf |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben |
| C — Dieselbe Erzeugung, ein bestimmtes Ausführungswerkzeug (Flyway oder Liquibase) fest im Framework | Ein Werkzeug, kein Port | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; Vergleich und Begründung der Port-Lösung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) |
| D — d-migrate im Image der Schema-App ausführen (Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das Image trägt d-migrate mit seinen Abhängigkeiten, darunter `ojdbc11` unter den Oracle Free Use Terms, die nicht in der Lizenzpolicy stehen und als Bestandteil eines ausgelieferten Images unter sie fielen (SPEC-196); zwei Artefaktformen (Native Binary für Linux nur `linux-x64`, gegen glibc gelinkt, laut README des Tags; Fat JAR) mit eigenen E2E-Läufen; ein Werkzeug mit junger Versionsgeschichte und ohne Signatur des Releases (SPEC-282 Nr. 4) im privilegierten Betrieb |
| E — d-migrate als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Teilentscheidung 2: Wie bildet die Schemadatei einen Aufzählungstyp ab? Grundlage sind Quelltext, CHANGELOG und
DDL-Regeln von d-migrate am Tag `v1.12.1` und die Proben P1 bis P3 mit dem gepinnten Image (JVM) am 2026-11-23: Datei
gegen Datei, im Vergleich gegen eine Datenbank PostgreSQL 18 und mit den erzeugten Anweisungen in PostgreSQL 18
(derselbe Name in drei Tabellen, Rücknahme gegen Bestand in einer Transaktion). Die Optionen B bis D stützen sich auf
die Probe P4 mit 1.12.0. Der CHANGELOG von 1.12.1 sagt, ein `enum` im Soll verhalte sich wie bisher; einen benannten
Typ (`custom_types`) nennt er nicht. Dass sich die Optionen B bis D unter 1.12.1 wie unter 1.12.0 verhalten, ist nicht
belegt.

| Option | Pro | Contra |
|---|---|---|
| **A — `text` mit genau einem benannten CHECK `ck_<spalte>` in `constraints` der Schemadatei, Werte sortiert (gewählt)** | Die Datenbank setzt die Werteliste durch, auch gegen einen Schreiber an der UnitOfWork vorbei; den Namen legt die Ableitung fest, er ist je Tabelle eindeutig und kurz (höchstens 45 Byte), kein Name von PostgreSQL; die Datei eines Stands ist sein `schema.yaml`, ohne zweite Form und ohne eigenen SHA-256; d-migrate erzeugt alle Anweisungen (`DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, Rückweg spiegelbildlich, `destructiveCount` 0), das Framework kein eigenes DDL (P1); derselbe Wertevorrat in der Schreibweise von PostgreSQL (`= ANY (ARRAY[…])`) ergibt in `schema migrate` gegen die Datenbank keine Anweisung, solange der Name des CHECK im Schema nur einmal vorkommt (P2, DDL „Wertevorrat einer Spalte“); ein zusätzlicher Wert braucht keine Freigabe, eine Umordnung erzeugt kein Skript | Hängt am Verhalten ab d-migrate 1.12.1 (bis 1.12.0 ging der CHECK still verloren, [d-migrate#76](https://github.com/pt9912/d-migrate/issues/76)); der CHECK trägt einen SQL-Ausdruck des Dialekts `postgresql`, eine Ausnahme von der Regel „Prüfung statt Constraint“ (SPEC-254 Nr. 2); die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*` begrenzt; das Anlegen eines CHECK prüft die ganze Tabelle unter der Sperre `ACCESS EXCLUSIVE`, und d-migrate erzeugt kein `NOT VALID`; die lesende Rolle von `make schema-verify` sieht den CHECK nicht, eine Vergleichsform je Stand bleibt nötig; derselbe Name `ck_<spalte>` steht in mehreren Tabellen, und den liest der Leser von d-migrate 1.12.1 falsch zu (P1, P2, [d-migrate#77](https://github.com/pt9912/d-migrate/issues/77)): `schema compare` mit einer Rolle, die die CHECKs sieht, vertauscht die Ausdrücke, und `schema migrate --target db:` plant bei jedem Lauf `DROP` und `ADD`; die festgelegten Abläufe nutzen beides nicht |
| B — `type: enum` mit `values` (Inline) und eine Katalogform je Stand mit dem Namen, den PostgreSQL dem unbenannten CHECK gibt | Lief schon mit d-migrate 1.12.0; die Schemadatei bleibt frei von SQL-Ausdrücken | Zwei Formen je Stand (`schema.yaml` und Katalogform mit eigenem SHA-256) neben der Vergleichsform; stützt sich auf eine Regel der DDL-Dokumentation („steht in der Ist-Seite ein alter Wertevorrat-CHECK mit Namen, gilt das als Beleg“) und auf den Namen `obj_<typeId>_a_<attributeId>_check`, den PostgreSQL vergibt; dieser Name passt nur mit höchstens 50 Byte für `typeId` und `attributeId` in 63 Byte und ist nicht kollisionsfrei: Typ `foo` mit Attribut `a_bar` und Typ `foo_a` mit Attribut `bar` ergeben denselben Namen, PostgreSQL nummeriert den zweiten (`…_check1`), das Up-Skript löst dann mit `DROP CONSTRAINT IF EXISTS` nichts und legt einen zweiten CHECK an, und die Rücknahme blockiert mit Exit 8 (`POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN`); Up-Skript und blockierte Rücknahme belegt P4, die Nummerierung durch PostgreSQL und den zweiten CHECK belegt kein abgelegter Lauf |
| C — `type: enum` mit `values` (Inline), Ist-Datei ohne Namen des CHECK | Eine Datei je Stand; die Datenbank setzt die Liste beim Anfangsstand durch | Still falsch: Beim Folgestand legt d-migrate den neuen CHECK neben den alten, ohne den alten zu lösen; in PostgreSQL gälten beide, und ein zusätzlicher Wert würde weiter abgewiesen; ein Rücknahme-Skript entsteht nicht (Exit 8, `ROLLBACK_NOT_POSSIBLE`; P4) |
| D — Benannter Typ (`custom_types` mit `kind: enum` und `ref_type`, in PostgreSQL `CREATE TYPE … AS ENUM`) | Ein Typ der Datenbank, die Werteliste steht im Katalog | d-migrate beendet jede Änderung der Werte mit Exit 8 (`AlterCustomType`); jede Änderung der Liste bliebe DDL von Hand, außerhalb von Stufe 2 und Manifest; ein versionierter Typname endet ebenfalls mit Exit 8, neben `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` mit `MANUAL_ACTION_REQUIRED`, `ROLLBACK_NOT_POSSIBLE` und `PG_USING_OVERLAY_MISSING`, sodass auch mit Freigabe kein Skript entstünde (P4) |
| E — `text` ohne CHECK, nur die UnitOfWork prüft die Liste | Kein CHECK, kein Name, keine Sperre beim Anlegen; jede Änderung der Liste ohne Skript | Keine Durchsetzung in der Datenbank: Ein Schreiber an der UnitOfWork vorbei setzt jeden Text, und ein Abzug trägt die Liste nicht |
| F — Eigenes DDL für den CHECK neben den erzeugten Skripten | Volle Kontrolle über Name, `NOT VALID` und Reihenfolge | Das Framework erzeugte selbst DDL, das nicht aus derselben Schemadatei stammt; eigener Code für Ersetzen und Rücknahme in jedem Dialekt (wie Option G der ersten Teilentscheidung, im Kleinen) |

Teilentscheidung 3: Wie wird ein entfernter oder umbenannter Wert eines Aufzählungstyps migriert?

| Option | Pro | Contra |
|---|---|---|
| **A — Strategieschritt `REPLACE_VALUE(attributeId, von, nach)` zwischen `expand` und `contract` (gewählt)** | Bestandswerte werden in Gruppen umgesetzt, wiederaufnehmbar wie jeder Migrationslauf; alter und neuer Stand bleiben bis zum Abschluss lesbar; keine Daten anderer Werte gehen verloren, keine Freigabe nötig | Ein weiterer Schritt in der geschlossenen Menge; zwei Läufe der Schema-App und ein Migrationslauf dazwischen |
| B — Nur `DROP` des Attributs und ein neues Attribut | Kein neuer Schritt | Entfernt die Werte aller Objekte, nicht nur die des entfernten Werts; destruktiv und freigabepflichtig für eine Änderung, die keine Daten verlieren muss |
| C — Ein entfernter Wert ist nie zulässig, Listen wachsen nur | Kein Bestand scheitert je am CHECK | Ein Umbenennen ist unmöglich, und ein fachlich weggefallener Wert bleibt für neue Objekte wählbar |
| D — Das Skript scheitert am Bestand, der Betreiber bereinigt vorher von Hand | Kein Schritt im Framework | Eine Änderung der Daten außerhalb des Verfahrens, ohne Audit und nicht reproduzierbar; der Lauf der Schema-App hängt von einem Schritt ab, den kein Nachweis erfasst |

Das Ausführungswerkzeug, seine Form in der Schema-App (Bibliothek im Prozess statt Container), seine Alternativen und
die Quellen und Vertrauensgrenzen der Artefakte der Referenzbestückung stehen in
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze).
Das Release `v1.12.1` von d-migrate trägt wie `v1.12.0` keine Signatur und keine Attestierung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 4); die
erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht von d-migrate und im Manifest und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).
- Positiv: Das Framework in der laufenden Anwendung führt nie DDL aus; beim Start prüft es, ob die registrierten Typen
  zum veröffentlichten Stand passen, mit `blf-persistence-jdbc` dazu das Versionszeichen, und verweigert sonst den
  Start. Das ausgelieferte Image enthält kein d-migrate und damit keinen Oracle-Treiber; seine
  einzige Treiberabhängigkeit ist der JDBC-Treiber des Persistenzprodukts.
- Positiv: Die Datenbank setzt die Werteliste eines `ENUM` unter einem Namen durch, den die Ableitung festlegt, und
  jede Änderung der Liste ist ein erzeugtes, transaktionales Skript mit Rücknahme-Skript; ein zusätzlicher Wert braucht
  keine Freigabe, ein entfernter keinen Datenverlust (`REPLACE_VALUE`), eine Umordnung kein Skript. Die Datei eines
  Stands ist seine Schemadatei; sie braucht keine eigene Form und keinen eigenen SHA-256.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); Pins, Supply-Chain-Prüfung und der ungesicherte
  Erstbezug der Referenzbestückung sind Folgen der Wahl in
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und stehen dort.
- Negativ: Der Betreiberschritt `make schema-verify` gibt einem Werkzeug ohne Signatur des Releases eine Verbindung zur
  Datenbank der Installation. Mit der Rolle aus `CONNECT`, `USAGE` und `REFERENCES` liest ein beim Erstbezug
  kompromittiertes Image dort den Katalog, aber keine Zeile einer Tabelle, auch nicht die Formtabellen und den Tresor,
  und ändert nichts. Das Restrisiko steht in `THR-031`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); wer es nicht tragen will, lässt den
  optionalen Schritt aus, und die Strukturprüfung der Schema-App bleibt. Die Wertelisten der `ENUM`-Spalten vergleicht
  der Schritt nicht, weil die Rolle die CHECKs nicht sieht; sie prüft die Strukturprüfung der Schema-App.
- Negativ: Die Rücknahme ist eine Vorwärtskorrektur; eine Rücknahme mit Prüfung des Zielzustands durch das Werkzeug
  und ein signiertes Plan-Artefakt gibt es nicht. Die Strukturprüfung der Schema-App ist enger als der Vergleich von
  d-migrate und prüft keine Typen.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es. Scheitert ein Skript, bleiben früher angewendete Skripte des Laufs
  angewendet; das fehlgeschlagene hinterlässt keinen Teilzustand, weil d-migrate für PostgreSQL ohne
  `--pg-concurrent-indexes` nur Anweisungen erzeugt, die in einer Transaktion laufen (AH 3.5; in P1
  `planHasImplicitCommitDdl: false` je Skript)
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4).
- Negativ: Die Abbildung des `ENUM` hängt am Verhalten von d-migrate ab 1.12.1 für einen benannten CHECK an einer
  Textspalte; die Fälle `SCHEMA-E2E-028` und `SCHEMA-E2E-029` prüfen sie in jedem Lauf gegen echtes PostgreSQL. Der
  CHECK ist ein SQL-Ausdruck des Dialekts `postgresql`, und die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*`
  begrenzt. Je Stand liegen zwei Dateien vor: die Datei des Stands (gleich `schema.yaml`, geprüft über
  `persistenceSchemaDigest`) und die Vergleichsform für `make schema-verify` mit eigenem SHA-256.
- Negativ: Nicht jede Phase hat ein eigenes Skript. Ein Skript trägt die Phase, in der es entsteht, eine Phase ohne
  Änderung erzeugt keines, und ein Release nur mit neuen Snapshots migriert nichts. Prüfung des Digests und Ziel des
  Runners einer Phase beziehen sich deshalb auf das maßgebliche Skript: das letzte bis einschließlich dieser Phase
  dieses Release, ohne eigenes Skript das letzte davor; gleicht sein `persistenceSchemaDigest` der Datei der Phase
  nicht, gehört das Image nicht zu den Typmodulen (Exit 2). `contract` entsteht gegen die Datei von `expand` desselben
  Release ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2,
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4).
- Negativ: Ändert ein Skript die Werteliste eines `ENUM`, prüft PostgreSQL beim Anlegen des CHECK jede Zeile der
  Tabelle und hält dabei die Sperre `ACCESS EXCLUSIVE`; d-migrate erzeugt kein `NOT VALID` (P1). Für die Dauer der
  Prüfung
  einer großen Tabelle sind Zugriffe auf sie blockiert
  ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 e)).
- Negativ: d-migrate prüft keine Namenslänge (P3) und drückt im neutralen Format weder Namensräume noch Rollen aus. Die
  Längen hält die eigene Festlegung
  ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), Namensraum und Rolle des Tresors legt der
  Betreiber an ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr.
  7).
- Negativ (Restrisiko): Der Leser von d-migrate 1.12.1 verbindet CHECKs nur über Name und Schema
  (`PostgresTableMetadataQueries.kt` Z. 249 bis 258; P1, P2;
  [d-migrate#77](https://github.com/pt9912/d-migrate/issues/77)). Weil derselbe Name `ck_<spalte>` in mehreren
  Tabellen steht, meldet `schema compare` mit einer Rolle, die die CHECKs sieht, falsche Ausdrücke, und
  `schema migrate --target db:` plant gegen eine unveränderte Datenbank bei jedem Lauf `DROP` und `ADD`, mit Exit 0
  und ohne Diagnose. Die festgelegten Abläufe trifft das nicht: Stufe 2 vergleicht Datei gegen Datei,
  `make schema-verify` läuft mit einer Rolle, die die CHECKs nicht sieht, und die Strukturprüfung der Schema-App liest
  `pg_constraint` je Tabelle selbst. Betroffen ist, wer d-migrate mit einer Eigentümerrolle gegen die Datenbank laufen
  lässt, etwa für eine eigene Persistenz; ein solcher Plan ist nicht verwendbar, bis das Issue behoben ist.
- Negativ: Das Rücknahme-Skript von d-migrate 1.12.1 nennt im Kopf `"createdByVersion":"d-migrate (dev)"`, obwohl
  `--version` desselben Images 1.12.1 meldet (P1, P3;
  [d-migrate#78](https://github.com/pt9912/d-migrate/issues/78)). Die Angabe belegt die erzeugende Version nicht;
  maßgeblich sind `generator { version, imageDigest }` im Manifest
  ([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4).
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte zweimal erzeugt byte-gleich, `schema validate` mit Exit 0, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023`, `SCHEMA-E2E-024`, `SCHEMA-E2E-026`, `SCHEMA-E2E-028` und `SCHEMA-E2E-029` laufen in beiden Runtimes gegen eine echte Testdatenbank: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, auch mit einem weiteren ausstehenden Skript, destruktive Änderung, Abweichung, Prüfsummenabweichung auch einer veränderten oder fehlenden Datei eines Stands im Image, Versionszeichen, Plan, `ENUM` mit zusätzlichem Wert, mit Umordnung ohne Skript, mit Rücknahme gegen Bestand und mit entferntem Wert im Fixture nach `SCHEMA-E2E-019`, dessen Phase `expand` kein eigenes Skript hat ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Strukturprüfung der Schema-App ohne Unterschied, je `ENUM`-Spalte genau der CHECK `ck_<spalte>` mit der Wertemenge des Stands und kein weiterer; optional Vergleich der Vergleichsform gegen die Datenbank mit d-migrate und der Rolle mit `REFERENCES` ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen jeden Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)) | `make contract-test` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert, zwei Erzeugungen derselben
  Skripte nicht mehr byte-gleich sind (`make schema-check` schlägt bei zweimaliger Erzeugung fehl) oder für PostgreSQL
  eine Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes` gesetzt ist;
- d-migrate den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte ändert (Ersetzen unter seinem Namen,
  Rückweg, derselbe Wertevorrat in anderer Schreibweise, `NOT VALID`) oder `SCHEMA-E2E-028` bzw. `SCHEMA-E2E-029` nach
  einem Versionssprung fehlschlägt: dann die zweite Teilentscheidung erneut bewerten, bei `NOT VALID` auch die Sperre
  beim Anlegen des CHECK;
- [d-migrate#77](https://github.com/pt9912/d-migrate/issues/77) in einer Version behoben ist, auf die die Werkzeugkette
  wechselt: dann prüfen, ob ein Vergleich mit einer Rolle, die die CHECKs sieht, die Strukturprüfung der Schema-App
  ergänzen soll; ebenso, wenn ein Schritt des Verfahrens d-migrate mit einer solchen Rolle gegen die Datenbank aufrufen
  soll, solange das Issue offen ist;
- die Werkzeugkette auf eine Version von d-migrate wechselt oder die Optionen B bis D der zweiten Teilentscheidung
  erneut bewertet werden: dann die Proben P1 bis P4 mit dem neuen Image wiederholen, weil P4 nur 1.12.0 belegt;
- ein weiterer Dialekt als PostgreSQL verlangt wird
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); der CHECK trägt einen Ausdruck des
  Dialekts `postgresql`;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (der Port kennt sie nicht,
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md));
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt, oder der
  Vergleich in `make schema-verify` mehr Rechte als `CONNECT`, `USAGE` und `REFERENCES` braucht, etwa weil eine
  Version von d-migrate Zeilen liest oder die Wertelisten der CHECKs mit einer Eigentümerrolle verglichen werden sollen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
