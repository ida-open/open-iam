# Verifikation slice-564 — Abschlussprüfung des vollständigen Modulnachweises

**Datum:** 2026-12-21 · **Rolle:** Verifier (OpenAI Codex)

**Produkt- und Durchstichstand:** `e401bfce2c576d8132fc7b9cdd5184c700e3e61c`

**Vertragsgrundlage**

- Slice-DoD §2, konstruktiver Bau §3 und Closure-Trigger §5.
- [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- SPEC-125 g) (7)–(9), SPEC-301 Nr. 5 b), SPEC-341 Nr. 1 i), SPEC-428 Nr. 8, SPEC-441 Nr. 9,
  SPEC-446 Nr. 5, SPEC-076, SPEC-542 Anm. 10. Vertraglich
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- Baseline v7.0.0 · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Unabhängiger Konstruktionsnachweis und endgültiger Produktstand

Der [Stärkenachweis](2026-12-21-slice-564-adr-0144-konstruktive-verifikation.md) auf
`4ad56fe3ceaeb6ad174f1c5738b5648b5e9abbfb` bestätigt sechs eigenständige Kausalketten. Die gemeinsame geprüfte
Spezifikation R2 und die angenommene Entscheidung sind in `75acc63be` enthalten. SPEC-428 Nr. 8 g) trägt jetzt
alle sechs vollständigen konstruktiven Nachweisketten. Die Überblickszuordnung in SPEC-446 Nr. 1 stimmt mit dem
dedizierten Store in Nr. 5 überein. §2 und §5 des Plans führen die präzise Teilablösung. Die Wirkungsträger 315,
510, 565 und 560 und die registrierungsunabhängige Bestandslesung behalten ihren gesamten Nachweisauftrag.

Der feste Diff `4ad56fe3c..e401bfce2` enthält die angenommenen Normänderungen, Review- und Verifikationsberichte,
die nachgeführte Architektur-Sollform samt neutraler Fixture, die neue reguläre JDBC-Unit-Probe und ihre eng
begrenzte Testfixture, erzeugte Stempel und Abdeckungsmatrix sowie die Vorrang-Durchstichfixture. Die gesamte
geprüfte produktive Kette, alle fachlichen lokalen Kernrelationen, Store-Adapter, Ressourcen-/Layoutquellen,
Startempfänger und die strukturprüfenden konkreten Tests sind an diesem Stand erhalten.

Die Architektur-Sollform bindet ausdrücklich die tatsächlichen Engine-Java-Hauptquellen der strukturprüfenden
BLF-Testeinheit. Die Referenz-Sollform hält den produktiven Laufzeitklassenpfad als Eingabe ihrer JVM-Prüfung.
`ManifestLayoutJdbcTest` beobachtet den regulären lesenden Manifestzugang, die aus den Snapshots abgeleitete
Objekt- und Historientabellendomäne und deren konkrete Leerheitsbefunde am JDBC-Fixture. Die echten
PostgreSQL-Vertrags- und Integrationsfälle bleiben eigene Träger. Die zusätzliche Unit-Probe bestand auf beiden
JDKs vollständig. Die geschlossene Architekturregel und die Abdeckungsschwellen blieben erhalten.

| Lieferpunkt | Bestätigte Wirkung und zugehöriger vollständiger Nachweis |
| --- | --- |
| Verzeichnis und Bindung | Vollständiges installationsweites autoritatives Verzeichnis in beiden Adaptern, gemeinsame Sperre, count/paging und exakte tatsächliche Artefakt-/Teilnehmerrelation. Festgehaltener vollständiger Registrierungsnachzustand und nach Commit erzeugte einmalige Startfreigabe. Die regulären speichergebundenen Unit-Fälle belegen fehlenden Teilnehmer, fehlende Modulregistrierung einschließlich leerer Module, unveränderte Fachwerte bei abgewiesenem Archivstart und die normale kleinere Komposition ohne anwendbare Archivpflicht. PERS-CT-22 trägt die tatsächliche typ- und relationsunabhängige Bestandslesung; die PostgreSQL-Vertragsberichte führen beide Schema-Varianten PASS. Wirkungsweg und vollständiger Konstruktionsnachweis sind am Endstand bestätigt. |
| Modulbestand und Austragen | Exakte Mengendifferenz, disjunkter vollständiger/fehlender/unlesbarer Ausgang und tatsächliche Tabellendomänengleichheit des aktiven Leerheitsbelegs. Beide Adapterverträge PERS-CT-31 bis -33 PASS, reguläre Unit-Fälle und echte PG-Fälle belegen belegte Modul-/Typtabellen, nicht lesbare Quelle, Austragen bei vollständiger Leerheit und erneute Registrierung. Die tatsächliche spätere Löschworkerwirkung bleibt im Plan 510. |
| Verlangte Ports | Vollständige 15 Konfigurationsvarianten der vier Teilnehmer aus der unabhängigen Porttabelle, unveränderliche Sollstruktur vor Auflösung und tatsächliche gebundene Teilnehmer vor Start. `ParticipantPortsTest` 4/4 je JDK, tatsächliche Teilnehmerregistrierung in `ModuleRegistryTest`, Fehlerausgang und nachfolgender regulärer Start in `ReferenceModuleBindingTest`. `RecordDurableMarkLedgerTest` 3/3 und `UnapprovedAssignmentsTest` 1/1 je JDK bestätigen die zugesagten Provider. |

