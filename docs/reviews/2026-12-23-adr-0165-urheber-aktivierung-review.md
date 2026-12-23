# Review-Report: Urheber zwischen Aktivierung und Neuberechnung (slice-621) — 2026-12-23

**Review-Art:** Design — ADR und Spezifikationsentwurf gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** Zweig `spec-vermerk` @ `678079c97` (nicht auf `main`), verglichen mit `e754a5a4a`:
[ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) (Proposed), ADR-Index und
`spec/specification.md`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-621 (Zweig `plan-start`, laut eigenem Vermerk vor dem Start neu zu fassen; das ist kein Befund)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) ·
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) ·
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) ·
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md)
- Entwurf der ADR Nr. 0164 auf dem Zweig `spec-beleg`: Commit `44a0acb94` und die dort noch nicht committete Änderung
  an `spec/specification.md`, gelesen am 2026-12-23
- `AGENTS.md` (Hard Rules)

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Rechnet ein fremder Auftrag die Regel zuerst, prüft er mit den Urhebern der Aktivierung, schreibt sie aber nicht in die Urhebermenge des Attributs. Bis der Auftrag der Aktivierung läuft, liest ein Prozess den Wert ohne sie, und die allein aktivierende Person erhält eine Rolle (Ablauf 1). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); Konsequenz der ADR „gewinnt durch sie nichts, auch wenn ein anderer Auftrag zuerst rechnet“ | `spec/specification.md` · „die Mengen jedes Stands, den der Ausdruck dieses Attributs nennt“ (SPEC-402 Nr. 7 c) (2)) | nein — `POL-E2E-062` hat keinen Prozess, der Y liest | Urheber der Aktivierung fehlt an einer Stelle, die den Wert verwendet |
| F-2 | HIGH, blockiert | Ob ein Wert geschrieben wird oder unbestimmt bleibt, hängt nach einer Aktivierung weiter davon ab, ob frühere geprüfte Änderungen schon verarbeitet sind: bei einer geänderten Regel mit zwei Ändernden (Ablauf 2) und bei einer neuen Regel, wenn derselbe Auftrag ein zweites Attribut ändert (Ablauf 3). Letzteres widerspricht auch Satz 2 der ADR. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „nicht davon ab, wann verarbeitet wird“ | `spec/specification.md` · „Haben mehrere vorher geändert, zählen alle“ und „für jedes Attribut, das die Berechnung ändert und in das dieser Beitrag eingeht“ | nein — beide Aufbauten fehlen in `POL-E2E-062` | Ergebnis nach einer Aktivierung hängt vom Zeitpunkt der Verarbeitung ab |
| F-3 | MEDIUM | slice-618 schreibt am Beitrag der Regel die `sequence` als `revision`, slice-621 den Rechtezähler, bei Aktivierungen im Bestand 0. Ein Beitrag aus slice-618 mit älterer `sequence` löst dann den einer jüngeren, noch offenen Aktivierung ab, und deren Urheber fällt weg (Ablauf 4). | SPEC-386 Nr. 9 a) (1) | `spec/specification.md` · „gelten jedes berechnete Attribut des Typs und 0“ | nein | Übergang zwischen zwei Slices ohne Regel |
| F-4 | LOW | Ein Objekt, das nach der Aktivierung ohne Erhöhung des Rechtezählers entsteht, hat dieselbe `revision` wie sie. Verlangt ist eine höhere. Die Aktivierenden zählen dort also mit, entgegen Nr. 1 der ADR; die Abweichung liegt auf der strengen Seite. | SPEC-386 Nr. 6 | `spec/specification.md` · „nicht aber an einem Objekt, dessen offener Eintrag der Anlage eine höhere“ | ja — `POL-E2E-062` (h) mit geteilter Sperre | Randform einer Ordnung nach Zähler |

### Ablauf 1 zu F-1

P unterschreibt und aktiviert, die zweite Unterschrift stammt von einem Principal ohne Identität. Nach SPEC-402 Nr. 9
b) entsteht kein `onlyBy`. X ist die Identität von P. Die neue Regel ergibt `X.Y = "voll"`, wenn `X.E1 = "ja"`. Y gibt
für sich kein Recht. Ein freigegebener Prozess startet bei einer Änderung von `X.F` und weist X eine Rolle zu, wenn
`X.Y = "voll"`. C und T sind unbeteiligt.

