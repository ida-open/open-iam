# Review-Report: Nachschau zu den Entwürfen rund um `slice-296` (Spezifikation, Kreis-Regel, Schnitt) — 2026-12-24

**Review-Art:** Plan und Design, Nachschau — nachgezogene Entwürfe gegen die Befunde der ersten Runde, Lastenheft,
Spezifikation, Hard Rules und den heutigen Code.

**Gegenstand:** Teil 1: `s296-spec-r2.patch`, nur der geänderte Teil. Teil 2: `s296-kreis-r2.patch`. Teil 3:
`s711-schnitt.md`, der Schnitt des vorgezogenen Slice samt zwei neuen Sätzen für die Spezifikation. Gelesen gegen
`main`, `af0bb60fd`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Befunde B-1, B-2, C-1 bis C-4 und D-1 bis D-5 der ersten Runde
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c)
- SPEC-005, SPEC-301 Nr. 5 bis Nr. 7, SPEC-386 Nr. 6, SPEC-429 Nr. 6, SPEC-440 Nr. 6, SPEC-454, SPEC-462, SPEC-465,
  SPEC-466, SPEC-486, SPEC-492
- Code in `blf-process`, `blf-engine` und der Basiskomposition

**Selbst gefahren:** allein `git apply` in einer Wegwerfkopie von `spec/` auf `af0bb60fd`: Erst
`s296-spec-r2.patch`, danach `s296-kreis-r2.patch`, beide ohne Fehler. Ohne den ersten passt der
zweite nicht; das sagt sein Kopf. Kein Gradle, kein `make`.

## Teil 1 — Klarstellungen in SPEC-005, SPEC-462 und SPEC-465

| Befund der ersten Runde | Stand |
|---|---|
| B-1, `typeId` nach dem Löschen | behoben: Maßgeblich ist der Typ, den der `trigger` festlegt; legt er keinen fest oder fehlt das Objekt, fehlt das Feld |
| B-2, Zeile in der Historie | behoben |

Keine neuen Befunde.

**Verdikt Teil 1:** nicht blockierend, einbaubar.

## Teil 2 — Kreis-Regel

| Befund der ersten Runde | Stand |
|---|---|
| C-1, Zusage ohne Prüfform | behoben: Kriterium „Negative (Kreis deklarierter Ereignisse)“ und Szenario `REG-E2E-020` |
| C-2, Regel weiter als die Zusage | behoben: Ein Kreis zählt allein bei gleichen `typeId`; ein `trigger` ohne `typeId` passt zu jeder |
| C-3, Wiederholung über ein eigenes Ereignis | offen, entscheidet der Nutzer |
| C-4, Version und Historien | behoben |

Keine neuen Befunde. Die Einschränkung auf gleiche `typeId` ist richtig, weil das Objekt über die Kette dasselbe bleibt
und jede Definition im Kreis über ein deklariertes Ereignis beginnt.

| Geprüft | Ergebnis |
|---|---|
| `REG-E2E-020` gegen SPEC-005 Nr. 5 d), Satz für Satz | ohne Befund: zwei Pakete, Kreis im Paket, Kreis auf sich selbst, `BRANCH`, `trigger` ohne `typeId`, anderer Typ, `WAIT_FOR_EVENT`, gleichzeitige Aktivierung, zwei Mandanten |
| Kriterium im Lastenheft gegen den neuen Satz | ohne Befund, mit Gegenfall |
| Fehlertabelle und Zuordnungstabelle | ohne Befund, beide nennen die Regel bzw. das Szenario |
| Decken-Regel | ohne Befund, keine ADR und kein Slice genannt |

**Verdikt Teil 2:** als Entwurf ohne blockierenden Befund. Einbau erst nach der Entscheidung des Nutzers zu C-3.

## Teil 3 — Schnitt des vorgezogenen Slice

| Befund der ersten Runde | Stand |
|---|---|
| D-1, Eintrag ohne wartende Instanz | behoben, I3 |
| D-2, Sperrfolge | behoben, Festlegung 3 und I8 |
| D-3, Lauf und Neustart | behoben, I9 und I10 |
| D-4, Merker der Installation mit Broker | behoben, Abgrenzung in §1 |
| D-5, eigener Aufruf für wartende Instanzen | behoben, Satz (b) und Signaturstand |

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| E-1 | LOW | Satz (a) nennt allein `RESUME`. Auch `CANCEL_DELETION` führt zurück nach `ACTIVE`, und bei der Löschung entfernt der Löschlauf die Zeile unverarbeitet. I5 prüft beides nicht. | SPEC-301 Nr. 5 b) und Nr. 6, [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) | §3 (a), I5 | ja, Unit | fehlende Randlage |
| E-2 | LOW | Satz (b) nennt für `WaitingProcesses` allein SPEC-462 Nr. 6 a) und c). Festlegung 5 und I11 führen dort auch den festgelegten Abbruch aus. | SPEC-005 Nr. 4 c) | §3 (b) | ja, am Text | unvollständiger Vertrag |
| E-3 | LOW | I13 prüft spätere Zeilen desselben Mandanten, nicht den nächsten Mandanten im selben Lauf. SPEC-486 Nr. 1 b) nennt als Fehler, der andere nicht aufhält, allein `PERSISTENCE_UNAVAILABLE`; hier scheitert die Zeile anders. | SPEC-486 Nr. 1 | §3, I13 | ja, Unit | fehlende Randlage |
| E-4 | LOW | I8 wird nur zuverlässig rot, wenn der Test die Überschneidung steuert. Ohne Barriere hängt die Verklemmung vom Zufall ab. | Reviewer-Rolle, Mutation je Zelle | §3, I8 | ja, E2E | Mutation ohne sichere Wirkung |
| E-5 | INFO | Folge von (a) für `slice-711`: In der Sperre bleibt `handledAt` leer, also entsteht auch kein `sentAt`. Stellt `EVENT_DELIVERY` die Zeile in dieser Zeit weiter zu, erhalten Verbraucher sie bei jedem Lauf erneut. Hier ohne Wirkung, weil diese Arbeit noch nicht gebaut ist. | SPEC-492 Nr. 3 f) und Nr. 5 | `slice-711` | ja, Unit | Folge für den nächsten Slice |
| E-6 | INFO | Läuft die Frist eines Warteschritts in der Sperre ab, kann nach dem Aufheben der Ablauf vor dem ruhenden Ereignis wirken. Die Spezifikation legt die Reihenfolge nicht fest. Als Risiko in §5 nennen genügt. | SPEC-301 Nr. 6 a) | §5 | nein | offene Reihenfolge |
| E-7 | INFO | Eine dauerhaft scheiternde Zeile hat kein Signal für den Betreiber. | SPEC-492 Nr. 3 | §3, I13; §5 | nein | fehlendes Signal |

