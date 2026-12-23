# Review-Report: slice-701 Doku-Weg am Ende eines Agentenlaufs — 2026-12-23

**Review-Art:** Code (Diff gegen Plan, Spezifikation und Hard Rules)

**Gegenstand:** `8a734a333..4da3f2ec6`, Zweig slice-701

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** Plan von slice-701, SPEC-054 „Stufen vor dem Release“,
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
`AGENTS.md` §3, der ganze Diff.

**Vorgehen:** Beide Hooks, `doku-weg.sh` und `record-gates.sh` gelesen und mit eigenen Fällen in einem Wegwerf-Repo
gefahren, mit einem Stellvertreter für `make` und ohne Remote. `make pre-push-probe` und `make gates` habe ich nicht
wiederholt; ihre Läufe auf `8898d06d5` und die 33 roten Mutationen sind Belege des Implementers. Die Übersicht der
Mutationen habe ich gelesen, nicht nachgefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Steht in der git-Konfiguration `diff.ignoreSubmodules=all`, nennt `git diff` einen neuen Gitlink nicht. Ein Commit mit Gitlink unter `src/` und danach ein Doku-Commit gehen dann am Laufende und beim Push durch. Dateiinhalt geht so nicht durch, und das Repo führt keinen Gitlink. Beim Push bestand die Lücke schon vorher. | SPEC-054: kein Gitlink seit der Basis | `tools/repo/doku-weg.sh`, beide Aufrufe von `git diff` | ja, eigener Fall | Einstellung des Aufrufers verdeckt eine Änderung |
| F-2 | LOW | Löscht oder verschiebt jemand eine Datei ohne `git rm` oder `git mv`, fährt `make gates` und committet genau diesen Stand, weist der Push ihn ab, obwohl der geprüfte Inhalt gleich HEAD ist. Die Meldung sagt das Gegenteil: „der Nachweis deckt einen Inhalt, den HEAD nicht traegt“. Mit einem weiteren Doku-Commit geht derselbe Stand durch. Zu streng, nicht zu locker; so war es schon vorher. | Plan §1: Beim Push zählt der geprüfte Inhalt, auch wenn er noch nicht committet war | `.githooks/pre-push`, `doku_weg`, drittes Argument `0` | ja, eigener Fall | Zwei Fassungen desselben Inhalts ungleich behandelt |

Kein Befund blockiert.

## Vorschlag je Befund

**F-1:** In `modus_grund` und `basis_versuch` jeweils `git diff --ignore-submodules=none …`; dazu S3c ein zweites Mal
mit `git config diff.ignoreSubmodules all`. Eine Zeile je Aufruf, am besten noch hier.

**F-2:** Beim geprüften Inhalt `leer_ok=1`. Der Arbeitsbaum ist an dieser Stelle sauber und HEAD gleich dem geprüften
Tree, auch in den Modi; `make docs-check-host` läuft trotzdem. Der bestehende Fall zum leeren Unterschied, der
Kopfkommentar und der dann unbenutzte Parameter ziehen mit. Bleibt es beim Abweisen, genügt eine zutreffende Meldung:

> seit dem geprueften Inhalt hat sich nichts geaendert, doch der Hash weicht ab (etwa eine beim Lauf nur im
> Arbeitsbaum geloeschte Datei).

## Antworten

1. **Code ohne Lauf:** Über den Doku-Weg geht keiner durch. Nicht committeter Code hält das Laufende nicht auf; das
   sagt SPEC-054 so, und der Push verlangt einen sauberen Baum.
2. **Dieselbe Regel:** ja. Beide Hooks binden `doku-weg.sh` ein, keiner führt eine eigene Fassung. Verschieden sind
   nur die Basen und der leere Unterschied, wie SPEC-054 und der Plan es vorsehen (siehe F-2).
3. **Datei fehlt oder git scheitert:** Fehlende Datei und Syntaxfehler enden am Laufende mit Exit 2, der Push weist ab.
   Eine leere Datei, ein leerer oder unlesbarer Tree und ein scheiterndes `git diff` blockieren an beiden Stellen.
4. **`record-gates.sh`:** Der Tree entspricht dem späteren Commit, auch in einem Worktree und mit geteiltem Index. Der
   Index bleibt im Worktree Byte für Byte gleich.
5. **Punkt 1, sauberer Baum ohne Nachweis und ohne `origin/main`:** in Ordnung und richtig. SPEC-054 lässt ohne
   Nachweis allein den Stand von main gelten; bisher ging dort auch committeter Code frei. Der Schleifen-Schutz bleibt.
6. **Punkt 2, reiner Moduswechsel:** in Ordnung. Am Laufende trägt ihn der gleiche Hash wie bisher, der Push weist ab.
   Mit einem weiteren Doku-Commit blockiert auch das Laufende.
7. **Punkt 3, nur im Arbeitsbaum gelöschte Datei:** sicher, aber unnötig streng, siehe F-2.
8. **Punkt 4, Locale der Probe:** in Ordnung. Sie gilt allein der Probe; die Hooks lesen keine Meldung von git.

## Negativbefunde

- `AGENTS.md` §3.6: Die Lockerung am Laufende steht in SPEC-054 und ist vom Operator freigegeben; der Plan begründet,
  warum es keine eigene ADR braucht. Eine Schwelle ändert sich nicht.
- Strenger Modus: Der Doku-Weg gilt dort nicht, auch nicht ohne Nachweis (S7).
- Scheitert der Hash, ist der alte Tree weg, und es entsteht kein neuer (T3).
- Texte in `AGENTS.md`, `harness/README.md`, `implement-slice.md` und `close-welle.md` stimmen mit den Hooks überein;
  `make gates` bleibt an der Closure einer Welle eigenes Kriterium.
- Umfang: Der Diff ändert allein die Dateien aus §3 des Plans und den Plan selbst.

## Verdikt

**Annehmbar: ja, ohne Auflage.** Beide Befunde sind klein und in derselben Runde behebbar; eine Nachschau braucht es
dafür nicht, die Probe belegt sie.
