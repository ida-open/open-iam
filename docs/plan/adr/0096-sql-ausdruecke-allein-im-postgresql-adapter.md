# ADR-0096: SQL-Ausdrücke im jeweiligen Persistenzadapter erzeugen

**Status:** Accepted

**Datum:** 2026-12-08

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md).
Die Ablösung betrifft die Aufnahme von CHECK-Ausdrücken
in Teilentscheidung 4. §Umfang der Ablösung nennt die betroffene Zusage.

**Bezug:**
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0028](0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0034](0034-migrationsschritt-generator-d-migrate.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md).

**Schärft:**
[`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung) Nr. 3,
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 1 und 10,
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 2,
[`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) Nr. 5 a) und 9.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Die Ressourcen der Fachmodule beschreiben Tabellen ihrer Datensätze. Die bisherige Ressourcenaufnahme
erlaubt ihnen, in `constraints` einen SQL-Ausdruck des Adapters zu liefern. Die Spezifikation prüft die
Tabellenzuordnung der erwähnten Spalten. Der Prototyp in Slice 264 fügt dafür einen PostgreSQL-Parser hinzu.
Die neue Produktgrenze ordnet SQL-Ausdrücke dem PostgreSQL-Adapter zu. Im produktiven Modulbestand
nutzt keine veröffentlichte Fachmodulressource die bisherige Zusage für freie CHECK-Ausdrücke. Der
Adapter enthält im Grundschema einen eigenen Ausdruck für die einzige Kopfzeile der Installationskette.

## Entscheidung

Wir wählen **dialektfreie Schemaressourcen und im Adapter erzeugte CHECK-Ausdrücke für die veröffentlichte
Schemadatei**. Ein eigener Oracle-Adapter kann dieselben Fachmodulressourcen und Typsnapshots verwenden.
Er leitet daraus die Schemadatei für seinen Dialekt ab. Jede Anwendung verwendet die Ausgabe ihres Adapters.

- Der Quellenleser akzeptiert Tabellen, Spalten, Primärschlüssel, Indizes und Fremdschlüssel nach
  SPEC-470. Einträge der Art `check` sind an allen Ressourceneingängen ungültig. Eine ungültige
  Quelle beendet die Ableitung mit Ressourcen-, Tabellen- und Constraint-Anker.
- Der PostgreSQL-Adapter erzeugt aus validierten ENUM-Wertelisten und eigenen typisierten
  Regeln die CHECKs der Ausgabedatei. Für den Installationskopf ist die Regel die Gleichheit
  der eigenen Boolean-Spalte mit `TRUE`. Vor der Ausgabe prüft der Adapter Typ und
  Zugehörigkeit der Spalte zur Tabelle.
- Die ausgegebene Schemadatei behält Format `1.0`, die bisherigen Constraint-Namen und die
  kanonische Schreibweise. d-migrate verarbeitet weiterhin die erzeugten CHECK-Ausdrücke.
  Die Ableitung läuft offline. Die Anwendung verantwortet Migrationswerkzeug und DDL.

### Umfang der Ablösung

Teilentscheidung 4 von ADR-0028 sagt, dass Ressourcen und Ausgabedatei dasselbe Schemaformat tragen.
Die Ressourceneingänge akzeptieren jetzt das eingeschränkte Quellenprofil dieses Formats. Die Zusage,
dialektspezifische CHECK-Ausdrücke aus Grundschema-Ressourcen zu übernehmen, wird dadurch abgelöst.
Die ENUM-Abbildung aus Teilentscheidung 2, die Ausgabeform sowie der Digest-Vertrag aus SPEC-256 Nr. 6 gelten weiter.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Freie Ausdrücke mit festem Parser übernehmen | Nimmt Ressourcen der bisherigen Form auf. | SQL wird Teil des Fachmodulvertrags. Parser, Laufzeit und Grammatikpin tragen diese Zusage. |
| **B — Dialektfreie Ressourcen und typisierte Adapter-CHECKs** | Erhält die tatsächlich verwendeten Constraints und die kanonische Ausgabe. | Neue fachliche Constraints brauchen eine ausdrückliche Zuordnung. |
| C — Portables CHECK-Vokabular in Ressourcen | Fachmodule können modellierte Regeln deklarieren. | Neues Formatvokabular und zusätzlicher Vertrag ohne Bedarf im aktuellen Modulbestand. |

## Konsequenzen

- Die Fachmodule deklarieren Datenstrukturen und die Ableitung hält die bestehende Adapter-Datenbankwirkung.
- Ein bislang akzeptierter freier CHECK ist am Ressourceneingang ungültig. Ein unbekannter externer
  Verbraucher dieses Eingangsvertrags löst eine Kompatibilitätsprüfung aus.
- Der Durchstich belegt, dass die unveränderte Ausgabe vom vorhandenen Migrationsweg verarbeitet wird.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Schemaableitung | Weist einen gültigen SQL-Ausdruck in einer Ressource zurück und hält die kanonischen Adapter-CHECKs. | `make test` |
| PostgreSQL-Katalog und Schreibprobe | Der erzeugte ENUM-CHECK und die Regel der Installationskette halten unter dem vorgesehenen Datenbanklauf. | `make durchstich` |

## Re-Evaluierungs-Trigger

Ein produktives Fachmodul braucht eine Datenbankregel, die sich mit Primärschlüssel, Fremdschlüssel,
Eindeutigkeit oder dem bestehenden Adaptermodell sachlich nicht ausdrücken lässt. Vor ihrer Einführung
wird ein portabler Begriff oder eine zusätzliche Adapterregel entschieden.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-08 | Proposed | `slice-264` |
| 2026-12-08 | Accepted durch den Betreiber | [Review](../../reviews/2026-12-08-slice-264-adaptergrenze.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
