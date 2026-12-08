# ADR-0081: Hingenommene Bedrohungen der Zustellung im Prozess, der Korrelation und der Vorgänge

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-08`](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0011](0011-threat-modeling-und-security-architecture.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)

**Schärft:** [`ARC-057`](../../../spec/architecture.md#arc-057),
[`ARC-003`](../../../spec/architecture.md#arc-003),
[`ARC-004`](../../../spec/architecture.md#arc-004),
[`ARC-008`](../../../spec/architecture.md#arc-008),
[`ARC-056`](../../../spec/architecture.md#arc-056),
[`ARC-058`](../../../spec/architecture.md#arc-058),
[`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port),
[`SPEC-455`](../../../spec/specification.md#spec-455--observability-port),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter),
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Das Bedrohungsregister führt die Zustellung im Prozess, die vorgemerkten und erwarteten Ereignisse, die Form der
Korrelationskennung, die Abweisung eines manipulierten aktiven Stands, die Wiederaufnahme eines Neuberechnungsauftrags,
die Workflow-Engine, das Signal der Prüfpunkte und ihren Schlüsselbestand. Zehn Bedrohungen bleiben, nachdem die
Gegenmaßnahmen der Spezifikation gelten, fünf davon mit der Stufe „Hoch“ (`THR-068`, `THR-071`, `THR-073`, `THR-075`,
`THR-076`). Diese ADR nimmt sie hin; der Ausgang „akzeptiert“ gilt erst mit ihrer Annahme. Grenze ist je Zeile die
Komponente aus `Schärft:`. Die Bedrohung des versehentlich gebundenen Messaging-Adapters
(`THR-066`) gehört nicht hierher: Ihren Weg zurück entscheidet
[ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md).

- **Verbraucher im Prozess (`THR-064`, `THR-065`).** Ohne Messaging-Adapter stellt das Framework im Prozess zu, mit
  derselben Hülle wie über einen Adapter, mindestens einmal und erneut, solange ein Verbraucher nicht annimmt; ein
  Verbraucher, der dauerhaft nicht annimmt, hält keine Instanz auf, und jeder gescheiterte Versuch wird gezählt und
  protokolliert ([LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 2, Nr. 3 d) und e)).
- **Korrelationskennung (`THR-067`, `THR-068`).** Eine UUID ist die Kennung, solange nichts anderes festgelegt ist
  ([LH-FA-08](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)); ein
  wartender Schritt ordnet ein Ereignis über Mandant, Typ und Kennung der Instanz zu
  ([`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
  Nr. 6).
- **Erwartete Ereignisse (`THR-069`).** Das Framework hält jedes verarbeitete Ereignis je `eventId` einmal fest, gleich
  ob eine Definition oder Instanz darauf wartet (Nr. 6 c)), weil ein erwartetes Ereignis gleich zählt, ob es vor
  oder nach dem Beginn der Instanz verarbeitet wird
  ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), „Warten auf ein Ereignis“).
- **Abweisungen (`THR-072`).** Die Prüfung beim Laden weist einen Vorgang gegen einen veränderten aktiven Stand ab und
  hält die Abweisung als Ereignis `RULE_PACKAGE_CHANGE` fest
  ([`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis) d) und i)).
