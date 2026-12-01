# ADR-0070: Eingecheckte Stempel je Prüfeinheit

**Status:** Proposed

**Datum:** 2026-12-01

**Autor:** Claude Code

**Bezug:**
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0057](0057-laufzeitversionen-je-baustein.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

`make gates` fährt in jedem Lauf jede Prüfung vollständig. Die Konvention der JAR-Artefakte in `build-logic` schaltet
die Up-to-date-Prüfung von Gradle für jeden Test-Task ab; `make test` testet jedes Artefakt auf jeder JDK ab seinem
Übersetzungsziel ([ADR-0057](0057-laufzeitversionen-je-baustein.md)); `make architecture-fixtures` fährt jedes
Fixture in einer eigenen Kopie des Arbeitsbaums mit a-check und Gradle
([ADR-0014](0014-solid-und-architecture-fitness-functions.md)). Agenten-Läufe fahren `make gates` vor jeder Übergabe,
mehrere Rechner arbeiten parallel auf eigenen Zweigen.

Gemessen ([`laufzeit.md`](belege/0070/laufzeit.md)): Ein Lauf am Stück dauert 633 s, davon 614 s die 41 Fixtures
(≈ 15 s Wandzeit je Fixture bei drei parallelen), 10,7 s `architecture-check`, 13,8 s `make test`, alle übrigen
Prüfungen ≈ 5,5 s. Die Last liegt bei den Fixtures, nicht bei den Tests.

Der einzige Nachweis eines Laufs ist heute der Hash über den ganzen Arbeitsbaum, den `record-gates` nach grünem
`make gates` unter `.harness/state/` ablegt: nicht eingecheckt, je Arbeitsbaum, gelesen vom Stop-Hook. Er sagt
„alles grün“ oder nichts, nicht, welche Prüfung welchen Inhalt deckt.

Was die Spezifikation dazu setzt: Nur `PASS` ist grün, `SKIPPED` blockiert einen Pflichtcheck
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2); es gibt keine
grünen Platzhalter ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)). Verbotene Abhängigkeiten
blockieren Pull Requests
([`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)). Ein
nicht ausgeführter Contract-Test oder E2E-Lauf blockiert die Freigabe
([`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)) — ein Release übernimmt also
nichts, unabhängig von dieser ADR. Jedes Negativfixture ist ein Testprojekt, das nur seine Kante einführt, und muss den
vorgesehenen Befund von `architecture-check` nachweisen
([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)); die Überführung der Befunde
samt Modulzuordnung aus der Konfiguration ist durch die Fixtures gedeckt
([ADR-0014](0014-solid-und-architecture-fitness-functions.md), Konsequenzen). `AGENTS.md` §3.6: Gates werden nicht
ohne ADR gelockert.

Eine Probe nach der ersten Fassung dieser ADR und die Angriffsrunde eines zweiten Rechners
([`belege/0070/`](belege/0070/README.md)) zeigen, wo ein Hash über die damals genannten Eingänge einen echten Stempel
für einen roten Stand übernimmt: neue, nicht versionierte Dateien; symbolische Links mit Ziel außerhalb der Menge;
Projektkanten, die ein Textmuster nicht sieht; Dateien, die ein Test zur Laufzeit liest; Zustand des
Gradle-User-Home; Make-Werte; eine Hash-Funktion, die bei einem anderen Werkzeugsatz still auf die Pfadliste
zurückfällt. Bei `architecture-check` verfehlte die Menge vier Eingänge, darunter `spec/specification.md`, den die
erste Fassung ausdrücklich ausnahm; und weil jede Projektänderung den Hash aller Architektur-Einheiten änderte,
kollidierten zwei Zweige mit Änderungen an verschiedenen Projekten an allen diesen Stempeln. Über zwei Rechner mit
demselben Werkzeugsatz war die Ausgabe byte-gleich; verglichen ist dabei ein Hash von 43.

Annahmen: eine Plattform, Linux x86_64, und gepinnte Werkzeuge
([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)); ein schreibender Mensch plus Agenten; kein CI-Runner;
Tests laufen ohne Netz, weil der Aufruf von Gradle HTTP und HTTPS auf einen geschlossenen Port lenkt.

