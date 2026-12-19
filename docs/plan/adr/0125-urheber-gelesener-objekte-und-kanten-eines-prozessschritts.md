# ADR-0125: Wachsende Urhebermengen der Stände, die ein Prozessschritt liest

**Status:** Proposed

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
(geschärft, nicht abgelöst; siehe Kontext), [ADR-0124](0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md).

**Schärft:**
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 8 c),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 und Nr. 4 b) und d),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 und 8,
[`SPEC-406`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4,
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 3 und 6,
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-340`](../../../spec/specification.md#spec-340--ruhende-beziehungen) Nr. 1 und 5 c),
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53`),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) (`THR-046`),
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 2 und 3,
[`ARC-004`](../../../spec/architecture.md#arc-004).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`, Fall `SEC-53` zu `THR-046`): Eine Prozessinstanz liest
beim Schritt Werte am auslösenden Objekt und an Objekten, die ein Ausdruck über Relationen erreicht. Hat eine Person
einen so gelesenen Wert oder eine Beziehung zu ihren Gunsten geändert, ohne dass die Änderung auf eigene Vorteile
geprüft wurde, weil das Modell den Wert nicht liest, prüft die Instanz ihre Wirkung heute allein gegen die Urheber
ihres Ereignisses und der Ereignisversion (SPEC-386 Nr. 8 c), SPEC-401 Nr. 4). Beispiele: P2 hängt sich über
`x_abteilung` an eine andere Abteilung, und die Instanz von P1 weist P2 mit den Urhebern {P1} eine Rolle zu. U setzt
`wunschrolle` an der eigenen Identität, V ändert danach `abteilung`, und die Instanz aus Vs Ereignis liest
`wunschrolle` direkt und weist U die Rolle mit den Urhebern {V} zu.

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): „Auch die Personen, deren Handlungen die
Verarbeitung ausgelöst haben, auch über mehrere Verarbeitungsschritte, gelten für das von ihr Bewirkte als
Handelnde“, und: „Nicht zugesagt ist ferner, dass vom Zeitpunkt der Verarbeitung unabhängig ist, ob zu Lasten der
betroffenen Person abgewiesen wird …, wenn … eine frühere eigene Änderung nicht auf eigene Vorteile geprüft wurde;
einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht.“ Offen bleibt danach allein, *wann*
abgewiesen wird; dass die Person den Vorteil gewinnt, ist ausgeschlossen.

Drei Prüfrunden eines Vorentwurfs, der die Urheber eines gelesenen Werts an der letzten nachweislichen Änderung
enden ließ, fanden in derselben Klasse Lücken: Wo eine Regel bestimmen muss, ab wann frühere Urheber nicht mehr
zählen, braucht sie einen Vergleich, und jede Lesung, jeder Schlüsselzustand und jede Befehlsart, die der Vergleich
nicht abdeckt, lässt einen Urheber verloren gehen. Diese Entscheidung ersetzt den Vorentwurf durch ein Modell ohne
Ende.

Bestand (gelesen am 2026-12-19):

- Jede Objektversion kann eine Herkunft mit `causes` tragen (`ObjectVersionProvenanceStore`, SPEC-441 Nr. 4 f));
  eine Version ohne Herkunft liefert der Port ohne `provenance`. Dass jede Version eine Herkunft erhält, sagt die
  Stelle nicht: (1) und (4) lassen Versionen ohne Herkunft zu. Die Historie entfällt mit dem Objekt bzw. Mandanten
  (SPEC-441 Nr. 4 a) und d)).
- Eine Relation trägt keine Urheber (`RelationInstance`, SPEC-441 Nr. 4); ein Entfernen hinterlässt keine Zeile. Ein
  Ruheeintrag (SPEC-340 Nr. 1, Nr. 5 c)) ändert, was eine Auswertung aus einer Relation ableitet (Nr. 3 d)), ohne
  die Relation zu ändern.
- Ausdrücke lesen allein über `attr` mit `source` `resource`, wahlweise mit einem `path` aus Relationen,
  **vorwärts** gelesen (SPEC-460 Nr. 3). Regelresultate fließen über `BRANCH` und `result` in spätere Schritte
  (SPEC-462 Nr. 3). Eine Activity erhält allein Parameter aus Ausdrücken und `ProcessCommands` (SPEC-462 Nr. 5).
