# Verifikation zu slice-330 — 2026-12-11 (Nachverifikation r5)

**Review-Art:** Nachverifikation gegen Definition of Done und Spezifikation. Geprüft werden die Auflagen A-16 bis A-18
aus der Nachverifikation r4 (Datei `2026-12-11-slice-330-verifikation-r4.md` in diesem Verzeichnis), die Rangfolge der
Stände in §3 gegen den Wortlaut und die Schachtelung von Logik und Vergleich.

**Gegenstand:** `slice-330`, Zweig `slice-330`. Vorstand `4f1ab6179` (r4), Commits `9c47cfea0` (Rangfolge und
Paarmatrix im Plan), `799523073` (Fälle), `097525fad` (Ergebnis und Mutationen), `9f9d51087` (Stempel); verifizierter
Stand `9f9d51087`.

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

- Nachverifikation r4 mit Y-1 bis Y-4 und den Auflagen A-16 bis A-19.
- `git diff 4f1ab6179 9f9d51087`:
  - In §3 stehen jetzt die Rangfolge Fehler › unbestimmt › fehlt › vorhanden und die Paarmatrix.
  - Die berichtigten Zellen „nicht erzeugbar“ und die Verweise auf `SPEC-340` Nr. 7 b) sind eingetragen.
  - Die Lücke „unbestimmt neben Fehler“ ist aus §6 gestrichen.
  - `ModelConditionMatrixTest` hat fünf Paarmatrix-Fälle mit zusammen 608 Paaren.
  - Die Stempel sind neu.
  - Gegen `be01da063` ändert sich keine Hauptquelle.
- `SPEC-460` Nr. 10 a) bis e), `SPEC-385` Nr. 2, 4 und 8 c), `SPEC-340` Nr. 7 und 7 b).
- `git diff --stat 7d8ceb136 9f9d51087`: Neben Testquellen, Plan und Stempel kamen über den Abgleich mit `main` Fälle
  und Fixtures der Referenzanwendung aus slice-322 hinzu, siehe Z-2.

---

## Ausgang der Befunde aus r4

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| Y-1 | MEDIUM | geschlossen | Die Zelle steht als Regel 1 der Rangfolge (`FAILED`), die Lücke ist aus §6 gestrichen. R4b selbst gefahren: rot mit `Paarmatrix der Vergleiche`, `… der Rechenarten`, `… von min und max` |
| Y-2 | MEDIUM | geschlossen | Paarmatrix „fehlt neben unbestimmt“ in beiden Folgen. R4c selbst gefahren: rot mit `Paarmatrix der Rechenarten`, `Paarmatrix von min und max` |
| Y-3 | LOW | geschlossen | Die Zellen nennen den Fehler aus dem `attr`-Knoten (Größenlimit, 38 Stellen) und die Grenzfälle, die ihn decken; KDoc und Fallname sind nachgezogen |
| Y-4 | INFO | geschlossen | Die Verweise nennen `SPEC-340` Nr. 7 b); `containsItem` 0 nennt `principal.systemRoles` |

A-16, A-17 und A-18 sind damit erfüllt.

## Rangfolge gegen den Wortlaut

| Regel | Wortlaut | Urteil |
|---|---|---|
| 1. Fehler vor allem | `SPEC-460` Nr. 10 b): jedes Argument wird ausgewertet, „ein Fehler in ihm zählt“. `SPEC-385` Nr. 2: eine gescheiterte Auswertung geht dem zutreffenden Verbot und jeder Erlaubnis vor | trägt |
| 2. unbestimmt vor fehlt, auch bei `exists`, `isNull`, `coalesce` | `SPEC-385` Nr. 4: unbekannt, „wenn sie einen unbestimmten Wert nennt … ohne Kurzschluss: Jeder genannte Wert zählt“. `SPEC-340` Nr. 7: „weder `exists`, `isNull` noch eine Verneinung wertet ihn aus … Wer ihn liest, erteilt nichts“; 7 b): „Eine Erlaubnisbedingung, die es nennt, trifft nicht zu“. `SPEC-460` Nr. 10 d): „Ein unbestimmter Wert ist kein fehlender; für ihn gilt SPEC-340 Nr. 7“ | trägt. Maßgeblich ist das Nennen in der Bedingung, nicht der Weg über `coalesce` oder `isNull`. Nr. 10 a) und c) regeln nur den fehlenden Wert und treten nach Nr. 10 d) zurück. Ausnahme: `SPEC-385` Nr. 8 c), siehe Z-4 |
| 3. fehlt | `SPEC-460` Nr. 10 a), c) und e) | trägt |
| 4. vorhanden | Wert der Funktion | trägt |

