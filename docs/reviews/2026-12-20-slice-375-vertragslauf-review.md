# Review-Report slice-375 — Vertragslauf der gelieferten Policy

**Review-Art:** Code-Review der zusätzlich beauftragten Lieferung im bestehenden Slice.

**Gegenstand:** `slice-375`, Delta auf dem Slice-Zweig von `e02556fcc` bis `cd4d60d81`, einschließlich
Shell-Korrektur nach `7e3e0f628`. Gelesen im isolierten Checkout.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

- Plan von slice-375, insbesondere §3 „Vertragslauf gegen die ausgelieferte Policy (F-2)“, vorausgehendes Review,
  Nachschau und Verifikationsbericht.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-382 Nr. 1 und 8, SPEC-384 Nr. 2 d) und 6,
  SPEC-385 Nr. 7, SPEC-041 g), [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), AGENTS.md §§3.7 und 4.
- Gelesene Verwendungen: `modelState`, `activeModel`, `highest_sequence`, `deleteTenant`, `principalId`,
  `principalType`, `systemRoles`, `explicit`, `weitereAdapter` und die Zuordnung der Fallkennungen im Testkit.
- Die Prüfung des Vertragsträgers bezieht sich auf die im vorhandenen Katalog registrierten Fälle. Die separat
  geplanten Fälle des Autorisierungsschritts und der Nachweismerkmale gehören nicht zu diesem Delta.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| K-1 | HIGH | Nach der Modelllöschung bleibt die Zustandszeile für den Sequenzschutz bestehen. Bei der nächsten nur vom Ersteller unterschriebenen Modellübergabe wertet `submit` die Zeile als aktives Modell, fragt nach `rulepackage.submit` und verweigert so die Übergabe, obwohl SPEC-384 Nr. 6 b) sie ohne aktives Modell ohne diese Erlaubnis zulässt. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-384 Nr. 6 b) | `RulePackageCatalog.kt` · „!signed && modelState(tx, tenantId) != null“ | ja, Fall mit nur der Erstellerunterschrift nach Entfernung, mit gültigem Modell und zugelassenem Schlüssel. Der aktuelle Wiederaufbaufall nutzt beide Unterschriften. | Existenz des Datensatzes mit aktivem Zustand verwechselt |
| K-2 | LOW | Das KDoc beschreibt die Syntax für Typ- und Attributkennungen. Es ist jetzt der Menge dreier Principal-Feldnamen zugeordnet. | AGENTS.md §3.7 | `RulePackage.kt` · „private val PRINCIPAL_FIELDS“ | nein, Quellvergleich | Kommentar dem falschen Gegenstand zugeordnet |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-catalog` · Sequenzschutz | Geprüft, ohne weiteren Befund. Tombstone und Prüfung der höchsten aktivierten Sequenz verhindern die Wiederaktivierung des alten Stands. |
| `blf/core/blf-policy`, `referenzanwendung` | Geprüft, ohne weiteren Befund zur Bindung der Löschung in beiden produktiven Kompositionen. |
| `blf/domain/blf-model` · Principal-Namen | Geprüft, ohne funktionalen Befund. Die Ausnahme zur Namensprüfung gilt in Policy-Ausdrücken mit Quelle `principal`. Alle drei zugelassenen Felder haben Einträge in der Typprüfung. |
| `blf/testing/blf-testing` | Geprüft, ohne weiteren Befund am ausgeführten Katalog. Die Modellregeln werden vor der Verwendung geprüft. Die Prozessfälle stellen explizite Attributfragen mit und ohne passende Prozessfestlegung. Die Soll-Liste wird je Adapter mit den gelieferten Kennungen verglichen. |
| `tools/repo/ports`, `tools/repo/contract-test-probe.sh` | Geprüft, ohne Befund zum Abgleich fehlender, zusätzlicher und doppelter Ergebniszeilen. Shell-Korrektur gelesen und mit `bash -n tools/repo/contract-test-probe.sh` auf dem Endstand geprüft. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Existenz des Datensatzes mit aktivem Zustand verwechselt · Kommentar dem falschen
Gegenstand zugeordnet.

## Verdikt

**Merge-blockierend:** ja, wegen K-1.

**Übergabe:** Implementer von slice-375. Der Review belegt K-1 über Kontrollfluss und Vertrag. In diesem Review
liefen weder Build noch Gates oder E2E.

