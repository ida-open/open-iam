# Verifikation von slice-641

**Stand** `eac172d8b` auf `slice-641`. Nach `9c0f40b6a` folgen Sensorbeschreibung, Plantexte,
Stempel und Matrix. Geprüft gegen §1–3, SPEC-401 Nr. 4 a) (5), c), d), e), f) und g), SPEC-123,
SPEC-124, SPEC-386 Nr. 6 sowie die in §3 zugeordneten Anforderungen und Entscheidungen.

## Plan und Lieferpunkte

Die Auswahl unterscheidet den unlesbaren Wert auf der Ereignisgrundlage O von einer fehlenden Herkunft.
Die Suche prüft die möglichen nächsten Befehle auf O und den Befehl des gesperrten Stands N.
Die Entscheidung verwendet den Zuwachs gegenüber den Urhebern des Auslösers.
In jedem der 25 Protokolle der Unit-Mutationen steht ein fehlgeschlagener Fall.

| Zelle | Bestätigtes Verhalten und Gegenprobe |
|---|---|
| O1 und O5 | Ein gelöschtes Pfadziel, ein Auswertungsfehler und das Lesen einer offenen Kopie ergeben offen. |
| O8 | Beide Entzugsarten wirken auf N trotz offener Position. |
| O9 | Auch die ungenommene Alternative, der Warteschritt und das Ereignis zählen für die Betroffenheit. |
| O10 | Gesperrtes N allein bewirkt kein Kind. Eine offene Identität bei Zuwachs führt zum Kind. |
| O11 | Bei Betroffenheit scheitert die Instanz mit `PROVENANCE_MISSING`. Das Kind benötigt einen belegten Auslöser. |
| O12 | Auch ohne Wirkung der Kopie zählt U bei der Wahl. Am Literal steht allein V. |
| O13 | Ohne fremde Änderung sind O und N gleich und alle gelesenen Positionen bestimmt. |
| O16 | Bei offenem Ziel, abweichendem Wert oder einseitig ausgeführter Regel bleibt die Position offen. |
| O17 | Unbelegte oder unpassende Versionen sperren auch den Entzug. Die Rolle bleibt und es entsteht kein Kind. |
| O18 | Der Zusammenlauf verarbeitet jeden erreichten Schritt einmal. Ein unerreichbares Ergebnis fehlt. |

O11 a) bis d) decken die fehlende Ursache, die abgewiesene Vorbereitung und das vorhandene Kind ab.
Die Probe zur Sperrfolge erkennt die vertauschte Reihenfolge. Die Korrelationen werden vor der Instanz gesperrt.
Die Kindkennung ist im Audit des Fehlerabschlusses gebunden. Der Auditfehler verhindert die Anlage.
Die Prüfungen trennen den abgewiesenen Entzug mit und ohne Betroffenheit.

F-1 im Erstbericht betraf die direkte Endkante eines offenen Zweigs.
Die Suche führt das Ende unter den Zielen und erkennt damit das Überspringen der Schreibung.
Die direkte Gegenprobe wird rot. Bei einem bereits gleichen Wert auf O bleibt der Eintrag bestimmbar.
Die Nachschau bestätigt die Korrektur. O16 d) und O18 c) verwenden die im Plan genannte Testauswertung.
Die Übernahme von Angaben aus einer Kopie beeinflusst die Wahl und lässt die eigene Urheberschaft getrennt.

Die drei Lieferpunkte stimmen mit der Satztabelle und den Grenzen des Vorgängers slice-617 überein.
Die Ausnahmen zu Activities, berechneten Attributen, pseudonymisierten Werten und Entzug im Zweifel
liegen bei den Folge-Slices 297, 780, 643, 787 und 648. Die Betriebsdokumentation erklärt die
Folgeinstanz und den Ausgang bei offener Position. Sensorindex und Fallbeschreibungen führen die neuen Fälle.

## Laufnachweise

Das Implementer-Protokoll belegt fünf bestandene Integrationseinheiten und 601 bestandene Vertragsfälle.
Der abschließende Lauf von `make -j1 -k test spec-abdeckung gates` hatte Exit 0.
Die Referenzanwendung bestand auf beiden JDKs. Der Prozessnachweis meldet je Lauf 3953 Formen ohne Befund.
Die Matrix zählt 4371 gekennzeichnete Fälle und null Befunde. Die neuen Fälle tragen technische Kennungen.

Die isolierten E2E-Gegenproben zu O1, O8, O9 und O11 a) treffen den Löschfall auf `c0a4bd44b`.
Auf `9c0f40b6a` bestätigt der positive Lauf die sechs Fälle.
Bei O12 unterscheidet die Objektversion eine wirksame Kopie vom zuvor geschriebenen gleichen Wert.
Die Mutation der Urheberschaft trifft in Zeile 72 die erwartete Menge mit V als einziger Identität.
Die zweite Gegenprobe trifft in Zeile 74 den Zustand beider Instanzen vor der Verarbeitung des Kindes.
Die leere Rollenzuordnung belegt die Wirkung des Entzugs.

## Eigene Prüfungen an der Closure

Die Änderung unter `referenzanwendung/` löst nach SPEC-542 Anm. 10 Nr. 7 beide Targets aus.
Ich habe auf `eac172d8b` zuerst `make e2e-embedded` und danach `make keycloak-e2e-embedded` ausgeführt.
Beide endeten mit Exit 0. Die drei Nachweise unter `build/e2e/embedded/` nennen jeweils `eac172d8b`,
einen sauberen Stand und Exit 0. Das JUnit-XML der Ereignisgrundlage nennt sechs ausgeführte Fälle
ohne Überspringen und ohne Fehler. `make stempel-check` meldete gültige Stempel und Exit 0.

`make e2e-report` lieferte Exit 2 (Berichtsskript Exit 1).
Bei 63 Anforderungen fehlen 49 Szenarionachweise. Die Auswertung nennt zwei Fälle der Auftragssperrfolge
als unausgeführt und 324 Fälle ohne Szenario. Darunter sind alle sechs Fälle der Ereignisgrundlage mit
technischer Kennung. Die Zuordnung zu den Anforderungen bleibt damit in der ergänzenden Matrix offen.
Beide E2E-Targets erfüllen §2. Der Arbeitsbaum war nach der Auswertung sauber.

## Übergabe

Alle drei Lieferpunkte sind belegt. Aus der Verifikation bleibt kein Lieferbefund offen.
Zur Closure gehören die Übernahme der Berichte, die Notiz mit Laufbelegen und Lerneintrag,
der Registerabgleich und die Risikoausgänge. Die drei Paarungen prüft die Wellen-Closure.