1. Die Aktivierung wird festgeschrieben, ihr Auftrag für X läuft noch nicht. C setzt `E1 = "ja"`.
2. Der Auftrag aus dieser Änderung läuft zuerst. Er prüft mit C und P; Y wirkt nicht zu Gunsten und wird geschrieben.
   Die Urhebermenge von Y vereinigt die `causes` dieses Auftrags (C) und die Mengen der gelesenen Stände. P steht in
   keiner davon.
3. T ändert `X.F`. Der Prozess trägt T und liest Y mit dessen Urhebermenge. P fehlt. **X erhält die Rolle.**

Läuft der Auftrag der Aktivierung vor Schritt 3, steht P in der Urhebermenge, und die Zuweisung endet mit
`OWN_ADVANTAGE_REJECTED`. Auf `main` besteht dieselbe Lücke; der Entwurf verschlechtert nichts, schließt sie aber nicht.
Das Ereignis des Zurückschreibens nennt P (SPEC-386 Nr. 8 d)); betroffen ist jeder Schritt, der Y aus anderem Anlass
liest.

**Klasse.** Dieselbe Lücke hat SPEC-402 Nr. 7 e), wenn eine Auswertung ein berechnetes Attribut selbst berechnet
(SPEC-340 Nr. 3 d)): Sie bringt allein die Mengen der gelesenen Stände mit, nicht die Urheber der Regel. Im Entwurf Nr.
0164 war es Finding F-12. Verlangt ist die vollständige Abdeckung: jede Stelle, an der ein mit der neuen Regel
berechneter Wert verwendet wird, bevor der Auftrag der Aktivierung für das Objekt abgeschlossen ist.

### Ablauf 2 zu F-2: geänderte Regel, zwei Ändernde

Y liest E1 und E2. Die geltende Regel gibt niemandem etwas. U ändert E1, danach V E2, beide mit `checked`. P und Q,
zwei Personen mit Identität, aktivieren eine geänderte Regel für Y, die U ein Recht gibt.

- **Beide Aufträge liefen vor der Aktivierung:** Ihre Einträge sind entfallen. Es zählen allein P und Q mit geltendem
  `onlyBy`. Y wird geschrieben, U erhält das Recht.
- **Beide sind noch offen:** Beide Beiträge sind vorgefunden, an ihnen sind zwei Personen beteiligt, also zählen alle.
  Auch der erste Satz von Nr. 9 f) hilft nicht, denn neben U ist V beteiligt. Y bleibt unbestimmt.

Die im Lastenheft nicht zugesagten Fälle greifen nicht: Kein Prozess reagiert auf den Wert, und beide Änderungen sind
geprüft. Es wirkt eine Aktivierung durch zwei Personen mit vorhandenen Angaben zusammen, genau der Gegenstand des
Satzes. `POL-E2E-062` (f) prüft allein den Fall, in dem schon die alte Regel U etwas gibt.

### Ablauf 3 zu F-2: neue Regel, zweites Attribut im selben Auftrag

W besteht und liest E1 und E2. P und Q aktivieren die erste Regel für Y; sie liest E1 und gibt U ein Recht. Vorher
änderten U E1 und V E2, beide mit `checked`; W ändert sich dadurch.

- **Verarbeitung vor der Aktivierung:** W ist geschrieben. Danach wird Y geschrieben, U erhält das Recht.
- **Der Auftrag von U läuft nach der Aktivierung zuerst:** Er ändert W und Y. In W geht Us Beitrag ein, W hat aber
  keinen Beitrag der Regel; der Beitrag gilt dort nicht als vorgefunden, und (1) oder (2) trifft nicht für jedes
  geänderte Attribut zu. U zählt für die ganze Prüfung. Y bleibt unbestimmt, nach der gemeinsamen Prüfung auch W.

### Ablauf 4 zu F-3

