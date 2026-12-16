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

- [x] Zwei Release-Stände mit optionalem Feldzusatz liefern verschiedene Snapshot-Versionen, den vollständigen
      kompatiblen Felddiff und unveränderte kanonische Bytes. Der reguläre Neustart des alten Stands auf derselben
      Datenbank liefert dieselbe Version und einen leeren Vergleich.
- [x] Der dritte, inkompatible Stand initialisiert regulär auf demselben installierten Altschema und liefert über den
      öffentlichen Schemaport seinen neuen Snapshot. Katalog, gespeichertes Objekt und Historie halten ihre Altwerte.
- [x] Die echte eingebettete JUnit-Ablage verknüpft beide bestandenen Fälle mit genau zwei Matrixabgängen.
      Getrennte funktionale Gegenproben und die Reports aus Review und Verifikation sind in §7 verankert.
- [x] `make gates`, `make stempel-check` und die bestehenden E2E-Targets auf dem Lieferstand sind grün.
- [x] §7 hält die Registersichtung, den Steering-Loop-Eintrag und die Ausgänge aus §6 fest.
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

Der kompatible Stand erweitert die Typdeklaration um ein nullbares Feld. Am öffentlichen Schemaport
gelesene Snapshots liefern verschiedene Versionen. Der vollständige Vergleich nennt genau diesen
Feldzusatz als kompatibel und erhält beide kanonischen Bytefolgen. Der erneute Start mit neu aus
denselben Typen gebildeter Registrierung liefert die alte Version und einen leeren Vergleich.

Der inkompatible Stand mit einem neuen Pflichtfeld startet regulär auf der einmal installierten
Altdatenbank. Der Schemaport liefert den neuen Snapshot. Katalog, gespeichertes Objekt und beide
Historienzeilen behalten ihre alten Werte. Ein separater V1-Store liest Objekt und Historie nach
dem Start. Die physische Abfrage vergleicht außerdem Spalten, Constraints und Indizes.

`make spec-abdeckung` ordnet ausschließlich Happy und Negative zu
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
neu zu. Unter „Ohne Nachweis“ stehen 488 Positionen, die Befundliste ist leer.
Die fünf Integration- und Generatoreinheiten sowie 558 Vertragsfälle sind bestätigt.

| Fall ohne Szenariokatalog-Kennung | JUnit-Träger |
|---|---|
| „Neustart hält die Version und ein nullbares Feld ist kompatibel“ | `SchemaRestartDurchstichTest.kt`, eingebetteter Durchstich |
| „Ein inkompatibler Typstand startet und lässt Katalog und Historie unverändert“ | `SchemaRestartDurchstichTest.kt`, eingebetteter Durchstich |

**E2E-Läufe.** Beide Pflicht-Targets endeten auf `dadc3b1b0` mit Exit 0.
`make e2e-embedded` endete um 20:30:56 MEZ mit 174 bestandenen Fällen.
`make keycloak-e2e-embedded` endete um 20:33:32 MEZ mit
12 bestandenen Keycloak- und 1 bestandenen Ganzer-Weg-Fällen.
Im ersten Lauf hatte die gemeinsame Fixture am Schemaport eine Kennung außerhalb der UUID-Standardform übergeben.
`58daaa899` korrigiert die Kennung. Beide benannten Fälle erreichten ihre fachlichen Orakel und bestanden.

**Liefergate.** Seit dem E2E-Commit änderte sich vor dem Gate allein die Markdown-Sensorbeschreibung.
`make gates` endete auf `b439b059a` um 20:37:52 MEZ mit Exit 0 und gültigen Stempeln.

Die getrennte Gegenprobe auf dem Quellcommit `58daaa899` nutzt den regulären eingebetteten Durchstich.
Der Neustart erhält absichtlich den anderen gültigen Typstand. Der tatsächliche Snapshot hat eine
abweichende Versionskennung. Im zweiten Fall schreibt die Probe ausschließlich ihr synthetisches
Altobjekt weiter. Der physische Vorher-/Nachher-Vergleich erkennt die Änderung. Beide zugeordneten
Assertion-Fehler sind im Lauf bis 20:39:21 MEZ beobachtet (Exit 2).

[Review](../../../reviews/2026-12-16-slice-481-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-481-abschluss-verifikation.md)
halten die getrennten Befunde fest. Die Sensorbeschreibung benennt Schemaport und Vergleichsfunktion
mit ihren jeweiligen Prüfaussagen.

**Validierung.** n/a · reine Test- und Nachweisarbeit.

**Risikoausgänge.** Beide Risiken entfallen. Der Schemaport wird am jeweils gestarteten Aufbau gelesen.
Das Datenorakel vergleicht physische und fachliche Altwerte sowie den Katalog.

**Steering-Loop.** Die Sichtung des
[Beobachtungs-Registers](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
bindet die Kriterien an die beiden Fälle und an die JUnit-Ergebnisse ihres Laufes. Keine neue Beobachtung.
Die Paarungen (Anker · Folge-Slice · Register) werden zur Wellen-Closure geprüft.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die Referenzanwendung
und ihre Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md).
Der Vergleich aller Änderungsarten trägt die bestehende Boundary-Zuordnung.
Die beiden neuen Falltags beobachten die in §3 beschriebenen Kriterien.

Alle berührten Sub-Areas sind GF.
