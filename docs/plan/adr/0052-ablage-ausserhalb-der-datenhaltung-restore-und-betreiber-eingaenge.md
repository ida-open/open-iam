# ADR-0052: Ablage außerhalb der Datenhaltung, Reihenfolge des Restores und Betreiber-Eingänge

**Status:** Accepted

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-48`](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`ARC-090`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-097`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-100`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-102`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-226`](../../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist),
[`SPEC-233`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung),
[`SPEC-336`](../../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel),
[`SPEC-347`](../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[`SPEC-362`](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung),
[`SPEC-366`](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze),
[`SPEC-411`](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter),
[`SPEC-416`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-417`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-435`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore)

## Kontext

Ein Restore setzt die Datenhaltung auf einen früheren Stand; der Verlust bis zum Recovery Point Objective ist zulässig
und wird ausgewiesen ([`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)). Manches
darf dabei nicht zurückkehren: gelöschte Objekte und Mandanten
([`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)), Sperrvermerke, Sperren und Ausnehmungen
([`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)). Was nur in
der Datenhaltung steht, geht mit ihr zurück. Der Abschnitt „Ablage außerhalb der Datenhaltung“ von
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangt dafür Ports, einen
mitgelieferten Adapter in eine eigene PostgreSQL-Datenbank und eine nur ausdrücklich und begründet mögliche Abschaltung.
Das Framework erkennt einen Restore nicht selbst
([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).

Daneben gibt es Eingaben, die kein Principal des Systems machen darf: das Wiederöffnen des Startzustands
([`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)) und die Bindung von Quellen und
Zielen an Ort und Zugangsdaten ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)). Ein Stand der
Sicherung könnte auch hier Aufgehobenes zurückbringen.

## Entscheidung

Wir wählen **Driven Ports zu einem Ablageort außerhalb der wiederherzustellenden Datenhaltung mit mitgeliefertem Adapter
für eine eigene PostgreSQL-Datenbank, das Anwenden der Ablage bei jeder Initialisierung, eine allein ausdrückliche und
begründete Abschaltung und Betreiber-Eingänge ohne Sicherheitskontext**.

1. **Zwei Ports, ein Zweck.** `DeletionLogArchive` führt das Löschprotokoll, `DurableMarkArchive` Entstehen und Ende von
   Sperrvermerken, Sperren, Zurückhaltungen und Ausnehmungen
   ([`ARC-097`](../../../spec/architecture.md#1-komponenten-übersicht)).
2. **Mitgelieferter Adapter.** `blf-archive-postgresql` setzt beide in einer eigenen Datenbank um, die nicht die
   Datenhaltung ist, nur anhängend außer beim Löschen eines Mandanten, mit getrennten Rollen zum Schreiben und Löschen
   und ohne DDL; Schema und Rollen legt an, wer die Datenbank betreibt. Ein Anwender kann statt dessen eigene Adapter
   schreiben
   ([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)).
3. **Schreiben.** Nach dem Commit, mindestens einmal und idempotent; was aussteht, steht ab der Transaktion der Änderung
   in der Datenhaltung, die Vermerke als Datensätze des Moduls, das sie erzeugt
   ([ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)). Löschen und Vermerken warten nicht auf die Ablage. Die
   Einträge tragen Kennungen, Suchwerte und Fristen, keine Attributwerte.
4. **Anwenden bei jeder Initialisierung.** Löschprotokoll, danach Vermerke, je Mandant und bevor etwas bedient wird,
   auch ohne vorangegangenen Restore. Ist die Ablage nicht lesbar, scheitert die Initialisierung
   ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)). **Die Löschung gewinnt:** Was der Stand der
   Datenhaltung noch auf das Objekt oder vom Objekt führt (Beziehungen, auch verwaltete, Zuweisungen,
   Zugriffsdatensätze), wird beim Anwenden entfernt bzw. beendet und auditiert, auch wo es sonst das Löschen hindert;
   offene Zugriffsanfragen, die das Objekt nennen, scheitern. Andere Objekte löscht das nicht. Einen als gelöscht
   ausgewiesenen Mandanten sperrt das Anwenden allein und dauerhaft, bis ihn der Löschlauf entfernt hat; die
   Installation bedient die übrigen und meldet die ausstehende Löschung, weil sie sonst an einem gescheiterten Lauf
   stillstünde ([`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 7,
   [`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) g)).
5. **Restore.** Gibt der Betreiber ihn bei der Initialisierung an, laufen vor dem Anwenden: die ausgewiesene Lücke im
   Audit mit neuer Absicherung ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)), der Entfall offener
   Anforderungen der Principal-Zuordnung, das Schließen offener Öffnungen und das Verwerfen von Läufen, offenen
   Zuordnungen, offenen Zieländerungen, vorgelegten Kampagnenstarts
   ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)) und Bindungen samt Ausschalten der automatischen
   Erstübernahme; bestehende Kampagnen verlieren dabei den automatischen Entzug
   ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)). Nach dem Anwenden folgt die Prüfoperation
   ([`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten)). Aktivierende und löschende
   Übergänge des Lebenszyklus warten danach eine feste Frist ([ADR-0026](0026-lebenszyklus-der-identitaet.md),
   [`SPEC-226`](../../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist)).
6. **Abschalten.** Allein ausdrücklich, mit Begründung und für die ganze Installation; jede Initialisierung meldet es
   und erfasst es im Audit der Installation. Einträge werden weiter in der Datenhaltung als ausstehend geführt und nach
   dem Wiedereinschalten geschrieben. Ohne Ablage und ohne Abschaltung scheitert die Initialisierung.
7. **Betreiber-Eingänge** ([`ARC-090`](../../../spec/architecture.md#1-komponenten-übersicht)). `PrincipalBootstrapPort`
   öffnet und schließt den Startzustand, `OperatorBindingPort` übergibt die Bindungen. Beide sind Driving Ports ohne
   Sicherheitskontext, ohne Berechtigung, Policy-Festlegung oder Schnittstelle des Frameworks; keine Konfiguration eines
   Mandanten und kein Regelpaket erreicht sie. Wie jeder Driving Port nehmen sie Übergaben erst nach der Initialisierung
   an; die Bindungen werden nach jeder Initialisierung und bei jeder Änderung übergeben und gelten nach einem Restore
   erst nach erneuter Übergabe. Dass eine Secret-Referenz, eine Workload-Identität oder ein Ort nur einem Mandanten
   gehört, sichert eine Belegung je Wert in der Datenhaltung der Installation, die in der Transaktion der Übernahme
   angelegt wird
   ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 a)).
8. **Freigeber-Schlüssel** erhält das Framework ebenso von außen, über den Driving Port `AllowlistPort` ohne
   Sicherheitskontext, nach jeder Initialisierung und bei jeder Änderung; wer sie übergeben darf, prüft es nicht. Im
   Mandanten verantwortet sie der Security Officer ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)).

