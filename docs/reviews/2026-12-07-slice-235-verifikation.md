# Verifikation von slice-235 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** Textstand `fbbb7335178d5f5d8550483b6d206f57b22f25fa` gegen `fc43b6f3`.
Die Verifikation las die festen Git-Objekte, den Slice-Plan und die Übergabe an den Verbraucher.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `git diff --check fc43b6f3 fbbb7335` | Exit 0 und leere Ausgabe im Verifier-Kontext. Der Diff enthält ausschließlich die Spezifikation und die vorgeschlagene Fixture-Entscheidung. |
| `make gates` | Exit 0 auf `fbbb7335` mit fester Stichprobe `test-blf-api-jdk21,test-blf-api-jdk25`. Der Lauf übernahm 42 von 44 Einheiten. Dokumentation prüfte 1.744 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Der Vertragsbericht enthält 500 übernommene `PASS` aus 369 BLF- und 131 IAM-Fällen. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Der Lauf hinterließ keine Stempeländerungen. Log `open-iam-slice-235-gates-fbbb7335.log`. |
| Unabhängiger Spec-Review | Keine Befunde auf `fbbb7335`. Der Bericht nennt den genauen geprüften Commit. [Spec-Review](2026-12-07-slice-235-spec-review.md). |
| Durchstiche | Der reine Spezifikations- und ADR-Diff fällt unter die Ausnahme nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |

## Abgleich mit der Definition of Done

| DoD aus §2 | Befund |
|---|---|
| Öffentliche Lesesicht | `FixtureReads.pendingRoleRecalculationJobs(): List<RoleRecalculationJobView>` liefert ausstehende Rollenaufträge des Fixture-Mandanten. Die Sicht führt genau `roleId: UUID` und `causes: CauseSet`. Der Aufruf liest ohne Zustandsänderung und erhält gleiche Einträge mit ihrer Häufigkeit. `forTenant(B)` liefert die Mittel im Mandanten B. Die separate BLF-Sicht `RecalculationJobView` bleibt den Aufträgen für berechnete Attribute zugeordnet. [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 2 d) (2) a) und b) · [SPEC-489](../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge). |
| Vorgeschlagene Fixture-Entscheidung | Nr. 3 führt beide Sichttypen unter Lesen und verweist für den Rollenauftrag auf die genaue Stelle der Spezifikation. Der Status lautet in beiden Ständen `Proposed`. [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md#entscheidung). |
| Übergabe zu `ROL-SC-15` | `slice-202` §4 fordert den abgeschlossenen Spezifikationsstand auf `main`. Slice-235 §3 nennt das Orakel für Freigabe, reine Metadatenänderung, Bearbeitung und leeren Folgeaufruf. Mit der Closure erhält der Verbraucherplan den Verweis auf den abgeschlossenen Stand und die Ablösung der bisherigen Annahme aus `slice-183`. |
| Closure, Beobachtung, Risiken und Verknüpfungen | Der Planner-Entwurf nennt Lerneintrag, Registerbeleg, Verbraucher und beide Risikoausgänge. Die Veröffentlichung dieser Belege, die Übernahme auf `main` und der Lifecycle-Move folgen in der Closure. |

Für die Übergabe sieht `ROL-SC-15` nach Freigabe der Berechtigungsänderung einer Rolle mit einer wirksamen
Zuweisung genau einen zusätzlichen Auftrag für diese Rolle. Seine Urheber umfassen `APPROVAL` und die erwarteten
ActorRecords des Vorschlagenden und Freigebenden. Eine reine Metadatenfreigabe fügt keinen Auftrag hinzu.
`work.runDue` mit `ROLE_RECALCULATION` für Mandant A bearbeitet den Auftrag. Der Folgeaufruf meldet
`processed = 0` und `more = false`.
[Auftragsanlass](../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung) ·
[Urheber](../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) ·
[Hintergrundarbeit](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module).

Der Diff bleibt bei der lesenden Testkit-Sicht. Slice-202 trägt Kotlin-Typen und Fixture-Einstieg, `ROL-SC-15`,
Speicher-Doubles und Gegenproben. Wiederanlauf und Transaktionsatomarität liegen außerhalb dieses Orakels.

## Verdikt

Die Textfestlegung, der unabhängige Spec-Review und der Gate-Lauf sind belegt. Die Planner-Closure veröffentlicht
den Registerbeleg, bindet den Verbraucherplan an die neue Lesesicht und integriert den geprüften Stand auf `main`.
