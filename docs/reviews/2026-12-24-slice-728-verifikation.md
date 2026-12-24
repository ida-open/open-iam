# Verifikations-Report: slice-728 — Abdeckungsziel der Persistenz auf 80 % stellen — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-728`, fester Stand `eeb128d1d`, Basis `84c9be087`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- `slice-728` §1 bis §8, Plan-Review vom selben Tag
- SPEC-294 Anm. 3, SPEC-537 Anm. 8, SPEC-538, SPEC-539, SPEC-542 Anm. 10 Nr. 7
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1,
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Logs des Implementers: `test`, `coverage-check`, `docs-check-host`, `gates`; Bericht und Gate-Nachweis im Arbeitsbaum

---

## Kritikalität

Beide Liefer-Punkte sind **unkritisch**: Ziel und Untergrenze sind Werte eines Prüfwerkzeugs, keine Zusage des
Lastenhefts. Eine Verletzung ließe die Abdeckung unbemerkt sinken, öffnet aber keine Berechtigung und verfälscht keine
Daten. Die DoD verlangt die roten Mutationen trotzdem; sie sind unten selbst gefahren.

## DoD

| Punkt | Stand | Beleg |
|---|---|---|
| Liefer-Punkt Ziel | erfüllt | SPEC-538 nennt 80 % je Modul ohne `ziele:`, `untergrenzen.txt` führt keine Zeile `ziele:`, der Pin `coverage-line-target` ist weg. CZ-1 und CZ-3 samt Mutationen selbst gefahren, Ergebnis wie im Plan |
| Liefer-Punkt Untergrenze | erfüllt | 80 in SPEC-539 und Konfiguration. Regel nachgerechnet: 84,9 % ergibt 80. CZ-2 selbst gefahren, beide Mutationen rot |
| Mutationen auf committetem Stand | erfüllt | Eigener Klon von `eeb128d1d`, fünf Mutationen, Tabelle unten |
| Läufe in der verlangten Reihenfolge | erfüllt | Alle nach dem Commit (10:57:37), Ende: `test` 10:58:12, `coverage-check` 10:58:43, `docs-check-host` 10:58:50, `gates` 11:02:21. Letzter Schritt in `gates`: `stempel-check` grün |
| `make coverage-fixtures` in `make gates` | erfüllt | `fixtures-coverage-check` aus gültigem Stempel übernommen, `PASS`. Konfiguration und Spezifikation sind kein Eingang dieses Satzes |
| Kein Stempel ungültig | erfüllt | `gates`: 53 von 53 Test-Einheiten übernommen, „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit genannt. Der Diff ändert nichts unter `stempel/` |
| Keine E2E | erfüllt | Kein Pfad des Diffs steht in der geschlossenen Liste nach SPEC-542 Anm. 10 Nr. 7 |
| Sensor-Beschreibung im selben Commit | erfüllt | `harness/sensors/coverage-check.md` §Ziele und Kopf in `eeb128d1d` geändert, Aussage stimmt mit dem Skript überein |
| Werte des Berichts in der Closure-Notiz | **ausstehend** | §7 ist leer; Werte unten |
| Review und Verifikation | teilweise, **ausstehend** | Code-Review läuft parallel und war nicht Eingang; dieser Report liegt noch nicht unter `docs/reviews/` |
| Closure-Notiz mit Lerneintrag und Ausgang des Triggers | **ausstehend** | §7 „Bei der Closure ausfüllen“ |
| Ausgang je Risiko aus §6 | **ausstehend** | beide „offen bis zur Closure“; Vorschlag unten |
| Drei Paarungen | **ausstehend** | Sache der Wellen-Closure |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Bericht und Gate-Nachweis

| Gegenstand | Ergebnis |
|---|---|
| `coverage-check.json`, 11:02:14 | `PASS`, 23 Module, 22 Einheiten, alle `PASS`. `blf-persistence-postgresql`: 3456 von 4068 Zeilen (84,9 %), `untergrenze` 80, `ziel` 80, `abstandZiel` 0.0, `regelUntergrenze` `null` |
| Gegenprobe | Eigene Auswertung derselben Messdateien im Klon ergibt eine bytegleiche Datei |
| Gate-Nachweis | nennt Commit `eeb128d1d` und dessen Tree `d522201bc`; der Hash des Arbeitsbaums stimmt, selbst nachgerechnet. Der Arbeitsbaum ist sauber |

## Selbst gefahren

`tools/repo/coverage-check.sh` und d-check direkt, in einem Klon außerhalb des Repos, danach gelöscht. Messdaten und
übersetzte Klassen stammen aus dem letzten `make test` im Arbeitsbaum.

