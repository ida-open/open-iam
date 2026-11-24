# Referenzanwendung: Werkzeuge der Schema-Werkzeugkette

Dieses Dokument beschreibt, welche Werkzeuge die Referenzanwendung (die Beispielimplementierung des Projekts) für
den Generator der Skripte, den Runner, den Strukturleser, den Treiber und das Basis-Image verwendet und wie sie
sie bestückt. Es ist ein Beispiel ohne Zusage, ohne Versionsgarantie und ohne Anforderung. Das Framework setzt
keines dieser Werkzeuge und kein Datenbankprodukt voraus: Es legt nur die Form der Skripte, den Port
`SchemaMigrationRunner` (SPEC-281), den Vertrag des Skriptgenerators (SPEC-295) und den Port
`SchemaStructureReader` (SPEC-297) fest; eine andere Anwendung bestückt ihre Schema-App mit eigenen Werkzeugen, die
dieselben Verträge erfüllen. Die Betriebsadapter-Artefakte legen weder Generator noch Runner fest.

Warum die Referenzanwendung diese Werkzeuge wählt, mit den verglichenen Alternativen und den Belegen, steht in
[ADR-0028](../plan/adr/0028-persistenzschema-und-schema-migration.md) (Generator, Format, Strukturleser),
[ADR-0032](../plan/adr/0032-austauschbarer-runner-der-schema-skripte.md) (Runner) und
[ADR-0020](../plan/adr/0020-persistenz-und-messagingprodukt.md) (Datenbank). Die Nummern in diesem Dokument folgen
der Gliederung, in der die Werkzeuge zuvor in der Spezifikation standen; die Verweise auf SPEC-Kennungen und `GEN-*`,
`RUNNER-*`, `STRUCT-*` nennen die Verträge, die diese Wahl erfüllt.

## 1. Runner

Flyway Open Source Edition (Apache-2.0) als Bibliothek im Prozess der Schema-App, mit den Artefakten in
`REF_SCHEMA_RUNNER_ARTIFACTS` (`flyway-core`, `flyway-database-postgresql` und dessen Abhängigkeit
`flyway-database-cockroachdb`).

- a) Abbildung auf den Port (SPEC-281 Nr. 1): `history` auf `info`, `validate` auf `validate`, `migrate` auf
  `migrate` mit der Einstellung `target`, jeweils über die Java-API (`Flyway.configure()`). Vor `migrate` prüft der
  Adapter selbst, dass die Nummern des Skriptsatzes lückenlos sind und kein Skript mit kleinerem `n` als das letzte
  angewendete aussteht (`RUNNER-02`); er stützt diese Prüfung nicht auf Flyway.
- b) Einstellungen: Die Skripte liest Flyway aus dem Dateisystem des Images (`locations`), `cleanDisabled` bleibt
  `true`, `outOfOrder` bleibt `false`, `validateOnMigrate` bleibt `true`, und `placeholderReplacement` steht
  ausdrücklich auf `false`. Dass die Skripte unverändert angewendet werden, auch mit Platzhalter-Syntax, belegt der
  Vertragsfall `RUNNER-01` gegen diese Bestückung (SPEC-281 Nr. 3).
- c) Die Prüfsummen von Flyway sind CRC32.
- d) Flyway führt jedes Skript in einer Transaktion aus und rollt ein fehlgeschlagenes zurück, wenn die Datenbank DDL
  in einer Transaktion unterstützt. d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen,
  die in einer Transaktion laufen (Nr. 2 f)); dass ein fehlgeschlagenes Skript keinen Teilzustand hinterlässt,
  belegt der Vertragsfall `RUNNER-04` gegen diese Bestückung.
- e) Der Befehl `undo` gehört nicht zur Open Source Edition und wird nicht verwendet.

## 2. Generator

