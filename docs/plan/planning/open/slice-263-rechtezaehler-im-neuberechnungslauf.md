# Slice slice-263: Rechtezähler im Neuberechnungslauf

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
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 1 und Nr. 6 · `SPEC-441` Nr. 3 · `SPEC-203` Nr. 2.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Der produktive Neuberechnungslauf nimmt den Rechtezähler vor den übrigen Sperren, bestimmt den Modus
aus den aktiven Ständen und prüft deren Versionen unter der Sperre vor dem Schreiben.

[slice-255](../in-progress/slice-255-rechte-und-paketzaehler-in-postgresql.md) liefert den Speicheradapter.
[slice-049](slice-049-skalierungsmessung-mit-rechterelevanten-werten.md) misst den Durchsatz des gebauten Pfads.
Die anderen schreibenden Anwendungsfälle übernehmen die Sperren in ihren produktiven Kern- und IAM-Slices.

## 2. Definition of Done

- [ ] Übernehmen, Quarantäne und Rücksetzen nehmen den Zähler vor dem Mandantensatz geteilt. Das Zurückschreiben
      nimmt ihn geteilt oder erhöht ihn nach der Einordnung der berechneten Ausgaben und ihrer Eingaben.
- [ ] Ein Versionswechsel zwischen Vorbereitung und Sperre erzwingt Neubeginn. Datenbankfälle prüfen geteilte
      Parallelität, Vorrang einer wartenden Erhöhung und erneute Einordnung nach Versionswechsel.
- [ ] Die Referenzkomposition bindet den PostgreSQL-Zähler im laufenden Worker. Die Maßpunkte für Wartezeit und
      Haltezeit lassen sich je Sperrmodus für `slice-049` erfassen.
- [ ] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Doku, Closure-Notiz, Lerneintrag und Risikoausgänge liegen vor. Das Beobachtungs-Register ist gesichtet.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, Neuberechnung und Vorbereitung der Objektänderung | update | Sperrmodus aus Ständen und Versionsvergleich vor dem ersten gesperrten Lesen |
| Referenzkomposition und Durchstich | update | Produktiver Zähler und Datenbankfälle zum Berechtigungsmodell und zur Skalierung |
| `harness/README.md` | update | Geänderte Sensorbindung |

Die Einordnung übernimmt die führende Regel aus SPEC-386 Nr. 1 einschließlich der Eingaben nach SPEC-404.
Der Test stellt die wartende Erhöhung und den nachfolgenden parallelen Auftrag anhand beobachtbarer
Sperrzustände fest. Die Messdaten erfassen auch fehlgeschlagene oder wiederholte Zugriffe auf den Zähler.

## 4. Trigger

**Start** (`next` → `in-progress`): `PostgresCounterStore` und der produktive Neuberechnungsspeicher
liegen auf `main`. Die aktiven Stände für Regelpaket, Modell und Abbildung haben eine auflösbare Version.

- `in-progress` → `next`: Die Vorbereitung des Objekt-Schreibers braucht einen eigenen Lieferpunkt.
- `in-progress` → `open`: Eine benötigte Auskunft fehlt im Portvertrag und braucht eine fachliche Festlegung.

## 5. Closure-Trigger

Der produktive Worker und die Datenbankfälle belegen Sperrmodus, Reihenfolge und Wiederholung.
Gegenproben, Review und Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

- Eine alte Vorbereitung stuft einen Auftrag nach einem Modell- oder Paketwechsel weiter als geteilt ein.
  Der Datenbankfall wechselt die Version, während der Auftrag auf die Sperre wartet. **Ausgang:** bei Closure.
- Die Messung vermischt Warte- und Haltezeit oder zählt fehlgeschlagene Sperrversuche als erfolgreiche Aufträge.
  Die Gegenprobe protokolliert jeden Versuch mit Ergebnis. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
beobachtbare Konkurrenzprobe. `BEO-ALL/aussage-ueber-den-messumfang-hinaus` betrifft die Messpunkte.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
