# Verifikation von slice-191 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Zitierform.** Slice-Kennungen bezeichnen den Plan unabhängig vom Lifecycle-Pfad. Hashes halten die jeweils
geprüften Stände fest.

**Gegenstand:** Implementierungsstand `6c0270d1` auf `slice-191` gegen den Vorgänger `57345ac7` auf `main`.
`b46cccd6` präzisiert allein den Prüfgegenstand im Erstbericht und hat dieselben Implementierungsdateien.

**Eingang:** Slice-Plan §§1–7, `AGENTS.md` §6, Workflow Schritte 18 und 21–25, die verbindlichen Festlegungen
von `slice-226`, der Erstbericht und der Nachreview zu F-1 bis F-3.
[Plan-Review](2026-12-07-slice-191.md) · [Code-Review](2026-12-07-slice-191-code-review.md) ·
[Nachreview](2026-12-07-slice-191-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `b46cccd636f3ad10481165706164183b45aa0627`. `d-check`, Architektur- und SOLID-Prüfung meldeten null Befunde. Beide JDK-Varianten von `blf-testing` liefen mit `PASS`. `make contract-test` meldete `PASS` für alle 496 Fälle, und Stempelprobe und Stempelprüfung waren erfolgreich. Log `open-iam-slice-191-corrected-gates.log`. |
| JDK 21, Testkit-Bericht | Frischer Bericht aus dem Gate-Lauf auf `b46cccd6`. `ContractGateTest` mit acht Tests, `PolicyViolationTest` mit 239 und `ModuleScopeViolationTest` mit 24. Alle ohne Fehler oder Auslassungen. Der separat eingesehene JSON-Bericht weist `PASS` für `ISO-01` aller sechs Vertragskennungen und für `CVP-CT-01` der Vorschau aus, jeweils mit `modul=memory` und `teil=null`. |
| `make durchstich` | Exit 0 auf `6c0270d1b1f97a5b5173235e1c22fac93a5341c0`, separater Docker-Arbeitsbaum. Log `open-iam-slice-191-durchstich.log` zeigt `BUILD SUCCESSFUL`. |
| `make durchstich-keycloak` | Exit 0 auf `6c0270d1b1f97a5b5173235e1c22fac93a5341c0`, separater Docker-Arbeitsbaum. Log `open-iam-slice-191-durchstich-keycloak.log` zeigt `BUILD SUCCESSFUL`. |
| `make durchstich-ganzer-weg` | Exit 0 auf `6c0270d1b1f97a5b5173235e1c22fac93a5341c0`, separater Docker-Arbeitsbaum. Log `open-iam-slice-191-durchstich-ganzer-weg.log` zeigt `BUILD SUCCESSFUL`. |
| `git diff --check 57345ac7 b46cccd6` | Exit 0 und leere Ausgabe im Verifier-Kontext. `git merge-base` bestätigt `57345ac7` als gemeinsamen Vorgänger. |

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| Öffentliche Verträge nach SPEC-388 Nr. 1 | Die sechs Schnittstellen liegen in `blf-api`. Guard und Vorschau verwenden die festgelegten Änderungsprojektionen, `RightsCheck` meldet geprüfte Akteurseinträge, und der Compiler führt `TransactionScope` für beide Operationen. Die drei Zugriffsdatenquellen verwenden `tx` und `tenantId` mit den vorgesehenen Ergebnisformen. |
| Vorgeschriebene Fälle grün und Gegenproben rot, Soll-Liste und Registrierung | `PolicyMemoryContracts.modules` registriert sechs öffentliche Kataloge und meldet eine doppelte Kennung beim Eintragen. `ContractGateTest` prüft die exakte Zuordnung und Fallmenge, getrennte Kataloge, vollständige Fälle ohne `teil` und die Abweisung der Doppelregistrierung. `PolicyViolationTest` prüft die den Vertragsverletzungen zugeordnete Fehlermenge und die fachlichen Fehlermarker. `ModuleScopeViolationTest` prüft die Bindung und die Abweisung vor Datenzugriff je betrachteter Operation. Die tatsächliche Ausführung ist in den Sensor-Belegen ausgewiesen. |
| `make gates` grün | Exit 0 auf `b46cccd6`. Der Lauf erfasst den Code von `6c0270d1`. |
| Fachlicher Review unter `docs/reviews/` | Der Erstbericht liegt vor. Der unabhängige Nachreview zu `6c0270d1` bestätigt die Behebung von F-1 bis F-3. Der Diff gegen `57345ac7` berührt `spec/` nicht. |
| Doku-Update zum öffentlichen Vertrag | Die Anwenderdokumentation führt die sechs Einstiege, Fallkennungen und erforderlichen Beobachtungsmittel. Die Sensor-Zeile und Beschreibung von `make contract-test` halten die Fallbindung fest. [Anwenderdokumentation](../user/eigenen-adapter-schreiben.md#modulverträge-der-rechteprüfung-prüfen) · [Harness](../../harness/README.md#sensors-feedback-gates). |
| Closure-Notiz und Steering-Loop-Lerneintrag | §7 enthält Platzhalter. Planner-Closure. |
| Beobachtungs-Register | §7 enthält den Platzhalter für Registerbeleg oder Angabe ohne Beobachtung. Planner-Closure. |
| Jedes Risiko aus §6 mit Ausgang | Beide Ausgänge stehen aus. Planner-Closure. |
| Drei Paarungen | Anker, Folge-Slice und Register sind im Rahmen der Planner-Closure zu verknüpfen. Die nächste Welle-Closure prüft die Paarungen. |

## Fälle gegen Spezifikation

Bezug sind
[SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 a) bis f), [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1 und
[SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
Nr. 2.

| Vertrag und Fall | Geprüfte Abdeckung |
|---|---|
| `RightsChangeGuard` · `ISO-01` | Verschiedene Modellentscheidungen bei denselben Kennungen in A und B, geprüfte und ungeprüfte Akteurseinträge, leere Menge ohne aktives Modell, gleiche Antwort für fremde und unbekannte Referenz. Die Teilproben unterscheiden fremde Instanz, verbrauchtes Handle, beendete Transaktion und abweichenden Geltungsraum. |
| `PolicyModelCompiler` · `ISO-01` | Vollständige Paketreferenz mit Digest, A/B und Installation, fehlende Stände und Nichtmodell, Kandidat vor und nach Entgegennahme. Der Nachreview bestätigt den fachlichen Modellprüffall mit wirksamem Relationspfad. Beide Operationen prüfen die verbindlichen Scope-Konflikte. |
| `CalculatedValuePreview` · `ISO-01`, `CVP-CT-01` | Beide Wertesichten, `pending`, Aufwandsgrenze und fehlende Referenzen. Beide Mandanten besitzen Werte und Versionen sowie Aufträge, Ereignisse und Audit. `CVP-CT-01` vergleicht unabhängige Snapshots vor und nach dem Commit. Die Gegenproben belegen die Unverändertheit einschließlich bestehender Aufträge in A. |
| `EffectiveRoleSource` · `ISO-01` | `effective` und `unended` für A und B, Intervallgrenzen und offene Anfragen, leere Ergebnisse für fremde und unbekannte Identitäten. |
| `PlannedRelationSource` · `ISO-01` | Eigene Vormerkungen und offene Anfragen, lokaler Ausschluss bei gleicher Anfragekennung, Zusammenführung gleicher Tripel und leere Ergebnisse für fehlende Identitäten. |
| `ResponsibilitySource` · `ISO-01` | Beide Richtungen mit eigenen Paaren und Ruhekennzeichen, Gesamtzahl einschließlich ruhender Paare und leere Ergebnisse bei fehlenden Kennungen. |
| Scope-Proben innerhalb `ISO-01` | Der gemeinsame Zugriffszähler beobachtet ab dem geprüften Aufruf. Das Orakel bindet exakten Ausnahmetyp, Meldung ohne Kennungen und Abweisung vor Zugriff. Guard und Vorschau prüfen fremde Objektinstanzen. |

## Plan gegen Diff und Entscheidungen

Der Diff liefert Deklarationen und unterstützende Typen in `blf-api`, öffentliche Testkit-Einstiege im Hauptquellsatz
von `blf-testing`, Registrierung und Doubles im Testquellsatz, die beiden Dokumentationsänderungen und Laufbelege.
Die DoD hält die Grenzen der Vorgänger `slice-163`, `slice-182` und `slice-226` ein. Die vier Policy-Ports und
`PolicyQueryPort` samt `ISO-10` behalten ihre Kataloge. Der Signaturstand, der vollständige Abgleich beider
Verzeichnisse und die Exit-Zuordnung bleiben in `slice-147` abnehmbar. Die produktive Anbindung gehört zu
`wave-004-kern` und `wave-005-iam`.

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) | Die Modulverträge ergänzen die Arbeit mit der Lesesicht des Aufrufers und haben ein eigenes Vertragsverzeichnis. Die bestehenden Policy-Port- und Query-Verträge bleiben in ihren Katalogen. |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | Der Guard-Fall nimmt den Rechtezähler vor `open`. `check` erhält das spätere Delta und die Akteure in derselben Transaktion. Die Vorschau hält die eigene Schreibfreiheitszusage fest. |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) | Die API nimmt die Transaktion des Aufrufers entgegen. Das Testkit umschließt den Aufruf mit der `UnitOfWork` und beobachtet den Vorschauzustand nach der bestätigten Transaktion. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Der Kotlin-Diff macht alle drei Durchstich-Läufe nach Nr. 3 a) zur Pflicht. Die Belege stehen im Sensor-Abschnitt. |

## Befunde und Verdikt

Die bisherige Stempelfassung im geprüften Commit führt für die Vorschau noch `ISO-03`. Der korrigierte Lauf hat
seine Stempel und Berichte erzeugt. Der frische Bericht und der zusammengeführte Gate-Bericht belegen `CVP-CT-01`
für den korrigierten Stand. Die erzeugten Stempel und Berichte gehören zum Integrationsstand.

**Verdikt:** Die fachlichen Lieferpunkte, der unabhängige Code-Review mit Nachreview und alle Pflichtläufe der
Verifikation sind belegt. Es gibt keinen offenen Befund zur fachlichen Lieferung. Die Closure folgt am integrierten
Stand auf `main`. Die vorgesehene Integration bewahrt die geprüften Commit-Hashes. Der Planner prüft den integrierten
Stand und erledigt die in der DoD ausgewiesenen Closure-Pflichten.
