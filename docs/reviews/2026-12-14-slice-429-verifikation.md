# Verifikationsbericht für slice-429 · 2026-12-14

**Rolle** Verifier im separaten Arbeitsbaum auf `verify-slice-429`, Codex (GPT-6), nach `v7.0.0` ·
`regelwerk/modul-11-verification.md`.

**Geprüfter Stand** `379a62be7..469be16f6` auf `slice-429`. Der gemeinsame Vorfahr mit `main` ist `379a62be7`
und liegt auf `main`. Erstbericht `c60cbd579` gegen `36d1c5556`, Nachschau `57e3baad1` gegen `ce6dbe53d`.

**Ergebnis** Umsetzung und Entscheidungen sind am geprüften Stand konform. N-1 ist durch die Begrenzung des
Graph-Tags behoben. Die Zielgegenprobe bleibt in §7 benannt. Die E2E-Läufe und ihr Bericht gehören zur Planner-Closure.

## DoD und Planabgleich

| # | DoD aus §2 | Stand und Beleg |
|---|---|---|
| 1 | Tag-Zuordnung für 128 Fälle und vollständige Fallliste in §7 | Erfüllt. 33 Testdateien, 128 Fälle, 110 getaggte Fälle mit 126 Tags. Zwei Katalogfälle tragen jeweils ihre Szenario- und Anforderungs-Kennung. §7 nennt die übrigen 126 Fälle nach Datei und Fallname, darunter genau die 18 ohne Tag. |
| 2 | Erzeugte Matrix und Sollbefunde des E2E-Berichts | Matrix bestätigt. `make spec-abdeckung` endet mit Exit 0 und null Formbefunden. Der Planner gleicht in der Closure die echten `ohne-szenario`-Befunde für den Slice mit §7 ab und prüft das Ausbleiben von `nicht-ausgefuehrt` für dessen Fälle. |
| 3 | Gates, committete und gültige Stempel, E2E-Läufe | Gates und Stempel für `469be16f6` bestätigt. Der Diff ändert Test-KDoc unter `referenzanwendung/`, einem Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Planner-Closure fährt die bestehenden E2E-Targets nacheinander auf dem Stand für `main` und hält für jedes Target Exit und Commit in §7 fest. |
| 4 | Unabhängiges Review mit Bericht | Erstbericht und Nachschau liegen als zwei eigenständige Commits vor. Die Prüfung der finalen Korrektur folgt unten. Die Berichte gehen mit der Closure in die gemeinsame Historie. |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | Entfällt. Der Diff betrifft Testkommentare, die erzeugte Matrix, den Slice-Plan und Laufartefakte. |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | Offen zur Slice-Closure. §7 enthält die Zuordnung und die benannten Nachweislücken. |
| 7 | Beobachtungs-Register mit Beleg oder Ausgang in §7 | Offen zur Slice-Closure. §8 führt die einschlägigen Beobachtungen. Die Review-Befundklasse lässt sich an `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` anschließen. |
| 8 | Ausgang zu jedem Risiko aus §6 | Offen zur Slice-Closure. Review und §7 belegen das eingetretene Zuordnungsrisiko und den Katalogrest. Die Anzahl der Review-Befunde, die E2E-Läufe und die Erzeugung der Matrix auf dem gemeinsamen Stand fließen in die Ausgänge ein. |
| 9 | Paarungen Anker · Folge-Slice · Register | Aufgabe der Wellen-Closure. |

Jede DoD-Zeile wurde gegen die sieben Ausschlüsse in §1 und die übernommenen Grenzen aus slice-410 und slice-430
gelesen. Im Diff ändern sich ausschließlich KDocs und Kommentare in 27 der 33 Testdateien aus §3. Die Menge aus
Datei und Fallname ist stabil. Die 15 Hilfsdateien, der an slice-431 zugewiesene Rest des Quellsatzes `durchstich`
und `src/test` liegen außerhalb des Diffs. Dasselbe gilt für Teststufen, Assertions, Katalog, E2E-Berichtswerkzeug,
strengen Modus und Abdeckungsuntergrenzen. Die Matrix zählt E2E-Tags mit Ergebnis `nicht bewertet`. Das Eintragen
realer Integrations- und E2E-Ergebnisse in die Matrix trägt slice-432.
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

