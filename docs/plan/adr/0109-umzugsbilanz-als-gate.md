# ADR-0109: Umzugsbilanz der Testfälle als Gate auf der Differenz gegen eine git-Basis

**Status:** Accepted

**Datum:** 2026-12-12

**Autor:** Claude (Architect)

**Bezug:** keine Anforderung des Lastenhefts sagt das Gate zu; es schützt Nachweise, die das Lastenheft verlangt, beim
Umbau der Tests. Rahmen:
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) (Audit, Outbox,
Prozessstatus: die Teilzusicherungen, die beim Umzug wegfielen),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Gegenprobe „ein entferntes
Szenario lässt das Gate fehlschlagen“, dort für das Release),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) (allein
die Form der Durchsetzung: Negativfixtures, Blockade vor dem Hauptzweig);
[ADR-0102](0102-teststufen-unit-integration-e2e.md) (§Übergang: die Umzüge, die das Gate bilanziert),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Nr. 2 c) und 4 b): Fixture-Satz mit Stempel),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (Beispiel mit der Regel),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) (Werkzeuge des Skripts aus dem Inventar)

**Schärft:** [`spec/specification.md` §7](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) — ein
neuer Eintrag mit eigener `SPEC`-Kennung für `make umzugsbilanz` und `make umzugsbilanz-fixtures` (Kennung bei
Anlage) —, und [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 6 Nr. 1, der
Fixture-Satz `fixtures-umzugsbilanz`). Diese ADR ändert keine Spec-Datei; die Schärfung landet nach ihrer Annahme.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Kernidee (Modul 4).

---

## Kontext

