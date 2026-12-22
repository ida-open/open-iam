# Review-Report: slice-576, Nachreview dreier Commits — 2026-12-22

**Review-Art:** Spezifikation, mit dem zugehörigen Prüffall; Nachreview nach Schritt 21 des Implementer-Ablaufs.

**Gegenstand:** Zweig `slice-576`, drei Commits:

- `8a5666918` — Spezifikation, `harness/sensors/e2e-report.md`
- `5a84e5093` — Plan und Spezifikation
- `4d91906d9` — `tools/repo/e2e-report-selbsttest.sh`, `harness/sensors/e2e-report.md`

**Skill:** `.harness/skills/reviewer.md` Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [Verifikation vom 2026-12-22](2026-12-22-slice-576-verifikation.md), V-1 und V-2 als Anlass; Plan slice-576, Zelle 10a
- `SPEC-513` Anm. 6 und `SPEC-545` Anm. 12 Nr. 5 in der
  [Spezifikation](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
  [`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | INFO | Die Fälle „nicht lesbar“ entziehen die Leserechte mit `chmod 000`. Für `root` bleibt die Datei lesbar; ein Lauf als `root` meldet diese drei Fälle rot, obwohl der Abgleich stimmt. Der Fehler geht zur sicheren Seite, und die Gates laufen am Rechner des Entwicklers. | `SPEC-513` Anm. 6 Nr. 3 | `tools/repo/e2e-report-selbsttest.sh` · `liste_datei_fall` | ja — Lauf als `root`; hier nicht gefahren | Prüffall hängt am Benutzer des Laufs |

## Folgen die Regeln?

| Regel | Ergebnis |
|---|---|
| Exit 2 ohne lesbare Datei (Nr. 3) | folgt aus [`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4: Ohne die Datei fehlt der Nachweis, ein Befund über Target oder Task ist nicht möglich. Exit 1 bleibt dem fehlenden Target oder Task |
| Ausnahme der drei Selbsttest-Targets (Nr. 6) | widerspruchsfrei zu `SPEC-545` Anm. 12 Nr. 5, die dasselbe für `make spec-abdeckung-selbsttest` sagt, und deckungsgleich mit `repo.mk` und `stempel.sh satz` |
| [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) | unberührt: Beide Regeln lockern kein Gate. In `make gates` laufen die drei Targets weiter nach `make test` |

## Proben

Der Klon stand auf `762d861f6`; das Skript ist dort byte-gleich mit `4d91906d9`.

| Probe | Ausgang |
|---|---|
| Rezeptzeile von `make e2e-report-selbsttest`, intakt | Exit 0, Satz übernommen |
| dieselbe Zeile, jede der drei Dateien einmal ohne Leserechte und einmal gelöscht | sechsmal Exit 2 mit der Zeile der Datei; der Satz läuft nicht |
| `make -n` für jedes der drei Targets allein | kein `make test` |
| `make -n` für jedes der drei Targets mit je einem von zwölf Zielen, die `make test` einziehen oder sind | 36 von 36: `make test` steht vor dem Satz |
| `stempel.sh satz fixtures-stempel-probe`, letzte Wahl mit fremdem Hash | übernommen |
| derselbe Aufruf, letzte Wahl mit gleichem Hash | als Stichprobe gefahren, `PASS` |

Protokoll des Implementers zu Zelle 10a (`mut4.txt`), gelesen, nicht wiederholt:

| Mutation | Ausgang |
|---|---|
| intakt | Exit 0 |
| `return 2` zu `return 1` | Exit 1, alle sechs Fälle rot |
| je eine Datei fehlt in der Schleife (drei Mutationen) | je Exit 1, genau die zwei Fälle dieser Datei rot |
| `-r` zu `-e` | Exit 1, genau die drei Fälle „nicht lesbar“ rot |

Der Prüffall belegt damit Exit-Code, Zeile, jede Datei und beide Zustände.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel | geprüft, ohne Befund: Die geänderten Stellen nennen weder ADR noch Slice |
| Zweite Stellen in der Spezifikation: `laeufe.tsv`, „Listenabgleich“, „Abgleich der“ | geprüft, ohne Widerspruch |
| Kopf von `tools/repo/e2e-report-selbsttest.sh` | geprüft, ohne Befund: Aufruf, Exit-Codes und die Zusage zu den gestellten Bäumen stimmen mit dem Code überein |
| `harness/sensors/e2e-report.md` | geprüft, ohne Befund: Exit 1 und 2, die drei Dateien und „der Satz läuft dann nicht“ stimmen |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` zu den drei Targets | geprüft, ohne Widerspruch zu Nr. 6 |

## Nicht geprüft

- Volle Läufe: `make gates` steht im Protokoll des Implementers mit Exit 0 auf `c23b41a4a` und `3fccfcbd0`.
- Die übrigen Teile des Slice; dafür gelten Code-Review, Nachschau und Verifikation.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Prüffall hängt am Benutzer des Laufs

## Verdikt

**Merge-blockierend:** nein. `8a5666918`, `5a84e5093` und `4d91906d9` sind geprüft; V-1 und V-2 der Verifikation sind
damit in Spezifikation, Prüffall und Beschreibung geschlossen.

**Übergabe:** an den Implementer für die Closure; R-1 ohne erwartete Aktion.
