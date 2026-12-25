# Review-Report: SPEC-401 Nr. 4 a) (5), Vergleich an pseudonymisierten Eingängen einer Activity — 2026-12-25

**Review-Art:** Design — ein Ergänzungssatz gegen Entscheidung, Lastenheft und die umgebenden Regeln.

**Gegenstand:** Satzentwurf zu `spec/specification.md`, SPEC-401 Nr. 4 a) (5) „Activity“, Ende von „Fremd geändert“,
auf `main` e348b7acc: „An einem pseudonymisierten Attribut entscheidet das der Vergleich nach SPEC-238 Nr. 1; ist er
nicht entscheidbar, gilt der Eingang als fremd geändert.“ Dazu die vorgeschlagene Testzelle.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-401 Nr. 4 a) bis g) und k), SPEC-238 Nr. 1, SPEC-124, SPEC-441 Nr. 4 f) (3), SPEC-456 Nr. 5, SPEC-457 Nr. 5 a)
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- Plan slice-780, Matrix A2 bis A14
- `AGENTS.md` (Hard Rules)

**Nicht gefahren.** Kein Test und kein Gate; die Aussagen zur roten Mutation sind aus dem Text abgeleitet, denn den
Code zu slice-780 gibt es noch nicht.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Satz erklärt auch einen Eingang für fremd geändert, den niemand geändert hat. Nach SPEC-238 Nr. 1 e) ist der Vergleich ohne lesbaren Schlüssel auch dann nicht entscheidbar, wenn beide Seiten dieselbe Position nennen. Szenario: Die Activity schreibt das stabile Attribut `s`; `s` ist damit selbst Eingang. O und die Version vor dem Befehl tragen es beide aus der Ereignisversion, und der Schlüssel ist vernichtet: `s` ist offen. Der nächste `BRANCH` liest `exists(s)` und `p`, und U hat `p` geändert: Statt des Wegs von O folgt ein Entzug im Zweifel oder `FAILED`, was die sofortige Verarbeitung nicht ergäbe. | [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 5 „Jede offene Position setzt eine fremde Änderung … voraus“; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · SPEC-401 Nr. 4 a) (5) „Ohne fremde Änderung nach dem Ereignis ist keine Position offen“ | nein — kein Gate liest den Widerspruch; die Gegenzelle unten belegt ihn | Unentscheidbarer Vergleich ersetzt den Beleg der Version |
| F-2 | MEDIUM | Die vorgeschlagene Testzelle nennt keinen Aufbau, in dem ihre Mutation rot wird. Schrieb nach dem Ereignis ein Fremder die Position, gilt sie schon wegen „auf eine fremde Änderung zurückgeht“ als fremd geändert; „Vergleich gilt als gleich“ bleibt dann grün. Schrieb niemand, ist die Erwartung „offen“ falsch (F-1). | Maintainability, Prüfform der Zusage | Testzelle im Auftrag; slice-780, A3 und A11 | ja — die Mutation im Unit-Fall | Rote Mutation durch zweite Bedingung verdeckt |
| F-3 | LOW | „das“ steht am Ende des Punkts hinter den Sätzen über Bedingungen und berechnete Attribute; gemeint ist allein der Wertvergleich aus dem ersten Satz. | Maintainability | SPEC-401 Nr. 4 a) (5) „Fremd geändert“ | nein | Bezug eines Pronomens unklar |
| F-4 | LOW | Dieselbe Lücke wie beim Satz für eigene Schreibungen besteht an weiteren Vergleichen typisierter Werte: Nr. 4 a) (4) erster Punkt, (5) „Festgestellt“ erster Satz und k) (1) dritter Fall sagen nicht, was bei einem nicht entscheidbaren Vergleich gilt. Die Klasse braucht eine Abdeckung aller Stellen, keine dritte Einzelkorrektur. Sie blockiert diesen Satz nicht. | Maintainability | SPEC-401 Nr. 4 a) (4), (5), k) (1) | nein | Folge eines nicht entscheidbaren Vergleichs fehlt |
| F-5 | INFO | Schon heute gilt ein Eingang ohne fremde Änderung als fremd geändert, wenn ein Schritt bei gleichen Kandidaten ausgelassen wurde (k) (1) fünfter Fall): O trägt den Wert, das Objekt nicht. Der Satz ändert daran nichts; der Verfasser prüft, ob das zu (5) erster Satz passt. | SPEC-401 Nr. 4 k) (1), (2) | SPEC-401 Nr. 4 a) (5) „Fremd geändert“ | nein | Abweichung ohne fremde Änderung |

## Antworten auf die Prüffragen

