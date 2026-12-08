# Slice slice-258: Outbox im produktiven PostgreSQL-Adapter vervollständigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

**Berührte Spec-Stellen:** `SPEC-402 Nr. 3 · SPEC-441 Nr. 5 und Nr. 9`.

**Verantwortlich:** Codex (Zweig slice-258).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Outboxspeicher liefert die offenen Lese- und Schreiboperationen und hält den
Unterschied zwischen Bearbeitung und Versand fest.

Zustellung durch einen Broker und Aufrufpfade der Worker gehören in ihre Wellen. Dieser Slice belegt den
Speicher.

## 2. Definition of Done

- [x] Die offenen Operationen einschließlich `markHandled`, `markSent` und `purgeSent` laufen gegen PostgreSQL.
      Nach Versand bleiben die nach SPEC-402 erforderlichen Daten erhalten.
- [x] Vertragsfälle belegen unbekannte Kennungen, Wiederholung, Reihenfolge und Tenant-Geltungsraum.
- [x] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` und Outbox-Vertragsfälle | update | Produktiver Datenhaltungspfad und PostgreSQL-Fälle nach `SPEC-402 Nr. 3 · SPEC-441 Nr. 5 und Nr. 9` |
| `postgresql-base.yaml` und `durchstich.sql` | update | Abgeleitetes Grundschema und vorhandene Outbox-Daten für denselben Port anbinden |
| `harness/README.md` | update | Bindung des Datenbank-Durchstichs für Outbox und Anschluss an die Komposition |

Der Outboxspeicher schreibt in das abgeleitete Grundschema Nutzbytes als Base64url. Header, Trace-Kontext und
Urheber stehen als kanonisch kodierte JSON-Dokumente in Textspalten. So bleiben auch Escape-Sequenzen für U+0000
als JSON-Text erhalten. Der Durchstich mit älterem Schema erhält `bytea` und liest vorhandene Text-Header und
Urheber. Vorhandene JSONB-Urheber und daraus migrierte Textwerte werden vor der Prüfung des strikten Codecs in
seine Textform gebracht. Beide Schemata halten den Nanosekundenrest getrennt von der Mikrosekunde. Für vorhandene
Zeitpunkte bedeutet fehlender Rest 0. Der PostgreSQL-Adapter erzeugt die benannten CHECKs für die drei Restspalten
aus typisierten BIGINT-Bereichsregeln. Die Ausgabe behält die Grenzen 0 und 999 einschließlich. Der Durchstich
prüft beide Grenzen und PostgreSQL-Abweisungen je Spalte. Die Seitengrenze verwendet ein exklusives Tupel aus Zeit
und den
vorzeichenlosen UUID-Bytes. `purgeSent` vergleicht den Versandzeitpunkt inklusiv und fordert eine positive
Batch-Größe. `markHandled` setzt den Bearbeitungszeitpunkt einmal für eine offene Zeile. `markSent` setzt den
Versandzeitpunkt einmal und löscht Nutzinhalt und beide Felder des Bearbeitungszeitpunkts in demselben `UPDATE`.
Der Durchstich führt die Outbox-Vertragsfälle auf dem abgeleiteten Grundschema und prüft beide Reihenfolgen von
Bearbeitung und Versand, Zeitgrenzen innerhalb einer Mikrosekunde sowie vorhandene Zeilen beider Layouts.

## 4. Trigger

**Start** (`next` → `in-progress`): Die produktive Grundschema-Ressource und die Transaktionsumgebung liegen auf
`main`.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Ein erfolgreicher Statuswechsel löscht den Digest oder die Urheber. Pflichtfälle prüfen den Datensatz vor und
  nach Versand. **Ausgang:** entfallen.
  Die PostgreSQL-Pflichtfälle lesen den Digest und dieselben Urheber vor und nach Versand.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der PostgreSQL-Pfad liefert ausstehende und noch nicht bearbeitete Nachrichten in
  Vertragsreihenfolge. Versand erhält Digest und Urheber und entfernt die Zustelldaten sowie beide
  Bearbeitungsfelder.
- **Was ging anders als geplant:** Die Nachschau trennte die Speicherform für kanonische JSON-Dokumente von
  strukturiert abgefragten Werten. Die Bereichsregeln für Submikrosekunden stammen aus typisierten Adaptervorgaben.
- **Steering-Loop-Eintrag:** Ein Statuswechsel braucht Rohwertorakel vor und nach Versand. Die Bereichsprobe
  verwendet die tatsächlich abgeleitete und installierte Schemadatei.
- **Beobachtungs-Register:** BEO-ALL/szenario-der-nachweisliste-ohne-fall und BEO-ALL/tragende-stelle-ohne-fall
  gesichtet.
- **Folge-Slices:** Die Aufrufer übernehmen die gebauten Postgres-Outbox-Operationen in ihren produktiven
  Lieferpfaden.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-258-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-wave-003-outbox-neuberechnung-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
