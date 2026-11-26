# ADR-0026: Lebenszyklus der Identität, Gründe und Löschfrist

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-QA-32`](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0009](0009-zentraler-business-logic-catalog.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)

**Schärft:** [`ARC-059`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-060`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis),
[`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag),
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben),
[`SPEC-224`](../../../spec/spezifikation.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[`SPEC-225`](../../../spec/spezifikation.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-226`](../../../spec/spezifikation.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist),
[`SPEC-227`](../../../spec/spezifikation.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus),
[`SPEC-228`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-229`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-230`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-231`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-232`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-233`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-234`](../../../spec/spezifikation.md#spec-234--lebenszyklus-e2e-szenarien-und-gates),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)

## Kontext

[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) verlangt für jede Identität einen
Lebenszyklus mit den Zuständen `ACTIVE`, `DISABLED` und `DELETED`, für `DISABLED` einen Pflichtgrund aus einer
geschlossenen, codierten Menge (`LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`) und eine Löschfrist, die mit dem Austritt
beginnt. Jeder Grund wirkt anders auf die Konten in den Zielen: Der Austritt entzieht die Zuordnungen und löscht die
Konten nach der Frist, Beurlaubung und Sicherheitssperre erhalten die Zuordnungen, löschen nie und enden durch ein
Rückkehrdatum bzw. durch den Security Officer. Bisher kannte nur der Connector einen Sollzustand je Zielkonto (`ACTIVE`,
`DISABLED`, `DELETED`, [`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10);
„Verlassen“ war ein Ereignis, das der Katalog in einen Sollzustand übersetzte. Der Lebenszyklus der Person war nirgends
modelliert, und die Abgrenzung zwischen Austritt, Beurlaubung und Sperre, die Frist und das Aufheben durch eine zweite
Person hatten keinen Ort.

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
codiert fest ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)), und die Vier-Augen-Regel braucht
den Auslöser der Sperre als Wert, nicht als Konvention.

Entscheidungsdruck: Ohne eigenes Modell müsste entweder jeder Connector den Grund kennen (Verstoß gegen
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), oder die Wirkung je Grund wäre
eine Setzung im Ereignisstrom ohne prüfbaren Zustand. Eine Fehlentscheidung betrifft Konten, die gelöscht werden.

## Entscheidung

Wir wählen **Zustand und Grund als Datensatz der Identität im Modul `open-iam-identity`, die Ableitung des Sollzustands
je Zielkonto in der Sollzustandsberechnung der Provisioning-Komponente und die Zeitsteuerung als idempotenten Worker mit
Compare-and-Set**
([`SPEC-224`](../../../spec/spezifikation.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[`SPEC-225`](../../../spec/spezifikation.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-226`](../../../spec/spezifikation.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist)).

1. **Datensatz.** Je Identität genau ein `IdentityLifecycle` mit `state`, `reason`, `returnDate`, `since`,
   `deletionDueAt` und `holdTriggeredBy`; autoritativer Writer sind allein die Use Cases des Moduls und die
   Zeitsteuerung. Der Grund ist ein Code ohne Freitext; der Regelkatalog liest den Zustand, nie den Grund.
2. **Übergänge.** Eine geschlossene Menge (`DEACTIVATE`, `CHANGE_REASON`, `SET_RETURN_DATE`, `REACTIVATE`, `RETURN_DUE`,
   `DELETE_DUE`), je mit eigener Berechtigung. Das Aufheben einer Sicherheitssperre und der Wechsel von `SECURITY_HOLD`
   nach `LEFT` verlangen die Berechtigung des Security Officers und einen anderen Principal als den Auslöser der Sperre
   ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben) Nr. 8). Zulässig sind drei Wechsel des
   Grundes; jeder andere verlangt zuerst die Reaktivierung, damit zwischen einer Sperre und dem Austritt kein Konto
   aktiv wird.
3. **Ableitung.** Zustand und Grund bestimmen Zuordnungen und Sollzustand des Kontos je Ziel nach einer festen Tabelle.
   Sie ist keine Regel des Katalogs, weil die Wirkung je Grund im Lastenheft festliegt und kein kundenspezifischer
   Entscheid ist; die Zuordnungen liefern der Katalog und die wirksamen Zuweisungen mit den Berechtigungen ihrer Rollen
   ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)). Der Connector erhält den Sollzustand `ACTIVE`,
   `DISABLED` oder `DELETED` und die Zuordnungen, nie den Grund; `DELETED` entsteht je Ziel nur, wo der Gegenstand das
   Löschen kennt und `allowDelete` gilt, sonst bleibt das Konto deaktiviert bzw. die Zuordnung entzogen. Aufträge
   desselben Paars aus Identität und Ziel laufen in der Folge der Versionen; ein überholter Auftrag hat keine
   Zielwirkung mehr, ein wartender wird verworfen, und einer in Quarantäne kann nur verworfen, nicht wieder aufgenommen
   werden. Nach der Rückkehr aus `DELETED` legt ein Auftrag je Ziel, für das der Sollzustand ein Konto verlangt, ein
   neues Konto an ([`SPEC-225`](../../../spec/spezifikation.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund)
   Nr. 3 und Nr. 6).
