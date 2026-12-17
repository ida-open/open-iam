# Welle wave-015-restabdeckung: Restabdeckung

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug — die [Roadmap](in-progress/roadmap.md#meilensteine) ordnet die Welle
keinem Meilenstein zu.

**Verantwortlich:** Claude (Planner), Entscheidungen beim Menschen. **Datum:** 2026-12-17.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Welle schließt ab, was `wave-011-testabdeckung` offen ließ
([Ergebnisnotiz](done/wave-011-testabdeckung-results.md)). `make coverage-check` weist für jedes Modul mit Hauptcode
außer den Testkits das Ziel von 80 % der Zeilen nach `SPEC-538` aus, allein mit `make test`
([ADR-0101](../adr/0101-abdeckungsziel-allein-an-make-test.md)), auch für `blf-persistence-postgresql`. Dort stehen
heute 71,6 % (2.319/3.240) bei Untergrenze 70; bis 80 % fehlen 273 Zeilen. Fünf JDBC-Klassen sind nach Nr. 8 der ADR
ausgenommen. Jede der 488 Positionen unter „Ohne Nachweis“ der [Matrix](../../developer/spec-abdeckung.md#ohne-nachweis)
hat einen Träger, und der strenge Modus von `make spec-abdeckung` nach dem ersten Re-Evaluierungs-Trigger von
[ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ist entschieden.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- `wave-011-testabdeckung` liegt in `done/` ([Ergebnisnotiz](done/wave-011-testabdeckung-results.md)). Eingetreten
  am 2026-12-17.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- `make coverage-check` weist auf dem Closure-Stand für jedes Modul mit Hauptcode außer den Testkits mindestens 80 %
  der Zeilen nach `SPEC-538` aus, auch für `blf-persistence-postgresql`. Davon abweichen darf ein Modul nur, wenn
  `slice-489` es mit einer angenommenen ADR anders entscheidet; dann gilt deren Ziel. Jede Untergrenze in `SPEC-539`
  steht nach der Sperrklinke von
  [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
- Jede Position unter „Ohne Nachweis“ der [Matrix](../../developer/spec-abdeckung.md#ohne-nachweis) des Closure-Stands
  hat einen Träger: Der Mengenvergleich der Positionsliste mit den Zuordnungstabellen von `slice-490`, `slice-491`
  und `slice-492` ist leer. Der Messbefehl steht in §3 dieser Slices.
- Die Entscheidung zum strengen Modus von `make spec-abdeckung` ist gefallen (`slice-485`): eine Folge-ADR oder die
  begründete Bestätigung von [ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ist
  `Accepted`.
- `make gates` ist auf `main` grün. Die E2E-Targets und `make integration-test` laufen an der Closure nach
  [ADR-0102](../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 c) auf einem frischen Klon des Closure-Stands,
  nacheinander; die Ergebnisnotiz nennt je Target Exit und Commit.
- Ergebnisnotiz in `wave-015-restabdeckung-results.md`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung ist ein **Link auf die Slice-Datei**; `<lifecycle>` ist das
Verzeichnis, in dem sie gerade liegt (`open`, `next`, `in-progress` oder `done`).
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-489](done/slice-489-restweg-der-persistenz-zum-zeilenziel-entscheiden.md) | Restweg der Persistenz zum Zeilenziel entscheiden | [ADR-0101](../adr/0101-abdeckungsziel-allein-an-make-test.md), [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-350](done/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) | Ausgang, Policy-Daten und Mandanten der PostgreSQL-Persistenz abdecken | [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0101](../adr/0101-abdeckungsziel-allein-an-make-test.md) |
| [slice-485](done/slice-485-strengen-modus-der-abdeckung-der-festlegungen-entscheiden.md) | Strengen Modus der Abdeckung der Festlegungen entscheiden | [ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) · [ADR-0117](../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) |
| [slice-490](done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) | Positionen des Lastenhefts ohne Nachweis Trägern zuordnen | [ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) · [ADR-0117](../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) |
| [slice-491](done/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md) | Positionen der Spezifikation bis SPEC-199 ohne Nachweis Trägern zuordnen | [ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) · [ADR-0117](../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) |
| [slice-492](done/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md) | Positionen der Spezifikation ab SPEC-200 ohne Nachweis Trägern zuordnen | [ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) · [ADR-0117](../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) |
| [slice-526](in-progress/slice-526-carveouts-der-welle-015-pruefen.md) | Carveouts der Welle 015 prüfen (Carveout-Audit der Closure) | [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) · [ADR-0014](../adr/0014-solid-und-architecture-fitness-functions.md) |

Der Schnitt der Zuordnung in drei Slices folgt dem Bestand am Planstand `0fef4057d`: 185 Positionen des
Lastenhefts (147 Kriterien zu `LH-FA`, 38 `LH-QA`), 148 Stellen der Spezifikation von `SPEC-001` bis `SPEC-199` und
155 ab `SPEC-200`, zusammen 488. Die Zählbefehle stehen in §3 jedes der drei Slices. Jeder Slice liest jede seiner
Positionen gegen den Wortlaut und den Bestand an Slices; mehr als rund 190 Positionen in einem Lauf trügen ein Review
nicht mehr.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: keine Welle. Wird blockiert von: keiner Welle; der Trigger in §2 ist eingetreten.
- Reihenfolge: `slice-489` ist der erste Slice der Welle. `slice-350` startet erst, wenn `slice-489` in `done/` liegt,
  und dann nach seinem eigenen §4: Der Startabgleich muss die rechnerische Reichweite bis zum Ziel aus der
  Entscheidung von `slice-489` belegen. `slice-485` darf neben `slice-489` laufen; die beiden Entscheidungen
  berühren getrennte Werkzeuge und Spec-Stellen (`SPEC-537` bis `SPEC-539` gegen `SPEC-545`). `slice-490`,
  `slice-491` und `slice-492` starten nach `slice-485` und laufen nacheinander in dieser Folge, weil jeder neue
  Träger-Dateien in `open/` anlegt und bestehende Träger-Pläne ändert, die der nächste liest.
- **Nachweisregeln für `slice-350` aus dem Archiv.** Für `slice-350` gelten als DoD weiter die Regeln aus §5 des Plans
  von `wave-011-testabdeckung`; sein §2 verweist mit „Welle §5“ auf diesen archivierten Plan
  ([Stub](done/wave-011-testabdeckung/wave-011-testabdeckung.md), Volltext im `archive.zip` daneben). Es gelten die
  Einträge „Nachweisregel für die offenen Modul-Slices …“ (jede testbare Zusage mit bestandenem Unit- oder
  Integrationsfall, Gegenprobe je Fehlerklasse vor dem Review, Code-Mutation auf getrenntem Prüfstand), „Die
  Satztabelle erfasst jedes zugesagte Glied einer Aufzählung …“, die Regeln zum Pfadabgleich und zu den
  nacheinander laufenden Änderungen an `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sowie zu den `@spec`-Tags
  jedes neuen oder geänderten Falls. Die Regeln dort mit dem Auflösungs-Trigger „Closure dieser Welle“ sind mit der
  Closure von `wave-011-testabdeckung` beendet; ihr Kern zum Tag gilt als
  [Schritt 18](../../../.claude/commands/implement-slice.md) des Implementer-Ablaufs weiter.
- Läuft neben `wave-004-kern`. Ein Slice dieser Welle, der Code eines Moduls ändert, startet nicht, solange ein Slice
  aus `wave-004-kern` dasselbe Modul in `in-progress/` ändert; jeder Plan nennt diese Bedingung in §4.
- `slice-486` und `slice-487` bleiben wellenlos (§6). Trifft die Messung von `slice-489` die Klassen-Kennung der
  Messdatei (`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`), misst der Lauf in einem frischen Arbeitsbaum des
  committeten Stands nach [AGENTS.md](../../../AGENTS.md) §6.
- **Register-Sichtung (2026-12-17).** Kein offener Eintrag erreicht mit dieser Welle sicher 3×; die Treffer gehen als
  Risiko oder Prüfpunkt in die Slices:
  - `BEO-ALL/umschnitt-verliert-entschiedenes` (offen, 2×) — `slice-489` und `slice-350` übernehmen die
    festgehaltenen Messungen und die Entscheidungen des Operators vom 2026-12-16 aus §3 von `slice-350` statt sie zu
    verkürzen. Ein drittes Auftreten in dieser Welle macht den Eintrag zur Lücke mit eigenem Slice.
  - `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — `slice-490` bis `slice-492` führen eine Position nur dann
    als Spec-Lücke, wenn kein Satz der Spezifikation sie trägt; ein drittes Auftreten wird dort gezählt.
  - `BEO-ALL/abgleich-ohne-vollstaendigkeit` (offen, 2×) — die Zuordnung prüft ihre Vollständigkeit per
    Mengenvergleich mit der Positionsliste, nicht per Durchsicht.
  - `BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung`, `BEO-ALL/zahl-in-zwei-rundungen` und
    `BEO-ALL/ursache-vor-gleicher-messbasis-genannt` (offen, je 1×) — Prüfpunkte der Messung in `slice-489`.
  - `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) und
    `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (geplant, `slice-485`) — Gegenstand von `slice-485`.
  - `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` (geplant, `slice-486`) — Prüfpunkt der Messung, siehe oben.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Keine Produktfunktion — die Welle liefert Entscheidungen, Fälle und Zuordnungen; neues Verhalten gehört in die
  Wellen 004 bis 008.
- Positionen ohne Nachweis, die an einem Produktpfad hängen, werden nur zugeordnet, nicht gebaut — ihr Fall kommt
  mit dem Slice, der den Pfad baut; sonst wüchse die Welle um den Funktionsumfang von M4.
- `slice-486` (Klassen-Kennung der Messdatei) und `slice-487` (Laufzeitschwelle von `make gates`) bleiben wellenlos —
  ihre Closure-Bedingung ist die DoD; sie sind keine Voraussetzung für das Zeilenziel oder die Zuordnung.
- Keine Senkung eines Ziels und keine weitere Ausnahme außerhalb einer angenommenen ADR — beides ist eine Lockerung
  nach [AGENTS.md](../../../AGENTS.md) §3.6; ob es eine braucht, entscheidet `slice-489`.
- Kein Bau des strengen Modus — `slice-485` entscheidet ihn; ein Gate, das daraus folgt, ist ein eigener Bau-Slice.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-015-restabdeckung-results.md` in `done/`, neben dieser Datei — entsteht bei der Closure.
Zähler: das Beobachtungs-Register `observations/` neben `done/`, eine Ebene über dem Ruheort.
