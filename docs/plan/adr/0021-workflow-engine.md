# ADR-0021: Workflow-Engine

**Status:** Accepted

**Datum:** 2026-12-02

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
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)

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
   importiert das andere, und `ProcessStepPort` importiert kein anderer Driving Adapter, auch kein REST- oder
   gRPC-Adapter einer Komposition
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
5. **Anlage der Instanz an einer Stelle.** Jedes Modul hängt ein Ereignis über einen Vertrag in `blf-api` mit Umsetzung
   in `blf-engine` an die Outbox: ein Vertrag für alle Schreiber wie `AuditWriter`
   ([`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 d)), nicht an dessen Ort.
   Ohne Messaging-Adapter ruft er in derselben Transaktion `ProcessStarter` (Umsetzung `blf-process`), der die
   Instanzen nach
   [`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
   Nr. 2 anlegt; mit Messaging-Adapter ruft ihn allein die Verarbeitung der Rolle `process`. Der Vertrag ist Pflicht
   nach Nr. 6 g); ist kein Prozesskern gebunden, hängt er allein an. Wechselt der Adapter, hält die Eindeutigkeit je
   `(definitionId, triggerEventId)` ([`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz)) eine zweite
   Anlage ab. Ein Schreiber kennt den Prozesskern nicht. Namen und Signatur legt die Spezifikation fest.
   - a) **Geltungsbereich:** Allein das Anhängen (`append`) läuft über den Vertrag; im Hexagon — Kern, Anwendungsschicht
     und ihre Driving Adapter — hängt allein `blf-engine` an `OutboxStore` an. Lesen, Zustellen und Löschen bleiben
     bei den Nutzern, die die Spezifikation nennt, darunter der Löschlauf in `open-iam-identity`
     ([`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 d)).
     Persistenz-Adapter, Testkit
     ([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
     Nr. 2) und Komposition sind nicht berührt.
   - b) **Auslösendes Objekt:** `ProcessStarter` erhält das Ereignis, wie es in der Outbox steht — Typ, Umschlag und
     Inhalt, dieselben Bytes wie die Nachricht
     ([`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 2) —, und bestimmt
     das auslösende Objekt, `typeId`, `relationTypeId` und `change` selbst nach Nr. 4 dort. Beide Wege nutzen
     dieselbe Ableitung über dieselben Bytes; der Schreiber übergibt das Objekt nicht
     ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)).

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
| **B — Ein Vertrag zum Schreiben eines Ereignisses (Umsetzung `blf-engine`), der `ProcessStarter` ruft; im Hexagon nennt allein `blf-engine` `OutboxStore` (gewählt)** | Eine Stelle wie beim Audit; kein vergessener Weg; mit einer Importregel prüfbar; die Wahl mit oder ohne Messaging-Adapter fällt an einer Stelle | Ein Vertrag mehr; die heutigen zwei Schreiber stellen um |
| C — `ActivationParticipant` um die Auslösung erweitern | Kein neuer Vertrag | Vermischt Aktivierung und Auslösung; derselbe vergessene Weg wie A |
| D — Anlage nach dem Commit aus der Outbox (`EVENT_PROCESSING`) | Ein Weg mit und ohne Messaging-Adapter | Gegen [`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 7 und [`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3; ein Fenster zwischen Commit und Instanz |

Wie weit die Regel reicht (Nr. 5 a)):

| Option | Pro | Contra |
|---|---|---|
| **A — Allein `append`; Lesen, Zustellen und Löschen bleiben bei ihren Nutzern (gewählt)** | Folgt den Nutzern, die die Spezifikation nennt; kein Zusatz am Vertrag | a-check prüft sie nicht (§Konsequenzen) |
| B — Der ganze Port; der Vertrag erhält das Löschen und reicht es durch | Eine Namensregel auf `OutboxStore` wäre möglich | Der Vertrag führt Schreiben und Löschen; in `blf-engine` bleibt der Zugriff trotzdem offen |
| C — `append` in einen eigenen Persistenz-Port | Eine Namensregel träfe allein den neuen Port | Ändert den Port nach [`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 5 und jeden Persistenz-Adapter für einen Aufrufer |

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
- Negativ, akzeptiert: Das Importverbot für `ProcessStepPort` hält kein Gate. `.a-check.yml` hat kein Muster dafür, und
  `ARCH-NEG-20` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) gehört nicht zu
  den Beispielen des Laufs von `make architecture-fixtures`; ein Driving Adapter, der den Port importiert, bliebe bei
  `make architecture-check` ohne Befund. Grund: Ein Aufruf von außen bewirkt allein, was nach dem Zustand der Instanz
  fällig ist, ein früher oder doppelter Aufruf wirkt nicht
  ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 3 b)), und jeder neue Driving Adapter läuft
  durch das Code-Review. Der Trigger „a-check drückt die Regel aus“ ist mit dem Pin v0.25.0 eingetreten
  (`forbidden_constructs` gilt je Schicht). Ausgang: Die Regel kommt als Zeile in `.a-check.yml` mit Beispiel, ein
  Slice in `open/` trägt sie, und mit dem Beispiel entfällt die Hinnahme; bis dahin hält das Review die Regel.
- Folgepflicht: Der Zuschnitt des Moduls `blf-process-temporal` folgt der Modulmatrix
  ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)).