- **Wiederaufnahme (`THR-071`).** Sie verlangt `recalculation.resume` und `object.read`, wählt den Wert nicht und
  unterliegt beim Zurückschreiben der Prüfung auf Vorteile mit den Urhebern des Auftrags und den Entscheidenden
  ([`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job) f) und h),
  [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).
- **Workflow-Engine (`THR-073`).** Die Engine ruft `advance`, `wake` und `cancel`; das Framework führt jeden Schritt,
  den Zustand, die Fristen und das Audit, die Engine sorgt allein für den dauerhaften Aufruf
  ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 2, Nr. 3 und Nr. 9).
- **Signal der Prüfpunkte (`THR-075`).** Jeder Prüfpunkt und jeder gescheiterte Versuch der Signatur erzeugt Metrik und
  Logeintrag; der Betreiber hält die letzte Nummer außerhalb der Datenhaltung fest
  ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)
  Nr. 2 e), Nr. 3 und Nr. 4 e)).
- **Schlüsselbestand der Prüfpunkte (`THR-076`).** Der Betreiber führt Bestand und Verwahrung der Schlüssel je Mandant;
  die Prüfung verifiziert allein mit dem Bestand des Mandanten
  ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)
  Nr. 4 b), Nr. 6 und Nr. 7).

Annahmen, die die Entscheidung tragen: Ein Verbraucher im Prozess ist Code der Anwendung in der gemeinsamen JVM, die
das Framework nicht trennt (`THR-010`); der Betreiber legt die Form der Korrelationskennung ausdrücklich fest und
verantwortet, dass sie keine Personendaten trägt; Voraussetzung eines manipulierten aktiven Stands ist ein
Schreibzugriff auf die Datenhaltung (`THR-011`); Code im selben Prozess, der `ProcessStepPort` ruft, ist Code der
Anwendung (`THR-010`); die Nummer des jüngsten Prüfpunkts hält der Betreiber außerhalb der Datenhaltung fest, und
Bestand und Verwahrung der Schlüssel sind seine Pflicht.

## Entscheidung

Wir wählen **hinzunehmen, dass diese zehn Eigenschaften der entschiedenen Mechanik bleiben, und keine Mechanik zu
ändern**. Die Gegenmaßnahmen der Spezifikation gelten; was sie nicht verhindern, nennt die Tabelle.

**Stufe und Weg nach [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).**
Die Stufe der Register-Zeile ist die inhärente, das Risiko ohne Gegenmaßnahme
([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)); `THR-068`, `THR-071`, `THR-073`,
`THR-075` und `THR-076` stehen auf „Hoch“. Das Lastenheft verlangt für eine als hoch oder kritisch eingestufte
Bedrohung eine geprüfte Gegenmaßnahme oder eine ausdrückliche, befristete Risikoakzeptanz des Security Owners
(höchstens 90 Tage, einmal um höchstens 90 Tage verlängerbar, durch Signatur nachgewiesen). Die geprüfte
Gegenmaßnahme ist je Zeile das Paar aus Maßnahme und Pflichtfall (`SEC-91`, `SEC-94`, `SEC-95`, `SEC-97`, `SEC-98`).
Die Hinnahme dieser ADR ist **keine Risikoakzeptanz** und ersetzt keine: Sie hält fest, dass das Framework den Rest
nicht beseitigt und warum das tragbar ist. Ob `residualRisk` nach bestandenem Fall hoch bleibt, entscheidet der
Security Owner nach [`SPEC-039`](../../../spec/specification.md#spec-039--threat-record): Setzt er es herab,
entfällt die Sperre; bleibt es hoch, blockiert das Release-Gate, bis eine Risikoakzeptanz nach
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) vorliegt
([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess) Nr. 4). Diese ADR setzt weder Stufe
noch Datum noch Person; die Entscheidung je Zeile steht aus. Die Hinnahme gilt bis zum Eintreten ihres Triggers, die
Frist der Risikoakzeptanz ist davon getrennt.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| (a) Verbraucher im Prozess erhält die Ereignisse aller Mandanten ohne Sicherheitskontext (`THR-064`) | `ARC-057` | [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt dieselbe Hülle wie über einen Messaging-Adapter, sie trägt die `tenantId`, aber keine Werte, Pseudonyme, Namen, Begründungen und Urheber ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), „Inhalt der Ereignisse“); der Verbraucher ist Code der Anwendung in derselben JVM (`THR-010`), ein Filter an der Zustellung trennte ihn nicht von sich selbst | ein Ereignistyp Werte oder Urheber trägt, oder ein Betreiber meldet, dass ein Verbraucher im Prozess ein Ereignis eines Mandanten verarbeitete, dessen Daten er nicht sehen durfte (Messgröße: ein Fall) |
| (b) Nicht annehmender Verbraucher lässt die offenen Zeilen der Outbox wachsen (`THR-065`) | `ARC-057` | [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt erneute Zustellung, solange ein Verbraucher nicht annimmt, und zählt und protokolliert jeden gescheiterten Versuch; eine Obergrenze verwürfe Ereignisse, die [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) zusagt; die Verzögerung trifft allein diesen Verbraucher | die Datenhaltung läuft durch offene Zeilen eines Verbrauchers voll (Messgröße: ein Fall), oder das Lastenheft verlangt eine Höchstzahl |
| (c) Andere Form der Korrelationskennung lässt Personendaten in Ereignisse, Audit und Protokoll gelangen (`THR-067`) | `ARC-008` | Die Form gilt allein nach ausdrücklicher Festlegung des Betreibers bei der Initialisierung (ohne sie nur UUID, [LH-FA-08](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)), und seine Umgebung vergibt die Kennungen; ein Muster erkennt Personendaten in einem Zeichenvorrat nicht ohne Fehltreffer ([LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); Zeichenvorrat und Höchstlänge prüft das Framework vor jedem Zugriff | eine Kennung mit Personenbezug taucht in Audit oder Ereignis auf (Messgröße: ein Fall) |
| (d) Fremde Korrelationskennung erfüllt einen Warteschritt (`THR-068`, Hoch) | `ARC-004` | Die Zuordnung über die Kennung ist die entschiedene Mechanik ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), Prozess-Adapter nennt allein Mandant, Instanz und Kennung); ein Ereignis zählt allein im Mandanten, nur nach dem auslösenden und für höchstens einen Schritt, es verlangt die Berechtigung der Handlung, die es erzeugt, und der Urheber geht in die `causes` der Instanz ein, sodass die Prüfung auf Vorteile mit ihm rechnet | ein fremdes Ereignis hat eine Freigabe in einem Warteschritt ersetzt (Messgröße: ein Fall) |
| (e) Bestand erwarteter Ereignisse wächst mit den Ereignissen je Frist (`THR-069`) | `ARC-004` | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) lässt ein erwartetes Ereignis gleich zählen, ob vor oder nach dem Beginn der Instanz; das setzt den Eintrag je Ereignis voraus, nicht nur für wartende Typen; der Eintrag trägt nur die Felder von `ExpectedEvent`, läuft nach `EVENT_CAUSES_RETENTION` ab, und ein Worker entfernt ihn, auch im gesperrten Mandanten | ein Betreiber meldet den Bestand erwarteter Ereignisse als Ursache von Speicher- oder Laufzeitproblemen der Datenhaltung (Messgröße: ein Fall mit Zählung der Einträge je Mandant), oder `EVENT_CAUSES_RETENTION` wird über die Voreinstellung von 30 Tagen ([`SPEC-418`](../../../spec/specification.md#3-defaults-und-konstanten)) angehoben |
| (f) Audit-Ereignis je abgewiesenem Vorgang ohne Obergrenze (`THR-072`) | `ARC-056` | Voraussetzung ist ein Schreibzugriff auf die Datenhaltung (`THR-011`), der mehr erreicht; die Abweisung festzuhalten ist die Zusage der Prüfung ([LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), Audit-Integrität), eine Verdichtung schwiege über Abweisungen | ein Betrieb verliert Platz durch solche Ereignisse (Messgröße: ein Fall) |
| (g) Wiederaufnahme eines Neuberechnungsauftrags nützt einer anderen Person, ohne dass die Urheber des Auftrags beide verbinden (Absprache zweier Personen) (`THR-071`, Hoch) | `ARC-003` | Die Wiederaufnahme wählt den Wert nicht, sie verlangt `recalculation.resume` und ist auditiert; das Zurückschreiben unterliegt der Prüfung auf Vorteile mit den Urhebern des Auftrags und den Entscheidenden ([`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job) f) und h)). Was bleibt, ist die Absprache zweier Personen; [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md) nimmt hin, dass zwei zusammenwirkende Personen durch die Vier-Augen-Regeln kommen, nennt aber die Wiederaufnahme nicht, deshalb steht sie hier | eine Anforderung eine Erkennung abgesprochener Handlungen verlangt, oder eine Absprache zu einem nicht gewollten Recht führt (Messgröße: ein Fall; der Wortlaut von [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)) |
| (h) Workflow-Engine verzögert fällige Schritte; Code im selben Prozess ruft `ProcessStepPort` (`THR-073`, Hoch) | `ARC-004` | Die Aufteilung überlässt der Engine allein den Aufruf; Zustand, Fristen, Versuche und Audit führt das Framework, ein früher oder doppelter Aufruf ist `WAIT` ohne Wirkung, und eine Engine, die nicht aufruft, lässt Schritte ruhen, ohne einen Zustand oder eine Entscheidung zu ändern ([`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port) Nr. 2, Nr. 3 b) und Nr. 8); Code im selben Prozess ist Code der Anwendung (`THR-010`) und bewirkt allein, was nach dem Zustand der Instanz fällig ist (Nr. 9) | ein Betreiber meldet fällige Schritte, die die Engine über die Frist des Schritts hinaus nicht aufruft (Messgröße: ein Fall), oder ein Aufruf von `ProcessStepPort` ändert einen Zustand, den der Zustand der Instanz nicht fällig machte |
| (i) Meldung der Prüfpunkte fehlt: Hält der Betreiber die letzte Nummer nicht außerhalb der Datenhaltung fest, bleibt das Löschen des jüngsten Prüfpunkts unerkannt; mit Adapter entfallen bei nicht erreichbarem Empfänger und vollem Puffer Metrik, Logeintrag und Alter zugleich (`THR-075`, Hoch) | `ARC-056`, `ARC-058` | Die Nummer festzuhalten ist Pflicht des Betreibers, und mit ihr erkennt die Prüfung die Kürzung als `CHECKPOINT_NEWEST_MISSING`; der Port wartet nie auf den Empfänger und verwirft bei Überlauf, damit der Ausfall des Empfängers die Anwendung nicht hält ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 2 e) und Nr. 4 e), [`SPEC-455`](../../../spec/specification.md#spec-455--observability-port) Nr. 4); ohne Adapter geht der Logeintrag an `System.Logger` | ein Betreiber meldet einen Prüfpunkt oder einen Signaturausfall, der wegen fehlender Nummer oder verworfenen Exports ohne Meldung blieb (Messgröße: ein Fall) |
| (j) Wer Datenhaltung, Schlüssel und Verifikation zugleich beherrscht, oder einen Schlüssel in den Bestand des Mandanten legt, und das Fenster ab `compromisedFrom` (`THR-076`, Hoch) | `ARC-056` | Die Erkennbarkeit gilt nur, wenn Signaturschlüssel und Verifikation dem Administrator der Datenhaltung entzogen sind; Bestand und Verwahrung der Schlüssel sind Pflicht des Betreibers, die Prüfung verifiziert allein mit dem Bestand des Mandanten, und das Fenster ab `compromisedFrom` weist sie als `KEY_COMPROMISED_WINDOW` aus ([`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 4 b), Nr. 6 und Nr. 7) | ein Betreiber meldet einen Prüfpunkt mit einem Schlüssel, den er nicht angelegt hat, oder ein Kompromittierungsfenster, das die Prüfung nicht auswies (Messgröße: ein Fall) |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festschreiben | Kein Aufwand | Die Restrisiken stehen im Register ohne Ausgang; [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) verlangt für eine als hoch oder kritisch eingestufte Bedrohung eine geprüfte Gegenmaßnahme oder eine ausdrückliche, befristete Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal um höchstens 90 Tage verlängerbar), und nach dem Regelwerk braucht jede Bedrohung einen Ausgang |
| B — Obergrenze oder Verdichtung je Quelle (Zeilen, Einträge, Audit-Ereignisse) | Begrenzt das Wachstum | Verwirft Ereignisse, die [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) zusagt, oder verschweigt Abweisungen; die Obergrenze wäre eine neue Zusage und braucht das Lastenheft |
| C — Verbraucher je Mandant mit gefilterter Hülle | Der Verbraucher sähe allein seinen Mandanten | Verlässt die Hülle des Brokers ([LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen): dieselbe Hülle); trennt keinen Code derselben JVM von sich selbst (`THR-010`) |
| D — Kennung gegen Muster prüfen | Fängt offensichtliche Personendaten | Fehltreffer in beide Richtungen; ein Muster erkennt Personenbezug nicht, es ersetzte die Verantwortung des Betreibers durch eine Scheinprüfung |
| E — Warteschritte an Urheber oder Objekt binden | Ein fremdes Ereignis erfüllte keinen Schritt | Ändert die entschiedene Mechanik und braucht eine eigene Entscheidung; ein Prozess wartet gerade auf Ereignisse anderer Handelnder |
| F — Vormerken nur für wartende Typen | Kleinerer Bestand | Verliert Ereignisse, die vor einer später angelegten Instanz entstanden, und bricht „vor oder nach dem Beginn“ |
| **G — Hinnehmen und festschreiben** | Folgt dem Lastenheft ohne Änderung; jede Gegenmaßnahme der Spezifikation bleibt; Betreiber erhält die Pflichten | Zehn Restrisiken bleiben stehen, fünf davon mit der Stufe „Hoch“, für die der Security Owner `residualRisk` herabsetzt oder eine Risikoakzeptanz führt; zwei (b, e) wachsen ohne Obergrenze und verlangen Beobachtung durch den Betreiber |

