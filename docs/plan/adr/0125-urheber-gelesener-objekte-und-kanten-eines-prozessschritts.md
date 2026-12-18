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
anderen Ereignissen als `ObjectChanged.v2`. Hat eine Person ein so gelesenes Objekt oder eine Beziehung zu ihren
Gunsten geändert, prüft die Instanz ihre Wirkung allein gegen die Urheber ihres Ereignisses und des auslösenden Objekts
(SPEC-386 Nr. 8 c)). Beispiel: Die Regel liest die Abteilung über die Relation `x_abteilung`. P2 hängt sich an eine
andere Abteilung, und die Instanz von P1 weist P2 mit den Urhebern {P1} eine Rolle zu.

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt: „Auch die Personen, deren Handlungen
die Verarbeitung ausgelöst haben, auch über mehrere Verarbeitungsschritte, gelten für das von ihr Bewirkte als
Handelnde“. Ob eine Änderung, die ein Schritt allein liest, die Verarbeitung auslöst, sagt die Stelle nicht. Derselbe
Absatz nimmt aus: „Nicht zugesagt ist ferner, dass vom Zeitpunkt der Verarbeitung unabhängig ist, ob zu Lasten der
betroffenen Person abgewiesen wird oder ein Wert unbestimmt bleibt, wenn … eine frühere eigene Änderung nicht auf
eigene Vorteile geprüft wurde; einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht.“ Die
Ausnahme lässt offen, *wann* abgewiesen wird; sie lässt nicht zu, dass die Person den Vorteil gewinnt. Eine Änderung
an `x_abteilung` ist keine rechterelevante Eingabe nach SPEC-386 Nr. 1, wenn das Modell die Relation nicht liest; sie
wird beim Schreiben nicht auf Vorteile geprüft. Das ist der Fall der Ausnahme.

Bestand (gelesen am 2026-12-18):

- Jede Objektversion kann eine Herkunft mit `causes` tragen (`ObjectVersionProvenanceStore`, SPEC-441 Nr. 4 f)); eine
  Version ohne Herkunft liefert der Port ohne `provenance`. `versions` liefert jede gespeicherte Version (SPEC-441
  Nr. 4 e) (2)).
- Eine Relation trägt keine Urheber. `RelationInstance` führt Kennung, Art, Quelle, Ziel und Version
  (SPEC-441 Nr. 4). Ein Entfernen hinterlässt keine Zeile.
- Schreiben gleicher Werte erzeugt keine Version (SPEC-440 Nr. 2 d)), erneutes Anlegen einer bestehenden Relation keine
  Änderung (Nr. 2 e)).
- Die offenen Urheber (SPEC-386 Nr. 8 e)) halten Änderungen fest, die Eingaben berechneter Attribute sind. Sie
  entfallen mit dem Abschluss der Aufträge.
- Bei `RelationChanged.v2` ist das auslösende Objekt die Quelle der Relation, ihr Typ folgt aus `relationTypeId`
  (SPEC-465 Nr. 4, SPEC-462 Nr. 2 b)). Gelesen wird der Stand beim Schritt (SPEC-462 Nr. 2 c)). Diese Stellen gelten;
  der Kern liest die Quelle heute nicht und folgt ihnen.

## Entscheidung

Wir wählen **B — Urheber der gelesenen Stände**:

1. Ein Schritt, der `EVALUATE_RULE` oder `APPLY_COMMAND` auswertet, vereinigt in die Urheber seiner Wirkung
   (SPEC-386 Nr. 8 c)) die Urheber jedes Werts, den er über einen Relationspfad liest, und jeder Kantenmenge, über die
   er geht. Das gilt für jede Art von Auslöser, auch für deklarierte Ereignisse und `RelationChanged.v2`.
2. **Urheber eines gelesenen Werts** sind die `causes` der Herkunft der Version, in der das gelesene Attribut seinen
   gelesenen Wert erhielt: der jüngsten Version, deren Wert des Attributs von dem ihrer Vorgängerin abweicht, sonst der
   Anlage. Spätere Versionen, die andere Attribute ändern, ersetzen sie nicht; ein fehlender Wert hat die Version, die
   ihn entfernte, bzw. die Anlage. Fehlt dieser Version die Herkunft oder fehlt die Version, gelten die Urheber als
   `unknown` (SPEC-402 Nr. 8).
3. Eine **Kantenmenge** ist die Menge der Relationen einer Art an einem Objekt in einer Richtung (Quelle → Ziel oder
   umgekehrt). Jede Transaktion, die in ihr eine Relation anlegt oder entfernt, vereinigt die `causes` dieser Änderung
   in den Träger der Kantenmenge; keine Änderung ersetzt ihn. Eine Kantenmenge ohne Träger ist `unknown`. Den Träger
   stellt der Persistenzadapter in derselben Transaktion wie die Relation; der Port gehört zu `blf-api` (SPEC-441).
