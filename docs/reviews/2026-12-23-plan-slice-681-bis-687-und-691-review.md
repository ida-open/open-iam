# Review-Report: Pläne slice-681 bis slice-687 und slice-691 — 2026-12-23

**Review-Art:** Plan — Slice-Pläne gegen Spezifikation und Entscheidungen, vor `next/`.

**Gegenstand:** Zweig `plan-start`, Stand `098c73ae5`: slice-681 bis 687 und slice-691 ganz, dazu die geänderten Teile
in slice-541, 656, 659, 663, 666, 667, 673 und 676 und die Reihenfolge in `wave-016`. Aus `7c112f027` zusätzlich zwei
neue Zellen in slice-656. slice-688 bis 690 und 692 bis 694 liest ein zweiter Reviewer.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md),
  [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md),
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md),
  [ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md),
  [ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) Teil A, je mit ihren roten Mutationen
- [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) (`Proposed`, Fassung `b8211086e`)
- SPEC-119 Nr. 3, SPEC-675 Nr. 2 bis 7, SPEC-677 Nr. 2, 4, 5, 7 und 9, SPEC-678 Nr. 1 und 2, SPEC-682

**Vorgehen:** Jeder Teilfall ist einer Zelle zugeordnet. Die Zellen von slice-682, 686 und 691 sind außerdem gegen die
Sätze in SPEC-675 Nr. 4 e), Nr. 5 d) (Löschfreigabe) und Nr. 6 (Abwesenheit) gelesen. Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | `adopt` ist auch `WRITE_LOCKED`, solange ein Aufruf eines deaktivierenden oder dafür leerenden Auftrags in `calls` steht. LU-8 und LU-9 prüfen allein Löschaufträge. Prüft der Bau nur diese, deaktiviert ein verspäteter Aufruf das übernommene Konto, und alle Zellen bleiben grün. Das Leeren gibt es erst ab slice-658, und auch dort nennt es keine Zelle | SPEC-675 Nr. 5 d) | slice-691 §3, slice-658 §3 | ja, Zelle | Satz ohne Zelle |
| F-2 | MEDIUM, blockiert | Vier Sätze zum Aufgeben haben keine Zelle: `OWNERSHIP_MISSING` ohne Eigentumsnachweis; ein vorher erteiltes `KEEP` bleibt; das Kennzeichen eines aufgegebenen Entzugs entfällt; ohne Nachweis für `inventory = COMPLETE` beendet ein Lauf, der jede Seite lesen konnte, den Umbenennungsbefund | SPEC-675 Nr. 4 e) | slice-682 §3 | ja, Zelle | Satz ohne Zelle |
| F-3 | MEDIUM, blockiert | Zwei Sätze zur Widerlegung haben keine Zelle: Ohne belegte Kennung widerlegt ein eindeutig eigener Treffer; was ein Bedarf mit `DISABLED` ausschließt, ist immer zu entfernen. Fehlt der erste im Bau, gilt ein Entzug weiter als erledigt, obwohl das Objekt wieder da ist | SPEC-675 Nr. 6 | slice-686 §3 | ja, Zelle | Satz ohne Zelle |
| F-4 | LOW | B-6 und AB-11 nennen den anderen Auftrag allein in `IN_PROGRESS`; die Spezifikation sperrt auch bei `RECONCILING`. AB-8 nennt die unbekannte `resourceId` nicht | SPEC-675 Nr. 4 e) und Nr. 6 | slice-682, slice-686 §3 | ja, Zelle | Teilfall |
| F-5 | LOW | An vier genannten Nähten wäre der erste Teil allein nicht sicher oder nicht vollständig (Abschnitt „Größe und Naht“) | SPEC-675 Nr. 3 bis 6 | slice-682, 686, 687, 691 §4 | nein, Review | Naht |
| F-6 | LOW | §1 nennt für `PRV-CT-161` slice-674 und 666. Teilfälle tragen auch slice-676 (A-19) und slice-677 (N-16) | SPEC-682 | slice-681 §1 | ja, Text | Folgestelle |
| F-7 | LOW, an den Architect | Die Zähler gelten laut SPEC-675 Nr. 5 f) seit der letzten Wiederaufnahme aus `QUARANTINED`, sonst seit dem Entstehen. SPEC-119 Nr. 3 setzt beide auch bei der Freigabe aus `HELD` auf 0. Die Zelle in slice-656 ist richtig, aber dieser Weg fehlt im Satz und in der Zelle | SPEC-119 Nr. 3, SPEC-675 Nr. 5 f) | `spec/specification.md`, slice-656 §3 | ja, Zelle | Folgestelle |
| F-8 | INFO | „Versionswechsel bis slice-685“ verlangt einen Erfolg ohne Wirkung: Ein Entzug wird ohne Aufruf `VERIFIED`, obwohl die neue Version das Objekt nur nicht zeigt. Vor slice-685 schreibt die Bibliothek in kein Zielsystem (G-1 bis G-4), und es gibt kein Release. Es geht deshalb kein Entzug verloren | SPEC-675 Nr. 5 b) | slice-541 §3 | ja, G-1 bis G-4 | Übergang |

