# Verifikation zu slice-330 — 2026-12-11 (Nachverifikation r4)

**Review-Art:** Nachverifikation gegen Definition of Done und Spezifikation. Geprüft werden X-1 und X-2 aus der
Nachverifikation r3 (Datei `2026-12-11-slice-330-verifikation-r3.md` in diesem Verzeichnis) sowie die Matrix in §3.
Die Matrix ist Zelle für Zelle gegen den Wortlaut gelesen.

**Gegenstand:** `slice-330`, Zweig `slice-330`. Vorstand `12d129ef0` (r3), Commits `82bd68876` (Matrix im Plan),
`e255e32d1` (`ModelConditionMatrixTest`), `0ba1418fd` (Ergebnis, Mutationen, Lücke in §6), `4f1ab6179` (Stempel);
verifizierter Stand `4f1ab6179`.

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

- Nachverifikation r3 mit X-1, X-2 und den Auflagen A-13 bis A-15.
- `git diff 12d129ef0 4f1ab6179`:
  - neu ist `ModelConditionMatrixTest` mit fünf Fällen;
  - §3 hat jetzt eine Matrix je Funktion und Stelle sowie die Mutationen V04 bis V04k;
  - §6 führt eine neue Lücke „unbestimmter Wert neben einem Fehler“;
  - die Stempel von `blf-policy` und der Referenzanwendung sind neu.
  - Gegen `be01da063` ändert sich keine Hauptquelle.
- `SPEC-385` Nr. 2 bis 6 und Nr. 8 c), `SPEC-460` Nr. 7 a) und Nr. 10 a) bis e), `SPEC-340` Nr. 7 a) und b),
  `SPEC-208`.
- Gelesen sind außerdem der Leser `ModelPackageReader.kt` mit `predicateArguments` und `attributeType` und in
  `ModelEvaluation.kt` die Funktionen `evaluate`, `read`, `checkSize` und `operation`. Daraus folgt, welche Zellen
  erzeugbar sind.

---

## Ausgang der Befunde aus r3

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| X-1 | MEDIUM | geschlossen | §3 nimmt `exists`, `isNull` und `coalesce` allein beim fehlenden Wert aus. Fall `coalesce zaehlt Fehler und unbestimmte Werte auch hinter dem gewaehlten Argument` mit Kontrolle `d` = 1. V04d selbst gefahren: rot mit diesem Fall |
| X-2 | INFO | in der Sache geschlossen | Der Fall zu P3 ist unverändert (`TypedValue.Integer(1)`). Dieselbe Zelle prüft jetzt aber `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle`, mit `DECIMAL`-Wert und Kontrolle `d` = 1, und V04c ist dort rot. A-14 ist damit ersetzt; P3 trägt nichts Eigenes mehr |

## Eigene Läufe

Strikt nacheinander in einer Wegwerfkopie `git worktree add --detach ../v330 4f1ab6179` mit Kopien von
`.harness/state/bin` und `.harness/state/tools`, danach entfernt. Daneben lief höchstens ein fremder schwerer Lauf.

| Lauf | Stand | Exit | Dauer | Anmerkung |
|---|---|---|---|---|
| `make gates` (`MemoryMax=12G`) | `4f1ab6179` | 0 | 137 s | Stichprobe zweier Einheiten `PASS`, übrige übernommen; kein Diff im Baum, also kein Stempel-Commit; `blf-policy` 923 von 1208 Zeilen = 76,4 %, Untergrenze 75 |

Die Durchstiche laufen nicht erneut. Seit r1 ändern sich allein Testquellen von `blf-policy`, Plan und Stempel (A-15).

