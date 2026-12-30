# Übergabe Implementer · slice-648

**Reviewstand d1183750b6bfd4a28675b248cb277085651bb329** auf dem lokalen Zweig slice-648.
Basis für den Vergleich ist ac5c36d5d von 312 einschließlich 789. Code, Sensoren und Doku stehen auf
1bde0b7f7. Der letzte Commit d1183750b enthält ausschließlich die vom Lauf erzeugte Matrix und die
Stempel. Der Arbeitsbaum ist sauber. Review und Verifikation gehören den nachfolgenden Rollen.
Kein Push und keine Änderung auf main.

**Gesamtergebnis des gemeinsamen Laufs.** Am 30.12.2026 von 10:22:31 bis 10:39:54 MEZ
auf 1bde0b7f7 mit `make -k test contract-test integration-test spec-abdeckung stempel-check gates`,
Exit 0. Das Protokoll liegt in /tmp/648-combined2.log. 637 Vertragsfälle bestanden. Alle
fünf Integrationseinheiten bestanden, darunter zwei gültige DDL-Stempel sowie neu ausgeführte
Tests mit PostgreSQL für Archiv und Persistenz und mit Keycloak. Alle Stempel sind gültig.
Die Matrix erfasst 4855 Fälle mit Kennung, 576 Festlegungen ohne Nachweis und 0 Befunde.
Auf beiden JDKs sind 3968 Quell- und JVM-Formen ohne Befund. Alle 23 Module erreichen die
Coverage-Untergrenze. Die Umzugsbilanz gegen f0f58b843 meldet keine Befunde. Der Scope
hatte CPUQuota 300 %, MemoryMax 4 GiB, Spitzenspeicher 3.059.507.200 Byte, Dauer 1042,3 s,
CPU-Zeit 1457,4 s, Drosselung 69,2 s und Frist 3900 s. Zusätzlich wurden 200 % und 1,5 GiB
für die nacheinander laufenden Integrationsdienste gebucht. Am Start waren 15.003.602.944 Byte
verfügbar. Die gleichzeitig laufenden Prozesse, Arbeitsbäume und Scopes stehen am Anfang des Logs.

**Behauptung zu den Lieferpunkten.** Bei einer offenen Position aus einer direkten Eingabe
und ohne Vorrang von N gilt der erste mögliche zulässige Entzug mit bestehendem Ziel.
Wegwechsel, Entzug, Rechtezähler und Folgeinstanz decken Z1 bis Z8 und Z13 bis Z17 ab.
Jeder Entscheidungscommit trägt den vorrangigen Grund REVOKED_IN_DOUBT mit Kandidat O.
Z1, Z2 und Z9 prüfen Grund, Zeitpunkt, Auswahldaten und die unveränderte Prüfsumme.
Der fokussierte Datenbankfall ist grün und sein Mutant ist rot. Die vollständigen
E2E-Abschlussläufe und Review-/Verifikationsurteile sind offen.

Anspruch f0f58b843 auf main, Planabgleich f94806b34 und Umsetzung 2e7bbc7f0 auf slice-648.
Die getrennte Arbeitskopie liegt unter /Development/ida-open/open-iam-648.
Die Sensoren laufen über make im reservierten Scope nach
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md), mit 300 % CPU und
3900 s Frist. Die Eingangsprüfung enthält `free -g`, `pgrep -ax make`, eigene .cache-gradle sowie
den mitlaufenden Host-Haushalt. Laufprotokolle liegen unter /tmp/648-*.log. Die Ausgabe des äußeren
Scopes enthält Wartezeit, Parallelität und Messspitzen des eigentlichen Prüflaufs.

## Umsetzung

Die Suche aus slice-641 bewertet mögliche Schritte auf O einmal in topologischer Reihenfolge.
OpenRevocations vermerkt den ersten Weg ohne ausstehende Wirkung je Ziel in der Reihenfolge
then vor otherwise. Ein nur über EMIT_EVENT erreichbarer Entzug scheidet aus.
Der normale Vorrang von N bleibt erhalten. Bei einem Rückgriff werden Entzüge in dieser Reihenfolge
mit allen Urhebern vorbereitet. NO_EFFECT führt zum nächsten Ziel. Eine Abweisung beendet die Suche.
Am Wegwechsel wird keine Vorbereitung angewendet. Der fällige Befehl wählt neu und schreibt genau
eine Wirkung mit Command-Eintrag. Prozessbeleg und Stempel werden auf beiden JDKs verglichen.

Z1 belegt im Kern und in der Referenzanwendung den Wegwechsel und anschließend das Ende der Rolle.
Die Folgeinstanz würde die bereits von U geschriebene Marke schreiben. Die Version bleibt bis zum
Entzug gleich, unabhängig von der Reihenfolge der beiden fälligen Instanzen.

