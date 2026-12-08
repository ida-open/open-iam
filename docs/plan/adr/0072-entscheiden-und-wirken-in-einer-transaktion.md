# ADR-0072: Wirken auf dem neuesten Stand, außer er betrifft einen hinzugekommenen Urheber

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect, w1)

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0021](0021-workflow-engine.md)

**Schärft:**
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses),
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozess entscheidet mit `EVALUATE_RULE` am auslösenden Objekt, verzweigt mit `BRANCH` nach dem gespeicherten
Ergebnis und wirkt mit `APPLY_COMMAND` (`SPEC-462` Nr. 3 und Nr. 4). `advance` führt höchstens einen Schritt aus
(`SPEC-454` Nr. 3 c)); Entscheiden und Wirken liegen in getrennten Transaktionen. Gelesen wird der Stand beim Schritt
(`SPEC-462` Nr. 2 c)), die Urheber der Instanz sind die ihres Ereignisses (`SPEC-402`). Instanzen desselben Objekts
laufen unabhängig, die Zustellung sagt keine Reihenfolge zu (`SPEC-492` Nr. 3 c)); `ObjectChanged.v2` trägt die
Version nach der Änderung (`SPEC-020`). Die `causes` einer Mutation führt heute die Zeile der Outbox, die aufgeräumt
wird; die Versionshistorie (`SPEC-441` Nr. 4, `versions`) führt sie nicht.

**Bedrohung, im Wortlaut.**

1. *Stand und Urheber fallen auseinander.* P1 setzt die Abteilung von P2 auf `vertrieb`, Instanz I1 entsteht mit den
   Urhebern {P1}. Bevor I1 wirkt, setzt P2 sich selbst zurück auf `berichte`; I2 entsteht mit {P2}. I1 liest
   `berichte`, weist P2 die Rolle zu und wird allein gegen {P1} geprüft; I2 findet die Zuweisung vor und endet mit
   `NO_EFFECT` statt `OWN_ADVANTAGE_REJECTED`. Dasselbe gilt gespiegelt (P2 trägt die Rolle und entgeht dem Entzug)
   und über ein Befehlsfeld (P2 trägt sich als Pate ein, aus dem `identityId` gelesen wird). Das umgeht die Prüfung
   auf Vorteile der auslösenden Person
   ([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), Fall `SEC-53`).
2. *Eine frühere Wirkung überdauert eine spätere Entscheidung.* Scheitert der Schritt `assign` einer Instanz einmal,
   oder laufen zwei Replikate, wirkt die frühere Instanz nach der späteren; eine Rolle bleibt nach einem
   Abteilungswechsel stehen. Das Zurückschreiben einer Neuberechnung startet eine dritte Instanz mit demselben Effekt.

