# Verifikation slice-573 — Nachschau zu V-1 bis V-3

**Verifikationsart:** Gezielte Nachverifikation des Deltas zum
[Abschlussbericht](2026-12-22-slice-573-verifikation-abschluss.md).

**Gegenstand:** `238c62d3d59196cc415d62ae86df790fb0faff46`, Differenz zu `9a64e3b70`: allein §3 von `slice-573` sowie
**Bezug** und §3 von `slice-541`. Die Spezifikation ist gegenüber dem ersten Lauf (`e1ed16e02`) unverändert.

**Datum:** 2026-12-22 · **Rolle:** Verifier · **Modell:** claude-opus-5-6

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein. Er zitiert Kennungen statt
> Adressen: `slice-<Kennung>` statt des Lifecycle-Pfads, `make <target>` statt
> eines Links auf die Sensor-Datei, eine Baseline-Stelle als Tag und Pfad.

**Eingangs-Kontext:**

- Pläne `slice-573` und `slice-541`, jeweils die geänderten Zeilen und die Zellen, auf die sie verweisen.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs).
- Spezifikation: SPEC-676 Nr. 3, SPEC-677 Nr. 1 und 2, SPEC-119 Nr. 3, SPEC-225 Nr. 3, SPEC-137 Nr. 11, SPEC-682,
  SPEC-988 Nr. 4.
- MR-002 und die Ablage unter `docs/user/`.

---

## Ausgang der Befunde

| Befund | Ausgang | Beleg |
|---|---|---|
| V-1 MEDIUM | **behoben** | Die Zuordnung in `slice-573` §3 führt die Sätze der drei Stellen; Z-01 bis Z-27 in `slice-541` tragen Träger, Fall, Orakel und Mutation. Rest: W-1 |
| V-2 LOW | **behoben** | Die Zeilen zu SPEC-280, SPEC-676 Nr. 2 und 3, SPEC-677 Nr. 1, SPEC-679 Nr. 1, SPEC-680 und SPEC-682 nennen den Endstand, auch `RESTORE` unter der Erweiterungssperre |
| V-3 LOW | **behoben** | Dokumentationspfad, ADR im **Bezug** und Testdateien für `PRV-CT-05` und `PRV-CT-19` sind genannt. Rest: W-2 |
| V-4 INFO | **offen** | Gehört in §7, war nicht Teil des Deltas |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| W-1 | LOW | Zwei Ausprägungen gedeckter Sätze bleiben ohne Beobachtung. (1) Alle Zellen zur Schutzmaßnahme entziehen ein Mitglied; SPEC-676 Nr. 3 nennt auch `ABSENT` und `DISABLE`, neben denen `CREATE` und `ENABLE` gesperrt sein müssen. (2) Z-27 prüft den gemischten Auftrag allein unter der Restore-Sperre, nicht bei `NONE`. | `slice-573` §2, Liefer-Punkt 3 | `slice-541` §3, Z-01, Z-02, Z-04, Z-27 | ja, `PRV-CT-19` und `PRV-CT-26` nach dem Bau | Zusage ohne Prüffall |
| W-2 | INFO | Die Trägerangaben passen nicht überall zusammen. `ProvisioningLibraryContract.kt` nennt „Z-01 bis Z-16“, Fälle dieser Datei tragen aber auch Z-18, Z-19, Z-25 und Z-27, und Z-05, Z-10 und Z-11 gehören zu `PRV-CT-48`. | Maintainability | `slice-541` §3, „Konkrete Dateiträger“ | ja | Zwei Stellen derselben Festlegung ohne Abgleich |

**Einordnung W-1:** Nicht blockierend. Jeder Satz hat ein Orakel; es fehlen Varianten. Für `iam`, wo gemischte Aufträge
ohne Sperre der Normalfall sind, gilt daneben SPEC-137 Nr. 11: „Kein Scheitern eines anderen Teils eines Auftrags
verhindert einen verlangten Entzug“; dessen bestehende Fälle müssen in `slice-541` grün bleiben.

**Klasse wiederholt:** W-1 gehört zur Klasse von V-1. Verlangt ist deshalb, beim Ausfüllen der Matrix in `slice-541` vor
dem ersten Code jede Form der Schutzmaßnahme und jeden Stand von `RestoreHold` gegen die Zellen zu halten, nicht nur die
beiden Beispiele. Einen Träger hat das schon: die Abnahmepflicht „Zustands- und Satztabelle“ in `slice-541` §2.

## Antworten zu den Prüffragen

### 1. Deckung

Alle Sätze sind zugeordnet, und jede Zelle Z-01 bis Z-27 kommt in der Zuordnung vor. Die besonders genannten:

