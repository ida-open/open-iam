# Implementierung slice-303

Lieferzweig `slice-303` im sauberen Arbeitsbaum `../open-iam-303` auf 80fc140ca. Diff mit
`git diff 5a043f04a..80fc140ca`, Plan slice-303.
Basis 5a043f04a auf main. Der Planabgleich steht im Zweig slice-303, f1dbc2bae. Am Stand 2833e1c4c liest und
prüft der Katalog `REQUEST_ACTION`, die Engine wertet beide unmittelbaren Pfadsichten auf demselben Lesebild aus.
Der Prozess bildet den Befehlskontext aus seinem Weg oder aus den Resultaten des gewählten Kandidaten. Auditierte
Objekt-, Relations- und Rollenbefehle nennen die Regelschritte einschließlich derer ohne Treffer.
`ProcessCommandContext.evaluations` ist ein Pflichtfeld. Die JVM-Formen unterscheiden sich zwischen JDK 21 und 25 nur
in der schon jeweils separat fixierten `ProcessActivationInstallation.java`. Die Wirkungskante
`ProcessEvents.insertInstance` stammt durch den Wegfall der separaten Kontextfunktion am Konstruktor jetzt aus dem
synthetischen Zugang `ProcessKernel$commands$3`. Die Autoritätsregel verlangt weiterhin genau diese eine Kante.

## Gegenproben
Eigener Arbeitsbaum ../open-iam-303probe ab 2833e1c4c mit getrenntem Cache. Zwei fokussierte `make test`-Läufe mit
Mutationen, beide Exit 2. Nur in der Wegwerfkopie ist die Auswahl im Gradle-Aufruf auf die betroffenen JDK-21-Tests
eingegrenzt. Maßgeblich sind die roten JUnit-Fälle, keine Stempel dieser Kopie. Protokolle
`/tmp/303-mut1.log`, `/tmp/303-mut1b.log`.

| Zelle | Änderung und beobachtetes Rot |
|---|---|
| R1 | `RequestedActionTest` verliert die zulässige Länge 64 bei 63 als Obergrenze und verfehlt die Abweisung der untypisierten Bedingung. Im zweiten Lauf ohne Namensprüfung fehlt die Abweisung des leeren Namens. |
| R2 | `RequestedActionTest` lässt unter ausgelassener Wirkungsprüfung am Schritt eine Validierungsregel zu. |
| R3 | `ProcessRuleAuditTest` findet bei Auswertung des fehlenden Werts als Treffer `true` statt `false`. Unter einer zusätzlichen Auditbuchung beim Regelschritt ändert sich das verglichene Bild. |
| R3a | `ProcessStepReadCausesTest` beurteilt bei alleiniger erster Sicht den Pfad mit `exists` fälschlich als Treffer. |
| D1 | `AssignmentGateTest` erkennt ausgelassene Rollenentscheidungen und im zweiten Lauf herausgefilterte Nichttreffer. `ProcessCommandAuditTest` erkennt, wenn nur die letzte Entscheidung übrig bleibt. |
| D2 | `ObjectProcessRelationCommandsTest`, `ProcessCommandAuditTest` und `ProcessRuleAuditTest` erkennen die fehlenden Einträge bei Abweisung, auch beim Wächter mit eigener Aktion. |
| D3 | `ProcessRuleAuditTest` meldet die falsche Kennung bei Resultaten des gelaufenen Wegs statt des gewählten Kandidaten, auch nach Wegwechsel. `ProcessCommandStepTest` erkennt die fälschliche Regelkennung am vorgegebenen Resultat ohne Entscheidung. |
| D4 | Ohne Regelschritte am Objektbefehl fehlen genau die Auswertung von `process-request` und die `decisionId` im Eintrag. Geprüft in der Basiskomposition mit PostgreSQL. |

