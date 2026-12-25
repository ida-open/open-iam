# Review-Report: SPEC-401 — Warten auf eine Neuberechnung

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-642-warten.patch` (SHA-256 `69ccf70a…`) gegen `742ab2c59`; Bau in slice-767 und einem Folge-Slice
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch, Begründung mit Planwortlaut, Befunde F-1 bis F-5 des Plan-Reviews zu slice-642.
- SPEC-401 Nr. 4 a) (4), (5), (7), h) und k), SPEC-124, SPEC-004, SPEC-386 Nr. 6, 8 e) und 9 a), „Recalculation“ Nr. 1
  bis 6 der Spezifikation.
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md),
  je Entscheidung.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Das Warten über Zwischenwerte hat kein Ende, das ein Einzelner nicht hinausschieben kann. In zwei Lagen trägt jeder neue Eintrag des Zwischenwerts wieder den Beitrag der eigenen Schreibung, obwohl eine fremde Änderung ihn auslöste. Der Entzug bleibt dann aus, solange U weiter ändert. Der Satz „zögert so keinen Entzug hinaus“ stimmt nicht. | [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2; SPEC-386 Nr. 6, 8 e) und 9 a) (1) | SPEC-401 Nr. 4 a) (4), „Zwischenwerte“ | ja, Fälle unten | Warten ohne Grenze bei fremder Änderung |
| F-2 | HIGH | Die Reihenfolge, in der der Schritt die Stufen abfragt, fehlt. Fragt er erst den Zwischenwert und dann den ersten Auftrag, kann dieser dazwischen fertig werden: Beides erscheint erledigt, der neue Eintrag bleibt unbemerkt, und der Schritt entscheidet mit dem alten Wert. | SPEC-441 Nr. 2 c); SPEC-004 j) | SPEC-401 Nr. 4 a) (4), „liest der Schritt vor dem Wert“ | ja, Unit | Lesereihenfolge unvollständig |
| F-3 | MEDIUM | Ein Auftrag, dessen Versuche erschöpft sind und dessen letzte Prüfung mit `POLICY_LIMIT_EXCEEDED` endet, bleibt nach SPEC-004 j) unverändert in `IN_PROGRESS`. Kein Commit setzt ihn nach `PENDING`, `lastCode` entsteht also nicht, und der Schritt wartet ohne Ende. | SPEC-004 j), „Gelesen und unverändert“ | SPEC-004, `lastCode`; SPEC-401 Nr. 4 a) (4) | ja, Unit | Endzustand ohne Ausgang |

### F-1: die beiden Lagen

`s` und `q` gehen in `m` ein, `m` in `k`; der Prozess schreibt `s`, U ändert `q` bzw. `s`.

- **Offen gebliebener Eintrag:** Aus der Schreibung von `s` entstanden zwei Aufträge. Der eine rechnet `m` und ist
  fertig, der andere rechnet einen unbeteiligten Wert und steht in `QUARANTINED` oder endet immer wieder mit
  `POLICY_LIMIT_EXCEEDED`. Der Eintrag von `s` bleibt dann offen (SPEC-386 Nr. 8 e)). Ändert U nun `q`, nimmt die
  Berechnung von `m` die Beiträge aller offenen Einträge auf, auch den von `s`. Der neue Eintrag von `m` nennt also
  jedes Mal die eigene Schreibung.
- **Gleicher Stand:** `revision` ist der Stand des Rechtezählers. Er steigt nur bei rechterelevanten Änderungen. Liest
  allein der Prozess `k` und kein Modell, trägt eine spätere Änderung von `s` durch U dieselbe Stelle und denselben
  Stand wie die eigene Schreibung und gilt als eigene.

Eine genauere Zuordnung löst das nicht vollständig. Die Frist, die für die Aufgabe eines Vermerks schon gilt, löst
beide Lagen: In beiden ist eine fremde Änderung nach (5) festgestellt.

### F-1: Wortlaut

*SPEC-401 Nr. 4 a) (4)*, „beim Warten auf die Aufgabe eines Vermerks mit der Frist am Ende dieses Punkts“ ersetzen:

> beim Warten auf die Aufgabe eines Vermerks und auf die Folgen eines Zwischenwerts mit der Frist am Ende dieses Punkts

*Ebenda*, „Eine laufende fremde Änderung an einer anderen Quelle des Zwischenwerts zögert so keinen Entzug hinaus.“
ersetzen:

> Eine laufende fremde Änderung an einer anderen Quelle des Zwischenwerts hält ihn so in der Regel nicht auf. Nennt ihr
> Eintrag dennoch einen solchen Beitrag, weil der Eintrag der eigenen Schreibung noch offen ist oder die fremde Stelle
> und Stand mit ihr teilt, endet das Warten mit der Frist.

*Ebenda*, den letzten Absatz ersetzen:

> Auf die Aufgabe eines Vermerks und auf Einträge und Aufträge aus der Änderung eines Zwischenwerts wartet der Schritt
> nicht länger, wenn `blockWaits` (SPEC-124) die Zahl der Wiederholungen erreicht hat, nach der das Backoff vor dem
> Jitter die Höchstwartezeit erreicht (SPEC-166: 8), und nach (5) eine fremde Änderung an einer Quelle des Attributs
> festgestellt ist. Das gilt nicht, solange für das Attribut oder einen Zwischenwert ein Auftrag unmittelbar aus der
> eigenen Schreibung oder der Aktivierung aussteht oder der letzte Durchlauf der Aufgabe oder eines Auftrags, auf den
> sie oder der Schritt wartet, mit `POLICY_UNAVAILABLE` endete. Trägt das Attribut nach dieser Frist noch einen
> bestimmten Wert, während Folgen eines Zwischenwerts ausstehen, liest N es wie eines mit `UndeterminedValue`, und es
> gilt (7).

Ohne den letzten Satz wirkte N nach der Frist mit dem alten Wert, auch zu Gunsten Dritter.

*SPEC-124*, „`blockWaits` zählt die Durchläufe des laufenden Schritts, die auf die Aufgabe eines Vermerks warteten.“
ersetzen:

> `blockWaits` zählt die Durchläufe des laufenden Schritts, die auf die Aufgabe eines Vermerks oder allein auf Folgen
> eines Zwischenwerts warteten (SPEC-401 Nr. 4 a) (4)).

In SPEC-124 ebenso „das Ende des Wartens auf die Aufgabe eines Vermerks bestimmt“ durch „das Ende des Wartens mit Frist
bestimmt“.

*SPEC-401 Nr. 4 h), dreizehntens*, am Ende ergänzen:

> Bleibt der Eintrag von `s` offen, weil ein unbeteiligter Auftrag daraus in `QUARANTINED` steht, und ändert U vor
> jedem Durchlauf `q`, oder schreibt U vor jedem Durchlauf `s` beim selben Stand des Rechtezählers, wartet der Schritt
> höchstens acht Durchläufe; danach endet die Rolle im Zweifel, und niemand erhält eine andere.

### F-2: Wortlaut

*SPEC-401 Nr. 4 a) (4)*, „Ob eine Neuberechnung aussteht, liest der Schritt vor dem Wert des Attributs.“ ersetzen:

> Ob eine Neuberechnung aussteht, liest der Schritt vor dem Wert des Attributs, und zwar von der geschriebenen Position
> zum Attribut hin, Stufe für Stufe, oder alles in einem Lesestand: Der Commit, der einen Auftrag abschließt, legt den
> Eintrag der nächsten Stufe an.

Zelle dazu: „der erste Auftrag wird zwischen zwei Abfragen fertig“, Erwartung „wartet“, rot unter „Zwischenwert zuerst
abgefragt“.

### F-3: Wortlaut

*SPEC-401 Nr. 4 a) (4)*, nach „auch nicht während dessen Wiederholung; seine `causes` zählen dann für beide Kandidaten
mit.“:

> Ebenso wenig wartet er auf einen Auftrag, dessen `attempts` `MAX_RECALC_ATTEMPTS` erreicht hat und dessen Lease
> abgelaufen ist: Er gilt wie einer in `QUARANTINED` (SPEC-004 e) und j)).

Zelle dazu in slice-767, bei W4: „Versuche erschöpft, Lease abgelaufen, Prüfung endet mit `POLICY_LIMIT_EXCEEDED`:
wartet nicht“.

## Antworten auf die Fragen

- **Entzug bleibt aus oder wird hinausgezögert:** ja, nach F-1 bis F-3. Mit dem Wortlaut endet jedes Warten, das ein
  Einzelner auslösen kann, nach acht Durchläufen.
- **Verklemmung:** keine. Der wartende Schritt endet ohne Wirkung und hält keine Sperre; keine Neuberechnung wartet auf
  einen Prozess.
- **Zusammengefasste Aufträge:** richtig. Gleich sind allein Aufträge derselben Ursache. Rechnet ein fremder Auftrag die
  eigene Schreibung mit, nennt sein Eintrag beide Beiträge (Z4).
- **Quarantäne und Verwerfen:** Der Auftrag selbst hält nicht auf. Seine Wirkung auf den Eintrag ist F-1. Nach dem
  Verwerfen trägt der Wert einen Vermerk, und dessen Regeln gelten.
- **Abgelaufene Lease:** `lastCode` bleibt richtig stehen; der Endfall ist F-3.
- **Zwischenstand bis Welle 14:** nicht schlechter als heute. Der Schritt wartet zusätzlich nur auf endliche Aufträge
  aus
  der eigenen Schreibung oder einer Aktivierung und entscheidet danach höchstens mit demselben alten Wert wie heute. Die
  Grenze ist im Plan ehrlich benannt: ein Entzug kann ausbleiben, kein Release davor. Die Frist aus F-1 gehört in den
  neuen Slice oder in slice-652; bis dahin gilt derselbe Vorbehalt für das Release.
- **ADR:** keine nötig.
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4 trägt das
  Warten auf die Neuberechnung aus der eigenen Schreibung,
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md)
  Nr. 2 die Frist bei fremder Änderung. Ohne F-1 widerspräche der Text dem Zweck dieser Frist.

## Negativbefunde

- `lastCode`: Entstehen, Erhalt und Entfernen sind bis auf F-3 vollständig; `PERS-CT-24` prüft das Feld.
- `attributeIds` ist im Aktivierungsauftrag schon festgelegt; der Bestand ohne das Feld wartet eher zu viel.
- Warten am `EVALUATE_RULE` auch bei bestimmtem Wert: richtig, sonst hielte der Kern ein altes Ergebnis fest.
- Bestand ohne `contributions` oder `ownWrites`: führt nicht zu unbegrenztem Warten.
- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- Der Patch lässt sich anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen:** Warten ohne Grenze bei fremder Änderung; Lesereihenfolge unvollständig; Endzustand ohne Ausgang.

## Verdikt

**Nicht frei** wegen F-1 bis F-3. Weil F-1 die Frist und den Ausgang danach ändert, ist nach der Einarbeitung eine
kurze Nachschau nur zu diesen Sätzen nötig.

## Übergabe

F-1 bis F-3 an den Verfasser; die Zellen danach an den Planner.

## Nachtrag: Nachschau zu r2

**Gegenstand:** `s-642-warten-r2.patch` (SHA-256 `8fb16468…`) gegen `9ad47a77f`; geprüft sind allein die Änderungen
gegenüber r1 und die Aufteilung in `s-642-planwortlaute-r2.md`.

- **F-1 bis F-3 behoben:** Alle Wortlaute stehen in SPEC-401 Nr. 4 a) (4) und h) und in SPEC-124.
- **„in diesem Schritt“ und „gespeichert wird dadurch nichts“:** richtig. Das Attribut und seine Urhebermenge bleiben
  unberührt; der nächste Schritt fragt neu.
- **`blockWaits` in der Tabelle zu SPEC-454:** stimmt mit SPEC-124 überein.
- **Reihenfolge innerhalb einer Stufe:** richtig und nötig. Wer erst die Aufträge und dann den Eintrag oder den
  Aktivierungsauftrag liest, übersieht Aufträge, die dazwischen entstehen. Die Begründung im Text trifft zu: Jeder
  Commit, der Aufträge anlegt, ändert auch den Eintrag bzw. den Aktivierungsauftrag.
- **Lesart zu [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2:** vertretbar, kein
  Widerspruch. Ein Folgeauftrag entsteht aus der Änderung des Zwischenwerts, nicht aus der Schreibung selbst. Zählte er
  als „gewöhnlicher Auftrag aus der eigenen Schreibung“, liefe die Frist in den Lagen aus F-1 leer, gegen ihren Zweck.
- **Aufteilung:** Kein Zwischenstand ist schlechter als heute.
  - Nach slice-767 wartet der Schritt allein auf Aufträge unmittelbar aus der eigenen Schreibung oder einer Aktivierung.
    Sie sind über ihre Ursache bestimmt, nicht über `revision`; ein Einzelner verlängert sie nicht. Während eines
    Ausfalls der Policy wartet der Schritt jetzt, statt mit dem alten Wert zu entscheiden; das ist sichtbar.
  - Nach slice-652 kommt das Warten auf die Aufgabe eines Vermerks zugleich mit seiner Frist.
  - Der neue Slice danach bringt das Warten über Zwischenwerte ebenfalls zugleich mit der Frist.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | LOW | Das Risiko zur nicht feststellbaren Änderung nennt nur die Uhrentoleranz von einer Stunde. Ist eine Quellmenge `unknown` oder bildet sie den Pfad nicht ab, steht die Änderung nie fest, und die Frist greift nicht. | SPEC-401 Nr. 4 a) (5), „Nicht feststellbar“ | Planwortlaut, neuer Slice, §6 | ja, am Text | Grenze unvollständig benannt |

Wortlaut zu F-4, im Risiko nach „so lange kann sich ein Entzug verzögern“:

> Ist eine Quellmenge `unknown` oder bildet sie den Pfad der Regel nicht ab, steht die Änderung nie fest; der Schritt
> wartet dann, solange jemand weiter ändert, und meldet das mit `RECALCULATION_PENDING`.

**Verdikt zu r2: frei.** F-4 betrifft allein den Plan und blockiert nicht. d-check auf dem gepatchten Stand: 0 Befunde.
Nicht gefahren sind `make gates`, Tests und Mutationen.