- [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bildet bei `APPLY_COMMAND` nach
  `ObjectChanged.v2` die Kandidaten O (Ereignisversion samt belegter Eigenänderungen) und N (gesperrte Version) und
  legt fest, welche Änderungen **nach** der Ereignisversion in N eingehen. Änderungen **vor** der Ereignisversion
  behandelt sie nicht. Diese Entscheidung fügt jedem Kandidaten einen weiteren Summanden seiner Urheber hinzu und
  lässt Kandidatenbildung, Wahl, hinzugekommene Identität, Fallback, Wegwechsel und Folgeinstanz unverändert; sie
  schärft [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), ohne eine ihrer Festlegungen
  aufzuheben.
- Bei `RelationChanged.v2` ist das auslösende Objekt die Quelle der Relation (SPEC-465 Nr. 4, SPEC-462 Nr. 2 b)),
  gelesen wird der Stand beim Schritt (SPEC-462 Nr. 2 c)).

## Entscheidung

Wir wählen **K — wachsende Urhebermenge je gelesenem Stand**. Fünf Regeln; jede Ausnahme steht an der Regel, die
sie einschränkt.

1. **Stände.** Ein Stand ist (a) eine Position eines Objekts: ein Attribut oder `$id`, oder (b) eine Kantenmenge:
   die Relationen einer Art mit einem Objekt als Quelle, samt ihrer Ruheeinträge. Andere Stände kann ein Ausdruck
   nicht lesen (SPEC-460 Nr. 3); kommt eine Leseform hinzu, ist das ein Re-Evaluierungs-Trigger.
2. **Menge eines Stands.** Jeder Stand hat eine Urhebermenge, ein `CauseSet` nach SPEC-402 Nr. 1. Sie ist die
   Vereinigung der `causes` jeder Transaktion seit der Anlage des Objekts, die den Stand nach a) oder b) ändert. Die
   Anlage zählt für jeden Stand des Objekts, auch für ein Attribut ohne Wert und für `$id`.
   - a) Eine Position ändert eine Version, deren gespeicherte Form der Position byteweise von der der Vorgängerin
     abweicht, auch beim Entstehen oder Entfallen eines Werts. Eine abweichende Form desselben Werts, etwa eine
     andere Kodierung oder ein Pseudonym unter einem anderen Schlüssel, zählt ebenso; das fügt Urheber hinzu und
     nimmt keinen weg. Ein Schlüssel wird für den Vergleich nicht gebraucht. Voraussetzung, durch einen Unit-Fall
     gehalten: Zwei verschiedene Werte einer Position haben nie dieselbe gespeicherte Form (kanonische Form nach
     SPEC-443 Nr. 3, `D1` und `T1` nach SPEC-237).
   - b) Eine Kantenmenge ändert jede Transaktion, die in ihr eine Relation anlegt oder entfernt, auch beim Löschen
     eines Objekts, oder die zu einer ihrer Relationen einen Ruheeintrag anlegt, erneuert oder entfernt, auch durch
     Bestätigen.
   - c) Die Menge wird nur vereinigt, nie ersetzt. Kein Weg entfernt einen Eintrag oder `unknown`; sie endet allein
     mit ihrem Objekt bzw. Mandanten.
3. **Lesen.** Jeder Wert, den eine Auswertung verwendet, bringt die Menge seines Stands zu der Version mit, die sie
   liest. Das gilt für jede Lesung eines `attr`-Knotens, am auslösenden Objekt direkt und über jeden `path`, für
   jede Kantenmenge, die ein `path` durchläuft, und für jeden Auslöser. Ein Regelresultat trägt die Vereinigung der
   Mengen, die seine Auswertung las, und gibt sie dorthin weiter, wo es verwendet wird. Berechnet die Auswertung ein
   berechnetes Attribut selbst (SPEC-340 Nr. 3 d)), bringt es die Mengen der Stände mit, die seine Berechnung liest.
   - a) Urheber einer Wirkung (Befehl, Activity samt ihren `ProcessCommands`, `EMIT_EVENT`) sind die der Instanz
     nach SPEC-386 Nr. 8 c), vereinigt mit den Mengen jedes Werts, von dem Wirkung oder Erreichen abhängen: ihre
     Feld- und Parameterausdrücke und die Regelresultate jedes `BRANCH` auf ihrem Weg und jedes `result`-Knotens.
   - b) Bei den Kandidaten nach SPEC-401 Nr. 4 liest O die Mengen zur Ereignisversion (seine Eigenänderungen tragen
     die Urheber der Instanz, die nach a) schon zählen), N die zur gesperrten Version. Die Mengen gehen in die
     Prüfung auf eigene Vorteile des Kandidaten ein (SPEC-401 Nr. 4 d)), nicht in die Bestimmung einer
     hinzugekommenen Identität (Nr. 4 c)).
   - c) Ausgenommen sind Lesungen eines Befehls-Handlers, die nur prüfen, ob die bestimmte Wirkung schon besteht
     oder zulässig ist (etwa eine schon getragene Rolle nach
     [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)); sie wählen weder Begünstigten noch
     Wert. Was der Code einer Activity über ihren Vertrag hinaus liest, sieht die Regel nicht (Grenze,
     Konsequenzen).
