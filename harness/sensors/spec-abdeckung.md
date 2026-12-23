# `make spec-abdeckung` — verknüpft Testfälle mit Festlegungen und weist bestandene Fälle aus

## Vertrag

`make spec-abdeckung` ist ein Werkzeug, kein Gate. Es fährt vorher `make test` und liest danach ohne Gradle, Docker
und Netz: die Tags `@spec` im Testquelltext, Lastenheft und Spezifikation, die Herkunft der Test-Einheiten
(`build/stempel/abdeckung/herkunft`) und die Berichte der Vertragsfälle unter `build/reports/contract-test/`. Es
schreibt die Fallliste `build/spec-abdeckung/faelle.tsv` und die Matrix
[`docs/developer/spec-abdeckung.md`](../../docs/developer/spec-abdeckung.md), beide ohne Datum, Rechner und Commit.
Tag-Form, Art, Ergebnis, Ausgaben und Exit legt
[`SPEC-545`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 fest; Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; Entscheidung
[ADR-0111](../../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0113](../../docs/plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
[ADR-0114](../../docs/plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md) und
[ADR-0115](../../docs/plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).

`make spec-abdeckung-selbsttest` steht in `make gates` und prüft das Werkzeug allein an gestellten Bäumen (unten,
[Beispiele](#beispiele)); es liest den Bestand nicht und wird von ihm nie rot.

## Der Tag

```kotlin
/**
 * Persistenz und Transaktionssperren des PostgreSQL-Zähleradapters.
 *
 * @spec SPEC-441 Nr. 3
 */
class PostgresCounterStoreIntegrationTest {
    /** @spec LH-FA-02 Negative */
    @Test
    fun `…`() {
    }
}
```

Eine Zeile eines KDoc oder Javadoc (`/** … */`), die nach `/**` bzw. `*` und Leerraum mit `@spec` beginnt, ist ein
Tag. Das KDoc steht unmittelbar vor einer Klasse oder einem Fall; dazwischen stehen allein Annotationen, auch über
mehrere Zeilen, keine Leerzeile und kein Kommentar. Das erste Wort ist die Kennung: `SPEC-<NNN>`, eine Kennung des
Lastenhefts, eine Verfeinerung `LH-FA-<NN>.<a>` oder eine Katalog-Kennung aus der ersten Spalte einer Tabelle der
Spezifikation (`REG-E2E-016`), mit oder ohne Code-Span. Das erste `|` steht am Zeilenanfang oder nach Leerzeichen
oder Tabulatoren. Nach `LH-FA-<NN>` ist ein folgendes `Happy`, `Boundary` oder `Negative` das Kriterium. Der Rest
steht als Freitext (`Nr. 3`) vollständig in der Fallliste. Ein Tag der Klasse gilt für jeden ihrer Fälle.
Nennen Klasse und Fall dieselbe Kennung mit demselben Kriterium, zählt sie einmal, mit dem Freitext des Falls. Eine
Kennung in einem Zeilen- oder Blockkommentar, im Rumpf oder im Namen ist kein Tag.

Fall und umgebende Klasse liefert die Erkennung von `make umzugsbilanz`
([Sensor](umzugsbilanz.md)); `tools/repo/spec-abdeckung.sh` liest ihr Programm aus `tools/repo/umzugsbilanz.sh`.

### Stellen im Freitext

Für einen gebundenen Tag mit definierter `SPEC-<NNN>` prüft der Lauf den strukturierten Freitextbeginn. Eine
Stellenfolge beginnt mit `Anm. n`, `Nr. k` oder `x)`. Die Prüfung liest einzelne Angaben, Aufzählungen mit Komma
oder `und` und Bereiche mit `bis`. Die zweite Grenze eines Bereichs liegt auf oder nach der ersten Grenze.
Beide liegen auf derselben Ebene im selben Nummernkontext, und jede Stelle dazwischen existiert.
Die Abschnittsüberschrift und eine gegebenenfalls benannte Anmerkung
legen den Kontext fest. Eine Kennung aus einer Tabellenzeile bindet ihre Anmerkung über eine eigene Zelle.
Die Prüfung läuft je Tag vor der Zusammenführung von Klassen- und Fall-Tags. Ein gültiger Tag derselben Kennung
zählt auch bei einem Stellenbefund auf einer anderen Zeile.

Ein Stellenmarker endet am Ende des Freitextes oder vor einem Zeichen außerhalb von Buchstaben, Zahlen und
Unterstrich. Die Wortzeichenklasse gilt für Unicode und die Fallliste hält die ursprüngliche Schreibweise.
Nach einer Anmerkung kann die erste Nummer oder der erste freie Buchstabe direkt, nach Komma oder nach `und` folgen.
Numerische Unterpunkte wie `(0)` und `(01)` bleiben im Freitext und lassen eine Folgestelle nach dem Trennwort
prüfbar. Zwei erkennbare Grenzen auf verschiedener Ebene ergeben einen Befund für den Bereich.

Der Schlüssel der Matrix bleibt die Kennung mit ihrem etwaigen Kriterium. Die Stellenangabe gehört zum
Freitext der Fallliste. Numerische Unterpunkte `x) (m)` und der weitere Fließtext liegen außerhalb der Stellenprüfung.

## Art und Ergebnis

| Quellsatz | Art | Ergebnis in der Fallliste |
|---|---|---|
| `src/test` | Unit | das der Einheit `test-<Projekt>-jdk<z>` in der Herkunft, gleich ob gelaufen oder übernommen; bei `PASS` für einen Fall mit `@Disabled` (am Fall oder an der Klasse) `nicht gelaufen` |
| — (Bericht der Vertragsfälle) | Contract | `ergebnis` je Eintrag, Kennung ist die `ruleId`; ein Tag ist nicht nötig |
| `src/integration` | Integration | `nicht bewertet` |
| `src/durchstich` | E2E | `nicht bewertet` |

Ein Tag in einem anderen Quellsatz zählt nicht, ebenso ein Tag an einem Fall der Art Unit, dessen Projekt keine Zeile
in der Herkunft hat; der Lauf nennt ihn als Hinweis, ebenso einen Tag an einer Klasse ohne erkannten Fall. Integration
und E2E lesen die Herkunft nicht. Die externen Verbraucher-Beispiele haben keine eigene Herkunftszeile. Die
Matrix kann den getaggten Unit-Fall des Testkits ausweisen, der das Ergebnis des Verbraucher-Laufs prüft.

Die Herkunft bestimmt die Module der beiden Vertragsberichte. Jeder Eintrag wird anhand von `portId` und `ruleId`
eindeutig zugeordnet. Im zuständigen Bericht nennt `kataloge` die weiteren Umsetzungen unter `weitereAdapter`.
Dieselbe `ruleId` darf an mehreren Ports vorkommen. Eine Katalogzeile oder die
[Bereichstabelle](../../spec/specification.md#bereiche-der-vertragskennungen) definiert die Kennung. Familienpräfix
und Anzahl der Dezimalstellen müssen übereinstimmen, beide Bereichsgrenzen zählen mit. Bei einer Teilkennung
bestimmt die Szenariozeile der Elternkennung die erlaubten Teilnummern. Sie beginnen mit einer Ziffer von 1 bis 9.
Der Berichtsleser erwartet die Fallliste im Feld `befunde` und akzeptiert den optionalen Kataloganhang. Beide Listen
folgen der Zeilenform der Testkits mit Kommas zwischen den Einträgen.
Der Berichtskopf kann `PASS`, `FAIL` oder `ERROR` tragen. Für die Zählung gilt das `ergebnis` der einzelnen Einträge.

### Integrationsnachweis je Einheit

Der Lauf liest `build/stempel/einheiten` aus `make test` und führt registrierte Kennungen
`integration-<Projekt>-jdk<z>` in der Matrix. Die Reihenfolge folgt der Kennung. Der Lauf prüft je Einheit
die reguläre Stempeldatei ohne Symlink auf Format, Einheit, Hash und `PASS`. Anschließend rechnet
`stempel.sh integration-hash` den Eingangshash im ausgewerteten Baum nach. Er bindet Betriebssystem und
Architektur ein. Die veröffentlichte Matrix entsteht auf Linux x86_64.
Der echte Hashaufruf läuft im eigenen Werkzeugbaum. Bei einem davon abweichenden `--wurzel` mit formgültigem
Stempel erwartet der Prüfer explizite Hashdaten, wie sie der Selbsttest aus seinem Sollverzeichnis bereitstellt.
Fehlende Hashdaten dort oder gesetzte Fixture-Hashdaten im eigenen Werkzeugbaum ergeben Exit 2.

| Prüfstatus | Beleg oder Hinweis |
|---|---|
| `Einheit PASS` | Relativer Link auf die Datei mit dem passenden Eingangshash |
| `nicht bewertet` | `Stempel fehlt`, `Stempelform ungültig`, `Eingangshash weicht ab` oder `Einheit nicht stempelbar` |

Ein Stempel mit abweichendem Plattformhash führt zu `Eingangshash weicht ab`. Die Fallliste führt für Integration
und E2E weiter `nicht bewertet`. Das fallgenaue E2E-Ergebnis kommt aus dem Laufbericht für den zugehörigen
sauberen Commit. [E2E-Bericht](e2e-report.md)

## Die Matrix

Die Tabelle *Festlegungen mit Fällen* hat eine Zeile je Kennung, die ein Fall oder ein Vertragsfall nennt, bei
`LH-FA-<NN>` je Kriterium und ohne Kriterium in einer eigenen Zeile: Unit und Contract zählen bestandene Fälle,
Integration und E2E getaggte. Danach die Blöcke *Ohne Nachweis* (jede `SPEC-<NNN>` außer denen der Tabelle in §7 der
Spezifikation, jedes `LH-FA-<NN>` je Kriterium `Happy`, `Boundary` und `Negative` und jedes `LH-QA-<NN>`, das kein
Fall nennt), *Allein außerhalb von `make test`*, *Festlegungen eines Werkzeugs* (die Kennungen der Tabelle in §7, die
kein Fall nennt), *Getaggt, nicht bestanden* und *Befunde*. Jede Festlegung steht damit genau einmal: in der Tabelle,
unter *Ohne Nachweis* oder unter *Festlegungen eines Werkzeugs*. Eine Zeile `LH-FA-<NN>` ohne Kriterium ist keine
dieser Festlegungen und deckt keine; ihre drei Kriterien stehen unter *Ohne Nachweis*, bis ein Fall sie nennt.

Die Fallliste speichert Port, unveränderte Kennung und Ergebnis jedes gültigen Vertragsfalls. Die Contract-Spalte
zählt ein gültiges Paar einmal, wenn jede angemeldete Umsetzung genau ein gültiges Ergebnis mit `PASS` trägt.
Ein gültiges `FAIL` erscheint auch unter *Getaggt, nicht bestanden*. Bei einem fehlenden oder fehlgeschlagenen Lauf
ist der Contract-Wert dieses Paars `0`. Fehlen alle angemeldeten Ergebnisse, führt die Matrix die Kennung mit `0`
und die Fallliste enthält keine Ausführung dieses Paars. Die Adapterkennung `-` verlangt ein Ergebnis mit genau
diesem Modulwert. Ein fehlendes oder leeres `modul` liefert dafür keinen Nachweis.

Die Matrix verlinkt definierte Kennungen auch bei reinen Tags und ohne Nachweis. Das Ziel ist die Überschrift der
Kennung im Lastenheft oder in der Spezifikation. Bei einer Kennung aus einer Tabelle führt der Link zur Überschrift
ihres Katalogs, Vertragsbereichs oder Szenarios. Definitionen unter derselben Überschrift teilen sich das Ziel.
Bei mehreren möglichen Überschriften entscheidet genau eine Zeile der
[kanonischen Matrixziele](../../spec/specification.md#kanonische-matrixziele). Ihr Ziel muss die Kennung definieren.

Die Matrix im Repository zeigt den Stand ihres Commits. Ein Slice, der Tags setzt oder die Matrix liest, fährt
`make spec-abdeckung` und committet die Matrix.

## Grenze — was ein Eintrag nicht abdeckt

1. **Bedeutung des Tags** — Die Stellenprüfung ermittelt die Existenz auf den beschriebenen Gliederungsebenen. Das
   Review hält den Wortlaut gegen den Test und löst den gemeinten Bezug bei wiederholten Buchstaben im selben
   Kontext auf. Ein Tag der Klasse gilt auch für Fälle ohne Nachweis der Festlegung. Permanent
   ([ADR-0113](../../docs/plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Entscheidung Nr. 4).
2. **Ergebnis je Einheit** — Ein Fall, den eine Annahme im Rumpf abbricht, zählt als bestanden, solange seine Einheit
   `PASS` hat; nur `@Disabled` im Quelltext macht ihn zu `nicht gelaufen`. Der Integrationsnachweis gilt je Einheit.
   Die Integrations- und E2E-Spalten zählen Tags. Heilbar mit einer Ablage je Unit-Fall neben dem Stempel
   (Re-Evaluierungs-Trigger der ADR).
3. **Erkennung über Text** — Ein Ziel erkennt das Werkzeug zeilenweise: Klasse an `class`, `interface`, `object`,
   `enum` oder `record` mit Namen, Fall an einer der drei Fall-Annotationen vor `fun` bzw. vor einer Java-Methode. Ein
   Fallname in Backticks ist nie eine Klasse, auch mit einem dieser Wörter darin; nach einer Annotation über mehrere
   Zeilen liest es den Rest ihrer Schlusszeile weiter (`) @Disabled`, `) fun x()`). Klammern in Zeichenketten einer
   Annotation zählt es mit. Ein KDoc vor einem `companion object` ohne Namen ist `ohne-ziel`. KDoc-Zeichen in
   Zeichenketten, auch in mehrzeiligen, liest es wie Quelltext. Zwei Klassen gleichen einfachen Namens in derselben
   Datei teilen ihre Tags.
4. **Anker** — Der Lauf leitet den Anker aus Überschriften mit ein bis sechs Rauten ab. Buchstaben werden klein,
   Ziffern, `-` und `_`
   bleiben stehen, Leerraum wird `-`, die übrigen Zeichen entfallen. `make docs-check-host` löst die Verweise auf.
   Eine undefinierte Kennung im Befundblock steht als Text. Ein Slice committet die Matrix nach befundfreiem Lauf.
5. **Spezifikation** — Das Werkzeug liest Überschriften, Tabellenzeilen und Gliederung zeilenweise. Außerhalb von
   Tabellen, Zitaten und umzäunten Codeblöcken zählen die Marker für Anmerkung, Nummer und Buchstabe als Gliederung.
   Tabellenzeilen in Zitaten und umzäunten Codeblöcken definieren keine Kennung. Ein Codezaun kann am Beginn
   einer eingerückten Zeile oder direkt am Listenmarker öffnen. Die passende Schließmarke steht nach möglicher
   Einrückung für sich.
   Die Festlegungen eines Werkzeugs sind die der ersten Tabelle
   nach der Überschrift `## 7. Festlegungen der Harness-Werkzeuge`. Ändert sich die Überschrift, stehen die
   Festlegungen unter *Ohne Nachweis*.

**Wie groß der Ausschnitt ist, sagt der Lauf:** Die letzte Zeile nennt die Zahl der Fälle mit Kennung, der
Festlegungen ohne Nachweis und der Befunde.

## Ausgabe und Ausgänge

Je Befund eine Zeile `pfad:zeile: grund: kennung` auf stdout; Hinweise und die Summe beginnen mit `spec-abdeckung:`.
Je Tag-Zeile gilt der erste zutreffende Grund in dieser Reihenfolge: `ohne-kennung` (`@spec` ohne Wort),
`ohne-ziel` (das KDoc steht vor keiner Klasse und keinem Fall), `nicht-definiert` (die gebundene Kennung fehlt)
und `stelle-nicht-definiert` (die Stelle oder der Bereich unter einer definierten Spec-Kennung fehlt).
Beim Stellenbefund folgt auf die Kennung die erste fehlende Stelle oder der erste nicht auflösende Bereich.
Im Vertragsbericht ergibt eine undefinierte `ruleId` den Befund `vertrag-kennung-nicht-definiert`. Ab der zweiten
Zeile mit demselben Port-Kennungspaar gilt ohne weitere angemeldete Umsetzung `vertrag-kennung-doppelt`.
Mit Anmeldung gilt der Befund für fremde Berichte, unregistrierte Umsetzungen und wiederholte Ergebnisse derselben
Umsetzung. `vertrag-lauf-fehlt` nennt die erwartete Umsetzung an der Katalogzeile. `vertrag-registrierung-ungueltig`
bezeichnet eine mehrdeutige Anmeldung oder falsche Portzuordnung. Jeder Befund nennt `portId` und `ruleId`.
Die beanstandeten Einträge fehlen in Fallliste und Matrixzählung.

`matrix-linkziel-ungueltig` gilt bei fehlender oder mehrfacher kanonischer Zuordnung, einem unauflösbaren Anker
oder einer vorhandenen Überschrift ohne Definition der Kennung. Die Meldung nennt Spec-Pfad, Kennung, Zeile der
Zuordnung oder der ersten Definition, das etwaige Ziel und die zulässigen Zielüberschriften. Die bestehende Matrix
bleibt bytegleich. Auf einem Baum ohne Matrix entsteht bei diesem Befund nur die Fallliste.

| Exit | Bedeutung |
|---|---|
| 0 | Kein Befund; Festlegungen ohne Nachweis und Hinweise sind möglich |
| 1 | Mindestens ein Formbefund. Die Fallliste führt die gültigen Einträge. Die Matrix wird bei gültigen Linkzielen neu geschrieben. |
| 2 | Fehlende oder unlesbare Eingänge, ein Werkzeugfehler oder eine gescheiterte Dateiablage. Exit 2 hat Vorrang. |

Eingangs- und Verarbeitungsfehler vor der Ablage lassen vorhandene Ausgaben unverändert. Ein Ausgabepfad, an dem
ein Verzeichnis steht, ergibt Exit 2 vor der Ablage. Der Lauf legt die Fallliste zuerst ab, anschließend die Matrix.
Die Integrationshinweise lassen Exit 0 zu. Exit 2 gilt bei fehlender oder unlesbarer Einheitenliste, formwidriger
oder doppelter Integrationskennung, einem Lesefehler an einer regulären Stempeldatei sowie einem gescheiterten
Hashaufruf oder dessen formwidriger Ausgabe. Der Hashaufruf liefert entweder einen kleingeschriebenen
64-stelligen Hexwert oder `nicht-stempelbar (<Grund>)` in genau einer Zeile.

## Beispiele

`make spec-abdeckung-selbsttest` baut je Beispiel aus `tools/repo/spec-abdeckung/beispiele.sh` einen Baum in einem
Wegwerfverzeichnis, mit Lastenheft, Spezifikation, Herkunft und Bericht der Vertragsfälle, und fährt das Werkzeug
darin. Verglichen werden Exit, die Fallliste, die genaue Menge der Befundzeilen, genannte Zeilen von Ausgabe und Matrix
und in einem Beispiel die ganze Matrix samt zweitem, byte-gleichem Lauf. Die Soll-Ausgabe kann auch vorgeben, dass
eine Zeile fehlt. Bei Exit 2 darf weder Fallliste noch Matrix entstehen. Beispiele halten nackte und eingerückte
Tabellenzeilen, Gegenproben in Zitaten und Codeblöcken sowie getaggte und ungetaggte Fälle ohne Herkunft. Die
Codeproben halten Zaunöffnungen an Listenmarkern und echte Tabellen nach dem Zaun. Sie halten kürzere oder
andersartige Marken und Marken mit Listenmarker oder Textrest als Code im aktiven Zaun. Je Form des Tags, je Art,
je Befund und je Grund für Exit 2 gibt es ein Beispiel, für den Befund `nicht-definiert` je Form der Kennung und
der Definition, für einen unlesbaren Bericht je Form.
Die Formgrenzenproben vergleichen Stellen vor Satzzeichen, Folgestellen nach Anmerkung und numerische
Unterpunkte mit den ungekürzten Freitexten und der genauen Befundmenge. Sie halten Wortgrenzen zu Unicode-Zeichen.
Die Stellenproben halten Abschnittsgrenzen, Nummernkontext, Anmerkungsbindung, Folgen und Bereiche vor der
Zusammenführung von Klassen- und Fall-Tags. Die Befundprobe hält die erste fehlende Stelle und der Vollvergleich
hält die byte-gleichen Ausgaben für gültige Stellen.
Die Berichtsproben halten explizite Katalogzeilen, Einzelwerte, beide eingeschlossenen Bereichsgrenzen und die
festgelegte Breite. Sie prüfen Teilnummern und doppelte Paare auch über Berichtsgrenzen hinweg. Ein gültiges
`FAIL` bleibt in der Fallliste und im Block *Getaggt, nicht bestanden* und zählt in der Contract-Spalte null.
Die Integrationsproben prüfen die sortierten Statuszeilen aus gültigen, fehlenden, formwidrigen, hashfremden und
nicht stempelbaren Belegen. Sie halten die unbewerteten Zeilen der Fallliste für Integration und E2E. Fehler am
Register, am Stempelleser und am Hashaufruf gehen vor einem Formbefund und lassen die vorhandenen Ausgaben stehen.
Die Linkproben lösen reine Tag-Zeilen und Festlegungen ohne Nachweis auf. Sie prüfen eine Zuordnung zur zweiten
Definitionsüberschrift sowie fehlende, doppelte, unauflösbare und fachfremde Zuordnungen. Bei Linkbefunden
vergleichen sie die alte Matrix byteweise oder prüfen, dass keine Ausgabedatei entsteht. Ein gestellter Ordner am
Pfad der Fallliste belegt den Exit 2 und den Erhalt der alten Matrix bei diesem Ablagefehler.
Ein Beispiel stellt ein scheiterndes `tr` mit Exit 1 vorn in den `PATH`. Ein Beispiel hält die
Maskierung von `|` in Datei, Klasse und Fall einer Zeile der Matrix. Danach fährt der Selbsttest die
Liste `MUTATIONEN` in `tools/repo/spec-abdeckung-selbsttest.sh`: Jede Mutation ändert eine Zeile des Werkzeugs und
muss mindestens ein Beispiel rot machen; eine, die keines rot macht, ist Exit 1, eine, deren Muster im Werkzeug nicht
steht, Exit 2.

`make spec-abdeckung-selbsttest` bindet diese Beispiele als `fixtures-spec-abdeckung-selbsttest` an
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6. Die Target-Bindung, der
Stempelrahmen, das Laufskript, der Prüfer, die Sollfälle und die gelesene Fallerkennung bilden den Hash-Eingang.
Bei einem frischen `PASS` schreibt der Lauf den Stempel. Ein gültiger Stempel gilt mit Kennung und Hash als `PASS`.
Trotz passendem Stempel fährt der Satz allein, wenn `STICHPROBE` ihn nennt. Endet er dann ohne `PASS`, entwertet das
Target den Stempel und endet rot. `make stempel-check` folgt dem Satz. Das einzelne Target fährt die
Inventarprüfung und `make d-check-verify` ohne Gradle. Der Satz liest gestellte Bäume in eigenen Git-Repositories.
`make stempel-probe` belegt im gestellten Satz, dass der Git-Index des Aufrufers bytegleich bleibt und die Prüfung bei
fremden Git-Daten und Vorlagen ihren eigenen Worktree behält. Eine unlesbare Projektquelle außerhalb der Satz-Eingänge
lässt den gültigen Stempel unverändert übernehmen.

## Bindung

[ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0111](../../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0113](../../docs/plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
[ADR-0114](../../docs/plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md),
[ADR-0115](../../docs/plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md),
[`SPEC-545`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12, Erkennung der Fälle nach
[`SPEC-544`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 11 Nr. 2.
