# Verifikation zu slice-330 — 2026-12-11 (Nachverifikation r6)

**Review-Art:** Kurze Nachverifikation gegen Definition of Done und Spezifikation. Geprüft werden die Auflagen A-20 bis
A-23 aus der Nachverifikation r5 (Datei `2026-12-11-slice-330-verifikation-r5.md` in diesem Verzeichnis), die
Schachtelungsmatrix gegen den Wortlaut und der Beleg der drei Durchstiche.

**Gegenstand:** `slice-330`, Zweig `slice-330`. Die Commits seit r5 (`9f9d51087`):

- `7dbd71d29`: Merge von `main`, darin slice-371.
- `4238cd48d`: Plan.
- `76174c452`: Fall.
- `808889cba`: Ergebnis und Mutationen.
- `cd352b557`: Stempel.

Verifizierter Stand ist `cd352b557`.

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

- Nachverifikation r5 mit Z-1 bis Z-4 und den Auflagen A-2, A-6, A-7 und A-20 bis A-23.
- `git diff 9f9d51087 cd352b557`:
  - In §3 stehen jetzt die Schachtelungsmatrix und ihre Mutationen.
  - Der verwaiste Satz in §3 ist gestrichen.
  - Regel 2 nennt die Ausnahme aus `SPEC-385` Nr. 8 c).
  - Neu ist `ModelConditionNestingTest`.
  - Die Stempel sind neu, und aus `main` kommt slice-371 hinzu.
  - Gegen `be01da063` ändert sich keine Hauptquelle von `blf-policy`.
- Der Koordinator nennt als Commit `3e04f17f8`. Dieser Commit existiert im Repo nicht; an seiner Stelle steht
  `808889cba` („Halte Ergebnis und Mutationen der Schachtelungsmatrix fest“).
- Neue Fassung von `.claude/agents/verifier.md`: Der Beleg der Durchstiche wird bestätigt, nicht neu gefahren.
  Ein Befund derselben Klasse wie in der Vorrunde verlangt die Abdeckung der ganzen Klasse.

---

## Ausgang der Befunde aus r5

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| Z-1 | MEDIUM | geschlossen, an der ganzen Klasse | Schachtelungsmatrix: 14 innere Funktionen (Logik, Vergleich, `containsItem`, je mit wahrem und falschem Wert) unter `isNull`, `coalesce` vorn und hinten und `not`, in vier Ständen. Ohne die 42 Zellen von A1 bleiben 182 Zellen, und der Fall prüft diese Zahl. R5a selbst gefahren: rot mit `Schachtelungsmatrix unter isNull coalesce und not` |
| Z-2 | MEDIUM | geschlossen | Beleg der drei Durchstiche auf `cd352b557`, siehe unten |
| Z-3 | LOW | geschlossen | Der Satz „Die Lücke … steht in §6.“ ist gestrichen |
| Z-4 | INFO | geschlossen | Regel 2 nennt die Ausnahme aus `SPEC-385` Nr. 8 c) |

A-20, A-21 (Lauf), A-22 und A-23 sind erfüllt. Für A-21 fehlt nur noch die Nennung in §7, siehe A-21 unten.

## Schachtelungsmatrix gegen den Wortlaut

| Stand innen | `isNull(innen)` | `coalesce(innen, x)` / `coalesce(x, innen)` | `not(innen)` | Urteil |
|---|---|---|---|---|
| vorhanden | falsch | innerer Wert / `x` | verneint | trägt (`SPEC-460` Nr. 10 c)); Kontrolle je Zelle |
| fehlt | nicht geprüft (A1) | nicht geprüft (A1) | unbekannt, geprüft | trägt. A1 nimmt allein diese drei Zellen je innerer Funktion aus, also 3 × 14 = 42. `not` über einem fehlenden Wert ist geprüft (Nr. 10 a) und e)) |
| unbestimmt | unbekannt | unbekannt, auch hinter dem gewählten | unbekannt | trägt (`SPEC-385` Nr. 4, `SPEC-340` Nr. 7 und 7 b), `SPEC-460` Nr. 10 d)) |
| Fehler | `FAILED` | `FAILED`, auch hinter dem gewählten | `FAILED` | trägt (`SPEC-460` Nr. 10 b), `SPEC-385` Nr. 2 und 6). Der Fall prüft die Kennung: `POLICY_UNAVAILABLE` bei der Division, `POLICY_LIMIT_EXCEEDED` bei einem Text über 1 MiB |

