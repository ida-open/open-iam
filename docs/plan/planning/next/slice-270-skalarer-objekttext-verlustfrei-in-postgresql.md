# Slice slice-270: Skalarer Objekttext verlustfrei in PostgreSQL

**Lifecycle:** Das Verzeichnis bezeichnet den Zustand. Der Übergang erfolgt durch reines `git mv`
(Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md)

**Bezug:**
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) ·
[ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md).

**Berührte Spec-Stellen:** SPEC-001 · SPEC-238 · SPEC-253 Nr. 3 und 6 · SPEC-254 · SPEC-256 Nr. 2, 4 und 11 ·
SPEC-441 Nr. 4 · SPEC-443 Nr. 3 · SPEC-460 Nr. 8 · SPEC-470 Nr. 4.

**Verantwortlich:** Codex (Zweig slice-270)

**Autor:** Codex (Architect/Planner). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Die PostgreSQL-Registry-Komposition speichert gewöhnliches skalares Objekt-`TEXT` einschließlich U+0000
verlustfrei. Live-Wert, Gleichheitssuche, Eindeutigkeit und Historie erhalten dieselbe fachliche Bedeutung.

Der Betreiber hat die Textdomäne und d-migrate als DDL-Erzeuger für die zusätzlichen Regeln gewählt.
Die Registry liefert eine neutrale Deklaration. Beide Funktionen sind im Release
[d-migrate 1.18.0](https://github.com/pt9912/d-migrate/releases/tag/v1.18.0) verfügbar. Der Vorlauf mit dem
[veröffentlichten Image](https://github.com/pt9912/d-migrate/actions/runs/48220545640/job/148025401774)
belegt den Übergang von Schemaformat 1.0 auf 1.1. Die produktive Bindung folgt auf die Wiederholungsproben am neuen Pin.
ENUM, Pseudonymformen und `RecordStore` folgen ihren eigenen Typabbildungen. `LIST<TEXT>` liegt in 257.
Die Legacy-Komposition und der vollständige Kompositions-/Flyway-/Paritätsnachweis gehören zu W007.
Dieser Slice belegt das Upgrade des bisherigen Registry-Objektbestands.

## 2. Definition of Done

- [ ] SPEC-254/256/470 und die Registry-Ausgabe führen für gewöhnliches skalares Objekt-`TEXT` den neutralen Typ
      `json`, die fachliche Gleichheitssuche für `@Indexed`, exakte Eindeutigkeit je Mandant für `@Unique` und den
      neutralen Wertübergang Text → JSON-String. Ausgabe und Übergangsdeklaration folgen der belegten Syntax des
      gepinnten Releases. Andere Textformen und bestehende CHECK-Ableitung sind separat belegbar.
- [ ] Das neue gepinnte d-migrate erzeugt vollständige PostgreSQL-DDL aus den neutralen Eingaben
      für frischen Aufbau sowie Upgrade von physischem Registry-`TEXT` und `VARCHAR(n)`. Beide Wege erreichen
      die beabsichtigte Katalogform. Ein absichtlich gestörter Upgrade-Lauf hält alte Typen, Werte und Indizes
      lesbar. Ein nicht zur gebundenen Ausgangsfassung passender Katalog wird vor Änderung abgewiesen.
- [ ] PostgreSQL-Roundtrip und `COLUMN` verwenden dieselbe kanonische Darstellung. Indexpfad, `@Size`, genaue
      Eindeutigkeit auch bei Hash-Kollision und Konkurrenz sowie Live-/Historiemarker sind nach §3 belegt.
- [ ] `make gates` und `make durchstich` sind auf dem festen Kandidaten belegt.
- [ ] Unabhängiger Review und Verifikation sind belegt. Doku und Sensorzeile bilden die wirkliche Bindung ab.
- [ ] Closure-Notiz, Steering-Loop-Eintrag, Registersichtung und Risikoausgänge liegen vor.
- [ ] Die Wellen-Closure prüft Anker-, Folge-Slice- und Register-Paarung.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| SPEC-254/256/470, `SnapshotSchemaTables` | ergänzen | Neutraler Zweck, konkreter belegter Formatstand und unveränderte Typgrenzen. |
| Registry-Speicher und History im PostgreSQL-Adapter | ändern | Eine kanonische Wertdarstellung, Gleichheit und Fehlerübersetzung. |
| `tools/repo/durchstich-schema.sh`, Pin-Nachweise und PostgreSQL-Durchstich | ergänzen | Gleicher d-migrate-Zieltreiber für Neuaufbau und physisch gebundenes Upgrade. |

In PostgreSQL wird der neutrale Typ `json` zu JSONB. Gewöhnlicher Text ohne U+0000 ist ein JSON-String.
Nullzeichenhaltiger Text nutzt den vereinbarten typisierten Textteil-Marker. Wortlaut eines Markerobjekts
bleibt ein gewöhnlicher JSON-String. SQL-NULL, unbestimmter Wert und fehlender historischer Schlüssel
sind jeweils verschieden. `@Size` bewertet Unicode-Codepunkte. Der Adapter bindet und dekodiert die Werte,
übersetzt Duplikatfehler anhand des verifizierten Constraint-Namens und Produkt-Fehlercodes und verwendet
für `COLUMN` den zur d-migrate-Ausgabe kompatiblen Gleichheitspfad vor Seitenbildung. Ein adverser
Index-Match darf die exakte Wertprüfung nicht abschneiden.

Die neutrale Zweckform der Regel besteht aus Attribut und Mandantengrenze mit fachlicher Gleichheit.
`@Indexed` fordert effiziente exakte Gleichheitssuche, `@Unique` erzwingt sie je Mandant mit atomarer Abweisung
konkurrierender Duplikate. Wahl des Index und sämtliche dafür nötigen DDL-Ausdrücke liegen im d-migrate-
Zieltreiber. Der neue Vertrag für die Typmigration bindet Quelle und Ziel an nachgewiesene physische Stände,
einschließlich bisheriger Schemadatei, Revision und Katalog. Vorhandener Alttext wird als JSON-String
bewahrt, auch wenn er wie JSON oder wie ein Sondermarker aussieht. SQL-NULL bleibt SQL-NULL.
Der bestehende Adapter-CHECK-Pfad bleibt davon abgegrenzt.

Die Anwendung führt das unveränderte d-migrate-Ergebnis unter dem vorgesehenen Sperr- und
Transaktionsrahmen aus. Der Zieltreiber liefert die notwendige Reihenfolge für Altindizes,
Spaltenumwandlung und neue Regeln. Adapterbindung folgt auf den erfolgreichen Commit.
Ein Rückweg nach Zielschreibzugriffen darf nur angeboten werden, wenn jede Zielzeile exakt wieder
in den alten Texttyp und dessen Längengrenze passt. Die Fehlersimulation vor Commit prüft davon getrennt
den atomaren Abbruch. Die Schemaversion des logischen Modells ersetzt keine physische Revisionsprüfung.

**Prüforakel.** Neu- und Altaufbau unter derselben regulären Komposition. `TEXT`, `VARCHAR(n)`, Langwert der
physischen B-Baum-Regression, deutlich längerer Wert, leerer Text, Unicode und wörtliche JSON-Formen
bleiben werttreu. Führende, wiederholte und abschließende Nullzeichen, Markertext, SQL-NULL und History
sind unterscheidbar. `@Size(1)` akzeptiert ein Nullzeichen oder ein Unicode-Surrogatpaar als einen
Codepunkt. Je ein Lauf prüft tatsächliche Gleichheit bei zwei Mandanten, wirksamen Indexzugriff,
unterschiedliche Werte mit gleicher Hash-Repräsentation beim gewählten Hash-Verfahren und einen
gleichzeitigen identischen Wert mit genau einem Erfolg. Die `COLUMN`-Probe führt eine echte Seitenfolge
durch. Katalog, DML, beibehaltener Altindex beim Rollback und unklare Konvertierung im Plan bleiben
getrennte Orakel.

## 4. Trigger

Die Wahl nach [ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md) und der
Registry-Nachweis aus 257 sind Voraussetzungen. Bis beide unabhängigen
upstream Trigger erfüllt sind, bleibt der Slice im Verzeichnis `open/`.

1. [d-migrate #93](https://github.com/pt9912/d-migrate/issues/93) liefert neutrale Gleichheit und exakte,
   indexierbare, mandanteneigene Eindeutigkeit für lange Werte für `schema generate` und
   `schema migrate` im PostgreSQL-Treiber.
2. [d-migrate #94](https://github.com/pt9912/d-migrate/issues/94) liefert die neutrale, gebundene
   Wertüberführung von `TEXT` und `VARCHAR(n)` als JSON-String mit SQL-NULL-Erhalt und Blockade
   ungeklärter Konvertierungen.

**Start** (`next` → `in-progress`): Ein veröffentlichtes Release enthält beide Fähigkeiten. Der konkrete
Digest, die Herkunftsprüfung und die Wiederholungsproben für die Pin-Änderung nach SPEC-282 Nr. 2 liegen vor. Der
Vorlauf belegt beide neutralen Eingaben und die DDL-Ausgabe mit diesem
Release. Der Issue-Status allein löst keinen Start aus. Ein möglicher Formatwechsel wird gegen
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md) ,
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) und die Spec geprüft und vor produktiver
Bindung entschieden.

- `in-progress` → `next`, wenn der Registry-Übergang die vollständige Legacy-Umstellung benötigt.
- `in-progress` → `open`, falls Release, fachlicher Index-/Umwandlungsvertrag oder physische Ausgangsfassung
  nicht nachweisbar sind.

Der Vorlauf mit d-migrate 1.18.0 verwendet den im Release-Build publizierten JVM-Image-Digest
`sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10` auf `linux/amd64`.
Er erzeugt die frische DDL für Schemaformat 1.1 zweimal bytegleich. Ohne gebundenes Overlay blockiert der
Übergang von Schemaformat 1.0. Mit dem Overlay erzeugt er die PostgreSQL-Typänderung und beide Indexregeln.
Auf PostgreSQL 19 stimmen der frische und der migrierte Katalog überein. Nach absichtlichem Abbruch bleiben
die alten Typen und die geprüften Werte lesbar. Eine echte Kollision lässt zwei verschiedene Werte zu.
Bei einem konkurrierenden identischen Paar schreibt eine Transaktion, die andere erhält `23P01`. Ein Down-Plan
für die Typüberführung fordert die manuelle Rückprüfung. Das Referenzschema und die Wiederholungsproben zum Pin
gehören zum [Startbeleg](../../adr/belege/0034/versionswechsel-1.18.0/README.md).
Die unabhängige Wiederholung P1, P3, P5 und P7 bis P12 sowie `make durchstich` mit dem neuen Pin waren grün.
Der Durchstich mit 201 bestandenen Fällen lief auf `bcfdac7b762c` mit alleiniger Änderung des Generatorpins.

## 5. Closure-Trigger

Neuaufbau und Upgrade mit derselben gepinnten d-migrate-Version, produktive PostgreSQL-Gegenproben und
unabhängige Prüfung liegen auf dem integrierten Stand vor. Die Wellen-Ergebnisnotiz verlinkt den Nachweis.

## 6. Risiken und offene Punkte

- Verfügbarkeits- oder Semantiklücke upstream. Im Plan die konkrete fehlende Release-Zusage nachweisen.
- Generierter Katalog und der Adapter-Suchpfad weichen auseinander. Den tatsächlichen Index in der Abfrage prüfen.
- Altspalten oder Zeilenzustand ändern sich zwischen Auswahl und Ausführung. Prüfstand, Sperre und Rollback
  der echten Bestandsmigration belegen.

## 7. Closure-Notiz

Vor dem Move mit geprüftem Stand, Steering-Loop, Register, Risikoausgängen und Anschluss der
vollständigen Kompositionsmigration in W007 füllen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Registry-Schema und produktive PostgreSQL-Bindung sind der fachliche
Schnitt. Das Repo führt den Defaultbereich `ALL`.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` für Marker-,
Gleichheits- und Migrationsorakel vor dem Start lesen.

Alle berührten Sub-Areas sind Greenfield.
