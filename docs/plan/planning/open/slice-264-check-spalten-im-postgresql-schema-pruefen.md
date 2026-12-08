# Slice slice-264: CHECK-Spalten beim Ableiten des PostgreSQL-Schemas prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-256` Nr. 6 · `SPEC-470` Nr. 3 c), Nr. 5 a) und Nr. 9.

**Verantwortlich:** Codex (Zweig slice-264).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Die PostgreSQL-Schemaableitung prüft SQL-Ausdrücke aus `check` und bindet deren Spaltenbezüge an die
deklarierende Tabelle. Sie gibt gültige Ausdrücke unverändert in kanonischer Form aus und weist ungültige
Ressourcen ohne Datei und Digest ab. Der Befund F-1 aus dem unabhängigen Review von `slice-251` ist der Auslöser.

Die Prüfung der tatsächlich eingerichteten Datenbankstruktur liegt bei der Anwendung (SPEC-297).

## 2. Definition of Done

- [ ] Der zur PostgreSQL-Hauptversion passende Parser prüft die Syntax eines einzelnen Ausdrucks auf JDK 21 und 25.
      Die Ableitung läuft ohne Datenbank, DDL, Netz und zusätzliche Installation beim Anwender.
- [ ] Spaltenbezüge werden in jedem gültigen Ausdruck erkannt, auch unter Funktionen, Casts und qualifizierten
      Namen. Unbekannte oder fremde Spalten werden mit Tabellen- und Constraint-Anker abgewiesen. Gültige
      Ausdrücke mit Literalen, Typnamen und `EXTRACT` bleiben im kanonischen Ergebnis erhalten.
- [ ] Herkunft und Version des Parsers und seiner Abhängigkeiten sind belegt. Reproduzierbare Bytes und
      DDL-Anwendung auf leerer PostgreSQL sind am produktiven Ableitungspfad geprüft.
- [ ] Alle Gates und Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag, Beobachtung und Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | update | Syntaxbaum und Prüfung der Tabellenbindung von CHECK-Spalten |
| Parser-Pin und Artefaktherkunft | neu | Dialekt, JDK-Matrix, Lizenz und prüfbare Quelle |
| Tests und Durchstich | update | Positivfälle und Mutationen mit fremden oder unbekannten Spalten |
| `harness/README.md` | update | Sensorbindung für die erweiterte Ressourcenprüfung |

Der Prototyp führt die Grammatik für PostgreSQL 19.0 als Wasm mit Endive 1.2.0 auf beiden gepinnten JDKs aus.
Der Quell-Tag von Tree-sitter Postgres wurde mit dem veröffentlichten SSH-Fingerabdruck
`SHA256:fRmn65hWRHRCJUuX6tbMn7sysVwG0nc/mI0xA97E3eg` verifiziert. Die Integrationsprüfung vergleicht
die reproduzierbaren Wasm-Bytes und prüft die als Gradle-Abhängigkeiten verwendeten Artefakte.
[Tree-sitter Postgres 19.0.0](https://github.com/gmr/tree-sitter-postgres/releases/tag/v19.0.0)

## 4. Trigger

**Start** (`next` → `in-progress`): Der Ableitungspfad und der reale Datenbanknachweis aus `slice-251` liegen auf
`main`. Ein Parserkandidat für PostgreSQL 19 ist benannt.

- `in-progress` → `next`: Ein für den Pin benötigtes Build-Artefakt ist separat lieferbar.
- `in-progress` → `open`: Das benötigte Artefakt ist weder mit geprüfter Herkunft verfügbar noch reproduzierbar.

## 5. Closure-Trigger

Ausdruckssyntax, Spaltenbindung und unveränderte Bytes sind nachgewiesen. Rote Gegenproben und der Lerneintrag
sind unabhängig verifiziert.

## 6. Risiken und offene Punkte

- Ein Scanner klassifiziert Typnamen, Funktionsargumente oder Bezeichner in Literalen als Datenbankspalten.
  Der Vergleich am Syntaxbaum und positive Proben decken diese Formen ab. **Ausgang:** bei Closure.
- Die PostgreSQL-Hauptversion des eingesetzten Parsers hinkt der des Datenbank-Pins hinterher. Die geprüfte
  Grammatik und der Datenbank-Pin werden im Nachweis gemeinsam benannt. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
Spaltenbindung unter verschachtelten Ausdrücken.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
