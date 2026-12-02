# ADR-0072: Entscheiden auf dem Stand des Ereignisses, Wirken nur auf dem neuesten

**Status:** Proposed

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
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozess entscheidet mit `EVALUATE_RULE` am auslösenden Objekt, verzweigt mit `BRANCH` nach dem gespeicherten
Ergebnis und wirkt mit `APPLY_COMMAND` (`SPEC-462` Nr. 3 und Nr. 4). `advance` führt höchstens einen Schritt aus
(`SPEC-454` Nr. 3 c)); Entscheiden und Wirken liegen in getrennten Transaktionen. Gelesen wird der Stand beim Schritt
(`SPEC-462` Nr. 2 c)), die Urheber der Instanz sind die ihres Ereignisses (`SPEC-402`). Instanzen desselben Objekts
laufen unabhängig: genau eine je `(definitionId, triggerEventId)` (`SPEC-124`), die Zustellung sagt keine Reihenfolge
zu (`SPEC-492` Nr. 3 c)); Empfänger stützen sich auf `aggregateVersion` (`SPEC-020`).

**Bedrohung, im Wortlaut.** Zwei Folgen derselben Ursache:

1. *Stand und Urheber fallen auseinander.* P1 setzt die Abteilung von P2 auf `vertrieb`, Instanz I1 entsteht mit den
   Urhebern {P1}. Bevor I1 entscheidet oder wirkt, setzt P2 sich selbst zurück auf `berichte`; I2 entsteht mit {P2}.
   I1 liest `berichte`, weist P2 die Rolle zu und wird allein gegen {P1} geprüft; I2 findet die Zuweisung vor und
   endet mit `NO_EFFECT` statt `OWN_ADVANTAGE_REJECTED`. Das umgeht die Prüfung auf Vorteile der auslösenden Person
   ([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Fall `SEC-53`). Das Fenster reicht vom
   Ereignis bis zum Befehl, über einen Warteschritt bis zu dessen Frist.
2. *Eine frühere Wirkung überdauert eine spätere Entscheidung.* Scheitert der Schritt `assign` einer Instanz einmal,
   oder laufen zwei Replikate, wirkt die frühere Instanz nach der späteren; eine Rolle bleibt nach einem
   Abteilungswechsel stehen. Das Zurückschreiben einer Neuberechnung startet eine dritte Instanz mit demselben Effekt.

Folge ist ein Rechte-Rest, den kein Abgleich holt — gegen die Boundary „Wechsel durch Prozess“ von
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und den Katalogfall `POL-E2E-041`.

Annahmen: Die Zustellung bleibt ohne zugesagte Reihenfolge; Uhren mehrerer Replikate ordnen nichts; `ObjectChanged.v2`
trägt die Version nach der Änderung, und der Objektport liefert eine frühere Version (`SPEC-441` Nr. 4, `versions`).

## Entscheidung

Wir wählen **Entscheiden auf dem Stand des Ereignisses, Wirken nur auf dem neuesten** (Option F). Für eine Instanz,
die `ObjectChanged.v2` ausgelöst hat:

1. **Stand des Ereignisses.** `EVALUATE_RULE` wertet die Regel auf der Version des auslösenden Objekts aus, die das
   Ereignis nennt (`aggregateVersion`), nicht auf dem Stand beim Schritt. Stand und Urheber der Entscheidung gehören
   damit zu demselben Ereignis. Was die Regel über Relationen an anderen Objekten liest, gilt zum Stand beim Schritt
   (Grenze unten).
2. **Verdrängung.** `APPLY_COMMAND` sperrt das auslösende Objekt an der Stelle „Objektzeilen“ der Sperrreihenfolge
   nach `SPEC-386` Nr. 6, aufsteigend nach `objectId` zusammen mit den übrigen Objekten des Befehls. Führt das Objekt
   danach eine neuere Version, die etwas ändert, das die Definition liest — ein Feld ihres Auslösers oder ein
   Attribut, das ein `EVALUATE_RULE` der Definition nach dem `dependencyGraph` liest —, ist die Entscheidung
   verdrängt: Die Instanz führt keinen Befehl aus und endet in `COMPLETED` ohne weitere Schritte. Dieselbe Prüfung
   macht schon `EVALUATE_RULE`.
3. **Nachweis.** Eine Verdrängung erzeugt in ihrer Transaktion ein Audit-Ereignis, das Instanz, Schritt, die Version
   des Ereignisses und die verdrängende Version nennt, ohne Werte. Name und Felder legt die Spezifikation fest.
4. **Jede verdrängende Version hat ihre Instanz.** Eine Definition mit `EVALUATE_RULE` und Auslöser `ObjectChanged.v2`
   führt kein `change`; sonst ist sie `PROCESS_DEFINITION_INVALID`. Die verdrängende Version löst damit selbst eine
   Instanz aus — ohne Messaging-Adapter im Commit ihrer Mutation ([ADR-0021](0021-workflow-engine.md) Nr. 5), mit
   Adapter bei der Zustellung —, mit ihren eigenen Urhebern.
5. **Reihenfolge.** Wirkungen einer Definition an einem Objekt geschehen in der Reihenfolge der Versionen: Eine Instanz
   wirkt nur, solange unter der Sperre keine neuere verdrängende Version besteht. Läuft die Instanz der neueren Version
   zuerst, endet die ältere danach verdrängt; dass beide in umgekehrter Reihenfolge wirken, kann nicht entstehen. Die
   Verdrängung hängt allein an der Versionsfolge des Objekts, nicht daran, ob die neuere Instanz schon besteht; die
   doppelte Anlage beim Wechsel zwischen ohne und mit Adapter verhindert `SPEC-124`.

Eine Instanz, die ein anderes Ereignis als `ObjectChanged.v2` ausgelöst hat, bleibt bei „Stand beim Schritt“; für sie
bleibt die Bedrohung offen (Grenze unten). Die Spezifikation zieht die Entscheidung in den unter **Schärft** genannten
Stellen nach; der Code folgt mit einem Folge-Slice.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — FIFO je Objekt: Ein Schritt läuft erst, wenn keine früher ausgelöste Instanz desselben Objekts in `RUNNING` steht | Wirkungen in Ereignisfolge | Hängt an einer Ordnung, die `SPEC-492` Nr. 3 c) nicht zusagt; Blockade am Kopf der Schlange; Folge 1 bleibt, weil weiter beim Schritt gelesen wird |
| B — Beim Befehl neu entscheiden und den Zweig wechseln | Wirkung passt zum Stand bei ihrem Commit | Übernimmt fremde Änderungen ohne deren Urheber: Folge 1 wird zum Regelfall (Review-Befund); der Zweigwechsel kann rückwärts führen |
| C — Wasserstand je Identität, Rolle und Paket | Das jüngste Ereignis gewinnt | Ordnung über Uhren; neuer Datensatz; gilt nur für die Befehle der Zuweisung; Folge 1 bleibt |
| D — Abgleich: periodische Neuauswertung der Zuweisungen mit Herkunft `RULE` | Heilt jede Ursache | Rechte-Rest bis zum nächsten Lauf; keine Zuordnung von Zuweisung zu Regel |
| E — Nichts tun, Grenze benennen | Kein Code | Ein Rechte-Rest und eine umgangene Prüfung auf Vorteile sind sicherheitsrelevant |
| **F — Entscheiden auf dem Stand des Ereignisses, Wirken nur auf dem neuesten (gewählt)** | Stand und Urheber gehören zusammen; Ordnung über Versionen statt Uhren; keine Blockade, kein neuer Datensatz; deckt Fehlversuch, Replikate und die dritte Instanz | Liest eine frühere Version; eine Definition mit `EVALUATE_RULE` darf `change` nicht filtern; über Relationen gelesene Objekte bleiben beim Stand des Schritts |

