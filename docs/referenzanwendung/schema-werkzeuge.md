# Referenzanwendung: Werkzeuge des Migrationsschritts

Dieses Dokument beschreibt, wie die Referenzanwendung des Projekts ihr Schema aktuell
hält und welche Werkzeuge sie dafür verwendet: den Generator der Skripte, den Runner, den Treiber und das Basis-Image.
Es ist ein Beispiel ohne Zusage, ohne Versionsgarantie und ohne Anforderung. Das Framework setzt keines dieser Werkzeuge
und kein Datenbankprodukt voraus: Es leitet nur die Schemadatei ab und führt nie DDL aus. Wie eine Anwendung ihr Schema
aktuell hält, bestimmt sie selbst. Kein Artefakt des Frameworks legt Generator oder Runner fest.

Warum die Referenzanwendung diese Werkzeuge wählt, mit den verglichenen Alternativen und den Belegen, steht in
[ADR-0034](../plan/adr/0034-migrationsschritt-generator-d-migrate.md) (Generator),
[ADR-0035](../plan/adr/0035-migrationsschritt-runner-flyway.md) (Runner) und
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) (Datenbank).

## 1. Ablauf des Migrationsschritts

Der Migrationsschritt der Referenzanwendung bringt das Schema der Datenbank auf den Stand der Typen eines Release. Die
Referenzanwendung betreibt zwei Mandanten in einer Installation; beide teilen dieses eine Schema, und es gibt nur einen
Migrationsschritt. Er hat drei Handgriffe:

- a) Im Build leitet der Persistenzadapter aus den registrierten Typen die Schemadatei ab. Die Ableitung ist eine
  öffentliche Funktion des Adapters; der Build der Referenzanwendung ruft sie auf. Jede mandantengebundene Tabelle der
  Datei trägt `tenant_id`; Primärschlüssel und Indizes schließen sie ein, und die Eindeutigkeitsindizes sind je Mandant.
  Der Build gibt außerdem die Schemadatei des Ablage-Adapters aus
  ([eigene Datenbank](kubernetes-helm.md#11-ablage-in-eigener-datenbank)).
- b) Im Build erzeugt der Generator (Abschnitt 2) aus der Schemadatei die Skripte des Release. Sie kommen in das Image
  des Migrationsschritts.
- c) Vor der Initialisierung der Anwendung wendet der Runner (Abschnitt 3) die Skripte in der Reihenfolge ihrer Nummern
  an. Der Migrationsschritt läuft als eigener Prozess mit einer eigenen Datenbankrolle, die DDL darf; die Anwendung
  läuft mit einer Betriebsrolle ohne DDL-Rechte und wird erst gestartet, wenn er erfolgreich endet.

Der Migrationsschritt schreibt kein Versionszeichen, veröffentlicht keinen Stand der Typen, lädt nichts nach und
verlangt keine Freigabe; für Generator und Runner gibt es keinen Vertrag, den das Framework festlegt. Bei der
Initialisierung prüft die Anwendung nicht, ob das Schema zu den Typen passt. Für die Datenbank der Ablage legt der
Migrationsschritt außerdem Schema und beide Rollen an; nicht zugesagt ist, dass Generator und Runner dafür ohne
Anpassung genügen. Ein erneuter Lauf wendet nur die Skripte an, die der Verlauf von
Flyway noch nicht kennt. Eine Änderung nimmt die Referenzanwendung nicht zurück: Sie korrigiert vorwärts, mit einem
neuen Skript im nächsten Release.

## 2. Generator

d-migrate 1.16.1 (MIT-Lizenz) als Container-Image per Digest in `REF_MIGRATION_GENERATOR_IMAGE`. Der Build ruft es ohne
Datenbank und ohne Netz auf; es liegt in keinem Image, das der Build erzeugt. Die Aussagen dieser Nummer über das
Verhalten von d-migrate gelten für Version 1.16.1.

