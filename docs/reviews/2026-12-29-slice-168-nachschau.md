# Review-Report: slice-168 — Nachschau — 2026-12-29

**Review-Art:** Code, gezielte Nachschau zu F-1 bis F-3 aus dem [Erstbericht](2026-12-29-slice-168.md).

**Gegenstand:** slice-168 S1 und S2, Korrekturen nach dem Erstbericht bis einschließlich „Matrix und Stempel der
korrigierten Portfälle übernehmen“. SHA-256 des Diffs mit `git diff --binary` ist
`cb7f9f5a18f051d74687336ea363dcfaf0cd1c4ca2d272dcdb89dfae9b11382f`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-29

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

## Eingangs-Kontext

- slice-168 §§1 bis 3, `AGENTS.md` §§3 bis 6 und der
  [Eingang des Erstberichts](2026-12-29-slice-168.md#eingangs-kontext).
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ARC-061](../../spec/architecture.md#arc-061) und [ARC-089](../../spec/architecture.md#arc-089).
  Die Schlüsselumstellung bleibt bei slice-740.
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Suche in der [Spezifikation](../../spec/specification.md) nach `Reidentification`, `Rückführung`,
  `PSEUDO-E2E-006`, `ALL_OF_TYPE` und `keyState`. Maßgeblich sind SPEC-443 Nr. 4 und 5 mit dem Typrecht aus
  SPEC-126, SPEC-239 Nr. 1, 3 und 4 b), SPEC-484 Nr. 1 sowie SPEC-299 Nr. 2 c) und d).

## Findings

Keine neuen Befunde.

### Ausgang der Korrekturen

**F-1 geschlossen.** Bei `MemoryReidentification.requireRead` genügt das Recht für Typ und Kennung nur, wenn
`objects.isGone` im Mandanten falsch ist. S2 prüft in `PSEUDO-E2E-006.22` die Wiederholung und eine neue Anforderung.
Nach dem Löschen von O1 liefern beide mit dem Recht an O1 oder mit dem Recht an O2 jeweils `ACCESS_DENIED`.
Mit Leserecht auf Typebene liefert die Wiederholung die alte `grantId`, die neue Anforderung `OBJECT_NOT_FOUND`.
Die sechs Gegenproben zu F-1 zeigen am Double und am Kern die unzulässige Rückgabe oder die Existenzauskunft.

**F-2 geschlossen.** In beiden Fixtures entfernt `readOnlyAt` das uneingeschränkte und die einzelnen Leserechte,
bevor es Typ und Kennung des zweiten Objekts einträgt. `switchReadRight` prüft das Lesen am vorhandenen O1 im
ersten Kontext, die erfolgreiche Anforderung für O2 im zweiten und die Abweisung für O1 schon vor dem Löschen.
Mit beiden Rechten liefert die Wiederholung in `F2KernelBoth` und `F2MemoryBoth` die alte Kennung.

**F-3 geschlossen.** Die Zähler von `KernelPseudonymKeys` und `KernelVault` erfassen die Versuche getrennt,
auch vor Fehlern. `PSEUDO-E2E-006.16` vergleicht beide Stände vor und nach den abgewiesenen Ausführungen.
Die vier vorgezogenen Aufrufe von `keyState`, `randomBytes`, `destroyKeys` und `eraseTenant` machen den Fall rot.
Die vier ausgelassenen Zählungen verletzen jeweils den direkten Vergleich in `ReidentificationKernelContractTest`.
Beim Replay des Objektbefehls prüft `ObjectPseudonymWriteTest` die Folge `keyState, mac, keyState, mac`.
`F3ObjectExtra` scheitert an der zusätzlichen Abfrage vor dem ersten MAC.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` | Rechtewechsel und neue Anforderungen in .22 geprüft, ohne Befund |
| `blf/testing/blf-testing/src/test` | Kontext, Aufrufzähler, Ausfall und Folge beim Replay geprüft, ohne Befund |
| `blf/testing/blf-testing/src/testFixtures` | Aktueller Objektbestand und Leserechte geprüft, ohne Befund |
| `blf/core/blf-security` und `blf/core/blf-engine` | Eingriffspunkte der Gegenproben geprüft, ohne Befund |
| `docs/plan/planning` und `docs/developer` | Satztabelle, Fixture-Grenzen und Matrix geprüft, ohne Befund |
| `harness` und `harness/sensors` | Beschreibungen von Unit- und Vertragsfällen geprüft, ohne Befund |
| `stempel` | Geprüften Baum und Übergabe verglichen, ohne Befund |
| `spec` und `docs/plan/adr` | Berechtigung und Aufrufreihenfolge gegengelesen, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die SHA-256-Liste der Nacharbeit, der Diff, `git diff --check` und
`git apply --check` für die Gegenproben sind geprüft. Der gelieferte Baum stimmt mit dem Gate-Beleg überein.
Die übergebenen JUnit-Berichte zeigen auf beiden JDKs je 17 gezielte Fehlschläge und im regulären Lauf
keinen Fehler in den vier geprüften Testklassen. Die Nachschau nutzt die Belege des Implementers.
Die PostgreSQL-Durchstiche blieben in der Korrekturrunde unverändert.

**Übergabe:** an den Verifier. Die vollständigen E2E-Abschlussläufe auf dem Integrationsstand stehen aus.