## Konsequenzen

- Positiv: Eine Entscheidung wird gegen die Urheber genau des Stands geprüft, auf dem sie fiel; die eigene Änderung
  einer Person führt immer über ihre eigene Instanz.
- Positiv: Eine Zuweisung oder ein Entzug durch einen Prozess entspricht der jüngsten Version des Objekts, die die
  Definition liest, unabhängig von Zustellreihenfolge, Replikaten und Fehlversuchen.
- Negativ: `EVALUATE_RULE` liest eine frühere Version über `versions`; `APPLY_COMMAND` hält die Objektsperre.
- Negativ: Eine Definition, die nur bei Anlage auslösen will, kann `EVALUATE_RULE` nicht mit `change = CREATED`
  verbinden; sie prüft die Anlage in ihrer Regel.
- Grenze: Was eine Regel über Relationen an anderen Objekten liest, gilt zum Stand beim Schritt; eine Änderung dort
  verdrängt nicht. Für Instanzen aus anderen Ereignissen als `ObjectChanged.v2` bleibt Folge 1 offen. Beides bleibt
  eine offene Bedrohung mit eigenem Slice.
- Folgepflicht: Spec-Nachzug in den unter **Schärft** genannten Stellen (darunter „Stand beim Schritt“ in `SPEC-462`
  Nr. 2 c), das Audit-Ereignis der Verdrängung in `SPEC-123`, die Gültigkeit der Definition in `SPEC-462` Nr. 2);
  Code in einem Folge-Slice.

