# Review-Report: slice-200 R2 — 2026-12-08

**Review-Art:** Code-Nachschau gegen Plan und Konventionen.

**Gegenstand:** `slice-200`, `2d415904..27d2fdd7`. Der Ausgangscode steht in `0786664e`.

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

- `slice-200` §§1–3 und §8, Nachschau von F-1 bis F-3 aus dem Erstreview.
- [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-126`, `SPEC-299` Nr. 2 d), `SPEC-412` Nr. 3 und Nr. 4 a), `ARC-082`.
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md), `AGENTS.md` §§3 und 6.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine offenen Befunde. | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Objektgebundenes Leserecht | Behoben. `DEP-SC-03` vergibt objektgebundenes `object.read` und vergleicht die Aussage für unbekannte Identitäten auf beiden Seiten der Vertretung mit dem Vollrecht. `DEP-SC-07` beobachtet die Wirkung des objektgebundenen Rechts am bekannten Datensatz über `get` und hält dieselbe unbekannte Kennung bei `end` verdeckt. Die Mutanten verwechseln das Objekt- mit dem Typrecht getrennt je Operation. |
| F-2 · Beenden und Lesen | Behoben. `DEP-SC-07` vergleicht bei einer unbekannten Kennung fehlende Rechte, allein `deputy.read`, allein `deputy.end` und die Kombination beider Rechte. Mit beiden typweiten Rechten verlangt der Fall `OBJECT_NOT_FOUND`. Die Gegenprobe verwendet allein das Leserecht zur Existenzaussage. |
| F-3 · Versionsränder | Behoben. `DEP-SC-07` erwartet bei einer aktiven Vertretung mit Version 1 für beide abweichenden Werte 0 und 2 `OBJECT_VERSION_CONFLICT` und liest den unveränderten Datensatz nach jeder Abweisung. Der gezielte Mutant lässt allein den niedrigeren Wert passieren. |
| Fixture-Bindung und Umfang | `GovernanceChangeFixture` nutzt das bestehende `FixtureRights`. Der Speicher unterscheidet Objekt-Grants von den weiterhin getrennten Kampagnenvorschlägen. Die Berechtigungsprüfung am bekannten Objekt ist auf Mandant und Principal bezogen. Öffentliche Schnittstellen, Berichts- und SoD-Fälle bleiben unverändert. |
| Doku und Sensor-Bindung | Die Doku beschreibt die zusätzliche Beobachtung. Die Teil-Vermerke behalten die Grenzen zu Austritt, Audit, Ereignis und Fehlercodes. `git diff --check 2d415904 HEAD` endet mit Exit 0. Der R2-Code-Diff enthält keine Stempeländerungen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1, F-2 und F-3 sind an den geprüften Gegenproben behoben.

**Übergabe:** Statische Nachschau im festen Arbeitsbaum. Die tatsächlichen Verdicts und Fallmengen bestätigt der
separate JVM-Lauf. Die gültigen Laufbelege werden vom integrierten Stand übernommen.