### Fertiger Wortlaut

**Zu E-1**, letzter Satz von SPEC-492 Nr. 5:

> Die Verarbeitung der Instanzen ruht (SPEC-301 Nr. 6 a)): `handledAt` bleibt leer, und die Zeile wird verarbeitet,
> sobald der Mandant wieder `ACTIVE` ist (`RESUME`, `CANCEL_DELETION`). Der Löschlauf entfernt sie mit den Ereignissen
> der Outbox (SPEC-301 Nr. 5 b)).

I5, Ergänzung: „danach `RESUME` bzw. `CANCEL_DELETION`: genau einmal; nach dem Löschlauf ist die Zeile unverarbeitet
entfernt“.

**Zu E-2**, Ergänzung in SPEC-440 Nr. 6 h):

> `WaitingProcesses` ruft allein `EVENT_PROCESSING` (SPEC-492 Nr. 3 a)): Er verarbeitet die Zeile nach SPEC-462 Nr. 6 a)
> und c), führt einen festgelegten Abbruch aus (SPEC-005 Nr. 4 c)) und legt keine Instanz an. Ist kein Prozesskern
> gebunden, setzt die Arbeit allein `handledAt`.

**Zu E-3**, I13, Ergänzung: „ein zweiter Mandant mit offener Zeile läuft im selben Aufruf weiter“; dazu die Mutation
„Ausnahme einer Zeile beendet den Lauf über die Mandanten“.

**Zu E-4**, I8, Ergänzung: „Überschneidung über eine Barriere gesteuert: Jede Seite hält ihre erste Sperre, bevor die
andere die zweite anfordert“.

**Zu E-5**, Satz für den Plan von `slice-711`: „Solange `handledAt` fehlt, etwa im gesperrten Mandanten, erhält ein
Verbraucher, der eine Zeile quittiert hat, sie nicht bei jedem Lauf erneut; Zelle dazu: gesperrter Mandant, zwei Läufe,
ein Aufruf je Verbraucher.“

### Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Satz (a) gegen [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | ohne Befund: „seine Daten bleiben unverändert“, Aufträge ruhen und laufen nach dem Aufheben; SPEC-301 Nr. 6 a) nennt Prozesse ausdrücklich |
| Satz (a) gegen die weitere Zustellung bestätigter Ereignisse | ohne Befund: Sie gilt den Verbrauchern, der Satz trennt beide |
| Sperre und Verlust: Zeile ohne `sentAt` | ohne Befund: Sie läuft nach SPEC-492 Nr. 4 nicht ab |
| Satz (b): Paket, Zuständigkeit, Bindung allein mit `blf-process` | ohne Befund |
| Stau im selben Mandanten, Festlegung 6 | ohne Befund: Die Gruppe wächst um die gescheiterten Kennungen; nach einem Neustart kostet jede einen Versuch |
| I1, I2, I6, I7, I9 bis I12 gegen SPEC-462 Nr. 6, SPEC-486, SPEC-492 | ohne Befund |

**Verdikt Teil 3:** nicht blockierend. E-1 bis E-4 vor dem Einbau mit dem angegebenen Wortlaut übernehmen; eine weitere
Runde braucht es dafür nicht.

## Summary

| Kategorie | Teil 1 | Teil 2 | Teil 3 |
|---|---|---|---|
| HIGH | 0 | 0 | 0 |
| MEDIUM | 0 | 0 | 0 |
| LOW | 0 | 0 | 4 |
| INFO | 0 | 0 | 3 |

**Finding-Klassen dieses Laufs:** fehlende Randlage · unvollständiger Vertrag · Mutation ohne sichere Wirkung · Folge
für den nächsten Slice · offene Reihenfolge · fehlendes Signal

Die Klasse „fehlende Randlage“ stand schon in der ersten Runde, dort am Plan von `slice-296`. Für den vorgezogenen
Slice deckt E-1 die Übergänge des Mandanten vollständig ab (`RESUME`, `CANCEL_DELETION`, `DELETE_DUE`), E-3 die Folgen
einer scheiternden Zeile (gleicher und anderer Mandant).

## Verdikt

**Merge-blockierend:** Teil 1 nein · Teil 2 nein, der Einbau wartet auf die Entscheidung des Nutzers zu C-3 · Teil 3
nein.

**Übergabe:** Teil 1 und 2 an den Architect, Teil 3 an den Planner. Dieser Report ersetzt keine Verifikation.
