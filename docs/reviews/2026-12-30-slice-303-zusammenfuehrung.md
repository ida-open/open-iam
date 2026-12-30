# Zusammenführung von slice-303 und slice-787

Der unabhängige Prüfstand `b5295b1be` im Zweig `slice-303checks` verbindet `691444abe`
und `75016b1aa` durch `b54231184`. `638e7427b` übernimmt dazu `170e47c9a` von main.
Im Arbeitsbaum `/Development/ida-open/open-iam-303checks` laufen die Prüfungen. Bitte den festen
Stand per `git show` oder in einer eigenen Kopie prüfen. Der Lieferzweig `slice-303` bleibt auf
`691444abe` mit der separat abgeschlossenen Nacharbeit aus `/tmp/303-verification-fixes.md`.

## Verbindung

- `ProcessStepEvaluation` erhält `clearForms` und `restricted`. Die Regel erhält die Urheber,
  Positionslesungen und das Budget je Pfadsicht. Die Felder teilen ihr Befehlsbudget. Die erneute
  Auswertung behält `evaluatedAttributes` und `samePseudonym`.
- Die Basiskomposition bindet `PseudonymEqualityForms.ruleForms` für den Prozessvergleich und
  `identity?.dormancy` für ruhende Beziehungen. `queryForms` bleibt auf `forms`. Der Übergang
  zum Tresorlauf und `forSourceManagedValues` bleiben erhalten.
- Der gemeinsame Fall steht in `ProcessOriginalPseudonymTest`. `ProcessPseudonymKernelWorld` bindet
  den ruhenden Pfad. §3 im Plan, die Sensorzeile von `make test` und die Sensorbeschreibung tragen den Fall.
  Der weitere Zweig der Zusammenführung bewahrt die Sicht der Standwahl auf die Pseudonymgleichheit,
  die Auswahl der Urheber und die Übergabe der Resultate an den Befehl.

## R3/O6

`nur die wirksame Aktion aus dem Vergleich auf O steht am Befehl` lief in der ungekürzten
Testmatrix auf JDK 21 und 25 grün. Die XML-Ergebnisse
`/tmp/303-int-green-test.xml` und `/tmp/303-int-green-testJdk25.xml` enthalten jeweils alle elf Fälle
von `ProcessOriginalPseudonymTest`. Die Fälle zu V-1 aus R3b gehören ebenfalls zur Testmatrix.

Eine Wegwerfkopie desselben Commits prüfte die Klasse in je einem auf JDK 21 und die Klasse
eingegrenzten `make test` mit getrenntem Cache und gemeinsamer RAM-Buchung. Die folgenden Änderungen
wurden einzeln gemacht und zwischen den Läufen zurückgenommen. Jede traf den gemeinsamen Fall.
Je Probe liegen unter `/tmp/303-int-<Name>` die Dateien `.patch`, `.xml` und `.log`,
die Hülle steht unter `/tmp/303-intred.log`, für Neq unter `/tmp/303-intneq.log`. Maßgeblich sind die roten
JUnit-Fälle.

| Name | Änderung und erwartetes Rot |
|---|---|
| Nresult | Der Kontext übernimmt die Resultate von N. Die Entscheidung am Ereignis ist an Zeile 358 eine andere als die von O. |
| Dormant | Die Auswertung lässt die zweite Pfadsicht weg. Zeile 353 meldet N statt O. |
| Keys | Der Fehler des Formenabrufs gilt als Ungleichheit. Zeile 344 meldet FAILED mit einem gezählten Versuch statt RUNNING mit einer Zurückstellung. |
| Nvalue | Die Ersetzung des Werts durch den N-Wert bereits in der Formenbildung scheitert an Zeile 334 bei der Eigenschreibung. Dieser Vorversuch erreicht den späteren Vergleich noch nicht. |
| Neq | Nur der Gleichheitsvergleich im Evaluator ersetzt den ausgerechneten Wert auf O durch den im Test auf N vorhandenen Text. Die Eigenschreibung und der Schlüsselengpass gelingen wie erwartet. Zeile 346 meldet FAILED bei behalten anstelle von RUNNING bei beenden. |