d-migrate 1.13.0 (MIT-Lizenz) als Container-Image per Digest in `REF_SCHEMA_GENERATOR_IMAGE`, hinter
dem Vertrag des Skriptgenerators (SPEC-295) mit einem Adapter der Bestückung, der die Operationen des Vertrags auf
Aufrufe von d-migrate und dessen Exit-Codes und Berichte auf das Ergebnis des Vertrags abbildet; weicht der
aufgelöste Digest ab, bricht der Lauf mit Exit 2 ab (SPEC-257 Nr. 1). Die Treiberabhängigkeit des Images der
Schema-App ist der PostgreSQL-JDBC-Treiber (`REF_SCHEMA_RUNNER_ARTIFACTS`), die Basis das Image in
`REF_SCHEMA_APP_BASE_IMAGE`. Die Aussagen dieser Nummer über das Verhalten von d-migrate gelten für Version 1.13.0;
was sie nicht festlegen, belegen die Vertragsfälle gegen diese Bestückung (SPEC-295 Nr. 5).

- a) Abbildung auf den Vertrag (SPEC-295 Nr. 2): `info` liefert den Namen `d-migrate` und die Version des Pins; die
  Dialektkennung von d-migrate für `REF_PERSISTENCE_DIALECT` (SPEC-296) ist `postgresql`. `initial` ist das Kommando
  `schema generate` mit den Optionen `--source schema.yaml`, `--target postgresql`, `--output schema/V1__<d>.sql`,
  `--report schema/reports/V1__<d>.report.yaml` und `--deterministic`. `diff` ist das Kommando `schema migrate`
  Datei gegen Datei mit den Optionen `--source schema.yaml`, `--target file:<Datei des Ausgangsstands>`,
  `--dialect postgresql`, `--output …`, `--report …` und `--report-format yaml`, mit `allowDestructive` zusätzlich
  `--allow-destructive`. Die Option `--deterministic` kennt `schema migrate` nicht, nur `schema generate`; dass zwei
  Erzeugungen byte-gleiche Skripte und Berichte ergeben (`GEN-01`), belegt der Vertragsfall gegen diese Bestückung,
  und `make schema-check` prüft es (SPEC-266 Anm. 1). Jeder Aufruf trägt `--config` mit einer Datei mit dem Inhalt
  `{}`: Weder `D_MIGRATE_CONFIG` noch eine `.d-migrate.yaml` im Arbeitsverzeichnis wirkt (`GEN-02`, `GEN-05`);
  ausgenommen ist der Aufruf von g). Die Pfade der Aufrufe sind die des Repositorys (`schema/…`, Dateien der Stände
  unter `schema/states/`) und Teil der Eingaben (`GEN-01`). Das Rücknahme-Skript (`withRollback`) erzeugt ein
  eigener Aufruf mit `--generate-rollback --rollback-output …`; blockiert d-migrate den Down (Exit 8,
  `downBlocked`), liefert der Adapter kein Rücknahme-Skript, und das Up-Skript gilt unverändert. `make schema-check`
  prüft die Schemadatei mit `schema validate` (Exit 0). Bei eigener Persistenz (SPEC-256 Nr. 8) wird das Image mit
  `--user "$(id -u):$(id -g)"` aufgerufen; für Liquibase erzeugt d-migrate den vollständigen Anfangsstand mit
  `export liquibase`, keinen Diff.
- b) Ergebnis (SPEC-295 Nr. 2): Exit `0` ist `PASS`; `3` (Validierungsfehler der Schemadatei), `7` (die
  Schemadatei ist nicht lesbar oder nicht als Format lesbar; Konfiguration und Ausgabepfade setzt der Adapter selbst,
  a)) und `8` (blockiert durch Risiko, Dialekt, Abweichung oder ein ausgelassenes Objekt, etwa `skipped_objects` bei
  `schema generate`, oder eine destruktive Operation ohne `--allow-destructive`) sind `BLOCKED` mit der Meldung bzw.
  den Diagnosen von d-migrate als Grund (c)); `1`, `2`, `4`, `5`, `6`, `130` und jeder andere Code sind `ERROR`.
  `schema compare` meldet mit Exit `0` gleich und mit Exit `1` Abweichungen.
