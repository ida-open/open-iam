# Übergabe zu F-9 von slice-648

Ergänzung zu /tmp/648-handoff.md, /tmp/648-handoff-review.md, /tmp/648-handoff-second.md,
/tmp/648-handoff-third.md und /tmp/648-nachschau3.md. Basis auf main ist fd878a861.
Code, Tests, Plan und Sensoren liegen auf f486b48a37ba0636e97846c0ba5fee828f53df8a,
an 316 übergeben. Weder Prozessschnittstellen noch Engine oder Komposition sind geändert.

## Behauptung des Implementers

F-9, Z17. Die Kantenwahl nach SPEC-401 Nr. 4 a) (5) und SPEC-462 Nr. 3 findet jetzt
an einer Stelle statt. OpenRoutes reicht je erreichter Verzweigung die Ziele der Definition an
OpenRevocations. Die Bedingungen im Entscheidungsdiagramm aus Z16 b) bestimmen sowohl
die möglichen nächsten Befehle als auch die Auswahl der Entzüge. Die Vorauswahl anhand
eines globalen Regelresultats entfällt.

- possible bezeichnet die Belegungen, die den jeweiligen Schritt erreichen. eligible ist die
  Teilmenge, auf der noch ein Entzug im Zweifel möglich ist. Meldung und Schreibung lassen
  in dieser Teilmenge allein den bestätigten Anfang passieren. Beide Mengen werden je
  Zielkante geschnitten und am Zusammenlauf vereinigt. Nur ein mögliches Ende kann einen
  fehlenden Schritt kennzeichnen.
- Bei einer Verzweigung ist die Bedingung für then der Schnitt aus den aktuellen Ankünften
  und den Belegungen mit zutreffender Bezugsregel. Der Rest führt zu otherwise, auch beim
  übersprungenen Regelschritt. Die erste Wahl bindet eine offene Regel
  weiterhin für spätere Verzweigungen auf demselben Weg.
- Sichtbar sind nur Resultate, deren Auswertung auf wenigstens einem der dort ankommenden
  Wege liegt. Für ein Feld bleibt das Ergebnis offen, wenn die Regel eine offene Position
  liest oder auf einem Teil der Wege fehlt. Eine getrennte Auswertung sperrt das Feld nicht.
  Für die Aufzeichnung in originalState sind die Wege zum fälligen Befehl maßgeblich.
- Der topologische Durchgang besucht jeden erreichbaren Schritt einmal. Die Anzahl der
  Bedingungen im reduzierten Diagramm hängt von ihren Abhängigkeiten ab, siehe die
  Abgrenzung in /tmp/648-handoff-third.md. Es gibt keine zusätzliche Schranke für Prozesse.

## Gegenfälle

Vor der Änderung auf e25961d6e in der getrennten Arbeitskopie lief make test mit enger
Fallauswahl, eigener .cache-gradle, MemoryMax 3 GiB, CPUQuota 300 % und 3900 s Frist.
Die Probe schreibt keine Stempel in den Arbeitsbaum für die Übergabe.

- /tmp/648-fourthred.log und /tmp/648-fourthred.xml zeigen den Verlauf aus F-9 mit
  FAILED statt STEPPED. Bei umgekehrter Zielrichtung meldete die Suche entzug und
  behalten als erreichbar, obwohl beide Ausführungen nur behalten erreichten.
- /tmp/648-fourthred2.log und /tmp/648-fourthred2.xml prüfen zuerst die andere Richtung.
  Die materialisierte Ausgabe von possibleRevocations blieb leer. Erwartet war der
  Weg frage → entzug. Beide fokussierten Läufe meldeten jeweils die zwei neuen Fälle rot.
