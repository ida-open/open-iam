# ADR-0044: Vertrag des Policy-Ports

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0027](0027-pseudonymisierung-im-framework.md)

**Schärft:** [`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-084`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy),
[`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-389`](../../../spec/specification.md#spec-389--fehlercodes-der-autorisierung),
[`SPEC-390`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-391`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-393`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-394`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-395`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-396`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-397`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-398`](../../../spec/specification.md#6-externe-verträge)

## Kontext

Der Policy-Port trägt zwei Umsetzungen: die ausgelieferte und eine eigene
([ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md)).
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) verlangt von jeder, dass sie ohne zutreffende
Erlaubnis und bei nicht auswertbarer oder nicht erreichbarer Policy verweigert, keinen Entzug durch Zwischenspeicherung
verzögert, die Mandanten trennt und nicht aktive Identitäten verweigert. Grenzen für Tiefe und Aufwand wirken in jeder
Komposition gleich
([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)). Listen
sind vollständig oder scheitern, und sie legen nichts offen, was der Aufrufer nicht lesen darf
([`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)). Kein Modell verleiht die Systemrolle
`security-officer`.

Entscheidungsdruck: Der Port ist öffentliche, versionierte API. Was er der Umsetzung überlässt, kann jede anders und
damit unsicher beantworten; was er nicht ausdrückt (Ausblenden, Grenze, Anlage eines noch nicht vorhandenen Objekts),
muss das Framework an jeder Aufrufstelle nachbauen.

## Entscheidung

Wir wählen **einen Port, dem das Framework Handelnden, Ressource und Lesesicht vollständig übergibt und der mit einer
geschlossenen Menge von Ergebnissen antwortet; Systemrollen sind Teil des Vertrags, Berechtigungsabfragen mit Listen und
gezählte Grenzen gehören zur ausgelieferten Policy**.

1. **Entscheidung.** Das Framework bestimmt Mandant, Identität, ihren Zustand, wirksame Rollen und Systemrollen und
   übergibt sie mit Aktion, Ressource und der Lesesicht der Operation. Die Antwort ist Erlauben, Verweigern, Ausblenden
   (allein beim Lesen eines Attributs) oder Scheitern mit Code; eine Ausnahme des Adapters, eine
   Zeitüberschreitung oder eine unvollständige Antwort gilt als Scheitern; ein Fehler der Laufzeit (`java.lang.Error`)
   ist keine Ausnahme des Adapters: Die Operation bricht samt Transaktion ohne Wirkung und ohne Audit-Ereignis ab, und
   das Log nennt den Abbruch mit `correlationId`, soweit die Laufzeit es noch schreibt
   ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 b)).
   Die Ressourcenarten haben eine feste Bedeutung, auch für noch nicht angelegte Objekte und für Fragen nach allen
   bzw. irgendeinem Objekt eines Typs. Ein Stapel gleicht den Einzelentscheidungen.
   Berechtigungen des Sicherheitskontexts sind Eingabe und erlauben selbst nichts. Der Port antwortet auch über einen
   benannten Principal ohne dessen Sicherheitskontext
   ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 e) und f)).
2. **Aktionen.** Die Menge der Aktionen ist geschlossen; jede Berechtigung des Frameworks ist eine davon. Dazu gehören
   Aktionen, die neben den Leserechten verlangt werden, wie `pseudonym.query` für die Gleichheitsauswahl über
   pseudonymisierte Attribute ([ADR-0027](0027-pseudonymisierung-im-framework.md)).
3. **Fail-closed und ohne Verzögerung.** Scheitert die Auswertung oder überschreitet sie eine Grenze, wird verweigert,
   auch wenn schon eine Erlaubnis gefunden war. Nichts außer dem aus einem unveränderlichen Stand übersetzten Modell
   wird über eine Entscheidung bzw. Seite hinaus gehalten.
4. **Grenzen.** In der ausgelieferten Policy sind Tiefe und Aufwand deterministisch gezählt und damit in jeder
   Komposition gleich; eine Zeitgrenze schützt zusätzlich gegen eine hängende Entscheidung und ist ohne
   Paritätsanspruch. In asynchroner Verarbeitung zählen diese Fehler nicht als Versuch.
5. **Listen.** Berechtigungsabfragen sind ein Driving Port der ausgelieferten Policy mit derselben Auswertung wie die
   Entscheidung. Eine Liste prüft Kandidaten seitenweise, jede Seite aus einem Lesestand und mit Grenzen je Kandidat;
   scheitert ein Kandidat, scheitert der Abruf. Sie enthält nur Einträge, die der Aufrufer lesen darf, und sagt das. Der
   Cursor ist verschlüsselt und authentisiert und an Mandant, Aufrufer,
   Operation und Parameter gebunden; das Framework hält keinen Zustand. Den Schlüssel liefert der Driven Port
   `CursorKeyProvider`, den der Betreiber verantwortet.
