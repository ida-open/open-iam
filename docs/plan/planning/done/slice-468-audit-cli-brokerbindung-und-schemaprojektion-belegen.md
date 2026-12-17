# Slice slice-468: Audit-Einstieg, Brokerbau und Herkunftsprojektion belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-429` Nr. 5 d) und e) und Nr. 9 (Rahmen der Brokeranfrage),
`SPEC-256` Nr. 2 c) (neutrale Schemadeklaration) · `SPEC-538` · `SPEC-539` · `SPEC-542` Anm. 10 Nr. 6 und 7.
Die Audit-CLI-Grenze steht in der [Betreiberanleitung](../../../../docs/referenzanwendung/audit-pruefung.md).

**Verantwortlich:** Codex · Zweig: `slice-468`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Fünf reguläre Unit-Fälle belegen den Start der Audit-CLI bis zum ersten Verbindungsbezug, die erste
Brokeranfrage beim Bau der Basiskomposition und die neutrale Herkunftsprojektion aus Legacy-Ressource
oder expliziter Modelldatei. Der gemeinsame Stand folgt auf
[Slice 467](../done/slice-467-audit-aufbau-und-gebundenen-migrationsablauf-belegen.md). Das Modulziel bleibt bei
[80 % in Welle 011 §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).

Die Standardaufrufe der Audit-CLI und der Schema-CLI binden Umgebung, JDBC und Ausgabe an interne
Funktionen. Die Funktionsparameter dienen der Unit-Prüfung. Die öffentliche Oberfläche ist auf die vorhandenen
Optionen und Standardaufrufe begrenzt. Audit-Kettenprüfung und Prozessstatus 0/1/2, produktive Brokerwirkung
sowie physischer Katalog, Migration und SQL-Wirkung behalten ihre nativen Träger aus §3. Die Herkunftsprojektion
endet an den neutralen Dateien im Zielverzeichnis.

## 2. Definition of Done

- [x] Audit-CLI · Fehlende oder leere Pflichtwerte und ein ungültiges oder zu langes Signierintervall melden vor
      jeder Verbindungsanforderung Status 2 und genau ein JSON-Objekt mit `result=NOT_EXECUTED` und `scope=run`.
      Mit Vorgabe oder gültigem explizitem Intervall erreicht ein Verbindungsfehler denselben Ausgang nach genau
      einer Anforderung der gebundenen JDBC-URL.
- [x] Brokerbau · Die Basiskomposition fordert die Prüfung schon beim Aufbau an. Calculation allein und mit
      Broker-Prozessrolle liefern jeweils die erwarteten Abonnementnamen und Ereignismengen. Beide Rollenvarianten
      laufen mit `REQUIRED` und `DEVIATION`. Die Dauerhaftigkeit geht als eigener Wert in die Anfrage ein.
      `verifyCalculationBroker()` liefert das gespeicherte `VERIFIED` bei weiterhin genau einer Anfrage.
- [x] Herkunftsprojektion · Ohne Pfadangabe oder mit Leerraum gilt die Legacy-Ressource, bei gesetzter Angabe
      die echte Modelldatei. `source.yaml` und `target.yaml` zeigen die erwarteten Historientabellen, ihre
      Primärschlüssel und die geparsten Spalten. Im Ziel ergänzt allein die JSON-Spalte `provenance` den Spaltensatz.
- [x] `make test` belegt die fünf Fälle auf JDK 21 und 25. `make coverage-check` und `make spec-abdeckung`
      liefern Messbericht und Matrix. Sensorindex und Beschreibung nennen die beobachteten Grenzen. Der
      zusammengeführte Stand entscheidet die Fortschreibung der Untergrenze nach `SPEC-539`.
- [x] `make gates` und der Stempelabgleich sind für den Lieferstand belegt. Bei fehlenden oder ungültigen
      Integrations- oder Generatorstempeln fährt `make integration-test` nach bestehender Bindung.
      Stempel stammen aus den jeweiligen gültigen Läufen.