## Weitere Plan- und Entscheidungskonformität

Die bisherige [Verifikation](2026-12-21-slice-564-verifikation.md) hält die Messleistung auf `3b500650f` fest. Der
Messcommit ist ein tatsächlicher Vorfahre des Endstands. Beide Messlauncher und ihre Aufgabenbindung sind als
Träger des dokumentierten Messstands erhalten. Der [Messbericht](../plan/adr/belege/0023/messbericht-slice-564.md)
belegt 20 Zellen zu 10.000 Aufträgen mit vollständig korrekter Wirkung, A-Quote 1,704 bei Ziel 1,6 und B-Durchsatz
60,75 bzw. 71,55 Aufträge/s sowie 30/30 und 19/19 Gegenproben. Der Beleg bleibt auf den dokumentierten Messstand,
Host, Profilbedingungen und die erfasste Parallellast bezogen. Neue produktive Registrierung und Initialisierung
liegen vor dem zeitgemessenen Auftragspfad. Der Messstand wird zusammen mit der Liefergeschichte nach `main`
übernommen. Die vorherige Verifikation des Testkantenbefunds und der gemeinsam angenommene Architekturvertrag
sind durch die erhaltene enge Sollform und die tatsächlich beobachteten Architekturprüfungen getragen.

Die Betreiberanleitung unter `Stillgelegtes Modul austragen` nennt den tatsächlichen Werkzeugaufruf und die Pflicht,
alle anderen Prozesse mit Modulbindung vorher zu beenden. §6 des Plans benennt den Ausgang des Folgeplanrisikos.
§7, Registerbeleg und Roadmap-Rückführung werden bei der Closure anhand dieses Verifikationsberichts und der
beobachteten Laufzeiten vervollständigt. Die drei Paarungen gehören zur Wellen-Closure.

## Beobachtete Laufbelege

- Vorheriger konstruktiver Prüfstand `4ad56fe3c`: tatsächliche Testmatrix beider JDKs, 592 Vertragsfälle PASS,
  78 Katalogproben korrekt, PERS-CT-31 bis PERS-CT-33 getrennt in beiden Adaptern PASS. PG-Vollintegration und
  zugehöriger Generator PASS. Die bereits unabhängig geprüften neutralen Belegproben gelten am erhaltenen
  Produkt- und Fitnessstand.
- Vollgate, Integration und Spec-Abdeckung auf dem integrierten Vorläufer `cae81c642`, Nachweiscommit
  `b9aaefe37`, Log
  `/tmp/564-manifest-final-all-r2.log`: 592 Vertragsfälle PASS, 5 Integrationseinheiten PASS, 2949 getaggte
  Fälle, 590 Festlegungen ohne Nachweis, 0 Formbefunde. Abschlussprüfung `/tmp/564-manifest-final-stempel-check.log`
  bestätigt gültige Stempel. Die dort zunächst veralteten Archiv-/Keycloak-Integrationseinheiten wurden durch
  die zuständigen tatsächlichen Läufe erneuert. Die abschließende Gate-/Stempelprüfung nach dem Vorrang-Fixture-Delta
  ist im folgenden Schlussgate-Abschnitt belegt.

## Reguläre Durchstichabnahme

