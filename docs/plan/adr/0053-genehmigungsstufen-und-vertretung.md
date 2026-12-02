# ADR-0053: Genehmigungsstufen und Vertretung

**Status:** Accepted

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)

**Schärft:** [`ARC-077`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-079`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-081`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-111`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-308`](../../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung),
[`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung),
[`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren),
[`SPEC-414`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-433`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

[`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) d) und
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) c) verlangen eine Genehmigung in
ein bis drei Stufen, die nacheinander entschieden werden: Vorgesetzte, Verantwortliche oder benannte Genehmigende. Alle
Zustimmenden einer Anfrage sind verschiedene Personen.
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) l) lässt eine befristete Vertretung
beim Genehmigen und Rezertifizieren zu, die im eigenen Namen handelt, nicht weitergebbar ist und höchstens so viel darf
wie die vertretene Person. Die Definition, nach der entschieden wird, gilt zum Zeitpunkt der Entscheidung
([`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) e)) und kann sich während einer
offenen Anfrage ändern.

Entscheidungsdruck: Stufen und Vertretung vermehren die Personen, die an einer Entscheidung hängen. Zählt eine Person
über zwei Wege, oder wirkt ein Ausschluss nicht gegen die Person hinter der Vertretung, ist die Vier-Augen-Regel
umgangen, ohne dass es im Ergebnis auffällt.

## Entscheidung

Wir wählen **Genehmigungsstufen als geordnete Liste an der freigegebenen Definition, gezählt je Entscheidung gegen deren
aktuellen Stand, und die Vertretung als eigenen, befristeten Datensatz in `open-iam-governance`, mit dem die Vertretende
im eigenen Namen entscheidet**.

1. **Stufen an der Definition.** Rolle und Zugriffsangebot
   ([ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)) führen ihre Stufen. Sie ändern sich
   nur mit der Freigabe durch eine zweite Person ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)).
   Offen ist die erste Stufe, der Zustimmungen fehlen; nur wer für sie bestimmt ist oder eine solche Person vertritt,
   entscheidet.
2. **Zählen in der Transaktion.** Jede Zustimmung ist festgehalten und wird bei jeder Entscheidung den Stufen neu
   zugeordnet. Eine Person zählt je Anfrage einmal. Entfällt eine Zustimmung, entfallen die der späteren Stufen mit ihr.
   Die Ausführung prüft mit den festgehaltenen Eigenschaften erneut
   ([`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung)).