- /tmp/648-fourthgreen.log und /tmp/648-fourthgreen.xml zeigen 35 grüne Testfälle.
  Die korrigierte Fassung prüft die einzige Folgeinstanz und den ausgeführten Entzug
  samt REVOKED_IN_DOUBT, Rechtezähler und Weg ohne fremdes Resultat. Im Vergleich
  mit der direkten Ausführung werden 32 Varianten erfasst. Der Aufbau variiert den
  Zusammenlauf, die erste Verzweigung, die Bezugsregel, den Wert der zusätzlichen
  Regel und die Richtung zum Entzug. Die erwarteten Wege entstehen durch getrennte
  direkte Ausführung mit beiden Antworten der offenen Regel. Geprüft sind die Menge
  der möglichen Befehle, der erste Entzugsweg und die Sichtbarkeit des zusätzlichen
  Ergebnisses am fälligen Befehl. Die lokale Probe d1ab961fb hat dieselbe Logik und
  unterscheidet sich im Produktionscode allein in einer Kommentarzeile.

## Zusatzbefund aus dem Vergleich mit direkter Ausführung

Z3 ergänzt die Reihenfolge bei gleichen Zielen. Nach SPEC-401 Nr. 4 a) (5) gilt die
Reihenfolge then vor otherwise auch dann, wenn beide zunächst denselben Schritt erreichen.
Relevant wird das bei erneuter Abfrage der ersten Regel nach einer anderen Verzweigung.
In OpenRevocations bestimmt die erste Wahl auch bei gleichen Zielen die bindende Antwort.
Beide Fortsetzungen gelangen weiterhin zusammen über eine Kante zum Folgeschritt.
Diese Klarstellung löst die Formulierung „erste unterscheidende Wahl“ der dritten
Übergabe ab.

- Im getrennten Lauf 08d631e04 auf f486b48a3 waren die neun gezielten Gegenfälle rot,
  die 35 regulären Kontrollfälle grün. Zusätzlich wich bei Graph Nr. 66 die Reihenfolge
  der Wege zum selben Entzug von der direkten Ausführung ab. Belege in
  /tmp/648-fourthmutation.log, /tmp/648-fourth-mutations und /tmp/648-fourth-mutation.patch.
- /tmp/648-fourthred3.log und /tmp/648-fourthred3.xml auf f486b48a3 belegen zusätzlich
  die Abweichung bei zwei verschiedenen Zielen. Der Prozess bereitete die Beendigung der
  Zuweisung anstelle der vorrangigen Auflösung der Relation vor. Daraufhin wurde der eigene
  Gate-Lauf in /tmp/648-fourthgates.log um 12:03:49 MEZ kontrolliert beendet.
- Korrektur 5a4f6e963f2d6543932dec354728fbdf976f4791 auf slice-648 mit zwei neuen
  Z3-Fällen, Plan und Sensoren. Die Reihenfolge beider Ziele wird gegen die vollständige
  direkte Ausführung mit beiden Antworten beider Regeln geprüft. Am tatsächlichen Prozess
  wird die erste Antwort festgehalten und die Relation einmal gelöst. 316 hat diesen
  Stand erhalten.
- /tmp/648-fourthgreen2.log und /tmp/648-fourthgreen2.xml zeigen 38 grüne Fälle,
  darunter die 37 regulären samt beider neuer Z3-Fälle und der zusätzliche Vergleich mit
  2048 deterministisch erzeugten azyklischen Prozessgraphen. Der getrennte Aufbau 89415b465
  variiert Sprünge, Bezugsregeln, offene und feste Antworten. Die Referenz läuft getrennt
  alle möglichen Antworten in der Reihenfolge then vor otherwise durch. Geprüft sind die
  Reihenfolge und der erste Weg je Entzug, alle möglichen nächsten Befehle und die
  sichtbaren Ergebnisse zum fälligen Befehl. Aufbau in /tmp/648-fourth-graphs.patch.
- Die erneute Gegenprobe 4572738e5 auf 5a4f6e963 liefert 12 rote Gegenfälle bei allen
  38 grünen Kontrollen. Belege in /tmp/648-fourth-final.patch, /tmp/648-fourthfinalmut.log
  und /tmp/648-fourthfinal-mutations/. Je Fall ist eine Änderung aktiv. F9foreign nimmt ein
  positives Ergebnis eines getrennten Zweigs, F9extra wertet ein fehlendes Ergebnis als
  Treffer. Beide verfehlen den geschuldeten Entzug. F9record übernimmt ein fremdes
  Resultat am fälligen Befehl, F9repeat vergibt eine neue Antwort für dieselbe Regel,
  F9effect lässt die Prüfung der vorherigen Wirkung aus, F9merge behält nur die letzte
  ankommende Teilmenge. Z3equal bindet die erste Antwort erst bei einem späteren Sprung
  zu verschiedenen Zielen. Die Gegenprobe kehrt die Reihenfolge der beiden Entzüge um,
  bereitet den falschen Befehl vor und trifft bei Graph 66 wieder den falschen ersten Weg.

