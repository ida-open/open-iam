# Übergabe des Implementers zu slice-789

Anspruch 9e1945c8b, isolierter Zweig slice-789. Die Lieferpunkte bleiben zur unabhängigen Bestätigung offen.
Keine Änderung an Start, Verdrahtung, Schutzschwellen oder Bestandsdaten. Die geänderten Konstruktoren betreffen die
Portsignaturen vor dem ersten Release. Die Anleitung für Betreiber und das Testkit sind mitgezogen.

## Lieferpunkte

1. Prüfung. Die Vorschau sammelt die Auswertung vor dem Eintritt in den Evaluator in einer Map je Typ und Attribut
   über alle Bilder. Der erste Erfolg behält die Regelkennung, auch bei fehlendem Wert. Ein reiner Ausgangswert eines
   Vermerks erreicht diese Stelle nicht. Der Wächter zählt das angewandte Modell, übernimmt die Auswertungen der
   Vorschau und erhält beide auch bei Abweisung und Abbruch. Ein Zeitablauf liefert TimedOut und POLICY_UNAVAILABLE.
2. Ereignis. Beide Objektbefehlswege verbinden die Antworten mit den übrigen Auswertungen und sortieren sie.
   Das Beenden einer Zuweisung ergänzt den Prozesskontext. Die Neuberechnung zählt den Modellstand über die
   Prüfungen eines Auftrags einmal. Bei unverändertem Vermerk und Abweisung nach bloßem Öffnen stehen allein die Regeln.
   Ein fremder Code einer Wächterantwort ergibt POLICY_UNAVAILABLE. Die Neuberechnung bricht dann die Transaktion ab.

## Fälle

- V1. ObjectMutationRightsOrderTest, ProcessValidationTest, GuardPreviewTest und RuleGraphCalculationPreviewTest.
  Der neue Fall in ValidierungDurchstichTest verbindet die Wege für drei betroffene Objekte, eines mit ruhender
  Beziehung. Der E2E-Lauf gehört nach Schritt 18 der Closure auf dem Stand für main.
- V2. RuleGraphCalculationPreviewTest prüft zwei Pakete, Misserfolg auf allen bzw. einzelnen Objekten, fehlenden
  Wert, Zwischenwert, Ausgangswert eines Vermerks und eine Auswahl ohne Treffer.
- V3. RuleGraphCalculationPreviewTest, GuardPreviewTest, PendingValueRightsTest, ForeignRowsGuardTest und
  ObjectMutationRightsOrderTest trennen die drei Abbrüche, den Zeitpunkt des Lesefehlers und den eigenen Vorteil.
- V5. AssignmentGateTest und RightsChangeGuardTest prüfen END_ASSIGNMENT und die Gegenfälle.
- V6. RecalculationBlockJobsTest, RecalculationRunnerClaimTest sowie die Tests von RecalculationRightCheck.
- V7. CalculatedValuePreviewContract mit RuleGraphPreviewContractTest und dem Speicherdouble,
  RightsChangeGuardContract mit ModelRightsGuardContractTest und dem Speicherdouble.
  Die bekannte abweichende Auswahl in RCG-CT-01 (f) trägt slice-530, unbekannte Prozessurheber in RCG-CT-02
  trägt slice-354. Der Vertrag der ausgewerteten Stände ist hiervon getrennt. V4 bleibt bei slice-523.

## Zur Closure

Das zusätzliche Volumen steigt mit der Zahl ausgewerteter Attribute, unabhängig von der Anzahl betroffener
Objekte oder Sichten. Kein zusätzlicher Eintrag enthält Objektkennungen oder Werte. Das Größenrisiko aus §6
bleibt für die Closure zu bewerten. Review, Verifikation, E2E-Nachweise, Register und Häkchen liegen bei den
jeweils zuständigen Rollen.

## Gegenproben

