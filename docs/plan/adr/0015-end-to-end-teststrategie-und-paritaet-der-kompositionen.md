# ADR-0015: End-to-End-Teststrategie und Parität der Kompositionen

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-038`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-039`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-040`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung),
[`SPEC-083`](../../../spec/spezifikation.md#spec-083--e2e-szenarioformat),
[`SPEC-084`](../../../spec/spezifikation.md#spec-084--e2e-runner-und-orakel),
[`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog),
[`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix),
[`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery),
[`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes),
[`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag),
[`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme),
[`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-176`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-177`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)

## Kontext

[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises)
verlangt, vollständige generische Abläufe vom öffentlichen Driving Port bis zu Objektzustand, Audit, Outbox, Prozess
und simuliertem Zielsystem mit denselben fachlichen Szenariodefinitionen für die Basiskomposition und jede weitere
Komposition des Nachweises zu prüfen.
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) fordert identische
normalisierte Ergebnisse gemeinsamer Fixtures, isolierte und reproduzierbare Läufe und die Zuordnung zu Commit und
Artefakt-Digest, [`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)
Assertions über API-Antworten hinaus mit begrenztem Polling statt fixer Sleeps,
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
Pflichtfälle für Regelpaket-Freigabe, Snapshot-Pinning, Crash und Wiederanlauf, Idempotenz, Konkurrenz, unberechtigte
Zugriffe, Audit und Secret-Redaction. Die Parität selbst fordern
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)
und [`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität): gleiche kanonische
Ergebnisse nach Abschluss aller Aufträge bei zulässig abweichender Zustellung, Latenz und Reihenfolge. Die Komposition
bildet die Anwendung, nicht das Framework: Der Nachweis des Frameworks bildet die Basiskomposition in jedem Release
(alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und optional eine weitere Komposition ([Zweck und
Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)); für jede weitere Komposition, die der
Nachweis bildet, sind Parität und End-to-End-Tests Release-Gate. Der Framework-Kern bleibt IAM-unabhängig
([ADR-0008](./0008-generischer-framework-kern.md)); der Szenariokatalog setzt keine IAM-Fachobjekte voraus
([`SPEC-083`](../../../spec/spezifikation.md#spec-083--e2e-szenarioformat)).

Eine Installation führt mehrere Mandanten in gemeinsamen Tabellen
([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)), `E2E-010` prüft die Mandantentrennung
([`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e));
das Deadline-Budget und das Polling führen [`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten) und
[`SPEC-176`](../../../spec/spezifikation.md#3-defaults-und-konstanten), die Referenzprodukte der Harnesses
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung).
Die Spezifikation legt Szenarioformat ([`SPEC-083`](../../../spec/spezifikation.md#spec-083--e2e-szenarioformat)),
Runner ([`SPEC-084`](../../../spec/spezifikation.md#spec-084--e2e-runner-und-orakel)), Katalog
([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)), Testumgebung
([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix)), Fault Injection
([`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)), CI-Stufen
([`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes)), Report
([`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag)), Abgrenzung
([`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme)) und Ergebnisstatus
([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus)) fest; Entscheidungsdruck
ist der Zuschnitt von Fixtures, Runner und Orakel, der eine Fachsemantik für jede Komposition prüft, ohne
Infrastrukturunterschiede zu verdecken.

## Entscheidung

Wir wählen **einen versionierten, generischen E2E-Szenariokatalog mit gemeinsamen Fixtures, einem Runner und zwei
Kompositions-Harness-Adaptern; die Parität wird über normalisierte fachliche Ergebnisse geprüft**.

- **Szenariokatalog** ([`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht)): Die Szenarien `E2E-001` bis
  `E2E-010` sind verbindliche Zielabdeckung, `E2E-010` prüft die Mandantentrennung zweier Mandanten in einer
  Installation ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)). Jeder
  Schritt eines Szenarios ist ein öffentlicher Driving-Port-Command oder eine kontrollierte Fault-Injection-Aktion.
- **Kompositions-Harness** ([`ARC-038`](../../../spec/architecture.md#1-komponenten-übersicht)): Derselbe Runner lädt
  dasselbe Fixture in der Basiskomposition und in der weiteren Komposition. Die Basiskomposition läuft ohne Kubernetes,
  Kafka oder Temporal, die weitere Komposition prüft Services, Broker, Workflow-Engine und Worker und zusätzlich ein
  Kubernetes-Deployment ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix)).
  Jeder Test startet aus einem isolierten Seed-Zustand mit fixierter Clock und gepinnter Regelversion.
- **Orakel** ([`ARC-039`](../../../spec/architecture.md#1-komponenten-übersicht)): Assertions prüfen kanonisierte
  fachliche Endzustände und Nebenwirkungen (Objektzustand, Decision Trace, Prozessstatus, Audit, Outbox,
  Snapshot-Version, externe Effekte) statt technischer Transportdetails. Technische IDs, Uhrzeiten und interne
  Nachrichtenreihenfolgen werden nur verglichen, wenn sie eine fachliche Invariante darstellen
  ([`SPEC-084`](../../../spec/spezifikation.md#spec-084--e2e-runner-und-orakel)).
- **Parität**: Der Paritätsreport vergleicht den `normalizedResultDigest` je Szenario beider Kompositionen und
  dokumentiert
  Abweichungen als strukturierten Diff ([`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag)).
- **Gate** ([`ARC-040`](../../../spec/architecture.md#1-komponenten-übersicht)): Pflicht-E2E sind CI- und Release-Gates
  nach [`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes) mit JUnit XML und
  JSON-Report. Das Gate ist fail-closed: Nur `PASS` ist grün; `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN`,
  `NOT_IMPLEMENTED` und fehlende, doppelte oder nicht zugeordnete Pflichtresultate blockieren
  ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus)). Ob der
  Nachweis eine weitere Komposition bildet, entscheidet das Release-Manifest
  ([`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)); wann die Läufe gegen
  eine weitere Komposition entfallen und wie der Bericht sie ausweist (Pflichtfeld `runtimeDelivery`,
  [`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag)), legt
  [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 fest.

Framework-E2E prüfen nur generische fachliche Workflows. IAM-spezifische Joiner-Mover-Leaver-, Antrags-,
Rezertifizierungs- und UI-E2E gehören nicht dazu; die Keycloak-Integrations-E2E
([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) führt die
Spezifikation, ebenso die Library-First-IAM-E2E
([`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). Die
Outbox-Semantik, die `E2E-005` prüft, begründet [ADR-0006](./0006-transaktionale-outbox.md). E2E ersetzt weder Unit-,
Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen
([`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme)).

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nur Unit- und Integrationstests je Komposition | Schnell, ohne Containerumgebung und lokal ausführbar | Beweist nicht, dass Objektänderung, Regelberechnung, Persistenz, Audit, Outbox, Prozessausführung und Zielsystemwirkung als Ablauf zusammenarbeiten ([`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)); keine Aussage über die Parität der Kompositionen ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)); [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) verlangt Crash und Wiederanlauf über reale Integrationsgrenzen |
| B — Getrennte E2E-Suites je Komposition | Jede Suite ist auf die Infrastruktur ihrer Komposition zugeschnitten; kein gemeinsamer Runner nötig | [`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) verlangen dieselben Szenariodefinitionen und Fixtures; zwei getrennt gepflegte Erwartungen driften auseinander, und eine Paritätsabweichung zeigte sich nur als Differenz zweier unabhängiger Orakel |
| C — Gemeinsame Szenarien mit Doubles (In-Memory-Ersatz für Persistenz, Outbox und Broker) statt echter Komponenten | Schnell, deterministisch und ohne Containerbetrieb; auch die weitere Komposition läuft ohne Broker | [`SPEC-084`](../../../spec/spezifikation.md#spec-084--e2e-runner-und-orakel) lässt Testdoubles nur an externen Systemgrenzen zu und [`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix) verlangt echte Testdatenbank, Transaktion, Broker und Worker; Crash nach Commit und Replay ([`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)) prüften bei einem Double nur das Double und nicht die Transaktions- und Outbox-Semantik der Komposition |
| **D — Gemeinsame Fixtures mit einem Runner und zwei Kompositions-Harness-Adaptern, Parität über normalisierte Ergebnisse** | Eine fachliche Erwartung für beide Kompositionen; echte Komponenten und reale Integrationsgrenzen; die Basiskomposition bleibt ohne verteilte Infrastruktur ausführbar und eignet sich als Smoke im Pull Request; Abweichungen erscheinen als strukturierter Diff | Harness- und Orakelpflege für zwei Adapter; Läufe der weiteren Komposition brauchen eine Containerumgebung samt Kubernetes-Testumgebung und laufen deshalb erst auf Main/Integration und Release; die Normalisierung muss eng bleiben, damit sie keine fachliche Abweichung verdeckt |

## Konsequenzen

- Positiv: Die fachliche Erwartung eines Szenarios steht einmal im Fixture und gilt für beide Kompositionen; eine
  Abweichung
  zwischen Basiskomposition und weiterer Komposition erscheint im Paritätsreport als Diff des `normalizedResultDigest`
  ([`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag)).
- Positiv: Der Lauf der Basiskomposition braucht weder Kubernetes noch Kafka noch Temporal; im Pull Request läuft
  `make e2e-embedded` mit einem gekennzeichneten Smoke-Subset, auf Main/Integration die vollständigen Pflichtfälle
  beider Kompositionen ([`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes)).
- Positiv: Fehlende Tests, Infrastrukturfehler, Paritätsabweichungen und blockierte Pflichtfälle ergeben keinen grünen
  Release; auch eine dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in `PASS` um
  ([`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes)).
- Negativ: Ein Release, dessen Nachweis keine weitere Komposition bildet, besteht das Gate allein mit den
  Läufen der Basiskomposition; die Parität bleibt dann ungeprüft und erscheint nach
  [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 als nicht
  gebildet, nicht als grün.
- Negativ: Zwei Harness-Adapter, der gemeinsame Runner und das kanonische Orakel sind zu pflegen; jede neue externe
  Prozesswirkung braucht Effektjournal und Testdouble an der Systemgrenze
  ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix)).
- Negativ: Was die Normalisierung nicht vergleicht (technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen), wird
  nicht geprüft; eine fachliche Invariante, die an der Reihenfolge hängt, muss deshalb ausdrücklich im Orakel stehen.
  Die Kanonisierung entfernt ausschließlich dokumentierte technische Metadaten
  ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture)), und gemeinsame fachliche Fixtures dürfen
  keine Infrastrukturunterschiede verdecken
  ([`SPEC-053`](../../../spec/spezifikation.md#spec-053--abdeckungsmatrix-der-kompositionen)).
- Negativ: Asynchronität wird zustandsbasiert mit monotoner Deadline und konfigurierbarem Backoff geprüft, nicht über
  feste Sleeps; ein Timeout, eine nicht erreichbare Infrastruktur oder ein nicht beobachtbarer Zustand ist `ERROR`
  ([`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)). Der Wert des
  Deadline-Budgets ist `TEST_DEADLINE_BUDGET` ([`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
- Negativ: E2E-Szenario ([`SPEC-083`](../../../spec/spezifikation.md#spec-083--e2e-szenarioformat)), Konformitätsfixture
  ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture)) und Security-Fixture
  ([`SPEC-051`](../../../spec/spezifikation.md#spec-051--gemeinsamer-security-fixture-vertrag)) sind getrennte Formate
  mit getrennten Gates; `make conformance-check`
  ([`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) bleibt ein eigenes Gate und wird
  durch E2E nicht ersetzt ([`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme)).
- Negativ: `E2E-010` verlangt im Testaufbau zwei Mandanten mit eigenen Daten in einer Installation; die Schritte des
  Szenarios tragen den Mandantenkontext, den ein Driving-Port-Aufruf verlangt.
- Folgepflicht: Fehler, Recovery, Idempotenz, Snapshot-Pinning, Security und Audit werden über öffentliche Ports und
  reale technische Integrationsgrenzen getestet; Crash-Fixtures legen den Fehlerpunkt exakt fest (vor Commit, nach
  Commit vor Zustellung, während der Consumer-Verarbeitung;
  [`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)).
- Folgepflicht: Ein Gate gilt erst als technisch nachgewiesen, wenn Runner, isolierte Umgebung, Testdaten, Reports und
  reproduzierbare CI-Läufe für denselben Commit und Artefakt-Digest vorliegen
  ([`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Runner, Harness der Basiskomposition | Katalog `E2E-001` bis `E2E-010` in einer JVM ohne Kubernetes, Kafka und Temporal; im Pull Request das Smoke-Subset ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix), [`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes)) | `make e2e-embedded` |
| E2E-Runner, Harness der weiteren Komposition | Dieselben Szenarien gegen Services, Broker, Datenbank, Workflow-Engine und Worker in einer Containerumgebung; Kubernetes-Deployment zusätzlich mit Kind/k3d oder gleichwertig ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-kompositionsmatrix)); entfällt nach [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 | `make e2e-distributed` |
| Fault-Injection-Fixtures | Crash vor Commit, nach Commit vor Zustellung und während der Consumer-Verarbeitung erzeugen keine verlorene oder doppelte fachliche Wirkung (`E2E-005`, [`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)) | `make e2e-embedded`, `make e2e-distributed` |
| Paritätsvergleich | `normalizedResultDigest` je Szenario in beiden Kompositionen gleich; eine Abweichung ist ein Befund mit strukturiertem Diff ([`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag), [`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes)) | `make e2e-conformance` |
| Reportprüfung | Reports nach `tests/e2e/report.schema.json` und Abdeckungsmatrix; fehlende, doppelte oder nicht zugeordnete Resultate blockieren ([`SPEC-089`](../../../spec/spezifikation.md#spec-089--e2e-reportvertrag)) | `make e2e-report` |
| Ergebnisstatus der vier Targets | Exit-Codes nach [`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes) und [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; nur `PASS` ist grün, `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN`, `NOT_IMPLEMENTED` und fehlende Pflichtresultate blockieren ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance`, `make e2e-report` |

Stufen und Exit-Codes der Targets legt
[`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes) fest. Die Nightly-Läufe
(Chaos, Last, Resilienz) führt
[`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes) als nicht automatisch grün
und ohne Pflichtcheck von Merge oder Release; sie gehören nicht zu dieser Tabelle.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `make e2e-conformance` für ein Pflichtszenario `E2E-001` bis `E2E-010` eine Paritätsabweichung
zwischen der Basiskomposition und einer weiteren Komposition meldet, deren Ursache nicht in einer Implementierung liegt,
sondern in der
Szenariodefinition, der Kanonisierung oder dem Orakel, oder wenn ein Pflichtszenario ohne ausdrücklich dokumentierte
Normalisierung nur durch Ausschluss eines fachlichen Feldes vergleichbar wird. Ebenso, sobald der Katalog je Mandant
statt einmal je Installation gelten soll. Ebenso bei einer geänderten Snapshot- oder Transaktionssemantik oder einer
neuen externen Prozesswirkung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