4. **Zeitsteuerung.** Fälligkeit ist eine Bedingung (`now` ≥ `dueAt`), kein Zeitfenster; der Lauf nach einem Ausfall
   holt Fälliges nach, jeder Übergang ist ein Compare-and-Set auf die `version`, und `deletionDueAt` wird beim Übergang
   gespeichert, sodass eine spätere Änderung der Löschfrist bestehende Fristen nicht verkürzt. Nach einem Restore wartet
   `DELETE_DUE` `LIFECYCLE_POST_RESTORE_DELAY`.
5. **Löschfrist.** Der Default ist `LIFECYCLE_DELETION_PERIOD` = 90 Tage, konfigurierbar in ganzen Tagen, mindestens 1;
   der Wert ist eine konservative Setzung dieser Entscheidung und keine Vorgabe aus einer Rechtsvorschrift.
6. **Audit und Datenschutz.** Jeder Übergang erzeugt `LIFECYCLE_CHANGE` mit Zustand vorher und nachher, Grund,
   Rückkehrdatum und Auslöser; der Grund steht nur im Datensatz und codiert im Audit, nie im Auftrag, im
   Outbox-Ereignis, im Ziel, im Log oder in einer Fehlerantwort
   ([`SPEC-227`](../../../spec/spezifikation.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Zustand und Grund an der Identität, Ableitung in der Sollzustandsberechnung, Zeitsteuerung als Worker (**gewählt**) | Ein abfragbarer Zustand je Person; die Connectoren bleiben ohne Grund und unverändert; Zustand, Audit, Outbox und Aufträge in einer Transaktion; Frist, Rückkehrdatum und Vier-Augen-Regel haben einen Datensatz als Anker; läuft ohne zusätzliche Infrastruktur | Ein neuer Datensatz und ein neuer Dauerbetriebsbestandteil (Zeitsteuerung); die feste Ableitung ist nicht kundenspezifisch änderbar |
| B — Sollzustand nur je Zielkonto im Connector, „Verlassen“ als Ereignis des Katalogs (Stand vor dieser Entscheidung) | Kein neues Modell; der Connector kennt `ACTIVE`, `DISABLED`, `DELETED` bereits | Die Person hat keinen Zustand; Austritt, Beurlaubung und Sperre sind nicht zu unterscheiden; die Frist und das Rückkehrdatum haben keinen Anker; die Vier-Augen-Regel ist nicht prüfbar; „Reaktivieren“ bezöge sich auf ein Konto statt auf die Person |
| C — Rein ereignisbasiert ohne Zustand: Ereignisse für Austritt, Rückkehr, Sperre und Aufheben, der Katalog leitet aus der Folge ab | Passt zur Outbox; kein Datensatz | Der Zustand ist nur aus der Ereignisfolge rekonstruierbar, der Relay der Outbox sichert keine Reihenfolge der Veröffentlichung zu ([`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge)); die Zeitsteuerung braucht trotzdem einen Zustand je Identität; nach einem Restore ist die Folge unvollständig |
| D — Ein HR-Quellsystem führt, das System liest den Zustand | Eine Quelle der Wahrheit für Beschäftigung | [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) schließt die Anbindung eines HR-Quellsystems aus; die Anwendung bräuchte ein Fremdsystem; eine Sicherheitssperre stammt nicht aus dem Personalwesen; die Abnahme hinge an einem System des Auftraggebers |
| E — Gründe als Freitext | Flexibel, kein Katalog der Gründe | Beurlaubung, Elternzeit oder Sperre stünden als Personendaten im Audit, in Logs und Fehlermeldungen ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); die Wirkung je Grund ist nicht ableitbar; die Auswertung der Fristen ist nicht möglich |
| F — Zustand und Grund an der Identität, die Ableitung als kundenspezifische Regel des Katalogs | Volle Konfigurierbarkeit im Sinn von [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik); der Katalog erklärt die Entscheidung | Die Wirkung je Grund legt das Lastenheft fest; eine Fehlkonfiguration löscht Konten oder lässt eine Gesperrte aktiv; der Katalog würde den Grund lesen und in Decision Traces und Simulationen tragen |

## Konsequenzen

- Positiv: Der Zustand einer Identität ist abfragbar und auditiert; Austritt, Beurlaubung und Sperre sind
  unterscheidbar, und der Connector-Vertrag
  ([`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag)) bleibt unverändert.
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
  eine Zugriffsanfrage, sonst auch durch den Regelkatalog. Nach der Löschung entsteht in jedem Ziel ein neues Konto mit
  neuer externer Kennung; das gelöschte kehrt nicht zurück.
- Negativ: Der codierte Grund steht im append-only Audit
  ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)) und ist dort nach
  [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) nicht änderbar; ob das
  datenschutzrechtlich genügt, entscheidet die Einordnung des Datenschutzbeauftragten
  ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), und ein anderes Ergebnis
  ändert diese Entscheidung.
