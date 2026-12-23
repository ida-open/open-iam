# Review-Report: slice-614 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-614` @ `cebd58301`, Diff gegen `main` @ `3d4226dff` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-614 (§1 bis §7), Code-Review vom selben Tag samt Fix-Nachweis zu F-1
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  Beschreibung und Boundary (Regeln)
- SPEC-238 Nr. 1, SPEC-186 Nr. 5, SPEC-460 Nr. 1 und 5, SPEC-461, SPEC-462, SPEC-401 Nr. 1 e), SPEC-041 d),
  SPEC-513 Anm. 6, SPEC-542 Anm. 10, `PSEUDO-E2E-005`
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
- Lauf- und Mutationsprotokolle des Implementers, Closure-Entwurf des Planners (`entwurf.md`, `teilB.patch`)

---

## DoD-Punkte

Beide Liefer-Punkte sind sicherheitskritisch: Eine unzulässige Verwendung legt Teile des Klartexts oder des Pseudonyms
in einem berechneten Attribut oder einem Befehl offen. Sie brauchen deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Regeln | bestätigt | `RuleChecker` prüft jeden Aufruf in `validateProtectedArguments` und jedes Ergebnis in `resultType`; beide Stellen einer Regel laufen darüber. R1 bis R8, K1, K2 vergleichen Code und ganze Meldung; sie nennt kein Literal |
| Prozessausdrücke | bestätigt | Felder und `properties.*` laufen über `resultType`, Code `PROCESS_DEFINITION_INVALID`; P1 bis P4. Andere Schritte der gelesenen Sprache führen keinen Ausdruck; `EMIT_EVENT` hat nach SPEC-462 keinen |
| Satztabelle | bestätigt bis auf V-1 | siehe „Satztabelle“ |
| `@spec` und Matrix | bestätigt | jeder neue Fall trägt Tags; `make spec-abdeckung` Exit 0, 0 Befunde, die Matrix daraus ist `cebd58301` |
| `make stempel-check` | bestätigt | Protokolle von `make stempel-check` und `make gates` nennen keine Einheit mit ungültigem Stempel; die Stempel der Integrations- und Generator-Einheiten sind gleich denen auf `main` |
| E2E bei Auslöser | bestätigt, kein Lauf | siehe „E2E“ |
| `make gates` | bestätigt | Exit 0 auf `cebd58301`, sauberer Arbeitsbaum |
| Review | bestätigt | Bericht liegt vor, kein HIGH oder MEDIUM, F-1 behoben |
| Closure-Notiz, Register, Risiken | ausstehend | Entwurf geprüft: V-2 bis V-5 |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

## Satztabelle

Jede Zeile hat einen Fall oder eine Ausnahme mit Träger. Gelesen sind die Pläne der Träger:

| Gegenstand | Träger | Nennt er ihn? |
|---|---|---|
| Vergleich, `EVALUATION_ERROR`, Ausfall, Vorschau, Formen `T1` | slice-615 | ja, V1 bis V9, W1 bis W4, S1, C1 |
| Pfade im Wert eines berechneten Attributs | slice-615 | ja, U1 bis U4 |
| Pfade im `when` von `DECIDE` und in Befehlsfeldern | slice-635 | ja, T1 und T2; Tabelle und §1 von slice-614 nennen dafür slice-615 (V-1) |
| Formen je Wert, `PDS-CT-07` | slice-630, slice-631 | ja |
| Ausfall im Prozesskern; Start und a-check; frühere Version | slice-633; slice-634; slice-635 | ja |
| `PSEUDO-E2E-005`, `-011`, `-014`, `-023` | slice-636 | ja |
| `REJECT`; Parameter von `INVOKE_ACTIVITY`; `result` | slice-302; slice-297; slice-312 | ja, seit `ca42d973d` |
| Wirkung `REQUEST_ACTION` | slice-303 | nur die Ausgabe, nicht das `when` (V-1) |

Fitness Function: Alle Zeilen der drei fachlichen ADRs aus dem Eingangs-Kontext stehen in der Tabelle, die von
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) je mit Träger.
Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Rote Belege

Die Übersichten führen 34 und danach 4 Mutationen, alle mit Exit 1. Kein Protokoll enthält einen Übersetzungsfehler. Die
mutierten Dateien `RuleChecker.kt`, `RuleStands.kt` und `RulePackageCatalog.kt` sind auf `cebd58301` byte-gleich mit dem
Ausgangsstand der Mutationen; die Belege gelten also für den Endstand.

