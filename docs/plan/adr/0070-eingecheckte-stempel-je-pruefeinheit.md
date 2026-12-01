# ADR-0070: Eingecheckte Stempel je Prüfeinheit

**Status:** Accepted

**Datum:** 2026-12-01

**Autor:** Claude Code (Architect)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), allein in den Stellen, die §Umfang der
Ablösung nennt: der Eingang des Stempels der Beispiele.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0057](0057-laufzeitversionen-je-baustein.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

`make gates` fährt jede Prüfung in jedem Lauf; Agenten fahren es vor jeder Übergabe, mehrere Rechner parallel auf
eigenen Zweigen. Die Konvention der JAR-Artefakte in `build-logic` schaltet die Up-to-date-Prüfung jedes Test-Tasks ab,
`make test` testet jedes Artefakt auf jeder JDK ab seinem Übersetzungsziel
([ADR-0057](0057-laufzeitversionen-je-baustein.md)). Gemessen ([`laufzeit.md`](belege/0070/laufzeit.md)): 633 s je
Lauf, davon 614 s Fixtures, 13,8 s `make test`, 10,7 s `architecture-check`, ≈ 5,5 s alles Übrige. Nach
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) laufen `architecture-check` und die Beispiele je in ≈ 1 s;
was wächst, sind die Test-Tasks und die Fixture-Sätze künftiger Gates.

Vorgaben des Operators: `make gates` ist schnell; jede Prüfeinheit hat einen eingecheckten Stempel über ihre Eingänge,
nichts läuft unnötig; Fixtures prüfen den Prüfer und laufen nur, wenn er sich ändert, nie wegen einer Code-Änderung;
kein Volllauf, auch nicht zu festen Zeitpunkten oder zum Release; kein 100-%-Gate, sondern die einfachste Form, die die
wesentlichen Fehlerklassen hält, mit Restlücken als akzeptierten Negativen.

