# Review-Report: slice-199 — AccessRequestPort — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu ARQ-F-1 bis ARQ-F-9.

**Gegenstand:** AccessRequest-Teil von slice-199. Geprüfter Quellstand `cfbfab64` gegen `ebf78e49`, mit Nachschau
seit `49df22dc` und auf `e3c207a1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- Slice-199 §3 · AccessRequest-Vertragsfälle, frühere Nachschau auf `49df22dc`.
- [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md),
  [AGENTS.md](../../AGENTS.md).
- [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten),
  [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung),
  [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
  [SPEC-316](../../spec/specification.md#spec-316--persistenzschema-der-governance),
  [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals),
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid).

---

## Findings

Keine neuen Findings. Alle neun früheren AccessRequest-Befunde sind im geprüften Stand behoben.

| Befund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| ARQ-F-1 · Wiederholung außerhalb der Aufbewahrung | Drei Sekunden liegen zwischen erster Entscheidung und Wiederholung und der Fall überschreitet dabei die Antragsfrist. | [CommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CommandScenarios.kt) · `minusSeconds(2)` und `plusSeconds(1)` |
| ARQ-F-2 · Fehlende Sachprüfung auf aktuellem Stand | Die zweite Zustimmung nach Beendigung der Zuweisung wird abgewiesen. Der Antrag bleibt unverändert. Eine spätere Zustimmung mit derselben Kennung gelingt. Weitere Sachprüfungen stehen im Teil-Vermerk. | [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `rechecksTheAssignment`, [AccessRequestContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessRequestContract.kt) |
| ARQ-F-3 · Stufensicht in der Liste | `list` prüft die Sicht vor und während der Stufe, an der Frist, nach eigener Zustimmung und nach Ende. Gesonderte Gegenproben betreffen ausschließlich die Liste. | [ReadScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReadScenarios.kt) · `listsNamed`, [ApprovalCatalog.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ApprovalCatalog.kt) · `LIST_NAMED_AFTER_APPROVAL` |
| ARQ-F-4 · Unkontrollierte Hintergrundverarbeitung | Der Fixture-Vertrag hält Zeitsteuerung und Ausführungs-Worker während der Fälle an. | [GovernanceFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/GovernanceFixture.kt) |
| ARQ-F-5 · Duplikat während `APPROVED` | Der zweite Antrag wird abgewiesen. Der bereits genehmigte Antrag bleibt unverändert. Eine eigene Gegenprobe prüft die Schranke für `APPROVED`. | [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt), [ApprovalCatalog.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ApprovalCatalog.kt) · `DUPLICATE_IGNORES_APPROVED` |
| ARQ-F-6 · Konfiguration der Antragsfrist | Die Fixture nennt die Standardfrist von 14 Tagen. Zeitpunkte nahe der Frist werden aus dem gespeicherten `dueAt` berechnet. | [GovernanceFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/GovernanceFixture.kt), [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) |
| ARQ-F-7 · Fremde Identitätsangabe bei Mandantenprobe | Die Kontexte für Mandant B tragen keine Identitätskennung aus A. Die Fälle prüfen Abweisung und leere Liste auch nach Berichtigung der Kontexte. | [ReadScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReadScenarios.kt), [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `tenant = TENANT_B, identified = false` |
| ARQ-F-8 · Identitätsprüfung nach Inhaltsvergleich | Die Wiederholung prüft inaktive und abweichend gebundene Identitäten auch bei geändertem Inhalt. Ein aktiver `SERVICE` erreicht den Inhaltsvergleich und wird bei gleichem Inhalt in der Sachprüfung abgewiesen. | [CommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CommandScenarios.kt) · `checksTheReplayIdentity`, [GovernanceSupport.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/GovernanceSupport.kt) · `beforeReplayComparison` |
| ARQ-F-9 · Gültigkeitsende vor zweiter Zustimmung | Am Zeitpunkt `validTo` weist der Port die Zustimmung bei noch gespeichertem `ACTIVE` ab. Der Antrag und die Zuweisungsversion bleiben unverändert. `e3c207a1` beendet danach den abgelaufenen Datensatz und gibt so den Persistenzschlüssel für die anschließende Neuanlage frei. Die Zustimmung mit derselben Kennung gelingt. | [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `endAssignment(expiring)`, [MemoryAccessRequests.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryAccessRequests.kt) · `assignmentOf`, [AssignmentGate.kt](../../iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt) |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neue ressourcengebundene Fixture-Erlaubnis | Geprüft, ohne AccessRequest-Befund. Die neuen Aufrufe von `FixtureRights.allow` verwenden ausschließlich Kampagnenaktionen. `AccessRequestPort` bezieht die Aufrufrechte weiterhin aus dem Kontext. |
| AccessRequest-Gegenproben und Speicher-Zuweisungsprüfung | Geprüft, ohne weiteren Befund. Die Kampagnenänderung berührt die AccessRequest-Einträge des Katalogs und die Gültigkeitsprüfung im Speicheradapter nicht. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein, für den geprüften AccessRequest-Teil.

**Übergabe:** `make gates` meldete auf dem geprüften Quellstand laut Laufleitung Exit 0. Die unabhängigen
Stichproben standen bei der Nachschau noch aus. Dieser statische Review hat keine eigenen Läufe ausgeführt.
