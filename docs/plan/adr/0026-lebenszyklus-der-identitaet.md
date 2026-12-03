# ADR-0026: Lebenszyklus der Identität, Gründe und Löschfrist

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-QA-32`](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-48`](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
[`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0009](0009-zentraler-business-logic-catalog.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0047](0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0053](0053-genehmigungsstufen-und-vertretung.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0066](0066-sap-successfactors-quelle-und-ziel.md),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)

**Schärft:** [`ARC-059`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-060`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag),
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben),
[`SPEC-224`](../../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-226`](../../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist),
[`SPEC-227`](../../../spec/specification.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus),
[`SPEC-228`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-229`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-230`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-231`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-232`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-233`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-234`](../../../spec/specification.md#spec-234--lebenszyklus-e2e-szenarien-und-gates),
[`SPEC-339`](../../../spec/specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt),
[`SPEC-340`](../../../spec/specification.md#spec-340--ruhende-beziehungen),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-483`](../../../spec/specification.md#spec-483--port-der-provisionierungsaufträge),
[`SPEC-451`](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz),
[`SPEC-485`](../../../spec/specification.md#6-externe-verträge)

## Kontext

[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) verlangt für jede Identität einen
Lebenszyklus mit den Zuständen `PLANNED`, `ACTIVE`, `DISABLED` und `DELETED`, für `DISABLED` einen Pflichtgrund aus
einer geschlossenen, codierten Menge (`LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`) und eine Löschfrist, die mit dem
Austritt beginnt. Eintritt, Austritt und Wiedereintritt lassen sich vorab datieren
([`LH-FA-48`](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt)). Jeder Grund wirkt anders
auf die Konten in den Zielen: Der Austritt entzieht die Zuordnungen und löscht die Konten nach der Frist, Beurlaubung
und Sicherheitssperre erhalten die Zuordnungen und löschen nie; die Beurlaubung endet auch durch ein Rückkehrdatum, die
Sperre allein durch den Security Officer. Der Sollzustand je Zielkonto kennt dagegen nur `ACTIVE`, `DISABLED` und
`DELETED` ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10).

Randbedingungen: Der Connector trifft keine fachlichen Entscheidungen
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
`ARCH-NEG-07`) und darf den Grund nicht kennen, weil der Grund (Beurlaubung, Elternzeit, Sperre) in keinem Zielsystem,
Log oder Fehlertext erscheinen darf
([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Die Zeitsteuerung muss ohne
Kubernetes, Broker oder Scheduler-Dienst laufen
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)), und ein
Übergang, der Konten löscht, ist nicht umkehrbar. Der Zustand der Identität muss atomar mit Audit-Ereignis,
Outbox-Eintrag und Aufträgen entstehen ([ADR-0006](0006-transaktionale-outbox.md)). Das Audit hält Zustand und Grund
codiert fest ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)), und die Vier-Augen-Regel braucht
den Auslöser der Sperre als Wert, nicht als Konvention.

Die Ausnahmen für das Ziel `successfactors`, das allein ändert, legt
[ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) fest; diese ADR trifft sie nicht. Sie berühren hier Nr. 2 und
Nr. 4 (die Gründe wirken im Ziel nicht) und Nr. 8 (die Konten des Ziels hindern das Löschen nicht,
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) i) (4)). Wird diese ADR vor ADR-0066
angenommen, ist die Qualifikation dieser Nummern nur noch durch eine Folge-ADR möglich.

Entscheidungsdruck: Ohne eigenes Modell müsste entweder jeder Connector den Grund kennen (Verstoß gegen
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), oder die Wirkung je Grund wäre
eine Setzung im Ereignisstrom ohne prüfbaren Zustand. Eine Fehlentscheidung betrifft Konten, die gelöscht werden.

## Entscheidung