- Negativ: Die Wirkung im Ziel erlaubt einen Rückschluss auf den Grund (bei `LEFT` sind die Zuordnungen entzogen, bei
  Beurlaubung und Sperre nicht), und eine Person mit zwei Principals kann die Vier-Augen-Regel umgehen; beides steht als
  Restrisiko in `THR-025` und `THR-026` ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)).
- Negativ: Nach einem Restore verzögert `LIFECYCLE_POST_RESTORE_DELAY` (24 h) fällige Löschungen, damit eine im
  Verlustfenster verlorene Reaktivierung wiederholt werden kann.
- Folgepflicht: Die Berechtigung `identity.lifecycle.release-hold` gehört im Mandanten der Systemrolle Security Officer
  (`security-officer`); deren Zuteilung legt die Policy des Mandanten fest
  ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)). Sie steht außerhalb des Rollenkatalogs
  ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)) und ist nicht der Security Owner, die Rolle im
  Projekt ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben) Nr. 1 und Nr. 12).
- Negativ: Lehnt ein Zielsystem die Reaktivierung eines Kontos ab (etwa Active Directory bei einem Konto ohne
  Passwort), endet der Auftrag im dauerhaften Fehler, und die Identität ist im System aktiv, ohne dass das Konto es
  ist.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Lebenszyklus-E2E mit steuerbarer Uhr | `LC-E2E-001` bis `LC-E2E-014` laufen in beiden Kompositionen des Nachweises gegen das Fake-Zielsystem und je Ziel gegen dessen Testinstanz; ein fehlender oder nicht ausführbarer Pflichtfall ist Exit 1 bzw. 2 ([`SPEC-234`](../../../spec/spezifikation.md#spec-234--lebenszyklus-e2e-szenarien-und-gates)) | `make lifecycle-e2e-embedded`, `make lifecycle-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `lifecycleCoverage` mit allen Szenario-IDs für `fake` und für jedes Ziel und `clock = FIXED`; ein fehlendes Feld oder eine fehlende ID bricht den Lauf mit Exit 2 | `make lifecycle-e2e-report` |
| Security-Negativtests | `SEC-20` (Vier-Augen-Regel), `SEC-21` (Grund erscheint in keinem Ziel, Log oder Fehler) und `SEC-22` (kein vorzeitiges oder doppeltes Löschen) bestehen in beiden Kompositionen des Nachweises ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kein Connector-Artefakt hat eine Abhängigkeit auf `open-iam-identity`; der generische Kern kennt den Lebenszyklus nicht ([`SPEC-150`](../../../spec/spezifikation.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) Nr. 1, [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber einen weiteren Grund, eine abweichende Wirkung je Grund oder einen weiteren zulässigen Wechsel des
  Grundes benennt ([`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ändert sich) oder
  einen anderen Default der Löschfrist verlangt;
- die Metrik `iam.lifecycle.due.age` in zwei aufeinanderfolgenden Releases im Probebetrieb über dem Zweifachen von
  `LIFECYCLE_DUE_CHECK_INTERVAL` ([`SPEC-230`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) liegt;
- die rechtliche Einordnung des Datenschutzbeauftragten
  ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) den codierten Grund im Audit
  nicht zulässt;
- ein Zielsystem den Grund für eine korrekte Umsetzung braucht (Messgröße: ein Port-Contract-Fixture, das nur mit einem
  Grund im Auftrag besteht);
- ein Löschvorgang durch die Zeitsteuerung als unbeabsichtigt bewertet wird oder `SEC-22` fehlschlägt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
