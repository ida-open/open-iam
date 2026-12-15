# Review-Report: slice-464 — Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-464, Korrekturdiff `e9f0a88bb4f04e191431525b85a2ba80d7a4cf45`
bis `fab75472dde27f376ff9eac8898abec900e55f68`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- [Erstbericht](2026-12-15-slice-464-review.md) auf `e9f0a88bb`, F-1 und F-2. Plan slice-464 §§3 und 7.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c), 4, 7 und 8,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und `SPEC-513` Anm. 6.
  Die fünf Integrations- und DDL-Einheiten folgen
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
- `AGENTS.md` §§3.1, 3.7, 3.8, 4 und 6. Baseline `v7.0.0` ·
  `regelwerk/modul-10-review-harness.md` §§Finding-Kategorien und Harness-Einordnung.
- Implementer-Belege `nacharbeit-eng.log` für `417be4f76c20fc3dbf072b8cef8d861c028f54f5` und
  `nacharbeit-vollgate.log` für `4609c711623e62e356d13c193e0067712bb2253f`. Zum Vollgate gehören
  `nacharbeit-vollgate-arbeitsbaum.txt` und `nacharbeit-vollgate-stempelabgleich.tsv`.

---

## Findings

Keine neuen Findings.

| Befund des Erstberichts | Klasse | Ausgang und Beleg |
|---|---|---|
| F-1 | Gestellte Prüfung übernimmt Git-Kontext des Aufrufers | Behoben. `selbstprobe_in` entfernt den repo-lokalen Git- und den Pathspec-Kontext vor dem ersten `git init --template=` und dem nachfolgenden `git add`. Sie verwendet eine eigene Git-Konfiguration. Der Fixture-Satz entfernt den geerbten Kontext vor beiden Hash-Abfragen und bindet diese an den eigenen Worktree. Die gestellten Fälle prüfen einen bytegleichen Aufruferindex, einen fremden Git-Kontext und eine geerbte Vorlage. |
| F-2 | Stempelprüfung liest fremde Eingänge | Behoben. Der Satz liest `SATZ_EINGANG` vor `tabelle` und verwendet für die Prüfsummen und den Einheitshash dieselbe Dateiauswahl. Der gestellte Satz übernimmt den gültigen Stempel trotz unbeteiligter unlesbarer Projektdatei bytegleich. Die Probe erkennt auch deren Aufruf durch `sha256sum`, falls Laufrechte eine tatsächliche Leseverweigerung verhindern. |

## Prüfnachweise

- Der enge Lauf `make -j2 stempel-probe spec-abdeckung-selbsttest` auf `417be4f76` endete nach 131 Sekunden
  mit Exit 0. Die Stempelprobe meldete 322 Fälle und die Integrationsprobe 245 Fälle ohne Abweichung. Der
  Selbsttest meldete 34 bestandene Beispiele und erkannte 83 Mutationen. `bb1ea4eac` enthält den dabei
  erzeugten Stempel des Fixture-Satzes.
- `make -j2 gates spec-abdeckung` auf `4609c7116` endete nach 458 Sekunden mit Exit 0. Fallliste und Matrix
  waren bytegleich mit den Referenzdaten aus slice-443. Die Nachschau verglich jeden der 70 Pfade aus
  `4609c7116..fab75472d` mit der aufgezeichneten Dateiliste, der SHA-256 des Git-Inhalts, dem alten und
  neuen Eingangshash und der zugehörigen Zeile `gelaufen PASS` im Vollgate. Alle 70 Pfade liegen unter
  `stempel/` und stimmen in allen Abgleichen überein.
- Das Vollgate meldete die drei nativen Integrations- und zwei DDL-Stempel am geprüften Stand als ungültig.
  Der Diff `4609c7116..fab75472d` enthält keinen dieser Stempel. Ihre Erneuerung und Prüfung folgt in der
  getrennten Integration und Verifikation.

Die Nachschau las Git-Objekte und vorhandene Laufbelege. Der Reviewer hat keine Gates oder Integration gestartet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/stempel.sh`, Git-Kontext und Hash-Dateimenge des Fixture-Satzes | geprüft, ohne weiteren Befund an Git-Isolierung, Übernahme und Fehlerpfad |
| `tools/repo/stempel.sh`, Aufrufe ohne Satz-Eingang | geprüft, die vollständige Tabelle für Rotation und Integrationsprüfung bleibt erhalten |
| `tools/repo/stempel-probe.sh` und Sensorbeschreibungen | geprüft, beide früheren Befundklassen haben gestellte Gegenproben und die Beschreibungen nennen die geprüfte Bindung |
| `stempel/` | geprüft, alle 70 Änderungen stimmen mit den beobachteten PASS-Belegen überein |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Beide Klassen aus dem Erstbericht sind geschlossen.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind für `fab75472dde27f376ff9eac8898abec900e55f68` geschlossen.

**Übergabe:** Nachschau an den Planner. Die ausstehenden Integrations- und DDL-Belege gehören zur Verifikation
des Lieferstands.