- [x] Der Diff unter `referenzanwendung/` löst Slice-E2E aus. `make e2e-embedded` und
      `make keycloak-e2e-embedded` laufen je einmal und nacheinander nach dem letzten Merge von `main` in den
      Zweig und vor dem Merge nach `main`. §7 nennt je Target den Laufstand, Exit 0 und die konkreten Berichte.
      Weitere Eingangsänderungen lösen die Wiederholung nach `SPEC-542` aus.
- [x] Reviewer und Verifier prüfen in getrennten Kontexten und verankern ihre Berichte in `docs/reviews/`.
      Der Lerneintrag, die Registersichtung und ein belegter Ausgang je Risiko stehen in §7.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Die sechs technischen Dateien liegen unter
`referenzanwendung/src/{main,test}/kotlin/io/github/pt9912/openiam/referenzanwendung/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/main/` · `AuditChainVerification.kt` | update | Der Standardaufruf delegiert an die intern bindbare Umgebung, JDBC-Verbindung und Ausgabe. |
| `src/test/` · `AuditCliStartTest.kt` | neu | Drei Fälle zu Pflichtwerten, Intervall und Ausfall beim ersten Verbindungsbezug nach Betreiberanleitung. |
| `src/test/` · `KompositionsStartTest.kt` | update | Brokerprüfung beim Bau und bereits gespeicherter Prüfwert (`SPEC-429` Nr. 5 d) und e), Nr. 9). |
| `src/test/` · `ReferenceBrokerReceptionTest.kt` | update | Wiederverwendung des Publisher-Testdoubles und Observers im Testquellsatz. |
| `src/main/` · `Referenzschema.kt` | update | Intern gebundene Auswahl und Projektion der vorhandenen Legacy-Ressource oder Modelldatei. |
| `src/test/` · `ReferenzschemaOfflineProfileTest.kt` | update | Dateiauswahl und geparste neutrale Herkunftsstruktur (`SPEC-256` Nr. 2 c), Projektionsanteil). |
| `harness/README.md` §Sensors, `make test`, und `harness/sensors/test.md` §Testbindung der Referenzkomposition | update | Fallgrenzen und Sensorbindung erfassen. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel aus gültigen Läufen. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | bei bestätigter Anhebung | Sperrklinke sowie `SPEC-539` und Historie. |
| Wellenplan und Roadmap | bei Anlage bzw. Closure | Reihenfolge, Messstand und Zielrest verankern. |
| `docs/reviews/` und Beobachtungs-Register | ergänzen | Getrennte Berichte und fällige Evidence. |

### Satz- und Zustandsmatrix

