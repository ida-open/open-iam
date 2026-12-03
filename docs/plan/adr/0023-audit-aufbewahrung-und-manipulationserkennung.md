# ADR-0023: Audit-Aufbewahrung und Manipulationserkennung

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Schärft:** [`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation),
[`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-191`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-192`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-193`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-207`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-223`](../../../spec/specification.md#3-defaults-und-konstanten),
[`ARC-056`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-458`](../../../spec/specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-481`](../../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse),
[`SPEC-482`](../../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits)

## Kontext

[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) verlangt append-only erfasste
Audit-Ereignisse mit mindestens 12 Monaten im Online-Speicher und danach im Archiv bis zum Ablauf der regulatorischen
Frist;
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
verlangt, dass eine Manipulation am Audit-Speicher erkennbar ist, eine verfahrensgemäße Entfernung die Prüfung der
übrigen Ereignisse aber besteht. Der Anwendungspfad lehnt Änderung und Löschung ab
([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)); zu lösen ist, wie ein Eingriff am Speicher
selbst auffällt, etwa durch einen Administrator der Datenhaltung, und wie die Entfernung nach der Frist die
Nachweiskette nicht bricht.

Entscheidungsdruck: Datenbankrechte allein verhindern keinen Eingriff eines privilegierten Betreibers. Die Lösung muss
ohne Netzdienst laufen, weil die Kernfunktionen in einem JVM-Prozess aufrufbar bleiben und
fehlende verteilte Infrastruktur sie nicht scheitern lassen darf
([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)). Und sie darf den
Schreibdurchsatz nicht unter die Zielwerte drücken ([`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)), denn nach
[ADR-0006](0006-transaktionale-outbox.md) entsteht das Audit-Ereignis in der Transaktion der Mutation.

## Entscheidung

Wir wählen **eine Hash-Kette je Mandant mit Prüfpunkten, die mit einem Signaturschlüssel des Mandanten nach einem
Laufzeit-Signaturverfahren signiert sind** ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)).

1. Jeder Mandant führt genau eine Kette mit eigener Wurzel, abgeleitet aus der Mandantenkennung; Ereignis und
   Kettenglied entstehen in der Transaktion der Mutation ([ADR-0006](0006-transaktionale-outbox.md)) in der gemeinsamen
   transaktionalen Datenbank der Installation, und das Anfügen ist deren letzter Schritt. Alle Dienste einer
   Installation, auch einer auf mehrere Services aufgeteilten, schreiben in diese eine Datenbank; ohne sie gäbe es keine
   gemeinsame Sperre und keine Commit-Reihenfolge der Kette eines Mandanten. Schreiber verschiedener Mandanten
   serialisieren sich nicht. Daneben führt die Installation eine eigene Kette, die keinem Mandanten gehört, für die
   Ereignisse der Installation ([`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation)), darunter
   die zu ihrem Berechtigungsmodell, zu ihrer Allowlist, zu abgewiesener Mandantenverwaltung ohne vorhandenen Mandanten
   und zur abgeschalteten Ablage
   ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)), mit eigenen Schlüsseln, die
   der Betreiber verantwortet, und denselben Regeln für Aufbewahrung, Prüfpunkte, Prüfung und Restore
   ([ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
   [`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation)).
