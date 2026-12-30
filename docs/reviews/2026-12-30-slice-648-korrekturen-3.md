# Übergabe zu F-7 und F-8 von slice-648

Ergänzung zu /tmp/648-handoff.md, /tmp/648-handoff-review.md, /tmp/648-handoff-second.md und
/tmp/648-nachschau2.md. Der Merge 1b7e3655f enthält den Hauptzweig fd878a861. Die Änderung an
Code, Tests, Plan und Sensoren steckt in 8983c01eac9d755098057261c56ec2242a5f031f.
Dieser Stand ist bereits an 316 übergeben.

## Behauptung des Implementers

F-7, Z16 b). OpenRoutes besucht und bewertet jeden erreichten Schritt einmal. Im selben
topologischen Durchgang übernimmt OpenRevocations die Kanten und vereinigt am Zusammenlauf
die Bedingungen der eingehenden Wege. Die Auswahl durchsucht den Prozessgraphen danach
kein zweites Mal. Damit entfällt der Stapel der früheren Tiefensuche aus 4548f0d75.

Die Bedingungen sind Mengen von Entscheidungen der offenen Verzweigungen. RouteConditions
verwaltet sie als reduziertes geordnetes binäres Entscheidungsdiagramm. Jeder offene Branch
erhält bei noch freier Wahl seine Variable in der Reihenfolge des topologischen Durchgangs.
Gleiche Unterdiagramme werden gemeinsam verwendet. Eine Variable mit zwei gleichen
Fortsetzungen entfällt. Komplement, Schnitt und Vereinigung wirken auf diesen Bedingungen.
Die Schnittbildung merkt sich bereits berechnete Paare und verwendet einen expliziten
Stapel für die offenen Teilrechnungen. Die Variablenreihenfolge wahrt auf jedem Weg die
Reihenfolge der dort erreichten Verzweigungen. Bei der Auswahl gilt für jede Variable
then vor otherwise, auch bei einer freien Wahl. Das ergibt je erreichbarem Entzug seine
erste mögliche Belegung und die Reihenfolge der Zielprüfung.

- Die Menge freier Antworten enthält nur Belegungen, die den Regelschritt erreichten und
  deren Ergebnis noch offen ist. Eine feste Auswertung steht in der Menge wahrer Antworten,
  wenn sie zutrifft. Übersprungene Auswertungen stehen in keiner der beiden Mengen.
  Die erste unterscheidende Verzweigung legt die Antwort für die sie erreichenden Belegungen
  fest. Weitere Verzweigungen auf diese Regel verwenden dieselbe Antwort.
- Neben den möglichen Ankünften steht je nächstem gelaufenem Schritt die Menge der noch
  genau passenden Anfänge. Eine bestätigte Schreibung oder Meldung lässt allein die
  Belegungen dieses Anfangs passieren. Am Zusammenlauf bleibt die passende Teilmenge
  getrennt von der Gesamtmenge möglicher Ankünfte erhalten.
- Die Zeilen für den Wegbeleg entstehen im topologischen Durchgang. Der Beleg eines
  angeforderten Kandidaten übernimmt die Zeilen, die unter seiner festen Belegung gelten.
  Ein Ziel ohne Belegung erhält keinen Beleg und keine Vorbereitung. Die Vorprüfung auf
  das erste Ziel und die Verarbeitung der Entzüge verwenden denselben Iterator.
- Die Zahl der Besuche des Prozessgraphen ist unabhängig von der Anzahl möglicher Wege.
  Die Größe eines Entscheidungsdiagramms hängt von den Abhängigkeiten zwischen den
  Verzweigungen ab. Die Prüfung leitet daraus keine allgemeine lineare Speichergrenze
  für beliebige boolesche Funktionen ab. Es gibt keine zusätzliche Grenze für Prozesse.

F-8. Die Klassenbeschreibung in ProcessStepReadCausesTest grenzt den Abbruch an der offenen
Position auf die Kandidatenauswertung ein. Die Testlogik des Trägerfalls bleibt unverändert.

## Gegenfälle

Die fokussierten Prüfungen unter make test im getrennten Arbeitsbaum mit eigener
.cache-gradle verwendeten MemoryMax 3 GiB, CPUQuota 300 % und 3900 s Frist.
Die Auswahl im Probenaufbau beschränkt den Lauf auf Prozessfälle. Keine Stempelübertragung.

- /tmp/648-thirdred.log und /tmp/648-thirdred.xml auf 4548f0d75 mit den drei ergänzten
  Fällen vor der Korrektur. Jeder Fall hat sechs Zusammenläufe, lässt die Graphsuche laufen
  und materialisiert die Ausgabe von possibleRevocations vollständig. Die Zugriffe auf den
  beobachteten Eintrag der Schrittliste werden allein während der Auswahl gezählt. Auf die
  Schreibung und die Meldung entfielen je 74 Zugriffe, auf die Regel vor der widersprüchlichen
  Bedingung 258. Die Zugriffszahl umfasst auch die Listensuche nach einem späteren Schritt.
