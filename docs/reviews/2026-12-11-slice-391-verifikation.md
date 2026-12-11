# Verifikation zu slice-391 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Festlegungen des Architect-Durchgangs und Spezifikation
(Modul 11). Die Frage ist „Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-391`, Zweig `slice-391`, verifizierter Stand `bbdd424c4`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

**Eingangs-Kontext:** slice-391 §1 bis §3 und §6; `SPEC-385` Nr. 4 und 6, `SPEC-386` Nr. 1, 4 a), 4 g), 5,
`SPEC-388` Nr. 1 a) und d), `SPEC-460` Nr. 7 und 10;
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md);
Code-Review des Slice (Freigabe, nur INFO; hier nicht wiederholt).

## Selbst gefahrene Sensoren

| Sensor | Ergebnis |
|---|---|
| `make gates` auf `bbdd424c4` | **rot**: `make docs-check-host` meldet 4 Befunde `id-unlinked` in `docs/reviews/2026-12-11-slice-391-review.md` Zeile 29 und 30 (zwei ADR- und zwei LH-Kennungen im Eingangs-Kontext ohne Link) |
| `make -k gates` (alle übrigen Gates trotz des roten) | grün: environment, build-tools, baseline, architecture-check und -fixtures, solid-check und -fixtures, contract-test (PASS, 0 FAIL), coverage-check (`blf-policy` Zeilen 95.9 %, Untergrenze 95 %), stempel-check; die Stempel von `blf-policy` passten und wurden übernommen, der Arbeitsbaum blieb sauber |
| `blf-policy` gezielt, `--rerun-tasks` (JDK 21): `ChangeEvaluationGuardTest`, `MutationConditionMatrixTest`, `RightsRelevanceTest`, `RightsChangeGuardTest` | 12 + 10 + 2 + 15 Fälle, 0 Fehler |

Durchstiche: nicht gefahren, nicht verlangt; sie laufen an der Closure
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).

## DoD-Konformität

| DoD-Punkt | Beleg | Urteil |
|---|---|---|
| Festlegungen Frage 1 bis 4 | §3 „Architect-Durchgang“; `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 1 a) im Diff, zwei Historien-Zeilen ohne ADR-, Slice- oder Commit-Verweis | erfüllt |
| Auswertung B1 bis B8, L3/L5/L7 durch `check`, P2c | `MutationConditionMatrixTest`; `ChangeEvaluationGuardTest` P2c ergibt `OWN_ADVANTAGE_REJECTED`, L5, L7; B6 entfällt nach Frage 4, wie die Zelle es vorsieht; Gleichlauf mit `decide` über das gemeinsame `ExpressionValues` | erfüllt |
| `check` E1 bis E8, W12 | E1 bis E6 und E8 in `ChangeEvaluationGuardTest`, E7 in `RightsRelevanceTest`, W12 in `RightsChangeGuardTest` grün | erfüllt |
| KDoc nennt Spec- bzw. LH-Stelle | in jedem neuen Fall gelesen | erfüllt |
| Mutationsproben | Tabelle K1 bis K24 in §3, Wegwerf-Arbeitsbaum, K23 mit Äquivalenzbeleg | erfüllt |
| `make gates` grün, `coverage-check` | rot allein durch `docs-check` am Review-Bericht; Code-Gates und Abdeckung grün | **nicht erfüllt** |
| Review-Report | liegt vor | erfüllt (Report selbst trägt die 4 Befunde) |
| Doku-Update `blf-api` | KDoc von `RightsChangeGuard.check` nach Frage 2 und 3 | erfüllt |
| Closure-Notiz, Register, Risiken, Paarungen | Sache der Closure | offen, erwartet |

## Sicherheitsrelevante Teilsätze

| Teilsatz | Erwartung | Beleg | Urteil |
|---|---|---|---|
| P2c (L3) | `OWN_ADVANTAGE_REJECTED` statt `Allow` | Fall „Verbot vorher unbekannt und nachher falsch ist ein Vorteil“ | abgewiesen |
| P5 (E6) | `Reject(POLICY_UNAVAILABLE)` für fehlendes Objekt und Beziehungsende, unbekannt und fremd gleich | `requirePresent` vor dem Vergleich; Fall „fehlende bestehende Referenz ist POLICY_UNAVAILABLE“ | abgewiesen |
| P8 (E7) | `subject.*` und `target.*` in `activeReadReferences` | über `mutationAttributes`; Fall in `RightsRelevanceTest` | behoben |
| P9 (E8) | erreichtes `x` in `pendingCandidates` | `reached` vor der Vorschau; Fall „Kandidaten der Vorschau nennen jedes gelesene x“ | behoben |

Kein verbleibendes `Allow` an P2c, P5, P8 oder P9.

## Plan gegen Code, Spec, Lastenheft

Kein Widerspruch. Die Spec-Sätze schärfen `SPEC-386` und `SPEC-388` innerhalb der Anforderung g) ohne neue Zusage; die
Fangstelle in `outcome` folgt Frage 2 (`TransactionFailed`, `ScopeViolation`, `Error` durchgereicht, sonst
`POLICY_UNAVAILABLE`). Keine DoD-Zeile sagt zu, was §1 „Ausdrücklich NICHT“ ausschließt.

## Befunde

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | HIGH | `make gates` rot: 4 Befunde `id-unlinked` im Review-Bericht (Zeile 29 und 30). Die Kennungen dort verlinken; danach `make gates` erneut. Der Code ist nicht betroffen. |
| V-2 | LOW | Die Mutationsproben liefen auf `389ed34c4`, die Fangstelle zog danach nach `outcome` um; §3 nennt das. Keine Auflage. |

## Verdikt

**Nicht freigegeben, bis V-1 behoben ist.** Fachlich ist der Slice konform: alle Liefer-Punkte belegt, P2c, P5, P8
und P9 abgewiesen bzw. behoben, kein Widerspruch zu Spec, ADR oder Lastenheft. Blockierend ist allein das rote
`make gates` durch den Review-Bericht.

**Auflagen an die Closure:** V-1 beheben und `make gates` grün nachweisen; die drei Durchstiche fahren; Closure-Notiz
mit Lerneintrag, Register und Ausgang je Risiko aus §6.
