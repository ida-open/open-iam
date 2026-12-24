# Verifikations-Report: slice-727 — Ausnahmen an einen offenen Slice binden — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-727`, fester Stand `3ea2597fd`, Basis `f0b55ddff`. Der Commit danach legt allein den Bericht des
Code-Reviews ab.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- `slice-727` §1 bis §8, Code-Review vom selben Tag
- [ADR-0221](../plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md),
  [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md)
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
- SPEC-080, SPEC-111, SPEC-054, SPEC-513 Anm. 6 Nr. 11, SPEC-542 Anm. 10 Nr. 6 und Nr. 7
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Logs des Implementers: zwei grüne Läufe und ein roter Lauf von `make gates`, `make stempel-probe`,
  `make docs-check-host`, Mutationsproben

---

## Kritikalität

Beide Liefer-Punkte betreffen ein Prüfwerkzeug. Greift die Prüfung nicht, bleibt eine Ausnahme ohne auflösenden Slice
stehen; keine Berechtigung, keine Vertrauensgrenze und kein Datenbestand hängt unmittelbar daran. Sie sind deshalb weder
sicherheits- noch korrektheitskritisch. Rote Mutationen verlangt der Plan selbst; die tragenden sind hier nachgestellt.

## DoD

| Punkt | Stand | Beleg |
|---|---|---|
| Liefer-Punkt Prüfung (AS-1 bis AS-7) | erfüllt | `slice_offen` in `solid-check.sh` prüft Form, `done/` über alle Ebenen, dann die drei offenen Ordner und endet mit Exit 2 vor „Werkzeuge starten“. Satz der Beispiele selbst ganz gefahren: Exit 0. Alle hier gefahrenen Mutationen rot (unten); die drei zu AS-6 und die zur Suche in Unterordnern von `open/` stehen im Log des Implementers |
| Liefer-Punkt Doku-Weg (AS-8 bis AS-10) | erfüllt | Der Aufruf steht in `d-check-gestempelt.sh` hinter der Weiche der Argumente und vor dem Lesen des Stempels. `L14` hält (a) bis (d). AS-10 selbst gefahren: offen Exit 0, nach dem Move nach `done/` Exit 2 mit „ist abgeschlossen“, trotz liegendem Stempel |
| Mutationen aus §3 | erfüllt | Log des Implementers auf `f4f080710` nennt je Mutation den Fall wie in §7. Für die Mutation in `done/` zu AS-5 auf `c54d6e266` liegt kein Log vor; eigener Lauf rot (V-1) |
| `harness/README.md` und beide Sensor-Beschreibungen im selben Commit | erfüllt | Alle drei liegen mit dem Code in `a63d95772`. Der spätere Fall in `c54d6e266` (längere Nummer in `done/`) ändert keine Aussage dort |
| `make gates` grün, Stempel vom Lauf | Zweig erfüllt, `main` **ausstehend** | Der Gate-Nachweis im Arbeitsbaum nennt `3ea2597fd` und den Tree `744cc2b92`; das ist der Tree dieses Commits. Das Log endet mit „Selbstprobe und Stempel gueltig“, `solid-check` mit 0 Befunden. Der Commit danach ist ein reiner Doku-Stand; dafür liegt `make docs-check-host` mit 0 Befunden vor |
| Keine E2E | erfüllt | Kein Pfad des Diffs steht in der Liste nach SPEC-542 Anm. 10 Nr. 7; `repo.mk` ist unverändert |
| Stempel der Integrations- und Generator-Einheiten | erfüllt | `make stempel-check` nennt im letzten Lauf keine ungültige |
| Review und Verifikation | Review erfüllt, dieser Report **noch abzulegen** | Bericht des Code-Reviews liegt unter `docs/reviews/`, ohne blockierenden Befund |
| Closure-Notiz mit Lerneintrag, Beobachtungs-Register | **ausstehend** | §7 trägt bisher allein die Mutationsproben; die Beobachtung steht auf „offen“ |
| Ausgang des Risikos aus §6 | **ausstehend** | „offen bis zur Closure“ |
| Drei Paarungen | **ausstehend** | Sache der Wellen-Closure |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Selbst gefahren

