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

---

# Nachschau zum überarbeiteten Entwurf — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk` @ `4bdf69c7a` (nicht auf `main`), verglichen mit `b4bd5d53f`; allein
`spec/specification.md`. Der Vermerk führt jetzt `contributions[] { site, revision, causes, rejected }`. Alle Abläufe
sind aus dem Text hergeleitet, keiner ist ausgeführt.

## Stand der früheren Findings

| ID | Stand | Beleg |
|---|---|---|
| F-1 | geschlossen | Zurückgehaltene Ergebnisse tragen ihre Beiträge ein; `POL-E2E-058` (d), (e), (p) |
| F-2 | die beiden Abläufe geschlossen, die Klasse nicht: F-12, F-13 | `POL-E2E-058` (j), (k) |
| F-3 | geschlossen | Der Rückweg führt über die nicht berechneten Eingaben; `POL-E2E-059` (b), (c), (h). Zur Fassung ohne Identitätsverwaltung F-14 |
| F-4 | geschlossen | `POL-E2E-058` (l), `POL-E2E-059` (a) und (g), `POL-E2E-060` (c) bis (e) |
| F-5 | geschlossen | Eingaben ohne Änderung stehen nicht mehr am Vermerk; `POL-E2E-058` (n) |
| F-6 | geschlossen | Urheber je geändertem Attribut; `POL-E2E-060` (b) |
| F-7 | geschlossen | Der Ruheeintrag ist als Änderung der Relation genannt; `POL-E2E-058` (m) |
| F-8 | offen als Reihenfolge | slice-582 kommt vor dem Entwurf auf `main`; siehe F-16 |
| F-9, F-10 | geschlossen | E1 liegt an einem anderen Objekt als A; SPEC-004 j) und SPEC-125 d) sind abgeglichen |
| F-11 | mit Vermerk geschlossen, ohne Vermerk Bestand | „oder nach dem Vorrang (SPEC-004 j)) auslässt“ |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-12 | HIGH, blockiert | Ist eine Eingabe von A selbst unbestimmt, ergibt die Berechnung von A `UndeterminedValue`. Das gibt niemandem etwas, also besteht die Prüfung, und ein Vermerk ohne `rejected` endet. Seine Beiträge entfallen, ohne dass ein bestimmter Wert je gegen sie geprüft wurde (Ablauf 6). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l) | `spec/specification.md` · „die Berechnung gegen `baseline` mit den Urhebern nach Nr. 8 b) besteht“ | nein — es fehlt ein Fall | Urheber eines Beitrags geht am Vermerk verloren |
| F-13 | MEDIUM | Zwei Änderungen seit `baseline` kommen nicht an den Vermerk: eine, die einen berechneten Zwischenwert zunächst nicht ändert, und eine, deren Weg vor ihrer Berechnung entfällt (Ablauf 7). Der Grundsatz und die Aussage zum Zeitpunkt der Verarbeitung versprechen mehr als die Regel. | SPEC-386 Nr. 9 a), Grundsatz | `spec/specification.md` · „das Ergebnis nicht davon ab, wann verarbeitet wird“ | nein | Urheber eines Beitrags geht am Vermerk verloren |
| F-14 | MEDIUM | Der Aufbau ohne Identitätsverwaltung ist nicht herstellbar: Ohne Identitäten ist `P` leer, also kann A nicht „zu Gunsten von U“ unbestimmt werden. Dort entsteht ein Vermerk praktisch allein durch Verwerfen. | SPEC-386 Nr. 3, SPEC-404 Nr. 4 | `spec/specification.md` · „mit und ohne eingebundene Identitätsverwaltung: A liest E1“ | ja — Aufbau versuchen | Prüffall nicht herstellbar |
| F-15 | MEDIUM | Stehen Urheber eines Auftrags ohne sonstigen Beitrag an der Stelle der Regel, fehlt die `revision`. Mit dem Rechtezähler löst ein solcher Beitrag den einer Aktivierung (`sequence`) ab, und deren Urheber fällt weg; mit der `sequence` wird er vereinigt. | SPEC-386 Nr. 9 a) (1) | `spec/specification.md` · „erhält, sonst keinen Beitrag, stehen die Urheber des Auftrags an der Stelle seiner Regel“ | nein | Zwei Lesarten |
| F-16 | MEDIUM | Für gespeicherte Vermerke in der Form von slice-582 (`causes`, `inputs`, `jobs`), auch aus einer Sicherung, fehlt eine Regel. Liest eine Umsetzung sie als Vermerk ohne Beiträge, endet er mit der nächsten Berechnung ohne seine Urheber. | SPEC-386 Nr. 9 a), SPEC-403 Nr. 6 | `spec/specification.md` · „contributions[] { site: ContributionSite, revision, causes: CauseSet, rejected }, since, version“ | nein | Bestand ohne Regel |
| F-17 | LOW | `RecalculationJob` in SPEC-004 führt `resumedBy` nicht, obwohl f) und die Beiträge es verlangen. | SPEC-004 | `spec/specification.md` · „außer in `causes` auch in `resumedBy`, vereinigt mit früheren“ | ja — Feldliste lesen | Feld fehlt im Datensatz |
| F-18 | LOW | Neben dem Bestehen eines Objekts ist auch eine Relation zu einem gelöschten Ziel nicht neu zu schreiben. Nr. 9 c) nennt sie nicht, und „an einem Objekt“ lässt offen, ob das Ziel zählt. Zählte es, fiele in `POL-E2E-058` (l) der Beitrag mit `unknown` sofort weg. | SPEC-386 Nr. 9 a) (1), c) | `spec/specification.md` · „ist auch jeder Beitrag an einem Objekt, das nicht mehr besteht“ | nein | Zwei Lesarten |

