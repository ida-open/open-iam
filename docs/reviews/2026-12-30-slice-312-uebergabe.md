# Handoff Slice 312

Implementer auf `slice-312` ab Anspruch `cce34c78c`, Arbeitsbaum `/Development/ida-open/open-iam-312`. Alle Angaben
zu Zwischenständen betreffen diesen lokalen Zweig. Sie sind keine Closure-Belege. Review, Verifikation und Closure
bleiben beim Koordinator und in anderen Kontexten. Kein Push.

## Stand und vollständige Läufe

Lieferstand `dd108a636`, Quellstand `e26262510`. Gegenüber diesem Quellstand enthält der Lieferstand die aus dem Lauf
stammenden Stempel, die Sollformen der beiden Klassen nach Auslagerung von `foreign` sowie die zugehörigen
Sensorbeschreibungen. Der Zweig enthält Änderungen in gemeinsamen Sensorzeilen, in der Matrix, in Modell und
Auswertung, den Sollformen und Teststempeln. Beim Zusammenführen mit den anderen Slices diese Stellen abgleichen und
die Prüfungen im gemeinsamen Stand wiederholen.

- `make environment-check-repo d-check-verify build-tools-verify` vor dem Bau erfolgreich. Der Lieferlauf hat die
  Werkzeugprüfung mit gültigem lokalem Stempel übernommen.
- `make -k solid-check test contract-test integration-test spec-abdeckung stempel-check gates` an `e26262510` in
  `/tmp/312work4.log` hat die Unit- und Vertragstests sowie die Integrationsprüfungen erfolgreich ausgeführt. Die
  letzte Abweichung dieses Laufs betraf genau die zwei Klassenformen von `RulePackageKt` und `RulePackageReader` nach
  Auslagerung der rekursiven Suche. Die Messung beider JDKs belegt den neuen Stand.
- `make -k test contract-test integration-test spec-abdeckung stempel-check gates` an `dd108a636` in
  `/tmp/312work5.log` mit Exit 0. Unit-Tests über 53 gültige Teststempel, 626 Vertragsfälle, fünf Integrations- und
  Generatoreinheiten, Matrix ohne Befund, gültige Stempel, SOLID und Dokumentationsprüfung ohne Befund, Prozessprüfung
  ohne Befund auf beiden JDKs. Die Abdeckung erfüllt die Untergrenze aller 23 Module, die Umzugsbilanz meldet keine
  Befunde. `git diff --check cce34c78c..HEAD` ohne Befund und Arbeitsbaum sauber. Die Matrix weist projektweit 576
  Festlegungen ohne Nachweis aus.
- Alle schweren Jobs liefen in begrenzten systemd-Scopes mit Zeitgrenze, getrenntem Gradle-Home und Reservierung im
  gemeinsamen RAM-Budget. Die Logs halten Wartezeit, Scope, CPU-Zeit, Drosselung und Spitze fest. Eine Doppelbelegung
  des Arbeitsbaums wurde im Vorlauf vor dem Start der betroffenen Aufrufe abgewiesen.

## Lieferung

- Prüfen (P1–P5). `RulePackageReader` bindet `result` nur in `APPLY_COMMAND.fields` inklusive `properties` an einen
  früheren `EVALUATE_RULE` der Liste. Die fremden Operationen bleiben in Regeln und Modell getrennt geprüft.
  `RuleChecker` gibt dem Knoten den Typ `BOOLEAN`. Geprüft durch `ProcessResultAcceptanceTest`,
  `RuleStandsLoadCheckTest`, `ModelPackageReadTest` und `ProcessResultEvaluationTest`.
- Auswerten (P6, P9, P10, R-1). `Evaluator.ResultReads` liest aus der je Aufruf gelieferten Map. Der gemeinsame
  Ausdruckslauf zählt die Knoten und besucht alle Argumente. `ProcessResultEvaluationTest` prüft wahr, falsch, fehlend,
  Ersatz, Feldfehler, Zahlweitung, fehlendes Objekt und Grenzen. Gegenstand in `docs/user/regelpakete.md` erläutert.
- Urheber und Ereignisgrundlage (P7, P8, P11). Die tatsächlichen Erstzugriffe gehen je Feld in `ExpressionReadCauses`
  und `CandidateDependencies`. `ProcessResultContributionsTest` belegt den einmaligen Beitrag bei mehreren Feldern,
  fehlenden, leeren und unbekannten Urhebern. `ProcessResultKernelTest` belegt Wirkung über den ungewählten Zweig,
  Abweisung bei unbekannten Urhebern, beide Kandidaten, `NOT_EVALUATED`, gemischte Eingaben von O, fehlendes `matched`
  , Wiederholung über den Entzug und O16 d) / O18 c) aus 641. Die Testfälle zu den Pfaden der Ereignisgrundlage bleiben
  erhalten.
- P12 und R-2 liegen in `ProzessHindernisDurchstichTest`. Die Vorbedingung aus 644 ist erfüllt. Der Teiler wird vor
  dem ersten Versuch oder nach dessen Fehlschlag durch U bzw. X gesetzt. Der Befehl wählt die Identität nach dem
  Regelergebnis. Audit, Zuweisung und Urheber sind die Orakel.

## Mutationen an der Wegwerfkopie

