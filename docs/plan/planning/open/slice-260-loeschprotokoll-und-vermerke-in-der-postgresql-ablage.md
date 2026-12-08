# Slice slice-260: Löschprotokoll und Vermerke in der PostgreSQL-Ablage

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
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-411`.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die PostgreSQL-Ablage speichert Löschprotokoll und dauerhafte Vermerke außerhalb der primären
Datenhaltung. Die Datenbankfälle prüfen Idempotenz, Byteordnung über Seitengrenzen und das physische
Fortbestehen des endgültigen Freigabevermerks.

Der führende Restore- und Freigabeablauf liegt bei seinen Aufrufern. Der Adapter liefert dafür die persistente
Ablage.

## 2. Definition of Done

- [ ] Beide Ports speichern erfolgreich erst nach Commit der Ablage und lesen die dokumentierte Ordnung über
      Seitengrenzen.
- [ ] Fälle belegen Wiederholung, Löschprotokoll ohne Objektkennung und Fortbestehen des endgültigen
      Freigabevermerks nach erneutem Verbindungsaufbau.
- [ ] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [ ] Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-archive-postgresql` und Ablage-Vertragsfälle | neu / update | Produktiver Datenhaltungspfad und kontrastierende PostgreSQL-Fälle |

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet und die separate, digestgepinnt ausführbare
PostgreSQL-Testumgebung ist vorhanden.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Die Sortierung des Servers hängt an der Locale. Eine Gegenprobe über Seiten unterscheidet Zeichen- und
  Byteordnung. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
