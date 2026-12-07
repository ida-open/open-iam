# Review-Report: slice-187, G-10 — 2026-12-07

**Review-Art:** Spec. Gezielte Prüfung des Entscheids zum Audit-Cursor.

**Gegenstand:** `slice-187`, G-10, Diff `515ea30e..57bdc9bd`, Stand `57bdc9bdc5cac87562a88732aad37b1dd370936b`.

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

- `slice-187` G-10, `slice-185` §4, Verifikation von `slice-136`, [AGENTS.md](../../AGENTS.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [SPEC-222, SPEC-300, SPEC-382, SPEC-441, SPEC-481 und SPEC-482](../../spec/specification.md),
  [ARC-071](../../spec/architecture.md#arc-071).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Klausel ordnet die Fehlerabbildung nach den vorgelagerten Prüfungen ein und lässt die Reihenfolge des Cursor-Lesezugriffs zur Berechtigungsprüfung offen. Liest eine Umsetzung den Audit-Bestand vor `audit.read`, kann ein Speicherausfall für einen nicht berechtigten Aufrufer vor der Zugriffsabweisung eintreten. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), `SPEC-382` Nr. 2, `SPEC-481` Nr. 1 und 3 | [`spec/specification.md`](../../spec/specification.md) · „Nach den vorgelagerten Prüfungen bildet der Anwendungsfall allein“ | ja — Vertragsfall mit verweigertem `audit.read` und beobachtbarem `records`-Zugriff | Fehlerabbildung und Datenzugriff ohne gemeinsame Prüfreihenfolge |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SPEC-441` · Isolation und Cursor | Die Prüfung des Transaktionsgeltungsraums hat Vorrang. Unbekannte, entfernte und ausschließlich in einer anderen Kette geführte Kennungen sind dieselbe typisierte Ausnahme ohne fachlichen Fehlercode oder Hinweis auf eine andere Kette. |
| `PERS-CT-16` · Abdeckung | Der neue Fall unterscheidet die drei Ursachen von einem vorhandenen Cursor am Kettenende. `e2` liegt im Archiv und bleibt ein gültiger Cursor. Ohne `after` beginnt die Liste am Kettenanfang. |
| `SPEC-481` · Öffentliche Fehler | `AuditCursorNotFound` aus `records` trägt den schon festgelegten öffentlichen `SCHEMA_VALIDATION_FAILED`. Speicherfehler verbleiben im bestehenden Vertragsweg nach `SPEC-441` Nr. 2. |
| `SPEC-222` und `SPEC-482` · Prüfung der Kette | Die Prüfung kann die verbliebene Kette vom Anfang lesen und ab dem signierten `anchorHash` prüfen. Ein bereits entfernter Prüfpunktskopf bleibt von der Kopfprüfung ausgenommen und eignet sich nicht als Cursor. Das Befundmodell und die Aufbewahrung bleiben fachlich konsistent. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlerabbildung und Datenzugriff ohne gemeinsame Prüfreihenfolge.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft die Abgrenzung zwischen Autorisierung und Zugriff auf die Audit-Kette.

**Übergabe:** Lokal an den Architect. Der Bericht deckt den Spezifikationsentscheid zu G-10 ab.
Die übrigen Entscheidungen und die Implementierung von `slice-187` haben eigene Nachweise.
