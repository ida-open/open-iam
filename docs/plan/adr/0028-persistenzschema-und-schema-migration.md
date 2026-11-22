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
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeug-der-schema-app-form-pinning-und-vertrauensgrenze),
[`SPEC-274`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-275`](../../../spec/spezifikation.md#3-defaults-und-konstanten)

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
Fehlentscheidung betrifft Daten: Eine falsch geplante Migration kann Spalten entfernen oder die Datenbank in einem
Teilzustand lassen.

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Format von d-migrate aus den Snapshots und die Ausführung von
Plan, Migration, Vergleich und Rücknahme durch d-migrate als Artefakt im Image der Schema-App (Native Binary oder Fat
JAR, per SHA-256 gepinnt), mit einem Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen
prüft, ohne selbst DDL auszuführen**.

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Das Werkzeug läuft
nie im Prozess der Anwendung, sondern als Prozess der Schema-App
([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)), die das Artefakt des Releases `v1.12.0` von
d-migrate enthält: bevorzugt das Native Binary `d-migrate-1.12.0-linux-x64` auf einer glibc-Basis, auf anderen
Plattformen das Fat JAR `d-migrate-1.12.0-all.jar` auf JDK 21 oder neuer; beide sind per SHA-256 gepinnt
([`SPEC-274`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), und ein abweichender SHA-256 bricht den Bau
mit Exit 2 ab. Das Container-Image `MIGRATION_TOOL_IMAGE`
([`SPEC-261`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) bleibt für einen Host mit eigener Persistenz,
der das Werkzeug als Container aufruft. Plan, Migration und Rücknahme laufen mit einer
eigenen Datenbankrolle, der Betrieb der Anwendung hat keine DDL-Rechte
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)). Ein Host mit eigener Persistenz
leitet dieselbe Datei ab und nutzt die Exporte des Werkzeugs für Flyway oder Liquibase als Anfangsstand und den
Vergleich Datei gegen Datei für Folgeversionen. Destruktive Operationen sind ohne ausdrückliche Freigabe nicht
ausführbar ([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Der zeitliche Ablauf in den vier Phasen Build, Lauf der Schema-App, Nachladen und Release des Hosts, mit den Akteuren
und der Rollentrennung,
steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-067)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei im d-migrate-Format ableiten und d-migrate ausführen (gewählt)** | Ein neutrales Format statt DDL je Dialekt; Plan mit Risiko, Umkehrbarkeit und Rollback-Artefakt, Prüfung des Zielzustands vor der Rücknahme, Exporte für Flyway und Liquibase, MIT-Lizenz, Container-Image (Docker-only, Digest pinnbar), Vergleich Schema gegen Datenbank für die Abweichungsprüfung | Abhängigkeit von einem Werkzeug, dessen Autor nach dem Namen des Repository-Eigentümers derselbe ist wie der dieses Projekts (Bus-Faktor, Interessenkonflikt); das Werkzeug trägt bei Version 1.12.0 eine junge Versionsgeschichte, und das Format `schema_format: "1.0"` und der Funktionsumfang können sich ändern; gelesen ist seine Dokumentation, nicht sein Quelltext; das Plan-Artefakt heißt „signiert“, trägt dokumentiert aber einen SHA-256-`artifactHash` (ob eine Signatur mit Schlüssel hinzukommt, ist zu prüfen); Dialektabdeckung und Verhalten bei Teilzuständen nach einem Fehler sind je Dialekt zu prüfen; die Abbildung einiger Typen (`enum`) und Namensräume und Rollen für den Tresor sind gegen die Dokumentation zu prüfen |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen des Hosts: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben (Flyway Undo ist in der Community Edition nicht enthalten) |
| C — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| D — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit, auf PostgreSQL zugeschnitten | Wir bauen und warten Planung, Diff, Rücknahme und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| E — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Form des Werkzeugs im Image der Schema-App:

| Option | Pro | Contra |
|---|---|---|
| A — OCI-Image als Aufruf (die Schema-App startet den Container) | Der Digest ist einfach zu pinnen; das Image liegt vor | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze |
| **B — Native Binary `d-migrate-1.12.0-linux-x64` (gewählt, wo es läuft)** | Kein JDK im Image, schneller Start, ein Artefakt mit SHA-256 im Release | Plattformangaben (gegen die d-migrate-Dokumentation zu prüfen): nur `linux-x64` je Release garantiert, dynamisch gegen glibc gelinkt, läuft nicht auf Alpine/musl und nicht auf arm64; etwa 241 MB; die Mindestversion der glibc ist zu prüfen |
| **C — Fat JAR `d-migrate-1.12.0-all.jar` auf JDK 21 oder neuer (gewählt als zweite Form)** | Plattformunabhängig (arm64, musl); ein Artefakt mit SHA-256 im Release | Ein JDK im Image; langsamerer Start; etwa 119 MB; ein zweiter Pfad, der eigene E2E-Läufe braucht |
| D — Als Bibliothek in die Schema-App einbinden | Kein zweiter Prozess | Die Abhängigkeiten des Werkzeugs (darunter Treiber mit anderen Lizenzen) liegen im Classpath der Schema-App; die dokumentierte Schnittstelle ist die Kommandozeile, nicht eine stabile Bibliotheks-API |

Das Release `v1.12.0` trägt nach dem, was gelesen wurde, keine Signatur und keine Attestierung (die Suche war nicht
abschließend); der Hash aus dem Repository sichert gegen einen Austausch nach dem Pinnen, nicht gegen einen
kompromittierten Erstbezug. Die Datei `THIRD-PARTY-NOTICES.md` des Releases nennt einen JDBC-Treiber mit einer Lizenz,
die nicht in der Lizenzpolitik steht; sie wird zur Klärung markiert
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeug-der-schema-app-form-pinning-und-vertrauensgrenze)).

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Plan, Risiko und Umkehrbarkeit sind vor der Ausführung sichtbar
  und als Nachweis archivierbar ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).
- Positiv: Die Anwendung führt nie DDL aus; sie prüft nur das Versionszeichen und startet bei Abweichung nicht.
- Negativ: Das Werkzeug ist eine zusätzliche Abhängigkeit der Werkzeugkette
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten)); sein Artefakt und das Image der Schema-App
  gehören in die Supply-Chain-Prüfung ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)), und eine Änderung
  von Version, SHA-256 oder Digest braucht eigene E2E-Läufe je Form.
- Negativ: Der Erstbezug des Artefakts ist nicht durch eine Signatur gesichert; der gepinnte Hash schließt nur den
  späteren Austausch aus (Restrisiko in
  [`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeug-der-schema-app-form-pinning-und-vertrauensgrenze)).