## Konsequenzen

- Positiv: Keine Zusage des Lastenhefts ändert sich; kein neuer Aufruf, kein neuer Zustand.
- Negativ: Ein Verbraucher im Prozess sieht alle Mandanten; offene Zeilen und erwartete Ereignisse haben keine
  Obergrenze der Zahl; eine Kennung mit Personenbezug oder ein fremdes Ereignis im Mandanten erkennt das Framework
  nicht; ein manipulierter Stand erzeugt je Vorgang ein Audit-Ereignis; eine Wiederaufnahme zu Gunsten einer anderen
  Person nach Absprache, eine Engine, die Schritte verzögert, fehlende Meldungen der Prüfpunkte bei verworfenem
  Export und ein Schlüssel im Bestand des Mandanten bleiben bestehen.
- Offen: Für `THR-068`, `THR-071`, `THR-073`, `THR-075` und `THR-076` (Stufe „Hoch“) setzt der Security Owner
  `residualRisk` herab oder führt eine befristete Risikoakzeptanz; bleibt `residualRisk` hoch, blockiert das
  Release-Gate ([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess) Nr. 4).
- Folgepflicht: Die Anwenderdokumentation nennt dem Betreiber die Grenzen (`komposition.md` bei (a) bis (e), (g)
  und (h), `regelpakete.md` bei (f), `betrieb-audit.md` bei (i) und (j)); der Betreiber alarmiert auf
  `blf.events.delivery.failed` und auf das Ausbleiben der Metrik der Prüfpunkte.