4. **Fail-closed.** Was sich nicht sicher bestimmen lässt, ist `unknown` (SPEC-402 Nr. 8): eine Version ohne
   Herkunft, eine fehlende Version, eine Kantenmenge ohne Träger, ein Regelresultat ohne Menge und ein Eintrag,
   dessen Person die Prüfung nicht bestimmen kann. Scheitert ein Schritt schon nach SPEC-401 Nr. 4 g) an fehlender
   Herkunft, bleibt es dabei.
   - a) `unknown` wandert wie jeder Eintrag: Eine Instanz mit `unknown` darf nach SPEC-402 Nr. 8 allein entziehen;
     ihr `DELETE_RELATION` vereinigt `unknown` nach Nr. 2 b) in die Kantenmenge der Quelle, auch an einem Objekt,
     das nach der Einrichtung angelegt wurde. Das ist gewollt: Wer den gelesenen Bestand gesetzt hat, ist
     unbekannt, und eine Entfernung kann ihn begünstigen. Ein Objekt ist also nicht deshalb frei von `unknown`,
     weil es neu ist.
   - b) `CAUSES_UNKNOWN` und `blf.causes.unknown` zählen beim **Entstehen** von `unknown` (SPEC-402 Nr. 8, Upgrade
     nach Nr. 5 d)), nicht bei seiner Weitergabe durch Lesen, Vereinigen oder einen Befehl.
5. **Träger und Einrichtung.**
   - a) Die Menge einer Position bildet der Persistenzadapter aus Historie und Versionsherkunft; ob er sie bei jeder
     Lesung bildet oder fortgeschrieben ablegt, wählt er, sie ist zu jeder Version lesbar. Jede Version, die nach
     der Einrichtung entsteht, trägt eine Herkunft; diese Zusage ist neu und steht nach der Annahme in SPEC-441
     Nr. 4 f). Durchgesetzt wird sie am Port, nicht beim Aufrufer: Eine Version ohne Herkunft lässt sich nicht
     festschreiben.
   - b) Die Menge einer Kantenmenge führt ein Träger je Mandant, Quelle und Relationsart in `blf-api` (SPEC-441).
     Jeder Schreibweg einer Relation oder eines Ruheeintrags vereinigt in ihn in derselben Transaktion:
     `RelationStore` nimmt beim Anlegen und Entfernen das `CauseSet` als Pflichtangabe und vereinigt selbst, sodass
     kein Aufrufer am Träger vorbeischreibt; ein Ruheeintrag vereinigt über den Träger. Die Schreibwege übergeben
     das `CauseSet`, das SPEC-402 Nr. 2 ihnen schon zuordnet. Der Vertragsfall prüft das je Schreibweg (Objekt- und
     Relationsports, Befehle eines Prozesses, Module über `ObjectWriter`, Löschen, Ruheeinträge).
   - c) Die Instanz führt die Menge je Regelresultat (SPEC-124).
   - d) Die Einrichtung ist ein Upgrade wie das der Versionsherkunft: Kantenmengen bestehender Objekte und
     Regelresultate laufender Instanzen erhalten `unknown`; Versionen ohne Herkunft bleiben, wie sie sind. Je
     Mandant entsteht ein Audit-Ereignis `CAUSES_UNKNOWN`, und `blf.causes.unknown` zählt einmal. Kein Urheber wird
     gesetzt.

**Lesart von [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g):** Eine gelesene Änderung
zählt als auslösend, gleich ob sie vor oder nach dem Auslöser geschah. Grund ist der Halbsatz „einen Vorteil, den
die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht“: Er setzt voraus, dass eine frühere, nicht geprüfte
eigene Änderung die Person nicht begünstigt; die Ausnahme davor lässt allein den Zeitpunkt der Abweisung offen. Der
Halbsatz steht im Zusammenhang berechneter Werte; dass er für gelesene Werte eines Prozesses ebenso gilt, ist die
Lesart. Nach der Annahme wird sie Spec-Satz mit der Markierung „Lesart der Spezifikation“. Hält der Operator keine
der Lesarten A, C oder diese, ist das CR-Bedarf nach
[MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md).