4. **Bestand ohne Urheber:** `unknown` endet allein auf zwei Wegen. (a) Eine echte Änderung des Attributs macht nach
   Nr. 2 ihre Urheber zu denen des neuen Werts; der alte Wert ist dann nicht mehr gelesen. Gleiches Schreiben ändert
   nichts. (b) Die **Übernahme des Bestands**: Zwei Personen mit Identität, die nicht dieselbe Person sind, legen vor
   und geben frei, je Mandant für einen Typ und seine Relationsarten. Die Freigabe setzt an jeder Version, deren
   Urheber nach Nr. 2 `unknown` sind, und an jeder Kantenmenge ohne Träger die Urheber `{ origin: CONFIRMATION,
   actors: Vorlegender, Freigebender }`, auditiert. Beide gelten danach als Urheber: Eine Wirkung zu Gunsten einer der
   beiden wird abgewiesen. Ein `CauseSet`, das `unknown` nicht trägt, ändert die Übernahme nicht. Einen anderen Weg gibt
   es nicht, auch kein Schreiben gleicher Werte.
5. **Lesart von [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g):** Eine gelesene Änderung zählt
   als auslösend, gleich ob sie vor oder nach dem Auslöser geschah. Grund ist der Halbsatz „einen Vorteil, den die
   Ausnahmen nicht zulassen, gewinnt sie auch dann nicht“: Er setzt voraus, dass eine frühere, nicht geprüfte eigene
   Änderung die Person nicht begünstigt; die Ausnahme davor lässt allein den Zeitpunkt der Abweisung offen. Der
   Halbsatz steht im Zusammenhang berechneter Werte; dass er für gelesene Werte eines Prozesses ebenso gilt, ist die
   Lesart. Nach der Annahme wird sie Spec-Satz und trägt dort die Markierung „Lesart der Spezifikation“. Wählt der
   Operator eine andere Lesart, gilt die Tabelle der Alternativen; hält er keine der drei, ist das CR-Bedarf nach
   [MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md) zum Satz der auslösenden Personen.

Der Spec-Satz entsteht erst nach der Annahme durch den Operator. Bis dahin bleibt der Ausgang der Bedrohung *offen*.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun, Ausgang *akzeptiert* | kein Bau | zulässig allein, wenn eine allein gelesene Änderung nie auslöst, auch nach dem Auslöser; dann gewinnt P2 die Rolle durch eine eigene, nicht geprüfte Änderung, und der Halbsatz „gewinnt sie auch dann nicht“ liefe für Prozesse leer; braucht eine eigene ADR mit Trigger |
| **B — Urheber der gelesenen Stände** (Version des Werts, Kantenmenge vereinigt) | hält den Halbsatz „gewinnt sie auch dann nicht“; fängt auch ein Entfernen; Objektseite nutzt die bestehende Versionsherkunft; Ergebnis für einen gelesenen Stand hängt nicht davon ab, wann die Änderung geschah | neuer Träger je Kantenmenge; Suche der Version je gelesenem Attribut; weist auch ab, wenn ein Begünstigter vor langer Zeit gelesenen Bestand geändert hat; Kantenmengen vergessen keinen Urheber |
| C — allein gelesene Änderungen nach dem Auslöser der Instanz | weniger Abweisungen; mit dem Wortlaut „ausgelöst“ vereinbar, wenn eine Änderung vor dem Auslöser nicht auslöst. Die Grenze am Auslöser betrifft den Zeitpunkt der Änderung, nicht den der Verarbeitung; der Satz zur Zeitunabhängigkeit spricht nicht gegen C | braucht dieselben Träger wie B und dazu eine Commit-Ordnung über Objekte und Relationen hinweg, also mehr Bau; P2 gewinnt die Rolle, wenn er vor dem Auslöser geändert hat, entgegen dem Halbsatz unter der Lesart in Nr. 5 |
| D — offene Urheber (SPEC-386 Nr. 8 e)) auch für Lesungen der Prozessdefinitionen | bestehender Mechanismus | Einträge entfallen mit den Aufträgen, die Instanz hat keinen solchen Auftrag; der Schutz hinge davon ab, ob ein Auftrag noch offen ist |
| E — Relationspfade in Prozessdefinitionen verbieten | kein neuer Träger | engt [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ein; Change Request |
| F — Urheber allein der letzten Version bzw. der letzten Änderung der Kantenmenge | einfachster Träger | U ändert `a` zu eigenen Gunsten, V danach ein anderes Attribut oder eine andere Relation derselben Menge, und die Urheber sind {V}; fail-open |

## Konsequenzen

- Positiv: Das Beispiel der Bedrohung endet mit `OWN_ADVANTAGE_REJECTED`, ebenso der Fall, in dem nach U eine andere
  Person ein anderes Attribut oder eine andere Relation derselben Menge ändert. Die Instanz mit `RelationChanged.v2`
  liest die Quelle als auslösendes Objekt und trägt die Urheber der Kantenmenge, über die sie geht.
- Negativ: Ein Begünstigter, der einen gelesenen Wert oder eine Kantenmenge früher selbst geändert hat, wird abgewiesen,
  auch wenn diese Änderung nichts mit der Instanz zu tun hat. Das ist fail-closed; einen Vorteil gewinnt niemand. Die
  Folge hängt an der Lesart in Nr. 5. Eine Kantenmenge sammelt Urheber ohne Ende; die Zahl ist durch die verschiedenen
  Einträge begrenzt, weil das Vereinigen gleiche Einträge zusammenfasst (SPEC-402 Nr. 1).
- Negativ, Bestand ohne Urheber: Eine Version ohne `provenance` (zulässig nach SPEC-441 Nr. 4 f) (1)) und jede
  Kantenmenge ohne Träger sind `unknown` (Nr. 2, Nr. 3). Nach SPEC-402 Nr. 8 führt eine Instanz, die über einen Pfad in
  solchen Bestand liest, allein entziehende Befehle aus (`END_ASSIGNMENT`, `DELETE_RELATION`); jeder andere Befehl und
  jede Activity führen sie nach `FAILED` (`CAUSES_MISSING`). Das endet je gelesenem Attribut mit seiner nächsten echten
  Änderung, sonst allein mit der Übernahme nach Nr. 4 (b). Die Nutzerdoku des bauenden Slice nennt beide Wege und die
  Instanzen, die bis dahin mit `CAUSES_MISSING` enden. Der Operator nimmt diese Folge mit der Annahme an.
