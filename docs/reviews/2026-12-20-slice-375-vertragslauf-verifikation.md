# Verifikation des Policy-Vertragslaufs in slice-375

**Prüfstand** `07fc256fa` . **Rolle** Verifier, GPT-6, 2026-12-20. Prüfgrundlagen sind die DoD des Slice, SPEC-382
Nr. 1 und 8, SPEC-384 Nr. 2 d) und 6, [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) sowie die Berichte zu
F-2 und K-1/K-2. Quellprüfung im isolierten Checkout. Die Laufbelege stammen aus dem Arbeitsbaum des Implementers.

## Registrierung und Ergebnis

`PolicyContract.run` fügt die vollständigen Listen von `PolicyEntryCases` , `PolicyShapeCases` und
`PolicyIsolationCases` zusammen. Für jede Kennung entsteht eine neue Testumgebung. Die Ergebniszeilen des
Testkit-Berichts und die im JUnit-Lauf bestätigte Soll-Liste stimmen überein. Registriert sind POL-CT-01 bis -05, -07
bis -19, -24, -25 sowie ISO-01 und ISO-03. §3 benennt die separaten Träger für POL-CT-06, -20 und -21 bis -23.

| JDK | `memory` | `blf-policy` | Beleg |
|---|---:|---:|---|
| 21 | 22 PASS | 22 PASS | `ContractGateTest` im JUnit-Bericht von `test`, Katalogabgleich und `assertPassed` über alle Outcomes |
| 25 | 22 PASS | 22 PASS | Dieselben Assertions im JUnit-Bericht von `testJdk25` |

Der JSON-Bericht von `blf-testing` führt für jeden Adapter genau 22 einzelne Fallkennungen, alle mit `ergebnis=PASS`
und ohne Teilvermerk. Beide JUnit-Berichte enthalten je zwölf bestandene Tests in `ContractGateTest` , ohne
Auslassungen. Der JSON-Bericht ist ein zusammengeführter Nachweis, die beiden JDK-Ergebnisse sind durch die jeweils
ausgeführten Assertions belegt.

## Weg durch die ausgelieferte Policy

`ModelContractWorld.subject` übergibt zwei Instanzen von `TenantModelPolicy` . Die Fixture übersetzt die Eingaben in
Modellregeln, ruft `checkCandidate` auf und stellt Schema, Objekte, Relationen und einen gemeinsamen
mandantenbezogenen Modellbestand bereit. Die Anfragen an beide Instanzen durchlaufen die Policy.
`PolicyFindFailureControl` und `PolicyModelPlacement` sind gebunden, sodass auch die Ausfall- und Modellstand-Zweige
ausgeführt werden. Im Installationsfall prüft der Aufbau die konkrete Ablehnung von `tenant.manage` im
Modellcompiler. Die Installationsergebnisse fragt der Fall danach bei `decideInstallation` ab. `POL-CT-17` und
`POL-CT-18` verwenden gültige Prozesskennungen und explizite Attributfragen. Der separate Fall in `ModellKatalogTest`
prüft die Produktionsbindung der Modelllöschung einschließlich Mandantengrenze, Sequenzschutz, erneuter Einreichung
und Freigabe zur Aktivierung.

## Rot- und Grünbelege

- K-1 ist anhand der Rohprotokolle bestätigt. Vor der Korrektur scheiterte auf beiden JDKs jeweils
  `ModellKatalogTest` an der Einreichung in Zeile 68 mit `BlfException` . Nach der Korrektur führt der JUnit-Bericht
  denselben Fall auf beiden JDKs erfolgreich, und beide Testeinheiten melden einen ausgeführten PASS-Lauf. Die
  Nachschau dokumentiert die Fehlerkennung `ACCESS_DENIED` am Vorzustand. Die Produktionsabfrage prüft nun den
  aktiven Stand, der Tombstone allein löst die Autorisierungsfrage nicht aus. K-2 ist im Quelltext korrigiert.
- Für den ersten F-2-Rotlauf nennt §3 sieben betroffene Kennungen auf beiden JDKs. Die damals erzeugten
  Einzelberichte wurden vom Folgelauf ersetzt. Die sieben individuellen Rot-Ergebnisse sind als Beobachtung des
  Implementers dokumentiert. Die grünen Ergebnisse des vollständigen Katalogs und der separate Rot-Grün-Wechsel für
  K-1 sind unabhängig anhand der erhaltenen Belege bestätigt.

## Abgleich der Vorbefunde

V-1 und V-2 sind für ihren Gegenstand erledigt. §1, §3 und §8 berücksichtigen die Architect-Änderung und die
Engine-Arbeiten. Sensor-Index und Beschreibungen von `make test` und `make contract-test` enthalten den erweiterten
Umfang. Die ursprüngliche F-2-Folgepflicht ist im Slice durch den registrierten Läufer erfüllt.

V-3 und V-4 bleiben am geprüften Commit offen. `e02556fcc` enthält die neu erzeugten Integrationsstempel vor den
späteren Produktänderungen. Auf dem erweiterten Stand läuft die Integration erneut. Die Matrix nach dem letzten
Merge, die gültigen Stempel am Lieferstand und die Gates sind an der Closure nachzutragen.

**Verdikt.** Die Erweiterung um den vollständigen vorhandenen Policy-Katalog ist fachlich bestätigt. Ein offener
Codebefund aus der Verifikation des Läufers besteht nicht. Die abschließende DoD-Bestätigung einschließlich V-3 und
V-4 erfordert die Lieferbelege.