Alle Mutationen ausschließlich auf probe-789 in ../open-iam-789-probe. Dort make test mit enger Auswahl der
betroffenen Gradle-Testklassen ohne Stempelplanung und -abschluss, jeweils Exit 2. Die Eingriffe finden sich in den
Dateien /tmp/789mut*.diff, die roten Fälle in /tmp/789mut*.log. Die Mutationen betreffen verschiedene Klassen,
der jeweilige Fall und seine Assertion belegen die Wirkung.

- Reihe 1 auf ffeda4c5d. Gleiche Einträge zusammenlegen machte den Zählfall in RuleGraphCalculationPreviewTest
  rot, ein leerer Stand statt zweier. Einträge aus allen drei Abbruchantworten entfernen machte dort die Fälle
  der fehlenden Referenz, der Aufwandsgrenze und des Zeitablaufs rot. Keine Übernahme der Vorschau im Wächter
  traf GuardPreviewTest in allen drei Abbrüchen und beim Vorteil. Nur Allow übernehmen traf
  ObjectMutationRightsOrderTest und ProcessValidationTest. Weglassen der Antwort an END_ASSIGNMENT traf
  AssignmentGateTest. Abweisung des Schreibens ohne Einträge traf RecalculationBlockJobsTest am gehaltenen
  Wert. TimedOut ohne Stand im Double traf ContractGateTest. Das Weglassen der Prüfung von evaluations traf
  ModelRightsGuardContractTest am fremden Stand. Der separate Fehler ungültiger Typkennungen im neuen Aufbau der
  Engine ist korrigiert und zählt nicht als Gegenprobe.
- Reihe 2 mit korrigierten Testkennungen. Auswertungen ohne Treffer weglassen bzw. Zeitablauf als bisherigen Wert
  behandeln traf in RuleGraphCalculationPreviewTest den Zählfall und beide Zeitfälle. Die Voreintragung des
  Modells vor dem eigentlichen Vergleich traf RightsChangeGuardTest und ForeignRowsGuardTest. Allein Einträge
  ohne Regel im Objektbefehl übernehmen traf ObjectMutationRightsOrderTest und ProcessValidationTest.
  Ersatzmodell für die leere Antwort traf AssignmentGateTest. Ein Modell je Prüfung statt je Auftrag traf
  RecalculationBlockJobsTest am Teilvermerk mit zwei Einträgen desselben Modells. Die ganze Antwort vergleichen
  traf ContractGateTest und ModelRightsGuardContractTest. Die falsche Version der Vorschau traf ContractGateTest.
- Reihe 3 auf a31c10ce5. Einträge bereits bei bloßer Auswahl und Weglassen von Zwischenwerten machten die
  Fälle zu Ausgangswert und Zählung in RuleGraphCalculationPreviewTest rot. Doppeltes Zählen des Modellstands
  traf ObjectMutationRightsOrderTest und ProcessValidationTest. Ein später Ausfall ohne Einträge traf
  ForeignRowsGuardTest, GuardPreviewTest und RightsChangeGuardTest. Kein Modell beim Schreiben traf
  RecalculationBlockJobsTest. Den unbekannten Code durchreichen traf RecalculationRightCheckTest und
  AssignmentGateTest.
- Reihe 4 auf a31c10ce5. Jede erfolgreiche Rechnung einzeln zählen traf RuleGraphCalculationPreviewTest sowie
  RuleGraphPreviewContractTest in ISO-01 und CVP-CT-01. Zeitablauf als Aufwandsgrenze traf GuardPreviewTest.
  Fremden Code beim Objektbefehl übernehmen traf ObjectMutationRightsOrderTest. Entfernen der ausgewerteten
  Regeln bei Abweisung ohne jede Objektänderung blieb in dieser Reihe grün. Dieser Zweig erhält eine eigene Probe.
