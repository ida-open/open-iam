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
[ADR-0020](0020-persistenz-und-messagingprodukt.md), [ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)

**Schärft:** [`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-259`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-261`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-265`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-274`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-275`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)

## Kontext

[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt, dass das physische Schema
des Persistenzadapters aus den registrierten Typen abgeleitet und über ein versioniertes, wiederholbares
Migrationsverfahren eingespielt wird; beim Start prüft der Adapter die Version und startet bei Abweichung nicht. Das
Schema folgt den Typen des Hosts ([ADR-0002](0002-code-first-objektmodell.md)): Eine Änderung eines Typs ändert die
Tabellen, Spalten, Indizes und Eindeutigkeiten. Hosts mit eigener Persistenz erfüllen dieselben Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) und erhalten das ableitbare
Schema als Artefakt. Das Projekt läuft Docker-only, und jedes Werkzeug im Build und im Betrieb ist per Digest bzw.
SHA-256 gepinnt ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)).

Entscheidungsdruck: Ohne ein festgelegtes Verfahren entstünde bei jedem Host ein eigenes Schema, die Version von Typen
und Datenbank ließe sich nicht prüfen, und eine inkompatible Typänderung träfe die Datenbank erst im Betrieb. Eine
Fehlentscheidung betrifft Daten: Eine falsch erzeugte Migration kann Spalten entfernen oder die Datenbank in einem
Teilzustand lassen. Hinzu kommt, was ins ausgelieferte Image gehört: Ein Werkzeug, das die DDL nur erzeugt, braucht der
Betrieb nicht, und seine Abhängigkeiten (das Release von d-migrate nennt einen JDBC-Treiber unter den Oracle Free Use
Terms and Conditions) müssten mit ausgeliefert werden.

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Format von d-migrate aus den Snapshots, die Erzeugung der DDL
als versionierte Flyway-Skripte durch d-migrate im Build (Container per Digest, ohne Datenbank) und die Ausführung
dieser Skripte durch Flyway (Open Source Edition) im Image der Schema-App, die selbst migriert, mit einem
Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen prüft, ohne selbst DDL auszuführen**.

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Im Build erzeugt
d-migrate in der Version 1.12.0 daraus die Skripte: den Anfangsstand als Flyway-Export, jeden Folgestand als Differenz
gegen die Schemadatei des letzten veröffentlichten Stands, Datei gegen Datei ohne Datenbank. Die Skripte heißen nach
der Flyway-Konvention (`V<n>__<d>.sql`), liegen im Repository, sind im Pull Request prüfbar und tragen ihren SHA-256 im
Manifest und im Release-Nachweis
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält Flyway 13.13.0
(Open Source Edition), den PostgreSQL-JDBC-Treiber, die Skripte und das Manifest, aber kein d-migrate und damit keinen
Oracle-Treiber; Artefakte und Basis-Image sind per SHA-256 bzw. Digest gepinnt
([`SPEC-274`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-275`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), das Image von d-migrate per Digest
([`SPEC-261`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Die Schema-App prüft vor jeder Änderung die
Skripte, den Verlauf von Flyway und die Struktur, führt Flyway `migrate` aus und schreibt danach das Versionszeichen;
der Verlauf von Flyway ersetzt das Versionszeichen der Anwendung nicht, denn dieses bindet den Digest des
Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die Rolle mit DDL-Rechten gehört der Schema-App, der
Betrieb der Anwendung hat keine DDL-Rechte. Destruktive Operationen sind ohne ausdrückliche Freigabe nicht ausführbar
([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Flyway Open Source Edition kennt keinen `undo`-Befehl (die Flyway-Dokumentation führt ihn als Funktion von Flyway
Teams). Die Rücknahme ist deshalb eine Vorwärtskorrektur: Ein Release mit dem früheren Stand der Typmodule erzeugt die
Differenz als neues Skript; das von d-migrate erzeugte Rücknahme-Skript liegt als Artefakt bei, die Schema-App führt es
nie aus. Ein Host mit eigener Persistenz übernimmt dieselben Skripte als Artefakt und führt sie mit seinem Werkzeug aus.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Host, mit den Akteuren und der
Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, d-migrate erzeugt im Build die Skripte, Flyway führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Migrationswerkzeug und keinen Oracle-Treiber, nur den PostgreSQL-Treiber; Flyway ist verbreitet, Verlauf und Prüfsummen sind eingebaut; Hosts mit eigener Persistenz übernehmen die Skripte; d-migrate ist nur im Build und nicht im privilegierten Betrieb | Zwei Werkzeuge in der Kette; Abhängigkeit von d-migrate, dessen Autor nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt), mit junger Versionsgeschichte bei 1.12.0 und einem Format `schema_format: "1.0"`, das sich ändern kann; gelesen ist seine Dokumentation, nicht sein Quelltext; kein Undo in der Open Source Edition von Flyway; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; der Vergleich der Schema-App ist enger als der von d-migrate (Typen prüft nur der Betreiberschritt `make schema-verify`); ob `schema migrate --output` byte-gleiche Skripte liefert, ist gegen die d-migrate-Dokumentation zu prüfen |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen des Hosts: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben (Flyway Undo ist in der Open Source Edition nicht enthalten) |
| C — Dieselbe Erzeugung, Ausführung durch Liquibase statt Flyway | Rücknahme-Blöcke je Changeset möglich; d-migrate exportiert Liquibase | Ein Changelog statt einfacher SQL-Dateien; für die Rücknahme gilt dieselbe Einschränkung der Vorwärtskorrektur, solange Funktionen der kostenpflichtigen Stufe nicht belegt sind (gegen die Liquibase-Dokumentation zu prüfen); eine zweite Werkzeugfamilie ohne Gewinn für die Schema-App |
| D — d-migrate im Image der Schema-App ausführen (Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das Image trägt d-migrate mit seinen Abhängigkeiten, darunter einen Treiber unter Oracle-Bedingungen, dessen Weiterverbreitung zu klären wäre; zwei Artefaktformen (Native Binary nur `linux-x64` mit glibc, Fat JAR) mit eigenen E2E-Läufen; ein Werkzeug mit junger Versionsgeschichte im privilegierten Betrieb; sein Plan-Artefakt trägt dokumentiert einen SHA-256-`artifactHash`, ob eine Signatur dazukommt, ist zu prüfen |
| E — d-migrate als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Form von Flyway in der Schema-App:

| Option | Pro | Contra |
|---|---|---|
| **A — Bibliothek im Prozess der Schema-App (gewählt)** | Ein Prozess und ein Image; keine zweite Vertrauensgrenze; die Schema-App steuert Reihenfolge, Zielstand je Phase und Prüfungen selbst und schreibt Versionszeichen und Snapshots in derselben Abfolge; die dokumentierte Java-API (`Flyway.configure()`) ist für den Start aus einer Anwendung vorgesehen | Flyway und seine Abhängigkeiten liegen im Classpath der Schema-App; ein Wechsel der Flyway-Version ist ein Release der Schema-App (ab Flyway 14 verlangt die Dokumentation Java 21) |
| B — Flyway-Kommandozeile oder -Image als eigener Container neben der Schema-App | Das Werkzeug bleibt vom Programm getrennt | Ein zweiter Container und eine Orchestrierung im Release; das Versionszeichen müsste außerhalb des Laufs von Flyway geschrieben werden; ein weiterer Schritt, der scheitern kann |
| C — Redgate Edition (Community) von Flyway | Dieselbe Funktionsfamilie mit Anschluss an die kostenpflichtigen Stufen | Bezug unter der Redgate EULA, nicht in der Lizenzpolitik ([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); `undo` bleibt Teams vorbehalten; kein Gewinn für die benötigten Funktionen (`migrate`, `validate`, `info`) |

Die Artefakte von Flyway und des Treibers stammen aus Maven Central, das Image von d-migrate aus `ghcr.io`; der Hash
bzw. Digest im Repository sichert gegen einen Austausch nach dem Pinnen, nicht gegen einen kompromittierten Erstbezug
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Das Release `v1.12.0` von d-migrate trägt nach dem, was gelesen wurde, keine Signatur und keine Attestierung (die Suche
war nicht abschließend); die erzeugten Skripte sind lesbares SQL und werden im Pull Request geprüft.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht von d-migrate und im Manifest und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).
- Positiv: Die Anwendung führt nie DDL aus; sie prüft nur das Versionszeichen und startet bei Abweichung nicht. Das
  ausgelieferte Image enthält kein d-migrate und damit keinen Oracle-Treiber; seine einzige Treiberabhängigkeit ist der
  PostgreSQL-Treiber.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); ihre Artefakte, Images und das Image der
  Schema-App gehören in die Supply-Chain-Prüfung ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)), und
  eine Änderung von Version, SHA-256 oder Digest braucht eigene E2E-Läufe.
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
  Modus Datei gegen Datei; bei Flyway das Verhalten bei einem Fehler je von d-migrate erzeugter PostgreSQL-Anweisung,
  die Signaturen der Artefakte und die Fortführung der Open Source Edition über Version 13 hinaus.
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte byte-gleich, `schema validate` mit Exit 0, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023` und `SCHEMA-E2E-024` laufen in beiden Runtimes gegen eine echte Testdatenbank: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, destruktive Änderung, Abweichung, Prüfsummenabweichung, Versionszeichen ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Strukturprüfung der Schema-App ohne Unterschied; optional Vergleich Schemadatei gegen Datenbank mit d-migrate ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, DDL der Betriebsrolle, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- d-migrate nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert oder eine der oben genannten
  Prüfungen ein Ergebnis `abweichend` liefert;
- ein Host einen weiteren Dialekt als PostgreSQL verlangt
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) oder das Werkzeug die Anforderungen an den
  Tresor (Namensraum, Rolle) nicht ausdrücken kann;
- die Open Source Edition von Flyway nicht mehr unter `org.flywaydb` oder unter einer anderen Lizenz erscheint, oder der
  Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (Funktion von Flyway Teams);
- ein Release von d-migrate, Flyway oder des Treibers eine Signatur oder Attestierung trägt, mit der sich der Erstbezug
  absichern lässt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