A hat aus slice-618 einen Vermerk mit V an der Stelle der Regel, `revision` 2 (`sequence`). P aktiviert als einzige
Person mit Identität `sequence` 3, die A ändert und P begünstigt. Bevor ihr Auftrag läuft, kommt slice-621. Dem
Aktivierungsauftrag fehlt `revision`, also gilt 0. Die erste Berechnung trägt P mit 0 ein. V mit 2 löst P ab, und die
Berechnung, die abgelöste Beiträge entfernt, prüft ohne P. Betroffen ist allein Entwicklungsbestand; ein Release gibt
es nicht. Deshalb blockiert F-3 nicht.

## Antworten auf die Prüffragen

1. **Vorteil durch Satz 2, auch zu zweit:** keiner gefunden. Wer eine Eingabe geprüft ändert und danach eine von
   anderen aktivierte Regel abwartet, steht so da wie bei sofortiger Verarbeitung, und diesen Fall lässt das Lastenheft
   zu. Unterschreibt U selbst als einzige Person mit Identität, zählt U am Beitrag der Regel. Unterschreiben U und P,
   gilt die Ausnahme des Lastenhefts. Aktiviert V allein eine Regel für U, gewinnt U auch bei sofortiger Verarbeitung.
   Ein umbenanntes Attribut gilt als neu, ergibt aber nicht mehr als das Abwarten. Beiträge mit `rejected` halten den
   Wert weiter zurück. Der Vorteil in F-1 kommt nicht aus Satz 2.
2. **Nr. 1 der ADR:** richtig gewählt und mit dem Lastenheft vereinbar, für die Prüfung der Berechnung auch
   vollständig. Offen ist die Verwendung des Werts danach (F-1).
3. **Nr. 3, Lesart zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1:** vertretbar, „Supersedes:
   keine“ passt. Ihre Begründung, ein Prozess nehme die Urhebermenge des gelesenen Attributs mit, trägt für die Urheber
   einer Aktivierung erst, wenn F-1 geschlossen ist.
4. **Hingenommene Grenzen:** Das Lastenheft trägt beide. Der Satz zum Zeitpunkt gilt dem Zusammenwirken der
   ausgenommenen Zuweisungen, Aktivierungen, Zieländerungen und Bestätigungen; in der zweiten Grenze ändern U und C
   gewöhnliche Angaben. Einzelheiten in der Nachschau zum Vermerk.
5. **Verhältnis zum Entwurf Nr. 0164:** In der committeten Fassung `44a0acb94` verträgt er sich nicht damit: Dort
   berechnet ein Schritt Attribute selbst, führt keinen Berechnungsstand und kennt die Urheber der Regel nicht. In der
   noch nicht committeten Fassung verträgt er sich: Kein Kandidat rechnet selbst, und der Schritt wartet auf die
   Neuberechnung aus der Aktivierung. Danach steht P in der Urhebermenge; auf einen Auftrag in `QUARANTINED` wartet er
   nicht, zählt aber dessen `causes`. Das Warten gilt allein für Attribute, in die eine Position mit Eintrag eingeht,
   und schließt F-1 deshalb nicht. Zu prüfen ist die Fassung, die dort committet wird.
6. **Schnitt:** Ohne slice-621 bleiben beide Lücken wie auf `main`; kein Zwischenstand ist an dieser Stelle schlechter.
   Der Übergang von slice-618 zu slice-621 braucht eine Regel (F-3).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Alternativen (fünf, je mit Trade-off), Re-Evaluierungs-Trigger, hingenommene Bedrohungen mit Bedingung | geprüft, ohne Befund |
| `Schärft:` gegen den Diff der Spezifikation | geprüft, ohne Befund für den vorliegenden Diff |
| Referenz-Richtung: neue Spezifikationszeilen ohne ADR, Slice oder Welle; slice-621 steht in der ADR nur in der Geschichte | geprüft, ohne Befund |
| Fitness Function: Targets bestehen, jede Zeile nennt einen Fall | geprüft; die fehlenden Aufbauten stehen bei F-1 und F-2 |
| [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md): Ausnahme im fremden Auftrag, `POL-E2E-062` (b) | geprüft, ohne Befund |
| [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md): Verwerfen der Aufgabe einer Aktivierung, `POL-E2E-062` (k) | geprüft, ohne Befund |
| `activationsOf`, 28 Operationen, `PERS-CT-12` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheber der Aktivierung fehlt an einer Stelle, die den Wert verwendet · Ergebnis nach
einer Aktivierung hängt vom Zeitpunkt der Verarbeitung ab · Übergang zwischen zwei Slices ohne Regel · Randform einer
Ordnung nach Zähler

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2. **Vorlagereif:** nein.

