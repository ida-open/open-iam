# Review-Report: slice-187 R3 — 2026-12-08

**Review-Art:** Code-Nachschau des offenen Befunds zur Organisationsgruppe.

**Gegenstand:** `slice-187`, `d504f176..3824b2b1`.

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

- `slice-187` §3, F-2 des Erstreviews und F-1 der R2-Nachschau.
- `SPEC-123` c), `SPEC-341` Nr. 3 und b), `AGENTS.md` §3.7.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine offenen Befunde im Korrekturdiff. | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bekannter Typ bei `MANAGED_WRITE` | Geprüft, ohne Befund. `account_of` im Objektbezug wird abgewiesen. `org_unit` gehört zur Organisationsaktion und verträgt keine Relationsart. Ein Relationsbezug nennt eine der vier zulässigen Arten, und die zusätzlich genannte Art muss derjenigen des Objektbezugs gleichen. |
| Frühe Abweisung und Gegenproben | Geprüft, ohne Befund. Der untypisierte Fall bleibt verwendbar. Die Gegenproben prüfen einen fachfremden Typ, den Widerspruch zwischen Einheit und Relation sowie zwei verschiedene Relationsarten. Die Positivproben halten die gültigen Zuordnungen der vier Relationsarten fest. |
| Schnitt und vorige Nachschau | Geprüft, ohne Befund. Der Diff ändert die Prüfung des Audit-Draft-Wächters und die zugehörigen Negativproben. Öffentliche Signaturen, die in R2 beurteilten übrigen Feldgruppen und die dokumentierte Schreiberverantwortung werden vom Korrekturdiff nicht berührt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1 der R2-Nachschau ist behoben.

**Übergabe:** `git diff --check d504f176 3824b2b1` lief mit Exit 0. Diese statische Nachschau umfasst
den Korrekturdiff. JVM- und Gate-Nachweise laufen in der Integration.