Die Abweichungen zur Ausgangsfassung des Plans sind dokumentarisch. Der Kopf benennt `SPEC-542` Anm. 10 Nr. 1 und
Nr. 6 b). §2 und §3 präzisieren, dass ein angeführtes Akzeptanzkriterium einen vollständigen Akzeptanzfall voraussetzt.
Die Tag-Entscheidung führt die optionale Form in Nr. 1 c), ebenso `SPEC-545` Anm. 12 Nr. 1 b) und Nr. 3 b). §3 ergänzt
die gelesenen Kataloge, erfasst in der Startmessung auch `E2E-NNN` und `ISO-NN` und konkretisiert je Datei die
erwarteten Festlegungen. Die Gruppen enthalten weiterhin 14 Dateien mit 61 und 19 Dateien mit 67 Fällen.
§7 ergänzt das vollständige Inventar und beschreibt die Teilbelege und Kataloglücken. Der in §3 bedingt vorgesehene
Bestandssatz in `harness/sensors/e2e-report.md` gehört zur Closure des letzten Slice der Nachtag-Gruppe.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Fachlicher Abgleich

- `E2E-002` in `CalculationMessagingDurchstichTest.kt` verbindet beide gleich versionierten Blattänderungen,
  Relationslöschung und Wiederanlegen mit jeweils einem Auftrag je Ursache. `checkJob` prüft Wurzel, Regelstand,
  `causeId` und `causeVersion`. Parallel und später wiederholte Zustellungen lassen die Auftragsmenge gleich.
  Erwartete Werte nach Änderung, Löschung und Wiederanlegen stimmen in beiden Kompositionen überein. Das Audit
  trägt die treffenden Regeln, den Regelstand und die Korrelation zum abgeschlossenen Auftrag. Das deckt das
  Szenario in `SPEC-085` und die wiederholte Zustellung aus dem Boundary-Kriterium ab.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `REG-E2E-016` in `MultiRelationPathDurchstichTest.kt` verlangt dieselben Listen bei umgekehrter Zuordnung der
  Endkennungen und nach Neuberechnung. Aktuelle Zeile und Historie werden gelesen. Die Zahlen unterscheiden
  numerische von textueller Ordnung, die Texte UTF-8-Bytefolge von UTF-16-Codeeinheiten. Doppelte Wege erscheinen
  einzeln in der Liste, und der Gegenfall liefert typisierte leere Listen. Das trägt die Zeile in `SPEC-466` und
  `SPEC-460` Nr. 3 c). Der Tag bleibt auf Anforderungsebene, da der Fall typisierte Pfadlisten berechnet.
- F-1 bis F-4 bleiben am finalen Stand bereinigt. Die Anzeigenamenprobe nennt die engere Recalculation-Festlegung.
  Der Konkurrenzfall trägt den Versionskonflikt nach `SPEC-440`, und §7 hält den Rückleseabgleich des Gewinners
  für `E2E-007` offen. Der Austrittsfall weist die direkten Aufrufe je Modul-RecordStore nach `SPEC-446` aus.
  Die Quellschutzprobe weist Gleichheit und Abweisung geführter Werte am Objektport nach `SPEC-356` Nr. 7 aus.

### N-1 · Zielbedingung im Policy-Graphen

`TenantPolicyGraphDurchstichTest.kt` fragt mit `app.decide()` standardmäßig `object.read` ab. Beobachtet werden
`DENY` vor Aktivierung, `ALLOW` mit aktivem Modell und wirksamer Rolle, `DENY` ohne Rollenberechtigung, erneut
`ALLOW` nach deren Wiederherstellung und `DENY` nach Entzug der Zuweisung. Der finale Tag nennt dafür
`SPEC-384` Nr. 2 a) und die Wirkung beim Objektlesen.

Die direkte Relationsfrage und die beiden Relationsprüffälle des Modells nutzen `PARENT` mit `name = oben`.
Der DENY-Prüffall ist bereits durch `resource.name = verboten` abgedeckt. Bei einer stets erfüllten
Zielbedingung blieben diese Orakel gleich. §7 nennt als verbleibende Gegenprobe eine Relationsfrage mit
abweichendem Zielattribut und wirksamer Rollenberechtigung. Der Tag enthält keine Aussage zu Nr. 2 b) oder f).
Die Abgrenzung entspricht der Rolle des aktivierten Modells im Policy-Port (`ARC-082`, `ARC-083`).

