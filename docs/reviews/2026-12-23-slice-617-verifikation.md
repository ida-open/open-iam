# Review-Report: slice-617 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-617` @ `33bf3de73`, Diff gegen `main` @ `92d9e7616` (im Zweig enthalten). Seither ändern
sich bis `b771684a3` allein Dateien unter `docs/` und `spec/`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-617, Code-Review vom selben Tag samt Nachschau
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- SPEC-124, SPEC-401 Nr. 4 a), SPEC-402 Nr. 7, SPEC-454, SPEC-457 Nr. 5 und 6, SPEC-542 Anm. 10
- Pläne von slice-312, slice-641, slice-642, slice-643, slice-644, slice-648, slice-651, slice-652 und slice-653
- Lauf- und Mutationsprotokolle des Implementers

O ist die Ereignisgrundlage, N der gesperrte Stand.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall unterscheidet, ob ein Eintrag das Regelergebnis von O oder das von N nennt. Eine eigene Mutation, die das von N festhält, bleibt grün: Im einzigen Fall mit `result` trifft die Regel auf beiden zu. Der Code ist richtig, er liest O. Heute wirkt ein Fehler dort nicht, weil die Engine `result` in Feldausdrücken erst mit slice-312 auswertet. Danach ergäbe er auf O einen falschen Wert. | SPEC-401 Nr. 4 a) (2); Zelle E9 | `OriginalStateRecording.inputs`; `ProcessOriginalStateRecordingTest` · `der Eintrag nennt jede Art von Eingabe und ergibt denselben Wert erneut` | ja | Fall unterscheidet O und N nicht |
| V-2 | LOW | Der Beleg `E5-heutiger-pfadwert` war aus dem falschen Grund rot: Die Mutation fragte bis `Long.MAX_VALUE`, das Double rechnet eins dazu und brach mit `fromKey > toKey` ab. Die Verifikation hat die Mutation nachgeholt; sie ist mit dem heutigen Pfadwert rot. | DoD, Zeile „Zelle“; E5 | Belege des Implementers · `E5-heutiger-pfadwert.txt` | ja | Mutation aus falschem Grund rot |
| V-3 | LOW | Die Satztabelle nennt slice-312 als Träger für `results` in der erneuten Auswertung der Engine. Dessen Plan nennt `result` im regulären Schritt, aber weder `evaluateRecorded` noch die Einträge in `originalState`. | Satztabelle, Zeile zu SPEC-457 Nr. 6 h) | Plan slice-312 §2, §3 | ja | Träger nennt den Rest nicht |
| V-4 | LOW | Die Dateitabelle nennt drei geänderte Dateien nicht: `HistoryOriginProof.kt`, `RecordedFieldForms.kt` und `ProcessKernelGrundlageTest.kt`. `ProcessBelegfelderTest.kt` steht allein unter „Fall → Ziel“. Alle vier gehören zum Gegenstand. | Plan §3 | Plan slice-617 §3 | ja | Dateitabelle unvollständig |

**Vorschläge.** V-1: Im genannten Fall setzt die zweite Version zusätzlich `enabled` auf `nein`. In der Wegwerfkopie
ist der Fall damit grün und unter der Mutation rot. V-3: slice-312 bekommt eine Zelle „erneute Auswertung mit
`result`“. V-4: die Dateien in §3 nachtragen.

## DoD-Punkte

Beide Liefer-Punkte sind sicherheitskritisch: Ein falscher Wert oder fehlende Urheber auf O geben einer Person eine
Rolle aus ihrer eigenen Angabe oder lassen einen Entzug ausfallen.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Festhalten | erfüllt | Einträge je Position von O oder N, auch bei `NO_EFFECT` mit `adoptedCauses`; leere Liste an neuer Instanz und Folgeinstanz; Code gelesen, E1 bis E3, E6, E9 bis E16, E18, E19, B1 und K1 rot belegt |
| Lesen | erfüllt | Wert und Urheber aus dem Eintrag; H9 und Grenze (b) enden mit dem eigenen Wert (E5, Unit und E2E); E4, E5, E7, E8, E17, E20 bis E23 rot belegt |
| Zellen, Mutationen, Satztabelle | erfüllt | jede Zelle hat ihren Fall in der genannten Stufe; V-2 nachgeholt, V-1 und V-3 sind Lücken daneben |
| `make e2e-embedded` vor dem Review | erfüllt | Exit 0 auf `6d9a67a54`, 17:00; Review-Commit 17:22 |
| Tags und Matrix | erfüllt | `make spec-abdeckung`: 3531 Fälle, 0 Befunde; die neuen Klassen stehen in der Fallliste |
| `make stempel-check` | erfüllt | im Gate-Lauf auf `33bf3de73`: „Selbstprobe und Stempel gueltig“, keine Einheit genannt |
| E2E an der Closure | offen | siehe „Läufe“ |
| `make gates` | erfüllt auf `33bf3de73` | der Lauf nach dem Merge `518ebb70f` steht aus |
| Review | erfüllt | Bericht und Nachschau liegen vor, nicht blockierend |
| Closure-Notiz, Register, Risiken | offen | Sache der Closure; §6 führt vier Risiken ohne Ausgang |
| Drei Paarungen | offen | Sache der Wellen-Closure |

## Rote Belege

Gelesen sind die Übersicht aller Mutationen des Implementers und die Einzelprotokolle zu E1, E5, E8, E17, K1 und zu
den fünf E2E-Mutationen mit Diff und Meldung. Die Zeile `rc=0` in den E2E-Protokollen stammt aus dem Hilfsskript; jeder
dieser Läufe endete mit `BUILD FAILED` am erwarteten Fall. Mit Ausnahme von V-2 ist der Grund in den gelesenen
Protokollen der richtige.

