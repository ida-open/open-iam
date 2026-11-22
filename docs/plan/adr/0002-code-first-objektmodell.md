# ADR-0002: Metadatengetriebenes Objektmodell

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--dynamische-objektmodelle), [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter), [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)

**Schärft:** [`ARC-001`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-01.a`](../../../spec/spezifikation.md#lh-fa-01a--schema-publish), [`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz), [`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot), [`SPEC-008`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-010`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder), [`SPEC-038`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)

## Kontext

[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--dynamische-objektmodelle) verlangt, dass Kundenadministratoren Objekttypen, Pflichtfelder, Wertebereiche, Referenzen und Kardinalitäten als versionierte Metadaten definieren, ohne dass sich Anwendungscode oder Deployment ändern; Instanzen werden gegen den veröffentlichten Snapshot validiert und mit ihrer Schema-Version gespeichert. [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration) fordert unveränderliche Versionen: Eine frühere Version bleibt reproduzierbar referenzierbar, inkompatible Änderungen brauchen eine geprüfte Migrationsstrategie. Eine laufende Auswertung bleibt an den bei ihrem Start fixierten Snapshot gebunden ([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)), und Schreibzugriffe lesen ihn lokal, ohne synchronen Aufruf eines Metadata Service ([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)). Beide Runtimes müssen dieselben Metadaten ohne fachliche Anpassung verwenden ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter)), und kundenseitig ausführbarer Code ist ausgeschlossen ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)); das Objektmodell muss daher rein deklarativ beschrieben sein.

## Entscheidung

Wir wählen **Versionierte deklarative Schemata mit unveränderlichen veröffentlichten Snapshots**.

Objekttypen, Attribute, Relationen, Kardinalitäten und Validierungsregeln sind Metadaten. Ein Schemaentwurf wird beim Publish geprüft und als unveränderlicher Snapshot mit Versionskennung veröffentlicht ([`LH-FA-01.a`](../../../spec/spezifikation.md#lh-fa-01a--schema-publish)). Eine Objektinstanz trägt die Schema-Version, gegen die sie validiert wurde ([`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz)); eine Schemaänderung erzeugt einen neuen Snapshot und verändert keinen veröffentlichten. Der Lifecycle-Status (`DRAFT`, `PUBLISHED`, `RETIRED`, [`SPEC-008`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) ist ein vom Snapshot-Inhalt getrennter Eintrag, der nur vorwärts fortgeschrieben wird; der Inhalt bleibt unverändert. Welche Ausdrücke Validierungs- und berechnete Regeln enthalten dürfen, legt [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition) fest.

## Verglichene Alternativen

Option C ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen und steht zum Vergleich.

| Option | Pro | Contra |
|---|---|---|
| A — Festes Schema je Objekttyp (Tabellen oder Klassen, ggf. per Codegenerierung aus einer Typbeschreibung) | Typprüfung zur Compile-Zeit und native Constraints der Datenbank | Jeder neue Typ und jedes neue Attribut ändert Code oder Datenbankschema und braucht ein Deployment; das widerspricht dem Happy Path von [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--dynamische-objektmodelle), nach dem weder Anwendungscode noch Deployment geändert werden |
| B — Schemalose Eigenschaften (Dokument- oder Key-Value-Ablage) ohne veröffentlichte Typdefinition | Neue Attribute sind sofort speicherbar, ein Publish-Schritt entfällt | Pflichtfelder, Kardinalitäten und Referenzprüfung hätten keine veröffentlichte Definition, gegen die validiert wird; ohne Schema-Version an der Instanz fehlt die Grundlage für Kompatibilitätsprüfung ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) und Snapshot-Pinning |
| C — Beliebige Plugins und Skripte als Typ- und Validierungslogik | Beliebig ausdrucksstarke Validierung und Typlogik | Kundenseitig ausführbarer Code ist durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen; der Publish-Schritt könnte Referenzen, Zyklen und erlaubte Ausdrucksfunktionen ([`LH-FA-01.a`](../../../spec/spezifikation.md#lh-fa-01a--schema-publish)) an Code nicht prüfen |
| **D — Validierte deklarative Metadaten mit unveränderlichen Snapshots** | Der Publish prüft Referenzen, Kardinalitäten, erlaubte Ausdrucksfunktionen, Zyklen und Kompatibilität, bevor ein Snapshot wirksam wird; der unveränderliche Snapshot ist lokal ladbar und in beiden Runtimes identisch pinnbar | Bestand mehrerer Schema-Versionen koexistiert, und jede inkompatible Änderung braucht eine geprüfte Migration ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)); die Typprüfung der Eigenschaften (`Map<String, TypedValue>`, [`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz)) geschieht zur Laufzeit gegen den Snapshot, nicht durch den Compiler |

## Konsequenzen

- Positiv: Objekttypen ändern sich ohne Anwendungsdeployment; der Snapshot ist lokal verfügbar, sodass kein Schreibzugriff einen Metadata Service aufrufen muss.
- Positiv: Jede Instanz und jede Auswertung ist auf eine Schema-Version zurückführbar; frühere Versionen bleiben reproduzierbar.
- Negativ: Mehrere Schema-Versionen koexistieren im Bestand; inkompatible Änderungen verlangen eine Kompatibilitätsprüfung vor der Aktivierung und einen Migrationsplan; ohne ihn wird die Veröffentlichung abgewiesen und der Bestand bleibt unverändert.
- Negativ: Typfehler in Metadaten zeigen sich beim Publish oder beim Schreiben (`SCHEMA_VALIDATION_FAILED`, [`SPEC-010`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder)), nicht beim Kompilieren; der Ausdrucksumfang von Validierungsregeln ist durch die Positivliste aus [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition) begrenzt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-001`: Objekttyp als Metadaten veröffentlichen und Objekt anlegen, ohne Änderung von Anwendungscode und ohne neues Deployment ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Regelpaket-Prüfung | Der Inhalt veröffentlichter Snapshots bleibt unverändert (Digest), der Lifecycle-Status wird nur vorwärts fortgeschrieben ([`SPEC-038`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make rule-package-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein Host Typdefinitionen und Snapshots je Mandant statt je Installation verlangt (Installationsgrenze, [`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)) und Versionierung oder Unveränderlichkeit dadurch je Mandant statt global verlangt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