**Mutationsproben** liefen in derselben Kopie mit `MemoryMax=6G`, je Probe `:blf-policy:test` mit allen Klassen des
Moduls, offline. Dabei lag der nicht eingecheckte Proben-Fall `VerifierProbeTest` mit P5, P5a, P5b und P6, P6a, P6b.
Ohne Mutation (`BASE`) ist das Modul grün, die Proben eingeschlossen; der Code folgt also an allen sechs dem Wortlaut.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V04c | `ModelEvaluation.kt` · `operation` | jede Funktion außer `exists`, `isNull`, `coalesce` hört nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle`, `ein Fehler hinter einem fehlenden Argument ergibt FAILED` |
| V04d | `ModelEvaluation.kt` · `operation` | `coalesce` hört nach dem ersten vorhandenen Argument auf | rot: `coalesce zaehlt Fehler und unbestimmte Werte auch hinter dem gewaehlten Argument` |
| R4a | `ModelEvaluation.kt` · `operation` | `exists` liest sein Argument mit `read`, ohne `evaluate` (ohne Größen- und Stellenprüfung) | rot: `Wertgroesse bis 1 MiB erlaubt und darueber Grenze`, `Liste von Texten misst die Summe ihrer Bytes` — siehe Y-3 |
| R4b | `ModelEvaluation.kt` · `operation` | Vergleiche und Rechenarten hören nach dem ersten **unbestimmten** Argument auf (nicht beim fehlenden) | **grün** mit allen Fällen des Slice; Probe P5 rot — siehe Y-1 |
| R4c | `ModelEvaluation.kt` · `operation` | Rechenarten liefern bei einem fehlenden Argument „fehlt“, bevor sie auf unbestimmt prüfen | **grün** mit allen Fällen des Slice; Probe P6 rot — siehe Y-2 |

Die Proben:

- **P5:** eine Erlaubnis mit `eq(rank, div(amount, d))`; `rank` ist unbestimmt, `amount` ist 4.
  - Mit `d` = 0 ist der Stand `FAILED`; unter R4b ist er `DENY`.
  - Kontrolle P5a, `d` = 1: `DENY` auf beiden Ständen.
  - Kontrolle P5b, `rank` = 4 und `d` = 1: `ALLOW`. Die Bedingung ist also gültig und wahr erreichbar.
- **P6:** eine Erlaubnis mit `isNull(add(rank, amount))`; `rank` fehlt, `amount` ist unbestimmt.
  - Der Stand ergibt `DENY`. Unter R4c ergibt sie **`ALLOW`**: Der unbestimmte Wert öffnet eine Erlaubnis.
  - Kontrolle P6a, `amount` = 4: `ALLOW`. Ein fehlendes Ergebnis macht `isNull` wahr.
  - Kontrolle P6b, `rank` = 1: `DENY`.

## Matrix gegen den Wortlaut

Gelesen ist jede Zeile. Hier stehen die Stellen der letzten Runden und jede Behauptung „nicht erzeugbar“ oder „nicht
erreichbar“.

| Zelle | Matrix | Wortlaut und Code | Urteil |
|---|---|---|---|
| `coalesce`, fehlt | übersprungen; fehlen alle, fehlt das Ergebnis | `SPEC-460` Nr. 10 c) | trägt; Fall `coalesce zaehlt …` mit „hinter dem gewaehlten“ und „alle“ |
| `coalesce`, unbestimmt, auch hinter dem gewählten | unbekannt (7 a)) | `SPEC-385` Nr. 4 („wenn sie einen unbestimmten Wert nennt … Jeder genannte Wert zählt“), `SPEC-340` Nr. 7 b) | trägt im Ergebnis; der Verweis „7 a)“ zeigt auf den Regelkatalog (Y-4) |
| `coalesce`, Fehler, auch hinter dem gewählten | `FAILED` (10 b)) | `SPEC-460` Nr. 10 b), `SPEC-385` Nr. 2 und 6 | trägt; V04d rot |
| `isNull`, fehlt / unbestimmt / Fehler | wahr / unbekannt / `FAILED` | `SPEC-460` Nr. 10 c), `SPEC-340` Nr. 7 („weder `exists`, `isNull` noch eine Verneinung wertet ihn aus“), Nr. 10 b) | trägt; Fall `Rechnen und isNull …` |
| `exists`, fehlt / unbestimmt | falsch / unbekannt; bei `NEW` mit geschütztem Vorschlag wahr | `SPEC-460` Nr. 10 c), `SPEC-340` Nr. 7, `SPEC-385` Nr. 8 c) | trägt |
| `exists`, Fehler im Argument | „nicht erzeugbar: das Argument ist ein `attr`-Knoten“ | Der Leser verlangt einen `attr`-Knoten (`predicateArguments`). Ein `attr`-Knoten kann aber scheitern: `evaluate` prüft jeden gelesenen Wert gegen `ENGINE_MAX_VALUE_BYTES` (`SPEC-385` Nr. 6) und auf 38 Stellen | **falsch** — der eigene Fall `Wertgroesse bis 1 MiB …` erzeugt genau diesen Fehler an `exists`; R4a rot (Y-3) |
| `containsItem` 0 und 1, `min`/`max` als Liste, `toNumber`, Fehler | „nicht erzeugbar: kein angenommener Ausdruck … scheitert“ | `call.permissions` über 1 MiB, ein `TEXT`-Attribut über 1 MiB, eine Liste über 131072 Elemente: `POLICY_LIMIT_EXCEEDED` im `attr`-Knoten | **falsch** (Y-3); das Verhalten ist durch die Grenzfälle je Knoten gedeckt |
| `not`, fehlt / unbestimmt / Fehler | unbekannt / unbekannt, auch verneint / `FAILED` | `SPEC-460` Nr. 10 a) und e), `SPEC-340` Nr. 7 b) („gleich ob verneint oder nicht“), Nr. 10 b) | trägt; Fall `Logik und Vergleich …` |
| letzte Zeile (`in`, `if`, Text, …) | nicht erreichbar | Der Leser nimmt diese Funktionen nicht an (`predicateArguments` liefert `false`); die Abweichung trägt slice-364 | trägt |
| „unbestimmt neben Fehler“ | als Lücke in §6, nicht in der Matrix | `SPEC-385` Nr. 2 legt die Reihenfolge fest: „Scheitert die Auswertung einer Regel (Nr. 5, Nr. 6), `FAILED`, auch wenn schon eine Erlaubnis gefunden war; trifft ein Verbot zu, `DENY`“. `SPEC-460` Nr. 10 b) lässt die Auswertung am Fehler scheitern | **keine Lücke** (Y-1) |
| „fehlt neben unbestimmt“ | fehlt in der Matrix | `SPEC-340` Nr. 7 („Wer ihn liest, erteilt nichts“), `SPEC-460` Nr. 10 d), `SPEC-385` Nr. 4 | ungeprüft; R4c öffnet eine Erlaubnis (Y-2) |

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | teilweise | X-1 geschlossen; offen Y-1, Y-2 |
| Mutationsproben | nicht erfüllt | V04 bis V04k laut §3 rot, V04c, V04d und R4a selbst bestätigt; R4b und R4c grün ohne Fall (Y-1, Y-2) |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt mit Auflage | Die KDocs nennen die `SPEC-*`-Stellen. Zu den falschen Behauptungen „nicht erzeugbar“ siehe Y-3, zu den Verweisen Y-4 |
| `make gates` | erfüllt | grün auf `4f1ab6179` in der Kopie mit kurzem Pfad |
| Reiner Test-Slice | erfüllt | keine Hauptquelle geändert gegen `be01da063` |
| übrige Punkte | wie in r3 | unverändert |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Y-1 | MEDIUM | §6 führt „unbestimmter Wert neben einem Fehler“ als Lücke. Der Wortlaut trägt die Zelle: `SPEC-460` Nr. 10 b) wertet jedes Argument aus, und ein Fehler darin lässt die Auswertung scheitern. `SPEC-385` Nr. 2 setzt eine gescheiterte Auswertung vor das zutreffende Verbot. `SPEC-340` Nr. 7 b) sagt allein, dass das Verbot zutrifft; der Rang beider Ergebnisse steht in Nr. 2. Die Zelle ist also `FAILED`, und der Code liefert es (P5 auf dem Stand grün). Hört ein Vergleich nach einem unbestimmten Argument auf (R4b), bleiben alle Fälle grün. | `wave-011-testabdeckung` §5 („Lücke“ nur, wo der Wortlaut nicht trägt); DoD-Zeile „Mutationsproben“ | Plan §6 · »Ob `and(eq(rank, 1), eq(div(amount, 0), 1))` mit unbestimmtem `rank` `FAILED` oder unbekannt ist, legt der Wortlaut nicht fest« | ja: Mutation R4b, Probe P5 | Lücke benannt, wo der Wortlaut trägt |
| Y-2 | MEDIUM | Die Matrix prüft jeden Stand eines Arguments allein. Ein fehlendes Argument neben einem unbestimmten fehlt in ihr und hat keinen Fall. Lässt eine Rechenart das Ergebnis bei einem fehlenden Argument fehlen, bevor sie auf unbestimmt prüft (R4c), bleiben alle Fälle grün. Dann trifft eine Erlaubnis mit `isNull(add(rank, amount))` bei fehlendem `rank` und unbestimmtem `amount` zu: `ALLOW` statt `DENY` (P6). Der unbestimmte Wert öffnet eine Erlaubnis, gegen `SPEC-340` Nr. 7 („weder `exists`, `isNull` … wertet ihn aus“, „erteilt nichts“). §3 behauptet: „deckt jede erreichbare Zelle“. | DoD-Zeile „Mutationsproben“; `wave-011-testabdeckung` §5 (Aufzählung je Glied) | Plan §3 · »deckt jede erreichbare Zelle«; `ModelEvaluation.kt` · »if (args.any { it == UndeterminedValue }) return UndeterminedValue« | ja: Mutation R4c, Probe P6 | Glied einer Bedingung ohne roten Fall |
| Y-3 | LOW | Die Matrix nennt den Fehler im Argument von `exists`, `containsItem` (beide Stellen), `min`/`max` als Liste und `toNumber` „nicht erzeugbar“. Jeder `attr`-Knoten kann aber scheitern: `evaluate` prüft jeden gelesenen Wert gegen `ENGINE_MAX_VALUE_BYTES` (`SPEC-385` Nr. 6) und gegen 38 Stellen (Lücke „`DECIMAL` über 38 Stellen“ in §6 desselben Plans). Der eigene Fall `Wertgroesse bis 1 MiB …` erzeugt genau diesen Fehler an `exists`; R4a ist rot. Das Verhalten ist gedeckt, die Begründung der Zellen ist falsch. | AGENTS.md §3.7 (ein Text sagt nur, was die Stelle hat) | Plan §3 · »nicht erzeugbar: das Argument ist ein `attr`-Knoten«, »nicht erzeugbar: kein angenommener Ausdruck vom Typ `TEXT` scheitert« | ja: Mutation R4a | Behauptung gegen den eigenen Fall |
| Y-4 | INFO | Die Zellen zu unbestimmten Werten zitieren „7 a)“. `SPEC-340` Nr. 7 a) regelt den Regelkatalog; für das Berechtigungsmodell gelten Nr. 7 b) und `SPEC-385` Nr. 4. Die Zeile `containsItem` 0 nennt allein `call.permissions`; `principal.systemRoles` ist die zweite Quelle vom Typ `LIST<TEXT>` und fehlt nie. | AGENTS.md §3.7 | Plan §3 Matrix · »unbekannt (7 a))« | ja: Lesen | Verweis auf die falsche Stelle |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063` |
| `not` | fehlend, unbestimmt und Fehler je mit Kontrolle; Erwartungen aus `SPEC-340` Nr. 7 b) und `SPEC-460` Nr. 10 |
| `exists` und `isNull` mit geschütztem Vorschlag | Ausnahme nach `SPEC-385` Nr. 8 c) im Code vor der Prüfung auf unbestimmt; das Argument wird trotzdem ausgewertet |
| Nicht erreichbare Funktionen | Der Leser weist sie ab; Träger slice-364 |
| Stempel | `4f1ab6179` trägt die Stempel des Laufs; der Lauf auf `4f1ab6179` erzeugt keinen Diff |
| Commits | jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung |

## Auflagen an die Closure

A-2, A-6, A-7 und A-11 aus den Vorberichten gelten weiter. A-13 ist erfüllt; A-14 ist durch den neuen Fall ersetzt.
Darüber hinaus:

- **A-16** — Y-2 vor der Closure schließen:
  - Die Matrix bekommt die Zelle „fehlt neben unbestimmt“, ein Fall prüft sie, und R4c ist mit ihm rot.
  - Der Fall nimmt eine Rechenart unter `isNull` und das Argument an beiden Stellen, mit Kontrolle ohne den
    unbestimmten Wert.
- **A-17** — Y-1:
  - Die Zelle „unbestimmt neben Fehler“ kommt in die Matrix, als `FAILED` nach `SPEC-385` Nr. 2 und `SPEC-460`
    Nr. 10 b), mit einem Fall, der unter R4b rot ist. Sie kommt aus §6 heraus.
  - Hält der Implementer an der Lücke fest, begründet §6, warum Nr. 2 die Zelle nicht trägt. Den Streit entscheidet
    dann der Planner.
- **A-18** — Y-3 und Y-4: Die Zellen „nicht erzeugbar“ werden berichtigt. Der Fehler entsteht im `attr`-Knoten
  (`SPEC-385` Nr. 6) und ist durch die Grenzfälle gedeckt. Die Verweise auf `SPEC-340` Nr. 7 werden ebenfalls
  berichtigt.
