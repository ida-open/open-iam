# ADR-0032: Austauschbarer Runner für die Schema-Skripte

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
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
[ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md)

**Schärft:** [`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-066`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister)

## Kontext

[ADR-0028](0028-persistenzschema-und-schema-migration.md) und
[ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md) legen fest, dass die Schema-App die im Build
erzeugten Skripte selbst ausführt. Wer das Ausführungswerkzeug wählt, ist damit nicht entschieden. Das Framework ist
eine Library, die eine Anwendung einbettet; Persistenzprodukt und Werkzeuge der Migration legt das Framework nicht
fest, und die Festlegung auf ein Produkt trifft die Referenzanwendung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)), nicht den Kern.

Entscheidungsdruck: Wer ein Ausführungswerkzeug im Framework festschreibt, bindet jede Installation an dessen Edition,
Lizenz und Lieferkette und macht einen Wechsel zu einer Änderung des Frameworks. Wer nichts festlegt, kann nicht
prüfen, ob die Schema-App ihre Zusagen einhält: Skripte unverändert angewendet, Prüfsummen und Reihenfolge,
Versionszeichen erst nach erfolgreichem Lauf, fail-closed bei Abweichung. Eine Fehlentscheidung betrifft Daten und die
privilegierte Rolle der Schema-App.

## Entscheidung

Wir wählen **einen Port `SchemaMigrationRunner` mit sieben Vertragsregeln und einer Vertragsprüfung, die jeder Runner
besteht. Das Werkzeug hinter dem Port legt nur die Bestückung der Referenzanwendung fest
([ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md)); die Betriebsadapter-Artefakte und die
übrigen veröffentlichten Artefakte des Frameworks legen keinen Runner fest**; die Schema-App einer Installation mit
Betriebsadapter setzt der Entwickler/Integrator der Anwendung zusammen
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 4).

Das Framework legt die Form der Artefakte fest (Schemadatei im Format von d-migrate, Skripte im eigenen Namensschema
`V<n>__<d>.sql`, Manifest, Prüfsummen, Versionszeichen, Berichtsfelder), die Betriebsregel (Schema-App vor dem Start
der Anwendung) und den Port samt Vertragsprüfung
([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)). Es legt keine
Edition, keine Version, keine Treiberversion, kein Basis-Image und keinen Hash eines Ausführungswerkzeugs fest. Diese
Werte stehen in der Referenzbestückung ([ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md)) und
gelten nur für die Referenzanwendung. Die Vertragsprüfung läuft gegen den Runner der Bestückung und gegen einen
Test-Runner, den `blf-testing` liefert; `SCHEMA-E2E-025` zeigt, dass der Austausch Skripte, Versionszeichen und
Bericht unverändert lässt. Die Schema-E2E gegen ein Betriebsadapter-Artefakt laufen mit der Schema-App der
Referenzanwendung und deren Runner
([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)); das Artefakt selbst bringt
keinen mit.

Zwei Eigenschaften verlangt das Framework von jedem Runner, nicht nur von dem der Referenz; sie begrenzen die Wahl:


1. **Bibliothek im Prozess der Schema-App** (`RUNNER-07`,
   [`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)
   Nr. 1). Die Zusagen der Schema-App hängen an ihrem eigenen Prozess: Sie hält während des Laufs die Sperre in der
   Datenbank, übergibt dem Runner die Verbindung der Migrationsrolle, prüft vor jeder Änderung Prüfsummen und Verlauf
   und schreibt Versionszeichen und Snapshots erst nach `migrate`
   ([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 3 und
   Nr. 6). Ein eigenes Programm oder ein Container öffnete eine eigene Verbindung außerhalb dieser Sperre und dieser
   Prüfungen, und ein Container aus dem Container der Schema-App bräuchte einen Container-Daemon mit weitreichenden
   Rechten.

2. **Skripte als SQL-Dateien, unverändert angewendet** (`RUNNER-01`). Geprüft und durch SHA-256 festgelegt sind die
   Bytes, die der Skriptgenerator erzeugt
   ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)); ein Runner, der nur ein
   eigenes Changelog-Format ausführt, wendete etwas anderes an als das, was im Pull Request geprüft wurde. Das
   Namensschema ist eine Festlegung der Spezifikation, kein Format eines Werkzeugs
   ([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); der Runner erhält Nummer, Name und Inhalt
   über `ScriptSet`.

Ein anderes Werkzeug ist damit zulässig, wenn es als Bibliothek im Prozess läuft, die SQL-Dateien unverändert anwendet
und die Fälle `RUNNER-01` bis `RUNNER-07` besteht. Ein Werkzeug, das nur als Kommandozeile oder Container läuft, oder
eines, das nur Changelogs ausführt, ist für jede Installation ausgeschlossen, die die Schema-App verwendet.

## Verglichene Alternativen

Teilentscheidung 1: Wie bindet das Framework das Ausführungswerkzeug?

| Option | Pro | Contra |
|---|---|---|
| **A — Port `SchemaMigrationRunner` mit austauschbarem Runner und Vertragsprüfung (gewählt)** | Das Werkzeug ist nach der Lizenz- und Lieferkettenlage der Installation wählbar, unter den Bibliotheken, die SQL-Dateien im Prozess anwenden; ein Wechsel ändert nur die Bestückung; die Zusagen der Schema-App (unverändert, Reihenfolge, Prüfsummen, Versionszeichen erst nach Erfolg, fail-closed) sind unabhängig vom Werkzeug prüfbar; die Framework-Artefakte tragen kein Ausführungswerkzeug in ihrer Lieferkette | Ein Port mit sieben Regeln und Fällen ist zu pflegen; der Port ist der kleinste gemeinsame Nenner (eine Funktion wie `undo` oder die Zustandsprüfung eines Werkzeugs ist nicht Teil des Vertrags); Werkzeuge, die nur als Kommandozeile, Container oder mit Changelog laufen, sind ausgeschlossen; ein Wechsel des Runners bei bestehender Datenbank braucht eine Übernahme des Verlaufs außerhalb des Frameworks |
| B — Ein bestimmtes Ausführungswerkzeug (etwa Flyway) fest im Framework | Ein Werkzeug, keine Port-Pflege; verbreitet, Verlauf und Prüfsummen eingebaut | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; die Zusagen sind nur mit diesem Werkzeug prüfbar; ob eine Edition fortgeführt wird, liegt beim Hersteller |
| C — Ein Werkzeug mit eigenem Changelog-Format (etwa Liquibase) fest im Framework | Ein verbreitetes Werkzeug | Ein Changelog statt einfacher SQL-Dateien: Angewendet würde ein anderes Format als das geprüfte (die Skripte des Generators sind SQL, SPEC-295 Nr. 2); dieselbe Bindung aller Installationen wie bei B |
| D — Nur Skripte und Manifest, kein Runner im Framework; der Betreiber führt sie mit seinem Werkzeug aus, die Schema-App veröffentlicht nur | Das Framework trägt kein Ausführungswerkzeug und keinen Treiber im privilegierten Programm; maximale Freiheit des Betreibers | Die Zusagen der Schema-App (Prüfsumme vor jeder Änderung, Versionszeichen erst nach dem Lauf, idempotenter Gesamtablauf) liegen außerhalb des Programms und sind nicht prüfbar; zwischen Lauf des Werkzeugs und Veröffentlichung entsteht ein weiterer Schritt, der scheitern kann; die Reihenfolge je Release ist nicht mehr durch ein Programm gesichert |

Teilentscheidung 2: Für welche Artefakte legt das Framework einen Runner fest?

| Option | Pro | Contra |
|---|---|---|
| **A — Für kein veröffentlichtes Artefakt; nur die Bestückung der Referenzanwendung legt einen fest (gewählt)** | Kein veröffentlichtes Artefakt des Frameworks trägt ein Ausführungswerkzeug in seiner Lieferkette; eine Installation mit Betriebsadapter wählt ihren Runner nach derselben Regel wie jede Anwendung; die Referenzanwendung bleibt die einzige Stelle mit Pins der Werkzeugkette | Wer einen Betriebsadapter einsetzt, bestückt seine Schema-App selbst; die Schema-E2E gegen ein Betriebsadapter-Artefakt brauchen die Schema-App der Referenzanwendung |
| B — Für die Betriebsadapter-Artefakte | Ein Betriebsadapter ist mit Runner sofort einsetzbar | Das Werkzeug würde Abhängigkeit eines veröffentlichten, optionalen Artefakts (etwa `blf-runtime-distributed`); jede Installation mit Betriebsadapter erbte Edition, Lizenz und Lieferkette dieses Werkzeugs, die der Port nach Teilentscheidung 1 gerade vermeidet |
| C — Ein eigenes Artefakt „Schema-App mit Runner“ neben `blf-schema-app` | Bequemer Einstieg ohne eigene Bestückung | Ein weiteres veröffentlichtes Artefakt mit Pins der Werkzeugkette, Supply-Chain-Prüfung und Kompatibilitätszusage; die Wahl der Referenz würde zur Vorgabe für jede Installation, die es nutzt |

Quellen und Vertrauensgrenzen der Artefakte der Werkzeugkette stehen in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze);
die Pins der Referenzbestückung und der Erstbezug ihrer Artefakte in
[ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md).

## Konsequenzen

- Positiv: Das Framework ist an kein Ausführungswerkzeug gebunden; ein anderes Werkzeug ist zulässig, wenn es die
  Eigenschaften der Entscheidung hat und die Fälle `RUNNER-01` bis `RUNNER-07` besteht, und Form der Skripte, Manifest,
  Berichtsfelder und Betriebsregel bleiben gleich.
- Positiv: Die Zusagen der Schema-App sind mit jedem Runner prüfbar: Die Fälle laufen in `make contract-test`,
  `SCHEMA-E2E-025` wiederholt den Lauf mit dem Test-Runner.
- Positiv: Die Werkzeugwahl betrifft nur die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks, auch
  kein Betriebsadapter, trägt ein Ausführungswerkzeug in seiner Lieferkette. Dass die Referenzanwendung den
  Funktionsnachweis trägt, nicht im BOM steht und im Geltungsbereich der Lizenz- und Supply-Chain-Prüfung liegt, legen
  [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und
  [`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1 fest,
  nicht diese ADR.
- Negativ: Ein Port, sieben Vertragsregeln und ein Test-Runner sind zu pflegen; ein Runner kann Verhalten haben, das der
  Vertrag nicht erfasst (der Port ist der kleinste gemeinsame Nenner).
- Negativ: Der Port verlangt mit `firstScriptWrite`, dass der Runner Anweisungen der Schema-App in der Transaktion des
  ersten Skripts nach dessen Anweisungen ausführt, gemeinsam festgeschrieben oder keines (`RUNNER-05`,
  [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung) Nr. 1; Anlass
  ist das Audit einer TLS-Abweichung bei der Erstinstallation,
  [ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)).
- Negativ: Bei eigener Persistenz führt der Betreiber die Skripte mit einem Migrationswerkzeug seiner Wahl aus
  ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 8). Ein
  Werkzeug, das ein eigenes Format verlangt, nimmt das Up-Skript Datei gegen Datei als Grundlage; ob der Generator der
  Bestückung dieses Format erzeugt, steht in [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md).
- Folgepflicht: Die Fälle des Runners sind Teil der Port-Contract-Fixtures (SPEC-281 Nr. 3); wer einen Runner
  austauscht, ändert die Bestückung ([ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md)) und
  besteht dieselben Fälle.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen den Runner der Bestückung und den Test-Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)); ein Runner, der einen Container oder ein weiteres Programm startet, fällt in `RUNNER-07` durch | `make contract-test` |
| Schema-E2E | `SCHEMA-E2E-025`: derselbe Release mit zwei Runnern ergibt dieselben Skripte, denselben Digest, dasselbe Versionszeichen ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Schema-Prüfung | SHA-256 jedes Artefakts des Runners und Digest jedes Images gegen die Pin-Konfiguration ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Fall `RUNNER-01` bis `RUNNER-07` gegen den Runner der Bestückung fehlschlägt;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (eine Funktion mancher Werkzeuge, im
  Port nicht vorgesehen);
- ein Runner verlangt wird, der eine der Regeln `RUNNER-01` bis `RUNNER-07` nicht erfüllen kann, etwa ein Werkzeug,
  das nur als Kommandozeile läuft;
- der Auftraggeber verlangt, dass ein Betriebsadapter-Artefakt mit einem Runner ausgeliefert wird (Option B oder C der
  zweiten Teilentscheidung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
