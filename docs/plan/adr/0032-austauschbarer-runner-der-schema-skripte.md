# ADR-0032: Austauschbarer Runner für die Schema-Skripte und Bestückung der Referenzanwendung

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-QA-35`](../../../spec/lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md), [ADR-0020](0020-persistenz-und-messagingprodukt.md),
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)

**Schärft:** [`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-066`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-261`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-274`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-275`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter),
[`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister),
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)

## Kontext

[ADR-0028](0028-persistenzschema-und-schema-migration.md) und
[ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md) legen fest, dass die Schema-App die im Build
erzeugten Skripte selbst ausführt. Wer das Ausführungswerkzeug wählt, ist damit nicht entschieden. Das Framework ist
eine Library, die eine Anwendung einbettet; Persistenzprodukt und Werkzeuge der Migration legt das Framework nicht fest,
und die Festlegung auf ein Produkt trifft die Referenzanwendung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)),
nicht den Kern. Die Referenzanwendung ist zugleich der Nachweis, dass das Framework funktioniert
([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), Glossar des Lastenhefts).

Entscheidungsdruck: Wer ein Ausführungswerkzeug im Framework festschreibt, bindet jede Installation an dessen Edition,
Lizenz und Lieferkette und macht einen Wechsel zu einer Änderung des Frameworks. Wer nichts festlegt, kann nicht prüfen,
ob die Schema-App ihre Zusagen einhält: Skripte unverändert angewendet, Prüfsummen und Reihenfolge, Versionszeichen erst
nach erfolgreichem Lauf, fail-closed bei Abweichung. Eine Fehlentscheidung betrifft Daten und die privilegierte Rolle
der Schema-App.

**Belege.** Die Aussagen über Flyway, den Treiber und die Registries, auf die sich die Referenzbestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) stützt, sind am
2026-11-24 abgefragt; Skripte und Ausgaben liegen unter [`belege/0032/`](belege/0032/README.md) (P1). Flyway selbst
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

Wir wählen **einen Port `SchemaMigrationRunner` mit sieben Vertragsregeln und einer Vertragsprüfung, die jeder Runner
besteht, und legen das Werkzeug hinter dem Port nur in der Referenzbestückung der Referenzanwendung fest: Flyway Open
Source Edition als Runner. Die Betriebsadapter-Artefakte und die übrigen veröffentlichten Artefakte des Frameworks
legen keinen Runner fest**; die Schema-App einer Installation mit Betriebsadapter setzt der Entwickler/Integrator der
Anwendung zusammen
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)
Nr. 6).

Das Framework legt die Form der Artefakte fest (Schemadatei im Format von d-migrate, Skripte im eigenen Namensschema
`V<n>__<d>.sql`, Manifest, Prüfsummen, Versionszeichen, Berichtsfelder), die Betriebsregel (Schema-App vor dem Start der
Anwendung) und den Port samt Vertragsprüfung
([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)). Es legt keine
Edition, keine Version, keine Treiberversion, kein Basis-Image und keinen Hash eines Ausführungswerkzeugs fest. Diese
Werte stehen in der Referenzbestückung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) und gelten nur für
die Referenzanwendung. Die Vertragsprüfung läuft gegen den Runner der Bestückung und gegen einen Test-Runner, den
`blf-testing` liefert; `SCHEMA-E2E-025` zeigt, dass der Austausch Skripte, Versionszeichen und Bericht unverändert
lässt. Die Schema-E2E gegen ein Betriebsadapter-Artefakt laufen mit der Schema-App der Referenzanwendung und deren
Runner ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)); das Artefakt selbst
bringt keinen mit.

Zwei Eigenschaften verlangt das Framework von jedem Runner, nicht nur von dem der Referenz; sie begrenzen die Wahl:

1. **Bibliothek im Prozess der Schema-App** (`RUNNER-07`,
   [`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)
   Nr. 1). Die Zusagen der Schema-App hängen an ihrem eigenen Prozess: Sie hält während des Laufs die Sperre in der
   Datenbank, übergibt dem Runner die Verbindung der Migrationsrolle, prüft vor jeder Änderung Prüfsummen und Verlauf
   und schreibt Versionszeichen und Snapshots erst nach `migrate` und Strukturprüfung
   ([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 3 und
   Nr. 6). Ein eigenes Programm oder ein Container öffnete eine eigene Verbindung außerhalb dieser Sperre und dieser
   Prüfungen, und ein Container aus dem Container der Schema-App bräuchte einen Container-Daemon mit weitreichenden
   Rechten.
2. **Skripte als SQL-Dateien, unverändert angewendet** (`RUNNER-01`). Geprüft und durch SHA-256 festgelegt sind die
   Bytes, die der Skriptgenerator erzeugt
   ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators); in der Referenzbestückung
   d-migrate); ein Runner, der nur ein eigenes Changelog-Format ausführt, wendete etwas anderes an
   als das, was im Pull Request geprüft wurde. Das Namensschema ist eine Festlegung der Spezifikation, kein Format eines
   Werkzeugs ([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); der Runner erhält Nummer, Name
   und Inhalt über `ScriptSet`.

Ein anderes Werkzeug ist damit zulässig, wenn es als Bibliothek im Prozess läuft, die SQL-Dateien unverändert anwendet
und die Fälle `RUNNER-01` bis `RUNNER-07` besteht. Ein Werkzeug, das nur als Kommandozeile oder Container läuft, oder
eines, das nur Changelogs ausführt, ist für jede Installation ausgeschlossen, die die Schema-App verwendet.

## Verglichene Alternativen

Teilentscheidung 1: Wie bindet das Framework das Ausführungswerkzeug?

| Option | Pro | Contra |
|---|---|---|
| **A — Port `SchemaMigrationRunner` mit austauschbarem Runner und Vertragsprüfung (gewählt)** | Das Werkzeug ist nach der Lizenz- und Lieferkettenlage der Installation wählbar, unter den Bibliotheken, die SQL-Dateien im Prozess anwenden; ein Wechsel ändert nur die Bestückung; die Zusagen der Schema-App (unverändert, Reihenfolge, Prüfsummen, Versionszeichen erst nach Erfolg, fail-closed) sind unabhängig vom Werkzeug prüfbar; die Framework-Artefakte tragen kein Ausführungswerkzeug in ihrer Lieferkette | Ein Port mit sieben Regeln und Fällen ist zu pflegen; der Port ist der kleinste gemeinsame Nenner (eine Funktion wie `undo` oder die Zustandsprüfung eines Werkzeugs ist nicht Teil des Vertrags); Werkzeuge, die nur als Kommandozeile, Container oder mit Changelog laufen, sind ausgeschlossen; ein Wechsel des Runners bei bestehender Datenbank braucht eine Übernahme des Verlaufs außerhalb des Frameworks |
| B — Flyway Open Source Edition fest im Framework | Ein Werkzeug, keine Port-Pflege; verbreitet, Verlauf und Prüfsummen eingebaut | Jede Installation erbt Edition, Lizenz (Redgate-Editionen daneben, EULA) und Lieferkette von Flyway; die Open Source Edition gibt Redgate heraus (Entwickler-Organisation im POM), ob sie über Version 13 hinaus fortgeführt wird, ist nicht belegt; ein Wechsel ist eine Änderung des Frameworks; die Zusagen sind nur mit diesem Werkzeug prüfbar |
| C — Liquibase fest im Framework | Ein verbreitetes Werkzeug; d-migrate erzeugt den Anfangsstand auch als Liquibase-Changelog (`export liquibase`, Anwenderhandbuch von d-migrate 3.11) | Ein Changelog statt einfacher SQL-Dateien; Folgestände erzeugt d-migrate nur als SQL-Differenz (`schema migrate`), nicht als Changelog, und angewendet würde ein anderes Format als das geprüfte; dieselbe Bindung aller Installationen wie bei B |
| D — Nur Skripte und Manifest, kein Runner im Framework; der Betreiber führt sie mit seinem Werkzeug aus, die Schema-App veröffentlicht nur | Das Framework trägt kein Ausführungswerkzeug und keinen Treiber im privilegierten Programm; maximale Freiheit des Betreibers | Die Zusagen der Schema-App (Prüfsumme vor jeder Änderung, Versionszeichen erst nach dem Lauf, Strukturprüfung nach dem Lauf, idempotenter Gesamtablauf) liegen außerhalb des Programms und sind nicht prüfbar; zwischen Lauf des Werkzeugs und Veröffentlichung entsteht ein weiterer Schritt, der scheitern kann; die Reihenfolge je Release ist nicht mehr durch ein Programm gesichert |

Teilentscheidung 2: Welcher Runner gehört in die Referenzbestückung?

| Option | Pro | Contra |
|---|---|---|
| **A — Flyway Open Source Edition als Bibliothek im Prozess der Schema-App (gewählt)** | Ein Prozess und ein Image; keine zweite Vertrauensgrenze; die Schema-App steuert Reihenfolge, Zielstand je Phase und Prüfungen selbst; die Java-API (`Flyway.configure()`) ist für den Start aus einer Anwendung dokumentiert; Verlauf und Prüfsummen sind eingebaut; Apache-2.0 (POM von `flyway-parent`, Belege unten) | Flyway und seine Abhängigkeiten liegen im Classpath der Schema-App; ein Wechsel der Version ist ein Release der Schema-App (ab Flyway 14 verlangt die Flyway-Dokumentation Java 21, Belege unten); kein `undo` in der Open Source Edition; die Prüfsummen sind CRC32 |
| B — Liquibase als Bibliothek | Eine zweite verbreitete Werkzeugfamilie | Ein Changelog statt SQL-Dateien im Namensschema der Skripte (siehe Teilentscheidung 1, Option C); kein Gewinn für die benötigten Funktionen |
| C — Flyway-Kommandozeile oder -Image als eigener Container neben der Schema-App | Das Werkzeug bleibt vom Programm getrennt | Verletzt die Eigenschaft 1 der Entscheidung: ein zweiter Container und eine Orchestrierung im Release (Docker-in-Docker oder ein weiterer Schritt); das Versionszeichen müsste außerhalb des Laufs des Werkzeugs geschrieben werden; ein weiterer Schritt, der scheitern kann |
| D — Redgate Edition (Community) von Flyway | Dieselbe Funktionsfamilie mit Anschluss an die kostenpflichtigen Stufen | Bezug unter der Redgate EULA, nicht in der Lizenzpolitik (SPEC-196); `undo` bleibt Teams vorbehalten; kein Gewinn für die benötigten Funktionen (`migrate`, `validate`, `info`) |
| E — Eigener Runner im Projekt (JDBC, eigener Verlauf) | Keine Fremdabhängigkeit; auf das Produkt der Referenz zugeschnitten | Wir bauen und warten Verlauf, Prüfsummen, Sperren und Fehlerverhalten (Teilzustand) selbst; jedes Fehlerbild eines Migrationswerkzeugs ist eigener Aufwand; der Test-Runner von `blf-testing` ist dafür nicht gedacht |

Teilentscheidung 3: Für welche Artefakte gilt die Referenzbestückung?

| Option | Pro | Contra |
|---|---|---|
| **A — Nur für die Referenzanwendung; die Betriebsadapter-Artefakte legen keinen Runner fest (gewählt)** | Kein veröffentlichtes Artefakt des Frameworks trägt Flyway in seiner Lieferkette; eine Installation mit Betriebsadapter wählt ihren Runner nach derselben Regel wie jede Anwendung; die Referenzanwendung bleibt die einzige Stelle mit Pins der Werkzeugkette | Wer einen Betriebsadapter einsetzt, bestückt seine Schema-App selbst; die Schema-E2E gegen ein Betriebsadapter-Artefakt brauchen die Schema-App der Referenzanwendung |
| B — Für die Referenzanwendung und die Betriebsadapter-Artefakte | Ein Betriebsadapter ist mit Runner sofort einsetzbar | Flyway würde Abhängigkeit eines veröffentlichten, optionalen Artefakts (etwa `blf-runtime-distributed`); jede Installation mit Betriebsadapter erbte Edition, Lizenz und Lieferkette von Flyway, die der Port nach Teilentscheidung 1 gerade vermeidet |
| C — Ein eigenes Artefakt „Schema-App mit Flyway“ neben `blf-schema-app` | Bequemer Einstieg ohne eigene Bestückung | Ein weiteres veröffentlichtes Artefakt mit Pins der Werkzeugkette, Supply-Chain-Prüfung und Kompatibilitätszusage; die Wahl der Referenz würde zur Vorgabe für jede Installation, die es nutzt |

Die Artefakte von Flyway und des Treibers stammen aus Maven Central, das Image von d-migrate aus `ghcr.io`; der Hash
bzw. Digest sichert gegen einen Austausch nach dem Pinnen, nicht gegen einen kompromittierten Erstbezug
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)).

