# ADR-0046: Auslösende Personen über Verarbeitungsschritte und Befehle von Prozessen

**Status:** Accepted, teils abgelöst durch
[ADR-0208](0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) (allein die Konsequenz, dass nach
einer abgewiesenen Wirkung eine spätere Einschränkung unterbleibt)

**Datum:** 2026-12-02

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
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)

**Schärft:** [`ARC-004`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-086`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-087`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-005`](../../../spec/specification.md#spec-005--prozessdefinition),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-406`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-418`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-419`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-420`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities),
[`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)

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
2. **Erzwungen beim Schreiben.** Ein ungültiges `CauseSet` lässt sich nicht bilden; Outbox- und Auftragsspeicher nehmen
   allein diesen Typ an ([ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)). Fehlt bei einem Entzug oder
   zeitgesteuerten Übergang die Angabe, wirkt er trotzdem; `unknown` bleibt haften, wird auditiert und gezählt, und
   daraus entsteht kein Vorteil.
3. **Wirkung.** Die Urheber zählen wie Handelnde für Selbstausschluss, Vier-Augen-Regeln und die Prüfung auf eigene
   Vorteile ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)). Ausnahmen sind an den Eintrag gebunden (`onlyBy`) bzw.
   halten eine tatsächlich bestandene Prüfung fest (`checked`) bzw. die Ausnahme der Zustimmenden bei einem Zugriff
   ([ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md), `exemptAt`) und wandern mit jeder
   Weitergabe.
