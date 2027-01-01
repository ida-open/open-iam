# ADR-0244: Leserecht als Voraussetzung für das Ändern

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** Claude (Architect)

**Bezug:** [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und c),
[ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md) — beide bleiben
unverändert, diese Entscheidung ergänzt sie

**Schärft:** [`SPEC-383`](../../../spec/specification.md#spec-383--aktionen) mit Nr. 3 und Nr. 4,
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 9 b),
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 4 e) und Nr. 5 e),
[`SPEC-443`](../../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4,
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 7 d),
[`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 3,
`SPEC-057` (SEC-29, SEC-43, SEC-44, SEC-103, SEC-130, SEC-131), THR-048 im Bedrohungsregister, `SPEC-085` (E2E-055),
`SPEC-317` (GOV-E2E-022) und die Prüffälle POL-E2E-010, POL-E2E-031, QUE-E2E-009, QUE-E2E-022,
BES-E2E-011 und BES-E2E-013,
[`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) verlangt, dass niemand fremde Objekte über die
API oder Fehlermeldungen ausliest. Die Spezifikation folgert daraus, dass ein nicht lesbares Objekt immer mit
`ACCESS_DENIED` beantwortet wird. Für einen Principal, der ändern, aber nicht lesen darf, fragte sie das Leserecht aber
nirgends.

[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) verlangt jetzt für
Änderungen über die Objektverwaltung das Leserecht; der Auftraggeber hat den Buchstaben am 2026-12-31 freigegeben. Diese
Entscheidung setzt ihn um.

**Bedrohung:** Ein solcher Principal ruft `update` oder `delete` auf und liest aus der Antwort ab, ob das Objekt
besteht, welche Version es hat, ob es referenziert wird und ob sein Typ verwaltet ist (THR-048). Wer das Objekt, aber
eines seiner Attribute nicht lesen darf, setzt es auf einen vermuteten Wert: Bleibt eine neue Version aus oder wird ein
von einer Quelle geführtes Attribut nicht abgewiesen, stimmte die Vermutung.

## Entscheidung

Wir wählen **das Leserecht als Voraussetzung jeder Änderung eines bestehenden Objekts über die Objekt- und
Relationsports, am Objekt und am geänderten Attribut**.

1. **Voraussetzung:** Ändern, Löschen sowie Anlegen und Entfernen einer Relation verlangen `object.read` am geänderten
   Objekt, bei einer Relation an ihrer Quelle. Beim Anlegen gilt für das Ziel weiter: vorhanden und lesbar, sonst
   dieselbe Abweisung wie für ein nicht vorhandenes. Eine Relation mit nicht lesbarem Ziel zu entfernen, ist
   `ACCESS_DENIED` wie das Lesen dieser Relation.
2. **Leserechte zuerst:** Alle Leserechte eines Aufrufs stehen nach Mandant, Identität, dem Vergleich der `commandId`
   und den Sperren, aber vor jeder anderen Frage und vor Existenz, Version und Zustand: am Objekt bzw. an der Quelle,
   dann je geändertem Attribut, dann am Ziel je entfernter Relation. So hängt die Antwort nicht davon ab, was derselbe
   Aufruf sonst nennt. Fehlt eines, ist die Antwort immer `ACCESS_DENIED`. Eine schon verwendete `commandId` mit anderem
   Inhalt endet vorher; das zeigt allein den eigenen früheren Aufruf.
3. **Attribut:** Ein Attribut eines bestehenden Objekts setzt oder entfernt nur, wer es dort lesen darf. `HIDE` und
   `DENY` ergeben gleich `ACCESS_DENIED`, vor jeder Prüfung, deren Ausgang vom gespeicherten Wert abhängt.
4. **Wiederholung:** Eine Wiederholung liefert das gespeicherte Ergebnis nur mit denselben Leserechten.
5. **Grenze:** Das Anlegen eines Objekts verlangt kein Leserecht, auch nicht an den Attributen. Wege ohne Frage
   an den Port, darunter Prozesse, Neuberechnung und Läufe führender Quellen, bleiben ohne Erlaubnis.
