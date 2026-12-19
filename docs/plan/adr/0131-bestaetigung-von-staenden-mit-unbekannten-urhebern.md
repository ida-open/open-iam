# ADR-0131: Bestätigung von Ständen mit unbekannten Urhebern durch zwei Personen

**Status:** Proposed

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Voraussetzung der Annahme:** ein angenommener Change Request zum Lastenheft (Kontext, „Lastenheft“). Ohne ihn
bleibt diese ADR `Proposed`, und [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) gilt
unverändert.

**Supersedes:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: in Nr. 2 den
Halbsatz „Kein Weg entfernt einen Eintrag oder `unknown`“, soweit er `unknown` betrifft; in den Konsequenzen den Punkt
„`unknown` ohne Ende“; die Verwerfung der Option G. Alles Übrige der ADR-0125 gilt fort, auch Nr. 6: Was sich nicht
bestimmen lässt, ist weiter `unknown`, und kein Weg entfernt einen Eintrag.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md).

**Schärft:**
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2 (neue Zeile),
Nr. 7 b), g), h), i) und k) und Nr. 8,
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g) und Nr. 9,
[`SPEC-403`](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 4,
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 1, Nr. 2 und
Nr. 8,
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 1,
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-389`](../../../spec/specification.md#spec-389--fehlercodes-der-autorisierung),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53`),
[`ARC-002`](../../../spec/architecture.md#arc-002).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Nach [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 ist ein Urheber, der sich
nicht bestimmen lässt, `unknown`, und nach Nr. 2 bleibt `unknown` an einem Stand, solange Objekt bzw. Identität
bestehen. Eine Prozessinstanz, die einen solchen Stand liest, führt allein entziehende Befehle aus (SPEC-402 Nr. 8);
auch ein unbestimmter Wert mit `unknown` lässt sich nicht bestätigen (SPEC-403 Nr. 4). Quellen sind der Bestand bei der
Einrichtung der Träger (Nr. 6 e)), Übergänge ohne Urheberangabe (SPEC-402 Nr. 8), Entzüge einer Instanz mit `unknown`
(Nr. 6 a)) und das Anwenden des Löschprotokolls nach einem Restore
([ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 2). Ohne Ausweg bleiben die
Identitäten an solchen Ständen für die Lebensdauer des Objekts aus jeder Zuweisung durch Prozesse ausgeschlossen.
ADR-0125 nennt als Abhilfe Option G, „per Change Request“.

Die Frage betrifft jeden Stand mit `unknown`, nicht allein das Löschprotokoll, und sie ändert eine Regel der
ADR-0125. Deshalb steht sie in einer eigenen ADR; ADR-0129 verweist auf sie.

**Lastenheft.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt „die Verarbeitung weist
keiner Identität dieser Personen eine Rolle zu“ und zählt die Ausnahmen abschließend auf: die eigene, von anderen
genehmigte Anfrage, die Aktivierung eines von zwei Personen unterschriebenen Regelpakets und die Freigabe einer
Änderung der Abbildung oder der Erstübernahme. Nach einer Bestätigung kann die unbekannte frühere Person aus einer
Verarbeitung, die den Stand liest, eine Rolle erhalten; das ist eine neue Ausnahme. Für berechnete Werte steht die
gleichartige Ausnahme ausdrücklich in l) („er wird damit übernommen, auch wenn eine auslösende Person dadurch etwas
gewinnt“), für Stände nirgends. Außerdem zählt
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) die entscheidenden Handlungen
abschließend auf; die Bestätigung ist keine davon. Beides ist eine neue Zusage, also Change Request nach
[MR-006](../../../harness/conventions/MR-006-change-requests-im-repository.md). Diese ADR legt den Weg fest, wenn der
Change Request angenommen ist; sie begründet die Zusage nicht.

## Entscheidung

1. **Gegenstand:** ein Objekt eines Mandanten, dessen Stände nach ADR-0125 Nr. 1 `unknown` tragen. Die Bestätigung
   umfasst jeden solchen Stand des Objekts, mit eigenem Träger oder über die Ersatzmenge (SPEC-402 Nr. 7 h)), bei einer
   Identität auch ihre Zuweisungslagen. Sie gilt für alle zusammen oder für keinen. Einen Stand allein bestätigt
   niemand, weil eine Bestätigung von `$id` sonst jede Position ohne eigenen Träger mitnähme, die niemand gesehen hat.
2. **Port:** Der Driving Port `UnknownCausesPort` (`blf-api`, Umsetzung `blf-engine`) bietet `list` (Objekte mit
   `unknown`, seitenweise), `preview(objectId)`, `propose(objectId, previewDigest, commandId)`,
   `approve(confirmationId, previewDigest, commandId)`, `reject(confirmationId, commandId)` und
   `withdraw(confirmationId, commandId)`. Die Vorschau zeigt jeden Stand nach Nr. 1 mit seinem Wert, eine Kantenmenge
   mit ihren Relationen, eine Zuweisungslage mit ihren Zuweisungen; ein pseudonymisierter Wert erscheint als Pseudonym.
   `previewDigest` ist SHA-256 über Objekt, Stände, Werte, Versionen und die Mengen der Träger, gebildet wie in
   SPEC-403 Nr. 3. Die Vorschau schreibt nichts; Werte stehen nie in Log, Trace, Audit oder Ereignis.
