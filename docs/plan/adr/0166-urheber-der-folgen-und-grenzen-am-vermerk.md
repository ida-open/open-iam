# ADR-0166: Urheber der Folgen einer Neuberechnung und Grenzen am Vermerk

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** keine. Nr. 1 legt [ADR-0046](0046-urheber-und-prozessbefehle.md) Nr. 1 aus; siehe dort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und l),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0083](0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)

**Schärft:** [SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute)
Nr. 8 d), 8 e) und 9 a), [ARC-003](../../../spec/architecture.md#arc-003)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Berechnung schreibt einen Wert nicht, wenn er einer Person ein Recht gibt, die ihn mit ausgelöst hat. Der Wert ist
dann unbestimmt, und ein Vermerk nennt je geänderter Stelle, wer sie geändert hat. Zwei Punkte sind offen:

1. Ein Auftrag rechnet oft mehrere Attribute, ändert aber nur eines. [ADR-0046](0046-urheber-und-prozessbefehle.md)
   Nr. 1 sagt: „Jede Verarbeitung gibt es an alles weiter, was sie daraus erzeugt, bei zusammengefassten Aufträgen
   vereinigt.“ Offen ist, ob die Folgen des einen Attributs auch die Urheber der anderen tragen.
2. Der Vermerk nennt die Änderungen, mit denen eine Berechnung gerechnet hat. Eine Änderung, mit der nie eine Berechnung
   rechnete, kennt er nicht.

## Entscheidung

Wir wählen **A: Ein Urheber zählt dort, wo seine Änderung in den Wert eingeht**.

1. **Folgen.** „Daraus“ in ADR-0046 Nr. 1 meint den Anteil der einzelnen Änderung: Ein Ereignis des Zurückschreibens
   trägt allein die Urheber der Attribute, die es als geändert nennt. Wörtlich lässt sich der Satz strenger lesen, als
   Urheber des ganzen Auftrags. Mit der Annahme dieser ADR gilt die Lesart hier. Ein Vorteil entsteht daraus nicht: Ein
   Prozess, der ein anderes Attribut liest, nimmt dessen Urhebermenge mit (ADR-0125).
2. **Vermerk.** Am Vermerk steht jede Änderung, mit der eine Berechnung des Attributs gerechnet hat, und jede spätere
   Änderung derselben Stelle, bis eine jüngere sie ablöst. Was daneben liegt, sind die ersten zwei hingenommenen
   Bedrohungen unten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: Urheber zählen, wo ihre Änderung eingeht (gewählt)** | Unbeteiligte und unbekannte Urheber ohne Anteil halten nichts auf; Neuschreiben löst einen unbestimmten Wert | Zwei Randfälle bleiben, siehe unten |
| B: Ereignis mit allen Urhebern des Auftrags | Wörtliche Lesart von ADR-0046 | Ein unbekannter Urheber an einer unbeteiligten Eingabe hält jede Folge auf |
| C: Jede Änderung sucht alle abhängigen Werte und trägt sich dort ein, auch ohne Weg oder Wirkung | Beide Randfälle entfallen | Jede Änderung durchsucht alle abhängigen Werte über alle Zwischenwerte; ohne bestehenden Weg gibt es nichts, woran die Suche sie fände |

## Konsequenzen

- Positiv: Schreibt eine unbeteiligte Person alle Eingaben neu, wird der Wert wieder bestimmt.
- Negativ: die drei hingenommenen Bedrohungen.
- Folgepflicht: Beiträge je Stelle am Vermerk und am offenen Eintrag, Urheber je geändertem Attribut im Ereignis.

**Hingenommene Bedrohungen.** Die Grenze ist die Komponente aus `Schärft:`.

| Bedrohung | Warum hingenommen | Neu zu prüfen, wenn |
|---|---|---|
| U ändert eine Angabe, die ein unbestimmter Wert nicht liest. C stellt danach die Beziehung her, über die er sie liest. Geprüft wird C, nicht U; U kann ein Recht erhalten. | Us Änderung war für sich ohne Wirkung. Den Vorteil stellt C her, nicht U selbst, und C gewinnt dabei für sich nichts ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h)) | das Lastenheft verlangt, dass auch zählt, wer eine Angabe vor dem Herstellen des Wegs gesetzt hat |
| Dasselbe, wenn Us Änderung einen Zwischenwert gleich ließ oder ihr Weg entfiel, bevor eine Berechnung lief. Ob U zählt, kann hier davon abhängen, wann die Berechnung lief. | Wie oben. Der Satz zum Zeitpunkt in [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) steht beim Zusammenwirken von Zuweisungen, Aktivierungen, Zieländerungen und Bestätigungen; hier wirken allein gewöhnliche Änderungen zusammen | das Lastenheft bezieht diesen Satz auf jede Änderung |
| Ein Vermerk aus der Zeit vor den Beiträgen stammt aus einem Vorteil für U. Bei der nächsten Berechnung liest kein aktives Modell das Attribut, und der Vermerk endet ungeprüft. Wird danach ein Modell aktiv, das es liest, wirkt der früher abgewiesene Wert. | Gespeichert ist nicht, ob ein solcher Vermerk aus einem Vorteil oder aus einem Verwerfen stammt. Hielte er in jedem Fall, bliebe ein Wert aus einem Verwerfen ohne Identitätsverwaltung ohne Ausweg unbestimmt. Betroffen ist allein Entwicklungsbestand, und es braucht zwei Aktivierungen durch je zwei Personen | ein Bestand mit solchen Vermerken soll in einen produktiven Betrieb übernommen werden |

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `POL-E2E-060` a) bis d) | Ereignis allein mit den Urhebern der geänderten Attribute; je Teilfall rot unter seiner Mutation | `make test` |
| `POL-E2E-058`, `POL-E2E-059`, `POL-E2E-061` | Beiträge am Vermerk: eintragen, ablösen, Ende | `make test` |

## Re-Evaluierungs-Trigger

- Ein Prozess liest ein Attribut, ohne dass dessen Urhebermenge in seine Wirkung eingeht.
- Das Lastenheft regelt neu, wer als auslösende Person zählt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | slice-618, slice-619 |
| 2026-12-23 | Accepted | Freigabe durch den Operator |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
