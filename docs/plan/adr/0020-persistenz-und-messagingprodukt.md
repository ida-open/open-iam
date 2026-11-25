# ADR-0020: Persistenz- und Messagingprodukt

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-embedded-betrieb.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--bestückung-der-betriebsadapter-artefakte),
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung)

## Kontext

[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt, dass nach einer
bestätigten Mutation Objektzustand, Outbox-Ereignis und Audit-Nachweis nicht auseinanderfallen und Queue-Aufträge nach
einem Neustart erneut zustellbar sind. [ADR-0006](./0006-transaktionale-outbox.md) legt die Konsistenzgrenze an die
lokale Datenbanktransaktion und macht sie vom Produkt unabhängig, [ADR-0010](./0010-transaktionaler-embedded-betrieb.md)
bezieht im Embedded-Betrieb die Transaktionsgrenze über den Port des Transaktionsadapters und führt die Aufträge ohne
Broker. Zu entscheiden ist, mit welchen Produkten die Referenzanwendung und die Betriebsadapter laufen: Die Distributed
Runtime braucht eine Datenbank für Objektzustand und Outbox und einen Broker für die Zustellung zwischen Services
([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)), und die E2E-Läufe
([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)) brauchen eine reproduzierbare
Testumgebung mit echten Produkten.
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) schließen aus, dass
der Embedded-Betrieb an einen Broker gebunden wird.

Entscheidungsdruck: Ohne ein festgelegtes Referenzprodukt bleiben Port-Contract-Fixtures, Konformitätstest und
Dual-Runtime-E2E
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter))
ohne reproduzierbaren Gegenstand; zugleich dürfen weder Kern noch IAM-Module ein Produkt kennen.

