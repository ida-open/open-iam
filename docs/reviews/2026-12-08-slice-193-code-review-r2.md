# Review-Report: slice-193 R2 — 2026-12-08

**Review-Art:** Code-Nachschau gegen Plan und Konventionen.

**Gegenstand:** `slice-193`, `af00537a..25a721be`. Die anschließende Sensorzellen-Kürzung steht in `25a721be`.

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

- `slice-193` §§1–3 und §8, Nachschau der Befunde F-1 und F-2 aus dem Erstreview.
- [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-087`, `SPEC-382` Nr. 1 a), b) und k), `SPEC-387` Nr. 7 c), `ARC-082` bis `ARC-084`.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), `AGENTS.md` §§3 und 6.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine offenen Befunde. | — | — | — | — |

**Nachschau F-1 (MEDIUM):** behoben. `CursorKeyContract.readsStayInTheTenant` prüft die fachliche Abweisung
zweimal und verlangt eine `Exception`. Ein eingespielter `Error` löst die fachliche Verletzung `FAIL` aus.
Die Meldung übernimmt allein den Typ, und die erfolgreiche Ausnahmeprüfung sucht nach Schlüsselmaterial in der
Diagnose. Der Mutationskatalog erwartet genau `ISO-01` als fehlgeschlagenen Fall, mit leerer `ERROR`-Menge.

**Nachschau F-2 (MEDIUM):** behoben. `PolicyIsolationCases` prüft getrennt die Gleichheit der vollständigen
`DENY`-Antworten und im Aufbau mit Modellsteuerung die Modellreferenz. Verschiedene Stände für A und B lassen
einen gleichlautend fremden Modellstand auffallen. Das Orakel liest die Referenz bei Einzel- und Stapelentscheidungen.
Der Gegenadapter mit fremdem Modell lässt die frühere Wertgleichheit bestehen und schaltet genau `ISO-01` über
die Modellherkunft auf `FAIL`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing`, Abweisung und Ausfall | Geprüft, ohne Befund. Die Korrektur berührt die fachliche Hinnahme ohne Schlüssel. Die separat ausgewiesene Ausfallklassifizierung für `CKP-CT-03` bleibt erhalten. |
| `blf-testing`, Modellsicht und Katalog | Geprüft, ohne Befund. Der Katalog verlangt die genaue Fehlermenge und den Text des zutreffenden Orakels. Der Bestandsaufbau wird mit dem bisherigen Interface, PASS und Teil-Vermerk geprüft. |
| `blf-testing`, öffentliche Formen | Geprüft, ohne Befund. `PolicyModelPlacement` ist ein separates Interface. `PolicyDeterminations` und die Konstruktoren von `PolicySubject` behalten ihren Bestand. |
| Slice-Plan und Entwicklerdoku | Geprüft, ohne Befund. Teil-Vermerk und Auslöser des noch offenen produktiven Cursornachweises sind benannt. |
| `harness/README.md` | Geprüft, ohne offenen Befund. `25a721be` kürzt die vormals 202 Zeichen lange Sensorzelle. Der erneute `make docs-check-host` endete laut Implementer-Beleg mit Exit 0. |

**Prüfgrenze:** `PolicyQueryFixture` bindet keinen Schlüsselprovider. Der Test für
`POLICY_UNAVAILABLE` bei erforderlichem Folgecursor ohne Ausgangsschlüssel gehört zur produktiven
Berechtigungsabfrage in `wave-004-kern`. Der Slice-Plan benennt den Trigger. Bei der Übernahme in die
Roadmap ist die produktive Cursor-Kodierung der Bezugspunkt. `slice-073` trägt die Basisauslieferung der Policy.
Die Ausnahmekante am produktiven Autorisierungsschritt liegt außerhalb des Diffs und bleibt bei `slice-160`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine. R1 führt „Fachliche Abweisung als Infrastrukturfehler“ und
„Modellherkunft durch Gleichheit unbelegt“.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind geschlossen.

**Übergabe:** Statische Nachschau am festen Arbeitsbaum, `git diff --check` Exit 0. Der numerische Nachweis der
Mutanten und die gemessene ABI und DoD des integrierten Stands gehören zum Gate- und Verifikationslauf.
