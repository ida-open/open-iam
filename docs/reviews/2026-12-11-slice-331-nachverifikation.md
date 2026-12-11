# Nachverifikation zu slice-331 — 2026-12-11

**Review-Art:** Gezielte Nachverifikation gegen Definition of Done und die Befunde V-1 bis V-3 der ersten Verifikation
(Modul 11). Einzige Nachschau vor der Closure; keine neue Satz-für-Satz-Prüfung der Satztabelle.

**Gegenstand:** `slice-331`, Zweig `slice-331`, Commits `d8d730d5c` bis `90e429e03`; verifizierter Stand `90e429e03`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

> **Zitier-Form.** Dieser Report friert ein: Kennung statt Adresse (`slice-<Kennung>`, `make <target>`), eine
> Baseline-Stelle als Tag und Pfad in Inline-Code.

**Eingangs-Kontext:** Verifikation vom 2026-12-11 (Datei `2026-12-11-slice-331-verifikation.md` in diesem
Verzeichnis), slice-331 §3 (Matrix, Satztabelle, Proben P1 bis P9, Mutationen G8 bis G27) und §6, slice-391 §1 und
§3 (E6 bis E8, K12 bis K14), Zeile `wave-005-iam` der Roadmap, Diff `f0d73f4e6..90e429e03`.

---

## Eigene Läufe

| Nr. | Lauf | Stand | Ergebnis |
|---|---|---|---|
| N1 | `make gates` unter `systemd-run --user --scope -p MemoryMax=12G` | `90e429e03` | Exit 0; `contract-test` 556 Fälle `PASS`; `solid-check` 0 Befunde; `coverage-check` 22 Module, 0 unter der Untergrenze, `blf-policy` 95.6 % (1155 von 1208), Zweige 83.4 %, Hinweis auf 95; `stempel-check` gültig; `git status` danach leer, `gates-passed.head` = `90e429e03` |
| N2 | `git diff --name-only f0d73f4e6 HEAD` | `90e429e03` | fünf Testquellen unter `blf-policy/src/test/`, drei Markdown-Dateien (Plan slice-331, Plan slice-391, Verifikation), sechs Dateien unter `stempel/` |

Mutationsproben liefen in dieser Runde nicht (Auftrag: nur lesend und `make gates`); G8 ist aus dem Aufbau von V12
nachvollzogen, nicht neu gefahren.

## Beleg der Durchstiche

Der Beleg ist der Lauf auf `f0d73f4e6` (434, 13, 1 Fall, je Exit 0), bestätigt in der ersten Verifikation. Seitdem
ändern sich allein Testquellen von `blf-policy`, Markdown und `stempel/` (N2); keine Quelle der Referenzanwendung
liest diese Testquellen. Nach AGENTS.md §6 trägt der Beleg fort; §3 des Plans nennt die Dateien. Kein Neulauf.

## Ausgänge der Befunde der ersten Verifikation

| Befund | Ausgang | Beleg |
|---|---|---|
| V-1 (MEDIUM) | geschlossen | Probe P5a und P5b in §3 (Satzzeilen S106, S107), Träger slice-391 Zelle E6 mit Mutation K12 und Ausgang der Bedrohung „offen“ an [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) in dessen §1. `GuardFixture` legt Identitäten, Dokument und Einheit in der Sicht an, soweit der Stand sie nicht führt; damit hält kein Fall mehr das Ist von P5 fest (zuvor fehlte in fast jedem Fall eine bestehende Referenz). Kein Fall erwartet `Allow` bei fehlender bestehender Referenz. |
| V-2 (MEDIUM) | geschlossen | V12 in `GuardPreviewTest`: Weg in beiden Sichten, ruhende Beziehung daneben, `all` (5, 5), `withoutDormant` (1, 5), erwartet `OWN_ADVANTAGE_REJECTED`. Vergleicht `check` allein die Sicht mit allen, ist dort nichts geändert und das Ergebnis `Allow`; der Fall wird rot. §3 führt G8 mit „Runde 5 rot: V12, A18“. Der DoD-Punkt Mutationsproben ist damit für diese Stelle belegt. |
| V-3 (LOW) | geschlossen | `RightsRelevanceTest` T1 (`mutationModel`: Wege, Wege der Ziele, `resource.*`, `subject.*`, `target.*`, ohne `call.*`; ohne Modell; fremder Mandant) und T2 (`activeReadReferences`: `resource.*`, ohne Modell, fremder Mandant), Mutationen G22 bis G27 rot. Der Rest (`subject.*` und `target.*` in `activeReadReferences`) ist Probe P8 mit Träger slice-391 E7, K13. T2 prüft allein den Eintrag `document` und schreibt das Fehlen der übrigen Typen nicht fest. |