Der Vergleich der unabhängig aus `ce6dbe53d` und `469be16f6` erzeugten Falllisten ergibt genau eine geänderte
Zeile. In ihr wird allein der Freitext des betroffenen Tags ersetzt. Fall, Kennung `SPEC-384`, Art E2E und
Ergebnis `nicht bewertet` stimmen überein. Beide Markdown-Matrizen sind bytegleich. Das entspricht
`SPEC-545` Anm. 12 Nr. 1 c) und der Tag-Entscheidung Nr. 1 d).
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Sensorbelege

Die Implementer-Protokolle wurden im Implementer-Arbeitsbaum unter
`.harness/state/runs/slice-429/` gelesen. Die Laufmetadaten unter `build/stempel/` und die Vertragsberichte
unter `build/reports/contract-test/` wurden als unveränderte Prüfeingänge in den Verifikations-Arbeitsbaum kopiert.
Die eigenen Targets nutzten `make -o` für `test` und die vier bereits belegten Fixture-Targets. Die Prüfung der
Stempel, die Matrixerzeugung, die Umzugsbilanz und die Werkzeugprüfung liefen im Verifikations-Arbeitsbaum.

| Beleg | Ergebnis |
|---|---|
| `make gates` des Implementers | `n1-gates.log` enthält den erfolgreichen Gradle-Lauf, null Module unter der Abdeckungsuntergrenze, grüne Selbsttests zur Matrix und zum E2E-Bericht sowie gültige Stempel. `n1-gate-head.log` und `gates-passed.head` nennen `469be16f6d9ce8ada31831fa5f413cedf416e501`. |
| Inhaltsnachweis | Der unabhängig aus dem sauberen Arbeitsbaum berechnete Hash `42966636978fae4080370ef5886af6cbbcab9b0ef8da5b1fb943235894f45bf8` entspricht `gates-passed.diffsha`. |
| Herkunft der neuen Stempel | `n1-spec-abdeckung.log` nennt `gelaufen PASS` für JDK 21 mit `c58c1126111d98911778c1b3b1eaa057ea557932ac2fbd2514d62b8a6afb1052` und für JDK 25 mit `a3325294c697e9131129bfa5d695bd269259079a81bfb5d77a18a2e7474e82d8`. Der Folge-Commit trägt beide Hashes. Der Kopf des JDK-21-Abdeckungsbelegs trägt denselben Hash wie der Teststempel. |
| `make stempel-check` im Verifikations-Arbeitsbaum | Exit 0, „Selbstprobe und Stempel gueltig“. Keine Warnung über einen fehlenden, nicht passenden oder nicht stempelbaren Eingang für die drei Integrations- und zwei Generator-Einheiten. `SPEC-542` Anm. 10 Nr. 9 führt die vollständige Umstellung. |
| `make spec-abdeckung` im Verifikations-Arbeitsbaum | Exit 0, null Formbefunde. Die Markdown-Matrix entspricht dem Commit, SHA-256 `6b06c2c938a681fdde45a4fdc73bb4b6c700d37a4968ab3bef055583f980601d`. Die Fallliste entspricht byteweise der Implementer-Ablage. |
| `make umzugsbilanz` im Verifikations-Arbeitsbaum | Exit 0, Basis `379a62be7`, 2379 Fälle auf beiden Ständen und null bilanzpflichtige Fälle. |
| `make docs-check-host` im Verifikations-Arbeitsbaum | Prüfung des vorliegenden Berichts mit dem gepinnten Host-Carrier, Exit 0. |

Die Integrations- und Generator-Stempel sind am geprüften Stand nach der Teststufen-Entscheidung Nr. 4 a) gültig.
Wegen des E2E-Auslösers fährt die Planner-Closure nach dem letzten Merge von `main` die vorhandenen Targets
`make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander. Vor dem Merge nach `main` hält sie Exit und
Commit je Target fest und prüft `make e2e-report` gegen §7. Ebenso führt sie den Gate-Beleg auf den gemeinsamen
Stand zurück. Es bleibt der Architect-Entscheid über den Zuschnitt der fehlenden Szenarien einschließlich der
Zielgegenprobe. [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