2. Ein Prüfpunkt signiert den Kettenkopf und den Anker der Entfernung der Kette eines Mandanten. Er entsteht je Mandant
   mindestens täglich (Abstand höchstens
   24 h, [`SPEC-193`](../../../spec/specification.md#3-defaults-und-konstanten)), bei jedem Lauf des
   Aufbewahrungsverfahrens und nach einem Restore, damit das Verfahren Ereignisse legitim entfernen kann, ohne die Kette
   der verbleibenden Ereignisse zu brechen; jede andere Entfernung hat keinen Prüfpunkt und fällt auf.
3. Die Signatur folgt einem eigenen Laufzeit-Verfahren mit einem Schlüssel des Mandanten und Prüfung ohne Netz
   ([`SPEC-207`](../../../spec/specification.md#3-defaults-und-konstanten)), nicht dem Verfahren der Release-Signatur:
   Dessen Vertrauensanker ist die Identität des Build-Workflows
   ([`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten)), und es hängt an einem externen Dienst, den
   eine Installation ohne Netzdienst nicht voraussetzen darf.
4. Der Signaturschlüssel gehört genau einem Mandanten, wie Kette, Prüfpunkte, Schlüsselsatz und Tresor der
   Pseudonymisierung ([ADR-0027](0027-pseudonymisierung-im-framework.md)). Prüfpunkte und ihre Prüfung, einschließlich
   des Verifikationsschlüssels oder Zertifikats, sind je Mandant getrennt; ein Prüfpunkt, der mit dem Schlüssel eines
   anderen Mandanten signiert ist, besteht die Prüfung nicht. Die Schlüssel liegen außerhalb der Audit-Datenhaltung und
   außerhalb des Frameworks, je Mandant getrennt geführt. Den Bestand führt allein der Pflichtport `AuditKeyProvider`,
   der auch signiert; das Framework speichert keinen Schlüssel, der Prüfpunkt führt allein dessen Kennung
   ([`SPEC-458`](../../../spec/specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte)).
5. Beim Löschen eines Mandanten
   ([`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)) endet die Kette nicht mit dem Mandanten:
   Seine Audit-Ereignisse und Prüfpunkte bleiben bis zum Ablauf ihrer Aufbewahrung, und das Aufbewahrungsverfahren
   setzt dafür weiterhin Prüfpunkte. Sein Signaturschlüssel und sein Verifikationsschlüssel werden deshalb nicht vor
   Ablauf der Audit-Aufbewahrung seiner Ereignisse vernichtet; die Schlüssel der Pseudonymisierung (`MAC`, `VAULT`)
   werden dagegen vernichtet und sein Tresor entfernt, bevor er als gelöscht gilt
   ([ADR-0027](0027-pseudonymisierung-im-framework.md)). Entfernt das Aufbewahrungsverfahren zuletzt die ganze Kette
   eines gelöschten Mandanten, erfasst dieselbe Transaktion das im Audit der Installation, weil sonst nichts mehr
   belegte, dass und wann entfernt wurde ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)).
   Welcher Schlüssel wann vernichtet wird, legt die Spezifikation fest
   ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)).
6. Ereignisse und Prüfpunkte liegen in derselben Datenhaltung und werden gemeinsam gesichert und wiederhergestellt; ein
   Restore, den der Betreiber bei der Initialisierung angibt
   ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)), ist für jeden Mandanten ein erfasstes
   Ereignis seiner Kette, das die Lücke ausweist, sodass die Prüfung sie von Manipulation unterscheidet; ohne die Angabe
   wird keine Lücke erfasst. Nennt der Betreiber die letzte bekannte Prüfpunktnummer nicht, vergibt das Framework die
   neue Nummer aus dem Zeitpunkt der Wiederherstellung oberhalb jeder verlorenen, sodass die Lücke beschränkt bleibt
   ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)).
   Ein getrennter Ablageort der Prüfpunkte würde nach einem Restore auf Prüfpunkte zeigen, deren Kopf es nicht mehr
   gibt.