Die Einträge der Mengen tragen `onlyBy`, `checked` und `exemptAt` unverändert weiter (SPEC-402 Nr. 9 d)); die
Ausnahmen von g) gelten so auch für gelesene Stände, und ob ein `onlyBy` gilt, liest die Prüfung nach
[ADR-0124](0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) beim Bezug.

Der Spec-Satz entsteht erst nach der Annahme durch den Operator. Bis dahin bleibt der Ausgang der Bedrohung *offen*.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun, Ausgang *akzeptiert* | kein Bau | zulässig allein, wenn eine gelesene Änderung nie auslöst; dann gewinnt P2 die Rolle durch eine eigene, nicht geprüfte Änderung, und der Halbsatz „gewinnt sie auch dann nicht“ liefe für Prozesse leer; braucht eine eigene ADR mit Trigger |
| B' — Vorentwurf: Urheber bis zur letzten nachweislichen Änderung, nach Wert verglichen | weniger Abweisungen; ein Wert des Bestands wird mit seiner ersten Änderung wieder wirksam | jedes Ende braucht einen Vergleich, und jede Lesung, Schlüssellage und Befehlsart außerhalb des Vergleichs verliert Urheber; drei Prüfrunden fanden Lücken dieser Klasse |
| C — allein gelesene Änderungen nach dem Auslöser | weniger Abweisungen; mit „ausgelöst“ vereinbar, wenn eine frühere Änderung nicht auslöst | dieselben Träger wie K und eine Commit-Ordnung über Objekte und Relationen; P2 gewinnt, wenn er vor dem Auslöser geändert hat, entgegen dem Halbsatz unter der Lesart |
| D — offene Urheber (SPEC-386 Nr. 8 e)) auch für Prozesse | bestehender Mechanismus | Einträge entfallen mit den Aufträgen; der Schutz hinge davon ab, ob ein Auftrag offen ist |
| E — Relationspfade in Prozessdefinitionen verbieten | kein neuer Träger | engt [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ein; Change Request; die direkte Lesung am auslösenden Objekt bliebe offen |
| F — Urheber der letzten Version bzw. letzten Änderung | einfachster Träger | U ändert `a`, V danach etwas anderes, Urheber {V}; fail-open |
| G — Übernahme des Bestands durch zwei Personen | Bestand mit `unknown` wird wieder wirksam | der unbekannte frühere Urheber gewinnt danach den Vorteil, den g) ausschließt; neue Ausnahme, Change Request nach [MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md) |
| H — Urheber des Bestands beim Upgrade setzen (leer, Betreiber) | kein `unknown` | die Urheber lassen sich nicht wissen; fail-open |
| I — eine Menge je Objekt statt je Stand | ein Träger je Objekt, kein Vergleich je Position | wer am eigenen Objekt irgendein Attribut pflegt, etwa die Telefonnummer, wird für jede Wirkung abgewiesen, die irgendetwas an diesem Objekt liest |
| J — wie K, dazu entfernt eine Instanz mit `unknown` keine Relation, deren Art ein Ausdruck liest | `unknown` bleibt beim Bestand | ein Entzug unterbleibt, den SPEC-402 Nr. 8 heute zulässt; eine Sonderregel je Befehlsart |
| **K — wachsende Urhebermenge je gelesenem Stand** | kein Vergleich entscheidet über das Entfernen eines Urhebers, weil keiner entfernt wird; eine Regel für jede Lesung, jeden Auslöser, jede Befehlsart, jede Schlüssellage; neue Leseform ist ein Trigger, kein stiller Rest | mehr Abweisungen als B'; ein `unknown` an einem Stand bleibt für die Lebensdauer des Objekts; Träger je Kantenmenge und Regelresultat; Mengen wachsen |

## Konsequenzen

- Positiv: Beide Beispiele der Bedrohung enden mit `OWN_ADVANTAGE_REJECTED`, ebenso: U ändert `a`, V überschreibt
  `a` danach; V schreibt denselben Wert, auch pseudonymisiert; die Instanz mit `RelationChanged.v2` liest die Quelle
  und die Kantenmengen ihrer Pfade.
