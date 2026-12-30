# Slice 787 · Gemeinsamer Stand mit 448, 740 und 788

Der Zweig `slice-787` hat `99eba2592` von `main` als zweiten Elternteil von `3d44eba28` aufgenommen.
Sein erster Elternteil ist der geprüfte Stand `34920cfa6`. Der gemeinsame Stand enthält die Daten zur Herkunft
an `CandidateSubject` und `RecordedFieldInputs`, die nachgelagerte Zielprüfung und die befristete Formensuche.
`Basiskomposition` übergibt denselben `pseudonymVault` an `PseudonymEqualityForms` und an `PseudonymKeyWork`.
Der Hintergrundlauf kann die Unterbrechung weiterreichen. Die Regel verwendet `ruleForms`, die Auswahl `forms`.
Die Portänderungen und der Prüfbestand von 448 sowie die AD-Kontofälle von 788 bleiben erhalten.

Die drei Konflikte betrafen die Sensorzeilen, die Matrix und die Hauptkonstruktorzeile der JVM-Formen.
Die Sensorzeilen führen die Themen beider Seiten. Die Matrix ging mit dem Stand von main in die Neuberechnung.
Die JVM-Prüfung verwendete zuerst den Sollwert von main. Beide JDKs meldeten ausschließlich die erwartete
Abweichung des Hauptkonstruktors. Die Dokuprüfung meldete 213 Zeichen in der Vertragszelle des Prozesssensors.
`2a2c96fb6` kürzt die Zelle und übernimmt die bestätigte JVM-Sollzeile.

## Vergleich vor der Übernahme

- `/tmp/787-combbase.log` belegt `make process-proof-check` auf der festen Kopie von `34920cfa6`.
  JDK 21 und 25 bestätigen je 3954 Quell- und JVM-Formen ohne Befund.
- `/tmp/787-combproof.log` enthält den ersten Lauf an `3d44eba28` mit der erwarteten Abweichung und der
  zu langen Sensorzelle. Die Signaturprüfung und `make solid-check` meldeten keine Abweichung.
- `/tmp/787-combined/proof/verify.py` berechnet die Anweisungen des Hauptkonstruktors aus dem alten Stand
  und der Übergabe des Tresors nach 740. Zuerst bestätigt dieselbe Transformation den Übergang von
  `5948d34064` auf `337cb5cfc7` zwischen der Basis von 787 und dem Hauptzweig. Am Quellstand von 787 laden
  die Anweisungen bei 5626 und 5627 das Feld `pseudonymVault`, bei 5630 folgt die Ablage auf Platz 58.
  Bei 5671 wird das neue Argument für `PseudonymKeyWork` geladen. Sprungziele und Ausnahmebereiche sind
  entsprechend verschoben. Die Vorhersage von `44a3e906dd` auf `1aa181aa20` stimmt für beide JDKs
  mit jeder Anweisung überein. Die übrigen Sollformen ergeben sich aus der Vereinigung der Änderungen
  beider Zweige. Die Tabellen stimmen je JDK vollständig mit allen 3958 gemessenen Formen überein.
  Belege liegen unter `/tmp/787-combined/proof/{21,25}/` sowie in `/tmp/787-combinspect.log`.
  Prüfprogramm und Schwellen im Repo blieben unverändert.

Der gemeinsame Quellstand wurde an die Slices 303 und 636 gemeldet. Die zusammengeführte R3/O6-Probe
mit 303 bleibt dem späteren Integrationsstand vorbehalten. `/tmp/303-787-R3O6-rev.patch` lässt sich
auf den Quellen von `2a2c96fb6` anwenden.

## Gemeinsame Prüfung

`/tmp/787-combgates.log` belegt am Stand `2a2c96fb6` den erfolgreichen Lauf von
`make -k docs-check-host test contract-test integration-test spec-abdeckung port-signaturen-check gates`.
Exit 0 am 30.12.2026 um 06:07:24 MEZ. Das RAM-Limit betrug 4 GiB für den Lauf, zusätzlich waren
1,5 GiB für die Integration gebucht. Ergebnisse des Laufs

- Dokuprüfung mit 4676 Dateien, keine Befunde. Portsignaturen, Architektur und SOLID-Prüfung bestanden.
- `make test` bestand in 10 min 33 s. Neun von 53 stempelbaren Einheiten wurden übernommen.
  JDK 21 und 25 bestätigen je zehn Fälle in `ProcessOriginalPseudonymTest`. 626 Vertragsfälle bestanden.
- Archiv, PostgreSQL-Persistenz und Keycloak liefen in der Integration frisch mit PASS. Beide DDL-Stempel
  waren gültig. Die erzeugte Abdeckungsmatrix nennt 4761 Fälle mit Kennung, 576 Festlegungen ohne Nachweis
  und keine Befunde. Keines von 23 Modulen unterschreitet die Untergrenze.
