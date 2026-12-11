# Verifikation zu slice-330 — 2026-12-11 (Nachverifikation r3)

**Review-Art:** Nachverifikation gegen Definition of Done und Spezifikation. Geprüft werden W-1 und W-2 aus der
Nachverifikation r2 (Datei `2026-12-11-slice-330-verifikation-r2.md` in diesem Verzeichnis) und die neue Regel in §3.

**Gegenstand:** `slice-330`, Zweig `slice-330`. Vorstand `224c94b7a` (r2), Commits `56dca9383` (Fälle), `65f4effc8`
(Plan), `12d129ef0` (Stempel); verifizierter Stand `12d129ef0`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

- Nachverifikation r2 mit W-1 bis W-3 und den Auflagen A-9 bis A-12.
- `git diff 224c94b7a 12d129ef0`: in `ModelDecisionTest` der erweiterte Fall zum Kurzschluss (P1, P2) und der neue
  Fall `ein Fehler hinter einem fehlenden Argument ergibt FAILED` (P3); §3 mit der neuen Regel und V04c; Stempel von
  `blf-policy` und der Referenzanwendung. Keine Hauptquelle ändert sich.
- `SPEC-385` Nr. 2, 4 und 6, `SPEC-460` Nr. 10 a) bis c).
- W-3 trägt slice-371 (Angabe des Koordinators); bis dahin läuft `make gates` in einer Kopie mit kurzem Pfad.

---

## Ausgang der Befunde aus r2

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| W-1 | LOW | geschlossen | KDoc und §3 nennen `not` über `and` und `or`; der Fall prüft `not(or(wahr, fehlend))` unter einem Verbot und `not(and(falsch, fehlend))` unter einer Erlaubnis, je mit Gegenprobe bei vorhandenem Wert |
| W-2 | MEDIUM | geschlossen | Fall `ein Fehler hinter einem fehlenden Argument ergibt FAILED`; V04c selbst gefahren: rot mit diesem Fall. Die neue Regel in §3 greift an einer anderen Stelle zu kurz, siehe X-1 |
| W-3 | MEDIUM | Träger slice-371 | außerhalb des Slice; der Gate-Lauf unten fährt deshalb in einer Kopie mit kurzem Pfad |

## Eigene Läufe

Strikt nacheinander in einer Wegwerfkopie `git worktree add --detach ../v330 12d129ef0` mit Kopien von
`.harness/state/bin` und `.harness/state/tools`, danach entfernt.

| Lauf | Stand | Exit | Dauer | Anmerkung |
|---|---|---|---|---|
| `make gates` (`MemoryMax=12G`) | `12d129ef0` | 0 | 140 s | `solid-check` 0 Befunde; Stichprobe zweier Einheiten `PASS`, übrige übernommen; kein Diff im Baum, also kein Stempel-Commit; `blf-policy` 923 von 1208 Zeilen = 76,41 %, Untergrenze 75 |

Durchstiche nicht erneut: Seit r2 ändern sich allein Testquellen von `blf-policy`, Plan und Stempel (A-12 aus r2).

**Mutationsproben** (dieselbe Kopie, `MemoryMax=6G`, je Probe `:blf-policy:test` mit allen Klassen des Moduls,
offline). Nicht eingecheckte Proben-Fälle P4 und P4a lagen dabei; beide auf dem unveränderten Stand grün.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V04c | `ModelEvaluation.kt` · `operation` | jede Funktion außer `exists`, `isNull`, `coalesce` hört nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `ein Fehler hinter einem fehlenden Argument ergibt FAILED` |
| V04d | `ModelEvaluation.kt` · `operation` | `coalesce` hört nach dem ersten vorhandenen Argument auf | **grün** mit allen Fällen des Slice; Proben-Fall P4 rot, siehe X-1 |

Stichprobe an einer weiteren Schachtelung: Erlaubnis mit `eq(coalesce(amount, div(amount, d)), 1.0)`, `amount` ist 1.

- **P4a**, Gegenprobe mit `d` = 1: `ALLOW`. Das Modell ist gültig, die Typen passen.
- **P4** mit `d` = 0: Nach `SPEC-460` Nr. 10 b) wird jedes Argument ausgewertet, und „ein Fehler in ihm zählt“; die
  Division durch null ist ein Auswertungsfehler. Ergebnis `FAILED` mit `POLICY_UNAVAILABLE` (`SPEC-385` Nr. 2 und 6).
  Auf dem Stand grün. Unter V04d wählt `coalesce` das erste Argument, ohne das zweite auszuwerten, und die Erlaubnis
  trifft zu: `ALLOW`.