| Eingang und Gegenstand | Orakel der neuen regulären Fälle | Tragende Stelle oder Grenze |
|---|---|---|
| Audit-Pflichtwerte · JDBC-URL, Installationskennung, Pfad des Schlüsselbestands | Für jeden Wert fehlen und Leerraum. Die abweisende Verbindungsprobe bleibt unaufgerufen. Status 2 und genau ein geparstes Lauf-JSON. | Betreiberanleitung. |
| Audit-Intervall · Falsches Format und `PT25H` | Derselbe Befund vor Verbindungsbezug. | Intervallgrenze der Betreiberanleitung. |
| Audit-Intervall · Vorgabe ohne Variable und gültiges `PT12H` | Für beide Stände genau eine Anfrage mit der gebundenen JDBC-URL. Die abweisende Probe führt zu Status 2 und dem Lauf-JSON. | Terminaler CLI-Ausgang. Den gestarteten Operatorprozess und die erfolgreichen bzw. fachlich befundeten Läufe trägt `AuditVerifierDurchstichTest`. |
| Broker · `recalculation` allein oder mit `process`, überkreuzt mit `REQUIRED` und `DEVIATION` | Eine Anfrage schon beim Bau. Je Rolle der aus Installationskennung und Rolle gebildete Name. Calculation erhält `ObjectChanged.v2` und `RelationChanged.v2`, Prozess zusätzlich `RoleAssignmentChanged.v1`. Vergleich als Mengen und mit Anzahl der Abonnements. | `SPEC-429` Nr. 5 d) und e), gebundene Rollen und Namen. |
| Broker · Gespeichertes `VERIFIED` | Anfrage enthält die gewählte Dauerhaftigkeit. Nach dem Aufruf von `verifyCalculationBroker()` weiterhin genau eine Anfrage und `VERIFIED`, ohne entliehene DB-Verbindung. | `SPEC-429` Nr. 9, Anfrage und gespeicherter Erfolg. Broker-Ausfälle, Wiederprüfung, Adapterkonfiguration und echte Dauerhaftigkeitswirkung tragen die vorhandenen Produkt- und Vertragsfälle. |
| Herkunftsprojektion · Fehlender Pfad, Leerraum, reale Modelldatei | Legacy-Historien für `account`, `identity`, `role`, Modellhistorie für `blf_messperson`. Auf beiden Seiten dieselben Tabellen und `[tenant_id, id, version]`. Quelle aus genau diesen drei Spalten, Ziel mit unveränderten Quellspalten und `provenance: {type: json}`. Fehlende und leere Angabe erzeugen dasselbe Dateipaar. | Neutraler Ausschnitt aus `SPEC-256` Nr. 2 c). `ObjectVersionProvenancePostgresTest` und `RegistryTextUpgradeDurchstichTest` tragen Installation, Katalog und Bestand. |

Im gemessenen Diff führt allein der Brokerbau einen neuen `@spec`-Tag (`SPEC-429` Nr. 5 d) und e), Nr. 9).
Seine Reichweite endet an Anfrage, gebundenen Rollen und gespeichertem Erfolg. `ProzessBrokerDurchstichTest`
führt die rollenbezogene Aufnahme mit Probe-Broker und PostgreSQL aus. Die vorhandenen Broker-Adapterverträge
tragen den realen Broker. Für vollständige Auditprüfung und SQL-Wirkung gelten die oben genannten Pflichtträger.

Der Reviewer vergleicht den Audit-Standardpfad mit `System.getenv`, `DriverManager.getConnection`, Ausgabe und
Prozessstatus. Er prüft die vom Standardprofil aufgerufene Herkunftsprojektion, insbesondere die bestehende
Auswertungsreihenfolge Schema lesen, Zielpfad bestimmen, projizieren. Er hält die Reichweite des Broker-Tags
gegen die vier Kombinationsfälle. Der Verifier kann in einer getrennten Kopie je Orakel einen abweichenden
Testwert einsetzen, etwa eine falsche Status-/JSON-Erwartung, eine ausgetauschte Rolle oder Dauerhaftigkeit und
eine zusätzliche erwartete Projektionsspalte. §7 nennt für die tatsächlich gefahrenen Proben Soll, Ist und Stand.

### Vorabmessung und Zielrest

| Stand | Gedeckte Unit-Zeilen | Untergrenze beim Lauf | Rest bis 80 % |
|---|---:|---:|---:|
| Veröffentlichtes GitHub-`main` `d78025267`, technisch gemessen auf `3cd881b1e` | 899/1.209 (74,3 %) | 70 % | 69 |
| Isolierter kombinierter Vorablauf auf `3cd881b1e` mit dem reviewgeschärften `versuchsquellen.diff` | 924/1.212 (76,2 %) | 70 % | 46 |