Die Belege vor dem Review gelten weiter: Bis `33bf3de73` ändern sich im Kern allein die Prüfung der Lesungen und die
Einordnung der Fehler, in der Auswertung die Prüfung von Mandant und Pfad. Dafür gibt es eigene Mutationen (E19 bis
E23).

Selbst gefahren in einer Wegwerfkopie von `33bf3de73`, allein `ProcessOriginalStateRecordingTest`; ohne Mutation grün:

| Mutation | Ergebnis |
|---|---|
| Die erneute Auswertung liest den heutigen Stand des Pfadobjekts (E5, E9) | rot, zwei Fälle, mit dem heutigen Wert |
| Der Eintrag nennt die Urheber von N statt von O (E8, E2) | rot, neun Fälle; im Fall zu eigenen Vorteilen wirkt die Zuweisung |
| Der Eintrag nennt das Regelergebnis von N statt von O (E9) | **grün**, V-1 |
| Dieselbe Mutation mit dem Vorschlag zu V-1 | rot |

## Nicht gebaute Teile

Keine DoD-Zeile sagt einen dieser Teile zu.

| Teil | Träger | Ergebnis |
|---|---|---|
| Verhalten bei offener Position, Form des Schreibers bei pseudonymisierten Attributen | slice-641 | trägt (O1 bis O3, O6, O14) |
| Warten auf die Neuberechnung, Urheber über berechnete Attribute | slice-642 | trägt |
| Wert berechneter Attribute auf O | slice-643 | trägt |
| Entzug im Zweifel, Fall drittens mit gelöschtem Objekt | slice-648 | trägt (Z1) |
| Entzug bei unbestimmtem Attribut | slice-651 | trägt (V6 nennt die Grenze zu diesem Slice) |
| Frist am Vermerk; `startRevision` und `ownWrites` | slice-652, slice-653 | tragen |
| `SEC-53` (n) bis (p) | slice-644 | trägt |
| `result` in der erneuten Auswertung der Engine | slice-312 | nicht ausdrücklich getragen, V-3 |

## Läufe

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make test`, `make contract-test` | `3892f1127` | 0 | `blf-process` 213, `blf-engine` 397, keiner übersprungen; Vertragsfälle 599 `PASS`, 0 `FAIL` |
| `make integration-test`, `make spec-abdeckung` | `3892f1127` | 0 | fünf Einheiten `PASS` |
| `make e2e-embedded` | `3892f1127` | 0 | 253, keiner übersprungen |
| `make gates` | `33bf3de73` | 0 | — |
| `make keycloak-e2e-embedded` | `1809677bf` | 0 | 15 (14 und 1), keiner übersprungen |

Der Exit von `make test`, `make contract-test`, `make integration-test` und `make spec-abdeckung` ist die Angabe des
Implementers; die Protokolle enthalten keinen Fehler. Die Laufnachweise beider E2E-Targets nennen Commit und Exit.

Der Keycloak-Lauf endete während dieser Verifikation, nach dem Merge `518ebb70f`. `make e2e-embedded` lief zuletzt vor
diesem Merge; ein neuer Lauf ist beim Schreiben dieses Berichts unterwegs. Nach SPEC-542 Anm. 10 Nr. 6 b) zählt der
Lauf nach dem letzten Merge. **Offen** ist der Punkt, bis beide Targets auf dem Stand für `main` belegt sind. Kommt
danach noch eine Datei außerhalb der Ausnahme hinzu, auch die Teständerung zu V-1, laufen beide erneut.

## Restrisiken

- **Älterer Kern nach dem Upgrade:** Ein Schritt ohne Wirkung hinterlässt keine Spur, und ein Entzug kann ausbleiben.
  Die Anleitung nennt es; ein Test dafür besteht nur für den Fall mit Wirkung.
- **Pseudonymisierte Attribute:** Ein abweichender Wert auf O bleibt offen, bis slice-641 gebaut ist; die Instanz endet
  dann ohne Wirkung, auch bei einem Entzug.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bilden und Lesen der Einträge, Standwahl, Versionshistorie, Übergänge | geprüft, ohne Befund |
| `ProcessCandidateCauseEvaluation` und Umsetzung gegen SPEC-457 Nr. 6 g) und h) | geprüft, ohne Befund |
| Mandantentrennung beim Lesen gespeicherter Versionen | geprüft, ohne Befund |
| Kein Wert und keine Form in der Spalte (SPEC-124) | geprüft, ohne Befund |
| Instanzen ohne Liste; Fälle zu H0 bis H13 | geprüft, ohne Befund |
| Umbenannte Fälle, Sensor-Beschreibungen, Upgrade-Anleitung | geprüft, ohne Befund |
| Delta von `soll.tsv` | nicht Zeile für Zeile gelesen; K1 ist rot belegt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fall unterscheidet O und N nicht · Mutation aus falschem Grund rot · Träger nennt den
Rest nicht · Dateitabelle unvollständig

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte erfüllen DoD und Spezifikation. V-1 gehört in diesen Slice, wenn vor
der Closure ohnehin noch einmal gemergt wird; sonst als Zelle nach slice-312, das `result` als Erstes wirksam macht. V-3
und V-4 sind Planzeilen, V-2 ist mit diesem Bericht erledigt. Eine Nachverifikation braucht es dafür nicht.

**Vor der Closure fehlen:** beide E2E-Targets auf dem Stand für `main`, `make gates` nach dem letzten Merge, die
Closure-Notiz mit Lerneintrag, das Register, die Ausgänge der vier Risiken und die Häkchen.

**Übergabe:** an den Planner für die Closure.