Gegen ihre Zelle gelesen sind 14 Diffs, bei sechs davon auch der fehlgeschlagene Fall im Protokoll:
`R3-beide-geschuetzt`, `R5-ohne-in`, `R5-ohne-dateDiff`, `R6-ohne-if`, `R7-Ergebnis-ungeprueft`,
`R8-Sperre-nur-lesend`, `P1-Felder-ungeprueft`, `P2-nur-CREATE`, `P3-Ziel-wie-Lesung`, `Art-nur-TOKENIZED`,
`K1-Uebergabe-ungeprueft`, `K1-Aktivierung-ungeprueft`, `K2-Laden-ungeprueft`, `K2-mit-Abweisungsereignis`. Jede ändert
die Stelle, die ihre Zelle hält. Wiederholt ist keine.

`make process-proof-check` war vor dem Fortschreiben der Sollform mit 24 Befunden rot, alle an `RuleChecker`. Danach
ist die Zahl der geprüften Formen dieselbe wie im Lauf davor (3562), Befunde 0.

## F-1

Behoben. Der Fall „die Einheit von dateAdd und dateDiff nimmt den geschuetzten Wert nicht“ prüft beide Operationen für
beide Arten, in Bedingung und berechnetem Attribut, mit Pfad `.args[2]`. Ein gewöhnliches Attribut an derselben Stelle
ergibt eine andere Meldung; der Fall unterscheidet also beide Gründe. Das KDoc nennt `dateAdd` und `dateDiff` unter
`ownCase`, und „jede Argumentstelle“ in `harness/sensors/test.md` stimmt jetzt.

## Läufe

| Target | Stand | Exit | Deckung bis `cebd58301` |
|---|---|---|---|
| `make test` | `8da526ae6` | 0 | danach nur `docs/`, `spec/`, `stempel/`, kein Eingang nach SPEC-513 Anm. 6 Satz 3 |
| `make process-proof-check` | `ca42d973d` | 0 | danach nur die Matrix |
| `make contract-test` | `ca42d973d` | 0 | danach nur die Matrix; 598 Fälle `PASS` |
| `make spec-abdeckung`, `make stempel-check` | `ca42d973d` | 0 | die Matrix daraus ist der einzige Unterschied |
| `make gates` | `cebd58301` | 0 | Endstand; fährt Test, Prozessnachweis und Vertragsfälle mit |

Die Begründung trägt. Unabhängig davon übernimmt `make gates` auf `cebd58301` die Stempel von `blf-rules`,
`blf-catalog` und `blf-engine` mit gleichem Hash. Der Merge vom 23.12. brachte Änderungen an der Spezifikation; keine
berührt die Zulässigkeit nach SPEC-238 Nr. 1.

**Übersprungene Fälle:** In `blf` und `iam` gibt es weder abgeschaltete Tests noch Annahmen. Die einzige Annahme steht
in `DateiSecretProviderTest` und lag vor dem Slice; ob sie griff, zeigen die Protokolle nicht.

## E2E

Kein Lauf nötig (SPEC-542 Anm. 10 Nr. 6 b) und Nr. 7). Der Diff gegen `main` ändert keine Datei unter
`referenzanwendung/` oder `referenzanwendung-typen/`, keine des Rahmens und kein Skript eines E2E-Targets. Unter
`tools/repo/` ändert er allein `process-proof/`; die E2E-Skripte rufen es nicht.

## Findings

Schema: §Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill. Alle betreffen Plan oder Closure-Text, keines den Code.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Träger ungenau: Pfade im `when` von `DECIDE` und in Befehlsfeldern gibt slice-635 frei, §1 und die erste Zeile der Satztabelle nennen allein slice-615. Die Zeile zu SPEC-461 nennt für das `when` von `REJECT` und `REQUEST_ACTION` keinen Träger; slice-303 nennt nur die Ausgabe, die nach SPEC-461 Nr. 1 eine Konstante ist | `.claude/agents/planner.md`, Satztabelle | Plan slice-614 §1, §3; slice-303 §2 · `Ausgabe, die den Wert` | nein — Lesen der Trägerpläne | Träger-Zeile ungenau |
| V-2 | LOW | Der Ausgang des zweiten Risikos sagt, außer den neuen Fällen verwendeten allein zwei Pakete solche Attribute. In `blf-rules` tun es auch `RuleCheckerRelationspfadTest` (Lesen über Pfad, Abweisung erwartet) und `ObjectCommandCheckTest` (Ziel eines Literals) | `AGENTS.md` §3.7 | `teilB.patch` · `weiterhin allein diese beiden Pakete` | ja — Suche nach `Pseudonymization.` | Aussage über den Bestand zu weit |
| V-3 | LOW | Die Tabelle „Läufe an der Closure, nach dem Einarbeiten von `main`“ träfe für `make test` nicht zu: Er lief auf `8da526ae6`, vor dem letzten Merge. Es fehlt der Satz, was sich bis `cebd58301` ändert | `AGENTS.md` §6 | `teilB.patch` · `Läufe an der Closure` | ja — `git diff --name-only` | Lauf-Beleg ohne Stand |
| V-4 | LOW | §7 verschweigt, dass fünf Zeilen der Satztabelle und eine Abgrenzung erst nach dem Start entstanden (`ca42d973d`), darunter beide Zeilen zu [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md). Die DoD verlangt die Tabelle vor `in-progress` | DoD, Satztabelle | `teilB.patch` · `Was ging anders als geplant` | ja — `git show ca42d973d` | Satztabelle nachgetragen |
| V-5 | LOW | Das Feld `liegt in` führt die Sektion außerhalb der Backticks; §7 des Plans verlangt sie innerhalb | Plan §7, Kopf | `teilB.patch` · ``liegt in `harness/sensors/test.md` §Testbindung`` | nein | Form des Herkunfts-Ankers |
| V-6 | INFO | Die Reihenfolge im Entwurf endet mit dem Merge. §5 verlangt `make gates` grün auf `main`; der Lauf auf dem Merge-Stand fehlt als Schritt | Plan §5 | `entwurf.md` · Schritt 6 | ja — `make gates` | Schritt der Closure fehlt |

