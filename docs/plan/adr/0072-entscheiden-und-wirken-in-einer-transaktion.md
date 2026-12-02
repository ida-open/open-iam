# ADR-0072: Entscheiden und Wirken eines Prozesses in einer Transaktion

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
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozess entscheidet mit `EVALUATE_RULE` am auslösenden Objekt, verzweigt mit `BRANCH` nach dem gespeicherten
Ergebnis und wirkt mit `APPLY_COMMAND` (`SPEC-462` Nr. 3 und Nr. 4). `advance` führt höchstens einen Schritt aus
(`SPEC-454` Nr. 3 c)); Entscheiden und Wirken liegen damit in getrennten Transaktionen. Gelesen wird der Stand beim
Schritt (`SPEC-462` Nr. 2 c)). Instanzen desselben Objekts laufen unabhängig: genau eine je `(definitionId,
triggerEventId)` (`SPEC-124`), keine Serialisierung je Objekt, und die Zustellung sagt keine Reihenfolge zu
(`SPEC-492` Nr. 3 c)). `ASSIGN_ROLE` ist `NO_EFFECT`, wenn eine nicht beendete Zuweisung besteht; die Regel prüft es
nicht (`SPEC-401` Nr. 1).

**Bedrohung, im Wortlaut:** Zwischen Entscheidung und Wirkung einer Instanz ändert eine Mutation das auslösende Objekt,
und die Instanz dieser Mutation endet vorher. Die frühere Instanz wirkt danach auf einer Entscheidung, die nicht mehr
gilt. Beobachtet im ersten Durchstich gegen PostgreSQL: Eine Rolle bleibt nach einem Abteilungswechsel bestehen, wenn
der Schritt `assign` einmal scheitert oder zwei Replikate laufen; das Zurückschreiben einer Neuberechnung startet eine
dritte Instanz mit demselben Effekt. Folge ist ein Rechte-Rest bis zur nächsten Änderung der Identität, ohne Abgleich,
der ihn holt — gegen die Boundary „Wechsel durch Prozess“ von
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und den Katalogfall `POL-E2E-041`.

Annahmen: Die Zustellung bleibt ohne zugesagte Reihenfolge; Uhren mehrerer Replikate sind nicht synchron genug für
eine Ordnung; ein Prozess der Referenz trägt beide Zweige (zuweisen und entziehen) in einer Definition.

## Entscheidung

Wir wählen **Entscheiden und Wirken in einer Transaktion** (Option B):

1. Ein `APPLY_COMMAND`, den die Instanz über einen `BRANCH` erreicht hat, sperrt in seiner Transaktion zuerst das
   auslösende Objekt zum Schreiben — nach dem Rechtezähler (`SPEC-386` Nr. 6), vor dem Satz der Instanz — und wertet
   danach den `EVALUATE_RULE`, auf den sich dieser `BRANCH` stützt, auf dem gesperrten Stand neu aus.
2. Gleicht das Ergebnis dem gespeicherten, führt der Schritt den Befehl aus. Weicht es ab, führt er keinen Befehl aus;
   die Instanz hält das neue Ergebnis mit neuer `decisionId` und setzt am anderen Ziel des `BRANCH` fort. Der Schritt
   zählt dann als ausgeführt, nicht als gescheitert.
3. Steht zwischen `BRANCH` und `APPLY_COMMAND` ein Warteschritt, gilt dasselbe: Entschieden wird beim Befehl.
4. Ein `APPLY_COMMAND` ohne vorangehenden `BRANCH` und ein Ereignis ohne Objekt sind davon nicht berührt.

