# ADR-0038: PostgreSQL als Produkt des Persistenzadapters

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-embedded-betrieb.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-296`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-299`](../../../spec/spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)

## Kontext

[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt, dass nach einer
bestätigten Mutation Objektzustand, Outbox-Ereignis und Audit-Nachweis nicht auseinanderfallen und Queue-Aufträge nach
einem Neustart erneut zustellbar sind. [ADR-0006](./0006-transaktionale-outbox.md) legt die Konsistenzgrenze an die
lokale Datenbanktransaktion und macht sie vom Produkt unabhängig, [ADR-0010](./0010-transaktionaler-embedded-betrieb.md)
bezieht im Embedded-Betrieb die Transaktionsgrenze über den Port des Transaktionsadapters und führt die Aufträge ohne
Broker. Der Kern kennt für die Persistenz nur Ports und Verträge (Persistenz über `UnitOfWork`,
[`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), mit den Port-Contract-Fixtures,
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)). Das Framework liefert Adapter-Module, die
ein Produkt an einen Port binden ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)).
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) nennt den mitgelieferten
Persistenzadapter den für PostgreSQL und lässt weitere Datenbankprodukte weitere Adapter bedienen, die ein Anwender nach
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) selbst schreibt.

Zu entscheiden ist, welches Produkt der mitgelieferte Persistenzadapter bindet, was daraus für den Dialekt und für
weitere Datenbankprodukte folgt, und wie das gelingt, ohne dass Kern, IAM-Module oder die Embedded Runtime das Produkt
kennen. Die Schema-Werkzeugkette hängt am Produkt: Skriptgenerator und Runner sind je Datenbankprodukt zu wählen
([ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)).

Entscheidungsdruck: Ohne ein gewähltes Produkt hätte der mitgelieferte Persistenzadapter keinen Gegenstand für
Port-Contract-Fixtures, Konformitätstest und Schema-Ableitung, und die Parität nach
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)
wäre nicht erbringbar. Zugleich dürfen weder Kern noch IAM-Module ein Produkt kennen
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)).

## Entscheidung

Wir wählen **PostgreSQL als das Produkt, das der mitgelieferte Persistenzadapter `blf-persistence-postgresql` an die
Persistenz-Ports bindet, und weitere Datenbankprodukte als weitere Adapter**
([`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 2); die Ports bleiben produktfrei.

1. **Ort.** Der PostgreSQL-Treiber steht ausschließlich in `blf-persistence-postgresql`
   ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)). Kern, IAM-Domänenmodule und
   Application-Schicht importieren ihn nicht
   ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln),
   [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)). Der Adapter ist
   optional: Eine Anwendung setzt ihn ein oder einen eigenen Persistenzadapter.
2. **Ein Adapter, ein Produkt.** Das Framework liefert genau einen Persistenzadapter, den für PostgreSQL. Er hält
   Objektzustand, Audit, Outbox und Aufträge in einer lokalen Transaktion
   ([ADR-0006](./0006-transaktionale-outbox.md)) und bindet die Persistenz über den Port `UnitOfWork`
   ([ADR-0010](./0010-transaktionaler-embedded-betrieb.md)). Der Dialekt ist Eigenschaft des Adapters, kein Parameter:
   `PERSISTENCE_DIALECT` ist fest `postgresql`
   ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
   [`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung) Nr. 3).
   Produktspezifische SQL-Mittel nutzt der Adapter nur hinter dem Port.
3. **Weitere Datenbankprodukte.** Ein anderes Produkt ist ein eigener Adapter hinter denselben Ports, mit eigenen
   Fixtures, eigenem Skriptgenerator nach
   [`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) und eigenem Runner nach
   [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung); er gilt,
   sobald er die Port-Contract-Fixtures
   ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) besteht. Ein Anwender schreibt ihn
   nach [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) selbst, mit den
   öffentlichen, versionierten Ports und den Vertragsfällen des Testkits
   ([`SPEC-299`](../../../spec/spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 3); wie sein Schema entsteht und migriert, legt das Framework nicht fest
   ([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)).
4. **Embedded.** Die Embedded Runtime einer Anwendung bindet die Persistenz über den Port `UnitOfWork`, führt Aufträge
   mit persistenter lokaler Queue und lokalem Worker aus und braucht keinen Broker
   ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
   [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten)).