Wir wählen **Zustand und Grund als Datensatz der Identität im Modul `open-iam-identity`, die Ableitung des Sollzustands
je Zielkonto in der Sollzustandsberechnung der Provisioning-Komponente und die Zeitsteuerung als idempotenten Worker mit
Compare-and-Set**
([`SPEC-224`](../../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-226`](../../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist)).

1. **Datensatz.** Je Identität genau ein Datensatz mit Zustand, Grund, den Daten für Eintritt, Rückkehr, Austritt und
   Wiedereintritt, Löschfrist und Auslöser einer Sperre; autoritativer Writer sind allein die Use Cases des Moduls und
   die Zeitsteuerung, auch für Läufe führender Quellen. Der Grund ist ein Code ohne Freitext; der Regelkatalog liest den
   Zustand, nie Grund oder Datum.
2. **Übergänge.** Eine geschlossene Menge befohlener und zeitgesteuerter Übergänge, jeder befohlene mit eigener
   Berechtigung der Policy ([ADR-0044](0044-vertrag-des-policy-ports.md)); ein Datum zu setzen braucht dieselbe wie der
   Übergang, den es auslöst, und niemand datiert Eintritt, Austritt oder Wiedereintritt der eigenen Person. Eine
   Sicherheitssperre beendet allein der Security Officer, als entscheidende Handlung und weder als Auslöser der Sperre
   noch als dieselbe Person noch für eine Identität der eigenen Person. Ein bei bestehender Sperre fälliger Austritt
   wird nicht selbsttätig vollzogen. Zulässig sind drei Wechsel des Grundes; jeder andere verlangt zuerst die
   Reaktivierung. Der Wechsel von `SECURITY_HOLD` nach `LEFT` geschieht nur unter den Bedingungen des Aufhebens der
   Sperre und ohne Reaktivierung dazwischen, damit zwischen Sperre und Austritt kein Konto aktiv wird. Ein Austritt
   oder Austrittsdatum, das gegen eine Identität der handelnden Person ein Verbot entfallen ließe, wird nach
   [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md) abgewiesen.
3. **Mitwirkung in der Transaktion.** Die abhängigen Module wirken über Verträge in der Transaktion des Übergangs mit
   ([ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md)), ohne dass
   `open-iam-identity` von ihnen abhängt: Beim Austritt enden die Zuweisungen und Ausnahmen, offene Zugriffsanfragen
   scheitern ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)), über Anfragen entstandene Zugriffe
   werden entfernt ([ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)), Vertretungen enden
   ([ADR-0053](0053-genehmigungsstufen-und-vertretung.md)), und Beziehungen und Stellungen ruhen, bis sie nach einer
   Rückkehr bestätigt sind. Bei einer Sicherheitssperre entfallen die Zustimmungen der Identität an offenen Anfragen,
   auch die in ihrer Vertretung oder in einer von ihr festgelegten gegebenen.
4. **Ableitung.** Zustand und Grund bestimmen Zuordnungen und Sollzustand des Kontos je Ziel nach einer festen Tabelle;
   für `PLANNED` entsteht weder Konto noch Auftrag. Die Ableitung ist keine Regel des Katalogs, weil die Wirkung je
   Grund im Lastenheft festliegt und kein kundenspezifischer Entscheid ist; die Zuordnungen liefern der Katalog und die
   wirksamen Zuweisungen mit den Berechtigungen ihrer Rollen. Der Connector erhält den Sollzustand `ACTIVE`, `DISABLED`
   oder `DELETED` und die Zuordnungen, nie den Grund; `DELETED` entsteht je Ziel nur, wo der Gegenstand das Löschen
   kennt und die Abbildung es zulässt, sonst bleibt das Konto deaktiviert bzw. die Zuordnung entzogen. Die Abbildung ist
   freigegebene Zielkonfiguration ([ADR-0047](0047-zielaenderungen-mit-zweiter-person.md)). Aufträge desselben Paars aus
   Identität und Ziel laufen in der Folge der Versionen; ein überholter Auftrag hat nach dem Beginn des jüngeren keine
   Zielwirkung mehr.
5. **Zeitsteuerung.** Fälligkeit ist eine Bedingung (`now` ≥ `dueAt`), kein Zeitfenster; der Lauf nach einem Ausfall
   holt Fälliges nach, jeder Übergang ist ein Compare-and-Set auf die Version, und der Zeitpunkt der Löschung wird beim
   Übergang gespeichert, sodass eine spätere Änderung der Löschfrist bestehende Fristen nicht verkürzt. Zeitgesteuerte
   Übergänge brauchen keine eigene Erlaubnis der Policy
   ([ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md)); wer die Wirkung ausgelöst hat, führt das Datum
   mit ([ADR-0046](0046-urheber-und-prozessbefehle.md)). Nach einem Restore, den der Betreiber angibt
   ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)), wirkt ein fälliger Austritt sofort, die
   übrigen datierten Übergänge und die Löschung warten die Aufschubfrist ab.
6. **Löschfrist.** Sie ist je Installation konfigurierbar, in ganzen Tagen, mindestens einer; der Default
   `LIFECYCLE_DELETION_PERIOD` = 90 Tage ist eine konservative Setzung dieser Entscheidung und keine Vorgabe aus einer
   Rechtsvorschrift.
7. **Audit und Datenschutz.** Jeder Übergang ist ein Audit-Ereignis mit Zustand vorher und nachher, codiertem Grund,
   Daten und Auslöser; Grund und Daten stehen nie in Auftrag, Outbox-Ereignis, Ziel, Log oder Fehlerantwort und sind
   beim Lesen geschützte Attribute
   ([`SPEC-227`](../../../spec/specification.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus)).
8. **Löschen der Identität mit verwalteten Konten.** Eine Identität mit verwalteten Konten ist nur löschbar, wenn ihr
   Lebenszyklus `DELETED` ist und je Ziel der jüngste Auftrag verifiziert und das Konto deaktiviert oder gelöscht ist;
   ein offener, quarantänierter oder verworfener Auftrag hindert. Ein verworfener lässt sich als entscheidende Handlung
   neu stellen. Wo das nicht nachzuholen ist, genügt in zwei Fällen eine ausdrückliche, berechtigte und auditierte
   Freigabe, die genau die Ziele nennt: an einem entfernten Ziel und an einem Ziel, in dem belegt nie ein verwaltetes
   Konto der Identität bestand, etwa weil das Abgleichsmerkmal ein fremdes Konto trifft. „Nie“ gilt allein, wenn es
   keinen Datensatz eines verwalteten Kontos, keinen Nachweis einer Anlage und keinen offenen oder ungeklärten
   anlegenden Auftrag gibt und das Paar auch früher kein verwaltetes Konto führte. Maßgeblich sind die gespeicherten
   Datensätze, nach einem Restore im Stand der Sicherung: Ein vom System im Verlustfenster angelegtes Konto kann so als
   nie verwaltet freigegeben werden und beim Löschen aktiv bleiben. Welche Ziele zu nennen sind, gibt der
   Port der Aufträge dem Berechtigten an. Die Freigabe ist eine entscheidende Handlung mit Selbstausschluss, der auch
   die beim Entstehen der Aufträge festgehaltenen Personen erfasst, sodass eine frühere Verantwortliche nicht freigibt.
   Dann entfernt die Provisioning-Komponente in derselben Transaktion die Aufzeichnungen der Konten und verwirft ihre
   offenen Aufträge; in den Zielen ändert sich nichts, und es entsteht kein Auftrag. Sonst hindern die Konten das
   Löschen
   ([`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
   [`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) i),
   [`SPEC-483`](../../../spec/specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 9 und Nr. 10).

   Gegen diese Wahl standen: das Löschen auch nach einem verworfenen Auftrag zuzulassen (einfacher, ein aktives Konto
   bliebe unbemerkt und unverwaltet); es bei entferntem Ziel ohne Freigabe zuzulassen (die Löschfrist läuft ungehindert,
   niemand verantwortet das verbleibende Konto); und es dort ganz zu sperren, bis das Ziel wieder eingerichtet ist (kein
   Restkonto, das Löschen der Personendaten hinge an einem abgekündigten System). Für ein Ziel ohne je verwaltetes Konto
   standen dagegen: es wie ein verwaltetes zu behandeln (kein Restkonto, ein fremdes Konto mit dem Abgleichsmerkmal
   hielte die Personendaten unbegrenzt fest); und es ohne Freigabe zu übergehen (kein zusätzlicher Schritt, niemand
   verantwortet ein Konto der Person, das dort unbemerkt aktiv ist).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Zustand und Grund an der Identität, Ableitung in der Sollzustandsberechnung, Zeitsteuerung als Worker (**gewählt**) | Ein abfragbarer Zustand je Person; die Connectoren bleiben ohne Grund und unverändert; Zustand, Audit, Outbox und Aufträge in einer Transaktion; Frist, Rückkehrdatum und Vier-Augen-Regel haben einen Datensatz als Anker; läuft ohne zusätzliche Infrastruktur | Ein neuer Datensatz und ein neuer Dauerbetriebsbestandteil (Zeitsteuerung); die feste Ableitung ist nicht kundenspezifisch änderbar |
| B — Sollzustand nur je Zielkonto im Connector, „Verlassen“ als Ereignis des Katalogs | Kein neues Modell; der Connector kennt `ACTIVE`, `DISABLED`, `DELETED` bereits | Die Person hat keinen Zustand; Austritt, Beurlaubung und Sperre sind nicht zu unterscheiden; die Frist und das Rückkehrdatum haben keinen Anker; die Vier-Augen-Regel ist nicht prüfbar; „Reaktivieren“ bezöge sich auf ein Konto statt auf die Person |
| C — Rein ereignisbasiert ohne Zustand: Ereignisse für Austritt, Rückkehr, Sperre und Aufheben, der Katalog leitet aus der Folge ab | Passt zur Outbox; kein Datensatz | Der Zustand ist nur aus der Ereignisfolge rekonstruierbar, der Relay der Outbox sichert keine Reihenfolge der Veröffentlichung zu ([`SPEC-020`](../../../spec/specification.md#6-externe-verträge)); die Zeitsteuerung braucht trotzdem einen Zustand je Identität; nach einem Restore ist die Folge unvollständig |
| D — Ein HR-Quellsystem führt den Lebenszyklus, das System liest den Zustand | Eine Quelle der Wahrheit für Beschäftigung | [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) schließt ein HR-Quellsystem über die Übernahme aus führenden Quellen hinaus aus; ohne ein solches System gäbe es keinen Lebenszyklus; eine Sicherheitssperre stammt nicht aus dem Personalwesen. Eine führende Quelle liefert deshalb Angaben an dieselben Übergänge ([`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)) |
| E — Gründe als Freitext | Flexibel, kein Katalog der Gründe | Beurlaubung, Elternzeit oder Sperre stünden als Personendaten im Audit, in Logs und Fehlermeldungen ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); die Wirkung je Grund ist nicht ableitbar; die Auswertung der Fristen ist nicht möglich |
| F — Zustand und Grund an der Identität, die Ableitung als kundenspezifische Regel des Katalogs | Volle Konfigurierbarkeit im Sinn von [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik); der Katalog erklärt die Entscheidung | Die Wirkung je Grund legt das Lastenheft fest; eine Fehlkonfiguration löscht Konten oder lässt eine Gesperrte aktiv; der Katalog würde den Grund lesen und in Decision Traces und Simulationen tragen |

