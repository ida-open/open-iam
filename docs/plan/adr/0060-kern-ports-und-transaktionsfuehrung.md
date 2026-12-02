# ADR-0060: Kern-Ports: der Anwendungsfall führt die Transaktion

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-442`](../../../spec/specification.md#spec-442--audit-einer-abweisung),
[`SPEC-443`](../../../spec/specification.md#spec-443--idempotenz-über-commandid),
[`SPEC-444`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-445`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore),
[`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns),
[`SPEC-531`](../../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module),
[`SPEC-457`](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung),
[`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)

## Kontext

[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt, dass
Objektänderung, Audit und Outbox gemeinsam festgeschrieben oder verworfen werden,
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Port-Verträge, die ein eigener
Adapter erfüllen kann, und
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
Fachlogik außerhalb der Adapter. [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
n) verlangt, dass eine abgewiesene Operation ohne erfassbares Audit keine Wirkung hat, und
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Schutz
gegen wiederholte Aufrufe.

Entscheidungsdruck: Führt der Persistenzadapter die Mutation als Ganzes aus, trifft jeder Adapter dieselben fachlichen
Entscheidungen noch einmal, und ein eigener Adapter kann sie abweichend treffen. Die IAM-Module brauchen eigene
Datensätze in derselben Transaktion, ohne dass der Persistenzadapter von ihnen abhängt oder sie eine
Datenbankschnittstelle sehen.

## Entscheidung

Wir wählen **das Transaktionsskript im Anwendungsfall mit einer `UnitOfWork`, die allein Klammer ist**.

1. **Schnitt.** Der Anwendungsfall entscheidet alles Fachliche (Berechtigung, Version, Schema, Regeln, Sperren).
   `UnitOfWork` schreibt fest oder rollt zurück; die Speicher lesen, schreiben, sperren und bilden Verletzungen der
   Datenhaltung auf Codes ab
   ([`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)). Der Adapter wiederholt
   nichts; bei einem Konflikt führt der Anwendungsfall das Skript begrenzt oft erneut aus
   ([`SPEC-445`](../../../spec/specification.md#3-defaults-und-konstanten)). Objekte und Relationen haben eigene Driving
   Ports ([`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports)).
2. **Persistenz-Ports.** Datensätze des Kerns, deren Zugriff der Vertrag selbst festlegt, haben je einen Port; alle
   Datensätze der Module ohne Typbezug gehen über den generischen `RecordStore`, dessen Tabellen das Modul als
   Schemaressource im Format des Frameworks liefert
   ([`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore),
   [`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)). Der Adapter liest sie, ohne
   eine Klasse des Moduls zu laden.
3. **Verträge zwischen den Modulen.** Die Module arbeiten über interne Verträge in `blf-api` zusammen, darunter
   `ObjectWriter`, `AuthorizationStep`, `CatalogView`, `ActivationParticipant`, `AuditWriter`, `CommandLedger`
   ([`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6) und `StepEvaluation`
   ([`SPEC-457`](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)). Sie
   sind weder Driving Ports noch öffentliche API und schaffen keine neue Modulabhängigkeit.
4. **Audit einer Abweisung.** Bricht eine Abweisung die Transaktion ab, wird diese vollständig zurückgerollt; eine neue
   schreibt allein das Ereignis und den vorgesehenen Folgezustand. Erst nach ihrem Commit erreicht der Code den
   Aufrufer; gelingt sie nicht, ist das Ergebnis `PERSISTENCE_UNAVAILABLE`
   ([`SPEC-442`](../../../spec/specification.md#spec-442--audit-einer-abweisung)).
5. **Wiederholung eines Aufrufs.** `commandId` gilt je Mandant, Aufrufer und Operation und wird in derselben Transaktion
   aufgezeichnet wie die Wirkung. Derselbe Inhalt liefert nach erneuter Prüfung der Berechtigung das erste Ergebnis,
   anderer Inhalt ist ein Fehler, eine Abweisung hinterlässt nichts. Systemaufrufer (Prozess, Lauf einer Quelle) werden
   ohne Inhaltsvergleich erkannt, weil sie Felder je Versuch neu bestimmen
   ([`SPEC-443`](../../../spec/specification.md#spec-443--idempotenz-über-commandid),
   [`SPEC-444`](../../../spec/specification.md#3-defaults-und-konstanten)).
6. **Fällige Arbeit des Kerns.** Die Worker in `blf-engine`, `blf-process` und `blf-security` lösen ihre Arbeit allein
   über den Driving Port `BackgroundWorkPort` mit einer geschlossenen Menge von Arbeiten aus, auch das Ausführen und
   Wecken eines Prozesses; `ProcessStepPort` ruft der Worker eines Prozess-Adapters. Ein Aufruf nennt einen Mandanten,
   die Installation oder alle Mandanten; im letzten Fall liest der Kern die Mandanten selbst, sodass ein Worker keine
   Kennung braucht und der Port keine preisgibt. Der Port nimmt keinen Sicherheitskontext und fragt keine Policy; wer
   ihn außerdem aufruft, löst allein ohnehin Fälliges früher aus
   ([`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)).
7. **Fällige Arbeit der IAM-Module.** Die Worker der IAM-Module (Paket `adapter.driving`,
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 b)) lösen ihre Arbeit
   ebenso allein über einen Driving Port aus, aber über einen eigenen in `open-iam-api`, nicht über
   `BackgroundWorkPort`: Der Kern kennt kein IAM-Modul. Der Port hat die Form und die Regeln von
   [`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) — eine
   geschlossene Menge der Arbeiten aller IAM-Module, Bereich samt „alle Mandanten“, kein Sicherheitskontext,
   Systemkontext. Jedes IAM-Modul setzt ihn für seine Arbeiten um und weist fremde ab. Name und Menge legt die
   Spezifikation fest.

## Verglichene Alternativen

Wer die Mutation führt:

| Option | Pro | Contra |
|---|---|---|
| **A — Anwendungsfall führt das Skript, `UnitOfWork` ist Klammer (gewählt)** | Fachlogik einmal im Kern; ein Adapter ist klein und gegen Vertragsfälle prüfbar | Viele schmale Operationen je Mutation; das Skript muss ohne Wirkung außerhalb der Transaktion wiederholbar sein |
| B — `UnitOfWork` führt Version, Regeln und Schreiben als eine Operation aus | Wenige Aufrufe, der Adapter kann sie zusammenfassen | Jeder Adapter entschiede fachlich mit; widerspricht [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) |
| C — Port mit `begin`, `commit` und `rollback` | Freie Führung durch den Aufrufer | Vergessene Abschlüsse lassen Transaktionen offen; die Bindung an Thread bzw. Coroutine ist nicht erzwingbar |

Wie Module ihre Datensätze halten:

| Option | Pro | Contra |
|---|---|---|
| **A — Generischer `RecordStore` mit Schemaressourcen der Module (gewählt)** | Ein Port für jeden Adapter; neue Datensätze ändern keinen Adapter; keine Abhängigkeit des Adapters auf Module | Typsicherheit erst zur Laufzeit; Abfragen allein über Schlüssel und deklarierte Indizes |
| B — Je Modul eigene Persistenz-Ports | Typisierte, fachnahe Verträge | Jeder Adapter implementiert alle und hinge an jedem Modul; ein eigener Adapter wäre kaum leistbar |
| C — Module greifen selbst über eine Datenbankschnittstelle zu | Volle Abfragen | Module bänden ein Produkt und eine Technik; gemeinsame Transaktion und Mandantentrennung lägen bei jedem Modul |

Wann das Audit einer Abweisung entsteht:

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Transaktion nach vollständigem Rollback (gewählt)** | Nichts von der abgewiesenen Wirkung bleibt; nie zwei Verbindungen zugleich | Zwei Commits; ein Abbruch dazwischen verliert das Ereignis, der Aufrufer hat dann keine Antwort |
| B — Savepoint in derselben Transaktion | Ein Commit | Hält alle Sperren der abgewiesenen Operation und verlangt die Fähigkeit von jedem Adapter |
| C — Zweite Verbindung neben der offenen Transaktion | Das Ereignis entsteht auch bei gescheitertem Rollback | Bei knappem Verbindungsbestand blockiert sich die Anwendung selbst, auch am Kettenkopf |

Wie Worker des Kerns fällige Arbeit auslösen:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein Driving Port mit geschlossener Menge der Arbeiten (gewählt)** | Die Worker bleiben Driving Adapter nach der Schichtung; Verhalten bei Gleichzeitigkeit und gesperrtem Mandanten ist je Arbeit am Port prüfbar | Eine neue Arbeit ändert die Menge des Ports |
| B — Die Worker rufen die Anwendungsfälle des Moduls unmittelbar | Kein zusätzlicher Vertrag | Ein Driving Adapter hinge an Klassen der Anwendungsschicht statt an einem Port, entgegen [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) |
| C — Je Arbeit ein eigener Port | Schmale, typisierte Verträge | Viele Ports gleicher Form, jeder mit eigenen Fehlern und Nachweisen |

Über welchen Port Worker der IAM-Module fällige Arbeit auslösen:

| Option | Pro | Contra |
|---|---|---|
| A — `BackgroundWorkPort` um die Arbeiten der IAM-Module erweitern | Ein Port, eine Prüfung | Namen der IAM-Module in der Menge des Kerns, gegen die Abhängigkeitsrichtung ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1) |
| **B — Eigener Port in `open-iam-api` in der Form von [`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) (gewählt)** | Dieselbe Semantik und dieselben Vertragsfälle wie im Kern; der Kern bleibt frei von IAM | Eine neue Arbeit ändert die Menge; ein zweiter Port gleicher Form |
| C — Je IAM-Modul bzw. Arbeit ein eigener Port | Schmal und typisiert | Viele Ports gleicher Form, je eigene Fehler und Nachweise, wie C oben |
| D — Die Worker rufen die Anwendungsfälle unmittelbar | Kein Vertrag | Wie B oben, entgegen [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) |

