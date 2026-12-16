# Slice slice-481: Schema-Snapshots beim Neustart belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:**
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
Happy und Negative ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** SPEC-255 Nr. 2 bis 5, SPEC-256, SPEC-542 Anm. 10 und SPEC-545.

**Verantwortlich:** Codex (Zweig `slice-481`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Die eingebettete Referenzanwendung belegt die reproduzierbare Ableitung beim Neustart und eine reguläre
Initialisierung mit für sich gültigen, zum Altstand inkompatiblen Typen. Der Kompatibilitätsvergleich für ein
zusätzliches nullbares Feld und die unveränderten Altzeilen erhalten direkte Orakel.
Die beiden Fälle erfüllen Happy und Negative zu
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich).
Die Boundary-Kriterien sind bereits zugeordnet. Katalogtag E2E-030, weitere Komposition,
Schema-Migration und Produktänderungen liegen außerhalb des Prüfumfangs.

## 2. Definition of Done

- [ ] Zwei Release-Stände mit optionalem Feldzusatz liefern verschiedene Snapshot-Versionen, den vollständigen
      kompatiblen Felddiff und unveränderte kanonische Bytes. Der reguläre Neustart des alten Stands auf derselben
      Datenbank liefert dieselbe Version und einen leeren Vergleich.
- [ ] Der dritte, inkompatible Stand initialisiert regulär auf demselben installierten Altschema und liefert über den
      öffentlichen Schemaport seinen neuen Snapshot. Katalog, gespeichertes Objekt und Historie halten ihre Altwerte.
- [ ] Die echte eingebettete JUnit-Ablage verknüpft beide bestandenen Fälle mit genau zwei Matrixabgängen.
      Getrennte funktionale Gegenproben und die Reports aus Review und Verifikation sind in §7 verankert.
- [ ] `make gates`, `make stempel-check` und die bestehenden E2E-Targets auf dem Lieferstand sind grün.
- [ ] §7 hält die Registersichtung, den Steering-Loop-Eintrag und die Ausgänge aus §6 fest.
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

| Prüffall | Aufbau und Orakel |
|---|---|
| Happy | Drei Starts mit zwei Typständen. Erster und wiederholter Altstand verwenden dieselbe PostgreSQL-Datenbank. Der Schemaport liest Version und Feldform nach regulärem Start. Der kompatible Stand erweitert genau ein nullbares Feld. Versionen, vollständiger Vergleich und kanonische Vorher-/Nachher-Bytes sind geprüft. |
| Negative | Ein Alt-Schema mit einem normalen Objekt und seiner Historie bleibt installiert. Die Referenzanwendung startet einen dritten, gültig registrierbaren Stand mit einem neuen Pflichtfeld. Der Schemaport belegt die neue Versionskennung und der Vergleich den inkompatiblen Feldzusatz. Dritter Start und Stopp lassen Katalogform sowie alten Objekt- und Historienwert unverändert. |
| Quellen, Sensoren und Matrix | Ein neuer oder ergänzter Durchstich in `referenzanwendung/src/durchstich/` verwendet `installDerivedSchema`, `Basiskomposition` und die vorhandene Registrierung. Sensorindex und Beschreibung der eingebetteten E2E-Prüfung führen die Fallbindung. `make spec-abdeckung` verankert die beiden Test-Tags. |
| Gegenproben | Eine getrennte Prüfkopie beobachtet mindestens eine fachliche Abweichung je Kriterium. Eine falsch projizierte Startversion und ein nachträglich abweichender Altbestand lassen die jeweils zuständige Assertion fehlschlagen. |

## 4. Trigger

**Start** (`next` → `in-progress`): Happy und Negative stehen auf `main` unter „Ohne Nachweis“.
Der Komponentenabgleich weist freie Schreibpfade in den Durchstich-Quellen der Referenzanwendung aus.
Die bestehende PostgreSQL-Fixture und der gewöhnliche Schemaport stehen zur Verfügung.

- `in-progress` → `next`: Die Kriterien verlangen eine getrennte fachliche Fallgruppe außerhalb von §3.
- `in-progress` → `open`: Eine nicht vorhandene Produktfunktion oder eine konkurrierende Arbeit im selben Pfad
  verhindert die geplanten Orakel.

## 5. Closure-Trigger

Beide JUnit-Fälle auf dem technischen Lieferstand sind grün. Die Matrixdifferenz belegt genau die beiden Kriterien.
Vollgate und Stempelprüfung sind grün. Der Testdiff unter `referenzanwendung/` löst die beiden bestehenden
E2E-Pflichtläufe aus. Review, Verifikation und die in §7 verankerten Belege liegen vor.

## 6. Risiken und offene Punkte

- Ein bloßer Vergleich der registrierten Fixtures kann den Neustartpfad auslassen. Der Schemaport liest nach jedem
  abgeschlossenen Start. **Ausgang** · siehe §7.
- Ein unveränderter Katalog allein schließt eine Datenumschreibung nicht aus. Das Alt-Orakel liest Objekt und
  Historie über das alte Schema. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Die Lieferbelege, Rollenberichte, Registersichtung und Risikoausgänge werden vor dem Lifecycle-Move eingetragen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die Referenzanwendung
und ihre Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md).
Der Vergleich aller Änderungsarten trägt die bestehende Boundary-Zuordnung.
Die beiden neuen Falltags beobachten die in §3 beschriebenen Kriterien.

Alle berührten Sub-Areas sind GF.
