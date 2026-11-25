# ADR-0020: Persistenzprodukt und Testinstanzen der Referenzanwendung

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-embedded-betrieb.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)

## Kontext

[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt, dass nach einer
bestätigten Mutation Objektzustand, Outbox-Ereignis und Audit-Nachweis nicht auseinanderfallen und Queue-Aufträge nach
einem Neustart erneut zustellbar sind. [ADR-0006](./0006-transaktionale-outbox.md) legt die Konsistenzgrenze an die
lokale Datenbanktransaktion und macht sie vom Produkt unabhängig, [ADR-0010](./0010-transaktionaler-embedded-betrieb.md)
bezieht im Embedded-Betrieb die Transaktionsgrenze über den Port des Transaktionsadapters und führt die Aufträge ohne
Broker. Zu entscheiden ist, mit welchen Produkten die Referenzanwendung und ihre Kompositionen laufen: Jede
Komposition der Referenzanwendung braucht eine Datenbank für Objektzustand und Outbox, eine Distributed Runtime
zusätzlich einen Broker für die Zustellung zwischen Services
([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)), und die E2E-Läufe
([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)) brauchen eine reproduzierbare
Testumgebung mit echten Produkten.
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) schließen aus, dass
der Embedded-Betrieb an einen Broker gebunden wird.

Entscheidungsdruck: Ohne ein festgelegtes Referenzprodukt bleiben Port-Contract-Fixtures, Konformitätstest und
Dual-Runtime-E2E
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen))
ohne reproduzierbaren Gegenstand; zugleich dürfen weder Kern noch IAM-Module ein Produkt kennen.

