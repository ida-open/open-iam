# Review-Report: LH-FA-50 g), Satz A (Beseitigen eines Hindernisses) — 2026-12-23

**Review-Art:** Design — Entwurf eines Satzes gegen Lastenheft, Spezifikation und angenommene ADRs.

**Gegenstand:** Satz A nach dem Verwerfen von
[ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md), Stelle nach „… wer genehmigt hat, gilt
weiter als auslösende
Person.“ Das Lastenheft ist unverändert (`main`, `79da986d6`).

**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

**Eingangs-Kontext:** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) c),
[LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c); SPEC-386 Nr. 8 c), SPEC-402 Nr. 7 e) und f);
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
[ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) mit Review;
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (`21992a7fb`) mit Satz
B; `AGENTS.md`.

Die Abläufe sind am Text hergeleitet. Es lief kein Test.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| A-1 | HIGH | Der Satz erfasst auch das Warten auf ein Ereignis. Wer das erwartete Ereignis herbeiführt, gilt danach nicht mehr als auslösend und bekommt aus dem nächsten Schritt eine Rolle | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „auch über mehrere Verarbeitungsschritte“; SPEC-386 Nr. 8 c) | „Gelingt ein früherer Schritt … nur, weil eine Person etwas geändert … hat“ | ja — Fall nach Ablauf 1 | Ausnahme weiter als ihr Zweck |
| A-2 | MEDIUM | „die Entscheidung für sie“ ist mehrdeutig: Wahl des Wegs, Prüfung im späteren Schritt oder ob er überhaupt eintritt. In der letzten Lesart hebt der zweite Satz den ersten auf; in der mittleren zählt mehr, als SPEC-402 Nr. 7 f) (1), (3) und (4) zählen lässt | SPEC-402 Nr. 7 e) und f) | „der Inhalt der späteren Wirkung oder die Entscheidung für sie“ | nein | Mehrdeutige Anforderung |
| A-3 | LOW | „noch als Handelnde nach h)“ und der letzte Satz sind entbehrlich. Handelnde ist die Person hier nur, weil sie als auslösend gilt, und ihre eigene Änderung berührt der Satz nicht | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | „weder als auslösende Person noch als Handelnde nach h)“ | nein | Doppelte Aussage |

### Abläufe zu A-1

- **1, Rolle für sich selbst:** V löst einen Prozess aus. Schritt 1 wartet auf eine Änderung an der Identität von U,
  Schritt 2 weist U eine Rolle zu. U ändert ein beliebiges eigenes Attribut. Schritt 1 gelingt nur deshalb. Der Inhalt
  der Zuweisung hängt nicht davon ab. Heute zählt U über das konsumierte Ereignis, und die Zuweisung wird abgewiesen.
  Nach Satz A bekommt U die Rolle ohne Zustimmung anderer.
- **2, zwei Rollen durch eine Person:** Schritt 1 fragt für I Rolle R1 an, Schritt 2 wartet auf die Genehmigung,
  Schritt 3 fragt R2 an. M genehmigt R1. Heute entscheidet M nicht über R2, weil M im konsumierten Ereignis steht. Nach
  Satz A entscheidet M über beide.

## Antworten

1. **Widersprüche:**
   - [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und SPEC-386 Nr. 8 c): ja, durch A-1. Mit der
     Endfassung nicht mehr.
   - [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h): nein. Die Änderung der Person selbst bleibt
     geprüft.
   - [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung): nein. Dessen c) schließt
     Antragsteller, Begünstigten, dieselbe Person und die Person aus, die die
     Vorgesetzte zuletzt gesetzt hat. Das gilt weiter. Wer nur ein Hindernis beseitigt hat, ist keiner davon, darf also
     über die Anfrage eines späteren Schritts entscheiden, solange er nicht selbst begünstigt ist. Der Ausschluss
     auslösender Personen steht in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), und genau ihn
     regelt der Satz. So ist es auch heute.
   - [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod): nein. Hat die Person eine Ausnahme der
     Funktionstrennung genehmigt, die die spätere Zuweisung selbst
     braucht, hat sie nicht allein ein Hindernis für einen früheren Schritt beseitigt.
   - [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
     [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md): nein, abgesehen von A-1. Der
     Satz entscheidet, wie „Erreichen“ in
     [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 a) zu lesen
     ist, und bestätigt deren Aufzählung.
2. **SPEC-402 Nr. 7 e):** Satz A sagt mehr als dieser, weil er konsumierte Ereignisse freistellt (A-1). Die Endfassung
   passt zum heutigen Stand; die Spezifikation braucht keine Änderung. Dass sie Regelresultate nur über `BRANCH` und
   `result` zählt, ist damit gedeckt.
3. **Satz B:** verträglich. A regelt, wer als auslösend gilt, B, welches Ergebnis nicht zugesagt ist. Auch der Zusatz
   zu F-20 passt: Er zählt Personen, deren Änderung in eine gelesene Angabe gelangte, und das nimmt A aus. Reihenfolge:
   erst A, dann die Sätze „Nicht zugesagt …“.
4. **Form:** Anforderung, keine Technik. Verständlich erst mit der Endfassung.

## Endfassung

> Wer allein ein Hindernis beseitigt, an dem ein früherer Schritt einer Verarbeitung gescheitert ist oder gescheitert
> wäre, gilt dadurch für die Wirkungen ihrer späteren Schritte nicht als auslösende Person. Auslösend bleibt, wer ein
> Ereignis herbeiführt, auf das die Verarbeitung wartet, und wer etwas ändert, von dem Inhalt oder Weg einer späteren
> Wirkung abhängen, auch über das, was ein früherer Schritt ermittelt oder geschrieben hat.

## Was der Betreiber damit annimmt

Eine Person kann durch das Beseitigen eines Hindernisses eine Rolle bekommen, ohne dass jemand zustimmt. Beispiel:
Schritt 1 legt eine Beziehung an, von der es nur eine geben darf, Schritt 2 weist U eine Rolle zu. U entfernt die alte
Beziehung, und beide Schritte gelingen. Wer eine Rolle bekommt, legen weiter Auslöser und freigegebenes Regelpaket fest.
Das Scheitern eines Schritts schützt deshalb nicht vor einer Vergabe: Soll sie von etwas abhängen, muss die Definition
es als Bedingung prüfen. Das gehört in die Anwenderdokumentation.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h), [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) c), [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c) | geprüft, ohne Befund |
| Zusammenspiel mit Satz B und dem Zusatz zu F-20 | geprüft, ohne Befund |

## Summary

HIGH 1, MEDIUM 1, LOW 1, INFO 0. **Finding-Klassen:** Ausnahme weiter als ihr Zweck · Mehrdeutige Anforderung · Doppelte
Aussage

## Verdikt

**Blockierend:** ja für den vorgeschlagenen Wortlaut (A-1); die Endfassung ist vorlegbar. **Übergabe:** an Architect,
die Freigabe an den Betreiber.

## Nachtrag: Übernahme

**Datum:** 2026-12-23. Die Endfassung steht wörtlich im Lastenheft 0.118.0 (`af0deb01a`). A-1 bis A-3 sind damit
geschlossen.