## Fitness Function

Jeder Fall erzwingt die Reihenfolge über direkte Aufrufe von `advance`; keiner hängt am Zufall der Fäden.

| Tooling | Regel | Make-Target |
|---|---|---|
| Durchstich-Test | Folge 1: P1 setzt `vertrieb`, P2 setzt `berichte`, I2 läuft vor I1 bzw. I1 entscheidet nach P2s Änderung: I2 endet `OWN_ADVANTAGE_REJECTED`, I1 verdrängt, keine Zuweisung | `make durchstich` |
| Durchstich-Test | Folge 2: Fehlversuch von `assign`, danach Wechsel; zwei Instanzen in beiden Reihenfolgen: am Ende der Stand der jüngsten Version | `make durchstich` |
| Durchstich-Test | Dritte Instanz aus dem Zurückschreiben der Neuberechnung nach einem Entzug weist nicht wieder zu | `make durchstich-ganzer-weg` |
| Durchstich-Test | Verdrängung erzeugt genau ein Audit-Ereignis mit beiden Versionen, ohne Werte | `make durchstich` |
| Test der Definition | `EVALUATE_RULE` mit Auslöser `ObjectChanged.v2` und `change` ist `PROCESS_DEFINITION_INVALID` | `make test` |
| Durchstich-Test | Mutation desselben Objekts nebenläufig zu `APPLY_COMMAND`: beide enden, kein Deadlock, Ergebnis wie in Folge 2 | `make durchstich` |

Die Durchstich-Targets sind kein Teil von `make gates`; ihren Pflichtlauf regelt
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Re-Evaluierungs-Trigger

- Ein Deadlock oder eine Erschöpfung der Wiederholungen bei `CONFLICT` an der Objektsperre wird in einem Test oder im
  Betrieb beobachtet.
- Eine Definition braucht eine Wirkung auf einer Entscheidung, die eine neuere Version verdrängt hätte (etwa eine
  Genehmigung auf der Grundlage der damaligen Entscheidung).
- Die Zustellung sagt eine Reihenfolge je Objekt zu; dann wäre Option A neu zu wiegen.
- Ein Fall zeigt Folge 1 über ein Objekt, das eine Regel über Relationen liest, oder über eine Instanz aus einem
  anderen Ereignis.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Closure von `wave-010-durchstich`, Übergabe Spec-Lücke Serialisierung je auslösendem Objekt |
| 2026-12-02 | Überarbeitet, weiter Proposed: Option B verworfen (Review, Befund F-1), Option F gewählt | `docs/reviews/2026-12-02-adr-0072.md` |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