In zwei Wegwerfkopien von `3ea2597fd` außerhalb des Repos, danach gelöscht. F ist `solid-fixtures.sh` mit dem echten
Lauf von Detekt und Konsist, bei Mutationen bis vor die Konfigurationsfälle; P ist `lokaler-stempel-probe.sh`.

| Mutation | Lauf | Ergebnis |
|---|---|---|
| keine | F ganz, P | Exit 0; P 164 Fälle, 0 anders |
| Slice in `done/` zählt als offen | F | rot: `E10-DONE`, `E11-ARCHIV` (Meldung), `E13-BEIDE`, `E10-DONE` mit `--nur-ausnahmen` |
| Suche ohne `open/`, ohne `next/`, ohne `in-progress/`, je für sich | F | rot: `A-GUELTIG`, `A-GUELTIG-NEBEN`, `Z-GUELTIG` |
| Suche in `done/` nur eine Ebene tief | F | rot: `E11-ARCHIV` |
| ohne Bindestrich in `done/` | F | rot: `A-GUELTIG` gilt als abgeschlossen durch `slice-9011` |
| ohne Bindestrich in den offenen Ordnern | F | rot: `E12-PRAEFIX` |
| `done/` zählt nur ohne offenen Plan | F | rot: `E13-BEIDE` |
| fehlender Slice wird angenommen | F | rot: `E09-FEHLT`, `E12-PRAEFIX`, `E14-TIEFER` |
| `--nur-ausnahmen` prüft den Slice nicht | F | rot: `E10-DONE` mit `--nur-ausnahmen` |
| Bericht nicht umgelenkt | F | rot: Vergleich des Berichts |
| Aufruf in `d-check-gestempelt.sh` entfernt | P | rot: `L14`, 4 Fälle |
| Aufruf hinter die Übernahme des Stempels verschoben | P | rot: `L14`, 3 Fälle |
| Aufruf vor die Weiche der Argumente verschoben | P | rot: `L14`, 2 Fälle |
| Ausgang der Prüfung verworfen | P | rot: `L14`, 3 Fälle |
| AS-10: Aufruf entfernt, Plan nach `done/` | `make docs-check-host` | Exit 0; der Abschluss bleibt unbemerkt, wie erwartet |

AS-10 ohne Mutation, über `make docs-check-host` mit dem echten d-check: Eine seit 2020 abgelaufene Ausnahme mit offenem
Slice endet mit Exit 0, auch bei Übernahme; nach dem Move ist es Exit 2. Der volle Lauf von `solid-check.sh` endet auf
demselben Stand ebenso mit Exit 2. Am echten Bestand: `slice-728` und `slice-727` gelten, `slice-726` und der
archivierte `slice-005` nicht; zwei Kennungen, ein leeres Feld und eine ungültige zweite Ausnahme enden mit Exit 2.
Dazu `make pre-push-probe`: 211 Prüfungen, 0 rot.

Nicht wiederholt: `make gates`; die Mutationen zur Form (AS-6), zur Suche in Unterordnern von `open/` (AS-4) und zum
Ende vor den Werkzeugen (AS-8), für die das Log des Implementers steht. Kein E2E.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Für die Mutation „ohne Bindestrich in `done/`“ auf `c54d6e266` lag kein Log vor. Der eigene Lauf bestätigt die Angabe in §7. Keine Aktion. | Modul 11, Belegpflicht | `slice-727` §7, Zeile AS-5 | ja — Mutation in einer Wegwerfkopie | Beleg nur als Aussage |
| V-2 | INFO | Die Vorgabe `docs/plan/planning` hält kein dauerhafter Fall: Jeder Lauf der Beispiele mit Ausnahmen setzt `--planung`; belegt ist sie durch die einmalige Probe AS-10. Eine falsche Vorgabe wiese jede Ausnahme ab, ließe also keine durch, solange dort keine Pläne liegen. Keine Aktion. | SPEC-080 | `tools/repo/solid-check.sh` · `planung=` | ja — Vorgabe ändern, `make solid-fixtures` bleibt grün | Vorgabewert ohne dauerhaften Fall |

