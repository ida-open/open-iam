# ADR-0035: Referenzbestückung des Runners: Flyway Open Source Edition

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)

**Schärft:** [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis)

## Kontext

[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), Glossar des Lastenhefts).

**Belege.** Die Aussagen über Flyway, den Treiber und die Registries, auf die sich die Referenzbestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) stützt, sind am
2026-11-24 abgefragt; Skripte und Ausgaben liegen unter [`belege/0035/`](belege/0035/README.md) (P1). Flyway selbst
lief nicht: was es mit den Skripten tut, belegt erst die Vertragsprüfung gegen die Bestückung.

| Aussage | Quelle | Abruf | Beleg |
|---|---|---|---|
| Flyway Open Source Edition 13.13.0 (`flyway-core`, `flyway-database-postgresql`, `flyway-database-cockroachdb`) und `org.postgresql:postgresql:42.7.14` liegen bei Maven Central (Gruppen `org.flywaydb` bzw. `org.postgresql`); veröffentlicht am 2026-11-19 bzw. 2026-10-07 | Maven Central, Verzeichnislisten der Versionen | 2026-11-24 | P1 `abfrage.out` |
| `flyway-database-cockroachdb` ist laut POM eine Abhängigkeit von `flyway-database-postgresql` | POM von `flyway-database-postgresql` 13.13.0 | 2026-11-24 | P1 |
| Maven Central führt zu den Dateien `.sha1`, `.md5` und `.asc` (beim Treiber auch `.asc.sha1` und `.asc.md5`), keine SHA-256; die SHA-256 der Pins sind aus dem Bezug berechnet und gleich den Pins in der Dokumentation der Referenzanwendung; die SHA-1 aus dem Bezug gleichen denen von Maven Central | Maven Central, Dateien der Versionen; berechnet aus dem Bezug (die frühere Fassung der Spezifikation nannte die Berechnung vom 2026-11-22) | 2026-11-24 | P1 |
| Lizenz Apache-2.0 (`flyway-parent` 13.13.0, Lizenz-URL auf die `README.txt` des Repositorys von Flyway) und BSD-2-Clause (`postgresql` 42.7.14); die Redgate Edition hat die Maven-Gruppe `com.redgate.flyway` und den Bezug über `download.red-gate.com` | POM; Dokumentation von Flyway, Seite „API (Java)“ | 2026-11-24 | P1 |
| Flyway verlangt Java 17 oder neuer, ab Flyway 14 Java 21 | Dokumentation von Flyway, „API (Java)“, Abschnitt „Supported Java Versions“ | 2026-11-24 | P1 |
| Voreinstellungen `cleanDisabled` `true`, `outOfOrder` `false`, `validateOnMigrate` `true`, `placeholderReplacement` `true` (die Bestückung setzt es auf `false`) | Dokumentation von Flyway, Einstellungen `flyway.cleanDisabled`, `flyway.outOfOrder`, `flyway.validateOnMigrate`, `flyway.placeholderReplacement` | 2026-11-24 | P1 |
| Die Prüfsummen von Flyway sind CRC32 (für SQL-Migrationen) | Dokumentation von Flyway, Befehl `validate` | 2026-11-24 | P1 |
| Flyway führt Skripte in einer Transaktion aus (`executeInTransaction` Voreinstellung `true`); `group` bündelt ausstehende Migrationen nur für Datenbanken mit DDL in Transaktionen. Dass ein fehlgeschlagenes Skript zurückgerollt wird, ist daraus gefolgert, nicht belegt | Dokumentation von Flyway, Einstellungen `flyway.executeInTransaction` und `flyway.group` | 2026-11-24 | P1; `RUNNER-04` |
| `undo` gehört nicht zur Open Source Edition (die Dokumentation führt es als Funktion von Flyway Teams) | Dokumentation von Flyway, Befehl `undo` | 2026-11-24 | P1 |
| Digest der Manifest-Liste von `eclipse-temurin:21-jre` bei Docker Hub gleich `REF_SCHEMA_APP_BASE_IMAGE` (SPEC-275); die frühere Fassung nannte die Abfrage vom 2026-11-22 | Registry Docker Hub, `/v2/library/eclipse-temurin/manifests/21-jre` | 2026-11-24 | P1 `registry.out` |