**Klasse „Satz ohne Zelle“:** Sie steht in F-1 bis F-3 und ebenso im Bericht zu slice-688 bis 690 und 692 bis 694.
Einzelne Zellen nachzutragen genügt nicht. Der Planner legt für slice-682, 686 und 691 die Satztabelle, die §2 vor
`in-progress` verlangt, schon mit dieser Korrektur an: jeder Satz der drei Stellen mit Zelle oder mit anderem Slice.

## Korrekturen

**F-1,** slice-691 §3, neue Zeile; in §2 „LU-8 bis LU-16“, in §4 „LU-1 bis LU-16“:

> | LU-16 Deaktivieren ungeklärt | B, Zusatz nach `SPEC-675` Nr. 5 d) | `onLastDemand = DISABLE`, letzter Bedarf
> entfallen, `DISABLE` mit unbekanntem Ausgang, der Auftrag danach überholt, sein Aufruf noch in `calls`; Objekt
> ersetzt: `adopt` `WRITE_LOCKED`, keine Übernahmeabsicht; nach der Klärung gelingt es | Sperre gilt allein für Aufrufe
> eines Löschauftrags |

In §1 unter den Ausschlüssen: „Leerender Aufruf vor einem Deaktivieren oder Löschen — slice-658; `absenceGrants`
entsteht erst dort.“ In slice-658 §3 die Zeile dazu:

> | Übernahme bei ungeklärtem Leeren | B, Zusatz nach `SPEC-675` Nr. 5 d) | Klasse mit `absenceGrants`, je eigener Lauf
> vor `DELETE` und vor `DISABLE`: Der leerende Aufruf steht noch in `calls`: `adopt` `WRITE_LOCKED` | Sperre übergeht
> den leerenden Aufruf |

**F-2,** slice-682 §3, neue Zeilen; B-28 und B-31 zum ersten Liefer-Punkt, B-29 und B-30 zum zweiten:

> | B-28 Ohne Beleg | B, Zusatz nach `SPEC-675` Nr. 4 e) | Nie angelegte Ressource und, eigener Lauf, ein zweiter Aufruf
> mit neuer `commandId` nach dem Aufgeben: `OWNERSHIP_MISSING` | Zweiter Aufruf leitet erneut ab |
>
> | B-29 `KEEP` bleibt | B, Zusatz nach `SPEC-675` Nr. 4 e) (1) | Verwaist, `KEEP` erteilt, Konto ersetzt, aufgegeben:
> `KEEP` gilt weiter, die Behandlung steht nicht wieder aus | Aufgeben beendet auch `KEEP` |
>
> | B-30 Aufgegebener Entzug | B, Zusatz nach `SPEC-675` Nr. 4 e) (1) | a nach `DISCARD` aufgegeben, Konto ersetzt, das
> neue führt a, Beleg aufgegeben, neuer Bedarf ohne a: Die Vorschau weist a nicht als geschuldet aus; nach der Übernahme
> ist a eine Abweichung | Kennzeichen bleibt, und a wird am neuen Konto ohne Vorlage entfernt |
>
> | B-31 Lauf ohne Nachweis | B, Zusatz nach `SPEC-675` Nr. 4 e) | `inventory = COMPLETE` nicht nachgewiesen, altes
> Konto gelöscht: Ein Lauf mit einer nicht lesbaren Seite ändert nichts, einer, der jede Seite lesen konnte, beendet den
> Umbenennungsbefund | Der Befund endet nie; er endet auch nach dem unvollständigen Lauf |

