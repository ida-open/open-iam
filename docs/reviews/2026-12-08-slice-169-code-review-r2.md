# Review-Report: slice-169 — 2026-12-08 — R2

**Review-Art:** Code-Nachschau.
**Gegenstand:** `slice-169`, Diff `6bd4da75..6a1e5972`.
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

- [Erstbericht](2026-12-08-slice-169-code-review.md), F-1 und F-2, und `slice-169` §§1 und 3.
- `SPEC-236` Nr. 3 und 8 h), `SPEC-244`, `SPEC-304` Nr. 1 und der bestehende Fixture-Aufbau.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und `AGENTS.md` §§3–6.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 · Rest | MEDIUM | Die Längenprobe führt die Schlüssel für einen neuen Mandanten außerhalb des vorbereiteten Satzes A und B ein. Eine Verwahrung, die den unbekannten Mandanten abweist, erreicht die Positivprobe für die Mindestlänge nicht. | `SPEC-304` Nr. 1, Aufbau mit `ContractTenants.A` und `ContractTenants.B` | `PseudonymKeyContract.kt` · „TenantId("contract-short-key")“ | ja, `make contract-test` mit einem Aufbau für genau A und B | Pflichtfall widerspricht der Zusage |
| F-2 | INFO | Die im Erstbericht benannte VAULT-spezifische Gegenprobe zur Fortführung und Entfernung bleibt eine ergänzende Gegenprobe. Der dort gewählte Aufbau hält beide aktiven Schlüssel zurück. | `SPEC-236` Nr. 5 c) | `ObjectPseudonymScenarios.kt` · „checksThePurposeForExistingValues“ | ja, Gegenadapter verlangt bei fortgeführtem oder entferntem Token nur VAULT | Prüfumfang kleiner als die Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Provider-Filter | `MemoryPseudonymKeys.activeKeyId` schließt Schlüssel unter 128 Bit vor der Auswahl aus. Die Mutation umgeht allein diesen Filter und ist im Katalog `PKP-CT-05` zugeordnet. |
| F-1 · Orakel des Fehlerpfads | Das Orakel liest nach einem gewöhnlichen Fehler beim Einführen weiterhin `activeKeyId`. Ein `Error` verlässt den Versuch. Der positive Rand liest die Kennung eines 128-Bit-Schlüssels. |

`git diff --check 6bd4da75 6a1e5972` endete ohne Befund. Diese Nachschau startete keine Build- oder Testläufe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Pflichtfall widerspricht der Zusage · Prüfumfang kleiner als die Zusage.

## Verdikt

**Merge-blockierend:** ja, F-1 für den Aufbau der Längenprobe. Der Provider-Filter selbst ist fachlich korrigiert.