Was gilt: Nur `PASS` ist grün
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2), keine grünen
Platzhalter ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)), ein Publikations-Gate ist nur
grün, wenn sein Check tatsächlich lief
([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)). Ein nicht ausgeführter
Contract-Test oder E2E-Lauf blockiert die Freigabe
([`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)). Gates werden nicht ohne ADR
gelockert (`AGENTS.md` §3.6). Probe und Angriffsrunde ([`belege/0070/`](belege/0070/README.md)) zeigen, wo ein Hash
einen echten Stempel für einen roten Stand übernahm; §Befunde der Belege gibt jedem Befund seinen Ausgang.

Annahmen: Linux x86_64, gepinnte Werkzeuge ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)), ein
schreibender Mensch plus Agenten, kein CI-Runner, Tests ohne Netz.

## Entscheidung

Wir wählen **eingecheckte Stempel je Prüfeinheit, bei Fixture-Sätzen allein über den Prüfer, mit einer rotierenden
Stichprobe statt eines Volllaufs** (Option F).

1. **Lockerung.** Eine Einheit mit unverändertem Eingangs-Hash zu übernehmen, statt sie zu fahren, ist eine Lockerung
   nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte: Die Schwelle bleibt, der Beleg ist ein Lauf mit gleichem
   Eingang. Ein übernommenes Ergebnis ist `PASS` mit Herkunft (Kennung und Hash des Stempels), kein `SKIPPED`.
2. **Prüfeinheiten**, geschlossen:
   - a) je Gradle-Projekt mit Tests und je JDK, auf der es getestet wird, der Test-Task ohne Testumgebung;
   - b) die Beispiele von `architecture-check` nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4,
     ein Lauf, eine Einheit;
   - c) der Fixture-Satz jedes weiteren Gates, dessen Lauf allein seinen Prüfer und seine Fixtures liest. Er wird
     Einheit mit seinem Eintrag in der Spezifikation (Folgepflicht), ohne eigene ADR.
3. **Nie gestempelt**, läuft in jedem `make gates`: die Prüfungen von Umgebung und Versionen, `make docs-check`, die
   Compose-Pins, `architecture-check` selbst, das Übersetzen aller Artefakte samt Quellsatz `durchstich`,
   `make durchstich`, jeder Test mit Testumgebung über Docker Compose, Netz oder laufenden Dienst, jeder Contract-Test
   und jeder E2E-Lauf. Ein Test mit Testumgebung liegt in einem eigenen Task oder Quellsatz (wie `durchstich`), nie im
   Test-Task nach Nr. 2 a).
4. **Eingänge.**
   - a) **Test-Einheit:** der Rahmen — `build-logic/`, `settings.gradle.kts`, `build.gradle.kts` und
     `gradle.properties` der Wurzel, `gradle/`, `gradlew`, `tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`,
     `Makefile`, jede `*.mk` der Wurzel und `harness/mk/*.mk` — und das ganze Verzeichnis jedes Projekts ihrer Hülle
     ohne Build-Ausgaben. Die Hülle sind das Projekt und jedes Projekt, das Gradle in einem aufgelösten Klassenpfad des
     Test-Tasks oder einer Übersetzung des Projekts nennt; Gradle liefert sie im Lauf, der ohnehin übersetzt, netzlos,
     nie aus einem Textmuster.
   - b) **Fixture-Satz** (Nr. 2 b) und c)): allein der Prüfer — Konfiguration, Regel- und Sollform-Dateien, Aufruf- und
     Laufskript, der aufgelöste Wert jedes Werkzeug-Pins, wie ihn das Skript erhält, die Fixtures samt erwarteter
     Menge. Projektquellen und Build-Dateien der Projekte sind kein Eingang. Bei den Beispielen: `.a-check.yml`, die
     Sollform-Datei, der aufgelöste `A_CHECK_REF`, Aufrufskript, Skript des Laufs, Beispieldateien mit erwarteter
     Menge; jedes Beispiel bringt die Dateien mit, auf die es zeigt, damit seine Befunde nicht an Projektquellen hängen.
   - c) **Jede Einheit:** die Hash-Funktion samt ihrer Eingangsliste.

   Alles Übrige ist kein Eingang, darunter `docs/`, `spec/` und `stempel/`.
5. **Hash-Funktion.** Eine Stelle für alle Einheiten. Die Dateimenge sind die versionierten und die neuen, nicht
   ignorierten Dateien (`git ls-files -co --exclude-standard`); Inhalt und Ausführbar-Bit kommen aus dem Arbeitsbaum,
   nie ein Zeitstempel. Die Serialisierung ist fest und hängt an keiner Ausgabeform eines Werkzeugs: Format-Version,
   Kennung, Betriebssystem und Architektur, dann je Datei in Byte-Ordnung Pfad, Art und SHA-256, durch NUL getrennt.
   Scheitert ein Werkzeug, fehlt einer Datei die Prüfsumme oder weicht die Selbstprobe ab (Fitness Function), endet sie
   mit Exit 2: Werkzeugfehler von `make gates`, nichts übernommen, kein Stempel. **Nicht stempelbar** — die Einheit
   fährt, bekommt keinen Stempel, der Bericht nennt den Grund — ist eine Einheit, unter deren Eingangspfaden ein
   symbolischer Link, ein Gitlink oder eine ignorierte Datei außerhalb von `build/`, `.gradle/` und `.kotlin/` liegt
   oder für deren Hülle Gradle ein Quell- oder Ressourcenverzeichnis außerhalb des Projektverzeichnisses nennt.
6. **Fester Rahmen der Test-Läufe.** `tools/repo/gradle.sh` endet mit Exit 2, wenn das Gradle-User-Home ein
   Init-Skript oder eine `gradle.properties` trägt. Gradle startet mit fester Umgebung (`PATH`, `HOME`, die Werte des
   Skripts), `TZ=UTC`, `LANG=C.UTF-8` und `--continue`; jeder Test-Task läuft in einem leeren Arbeitsverzeichnis
   außerhalb des Arbeitsbaums. Das Ergebnis eines Test-Tasks kommt aus seinem eigenen Testbericht, ohne Bericht ist es
   `ERROR`.
7. **Stempel.** Je Einheit eine eingecheckte Datei `stempel/<Kennung>` mit Format-Version, Kennung, Eingangs-Hash und
   `PASS`, ohne Rechner und Zeit. Sie schreibt allein der Lauf der Einheit nach beobachtetem `PASS`. Ein unpassender
   Stempel ist harmlos, die Einheit fährt; darum ist jede Auflösung eines Merge-Konflikts sicher, und ein Treiber in
   `.gitattributes`, eingerichtet von `make hooks-install`, behält die eigene Seite.
8. **Stichprobe statt Volllauf.** Jeder `make gates` fährt zusätzlich zwei Einheiten mit passendem Stempel, als gäbe es
   ihn nicht (bei weniger als zwei alle). Die Auswahl folgt dem Hash des Arbeitsbaums: Sie rotiert mit jedem neuen
   Stand und bleibt auf demselben gleich. Ist eine solche Einheit nicht `PASS`, löscht der Lauf ihren Stempel und
   `make gates` endet mit Exit 1, mit Einheit und Stempel. Einen Volllauf gibt es nicht, auch nicht zum Release oder zur
   Closure einer Welle. Ändern sich Hash-Funktion oder Eingangsliste, ändert sich nach Nr. 4 c) der Hash jeder Einheit,
   und jede fährt einmal; ebenso fahren alle Test-Einheiten bei einer Änderung am Rahmen nach Nr. 4 a). Ein eigenes
   Target dafür gibt es nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kein Stempel: jede Prüfung in jedem Lauf | Stärkster Beleg; kein Mechanismus, keine Lockerung; nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) ≈ 21 s (Summe der Messungen, geschätzt) | Jede Übergabe fährt alle Tests, auch nach einer reinen Doku-Änderung; wächst mit jedem Test und jedem Fixture-Satz; gegen die Vorgabe, nichts unnötig zu fahren |
| B — Up-to-date-Prüfung und lokaler Build-Cache von Gradle | Kein eigener Code; Gradle kennt die Eingänge eines Test-Tasks genauer | Gilt je Arbeitsbaum und Rechner, nicht über Git; im Review unsichtbar; deckt keinen Fixture-Satz außerhalb von Gradle; blind für `gradlew`, Umgebung und Init-Skripte (Probe) |
| C — Stempel mit Volllauf vor Release und zur Closure einer Welle (vorige Fassung) | Prüft die Vollständigkeit des Hashes regelmäßig ganz | Gegen die Vorgabe; der Volllauf wächst mit dem Framework zu stundenlangen Läufen und hält Release und Closure auf |
| D — Stempel ohne Gegenprobe | Billigste Form | Ein verdeckter Eingang bleibt für immer unentdeckt; kein Signal, ob der Hash trägt |
| E — Entfernter Cache, Ergebnisse eines CI-Runners oder Test-Impact je Testklasse | Teilt Ergebnisse bzw. wählt feiner | Kein Runner; Dienst und Netz im Gate-Lauf gegen [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md); eine Analyse je Klasse übersieht Reflexion und Ressourcen still |
| **F — Stempel je Einheit, Fixture-Satz allein über den Prüfer, rotierende Stichprobe (gewählt)** | Über alle Klone und Rechner per Git, ohne Dienst und Netz; jede Übernahme im Diff sichtbar und nachrechenbar; eine Code-Änderung fährt keinen Fixture-Satz; die Stichprobe prüft die Behauptung des Hashes laufend und billig | Eigener Code für Hash, Hülle und Stichprobe; ein verdeckter Eingang hält, bis die Stichprobe die Einheit trifft; Hash über Quelltext gröber als Gradle über Klassendateien |

## Umfang der Ablösung

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted); alles Übrige von Nr. 5 gilt weiter, Gegenlauf,
Stichprobe und Release-Verhalten entscheidet Nr. 8:

| Stelle | Ausgang |
|---|---|
| Nr. 5, „und vom Arbeitsbaum die Dateien, die a-check in der Kopie liest …“ bis „sonst fährt der Lauf (≈ 1 s)“ | abgelöst durch Nr. 4 b): Eingang allein der Prüfer, die Beispiele bringen ihre Ziele mit |
| §Konsequenzen, „Der Stempel der Beispiele hält nur über Commits ohne Änderung an den gelesenen Dateien“ | abgelöst: Er hält über jede Änderung außerhalb des Prüfers |
| Fitness Function, Zeile „Stempel der Beispiele“, soweit „jeder Eingang aus Nr. 5“ die Projektquellen meint | abgelöst: Eine Änderung an Projektquellen ändert den Hash nicht |

## Befunde der Belege

| Befund | Ausgang |
|---|---|
| w1 #1 neue, nicht versionierte Datei | gelöst: Dateimenge aus dem Arbeitsbaum (Nr. 5) |
| w1 #2 `spec/specification.md` als Eingang von `architecture-check` | entfällt: `architecture-check` nie gestempelt (Nr. 3), Regeln in `.a-check.yml` |
| w1 #3 Regeldaten unter `tools/repo/architecture/` | entfällt durch [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3; Konfiguration und Sollform sind Eingang (Nr. 4 b)) |
| w1 #4 `build.gradle.kts` außerhalb der Projekte | entfällt: `architecture-check` nie gestempelt; Beispiele bringen ihre Build-Dateien mit |
| w1 #5 Init-Skript im Gradle-User-Home | gelöst: Nr. 6 |
| w1 #6 Datum gegen das Ablaufdatum einer Ausnahme | entfällt durch [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f): keine Ausnahme |
| w1 #7 `gradlew` | gelöst: Rahmen (Nr. 4 a)) |
| w1 #8 `TZ`, `LANG`, `LC_ALL` | gelöst: Nr. 6; die Uhrzeit ist akzeptiertes Negativ |
| w1 #9 nur die erste rote Einheit genannt | gelöst: `--continue`, Ergebnis je Testbericht (Nr. 6) |
| w1 #10 Übersetzen ohne Einheit | gelöst: Übersetzen und Durchstich nie gestempelt (Nr. 3) |
| H1 Hash-Funktion degeneriert still (BusyBox) | gelöst: Exit 2 und Selbstprobe (Nr. 5, Fitness Function) |
| H2 Projektkante über Variable, `build-logic`, `project(path = …)` | gelöst: Hülle aus dem aufgelösten Graphen (Nr. 4 a)) |
| H3 symbolischer Link nach außen oder nach `docs/` | gelöst: nicht stempelbar (Nr. 5) |
| H4 Test liest Dateien außerhalb seiner Menge | gelöst für relativen Pfad (Nr. 6), projekteigenes Markdown (ganzes Projektverzeichnis) und Ressourcenverzeichnis außerhalb (nicht stempelbar); Rest akzeptiertes Negativ |
| H5 Make-Ebene setzt `A_CHECK_REF` neu | gelöst: Make-Kette im Rahmen (Nr. 4 a)), aufgelöster Pin im Eingang der Fixture-Sätze (Nr. 4 b)) |
| H6 a-check liest mehr Baum, als gehasht wird | entfällt für `architecture-check`, nie gestempelt; die Beispiele bringen ihre Dateien mit (Nr. 4 b)), was der Lauf darüber hinaus liest, steht als Negativ in §Konsequenzen |
| Merge-Konflikte an 31 Architektur-Stempeln | entfällt: eine Einheit für die Beispiele, ohne Projektquellen; Treiber (Nr. 7) |
| `core.autocrlf`, Dateiname mit Zeilenumbruch | akzeptiert: sicher, die Einheit fährt; NUL-Trennung (Nr. 5) |

## Konsequenzen

- Positiv: Nach einer reinen Doku-Änderung fahren außer den nie gestempelten Prüfungen nur die zwei Einheiten der
  Stichprobe; nach einer Code-Änderung dazu die Tests des Projekts und der Projekte, die es erreichen, kein
  Fixture-Satz; nach einer Änderung am Prüfer allein dessen Fixture-Satz. Stempel gelten per Git über alle Klone und
  Rechner. Die Dauer des Übersetzens ohne Testlauf ist nicht gemessen, obere Grenze die 13,8 s von `make test`.
- Negativ, akzeptiert, Trigger je ein Fund der Stichprobe: Ein verdeckter Eingang — die Uhrzeit, ein Test, der über die
  Lage seines Klassenpfads oder einen absoluten Pfad liest, Werkzeugzustand außerhalb von Nr. 6 —, eine Befundmenge
  eines Fixture-Satzes, die doch an einer Projektquelle hängt, und ein von Hand geschriebener Stempel mit passendem
  Hash halten ein `PASS`, bis die Stichprobe die Einheit trifft oder ihr Eingang sich ändert. Grund: Das Erste ist ein
  Testfehler oder ein Eingriff in den Rechner; beim Zweiten läuft `architecture-check` immer auf dem echten Baum, ein
  veraltetes Beispiel belegt den Prüfer, nicht den Code; das Dritte steht im Diff und verbietet die Hard Rule, ein
  Wächter auf `stempel/` ist nur Kandidat (Baseline-Regelwerk `modul-13-quality-gates.md` §Guard-Härtung).
- Negativ, akzeptiert: Ob ein Test eine Testumgebung startet, erkennt der Lauf nicht. Liegt ein solcher Test doch im
  Test-Task nach Nr. 2 a), hält sein Stempel ein altes `PASS`, wenn sich die Umgebung außerhalb der Hülle ändert,
  etwa ein Image-Digest in einer Compose-Datei. Grund: Nr. 3 legt den Ort solcher Tests fest, das Review hält ihn;
  Trigger: ein solcher Test in einem Test-Task nach Nr. 2 a).
- Negativ: Bei N gestempelten Einheiten trifft die Stichprobe eine bestimmte im Mittel nach etwa N/2 neuen Ständen
  (heute N ≈ 14). Akzeptiert: Sie ist Gegenprobe des Hashes, kein Ersatz des Laufs.
- Negativ: Überapproximation — Markdown und Testquellen erreichter Projekte, Kommentare in Build-Dateien,
  Ausführbar-Bit, Zeilenenden — fährt Einheiten, deren Ergebnis sich nicht ändern kann. Akzeptiert, die Richtung ist
  sicher; Trigger: weniger als ein Viertel übernommen.
- Ein Release übernimmt gestempelte Test-Tasks und Fixture-Sätze; Contract-Tests, E2E-Läufe und Publikations-Gates
  sind nie gestempelt (Nr. 3), das Lastenheft bleibt unberührt.
- Folgepflicht (Spezifikation, vor jeder Übernahme): ein Eintrag in §7 mit eigener `SPEC`-Kennung für Nr. 2 bis 8 und
  `make stempel-check`, der das übernommene `PASS` mit Herkunft gegenüber `SPEC-121` Nr. 2, `SPEC-111` und `SPEC-065`
  einordnet; dazu die Zeile von `SPEC-024`. Bis er steht, wird nichts übernommen.
- Folgepflicht (Code und Harness): Hash-Funktion und Stichprobe; Rahmen nach Nr. 6 in `tools/repo/gradle.sh` und
  `build-logic`, dessen Kommentar an den Test-Tasks die Übernahme nennt; Beispiele mit ihren Zielen (Nr. 4 b)); Zeile
  in `harness/README.md` §Sensors; Werkzeuge der Hash-Funktion im Inventar der Umgebungsprüfung; Treiber in
  `.gitattributes` und `make hooks-install`; in `AGENTS.md` die Hard Rule „Einen Stempel schreibt allein der Lauf
  seiner Einheit“, Auflösungs-Trigger: diese ADR wird `Deprecated` oder abgelöst.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Selbstprobe der Hash-Funktion, vor jeder Berechnung in `make gates` | Ein fester kleiner Baum ergibt seinen bekannten Hash; je eine Mutation — ein Byte, eine neue nicht versionierte Datei, das Ausführbar-Bit — ergibt einen anderen; ein symbolischer Link und eine ignorierte Datei ergeben „nicht stempelbar“. Rot (Exit 2) macht sie ein Werkzeugsatz, unter dem eine Prüfsumme fehlt oder abweicht, etwa BusyBox ohne `find -printf` | `make stempel-check` |
| Stempel-Prüfung | Jede Datei in `stempel/` ist der Stempel einer Einheit nach Nr. 2 im festen Format mit `PASS`. Rot machen sie ein Stempel für eine Prüfung aus Nr. 3, ein `FAIL`, der Stempel einer entfernten Einheit, ein unbekanntes Feld | `make stempel-check` |
| Stichprobe (Nr. 8) | Zwei Einheiten mit passendem Stempel fahren je Lauf. Rot macht sie ein von Hand geschriebener, passender Stempel für einen fehlschlagenden Test, sobald die Auswahl ihn trifft | `make gates` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Stichprobe eine Einheit nicht `PASS` findet, deren Stempel passte (Messgröße: ein Fall) — der Hash ist
  unvollständig, der Stempel stammt nicht aus einem Lauf oder ein Test wackelt;
- `make gates` im Mittel einer Welle weniger als ein Viertel der stempelbaren Einheiten übernimmt — dann trägt der
  Mechanismus seine Kosten nicht, und die ADR wird `Deprecated`;
- `make gates` mit gültigen Stempeln im Mittel einer Welle länger als 60 s braucht;
- mehr als ein Viertel der Einheiten nach Nr. 5 nicht stempelbar ist;
- in einer Welle mehr als fünf Merge-Konflikte unter `stempel/` von Hand aufgelöst werden;
- ein CI-Runner oder ein anderer Schreiber als der Agent des Laufs hinzukommt, ein zweiter Mensch schreibt oder eine
  zweite Plattform hinzukommt.

## Belege

[`belege/0070/`](belege/0070/README.md): Probe der ersten Fassung, Angriffsrunde eines zweiten Rechners
([`angriffe-w3/`](belege/0070/angriffe-w3/README.md), H1 bis H6) und Laufzeit je Target
([`laufzeit.md`](belege/0070/laufzeit.md)). Nicht gemessen: Stichprobe, Eingang nach Nr. 4 b), Übersetzen ohne Testlauf.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |
| 2026-12-01 | Überarbeitet nach Probe, Angriffsrunde und Laufzeitmessung, weiter Proposed | [`belege/0070/`](belege/0070/README.md) |
| 2026-12-01 | Gekürzt und umgestellt nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), weiter Proposed: rotierende Stichprobe statt Volllauf, Fixture-Sätze allein über den Prüfer (Teilablösung von Nr. 5 der 0069), `architecture-check` nie gestempelt, Ausgang je Befund | — |
| 2026-12-01 | Accepted nach kurzer Durchsicht in getrenntem Kontext: Tests mit Testumgebung in eigenem Task (Nr. 3) samt Negativ, Gegenlauf auch bei geändertem Rahmen (Nr. 8), Zeile H6, wackelnder Test im ersten Trigger | Review-Report vom 2026-12-01 auf dem Zweig `review-0070` — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
