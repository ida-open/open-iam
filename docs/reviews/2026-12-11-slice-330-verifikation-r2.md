# Verifikation zu slice-330 — 2026-12-11 (Nachverifikation r2)

**Review-Art:** Nachverifikation gegen Definition of Done, Entscheidungen und Spezifikation. Geprüft werden der Ausgang
von V-1 bis V-6 aus der Verifikation vom 2026-12-11 (Datei `2026-12-11-slice-330-verifikation.md` in diesem
Verzeichnis) und die Begründung in §3 zum Kurzschluss.

**Gegenstand:** `slice-330`, Zweig `slice-330`. Vorstand `7d8ceb136` (letzte Verifikation), Commits `b915012d7` (Plan),
`3e5907ae3` (Fälle), `48529e346` (Plan), `756efbc8c` (Stempel), Merge von `main` `c53fae10a`, Stempel des Merges
`224c94b7a` (Verifier); verifizierter Stand `224c94b7a`.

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

- Vorbericht mit V-1 bis V-6 und den Auflagen A-1 bis A-8.
- `git diff 7d8ceb136 224c94b7a`, eingeschränkt auf den Slice: `ModelDecisionTest` (Klassen-KDoc, neuer Fall zum
  Kurzschluss), `TenantModelPolicyTest` (`decideBatch` mit nicht zu treffender Entscheidung), Plan §1, §2, §3, §6.
  Der Merge bringt aus `main` Test- und Durchstich-Quellen der Referenzanwendung (slice-322), eine Zeile in
  `harness/sensors/durchstich.md` und die Planung von slice-323. Keine Hauptquelle ändert sich.
- `SPEC-385` Nr. 2, 4 und 6, `SPEC-460` Nr. 10 b), `SPEC-382` Nr. 1 a) und b), `SPEC-388` Nr. 1 c);
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b);
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Sensor-Belege des Implementers: Tabelle „Mutationen nach der Verifikation“ in §3 (V04, V04b auf `3e5907ae3`),
  Stempel in `756efbc8c`. Die Sensoren unten hat der Verifier selbst gefahren.

---

## Ausgang der Befunde des Vorberichts

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| V-1 | MEDIUM | geschlossen | `ModelDecisionTest.kt` · `` `ohne Kurzschluss zaehlt ein fehlender Wert hinter dem entscheidenden Glied` ``: `and(falsch, fehlend)` unter einem Verbot ist `DENY`, mit vorhandenem Wert `ALLOW`; `or(wahr, fehlend)` unter einer Erlaubnis `DENY`. V04 und V04b selbst gefahren: rot. Das KDoc des Falls und §3 begründen die Auswahl falsch, siehe W-1 |
| V-2 | MEDIUM | geschlossen | §1 und DoD Punkt 1 engen [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) auf b) ein, mit Begründung, im Plan-Commit `b915012d7` vor den Fällen. Der Fall zu `decideBatch` nennt b) und belegt beide Hälften: Eine Division durch null steht als `FAILED` mit `POLICY_UNAVAILABLE` an ihrem Platz, die übrigen gleichen `decide` |
| V-3 | LOW | geschlossen | Das Klassen-KDoc nennt `principal.issuer` als geprüft und die übrigen Quellen als vom Parser abgewiesen |
| V-4 | INFO | übernommen | §6 führt beide Ränder des Aufwands als Lücke mit V05 und V06 |
| V-5 | INFO | übernommen | §3 nennt Wave 005 (slice-294) als Träger auch für `check` und `checkCandidate` im Geltungsraum der Installation |
| V-6 | INFO | übernommen | §6 vermerkt zu A1 beide Lesarten und dass der Träger zuerst die Lesart festlegt |

## Eigene Läufe

Strikt nacheinander. Gates unter `systemd-run --user --scope -p MemoryMax=12G`, Mutationen unter `MemoryMax=6G`.