**Belege.** Die Aussagen über PostgreSQL, die der Adapter und die Schema-Werkzeugkette tragen (Katalog, Eigentum,
Sperre, Rechte, Advisory Lock, `archive_timeout`, Verhalten des JDBC-Treibers), sind am 2026-11-24 mit PostgreSQL 18.7
und der Dokumentation des Treibers geprüft; Skripte und Ausgaben liegen unter [`belege/0038/`](belege/0038/README.md).

| Aussage | Beleg | Abruf bzw. Lauf |
|---|---|---|
| `conname` in `pg_constraint` ist nur je Tabelle eindeutig: derselbe CHECK-Name in zwei Tabellen (SPEC-256 Nr. 11 a)) | P1, Abschnitt „pg_constraint“ | 2026-11-24 |
| `NOT NULL` führt PostgreSQL 18 in `pg_constraint` mit `contype = 'n'`, CHECKs mit `contype = 'c'`; `pg_get_constraintdef` liefert die Werteliste als `= ANY (ARRAY[…])` | P1, Abschnitte „pg_constraint“ und „pg_get_constraintdef“ | 2026-11-24 |
| `ALTER TABLE` verlangt das Eigentum an der Tabelle; der Eigentümer kann sich ein entzogenes Recht wieder erteilen | P1, Abschnitte „ALTER TABLE“ und „Der Eigentümer“ | 2026-11-24 |
| Das Anlegen eines CHECK ohne `NOT VALID` hält die Sperre `ACCESS EXCLUSIVE` und prüft jede Zeile | P1, Abschnitt „CHECK ohne NOT VALID“ | 2026-11-24 |
| Eine Rolle mit `CONNECT`, `USAGE` und `REFERENCES` sieht Tabelle und Spalten in `information_schema` und die CHECKs in `pg_constraint`, liest keine Zeile und legt nichts an; ohne Tabellenrecht zeigt `information_schema` nichts | P1, Abschnitte „Rolle ver“ | 2026-11-24 |
| Rechte über `PUBLIC` (`TEMPORARY` auf der Datenbank) bleiben bestehen; zwischen einer temporären und einer dauerhaften Tabelle gibt es keinen Fremdschlüssel | P1, Abschnitte „Rechte über PUBLIC“ und „Fremdschlüssel“ | 2026-11-24 |
| Die Sperre eines Laufs der Schema-App ist ein Advisory Lock (SPEC-269 Nr. 6) | P1, Abschnitt „Advisory Lock“ | 2026-11-24 |
| `archive_timeout` ist eine Einstellung der Datenhaltung (Voreinstellung 0, nach `ALTER SYSTEM` und Neuladen `1min`, Kontext `sighup`; SPEC-211) | P1, Abschnitt „archive_timeout“ | 2026-11-24 |
| `java.sql.DatabaseMetaData` hat keine Methode zu CHECK-Constraints | P2 (a) | 2026-11-24 |
| Der JDBC-Treiber `org.postgresql:postgresql` hat `sslmode` mit der Voreinstellung `prefer` (kein erzwungenes TLS) und `sslfactory` | Dokumentation des Treibers, Seite „Initializing the Driver“, Abschnitt „Connection Parameters“; P2 (b) | 2026-11-24 |

