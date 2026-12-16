# Review-Report: Slice 483 — 2026-12-16

**Review-Art:** Code und Sensorbeschreibungen gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-483`, Quell-Diff `54c088c64..d15951cb9`.
Geprüfter Quellcommit `d15951cb9f849ea1f31c32c741f20f39db3f2a78`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-483` §1 und §3, `wave-011-testabdeckung`, `slice-350` §4 sowie `AGENTS.md` §3, §4 und §6.
- [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
  `SPEC-256` Nr. 10–11, `SPEC-446` Nr. 2, `SPEC-470` Nr. 5–6 und 8–9,
  `SPEC-542` Anm. 10 Nr. 6–7, `ARC-009`, `ARC-064` und `ARC-072`.
- [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md).
- Persistenz-Reviews zu `slice-474`, `slice-478`, `slice-479`, `slice-480` und `slice-482`.
  Der Abgleich zu `slice-482` umfasst die Kotlin-Sichtbarkeit je Quellsatz.

---

## Findings

Keine Code-Review-Befunde im geprüften Quell-Diff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Öffentliche Ableitung · Index und Format | Geprüft, ohne Befund. Der Fall vergleicht den ausgegebenen gewöhnlichen Index und beobachtet bei getauschter Reihenfolge den Fehler der führenden Mandantenspalte. Der Formatfall vergleicht das ausgegebene Format `1.0` und den gewöhnlichen Index über TEXT und JSON. Allein `type: equality` ändert die Modulressource. Das Orakel prüft die konkrete Parserdiagnose. Ein vorhandener Ableitungsfall beobachtet `1.1` samt Gleichheitsindex in der aus Typen erstellten Datei. |
| Öffentliche Ableitung · Fremdschlüssel und Constraint-Art | Geprüft, ohne Befund. Der vorhandene Positivfall beobachtet den ausgegebenen zusammengesetzten Fremdschlüssel samt Zielschlüssel und `restrict`. Der bestehende Fall mit vertauschten Zielspalten erreicht die Prüfung des Zielprimärschlüssels. Der neue Fall erhält das vollständige Ziel und vertauscht zwei vorhandene Quellspalten. Er erreicht die Prüfung der führenden lokalen Mandantenspalte. Die unbekannte Constraint-Art ändert allein den Typwert des gültigen Fremdschlüssels. Das Orakel liest den Ressourcenpfad und die Fehlerursache mit Constraint-Name. |
| Interne Validierung · Gleichheitsindex | Geprüft, ohne Befund. Aus der Snapshot-Ableitung stammt der Gleichheitsindex auf `[tenant_id, a_code]`. Die erste Abweichung ändert ausschließlich den Wertspaltentyp. Die zweite kehrt TEXT und JSON in einer gültigen Installationstabelle um. Dadurch erreicht die Reihenfolgeprobe die Gleichheitsregel auch bei vollständigem Primärschlüssel. |
| Interne Validierung · ENUM-CHECK | Geprüft, ohne Befund. Die Testquelle beobachtet die am Snapshot erzeugte CHECK-Spalte `a_state` und prüft gültige Struktur, einen geänderten Typ und die fehlende Spalte mit der exakten Diagnose. Die Bindung an `SchemaTableValidation` erfolgt im Unit-Quellsatz des Moduls. Der vorhandene öffentliche Ableitungsfall beobachtet die Ausgabe der CHECK-Klausel, der vorhandene Modulressourcenfall ihre Abweisung als Quelle. |
| Tags und Matrixreichweite | Geprüft, ohne Befund. Die Tags stehen an den ausgeführten Testmethoden und benennen die jeweils beobachteten Teile von SPEC-256 Nr. 11 und SPEC-470 Nr. 5–6 und 8–9. Die numerische Matrix zählt je Spec-ID, die Fallliste trägt die feinere Stellenangabe. Der Plan begrenzt die Aussage auf Ableitung und Validierung des neutralen Schemas. Die Produktabnahme von [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und der Reproduzierbarkeitsnachweis von [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) je Komposition beanspruchen eigene Prüfträger. |
| Sensoren und Teststufe | Geprüft, ohne Befund. Die Zeile zu `make test` im Sensorindex führt „Schema“, die Sensorbeschreibung bindet Indexformen, Fremdschlüssel, Format und CHECKs an ihre Unit-Fälle. Die Vertragszelle umfasst 200 Zeichen. |
| Quellumfang und E2E-Auslöser | Geprüft, ohne Befund. Der Diff umfasst `PostgresSchemaTest.kt` in `src/test`, den Slice-Plan und die beiden Sensor-Dokumente. Die Pfade der geschlossenen Liste nach SPEC-542 Anm. 10 Nr. 7 sind außerhalb des Diffs. Die Integration folgt ihrem eigenen Stempelstatus nach Nr. 6 a). |

### Gegenproben

Im separaten Prüfbaum auf `d15951cb9` ersetzt der Prüfpatch sechs ungültige Testeingaben durch gültige:
gewöhnliche Indexreihenfolge, gewöhnliche Indexart in `1.0`, `foreign_key`, lokale Fremdschlüsselreihenfolge,
JSON-Wertspalte und ENUM-TEXT-Spalte. Alle sechs unverändert erwarteten Ausnahmen bleiben in den
Gegenproben aus. Die JUnit-Berichte auf JDK 21 und JDK 25 weisen jeweils genau diese sechs
`AssertionFailedError` mit „nothing was thrown“ aus. Die Berichte der unveränderten Quellfassung zählen
jeweils 16 bestandene Fälle. Beim Gleichheitsindex und ENUM-CHECK betrifft die Gegenprobe jeweils
den falschen Spaltentyp. Die umgekehrte Reihenfolge und die fehlende Spalte sind zusätzliche
Assertionen der regulären Klasse.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein im Quellreview auf `d15951cb9`.

**Übergabe:** Verifikation des technischen Lieferstands mit Matrix, Messvergleich, nativen Stempeln
und Vollgate. Der Review hat den Quell-Diff und die Gegenproben kontrolliert.
