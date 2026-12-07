# Review-Report: slice-187, G-8, G-9 und G-11 — 2026-12-07

**Review-Art:** Spec. Gezielte Prüfung von Schlüsselisolation und Restore-Bericht.

**Gegenstand:** `slice-187`, Diff `4306e13b..7078f267`, Stand `7078f2671ec67539b8576b30082088470806862b`.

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

- `slice-187` G-8, G-9 und G-11, Verifikation von `slice-136`, [AGENTS.md](../../AGENTS.md).
- [SPEC-222, SPEC-300, SPEC-304, SPEC-352, SPEC-428, SPEC-441, SPEC-458 und SPEC-482](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Gleicher Ausnahmetyp und ein Fehlertext ohne direkte Scope-Angabe lassen unterschiedliche Texte zu, die die Existenz eines fremden Schlüssels verraten. Der neu beschriebene `ISO-01` sieht keine unbekannte Kennung zum Vergleich vor; `AKP-CT-02` verlangt nur eine Ausnahme. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-300` Nr. 6, `SPEC-304` Nr. 1, `slice-187` G-11 | [`spec/specification.md`](../../spec/specification.md) · „dieselbe Ausnahmeart ohne Fehlercode und ohne Hinweis auf einen anderen Geltungsraum“ | ja — `make contract-test` mit fremder und unbekannter Kennung im selben Aufrufscope und absichtlich unterschiedlicher Ausnahmemeldung | Gleiches Ausnahmeformat ohne nachgewiesene Ununterscheidbarkeit |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| G-8 · Schlüsselbestand | `AKP-CT-04` nennt die schon geprüften Gültigkeits-, Widerrufs- und Kompromittierungsangaben. Diese gehören nach `SPEC-222` Nr. 6 a) zum Verifikationsbestand. Die Installation führt eigene Schlüssel ohne `tenantId`. |
| G-8 · Geltungsraum gleicher Kennungen | `SPEC-304` führt `AuditKeyProvider` jetzt beim verpflichtenden `ISO-01`. Die getrennte Auflösung einer gemeinsamen Schlüsselkennung passt zum bestehenden Fall, der drei unterschiedliche öffentliche Schlüssel und zugehörige Signaturen prüft. Die Testseite nutzt derzeit einen Schlüssel nur in A; die neue Tabelle beschreibt die gespiegelte Anordnung mit einem Schlüssel nur in B. |
| G-9 · Ordnung der Restore-Ergebnisse | Der Bericht führt die Mandanten in der Ordnung des Registers nach UTF-8-Bytes und die Installation zuletzt ohne `tenantId`. Die Folge entspricht `SPEC-222` Nr. 5 und `SPEC-441` Nr. 3 e). `SPEC-428` bestimmt weiter die Phase der Verifikation, und ohne `RestoreNotice` fehlt das Feld. |
| Umfang | G-2, G-3, G-6 und G-185-1 bleiben eigenständige offene Entscheide. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gleiches Ausnahmeformat ohne nachgewiesene Ununterscheidbarkeit.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft die bestehende Zusage, fremde Kennungen wie unbekannte zu behandeln.

**Übergabe:** Lokal an den Architect. Die Prüfung war statisch.