**Nimmt A1 wirklich nur den fehlenden Wert aus?** Ja.

- Im Fall entfällt eine Erwartung (`null`) allein bei `Stand.FEHLT` unter `isNull` und `coalesce`.
- Die Stände „unbestimmt“ und „Fehler“ sind für jeden Wrapper fest gesetzt.
- `not` hat auch bei „fehlt“ eine Erwartung.
- Das deckt sich mit A1 in §6: Der Code macht ein fehlendes Argument von Vergleich und Logik unbestimmt statt fehlend.
  Nur unter `isNull` und `coalesce` wird das sichtbar.

## Eigene Läufe

| Lauf | Ort | Stand | Exit | Dauer | Anmerkung |
|---|---|---|---|---|---|
| `make gates` (`MemoryMax=12G`) | Arbeitsbaum `open-iam-slice-330` | `cd352b557` | 0 | 368 s | `solid-check` 900 Kotlin- und 4 Java-Dateien, 0 Befunde. Stichprobe zweier Einheiten `PASS`. `docs-check` 0 Befunde. Kein Diff im Baum, also kein Stempel-Commit. `blf-policy` 923 von 1208 Zeilen = 76,4 %, Untergrenze 75 |
| `:blf-policy:test` ohne Mutation (`MemoryMax=6G`) | Wegwerfkopie `../v330` | `cd352b557` | 0 | 86 s | Kontrolle der Kopie |
| R5a (`MemoryMax=6G`) | Wegwerfkopie `../v330` | `cd352b557` | 1 | 22 s | rot: `Schachtelungsmatrix unter isNull coalesce und not` |

Die Läufe fuhren strikt nacheinander, die Kopie ist entfernt.

Den Gate-Lauf habe ich erst gestartet, als neben mir höchstens ein fremder schwerer Lauf aktiv war. Bei den beiden
kurzen Mutationsläufen habe ich die fremden Läufe im selben Befehl gezählt, nicht vorher abgewartet. Dabei waren drei
fremde Läufe aktiv. Die Läufe waren auf 6G gedeckelt und dauerten zusammen 108 s.

**Beleg der Durchstiche (nicht neu gefahren).** Die Ergebnisse unter `referenzanwendung/build/test-results/` im
Arbeitsbaum ergeben:

| Target | Ergebnisordner | Fälle | Fehlschläge | letzter Zeitstempel |
|---|---|---|---|---|
| `make durchstich` | `durchstichTest` | 432 | 0 | 2026-12-11 13:11:51 |
| `make durchstich-keycloak` | `keycloakTest` | 13 | 0 | 2026-12-11 13:12:58 |
| `make durchstich-ganzer-weg` | `ganzerWegTest` | 1 | 0 | 2026-12-11 13:13:47 |

Die Ergebnisse gehören zu HEAD:

- Der HEAD-Commit `cd352b557` ist von 12:51:50.
- Alle drei Ergebnisse sind später entstanden. Rechnet man die 716 s des ersten Laufs zurück, begann er gegen 12:59.
- Nach `cd352b557` gibt es keinen Commit.
- Der Arbeitsbaum ist sauber.
- Die Fallzahlen stimmen mit den Angaben des Implementers überein.

