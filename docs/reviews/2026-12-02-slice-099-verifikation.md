# Verifikation slice-099: SOLID-Regelsatz-Messung — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`), kurze Fassung auf Wunsch des Operators. Geprüft
wird gegen DoD (§2) und Plan (§3, §6) des
[Slice](../plan/planning/in-progress/slice-099-solid-regelsatz-messung.md), Bezug
[LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), nicht gegen den Diff.

**Vorbehalt:** Gebaut hat w2; Verifier ist ein frischer Kontext in Arbeitsbaum `/Development/open-iam-verif-099` (Stand
`6d665fb`, Messbericht aus `a8f8f9f` und `c42757c`). Die Review `2026-12-02-adr-0076.md` und die Nachschau
`2026-12-02-adr-0076-nachschau.md` prüften die
**[ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md)**, nicht
die DoD dieses Slice; sie tragen hier nur die Zahlen,
die ich unten selbst nachgezählt habe, und keine DoD-Zeile.

**Keine Mutation, kein Durchstich:** Der Slice ändert keinen Code und keine Datei außerhalb von `docs/`; Mutations-
und Durchstich-Belege
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind nicht ausgelöst.

## DoD Zeile für Zeile

| Nr. | Zusage (§2) | Beleg | bestätigt |
|---|---|---|---|
| 1 | Messbericht je Regel: Buchstabe, Befunde, Verteilung, Schwelle ≤5, Laufzeit, Urteil, gelesene Fundstellen; Rohdaten daneben | `README.md` §2 trägt je Regel alle Spalten (Verteilung als Befunde je Schwelle), §3 liest Fundstellen, §8 und 17 Rohdateien liegen daneben. Stichproben unten | ja, mit V-1 |
| 2 | Empfehlung: ≤10 Regeln, Schwellen, neue Ausnahmen, Gate-Laufzeit, Zielwert je Buchstabe, Konsist/a-check für D, L, O | §6: neun Regeln, 8 neue Ausnahmen, 8,2 bis 8,4 s, Zielwerttabelle S/O/L/I/D; §5 zu D, L, O | ja |
| 3 | Offene Entscheidungen des Menschen in §3 und §7 | Slice §7: neun Entscheidungen, §3 trägt den Stand | ja |
| 4 | `make docs-check` und `make gates` grün | `make docs-check-host` auf diesem Stand grün (siehe Läufe); `make gates` nicht von mir gefahren: kein Code-Diff, der Arbeitsbaum hat kein d-check. Ein Beleg des Implementers liegt nicht vor | docs-check ja; gates **nicht belegt** (V-2) |
| 5 | Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review | Es gibt kein Review von slice-099; vorhanden sind nur die Berichte zu [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (andere Prüfmenge). Das Kästchen ist offen | nein, steht aus |
| 6 | Jedes Risiko aus §6 trägt einen Ausgang | Ein Risiko, Ausgang „weiter offen, im Bericht benannt“; §7 des Berichts nennt die Grenze | ja |

Closure-Zeilen, die noch fehlen (ohne Wertung): alle sechs Kästchen stehen offen; §7 Closure-Notiz ist ausdrücklich
„keine Closure“ und trägt keinen Lerneintrag; Entscheidungen des Menschen (Closure-Trigger §5) sind nicht getroffen;
Review von slice-099 fehlt; `make gates`-Beleg fehlt.

## Eigene Stichproben

1. **Reihe „leicht“** (`befunde-tdswire-linie-leicht.txt`): 1113 Zeilen; davon 453 mit Testpfad (`/src/test/`,
   `/src/durchstich/`, `/testing/`, `Test.kt`, `TestBase`), also 660 Haupt; 164 verschiedene Paare (Datei, Regel);
   `MaxLineLength` 752, `MagicNumber` 212, `FunctionNaming` 39. Stimmt mit Bericht §4 und mit den Zahlen des Reviews
   zu [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) überein.
2. **Laufzeit:** `bash tools/repo/solid-check.sh` zweimal (warm, Wegwerfkopie, `make solid-check` selbst bricht am
   fehlenden d-check ab): Wandzeit 6,9 s und 8,3 s, Ergebnis `8 Befund(e), davon 0 FAIL` wie `befunde-gate-ist.txt`.
   Die Angabe des Berichts (9,7 bis 10,0 s mit `make`-Vorlauf) ist plausibel,
   nur die Größenordnung belegt; die
   Aussage „keine Reserve gegenüber 10 s“ habe ich nicht widerlegt, aber auch nicht bestätigt (siehe V-3).
3. **Berichtigung c42757c:** `konsist-messung.txt` führt 21 `KONKRET`-Zeilen, davon 13 in `src/main` (8 in `src/test`,
   nicht gezählt). Von den 13 sind 5 Dienstklassen echt (`RecalculationRunner` 2, `ObjectComponent`,
   `ProcessStepEvaluation`,
   `RecalculationScheduler`) und 8 Fehltreffer (`CauseSet` 6, `BlfException` 1, `Failed` 1). Der Bericht trägt das.
   `konfig-tdswire-linie.yml` ist im Bericht §4 ausdrücklich als Nachbildung benannt.
4. **Diff:** `git diff --name-only a8f8f9f^ c42757c` führt nur Dateien unter `docs/`; weder `tools/repo/solid/`, noch
   `repo.mk`, `spec/`, `.d-check.yml` oder Produktcode. Abgrenzung des Slice §1 gehalten.

## Befunde

| Nr. | Stufe | Befund |
|---|---|---|
| V-1 | LOW | DoD (1) verlangt „je Regel belegt an gelesenen Fundstellen“; §3 liest nur einen Teil (nicht `ComplexCondition`, `ReturnCount`, `ThrowsCount`, `TooManyFunctions` je Klasse). Urteile dort stützen sich auf Zähldaten. Für die Empfehlung unschädlich; im Bericht benennen oder nachlesen |
| V-2 | MEDIUM | Zeile 4 und 5 der DoD sind ohne Beleg: kein `make gates`-Nachweis des Implementers, kein Review von slice-099 selbst. Vor `done/` nachholen (Review von einer anderen Maschine als w2) |
| V-3 | LOW | Die Gate-Laufzeit liegt nach Bericht bei 9,7 bis 10,0 s; mein Lauf 6,9 und 8,3 s. Streuung statt Widerspruch, aber „am Rand“ ist je Rechner verschieden; Entscheidung 6 der §7 sollte das nicht als feste Zahl lesen |

Kein HIGH.

## Läufe

- `make docs-check-host`: Exit 0 (Arbeitsbaum mit kopiertem d-check).
- `make gates`, Mutation, Durchstiche: nicht gefahren, Begründung oben.

## Ergebnis

Die Liefer-Punkte (1) bis (3) sind bestätigt, Risiko-Zeile bestätigt. Zeilen `make gates` und Review sind offen. `done/`
ist erst nach Closure-Notiz, Entscheidungen des Menschen (§5), einem Review von slice-099 und einem `make gates`-Beleg
zulässig; die Messung selbst ist tragfähig.
