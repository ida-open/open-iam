# ADR-0244: Leserecht am Objekt als Voraussetzung für das Ändern

**Status:** Proposed

**Datum:** 2026-12-31

**Autor:** Claude (Architect)

**Bezug:** [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und c),
[ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md) — beide bleiben
unverändert, diese Entscheidung ergänzt sie

**Schärft:** [`SPEC-383`](../../../spec/specification.md#spec-383--aktionen) Nr. 3 und Nr. 4,
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 e),
[`SPEC-443`](../../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4,
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 7 d),
[`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 3,
`SPEC-057` (SEC-29, SEC-44, SEC-103, SEC-131), `SPEC-085` (E2E-055), `SPEC-317` (GOV-E2E-022) und die Prüffälle
POL-E2E-010, POL-E2E-031, QUE-E2E-022 und BES-E2E-013,
[`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) verlangt, dass niemand fremde Objekte über die
API oder Fehlermeldungen ausliest. Die Spezifikation folgert daraus, dass ein nicht lesbares Objekt immer mit
`ACCESS_DENIED` beantwortet wird. Für einen Principal, der ändern, aber nicht lesen darf, fragte sie das Leserecht aber
nirgends. Ob er ändern darf, sagt das Lastenheft nicht ausdrücklich.

**Bedrohung:** Ein solcher Principal ruft `update` oder `delete` auf und liest aus der Antwort ab, ob das Objekt
besteht, welche Version es hat, ob es referenziert wird und ob sein Typ verwaltet ist (THR-048).

## Entscheidung

Wir wählen **das Leserecht am Objekt als Voraussetzung jeder Änderung eines bestehenden Objekts über die Objekt- und
Relationsports**.

1. **Voraussetzung:** Ändern, Löschen sowie Anlegen und Entfernen einer Relation verlangen `object.read` am geänderten
   Objekt, bei einer Relation an ihrer Quelle. Für das Ziel gilt weiter: vorhanden und lesbar, sonst dieselbe
   Abweisung wie für ein nicht vorhandenes.
2. **Erste Frage:** Das Leserecht steht nach Mandant, Identität, dem Vergleich der `commandId` und den Sperren, aber vor
   jeder anderen Frage und vor Existenz, Version und Zustand. Fehlt es, ist die Antwort immer `ACCESS_DENIED`. Eine
   schon verwendete `commandId` mit anderem Inhalt endet vorher; das zeigt allein den eigenen früheren Aufruf.
3. **Wiederholung:** Eine Wiederholung liefert das gespeicherte Ergebnis nur mit Leserecht.
4. **Grenze:** Das Anlegen eines Objekts verlangt es nicht. Wege ohne Frage an den Port, darunter Prozesse,
   Neuberechnung und Läufe führender Quellen, bleiben ohne Erlaubnis. Das Leserecht am einzelnen Attribut ist keine
   Voraussetzung, es zu setzen.
5. **Offen:** Befehle anderer Ports mit eigener Aktion, etwa der Organisation, der Zuweisungen oder des Lebenszyklus,
   sind nicht Teil dieser Entscheidung. Ob sie das Leserecht am geänderten Objekt voraussetzen sollen, ist gesondert zu
   entscheiden; bis dahin gilt ihr Abschnitt der Spezifikation.

Löschen und Relationen folgen aus demselben Grund wie das Ändern: Auch ihr Erfolg und ihre übrigen Codes sagen, dass das
Objekt besteht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kein Leserecht, Antwort nach dem Stand | Schreibende Dienste kommen mit einem Recht aus | Existenz, Version und Zustand eines nicht lesbaren Objekts sind ablesbar; widerspricht [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |
| B — Kein Leserecht, jeder Fehler wird zu `ACCESS_DENIED` | Schreibende Dienste laufen weiter; Fehler verraten nichts | Der Erfolg verrät Existenz und Version; ein Versionskonflikt ist für den Aufrufer nicht behebbar |
| C — Eigene Aktion für das Ändern ohne Leserecht | Der Sonderfall ist im Modell sichtbar und einzeln erlaubt | Erweitert die geschlossene Menge der Aktionen und nimmt die Auskunft ausdrücklich in Kauf, ohne dass das Lastenheft den Bedarf nennt |
| D — Leserecht als Voraussetzung (**gewählt**) | Eine Regel für jede Antwort; wer die erwartete Version nennt, durfte sie lesen | Principals mit Änderungs-, aber ohne Leserecht scheitern, bis das Modell es ergänzt |

## Konsequenzen

- Positiv: Ohne Leserecht unterscheiden sich ein vorhandenes, ein nicht vorhandenes, ein veraltetes und ein
  referenziertes Objekt in der Antwort nicht. Ausgenommen bleibt eine nicht auswertbare Policy (THR-048); die
  Antwortzeit gleicht das Framework weiter nicht an.
- Negativ: Ein Modell, das `object.update`, `object.delete` oder `relation.*` ohne `object.read` erlaubt, reicht für
  diese Aufrufe nicht mehr. Eine Abfrage nach einer einzelnen Aktion sagt nur etwas über diese Aktion; die
  Spezifikation sagt es dem Aufrufer.
- Negativ: Wer allein am gelöschten Objekt lesen durfte, erhält für die Wiederholung des Löschens `ACCESS_DENIED`.
- **Akzeptiert:** Setzt jemand ein Attribut, dessen Wert er nicht lesen darf, kann er an der ausbleibenden neuen Version
  erkennen, dass der Wert schon galt, und an einer verletzten Eindeutigkeit, dass ein anderes Objekt ihn trägt. Er
  braucht dafür die Schreiberlaubnis, ein Versuch mit anderem Wert ändert das Objekt und ist auditiert.

## Fitness Function

| Prüfung | Erwartung | Rote Mutation | Make-Target |
|---|---|---|---|
| `SEC-131` | Gleiche Antwort ohne Leserecht in jedem Stand, einzige Frage `object.read`, keine Wirkung; Gegenproben gelingen | Die Frage entfällt; sie steht nach `object.update`; sie fehlt bei der Wiederholung; sie steht auch vor einem Prozessbefehl | `make test`, `make e2e-embedded` |
| `SEC-29` (b) und (e) | (3) scheitert am Leserecht, die übrigen am Verbot für das Attribut bzw. am Ziel | Leserecht wird beim Ändern nicht gefragt | `make e2e-embedded` |
| `OCP-SC-11` („jede Operation verlangt ihr Recht“), ergänzt um Principals mit allen Rechten außer `object.read` | `update`, `delete`, `createRelation` und `deleteRelation` `ACCESS_DENIED`, `create` gelingt | Eine Operation lässt die Frage aus | `make contract-test` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald eine Änderung des Lastenhefts einen Principal zusagt, der Objekte ändert, ohne sie lesen zu dürfen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed | Richtungsentscheidung des Auftraggebers zum Ändern; der Wortlaut und die Erstreckung auf Löschen und Relationen sind nicht angenommen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
