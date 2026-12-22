# ADR-0125: Wachsende Urhebermengen der Stände, die ein Prozessschritt liest

**Status:** Accepted, teils abgelöst durch [ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
(Nr. 1, Nr. 5 c) und Nr. 6 c) bis e)) und durch [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)
(Nr. 2 für `unknown`, Nr. 4 Obermenge, Konsequenz „`unknown` ohne Ende“ und Verwerfung von Option G) und durch
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
(Nr. 6 in der Fassung von ADR-0130: Quellen von `unknown`) und durch
[ADR-0161](0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
(Nr. 5 c): Grund für die Genehmigungspflicht einer Rolle)

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-40`](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
(geschärft, nicht abgelöst; siehe Kontext), [ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md).

**Schärft:**
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 8 b),
c) und d) und Nr. 9 a),
[`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 2, Nr. 3 und Nr. 4 a), b) und d),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 und 8,
[`SPEC-406`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 und Nr. 9
(`PERS-CT-29`),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1 (Zeile `StandCauseStore`),
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 6 (Liste der Ports),
[`SPEC-280`](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) Nr. 3 (Zeile
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2, 3 und 6,
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-340`](../../../spec/specification.md#spec-340--ruhende-beziehungen) Nr. 1 und 5 c),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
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
beim Schritt Werte am auslösenden Objekt und an Objekten, die ein Ausdruck über Relationen erreicht, und ihr
Befehl prüft vor der Wirkung Zustände wie die Zuweisungen der Identität. Hat eine Person einen so gelesenen Stand zu
ihren Gunsten geändert, ohne dass die Änderung auf eigene Vorteile geprüft wurde, weil das Modell ihn nicht liest,
prüft die Instanz ihre Wirkung heute allein gegen die Urheber ihres Ereignisses und der Ereignisversion (SPEC-386
Nr. 8 c), SPEC-401 Nr. 4). Beispiele: P2 hängt sich über `x_abteilung` an eine andere Abteilung, und die Instanz von
P1 weist P2 mit den Urhebern {P1} eine Rolle zu. U setzt `wunschrolle` an der eigenen Identität, V ändert danach
`abteilung`, und die Instanz aus Vs Ereignis liest `wunschrolle` direkt und weist U die Rolle mit den Urhebern {V} zu.

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): „Auch die Personen, deren Handlungen die
Verarbeitung ausgelöst haben, auch über mehrere Verarbeitungsschritte, gelten für das von ihr Bewirkte als
Handelnde“, und: „Nicht zugesagt ist ferner, dass vom Zeitpunkt der Verarbeitung unabhängig ist, ob zu Lasten der
betroffenen Person abgewiesen wird oder ein Wert unbestimmt bleibt, wenn ein Prozess auf einen berechneten Wert
reagiert, in den selbst gesetzte Angaben gemeinsam eingehen, oder eine frühere eigene Änderung nicht auf eigene
Vorteile geprüft wurde; einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht.“ Offen bleibt
danach allein, *wann* abgewiesen wird; dass die Person den Vorteil gewinnt, ist für beide Fälle ausgeschlossen.

Vier Prüfrunden fanden Lücken derselben Klasse: Urheber eines gelesenen Stands gingen verloren, zuerst weil eine
Regel bestimmte, ab wann frühere Urheber nicht mehr zählen, zuletzt weil ein Weg einen Wert in eine Position brachte
(eigene Prozessschreibung, Zurückschreiben einer Berechnung), ohne die Urheber der Werte mitzubringen, aus denen er
entstand. Diese Entscheidung schließt die Klasse mit drei allgemeinen Regeln: Mengen wachsen nur (Nr. 2), jeder
Schreibweg bringt die Mengen seiner Quellen mit (Nr. 3), und jede Lesung nimmt die Menge aus dem neuesten Stand
ihres Trägers (Nr. 4).

Bestand (gelesen am 2026-12-19):

- Jede Objektversion kann eine Herkunft mit `causes` tragen (`ObjectVersionProvenanceStore`, SPEC-441 Nr. 4 f));
  eine Version ohne Herkunft liefert der Port ohne `provenance`. Dass jede Version eine Herkunft erhält, sagt die
  Stelle nicht: (1) und (4) lassen Versionen ohne Herkunft zu. `reads` des Belegs nennt allein direkte Lesungen am
  auslösenden Objekt (Nr. 4 f) (3)). Die Historie entfällt mit dem Objekt bzw. Mandanten (Nr. 4 a) und d)).
- Eine Relation trägt keine Urheber und keine Version des Objekts (`RelationInstance`, SPEC-441 Nr. 4); ein
  Entfernen hinterlässt keine Zeile. Ein Prozessschritt sperrt allein das auslösende Objekt. Ein Ruheeintrag
  (SPEC-340 Nr. 1, Nr. 5 c)) ändert, was eine Auswertung aus einer Relation ableitet (Nr. 3 d)); ihn schreiben die
  IAM-Module über `MutationParticipant`, `DormancyRecorder` und `DormancyPort.confirm`.
- Ausdrücke lesen allein über `attr` mit `source` `resource`, wahlweise mit einem `path` aus Relationen,
  **vorwärts** gelesen (SPEC-460 Nr. 3). Regelresultate fließen über `BRANCH` und `result` in spätere Schritte
  (SPEC-462 Nr. 3). Eine Activity erhält allein Parameter aus Ausdrücken und `ProcessCommands` (SPEC-462 Nr. 5).
- Ein Befehl prüft vor der Wirkung Bedingungen (SPEC-401 Nr. 1 und 2): ob die Relation besteht und `max`, ob Objekt
  bzw. Ziel bestehen, ob eine Zuweisung der Rolle besteht, die Funktionstrennung je Person über die
  Zuweisungsschranke (SPEC-309 Nr. 3 a) und g), SPEC-311 Nr. 3), ob eine Anfrage offen ist, Eindeutigkeit. Jede
  Änderung einer Zuweisung läuft über die Zuweisungsschranke.
- Das Zurückschreiben eines berechneten Attributs trägt die Ursachen seines Auftrags (SPEC-386 Nr. 8 b)), nicht die
  Urheber seiner Eingaben; deren offene Einträge entfallen mit dem Auftrag (Nr. 8 e)). Schreiben gleicher Werte
  erzeugt keine Version (SPEC-440 Nr. 2 d)).
- [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bildet bei `APPLY_COMMAND` nach
  `ObjectChanged.v2` die Kandidaten O (Ereignisversion samt belegter Eigenänderungen) und N (gesperrte Version) und
  legt fest, welche Änderungen **nach** der Ereignisversion in N eingehen. Diese Entscheidung fügt den Urhebern jedes
  Kandidaten Summanden hinzu und lässt Kandidatenbildung, Wahl, hinzugekommene Identität, Fallback, Wegwechsel und
  Folgeinstanz unverändert; sie schärft [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), ohne eine
  ihrer Festlegungen aufzuheben.
- Bei `RelationChanged.v2` ist das auslösende Objekt die Quelle der Relation (SPEC-465 Nr. 4, SPEC-462 Nr. 2 b)),
  gelesen wird der Stand beim Schritt (SPEC-462 Nr. 2 c)).

## Entscheidung

Wir wählen **K — wachsende Urhebermenge je gelesenem Stand**. Sechs Regeln; jede Ausnahme steht an der Regel, die
sie einschränkt.

1. **Stände.** Ein Stand ist
   - a) eine Position eines Objekts: ein Attribut oder `$id` (das Bestehen des Objekts);
   - b) eine Kantenmenge: die Relationen einer Art mit einem Objekt als Quelle, samt ihrer Ruheeinträge;
   - c) eine Zuweisungslage: die Zuweisungen einer Rolle an einer Identität.

   Ein Ausdruck liest a) und b) (SPEC-460 Nr. 3), ein Befehl liest a) bis c) (Nr. 5 c)). Kommt eine Leseform hinzu,
   ist das ein Re-Evaluierungs-Trigger.
2. **Wachsen.** Jeder Stand hat eine Urhebermenge, ein `CauseSet` nach SPEC-402 Nr. 1. Sie beginnt mit den `causes`
   der Anlage des Objekts, bei einer Zuweisungslage mit denen der Anlage der Identität, und wird bei jeder
   Transaktion, die den Stand schreibt, nach Nr. 3 vereinigt, nie ersetzt. Kein Weg entfernt einen Eintrag oder
   `unknown`; sie endet allein mit ihrem Objekt, ihrer Identität bzw. ihrem Mandanten. Einen Stand schreibt eine
   Transaktion, die ihn zu schreiben verlangt, **auch wenn er gleich bleibt** (gleiche gespeicherte Form, keine neue
   Version nach SPEC-440 Nr. 2 d), `NO_EFFECT`):
   - a) eine Position, wenn die Transaktion sie nennt: ein Attribut in den geschriebenen Eigenschaften (Command,
     Lauf einer Quelle, Übergang, Prozessbefehl), ein berechnetes Attribut beim Zurückschreiben, `$id` beim Anlegen
     und Löschen;
   - b) eine Kantenmenge, wenn die Transaktion in ihr eine Relation anzulegen oder zu entfernen verlangt, auch beim
     Löschen eines Objekts, oder zu einer ihrer Relationen einen Ruheeintrag anlegt, erneuert oder entfernt, auch
     durch Bestätigen;
   - c) eine Zuweisungslage, wenn die Transaktion eine solche Zuweisung anzulegen, beginnen zu lassen, zu
     verlängern, zu verkürzen oder zu beenden verlangt.

   Ein Vergleich von Werten oder Formen entfällt damit.
3. **Fortpflanzung.** Was eine Transaktion in einen geschriebenen Stand vereinigt, ist die Vereinigung ihrer
   `causes` mit den Mengen aller Stände, aus denen der geschriebene Wert bzw. die geschriebene Relation oder
   Zuweisung entsteht, je aus ihrem Träger nach Nr. 4. Das gilt für jeden Weg in einen Stand:
   - a) Command eines Principals, Lauf einer Quelle, Übergang, Löschen: Der Wert kommt von außen; es gehen die
     `causes` ein.
   - b) Zurückschreiben eines berechneten Attributs: die `causes` des Auftrags und die Mengen jedes Stands, den der
     Ausdruck nennt, auch in einem Zweig, der nicht gewählt wurde, samt den Kantenmengen seiner Pfade. Diese Mengen
     gehen in die Menge des Attributs ein, nicht in die Prüfung der Berechnung (SPEC-386 Nr. 8 b) bleibt) und nicht
     in die Ursachen ihres Ereignisses.
   - c) Prozessschreibung, auch einer Activity über `ProcessCommands`: die Urheber der Wirkung nach Nr. 5 a). Sie
     sind zugleich die `causes` der Herkunft der Version (SPEC-441 Nr. 4 f) (3)).
4. **Lesen des neuesten Stands.** Weil ein Träger nur wächst, ist sein neuester Stand eine Obermenge jeder früheren
   Menge desselben Stands. Jede Lesung, auch jede Prüfung auf eigene Vorteile, nimmt deshalb die Menge eines Stands
   aus seinem Träger im neuesten Stand, gleich welche Version ihres Werts sie verwendet; für die Kandidaten O und N
   nach SPEC-401 Nr. 4 gilt dieselbe Menge. Ein Träger ordnet seine Einträge keiner Version zu. Er wird in derselben
   Transaktion geschrieben wie der Stand, den er deckt, und beim Lesen in der Transaktion des Schritts nach dessen
   Wert gelesen, am auslösenden Objekt unter dessen Sperre. So enthält er jeden Urheber des verwendeten Werts;
   Einträge späterer Schreibungen sind fail-closed. Kann ein Adapter diese Reihenfolge nicht halten, ist die Menge
   `unknown`.
5. **Lesen eines Schritts.** Jeder Wert, den eine Auswertung verwendet, bringt die Menge seines Stands nach Nr. 4
   mit: jede Lesung eines `attr`-Knotens, direkt am auslösenden Objekt und über jeden `path`, jede Kantenmenge, die
   ein `path` durchläuft, für jeden Auslöser. Ein Regelresultat trägt die Vereinigung der Mengen, die seine
   Auswertung las, und gibt sie weiter, wo es verwendet wird. Berechnet die Auswertung ein berechnetes Attribut
   selbst (SPEC-340 Nr. 3 d)), bringt es die Mengen der Stände mit, die seine Berechnung liest.
   - a) Urheber einer Wirkung (Befehl, Activity samt `ProcessCommands`, `EMIT_EVENT`) sind die der Instanz nach
     SPEC-386 Nr. 8 c), vereinigt mit den Mengen jedes Werts, von dem Wirkung oder Erreichen abhängen: Feld- und
     Parameterausdrücke, die Regelresultate jedes `BRANCH` auf ihrem Weg und jedes `result`-Knotens und die Stände,
     die der Befehl nach c) prüft. Das gilt auch für die Ursachen eines Ereignisses aus `EMIT_EVENT` (SPEC-386 Nr. 8
     d)).
   - b) Bei den Kandidaten nach SPEC-401 Nr. 4 gehen die Mengen in die Prüfung auf eigene Vorteile des Kandidaten ein
     (Nr. 4 d)), nicht in die Bestimmung einer hinzugekommenen Identität (Nr. 4 c)).
   - c) Ein Befehl liest, was er vor der Wirkung prüft, als Stand: die Kantenmenge (Bestehen, `max`), `$id` von
     Objekt und Ziel (Bestehen), die Zuweisungslagen der Identität für die genannte Rolle und für jede Rolle, die die
     Funktionstrennung für sie liest, an jeder Identität der Person (SPEC-309 Nr. 3 e) und g), SPEC-311 Nr. 3).
     Ausgenommen sind Prüfungen, die keinen Stand nach Nr. 1 lesen, je mit ihrem Grund: die Eindeutigkeit eines
     Werts über die Objekte eines Typs und das Bestehen einer offenen Anfrage (Grenze in den Konsequenzen); die
     Kataloge (Regelpaket, Rollen, Regeln der Funktionstrennung) samt der Genehmigungspflicht einer Rolle (SPEC-309
     Nr. 3 d)), deren Änderung zwei Personen freigeben; die gültigen Ausnahmen der Funktionstrennung (SPEC-311 Nr. 3
     und 4), die allein eine von Anfrage, Zuweisung und Benennung getrennte Person genehmigt (SPEC-311 Nr. 5), die g)
     schon als Handelnde ausschließt; Zustand und wirksame Verantwortliche der Identität (SPEC-309 Nr. 3 b)), die eine
     Wirkung nur verhindern und weder Rolle noch Identität bestimmen. Was der Code einer Activity über ihren Vertrag
     hinaus liest, sieht die Regel nicht. Grund und Grenze stehen in den Konsequenzen.
6. **Fail-closed und Träger.** Was sich nicht sicher bestimmen lässt, ist `unknown` (SPEC-402 Nr. 8): ein Stand
   ohne Eintrag im Träger, ein Stand eines Objekts oder einer Identität, die bei der
   Einrichtung bestanden, ein Regelresultat ohne Menge und ein Eintrag, dessen Person die Prüfung nicht bestimmen
   kann. Scheitert ein Schritt schon nach SPEC-401 Nr. 4 g) an fehlender Herkunft, bleibt es dabei.
   - a) `unknown` wandert wie jeder Eintrag: Eine Instanz mit `unknown` darf nach SPEC-402 Nr. 8 allein entziehen;
     ihr `DELETE_RELATION` bzw. `END_ASSIGNMENT` vereinigt `unknown` nach Nr. 3 c) in den geschriebenen Stand, auch
     eines Objekts, das nach der Einrichtung angelegt wurde. Das ist gewollt: Wer den gelesenen Bestand gesetzt hat,
     ist unbekannt, und eine Entfernung kann ihn begünstigen.
   - b) Eine Kantenmenge einer Relationsart und eine Position eines Attributs, die eine spätere Schemaversion einem
     Typ hinzufügt, beginnen an einem bestehenden Objekt mit den `causes` der Transaktion, die diese Schemaversion
     aktiviert, nicht mit `unknown`: Vor der Aktivierung konnte kein Wert und keine Relation bestehen, also ist
     kein Urheber verloren. Das gilt auch an Objekten, die bei der Einrichtung bestanden.
   - c) `CAUSES_UNKNOWN` und `blf.causes.unknown` zählen beim **Entstehen** von `unknown` (SPEC-402 Nr. 8, Upgrade
     nach e)), nicht bei seiner Weitergabe durch Lesen, Vereinigen oder einen Befehl.
   - d) Durchgesetzt wird am Port, nicht beim Aufrufer. Das Schreiben eines Objekts nimmt je genannter Position das
     `CauseSet` nach Nr. 3 als Pflichtangabe und vereinigt den Träger der Position selbst, auch ohne neue Version.
     `RelationStore` nimmt beim Anlegen und Entfernen das `CauseSet` als Pflichtangabe und vereinigt den Träger der
     Kantenmenge selbst, auch bei `NO_EFFECT`. Ruheeinträge schreibt allein ein Port, der das `CauseSet` als
     Pflichtangabe nimmt und den Träger in derselben Transaktion selbst vereinigt; `MutationParticipant`,
     `DormancyRecorder` und `DormancyPort.confirm` schreiben über ihn. Zuweisungen ändert allein die
     Zuweisungsschranke (SPEC-309), die den Träger der Zuweisungslage in derselben Transaktion vereinigt. Die Träger
     liegen in `blf-api` (SPEC-441) je Mandant; die Instanz führt die Menge je Regelresultat (SPEC-124).
   - e) Die Einrichtung ist ein Upgrade wie das der Versionsherkunft: Jeder Stand bestehender Objekte und Identitäten
     und jedes Regelresultat laufender Instanzen erhält `unknown`. Je Mandant entsteht ein Audit-Ereignis
     `CAUSES_UNKNOWN`, und `blf.causes.unknown` zählt einmal. Kein Urheber wird gesetzt.

**Lesart „jede gelesene Änderung löst aus“** zu
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): Eine gelesene Änderung zählt als
auslösend, gleich ob sie vor oder nach dem Auslöser geschah. Der Satz in g) nennt zwei Fälle, in denen allein der
Zeitpunkt der Abweisung offen ist: einen berechneten Wert mit gemeinsam eingehenden selbst gesetzten Angaben und eine
frühere eigene, nicht geprüfte Änderung. Der zweite ist nicht auf berechnete Werte beschränkt, und für beide gilt
„einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht“. Das setzt voraus, dass eine solche
Änderung als auslösend zählt, sobald sie die Wirkung bestimmt. Lesart ist allein, dass „bestimmt“ jedes Lesen durch
den Schritt meint. Nach der Annahme wird sie Spec-Satz mit der Markierung „Lesart der Spezifikation“. Die beiden
anderen Lesarten, „nur der Auslöser und seine Kette“ (Option A) und „gelesene Änderungen nach dem Auslöser“ (Option
C), verlangten eine andere Entscheidung ohne CR; hält der Operator keine der drei, ist das CR-Bedarf nach
[MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md).

Die Einträge der Mengen tragen `onlyBy`, `checked` und `exemptAt` unverändert weiter (SPEC-402 Nr. 9 d)); die
Ausnahmen von g) gelten so auch für gelesene Stände, und ob ein `onlyBy` gilt, liest die Prüfung nach
[ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md) beim Bezug.

Der Spec-Satz entsteht erst nach der Annahme durch den Operator. Bis dahin bleibt der Ausgang der Bedrohung *offen*.


## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun, Ausgang *akzeptiert* (Lesart „nur der Auslöser und seine Kette“) | kein Bau | dann gewinnt P2 die Rolle durch eine eigene, nicht geprüfte Änderung, und der Halbsatz „gewinnt sie auch dann nicht“ liefe für Prozesse leer; braucht eine eigene ADR mit Trigger |
| V — Vorentwurf: Urheber bis zur letzten nachweislichen Änderung, nach Wert verglichen | weniger Abweisungen; ein Wert des Bestands wird mit seiner ersten Änderung wieder wirksam | jedes Ende braucht einen Vergleich, und jede Lesung, Schlüssellage und Befehlsart außerhalb des Vergleichs verliert Urheber; drei Prüfrunden fanden Lücken dieser Klasse |
| C — allein gelesene Änderungen nach dem Auslöser (Lesart „nach dem Auslöser“) | weniger Abweisungen | dieselben Träger wie K und eine Commit-Ordnung über Objekte und Relationen; P2 gewinnt, wenn er vor dem Auslöser geändert hat, entgegen dem Halbsatz |
| D — offene Urheber (SPEC-386 Nr. 8 e)) auch für Prozesse | bestehender Mechanismus | Einträge entfallen mit den Aufträgen; der Schutz hinge davon ab, ob ein Auftrag offen ist |
| E — Relationspfade in Prozessdefinitionen verbieten | kein neuer Träger | engt [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ein; Change Request; die direkte Lesung bliebe offen |
| F — Urheber der letzten Version bzw. letzten Änderung | einfachster Träger | U ändert `a`, V danach etwas anderes, Urheber {V}; fail-open |
| G — Übernahme des Bestands durch zwei Personen | Bestand mit `unknown` wird wieder wirksam | der unbekannte frühere Urheber gewinnt danach den Vorteil, den g) ausschließt; neue Ausnahme, Change Request nach [MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md) |
| H — Urheber des Bestands beim Upgrade setzen (leer, Betreiber) | kein `unknown` | die Urheber lassen sich nicht wissen; fail-open |
| I — eine Menge je Objekt statt je Stand | ein Träger je Objekt | wer am eigenen Objekt irgendein Attribut pflegt, wird für jede Wirkung abgewiesen, die irgendetwas daran liest |
| J — wie K, dazu entfernt eine Instanz mit `unknown` keine Relation, deren Art ein Ausdruck liest | `unknown` bleibt beim Bestand | ein Entzug unterbleibt, den SPEC-402 Nr. 8 heute zulässt; Sonderregel je Befehlsart |
| L — Zuweisungslage je Identität statt je Identität und Rolle | ein Träger je Identität | ein abgelaufener, selbst beantragter Zugriff auf irgendeine Rolle sperrte jede Rolle aus Prozessen |
| M — Menge der Position aus den Versionen ableiten, vereinigt nur bei geänderter Form | kein eigener Träger je Position; Herkunft der Versionen genügt | `c = x oder y`, `y` wahr von W; U setzt `x` wahr, `c` bleibt; W setzt `y` falsch, `c` bleibt wahr und hängt allein an U, trägt aber keinen Eintrag von U; fail-open |
| **K — wachsende Urhebermenge je gelesenem Stand** | keine Regel entfernt einen Urheber; eine Fortpflanzungsregel für jeden Weg in einen Stand, auch ohne Änderung; jede Lesung aus dem neuesten Stand des Trägers; kein Wertvergleich; neue Leseform ist ein Trigger | mehr Abweisungen als V; `unknown` an einem Stand bleibt für die Lebensdauer des Objekts; Träger je Position, Kantenmenge, Zuweisungslage und Regelresultat; Mengen wachsen |

## Konsequenzen

- Positiv: Beide Beispiele der Bedrohung enden mit `OWN_ADVANTAGE_REJECTED`, ebenso: U ändert `a`, V überschreibt
  `a`; V schreibt denselben Wert, auch pseudonymisiert; `RelationChanged.v2`.
- Abläufe nach der Prüfung des Neuentwurfs und ihrer Nachprüfung vom 2026-12-19 (Kennungen aus den Berichten
  unter `docs/reviews/`; der Verweis verfällt mit den Berichten, die Entscheidung nicht), gegen den Wortlaut
  gerechnet:
  - A-2 (W-1): U setzt `zielrolle` an B; V ändert `abteilung_kurz` an I (Ereignisversion e). Schritt 1 schreibt
    `wunschrolle := attr(path [x_abteilung], zielrolle)`; nach Nr. 3 c) und 5 a) vereinigt die Transaktion
    {V} ∪ Menge(Kantenmenge I/`x_abteilung`) ∪ Menge(B.`zielrolle`) ∋ U in den Träger von I.`wunschrolle`.
    Schritt 2 `ASSIGN_ROLE` mit `roleId := wunschrolle`: O und N lesen nach Nr. 4 den neuesten Stand dieses Trägers
    ∋ U. Beide Kandidaten werden mit `OWN_ADVANTAGE_REJECTED` abgewiesen, gleich ob Schritt 1 eine Version erzeugt.
  - A-2' (X-1): wie A-2, aber W hatte `wunschrolle = R` gesetzt, U setzt `zielrolle = R`, und X ändert vor Schritt 1
    `telefon` an I (Version e+1). Schritt 1 schreibt R, keine Version, und vereinigt trotzdem U in den Träger. O
    verwendet `wunschrolle` zur Ereignisversion e, liest aber nach Nr. 4 den neuesten Stand des Trägers ∋ U, ebenso
    N. `ASSIGN_ROLE` R wird abgewiesen.
  - A-3 (W-2): `c = if(flag, x, y)` an I, `flag` falsch. U setzt `x`; der Lauf ergibt denselben Wert, keine
    Version, vereinigt aber nach Nr. 2 und 3 b) Menge(`flag`) ∪ Menge(`x`) ∋ U ∪ Menge(`y`) in `c`. V setzt `flag`;
    der Lauf schreibt `c = x` mit {V} und denselben Mengen. Die Instanz liest `c` ∋ U; `ASSIGN_ROLE` an I wird
    abgewiesen. Ebenso das Beispiel unter Option M und der Fall, dass W `x` später auf den alten Wert zurücksetzt:
    Menge(`x`) behält U.
  - W-5: U beendet selbst ihre Rolle A, die mit B in Funktionstrennung steht; die Zuweisungsschranke vereinigt {U}
    in die Zuweisungslage (I, A) (Nr. 2 c)). Die Instanz aus Vs Ereignis weist U die Rolle B zu; der Befehl liest
    nach Nr. 5 c) die Lagen (I, B) und, über die Funktionstrennung, (I, A) ∋ U. Urheber {V, U, …}:
    `OWN_ADVANTAGE_REJECTED`. Ohne das Beenden scheiterte derselbe Befehl mit `SOD_CONFLICT`; U gewinnt B also durch
    keinen der beiden Wege.
- Weitere Befunde derselben Prüfung: Lesestand des Trägers (W-3) nach Nr. 4; Ruheeinträge über einen Port mit
  Pflichtangabe (W-4) nach Nr. 6 d), Vertragsfall auch für das Entfernen; neue Relationsart einer späteren
  Schemaversion (W-6) nach Nr. 6 b), in Entscheidung und Fitness Function gleich; `EMIT_EVENT` und SPEC-386 Nr. 8 d)
  im `Schärft:`-Feld (W-7); Lesart auf beide Fälle von g) gestützt (W-8); Lesarten heißen nach ihrem Inhalt, der
  Vorentwurf V (W-10). W-9 betrifft eine andere Frage desselben Plans.
- Negativ, mehr Abweisungen: Wer einen gelesenen Stand je selbst geschrieben hat, auch ohne ihn zu ändern, wird als
  Begünstigter einer Wirkung, die ihn liest, abgewiesen, auch nachdem andere den Wert überschrieben haben; `checked`
  hilft dabei nicht (SPEC-402 Nr. 9 i)). Dazu gehören eigene Zuweisungen: Wer eine eigene Rolle selbst beendet oder
  verkürzt hat oder deren selbst beantragte Zuweisung abgelaufen ist (beim Beenden entfällt `OWN_ASSIGNMENT`,
  SPEC-402 Nr. 9 d)), erhält diese Rolle und jede mit ihr in Funktionstrennung stehende nicht mehr aus einem Prozess.
  Der Weg bleibt eine Zugriffsanfrage, die andere genehmigen
  ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). O und N lesen auch Einträge späterer
  Schreibungen desselben Stands, deren Wert O nicht verwendet, etwa einer fremden Änderung des Werts nach dem
  Ereignis (Nr. 4); auch sie können abweisen. Das ist fail-closed; einen Vorteil gewinnt niemand. Die Folge hängt
  an der Lesart.
- Negativ, `unknown` ohne Ende: Ein Stand mit `unknown` bleibt es, solange Objekt bzw. Identität bestehen. Eine
  Instanz, die ihn liest, entzieht allein; jeder andere Befehl und jede Activity enden mit `CAUSES_MISSING` in
  `FAILED` (SPEC-402 Nr. 8). Quellen: (i) Bestand einer Installation, die vor den Trägern lief; (ii) die Fehlerfälle
  nach SPEC-402 Nr. 8, etwa ein Austritt ohne `dueCauses`, an jedem Stand, den der Übergang schreibt; (iii) Stände,
  in die eine Instanz mit `unknown` entzieht (Nr. 6 a)). Ein Attribut oder eine Relationsart einer späteren
  Schemaversion ist keine Quelle (Nr. 6 b)). Abhilfe ist ein neues Objekt an seiner Stelle oder, per Change Request,
  Option G. Der Operator nimmt diese Folge mit der Annahme an; die Nutzerdoku des bauenden Slice nennt sie.
- Grenze, akzeptiertes Negativ (Nr. 5 c)): Die Eindeutigkeit ist eine Regel über alle Objekte eines Typs; ein Träger
  dafür sammelte jede Schreibung des Attributs im Mandanten und wiese dann jeden Begünstigten ab, der es je
  geschrieben hat. Sie verhindert eine Wirkung nur, und der geschriebene Wert kommt aus Ständen, die nach Nr. 3
  zählen. Eine offene Anfrage führt nur zu `NO_EFFECT`, und eine neue Anfrage braucht Zustimmung anderer. Kataloge
  ändern sich nur mit Freigabe zweier Personen, die h) und g) schon prüfen. Was eine Activity über ihre Parameter
  hinaus liest, ist Code der Komposition ohne Leseport (SPEC-462 Nr. 5); bekommt sie einen, greift der Trigger.
- Kosten, Annahme, nicht gemessen: je geschriebener Position, Relation, Ruheeintrag oder Zuweisung ein
  Schreibvorgang im Träger im selben Commit, auch ohne Änderung des Werts; je gelesenem Stand ein Lesen des Trägers;
  je Zurückschreiben die Mengen seiner Eingaben; je Regelresultat ein `CauseSet` an der Instanz. Eine Menge wächst
  mit den verschiedenen Einträgen; Einträge mit verschiedenem `onlyBy`-Bezug fasst SPEC-402 Nr. 1 nicht zusammen,
  sodass ein Stand, in den viele eigene Anfragen schreiben, linear wächst.
- Migration: Vor dem ersten Release gibt es nach Annahme keine produktive Installation; Entwicklungsinstallationen
  werden neu aufgesetzt. Eine Installation, die das nicht kann, trägt die Folge (i).
- Folgepflicht nach Annahme: Spec-Sätze an den Stellen aus `Schärft:` — Stände, Wachsen, Fortpflanzung und Lesen
  (SPEC-386 Nr. 8 b) bis d) und Nr. 9 a), SPEC-004, SPEC-462 Nr. 2 und 3, SPEC-401 Nr. 2 und 4), `unknown` und Alarm
  (SPEC-402 Nr. 8, SPEC-406), Felder (SPEC-402 Nr. 7, SPEC-124), Träger und Schreibwege (SPEC-441 Nr. 4, SPEC-440
  Nr. 2, 3 und 6, SPEC-401 Nr. 3, SPEC-125, SPEC-340 Nr. 1 und 5 c), SPEC-309), Fall und Register (SPEC-057
  `SEC-53`, SPEC-113 `THR-046`), das Upgrade und die Kanten der Träger in der Sicht; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fälle im Durchstich | beide Beispiele der Bedrohung; „U ändert `a`, V überschreibt `a`“; „V schreibt denselben Wert“, auch pseudonymisiert und nach einem Schlüsselwechsel; `RelationChanged.v2`; je mit erzwungener Reihenfolge und `OWN_ADVANTAGE_REJECTED`, rot unter „Menge an der letzten Änderung beenden“ und „direkte Lesung auslassen“ | `make e2e-embedded` |
| Fall W-1 und X-1 im Durchstich | Ablauf A-2 mit neuem Wert in Schritt 1 und Ablauf A-2': gleicher Wert in Schritt 1 nach einer fremden Zwischenversion, `ASSIGN_ROLE` unter O; rot unter „Menge zur verwendeten Version lesen“ und „Prozessschreibung vereinigt allein die Urheber der Instanz“ | `make e2e-embedded` |
| Fall W-2 im Durchstich | Ablauf A-3 und das Beispiel unter Option M; rot unter „Zurückschreiben vereinigt allein die Ursachen des Auftrags“, „allein die Mengen des gewählten Zweigs“ und „ohne neue Version wird nicht vereinigt“ | `make e2e-embedded` |
| Fall W-5 im Durchstich | U beendet eigene Rolle A, Prozess weist B zu (Funktionstrennung A–B); rot unter „Zuweisungsschranke vereinigt die Zuweisungslage nicht“ und „Prüfung der Funktionstrennung bringt keine Menge“ | `make e2e-embedded` |
| Fall W-3 im Unit-Test | gestellte Nebenläufigkeit: eine Relation von P2 wird zwischen dem Lesen der Relationen und dem des Trägers festgeschrieben; die Menge enthält P2; rot unter „Träger vor den Relationen lesen“ | `make test` |
| Port-Contract-Fall, W-4 | je Träger: beginnt mit den `causes` der Anlage; Position schreiben mit und ohne neue Version, Relation anlegen und entfernen, auch mit `NO_EFFECT`, Objekt löschen, Ruheeintrag anlegen, erneuern, bestätigen und **entfernen** vereinigen im selben Commit, nichts ersetzt; kein Schreibweg lässt sich ohne `CauseSet` aufrufen; Lesen nach dem Wert in derselben Transaktion liefert den neuesten Stand; `unknown` bleibt; zwei Mandanten mit derselben Objekt- und Relationsartkennung bleiben getrennt; rot unter „Entfernen eines Ruheeintrags vereinigt nicht“ | `make contract-test` |
| Fall W-6 im Unit-Test | eine spätere Schemaversion fügt einem Typ eine Relationsart und ein Attribut hinzu; an einem bestehenden Objekt beginnen beide mit den `causes` der Aktivierung, nicht mit `unknown`, und eine Instanz mit Urhebern ohne `unknown` wirkt; rot unter „fehlender Träger ergibt immer `unknown`“ und „Träger beginnt leer“ | `make test` |
| Fälle im Unit-Test | zwei Kodierungen desselben Werts fügen Urheber hinzu und lassen U; Stand ohne Eintrag im Träger ergibt `unknown`; ein Regelresultat bringt seine Menge in einen späteren Befehl; `EMIT_EVENT` trägt die Mengen seines Wegs (W-7, rot unter „Ereignis allein mit den Ursachen der Instanz“); eine Instanz mit `unknown` vereinigt es mit `DELETE_RELATION` in die Kantenmenge eines neuen Objekts | `make test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert den Satz zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Oder die Ausdruckssprache erhält eine
Leseform außerhalb von Nr. 1 (etwa rückwärts gelesene Pfade oder eine Suche nach Wert), ein Befehl prüft einen
Zustand außerhalb von Nr. 1 und der Ausnahme in Nr. 5 c), oder eine Activity erhält einen Leseport. Oder ein Lauf von
`make skalierungsmessung` bzw. ein Betriebsbefund zeigt, dass Mengen oder ihre Bildung die Schwelle von
[LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) reißen; Stand und Zahl stehen
in der Closure-Notiz des Slice, der es feststellt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed, Ausgang der Bedrohung zur Annahme durch den Betreiber | slice-558 |
| 2026-12-18 | Proposed, nach Spec-Review: Nr. 4 als Lesart benannt, Folge für Bestand ohne Herkunft in den Konsequenzen | slice-558 |
| 2026-12-18 | Proposed, nach der Nachschau: Urheber der Version des gelesenen Werts, Kantenmenge vereinigt statt ersetzt, Übernahme des Bestands statt Neuschreiben, Lesart auf den Halbsatz zum Vorteil gestützt, Option C neu bewertet, Option F | slice-558 |
| 2026-12-18 | Proposed, nach der Prüfung der Korrekturen: Versionen nach Wert verglichen, auch pseudonymisiert, Kantenmenge ab dem Objekt mit Anfangsstand, Übernahme des Bestands gestrichen (Option G, Operator-Wahl), Option H | slice-558 |
| 2026-12-19 | Proposed, neu entworfen nach der Abschlussprüfung (Operator-Wahl: einfacheres fail-closed-Modell): wachsende Menge je Stand ohne Ende, jede Lesung, Ruheeinträge, Weitergabe von `unknown` ausdrücklich, Alarm beim Entstehen; bisheriger Entwurf als Option B' | slice-558 |
| 2026-12-19 | Proposed, nach der Prüfung des Neuentwurfs: Fortpflanzung für jeden Weg in einen Stand, auch ohne Änderung des Werts, Träger je Position statt Wertvergleich, Lesen aus dem Träger, Lesestand der Träger, Ruheeinträge und Zuweisungen am Port, Zuweisungslage als Stand statt Ausnahme des Befehls, neue Relationsart und neues Attribut ab der Aktivierung, Lesart auf beide Fälle von g), Vorentwurf als Option V | slice-558 |
| 2026-12-19 | Proposed, nach der Nachprüfung: Menge aus dem neuesten Stand des Trägers statt zur verwendeten Version, Ausnahmen der Befehlsprüfung vollständig mit Grund, Stellen der Funktionstrennung | slice-558 |
| 2026-12-19 | Accepted | Annahme durch den Operator, mit Lesart (jede gelesene Änderung), Preis, Bestand ohne Übernahme und Schärfung von ADR-0098 |
| 2026-12-19 | Referenz-Nachzug: Die Zuweisungslage der Rolle liest SPEC-309 Nr. 3 e), nicht a) (Nr. 5 c)); die Entscheidung bleibt | slice-558 |
| 2026-12-19 | Teilweise abgelöst durch ADR-0130 (Nr. 1, Nr. 5 c) und Nr. 6 c) bis e)); die übrige Entscheidung gilt | [ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) |
| 2026-12-19 | Teilweise abgelöst durch ADR-0132 (Nr. 6 in der Fassung von ADR-0130: jedes Wiederanwenden eines Eintrags der Ablage ergibt `unknown`); die übrige Entscheidung gilt | [ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) |
| 2026-12-19 | Referenz-Nachzug `Schärft:`: `SPEC-441` Nr. 9, `SPEC-446` Nr. 1, `SPEC-299` Nr. 6 und `SPEC-280` Nr. 3 ergänzt, die der Diff für diese Entscheidung bewegt; Entscheidung unverändert | slice-558 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