| Zelle | Trifft die Mutation den Satz? |
|---|---|
| Z-02 nicht vorrangig | Ja. Geprüft werden niedrigere und gleiche höchste `priority`. Wer Gleichstand als Vorrang wertet, sendet den Entzug und wird rot; auch die fehlende Meldung wird rot. |
| Z-06 neutral | Ja. Ausstehender Auftrag, neue Änderung und `RESTORE` einer Abweichung sind getrennt beobachtet, in beiden Fällen nach a). Eine Sperre allein für `EXTENDING` wird rot. |
| Z-08 Entfall | Ja. Das Ende tritt mit und ohne Beleg ein; die Gegenprobe zur bloßen Nichtnennung hält SPEC-676 Nr. 1 „Nichtnennung ist kein Entfall“. |
| Z-20 `iam` unbestimmbar | Ja. `RETRYABLE` mit `WRITE_LOCKED`, danach `QUARANTINED` mit `RETRIES_EXHAUSTED`, wie SPEC-677 Nr. 2 e) (3). `MATCH_AMBIGUOUS` und sofortige Quarantäne werden rot. |

Z-14 und Z-16 widersprechen sich nicht: Das bloße Warten meldet nichts, erst die Schreibsperre nach SPEC-677 Nr. 3 löst
`PROTECTIVE_MEASURE_BLOCKED` aus.

### 2. Die beiden Lesarten

- **Z-13 trägt.** `PRV-CT-05` in SPEC-682 verlangt `DISCARDED` genau für einen älteren Auftrag, der nur `ADD_MEMBER` für
  X sendet. SPEC-677 Nr. 1 übernimmt die Übergänge aus SPEC-119 Nr. 3; diese verweisen für überholte Aufträge auf
  SPEC-225 Nr. 3 b): „Er geht ohne weitere Zielwirkung nach `DISCARDED`“. Der Übergang nach `VERIFIED` schließt
  überholte Aufträge nicht ausdrücklich aus, verlangt für sie aber nichts anderes. Der Plan wählt keine neue Regel. U-1
  aus der Annahme-Nachschau ist damit erledigt.
- **Z-27 trägt.** Bei getrennten Aufträgen wird jeder für sich geprüft. Für den gemischten Auftrag unter Sperre sagt
  SPEC-677 Nr. 2 f), dass `restricting` „für diese Operationen nach a) bis e) und g) geprüft“ wird. Der letzte Satz von
  e) und SPEC-137 Nr. 11 zeigen in dieselbe Richtung. Für den gemischten Auftrag ohne Sperre legt die Zelle nichts fest
  (W-1).

Keine der beiden Lesarten verlangt eine Änderung der Spezifikation.

### 3. V-2, V-3 und der Zielordner

Beide sind geschlossen. `docs/user/` ist richtig: MR-002 legt dort die Dokumentation „für die Anwender des Frameworks“
ab, und wer eine Fachdomäne an die Bibliothek bindet, ist ein solcher. `docs/developer/` gilt den Entwicklern des
Frameworks.
Die ergänzte Datei `docs/user/eigenen-adapter-schreiben.md` und der Index `docs/user/README.md` bestehen.

### 4. Schnitt von `slice-541`

**Die drei Liefer-Punkte tragen; ein Schnitt ist für die Closure von `slice-573` nicht nötig.** Die 27 Zellen prüfen
Verhalten, das die Spezifikation schon vorher verlangte. Sie liegen im Punkt Bibliothek (Träger B) und im Punkt
IAM-Anschluss (Träger I); kein vierter, für sich abnehmbarer Gegenstand kommt hinzu. Die Regel der Baseline zählt
Liefer-Punkte, nicht Zellen.

Der Umfang der Abnahme ist trotzdem deutlich gewachsen. Der Planner sollte ihn vor dem Übergang nach `next/` einmal
ausdrücklich bewerten. Das dritte Risiko in `slice-573` §6 verlangt diesen Ausgang ohnehin. Naheliegend wäre höchstens
die Naht zwischen Bibliothek und IAM-Anschluss.

## Eigene Prüfungen

| Prüfung | Ergebnis |
|---|---|
| `spec/specification.md` bei `238c62d3d` gegen `e1ed16e02` | gleich |
| In Z-17 genannte Fälle `LC-E2E-014` und `IDN-E2E-011` | bestehen, SPEC-225 Nr. 3 c) und d) nennen sie als Prüfung |
| Felder `attempts` und `code` in Z-16 | bestehen in `ProvisioningOrder` der Bibliothek |
| Übergang nach `RECONCILING` bei bekanntem Ausgang (Z-12) | besteht, SPEC-119 Nr. 3 „der gelesene Istzustand weicht ab“ |
| E2E-Auslöser über `git diff --name-only b1b3d53e0...HEAD` | weiter keiner; hinzugekommen sind allein zwei Berichte |

**Nicht geprüft:** unveränderte Teile, `make gates`, Produktläufe und E2E.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüffall · Zwei Stellen derselben Festlegung ohne Abgleich.

## Verdikt

**Inhaltlich closure-reif: ja.** Alle drei Liefer-Punkte sind erfüllt; kein Befund blockiert. W-1 und W-2 gehen mit der
Matrix nach `slice-541`.

Es bleiben die regulären Closure-Pflichten: §7 samt V-4 und Träger für P-3, W-1 und W-2, je ein Ausgang für die Risiken
in §6, das Beobachtungs-Register, `make gates` auf dem Closure-Stand, die Häkchen und der reine `git mv` nach `done/`.
