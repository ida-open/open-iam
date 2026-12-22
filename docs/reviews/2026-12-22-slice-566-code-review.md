# Review-Report: slice-566 — 2026-12-22

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen und Konventionen (Modul 10 §Drei Review-Arten).

**Gegenstand:** slice-566, Zweig `slice-566` am Stand `e461179d8`, Diff gegen die Merge-Basis `f627ddc1b` mit `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-566, §1 bis §3
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- SPEC-401 Nr. 3 und Nr. 4, SPEC-402 Nr. 7 und Nr. 8, SPEC-457 Nr. 5 und Nr. 6, SPEC-461 Nr. 1, SPEC-462 Nr. 1 bis 4,
  SPEC-238 Nr. 1 bis 3
- `AGENTS.md` (Hard Rules), fünf frühere Berichte zu slice-566 (Vorbau, Spezifikation und Plan)

---

## Findings

Schema: §Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Unter `ObjectChanged.v2` prüft die Standwahl eine frühere eigene Schreibung mit dem heutigen Relationsstand statt mit den damals gelesenen Eingaben. Ändert jemand das Ziel des Pfads zwischen beiden Schritten, endet eine gewöhnliche Instanz ohne Wiederholung in `FAILED` (`PROVENANCE_MISSING`), und der Folgebefehl unterbleibt. | SPEC-401 Nr. 4 a) „Er verwendet die beim eigenen Schritt bekannten Eingaben und Ergebnisse“; [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | `ProcessStandwahl.kt`:263 · `private fun checkedPositions(`; `ProcessHistoricalWrite.kt` · `storedEffect(candidate.values?.get(name), proof.attributeId)` | ja — Durchstichfall gegen PostgreSQL, siehe „Probe zu F-1“; kein vorhandener Fall wird rot | Historische Neuauswertung liest den heutigen Stand |
| F-2 | MEDIUM | Zwei DoD-Zeilen sagen mehr zu, als §3 führt: Punkt 1 verlangt die Stände, die der „Antrag“ prüft, Punkt 2 die Mutationen von `SEC-53` (a) bis (g). Die Satztabelle nimmt `REQUEST_ASSIGNMENT` (ohne Nennung eines Träger-Slice) und die Angebotslage in (g) aus. | Reviewer-Skill „DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt“ | Plan slice-566 §2 · „Einleitung und Antrag prüft“, „`SEC-53` (a) bis (g)“; §3 · „Antrag nach Nr. 7 f) … Ausnahme“ | nein — Vergleich §2 gegen §3 | DoD-Zeile verspricht Ausgeschlossenes |
| F-3 | INFO | Zwei Spec-Stellen nennen verschiedene Resultate für die Urheber einer Wirkung: SPEC-402 Nr. 7 e) die „jedes `BRANCH` auf ihrem Weg“, SPEC-457 Nr. 6 d) die „auf dem tatsächlich erreichten Weg“. Der Code folgt der ersten; ein Resultat ohne `BRANCH` geht nicht ein. | SPEC-402 Nr. 7 e), SPEC-457 Nr. 6 d) | `ProcessStandwahl.kt` · `fun branchCauses(definition: ProcessDefinition)` | nein — Auslegung, liegt beim Architect | Zwei Fassungen derselben Festlegung |
| F-4 | INFO | Ein pseudonymisiertes Attribut am Ende eines Pfads weist die Paketprüfung immer ab; SPEC-238 Nr. 1 lässt `exists`, `isNull` und `eq`/`ne` ohne Unterschied nach Pfad zu. Folge ist ein abgewiesenes Paket, kein Urheberverlust. | SPEC-238 Nr. 1 | `RuleChecker.kt`:394 · `pseudonymisiertes Relationsattribut benötigt eine geschützte Auswertung` | nein — Auslegung (Fall D3), liegt beim Architect | Prüfung enger als die Spezifikation |

### Probe zu F-1

Ein zusätzlicher Fall in einer Wegwerfkopie von `e461179d8`, gegen PostgreSQL über die Fixture von
`ProzessUrheberDurchstichTest`. Die Instanz startet mit der Anlage des Eintrags durch V. Schritt 1 (`UPDATE_OBJECT`)
schreibt `marke` aus dem Pfad zur Einheit `berichte`, danach folgen Regel über `marke`, `BRANCH` und Befehl.

| Ablauf | Ausgang |
|---|---|
| ohne Änderung zwischen den Schritten, `ASSIGN_ROLE` | `COMPLETED`, Rolle zugewiesen |
| X benennt die Einheit nach Schritt 1 um, `ASSIGN_ROLE` | `FAILED`, 1 Versuch, `REJECTED` mit `EVALUATION_ERROR`, keine Zuweisung |
| U benennt die eigene Einheit nach Schritt 1 um, `END_ASSIGNMENT` | `FAILED`, 1 Versuch, `REJECTED` mit `EVALUATION_ERROR`; der Befehl läuft nicht |

X ist unbeteiligt und handelt berechtigt. Der dritte Ablauf zeigt, dass auch ein entziehender Befehl ausbleibt, wenn
die betroffene Person das Ziel ändert. Ob die Rolle dadurch bestehen bleibt, belegt die Probe nicht: In ihrem
Vergleichslauf ohne Änderung endete die vorbereitete Zuweisung ebenfalls nicht.

## Negativbefunde

Die Kernfrage — kann ein Schritt Urheber verlieren oder zu wenige melden — ist für die gebauten Schritte aus dem
Quelltext und den Fällen geprüft; ein solcher Weg ist nicht gefunden.

| Bereich | Ergebnis |
|---|---|
| Direkte Lesung und Pfad | geprüft, ohne Befund. Position, jede durchlaufene und auch leere Kantenmenge und die Zielposition werden vermerkt; jedes Argument wird ausgewertet |
| Reihenfolge und Nebenläufigkeit | geprüft, ohne Befund. Die Träger werden nach den Werten gelesen und wachsen nur; eine gleichzeitige Schreibung ergibt höchstens mehr Urheber |
| Fehlender Träger | geprüft, ohne Befund. Ersatz ist die Menge von `$id`, sonst `unknown` |
| O und N, Rückgriff, Wegwechsel | geprüft, ohne Befund. Je Kandidat eigene Mengen, der Rückgriff auf O nutzt die von O; die Mengen bestimmen keine hinzugekommene Identität |
| `results[].causes` | geprüft, ohne Befund. Fehlend wird `unknown`, ungültig beendet allein die eigene Instanz |
| Objekt- und Relationsbefehle | geprüft, ohne Befund. `UPDATE_OBJECT` vereinigt `$id` unter der Objektsperre, Relationsbefehle Kantenmenge und beide Enden, auch bei `NO_EFFECT`; `CREATE_OBJECT` trägt die Urheber der Wirkung |
| `RelationChanged.v2`, andere Auslöser | geprüft, ohne Befund. Auslösendes Objekt ist die Quelle; Instanz, Weg und Felder gehen ohne Standwahl ein |
| Replay | geprüft, ohne Befund. Das aufgezeichnete Ergebnis wirkt nicht erneut |
| Testfälle | geprüft, ohne Befund außer der Lücke zu F-1. Je Träger ein eigener Handelnder, Gegenproben mit unbeteiligter Person, Reihenfolge aus einzelnen Aufrufen |
| Mutationen | geprüft an den Protokollen, nicht selbst wiederholt. Die Teilung der Methoden nach `c69ba33f8` ändert in vier Hauptquelldateien kein Verhalten; die dort liegenden Zellen B1 bis B5, L6 bis L10 und T3 liefen danach erneut rot. Die Stellen von D1 bis D7 und Da bis Dg blieben inhaltlich gleich; eine Wiederholung ist nicht nötig |
| Dc und Dd als Einheitsfälle | geprüft, ohne Befund. SPEC-402 Nr. 7 l) lässt sie zu |
| Integrationslauf der Persistenz | geprüft, ohne Befund. Der übernommene Stempel bindet den Eingang; `make integration-test` endete am Stand `0e9ccd5ed` mit Exit 0 |
| Läufe | Protokolle gelesen: `make gates` an `e461179d8` Exit 0, `make e2e-embedded` an `0e9ccd5ed` Exit 0 |
| Kommentare, Suppression, Zeilenlänge | geprüft, ohne Befund |
| Doku, Sollform, Signaturstand | geprüft, ohne Befund |
| `EMIT_EVENT`, `result`-Knoten, Activity | §3 grenzt sie mit Träger-Slice ab |

Spec-Volltextsuche zu denselben Festlegungen: „bekannten Eingaben“, „tatsächlich erreichten Weg“, „`BRANCH`“ mit „Weg“,
„SEC-53“. Treffer außerhalb der genannten Stellen ändern die Befunde nicht.

**Überschneidung mit slice-571 auf `main`** (für das Einarbeiten):

- Eine Eindeutigkeitsverletzung ist auf `main` nur noch dort `CONFLICT`, wo die Operation sie einstuft, sonst
  `UNAVAILABLE`. Der Träger der Urhebermengen fügt mit `ON CONFLICT` ein; slice-566 ändert ihn nicht.
- `eraseTenant` und verwandte Operationen der Testdoubles verlangen ein positives `limit`; der Aufruf in
  `ProcessStepReadCausesTest` erfüllt das.
- `pageByValue` weist unpassende Suchwerte ab; slice-566 ruft es nicht neu auf.
- Beide Zweige ändern `docs/developer/spec-abdeckung.md`, Stempel und Messdateien. Matrix und Stempel entstehen nach
  dem Einarbeiten neu, die Integrationseinheit der Persistenz läuft wegen geänderter Quellen und DDL erneut.
- Der Reviewer-Skill steht auf `main` auf Version 15; dieser Lauf nutzt die Version 13 des Zweigs.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Historische Neuauswertung liest den heutigen Stand · DoD-Zeile verspricht
Ausgeschlossenes · Zwei Fassungen derselben Festlegung · Prüfung enger als die Spezifikation

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2. F-3 und F-4 blockieren nicht; sie liegen beim Architect.

**Übergabe:** F-1 geht an den Implementer, F-2 über die Rückkante Review → Plan an den Planner. Die Finding-Klassen
gehen in die Slice-Closure §7. Der Report ersetzt keine Verifikation gegen DoD und Spezifikation.
