# ADR-0015: End-to-End-Teststrategie und Parität der Kompositionen

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-038`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-039`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-040`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-083`](../../../spec/specification.md#spec-083--e2e-szenarioformat),
[`SPEC-084`](../../../spec/specification.md#spec-084--e2e-runner-und-orakel),
[`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog),
[`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix),
[`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery),
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes),
[`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag),
[`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-176`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-177`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e),
[`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis),
[`SPEC-488`](../../../spec/specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen)

## Kontext

[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) verlangt,
vollständige generische Abläufe vom öffentlichen Driving Port bis zu Objektzustand, Audit, Outbox, Prozess und
simuliertem Zielsystem mit denselben fachlichen Szenariodefinitionen für die Basiskomposition und die weitere
Komposition des Nachweises zu prüfen.
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) fordert identische normalisierte
Ergebnisse gemeinsamer Fixtures, isolierte und reproduzierbare Läufe und die Zuordnung zu Commit und Artefakt-Digest,
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) Assertions über
API-Antworten hinaus mit begrenztem Polling statt fixer Sleeps,
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
Pflichtfälle für Regelpaket-Freigabe, Snapshot-Pinning, Crash und Wiederanlauf, Idempotenz, Konkurrenz, unberechtigte
Zugriffe, Audit und Secret-Redaction. Die Parität selbst fordern
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) und
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität): gleiche kanonische
Ergebnisse nach Abschluss aller Aufträge bei zulässig abweichender Zustellung, Latenz und Reihenfolge. Die Komposition
bildet die Anwendung, nicht das Framework: Der Nachweis des Frameworks bildet in jedem Release die Basiskomposition
(alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und die weitere Komposition (mit Broker, Workflow-Engine
und mehreren Services) ([Zweck und Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)); Parität
und End-to-End-Tests beider sind Release-Gate. Der Framework-Kern bleibt IAM-unabhängig
([ADR-0008](./0008-generischer-framework-kern.md)); der Szenariokatalog setzt keine IAM-Fachobjekte voraus
([`SPEC-083`](../../../spec/specification.md#spec-083--e2e-szenarioformat)).

Eine Installation führt mehrere Mandanten in gemeinsamen Tabellen
([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context)), `E2E-010` prüft die Mandantentrennung
([`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e));
das Deadline-Budget und das Polling führen [`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten) und
[`SPEC-176`](../../../spec/specification.md#3-defaults-und-konstanten), die Testumgebung samt Produkten der Harnesses
[`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix). Die Spezifikation legt
Szenarioformat ([`SPEC-083`](../../../spec/specification.md#spec-083--e2e-szenarioformat)), Runner
([`SPEC-084`](../../../spec/specification.md#spec-084--e2e-runner-und-orakel)), Katalog
([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)), Testumgebung
([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)), Fault Injection
([`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)), CI-Stufen
([`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)), Report
([`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag)), Abgrenzung
([`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)) und Ergebnisstatus
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus)) fest; Entscheidungsdruck
ist der Zuschnitt von Fixtures, Runner und Orakel, der eine Fachsemantik für jede Komposition prüft, ohne
Infrastrukturunterschiede zu verdecken.

## Entscheidung

Wir wählen **einen versionierten, generischen E2E-Szenariokatalog mit gemeinsamen Fixtures, einem Runner und zwei
Kompositions-Harness-Adaptern; die Parität wird über normalisierte fachliche Ergebnisse geprüft**.

- **Szenariokatalog** ([`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht)): Verbindliche Zielabdeckung
  sind alle Szenarien des Katalogs nach
  [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog); die Menge führt die
  Spezifikation, diese ADR friert sie nicht ein. Jeder Schritt eines Szenarios ist ein öffentlicher Driving-Port-Command
  oder eine kontrollierte Fault-Injection-Aktion.
- **Kompositions-Harness** ([`ARC-038`](../../../spec/architecture.md#1-komponenten-übersicht)): Derselbe Runner lädt
  dasselbe Fixture in der Basiskomposition und in der weiteren Komposition. Die Basiskomposition läuft ohne Kubernetes,
  Messaging-Broker oder Temporal, die weitere Komposition prüft Services, Broker, Workflow-Engine und Worker und
  zusätzlich ein Kubernetes-Deployment
  ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)). Jeder Test startet aus
  einem isolierten Seed-Zustand mit fixierter Clock und gepinnter Regelversion.
- **Orakel** ([`ARC-039`](../../../spec/architecture.md#1-komponenten-übersicht)): Assertions prüfen kanonisierte
  fachliche Endzustände und Nebenwirkungen (Objektzustand, Decision Trace, Prozessstatus, Audit, Outbox,
  Snapshot-Version, externe Effekte) statt technischer Transportdetails. Technische IDs, Uhrzeiten und interne
  Nachrichtenreihenfolgen werden nur verglichen, wenn sie eine fachliche Invariante darstellen
  ([`SPEC-084`](../../../spec/specification.md#spec-084--e2e-runner-und-orakel)).
- **Parität**: Der Paritätsreport vergleicht den `normalizedResultDigest` je Szenario beider Kompositionen und
  dokumentiert
  Abweichungen als strukturierten Diff ([`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag)).
- **Gate** ([`ARC-040`](../../../spec/architecture.md#1-komponenten-übersicht)): Pflicht-E2E sind CI- und Release-Gates
  nach [`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) mit JUnit XML und
  JSON-Report. Das Gate ist fail-closed: Nur `PASS` ist grün; `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN`,
  `NOT_IMPLEMENTED` und fehlende, doppelte oder nicht zugeordnete Pflichtresultate blockieren
  ([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus)). Die Läufe beider
  Kompositionen sind in jedem Release Pflichtchecks.
- **Ausfall und Wiederanlauf:** Gegen die weitere Komposition fällt in jedem Release je Service eine Instanz und je
  Nachbardienst der Dienst aus und kehrt zurück; die Datenhaltung ist ausgenommen, für sie gilt der Restore-Test.
  Verlangt ist, dass die Komposition ohne Eingriff weiterarbeitet und kein bestätigter Command und kein Ereignis
  verloren geht ([`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d),
  [`SPEC-488`](../../../spec/specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen)). Es sind
  Release-Gates mit denselben Orakeln und Berichten; eine Verfügbarkeit sagt das System nicht zu.
- **Funktionen ohne Netzschnittstelle** prüft ein Szenario im Prozess der Anwendung über die öffentliche Funktion, so
  der Vergleich zweier Snapshots (`E2E-030`,
  [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)).
- **Leistungsmessung:** Die 4 vCPU und 16 GB des Runners teilen sich Lastgenerator, Anwendung bzw. Services und die
  Datenhaltung. Broker, Workflow-Engine, deren Datenhaltung, Datenbank der Ablage, Aussteller, Test-Empfänger und
  Fake-Zielsystem erhalten außerhalb davon je eine feste Obergrenze, die das Ergebnisprotokoll nennt
  ([`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten), Alternativen unten).

Framework-E2E prüfen nur generische fachliche Workflows. IAM-spezifische Abläufe gehören nicht in den Katalog, sondern
haben eigene E2E: Lebenszyklus ([ADR-0026](0026-lebenszyklus-der-identitaet.md)), Anträge, Genehmigung, befristete
Zuweisung und Rezertifizierung ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)), die Keycloak-Integrations-E2E
([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) und die
Library-First-IAM-E2E
([`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). Eine
UI-E2E gibt es nicht, weil das System keine Benutzeroberfläche vorgibt. Die
Outbox-Semantik, die `E2E-005` prüft, begründet [ADR-0006](./0006-transaktionale-outbox.md). E2E ersetzt weder Unit-,
Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen
([`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)).

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nur Unit- und Integrationstests je Komposition | Schnell, ohne Containerumgebung und lokal ausführbar | Beweist nicht, dass Objektänderung, Regelberechnung, Persistenz, Audit, Outbox, Prozessausführung und Zielsystemwirkung als Ablauf zusammenarbeiten ([`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)); keine Aussage über die Parität der Kompositionen ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)); [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) verlangt Crash und Wiederanlauf über reale Integrationsgrenzen |
| B — Getrennte E2E-Suites je Komposition | Jede Suite ist auf die Infrastruktur ihrer Komposition zugeschnitten; kein gemeinsamer Runner nötig | [`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) verlangen dieselben Szenariodefinitionen und Fixtures; zwei getrennt gepflegte Erwartungen driften auseinander, und eine Paritätsabweichung zeigte sich nur als Differenz zweier unabhängiger Orakel |
| C — Gemeinsame Szenarien mit Doubles (In-Memory-Ersatz für Persistenz, Outbox und Broker) statt echter Komponenten | Schnell, deterministisch und ohne Containerbetrieb; auch die weitere Komposition läuft ohne Broker | [`SPEC-084`](../../../spec/specification.md#spec-084--e2e-runner-und-orakel) lässt Testdoubles nur an externen Systemgrenzen zu und [`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix) verlangt echte Testdatenbank, Transaktion, Broker und Worker; Crash nach Commit und Replay ([`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)) prüften bei einem Double nur das Double und nicht die Transaktions- und Outbox-Semantik der Komposition |
| **D — Gemeinsame Fixtures mit einem Runner und zwei Kompositions-Harness-Adaptern, Parität über normalisierte Ergebnisse** | Eine fachliche Erwartung für beide Kompositionen; echte Komponenten und reale Integrationsgrenzen; die Basiskomposition bleibt ohne verteilte Infrastruktur ausführbar und eignet sich als Smoke an der Closure eines Slice; Abweichungen erscheinen als strukturierter Diff | Harness- und Orakelpflege für zwei Adapter; Läufe der weiteren Komposition brauchen eine Containerumgebung samt Kubernetes-Testumgebung und laufen deshalb erst auf Main/Integration und Release; die Normalisierung muss eng bleiben, damit sie keine fachliche Abweichung verdeckt |

### Zuteilung der Nebendienste in der Leistungsmessung

| Option | Vorteile | Nachteile |
|---|---|---|
| **E — Nebendienste außerhalb der 4 vCPU, je Container fest begrenzt (gewählt)** | Gemessen werden Anwendung und Datenhaltung unter gleichem Anteil in jeder Komposition; Basiskomposition und weitere Komposition sind vergleichbar; jede Zuteilung steht fest und im Protokoll | Das Gate ist leichter zu bestehen als mit allem auf 4 vCPU: Broker, Engine und die Datenbank der Ablage nehmen der Anwendung keine Rechenzeit; die Messung braucht mehr Rechenkapazität als den einen Runner; die Werte sagen nichts darüber, was ein Betrieb auf 4 vCPU insgesamt leistet |
| F — Alles in 4 vCPU und 16 GB, auch alle Nebendienste | Strengste Aussage, ein Rechner, kein zweiter Bedarf an Kapazität, keine Zuteilung außerhalb festzulegen | Drei Broker, Engine, zwei weitere Datenbanken und die Testdienste teilen sich die Kerne mit dem Prüfling; das Ergebnis misst vor allem den Wettbewerb des Testaufbaus und streut mit Fremdprodukten; die weitere Komposition wäre nicht mit der Basiskomposition vergleichbar; ein Verfehlen sagt nicht, wo die Ursache liegt |
| G — Nebendienste auf eigenen Rechnern ohne feste Grenze | Kein Einfluss auf den Prüfling, einfach aufzubauen | Nicht reproduzierbar: Die Leistung der Nebendienste hängt an der jeweiligen Umgebung, und ein Wechsel des Rechners verschiebt das Ergebnis |

### Nachweis des Betriebs der weiteren Komposition

| Option | Vorteile | Nachteile |
|---|---|---|
| **H — Ausfall- und Wiederanlauffälle als Release-Gate (gewählt)** | Je Release am Artefakt reproduzierbar; belegt Wiederanlauf ohne Eingriff und ohne Verlust | Sagt nichts darüber, wie oft Ausfälle eintreten und wie viel Zeit des Betriebs verfügbar ist |
| I — Zugesagte Verfügbarkeit je Zeitraum mit Probebetrieb | Aussage über den Dauerbetrieb | Hängt an Betreiber, Umgebung und Dauer statt am Artefakt und ist nicht je Release reproduzierbar |
| J — Chaos-Läufe als Nightly ohne Gate | Breitere Fehlerbilder | Kein Nachweis je Release |

## Konsequenzen

- Positiv: Die fachliche Erwartung eines Szenarios steht einmal im Fixture und gilt für beide Kompositionen; eine
  Abweichung
  zwischen Basiskomposition und weiterer Komposition erscheint im Paritätsreport als Diff des `normalizedResultDigest`
  ([`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag)).
- Positiv: Der Lauf der Basiskomposition braucht weder Kubernetes noch Messaging-Broker noch Temporal; an der Closure
  eines Slice läuft `make e2e-embedded` mit einem gekennzeichneten Smoke-Subset, auf Main/Integration die vollständigen
  Pflichtfälle beider Kompositionen
  ([`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)).
- Positiv: Fehlende Tests, Infrastrukturfehler, Paritätsabweichungen und blockierte Pflichtfälle ergeben keinen grünen
  Release; auch eine dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in `PASS` um
  ([`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)).
- Negativ: Jedes Release braucht die vollständigen Läufe der weiteren Komposition mit Containerumgebung und
  Kubernetes-Testumgebung; ein Ausfall dieser Umgebung blockiert das Release auch dann, wenn die Basiskomposition
  vollständig besteht.
- Negativ: Die Leistungsmessung weist die Schwellen für Anwendung und Datenhaltung nach, nicht für eine Installation,
  die ihre Nebendienste auf denselben Kernen betreibt; wer das braucht, misst selbst.
- Negativ: Für andere Anwendungen, auch für die Nutzung des Frameworks in einem JVM-Prozess, sagen die gemessenen Werte
  nichts zu: Dort hängt die Leistung von Anwendung, Rechner und Persistenz ab.
- Negativ: Zwei Harness-Adapter, der gemeinsame Runner und das kanonische Orakel sind zu pflegen; jede neue externe
  Prozesswirkung braucht Effektjournal und Testdouble an der Systemgrenze
  ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)).
- Negativ: Was die Normalisierung nicht vergleicht (technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen), wird
  nicht geprüft; eine fachliche Invariante, die an der Reihenfolge hängt, muss deshalb ausdrücklich im Orakel stehen.
  Die Kanonisierung entfernt ausschließlich dokumentierte technische Metadaten
  ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture)), und gemeinsame fachliche Fixtures dürfen
  keine Infrastrukturunterschiede verdecken
  ([`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen)).
- Negativ: Asynchronität wird zustandsbasiert mit monotoner Deadline und konfigurierbarem Backoff geprüft, nicht über
  feste Sleeps; ein Timeout, eine nicht erreichbare Infrastruktur oder ein nicht beobachtbarer Zustand ist `ERROR`
  ([`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)). Der Wert des
  Deadline-Budgets ist `TEST_DEADLINE_BUDGET` ([`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten)).
- Negativ: E2E-Szenario ([`SPEC-083`](../../../spec/specification.md#spec-083--e2e-szenarioformat)), Konformitätsfixture
  ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture)) und Security-Fixture
  ([`SPEC-051`](../../../spec/specification.md#spec-051--gemeinsamer-security-fixture-vertrag)) sind getrennte Formate
  mit getrennten Gates; `make conformance-check`
  ([`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) bleibt ein eigenes Gate und wird
  durch E2E nicht ersetzt ([`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)).
- Negativ: `E2E-010` verlangt im Testaufbau zwei Mandanten mit eigenen Daten in einer Installation; die Schritte des
  Szenarios tragen den Mandantenkontext, den ein Driving-Port-Aufruf verlangt.
- Negativ: Eine Verfügbarkeit ist weder zugesagt noch gemessen; wer sie braucht, misst sie im eigenen Betrieb. Wie lange
  der Wiederanlauf dauern darf, ist ebenfalls nicht zugesagt: Der Test wartet bis zum Deadline-Budget seiner
  Szenarioklasse.
- Folgepflicht: Fehler, Recovery, Idempotenz, Snapshot-Pinning, Security und Audit werden über öffentliche Ports und
  reale technische Integrationsgrenzen getestet; Crash-Fixtures legen den Fehlerpunkt exakt fest (vor Commit, nach
  Commit vor Zustellung, während der Consumer-Verarbeitung;
  [`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)).
- Folgepflicht: Ein Gate gilt erst als technisch nachgewiesen, wenn Runner, isolierte Umgebung, Testdaten, Reports und
  reproduzierbare CI-Läufe für denselben Commit und Artefakt-Digest vorliegen
  ([`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Runner, Harness der Basiskomposition | Alle Szenarien des Katalogs, die für die Basiskomposition gelten, in einer JVM ohne Kubernetes, Messaging-Broker und Temporal; an der Closure eines Slice das Smoke-Subset ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix), [`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)) | `make e2e-embedded` |
| E2E-Runner, Harness der weiteren Komposition | Dieselben Szenarien gegen Services, Broker, Datenbank, Workflow-Engine und Worker in einer Containerumgebung; Kubernetes-Deployment zusätzlich mit Kind/k3d oder gleichwertig ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)); Pflichtcheck jedes Release | `make e2e-distributed` |
| Fault-Injection-Fixtures | Crash vor Commit, nach Commit vor Zustellung und während der Consumer-Verarbeitung erzeugen keine verlorene oder doppelte fachliche Wirkung (`E2E-005`, [`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)) | `make e2e-embedded`, `make e2e-distributed` |
| Ausfall und Wiederanlauf | `RCV-E2E-001` bis `RCV-E2E-007`: nach Ausfall einer Instanz oder eines Nachbardienstes ohne Eingriff weiter, kein bestätigter Command und kein Ereignis verloren ([`SPEC-488`](../../../spec/specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen)) | `make e2e-distributed`, `make e2e-report` |
| Paritätsvergleich | `normalizedResultDigest` je Szenario in beiden Kompositionen gleich; eine Abweichung ist ein Befund mit strukturiertem Diff ([`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag), [`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)) | `make e2e-conformance` |
| Reportprüfung | Reports nach `tests/e2e/report.schema.json` und Abdeckungsmatrix; fehlende, doppelte oder nicht zugeordnete Resultate blockieren ([`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag)) | `make e2e-report` |
| Ergebnisstatus der vier Targets | Exit-Codes nach [`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) und [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; nur `PASS` ist grün, `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN`, `NOT_IMPLEMENTED` und fehlende Pflichtresultate blockieren ([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance`, `make e2e-report` |
| Lastmessung | Das Ergebnisprotokoll nennt je Container Zuteilung und Rechner; die Anteile und Obergrenzen sind die von [`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten) ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) | `make performance-test` |

Stufen und Exit-Codes der E2E-Targets legt
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) fest. Die Nightly-Läufe
(Chaos, Last, Resilienz) führt
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) als nicht automatisch grün
und ohne Pflichtcheck von Merge oder Release; sie gehören nicht zu dieser Tabelle.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `make e2e-conformance` für ein Szenario des Katalogs eine Paritätsabweichung zwischen der
Basiskomposition und der weiteren Komposition meldet, deren Ursache nicht in einer Implementierung liegt, sondern in der
Szenariodefinition, der Kanonisierung oder dem Orakel, oder wenn ein Pflichtszenario ohne ausdrücklich dokumentierte
Normalisierung nur durch Ausschluss eines fachlichen Feldes vergleichbar wird. Ebenso, sobald der Katalog je Mandant
statt einmal je Installation gelten soll. Ebenso bei einer geänderten Snapshot- oder Transaktionssemantik oder einer
neuen externen Prozesswirkung. Ebenso, wenn das Protokoll der Leistungsmessung einen Nebendienst an seiner Obergrenze
zeigt oder der Auftraggeber die Werte für eine Installation auf 4 vCPU einschließlich Nebendiensten verlangt. Ebenso,
wenn der Auftraggeber eine Verfügbarkeit oder eine Wiederanlaufzeit nach einem Ausfall verlangt. Ebenso, wenn er eine
Leistungszusage für andere Anwendungen verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-11-30 | Re-Evaluierung: Zustellung ohne Messaging-Adapter; Entscheidung bestätigt, der Katalog führt dafür Szenarien | — |
| 2026-12-02 | Stufe des Smoke-Subsets: Closure eines Slice statt Pull Request, weiter Proposed | — |