Die Umstellung nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) §Übergang verlegt Testfälle zwischen
Quellsätzen und Projekten: aus dem Durchstich in die Integration, in `make test` oder in die E2E. Das
Beobachtungs-Register führt dazu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` mit fünf Belegen. In jedem fiel beim
Umzug eine Zusicherung weg, und erst das Review fand sie. Drei Formen:

1. Der Fall wurde ohne Nachfolger gelöscht.
2. Der neue Fall hält nur einen Teil, etwa das Urteil statt Audit, Outbox oder Auftrag.
3. Der Fall wurde einem Träger zugeschrieben, der ihn nach seinem Ziel und seiner Abgrenzung nicht aufnehmen kann.

Kein Gate sieht heute, dass ein Fall verschwindet: `make test` meldet nur rote Fälle, nicht fehlende, und die
Gegenprobe von [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) gilt für die
E2E-Matrix im Release, nicht für den Umbau dazwischen.

Das Gate bringt eine neue Fehlerklasse in `make gates` (ein Fall ohne Bilanz) und einen neuen Prüfgegenstand: die
Differenz gegen eine git-Basis statt des Stands allein. Ein Verweis auf eine bestehende ADR reicht dafür nicht.

Annahmen, mit denen die Entscheidung kippt:

- Testfälle tragen eine der drei Annotationen `@Test`, `@TestFactory` und `@ParameterizedTest`, in Kotlin oder Java.
  Der Bestand hat keine `@Nested`-Klasse.
- Umzüge laufen auf Zweigen und kommen als Merge nach `main` (`AGENTS.md` §6).
- Ein Lauf von `make gates` hat einen lokalen Zweig `main` oder dessen Remote-Tracking-Zweig, ohne Netz.

Gemessen (Planner, 2026-12-12, grobe Zählung über `git grep`): `main` trägt rund 1900 Fälle. Fünf Kennungen stehen an
zwei Orten, darum zählt der Ort mit. Zwei laufende Zweige wären unter dem Gate rot, weil ihre Pläne die Zuordnung in
anderer Form führen. Ein früherer Merge entfernte 119 Kennungen gegen seinen ersten Vorgänger.

## Entscheidung

Wir wählen **A — ein Gate auf der Differenz gegen eine git-Basis** (`make umzugsbilanz` in `make gates`), mit einem
Fixture-Satz mit Stempel (`make umzugsbilanz-fixtures`).

1. **Basis.**
   - a) **Referenz:** der lokale Zweig `main`; fehlt er, der Remote-Tracking-Zweig `origin/main`, ohne Abruf. Fehlen
     beide, endet der Lauf mit Exit 2.
   - b) **Auf einem Zweig:** `git merge-base HEAD <Referenz>`. Ohne gemeinsamen Vorfahren: Exit 2.
   - c) **Auf `main`:** Ist `HEAD` Vorfahr der Referenz oder gleich, ist die Basis `HEAD^1`. Für einen Merge ist das
     der Stand vor ihm, für einen direkten Commit sein Vorgänger.
   - d) **Ohne Vorgänger:** Hat `HEAD` keinen Eltern-Commit, prüft das Gate nichts und endet mit Exit 0 und Hinweis.
     In einem flachen Klon (`git rev-parse --is-shallow-repository`), dessen Basis fehlt, endet es mit Exit 2.
   - e) **Verglichen** wird die Basis mit dem Arbeitsbaum: verfolgte und neue, nicht ignorierte Dateien. `make gates`
     weist den Arbeitsbaum nach, nicht `HEAD`.
2. **Fall und Ort.**
   - a) **Kennung:** einfacher Klassenname der umgebenden Klasse und Methodenname, ein Name in Backticks ohne sie.
   - b) **Ort:** Projekt und Quellsatz (`<projekt>/src/<satz>`).
   - c) **Erkannt** werden die drei Annotationen in `*.kt` und `*.java` unter einem `src/`.
   - d) **Exit 2** ergeben eine Annotation ohne erkennbare Methode und eine Klasse unter `@Nested`, bis eine
     Folge-Entscheidung deren Kennung festlegt.
   - e) **Bilanzpflichtig** ist jedes Paar aus Kennung und Ort der Basis, das im Arbeitsbaum fehlt. Steht die Kennung
     an einem neuen Ort, meldet der Bericht einen Wechsel des Quellsatzes, sonst einen Wegfall. Damit fällt auch ein
     Fall an einem von zwei Orten unter die Pflicht, wenn die Kennung am anderen Ort bleibt.
   - f) Eine Verschiebung innerhalb eines Orts (Paket, Datei) ist kein Umzug, ein neuer Fall braucht keine Zeile.
3. **Tabelle.**
   - a) **Ort der Tabelle:** unter der Überschrift `### Fall → Ziel` in §3 eines Slice-Plans unter
     `docs/plan/planning/`, der sich zwischen Basis und Arbeitsbaum ändert. Kopfzeile genau
     `| Fall | Ziel | Rest gehalten von |`. Eine Zeile außerhalb von §3 oder in einem Plan außerhalb des Diffs zählt
     nicht.
   - b) **Zelle `Fall`:** `` `Klasse` „Methode“ ``. Eine Zeile deckt die Kennung an jedem Ort, an dem sie fehlt.
   - c) **Zelle `Ziel`:** genau eine Angabe in einer von drei Formen.
     - *Testmethode:* ein Fall derselben Form, der im Arbeitsbaum als Methode mit einer der drei Annotationen steht.
     - *Träger:* ein Link auf einen Slice-Plan in `open/`, `next/` oder `in-progress/`, in dessen §3 die Zelle `Fall`
       wortgleich steht.
     - *Gegenstand entfällt:* ein Link auf eine ADR unter `docs/plan/adr/`, die den geprüften Gegenstand aufhebt.
       Das gilt für den Fall, dessen Code mit ihm entfernt wird und den deshalb keiner mehr halten kann.
   - d) **Zelle `Rest gehalten von`:** eine oder mehrere Angaben der Formen *Testmethode* oder *Träger*, durch `·`
     getrennt, jede auflösend, oder die feste Aussage `Ziel hält alles`. Steht im Ziel *Gegenstand entfällt*, ist
     der Rest `—`.
   - e) **Befunde:** eine leere Zelle, „hält keiner“ und „kein Fall“ in jeder Schreibung.
   - f) **Altbestand:** Tabellen anderer Form bleiben Prosa. Ein Umzug, der nach der Closure des Gate-Slices `main`
     erreicht, schreibt diese Form zusätzlich oder statt ihrer.