## Konsequenzen

- Positiv: Das Framework ist an kein Ausführungswerkzeug gebunden; ein anderes Werkzeug ist zulässig, wenn es die
  Eigenschaften der Entscheidung hat und die Fälle `RUNNER-01` bis `RUNNER-07` besteht, und Form der Skripte, Manifest,
  Berichtsfelder und Betriebsregel bleiben gleich.
- Positiv: Die Zusagen der Schema-App sind mit jedem Runner prüfbar: Die Fälle laufen in `make contract-test`,
  `SCHEMA-E2E-025` wiederholt den Lauf mit dem Test-Runner.
- Positiv: Die Werkzeugwahl betrifft nur die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks, auch kein
  Betriebsadapter, trägt Flyway in seiner Lieferkette. Dass die Referenzanwendung den
  Funktionsnachweis trägt, nicht im BOM steht und im Geltungsbereich der Lizenz- und Supply-Chain-Prüfung liegt, legen
  [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und
  [`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1 fest, nicht
  diese ADR.
- Negativ: Ein Port, sieben Vertragsregeln und ein Test-Runner sind zu pflegen; ein Runner kann Verhalten haben, das der
  Vertrag nicht erfasst (der Port ist der kleinste gemeinsame Nenner).
- Negativ (Referenzbestückung): Flyway Open Source Edition 13.13.0, der PostgreSQL-JDBC-Treiber, das Basis-Image und das
  Image von d-migrate stehen als Pins in der Dokumentation der Referenzanwendung; zwei Werkzeuge sind Abhängigkeiten
  der Werkzeugkette, ihre Artefakte,
  Images und das Image der Schema-App gehören in die Supply-Chain-Prüfung (ADR-0013), und eine Änderung von Version,
  SHA-256 oder Digest braucht eigene E2E-Läufe.
- Negativ (Referenzbestückung): Der Erstbezug der Artefakte ist nicht durch eine geprüfte Signatur gesichert: d-migrate
  trägt keine, und die Signaturdateien (`.asc`) von Maven Central prüft der Bezug nicht; die SHA-256 der
  Pin-Konfiguration sind aus dem Bezug berechnet und schließen nur den späteren Austausch aus (Restrisiko in SPEC-272
  Nr. 4 und SPEC-282).
- Negativ (Referenzbestückung): Flyway Open Source Edition kennt keinen `undo`-Befehl (die Dokumentation führt ihn als
  Funktion von Flyway Teams); die Rücknahme ist eine Vorwärtskorrektur, die der Port auch für andere Runner so festlegt.
- Negativ (Referenzbestückung): Was Flyway mit den Skripten tut, ist erst mit der Vertragsprüfung gegen die
  Bestückung belegt, nicht durch die Dokumentation allein; eine Probe mit Flyway 13.13.0 liegt nicht vor. `RUNNER-01`
  prüft, dass Flyway mit `placeholderReplacement = false` die Bytes unverändert anwendet, `RUNNER-04` zusammen mit
  d-migrate, das für PostgreSQL nur transaktionale Anweisungen erzeugt, dass ein fehlgeschlagenes Skript keinen
  Teilzustand hinterlässt; die Prüfung auf Lücken und Nachholen (`RUNNER-02`) liegt im Adapter, nicht in Flyway
  (Dokumentation der Referenzanwendung).
- Negativ (Referenzbestückung): Der Port verlangt mit `firstScriptWrite`, dass der Runner Anweisungen der Schema-App
  in der Transaktion des ersten Skripts nach dessen Anweisungen ausführt, gemeinsam festgeschrieben oder keines
  (`RUNNER-05`,
  [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung) Nr. 1; Anlass
  ist das Audit einer TLS-Abweichung bei der Erstinstallation,
  [ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)). Ob Flyway das kann, etwa über einen Callback in der
  Transaktion der Migration, ist nicht belegt; ebenso nicht, ob Flyway vor dem ersten Skript seine Verlaufstabelle in
  einer eigenen Transaktion anlegt. Bis der Fall `RUNNER-05` gegen die Bestückung läuft, ist nicht belegt, dass die
  Referenzbestückung den Port erfüllt.
- Negativ: Bei eigener Persistenz führt der Betreiber die Skripte mit einem Migrationswerkzeug seiner Wahl aus
  ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 8). Ein
  Werkzeug, das ein eigenes Format verlangt, nimmt das Up-Skript Datei gegen Datei als Grundlage: Für Liquibase erzeugt
  d-migrate nur den vollständigen Anfangsstand (`export liquibase`, Anwenderhandbuch von d-migrate 3.11, Z. 1256 bis
  1260 und 1272 am Tag `v1.13.0`), keinen Diff, und ein Folgestand bleibt SQL.
- Folgepflicht: Die Fälle des Runners sind Teil der Port-Contract-Fixtures (SPEC-281 Nr. 3); wer einen Runner
  austauscht, ändert die Bestückung (Dokumentation der Referenzanwendung) und besteht dieselben Fälle.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen den Runner der Bestückung und den Test-Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)); ein Runner, der einen Container oder ein weiteres Programm startet, fällt in `RUNNER-07` durch | `make contract-test` |
| Schema-E2E | `SCHEMA-E2E-025`: derselbe Release mit zwei Runnern ergibt dieselben Skripte, denselben Digest, dasselbe Versionszeichen ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Schema-Prüfung | SHA-256 jedes Artefakts des Runners und Digest jedes Images gegen die Pin-Konfiguration ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- nach der Linie 13 keine Open Source Edition von Flyway mehr unter `org.flywaydb` und Apache-2.0 erscheint, sodass die
  gepinnte Linie keine Korrekturen mehr erhält, oder ein Fall `RUNNER-01` bis `RUNNER-07` gegen die Bestückung
  fehlschlägt;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (eine Funktion von Flyway Teams, im
  Port nicht vorgesehen);
- ein Runner verlangt wird, der eine der Regeln `RUNNER-01` bis `RUNNER-07` nicht erfüllen kann, etwa ein Werkzeug, das
  nur als Kommandozeile läuft;
- der Auftraggeber verlangt, dass ein Betriebsadapter-Artefakt mit einem Runner ausgeliefert wird (Option B oder C der
  dritten Teilentscheidung);
- ein Release von Flyway, des Treibers oder von d-migrate eine Signatur oder Attestierung trägt, mit der sich der
  Erstbezug absichern lässt;
- der Fall `RUNNER-05` mit `firstScriptWrite` erstmals gegen Flyway läuft: besteht er nicht, die zweite
  Teilentscheidung erneut bewerten (ein anderer Runner der Bibliotheksform oder ein eigener Runner, Option E).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