6. **Offen:** Befehle anderer Ports mit eigener Aktion, etwa der Organisation, der Zuweisungen oder des Lebenszyklus,
   sind nicht Teil dieser Entscheidung. Ob sie das Leserecht am geänderten Objekt voraussetzen sollen, ist gesondert zu
   entscheiden; bis dahin gilt ihr Abschnitt der Spezifikation.

Löschen und Relationen folgen aus demselben Grund wie das Ändern: Auch ihr Erfolg und ihre übrigen Codes sagen, dass das
Objekt besteht.

**Vom Auftraggeber entschiedene Folgen** (2026-12-31, mit
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o)):

- Beim Anlegen einer Relation gilt ein nicht lesbares Ziel als nicht vorhanden, auch wenn sie mit dem Objekt entsteht.
- Das Anlegen eines Objekts verlangt kein Leserecht an ihm und seinen Attributen.
- Eine Wiederholung wird nach entzogenem Leserecht abgewiesen, auch die eines gelungenen Löschens, wenn das Recht allein
  an diesem Objekt bestand.
- Dass ein genanntes Objekt nicht besteht, erfährt nur, wer dessen Typ uneingeschränkt lesen darf, bei einer Relation
  beide Typen.
- Das Löschen eines Objekts entfernt auch Relationen, deren anderes Ende der Handelnde nicht lesen darf.
- Prozesse und Systemläufe sind ausgenommen, auch wo ein Prozess eine ausdrückliche Erlaubnis für ein Merkmal braucht.

**Weitere Folgen**, die sich aus der Regel ergeben:

- Das Löschen eines Objekts verlangt kein Leserecht an seinen Attributen.
- Eine verletzte Eindeutigkeit zeigt dem, der das Attribut lesen und schreiben darf oder ein Objekt anlegt, weiter, dass
  ein anderes Objekt den Wert trägt. Diese Restauskunft ist dem Auftraggeber genannt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kein Leserecht, Antwort nach dem Stand | Schreibende Dienste kommen mit einem Recht aus | Existenz, Version und Zustand eines nicht lesbaren Objekts sind ablesbar; widerspricht [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |
| B — Kein Leserecht, jeder Fehler wird zu `ACCESS_DENIED` | Schreibende Dienste laufen weiter; Fehler verraten nichts | Der Erfolg verrät Existenz und Version; ein Versionskonflikt ist für den Aufrufer nicht behebbar |
| C — Eigene Aktion für das Ändern ohne Leserecht | Der Sonderfall ist im Modell sichtbar und einzeln erlaubt | Erweitert die geschlossene Menge der Aktionen und nimmt die Auskunft ausdrücklich in Kauf, ohne dass das Lastenheft den Bedarf nennt |
| D — Leserecht allein am Objekt | Ein Dienst kann ein Attribut setzen, ohne es zu lesen | Eine ausbleibende Version und die Abweisung eines geführten Attributs bestätigen einen vermuteten Wert |
| E — Leserecht am Objekt; ein nicht lesbares Attribut gilt beim Setzen stets als Änderung | Eine ausbleibende Version verrät nichts mehr | Neue Versionen, Ereignisse und Audit ohne geänderten Wert; ein geführtes Attribut bleibt erratbar, weil ein gleicher Wert dort zulässig ist |
| F — Leserecht am Objekt und am geänderten Attribut (**gewählt**) | Eine Regel für jede Antwort; wer die erwartete Version nennt, durfte sie lesen | Principals mit Änderungs-, aber ohne Leserecht scheitern, bis das Modell es ergänzt |

## Konsequenzen

- Positiv: Ohne Leserecht unterscheiden sich ein vorhandenes, ein nicht vorhandenes, ein veraltetes und ein
  referenziertes Objekt in der Antwort nicht. Ausgenommen bleibt eine nicht auswertbare Policy (THR-048); die
  Antwortzeit gleicht das Framework weiter nicht an. Den Wert eines nicht lesbaren Attributs bestätigt das Ändern nicht.
- Negativ: Ein Modell, das `object.update`, `object.delete` oder `relation.*` ohne `object.read` erlaubt, reicht für
  diese Aufrufe nicht mehr. Eine Abfrage nach einer einzelnen Aktion sagt nur etwas über diese Aktion; die
  Spezifikation sagt es dem Aufrufer.
- Negativ: Ein Dienst, der ein Attribut nur schreibt, etwa ein Geheimmerkmal, scheitert an bestehenden Objekten, bis das
  Modell oder die eigene Umsetzung ihm `attribute.read` dafür gibt; damit sieht er auch den Wert. Beim Anlegen genügt
  `attribute.write`. Die Anwenderdokumentation und die Hinweise zur Version nennen das.
- Negativ: Wer das Ziel einer Relation nicht lesen darf, entfernt sie nicht einzeln. Mit dem Löschen der Quelle
  entfällt sie weiter.
- Negativ: Wer allein am gelöschten Objekt lesen durfte, erhält für die Wiederholung des Löschens `ACCESS_DENIED`.
- Restauskunft: Eine verletzte Eindeutigkeit zeigt weiter, dass ein anderes, auch ein nicht lesbares Objekt den Wert
  trägt. Das folgt aus der Eindeutigkeit selbst und steht im Bedrohungsregister bei THR-048.

## Fitness Function

| Prüfung | Erwartung | Rote Mutation | Make-Target |
|---|---|---|---|
| `SEC-131` | Gleiche Antwort ohne Leserecht am Objekt, am Ziel einer entfernten Relation und am Attribut, in jedem Stand und ohne Wirkung; Gegenproben gelingen | Eine Frage entfällt; `object.read` steht nach `object.update`; eine Frage fehlt bei der Wiederholung; sie steht auch vor einem Prozessbefehl; die Existenz einer Relation hängt allein am Typ der Quelle; ein gleicher Wert gelingt ohne `attribute.read`; `RELATION_INVALID` steht vor einem Leserecht | `make test`, `make e2e-embedded` |
| `SEC-130` | Je Attribut `attribute.read` vor `attribute.write`; Lesen erlaubt und Schreiben verboten sowie umgekehrt weisen das Ändern ab; beim Anlegen keine Lesefrage | `attribute.read` entfällt vor dem Setzen; `HIDE` lässt das Setzen zu; das Anlegen fragt `attribute.read` | `make test`, `make e2e-embedded` |
| `SEC-29` (b) und (e) | (3) scheitert am Leserecht für das Objekt, (4) in (b) an dem für das Attribut, die übrigen am Verbot für das Attribut bzw. am Ziel | Leserecht wird beim Ändern nicht gefragt | `make e2e-embedded` |
| `QUE-E2E-009` | Ohne Leserecht am geführten Attribut dieselbe Antwort für gleichen und anderen Wert | Die Prüfung geführter Attribute steht vor dem Leserecht | `make e2e-embedded` |
| `OCP-SC-05` und `OCP-SC-09` | Entfernen einer Relation mit verborgenem Ziel `ACCESS_DENIED` | Entfernen antwortet `RELATION_INVALID` | `make contract-test` |
| `OCP-SC-11` („jede Operation verlangt ihr Recht“), ergänzt um Principals mit allen Rechten außer `object.read` bzw. `attribute.read` | Ohne `object.read` sind `update`, `delete`, `createRelation` und `deleteRelation` `ACCESS_DENIED`, ohne `attribute.read` das Setzen des Attributs; `create` gelingt | Eine Operation lässt die Frage aus | `make contract-test` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald eine Änderung des Lastenhefts einen Principal zusagt, der Objekte oder Attribute ändert, ohne sie
lesen zu dürfen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed | Der Auftraggeber hat [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) und die sechs Folgen freigegeben; diese ADR ist nicht angenommen |
| 2026-12-31 | Accepted | Annahme durch den Auftraggeber samt den zugehörigen Spezifikationstexten |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
