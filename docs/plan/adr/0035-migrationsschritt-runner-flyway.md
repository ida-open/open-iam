# ADR-0035: Migrationsschritt der Referenzanwendung: Flyway Open Source Edition als Runner

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0034](0034-migrationsschritt-generator-d-migrate.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)

**Schärft:** [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung),
[`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis)

## Kontext

Das Framework führt nie DDL aus und legt kein Werkzeug zur Migration fest
([ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md)). Die Referenzanwendung, die vom Projekt bereitgestellte
Nachweisanwendung ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), Glossar des
Lastenhefts), hält ihr Schema mit einem Migrationsschritt aktuell, der vor dem Start der Anwendung läuft: Der Generator
([ADR-0034](0034-migrationsschritt-generator-d-migrate.md)) erzeugt im Build aus der Schemadatei die Skripte, ein
Runner wendet sie an
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)). Diese ADR wählt den
Runner. Sie gilt nur der Referenzanwendung: Wer das Framework einsetzt, wählt sein Migrationswerkzeug selbst.

Entscheidungsdruck: Der Runner läuft im Migrationsschritt mit einer Datenbankrolle, die DDL darf. Seine Artefakte und
die des Treibers sind Bestandteil eines ausgelieferten Images und unterliegen der Lizenzpolicy
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) und der Supply-Chain-Prüfung
([`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister)).

**Belege.** Die Aussagen über Flyway, den Treiber und die Registries, auf die sich die Bestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)) stützt, sind am
2026-11-24 abgefragt; Skripte und Ausgaben liegen unter [`belege/0035/`](belege/0035/README.md) (P1). Flyway selbst
lief nicht: Was es mit den Skripten tut, belegt keine Probe.

| Aussage | Quelle | Abruf | Beleg |
|---|---|---|---|
| Flyway Open Source Edition 13.13.0 (`flyway-core`, `flyway-database-postgresql`, `flyway-database-cockroachdb`) und `org.postgresql:postgresql:42.7.14` liegen bei Maven Central (Gruppen `org.flywaydb` bzw. `org.postgresql`); veröffentlicht am 2026-11-19 bzw. 2026-10-07 | Maven Central, Verzeichnislisten der Versionen | 2026-11-24 | P1 `abfrage.out` |
| `flyway-database-cockroachdb` ist laut POM eine Abhängigkeit von `flyway-database-postgresql` | POM von `flyway-database-postgresql` 13.13.0 | 2026-11-24 | P1 |
| Maven Central führt zu den Dateien `.sha1`, `.md5` und `.asc` (beim Treiber auch `.asc.sha1` und `.asc.md5`), keine SHA-256; die SHA-256 der Pins sind aus dem Bezug berechnet und gleich den Pins in der Dokumentation der Referenzanwendung; die SHA-1 aus dem Bezug gleichen denen von Maven Central | Maven Central, Dateien der Versionen; berechnet aus dem Bezug | 2026-11-24 | P1 |
| Lizenz Apache-2.0 (`flyway-parent` 13.13.0, Lizenz-URL auf die `README.txt` des Repositorys von Flyway) und BSD-2-Clause (`postgresql` 42.7.14); die Redgate Edition hat die Maven-Gruppe `com.redgate.flyway` und den Bezug über `download.red-gate.com` | POM; Dokumentation von Flyway, Seite „API (Java)“ | 2026-11-24 | P1 |
| Flyway verlangt Java 17 oder neuer, ab Flyway 14 Java 21 | Dokumentation von Flyway, „API (Java)“, Abschnitt „Supported Java Versions“ | 2026-11-24 | P1 |
| Voreinstellungen `cleanDisabled` `true`, `outOfOrder` `false`, `validateOnMigrate` `true`, `placeholderReplacement` `true` (die Bestückung setzt es auf `false`) | Dokumentation von Flyway, Einstellungen `flyway.cleanDisabled`, `flyway.outOfOrder`, `flyway.validateOnMigrate`, `flyway.placeholderReplacement` | 2026-11-24 | P1 |
| Die Prüfsummen von Flyway sind CRC32 (für SQL-Migrationen) | Dokumentation von Flyway, Befehl `validate` | 2026-11-24 | P1 |
| Flyway führt Skripte in einer Transaktion aus (`executeInTransaction` Voreinstellung `true`); `group` bündelt ausstehende Migrationen nur für Datenbanken mit DDL in Transaktionen. Dass ein fehlgeschlagenes Skript zurückgerollt wird, ist daraus gefolgert, nicht belegt | Dokumentation von Flyway, Einstellungen `flyway.executeInTransaction` und `flyway.group` | 2026-11-24 | P1 |
| `undo` gehört nicht zur Open Source Edition (die Dokumentation führt es als Funktion von Flyway Teams) | Dokumentation von Flyway, Befehl `undo` | 2026-11-24 | P1 |
| Digest der Manifest-Liste von `eclipse-temurin:21-jre` bei Docker Hub gleich `REF_MIGRATION_BASE_IMAGE` (SPEC-275) | Registry Docker Hub, `/v2/library/eclipse-temurin/manifests/21-jre` | 2026-11-24 | P1 `registry.out` |

