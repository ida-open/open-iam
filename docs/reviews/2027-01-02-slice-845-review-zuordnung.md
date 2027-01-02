# Review-Report: slice-845, Zuordnung der Vorbereitung — 2027-01-02

**Review-Art:** Code, gezielt auf die geänderte Zuordnung in der Sonde.

**Gegenstand:** `2076be1da` auf dem Stand `ac73d54fb`; aus `6fec8642f` allein das Zusammenwirken mit der Zuordnung.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

**Eingangs-Kontext:** Plan slice-845 (§3, A9 bis A12),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `AGENTS.md`, Sensor-Beschreibung
der Aufzeichnung.

## Ergebnis zur Kernfrage

Ja, in einem Fall kann ein Eingang fehlen: Eine fremde Erweiterung lädt eine Projektklasse über die Hilfsklassen von
JUnit und behält sie für den ganzen Testprozess (F-1). Die Sonde davor erfasste ihn. Im Bestand gibt es keine solche
Erweiterung, und übersprungen wird noch nichts. Alle anderen Gegenbeispiele erfasst die Sonde.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `junitFragt` prüft allein den ersten Rahmen hinter dem JDK. Ruft eine Bibliothek `ReflectionSupport.tryToLoadClass`, gilt das Laden als das von JUnit und zählt nur zu einer Testklasse, zwischen den Testklassen und in der laufenden. Plan und Sensor-Beschreibung sagen zu, dass es für jede zählt. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); Plan §3 „eine andere Bibliothek“ | `Sonde.java` · `if (!name.startsWith("org.junit."))` | ja, Fall unten; kein vorhandener Fall | Eingang einer Testklasse fehlt |
| F-2 | LOW | Zählt die Prüfung auf eine andere Bibliothek nicht mehr (`return false` durch `continue` ersetzt), bleiben alle Fälle zu A9 bis A12 grün. Plan §3 führt sie nicht als ungeprüft. Die übrigen Zellen der Probe liefen mit dieser Mutation nicht. | Reviewer-Skill, „Tragende Stelle ohne Fall“ | `aufzeichnung-probe.sh` · `# --- A23: Vorbereitung einer Testklasse durch JUnit` | ja, Mutation | Tragende Stelle ohne Fall |
| F-3 | INFO | Ein Annotationstyp des Projekts an einer Testklasse zählt für jede Testklasse, Grund „außerhalb der Testklassen“: JUnit lädt ihn vor dem Beginn des Testgerüsts. Das ist sicher, nur breiter als nötig, und war vorher ebenso. | Maintainability | `Sonde.java` · `"außerhalb der Testklassen"` | ja | Zuordnung breiter als nötig |
| F-4 | INFO | Die Probe meldet die neuen Fälle als `A23`. So heißen in ihr und im Plan von slice-842 schon die Fälle zur Liste einmaliger Arbeit; der Plan von slice-845 nennt die neuen A9 bis A12. Eine Meldung `FEHLT A23` ist mehrdeutig. | Maintainability | `aufzeichnung-probe.sh` · `# --- A23, A24: die Liste einmaliger Arbeit` | nein | Kennung doppelt vergeben |

F-2 ist LOW statt MEDIUM, weil der fehlende Fall zu F-1 gehört und mit dessen Korrektur entsteht.

### Gegenbeispiel zu F-1

`fremd.Halter` liegt in einem Archiv außerhalb des Projekts. Sein Konstruktor lädt beim ersten Mal
`ReflectionSupport.tryToLoadClass("…GegBib")` in ein statisches Feld. `GegBibEinsTest` und `GegBibZweiTest` tragen
`@ExtendWith(fremd.Halter.class)` und geben die Zahl der Felder der gemerkten Klasse aus. Geändert wird ein Feld von
`GegBib`; das Ergebnis beider Testklassen hängt daran.

| Fall | Erwartet | Sonde davor | Prüfstand |
|---|---|---|---|
| Konstruktor, Eins vor Zwei | Eins, Zwei und jede weitere | wie erwartet | nur Eins |
| Konstruktor, Zwei vor Eins | Eins, Zwei und jede weitere | wie erwartet | nur Zwei |
| `beforeAll`, in der laufenden Testklasse | Eins, Zwei und jede weitere | wie erwartet | nur Eins |
| dieselbe Erweiterung mit `Class.forName` | Eins, Zwei und jede weitere | wie erwartet | wie erwartet |

