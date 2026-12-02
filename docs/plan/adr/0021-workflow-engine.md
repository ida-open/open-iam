# ADR-0021: Workflow-Engine

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`ARC-004`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-005`](../../../spec/specification.md#spec-005--prozessdefinition),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports)

## Kontext

[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) verlangt versionierte,
persistente Prozesse mit nachvollziehbarem Status, Wiederanlauf und idempotenter Verarbeitung; das Framework darf nach
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) nicht an
einem Workflow-Server hängen, und
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) verlangt gleiche fachliche
Ergebnisse in jeder Komposition. Die Spezifikation legt die Prozessinstanz mit ihrem Status und der Eindeutigkeit je
`(definitionId, triggerEventId)` fest ([`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz)) und
schließt die Step-Typen einer Prozessdefinition ab
([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition));
der Prozesskern `blf-process` darf keine konkrete Workflow-Engine enthalten
([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)).
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten) sieht eine Durable-Prozessausführung bei gebundenem
Prozess-Adapter vor; ohne ihn führt das Framework Prozesse mit seinem eigenen Worker aus
([ADR-0010](./0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)).

Entscheidungsdruck: Bei verteiltem Betrieb sind langlebige Prozesse mit Timern, Warten auf Ereignisse und
Wiederholung über Services hinweg zu betreiben; zugleich dürfen Prozessdefinitionen ausschließlich deklarativ bleiben
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0003](./0003-deklarative-ausdruckssprache.md)), und die fachliche Semantik muss in jeder Komposition dieselbe sein.