**Entzug und Gewährung.** Hat jemand etwas geändert, ist „fremd geändert“ die richtige Folge. Die Position ist offen;
ein Entzug wirkt auf N oder im Zweifel. N gewährt nur, wenn niemand Hinzugekommenes betroffen ist. „Nicht feststellbar“
führte dagegen nach g) zu `FAILED`, und der Entzug bliebe aus. „Gleich“ gäbe O den Wert der Activity und könnte eine
Gewährung erleichtern. Ohne jede Änderung gilt das nicht (F-1).

**Urheber.** Der Vergleich selbst liefert keine Identität, auch kein `unknown`. Wer zählt, folgt weiter aus den Belegen:
den `causes` der Fremdversionen nach b) und `adoptedCauses` eines ausgelassenen Schritts. Die Prüfung auf eigene
Vorteile nimmt nach d) die Urheber des gewählten Kandidaten, beim Entzug im Zweifel die von O und N. Der Satz sperrt
sie nicht fälschlich und öffnet sie nicht. Eine zusätzliche Regel zu Urhebern ist nicht nötig.

**Verweis.** SPEC-238 Nr. 1 ist richtig und umfasst c) für ausgerechnete und d) für gespeicherte Werte. Ein Ausfall nach
f) ist kein nicht entscheidbarer Vergleich: Er bleibt `PSEUDONYMIZATION_UNAVAILABLE` und wird ohne Versuch wiederholt.

**Satz für eigene Schreibungen.** Er hat das Problem aus F-1 nicht: Dort ist schon eine Position offen, und verglichen
wird ein neu gebildeter Wert, nicht zweimal dieselbe Version.

**Folgestellen.** SPEC-124, SPEC-456 und SPEC-441 Nr. 4 bleiben unverändert. `open` und die Einträge entstehen wie
bisher, der Beleg in `ownOverlays` ändert sich nicht, und `changedAttributeIds` nennt eine pseudonymisierte Position
auch bei gleicher Form. Darauf stützt sich der zweite Satz unten.

**Lastenheft.** Unberührt. Mit dem Wortlaut unten ist
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) gewahrt.

## Endgültiger Wortlaut

Am Ende von „Fremd geändert“, nach „zählt sie.“:

> Ob O an einem pseudonymisierten Attribut einen anderen Wert trug, entscheidet der Vergleich nach SPEC-238 Nr. 1; ist
> er nicht entscheidbar, gilt der Eingang als fremd geändert. Trägt O den Wert einer Objektversion und nennt keine
> spätere Version vor dem Befehl die Position, ist es ohne Vergleich derselbe Wert.

Historienzeile:

```text
| 2026-12-25 | Schreibung einer Activity, pseudonymisierter Eingang: Ob O einen anderen Wert trug, entscheidet der Vergleich über die Gleichheitsformen; ist er nicht entscheidbar, gilt der Eingang als fremd geändert. Hat seit der Version, deren Wert O trägt, niemand die Position geschrieben, ist es derselbe Wert, auch nach der Vernichtung des Schlüssels (SPEC-401 Nr. 4 a) (5)) ([LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-50](lastenheft.md#lh-fa-50--berechtigungsmodell)) |
```

## Testzellen

Beide Zellen der Stufe Unit, `s` ist `DETERMINISTIC`, der lesende Schritt verwendet `exists(s)`. Ein Vergleich mit `eq`
im lesenden Schritt endete selbst mit `EVALUATION_ERROR` und verdeckte das Ergebnis.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| a) nicht entscheidbar | wie A11: U ändert die Quelle von `s`, ein früherer Schritt lässt `s` aus (`omitted`), O trägt den ausgerechneten Wert, das Objekt den der Ereignisversion; danach schreibt die Activity `s`, ihre übrigen Eingänge sind unverändert; der Schlüssel der gespeicherten Form ist zwischen Ereignis und Lesen vernichtet | `s` offen | nicht entscheidbar gilt als gleich |
| b) dieselbe Version | niemand schreibt `s` oder einen anderen Eingang vor dem Befehl; derselbe Schlüssel ist vernichtet; U ändert allein `p`, das der lesende `BRANCH` neben `s` liest | `s` bekannt, O wirkt nach c), kein `REVOKED_IN_DOUBT`, kein `PROVENANCE_MISSING` | der Vergleich läuft auch bei derselben Version |