## Fitness Function (falls maschinell prüfbar)

Geprüft ist, was die Gegenmaßnahmen halten; die hingenommene Eigenschaft selbst hat keinen Fall.

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtests | `SEC-87` (a): Hülle byte-gleich, ohne Canary, Pseudonym und Urheber; ein Verbraucher eines anderen Typs erhält nichts | `make security-negative-test` |
| Security-Negativtests | `SEC-88` (b): jede Zeile bleibt mit Inhalt, Zähler und `WARN` je Versuch, nichts verworfen, B und wartende Instanz laufen weiter | `make security-negative-test` |
| Security-Negativtests | `SEC-90` (c): Kennung außerhalb der Form `SCHEMA_VALIDATION_FAILED`, ohne Festlegung allein UUID | `make security-negative-test` |
| Security-Negativtests | `SEC-91` (d): Mandant B setzt die Instanz in A nicht fort, ein Ereignis vor dem auslösenden zählt nicht, jedes erfüllt höchstens einen Schritt | `make security-negative-test` |
| Security-Negativtests | `SEC-92` (e): je `eventId` ein Eintrag mit allein den Feldern von `ExpectedEvent`, nach der Frist entfernt, auch im gesperrten Mandanten | `make security-negative-test` |
| Security-Negativtests | `SEC-94` (g): Wiederaufnahme, deren Zurückschreiben einem Urheber des Auftrags nützt, ergibt `UndeterminedValue` ohne Erlaubnis; Gegenprobe ohne Vorteil schreibt den Wert | `make security-negative-test` |
| Security-Negativtests | `SEC-95` (h): früher oder doppelter Aufruf von `advance` ist `WAIT` ohne Wirkung, gleichzeitige führen einen Schritt aus, unbekannt und gelöscht ist `DONE`; `ARCH-NEG-20` | `make security-negative-test` |
| Security-Negativtests | `SEC-97` (i): ohne Adapter Logeintrag je Prüfpunkt und je gescheiterter Signatur, Kürzung als `CHECKPOINT_NEWEST_MISSING` | `make security-negative-test` |
| Security-Negativtests | `SEC-98` (j): Prüfpunkt mit dem Schlüssel eines anderen Mandanten und mit gleicher `keyId` bei anderem Schlüssel ist `MANIPULATION`; leerer Bestand oder werfender Port ergibt keinen Prüfpunkt | `make security-negative-test` |
| Security-Negativtests | `SEC-02` (f): nach Änderung des gespeicherten Stands je abgewiesenem Vorgang `RULE_PACKAGE_CHANGE` mit `LOADED` und `REJECTED`, keine Auswertung | `make security-negative-test` |

