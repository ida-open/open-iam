# Review-Report: Prozessbefehl mit pseudonymisiertem Wert, Einarbeitung von main (slice-317) — 2026-12-23

**Review-Art:** Design — Spezifikation gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** `e96a7793e` und der Merge `0bdb3d4a0` auf dem Zweig `spec-vermerk` (nicht auf `main`); dazu zwei Fragen
zum Bestand (Warten eines Prozessschritts, Neuschreiben eines pseudonymisierten Werts).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md),
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und l)
- SPEC-124, SPEC-235 bis SPEC-238, SPEC-242, SPEC-340, SPEC-386, SPEC-401, SPEC-440, SPEC-462; Plan zu slice-627;
  `AGENTS.md`

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Zwei neue Zusagen haben keinen Prüffall. (i) Ein Wert, den die Auswertung auf O ergibt und der keinen Tresoreintrag hat, ist jeder gespeicherten Form ungleich, und das Auswerten legt nichts an. (ii) `propose` nennt bei `DETERMINISTIC` die Gleichheitsformen, mit denen die Vorbereitung prüft. `PSEUDO-E2E-024` (a) bis (e) setzt allein `TOKENIZED`, und in keinem Teil liest O einen selbst geschriebenen Wert. Folge eines Fehlers: Ablauf 1. | SPEC-238 Nr. 1 c), SPEC-401 Nr. 3 b) und Nr. 4 a) (2), SPEC-236 Nr. 1 | `spec/specification.md` · `PSEUDO-E2E-024` | ja, durch zwei weitere Teilfälle | Neue Zusage ohne Prüfform |
| F-2 | MEDIUM, spätere Festlegung | Ob das Neuschreiben desselben pseudonymisierten Werts den früheren Beitrag am Vermerk ablöst, ist widersprüchlich. Nach SPEC-386 Nr. 9 a) (1) ist es keine Änderung, nach SPEC-440 Nr. 2 d) stets eine. Der Plan zu slice-627 (Zelle N3) erwartet keinen Beitrag, der offene Eintrag aus derselben Schreibung bringt ihn aber über die Berechnung ein (Ablauf 3). | SPEC-386 Nr. 8 e) und Nr. 9 a) (1), SPEC-440 Nr. 2 d) | `spec/specification.md` · „Schreiben desselben Werts ist keine“ | nein — kein Prüffall zum Vermerk nennt ein pseudonymisiertes Attribut | Allgemeiner Satz trifft auf Sonderregel |
| F-3 | MEDIUM, spätere Festlegung | Ein Schritt wartet nicht auf die Aufgabe eines Vermerks, auch wenn sie aus seiner eigenen Schreibung entstand. Liest er das Attribut noch unbestimmt, scheitert er nach seinen Versuchen. Der Entzug bleibt aus, wenn die Definition nicht auf das spätere Ereignis hört (Ablauf 2). | SPEC-401 Nr. 4 a) (4) „Warten“, SPEC-340 Nr. 3 d), [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4 | `spec/specification.md` · „Sie steht aus, solange der offene Eintrag“ | nein — kein Prüffall verbindet Warten und Aufgabe des Vermerks | Regel zum Warten kennt neue Art von Aufgabe nicht |

### Ablauf 1 zu F-1

Ein Prozess setzt das `TOKENIZED`-Attribut X und beendet danach mit `END_ASSIGNMENT` eine Rolle von U, wenn X nicht
dem X eines verbundenen Objekts M gleicht.

1. U ändert nach dem Ereignis die Angabe, aus der X entsteht. N schreibt deshalb den Klartext von M, O ergab einen
   anderen, den noch niemand gespeichert hat.
2. Der nächste Schritt vergleicht auf O. Richtig ist „ungleich“, und die Rolle endet.
3. Behandelt der Bau den fehlenden Eintrag als nicht entscheidbar, scheitert der Schritt, und U behält die Rolle durch
   die eigene Änderung. Legt er beim Auswerten einen Eintrag an, liegt Klartext gesiegelt im Tresor, zu dem keine
   Objektversion gehört.

Kein Prüffall würde dabei rot. Genügen dürfte je ein Teilfall: dieser Ablauf, und (a) mit einem `DETERMINISTIC`-Attribut
nach einem Schlüsselwechsel.

### Ablauf 2 zu F-3

K wird aus S und einem Zwischenwert Z berechnet und trägt einen Vermerk mit einem Beitrag von U an S.

1. Ein Prozess schreibt S und liest danach K; bei „nein“ endet eine Rolle von U. Seine Schreibung löst den Beitrag von U
   ab und legt die Aufgabe des Vermerks an.
2. Der gewöhnliche Auftrag aus der Schreibung ist fertig. Z steht noch aus, deshalb bleibt K unbestimmt, und die Aufgabe
   wartet in `PENDING`. Sie steht in keinem offenen Eintrag, also wartet der Schritt nicht.
3. Der Schritt endet mit `EVALUATION_BASIS_DORMANT`, nach seinen Versuchen geht die Instanz nach `FAILED`.
4. Z wird fertig, die Aufgabe beendet den Vermerk und schreibt „nein“. Das ist ein neues Ereignis `ObjectChanged.v2`.

- **Definition auf Änderungen dieses Typs:** Das Ereignis startet eine neue Instanz, denn der Auslöser filtert nur nach
  Typ und Art der Änderung (SPEC-462 Nr. 2 a)). Sie entzieht die Rolle.