Nicht belegt sind die Aussage, dass Flyway nach der Dokumentation ein fehlgeschlagenes Skript zurückrollt (siehe
Tabelle), dass es mit `placeholderReplacement = false` die Bytes der Skripte unverändert anwendet, die Fortführung der
Open Source Edition über Version 13 hinaus und die Eignung der Skripte im Namensschema `V<n>__<d>.sql` für Flyway ohne
Umbau; die Namen folgen dem Schema `V<Version>__<Beschreibung>.sql`, ein Lauf mit Flyway liegt nicht vor.

## Entscheidung

Wir wählen **Flyway Open Source Edition als Bibliothek im Prozess des Migrationsschritts der Referenzanwendung,
aufgerufen über die Java-API mit `migrate`**. Edition, Version, Treiberversion, Basis-Image und Hashes stehen in der
Bestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)) und gelten nur für
die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks legt einen Runner fest.

Flyway läuft als Bibliothek im selben Prozess und wendet SQL-Dateien in der Reihenfolge ihrer Nummern an. Damit die
Bytes unverändert bleiben, setzt die Bestückung `placeholderReplacement` auf `false`. Die Artefakte von Flyway und des
Treibers stammen aus Maven Central, das Image von d-migrate aus `ghcr.io`; der Hash bzw. Digest sichert gegen einen
Austausch nach dem Pinnen, nicht gegen einen kompromittierten Erstbezug
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung)).

## Verglichene Alternativen

Frage: Welcher Runner gehört in den Migrationsschritt? Er soll als Bibliothek im Prozess laufen und SQL-Dateien
unverändert anwenden.

| Option | Pro | Contra |
|---|---|---|
| **A — Flyway Open Source Edition als Bibliothek im Prozess des Migrationsschritts (gewählt)** | Ein Prozess und ein Image; keine zweite Vertrauensgrenze; der Migrationsschritt steuert den Aufruf selbst; die Java-API (`Flyway.configure()`) ist für den Start aus einer Anwendung dokumentiert; Verlauf und Prüfsummen sind eingebaut; Apache-2.0 (POM von `flyway-parent`, Belege oben) | Flyway und seine Abhängigkeiten liegen im Classpath des Migrationsschritts; ein Wechsel der Version ist ein Release des Migrationsschritts (ab Flyway 14 verlangt die Flyway-Dokumentation Java 21, Belege oben); kein `undo` in der Open Source Edition; die Prüfsummen sind CRC32 |
| B — Liquibase als Bibliothek | Eine zweite verbreitete Werkzeugfamilie | Ein Changelog statt SQL-Dateien im Namensschema der Skripte; kein Gewinn für die benötigten Funktionen |
| C — Flyway-Kommandozeile oder -Image als eigener Container neben dem Migrationsschritt | Das Werkzeug bleibt vom Programm getrennt | Ein zweiter Container und eine Orchestrierung im Release (Docker-in-Docker oder ein weiterer Schritt); ein weiterer Schritt, der scheitern kann |
| D — Redgate Edition (Community) von Flyway | Dieselbe Funktionsfamilie mit Anschluss an die kostenpflichtigen Stufen | Bezug unter der Redgate EULA, nicht in der Lizenzpolitik (SPEC-196); `undo` bleibt Teams vorbehalten; kein Gewinn für die benötigten Funktionen (`migrate`, `validate`, `info`) |
| E — Eigener Runner im Projekt (JDBC, eigener Verlauf) | Keine Fremdabhängigkeit; auf das Produkt der Referenz zugeschnitten | Wir bauen und warten Verlauf, Prüfsummen, Sperren und Fehlerverhalten (Teilzustand) selbst; jedes Fehlerbild eines Migrationswerkzeugs ist eigener Aufwand |

