# Review-Report: slice-199, Nachschau zur Reihenfolge der Prüfenden — 2026-12-07

**Review-Art:** Code. Nachschau zu REC-F7 in `REC-SC-01` und `REC-SC-02`.

**Gegenstand:** `slice-199`, Korrekturcommit `8954201a`, Diff `84009109..8954201a`.
Der Erbstand `74c4df6a7` liegt auf `main`.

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

- `slice-199` §1 und §3 sowie [AGENTS.md](../../AGENTS.md).
- [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
  [SPEC-299 und SPEC-312](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| REC-F7 · Prüfer in Kampagnensichten | Behoben. `REC-SC-01` und `REC-SC-02` vergleichen vollständige `Actor`-Werte aus Aussteller und Principal einschließlich ihrer Häufigkeiten. Auch bei den Ganzobjekt-Vergleichen von angelegter und gelesener Kampagne darf ausschließlich die Reihenfolge der Prüfenden abweichen. |
| Normalisierte Reihenfolge im Double | Geprüft, ohne Befund. Das Double sortiert nach Aussteller und Principal. Die positiven Anlegefälle übergeben eine andere Reihenfolge, die vom früheren Orakel abgewiesen worden wäre. |
| Zielbindung der Policy und Gegenproben | Geprüft, ohne Befund. `REC-SC-02` stellt dem Policy-Vorschlag dieselben Prüfenden in umgekehrter Reihenfolge bereit. Die übrigen Gegenproben und der Vergleich der Prüfer-Verknüpfungen bleiben wirksam. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. REC-F7 ist behoben.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
Gate-Ausführung, Durchstiche und Verifikation sind getrennte Nachweise.