Die Spezifikation zieht das in `SPEC-462` Nr. 3, `SPEC-454` Nr. 3 c), `SPEC-401` Nr. 1 und `SPEC-124` (`results` je
Versuch) nach; der Code folgt mit einem Folge-Slice.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — FIFO je Objekt: Ein Schritt läuft erst, wenn keine früher ausgelöste Instanz desselben Pakets und Objekts in `RUNNING` steht | Wirkungen in Ereignisfolge; leicht zu erklären | Hängt an einer Ordnung, die `SPEC-492` Nr. 3 c) nicht zusagt; mit Messaging-Adapter entsteht die Instanz eines früheren Ereignisses womöglich nach der späteren. Blockade am Kopf der Schlange (Backoff, Warteschritte). Neuer Index und Sperre je Objekt |
| **B — Entscheiden und Wirken in einer Transaktion (gewählt)** | Unabhängig von Reihenfolge, Replikaten und Fehlversuchen; jede Wirkung passt zum Stand bei ihrem Commit; folgt „Stand beim Schritt“ (`SPEC-462` Nr. 2 c)); keine neue Tabelle; deckt die dritte Instanz | Ändert das Schrittmodell: `results` und `decisionId` können je Versuch neu entstehen. Die Objektsperre konkurriert mit Mutationen und verlangt die feste Reihenfolge. Konvergenz nur, wenn die Definition beide Zweige trägt |
| C — Wasserstand je Identität, Rolle und Paket: ein Befehl aus einem älteren Ereignis bleibt ohne Wirkung | Das jüngste Ereignis gewinnt, auch mit Messaging | Ordnung über Uhren; neuer Datensatz in `open-iam-access`; gilt nur für die Befehle der Zuweisung, nicht für Relationen und Objekte |
| D — Abgleich: ein Worker wertet Zuweisungen mit Herkunft `RULE` periodisch neu aus | Heilt jede Ursache | Rechte-Rest bis zum nächsten Lauf; Vollscan; ein Prozess ist ein Ablauf, keine Sollzustandsregel, eine Zuordnung von Zuweisung zu Regel fehlt |
| E — Nichts tun, Grenze benennen | Kein Code | Ein Rechte-Rest ist sicherheitsrelevant; die Boundary von [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) wäre nicht verlässlich erfüllt |

## Konsequenzen

- Positiv: Eine Zuweisung oder ein Entzug durch einen Prozess entspricht der Regel auf dem Stand bei seinem Commit,
  unabhängig von Zustellreihenfolge, Zahl der Replikate und Fehlversuchen.
- Positiv: Kein neuer Datensatz und keine Ordnung über Uhren.
- Negativ: Ein `APPLY_COMMAND` hinter einem `BRANCH` wertet die Regel ein zweites Mal aus; die Transaktion hält die
  Objektsperre für die Dauer der Auswertung.
- Negativ: Die Instanz kann ihren Zweig wechseln; das Audit zeigt dann zwei Entscheidungen derselben Regel.
- Grenze: Trägt eine Definition nur einen Zweig (etwa allein zuweisen), endet eine Instanz mit abweichender
  Entscheidung ohne Wirkung; einen früher gesetzten Stand hebt sie nicht auf. Das ist eine Eigenschaft der Definition.
- Folgepflicht: Spec-Nachzug in den unter **Schärft** genannten Stellen; ein Folge-Slice für `blf-process` und den
  Durchstich; die Fälle unten.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Durchstich-Test (Gradle, PostgreSQL aus Compose) | Fehlversuch von `assign`, danach Abteilungswechsel: am Ende keine aktive Zuweisung | `make durchstich` |
| Durchstich-Test | Zwei Worker, Wechsel hin und zurück in schneller Folge: Zuweisung entspricht dem letzten Stand | `make durchstich` |
| Durchstich-Test | Zurückschreiben der Neuberechnung nach einem Entzug startet eine Instanz, die nicht wieder zuweist | `make durchstich-ganzer-weg` |

Die Durchstich-Targets sind kein Teil von `make gates`; ihren Pflichtlauf regelt
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Re-Evaluierungs-Trigger

- Eine Definition braucht zwischen Entscheidung und Befehl einen Stand, der nicht der beim Befehl ist (etwa eine
  Genehmigung auf der Grundlage der damaligen Entscheidung).
- Ein gemessener Deadlock oder `PERSISTENCE_UNAVAILABLE` an der Objektsperre unter der Last nach `SPEC-203`.
- Die Zustellung sagt eine Reihenfolge je Objekt zu; dann wäre Option A neu zu wiegen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Closure von `wave-010-durchstich`, Übergabe Spec-Lücke Serialisierung je auslösendem Objekt |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