Nicht belegt sind die Aussage, dass Flyway nach der Dokumentation ein fehlgeschlagenes Skript zurückrollt (siehe
Tabelle), die Fortführung der Open Source Edition über Version 13 hinaus und die Eignung der Skripte im Namensschema
`V<n>__<d>.sql` für Flyway ohne Umbau; die Namen folgen dem Schema `V<Version>__<Beschreibung>.sql`, ein Lauf mit
Flyway liegt nicht vor.

## Entscheidung

Wir wählen **Flyway Open Source Edition als Bibliothek im Prozess der Schema-App der Referenzanwendung, hinter dem
Port `SchemaMigrationRunner`, mit einem Adapter, der die Operationen des Ports auf die Java-API von Flyway abbildet**.
Edition, Version, Treiberversion, Basis-Image und Hashes stehen in der Referenzbestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) und gelten nur
für die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks legt einen Runner fest
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) Teilentscheidung 2).

Flyway erfüllt die beiden Eigenschaften, die der Port von jedem Runner verlangt: Es läuft als Bibliothek im Prozess
der Schema-App (`RUNNER-07`) und wendet SQL-Dateien an. Damit die Bytes unverändert bleiben, setzt die Bestückung
`placeholderReplacement` auf `false` (`RUNNER-01`). Die Artefakte von Flyway und des Treibers stammen aus Maven
Central, das Image von d-migrate aus `ghcr.io`; der Hash bzw. Digest sichert gegen einen Austausch nach dem Pinnen,
nicht gegen einen kompromittierten Erstbezug
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)).

## Verglichene Alternativen

Frage: Welcher Runner gehört in die Referenzbestückung? Die beiden Eigenschaften der Entscheidung von
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) (Bibliothek im Prozess, SQL-Dateien unverändert)
begrenzen die Wahl.

| Option | Pro | Contra |
|---|---|---|
| **A — Flyway Open Source Edition als Bibliothek im Prozess der Schema-App (gewählt)** | Ein Prozess und ein Image; keine zweite Vertrauensgrenze; die Schema-App steuert Reihenfolge, Zielstand je Phase und Prüfungen selbst; die Java-API (`Flyway.configure()`) ist für den Start aus einer Anwendung dokumentiert; Verlauf und Prüfsummen sind eingebaut; Apache-2.0 (POM von `flyway-parent`, Belege unten) | Flyway und seine Abhängigkeiten liegen im Classpath der Schema-App; ein Wechsel der Version ist ein Release der Schema-App (ab Flyway 14 verlangt die Flyway-Dokumentation Java 21, Belege unten); kein `undo` in der Open Source Edition; die Prüfsummen sind CRC32 |
| B — Liquibase als Bibliothek | Eine zweite verbreitete Werkzeugfamilie | Ein Changelog statt SQL-Dateien im Namensschema der Skripte (siehe Teilentscheidung 1, Option C); kein Gewinn für die benötigten Funktionen |
| C — Flyway-Kommandozeile oder -Image als eigener Container neben der Schema-App | Das Werkzeug bleibt vom Programm getrennt | Verletzt die Eigenschaft 1 der Entscheidung: ein zweiter Container und eine Orchestrierung im Release (Docker-in-Docker oder ein weiterer Schritt); das Versionszeichen müsste außerhalb des Laufs des Werkzeugs geschrieben werden; ein weiterer Schritt, der scheitern kann |
| D — Redgate Edition (Community) von Flyway | Dieselbe Funktionsfamilie mit Anschluss an die kostenpflichtigen Stufen | Bezug unter der Redgate EULA, nicht in der Lizenzpolitik (SPEC-196); `undo` bleibt Teams vorbehalten; kein Gewinn für die benötigten Funktionen (`migrate`, `validate`, `info`) |
| E — Eigener Runner im Projekt (JDBC, eigener Verlauf) | Keine Fremdabhängigkeit; auf das Produkt der Referenz zugeschnitten | Wir bauen und warten Verlauf, Prüfsummen, Sperren und Fehlerverhalten (Teilzustand) selbst; jedes Fehlerbild eines Migrationswerkzeugs ist eigener Aufwand; der Test-Runner von `blf-testing` ist dafür nicht gedacht |

