# Review-Report: ADR-0164 — 2026-12-23

**Review-Art:** Design — geprüft gegen Lastenheft, Spezifikation und angenommene ADRs (Modul 10 §Drei Review-Arten).

**Gegenstand:** Zweig `spec-beleg`, Commit `f9e2101ba`, Basis `8e8e14c2b` auf `main`: vorgeschlagene ADR, Index und
Spezifikationsentwurf.

**Skill:** `.harness/skills/reviewer.md` @ Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md); die Vorschläge 0162 (`720ca8e6f`) und 0163
  (`c1da19aec`) auf ihren Zweigen
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- SPEC-401 Nr. 1 e), Nr. 3 b) und c), Nr. 4, SPEC-402 Nr. 7 c) bis e), SPEC-441 Nr. 4 f), SPEC-457 Nr. 2, 5 und 6,
  SPEC-462, SPEC-994 Nr. 3
- Review-Report zu slice-566 vom 2026-12-22 (F-1, F-5), `AGENTS.md`

Reine Textprüfung. Kein Test und keine Probe gefahren. Der Quelltext von slice-566 diente allein zum Verständnis.

---

## Findings

Schema: §Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SAME` verlangt denselben Weg. Laufen zwei Zweige vor dem Schreibschritt wieder zusammen, erreichen O und N ihn beide und schreiben dasselbe; die Angabe ist trotzdem `DIFFERENT`, und O verliert die eigene Schreibung. [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 verlangt nur die maßgeblichen Bedingungen, von denen Erreichen und Wirkung abhängen. Die ADR nennt die engere Regel weder als Abweichung noch als Folge. | [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2, SPEC-401 Nr. 4 a) | Die ADR Nr. 1 · „`SAME` verlangt denselben Weg“; SPEC-441 Nr. 4 f) (3) · „jeder Besuch aus `branches` dasselbe Ziel“ | nein — Vergleich der Texte; ein Fall mit zusammenlaufenden Zweigen fehlt in der Fitness Function | Engere Regel als Ergänzung ausgewiesen |
| F-2 | MEDIUM | Die ADR regelt Entfernungen und verlangt dafür zwei rote Fälle. Ein Prozessbefehl entfernt aber keinen Wert, ein fehlender Wert ist `EVALUATION_ERROR`. Die Fälle lassen sich mit keiner zulässigen Definition herstellen. | SPEC-401 Nr. 1 e) (1), SPEC-462 Nr. 4 | Die ADR · „Fehlt der Wert auf beiden Seiten, ist es `SAME`“; Fitness Function · „Entfernung auf beiden Seiten“ | nein — Vergleich der Texte | Prüfform für unerreichbaren Fall |
| F-3 | LOW | Die Konsequenzen schließen die Angabe in den konstruktiven Nachweis nach SPEC-401 Nr. 4 j) ein, die Fitness Function nennt dafür keine Prüfung und kein Target. | Konsequenzen der ADR; [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | Die ADR · „schließt die neue Angabe und ihren Schreibweg ein“ | nein — Vergleich der Texte | Folge ohne Prüfform |

### Ablauf zu F-1

Regel r liest `x`; `BRANCH` geht nach A oder B, beide führen mit `next` zu S. S schreibt `status = gesperrt`.

| Zeitpunkt | O | N |
|---|---|---|
| Auslöser, danach ändert P3 `x` | Weg über A | Weg über B |
| S schreibt | erreicht S, ergäbe `gesperrt` | schreibt `gesperrt`, Angabe `DIFFERENT` |
| späterer Schritt liest `status` | alter Wert | `gesperrt` |

**Warum F-1 nicht blockiert:** Einen Weg zu einem unzulässigen Recht oder zu einem dauerhaft ausbleibenden Entzug habe
ich nicht gefunden. Vergibt O deshalb eine Rolle an P3, steht P3 seit S in der Urhebermenge von `status`, und die
Prüfung weist den Vorteil ab. Betrifft der Entzug auf N gerade P3, wirkt O ohne ihn, und die Folgeinstanz holt ihn auf
dem neuen Stand nach (SPEC-401 Nr. 4 f) und h)).

**Warum F-2 nicht blockiert:** Die Regel für Entfernungen ist wirkungslos, nicht falsch. Schon
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und SPEC-401 Nr. 4 a) nennen sie.

## Antworten auf die Prüffragen

1. **Zuverlässig bestimmbar?** Ja. Scheitert die Auswertung eines Kandidaten, scheitert der ganze Schritt (SPEC-457
   Nr. 2) und es entsteht kein Beleg; bei jedem Beleg liegen also O und N vollständig vor. Ein Wegwechsel führt den
   Zielschritt erst im nächsten Aufruf aus. Mehrere Felder tragen je eine eigene Angabe, mehrere Schreibungen zählen in
   Commit-Reihenfolge gegen das damalige O. Nach einem Konflikt rollt alles zurück, der neue Versuch bildet die Angabe
   neu. `SAME` ist eng genug, um keinen allein auf N entstandenen Wert nach O zu lassen; es ist eher zu eng (F-1).
2. **Urheber:** Kein Befund. `SAME` heißt, O hätte denselben Wert selbst geschrieben. Die Urheber kommen nicht aus der
   Angabe, sondern aus dem Träger der geschriebenen Position; er enthält auch die über Relationen gelesenen und wächst
   nur. O liest dieselbe Menge wie N. Damit ist F-5 aus slice-566 für neue Belege geschlossen, ebenso F-1 von dort.
3. **Pseudonymisierte Attribute:** Mit
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) vereinbar, nicht
   blockierend. Die Anforderung verbietet Klartext und
   Pseudonym in Nachweisen und beendet nach der Vernichtung das Vergleichen von Pseudonymen. Sie verlangt nicht, das
   Ergebnis einer früheren Entscheidung zu löschen; `ruleState` und das Regelresultat der Instanz bleiben schon heute.
   Die Angabe enthält weder Wert noch Form, hat keinen Ausgabeweg und entfällt mit dem Objekt. Die ADR benennt den Rest
   offen.
4. **Bestand, Schema, Löschen, Replay, Nachweis:** Kein blockierender Befund. Fehlt die Angabe, gilt sie nie als `SAME`;
   im Zweifel endet der Schritt ohne Wirkung. Die JSON-Spalte braucht keine Schemaänderung. Die Angabe entfällt mit der
   Version, Tilgung betrifft nur berechnete Werte, die ein Prozess nicht schreibt. Ein Replay schreibt keinen Beleg.
   Zum konstruktiven Nachweis siehe F-3.
5. **0162, 0163, 0164:** Kein Widerspruch, und 0164 trägt allein. Von 0162 braucht sie nichts: Dort geht es um Urheber
   ausgeführter Schritte, hier um den Wert in O. Von 0163 auch nicht: Ohne sie kann ein Vergleich im Schritt selbst
   scheitern wie heute, dann entsteht kein Beleg. Umgekehrt ersetzt 0164 die Vorschläge nicht. Beim Zusammenführen
   (`git merge-tree`) gibt es mit 0163 einen Textkonflikt allein im ADR-Index, mit 0162 dort und in der Spezifikation.
6. **Form:** Ergänzung ist richtig, sofern F-1 benannt ist. `Schärft:` deckt jeden geänderten Abschnitt. Die
   Spezifikation nennt weder ADR noch Slice. Die Alternativen sind mit zutreffenden Gründen verworfen.

## Hinweise für den Bau-Slice

1. Wirkt O, ist jeder Eintrag `SAME`, auch wenn sich ein `ruleState` zwischen O und N unterscheidet. Der Fitness-Fall
   „gleicher Wert bei verschiedener Entscheidung“ braucht deshalb einen Schritt, in dem N wirkt, etwa wegen eines
   zweiten Felds oder eines anderen Wegs.
2. Ein Feld, das auf N nichts ändert, bekommt keinen Eintrag, auch wenn es auf O etwas geändert hätte. Das ist wie
   bisher und in der ADR genannt; ein Fall mit zwei Feldern sollte es festhalten.
3. Bestand: Liest ein Feld mit Pfad zusätzlich ein `result`, genügen gleiche direkte Lesungen nicht; auch das
   Regelresultat muss auf beiden gleich sein. SPEC-401 Nr. 4 a) sagt das nur über die allgemeinen Bedingungen.
4. Ein älterer Programmstand liest während eines Versionswechsels Belege mit der neuen Angabe. Geregelt ist nur die
   Gegenrichtung. Prüfen, ob das Lesen ein unbekanntes Feld verträgt.
5. Bei einem pseudonymisierten Zielfeld sind die berechneten Werte vor der Pseudonymisierung zu vergleichen, nicht die
   Formen; nach einem Schlüsselwechsel tragen gleiche Werte verschiedene Formen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ausgabewege der Angabe (Vorschau, Audit, Log, Trace, Driving Ports) | geprüft, ohne Befund: ausgeschlossen, mit rotem Fall für die Vorschau |
| Activity-Befehle und andere Auslöser | geprüft, ohne Befund: Sie laufen über `execute` ohne Standwahl und brauchen die Angabe nicht |
| Folgeinstanz | geprüft, ohne Befund: Sie liest nur Schreibungen derselben Instanz |
| Beispiel `max(Pfadwert, source)` | nachgerechnet, ohne Befund |
| Referenz-Richtung, Index, `Schärft:` | geprüft, ohne Befund |

**Suchausdrücke** in `spec/`: `effectOnOriginal`, „historische Reauswertung“, „historischen Reauswertung“, „erneut aus“,
`provenance`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Engere Regel als Ergänzung ausgewiesen · Prüfform für unerreichbaren Fall · Folge ohne
Prüfform

## Verdikt

**Merge-blockierend:** nein. **Vorlagereif:** ja. F-1 bis F-3 betreffen den Text der ADR und lassen sich nach der
Annahme dort nicht mehr ändern; sie gehören deshalb vorher zum Architect.

**Übergabe:** Die Findings gehen an den Architect, die Hinweise an den Bau-Slice. Der Report ersetzt keine Verifikation.