### Ablauf 6 zu F-12

A liest E1, E2 und E3. E3 ist berechnet aus B3 und bestimmt.

1. U ändert E1, V ändert E2, beide vor der Berechnung. Jede Änderung allein gibt niemandem etwas, zusammen geben sie U
   ein Recht, wie in `POL-E2E-037`. Die Prüfung überschreitet ihre Grenze. A ist unbestimmt; am Vermerk stehen U und V,
   beide ohne `rejected`.
2. Vor der Wiederholung, die besteht oder abweist, ändert W B3; der Auftrag dazu scheitert und wird verworfen. E3 ist
   damit unbestimmt und trägt einen Vermerk mit W.
3. A wird berechnet. Nach SPEC-340 Nr. 7 a) ist das Ergebnis unbestimmt. Kein Beitrag ist `rejected`, die Prüfung
   besteht, der Vermerk endet. Die offenen Einträge von U und V entfallen mit ihren Aufträgen.
4. C schreibt B3 auf den alten Wert zurück. E3 ist wieder bestimmt; sein Eintrag nennt C, denn der Beitrag von W ist
   abgelöst.
5. A wird berechnet, geprüft allein mit C, und geschrieben. U hat das Recht.

Gegen den gemeinsamen Vorteil von U und V wurde nie geprüft. Läuft die Wiederholung vor Schritt 2, bleibt A für U
unbestimmt. Ebenso geht es nach einem Verwerfen, denn auch dessen Beiträge tragen kein `rejected`: Das öffnet den Ablauf
zu F-2 wieder. Gleiches gilt, wenn A durch ruhende Beziehungen unbestimmt ist. Die Korrektur soll jede Ursache eines
unbestimmten Ergebnisses abdecken.

### Ablauf 7 zu F-13

**Zwischenwert:** A hat einen Vermerk und liest E1, berechnet aus B1 und B2, und E2. U ändert B1; E1 bleibt gleich, also
entsteht für A kein Beitrag. C ändert B2, jetzt ändert sich E1, auch wegen B1. C schreibt die übrigen Stellen neu.
Geprüft wird ohne U, und U gewinnt. Liest A B1 direkt, bleibt es nach `POL-E2E-058` (c) unbestimmt.