## Erster gemeinsamer Stand

`/tmp/303-int1.log` hält den ersten ungekürzten Lauf einschließlich Signaturstand, Matrix, Prüfung der
JVM-Formen und Integration. Die Sollform der Basiskomposition aus 787 steht bis zur Auswertung der beiden
JDK-Ergebnisse im ersten Merge. Die abschließenden Prüfungen sind unten dokumentiert.

### Erster Quellen- und JVM-Abgleich

- `make test` auf `b5295b1be` endete nach 10m54s grün, die Verträge mit 626 erfolgreichen Fällen.
  `make spec-abdeckung` meldete 4779 gekennzeichnete Fälle, 576 Festlegungen ohne Nachweis und null Befunde.
  Die Neugenerierung des Signaturstands änderte den automatisch zusammengeführten Text nicht.
- `make process-proof-check` meldete bei 3957 geprüften Formen auf jedem JDK genau einen Befund.
  Die Form des Konstruktors von `Basiskomposition` hat sich geändert. Die erzeugten Dateien stehen vor der
  Übernahme unter `/tmp/303-int-jdk21.tsv` und `/tmp/303-int-jdk25.tsv`, jeweils ohne den gesonderten
  Eintrag der Datei `soll-jdk21.tsv` bzw. `soll-jdk25.tsv`. Beide sind bytegleich und unterscheiden sich
  vom Soll in genau der einen Konstruktorzeile. Die Ausschnitte unter `/tmp/303-int-jdk21.bind` und
  `/tmp/303-int-jdk25.bind` sind bytegleich. Die Bindung übergibt `QueryForms` und `RestrictedRelationSource`
  gemeinsam und übernimmt den gebundenen Standard für `validations`. Beide Prüfer melden keine weitere
  Formabweichung, keine abweichende Wirkungskante und keine abweichende Auswahl.
- Die Integration auf `b5295b1be` endete mit fünf PASS, darunter neu ausgeführt PostgreSQL-Archiv,
  PostgreSQL-Persistenz und Keycloak. `make solid-check` meldete null Befunde. Der Gesamtaufruf in
  `/tmp/303-int1.log` endete mit Exit 2 wegen der beschriebenen Sollform und einer überlangen
  Vertragszelle des Prozesssensors in `harness/README.md`.
- `7201c9cd7` übernimmt genau die geprüfte JVM-Form des Konstruktors und verschiebt die zwei neuen
  Themen des Sensors aus der Vertragszelle in die Beschriftung der Sensorzeile.
  `dbb0744cbee0933ae4df3cc21a7a8da20ec37bd6` übernimmt ausschließlich die Matrix und die im Lauf
  geschriebenen Stempeldateien. Der Kontrolllauf einschließlich `make gates` steht in
  `/tmp/303-inthead.log`.
### Kontrolllauf und Lieferstand

- `make -k test contract-test integration-test spec-abdeckung port-signaturen-check gates` endete auf
  `dbb0744cb` mit Exit 0. Die 3957 geprüften Formen stimmten auf JDK 21 und 25 überein. Alle 626
  Vertragsfälle, fünf Integrationseinheiten, die Dokumentation mit 4678 Dateien sowie die Matrix mit
  4779 gekennzeichneten Fällen und 576 Festlegungen ohne Nachweis im Gesamtbestand sind grün.
  Der erste Aufruf hatte die Matrix vor den neuen Läufen der drei Integrationstests geschrieben.
  Der Kontrolllauf aktualisierte dort die drei Integrationszeilen nach den Integrationstests auf PASS.