- **Definition mit anderem Auslöser** (Anlage, Relation, eigenes Ereignis, oder K liegt an einem anderen Objekt und wird
  über eine Relation gelesen): Es entsteht keine neue Instanz. Die Rolle bleibt, bis etwas anderes den Prozess auslöst.

### Ablauf 3 zu F-2

K vergleicht das pseudonymisierte Attribut S eines Objekts mit S eines anderen. U hat S so gesetzt, dass K ihm ein Recht
gäbe; die Berechnung hat das abgewiesen, der Beitrag von U ist `rejected`.

1. C, unbeteiligt, setzt S auf denselben Klartext.
2. Nach SPEC-440 Nr. 2 d) ist das eine Änderung. Es entstehen Version, Ereignis, offener Eintrag mit höherer `revision`
   und Auftrag.
3. Die Berechnung übernimmt den offenen Eintrag als Beitrag von C. Er löst den von U ab, die Prüfung läuft allein gegen
   C, der Vermerk endet, und U erhält das Recht.

Bei einem nicht pseudonymisierten Attribut ändert Schritt 1 nichts, und K bleibt unbestimmt. Dort müsste C den Wert erst
auf einen anderen und dann zurück setzen.

## Antworten auf die Prüffragen

1. **Ergänzung für den Prozessschritt:** Sie folgt aus
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (erst Pseudonym, dann
   Regeln; bei Ausfall kein Teilzustand) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
   h). Geprüfter und geschriebener Wert sind gleich:
   - *Gleichzeitiges Anlegen:* Ein vorhandener Eintrag ist bis zum Ende der Transaktion gebunden. Entsteht zwischen
     Prüfen und Schreiben ein neuer, scheitert `record` am Suchschlüssel, und der ganze Schritt samt Prüfung läuft neu.
   - *Schlüsselwechsel:* Die Zeile des Siegelschlüssels ist ab `propose` geteilt gesperrt; fehlt sie und legt sie ein
     anderer an, läuft der Schritt neu. Für `MAC`-Schlüssel gilt die bestehende Voraussetzung der zwei Schritte.
   - *Rückgriff auf O:* O bildet seine Form selbst neu. Von N bleiben nur Sperren, die mit der Transaktion enden.
   - *Zwei neue Werte mit demselben Klartext in einem Befehl:* Sie können nicht kollidieren. Der Kontext enthält das
     Attribut, und ein Befehl nennt jedes Attribut einmal.
   - *Eigener Vorteil:* Ich finde keinen Weg, ihn über `TOKENIZED` zu verbergen. Trägt die Identität von U den Klartext
     schon, liefert `propose` deren Form, und der Vergleich ist wahr. Ohne Eintrag gibt es keinen gleichen Wert.
2. **Wert auf O ohne Tresoreintrag:** Die Regel trägt.
   - *Früherer Schritt schrieb genau diesen Klartext:* Dann gibt es einen Eintrag, solange die Objektversion besteht.
     `equalityForms` findet ihn, und der Vergleich ist wahr.
   - *Zwei gelesene Positionen mit demselben neuen Klartext:* Der Fall kann nicht eintreten. Verglichen wird nur
     dasselbe Attribut. Einen nicht gespeicherten Wert trägt auf O allein das auslösende Objekt, also je Attribut eine
     Position; jede andere liest eine gespeicherte Form. Ein pseudonymisiertes Attribut lässt sich auch nicht in
     ein anderes kopieren (SPEC-238 Nr. 1).
   - Es fehlt allein der Prüffall (F-1).
3. **Keine ADR nötig:** Trifft zu. [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) legt den Port und die
   Verfahren fest, nicht seine Operationen. Reihenfolge, Zufallstoken und Wiederverwendung bleiben.
   [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) erweitert den Port des
   Tresors; der bleibt hier unverändert, und die Sperrreihenfolge auch. Prüfen vor Schreiben steht schon in
   SPEC-401 Nr. 3 b).
4. **Merge `0bdb3d4a0`:** Vollständig. Jede Zeile der Historie und des ADR-Index beider Seiten ist da, `main` zuerst,
   ebenso das Lastenheft 0.118.0. In der Roadmap ist allein die Zeile zu `wave-014-nachtraege-am-kern` durch die Fassung
   des Zweigs ersetzt; sie nennt jeden Slice der Fassung von `main` weiter.
5. **Warten auf den Vermerk:** Ein Entzug kann ausbleiben, aber nur in der zweiten Lage von Ablauf 2, sichtbar mit
   `FAILED`. Niemand gewinnt dadurch ein Recht; U behält höchstens eines. Gezielt herbeiführen kann U das kaum: Der
   eigene Befehl zu eigenen Gunsten wird sofort abgewiesen, ein Vermerk entsteht nur bei gleichzeitigen Änderungen, nach
   einer Aktivierung oder über der Grenze. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt
   für einen Prozess auf einem berechneten Wert mit selbst gesetzten Angaben ausdrücklich nicht zu, dass das Ergebnis
   vom Zeitpunkt unabhängig ist. Es ist also kein Widerspruch zum Lastenheft.