`make coverage-check spec-abdeckung` endete im Vorablauf am 16.12.2026 um 13:25:28 MEZ mit Exit 0.
`basis.tsv`, `unit-ende.tsv`, `unit.log` und `versuchsquellen.diff` liegen im ignorierten Messbelegordner
`referenz-einstiege-messung-3cd881b1e`. Der Lauf weist bestandene Unit-Tasks für JDK 21 und 25,
447/749 Zweige sowie 2.348 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und 0 Befunde aus.
Die fünf regulären Fälle in sechs Dateien sind im Diff an `@Test` und den Dateiabschnitten abzählbar.
Gegenüber dem Ausgang steigt der Zähler um 25 und der Nenner um 3. Für 80 % sind mindestens 970 gedeckte
Zeilen erforderlich. Der Zielrest sinkt netto um 23 Zeilen auf 46. Die Sperrklinke aus diesem Messwert ergibt
75 %. §7 übernimmt den Messwert und die fällige Fortschreibung aus dem gültigen Lieferlauf.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 467](../done/slice-467-audit-aufbau-und-gebundenen-migrationsablauf-belegen.md)
liegt auf veröffentlichtem `main` in `done/`. Der nächste Modulplatz nach
[Welle 011 §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. §3 hält den technischen Ausgang und
seinen Bezug zum veröffentlichten Stand fest. Der Pfadabgleich umfasst die sechs Quelldateien und die
wellenweit gemeinsam erzeugten Nachweise.

**Rückführungen**

- `in-progress` → `next`, falls einer der Lieferpunkte eine öffentliche Testoption oder eine Änderung des
  Betreibervertrags verlangt.
- `in-progress` → `open`, falls der Modulplatz oder ein gemeinsamer Schreibpfad belegt wird oder der
  veröffentlichte technische Ausgang nicht mit der §3-Messbasis abgeglichen werden kann.

## 5. Closure-Trigger

Die drei Lieferpunkte sind am zusammengeführten Stand mit regulären Unit-Fällen, Messwert, Matrix und
Stempeln belegt. Reviewer- und Verifierberichte, Vollgate und beide E2E-Quittungen sind verankert.
§7 nennt insbesondere die Berichte für `AuditVerifierDurchstichTest`, `ProzessBrokerDurchstichTest`,
`RegistryTextUpgradeDurchstichTest` und `ObjectVersionProvenancePostgresTest` aus dem gültigen Lauf.
Der Lieferstand hält die fällige Untergrenze und den Zielrest bis 80 % fest. Der Steering-Loop-Eintrag,
die Registersichtung und die Risikoausgänge liegen vor.

## 6. Risiken und offene Punkte

- Die interne Bindung ändert die Reihenfolge der Konfigurations- oder Ressourcenprüfung der Standardaufrufe.
  Review und E2E lesen den tatsächlichen Einstieg und die Prüfausgänge gegen §3. **Ausgang** · bei Closure eintragen.
- Der Broker-Tag beansprucht Adapterwirkung oder die Projektionsprobe fixiert unbelegte Formatdetails.
  Reviewer und Verifier ziehen die Grenze aus der Satzmatrix und verwenden die vorhandenen Pflichtträger.
  **Ausgang** · bei Closure eintragen.
- Der zusammengeführte Stand weicht beim Zähler oder Nenner ab. `make coverage-check` bestimmt die fällige
  Sperrklinke und den Zielrest neu. **Ausgang** · bei Closure mit Messstand festhalten.

## 7. Closure-Notiz

**Lieferung.** Drei Audit-CLI-Fälle beobachten an der intern gebundenen Umgebung den Ausgang bei fehlender oder
leerer Konfiguration, ungültigem Signierintervall und erstem Verbindungsfehler. Der erwartete Ausgang ist Status 2
mit genau einem geparsten Laufobjekt `result=NOT_EXECUTED`, `scope=run`. Der Brokerfall liest die Erstanfrage direkt
nach dem Bau. Je Rollenvariante prüft er beide Dauerhaftigkeitswerte, Abonnementnamen und Ereignismengen. Der
Folgeaufruf liefert das gespeicherte `VERIFIED` bei genau einer Anfrage. Die neutrale Herkunftsprojektion belegt
Legacy-Ressource und explizite Modelldatei über Historientabellen, Primärschlüssel und geparste Spalten.
Der Standardpfad der Audit-CLI bindet weiterhin Systemumgebung, JDBC, Standardausgabe und Prozess-Exit.
Beim Herkunftsprofil folgt die Bildung des Zielpfads auf die Auswahl und das Lesen des Quellschemas.

**Messung.** Veröffentlichte Anspruchsbasis `fc11a4a09`. Der technische Kandidat
`7a94687d6943e8e7ec9baca0efbb83e8b4816de0` übernimmt Matrix und echte Stempel des regulären Unit-Laufs
auf `f28751a9e84b5178a6fae9ddcb95953420f06da2` bei unveränderten Quell- und Testdateien. Der Lauf endete
am 16.12.2026 um 13:33:46 MEZ mit Exit 0 (`technik-unit-ende.tsv`). Die fünf neuen Fälle bestanden je JDK 21
und 25. `technik-unit.log` belegt 924/1.212 Zeilen (76,2 %), 447/749 Zweige, die Untergrenze von 75 % und die
Matrix mit 2.348 Fällen mit Kennung, 504 Festlegungen ohne Nachweis und 0 Befunden. Gegenüber dem über
`d78025267` veröffentlichten Messstand `3cd881b1e` steigen der Zähler um 25 und der Nenner um 3. Für das
[80-%-Ziel](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt) sind 970 gedeckte Zeilen nötig.
Der Rest sinkt netto um 23 auf 46 Zeilen. `SPEC-539`, Spezifikationshistorie und Gate-Konfiguration führen
75 % für die Referenzanwendung.

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-468-abschluss-review.md) · F-1, F-2 und F-3 auf `7a94687d6`
  geschlossen. Die Korrektur der Brokerorakel floss vor dem offiziellen Unit-Lauf ein. Der Plan begrenzt das
  Projektionsorakel auf die geparsten Tabellen, Schlüssel und Spaltensätze.
