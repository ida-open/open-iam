# ADR-0125: Urheber gelesener Objekte und Kanten eines Prozessschritts

**Status:** Proposed

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Schärft:**
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 8 c),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4,
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 2,
[`ARC-004`](../../../spec/architecture.md#arc-004).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`, Fall `SEC-53` zu `THR-046`): Eine Prozessinstanz liest beim
Schritt auch Objekte, die eine Regel oder ein Befehlsfeld über Relationen erreicht. Instanzen entstehen auch aus
anderen Ereignissen als `ObjectChanged.v2`. Ändert eine Person ein so gelesenes Objekt oder eine Beziehung zu ihren
Gunsten, nachdem die Instanz entstanden ist, prüft die Instanz ihre Wirkung allein gegen die Urheber ihres Ereignisses
und des auslösenden Objekts (SPEC-386 Nr. 8 c)). Beispiel: Die Regel liest die Abteilung über die Relation
`x_abteilung`. P2 hängt sich an eine andere Abteilung, während die Instanz von P1 läuft, und die Instanz weist P2 mit
den Urhebern {P1} eine Rolle zu.

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt: „Auch die Personen, deren Handlungen
die Verarbeitung ausgelöst haben, auch über mehrere Verarbeitungsschritte, gelten für das von ihr Bewirkte als
Handelnde“, und das Ergebnis hängt, außer in den dort genannten Fällen, nicht davon ab, wann verarbeitet wird. Der
Ausgang *akzeptiert* widerspräche diesem Wortlaut; er wäre ein Change Request, keine Entscheidung dieses Repos. Offen
ist also allein, **wie** die Bedrohung gemindert wird.

Bestand (gelesen am 2026-12-18):

- Jede Objektversion kann eine Herkunft mit `causes` tragen (`ObjectVersionProvenanceStore`, SPEC-441 Nr. 4 f)); eine
  Version ohne Herkunft liefert der Port ohne `provenance`.
- Eine Relation trägt keine Urheber. `RelationInstance` führt Kennung, Art, Quelle, Ziel und Version
  (SPEC-441 Nr. 4). Ein Entfernen hinterlässt keine Zeile.
- Die offenen Urheber (SPEC-386 Nr. 8 e)) halten Änderungen fest, die Eingaben berechneter Attribute sind. Sie
  entfallen mit dem Abschluss der Aufträge.
- Bei `RelationChanged.v2` ist das auslösende Objekt die Quelle der Relation, ihr Typ folgt aus `relationTypeId`
  (SPEC-465 Nr. 4, SPEC-462 Nr. 2 b)). Gelesen wird der Stand beim Schritt (SPEC-462 Nr. 2 c)). Diese Stellen gelten;
  der Kern liest die Quelle heute nicht und folgt ihnen.

## Entscheidung

Wir wählen **B — Urheber der gelesenen Stände**:

1. Ein Schritt, der `EVALUATE_RULE` oder `APPLY_COMMAND` auswertet, vereinigt in die Urheber seiner Wirkung
   (SPEC-386 Nr. 8 c)) die `causes` jedes Objekts, das er über einen Relationspfad liest, und jeder Kantenmenge, über
   die er geht. Das gilt für jede Art von Auslöser, auch für deklarierte Ereignisse und `RelationChanged.v2`.
2. Die Urheber eines gelesenen Objekts sind die `causes` der Herkunft der gelesenen Version. Fehlt sie, gilt die Version
   als Version mit unbekannten Urhebern nach SPEC-402 (`unknown`). Ebenso gilt eine Kantenmenge ohne Träger nach Nr. 3
   als `unknown`.
3. Eine **Kantenmenge** ist die Menge der Relationen einer Art an einem Objekt in einer Richtung (Quelle → Ziel oder
   umgekehrt). Jede Transaktion, die in einer Kantenmenge eine Relation anlegt oder entfernt, schreibt an ihr die
   `causes` dieser Änderung fest. So trägt auch ein Entfernen seine Urheber. Den Träger stellt der Persistenzadapter
   in derselben Transaktion wie die Relation; der Port gehört zu `blf-api` (SPEC-441).
4. **Lesart von [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g):** Der Satz nennt „die
   Personen, deren Handlungen die Verarbeitung ausgelöst haben“, und sagt nicht, ob eine Änderung, die der Schritt liest
   und die vor dem Auslöser geschah, die Verarbeitung auslöst. Die Entscheidung liest sie als auslösend. Grund ist der
   folgende Satz derselben Stelle: Das Ergebnis hängt, außer in den dort genannten Fällen, nicht davon ab, wann
   verarbeitet wird. Eine Grenze am Auslöser machte es davon abhängig, ob eine gelesene Änderung kurz vor oder kurz nach
   dem Auslöser festgeschrieben wurde. Die Vereinigung hängt deshalb nicht davon ab, wann die gelesene Änderung geschah.
   Nach der Annahme wird diese Lesart Spec-Satz und trägt dort die Markierung „Lesart der Spezifikation“. Hält der
   Operator sie nicht, ist das CR-Bedarf nach
   [MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md) zum Satz der auslösenden Personen;
   Option C ist dann keine Ausweichlösung, weil sie die Zeitunabhängigkeit verletzt.

