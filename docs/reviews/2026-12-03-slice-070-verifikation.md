# Verifikation slice-070: Rechtezähler im Bericht der Lastmessung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
`SPEC-203` Nr. 1 gegen `SPEC-386` Nr. 1 und Nr. 6, `SPEC-203` Nr. 2 a), `SPEC-189` und
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) mit
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). Gegenstand sind die Commits
`29d52d01` (Erstfassung, vom Review `2026-12-03-slice-070.md` gelesen), `4cf2e2d4` (Einarbeitung in `spec/`),
`7667150b` und `22a161e1` (Plan).

**Vorbehalt:** Der Verifier hat weder gebaut noch das Review wiederholt. Keine Aussage der Commit-Nachrichten ist ohne
eigenes Lesen übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist `make docs-check-host`. Es gibt
keinen Code.

**Stand:** `22a161e1`, zugleich `origin/main` zu Beginn (`aec62858` liegt darüber). Arbeitsbaum detached, sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Liefer-Punkt (1) ist im Stand erfüllt. Offen sind die Punkte, die erst vor `done/` entstehen
(`make gates`, Closure-Notiz, Ausgänge, Paarungen). Kein Befund über INFO.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 0 | 4 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Nr. 1 nennt den Rechtezähler als zweite serielle Grenze je Mandant | „Zweite serielle Grenze je Mandant ist der Rechtezähler (SPEC-386 Nr. 6)“ | ja |
| (1) | für jede Transaktion, die ihn erhöht | „Jede Transaktion, die ihn erhöht, hält ihn bis zum Commit, nicht nur eine rechterelevante Änderung …, auch die Aktivierung eines Berechtigungsmodells und Lebenszyklus-Befehle“; deckt sich mit dem Erhöhungs-Katalog in Nr. 6 (dort auch Aktivierung, Lebenszyklus, Zuordnen eines Service-Accounts); die geteilt sperrenden Transaktionen erhöhen nicht und sind außerhalb | ja |
| (1) | verlangt im Bericht Haltezeit und Wartezeit | „Der Bericht nennt … Haltezeit (von der Sperre bis zum Commit) und Wartezeit (von der Anforderung der Sperre, bis sie erhalten ist) je als p50, p95 und p99 in Millisekunden und ihre Zahl“ | ja |
| (1) | Abbruch und Wiederholung | „Eine abgebrochene Transaktion … zählt nicht; ihre Wiederholung ist eine eigene Transaktion“; gezählt wird, was committet | ja |
| (1) | 0 = nicht gemessen, kein Zielwert | „Erhöht keine Transaktion des Laufs den Zähler, nennt der Bericht die Zahl 0. Einen Zielwert haben beide Größen nicht.“ | ja |
| (1) | eigener, reviewter Commit an `spec/` | `29d52d01` und `4cf2e2d4` ändern je allein `spec/specification.md`; `29d52d01` ist vom Review gelesen; `4cf2e2d4` liest dieser Bericht als zweiter Leser (s. unten) | ja |
| (2) | `make gates` grün | nicht gefahren; nur `spec/` und `docs/` geändert, nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind auch die drei Durchstich-Belege nicht verlangt; `make docs-check-host` Exit 0, 735 Dateien, 0 Befunde | nein (offen) |
| (3) | Review-Report liegt vor | `docs/reviews/2026-12-03-slice-070.md` | ja |
| — | Closure-Notiz mit Lerneintrag (§7 „Offen.“) | steht aus | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | §8 sichtet zwei vorhandene `BEO-ALL/…` (`messaufbau-legt-offene-entscheidung-fest` liegt vor); Fortschreibung bei Closure | nein (offen) |
| — | Jedes Risiko aus §6 mit Ausgang | alle drei tragen einen Ausgang (bei Closure / weiter offen mit Trigger / weiter offen, Träger); das erste löst erst die Closure auf | teils |
| — | Paarungen (Anker · Folge-Slice · Register) prüft die nächste Welle-Closure | liegt bei der Welle-Closure | nein (offen) |

## Einarbeitung der Review-Befunde

| Befund | Stand | Urteil |
|---|---|---|
| F-1 Wartezeit ohne Beginn, Abbruch ohne Regel | Beginn „von der Anforderung der Sperre“; Abbruch zählt nicht, Wiederholung eigene Transaktion; „Zahl“ ist die der Committeten | eingearbeitet (Rest: N-1) |
| F-2 „0 trägt“ | Entscheidung „keine Mindestzahl“ steht in §1 (Architect) und als Risiko in §6, Ausgang „weiter offen“ mit Trigger; der Träger ist die Zeile `wave-008-release` der Roadmap (Leistungsmessung mit Release-Gate), `slice-049` §1 verweist ebenso | entschieden und benannt (N-2) |
| F-3 Population enger genannt | Spec „jede Transaktion, die ihn erhöht“, Plan-Ziel und DoD gleichlautend | eingearbeitet |
| F-4 Frage zu `SPEC-081` | §3 sagt „nicht anwendbar“, Felder stehen allein in Nr. 1 | eingearbeitet |
| F-5 `make performance-test` nicht gebaut | §6, dritter Punkt: „benannt statt gebaut“, Träger `wave-008-release`; kein Target in `Makefile`, `repo.mk`, `harness/mk/` behauptet; die Zeile in `harness/README.md` §Sensors führt es nicht | eingearbeitet |
| F-6 Kopf hinter dem Diff | „`SPEC-386` Nr. 1 und Nr. 6 (gelesen, nicht geändert)“ | eingearbeitet |
| F-7 Zeilenrest im Spec-Text | Der Absatz bricht nach „… nennt seine Werte. Das“ um; der Rest „haben beide Größen nicht. Der“ ist weg | eingearbeitet |

