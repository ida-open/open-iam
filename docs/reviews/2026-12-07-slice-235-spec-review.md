# Review-Report: slice-235, Lesesicht für IAM-Rollenaufträge — 2026-12-07

**Review-Art:** Spezifikation und vorgeschlagene Fixture-Entscheidung.

**Gegenstand:** `slice-235`, geprüfter Stand `fbbb7335178d5f5d8550483b6d206f57b22f25fa`.
Diff gegen den zugeordneten Vorgänger `fc43b6f3`.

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

- `slice-235` §1 und §3, [AGENTS.md](../../AGENTS.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- [SPEC-299, SPEC-308, SPEC-402, SPEC-489 und SPEC-531](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3.

---

## Findings

Keine Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` · Auftrag und Urheber | Geprüft, ohne Befund. Der IAM-Auftrag führt die Rolle nach SPEC-308 und die Ursachen nach SPEC-402. Die unveränderte BLF-Sicht nach SPEC-489 führt objektbezogene Aufträge für berechnete Attribute ohne `causes`. |
| `spec/` · Geltungsbereich der Lesesicht | Geprüft, ohne Befund. Die Liste erfasst nur noch zu bearbeitende Aufträge des Fixture-Mandanten, bewahrt gleiche Sichten mit ihrer Häufigkeit und verändert keinen Zustand. Die allgemeine Fixture-Regel bindet den zweiten Mandanten über `forTenant(B)`. |
| `spec/` und Fixture-Entscheidung · öffentliche Typen und Ausführung | Geprüft, ohne Befund. Die Projektion verwendet `UUID` und den öffentlichen BLF-Typ `CauseSet` mit Wertgleichheit. Der bestehende Hintergrundarbeitsport bleibt für die Ausführung zuständig. Auftragsschlüssel, Reihenfolge und interne Auftragszustände stehen außerhalb der Sicht. |
| `docs/plan/adr/` · Entscheidungsstatus | Geprüft, ohne Befund. [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) bleibt `Proposed` und verweist für das Lesemittel auf die technische Festlegung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Lokal per Review-Report. Die Sicht ist der Vertrag für die spätere Implementierung in `slice-202`.
Gates und Verifikation sind getrennte Nachweise.
