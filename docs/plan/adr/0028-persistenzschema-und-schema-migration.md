# ADR-0028: Persistenzschema und Schema-Migration des JDBC-Adapters

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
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
Lauf der Schema-App nicht, und jede Form des Releases von d-migrate enthält den Oracle-JDBC-Treiber `ojdbc11` unter
den Oracle Free Use Terms and Conditions, die nicht in der Lizenzpolicy stehen
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 5); als
Bestandteil eines ausgelieferten Images unterläge er ihr
([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Format von d-migrate aus den Snapshots, die Erzeugung der DDL
als versionierte Skripte durch d-migrate im Build (Container per Digest, ohne Datenbank) und die Ausführung dieser
Skripte über den austauschbaren Port `SchemaMigrationRunner` im Image der Schema-App, die selbst migriert, mit einem
Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen prüft, ohne selbst DDL auszuführen**.
Den Port und die Wahl des Werkzeugs dahinter begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Einen
Aufzählungstyp bildet sie als `text` ohne CHECK ab, und die Werteliste prüft die UnitOfWork: Im Vergleich Datei gegen
Datei kennt d-migrate den Katalognamen eines bestehenden CHECK nicht, und ein geänderter Wertevorrat ließe den alten
stehen ([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)). Im Build erzeugt d-migrate
die Skripte: den Anfangsstand als vollständiges DDL der Schemadatei mit `schema generate`, jeden Folgestand mit
`schema migrate` als Differenz gegen die Schemadatei des letzten veröffentlichten Stands, Datei gegen Datei ohne
Datenbank, beide mit `--deterministic`. Name und Ablage der Skripte (`V<n>__<d>.sql`) sind eine eigene Festlegung der
Spezifikation, die `make schema-scripts` über die Ausgabepfade setzt; ein Runner erhält Nummer, Name und Inhalt über
den Port. Die Skripte liegen im Repository, sind im Pull Request prüfbar und tragen ihren SHA-256 im Manifest und im
Release-Nachweis ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält einen Runner
hinter dem Port, den JDBC-Treiber, die Skripte und das Manifest, aber kein d-migrate und damit keinen Oracle-Treiber;
Artefakte und Images sind per SHA-256 bzw. Digest gepinnt
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Die Werte der Referenzbestückung stehen in
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette); ihre Wahl und ihre
Folgen begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md). Die Schema-App prüft vor jeder Änderung
die Skripte, den Verlauf des Runners und die Struktur, lässt den Runner `migrate` ausführen und schreibt danach das
Versionszeichen; der Verlauf des Runners ersetzt das Versionszeichen der Anwendung nicht, denn dieses bindet den Digest
des Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die Rolle mit DDL-Rechten gehört der Schema-App; das
Framework braucht im Betrieb keine DDL-Rechte. Destruktive Operationen sind ohne ausdrückliche Freigabe nicht
ausführbar ([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Der Port kennt keinen Befehl zum Zurücknehmen von Skripten. Eine Rücknahme ist deshalb eine Vorwärtskorrektur: Ein
Release mit dem früheren Stand der Typmodule erzeugt die Differenz als neues Skript, wenn die Rücknahme zugelassen ist
([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)); das von d-migrate erzeugte Rücknahme-Skript liegt
als Artefakt bei, die Schema-App führt es nie aus. Die Schema-App migriert das Schema des mitgelieferten Adapters; wie
eine eigene Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest, es verlangt nur die
Port-Verträge ([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)), und die
Skripte liegen dafür als Hilfsartefakt vor.

**Zweiter Einsatzort von d-migrate.** Außerhalb der fünf Stufen kann der Betreiber die Datenbank mit
`make schema-verify` gegen die Schemadatei vergleichen (`schema compare`); der Vergleich prüft auch die Typen und ist
damit genauer als die Strukturprüfung der Schema-App
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2). Der Schritt ist
optional, gehört nicht zum Lauf der Schema-App und hat eine eigene Vertrauensgrenze: Er ruft dasselbe per Digest
gepinnte Image in einem eigenen Container auf, nur lesend, mit einer lesenden Rolle des Betreibers, deren Zugangsdaten
über `credentialRef` und nie im Klartext kommen. Damit hat d-migrate dort, anders als im Build, eine Verbindung zur
Datenbank der Installation.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Start des Frameworks, mit den
Akteuren und der Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, d-migrate erzeugt im Build die Skripte, ein Runner führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Erzeugungswerkzeug und keinen Oracle-Treiber, nur den JDBC-Treiber des Persistenzprodukts; der Runner ist austauschbar (ADR-0032); bei eigener Persistenz liegen die Skripte als Hilfsartefakt vor; im Lauf der Schema-App hat d-migrate keine Verbindung zur Datenbank | Zwei Werkzeuge in der Kette; Abhängigkeit von d-migrate, dessen Autor nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt), mit junger Versionsgeschichte (erstes Release 0.1.0 am 2026-04-05, 1.12.0 am 2026-10-27, laut CHANGELOG des Tags) und einem Format `schema_format: "1.0"` (AH Anhang F.1), das sich ändern kann; keine Rücknahme durch den Port; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; die Strukturprüfung der Schema-App ist enger als der Vergleich von d-migrate (Typen prüft nur der Betreiberschritt `make schema-verify`, der d-migrate mit einer Verbindung zur Datenbank aufruft); die Byte-Gleichheit der Skripte stützt sich auf `--deterministic` (Laufzeit-Zeitstempel entfallen, AH 3.2) und wird in jedem Lauf geprüft, nicht vom Werkzeug zugesagt |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben |
| C — Dieselbe Erzeugung, ein bestimmtes Ausführungswerkzeug (Flyway oder Liquibase) fest im Framework | Ein Werkzeug, kein Port | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; Vergleich und Begründung der Port-Lösung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) |
| D — d-migrate im Image der Schema-App ausführen (Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das Image trägt d-migrate mit seinen Abhängigkeiten, darunter `ojdbc11` unter den Oracle Free Use Terms, die nicht in der Lizenzpolicy stehen und als Bestandteil eines ausgelieferten Images unter sie fielen (SPEC-196); zwei Artefaktformen (Native Binary für Linux nur `linux-x64`, gegen glibc gelinkt, laut README des Tags; Fat JAR) mit eigenen E2E-Läufen; ein Werkzeug mit junger Versionsgeschichte und ohne Signatur des Releases (SPEC-282 Nr. 4) im privilegierten Betrieb |
| E — d-migrate als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Das Ausführungswerkzeug, seine Form in der Schema-App (Bibliothek im Prozess statt Container), seine Alternativen und
die Quellen und Vertrauensgrenzen der Artefakte der Referenzbestückung stehen in
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze).
Das Release `v1.12.0` von d-migrate trägt keine Signatur und keine Attestierung
([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 4); die
erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht von d-migrate und im Manifest und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).
- Positiv: Das Framework in der laufenden Anwendung führt nie DDL aus; es prüft nur das Versionszeichen und verweigert
  bei Abweichung den Start. Das ausgelieferte Image enthält kein d-migrate und damit keinen Oracle-Treiber; seine
  einzige Treiberabhängigkeit ist der JDBC-Treiber des Persistenzprodukts.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); Pins, Supply-Chain-Prüfung und der ungesicherte
  Erstbezug der Referenzbestückung sind Folgen der Wahl in
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und stehen dort.
- Negativ: Der Betreiberschritt `make schema-verify` gibt einem Werkzeug ohne Signatur des Releases eine Verbindung zur
  Datenbank der Installation. Ein beim Erstbezug kompromittiertes Image liest dort mit den Rechten der lesenden Rolle,
  die der Betreiber vergibt; der Vergleich braucht nur die Struktur der Tabellen. Das Restrisiko steht in `THR-031`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); wer es nicht tragen will, lässt den
  optionalen Schritt aus, und die Strukturprüfung der Schema-App bleibt.