Was kein Fall prüft: dass ein Verbraucher im Prozess seine Mandanten trennt (a); eine Obergrenze oder ein Alarm auf die
Zahl offener Zeilen (b) und des Bestands erwarteter Ereignisse (e), und dass er die Datenhaltung nicht belastet; dass
eine Kennung der erlaubten Form keine Personendaten trägt (c); dass ein Ereignis im Mandanten, dessen Auslöser die
Kennung kennt, keinen Schritt erfüllt (d); dass die Zahl der Audit-Ereignisse je Abweisung begrenzt ist (f); dass eine
Wiederaufnahme nach Absprache zweier Personen nicht zu einem Recht führt (g); dass die Engine fällige Schritte ruft und
dass Code im selben Prozess `ProcessStepPort` nicht ruft (h); dass die Meldung der Prüfpunkte mit Adapter bei
verworfenem Export ankommt und dass der Betreiber die Nummer außerhalb der Datenhaltung festhält (i); dass ein
Schlüssel im Bestand des Mandanten von ihm stammt und dass Datenhaltung, Schlüssel und Verifikation nicht zugleich
beherrscht werden (j). Die Fälle belegen die Gegenmaßnahmen, nicht die Tragbarkeit; beide trägt der
Re-Evaluierungs-Trigger.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Ereignistyp Werte oder Urheber trägt oder ein Betreiber meldet, dass ein Verbraucher im Prozess ein Ereignis
  eines Mandanten verarbeitete, dessen Daten er nicht sehen durfte (a);
