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
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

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

- [ ] Die offenen Operationen einschließlich `markHandled`, `markSent` und `purgeSent` laufen gegen PostgreSQL.
      Nach Versand bleiben die nach SPEC-402 erforderlichen Daten erhalten.
- [ ] Vertragsfälle belegen unbekannte Kennungen, Wiederholung, Reihenfolge und Tenant-Geltungsraum.
- [ ] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` und Outbox-Vertragsfälle | update | Produktiver Datenhaltungspfad und PostgreSQL-Fälle nach `SPEC-402 Nr. 3 · SPEC-441 Nr. 5 und Nr. 9` |
| `postgresql-base.yaml` und `durchstich.sql` | update | Abgeleitetes Grundschema und vorhandene Outbox-Daten für denselben Port anbinden |
| `harness/README.md` | update | Bindung des Datenbank-Durchstichs für Outbox und Anschluss an die Komposition |

Die Seitengrenze ordnet nach Ereigniszeit und den vorzeichenlosen Bytes der Ereigniskennung. Der Löschvergleich
schließt den Zeitpunkt `sentUntil` ein. Die Datenbankfälle prüfen auch Zeitpunkte innerhalb einer Mikrosekunde.
Der Versand entfernt die Nutzinhalte atomar und lässt die für `trace` zugesagten Felder stehen.

## 4. Trigger

**Start** (`next` → `in-progress`): Die produktive Grundschema-Ressource und die Transaktionsumgebung liegen auf
`main`.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Ein erfolgreicher Statuswechsel löscht den Digest oder die Urheber. Pflichtfälle prüfen den Datensatz vor und
  nach Versand. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