Das Framework legt für die Persistenz kein Produkt fest, es legt Ports und Verträge fest (Persistenz über `UnitOfWork`
([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox)) mit den Port-Contract-Fixtures,
Skriptgenerator und Runner der Schema-Werkzeugkette
([ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md),
[ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md))). Den Broker bindet der Adapter
`blf-messaging-kafka` des Frameworks ([ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md)); die Referenzanwendung
setzt ihn in ihren weiteren Kompositionen ein. Das Persistenzprodukt ist die Wahl der Referenzbestückung der
Referenzanwendung; der Dialekt der Persistenz ist ein Parameter der Bestückung (`PERSISTENCE_DIALECT`,
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), und die Referenz setzt `postgresql`
(`REF_PERSISTENCE_DIALECT`,
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)). Was vom Dialekt
abhängt, steht in [`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)
Nr. 7, nicht in einem Abschnitt des Frameworks.

## Entscheidung

Wir wählen **PostgreSQL als Persistenzprodukt der Referenzanwendung und je ein per Digest gepinntes Container-Image
von PostgreSQL und Kafka als Testinstanzen ihrer Kompositionen**
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 2 und 3,
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 2 und 3,
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)); das Framework
legt kein Persistenzprodukt fest, die Embedded Runtime einer Anwendung bleibt produktfrei.

1. **Persistenz.** In der Referenzbestückung steht PostgreSQL hinter dem Persistenzadapter `blf-persistence-jdbc`
   ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) und hält Objektzustand, Audit, Outbox und
   Aufträge in einer lokalen Transaktion ([ADR-0006](./0006-transaktionale-outbox.md)). Die Embedded Runtime bindet die
   Persistenz über den Port `UnitOfWork` ein ([ADR-0010](./0010-transaktionaler-embedded-betrieb.md)); ein anderes
   Produkt gilt dort, sobald es die Port-Contract-Fixtures
   ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) besteht.
2. **Messaging.** Der Broker einer weiteren Komposition der Referenzanwendung ist das Produkt des Adapters
   `blf-messaging-kafka` ([ADR-0036](./0036-kafka-als-produkt-des-broker-adapters.md)); Zustellung, Schlüssel und
   Service-Authentisierung legt die ADR des Adapters fest, nicht diese.
3. **Embedded.** Persistente lokale Queue und lokaler Worker, kein Broker
   ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
   [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten)).
4. **Testinstanzen.** Beide Produkte laufen in den Tests als Container, per Digest gepinnt
   ([`SPEC-187` Nr. 3](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
   [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3).

**Belege.** Die Aussagen über PostgreSQL, die die Referenzbestückung trägt (Katalog, Eigentum, Sperre, Rechte, Advisory
Lock, `archive_timeout`, Verhalten des JDBC-Treibers), sind am 2026-11-24 mit PostgreSQL 18.7 und der Dokumentation des
Treibers geprüft; Skripte und Ausgaben liegen unter [`belege/0020/`](belege/0020/README.md).

| Aussage | Beleg | Abruf bzw. Lauf |
|---|---|---|
| `conname` in `pg_constraint` ist nur je Tabelle eindeutig: derselbe CHECK-Name in zwei Tabellen (SPEC-256 Nr. 11 a), Dokumentation der Referenzanwendung) | P1, Abschnitt „pg_constraint“ | 2026-11-24 |
| `NOT NULL` führt PostgreSQL 18 in `pg_constraint` mit `contype = 'n'`, CHECKs mit `contype = 'c'`; `pg_get_constraintdef` liefert die Werteliste als `= ANY (ARRAY[…])` (Dokumentation der Referenzanwendung) | P1, Abschnitte „pg_constraint“ und „pg_get_constraintdef“ | 2026-11-24 |
| `ALTER TABLE` verlangt das Eigentum an der Tabelle; der Eigentümer kann sich ein entzogenes Recht wieder erteilen (Dokumentation der Referenzanwendung) | P1, Abschnitte „ALTER TABLE“ und „Der Eigentümer“ | 2026-11-24 |
| Das Anlegen eines CHECK ohne `NOT VALID` hält die Sperre `ACCESS EXCLUSIVE` und prüft jede Zeile (Dokumentation der Referenzanwendung) | P1, Abschnitt „CHECK ohne NOT VALID“ | 2026-11-24 |
| Eine Rolle mit `CONNECT`, `USAGE` und `REFERENCES` sieht Tabelle und Spalten in `information_schema` und die CHECKs in `pg_constraint`, liest keine Zeile und legt nichts an; ohne Tabellenrecht zeigt `information_schema` nichts (Dokumentation der Referenzanwendung) | P1, Abschnitte „Rolle ver“ | 2026-11-24 |
| Rechte über `PUBLIC` (`TEMPORARY` auf der Datenbank) bleiben bestehen; zwischen einer temporären und einer dauerhaften Tabelle gibt es keinen Fremdschlüssel (Dokumentation der Referenzanwendung) | P1, Abschnitte „Rechte über PUBLIC“ und „Fremdschlüssel“ | 2026-11-24 |
| Die Sperre eines Laufs der Schema-App ist ein Advisory Lock (SPEC-269 Nr. 6, Dokumentation der Referenzanwendung) | P1, Abschnitt „Advisory Lock“ | 2026-11-24 |
| `archive_timeout` ist eine Einstellung der Datenhaltung (Voreinstellung 0, nach `ALTER SYSTEM` und Neuladen `1min`, Kontext `sighup`; SPEC-282, SPEC-211) | P1, Abschnitt „archive_timeout“ | 2026-11-24 |
| `java.sql.DatabaseMetaData` hat keine Methode zu CHECK-Constraints (SPEC-282) | P2 (a) | 2026-11-24 |
| Der JDBC-Treiber `org.postgresql:postgresql` hat `sslmode` mit der Voreinstellung `prefer` (kein erzwungenes TLS) und `sslfactory` (Dokumentation der Referenzanwendung) | Dokumentation des Treibers, Seite „Initializing the Driver“, Abschnitt „Connection Parameters“; P2 (b) | 2026-11-24 |

Nicht belegt sind die Aussagen der Alternative B über MariaDB und MySQL (implizites Commit von DDL, `SKIP LOCKED`);
kein Lauf und keine Fundstelle stützt sie.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kein Produkt festlegen: Persistenz und Testinstanzen der Referenzanwendung je Lauf frei | Keine Produktbindung im Projekt; das Produkt folgt der Plattform der Anwendung | Konformitätstest und Dual-Runtime-E2E hätten keinen reproduzierbaren Gegenstand ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)); jede weitere Komposition bräuchte eigene Fixtures, und ein Paritätsnachweis ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)) wäre nicht erbringbar |
| B — MariaDB oder MySQL statt PostgreSQL | Weit verbreitet, JDBC-Treiber und Betriebswissen vorhanden; `SKIP LOCKED` für nebenläufige Auftragsvergabe steht in den aktuellen Versionen beider Produkte zur Verfügung | DDL wird implizit committet; mehrteilige Schemamigrationen ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) sind nicht als Ganzes zurückrollbar; der Unterschied zu PostgreSQL liegt in der Transaktionalität der Migration, nicht in der Auftragsvergabe |
| **C — PostgreSQL als Persistenzprodukt, PostgreSQL und Kafka als gepinnte Testinstanzen** | PostgreSQL: transaktionale DDL, `SKIP LOCKED` für Aufträge, Constraints, freie Lizenz; Kafka als Testinstanz folgt dem Adapter ([ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md)); reproduzierbare Läufe durch Digest-Pins | Betriebsaufwand beider Produkte in den Läufen; produktspezifische SQL-Mittel mindern die Portabilität, die der Persistenzadapter über Contract-Fixtures sichern muss; Dialektverhalten gehört in die Bestückung (Dokumentation der Referenzanwendung), nicht ins Framework |

## Konsequenzen

- Positiv: Konformitätstest, Port-Contract-Fixtures und Dual-Runtime-E2E laufen gegen reproduzierbare Produkte; die
  Konsistenzaussage aus [ADR-0006](./0006-transaktionale-outbox.md) bleibt vom Produkt unabhängig.
- Positiv: Der Embedded-Betrieb wird nicht berührt; die Kern-Abnahmetests brauchen keinen Broker
  ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).
- Negativ: Eine Distributed Runtime der Referenzanwendung verlangt zwei betriebene Produkte; ein Release ohne weitere
  Komposition entlastet davon
  ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3).
- Negativ: Der Persistenzadapter darf produktspezifische SQL-Mittel nur hinter dem Port nutzen; ein Wechsel des
  Produkts bleibt ein Adapterwechsel mit neuen Fixtures, bei der Schema-Werkzeugkette mit einem Generator und einem
  Runner, die ihre Vertragsfälle bestehen ([ADR-0028](0028-persistenzschema-und-schema-migration.md),
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md),
  [ADR-0035](0035-referenzbestueckung-des-runners-der-schema-skripte.md)).
- Folgepflicht: Je Produkt genau eine Hauptversion, für die der Hersteller Sicherheitskorrekturen bereitstellt, Image
  per Digest in der Harness-Konfiguration ([`SPEC-187` Nr.
  3](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)); die Lizenzen der Treiber und
  Clients werden im Lizenz-Gate geprüft ([ADR-0013](./0013-sbom-und-software-supply-chain-security.md)). Das gilt auch
  für Kafka ([ADR-0036](./0036-kafka-als-produkt-des-broker-adapters.md)) und den Temporal-Server
  ([ADR-0021](./0021-workflow-engine.md)), soweit eine weitere Komposition der Referenzanwendung sie als Testinstanz
  einsetzt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kern, IAM-Domänenmodule und Application-Schicht importieren keinen PostgreSQL-Treiber; er steht nur in `blf-persistence-jdbc` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Port-Contract-Tests | Der Persistenzadapter besteht die Fixtures einschließlich Rollback aller Teile und Idempotenz bei Wiederholung gegen PostgreSQL ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Embedded-Smoke | Der Monolith startet und erholt sich nach Crash ohne Broker ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit und Wiederanlauf erzeugen mit PostgreSQL als Testdatenbank keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Port-Contract-Fixture ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) für den
  Persistenzadapter nur mit einem produktspezifischen SQL-Mittel bestehbar ist, das sich nicht hinter dem Port kapseln
  lässt (Messgröße: ein Fixture);
- `E2E-005` bei ordnungsgemäß ausgeführtem Lauf eine verlorene oder doppelte fachliche Wirkung meldet, deren Ursache am
  Persistenzprodukt und nicht an einem Empfänger liegt;
- der Vergleichstest mit einem und zwei Workern
  ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die vereinbarten
  Zielwerte die Datenbank als Engpass ausweist;
- für die gepinnte Hauptversion eines der beiden Produkte der Testinstanzen keine Sicherheitskorrekturen mehr
  erscheinen;
- ein weiterer Dialekt der Persistenz verlangt wird (`PERSISTENCE_DIALECT`): dann braucht er einen Generator nach
  [`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) und einen Runner nach
  [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung); die Wahl der
  Produkte hier bleibt die der Referenzbestückung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
