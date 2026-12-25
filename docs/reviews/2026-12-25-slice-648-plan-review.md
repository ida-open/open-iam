# Review-Report: Planreview slice-648 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-648 auf `main` `542b907ef`; Zweig slice-296 `cdc50b01c`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 4 a) (4), (5), (7) und d) bis f), SPEC-123, SPEC-124, SPEC-441 Nr. 4 f);
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
[ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md); Pläne slice-641, slice-642, slice-643;
`AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** der Weg von O bis zum nächsten Befehl hinter Warteschritten, der Entzug aus der Ereignisversion am
`APPLY_COMMAND` und am `EVALUATE_RULE` (slice-651), Wegwechsel und Folgeinstanz. slice-641 bringt die offene Position
und die Suche über beide Ziele. Es fehlen die Wahl im Zweifel, die Prüfung des Ziels und der Grund.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Z10 bis Z12 sind hier nicht baubar. Sie verlangen ein auf N unbestimmtes `k` neben einer offenen Position, also mit einem Eintrag in `originalState`. O trägt `k` nur dann aus der Ereignisversion, wenn keine geschriebene Position in `k` eingeht. Ob sie eingeht, sagt erst die Abfrage aus slice-642; bisher schließt jeder Eintrag die Wahl aus. | SPEC-401 Nr. 4 a) (4), (7) | Plan §3 · Z10; `ProcessStandwahl.kt` · „revocation“, Grenze | ja — Z10 | Vorgänger fehlt |
| F-2 | MEDIUM | Der Plan sagt nicht, wie der Kern erfährt, ob Zuweisung oder Relation besteht. Er kennt kein IAM. Tragfähig ist `prepare` des Handlers: `NO_EFFECT` heißt „kein Ziel“. Dann ruft der Schritt es auch für einen Befehl hinter einem Warteschritt und mehrmals, unter den Sperren des Schritts und ohne `apply`. | SPEC-401 Nr. 3 b), Nr. 4 a) (5) | Plan §3 · Z3, Z4; `Process.kt` · „ProcessCandidateCommandHandler“ | ja — Z3, Z4 | Weg nicht genannt |
| F-3 | MEDIUM | Die Folgeinstanz hängt im Code allein am Grund `ADDED_IDENTITY`. Im Zweifel steht ein anderer Grund, die Folgeinstanz bleibt aber geschuldet, wenn eine hinzugekommene Identität betroffen ist, und sonst nicht. Z1 belegt nur die erste Hälfte. | SPEC-401 Nr. 4 f), SPEC-123 | `ProcessStandwahl.kt` · „if (grund == Grund.ADDED_IDENTITY) followUp“ | ja — Z1, Z15 | Kopplung an den Grund |
| F-4 | MEDIUM | Zwei Wege in den zweiten Ausgang fehlen: Die Vorbereitung weist N ab, und der N-Zweig ist nach e) gesperrt. Heute führt die Abweisung auf O zurück, dessen Weg dann offen ist. | SPEC-401 Nr. 4 a) (5) „der erste zutreffende Punkt“ | Plan §3 | ja — Z14 | Zustandsraum unvollständig |
| F-5 | LOW | Beim Wegwechsel im Zweifel hat die offene Regel kein Ergebnis. `ProcessFieldEvidence` bildet aus einem Resultat ohne `decisionId` einen Beleg, den `ProcessDecisionProvenance` abweist. Die Datei fehlt im Plan, und Z2 nennt das Resultat nicht. | SPEC-124, SPEC-441 Nr. 4 f) | `ProcessFieldEvidence.kt` · „private fun decision“ | ja — Z2 | Datei fehlt |
| F-6 | LOW | `INVOKE_ACTIVITY` gibt es als Schritt erst mit slice-297. Der Teil von Z13 lässt sich vorher nicht aufbauen. | — | Plan §3 · Z13 | ja — `git grep` | Aufbau nicht herstellbar |

## Schnitt

| Slice | Inhalt | Start |
|---|---|---|
| slice-648 | Z1 bis Z9, Z13 mit `EMIT_EVENT`, neu Z14 und Z15 | nach slice-641 |
| neu (Q): „Entzug im Zweifel neben einem unbestimmten Attribut“, `wave-004-kern` | Z10 bis Z12, dazu C15 aus slice-643 | nach slice-648 und slice-642; eigenes Planreview |

Bis Q gebaut ist, bleibt es bei einem unbestimmten Attribut neben eigenen Schreibungen beim gescheiterten Versuch, wie
heute; ein Recht entsteht nicht. C15 gehört zu Q, weil Z10 denselben Satz braucht und C15 keine Quellmengen liest.

## Wortlaute

**§1, Ziel:** letzten Satz („Das gilt auch, wenn N …“) streichen. **Ausschlüsse, neu:**

> - Kein unbestimmtes Attribut auf N, auch nicht am `EVALUATE_RULE` — Q; ob O das Attribut aus der Ereignisversion
>   trägt, sagt erst die Abfrage aus slice-642.
> - Kein Halt vor `INVOKE_ACTIVITY` im Test — slice-297 führt den Schritt ein und ergänzt die Zelle.

**§3, vor der Matrix:**

> **Bestehendes Ziel:** Der Schritt bereitet die gefundenen Entzüge in ihrer Reihenfolge mit `prepare` vor, nach der
> Instanzsperre und mit den Urhebern von O und N. `NO_EFFECT` heißt: Das Ziel besteht nicht, der nächste folgt. Eine
> Abweisung heißt: Es besteht, und der dritte Ausgang gilt. Liegt der Entzug hinter einem Warteschritt, verwirft der
> Schritt die Vorbereitung und setzt den Weg fest. `apply` folgt allein am fälligen Befehl.

**§3, Matrix:** Z10 bis Z12 streichen; Z2, Z3 und Z13 ersetzen, Z14 und Z15 neu

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z2 | möglicher Entzug hinter einem Warteschritt, der Weg weicht vom gelaufenen ab | Weg zum Warteschritt mit diesem Grund; das Resultat der offenen Regel steht ohne `decisionId` und `processBasis`, mit den Urhebern des Wegs; nach dem Ereignis Entzug mit diesem Grund, genau einmal; ein späterer `UPDATE_OBJECT` nennt für diese Regel `NOT_EVALUATED` | Unit | nur der unmittelbar nächste Befehl zählt; Grund fehlt beim zweiten Commit; eine Kennung wird erzeugt; Resultat gilt als fehlende Herkunft |
| Z3 | zwei mögliche Entzüge, je `END_ASSIGNMENT` und `DELETE_RELATION`, der erste ohne bestehendes Ziel; beide mit Ziel | der zweite; der aus `then`; der andere bleibt; der Rechtezähler steigt genau einmal | Unit | erster ohne Prüfung; `otherwise` zuerst; verworfene Vorbereitung wirkt |
| Z13 | wie Z1, der einzige mögliche Entzug liegt hinter `EMIT_EVENT`; das Ziel besteht | `FAILED` mit `PROVENANCE_MISSING`; kein Entzug, kein Ereignis | Unit | die Suche läuft über `EMIT_EVENT` hinweg |
| Z14 | N betrifft niemand Hinzugekommenen, wirkt aber nicht: a) Vorbereitung mit `OWN_ADVANTAGE_REJECTED`; b) N-Zweig nach e) gesperrt; je mit und ohne möglichen Entzug | Entzug im Zweifel; ohne einen `FAILED` mit `PROVENANCE_MISSING` | Unit | Rückgriff auf O ohne Suche; gesperrter Zweig wirkt; `FAILED` trotz möglichem Entzug |
| Z15 | wie Z1, die fremde Änderung stammt allein von einem nicht betroffenen Dritten | Rolle endet, `REVOKED_IN_DOUBT`, keine Folgeinstanz | Unit | Folgeinstanz bei jedem Entzug im Zweifel; hinzugekommene Person wird verlangt |

**§3, Dateitabelle:** ergänzen bzw. ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessFieldEvidence.kt` (`blf-process`) | update | Beleg `NOT_EVALUATED` (Z2) |
| `ProzessEreignisgrundlageDurchstichTest.kt` statt `ProzessStandwahlPostgresTest.kt` | update | Z1, wie slice-641 |

