# Review-Report: Vermerk der Neuberechnung (slice-618, slice-619) — 2026-12-23

**Review-Art:** Design — Spezifikationsentwurf gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** Zweig `spec-vermerk` @ `b4bd5d53f` (nicht auf `main`), verglichen mit `cccec450f` auf `main`; allein
`spec/specification.md`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Pläne slice-618 und slice-619 (Zweig `plan-start`, noch nicht an den Entwurf angepasst; das ist kein Befund)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l), m) ·
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) ·
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md)
- slice-582, Plan und Code @ `7a54c7864` (nicht auf `main`)
- `AGENTS.md` (Hard Rules)

**Suche nach weiteren Stellen derselben Festlegung:** `rewritten`, `RecalculationBlock`, „Vermerk“, `POL-E2E-05[678]`,
„26 Operationen“ in `spec/`; gelesen: SPEC-004 i) bis l),
[LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation), SPEC-125 b) bis e), SPEC-340 Nr. 1 bis 5,
SPEC-386, SPEC-388 Nr. 4 und 5, SPEC-402, SPEC-403, SPEC-441 Nr. 4 f) und g) und Nr. 6, SPEC-994, SPEC-998,
`E2E-063`, `E2E-064`, `POL-E2E-037`, `POL-E2E-047`, `POL-E2E-057`, `POL-E2E-058`.

