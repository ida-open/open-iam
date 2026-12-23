# Review-Report: ADR-0201, Ein von anderen belegtes Ziel verbraucht keine Wiederholung — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md) in `695597fb1` auf dem Zweig
`plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i);
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) i);
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d)
- SPEC-119 Nr. 3; SPEC-164 bis 166, 210; SPEC-674 Nr. 3; SPEC-675 Nr. 2 und 7; SPEC-676 Nr. 3; SPEC-677 Nr. 1 bis 3,
  5, 7, 9; SPEC-678 Nr. 1 und 2; SPEC-679 Nr. 1 bis 3; SPEC-681; SPEC-682
- [ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) und
  [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md), beide `Proposed`, auf Berührung

**Vorgehen:** Abläufe, Zeiten, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Der Entwurf erlaubt mehr als die Entscheidung. Nr. 6 und `PTC-CT-27` lassen `STOPPED` ohne `STOP` nur bei Sperre oder Änderung anderer zu. Der Satz zu SPEC-678 Nr. 1 nennt für jede Fachdomäne daneben weiter „wegen einer eigenen Sperre“. **Ablauf:** Ein Connector von Open NET hält nach Fehlern einen eigenen Schalter geschlossen und liefert `STOPPED`. Das ist nach dem Satz zulässig. Nr. 9 e) lässt den Entzug ohne Höchstzahl warten und meldet `TARGET_OCCUPIED`, obwohl niemand das Ziel belegt. So verdeckt ein Connector einen echten Fehler, ohne den Vertrag zu brechen | Entscheidung Nr. 6 | Entwurf zu SPEC-678 Nr. 1 | ja, am Text | — |
| F-2 | MEDIUM, blockiert | Für eine Art von Zielen ist `PTC-CT-27` nicht erfüllbar. Der Fall gilt „für jedes Ziel, das ein Schreiben wegen einer Sperre … anderer ablehnt“ und verlangt „`beforeWrite` nicht gerufen“. **Ablauf:** Ein Ziel hat keine Sperre, die der Connector nehmen oder lesen kann, und lehnt erst den schreibenden Aufruf als belegt ab. Davor muss `beforeWrite` laufen (SPEC-678 Nr. 1). Ein richtiger Connector besteht den Fall nie. Für ein solches Ziel zählt außerdem jeder Fehlschlag als Versuch, und der Entzug endet weiter in Quarantäne; die akzeptierten Grenzen nennen das nicht | SPEC-678 Nr. 1; SPEC-677 Nr. 9 b) | Entwurf zu SPEC-682 Nr. 2; Akzeptierte Grenzen | ja, am Text | — |
| F-3 | MEDIUM, blockiert | Die Frage an den Operator sagt drei Dinge zu, die der Entwurf nicht hält. **(1)** „Dauert die Sperre länger als fünf Minuten, wird das gemeldet“: Ohne Jitter liegen die Übernahmen bei 256 und 512 s. Eine Sperre von sieben Minuten endet ohne `TARGET_OCCUPIED` und ohne `PROTECTIVE_MEASURE_BLOCKED`; die Tabelle der Abläufe sagt richtig „fünf bis etwa zehn“. **(2)** „spätestens fünf Minuten nach dem Ende der Sperre“: Warten zwei Entzüge auf dasselbe Gerät und sind zugleich fällig, sperrt einer, der andere trifft auf „ein anderes `apply`“ und wartet noch einmal bis zu 300 s. **(3)** „jede Schutzmaßnahme gemeldet, die in Quarantäne endet“: Der Entwurf nimmt `iam` aus | Entwurf zu SPEC-677 Nr. 9 e) und SPEC-676 Nr. 3 | Frage an den Operator; Entscheidung, Leitsatz und Nr. 4; Geprüfte Abläufe | ja, am Text | — |
| F-4 | LOW | `waitingSince` wird nur leer, wenn „eine Übernahme anders endet“. Aus `RETRYABLE` wird ein Auftrag aber auch ohne Übernahme `DISCARDED`, beim Löschen des Quellobjekts und beim Entfernen des Ziels (SPEC-119 Nr. 3). Bleibt der Wert stehen, zeigt die Metrik dauernd ein wachsendes Alter und den Alarm | SPEC-119 Nr. 3 | Entwurf zu SPEC-677 Nr. 9 e) | ja, am Text | — |
| F-5 | LOW | Nirgends steht, dass der Connector eigene Sperren am Ende des `apply` löst. Eine nach `STOP` oder einem Fehler gehaltene Sperre macht jede folgende Übernahme „belegt“. Vorher endete das nach acht Fehlschlägen, jetzt wartet es ohne Ende | SPEC-678 Nr. 1 | Entwurf zu SPEC-678 Nr. 1 | ja, am Text | — |
| F-6 | LOW | Zu [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) i) beantwortet die ADR nur „eskaliert“. Dort steht auch „begrenzt wiederholt“. Das trägt aus demselben Grund wie bei f), weil nichts gesendet wurde; der Satz gehört dazu | LH, Buchstabe i) | Entscheidung, „Lastenheft“ | ja, am Text | — |
| F-7 | LOW | Die Grenze „neue Sollversionen, beginnt die Zeit neu“ gilt auch für die Meldung: Ändert sich die Ressource alle paar Minuten, wird eine wartende Schutzmaßnahme nie als blockiert gemeldet. Die Grenze sollte das sagen | Entwurf zu SPEC-677 Nr. 9 e) | Akzeptierte Grenzen | ja, am Text | — |

---

## Wortlaut

**W-1 (F-1), SPEC-678 Nr. 1,** erster Satz:

> `STOPPED` heißt, dass er deshalb, für `iam` wegen einer eigenen Sperre oder für jede andere Fachdomäne wegen eines
> **belegten Ziels** anhielt und der Ausgang jedes gesendeten Aufrufs bekannt ist.

**W-2 (F-2), `PTC-CT-27`,** nach „die fremden Änderungen und die fremde Sperre bestehen weiter“:

> Kann der Connector die Belegung an diesem Ziel vor dem schreibenden Aufruf weder feststellen noch durch eine eigene
> Sperre ausschließen, ist `beforeWrite` genau einmal gerufen, alles andere gleich; der Nachweis nennt das.

Dazu unter „Akzeptierte Grenzen“:

> Meldet ein Ziel die Belegung erst am schreibenden Aufruf, zählt jeder Fehlschlag weiter als Versuch, und der Auftrag
> endet nach acht in Quarantäne.

**W-3 (F-3), Frage an den Operator,** Punkt „Ja“ und Schlusssatz:

> **Ja (Empfehlung):** Der Auftrag versucht es spätestens alle fünf Minuten erneut und läuft, sobald das Gerät dabei
> frei ist, ohne dass jemand eingreift. Warten mehrere Aufträge auf dasselbe Gerät, kann einer dabei noch einmal warten
> müssen. Hält die Sperre an, wird das nach fünf bis etwa zehn Minuten gemeldet, bei einer Schutzmaßnahme als
> Sicherheitsproblem; die Metrik zeigt es ab fünf Minuten. Nachteil: Der Auftrag wartet so lange, wie das Gerät gesperrt
> ist; beenden muss das der Betreiber. Geräte, die eine Sperre erst beim Schreiben melden, sind nicht erfasst.
>
> Mit der Annahme wird außerdem jede Schutzmaßnahme einer Fachdomäne außer der IAM-Provisionierung gemeldet, die in
> Quarantäne endet.

Im Leitsatz der Entscheidung „dauert es an, wird es nach fünf bis etwa zehn Minuten gemeldet“, in Nr. 4 „nach einer
langen mit dem nächsten Versuch, höchstens fünf Minuten später“, ebenso in der Zeile „zwei Stunden“. In Nr. 7 „außer für
`iam`“ mit dem Grund.

**W-4 (F-4), SPEC-677 Nr. 9 e),** statt „sobald eine Übernahme anders endet“:

> sobald eine Übernahme anders endet oder der Auftrag ohne Übernahme `DISCARDED` wird

In `PRV-CT-200`: „Quellobjekt während des Wartens gelöscht: `DISCARDED`, `waitingSince` leer, Metrik 0.“

**W-5 (F-5), SPEC-678 Nr. 1,** nach „nimmt der Connector vor `beforeWrite`“:

> und gibt sie mit dem Ende des `apply` frei, auch nach `STOP` und nach einem Fehler

In `PTC-CT-27`: „Nach `STOP` und nach einem Fehler vor dem Schreiben kann ein anderer sofort sperren.“

---

## Antworten auf die gestellten Fragen

1. **Lücke:** Sie besteht. Das gescheiterte Sperren liegt vor `beforeWrite` und zählt gegen `readRetries`; nach acht
   Fehlschlägen steht der Auftrag in `QUARANTINED`. Ein zu entfernender Inhalt ist keine Abweichung (SPEC-677 Nr. 7 c)),
   Nr. 7 f) legt nur ohne offenen Auftrag einen an. Es bleiben eine neue Sollversion und `RESUME`. Auch die Meldung
   fehlt: SPEC-676 Nr. 3 und SPEC-681 nennen erschöpfte Wiederholungen nicht. Die einzige Stelle mit „wird gemeldet“
   nach erschöpften Wiederholungen, SPEC-677 Nr. 9 b), gilt allein für `APPLIED` ohne `PROCEED`.
2. **Zusammenspiel:** Nach `STOP` gilt unverändert die Prüfung, die abwies. Ein früherer unbekannter Ausgang bleibt in
   `calls`; das Warten klärt ihn nicht und gibt nichts frei. Nach einem `PROCEED` derselben Übernahme zählt der Versuch.
   Für `iam` ändert sich außer der Form des Typs nichts. In `RETRYABLE` besteht keine Lease. Eine neue Sollversion
   überholt den wartenden Auftrag bei der nächsten Übernahme. Offen war allein das Verwerfen ohne Übernahme (F-4).
3. **Endloses Verdecken:** Innerhalb des Vertrags nur wegen F-1, mit W-1 nicht mehr. Wechselnde Ergebnisse helfen nicht:
   `readRetries` und `attempts` werden durch das Warten nicht zurückgesetzt, jeder andere Fehler zählt weiter. Gegen
   einen vertragswidrigen Connector genügen Metrik ab 300 s, Meldung und Vertragsfall. Andere Aufträge derselben Bindung
   hält das Warten nicht auf; an derselben Ressource gilt die bestehende Reihenfolge.
4. **Verträglichkeit:** [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
   [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md),
   [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) und
   [ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md) berühren weder `STOPPED` noch SPEC-677 Nr. 9.
   [ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) ergänzt `ProvisioningOrder` an
   anderer Stelle; seine Abweisung endet „anders“ und leert `waitingSince`, was richtig ist.
   [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) passt: Der Stand wird unter der
   Sperre geprüft.
5. **Lastenheft, Fälle, Frage:** Keine Änderung am Lastenheft nötig, F-6 ergänzt die Begründung. Die Mutationen treffen
   die genannten Fälle; W-2, W-4 und W-5 ergänzen drei Teilfälle. Die Frage ist erst mit W-3 richtig.

---

## Negativbefunde

- Zeiten in `PRV-CT-200` nachgerechnet: 2, 4, 8, 16 und 32 s folgen aus der Regel. Die Höchstwartezeit gilt nach dem
  Jitter, der Abstand liegt also nie über 300 s.
- Die Kennungen `PRV-CT-200`, `PRV-CT-201` und `PTC-CT-27` nennt in `spec/` und `docs/plan/` allein diese ADR.
- Kein doppelter Bericht: „nicht neben einer Meldung desselben Übergangs nach einer anderen Regel“ deckt SPEC-677
  Nr. 2 e), Nr. 5 und Nr. 7 g) ab.
- Der Weg über NETCONF, sperren, lesen, Entwurf füllen, `beforeWrite`, Commit, passt zu SPEC-678 Nr. 1.
- Decken-Regel: Der Entwurf nennt in keinem Satz für die Spezifikation eine ADR, einen Slice oder eine Welle.

---

## Verdikt

**Noch nicht vorlagereif.** F-1 bis F-3 blockieren; mit W-1 bis W-3 ist die ADR vorlagereif. W-4 und W-5 sollten in
derselben Änderung mit, F-6 und F-7 liegen beim Verfasser. Die gewählte Lösung selbst trägt.