**F-2 ist keine Frage zur Annahme der ADR.** Sie kann eine Zusage des Lastenhefts nicht einschränken. Entweder erfüllt
der Entwurf [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) in beiden Abläufen, oder das
Lastenheft wird vorher in einer eigenen, freigegebenen Änderung geändert.

**Entscheidungen des Operators**, sobald F-1 und F-2 geschlossen sind:

1. Gilt die Lesart zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1 (Nr. 3 der ADR)?
2. Sind die beiden hingenommenen Grenzen annehmbar?

**Übergabe:** F-1 bis F-4 an den Architect, F-3 auch an den Planner. Der Report ersetzt keine Verifikation.

---

# Nachschau zur Reihenfolge — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk` @ `43169aae7` (nicht auf `main`), verglichen mit `606368710`:
[ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) (Proposed) und
`spec/specification.md`. Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

## Stand der früheren Findings

| ID | Stand | Beleg |
|---|---|---|
| F-1 | als Klasse geschlossen | Die Urheber der Regel stehen in der Urhebermenge (SPEC-402 Nr. 7 c) (2)), beim selbst berechneten Attribut (e)) und beim Bestätigen (SPEC-403 Nr. 4); `POL-E2E-062` (m) |
| F-2 | Abläufe 2 und 3 geschlossen, die Klasse nicht: F-5, F-7 | `POL-E2E-062` (c) bis (g), (q) |
| F-3 | geschlossen | Schon slice-618 führt den Rechtezähler |
| F-4 | geschlossen | „keine niedrigere `revision`“; `POL-E2E-062` (h) |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-5 | HIGH, blockiert | Gewartet wird allein auf Eingaben der erstmals gerechneten Regel, geprüft wird aber mit den offenen Einträgen aller Attribute des Auftrags. Liest ein anderes Attribut desselben Auftrags noch offene frühere Änderungen, zählen deren Urheber für die neue Regel mit, je nach Reihenfolge (Ablauf 5). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); Satz „Dasselbe Ergebnis wie bei sofortiger Verarbeitung“ der ADR | `spec/specification.md` · „dieser Regel liegt und dessen Eingabe ihre neue oder ihre bisherige Fassung laut `dependencyGraph` liest, auch über“ | nein — in `POL-E2E-062` (d) lesen W und Y dieselben Eingaben | Ergebnis nach einer Aktivierung hängt vom Zeitpunkt der Verarbeitung ab |
| F-6 | HIGH, blockiert | Die Zusage „keine Berechnung wartet dauerhaft“ gilt nicht. Ein Auftrag mit `POLICY_LIMIT_EXCEEDED` wird ohne Höchstzahl wiederholt und geht nicht nach `QUARANTINED`. Sein Eintrag bleibt offen und hält die neue Regel an jedem Objekt des Mandanten auf, auch einen Entzug (Ablauf 6). | SPEC-382 Nr. 7; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) | `spec/specification.md` · „Aktivierung festgelegt, und ihre Folgen enden mit dem zyklenfreien Graphen; keine Berechnung wartet dauerhaft.“ | nein — kein Fall mit überschrittener Grenze | Warten ohne Ende |
| F-7 | HIGH, Lastenheft-Frage | Stehen frühere Änderungen in `QUARANTINED`, hängt das Ergebnis davon ab, ob jemand sie vor oder nach der Berechnung mit der neuen Regel wiederaufnimmt (Ablauf 7). Das Lastenheft nimmt diesen Fall nicht aus. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `docs/plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md` · „Das Ergebnis hängt davon ab, dass die Verarbeitung gescheitert ist, nicht davon, wann sie läuft.“ | ja — `POL-E2E-062` (n) um eine Wiederaufnahme vor der Berechnung ergänzen | Ergebnis nach einer Aktivierung hängt vom Zeitpunkt der Verarbeitung ab |