Folge ist ein Rechte-Rest bzw. eine umgangene Prüfung, die kein Abgleich holt — gegen die Boundary „Wechsel durch
Prozess“ von [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und den Katalogfall
`POL-E2E-041`.

**Anforderungen an die Lösung aus zwei Reviews:** keine Instanz, die gar nicht wirkt (Lebendigkeit); keine Abweisung
legitimer Zuweisungen durch unbeteiligte Selbstpflege; die Reihenfolge der Wirkungen unabhängig von Zustellung und
Zeitpunkt; kein Verbot gängiger Definitionen.

## Entscheidung

Wir wählen **Wirken auf dem neuesten Stand, außer er betrifft einen hinzugekommenen Urheber** (Option G). Für eine
Instanz, die `ObjectChanged.v2` ausgelöst hat, und für jeden `APPLY_COMMAND`:

1. **Zwei Kandidaten.** In der Transaktion des Befehls sperrt der Schritt das auslösende Objekt an der Stelle
   „Objektzeilen“ der Reihenfolge nach `SPEC-386` Nr. 6 und bildet:
   - *O*, die **Wirkung des Ereignisses**: der Weg und die Befehlsfelder auf der Version V0, mit den Urhebern C0. Am
     Anfang ist V0 die Version, die das Ereignis nennt (`aggregateVersion`), C0 die Urheber des Ereignisses;
   - *N*, die **Wirkung des neuesten Stands**: der Weg — jeder `EVALUATE_RULE`, auf den sich ein `BRANCH` vor dem
     Befehl stützt — und die Befehlsfelder auf dem gesperrten Stand, mit den Urhebern C1. C1 ist C0 vereinigt mit den
     `causes` jeder Version nach V0, die das Objekt löscht oder ein Attribut ändert, das die Definition liest: nach
     dem `dependencyGraph` eines `EVALUATE_RULE` oder in einem Befehlsfeld.
2. **Wahl.** Gleichen sich O und N in Weg und Befehlsfeldern, wirkt O mit C0. Sonst wirkt N mit C1, außer ein Befehl
   von O oder von N betrifft eine hinzugekommene Identität (Nr. 3) — als `identityId` oder als Objekt des Befehls —;
   dann wirkt O mit C0. Die Regel braucht keinen Vergleich zweier Wirkungen und kein Berechtigungsmodell; sie gilt
   auch für einen Befehl, den N gegenüber O auslässt.
3. **Fortschreiben.** Wirkt N, werden V0 der gesperrte Stand und C0 zu C1; wirkt O, bleiben beide. Nach einem
   eigenen Befehl, der das auslösende Objekt ändert, wird V0 die Version nach diesem Befehl; eigene Versionen ändern
   so weder C1 noch den Weg. **Hinzugekommen** ist bis zum Ende der Instanz jede Identität aus C1, die nicht zu den
   Urhebern des Ereignisses gehört — auch nachdem N einmal gewirkt hat.
4. **Weg.** Weicht der Weg des gewählten Kandidaten von dem ab, den die Instanz gegangen ist, führt der Schritt keinen
   Befehl aus und setzt die Instanz am anderen Ziel des `BRANCH` fort, auf den die Abweichung zurückgeht — auch wenn
   dieses Ziel vor dem Schritt liegt; nach `SPEC-462` Nr. 1 liegt es nach seinem `BRANCH`. Ergebnisse und
   `decisionId` ersetzt er nach dem gewählten Kandidaten. Die `commandId` eines Befehls bildet sich aus Instanz,
   Schritt und der Zahl der Wegwechsel der Instanz, die derselbe Commit festschreibt; eine Wiederholung bleibt so
   idempotent. Ein nach einem Wechsel erneut erreichter Befehl wirkt erneut; was nicht zweimal wirken darf, steht vor
   dem `BRANCH`. Je fremder Version des Objekts wechselt eine Instanz höchstens einmal den Weg; so endet jede
   Instanz.
5. **Prüfung vor dem Ergebnis.** Jeder Befehl eines Prozesses prüft die eigene Gunst (etwa `SPEC-309` Nr. 3 h)) vor
   der Prüfung auf `NO_EFFECT` (Nr. 3 e)), mit den Urhebern des gewählten Kandidaten. Weist sie ab, während N gewählt
   ist, wirkt O mit C0. Kein `NO_EFFECT` verdeckt so eine Abweisung.
6. **Folgeprüfung.** Wirkt O, weil ein Befehl eine hinzugekommene Identität betrifft, legt der Schritt in derselben
   Transaktion eine Folgeinstanz derselben Definition an: ausgelöst vom Ereignis der gesperrten Version, mit den
   Urhebern der Versionen nach V0, eindeutig je Instanz und Schritt. Sie wertet den neuesten Stand mit diesen Urhebern
   aus und kann zurücknehmen, was O bewirkt hat, etwa eine Rolle entziehen — gleich, ob die Instanz des späteren
   Ereignisses schon gelaufen ist.
7. **Versionen tragen ihre Urheber.** Jede Version eines Objekts hält die `causes` ihrer Mutation in der
   Versionshistorie, damit C1 nach dem Aufräumen der Outbox bestimmbar ist; sie entfallen und werden pseudonymisiert
   wie die übrige Historie.
8. **Nachweis.** Wirkt N statt O, wirkt O statt N, legt der Schritt eine Folgeinstanz an, oder wechselt der Weg,
   erzeugt der Schritt ein Audit-Ereignis mit V0, dem gesperrten Stand, dem gewählten Kandidaten und dem Grund, ohne
   Werte. Name und Felder legt die Spezifikation fest.
9. **Reihenfolge.** Eine ältere Instanz wirkt auf dem neuesten Stand, außer der Befehl betrifft einen hinzugekommenen
   Urheber; dann wirkt sie, was ihr Ereignis verlangte, und die Folgeinstanz prüft den neuesten Stand mit den Urhebern
   der späteren Änderung. So hängt das Ergebnis nicht davon ab, welche Instanz zuerst läuft.