- Geschlossene Fälle der Abschlussprüfung dieser ADR vom 2026-12-18 (Kennungen aus ihrem Bericht unter
  `docs/reviews/`; der Verweis verfällt mit dem Bericht, die Entscheidung nicht):
  - Direkte Lesung am auslösenden Objekt (Q-1): Nr. 3 gilt für jeden `attr`-Knoten, Nr. 3 b) für beide Kandidaten.
  - `unknown` über `DELETE_RELATION` in neue Objekte (Q-2): steht als Regel in Nr. 4 a); die Aussage „neue Objekte
    sind nie `unknown`“ macht die Entscheidung nicht mehr.
  - Vergleich unter vernichtetem Schlüssel (Q-3): Nr. 2 a) vergleicht Bytes ohne Schlüssel, und ein Vergleich kann
    Urheber nur hinzufügen.
  - Widerspruch zum gleichen Wert (Q-4): Ohne Ende gibt es nichts zu verdrängen; ob V Urheber wird, hängt allein an
    der gespeicherten Form, U bleibt in jedem Fall. Ändert sich die Form nicht, hat V nichts bewirkt, das ihn
    begünstigen könnte.
  - Bestätigen eines Ruheeintrags (Q-5): Nr. 2 b) zählt Anlegen, Erneuern und Entfernen eines Ruheeintrags.
  - Pseudonymisierter Bestand ohne Vergleich (Q-6): Es gibt keinen Vergleich mehr, von dem ein Ende abhinge; die
    Folge für den Bestand steht unten und ist dieselbe für jeden Typ.
  - Alarm (Q-7): Nr. 4 b) zählt beim Entstehen, nicht je Lesung.
  - Beleg für Herkunft an jeder Version (Q-10): Nr. 5 a) sagt sie als neue Zusage zu, statt eine bestehende Stelle
    zu zitieren.
  - Q-8 und Q-9 betreffen eine andere Frage desselben Plans, nicht diese Entscheidung.
- Negativ, mehr Abweisungen: Wer einen gelesenen Stand je selbst geändert hat, wird als Begünstigter einer Wirkung,
  die ihn liest, abgewiesen, auch nachdem andere den Wert überschrieben haben; `checked` hilft dabei nicht (SPEC-402
  Nr. 9 i)). Beispiel: Wer seinen `standort` selbst gesetzt hat, erhält die Standortrolle eines Prozesses nicht
  mehr. Der Weg bleibt eine Zugriffsanfrage, die andere genehmigen
  ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). Das ist fail-closed; einen Vorteil
  gewinnt niemand. Die Folge hängt an der Lesart.
- Negativ, `unknown` ohne Ende: Ein Stand mit `unknown` bleibt es, solange das Objekt besteht. Eine Instanz, die ihn
  liest, entzieht allein; jeder andere Befehl und jede Activity enden mit `CAUSES_MISSING` in `FAILED` (SPEC-402
  Nr. 8). `unknown` entsteht (i) im Bestand einer Installation, die vor Versionsherkunft oder Träger lief: jede
  Position mit Versionen ohne Herkunft und jede Kantenmenge eines bestehenden Objekts; (ii) aus den Fehlerfällen
  nach SPEC-402 Nr. 8, etwa einem Austritt ohne `dueCauses`, an jedem Stand, den der Übergang ändert; (iii) nach
  Nr. 4 a) an Kantenmengen, aus denen eine Instanz mit `unknown` eine Relation entfernt. Abhilfe ist ein neues
  Objekt an seiner Stelle oder, per Change Request, Option G. Der Operator nimmt diese Folge mit der Annahme an; die
  Nutzerdoku des bauenden Slice nennt sie.
- Grenze: Was der Code einer Activity über ihre Parameter hinaus liest, erfasst die Regel nicht; die Activity ist
  Code der Komposition, nicht freigegebene deklarative Logik, und hat nach SPEC-462 Nr. 5 keinen Leseport. Bekommt
  sie einen, greift der Trigger.
- Kosten, Annahme, nicht gemessen: Je Änderung einer Relation oder eines Ruheeintrags ein Schreibvorgang im Träger
  im selben Commit (eine Richtung, weil Pfade vorwärts lesen). Je gelesener Position ein Lesen über die Versionen,
  in denen sich ihre Form änderte, oder ein fortgeschriebener Wert je Version. Je Regelresultat ein `CauseSet` an
  der Instanz. Eine Menge wächst mit den verschiedenen Einträgen; gleiche fasst SPEC-402 Nr. 1 zusammen, Einträge
  mit verschiedenem `onlyBy`-Bezug nicht, sodass eine Kantenmenge, in die viele eigene Anfragen schreiben, linear in
  deren Zahl wächst.
