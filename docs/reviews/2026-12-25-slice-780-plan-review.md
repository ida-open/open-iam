# Review-Report: Planreview slice-780 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-780 auf `main` `8274fd7c5`; verglichen mit den Zweigen der Slices in
`in-progress/`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 4 a) (1) bis (6), b) und g); SPEC-441 Nr. 4 f) (3); SPEC-124;
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md);
[ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md); Pläne slice-297, -641, -643, -652, -653;
`AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** nichts vom Gegenstand. `ProcessVersionHistory` kennt je Version Schreiber und geänderte Positionen und
verfolgt fremde Änderungen über Feldbelege zurück. Schritt, Parameter und Beleg einer Activity bringt slice-297.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Was die Parameter lasen, ist nirgends gespeichert. Der Plan führt das als Rückführung „blockiert“; der Fall tritt sicher ein. Direkt gelesene Positionen lassen sich aus Definition und Versionen herleiten, Lesungen über eine Relation nicht. Ohne Festlegung entscheidet der Implementer, was „nicht feststellbar“ ist. | SPEC-401 Nr. 4 a) (5) „Activity“ | Plan §4, Rückführungen · SPEC-124 | ja — Review | Festlegung fehlt |
| F-2 | MEDIUM | Schreibt eine Activity den Wert, den schon ein anderer gesetzt hat, bleibt sie ohne Wirkung: keine Version, kein Beleg, kein Eintrag. O behält dann den alten Wert, obwohl die sofortige Verarbeitung den neuen ergäbe. Beim `APPLY_COMMAND` trägt der Eintrag in `originalState` genau diesen Fall. Fällt die Wahl auf O, wirkt der überholte Wert, und ein Entzug kann ausbleiben. | SPEC-401 Nr. 4 a) (1) und (5), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | SPEC-124 · „`originalState` hält je `UPDATE_OBJECT` eines eigenen `APPLY_COMMAND`“ | ja — A7 | Spezifikationslücke |
| F-3 | MEDIUM | Ein Beleg mit leerem `fields` gilt heute in jeder Version als fehlende Herkunft, auch von einer anderen Instanz. Sobald slice-297 ihn schreibt, endet jeder Prozess mit `PROVENANCE_MISSING`, der eine Position liest, die ein anderer Prozess über `execute` schrieb, auch ohne Activity, etwa unter `RelationChanged.v2`. Heute gilt sie als fremd und wirkt. §6 nennt nur die eigene Activity. | SPEC-441 Nr. 4 f) (3), SPEC-401 Nr. 4 a) (5) | `ProcessVersionHistory.kt` · „fun changed“ | ja — A1 | Rückschritt durch Vorgänger |
| F-4 | MEDIUM | Der Plan betrachtet allein O. Auch N scheitert: Seine Rückverfolgung verlangt an jeder eigenen Version einen Feldbeleg. Ohne Änderung dort bleibt der erste Ausgang („N wirkt“) unerreichbar, und die Urheber fremder Änderungen an Parametern und Weg zählen nicht als hinzugekommen. | SPEC-401 Nr. 4 b), Nr. 4 a) (5) | `ProcessVersionHistory.kt` · „fun historicalFact“ | ja — A3, A5 | Zusage ohne Zelle |
| F-5 | MEDIUM | O7 und O15 fassen je mehrere Klassen in einer Zeile. Nicht genannt: fremde Änderung am Weg, an der Position vor und nach der Schreibung, zwischen Start und Abschluss; offene Eingabe; spätere eigene Schreibung; Bestand ohne `originalState`. | Modul 5, Ziel-Form Slice | Plan §3 | ja — Review | Matrix unvollständig |
| F-6 | LOW | `ObjectProcessObjectCommands.kt` und das Schreiben des Belegs stehen hier und in slice-297 (B7). `ProzessStandwahlPostgresTest.kt` ist überholt; slice-641 legt `ProzessEreignisgrundlageDurchstichTest.kt` an. | Modul 9, Schritt 4 | Plan §3 | ja — Review | Dateitabelle |

F-1 und F-2 brauchen je einen Satz der Spezifikation vor dem Start. F-3 geht an slice-297.

## Fragen an den Architect, mit Empfehlung

**Frage 1 (F-1): Woraus bestimmt der Kern die Eingänge einer Activity, und wann ist eine Änderung nicht feststellbar?**
Empfehlung: aus der gebundenen Definition und den Versionen, ohne neuen Speicher. Lesungen über eine Relation sind nicht
feststellbar; diese Grenze nimmt
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) schon hin („lässt sich
nicht feststellen …, hält die Instanz an“). Sie zu speichern, hülfe nur halb: Eine Änderung zwischen Ereignis und Start
bliebe unerkannt. Satz für SPEC-401 Nr. 4 a) (5) „Activity“, am Ende:

> Gelesen haben Parameter und Weg die Positionen des auslösenden Objekts, die ihre Ausdrücke in der gebundenen
> Definition nennen; zum Weg gehören die Bedingungen der Regeln, über deren Resultate er bis zur Activity verzweigte.
> Eine fremde Änderung an ihnen zählt vom Ereignis bis zu der Version, die die Activity schrieb, auch wenn sie erst nach
> dem Start der Activity geschah; an der geschriebenen Position zählt sie bis zur gesperrten Version. Ist ein Eingang
> auf O offen, ist es auch die Position. Nicht feststellbar ist eine fremde Änderung, wenn keiner dieser Belege sie
> zeigt und ein Parameter oder eine solche Bedingung über eine Relation oder ein berechnetes Attribut liest, für das (5)
> selbst nichts feststellt. Die Urheber der festgestellten Änderungen zählen für c).

**Frage 2 (F-2): Was gilt, wenn der Befehl einer Activity ohne Wirkung bleibt?**
Empfehlung: ein Eintrag in `originalState` mit `open`, allein wenn O an der Position nicht
den Wert der gesperrten Version trägt. Ohne fremde Änderung tragen beide denselben, und es braucht keinen.
Satz für SPEC-124, hinter „was der Schritt auf der Ereignisgrundlage ergab“:

> Bleibt ein `UPDATE_OBJECT` einer Activity am auslösenden Objekt ohne Wirkung (`NO_EFFECT`) und trägt O an einer
> genannten Position nicht denselben typisierten Wert wie die gesperrte Version, entsteht für sie im Abschluss ein
> Eintrag mit `open`, den Urhebern des Befehls und den fremden Urhebern der Position in `adoptedCauses`.

Den Eintrag schreibt der Abschluss, also Code aus slice-297; gebaut wird er hier (A7).
Eine ADR ist aus meiner Sicht nicht nötig: Beide Sätze führen
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) aus.

## Wortlaut §1

Ziel und Ausschlüsse bleiben. „Ist“ ersetzen:

> **Ist:** Den Beleg an der Version schreibt `execute` mit slice-297 (B7), der auch die Schreibung einer anderen Instanz
> als fremd liest. An der eigenen verlangen beide Kandidaten einen Feldbeleg; eine solche Position endet mit
> `PROVENANCE_MISSING`.

Ausschluss ergänzen:

> - Keine Feststellung an berechneten Attributen — slice-643. Bis dahin gilt ein Parameter, der eines liest, als nicht
>   feststellbar.

## Wortlaut §2, Liefer-Punkte

> - [ ] **Eingaben:** Ohne fremde Änderung an Position, Parametern und Weg lesen beide Kandidaten den Wert der Activity;
>       mit einer ist die Position offen, ohne Feststellung fehlt die Herkunft (A2 bis A6, A8, A9).
> - [ ] **Ohne Wirkung:** Ein Befehl ohne Wirkung nach einer fremden Änderung hinterlässt einen offenen Eintrag (A7).

## Wortlaut §3

**Matrix** (`ObjectChanged.v2`; Regelschritt r1 über `p`, Activity mit Parameter `q`, sie schreibt `s`; danach liest ein
Schritt `s`; U ist die betroffene Person, X unbeteiligt). A1 geht an slice-297.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A2 | keine fremde Änderung; eine an einem Attribut, das niemand las | O und N gleich, O trägt den Wert der Activity mit deren Version; kein `PROVENANCE_MISSING` | Unit, E2E | leeres `fields` gilt als fehlende Herkunft; jede fremde Version zählt |
| A3 | U ändert nach dem Ereignis je einzeln: `q`; `p`, auch mit gleichem Regelresultat; `s` vor der Activity; `s` nach ihr; der nächste Befehl ist `END_ASSIGNMENT`, eigener Lauf mit `ASSIGN_ROLE` für U | `s` auf O offen, U hinzugekommen; der Entzug wirkt, keine Rolle für U | Unit; `q` auch E2E | nur die Position zählt; Weg zählt nicht; `s` nach der Activity übersehen; O liest den Wert des Ereignisses |
| A4 | U ändert `q` nach dem Start und vor dem Abschluss; U ändert `q` nach dem Abschluss | offen; nicht offen | Unit | Grenze am Start; Grenze an der gesperrten Version |
| A5 | wie A3 mit X; der nächste Befehl betrifft U nicht als hinzugekommen | N wirkt mit `FOREIGN_CHANGE`, die Urheber der Änderung stehen an der Wirkung | Unit | N verlangt einen Feldbeleg; Urheber fehlen |
| A6 | `q` hat ein eigener `APPLY_COMMAND` geschrieben: auf O bekannt, auf O offen; `q` hat eine frühere Activity geschrieben, mit und ohne fremde Änderung an deren Parameter | bekannt: wie A2; sonst offen, über beide Stufen | Unit | Offenheit endet an der Activity; nur eine Stufe |
| A7 | X setzt `s` auf den Wert, den die Activity danach schreibt (`NO_EFFECT`); dasselbe ohne fremde Änderung | Eintrag mit `open`, `s` offen; ohne sie tragen O und N denselben Wert, kein Eintrag | Unit, E2E | kein Eintrag; Eintrag bei jedem `NO_EFFECT` |
| A8 | kein Beleg einer fremden Änderung, und a) ein Parameter liest über eine Relation, b) die Bedingung von r1, c) ein berechnetes Attribut; d) wie a), aber U hat `s` geändert | a) bis c) `FAILED` mit `PROVENANCE_MISSING`, die Rolle bleibt; d) offen | Unit | gilt als „keine Änderung“; gilt als offen; Relation geht vor festgestellter Änderung |
| A9 | danach schreibt ein `APPLY_COMMAND` `s`; zwei Befehle derselben Activity schreiben `s`; Folgeinstanz liest `s` der Elterninstanz; Bestandsinstanz ohne `originalState` | der Eintrag gilt; der zweite Wert gilt; fremd; `PROVENANCE_MISSING` wie bisher | Unit | Activity überdeckt den Eintrag; erster Wert; Elterninstanz gilt als eigen |

**Satztabelle**

| Satz | Ausgang |
|---|---|
| (5) „Activity“: Eingänge, ohne, mit, nicht feststellbar | A2; A3, A4, A6; A8 |
| ebenda, neu: Definition als Quelle, Zeitraum, offener Eingang, Urheber für c) | A3 bis A6, A8 |
| ebenda: berechnetes Attribut als Eingang | A8 c); Feststellung: Ausnahme, slice-643 |
| (5): fremd ist, was nicht diese Instanz schrieb | A3, A9; andere Instanz über `execute`: slice-297 (A1) |
| b): Urheber über eigene Zwischenschreibungen | A5 |
| (6): Bestand | A9 |
| SPEC-124, neu: Eintrag ohne Wirkung | A7 |
| SPEC-441 Nr. 4 f) (3): Beleg bei `execute` | Ausnahme: slice-297 B7 |
| [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht …“, Teil Activity | A3, A5 |
| DoD Eingaben / Ohne Wirkung | A2 bis A6, A8, A9 / A7 |

**Dateitabelle**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessVersionHistory.kt` | update | eigene Version einer Activity als belegte Tatsache mit ihren Eingängen, für O und N |
| `ProcessStandwahl.kt` | update | Eingänge aus Parametern und Weg der gebundenen Definition |
| Klasse des Abschlusses aus slice-297, `OriginalStateRecording.kt` | update | Eintrag bei `NO_EFFECT` (A7) |
| neue Testklasse in `blf-process` | neu | Zellen der Stufe Unit |
| `ProzessEreignisgrundlageDurchstichTest.kt` (aus slice-641) | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/auftraege-und-warteschlangen.md` | update | Halt mit `PROVENANCE_MISSING`, wenn ein Parameter über eine Relation liest |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

`ObjectProcessObjectCommands.kt` entfällt. **Größe:** etwa 4 Kotlin-Dateien im Hauptquelltext (Schätzung), kein Schnitt.

## Wortlaut §4

> **Start:** slice-297 liegt in `done/` (und mit ihm slice-641). Die Sätze zu SPEC-401 Nr. 4 a) (5) „Activity“ und
> SPEC-124 stehen auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
> `ProcessVersionHistory.kt` oder `OriginalStateRecording.kt` (Ort: die Pläne in `in-progress/`). Der Nutzer gibt den
> Bau eigens frei.

Die Rückführung „blockiert“ entfällt mit Frage 1, ebenso „O15 geht als eigener Slice voraus“. **Früher geht es nicht:**
Schritt, Parameter und Beleg entstehen erst in slice-297. slice-643 ist kein Vorgänger.

## Nachträge an andere Pläne

- **slice-297**, Zelle A1 neben B7, Datei `ProcessVersionHistory.kt`: „Eine andere Instanz schreibt eine Position über
  `execute`, je unter `RelationChanged.v2` und aus einer Activity; ein Prozess unter `ObjectChanged.v2` liest sie“ —
  fremde Änderung mit ihren Urhebern, der Entzug wirkt, kein `PROVENANCE_MISSING`; Unit und E2E. Rot: leeres `fields`
  gilt als fehlende Herkunft.
- **slice-643:** Zelle „Parameter einer Activity liest ein berechnetes Attribut“: Es gilt die Feststellung nach (5)
  statt „nicht feststellbar“; A8 c) ändert sich.
- **slice-641:** in der Satztabelle `processWrite` bei `execute` auf slice-297 zeigen lassen.
- **slice-653:** keine Änderung; `ownWrites` kommt danach und ersetzt A7 nicht.

## Negativbefunde

- Eine Activity, die ein anderes Objekt schreibt, berührt O des auslösenden Objekts nicht.
- Verzicht auf neue Felder am Beleg: Die Definition der Instanz ist gebunden und bleibt ladbar.
- §6, Risiko zur eigenen Activity: richtig beschrieben; kein Recht entsteht.
- Lage in Welle 4 und die Bindung vor slice-653 stimmen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Festlegung fehlt · Spezifikationslücke · Rückschritt durch Vorgänger · Zusage ohne Zelle · Matrix
unvollständig · Dateitabelle

## Verdikt

**Baubar: nein**, bis die zwei Sätze stehen und slice-297 gebaut ist. A1 gehört in slice-297, bevor dessen Bau beginnt.