- Negativ: `ProcessStarter` liest im Commit den Inhalt jedes Ereignisses, auch eines, auf das keine Definition passt.
- Negativ, akzeptiert: Nr. 5 a) hält keine Architekturregel. a-check kennt keine Typen; ein Muster auf `append(` trifft
  jeden Empfänger, etwa `StringBuilder`. Ein Muster auf den Bau eines `OutboxEntry` ginge je Modul, trennt aber in
  `blf-engine` die Umsetzung nicht von anderen Klassen — eine Zone für eine Klasse verbietet
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) —, und eine neue Regel bräuchte ihren Ort in
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 und ein Beispiel über
  die neunzehn von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 hinaus. Grund: Der Test der Anlage
  je Ereignistyp fängt einen Schreiber am Vertrag vorbei; ein neuer Ereignistyp bringt seinen Test mit, das hält das
  Review.
- Folgepflicht (Spezifikation): der Vertrag in
  [`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 samt g) und Schritt l) in
  Nr. 5; `ProcessStarter` mit dem Ereignis statt abgeleiteter Felder; der Nutzerkreis von `append` in
  [`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 5.
- Folgepflicht (Code): Object-Komponente und Zuweisungsschranke hängen über den Vertrag an; `ProcessStarter` bestimmt
  das Objekt aus dem Inhalt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Weder `blf-process` noch Kern noch IAM-Domänenmodule importieren `io.temporal`; es steht nur in `blf-process-temporal` ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) | `make architecture-check` |
| Architekturtest | Die Pakete eines Prozess-Adapters importieren einander nicht (`HEX-03`, `HEX-04`, [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)) | `make architecture-check` |
| Architekturtest (Soll, nicht gebaut) | Kein Driving Adapter außer dem Worker eines Prozess-Adapters importiert `ProcessStepPort` (Fall `ARCH-NEG-20`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)); a-check 0.25.0 drückt sie aus, `.a-check.yml` hat dafür noch kein Muster, der Lauf der Beispiele keines, und Zeile samt Beispiel baut ein Slice in `open/`; bis dahin hält das Review, Negativ akzeptiert (Konsequenzen) | `make architecture-check`, `make architecture-fixtures` |
| Port-Contract-Fixtures | `PRC-CT` je Prozess-Adapter ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 12) | `make contract-test` |
| E2E mit Prozess-Adapter | `PRC-E2E-001` ([`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)) | `make e2e-distributed` |
| Konformitätstest | Dieselben Fixtures liefern mit der eigenen Ausführung und mit dem Temporal-Adapter denselben Instanzstatus und dieselben Endzustände ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture), [`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make conformance-check` |
| E2E | `E2E-004` und `E2E-005`: Statusübergänge und Wiederanlauf ohne verlorene oder doppelte Wirkung in beiden Kompositionen des Nachweises ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Test der Anlage je Ereignistyp | Je Typ nach [`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 4, den ein Modul schreibt: Mit passender Definition entsteht im selben Commit eine Instanz, deren Objekt die Spalte „Objekt“ aus der Nachricht ist; zuerst `RoleAssignmentChanged.v1` (Nr. 5) | `make test` |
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
  ausdrücken lassen und eine Erweiterung der geschlossenen Menge erfordern;
- ein Ereignis ohne Instanz bleibt, obwohl eine wirksame Definition passt, oder zwei Kompositionen für dasselbe
  Ereignis Instanzen mit verschiedenem Objekt anlegen (Messgröße: je ein Fall, Nr. 5);
- a-check Typen auflöst oder die Regelmenge einen Ort für die Nutzer eines internen Vertrags bekommt — dann wird die
  Regel nach Nr. 5 a) eine Architekturregel;
- ein Driving Adapter außer dem Worker eines Prozess-Adapters `ProcessStepPort` importiert und das Review es übersehen
  hat (Messgröße: ein Fall); dann prüft diese ADR, ob die Hinnahme bleibt;
- die Zeile zum Importverbot für `ProcessStepPort` in `.a-check.yml` liegt vor und trifft legitimen Code (Messgröße: ein
  Fall); dann prüft diese ADR den Schnitt der Regel. Der frühere Trigger „a-check drückt das Importverbot aus“ ist mit
  dem Pin v0.25.0 eingetreten: Die Regel kommt als Zeile mit Beispiel, und die Hinnahme entfällt mit dem Beispiel.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-12-02 | Ergänzt, weiter Proposed: Anlage der Instanz an einer Stelle (Nr. 5) | — |
| 2026-12-02 | Nr. 5 nach Durchsicht in getrenntem Kontext, weiter Proposed: Regel allein für `append`, auslösendes Objekt aus dem Ereignis, Grenze der Fitness Function, Trigger | Review-Report [`2026-12-02-adr-0021-0060-ergaenzung.md`](../../reviews/2026-12-02-adr-0021-0060-ergaenzung.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Fitness-Zeile zum Importverbot für `ProcessStepPort` als Soll (nicht gebaut) und als akzeptiertes Negativ mit Warum und Trigger, `ARCH-NEG-20` hat kein Beispiel im Lauf; die Ausnahme „außer dem Worker in `blf-process`“ entfällt in Nr. 2 und in der Zeile, weil dieser Worker `ProcessStepPort` nicht ruft, sondern die Arbeit über `BackgroundWorkPort` auslöst | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Der Trigger „a-check drückt das Importverbot für `ProcessStepPort` aus“ ist mit dem Pin v0.25.0 eingetreten, Ausgang ist die Regel als Zeile mit Beispiel, bis dahin hält das Review; der neue Trigger nennt eine Zeile, die legitimen Code trifft | Review-Report [`2026-12-02-adr-paket-adapter.md`](../../reviews/2026-12-02-adr-paket-adapter.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