## Konsequenzen

- Positiv: Der Zustand einer Identität ist abfragbar und auditiert; Austritt, Beurlaubung und Sperre sind
  unterscheidbar, und der Connector-Vertrag
  ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag)) bleibt unverändert.
- Positiv: Das Löschen entsteht nur aus `LEFT` nach der Frist, nur mit Gegenstand und `allowDelete`, und nur durch Lesen
  verifiziert; Beurlaubung und Sperre löschen nie.
- Negativ: Die Zeitsteuerung ist ein neuer Bestandteil des Dauerbetriebs. Fällt sie aus, werden Rückkehr und Löschung
  verspätet ausgeführt (nachgeholt), nicht ausgelassen; das Framework braucht dafür einen laufenden Worker im
  Prozess der Anwendung, und die Uhr ist eine Abhängigkeit, die das Framework über den `Clock`-Port bezieht (in Tests
  gesetzt).
- Negativ: Die Löschfrist von 90 Tagen ist eine konservative Setzung dieser Entscheidung; das Lastenheft verlangt nur,
  dass die Frist konfigurierbar und ihr Default dokumentiert ist. Ein anderer Wert ist eine Konfiguration, keine
  Änderung des Modells.
- Negativ: Beim Austritt werden die Zuordnungen im System entzogen, auch noch nicht begonnene Zuweisungen, und bei der
  Rückkehr nicht wiederhergestellt; eine Rückkehr bedeutet neue Zuweisungen, bei genehmigungspflichtigen Rollen über
  eine Zugriffsanfrage, sonst auch durch den Regelkatalog. Ruhende Beziehungen wirken erst nach einer Bestätigung durch
  eine unbeteiligte Person. Nach der Löschung entsteht in jedem Ziel ein neues Konto mit neuer externer Kennung; das
  gelöschte kehrt nicht zurück.
