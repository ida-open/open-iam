# Review-Report: slice-227 — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-227`, Diff `8da1b07f..09dab0df` im separaten, unveränderten Arbeitsbaum.
Der Vorgänger `8da1b07f` liegt auf `main`.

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

- `slice-227` §1 und §3, Folge `slice-228` und Hard Rules in [AGENTS.md](../../AGENTS.md).
- [LH-FA-21 und LH-QA-19](../../spec/lastenheft.md) sowie [ARC-034 und ARC-035](../../spec/architecture.md).
- [SPEC-513 Anm. 6 und SPEC-081](../../spec/specification.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7–8 und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2–3 und 5–6.

---

## Findings

Die Spalten folgen dem Output-Schema des Reviewer-Skills und der Ziel-Form aus
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Bei Gradle-Exit ungleich 0 kann eine gleichhashige Testkit-Stichprobe unter `--continue` frische PASS-Berichte erzeugen. Scheitert deren Ablage im aktuellen Berichtsverzeichnis etwa wegen Platzmangels, endet der Abschluss vor dem Entzug der geprüften Gruppe mit Exit 2 und lässt den passenden Altbeleg für weitere Läufe stehen. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8, SPEC-513 Anm. 6 Nr. 5 | [tools/repo/stempel.sh](../../tools/repo/stempel.sh) · `frischer Bericht von $modul konnte nicht abgelegt werden` | nein, die Fälle von `make stempel-probe` decken keinen Schreibfehler im aktuellen Berichtsverzeichnis ab | Fehler bei Berichtsausgabe verhindert Entwertung |
| F-2 | MEDIUM | Ein nicht abfangbarer Abbruch nach Anlegen von `.abschluss.*` hinterlässt das Staging-Verzeichnis unter `stempel/`. Der nächste Testlauf räumt nur sein eigenes Staging-Verzeichnis auf, und `make stempel-check` wertet den Rückstand als unbekannte Einheit, selbst wenn der Wiederholungslauf sämtliche Beleggruppen korrekt abgelegt hat. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 und 7, Maintainability | [tools/repo/stempel.sh](../../tools/repo/stempel.sh) · `mktemp -d "$root/stempel/.abschluss.XXXXXX"` und `"$root"/stempel/.[!.]*` | ja, `make stempel-check` meldet das verbliebene Verzeichnis nach dem Wiederholungslauf | Abschlussrückstand blockiert Wiederholung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/stempel.sh` · abgeschlossener Gradle-Fehllauf ohne Ablagefehler | geprüft, ohne Befund. Ein gültiger Altbeleg mit anderem Hash bleibt bytegleich. Berichtsdateien und Herkunft des aktuellen Laufs verwenden die frische Ausgabe. |
| `tools/repo/stempel.sh` · Übernahme und Stichprobe im regulären Abschluss | geprüft, ohne Befund. Kennung, Hash und vollständige Berichtsdateien bestimmen die Übernahme. Ein abweichender Stichprobenbericht entwertet die Gruppe. |
| `tools/repo/gradle.sh`, `tools/repo/contract-test.sh` · Status des aktuellen Laufs | geprüft, ohne Befund. Der Einstieg zieht den vorigen Status ab. Fehlender, ungültiger oder roter Status blockiert den Summenbericht. |
| `tools/repo/*-probe.sh` · reguläre Fehllauf- und Wiederholungsfälle | geprüft, ohne Befund. Die Fallorakel prüfen Altbelegbytes, aktuelle Herkunft, die erneute Wahl der Einheit und die Ablehnung alter Summenberichte. |
| `spec/`, `docs/developer/`, `harness/`, `repo.mk` · Übernahmeregel, Sensorbindung und Gate-Schwellen | geprüft, ohne weiteren Befund. Der Diff ändert weder Prüffälle der Port-Verträge noch Auswahl oder Schwellen der Gates. Die geänderten Sensorbindungen stehen im Harness-Index. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehler bei Berichtsausgabe verhindert Entwertung ·
Abschlussrückstand blockiert Wiederholung.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft das Entwerten eines geprüften Belegs, F-2 den nächsten Gate-Lauf nach Abbruch.

**Übergabe:** Lokal an den Implementer per Review-Report. Der Review hat den festen Stand statisch geprüft.
Die getrennte Ausführung der Gates und die DoD-Verifikation belegen die nachfolgenden Rollen.
