# Review-Report: slice-701 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-701` @ `4da3f2ec6`, Diff gegen die Basis `8a734a333`; dazu das Delta `a2951fc47`, das F-1
und F-2 des Reviews behebt, und `532a26368`, das allein den Plan nachzieht.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein Pfad auf den
> geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-701, §1 bis §8, und das Review vom selben Tag (`57d57b258`)
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-054 „Stufen vor dem Release“, SPEC-513 Anm. 6 Nr. 3, SPEC-542 Anm. 10 Nr. 5 bis 7
- Gate-Protokoll, Gate-Nachweis und Mutationsprotokolle des Implementers, dazu eigene Läufe (unten)

---

## DoD-Punkte

Beide Hooks schützen den Hauptzweig vor ungeprüftem Code. Ein falsches Durchlassen wäre eine falsche Freigabe; die
Liefer-Punkte 1 und 2 brauchen deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Gemeinsame Prüfung | erfüllt | `modus_grund` und `basis_versuch` stehen allein in `tools/repo/doku-weg.sh`, beide Hooks binden sie ein; `record-gates.sh` schreibt den Tree. Am Stand `8898d06d5` ist er gleich dem Tree des Commits |
| Beide Hooks | erfüllt | „Läufe“ unten; am echten Arbeitsbaum gibt der Stop-Hook den Doku-Commit `4da3f2ec6` nach dem Lauf auf `8898d06d5` frei |
| Texte | erfüllt für die Stellen aus §3 | V-1: eine weitere Stelle fehlt in §3 |
| Jede Zelle mit Fall und roter Mutation | erfüllt am Stand `4da3f2ec6` und am Delta | „Läufe“ und „Delta“; §7 des Plans nennt Exit und Commit |
| `make stempel-check` | erfüllt | „Selbstprobe und Stempel gueltig“ im Gate-Protokoll, keine Integrations- oder Generator-Einheit genannt; der Diff ändert keinen Eingang eines Stempels |
| Kein E2E | erfüllt | „E2E“ unten |
| `make gates` | belegt für `8898d06d5`, offen für das Delta | O-1 |
| Review | liegt vor | kein HIGH oder MEDIUM; F-1 und F-2 mit `a2951fc47` behoben |
| Closure-Notiz, Register, Risiken, Paarungen | ausstehend | Closure |

## Satztabelle gegen SPEC-054

Jeder Satz der Festlegung zum Doku-Weg hat in §3 einen Fall oder eine begründete Ausnahme. Der Code folgt dem
Wortlaut: drei Basen am Laufende, eine genügt, ohne Nachweis allein der Stand von `main`; beim Push der Stand von
`main` auf dem Remote, ersatzweise der geprüfte Inhalt; im strengen Modus allein der Hash. Die Menge ist `.md` unter
`docs/` und `spec/` und `.md` der Wurzel. Die DoD sagt nichts zu, was §1 ausschließt.

## Plan gegen Diff

Jede geänderte Datei steht in §3, und jede Datei aus §3 ist geändert. `repo.mk` und `working-tree-hash.sh` sind
unberührt, wie §1 es verlangt.

## Läufe

- `make pre-push-probe`, eigener Lauf in einer Wegwerfkopie auf `4da3f2ec6`: 197 Prüfungen, 0 rot, Exit 0.
- Mutationen des Implementers auf `8898d06d5`: Jede ist an der Zelle rot, die §3 nennt. Je Protokoll liegen Diff und
  Ausgabe vor; das Skript bricht ab, wenn eine Stelle nicht genau einmal trifft.
- Eigene Mutationen auf `4da3f2ec6`, je in eigener Kopie:

| Mutation | Ergebnis |
|---|---|
| `--no-renames` entfällt | rot: 14 |
| Stop-Hook liest den lokalen Zweig `main` statt `origin/main` | rot: S2, S3 und weitere |
| zweites `git add -A` entfällt; allein `--no-assume-unchanged` entfällt; allein `--no-skip-worktree` entfällt | je rot: T2 |
| EXIT-Trap des Stop-Hooks entfällt | rot: S9a |
| `spec/*.md` entfällt; in der Wurzel zählt allein `README.md` | rot: 9a und weitere; 9c |
| Modusprüfung im ersten Weg des Push-Hooks entfällt | rot: 20a, 20b, 27a |
| `cp -p` wird `cp` in `record-gates.sh` | **grün**: V-2 |