**§3, Satztabelle:** ersetzen bzw. ergänzen

| Satz | Ausgang |
|---|---|
| (5) „Entzug im Zweifel“ Satz 1 | Z1, Z2, Z5, Z13; Teil `INVOKE_ACTIVITY`: Ausnahme, slice-297 |
| (5): der erste zutreffende Punkt | Z14 |
| Satz 5: Folgeinstanz nach f) | Z1, Z15 |
| (7), alle Sätze; `SPEC-401` Nr. 4 h), zwölftens; `SPEC-462` Nr. 3 und 4 | Ausnahme: Q, slice-643, slice-652 |
| `SPEC-124`: Resultat im Zweifel; `SPEC-441` Nr. 4 f): `NOT_EVALUATED` | Z2 |
| DoD Entzug / Audit | Z1 bis Z8, Z13 bis Z15 / Z1, Z2, Z9 |

**§3, Größe:** „etwa 9 Kotlin-Dateien“.

**§4, Start:**

> slice-641 liegt in `done/`; slice-651 ist erfüllt. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
> `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`), namentlich slice-642, slice-699
> und slice-767. Der Nutzer gibt den Bau frei.

**Rückführung „zu groß“:** „Z2 geht als eigener Slice zum Warteschritt, vor Q.“

**Andere Pläne:** slice-643: C15 an Q, im Start Q ergänzen, Satztabelle „Vermerk“ (Z12) auf Q. slice-297: Zelle „der
einzige mögliche Entzug liegt hinter `INVOKE_ACTIVITY`: `FAILED`, die Activity läuft nicht“. `wave-004-kern`: Q nach
slice-642 und slice-648.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Z1, Z4 bis Z9 | geprüft gegen SPEC-401 Nr. 4 a) (5) und SPEC-123, ohne Befund |
| Rangfolge der Gründe | eindeutig festgelegt; keine Frage an den Architect |
| `AuditProcessSelection` | neuer Wert der Aufzählung; bestehende kanonische Bytes bleiben gleich |
| slice-787 | keine Abhängigkeit in beide Richtungen |
| Halt am `EMIT_EVENT` | slice-296 hält dort schon; die weitere Suche aus slice-641 (O9) läuft darüber hinweg, hier nicht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Vorgänger fehlt · Weg nicht genannt · Kopplung an den Grund · Zustandsraum unvollständig · Datei
fehlt · Aufbau nicht herstellbar

## Verdikt

**Baubar:** in der heutigen Fassung nein. Geschnitten ja, sobald F-1 bis F-4 eingearbeitet sind, slice-641 in `done/`
liegt und der Nutzer den Bau freigibt. Eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden.