3. **Zwei Personen:** Die Vorlegende V ruft `propose`, die Freigebende F `approve`. Je Objekt ist höchstens eine Vorlage
   offen. Beide Handlungen sind entscheidende Handlungen (SPEC-348 Nr. 1 und Nr. 2): Principal mit Identität der Art
   `PERSON`, `ACTIVE`, ohne fälligen Austritt. Berechtigungen, Deny-by-default: `causes.unknown.read` für `list` und
   `preview`, `causes.confirm.propose` für `propose` und `withdraw`, `causes.confirm.approve` für `approve` und
   `reject`; dazu das Lesen des Objekts und jedes gezeigten Attributs wie in SPEC-403 Nr. 2, denn niemand bestätigt
   Ungesehenes. Abgewiesen mit `FOUR_EYES_VIOLATION` (SPEC-348 Nr. 8, neue Zeile) wird:
   - a) F, wenn F dieselbe Person ist wie V (SPEC-348 Nr. 5);
   - b) V bzw. F, wenn das Objekt eine Identität der eigenen Person ist oder eine Relation des Objekts in der Vorschau
     eine Identität der eigenen Person als Quelle oder Ziel hat. Wer daraus begünstigt wäre, bestätigt nicht.
4. **Freigabe:** `approve` prüft in dieser Reihenfolge Berechtigung und Lesbarkeit, ob die Vorlage offen ist
   (`CAUSES_CONFIRMATION_INVALID`), Nr. 3 und dann unter der Sperre des Objekts, ob ein neu gebildeter `previewDigest`
   dem der Vorlage gleicht (`CAUSES_CONFIRMATION_CHANGED`; die Vorlage endet dann). Gelingt sie, ersetzt dieselbe
   Transaktion in jedem Träger nach Nr. 1 `unknown` durch die Einträge von V und F, ohne `onlyBy`, `checked` und
   `exemptAt`; jeden anderen Eintrag lässt sie stehen. Einen Stand ohne eigenen Träger legt sie mit der Ersatzmenge an
   und ersetzt darin ebenso. Der Ursprung ist eine neue Zeile `CAUSES_CONFIRMATION` in SPEC-402 Nr. 2 mit den `actors`
   V und F. Allein dieser Schreibweg entfernt `unknown`: `StandCauseStore.confirm` (SPEC-441 Nr. 4 g)), den nur der
   Anwendungsfall dieser Nummer ruft; `unite` entfernt weiter nichts.
5. **Danach:** Der Träger enthält die früheren bekannten Einträge sowie V und F. V und F sind damit auslösend für jede
   Wirkung, die einen dieser Stände liest (SPEC-402 Nr. 7 e)), und erhalten daraus für eine Identität der eigenen
   Person weder Rolle noch Recht. Regelresultate laufender Instanzen und Vermerke behalten ihre Menge; erst eine neue
   Lesung sieht den bestätigten Träger. `CAUSES_UNKNOWN` und `blf.causes.unknown` ändern sich nicht.
6. **Funktionstrennung:** Die Bestätigung weist keine Rolle zu, deshalb gilt eine Regel der Funktionstrennung
   (SPEC-311) für sie nicht. Sie gilt unverändert bei jeder späteren Zuweisung, die die Schranke prüft (SPEC-309 Nr. 3
   g)).
7. **Audit und Mandant:** Jede Handlung erzeugt `CAUSES_CONFIRMATION` mit `transition` `PROPOSE`, `APPROVE`, `REJECT`,
   `WITHDRAW` oder `CHANGED`, `objectRef`, `confirmationId` und der Zahl der Stände, ohne Werte; `actor` ist der
   Principal nach SPEC-123. Jede Abweisung ist auditiert und ändert nichts. Port, Vorlage und Träger gelten im
   Mandantenkontext; ein Objekt eines anderen Mandanten ist `OBJECT_NOT_FOUND` (SPEC-126), der Speicher wirft dafür
   `ScopeViolation` (SPEC-441 Nr. 2 g)).
8. **Bestand:** Derselbe Weg bereinigt Objekte der Einrichtung, Stände aus Übergängen ohne Urheberangabe und Stände
   nach dem Anwenden des Löschprotokolls; woher das `unknown` stammt, spielt keine Rolle.

## Komplizen-Angriff

P will für ihre Identität X eine Rolle R ohne Genehmigungspflicht über einen Prozess, der einen Stand mit `unknown`
liest; P hat den Stand selbst gesetzt, im Verlustfenster oder vor der Einrichtung.

- P legt vor oder gibt frei: abgewiesen nach Nr. 3 b), wenn der Stand an X hängt. Hängt er an einem anderen Objekt,
  wird P nach Nr. 5 auslösend, und jede Zuweisung an X aus diesem Stand wird abgewiesen.
