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
[`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

`make gates` fährt in jedem Lauf jede Prüfung vollständig. Die Konvention der JAR-Artefakte in `build-logic` schaltet
die Up-to-date-Prüfung von Gradle für jeden Test-Task ab; `make test` testet jedes Artefakt auf jeder JDK ab seinem
Übersetzungsziel ([ADR-0057](0057-laufzeitversionen-je-baustein.md)); `make architecture-fixtures` fährt heute 30
Fixtures, jedes in einer eigenen Kopie des Arbeitsbaums mit a-check und Gradle
([ADR-0014](0014-solid-und-architecture-fitness-functions.md)). Mit jeder Anforderung wächst die Zahl der Tests; in
Repositorys vergleichbarer Art brauchen tausend und mehr Tests Stunden für einen Lauf (Angabe des Auftrags, in diesem
Repository nicht gemessen). Agenten-Läufe fahren `make gates` vor jeder Übergabe, mehrere Rechner arbeiten parallel auf
eigenen Zweigen.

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
nichts, unabhängig von dieser ADR. `AGENTS.md` §3.6: Gates werden nicht ohne ADR gelockert.

Annahmen: eine Plattform, Linux x86_64, und gepinnte Werkzeuge
([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)); ein schreibender Mensch plus Agenten; kein CI-Runner;
Tests laufen ohne Netz, weil der Aufruf von Gradle HTTP und HTTPS auf einen geschlossenen Port lenkt.

## Entscheidung

Wir wählen **eingecheckte, deterministische Stempel je Prüfeinheit, gebunden an einen Hash über deren vollständig
erfassbare Eingänge, mit einer Positivliste stempelbarer Einheiten und einem verbindlichen Volllauf**.

1. **Lockerung.** Eine Einheit mit unverändertem Eingangs-Hash zu übernehmen, statt sie auszuführen, ist eine Lockerung
   im Sinn von `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Die Schwelle bleibt — dieselben Tests und Regeln
   müssen grün sein —, aber der Beleg wechselt von *in diesem Lauf beobachtet* zu *aus einem früheren Lauf gefolgert*.
   Die Folgerung trägt nur, wenn der Hash jeden Eingang erfasst, und das ist selbst eine Behauptung, die falsch sein
   kann. Die Lesart „keine Lockerung, solange gleicher Hash gleiche Eingaben garantiert“ setzt voraus, was die Fitness
   Function erst belegen muss; sie würde genau diese Behauptung von der ADR-Pflicht ausnehmen. Daraus folgen die
   Grenzen in Nr. 2 bis 8.
2. **Prüfeinheiten.** Gestempelt werden allein:
   - a) je Gradle-Projekt mit Tests und je JDK, auf der es getestet wird, der Test-Task dieser JDK;
   - b) `architecture-check` als Ganzes;
   - c) jedes Fixture von `architecture-fixtures` einzeln.

   Feiner als ein Test-Task, etwa je Testklasse, wird nicht gestempelt: Welche Quellen eine einzelne Klasse liest,
   wüsste nur eine Analyse der Abhängigkeiten je Klasse (Option D). Eine weitere Art von Einheit kommt über die
   Spezifikation hinzu, wenn sie Nr. 3 bis 5 erfüllt; eine Ausnahme von Nr. 3 bis 5 braucht eine Folge-ADR.
3. **Nie gestempelt** wird eine Prüfung, deren Ergebnis von Zustand außerhalb ihrer Eingänge abhängt: die Prüfungen
   der Umgebung und der Versionen (sie prüfen den Rechner, nicht das Repository), der Durchstich und jeder Test, der
   eine Testumgebung über Docker Compose, Netz oder einen laufenden Dienst braucht (Docker-Daemon als Host von Diensten,
   Bezug von Images, Ports, Zustand einer Datenbank). Ebenfalls nie gestempelt werden `make docs-check` und die Prüfung
   der Compose-Pins: Ihr Eingang ist der ganze Baum, ihr Lauf kurz, ein Stempel spart nichts. Docker als Ausführer
   eines per Digest gepinnten Images ohne Netz und mit nur lesend eingebundenem Baum, wie a-check in Nr. 2 b) und c),
   zählt als gepinntes Werkzeug, nicht als Zustand.