| Zelle | Mutation | Ergebnis |
|---|---|---|
| — | keine | `coverage-check` Exit 0; d-check Exit 0, 5 Pins, 0 Befunde |
| CZ-1 | Zeile `ziele:` mit 75 | Exit 0, Bericht `ziel` 75, „Abstand zum Ziel 75 %“. d-check bleibt grün: Das ist die Restgrenze aus §6 |
| CZ-1 | Zeile `ziele:` mit 80 | Exit 2, „ist das Ziel aller Module und steht nicht in ziele“ |
| CZ-2 | Untergrenze 75 in der Konfiguration | d-check Exit 1, genau ein Befund: `pinsync-mismatch` an `coverage-line-floor`. `coverage-check` Exit 0 mit Hinweis auf 80 |
| CZ-2 | Untergrenze 85 in der Konfiguration | `coverage-check` Exit 1, „Zeilen 84.9 % unter der Untergrenze 85 %“; d-check meldet zugleich `pinsync-mismatch` |
| CZ-3 | `.d-check.yml` der Basis | d-check Exit 1, genau zwei Befunde: `pinsync-no-match` an `coverage-line-target`, je einer für Spezifikation und Konfiguration |

Nicht wiederholt: `make test`, `make gates`, `make coverage-fixtures`; kein E2E.

## Findings

Keine.

## Plan gegen Code

| Bereich | Ergebnis |
|---|---|
| Dateien aus §3 | geprüft, ohne Befund: Der Diff ändert genau die fünf genannten Dateien, alle acht Zeilen der Tabelle sind umgesetzt |
| SPEC-538, SPEC-539, SPEC-294 Anm. 3 | geprüft, ohne Befund: Wortlaut wie geplant, kein Widerspruch zu SPEC-537 Anm. 8 Nr. 5 bis 9; andere Untergrenzen unverändert |
| Historie der Spezifikation | geprüft, ohne Befund: eine Zeile, ohne Slice und ADR |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 | geprüft, ohne Befund: Untergrenze nach der Regel, beide Orte fortgeschrieben, ihr Pin bleibt; Anheben braucht keine ADR |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 | geprüft, ohne Befund: Der Abstand zum Ziel 80 % ist 0, gemessen allein an `make test` |
| [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) | geprüft, ohne Befund: Datei unverändert, Status im Index nachgezogen; Nr. 2 gilt weiter |
| Ausschlüsse aus §1 | geprüft, ohne Befund: JDBC-Ausnahmen, `coverage-check.sh`, Beispiele und Tests unberührt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind belegt. Die Closure ist noch nicht erfüllt.

**Vorschlag für die Ausgänge:**

| Gegenstand | Ausgang |
|---|---|
| §6, Risiko 1: Zeile `ziele:` ohne Pin | weiter offen, als Grenze benannt. Die Probe zu CZ-1 zeigt es: `ziele:` mit 75 lässt d-check und `coverage-check` grün. Träger sind das Review und der Satz in `harness/sensors/coverage-check.md` §Ziele, dass ein Eintrag ADR und Pin braucht. Kein Folge-Slice nötig, das Ziel ist keine Schwelle |
| §6, Risiko 2: Modul wächst ohne Tests | nicht eingetreten, weiter offen als gewollte Wirkung der Untergrenze. Nachgerechnet: 252 ungedeckte Zeilen mehr sind noch grün, ab 253 ist das Gate rot |
| Trigger 1 von [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) (80 % oder mehr) | eingetreten und vollzogen: Bericht mit 84,9 %, das Ziel aller Module gilt wieder. Nr. 1 ist ausgelaufen; Nr. 2 und Nr. 4 gelten weiter, die ADR bleibt `Accepted`, keine Folge-ADR |
| Trigger 2 derselben ADR (75 % nicht erreichbar) | gegenstandslos |

**Ausstehend für die Closure:**

1. §7 mit den Berichtswerten, dem Ausgang des Triggers und dem Lerneintrag; Ausgänge in §6, Häkchen in §2.
2. `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice`: Entscheidung aus §8 festhalten. Die Beobachtung gilt als
   verkörpert, ihre Prüfung sieht aber allein Ausnahmen von `make solid-check`, keinen eingetretenen Trigger einer ADR.
3. Code-Review und diesen Report unter `docs/reviews/` ablegen.
4. `make gates` auf dem Stand, der nach `main` geht. Ändert `main` vorher Code von `blf-persistence-postgresql`, die
   Werte in §7 aus dem neuen Bericht nehmen.
5. Reiner Move nach `done/` als eigener Commit.
