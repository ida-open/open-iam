# Übergabe zu F-4 und F-7 der Nachschau von slice-648

Ergänzung zu /tmp/648-handoff.md, /tmp/648-handoff-review.md und /tmp/648-nachschau.md.
Ausgang der Nachschau war 46028214d. Der Merge 00d00b6c8 enthält 7075c365e von main.
Der Code, Plan, Sensordokumentation und abgeleitete Portstand der Korrektur stehen in
f68cb2e27b9934b0643fbe9d5f5c65b331cd6b6d. Diesen Stand hat 316 erhalten.

## Behauptung des Implementers

F-4, Z8. Die an der offenen Bedingung tatsächlich gelesenen Stände einschließlich der fachlichen
Objektgrundlage, der direkten Eingänge und der Eingänge über eine Relation tragen ihre neuesten
Urheber aus dem gemeinsamen Lesestand bei. Die Urheber der auf O festgehaltenen Einträge, der
Instanz und von N bleiben erhalten. Im Fall der allein auf O gelesenen zweiten Regel reicht der
auf O gelesene Urheber ohne Eintrag für die Abweisung des Entzugs wegen eigenen Vorteils aus.
Der Test prüft die eine Auswertung der zweiten Regel auf O, den Urheber im Kontext der einzigen
Vorbereitung, FAILED, das Audit mit OWN_ADVANTAGE_REJECTED und das Ausbleiben einer Wirkung.

Der interne Abbruch OpenRead bleibt in blf-process. Die einzige Ergänzung am abgeleiteten
Signaturstand ist OpenConditionReads.record(StepReadCauses). Der Empfänger führt keine Werte und
ändert keine bestehende Aufrufform. Die Engine beendet bei einer offenen Regel die Lesung der
übrigen Eingänge im selben Aufruf. Sie liefert keine Entscheidung für diese Bedingung.
ProcessStepEvaluation stellt die Urheber über den bereits vorhandenen Stand der Kandidaten zusammen,
einschließlich der Kantenmengen und Zielpositionen. Die zugehörige Form prüft der Kern mit ReadBinding.
Ein Ausfall des Empfängers führt zu CAUSES_MISSING. Der neue Fall in ProcessStepReadCausesTest
prüft die echte Engine mit der zweiten Eingabe vor und hinter der offenen Position, jeweils direkt
mit Nachtrag ohne neue Objektversion und über eine Relation mit Urhebern an Kante und Ziel.

F-7, Z16 b). OpenRoutes besucht und bewertet die Schritte einmal. OpenRevocations übernimmt die
Kantenmenge jedes weiterführenden Schritts einmal. Die Suche nach dem nächsten Entzug hält die
unverarbeiteten Alternativen des aktuellen Wegs mit gemeinsamem Anfang auf einem Stapel.
Die Rückwärtssuche lässt nur Schritte zu noch ungeprüften Entzugszielen stehen. Nach einem
wirkungslosen Ziel sucht die Auswahl weiter. Erst am Befehl entsteht der vollständige Pfad.
Jedes Ziel kommt einmal zur Vorbereitung. Die Hilfsstruktur hält keine Menge vollständiger Wege
und beschränkt die Länge zulässiger Prozesse nicht. Je nach Verzweigung können beim Auswählen
Schritte auf mehreren Wegalternativen vorkommen. Eine erneute fachliche Auswertung findet dabei
nicht statt. Die Kantenübernahme und die fachlichen Auswertungen haben getrennte Testorakel.

## Gegenfälle und fokussierte Sensoren

- /tmp/648-secondred.log und /tmp/648-secondred.xml auf 46028214d mit den zwei neuen Kernfällen,
  vor der Änderung. Z8 ergab STEPPED statt FAILED. In Z16 b) führten schon sechs Verzweigungen
  und erneute Bezüge erst hinter dem nächsten Befehl zu 252 Übernahmen von 24 Kantenmengen.
  Die Probe verwendet ausschließlich diese kleine feste Eingabe.
- /tmp/648-secondengine.log und /tmp/648-secondengine.xml auf demselben Stand mit dem neutralen
  Empfänger und dem neuen Enginefall vor der Umsetzung. Der Empfänger blieb leer.
- /tmp/648-secondfocus.log, /tmp/648-secondgreen-engine.xml und /tmp/648-secondgreen-process.xml
  mit der Umsetzung, 17 von 17 Fällen in ProcessStepReadCausesTest sowie 30 von 30 Fällen in
  ProcessRevocationTest bestanden. Die getrennte Kopie mit lokaler Auswahl für make test steht
  auf fbf412f23. Sie ist kein Vorgänger von slice-648. Der Signaturstand entstand im Arbeitsbaum
  von slice-648 mit make port-signaturen-schreiben, /tmp/648-secondports.log.
- /tmp/648-secondsolid.log auf f68cb2e27 in separater Kopie mit make -k solid-check docs-check-host
  process-proof-check, Exit 0. Die 3968 Quell- und JVM-Formen passen auf beiden JDKs. Die
  Prüfgrenzen und die Liste der Sollformen sind gegenüber 46028214d unverändert.