6. **Systemrollen.** Sie kommen allein vom Driven Port `SystemRoleProvider` mit geschlossener Menge; weder eine
   Katalogrolle noch Berechtigungen des Sicherheitskontexts noch ein Modell verleihen sie. Ist kein Provider angebunden,
   hält niemand sie. Vorbehaltene Aktionen verlangt das Framework zusätzlich zur Erlaubnis der Policy.
7. **Konformität.** Port-Contract-Fixtures im Testkit halten den Vertrag; eine Erlaubnis des Ports ersetzt keine
   Bedingung des Frameworks.
8. **Lesesicht.** Die Sicht ist ein Vertrag in `blf-api`, den der Persistenzadapter über `PolicyDataSource` bildet. Sie
   gilt allein in der Transaktion der Operation und für ihren Mandanten bzw. die Installation, kennzeichnet ruhende
   Beziehungen und führt unbestimmte Werte als unbestimmt und pseudonymisierte nur als Form. Zu einem noch nicht
   angelegten Objekt trägt die Anfrage für ein pseudonymisiertes Attribut weder Klartext noch Form, allein dass ein Wert
   vorgeschlagen ist, sodass Verbote, die ihn brauchen, zutreffen
   ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 h)).
   Vertragsfälle je Adapter prüfen das (`SPEC-388` Nr. 7).

## Verglichene Alternativen

Zum Zuschnitt der Entscheidung:

| Option | Pro | Contra |
|---|---|---|
| A — Framework liefert Handelnden, Ressource und Lesesicht, geschlossene Ergebnisse (**gewählt**) | Zustand der Identität und Rollen kommen bei jeder Umsetzung aus derselben Quelle; Ausblenden und Fehlerursache sind unterscheidbar; die Umsetzung braucht keinen eigenen Bestand | Der Port ist breit; eine eigene Umsetzung muss Ressourcenarten und Ergebnisse vollständig einhalten |
| B — Port erhält nur Principal und Aktion, die Umsetzung bestimmt Identität und Rollen selbst | Schmaler Port; freie Wahl der Quellen | Jede Umsetzung baute Zuordnung, Zustand und Gültigkeit der Zuweisungen nach; ein Fehler darin ist am Port nicht prüfbar |
| C — Port antwortet nur ja oder nein | Einfachster Vertrag | Ausblenden, nicht auswertbar und Grenze wären nicht unterscheidbar; asynchrone Verarbeitung könnte nicht wiederholen |
| D — Berechtigungen aus dem Sicherheitskontext entscheiden, der Port ergänzt nur Verbote | Keine eigene Einrichtung für Principals mit Token | Ein Entzug wirkt erst mit dem Ende des Tokens; Rechte entstünden außerhalb des Modells |

Zu den Listen:

| Option | Pro | Contra |
|---|---|---|
| A — Seiten mit verschlüsseltem Cursor ohne Serverzustand, jede Seite aus eigenem Lesestand (**gewählt**) | Läuft mit mehreren Instanzen ohne gemeinsamen Zwischenspeicher; ein Entzug wirkt auf Folgeseiten; der Cursor legt den letzten geprüften, vielleicht nicht lesbaren Kandidaten nicht offen | Betreiber muss Schlüssel führen; der Stand kann sich zwischen Seiten ändern; Seiten dürfen leer sein |
| B — Ein festgehaltener Lesestand über alle Seiten | Ein Ergebnis aus einem Stand | Zustand und Sperren oder Kopien je Abfrage; ein Entzug wirkte erst nach dem Blättern |
| C — Ergebnis vollständig in einer Antwort | Kein Cursor, kein Schlüssel | Die Zahl der Objekte begrenzt die Abfrage, was [`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ausschließt |
| D — Teilergebnis bei überschrittener Grenze | Immer eine Antwort | Eine unvollständige Liste sähe vollständig aus; vom Lastenheft ausgeschlossen |

Zu den Grenzen:

| Option | Pro | Contra |
|---|---|---|
| A — Gezählte Tiefe und Aufwand, dazu Zeitschutz (**gewählt**) | Gleiches Ergebnis in jeder Komposition; hängende Entscheidungen enden | Zählweise ist Teil des Vertrags und damit schwer zu ändern |
| B — Nur eine Zeitgrenze | Einfach | Ergebnis hinge von Last und Komposition ab |
| C — Ohne Grenze | Keine Abweisung berechtigter Anfragen | Zyklen und große Bestände könnten die Anwendung blockieren ([`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)) |