**F-3,** slice-686 §3, neue Zeilen zum zweiten Liefer-Punkt:

> | AB-25 Ohne belegte Kennung | B, Zusatz nach `SPEC-675` Nr. 6 | Nach der Wirkung zeigt ein Lesen das Objekt ohne
> Kennung, aber eindeutig eigen, mit eigenem Merkmal und bestandenem `PTC-CT-20`: `ABSENCE_REFUTED`, wie AB-16 | Ohne
> Kennung widerlegt nichts |
>
> | AB-26 Bedarf mit `DISABLED` | B, Zusatz nach `SPEC-675` Nr. 6 | Kein erledigter Entzug, der Bedarf verlangt
> `DISABLED`, das Objekt erscheint aktiv: deaktiviert, ohne Vorlage | Aktivsein wird allein als Abweichung vorgelegt |

Ist ein Objekt ohne Kennung im Aufbau von AB-25 nach SPEC-675 Nr. 4 und 6 nie eindeutig eigen, ist der Fall nicht
herstellbar. Dann nennt die Satztabelle das als Ausnahme mit Grund.

**F-4:** In B-6 und AB-11 nach „Auftrag in `IN_PROGRESS`“: „und in `RECONCILING`“; in beiden Zustandsräumen ebenso. In
AB-8: „mit einer unbekannten `resourceId` und der eines anderen Mandanten“.

**F-6:** In slice-681 §1 slice-676 und 677 ergänzen.

**F-7:** SPEC-675 Nr. 5 f), statt „seit der letzten Wiederaufnahme aus `QUARANTINED` (SPEC-119 Nr. 3)“:

> seit der letzten Wiederaufnahme aus `QUARANTINED` oder Freigabe aus `HELD` (SPEC-119 Nr. 3)

In der Zelle „Zähler nach der Wiederaufnahme“ ein dritter Lauf: „Auftrag mit einem Fehlversuch, danach `HELD`: Nach der
Freigabe sind beide 0.“

## Antworten auf die gestellten Fragen

### 1. Träger je Fall

Jeder Teilfall der Fallkennungen hat genau einen Träger. Die Lücken in F-1 bis F-3 betreffen Sätze außerhalb der Fälle.

| Fall | Träger |
|---|---|
| `PRV-CT-160` | slice-683; `iam` slice-660 (U-66) |
| `PRV-CT-161` | slice-674; Löschen slice-666 (L-24), Verwerfen slice-676 (A-19), Merkmal slice-677 (N-16) |
| `PRV-CT-162`, `PRV-CT-170` | slice-673 |
| `PRV-CT-163` | slice-678 (X-26) |
| `PRV-CT-164` bis `PRV-CT-166` | slice-682; Lesesicht slice-656, Ablösung und `RETIRED` slice-659, `iam` slice-660 (U-67) |
| `PRV-CT-167` | slice-684; Lesesicht und `findings` slice-656, `iam` slice-660 (U-66) |
| `PRV-CT-168`, `PRV-CT-169` | slice-685; `iam` slice-660 (U-68) |
| `PRV-CT-171` bis `PRV-CT-173` | slice-686; Ablösung slice-659, `iam` slice-660 (U-67) |
| `PRV-CT-174`, `PRV-CT-175` | slice-691; Lesesicht slice-656 |
| `PRV-CT-180` | slice-687 |
| `PTC-CT-21` | slice-683 |
| `PTC-CT-22` | slice-541 |
| `PTC-CT-23`, `PTC-CT-24` | slice-681 |

**Eingrenzung:** Bei `PRV-CT-164` bis `-166` trägt slice-682 alles, was der gespeicherte Stand und das Ziel zeigen. Die
Lesesicht liegt bei slice-656, die beiden Läufe mit einer Ablösung bei slice-659. `PRV-CT-173` liegt ganz in slice-686
(AB-16 bis AB-22). Nichts ist doppelt, nichts offen.

