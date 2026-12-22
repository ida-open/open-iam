# ADR-0131: Bestätigung von Ständen mit unbekannten Urhebern durch zwei Personen

**Status:** Accepted, teils abgelöst durch
[ADR-0158](0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md)
(Nr. 1, Aussage zum unbestimmten Wert)

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Voraussetzung der Annahme:** eine angenommene, reviewte Änderung des Lastenhefts (Kontext, „Lastenheft“). Ohne sie
bleibt diese ADR `Proposed`, und [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) gilt
unverändert. Erfüllt am 2026-12-19 mit dem Lastenheft 0.110.0.

**Supersedes:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils:
- in Nr. 2 den Halbsatz „Kein Weg entfernt einen Eintrag oder `unknown`“, soweit er `unknown` betrifft;
- in Nr. 4 die Voraussetzung „Weil ein Träger nur wächst, ist sein neuester Stand eine Obermenge jeder früheren
  Menge“: Sie gilt für einen bestätigten Stand allein ab der bestätigten Version (Nr. 6 dieser ADR);
- in den Konsequenzen den Punkt „`unknown` ohne Ende“ und die Verwerfung der Option G.

Alles Übrige der ADR-0125 gilt fort, auch Nr. 6: Was sich nicht bestimmen lässt, ist weiter `unknown`, und kein Weg
entfernt einen bekannten Eintrag.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
[ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md).

