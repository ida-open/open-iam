# ADR-0002: Code-first-Objektmodell

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)

**Schärft:** [`ARC-001`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-063`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung),
[`SPEC-001`](../../../spec/specification.md#spec-001--objektinstanz),
[`SPEC-002`](../../../spec/specification.md#spec-002--schema-snapshot),
[`SPEC-008`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-010`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-019`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung),
[`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)

## Kontext

[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verlangt, dass das
Framework Objekttypen, Felder, Referenzen und Kardinalitäten als typisierte Deklarationen im Code entgegennimmt, aus dem
Typmodul der Anwendung und aus den Typmodulen seiner fachlichen Module, und daraus Validierung, Persistenz und einen
versionierten Schema-Snapshot ableitet; ein Workflow, in dem Administratoren zur
Laufzeit Typen oder Felder anlegen, ist ausgeschlossen.
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
fordert unveränderliche Versionen, deren Kennung aus dem Inhalt folgt, und den Vergleich zweier Snapshots auf
Kompatibilität. Eine laufende Auswertung bleibt an den bei ihrem Start fixierten Snapshot gebunden
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)),
und Schreibzugriffe lesen ihn lokal, ohne synchronen Aufruf eines Metadata Service
([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)).
Jede Komposition muss dieselben Typen ohne fachliche Anpassung verwenden
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)).
Kundenseitig ausführbarer Code ist ausgeschlossen
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik));
Typdeklarationen sind Code der Anwendung und müssen deshalb auf Daten beschränkt bleiben, damit die Fachlogik des Kunden
ausschließlich deklarativ bleibt.

Entscheidungsdruck: Der Auftraggeber will, dass eigene Felder ohne Umweg über einen Administrations-Workflow in das
Typmodul der Anwendung aufgenommen werden können. Eine Fehlentscheidung betrifft die Persistenz: Das physische Schema
folgt den Typen ([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)).

## Entscheidung

Wir wählen **ein Code-first-Objektmodell: Typen stehen in Typmodulen ohne Logik, das Framework leitet daraus je Typ
einen unveränderlichen Snapshot mit einem Digest als Versionskennung ab, bietet den Vergleich zweier Snapshots als
Funktion an und registriert die Typen beim Start; eine Änderung der Typen ist ein neues Release der Anwendung und gilt
mit dessen Start**. Das Framework veröffentlicht keinen Stand der Typen, lädt keinen nach und prüft den Start nicht
gegen einen veröffentlichten Stand; was eine Anwendung mit dem Ergebnis des Vergleichs tut, ist ihre Sache.