**Namen in den Abläufen** wie in `POL-E2E-058`: A ist das berechnete Attribut mit Vermerk, E1 und E2 sind seine
Eingaben, U ist der Urheber im Vermerk; C, D, V, W und X sind andere Personen. R1 ist `rewrittenBy` von E1.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Hält der Vermerk ein Ergebnis allein zurück und gilt die geänderte Eingabe nicht als neu geschrieben, steht ihr Urheber danach weder in `causes` noch in `rewrittenBy`. Er darf den Wert bestätigen, und ein `unknown` hindert das Bestätigen nicht (Ablauf 1). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und m) | `spec/specification.md` · „Ergebnis ändert weder `causes` noch `jobs` noch eine Urhebermenge“ | nein — es fehlt ein Fall | Urheber eines Beitrags geht am Vermerk verloren |
| F-2 | HIGH, blockiert | Die Schlussprüfung nimmt allein Auftrag, offene Urheber und `rewrittenBy`. Wer ohne geführte Eingabe beitrug, durch eine Aktivierung oder einen verworfenen Auftrag, wird mit den bisherigen `causes` weggelassen und gewinnt den Vorteil (Ablauf 2). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), „Negative (Aktivierung ohne zwei Personen)“ | `spec/specification.md` · „und denen in `rewrittenBy` jeder Eingabe, ohne die bisherigen `causes`, besteht“ | nein — es fehlt ein Fall | Urheber eines Beitrags geht am Vermerk verloren |
| F-3 | HIGH, blockiert bis zur Entscheidung des Operators | Eine berechnete Eingabe, über die U beitrug, gilt nie wieder als neu geschrieben, weil ihre Urhebermenge nur wächst. Ohne Identitätsverwaltung bleibt A damit dauerhaft unbestimmt, wenn nicht wieder `baseline` herauskommt (Ablauf 3). | [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6 und Tabelle der hingenommenen Folgen, erste Zeile | `spec/specification.md` · „bei einer berechneten Eingabe die der Urhebermenge ihrer Position“ | nein | Rückweg entgegen angenommener ADR verengt |
| F-4 | MEDIUM, blockiert | Vier neue Zusagen haben keinen Prüffall: Löschen des Objekts einer Eingabe als Änderung; Vereinigen statt Ersetzen von `rewrittenBy` bei berechneten Eingaben; `rewrittenBy` endender und nicht `causes` bestehender Vermerke im Ereignis; kein `checked` beim Zurückschreiben (Folge in Ablauf 4). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); Regel „Zusage ohne Prüfform“ | `spec/specification.md` · „Das Löschen des Objekts einer Eingabe ist eine Änderung jedes seiner“; „jedes Vermerks, der mit ihr endet“; „auch nicht beim Zurückschreiben einer“ | nein | Zusage ohne Prüfform |
| F-5 | MEDIUM | Trägt eine Berechnung `unknown`, kommen alle gelesenen Eingaben in den Vermerk, auch solche ohne offenen Eintrag. Beim Ergänzen sind sie nach dem Wortlaut sofort `rewritten`, mit `rewrittenBy` ohne Urheber; ein `CauseSet` ohne `origins` lässt sich nicht bilden. Beim Anlegen sagt der Text nichts zum Anfangswert. | SPEC-402 Nr. 1 und Nr. 8 | `spec/specification.md` · „`rewrittenBy` sind dann die Urheber dieser Einträge“ | nein | Randfall leere Menge offen |
| F-6 | MEDIUM | Das Ereignis trägt die offenen Urheber aller Eingaben der ganzen Berechnung, auch die eines Attributs, das sich nicht änderte. Ein Prozess, der allein ein anderes Attribut liest, scheitert dann an einem fremden `unknown` (Ablauf 5). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „Auftrags, vereinigt mit denen der offenen Einträge aller Eingaben, die die Berechnung las“ | nein | Urhebermenge weiter als die Wirkung |
| F-7 | MEDIUM | Ob das Anlegen, Erneuern oder Bestätigen eines Ruheeintrags eine Änderung der geführten Relation ist, bleibt offen. SPEC-386 Nr. 8 e) führt es als Eingang, Nr. 9 a) (1) nennt allein Anlegen und Entfernen. In der engen Lesart bleibt R = {C}, nachdem U die Beziehung bestätigt hat, und Us Beitrag wird nicht geprüft. | SPEC-386 Nr. 8 e), SPEC-340 Nr. 5 | `spec/specification.md` · „durch Anlegen oder Entfernen der Relation von derselben Quelle zum selben Ziel, wenn“ | nein | Zwei Lesarten |
| F-8 | MEDIUM | slice-582 passt nur, wenn er vor dem Entwurf auf `main` kommt. Danach widersprechen ihm Zelle V6 („Vermerk unverändert“), Zelle W6 (`rewritten` ohne `rewrittenBy` beendet den Vermerk) und `RecalculationBlockNotes.extend`, das `rewritten` beim Ergänzen zurücksetzt. | slice-582 §3 | `spec/specification.md` · „Eingabe ändert das Ergänzen `rewritten` nicht“ | ja — die Fälle von slice-582 gegen den neuen Wortlaut lesen | Reihenfolge zweier Änderungen |
| F-9 | LOW | In `POL-E2E-058` (h) wird die Mutation nur rot, wenn der Vermerk E1 und nicht B1 führt. Liegt E1 am selben Objekt wie A, rechnet ein Auftrag beide, B1 von U ist geführt, und der Fall bleibt auch mit der Mutation unbestimmt. | SPEC-399 | `spec/specification.md` · „(h) E1 ist berechnet aus B1 und B2“ | ja — Lauf mit der Mutation | Fall trennt die Mutation nicht |
| F-10 | LOW | SPEC-004 j) vereinigt die Urhebermenge, wenn die Berechnung „den Vermerk ergänzt“. Ein zurückgehaltenes Ergebnis ergänzt ihn jetzt um Eingaben, soll aber keinen Stand schreiben. SPEC-125 nennt die Wirkung einer Löschung auf Vermerke anderer Objekte nicht. | SPEC-004 j), SPEC-125 d) | `spec/specification.md` · „`UndeterminedValue` setzt oder den Vermerk ergänzt oder beendet“ | nein | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-11 | INFO | Bestand, nicht aus diesem Entwurf: Lässt der Vorrang nach SPEC-004 j) alle Ergebnisse eines Auftrags aus, entfällt sein offener Eintrag. Läuft der Auftrag aus der Aktivierung danach, kennt er den Urheber dieser Änderung nicht mehr. Nicht an Code geprüft. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „Auch wenn alle Ergebnisse ausgelassen wurden“ | nein | Urheber eines Beitrags geht am Vermerk verloren |

F-1, F-2 und F-11 gehören zu **einer Klasse**: Ein Urheber trug zum Wert bei, und die Prüfung oder das Bestätigen kennt
ihn nicht mehr. Die Korrektur soll jede Art von Beitrag abdecken: Eingabe geführt oder nicht, neu geschrieben oder
nicht, Ergebnis mit Vorteil, über der Grenze oder allein zurückgehalten, Auftrag verworfen, Aktivierung.

### Ablauf 1 zu F-1

1. A ist unbestimmt, `causes` = {U}, E1 und E2 stammen von U.
2. Eine Änderung mit `unknown` setzt E1 auf einen Wert, mit dem A niemandem etwas gibt. E1 ist nicht neu geschrieben.
   Das Ergebnis wird allein zurückgehalten, also kommt `unknown` nicht in `causes`.
3. C ändert E2. A gäbe jetzt X ein Recht. Geprüft wird mit {C, U}; X gehört nicht dazu, das Ergebnis wird wieder allein
   zurückgehalten.
