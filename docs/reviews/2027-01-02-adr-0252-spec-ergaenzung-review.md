# Review-Report: Spezifikation, Ergänzung zu den Klasseneinträgen — 2027-01-02

**Review-Art:** Spezifikation, Gegenlesung gegen ADR und gebauten Stand.

**Gegenstand:** `547535aba`, allein `SPEC-542` Anm. 10 Nr. 12 h), Nr. 13 b), d), e), f), i) und die Zeile der Historie.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

**Eingangs-Kontext:** [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md),
[ADR-0252](../plan/adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md), slice-843 am Stand `0410607c0`
(`Auswahl.java`, `Klassenbild.java`, `klassenauswahl.sh`, `integration-test.sh`, beide Proben).

Alles ist gelesen, kein Lauf: Die Freigabemessung lief zur selben Zeit.

## Antworten auf die drei Fragen

**1. Probelauf (Nr. 12 h)).** Stimmt. Jeder Lauf ohne Auswahl, auch ein Probelauf, vermerkt vor dem Testprozess alle
Testklassen. Endet er rot oder bricht er ab, entwertet die nächste Auswahl jedes bestandene Ergebnis der Einheit.
`stempel/` bleibt. Ein grüner Probelauf ändert keinen Eintrag. Der Code verwirft auch dann, wenn eine rote Testklasse
das Ende erklärt; das sagt Nr. 13 d) nicht eindeutig (F-1).

**2. Nr. 13 d) gegen [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 6.** Präzisierung, keine
Folge-ADR nötig. Die ADR entscheidet, dass ein roter Lauf
die bestandenen Ergebnisse der übrigen Testklassen nicht kostet. Das bleibt der Regelfall. Die Spezifikation legt fest,
wann ein Ergebnis als bestanden gilt: nicht, wenn eine Testklasse ohne Ergebnis blieb oder nichts das rote Ende erklärt.
Sie nimmt nur Übernahmen weg und erlaubt keine neue. Dem Wortlaut nach ist die ADR weiter; die Spezifikation geht im
Rang vor.

**3. Übersprungene Testklasse.** Kein Test der Integration oder der E2E kann heute wegen Daten eines anderen
überspringen. Die einzige Annahme im Bestand steht in `DateiSecretProviderTest` (`assumeTrue(Files.exists(device))` zu
`/dev/zero`). Der Test gehört zu `make test` und hängt an keinem anderen. `@Disabled`, `@Ignore`, bedingte Annotationen
und eigene `ExecutionCondition` gibt es nicht.

Ein Weg bleibt: Stirbt der Testprozess in einem laufenden Fall, meldet Gradle ihn als übersprungen. Ohne rote Testklasse
fahren danach alle wieder. Nur wenn vorher eine andere rot war und der Prozess in der letzten stirbt, fehlen dieser die
Vorgängerinnen; sie selbst fährt trotzdem. Das wiegt gering.

**Empfehlung:** Text lassen, Code nach der laufenden Messung ändern, zusammen mit der nächsten Änderung an der Auswahl
(slice-844). `Auswahl.java` steht mit Prüfsumme in der Freigabe; eine Änderung jetzt kostet die Messung und verhindert
keinen Fall im Bestand. Den Text auf „rot“ zu verengen, nähme eine Zusage zurück. Bis dahin nennt der Plan die
Abweichung.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Nr. 13 f) sagt für jeden roten Lauf ohne Aufzeichnung zu, dass er die rote Testklasse mit dem ganzen Stand vermerkt und sie danach `WECHSELND` sein kann. Der Code tut das allein bei `voll` mit geltender Freigabe. Abgeschaltet, ohne geltende Freigabe, im Probelauf und im Messlauf ruft das Laufskript die Auswertung nicht: Alle Testklassen fahren einmal wieder, und besteht die rote dann, bekommt sie einen Eintrag. Nr. 13 d) nennt Probelauf und Messlauf, aber nicht den abgeschalteten Lauf und den ohne Freigabe, und „anders, auch ein Probelauf“ lässt offen, ob das mit roter Testklasse gilt. | Auftrag „beschreibt, was gebaut ist“; [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 6 | Nr. 13 d) „Endet ein roter Lauf anders“, f) „Zeichnete der rote Lauf nicht auf“; `integration-test.sh` · Zweig `OHNE` | ja, Fall: rot mit `aus`, dann zweimal grün mit Auswahl | Text sagt mehr zu als der Code |
| F-2 | LOW | Weicht allein der Vergleich der Vertragsfälle ab oder fehlt ihr Bericht, endet ein Lauf mit Auswahl rot, ohne dass eine Testklasse rot ist. Nach Nr. 13 d) fährt danach jede wieder. Der Code behält die Einträge, und die Probe hält das so fest. Falsch grün wird nichts, weil jeder Lauf den Vergleich wiederholt. | Nr. 13 d) | `integration-test.sh` · `vergleich` nach `auswahl_fahren`; Probe `Lauf A19 uebernommen` | ja, vorhandener Fall | Text sagt mehr zu als der Code |
| F-3 | LOW | Nach einem Lauf, in dem eine Testklasse ohne Ergebnis blieb oder bei roter Testklasse ein Dienst ausfiel, nennt der Bericht für die übrigen `NEU`, nicht `NICHT-BESTANDEN`: Die Einträge sind sofort gelöscht, ein Vermerk entsteht nicht. Gefahren wird richtig. | Nr. 13 e) | `Auswahl.java` · `stumm \|\| ausfall && !rote.isEmpty()` | ja | Text sagt mehr zu als der Code |
| F-4 | LOW | Zu „Enthält eine Klassendatei ein Attribut, das die Auswertung nicht kennt, zählt sie ganz“ nennt Nr. 13 i) keine Probe, und die Sensor-Beschreibung sagt, dass es keinen Fall gibt. Eine Klassendatei mit fremdem Attribut lässt sich in der Probe mit ASM schreiben. | Reviewer-Auftrag, „Zusage ohne Prüfform“ | Nr. 13 b), i) | ja | Zusage ohne Prüfform |
| F-5 | INFO | War die Aufzeichnung an, aber ungültig, löscht der Code bei einer roten Testklasse allein die bestandenen Einträge mit gleichem Eingang, nicht „jeden“. Sie fährt trotzdem, bis sie besteht. | Nr. 13 f) | `Auswahl.java` · `eintragen`, `gleiche` | ja | Text sagt mehr zu als der Code |