- **A-19** — Nach A-16 bis A-18 läuft `make gates` in einer Kopie mit kurzem Pfad, bis slice-371 W-3 behebt. Die
  Durchstiche laufen nicht, solange sich allein Testquellen von `blf-policy`, Plan und Stempel ändern.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

Ausgang aus r3: X-1 geschlossen, X-2 in der Sache geschlossen.

**Finding-Klassen dieses Laufs:**

- Lücke benannt, wo der Wortlaut trägt
- Glied einer Bedingung ohne roten Fall
- Behauptung gegen den eigenen Fall
- Verweis auf die falsche Stelle

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja, wegen Y-2.**

- X-1 ist geschlossen, und die Matrix trägt an `coalesce`, `isNull` und `not`.
- Der Code folgt an jeder geprüften Zelle dem Wortlaut.
- Eine Gegenprobe an einer Kombination, die die Matrix nicht führt, lässt einen unbestimmten Wert eine Erlaubnis
  öffnen, ohne dass ein Fall rot wird (Y-2). Das ist dieselbe Klasse wie X-1.
- Die neue Lücke in §6 ist keine (Y-1).

**Übergabe:** Y-1 bis Y-4 an den Implementer, Y-1 im Streitfall an den Planner. Danach genügt eine Nachverifikation
mit R4b, R4c und `make gates`. Dieser Bericht ersetzt kein Review.