- Der Teil „Stop-Hook“ von `make selbstpruefung`, gefahren mit einem leeren Gate-Kommando in einer Wegwerfkopie: grün.
  Die geänderte Behandlung ohne Nachweis bricht ihn nicht.

**`make gates` auf `8898d06d5`:** Das Protokoll endet mit `stempel-check` und ohne Fehler, nennt aber weder Exit noch
Commit. Beides belegt der Nachweis: `record-gates` läuft allein nach grünen Gates, und seine Dateien nennen
`8898d06d5` und dessen Tree, geschrieben zum Ende des Protokolls. Bis `4da3f2ec6` ändert sich allein der Plan.

**E2E:** Keines ist geschuldet. Kein Pfad des Diffs liegt unter `referenzanwendung/` oder `referenzanwendung-typen/`,
keiner gehört zum Rahmen nach SPEC-513 Anm. 6 Nr. 3, und keines der drei Skripte aus SPEC-542 Anm. 10 Nr. 7 ist
geändert. Das gilt auch für das Delta.

## Delta `a2951fc47`

- **F-1 behoben:** Beide Aufrufe von `git diff` tragen `--ignore-submodules=none`. Entfällt es in `modus_grund` oder in
  beiden, sind S3d und S3e rot.
- **F-2 behoben:** Ist HEAD gleich dem geprüften Inhalt, geht der Push durch, nach grünem `make docs-check-host`. Gilt
  ein leerer Unterschied nicht, sind 2a, 25f und S15 rot. Das passt zu SPEC-054: Der geprüfte Inhalt ist dann genau
  der gepushte. Fall 2 kehrt sein Ergebnis um; der Plan nennt das, und 2b hält den Fall ohne Tree.
- Eigener Lauf auf `a2951fc47`: 210 Prüfungen, 0 rot, Exit 0. Der Implementer hat dort alle 37 Mutationen erneut
  gefahren, jede ist an ihrer Zelle rot.

## Befunde

| # | Schwere | Befund | Vorschlag |
|---|---|---|---|
| V-1 | LOW | `.claude/commands/plan-welle.md` sagt weiter, ein neuer Commit mit Inhalt ohne grünen Lauf lasse den Stop-Hook rot, „`make gates` erneut laufen“. Das ist seit diesem Slice falsch, und gerade die Wellen-Planung schreibt nur Doku. §3 nennt die Stelle nicht | Satz wie in `close-welle.md` fassen, Datei in §3 aufnehmen |
| V-2 | LOW | Der Kommentar in `record-gates.sh` sagt zu, dass `cp -p` eine im selben Augenblick geänderte Datei erkennbar hält. Kein Fall belegt es, die Mutation bleibt grün. Der Code ist richtig: Ein eigener Versuch mit gleicher Größe und gleichem Zeitstempel ergibt mit `cp -p` den Inhalt der Datei, mit `cp` den alten aus dem Index | Fall T5: Datei gleicher Größe nach `git add` ändern, Zeitstempel mit `touch -r .git/index` angleichen, eine Sekunde warten, Tree gegen die Datei prüfen |

**Offen:**

- **O-1:** `a2951fc47` ändert beide Hooks und `doku-weg.sh` nach dem Gate-Lauf. Nach §7 des Plans läuft `make gates`
  nach dem Merge auf `main` erneut. Das genügt SPEC-054, wenn der Lauf vor dem Push liegt; der DoD-Punkt bleibt bis
  dahin offen, und §7 nennt danach diesen Commit.

## Verdikt

Die drei Liefer-Punkte sind erfüllt, das Ziel des Operators ist erreicht: Nach einem reinen Doku-Commit verlangt der
Stop-Hook kein `make gates`, nach Code weiterhin schon. Vor dem Push fehlt der Gate-Lauf auf dem Endstand (O-1). V-1
und V-2 blockieren nicht; beide sind klein und gehören noch in diesen Slice.
