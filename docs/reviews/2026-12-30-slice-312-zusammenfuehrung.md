# Slice 312 – Zusammenführung und zweite Übergabe

Alle Prüfungen betreffen den separaten lokalen Zweig `slice-312`. Der Ausgangsstand und die früheren Mutationsproben
stehen in `/tmp/312-handoff.md`. Dieser Bericht ergänzt ihn um die Nacharbeit aus `/tmp/312-review.md` und die
gemeinsame Prüfung. Zwischenstände sind lokale Commitangaben für den Koordinator.

## Abgleich

- `5df59e8b8` vereinigt `dd108a636` und `3c5c6e9ea` einschließlich 795. Die gemeinsamen Sensorzeilen von `make test`
  und `make e2e-embedded` behalten alle drei Lieferungen. Die Abdeckungsmatrix wird aus den Tags im gemeinsamen Stand
  erzeugt.
- Der Vergleich `3c5c6e9ea..d151f75f0` ergab ohne Umzugserkennung 48 Markdown-Pfade unter `docs/`. Beide Abschlüsse
  von 636 und 795 sind enthalten. Die Ansprüche zu 316 und 648 bis `f0f58b843` betreffen ebenfalls ausschließlich
  Markdown unter `docs/` (37 Pfade gegenüber `d151f75f0`). Keine dieser Änderungen betrifft den Plan von 312.

## Reviewabgleich

- F-1. Die Liste je Feld muss genau die Regelschritte des Ausdrucks nennen. `Expr.resultStepIds` folgt den
  Eingabeknoten, je Kennung beim ersten Vorkommen. `ReadBinding` prüft die Liste vor der Wirkung beim regulären Schritt
  und vor dem Abgleich mit den Eingaben des Kandidaten. `ProcessReadCausesTest` vergleicht fehlende, fremde und falsch
  zugeordnete mit korrekten Bezügen. `ProcessOriginalStateRecordingTest` lässt beide Träger übereinstimmend fehlen oder
  das falsche Feld nennen. `ProcessResultContributionsTest` vertauscht und verdoppelt Bezüge. O16 d) und O18 b), c) in
  `ProcessOpenPositionTest` führen die gestellten Bezüge auch im Feld.
- F-2. `evaluateRecorded` prüft die Kennungen im Argument gegen genau das angegebene Feld. Fehlt der Wert zum
  Regelschritt, bleibt der Ersatz möglich. Die Kennung einer anderen früheren Regel oder eine zusätzliche unbekannte
  Kennung führt zu `EVALUATION_ERROR`.
- F-3. `ProcessResultEvaluationTest` liegt in `blf-testing` und verwendet die vertragsgeprüften Speicher und
  Transaktionen von `EngineWorld`. Der Test vergleicht fehlendes Objekt mit und ohne Attributlesung und prüft beim
  reinen Regelbezug den leeren Beitrag der Objektlesung. Das eigene Double und der Zugriffszähler entfallen.
- F-4. Beide Durchstiche tragen die geprüfte Anforderung zu
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) mit Kriterium und ihre Variante zu `SEC-53`
  (n). P12 nennt außerdem [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- F-5. Die beiden gültigen Herkunftsmengen beziehen sich auf SPEC-457 Nr. 6 d) und SPEC-402 Nr. 8. Der Engine-Fall
  vergleicht auch die direkten Positionslisten aller Felder mit der erwarteten leeren Liste je Feld.
- F-6. Der Test zum Zurücklesen mit Ersatzwert unterscheidet den vorhandenen Eintrag ohne `matched` vom fehlenden
  Eintrag und vom Eintrag einer anderen Regel. Die letzten beiden lassen die Position auf O offen und verwenden den
  Wert von N.

## Gegenproben

Gezielte Proben in der eigenen Wegwerfkopie `/tmp/312db.V88c68` mit begrenzten systemd-Scopes, Zeitgrenze, eigener
Gradle-Ablage und Buchung des RAM. `make test` auf die betreffenden Klassen der Module `blf-process` und `blf-testing`
unter JDK 21 begrenzt. Das Stempelwerkzeug weist den Teillauf auch bei erfolgreichem Gradle-Lauf ab. Keine Stempel aus
der Kopie übernommen.