- c) Bericht (SPEC-295 Nr. 3): Der Adapter legt den Bericht des Vertrags selbst an, nicht die Datei von d-migrate;
  `reportSha256` bezieht sich auf die Datei des Adapters. `generatorName` und `generatorVersion` stammen aus `info`
  (a)), `status` aus b). `operationsTotal` ist bei `diff` `summary.statementsTotal` des Plans von `schema migrate`,
  die Zahl der Anweisungen (nicht `summary.operationsTotal`, das Operationen zählt), und bei `initial`
  `summary.statements` des Berichts von `schema generate`; `destructiveCount` und `planFullyRollbackable` stammen aus
  `summary` des Plans (`planFullyRollbackable` heißt dort, dass die Anweisungen des Skripts transaktional laufen),
  beim Anfangsstand sind sie 0 und `true` (f)). Bei `BLOCKED` übernimmt der Adapter `blockers[].reason` bzw. die
  Meldung als `reason` und die Diagnosen des Berichts von d-migrate (`code`, `message`) als `diagnostics`; `table`
  und `column` bestimmt er aus dem Vergleich der Dateien des Ausgangs- und des Zielstands (SPEC-256 Nr. 11) für jede
  Spalte, die das Skript entfernt oder verengt. Bei Exit 3 und 7 schreibt d-migrate nicht in jedem Fall einen
  Bericht: `reason` ist dann `SCHEMA_FILE_INVALID`, und `diagnostics` führt die Meldung von d-migrate ohne `table`
  und `column`. `irreversible` meldet d-migrate nicht; der Adapter bestimmt es aus den Dateien des Ausgangs- und des
  Zielstands (SPEC-256 Nr. 11): je Spalte, deren `max_length` das Skript vergrößert oder entfernt, einen Eintrag mit
  `reason` `TEXT_LENGTH_WIDENED`, `table`, `column` und den Angaben `maxLengthBefore` und `maxLengthAfter` (fehlt
  bei entfernter Länge), und je Spalte eines `decimal`, deren `precision` oder `scale` das Skript erweitert, einen
  Eintrag mit `reason` `DECIMAL_WIDENED`, `table`, `column` und den Angaben `precisionBefore`, `scaleBefore`,
  `precisionAfter` und `scaleAfter`. Die Rücknahme verengte Länge, `precision` oder `scale` und ist nach d)
  blockiert (`GEN-08`); d-migrate meldet für das Vorwärtsskript trotzdem `planFullyRollbackable` `true` und erzeugt
  ein Rücknahme-Skript.
- d) Grenzen: Ohne Overlay erzeugt d-migrate 1.13.0 die Typänderung einer Spalte nur für `text` ohne Verengung
  (größere oder entfallene `max_length`), für die Erweiterung ganzzahliger Typen und für die Erweiterung eines
  `decimal` (`scale` nicht kleiner und `precision − scale` nicht kleiner, wie in SPEC-255 Nr. 3; als
  `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`); jede Verengung, jede andere Änderung von `precision` oder
  `scale` eines `decimal` und jede kleinere oder neue `max_length` endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`),
  also mit `BLOCKED` und in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED` (SPEC-257 Nr. 4); das gilt auch für
  eine Rücknahme, die eine Textlänge oder `precision` oder `scale` eines `decimal` verengt (SPEC-257 Nr. 7 b)).
  Fehlen `precision` oder `scale` eines `decimal`, weist d-migrate die Datei beim Lesen ab (Exit 7); `E010` (Exit 3)
  meldet `precision` kleiner oder gleich 0 und `scale` kleiner 0. Den Wechsel der Pseudonymisierung eines Attributs
  (SPEC-241 Nr. 1), der die Spalte unverändert lässt oder die `max_length` eines `@Size(max)` des vorigen Stands
  entfernt (SPEC-254), erzeugt d-migrate ohne Overlay. Eine Tabelle ohne Primärschlüssel meldet d-migrate nur als
  Warnung `E008` und weist sie nicht ab; den Primärschlüssel hält die Ableitung (SPEC-256 Nr. 2). Explizite Namen
  übernimmt d-migrate unverändert und prüft ihre Länge nicht; den Namen eines Fremdschlüssels vergibt es bei
  `schema generate` als `fk_<Tabelle>_<Spalte>` (höchstens 57 Byte); bei `schema migrate` legt es neue Tabellen mit
  unbenanntem `REFERENCES` an, und PostgreSQL vergibt `<Tabelle>_<Spalte>_fkey` (höchstens 59 Byte, SPEC-262). Für
  PostgreSQL setzt d-migrate jeden Bezeichner in Anführungszeichen und rendert ihn unqualifiziert; die
  Support-Objekte von d-migrate tragen den Präfix `dmg_` (`dmg_sequences`, `dmg_nextval`, `dmg_setval`; `E124`),
  PostgreSQL legt sie nicht an, und kein Name der Schemadatei trägt ihn (SPEC-256 Nr. 5). Einen CHECK legt d-migrate
  ohne `NOT VALID` an und meldet im Bericht `planRequiresExclusiveAccess` (SPEC-256 Nr. 11 d), Nr. 7 b)).