## JVM-Form und Prüfläufe

Auf 5a4f6e963 liefen make -k test contract-test integration-test spec-abdeckung stempel-check gates
am 30.12.2026 von 12:05:09 bis 12:10:43 MEZ mit einem Befund in process-proof-check.
Belege in /tmp/648-fourthfinal.log. Alle 37 ProcessRevocationTest-Fälle liefen auf JDK 21 und
JDK 25 mit PASS. Die 637 Vertragsfälle bestanden, bei open-iam-testing über den Stempel.
Die fünf Integrationseinheiten hatten je einen gültigen Stempel. Die Matrix enthält die vier
neuen Testfälle. Der Lauf hatte 300 % CPU und MemoryMax 4 GiB mit 3900 s Frist. Die Buchung
umfasste 200 % und 1,5 GiB zusätzlich für Dienste. Beim Start waren 18.629.390.336 Byte
verfügbar, Wartezeit 0,03 s. Spitze 2.835.050.496 Byte, Dauer 333,5 s,
CPU-Zeit 787,6 s und Drosselung 317,5 s.

Auf beiden JDKs meldete process-proof-check dieselbe Abweichung im vollständigen Körper
OriginalStateRecording.inputs. Der Vergleich mit dem vorherigen Stand in
/tmp/648-fourth-body-21.diff und /tmp/648-fourth-body-25.diff zeigt den Rückgabetyp Map
des internen Zugriffs auf die Ergebnisse am fälligen Befehl und den zugehörigen
invokeinterface-Aufruf von Map.get. Die folgenden Instruktionen verschieben sich um zwei
Bytes. Der Aufruf von getMatched und die Bildung von OriginalInput.Result bleiben erhalten.
69cbeb39fb57e7b095ccb4d42b8d9078b74f86e7 setzt die geprüfte JVM-MEMBER-Zeile auf den
übereinstimmenden Körper und aktualisiert Sensor, Index und Plan. Die Auswahllisten und
Prüfregeln bleiben unverändert. 316 hat diesen Stand erhalten.

Auf 69cbeb39f meldeten beide JDKs je 3968 Quellen- und JVM-Formen ohne Befund.
Der Lauf in /tmp/648-fourthverified.log hatte eine Beanstandung in docs-check-host.
Der ergänzte Indexeintrag war 220 Zeichen lang, zulässig sind 200 Zeichen.
4d72e8cd4 kürzt allein diesen Eintrag auf 197 Zeichen.

## Stand zur Nachschau

**4c0f53776f607f507f9007bdc6fcc6969aea29ee** auf slice-648. Der letzte Commit enthält
ausschließlich die generierte Matrix und die im Arbeitsbaum geschriebenen Stempel der
grünen Einheiten. 316 hat diesen Stand erhalten.

Auf 4d72e8cd4e19433deeba3ea6c08ec965c47fc466 lief
make -k docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates
von 12:15:05 bis 12:18:10 MEZ mit Exit 0, siehe /tmp/648-fourthindex.log.

- docs-check-host ohne Befund. Alle 53 stempelbaren Einheiten über den Stempel.
  Alle 637 Vertragsfälle und fünf Integrationseinheiten über ihre Stempel bestätigt.
  Alle Stempel sind gültig. Die Matrix enthält 4871 Fälle mit Kennung, 576 Festlegungen
  ohne Nachweis und 0 Befunde.
- Je JDK 3968 Quell- und JVM-Formen ohne Befund. Alle 23 Module erreichen die Untergrenze.
  blf-process deckt 96,1 % der Zeilen und 83,3 % der Zweige ab. Die Umzugsbilanz gegen
  fd878a861 meldet keine Befunde.