- `/tmp/312-pfix1.log` meldet BUILD SUCCESSFUL, alle sieben Testklassen ohne Ausfall. Die zusätzliche Reihenfolgeprobe
  zu F-1 kam danach hinzu.
- `/tmp/312-mfix.diff` dokumentiert die drei unabhängigen Rücknahmen. `/tmp/312-mfix.log` und die JUnit-Berichte in
  `/tmp/312-mfix-results/` zeigen genau fünf rote Fälle. Für F-1 liefert der reguläre Befehl und derjenige mit
  beidseitig falsch gemeldeten Kandidatenbezügen STEPPED statt FAILED. Die vertauschte Reihenfolge wird zugelassen. Bei
  F-2 fehlt die erwartete Ausnahme. Bei F-6 erzeugt allein die Duplikatprüfung am verlorenen Eintrag `Inputs` statt
  `Open`.
- `/tmp/312-pfix2.log` meldet nach Wiederherstellung der drei Prüfungen BUILD SUCCESSFUL. Alle 296 Fälle aus 31
  JUnit-Berichten zu `blf-process` und den drei Klassen `ProcessResult*` im Testkit sind grün, keiner übersprungen.

## Gemeinsame Stände und vollständige Prüfungen

- `make -k test contract-test integration-test spec-abdeckung stempel-check gates` an `5df59e8b8` mit Exit 0
  (`/tmp/312-merged1.log`, 963 Sekunden, Prozessspitze 3507539968 Byte). 637 Vertragsfälle und fünf Integrations- und
  Generatoreinheiten bestanden, 4812 Fälle in der Matrix, 576 Festlegungen ohne Nachweis, kein Befund. SOLID, d-check,
  Prozessprüfung unter beiden JDKs, Untergrenzen der 23 Module, Umzugsbilanz und Stempel erfolgreich. Resultate in
  `e39dbd4c2` übernommen.
- Die Dokumentationsstände bis `f0f58b843` kamen mit `73238f777` hinzu. Der reine Umzug für F-3 in `fb048a7cc` ist mit
  100 Prozent Ähnlichkeit erkennbar. `af7d524c2` enthält die Korrekturen zu F-1 bis F-6 einschließlich
  Sensorbeschreibungen und Plan. Im Testnamen des Engine-Falls wurde gegenüber der Gegenprobe ein Wort gekürzt.
- `da05c4fda` führt `3618adf9c` von 789 hinzu. Die drei gemeinsamen Sensorzeilen von `make test`, `make contract-test`
  und `make e2e-embedded` behalten alle zuvor beschriebenen Prüfungen und übernehmen die Angaben des Zweigs 789. In der
  Beschreibung von `make test` stehen die Abschnitte beider Zweige. Die Matrix wird aus dem gemeinsamen Stand neu
  erzeugt. `git diff --check f0f58b843..da05c4fda` blieb ohne Befund.
- Die erste Matrix an `da05c4fda` zählt 4829 Fälle mit Kennung, 576 Festlegungen ohne Nachweis, 0 Befunde. Die
  Fallliste liegt unter `/tmp/312-da05-faelle.tsv`, die Matrix unter `/tmp/312-da05-matrix.md`, der Auszug zur
  Nachschau unter `/tmp/312-da05-f4f5.tsv`. Die Unit-Fälle in diesem Auszug stehen auf PASS, die Durchstiche sind in
  der Matrix unbewertet.
- Abgleich zu `19c79cf55` von 789 nach dessen Übernahme von `f0f58b843`. Alle 57 von 789 seit `f0f58b843` geänderten
  Pfade außerhalb von `docs/`, `harness/` und `stempel/` sind in `da05c4fda` inhaltsgleich enthalten. Gleiches gilt
  für die 28 Pfade von 312 aus `f0f58b843..af7d524c2`. Die Menge der Abweichungen zwischen `19c79cf55` und `da05c4fda`
  außerhalb der Stempel ist genau die Menge der geänderten Pfade aus `f0f58b843..af7d524c2`.
