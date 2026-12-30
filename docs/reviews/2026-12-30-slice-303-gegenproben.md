# Nacharbeit zur Verifikation von slice-303

Ausgangsstand der Verifikation ist `98c9b9570`. Der Plancommit `cada972f4` ergänzt R3b vor der
Änderung. `799b0e96b` trägt die drei Grenzfälle, die Sensorbeschreibungen sowie die Abgrenzung von R2.
`ef1957506` korrigiert die Budgetbindung und präzisiert D2 und D3 in §3.

## V-1

`ProcessStepEvaluation.inputs` gibt dem lokalen `evaluate` das Budget explizit mit. Jeder Aufruf für
die Bedingung erhält ein neues Budget. Die Feldauswertung eines `APPLY_COMMAND` erhält dasselbe Budget
für alle Felder. Für die Standlesung und die Abhängigkeiten bleibt die gemeinsame Sicht auf den Lesestand
erhalten. Maßgeblich sind SPEC-340 Nr. 3 d) letzter Absatz, SPEC-043 und SPEC-460 Nr. 11.

`ProcessStepReadCausesTest` prüft die folgenden Grenzen am gespeicherten Objekt und am Kandidaten.

- Bei drei Schritten je Sicht darf der erste Durchlauf das Ziel lesen. Die zweite Sicht verbraucht für
  `exists` und das Attribut zwei Schritte und bestimmt damit das Ergebnis ohne Treffer. Bei nur zwei
  Schritten scheitert die erste Sicht am Ziel mit `maxSteps`.
- Die zweite Beziehung des Pfads ruht. Die erste Sicht liest das Objekt und beide Ziele, die zweite
  das Objekt und das erste Ziel. Sie benötigen 17 und 9 Eingabebytes bei einer Grenze von 17.
- Die Testuhr rückt je Abfrage um eine Millisekunde vor. Die erste Sicht braucht vier Millisekunden,
  die zweite drei. Jede darf bis zu vier Millisekunden brauchen.

Alle drei Fälle prüfen auch den Beitrag des gelesenen Ziels. Der vorhandene Gegenfall zu den Befehlsfeldern
verlangt, dass 25 Eingabebytes bei einer Grenze von 25 passen und bei einer Grenze von 24 scheitern.

### Rot vor der Korrektur

Auf `799b0e96b` scheiterten bei `make test` in `blf-testing` auf JDK 21 und JDK 25 von 5409 Fällen genau
die drei neuen an der Auswertung des gespeicherten Objekts. Der Prozess endete mit Exit 2. Belege
`/tmp/303-vred.log`, `/tmp/303-vred.xml`, `/tmp/303-vred25.xml`. Im gesonderten Wegwerfklon desselben
Commits wurde der erste Auswertungsaufruf weggelassen und `make test` auf die Klasse unter JDK 21 begrenzt.
Auch am Kandidaten scheiterten von 16 Fällen genau die drei neuen. Belege `/tmp/303-vcandidatered.log`
und `/tmp/303-vcandidatered.xml`. Beide Eingänge zeigen `maxSteps`, `maxInputBytes` und `EVALUATION_TIMEOUT`.

## V-2

§3 grenzt die tatsächlichen Prüfwege ab. Die Katalogübergabe prüft R1 und die Abweisungen von Validierung
und Berechnung in R2. Der falsche Typ in R2 läuft direkt über den Leser und den Regelprüfer mit beiden
Snapshots. Der Kernfall von D2 verwendet `RELATION` ohne Standwahl, die Handler erhalten vorgegebene Kontexte.
D3 belegt die neue Kennung bei Wirkung. Die Übergabe der gewählten Resultate vor einer Abweisung ist eine
Aussage über `ProcessCommandStep.prepare`. Sie steht in §3 getrennt von den Prüfwegen.

## Gegenprobe D4 zur Lesezeit

Der gesonderte Wegwerfklon auf `98c9b9570` änderte in `PostgresAuditChainStore.records` die Version
jeder Auswertung beim Lesen auf die per SQL aus `blf_rule_package_state` gelesene `active_version`.
Der Mutationscommit `658e5a35c` gehört nur zu diesem Klon. `make e2e-embedded` war auf den Durchstich
„eine angeforderte Aktion bestimmt den Zweig und steht mit den Pruefungen des Befehls im Audit“ begrenzt.
Er scheiterte am Vergleich des früheren Ereignisses nach dem Paketwechsel an Zeile 337.
Bei identischer `decisionId` meldete das Audit zu `process-request` Version 2 statt 1. Der rote E2E-Fall
ist in `/tmp/303-d4read.xml` und `/tmp/303-d4read/e303.log` dokumentiert. Die Laufhülle
`/tmp/303-d4read.log` verlangt Exit 0 und endet beim erwarteten roten Fall mit einem AssertionError.
Das ist eine Gegenprobe außerhalb des Lieferzweigs. Die E2E-Abschlussläufe bleiben separat.

### Grün der Grenzfälle und Gegenprobe am Befehl

Auf `ef1957506` liefen in `ProcessStepReadCausesTest` auf JDK 21 und 25 sämtliche 16 Fälle grün.
Die drei neuen Fälle erreichten jeweils das gespeicherte Objekt und den Kandidaten. Belege
`/tmp/303-vgreen21.xml` und `/tmp/303-vgreen25.xml`. Im gesonderten Wegwerfklon desselben Commits
erhielt jedes Feld eines Befehls ein eigenes Budget. Die Eingrenzung auf dieselbe Klasse unter JDK 21
zeigte genau einen roten Fall. „zwei einzeln guenstige Pfade ueberziehen zusammen das Eingabekonto“
scheiterte, weil der Befehl auch bei 24 Eingabebytes vollständig ausgewertet wurde.
Belege `/tmp/303-vfields.log` und `/tmp/303-vfields.xml`.
### Vollständiger Lauf

`make -k test contract-test integration-test spec-abdeckung gates` endete auf `ef1957506` mit Exit 0.
Beide JDKs liefen grün. Von 626 Vertragsfällen scheiterte keiner. Alle fünf Integrationseinheiten
bestanden, darunter neu ausgeführt PostgreSQL-Archiv, PostgreSQL-Persistenz und Keycloak.
Die Matrix führt 4722 gekennzeichnete Fälle und 579 Festlegungen ohne Nachweis im Gesamtbestand.
Die Prüfung der 3955 Quell- und JVM-Formen ergab auf beiden JDKs jeweils null Befunde.
Auch die Dokumentation und die Stempelprüfung waren grün. Protokoll `/tmp/303-vgreen.log`.
Der Folgecommit `691444abecaca87ba6ba9a2d5e79d3eb6af42b1c` enthält nur die neu generierte Matrix
und 27 Dateien aus den Läufen unter `stempel/`.
Auch `make gates` separat auf `691444abe` endete mit Exit 0. Der Arbeitsbaum ist sauber. Protokoll
`/tmp/303-vhead.log`.