- e) Werteliste (`GEN-04`): Führt das Soll die Spalte als Textspalte mit eigenem CHECK, löst der Plan bei geändertem
  Wertevorrat den alten unter seinem Namen und legt den neuen unter seinem Namen an (`DROP CONSTRAINT` +
  `ADD CONSTRAINT`), ebenso für einen CHECK, der hinzukommt oder entfällt; gleicher Wertevorrat in anderer
  Schreibweise ist keine Änderung. Den Rollback einer solchen Werteliste blockiert d-migrate auch Datei gegen Datei
  nicht. Die Schemadatei verwendet `type: enum` nicht: Daraus erzeugt d-migrate einen unbenannten CHECK, dessen
  Namen PostgreSQL vergibt, und eine Datei kennt den Katalognamen des alten CHECK nicht; eine geänderte Werteliste
  endet deshalb Datei gegen Datei mit Exit 8 und `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`, also mit `BLOCKED`; nur gegen
  die Datenbank löst d-migrate den alten CHECK unter seinem Katalognamen. Beim benannten CHECK `ck_<spalte>` steht
  der Name in der Datei. Einen ungequoteten Wert eines Textfelds, den YAML 1.1 als Wahrheitswert, Zahl oder leer
  liest (`OFF`, `010`, `~`), weist d-migrate beim Lesen mit Exit 7 ab; die Schemadatei führt keinen solchen Wert:
  Keiner ihrer Namen und festen Werte wird so gelesen, `schema_format` und `version` stehen in Anführungszeichen
  (SPEC-256 Nr. 1), und die Werte eines `ENUM` stehen als Teil der Zeichenkette des CHECK (SPEC-256 Nr. 11 a)).
  Einen benannten Typ (`custom_types` mit `ref_type`) verwendet sie nicht, weil d-migrate jede Änderung seiner Werte
  mit Exit 8 blockiert.
- f) Transaktion (`GEN-07`): d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in
  einer Transaktion laufen, und der Adapter setzt die Option nie; die Skripte enthalten weder `BEGIN` noch `COMMIT`.