Ein gelöschtes Objekt, dessen Version V0 nicht mehr lesbar ist, lässt den Schritt nach `SPEC-462` Nr. 2 c) scheitern.
Für andere Auslöser als `ObjectChanged.v2` und für Objekte, die eine Regel oder ein Befehlsfeld über Relationen liest,
gilt das nicht; die Bedrohung bleibt dort offen (Grenze unten). Die Spezifikation zieht die Entscheidung in den unter
**Schärft** genannten Stellen nach; der Code folgt mit einem Folge-Slice.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — FIFO je Objekt | Wirkungen in Ereignisfolge | Hängt an einer Ordnung, die `SPEC-492` Nr. 3 c) nicht zusagt; Blockade am Kopf der Schlange; Folge 1 bleibt |
| B — Beim Befehl neu entscheiden, Urheber des Ereignisses | Wirkung passt zum Stand bei ihrem Commit | Übernimmt fremde Änderungen ohne deren Urheber: Folge 1 wird Regelfall (erstes Review) |
| C — Wasserstand je Identität, Rolle und Paket | Das jüngste Ereignis gewinnt | Ordnung über Uhren; neuer Datensatz; nur für Zuweisungen; Folge 1 bleibt |
| D — Abgleich: periodische Neuauswertung | Heilt jede Ursache | Rechte-Rest bis zum nächsten Lauf; keine Zuordnung von Zuweisung zu Regel |
| E — Nichts tun | Kein Code | Rechte-Rest und umgangene Prüfung sind sicherheitsrelevant |
| F — Entscheiden auf dem Stand des Ereignisses, Verdrängung durch neuere Versionen | Stand und Urheber gehören zusammen | Instanzen, die gar nicht wirken; Befehlsfelder ungeschützt; Verbot von `change` bricht Definitionen (zweites Review) |
| H — B mit allen Urhebern seit dem Ereignis | Lebendig, sieht P2 | Unbeteiligte Selbstpflege blockiert legitime Zuweisungen; eine Abweisung lässt die Instanz scheitern |
| G1 — G, Vorteil gemessen nach `SPEC-386` Nr. 4 und Nr. 7 | Misst genau den Vorteil | Braucht ein aktives Berechtigungsmodell; vergleicht vorher und nachher, nicht zwei Wirkungen, und ist für verschiedene Wege unentscheidbar (dritte Nachschau) |
| **G — Wirken auf dem neuesten Stand, außer er betrifft einen hinzugekommenen Urheber (gewählt)** | Entscheidbar ohne Berechtigungsmodell; Urheber nur, wo sie Gelesenes ändern; fällt bei Betroffenheit auf die Wirkung des Ereignisses zurück; kein Verbot von Definitionen | Zwei Auswertungen je Befehl; Urheber je Version in der Historie; Weg kann wechseln; fällt auch zurück, wenn der Betroffene nichts gewinnt |

## Konsequenzen

- Positiv: Eine Person kann über eine eigene Änderung zwischen Ereignis und Befehl nichts gewinnen, weder über den Weg
  noch über ein Befehlsfeld; ihre eigene Instanz prüft sie wie jede andere.
- Positiv: Ohne Eigennutz wirkt jede Instanz auf dem neuesten Stand; eine frühere Wirkung überdauert keine spätere
  Entscheidung, gleich in welcher Reihenfolge die Instanzen laufen.
- Positiv: Selbstpflege, die nichts Gelesenes ändert, ist ohne Folge.
- Negativ: Je Befehl zwei Auswertungen; der Schritt liest die Version des Ereignisses und die Urheber späterer
  Versionen.
- Negativ: Die Versionshistorie wächst um die `causes` je Version.
- Grenze: Die weiteren Objekte des Befehls sperrt der Schritt nach der Auswertung der Felder; ein Deadlock daraus endet
  als `CONFLICT` mit Wiederholung (`SPEC-441` Nr. 2 d) und e)). Die Spezifikation nimmt diese Sperre ausdrücklich von
  der Zusage „kein Deadlock“ in `SPEC-386` Nr. 6 aus.
- Grenze: Ändert der Betroffene selbst etwas, das der Prozess liest, wirkt die ältere Instanz zuerst das, was ihr
  Ereignis verlangte; die Folgeinstanz stellt danach den neuesten Stand her, soweit seine Urheber es dürfen.
- Negativ: Eine Folgeinstanz kostet eine weitere Instanz je Betroffenheit.
- Grenze: Ein Wegwechsel lässt Schritte stehen, die zwischen `BRANCH` und Befehl schon gewirkt haben; das ist eine
  Eigenschaft der Definition.
- Grenze: Über Relationen gelesene Objekte und andere Auslöser als `ObjectChanged.v2` sind nicht erfasst; die
  Bedrohung bleibt dort offen mit eigenem Slice.
- Folgepflicht: Spec-Nachzug in den unter **Schärft** genannten Stellen, darunter die Urheber je Version (`SPEC-441`
  Nr. 4, `SPEC-402`) samt Löschen und Pseudonymisieren, das Audit-Ereignis (`SPEC-123`) und die Wahl in `SPEC-401`;
  Code in einem Folge-Slice.

