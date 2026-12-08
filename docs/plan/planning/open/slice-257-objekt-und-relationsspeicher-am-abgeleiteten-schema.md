# Slice slice-257: Objekt- und Relationsspeicher am abgeleiteten Schema

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-253 Nr. 10 d) · SPEC-256 · SPEC-441 Nr. 4 und Nr. 9`.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Objekt- und Relationsports speichern und lesen ihre Instanzen im nach SPEC-256 abgeleiteten Schema.
Implizite und explizite Schreibwege für verwaltete Typen und Relationen halten die Grenze aus SPEC-253.

Der Recordspeicher und das Speichern von FIFO-Aufträgen liegen in den jeweiligen Speicherschnitten.

## 2. Definition of Done

- [ ] Der produktive Speicher belegt `typeOf`, `pageByValue`, `removeForms`, Gleichheitsformen, Löschprotokoll
      und `eraseTenant` mit dem abgeleiteten Schema.
- [ ] Objekt- und Relationsoperationen liefern die spezifizierten Fehler für Eindeutigkeits- und
      Fremdschlüsselverletzungen. `SEC-103` (a) weist verwaltete Änderungen über die Objekt- und Relationsports
      ab.
- [ ] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql`, `blf-engine`, Datenbank- und Portfälle | update | Produktiver Datenhaltungspfad und kontrastierende PostgreSQL-Fälle nach `SPEC-253 Nr. 10 d) · SPEC-256 · SPEC-441 Nr. 4 und Nr. 9` |

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-251` ist abgeschlossen. Die Werte- und Sperrgrundlage aus `slice-059`
liegt auf `main`.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Ein Test liest nur das handgeschriebene Durchstichschema. Der Nachweis setzt die abgeleiteten Bytes als Schema
  ein. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