- Negativ: Der codierte Grund steht im append-only Audit
  ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)) und ist dort nach
  [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) nicht änderbar; ob das
  datenschutzrechtlich genügt, entscheidet die Einordnung des Datenschutzbeauftragten
  ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), und ein anderes Ergebnis
  ändert diese Entscheidung.
- Negativ: Die Wirkung im Ziel erlaubt einen Rückschluss auf den Grund (bei `LEFT` sind die Zuordnungen entzogen, bei
  Beurlaubung und Sperre nicht; `THR-026`,
  [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)). Ein Principal ohne zugeordnete
  Identität ist von anderen nur als Principal unterscheidbar, auch als Auslöser einer Sperre.
- Negativ: Nach einem Restore verzögert die Aufschubfrist (`LIFECYCLE_POST_RESTORE_DELAY`, 24 h) fällige Löschungen und
  datierte Übergänge außer dem Austritt, damit eine im Verlustfenster verlorene Änderung wiederholt werden kann.
- Folgepflicht: Die Berechtigung zum Aufheben einer Sperre ist der Systemrolle Security Officer vorbehalten
  ([ADR-0044](0044-vertrag-des-policy-ports.md)): Die Policy des Mandanten teilt sie zu, und wer die Rolle hält, nennt
  der Port der Systemrollen. Sie ist nicht der Security Owner, die Rolle im Projekt
  ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 1, Nr. 8 und Nr. 12).