## Closure-Entwurf: Einbau

`teilB.patch` passt auf `cebd58301`. `teilA.patch` ist mit `ca42d973d` eingespielt und entfällt als Schritt. Mit diesen
Änderungen ist nach dem Einbau nichts mehr nachzubessern:

1. **V-1:** In §1 „slice-615, im `when` von `DECIDE` und in Befehlsfeldern slice-635“; ebenso in der ersten Zeile der
   Satztabelle und in §7 bei F-2. Zeile SPEC-461 ergänzen: „`when` von `REJECT`: slice-302, von `REQUEST_ACTION`:
   slice-303“. In slice-303 §2 „auch ein `when`, das den Wert eines pseudonymisierten Attributs unzulässig verwendet“.
2. **V-2:** „Außer den neuen Fällen und zwei Testklassen in `blf-rules` (`RuleCheckerRelationspfadTest` mit erwarteter
   Abweisung, `ObjectCommandCheckTest` als Ziel eines Literals) verwenden allein diese beiden Pakete …“.
3. **V-3:** Tabelle mit den Ständen aus „Läufe“ füllen, Überschrift ohne „nach dem Einarbeiten von `main`“, dazu: „Von
   `8da526ae6` bis `cebd58301` ändern sich nur Dokumente, Spezifikation und Stempel; `make gates` lief auf dem
   Endstand.“
4. **V-4:** Satz unter „Was ging anders als geplant“, etwa: „Die Satztabelle war beim Start unvollständig; die Zeilen
   zur Fitness Function der Prozessübergänge, SPEC-460 Nr. 1, Positivliste und Laufzeit sind vor der
   Verifikation nachgetragen.“
5. **V-5:** ``liegt in `harness/sensors/test.md §Testbindung pseudonymisierter Attribute in Ausdrücken` `` auf einer
   Zeile.
6. **V-6:** Nach dem Merge `make gates` auf `main`, dann erst Push.

Nur Form: Im Beleg zu „Kommentar gegen Code“ steht „und“ allein auf einer Zeile. Alles Übrige im Entwurf stimmt mit
Code, Läufen und Trägern überein, auch die drei Ausgänge der Risiken (V6, C1 und P2 stehen in den Plänen) und der
Lerneintrag: Der Test vergleicht seine Einordnung mit `RulePackageReader.OPERATIONS`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-rules` gegen SPEC-238 Nr. 1, SPEC-186 Nr. 5, SPEC-460, SPEC-401 Nr. 1 e) | geprüft, ohne Befund |
| `blf-catalog`, `blf-engine`: Übergabe, Aktivierung, Laden nach SPEC-041 d) | geprüft, ohne Befund |
| Boundary (Regeln) von [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Abweisung und aktiver Stand belegt; das reproduzierbare Ergebnis des ersten Pakets tragen slice-615 und slice-636 |
| Plan gegen Diff | jede geänderte Datei steht in §3 oder ist ein Trägerplan; keine Datei aus §3 fehlt |
| `docs/user/regelpakete.md`, `harness/sensors/` | geprüft, ohne Befund |

Grenze dieses Laufs: kein eigener Lauf von Tests, Gates oder Mutationen außer `make docs-check-host`; geprüft sind die
Protokolle, Hashes und Diffs.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 5 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Träger-Zeile ungenau · Aussage über den Bestand zu weit · Lauf-Beleg ohne Stand ·
Satztabelle nachgetragen · Form des Herkunfts-Ankers · Schritt der Closure fehlt

## Verdikt

**Abschlussreif:** ja. Die Liefer-Punkte sind erfüllt, der Code bleibt, wie er ist. V-1 bis V-5 behebt der Planner im
Closure-Commit; eine Nachverifikation braucht es dafür nicht, solange nur Dokumente geändert werden.
