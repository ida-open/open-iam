# Review-Report: slice-199 — AccessRequestPort — 2026-12-07

**Review-Art:** Code-Review gegen den Slice-Plan und die Verträge der Zugriffsanfrage, ihrer Genehmigung und der
Testkit-Fixture.

**Gegenstand:** `AccessRequestPort` aus slice-199. Implementierungscommit `74c4df6a7`, Dokumentationscommit
`db2e1201f`, Stempelcommit `ca825f56a`, gelesen auf `main` bei `ebf78e49`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-199 §§1 und 3, Vorgänger `slice-194`, Folgegrenzen der Freigabe und Implementierungsumfang.
  [AGENTS.md](../../AGENTS.md).
- [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung),
  [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
  Nr. 2, [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid),
  [ARC-077](../../spec/architecture.md#arc-077).
- [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| ARQ-F-1 | MEDIUM | `ARQ-SC-09` zeichnet `decide` sofort nach `submit` auf und erwartet nach `dueAt` weiterhin das gespeicherte Ergebnis. Bei 14 Tagen Antragsfrist und sieben Tagen Aufbewahrung ist die Kennung abgelaufen. Ein konformer Adapter muss den Aufruf dann neu prüfen und kann das erwartete Replay-Ergebnis nicht liefern. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4 und 7 und [SPEC-323, SPEC-444](../../spec/specification.md#3-defaults-und-konstanten) | [CommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CommandScenarios.kt) · `run.fixture.setNow(view.dueAt.plusSeconds(1))` und `run.decide(view, commandId = "stop") == done` | nein, der aktuelle `CommandGuard` im Speicher hat keine Aufbewahrungsfrist | Wiederholungsorakel liegt außerhalb der Aufbewahrung |
| ARQ-F-2 | MEDIUM | `MemoryAccessRequests.approve` übernimmt die Zustimmung ohne erneute Sachprüfungen nach SPEC-310 Nr. 3 b). Ist zum Beispiel die für einen `REVOKE` beantragte Zuweisung bei der Zustimmung bereits beendet, kann ein gleichartig fehlerhafter Adapter die Anfrage trotzdem genehmigen und `ARQ-SC-04` bestehen, dessen Teil-Vermerk diese Grenze nicht nennt. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 3 b) und Nr. 4 e), [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 2 c) | [MemoryAccessRequests.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryAccessRequests.kt) · `private fun approve(c: SecurityContext, e: RequestEntry)` und `val approval = approvalOf(c, e, number)` | nein, der öffentliche Fall ändert keine Zuweisung zwischen Antrag und Entscheidung | Sachprüfung auf aktuellem Stand ohne Fall |
| ARQ-F-3 | MEDIUM | `ARQ-SC-08` prüft das zeit- und stufenabhängige Leserecht benannter Genehmigender ausschließlich über `get`. Ein Adapter, der diese Anfragen über `list` auch nach einer Zustimmung oder nach `dueAt` weiter ausgibt, besteht das Listenorakel. Die Kataloggegenproben `GET_NAMED_*` können bereits am `get`-Aufruf fehlschlagen. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 7 d), [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | [ReadScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReadScenarios.kt) · `readsAsNamedApprover(run, named, second, view)` und `listsWhatTheCallerMayRead(run)`, [ApprovalCatalog.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ApprovalCatalog.kt) · `RequestDefect.GET_NAMED_AFTER_DUE to listOf(8)` | nein, der vorhandene Fall liest die benannte Stufe allein über `get` | Stufenabhängiger Datenschutz nur am Einzelabruf geprüft |
| ARQ-F-4 | MEDIUM | Die öffentliche Fixture regelt die Testuhr, aber der Aufbauvertrag legt den Stillstand des Governance-Workers nicht fest. Ein konformer Worker kann zwischen Zustimmung und dem geprüften `get` aus `APPROVED` nach `EXECUTED` wechseln oder eine Anfrage beim Sprung auf `dueAt` verfallen lassen. Die Orakel erwarten jeweils die Zwischenzustände ohne solche Verarbeitung. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6, [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 5 und 6, [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 2 d) | [GovernanceFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/GovernanceFixture.kt) · `interface GovernanceFixture : AccessFixture, FixtureRights`, [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `done.assignmentId == null && run.peek(done) == done` und `run.refused("approve $label", view)` | nein, das Speicher-Double hat keinen Governance-Worker | Zwischenzustand ohne kontrollierte Verarbeitung |
| ARQ-F-5 | MEDIUM | `ARQ-SC-03` prüft Doppelanträge gegen `REQUESTED`. Ein Adapter mit einer Duplikatschranke allein für diesen Zustand besteht den Fall, obwohl die bestehende Anfrage auch in `APPROVED` bis zu ihrer Ausführung offen ist. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 2 und Nr. 2 b) | [SubmitScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/SubmitScenarios.kt) · `checksTheOpenRequests` und `run.refused("zweiter submit derselben Identität, Rolle und Art", first)` | nein, die Gegenprobe zur allgemeinen Duplikatschranke trifft bereits bei `REQUESTED` | Offener Zustand im Duplikatorakel nicht abgedeckt |
| ARQ-F-6 | MEDIUM | `ARQ-SC-01` erwartet die Standardfrist von 14 Tagen ohne entsprechende Vorbedingung der öffentlichen Fixture. `ARQ-SC-04` stellt außerdem vor einer erlaubten Zustimmung die Uhr genau einen Tag vor, obwohl bei zulässiger eintägiger Frist genau dann `dueAt` erreicht ist und die Zustimmung abgewiesen werden muss. | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 3 und 4, [SPEC-323](../../spec/specification.md#3-defaults-und-konstanten) | [SubmitScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/SubmitScenarios.kt) · `view.dueAt == FIXED_NOW.plus(days(14))`, [DecideScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideScenarios.kt) · `run.fixture.setNow(FIXED_NOW.plus(days(1)))` vor `approvesTheSecondStage` | nein, das Speicher-Double verwendet die Standarddauer fest | Feste Standardkonfiguration ohne Fixture-Vorbedingung |
| ARQ-I-1 | INFO | Architect-Frage 8 im Plan führt den Fehlercode eines Versionskonflikts als offen. Der allgemeine Fehlerkatalog bestimmt `OBJECT_VERSION_CONFLICT` nach bestandener Berechtigung und trägt damit das Code-Orakel von `decide` und `withdraw`. Die übrige Prüfreihenfolge der Rücknahme ist davon getrennt. | [SPEC-009](../../spec/specification.md#4-fehler-codes-und-logging-felder), [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 4 und 5 | Slice-199 §3 · „Der Code einer abgewiesenen erwarteten Version bei `decide` und `withdraw` ist nicht genannt“ | nein, Vergleich der kanonischen Quellen | Allgemeine Fehlerregel im Folgeauftrag übersehen |
| ARQ-I-2 | INFO | Der bereits bestehende gemeinsame `CommandGuard` speichert für den Inhaltsvergleich nur `content.hashCode()`. Unterschiedliche Inhalte mit demselben 32-Bit-Hash sind für das Double gleich. `ARQ-SC-09` übernimmt den Helfer, die Beurteilung einer Änderung am gemeinsamen Helfer gehört in den gemeinsamen Reviewumfang. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 3 | [GovernanceSupport.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/GovernanceSupport.kt) · `val hash = content.hashCode()` | nein, die vorhandenen Inhaltskontraste vergleichen keine gleichen Hashwerte verschiedener Eingaben | Inhaltsvergleich auf verlustreichen Hash reduziert |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ARQ-SC-01` bis `ARQ-SC-03` · Antrag, Rechte und Eingaben | Geprüft, ohne weiteren Befund. Die Selbstberechtigung folgt der Identität, und der Fall unterscheidet einen anderen Principal derselben Person. Die Eingabegrenzen und Mandantenproben bleiben in den öffentlichen Fällen sichtbar. |
| `ARQ-SC-04` bis `ARQ-SC-07` · Genehmigung, Ablehnung und Rücknahme | Geprüft, ohne weiteren Befund. Die Rücknahme unterscheidet Antragsteller, gleichnamigen Principal eines anderen Ausstellers, andere Principals derselben Person und Begünstigten. |
| `ARQ-SC-08` und `ARQ-SC-09` · Leser, Seiten und Wiederholung | Geprüft, ohne weiteren Befund. Die dokumentierten Grenzen zu Vertretung, Bündelfilter sowie Anfragen auf einzelne Zugriffe liegen außerhalb des aktuellen Umfangs. |
| Registrierung, Teil-Vermerke und Sensor | Geprüft, ohne weiteren Befund. Die Teil-Vermerke und Soll-Kennungen stehen in der gemeinsamen Registrierung. Der Berichtsbestand behält die AccessRequest-Szenarien unter `access-request`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Wiederholungsorakel liegt außerhalb der Aufbewahrung · Sachprüfung auf aktuellem
Stand ohne Fall · Stufenabhängiger Datenschutz nur am Einzelabruf geprüft · Zwischenzustand ohne kontrollierte
Verarbeitung · Offener Zustand im Duplikatorakel nicht abgedeckt · Feste Standardkonfiguration ohne
Fixture-Vorbedingung · Allgemeine Fehlerregel im Folgeauftrag übersehen · Inhaltsvergleich auf verlustreichen Hash
reduziert.

## Verdikt

**Closure-blockierend:** ja, ARQ-F-1 bis ARQ-F-6. Die Implementierung liegt bereits auf `main`.

**Übergabe:** Die Befunde gehen an den Implementer. Der Bericht hält die statische Prüfung des AccessRequest-Anteils
fest. Beobachtete Laufbelege für die Nacharbeit und die unabhängige Verifikation folgen separat.
