# ADR-0028: Persistenzschema und Schema-Migration des JDBC-Adapters

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0020](0020-persistenz-und-messagingprodukt.md), [ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)

**Schärft:** [`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten),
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
gilt: Veröffentlicht wird der Stand der Typen über die Schema-App, und beim Start prüft das Framework nur. Das
Projekt läuft Docker-only, und jedes Werkzeug im Build und im Betrieb ist per Digest bzw. SHA-256 gepinnt
([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)).

Entscheidungsdruck: Ohne ein festgelegtes Verfahren entstünde in jeder Installation ein eigenes Schema, die Version von
Typen und Datenbank ließe sich nicht prüfen, und eine inkompatible Typänderung träfe die Datenbank erst im Betrieb. Eine
Fehlentscheidung betrifft Daten: Eine falsch erzeugte Migration kann Spalten entfernen oder die Datenbank in einem
Teilzustand lassen. Hinzu kommt, was ins ausgelieferte Image gehört: Ein Werkzeug, das die DDL nur erzeugt, braucht der
Betrieb nicht, und seine Abhängigkeiten (das Release von d-migrate nennt einen JDBC-Treiber unter den Oracle Free Use
Terms and Conditions) müssten mit ausgeliefert werden.

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Format von d-migrate aus den Snapshots, die Erzeugung der DDL
als versionierte Skripte durch d-migrate im Build (Container per Digest, ohne Datenbank) und die Ausführung dieser
Skripte über den austauschbaren Port `SchemaMigrationRunner` im Image der Schema-App, die selbst migriert, mit einem
Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen prüft, ohne selbst DDL auszuführen**.
Den Port und die Wahl des Werkzeugs dahinter begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Im Build erzeugt
d-migrate daraus die Skripte: den Anfangsstand als Export, jeden Folgestand als Differenz gegen die Schemadatei des
letzten veröffentlichten Stands, Datei gegen Datei ohne Datenbank. Die Skripte heißen nach der Konvention für
versionierte SQL-Migrationen (`V<n>__<d>.sql`), liegen im Repository, sind im Pull Request prüfbar und tragen ihren
SHA-256 im Manifest und im Release-Nachweis
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält einen Runner
hinter dem Port, den JDBC-Treiber, die Skripte und das Manifest, aber kein d-migrate und damit keinen Oracle-Treiber;
Artefakte und Images sind per SHA-256 bzw. Digest gepinnt
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Die Werte der Referenzbestückung (Flyway Open Source Edition, Treiber, Basis-Image und Image von d-migrate) stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) und sind eine
Konsequenz der Wahl für die Referenzanwendung, keine Entscheidung des Frameworks. Die Schema-App prüft vor jeder
Änderung die Skripte, den Verlauf des Runners und die Struktur, lässt den Runner `migrate` ausführen und schreibt danach
das Versionszeichen; der Verlauf des Runners ersetzt das Versionszeichen der Anwendung nicht, denn dieses bindet den
Digest des Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die Rolle mit DDL-Rechten gehört der
Schema-App; das Framework braucht im Betrieb keine DDL-Rechte. Destruktive Operationen sind ohne ausdrückliche Freigabe
nicht ausführbar ([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Der Port kennt keinen Befehl zum Zurücknehmen von Skripten. Die Rücknahme ist deshalb eine Vorwärtskorrektur: Ein
Release mit dem früheren Stand der Typmodule erzeugt die Differenz als neues Skript; das von d-migrate erzeugte
Rücknahme-Skript liegt als Artefakt bei, die Schema-App führt es nie aus. Die Schema-App migriert das Schema des
mitgelieferten Adapters; wie eine eigene Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest, es
verlangt nur die Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)), und die Skripte liegen
dafür als Hilfsartefakt vor.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Start des Frameworks, mit den
Akteuren und der Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, d-migrate erzeugt im Build die Skripte, ein Runner führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Erzeugungswerkzeug und keinen Oracle-Treiber, nur den JDBC-Treiber des Persistenzprodukts; der Runner ist austauschbar (ADR-0032); bei eigener Persistenz liegen die Skripte als Hilfsartefakt vor; d-migrate ist nur im Build und nicht im privilegierten Betrieb | Zwei Werkzeuge in der Kette; Abhängigkeit von d-migrate, dessen Autor nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt), mit junger Versionsgeschichte bei 1.12.0 und einem Format `schema_format: "1.0"`, das sich ändern kann; gelesen ist seine Dokumentation, nicht sein Quelltext; keine Rücknahme durch den Port; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; der Vergleich der Schema-App ist enger als der von d-migrate (Typen prüft nur der Betreiberschritt `make schema-verify`); ob `schema migrate --output` byte-gleiche Skripte liefert, ist gegen die d-migrate-Dokumentation zu prüfen |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben |
| C — Dieselbe Erzeugung, ein bestimmtes Ausführungswerkzeug (Flyway oder Liquibase) fest im Framework | Ein Werkzeug, kein Port | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; Vergleich und Begründung der Port-Lösung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) |
| D — d-migrate im Image der Schema-App ausführen (Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das Image trägt d-migrate mit seinen Abhängigkeiten, darunter einen Treiber unter Oracle-Bedingungen, dessen Weiterverbreitung zu klären wäre; zwei Artefaktformen (Native Binary nur `linux-x64` mit glibc, Fat JAR) mit eigenen E2E-Läufen; ein Werkzeug mit junger Versionsgeschichte im privilegierten Betrieb; sein Plan-Artefakt trägt dokumentiert einen SHA-256-`artifactHash`, ob eine Signatur dazukommt, ist zu prüfen |
| E — d-migrate als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Das Ausführungswerkzeug, seine Form in der Schema-App (Bibliothek im Prozess statt Container), seine Alternativen und
die Quellen und Vertrauensgrenzen der Artefakte der Referenzbestückung stehen in
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze).
Das Release `v1.12.0` von d-migrate trägt nach dem, was gelesen wurde, keine Signatur und keine Attestierung (die Suche
war nicht abschließend); die erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht von d-migrate und im Manifest und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).
- Positiv: Das Framework in der laufenden Anwendung führt nie DDL aus; es prüft nur das Versionszeichen und verweigert
  bei Abweichung den Start. Das ausgelieferte Image enthält kein d-migrate und damit keinen Oracle-Treiber; seine
  einzige Treiberabhängigkeit ist der JDBC-Treiber des Persistenzprodukts.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); ihre Artefakte, Images und das Image der
  Schema-App gehören in die Supply-Chain-Prüfung ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)), und
  eine Änderung von Version, SHA-256 oder Digest braucht eigene E2E-Läufe. Die Wahl der Referenzbestückung (Flyway Open
  Source Edition als Runner, Pins in SPEC-282) ist eine Konsequenz für die Referenzanwendung
  ([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)), keine Festlegung des Frameworks.
- Negativ: Der Erstbezug der Artefakte ist nicht durch eine geprüfte Signatur gesichert; der gepinnte Hash schließt nur
  den späteren Austausch aus (Restrisiko in
  [`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
- Negativ: Die Rücknahme ist eine Vorwärtskorrektur; eine Rücknahme mit Prüfung des Zielzustands durch das Werkzeug
  und ein signiertes Plan-Artefakt gibt es nicht. Die Strukturprüfung der Schema-App ist enger als der Vergleich von
  d-migrate und prüft keine Typen.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es. Scheitert ein Skript, bleiben früher angewendete Skripte des Laufs
  angewendet.
- Negativ: Mehrere Aussagen sind noch nicht belegt und vor `Accepted` gegen die Dokumentation zu schließen: bei
  d-migrate die Abbildung von `enum` auf PostgreSQL, Namensräume und Rollen für den Tresor, Namenslängen je Dialekt, die
  Form des Feldes `version`, die Byte-Gleichheit der Ausgabe von `schema migrate --output` und der Rücknahme-Ausgabe im
  Modus Datei gegen Datei; die offenen Aussagen zum Runner der Referenzbestückung nennt
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte byte-gleich, `schema validate` mit Exit 0, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023` und `SCHEMA-E2E-024` laufen in beiden Runtimes gegen eine echte Testdatenbank: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, destruktive Änderung, Abweichung, Prüfsummenabweichung, Versionszeichen ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Strukturprüfung der Schema-App ohne Unterschied; optional Vergleich Schemadatei gegen Datenbank mit d-migrate ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen jeden Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)) | `make contract-test` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, DDL der Betriebsrolle, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert oder eine der oben genannten
  Prüfungen ein Ergebnis `abweichend` liefert;
- ein weiterer Dialekt als PostgreSQL verlangt wird
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) oder das Werkzeug die Anforderungen an den
  Tresor (Namensraum, Rolle) nicht ausdrücken kann;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (der Port kennt sie nicht,
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md));
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