6. **Neuschreiben eines pseudonymisierten Werts:** U kann sich nicht selbst freischreiben. Sein Befehl wird gegen den
   letzten bestimmten Wert geprüft und abgewiesen (SPEC-386 Nr. 4 f)), und über einen Prozess bleibt U Urheber. Durch
   eine andere Person geht es (Ablauf 3). Das ist kein neues Recht dieser Person: Mit zwei Schreibvorgängen erreicht sie
   dasselbe bei jedem Attribut, und [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) will, dass
   Neuschreiben durch Unbeteiligte löst. Sie muss dafür den Klartext kennen und eingeben. Offen ist, ob ein einziges
   Schreiben desselben Werts genügt. [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md)
   spricht in den Konsequenzen von „anderen Werten“; das stützt die Lesart „keine Änderung“.

## Was blockiert, was später genügt

| Punkt | Wann | Was |
|---|---|---|
| F-1 | vor dem Merge | zwei Teilfälle in `PSEUDO-E2E-024` |
| `main` erneut einarbeiten | vor dem Merge | `main` liegt mit dem Abschluss von slice-582 weiter (`3774c526f`). Ein Probe-Merge hat sechs Konflikte: Roadmap und die Pläne zu slice-583, slice-618, slice-619, slice-621 und slice-622. 19 Dateien des Zweigs nennen slice-582 noch unter `in-progress/`. Spezifikation und ADRs sind konfliktfrei |
| F-2 | vor dem Bau von slice-627 | Lesart wählen; Empfehlung: Derselbe Wert löst auch pseudonymisiert nichts ab. Dann muss auch der offene Eintrag aus dieser Schreibung den Beitrag stehen lassen und seine Urheber nur ergänzen |
| F-3 | vor dem Bau des Wartens nach slice-617 | Den Schritt auf die Aufgabe eines Vermerks warten lassen, soweit sie aus seiner Schreibung oder einer Aktivierung entstand, aber nicht, wenn sie selbst auf einen Auftrag in `QUARANTINED` wartet; sonst die Grenze in der Anwenderdokumentation nennen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Sperrreihenfolge: Zeile des Siegelschlüssels und Tresoreintrag vor weiteren Objekten nach dem Rückgriff | geprüft, ohne Befund; ein Deadlock ist `CONFLICT` mit Wiederholung |
| Ausfall in Vorbereitung oder `apply` | geprüft, ohne Befund; Wiederholung ohne Versuch, der Entzug wird nachgeholt (SPEC-124) |
| Klartext in Ausgaben, in `originalState` oder im Tresor nach dem Rückgriff | geprüft, ohne Befund |
| Eigene Wiederholung nach zweitem Scheitern | geprüft, ohne Befund |
| Decken-Regel und Historie-Zeile von `e96a7793e` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Neue Zusage ohne Prüfform · Allgemeiner Satz trifft auf Sonderregel · Regel zum Warten
kennt neue Art von Aufgabe nicht

## Verdikt

**Merge-blockierend:** ja, allein wegen F-1. Das ist eine fehlende Prüfform, kein Fehler der Regel. F-2 und F-3
blockieren nicht: Sie widersprechen weder dem Lastenheft noch einer Entscheidung, und gebaut ist davon noch nichts.

**Übergabe:** F-1 an den Verfasser, F-2 und F-3 an den Architect. Dieser Report ersetzt keine Verifikation.

---

# Fix-Nachweis zu F-1 — 2026-12-23

Eintrag des Verfassers (Architect), keine Nachschau. Hergeleitet, nicht ausgeführt.

| Punkt | Behebung |
|---|---|
| F-1 (i) | `PSEUDO-E2E-024` (f) baut Ablauf 1 nach: Der Vergleich auf O ist ohne Tresoreintrag „ungleich“, die Rolle endet, der Tresor führt keinen Eintrag zum Klartext der Ereignisversion. Rot, wenn der Wert als nicht entscheidbar gilt oder das Auswerten einen Eintrag anlegt |
| F-1 (ii) | `PSEUDO-E2E-024` (g) wiederholt (a) mit einem `DETERMINISTIC`-Attribut nach einem Schlüsselwechsel. Rot, wenn `propose` allein die Form unter dem aktiven Schlüssel nennt. Der zweite Lauf ohne Vorteil wird rot, wenn `propose` keine Gleichheitsformen nennt: Dann bliebe jeder Vergleich offen und jede Änderung abgewiesen |
| `main` erneut einarbeiten | `639e15e74` ist eingearbeitet; Spezifikation und ADRs hat `main` seit dem letzten Einarbeiten nicht geändert. Verweise auf slice-582 zeigen nach `done/` |

F-2 und F-3 sind unverändert offen.
