# ADR-0002: Code-first-Objektmodell

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)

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
[`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

## Kontext

[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verlangt, dass das
Framework Objekttypen, Felder, Referenzen und Kardinalitäten als typisierte Deklarationen im Code entgegennimmt, aus dem
Typmodul der Anwendung und aus den Typmodulen seiner fachlichen Module, und daraus Validierung, Persistenz und einen
versionierten Schema-Snapshot ableitet, den nur die Schema-App veröffentlicht; ein Workflow, in dem Administratoren zur
Laufzeit Typen oder Felder anlegen, ist ausgeschlossen.
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration) fordert unveränderliche Versionen:
Eine frühere Version bleibt reproduzierbar referenzierbar, inkompatible Änderungen brauchen eine geprüfte
Migrationsstrategie. Eine laufende Auswertung bleibt an den bei ihrem Start fixierten Snapshot gebunden
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)),
und Schreibzugriffe lesen ihn lokal, ohne synchronen Aufruf eines Metadata Service
([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)).
Beide Runtimes müssen dieselben Typen ohne fachliche Anpassung verwenden
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)).
Kundenseitig ausführbarer Code ist ausgeschlossen
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik));
Typdeklarationen sind Code der Anwendung und müssen deshalb auf Daten beschränkt bleiben, damit die Fachlogik des Kunden
ausschließlich deklarativ bleibt.

Entscheidungsdruck: Der Auftraggeber will, dass eigene Felder ohne Umweg über einen Administrations-Workflow in das
Typmodul der Anwendung aufgenommen werden können. Eine Fehlentscheidung betrifft die Persistenz: Das physische Schema
folgt den Typen ([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[ADR-0028](0028-persistenzschema-und-schema-migration.md)).

## Entscheidung

Wir wählen **ein Code-first-Objektmodell: Typen stehen in Typmodulen ohne Logik, das Framework leitet daraus je Typ
einen unveränderlichen Snapshot mit einem Digest als Versionskennung ab, nur die Schema-App veröffentlicht ihn nach
einer Kompatibilitätsprüfung gegen den zuletzt veröffentlichten Stand und weist inkompatible Änderungen ohne
Migrationsstrategie ab, und beim Start veröffentlicht und migriert das Framework nichts, prüft, ob die registrierten
Typen zum veröffentlichten Stand passen, und verweigert sonst den Start (fail-closed)**.

Datentyp und Pflichtfeld folgen aus dem Kotlin-Typ (nicht nullbar ist Pflicht); Wertebereich, Länge, Eindeutigkeit,
Index, berechnetes Attribut und Pseudonymisierung sind optionale Annotationen
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)). Ein Typmodul enthält nur
Typdeklarationen, Annotationen und reine Datenklassen, was `architecture-check` erzwingt. Validierungsregeln, berechnete
Attribute und Prozesse bleiben deklarativ in Regelpaketen
([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)).
Der Snapshot ist eine reine Funktion der Deklaration; seine Versionskennung ist der Digest der kanonischen Form
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)). Der
Lifecycle-Status eines Snapshots ist ein vom Inhalt getrennter, nur vorwärts fortgeschriebener Eintrag: Ein Snapshot
entsteht im Lauf der Schema-App unmittelbar als `PUBLISHED` und geht später nach `RETIRED`; `DRAFT` gilt nur für
Regelpakete ([`SPEC-008`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Die Metadaten-API liest Typen und
schreibt sie nicht ([`SPEC-019`](../../../spec/spezifikation.md#6-externe-verträge)). Eine Objektinstanz trägt die
Schema-Version, gegen die sie validiert wurde ([`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz));
die Typen sind als `properties: Map<String, TypedValue>` die portable Darstellung der Ports, Ereignisse und
REST-Verträge.

Eigene Felder an Framework-Typen sind eine Teilentscheidung (unten): Ein Typmodul der Anwendung erweitert einen vom
Framework mit `@Extensible` freigegebenen Typ mit `@ExtendsType`; die Ableitung führt die Felder des Frameworks und die
Erweiterungen zu einem Snapshot und einer Tabelle zusammen
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 8 und Nr. 9).

## Verglichene Alternativen

Der Kern der Hauptentscheidung ist Vorgabe des Lastenhefts:
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) schließt einen Workflow aus, der
zur Laufzeit Typen oder Felder anlegt, und führt die Definition, Änderung oder Entfernung von Typen und Feldern durch
Administratoren zur Laufzeit als Out-of-Scope. Die Optionen B, C und D sind dadurch ausgeschlossen, Option E durch
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik); sie stehen zum
Vergleich. Entschieden ist hier das Wie von Option A: Snapshot mit Digest, Satz der Annotationen, fail-closed beim Start
und die Teilentscheidung zur Erweiterung.

