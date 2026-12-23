# Review-Report: slice-700 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Spezifikation und Entscheidungen, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-700` @ `3d3ea3420`, Diff gegen die Basis `d997908e4` ohne den Merge `b6f274882`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein Pfad auf den
> geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-700, §1 bis §8, und das Review vom selben Tag
- [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md),
  [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md)
- SPEC-513 Anm. 6 Nr. 6, 9 und 10, SPEC-542 Anm. 10 Nr. 4, 6, 7 und 11
- eigene Läufe in Wegwerfkopien (unten); eigene Protokolle des Implementers zu den Mutationen lagen mir nicht vor

---

## DoD-Punkte

Eine Einheit, die ohne passenden Stempel als `PASS` gälte, wäre eine falsche Freigabe. Die Liefer-Punkte 1 und 2
brauchen deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Übernahme | erfüllt | P1 bis P3, P9, P10, I1, I2 grün, Mutationen rot |
| Handschalter | erfüllt | P4 bis P7, I3 bis I6 grün, Mutationen rot |
| Texte | erfüllt | jede Zeile beider ADR-Tabellen umgesetzt, `AGENTS.md` §3.8 im Wortlaut; je im Commit des Skripts (`4caff5f14`, `0b66b7600`) |
| Jede Zelle mit Fall und roter Mutation | erfüllt | „Läufe“ |
| Suchlauf nach „Stichprobe“ | erfüllt | eigener Lauf: Jede verbleibende Stelle zu beiden Läufen meint die Wahl von Hand |
| `make stempel-check`, zweiter Lauf von `make integration-test` | offen | O-1 |
| E2E | geschuldet, offen | O-2 |
| `make gates`, zweiter Lauf nach einer Doku-Änderung | offen | O-3 |
| Review | liegt vor | annehmbar ohne Auflage |
| Closure-Notiz, Register, Risiken, Paarungen | ausstehend | Closure |

## Satztabelle

Die Tabelle in §3 deckt jeden Satz, den die beiden ADRs ändern. Der Code folgt ihm: `plan` und `integration` setzen
`stichprobe` allein aus der genannten Variable, sonst entscheidet der Stempel. Die nicht geänderten Sätze aus SPEC-542
Anm. 10 Nr. 4 (Vorbedingungen, Exit, Form der Compose-Datei) halten bestehende Fälle. Die Ausnahmen zu Nr. 9, 10 und 11
sind begründet: Sie nennen, was kein Lauf findet. Die DoD sagt nichts zu, was §1 ausschließt.

## Plan gegen Diff

Jede geänderte Datei steht in §3. Aus §3 fehlt allein `stempel/`; diese Dateien schreiben erst die Läufe an der
Closure. `STICHPROBE_ZAHL`, `arbeitsbaum_hash`, `stichprobe.art` und `rotiert` kommen in `tools/`, `repo.mk`,
`build-logic/`, `harness/` und `docs/developer/` nicht mehr vor.

## Läufe

Je Lauf eine eigene Kopie von `3d3ea3420`, eine Mutation in `tools/repo/stempel.sh`:

- **Ohne Mutation:** `tools/repo/stempel-probe.sh` 1450 Fälle, 0 abweichend, Exit 0. `tools/repo/integration-probe.sh`
  ohne Abweichung in allen Fällen zu I1 bis I6. Der spätere Teil mit Gradle braucht die gebundenen Werkzeuge und endet
  in der Kopie mit Exit 2; ihn trägt `make gates` (O-3).

| Mutation | Zelle | Abweichende Fälle |
|---|---|---|
| ab drei passenden Stempeln wählt der Hash eine Einheit | P1, P3 | 56 |
| bei höchstens zwei passenden fahren alle | P2 | 29 |
| Wahl übergangen, `plan` | P4 | 51 |
| alte Wahl bleibt in `build/stempel/saetze` | P5 | 10 |
| Prüfung der Kennung entfällt, `plan` | P6 | 8 |
| Vergleich des Berichts entfällt | P7 | 15 |
| Stichprobe mit Exit 2 endet mit 0 | P7 | 7 |
| Vergleich des Hashes entfällt | P9 | 12 |
| fehlender Stempel gilt als passend | P10 | 81, danach bricht die Probe mit Exit 2 ab |
| Form des Stempels ungeprüft | P10 | 40 |
| selbsttätige Wahl in `integration` | I1, I2 | 7 |
| Wahl übergangen, `integration` | I3, I4 | 21 |
| Stempel bleibt nach rotem Lauf | I4 | 8 |
| Exit des Laufskripts verworfen | I4 | 4 |
| Einheit ohne passenden Stempel gilt als Stichprobe | I5 | 5 |
| Prüfung der Kennung entfällt, `integration` | I6 | 2 |
| Docker wird auch bei lauter passenden Stempeln gerufen | I1 | 3 |

Jede Mutation ist an der Zelle rot, die §3 nennt. `rote-stichprobe-endet-mit-0` fährt in jedem Lauf der Probe mit und
wird von der Kernprobe erkannt. Damit ist auch P7 belegt, das das Review nicht selbst mutiert hat.

## Befunde

Keine.

**Offen, laut Auftrag gemeinsam mit slice-702 gefahren:**

- **O-1:** Der Slice ändert `tools/repo/stempel.sh`, einen Eingang jeder Einheit; bis zum Lauf passt kein Stempel. Zu
  fahren ist `make integration-test` zweimal: Der erste Lauf schreibt die Stempel, der zweite nennt jede Einheit
  übernommen.
- **O-2:** `tools/repo/stempel.sh` und `tools/repo/gradle.sh` gehören zum Rahmen nach SPEC-513 Anm. 6 Nr. 3 und lösen
  nach SPEC-542 Anm. 10 Nr. 7 E2E aus. Alle E2E-Targets laufen auf dem Stand für `main`.
- **O-3:** `make gates`, danach ein zweiter Lauf nach einer Änderung allein unter `docs/`, mit beiden Dauern in §7.

Ändert slice-702 vorher `plan`, `satz`, `integration` oder `abschluss` in `tools/repo/stempel.sh`, gelten die roten
Belege oben für den gemeinsamen Stand nur, wenn die betroffenen Zellen dort erneut rot werden.

## Verdikt

Die drei Liefer-Punkte sind erfüllt, ohne Befund. Für den Merge fehlen allein die Läufe O-1 bis O-3 und die
Merge-Bedingung aus §4 des Plans.