Proben auf `776f1f4ce` im separaten Klon `/tmp/312probe.bBPsCR`, nur für die Probe gefiltertes `make test`
(Gradle-Teil, JDK 21). Der Gradle-Teil der grünen Gegenprobe ist erfolgreich. Das äußere Stempelwerkzeug weist den
unvollständigen Lauf erwartungsgemäß ab. Keine Stempel aus der Kopie übernommen. Gruppierte unabhängige Mutationen und
Testfilter sind als Diffs bei den Logs abgelegt. Die Einzelproben erheben keinen Anspruch auf vollständige Gate-Läufe.

| Zelle | Änderung und beobachteter roter Fall | Beleg unter /tmp |
|---|---|---|
| P1, P3 | verschachtelten Bezug im gültigen Feld abweisen, Bezugsprüfung in Regel und Modell entfallen lassen. Katalogannahme, Regelbedingung und Modell rot | 312-new-parser.log |
| P2 | frühere Regel nicht voraussetzen, BRANCH zulassen oder unbekanntes Feld übergehen. Prüfung von stepId und Form rot | 312-new-parser.log, 312-new-count.log, 312-new-missing.log |
| P4 | Prozessbezug als fremd bzw. Regelbezug hinter falscher Kennung als bekannt betrachten. Jeweils Ladetest rot | 312-new-parser.log, 312-new-count.log |
| P5 | Typ des Knotens auf TEXT ändern, exists auf beliebigen Knoten bzw. geschützten if-Zweig zulassen. Typprüfung rot | 312-new-wrongType.log, 312-new-parser.log, 312-new-missing.log |
| P6, R-1 | fehlender Bezug gilt als falsch, Gegenzweig wird durch den ersten Zweig ersetzt, erneute Auswertung erhält keine Ergebnisse. Die drei Proben treffen die Unterscheidung oder den Fehler im Gegenzweig | 312-new-missing.log, 312-new-skip.log, 312-new-replay.log |
| P7, P8 | beide Träger leeren, nur einen Träger leeren, Beiträge doppelt zählen. Felder, Kandidaten, reale Wirkung und Beitragsliste rot | 312-new-causes.log, 312-new-missing.log, 312-new-count.log |
| P8 | Beide Kandidaten erhalten die Ergebnisse der Instanz. Der Entzug über die Notiz von O scheitert | 312-new-same.log |
| P9 | Objekt auch beim reinen Regelbezug laden. Auswertung ohne Objektlesung rot | 312-new-subject.log |
| P10 | Tiefe und Schrittkonto übergehen. Beide Grenzfälle rot | 312-new-parser.log |
| P11 | Bezüge doppelt oder ans Ende setzen oder fehlendes matched auf false setzen. Der Schritt scheitert oder die Eingaben von O weichen ab | 312-new-twice.log, 312-new-subject.log, 312-new-replay.log |
| O16 d), O18 c) | keinen Bezug offen lassen bzw. jeden Bezug als offen betrachten. Der Probe fehlt open bzw. version | 312-new-replay.log, 312-new-subject.log |

Die Gegenproben zur Zuordnung der fremden Operationen wurden nach der Auslagerung auf `e26262510` in der zweiten Kopie
wiederholt. Beide Ladetests wurden erwartungsgemäß rot (`/tmp/312-final-field.log`, `/tmp/312-final-count.log`).

## PostgreSQL

Fokussierte Probe zu P12 und R-2 im separaten Klon `/tmp/312db.V88c68` an `776f1f4ce`, `make e2e-embedded` mit
Gradle-Filter auf `ProzessHindernisDurchstichTest`, Exit 0 (`/tmp/312-database.log`). Ohne übergebene Resultate bzw.
ohne Urheber des Resultats scheiterten jeweils genau die beiden neuen Fälle, jeweils Exit 2 (`/tmp/312-dbresults.log`,
`/tmp/312-dbcauses.log`). Nach der Auslagerung der Operationsprüfung und der Aufrufauswertung im Testaufbau grün
wiederholt an `e26262510` mit acht bestandenen Fällen (`/tmp/312-final-database.log`,
`build/e2e/embedded/durchstichTest/junit/` in der Wegwerfkopie).

## Begründete Abgrenzung

Keine Activity-Parameter, Änderung an der Wegsuche, neue Operation für Regeln oder Policy, neue Abhängigkeit oder
Lockerung einer Prüfschwelle. Die geänderten Sollformen der Prozessprüfung auf JDK 21 und 25 betreffen den Leser, den
Typzweig, das Modell und die Eingaben der Ereignisgrundlage. Nach Ausnehmen des jeweiligen bestehenden JDK-spezifischen
Eintrags sind die gemessenen Formen bytegleich. Die Komposition startet unverändert und ist unverändert verdrahtet. Die
vollständigen E2E-Targets bleiben gemäß Implementer-Rolle der Closure auf dem gemeinsamen Stand vorbehalten. Die
betroffenen Abläufe wurden separat in einer Wegwerfkopie fokussiert.

Die beiden Risiken aus §6 werden durch die Tests zu `EVALUATION_ERROR` und fehlendem Treffer sowie die Nutzung des
gemeinsamen Ausdruckslaufs mit Partnerlesung begrenzt. Das abschließende DoD-Urteil, Risikofelder, Lern- und
Registereintrag stehen aus.