## Konsequenzen

- Negativ (Referenzbestückung): Flyway Open Source Edition 13.13.0, der PostgreSQL-JDBC-Treiber, das Basis-Image und
  das Image von d-migrate stehen als Pins in der Dokumentation der Referenzanwendung; zwei Werkzeuge sind
  Abhängigkeiten der Werkzeugkette, ihre Artefakte, Images und das Image der Schema-App gehören in die
  Supply-Chain-Prüfung ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)), und eine Änderung von Version,
  SHA-256 oder Digest braucht eigene E2E-Läufe.
- Negativ (Referenzbestückung): Der Erstbezug der Artefakte ist nicht durch eine geprüfte Signatur gesichert:
  d-migrate trägt keine, und die Signaturdateien (`.asc`) von Maven Central prüft der Bezug nicht; die SHA-256 der
  Pin-Konfiguration sind aus dem Bezug berechnet und schließen nur den späteren Austausch aus (Restrisiko in SPEC-272
  Nr. 4 und SPEC-282; die Lieferkette von d-migrate steht in
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)).
- Negativ (Referenzbestückung): Flyway Open Source Edition kennt keinen `undo`-Befehl (die Dokumentation führt ihn als
  Funktion von Flyway Teams); die Rücknahme ist eine Vorwärtskorrektur, die der Port auch für andere Runner so
  festlegt.
- Negativ (Referenzbestückung): Was Flyway mit den Skripten tut, ist erst mit der Vertragsprüfung gegen die Bestückung
  belegt, nicht durch die Dokumentation allein; eine Probe mit Flyway 13.13.0 liegt nicht vor. `RUNNER-01` prüft, dass
  Flyway mit `placeholderReplacement = false` die Bytes unverändert anwendet, `RUNNER-04` zusammen mit d-migrate, das
  für PostgreSQL nur transaktionale Anweisungen erzeugt, dass ein fehlgeschlagenes Skript keinen Teilzustand
  hinterlässt; die Prüfung auf Lücken und Nachholen (`RUNNER-02`) liegt im Adapter, nicht in Flyway (Dokumentation der
  Referenzanwendung).
- Negativ (Referenzbestückung): Der Port verlangt mit `firstScriptWrite`, dass der Runner Anweisungen der Schema-App
  in der Transaktion des ersten Skripts nach dessen Anweisungen ausführt, gemeinsam festgeschrieben oder keines
  (`RUNNER-05`, [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)
  Nr. 1; Anlass ist das Audit einer TLS-Abweichung bei der Erstinstallation,
  [ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)). Ob Flyway das kann, etwa über einen Callback in der
  Transaktion der Migration, ist nicht belegt; ebenso nicht, ob Flyway vor dem ersten Skript seine Verlaufstabelle in
  einer eigenen Transaktion anlegt. Bis der Fall `RUNNER-05` gegen die Bestückung läuft, ist nicht belegt, dass die
  Referenzbestückung den Port erfüllt.
- Folgepflicht: Wer den Runner der Referenz austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung)
  und besteht dieselben Fälle (`RUNNER-01` bis `RUNNER-07`).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen den Adapter von Flyway ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)); ein Runner, der einen Container oder ein weiteres Programm startet, fällt in `RUNNER-07` durch | `make contract-test` |
| Schema-Prüfung | SHA-256 jedes Artefakts des Runners und Digest jedes Images gegen die Pin-Konfiguration ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- nach der Linie 13 keine Open Source Edition von Flyway mehr unter `org.flywaydb` und Apache-2.0 erscheint, sodass
  die gepinnte Linie keine Korrekturen mehr erhält, oder ein Fall `RUNNER-01` bis `RUNNER-07` gegen die Bestückung
  fehlschlägt;
- der Fall `RUNNER-05` mit `firstScriptWrite` erstmals gegen Flyway läuft: besteht er nicht, die Frage erneut bewerten
  (ein anderer Runner der Bibliotheksform oder ein eigener Runner, Option E);
- ein Release von Flyway oder des Treibers eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern
  lässt;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (eine Funktion von Flyway Teams, im
  Port nicht vorgesehen).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