Der Spec-Satz entsteht erst nach der Annahme durch den Operator. Bis dahin bleibt der Ausgang der Bedrohung *offen*.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun, Ausgang *akzeptiert* | kein Bau | widerspricht [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „auch über mehrere Verarbeitungsschritte“ schon für Änderungen nach dem Auslöser, also unter jeder Lesart von Nr. 4; nur per Change Request zulässig |
| **B — Urheber der gelesenen Stände** (Objektversion und Kantenmenge) | zeitunabhängig wie [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); fängt auch ein Entfernen; Objektseite nutzt die bestehende Versionsherkunft | neuer Träger je Kantenmenge im Schema und Port; weist auch ab, wenn ein Begünstigter vor langer Zeit ein gelesenes Objekt geändert hat |
| C — allein Änderungen nach dem Auslöser der Instanz | weniger Abweisungen | braucht eine Commit-Ordnung über Objekte und Relationen hinweg; das Ergebnis hängt vom Zeitpunkt der Verarbeitung ab, entgegen [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) |
| D — offene Urheber (SPEC-386 Nr. 8 e)) auch für Lesungen der Prozessdefinitionen | bestehender Mechanismus | Einträge entfallen mit den Aufträgen, die Instanz hat keinen solchen Auftrag; zeitabhängig wie C |
| E — Relationspfade in Prozessdefinitionen verbieten | kein neuer Träger | engt [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ein; Change Request |

## Konsequenzen

- Positiv: Das Beispiel der Bedrohung endet mit `OWN_ADVANTAGE_REJECTED`. Die Instanz mit `RelationChanged.v2` liest
  die Quelle als auslösendes Objekt und trägt die Urheber der Kantenmenge, über die sie geht.
- Negativ: Ein Begünstigter, der ein gelesenes Objekt oder eine Kante früher selbst geändert hat, wird abgewiesen, auch
  wenn diese Änderung nichts mit der Instanz zu tun hat. Das ist fail-closed; einen Vorteil gewinnt niemand. Die Folge
  hängt an der Lesart in Nr. 4.
- Negativ, Bestand ohne Herkunft: Eine Objektversion ohne `provenance` (zulässig nach SPEC-441 Nr. 4 f) (1)) und jede
  Kantenmenge, die vor dem Bau des Trägers zuletzt geändert wurde, gelten als `unknown` (Nr. 2). Nach SPEC-402 Nr. 8
  führt eine Instanz, die über einen Pfad in solchen Bestand liest, allein entziehende Befehle aus (`END_ASSIGNMENT`,
  `DELETE_RELATION`); jeder andere Befehl und jede Activity führen sie nach `FAILED` (`CAUSES_MISSING`). Ein Prozess,
  der über Relationspfade liest und zuweist oder anlegt, wirkt also nach dem Wechsel nicht mehr, bis das gelesene Objekt
  bzw. die Kantenmenge neu geschrieben ist; die nächste Änderung bringt ihre `causes` mit.
- Umgang mit dem Altbestand: Urheber werden nicht nachträglich gesetzt. Sie lassen sich nicht wissen, und eine leere
  Menge als Ersatz wäre fail-open, weil sie die Urheber der Bedrohung verschwiege. Wer einen solchen Prozess betreibt,
  schreibt die gelesenen Objekte bzw. Kantenmengen einmal neu, als berechtigte Person, die dann Urheber ist; die
  Nutzerdoku des bauenden Slice nennt diesen Weg und die Instanzen, die bis dahin mit `CAUSES_MISSING` enden. Der
  Operator nimmt diese Folge mit der Annahme an.
- Annahme, nicht gemessen: Der Träger je Kantenmenge kostet je Änderung einer Relation zwei Schreibvorgänge im selben
  Commit. Hält das gegen die Last nach
  [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) nicht, entscheidet eine
  Folge-ADR über einen anderen Träger, nicht über das Verhalten.
- Folgepflicht nach Annahme: Spec-Sätze in SPEC-386 Nr. 8 c), SPEC-402 und SPEC-441 Nr. 4; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall im Durchstich | Beispiel der Bedrohung und ein Fall mit `RelationChanged.v2`, beide mit erzwungener Reihenfolge, rot unter Mutation | `make e2e-embedded` |
| Port-Contract-Fall | Anlegen und Entfernen einer Relation schreiben die `causes` an beiden Kantenmengen im selben Commit | `make contract-test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert den Satz zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Oder ein Messlauf zeigt, dass der Träger je
Kantenmenge die Schwelle von [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
reißt; der Lauf steht mit Stand und Zahl in der Closure-Notiz des bauenden Slice.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed, Ausgang der Bedrohung zur Annahme durch den Betreiber | slice-558 |
| 2026-12-18 | Proposed, nach Spec-Review: Nr. 4 als Lesart benannt, Folge für Bestand ohne Herkunft in den Konsequenzen | slice-558 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