- Scope mit 300 % CPU, MemoryMax 4 GiB und 3900 s Frist. Buchung zusätzlich 200 % und
  1,5 GiB für Dienste. Beim Start waren 18.093.637.632 Byte verfügbar, Wartezeit 0,02 s.
  Spitze 1.636.052.992 Byte, Dauer 184,9 s, CPU-Zeit 366,1 s und Drosselung 47,2 s.
  Parallele Belegung mit Arbeitsbäumen und Scopes steht am Anfang des Protokolls.

git status --short und git diff --check gegen fd878a861 sind leer. Auf main steht inzwischen
f83995433, gegenüber der Basis nur Dokumente zu slice-304. Keine Änderung auf main und kein
Push durch den Implementer. Die unabhängige Nachschau und E2E-Abschlussläufe verbleiben bei
der Koordination und den nachfolgenden Rollen.

## Ergänzung zum Doku-Merge vor Verifikation

2541c895b544600a82d2479494f289adf0e389fc enthält den Stand f83995433 von main. Der Vergleich
mit 4c0f53776 und basis_versuch aus tools/repo/doku-weg.sh bestätigen ausschließlich diese
Änderungen an Markdown unter docs, keine Modusänderung und keine Änderung am Code.

- docs/plan/planning/in-progress/roadmap.md
- docs/plan/planning/in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md
- docs/reviews/2026-12-30-slice-304-plan-review-uebergabe.md

Die Vorbereitung für den anschließenden Abschluss liegt außerhalb des Arbeitsbaums in
/tmp/648-closure.sh und /tmp/648-close.py. Der Aufruf für den Merge-Stand ist

    bash /tmp/648-closure.sh 2541c895b544600a82d2479494f289adf0e389fc

Der Aufruf prüft Commit, Zweig und sauberen Arbeitsbaum erneut und startet make e2e-embedded,
bei Erfolg anschließend make keycloak-e2e-embedded. Für jeden Lauf wendet der Beobachter die
Start- und Abbauprüfung aus docs/plan/adr/belege/0239/paar.py und budget.py an. Der Beobachter
selbst ist auf 384 MiB und 100 % CPU sowie 7500 s begrenzt, mit python3 -IB. Je Testlauf
gelten ein eigener Scope von 3 GiB ohne Swap und 300 % CPU mit 3600 s Frist. Die RAM-Buchung
einschließlich Dienste beträgt 6 GiB für Embedded und 6,5 GiB für Keycloak, jeweils nach
Abzug der gemeinsamen 2 GiB Reserve. Der Keycloak-Lauf nimmt zusätzlich keycloak.lock.
Die Laufbelege werden getrennt unter /tmp/648-closure.<Kennung> und build/e2e/embedded
geführt. Der Start verbleibt bei der Closure. Die Vorbereitung belegt keinen RAM-Platz.

Auf dem Merge 2541c895b544600a82d2479494f289adf0e389fc lief gemäß Implementer-Schritt 18
make -k docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates
von 12:19:11 bis 12:23:04 MEZ mit Exit 0. Beleg in /tmp/648-fourthmerge.log.
Kein Befund in docs-check-host, je JDK alle 3968 Formen bestätigt. 637 Vertragsfälle und
fünf Integrationseinheiten über ihre Stempel bestätigt. Alle Stempel sind gültig. Die Matrix
blieb bei 4871 Fällen mit Kennung, 576 Festlegungen ohne Nachweis und 0 Befunden. Alle
23 Module erreichen die Untergrenze, blf-process deckt 96,1 % der Zeilen und 83,3 % der
Zweige ab. Die Umzugsbilanz gegen f83995433 meldet keine Befunde. Scope und Reservierung
wie beim vorherigen grünen Gate-Lauf. Beim Start waren 16.190.959.616 Byte verfügbar.
Wartezeit 0,06 s, Spitze 1.831.596.032 Byte, Dauer 232,9 s, CPU-Zeit 459,4 s und
Drosselung 60,8 s. git status --short und git diff --check gegen f83995433 sind leer.