4. **Feste Aussagen sind Hinweise, keine Freigabe ohne Leser.** Jede Zeile mit `Ziel hält alles` oder mit
   *Gegenstand entfällt* nennt der Bericht als Hinweis mit Plan und Fall, auch bei Exit 0. Damit liest das Review
   jede solche Behauptung aus dem Bericht, nicht aus dem ganzen Plan.
5. **Keine Ausnahme im Gate.** Das Gate führt keine Liste ausgenommener Zweige, Fälle oder Pfade. Jeder Fall wird über
   eine Zeile nach Nr. 3 bilanziert. Eine Ausnahme wäre eine Lockerung nach `AGENTS.md` §3.6 und braucht eine
   Folge-ADR.
6. **Exit und Bericht.** Exit 0, 1 und 2 folgen
   [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4. Exit 2 geht
   vor Exit 1: Ein Lauf mit Befund und ungültigem Aufbau nennt beide. Je Zeile nennt das Gate jeden Befund, nicht nur
   den ersten. Der Bericht folgt [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports): je
   Befund eine Zeile `pfad: fall: grund` auf stdout, dazu JSON und JUnit XML. Die Gründe sind eine geschlossene
   Menge (`SPEC-121` Nr. 1).
7. **Erkennung über Text.** Das Skript liest Quelltext und git mit den Werkzeugen des Inventars (bash, git, awk, sed),
   ohne Gradle und ohne Parser. Es beginnt mit einer Selbstprobe: Die Erkennung läuft über eingebettete Quelltexte mit
   bekannter Fallmenge, darunter eine mehrzeilige Signatur, eine Annotation mit Argumenten, ein Name in Backticks und
   eine Java-Methode. Weicht die Menge ab, endet der Lauf mit Exit 2.
8. **Beispiele wachsen mit der Regel.** Der Fixture-Satz ist Prüfeinheit nach
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c). Eingang ist allein der Prüfer nach Nr. 4 b):
   Skript, Beispiele und Sollbefunde. Er wird Einheit mit seiner Nennung in `SPEC-513` Anm. 6 Nr. 1. Jeder Grund aus
   Nr. 6 hat mindestens ein rotes Beispiel, das ihn erwartet. Der Lauf der Beispiele hält das gegen die Menge der
   Gründe im Skript; ein Grund ohne Beispiel ist Exit 1. Ein neuer Grund bringt sein Beispiel im selben Slice mit,
   wie [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 es für die Architektur-Beispiele
   verlangt.

Die Teilzusicherung (Form 2) prüft das Gate allein in der Form der Tabelle. Es erzwingt, dass jemand den Rest benennt
oder `Ziel hält alles` schreibt. Ob das stimmt, ist eine Bedeutungsfrage und bleibt beim Review (§Konsequenzen).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Gate auf der Differenz gegen eine git-Basis (gewählt)** | Prüft genau, was ein Diff verliert; kein zweiter Bestand neben dem Quelltext; der Altbestand stört nicht, weil er vor der Basis liegt; die Zuordnung steht im Plan, den Review und Verifikation ohnehin lesen | Hängt an `main` oder `origin/main` und an der Regel „Umzüge auf Zweigen“; mehrere direkte Commits auf `main` prüfen je Commit nur den Vorgänger; Erkennung über Text kann Fälle verfehlen |
| B — eingecheckter Bestand aller Testfälle, dessen Änderung eine Zuordnung verlangt | Unabhängig von git-Basis und Zweig; jeder Klon prüft gleich; ein Lauf sieht den ganzen Bestand | Eine Datei mit rund 1900 Zeilen, die jeder neue Test ändert; Merge-Konflikte in jedem parallelen Slice; die Zuordnung braucht trotzdem eine Form wie in A; ein Schreibtarget, das den Bestand neu schreibt, löscht den Verlust mit, wenn es vor der Prüfung läuft |
| C — allein Review, ohne Gate | Kein Werkzeug; das Review liest die Bedeutung, die kein Gate liest | Fünf Belege im Register zeigen, dass der Verlust erst spät oder gar nicht auffällt; die Form „ohne Nachfolger gelöscht“ ist maschinell vollständig prüfbar und bliebe es nicht |
| D — Zählvergleich der Fälle je Modul gegen die Basis | Sehr einfach; keine Tabelle | Ein gelöschter und ein neuer Fall heben sich auf; keine Zuordnung, also keine Aussage über den Rest; jeder gewollte Wegfall braucht eine Ausnahme |
| E — wie A, Erkennung aus den JUnit-Berichten statt aus dem Quelltext | Fallmenge genau wie die Ausführung, auch mit `@Nested` und dynamischen Fällen | Berichte gibt es nur für `make test`; Integration und Durchstich laufen nicht in `make gates`, ihre Fälle wären unsichtbar, und gerade sie ziehen um; die Basis bräuchte Berichte eines alten Stands |

## Konsequenzen

- Positiv: Ein Fall ohne Nachfolger (Form 1) erreicht `main` nicht mehr ohne eine Zeile, die Ziel und Rest nennt. Die
  Zuordnung (Form 3) muss beim Träger wortgleich stehen, bevor der Umzug gemergt wird.
- Positiv: Die Zuordnung steht an einer festen Stelle in fester Form. Das Review liest eine Tabelle und die Hinweise
  des Berichts, nicht verstreute Prosa.
- Negativ, akzeptiert: `Ziel hält alles` ist eine Behauptung, die das Gate nicht prüft. Genau mit ihr hätte ein
  Implementer in einem der Belege den Verlust durchgelassen. Sie bleibt zulässig, weil der häufigste Umzug den Fall
  unverändert verschiebt, und ein Pflichteintrag im Rest ihn nur zu einer zweiten, ebenso ungeprüften Angabe zwänge.
  Ehrlich hält sie Nr. 4: Jede solche Zeile steht als Hinweis im Bericht, und das Review urteilt über sie. Die Grenze
  steht in der Sensor-Beschreibung. Einen Punkt im Reviewer-Skill schlägt die Closure vor, wenn das Register danach
  wieder einen Beleg bekommt (Trigger).
- Negativ, akzeptiert: Ob der Träger den Fall nach seinem Ziel und seiner Abgrenzung aufnehmen kann, prüft das Gate
  nicht, nur die wortgleiche Nennung und die Lage außerhalb von `done/`. Ob der Träger den Fall später tatsächlich
  hält, prüft das Gate nicht; das tut die Verifikation des Trägers. Ebenso prüft es nicht, ob eine ADR unter
  *Gegenstand entfällt* den Gegenstand wirklich aufhebt. Alle drei bleiben beim Review.
- Negativ, akzeptiert: Ein Fall, der seine Prüfung verliert, ohne wegzufallen (geleerter Rumpf, gelockerte Assertion),
  bleibt unsichtbar. Das ist eine andere Fehlerklasse; die Mutationsprobe je Umzug nach dessen DoD hält sie.
- Negativ, akzeptiert: Ein Umzug in mehreren direkten Commits auf `main` prüft je Commit nur dessen Vorgänger. Das
  trifft nur einen Bruch von `AGENTS.md` §6.
- Negativ: Laufende Zweige, deren Pläne die Zuordnung in anderer Form führen, werden mit dem Gate rot. Ein
  Ausnahme-Mechanismus kommt nach Nr. 5 nicht. Empfehlung an den Menschen, der darüber vor dem Start entscheidet
  (Option a) des Plans): Ein Slice, der nach der Closure des Gate-Slices `main` zusammenführt, schreibt seine
  Zuordnung in die Form nach Nr. 3 um. Grund: Die Zuordnung steht in diesen Plänen schon, nur die Form wechselt, und
  jeder solche Zweig wird ohnehin neu gegen `main` zusammengeführt. Eine befristete Ausnahme je Zweig oder ein
  Carveout kostet mehr Aufwand als das Umschreiben einer Tabelle.
