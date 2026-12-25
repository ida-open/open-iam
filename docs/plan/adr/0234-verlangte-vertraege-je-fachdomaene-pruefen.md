# ADR-0234: Der Start prüft verlangte Verträge je Fachdomäne

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:**
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
„Negative (Initialisierung)“, [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
a) und e), [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) — bleibt; ein Connector ist kein verlangter
Vertrag, [ADR-0181](0181-zurueckhalten-bei-der-initialisierung.md) und
[ADR-0199](0199-zulassung-eines-connectors-durch-die-fachdomaene.md) — bleiben

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und Nr. 3 a),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 h), `SPEC-677` Nr. 2 c), `SPEC-120`, `SPEC-681`, `SPEC-682` (`PRV-CT-224`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein Teilnehmer der Initialisierung nennt über `requiredPorts` die Verträge, ohne die sein Modul nicht starten darf. Er
nennt bloße Namen. Einige Verträge gelten aber je Fachdomäne. Bindet eine gemeinsame Installation einen davon allein für
eine andere Fachdomäne, sagt die Spezifikation nicht, ob der Name erfüllt ist.

Nicht jedes Fehlen fällt danach auf. Ohne `ProvisioningAuthority` wird jede Operation abgewiesen. Ohne
`InitializationHoldCheck` hält die Fachdomäne nach einem Neustart nichts zurück, und ohne `ConnectorAdmission` ist jeder
Connector zugelassen. Was ohne `ReleaseCheck` geschieht, ist nicht festgelegt.

**Technik oder Zusage:** Technik.
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
verlangt schon, dass eine Komposition ohne einen verlangten Port „mit Nennung des Ports“ scheitert. Verlangt ist der
Vertrag für die eigene Fachdomäne.

**Bedrohung:** Eine Schutzfunktion einer Fachdomäne fehlt nach einem Fehler in der Komposition, und niemand bemerkt es.

## Entscheidung

Wir wählen: **Ein Teilnehmer nennt seine Fachdomäne, und ein je Fachdomäne gebundener Vertrag erfüllt einen verlangten
Namen allein, wenn er für genau diese Fachdomäne gebunden ist.**

1. `InitializationParticipant` erhält `domainId()`, ohne Angabe kein Wert. `requiredPorts` bleibt unverändert.
2. Fehlt der Vertrag, scheitert die Initialisierung mit `PORT_NOT_CONFIGURED`; `port` nennt den Vertrag, `parameter` die
   Fachdomäne. Dasselbe gilt für eine zweite Umsetzung derselben Fachdomäne.
3. Vergisst ein Teilnehmer seine Fachdomäne, erfüllt keine Bindung den Namen. Der Fehler fällt beim Start auf.
4. Die Bibliothek verlangt von sich aus nichts Neues. Was eine Fachdomäne braucht, weiß ihr Modul.
5. Ohne `ReleaseCheck` beginnt kein Schreibaufruf; der Auftrag wartet wie bei einem fehlenden Connector, auch ein
   Entzug. Er wird gemeldet und nie verworfen.
6. Für `iam` ändert sich nichts.

**Verhältnis zu ADR-0168:** Dort startet die Installation, wenn allein ein Connector fehlt, damit ein Ziel nicht alle
Fachdomänen anhält. Hier hält ein fehlender Vertrag den Start an, aber nur, wenn das Modul ihn ausdrücklich verlangt.
Ein Connector gehört weiter nicht zu den verlangten Namen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern, jedes Modul prüft in `validateConfiguration` selbst | Keine neue Operation | Jede Fachdomäne baut dieselbe Prüfung; das Modul sieht allein, was ihm übergeben wurde, nicht, was die Bibliothek bindet |
| B — Fachdomäne im Namen, etwa `ReleaseCheck:net` | Keine neue Operation | Eine Form in einem Text, die niemand prüft; ein bloßer Name gälte weiter als erfüllt |
| C — Alle Verträge für jede Fachdomäne Pflicht | Nichts kann fehlen | Mehrere sind bewusst freigestellt; eine Fachdomäne ohne Bedarf müsste leere Umsetzungen binden |
| D — Wie der fehlende Connector: Start gelingt, Befund im Bericht | Andere Fachdomänen laufen weiter | Der Schutz fehlt im Betrieb, bis jemand den Bericht liest |
| **E — Teilnehmer nennt seine Fachdomäne (gewählt)** | Eine Operation; vorhandene Namen bleiben; Vergessen fällt beim Start auf | Ein Fehler in einer Fachdomäne hält den Start aller an |

## Konsequenzen

- Positiv: Ein fehlender Vertrag wird vor dem ersten Schreiben gemeldet, mit Vertrag und Fachdomäne.
- Negativ, akzeptiert: Der Fehler in einer Fachdomäne hält auch `iam` und deren Entzüge an, bis die Komposition stimmt.
  Er hängt allein an der Komposition und fällt beim ersten Start mit ihr auf.
- Grenze: Nennt das Modul einen Vertrag nicht, dessen Fehlen unbemerkt bliebe, startet die Installation ohne ihn.
- Folgepflicht: Signaturstand von `blf-api`; Anleitung zur Komposition.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Name gilt durch die Bindung einer anderen Fachdomäne als erfüllt | `PRV-CT-224` | `make contract-test` |
| Teilnehmer ohne `domainId` wird übergangen | `PRV-CT-224` | `make contract-test` |
| `parameter` bleibt leer | `PRV-CT-224` | `make contract-test` |
| Zweite Umsetzung ersetzt die erste | `PRV-CT-224` | `make contract-test` |
| Ohne `ReleaseCheck` wird geschrieben oder der Auftrag verworfen (je eine) | `PRV-CT-224` | `make contract-test` |
| Die blockierte Schutzmaßnahme wird nicht oder je Übernahme gemeldet (je eine) | `PRV-CT-224` | `make contract-test` |

## Re-Evaluierungs-Trigger

Ein Betreiber meldet, dass ein fehlender Vertrag einer Fachdomäne die Entzüge einer anderen im laufenden Betrieb
angehalten hat. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed, Anlass ist eine Frage von Open NET | — |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0234`.