### 2. Reihenfolge und Zwischenstände

- **Kette:** 541 → 681 → 673 → 675 → 674 → 678 → 671 → 666 → 676 → 677 → 682 → 691 → 667 → 663 → 683 → 684 → 685.
  Start und Bindung nach außen passen je Paar zusammen. Kein Slice braucht etwas Späteres.
- **slice-686** nennt im Start allein slice-657 und im Bestand auch slice-669. Das trägt: slice-657 verlangt slice-669.
- **Anlage ohne Nachweis:** In keinem Stand erreicht sie ein Zielsystem. slice-541 verlangt `PTC-CT-22`, slice-681
  zusätzlich `PTC-CT-24`; der Übergangsfall dazu nennt slice-681.
- **Löschen ohne Freigabe:** In keinem Stand. Bis slice-666 sendet die Bibliothek kein `DELETE`. Danach sperrt
  „Übernahme neben einer Löschfreigabe bis slice-691“ beide Richtungen und nennt LU-1, LU-8 und LU-11 als Ablösung.
- **Verlust eines Entzugs:** F-8 ist die einzige Stelle, und kein Zielsystem ist erreichbar. VW-2 löst sie ab, und
  „Fall → Ziel“ nennt sie.

### 3. Mutationen, Größe und Naht

**Mutationen:** Die roten Mutationen der sieben ADRs stehen in Zellen, die sie treffen, die zur Lesesicht in slice-656,
die zu `iam` in slice-660. Die Lücken nennen F-1 bis F-3.

**Größe und Naht:** Keine Teilung vorab. slice-682 (mit F-2 einunddreißig Zellen) und slice-686 (sechsundzwanzig) sind
die größten; ihre Zellen gehören je zu einem Ablauf. Wird einer im Bau zu groß, trägt diese Naht statt der genannten:

> **slice-682:** zuerst Ersatz- und Umbenennungsbefund am gespeicherten Stand, `releaseOwnership` bleibt
> `OPERATION_NOT_RELEASED`; danach Aufgeben und Wirkung zusammen. Sonst gälte ein neues Konto mit eigenem Merkmal nach
> dem Aufgeben als eigen und würde beschrieben (B-15).

> **slice-686:** zuerst Zweifel, erste Bestätigung und Abweisungen, die zweite Bestätigung bleibt
> `OPERATION_NOT_RELEASED`; danach Wirkung und Widerlegung zusammen. Sonst bliebe ein Entzug erledigt, obwohl das Objekt
> wieder erscheint.

> **slice-691:** LU-8, LU-9, LU-11 und LU-16 gehören zum ersten Teil. Sonst gelänge `adopt` neben einem laufenden
> Löschen.

> **slice-687:** BK-9 und BK-10 gehören zum ersten Teil. Sonst nähme eine Bindung ohne Klassen Bedarfe an.

Die Nähte in slice-681, 683, 684 und 685 tragen; der jeweilige Übergangsfall bleibt dann bis zum zweiten Teil stehen.

### 4. slice-691, falls die vorgelegte Entscheidung angenommen wird

Nimmt der Operator [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) nicht an, bleibt slice-691 mit F-1, wie er
ist. Nimmt er sie an, ändern sich fünf Zellen, und zwei Fälle brauchen einen Träger.

| Zelle | Änderung |
|---|---|
| LU-1 | Überholt ist jeder andere offene Auftrag, nicht allein der löschende |
| LU-7 | Das unabhängig zu entfernende Mitglied trägt der einschränkende Auftrag der Übernahme. Deckt die Freigabe es nicht: `ACCESS_DENIED`, der alte Auftrag bleibt |
| LU-8 | `WRITE_LOCKED` bei jedem anderen Auftrag in `IN_PROGRESS` oder `RECONCILING` |
| LU-11 | Die Sperre gilt, bis die Übernahme als Ganzes endet |
| LU-12 | Eine gescheiterte Übernahme bleibt offen, bis jemand verwirft oder eine neue Sollversion entsteht. So lange ist `RELEASE` gesperrt |

