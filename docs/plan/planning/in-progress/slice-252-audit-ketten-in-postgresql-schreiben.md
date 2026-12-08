# Slice slice-252: Audit-Ketten in PostgreSQL schreiben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-222` · `SPEC-352` · `SPEC-441`.

**Verantwortlich:** Codex (Zweig slice-252).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** `ChainedAuditWriter` und der PostgreSQL-Adapter schreiben Mandanten- und Installationsereignisse
atomar mit der Wirkung. Der Adapter speichert die kanonischen Ereignisinhalte verlustfrei und liest die für die
Kettenprüfung benötigten Felder aus PostgreSQL.

Der Leseweg mit Cursor, Prüfpunkten und Archivpräfix gehört zu
[slice-253](../open/slice-253-auditkette-und-ausstellerschluessel-lesen.md).
Die Zähleraggregation und der Worker haben ihre Träger in Wave 004 und Wave 005.

## 2. Definition of Done

- [ ] Mandanten und die Installation schreiben in getrennte Ketten. Die Installationswurzel folgt SPEC-352.
      Ein Abbruch lässt im PostgreSQL-Nachweis weder Ereignis noch neuen Kettenkopf zurück.
- [ ] Der PostgreSQL-Test liest `governance`, `drift`, `occurred_at` und die verwendeten optionalen Feldgruppen
      verlustfrei aus dem produktiven Append-Pfad. Zwei Schreibvorgänge belegen die Kettenverkettung.
- [ ] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [ ] Review und Verifikation sind belegt. Die Closure hält Lerneintrag, Risiken und Beobachtungen fest.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security` und `blf-model` | update | Kettenwurzel, Append-Pfad und kanonische Audit-Kodierung |
| `blf-persistence-postgresql` und Datenbankfälle | update | Kettenkopf, Ereignis, Rollback und lesbare Felder am realen Adapter |
| Gemeinsame Komposition und `durchstich.sql` | update | Installation-ID binden und bestehende Audit-Kette additiv anschließen |
| `harness/README.md` | update | Sensor-Bindung für den Audit-Schreibpfad auf dem abgeleiteten Schema und im Durchstich |

Die Komposition bindet dieselbe Installation-ID an Schreiber und Speicher. Der Installationskopf ist eindeutig.
Seine initiale Bindung, das neue Glied und der Kettenkopf gehören zur Transaktion. Der Geltungsraum wird vor JDBC
geprüft. `reasonCode`, die Regelpaketfelder, `governance` und `drift` bleiben kanonisch. `policyChange` kommt als
Feldgruppe für den nachfolgenden Lesepfad hinzu. Die vorhandenen Ereignisse behalten gespeicherte Werte und Hashes.
Der Durchstich schreibt auf dem abgeleiteten Grundschema und hängt in der vorhandenen Referenzkomposition an.

## 4. Trigger

**Start** (`next` → `in-progress`): Die PostgreSQL-Grundschemaressource und ihre Anwendung auf einer leeren
PostgreSQL-Datenbank sind auf `main` nachgewiesen. Der Audit-Pfad verwendet die Tabellen der Grundschemaressource.

- `in-progress` → `next`: Der produktive Vertrag braucht einen eigenständig lieferbaren zusätzlichen Schnitt.
- `in-progress` → `open`: Ein erforderlicher Vertrag des Ketten- oder Archivspeichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive PostgreSQL-Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.
Die Closure-Notiz führt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein erfolgreicher Append ohne neu gespeicherten Kettenkopf bleibt bei reinen Lese-Tests unentdeckt. Der Nachweis
  schreibt zwei Glieder und prüft beide Ketten getrennt. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` tragen die Gegenprobe und den Abgleich der Vertragsfälle.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