Die Schemadatei hat das Schemaformat des Frameworks
([SPEC-470](../../spec/specification.md#spec-470--schemaformat-der-schemadatei)). Die Referenzanwendung gibt sie
d-migrate unverändert. d-migrate beschreibt nach seinem Anwenderhandbuch (Anhang F, am Tag `v1.16.1`) ein eigenes
neutrales Schemaformat mit derselben Versionskennung `1.0`; das Framework ist an diese Beschreibung nicht gebunden.
Liest d-migrate einen Teil der Datei nicht oder erzeugt es daraus nicht die Spaltentypen, Constraints und Indizes des
Formats, überführt der Build der Referenzanwendung die Datei vor dem Aufruf in die Form, die der Generator liest, und
prüft, dass jede Tabelle, Spalte, jeder Constraint und jeder Index erhalten ist. Das Framework ändert sich dafür nicht.

d-migrate 1.16.1 liest eine von Hand nach SPEC-470 geschriebene Datei mit jedem Typ und Schlüssel unverändert, auch die
der Ablage ([ADR-0034](../plan/adr/0034-migrationsschritt-generator-d-migrate.md)); `schema generate` erzeugt daraus die
Spaltentypen, Primärschlüssel, Indizes, CHECKs und Fremdschlüssel des Formats; ein Fremdschlüssel verweist im Format
allein auf den Primärschlüssel seiner Zieltabelle. Grenzen: `schema migrate` legt Fremdschlüssel ohne `ON DELETE
RESTRICT` an. Das Löschen bleibt abgewiesen, mit SQLSTATE 23503 statt 23001; der Persistenzadapter behandelt beide
gleich ([SPEC-256](../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3), die Datei
wird dafür nicht überführt. Unbekannte Schlüssel übergeht d-migrate ohne Meldung. Vor dem ersten Release der
Referenzanwendung läuft eine Probe an einer aus den Typen abgeleiteten Datei, mit Folgestand und Runner; scheitert ein
Teil, baut der Build die Überführung.

- a) Aufrufe: Den Anfangsstand erzeugt `schema generate` mit den Optionen `--source schema.yaml`,
  `--target postgresql`, `--output schema/V1__<d>.sql`, `--report schema/reports/V1__<d>.report.yaml` und
  `--deterministic`. Jeden weiteren Stand erzeugt `schema migrate` Datei gegen Datei, mit den Optionen
  `--source schema.yaml`, `--target file:<Schemadatei des Ausgangsstands>`, `--dialect postgresql`, `--output …`,
  `--report …` und `--report-format yaml`. Die Option `--deterministic` kennt `schema migrate` nicht, nur
  `schema generate`. Jeder Aufruf trägt `--config` mit einer Datei mit dem Inhalt `{}`: Weder `D_MIGRATE_CONFIG` noch
  eine `.d-migrate.yaml` im Arbeitsverzeichnis wirkt. Die Dialektkennung von d-migrate für PostgreSQL ist
  `postgresql`.
- b) Ergebnis: Exit `0` ist Erfolg. Exit `3` (Validierungsfehler der Schemadatei), `7` (die Schemadatei ist nicht
  lesbar oder nicht als Format lesbar) und `8` (blockiert durch Risiko, Dialekt, Abweichung oder ein ausgelassenes
  Objekt, etwa `skipped_objects` bei `schema generate`, oder eine destruktive Operation ohne `--allow-destructive`)
  nennen die Meldung von d-migrate als Grund; `1`, `2`, `4`, `5`, `6`, `130` und jeder andere Code sind ein Fehler. In
  jedem Fall außer Exit `0` endet der Build ohne Skript.
- c) Grenzen: Ohne Overlay erzeugt d-migrate 1.16.1 die Typänderung einer Spalte nur für `text` ohne Verengung (größere
  oder entfallene `max_length`), für die Erweiterung ganzzahliger Typen und für die Erweiterung eines `decimal` (`scale`
  nicht kleiner und `precision − scale` nicht kleiner; als `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`). Jede
  Verengung, jede andere Änderung von `precision` oder `scale` eines `decimal` und jede kleinere oder neue `max_length`
  endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`); der Build erzeugt dann kein Skript. Fehlen `precision` oder `scale`
  eines `decimal`, weist d-migrate die Datei beim Lesen ab (Exit 7); `E010` (Exit 3) meldet `precision` kleiner oder
  gleich 0 und `scale` kleiner 0. Eine Tabelle ohne Primärschlüssel meldet d-migrate nur als Warnung `E008`; den
  Primärschlüssel hält die Ableitung. Explizite Namen übernimmt d-migrate unverändert und prüft ihre Länge nicht. Den
  Namen eines Fremdschlüssels vergibt es bei `schema generate` als `fk_<Tabelle>_<Spalte>` (höchstens 57 Byte); bei
  `schema migrate` legt es neue Tabellen mit unbenanntem `REFERENCES` an, und PostgreSQL vergibt
  `<Tabelle>_<Spalte>_fkey` (höchstens 59 Byte). Beides gilt für einen Verweis an der Spalte, den das Format des
  Frameworks nicht kennt; einen benannten Fremdschlüssel aus `constraints` übernimmt d-migrate unter seinem Namen, bei
  `schema migrate` ohne `ON DELETE RESTRICT` (P11). Für PostgreSQL setzt d-migrate jeden Bezeichner in Anführungszeichen
  und rendert ihn unqualifiziert; die Support-Objekte von d-migrate tragen den Präfix `dmg_` (`dmg_sequences`,
  `dmg_nextval`, `dmg_setval`; `E124`), PostgreSQL legt sie nicht an, und kein Name der Schemadatei trägt ihn. Einen
  CHECK legt d-migrate ohne `NOT VALID` an (Abschnitt 7 b)).
- d) Werteliste: Führt die neue Schemadatei die Spalte als Textspalte mit eigenem CHECK, löst der Plan bei geändertem
  Wertevorrat den alten unter seinem Namen und legt den neuen unter seinem Namen an (`DROP CONSTRAINT` +
  `ADD CONSTRAINT`), ebenso für einen CHECK, der hinzukommt oder entfällt; gleicher Wertevorrat in anderer Schreibweise
  ist keine Änderung. Das Format der Schemadatei kennt `type: enum` nicht. Aus `type: enum` ohne `values_constraint`
  erzeugt d-migrate einen unbenannten CHECK, dessen Namen PostgreSQL vergibt, und eine Datei kennt den Katalognamen
  des alten CHECK nicht; eine geänderte Werteliste endet deshalb Datei gegen Datei mit Exit 8 und
  `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`. Beim benannten CHECK `ck_<spalte>` steht der Name in der Datei. Mit
  `values_constraint: ck_<spalte>` an einer
  Inline-`enum` löst d-migrate den alten CHECK auch Datei gegen Datei unter dem Namen; die Schemadatei nutzt das nicht
  (P10 in [ADR-0034](../plan/adr/0034-migrationsschritt-generator-d-migrate.md)). Einen ungequoteten Wert
  eines Textfelds, den YAML 1.1 als Wahrheitswert, Zahl oder leer liest (`OFF`, `010`, `~`), weist d-migrate beim Lesen
  mit Exit 7 ab; die Schemadatei führt keinen solchen Wert: Die Werte von `schema_format`, `name`, `version` und
  `expression` stehen in Anführungszeichen, und kein Name ist ein solches Wort (SPEC-470 Nr. 3 a), Nr. 7 f)). Einen
  benannten Typ (`custom_types` mit `ref_type`) kennt das Format nicht; d-migrate blockiert jede Änderung seiner Werte
  mit Exit 8.
- e) Transaktion: d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in einer
  Transaktion laufen; die Referenzanwendung setzt die Option nie, und die Skripte enthalten weder `BEGIN` noch `COMMIT`.

## 3. Runner

Flyway Open Source Edition (Apache-2.0) als Bibliothek im Prozess des Migrationsschritts, mit den Artefakten in
`REF_MIGRATION_RUNNER_ARTIFACTS` (`flyway-core`, `flyway-database-postgresql` und dessen Abhängigkeit
`flyway-database-cockroachdb`) und dem PostgreSQL-JDBC-Treiber.

- a) Aufruf: `migrate` über die Java-API (`Flyway.configure()`).
- b) Einstellungen: Die Skripte liest Flyway aus dem Dateisystem des Images (`locations`), `cleanDisabled` bleibt
  `true`, `outOfOrder` bleibt `false`, `validateOnMigrate` bleibt `true`, und `placeholderReplacement` steht
  ausdrücklich auf `false`, damit die Skripte unverändert angewendet werden, auch mit Platzhalter-Syntax.
- c) Die Prüfsummen von Flyway sind CRC32.
- d) Flyway führt jedes Skript in einer Transaktion aus und rollt ein fehlgeschlagenes zurück, wenn die Datenbank DDL
  in einer Transaktion unterstützt. d-migrate erzeugt für PostgreSQL nur Anweisungen, die in einer Transaktion laufen
  (Nr. 2 e)).
- e) Der Befehl `undo` gehört nicht zur Open Source Edition und wird nicht verwendet.

## 4. Werte der Pins

Die Digests und SHA-256 gehören in die Harness-Konfiguration des Repositorys. **Dort stehen sie noch nicht:** Das
Repository enthält noch keinen Code und keinen Build; bis dahin nennt sie allein diese Tabelle, und kein Lauf prüft
sie. Aussagen dieses Dokuments über die Harness-Konfiguration beschreiben den vorgesehenen Stand. Mit dem Build gilt:
Weicht ein Digest oder SHA-256 ab, bricht der Lauf bzw. der Bau mit Exit 2 ab; Änderungen regelt Abschnitt 7.

| Name | Wert | Bedeutung |
|---|---|---|
| `REF_MIGRATION_GENERATOR_IMAGE` | `ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08` | Anm. 1 |
| `REF_MIGRATION_RUNNER_ARTIFACTS` | Anm. 2 | Anm. 3 |
| `REF_MIGRATION_BASE_IMAGE` | `docker.io/library/eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` | Basis-Image des Images des Migrationsschritts, JRE 21 für Flyway und den Migrationsschritt; der Digest der Manifest-Liste steht in der Harness-Konfiguration |

Anm. 1: d-migrate als Container-Image für die Erzeugung der Skripte im Build der Referenzanwendung; es liegt in keinem
Image, das der Build erzeugt. Version 1.16.1, das Image der JVM, nicht die Variante `-native`; der Digest der
Manifest-Liste steht in der Harness-Konfiguration.

Anm. 2: Flyway Open Source Edition `13.13.0` (Maven Central, Gruppe `org.flywaydb`):
`flyway-core-13.13.0.jar` mit SHA-256 `2b86eac1b6b5aeb7bc1f39aa487c5aea1d24b3b433875c3cea95b1d6bc4f9681`;
`flyway-database-postgresql-13.13.0.jar` mit SHA-256 `4eecce17133eb64f960014ee1c6606182730eba7836ce0c46342a348be32661c`;
`flyway-database-cockroachdb-13.13.0.jar` (Abhängigkeit des PostgreSQL-Moduls) mit SHA-256
`a4edcb3217c580e83e479e0d85df979399037a6357b387ad4c97347fdc4a3381`; PostgreSQL-JDBC-Treiber
`org.postgresql:postgresql:42.7.14` mit SHA-256
`73914527305a40cce504b0d3d90b23caf565136912d607ae8ae7c5895512332c`

Anm. 3: Laufzeitartefakte im Image des Migrationsschritts; ihre SHA-256 stehen in der Harness-Konfiguration des
Repositorys und werden beim Bezug geprüft. Die übrigen transitiven Abhängigkeiten dieser Artefakte stehen mit Version
und SHA-256 in der Verifikationsdatei des Builds und in der SBOM. Flyway verlangt Java 17 oder neuer, ab Flyway 14
Java 21.

## 5. Vertrauensgrenze

- (a) d-migrate: Das Release `v1.16.1` trägt keine Signatur und keine Attestierung, das Image keine cosign-Signatur;
  die `.sha256`-Dateien des Releases liegen unsigniert im selben Kanal wie die Artefakte. Die SLSA-Provenienz im
  Index des Images ist unsigniert, keine Signatur und kein Nachweis gegen ein beim Erstbezug kompromittiertes Image.
  Der Digest im Repository sichert gegen den Austausch des Images nach dem Pinnen, nicht gegen ein beim Erstbezug
  bereits kompromittiertes Image. Das Image enthält Apache Kerby (`kerby-asn1` 2.0.3) mit CVE-2026-57914; es läuft
  allein im Build.
- (b) Flyway und Treiber: Maven Central stellt zu den Artefakten Signaturdateien (`.asc`) bereit; der Bezug prüft
  sie nicht, maßgeblich sind die SHA-256 der Pin-Konfiguration. Die SHA-256 in `REF_MIGRATION_RUNNER_ARTIFACTS` wurden
  aus dem Bezug berechnet, nicht aus einem unabhängigen Kanal.
- (c) Gegen ein beim Erstbezug bereits kompromittiertes Artefakt oder Image schützen die Pins in beiden Fällen nicht
  ([SPEC-115](../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister)).

## 6. Lizenz

Flyway Open Source Edition steht unter der Apache License 2.0, der PostgreSQL-JDBC-Treiber unter
BSD-2-Clause; beide stehen in `LICENSE_POLICY`.
d-migrate führt in jeder Form seines Releases (Container-Image, Fat-JAR, Native Binary) den Oracle-JDBC-Treiber
`ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions. Das Image des Migrationsschritts enthält
d-migrate nicht und verbreitet den Treiber damit nicht weiter. d-migrate ist ein Werkzeug, das der Build nur aufruft:
Nach dem Geltungsbereich von `LICENSE_POLICY` zählt seine eigene Lizenz (MIT), nicht die Lizenz seiner
Bestandteile; die Integrität sichert der Digest in `REF_MIGRATION_GENERATOR_IMAGE`.