- `/tmp/312-merged2.log` an `da05c4fda` meldete erfolgreiche Unit-, Vertrags- und Integrationsprüfungen, SOLID und
  Prozessprüfung ohne Befund, 23 Module über der Abdeckungsuntergrenze und eine grüne Umzugsbilanz. Der Gesamtaufruf
  endete wegen eines fehlenden Links in der Sensorbeschreibung mit Exit 2. Gemessene Prozessspitze 3638280192 Byte,
  Laufzeit 1113 Sekunden. Die Nachschau des unabhängigen Reviewers meldete alle sechs Befunde fachlich behoben.
- `3c31ec1b0` enthält den Link zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) sowie Matrix und
  Stempel. `b95c6742c` übernimmt `fe5e403fa` aus 789 einschließlich des abgeglichenen `19c79cf55`. Gegenüber
  `3c31ec1b0` sind nur dieselben fünf Dateien wie in `19c79cf55..fe5e403fa` geändert. Beide produktiven Änderungen und
  der Unit-Test entsprechen exakt der Fassung von 789. In der Zeile von `make test` und der zugehörigen
  Sensorbeschreibung ist die IOException-Prüfung beider Zweige vereinigt. Die Matrix wird nach dem neuen Gesamtlauf
  fortgeschrieben. `git diff --check fe5e403fa..b95c6742c` ohne Befund.
- `make -k test contract-test integration-test spec-abdeckung stempel-check gates` an `b95c6742c` mit Exit 0
  (`/tmp/312-merged3.log`). RAM-Buchung 4 GiB für den Scope, 1,5 GiB für den jeweils größten Dienststapel. Wartezeit
  69,07 s, Start 09:53:48, Laufzeit 1016,08 s. Prozessspitze 3428855808 Byte, CPU-Zeit 1532211388 µs, Drosselung
  559886508 µs. Von 53 Unit-Einheiten wurden 37 übernommen. 637 Vertragsfälle und fünf Integrations- und
  Generatoreinheiten bestanden. SOLID, d-check, Prozessprüfung unter beiden JDKs, Untergrenzen der 23 Module,
  Umzugsbilanz und Stempel erfolgreich. Matrix `/tmp/312-b95c-matrix.md`, Liste `/tmp/312-b95c-faelle.tsv`. 4830
  Fälle mit Kennung, 576 Festlegungen ohne Nachweis, 0 Befunde.
- `ac5c36d5d7279492a52cdf233b7c2261c337e932` übernimmt aus diesem Lauf die Matrix und Stempel.
  `git diff --check fe5e403fa..HEAD` erfolgreich, Arbeitsbaum vor dem Start der E2E sauber. Unabhängige Prüfung und
  Validierung liegen unter `/tmp/verification312.md` und `/tmp/validation312.md`.

## E2E der Closure

Seit 10:10:55 angefragt auf `ac5c36d5d`. Beide Targets nacheinander unter eigener Buchung. Belege in
`/tmp/312-e312close.log` und `/tmp/312-k312close.log`, je Target zusammen mit den `make` -Ausgaben in `/tmp/312-e2e/`
.
- `make e2e-embedded` startete nach 180,913 Sekunden Wartezeit um 10:13:55. Der überwachte Scope
  `adr239-e312close-1326753.scope` hat 300 Prozent CPU und 3 GiB RAM. Mit den Diensten sind 6 GiB gebucht. Der Lauf
  hatte nach knapp 17 Minuten 26 verschiedene Dienstcontainer beobachtet.
- Der Abgleich `fe5e403fa..6e4de2f0b` zu 789 zeigt ausschließlich 28 Pfade der Matrix und der Stempel. Alle
  Codeänderungen sind bereits enthalten.
