# ADR-0002: Code-first-Objektmodell

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0028](0028-persistenzschema-und-schema-migration.md)

**Schärft:** [`ARC-001`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-063`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-01.a`](../../../spec/spezifikation.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung),
[`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz),
[`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot),
[`SPEC-008`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-010`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder),
[`SPEC-019`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-038`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)

## Kontext

[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verlangt, dass der Host
Objekttypen, Felder, Referenzen und Kardinalitäten typisiert im Code deklariert und das Framework daraus Validierung,
Persistenz und einen versionierten Schema-Snapshot ableitet; ein Workflow, in dem Administratoren zur Laufzeit Typen
oder Felder anlegen, ist ausgeschlossen.
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration) fordert unveränderliche Versionen:
Eine frühere Version bleibt reproduzierbar referenzierbar, inkompatible Änderungen brauchen eine geprüfte
Migrationsstrategie. Eine laufende Auswertung bleibt an den bei ihrem Start fixierten Snapshot gebunden
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)),
und Schreibzugriffe lesen ihn lokal, ohne synchronen Aufruf eines Metadata Service
([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)).
Beide Runtimes müssen dieselben Typen ohne fachliche Anpassung verwenden
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter)).
Kundenseitig ausführbarer Code ist ausgeschlossen
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik));
Typdeklarationen sind Code des Hosts und müssen deshalb auf Daten beschränkt bleiben, damit die Fachlogik des Kunden
ausschließlich deklarativ bleibt.