Das Basis-Image bringt Betriebssystempakete mit, viele davon unter GPL oder LGPL. Lässt der Build sie unverändert,
blockieren sie die Lizenzprüfung nicht und werden im Lizenzbericht ausgewiesen. Die Laufzeitumgebung der JVM liegt
außerhalb der Paketverwaltung: Ihre Lizenz (GPL-2.0 mit Classpath-Ausnahme) wird zur manuellen Klärung markiert und
braucht eine dokumentierte Bewertung. Pakete, die der Build hinzufügt oder aktualisiert, fallen unter die volle Prüfung.

Das Projekt veröffentlicht keine Images. Sie bauen sie selbst; wer ein Image weitergibt, trägt die Pflichten aus den
Lizenzen seiner Bestandteile, bei GPL-Paketen insbesondere zum Quelltext.

## 7. Änderung

Eine Änderung von Version, SHA-256 oder Digest ist eine reviewte Änderung der Harness-Konfiguration und braucht eigene
E2E-Läufe. Der Austausch eines Werkzeugs gegen ein anderes ändert dieses Dokument und die Pins der Referenzanwendung;
das Framework ist davon nicht berührt.

## 8. Persistenzdialekt

Der Persistenzadapter bedient PostgreSQL. Die Festlegungen des Frameworks,
die vom Dialekt abhängen, gelten für die Referenz so:

- a) Bezeichner: PostgreSQL kürzt Bezeichner über 63 Byte.
- b) CHECK: Der Name eines CHECK muss nur je Tabelle eindeutig sein. Das Anlegen eines CHECK
  ohne `NOT VALID` prüft jede Zeile der Tabelle und hält die Sperre `ACCESS EXCLUSIVE`.
- c) Rolle: PostgreSQL verlangt für `ALTER TABLE` das Eigentum an der Tabelle; der Eigentümer hält alle Rechte an ihr
  und kann sie sich jederzeit wieder erteilen. Die Rolle des Migrationsschritts ist deshalb Eigentümerin der Tabellen
  `obj_*` und `rel_*`; das Framework überlässt das dem Dialekt.
- d) TLS: Dem JDBC-Treiber `org.postgresql:postgresql` (`REF_MIGRATION_RUNNER_ARTIFACTS`) übergibt das Framework die
  Socket-Fabrik über `sslfactory` und setzt `sslmode=verify-full`; ohne `sslmode` gilt beim Treiber `prefer`, also
  kein erzwungenes TLS.
- e) Sicherung: Basis-Backup und WAL-Archivierung mit `archive_timeout` gleich `WAL_ARCHIVE_TIMEOUT`.
- f) Mandanten: Beide Mandanten der Referenzanwendung teilen dieselben Tabellen; die Trennung setzt der
  Persistenzadapter in jeder Abfrage durch ([ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md)).
  Mit `tenant_id` im Index werden Namen länger; PostgreSQL kürzt Bezeichner über 63 Byte (Nr. 8 a)), prüfen Sie deshalb
  die Namen der Indizes, die der Generator vergibt. Zusammengesetzte Primärschlüssel und je Mandant eindeutige Indizes
  erzeugt d-migrate 1.16.1 aus der Schemadatei ohne Overlay (P11 in
  [ADR-0034](../plan/adr/0034-migrationsschritt-generator-d-migrate.md)).

## 9. Vergleich der Typstände

Das Framework bietet den Vergleich zweier Snapshots als öffentliche Funktion an (`SnapshotComparator`). Die
Referenzanwendung ruft ihn noch nicht auf: Der Nachweis (`E2E-030`) ist nicht gebaut und kommt mit den Kompositionen der
Referenzanwendung. Er ruft den Vergleich im eigenen Prozess mit dem bei der Initialisierung abgeleiteten Snapshot und
mit **mitgelieferten früheren Ständen** auf. Die Fälle sind ein neues nullbares Feld (kompatibel), ein geänderter
Datentyp,
ein neues Pflichtfeld, ein engerer Wertebereich, ein entferntes Feld und eine geänderte Pseudonymisierung (je
inkompatibel, mit Typ und Feld in der Liste) und unveränderte Typen (ohne Änderung). Beide Snapshots und die
Datenhaltung bleiben unverändert; beide Kompositionen liefern dasselbe Ergebnis. Der Migrationsschritt nutzt den
Vergleich nicht.