### Ablauf 5 zu F-5

Am selben Objekt besteht W; es liest F und G. P und Q, zwei Personen mit Identität, aktivieren im selben Paket die erste
Regel für Y. Sie liest allein E1, das lange feststeht, und gibt U ein Recht. Vor der Aktivierung änderten U F und V G,
beide mit `checked`; W ändert sich dadurch.

- **Verarbeitung vor der Aktivierung:** W wird geschrieben, danach Y. U hat das Recht.
- **Der Auftrag der Aktivierung läuft zuerst:** Y liest weder F noch G, also wartet er nicht. Er rechnet alle Attribute
  seines Stands (SPEC-004 i)), auch W, und liest dabei die offenen Einträge von U und V. Geprüft wird gemeinsam mit U,
  V, P und Q. Weil neben U auch V allein mit `checked` beteiligt ist, zählt U (SPEC-402 Nr. 9 f)). Y wirkt zu Gunsten
  von U; Y und W werden unbestimmt, die Beiträge `rejected`.

Das ist die dritte Fundstelle dieser Klasse nach den Abläufen 2 und 3. Verlangt ist die vollständige Abdeckung: jeder
offene Eintrag von vor der Aktivierung, der in die Prüfung einer erstmals gerechneten Regel eingeht, gleich über welches
Attribut des Auftrags.

### Ablauf 6 zu F-6

E1 liegt an einem gemeinsamen Objekt O3. Y liest E1 über eine Relation, an O1 und an O2. Y an O1 gibt U ein Recht.

1. U oder jemand anderes ändert E1. Es entstehen Aufträge für O1 und O2. An O2 überschreitet die Prüfung
   `POLICY_CHANGE_CHECK_EFFORT`, etwa wegen vieler Beziehungen. Der Auftrag für O2 wird ohne Versuch wiederholt. Der
   Eintrag zu E1 bleibt offen.
2. P und Q aktivieren eine geänderte Regel, nach der Y an O1 U kein Recht mehr gibt.
3. Der Auftrag der Aktivierung für O1 wartet, denn der Eintrag ist älter und Y liest E1. Nicht alle seine `jobs` stehen
   in `QUARANTINED`; der für O2 steht in `PENDING`. Solange die Grenze an O2 überschritten ist, behält U das Recht.

Auf `main` wirkt der Entzug an O1 sofort mit dem Auftrag der Aktivierung. Wer an O2 Beziehungen anlegen darf, kann die
Überschreitung aufrechterhalten und so den Entzug an O1 aufhalten. f) lässt den bisherigen Wert bis zum Abschluss der
Neuberechnung zu, aber hier gibt es keinen Abschluss. Dasselbe gilt für jeden Weg ohne Höchstzahl, auch
`POLICY_UNAVAILABLE` und eine wegen offener Tilgung ausgelassene Position; diese enden aber von selbst.

### Ablauf 7 zu F-7

Aufbau wie `POL-E2E-062` (n): Die Aufträge zu den Änderungen von U und V stehen in `QUARANTINED`, P und Q haben die
geänderte Regel aktiviert.

- **Wiederaufnahme vor dem Auftrag der Aktivierung:** Beide Aufträge gelingen mit der alten Regel. Danach zählen allein
  P und Q, der Wert wird geschrieben.
- **Wiederaufnahme danach:** Die Berechnung mit der neuen Regel lief schon mit U und V, der Wert ist unbestimmt, die
  Beiträge sind `rejected`. Die spätere Verarbeitung ändert daran nichts.

In beiden Läufen gelingt am Ende jede Verarbeitung; verschieden ist allein, wann. Die Begründung der ADR trifft deshalb
nicht zu.

## Antworten auf die Prüffragen