F-4 blockiert nicht, obwohl die Regel Zusagen ohne Prüfform nennt: Der Satz lässt im Zweifel mehr Testklassen fahren.

### Vorschlag zu F-1 und F-2

- **d):** „Endet der Testprozess sonst rot, ist ein roter Lauf einer ohne Auswahl, auch ein Probelauf oder ein Messlauf
  nach Anm. 9, bricht ein Lauf ab oder …, ist er ohne Urteil“. Dazu: „Weicht allein der Vergleich der Vertragsfälle
  (Nr. 2) ab oder fehlt ihr Bericht, bleiben die Einträge; jeder weitere Lauf vergleicht erneut.“
- **f):** „Zeichnete der rote Lauf nicht auf“ auf den vollen Lauf mit geltender Freigabe beschränken und sagen, dass ein
  Lauf ohne Urteil, der nicht auswählt, die rote Testklasse nicht vermerkt.

Der Satz zu f) nimmt für abgeschaltete Läufe die Erkennung als `WECHSELND` zurück. Dafür fahren danach alle
Testklassen einmal. [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 2 lässt einen Lauf ohne
geltende Freigabe „wie heute“ gelten; für den ausdrücklich
abgeschalteten sagt sie nichts. Soll die Erkennung auch dort gelten, ist es eine Änderung am Code, ebenfalls nach der
Messung, und der Text bleibt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Widerspruch zu Lastenheft oder ADR | keiner im Text |
| Decken-Regel, auch in der Historie | ohne Befund |
| Nr. 13 b) gegen `Klassenbild.java` | Reihenfolge, Parameter, Quelldatei, Version, innere Klassen und Annotationen sind gebaut; Zeilennummern zählen nicht. Die Probe hat Fälle zu Parametern, Quelldatei und Zeilennummern |
| Abbruch, `SIGKILL`, nicht lesbare Angabe (Nr. 13 d)) | wie gebaut, mit Fällen |
| Testklasse ohne Ergebnis; rote Testklasse bei ausgefallenem Dienst | wie gebaut, mit Fällen; zum Grund im Bericht F-3 |
| „solange ein Stempel der Einheit passt, tut es das nicht“ | keine neue Erlaubnis: benennt, was für Probelauf und hartes Ende schon gilt |
| Weniger fahrende Testklassen als bisher zugesagt | eine Stelle, unbedenklich: Annotationen, in die der Übersetzer Zeilennummern schreibt, zählten nach dem alten Wortlaut mit. Alle übrigen Änderungen lassen gleich viele oder mehr fahren |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Text sagt mehr zu als der Code · Zusage ohne Prüfform

## Verdikt

**Merge-blockierend:** nein. Der Text widerspricht weder ADR noch Lastenheft, und die laufende Messung ist nicht
berührt. F-1 und F-2 gehören vor dem Einbau in den Text, weil er sonst nicht beschreibt, was gebaut ist; der Code muss
dafür nicht geändert werden.

**Übergabe:** an den Verfasser der Spezifikation; F-4 und die übersprungene Testklasse an slice-844.

## Erledigung

Stand 2027-01-02, nach dem Review. Code ist nicht geändert.

| ID | Erledigung |
|---|---|
| F-1 | behoben in Nr. 13 d) und f). Ein roter Lauf ohne Auswahl ist ohne Urteil und vermerkt keine Klasse. Maßgeblich ist die eingetragene Freigabe: Ist sie eingetragen, aber erloschen, wertet der Code weiter je Testklasse aus. |
| F-2 | behoben in Nr. 13 d), beschränkt auf Läufe mit Auswahl; ohne Auswahl verwirft der Code auch dann. |
| F-3 | behoben in Nr. 13 e). |
| F-4 | bleibt ohne Fall: Der Satz lässt allein mehr Testklassen fahren, und die Übersetzer des Repos schreiben kein solches Attribut. Die Sensor-Beschreibung nennt das. |
| F-5 | behoben in Nr. 13 f): Der Satz gilt allein, wenn die Aufzeichnung aus war. |
| Übersprungene Testklasse | Der Text bleibt. Die Abweichung steht in slice-844 §6; der Code folgt mit der nächsten Änderung an `Auswahl.java`. |
