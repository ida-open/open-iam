# Review-Report: slice-241, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau des Mandanten- und Berechtigungsnachweises für `DISCARDED`.

**Gegenstand:** `slice-241`, `bcaa40c3..ef34d426a96b865e124341b2d615f43fbd4d56cf`.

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

- `slice-241` §3, F-1 der ersten Code-Prüfung.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), `SPEC-489` Nr. 1–3, `ARC-003`,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und `AGENTS.md` §3.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` · F-1 | Erledigt. Ein verworfener Auftrag des Mandanten B verwendet dieselbe Objektkennung wie der berechtigte Auftrag in A. Zwei Aufrufer in A besitzen am zweiten Objekt jeweils genau eines der Rechte. Für beide Kontexte prüfen der Statusfilter allein und beide kombinierten Filter die gesamte Ergebnismenge und `restrictedToReadable`. Die Positivkontrolle in B prüft den vollständigen Auftrag und die fehlende Einschränkung. |
| `blf/testing/blf-testing/src/test` | Jede der drei neuen Gegenproben ändert genau eine Mandanten- oder Berechtigungsentscheidung bei explizitem `status = DISCARDED`. Statisch trifft jede allein `RJP-SC-03`. Bei sechs bestehenden Defekten kommt `.03` zu den bisherigen Fallmengen hinzu: Mandant, Anzeige nicht erlaubter Aufträge, jeweils nur ein Recht sowie `restrictedToReadable` immer wahr oder immer falsch. |
| Öffentliche Aufrufformen und Teil-Vermerke | Die Nachschau ändert beides nicht. Die Eingangsdaten und bestehende Gegenproben aus der ersten Prüfung bleiben Teil ihrer Szenarien. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist erledigt.

**Übergabe:** Der Nachreview war statisch. Die numerische Bestätigung der Gegenproben folgt mit dem Gate.
`git diff --check` endete ohne Befund.