- Negativ: Konten, die beim Löschen einer Identität nicht mehr verwaltet werden, bleiben in den Zielen; in einem
  freigegebenen Ziel kann ein Konto der Person aktiv bleiben, ein verwaltetes an einem entfernten und ein nicht
  verwaltetes in einem Ziel ohne je verwaltetes Konto. Wer einen Auftrag verwirft, muss ihn neu stellen, bevor
  die Identität gelöscht werden kann; bis dahin bleiben ihre Personendaten gespeichert. Ohne Drift-Prüfung bleibt ein
  im Ziel wieder aktiviertes Konto unbemerkt.
- Negativ: Lehnt ein Zielsystem die Reaktivierung eines Kontos ab (etwa Active Directory bei einem Konto ohne
  Passwort), endet der Auftrag im dauerhaften Fehler, und die Identität ist im System aktiv, ohne dass das Konto es
  ist.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Nach einem Restore kann ein vom System im Verlustfenster angelegtes Konto als nie verwaltet freigegeben werden und beim Löschen der Identität aktiv bleiben | `ARC-059` | Über „belegt nie verwaltet“ entscheiden allein die gespeicherten Datensätze; die Bestandsaufnahme zeigt das Konto als fremd, und [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) sagt nicht zu, dass dabei kein solches Konto aktiv ist | ein nach einem Restore so zurückgebliebenes Konto genutzt wird (Messgröße: ein Fall) |