4. **Eingangs-Hash.** Eine einzige Stelle berechnet ihn für alle Einheiten, so wie `record-gates` und der Stop-Hook
   eine Hash-Funktion teilen. Er geht über sortierte Pfade, Dateiinhalte und das Ausführbar-Bit, nie über
   Zeitstempel. Eingänge sind:
   - bei einer Test-Einheit Quellen, Ressourcen und Build-Skript des Projekts und jedes Projekts, das es über
     Projektkanten transitiv erreicht — die Menge nennt Gradle aus dem Projektgraphen, keine handgepflegte Liste;
   - bei jeder Einheit `build-logic/`, die Build-Dateien im Wurzelverzeichnis (`settings.gradle.kts`,
     `build.gradle.kts`, `gradle.properties`), `gradle/libs.versions.toml`, `gradle/verification-metadata.xml`,
     `gradle/wrapper/` (Gradle-Version und Prüfsumme), `gradle/jvm-targets.properties`, `tools/repo/tool-pins.txt`
     (Version und Prüfsumme jeder JDK), das Skript, das die Einheit fährt, die Hash-Funktion selbst samt
     Format-Version des Stempels, Betriebssystem und Architektur;
   - bei den Architektur-Einheiten zusätzlich `a-check.mk` (Image per Digest), `.a-check.yml`, Quellen und
     Build-Dateien aller Projekte und beim Fixture sein Verzeichnis.

   Kein Eingang einer Einheit ist das Verzeichnis der Stempel selbst. Dokumente (`docs/`, `spec/`, Markdown außerhalb
   der Ressourcen) sind kein Eingang einer Test- oder Architektur-Einheit; eine reine Änderung der Dokumentation
   übernimmt also jede Einheit. Die Version des Prüfwerkzeugs ist über das Skript, die Pins und die Hash-Funktion im
   Hash gebunden, nicht über ein eigenes Feld.
5. **Fester Rahmen stempelbarer Test-Tasks.** Ein gestempelter Test-Task läuft mit festgelegter Umgebung (keine
   Umgebungsvariable außer den festgelegten), festgelegter Zeitzone und Sprache und ohne Netz. Damit sind Umgebung,
   Zeitzone und Sprache keine verdeckten Eingänge. Nicht erfassbar bleibt die Uhrzeit: Ein Test, dessen Ergebnis von
   ihr abhängt, ist ein Testfehler, kein Eingang (akzeptiertes Negativ, siehe Konsequenzen).
6. **Stempel.** Je Einheit eine Datei im Verzeichnis `stempel/` im Wurzelverzeichnis, eingecheckt; der Dateiname ist
   die Kennung der Einheit. Der Inhalt ist deterministisch: Format-Version, Kennung, Eingangs-Hash, Ergebnis `PASS`.
   Rechner, Zeit und Hash des Protokolls stehen nicht darin: Keines davon kann ein späterer Lauf aus dem Repository
   nachprüfen — das Protokoll ist nicht eingecheckt —, und jedes ließe zwei Läufe auf demselben Stand verschiedene
   Dateien schreiben. So schreiben zwei Zweige mit derselben Änderung byte-gleiche Stempel und mergen ohne Konflikt;
   einen Konflikt gibt es nur, wo beide Zweige die Eingänge derselben Einheit ändern, und dann deckt keiner der beiden
   Stempel den gemergten Stand. Auflösung: die Datei löschen, der nächste Lauf fährt die Einheit.
7. **Schreiben und Lesen.** Einen Stempel schreibt allein der Lauf der Einheit, nach beobachtetem `PASS`, über die
   Hash-Funktion aus Nr. 4 — nie von Hand, nie nach `FAIL` oder `ERROR`. `make gates` berechnet je Einheit den Hash;
   stimmt er mit dem des Stempels überein, übernimmt es das Ergebnis, sonst oder ohne Stempel fährt es die Einheit. Ein
   übernommenes Ergebnis ist `PASS` mit ausgewiesener Herkunft (Kennung und Hash des Stempels) im Bericht, kein
   `SKIPPED`. Der Stempel bleibt eine Behauptung und wird nicht signiert: Den Schlüssel hielte derselbe Lauf, der den
   Stempel auch von Hand schreiben könnte. Getragen wird das Vertrauen von drei Dingen: Jeder kann den Hash nachrechnen
   (Nr. 4), jede Änderung eines Stempels steht im Diff des Commits, und der Volllauf (Nr. 8) prüft nach.