7. Das Zeitfenster zwischen dem jüngsten Prüfpunkt und der Prüfung ist in `THR-003` als nicht erkannt ausgewiesen
   ([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)); das Intervall ist konfigurierbar,
   aber nicht über 24 h
   ([`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität):
   mindestens täglich).
8. Audit-Ereignisse tragen nur Kennungen und keine Klartext-Personendaten
   ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Gegenstand eines
   Ereignisses kann auch ein Attribut eines Typs sein, etwa bei der Gleichheitsauswahl über ein pseudonymisiertes
   Attribut ([ADR-0027](0027-pseudonymisierung-im-framework.md)).
9. Gelesen wird die Kette eines Mandanten über den Driving Port `AuditQueryPort` mit der mandantenweiten Berechtigung
   `audit.read`, Online-Speicher und Archiv in der Reihenfolge der Kette. Leserechte an den genannten Objekten prüft er
   nicht, weil ein Ereignis nur Kennungen und codierte Angaben trägt; Gründe und Daten des Lebenszyklus gibt er allein
   mit dem Leserecht am jeweiligen Attribut aus und weist einen gekürzten Eintrag aus. Das Audit der Installation liest
   kein Driving Port ([`SPEC-481`](../../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse)).
10. Geprüft und aufbewahrt wird allein auf Eingaben ohne Sicherheitskontext: `AuditVerifier` und `AuditRetention` ruft
    der Betreiber, und wer aufruft, prüft das Framework nicht. Das Framework plant keinen Lauf des
    Aufbewahrungsverfahrens; die Prüfpunkte im Abstand erzeugt ein Worker. Die Prüfung läuft außerdem nach jedem Lauf
    des Verfahrens und nach einem angegebenen Restore
    ([`SPEC-482`](../../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits)).
11. Ein Befund nach einem Restore blockiert die Initialisierung nicht: Er steht im Bericht der Initialisierung, und zu
    einer Manipulation und zu einer nicht ausgeführten Prüfung entsteht ein Logeintrag der Stufe `ERROR`; auswerten
    müssen ihn Anwendung bzw. Betreiber
    ([`SPEC-482`](../../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) Nr. 5).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Datenbankrechte und Trigger, die `UPDATE` und `DELETE` verweigern | Einfach, ohne zusätzliche Daten, in jeder Datenhaltung vorhanden | Ein privilegierter Betreiber umgeht Rechte und Trigger; eine Manipulation bleibt unbemerkt, die Erkennbarkeit aus [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ist nicht erfüllt |
| **B — Hash-Kette je Mandant, Prüfpunkte mit Signaturschlüssel des Mandanten** | Erkennt Änderung, Entfernung und Einfügung; läuft in jeder Komposition ohne Netzdienst; ein Prüfpunkt je Aufbewahrungslauf hält die Kette der verbleibenden Ereignisse prüfbar; Mandanten blockieren einander beim Anfügen nicht; Kette, Prüfpunkte, Prüfung und Schlüssel gehören genau einem Mandanten, die Kompromittierung eines Schlüssels trifft nur dessen Mandanten, und der Schlüsselsatz eines Mandanten lässt sich unabhängig von den übrigen vernichten | Das Anfügen sperrt den Kettenkopf des Mandanten bis zum Commit (einschließlich der Commit-Latenz) und serialisiert dessen Schreiber; ein Eingriff nach dem jüngsten Prüfpunkt bleibt bis zum nächsten unerkannt; die Schlüsselverwaltung führt einen Signaturschlüssel je Mandant, und jeder neue Mandant verlangt Besetzung, Rotation und Widerruf seines Schlüssels |
| C — Hash-Ketten je Partition (etwa je Aggregat oder Batch) mit einem Prüfpunkt über die Köpfe | Appends verschiedener Partitionen laufen ohne gemeinsame Sperre, der Durchsatz skaliert mit der Zahl der Partitionen | Die Reihenfolge ist nur je Partition prüfbar; eine ganze Partitionskette kann unbemerkt fehlen, wenn der Prüfpunkt die Menge der Köpfe nicht vollständig bindet; Aufbewahrungslauf und Prüfung werden aufwendiger; die Partitionierung ist eine zusätzliche Festlegung |
| D — Unveränderlicher Objektspeicher (WORM, etwa Objektsperre) als Archiv | Verhindert Änderung auf Speicherebene, auch für Betreiber | Schützt nur das Archiv, nicht die 12 Monate im Online-Speicher; bindet an ein Speicherprodukt und verlangt ohne verteilte Infrastruktur einen zusätzlichen Dienst ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); die Entfernung nach der Frist ist an die Sperrfrist des Produkts gebunden |
| E — Externer Transparency-Log-Dienst | Starke Nachweiskraft durch einen Dritten | Netzabhängigkeit für jede Installation, auch ohne verteilte Infrastruktur ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); zusätzlicher Dienst im Betrieb; Prüfpunkte verlassen die Installation |
| F — Hash-Kette je Mandant, Prüfpunkte mit einem gemeinsamen Signaturschlüssel der Installation | Eine Schlüsselverwaltung für alle Mandanten; ein neuer Mandant braucht keinen Schlüssel | Der Schlüssel gehört keinem Mandanten: Seine Kompromittierung trifft die Prüfpunkte aller Mandanten, und er lässt sich beim Löschen eines Mandanten nicht vernichten, ohne die Prüfung der übrigen zu brechen; der Mandant ist an der Schlüsselhaltung nicht getrennt |

Zum Schlüsselbestand der Prüfpunkte:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein Port führt den Bestand und signiert (gewählt)** | Der private Schlüssel gelangt nie in das Framework; ein Schlüsseldienst oder Hardwaremodul passt dahinter | Ein weiterer Pflichtport jeder Komposition |
| B — Der Port gibt das Schlüsselmaterial heraus, das Framework signiert | Schmalerer Port | Private Schlüssel lägen im Speicher des Frameworks; Hardwaremodule wären ausgeschlossen |
| C — Das Framework verwaltet die Schlüssel in der Datenhaltung | Nichts zusätzlich anzubinden | Wer die Datenhaltung beherrscht, signierte neu; die Erkennbarkeit entfiele |

## Konsequenzen

- Positiv: Eine Manipulation am Speicher wird erkennbar, ohne das Framework an einen Dienst zu binden; die
  Prüfung ist ein lokaler Lauf über Kette und Prüfpunkte.
- Positiv: Die Entfernung nach der regulatorischen Frist bleibt nachvollziehbar und prüfbar, weil das Verfahren einen
  signierten Prüfpunkt mit dem Anker setzt.
- Negativ: Wer `audit.read` hat, erfährt Kennungen, Aktionen und Principals auch zu Objekten, die er nicht lesen darf,
  und das Audit weist nicht aus, wer gelesen hat.
- Negativ: Ohne Aufruf des Betreibers wird nichts archiviert und nichts entfernt, und eine Installation, die den
  Auslöser nicht absichert, überlässt Prüfung und Entfernung jedem, der ihn erreicht.
- Negativ: Alle Schreiber eines Mandanten serialisieren an dessen Kettenkopf: Mutationen,
  Recalculation-Rückschreibungen, `PROVISIONING_RESULT` und `PROVISIONING_DECISION`, Aufbewahrungsläufe, Prüfpunkte und
  Restore
  ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)
  Nr. 1). Die Sperre dauert bis zum Commit; die Obergrenze der Append-Rate je Mandant ist der Kehrwert der
  Dauer der Sperre, also der Commit-Latenz und der Anweisungen unter ihr. Gemessen
  ([Belege](belege/0023/README.md)): Auf einem Speicher mit 4,9 ms je Schreibvorgang liegen die Appends eines Mandanten
  bei rund 120 bis 250 je Sekunde (Prototyp aus reinem SQL, vorläufig). Mit dem Code des Frameworks, Audit-Kette aktiv,
  auf einem Speicher mit einem Commit von 0,6 ms im Median hielt der Auftrag bei Verbindungen aus einem Vorrat die
  Sperre im Mittel 1,04 bis 1,14 ms; das ergibt eine Obergrenze von rund 880 bis 960 Zurückschreibungen je Sekunde. Mit
  einer Verbindung je Transaktion lag die Sperre im Median bei 1,94 ms (Anteil seriell 20 % bei zwei Replikaten); daraus
  gerechnet, im Bericht nicht ausgewiesen, sind es rund 2,1 ms im Mittel und eine Obergrenze von rund 470 je Sekunde.
  Diese Messung läuft ohne Prüfpunkte und Signaturen, ohne Rechtezähler und ohne Prüfung auf eigene Vorteile, auf einem
  anderen Rechner als dem Runner nach
  [`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten); mit dem Code des Frameworks ist ein
  langsamerer Speicher nicht gemessen. Das Lastprofil von
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) liegt mit rund zehn Mutationen je Sekunde plus den
  Ausgängen der Provisionierung darunter; der engere Fall ist die Skalierungsmessung von
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): 10.000 Recalculation-Jobs
  erzeugen je ein Ereignis, und die serielle Append-Zeit verkürzt kein zusätzlicher Worker. Die Quote von
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) hielt in der Messung mit dem
  Code des Frameworks für parallelisierbare Aufträge (1,91 mit Vorrat, 2,04 mit einer Verbindung je Transaktion, je bei
  zwei Replikaten); die Kette band dabei nicht, das Warten am Kettenkopf lag im Median bei 0,09 ms mit Vorrat und bei
  0,29 ms mit einer Verbindung je Transaktion. Die Lastmessung mit aktiver Kette
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) weist
  den Einfluss aus.
