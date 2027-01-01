# `make e2e-report` — Bericht je Lauf und Matrix LH-FA → Szenario je Komposition

## Vertrag

`make e2e-report` ist das Berichts-Target der E2E (`SPEC-088`) und fährt keinen Fall. Es läuft nach
`make spec-abdeckung` (das `make test` fährt) und liest danach ohne Gradle, Docker und Netz:

- die Fallliste `build/spec-abdeckung/faelle.tsv` von [`make spec-abdeckung`](spec-abdeckung.md), allein die Fälle der
  Art E2E für Szenarien und Anforderungen;
- die Liste der erwarteten Läufe [`laeufe.tsv`](../../tools/repo/e2e-report/laeufe.tsv) (Komposition, Target,
  Gradle-Task) und je Lauf den Laufnachweis `build/e2e/<Komposition>/<Task>/lauf.tsv` mit den JUnit-Berichten in
  `junit/` daneben, die die E2E-Targets ablegen ([Ausgabe](durchstich.md#ausgabe-und-ausgänge));
- die Überschriften `LH-FA-<NN>` des Lastenhefts als Zeilen der Matrix und die Spalte „Referenzanwendung“ von
  [`SPEC-280`](../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) für die Ausnahmen;
- `HEAD` des Repositorys. Der Arbeitsbaum ist ohne Änderungen gegen `HEAD` (`git status`; `build/` ist ignoriert,
  `stempel/` ausgenommen: Die Stempel sind kein Eingang, und `make test` schreibt sie nach einem Lauf neu), und
  die Fallliste ist nicht älter als der Commit `HEAD`. Damit gelten Lastenheft, Spezifikation, Liste der Läufe und die
  Tags, aus denen die Fallliste entstand, für den Commit, den Matrix und Berichte nennen.

Es schreibt `build/e2e-report/`: `matrix.md`, `bericht.json` mit `functionCoverage` nach
[`SPEC-283`](../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 4 und je Lauf
`berichte/<Komposition>-<Task>.json` mit einem Objekt je JUnit-Zeile nach
[`SPEC-089`](../../spec/specification.md#spec-089--e2e-reportvertrag). Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4.

`make e2e-report-selbsttest` steht in `make gates` und prüft das Werkzeug allein an gestellten Läufen (unten,
[Beispiele](#beispiele)). Den Bestand liest allein der Listenabgleich davor: Jedes Target der Liste der Läufe steht in
`repo.mk`, jeder Task in `referenzanwendung/build.gradle.kts`.

## Szenario, Anforderung, Ergebnis

- **Szenario** eines E2E-Falls ist jede seiner Kennungen, die weder mit `SPEC-` noch mit `LH-` beginnt, also die
  Katalog-Kennung aus dem Tag `@spec`
  ([ADR-0111](../../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f));
  **Anforderung** ist jede Kennung `LH-FA-<NN>`, gleich welches Kriterium. Ein Fall einer anderen Art mit
  `LH-FA-<NN>` steht in der Spalte „andere Stufen“ mit seinen Katalog-Kennungen samt Freitext, Art und Ergebnis; er ist
  kein Szenario. So führt die Matrix `POL-E2E-019` bei
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) als Vertragsfall der Stufe Unit
  ([ADR-0110](../../docs/plan/adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3).
- **Zuordnung.** Eine JUnit-Zeile gehört zum Fall, dessen Klasse der letzte Teil von `classname` ist und dessen Name
  ihr Name ohne abschließende Parameterklammer und Index ist (`zwei(Path)[2]` → `zwei`). Ein Fall mit mehreren Zeilen
  hat das schlechteste Ergebnis in der Folge `ERROR`, `FAIL`, `SKIPPED`, `PASS`.
- **Szenario bestanden** in einer Komposition: Jeder Fall mit dem Szenario hat dort eine Zeile, und jede ist `PASS`.
  Fehlt einer, steht es in der Zelle als `(fehlt)`.
- **Zeile.** Jede `LH-FA-<NN>` des Lastenhefts. Die Spalte von `SPEC-280` mit „—“ und einer der Klassen Gate,
  Lieferung, Prozess, Dokumentation in Klammern ist die Begründung; „ausgenommen“ gilt allein bei
  [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) (`SPEC-283`
  Nr. 3 b) und c)). Jede andere Zeile verlangt je Komposition mindestens ein bestandenes Szenario.

## Befunde und Exit

- **Exit 2 vor dem Schreiben**, eine Zeile auf stderr, `build/e2e-report/` bleibt unverändert: eine unbekannte Option
  oder `--wurzel` ohne Verzeichnis; eine Eingabe fehlt oder die Fallliste ist leer; kein Commit, ein Arbeitsbaum mit
  Änderungen gegen `HEAD`, eine Fallliste älter als `HEAD`; ein Lastenheft ohne `LH-FA`, kein Abschnitt `SPEC-280`
  oder keine Zeile `LH-FA` darin; eine Liste ohne Lauf oder mit einer Zeile ohne genau Komposition, Target und Task;
  eine Komposition außer `embedded` und `distributed`; ein erwarteter Lauf ohne Nachweis, mit einem fehlenden oder
  doppelten Feld, ohne Zeile `exit`, mit Feldern, die nicht zur Liste passen, mit anderem Commit als `HEAD`, auf einem
  Stand mit Änderungen, ohne JUnit-Zeile oder mit Exit ungleich 0 ohne Zeile außer `PASS`; ein unlesbarer
  JUnit-Bericht; ein scheiterndes Werkzeug.
- **Exit 2 nach dem Schreiben** bei einem Befund `fehler` (JUnit-Zeile `error`).
- **Exit 1** bei einem anderen Befund, **Exit 0** ohne Befund; in beiden Fällen mit Matrix und Berichten.

Befunde stehen auf stdout als `befund <grund>: <gegenstand>` und im Block *Befunde* der Matrix:

| Grund | Gegenstand |
|---|---|
| `fehlend` | eine Anforderung ohne bestandenes Szenario in einer Komposition, gelesen aus dem geschriebenen `bericht.json` |
| `zeile-fehlt` | eine Anforderung des Lastenhefts ohne Zeile im geschriebenen `functionCoverage` |
| `nicht-bestanden` | ein Fall mit `FAIL` oder `SKIPPED` |
| `fehler` | ein Fall mit `ERROR` |
| `nicht-ausgefuehrt` | ein getaggter E2E-Fall ohne Zeile in einer Komposition |
| `ohne-szenario` | eine JUnit-Zeile, deren Fall kein Szenario trägt |
| `doppelt` | dieselbe JUnit-Zeile in zwei Läufen einer Komposition |
| `ohne-klasse` | „—“ ohne eine der vier Klassen |
| `ausnahme-unzulaessig` | „ausgenommen“ an einer anderen Kennung als [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) |

Für `ohne-szenario` zählt die Zuordnung der JUnit-Zeile zur Fallliste. Findet die Zuordnung keine
Szenario-Kennung, entsteht der Befund auch bei vorhandenen technischen Tags. Die fachliche Prüfung der
Szenariozuordnung gehört zum Review. Offene Befunde können nach dem Nachtaggen zu Exit 1 führen. Die jeweilige
Closure führt die Fallliste und den Träger für die offenen Nachweise.

## Aufruf an einer Closure

Auf dem Stand, der geprüft wird, ohne Änderungen im Arbeitsbaum: jedes E2E-Target der Liste, `make e2e-embedded`
über den [Runner](../../docs/developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen), danach
`make e2e-report`. Ein Commit zwischen den Läufen und dem Bericht ergibt Exit 2; dann laufen die E2E-Targets neu.
Ebenso endet der Bericht mit Exit 2, wenn `make spec-abdeckung` davor die Matrix der Festlegungen anders schreibt, als
sie im Commit steht; dann gehört sie vor die Läufe committet.

## Grenze — was ein Eintrag nicht abdeckt

1. **Weitere Komposition und Parität** — Kein Lauf `distributed`, kein `normalizedResultDigest`, kein Paritätsbericht;
   die Gegenprobe „entfernter Lauf gegen eine weitere Komposition“ hält das Werkzeug nur für einen Lauf der Liste.
   Träger: `wave-007-kompositionen`.
2. **Runner und Fixture** — Felder, die erst der gemeinsame Runner mit JSON-Fixtures trägt (`assertions`,
   `SPEC-083`, `SPEC-084`), und das Schema `report.schema.json` stehen nicht im Bericht. Träger:
   `wave-007-kompositionen`.
3. **Nachweis je Baustein** — Kein `componentCoverage` und keine Gegenprobe „Baustein ohne E2E-Lauf“
   (`SPEC-307`). Träger: `wave-008-release`.
4. **Spalte gegen Katalog** — Das Werkzeug liest aus der Spalte von `SPEC-280` allein die Ausnahmen; ob die dort
   genannten Szenarien laufen und in ihrem Katalog stehen, und die Felder der Familien (`governanceCoverage` u. a.)
   prüft es nicht. Träger: `wave-007-kompositionen`.
5. **Bedeutung des Tags** — Ob ein Fall die Anforderung und das Szenario prüft, die sein Tag nennt, prüft das Werkzeug
   nicht; das hält das Review
   ([ADR-0111](../../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6).
6. **Zuordnung über Namen** — Zwei Klassen gleichen Namens im E2E-Quellsatz oder ein Name, den JUnit anders bildet
   als die Erkennung der Fälle, ergeben `nicht-ausgefuehrt` und `ohne-szenario` statt eines Ergebnisses.
7. **Ablage** — `build/e2e-report/` liegt nicht im Repository; den Beleg einer Closure nennt ihre Notiz mit Commit.
   Die Archivierung der Berichte mit Build-ID (`SPEC-089`) trägt `wave-008-release`.
8. **Zeit der Fallliste** — An `HEAD` bindet die Fallliste allein ihre Zeit. Eine Fallliste, die nach dem Commit aus
   einem geänderten und danach zurückgesetzten Baum entstand, erkennt das Werkzeug nicht, ebenso wenig eine Fallliste
   aus einem anderen Commit, wenn sie jünger ist als die Commit-Zeit von `HEAD` und das Skript direkt aufgerufen wird
   (etwa nach einem Wechsel auf einen älteren Commit). `make e2e-report` schreibt sie unmittelbar davor neu.

## Beispiele

`make e2e-report-selbsttest` baut je Beispiel aus [`beispiele.sh`](../../tools/repo/e2e-report/beispiele.sh) einen
Baum mit Lastenheft, Ausschnitt von `SPEC-280`, Fallliste, Liste der Läufe und gestellten Läufen in einem git-Repository
mit einem Commit und fährt [`e2e-report.sh`](../../tools/repo/e2e-report.sh) darin. Je Beispiel stimmen Exit und die
Menge der Befundzeilen mit dem Soll überein; bei Exit 2 vor dem Schreiben entsteht nichts. Das Beispiel `voll`
vergleicht Matrix, `bericht.json` und einen Bericht je Lauf Byte für Byte und einen zweiten Lauf mit dem ersten. Die
Gegenproben von [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) stehen als
`szenario_entfernt` (Gegenprobe 1), `lauf_fehlt` (Gegenprobe 3 für einen Lauf der Basiskomposition) und als Mutation
`zeile-erste-fehlt` (Gegenprobe 2: Der Erzeuger lässt die erste Zeile aus, der Lauf meldet genau `zeile-fehlt` für sie).

Jeder Exit-2-Zweig vor dem Schreiben hat ein Beispiel, außer dem scheiternden Werkzeug; die Fehler des Aufrufs prüft
der Selbsttest mit drei Aufrufen ohne Baum. Ein Beispiel, das den Baum ändert, committet die Änderung, außer es soll den
Arbeitsbaum mit Änderungen zeigen; jeder Commit ist auf 2001 datiert.

Die Beispiele des Laufnachweises fahren [`e2e-lauf.sh`](../../tools/repo/e2e-lauf.sh) in einem eigenen gestellten
git-Repository mit `tools/harness/working-tree-hash.sh` und einem Gradle-Wrapper, ohne Gradle: Auf einem Stand ohne
Änderungen stimmt `lauf.tsv` genau (`HEAD`, `sha256:` vor dem Hash des Stands, `sauber` ja, Distribution), Ablage und
JUnit-Berichte eines früheren Laufs sind weg, `ende` kopiert genau den neuen Bericht und hängt die Zeile `exit` an; mit
einer geänderten und mit einer neuen Datei steht `sauber` nein mit dem Hash dieses Stands, mit einem geänderten Stempel
`sauber` ja (dieselbe Ausnahme `stempel/` wie im Bericht); `ende` ohne `lauf.tsv` endet
mit Exit 2 und legt keine an.

Danach fährt der Selbsttest die Mutationen der Listen `MUTATIONEN` (gegen `e2e-report.sh`) und `MUTATIONEN_LAUF` (gegen
`e2e-lauf.sh`) in [`e2e-report-selbsttest.sh`](../../tools/repo/e2e-report-selbsttest.sh); jede muss mindestens ein
Beispiel bzw. den Laufnachweis rot machen, eine, deren Muster nicht im Skript steht, bricht mit Exit 2 ab.

Beispiele und Mutationen sind der Fixture-Satz `fixtures-e2e-report-selbsttest`
([`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6): Ein passender Stempel wird
übernommen; trotzdem fährt der Satz allein, wenn `STICHPROBE` ihn nennt. Ein roter Lauf löscht den Stempel. Eingänge
sind das Skript des Selbsttests, die beiden Prüfer, `beispiele.sh`, `tools/harness/working-tree-hash.sh` und
`tools/repo/stempel.sh`.

Der Listenabgleich (`e2e-report-selbsttest.sh liste`) gehört nicht zum Satz. Er läuft in jedem Aufruf des Targets
davor, ohne Stempel, und endet bei einem fehlenden Target oder Task mit Exit 1, bei einer fehlenden oder nicht
lesbaren Datei (`laeufe.tsv`, `repo.mk`, `referenzanwendung/build.gradle.kts`) mit Exit 2; der Satz läuft dann nicht.
Der Satz fährt dieselbe Funktion an gestellten Bäumen: vollständig, Target fehlt, Task fehlt, je Datei fehlt oder ist
nicht lesbar. Die Rezeptzeile, die beide in dieser Folge ruft, hält [`make docs-check`](docs-check.md) gegen die
Spezifikation; unter welchem Target sie steht, hält es nicht.

## Sperren

Keine Testumgebung. `make e2e-report` braucht die Läufe der E2E-Targets auf demselben Commit; der Selbsttest braucht
allein bash, git, awk, sed und die Werkzeuge des Inventars.

## Bindung

Fitness Function „Abdeckungsmatrix“ von [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) zu
Nr. 1 c); Tag-Form und Fallliste nach
[ADR-0111](../../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md);
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