## Konsequenzen

- Negativ: Flyway Open Source Edition 13.13.0, der PostgreSQL-JDBC-Treiber, das Basis-Image und das Image von d-migrate
  stehen als Pins in der Dokumentation der Referenzanwendung; zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette, ihre
  Artefakte, Images und das Image des Migrationsschritts gehören in die Supply-Chain-Prüfung
  ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)), und eine Änderung von Version, SHA-256 oder Digest
  braucht eigene E2E-Läufe.
- Negativ: Der Erstbezug der Artefakte ist nicht durch eine geprüfte Signatur gesichert: d-migrate trägt keine, und die
  Signaturdateien (`.asc`) von Maven Central prüft der Bezug nicht; die SHA-256 der Pin-Konfiguration sind aus dem
  Bezug berechnet und schließen nur den späteren Austausch aus (die Lieferkette von d-migrate steht in
  [ADR-0034](0034-migrationsschritt-generator-d-migrate.md)).
- Negativ: Flyway Open Source Edition kennt keinen `undo`-Befehl (die Dokumentation führt ihn als Funktion von Flyway
  Teams); die Referenzanwendung nimmt keine Änderung zurück, sie korrigiert vorwärts mit einem neuen Skript.
- Negativ: Was Flyway mit den Skripten tut (unveränderte Bytes bei `placeholderReplacement = false`, Zurückrollen eines
  fehlgeschlagenen Skripts), ist durch die Dokumentation belegt, nicht durch einen Lauf; eine Probe mit Flyway 13.13.0
  liegt nicht vor. Dass d-migrate für PostgreSQL nur transaktionale Anweisungen erzeugt
  ([ADR-0034](0034-migrationsschritt-generator-d-migrate.md)), ist die Voraussetzung dafür, dass ein fehlgeschlagenes
  Skript keinen Teilzustand hinterlässt.
- Folgepflicht: Wer den Runner der Referenz austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Pin-Prüfung der Referenzanwendung | SHA-256 jedes Artefakts des Runners und des Treibers und Digest des Basis-Images gleichen den Pins der Harness-Konfiguration; bei Abweichung bricht der Lauf mit Exit 2 ab, bevor das Artefakt verwendet wird ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--migrationsschritt-der-referenzanwendung) Nr. 2) | Lauf der Referenzanwendung, kein Target des Frameworks |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- nach der Linie 13 keine Open Source Edition von Flyway mehr unter `org.flywaydb` und Apache-2.0 erscheint, sodass die
  gepinnte Linie keine Korrekturen mehr erhält;
- ein Skript im Migrationsschritt nicht angewendet wird, wie es abgelegt ist (verändert durch Platzhalter) oder ein
  fehlgeschlagenes Skript einen Teilzustand hinterlässt: dann die Frage erneut bewerten (ein anderer Runner der
  Bibliotheksform oder ein eigener Runner, Option E);
- ein Release von Flyway oder des Treibers eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern
  lässt;
- die Referenzanwendung eine Rücknahme mit Zustandsprüfung verlangt (eine Funktion von Flyway Teams).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