4. D bestätigt. `causes` = {U}, R2 = {C}, kein `unknown`: Das Bestätigen gelingt ohne die zwei Personen nach SPEC-994.
   Nach m) kann aber jede Person die Änderung aus Schritt 2 bewirkt haben, auch D.

Mit bekannten Urhebern: E1 ist berechnet aus B1 (von U) und B2. W ändert B2, A gibt danach niemandem etwas. E1 ist wegen
U nicht neu geschrieben, W steht nirgends. Ändert C danach E2 so, dass A zu Gunsten von U wirkt, darf W bestätigen,
obwohl W zu den auslösenden Personen gehört. Auch die Folgen des Bestätigens nennen W bzw. `unknown` nicht.

### Ablauf 2 zu F-2

**Aktivierung:** A ist unbestimmt, `causes` = {U}. V aktiviert einen Stand, den allein V als Person mit Identität
unterschrieben hat; `onlyBy` entsteht nicht. Die neue Regel gibt V ein Recht, V kommt in `causes`. Eine Eingabe entsteht
daraus nicht. C schreibt E1 und E2 neu. Die Schlussprüfung nimmt {C}, besteht, und V hat das Recht. Ohne den Vermerk von
U hätte As Vermerk keine Eingabe und endete nicht durch Neuschreiben. Das Lastenheft verlangt, dass der Wert für V
unbestimmt bleibt. Hat V vorher E1 geschrieben, nimmt der Entwurf V nicht einmal in `causes` auf („ausgenommen Personen
in `rewrittenBy`“).

**Verwerfen:** U ändert die nicht geführte Eingabe E3; der Auftrag scheitert bis `QUARANTINED` und wird verworfen. Damit
entfällt Us offener Eintrag, und E3 kommt nie in den Vermerk. C schreibt E1 und E2 neu, die Regel rechnet wieder. Die
Schlussprüfung nimmt {C}, und U gewinnt über E3. Was mit einem schon bestehenden Vermerk beim Verwerfen geschieht, sagt
SPEC-004 l) nicht. Ersetzt ihn der Vermerk nach Nr. 9 a) (4), sind auch seine bisherigen `causes` verloren.

Der Wortlaut auf `main` hat beide Lücken schon. Der Entwurf fasst die Schlussprüfung aber neu und abschließend.

### Ablauf 3 zu F-3

U ändert B1, E1 wird daraus berechnet, A daraus. U steht damit für immer in der Urhebermenge von E1. C schreibt B1 und
B2 neu, E1 und A ändern sich, E1 gilt trotzdem nicht als neu geschrieben. Dasselbe gilt für jede berechnete Eingabe an
einem Objekt der Einrichtung, weil ihre Menge mit `unknown` beginnt. Es betrifft also den Regelfall, nicht den Rand.

- **Lastenheft:** gedeckt. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) verlangt allein das
  Bestätigen als Rückweg; das Neuschreiben steht dort nicht.
- **`POL-E2E-037` und `POL-E2E-047`:** nicht verletzt, soweit ihre Eingaben nicht berechnet sind.
- **[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md):** nicht gedeckt. Nr. 6 nennt das Neuschreiben der
  Eingaben als zweiten Rückweg. Die Tabelle nimmt hin,
  dass ohne Identitätsverwaltung niemand bestätigt („der Rückweg führt allein über die Eingaben“), und verlangt
  eine neue Prüfung ab dem ersten Fall, in dem das nicht geht. Ein Vermerk nach überschrittener Grenze mit berechneter
  Eingabe ist ein solcher Fall. SPEC-403 Nr. 7 verspricht denselben Rückweg.

### Ablauf 4 zu F-4

R1 = {C} an E1 eines anderen Objekts. Nach einem Restore entfernt das Löschprotokoll dieses Objekt samt der Beziehung,
mit `unknown`. Setzt eine Umsetzung `rewritten` dabei nicht zurück, endet der Vermerk nach der nächsten Änderung an E2
ohne `unknown`, und der neue Wert kann der unbekannten Person ein Recht geben. `POL-E2E-058` (g) prüft allein das
Entfernen der Beziehung und bliebe grün.

### Ablauf 5 zu F-6

Ein Auftrag rechnet X1 aus F1 und Y1 aus F2. An F1 steht ein offener Eintrag mit `unknown`, X1 bleibt gleich. V ändert
F2, Y1 ändert sich. Das Ereignis trägt `unknown`. Ein Prozess, der allein Y1 liest und nach einem Abteilungswechsel die
alte Rolle entzieht und die neue zuweist, führt den Entzug aus und endet dann ohne Wiederholung in `FAILED` mit
`CAUSES_MISSING`. Entzüge selbst wirken weiter, außer ein Verbot nennt die Rolle oder Beziehung. Zusammengefasste
Aufträge haben diese Wirkung schon heute; deshalb blockiert der Befund nicht.