## Eigene Läufe

Alle Läufe fuhren strikt nacheinander in einer Wegwerfkopie: `git worktree add --detach ../v330 9f9d51087`, dazu
Kopien von `.harness/state/bin` und `.harness/state/tools`. Die Kopie ist danach entfernt. Vor dem Start habe ich
gewartet, bis neben mir höchstens ein fremder schwerer Lauf aktiv war.

| Lauf | Stand | Exit | Dauer | Anmerkung |
|---|---|---|---|---|
| `make gates` (`MemoryMax=12G`) | `9f9d51087` | 0 | 136 s | `solid-check` 0 Befunde; Stichprobe zweier Einheiten `PASS`, übrige übernommen; kein Diff im Baum, also kein Stempel-Commit; `blf-policy` 923 von 1208 Zeilen = 76,4 %, Untergrenze 75 |

**Mutationsproben** liefen in derselben Kopie mit `MemoryMax=6G`, je Probe `:blf-policy:test` mit allen Klassen des
Moduls, offline. Dabei lag der nicht eingecheckte Proben-Fall `VerifierProbeTest` mit P7, P7a, P8, P8a und P8b. Ohne
Mutation (`BASE`) ist das Modul grün, die Proben eingeschlossen.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| R4b | `ModelEvaluation.kt` · `operation` | Vergleiche und Rechenarten hören nach dem ersten unbestimmten Argument auf | rot: `Paarmatrix der Vergleiche`, `Paarmatrix der Rechenarten`, `Paarmatrix von min und max` |
| R4c | `ModelEvaluation.kt` · `operation` | Rechenarten liefern „fehlt“, bevor sie auf unbestimmt prüfen | rot: `Paarmatrix der Rechenarten`, `Paarmatrix von min und max` |
| R5a | `ModelEvaluation.kt` · `operation` | Logik, Vergleich und `containsItem` liefern bei einem unbestimmten Argument „fehlt“ statt „unbestimmt“ | **grün** mit allen Fällen des Slice; Proben P7 und P8 rot — siehe Z-1 |
| E80 | `ModelEvaluation.kt` · `operation` | Vergleich und Logik liefern bei einem fehlenden Argument „fehlt“ (Wortlaut von `SPEC-460` Nr. 10 a)) | grün; das ist die Abweichung A1, sie hat einen Träger |

**R5a** ist an der Schachtelung angesetzt. Auf oberster Ebene sind „fehlt“ und „unbestimmt“ beide unbekannt, deshalb
sieht die Matrix den Unterschied nicht. Unter `isNull` und `coalesce` öffnet er eine Erlaubnis:

- **P7:** Erlaubnis mit `isNull(eq(rank, 1))`, `rank` unbestimmt.
  - Der Stand ergibt `DENY`; unter R5a ergibt sie `ALLOW`.
  - Kontrolle P7a: Verbot mit derselben Bedingung neben `read_all`, `rank` = 1, ergibt `ALLOW`. Das Modell ist also
    gültig.
- **P8:** Erlaubnis mit `coalesce(eq(rank, 1), true)`, `rank` unbestimmt.
  - Der Stand ergibt `DENY`; unter R5a ergibt sie `ALLOW`.
  - Kontrollen: P8a mit `rank` = 1 ergibt `ALLOW`, P8b mit `rank` = 2 ergibt `DENY`.

**Bleibt durch A1 eine Lücke ohne Träger?** Ja, an der Schachtelung.

- A1 betrifft allein den **fehlenden** Wert unter Logik und Vergleich: Der Code macht ihn unbestimmt, `SPEC-460`
  Nr. 10 a) lässt ihn fehlen. Dafür hat A1 einen Träger, und E80 bleibt erwartungsgemäß grün.
- Der **unbestimmte** Wert unter derselben Schachtelung fällt nicht unter A1. Der Wortlaut ist eindeutig: unbekannt
  nach Regel 2, `SPEC-340` Nr. 7 und `SPEC-385` Nr. 4. Der Code folgt ihm, aber kein Fall prüft es.