Die beiden getrennten, auf den Fall begrenzten negativen `make e2e-embedded`-Läufe im selben Probe-Arbeitsbaum
endeten je mit Exit 2 und dem erwarteten JUnit-Befund in `ValidierungDurchstichTest`. D4 ohne den Eintrag im Audit
in Zeile 329, R3 mit Treffer beim fehlenden Wert in Zeile 352. Protokolle `/tmp/303-mut2/e303.log` und
`/tmp/303-mut3/e303.log`. Der Beobachter meldet bei diesen roten Läufen erwartungsgemäß die fehlende erfolgreiche
Beendigung.

## Prüfstände und Grenzen

* Der erste vollständige Vorab-Lauf von `make e2e-embedded` auf 2833e1c4c war erfolgreich mit 419 Fällen,
  auch `REG-E2E-013`. Im ersten Gate-Lauf meldeten die Dokumentation vier zu lange Stellen und die Strukturprüfung
  zu lange Klassen sowie zu viele Verzweigungen. Die Auslagerung der Lesesicht, Bedingung, Fehlerzuordnung
  und des Fehlers der Provisionierungsbindung ist auf 675036e42 enthalten. Die JVM-Formen wurden zwischen den
  JDKs erneut abgeglichen. Der letzte Abgleich betraf `RulePackageKt` und `RulePackageReader.rule`.
* Auf 675036e42 liefen `make test` mit JDK 21 und 25, `make contract-test` mit 626 Fällen,
  `make integration-test` mit fünf Einheiten, `make spec-abdeckung` mit 4719 gekennzeichneten Fällen und 579
  Festlegungen ohne Nachweis im Gesamtbestand, `make gates` inklusive `make stempel-check` und der auf
  beiden JDKs geprüften 3955 Quell- und JVM-Formen grün. Die Dokumentation hatte bei 4640 Dateien keine Befunde.
  Protokoll `/tmp/303-fixgates.log`. Der Zweig slice-303checks wurde dazu in einem zusätzlichen Arbeitsbaum
  mit eigenem Cache geprüft. Die 57 von den Läufen geänderten Stempel ergeben allein den Commit 80fc140ca.
* Die Prüfungen liefen mit gemeinsam gebuchtem Speicher einschließlich Docker-Diensten, eigenen Caches,
  `systemd-run` und `timeout`. Das Sensorsystem und seine Grenzwerte bleiben unverändert streng.
* R3a trägt unmittelbar gelesene ruhende Beziehungen. Den mittelbaren Pfad über ein ausgerechnetes Attribut
  übernimmt slice-643. D3 prüft das vorgegebene Resultat ohne Entscheidung im Kontext, die Entstehung beim
  Entzug im Zweifel bleibt slice-648. D2 prüft zwei Aufrufe am Handler und im Kern die sofort endgültige
  Abweisung beim eigenen Vorteil. Die übrigen Ausnahmen stehen im Plan.
* Unabhängiges Review und Verifikation sowie die Abschlussläufe auf dem integrierten Stand für main stehen
  aus. Die Häkchen bleiben der Closure vorbehalten.
* `make gates` separat auf 80fc140ca ebenfalls Exit 0, Arbeitsbaum sauber. Protokoll `/tmp/303-headgates.log`.
* Erneut vollständig `make e2e-embedded` auf 675036e422fe78a0d973e3cb602f2d6e867867ce, Exit 0 mit 419 Fällen.
  Protokolle `/tmp/303-ee2.log`, `/tmp/303-ee2/e303.log` und `/tmp/303-ee2/e303.json`. Beide vollständigen Läufe
  hatten die gleiche Ergebnisliste. Danach ist nur der Stempelcommit 80fc140ca hinzugekommen.
* §6 bleibt für die Closure zu beurteilen. Jedes Ereignis führt je vorausgegangenem Regelschritt einen zusätzlichen
  Eintrag. Der Umfang je Ereignis wächst mit der Zahl solcher Schritte. Bei mehreren Befehlen im selben Prozess
  tauchen frühere Einträge an jedem dieser Befehle auf.

## Vorbereiteter gemeinsamer Fall R3/O6