- g) `compare` (SPEC-295 Nr. 2): `make schema-verify` ruft das Image per Digest in einem eigenen Container gegen die
  Datenbank der Installation auf, mit `schema compare --source file:<Datei des aktiven Stands> --target db:<alias>`;
  die Verbindung nennt `.d-migrate.yaml` mit `credentialRef` (`env:` oder `file:`), nie ein Klartextpasswort.
  Verglichen werden Tabellen, Spalten mit Typ und Nullbarkeit, Schlüssel, Indizes und CHECKs, also auch die Typen,
  die die Strukturprüfung der Schema-App (SPEC-257 Nr. 4 (d)) nicht vergleicht.
  - (a) Rolle: Die Rolle nach SPEC-257 Nr. 2 a) hat für diese Bestückung `CONNECT` auf die Datenbank, `USAGE` auf das
    Schema und `REFERENCES` auf jede Tabelle der Schemadatei, ohne weiteres Recht: kein `SELECT` und kein
    Schreibrecht auf eine Tabelle, kein `CREATE` auf einem Schema und keine Mitgliedschaft in einer anderen Rolle.
    Sie liest damit Struktur und Katalog der Tabellen und keine Zeile einer Tabelle; die Rechte, die jede Rolle über
    `PUBLIC` erbt, bleiben bestehen und geben kein Recht an einer Tabelle der Schemadatei.
  - (b) CHECKs: Den CHECK liest d-migrate aus `pg_constraint` über `conrelid` mit `contype = 'c'`, den Ausdruck mit
    `pg_get_expr(conbin, conrelid)`; die Rolle nach (a) sieht damit jeden CHECK der Tabellen der Schemadatei.
    `schema compare` von d-migrate 1.13.0 wertet zwei CHECKs gleichen Namens als gleich, wenn beide für dieselbe
    Textspalte denselben Wertevorrat aufzählen: als `IN`-Liste, als `= ANY (ARRAY[…])`, in der einelementigen
    `=`-Form oder als OR-Kette, in jeder Reihenfolge, und wenn jeder Cast in beiden Ausdrücken auf `text` oder
    `character varying` ohne Länge geht. Den CHECK `ck_<spalte>` einer `ENUM`-Spalte gibt PostgreSQL als
    `(<spalte> = ANY (ARRAY['<wert>'::text, …]))` zurück, die Datei des Stands führt `<spalte> IN ('<wert>', …)`
    (SPEC-256 Nr. 11 a)); `schema compare` meldet ihn deshalb nicht als Abweichung.
    `make schema-verify` endet bei passender Struktur mit `PASS` (Exit `0`), auch für einen Stand mit `ENUM`-Spalte;
    ein anderer Wertevorrat, ein fehlender und ein zusätzlicher CHECK sind eine Abweichung (Exit `1`,
    `SCHEMA_VERSION_MISMATCH`, SPEC-257 Nr. 4).

## 3. Werte der Pins

Die Werte stehen in der Harness-Konfiguration des Repositorys; ein Wechsel von Version, SHA-256 oder Digest ist
eine reviewte Änderung dieser Konfiguration und braucht eigene E2E-Läufe (SPEC-187 Nr. 5). Für das Pinning gilt
SPEC-272 Nr. 3: Weicht ein Digest oder SHA-256 ab, bricht der Lauf bzw. der Bau mit Exit 2 ab.

| Name (SPEC-Kennung) | Wert | Bedeutung |
|---|---|---|
| `REF_SCHEMA_GENERATOR_IMAGE` (SPEC-261) | `ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d` | Anm. 1 |
| `REF_SCHEMA_RUNNER_ARTIFACTS` (SPEC-274) | Anm. 2 | Anm. 3 |
| `REF_PERSISTENCE_DIALECT` (SPEC-296) | `postgresql` | Wert von `PERSISTENCE_DIALECT` (SPEC-260) für die Referenzanwendung (SPEC-187 Nr. 2): Dialekt von `make schema-scripts`, des Strukturlesers (SPEC-297) und der Testdatenbank (SPEC-086); die Festlegungen des Dialekts stehen in Nr. 7 |
| `REF_SCHEMA_APP_BASE_IMAGE` (SPEC-275) | `docker.io/library/eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` | Basis-Image des Images der Schema-App der Referenzbestückung (SPEC-272 Nr. 2), JRE 21 für Flyway und die Schema-App; der Digest der Manifest-Liste steht in der Harness-Konfiguration; weicht der aufgelöste Digest ab, bricht der Bau mit Exit 2 ab |

