# ADR-0046: Auslösende Personen über Verarbeitungsschritte und Befehle von Prozessen

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0009](0009-zentraler-business-logic-catalog.md),
[ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0021](0021-workflow-engine.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)

**Schärft:** [`ARC-004`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-086`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-087`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-348`](../../../spec/spezifikation.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-382`](../../../spec/spezifikation.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-401`](../../../spec/spezifikation.md#spec-401--befehle-eines-prozesses),
[`SPEC-402`](../../../spec/spezifikation.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-406`](../../../spec/spezifikation.md#5-metriken-und-tracing-felder),
[`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures)

## Kontext

Zwischen der Handlung eines Menschen und ihrer Wirkung liegen Outbox, Aufträge, Neuberechnung, Ereignisse, Prozesse und
Fristen, in einer Komposition mit Messaging-Adapter auch ein Broker. Nach
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) braucht diese Verarbeitung nach freigegebenen
Regeln keine eigene Erlaubnis der Policy, aber die Personen, deren Handlungen sie ausgelöst haben, gelten über mehrere
Schritte als Handelnde: Sie erhalten daraus nichts und entscheiden nicht über Anfragen, die daraus entstehen. Ausnahmen
gelten für von anderen genehmigte eigene Anfragen und für Freigaben durch zwei Personen. Prozesse führen nur deklarative
Schritte aus ([`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)) und ändern
geschützte Merkmale nur mit ausdrücklicher Erlaubnis für den Prozess.

Entscheidungsdruck: Geht die Herkunft an einer Stelle verloren, handelt die Verarbeitung für jeden, und die
Selbstausschlussregeln sind über einen Umweg umgehbar. Das fällt im Ergebnis nicht auf.

## Entscheidung

Wir wählen **mitgeführte Urheber an jedem Träger der Verarbeitung, die beim Schreiben erzwungen werden, und eine
abschließende Menge von Befehlen als einzigen Wirkweg eines Prozesses**.

1. **Träger.** Jeder Outbox-Eintrag, Auftrag, jedes fällige Datum und jede Prozessinstanz führt ein `CauseSet` mit
   Erzeuger aus einer geschlossenen Menge und den handelnden Principals samt Identität und Person. Jede Verarbeitung
   gibt es an alles weiter, was sie daraus erzeugt, bei zusammengefassten Aufträgen vereinigt. Veröffentlichte
   Ereignisse tragen es nicht; kommt ein Ereignis über einen Messaging-Adapter, liest das Framework die Urheber in der
   Transaktion der Verarbeitung aus der Zeile der Outbox, nie aus der Nachricht.
2. **Erzwungen beim Schreiben.** Die `UnitOfWork` nimmt keinen Eintrag ohne gültiges `CauseSet` an. Fehlt bei einem
   Entzug oder zeitgesteuerten Übergang die Angabe, wirkt er trotzdem; `unknown` bleibt haften, wird auditiert und
   gezählt, und daraus entsteht kein Vorteil.
3. **Wirkung.** Die Urheber zählen wie Handelnde für Selbstausschluss, Vier-Augen-Regeln und die Prüfung auf eigene
   Vorteile ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)). Ausnahmen sind an den Eintrag gebunden (`onlyBy`) bzw.
   halten eine tatsächlich bestandene Prüfung fest (`checked`) und wandern mit jeder Weitergabe.
4. **Befehle eines Prozesses.** Ein Prozess wirkt allein über eine abschließende Menge von Befehlen mit eigenen
   Handlern in Objektkomponente und IAM-Modulen; der Kern kennt von IAM nur Namen und Feldwerte. Eine Activity erhält
   `ProcessCommands` nur für die Dauer ihres Schritts. Driving Ports weisen ändernde Aufrufe aus ihrem
   Ausführungskontext ab, und Module von Activities importieren keine Driving Ports. Grundlage der Wirkung ist die
   Freigabe des Regelpakets durch zwei Personen; für ein geschütztes Merkmal an einem bestehenden Objekt fragt das
   Framework zusätzlich die Policy nach der ausdrücklichen Erlaubnis für diesen Prozess.

## Verglichene Alternativen

Zur Herkunft der Wirkung:

| Option | Pro | Contra |
|---|---|---|
| A — Urheber an jedem Träger mitgeführt und beim Schreiben erzwungen (**gewählt**) | Unabhängig von Reihenfolge und Komposition; ein vergessener Weg bricht die Transaktion | Feld in jedem Träger und jedem Adapter; jede Weitergabe muss vereinigen; Daten über Personen reisen mit |
| B — Urheber bei Bedarf aus Audit und Korrelations-ID rekonstruieren | Keine Änderung an Trägern | Zusammengefasste Aufträge, Fristen und gemeinsam gelesene Eingaben sind aus der Folge nicht eindeutig; die Prüfung hinge an der Vollständigkeit und Aufbewahrung des Audits |
| C — Nur den unmittelbar auslösenden Principal weitergeben | Einfach | Über zwei Schritte, etwa Ereignis und Prozess, wäre die Regel umgangen, was das Lastenheft ausschließt |
| D — Verarbeitung läuft mit den Rechten der auslösenden Person | Keine eigene Systemverarbeitung | Freigegebene Regeln wirkten nicht ohne Erlaubnis des Einzelnen; Fristen und gelöschte Principals hätten keine Rechte |
| E — Verarbeitung als Systemprincipal ohne Urheber | Kein Aufwand | Jede Selbstausschlussregel wäre über die Verarbeitung umgehbar |

Zum Wirkweg der Prozesse:

| Option | Pro | Contra |
|---|---|---|
| A — Abschließende Befehlsmenge über einen internen Vertrag (**gewählt**) | Jeder Befehl trägt Urheber und läuft durch dieselben Bedingungen; die Menge ist prüfbar | Neue Wirkungen brauchen eine Änderung der Spezifikation |
| B — Activities rufen Driving Ports mit eigenem Principal | Voller Funktionsumfang | Die Urheber gehen verloren, und der Principal der Activity wäre unbeteiligt |
| C — Kundeneigene Skripte oder Plugins als Schritte | Beliebige Abläufe | Vom Lastenheft ausgeschlossen; weder Urheber noch Wirkung prüfbar |
| D — Jeder Befehl braucht eine Erlaubnis der Policy für den Prozess | Prozesse so eingeschränkt wie Principals | Widerspricht [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); die Freigabe des Regelpakets ist die Grundlage |

## Konsequenzen

- Positiv: Ein Umweg über Neuberechnung, Ereignisse, Prozesse oder Fristen verschafft der auslösenden Person nichts, was
  die Ausnahmen nicht zulassen.
- Negativ: Jeder Adapter der `UnitOfWork`, auch ein eigener, muss die Prüfung der Urheber bestehen.
- Negativ: Von den Zeilen der Outbox bleiben nach dem Versand Kennung und Urheber ohne Nutzinhalt bis zum Löschen des
  Mandanten erhalten, und ein Ereignis ohne Zeile, etwa aus dem Verlustfenster eines Restores, wird ohne Wirkung
  abgewiesen.
- Negativ: Arbeit einer Activity auf zuvor bestehenden Thread-Pools, in einem anderen JVM-Prozess oder über REST erkennt
  das Framework nicht; solche Aufrufe handeln mit ihrem Principal ohne auslösende Personen.
- Negativ: Eine abgewiesene Wirkung führt eine Prozessinstanz nach `FAILED`; eine Einschränkung, die ein späterer
  Schritt gesetzt hätte, unterbleibt.
- Negativ: Hat ein Urheber keine zugeordnete Identität, ist allein sein Principal ausgeschlossen. Wo keine Prüfung
  festgehalten ist, kann der Zeitpunkt der Verarbeitung bestimmen, ob abgewiesen wird oder ein Wert unbestimmt bleibt,
  nie zusätzlich zu Gunsten.
- Negativ: Ein Befehlswechsel (Beenden, dann Zuweisen) sind zwei Transaktionen; scheitert die zweite, bleibt die
  Identität ohne beide Rollen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Autorisierungs-E2E | `CAU-E2E-01` bis `CAU-E2E-21` ([`SPEC-402`](../../../spec/spezifikation.md#spec-402--urheber-erzeuger-causes-und-träger)); `POL-E2E-033`, `POL-E2E-038`, `POL-E2E-041`, `POL-E2E-042`, `POL-E2E-047` bis `POL-E2E-049`, `POL-E2E-051` und `POL-E2E-052` | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Port-Contract-Fixtures der `UnitOfWork` | Kein Outbox-Eintrag und Auftrag ohne gültiges `CauseSet` (`CAUSES_MISSING`) an jedem Adapter ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | `ARCH-NEG-19`: Kein Modul einer Activity importiert einen Driving Port | `make architecture-check` |
| Security-Negativtests | `SEC-52` bis `SEC-54`, `SEC-57` und `SEC-59` ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Erzeuger von Outbox-Einträgen oder Aufträgen entsteht, den keine Zeile der Erzeuger beschreibt, oder
  `blf.causes.unknown` im Betrieb über null steigt;
- ein Prozess eine Wirkung braucht, die die Befehlsmenge nicht ausdrückt, und das Lastenheft sie verlangt;
- eine Prozess- oder Workflow-Anbindung Activities außerhalb des Ausführungskontexts ausführt, den das Framework
  erkennt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
