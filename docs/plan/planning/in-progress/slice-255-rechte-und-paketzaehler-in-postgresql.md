# Slice slice-255: Rechte- und Paketzähler in PostgreSQL

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 6 · `SPEC-441` Nr. 3 · `SPEC-256` Nr. 1.

**Verantwortlich:** Codex (Implementer, Zweig `slice-255`).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** `CounterStore` speichert und sperrt Rechtezähler und Paket-Zähler im PostgreSQL-Adapter. Der Nachweis
beobachtet Zustand, Konflikt, Rollback und Vorrang der wartenden exklusiven Sperre in echten Transaktionen.

Die Nutzung des Rechtezählers durch die Kernmodule folgt an deren Schreibpfaden. Die Skalierungsmessung trägt
[slice-049](../open/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md), sobald der produktive Pfad den Zähler
verwendet.
Zeilensperren der Objekt- und Record-Speicher verbleiben bei deren Slices.

## 2. Definition of Done

- [ ] PostgreSQL hält `READ`, `SHARED`, `EXCLUSIVE` und `ADVANCE` je Mandant und fachlichem Zähler. Der Vergleich
      prüft den Stand vor der Erhöhung, und `eraseTenant` hält das Batch-Limit.
- [ ] PostgreSQL-Fälle mit getrennten Transaktionen belegen den Vorrang bei `EXCLUSIVE` und `ADVANCE`, den
      Wiedereintritt des Halters und unabhängige Sperren je Mandant, Paketkennung und Zählerart. Weitere Fälle
      belegen Konflikt und Rollback.
- [ ] `make gates` und die drei Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | neu | Produktiver `CounterStore` mit transaktionsgebundener Sperre und beiden Grundschema-Tabellen |
| PostgreSQL-Fälle im Durchstich | neu | SPEC-441 Nr. 3: Vergleich, konkurrierende Modi und haltender Wiederaufruf auf echter Datenbank |

Der Rechtezähler liegt in `blf_policy_revision`, Paket-Zähler in `blf_package_counter`. Der Adapter nimmt eine
transaktionsgebundene PostgreSQL-Advisory-Sperre je Mandant und Zählerschlüssel. Der Durchstich verwendet eine eigene
PostgreSQL-Datenbank mit dem aus der Grundschema-Ressource erzeugten DDL. Eine separate Verbindung beobachtet die
wartenden Sperren in `pg_locks`. Der Halter fragt erneut an, bevor er freigibt. `EXCLUSIVE` und `ADVANCE` erhalten
vor der späteren geteilten Anfrage den Vortritt. Ein Löschbatch verlangt ein positives Limit, damit der
Rückgabewert 0 einen ausgeschöpften Löschlauf bezeichnet (SPEC-301 Nr. 5 b)).

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet, Port und Grundschema-Ressource liegen auf `main`.
Der Slice arbeitet in einem getrennten Klon.

- `in-progress` → `next`: Der Vorrang benötigt einen weiteren eigenständigen Sperrmechanismus außerhalb des Ports.
- `in-progress` → `open`: Eine beobachtete PostgreSQL-Grenze verhindert den nach SPEC-441 verlangten Vorrang.

## 5. Closure-Trigger

Vertrags- und Konkurrenzfälle auf PostgreSQL bestehen, ihre Gegenproben und der Lerneintrag sind verifiziert.

## 6. Risiken und offene Punkte

- Eine Probe, die nur die Startreihenfolge ihrer Threads beobachtet, belegt keinen Vorrang am wartenden Lock.
  Der Datenbankfall beobachtet die wartende Sperre vor dem Start des späteren Aufrufs. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trägt die Konkurrenz-Gegenprobe.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