| Zeitgesteuerte Übergänge brauchen bei der Ausführung keine Erlaubnis der Policy: Eine nach dem Setzen entzogene Berechtigung oder ein später aktiviertes Verbot hält einen vorgesehenen Übergang nicht auf (`THR-039`) | `ARC-060` | Berechtigung und Selbstausschluss gelten beim Setzen des Datums; der Übergang ist die Folge der gespeicherten Angabe und lässt sich durch ihr Entfernen verhindern | eine Anforderung verlangt, dass die Ausführung die Berechtigung der setzenden Person erneut prüft |
| Wer `identity.lifecycle.deactivate` hat, setzt den Grund `LEFT` und löst nach Ablauf der Frist die Löschung der Konten aus; eine Reaktivierung bis dahin macht es rückgängig, danach entstehen neue Konten (`THR-027`) | `ARC-059` | [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) verlangt die Wirkung je Grund; derselbe Austritt aus Datum oder Quelle wirkt ohne Person, eine zweite Person allein für den Grund widerspräche ihm; der Übergang steht mit Grund (`toReason`) und Principal (`actor`) im Audit als `LIFECYCLE_CHANGE`, die Outbox trägt beides nicht, `REACTIVATE` bis `deletionDueAt` nimmt ihn zurück; eine Minderung widerspräche dem datierten Austritt aus führenden Quellen | ein Konto nach einem unbemerkten Austritt gelöscht wurde (Messgröße: ein Fall) oder das Lastenheft eine zweite Person für `LEFT` verlangt |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Lebenszyklus-E2E mit steuerbarer Uhr | `LC-E2E-001` bis `LC-E2E-014` laufen in beiden Kompositionen des Nachweises gegen das Fake-Zielsystem und je Ziel gegen dessen Testinstanz; ein fehlender oder nicht ausführbarer Pflichtfall ist Exit 1 bzw. 2 ([`SPEC-234`](../../../spec/specification.md#spec-234--lebenszyklus-e2e-szenarien-und-gates)) | `make lifecycle-e2e-embedded`, `make lifecycle-e2e-distributed` |
| Identitäts-E2E | `IDN-E2E-006` bis `IDN-E2E-012`: Eintritt, Austritt, Wiedereintritt, Sperre mit fälligem Austritt, eigene Person und Zeitzone ([`SPEC-344`](../../../spec/specification.md#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates)) | `make identity-e2e-embedded`, `make identity-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `lifecycleCoverage` mit allen Szenario-IDs für `fake` und für jedes Ziel und `clock = FIXED`; ein fehlendes Feld oder eine fehlende ID bricht den Lauf mit Exit 2 | `make lifecycle-e2e-report` |
| Security-Negativtests | `SEC-20` (Vier-Augen-Regel), `SEC-21` (Grund erscheint in keinem Ziel, Log oder Fehler), `SEC-22` (kein vorzeitiges oder doppeltes Löschen), `SEC-38` (Datierung) und `SEC-39` (ruhende Beziehungen) bestehen in beiden Kompositionen des Nachweises ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kein Connector-Artefakt hat eine Abhängigkeit auf `open-iam-identity`; der generische Kern kennt den Lebenszyklus nicht ([`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) Nr. 1, [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber einen weiteren Grund, eine abweichende Wirkung je Grund oder einen weiteren zulässigen Wechsel des
  Grundes benennt ([`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ändert sich) oder
  einen anderen Default der Löschfrist verlangt;
- ein Anwender mit seinen Messwerten meldet, dass die Metrik `iam.lifecycle.due.age` bei ihm dauerhaft über dem
  Zweifachen von `LIFECYCLE_DUE_CHECK_INTERVAL` ([`SPEC-230`](../../../spec/specification.md#3-defaults-und-konstanten))
  liegt;
- die rechtliche Einordnung des Datenschutzbeauftragten
  ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) den codierten Grund im Audit
  nicht zulässt;
- ein Zielsystem den Grund für eine korrekte Umsetzung braucht (Messgröße: ein Port-Contract-Fixture, das nur mit einem
  Grund im Auftrag besteht);
- ein Löschvorgang durch die Zeitsteuerung als unbeabsichtigt bewertet wird oder `SEC-22` fehlschlägt;
- zu Nr. 3 (Mitwirkung in der Transaktion): nach einem Austritt besteht eine Zuweisung, eine Ausnahme, eine offene
  Zugriffsanfrage, ein über Anfragen entstandener Zugriff oder eine Vertretung der Identität fort, ein Austritt ist
  wegen der Menge der mitwirkenden Änderungen in einer Transaktion nicht abschließbar, oder `open-iam-identity` braucht
  eine Abhängigkeit auf ein mitwirkendes Modul (Messgröße: ein Fall);
- zu Nr. 8 (Löschen mit verwalteten Konten) über den Restore-Fall der Tabelle hinaus: eine Identität wird gelöscht,
  obwohl ein verwaltetes Konto in einem Ziel besteht, das weder gelöscht oder deaktiviert noch ausdrücklich freigegeben
  ist, in einem Ziel, dessen Konten das Löschen hindern (das Ziel `successfactors` hindert nach
  [`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) i) (4) in keinem Fall und zählt hier
  nicht); eine Freigabe nennt ein Ziel, in dem ein verwaltetes Konto der Identität bestand; oder eine ausgetretene
  Identität bleibt über die Löschfrist hinaus gespeichert, weil ein Ziel weder erreichbar noch entfernt ist
  (Messgröße: ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Zweck „kein Konto aktiv zwischen Sperre und Austritt“ beim Wechsel von `SECURITY_HOLD` nach `LEFT` statt bei der Reaktivierung (Nr. 2); Re-Evaluierungs-Trigger zu Nr. 3 und zu Nr. 8 über den Restore-Fall hinaus | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Trigger zu Nr. 8 nimmt das Ziel `successfactors` aus, dessen Konten das Löschen nie hindern; Hinweis, welche Nummern [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) berührt (Nr. 2, 4 und 8) | Review-Report [`2026-12-02-adr-paket-iam.md`](../../reviews/2026-12-02-adr-paket-iam.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Nachzug, weiter Proposed: hingenommene Bedrohung `THR-027` (Löschen durch Berechtigte) | — |
| 2026-12-03 | Nachzug nach Review, weiter Proposed: `THR-027` nennt das Audit statt der Outbox als Weg des Betreibers | — |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