Anm. 1: d-migrate als Container-Image für die Erzeugung der Skripte (Stufe 2, SPEC-257 Nr. 2) im Build der
Referenzbestückung; es liegt in keinem ausgelieferten Image. Bei eigener Persistenz und für `make schema-verify` des
Betreibers wird dasselbe Image per Digest aufgerufen (SPEC-257 Nr. 1, SPEC-256 Nr. 8). Version 1.13.0, das Image der
JVM, nicht die Variante `-native`; der Digest der Manifest-Liste steht in der Harness-Konfiguration; weicht der
aufgelöste Digest ab, bricht der Lauf mit Exit 2 ab; eine Änderung von Version oder Digest ist eine reviewte Änderung
der Harness-Konfiguration und braucht eigene E2E-Läufe (SPEC-187 Nr. 5)

Anm. 2: Flyway Open Source Edition `13.13.0` (Maven Central, Gruppe `org.flywaydb`):
`flyway-core-13.13.0.jar` mit SHA-256 `2b86eac1b6b5aeb7bc1f39aa487c5aea1d24b3b433875c3cea95b1d6bc4f9681`;
`flyway-database-postgresql-13.13.0.jar` mit SHA-256 `4eecce17133eb64f960014ee1c6606182730eba7836ce0c46342a348be32661c`;
`flyway-database-cockroachdb-13.13.0.jar` (Abhängigkeit des PostgreSQL-Moduls) mit SHA-256
`a4edcb3217c580e83e479e0d85df979399037a6357b387ad4c97347fdc4a3381`; PostgreSQL-JDBC-Treiber
`org.postgresql:postgresql:42.7.14` mit SHA-256
`73914527305a40cce504b0d3d90b23caf565136912d607ae8ae7c5895512332c`

Anm. 3: Laufzeitartefakte im Image der Schema-App der Referenzbestückung (SPEC-272 Nr. 2); ihre SHA-256 stehen in der
Harness-Konfiguration des Repositorys und werden beim Bezug geprüft: Weicht ein SHA-256 ab, bricht der Bau mit Exit 2
ab. Die übrigen transitiven Abhängigkeiten dieser Artefakte stehen mit Version und SHA-256 in der Verifikationsdatei
des Builds (SPEC-272 Nr. 3) und in der SBOM (SPEC-067). Flyway verlangt Java 17 oder neuer, ab Flyway 14 Java 21. Eine
Änderung ist eine reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen (SPEC-187 Nr. 5)

## 4. Vertrauensgrenze der Bestückung

- (a) d-migrate: Das Release `v1.13.0` trägt keine Signatur und keine Attestierung, das Image keine cosign-Signatur;
  die `.sha256`-Dateien des Releases liegen unsigniert im selben Kanal wie die Artefakte. Die SLSA-Provenienz im
  Index des Images ist unsigniert, keine Signatur und kein Nachweis gegen ein beim Erstbezug kompromittiertes Image.
  Der Digest im Repository sichert gegen den Austausch des Images nach dem Pinnen, nicht gegen ein beim Erstbezug
  bereits kompromittiertes Image (SPEC-272 Nr. 4).
- (b) Flyway und Treiber: Maven Central stellt zu den Artefakten Signaturdateien (`.asc`) bereit; der Bezug prüft
  sie nicht, maßgeblich sind die SHA-256 der Pin-Konfiguration. Die SHA-256 in `REF_SCHEMA_RUNNER_ARTIFACTS` wurden
  aus dem Bezug berechnet, nicht aus einem unabhängigen Kanal.
- (c) Beides ist ein dokumentiertes Restrisiko (THR-031, SPEC-113).

## 5. Lizenz

