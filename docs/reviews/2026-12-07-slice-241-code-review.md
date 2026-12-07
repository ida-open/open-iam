# Review-Report: slice-241 — 2026-12-07

**Review-Art:** Code. Vertragsfälle und Speicherdouble zur Liste der Neuberechnungsaufträge.

**Gegenstand:** `slice-241`, `0e11d914..bcaa40c3732ce80e0143cb6c8cff7a1f186f6dd8`.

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

- `slice-241` §3 und G-8 aus `slice-173`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  `SPEC-489` Nr. 1–3, `SPEC-288`, `SPEC-443` und `ARC-003`.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), `AGENTS.md` §3 und die vorigen Berichte für
  `slice-140` und `slice-150`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Abfragen mit `status = DISCARDED` erlauben im Aufbau jeden getrennt abgefragten Auftrag und enthalten nur Mandant A. Ein abweichender Listenpfad, der nur bei diesem Statusfilter Mandant oder einzelne Objektrechte ignoriert, liefert in sämtlichen Szenarien dieselben beobachteten Ergebnisse. | `SPEC-489` Nr. 1 und 2, `slice-241` §3 | `RecalculationJobScenarios.kt` · `val discarded = RecalculationJobFilter(status = D)`; `omitsJobsThatAreNotAllowed` | ja · Gegenprobe mit Umgehung nur bei explizitem Statusfilter im `make test` | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` | Die öffentliche Signatur bleibt gleich. Das KDoc folgt den kanonischen Filterbedingungen. |
| `blf/testing/blf-testing/src/main` | Die ungefilterte Liste prüft die vorzeichenlose Sortierung über eine Seitengrenze bis zur letzten Seite. Fremde Aufträge und das Fehlen jeweils eines der beiden Objektrechte wirken auf getrennte Aufträge. Die Sicht nach `discard` beobachtet die Port-Antwort zusätzlich zu `statusOf`. Die Fallkennungen und Teil-Vermerke für Audit, Metrik und Ausführung sind erhalten. |
| `blf/testing/blf-testing/src/test` | Ein typisierter Speicherzustand trägt die normalen Aufrufpfade. Die neue Gegenprobe verändert die Ausgabe von `list` erst nach einem erfolgreichen Zustandswechsel. Die Auslassung ohne Statusfilter betrifft nach statischer Prüfung `.01`, `.03`, `.04`, `.07`, die Auslassung im Statusfilter `.03` und die veraltete Projektion `.07`. Die bisherigen Katalogzuordnungen bleiben plausibel. |
| `docs/developer`, `harness` und Planung | Die vorhandenen Sensoren und Doku führen den `DISCARDED`-Nachweis. Für die spätere Integration ist der gleichzeitig ergänzte Rückführungsnachweis in der Sensorzeile zu erhalten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall.

## Verdikt

**Merge-blockierend:** ja, F-1.

**Übergabe:** F-1 an den Implementer. Die Prüfung des festen Stands war statisch. Die numerische
Bestätigung der Fallmengen folgt mit dem Gate. `git diff --check` endete ohne Befund.
