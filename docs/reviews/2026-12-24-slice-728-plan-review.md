# Review-Report: slice-728 — Abdeckungsziel der Persistenz auf 80 % stellen, Plan — 2026-12-24

**Review-Art:** Plan — Slice-Plan vor dem Bau gegen Spezifikation, ADRs, Hard Rules und Gates.

**Gegenstand:** Entwurf des Plans von `slice-728` und seiner Zeilen in der Roadmap, gelesen gegen `main`, `c18092bcb`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- `slice-728` §1 bis §8, Zeilen der Roadmap
- SPEC-294 Anm. 3, SPEC-513 Anm. 6, SPEC-537 Anm. 8, SPEC-538, SPEC-539, SPEC-542 Anm. 10 Nr. 7
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1, 7 und 8,
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md)
- `.d-check.yml`, `tools/repo/coverage-check.sh`, `tools/repo/coverage/untergrenzen.txt`, `tools/repo/stempel.sh`
- `AGENTS.md` §3.6

**Selbst gefahren.** d-check in einem Klon mit den geplanten Änderungen; `tools/repo/coverage-check.sh` mit gestellter
Konfiguration und eigenem Berichtsverzeichnis über den Messdaten des letzten `make test` im Hauptbaum:

| Lauf | Ergebnis |
|---|---|
| Ziel und Pin entfallen, Untergrenze 80 | d-check 0 Befunde; `coverage-check` Exit 0, 3456 von 4068 Zeilen (84,9 %), `untergrenze` 80, `ziel` 80, `abstandZiel` 0.0, `regelUntergrenze` `null` |
| Pin `coverage-line-target` bleibt | zweimal `pinsync-no-match` |
| Konfiguration bleibt bei 75 | `pinsync-mismatch` an `coverage-line-floor` |
| Untergrenze 85 | `coverage-check` Exit 1 |
| Zeile `ziele:` mit 75 | Exit 0, Abstand zum Ziel 75 % |
| Zeile `ziele:` mit 80 | Exit 2 |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | CZ-2 erwartet im Bericht `regelUntergrenze` 80. Das Feld nennt nur eine höhere Untergrenze als die geltende; steht sie auf 80, ist es `null`. Die Zelle lässt sich so nicht belegen. | SPEC-537 Anm. 8 Nr. 8 | `slice-728` §3, CZ-2 · „`untergrenze` und `regelUntergrenze` 80“ | ja — `make coverage-check` | Zelle mit falscher Erwartung |

**Wortlaut zu F-1**, Spalte „Erwartung“ von CZ-2:

> `untergrenze` 80 und `regelUntergrenze` `null`, kein Hinweis zum Modul; Pin `coverage-line-floor` grün

## Antworten auf die Prüffragen

- **Neue ADR nötig?** Nein. [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) legt im ersten Trigger
  selbst fest, dass ab 80 % wieder das Ziel aller Module gilt. Die Untergrenze anzuheben, braucht nach
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 keine ADR.
- **Ist der Wegfall des Pins eine Lockerung nach `AGENTS.md` §3.6?** Nein. Der Pin hält zwei Zeilen gleich, die beide
  entfallen. Das Ziel ist keine Schwelle; die Schwelle hält weiter `coverage-line-floor`, und nur diesen Pin verlangt
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7. Bliebe der Pin, wäre
  `make docs-check` rot. Die Restgrenze nennt §6 des Plans.
- **Löst `.d-check.yml` weitere Läufe aus?** Nein. Die Datei ist kein Eingang eines eingecheckten Stempels und kein
  Auslöser der E2E. Ungültig wird allein der lokale Doku-Stempel, d-check fährt also einmal neu. Ein reiner Doku-Stand
  ist es nicht; `make gates` ist nötig und eingeplant.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlaut für SPEC-538, SPEC-539 und SPEC-294 Anm. 3 | geprüft, ohne Befund; kein Widerspruch zu SPEC-537 Anm. 8 Nr. 5 |
| CZ-1 und CZ-3 samt Mutationen | gefahren, wie beschrieben |
| Rechnung „rund 250 Zeilen“ | nachgerechnet: 252 Zeilen bis 80 % |
| Status im ADR-Index, Abgrenzung, Trigger, Risiken | geprüft, ohne Befund |
| Roadmap-Zeilen | lassen sich nach denen von `slice-727` anwenden, ohne Befund |
| `make gates`, `make coverage-fixtures` mit der Änderung | nicht gefahren; das leistet der Bau |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zelle mit falscher Erwartung

## Verdikt

**Merge-blockierend:** nein. F-1 wird vor dem Bau im Plan berichtigt; eine Nachschau ist nicht nötig.

**Übergabe:** an den Architect als Verfasser. Der Bau wartet auf die Freigabe des Nutzers. Dieser Report ersetzt keine
Verifikation.
