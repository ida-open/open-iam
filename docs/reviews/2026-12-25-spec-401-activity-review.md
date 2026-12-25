# Review-Report: Spezifikation zu Schreibungen einer Activity (slice-780) — 2026-12-25

**Review-Art:** Design · **Gegenstand:** `s-780-activity.patch` und `slice-780-planwortlaut.md` (sha256 `22d2389fc96a`),
gelesen gegen `main` `ad5feef4f`; Spezifikation und Pläne sind dort gleich `30018ff25`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 3 und 4, SPEC-402 Nr. 7, SPEC-124, SPEC-441 Nr. 4 f), SPEC-457 Nr. 5, SPEC-462 Nr. 5;
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g);
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
[ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md),
[ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md); Pläne slice-297, -643, -780, -789;
Planreview zu slice-780; `ProcessVersionHistory.kt`, `ProcessStandwahl.kt`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | „Fremd geändert“ nennt den Zeitpunkt nicht, zu dem O gilt. Liest die Activity `q`, schreibt `s` und setzt danach ein eigener `APPLY_COMMAND` `q` neu, trägt O beim Lesen von `s` ein anderes `q` als die Version vor dem Befehl. `s` gilt dann als offen, obwohl niemand fremd geändert hat: Entzug im Zweifel oder `FAILED`. | SPEC-401 Nr. 4 a) (5), erster Satz; [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 5 | Patch · „wenn O dort einen anderen typisierten Wert trägt“ | ja — neue Zelle A4 d) | Zeitpunkt nicht festgelegt |
| F-2 | LOW | „Zeitraum“ zählt jede Änderung vor dem Befehl, „Fremd geändert“ prüft allein die letzte Version davor. Liest r1 `p`, überschreibt ein Schritt `p` mit einem Literal und verzweigt erst danach ein `BRANCH` über r1, bleibt die Änderung von U an `p` unbemerkt, und ein Entzug kann ausbleiben. Bei berechneten Attributen vergleicht „Festgestellt“ mit der gesperrten Version und zählt so auch spätere Änderungen. | SPEC-401 Nr. 4 a) (5) „Activity“, Zeitraum | Patch · „die Objektversion unmittelbar vor dem Befehl“ | ja — neue Zelle A3 | Zwei Sätze widersprechen sich |
| F-3 | MEDIUM | Der Text für Anwender nennt den Halt allein für Werte über eine Relation. Er tritt auch bei berechneten Attributen ein: bis slice-643 immer, danach etwa, wenn ein verbundenes Objekt höchstens eine Stunde vor oder nach dem Auslöser geändert wurde. Ein Entzug, der im Test wirkt, kann im Betrieb deshalb ausbleiben. | SPEC-401 Nr. 4 a) (5) „Nicht feststellbar“ | Planwortlaut · „Liest ein Parameter einer Activity einen Wert über eine Relation“ | ja — Review | Grenze unvollständig genannt |
| F-4 | LOW | Zelle C19 in slice-643 erwartet ohne fremde Änderung den Wert der gesperrten Version. Nach dem Patch ist es der Wert nach dem Befehl. | SPEC-401 Nr. 4 a) (5) „Activity“ | slice-643 §3 · „offen; gesperrte Version“ | ja — Review | Plan folgt altem Satz |
| F-5 | LOW | B10 trägt den Fall. Die Satztabelle von slice-297 führt SPEC-441 Nr. 4 f) (3) aber allein auf B7, und keine Probe hält fest, dass ein unvollständiger Feldbeleg weiter als fehlende Herkunft gilt. | SPEC-441 Nr. 4 f) (3), SPEC-401 Nr. 4 g) | slice-297 §3 · „B10“ | ja — Review | Satz ohne Zelle |

## Wortlaut

**F-1 und F-2**, SPEC-401 Nr. 4 a) (5) „Activity“, der Punkt „Fremd geändert“ wird:

> - **Fremd geändert** ist ein Eingang am auslösenden Objekt, wenn er auf O unmittelbar vor dem Befehl offen war, wenn O
>   dort zu diesem Zeitpunkt einen anderen typisierten Wert trug als die Objektversion unmittelbar vor dem Befehl oder
>   wenn deren Wert nach b) auf eine fremde Änderung zurückgeht. Eine Position, die eine Bedingung liest, ist es auch,
>   wenn eine Fremdversion nach dem Ereignis und vor dem Befehl sie nennt. Spätere eigene Schreibungen ändern daran
>   nichts. Ein berechnetes Attribut ist es nach „Festgestellt“, mit der Objektversion unmittelbar vor dem Befehl an
>   Stelle der gesperrten; steht nicht fest, ob eine Änderung vor dem Befehl lag, zählt sie.

Dazu in slice-780 §3:

- A4, vierter Fall: „d) ohne fremde Änderung setzt ein eigener `APPLY_COMMAND` `q` nach dem Abschluss auf einen anderen
  Wert“ — `s` bekannt, O und N gleich. Rot: O von heute statt O vor dem Befehl.