Nicht belegt sind die Aussagen der Alternative B über MariaDB und MySQL (implizites Commit von DDL, `SKIP LOCKED`);
kein Lauf und keine Fundstelle stützt sie.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur die Ports, kein Persistenzadapter im Framework | Keine Produktbindung und keine Treiberabhängigkeit im Projekt; jede Anwendung wählt ihr Produkt | [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt einen mitgelieferten Persistenzadapter mit abgeleitetem Schema; Konformitätstest und Dual-Runtime-E2E hätten keinen gemeinsam geprüften Gegenstand, und jede Anwendung baute Transaktionsgrenze, Outbox und Schemaprüfung neu ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)) |
| B — MariaDB oder MySQL statt PostgreSQL | Weit verbreitet, JDBC-Treiber und Betriebswissen vorhanden; `SKIP LOCKED` für nebenläufige Auftragsvergabe steht in den aktuellen Versionen beider Produkte zur Verfügung | DDL wird implizit committet; mehrteilige Schemamigrationen ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) sind nicht als Ganzes zurückrollbar; der Unterschied zu PostgreSQL liegt in der Transaktionalität der Migration, nicht in der Auftragsvergabe |
| C — Ein generischer JDBC-Adapter, das Produkt als Parameter (Dialekt als Konfigurationswert) | Ein Modul bedient mehrere Produkte; die Anwendung wählt per Konfiguration | Jedes Produkt hat eigene DDL, Kataloge, Sperren und Fehlerbilder; der Adapter trüge Zweige je Produkt, und ein Produkt ohne eigene Fixtures und eigenen Generator gälte als unterstützt, ohne dass das Framework es prüft; alle Treiber stünden in einem Modul ([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)) |
| **D — PostgreSQL im optionalen Adapter `blf-persistence-postgresql`, weitere Produkte als weitere Adapter** | PostgreSQL: transaktionale DDL, `SKIP LOCKED` für Aufträge, Constraints, freie Lizenz; ein Adapter, ein Produkt, ein Treiber, geprüft mit den Fixtures; ein weiteres Produkt ist ein Adapter, den der Anwender mit dem Testkit selbst schreibt und nachweist | Das Framework trägt eine Treiberabhängigkeit in einem optionalen Modul; produktspezifische SQL-Mittel mindern die Portabilität, die der Adapter über Contract-Fixtures sichern muss; wer ein anderes Produkt braucht, schreibt Adapter, Generator und Runner selbst |

## Konsequenzen

- Positiv: Konformitätstest, Port-Contract-Fixtures und Dual-Runtime-E2E laufen gegen einen gemeinsamen Adapter und ein
  reproduzierbares Produkt; die Konsistenzaussage aus [ADR-0006](./0006-transaktionale-outbox.md) bleibt vom Produkt
  unabhängig.
- Positiv: Der Embedded-Betrieb wird nicht berührt; die Kern-Abnahmetests brauchen keinen Broker
  ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).
- Positiv: Ein Anwender mit einem anderen Datenbankprodukt ist nicht blockiert: Er schreibt den Adapter nach
  [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und weist ihn mit den
  Vertragsfällen des Testkits nach.
- Negativ: Ein anderes Produkt ist ein Adapterwechsel mit neuen Fixtures, bei der Schema-Werkzeugkette mit einem
  Generator und einem Runner, die ihre Vertragsfälle bestehen
  ([ADR-0028](0028-persistenzschema-und-schema-migration.md),
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)); das Framework liefert dafür keinen zweiten Adapter.
- Folgepflicht: Genau eine Hauptversion von PostgreSQL und des Treibers, für die der Hersteller Sicherheitskorrekturen
  bereitstellt; die Lizenz des Treibers wird im Lizenz-Gate geprüft
  ([ADR-0013](./0013-sbom-und-software-supply-chain-security.md)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kern, IAM-Domänenmodule und Application-Schicht importieren keinen PostgreSQL-Treiber; er steht nur in `blf-persistence-postgresql` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Port-Contract-Tests | Der Persistenzadapter besteht die Fixtures einschließlich Rollback aller Teile und Idempotenz bei Wiederholung gegen PostgreSQL ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) | `make contract-test` |
| E2E | `E2E-005`: Crash nach Commit und Wiederanlauf erzeugen mit PostgreSQL keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded` |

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
- für die Hauptversion von PostgreSQL oder des Treibers keine Sicherheitskorrekturen mehr erscheinen;
- ein weiterer Persistenzadapter für ein anderes Datenbankprodukt in das Framework aufgenommen werden soll: dann braucht
  er eigene Fixtures, einen Generator nach
  [`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators), einen Runner nach
  [`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung) und eine eigene
  ADR; ein vom Anwender geschriebener Adapter braucht sie nicht.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