Wie wiederholte Aufrufe erkannt werden:

| Option | Pro | Contra |
|---|---|---|
| **A — Aufzeichnung je Mandant, Aufrufer, Operation und Kennung mit Digest des Inhalts, befristet (gewählt)** | Keine fremde Vorabbelegung und kein fremdes Ergebnis; Wachstum begrenzt | Eine Tabelle und ein Aufräumlauf; nach Ablauf der Frist wirkt eine Wiederholung erneut |
| B — Allein erwartete Versionen | Nichts zu speichern | Anlagen würden bei jeder Wiederholung doppelt wirken |
| C — Kennung installationsweit eindeutig, unbefristet, auch Abweisungen aufgezeichnet | Eine Regel für alle Fälle | Wer eine Kennung vorab belegt, blockiert andere; Bestand wächst mit Personenbezug; vorübergehende Fehler blieben bestehen |

## Konsequenzen

- Positiv: Ein Persistenzadapter trifft keine fachliche Entscheidung; Parität zwischen Adaptern ist an
  [`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) prüfbar.
- Positiv: Module bringen Datensätze mit, ohne dass sich ein Adapter oder die Modulmatrix ändert.
- Negativ: `blf-engine` trägt die Object-Komponente zusätzlich zur Auswertung, und die internen Verträge sind technisch
  sichtbar, obwohl sie keine öffentliche API sind.
- Negativ: Der Hash der Auditkette entsteht im Kern, während der Kettenkopf gesperrt ist; jede erfasste Abweisung wartet
  dort ebenfalls.
- Negativ: Ein Client kann Ausfall, erschöpfte Konflikte und unbekannten Ausgang nicht unterscheiden und wiederholt mit
  derselben `commandId`.
- Negativ: Liefert ein neuer Versuch eines Systemaufrufers andere Werte oder Ziele, gilt die erste Wirkung.
- Folgepflicht (Spezifikation), erfüllt: Der Port der IAM-Module nach Nr. 7 steht in
  [`SPEC-531`](../../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module); in
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) stehen in Nr. 1 die Liste der
  Driving Ports, in Nr. 2 b) die Zeile von `open-iam-provisioning` mit Aufträgen, Bestand und Neuableitung und in
  Nr. 2 d) die Worker der IAM-Module.
- Folgepflicht (Code): `ProvisioningWorkPort` in `open-iam-api`, den die Spezifikation nicht führt, wird eine Arbeit
  des Ports nach Nr. 7, mit „alle Mandanten“; der Name des Ports kommt in die Liste der Port-Namen unter `constructs`
  in `.a-check.yml`.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Bricht der Prozess zwischen Zurückrollen und Erfassen einer Abweisung ab, bleibt der Versuch ohne Audit-Ereignis | `ARC-002` | Der Aufrufer erhält keine Antwort, und nichts ist geändert; [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) sagt das Ereignis in diesem Fall nicht zu | eine Anforderung jeden abgewiesenen Versuch auch bei Abbruch belegt verlangt |
| Viele abgewiesene Aufrufe verlangsamen die Schreiber eines Mandanten, weil jede erfasste Abweisung am Kettenkopf wartet | `ARC-002` | Die Wirkung bleibt auf den Mandanten begrenzt; die Reihenfolge am Kettenkopf trägt die Manipulationserkennung ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)) | die Messung den Kettenkopf als Engpass ausweist oder abgewiesene Aufrufe den Betrieb eines Mandanten verhindern |
| Nach Ablauf der Aufbewahrung einer `commandId` oder nach ihrem Verlust durch einen Restore wirkt eine Wiederholung erneut | `ARC-009` | Die Aufbewahrung ist begrenzt entschieden; Versions- und Zustandsprüfungen gelten auch für die Wiederholung | eine Wiederholung nach Ablauf eine ungewollte zweite Wirkung hat (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Fixtures | `PERS-CT` je Persistenzadapter ([`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 9) | `make contract-test` |
| E2E | `E2E-031` bis `E2E-034` ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Architekturtest ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)) | Die Pakete `adapter.driving` der IAM-Module haben Kanten allein zu den Port-Modulen, Domain-Modellen und Typmodulen, nicht zur Anwendungsschicht (Nr. 7). Grenze: Dass ein Worker allein diesen Driving Port ruft und keinen anderen, prüft keine Regel | `make architecture-check` |
| Driving-Port-Contract-Szenarien | Je Umsetzung des Ports der IAM-Module dieselben Szenarien wie [`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 4 (Nr. 7) | `make contract-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kein Persistenzadapter importiert ein IAM-Modul; Kern und IAM-Module importieren keinen Datenbanktreiber ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Modul eine Abfrage braucht, die `RecordStore` nicht ausdrückt, und sie nicht über einen deklarierten Index
  erreichbar ist;
- ein Persistenzadapter eine Zusage nach `PERS-CT` nur mit fachlicher Logik erfüllen kann;
- die Messung nach [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) die Zahl der Aufrufe je
  Mutation oder den Kettenkopf als Engpass ausweist;
- ein Lauf eine Doppelwirkung innerhalb der Aufbewahrungsfrist einer `commandId` zeigt (Messgröße: ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt;
- eine Arbeit eines IAM-Moduls nicht in die Form nach Nr. 7 passt, etwa weil sie einen Sicherheitskontext braucht oder
  nicht in Gruppen je Mandant läuft (Messgröße: ein Fall);
- zu Nr. 6: ein Worker des Kerns eine Arbeit braucht, die nicht zur geschlossenen Menge von `BackgroundWorkPort` gehört,
  der Port einen Sicherheitskontext oder eine Policy-Prüfung braucht, oder ein Aufruf von außen mehr auslöst als
  ohnehin Fälliges früher (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Ergänzt, weiter Proposed: fällige Arbeit der IAM-Module (Nr. 7) | — |
| 2026-12-02 | Nr. 7 nach Durchsicht in getrenntem Kontext, weiter Proposed: Folgepflichten, Fitness Function, Trigger | Review-Report [`2026-12-02-adr-0021-0060-ergaenzung.md`](../../reviews/2026-12-02-adr-0021-0060-ergaenzung.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: `SPEC-531` in `Schärft:`; Re-Evaluierungs-Trigger zu Nr. 6 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Folgepflicht (Spezifikation) auf den Stand der Spezifikation gebracht, der Abschnitt zu Nr. 7 besteht | Review-Report [`2026-12-02-adr-paket-persistenz.md`](../../reviews/2026-12-02-adr-paket-persistenz.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (persistenz) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