Der erste reguläre Durchstich des Vorläufers beobachtete 191 von 192 Fällen erfolgreich. Der Log
`/tmp/564-final-e2e-embedded.log` meldet die Wandzeit 520,546 s und Exit 2. Der konkrete Fehler lag
im Beobachtungszeitpunkt der Vorrang-Fixture: Die Testbeobachtung wurde vor der geschuldeten vollständigen
Replikainitialisierung aktiviert. Der feste Diff `b9aaefe37..e401bfce2` betrifft allein die beiden Durchstichquellen.
Der Beobachter wird erst nach regulärer Initialisierung unmittelbar vor Übergabe des älteren Auftrags aktiviert.
Die fachlichen Assertions, tatsächlichen Commitwirkungen und Wartebedingungen blieben erhalten. Die unabhängige
gezielte Nachschau bestätigt den Fixture-Befund ohne neuen Produktbefund. Die reguläre vollständige Durchstichfolge
wurde anschließend seriell erneut gefahren.

| Ergebnisartefakt | Beobachtung auf `e401bfce2` |
| --- | --- |
| `make e2e-embedded`, `/tmp/564-final-e2e-embedded-r2.log` | 46 JUnit-Suites, 192/192 Fälle PASS, 0 Fehler/Fehlschläge/Skip, Exit 0. `BUILD SUCCESSFUL in 8m 2s`, gemessene Wandzeit 519,343 s. |
| `ModuleRegistryPostgresTest` | Beide vollständige reguläre Rollenprofil- und Bestandsaufbau-Fälle PASS. |
| `ReplayStartupPostgresTest` | Der reguläre Fall zur registrierungsunabhängigen Bestandslesung bei fehlender Bindung PASS. Vor Abweisung gespeicherte Objekte, Relationsbestand und Archiveintrag erhalten. |
| `RecalculationPriorityPostgresTest` | Beide Vorrang-/Fortsetzungsfälle PASS. |
| `KeycloakDurchstichTest` | 13/13 Fälle PASS, 0 Fehler/Fehlschläge/Skip. Der Fall zum Archivstart ohne Provisionierungsmodul prüft den vollständigen PENDING-Auftrag ohne `account`, regulären Start mit leerem Archiv, `PORT_NOT_CONFIGURED` mit Modulname und Mandant bei Anwendungsbedarf und unveränderten Auftrag, Objekt sowie Archiveintrag. |
| `GanzerWegTest` | 1/1 Fall PASS, 0 Fehler/Fehlschläge/Skip. Die gesamte reguläre fachliche Wirkung vom Anlegen über Regel und Rolle bis zur Provisionierung und zum Entzug. Falllaufzeit 3,299 s. |

Der serielle zweite `make keycloak-e2e-embedded`-Lauf belegt laut `/tmp/564-final-keycloak-e2e.log` beide
Testtasks mit Exit 0, `BUILD SUCCESSFUL in 35s` und `BUILD SUCCESSFUL in 20s`. Wandzeit 173,841 s.
Beide Targets zusammen bestanden 206/206 Fälle mit 0 Fehlern, Fehlschlägen und ausgelassenen Fällen.
Ihre gemessene Gesamtwandzeit beträgt 693,184 s gegenüber 1200 s (Trigger T3 der Beobachtung
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). Alle drei `lauf.tsv` melden `sauber ja`, `exit 0`,
Commit `e401bfce2c576d8132fc7b9cdd5184c700e3e61c`, `gradle-9.9.3-bin` und identischen Artefaktdigest
`sha256:3b0fcd114ef181b4c9af4bb87ef31429370b2455b795db9d17c6f82ae09f17ea`.
Laufkennungen: `openiam-durchstich-2182591-17953`, `openiam-keycloak-2370195-32746` und
`openiam-keycloak-2387252-7994`.
Der zusätzliche fehlgeschlagene Vorläuferlauf ergibt zusammen mit der abschließenden erfolgreichen
Prüffolge 1213,730 s tatsächlich verbrauchte Laufzeit.

## Bestätigtes Schlussgate und DoD-Ausgang

Der unabhängige Abgleich des Deltas `e401bfce2..a8bceff84` umfasst den unverändert übernommenen
[Fixture-Nachschau-Bericht](2026-12-21-slice-564-vorrang-fixture-nachschau.md) in `e25bd4ba2` und die drei
im tatsächlichen Lauf aktualisierten Referenzanwendung-Teststempel in `a8bceff8469a7e64736761a6b91d535c752b39d5`.
Die tatsächlichen Produkt-, Test- und Durchstichquellen bleiben damit identisch zum E2E-Commit.