- Negativ: Die Rücknahme ist eine Vorwärtskorrektur; eine Rücknahme mit Prüfung des Zielzustands durch das Werkzeug
  und ein signiertes Plan-Artefakt gibt es nicht. Die Strukturprüfung der Schema-App ist enger als der Vergleich von
  d-migrate und prüft keine Typen.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es. Scheitert ein Skript, bleiben früher angewendete Skripte des Laufs
  angewendet; das fehlgeschlagene hinterlässt keinen Teilzustand, weil d-migrate für PostgreSQL ohne
  `--pg-concurrent-indexes` nur Anweisungen erzeugt, die in einer Transaktion laufen
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4).
- Negativ: d-migrate prüft keine Namenslänge und drückt im neutralen Format weder Namensräume noch Rollen aus. Die
  Längen hält die eigene Festlegung
  ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), Namensraum und Rolle des Tresors legt der
  Betreiber an ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr.
  7).
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte zweimal erzeugt byte-gleich, `schema validate` mit Exit 0, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023`, `SCHEMA-E2E-024` und `SCHEMA-E2E-026` laufen in beiden Runtimes gegen eine echte Testdatenbank: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, destruktive Änderung, Abweichung, Prüfsummenabweichung, Versionszeichen, Plan ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Strukturprüfung der Schema-App ohne Unterschied; optional Vergleich Schemadatei gegen Datenbank mit d-migrate ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen jeden Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)) | `make contract-test` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, DDL der Betriebsrolle, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert, `--deterministic` keine
  byte-gleiche Ausgabe mehr liefert (`make schema-check` schlägt bei zweimaliger Erzeugung fehl) oder für PostgreSQL
  eine Anweisung außerhalb einer Transaktion erzeugt, ohne dass `--pg-concurrent-indexes` gesetzt ist;
- ein weiterer Dialekt als PostgreSQL verlangt wird
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) oder ein Aufzählungstyp mit CHECK in der
  Datenbank verlangt wird;
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (der Port kennt sie nicht,
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md));
- ein Release von d-migrate eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt, oder der
  Betreiberschritt `make schema-verify` mit einer Rolle verlangt wird, die Objektdaten oder Tresor lesen darf.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