**Weg:** U ändert E3, das der Vermerk nicht führt. Bevor der Auftrag läuft, entfernt C die Relation dorthin. Die
Berechnung liest E3 nicht mehr, der Eintrag von U entfällt. C legt die Relation wieder an und schreibt die geführten
Stellen neu. U gewinnt; wäre vorher gerechnet worden, stünde U am Vermerk.

Beides blockiert nicht: Us Änderung war für sich geprüft, und den Vorteil stellt erst C her. Ohne Vermerk gilt dasselbe,
sobald Us Änderung verarbeitet ist.

## Antworten auf die Prüffragen

1. **Verlorene oder zu früh abgelöste Beiträge:** F-12 und F-13. Ohne Befund: Gleichstand bei `revision` (die Urheber
   werden vereinigt, das ist die sichere Richtung), Ablösen vor dem Nachziehen eines Zwischenwerts, geänderter Weg an
   einer geführten Stelle, Löschen, Wiederaufnahme, Restore (Zähler und Beiträge kommen aus derselben Sicherung), eigene
   Aufgabe des Vermerks.
2. **Ende und Warten:** `POL-E2E-037` und `POL-E2E-047` sind erfüllbar, ebenso
   [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6. Ohne Identitätsverwaltung entsteht kein
   `rejected`, der Vermerk endet deshalb mit der nächsten Berechnung, die besteht. Mein früherer Befund F-3 stellte
   diesen Fall zu streng dar. Aufträge warten nicht im Kreis: Es wartet allein die Aufgabe eines Vermerks, und solche
   Aufgaben zählen beim Warten nicht. Ein Auftrag eines Zwischenwerts in `QUARANTINED` hält A auf, bis ihn jemand
   wiederaufnimmt oder verwirft.
3. **Auslegungen:**
   - (a) Urheber je geändertem Attribut: verträglich, wenn „daraus“ in
     [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1 den Anteil der einzelnen Änderung meint. Wörtlich
     gelesen gibt ein zusammengefasster Auftrag alle Urheber weiter. Ein Vorteil entsteht nicht, denn ein Prozess, der
     das andere Attribut liest, nimmt dessen Urhebermenge mit. Der Operator bestätigt die Lesart; eine Folge-ADR braucht
     es nur, wenn er die ADR wörtlich versteht.
   - (b) U schreibt die eigene Stelle neu: keine ADR. [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr.
     6 nennt keine Person, und U wird mitgeprüft.
   - (c) Bestehen und Regelfassung: keine Folge-ADR. Mit Identitätsverwaltung bleibt das Bestätigen, bei der Regel auch
     eine geänderte Fassung; ohne sie hält der Beitrag den Vermerk nicht auf. Der Operator soll es kennen, samt F-18.
4. **Hingenommene Grenze:** Das Lastenheft trägt sie. Us Änderung löst keine Berechnung von A aus und ist kein eigener
   Vorteil nach h); den Weg stellt C her, und C wird geprüft. U kann so gewinnen, aber nur durch die Handlung eines
   anderen. Liegt Us Eintrag noch offen, wenn C den Weg herstellt, zählt U mit; das Ergebnis hängt hier also vom
   Zeitpunkt ab, in der strengeren Richtung.
5. **Schnitt:** slice-618 ist ohne den Folge-Slice sicher, wenn er Beiträge über berechnete Eingaben schon mit ihren
   Stellen weitergibt und allein ihr Ablösen weglässt. Dann bleiben mehr Werte unbestimmt, keiner zu wenig. Behandelte
   er eine berechnete Eingabe selbst als Stelle, verlöre er U wie in `POL-E2E-059` (a). F-12 gehört in slice-618. Der
   Rückweg nach [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6 fehlt bis zum Folge-Slice; das
   nennt der Plan.

## Verdikt der Nachschau

**Vorlagereif:** nein. **Blockierend:** allein F-12. F-13 bis F-18 gehen an den Verfasser.

| Kategorie | Anzahl neu |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 2 |

**Entscheidungen des Operators:**

1. Gilt die Lesart zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1, dass ein Ereignis allein die
   Urheber der geänderten Attribute trägt?
2. Ist die Grenze aus Antwort 4 hinnehmbar, zusammen mit den beiden Fällen aus F-13?

Zur Kenntnis: Einzelne Stellen lassen sich nicht neu schreiben (Antwort 3 (c), F-18); dort bleibt das Bestätigen.
Die erste Entscheidung aus dem Review oben ist mit der Neufassung gegenstandslos, die zweite ist im Entwurf zu Gunsten
des unbeteiligten Prozesses beantwortet.

---

# Zweite Nachschau zum Vermerk — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk` @ `e754a5a4a` (nicht auf `main`), verglichen mit `d58d85da5`; allein
`spec/specification.md`. Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt. Die Ergänzung zu slice-621
(`678079c97`) hat einen eigenen Report: `2026-12-23-adr-0165-urheber-aktivierung-review.md`.

## Stand der Findings F-12 bis F-18

| ID | Stand | Beleg |
|---|---|---|
| F-12 | als Klasse geschlossen | Ein Vermerk endet allein mit einem bestimmten Ergebnis, und ein unbestimmtes legt einen an. Das deckt Verwerfen, Grenze, ruhende Beziehungen und unbestimmte Eingaben ab; `POL-E2E-061` (a) bis (h) |
| F-13 | geschlossen als benannte Grenze | siehe Antwort 2 |
| F-14 | geschlossen | Der zweite Aufbau in `POL-E2E-059` entsteht durch Verwerfen |
| F-15 | geschlossen | Die `revision` ist genannt; zum Übergang nach slice-621 siehe F-3 des anderen Reports |
| F-16 | geschlossen, mit neuer Folge F-19 | SPEC-386 Nr. 9 a) (5), `POL-E2E-061` (i) |
| F-17, F-18 | geschlossen | `resumedBy` steht im Datensatz; das gelöschte Ziel einer Relation löst nicht ab |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-19 | MEDIUM | Ein gespeicherter Vermerk ohne `contributions` gilt als `rejected`, auch einer aus einem Verwerfen. Ohne Identitätsverwaltung kann ihn niemand bestätigen, und neu geschriebene Eingaben helfen nicht. Er endet dann allein mit `baseline` oder einer geänderten Regel (Ablauf 8). | [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) Nr. 4, [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 6 | `spec/specification.md` · „einem Beitrag an der Stelle der Regel seines Attributs“ | nein — `POL-E2E-061` (i) prüft allein einen Vermerk mit Vorteil | Wert bleibt ohne Rückweg unbestimmt |

### Ablauf 8 zu F-19

In einer Installation ohne Identitätsverwaltung wurde vor slice-618 ein Auftrag für A verworfen. Nach slice-618 gilt
der Vermerk als `rejected`. C schreibt E1 und E2 neu, die Berechnung ergibt einen bestimmten Wert ungleich `baseline`
und gäbe niemandem etwas. Sie hält ihr Ergebnis trotzdem zurück. Bestätigen verlangt eine Identität
(`IDENTITY_CONTEXT_MISSING`). Betroffen sind allein Entwicklungsbestand und Sicherungen daraus; ein Release gibt es
nicht, und eine geänderte Regel gibt den Wert frei. Deshalb blockiert F-19 nicht.

## Antworten auf die Prüffragen

1. **Hängt ein Wert dauerhaft?** Bei neuen Vermerken nicht. Wird eine Eingabe bestimmt, ändern sich ruhende Beziehungen
   oder die Regel, entsteht ein Auftrag, und ohne `rejected` endet der Vermerk mit dem ersten bestimmten Ergebnis, das
   besteht. Das gilt ohne Identitätsverwaltung ebenso wie nach einem Verwerfen. Solange eine Beziehung ruht und die
   Sichten abweichen, bleibt der Wert unbestimmt; das verlangt SPEC-340 schon heute. Ausnahme ist der Bestand (F-19).
2. **Trägt die Begründung zu F-13?** Ja. Der Satz „nicht davon ab, wann verarbeitet wird“ in
   [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) hat als Gegenstand das Zusammenwirken
   „solcher“, also der zuvor ausgenommenen Zuweisungen, Aktivierungen, Zieländerungen und Bestätigungen, auch
   mit vorhandenen Angaben. Ändern U und C gewöhnliche Angaben, ist keine davon beteiligt. Schon `POL-E2E-037`
   hängt so vom Zeitpunkt ab. Us Vorteil folgt aus der Handlung von C, nicht aus einer Verarbeitung, die U
   ausgelöst hat. Eine Änderung des Lastenhefts ist dafür **nicht** nötig. Sobald eine der ausgenommenen
   Handlungen beteiligt ist, trägt die Begründung nicht mehr; für die Aktivierung führt das zu F-2 im anderen
   Report, und dort widerspricht der Entwurf.
3. **Schnitt:**

   | Stand | Sicher | Gegenüber `main` mit slice-582 |
   |---|---|---|
   | slice-618 | ja, wenn er F-12 enthält und Beiträge über berechnete Eingaben mit ihren Stellen weitergibt, ohne sie abzulösen | mehr Werte bleiben unbestimmt, bis der Folge-Slice kommt; niemand gewinnt. Bestand: F-19 |
   | slice-619 | ja, nach slice-618, denn die Urheber je Attribut stammen aus den Beiträgen | Unbeteiligte werden seltener abgewiesen |
   | Folge-Slice (Ablösen über berechnete Eingaben) | ja | stellt den Rückweg über die Eingaben her. Im Zweig `plan-start` liegt dafür noch kein Plan |
   | slice-621 | erst nach F-1 und F-2 des anderen Reports | bis dahin bleiben die Lücken der Aktivierung wie auf `main`. Übergang: dort F-3 |

## Verdikt der zweiten Nachschau

**Vorlagereif:** ja. **Blockierend:** nichts. F-19 geht an den Verfasser.

| Kategorie | Anzahl neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |

**Entscheidung des Operators:** Ist die Grenze aus F-13 annehmbar? Sie steht auch in
der ADR zu slice-621 als hingenommene Bedrohung und lässt sich
dort mit entscheiden. Das gilt ebenso für die Lesart zu
[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1, auf der slice-619 beruht.

---

# Dritte Nachschau zum Vermerk — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk` @ `606368710` (nicht auf `main`), verglichen mit `e754a5a4a`; allein
`spec/specification.md`. Die ADR desselben Commits hat einen eigenen Report:
`2026-12-23-adr-0166-folgen-und-vermerk-review.md`. Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.
In der zweiten Nachschau ist ein Verweis auf die ADR zu slice-621 durch Text ersetzt, damit dieser Report ohne sie auf
`main` bestehen kann; am Inhalt ändert das nichts.

## Stand der Findings

| ID | Stand | Beleg |
|---|---|---|
| F-19 | geschlossen | Ein Vermerk ohne `contributions` gilt nicht mehr als `rejected`; die nächste Berechnung prüft gegen `baseline` mit allen gespeicherten Urhebern. `POL-E2E-061` (i), (j) |
| F-3 aus dem Report zu slice-621 | geschlossen | Schon slice-618 führt am Beitrag der Regel den Rechtezähler. Bei Aktivierungen im Bestand gilt 0 auf beiden Seiten; die Urheber werden vereinigt, keiner löst einen anderen ab |

## Neues Finding

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-20 | LOW | Ein alter Vermerk ohne `contributions` aus einem festgestellten Vorteil verliert das Halten bei einem Modellwechsel: Liest das aktive Modell das Attribut bei der nächsten Berechnung nicht, endet er ungeprüft. Kommt der Inhalt des früheren Modells als neuer Stand zurück, wirkt der abgewiesene Wert. | SPEC-386 Nr. 9 a) (2) und (5) | `spec/specification.md` · „oder aus einem Verwerfen stammt, ist nicht gespeichert“ | nein — `POL-E2E-061` (i) wechselt das Modell nicht | Abgewiesener Wert wird ungeprüft geschrieben |

Betroffen ist allein Entwicklungsbestand, und es braucht zwei Aktivierungen durch je zwei Personen. F-20
blockiert nicht.

## V-4: Vermerk und Wechsel des Modells

**`rejected` hält unabhängig vom Modell:** richtig.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) erklärt den abgewiesenen Wert für unbestimmt und
nennt keine Ausnahme für ein Modell, das ihn nicht liest. Der Ablauf aus slice-622 ist damit geschlossen; `POL-E2E-063`
(a) und (b) prüfen ihn, auch mit einer eigenen Umsetzung der Policy.

**Ohne `rejected` endet der Vermerk auch unter einem Modell, das den Wert nicht liest:** Damit gewinnt niemand etwas,
das er ohne Vermerk nicht gewänne.

- Mit Vermerk: U ändert E1 unter M1, die Prüfung überschreitet ihre Grenze oder der Auftrag wird verworfen. M2 wird
  aktiv, A wird geschrieben, der Vermerk endet. Danach wird der Inhalt von M1 als neuer Stand aktiv, und U hat das
  Recht.
- Ohne Vermerk: U ändert E1, M2 wird vor der Berechnung aktiv, A wird geschrieben. Der weitere Ablauf und das Ergebnis
  sind gleich.

In beiden Fällen entsteht das Recht durch die Aktivierung des Modells. h) schützt die Änderung einer Angabe, aus der
das **aktivierte** Modell Rechte ableitet.

e) verlangt für jeden Stand zwei Personen mit zugelassenen Schlüsseln und sagt
ausdrücklich keinen weiteren Schutz der Aktivierung zu. Die Antwort des Architects ist damit vom Lastenheft getragen.
Allein kann U den Weg nicht gehen: Es braucht zwei freigegebene Stände.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ende eines Vermerks an einem nicht rechterelevanten Attribut, das ein anderes rechterelevantes speist | geprüft, ohne Befund: Nr. 1 zählt solche Eingaben als rechterelevant |
| `activationsOf`, `attributeIds`, `revision`, 28 Operationen, `PERS-CT-12` | geprüft, ohne Befund |
| Der Stand allein auf `main`, ohne die Ergänzung zu slice-621 | geprüft, ohne Befund: kein Verweis auf spätere Nummern, die Lücke der Aktivierung bleibt wie bisher |
| Referenz-Richtung der neuen Zeilen | geprüft, ohne Befund |

