# Slice slice-261: Pseudonymtresor in PostgreSQL

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-236 · SPEC-256 Nr. 7 · SPEC-441`.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Tresor speichert gesiegelte Formen, Suchschlüssel und Referenzzähler im Tresorschema
und nimmt an der Transaktion der Mutation teil.

Klartextverarbeitung, Schlüsselerzeugung beim Betreiber und Regeln der Rückführungsfreigabe gehören ihren
jeweiligen Aufrufern.

## 2. Definition of Done

- [ ] Der Tresor hält Kontext, Suchschlüssel, Eindeutigkeit und Zahlengrenzen im produktiven PostgreSQL-Fall.
- [ ] Rollback und Scope-Abweisung greifen vor einem Zugriff auf andere Mandanten oder einem dauerhaften
      Schreiben.
- [ ] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [ ] Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` und Tresor-Vertragsfälle | neu / update | Produktiver Datenhaltungspfad und kontrastierende PostgreSQL-Fälle |

## 4. Trigger

**Start** (`next` → `in-progress`): Die Tresor-Schemaressource ist verfügbar und die separate Tresorrolle ist
in der Testumgebung eingerichtet.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Ein Scope-Fehler verrät, ob ein fremder Token existiert. Die Fälle beobachten den SQL-Zugriff und
  vergleichen die Abweisung. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