- Negativ: Zwischen zwei Prüfpunkten ist ein Eingriff erst mit dem nächsten nachweisbar; das Intervall ist
  konfigurierbar bis höchstens 24 h.
- Positiv: Die Kompromittierung eines Signaturschlüssels betrifft nur die Prüfpunkte seines Mandanten, und der Schlüssel
  eines gelöschten Mandanten bleibt für die Prüfung seiner aufbewahrten Ereignisse erhalten, ohne die übrigen Mandanten
  zu berühren.
- Negativ: Die Erkennbarkeit gilt nur, wenn Signaturschlüssel und Prüfpunkt-Verifikation dem Datenhaltungs-Administrator
  entzogen sind; wer Datenhaltung, Schlüssel und Verifikation zugleich beherrscht, etwa der Betreiber einer
  Installation ohne getrennte Schlüsselverwaltung, kann Kette und Prüfpunkte neu berechnen und signieren, und
  die Erkennbarkeit entfällt. Das Löschen des jüngsten Prüfpunkts samt der Ereignisse danach fällt nur auf, wenn die
  Prüfung `lastKnownSequence` aus der Telemetrie kennt. Beides steht in `THR-003`.
- Negativ: Die Schlüsselhaltung wächst mit der Zahl der Mandanten: Jeder Mandant braucht einen Signaturschlüssel, bevor
  sein erster Prüfpunkt entsteht, und ein gelöschter Mandant hält seine Schlüssel bis zum Ablauf der Aufbewahrung seiner
  Ereignisse, nach dem Löschen seiner Daten also noch weiter.