- die Datenhaltung durch offene Zeilen eines Verbrauchers vollläuft oder das Lastenheft eine Höchstzahl verlangt (b);
- eine Kennung mit Personenbezug in Audit oder Ereignis auftaucht (c);
- ein fremdes Ereignis eine Freigabe in einem Warteschritt ersetzt hat (d);
- ein Betreiber den Bestand erwarteter Ereignisse als Ursache von Speicher- oder Laufzeitproblemen der Datenhaltung
  meldet oder `EVENT_CAUSES_RETENTION` über die Voreinstellung von 30 Tagen angehoben wird (e);
- ein Betrieb durch Audit-Ereignisse abgewiesener Vorgänge Platz verliert (f);
- eine Anforderung eine Erkennung abgesprochener Handlungen verlangt oder eine Absprache zu einem nicht gewollten Recht
  führt (g, der Wortlaut von [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md));
- ein Betreiber fällige Schritte meldet, die die Engine über die Frist des Schritts hinaus nicht aufruft, oder ein
  Aufruf von `ProcessStepPort` einen Zustand ändert, den der Zustand der Instanz nicht fällig machte (h);
- ein Betreiber einen Prüfpunkt oder Signaturausfall meldet, der wegen fehlender Nummer oder verworfenen Exports ohne
  Meldung blieb (i);
- ein Betreiber einen Prüfpunkt mit einem Schlüssel meldet, den er nicht angelegt hat, oder ein
  Kompromittierungsfenster, das die Prüfung nicht auswies (j);
- [ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) die Zustellung im Prozess ändert.

Messgröße ist je Punkt ein Fall, bei (e) ein Fall mit Zählung der Einträge je Mandant.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-03 | Nachzug nach Review, weiter Proposed: Stufe und Weg nach [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) für die fünf Zeilen „Hoch“, vier weitere Hinnahmen (g bis j), Trigger (a) und (e) mit beobachtbarer Bedingung | Review-Report [`2026-12-03-slice-018.md`](../planning/done/wave-002-ports/archive.zip) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
