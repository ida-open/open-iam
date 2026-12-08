# Slice slice-262: Mandantensatz und Sperrhistorie in PostgreSQL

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
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-301 · SPEC-441 Nr. 3`.

**Verantwortlich:** Codex (Zweig slice-262).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Mandantenspeicher hält die vollständige Sperrhistorie in PostgreSQL fest und belegt die
Sperrreihenfolge am Mandantensatz.

Die fachlichen Übergänge der Mandantenverwaltung bleiben bei ihren Use Cases. Der Adapter speichert und liest
deren Stand.

## 2. Definition of Done

- [x] Alle Felder des Mandantensatzes überstehen Insert, Lesen und versionsgebundenes Update. `locks` bleibt
      mit Grenzen und Reihenfolge erhalten.
- [x] Geteilte und exklusive Zeilensperren werden mit wartender exklusiver Sperre und Wiederaufruf des Halters
      gegen PostgreSQL belegt.
- [x] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresTenantRegistry` | update | Mandantensatz mit UTC-Zeitpunkten, Sperrhistorie und Liste zerstörter Schlüssel |
| `postgresql-base.yaml` | update | Exakte ISO-UTC-Zeitpunkte im Mandantensatz |
| PostgreSQL-Fälle | update | Portvertrag, Zeitgrenze, konkurrierende und wiederholte Sperranfrage |
| `harness/README.md` | update | Neue Bindung des Datenbank-Durchstichs |

Der Test installiert das abgeleitete Grundschema in einer leeren Datenbank. Die produktive Referenzanwendung
verwendet bis zum Kompositions-Slice auch die vorhandene Array-Form für die Schlüsselkennungen.
`since`, `deletionDueAt` und `erasureStartedAt` stehen als ISO-UTC-Text im Grundschema. Alle Nanosekunden
bleiben erhalten. Die Fälligkeit vergleicht der Anwendungsfall anhand des gelesenen `Instant` mit der Uhr.
Der Datenbankfall belegt den Zeitpunkt kurz vor `deletionDueAt` und den Stand nach einem Versionswechsel.

## 4. Trigger

**Start** (`next` → `in-progress`): Das Grundschema ist integriert. Kein anderer aktiver Slice ändert
gleichzeitig die Mandantentabelle.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Der Test beobachtet nur die Reihenfolge der gestarteten Threads. Die Gegenprobe beobachtet die Wartephase in
  der Datenbank. **Ausgang: entfallen.**
  Der positive Sperrtest beobachtet den wartenden exklusiven und den nachfolgenden lesenden Zugriff. Ohne
  Sperrwächter scheitert der PostgreSQL-Fall am fehlenden Warten des Lesers.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der produktive Mandantenspeicher bewahrt alle Felder beim Schreiben, Lesen und Update.
  Zwei Transaktionen belegen die PostgreSQL-Warteposition und den Vorrang des exklusiven Zugriffs.
- **Was ging anders als geplant:** Die erste Kopplung der drei Zeitfelder an `timestamptz` konnte eine Löschfrist
  vorziehen. ISO-UTC im Grundschema bewahrt denselben Instant wie der Übergang und dessen Sperrzeitraum.
- **Steering-Loop-Eintrag:** Geschärfter Datenbankfall. Für den Mandantensatz muss der gespeicherte Termin auch direkt
  vor der Löschgrenze die Entscheidung des Anwendungsfalls erhalten.
  liegt in
  `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PostgresTenantRegistryDurchstichTest.kt`
- **Beobachtungs-Register:**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-262.md).
- **Folge:** `wave-007-kompositionen` belegt bei der Migration die kanonische Überführung vorhandener Zeitspalten.
- **Risiko aus §6:** Ausgang steht beim Eintrag.
- **Nachweis auf `main` (`02a86cb8`):** `make gates`, `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0.
  [Nachschau](../../../reviews/2026-12-08-slice-262-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-262-verifikation.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