- Negativ: Zwei Formen des Werkzeugs sind zwei Pfade, die zu testen sind; die Wahl je Plattform steht im Bericht.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es.
- Negativ: Mehrere Aussagen über das Werkzeug sind noch nicht belegt und vor `Accepted` gegen seine Dokumentation zu
  schließen: die Abbildung von `enum` auf PostgreSQL, Namensräume und Rollen für den Tresor, Namenslängen je Dialekt,
  der Zustand nach einem Fehler während der Ausführung, Form und Prüfung des Plan-Artefakts und die Form des Feldes
  `version`.
- Folgepflicht: Schemadatei, Plan-Artefakt und Bericht sind Nachweise des Release-Nachweises
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung byte-gleich, `schema validate` mit Exit 0, Kompatibilität, SHA-256 des Werkzeug-Artefakts ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012` laufen in beiden Runtimes gegen eine echte Testdatenbank: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, destruktive Änderung, Abweichung, Versionszeichen ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Vergleich Schemadatei gegen Datenbank ohne Unterschied ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-verify` |
| Security-Negativtest | `SEC-26`: verändertes Plan-Artefakt, abweichender SHA-256 des Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, DDL der Betriebsrolle ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Werkzeug nicht mehr gepflegt wird, sein Schemaformat oder seine CLI inkompatibel ändert oder eine der oben
  genannten Prüfungen ein Ergebnis `abweichend` liefert;
- ein Host einen weiteren Dialekt als PostgreSQL verlangt
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) oder das Werkzeug die Anforderungen an den
  Tresor (Namensraum, Rolle) nicht ausdrücken kann;
- das Plan-Artefakt keine Signatur mit Schlüssel trägt und der Auftraggeber eine solche Signatur für den
  Release-Nachweis verlangt;
- ein Release des Werkzeugs eine Signatur oder Attestierung trägt, mit der sich der Erstbezug absichern lässt, oder eine
  Form des Werkzeugs auf einer unterstützten Plattform nicht mehr läuft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