Zelle a) gehört zu dem Slice, der A11 trägt (slice-780 oder slice-699), Zelle b) zu slice-780. Ein `TOKENIZED`-Attribut
eignet sich für a) nicht: Ein ausgerechneter Wert ohne Tresoreintrag ist dort jeder gespeicherten Form ungleich
(SPEC-238 Nr. 1 c)), der Vergleich also entscheidbar.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: kein Verweis auf Entscheidung, Slice oder Commit im Satz und in der Historienzeile | geprüft, ohne Befund |
| Ausfall des Schlüsselbestands gegen nicht entscheidbaren Vergleich | geprüft, ohne Befund |
| Urheber für c) und d), Prüfung auf eigene Vorteile | geprüft, ohne Befund |
| SPEC-124, SPEC-441 Nr. 4 f), SPEC-456 Nr. 5, SPEC-457 Nr. 5 a) als Folgestellen | geprüft, ohne Befund |
| Lastenheft | geprüft, keine Änderung nötig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen:** Unentscheidbarer Vergleich ersetzt den Beleg der Version · Rote Mutation durch zweite Bedingung
verdeckt · Bezug eines Pronomens unklar · Folge eines nicht entscheidbaren Vergleichs fehlt · Abweichung ohne fremde
Änderung

## Verdikt

**Nicht frei** im vorgelegten Wortlaut (F-1). **Frei** mit dem endgültigen Wortlaut und den beiden Testzellen oben; eine
weitere Nachschau ist bei wörtlicher Übernahme nicht nötig. F-4 und F-5 gehen an den Verfasser oder einen Folge-Slice.

**Übergabe:** dieser Report an den Architect (Satz und Historienzeile) und den Planner (Zellen in slice-780 bzw. beim
Träger von A11).

## Nachschau

**Gegenstand:** `spec-401-vergleich.patch`, `-historie.txt` und `-planwortlaut.md` gegen `main` 71fc1de3b. Der Architect
regelt die Klasse aus F-4 jetzt in einer Regel, SPEC-401 Nr. 4 a) (8), mit Verweisen; dazu F-5 und ein Satz in SPEC-241.
Weiter gelesen: [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), SPEC-486 Nr. 1 und die
Pläne slice-643, slice-699, slice-703, slice-739, slice-780, slice-787. Kein Test gefahren; Mutationen sind hergeleitet.

**Stand der Befunde:** F-1 bis F-5 sind behoben. F-1 und F-4 schließt (8), F-2 schließen A15 und A16, F-3 entfällt mit
dem Verweis, F-5 regeln der erste und zweite Satz von (5).

| Stelle | Nicht entscheidbar heißt | Dieselbe Version heißt | Ergebnis |
|---|---|---|---|
| (2) und eigene Schreibung | Eintrag nennt die Eingaben; an einer offenen Stelle bleibt die Position offen | entfällt, O rechnet den Wert neu aus | richtig |
| (4) erster Punkt | weiter zu Punkt 2: ohne fremde Änderung gesperrte Version, mit einer offen | Wert der Ereignisversion | richtig, kein falsches „offen“ |
| (5) „Festgestellt“ | festgestellt, also offen; Entzug im Zweifel bleibt möglich | kein Beleg | richtig |
| (5) „Activity“ | Eingang fremd geändert, Position offen | bekannt | richtig |
| k) (1) dritter Fall | verschieden, der Prozess läuft weiter und vergibt nichts | kein Unterschied, gescheiterter Versuch | richtig |

**Reihenfolge.** Die Punkte von (8) stehen richtig: Die Version geht dem Vergleich vor, der fehlende Wert den Formen,
und ein Ausfall entscheidet nichts.

**Bestandsversionen.** Fehlt `changedAttributeIds`, steht nichts fest, und es wird verglichen. Bei einem gewöhnlichen
Attribut ist das Ergebnis dasselbe. Ein falsches „offen“ bleibt allein bei Bestandsversion, pseudonymisiertem Attribut
und vernichtetem Schlüssel zugleich möglich. Das führt nie zu einer leichteren Gewährung und ist hinnehmbar.

**Ausnahmen (6) und c).** Zu Recht. In c) stehen auf beiden Seiten ausgerechnete Klartexte derselben Transaktion; ein
gespeichertes Pseudonym ist nach SPEC-238 Nr. 1 kein Feldwert. (6) hat für eine ungeklärte Wirkung mit g) eine eigene
Folge. k) (1) dritter Fall gilt auch ohne `originalState`, und (8) nennt k) (1) ausdrücklich.

**Entscheidungen.** Keine Folge-ADR nötig.
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 5 kannte das
Auslassen nicht; [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) ergänzt sie
ausdrücklich, lässt auch bei gleichen Kandidaten aus und gibt O danach einen anderen Wert als dem Objekt. Der neue Satz
spricht diese Folge aus.