- `make e2e-embedded` an `ac5c36d5d` mit Exit 0 um 10:44:04 Uhr nach 1808 Sekunden. 452 Fälle, Laufkennung
  `openiam-durchstich-1393560-24543`, Fallliste `/tmp/312-e2e/e312close.json`, beobachteter SHA-256
  `dabfcdfac529e97dd713c561962519fd12ba89f810b344aa85290e5eaf08e6d7`. In
  `/tmp/312-e2e/ProzessHindernisDurchstichTest.xml` sind alle acht Fälle der Klasse erfolgreich, darunter P12 und R-2.
  Der Scope meldete 1012531200 Byte Spitze, 722634089 µs CPU-Zeit, 5793660 µs Drosselung und keine OOM-Beendigung. Der
  Abbau der Laufprojekte ist bestätigt.
- `make keycloak-e2e-embedded` startete auf demselben Stand um 10:44:09 Uhr nach 0,504 Sekunden Wartezeit. Der
  überwachte Scope `adr239-k312close-2543211.scope` hat 300 Prozent CPU und 3 GiB RAM. Mit den Diensten sind 6,5 GiB
  gebucht.
- `make keycloak-e2e-embedded` an `ac5c36d5d` mit Exit 0 um 10:47:50 Uhr nach 221 Sekunden. 14 Fälle in `keycloakTest`
  , Laufkennung `openiam-keycloak-2543614-14473`. Ein Fall in `ganzerWegTest`, Laufkennung
  `openiam-keycloak-2611113-32079`. Fallliste `/tmp/312-e2e/k312close.json`, SHA-256
  `63d3d3d719ad82d0f9654809cf373a217b43de2ad129537c274ccfee72c3130f`. Scope mit 1047486464 Byte Spitze, 179965189 µs
  CPU-Zeit, 6074078 µs Drosselung und keiner OOM-Beendigung. Der Abbau der Laufprojekte ist bestätigt.
- **Gesamt** 2029 Sekunden über beide Target-Laufzeiten. Die Wartezeit von insgesamt 181,417 Sekunden für die Buchung
  zählt separat. 467 Fälle ohne Fehler, Abbruch oder Überspringen. Das überschreitet wie bei 636 die T3-Schwelle von
  1200 Sekunden. Die Beobachtung zur Dauer gehört in die Closure.
- Die drei `lauf.tsv` und die JUnit-Berichte unter
  `/Development/ida-open/open-iam-312/build/e2e/embedded/{durchstichTest,keycloakTest,ganzerWegTest}/` nennen bzw.
  belegen jeweils den Stand `ac5c36d5d7279492a52cdf233b7c2261c337e932`, `sauber ja`, `exit 0` und die Fälle. Kopien
  der drei Laufbelege unter `/tmp/312-e2e/{durchstichTest,keycloakTest,ganzerWegTest}.tsv`. Die vollständigen Ausgaben
  der Targets liegen unter `/tmp/312-e2e/e312close.log` und `/tmp/312-e2e/k312close.log`, die Mess- und Laufprotokolle
  unter `/tmp/312-e312close.log` und `/tmp/312-k312close.log`.

## Übergabe an die Planung

Zweig `slice-312` auf `ac5c36d5d` am 30.12.2026 um 10:48 Uhr sauber, `git diff --check 6e4de2f0b..HEAD` erfolgreich.
Kein Push. Der gemeinsame Vorfahr mit `6e4de2f0b` ist `fe5e403fa`. Von dort bis `6e4de2f0b` ändern sich nur 27 Stempel
und `docs/developer/spec-abdeckung.md`. Diese 28 Pfade sind auch auf 312 geändert. Die Ergebnisse von 312 stammen aus
dem jüngsten Lauf mit der vollständigen gemeinsamen Codebasis. Beim Zusammenführen die Matrix und Stempel von 312 für
den gemeinsamen Code beibehalten, anschließend etwaige Abweichungen durch die zugehörigen Targets neu erzeugen. Keine
Stempel manuell ändern. Für den Nachzug der späteren Abschlüsse von 789 prüfen, dass sich außerhalb Dokumentation und
Stempeln nichts mehr ändert, insbesondere nichts in `referenzanwendung/`. Nach dem Nachzug die Differenz gegen
`ac5c36d5d` darauf kontrollieren, auch wenn Git ohne Konflikt zusammengeführt hat. Das Zusammenführen und die Closure
liegen bei der Planung.
