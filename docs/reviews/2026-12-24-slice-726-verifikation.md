# Verifikations-Report: slice-726 — Zeitlimit der Policy ohne Warten prüfen — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-726`, fester Stand `55e2a2efe`, Basis `2b22c9bba`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- `slice-726` §1 bis §8, Plan-Review und Code-Review vom selben Tag
- [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-385 Nr. 6, SPEC-393, SPEC-080, SPEC-111, SPEC-542 Anm. 10 Nr. 7
- [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Logs des Implementers: `gates`, `test`, `contract`, `integration`, `abdeckung`, `mut`, `javap` vorher und nachher

---

## Kritikalität

Das Zeitlimit einer Entscheidung ist **sicherheitskritisch**: Es begrenzt eine hängende Entscheidung und macht sie zu
`POLICY_UNAVAILABLE`. Greift es nicht, wird aus einer zu langen Entscheidung ein `ALLOW`. Das betrifft die Grenze und
die Uhr der öffentlichen Konstruktoren: Steht die Uhr im Betrieb, greift das Limit nie. Beides ist deshalb mit eigenen
roten Mutationen belegt. Die übrigen Punkte sind Pflichten des Prozesses oder der Prüfwerkzeuge.

## DoD

| Punkt | Stand | Beleg |
|---|---|---|
| Liefer-Punkt Zeitquelle | erfüllt | `attempt` liest Beginn und Ende aus `nanoTime` (`TenantModelPolicy.kt:295`, `:298`), Vergleich und Grenze sind unverändert, die öffentlichen Konstruktoren führen zu `System::nanoTime` (`:58`). ZP-1 bis ZP-3 grün auf JDK 21 und 25, Mutationen rot (unten). In `blf-policy` steht kein `sleep` und kein Warten mit Frist |
| Liefer-Punkt Ausnahme entfällt | erfüllt | `ausnahmen.txt` führt allein die zwei Kopfzeilen. `gates`: `solid-check` 0 Befunde, `fixtures-solid-check` `PASS` aus gültigem Stempel. ZP-4 im Log `mut`: Exit 0 ohne, Exit 1 mit `Thread.sleep`, `SOLID-ZEIT-01 FAIL` |
| Zustands- und Satztabelle | erfüllt | §3 führt Zellen, Satztabelle, Zustandsraum und die Fitness Function von [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md). Alle Teilsätze von SPEC-385 Nr. 6 und SPEC-393 haben Zelle oder Ausnahme. Der Schritt über `next/` fehlt; das hat das Plan-Review als F-7 geführt |
| Bestand | erfüllt | Kein Fall in `blf-testing` geändert. Berichte zu `blf-policy`: 478 Fälle je JDK, 0 rot. `contract`: 599 Fälle `PASS`. `umzugsbilanz` `PASS`, 0 bilanzpflichtig, Name des Bestandsfalls erhalten |
| Mutationen | erfüllt | Log `mut` auf `db535ecc8`: zwölf Mutationen an der Klasse, je genau die in §7 genannten Fälle rot; dazu ZP-4. Eigene Läufe bestätigen sieben |
| Tags und Matrix | erfüllt für diesen Stand | Alle vier Fälle tragen `@spec`. `abdeckung`: Exit 0, 0 Befunde; Matrix committet. Kommt `main` noch in den Zweig, ist sie danach neu zu erzeugen |
| Öffentliche Konstruktoren | erfüllt | Eigenes `javap -public` beider Stände: Die drei bisherigen Konstruktoren sind gleich; hinzu kommen genau die zwei Zeilen aus §7. `port-signaturen-check` selbst gefahren, Exit 0 |
| `make process-proof-check` | erfüllt | `gates`: je JDK 3810 Formen, 0 Befunde. Jede geänderte Zeile in `soll.tsv` nennt `TenantModelPolicy`, die drei Schlüssel bleiben, zwei kommen hinzu |
| `make stempel-check` | erfüllt | `gates`: „Selbstprobe und Stempel gueltig“. `integration`: 5 Einheiten übernommen `PASS`; ihre Hashes stehen gleich in den Stempeln des festen Stands |
| E2E-Auslöser | entfällt | Kein Pfad des Diffs steht in der geschlossenen Liste nach SPEC-542 Anm. 10 Nr. 7. Die Stempel der Referenzanwendung liegen unter `stempel/` |
| `make gates` grün | Zweig erfüllt, `main` **ausstehend** | `gates`: Stand `55e2a2efe`, ohne lokale Änderung, Exit 0; der Gate-Nachweis im Arbeitsbaum nennt denselben Commit und denselben Tree. Der Lauf auf `main` nach dem Merge steht aus |
| Review und Verifikation | teilweise, **ausstehend** | Code-Review ohne blockierenden Befund und dieser Report liegen vor, beide noch nicht unter `docs/reviews/` |
| Doku-Update keines | erfüllt | Kein öffentlicher Vertrag geändert; die Sensor-Beschreibung nennt die Ausnahme nicht als Bestand |
| Closure-Notiz mit Lerneintrag | **ausstehend** | §7 trägt bisher allein die Belege |
| Beobachtungs-Register | **ausstehend** | §8 nennt die gesichteten Beobachtungen; Beleg oder Ausgang in §7 fehlt |
| Ausgang des Risikos aus §6 | **ausstehend** | „bei der Closure“ |
| Drei Paarungen | **ausstehend** | Sache der Wellen-Closure |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Selbst gefahren

In einer Wegwerfkopie außerhalb des Repos, danach gelöscht. Haupt- und Testquellen von `blf-policy` mit Kotlin 2.4.21
übersetzt, `TenantModelPolicyTest` auf der gepinnten JDK 21 ohne Gradle gestartet, gegen die im Arbeitsbaum gebauten
Klassen der übrigen Module.

| Mutation | Ergebnis, je 27 Fälle |
|---|---|
| keine | 0 rot |
| Grenze: `>=` statt `>` | 1 rot: „Entscheidung von genau 1000 ms erlaubt wie ohne Verzoegerung“ |
| Grenze: Prüfung entfernt | 1 rot: „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ |
| Grenze: Zeitpunkte statt Differenz | 1 rot: „Zeitlimit misst die Dauer auch nahe am groessten Wert der Zeitquelle“ |
| Uhr: beide Konstruktoren mit festem Wert | 1 rot: „Oeffentliche Konstruktoren messen mit der laufenden Uhr“ |
| Uhr: steht allein ohne Modelllöschung | 1 rot: derselbe Fall, „ohne Typen“ |
| Uhr: steht allein mit Modelllöschung | 1 rot: derselbe Fall, „mit Modelllöschung“ |
| Uhr: Wert bei der Konstruktion eingefroren | 1 rot: derselbe Fall |

Dazu `javap -public` beider Stände, `port-signaturen.sh check` und der Vergleich der Schlüssel in `soll.tsv`. Nicht
wiederholt: `make gates`, `solid-check.sh`, Mutationen auf JDK 25; kein E2E.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Im Log `mut` endet auch der Lauf ohne Mutation mit Exit 1. Grund: Der Stempelabschluss meldet jede nicht gefahrene Einheit als `ERROR`; `test-blf-policy-jdk21` selbst ist dort `PASS`. Den Beleg tragen deshalb die Fallberichte, nicht der Exit. §7 stützt sich auf die Fälle und stimmt. | Maintainability | Log `mut` · „basis exit 1“ | ja — Fallbericht der Einheit | Exit des Probelaufs unterscheidet nicht |

## Plan gegen Code

| Bereich | Ergebnis |
|---|---|
| Dateien aus §3 | geprüft, ohne Befund: Der Diff ändert genau die genannten Dateien und den Plan selbst |
| Konstruktoren, Fabrik, Companion | geprüft, ohne Befund: primärer Konstruktor `private`, `internal` Objekt `WithNanoTime`, Companion weiter `private` |
| SPEC-385 Nr. 6, SPEC-393 | geprüft, ohne Befund: „länger als“ 1000 ms ist `FAILED` mit `POLICY_UNAVAILABLE`, genau 1000 ms erlaubt |
| Übrige Nutzung von `POLICY_MAX_DURATION` | geprüft, ohne Befund: Frist von `keys` und `withinPolicyBudget` unberührt |
| [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3, [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) | geprüft, ohne Befund: Regel, Zone und Beispiele unverändert; keine Ausnahme mehr nötig |
| Ausschlüsse aus §1 | geprüft, ohne Befund: kein Abbruch der Auswertung, keine öffentliche Uhr, keine Änderung an `SOLID-ZEIT-01` |
| Probe-Merge mit `main` (`061dc64fe`) | geprüft, ohne Befund: konfliktfrei; `main` ändert seit der Basis weder die Matrix noch den Code |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Exit des Probelaufs unterscheidet nicht

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind belegt. Die Closure ist noch nicht erfüllt.

**Ausstehend für die Closure:**

1. `make gates` auf `main` nach dem Merge. Der Lauf ist nicht erbracht.
2. Kommt `main` vorher in den Zweig: `make spec-abdeckung` neu fahren und die Matrix committen; die Stempel prüfen.
3. Belege in §7 nennen `db535ecc8`. Der Commit muss auf `main` liegen, also Merge statt Rebase, oder §7 nachziehen.
4. Code-Review und diesen Report unter `docs/reviews/` ablegen.
5. §7 mit Lerneintrag und Beobachtungs-Register, Ausgang des Risikos zu slice-712 in §6, Häkchen in §2.
6. Reiner Move nach `done/` als eigener Commit, spätestens vor dem 2027-06-30.
