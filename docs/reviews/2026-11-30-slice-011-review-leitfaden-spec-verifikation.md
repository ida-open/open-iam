# Verifikationsbericht: slice-011-review-leitfaden-spec — 2026-11-30

**Rolle:** Verifier (DoD- und Entscheidungs-Konformität, Plan gegen Diff). Kein Review.

**Gegenstand:** `git diff 1ada46b..HEAD`, Stand `accbfb4`, Arbeitsbaum sauber.

**Eingang:** Slice-Plan, beide Review-Berichte vom 2026-11-29, `AGENTS.md`, `harness/conventions.md` samt MR-005,
Baseline `v7.0.0` Module 5, 6, 10, 11. Sensor-Belege des Implementers liegen im Repo nicht vor; `make gates` ist
selbst gefahren.

**Freigaben:** Laut Auftraggeber dieses Laufs hat der Nutzer MR-005, die Änderungen an `slice-012` bis `slice-017` und
`wave-009-spec-review` und die neue Version des Leitfadens freigegeben (2026-11-29/30, im Gespräch). Im Repo ist allein
die Freigabe der neuen Version vermerkt (Slice-Plan §6).

## Definition of Done

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| 1 Eingang, drei Prüffragen, neue Version | bestätigt | `.harness/skills/reviewer.md`: Kopf „Version: 2“; Abschnitt „Spec-Review“, Blöcke „Eingang statt Diff“ und „Drei Prüffragen“. Frage 1 und 3 reichen weiter als DoD und `wave-009-spec-review` §1 (auch Widerspruch innerhalb eines Dokuments, Stand statt Zielbild). |
| 2 Ende des Spec-Reviews | bestätigt, mit Abweichung | Block „Ende“ Nr. 1, 3, 4, 6. Abweichung: Nr. 4 lässt die Nachschau auch „die im Slice geänderten Stellen“ prüfen; DoD und Welle §6 sagen „allein der behobenen Stellen“ (N-3, offen). |
| 3 `make gates` grün | bestätigt | selbst gefahren, Exit 0, d-check 0 Befunde. Das Gate liest `.harness/**` nicht: Der Leitfaden selbst ist von keinem Sensor geprüft. |
| 4 Review, Report unter `docs/reviews/` | bestätigt, mit Lücke | Bericht und Nachschau liegen vor, mit Negativbefunden. Lücken unten (V-1, V-2). Die Trennung der Kontexte ist aus den Artefakten nicht nachweisbar. |
| 5 Doku-Update `docs/user/` | gegenstandslos | `docs/user/` und `spec/` sind nicht im Diff; kein beschriebenes Verhalten berührt. In §7 zu notieren. |
| 6 Closure-Notiz mit Lerneintrag | nicht erfüllt | §7: alle sechs Zeilen „offen bis zur Closure“. |
| 7 Beobachtungs-Register | nicht erfüllt | `observations/` führt allein `BEO-ALL/urheberregeln-oeffnen-ketten` mit Beleg `slice-002`. |
| 8 Risiken mit Ausgang | nicht erfüllt | Risiko 1: entfallen. Risiko 2: „bei Closure“. |
| 9 Drei Paarungen | nicht fällig | Repo mit Wellen: Träger ist die Welle-Closure. |

## Plan §3 gegen den Diff

| Datei | In §3 | Stand |
|---|---|---|
| `.harness/skills/reviewer.md` | ja | allein Versionszeile und neuer Abschnitt; die Code-Prüfregeln sind unverändert (§1 eingehalten) |
| `wave-009-spec-review`, `slice-012` bis `slice-017` | ja | wie beschrieben; die ergänzte Closure-Entscheidung über den Abschnitt nennt §3 nicht als Grund |
| `harness/conventions.md`, `harness/conventions/MR-005-spec-review.md` | **nein** | im Diff, im Plan nicht geführt |
| Slice-Plan, Roadmap, Verschiebungen | Lifecycle | Moves rein (`AGENTS.md` §3.3), Ruhe-Marker entfernt |
| zwei Berichte unter `docs/reviews/` | DoD 4 | — |

§1 im Übrigen eingehalten: `spec/`, `AGENTS.md` und `.harness/baseline/` sind unverändert. Die Rückführung aus §4
(„Änderung außerhalb des Leitfadens, nicht freigegeben“) greift nach der Angabe zu den Freigaben nicht. Die erste
Rückführung aus §4 („mehr als die beiden Punkte aus §2“) ist zu beantworten: Der Leitfaden trägt zusätzlich eine
Klassifikation mit Ausnahmen (Folge aus F-2, F-3, F-9, N-1).