Z2 stammt aus einer direkten offenen Position nach SPEC-401 Nr. 4 a) (5). Der Test geht über
WAIT_FOR_EVENT und den Konsum bis zum Entzug. Er prüft die gespeicherten results einschließlich
der Urheber, das Fehlen von decisionId und processBasis an beiden Commits und die
leere Trefferliste in evaluations. Der Test bildet für das fällige UPDATE_OBJECT aus dem
festgehaltenen Weg mit ProcessFieldEvidence dessen Feld- und Wegbeleg. In decisions und branches
steht NOT_EVALUATED. Er ruft danach das UPDATE_OBJECT selbst auf. Der Schritt wertet O und N
neu aus und scheitert ohne mögliche weitere Entziehung und ohne neue Schreibung. Es wird für
diese erfolglose Schreibung kein Beleg persistiert. Der Fall eines unbestimmten Attributs nach
(7) bleibt gemäß Plan bei slice-790.

Z14 und Z15 unterscheiden die Rückwechselsperre von der Vorbereitungsabweisung. Bei einem Dritten
ohne betroffene hinzugekommene Identität hat ein zulässiges N Vorrang. Z15 erfüllt daher wie
vor der Umsetzung im Plan festgehalten die Voraussetzung, dass N gesperrt oder abgewiesen ist.
O2 aus slice-787 prüft weiterhin fehlende Herkunft bei einem möglichen Schreibbefehl und zusätzlich
die Wahl und Wirkung des möglichen Entzugs nach dem Übergang zum Pseudonymschutz.

## Grenzen

INVOKE_ACTIVITY ist Sache von slice-297. Die übrigen Abgrenzungen des Plans gelten weiter.
Der Zweig enthält keinen Review, keine Verifikation, keine Closure und keinen Push.
Beim Zusammenführen mit slice-312, slice-316 und slice-789 sind Signaturen, Prozessbeleg,
Matrix und Stempel neu abzugleichen. Die Änderungen an StandwahlFixture und ProzessUrheberFixture
sind mit dem Implementer von slice-312 abgestimmt. Dessen Änderungen an den Kandidatenaufrufen
und am Urheber der Testdaten betreffen andere Stellen.

## Proben

Eigener Arbeitsbaum /Development/ida-open/open-iam-648-probe mit eigenem Gradle-Verzeichnis.
Die Auswahl der Testklassen und die Mutanten liegen ausschließlich in dieser Wegwerfkopie.
Kein Teststempel aus dem Probelauf geht in den Zweig. Die Proben ersetzen keinen vollständigen
E2E-Lauf. Der Slice ändert weder den Start noch die Verdrahtung der Komposition, der vollständige
Nachweis nach SPEC-542 Anm. 10 Nr. 7 folgt daher am Stand der Closure.

- /tmp/648-e2e2.log fokussierte grüne Vorprobe mit make -k test e2e-embedded,
  Prozessfälle und CandidateOriginStructureTest, ProcessOriginalPseudonymTest, beide Auditfälle,
  Datenbankfall „nach Loeschung des Pfadziels endet die Rolle im Zweifel“.
- /tmp/648-mut.log auf 2e7bbc7f0, Testaufbau de612c4c5. Der Z1-Mutant „Suche ohne
  Entzug“ ergibt im Datenbankfall [FAILED, RUNNING] statt [RUNNING, RUNNING].
  XML unter /tmp/648-mut-results. In der ersten Serie überlebte der Mutant zu Z6 wegen
  des unabhängigen Verbots eigener Vorteile. Die Ergänzung 8b5767cb2 prüft das Ausbleiben
  der Vorbereitung und einen anderen Urheber als das Ziel. Der Mutant wird in beiden Varianten rot.
- /tmp/648-mut2.log auf 8b5767cb2, make -k test e2e-embedded docs-check-host mit
  begrenzter Fallauswahl in der Prüfkopie. In den Unit-Tests ist jeweils nur der namentlich
  ausgewählte Mutant aktiv. Bei unveränderten Bedingungen sind alle 22 Fälle in ProcessRevocationTest
  grün. Die 27 Einzeländerungen im Prozess und beide im Audit werden rot. Der Gesamtexit 2 ist
  beabsichtigt, die Einzelergebnisse sind in den JUnit-XML-Dateien ablesbar.