- Negativ: Dass schreibende Anwendungsfälle allein `AuditLog` nutzen und allein das Aufbewahrungsverfahren archiviert
  und entfernt, weist `architecture-check` nicht ab. `.a-check.yml` führt zu `AuditLog` und `AuditChainStore` allein die
  Zeile, die ihre Schnittstellen auf die Port-Module beschränkt, keine, die ihre Nutzung beschränkt. a-check 0.25.0
  drückt die Regel als Zeile unter `constructs` mit Zonen aus; ein Beispiel läuft noch nicht
  ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3). Der Trigger „a-check drückt die
  Regel aus“ ist mit dem Pin v0.25.0 eingetreten. Ausgang: Die Regel kommt als Zeile in `.a-check.yml` mit Beispiel
  nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1, ein Slice in `open/` trägt sie,
  und mit dem Beispiel entfällt die Hinnahme; bis dahin hält das Review die Regel. Was das Review dabei auffängt, trägt
  je Hälfte verschieden: `AuditLog` führt nur `append`
  ([`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 7), ein schreibender
  Anwendungsfall ändert und entfernt über ihn nichts. `AuditChainStore` (`remove`, `removeCheckpoints`,
  `saveCheckpoint`) hat diese Grenze nicht: Eine Entfernung außerhalb des Verfahrens hat keinen Prüfpunkt und fällt in
  der Prüfung auf, soweit sie vor dem jüngsten Prüfpunkt liegt (Nr. 2, `SEC-13`;
  [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  b)). Im Fenster nach dem jüngsten Prüfpunkt und beim Löschen des jüngsten Prüfpunkts ohne `lastKnownSequence` fällt
  sie nicht auf (Nr. 7, `THR-003`), und `SEC-13` prüft die Prüfung, keinen Betrieb. Dort hält allein das Review die
  Regel; ein übersehener Aufruf bräche append-only
  ([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a)) ohne Meldung. Verhindert
  wird beides nicht. Träger: Der Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Regel als Zeile unter „Regel,
  die kein Gate hält“. Trigger: ein Verstoß, den das Review übersehen hat (Messgröße: ein Fall), oder die Zeile in
  `.a-check.yml` liegt vor und trifft legitimen Code (Messgröße: ein Fall); dann prüft diese ADR den Schnitt der Regel.
- Folgepflicht: Der Schlüssel gehört einem Mandanten und liegt außerhalb des Frameworks und der Audit-Datenhaltung;
  Besetzung, Rotation, Widerruf und Kompromittierungsmeldung verantwortet der Betreiber der Installation, nicht der
  Security Owner des Repositories ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 6).
  Er vernichtet den Signaturschlüssel und den Verifikationsschlüssel eines gelöschten Mandanten nicht vor Ablauf der
  Aufbewahrung von dessen Ereignissen.
- Folgepflicht: Die Anwenderdokumentation nennt als Pflicht des Betreibers, die Auslöser von Prüfung und Aufbewahrung
  abzusichern und das Verfahren regelmäßig aufzurufen
  ([`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung)).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ein kompromittierter Signaturschlüssel eines Mandanten erlaubt im Fenster ab `compromisedFrom`, in dessen Kette unerkannt einzugreifen (`THR-003`) | `ARC-056` | Die Wirkung bleibt auf diesen Mandanten begrenzt, und die Kompromittierungsmeldung benennt das Fenster | eine Anforderung die Erkennung auch bei kompromittiertem Schlüssel verlangt |