- Migration: Vor dem ersten Release gibt es nach Annahme keine produktive Installation; Entwicklungsinstallationen
  werden neu aufgesetzt. Eine Installation, die das nicht kann, trägt die Folge (i).
- Folgepflicht nach Annahme: Spec-Sätze an den Stellen aus `Schärft:` — Stände, Menge, Lesen und Weitergabe
  (SPEC-386 Nr. 8 c), SPEC-462 Nr. 2 und 3, SPEC-401 Nr. 4 b) und d)), `unknown` und Alarm (SPEC-402 Nr. 8,
  SPEC-406), Felder (SPEC-402 Nr. 7, SPEC-124), Träger, Herkunft an jeder Version und Schreibwege (SPEC-441 Nr. 4,
  SPEC-440 Nr. 3 und 6, SPEC-401 Nr. 3, SPEC-125, SPEC-340 Nr. 1 und 5 c)), Fall und Register (SPEC-057 `SEC-53`,
  SPEC-113 `THR-046`), das Upgrade und die Kante des Trägers in der Sicht; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fälle im Durchstich | beide Beispiele der Bedrohung; „U ändert `a`, V überschreibt `a`“; „V schreibt denselben Wert“, auch pseudonymisiert und nach einem Schlüsselwechsel; `RelationChanged.v2`; Bestätigen eines Ruheeintrags vor dem Lesen; jeder mit erzwungener Reihenfolge und `OWN_ADVANTAGE_REJECTED`, rot unter den Mutationen „Menge an der letzten Änderung beenden“, „direkte Lesung auslassen“, „Ruheeintrag nicht vereinigen“ | `make e2e-embedded` |
| Port-Contract-Fall | Kantenmenge beginnt mit den `causes` der Anlage; jeder Schreibweg (Relation anlegen, entfernen, Objekt löschen, Ruheeintrag anlegen, erneuern, bestätigen) vereinigt im selben Commit, nichts ersetzt; `unknown` bleibt; zwei Mandanten mit derselben Objekt- und Relationsartkennung bleiben getrennt; eine Version ohne Herkunft lässt sich nicht festschreiben, an keinem Schreibweg | `make contract-test` |
| Fälle im Unit-Test | Menge einer Position zu einer Version: zwei Kodierungen desselben Werts fügen Urheber hinzu und lassen U; Version ohne Herkunft ergibt `unknown`; verschiedene Werte haben verschiedene Formen; O liest zur Ereignisversion, N zur gesperrten; ein Regelresultat bringt seine Menge in einen späteren Befehl; eine Instanz mit `unknown` vereinigt es mit `DELETE_RELATION` in die Kantenmenge eines neuen Objekts | `make test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert den Satz zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Oder die Ausdruckssprache erhält eine
Leseform außerhalb von Nr. 1 (etwa rückwärts gelesene Pfade oder eine Suche nach Wert), oder eine Activity erhält einen
Leseport. Oder ein Lauf von `make skalierungsmessung` bzw. ein Betriebsbefund zeigt, dass Mengen oder ihre Bildung die
Schwelle von [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) reißen; Stand und
Zahl stehen in der Closure-Notiz des Slice, der es feststellt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed, Ausgang der Bedrohung zur Annahme durch den Betreiber | slice-558 |
| 2026-12-18 | Proposed, nach Spec-Review: Nr. 4 als Lesart benannt, Folge für Bestand ohne Herkunft in den Konsequenzen | slice-558 |
| 2026-12-18 | Proposed, nach der Nachschau: Urheber der Version des gelesenen Werts, Kantenmenge vereinigt statt ersetzt, Übernahme des Bestands statt Neuschreiben, Lesart auf den Halbsatz zum Vorteil gestützt, Option C neu bewertet, Option F | slice-558 |
| 2026-12-18 | Proposed, nach der Prüfung der Korrekturen: Versionen nach Wert verglichen, auch pseudonymisiert, Kantenmenge ab dem Objekt mit Anfangsstand, Übernahme des Bestands gestrichen (Option G, Operator-Wahl), Option H | slice-558 |
| 2026-12-19 | Proposed, neu entworfen nach der Abschlussprüfung (Operator-Wahl: einfacheres fail-closed-Modell): wachsende Menge je Stand ohne Ende, jede Lesung, Ruheeinträge, Weitergabe von `unknown` ausdrücklich, Alarm beim Entstehen; bisheriger Entwurf als Option B' | slice-558 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
