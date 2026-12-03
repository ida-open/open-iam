# Verifikations-Report: slice-126 — 2026-12-03

**Rolle:** Verifier (Modul 11), gleiche Maschine, anderer Kontext. Frage: Bauen wir es richtig, gegen DoD, Plan und
Spec. Kein Review des Diffs, keine Validierung.

**Gegenstand:** Zweig `slice-126` nach Rebase, Stand `c83eeffd`; Lastenheft-Commits `887976a4`, `49caca19`, `804c5901`;
Plan und Roadmap `50d6dc28`, `e1418f02`, `c83eeffd`; Review-Commit `6b0b073b`; Zweitlesen `dc8d62db`.

**Gefahren (selbst, nicht aus dem Bericht übernommen):** `git diff main...slice-126`, `.harness/state/bin/d-check`
im Arbeitsbaum des Zweigs (1204 Dateien, 0 Befunde), `make gates` im selben Arbeitsbaum (Exit 0, Arbeitsbaum danach
sauber), Treffer-Lauf über die hinzugefügten Zeilen von `spec/` auf `SPEC-`, `ARC-`, `ADR`, `slice`, `LF-`, `wave`
(leer), Zeilenlänge der hinzugefügten Zeilen. Nicht gefahren: die drei Durchstich-Targets; der Diff trägt allein
Markdown ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht).

## Zusammenfassung

| Stufe | Zahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 4 |

## DoD-Zeilen gegen den Stand

| DoD-Zeile | Stand |
|---|---|
- N-L-2 Vorbehalt im Wortlaut, widerspricht [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) nicht:
  Wortlaut ja; Nebensatz: siehe M-1
| N-L-3 Option (a) im Wortlaut | bestätigt |
| [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) Zusatz im Wortlaut | bestätigt |
| Kopf und Historie, Decken-Regel | bestätigt |
| `make docs-check` und `make gates` grün | `make gates` Exit 0, `d-check` 0 Befunde: bestätigt |
| Review und Report | beide Reports liegen vor; Nacharbeit: L-1 |
| Closure-Notiz, Register, Risiken §6, Paarungen | offen, Planner (§7 trägt „offen bis zur Closure“) |

Die offenen Zeilen sind kein Befund: Sie folgen der Verifikation. Ausgang je Risiko aus §6: die ersten zwei tragen
„bei Closure“, `LF-126-1` bis `LF-126-3` tragen „weiter offen“ mit Träger, Trigger und Folge.

## Prüfungen

- **Wortlaut:** Die drei Sätze stehen Zeichen für Zeichen wie in §1.
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): „Einen Wert, den das Ziel nicht ohne
  Nachfolger entfernt, ersetzt das System nach [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) erst, wenn
  die übrigen Entzüge ausgeführt sind.“ (nur der
  Satzanfang großgeschrieben). [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h): „Nennt
  ein abgewiesener Aufruf mehr als die festgelegte Zahl, nennt das
  Audit seine Einträge nicht.“ [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g): „, ausgenommen
  die Fehlerkennung nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)“. Keine Erweiterung.
  Der Satz in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) steht wörtlich in
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p); der Satz zu
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) deckt `SPEC-501` Nr. 7 d) und `SPEC-503`.
- **Kopf und Historie:** `0.95.0`, Datum unverändert. Die Historie-Zeile nennt die Ausnahme in
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g), nicht
  den Grundsatz (Zweitlesen L-1 behoben), und kein „von Verweisen“ (L-2 behoben). Verweis-Spalte `—`.
- **Decken-Regel:** Das Lastenheft nennt nur `LH-*`; der Treffer-Lauf ist leer.
- **Nachzug in `spec/`:** nicht nötig. `SPEC-137` Nr. 11 g), `SPEC-239` Nr. 2 b), `SPEC-501` Nr. 7 d) und `SPEC-503`
  tragen die drei Sätze schon; `SPEC-501` Nr. 7 d) bleibt nach §1 unverändert.
- **Zweitlesen L-3, F-8 (Stand 0.93.0):** §1 sagt jetzt „0.94.0 vor der Änderung“; behoben.
- **Nummern:** `LF-126-1` bis `LF-126-3` stehen je einmal in §6 und einmal im Drift-Log der Roadmap (Zeilen 173 bis
  175); sonst nirgends in `docs/` und `spec/` außer den Reports. Zuordnung: F-1 und M-1 zu `LF-126-1`, F-2 und M-3
  zu `LF-126-2`, F-3, M-4 und M-2 zu `LF-126-3`. Keine Kollision mit `LF-128-*`.
- **Freigabequelle:** §4 nennt die Entscheidung des Operators vom 2026-12-03 per NATS, „Freigabe von 126-129, 131“,
  mit gewählter Option (a) und dem Bump 0.94.0 auf 0.95.0; Liefer-Punkt 3 steht als von dieser Freigabe gedeckt.

## Findings

### MEDIUM-1 — DoD „widerspricht [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) nicht“ sagt mehr zu, als
§6 trägt

- **Befund:** Die Zeile ist abgehakt. Für den Satz allein stimmt sie: Er ist wörtlich
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p). §6 `LF-126-1` hält aber den Absatz, in dem er
  steht, für ungeklärt: „kein neuer Wert wird geschrieben“, „wirkt jeder Entzug“, und nach
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) bleibt der Wert
  bestehen, wenn ein anderer Entzug scheitert. Der Leser der DoD erfährt davon nichts (Zweitlesen I-1).