- Beide JDKs bestätigen je 3958 Prozessformen ohne Befund. Die Umzugsbilanz hat gegenüber 5164 Fällen
  der Basis `99eba2592` jetzt 5176 Fälle, keine bilanzpflichtigen Fälle und keine Befunde.
  Die Stempelprüfung bestand einschließlich ihrer Selbstprobe.

`75016b1aa` hält allein die erzeugte Matrix und die geschriebenen Stempel fest. `git diff --check`
gegen `99eba2592` meldete keinen Fehler. Die Quellen der geprüften Einheiten blieben unverändert.

## Abschlussläufe

Die drei Laufbelege unter `build/e2e/embedded` nennen den sauberen Stand
`75016b1aa19b4428f39798e06a1288caff9ff147` und den Artefaktdigest
`sha256:58f66d057dbbe3934321d7f03535942c2d0dfc2d14d29be9130e492de528abaa`.
Der Rechner meldet 20 logische CPUs und nach 2 GiB Reserve 31.215.067.136 Bytes RAM-Budget.
Die Gradle-Scopes haben 3 GiB RAM bei 300 Prozent CPU und keinen Swap. Für PostgreSQL sind 1 GiB
bei 200 Prozent, für jedes Archiv 512 MiB bei 100 Prozent und für Keycloak 1,5 GiB bei 200 Prozent
begrenzt. Die Buchung einschließlich Diensten beträgt 6,5 GiB bei Keycloak und 6 GiB bei Embedded.

- `make keycloak-e2e-embedded` startete am 30.12.2026 um 06:07:48 MEZ mit 0,154 s Wartezeit.
  Nach 191 s endete der Lauf mit Exit 0 und 15 von 15 bestandenen Fällen. Laufkennungen waren
  `openiam-keycloak-2456470-18720` und `openiam-keycloak-2491033-9757`. Bei der Buchung liefen außerdem
  die Gates von 795 und die Embedded-Probe von 636. Messdaten in `/tmp/k787close.log` und
  Fallliste in `/tmp/k787close/k787close.json`.
- `make e2e-embedded` startete anschließend um 06:11:00 MEZ mit 0,232 s Wartezeit.
  Die Laufkennung ist `openiam-durchstich-2528017-2582`. Bei der Buchung liefen auch die Prüfungen
  zu 303 und die Embedded-Probe von 636. Messdaten in `/tmp/e787close.log`.
  Nach 1685 s endete der Lauf mit Exit 0 und 434 von 434 bestandenen Fällen. Darunter sind O14
  „die abweichende Karte des Ereignisses beendet die Rolle genau einmal“ und alle neun Rekey-Fälle von 740.
  Fallliste in `/tmp/e787close/e787close.json`. Während dieses Laufs waren auch Gates für 636 und 795 aktiv.

Beide Läufe buchten ihren RAM gemeinsam mit den übrigen Prüfungen. Die Protokolle enthalten die beobachteten
CPU-Zeiten, Drosselung und RAM-Spitzen je Scope und Dienst. Die Läufe bestätigten den Abbau der jeweils
eigenen Container, Netze und Volumes. Kein abgebrochener oder wegen Speicherüberschreitung beendeter Prozess.
Die drei Laufbelege samt JUnit-XML, Falllisten und Protokollen liegen in `/tmp/787-combined/closure/`.

## Doku-Abgleich nach den Abschlussläufen

Nach den beiden erfolgreichen Läufen hat der Zweig `170e47c9a` durch den Merge `96c557546` aufgenommen.
Die beiden Diffs `99eba2592..170e47c9a` und `75016b1aa..96c557546` sind bytegleich.
Die elf betroffenen Markdown-Dokumente liegen alle in `docs/`. Dazu gehören die Einplanung von 789, ihre
Verweise, das Planreview und die Nachschau. Außerhalb dieser Dokumente ist gegenüber den E2E-Belegen
kein Pfad geändert. Nach SPEC-542 Anm. 10 Nr. 6 b) gilt die Ausnahme für `docs/`. Die Auslöser unter
`referenzanwendung/` und `referenzanwendung-typen/` sowie die übrigen Auslöser aus Nr. 7 sind unberührt.
Die erfolgreichen E2E-Läufe gelten daher weiter mit dem Nachweiscommit `75016b1aa`. Die Gegenüberstellung
liegt in `/tmp/787-combined/docs-99eba2592-170e47c9a.diff` und
`/tmp/787-combined/docs-75016b1aa-96c557546.diff`.

`/tmp/787-docgates.log` belegt am Doku-Merge `96c55754643c0aee4ccab6e2484651417afb560e`
`make docs-check-host integration-test stempel-check gates` mit Exit 0 am 30.12.2026 um 06:42:21 MEZ.
4678 Doku-Dateien ohne Befund, 53 von 53 gültige Teststempel übernommen, beide DDL- und alle drei
Integrationsstempel gültig. Beide JDKs bestätigen erneut 3958 Formen ohne Befund. Die Umzugsbilanz gegen
`170e47c9a` besteht. Der Arbeitsbaum ist sauber. Kein Merge nach main und kein Push durch den Implementer.
