# ADR-0226: Ohne belegte Teile sendet der Connector nichts

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md), allein der Satz „jede andere Operation weist der
Connector nur dann mit `WRITE_LOCKED` ab, wenn sie die Teile ändert“ und der gleiche Gedanke unter „Und ein Connector,
der die Teile vorher nicht bestimmen kann?“, soweit er vor dem Schreiben die Teile zu lesen hat.
[ADR-0186](0186-schutz-der-teile-beim-schreiben.md), allein im Wortlaut zu SPEC-678 Nr. 1 die Worte „misslingt das
Lesen, ist es `RETRYABLE`“, soweit das Leserecht fehlt oder nicht belegt ist. Alles Übrige gilt fort.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) und i),
[ADR-0225](0225-leserecht-des-connectors-belegen.md) — bleibt; was als Beleg des Leserechts zählt

**Schärft:** [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PTC-CT-14`, `PRV-CT-141`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Ressource kann Teile eines Ziels über ein anderes Objekt betreffen, etwa eine Regel über eine Gruppe von Ports.
Manche Ziele lassen beim Lesen weg, was das Konto nicht sehen darf. Dann zeigt die Gruppe allein p1, obwohl auch p9 zu
ihr gehört, und p9 liegt außerhalb der Bindung.

[ADR-0225](0225-leserecht-des-connectors-belegen.md) verlangt den Beleg des Leserechts, nennt aber kein eigenes Ergebnis
für die Teile. Nach [ADR-0186](0186-schutz-der-teile-beim-schreiben.md) wäre ein misslungenes Lesen vor einem Entzug
`RETRYABLE`, auch wenn das Recht auf Dauer fehlt.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt schon die Prüfung
des Umfangs vor jedem Schreibaufruf und weist nicht sicher Bestimmbares ab.

## Entscheidung

Die Teile einer Ressource sind nur bestimmt, wenn das Konto jede Angabe lesen darf, aus der sie folgen, auch an einem
anderen Objekt. Hat der Connector sie zu bestimmen und fehlt das, sendet er nichts und nennt `WRITE_LOCKED`, auch vor
einem Entzug und einem `DELETE`.

Das gilt außer für `iam`. `RETRYABLE` bleibt, wenn das Lesen vorübergehend misslingt oder sich die Antworten davor und
danach unterscheiden. Zeigt das Lesen schon einen fremden Teil, bleibt es bei `FIELD_NOT_MANAGED`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `RETRYABLE` auch bei fehlendem Recht | Ein Code für jedes misslungene Lesen | Wiederholt ohne Aussicht, die Sicherheitsmeldung kommt spät |
| B — Entzug trotzdem senden | Der Zugang endet | Kann einen fremden Bereich treffen; [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt vor jedem Schreibaufruf die Prüfung des Umfangs |
| C — `CONNECTOR_PERMANENT_FAILURE` | Wie bei anderem fehlendem Leserecht | Die Bibliothek erkennt nicht, dass es an den Teilen liegt |
| **D — `WRITE_LOCKED` (gewählt)** | Die Bibliothek hält den Auftrag sofort an und meldet ihn als Sicherheitsproblem | Der Entzug steht still, bis das Recht da ist |

## Konsequenzen

- Positiv: Der Connector sendet nichts, solange nicht belegt ist, welche Teile er trifft. Das kleine Fenster zwischen
  Lesen und Schreiben an Klassen in `unguardedClasses` ([ADR-0186](0186-schutz-der-teile-beim-schreiben.md)) und die
  Grenze des Belegs ([ADR-0225](0225-leserecht-des-connectors-belegen.md)) bleiben.
- Negativ, akzeptiert: Fehlt das Recht, steht an jeder Ressource dieser Gruppe alles still, auch der Entzug. Der Zugang
  bleibt so lange offen und wird gemeldet. Ist das Recht wieder da, gibt eine berechtigte Person jeden angehaltenen
  Auftrag mit `RESUME` frei. Kommt es nie, bleibt die Stilllegung der Bindung.
- Grenze, akzeptiert: Bei einer Klasse außerhalb von `unguardedClasses` liest der Connector die Teile nicht vor jedem
  Schreiben. Dort hält das vorangehende Lesen der Bibliothek an, und `partsGuarded` deckt die Zeit danach.
- Grenze: `iam` ist nicht erfasst, wie in [ADR-0225](0225-leserecht-des-connectors-belegen.md).

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Eine Gruppe, die allein p1 zeigt, gilt als bestimmt | `PTC-CT-14` (a) | `make contract-test` |
| Beleg allein für die Ressource, nicht für die Gruppe geprüft | `PTC-CT-14` (a) | `make contract-test` |
| Verschwiegene Gruppe gilt als „betrifft keinen Teil“ | `PTC-CT-14` (b) | `make contract-test` |
| Rechte allein vor dem Lesen abgefragt | `PTC-CT-14` (c) | `make contract-test` |
| Abweisung mangels Recht gilt als `RETRYABLE` | `PTC-CT-14` (d) | `make contract-test` |
| Entzug oder `DELETE` trotzdem gesendet, auch allein für das sichtbare Mitglied | `PTC-CT-14` (a) | `make contract-test` |
| Bibliothek meldet den abgewiesenen Entzug nicht | `PRV-CT-141` | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet, dass Entzüge deshalb wiederholt stillstehen.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass ist eine Frage von Open NET | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator; Index führt ADR-0175 und ADR-0186 als teils abgelöst durch 0226 | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0226`.