- **Quelle:** Modul 11 (Behauptung ohne Bestätigung); Plan §2 und §6
- **Ort:** Plan §2 erste Zeile · Closure-Notiz §7
- **Klasse:** DoD-Verletzung (Zusage über dem Beleg), Befund an der DoD, nicht am Lastenheft-Text
- **Folge:** Planner nennt in der Closure-Notiz, dass die Zeile für den Satz gilt und der Absatz bei `LF-126-1`
  offen ist, oder löst die Zeile auf „Satz wörtlich [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p)“.

### MEDIUM-2 — Der Ausgang der Review-Findings F-1 bis F-3 ist eine Frage, kein Slice in `open/`

- **Befund:** Der Review verlangt für F-1 einen Slice in `open/` statt allein der Drift-Log-Zeile, für F-2 und F-3
  Lesart-Frage oder Slice. Geliefert sind drei Lesart-Fragen mit „Folge: Lastenheft-Slice ab `slice-148`“; einen
  solchen Slice gibt es nicht, `slice-148` ist eine Nummer ab der gezählt wird. Das Muster entspricht `LF-128-1` und
  `LF-128-2`. Nach Modul 4 (Ausgänge einer Bedrohung) ist „offen“ ein Slice in `open/`; für F-1 ist der Verdikt des
  Reviews damit nicht erfüllt, nur seine zweite Hälfte. Auf `LF-126-1` bis `-3` folgt nichts, wenn der Operator
  nicht antwortet.
- **Quelle:** `docs/reviews/2026-12-03-slice-126.md` §Verdikt; Plan §6; Roadmap Drift-Log
- **Klasse:** Ausgang ohne Träger (Paarung Anker, Folge-Slice, Register)
- **Folge:** Planner entscheidet zur Closure: Slice in `open/` oder die Lesart-Frage als Ausgang bestätigt. Das ist
  die Paarung „offen, Planner“ und gehört in die Closure-Notiz.

### LOW-1 — Die Reports nennen Hashes von vor dem Rebase

- **Befund:** Der Review nennt `f5a4db32`, `3a913760`, `d486baca`, `fbc0068b`, das Zweitlesen `f5a4db32`, `3a913760`
  und `fbc0068b`. Auf dem Zweig liegen sie als `887976a4`, `49caca19`, `50d6dc28`, `e1418f02`; die alten Objekte
  existieren nur noch lokal. Das Zweitlesen trägt zudem zwei Köpfe und eine zweite Zählung im selben Satz.
- **Quelle:** `AGENTS.md` §6 (Beleg mit Commit nennt einen Commit auf dem Hauptzweig)
- **Folge:** Closure-Notiz nennt die Zuordnung alt zu neu; die Reports sind Protokolle und bleiben stehen.

### LOW-2 — Die Freigabe steht nur als Satz im Plan

- **Befund:** §4 belegt die Entscheidung des Operators durch den Satz des Implementers, ohne Kennung der Nachricht.
  Ich habe die NATS-Nachricht nicht gesehen und kann sie nicht bestätigen. Für Punkt 3 gilt die Sammelfreigabe
  „126–129, 131“, nicht eine Entscheidung zum Zusatz selbst, obwohl §1 sagt „Der Operator entscheidet“. Review F-4 und
  Zweitlesen L-4 bleiben damit zur Hälfte offen: Zeitpunkt steht jetzt da, die Nachricht nicht.
- **Folge:** Die Operator-Bestätigung gehört in die Closure-Notiz oder als Nachricht-Kennung in §4.

### LOW-3 — Der Absatz in [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) bricht nach
dem neuen Satz kurz um

- **Befund:** Zeile nach dem Satz ist kürzer, nicht neu umbrochen (Zweitlesen I-2); `d-check` meldet nichts.
- **Folge:** keine.

### INFO-1 — `make gates`

Exit 0 im Arbeitsbaum des Zweigs, `solid-check` 0 Befunde, `solid-fixtures` 19 Beispiele wie erwartet,
`stempel-check` gültig; `git status` danach sauber.

### INFO-2 — Die Findings F-2 und F-3 des Reviews bleiben inhaltlich offen

Kriterien zu den neuen Sätzen und zur Ausnahme in [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)
g) fehlen; §1 schließt sie aus. Sie liegen bei
`LF-126-2` und `LF-126-3`. Das ist eine Spec-Lücke für den Planner, kein Fehler dieses Slice.

### INFO-3 — Option (a) streicht eine Zusage

Der Audit-Satz bleibt für Aufrufe bis zur Zahl; der Operator hat die Entscheidung freigegeben, die Spezifikation trägt
sie. Der zweite Risiko-Eintrag in §6 braucht bei Closure den Ausgang „eingetreten“ oder „entfallen“.

### INFO-4 — Lastenheft-Kennungen ohne Link im Fließtext

Wie im Bestand; der Plan verlinkt jede.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlaut der drei Sätze | geprüft, ohne Befund |
| Kopf, Historie, Datum | geprüft, ohne Befund |
| Decken-Regel in `spec/lastenheft.md` | geprüft, ohne Befund |
| `spec/specification.md` Nachzug | nicht nötig |
| `docs/plan/adr/` | nicht berührt |
| Eindeutigkeit `LF-126-*` | geprüft, ohne Befund |

## Verdikt

Nicht blockierend. DoD bis auf die Closure-Zeilen bestätigt; Übergabe an den Planner mit MEDIUM-1 und MEDIUM-2 vor
der Closure-Notiz.
