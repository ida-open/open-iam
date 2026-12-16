# Review-Report: slice-432 — Basisabgleich — 2026-12-16

**Review-Art:** Code-Nachschau nach Basisabgleich.

**Gegenstand:** `25121eecc49cf654ead44f844fe3248497ec99a8` mit den Eltern
`2c34ea6313867a49a1e90ad41e1ddf2bfdda45c4` und `38c99b67e6c7ce1e2c7a7e472d432d37f15621bf`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Adopter-spezifischer Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- Slice 432 §3, früheres Code-Review auf `2c34ea631` und veröffentlichter Slice-338-Abschluss auf `38c99b67e`.
- `SPEC-545` Anm. 12 Nr. 2 c), 3 b) und 4 bis 6, `SPEC-542` Anm. 10.
- [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- `AGENTS.md` §3 und §4 sowie `harness/README.md` §Sensors.

---

## Findings

Die Nachschau des Basisabgleichs hat keine neuen Befunde ergeben.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Übernahme von `38c99b67e` | Übernommene Git-Einträge stimmen mit der veröffentlichten Basis überein. |
| `harness/README.md` | Die kombinierte Übersicht enthält die Persistenzzeile und die geprüften 432-Sensorzeilen. |
| Reader und Fixtures | Werkzeugschnitt, Hashleser und Prüfbeispiele sind bytegleich zu `2c34ea631`. |
| Generierte Matrix | Die Matrix ergänzt gegenüber der veröffentlichten Basis zehn Zeilen für den Einheitenblock. |
| Fallliste | Bytegleich mit der alten Fallliste auf identischen Eingängen. |
| Stempel | Archiv, Persistenz und Keycloak haben geprüfte, passende Eingänge. Fixture-Stempel aus `2c34ea631` gilt. |

## Beobachtete Laufbelege

- `git diff --check 38c99b67e..25121eecc` und der Vergleich der übernommenen Git-Einträge endeten mit Exit 0.
- `vergleich-38c99b67e/falllisten.sha256` führt den gemeinsamen Hash `d66efcfe…`. Der lesende `cmp` endete
  mit Exit 0. Die Matrix meldet 2.198 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Befunde.
- Die drei Linux-x86_64-Eingangshashes aus `vergleich-38c99b67e/integrationshashes.tsv` stimmen jeweils mit
  den Git-Stempeln überein. Die Matrix verweist auf alle drei Stempel. Der Persistenzeingang ist `62c67d8d…`.
- Die Dokumentationsprüfung meldete 2.733 Dateien und 0 Befunde. Die Stempelprüfung meldete gültige Stempel.
  Der Reviewer führte die Vergleiche lesend aus und wertete die vorhandenen Implementer-Laufbelege aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

Die Code-Nachschau gibt `25121eecc` frei. Der Vollgate-Nachweis deckt den exakten sauberen Stand.
Die unabhängige Verifikation des Lieferumfangs folgt.
