# ADR-0101: Abdeckungsziel allein an `make test`, Messlauf der Durchstiche als Diagnose

**Status:** Proposed

**Datum:** 2026-12-10

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), allein in den drei Stellen, die
§Umfang der Ablösung nennt: Nr. 3, „dazu jedes spätere Target nach Nr. 1“, abgelöst, soweit es
`make durchstich-abdeckung` trifft; Nr. 4, die Messwerkzeuge außerhalb von `make gates`, um dieses Target ergänzt;
Nr. 3 a), die Dateien, deren Änderung allein keinen Pflichtlauf auslöst, um die Testquellen der Module und die
Konfiguration der Untergrenzen ergänzt. Alle übrigen Punkte der ADR-0071 gelten fort, auch der Pflichtlauf der drei
Durchstich-Targets an jeder Closure und Nr. 3 b) an der Welle-Closure.

**Bezug:** keine Anforderung des Lastenhefts; die Abdeckung ist ein Werkzeug der Entwicklung.
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 3, Nr. 7 und Nr. 9 — präzisiert,
nicht abgelöst; Nr. 8 — diese ADR ist die dort verlangte für eine weitere Ausnahme;
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0100](0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 3 — unberührt

**Schärft:** [`SPEC-538`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-539`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-537`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-541`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)

`SPEC-541` ist neu und hier reserviert: §7, Zeile `make durchstich-kante-check` mit Anm. 10 (Nr. 9 unten).
Fortgeschrieben werden die zwei Zeilen in §3 der Spezifikation — Ziel und Untergrenze messen dieselbe Größe, die
Zusammenführung der Messdateien aus `make test` — und `SPEC-537` Anm. 8 Nr. 6 und Nr. 9: Eine Kennung der Herkunft,
die keine gemessene Einheit des letzten `make test` ist, ist Exit 2, mit Beispielen. Die Festlegung des Messlaufs
der Durchstiche (Gegenstand, Bericht, Exit, ohne Schwelle, nie gestempelt) trägt diese Entscheidung unverändert.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) setzt je Modul ein Ziel von 80 % Zeilen
(Nr. 7), führt die Messdaten aller gemessenen Einheiten aus `make test` zusammen (Nr. 3) und lässt die Abdeckung durch
die Durchstiche einen eigenen Lauf außerhalb von `make gates` messen, der berichtet, keine Schwelle hat und nie
gestempelt ist (Nr. 9). Offen blieben zwei Fragen:

- **Bezugsgröße.** Nr. 7 sagt nicht, ob das Ziel an `make test` allein oder an `make test` zusammen mit den
  Durchstichen gemessen wird; der Messlauf liefert beide Werte.
- **Einordnung des Messlaufs.** [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 zählt
  jeden Test mit Testumgebung über Docker Compose zu den Targets außerhalb von `make gates`, und Nr. 3 verlangt für
  jedes spätere Target nach Nr. 1 einen Pflichtlauf an jeder Slice- und Welle-Closure. `make durchstich-abdeckung`
  fährt die drei Durchstich-Targets mit Agent und endet bei einem roten mit Exit 2; wörtlich fällt es unter Nr. 3.
  Nr. 4 nimmt allein `make skalierungsmessung` als Messwerkzeug aus. Das Code-Review des Baus fand diese Lücke; bis
  zu dieser Entscheidung gilt Nr. 3 wörtlich.

Gemessen: der erste Bericht von `make durchstich-abdeckung`, abgelegt bei den Belegen der
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) in
[`belege/0099/durchstiche/`](belege/0099/durchstiche/README.md)
(Stand `0999b2e7d`, ein Lauf auf JDK 21, Arbeitsbaum sauber). Zeilen gedeckt durch `make test` allein und vereinigt mit
den Durchstichen, je Modul mit Hauptcode außer den Testkits, Prozent auf ein Zehntel abgeschnitten:

| Modul | Zeilen gesamt | `make test` | vereinigt | Untergrenze nach `SPEC-539` |
|---|---|---|---|---|
| `blf-api` | 2337 | 2142 (91,6 %) | 95,9 % | 90 |
| `blf-archive-postgresql` | 309 | 0 (0,0 %) | 87,0 % | 0 |
| `blf-catalog` | 1350 | 1048 (77,6 %) | 97,1 % | 75 |
| `blf-engine` | 3146 | 2020 (64,2 %) | 91,3 % | 60 |
| `blf-model` | 1394 | 1091 (78,2 %) | 96,3 % | 75 |
| `blf-persistence-postgresql` | 3179 | 740 (23,2 %) | 95,5 % | 20 |
| `blf-policy` | 1182 | 179 (15,1 %) | 84,7 % | 15 |
| `blf-process` | 923 | 624 (67,6 %) | 95,9 % | 65 |
| `blf-rules` | 179 | 156 (87,1 %) | 91,0 % | 85 |
| `blf-security` | 1017 | 296 (29,1 %) | 96,1 % | 25 |
| `open-iam-access` | 261 | 155 (59,3 %) | 97,3 % | 55 |
| `open-iam-access-types` | 23 | 23 (100,0 %) | 100,0 % | 95 |
| `open-iam-api` | 841 | 603 (71,7 %) | 71,9 % | 70 |
| `open-iam-connector-keycloak` | 399 | 390 (97,7 %) | 97,9 % | 95 |
| `open-iam-domain` | 38 | 28 (73,6 %) | 94,7 % | 70 |
| `open-iam-identity` | 382 | 37 (9,6 %) | 94,5 % | 5 |
| `open-iam-identity-types` | 5 | 5 (100,0 %) | 100,0 % | 95 |
| `open-iam-provisioning` | 1036 | 1023 (98,7 %) | 98,7 % | 95 |
| `open-iam-provisioning-types` | 11 | 11 (100,0 %) | 100,0 % | 95 |
| `referenzanwendung` | 1144 | 218 (19,0 %) | 84,4 % | 15 |

An `make test` allein liegen 13 von 20 Modulen unter 80 %, vereinigt eines (`open-iam-api`, dort decken die
Durchstiche zwei Zeilen dazu). Die Untergrenzen nach `SPEC-539` stammen aus dem ersten Lauf des Gates;
die Regel der Nr. 7 ergibt aus der Spalte `make test` dieselben Werte, aus der Spalte „vereinigt“ andere.

Vorgaben des Operators (2026-12-10), die diese ADR festhält und begründet, nicht neu entscheidet:

- Das Ziel von 80 % misst allein die Unit-Tests aus `make test`. Dass Module vor allem über die Durchstiche getestet
  sind, ist historisch bedingt und wird mit Unit-Tests aufgeholt, nicht über die Durchstiche angerechnet.
- `make durchstich-abdeckung` ist ein Diagnosewerkzeug: Es zeigt, welche Zeilen bisher allein die Durchstiche
  erreichen, läuft bei Bedarf und hat keinen Pflichtlauf an der Closure nach
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3.
- Das Skript des Messlaufs bleibt; kein Umbau auf `JacocoReport` und `org.jacoco.ant`. Es rechnet mit derselben
  Auswertung wie das Gate.
- Gesetzt: `make coverage-check` bleibt in `make gates` die Sperrklinke der Tests ohne Testumgebung und liest die
  Messdateien der gestempelten Einheiten ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)).
- JDBC-Rand: Der JDBC-Zugriff der Adapter (`blf-persistence-postgresql`, `blf-archive-postgresql`, Teile von
  `referenzanwendung`) liegt hinter schmalen Interfaces; die Logik darüber bekommt Unit-Tests gegen Fakes dieser
  Interfaces. Die dünnen JDBC-Klassen sind über die Ausnahmeliste des Gates von der Zählung gegen 80 % ausgenommen, je
  Eintrag mit Pfad und Begründung „trägt der Durchstich“; eine ausgenommene Klasse enthält keine Verzweigungslogik.
  Slices, die eine solche Naht einziehen, ändern Produktionscode und fahren an der Closure die Durchstiche.
- Testquellen an der Slice-Closure: Ändert der Diff außer den Dateien nach
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nur Testquellen der Module und die
  Konfiguration der Untergrenzen, fährt die Slice-Closure die Durchstiche nicht.

Zum JDBC-Rand: Die Konfiguration des Gates kennt heute allein Einträge je Modul (`SPEC-537` Anm. 8 Nr. 5, `SPEC-539`);
Ausnahme ist allein `testkit` für ein ganzes Modul. Eine Klasse von der Zählung auszunehmen, kann sie nicht; die
Auswertung zählt je Modul über alle Klassen. Eine ausgenommene Klasse braucht deshalb einen eigenen Eintrag samt
Auswertung.

Zu den Testquellen: Der Quellsatz `durchstich` der Referenzanwendung (`referenzanwendung/build.gradle.kts`) bekommt
den Hauptcode der Referenzanwendung, den Hauptcode von `blf-testing` und die Abhängigkeiten aus `testImplementation`
und `testRuntimeOnly` der Referenzanwendung, die Hauptcode anderer Module sind. Übersetzte Tests eines Moduls bekommt
er nicht; `testFixtures` gibt es im Repo nicht. Eine Datei unter `src/test/` liest er genau einmal: Die Ressourcen des
Quellsatzes kopieren `blf/core/blf-security/src/test/resources/audit-checkpoint-signatures.tsv`. Durchgesehen wurden
alle Build-Dateien und `build-logic`, der Quellsatz `durchstich` samt Ressourcen, die Compose-Dateien und `keycloak/`
der Referenzanwendung, der Hauptcode von `blf-testing`, `tools/repo/durchstich*.sh`, `tools/repo/gradle.sh` und
`repo.mk`: Weitere Fundstellen unter `src/test`, `testFixtures` oder dem Quellsatz `test` sind allein die Test-Tasks
von `make test` in `build-logic`. `tools/repo/coverage/untergrenzen.txt` liest allein `make coverage-check`.

## Entscheidung

Wir wählen **das Ziel allein an `make test`, den Messlauf der Durchstiche als Diagnose ohne Pflichtlauf, das
bestehende Skript als sein Werkzeug, eine Ausnahme je verzweigungsfreier JDBC-Klasse und die Testquellen ohne
Pflichtlauf an der Slice-Closure** (a: A2, b: B4, d: D1, JDBC-Rand: J3, Testquellen: T3).

1. **Bezugsgröße.** Das Ziel von 80 % Zeilen je Modul nach
   [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 misst die Zusammenführung der
   Messdateien aus `make test` nach Nr. 3 derselben ADR — für jedes Modul mit Hauptcode außer den Testkits nach Nr. 8,
   auch für die Adapter mit Durchstichen. Ein Modul erreicht das Ziel, wenn `make coverage-check` für es den Abstand
   zum Ziel 0 nennt. Die Abdeckung durch Tests mit Testumgebung zählt nicht zum Ziel, auch nicht vereinigt.
2. **Untergrenze und Ziel auf derselben Größe.** Die Untergrenzen nach `SPEC-539` werden aus derselben Messung
   gebildet, die das Ziel misst: Die Sperrklinke hält den erreichten Stand, das Ziel nennt den Abstand. Anheben folgt
   der Regel der [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7; ein Wert aus dem
   Messlauf der Durchstiche hebt keine Untergrenze und senkt keine.
3. **Aufholen mit Unit-Tests.** Ein Modul unter dem Ziel holt mit Tests ohne Testumgebung auf. Was die Durchstiche
   ausführen, ist kein Grund, einen solchen Test wegzulassen, und kein Ersatz für ihn; welche Fälle wo hinzukommen,
   legen die Slices fest, die die Fälle schreiben.
4. **Messlauf als Diagnose.** `make durchstich-abdeckung` ist ein Messwerkzeug wie `make skalierungsmessung` nach
   [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4: außerhalb von `make gates`, nie
   gestempelt, ohne Schwelle und ohne Pflichtlauf an einer Slice- oder Welle-Closure. Er läuft bei Bedarf, etwa wenn
   ein Slice Fälle für ein Modul plant und je Modul sehen will, wie viele Zeilen die Durchstiche über `make test`
   hinaus erreichen; er liefert Zählwerte je Modul, keine Liste der Zeilen. Ein roter
   Durchstich in diesem Lauf endet mit Exit 2 und liefert keinen Bericht; das ist Werkzeugfehler des Laufs, kein
   Ersatz für den Pflichtlauf.
5. **Pflichtlauf unverändert.** Die Closure fährt weiter `make durchstich`, `make durchstich-keycloak` und
   `make durchstich-ganzer-weg` nach [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3; ein
   Lauf von `make durchstich-abdeckung` ersetzt sie nicht, weil er sie mit Agent fährt.
6. **Werkzeug des Messlaufs.** Es bleibt das Skript, das die Messdaten der drei Targets mit dem Agent erzeugt und sie
   mit derselben Auswertung (`openiam.abdeckung.Abdeckung` aus `build-logic`, allein `org.jacoco.core`) zählt wie
   `make coverage-check`; kein Umbau auf `JacocoReport` und `org.jacoco.ant`. Die Zählung des Messlaufs bleibt die
   des Gates. [ADR-0100](0100-jacoco-artefakte-allein-agent-und-core.md) bleibt unberührt: Braucht der Messlauf
   später ein weiteres JaCoCo-Artefakt, etwa `org.jacoco.report` für einen Bericht in HTML neben dem Bericht nach
   `SPEC-540`, kommt es nach deren Nr. 3 ohne neue ADR hinzu.
7. **JDBC-Rand.** In `blf-persistence-postgresql`, `blf-archive-postgresql` und `referenzanwendung` liegt der
   JDBC-Zugriff hinter schmalen Interfaces des Moduls. Die Logik darüber bekommt Unit-Tests gegen Fakes dieser
   Interfaces und zählt gegen das Ziel wie jeder andere Code. Eine Klasse, die ein solches Interface mit JDBC umsetzt,
   enthält keine Verzweigungslogik, nur Abfrage und Zuordnung von Spalten; der Durchstich trägt ihre Prüfung. Ein
   Slice, der eine solche Naht einzieht, ändert Produktionscode und fährt an der Closure die Durchstiche
   ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
8. **Ausnahme je JDBC-Klasse.** Eine Klasse nach Nr. 7 kommt in die Konfiguration des Gates, je Eintrag mit Pfad der
   Quelldatei und dem Grund „trägt der Durchstich“, und zählt dann weder in Zeilen noch Zweigen gegen Untergrenze und
   Ziel ihres Moduls; der Bericht nennt sie mit ihren Werten. Ein Eintrag ist nur in den drei Modulen aus Nr. 7
   zulässig. `make coverage-check` endet mit Exit 2, wenn eine ausgenommene Klasse einen Zweig hat, wie JaCoCo ihn
   zählt, wenn ein Eintrag keine übersetzte Klasse trifft oder in einem anderen Modul liegt. Das ist eine weitere
   Ausnahme nach [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 8, also eine
   Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Gebaut werden Eintrag, Auswertung, Fall und
   Festlegung in `SPEC-537` und `SPEC-539` mit dem ersten Slice, der eine Klasse ausnimmt; bis dahin gibt es keinen
   Eintrag.
9. **Testquellen an der Slice-Closure.** Zu den Dateien, deren Änderung allein nach
   [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) keinen Pflichtlauf der Durchstiche
   auslöst, kommen jede Datei unter `src/test/` eines Moduls und `tools/repo/coverage/untergrenzen.txt`. Ausgenommen
   davon bleibt jede Testquelle, die ein Durchstich liest; heute allein
   `blf/core/blf-security/src/test/resources/audit-checkpoint-signatures.tsv`. Die Welle-Closure nach Nr. 3 b) bleibt
   unverändert. `make durchstich-kante-check` hält die Kante: Nennt eine Datei auf dem Weg der Durchstiche (Build-
   Dateien, `build-logic`, Quellsatz `durchstich`, Compose-Dateien, Hauptcode von `blf-testing`, Skripte der
   Durchstiche, `repo.mk`) eine weitere Testquelle, endet es mit Exit 1; die erlaubten Fundstellen legt `SPEC-541`
   fest.

Dass der Messlauf keinen Pflichtlauf hat, ist keine Lockerung nach `AGENTS.md` §3.6: Er hat keine Schwelle, die
gesenkt würde, und die Tests, die er fährt, laufen an jeder Closure weiter über die drei Targets nach Nr. 5. Nr. 9 ist
ebenfalls keine: Die Durchstiche prüfen nichts, was eine Testquelle außerhalb ihrer Kante oder die Konfiguration der
Untergrenzen beeinflusst; ihr Ergebnis ist bei einer solchen Änderung dasselbe.

## Verglichene Alternativen

**a) Bezugsgröße des Ziels:**

| Option | Pro | Contra |
|---|---|---|
| A1 — Nichts tun: Nr. 7 bleibt ohne Bezugsgröße | Kein Aufwand | Jeder Slice, der Fälle plant, liest das Ziel anders; bei den Adaptern liegen zwischen beiden Lesarten bis zu 87 Punkte (`blf-archive-postgresql` 0,0 % gegen 87,0 %) |
| **A2 — Allein `make test` (gewählt)** | Ziel, Untergrenze und Bericht von `make coverage-check` messen eine Größe; das Gate zeigt den Abstand in jedem Lauf, ohne Docker; ein Modul kommt mit Tests ans Ziel, die in jedem `make gates` laufen; die Durchstiche bleiben Prüfung des ganzen Wegs, nicht Ersatz für Unit-Tests | 13 von 20 Modulen liegen unter dem Ziel, darunter die Adapter weit (`open-iam-identity` 9,6 %, `blf-policy` 15,1 %); Aufholen kostet Fälle für Code, den die Durchstiche schon ausführen |
| A3 — `make test` vereinigt mit den Durchstichen | 19 von 20 Modulen erreichen das Ziel schon (Ausnahme `open-iam-api`); keine Fälle nur für die Prozentzahl | Das Gate misst eine andere Größe als das Ziel, die Untergrenzen müssten aus einem Lauf mit Docker kommen oder neben dem Ziel herlaufen; der Wert veraltet zwischen zwei Messläufen; Ausführung durch einen Durchstich ist keine Prüfung des Moduls, und die Abdeckung der Festlegungen, die das zeigen könnte, ist noch nicht gemessen |
| A4 — Je Modul: Adapter mit Durchstichen vereinigt, übrige an `make test` | Trifft, dass Adapter-Code für die Testumgebung geschrieben ist | Zwei Bezugsgrößen, die Grenze zwischen ihnen ist eine Liste, die mit jedem Adapter wächst; die Kernmodule `blf-policy`, `blf-security` und `open-iam-identity` liegen ebenso fast nur über die Durchstiche hoch und fielen in keine Gruppe sauber |

**b) Anlass und Einordnung des Messlaufs:**

| Option | Pro | Contra |
|---|---|---|
| B1 — Nichts tun: ADR-0071 Nr. 3 wörtlich, Pflichtlauf an jeder Slice- und Welle-Closure | Keine Folge-ADR; der Bericht ist an jeder Closure frisch | Jede Code-Closure fährt die drei Durchstiche zweimal, einmal ohne und einmal mit Agent; der Bericht hat keine Schwelle, die er dort halten könnte; die Träger der Pflicht nennen den Lauf nicht |
| B2 — Pflichtlauf allein an der Welle-Closure, mit eigener Untergrenze je Modul | Regelmäßiger Stand je Welle; eine Untergrenze hielte die Durchstiche fest | Eine zweite Sperrklinke auf einer Größe, die nach a) nicht das Ziel ist; jede Untergrenze daraus ist ein Wert, den ein Lauf mit Docker setzt und kein Gate hält |
| B3 — In `make gates` | Stärkster Beleg | Gegen [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): Docker und Netz in `make gates`, mehr als 57 s je Lauf; nie stempelbar |
| **B4 — Diagnosewerkzeug bei Bedarf (gewählt)** | Kein Mehrlauf an der Closure; der Lauf bleibt für den Zweck da, den er nach a) noch hat: je Modul zählen, wie viele Zeilen die Durchstiche über `make test` hinaus erreichen | Kein Anlass hält den Bericht frisch; ein Wert daraus kann gegen den Code veralten — tragbar, weil keine Schwelle und kein Ziel an ihm hängt |

**d) Werkzeug des Messlaufs:**

| Option | Pro | Contra |
|---|---|---|
| **D1 — Das Skript bleibt (gewählt)** | Zählt mit derselben Auswertung wie das Gate, die drei Spalten des Berichts sind vergleichbar; prüft `PASS` und Kopf der Messdateien aus `make test`, endet bei rotem Durchstich ohne Bericht; keine neuen Artefakte | Eigener Code zu pflegen; kein Bericht in HTML; der Haken, der den Agent an die Tasks der Durchstiche hängt, liegt in `openiam.stempel.gradle.kts` und `tools/repo/gradle.sh`, beide Eingang jeder Einheit: Jede Änderung am Messlauf dort lässt alle Einheiten von `make test` fahren |
| D2 — Gradle-Plugin `jacoco` mit `JacocoReport` und `org.jacoco.ant` an den Tasks der Durchstiche | Standard-Gradle; Bericht in HTML zum Lesen; nach [ADR-0100](0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 3 ohne neue ADR | Derselbe Haken in `build-logic` mit denselben Kosten wie D1; zweite Zählung neben der des Gates, gleiche Zahlen je Modul nicht zugesagt; zwei Artefakte mehr mit Prüfsumme und Herkunft; Prüfung der Messdateien aus `make test` und Vereinigung mit ihnen müssten daneben bleiben; ein Vergleich auf demselben Stand ist nicht gemacht |
| D3 — `org.jacoco.cli` für Zusammenführen und Bericht | Fertige Kommandos | Wie D2 eine zweite Zählung, dazu `report` und eine Bibliothek für Argumente; liest die Textform der Messdateien nach `SPEC-537` nicht |

**JDBC-Rand (Nr. 7, Nr. 8):**

| Option | Pro | Contra |
|---|---|---|
| J1 — Nichts tun: JDBC-Klassen zählen voll gegen 80 % | Keine Ausnahme, keine Lockerung | Unit-Tests gegen JDBC-Doubles prüfen Aufrufe und Spalten eines Treibers, den kein Test hat; das Ziel verlangt Fälle für Code, den allein der Durchstich wirklich prüft |
| J2 — Ganze Adapter-Module als Ausnahme wie `testkit` | Ein Eintrag je Modul, nichts zu bauen außer der Zulassung | Nimmt auch die Logik der Adapter aus, die mit Fakes testbar ist; eine große Lockerung für eine kleine Ursache |
| **J3 — Naht hinter schmalen Interfaces, Ausnahme je verzweigungsfreier JDBC-Klasse (gewählt)** | Die Logik zählt und wird getestet; ausgenommen ist nur, was ohne Datenbank nichts zu prüfen hat; die Regel „kein Zweig“ prüft die Auswertung selbst | Umbau der Adapter mit Durchstich an der Closure; Eintrag, Auswertung und Fall sind zu bauen; ein Zweig, den der Kotlin-Compiler für eine nullbare Spalte erzeugt, zwingt die Zuordnung in die Logik darüber |
| J4 — JDBC-Klassen mit Testcontainers in `make test` | Echte Prüfung ohne Ausnahme | Docker in `make gates`, gegen [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |

**Testquellen an der Slice-Closure (Nr. 9):**

| Option | Pro | Contra |
|---|---|---|
| T1 — Nichts tun: jede Änderung unter `src/test/` fährt die Durchstiche | Keine Ausnahme | Jeder Modul-Slice, der nur Unit-Tests und eine Untergrenze ändert, fährt drei Durchstiche, deren Ergebnis er nicht ändern kann |
| T2 — Ausnahme ohne Kante: `src/test/` ganz | Einfachste Regel | Die Signaturdatei, die der Durchstich liest, fiele mit heraus; eine künftige Kante bliebe unbemerkt |
| **T3 — Ausnahme mit benannter Kante und Gate (gewählt)** | Modul-Slices sparen den Lauf; was der Durchstich liest, bleibt Auslöser; ein Gate meldet eine neue Kante | Ein weiteres Gate mit Probe; Textprüfung mit Grenze |
| T4 — Auslöser aus dem Klassenpfad der Durchstiche ableiten (Gradle) | Genau | Braucht einen Gradle-Lauf in jedem Abgleich und ein Werkzeug, das ihn an der Closure auswertet; Ressourcen aus Kopien und Lesen über Pfade sieht der Klassenpfad nicht |

## Umfang der Ablösung

[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Accepted); alles Übrige gilt weiter, darunter
Nr. 1 für die drei Durchstich-Targets, Nr. 2, Nr. 3 b) und c), Nr. 3 a) bis auf die Liste der Dateien und Nr. 5:

| Stelle | Ausgang |
|---|---|
| Nr. 3, „dazu jedes spätere Target nach Nr. 1“, soweit es `make durchstich-abdeckung` trifft | abgelöst durch Nr. 4 hier: Messwerkzeug ohne Pflichtlauf |
| Nr. 4, „Messwerkzeug“, bisher allein `make skalierungsmessung` | ergänzt durch Nr. 4 hier: auch `make durchstich-abdeckung` |
| Nr. 3 a), „außer der Diff des Slice ändert allein Dateien unter `docs/`, `spec/`, `stempel/`, `.claude/` oder `.harness/` oder Markdown-Dateien“ | ergänzt durch Nr. 9 hier: auch Dateien unter `src/test/` eines Moduls außer denen, die ein Durchstich liest, und `tools/repo/coverage/untergrenzen.txt` |

[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) wird nicht abgelöst: Nr. 1 und Nr. 2
präzisieren Nr. 7, Nr. 4 und Nr. 6 präzisieren Nr. 9, ohne einem ihrer Sätze zu widersprechen. Nr. 8 dort verlangt
für jede weitere Ausnahme eine ADR; Nr. 8 hier ist sie.

## Konsequenzen

- Positiv: Ziel, Untergrenze und Bericht von `make coverage-check` messen eine Größe, in jedem `make gates`, ohne
  Docker. Der Abstand zum Ziel ist in jedem Lauf sichtbar.
- Positiv: Code-Closures fahren die Durchstiche einmal, nicht zweimal.
- Negativ, akzeptiert: 13 von 20 Modulen liegen unter dem Ziel, die Adapter und `blf-policy`, `blf-security`,
  `open-iam-identity` weit. Grund: Vorgabe des Operators; die Lücke ist historisch und wird mit Tests ohne
  Testumgebung geschlossen, die in jedem `make gates` laufen.
- Negativ, akzeptiert: Für Code, den die Durchstiche schon ausführen, entstehen Fälle ohne Testumgebung. Grund: Ein
  Durchstich zeigt einen Fehler erst mit Docker und an der Closure; ein Fall in `make test` zeigt ihn in jedem Lauf.
- Negativ, akzeptiert: Der Bericht des Messlaufs veraltet ohne festen Anlass. Grund: Kein Ziel und keine Schwelle
  hängt an ihm; wer ihn liest, fährt ihn auf dem Stand, den er braucht, und der Bericht nennt Commit und Zustand des
  Arbeitsbaums.
- Negativ, akzeptiert: `open-iam-api` liegt mit wie ohne Durchstiche unter dem Ziel (71,7 % gegen 71,9 %); für dieses
  Modul ändert a) nichts. Grund: Sein Code ist mit keinem Lauf erreicht; nur Fälle ohne Testumgebung decken ihn.
- Positiv: Modul-Slices, die nur Unit-Tests und Untergrenzen ändern, fahren an der Closure keine Durchstiche.
- Negativ: Die Adapter mit Durchstich bekommen eine Naht hinter Interfaces; jeder Slice dafür fährt die Durchstiche.
- Negativ, akzeptiert: Eine ausgenommene JDBC-Klasse zählt nicht gegen das Ziel, ihre Prüfung liegt allein beim
  Durchstich an der Closure. Grund: ohne Verzweigung hat sie ohne Datenbank nichts zu prüfen; die Regel „kein Zweig“
  hält die Auswertung, was darüber hinaus „nur Abfrage und Zuordnung“ heißt, der Reviewer.
- Negativ, akzeptiert: `make durchstich-kante-check` sieht Text, keinen Klassenpfad; ein zusammengesetzter Pfad oder
  ein Lesen über eine Umgebungsvariable fällt nicht auf. Grund: Eine Änderung, die eine solche Kante einführt, ändert
  Dateien auf dem Weg der Durchstiche und fährt deshalb selbst die Durchstiche; die Ausnahme nach Nr. 9 greift erst
  bei einer späteren Änderung der gelesenen Testquelle.
- Folgepflicht (Spezifikation, mit dieser ADR): `SPEC-538` nennt die Bezugsgröße; `SPEC-539` nennt, dass Ziel und
  Untergrenze dieselbe Größe messen; `SPEC-537` Anm. 8 Nr. 6 nennt den Exit 2 für eine Kennung, die keine gemessene
  Einheit des letzten `make test` ist, Nr. 9 die Beispiele; `SPEC-541` mit Anm. 10 legt `make durchstich-kante-check`
  fest; die Historie nennt es.
- Folgepflicht (Gate, mit dieser ADR): `make coverage-check` weist eine solche Herkunftszeile ab,
  `make coverage-fixtures` trägt den Fall; die Beschreibung des Gates unter `harness/sensors/` nennt den Zweig. Die
  Mechanik trägt [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 4 und Nr. 6 schon
  („je gemessener Einheit“); hier wird sie gehalten, nicht neu entschieden.
- Folgepflicht (mit dieser ADR): Die Beschreibung von `make durchstich-abdeckung` unter `harness/sensors/` und seine
  Zeile in `harness/README.md` §Sensors nennen diese ADR als Bindung für die Einordnung.
- Folgepflicht (mit dieser ADR): `make durchstich-kante-check` mit Probe in `make gates`, Zeile in
  `harness/README.md` §Sensors. Die Träger von Nr. 3 a), `.claude/commands/implement-slice.md` Schritt 18 und
  `.claude/agents/verifier.md`, nennen die Ausnahme nach Nr. 9; `.claude/commands/close-welle.md` bleibt, Nr. 3 b)
  ändert sich nicht.
- Folgepflicht (erster Slice, der eine JDBC-Klasse ausnimmt): Eintrag in der Konfiguration, Auswertung je Klasse samt
  Exit 2 nach Nr. 8, Fälle in `make coverage-fixtures`, Festlegung in `SPEC-537` und `SPEC-539`.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| JaCoCo-Auswertung der Messdateien aus `make test` | Hält Nr. 1 und Nr. 2: nimmt eine Herkunftszeile nur an, wenn ihre Kennung eine Einheit des letzten `make test` ist (`build/stempel/einheiten`) und gemessen nach [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 4 (`test-<Projekt>-jdk<z>`, `<z>` das Übersetzungsziel; entschieden von `tools/repo/stempel.sh gemessen`, derselben Funktion, die die Messdateien ablegt), sonst Exit 2 — auch für die Messdatei eines Durchstichs; prüft je Modul die Untergrenze nach `SPEC-539` (darunter Exit 1) und nennt den Abstand zum Ziel nach `SPEC-538` auf derselben Zählung | `make coverage-check` |
| Fixture-Satz `fixtures-coverage-check` | Mit eigener Liste der Einheiten und eigener Zieldatei: neben der gemessenen Einheit eine Herkunftszeile mit passendem Kopf unter `durchstich`, `test-gibtsnicht-jdk21`, `test-durchstich-jdk21`, ohne Präfix, mit Anhang, mit falschem JDK, mit dem Standard statt des Ziels je Projekt, als Fixture-Satz, je Exit 2; das Ziel je Projekt Exit 0; Zieldatei ohne Standard, fehlende Zieldatei, fehlende Liste je Exit 2 | `make coverage-fixtures` |
| Kante der Durchstiche | Hält Nr. 9: Eine Fundstelle von `src/test`, `testFixtures` oder dem Quellsatz `test` auf dem Weg der Durchstiche außer den erlaubten ist Exit 1; eine fehlende erlaubte Exit 2; die Probe in Wegwerf-Bäumen läuft vorher | `make durchstich-kante-check` |
| JaCoCo-Auswertung, ausgenommene Klasse (Soll, gebaut mit dem ersten Eintrag) | Hält Nr. 8: Eine ausgenommene Klasse mit einem Zweig, ein Eintrag ohne übersetzte Klasse oder in einem anderen Modul als den drei aus Nr. 7 ist Exit 2 | `make coverage-check` |
| Stempel-Prüfung nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Hält „nie gestempelt“ aus Nr. 4: ein Stempel für eine Prüfung, die nie gestempelt wird, macht sie rot | `make stempel-check` |
| d-check `pinsync` | Die Untergrenzen in Spezifikation und Konfiguration des Gates sind gleich | `make docs-check` |
| Grenze, kein Gate | Dass eine ausgenommene Klasse über „kein Zweig“ hinaus nur Abfrage und Zuordnung trägt; dass ein Slice das Ziel nicht mit einem Wert aus dem Bericht des Messlaufs belegt, dass ein Slice Fälle ohne Testumgebung schreibt statt auf Durchstiche zu verweisen, und dass die Closure die drei Targets nach Nr. 5 fährt: Review, Verifikation und Trigger-Audit der Welle-Closure | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Abdeckung der Festlegungen durch Tests gemessen wird und für ein Modul zeigt, dass seine Festlegungen allein die
  Durchstiche prüfen — dann ist zu entscheiden, ob für dieses Modul die Ausführung durch Durchstiche zählt;
- ein Modul das Ziel an `make test` nur mit Fällen erreichen kann, die eine Testumgebung nachbauen (Messgröße: ein
  Modul, für das zwei Slices nacheinander in ihrer Closure-Notiz festhalten, dass sie keine Fälle ohne Testumgebung
  fanden);
- ein Slice oder eine Welle-Closure den Bericht des Messlaufs als Beleg verlangt — dann hat er einen Anlass, und
  Nr. 4 trägt nicht mehr;
- ein CI-Runner mit Docker und Netz hinzukommt, oder die drei Durchstich-Targets zusammen unter 10 s laufen
  (dieselben Trigger wie [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md));
- [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) in Nr. 3, Nr. 7 oder Nr. 9 abgelöst
  wird oder `Deprecated` wird;
- [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) in Nr. 3 oder Nr. 4 abgelöst wird oder
  `Deprecated` wird — dann tragen Nr. 4, Nr. 5 und Nr. 9 hier nicht mehr;
- ein Durchstich an einer Welle-Closure bricht wegen einer Änderung unter `src/test/`, die eine Slice-Closure nach
  Nr. 9 ohne Durchstich abschloss (ein Fall) — dann trägt die Kante nicht;
- mehr als zehn JDBC-Klassen ausgenommen sind oder eine ausgenommene Klasse mehr als 50 Zeilen hat — dann ist die
  Naht nicht mehr dünn.

## Belege

Keine eigenen. Die Werte im Kontext stammen aus dem ersten Bericht von `make durchstich-abdeckung`,
[`belege/0099/durchstiche/`](belege/0099/durchstiche/README.md) bei den Belegen der
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md). Nicht
gemessen: ein Vergleich von D1 und D2 auf demselben Stand (Zahlen je Modul, Laufzeit), JDK 25, Streuung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-10 | Proposed | slice-328 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
