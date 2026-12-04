# Zweitlesen: Spezifikation zu slice-197 (ec88d624) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 1, LOW 4, INFO 2.


**Review-Art:** Zweitlesen Spezifikation (Plan-Entscheide gegen Spezifikation; kein Code, kein Diff gegen DoD)

**Gegenstand:** Commit ec88d624 (`spec/specification.md`: SPEC-308, SPEC-309, SPEC-314, SPEC-423, SPEC-424,
Historie-Zeile), Vorlage der Fragen: Plan `slice-197` §3 (Commit e3973cf2). Beide liegen auf `origin/main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

**Eingangs-Kontext:**

- Plan `slice-197` §1 und §3 (Entscheide, Liste „In Punkt 1“)
- keine ADR (der Plan führt keine; die Spezifikation darf keine nennen)
- `[LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)`,
  `[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)`,
  `[LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen)`,
  `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`
- `SPEC-126`, `SPEC-288`, `SPEC-300`, `SPEC-313`, `SPEC-315`, `SPEC-348`, `SPEC-382`, `SPEC-402`, `SPEC-440`,
  `SPEC-441`, `SPEC-443`
- `AGENTS.md` (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Lücke 1 (Form der Mittel des Aufrufers) ist nicht entschieden und steht in der Spezifikation nirgends als offen; sie bleibt allein im Commit-Text (Abstimmung mit der Lücke 5 des Nachbar-Slice). Drei Einträge der Liste „In Punkt 1“ und die Bindung von `GRT-SC-03` bleiben ohne Festlegung; der Auftrag verlangt, dass der Architect festlegt. | Plan slice-197 §3 Zeile 1, Maintainability | `spec/specification.md` · SPEC-299 Nr. 2 d) unverändert | nein — Lesen | Lücke ohne Träger offen gelassen |
| F-2 | LOW | SPEC-308 Nr. 2 c) rechnet die Urheberschaft zur Berechtigung (SPEC-126 vor Existenz), prüft sie aber hinter der Existenz des Vorschlags. Ein Principal mit `role.change.propose` ohne Lesen erkennt über `OBJECT_NOT_FOUND` gegen `ACCESS_DENIED`, ob ein Vorschlag besteht. | SPEC-126 | `spec/specification.md` · „zurückziehen darf allein derselbe“ | ja — Fall mit fremdem und unbekanntem `changeId` | Reihenfolge widerspricht eigener Einordnung |
| F-3 | LOW | SPEC-314 Nr. 2 sagt für `assignments` „wie beim Bericht `OBJECT_NOT_FOUND`“ und fügt `ACCESS_DENIED` ohne uneingeschränkte Berechtigung hinzu; SPEC-313 Nr. 1 nennt `OBJECT_NOT_FOUND` ohne diese Einschränkung. | SPEC-313, SPEC-126 | `spec/specification.md` · „wie beim Bericht `OBJECT_NOT_FOUND`“ | ja — Fall | Verweis „wie“ trägt eine Abweichung |
| F-4 | LOW | `limit` der Governance-Listen folgt SPEC-288, dessen Zeile als Gegenstand Gleichheitsauswahl und Berechtigungsabfragen nennt; SPEC-288 selbst und die Reihenfolge von `SCHEMA_VALIDATION_FAILED` gegen `ACCESS_DENIED` sind für diese Listen nicht festgelegt. | SPEC-288 | `spec/specification.md` · „`limit` ohne Angabe und seine Obergrenze nennt SPEC-288“ | ja — Fall mit `limit` 0 ohne Berechtigung | Gegenstand per Lesart erweitert, Reihenfolge offen |
| F-5 | LOW | Satz „steht sie dort hinter Existenz, Version und Zustand“: Das Bezugswort von „sie“ (die Bedingung) ist grammatisch die Prüfreihenfolge. | Maintainability | `spec/specification.md` · „steht sie dort hinter Existenz, Version und Zustand“ | nein | Bezug mehrdeutig |
| F-6 | INFO | `version` eines Zugriffs ist nun definiert (1, +1 je Übergang), aber keine Operation liest sie (bestehende Lesart bei `AccessReportEntry`); der Schritt ist nur über `OBJECT_VERSION_CONFLICT` nach einem Beginn prüfbar. | SPEC-424 | `spec/specification.md` · „keine Operation liest die `version` eines Zugriffs“ | ja — Fall | — |
| F-7 | INFO | `ACCESS_OFFER_INVALID` steht in der Codeliste der Spezifikation; `ErrorCode` führt ihn nicht (Plan: Teil-Vermerk). Die Reihenfolge mehrerer Verstöße untereinander nennt SPEC-423 Nr. 1 f) nicht. | [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) | `spec/specification.md` · „der Verstoß geht `UNIQUENESS_VIOLATED` voraus“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| (1) Decken-Regel in ec88d624 (Zeilen `+`: ADR, Slice, Welle, Hash) | geprüft, ohne Befund; Historie-Zeile nur Datum, Änderung, kein LH-Verweis nötig |
| (2) Lücken 2, 3, 4, 6, 7, 8, 9, 10, 11, 12, 14 beantwortet, eindeutig | geprüft, ohne Befund über F-2 bis F-5 hinaus |
| (2) Widerspruch zu SPEC-300 Nr. 6, SPEC-441 Nr. 4 e), SPEC-443 Nr. 4, SPEC-126, SPEC-402, SPEC-315 Nr. 6 | geprüft, ohne Befund |
| (2) Form des Vorschlags vor Berechtigung gegen SPEC-440 Nr. 5 | geprüft, ohne Befund |
| (3) Fehlercodes `ACCESS_DENIED`, `OBJECT_NOT_FOUND`, `OBJECT_VERSION_CONFLICT`, `SCHEMA_VALIDATION_FAILED`, `ACCESS_OFFER_INVALID` in der Codeliste | geprüft, ohne Befund |
| (4) Präzisieren, nie erweitern: „Ändernder“ aus [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f) | geprüft, ohne Befund; alle Sätze tragen „Lesart der Spezifikation“ |
| (5) Fortlaufende Kennungen, Anker | geprüft, ohne Befund; keine neue `SPEC-*`, Verweise lösen auf |
| (6) Zeilenlänge der neuen Zeilen außerhalb von Tabellen | geprüft, ohne Befund (≤ 120) |
| (6) `make docs-check-host` | nicht geprüft: im Wegwerf-Worktree meldet `environment-check` d-check als fehlend |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Lücke ohne Träger offen gelassen · Reihenfolge widerspricht eigener Einordnung ·
Verweis „wie“ trägt eine Abweichung · Gegenstand per Lesart erweitert, Reihenfolge offen · Bezug mehrdeutig

## Verdikt

**Merge-blockierend:** nein — die Änderung liegt auf `main`; F-1 führt der Architect nach (mit der Lücke 5 des
Nachbar-Slice) oder als Slice in `open/`.

**Übergabe:** Findings an den Architect; Klassen in die Closure von `slice-197`.