| Lauf | Stand | Ort | Exit | Dauer | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `c53fae10a` | Arbeitsbaum des Zweigs | 2 | 35 s | `make test` lief die Einheiten der Referenzanwendung nach dem Merge: `PASS`, Stempel geschrieben. Danach scheitert `solid-check` beim Start von Detekt, siehe W-3 |
| `make gates` | `c53fae10a` | Arbeitsbaum des Zweigs | 2 | 29 s | wie oben, reproduzierbar |
| Stempel-Commit | `224c94b7a` | Arbeitsbaum des Zweigs | — | — | die drei Stempel der Referenzanwendung aus dem Lauf nach `PASS` (Kennungen `slice-330` und der ADR der Stempel) |
| `make gates` | `224c94b7a` | Wegwerfkopie `../v330` | 0 | 113 s | `solid-check` 0 Befunde; Stichprobe zweier Einheiten `PASS`, übrige übernommen; kein Diff im Baum; `gates-passed.head` = `224c94b7a` in der Kopie |

**Ist von `blf-policy`** auf `224c94b7a`: 923 von 1208 Zeilen = 76,41 %, Untergrenze 75, kein Hinweis. Die neuen
Fälle führen keine neue Zeile aus. `untergrenzen.txt` und `SPEC-539` sind seit dem Vorbericht unverändert.

**Durchstiche** sind nicht erneut gefahren. Begründung: Seit `7d8ceb136`, auf dem alle drei mit Exit 0 liefen
(Vorbericht), ändert der Slice allein Testquellen von `blf-policy`, Plan und Stempel. Der Merge bringt die
Durchstich-Fälle von slice-322. Laut Koordinator sind sie auf `main` mit allen drei Durchstichen verifiziert; den Lauf
auf `main` hat dieser Bericht nicht selbst gesehen. Die Prüfung der geänderten Pfade bestätigt, dass keine
Hauptquelle dazukommt.

**Mutationsproben** (Wegwerfkopie `git worktree add --detach ../v330 224c94b7a` mit Kopien von `.harness/state/bin`
und `.harness/state/tools`, je Probe `:blf-policy:test` mit allen Klassen des Moduls, offline, nacheinander, danach
entfernt). Drei nicht eingecheckte Proben-Fälle P1 bis P3 lagen dabei, auf dem unveränderten Stand grün.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V04 | `ModelEvaluation.kt` · `operation` | `and` hört nach dem ersten `false` auf | rot: `ohne Kurzschluss zaehlt ein fehlender Wert hinter dem entscheidenden Glied`; Proben-Fall P1 rot |
| V04b | `ModelEvaluation.kt` · `operation` | `or` hört nach dem ersten `true` auf | rot: derselbe Fall, `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt`; Proben-Fall P2 rot |
| V04c | `ModelEvaluation.kt` · `operation` | jede Funktion außer `exists`, `isNull`, `coalesce` hört nach dem ersten fehlenden oder unbestimmten Argument auf | **grün** mit allen Fällen des Slice; Proben-Fall P3 rot, siehe W-2 |

Proben-Fälle:

- **P1:** Erlaubnis mit `not(and(eq(name, "zu"), eq(rank, 1)))`, `rank` fehlt. Ohne Kurzschluss unbekannt, also
  `DENY` (`SPEC-385` Nr. 4); unter V04 `not(false)`, also `ALLOW`.
- **P2:** `read_all` und ein Verbot mit `not(or(eq(name, "offen"), eq(rank, 1)))`, `rank` fehlt. Ohne Kurzschluss
  trifft das Verbot zu, `DENY`; unter V04b `ALLOW`.
- **P3:** Erlaubnis mit `eq(rank, div(amount, 0))`, `rank` fehlt, `amount` ist 1. Nach `SPEC-460` Nr. 10 b) wird jedes
  Argument ausgewertet, „ein Fehler in ihm zählt“. Die Division durch null ist ein Auswertungsfehler, also `FAILED`
  mit `POLICY_UNAVAILABLE` (`SPEC-385` Nr. 2 und 6). Unter V04c `DENY`.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | teilweise | V-1 geschlossen; die Berechtigungsabfragen auf b) eingeengt und belegt. Offen: W-2 (Fehler hinter fehlendem Argument) |
