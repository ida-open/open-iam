# Review-Report: slice-700 Stichprobe über gültige Stempel abschalten — 2026-12-23

**Review-Art:** Code (Diff gegen Plan, ADRs und Hard Rules)

**Gegenstand:** `d997908e4..0667dd640` ohne den Merge `b6f274882`, Zweig slice-700

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** Plan von slice-700, [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md),
[ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md), SPEC-513 Anm. 6,
SPEC-542 Anm. 10, `AGENTS.md` §3.8, die fünf Commits.

**Vorgehen:** Diff gelesen, dazu beide Proben und 13 eigene Mutationen in Wegwerfkopien gefahren. Gekürzt waren sie so:
`stempel-probe.sh` ohne die Mutationen der Kernprobe und mit einem statt fünf Sätzen, `integration-probe.sh` bis vor
den Abschnitt „Test-Tasks von make test ohne Docker“. Nicht gefahren: die vollen Proben, `make gates`,
`make integration-test` und die E2E. Die drei letzten folgen nach Auftrag gemeinsam mit slice-702.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | In meiner Shell steht im `PATH` ein eigenes `rm` der Agenten-Umgebung vor dem des Systems. Dort wichen 9 von 704 Fällen ab, alle zum blockierten Entzug; in einem Lauf im Hintergrund war derselbe Stand ohne Abweichung. Vermutlich verträgt sich der Stellvertreter für `rm` in der Probe nicht mit dem Wrapper. Die Fälle sind älter als dieser Slice und unverändert. Weil der Slice den Stempel der Probe ungültig macht, kann `make gates` daran aber rot werden. | eigener Lauf | `tools/repo/stempel-probe.sh`, `rm_befehl` | ja | Probe hängt an der Umgebung des Aufrufers |

Kein Befund blockiert. F-1 verlangt keine Änderung hier. Wird die Probe im gemeinsamen Gate-Lauf an genau diesen Fällen
rot, ist zuerst `command -v rm` zu prüfen.

## Antworten

1. **Übernahme:** `plan` übernimmt genau dann, wenn Form, Hash und die nötigen Beilagen des Stempels gelten; sonst fährt
   die Einheit. Dasselbe gilt in `integration`. Beide Zweige, die von sich aus eine Einheit wählten, sind weg.
2. **Wahl von Hand:** wirkt in beiden Läufen. `STICHPROBE` ohne passenden Stempel endet mit Exit 2 und ohne Plan.
   `STICHPROBE_INTEGRATION` ohne passenden Stempel fährt und schreibt ihn, eine fremde Kennung endet mit Exit 2. Ein
   geänderter Eingang fährt auch neben der Wahl.
3. **Entfallenes:** `arbeitsbaum_hash`, `STICHPROBE_ZAHL`, `stichprobe.art` und `rotiert` haben keinen Leser mehr. Die
   Entscheidung `stichprobe`, die `contract-test.sh` und `coverage-check.sh` lesen, bleibt.
4. **Texte:** `AGENTS.md` §3.8 steht im Wortlaut der ADR, die Dateien beider Textlisten sind nachgezogen, je im Commit
   des Skripts. Ein Suchlauf findet keine Stelle mehr, die eine selbsttätige Stichprobe beschreibt.
5. **Mutationen:** tragen, siehe unten.
6. **Einschränkung bei den I-Kopien:** unschädlich. In meinen Kopien ohne den späteren Abschnitt endet jede I-Mutation
   mit Exit 1, die unveränderte Fassung mit Exit 0 und 272 Fällen ohne Abweichung.

| Mutation | Zelle | Abweichende Fälle |
|---|---|---|
| keine | alle | 0 |
| Wahl nach einem Hash wieder eingesetzt, `plan` | P1, P3 | 54 |
| bei höchstens zwei passenden alle | P2 | 21 |
| Wahl übergangen, `plan` | P4 | 11 |
| alte Wahl bleibt in `saetze` | P5 | 2 |
| Prüfung der Kennung entfällt, `plan` | P6 | 8 |
| Vergleich des Hashes entfällt | P9 | 12 |
| Stempel zählt ohne Prüfung der Form | P10 | 40 |
| selbsttätige Wahl wieder eingesetzt, `integration` | I1, I2 | 7 |
| Wahl übergangen, `integration` | I3 | 21 |
| Stempel bleibt nach rotem Lauf | I4 | 8 |
| Exit verworfen | I4 | 6 |
| Einheit ohne passenden Stempel gilt als Stichprobe | I5 | 5 |
| Prüfung der Kennung entfällt, `integration` | I6 | 2 |

P7 habe ich nicht selbst mutiert. Die Mutation `rote-stichprobe-endet-mit-0` steht in der Probe und fährt in jedem ihrer
Läufe mit.

## Negativbefunde

- `AGENTS.md` §3.8: Kein Commit des Slice ändert eine Datei unter `stempel/`.
- `AGENTS.md` §3.6: Beide Lockerungen haben ihre angenommene ADR; keine weitere Prüfung entfällt.
- `AGENTS.md` §3.7: Die geänderten Kommentare beschreiben den heutigen Stand und stimmen mit dem Code überein.
- Plan: P8 ist durch I1 ersetzt, die Dateien des Diffs stehen alle in §3.

## Verdikt

**Annehmbar: ja, ohne Auflage.** Offen sind allein die Läufe, die der Plan für die Closure verlangt. Eine Nachschau
braucht es nicht, solange slice-702 die hier geprüften Stellen nicht ändert.
