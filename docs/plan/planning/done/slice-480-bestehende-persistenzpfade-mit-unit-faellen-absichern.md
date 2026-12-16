# Slice slice-480: Bestehende Persistenzpfade mit Unit-Fällen absichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7.

**Berührte Spec-Stellen:** SPEC-256, SPEC-470, SPEC-441, SPEC-411, SPEC-222, SPEC-378, SPEC-388,
SPEC-537 bis SPEC-539 und SPEC-542 Anm. 10.

**Verantwortlich:** Codex (Zweig `slice-480`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Der Slice prüft fachliche Randfälle der PostgreSQL-Persistenz über bestehende Schnittstellen.
Die daraus gemessene Untergrenze der Unit-Zeilenabdeckung steigt nach der Sperrklinke auf 70 %.
Die Vorabmessung auf dem veröffentlichten Ausgang `fdc29f89d` ergibt 2.242 von 3.233 Unit-Zeilen.
Mit den neuen Fällen sind 2.268 Zeilen (70,1 %) und 1.385 von 1.988 Zweigen gedeckt.
Bis 80 % fehlen in der Probe 319 gedeckte Zeilen.
Das Restziel trägt
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
Produktumbau, JDBC-Ausnahmen und zusätzliche Matrix-Tags liegen außerhalb des Prüfumfangs.

## 2. Definition of Done

- [x] Die neuen Unit-Fälle beobachten Auswahl, Bindung und Restlimit der Relationen und Satzschlüssel,
      Schema-Schlüsselgrenzen, fachliche Projektionen und die leere Sicht der Voraussetzungen aus §3.
      Alle betroffenen Fälle bestehen auf JDK 21 und JDK 25.
- [x] `make coverage-check` misst die Unit-Zeilen der unveränderten Hauptquellen. Die Untergrenze 70 %
      stimmt zwischen SPEC-539 und der Gate-Konfiguration überein. Der gemessene Rest bis 80 % steht in §7.
- [x] Die Integrations- und Generatorstempel sind gültig. `make spec-abdeckung` bestätigt den Matrixstand.
      Der Vorgängerstand und die getrennten, rot beobachteten fachlichen Gegenproben sind in §7 verankert.
- [x] `make gates` und unabhängige Reviewer- und Verifier-Berichte bestätigen den Lieferstand.
- [x] §7 hält die Registersichtung, den Steering-Loop-Eintrag und die Ausgänge aus §6 fest.
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

| Prüffallgruppe | Träger | Eingang und fachliches Orakel |
|---|---|---|
| Relationsfund und Altform | `PostgresRelationStoreTest.kt` | Mandantenbindung und vollständig projizierter Einzelfund, leere Auswahl ohne Fund, Altform des eindeutigen Indexes, tabellenübergreifende Tilgung mit demselben Budget und beobachteter Summe. |
| Satzschlüssel und Schemadatei | `PostgresRecordLocksTest.kt`, `PostgresSchemaTest.kt` | BOOLEAN-Wahrheitswert und Kalendertag in gebundenem Sperrschlüssel. Eine optionale Primärschlüsselspalte, eine ungültige Spaltenfolge und ein Verweis außerhalb der deklarierten Schlüsselform werden an der Schemaableitung abgewiesen. |
| Fachprojektionen und Policy-Sicht | `PostgresRegisteredObjectStoreTest.kt`, `PostgresAuditChainStoreTest.kt`, `PostgresRecalculationBlocksTest.kt`, `PostgresPolicyDataSourceTest.kt` | Unbestimmter Objektwert aus der Historie, Audit-Gap mit Sequenzwerten um 2^53 und Nanosekunden, migrierter JSONB-Text und leere Sicht bei Installationskontext oder unregistriertem Typ. |
| Messung und Prüfbinding | `stempel/`, `tools/repo/coverage/untergrenzen.txt`, SPEC-539, Sensorindex und Unit-Sensor | Unit-Ergebnis auf beiden JDKs, Untergrenze nach Sperrklinke, Checks und bei geändertem Eingang regulär erneuerte Integrations- und Generatorstempel. |
| Gegenproben | Separater Worktree auf dem committeten Prüfcodestand | Pro Fallgruppe eine kontrollierte Abweichung vom zugesagten Ergebnis mit JUnit-Beleg der erwarteten roten Assertion. |

## 4. Trigger

**Start** (`next` → `in-progress`): Slice 479 liegt in `done/`. Der Komponentenslot für
`blf-persistence-postgresql` ist frei. Die Test-only-Vorabmessung auf der veröffentlichten Basis erlaubt 70 %.

- `in-progress` → `next`: Die geprüften Orakel benötigen zusätzliche Produktpfade oder eine neue Architekturgrenze.
- `in-progress` → `open`: Eine konkurrierende Arbeit im selben Modul belegt den Komponentenslot.

## 5. Closure-Trigger

Unit- und Gate-Läufe bestätigen die Sperrklinke. PostgreSQL-Integration und Generatorstatus sind gültig.
Review und Verifikation bestätigen die fachlichen Orakel, die Stempel und den Lieferstand. §7 verankert die Belege.

## 6. Risiken und offene Punkte

- Ein bloßer Aufrufnachweis kann die fachliche Projektion übersehen. Fälle vergleichen gebundenen Wert und Ergebnis.
  **Ausgang** · siehe §7.
- Eine Messung auf dem Vorversuch allein trägt die Untergrenze am Lieferstand nicht. Der Vollgate-Bericht hält
  den gemessenen Lieferstand fest. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Der Ausgangslauf auf `fdc29f89d` misst 2.242 von 3.233 Unit-Zeilen und 1.346 von 1.988 Zweigen.
Die sieben Testdateien des Vorversuchs `2ea4bc5d` sind bytegleich mit den gelieferten Testquellen.
Auf dem Lieferquellstand `58e138e9b` misst `make coverage-check` 2.268 von 3.233 Unit-Zeilen (70,1 %)
und 1.385 von 1.988 Zweigen. Die Untergrenze von 70 % in SPEC-539 und Gate-Konfiguration folgt der
Sperrklinke aus [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
Zum Wellenziel fehlen 319 gedeckte Zeilen.
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
trägt die verbleibende Zielbedingung.

JDK 21 und JDK 25 bestätigen die neuen und erweiterten Unit-Fälle. Das Audit-Gap-Orakel vergleicht
Sequenzwerte um 2^53 und Nanosekunden. Die getrennte Gegenprobe auf `2ea4bc5d` zeigt je JDK genau zehn
erwartete Assertion-Fehler, unter anderem zu Relationsprojektion, Altform-Löschlimit, Schema,
Sperrschlüssel, Historie, Audit-Gap, Urhebertext und leeren Policy-Sichten.

Die PostgreSQL-Integration endete um 19:47:19 MEZ mit Exit 0 und weist 144 bestandene Fälle aus.
Die fünf ausgeführten oder gültig übernommenen Integration- und Generator-Einheiten sind grün.
`make contract-test` meldet 558 bestandene Fälle.

Auf `58e138e9b` prüft eine zweite getrennte Kopie drei fachliche Projektionsänderungen. Die falsche
Relationsversion, der geänderte Name des serialisierten Fremdschlüssels und das gerundete Audit-Gap-Ende
führen in den zugeordneten Fällen auf beiden JDKs zu den erwarteten Assertion-Fehlern. Der abweichende Name
lässt zusätzlich die Bytevergleiche der betroffenen Schema-Fixtures fehlschlagen.

`make spec-abdeckung` bestätigt 490 Festlegungen ohne direkten Nachweis und eine leere Befundliste.
`make stempel-check` bestätigt die Integrations- und Generatorstempel. `make gates` endete auf
`c14bd81ec` um 19:56:27 MEZ mit Exit 0.
[Review](../../../reviews/2026-12-16-slice-480-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-480-abschluss-verifikation.md)
halten die getrennten Befunde fest. Die Lieferpfade liegen außerhalb der E2E-Auslöser nach SPEC-542
Anm. 10 Nr. 7.

**Validierung.** n/a · reine Test- und Nachweisarbeit mit Fortschreibung des Messwerts.

**Risikoausgänge.** Beide Risiken entfallen. Gegenproben beobachten die Wertprojektion, und der
Lieferlauf erreicht die angehobene Sperrklinke.

**Steering-Loop.** Die Sichtung des
[Beobachtungs-Registers](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
bindet die Untergrenze an den Unit-Lieferlauf und weist den verbleibenden Abstand separat aus.
Keine neue Beobachtung. Die Paarungen (Anker · Folge-Slice · Register) werden zur Wellen-Closure geprüft.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die Unit-Quellen,
das Coverage-Gate und die Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/aussage-ueber-den-messumfang-hinaus`](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md).
Der Unit-Bericht benennt Zielrest, Untergrenze und alle separat gemessenen JDBC-Zähler.

Alle berührten Sub-Areas sind GF.