- Reihe 5 auf a31c10ce5 mit zusätzlichem Folgeauftrag in RecalculationRunnerClaimTest. Entfernen der Einträge in
  RecalculationRunner.completeHeld bei unverändertem Objekt machte keepsAnUnchangedMarkerWhileAnotherResultIsWritten
  bei der letzten Prüfung rot. Erwartet waren die Regeln display und other, der Wert war null.
- Reihe 6 auf 144420cc4 mit der in 0b088cbe1 übernommenen Aufteilung der Testmethode. Die Gegenprobe aus Reihe 5
  blieb bei der fehlenden Regelliste rot. Ohne den Eingriff waren zuvor make solid-check und die gezielte Ausführung
  von RecalculationRunnerClaimTest auf derselben Kopie erfolgreich, siehe /tmp/789length.log.

## Sensoren und beteiligte Stände

Der Lieferbaum und die Wegwerfkopie verwendeten getrennte Werkzeugstämme und Gradle-Ablagen. Alle größeren
Läufe hatten Hostbuchung, CPU- und Speichergrenzen sowie Timeout. Die Auswahl der Gegenproben und der Verzicht
auf die Stempel sind auf die Wegwerfkopie beschränkt. Auf dem Lieferbaum blieben die Werkzeuge unverändert.
Die Prüfung der Werkzeuge war mit stabiler Bindung erfolgreich, siehe /tmp/789tools.log.
Portsignaturen sind über make port-signaturen-schreiben erzeugt und mit make port-signaturen-check geprüft.
Die frühe Testprobe mit drei abweichenden Erwartungen zählt nicht als Mutation. Der Folgelauf vor der Korrektur
der ungültigen Typkennungen im Vorschauvertrag wurde abgebrochen. Die weiteren Zwischenläufe meldeten
die Komplexität des Testdoubles und die Einzelkennung CVP-CT-01 im Tag bzw. die Methodenlänge des
Folgeauftrags. Die Korrekturen betreffen ausschließlich das Testkit.

Der maßgebliche Lauf war make -k solid-check test contract-test integration-test spec-abdeckung stempel-check gates
auf 0b088cbe1, Exit 0 am 30.12.2026 um 08:39 Uhr, Protokoll /tmp/789delivery5.log. Commit c2f825b95 enthält
ausschließlich die daraus entstandene Matrix und die im Arbeitsbaum von ihren jeweiligen Einheiten erzeugten
Stempel. Der Arbeitsbaum ist sauber. git diff --check 9e1945c8b meldet nichts.

- solid-check ohne Befund. make test unter beiden JDKs grün, 41 von 53 stempelbaren Einheiten übernommen.
  Beide Testkits liefen. contract-test meldet 626 PASS und 0 FAIL.
- Die PostgreSQL-Prüfungen für Archiv und Persistenz sowie die Keycloak-Integration liefen erfolgreich.
  Beide Generatorstempel wurden übernommen. Fünf Einheiten PASS, stempel-check meldet gültige Stempel.
- spec-abdeckung hat die Matrix mit 4789 Fällen mit Kennung und 0 Befunden erzeugt. Die Matrix weist
  projektweit weiterhin 576 Festlegungen ohne Nachweis aus.
- process-proof-check ohne Befund auf beiden JDKs, coverage-check kein Modul unter der Untergrenze.
  umzugsbilanz hat gegenüber 9e1945c8b zehn zusätzliche Fälle und keine bilanzpflichtigen Entfälle festgestellt.
- Die neue E2E-Probe kompiliert. Ihren Lauf und die übrigen E2E-Targets schuldet die Closure. Der Diff ändert
  weder den Start noch die Verdrahtung der Komposition. Die Vertretung von preview im E2E-Fall erhält ihren
  letzten Beleg daher an der Closure. Die Unit- und Vertragsfälle zur Einmaligkeit wurden unter ihrer Mutation rot.
- Keine Übernahme fremder Änderungen, kein Push. Der Probezweig probe-789 ist auf 144420cc4 sauber.