Das Framework legt kein Produkt fest, es legt Ports und Verträge fest (Persistenz über `UnitOfWork`
([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox)) mit den Port-Contract-Fixtures,
Messaging über den Port von [`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge), Skriptgenerator, Runner
und Strukturleser der Schema-Werkzeugkette ([ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md))). Die Produkte sind die Wahl der Referenzbestückung der
Referenzanwendung und der Betriebsadapter; der Dialekt der Persistenz ist ein Parameter der Bestückung
(`PERSISTENCE_DIALECT`, [`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), und die Referenz setzt
`postgresql` (`REF_PERSISTENCE_DIALECT`,
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)). Was vom Dialekt
abhängt, steht in [`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)
Nr. 7, nicht in einem Abschnitt des Frameworks.

## Entscheidung

Wir wählen **PostgreSQL als Persistenzprodukt und Apache Kafka als Messagingprodukt in der Referenzbestückung der
Referenzanwendung und der Betriebsadapter**
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 2,
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--bestückung-der-betriebsadapter-artefakte) Nr. 3,
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)); das Framework
legt kein Produkt fest, die Embedded Runtime bleibt unverändert produktfrei.

1. **Persistenz.** In der Referenzbestückung steht PostgreSQL hinter dem Persistenzadapter `blf-persistence-jdbc`
   ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) und hält Objektzustand, Audit, Outbox und
   Aufträge in einer lokalen Transaktion ([ADR-0006](./0006-transaktionale-outbox.md)). Die Embedded Runtime bindet die
   Persistenz über den Port `UnitOfWork` ein ([ADR-0010](./0010-transaktionaler-embedded-betrieb.md)); ein anderes
   Produkt gilt dort, sobald es die Port-Contract-Fixtures
   ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) besteht.
2. **Messaging.** In der Referenzbestückung trägt Kafka den Outbox-Relay und die Ereigniszustellung der Distributed
   Runtime (`blf-messaging-kafka`, [`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge),
   [`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)). Der Relay liest die
   Outbox nach dem Commit und veröffentlicht mindestens einmal; die Empfänger sind idempotent. Nachrichtenschlüssel
   und Reihenfolgezusage legt [`SPEC-298` Nr.
   3](../../../spec/spezifikation.md#spec-298--bestückung-der-betriebsadapter-artefakte) fest. Die
   Service-Authentisierung am Broker erfolgt per mTLS oder gleichwertig mit ACLs
   ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister), `THR-008`).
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
| `java.sql.DatabaseMetaData` hat keine Methode zu CHECK-Constraints (SPEC-282, SPEC-297) | P2 (a) | 2026-11-24 |
| Der JDBC-Treiber `org.postgresql:postgresql` hat `sslmode` mit der Voreinstellung `prefer` (kein erzwungenes TLS) und `sslfactory` (Dokumentation der Referenzanwendung) | Dokumentation des Treibers, Seite „Initializing the Driver“, Abschnitt „Connection Parameters“; P2 (b) | 2026-11-24 |

Nicht belegt sind die Aussagen der Alternativen B und D über MariaDB, MySQL, RabbitMQ und NATS (implizites Commit von
DDL, `SKIP LOCKED`, Streams); kein Lauf und keine Fundstelle stützt sie.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kein Produkt festlegen: Persistenz und Messaging je Anwendung | Keine Produktbindung im Projekt; das Produkt folgt der Plattform der Anwendung | Konformitätstest und Dual-Runtime-E2E hätten keinen reproduzierbaren Gegenstand ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)); jede Distributed-Komposition bräuchte eigene Fixtures, und ein Paritätsnachweis ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter)) wäre nicht erbringbar |
| B — MariaDB oder MySQL statt PostgreSQL | Weit verbreitet, JDBC-Treiber und Betriebswissen vorhanden; `SKIP LOCKED` für nebenläufige Auftragsvergabe steht in den aktuellen Versionen beider Produkte zur Verfügung | DDL wird implizit committet; mehrteilige Schemamigrationen ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) sind nicht als Ganzes zurückrollbar; der Unterschied zu PostgreSQL liegt in der Transaktionalität der Migration, nicht in der Auftragsvergabe |
| C — Broker-freier Relay auch in der Distributed Runtime: Services lesen die Outbox des Object-Service als Datenbank-Queue | Kein zusätzlicher Broker, dieselbe Mechanik wie Embedded | Koppelt Services über die Datenbank des Object-Service und verletzt den alleinigen Writer ([`SPEC-034`](../../../spec/spezifikation.md#spec-034--distributed-driving-port)); Skalierung und Replay des Lesens ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) hingen an einer Tabelle |
| D — RabbitMQ (Streams) oder NATS JetStream statt Kafka | Persistente, wiederabspielbare Logs sind vorhanden (RabbitMQ Streams und Super Streams, JetStream); einfacheres Betriebsmodell für reine Arbeitswarteschlangen und geringerer Ressourcenbedarf | Kein Funktionsmangel, sondern eine Präferenz: Partitionierte Topics mit Consumer-Groups sind das etablierte Modell für horizontal skalierende Worker und den Vergleichstest mit einem und zwei Workern ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)), und Clients und Testwerkzeuge sind für Kafka breiter vorhanden; ein Wechsel bleibt ein Adapterwechsel hinter dem Messaging-Port |
| **E — PostgreSQL und Kafka als Produkte der Referenzbestückung** | PostgreSQL: transaktionale DDL, `SKIP LOCKED` für Aufträge, Constraints, freie Lizenz; Kafka: dauerhaftes, partitioniertes Log mit Consumer-Groups für horizontale Worker und Replay, mTLS und ACLs | Betriebsaufwand beider Produkte (Kafka-Cluster, Datenbank-Betrieb); Zustellung mindestens einmal verlangt idempotente Empfänger; produktspezifische SQL-Mittel mindern die Portabilität, die der Persistenzadapter über Contract-Fixtures sichern muss; Dialektverhalten gehört in die Bestückung (Dokumentation der Referenzanwendung), nicht ins Framework |

## Konsequenzen

- Positiv: Konformitätstest, Port-Contract-Fixtures und Dual-Runtime-E2E laufen gegen reproduzierbare Produkte; die
  Konsistenzaussage aus [ADR-0006](./0006-transaktionale-outbox.md) bleibt vom Produkt unabhängig.
- Positiv: Der Embedded-Betrieb wird nicht berührt; die Kern-Abnahmetests brauchen weder Kafka noch einen Broker
  ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).
- Negativ: Die Distributed Runtime verlangt zwei betriebene Produkte; ein Release ohne Betriebsadapter-Artefakt
  entlastet davon ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3).
- Negativ: Der Persistenzadapter darf produktspezifische SQL-Mittel nur hinter dem Port nutzen; ein Wechsel des
  Produkts bleibt ein Adapterwechsel mit neuen Fixtures, bei der Schema-Werkzeugkette mit einem Strukturleser, der
  `STRUCT-01` bis `STRUCT-06` besteht ([ADR-0028](0028-persistenzschema-und-schema-migration.md), sechste
  Teilentscheidung).
- Folgepflicht: Je Produkt genau eine Hauptversion, für die der Hersteller Sicherheitskorrekturen bereitstellt, Image
  per Digest in der Harness-Konfiguration
  ([`SPEC-187` Nr. 3](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung));
  die Lizenzen der Treiber und Clients werden im Lizenz-Gate geprüft
  ([ADR-0013](./0013-sbom-und-software-supply-chain-security.md)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kern, IAM-Domänenmodule und Application-Schicht importieren weder einen PostgreSQL-Treiber noch Kafka-Clients; sie stehen nur in `blf-persistence-jdbc` bzw. `blf-messaging-kafka` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Port-Contract-Tests | Der Persistenzadapter besteht die Fixtures einschließlich Rollback aller Teile und Idempotenz bei Wiederholung gegen PostgreSQL ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Port-Contract-Tests | Der Strukturleser des Dialekts besteht `STRUCT-01` bis `STRUCT-06` gegen die Testdatenbank ([`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung) Nr. 3) | `make contract-test` |
| Embedded-Smoke | Der Monolith startet und erholt sich nach Crash ohne Kafka ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen über Kafka keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Port-Contract-Fixture ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) für den
  Persistenzadapter nur mit einem produktspezifischen SQL-Mittel bestehbar ist, das sich nicht hinter dem Port kapseln
  lässt (Messgröße: ein Fixture);
- `E2E-005` bei ordnungsgemäß ausgeführtem Lauf eine verlorene oder doppelte fachliche Wirkung meldet, deren Ursache in
  der Zustellung über Kafka und nicht in einem Empfänger liegt;
- der Vergleichstest mit einem und zwei Workern
  ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die vereinbarten
  Zielwerte den Outbox-Relay oder die Partitionierung als Engpass ausweist;
- für die gepinnte Hauptversion eines der beiden Produkte keine Sicherheitskorrekturen mehr erscheinen;
- ein weiterer Dialekt der Persistenz verlangt wird (`PERSISTENCE_DIALECT`): dann braucht er einen Strukturleser nach
  [`SPEC-297`](../../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung) und einen
  Generator nach [`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators); die Wahl der
  Produkte hier bleibt die der Referenzbestückung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
