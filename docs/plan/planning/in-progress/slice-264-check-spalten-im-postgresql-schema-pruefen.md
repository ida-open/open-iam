# Slice slice-264: CHECK-Ausdrücke im PostgreSQL-Adapter erzeugen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

**Berührte Spec-Stellen:** `SPEC-254` Nr. 3 · `SPEC-256` Nr. 1, 6 und 10 · `SPEC-446` Nr. 2 ·
`SPEC-470` Nr. 3 c), Nr. 5 a) und Nr. 9.

**Verantwortlich:** Codex (Zweig slice-264).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Die PostgreSQL-Schemaableitung liest Tabellenressourcen nach dem dialektfreien Quellenprofil.
Die ausgegebene Schemadatei führt die aus Snapshots und typisierten Adaptervorgaben erzeugten CHECK-Ausdrücke.
Der Befund F-1 aus dem unabhängigen Review von `slice-251` ist der Auslöser.

Die Prüfung der tatsächlich eingerichteten Datenbankstruktur liegt bei der Anwendung (SPEC-297).

## 2. Definition of Done

- [x] Der gemeinsame Ressourcenleser weist CHECK-Einträge mit Ressourcen-, Tabellen- und Constraint-Anker ab.
      Die Ableitung gibt bei einer ungültigen Ressource keine Datei und keinen Digest aus. Die Registrierung
      der RecordStore-Installationstabellen nimmt die Ressource ebenfalls nicht an.
- [x] Der PostgreSQL-Adapter erzeugt den ENUM-CHECK und die Regel `singleton = TRUE` des Installationskopfs
      aus typisierten Vorgaben. Datentyp und Spaltenzugehörigkeit sind geprüft. Namen und kanonische Bytes
      der beiden bisherigen Formen bleiben gleich. Die Ableitung läuft auf beiden gepinnten JDKs offline.
- [x] Der PostgreSQL-Durchstich wendet die ausgegebene Datei über den vorhandenen d-migrate-Pfad an.
      PostgreSQL nimmt je einen zulässigen Wert an und weist einen Wert außerhalb der ENUM-Liste sowie
      `singleton = FALSE` ab. Der Adapter meldet weiterhin den Constraint-Namen einer Schreibverletzung.
- [x] Alle Gates und Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag, Beobachtung und Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Spezifikation und Folge-ADR | update / neu | Quellenprofil und Adapterausgabe festlegen |
| `blf-persistence-postgresql` | update | YAML-Eingangsgrenze, typisierte CHECKs und PostgreSQL-Rendering |
| Tests, Durchstich und Sensorbindung | update | Eingangsgrenze und wirksame Ausgabeformen gegen PostgreSQL belegen |
| Laufzeit- und Build-Eingänge des Parser-Prototyps | entfernen | Die Ableitung verarbeitet keinen eingelesenen SQL-Ausdruck |

Die Adapter-Basisressource führt die vorhandenen Spalten des Installationskopfs. Der Adapter ergänzt den
benannten CHECK durch eine typisierte Boolean-Regel. Der Enum-CHECK nutzt die validierte Liste des Snapshots.
Der Renderer bildet allein diese typisierten Vorgaben auf die kanonische `expression` ab.
Die Regression prüft beide Ausgabeformen und den bestehenden Digest. Die Eingangsgegenprobe nutzt bewusst
auch einen fachlich und syntaktisch gültigen SQL-Ausdruck als unzulässigen Ressourceninhalt.

## 4. Trigger

Die Welle ist eröffnet und der Ableitungspfad aus `slice-251` liegt auf `main`. Die Neuplanung des aktiven
Slice verwendet die fortgeschriebene Spezifikation und
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

- `in-progress` → `next`: Ein ausgeliefertes Modul benötigt einen eigenen portablen Constraint-Typ.
- `in-progress` → `open`: Eine veröffentlichte Modulressource setzt den bisherigen Eingangsvertrag voraus
  und ihr Migrationsweg ist ungeklärt.

## 5. Closure-Trigger

Die Ressourcenabweisung, die beiden kanonischen Ausgabeformen und die reale CHECK-Wirkung sind unabhängig
verifiziert. Lerneintrag und Entscheidung liegen vor.

## 6. Risiken und offene Punkte

- Ein Umweg übernimmt einen gelesenen SQL-Ausdruck. Der legitime Ausdruck als negative YAML-Fixture hält
  genau diese Grenze. **Ausgang:** entfallen.
  Die Gegenprobe ohne Quellenprüfung nimmt den CHECK fälschlich an und wird rot.
- Die Boolean-Regel des Installationskopfs fehlt nach der typisierten Ergänzung. Rohkatalog und der Versuch
  mit `FALSE` prüfen Name und Wirkung. **Ausgang:** entfallen.
  Der Katalog enthält die benannte Regel. TRUE ist zulässig und FALSE ergibt SQLSTATE 23514.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Aufnahme weist SQL-CHECK-Einträge an allen Ressourceneingängen ab. Der Adapter
  rendert ENUM und den Installationskopf aus typisierten Regeln. Die kanonische Ausgabe beider Formen ist
  bytegleich.
- **Was ging anders als geplant:** Die Architekturentscheidung beschränkte die Kapitel zu SQL auf die
  Adapterausgabe. Die Datenbankprobe beobachtet die TRUE-Regel zusätzlich im PostgreSQL-Katalog.
- **Steering-Loop-Eintrag:** Die negative YAML-Probe verwendet syntaktisch zulässiges SQL. Die Datenbankprobe prüft
  gültige Werte und benennt die Constraint-Verletzungen für beide Formen unabhängig.
- **Beobachtungs-Register:** BEO-ALL/tragende-stelle-ohne-fall für Ressourcenaufnahme und Boolean-Regel gesichtet.
- **Folge-Slices:** Weitere Adapter können dieselben Modulressourcen für ihre eigene Ausgabe verwenden.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-264-adaptergrenze.md) ·
  [Verifikation des Hauptstands](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
Spaltenbindung und die Eingangsgrenze.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