LU-2 bis LU-6, LU-9, LU-10, LU-13, LU-14 und LU-16 bleiben. LU-15 umfasst dann alle Aufträge der Aufnahme.

**Träger:** `PRV-CT-177` und `PRV-CT-178` gehören in einen eigenen Slice unmittelbar nach slice-691 und vor slice-667.
In slice-691 passen sie der Größe wegen nicht. Davon gehen ab: die eigene Ressource nach einer Ablösung an slice-659,
`ADD_MEMBER` ohne Nachweis an slice-684, der neue Wortlaut von `PRV-CT-182` an slice-690.

**Zwischenstand:** `adopt` entsteht schon in slice-673. Ohne die neuen Regeln läuft nach dem Verwerfen eines Auftrags
der andere am fremden Objekt weiter. Bei Annahme braucht slice-673 deshalb diesen Übergangsfall, den der neue Slice
ablöst:

> Abbruch einer Übernahme bis slice-NNN: `DISCARD` eines Auftrags einer offenen Übernahme ist
> `OPERATION_NOT_RELEASED`, auditiert; Aufträge und Übernahmeabsicht unverändert. Mutation: Der Auftrag wird verworfen,
> und der andere sendet weiter.

**Reihenfolge der Entscheidung:** slice-541 beginnt erst nach der Entscheidung über diese ADR. slice-691 wird also nie
gegen einen offenen Stand gebaut.

### 5. Zwei neue Zellen in slice-656

- **„Zähler nach der Wiederaufnahme“:** richtig. Die zwei Läufe treffen beide Richtungen der Mutation „allein einer wird
  zurückgesetzt“. Es fehlt die Freigabe aus `HELD` (F-7).
- **„Angaben vor dem nächsten Ausgang“:** richtig. Kein Übergang nach `IN_PROGRESS` oder `RECONCILING` leert die drei
  Angaben. Nach `RESUME` ist `waitingSince` immer leer, weil der Ausgang nach `QUARANTINED` es schon geleert hat; den
  gesetzten Wert prüft allein der Lauf mit der erneuten Übernahme. Er braucht deshalb ein belegtes Ziel als letzten
  Ausgang. Empfohlen: „eines Auftrags in `RETRYABLE` nach belegtem Ziel“.

## Negativbefunde

- slice-683: S-1 bis S-12 tragen `PRV-CT-160` und `PTC-CT-21` (a) bis (f) ganz; kein Befund.
- slice-684: Jeder Teilfall von `PRV-CT-167` ist verteilt; kein Befund.
- slice-685: VW-1 bis VW-13 tragen beide Fälle; kein Befund.
- slice-687: BK-1 bis BK-15 tragen `PRV-CT-180` ganz; kein Befund außer der Naht.
- slice-681: `DELETE` ohne `PTC-CT-23` zu senden ist richtig; SPEC-678 Nr. 1 nimmt es aus. K-10 prüft den Ersatz davor.
- slice-659, 663, 666, 667, 673 und 676, geänderte Teile: Verweise, Zellen und Ablösungen stimmen; kein Befund.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3, alle blockierend für ihren Slice |
| LOW | 4 |
| INFO | 1 |

## Verdikt

Kein Befund verlangt einen neuen Schnitt oder eine andere Reihenfolge.

| Slice | Befunde | Startreif bis auf die Baufreigabe |
|---|---|---|
| slice-681 | F-6 (LOW) | ja |
| slice-682 | F-2 (MEDIUM), F-4, F-5 (LOW) | nein; ja, sobald die Korrekturen zu F-2 und die Satztabelle stehen |
| slice-683, 684, 685 | keine | ja |
| slice-686 | F-3 (MEDIUM), F-4, F-5 (LOW) | nein; ja, sobald die Korrekturen zu F-3 und die Satztabelle stehen |
| slice-687 | F-5 (LOW) | ja |
| slice-691 | F-1 (MEDIUM), F-5 (LOW) | nein; ja, sobald LU-16 und die Satztabelle stehen und über [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) entschieden ist |
| geänderte Teile der übrigen | F-1 (Zeile in slice-658), F-7 (slice-656), F-8 (slice-541) | ja |

Werden die Korrekturen im Wortlaut übernommen, braucht es keine weitere Nachschau.