1. **Warten Aufträge aufeinander?** Ein Kreis entsteht nicht. Gewartet wird allein auf Einträge mit kleinerem `asOf`,
   und deren Aufträge rechnen mit einem Stand, der höchstens auf noch ältere wartet. Aufgaben eines Vermerks stehen in
   keinem Eintrag, auf sie wartet niemand. Das gilt auch für zwei Aktivierungen nacheinander und für zwei Pakete.
2. **Aufhalten durch fortlaufende Änderungen?** Nein. Spätere Änderungen tragen ein höheres `asOf`, und die Folgen der
   früheren enden mit dem Graphen. Aufhalten lässt sich die Regel aber durch einen Auftrag, der nie endet (F-6).
3. **Alter Regelstand:** lesbar. Ein abgelöster Stand wird `RETIRED`, bleibt unveränderlich, und keine Operation
   entfernt ihn (SPEC-027). Fehlt er dennoch, führt `RULE_SNAPSHOT_UNAVAILABLE` nach `QUARANTINED`, und die Berechnung
   wartet nicht darauf.
4. **Zeile „Quarantäne“ der Falltabelle:** vom Lastenheft **nicht** getragen, siehe F-7. Das ist eine
   **Lastenheft-Frage**, keine Frage zur Annahme der ADR. Dass nur die betroffene Person verliert, genügt nicht: g)
   nennt die Fälle, in denen das offen bleiben darf, und dieser gehört nicht dazu.
5. **Zeile „weitere Änderung nach der Aktivierung“:** getragen. Die Abhängigkeit entsteht aus zwei gewöhnlichen
   Änderungen unter der alten Regel und besteht ohne Aktivierung ebenso (`POL-E2E-037`). Die spätere Änderung ist keine
   Angabe, die bei der Aktivierung schon vorhanden war.
6. **Verhältnis zum Entwurf Nr. 0164** (Zweig `spec-beleg` @ `6be70d639`): verträglich. Kein Kandidat rechnet selbst.
   Der Schritt wartet auf den Auftrag der Aktivierung, dieser auf frühere Einträge; deren Aufträge rechnen mit dem alten
   Stand und warten nie auf einen Prozessschritt. Über dieses Warten wirkt F-6 aber auch dort: Ein Prozessschritt, der
   ein Recht entzieht, bliebe ebenso stehen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ausgelassenes Attribut, das der neue Stand nicht mehr führt; Einträge ohne `jobs`; verteilte Komposition | geprüft, ohne Befund |
| Bestand ohne `asOf` oder `revision` | geprüft, ohne Befund |
| Berechnung mit altem Stand und jüngerem Beitrag, `POL-E2E-062` (p) | geprüft, ohne Befund |
| Alternativen, `Schärft:`, Re-Evaluierungs-Trigger, Referenz-Richtung | geprüft, ohne Befund |
| `openCausesBefore`, 29 Operationen, `PERS-CT-12` | geprüft, ohne Befund |

## Verdikt der Nachschau

**Vorlagereif:** nein. **Blockierend:** F-5 und F-6 im Entwurf, F-7 bis zur Klärung im Lastenheft.

| Kategorie | Anzahl neu |
|---|---|
| HIGH | 3 |
| MEDIUM | 0 |
| LOW | 0 |

**Entscheidung des Operators:** Soll [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) die
gescheiterte Verarbeitung ausdrücklich ausnehmen, also zulassen, dass ein Wert dann zu Lasten der betroffenen Person
unbestimmt bleibt? Das braucht eine eigene, freigegebene Änderung des Lastenhefts. Ohne sie muss der Entwurf auch diesen
Fall unabhängig vom Zeitpunkt machen.

**Übergabe:** F-5 und F-6 an den Architect, F-7 an den Operator.

---

# Letzte Nachschau zum verkleinerten Entwurf — 2026-12-23

**Gegenstand:** Zweig `spec-vermerk` @ `e7d30d4e5` (nicht auf `main`), verglichen mit `282b864ca` (ohne slice-621):
[ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) (Proposed) und
`spec/specification.md`. Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt. Blockierend ist hier allein
ein Ablauf, in dem jemand ein Recht zu Unrecht erhält oder der klar schlechter ist als auf `main`.

## Stand der früheren Findings