Ohne Messaging-Adapter entsteht eine Instanz im Commit ihres Auslösers
([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 7,
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3), mit Adapter über die
Rolle `process` ([`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 5).
Auslösen kann jedes Ereignis nach
[`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 4, auch eines, das ein
IAM-Modul schreibt. `blf-engine` darf nicht von `blf-process` abhängen; welcher Vertrag die Anlage erreicht und wer ihn
ruft, legt keine Quelle fest. Heute ruft allein die Object-Komponente den Vertrag zur Anlage; ein Ereignis eines
IAM-Moduls, etwa `RoleAssignmentChanged.v1`, löst keine Instanz aus.

## Entscheidung

Wir wählen **die eigene deklarative Prozessausführung als einzige Semantik jeder Komposition und Temporal als Driven
Adapter, den nur einbindet, wer ihn braucht, ausschließlich im eigenen Framework-Modul `blf-process-temporal`**
([`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 4).

1. **Eine Semantik.** Prozessdefinition ([`SPEC-005`](../../../spec/specification.md#spec-005--prozessdefinition)),
   Step-Typen nach
   [`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
   und Instanzstatus ([`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz)) gelten unabhängig von der
   Engine. Ohne Prozess-Adapter führt das Framework Prozesse mit der eigenen Auftragsverarbeitung aus (persistente
   Aufträge im selben Commit, [ADR-0010](./0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)); `blf-process`
   bleibt ohne Engine-Abhängigkeit.
2. **Die Engine weckt, das Framework führt jeden Schritt.** Der Prozess-Port besteht aus dem Driven Port
   `ProcessExecution` (wecken, abbrechen) und dem Driving Port `ProcessStepPort` (höchstens ein Schritt je Aufruf),
   beide in `blf-api` ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port)). Auslöser, Schritte samt
   Activities, Zustand, Versuche, Fristen, Abbruch und Audit führt allein das Framework, mit und ohne Adapter mit
   derselben Schrittausführung; ohne Adapter stößt sie der Worker des Kerns über den Driving Port der Hintergrundarbeit
   an ([`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)). Der Adapter
   `blf-process-temporal` sorgt allein dafür, dass sie dauerhaft wieder aufgerufen wird; sein Worker ist ein Driving
   Adapter im selben Artefakt, im Paket `adapter.driving`, und ruft allein den Driving Port; keines der beiden Pakete
   importiert das andere, und `ProcessStepPort` importiert kein anderer Driving Adapter außer dem Worker in
   `blf-process`, auch kein REST- oder gRPC-Adapter einer Komposition
   ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 6 und Nr. 9). Er liest keine Definition,
   zählt keinen fachlichen Versuch und erhält keine Attributwerte oder Urheber. Es gibt keinen kundenspezifischen
   Workflow-Code.
3. **Status bleibt fachlich.** Status, Idempotenz und Fortsetzung der Instanz bestimmt
   [`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz); der Zustand der Engine ersetzt sie nicht.
4. **Einbindung nach Wahl, Sache der Anwendung.** Das Framework liefert den Adapter in jedem Release, aber keine
   Komposition: Eine Anwendung bindet ihn in ihre Komposition ein, wenn sie Prozessinstanzen von Temporal ausführen
   lassen will. Ohne den Adapter braucht die Anwendung kein Temporal. Eine andere Engine ist ein anderer Adapter hinter
   denselben beiden Ports, den ein Anwender nach
   [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) selbst schreiben kann, mit
   den öffentlichen Ports und den Vertragsfällen des Testkits
   ([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)).
5. **Anlage der Instanz an einer Stelle.** Jedes Modul schreibt ein Ereignis über einen Vertrag in `blf-api` mit
   Umsetzung in `blf-engine`, nach dem Muster von `AuditWriter`
   ([`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6, „für alle Schreiber
   einheitlich“). Er hängt die Zeile an die Outbox und ruft ohne Messaging-Adapter in derselben Transaktion den Vertrag
   `ProcessStarter` (Umsetzung `blf-process`), der die Instanzen nach
   [`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
   Nr. 2 anlegt; mit Messaging-Adapter ruft `ProcessStarter` allein die Verarbeitung der Rolle `process`. Außer dieser
   Umsetzung und den Persistenz-Adaptern nutzt kein Modul `OutboxStore`. Ein Schreiber kennt den Prozesskern nicht und
   kann die Anlage nicht auslassen. Namen und Signatur legt die Spezifikation fest.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Eigenbau auf Outbox und Worker, in jeder Komposition | Eine Implementierung, vollständige Parität, keine zusätzliche Infrastruktur; die Eigenbau-Ausführung trägt Timer, Warten auf Ereignisse und Wiederholung ohnehin selbst ([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition) Nr. 1), diese Last entsteht also auch bei E | Der Unterschied zu E liegt allein beim verteilten Betrieb: Skalierung sehr vieler gleichzeitiger Timer und Instanzen über mehrere Services, Sichtbarkeit und Abfrage langlebiger Prozesse sowie Betriebswerkzeuge müssten selbst gebaut werden; ob dieser Vorteil von E trägt, hängt vom Volumen langlebiger Prozesse ab und wird im Trigger gemessen |
| B — Camunda 8 / Zeebe (BPMN) | Etablierte Modellierung und Betriebswerkzeuge | BPMN führt Modellelemente und Ausdrücke ein, die über die geschlossenen Step-Typen ([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) hinausgehen und Kundenlogik in die Definition tragen könnten ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)); ein Broker-Cluster ist zusätzlich zu betreiben; die Lizenzbedingungen der Self-Managed-Edition sind vor einer Aufnahme im Lizenz-Gate zu klären, denn eine Lizenz außerhalb der Liste von [`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten) wird zur manuellen Klärung markiert |
| C — Eingebettete JVM-Workflow-Engine (BPMN, etwa Flowable oder Operaton) in jeder Komposition | Läuft ohne Server in der JVM der Anwendung; eine Engine und eine Semantik für jede Komposition | BPMN-Elemente und Ausdrücke gehen über die geschlossenen Step-Typen ([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) hinaus; ob die Engine ihren Zustand im selben Commit wie die `UnitOfWork` und die Outbox der Mutation ([ADR-0006](0006-transaktionale-outbox.md)) schreibt, wäre je Engine und Version nachzuweisen, bevor die Zusage aus [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) gilt; der Ausschluss stützt sich auf die BPMN-Elemente über die geschlossenen Step-Typen hinaus |
| D — Temporal als Pflicht in jeder Komposition | Eine Engine, eine Semantik | Der Betrieb ohne Workflow-Server bräuchte einen Temporal-Server und verfehlte [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) |
| **E — Eigene Semantik, Temporal als einzeln einzubindender Adapter im eigenen Modul `blf-process-temporal` für Kompositionen mit verteiltem Betrieb** | Der Betrieb ohne Prozess-Adapter bleibt ohne Infrastruktur; bei gebundenem Adapter gibt es dauerhafte Timer und Wiederzustellung durch ein ausgereiftes Produkt; die Semantik ist in der Spezifikation verankert und im Konformitätstest vergleichbar | Die Eigenbau-Last der Schrittausführung entfällt nicht; von der Engine werden nur dauerhafte Timer, Wiederzustellung und Betriebssicht genutzt, ihre Weck-Schleife muss deren Determinismus-Regeln einhalten; Temporal-Server und seine Persistenz sind zu betreiben; das Framework pflegt und liefert in jedem Release ein weiteres Modul mit Temporal-SDK |
| F — Das Framework liefert nur den Prozess-Port, den Temporal-Adapter baut jede Anwendung selbst | Das Framework trägt keine Temporal-Abhängigkeit und kein Modul dafür | Jede Anwendung baut ihre Anbindung neu; die Gleichheit der Semantik ist dann im Konformitätstest ([`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) nicht für einen gemeinsamen Adapter nachweisbar, und die Determinismus-Regeln von Temporal würden mehrfach und unterschiedlich umgesetzt |

Die Aussagen der Tabelle über Camunda, Zeebe, Flowable, Operaton und Temporal sind Annahmen ohne abgelegte Fundstelle;
vor der Aufnahme eines dieser Produkte sind sie zu belegen.

Zur Aufteilung zwischen Framework und Engine:

| Option | Pro | Contra |
|---|---|---|
| **A — Die Engine weckt, das Framework führt jeden Schritt über `ProcessStepPort` (gewählt)** | Eine Schrittausführung für jeden Betrieb; Versuche und Abbruch an einer Stelle; der Port ist klein und mit Vertragsfällen prüfbar | Je Schritt ein Aufruf; ein Driving Port ohne Sicherheitskontext, den Code im selben Prozess aufrufen kann; Funktionen der Engine bleiben ungenutzt |
| B — Ein generischer Interpreter-Workflow bildet die Step-Typen auf Activities und Timer der Engine ab | Nutzt Wiederholung und Historie der Engine; fachliche Schritte sind dort sichtbar | Zweite Schrittausführung, die gleich bleiben muss; Versuche und Abbruch an zwei Stellen |
| C — Die Engine führt Status und Wiederholung, das Framework liefert nur einzelne Wirkungen | Wenig eigener Zustand | Widerspricht [`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz); ohne Engine gäbe es eine andere Semantik |

Wer die Instanz im Commit anlegt:

| Option | Pro | Contra |
|---|---|---|
| A — Vertrag `ProcessStarter`; jeder Anwendungsfall, der ein auslösbares Ereignis schreibt, ruft ihn selbst | So gebaut; kein weiterer Vertrag | Jeder Schreiber muss den Aufruf kennen, ein vergessener Weg startet still nichts; heute schon die IAM-Module, und die Zahl der Schreiber wächst mit jedem IAM-Ereignis; nur mit einem Test je Ereignistyp prüfbar |
| **B — Ein Vertrag zum Schreiben eines Ereignisses (Umsetzung `blf-engine`), der `ProcessStarter` ruft; allein er nutzt `OutboxStore` (gewählt)** | Eine Stelle wie beim Audit; kein vergessener Weg; mit einer Importregel prüfbar; die Wahl mit oder ohne Messaging-Adapter fällt an einer Stelle | Ein Vertrag mehr; die heutigen zwei Schreiber stellen um |
| C — `ActivationParticipant` um die Auslösung erweitern | Kein neuer Vertrag | Vermischt Aktivierung und Auslösung; derselbe vergessene Weg wie A |
| D — Anlage nach dem Commit aus der Outbox (`EVENT_PROCESSING`) | Ein Weg mit und ohne Messaging-Adapter | Gegen [`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 7 und [`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3; ein Fenster zwischen Commit und Instanz |

## Konsequenzen

- Positiv: Ohne Prozess-Adapter bleibt das Framework frei von Workflow-Infrastruktur; Prozesse laufen in jeder
  Komposition mit derselben fachlichen Semantik.
- Positiv: Mit Prozess-Adapter gibt es dauerhafte Timer und Wiederzustellung, ohne dass Kundenlogik oder fachlicher
  Zustand in der Engine steht.
- Negativ: Zwei Auslöser der Schrittausführung (eigener Worker und Engine) müssen gleich wirken; Abweichungen zeigen
  sich im Konformitätstest ([`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) und in
  `E2E-004`, `E2E-005` und `PRC-E2E-001`.
- Negativ: Die Historie einer sehr langlebigen Prozessinstanz wächst in der Engine mit jedem Aufruf; der Adapter muss
  sie begrenzen.
- Negativ: Wer Code im Prozess ausführt, kann `advance` aufrufen; er bewirkt allein, was nach dem Zustand der Instanz
  fällig ist. Das Importverbot verhindert, dass ein Driving Adapter die Operation über das Netz anbietet, nicht den
  Aufruf aus Code im selben Prozess.
- Folgepflicht: Der Zuschnitt des Moduls `blf-process-temporal` folgt der Modulmatrix
  ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)).
- Negativ: Ein Ereignis braucht zum Schreiben die Angaben des auslösenden Objekts nach
  [`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 4 zusätzlich zum Inhalt,
  damit der Vertrag die Instanz anlegen kann, ohne den Inhalt zu lesen.
- Folgepflicht (Spezifikation): Vertrag zum Schreiben eines Ereignisses und `ProcessStarter` in
  [`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6, Schritt l) in Nr. 5.
- Folgepflicht (Code): Object-Komponente und Zuweisungsschranke schreiben über den Vertrag; die Importregel unten.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Weder `blf-process` noch Kern noch IAM-Domänenmodule importieren `io.temporal`; es steht nur in `blf-process-temporal` ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) | `make architecture-check` |
| Architekturtest | Kein Driving Adapter außer dem Worker in `blf-process` und dem eines Prozess-Adapters importiert `ProcessStepPort` (`ARCH-NEG-20`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)); die Pakete eines Prozess-Adapters importieren einander nicht (`HEX-03`, `HEX-04`, [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)) | `make architecture-check` |
| Port-Contract-Fixtures | `PRC-CT` je Prozess-Adapter ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 12) | `make contract-test` |
| E2E mit Prozess-Adapter | `PRC-E2E-001` ([`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)) | `make e2e-distributed` |
| Konformitätstest | Dieselben Fixtures liefern mit der eigenen Ausführung und mit dem Temporal-Adapter denselben Instanzstatus und dieselben Endzustände ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture), [`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make conformance-check` |
| E2E | `E2E-004` und `E2E-005`: Statusübergänge und Wiederanlauf ohne verlorene oder doppelte Wirkung in beiden Kompositionen des Nachweises ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Architekturtest | Außer der Umsetzung des Vertrags zum Schreiben eines Ereignisses in `blf-engine` und den Persistenz-Adaptern importiert kein Modul `OutboxStore` (Nr. 5) | `make architecture-check` |
| Test der Anlage | Ein Ereignis eines IAM-Moduls, etwa `RoleAssignmentChanged.v1`, mit passender Definition legt im selben Commit eine Instanz an (Nr. 5) | `make test` |
| Smoke der Basiskomposition | Das Framework startet ohne Temporal ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make conformance-check` zwischen eigener Ausführung und Temporal-Adapter einen Diff im Instanzstatus meldet, der sich
  nicht im Adapter beheben lässt (Messgröße: ein Fall);
- eine Prozessinstanz die Historiengrenze der Engine erreicht;
- eine Komposition mit Prozess-Adapter so wenige langlebige Prozesse und Timer trägt, dass die eigene Ausführung die
  Zielwerte aus
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) erreicht und der Adapter
  keinen messbaren Vorteil bringt (Messgröße: Vergleichslauf mit eigener Ausführung statt Temporal);
- ein Release Prozessdefinitionen verlangt, die sich nicht mit den Step-Typen aus
  [`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
  ausdrücken lassen und eine Erweiterung der geschlossenen Menge erfordern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-12-02 | Ergänzt, weiter Proposed: Anlage der Instanz an einer Stelle (Nr. 5) | — |
