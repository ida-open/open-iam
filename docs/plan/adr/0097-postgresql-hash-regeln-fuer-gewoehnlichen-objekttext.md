# ADR-0097: Neutralen Objekttext durch d-migrate in PostgreSQL abbilden

**Status:** Accepted

**Datum:** 2026-12-08

**Autor:** Codex

**Bezug:** [LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-34](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0096](0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

**Schärft:** [SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[SPEC-254](../../../spec/specification.md#spec-254--datentypen-und-typabbildung),
[SPEC-256](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[SPEC-470](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Gewöhnlicher Objekttext soll in PostgreSQL einschließlich U+0000 auf demselben
portablen Typ erhalten bleiben. Die vorhandenen `text`- und `varchar`-Spalten
tragen das Nullzeichen nicht. Eine verlustfreie JSONB-Abbildung allein reicht
für indizierte Werte noch nicht aus. Die physische B-Baum-Grenze hängt von
der Länge des gespeicherten Schlüssels ab. Die PostgreSQL-19-Gegenprobe zeigt
schlecht komprimierbare Texte von 2685 bis 2692 Bytes, die sich am alten
Textindex einfügen lassen und am neuen JSONB-B-Baum scheitern.
Der Betreiber hat die verlustfreie Abbildung unter Erhalt der portablen Textdomäne bestätigt.
Der Trigger aus ADR-0096 betrifft die zusätzliche Datenbankregel für Gleichheit und Eindeutigkeit.

## Entscheidung

Der Betreiber wählt **Option D: d-migrate um die PostgreSQL-Regeln erweitern**.
Der PostgreSQL-Adapter leitet aus der Registry eine neutrale YAML-Schemadatei ab. Sie beschreibt
für `@Indexed` die fachliche Gleichheitssuche und für `@Unique` die exakte Eindeutigkeit je Mandant.
Die Beschreibung des Typwechsels legt neutral fest, dass vorhandener Text als JSON-String
übernommen wird. Der d-migrate-Zieltreiber liest diese Eingaben und erzeugt die vollständige
PostgreSQL-DDL für Anlage und Umstieg einschließlich der beiden Regeln. Er bestimmt deren
dialektspezifische Ausdrücke und Indexmethode. Die bestehende CHECK-Ableitung nach ADR-0096
und die PostgreSQL-Laufzeitabfragen bleiben im Adapter. Die Anwendung führt die erzeugte DDL
vor der Adapterbindung aus.

Diese Variante setzt zwei Fähigkeiten in d-migrate voraus:

- **Gleichheit und Eindeutigkeit für lange Werte.** Die neutrale Deklaration muss die genaue
  Wertgleichheit für das Paar aus Mandant und Attribut bezeichnen. Die PostgreSQL-Ausgabe muss
  auch lange Werte, gleiche Hashes verschiedener Werte, gleichzeitige Duplikate und SQL-NULL
  mit der festgelegten Semantik behandeln. [d-migrate #93](https://github.com/pt9912/d-migrate/issues/93)
- **Werttreue Typmigration.** Ein gebundener, deklarativer Übergang von `TEXT` oder
  `VARCHAR(n)` soll den vorhandenen Wert als JSON-String übernehmen und SQL-NULL erhalten.
  Die Anwendung bindet das Upgrade an den physischen Ausgangs- und Zielstand.
  [d-migrate #94](https://github.com/pt9912/d-migrate/issues/94)

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — JSONB mit direktem B-Baum | Die neutrale Datei beschreibt Spalte und Index. | Der Index weist auch zuvor speicherbare Werte ab. |
| B — Kurzer Suchdigest mit transaktionaler Adapterprüfung | Normale Spaltenindizes genügen im neutralen Schema. | Der Konkurrenzschutz hängt an jeder schreibenden Adapteroperation. |
| C — Hash-Regeln und Wertüberführung durch einen ergänzenden Referenz-Renderer | Der isolierte PostgreSQL-Lauf belegt exakte Gleichheit, Altwertübergang und Rollback. | Die Referenz müsste d-migrate um eine PostgreSQL-spezifische Schemabeilage und einen zweiten DDL-Erzeuger ergänzen. |
| **D — d-migrate um die PostgreSQL-Regeln erweitern (gewählt)** | Die neutrale Deklaration bleibt die Eingabe für den vollständigen PostgreSQL-DDL-Lauf. | Die zwei benötigten Fähigkeiten fehlen in d-migrate 1.17.0. |

## Konsequenzen

- Die fachliche Textdomäne, `@Size`, die Mandantentrennung und die exakte Eindeutigkeit gelten auch nach dem Umstieg.
- Eine isolierte PostgreSQL-19-Probe zeigt, dass native Hash-Exclusion den vollständigen Wert nachprüft.
  Das ist ein Machbarkeitsnachweis für den Zieldialekt. Die neutrale Deklaration schreibt die Methode nicht vor.
- Der bisherige d-migrate-Pin bleibt bis zum Nachweis einer geeigneten Version maßgeblich. Slice 270 prüft
  Neuaufbau und Upgrade mit der aktualisierten Version nach dem festgelegten Pin-Verfahren.
- Der Anwender erhält eine neutrale Schemadatei. Dialektspezifische DDL entsteht im Zieltreiber
  des Migrationswerkzeugs. Der Framework-Adapter führt in der Laufzeit keine DDL aus.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| PostgreSQL-Durchstich | Lange Altwerte, Kollisionen und parallele Duplikate werden mit vollständiger Wertgleichheit geprüft. | `make durchstich` |
| Anwendungsmigration | d-migrate erzeugt aus neutraler Eingabe einen gleichwertigen PostgreSQL-Katalog für Neuaufbau und Upgrade. | `make durchstich` |
| Rollback-Sonde | Ein absichtlich fehlgeschlagenes Upgrade erhält Ausgangsschema und vorhandene Werte. | `make durchstich` |

## Re-Evaluierungs-Trigger

Ein d-migrate-Release führt beide neutralen Fähigkeiten ein oder ein Zieltreiber kann die deklarierte
Gleichheit bei langen Werten nicht exakt erhalten. Die Referenz prüft den vollständigen Ablauf mit
dem dann gepinnten Release und den vorhandenen Altwerten. Für den Wechsel des Werkzeug-Pins gilt SPEC-282 Nr. 2.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-08 | Proposed. Die isolierte PostgreSQL-Probe belegt die Machbarkeit. | [Nachreview](../../reviews/2026-12-08-slice-270-spec-r3.md) |
| 2026-12-08 | Der Betreiber wählt Option D. | [Gleichheit](https://github.com/pt9912/d-migrate/issues/93), [Wertmigration](https://github.com/pt9912/d-migrate/issues/94) |
| 2026-12-08 | Accepted nach unabhängiger Nachschau. | [Nachschau zu Option D](../../reviews/2026-12-08-adr-0097-option-d-nachschau.md) |