- P und eine Komplizin Q: Q legt vor, F muss eine dritte Person sein (Nr. 3 a)), die den Stand in der Vorschau sieht
  und freigibt. Dann erhält X die Rolle R. Ist Q über eine Dienstidentität dieselbe Person wie P, greift Nr. 3 b).
- Vergleich: Heute genügt eine einzige Komplizin Q mit dem Recht, den Stand an X zu schreiben. Sie schreibt den Wert
  neu, ihre Menge enthält Q und nicht P, und der Prozess weist X die Rolle zu. Eine Rolle mit Genehmigungspflicht
  erhält P weder so noch über die Bestätigung; der Weg bleibt eine Zugriffsanfrage mit den Genehmigenden der Rolle.
  Die Bestätigung verlangt also mehr als das, was heute schon genügt: zwei Personen außer P statt einer, beide mit
  eigenem Recht, beide danach auslösend und im Audit. Neu ist allein, dass die unbekannte frühere Person gewinnen kann,
  und genau das ist die Ausnahme, die der Change Request zusagen muss.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **D — Bestätigung durch zwei Personen je Objekt, `unknown` durch die Bestätigenden ersetzt (gewählt)** | `unknown` ist nicht mehr dauerhaft; Bestand, Fehlerfälle und Löschprotokoll über einen Weg; Bestätigende sind danach auslösend | Change Request zu [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j); die unbekannte frühere Person kann gewinnen; neuer Port, Vorlage und Schreibweg |
| D1 — eine Person bestätigt, wie SPEC-403 | einfacher | eine einzige Person hebt fail-closed auf; nicht stärker als ein Neuschreiben durch eine Komplizin |
| D2 — Bestätigung je Stand statt je Objekt | feiner | `$id` nähme Positionen ohne eigenen Träger ungesehen mit, oder jeder Träger müsste vorher angelegt werden |
| D3 — `unknown` entfällt nach einer Frist | kein Vorgang | niemand hat etwas gesehen; fail-open nach der Frist |
| G' — keine Bestätigung, `unknown` bleibt (ADR-0125) | kein Change Request | Identitäten an solchen Ständen bleiben dauerhaft aus Prozessen ausgeschlossen |

## Konsequenzen

- Positiv: `unknown` ist ein Zustand mit Ausgang. Nach einem Restore und für den Bestand lässt sich die Automatisierung
  objektweise wieder einschalten, jeweils mit zwei Namen im Audit; dazu gehören die Identitäten einer gelöschten Rolle
  mit vielen Inhabern ([ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 2 b)).
- Negativ: Die unbekannte Person, die einen bestätigten Stand gesetzt hat, kann danach aus einer Verarbeitung
  gewinnen, die ihn liest; das ist die Ausnahme des Change Requests. Bestätigende werden für diese Stände dauerhaft
  auslösend. Viele Objekte werden einzeln bestätigt, nicht in einem Vorgang.
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld, der Index-Status von ADR-0125 („teils abgelöst“) und
  ARC-002 für den Port; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall im Use Case, Bestätigung | Objekt mit `unknown` an `$id`, an einer Position ohne eigenen Träger und an einer Kantenmenge mit bekanntem Eintrag W; V legt vor, F gibt frei: jeder Stand ohne `unknown`, mit W, V und F; ein Prozess weist einer Identität ohne V und F die Rolle zu, einer Identität von V wird sie abgewiesen. Rot, wenn `approve` W entfernt, wenn `propose` schon ändert, wenn die Position ohne Träger `unknown` behält oder wenn V und F nicht eingehen | `make test` |
| Fall im Use Case, Ausschlüsse | F gleich V, F über einen zweiten Principal oder eine verantwortete Dienstidentität dieselbe Person, V Person der Identität, F Person einer Identität am Ende einer Relation des Objekts: `FOUR_EYES_VIOLATION`; ohne Recht oder ohne Lesbarkeit eines Attributs `ACCESS_DENIED`; Stand zwischen Vorlage und Freigabe geschrieben: `CAUSES_CONFIRMATION_CHANGED`, nichts ersetzt; je Fall auditiert. Rot, wenn eine Prüfung fehlt | `make test` |
| Fall im Use Case, Mandant | dieselbe `objectId` in A und B, beide mit `unknown`; Bestätigung in A: B unverändert. Rot, wenn `confirm` ohne Mandant schreibt | `make test` |
| Vertragsfall `StandCauseStore` | `confirm` ersetzt allein `unknown` und entfernt keinen anderen Eintrag; `unite` entfernt nichts, auch nicht `unknown` | `make test` |
| Durchstich | Restore mit angewandtem Löschprotokoll, danach Bestätigung des betroffenen Objekts, danach Zuweisung aus einem Prozess | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert die Ausnahme in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) oder die entscheidenden Handlungen in
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j); eine neue Leseform von
Ständen kommt nach ADR-0125 Nr. 1 hinzu; oder eine Bestätigung über mehr als ein Objekt in einem Vorgang wird verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed | slice-558 |
