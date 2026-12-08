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

- [x] Aktivierungsaufträge, offene Urheber und Vermerke sind am produktiven Adapter vollständig lesbar und
      schreibbar.
- [x] Die produktiven Fälle halten Ordnung, Schlüssel, Versionskonflikte und Mandantengrenze fest.
- [x] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | update | Auftrag, Aktivierung, offener Urheber, Vermerk und Mandantenlöschlauf |
| PostgreSQL-Durchstiche | neu | Öffentliche Port-Contract-Fälle auf beiden Schemata und Sperrproben am Adapter |
| `postgresql-base.yaml` und `durchstich.sql` | update | Aktivierungsaufträge, offene Urheber und Vermerke auf dem abgeleiteten und dem vorhandenen Schema |
| `harness/README.md` | update | Sensor-Bindung für die Vertragsfälle des produktiven Speichers |

Der Datenbanknachweis führt Auftragsversionen und Lease-Grenzen, die Schlüsseldimensionen der Eingaben,
Seitengrenzen der Vermerke und die vollständige Beseitigung der Mandantendaten in Batches. Er prüft die
Weiterverwendung vorhandener Auftragsdaten und die kanonische Rückgabe der Urheber aus PostgreSQL.

Der offene Eintrag speichert die drei optionalen Dimensionen als verlustfreien Schlüssel. SQL verwendet für
die Seite dieselben sortierten Dimensionen in ORDER BY und im Vergleich mit dem Cursor, mit fehlenden Werten
zuerst und UTF-8-Bytes für Text. Der Adapter prüft den eingebetteten Mandanten des Cursors vor
dem Datenzugriff auch im Installationsgeltungsraum (SPEC-441 Nr. 2 g) (3)). Danach zählt allein sein Schlüssel.
Der Abschluss sperrt betroffene Zeilen in Schlüsselreihenfolge und verändert die Liste atomar.
Der Mandantenlöschlauf beansprucht einen gemeinsamen Etat für alle vier Tabellen.
Alte fällige Aufträge behalten ihre Zeitpunkte; neue Aufträge und Vermerke halten den Submikrosekundenrest.
Urheber, Eingaben und Ausgangswerte bleiben als kanonischer JSON-Text nach SPEC-470 erhalten, auch mit
JSON-Escapes für U+0000. Alte JSONB-Urheber liest der Adapter aus ihrer Textdarstellung und rekonstruiert die
Eingabeform des unveränderten CauseSet-Codecs. UUID-Listen für den Datenbankabschluss liegen als JSONB vor.
Ein pseudonymisierter Ausgangswert trägt ausschließlich die Form in einem eigenen JSON-Feld. Damit bleibt
sie von einem gleichlautenden Text unterscheidbar. Ein unbestimmter Wert ist kein letzter bestimmter Wert.
Der Durchstich belegt die beiden Formen und die Abweisung vor einem dauerhaften Schreiben.

## 4. Trigger

**Start** (`next` → `in-progress`): Die produktive Grundschema-Ressource und die Transaktionsumgebung liegen auf
`main`.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Eine Eingabe mit fehlenden Dimensionen kollidiert mit einer anderen Eingabe. Die Probe belegt unabhängige
  Schlüssel und die Wiederholung. **Ausgang:** entfallen.
  PostgreSQL hält getrennte Schlüssel auch bei fehlenden Dimensionen und bei Wiederholung.
- Zwei Abschlüsse desselben Eintrags können eine Kennung verlieren oder einen leeren Eintrag hinterlassen.
  Die Gegenprobe entfernt die tragende Zeilensperre. **Ausgang:** entfallen.
  Ohne Zeilensperre bleibt nach beiden Abschlüssen eine bereits abgeschlossene Auftragskennung stehen.

## 7. Closure-Notiz

- **Was hat funktioniert:** Aufträge, Aktivierungen, offene Urheber und Vermerke erfüllen auf beiden PostgreSQL-
  Schemata die Verträge für Schlüssel, Seiten, CAS, Nebenläufigkeit und mandantenbegrenzte Löschung.
- **Was ging anders als geplant:** Der erste Datenbanklauf entfernte in drei Fällen mehr Zeilen als erlaubt. Der
  Adapter wählt die begrenzten Zeilen jetzt einmal fest aus und löscht genau diese Auswahl.
- **Steering-Loop-Eintrag:** Eine Löschgrenze muss auch bei einem anderen PostgreSQL-Ausführungsplan gelten.
  Seitenorakel prüfen fremde Urheber- und Vermerkanker jeweils separat.
- **Beobachtungs-Register:** BEO-ALL/szenario-der-nachweisliste-ohne-fall und BEO-ALL/tragende-stelle-ohne-fall
  gesichtet.
- **Folge-Slices:** Slice 263 übernimmt die Rechtezählerbindung im produktiven Worker.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-259-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-wave-003-outbox-neuberechnung-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
