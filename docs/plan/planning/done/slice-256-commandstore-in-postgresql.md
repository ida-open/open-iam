# Slice slice-256: CommandStore in PostgreSQL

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
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-443` · `SPEC-441` Nr. 8 und Nr. 9 · `SPEC-256` Nr. 1.

**Verantwortlich:** Codex (Zweig slice-256).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** PostgreSQL speichert `CommandRecord` unter seinem vollständigen Schlüssel, sperrt ihn auch vor
Anlage einer Zeile und setzt Aufbewahrung, Löschen pro Aufrufer und Entfernen von Inhaltsdigests durch.

`CommandLedger`, der Inhaltsvergleich und die Abfolge der erneuten Berechtigung bleiben bei
[slice-053](../in-progress/slice-053-commandledger-verletzungen-und-schemaressource.md).

## 2. Definition of Done

- [x] Der produktive `CommandStore` speichert und liest alle Felder eines Datensatzes. Zwei Transaktionen mit
      demselben, anfangs fehlenden Schlüssel belegen die Sperre und die Sichtbarkeit nach Commit.
- [x] Datenbankfälle prüfen die strikte Zeitgrenze, Löschung je Aufrufer und Mandant, Digest-Entzug ohne
      Änderung der übrigen Felder und die Geltungsraum-Abweisung nach `PERS-CT-17` und `PERS-CT-19`.
- [x] `make gates` und die drei Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | neu | Produktiver `CommandStore`, gebunden an `blf_command` in der Grundschema-Ressource |
| PostgreSQL-Fälle im Durchstich | neu | Portfälle zu Idempotenz, Zeitgrenze, Sperre und Mandantengrenze nach SPEC-441 |
| `harness/README.md` | update | Nachweis über die PostgreSQL-Portfälle |

Der Aufruferschlüssel kodiert Art und Kennungen gemeinsam. Eine transaktionsgebundene PostgreSQL-Sperre aus
dem vollständigen Schlüssel geht dem Lesen voraus. Die gespeicherten Fragen führen Aktion und
Ressourcenkennungen nach SPEC-443 Nr. 4 und Nr. 8. Vorgeschlagene Werte bleiben im Aufruf des Ledgers.
Der Durchstich verwendet das Schema aus `PostgresSchema.derive` und das bestehende Testkit für `CommandStore`.
`created_at` hält den auf Mikrosekunden abgeschnittenen Zeitpunkt. `created_at_submicro` hält den Nanosekundenrest
von 0 bis 999. Für vorhandene Mikrosekundenwerte steht `NULL` für den Rest 0. `purge` vergleicht und ordnet beide
Teile als Tupel. Der Durchstich beobachtet den unveränderten Zeitpunkt nach Commit und den strikt begrenzten
Löschbatch mit Zeitpunkten innerhalb derselben Mikrosekunde.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet, Port und Grundschema-Ressource liegen auf `main` und
kein anderer Lauf ändert das Sperrverfahren des Speichers.

- `in-progress` → `next`: Der Ledger-Pfad verlangt eine zusätzliche Änderung des öffentlichen Ports.
- `in-progress` → `open`: Der Adapter kann den nicht vorhandenen Schlüssel nicht bis zum Transaktionsende sperren.

## 5. Closure-Trigger

Vertrags- und Konkurrenzfälle auf PostgreSQL bestehen, ihre Gegenproben und der Lerneintrag sind verifiziert.

## 6. Risiken und offene Punkte

- Die Aufbewahrung benötigt die volle Präzision von `Instant`. Der PostgreSQL-Nachweis prüft ein Löschlimit und
  die strikte Grenze innerhalb einer Mikrosekunde. **Ausgang: entfallen.**
  Datensatzzeit und Grenze sind auch zwischen benachbarten Nanosekunden unterscheidbar. Die Gegenproben färben
  Speicherrest, Vergleich und Sortierung jeweils rot.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der CommandStore belegt den vollständigen Datensatz, die Grenzen für Mandant und Schlüssel
  sowie die Sperre beim noch fehlenden Schlüssel. Die Bereinigung hält die Vorgabe für Batches und Digest-Entzug.
- **Was ging anders als geplant:** Das erste Datenbankorakel erkannte den Verlust von Nanosekunden und den fälschlich
  nicht gelöschten Datensatz nicht. Einzelne Gegenproben brechen Speicherrest, Zeitgrenze und Sortierreihenfolge.
- **Steering-Loop-Eintrag:** Geschärfter Datenbankfall. Für einen strikten Löschvergleich müssen Rücklesewert und
  Zeitgrenze auch innerhalb derselben Datenbank-Zeiteinheit übereinstimmen.
  liegt in
  `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PostgresCommandStoreDurchstichTest.kt`
- **Beobachtungs-Register:**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-256.md).
- **Folge:** `slice-053` bindet das Ledger an den CommandStore. Die Schemaüberführung der Anwendung trägt
  `wave-007-kompositionen`.
- **Risiko aus §6:** Ausgang steht beim Eintrag.
- **Nachweis auf `main` (`02a86cb8`):** `make gates`, `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0.
  [Nachschau](../../../reviews/2026-12-08-slice-256-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-256-verifikation2.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` trägt die
Gegenprobe über Aufrufer, Operation, Kennung und Mandant.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