Der vollständige Schlusslauf auf `e25bd4ba237819f28a1c1de23de8997bd6e3013c` ist im selbst gelesenen Log
`/tmp/564-manifest-final-all-r3.log` belegt. Beobachteter Exit 0, Wandzeit 477,012 s. Der Gate-Marker nennt exakt
`e25bd4ba237819f28a1c1de23de8997bd6e3013c`. Beide Referenz-Testeinheiten sind tatsächlich erneut gelaufen und PASS.
Alle 23 Module erreichen die geltenden Coverage-Untergrenzen, SOLID meldet 0 FAIL. Die Sensor-Selbsttests bestehen,
die abschließende Stempelprüfung meldet gültige Stempel ohne ungültige Integration oder Generator-Einheit.
`make contract-test` meldet 592 PASS und 0 FAIL. `make integration-test` meldet fünf Einheiten PASS,
`make spec-abdeckung` 2949 Fälle mit Kennung, 590 Festlegungen ohne Nachweis und 0 Formbefunde. Die abschließenden
JSON-Vertragsberichte wurden nochmals gelesen: PERS-CT-31, PERS-CT-32 und PERS-CT-33 jeweils PASS sowohl im
Memory- als auch im PostgreSQL-Adapter. PERS-CT-22 PASS im Memory-Adapter und in beiden realen PostgreSQL-
Schema-Varianten. Der Commit `a8bceff84` enthält die drei vom Lauf erzeugten Stempel, der Arbeitsbaum ist sauber.

| DoD-Pflicht | Ergebnis |
| --- | --- |
| Lieferpunkte 1–3 | Vollständig bestätigt gemäß den vorstehenden einzelnen Kausalketten, den regulären Modul- und Portfällen sowie beiden echten Adapterverträgen. |
| Tags | `make spec-abdeckung` Exit 0 und 0 Formbefunde am Schlussstand. Die regulären neuen Modul-, Port-, Layout- und Verzeichnisfälle tragen ihre geprüften Normstellen. |
| Doku-Update | Betriebsanleitung mit Austragewerkzeug, vollständiger aktueller Tabellenprüfung, Ergebnis und Abstellpflicht bestätigt. |
| Gates, Stempel und Durchstiche | Tatsächlicher vollständiger Schlusslauf, fünf Integrationseinheiten PASS und gültige Stempel. Beide regulären serialisierten Abschluss-E2E-Targets auf produkt- und testidentischem Stand 206/206 PASS. |
| Review | Vorangegangene Produkt-, Konstruktions-, Spec-/ADR- und gezielte Fixture-Reviews liegen unter `docs/reviews/`. Die konkreten F-1/F-2 des Produktreviews sind geschlossen. |
| Closure-Notiz, Register, Risiken | Der Planner übernimmt die bestätigten Ergebnisse, die tatsächlichen Laufdauern einschließlich Wiederholung, den Lerneintrag und die Folge-Slices in §7 und Beobachtungs-Register. §6-Risikoausgang ist benannt. Diese Lifecycle-Artefakte und Abschlussgate auf `main` sind der nächste Closure-Schritt. |
| Drei Paarungen | Die Prüfung gehört gemäß DoD zur Wellen-Closure. |

## Verdikt

**V-1 geschlossen.** Die sechs fachlich und technisch vollständig bestätigten konstruktiven Nachweisketten
sind auf dem abschließenden Produktstand nach der ausdrücklich angenommenen Entscheidung und Spezifikation R2
verbindlich. Alle sechs technischen Kausalaussagen, reguläre Wirkungs- und Fehlerausgänge, die lokalen
trennenden technischen Gegenbelege und die realen Adapter- und Modulbeobachtungen sind für den gelieferten
Geltungsbereich bestätigt. Der letzte Reviewbefund der Vorrang-Fixture ist behoben und beide regulären
seriellen E2E-Targets haben vollständig bestanden. Es besteht kein offener fachlicher oder technischer
Verifier-Befund für diesen Slice. Alle übrigen Norm- und Wirkungsaufträge der benannten Folge-Slices gelten.

**Abschlussfreigabe zur Lifecycle-Closure.** Der Planner vervollständigt §7, Registerbelege, DoD-Markierungen
und Statusführung gemäß dem festgehaltenen Prüfstand. Nach Integration und Lifecycle-Wechsel ist das Gate auf
`main` zu bestätigen. Alle geprüften Produkt- und E2E-Commits bleiben in der integrierten Geschichte erhalten.