- Lastenheft: Ein Change Request ist nicht nötig. Das Gate ist ein Werkzeug der Entwicklung, wie die Gates von
  [ADR-0075](0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) und
  [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md). Auch
  [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) zählt Gates und
  Entwicklungsprozesse ausdrücklich nicht zu den Funktionen. Will der Auftraggeber die Eigenschaft abnahmebindend
  machen, wäre der Change Request ein Satz in der Anforderung von
  [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
  oder eine eigene `LH-QA` der Kategorie Wartbarkeit. Inhalt: „Ein Testfall, der eine Anforderung nachweist, entfällt
  vor der Übernahme in den Hauptzweig nicht ohne Zuordnung zu einem Nachfolger.“ Gegenprobe: Ein gelöschter Fall ohne
  Zuordnung blockiert die Übernahme. Diese ADR schreibt ihn nicht.
- Folgepflicht (Architect, nach Annahme): der neue `SPEC`-Eintrag in §7 mit Nr. 1 bis 8 und Satztabelle, die Nennung
  von `fixtures-umzugsbilanz` in `SPEC-513` Anm. 6 Nr. 1, je mit Historienzeile.
- Folgepflicht (Planner): Der Zustandsraum der Beispiele im Plan bekommt in der Zeile `Ziel` den Stand *Gegenstand
  entfällt* (ADR löst auf · löst nicht auf) und in der Zeile `Fall` den Stand „Kennung an einem von zwei Orten
  weggefallen“. In der Zeile `Basis` bekommt er `main` fehlt mit `origin/main` und den flachen Klon.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Gate-Skript | Hält Nr. 1 bis 6: Jedes fehlende Paar aus Kennung und Ort braucht eine Zeile mit auflösendem Ziel und Rest, sonst Exit 1; ungültiger Aufbau Exit 2 | `make umzugsbilanz` (in `make gates`) |
| Selbstprobe im Gate-Skript | Hält Nr. 7: Die Erkennung findet über eingebettete Quelltexte genau die bekannte Fallmenge, sonst Exit 2 | `make umzugsbilanz` |
| Fixture-Satz mit Stempel | Hält Nr. 8: Beispiele als gestellte git-Repos, je rotes Beispiel mit erwartetem Befund; jeder Grund hat ein Beispiel; Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | `make umzugsbilanz-fixtures`, `make stempel-check` |
| Mutationsprobe, einmalig an der Closure des Gate-Slices | Die Prüfung auf das Ziel, auf den Träger, auf die verbotenen Wörter und auf den Quellsatz, je einzeln entfernt, macht den Fixture-Satz rot | — (Beleg in der Closure, kein Gate) |
| Grenze, kein Gate | Teilzusicherung, Wahrheit von `Ziel hält alles` und *Gegenstand entfällt*, Aufnahme durch den Träger, Fall ohne Prüfung ohne Wegfall: Review | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` nach der Closure des Gate-Slices einen Beleg bekommt, bei dem
  `make umzugsbilanz` grün war (ein Fall). Dann ist zu wägen, `Ziel hält alles` zu streichen oder an eine Liste der
  Assertions zu binden, oder den Reviewer-Skill um die Zeile zu ergänzen;
- die Messung am Start des Gate-Slices oder ein späterer Lauf eine Abweichung der erkannten Fälle von den
  JUnit-Berichten von `make test` zeigt, die die Selbstprobe nicht fängt (ein Fall). Dann ist ein Parser oder
  Alternative E für den Teil aus `make test` zu wägen;
- der Bestand eine weitere Annotation, eine `@Nested`-Klasse oder ein Testwerkzeug außer JUnit bekommt;
- ein Lauf von `make gates` ohne `main` und ohne `origin/main` gebraucht wird, etwa ein CI-Runner mit flachem Klon,
  oder ein zweiter Mensch schreibt;
- die vollständige Umstellung nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) §Übergang erreicht ist. Dann
  ist zu bestätigen, dass das Gate außerhalb der Umzüge seine Kosten trägt;
- ein Change Request nach §Konsequenzen das Lastenheft ändert;
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) oder 4 b) abgelöst oder `Deprecated` wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-12 | Proposed | slice-405, §3 Schritt 0 |
| 2026-12-12 | Accepted durch den Menschen, mit Nr. 1 a) und d), Nr. 2 e), Nr. 3 c); roter Bestand nach Option a) | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