Zu den Systemrollen:

| Option | Pro | Contra |
|---|---|---|
| A — Eigener Port mit geschlossener Menge (**gewählt**) | Kein Weg über Modell oder Rollenpflege führt zur Systemrolle | Ein weiterer Anschluss je Komposition; ohne ihn bleiben vorbehaltene Aktionen verweigert |
| B — Systemrolle als Rolle des Katalogs | Ein Verfahren für alle Rollen | Wer Rollen pflegt oder zuweist, könnte sich die vorbehaltenen Rechte beschaffen |
| C — Systemrolle aus Berechtigungen des Sicherheitskontexts oder aus dem Modell | Keine eigene Einrichtung | Ein Modellstand oder ein Token verliehe die Rolle, was [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) ausschließt |

## Konsequenzen

- Positiv: Eine eigene Umsetzung ist an Fixtures prüfbar, und die Aufrufstellen des Frameworks hängen an keiner
  Umsetzung.
- Negativ: Eine Änderung an Ressourcenarten, Ergebnissen oder Aktionen ist eine Änderung der öffentlichen API und trifft
  jede eigene Umsetzung.
- Negativ: Große Listen kosten viele Abrufe, weil nicht lesbare oder nicht erlaubte Kandidaten mitgeprüft werden; ein
  einziger Kandidat über der Grenze lässt den Abruf scheitern.
- Negativ: Eine Entscheidung kann auch dann scheitern, wenn eine Erlaubnis bereits feststand.
- Negativ: Ohne angebundenen `CursorKeyProvider` startet eine Komposition mit `blf-policy` nicht, und ein nicht mehr
  bekannter Schlüssel bricht begonnenes Blättern ab.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Fixtures | `POL-CT-01` bis `POL-CT-19` gegen jede Umsetzung ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt)); `POL-CT-19` prüft `proposedProtected` aus Nr. 8: Ein Verbot, das den Wert eines Attributs braucht, trifft bei einer Anfrage `NEW` zu | `make contract-test` |
| Test des Autorisierungsschritts | Soll, nicht gebaut: Ein Adapter, der ein `java.lang.Error` wirft, bricht die Operation samt Transaktion ab, ohne Wirkung und ohne Audit-Ereignis, und der Fehler erreicht den Aufrufer unverändert (Nr. 1); kein `POL-CT` trägt den Fall, die Spezifikation führt ihn noch nicht | `make test` |
| Port-Contract-Fixtures | `PDS-CT-01` bis `PDS-CT-05` je Persistenzadapter, `portId` `policy-data-source` ([`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7) | `make contract-test` |
| Autorisierungs-E2E | `POL-E2E-004`, `POL-E2E-019`, `POL-E2E-021`, `POL-E2E-023` bis `POL-E2E-028` und `POL-E2E-036` ([`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)) | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Security-Negativtests | `SEC-47`, `SEC-48` und `SEC-49` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine eigene Umsetzung eine zulässige Autorisierung nur mit einem eigenen Bestand oder einem Zwischenspeicher abbilden
  kann und das Lastenheft das zulässt;
- eine Liste im Lauf nach [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) von den
  Einzelentscheidungen abweicht, oder ein Zeitwert festgelegt wird, den das Blättern verfehlt;
- eine weitere Systemrolle oder eine Aktion verlangt wird, die keine der Ressourcenarten ausdrückt;
- zu Nr. 4: dieselbe Anfrage fällt in zwei Kompositionen wegen der gezählten Grenze verschieden aus, oder eine
  berechtigte Anfrage scheitert an der Grenze, die nur eine andere Zählweise zuließe (Messgröße: ein Fall);
- zu Nr. 8: ein Verbot, das den Wert eines pseudonymisierten Attributs braucht, trifft bei einem noch nicht angelegten
  Objekt nicht zu, oder ein Persistenzadapter bildet die Lesesicht anders als der Vertrag (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Fitness Function auf `POL-CT-01` bis `POL-CT-19`, `POL-CT-19` prüft `proposedProtected` aus Nr. 8; Nr. 1 auf „Ausnahme des Adapters“ gefasst und der Abbruch bei einem Fehler der Laufzeit genannt, wie die Spezifikation ihn führt; Trigger zu Nr. 4 und Nr. 8 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Fitness Function nennt den Prüffall zum Abbruch bei einem Fehler der Laufzeit (Soll, nicht gebaut) | Review-Report [`2026-12-02-adr-paket-governance.md`](../../reviews/2026-12-02-adr-paket-governance.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