## Verdikt der dritten Nachschau

**Vorlagereif:** ja. **Blockierend:** nichts. Neu: HIGH 0, MEDIUM 0, LOW 1. F-20 geht an den Verfasser.

---

# Letzte Nachschau zum Vermerk — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk-a` @ `282b864ca` (von `cccec450f`, nicht auf `main`), verglichen mit `606368710`.

| Stelle | Ergebnis |
|---|---|
| `Schärft:` nennt SPEC-386 Nr. 8 e) | richtig; schließt F-1 aus dem Report zu [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) |
| Grenze-Satz in SPEC-386 Nr. 9 a) (5) | beschreibt F-20 richtig. Genau genommen besteht die Berechnung allein dann ungeprüft, wenn das Attribut auch keine Eingabe nach SPEC-404 Nr. 1 ist; so steht es in (2). INFO |
| Dritte Zeile der hingenommenen Bedrohungen | richtig: Ablauf, Umfang (Bestand ohne Beiträge) und Bedingung für die erneute Prüfung stimmen mit (5) überein. Die Folgen in „Entscheidung“ und „Konsequenzen“ sind nachgezogen |
| Umfang des Zweigs | genau Stand A: Gegenüber `606368710` weichen Spezifikation und ADR allein an diesen drei Stellen ab. `asOf`, `openCausesBefore`, `POL-E2E-062` und die ADR zu slice-621 kommen in Spezifikation, ADR und Index nicht vor. Die Reports nennen den Report zu slice-621 allein als Dateinamen, ohne Link |

**Vorlagereif:** ja. **Blockierend:** nichts. F-20 ist als hingenommene Bedrohung aufgenommen und erledigt.

**Entscheidungen des Operators** mit der Annahme von
[ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md): die Lesart zu
[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1 und die drei hingenommenen Bedrohungen.