- Auch der **Fehler** fällt nicht unter A1. Er wirft an jeder Tiefe, und die Einzelmatrix deckt ihn über `truth(d)`
  unter `and`, `or` und `not`.

Ohne Träger bleibt damit allein die Zelle „unbestimmt unter Logik oder Vergleich, geschachtelt in `isNull` oder
`coalesce`“ (Z-1).

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | teilweise | Y-1, Y-2 geschlossen; offen Z-1 |
| Mutationsproben | nicht erfüllt | R4b, R4c rot; R5a grün ohne Fall (Z-1) |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt | Die Paarmatrix leitet jede Erwartung aus der Rangfolge ab, die Rangfolge folgt dem Wortlaut |
| `make gates` | erfüllt | grün auf `9f9d51087` in der Kopie mit kurzem Pfad |
| Durchstiche ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | offen | Der Beleg aus r1 gilt für `7d8ceb136`. Seither kamen über `main` Durchstich-Fälle von slice-322 hinzu (Z-2) |
| Reiner Test-Slice | erfüllt | Eigene Änderungen nur unter `blf/core/blf-policy/src/test/`, Plan, Reviews, Stempel |
| übrige Punkte | wie in r4 | unverändert |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Z-1 | MEDIUM | Logik und Vergleich sind nur auf oberster Ebene geprüft; dort sind „fehlt“ und „unbestimmt“ beide unbekannt. Liefert ein Vergleich bei einem unbestimmten Argument „fehlt“ (R5a), bleiben alle Fälle grün. Dann trifft eine Erlaubnis mit `isNull(eq(rank, 1))` oder `coalesce(eq(rank, 1), true)` bei unbestimmtem `rank` zu: `ALLOW` statt `DENY` (P7, P8). Der unbestimmte Wert öffnet eine Erlaubnis, gegen `SPEC-340` Nr. 7 und Regel 2 der eigenen Rangfolge. A1 deckt das nicht, weil A1 den fehlenden Wert betrifft. §3 sagt: „jede erreichbare Zelle beider Matrizen“. | DoD-Zeile „Mutationsproben“; `wave-011-testabdeckung` §5 (Aufzählung je Glied) | Plan §3 · »die Matrix prüft Logik und Vergleich deshalb allein auf oberster Ebene«; `ModelEvaluation.kt` · »if (args.any { it == UndeterminedValue }) return UndeterminedValue« | ja: Mutation R5a, Proben P7, P8 | Glied einer Bedingung ohne roten Fall |
| Z-2 | MEDIUM | Der Beleg der drei Durchstiche gilt für `7d8ceb136` (r1). Seither brachte der Abgleich mit `main` Durchstich-Fälle und Fixtures der Referenzanwendung von slice-322 auf den Zweig, etwa `MutationRightsSourcesPostgresTest.kt` und `MutationRightsFixture.kt`. Für den verifizierten Stand fehlt der Beleg mit Exit 0. Die Berichte r2 bis r4 begründeten den Verzicht damit, dass sich „allein Testquellen von `blf-policy`, Plan und Stempel“ ändern. Für den Zweig stimmte das ab dem Abgleich nicht mehr; dieser Bericht berichtigt es. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); DoD-Zeile „`make gates` grün. Die Closure fährt die drei Durchstiche“ | `git diff --stat 7d8ceb136 9f9d51087` · `referenzanwendung/src/durchstich/` | ja: `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Beleg nicht auf dem verifizierten Stand |
| Z-3 | LOW | In §3 steht noch: „Die Lücke „unbestimmter Wert neben einem Fehler“ steht in §6.“ Die Lücke ist aus §6 gestrichen, sie ist jetzt Regel 1 der Rangfolge. | AGENTS.md §3.7 | Plan §3 · »Die Lücke „unbestimmter Wert neben einem Fehler“ steht in §6.« | ja: Lesen | Text gegen den Stand |
| Z-4 | INFO | Regel 2 der Rangfolge sagt „bei jeder Funktion, auch bei `exists`, `isNull` und `coalesce`“. Die Ausnahme aus `SPEC-385` Nr. 8 c) fehlt dort: Bei `NEW` ist `exists` über einem Attribut in `proposedProtected` wahr und `isNull` falsch. Die Einzelmatrix nennt sie, die Rangfolge nicht. | AGENTS.md §3.7 | Plan §3 · »bei jeder Funktion, auch bei `exists`, `isNull` und `coalesce`« | ja: Lesen | Regel ohne ihre Ausnahme |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063` |
| Paarmatrix | 608 Paare; jeder Fall prüft seine Zahl. Die Erwartung bildet `expected` aus der Rangfolge, nicht aus einem Lauf |
| Rangfolge | folgt `SPEC-460` Nr. 10, `SPEC-385` Nr. 2 und 4 und `SPEC-340` Nr. 7 |
| Fehler in der Schachtelung | wirft an jeder Tiefe; gedeckt über `truth(d)` unter `and`, `or`, `not` |
| Stempel | `9f9d51087` trägt die Stempel des Laufs; der Lauf auf `9f9d51087` erzeugt keinen Diff |
| Commits | jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung |

## Auflagen an die Closure

Die Liste ist vollständig. Erfüllt und entfallen sind A-1, A-3 bis A-5, A-8 bis A-10, A-12 bis A-18 sowie A-19, die
in Z-2 aufgeht. A-11 ist erfüllt, W-3 trägt slice-371.

- **A-2** — Die Closure legt die Träger aus §6 in `open/` an oder ordnet sie bestehenden Slices zu (slice-360,
  slice-364). Das gilt für die Abweichungen (Funktion mit fehlendem Argument, `NEW` mit `ZERO_OR_MORE`, Digest,
  `POLICY_LIMIT_EXCEEDED` der Sicht) und die Lücken (`rejectedStand` bei Paket, Version und Form, unbekannte aktive
  Identität, `explicit`, Relationsfrage ohne Ziel, Aufwand V05 und V06, `DECIMAL` über 38 Stellen). Der Träger zu A1
  nennt die Lesart.
- **A-6** — §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit. Die in §3
  genannten Zweig-Commits erreichen `main` nur durch einen Fast-Forward. Nach einem Rebase gilt AGENTS.md §6 („Ein
  Beleg mit Commit …“).
- **A-7** — Die Finding-Klassen aller Verifikationsberichte gehen in die Closure-Notiz §7. V-2 zählt im Register unter
  `BEO-ALL/dod-sagt-ungebautes-zu`.
- **A-20** — Z-1 vor der Closure schließen:
  - Ein Fall prüft Logik und Vergleich mit unbestimmtem Argument unter `isNull` und unter `coalesce`, mit Kontrolle
    bei vorhandenem Wert.
  - R5a ist mit ihm rot und steht in §3.
  - §3 nennt, dass A1 allein den fehlenden Wert der Schachtelung ausnimmt.
- **A-21** — Z-2: Die Closure fährt `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf
  dem Closure-Stand und nennt Exit, Dauer und Zahl der Fälle in §7.
- **A-22** — Z-3 und Z-4: den verwaisten Satz in §3 streichen und Regel 2 um die Ausnahme aus `SPEC-385` Nr. 8 c)
  ergänzen.
- **A-23** — Nach A-20 und A-22 läuft `make gates` in einer Kopie mit kurzem Pfad, bis slice-371 W-3 behebt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

Ausgang aus r4: Y-1 bis Y-4 geschlossen.

**Finding-Klassen dieses Laufs:**

- Glied einer Bedingung ohne roten Fall
- Beleg nicht auf dem verifizierten Stand
- Text gegen den Stand
- Regel ohne ihre Ausnahme

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja, wegen Z-1. Vor der Closure sind außerdem die Durchstiche nötig (Z-2).**

- A-16 bis A-18 sind erfüllt; R4b und R4c sind rot.
- Die Rangfolge folgt dem Wortlaut, auch „unbestimmt schlägt fehlt“ bei `exists`, `isNull` und `coalesce`.
- Der Code folgt an jeder geprüften Zelle der Spezifikation.
- An der Schachtelung, die die Matrix mit Verweis auf A1 auslässt, lässt R5a einen unbestimmten Wert eine Erlaubnis
  öffnen, ohne dass ein Fall rot wird. A1 trägt diese Zelle nicht.

**Übergabe:** Z-1, Z-3 und Z-4 an den Implementer, Z-2 an die Closure. Danach genügt eine Nachverifikation mit R5a und
`make gates`. Dieser Bericht ersetzt kein Review.