## Fitness Function

Jeder Fall erzwingt die Reihenfolge über direkte Aufrufe von `advance`.

| Tooling | Regel | Make-Target |
|---|---|---|
| Durchstich-Test | Folge 1, Zuweisung: P1 setzt `vertrieb`, P2 setzt `berichte`, beide Reihenfolgen: keine Zuweisung an P2, I2 endet `OWN_ADVANTAGE_REJECTED` | `make durchstich` |
| Durchstich-Test | Folge 1, Entzug: P2 trägt die Rolle, P1 setzt `vertrieb`, P2 setzt zurück, beide Reihenfolgen: die Rolle ist entzogen | `make durchstich` |
| Durchstich-Test | Befehlsfeld: P2 trägt sich als Pate ein: zugewiesen wird der Pate des Ereignisses, nicht P2 | `make durchstich` |
| Durchstich-Test | Selbstpflege: P2 ändert ein nicht gelesenes Attribut: die legitime Zuweisung gelingt | `make durchstich` |
| Durchstich-Test | Folge 2: Fehlversuch von `assign`, danach Wechsel; zwei Instanzen in beiden Reihenfolgen: Stand der jüngsten Version | `make durchstich` |
| Durchstich-Test | Dritte Instanz aus dem Zurückschreiben der Neuberechnung nach einem Entzug weist nicht wieder zu | `make durchstich-ganzer-weg` |
| Durchstich-Test | Jede Wahl von N statt O, O statt N und jeder Wegwechsel erzeugt genau ein Audit-Ereignis | `make durchstich` |
| Durchstich-Test | Folge 1 ohne aktives Berechtigungsmodell, wie in der Referenz: dasselbe Ergebnis wie mit Modell | `make durchstich` |
| Durchstich-Test | Eigener `UPDATE_OBJECT` der Instanz ändert Gelesenes: die Instanz wirkt weiter, ohne Wegwechsel durch sich selbst | `make durchstich` |
| Durchstich-Test | Über mehrere Befehle: N wirkt bei einem Befehl, der P2 nicht betrifft; ein späterer `ASSIGN_ROLE` für P2 wählt O und weist P2 nichts zu bzw. entzieht | `make durchstich` |
| Durchstich-Test | P2 stellt sich selbst schlechter, seine Instanz läuft vor I1: I1 wirkt O, die Folgeinstanz entzieht die Rolle; in der anderen Reihenfolge dasselbe Ende | `make durchstich` |
| Test der Instanz | Wiederholung nach einem Wegwechsel trägt dieselbe `commandId`; ein erneut erreichter Befehl eine neue | `make test` |
| Durchstich-Test | Mutation desselben Objekts nebenläufig zum Befehl: beide enden, kein Deadlock ohne Wiederholung | `make durchstich` |

Die Durchstich-Targets sind kein Teil von `make gates`; ihren Pflichtlauf regelt
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Re-Evaluierungs-Trigger

- Ein Deadlock oder eine Erschöpfung der Wiederholungen bei `CONFLICT` an der Objektsperre wird in einem Test oder im
  Betrieb beobachtet.
- Die Versionshistorie mit Urhebern wird zum messbaren Speicher- oder Lastproblem.
- Die Zustellung sagt eine Reihenfolge je Objekt zu; dann wäre Option A neu zu wiegen.
- Ein Fall zeigt Folge 1 über ein Objekt, das eine Regel über Relationen liest, oder über eine Instanz aus einem
  anderen Ereignis.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Closure von `wave-010-durchstich`, Übergabe Spec-Lücke Serialisierung je auslösendem Objekt |
| 2026-12-02 | Überarbeitet, weiter Proposed: Option B verworfen, Option F gewählt | `docs/reviews/2026-12-02-adr-0072.md` (Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig) |
| 2026-12-02 | Überarbeitet, weiter Proposed: Option F verworfen, Option G gewählt | `docs/reviews/2026-12-02-adr-0072-nachschau.md` (Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig) |
| 2026-12-02 | Überarbeitet, weiter Proposed: Maß des Vorteils durch Betroffenheit ersetzt, Fortschreiben, Prüfung vor `NO_EFFECT`, Wegwechsel geregelt | `docs/reviews/2026-12-02-adr-0072-nachschau-2.md` (Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig) |
| 2026-12-02 | Überarbeitet, weiter Proposed: Lesarten L-1 (B und C) und L-2 (C) nach Entscheidung des Operators; eigene Versionen, `commandId` | `docs/reviews/2026-12-02-adr-0072-nachschau-3.md` (Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig) |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
