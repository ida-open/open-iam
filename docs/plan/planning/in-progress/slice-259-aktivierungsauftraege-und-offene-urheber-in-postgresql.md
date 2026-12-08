# Slice slice-259: Aktivierungsaufträge, offene Urheber und Vermerke in PostgreSQL

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-386 Nr. 8 und Nr. 9 · SPEC-441 Nr. 6 · SPEC-489`.

**Verantwortlich:** Codex (Zweig slice-259).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Adapter speichert Aktivierungsaufträge, offene Urheber und Vermerke nach dem Vertrag
des Neuberechnungsspeichers.

Der Kern berechnet Werte und entscheidet über Aufträge in Wave 004. Dieser Slice liefert den gespeicherten
Stand.

## 2. Definition of Done

- [ ] Aktivierungsaufträge, offene Urheber und Vermerke sind am produktiven Adapter vollständig lesbar und
      schreibbar.
- [ ] Die produktiven Fälle halten Ordnung, Schlüssel, Versionskonflikte und Mandantengrenze fest.
- [ ] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresRecalculationStore` und PostgreSQL-Fälle | update | Produktiver Datenhaltungspfad nach `SPEC-386 Nr. 8 und Nr. 9 · SPEC-441 Nr. 6 · SPEC-489` |
| `postgresql-base.yaml` und `durchstich.sql` | update | Aktivierungsaufträge, offene Urheber und Vermerke auf dem abgeleiteten und dem vorhandenen Schema |
| `harness/README.md` | update | Sensor-Bindung für die Vertragsfälle des produktiven Speichers |

Der Datenbanknachweis führt Auftragsversionen und Lease-Grenzen, die Schlüsseldimensionen der Eingaben,
Seitengrenzen der Vermerke und die vollständige Beseitigung der Mandantendaten in Batches. Er prüft die
Weiterverwendung vorhandener Auftragsdaten und die kanonische Rückgabe der Urheber aus PostgreSQL.

## 4. Trigger

**Start** (`next` → `in-progress`): Die produktive Grundschema-Ressource und die Transaktionsumgebung liegen auf
`main`.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Eine Eingabe mit fehlenden Dimensionen kollidiert mit einer anderen Eingabe. Die Probe belegt unabhängige
  Schlüssel und die Wiederholung. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