Datentyp und Pflichtfeld folgen aus dem Kotlin-Typ (nicht nullbar ist Pflicht; in Java ein primitiver Typ oder
`@Required`), bei Listen führt der Snapshot den Elementtyp; Wertebereich, Länge, Eindeutigkeit, Index, berechnetes
Attribut und Pseudonymisierung sind optionale Annotationen
([`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung)). Ein Typmodul enthält nur
Typdeklarationen, Annotationen und reine Datenklassen; `architecture-check` erzwingt davon die Abhängigkeiten, über die
Allowlist der Build-Datei und eine Sperrliste im Quelltext, Logik im Typmodul bis zu einem Test das Review
(Konsequenzen). Validierungsregeln,
berechnete Attribute und Prozesse bleiben deklarativ in Regelpaketen
([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)).
Der Snapshot ist eine reine Funktion der Deklaration; seine Versionskennung ist der Digest der kanonischen Form
([`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich)). Ein
Snapshot trägt keinen Status; den Lifecycle-Status `DRAFT`, `PUBLISHED` und `RETIRED` führen Regelpakete
([`SPEC-008`](../../../spec/specification.md#3-defaults-und-konstanten)). Die Metadaten-API liest Typen und
schreibt sie nicht ([`SPEC-019`](../../../spec/specification.md#6-externe-verträge)). Eine Objektinstanz trägt die
Schema-Version, gegen die sie validiert wurde ([`SPEC-001`](../../../spec/specification.md#spec-001--objektinstanz));
die Typen sind als `properties: Map<String, TypedValue>` die portable Darstellung der Ports, Ereignisse und
REST-Verträge.

Eigene Felder an Framework-Typen sind eine Teilentscheidung (unten): Ein Typmodul der Anwendung erweitert einen vom
Framework mit `@Extensible` freigegebenen Typ mit `@ExtendsType`; die Ableitung führt die Felder des Frameworks und die
Erweiterungen zu einem Snapshot und einer Tabelle zusammen
([`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 8 und Nr. 9).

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
| **A — Code-first: Typen im Typmodul der Anwendung, abgeleiteter Snapshot mit Digest (gewählt)** | Der Compiler prüft die Typen, IDE und Refactoring helfen; Validierung, Persistenzschema und Snapshot folgen aus einer Quelle; die Änderung eines Typs läuft durch das Code-Review und den Build der Anwendung; der Snapshot ist deterministisch, sodass jede Komposition bei gleichem Typmodul dieselbe Versionskennung haben; kein schreibender Pfad für Typen zur Laufzeit | Jedes neue Feld ist eine Codeänderung und ein Release der Typen; ein Kundenadministrator kann ohne Entwickler kein Feld anlegen; das Modell ist an Kotlin/JVM und die Annotationen gebunden (Java nur über Annotationen); ob eine Änderung kompatibel ist, zeigt der Vergleich zweier Snapshots vor dem Release, die Migration von Bestand ist Sache der Anwendung |
| B — Laufzeit-Metadatenmodell (üblich bei IAM-Produkten; durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen): Administratoren legen Typen und Felder über eine schreibende Metadaten-API an und veröffentlichen sie | Felder ohne Release der Typen; Kundenautonomie | Ein weiterer schreibender Pfad mit eigener Autorisierung, Entwurf, Veröffentlichung und Migration zur Laufzeit; die Typprüfung der Eigenschaften geschieht nur zur Laufzeit gegen den Snapshot; das Persistenzschema muss generisch sein oder zur Laufzeit migriert werden; der Auftraggeber will diesen Umweg ausdrücklich vermeiden |
| C — Schemalose, offene Attribute ohne Typdefinition (durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Neue Attribute sind sofort speicherbar, kein Registrierungsschritt | Pflichtfelder, Kardinalitäten, Eindeutigkeit und Referenzprüfung haben keine Grundlage; ohne Schema-Version an der Instanz fehlt die Kompatibilitätsprüfung ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)); die Pseudonymisierung ließe sich nicht je Attribut deklarieren ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) |
| D — Hybrid: Code-first-Typen, zusätzlich Felder zur Laufzeit ergänzbar (durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Der Kern ist typisiert, und der Kunde kann einzelne Felder ohne Release ergänzen | Zwei Quellen der Wahrheit; der Snapshot ist nicht mehr aus dem Code ableitbar, die Parität der Kompositionen braucht zusätzlich den Abgleich des Laufzeitbestands; der schreibende Laufzeitpfad samt Migration kehrt zurück |
| E — Beliebige Plugins und Skripte als Typ- und Validierungslogik (durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen) | Beliebig ausdrucksstarke Typlogik | Kundenseitig ausführbarer Code ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen; Referenzen, Zyklen und erlaubte Ausdrücke ließen sich an Code nicht prüfen |

## Teilentscheidung: Eigene Felder an Framework-Typen

Eigene Felder an den Typen, die das Framework liefert (Identität, Rolle, Konto, Zugriffsangebot), sollen im Typmodul
der Anwendung deklarierbar sein, ohne das Framework zu ändern
([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Typerweiterung). Wir wählen
**`@ExtendsType` mit Zusammenführung**: Das Typmodul der Anwendung deklariert eine Datenklasse mit der Annotation
`@ExtendsType(typeId = "identity")`, deren Konstruktorfelder zusätzliche Attribute des freigegebenen Typs sind; die
Ableitung führt sie mit den Feldern des Frameworks deterministisch zu einem Snapshot und einer Tabelle zusammen.
Erweiterungsattribute tragen das Präfix `x_`, das das Framework nie vergibt, sind nullbar (ein Pflichtattribut ist
`TYPE_REGISTRATION_INVALID`), und die Felder des Frameworks bleiben unveränderlich. Erweiterbar ist nur ein Typ mit
`@Extensible`: genau `identity`, `role`, `account` und `access_offer` (geschlossene Menge), nicht die internen
Datensätze des Frameworks.

| Option | Pro | Contra |
|---|---|---|
| A — Erweiterungstyp mit Relation (ein eigener Typ der Anwendung, 1:1 mit dem Framework-Typ verbunden) | Der Framework-Typ bleibt unverändert; keine Zusammenführung und keine Kollision der Feldnamen | Zwei Objekte und zwei Tabellen je Entität mit Join bei jedem Lesen; Eindeutigkeit und Index über Felder beider Typen nicht möglich; die 1:1-Relation und ihre Konsistenz beim Löschen und bei Konkurrenz sind zu pflegen (Restrict, Kardinalität); REST und Introspection zeigen zwei Objekte; Regeln und Pseudonymisierung arbeiten je Typ getrennt |
| **B — `@ExtendsType` mit Zusammenführung zu einem Snapshot und einer Tabelle (gewählt)** | Ein Objekt, ein Snapshot, eine Tabelle; das Feld ist in REST, Regeln, Eindeutigkeit, Index und Pseudonymisierung ein Feld wie jedes andere und mit dem Start des Release nutzbar; der Digest umfasst die Erweiterung | Die Typen der Anwendung koppeln an die Typen des Frameworks: Ein Versionssprung des Frameworks kann die Freigabe oder Namen ändern (abgesichert durch das Präfix `x_` und die Prüfung bei der Registrierung); das Framework muss Erweiterbarkeit zusagen und darf die Tabelle nicht frei umbauen; der Mapper braucht mehrere Sichten auf dasselbe Objekt; das Entfernen einer Erweiterung ist eine inkompatible Änderung |
| C — Offene Attribute (eine `Map` ohne Deklaration am Typ; durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausgeschlossen) | Kein Registrierungsschritt, keine Migration | Keine Typprüfung, keine Pflichtfelder, keine Eindeutigkeit und kein Index je Feld, keine Pseudonymisierung je Attribut, keine Schema-Version der Felder; dieselben Gründe wie bei Option C der Hauptentscheidung |

## Konsequenzen

- Positiv: Ein Typ ändert sich durch ein Release der Typen und gilt mit dessen Start; der Vergleich zweier Snapshots
  klassifiziert die Änderung ohne Datenbank und ohne Bestand als kompatibel oder inkompatibel, und scheitert die
  Registrierung (`TYPE_REGISTRATION_INVALID`), endet der Start ohne Teilzustand, bevor eine Mutation möglich ist.
- Positiv: Jede Instanz und jede Auswertung ist auf eine Schema-Version zurückführbar; frühere Versionen bleiben
  reproduzierbar.
- Positiv: Die Pseudonymisierung ist eine Annotation am Feld
  ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)).
- Negativ: Der Kundenadministrator verliert die Pflege von Typen und Feldern; sein Gegenstand sind Regeln, Berechnungen
  und Prozesse. Felder ohne Entwickler zu ändern verlangt eine Änderung von
  [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) per Change Request, keine
  Folge-ADR.
- Negativ: Typfehler zeigen sich bei der Registrierung (`TYPE_REGISTRATION_INVALID`) und bei Instanzen als
  `SCHEMA_VALIDATION_FAILED` ([`SPEC-010`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)); die
  Eigenschaften bleiben zur Laufzeit gegen den Snapshot geprüft (`Map<String, TypedValue>`).
- Positiv: Identität, Rolle, Konto und Zugriffsangebot sind im Typmodul der Anwendung um eigene Felder erweiterbar,
  ohne das Framework zu ändern; das Feld gilt mit dem Start des Release.
- Negativ: Die Erweiterung koppelt das Typmodul der Anwendung an die Freigabe (`@Extensible`) und den Namensraum der
  Typen des Frameworks;
  wer ein Feld des Frameworks ändern oder entfernen will, kann das nicht, es ist nicht Gegenstand der Erweiterung.
- Negativ: Logik in einem Typmodul weist `architecture-check` nicht ab. a-check drückt sie nicht aus, deshalb gibt es
  kein Beispiel; die Grenze steht in der Sensor-Beschreibung von `architecture-check`, der Ausgang folgt
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
  Nr. 3. Akzeptiert, bis ein Test in `make test` sie hält: Der Snapshot folgt aus der Deklaration (den
  Konstruktorfeldern), nicht aus Methoden, sodass Logik daneben Snapshot und Digest nicht ändert, und jede Änderung
  eines Typmoduls läuft durch das Code-Review der Anwendung (Option A der Hauptentscheidung). Träger: Der
  Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Regel als Zeile; ein Slice in `open/` trägt den Test, dessen
  Stempel nach
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
  Nr. 3 a) am Quelltext der Typmodule hängt oder der ungestempelt läuft. Trigger: ein Verstoß, den das Review
  übersehen hat (Messgröße: ein Fall); mit dem Test in `make test` entfällt die Hinnahme.
- Folgepflicht: Eindeutigkeit, Typabbildung und Vergleich der Snapshots sind in
  [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) bis
  [`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich) festgelegt; das
  Persistenzschema folgt
  [`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-001`: Typ registrieren, Snapshot ableiten, Instanz anlegen, gegen den Snapshot validieren ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Unit- und Integrationstests | Ableitung zweimal byte-gleich, Vergleich zweier Snapshots (kompatibel, inkompatibel, gleiche Version), Registrierung ohne Teilzustand bei einem ungültigen Typ, Erweiterung eines Framework-Typs: Kollision, `@Extensible`-Ziel, Präfix `x_` ([`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge), [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung), [`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich)) | `make test` |
| Architekturtest | `ARCH-NEG-12`, Teil Abhängigkeit: nicht zulässige Abhängigkeit in einem Typmodul, geprüft über die Allowlist der Build-Datei und die Sperrliste im Quelltext ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d)) | `make architecture-check`, `make architecture-fixtures` |
| Test über die Quelltexte der Typmodule (Soll) | `ARCH-NEG-12`, Teil Logik ([`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1 b)): Methoden mit Rumpf, `init`-Blöcke und Property-Getter mit Rumpf in einem Typmodul weist er ab; sein Stempel hängt am Quelltext der Typmodule oder er läuft ungestempelt ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a)) | `make test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) sich ändert, etwa weil der
  Auftraggeber Felder oder Typen ohne Release der Typen verlangt (dann Option D oder B);
- Felder des Frameworks geändert oder entfernt werden sollen
  ([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) ändert sich) oder die
  Erweiterung eines Typs verlangt wird, den das Framework nicht freigibt (Teilentscheidung, Option B);
- Typdefinitionen und Snapshots je Mandant statt eines Typbestands je Installation verlangt werden
  ([`SPEC-002`](../../../spec/specification.md#spec-002--schema-snapshot) führt einen Snapshot je Installation,
  [ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)) und Versionierung oder Unveränderlichkeit je Mandant
  verlangt wird;
- Logik in einem Typmodul des Bestands, die das Review übersehen hat (Messgröße: ein Fall; siehe Konsequenzen), dann
  prüft diese ADR, ob die Hinnahme bis zum Test bleibt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-11-30 | Re-Evaluierung: Wortlaut von [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) geändert, keine der genannten Richtungen; Entscheidung bestätigt | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: geschlossene Menge der erweiterbaren Typen mit `access_offer` wie in der Spezifikation; „was `architecture-check` erzwingt“ und Fitness Function auf das Geprüfte eingeschränkt (Allowlist und Sperrliste), Teil Logik von `ARCH-NEG-12` als Review nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Überarbeitet nach Durchsicht, weiter Proposed: Logik im Typmodul als akzeptiertes Negativ mit Warum, Trigger, Träger im Reviewer-Skill und einem Slice in `open/` für den Test, statt einer Review-Zeile in der Fitness Function; Test über die Quelltexte als Soll-Zeile | Review-Report [`2026-12-02-adr-0073.md`](../../reviews/2026-12-02-adr-0073.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