## Entscheidung

Wir wählen **eingecheckte, deterministische Stempel je Prüfeinheit für Test-Tasks und Negativfixtures, gebunden an
einen Hash über eine Eingangsmenge, die bei Fixtures zugleich deren Kopie ist, mit festem Rahmen der Läufe und einem
verbindlichen Volllauf**.

1. **Lockerung.** Eine Einheit mit unverändertem Eingangs-Hash zu übernehmen, statt sie auszuführen, ist eine Lockerung
   im Sinn von `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Die Schwelle bleibt — dieselben Tests und Regeln
   müssen grün sein —, aber der Beleg wechselt von *in diesem Lauf beobachtet* zu *aus einem früheren Lauf gefolgert*.
   Die Folgerung trägt nur, wenn der Hash jeden Eingang erfasst; das ist eine Behauptung, die falsch sein kann, und
   die Probe hat sie für die erste Fassung widerlegt. Daraus folgen die Grenzen in Nr. 2 bis 10.
2. **Prüfeinheiten (Positivliste).** Gestempelt werden allein:
   - a) je Gradle-Projekt mit Tests und je JDK, auf der es getestet wird, der Test-Task dieser JDK;
   - b) jedes Fixture von `architecture-fixtures` einzeln, Gegenproben eingeschlossen.

   Feiner als ein Test-Task, etwa je Testklasse, wird nicht gestempelt (Option D). Eine weitere Art von Einheit
   braucht eine Folge-ADR mit eigener Probe ihrer Eingänge: Die Probe hat gezeigt, dass die Eingangsmenge je Art
   eigens zu belegen ist.
3. **Nie gestempelt** — die Prüfung läuft in jedem `make gates`:
   - die Prüfungen der Umgebung und der Versionen (sie prüfen den Rechner, nicht das Repository), der Durchstich und
     jeder Test, der eine Testumgebung über Docker Compose, Netz oder einen laufenden Dienst braucht;
   - `make docs-check` und die Prüfung der Compose-Pins: Ihr Eingang ist der ganze Baum, ihr Lauf kurz;
   - `architecture-check`: Er liest jede Quelle im Bereich von a-check über den ganzen Baum (nicht nur in
     Projekten), jede `build.gradle.kts` des Baums, die Regeldaten unter `tools/repo/architecture/`, einen Abschnitt
     von `spec/specification.md`, das Image aus den Make-Werten und das Datum gegen das Ablaufdatum jeder Ausnahme.
     Eine Eingangsmenge dafür wäre fast der ganze Baum samt Datum, und der Lauf kostet ≈ 11 s;
   - das Übersetzen: `make test` übersetzt jedes Artefakt und jeden Quellsatz, samt `durchstich`, in jedem Lauf, auch
     wenn es jeden Test-Task übernimmt. Gradle darf dabei wie bisher die Übersetzung selbst als aktuell erkennen.

   Docker als Ausführer eines per Digest gepinnten Images ohne Netz und mit nur lesend eingebundenem Baum zählt als
   gepinntes Werkzeug, nicht als Zustand.
4. **Dateimenge.** Eine Datei gehört zum Arbeitsbaum, wenn sie versioniert oder neu und nicht ignoriert ist (die Menge
   von `git ls-files -co --exclude-standard`); Inhalt und Ausführbar-Bit kommen aus dem Arbeitsbaum, nie aus dem Index,
   nie Zeitstempel. Eine Einheit ist in diesem Lauf **nicht stempelbar** — sie fährt, der Lauf schreibt ihr keinen
   Stempel, der Bericht nennt den Grund —, wenn unter einem ihrer Eingangspfade liegt:
   - eine ignorierte Datei außerhalb der Build-Ausgaben `build/`, `.gradle/` und `.kotlin/`;
   - ein symbolischer Link, dessen aufgelöstes Ziel nicht in ihrer eigenen Eingangsmenge liegt; ein Link mit Ziel
     darin geht als Linktext ein;
   - ein Eintrag, der weder Datei noch Link ist, etwa ein Gitlink.
5. **Hash-Funktion.** Eine einzige Stelle berechnet ihn für alle Einheiten. Ihre Serialisierung ist festgelegt und
   hängt nicht an der Ausgabeform eines Werkzeugs: Format-Version, Kennung der Einheit, Betriebssystem und
   Architektur, ihr eigener Inhalt, dann je Datei in Byte-Ordnung des Pfads Pfad, Art (Datei, ausführbar, Link) und
   SHA-256 des Inhalts bzw. Linktexts, Pfade durch NUL getrennt. Sie endet mit Exit 2, wenn ein Werkzeug oder Schritt
   scheitert, eine Datei der Liste keine Prüfsumme hat oder ihre Selbstprobe abweicht: Vor jeder Berechnung hasht sie
   einen festen kleinen Baum und vergleicht mit dessen bekanntem Hash. Exit 2 ist ein Werkzeugfehler von `make gates`;
   kein Ergebnis wird übernommen, kein Stempel geschrieben. Ein stilles „fehlt“ gibt es nicht. Die Werkzeuge, die sie
   ruft, stehen im Inventar der Umgebungsprüfung.
6. **Eingänge.**
   - **Rahmen jeder Einheit:** `build-logic/`, `settings.gradle.kts`, `build.gradle.kts` und `gradle.properties` der
     Wurzel, `gradle/` ganz, `gradlew`, `tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`, die Make-Kette
     (`Makefile`, jede `*.mk` im Wurzelverzeichnis, `harness/mk/*.mk`) und die Hash-Funktion.
   - **Test-Einheit:** dazu das ganze Verzeichnis jedes Projekts ihrer Hülle ohne Build-Ausgaben, Markdown und
     Testquellen eingeschlossen. Die Hülle ist das Projekt selbst und jedes Projekt, das Gradle als Komponente in
     einem aufgelösten Klassenpfad des Test-Tasks oder der Übersetzung eines Quellsatzes des Projekts nennt — aus dem
     aufgelösten Graphen, netzlos, kein Textmuster. Nennt Gradle für einen Quellsatz eines Projekts der Hülle ein
     Quell- oder Ressourcenverzeichnis außerhalb seines Projektverzeichnisses, ist die Einheit nicht stempelbar. Die
     Abfrage darf zwischengespeichert werden, Schlüssel ist der Hash des Rahmens und aller Build-Dateien; scheitert
     sie, gilt Nr. 5 (Exit 2).
   - **Fixture:** genau die Dateien seiner Kopie (Nr. 7) und der aufgelöste Wert von `A_CHECK_REF`, wie ihn das
     Skript beim Lauf erhält.
   - **Kein Eingang** ist alles übrige, darunter `docs/`, `spec/` außer dem Abschnitt in Nr. 7, Markdown außerhalb der
     Projektverzeichnisse und `stempel/`. Eine Änderung allein dort übernimmt jede Einheit.
7. **Die Kopie eines Fixtures ist seine Eingangsmenge.** `architecture-fixtures` baut sie aus derselben Liste, über die
   der Hash geht: der Rahmen aus Nr. 6; jede Datei namens `build.gradle.kts` oder `gradle.properties` außerhalb von
   `docs/`, `.harness/` und den Build-Ausgaben; `.a-check.yml`; `tools/repo/architecture-check.sh` und
   `tools/repo/architecture-fixtures.sh`; `tools/repo/architecture/` ohne `fixtures/`, darin `ausnahmen.txt` ohne
   Einträge; aus `spec/specification.md` der Abschnitt `SPEC-279` von seiner Überschrift bis vor die nächste
   gleichrangige oder höhere; das Verzeichnis des Fixtures. Die Quellen der Projekte liegen nicht in der Kopie; das
   Fixture bringt seine Kante mit (`baum/`, `aenderung.sh`). Was die Kopie nicht trägt, kann die Prüfung im Fixture
   nicht lesen: Fehlt ihr ein Eingang, weicht das Fixture sichtbar ab, statt unter einem Stempel still zu bestehen.

   Das Fixture fährt `architecture-check` dieses Repositorys mit dessen Konfiguration, Regeldaten, Projektmenge und
   Build-Dateien und führt genau seine Kante ein; das erfüllt
   [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) und lässt die Deckung der
   Überführung durch die Fixtures nach [ADR-0014](0014-solid-und-architecture-fitness-functions.md) bestehen. Ob ein
   Fixture zusätzlich zeigt, dass die Kante zwischen den echten Quellen gefunden wird, deckt `architecture-check`
   selbst, der nach Nr. 3 immer läuft. Besteht ein Fixture auf dieser Kopie nicht, wohl aber auf der Kopie des ganzen
   Arbeitsbaums, läuft es auf dieser wie bisher und ist nicht stempelbar.

   Wie viele Fixtures parallel laufen (`FIXTURE_JOBS`), entscheidet diese ADR nicht; der Wert ist ein Parameter des
   Skripts ohne Wirkung auf Ergebnis und Eingänge.
8. **Fester Rahmen der Läufe.** `tools/repo/gradle.sh` endet mit Exit 2, wenn das Gradle-User-Home ein Init-Skript
   (`init.d/`, `init.gradle`, `init.gradle.kts`) oder eine `gradle.properties` trägt. Gradle startet mit einer
   Umgebung aus fester Liste (`PATH`, `HOME` und die Werte, die das Skript selbst setzt), Zeitzone UTC und Sprache
   `C.UTF-8`; die Test-JVM erbt nur diese. Jeder Test-Task einer Einheit nach Nr. 2 a) läuft in einem leeren
   Arbeitsverzeichnis außerhalb des Arbeitsbaums, je Lauf neu: Ein relativer Pfad eines Tests löst nicht mehr gegen
   das Repository auf. Nicht erfasst bleiben die Uhrzeit und ein Test, der sich den Weg ins Repository absichtlich aus
   der Lage seines Klassenpfads sucht; beides ist ein Testfehler, kein Eingang (akzeptiertes Negativ, Konsequenzen).
9. **Stempel und Merge.** Je Einheit eine Datei im Verzeichnis `stempel/` im Wurzelverzeichnis, eingecheckt; der
   Dateiname ist die Kennung der Einheit. Inhalt: Format-Version, Kennung, Eingangs-Hash, Ergebnis `PASS`; kein
   Rechner, keine Zeit, kein Hash des Protokolls. Ein Stempel, dessen Hash nicht zum Stand passt, ist harmlos: Die
   Einheit fährt. Darum ist jede Auflösung eines Konflikts an `stempel/` sicher — die eigene Seite, die fremde oder
   Löschen. `.gitattributes` weist `stempel/` einen Merge-Treiber zu, der die eigene Seite ohne Konflikt behält;
   `make hooks-install` richtet ihn ein. Ohne den Treiber löst man von Hand, gleich wie.
10. **Schreiben, Lesen, Volllauf.** Einen Stempel schreibt allein der Lauf der Einheit nach beobachtetem `PASS`, über
    die Hash-Funktion aus Nr. 5 — nie von Hand, nie nach `FAIL` oder `ERROR`, nie für eine nicht stempelbare Einheit.
    Gradle läuft mit `--continue`; das Ergebnis eines Test-Tasks kommt aus dessen eigenem Testbericht, ein Task ohne
    Bericht ist `ERROR`. `make gates` übernimmt bei gleichem Hash und fährt sonst; ein übernommenes Ergebnis ist `PASS`
    mit ausgewiesener Herkunft (Kennung und Hash des Stempels), kein `SKIPPED`. Der Stempel wird nicht signiert: Den
    Schlüssel hielte derselbe Lauf, der ihn auch von Hand schreiben könnte. `make gates-full` fährt jede Einheit ohne
    Rücksicht auf Stempel, schreibt sie neu und meldet jede Einheit, deren Stempel vor dem Lauf passte und die jetzt
    nicht `PASS` ist (Exit 1), mit Einheit und Stempel. Verbindlich ist er vor jedem Release, zur Closure jeder Welle
    und nach jeder Änderung der Hash-Funktion oder der Eingangsmengen. `make gates` bleibt das eine Gate;
    `record-gates` und der Stop-Hook bleiben, wie sie sind, und der lokale Nachweis deckt die neuen Stempel mit.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: jeder Lauf fährt jede Prüfung | Stärkster Beleg: jedes Ergebnis ist in diesem Lauf beobachtet; kein neuer Mechanismus, keine Lockerung | Gemessen 633 s je Lauf, 614 s davon Fixtures; jede Übergabe eines Agenten zahlt sie, auch nach einer reinen Änderung der Dokumentation; parallele Zweige fahren dieselben Prüfungen auf demselben Stand mehrfach |
| B — Lokaler Build-Cache von Gradle, Abschalten von `upToDateWhen { false }` | Kein eigener Code; Gradle kennt die Eingänge eines Test-Tasks nach Inhalt des Klassenpfads genauer als eine Dateiliste | Dieselbe Lockerung, also ebenfalls ADR-pflichtig; gilt je Rechner, nicht zwischen den Rechnern der Gruppe; nicht eingecheckt, also im Review unsichtbar; deckt nicht die Fixtures aus Bash und a-check, die die Laufzeit tragen; blind für `gradlew`, Umgebung und Init-Skripte (Probe) |
| C — Entfernter Build-Cache | Teilt Ergebnisse zwischen Rechnern; Eingänge wie bei B | Braucht einen Dienst, Zugangsdaten und Netz im Gate-Lauf, gegen die netzlosen Gates ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)); Vertrauen in jeden, der in den Cache schreibt; Fixtures nicht gedeckt |
| D — Test-Impact-Analyse je Testklasse | Feinste Auswahl, größte Ersparnis bei den Tests | Die Tests kosten 13,8 s, die Ersparnis ist klein; die Auswahl hängt an einer Analyse, die Reflexion, `ServiceLoader` und Ressourcen übersehen kann; ein Fehlgriff bleibt still; ein weiteres Werkzeug zum Pinnen |
| E — Ergebnis als Artefakt eines CI-Laufs statt eingecheckt | Der Schreiber ist ein Runner, nicht der Agent, der den Stempel auch fälschen könnte | Es gibt keinen CI-Runner; der Abruf braucht Netz im Gate-Lauf; Artefakte verfallen; ein neuer Runner ist ein Trigger von [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| **F — Eingecheckte deterministische Stempel für Test-Tasks und Fixtures, Kopie des Fixtures gleich Eingangsmenge, fester Rahmen, Volllauf (gewählt)** | Wirkt über alle Klone und Rechner per Git, ohne Dienst und ohne Netz; jede Übernahme ist im Diff sichtbar und nachrechenbar; beim Fixture ist die Menge der Dateien im Repository durch Bau vollständig; die breiteste und billigste Einheit (`architecture-check`) läuft immer; der Volllauf prüft die Behauptung nach | Eigener Code für Hash, Hülle, Kopie und Stempel; ein verdeckter Eingang außerhalb des Repositorys oder ein von Hand geschriebener Stempel bleibt bis zum nächsten Volllauf unentdeckt; Hash über Quelltext ist gröber als über Klassendateien |

Teilfrage zu den Fixtures — worauf ein Fixture läuft:

| Option | Pro | Contra |
|---|---|---|
| K1 — Kopie des ganzen Arbeitsbaums wie heute, nur mehr Parallelität | Ändert nicht, was ein Fixture belegt; `FIXTURE_JOBS` gibt es schon | Der Hash jedes Fixtures hängt an allen Projektquellen: Jede Änderung an Code fährt alle Fixtures (hochgerechnet ≈ 10,5 min), Parallelität teilt das nur durch einen Faktor von wenigen Kernen; zwei Zweige mit Code-Änderungen kollidieren an jedem Fixture-Stempel; eine Quelle im Bereich von a-check außerhalb der Projekte bleibt ungehasht im Fixture (H6) |
| K2 — Fester kleiner Baum mit eigenem, eingefrorenem Prüfaufbau | Hash nur über Skript, Regeln, Digest und Fixture; kürzeste Läufe | Das Fixture belegt dann den Prüfer an einem Modell-Repository, nicht die Konfiguration dieses Repositorys, deren Deckung [ADR-0014](0014-solid-und-architecture-fitness-functions.md) den Fixtures zuschreibt; ein zweites Gerüst der Module driftet gegen `settings.gradle.kts` und die Regeldaten. Berührt eine angenommene ADR und wird hier nicht entschieden |
| **K3 — Kopie aus der Eingangsmenge: Prüfaufbau dieses Repositorys ohne Projektquellen (gewählt)** | Hash unabhängig von Projektquellen: Code-Änderungen fahren kein Fixture und kollidieren nicht an Fixture-Stempeln; die Menge ist durch Bau vollständig, H6 entfällt für Fixtures; Gradle übersetzt nur die Quellen des Fixtures; weiterhin Konfiguration und Projektmenge dieses Repositorys | Änderungen an Build-Dateien, `build-logic`, Regeldaten oder `SPEC-279` fahren weiter alle Fixtures; die Dauer eines Fixtures auf dieser Kopie ist nicht gemessen; ein Fixture, das echte Quellen braucht, fällt auf die volle Kopie zurück und wird nicht gestempelt |

## Konsequenzen

- Positiv: Hochrechnung aus [`laufzeit.md`](belege/0070/laufzeit.md) für `make gates` mit gültigen Stempeln. Allein
  `docs/` geändert: übrige Prüfungen ≈ 5,5 s, Hash ≈ 2,5 s, `architecture-check` 10,7 s und ein Gradle-Lauf, der nur
  übersetzt (nicht gemessen, höchstens die 13,8 s von `make test`) — zusammen ≈ 19 bis 33 s statt ≈ 10 s nach der
  ersten Fassung, weil `architecture-check` jetzt immer läuft. Code in einem Projekt geändert: dazu die Tests dieses
  Projekts und der Projekte, die es erreichen, kein Fixture — höchstens ≈ 33 s statt ≈ 10,5 min. Eine Änderung an
  Build-Dateien, `build-logic`, Regeldaten oder `SPEC-279` fährt alle Fixtures; wie lange sie auf der Kopie nach Nr. 7
  brauchen, ist nicht gemessen, obere Grenze die heutigen 614 s.
- Positiv: Parallele Zweige teilen Ergebnisse über Git; derselbe Stand ergibt byte-gleiche Stempel; Code-Änderungen
  an verschiedenen Projekten kollidieren an keinem Fixture-Stempel.
- Negativ: Ein verdeckter Eingang außerhalb des Repositorys — die Uhrzeit, ein Test, der sich über die Lage seines
  Klassenpfads ins Repository liest, ein Werkzeugzustand außerhalb des Rahmens aus Nr. 8 — hält ein übernommenes
  `PASS` bis zum nächsten Volllauf. Akzeptiertes Negativ: Die bekannten Klassen schließen Nr. 4 bis 8; was bleibt,
  ist ein Testfehler oder ein Eingriff in den Rechner, und der Volllauf findet ihn spätestens vor Release und zur
  Closure der Welle; ein Fund ist Trigger dieser ADR.
- Negativ: Ein von Hand geschriebener Stempel mit passendem Hash geht durch `make gates`. Akzeptiertes Negativ: Ein
  schreibender Mensch plus Agenten; die Änderung steht im Diff; der Volllauf nennt die Einheit. Ein Wächter gegen
  Schreibzugriffe auf `stempel/` ist nur Kandidat und wird erst nach Beobachtung gehärtet (Baseline-Regelwerk
  `modul-13-quality-gates.md` §Guard-Härtung).
- Negativ: Überapproximation — Testquellen und Markdown erreichter Projekte, Kommentare in `build-logic` und den
  Build-Dateien, ein anderes Ausführbar-Bit oder andere Zeilenenden fahren Einheiten, deren Ergebnis sich nicht
  ändern kann. Akzeptiertes Negativ: Die Richtung ist sicher; trägt der Mechanismus seine Kosten nicht mehr, greift
  der Trigger „weniger als ein Viertel übernommen“.
- Negativ: Klone mit anderer Git-Konfiguration der Zeilenenden (`core.autocrlf`) teilen keine Stempel, weil der
  Arbeitsbaum andere Bytes trägt. Akzeptiertes Negativ ohne eigenen Trigger: Die Richtung ist sicher (die Einheit
  fährt), und auf einem Rechner mit einem schreibenden Menschen ist die Konfiguration einmal zu setzen.
- Negativ: `architecture-check` kostet jeden Lauf ≈ 11 s. Akzeptiertes Negativ mit Trigger (Laufzeit), siehe unten.
- Negativ: Ein Fixture belegt nicht mehr, dass seine Kante neben den echten Quellen gefunden wird; das deckt der immer
  laufende `architecture-check`. Seine Ausnahmen-Daten sind seine eigenen (heute 2020 und 2099); ein Fixture, dessen
  Ausnahme zwischen Stempel und Lauf abläuft, hielte ein veraltetes Ergebnis. Akzeptiertes Negativ mit Trigger.
- Negativ: Jeder Commit, der Eingänge ändert, trägt Stempeldateien mit; ihre Zahl ist Projekte mit Tests mal JDKs plus
  Fixtures.
- Folgepflicht (Spezifikation, vor der Umsetzung von Nr. 10): ein Eintrag in Abschnitt 7 „Festlegungen der
  Harness-Werkzeuge“ mit eigener `SPEC`-Kennung: Kennungen der Einheiten, Ort und Format der Stempel, Dateimenge und
  Gründe für „nicht stempelbar“ (Nr. 4), Serialisierung und Selbstprobe der Hash-Funktion (Nr. 5), die Eingänge
  (Nr. 6), die Kopie eines Fixtures (Nr. 7) im Verhältnis zu
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures), der Rahmen (Nr. 8), die
  Targets `make gates-full`, `make stempel-check` und `make stempel-fixtures`, und das übernommene Ergebnis als
  `PASS` mit Herkunft im Verhältnis zu
  [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2 und zum Satz
  „keine grünen Platzhalter“ aus [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix); dazu die
  Zeile von `SPEC-024`. Bis der Eintrag steht, gilt SPEC-121 Nr. 2 wörtlich und keine Einheit wird übernommen.
- Folgepflicht (Code): Der Kommentar an den Test-Tasks in `build-logic`, nach dem ein Ergebnis aus einem früheren Lauf
  nicht zählt, ist mit der Umsetzung falsch und wird ersetzt; die Test-Tasks erhalten den Rahmen aus Nr. 8, ein Test,
  der heute relativ zu seinem Projektverzeichnis liest, liest über seinen Klassenpfad. `architecture-fixtures` baut
  die Kopie nach Nr. 7.
- Folgepflicht (Harness): je neues Target eine Zeile in `harness/README.md` §Sensors mit Bindung an diese ADR; die
  Sensor-Beschreibung von `architecture-check` nennt die Kopie nach Nr. 7 statt der Kopie des Arbeitsbaums; die
  Werkzeuge der Hash-Funktion im Inventar der Umgebungsprüfung; der Merge-Treiber in `.gitattributes` und in
  `make hooks-install`; in `AGENTS.md` die Hard Rule „Einen Stempel schreibt allein der Lauf seiner Einheit“,
  Auflösungs-Trigger: diese ADR wird `Deprecated` oder abgelöst; `make gates-full` als Schritt der Closure einer Welle
  und des Release-Ablaufs.
- Folgepflicht (bedingt, Folge-ADR zu [ADR-0014](0014-solid-und-architecture-fitness-functions.md)): Soll ein Fixture
  auf einem eingefrorenen, eigenen Prüfaufbau laufen (Option K2), entscheidet das eine Folge-ADR, die festlegt, was
  die Fixtures dann statt der Konfiguration dieses Repositorys belegen. Ohne diesen Bedarf entfällt sie.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Stempel-Prüfung (läuft in `make gates` nach den Einheiten, vor `record-gates`) | Jede Datei in `stempel/` ist der Stempel einer Einheit nach Nr. 2 in genau dem Format, mit Ergebnis `PASS`; jede Einheit, die der Lauf stempelbar fand, hat einen, und sein Hash ist der für den aktuellen Stand berechnete. Rot machen ihn: ein Stempel für eine Prüfung aus Nr. 3 (etwa `architecture-check` oder den Durchstich), ein Ergebnis `FAIL`, ein Stempel eines entfernten Projekts oder Fixtures, ein unbekanntes Feld, ein Hash, der nicht zum Stand passt | `make stempel-check` |
| Fixtures der Eingänge (läuft in `make gates`) | Je Eingangsklasse aus Nr. 6 und 7 ändert die Mutation eines Bytes in einer Kopie den Hash jeder betroffenen Einheit, darunter die gemessenen Fälle der Belege: neue Datei, Kante über Variable, über `build-logic` und über `project(path = …)`, Markdown im Projekt, `gradlew`, `repo.mk`, Wert von `A_CHECK_REF`, `SPEC-279`; nicht stempelbar machen eine ignorierte Datei, ein Link nach außen bzw. nach `docs/`, ein Quellverzeichnis außerhalb des Projekts; Exit 2 machen ein Werkzeugsatz, dessen Selbstprobe abweicht, und ein Init-Skript im Gradle-User-Home. Gegenproben: eine Änderung unter `docs/` oder in `spec/` außerhalb von `SPEC-279` ändert keinen Hash, eine Projektquelle keinen Fixture-Hash, Fixture A nicht den Hash von Fixture B, ein Projekt nicht den Hash eines Projekts, das es nicht erreicht; die Kopie eines Fixtures enthält keine Datei außerhalb seiner Hash-Liste; zwei Berechnungen auf demselben Stand ergeben denselben Hash. Rot macht ihn: eine Eingangsklasse fehlt in der Hash-Funktion, etwa `gradle/verification-metadata.xml` | `make stempel-fixtures` |
| Volllauf | Eine Einheit, deren Stempel vor dem Lauf passte, ist nicht `PASS`: Befund mit Einheit und Stempel, je Einheit, auch wenn mehrere rot sind. Rot macht ihn: ein von Hand geschriebener, passender Stempel für eine Einheit mit fehlschlagendem Test | `make gates-full` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Volllauf eine Einheit nicht `PASS` findet, deren Stempel passte (Messgröße: ein Fall) — der Hash ist
  unvollständig oder der Stempel stammt nicht aus einem Lauf;
- ein CI-Runner oder ein anderer Schreiber hinzukommt, der nicht der Agent des Laufs ist (Option E wird möglich);
- mehr als ein Mensch schreibt oder eine zweite Plattform hinzukommt;
- in einer Welle mehr als fünf Merge-Konflikte an `stempel/` von Hand aufgelöst werden — der Treiber aus Nr. 9 fehlt
  oder trägt nicht;
- `make gates` in einer Welle im Mittel weniger als ein Viertel der stempelbaren Einheiten übernimmt — dann trägt der
  Mechanismus seine Kosten nicht und die ADR wird `Deprecated`;
- `architecture-check` im Mittel einer Welle länger als 60 s läuft — dann trägt Nr. 3 die Kosten nicht mehr;
- ein Fixture eine Ausnahme trägt, deren Ablaufdatum in der Zukunft, aber weniger als zehn Jahre nach dem Lauf
  liegt;
- mehr als ein Viertel der Fixtures nach Nr. 7 auf die Kopie des ganzen Arbeitsbaums zurückfällt.

## Belege

[`belege/0070/`](belege/0070/README.md): Probe der ersten Fassung (Determinismus über Klone, Gradle als Orakel der
Test-Einheiten, Eingänge der Architektur-Einheiten, gefälschte und verdeckte Stempel, Ersparnis), die Angriffsrunde
eines zweiten Rechners ([`angriffe-w3/`](belege/0070/angriffe-w3/README.md): Determinismus über Rechner, harte Befunde
H1 bis H6, Merge) und die Laufzeit je Target ([`laufzeit.md`](belege/0070/laufzeit.md)). Darauf stützen sich Nr. 3
bis 9. Gemessen ist die erste Fassung; die Kopie nach Nr. 7 und ihre Dauer sind nicht gemessen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |
| 2026-12-01 | Überarbeitet nach Probe, Angriffsrunde und Laufzeitmessung, weiter Proposed: `architecture-check` nie gestempelt, Kopie des Fixtures gleich Eingangsmenge, Dateimenge aus dem Arbeitsbaum, Hülle aus dem aufgelösten Graphen, Rahmen und Hash-Funktion geschärft, Merge-Treiber | [`belege/0070/`](belege/0070/README.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