| Option | Pro | Contra |
|---|---|---|
| **A — Code-first: Typen im Typmodul der Anwendung, abgeleiteter Snapshot mit Digest (gewählt)** | Der Compiler prüft die Typen, IDE und Refactoring helfen; Validierung, Persistenzschema und Snapshot folgen aus einer Quelle; die Änderung eines Typs läuft durch das Code-Review und den Build der Anwendung; der Snapshot ist deterministisch, sodass beide Runtimes bei gleichem Typmodul dieselbe Versionskennung haben; kein schreibender Pfad für Typen zur Laufzeit | Jedes neue Feld ist eine Codeänderung und ein Release der Typen; ein Kundenadministrator kann ohne Entwickler kein Feld anlegen; das Modell ist an Kotlin/JVM und die Annotationen gebunden (Java nur über Annotationen); inkompatible Änderungen scheitern in der Schema-App vor der Veröffentlichung, nicht erst im Betrieb, und brauchen eine Strategie |
| B — Laufzeit-Metadatenmodell (üblich bei IAM-Produkten; durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen): Administratoren legen Typen und Felder über eine schreibende Metadaten-API an und veröffentlichen sie | Felder ohne Release der Typen; Kundenautonomie | Ein weiterer schreibender Pfad mit eigener Autorisierung, Entwurf, Veröffentlichung und Migration zur Laufzeit; die Typprüfung der Eigenschaften geschieht nur zur Laufzeit gegen den Snapshot; das Persistenzschema muss generisch sein oder zur Laufzeit migriert werden; der Auftraggeber will diesen Umweg ausdrücklich vermeiden |
| C — Schemalose, offene Attribute ohne Typdefinition (durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Neue Attribute sind sofort speicherbar, kein Registrierungsschritt | Pflichtfelder, Kardinalitäten, Eindeutigkeit und Referenzprüfung haben keine Grundlage; ohne Schema-Version an der Instanz fehlt die Kompatibilitätsprüfung ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)); die Pseudonymisierung ließe sich nicht je Attribut deklarieren ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) |
| D — Hybrid: Code-first-Typen, zusätzlich Felder zur Laufzeit ergänzbar (durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Der Kern ist typisiert, und der Kunde kann einzelne Felder ohne Release ergänzen | Zwei Quellen der Wahrheit; der Snapshot ist nicht mehr aus dem Code ableitbar, die Parität der Runtimes braucht zusätzlich den Abgleich des Laufzeitbestands; der schreibende Laufzeitpfad samt Migration kehrt zurück |
| E — Beliebige Plugins und Skripte als Typ- und Validierungslogik (durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen) | Beliebig ausdrucksstarke Typlogik | Kundenseitig ausführbarer Code ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen; Referenzen, Zyklen und erlaubte Ausdrücke ließen sich an Code nicht prüfen |

## Teilentscheidung: Eigene Felder an Framework-Typen

Eigene Felder an den Typen, die das Framework liefert (Identität, Rolle, Konto), sollen im Typmodul der Anwendung
deklarierbar sein, ohne das Framework zu ändern
([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Typerweiterung). Wir wählen
**`@ExtendsType` mit Zusammenführung**: Das Typmodul der Anwendung deklariert eine Datenklasse mit der Annotation
`@ExtendsType(typeId = "identity")`, deren Konstruktorfelder zusätzliche Attribute des freigegebenen Typs sind; die
Ableitung führt sie mit den Feldern des Frameworks deterministisch zu einem Snapshot und einer Tabelle zusammen.
Erweiterungsattribute tragen das Präfix `x_`, das das Framework nie vergibt, sind nullbar (ein Pflichtattribut nur mit
Migrationsstrategie), und die Felder des Frameworks bleiben unveränderlich. Erweiterbar ist nur ein Typ mit
`@Extensible`: `identity`, `role` und `account`, nicht die internen Datensätze des Frameworks.

| Option | Pro | Contra |
|---|---|---|
| A — Erweiterungstyp mit Relation (ein eigener Typ der Anwendung, 1:1 mit dem Framework-Typ verbunden) | Der Framework-Typ bleibt unverändert; keine Zusammenführung und keine Kollision der Feldnamen | Zwei Objekte und zwei Tabellen je Entität mit Join bei jedem Lesen; Eindeutigkeit und Index über Felder beider Typen nicht möglich; die 1:1-Relation und ihre Konsistenz beim Löschen und bei Konkurrenz sind zu pflegen (Restrict, Kardinalität); REST und Introspection zeigen zwei Objekte; Regeln und Pseudonymisierung arbeiten je Typ getrennt |
| **B — `@ExtendsType` mit Zusammenführung zu einem Snapshot und einer Tabelle (gewählt)** | Ein Objekt, ein Snapshot, eine Tabelle; das Feld ist in REST, Regeln, Eindeutigkeit, Index und Pseudonymisierung ein Feld wie jedes andere und ohne Neustart nutzbar; der Digest umfasst die Erweiterung | Die Typen der Anwendung koppeln an die Typen des Frameworks: Ein Versionssprung des Frameworks kann die Freigabe oder Namen ändern (abgesichert durch das Präfix `x_` und die Prüfung in `schema-check` und beim Start); das Framework muss Erweiterbarkeit zusagen und darf die Tabelle nicht frei umbauen; der Mapper braucht mehrere Sichten auf dasselbe Objekt; das Entfernen einer Erweiterung ist eine inkompatible Änderung |
| C — Offene Attribute (eine `Map` ohne Deklaration am Typ; durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Kein Registrierungsschritt, keine Migration | Keine Typprüfung, keine Pflichtfelder, keine Eindeutigkeit und kein Index je Feld, keine Pseudonymisierung je Attribut, keine Schema-Version der Felder; dieselben Gründe wie bei Option C der Hauptentscheidung |

## Konsequenzen

- Positiv: Ein Typ ändert sich durch ein Release der Typen; die Kompatibilitätsprüfung läuft in der Schema-App vor der
  Veröffentlichung, und die Prüfung beim Start scheitert fail-closed, bevor eine Mutation möglich ist.
- Positiv: Jede Instanz und jede Auswertung ist auf eine Schema-Version zurückführbar; frühere Versionen bleiben
  reproduzierbar.
- Positiv: Die Pseudonymisierung ist eine Annotation am Feld
  ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)); ihre Umstellung
  ist eine Codeänderung mit Migrationsauftrag und Freigabe durch einen zweiten Principal.
- Negativ: Der Kundenadministrator verliert die Pflege von Typen und Feldern; sein Gegenstand sind Regeln, Berechnungen
  und Prozesse. Felder ohne Entwickler zu ändern verlangt eine Änderung von
  [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) per Change Request, keine
  Folge-ADR.
- Negativ: Typfehler zeigen sich bei der Registrierung (`TYPE_REGISTRATION_INVALID`) und bei Instanzen als
  `SCHEMA_VALIDATION_FAILED` ([`SPEC-010`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder)); die
  Eigenschaften bleiben zur Laufzeit gegen den Snapshot geprüft (`Map<String, TypedValue>`).
- Positiv: Identität, Rolle und Konto sind im Typmodul der Anwendung um eigene Felder erweiterbar, ohne das Framework
  zu ändern; das Feld ist nach dem Lauf der Schema-App ohne Neustart nutzbar
  ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)).