**Wiederkehrende Klasse „Teilsatz einer Zusage ohne Zelle“.** §3 trägt die verlangte Satztabelle mit Ausgang je
Zeile (Zelle, Probe, Ausnahme, Grund). Stichproben an den Stellen der Befunde (S4, S33, S41, S106, S107, S128) lösen
auf eine Zelle mit Fall oder eine Probe mit Träger auf. Die Klasse ist abgedeckt.

## P6 und P7 an `wave-005-iam`

Verkürzen und Verlängern einer Zuweisung weist der Wächter in der Verarbeitung mit `POLICY_UNAVAILABLE` ab (P6, P7).
Das ist geschlossen statt offen; kein Vorteil geht durch. §3 führt beide als Ausnahme der Zuweisungsdeltas (S84, S87),
§6 nennt den Träger `wave-005-iam`. Die Zeile der Roadmap trägt „`IdentityPort.create` und die übrigen Wege aus
`SPEC-386` Nr. 2 außerhalb von `ObjectCommandPort`“ mit Trigger; „Beenden oder Verkürzen durch eine Person“ und die
Rollenänderung gehören zu diesen Wegen. Plausibel. Kein Fall in `blf-policy` erwartet `POLICY_UNAVAILABLE` für ein
Zuweisungsdelta; die Abweisung ist nicht festgeschrieben.

## Festgeschriebenes Fehlverhalten

Geprüft gegen slice-391 E1 bis E8 und B1 bis B8: Kein Fall erwartet `ClassCastException`, `Allow` bei fehlender
bestehender Referenz, `POLICY_UNAVAILABLE` für `add` oder ein Zuweisungsdelta, eine leere Abbildung von
`activeReadReferences` für `subject.*`, oder das Fehlen eines Kandidaten an einem über eine neue Beziehung erreichten
Objekt (V14 prüft allein den Kandidaten des geänderten Objekts). Die einzige erwartete `POLICY_UNAVAILABLE` ist V2
(`MissingInput`, `SPEC-388` Nr. 1 d)). Kein Fall wird rot, wenn slice-391 korrigiert.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Wächter, Vergleich, Vorschau im Wächter | erfüllt | unverändert aus der ersten Verifikation; N1 grün |
| Untergrenze | erfüllt auf `90e429e03` | `blf-policy 90` in `untergrenzen.txt` und `SPEC-539`; Hinweis auf 95 ist für die Closure angesagt (Auftrag), kein Befund |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt | neue Fälle tragen je eine `SPEC-*`-Stelle im KDoc |
| Mutationsproben | erfüllt | V-2 geschlossen; G8 bis G27 in §3, M13, M28, R6, R9 mit Ausgang |
| Reiner Test-Slice | erfüllt bis zur Closure | N2: seit `f0d73f4e6` kein Hauptcode |
| `make gates` grün; Durchstiche | erfüllt | N1; Beleg oben |
| Closure-Notiz, Register, Ausgänge der Risiken | offen | Closure-Pflichten, Auflagen unten |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NV-1 | LOW | Die Zeile `wave-005-iam` nennt Verkürzen und Verlängern einer Zuweisung in der Verarbeitung nicht wörtlich; der Träger ergibt sich aus „übrige Wege aus `SPEC-386` Nr. 2“. Die Abweisung ist geschlossen; keine Auflage. | slice-331 §6 | Roadmap · Zeile `wave-005-iam` | ja — Lesen | Träger nur mittelbar benannt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

**DoD erfüllt bis auf die Closure-Pflichten; Merge-blockierend: nein.** V-1 bis V-3 haben je einen Ausgang, kein Fall
schreibt ein Verhalten fest, das slice-391 korrigiert, `make gates` ist auf `90e429e03` grün, und der Beleg der
Durchstiche auf `f0d73f4e6` trägt fort.

**Auflagen an die Closure** (aus der ersten Verifikation, A-1 bis A-3 und A-5 sind erledigt):

- **A-4** — Untergrenze `blf-policy` auf 95 in `untergrenzen.txt` und `SPEC-539` gleich, mit Historienzeile; danach
  `make gates` auf dem Closure-Stand. Diese Änderung trifft eine Datei außerhalb der Ausnahmen; der Durchstich-Beleg
  gilt nur fort, wenn die Durchstiche sie nicht lesen (`tools/repo/coverage/untergrenzen.txt` liest allein
  `coverage-check`) — §3 nennt das. §7 trägt den Beleg „reiner Test-Slice“ mit `git diff --stat` vom Start- bis zum
  Closure-Commit.
- **A-6** — §6 jedes Risiko mit Ausgang; Beobachtungs-Register fortgeschrieben; Finding-Klassen von Review, Nachschau
  und beiden Verifikationen im Lerneintrag.
- Merge nach `main` ohne Rebase, damit `f0d73f4e6` und die Probenstände in §3 auflösen (AGENTS.md §6).

**Übergabe:** an den Planner zur Closure.
