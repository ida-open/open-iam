# ADR-0113: Existenz von Stellen in Abdeckungstags prüfen

**Status:** Accepted

**Datum:** 2026-12-15

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) allein in Nr. 1 d) und Nr. 5
bei der maschinellen Prüfung des Freitextbeginns, in Nr. 4 bei der Menge der Formbefunde und in Nr. 2 d) und Nr. 6
soweit diese auf jene Prüfung und ihre Grenze verweisen. Die Ausgabe je Kennung, die Teststufen und die übrigen
Entscheidungen gelten fort.

**Bezug:** keine Anforderung des Lastenhefts.
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Herkunft der Ergebnisse) und
[ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Tag-Form).

**Schärft:** [`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 1 c),
Nr. 4 bis 6.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Tags der Form `@spec SPEC-441 Nr. 2 c)` verbinden einen Fall und eine belegte Stelle. Das Werkzeug prüft die Kennung,
und das Review prüft den Wortlaut an der Stelle gegen das Orakel. Fehler wie eine vorhandene Nummer mit einem
Buchstaben aus einer anderen Nummer fielen in der Nachschau mehrerer Nachtag-Slices auf.

Die Stellen der Spezifikation haben drei Kontexte. Ein Abschnitt kann Nummern und Buchstaben führen, einen
Buchstaben ohne Nummer führen oder die Gliederung unter einer Anmerkung führen. Eine Kennung aus einer Tabelle
kann eine Anmerkung in demselben Abschnitt benennen. Der Bestand führt auch `(d)` im Listenmarker sowie eine
linksbündige Fallliste, die nach der Tabelle unter `Nr. 12` steht. Ein zeilenweiser Leser mit Abschnitt, Anmerkung
und Nummer als Zustand kann diese Stellen adressieren. Der Bestandsabgleich im Slice-Plan (siehe Geschichte) hält
die geprüften Formen und Randfälle fest.

## Entscheidung

Wir wählen **die Formprüfung am strukturierten Freitextbeginn gebundener Tags für `SPEC-<NNN>`** (Option B).

1. Der Freitext bleibt vollständig in der Fallliste. Eine Stellenfolge beginnt mit `Anm. n`, `Nr. k` oder `x)` und
   wird bis zum Beginn weiterer Prosa gelesen. Eine Nummer kann einen Buchstaben führen. Komma und `und` trennen
   einzelne Stellen. `bis` verbindet zwei erkennbare Stellen. Ein Bereich verlangt geordnete Grenzen derselben
   Ebene und desselben Nummernkontexts. Jedes Glied einschließlich der Grenzen muss existieren. Eine absteigende
   Folge wie `Nr. 2 bis 1`, der Wechsel des Nummernkontexts wie `Nr. 2 a) bis Nr. 3 b)` und eine Lücke
   zwischen gültigen Grenzen sind je ein nicht auflösender Bereich. Nach der ersten Nummer sind weitere Nummern
   ohne wiederholtes `Nr.` möglich; ein einzelner Buchstabe übernimmt die zuletzt genannte Nummer. Ein
   numerischer Unterpunkt `(m)` bleibt Freitext. Ein freier Buchstabe gilt im jeweiligen Abschnitt oder der
   Anmerkung vor ihrer ersten Nummer.
2. Die Stelle richtet sich nach der Überschrift der Kennung. Fehlt diese, bindet allein eine Tabellenzelle mit
   `Anm. n` in ihrer Definitionszeile an dieselbe Anmerkung im Abschnitt der Tabelle. Eine Überschrift ohne
   Gliederung und eine Tabellenzeile ohne solche Bindung definieren die Kennung. Eine zusätzliche Stellenangabe
   kann dort nicht auflösen. Eine ausdrückliche Anmerkung begrenzt die Suche; ohne ausdrückliche Anmerkung läuft die
   Suche vor der ersten Anmerkung der eigenen Überschrift.
3. Je Tag-Zeile meldet der Lauf den ersten zutreffenden Grund. Ein leerer Tag ergibt `ohne-kennung`, auch bei
   fehlendem Ziel. Ein Tag mit Kennung ohne Ziel ergibt `ohne-ziel`, auch bei undefinierter Kennung. Ein
   gebundener Tag mit undefinierter Kennung ergibt `nicht-definiert`. Für einen gebundenen Tag mit definierter
   `SPEC`-Kennung ergibt die erste nicht auflösende Stelle oder der erste nicht auflösende Bereich
   `stelle-nicht-definiert`. Die Prüfung läuft vor der Zusammenführung von Klassen- und Fall-Tags. Der
   mangelhafte Tag zählt weder in Fallliste noch Matrix. Ein eigener gültiger Tag derselben Kennung zählt
   weiter. Exit 2 bleibt vorrangig.
4. Matrixschlüssel, Ausgaben für befundfreie Eingänge und Werkzeuggestalt bleiben gleich. Die Formprüfung beurteilt
   die Existenz, die Zuordnung zum Inhalt des Tests bleibt beim Review. Lastenheft- und Katalog-Kennungen behalten
   ihren Freitext. Das Werkzeug läuft außerhalb von `make gates`; sein Selbsttest prüft gestellte Bäume.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Die Nachschau prüft die Stelle weiter | Keine neue Prüflogik | Derselbe mechanisch erkennbare Fehler bleibt möglich |
| **B — Existenz eines begrenzten Freitextbeginns prüfen** | Hält Nummer, Buchstabe und Anmerkung gegen ihren Kontext; die Matrix bleibt je Kennung stabil | Die unterstützte Gliederungs- und Zitierform muss verbindlich beschrieben werden |
| C — Alle Verweise im Freitext mit einem Markdown-Parser auflösen | Könnte auch tiefere Unterpunkte und Bezüge auf andere Kennungen prüfen | Neue Auswertung von Prosa; zusätzliche Abhängigkeit; die Matrix braucht diese Tiefe nicht |

## Konsequenzen

- Positiv: Eine falsche Nummer oder ein Buchstabe im falschen Nummernkontext führt zur Tag-Zeile, bevor die Matrix
  den Tag zählt.
- Negativ, akzeptiert: Tiefer gegliederte Unterpunkte und benannte Teilabschnitte ohne eigene Überschrift bleiben
  Freitext. Gleiche freie Buchstaben im selben Abschnitt belegen ihre Existenz. Das Review löst die beabsichtigte
  Bedeutung und Mehrdeutigkeit auf.
- Folgepflicht: Der Implementer ergänzt die Auswertung und die Beschreibung des Sensors. Der Abschluss verlangt den
  Vergleich mit dem Bestand. Bei einem Befund führt der Planner die Korrektur im zuständigen Test-Slice oder in
  einem eigenen Folge-Slice.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Selbsttest mit gestellten Bäumen und Mutationen | Auflösung in ihrem Kontext, Befundvorrang, unveränderte Ausgaben bei gültigem Eingangsbestand | `make spec-abdeckung-selbsttest` |
| Werkzeug über dem Bestand | Formprüfung an den tatsächlichen Tags; der Lauf nennt Ort und Ausgang | `make spec-abdeckung` |

## Re-Evaluierungs-Trigger

Das Review weist an einem gültigen Tag eine falsche Auswahl nach, weil zwei gleich bezeichnete Stellen im
selben Abschnitt liegen und keine unterstützte Bindung unterscheidet. Der Review-Report trägt die Tag-Zeile und
beide Stellen; dann wird geprüft, ob ein eindeutiger Zitierkontext erforderlich ist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-14 | Proposed | [Entscheidungsvorschlag für Slice 443](../planning/in-progress/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md#entscheidung-und-übergabe) |
| 2026-12-15 | Accepted | Menschliche Freigabe zur Welle 11: „ja auch künftig prüfen -> also B“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