Der später integrierende Slice muss die Zusammenführung belegen. Für ihn steht `/tmp/303-787-R3O6.patch`
gegen die beiden Testdateien auf 0e16e31f7 bereit. Diese Vorbereitung gehört nicht zum Stand von slice-303.
Die Gegenüberstellung lief in der gesonderten Probe auf den verbundenen Kotlin-Quellen von 675036e42 und 0e16e31f7.
Die gemeinsame Konstruktorfolge von ProcessStepEvaluation ist `evaluation, clearForms, restricted, ids`.
Die Bindung übergibt `clearForms = queryForms, restricted = identity?.dormancy`.

Die erste Eigenschreibung erzeugt das geschützte Attribut. Der nächste Regelschritt vergleicht es über den
Partnerpfad im N- und O-Stand nach MAC-Schlüsselwechsel. Geprüft sind Gleichheit und Ungleichheit auf O, jeweils
mit umgekehrtem Ergebnis auf N. Bei Schlüsselstörung bleibt der Versuch ungezählt. Nach der Abweisung von N
aufgrund eigenen Vorteils entsteht zunächst nur die Wahl. Das nächste Ereignis am Objekt führt die Kennung von O.
Bei ruhender Partnerbeziehung widerspricht die zweite Sicht dem Treffer und die Entscheidung bleibt ohne Treffer.
Der Durchlauf prüft auch die Vertraulichkeit einschließlich der Pseudonymform.

Die eingeschränkte Probe aus `/tmp/303-joint2.log` hat ein grünes JUnit-Ergebnis `/tmp/303-joint2.xml`.
Das eingeschränkte `make test` selbst bleibt wegen fehlender vollständiger Stempel rot. Die vier Einzelproben
`/tmp/303-joint-<Name>.xml` trafen jeweils den gemeinsamen Fall.

| Name | Mutation und Befund |
|---|---|
| Nvalue | Das Ergebnis des Vergleichs bei neu ausgerechneten Positionen stammt aus dem gespeicherten Stand. Vor dem Wegwechsel endet die Instanz fälschlich in FAILED. |
| Nresult | Der Befehl übernimmt im Audit das Resultat von N. Die Entscheidung weicht von der Kennung des Resultats auf O ab. |
| Dormant | Die Auswertung allein in der ersten Pfadsicht ergibt N statt O. |
| Keys | Die Ausnahme beim Lesen der Vergleichsformen ergibt Ungleichheit. Der Schlüsselengpass zählt als Versuch und beendet die Instanz. |

Die Vorprobe Ninput ersetzte schon vor dem Vergleich die Grundlage der ersten Eigenschreibung und ist daher kein
Beleg für den Vergleich. Nvalue erreicht die beabsichtigte Stelle. Die unabhängige Prüfung und alle verlangten
Läufe auf der später tatsächlich zusammengeführten Fassung stehen weiterhin aus.

**Zusätzliche Vorprobe ohne Klassenfilter.** Die vereinten Kotlin-Quellen einschließlich der Basiskomposition
bestanden `make -k solid-check test` mit regulärem Testaufruf auf JDK 21 und 25. Exit 0,
`/tmp/303-jointfull.log`, `/tmp/303-jointfull-test.xml` und `/tmp/303-jointfull-testJdk25.xml`.
Die aufgelösten gemeinsamen Dateien sind als Referenz relativ zu ihrem jeweiligen Ausgangsstand in
`/tmp/303-787-shared-from-303.patch` und `/tmp/303-787-shared-from-787.patch` erhalten. Die vollständige
Kombination wurde nur in der Wegwerfkopie betrachtet und ist kein gemeinsamer Integrationscommit.

Die separaten Arbeitsbäume `../open-iam-303checks` (sauber, 80fc140ca) und `../open-iam-303probe`
(Wegwerfkopie mit der uncommitteten Vorprobe) sind für die Einsicht verfügbar. Die Stempel von 303probe sind
ausschließlich Ergebnisse der Probe und gehören nicht in die Lieferung. Kein Merge nach main und kein Push.