## Befunde der Verifikation

- **V-1 — MR-005 ist ungeprüft.** Beide Berichte nennen als Gegenstand weder `harness/conventions.md` noch MR-005. F-14
  bis F-16 hat die Nachschau ausdrücklich nicht geprüft.
- **V-2 — die Behebung von N-1 ist von keinem Reviewer bestätigt.** Das Verdikt der Nachschau lautet
  „merge-blockierend“ allein wegen N-1. Die Begründung „Nachschau nur bei offenem HIGH“ stammt aus dem Abschnitt
  Spec-Review Nr. 5; er regelt Spec-Reviews, die Berichte dieses Slice sind Code-Reviews. Textprüfung des Verifiers:
  Der Wortlaut sagt jetzt für jede der drei Ausnahmen, ob die HIGH-Kriterien vorgehen; die in N-1 genannte
  Mehrdeutigkeit besteht nicht mehr.
- **V-3 — MR-005 und Leitfaden enden verschieden.** MR-005 löst sich auf, sobald die Welle in `done/` liegt. Der
  Leitfaden lässt die Closure-Notiz der Welle entscheiden, ob der Abschnitt bleibt. Bleibt er, besteht die Abweichung
  ohne Adaptions-Eintrag.
- **V-4 — Spannung zu `modul-10-review-harness.md` §Finding-Kategorien (für den Architect).** Die Baseline nimmt allein
  aus, was eine aktive ADR beim Namen annimmt, und hält jeden Sicherheits-Verstoß als HIGH. Der Leitfaden zählt auch
  einen Gegenstand eines Slice in `open/` außerhalb der Welle nur als INFO, selbst wenn eine Schutzwirkung still
  ausfällt. MR-005 ersetzt allein §Drei Review-Arten und deckt das nicht.
- **V-5 — Befund außerhalb des Gebiets gegen Welle-Closure.** Ein solches HIGH blockiert den laufenden Slice nicht;
  liegt der zuständige in `done/`, geht es an einen Slice in `open/`. Die Welle verlangt „kein Bericht führt ein offenes
  HIGH“. Wie beides zusammen erfüllt wird, ist nicht gesagt.
- **V-6 — Kleinigkeit.** Eine Zeile des neuen Abschnitts hat 121 Zeichen (Grenze 120; `.harness/**` liegt außerhalb
  des Gates).

Aus den Reviews bleiben offen: F-10 und N-2 bis N-5 (LOW), N-6 (INFO; durch die Angabe zu den Freigaben beantwortet,
im Repo nicht vermerkt). F-14 ist durch MR-005 adressiert (Rest V-3), F-15 durch Anker und Closure-Punkt der Welle,
F-16 durch Block „Ende“ Nr. 4.

Übrige Konformität: `AGENTS.md` §3.3 und §3.7 ohne Befund; Commit-Messages tragen eine Kennung; MR-005 führt alle
Pflichtfelder und steht im Index; keine ADR berührt, keine Gate-Schwelle geändert.

## Was zur Closure fehlt

1. §7 vollständig, mit Lerneintrag in einer der drei Formen (geschärfte Regel, neuer Sensor, benannte Spec-Lücke);
   darin die Finding-Klassen beider Berichte, die Freigaben und „`docs/user/` nicht berührt“.
2. Beobachtungs-Register: Einträge mit Beleg dieses Slice oder in §7 die begründete Antwort „keine“. Kandidaten sind
   „Ausnahme ohne Rangfolge hebt HIGH-Kriterium auf“ (F-2, F-3, N-1) und „Eingangsregel verweist auf eine Zuordnung,
   die es nicht gibt“ (F-1, N-2); je Vorgang zählt ein Beleg. Die vorhandene Beobachtung betrifft anderes.
3. Ausgang für Risiko 2 aus §6. Für „entfallen“ spricht: Der Leitfaden benennt die Abweichung, MR-005 führt sie.
4. §3 um `harness/conventions.md` und MR-005 ergänzen.
5. V-1 bis V-3 entscheiden: nachprüfen lassen oder begründet in §7 stehen lassen.
6. DoD-Häkchen; danach der reine Move nach `done/` (`make slice-mv`), Ruhe-Marker der Roadmap wieder setzen.

## Sensoren

`make gates` vor Anlage dieses Berichts: Exit 0 (environment-check 5/5 und 11/11, baseline-verify OK, d-check 147
Dateien, 0 Befunde).