8. **Volllauf und Nachweis.** `make gates-full` fährt jede Einheit ohne Rücksicht auf Stempel, schreibt die Stempel
   neu und vergleicht: Eine Einheit, deren Stempel vor dem Lauf passte und die jetzt nicht `PASS` ist, ist ein Befund
   (Exit 1), der Einheit und Stempel nennt. Der Volllauf ist verbindlich vor jedem Release, zur Closure jeder Welle und
   nach jeder Änderung der Hash-Funktion oder der Eingangsmengen; er ist jederzeit zulässig. `make gates` bleibt das
   eine Gate des Repositorys; die Stempel sind ein Weg innerhalb seines Laufs. `record-gates` schreibt seinen lokalen,
   nicht eingecheckten Nachweis unverändert nach jedem grünen `make gates` und `make gates-full`; weil die Einheiten
   ihre Stempel vorher schreiben, deckt sein Hash die neuen Stempel mit. Der Stop-Hook bleibt, wie er ist. Der lokale
   Nachweis deckt einen Arbeitsbaum, ein Stempel eine Einheit über alle Klone.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: jeder Lauf fährt jede Prüfung | Stärkster Beleg: jedes Ergebnis ist in diesem Lauf beobachtet; kein neuer Mechanismus, keine Lockerung | Die Laufzeit wächst mit jedem Test und jedem Fixture; jede Übergabe eines Agenten zahlt den vollen Lauf, auch nach einer reinen Änderung der Dokumentation; parallele Zweige auf mehreren Rechnern fahren dieselben Tests auf demselben Stand mehrfach |