Entscheidungsdruck: Der Auftraggeber will, dass ein Host seine Felder ohne Umweg über einen Administrations-Workflow
aufnehmen kann. Eine Fehlentscheidung betrifft die Persistenz: Das physische Schema folgt den Typen
([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[ADR-0028](0028-persistenzschema-und-schema-migration.md)).

## Entscheidung

Wir wählen **ein Code-first-Objektmodell: Der Host deklariert Typen in Typmodulen ohne Logik, die Registrierung beim
Start leitet daraus je Typ einen unveränderlichen Snapshot mit einem Digest als Versionskennung ab, und eine
Kompatibilitätsprüfung gegen den zuletzt veröffentlichten Stand lässt inkompatible Änderungen ohne Migrationsstrategie
den Start abweisen (fail-closed)**.

Datentyp und Pflichtfeld folgen aus dem Kotlin-Typ (nicht nullbar ist Pflicht); Wertebereich, Länge, Eindeutigkeit,
Index, berechnetes Attribut und Pseudonymisierung sind optionale Annotationen
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)). Ein Typmodul enthält nur
Typdeklarationen, Annotationen und reine Datenklassen, was `architecture-check` erzwingt. Validierungsregeln, berechnete
Attribute und Prozesse bleiben deklarativ in Regelpaketen
([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)).
Der Snapshot ist eine reine Funktion der Deklaration; seine Versionskennung ist der Digest der kanonischen Form
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)). Der
Lifecycle-Status (`DRAFT`, `PUBLISHED`, `RETIRED`,
[`SPEC-008`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) ist ein vom Inhalt getrennter, nur vorwärts
fortgeschriebener Eintrag. Die Metadaten-API liest Typen und schreibt sie nicht
([`SPEC-019`](../../../spec/spezifikation.md#6-externe-verträge)). Eine Objektinstanz trägt die Schema-Version, gegen
die sie validiert wurde ([`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz)); die Typen sind als
`properties: Map<String, TypedValue>` die portable Darstellung der Ports, Ereignisse und REST-Verträge.

## Verglichene Alternativen

Option E ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)
ausgeschlossen und steht zum Vergleich.

| Option | Pro | Contra |
|---|---|---|
| **A — Code-first: Typen im Typmodul des Hosts, abgeleiteter Snapshot mit Digest (gewählt)** | Der Compiler prüft die Typen, IDE und Refactoring helfen; Validierung, Persistenzschema und Snapshot folgen aus einer Quelle; die Änderung eines Typs läuft durch das Code-Review und den Build des Hosts; der Snapshot ist deterministisch, sodass beide Runtimes bei gleichem Typmodul dieselbe Versionskennung haben; kein schreibender Pfad für Typen zur Laufzeit | Jedes neue Feld ist eine Codeänderung und ein Release des Hosts; ein Kundenadministrator kann ohne Entwickler kein Feld anlegen; das Modell ist an Kotlin/JVM und die Annotationen gebunden (Java nur über Annotationen); inkompatible Änderungen scheitern beim Start, nicht erst im Betrieb, und brauchen eine Strategie |
| B — Laufzeit-Metadatenmodell (üblich bei IAM-Produkten): Administratoren legen Typen und Felder über eine schreibende Metadaten-API an und veröffentlichen sie | Felder ohne Release des Hosts; Kundenautonomie | Ein weiterer schreibender Pfad mit eigener Autorisierung, Entwurf, Veröffentlichung und Migration zur Laufzeit; die Typprüfung der Eigenschaften geschieht nur zur Laufzeit gegen den Snapshot; das Persistenzschema muss generisch sein oder zur Laufzeit migriert werden; der Auftraggeber will diesen Umweg ausdrücklich vermeiden |
| C — Schemalose, offene Attribute ohne Typdefinition | Neue Attribute sind sofort speicherbar, kein Registrierungsschritt | Pflichtfelder, Kardinalitäten, Eindeutigkeit und Referenzprüfung haben keine Grundlage; ohne Schema-Version an der Instanz fehlt die Kompatibilitätsprüfung ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)); die Pseudonymisierung ließe sich nicht je Attribut deklarieren ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) |
| D — Hybrid: Code-first-Typen, zusätzlich Felder zur Laufzeit ergänzbar | Der Kern ist typisiert, und der Kunde kann einzelne Felder ohne Release ergänzen | Zwei Quellen der Wahrheit; der Snapshot ist nicht mehr aus dem Code ableitbar, die Parität der Runtimes braucht zusätzlich den Abgleich des Laufzeitbestands; der schreibende Laufzeitpfad samt Migration kehrt zurück |
| E — Beliebige Plugins und Skripte als Typ- und Validierungslogik | Beliebig ausdrucksstarke Typlogik | Kundenseitig ausführbarer Code ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen; Referenzen, Zyklen und erlaubte Ausdrücke ließen sich an Code nicht prüfen |

## Konsequenzen

- Positiv: Ein Typ ändert sich durch ein Release des Hosts; Registrierung und Kompatibilitätsprüfung laufen beim Start
  und scheitern fail-closed, bevor eine Mutation möglich ist.
- Positiv: Jede Instanz und jede Auswertung ist auf eine Schema-Version zurückführbar; frühere Versionen bleiben
  reproduzierbar.
- Positiv: Die Pseudonymisierung ist eine Annotation am Feld
  ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)); ihre Umstellung
  ist eine Codeänderung mit Migrationsauftrag und Freigabe durch einen zweiten Principal.
- Negativ: Der Kundenadministrator verliert die Pflege von Typen und Feldern; sein Gegenstand sind Regeln, Berechnungen
  und Prozesse. Wer Felder ohne Entwickler ändern will, braucht eine neue Entscheidung (Option D).
- Negativ: Typfehler zeigen sich bei der Registrierung (`TYPE_REGISTRATION_INVALID`) und bei Instanzen als
  `SCHEMA_VALIDATION_FAILED` ([`SPEC-010`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder)); die
  Eigenschaften bleiben zur Laufzeit gegen den Snapshot geprüft (`Map<String, TypedValue>`).
- Folgepflicht: Eindeutigkeit, Typabbildung und Migrationsstrategie sind in
  [`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) bis
  [`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
  festgelegt; das Persistenzschema folgt [ADR-0028](0028-persistenzschema-und-schema-migration.md).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-001` und `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`: Typ registrieren, Snapshot ableiten, Instanz anlegen, Determinismus, Kompatibilität, Rückfall, Eindeutigkeit, ungültige Deklarationen ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make e2e-embedded`, `make e2e-distributed`, `make schema-e2e-embedded`, `make schema-e2e-distributed` |
| Schema-Prüfung | Ableitung zweimal byte-gleich, Kompatibilität gegen den letzten freigegebenen Snapshot, Rückfall ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Architekturtest | `ARCH-NEG-12`: Logik oder nicht zulässige Abhängigkeit in einem Typmodul ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Regelpaket-Prüfung | Der Inhalt veröffentlichter Snapshots bleibt unverändert (Digest), der Lifecycle-Status wird nur vorwärts fortgeschrieben ([`SPEC-038`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make rule-package-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber Felder oder Typen ohne Release des Hosts verlangt (Option D oder B);
- ein Host Typdefinitionen und Snapshots je Mandant statt je Installation verlangt (Installationsgrenze,
  [`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot) bleibt je Installation) und Versionierung oder
  Unveränderlichkeit je Mandant verlangt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