Einträge, Ereignisse, Fehlercodes und Fristen legt die Spezifikation fest (`Schärft:`).

## Verglichene Alternativen

Für das, was ein Restore nicht zurücknehmen darf:

| Option | Pro | Contra |
|---|---|---|
| **A — Ports zu einem Ablageort außerhalb der Datenhaltung (gewählt)** | Der Stand überdauert den Restore; das Framework wendet ihn selbst an und kann vorher nicht bedienen | Ein weiterer Ablageort, den der Betreiber betreibt und schützt; zwischen Commit und Schreiben bleibt ein Fenster |
| B — Nur in der Datenhaltung führen | Kein weiterer Ablageort; transaktional mit der Änderung | Der Restore verliert genau die Einträge, die er braucht; gelöschte Daten und Identitäten kehren zurück |
| C — Aus der Audit-Kette rekonstruieren | Vorhandene, abgesicherte Spur | Die Kette liegt in derselben Datenhaltung und verliert dasselbe Zeitfenster |
| D — Der Betreiber wendet Löschungen und Vermerke von Hand nach | Keine Ports | Das Framework kann nicht erkennen, ob der Stand vollständig angewandt ist, bevor es bedient |
| E — Synchron vor dem Commit in die Ablage schreiben | Kein Fenster ausstehender Einträge | Jede Löschung hinge an der Erreichbarkeit der Ablage, und ein abgebrochener Commit hinterließe Einträge ohne Änderung |

Für den Adapter der Ablage:

| Option | Pro | Contra |
|---|---|---|
| **A — Mitgelieferter Adapter in eine eigene PostgreSQL-Datenbank (gewählt)** | Eine Ablage ohne eigenen Code des Anwenders; kein weiteres Produkt | Eine zweite Datenbank ist zu betreiben; ob sie getrennt gesichert und nicht mit der Datenhaltung zurückgesetzt wird, prüft das System nicht |
| B — Nur die Ports, den Adapter schreibt der Anwender | Keine Produktbindung der Ablage | Widerspricht dem von [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangten Adapter |
| C — Tabellen in der Datenhaltung selbst | Kein weiterer Betrieb | Der Restore setzt die Ablage mit zurück; entgegen [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |

Für den Zeitpunkt des Anwendens:

| Option | Pro | Contra |
|---|---|---|
| **A — Bei jeder Initialisierung vor der Annahme, ohne lesbare Ablage keine Bedienung (gewählt)** | Auch ein nicht angegebener Restore bringt nichts zurück, was in der Ablage steht | Die Dauer wächst mit dem Löschprotokoll; während eines Ausfalls der Ablage bedient eine neu gestartete Instanz nichts |
| B — Nur nach angegebenem Restore | Kurze Initialisierung | Eine vergessene Angabe bringt gelöschte Daten zurück |
| C — Sofort bedienen und im Hintergrund nachziehen | Kürzere Unterbrechung | Gelöschte Daten sind lesbar, und ein Lauf legt gesperrte Identitäten an |
| D — Bei nicht lesbarer Ablage mit Warnung bedienen | Der Betrieb hängt nicht an der Ablage | Gelöschtes und Gesperrtes kehrt unbemerkt zurück |

Zum Wiederanwenden einer Löschung, wenn der Stand noch Bezüge führt:

| Option | Pro | Contra |
|---|---|---|
| **A — Die Löschung gewinnt und entfernt bzw. beendet die Bezüge (gewählt)** | Die Initialisierung gelingt ohne Handarbeit, und Gelöschtes bleibt gelöscht | Ein verbundenes Objekt kann danach eine Mindestkardinalität oder eine Validierung verletzen |
| B — Die Löschung mit den Prüfungen des laufenden Betriebs anwenden, bei einem Hindernis scheitern | Kein Verstoß gegen Kardinalität oder Validierung | Jede Instanz bliebe stehen, bis jemand die Datenhaltung von Hand ändert, die keine Anfrage bedient |
| C — Die betroffene Löschung auslassen und melden | Die Initialisierung gelingt | Gelöschte Daten wären wieder lesbar, entgegen [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |

Für den Betrieb ohne Ablage:

| Option | Pro | Contra |
|---|---|---|
| **A — Ausdrücklich abschaltbar mit Begründung (gewählt)** | Installationen ohne zweite Datenbank sind möglich, und die Entscheidung ist sichtbar | Ein Restore kann dann Löschungen, Sperren und Vermerke rückgängig machen |
| B — Immer Pflicht | Die Zusagen gelten in jeder Installation | Widerspricht der von [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) zugelassenen Abschaltung |
| C — Fehlender Port schaltet still ab | Keine Konfiguration | Ein vergessener Anschluss fiele erst nach einem Restore auf; entgegen [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |

Für die Eingaben des Betreibers:

| Option | Pro | Contra |
|---|---|---|
| **A — Driving Ports ohne Sicherheitskontext, aufgerufen im laufenden Betrieb (gewählt)** | Kein Recht im Mandanten erreicht sie; wirkt ohne Neustart in allen Instanzen | Wie der Aufruf geschützt ist, liegt außerhalb des Frameworks, und es prüft weder Anlass noch Aufrufer |
| B — Berechtigungen der Policy und Schnittstellen des Frameworks | Zugriffsprüfung und Handelnder im Framework | Ein Principal oder eine Fehlkonfiguration der Policy könnte den Startzustand öffnen oder Zugangsdaten umlenken, entgegen [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) |
| C — Nur Konfiguration beim Start | Kein Port; der Zugriff folgt dem Betrieb der Konfiguration | Öffnen und Schließen ohne Neustart, für alle Instanzen, ist nicht erfüllbar |

Für die Eindeutigkeit der Betreiberbindungen über Mandanten:

| Option | Pro | Contra |
|---|---|---|
| **A — Belegung je Wert als Datensatz ohne Mandantenbezug im Schlüssel, nur gehasht (gewählt)** | Von zwei gleichzeitigen Übernahmen gelingt höchstens eine; kein Lesen fremder Mandantendaten; die Antwort nennt den anderen nicht | Eine Tabelle der Installation, die der Löschlauf eines Mandanten und ein Restore gesondert behandeln |
| B — Bei der Übernahme die Bindungen aller Mandanten vergleichen | Kein zusätzlicher Bestand | Mandantenübergreifendes Lesen in einer Transaktion; Wettlauf ohne gemeinsame Sperre |
| C — Keine Prüfung über Mandanten, allein der Betreiber | Nichts zu bauen | Ein Mandant könnte über dieselbe Referenz oder denselben Ort auf Mittel eines anderen wirken |

## Konsequenzen

- Positiv: Mit Ablage überstehen Löschungen, Sperrvermerke und Ausnehmungen einen Restore.
- Positiv: Zugangsdaten, Orte und das Wiederöffnen bleiben dem Berechtigungsmodell eines Mandanten entzogen.
- Negativ: Geht die Datenhaltung verloren, bevor ein ausstehender Eintrag geschrieben ist, fehlt er in der Ablage.
- Negativ: Was weder im Löschprotokoll noch in den Vermerken steht und nicht ausdrücklich verworfen wird, gilt im Stand
  der Sicherung: Entzogene Rechte, gelöste Zuordnungen und abgelöste Regelstände können zurückkehren.
- Negativ: Bei abgeschalteter Ablage stellt den Datenschutz nach einem Restore allein der Betreiber sicher; was der
  Restore an ausstehenden Einträgen entfernt, erreicht die Ablage nie.
- Negativ: Instanzen mit verschiedener Einstellung führen die Ablage lückenhaft.
- Negativ: Nach einem Restore ruhen Quellenläufe und Zielaufrufe, bis der Betreiber die Bindungen erneut übergibt.
- Negativ: Eine im Verlustfenster gesetzte Sicherheitssperre einer Identität gilt nach einem Restore nicht; der
  Betreiber setzt sie erneut.
- Negativ: Nach dem erneuten Anwenden einer Löschung kann ein verbundenes Objekt eine Mindestkardinalität oder eine
  Validierung verletzen.
- Negativ: Ein im Verlustfenster entferntes Ziel entfernt der Betreiber erneut
  ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)).
- Negativ: Die Schlüssel, die Vermerke und Einträge der Ablage nennen, bleiben so lange nötig wie diese.
- Folgepflicht: Die Anwenderdokumentation nennt die Pflicht, die Auslöser der Eingänge so abzusichern, dass nur der
  Betreiber sie erreicht, die Übergaben nach einem Restore
  ([`SPEC-347`](../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber),
  [`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)), die
  Anforderungen an die Datenbank der Ablage und die Grenzen der Abschaltung.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ob die Datenbank der Ablage getrennt gesichert und zurückgesetzt wird, prüft das System nicht, und wer die Ablage administriert, kann Einträge ändern (`THR-055`) | `ARC-102` | Die Ablage liegt beim Betreiber, der ihr Vertrauensanker ist; die Betreiberanleitung verlangt eigene Datenbank, getrennte Rollen und getrennte Sicherung, und [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) sagt keine Prüfung zu | ein Betreiber die Trennung nicht herstellen kann oder ein Restore die Ablage mit zurücksetzt (Messgröße: ein Fall) |
| Eine im Verlustfenster gesetzte Sicherheitssperre einer Identität gilt nach einem Restore nicht (`THR-025`) | `ARC-097` | Die Betreiberpflicht ist benannt: Der Betreiber setzt die Sperre erneut; [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) nennt dieses Verhalten | eine so nicht wieder gesetzte Sperre zur Nutzung eines Kontos führt (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Framework-E2E | `E2E-025` (Restore mit getrennter Ablage), `E2E-026` (Ablage im Betrieb) und `E2E-029` (Abschalten) ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E mit Sicherung und Restore | `TEN-E2E-006`, `IDN-E2E-017`, `QUE-E2E-011`, `BES-E2E-009`, `GOV-E2E-018`: Gelöschtes, Gesperrtes, Ausgenommenes und Geschlossenes bleibt so | `make e2e-embedded`, `make e2e-distributed`, `make identity-e2e-embedded`, `make identity-e2e-distributed`, `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Sicherheitsfälle | `SEC-40`, `SEC-43`, `SEC-45`, `SEC-65`, `SEC-70`: kein Principal-Weg zu Öffnung und Bindung, kein Umgehen eines Sperrvermerks durch Restore, Angriffe auf die Ablage und stilles Abschalten | `make security-negative-test` |
| Port-Contract-Fixtures | `DeletionLogArchive` und `DurableMarkArchive`, auch Idempotenz, Seitenbildung und Isolation der Mandanten | `make contract-test` |
| Restore-Test | [`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 4: Lücke ohne Manipulationsbefund, Löschung nach dem Stand der Sicherung | Kein eigenes Target festgelegt |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Restore-Test eine gelöschte Entität, einen aufgehobenen Zustand oder eine bediente Anfrage vor Abschluss der
  Reihenfolge zeigt (Messgröße: ein Fall);
- die Wiederherstellung wegen dieser Schritte das Recovery Time Objective von
  [`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) verfehlt;
- das Lastenheft weiteren Zustand verlangt, der einen Restore überstehen muss, die Abschaltung ausschließt oder ein
  anderes Produkt der Ablage verlangt;
- das Lastenheft eine Verwaltung dieser Eingaben durch Principals zulässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