| ID | Stand | Beleg |
|---|---|---|
| F-1 | geschlossen | `POL-E2E-062` (a), (g), (h), (i) |
| F-2, F-5, F-7 | nicht gelöst, als Mangel benannt; siehe F-9 | „Offene Grenze, hier nicht gelöst“ in der ADR |
| F-3, F-4 | geschlossen | Rechtezähler ab slice-618; `POL-E2E-062` (c) |
| F-6 | gegenstandslos | Keine Berechnung wartet mehr; von `asOf` und `openCausesBefore` ist nichts übrig |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-8 | MEDIUM | Die Konsequenz „wird unbestimmt“ verschweigt die Reichweite: Der Wert wird für **alle** unbestimmt. Auch Unbeteiligte verlieren Rechte, die sie aus dem bisherigen Wert hatten, und Verbote darauf treffen zu (Ablauf 8). Ein Prüffall fehlt. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) | `docs/plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md` · „darin zu Gunsten der allein aktivierenden Person wirkt, wird unbestimmt, bis es bestätigt oder neu geschrieben ist“ | nein — kein Fall in `POL-E2E-062` | Folge einer Entscheidung unvollständig benannt |
| F-9 | LOW | Die offene Grenze nennt allein zwei Ändernde mit noch offenen Änderungen. Zum selben Mangel gehören der Weg über ein anderes Attribut desselben Auftrags (Ablauf 5) und die Wiederaufnahme nach `QUARANTINED` (Ablauf 7). Ein Folge-Slice liegt in `plan-start` noch nicht. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | wie oben · „Zwei Personen haben vor der Aktivierung je eine geprüfte Eingabe geändert“ | nein | Ergebnis nach einer Aktivierung hängt vom Zeitpunkt der Verarbeitung ab |
| F-10 | LOW | Die Urheber der Regel zählen noch einmal, wenn ein Eintrag mit älterem Beitrag „eingeht“. Gemeint ist auch der Weg über ein Attribut desselben Auftrags: Z2 an einem anderen Objekt speist Z, und Z speist Y am selben Objekt. Liest man „eingeht“ als unmittelbar gelesen, fehlt dort die aktivierende Person. | SPEC-386 Nr. 9 a) (1) | `spec/specification.md` · „Danach ist die Regel ein Beitrag, wenn der offene Eintrag eines berechneten Attributs eingeht“ | nein — `POL-E2E-062` (h) hat Z an einem anderen Objekt | Zwei Lesarten |

### Ablauf 8 zu F-8

W und Y gehören zum selben Paket und Objekt, einer Gruppe. Aus W haben ihre Mitglieder ein Recht. P ist noch nicht
begünstigt. P aktiviert als einzige Person mit Identität eine harmlose Regel für Y. Bevor deren Auftrag läuft, ändert C
eine Eingabe von W so, dass W auch P ein Recht gibt.

- **`main`, Auftrag von C zuerst:** Er prüft mit C. W wird geschrieben.
- **`main`, Auftrag der Aktivierung zuerst:** Er rechnet auch W und prüft mit P. W wird für alle unbestimmt.
- **Entwurf:** W wird in beiden Reihenfolgen für alle unbestimmt, bis jemand Unbeteiligtes bestätigt oder die Eingaben
  neu geschrieben sind.

## Antworten auf die Prüffragen

1. **Lücke bei einer allein aktivierenden Person:** geschlossen, mit der Lesart aus F-10. Geprüft sind der fremde
   Auftrag, das Ereignis, ein Prozess, der den Wert später liest, der selbst berechnete Wert, das Bestätigen, eine
   überschrittene Grenze, ein unbestimmtes Ergebnis, das Verwerfen und ein nachträglicher Zwischenwert. Nach der ersten
   Berechnung zählt die Person nicht mehr, wenn jemand anderes eine Eingabe neu ändert; so wäre es auch bei sofortiger
   Verarbeitung. **F-6** besteht nicht weiter. **F-5** besteht weiter, bei zwei Unterzeichnenden als Teil des benannten
   Mangels, bei einer als F-8. Beides geht zu Lasten, niemand gewinnt.