## Sätze ohne Fall

| Stelle | Ergebnis |
|---|---|
| [ADR-0221](../plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) Nr. 1 bis Nr. 3 | belegt durch AS-1 bis AS-7; „abgelaufen bleibt Exit 1“ durch `A-ABGELAUFEN` |
| [ADR-0221](../plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) Nr. 4 | belegt durch AS-8 bis AS-10 |
| [ADR-0221](../plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) Nr. 5 und Fitness Function | Nr. 5 ist Geltung ohne eigenes Verhalten; alle vier Zeilen der Fitness Function haben ihren Lauf |
| SPEC-080, „nennt Ausnahme und Slice“ | belegt: Jeder Fall `E08` bis `E16` hält die Meldung |
| SPEC-080, „gegen dieselben Regeln“ auf dem Doku-Weg | Eigener Fall allein für den Slice (`E10-DONE`); die übrigen Regeln laufen im selben Code davor, `E01` bis `E07` ohne die Option. Leeres Feld mit der Option selbst geprüft, Exit 2 |
| SPEC-111 `SOLID-EXC-01`, SPEC-054, SPEC-513 Anm. 6 Nr. 11 | belegt durch AS-1, AS-2 und AS-8 bis AS-10 |

Kein Satz ist ohne Beleg.

## Plan gegen Code

| Bereich | Ergebnis |
|---|---|
| Dateien aus §3 | geprüft, ohne Befund: Der Diff ändert genau sie, den Plan selbst und den Review-Bericht |
| Ausschlüsse aus §1 | geprüft, ohne Befund: `coverage-check`, Carveouts und `repo.mk` unberührt, kein Stempel für `make solid-check` |
| Kopf von `tools/repo/solid/ausnahmen.txt` | geprüft, ohne Befund: Bedeutung von `reviewIssue` und Reihenfolge vor dem Abschluss stimmen mit dem Verhalten überein; keine Ausnahme eingetragen |
| `harness/README.md`, `solid-check.md`, `docs-check.md`, `bauen-und-testen.md` | geprüft, ohne Befund: Form, Ordner, Exit, Option, Ablauf, Grenze und Träger der Fälle stimmen mit den Läufen überein; `make docs-check` prüft die Ausnahmen nicht, so steht es dort |
| Kopfkommentare der geänderten Skripte | geprüft, ohne Befund |
| Zusammenführung mit `main` (`5b98748bf`) | geprüft, ohne Befund: konfliktfrei; `main` ändert seit der Basis keinen Eingang der beiden neu gestempelten Sätze, und seine Ausnahmedatei ist ohne Eintrag |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Beleg nur als Aussage · Vorgabewert ohne dauerhaften Fall

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind belegt. Die Closure ist noch nicht erfüllt.

**Ausstehend für die Closure:**

1. Zweig mit Merge nach `main` bringen, nicht mit Rebase: §7 nennt `f4f080710` und `c54d6e266`, und ein Beleg nennt
   einen
   Commit auf dem Hauptzweig.
2. `make gates` auf dem zusammengeführten Stand; `main` hat seit der Basis Code und Stempel geändert.
3. Diesen Report unter `docs/reviews/` ablegen.
4. §6: Ausgang **entfallen**. Bis zum Bau entstand keine Ausnahme; die Datei ist auf `main` und im Zweig ohne Eintrag.
   Beim Merge noch einmal nachsehen.
5. §7: Closure-Notiz mit Review, Verifikation, Lauf auf `main` und Lerneintrag.
6. `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice`: `state.md` auf „verkörpert“ mit Zielort
   `tools/repo/solid-check.sh` (SPEC-080) und `· seit slice-727`. Ein neuer Beleg unter `evidence/` ist nicht nötig;
   es gab keinen weiteren Vorfall.
7. Häkchen in §2, danach reiner Move nach `done/` als eigener Commit. Die Paarungen bleiben bei der Wellen-Closure von
   `wave-019-pruefregeln-und-pruefwerkzeuge`.