Flyway Open Source Edition steht unter der Apache License 2.0, der PostgreSQL-JDBC-Treiber unter
BSD-2-Clause; beide stehen in `LICENSE_POLICY` (SPEC-196). Daneben gibt es die Redgate Edition (Community, Teams,
Enterprise; Maven-Gruppe `com.redgate.flyway`), für deren Bezug die Redgate EULA gilt; sie wird nicht verwendet.
d-migrate führt in jeder Form seines Releases (Container-Image, Fat-JAR, Native Binary) den Oracle-JDBC-Treiber
`ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions. Das Image der Schema-App enthält d-migrate
nicht und verbreitet den Treiber damit nicht weiter. d-migrate ist ein Werkzeug, das der Build nur aufruft: Nach dem
Geltungsbereich von `LICENSE_POLICY` (SPEC-196, SPEC-070) zählt seine eigene Lizenz (MIT), nicht die Lizenz seiner
Bestandteile; die Integrität sichert der Digest in `REF_SCHEMA_GENERATOR_IMAGE`.

## 6. Änderung

Eine Änderung von Version, SHA-256 oder Digest ist eine reviewte Änderung der Harness-Konfiguration und
braucht eigene E2E-Läufe (SPEC-187 Nr. 5). Der Austausch eines Werkzeugs der Bestückung gegen ein anderes, das
SPEC-281 bzw. SPEC-295 besteht, ändert nur diesen Abschnitt; `SCHEMA-E2E-025` und `SCHEMA-E2E-032` (SPEC-258) belegen
das mit dem Test-Runner und dem Test-Generator.

## 7. Persistenzdialekt

Der Dialekt der Persistenz der Referenz ist PostgreSQL (`REF_PERSISTENCE_DIALECT`, SPEC-296,
Version nach SPEC-187 Nr. 5). Die Festlegungen des Frameworks, die vom Dialekt abhängen, gelten für die Referenz so:

- a) Bezeichner: PostgreSQL kürzt Bezeichner über 63 Byte (SPEC-256 Nr. 4, SPEC-262).
- b) CHECK: Der Name eines CHECK muss nur je Tabelle eindeutig sein (SPEC-256 Nr. 11 a)). Das Anlegen eines CHECK
  ohne `NOT VALID` prüft jede Zeile der Tabelle und hält die Sperre `ACCESS EXCLUSIVE` (SPEC-256 Nr. 11 d)).
- c) Rolle und Sperre: PostgreSQL verlangt für `ALTER TABLE` das Eigentum an der Tabelle; der Eigentümer hält alle
  Rechte an ihr und kann sie sich jederzeit wieder erteilen. Die Rolle der Schema-App ist deshalb Eigentümerin der
  Tabellen `obj_*` und `rel_*` (SPEC-269 Nr. 4 a) überlässt das dem Dialekt). Die Sperre eines Laufs der Schema-App
  (SPEC-269 Nr. 6) hält die Referenzbestückung als Advisory Lock.
- d) TLS: Dem JDBC-Treiber `org.postgresql:postgresql` (`REF_SCHEMA_RUNNER_ARTIFACTS`) übergibt das Framework die
  Socket-Fabrik über `sslfactory` und setzt `sslmode=verify-full`; ohne `sslmode` gilt beim Treiber `prefer`, also
  kein erzwungenes TLS (SPEC-267 Nr. 1 (c) a), SPEC-251 Nr. 28).
- e) Sicherung: Basis-Backup und WAL-Archivierung mit `archive_timeout` gleich `WAL_ARCHIVE_TIMEOUT` (SPEC-203
  Nr. 4, SPEC-211).
- f) Strukturleser (SPEC-297): Der Leser für PostgreSQL liest Tabellen, Spalten mit Nullbarkeit, Primärschlüssel und
  Indizes über die Metadaten der JDBC-Verbindung und die CHECKs aus `pg_constraint` mit `contype = 'c'`. PostgreSQL
  18 führt dort auch `NOT NULL` als Zeilen mit `contype = 'n'`, die keine CHECKs sind. Die Metadaten der
  JDBC-Verbindung führen keine CHECKs, und `pg_get_constraintdef` liefert die Werteliste als `= ANY (ARRAY[…])`;
  der Leser bildet daraus die Wertemenge.