3. **Vertretung als Datensatz.** Festlegen darf die vertretene Person oder ihre Vorgesetzte, als entscheidende Handlung,
   höchstens für die je Installation einstellbare Dauer. Niemand legt sich selbst fest. Sie gilt für das Genehmigen und
   das Rezertifizieren zugleich und endet auch mit dem Lebenszyklus der Beteiligten; eine Sicherheitssperre der
   Identität einer Person selbst beendet zudem alle Vertretungen, die sie festgelegt hat, und sie leben mit dem Aufheben
   nicht auf. Die Sperre einer verantworteten Dienstidentität beendet keine
   ([`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren)).
4. **Handeln im eigenen Namen.** Die Vertretende nennt, wen sie vertritt. Verlangt sind die wirksame Vertretung, ihre
   eigene Erlaubnis zum Entscheiden und zum Entscheiden in Vertretung und die Stellung samt Erlaubnis der vertretenen
   Person; nach Letzterer fragt das Framework den Policy-Port ([ADR-0044](0044-vertrag-des-policy-ports.md)).
5. **Ausschlüsse über alle Beteiligten.** Die Ausschlüsse gelten für Vertretende und vertretene Person; die festlegende
   Person darf weder antragstellend noch begünstigt sein. Alle drei zählen zusammen höchstens einmal. Die Zustimmung
   hält fest, wen sie vertrat und wer festlegte, sodass die Ausschlüsse nach dem Ende der Vertretung weiter prüfbar
   sind.
6. **Grenzen.** Die Vertretung ist nicht weitergebbar, und die Eskalation an den Security Officer sowie andere
   entscheidende Handlungen vertritt niemand. Lesen darf die Vertretende eine Anfrage allein, solange sie sie in
   Vertretung entscheiden darf; sonst gibt die Vertretung kein Leserecht, auch nicht auf Kampagnen und Berichte. Ohne
   dieses Lesen müsste jede Vertretung zusätzlich ein Leserecht auf alle Anfragen erhalten, das über ihre Dauer und ihre
   Entscheidungen hinausreicht.

## Verglichene Alternativen

Zu den Stufen:

| Option | Pro | Contra |
|---|---|---|
| **A — Geordnete Liste an der Definition, Zuordnung je Entscheidung gegen den aktuellen Stand (gewählt)** | Eine Änderung der Rolle gilt für offene Anfragen, wie [`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) e) es verlangt; kein zweiter Stand an der Anfrage | Die Zuordnung ist eigener, aufwendiger Code; nach einer Änderung können Zustimmungen nicht mehr zählen; ohne genug verschiedene Personen verfällt die Anfrage |
| B — Stufen beim Antrag an der Anfrage festschreiben | Einfaches Zählen; Zustimmende sehen einen festen Ablauf | Eine verschärfte Rolle wirkte nicht auf offene Anfragen, entgegen [`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) e) |
| C — Stufen als deklarativer Prozess der Prozessausführung | Wiederverwendung von Zustand und Fristen ([ADR-0021](0021-workflow-engine.md)) | Eine änderbare Prozessdefinition könnte die Vier-Augen-Regel umgehen; zwei Zustände je Anfrage |
| D — Ungeordnete Menge nötiger Zustimmungen | Keine Wartezeit zwischen Stufen | Widerspricht dem Entscheiden nacheinander nach [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) c) |

Zur Vertretung:

| Option | Pro | Contra |
|---|---|---|
| **A — Eigener Datensatz, Handeln im eigenen Namen mit eigener Erlaubnis (gewählt)** | Audit nennt Handelnde und vertretene Person; die Ausschlüsse beider greifen; sie endet von selbst | Die Policy führt eine zweite Berechtigung je Handlung; jede Entscheidung in Vertretung fragt zusätzlich nach der vertretenen Person |
| B — Die Vertretende handelt mit Identität oder Principal der vertretenen Person | Keine Änderung am Entscheidungsweg | Wer gehandelt hat, ist nicht erkennbar, und die Ausschlüsse der Vertretenden greifen nicht |
| C — Vertretende befristet als Verantwortliche oder Genehmigende eintragen | Kein neues Konzept | Jede Abwesenheit ändert Rollendefinitionen mit zweiter Person; Vorgesetzte und Prüfende sind so nicht vertretbar, und die Stellung gäbe mehr als das Entscheiden |
| D — Keine Vertretung, die Anfrage wartet oder verfällt | Kein zusätzlicher Weg an den Genehmigenden vorbei | [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) l) ist nicht erfüllt |

Zu Vertretungen, die eine von einer Sicherheitssperre betroffene Person festgelegt hat:

| Option | Pro | Contra |
|---|---|---|
| **A — Mit der Sperre der Identität der Person selbst beenden (gewählt)** | Ein übernommener Zugang der Person wirkt nicht über eine selbst festgelegte Vertretung weiter, auch nicht nach dem Aufheben; die Sperre eines technischen Kontos beendet keine Abwesenheitsvertretung | Die Sperre einer verantworteten Dienstidentität lässt Vertretungen und darin gegebene Zustimmungen bestehen |
| B — Nur während der Sperre ruhen lassen | Kein Neuanlegen | Eine untergeschobene Vertretung lebte mit dem Aufheben auf |
| C — Weiter wirken lassen | Der Betrieb läuft weiter | Die Sperre wäre über die Vertretung umgehbar |
| D — Auch bei der Sperre einer verantworteten Dienstidentität beenden | Jede Sperre im Umfeld der Person trifft ihre Vertretungen | Eine Dienstidentität legt keine Vertretung fest; die Sperre eines technischen Kontos nähme Abwesenden die Vertretung |

## Konsequenzen

- Positiv: Stufen und Vertretung laufen durch dieselbe Entscheidung und dieselbe Vier-Augen-Prüfung für Rollen und
  Zugriffe.
- Negativ: Ob genug verschiedene Personen für alle Stufen bestehen, prüft die Definition nicht.
- Negativ: Wer entscheiden darf, sieht Anfrage und Begründung ohne eigene Vergabe eines Leserechts; nach der
  Entscheidung sieht er sie nicht mehr, wenn er kein Leserecht hat.
- Negativ: Eine Vorgesetzte kann eine gefügige Vertretung festlegen, die mit ihr zusammenwirkt, wenn weder sie noch die
  Vertretende antragstellend oder begünstigt ist.
- Negativ: Die Höchstdauer begrenzt jede einzelne Vertretung, nicht eine Folge anschließender Vertretungen.
- Negativ: Nach einem Restore wirkt eine im Verlustfenster beendete Vertretung wieder.
- Folgepflicht: Ein neuer Weg, der eine Zustimmung zählt, hält vertretene und festlegende Person fest und prüft deren
  Ausschlüsse.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Wer die Vorgesetzte des Begünstigten gesetzt oder eine Ausnahme genehmigt hat, kann für eine andere Person eine Vertretung festlegen; wer einen Verantwortlichen eines Zielobjekts gesetzt hat und zugleich dessen Vorgesetzte ist, kann dessen Vertretung festlegen (`THR-053`) | `ARC-111` | Für die festlegende Person gelten Antragsteller-, Urheber- und Begünstigtenausschluss, sie zählt mit vertretener und vertretender Person höchstens einmal, und Festlegung und Entscheidung stehen im Audit | eine so festgelegte Vertretung zu einer Genehmigung zu Gunsten der festlegenden Person führt (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Governance-E2E | `GOV-E2E-003`, `GOV-E2E-015`, `GOV-E2E-025` bis `GOV-E2E-027` und `GOV-E2E-034` ([`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates)): Stufen, Entfall, Vertretung, Ausschlüsse und Höchstdauer | `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Security-Negativtests | `SEC-62` (Stufen umgehen) und `SEC-63` (Vertretung ausnutzen) ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft mehr als drei Stufen oder zwei Zustimmungen je Stufe, das Weitergeben einer Vertretung, eine Eskalation
  bei ausbleibender Entscheidung oder die Vertretung weiterer Handlungen verlangt;
- eine Anfrage ausgeführt wird, in der eine Person über zwei Wege gezählt wurde oder eine spätere Stufe vor einer
  früheren entschieden hat (Messgröße: ein Fall);
- Anfragen im Betrieb gehäuft verfallen, weil keine verschiedenen Personen für die Stufen bestehen;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
