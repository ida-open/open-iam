# Review-Report: slice-240 — 2026-12-08

**Review-Art:** Code. Vertragsfälle und Mutationskatalog gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-240`, `4ec3a7a2..4c945f915`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-240` §1–3, `slice-168` und `slice-216` an der Grenze zum späteren E2E-Nachweis.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), `ARC-061`, `SPEC-236` Nr. 5,
  `SPEC-239` Nr. 3–4, `SPEC-348` Nr. 1 und 4–5,
  `SPEC-383`, `SPEC-484` Nr. 1–2.
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md),
  [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), `AGENTS.md` §3–4 und die
  Kompatibilitäts-
  und Reihenfolge-Befunde aus `slice-239`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Positivkontrolle vergleicht den Zähler nach dem berechtigten `execute` mit dem Stand vor den beiden `read`-Aufrufen für `USED` und `REQUESTED`. Ein Backend-Aufruf bei einem dieser Reads kann den Anstieg liefern, während das berechtigte `execute` nur den erwarteten Fehlercode liefert. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `SPEC-239` Nr. 4 b), `slice-240` §3 | `ReidentificationCodeScenarios.kt` · `observations.resolutionCallCount(outage) > before.getValue(outage)` | ja, eine gezielte Gegenprobe verlegt den gezählten Aufruf in einen zwischenliegenden Read und erhält den Fehlercode des berechtigten `execute`. | Positivbeobachtung umfasst fremden Aufruf |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing`, Entscheidungen `.2`, `.15` und `.19` | Geprüft, ohne Befund. `.2` hält APPROVE, erlaubtes REJECT, fehlendes Entscheidungsrecht und den Fristablauf für denselben Principal auseinander. `.19` prüft zwei berechtigte Principals derselben aktiven Person für beide Entscheidungen und behält die gültige Freigabe einer anderen Person. `.15` deckt REJECT bei fehlender Zuordnung ab. |
| `blf-testing`, Zustand und Fehlercode `.16` | Geprüft, ohne Befund neben F-1. Beide Ausfälle liefern die spezifizierten Fehlercodes bei fremdem Principal, `USED`, `REQUESTED` und gültigem Grant. Die negativen Zähler-Snapshots umschließen die abgewiesenen Ausführungen. Die gezielte Frühaufruf-Mutation ändert nur den Backendzugriff und lässt den Fehlercode stehen. Die Wiederherstellung liefert den erwarteten Klartext und setzt `USED`. |
| `blf-testing`, Actor-Records `.1` | Geprüft, ohne Befund. Die vollständige Wertgleichheit prüft beide Principal-Paare mit verschiedenen Ausstellern, die fehlenden optionalen Felder und den unveränderten `requestedBy` nach der Freigabe. Die Mutationen belegen die Unterscheidung einzelner künstlicher Identitäts- und Personenkennungen. |
| `blf-testing`, Schnittstellen, Katalog und `.20` | Geprüft, ohne Befund. Der öffentliche Bestandsvertrag von `ReidentificationFixture` bleibt erhalten. Der Legacy-Aufbau führt den Katalog erfolgreich aus und verlangt die jeweils passende Teilnotiz für `.16` und `.20`. Der Mutationskatalog vergleicht die exakten Fallkennungen und Verdikte. |
| `harness/` und `docs/developer/` | Geprüft, ohne Befund. Die Sensorzeile hält den fachlichen Bezug der Rückführung. Die Testdokumentation erklärt beide Backends, die optionale Lesesicht und die Teilnotiz. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Positivbeobachtung umfasst fremden Aufruf.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den in der DoD benannten Nachweis für ein freigegebenes Grant.

**Übergabe:** F-1 an den Implementer. Der Review erfolgte statisch auf dem genannten Stand. Gate-Läufe und die
DoD-Verifikation haben eigene Belege.