- Negativ: Die Erweiterung koppelt das Typmodul der Anwendung an die Freigabe (`@Extensible`) und den Namensraum der
  Typen des Frameworks;
  wer ein Feld des Frameworks ändern oder entfernen will, kann das nicht, es ist nicht Gegenstand der Erweiterung.
- Folgepflicht: Eindeutigkeit, Typabbildung und Migrationsstrategie sind in
  [`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) bis
  [`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
  festgelegt; das Persistenzschema folgt [ADR-0028](0028-persistenzschema-und-schema-migration.md).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-001` und `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-020`, `SCHEMA-E2E-021` und `SCHEMA-E2E-027` (Pflichtangaben einer Instanz; Erweiterung eines Framework-Typs, Kollision, Überschreiben, nicht erweiterbarer Typ): Typ registrieren, Snapshot ableiten, Instanz anlegen, Determinismus, Kompatibilität, Rückfall, Eindeutigkeit, ungültige Deklarationen ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make e2e-embedded`, `make e2e-distributed`, `make schema-e2e-embedded`, `make schema-e2e-distributed` |
| Schema-Prüfung | Ableitung zweimal byte-gleich, Kompatibilität gegen den letzten freigegebenen Snapshot, Rückfall ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Schema-Prüfung | Erweiterung eines Framework-Typs: Kollision, `@Extensible`-Ziel, Präfix `x_` ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Architekturtest | `ARCH-NEG-12`: Logik oder nicht zulässige Abhängigkeit in einem Typmodul ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Regelpaket-Prüfung | Der Inhalt veröffentlichter Snapshots bleibt unverändert (Digest), der Lifecycle-Status wird nur vorwärts fortgeschrieben ([`SPEC-038`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make rule-package-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) sich ändert, etwa weil der
  Auftraggeber Felder oder Typen ohne Release der Typen verlangt (dann Option D oder B);
- Felder des Frameworks geändert oder entfernt werden sollen
  ([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) ändert sich) oder die
  Erweiterung eines Typs verlangt wird, den das Framework nicht freigibt (Teilentscheidung, Option B);
- Typdefinitionen und Snapshots je Mandant statt je Installation verlangt werden (Installationsgrenze,
  [`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot) bleibt je Installation) und Versionierung oder
  Unveränderlichkeit je Mandant verlangt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
