# Slice slice-319: Portable Ausgangswerte für Neuberechnungsvermerke speichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-001 · SPEC-386 · SPEC-441.

**Verantwortlich:** Codex (Zweig `slice-319`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Neuberechnungsvermerke speichern den letzten bestimmten Objektwert nach SPEC-386 Nr. 9 a.
Der Aufrufer liest ihn mit demselben Typ und Wert aus der persistenten Zeile.

**Abgrenzung**

- Die Rechteprüfung, Pfadvorschau und Bedingungen für die Aufhebung eines Vermerks gehören
  zu [Slice 291](../next/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).
  Der portable Ausgangswert ist dessen Speichervoraussetzung.
- Die PostgreSQL-Tabelle enthält bereits die Spalte für den Ausgangswert. Der Slice ergänzt die
  strukturierte Kodierung und den Speichereinstieg.

## 2. Definition of Done

- [ ] Der Blockspeicher liefert bestimmte Ausgangswerte als `ObjectValue`. Darstellbare Skalaraufrufe und
      Altzeilen behalten ihre bisherigen Formen. SQL-NULL und pseudonymisierte Bestandsformen bleiben lesbar.
      Ein Wert außerhalb der alten Skalarform wird am alten Leseeinstieg ausdrücklich abgewiesen.
- [ ] PostgreSQL prüft Einfügen, Lesen, Compare-and-Set, Blättern und Entfernen für die
      zusätzlichen Wertformen. Die Probe belegt fehlerfreies Lesen historischer Zeilen und
      Wertgleichheit für zwei zulässige Darstellungen desselben Dezimalwerts.
- [ ] Die aktiven Blockleser für Ausgangswerte und reine Metadaten verarbeiten den vollständigen Vermerk.
      Der produktive Löschpfad entfernt ihn auch für portable Werte innerhalb der aufrufenden Transaktion.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und Verifikation unter `docs/reviews/` verankert.
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` | Update | Additiver Port für portable Vermerke und Cursor. Der skalare Port behält seine JVM-Signaturen. |
| PostgreSQL-Blockspeicher | Update | Gemeinsame SQL-Operationen sowie disjunkte Legacy- und portable Form im vorhandenen Feld. |
| Scheduler und Erstberechnungsprüfung | Update | Der Objekt-Löschpfad und die Präsenzprüfung erfassen portable Vermerke. |
| PostgreSQL-Durchstich | Update | Werte und Legacy-Lesbarkeit, mandantengebundenes CAS, Keyset und Rollback. |
| Produktiver Objekt-Löschdurchstich | Update | Ein portabler Vermerk bleibt beim Rollback und entfällt mit dem Objekt. |

Der neue Port hält Schlüssel, Version und Transaktionskontext der bisherigen Operationen. Die JSON-Kodierung
unterscheidet Altformen und getaggte portable Werte. SQL-NULL bezeichnet einen fehlenden Ausgangswert.
Die Altform erhält auf nicht darstellbaren Werten einen ausdrücklichen Fehler. Der produktive
Scheduler und die Erstberechnungsprüfung nutzen die portable Sicht, wenn der Adapter sie bereitstellt.

Die Fälle prüfen einen ungültigen Formtag, eine unbestimmte Eingabe, einen Scope-Fehler, einen veralteten
Schreibstand, die Seite hinter einem gelöschten Schlüssel und das Mengenlimit bei der Mandantenbereinigung.
Rechtewirkung und Aufhebung eines Vermerks gehören zum Folge-Slice aus §1.

## 4. Trigger

**Start** (`next` → `in-progress`): Der bestehende PostgreSQL-Blockspeicher und seine Vertragsfälle
sind in der Kernwelle verfügbar.

**Rückführungen**

- `in-progress` → `next`: Die Kodierung erfordert einen getrennten Speicherwechsel.
- `in-progress` → `open`: Eine vorhandene Blockform lässt sich nicht zuverlässig lesen und prüfen.

## 5. Closure-Trigger

Portabler Blockspeicher und PostgreSQL-Nachweis liegen auf `main`. Vollgate, unabhängiger Review
und Verifikation bestehen. §7 hält den Lerneintrag und die Folgebeziehung zu Slice 291 fest.

## 6. Risiken und offene Punkte

- Ein Leser könnte einen gespeicherten Wert, dessen Form er nicht kennt, als fehlenden Wert behandeln.
  **Ausgang:** bei Closure.
- Eine gespeicherte Dezimalform könnte beim Lesen eine andere Vergleichssemantik erhalten.
  **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slice:** [Slice 291](../next/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern und seiner Persistenzbindung.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.
Der bestehende skalare Blockvertrag trägt erst einen Teil der spezifizierten Objektwertformen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