**Schärft:** (deckungsgleich mit den Spec-Sätzen dieser ADR)
[`SPEC-994`](../../../spec/specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern) (neu, trägt
Nr. 1 bis Nr. 11 dieser ADR und den Nachweis),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2 (neue Zeile), Nr. 6,
Nr. 7 b) und d) und Nr. 8,
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g) und Nr. 9
(`PERS-CT-29`),
[`SPEC-403`](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 4,
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 1, Nr. 8 und
Nr. 12,
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-389`](../../../spec/specification.md#spec-389--fehlercodes-der-autorisierung),
[`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix) (Umsetzung in `blf-engine`),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)
Nr. 1 b),
[`SPEC-280`](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) Nr. 3 (Zeilen
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) (Driving Ports),
[`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates) (`CAU-E2E-22`),
[`ARC-088`](../../../spec/architecture.md#arc-088) (Port).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Nach [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 ist ein Urheber, der sich
nicht bestimmen lässt, `unknown`, und nach Nr. 2 bleibt `unknown` an einem Stand, solange sein Träger besteht. Eine
Prozessinstanz, die einen solchen Stand liest, führt allein entziehende Befehle aus (SPEC-402 Nr. 8); ein unbestimmter
Wert mit `unknown` lässt sich nicht bestätigen (SPEC-403 Nr. 4). Quellen sind der Bestand bei der Einrichtung der
Träger (Nr. 6 e)), Übergänge ohne Urheberangabe (SPEC-402 Nr. 8), Entzüge einer Instanz mit `unknown` (Nr. 6 a)), das
Anwenden des Löschprotokolls ([ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 2),
das Anwenden eines Vermerks aus der Ablage und die Einrichtung von `Offers`
([ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3 und 4) und eine eigene Umsetzung
des `PolicyPort` (dort Nr. 7). Ohne Ausweg bleiben die Identitäten an solchen Ständen für die Lebensdauer des Objekts
aus jeder Zuweisung durch Prozesse ausgeschlossen. ADR-0125 nennt als Abhilfe Option G mit einer Änderung des
Lastenhefts. Die Frage betrifft jeden Stand mit `unknown`; deshalb steht sie in einer eigenen ADR.

**Lastenheft.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) lässt die Personen, deren
Handlungen eine Verarbeitung ausgelöst haben, für das Bewirkte als Handelnde gelten. Die Verarbeitung weist keiner
Identität dieser Personen eine Rolle zu, und h) gilt für sie weiter: Recht, Konto und Zuordnung in einem Ziel sind
ebenso gesperrt. g) zählt die Ausnahmen abschließend auf. Nach einer Bestätigung kann die unbekannte frühere Person
alles davon gewinnen; das ist eine neue Ausnahme. Für berechnete Werte steht die gleichartige Ausnahme in l), für
Stände nirgends. [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) zählt die
entscheidenden Handlungen abschließend auf, m) die Freigaben, die eine gesperrte oder ausgetretene vorlegende Person
sperrt. Beides fehlt für die Bestätigung. Diese ADR legt den Weg fest, wenn die Änderung des Lastenhefts angenommen
ist; sie begründet die Zusage nicht.

## Entscheidung

1. **Gegenstand und Grundmenge.** Jede Art von Stand nach SPEC-402 Nr. 7 a) gehört genau einem Gegenstand:
   - a) **Objekt:** seine Positionen (Attribute und `$id`), jede Kantenmenge mit ihm als Quelle samt Ruheeinträgen und
     vorgemerkten Zugriffen (ADR-0130 Nr. 1), bei einer Identität ihre Zuweisungslagen und ihre Verknüpfungslage
     `Link { I }` (ADR-0130 Nr. 4).
   - b) **Relationsart:** die Angebotslage `Offers { R }` (ADR-0130 Nr. 3); sie gehört keinem Objekt.
   - c) **Mitglied:** die Schutzlage `Protection { typeId, memberId }`
     ([ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2); sie gehört
     keinem Objekt.

   Eine Bestätigung umfasst jeden Stand ihres Gegenstands, der `unknown` trägt, mit eigenem Träger oder über die
   Ersatzmenge (SPEC-402 Nr. 7 h)), zusammen oder keinen. Kommt eine Art von Stand hinzu, ordnet die Änderung sie einem
   Gegenstand zu. Kein Stand ist: das Regelresultat einer laufenden Instanz, ein Vermerk, ein unbestimmter Wert und die
   Angabe zum Auslöser einer Sicherheitssperre (SPEC-224 Nr. 4); eine Sperre hebt die Bestätigung nicht auf. Sie
   behalten ihre Menge und enden mit Instanz bzw. Vermerk; ein unbestimmter Wert wird nach der Bestätigung seiner
   Eingaben mit einer neuen Berechnung bestätigbar.
2. **Port.** Der Driving Port `UnknownCausesPort` (`blf-api`, Umsetzung `blf-engine`) bietet `list` (Gegenstände mit
   `unknown`, seitenweise), `preview(subject)`, `propose(subject, previewDigest, commandId)`, `approve(confirmationId,
   previewDigest, commandId)`, `reject(confirmationId, commandId)` und `withdraw(confirmationId, commandId)`; `subject`
   ist `{ objectId }`, `{ relationTypeId }` oder `{ typeId, memberId }`.
3. **Vorschau.** Sie zeigt je Stand nach Nr. 1, der `unknown` trägt:
   - eine Position mit ihrem Wert und der gespeicherten Versionshistorie: je Version Wert und Herkunft (SPEC-441 Nr. 4
     f)), soweit vorhanden;
   - eine Kantenmenge mit ihren Relationen, Ruheeinträgen und vorgemerkten Zugriffen;
   - eine Zuweisungslage mit ihren Zuweisungen;
   - eine Verknüpfungslage mit Quelle und Verknüpfung;
   - eine Angebotslage mit jedem wirksamen Angebot, das die Art nennt.

   Je Stand steht ausdrücklich, dass frühere Urheber unbekannt sind, dazu die bekannten Einträge des Trägers. Bei einem
   berechneten Attribut steht dazu, dass die nächste Neuberechnung die Mengen ihrer Eingaben wieder vereinigt: Stammt
   `unknown` aus einer Eingabe an einem anderen, unbestätigten Gegenstand, trägt das Attribut es danach wieder. Für
   Stände ohne Versionshistorie zeigt sie allein den aktuellen Stand und sagt das. Ein pseudonymisierter Wert erscheint
   als Pseudonym. `previewDigest` ist SHA-256 über Gegenstand, jeden gezeigten Inhalt, die Versionen und die Mengen
   der Träger, gebildet wie in SPEC-403 Nr. 3. Die Vorschau schreibt nichts; Werte stehen nie in Log, Trace, Audit
   oder Ereignis.
4. **Rechte.** Deny-by-default, neue Aktionen in SPEC-383:
   - `causes.unknown.read` für `list` und `preview`, `causes.confirm.propose` (`E`) für `propose` und `withdraw` und
     `causes.confirm.approve` (`E`, `S`) für `approve` und `reject`.
   - Für die Vorschau verlangt das Framework zusätzlich das Leserecht jeder gezeigten Datenart: `object.read` am Objekt,
     an jedem Ziel einer Relation und an jedem Gegenstand eines vorgemerkten Zugriffs; `attribute.read` für jedes
     geschützte Attribut; `identity.dormancy.read` für Ruheeinträge; `access.report.read` an der Identität für
     Zuweisungen und Zugriffe; `source.report.read` für die Verknüpfung; `access.offer.read` an jedem gezeigten
     Angebot; `audit.read` für die Herkunft der Versionen. Fehlt eines, ist die Vorschau `ACCESS_DENIED` und
     `propose` bzw. `approve` ebenso; niemand bestätigt Ungesehenes.
5. **Zwei Personen.** Die Vorlegende V ruft `propose`, die Freigebende F `approve`; F trägt die Systemrolle
   `security-officer`. Je Gegenstand ist höchstens eine Vorlage offen; eine zweite ist `CAUSES_CONFIRMATION_OPEN`.
   Beide Handlungen sind entscheidende Handlungen (SPEC-348 Nr. 1 und Nr. 2). Abgewiesen mit `FOUR_EYES_VIOLATION`
   (SPEC-348 Nr. 8, neue Zeile) wird:
   - a) F, wenn F dieselbe Person ist wie V (SPEC-348 Nr. 5);
   - b) V bzw. F, wenn eine Identität der eigenen Person das Objekt ist, Quelle oder Ziel einer gezeigten Relation,
     eines Ruheeintrags oder eines vorgemerkten Zugriffs, oder bei `Offers { R }` Quelle oder Ziel einer Beziehung oder
     eines vorgemerkten Zugriffs der Art R oder Verantwortliche eines gezeigten Angebots. Bei `Protection { typeId,
     memberId }` ist es jede Identität der eigenen Person, die das Mitglied trägt, einen Wert des Attributs bzw. eine
     Beziehung der Art (ADR-0132 Nr. 2 d)).

   Nr. 5 b) schließt die unmittelbar Begünstigten aus. Wer über einen längeren Pfad aus dem Stand gewinnen könnte, ist
   nach Nr. 7 geschützt, weil V und F danach auslösend sind. Bei `approve` gilt SPEC-348 Nr. 12: Ist die Identität von V
   oder ihre Person `DISABLED` mit `SECURITY_HOLD`, `LEFT`, `DELETED` oder hat sie einen fälligen Austritt, ist das
   `ACCESS_DENIED`, und die Vorlage bleibt offen.
6. **Freigabe.** `approve` prüft in dieser Reihenfolge: Rechte nach Nr. 4, ob die Vorlage offen ist
   (`CAUSES_CONFIRMATION_INVALID`), Nr. 5. Dann nimmt es die Sperren nach SPEC-386 Nr. 6:
   - die des Objekts;
   - bei einer Identität das Compare-and-Set auf ihre `assignmentRevision` (SPEC-309 Nr. 3 a), SPEC-341 Nr. 9);
   - zuletzt jeden Träger des Gegenstands mit `StandCauseStore.lockForConfirm(tx, tenantId, keys): Map<StandKey,
     CauseSet>`: Die Operation sperrt die Träger exklusiv in der Ordnung ihrer Schlüssel, legt einen fehlenden mit der
     Ersatzmenge an und liefert ihre Mengen unter der Sperre. Ein `unite` auf einen gesperrten Träger wartet bis zum
     Ende der Transaktion von `approve`.

   Jeder Schreiber eines Stands vereinigt in denselben Träger in seiner Transaktion (ADR-0125 Nr. 4). Die Sperre des
   Trägers serialisiert so jeden Schreiber gegen `approve`, gleich welche fachliche Sperre er sonst nimmt. Ein
   gleichzeitiges Anlegen oder ein Verklemmungsabbruch ist `CONFLICT`, und `approve` wird wiederholt. Erst danach bildet
   es `previewDigest` neu, mit den Mengen aus `lockForConfirm`. Weicht er von dem der Vorlage ab, ist das
   `CAUSES_CONFIRMATION_CHANGED`, und die Vorlage endet.

   Gelingt die Prüfung, ersetzt `StandCauseStore.confirm(tx, tenantId, stand, actors, confirmedFrom, expected)`
   (SPEC-441 Nr. 4 g)) in jedem Träger `unknown` durch die Einträge von V und F, allein wenn der Träger noch die
   gesperrte Menge `expected` trägt, sonst `CONFLICT` ohne Schreiben (fail-closed); ohne `onlyBy`, `checked` und
   `exemptAt`, und setzt `confirmedFrom` (Nr. 7). Jeden anderen Eintrag lässt es stehen. Der Ursprung ist eine neue
   Zeile `CAUSES_CONFIRMATION` in SPEC-402 Nr. 2 mit den `actors` V und F. `confirm` ruft allein dieser Anwendungsfall,
   und allein nach `lockForConfirm` in derselben Transaktion; `unite` entfernt weiter nichts.
7. **Bestätigt ab Version.** Der Träger einer bestätigten Position führt `confirmedFrom`, die Objektversion, die die
   Vorschau zeigte. Verwendet eine Lesung einen Wert einer älteren Version, etwa Kandidat O nach SPEC-401 Nr. 4 a) mit
   der Version eines früheren Ereignisses, vereinigt sie `unknown` in ihre Menge (SPEC-402 Nr. 7 d)). Kantenmengen,
   Zuweisungslagen, Verknüpfungs- und Angebotslagen liest jede Leseform allein im aktuellen Stand in der Transaktion
   des Schritts (ADR-0125 Nr. 4). Für sie gilt dieselbe Regel, sobald eine Leseform einen älteren Stand verwendet; bis
   dahin führt ihr Träger `confirmedFrom` als Zeitpunkt der Bestätigung.
8. **Danach.** Der Träger enthält die früheren bekannten Einträge und V und F. Beide sind auslösend für jede Wirkung,
   die einen dieser Stände ab `confirmedFrom` liest (SPEC-402 Nr. 7 e)). Sie erhalten daraus für eine Identität der
   eigenen Person weder Recht noch Rolle noch Konto noch Zuordnung. Regelresultate laufender Instanzen und Vermerke
   behalten ihre Menge. `CAUSES_UNKNOWN` und `blf.causes.unknown` ändern sich nicht.
9. **Funktionstrennung:** Die Bestätigung weist keine Rolle zu. Eine Regel der Funktionstrennung (SPEC-311) gilt
   deshalb für sie nicht, wohl aber bei jeder späteren Zuweisung, die die Schranke prüft (SPEC-309 Nr. 3 g)).
10. **Audit und Mandant:** Jede Handlung erzeugt `CAUSES_CONFIRMATION`, ohne Werte. Das Ereignis trägt `transition`
    `PROPOSE`, `APPROVE`, `REJECT`, `WITHDRAW` oder `CHANGED`, `objectRef` (Objekt bzw. Relationsart), `confirmationId`
    und die Zahl der Stände. `actor` ist der Principal nach SPEC-123. Eine Abweisung ist auditiert und ändert nichts,
    außer bei `CAUSES_CONFIRMATION_CHANGED`: Die Vorlage endet dann mit `CHANGED`. `reject` und `withdraw` beenden die
    Vorlage; ein späteres `approve` darauf ist `CAUSES_CONFIRMATION_INVALID`. Port, Vorlage und Träger gelten im
    Mandantenkontext. Ein Gegenstand eines anderen Mandanten ist `OBJECT_NOT_FOUND` (SPEC-126), der Speicher wirft
    dafür `ScopeViolation` (SPEC-441 Nr. 2 g)).
11. **Bestand:** Derselbe Weg bereinigt jede Quelle von `unknown` nach dem Kontext.

## Komplizen-Angriff

P will für ihre Identität X einen Vorteil über einen Prozess, der einen Stand mit `unknown` liest. P hat den Stand
selbst gesetzt, im Verlustfenster oder vor der Einrichtung.

- Heute: Nach ADR-0125 Nr. 2 vereinigt jede Schreibung; schreibt eine Komplizin Q den Stand neu, ist die Menge
  `unknown` ∪ {Q}, und X gewinnt nichts. An den Ständen von X selbst (`$id`, eigene Kantenmengen, Zuweisungslagen,
  `Link`) gibt es auch keinen Umweg über ein neues Objekt, weil jeder Prozess für X sie liest. Heute kann also keine
  Komplizin P an diesen Ständen auswaschen.
- Mit dieser ADR: P selbst ist nach Nr. 5 b) ausgeschlossen. Q legt vor, und ein Security Officer F gibt frei, der den
  Stand und seine Geschichte sieht, aber nicht, wer ihn vor `unknown` gesetzt hat. Gibt F gutgläubig frei, gewinnt P.
  **Die Bestätigung schafft diese Möglichkeit neu.** Sie verlangt eine Komplizin mit `causes.confirm.propose` und
  eine Freigebende, die getäuscht wird.
- Gegenmittel, geprüft:
  - (a) Die Vorschau zeigt die gespeicherte Geschichte und nennt die unbekannten Urheber (Nr. 3). Gewählt: F sieht, ob
    ein Wert seit der Einrichtung oder seit einem Restore besteht, und kann nachfragen.
  - (b) Freigeben darf allein der Security Officer, nicht jeder Berechtigte (Nr. 5). Gewählt: Die Freigabe liegt bei
    einer Rolle mit Prüfpflicht, die die Anwendung zuteilt und die keine Fachrolle erwirbt. Eine Prüfpflicht je Objekt
    (Verantwortliche, Rezertifizierende) ist verworfen: Viele Typen haben keine, und dort bliebe `unknown` ohne Ausweg.
  - (c) Eine Wartefrist ist verworfen, weil eine Komplizin ebenso wartet. Eine eigene Benachrichtigung ist ebenfalls
    verworfen; `list` und das Audit genügen der Prüfung durch Dritte.
- Restrisiko: Eine Komplizin und ein getäuschter Security Officer verschaffen P einen Vorteil an den Ständen von X.
  Beide stehen mit Namen im Audit und sind danach für diese Stände auslösend. Das ist die Ausnahme, die das Lastenheft
  zusagen muss.

**Entscheidung des Operators (2026-12-19):** Die Freigabe ist allein dem Security Officer vorbehalten (b). Das
Restrisiko ist angenommen. Die Annahme dieser ADR wartet allein auf die Freigabe des Wortlauts im Lastenheft.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **D — Bestätigung durch zwei Personen je Gegenstand, Freigabe durch den Security Officer, `unknown` durch die Bestätigenden ersetzt, bestätigt ab Version (gewählt)** | `unknown` ist nicht mehr dauerhaft; jede Quelle von `unknown` über einen Weg; Bestätigende sind danach auslösend; ältere Werte bleiben fail-closed | Änderung von [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m); Restrisiko Komplizin und getäuschte Freigebende; neuer Port, Vorlage, Schreibweg und Feld `confirmedFrom` |
| D1 — eine Person bestätigt, wie SPEC-403 | einfacher | eine einzige Person hebt fail-closed auf |
| D2 — Bestätigung je Stand statt je Gegenstand | feiner | `$id` nähme Positionen ohne eigenen Träger ungesehen mit, oder jeder Träger müsste vorher angelegt werden |
| D3 — `unknown` entfällt nach einer Frist | kein Vorgang | niemand hat etwas gesehen; fail-open nach der Frist |
| D4 — Freigabe durch eine Prüfpflicht je Objekt | fachnah | viele Typen ohne Verantwortliche; dort kein Ausweg |
| G' — keine Bestätigung, `unknown` bleibt (ADR-0125) | keine Änderung des Lastenhefts | Identitäten an solchen Ständen bleiben dauerhaft aus Prozessen ausgeschlossen |

## Konsequenzen

- Positiv: `unknown` ist ein Zustand mit Ausgang, nach einem Restore, für den Bestand und für `Offers` und `Link`. Dazu
  gehören die Identitäten einer gelöschten Rolle mit vielen Inhabern
  ([ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 2 b)).
- Negativ: Eine Komplizin und ein getäuschter Security Officer können P an den Ständen ihrer eigenen Identität einen
  Vorteil verschaffen, den sie heute nicht bekäme (Komplizen-Angriff). Die unbekannte Person, die einen bestätigten
  Stand gesetzt hat, kann danach Recht, Rolle, Konto oder Zuordnung gewinnen; das ist die Ausnahme des Lastenhefts.
  Bestätigende werden für diese Stände dauerhaft auslösend. Viele Gegenstände werden einzeln bestätigt. Ein berechnetes
  Attribut, dessen `unknown` aus einer Eingabe an einem anderen Gegenstand stammt, trägt nach der nächsten
  Neuberechnung wieder `unknown`, bis auch jener Gegenstand bestätigt ist; dazwischen wirkt der bestätigte Wert.
- Grenze: An einem Objekt, dessen Relationen auf viele Identitäten zeigen, schließt Nr. 5 b) jede dieser Personen
  aus; in einem kleinen Mandanten bleibt dann niemand, der bestätigen darf. Das ist fail-closed, und die
  Anwenderdokumentation nennt es.
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld, der Index-Status von ADR-0125 und ARC-002 für den Port;
  danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `CNF-01` Fall im Use Case, Bestätigung | Objekt mit `unknown` an `$id`, an einer Position ohne eigenen Träger, an einer Kantenmenge mit bekanntem Eintrag W und einem vorgemerkten Zugriff, Identität mit `Link`. V legt vor, F gibt frei: jeder Stand ohne `unknown`, mit W, V und F; ein Prozess weist einer Identität ohne V und F die Rolle zu, einer Identität von V wird sie abgewiesen. Rot, wenn `approve` W entfernt, wenn `propose` schon ändert, wenn die Position ohne Träger, der vorgemerkte Zugriff oder `Link` `unknown` behält oder wenn V und F nicht eingehen | `make test` |
| `CNF-02` Fall im Use Case, Angebots- und Schutzlage | `Offers { R }` mit `unknown` aus der Einrichtung: Bestätigung über `{ relationTypeId }`; eine Beziehung der Art R wird danach angelegt. Ausschluss der Person einer Identität mit Beziehung der Art R. Ebenso `Protection { typeId, memberId }` mit `unknown` aus dem Löschprotokoll: V mit einer Identität, die einen Wert des Attributs trägt: `FOUR_EYES_VIOLATION`; V und F ohne solche Identität bestätigen. Rot, wenn der Gegenstand ein Objekt verlangt oder ein Ausschluss fehlt | `make test` |
| `CNF-03` Fall im Use Case, bestätigt ab Version | P setzt `wunschrolle = R` an I vor der Einrichtung (`unknown`); Ereignis mit Version e; W setzt `R2`; V und F bestätigen. Die Instanz zum Ereignis wählt Kandidat O mit R aus Version e: Menge mit `unknown`, keine Zuweisung von R an P. Kandidat N mit `R2`: Zuweisung ohne `unknown`. Rot, wenn `confirmedFrom` nicht gelesen wird | `make test` |
| `CNF-04` Fall im Use Case, Nebenläufigkeit | Zwischen Vorlage und Freigabe: Ein zeitgesteuerter Übergang ohne Angabe beendet eine Zuweisung der Identität und hält die Transaktion offen, `approve` läuft gleichzeitig. Ergebnis: `approve` wartet am Träger und endet mit `CAUSES_CONFIRMATION_CHANGED`, oder `approve` gelingt zuerst, und das neue `unknown` bleibt. Zwei gleichzeitige `approve` auf eine Vorlage: eine gelingt. Rot, wenn `approve` den Träger nicht sperrt oder den Digest vor der Sperre bildet | `make test` |
| `CNF-05` Fall im Use Case, Ausschlüsse und Rechte | F gleich V, über einen zweiten Principal oder eine verantwortete Dienstidentität dieselbe Person, V Person der Identität, F Person am Ende einer Relation oder eines vorgemerkten Zugriffs: `FOUR_EYES_VIOLATION`. F ohne Systemrolle, Vorschau ohne `access.report.read`, ohne `object.read` an einem Ziel oder ohne `audit.read`: `ACCESS_DENIED`. V gesperrt oder ausgetreten bei `approve`: `ACCESS_DENIED`, Vorlage offen. Zweite Vorlage: `CAUSES_CONFIRMATION_OPEN`. `reject` und `withdraw` ohne Recht `ACCESS_DENIED`, mit Recht Vorlage beendet, danach `approve` `CAUSES_CONFIRMATION_INVALID`. Je Fall auditiert. Rot, wenn eine Prüfung fehlt | `make test` |
| `CNF-06` Fall im Use Case, Mandant | dieselbe `objectId` in A und B, beide mit `unknown`; Bestätigung in A: B unverändert. Rot, wenn `confirm` ohne Mandant schreibt | `make test` |
| `PERS-CT-29` Vertragsfall `StandCauseStore` | `confirm` ersetzt allein `unknown`, lässt W stehen, setzt `confirmedFrom` und bleibt im Mandanten; `unite` entfernt nichts, auch nicht `unknown`; `lockForConfirm` wartet auf einen offenen `unite`, ein `unite` wartet auf die offene Sperre; `confirm` mit veraltetem `expected` ist `CONFLICT` ohne Schreiben. Rot, wenn die Sperre nicht exklusiv ist, wenn `confirm` ohne Vergleich schreibt oder W verliert | `make test` |
| `CNF-07` Durchstich | Restore mit angewandtem Löschprotokoll, danach Bestätigung des betroffenen Objekts, danach Zuweisung aus einem Prozess | `make e2e-embedded` |
| `CAU-E2E-22` Urheber der Bestätigung (SPEC-402 Nr. 6) | V und F bestätigen einen Stand einer Identität X einer anderen Person; ein Prozess, der den Stand danach liest, weist einer Identität von V die Rolle nicht zu (`OWN_ADVANTAGE_REJECTED`, auditiert), der Träger führt `CAUSES_CONFIRMATION` mit V und F; kein Ereignis und kein Auftrag entstehen aus der Bestätigung. Rot, wenn V nicht eingeht | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Eine Änderung des Lastenhefts betrifft die Ausnahme in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) bzw. m) oder die entscheidenden Handlungen in
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j). Oder eine neue Art von Stand
oder Leseform kommt nach ADR-0125 Nr. 1 hinzu. Oder eine Bestätigung über mehr als einen Gegenstand in einem Vorgang
wird verlangt. Oder das Audit zeigt eine Bestätigung, deren Stand später als Auswaschung erkannt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed | slice-558 |
| 2026-12-19 | Überarbeitet nach Review T-1 bis T-10 | slice-558 |
| 2026-12-19 | Nachschau N-1 und N-2 | slice-558 |
| 2026-12-19 | Freigabe allein beim Security Officer und Restrisiko vom Operator entschieden | Operator |
| 2026-12-19 | Nach gemeinsamem Review: Sperre im Port, Kennungen der Fälle, Schutzlage, Schärft-Feld deckungsgleich | slice-558 |
| 2026-12-19 | Abgrenzung zur Sicherheitssperre nach dem Abgleich mit den Change Requests | slice-558 |
| 2026-12-19 | Accepted: Lastenheft 0.110.0 freigegeben; Freigabe allein durch den Security Officer, Restrisiko aus Komplizin und getäuschtem Security Officer hingenommen | Operator |
| 2026-12-19 | Referenz-Nachzug `Schärft:`: `SPEC-107`, `SPEC-222` Nr. 1 b) und `SPEC-280` Nr. 3 ergänzt, die der Diff für diese Entscheidung bewegt; Entscheidung unverändert | slice-558 |
| 2026-12-22 | Teilweise abgelöst durch ADR-0158 (Nr. 1: Aussage zum unbestimmten Wert); die übrige Entscheidung gilt | [ADR-0158](0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) |