## Mutationsbelege

Die Einzelproben auf f68cb2e27 liefen unter make test im getrennten Arbeitsbaum mit lokaler
Auswahl und je Test einer aktiven Umschaltung. Die unmutierten Klassen liefen im selben Aufruf.
Die Probe 93f57641f mit /tmp/648-second-mutation.patch und /tmp/648-secondmutation.log belegt
vier getrennte Klassen in /tmp/648-second-mutations/. Alle 47 Kontrollen sind grün und alle neun
Gegenfälle rot.

- F-1 bis F-3. Das Verwerfen des zweiten Wegs zum selben Schritt lässt beide begonnenen
  Entzüge nach Schreibung und Meldung scheitern. Die Zulassung von then ohne Ergebnis führt
  zum falschen Wechselbranch. Die Aufhebung der Bindung derselben Regel ermöglicht den
  widersprüchlichen Weg. Diese vier roten Fälle prüfen die neue Form der Suche.
- F-4. Ohne Übernahme der Träger in den Beitrag des offenen Resultats lässt der Prozess die
  Abweisung aus. Unterbleibt die Meldung in der Engine, fehlt die Urheberausgabe. Unterbricht
  die Engine nach der ersten offenen Position, fehlen label und nachtrag.
- F-7. Die Übernahme je Vorgänger statt je Schritt ergibt 29 statt 24 Übernahmen. Die erneute
  fachliche Auswertung der Regeln auf der linken Seite ergibt unabhängig davon 43 statt
  33 Auswertungen auf O.

Die Probe 873764aae mit /tmp/648-second-path-mutation.patch und /tmp/648-secondpath.log wiederholt
die beiden Enginevarianten und lässt zusätzlich die Kanten und die Ziele getrennt aus. Die vier
roten Fälle und 17 grünen Kontrollfälle liegen in /tmp/648-second-path-mutations/. Bei fehlender
Kantenmenge fehlt member, bei fehlendem Ziel fehlen dept-id und dept-name. Kein Mutationsaufbau
ist Teil von slice-648. Keiner der getrennten Läufe überträgt Stempel.

## Geprüfter Stand und Übergabe

**4548f0d75f5188c1267ae3345b9e60b6fffb7e3a** auf slice-648. Über dem gemeinsam geprüften Code
f68cb2e27 enthält der Commit ausschließlich die erzeugte Matrix und die vom Lauf bestätigten
Stempel. Der Arbeitsbaum ist sauber. git diff --check gegen 7075c365e ist leer. Kein Push,
keine Änderung auf main. 316 hat den Stand erhalten.

Der vollständige Lauf auf f68cb2e27 unter make -k test contract-test integration-test spec-abdeckung
stempel-check gates am 30.12.2026 von 11:05:53 bis 11:25:18 MEZ endete mit Exit 0.
Protokoll /tmp/648-secondgates.log. Die Schritte liefen im eigenen Arbeitsbaum mit getrenntem
Gradle-Verzeichnis in einem Scope mit 300 % CPU, MemoryMax 4 GiB und 3900 s Frist. Die Buchung
umfasste zusätzlich 200 % und 1,5 GiB für die nacheinander laufenden Dienste. Die im selben
Zeitraum aktiven Prüfungen, Arbeitsbäume und Scopes stehen am Anfang des Protokolls. Beim Start
waren 21.004.775.424 Byte verfügbar, Wartezeit 0,04 s. Gemessene Spitze 3.696.496.640 Byte,
Dauer 1164,9 s, CPU-Zeit 1799,0 s und Drosselung 832,8 s.

- Auf beiden JDKs je 30 Prozessfälle in ProcessRevocationTest und 17 in ProcessStepReadCausesTest
  bestanden. Die 637 Vertragsfälle beider Testkits sind grün. Fünf Integrationseinheiten bestanden.
  Beide DDL-Stempel galten. Archiv, Persistenz mit PostgreSQL und Keycloak liefen neu.
- Alle Stempel sind gültig. Die Matrix enthält 4864 Fälle mit Kennung, 576 Festlegungen ohne
  Nachweis und 0 Befunde. Die neuen Fälle stehen unter SPEC-401, der Enginefall zusätzlich unter
  SPEC-402 und SPEC-457. Z1 steht unter
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) sowie SPEC-123 und SPEC-401.
- Beide JDKs melden je 3968 geprüfte Quell- und JVM-Formen ohne Befund. Alle 23 Module erreichen
  die Untergrenze. blf-engine erreicht 97,2 % Zeilen und 86,9 % Zweige, blf-process 96,0 % Zeilen
  und 83,1 % Zweige. Die Umzugsbilanz gegen 7075c365e nennt keine Befunde.

Die vollständigen E2E-Abschlussläufe und die unabhängigen Urteile verbleiben bei der Koordination
und den nachfolgenden Rollen. Die Korrektur berührt weder Start noch Verdrahtung der Komposition.