- [Unabhängige Verifikation](../../../reviews/2026-12-16-slice-468-abschluss-verifikation.md)
  · technische DoD auf `7a94687d6` bestätigt.
- `make gates` auf `7a94687d6` endete um 13:38:36 MEZ mit Exit 0 (`technik-gates-ende.tsv`).
  `technik-gates.log` bestätigt, dass Selbstprobe und Stempel gültig sind.
- Lieferstand und Gate-Prüfmarker · Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.
- Validator n/a. Die Lieferung belegt bestehende Einstiege mit internen Prüfnähten und regulären Anfangsorakeln.

| E2E-Target | Commit und Exit | Native Prüfberichte |
|---|---|---|
| `make e2e-embedded` | Exit 0 auf `7a94687d6` um 13:46:09 MEZ | 172 bestandene Fälle |
| `make keycloak-e2e-embedded` | Exit 0 auf `7a94687d6` um 13:48:54 MEZ | 12 Keycloak-Fälle und 1 ganzer Weg bestanden |

Die nativen Berichte aus `durchstichTest` tragen Ausführung und Fallzahlen. Auflösbare Laufbelege sind
`e2e-exits.tsv`, die drei `*-lauf.tsv`, `e2e-junit.tsv` und `e2e-einstiege-junit.tsv` des gültigen Zweigstands.

- `e2e-AuditVerifierDurchstichTest.xml` · `7a94687d6`, 3 bestanden. Operatorprozess und Auditprüfung.
- `e2e-ProzessBrokerDurchstichTest.xml` · `7a94687d6`, 2 bestanden. Rollenbezogene Aufnahme mit
  Probe-Broker und PostgreSQL. Die Adaptervertragsfälle tragen die Prüfung am realen Broker.
- `e2e-RegistryTextUpgradeDurchstichTest.xml` · `7a94687d6`, 1 bestanden. Katalog und Installation.
- `e2e-ObjectVersionProvenancePostgresTest.xml` · `7a94687d6`, 3 bestanden. Herkunft am JDBC-Pfad.

### Gegenproben