| Zelle | Änderung in der Prüfkopie und beobachtete Abweichung |
|---|---|
| Z1 | Abbruch vor Entzug führt zu FAILED, auch im Datenbankfall. |
| Z2 | Halt vor WAIT_FOR_EVENT, fehlendes Audit am zweiten Commit, erfundene Kennung, erfundene Grundlage und Fehlklassifikation als fehlender Beleg scheitern separat. |
| Z3 | Umgekehrte Reihenfolge wählt die Relation zuerst. Die Wahl des nicht bestehenden Ziels und die Anwendung der verworfenen Vorbereitung scheitern separat. |
| Z4 | Die Wahl eines wirkungslosen Entzugs führt zu STEPPED. |
| Z5 | Der Wert des Befehlsfelds vom heutigen Stand führt zu STEPPED. |
| Z6 | Ein als Entzug zugelassenes UPDATE_OBJECT wird vorbereitet oder der Weg dorthin bestätigt, bei einem dritten Urheber ergibt sich STEPPED. |
| Z7 | Beide Ziele auch am festen Branch führen zu STEPPED. |
| Z8 | Bei fehlendem Urheber von O oder N greift die Abweisung nicht. Die Fortsetzung trotz Abweisung bereitet das zweite Ziel vor. |
| Z9 | ADDED_IDENTITY statt REVOKED_IN_DOUBT, ein zusätzliches Wertfeld und eine geänderte alte Prüfsumme fallen jeweils auf. |
| Z13 | Bei durchlaufener Meldung ergibt sich STEPPED. |
| Z14 | Verzicht auf den Rückgriff nach Abweisung führt zu FAILED. Übergehen der Sperre führt zu FOREIGN_CHANGE. |
| Z15 | Die zusätzliche Folgeinstanz und die Bedingung, eine neue Identität müsse betroffen sein, scheitern getrennt. |
| Z16 | Ein pauschal offenes Feld liefert Open statt Version(4). Doppelte Auswertung der Regeln an den Zusammenläufen liefert 43 statt 33 Auswertungen auf O. |
| Z17 | Ein gesperrter erster Weg blockiert den freien zweiten. Beim Übergehen beider Meldungen ergibt sich STEPPED. |

Die erneute Datenbankprobe von Z1 ohne aktiven Mutanten bestätigte in /tmp/648-mut2.log
die Wirkungen und dieselbe Objektversion. Die Stände dieser Gegenproben liegen lokal als
6eeb6cfeb und de612c4c5 auf eigenen Probe-Zweigen, die Ergebnisse unter
/tmp/648-mut2-results und /tmp/648-mut-results. Kein Probeaufbau ist Vorgänger von slice-648.

## Ausgeführte Sensoren

- make port-signaturen-schreiben hat die Portsignatur um REVOKED_IN_DOUBT ergänzt.
  Der erste Durchlauf /tmp/648-first.log fand die zusätzliche direkte Vorbereitung und den
  überholten Endzustand in O2. Die gemeinsame geprüfte Vorbereitung und die beiden
  Varianten von O2 belegen die Korrekturen. Die Prüfung CandidateOriginStructureTest ist unverändert.
- make process-proof-check, make solid-check und make docs-check-host fanden im Aufbau
  die veränderten JVM-Formen, die erste zu große Methode sowie Textlängen. Die Prüfung der
  JVM-Formen umfasst nun auch initialAttempt und revoke. Der Vergleich von actual.tsv nach
  Abzug der JDK-spezifischen Sollzeile war identisch. Für die veränderten Aufrufe wurden
  die Call- und Member-Einträge von candidate, prepare, revoke, initialAttempt, fail,
  commandContext und Wegwechsel mit ihren erzeugten Aufrufformen abgeglichen. Die
  Prüfgrenzen blieben bestehen. /tmp/648-proof1.log und /tmp/648-proof2.log belegen den Aufbau.
- /tmp/648-gates.log auf a021ceb24 vor dem Abgleich mit 312, make -k test contract-test
  integration-test spec-abdeckung stempel-check gates, Exit 0. Beide JDKs mit 3966 Prozessformen
  ohne Befund, 637 Vertragsfälle PASS, 5 Integrationseinheiten PASS einschließlich der DDL,
  gültige Stempel, spec-abdeckung mit 4818 Fällen mit Kennung, 576 Festlegungen ohne Nachweis
  und 0 Befunden, 23 Module oberhalb oder auf der Coverage-Untergrenze. Test- und Matrixbeleg
  des unabhängigen Laufs lokal auf 5ab6fcb08, ohne Übernahme in die Zusammenführung.
- 8b5767cb2 ergänzt Z6 und die Sensorbeschreibung. aa9515ec2 führt b95c6742c ein,
  50da67969 übernimmt die vollständigen Belege aus ac5c36d5d. Die bei der Zusammenführung
  verwendeten Stempel und die Matrix waren identisch zu ac5c36d5d. Die Änderungen an
  Signaturstand und JVM-Formen kommen zu denen von 312 hinzu. Der Vergleich gegen
  ac5c36d5d umfasst 27 Dateien vor den neu erzeugten Stempeln.
- Die erneute Mutationsserie liegt auf dem lokalen Probeaufbau 6eeb6cfeb. Auf 50da67969
  meldete /tmp/648-combined.log auf beiden JDKs exakt die Erwartung von FAILED im neuen
  ProcessResultKernelTest aus 312. Die Instanz war im Zustand RUNNING. Nach diesem Befund
  wurde der fehlgeschlagene Lauf angehalten und auf 1bde0b7f7 vollständig neu gestartet.
  Die Anpassung ist mit 312 abgestimmt. Das Orakel von O16 d) und O18 c) ist unverändert.
  Für den offenen Wert wird bei möglichem Entzug der Wechsel zu ende und anschließend
  COMPLETED mit beiden Auswahlereignissen belegt. Bei einem möglichen Schreibbefehl
  bleibt es bei FAILED mit PROVENANCE_MISSING. Beide JDKs bestätigen die vier Fälle in
  ProcessResultKernelTest und die 22 Fälle in ProcessRevocationTest.
