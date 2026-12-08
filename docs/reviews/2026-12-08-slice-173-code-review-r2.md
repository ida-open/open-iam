# Review-Report: slice-173 — 2026-12-08 — R2

**Review-Art:** Code-Nachschau.
**Gegenstand:** `slice-173`, Diff `ffbfe1f8..cc01f967`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v7.0.0` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [Erstbericht](2026-12-08-slice-173-code-review.md), F-1 bis F-3, und `slice-173` §§1 und 3.
- `SPEC-357` Nr. 3, `SPEC-411` Nr. 10 a), `SPEC-428` Nr. 3 a), `SPEC-492` Nr. 8 a) und E2E-049.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und `AGENTS.md` §§3–6.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 · Rest | MEDIUM | Die Basisfixture erhält bei FLC-SC-08 weiterhin eine Verbraucherangabe mit c1 und c2, obwohl ihre Broker-Bindung und Anmeldung unbekannt sind. Ein sonst initialisierbarer Aufbau mit gebundenem Broker und ohne angemeldete Verbraucher muss die Angabe abweisen und erreicht die Restore-Aussagen nicht. | `SPEC-492` Nr. 8 a) | `LifecycleScenarios.kt` · „val request = InitializationRequest(restore = restore, brokerConsumers“ | ja, `make contract-test` mit Basisfixture und gebundenem Broker ohne Verbraucher | Pflichtfall widerspricht der Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Betreiberstand | Die abschließende Prüfung sortiert erwartete und beobachtete Liste nach `bindingId`. So darf die Fixture den Stand in einer anderen Reihenfolge als die Übergabe liefern. Die Sortierung erhält jeden Listeneintrag. |
| F-2 · Konfigurations-Fixture | Der Fall entbindet den Broker, sendet eine Erklärung und erwartet ein leeres Verbraucherfeld. Das Double erfüllt diese Grenze. Die neue Gegenprobe meldet das unzulässige Verbraucherfeld. Der gebundene Erfolgsfall in FLC-SC-04 beobachtet weiterhin den erklärten Verbraucher. |
| F-3 · Archivfehler | FLC-SC-04 entbindet den Broker vor den Fehleraufrufen. Nach der Archivfehlerprobe setzt die Fixture eine gültige Abschaltbegründung und bindet den Broker mit bekanntem Verbraucher. Beide Fehleraufrufe unterscheiden ihre Ursachen. |

`git diff --check ffbfe1f8 cc01f967` endete ohne Befund. Diese Nachschau startete keine Build- oder Testläufe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Pflichtfall widerspricht der Zusage.

## Verdikt

**Merge-blockierend:** ja, F-2 für die Basisfixture. F-1 und F-3 sind hinsichtlich der beanstandeten Stellen behoben.