`orakel-testquellunterschied.diff` hält drei Änderungen ausschließlich im Testquellsatz der isolierten Kopie
von `7a94687d6` fest. `make test` endete um 13:38:22 MEZ mit dem erwarteten Exit 2 (`orakel-ende.tsv`).
Je JDK schlugen genau die drei Gegenproben fehl. Grundlage sind `orakel-test.log` und die JUnit-Berichte
unter `referenzanwendung/build/test-results/{test,testJdk25}/` der isolierten Kopie.

| Orakel | Abweichung im Unit-Test | Erwartete rote Assertion | Beobachtung auf JDK 21 und 25 |
|---|---|---|---|
| Audit-Laufmeldung | Falscher Status `OK` im zu prüfenden JSON-Testwert. | Der geparste `result`-Wert weicht von `NOT_EXECUTED` ab. | `AuditCliStartTest` rot. Das gelesene Laufobjekt enthält `result=OK`. |
| Broker-Ereignismenge | `RelationChanged.v2` aus der Soll-Menge der Test-Erwartung entfernt. | Der Rollen-/Mengenvergleich findet den abweichenden Satz. | `KompositionsStartTest` rot. Die Anfrage enthält weiterhin `RelationChanged.v2`. |
| Explizite Herkunftsprojektion | Der Testaufruf wählt Legacy statt der Modell-Datei. | Die tatsächlich gelesenen Historientabellen weichen von der Messpersonen-Historie ab. | `ReferenzschemaOfflineProfileTest` rot. Die drei Legacy-Historien werden gelesen. |

### Risikoausgänge zu §6

- **Abweichung bei Standardaufruf oder Reihenfolge · entfallen.** Das statische Review
  bestätigt Binde- und Auswertungsreihenfolge. Alle vier nativen Klassen auf `7a94687d6` bestanden.
- **Überdehnter Broker-Tag oder Formatbindung · entfallen.** Das Review bestätigt Grenze
  und Korrekturen von F-1 bis F-3. Die Gegenproben trafen je JDK die erwarteten Assertions.
- **Abweichender Zähler oder Nenner · entfallen.** Der reguläre Stand ergibt 75 % Untergrenze
  und 46 Zeilen Rest. Vollgate auf `7a94687d6` bestätigt 924/1.212 und 75 %.

### Steering-Loop und Beobachtungs-Register

Ein Konstruktor-Orakel liest die erste Adapteranfrage vor dem eigenen Folgeaufruf. Bei unabhängigen Eingängen
vergleicht es jedes Paar aus gebundener Rolle und Dauerhaftigkeit. Es vergleicht die Ereignisse nach Menge und
hält die Abonnementanzahl separat fest. Das Projektionsorakel benennt nur die gelesene Tabellenstruktur.
Die einheitliche Ausgabe der beiden Legacy-Varianten hat einen eigenen Bytevergleich.

- [F-1 · Reichweite des Broker-Tags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-468.md)
- F-2 · [Werte](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-468.md)
- F-3 · [Projektionsumfang](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/evidence/slice-468.md)

**Weitere Arbeit.** Welle 011 §3 trägt den gemessenen Rest von 46 Zeilen bis 80 % und prüft die drei Paarungen.
Die ausstehenden Unit-Pfade für Rollenauflösung, Modell- und Zielprojektion sowie Worker-Konfiguration
liegen in `Basiskomposition.kt`. Für die Laufzeitpfade tragen die bestehenden Policy- und Worker-Tests
sowie die nativen Durchstiche den jeweiligen Nachweis.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die sechs Dateien gehören zum selben Modul und dieselben regulären Prüfläufe tragen den Schnitt.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (31 Evidence-Dateien bei Sichtung). Der neue Broker-Tag trägt nur seine beobachtete Reichweite.
[Fall schreibt das Ist fest](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/state.md)
ist verkörpert (19 Evidence-Dateien bei Sichtung) und für Vergleichsreihenfolgen einschlägig. Rollenwerte und
Schemafelder werden als Mengen bzw. geparste Werte geprüft. Die Reihenfolge der Primärschlüssel folgt der
deklarierten Schlüsselform. Etwaige neue Evidence wird in §7 verankert.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.
