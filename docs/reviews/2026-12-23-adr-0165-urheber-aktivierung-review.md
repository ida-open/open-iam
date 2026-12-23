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