| B — Lokaler Build-Cache von Gradle, Abschalten von `upToDateWhen { false }` | Kein eigener Code; Gradle kennt die Eingänge eines Test-Tasks nach Inhalt des Klassenpfads genauer als eine Dateiliste | Dieselbe Lockerung, also ebenfalls ADR-pflichtig; gilt je Rechner, nicht zwischen den Rechnern der Gruppe; nicht eingecheckt, also im Review unsichtbar; deckt nur Gradle-Tasks, nicht die Fixtures aus Bash und a-check |
| C — Entfernter Build-Cache | Teilt Ergebnisse zwischen Rechnern; Eingänge wie bei B | Braucht einen Dienst, Zugangsdaten und Netz im Gate-Lauf, gegen die netzlosen Gates ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)); Vertrauen in jeden, der in den Cache schreibt; Fixtures nicht gedeckt |
| D — Test-Impact-Analyse je Testklasse | Feinste Auswahl, größte Ersparnis | Die Auswahl hängt an einer Analyse, die Reflexion, `ServiceLoader` und Ressourcen übersehen kann, und das Framework registriert Typen zur Laufzeit; ein Fehlgriff bleibt still; ein weiteres Werkzeug zum Pinnen; die Auswahl ist im Repository nicht nachrechenbar |
| E — Ergebnis als Artefakt eines CI-Laufs statt eingecheckt | Der Schreiber ist ein Runner, nicht der Agent, der den Stempel auch fälschen könnte | Es gibt keinen CI-Runner; der Abruf braucht Netz im Gate-Lauf; Artefakte verfallen; ein neuer Runner ist ein Trigger von [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| **F — Eingecheckte deterministische Stempel je Einheit mit Positivliste und Volllauf (gewählt)** | Wirkt über alle Klone und Rechner per Git, ohne Dienst und ohne Netz; jede Übernahme ist im Diff sichtbar und nachrechenbar; nicht erfassbare Prüfungen laufen immer; der Volllauf prüft die Behauptung nach | Eigener Code für Hash und Stempel; ein verdeckter Eingang oder ein von Hand geschriebener Stempel bleibt bis zum nächsten Volllauf unentdeckt; Hash über Quelltext ist gröber als über Klassendateien (eine Kommentaränderung fährt die Einheit) |

## Konsequenzen

- Positiv: Eine Änderung allein der Dokumentation fährt keinen Test und kein Fixture; eine Änderung in einem Projekt
  fährt die Tests dieses Projekts und der Projekte, die es erreichen, nicht die übrigen.
- Positiv: Parallele Zweige teilen Ergebnisse über Git; derselbe Stand ergibt byte-gleiche Stempel.
- Negativ: Ein verdeckter Eingang — eine Datei außerhalb der Mengen aus Nr. 4, die Uhrzeit — hält ein übernommenes
  `PASS` bis zum nächsten Volllauf. Akzeptiertes Negativ: Der Volllauf findet es spätestens vor Release und zur
  Closure der Welle, und ein Fund ist Trigger dieser ADR; die Fixtures der Eingänge (Fitness Function) decken jede
  benannte Eingangsklasse.
- Negativ: Ein von Hand geschriebener Stempel mit passendem Hash geht durch `make gates`. Akzeptiertes Negativ: Ein
  schreibender Mensch plus Agenten; die Änderung steht im Diff; der Volllauf nennt die Einheit. Ein Wächter gegen
  Schreibzugriffe auf `stempel/` ist nur Kandidat und wird erst nach Beobachtung gehärtet (Baseline-Regelwerk
  `modul-13-quality-gates.md` §Guard-Härtung).
- Negativ: Jeder Commit, der Eingänge ändert, trägt Stempeldateien mit; ihre Zahl ist Projekte mit Tests mal JDKs plus
  Fixtures plus eins.
- Folgepflicht (Spezifikation, vor der Umsetzung von Nr. 7): ein Eintrag in Abschnitt 7 „Festlegungen der
  Harness-Werkzeuge“ mit eigener `SPEC`-Kennung: Kennungen der Einheiten, Ort und Format der Stempel, die
  Eingangsmengen und Ausschlüsse aus Nr. 3 und 4, der Rahmen aus Nr. 5, die Targets `make gates-full`,
  `make stempel-check` und `make stempel-fixtures`, und das übernommene Ergebnis als `PASS` mit Herkunft im Verhältnis
  zu [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2 und zum Satz
  „keine grünen Platzhalter“ aus [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix); dazu die
  Zeilen von `SPEC-024` und `SPEC-022`. Bis der Eintrag steht, gilt SPEC-121 Nr. 2 wörtlich und keine Einheit wird
  übernommen.
- Folgepflicht (Code): Der Kommentar an den Test-Tasks in `build-logic`, nach dem ein Ergebnis aus einem früheren Lauf
  nicht zählt, ist mit der Umsetzung falsch und wird ersetzt; die Test-Tasks erhalten den Rahmen aus Nr. 5.
- Folgepflicht (Harness): je neues Target eine Zeile in `harness/README.md` §Sensors mit Bindung an diese ADR; in
  `AGENTS.md` die Hard Rule „Einen Stempel schreibt allein der Lauf seiner Einheit“, Auflösungs-Trigger: diese ADR wird
  `Deprecated` oder abgelöst; `make gates-full` als Schritt der Closure einer Welle und des Release-Ablaufs.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Stempel-Prüfung (läuft in `make gates` nach den Einheiten, vor `record-gates`) | Jede Datei in `stempel/` ist der Stempel einer Einheit nach Nr. 2 in genau dem Format, mit Ergebnis `PASS`; jede stempelbare Einheit hat einen, und sein Hash ist der für den aktuellen Stand berechnete. Rot machen ihn: ein Stempel für eine Prüfung aus Nr. 3 (etwa den Durchstich), ein Ergebnis `FAIL`, ein Stempel einer entfernten Einheit oder eines entfernten Fixtures, ein unbekanntes Feld, ein Hash, der nicht zum Stand passt | `make stempel-check` |
| Fixtures der Eingänge (läuft in `make gates`) | Je Eingangsklasse aus Nr. 4 ändert eine Mutation eines Bytes in einer Kopie den Hash jeder betroffenen Einheit; Gegenproben: eine Änderung unter `docs/` ändert keinen Hash einer Test-Einheit, eine Änderung in einem Projekt nicht den Hash eines Projekts, das es nicht erreicht, und zwei Berechnungen auf demselben Stand ergeben denselben Hash. Rot macht ihn: eine Eingangsklasse fehlt in der Hash-Funktion, etwa `gradle/verification-metadata.xml` | `make stempel-fixtures` |
| Volllauf | Eine Einheit, deren Stempel vor dem Lauf passte, ist nicht `PASS`: Befund mit Einheit und Stempel. Rot macht ihn: ein von Hand geschriebener, passender Stempel für eine Einheit mit fehlschlagendem Test | `make gates-full` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Volllauf eine Einheit nicht `PASS` findet, deren Stempel passte (Messgröße: ein Fall) — der Hash ist
  unvollständig oder der Stempel stammt nicht aus einem Lauf;
- ein CI-Runner oder ein anderer Schreiber hinzukommt, der nicht der Agent des Laufs ist (Option E wird möglich);
- mehr als ein Mensch schreibt oder eine zweite Plattform hinzukommt;
- in einer Welle mehr als fünf Merge-Konflikte allein an Stempeldateien auftreten;
- `make gates` in einer Welle im Mittel weniger als ein Viertel der stempelbaren Einheiten übernimmt — dann trägt der
  Mechanismus seine Kosten nicht und die ADR wird `Deprecated`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