Ein erster Versuch mit `coalesce(rank, div(amount, 0))` mischte `INTEGER` und `DECIMAL`. Er ergab auf beiden Ständen
`FAILED` und belegte nichts; erst die Gegenprobe P4a trennt den Typfehler vom Auswertungsfehler.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | teilweise | W-1, W-2 geschlossen; offen X-1 |
| Mutationsproben | nicht erfüllt | V04, V04b (r2) und V04c rot; V04d grün ohne Fall (X-1) |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt mit Auflage | die neuen Fälle nennen `SPEC-385` Nr. 2, 4 und 6, `SPEC-460` Nr. 10 b); zu P3 siehe X-2 |
| `make gates` | erfüllt | grün auf `12d129ef0` in der Kopie mit kurzem Pfad (W-3, slice-371) |
| übrige Punkte | wie in r2 | unverändert |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| X-1 | MEDIUM | Die neue Regel in §3 nimmt `exists`, `isNull` und `coalesce` auch für Fehler aus: „jeder fehlende Wert und jeder Fehler hinter dem Glied … bei jeder Funktion außer `exists`, `isNull` und `coalesce`“. `SPEC-460` Nr. 10 b) kennt für die Auswertung jedes Arguments keine Ausnahme. Nr. 10 a) und c) nehmen diese drei allein beim fehlenden Wert aus, nicht beim Fehler. Hört `coalesce` nach dem gewählten Argument auf (V04d), bleiben alle Fälle grün. Eine Erlaubnis mit `eq(coalesce(amount, div(amount, 0)), 1.0)` trifft dann zu: `ALLOW` statt `FAILED` (P4). Der Fehler öffnet eine Erlaubnis. | DoD-Zeile „Mutationsproben“; `wave-011-testabdeckung` §5 (Aufzählung je Glied) | Plan §3 · »bei jeder Funktion außer `exists`, `isNull` und `coalesce` und in jeder Schachtelung«; `ModelEvaluation.kt` · »val args = expr.args.map(::evaluate)« | ja: Mutation V04d, `:blf-policy:test` | Glied einer Bedingung ohne roten Fall |
| X-2 | INFO | Der Fall zu P3 legt `amount` als `TypedValue.Integer(1)` in die Sicht, obwohl `amount` als `DECIMAL` deklariert ist. Der Fall trennt V04c trotzdem. Woran die Auswertung scheitert, an der Division oder am Typ des Werts, zeigt er ohne Gegenprobe mit Teiler 1 nicht. | AGENTS.md §3.7 (KDoc nennt, was der Fall belegt) | `ModelDecisionTest.kt` · »document("amount" to TypedValue.Integer(1))« | ja: Gegenprobe mit Teiler 1 | Fall belegt seine Ursache nicht |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063` |
| Fall zum Kurzschluss | vier Paare aus fehlendem und vorhandenem Wert, auch unter `not`; Erwartungen aus `SPEC-385` Nr. 4 |
| Stempel | `12d129ef0` trägt die Stempel des Laufs auf `65f4effc8`; der Lauf auf `12d129ef0` erzeugt keinen Diff |
| Commits | jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung |

## Auflagen an die Closure

A-2, A-6, A-7 und A-11 aus den Vorberichten gelten weiter; A-9 und A-10 sind erfüllt. Darüber hinaus:

- **A-13** — X-1 vor der Closure schließen: ein Fall, in dem ein Fehler hinter dem gewählten Argument von `coalesce`
  zählt (`SPEC-460` Nr. 10 b)), mit Gegenprobe, rot unter V04d. §3 nimmt V04d auf und beschränkt die Ausnahme von
  `exists`, `isNull` und `coalesce` auf den fehlenden Wert.
- **A-14** — X-2: Der Fall zu P3 legt `amount` als `DECIMAL` in die Sicht und prüft mit Teiler 1 gegen, oder das KDoc
  nennt, dass jeder Auswertungsfehler genügt.
- **A-15** — Nach A-13 und A-14 läuft `make gates` in einer Kopie mit kurzem Pfad, bis slice-371 W-3 behebt; die
  Durchstiche nicht, solange sich allein Testquellen von `blf-policy`, Plan und Stempel ändern.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

Ausgang aus r2: W-1 und W-2 geschlossen, W-3 bei slice-371.

**Finding-Klassen dieses Laufs:** Glied einer Bedingung ohne roten Fall · Fall belegt seine Ursache nicht

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja, wegen X-1.** W-1 und W-2 sind geschlossen, V04c ist rot. Die Stichprobe an
einer weiteren Schachtelung widerlegt die neue Regel in §3 für `coalesce`. Ein Fehler hinter dem gewählten Argument
hat keinen Fall, und sein Wegfall macht aus `FAILED` eine Erlaubnis.

**Übergabe:** X-1 und X-2 an den Implementer. Danach genügt eine Nachverifikation mit V04d und `make gates`. Dieser
Bericht ersetzt kein Review.