2. **Lässt sich F-8 ausnutzen?** Nur eingeschränkt. P braucht je Versuch einen neuen Stand mit einer zweiten
   Unterschrift, die Änderung eines anderen im kurzen Zeitraum bis zur ersten Berechnung und einen Wert, der P selbst
   begünstigt. P verliert dabei den eigenen Vorteil mit. Dasselbe Ergebnis erreicht P auf `main` schon heute, wenn der
   Auftrag der Aktivierung zuerst läuft, und ohne jede Aktivierung, wer eine Eingabe desselben Werts gleichzeitig ändern
   darf (`POL-E2E-037`). Es entsteht also kein neuer Zustand, er tritt nur häufiger ein. Das ist nicht klar schlechter
   als `main` und blockiert nicht.
   **Zulässig nach g)?** Ja. g) und h) schließen Vorteile aus und sagen nicht zu, dass jeder Wert geschrieben wird; l)
   regelt den unbestimmten Wert samt Bestätigung. Der Satz zum Zeitpunkt gilt der Ausnahme für zwei Unterzeichnende.
   Dass P an der Änderung von W keinen Anteil hat, macht die Abweisung strenger als nötig, aber nicht unzulässig.
3. **Neue Lockerung im fremden Auftrag?** Keine mit Vorteil zu Unrecht. Durch die Ausnahme der zwei Unterzeichnenden
   zählt dort auch eine einzelne geprüfte Änderung von U nicht mehr. Us Befehl ist aber schon mit der aktiven Regel und
   den ausstehenden Werten geprüft (SPEC-386 Nr. 4 f) und g)), und im Auftrag der Aktivierung gilt das heute ebenso.
4. **Einordnung der Zeitabhängigkeit:** richtig. Sie ist ein Mangel gegen
   [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und keine hingenommene Bedrohung, denn eine ADR
   kann keine Zusage des Lastenhefts aufheben. Er besteht auf `main` schon, geht allein zu Lasten der betroffenen Person
   und wird nicht größer.
   **Darf die ADR so angenommen werden?** Ja. Sie entscheidet eine andere Frage, schließt eine Lücke mit Vorteil und
   behauptet nicht, das Lastenheft sei an dieser Stelle erfüllt. Mit der Annahme ist der Mangel nicht genehmigt: Bis ihn
   der Folge-Slice behebt oder das Lastenheft geändert ist, gilt g) dort als nicht erfüllt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Reste des Wartens in Spezifikation und Prüffällen | geprüft, ohne Befund |
| Zwei Aktivierungen nacheinander, auch wenn die zweite ein anderes Attribut ändert; `POL-E2E-062` (d) | geprüft, ohne Befund |
| `Schärft:`, Alternativen, Trigger, Referenz-Richtung, Targets | geprüft, ohne Befund |
| Entwurf Nr. 0164: Der Schritt wartet auf den Auftrag der Aktivierung, dieser auf nichts | geprüft, ohne Befund |

## Verdikt der letzten Nachschau

**Vorlagereif:** ja. **Blockierend:** nichts. Neu: HIGH 0, MEDIUM 1, LOW 2. F-8 bis F-10 sind Klarstellungen im Text und
Prüffälle; am besten vor der Annahme, denn danach ist die ADR unveränderlich. Die Lastenheft-Frage aus F-7 stellt sich
erst mit dem Folge-Slice.

**Entscheidungen des Operators:**

1. Ist hinnehmbar, dass ein Wert für alle unbestimmt werden kann, weil er zufällig auch die allein aktivierende Person
   begünstigt (F-8)?
2. Darf der Mangel gegen g) bis zu einem eigenen Folge-Slice bestehen bleiben?

**Nachtrag, Abgleich mit `b0db466b3`:** F-8, F-9 und F-10 sind im Text erledigt; der Folge-Slice zu F-9 ist noch
anzulegen. Eine neue Regel gibt es nicht, F-10 legt allein die gemeinte Lesart fest. `POL-E2E-062` (h) und (j) stimmen,
hergeleitet, nicht ausgeführt; dass P in (j) nach T das Recht erhält, erlaubt
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) beim Bestätigen ausdrücklich; beim Neuschreiben
handelt allein T.