- /tmp/648-thirdgreen.log und /tmp/648-thirdgreen.xml mit der Korrektur. Alle 33 Fälle in
  ProcessRevocationTest bestanden. Die neuen Fälle erlauben bei der Auswahl höchstens einen
  Zugriff auf den beobachteten Eintrag. Geprüft sind auch der ausgewählte letzte Weg nach
  Schreibung und Meldung sowie die leere Zielmenge bei Widerspruch. Der lokale Testaufbau
  liegt auf ca5bcd853.
- Die erneute Gegenprobe b86f31bc8 auf 8983c01ea ist über /tmp/648-third-mutation.patch
  nachvollziehbar. /tmp/648-thirdmutation.log, /tmp/648-third-mutations/ enthalten 14 rote
  Gegenfälle, 33 grüne Kontrollfälle sowie einen zusätzlichen grünen direkten Vergleich des
  Entscheidungsdiagramms mit einer Wahrheitstafel. Keine Probe überträgt Stempel.
- F7legacy schaltet für die drei neuen Fälle die vollständige frühere Auswahlsuche aus
  4548f0d75 an. Ihre Zugriffszahlen stimmen mit dem ersten roten Lauf überein. F7prefix
  entfernt die Bindung an den gelaufenen Anfang. Die Wahl führt fälschlich über die linken
  Schritte. F7binding erlaubt die widersprüchliche Verzweigung. F7edge verdoppelt die
  Übernahme der Kantenmengen von 24 auf 48. Z16 führt zu 43 statt 33 Auswertungen auf O.
- F1 verfehlt nach Schreibung und Meldung das erwartete Ziel und wechselt zu zusatz.
  F2 biegt ohne Regelresultat falsch ab. F3 erlaubt den nicht möglichen Entzug. Z3 trifft bei
  zwei Zielen jeweils die falsche erste Wahl. Die Gegenfälle haben je eine aktive Umschaltung.
- TruthTest prüft mit drei offenen Verzweigungen alle 256 Mengen der acht möglichen Belegungen.
  Für jede Menge werden Zugehörigkeit, Komplement und bei erreichbarem Ziel die erste Belegung
  verglichen. Alle 65.536 geordneten Paare werden auf Schnitt und Vereinigung geprüft.

## Geprüfter Stand und Übergabe

**e25961d6ea2ab57648d2a0e2cd1c0e9829c657b1** auf slice-648. Der letzte Commit enthält
ausschließlich die generierte Matrix und die im Lauf erzeugten Stempel. 316 hat den
Stand erhalten. git diff --check gegen fd878a861 ist leer, ebenso git status --short.
Keine Änderung auf main und kein Push.

Auf 8983c01ea lief make -k test contract-test integration-test spec-abdeckung stempel-check gates
am 30.12.2026 von 11:32:22 bis 11:48:15 MEZ mit Exit 0. Das Protokoll liegt in
/tmp/648-thirdgates.log. Die getrennte Probe mit make -k solid-check docs-check-host
process-proof-check auf demselben Stand lief mit Exit 0 in /tmp/648-thirdsolid.log.

- Je JDK 21 und 25 alle 33 Fälle in ProcessRevocationTest bestanden. Alle 637 Vertragsfälle
  beider Testkits und fünf Integrationseinheiten bestanden. Beide DDL-Stempel galten.
  Archiv und Persistenz mit PostgreSQL sowie Keycloak liefen neu. Alle Stempel sind gültig.
- Die Matrix enthält 4867 Fälle mit Kennung, 576 Festlegungen ohne Nachweis und 0 Befunde.
  Die drei Z16-b-Fälle stehen unter SPEC-401.
- Beide JDKs bestätigen je 3968 Quell- und JVM-Formen ohne Befund. Alle 23 Module erreichen
  die Untergrenze. blf-process deckt 96,1 % der Zeilen und 83,2 % der Zweige ab.
  Die Umzugsbilanz gegen fd878a861 meldet keine Befunde.
- Der vollständige Lauf hatte 300 % CPU, MemoryMax 4 GiB und 3900 s Frist. Die Buchung
  umfasste zusätzlich 200 % und 1,5 GiB für die nacheinander laufenden Dienste. Die
  Parallelbelegung samt Arbeitsbäumen steht am Anfang des Protokolls. Beim Start waren
  13.768.372.224 Byte verfügbar, Wartezeit 0,03 s. Spitze 3.091.742.720 Byte, Dauer 953,3 s,
  CPU-Zeit 1450,5 s und Drosselung 570,1 s.

Die vollständigen E2E-Abschlussläufe und unabhängigen Urteile verbleiben bei der Koordination
und den nachfolgenden Rollen. Kein Eingriff in Start oder Verdrahtung der Komposition.