| Mandant | erfüllt | unverändert seit dem Vorbericht |
| Untergrenze | erfüllt | 76,41 % ergibt 75, unverändert |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt mit Auflage | die neuen Fälle nennen `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 b), die Kennung der Berechtigungsabfragen mit b), `SPEC-382` Nr. 1 a), b), `SPEC-385` Nr. 6; ein KDoc begründet falsch (W-1) |
| Mutationsproben | nicht erfüllt | V04 und V04b rot; V04c grün ohne Fall und ohne Nennung (W-2) |
| Reiner Test-Slice | Diff erfüllt, Beleg in §7 offen | kein Hauptcode; der Merge bringt Test- und Durchstich-Quellen aus `main`, die §7 vom Diff des Slice trennt (A-6 des Vorberichts) |
| `make gates`, Durchstiche | erfüllt mit Vorbehalt | grün in der Wegwerfkopie; im Arbeitsbaum des Zweigs rot aus einem Grund außerhalb des Slice (W-3); Durchstiche siehe oben |
| Review, Doku, Closure-Pflichten | offen | Auflagen unten |

**DoD gegen „Ausdrücklich NICHT“.** Die eingeengte DoD-Zeile sagt nichts mehr zu, was der Gegenstand nicht trägt.
Ohne Befund.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| W-1 | LOW | §3 und das KDoc des neuen Falls sagen, ein Kurzschluss ändere eine Entscheidung „allein bei `and` unter einem Verbot und bei `or` unter einer Erlaubnis“ bzw. „bei `and` unter einer Erlaubnis und `or` unter einem Verbot ändert ein Kurzschluss kein Ergebnis“. Unter `not` kehrt sich das um: P1 (`and` unter einer Erlaubnis) wird unter V04 rot, P2 (`or` unter einem Verbot) unter V04b. Die beiden Mutationen fängt der Fall trotzdem; falsch ist die Begründung, nicht die Auswahl. | AGENTS.md §3.7 („Ein Kommentar sagt nur, was die Stelle darunter hat“) | `ModelDecisionTest.kt` · »Bei `and` unter einer Erlaubnis und `or` unter einem Verbot ändert ein Kurzschluss kein Ergebnis«; Plan §3 · »allein bei `and` unter einem Verbot« | ja: P1, P2 unter V04, V04b | Kommentar sagt mehr als der Code |
| W-2 | MEDIUM | §3 prüft die übrigen Operatoren auf Kurzschluss und schließt: „`not`, die Vergleiche, `containsItem` und die Rechenarten brauchen jedes Argument.“ Für den Wert stimmt das, für die Entscheidung nicht. `SPEC-460` Nr. 10 b) sagt zu, dass jedes Argument ausgewertet wird und ein Fehler darin zählt. Hört eine Funktion nach einem fehlenden Argument auf (V04c), bleiben alle Fälle grün. `eq(rank, div(amount, 0))` mit fehlendem `rank` ergibt dann `DENY` statt `FAILED` mit `POLICY_UNAVAILABLE` (P3). Eine Erlaubnis öffnet das nicht; verloren geht die Fehlerkennung nach `SPEC-385` Nr. 2 („Scheitert die Auswertung einer Regel, `FAILED`“). | DoD-Zeile „Mutationsproben“; `wave-011-testabdeckung` §5 (Aufzählung je Glied) | `ModelEvaluation.kt` · »val args = expr.args.map(::evaluate)«; Plan §3 · »die Vergleiche, `containsItem` und die Rechenarten brauchen jedes Argument« | ja: Mutation V04c, `:blf-policy:test` | Glied einer Bedingung ohne roten Fall |
| W-3 | MEDIUM | `make gates` scheitert im Arbeitsbaum `open-iam-slice-330` bei `solid-check`, bevor Detekt prüft. `tools/repo/solid/pruefer/detekt/build.gradle.kts` übergibt alle Kotlin-Pfade mit absoluter Basis als ein einziges Argument `--input`. Auf `c53fae10a` sind das 898 Pfade mit 131 107 Bytes; Linux begrenzt ein Argument auf 131 072 (`MAX_ARG_STRLEN`), und der Start der JVM scheitert. Im Hauptklon `open-iam` sind es 122 127 Bytes, im Pfad `v330` 118 535; dort ist das Gate grün. Nicht vom Slice verursacht: Der Merge hob die Zahl der Dateien. Jeder Arbeitsbaum mit gleich langem Pfad (`open-iam-slice-<NNN>`) ist ab diesem Stand rot. Im Hauptklon reicht der Rest für rund 60 weitere Kotlin-Dateien. | `make solid-check` ([ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md)); AGENTS.md §6 (Arbeitsbaum neben dem Repo) | `tools/repo/solid/pruefer/detekt/build.gradle.kts` · »"--input", File(liste.get()).readLines().joinToString(":") { "$basis/$it" }« | ja: Länge des Arguments aus `git ls-files` und dem Pfad des Klons | Gate hängt am Pfad des Klons |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063` |
| Merge | keine Hauptquelle; Test- und Durchstich-Quellen der Referenzanwendung, `harness/sensors/durchstich.md`, Planung von slice-323 |
| Neue Fälle | Erwartungen aus `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 b), `SPEC-382` Nr. 1 b), `SPEC-385` Nr. 6; keiner hält ein Ist gegen den Wortlaut fest |
| Plan-Änderung V-2 | vor den Fällen committet (`b915012d7` vor `3e5907ae3`) |
| Stempel | die drei Stempel der Referenzanwendung aus `make test` nach `PASS` in `224c94b7a`; der Lauf in der Kopie erzeugt keinen Diff |
| Commits | jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung |

## Auflagen an die Closure

A-2, A-6 und A-7 des Vorberichts gelten weiter. A-1, A-3, A-4 und A-5 sind erfüllt. Darüber hinaus:

- **A-9** — W-2 vor der Closure schließen: ein Fall, in dem ein Fehler hinter einem fehlenden Argument zählt
  (`SPEC-460` Nr. 10 b)), rot unter V04c. §3 nimmt V04c in die Tabelle auf und korrigiert den Satz über die übrigen
  Operatoren.
- **A-10** — W-1: KDoc des Falls und §3 begründen die Auswahl ohne die falsche Allaussage oder nennen `not` als
  Umkehrung.
- **A-11** — W-3 bekommt vor der Closure einen Träger in `open/` oder im Beobachtungs-Register. Der Koordinator
  erfährt es, weil jeder parallele Arbeitsbaum gleicher Pfadlänge betroffen ist. Bis dahin fährt der Gate-Lauf der
  Closure im Hauptklon oder in einer Kopie mit kürzerem Pfad und nennt den Ort.
- **A-12** — Nach A-9 und A-10 läuft `make gates` auf dem neuen Stand; die Durchstiche nicht, solange sich allein
  Testquellen von `blf-policy`, Plan und Stempel ändern.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

Ausgang des Vorberichts: V-1 bis V-3 geschlossen, V-4 bis V-6 übernommen.

**Finding-Klassen dieses Laufs:** Kommentar sagt mehr als der Code · Glied einer Bedingung ohne roten Fall · Gate
hängt am Pfad des Klons

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja, wegen W-2.** V-1 bis V-6 sind geschlossen oder übernommen. Die Stichprobe
an einem weiteren Operator widerlegt die Begründung in §3: Eine Funktion, die nach einem fehlenden Argument aufhört,
verliert ohne roten Fall die Fehlerkennung nach `SPEC-460` Nr. 10 b). W-3 blockiert den Slice nicht, er verursacht es
nicht; es braucht aber einen Träger, weil das Gate in jedem gleich langen Arbeitsbaum rot ist.

**Übergabe:** W-1 und W-2 an den Implementer; W-3 an den Koordinator bzw. Planner für einen Träger. Nach A-9 und
A-10 genügt eine Nachverifikation dieser Punkte mit V04c und `make gates`. Dieser Bericht ersetzt kein Review.
