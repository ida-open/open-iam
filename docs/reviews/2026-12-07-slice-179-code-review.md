# Review-Report: slice-179 — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-179`, Diff `41ca035a..ff5c988f`, geprüft an `ff5c988f748bca1f8f7fd9f9b8304519d8569be6`.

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

**Eingangs-Kontext**

- `slice-179` §1 und §3, [AGENTS.md](../../AGENTS.md) und die Vorbefunde des Reviews zu `slice-140`.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [SPEC-299, SPEC-352 Nr. 1 und 7 g), SPEC-420 und SPEC-486](../../spec/specification.md),
  [ARC-071](../../spec/architecture.md#arc-071).
- [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) zur Sensorbindung.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die erfolgreichen Aufrufe der Sammelarbeit in `BGW-SC-01` und `BGW-SC-02` folgen auf die Anlage zweier aktiver Mandanten. Eine Umsetzung, die fällige Installationszeilen bei leerem Mandantenregister überspringt und `(0, false)` meldet, besteht die Vertragsfälle. | `slice-179` §3, `SPEC-352` Nr. 1 und 7 g), `SPEC-486` Tabelle und Nr. 1 a), Reviewer-Skill „Tragende Stelle ohne Fall“ | `BackgroundWorkScenarios.kt` · `nothingDue`, `oneGroupWithRest`, jeweils `setUp(A to TenantState.ACTIVE, B to TenantState.ACTIVE)` | ja — `make contract-test` mit fälligen Installationszeilen bei leerem Mandantenregister und eingespielter Voraussetzung eines aktiven Mandanten | Installationsszenario verdeckt Mandantenabhängigkeit |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| API und Fixture | Die neue Arbeitsart folgt auf alle bisherigen Werte. `BackgroundWorkFixture`, `BackgroundWorkPort` und `WorkScope` behalten ihre Signaturen. Die zusätzlichen Fixture-Mittel sind an `ownedWork` gebunden. Engine und Prozess bestehen im Eigentumsfall mit einer reinen `BackgroundWorkFixture` als Aufbau. |
| Gruppengröße und Bestand | `BGW-SC-02` leitet die Grenze aus `groupSize` ab und prüft eine exakte Gruppe, eine Gruppe mit Rest und die letzte Zeile. Ergebnis, die bearbeiteten Kennungen und die danach noch fällige Menge werden getrennt gelesen. Das Double initialisiert und verarbeitet diese Zeilen in einem eigenen Installationsbestand. |
| Scope und Eigentum | `BGW-SC-05` prüft fremde Sammelarbeit auch im gültigen `Installation`-Scope. Für die eigene Sammelarbeit werden `Tenant(A)` und `AllTenants` mit einer fälligen Installationszeile abgewiesen. Nach jeder Abweisung prüft der Fall fällige und bearbeitete Kennungen. |
| Zuordnung der Gegenproben | Der Katalog ordnet das falsche Leerergebnis `BGW-SC-01` zu. Übergröße, fehlendes `more` und Scheinergebnis ohne Zustandsänderung gehören zu `BGW-SC-02`. Beide akzeptierten Mandanten-Scopes, Änderung trotz Abweisung sowie Annahme der fremden Arbeit im gültigen Scope gehören zu `BGW-SC-05`. Die Zuordnung wurde am Ausführungspfad gelesen. |
| Bestehende Fälle und Dokumentation | Mandantenarbeit bleibt in den bisherigen Fällen. `BGW-SC-03` benennt in seiner Fallgrenze die Parallelitätsprüfung im Mandanten. Die neue Arbeit hat keinen eigenen Parallelitätsfall. Adapter-Dokumentation und Sensorzeile bilden den Fixture-Zusatz ab. Der Plan weist die fachlichen Audit- und Fensterregeln der späteren Umsetzung zu. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Installationsszenario verdeckt Mandantenabhängigkeit.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft das Orakel für die ausschließlich installationsweite Arbeit.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
Gate-Ausführung und Verifikation sind getrennte Nachweise.