- A3, weiterer Lauf: „U ändert `p`, r1 läuft, ein eigener Schritt setzt `p` auf ein Literal, danach verzweigt `BRANCH`
  über r1 zur Activity“ — `s` offen. Rot: allein die Version vor dem Befehl zählt.

**F-3**, `docs/user/auftraege-und-warteschlangen.md`, der erste Satz des Texts wird:

> Liest ein Parameter einer Activity einen Wert über eine Relation oder ein berechnetes Attribut, oder verzweigt der
> Prozess vorher über eine Regel, die das tut, kann ein späterer Schritt eine Angabe, die diese Activity geschrieben
> hat,
> unter Umständen nicht verwenden: Die Instanz endet dann mit `FAILED`, und ein Entzug in diesem Schritt bleibt aus.

Der zweite Satz (Ausweg) bleibt; er gilt auch für berechnete Attribute.

**F-4**, slice-643, C19, Erwartung: „offen; Wert der Objektversion nach dem Befehl; `PROVENANCE_MISSING`, nach der
Feststellung aus (5)“.

**F-5**, slice-297:

- Satztabelle: „`SPEC-441` Nr. 4 f) (3)“ → „B7; Schreibung einer anderen Instanz: B10“.
- B10, Klasse, am Ende: „; Gegenproben: der Feldbeleg der anderen Instanz ist nicht leer, nennt aber die gelesene
  Position nicht; die eigene Activity schrieb die Position“. Erwartung, am Ende: „; in den Gegenproben weiter
  `PROVENANCE_MISSING`“. Rote Mutation, am Ende: „; jeder unvollständige Feldbeleg gilt als fremde Änderung“.

## Antworten auf die Fragen

- **Abweichung (a), spätere Änderung an der Position:** richtig. O trägt den Wert, den auch die sofortige Verarbeitung
  ergäbe. Ändert die betroffene Person `s` danach, weichen O und N ab, sie zählt als hinzugekommen, und O wirkt: Der
  Entzug tritt ein. Offen zu lassen, was feststeht, widerspräche der
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 5.
- **Abweichung (b), Eintrag ohne Bedingung:** richtig. Die Bedingung aus dem Planreview übersieht den Fall, dass die
  Activity erst durch die Änderung von U den alten Wert schreibt. Der Eintrag allein macht nichts bekannt; der lesende
  Schritt prüft die Eingänge.
- **Eigener Vorteil:** keiner gefunden. Die Urhebermenge einer Position wächst allein und wird auch bei gleichem Wert
  ergänzt (SPEC-402 Nr. 7 b)). O liest sie im neuesten Stand; auch nach einer späteren Überschreibung nennt sie, wer den
  Wert der Activity beeinflusst hat.
- **Halt mit `PROVENANCE_MISSING`:** Er trifft übliche Prozesse, wenn drei Dinge zusammenkommen: Eine Activity schreibt
  am auslösenden Objekt, ein Parameter oder eine Regel davor liest über eine Relation, und ein späterer Schritt liest
  die
  geschriebene Angabe. Dann bleibt der Entzug immer aus, auch ohne fremde Änderung. Bei Relationen fällt das im ersten
  Test auf; bei berechneten Attributen nicht unbedingt (F-3). Das Lastenheft lässt dieses Ende zu
  ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): „ebenso, wenn sich nicht feststellen lässt, ob
  es eine solche Änderung gab“), und der Ausweg über `APPLY_COMMAND` trägt: O und N lesen den Pfadwert dort gemeinsam.
- **Keine ADR nötig:** trägt.
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 1
  verlangt den Eintrag auch ohne Änderung, die Tabelle nennt die offene
  Position bei fremd geänderten Eingaben, und „Weitere Grenzen“ den Halt.
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) bleibt unberührt. Wer den Halt durch
  einen Entzug im Zweifel ersetzen will, braucht eine neue ADR.
- **B10 statt B12:** B10 deckt beide Wege (`RelationChanged.v2`, Activity), die Urheber und beide Teststufen. Es fehlt
  allein F-5.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-401 Nr. 4 a) (1), (4), k) (5); SPEC-124; SPEC-456 Nr. 5 a) | geprüft, ohne Befund |
| Mehrere Befehle derselben Activity, auch wenn der erste einen Parameter oder dieselbe Position schreibt | geprüft, ohne Befund |
| Decken-Regel: kein Verweis auf ADR oder Slice im Patch | geprüft, ohne Befund |
| Der Patch lässt sich auf `main` anwenden | geprüft mit `git apply --check` |
| Nachtrag zu slice-789, V5 | auf `main` schon so: `ASSIGN_ROLE` nennt kein Modell |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zeitpunkt nicht festgelegt · Zwei Sätze widersprechen sich · Grenze unvollständig
genannt · Plan folgt altem Satz · Satz ohne Zelle

## Verdikt

**Frei: nein**, bis der Wortlaut zu F-1 und F-2 im Patch steht. Mit ihm ist der Text frei zur Vorlage;
eine weitere Lesung
braucht es nicht, wenn er wörtlich übernommen wird. F-3 bis F-5 gehen in die Pläne.