**SPEC-241.** Richtig. Er passt zu SPEC-486 Nr. 1 („höchstens eine Gruppe“), Nr. 1 a) und Nr. 5 und begrenzt den
fälligen Abgleich nicht. Die Vertragsfälle des Ports bleiben mit einer Gruppengröße von 1 erfüllbar.

**Zellen.** A15, A16, C21 bis C24, U11, O23 und B18 d) haben eine Erwartung, die ihre Mutation rot macht. A17 hat sie
allein mit der Ergänzung aus N-2.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | „hinzugekommen ist dadurch allein, wer es nach `adoptedCauses` … ist“: Nach k) (2) stehen dort die Urheber von N, nach SPEC-124 die aus fremden Änderungen. Nach der ersten Lesart zählte auch, wer die Angabe lange vor dem Ereignis setzte, und ein Prozess ohne fremde Änderung könnte mit `FAILED` enden. Die Unschärfe bestand vorher. | SPEC-124, SPEC-401 Nr. 4 k) (2) | SPEC-401 Nr. 4 a) (5) Satz 2 | nein | Menge an zwei Stellen verschieden beschrieben |
| N-2 | LOW | A17 sagt nicht, dass der nächste Befehl kein Entzug ist und dahinter ein Entzug aussteht. Ohne ausstehenden Entzug wird nicht ausgelassen; ist der nächste Befehl selbst der Entzug, wirkt N ohnehin, und die zweite Mutation bleibt grün. | SPEC-401 Nr. 4 a) (5), k) (1) | Planwortlaut, A17 | ja — Mutation im Unit-Fall | Aufbau der Zelle unvollständig |
| N-3 | LOW | Die bedingten Träger stehen nur auf der abgebenden Seite: slice-787 nennt A15 nicht. Die Liefer-Punkte von slice-780, slice-643 und slice-703 zählen ihre Zellen auf, die neuen fehlen dort. | Maintainability | Planwortlaut, slice-787, slice-780, slice-643, slice-703 | nein | Träger ohne Gegeneintrag |
| N-4 | INFO | Zwei Aufbauten sind wörtlich nicht herstellbar. C22: Ein Befehl kann das Pseudonym `m.s` nicht lesen. O23: O und N lesen Relationen in einem Lesestand; allein über die Relation ergeben sie denselben Klartext. | SPEC-238 Nr. 1, SPEC-457 Nr. 5 a) | Planwortlaut, C22 und O23 | nein | Aufbau der Zelle unvollständig |

**Wortlaut zu den Befunden:**

- N-1, k) (2) letzter Satz: „… mit `omitted` und in `adoptedCauses` den Urhebern, die N aus fremden Änderungen führte
  (SPEC-124).“
- N-2, A17 nach „nennt U ohne Vorteil“: „und ist kein Entzug; ein Entzug steht dahinter noch aus“.
- N-3, slice-787 §3: „A15 aus slice-780, falls slice-780 und slice-699 vorher in `done/` liegen“; Liefer-Punkte um A15
  bis A17, C21 bis C24 und U11 ergänzen.
- N-4, C22: „schreibt in `s` als Literal den Klartext, den auch `m.s` trägt“. O23: „aus einem `if` über eine direkt
  gelesene Angabe und einen Wert über eine Relation; U ändert die direkt gelesene Angabe“.

**Summary der Nachschau:** HIGH 0 · MEDIUM 0 · LOW 3 · INFO 1.

**Verdikt der Nachschau:** **Frei: ja.** Der Text darf wie vorgelegt übernommen werden. N-2 bis N-4 gehören in den
Planwortlaut, bevor die Slices starten; N-1 entscheidet der Architect.

**Gegenlesen von r2** (`spec-401-vergleich-r2.patch` samt Historie und Planwortlaut): **Frei: ja**, N-1 bis N-4
sind übernommen. Kein Urheber geht verloren: Die Prüfung auf eigene Vorteile liest nach k) (3) die Mengen von
O und N selbst und nie `adoptedCauses`, und die Folgeinstanz nimmt ihre Urheber nach f) aus den Versionen; das
Feld zählt allein für c), und die Urheber des Ereignisses sind dort ohnehin nicht hinzugekommen. Eine
Folge-ADR ist nicht nötig: „Urhebern von N“ und „steht auch dann“ stehen in
[ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) allein im Entwurf des
Spezifikationstexts; die Entscheidung in deren Nr. 4 bleibt unberührt. R16 wird unter allen drei Mutationen
rot, in (c) nur, wenn nicht W das Ereignis auslöste; „das Ereignis löste X aus“ gehört deshalb in den
Aufbau (LOW, blockiert nicht).