Der Beleg gehört damit zu `cd352b557`
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Die Exit-Codes selbst
liegen nicht als Datei vor. Bestätigt sind sie durch 0 Fehlschläge in allen drei Ergebnisordnern.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | erfüllt | Einzel-, Paar- und Schachtelungsmatrix. Was davon ausgenommen ist, sind die Abweichung A1 und die Lücken in §6, alle mit Träger nach A-2 |
| Mandant | erfüllt | wie in r1 bis r5 |
| Untergrenze | erfüllt | `blf-policy` 76,4 %, Untergrenze 75; beide Stellen gleich |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt | Die Erwartungen bilden Rangfolge und Wrapper, nicht ein Lauf des Ist-Codes |
| Mutationsproben | erfüllt | R4b, R4c (r5) und R5a rot. Grün bleiben E80 (A1), V05, V06 und Q6 (Lücken in §6) |
| Reiner Test-Slice | erfüllt | Eigene Änderungen nur unter `blf/core/blf-policy/src/test/`, Plan, Reviews, Stempel |
| `make gates`, Durchstiche | erfüllt | `make gates` grün auf `cd352b557`; Durchstich-Beleg auf `cd352b557` |
| Review, Closure-Notiz, Register, Risiken, Paarungen | offen | Sache der Closure, siehe Auflagen |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Kein neuer Befund. Die Klasse „Glied einer Bedingung ohne roten Fall“, die in r3, r4 und r5 wiederkehrte, ist diesmal an der ganzen Klasse geschlossen: Einzel-, Paar- und Schachtelungsmatrix | `.claude/agents/verifier.md` (Wiederholung derselben Klasse) | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063` |
| A1-Ausnahme im Fall | allein `Stand.FEHLT` unter `isNull` und `coalesce`; `not` über „fehlt“ geprüft |
| Fehlerkennungen | `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` getrennt geprüft |
| Stempel | `cd352b557` trägt die Stempel; der Gate-Lauf erzeugt keinen Diff |
| Commits | jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung |

## Auflagen an die Closure

Das ist die endgültige Liste. Alle früheren Auflagen außer den drei folgenden sind erfüllt oder entfallen. W-3 trägt
slice-371, das jetzt auf `main` liegt.

- **A-2** — Die Closure legt die Träger aus §6 in `open/` an oder ordnet sie slice-360 bzw. slice-364 zu.
  - Abweichungen: A1 (Funktion mit fehlendem Argument; der Träger nennt die Lesart und die 42 ausgenommenen Zellen
    der Schachtelungsmatrix), `NEW` mit `ZERO_OR_MORE`, Digest, `POLICY_LIMIT_EXCEEDED` der Sicht.
  - Lücken: `rejectedStand` bei Paket, Version und Form, unbekannte aktive Identität, `explicit`, Relationsfrage ohne
    Ziel, Aufwand V05 und V06, `DECIMAL` über 38 Stellen.
- **A-6** — §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit. Die Zweig-Commits
  erreichen `main` nur durch einen Fast-Forward. Nach einem Rebase gilt AGENTS.md §6 („Ein Beleg mit Commit …“).
- **A-7** — Die Finding-Klassen aller Verifikationsberichte r1 bis r6 gehen in die Closure-Notiz §7. V-2 zählt im
  Register unter `BEO-ALL/dod-sagt-ungebautes-zu`. Die Wiederkehr von „Glied einer Bedingung ohne roten Fall“ über r3
  bis r5 ist Stoff für den Lerneintrag.
- **A-21** — §7 nennt den Durchstich-Beleg auf `cd352b557` mit Exit, Dauer und Zahl der Fälle. Ändert sich bis zur
  Closure noch Code außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/`, laufen die drei
  Durchstiche auf dem Closure-Stand neu.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

Ausgang aus r5: Z-1 bis Z-4 geschlossen.

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**DoD in den Punkten der Verifikation erfüllt; Merge-blockierend: nein.**

- Die Schachtelungsmatrix schließt Z-1 an der ganzen Klasse, und R5a ist rot.
- A1 nimmt allein den fehlenden Wert aus.
- `make gates` ist grün, und der Durchstich-Beleg gehört zu `cd352b557`.
- Offen sind nur die Closure-Pflichten A-2, A-6, A-7 und A-21.

**Übergabe:** an die Closure. Dieser Bericht ersetzt kein Review.