- Grenze der Übernahme: Sie verschweigt einen früheren Urheber, den niemand kennt. Das ist die bewusste, auditierte
  Annahme zweier Personen, die selbst Urheber werden, keine stille Ersetzung; ohne sie bleibt `unknown`.
- Annahme, nicht gemessen: Der Träger je Kantenmenge kostet je Änderung einer Relation zwei Schreibvorgänge im selben
  Commit, die Suche nach Nr. 2 einen Lesevorgang über die Versionen je gelesenem Attribut. Hält das gegen die Last nach
  [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) nicht, entscheidet eine
  Folge-ADR über einen anderen Träger, etwa eine Herkunft je Attribut, nicht über das Verhalten.
- Folgepflicht nach Annahme: Spec-Sätze in SPEC-386 Nr. 8 c), SPEC-402 Nr. 8, SPEC-441 Nr. 4 und SPEC-462 Nr. 2, ein
  Abschnitt zur Übernahme mit Port, Berechtigung und Audit, die Kante dieses Ports in der Sicht; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall im Durchstich | Beispiel der Bedrohung, Fall „U ändert `a`, V danach `b`“, Fall mit `RelationChanged.v2`, alle mit erzwungener Reihenfolge, rot unter Mutation | `make e2e-embedded` |
| Port-Contract-Fall | Anlegen und Entfernen einer Relation vereinigen die `causes` an beiden Kantenmengen im selben Commit; eine zweite Änderung ersetzt die ersten nicht | `make contract-test` |
| Fall im Unit-Test | Übernahme: dieselbe Person als Vorlegender und Freigebender abgewiesen; `unknown` danach ersetzt, ein `CauseSet` ohne `unknown` unverändert; gleiches Schreiben lässt `unknown` stehen | `make test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert den Satz zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Oder ein Messlauf zeigt, dass der Träger je
Kantenmenge oder die Suche nach Nr. 2 die Schwelle von
[LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) reißt; der Lauf steht mit Stand
und Zahl in der Closure-Notiz des bauenden Slice.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed, Ausgang der Bedrohung zur Annahme durch den Betreiber | slice-558 |
| 2026-12-18 | Proposed, nach Spec-Review: Nr. 4 als Lesart benannt, Folge für Bestand ohne Herkunft in den Konsequenzen | slice-558 |
| 2026-12-18 | Proposed, nach der Nachschau: Urheber der Version des gelesenen Werts, Kantenmenge vereinigt statt ersetzt, Übernahme des Bestands statt Neuschreiben, Lesart auf den Halbsatz zum Vorteil gestützt, Option C neu bewertet, Option F | slice-558 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