- `97db41d7e1661eefb2a536819107f5aef71dd90e` enthält genau diese einzige geänderte Markdown-Datei.
  Der Baum `37d5743d4a7225bd95ce92fb0cc10e8d38748309` stimmt exakt mit dem durch `make gates` gestempelten
  Baum überein. `make docs-check-host` endete auf dem neuen Commit mit Exit 0, siehe `/tmp/303-intdocs.log`.
  Der Arbeitsbaum war vor dem Start der E2E-Läufe sauber. Dieser Stand enthält `75016b1aa` und `170e47c9a`.
- Die E2E-Abschlussläufe laufen nacheinander auf `97db41d7e`. Die gemeinsame RAM-Buchung und die
  getrennten Caches sind in `/tmp/303-e303close.log` und anschließend `/tmp/303-k303close.log` belegt.
  Der erste Lauf startete am 2026-12-30 um 06:31:17 MEZ.

### Abschlussläufe und Ausnahme für den späteren Dokumentationsstand

Auf dem sauberen Stand `97db41d7e1661eefb2a536819107f5aef71dd90e` liefen in dieser Reihenfolge
`make e2e-embedded` mit Exit 0 und 435 Fällen sowie `make keycloak-e2e-embedded` mit Exit 0
und 15 Fällen. Die Wartezeiten betrugen 0,164 s und 0,178 s, die Laufzeiten 1637 s und 181 s.
Der erste Lauf endete vor dem Start des zweiten. Die gemeinsame Buchung umfasste
6 GiB bei Embedded und 6,5 GiB bei Keycloak
einschließlich der Dienste. Die Prozessgruppe hatte jeweils 3 GiB. CPU-Limits, Drosselung, Isolation und
Rückbau sind in `/tmp/303-e303close.log` und `/tmp/303-k303close.log` erfasst. Bei beiden Targets
wurden Commit, sauberer Stand und alle JUnit-Ergebnisse gegen die tatsächlich erfassten Läufe geprüft.
Siehe auch `/tmp/303-closure-laeufe.txt`, `/tmp/303-e303close/e303close.json` und
`/tmp/303-k303close/k303close.json`.

Die Merge-Vorschau zum späteren Abschluss von slice-787 in `9317b3b42` ergibt den Baum
`fa8684ccd6b11a8c5a34513d76dfeba5ed48d7e3`. Ein Pfadvergleich gegen den E2E-Commit mit
`git diff --name-only --no-renames` ergibt ausschließlich 29 Markdown-Pfade unter `docs/`. Mit
Umbenennungserkennung sind es 28 Änderungen in `/tmp/303-closure-delta.tsv`. Keine Datei unter
`referenzanwendung/` oder `referenzanwendung-typen/` ist betroffen. Der Plan von slice-303 bleibt
bytegleich, auch die Bindung an `PseudonymEqualityForms.ruleForms` in §4. Damit fällt der gesamte
zusätzliche Stand unter die Ausnahme nach SPEC-542 Anm. 10 Nr. 6 b) und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1.

### Freigabestand für die Closure

`6dc23eadc300a4881fd62e9e2893755bc8bb79a3` auf `slice-303checks` übernimmt `9317b3b42` aus main.
Der Git-Baum ist exakt der in der Ausnahme geprüfte Baum `fa8684ccd6b11a8c5a34513d76dfeba5ed48d7e3`.
Der letzte Aufruf
`make -k docs-check-host test contract-test integration-test spec-abdeckung port-signaturen-check gates`
endete mit Exit 0. Die 4693 Dokumente, 626 Vertragsfälle, fünf Integrationseinheiten, 3957 Formen je JDK und
die Matrix sind grün. Protokoll `/tmp/303-intfinal.log`. HEAD und sein Baum stimmen mit beiden
Gate-Nachweisen überein. `git diff --check 9317b3b42..HEAD` ist sauber und der Arbeitsbaum ist unverändert.
Der ursprüngliche Zweig `slice-303` verbleibt auf dem nachverifizierten Stand `691444abe`.
Die Integration in main, die Closure-Artefakte und der Push liegen beim Koordinator.
