# ADR-0081: Hingenommene Bedrohungen der Zustellung im Prozess, der Korrelation und der Vorgänge

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-08`](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0011](0011-threat-modeling-und-security-architecture.md),
[ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)

**Schärft:** [`ARC-057`](../../../spec/architecture.md#arc-057),
[`ARC-004`](../../../spec/architecture.md#arc-004),
[`ARC-008`](../../../spec/architecture.md#arc-008),
[`ARC-056`](../../../spec/architecture.md#arc-056),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter),
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Das Bedrohungsregister führt die Zustellung im Prozess, die vorgemerkten und erwarteten Ereignisse, die Form der
Korrelationskennung und die Abweisung eines manipulierten aktiven Stands. Sechs Bedrohungen bleiben, nachdem die
Gegenmaßnahmen der Spezifikation gelten. Diese ADR nimmt sie hin; der Ausgang „akzeptiert“ gilt erst mit ihrer Annahme.
Grenze ist je Zeile die Komponente aus `Schärft:`. Die Bedrohung des versehentlich gebundenen Messaging-Adapters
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

Annahmen, die die Entscheidung tragen: Ein Verbraucher im Prozess ist Code der Anwendung in der gemeinsamen JVM, die das
Framework nicht trennt (`THR-010`); der Betreiber legt die Form der Korrelationskennung ausdrücklich fest und
verantwortet, dass sie keine Personendaten trägt; Voraussetzung eines manipulierten aktiven Stands ist ein
Schreibzugriff auf die Datenhaltung (`THR-011`).

## Entscheidung

Wir wählen **hinzunehmen, dass diese sechs Eigenschaften der entschiedenen Mechanik bleiben, und keine Mechanik zu
ändern**. Die Gegenmaßnahmen der Spezifikation gelten; was sie nicht verhindern, nennt die Tabelle.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| (a) Verbraucher im Prozess erhält die Ereignisse aller Mandanten ohne Sicherheitskontext (`THR-064`) | `ARC-057` | [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt dieselbe Hülle wie über einen Messaging-Adapter, sie trägt die `tenantId`, aber keine Werte, Pseudonyme, Namen, Begründungen und Urheber ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), „Inhalt der Ereignisse“); der Verbraucher ist Code der Anwendung in derselben JVM (`THR-010`), ein Filter an der Zustellung trennte ihn nicht von sich selbst | ein Ereignistyp Werte oder Urheber trägt, oder ein Verbraucher je Mandant angemeldet werden soll (Messgröße: ein Fall) |
| (b) Nicht annehmender Verbraucher lässt die offenen Zeilen der Outbox wachsen (`THR-065`) | `ARC-057` | [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt erneute Zustellung, solange ein Verbraucher nicht annimmt, und zählt und protokolliert jeden gescheiterten Versuch; eine Obergrenze verwürfe Ereignisse, die [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) zusagt; die Verzögerung trifft allein diesen Verbraucher | die Datenhaltung läuft durch offene Zeilen eines Verbrauchers voll (Messgröße: ein Fall), oder das Lastenheft verlangt eine Höchstzahl |
| (c) Andere Form der Korrelationskennung lässt Personendaten in Ereignisse, Audit und Protokoll gelangen (`THR-067`) | `ARC-008` | Die Form gilt allein nach ausdrücklicher Festlegung des Betreibers bei der Initialisierung (ohne sie nur UUID, [LH-FA-08](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)), und seine Umgebung vergibt die Kennungen; ein Muster erkennt Personendaten in einem Zeichenvorrat nicht ohne Fehltreffer ([LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); Zeichenvorrat und Höchstlänge prüft das Framework vor jedem Zugriff | eine Kennung mit Personenbezug taucht in Audit oder Ereignis auf (Messgröße: ein Fall) |
| (d) Fremde Korrelationskennung erfüllt einen Warteschritt (`THR-068`) | `ARC-004` | Die Zuordnung über die Kennung ist die entschiedene Mechanik ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), Prozess-Adapter nennt allein Mandant, Instanz und Kennung); ein Ereignis zählt allein im Mandanten, nur nach dem auslösenden und für höchstens einen Schritt, es verlangt die Berechtigung der Handlung, die es erzeugt, und der Urheber geht in die `causes` der Instanz ein, sodass die Prüfung auf Vorteile mit ihm rechnet | ein fremdes Ereignis hat eine Freigabe in einem Warteschritt ersetzt (Messgröße: ein Fall) |
| (e) Bestand erwarteter Ereignisse wächst mit den Ereignissen je Frist (`THR-069`) | `ARC-004` | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) lässt ein erwartetes Ereignis gleich zählen, ob vor oder nach dem Beginn der Instanz; das setzt den Eintrag je Ereignis voraus, nicht nur für wartende Typen; der Eintrag trägt nur die Felder von `ExpectedEvent`, läuft nach `EVENT_CAUSES_RETENTION` ab, und ein Worker entfernt ihn, auch im gesperrten Mandanten | der Bestand belastet die Datenhaltung messbar (Messgröße: ein Fall mit Messung), oder die Frist wächst |
| (f) Audit-Ereignis je abgewiesenem Vorgang ohne Obergrenze (`THR-072`) | `ARC-056` | Voraussetzung ist ein Schreibzugriff auf die Datenhaltung (`THR-011`), der mehr erreicht; die Abweisung festzuhalten ist die Zusage der Prüfung ([LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), Audit-Integrität), eine Verdichtung schwiege über Abweisungen | ein Betrieb verliert Platz durch solche Ereignisse (Messgröße: ein Fall) |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festschreiben | Kein Aufwand | Die Restrisiken stehen im Register ohne Ausgang; [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) verlangt je Bedrohung eine Gegenmaßnahme oder eine Risikoakzeptanz |
| B — Obergrenze oder Verdichtung je Quelle (Zeilen, Einträge, Audit-Ereignisse) | Begrenzt das Wachstum | Verwirft Ereignisse, die [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) zusagt, oder verschweigt Abweisungen; die Obergrenze wäre eine neue Zusage und braucht das Lastenheft |
| C — Verbraucher je Mandant mit gefilterter Hülle | Der Verbraucher sähe allein seinen Mandanten | Verlässt die Hülle des Brokers ([LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen): dieselbe Hülle); trennt keinen Code derselben JVM von sich selbst (`THR-010`) |
| D — Kennung gegen Muster prüfen | Fängt offensichtliche Personendaten | Fehltreffer in beide Richtungen; ein Muster erkennt Personenbezug nicht, es ersetzte die Verantwortung des Betreibers durch eine Scheinprüfung |
| E — Warteschritte an Urheber oder Objekt binden | Ein fremdes Ereignis erfüllte keinen Schritt | Ändert die entschiedene Mechanik und braucht eine eigene Entscheidung; ein Prozess wartet gerade auf Ereignisse anderer Handelnder |
| F — Vormerken nur für wartende Typen | Kleinerer Bestand | Verliert Ereignisse, die vor einer später angelegten Instanz entstanden, und bricht „vor oder nach dem Beginn“ |
| **G — Hinnehmen und festschreiben** | Folgt dem Lastenheft ohne Änderung; jede Gegenmaßnahme der Spezifikation bleibt; Betreiber erhält die Pflichten | Sechs Restrisiken bleiben stehen; zwei (b, e) wachsen ohne Obergrenze und verlangen Beobachtung durch den Betreiber |

## Konsequenzen

- Positiv: Keine Zusage des Lastenhefts ändert sich; kein neuer Aufruf, kein neuer Zustand.
- Negativ: Ein Verbraucher im Prozess sieht alle Mandanten; offene Zeilen und erwartete Ereignisse haben keine
  Obergrenze der Zahl; eine Kennung mit Personenbezug oder ein fremdes Ereignis im Mandanten erkennt das Framework
  nicht; ein manipulierter Stand erzeugt je Vorgang ein Audit-Ereignis.
- Folgepflicht: Die Anwenderdokumentation nennt dem Betreiber die Grenzen (`komposition.md` bei (a) bis (e),
  `regelpakete.md` bei (f)); der Betreiber alarmiert auf `blf.events.delivery.failed`.

## Fitness Function (falls maschinell prüfbar)

Geprüft ist, was die Gegenmaßnahmen halten; die hingenommene Eigenschaft selbst hat keinen Fall.

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtests | `SEC-87` (a): Hülle byte-gleich, ohne Canary, Pseudonym und Urheber; ein Verbraucher eines anderen Typs erhält nichts | `make security-negative-test` |
| Security-Negativtests | `SEC-88` (b): jede Zeile bleibt mit Inhalt, Zähler und `WARN` je Versuch, nichts verworfen, B und wartende Instanz laufen weiter | `make security-negative-test` |
| Security-Negativtests | `SEC-90` (c): Kennung außerhalb der Form `SCHEMA_VALIDATION_FAILED`, ohne Festlegung allein UUID | `make security-negative-test` |
| Security-Negativtests | `SEC-91` (d): Mandant B setzt die Instanz in A nicht fort, ein Ereignis vor dem auslösenden zählt nicht, jedes erfüllt höchstens einen Schritt | `make security-negative-test` |
| Security-Negativtests | `SEC-92` (e): je `eventId` ein Eintrag mit allein den Feldern von `ExpectedEvent`, nach der Frist entfernt, auch im gesperrten Mandanten | `make security-negative-test` |
| Security-Negativtests | `SEC-02` (f): nach Änderung des gespeicherten Stands je abgewiesenem Vorgang `RULE_PACKAGE_CHANGE` mit `LOADED` und `REJECTED`, keine Auswertung | `make security-negative-test` |

Was kein Fall prüft: dass ein Verbraucher im Prozess seine Mandanten trennt (a); eine Obergrenze oder ein Alarm auf die
Zahl offener Zeilen (b) und des Bestands erwarteter Ereignisse (e), und dass er die Datenhaltung nicht belastet;
dass eine Kennung der erlaubten Form keine Personendaten trägt (c); dass ein Ereignis im Mandanten, dessen Auslöser die
Kennung kennt, keinen Schritt erfüllt (d); dass die Zahl der Audit-Ereignisse je Abweisung begrenzt ist (f). Die
Fälle belegen die Gegenmaßnahmen, nicht die Tragbarkeit; beide trägt der Re-Evaluierungs-Trigger.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Ereignistyp Werte oder Urheber trägt oder ein Verbraucher je Mandant angemeldet werden soll (a);
- die Datenhaltung durch offene Zeilen eines Verbrauchers vollläuft oder das Lastenheft eine Höchstzahl verlangt (b);
- eine Kennung mit Personenbezug in Audit oder Ereignis auftaucht (c);
- ein fremdes Ereignis eine Freigabe in einem Warteschritt ersetzt hat (d);
- der Bestand erwarteter Ereignisse die Datenhaltung messbar belastet oder `EVENT_CAUSES_RETENTION` wächst (e);
- ein Betrieb durch Audit-Ereignisse abgewiesener Vorgänge Platz verliert (f);
- [ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) die Zustellung im Prozess
  ändert.

Messgröße ist je Punkt ein Fall, bei (e) ein Fall mit Messung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
