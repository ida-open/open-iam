# Review-Report: slice-199 — AccessRequestPort — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu ARQ-F-1 bis ARQ-F-6.

**Gegenstand:** AccessRequest-Teil von slice-199. Geprüfter Checkpoint `49df22dc` gegen `ebf78e49`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-199 §3 und [erster Code-Review für AccessRequest](2026-12-07-slice-199-access-review.md#findings).
- [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten),
  [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung),
  [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
  [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals),
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid),
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| ARQ-F-7 | MEDIUM | Die Proben für B ändern den Mandanten des Aufrufs und behalten standardmäßig die ausschließlich in A hinterlegte Identitätskennung im Kontext. In B fehlt die Zuordnung, deshalb muss ein konformer Port bereits `IDENTITY_CONTEXT_MISMATCH` liefern. Die Proben erwarten erst das jeweilige Ergebnis der Operation oder ihrer fachlichen Prüfung. | [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals) Nr. 3 b), [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 2 d) | [AccessCast.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessCast.kt) · `identified: Boolean = true`, [ReadScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReadScenarios.kt) · `run.reader.context(REQ_READ, tenant = TENANT_B)`, entsprechend `submit`, `decide` und `withdraw` | nein, die Speicher-Fixture übernimmt die genannte Identitätskennung unmittelbar | Mandantenprobe mit fremder Identitätsangabe |
| ARQ-F-8 | MEDIUM | Im neuen Replay-Zweig wird die Inaktivität des zugeordneten Principals nach dem Vergleich des Inhalts geprüft. Der Fall wiederholt mit inaktiver Identität nur den gleichen Inhalt. Das Double kann mit abweichendem Inhalt `COMMAND_ID_CONFLICT` liefern, wo die Identitätsprüfung `ACCESS_DENIED` verlangt. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 2 a) bis c) | [GovernanceSupport.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/GovernanceSupport.kt) · `if (known.first == content)` vor `replayCheck()`, [CommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CommandScenarios.kt) · „Wiederholung von decide mit inaktiver Identität“ | nein, der aktuelle Fall prüft die Zustandsänderung und den Inhaltskonflikt getrennt | Identitätsprüfung nach Inhaltsvergleich |
| ARQ-F-9 | MEDIUM | Die neue Prüfung des Zuweisungsbestands vor `APPROVE` berücksichtigt allein den gespeicherten Zustand `ACTIVE` oder `SCHEDULED`. Ist `validTo` bereits erreicht und der Worker wie vorgesehen angehalten, ist eine noch als `ACTIVE` gespeicherte Zuweisung fachlich beendet. Eine Zustimmung zu `REVOKE` kann dann trotzdem gelingen. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 3 b) und Nr. 4 e), [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 6 | [MemoryAccessRequests.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryAccessRequests.kt) · `private fun assignmentOf` und `!assignmentOf(e.identityId, e.roleId)`, [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `run.fixture.endAssignment(assignment)` | nein, der neue Fall beendet die Zuweisung ausdrücklich und beobachtet keinen fristabgelaufenen Datensatz im gespeicherten Zustand `ACTIVE` | Zuweisungsbestand ohne Auswertung des Gültigkeitsendes |

| Erstbefund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| ARQ-F-1 · Wiederholungsorakel liegt außerhalb der Aufbewahrung | Behoben. Die erste Entscheidung liegt zwei Sekunden vor `dueAt`, die Wiederholung eine Sekunde danach. Drei Sekunden bleiben innerhalb der Aufbewahrung. Die Gegenprobe für eine erneute Fristprüfung bleibt dem Fall zugeordnet. | [CommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CommandScenarios.kt) · `view.dueAt.minusSeconds(2)` und `view.dueAt.plusSeconds(1)` |
| ARQ-F-2 · Sachprüfung auf aktuellem Stand ohne Fall | Der ursprüngliche Anlass ist gedeckt. `ARQ-SC-04` beendet die Zuweisung zwischen erster und zweiter Zustimmung und prüft anschließend unveränderten Antrag sowie Wiederverwendbarkeit der Kennung. Weitere Sachprüfungen stehen im Teil-Vermerk. ARQ-F-9 betrifft die Gestalt einer nur nach Zeit beendeten Zuweisung. | [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `rechecksTheAssignment`, [AccessRequestContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessRequestContract.kt) · „weitere Sachprüfungen“ |
| ARQ-F-3 · Stufenabhängiger Datenschutz nur am Einzelabruf geprüft | Behoben. `list` prüft die wechselnde Sicht vor der Stufe, in der offenen Stufe, an der Frist, nach eigener Zustimmung und nach Ende. Vier gesonderte Listen-Gegenproben greifen ausschließlich beim Listenpfad. | [ReadScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReadScenarios.kt) · `listsNamed`, [ApprovalCatalog.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ApprovalCatalog.kt) · `LIST_NAMED_AFTER_APPROVAL` |
| ARQ-F-4 · Zwischenzustand ohne kontrollierte Verarbeitung | Behoben. Die öffentliche Fixture und ihre Entwicklerdokumentation halten Zeitsteuerung und Ausführungs-Worker während der Fälle an. Das entspricht dem Aufbau ohne Hintergrundarbeit für diese Zustandsprüfungen. | [GovernanceFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/GovernanceFixture.kt) · „Zeitsteuerung und Ausführungs-Worker bleiben während der Szenarien angehalten“ |
| ARQ-F-5 · Offener Zustand im Duplikatorakel nicht abgedeckt | Behoben. Der neue Antrag auf dieselbe Rolle im Zustand `APPROVED` muss scheitern, während der genehmigte Antrag unverändert bleibt. Eine Gegenprobe nimmt nur `APPROVED` aus der Duplikatschranke. | [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `zweiter submit während APPROVED`, [ApprovalCatalog.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ApprovalCatalog.kt) · `DUPLICATE_IGNORES_APPROVED` |
| ARQ-F-6 · Feste Standardkonfiguration ohne Fixture-Vorbedingung | Behoben. Die Fixture nennt die zulässige Standardfrist von 14 Tagen ausdrücklich. Zeitpunkte späterer Zustimmungen werden aus der konkret gespeicherten Frist abgeleitet und liegen zwei Sekunden davor. | [GovernanceFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/GovernanceFixture.kt) · „Standard von 14 Tagen“, [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `first.dueAt.minusSeconds(2)` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Versionsfehler und `REJECT` nach eigener Zustimmung | Geprüft, ohne Befund. Der Plan verweist auf den allgemeinen Versionsfehler. Der neue Fall unterscheidet eine weitere Zustimmung von der Ablehnung einer offenen Stufe nach eigener früherer Zustimmung. |
| Gemeinsamer Inhaltsvergleich für neue AccessRequest-Aufrufe | Geprüft, ohne eigenen AccessRequest-Befund. Der Speichervergleich verwendet den strukturellen Inhalt und die Gegenprobe kontrastiert verschiedene Texte mit gleichem JVM-Hash. |
| Aufrufdokumentation und Sensorbindung | Geprüft, ohne weiteren AccessRequest-Befund. Fixture-Voraussetzungen und Fälle sind genannt. Die Entscheidung zur Rezertifizierungs-Fixture liegt außerhalb dieser Nachschau. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Mandantenprobe mit fremder Identitätsangabe · Identitätsprüfung nach
Inhaltsvergleich · Zuweisungsbestand ohne Auswertung des Gültigkeitsendes.

## Verdikt

**Closure-blockierend:** ja, ARQ-F-7 bis ARQ-F-9. Die Erstbefunde sind an den bezeichneten Stellen bearbeitet.

**Übergabe:** Dieser Bericht hält die statische Prüfung dokumentierter und neuer AccessRequest-Orakel fest. Gates
und Stichproben des Checkpoints wurden vom Implementer als grün gemeldet und im Review nicht erneut ausgeführt.
Laufbelege für die nachgelagerte Korrektur stehen aus.