Die Testklasse, für die nicht neu geladen wird, wäre „übernommen“, obwohl sich ihr Ergebnis ändert.

## Negativbefunde

„Nachgestellt“ heißt: eigener Lauf. „Probe“: Fall des Slice, am Prüfstand selbst gefahren und gegen den Code gelesen.

| Bereich | Ergebnis |
|---|---|
| Laden und Initialisieren beim Erkennen aller Testklassen | ohne Befund (Probe: `vorab`) |
| Statische Initialisierung und Konstruktor einer Erweiterung in der Vorbereitung | zählen für alle, beide Reihenfolgen (Probe: `Statik`, `Gebaut`) |
| Klasse schon für eine andere Testklasse geladen | über den Aufbau erfasst. Nachgestellt: Typargument, `throws`, Feld als Array im Parameter, Vorgabe einer Annotation, `@Nested` einer gemeinsamen Oberklasse, `@MethodSource` mit Klassennamen als Text |
| Filter, `@Nested` allein und in beiden Reihenfolgen | ohne Befund (Probe) |
| Erweiterung über `ServiceLoader` | zählt für alle, mit Grund (Probe) |
| Übersprungene Testklasse vor einer mit demselben Feldtyp | nachgestellt: beide betroffen |
| In der Vorbereitung gescheiterte Testklasse, ebenso | nachgestellt: beide betroffen. JUnit meldet ihren Beginn danach noch (gelesen) |
| Faden der vorigen Testklasse lädt zwischen den Testklassen | nachgestellt: zählt für alle |
| Arbeit nach der letzten Testklasse, Testklasse ohne Beginn | zählt für alle, mit Grund (Probe: `danach`, `A1 danach`; gelesen: `vorbereitungEndet`) |
| Zwischenspeicher in JUnit 6.1.3 | statische Felder durchgesehen: Schlüssel sind Klassen, Methoden oder Klassennamen, die auch die spätere Testklasse nennt |
| Grund in `einmalig.tsv` und Lesen in der Auswertung | allein `suche` zählt nicht, jeder andere Grund zählt; Format 3 weist alte Ablagen ab (gelesen) |
| Zusammenwirken mit den ungesehenen Schreibern aus slice-843 | ohne Befund (gelesen) |
| `N3-kind`, `N3-adresse` | Fälle belegen, was sie sagen (Probe grün; ihre Mutationen nicht gefahren) |

## Läufe

| Lauf | Ergebnis |
|---|---|
| `aufzeichnung-probe.sh` vollständig auf `ac73d54fb` | PASS, 16 min unter Last |
| Fälle A9 bis A12 und 13 eigene Läufe auf `ac73d54fb` | die drei Abweichungen aus F-1, dazu F-3 |
| dieselben mit Sonde, Beobachter und Auswertung vor `2076be1da` | F-1 tritt nicht auf; die Fälle des Slice sind rot |
| Mutation zu F-2, nur A9 bis A12 | grün, also nicht erkannt |

Nicht gefahren: die Mutationen des Plans, `aufzeichnung-e2e-probe.sh`, `make gates`, Integration, E2E. Dass keine fremde
JUnit-Erweiterung im Bestand ist, stützt sich auf Importe und Abhängigkeiten, nicht auf einen Lauf.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Eingang einer Testklasse fehlt · Tragende Stelle ohne Fall · Zuordnung breiter als
nötig · Kennung doppelt vergeben

## Verdikt

**Merge-blockierend:** ja, wegen F-1. Die Änderung nimmt einen Eingang weg, den die Sonde vorher hatte, und
widerspricht der eigenen Zusage. F-1 und F-2 gehören in diesen Slice. Heute ist kein Ergebnis falsch, laufende
Messungen sind deshalb nicht entwertet.

**Übergabe:** an den Implementer; eine Nachschau auf F-1 und F-2 genügt. Die DoD prüft der Verifier.