## Spec gegen Spec

- `SPEC-386` Nr. 6: Der Rechtezähler wird als erste Anweisung gesperrt und bis zum Commit gehalten; Nr. 1 und Nr. 6
  widersprechen dem neuen Wortlaut nicht, der Satz „nicht nur eine rechterelevante Änderung“ trennt die beiden.
- `SPEC-203` Nr. 2 a): Aufträge mit rechterelevantem Rückschreiben serialisieren am Zähler und stehen außerhalb der
  Quote; Nr. 1 verlangt für sie keine zweite Zahl, kein Widerspruch.
- `SPEC-189`: unverändert; Anm. 4 und das Lastprofil verlangen keine Mutation eines rechterelevanten Werts (Folge:
  Zahl 0 möglich, entschieden, benannt).
- Lastenheft: unberührt (`git show --stat`: je Commit allein `spec/specification.md`); die Zielwerte von
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) stehen unverändert.

## Straten und Zeilenlänge

- Hinzugefügte Zeilen von `29d52d01` und `4cf2e2d4`: kein ADR, Slice, Welle oder Hash im Spec-Text; die Zeilen der
  Prosa ≤ 120 Zeichen, über 120 sind allein die beiden Historie-Zeilen (Tabellenzeilen); `linelength` ohne Befund.
- Historie-Zeile von `4cf2e2d4` hat zwei Zellen (Datum, Änderung) wie der Kopf, ohne Kennung eines Slice oder einer ADR.
- Commit-Nachrichten `29d52d01`, `4cf2e2d4`: nennen
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), keine `SPEC-`/`ARC-`-Kennung.

## Plan gegen Code

- §3: allein `spec/specification.md` geändert; die Plan-Datei und der Review-Report sind die zwei weiteren.
  `spec/architecture.md` unberührt durch diese Commits.
- „Ausdrücklich NICHT“: kein Rechtezähler gebaut, kein Release-Gate, keine Skalierungsmessung, keine Mindestzahl, keine
  Änderung der Zielwerte. Keine DoD-Zeile sagt zu, was dort steht.
- „Benannt statt gebaut“: Der Bau von `make performance-test` und der Zähler stehen als Grenze, nicht als Zusage.
- Die Anker `wave-003-persistenz` (Rechtezähler) und `wave-008-release` stehen als Träger im Plan.

## Zweiter Leser von `4cf2e2d4`

Gelesen als Diff und im Stand: Population, Beginn der Wartezeit, Abbruch und Wiederholung stehen im Text, nichts davon
steht im Widerspruch zu `SPEC-386` Nr. 6 oder `SPEC-203` Nr. 2 a); die Einarbeitung von F-1 und F-3 stimmt mit dem
Review überein, und der Commit trägt die Straten-Regel.

## Befunde

**HIGH, MEDIUM, LOW:** keine.

**INFO**

- **N-1 Abbrüche bleiben ohne Zahl.** Eine abgebrochene Transaktion zählt weder in die Perzentile noch in die Zahl; der
  Bericht nennt keine Zahl der Abbrüche am Zähler. Unter Last mit Wiederholungen liegen p95 und p99 der Haltezeit damit
  unter dem, was ein Versuch erlebt; die Fehlerrate je Operationsart (mit Dauer in den Perzentilen der Operation) bleibt
  davon unberührt. Die Entscheidung ist ausdrücklich, keine DoD-Zeile verlangt mehr.
- **N-2 Träger der Beobachtung bleibt eine Welle.** `wave-008-release` trägt die Leistungsmessung als Ganzes; Haltezeit
  und Wartezeit stehen in keinem Slice in `open/` und der Roadmap-Zeile nicht beim Namen; der Rechtezähler steht in der
  Zeile von `wave-003-persistenz` ebenfalls nicht beim Namen. Das deckt der Plan als „benannt statt gebaut“; ob die
  Paarung (Anker · Folge-Slice) damit hält, entscheidet die Welle-Closure.
- **N-3 Zahl 0 als Erfüllung.** Ein Lauf ohne Erhöhung erfüllt die Zusage; der Beleg der Grenze liegt bei Nr. 2 a)
  (getrennter Durchsatz), wo keine Haltezeit genannt wird. Review-Rückfrage F-2 ist mit „keine Mindestzahl“ beantwortet.
- **N-4 Offene Nebenpunkte.** `make gates`, Closure-Notiz mit Lerneintrag, Register und Ausgang des ersten Risikos sind
  vor `done/` zu liefern; die DoD-Kästchen sind nicht gesetzt.

## Grenzen dieser Verifikation

- `make gates` und die drei Durchstich-Targets nicht gefahren (nur `spec/` und `docs/` geändert,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- `make docs-check-host` brauchte im Arbeitsbaum die kopierte Werkzeugablage (`.harness/state`, ignoriert).
- Ob ein künftiger Lauf der Messung die Zusage erfüllt, ist nicht prüfbar: Es gibt kein Target und keinen Zähler.
- Das Lastenheft ist nicht neu bewertet.