4. **Befehle eines Prozesses.** Ein Prozess wirkt allein über eine abschließende Menge von Befehlen mit eigenen
   Handlern in Objektkomponente und IAM-Modulen; der Kern kennt von IAM nur Namen und Feldwerte. Eine Activity erhält
   `ProcessCommands` nur für die Dauer ihres Schritts. Driving Ports weisen ändernde Aufrufe aus ihrem
   Ausführungskontext ab, und Module von Activities importieren keine Driving Ports. Grundlage der Wirkung ist die
   Freigabe des Regelpakets durch zwei Personen; für ein geschütztes Merkmal an einem bestehenden Objekt fragt das
   Framework zusätzlich die Policy nach der ausdrücklichen Erlaubnis für diesen Prozess. Die Befehle zum Anlegen und
   Ändern eines Objekts nennen dessen Typ, sodass die Übergabe eines Pakets die Namen und Typen der Attribute prüft;
   gehört das geänderte Objekt bei der Ausführung nicht zum Typ, gilt es als nicht vorhanden
   ([`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 1 a)).
5. **Aufbewahrung versandter Ereignisse.** Nach dem bestätigten Versand bleiben von der Zeile Kennung, Zeitpunkt des
   Entstehens, Urheber und Prüfwert der Nachricht ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)) ohne
   Nutzinhalt eine je Installation konfigurierbare Frist
   ([`SPEC-418`](../../../spec/specification.md#3-defaults-und-konstanten)). Danach wird das Ereignis, auch ein noch
   nicht verarbeitetes, ohne Wirkung abgewiesen und gezählt, und die Zeile wird entfernt
   ([`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3).
6. **Ereignisse eines Prozesses.** Die Ereignistypen sind je Installation geschlossen: die des Frameworks und die, die
   die Anwendung im Code deklariert; ein Prozess erzeugt allein deklarierte. Eine Definition beginnt keine Instanz für
   ein Ereignis, das vor der Aktivierung entstand, seit der sie ununterbrochen wirkt, verglichen am `occurredAt` der
   Zeile der Outbox ([`SPEC-005`](../../../spec/specification.md#spec-005--prozessdefinition)). So bleibt eine erneute
   oder verspätete Zustellung ohne neue Wirkung, gleich aus welchem Anlass.
7. **Schritte einer Definition.** Schritte bilden eine Liste, Sprünge führen nur vorwärts, und verzweigt wird allein
   danach, ob eine Regel zutraf. Fehlt der Wert eines genannten Befehlsfelds oder Parameters, scheitert der Schritt ohne
   Wirkung. Erwartete Ereignisse werden an der Instanz vorgemerkt, auch bevor sie den Schritt erreicht. Activities sind
   im Code registriert, liefern kein Ergebnis, und weder Parameter noch Werte werden gespeichert
   ([`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)).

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

Zum Typ der Objektbefehle:

| Option | Pro | Contra |
|---|---|---|
| **A — Der Befehl nennt den Typ (gewählt)** | Attribute werden bei der Übergabe geprüft, nicht erst bei der Ausführung | Eine Definition kann ein Attribut nicht über Typen hinweg ändern |
| B — Der Typ folgt bei der Ausführung aus dem Objekt | Kürzere Definition | Ein Fehler im Namen oder Typ eines Attributs fiele erst in einer laufenden Instanz auf |

Zum Warten auf ein Ereignis, das vor der wartenden Instanz verarbeitet wird
([`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr.
6):

| Option | Pro | Contra |
|---|---|---|
| **A — Jedes verarbeitete Ereignis festhalten und bei Anlage der Instanz vormerken, ab dem Entstehen des auslösenden (gewählt)** | Weder die Folge der Zustellung noch eine zwischenzeitliche Aktivierung ändert, ob ein Ereignis zählt; ein früheres erfüllt keinen Schritt | Ein weiterer Bestand mit Urhebern je Ereignis für die Dauer der Aufbewahrungsfrist und eine Sperre je Korrelationskennung; bei abweichenden Uhren ist die Einordnung nahe dem auslösenden nicht sicher |
| B — Die Parität für wartende Prozesse begrenzen | Kein Bestand | Das fachliche Ergebnis hinge an der Zustellfolge |
| C — Jedes Ereignis derselben Korrelationskennung zählen, auch ein früheres | Unabhängig von Uhren | Ein vorab erzeugtes Ereignis erfüllte den Warteschritt einer späteren Instanz |
| D — Allein Ereignisse festhalten, auf die eine aktive Definition wartet | Kleinerer Bestand | Wird der Warteschritt erst nach der Verarbeitung aktiviert, fehlt das Ereignis, je nach Zustellfolge |

Zur Aufbewahrung der Urheber versandter Ereignisse:

| Option | Pro | Contra |
|---|---|---|
| A — Feste Frist ab dem Versand, geprüft bei der Verarbeitung (**gewählt**) | Personendaten wachsen nicht unbegrenzt; die Wirkung hängt nicht davon ab, wann entfernt wird | Steht die Zustellung länger als die Frist still, unterbleibt die Reaktion von Prozessen und Verbrauchern; die Neuberechnung braucht einen zweiten Weg |
| B — Bis zum Löschen des Mandanten aufbewahren | Jedes verspätete Ereignis wirkt | Zeilen mit Urhebern wachsen unbegrenzt; widerspricht der Frist nach [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) |
| C — Urheber in der Nachricht mitgeben und nichts aufbewahren | Kein Bestand versandter Zeilen | Wer an den Broker schreibt, bestimmte die Urheber, und Personendaten verließen die Datenhaltung |
| D — Entfernen, sobald alle Empfänger verarbeitet haben | Kürzest mögliche Aufbewahrung | Das Framework bräuchte eine Rückmeldung jedes Empfängers; eine erneute Zustellung bliebe möglich |

Zu Ereignissen, die eine Definition nicht erlebt hat:

| Option | Pro | Contra |
|---|---|---|
| A — Keine Instanz für Ereignisse von vor dem Wirkbeginn (**gewählt**) | Gilt für jede erneute Zustellung und jede Komposition; prüfbar mit steuerbarer Uhr | Ein Ereignis kurz vor der Aktivierung bleibt ohne Wirkung; die Zeile führt einen Zeitpunkt mehr; Uhren müssen übereinstimmen |
| B — Nur Idempotenz je Definition und Ereignis | Nichts zusätzlich zu speichern | Eine neue Definition hat zu alten Ereignissen keine Instanz und beginnt bei jeder erneuten Zustellung |
| C — Abonnements nie ab dem Anfang lesen | Alte Ereignisse kommen nicht erneut | Ein später gestarteter Dienst verlöre Ereignisse; abgelaufene Stände der Zustellung liest der Broker dennoch neu |

Zu den Ereignistypen:

| Option | Pro | Contra |
|---|---|---|
| **A — Je Installation geschlossene Menge, eigene Typen im Code deklariert (gewählt)** | Die Aktivierung erkennt Schreibfehler; ein Messaging-Adapter kennt bei der Initialisierung seine Ziele | Ein neuer Typ verlangt ein Release der Anwendung, gleich in jedem beteiligten Prozess |
| B — Offene Namen | Neue Ereignisse ohne Release | Weder erkennt die Aktivierung einen Schreibfehler, noch weiß ein Messaging-Adapter, welche Ziele er braucht |
| C — Allein die Ereignisse des Frameworks | Nichts zu deklarieren | Ein Prozess könnte der Anwendung nichts Eigenes mitteilen |

Zu den Schritten einer Definition:

| Option | Pro | Contra |
|---|---|---|
| A — Liste mit Sprüngen nur vorwärts, ohne gespeicherte Werte (**gewählt**) | Jede Instanz endet; Prüfung bei Übergabe möglich; kein Löschumfang in Instanzen | Keine Schleifen; Mehrfachfälle als Kette; eine Wiederholung kann andere Werte sehen |
| B — Freier Graph mit Schleifen und Mehrfachverzweigung | Ausdrucksstärker | Ende und Grenzen nicht statisch prüfbar |
| C — Parameter und Ergebnisse der Schritte an der Instanz speichern | Wiederholung mit denselben Werten; Activities mit Ergebnis | Attributwerte in einem weiteren Bestand mit eigener Löschpflicht |

## Konsequenzen

- Positiv: Ein Umweg über Neuberechnung, Ereignisse, Prozesse oder Fristen verschafft der auslösenden Person nichts, was
  die Ausnahmen nicht zulassen.
- Negativ: Jeder Persistenzadapter, auch ein eigener, muss die Urheber unverändert zurückgeben.
- Negativ: Kennung, Zeitpunkt, Urheber und Prüfwert versandter Ereignisse bleiben für die Aufbewahrungsfrist
  gespeichert.
- Negativ: Eigene Ereignistypen sind in jedem beteiligten JVM-Prozess gleich zu
  deklarieren; das Framework vergleicht sie nicht.
- Negativ: Ein Ereignis nach Ablauf der Frist oder ohne Zeile, etwa aus dem Verlustfenster eines Restores, wird ohne
  Wirkung abgewiesen; die Aufgaben der Neuberechnung entstehen dann aus den offenen Urhebern
  ([ADR-0061](0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)).
- Negativ: Arbeit einer Activity auf zuvor bestehenden Thread-Pools, in einem anderen JVM-Prozess oder über REST erkennt
  das Framework nicht; solche Aufrufe handeln mit ihrem Principal ohne auslösende Personen.
- Negativ: Eine abgewiesene Wirkung führt eine Prozessinstanz nach `FAILED`; eine Einschränkung, die ein späterer
  Schritt gesetzt hätte, unterbleibt.
- Negativ: Hat ein Urheber keine zugeordnete Identität, ist allein sein Principal ausgeschlossen. Wo keine Prüfung
  festgehalten ist, kann der Zeitpunkt der Verarbeitung bestimmen, ob abgewiesen wird oder ein Wert unbestimmt bleibt,
  nie zusätzlich zu Gunsten.
- Negativ: Wer eine Rolle genehmigt, lässt damit zu, was die freigegebenen Regeln aus ihr und den vorhandenen Angaben
  folgen lassen, auch aus solchen, die die Antragstellende selbst gesetzt hat; ein Recht, das erst aus einem selbst
  gepflegten Attribut zusammen mit der Rolle folgt, sieht die Genehmigung nicht.
- Negativ: Ein Befehlswechsel (Beenden, dann Zuweisen) sind zwei Transaktionen; scheitert die zweite, bleibt die
  Identität ohne beide Rollen.
- Grenze: Eine Prozessinstanz prüft ihre Wirkung gegen die Urheber, die ihr Auslöser mitbringt (Nr. 1). Objekte und
  Beziehungen, die ein Schritt oder eine Regel über Relationen liest, tragen ihre Urheber nicht bei, gleich ob die
  Instanz aus `ObjectChanged.v2`, `RelationChanged.v2` oder einem deklarierten Ereignis entstand: Ändert eine Person
  ein so gelesenes Objekt oder eine solche Beziehung zu ihren Gunsten, nachdem die Instanz entstanden ist, zählt sie
  bei deren Wirkung nicht als Urheberin. Diese Bedrohung ist nicht hingenommen; ihr Ausgang ist offen.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Wer eine Verarbeitung auslösen darf, bewirkt für andere, was die freigegebene Regel vorsieht; Verbote mit Weg oder `permission` treffen Prozesse nicht, und ein freigegebener Prozess entzieht ohne Erlaubnis (`THR-046`, `THR-051`) | `ARC-087` | Grundlage der Wirkung ist die Freigabe des Regelpakets durch zwei Personen; Änderungen zu Gunsten der auslösenden Personen bleiben abgewiesen, solange die ausgelieferte Policy die Rechte prüft. Grenze: Mit einer eigenen Umsetzung der Policy entfällt diese Prüfung ([`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute), [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) §Konsequenzen); die Urheber bleiben getragen | eine Anforderung die Berechtigung der auslösenden Person für Wirkungen eines Prozesses verlangt |
| Ohne Angabe in `processAborts` wirkt eine wartende Instanz nach dem ersetzten Stand weiter (`THR-051`) | `ARC-004` | Eine Instanz bleibt an den Stand gebunden, mit dem sie begann; ein neuer Stand bricht sie ausdrücklich ab | eine Instanz eines ersetzten Stands eine Wirkung hat, die der neue Stand verhindern sollte, und der Abbruch dafür nicht reicht (Messgröße: ein Fall) |
| Code im selben Prozess kann die Fortsetzung einer Prozessinstanz aufrufen | `ARC-004` | Er bewirkt allein, was nach dem Zustand der Instanz fällig ist; [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) sagt keinen Schutz zu, und eine Isolation innerhalb der JVM gibt es nicht | eine Anforderung eine Isolation innerhalb des Prozesses verlangt |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Autorisierungs-E2E | `CAU-E2E-01` bis `CAU-E2E-21` ([`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger)); `POL-E2E-033`, `POL-E2E-038`, `POL-E2E-041`, `POL-E2E-042`, `POL-E2E-047` bis `POL-E2E-049`, `POL-E2E-051` und `POL-E2E-052` | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Test des Typs in `blf-api` und Port-Contract-Fixtures | Kein Eintrag ohne gültiges `CauseSet` (`CAUSES_MISSING`), Urheber an jedem Adapter unverändert (`PERS-CT-05`, `PERS-CT-06`, [`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 9) | `make test`, `make contract-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | `ARCH-NEG-19`: Kein Modul einer Activity importiert einen Driving Port. a-check drückt das als Import aus; das Beispiel kommt mit dem Slice, der die Regel baut; der Lauf trifft allein Module dieses Repos, Anwendungen erreicht die Regel über das Testkit ([`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 d)), und die Abweisung zur Laufzeit hält den Weg unabhängig davon | `make architecture-check`, `make architecture-fixtures` |
| E2E | `REG-E2E-015`: erwartetes Ereignis in beiden Zustellfolgen ([`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E | `E2E-027`: Aufbewahrungsfrist versandter Ereignisse ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| Security-Negativtests | `SEC-52` bis `SEC-54`, `SEC-57`, `SEC-59`, `SEC-66` und `SEC-71` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Erzeuger von Outbox-Einträgen oder Aufträgen entsteht, den keine Zeile der Erzeuger beschreibt, oder
  `blf.causes.unknown` im Betrieb über null steigt;
- ein Prozess eine Wirkung braucht, die die Befehlsmenge nicht ausdrückt, und das Lastenheft sie verlangt;
- Ereignisse im Betrieb wegen abgelaufener Frist abgewiesen werden, ohne dass die Zustellung ausgefallen war;
- eine Prozess- oder Workflow-Anbindung Activities außerhalb des Ausführungskontexts ausführt, den das Framework
  erkennt;
- ein Mandant braucht, dass die Genehmigung ein Recht berücksichtigt, das erst aus einem selbst gepflegten Attribut
  zusammen mit der genehmigten Rolle folgt;
- zu Nr. 6: eine Anwendung einen Ereignistyp braucht, der erst zur Laufzeit feststeht, ein Ereignis kurz vor der
  Aktivierung einer Definition ohne eine Wirkung bleibt, die das Lastenheft verlangt, oder abweichende Uhren ein
  Ereignis auf die falsche Seite des Wirkbeginns stellen (Messgröße je: ein Fall);
- zu Nr. 7: ein Prozess, den das Lastenheft verlangt, eine Schleife, eine Verzweigung über mehr als das Zutreffen einer
  Regel oder ein Ergebnis einer Activity braucht, oder die Wiederholung eines Schritts mit geänderten Werten anders
  wirkt als der erste Versuch, wo das Lastenheft dieselbe Wirkung verlangt (Messgröße je: ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Grenze der eigenen Policy in der Bedrohungszeile zu `THR-046` und `THR-051`; `ARCH-NEG-19` als Beispiel, das mit dem Slice der Regel kommt ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1); Re-Evaluierungs-Trigger zu Nr. 6 und Nr. 7; Grenze zu Urhebern gelesener Objekte über Relationen und zu anderen Auslösern | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Grenze zu `ARCH-NEG-19` für Anwendungen ergänzt, weiter Proposed | Review-Report [`2026-12-02-adr-paket-kern.md`](../../reviews/2026-12-02-adr-paket-kern.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (kern) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
