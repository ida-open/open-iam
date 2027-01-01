# Slice 572 · Belegabgleich zur dritten Codeprüfung vom 31.12.2026

**Ergebnis.** Die aufgeteilten Prüfungen und der erneute Gesamtlauf sind belegt.
Das Codeurteil bleibt unverändert. Kein neuer Befund.

**Geprüfter Übergang.** Von `272f27a37c175ab08ff1d5840473b31080a3d59d` bis
`f521936f7beea27796bbf7787442cef0f1cda412` änderten sich ausschließlich die
Stempel der vier erneut ausgeführten JVM-Einheiten, ihre zwei Abdeckungsdateien
für JDK 21 und der Stempel der PostgreSQL-Integration. Die sieben Pfade stimmen
mit der Übergabe überein. Das Archiv des Lieferstands enthält für diese fünf
Einheiten genau die Eingangshashes des erfolgreichen Laufs und jeweils `PASS`.
Die beiden gespeicherten Prüfsummen der Abdeckungsdateien stimmen mit deren
Inhalt überein. `git diff --check` ergab keinen Befund.

## Lauf nach der Aufteilung

Am 31.12.2026 von 08:43:21 bis 08:52:09 MEZ endete auf `272f27a37` der Aufruf
`make -k -j1 docs-check-host test contract-test contract-test-probe integration-test spec-abdeckung`
mit Exit 0. Der PostgreSQL-Adapter und die Referenzanwendung liefen jeweils auf
JDK 21 und 25. Für 49 der 53 Einheiten galten vorhandene Stempel. Alle fünf
Integrations- und Generatoreinheiten bestanden, darunter der erneut geprüfte
PostgreSQL-Adapter. Der Vertragslauf meldet 637 Erfolge. Alle 80 Gegenproben
lieferten das erwartete Ergebnis. In den beiden Vertragsberichten tragen
PERS-CT-30 bis PERS-CT-33 für Memory und PostgreSQL jeweils `PASS`.

Die Nachschau hat die Listen unabhängig aus den JUnit-Berichten und der Matrix
vor und nach dem Aufteilen gebildet. Für den sortierten Vergleich wurde allein
der Klassenname `ModuleInventoryIntegrationTest` auf `ModuleWriteIntegrationTest`
zurückgeführt. Beide Seiten liefern jeweils dieselbe Prüfsumme.

| Vergleich | Umfang je Stand | SHA-256 |
|---|---:|---|
| JUnit-Einheit, Klasse und Fallname | 1.976 | `38d74f847918764bd78e64c830c6277de30f1da8a7552c86b6fab346aaae5a9f` |
| Alle Matrixzeilen einschließlich Kopfzeile | 8.032 | `c5779d3bb807dd24f8dd2de30571f9244cacb9a5354c77f7851fa338fd06616f` |

Die archivierten Klassen enthalten je JDK 839 Fälle sowie 298 PostgreSQL-Fälle,
jeweils ohne Fehler und Auslassungen. In der Integration verteilen sich die
29 betrachteten Fälle auf 15 in `ModuleWriteIntegrationTest` und 14 in
`ModuleInventoryIntegrationTest`. Die 68 XML-Prüfsummen des Übergabeblocks
`V1234-F678-SOLID` stimmen. Der Block unterscheidet 66 frisch ausgeführte
JVM-Fälle, 1.612 Fälle aus früheren Berichten der übernommenen Einheiten und
298 frisch ausgeführte PostgreSQL-Fälle. Für die übernommenen Einheiten sind
die geprüften Stempel maßgeblich. Die Abdeckungsprüfung nennt 5.040 Fälle mit
Kennung, 565 Festlegungen ohne Nachweis und null Befunde.

## Gesamtlauf auf dem Lieferstand

`make gates` auf `f521936f7` lief am 31.12.2026 von 08:52:31 bis 08:58:14 MEZ
mit Exit 0. Der Lauf übernahm alle 53 stempelbaren Testeinheiten.
`make stempel-check` bestätigte Selbstprobe und Stempel. `make solid-check`
lieferte null Befunde. Die Strukturprüfung erfasste je JDK 4.056 Quell- und
JVM-Formen ohne Befund. Die Umzugsbilanz gegen `24c68a5bf` nennt 5.412 Fälle
der Basis und 5.454 im Arbeitsbaum ohne bilanzpflichtigen Fall oder Befund.

| Prüfunterlage | SHA-256 |
|---|---|
| Unveränderter Codebericht R3 vor Übernahme | `590974bd34115a3bc1091c5f250883388c0182de190e4aab8e7c74e7c2c9060a` |
| `v-split.log` | `e5cb97c4f5b212fb8214b612d88a781f97052e9ebbb405545205d6704019ef98` |
| `v-split-gates.log` | `b5b0240974bf390f4e2783424498c58254097168f09248ecf47d306bc89d1c68` |

**Grenze.** Der Abgleich wertet die übergebenen Belege aus. Die physischen
Durchstiche, die Skalierungsmessung und die unabhängige Verifikation haben
eigene Nachweise. Die Nachschau startete keine eigenen Prüf- oder Messläufe.