## Antworten auf die Prüffragen

1. **Vorteil ohne Prüfung:** ja, über F-1 und F-2. Neuschreiben durch zwei Personen nacheinander, Zeitpunkt der
   Berechnung, Entfernen und Wiederanlegen einer Beziehung und die Aufwandsgrenze halten. Ergibt die Berechnung
   zwischendurch `baseline`, endet der Vermerk wie in `POL-E2E-037` verlangt; einen späteren Vorteil bewirkt dann eine
   andere Person.
2. **Vermerk ohne Ende:** ja bei berechneten Eingaben (F-3), ebenso bei einer Eingabe an einem gelöschten Objekt, wenn U
   oder `unknown` es löschte. Dort bleibt das Bestätigen.
3. **Entzüge und unbeteiligte Prozesse:** Entzüge nicht über SPEC-402 Nr. 8 hinaus; unbeteiligte Prozesse in F-6.
4. **„Keine ADR nötig“:** richtig für [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
   [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
   [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md).
   [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 3 b) hält die Mengen
   der
   Eingangsstände aus Prüfung und Ereignis heraus, der Entwurf auch; der Satz im Kontext beschreibt den Bestand. Nicht
   richtig für [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6 (F-3).
5. **Datenschutz, Bestand, Restore:** ohne Befund. `rewrittenBy` trägt allein Kennungen und entfällt mit dem Vermerk;
   ohne das Feld gilt eine Eingabe als nicht neu geschrieben, das ist die sichere Richtung.
6. **Widerspruchsfreiheit und Prüffälle:** F-4, F-5, F-9 und F-10. Der Entwurf nennt keine ADR und keinen Slice. Die
   übrigen Teile von `POL-E2E-058` sind herstellbar und werden unter ihrer Mutation rot. Bei (i) sieht man das an „V nie
   in `causes`“, nicht am Ende des Vermerks.
7. **slice-582:** kann unverändert abschließen, wenn er vor dem Entwurf auf `main` kommt (F-8). Im Betrieb setzt noch
   nichts `rewritten`; die Abweichungen wirken erst mit slice-618.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Referenz-Richtung und Decken-Regel im Diff | geprüft, ohne Befund |
| `blockKeysByInput`, Zahl der Operationen, `PERS-CT-25` | geprüft, ohne Befund |
| Anlass- und Urhebertabellen SPEC-348 und SPEC-402 Nr. 2 | geprüft, ohne Befund |
| Versionsherkunft SPEC-441 Nr. 4 f) (3) gegen SPEC-386 Nr. 8 d) | geprüft, ohne Befund |
| Rückverfolgung SPEC-280 Zeile [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | geprüft, ohne Befund |
| Lastenheft [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Aufbewahrung und Löschen | geprüft, ohne Befund |

Nicht geprüft: Laufzeit und Sperrverhalten der zusätzlichen Suche; es gibt dazu keinen Code.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Urheber eines Beitrags geht am Vermerk verloren · Rückweg entgegen angenommener ADR
verengt · Zusage ohne Prüfform · Randfall leere Menge offen · Urhebermenge weiter als die Wirkung · Zwei Lesarten ·
Reihenfolge zweier Änderungen · Fall trennt die Mutation nicht · Zwei Stellen derselben Festlegung ohne Abgleich

## Verdikt

**Vorlagereif:** nein. **Blockierend:** F-1 bis F-4. F-1 und F-2 widersprechen dem Lastenheft, F-3 einer angenommenen
ADR, F-4 ist eine Zusage ohne Prüfform. F-5 bis F-8 blockieren nach der Regel für Reviews an der Spezifikation nicht;
sie gehen an den Verfasser.

**Entscheidungen des Operators:**

1. Soll ein Vermerk mit berechneter Eingabe allein durch Bestätigen oder `baseline` enden, auch ohne
   Identitätsverwaltung (F-3)? Wenn ja, braucht [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6
   eine Folge-ADR. Wenn nein, ändert sich der Entwurf.
2. Darf ein Prozess scheitern, weil ein Attribut, das er nicht liest, im selben Auftrag unbekannte Urheber hat (F-6)?

**Übergabe:** an den Verfasser des Entwurfs, danach eine Nachschau. Dieser Report ersetzt keine Verifikation.