| Das Löschen des jüngsten Prüfpunkts samt der Ereignisse danach fällt nicht auf, solange die Prüfung `lastKnownSequence` nicht aus der Telemetrie des Betreibers kennt (`THR-003`) | `ARC-056` | Die Nummer muss von außerhalb der Datenhaltung kommen: Ereignisse und Prüfpunkte liegen in derselben Datenhaltung (Nr. 6), die der Eingriff trifft. Die Prüfung nimmt sie als Eingabe, und mit ihr meldet sie `CHECKPOINT_NEWEST_MISSING` ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 4) | eine Anforderung die Erkennung ohne Angabe des Betreibers verlangt, oder ein Löschen bleibt unerkannt, weil die Angabe fehlte (Messgröße: ein Fall) |
| Wer Datenhaltung, Signaturschlüssel und Verifikation eines Mandanten zugleich beherrscht, etwa der Betreiber einer Installation ohne getrennte Schlüsselverwaltung, berechnet dessen Kette und Prüfpunkte neu und signiert sie (`THR-003`) | `ARC-056` | Die Erkennbarkeit gilt nur, wenn Schlüssel und Verifikation dem Administrator der Datenhaltung entzogen sind (Nr. 4); diese Trennung führt der Betreiber. Die Wirkung reicht so weit wie seine Schlüssel: Je Mandant getrennt geführt, trifft sie allein den Mandanten, dessen Schlüssel er beherrscht ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 7); beherrscht er die Schlüssel aller Mandanten, wie der Betreiber ohne getrennte Schlüsselverwaltung, entfällt die Erkennbarkeit für alle zugleich. Tragbar, weil [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) die Erkennung nicht gegen eine Partei verlangt, die Daten und Schlüssel zugleich beherrscht | eine Anforderung die Erkennung auch gegen einen Betreiber verlangt, der beides beherrscht (dann Option E bewerten), oder ein solcher Eingriff wird festgestellt (Messgröße: ein Fall) |
| Wer `audit.read` hat, schließt aus dem Code einer Abweisung und aus `lifecycle.trigger` auf Grund und Daten, die ihm als Felder verborgen sind | `ARC-056` | `audit.read` ist ein mandantenweites Recht, das die Policy ausdrücklich zuteilt; ohne Code und Auslöser ließe sich ein Ereignis nicht nachvollziehen | eine Anforderung den Grund auch vor Lesern des Audits verbirgt |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest mit a-check nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Soll, nicht gebaut) | Schreibende Anwendungsfälle können allein anfügen (`AuditLog`); Archivieren und Entfernen nutzt allein das Aufbewahrungsverfahren (`AuditChainStore`, [`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)) ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)); a-check 0.25.0 drückt sie aus, `.a-check.yml` führt dazu noch keine Zeile und es läuft kein Beispiel, bis dahin hält das Review die Regel (Konsequenzen) | `make architecture-check` |
| Security-Negativtest | `SEC-13`: Änderung und Löschung über den Anwendungspfad abgelehnt; ein geänderter, entfernter oder eingefügter Eintrag, ein gefälschter oder fehlender Prüfpunkt und eine `sequence`-Lücke ohne Ausweis werden gemeldet, ein Restore wird als ausgewiesene Lücke von Manipulation unterschieden; ein mit dem Schlüssel eines anderen Mandanten signierter Prüfpunkt wird gemeldet; nach dem Aufbewahrungsverfahren besteht die Prüfung, auch für die Kette eines gelöschten Mandanten bis zum Ablauf ihrer Aufbewahrung ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| E2E | `E2E-028`: Befunde nach einem Restore im Bericht der Initialisierung, ohne dass sie scheitert ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)); `LIB-E2E-005`: Lesen mit und ohne `audit.read` ([`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle)) | `make e2e-embedded`, `make e2e-distributed`, `make library-first-e2e` |
| Konfigurationsprüfung | Der Abstand der Prüfpunkte ist höchstens 24 h; der Wert wird sonst mit `AUDIT_CONFIGURATION_INVALID` abgewiesen ([`SPEC-193`](../../../spec/specification.md#3-defaults-und-konstanten)) | `make test` |
| Lastmessung | Die Zielwerte von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) und [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) gelten mit aktiver Kette ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) | `make performance-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `SEC-13` einen Eingriff am Speicher nicht meldet oder die Kette nach einem Lauf des Aufbewahrungsverfahrens nicht mehr
  prüfbar ist;
- die Lastmessung mit aktiver Kette
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) einen
  Zielwert von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder die Mindest-Beschleunigung von
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlt und der Anteil der
  Sperrwartezeit am Kettenkopf der größte Anteil der Schreibzeit ist (dann Option C bewerten);
- die regulatorische Frist eines Auftraggebers einen Speicher mit Sperrfrist (WORM) verlangt;
- eine Anforderung Filter, das Lesen des Audits der Installation durch Principals, ein Audit des Lesens oder das
  Anhalten des Betriebs bei einem Befund verlangt;
- eine Anforderung verlangt, dass das Framework Prüfung oder Aufbewahrung selbst plant oder den Aufruf von
  `AuditVerifier` und `AuditRetention` berechtigt (Nr. 10), oder ein Auslöser, den der Betreiber nicht abgesichert hat,
  wird missbraucht (Messgröße: ein Fall);
- das Review übersieht einen Verstoß gegen die Regel zu `AuditLog` und `AuditChainStore` (Messgröße: ein Fall), oder
  die Zeile dazu in `.a-check.yml` liegt vor und trifft legitimen Code (Messgröße: ein Fall); dann prüft diese ADR den
  Schnitt der Regel. Der frühere Trigger „a-check drückt die Regel aus“ ist mit dem Pin v0.25.0 eingetreten: Die Regel
  kommt als Zeile mit Beispiel nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1;
- die Prüfung der Kette eines gelöschten Mandanten vor Ablauf der Aufbewahrung seiner Ereignisse scheitert, weil sein
  Signatur- oder Verifikationsschlüssel nicht mehr verfügbar ist;
- ein Betreiber ausweist, dass die Schlüsselhaltung je Mandant bei der Zahl seiner Mandanten nicht betreibbar ist (dann
  Option F bewerten);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Belege

[`belege/0023/`](belege/0023/README.md): vier Messungen, je mit Messbericht: die Serialisierung der Appends am
Kettenkopf mit reinem SQL (vorläufig), zwei Wegwerf-Prototypen in Kotlin (Neuberechnung mit einem und zwei Workern;
Latenzen im Lastprofil mit 1.000.000 Objekten) und die Skalierung der Neuberechnung mit dem Code des Frameworks,
Audit-Kette aktiv. Die Entscheidung stützt sich nicht darauf; die Messungen weisen aus, was die Serialisierung am
Kettenkopf kostet, und bilden den Stand der Zahlen unter Konsequenzen. Die Zusagen von
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) und
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) misst die Lastmessung nach
[`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Konsequenzen und Belege auf den Messstand gebracht (rund 880 bis 960 Zurückschreibungen je Sekunde mit dem Code des Frameworks, 120 bis 250 Appends je Sekunde im Prototyp); Zeilen zu `lastKnownSequence` und zum Betreiber mit Datenhaltung und Schlüssel unter den hingenommenen Bedrohungen; Trigger zu Nr. 10; die Regel zu `AuditLog` und `AuditChainStore` als Soll und akzeptiertes Negativ nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 mit Trigger | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Der Trigger „a-check drückt die Regel aus“ zu `AuditLog` und `AuditChainStore` ist mit dem Pin v0.25.0 eingetreten, Ausgang ist die Regel als Zeile mit Beispiel, bis dahin hält das Review; das Warum der Hinnahme trennt `AuditLog` und `AuditChainStore`; die Zeile zum Betreiber ohne getrennte Schlüsselverwaltung nennt die Wirkung auf alle Mandanten; die Messwerte zur Sperre nennen Vorrat und Verbindung je Transaktion; der Träger im Reviewer-Skill ist nicht mehr künftig | Review-Report [`2026-12-02-adr-paket-sicherheit.md`](../../reviews/2026-12-02-adr-paket-sicherheit.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
