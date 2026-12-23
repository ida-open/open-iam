# ADR-0168: Fehlender Connector einer aktiven Nicht-IAM-Bindung hält allein diese Bindung an

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j), l),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Initialisierung), [LH-FA-26](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries)
(Negative), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m),
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md) und
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Keine der beiden
entscheidet, was eine fehlende Umsetzung bei der Initialisierung bewirkt.

**Schärft:**
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und Nr. 3 a) und e),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 b),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung)
(Einleitung), [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek), die Zeile
`PORT_NOT_CONFIGURED` in SPEC-120, SPEC-129 (Bootstrap-Fehler), [ARC-222](../../../spec/architecture.md#arc-222),
[ARC-103](../../../spec/architecture.md#arc-103)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Fehlt der Connector einer aktiven Bindung, scheitert heute die Initialisierung (`SPEC-675` Nr. 3 b)). Damit steht die
ganze Installation: auch die Fachdomäne `iam`, jede andere Fachdomäne und alle ihre Entzüge. Eine Fachdomäne kann in
diese Lage kommen, ohne dass ein Bedienfehler vorliegt, etwa wenn sie einen Connector nach einem Versionswechsel als
unverträglich abweist und nicht bindet.

**Technik oder Zusage:** Technik. Das Lastenheft verlangt für die fachdomänenunabhängige Provisionierung an keiner
Stelle, dass die Initialisierung scheitert. Es verlangt die Prüfung am Schreibaufruf
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e)): „Vor jedem Schreibaufruf
werden Aktualität des Auftrags, gültige fachliche Freigabe und technische Ausführungsberechtigung einschließlich
Zielbindung und Verwaltungsumfang geprüft.“ Und es verlangt die Meldung: „nicht ausführbare Schutzmaßnahmen werden als
Sicherheitsproblem gemeldet.“
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
lässt eine Komposition „ohne einen verlangten Port“ scheitern.
[LH-FA-26](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) verlangt bei fehlender
Port-Implementierung einen „Bootstrap-/Buildfehler“ für die „IAM-/IGA-Module“; dort bleibt es dabei (Nr. 7). Der
Connector einer anderen Fachdomäne gehört nicht zu diesen Modulen. Dass er auch kein verlangter Port nach
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
ist, ist eine **Auslegung**, kein Wortlaut: Das Lastenheft sagt nicht, welche Ports verlangt sind. Der Operator hat sie
bestätigt (siehe „Entschiedene Frage“). Für sie spricht: Ein Connector ist Voraussetzung für das Schreiben an seinem
Ziel, nicht für den Betrieb der Installation; so behandelt die Spezifikation schon eine Bindung, die nicht `ACTIVE` ist:
Fehlt ihr der Connector, startet die Installation. Wo das Lastenheft das Scheitern will, sagt es das, nämlich für die
IAM-Provisionierung ([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m)): „Fehlt in der Konfiguration
ein Ziel mit freigegebener Abbildung, ohne dass es entfernt wurde, scheitert die Initialisierung“.

**Vorhandener Mechanismus:** `SPEC-677` Nr. 2 a) 4. prüft bei jedem Versuch die eingebundene Umsetzung einer
`ACTIVE`-Bindung und weist mit `PORT_NOT_CONFIGURED` ab, wenn sie fehlt. Dieser Schutz trägt ohne Start-Abbruch.

## Entscheidung

Wir wählen **den Start der Installation mit angehaltener Bindung: Der fehlende Connector ist ein Befund der laufenden
Instanz und keine gespeicherte Sperre; die Bindung bleibt `ACTIVE`, schreibt nicht, und Bericht, Audit und Log nennen
sie**.

1. **Keine gespeicherte Sperre.** Fehlt die Umsetzung einer `ACTIVE`-Bindung einer Fachdomäne außer `iam`, führt die
   Instanz den Befund `PORT_NOT_CONFIGURED`. Sie ändert weder Zustand noch Revision noch Sperrgründe der Bindung. Jeder
   Schreibversuch wird vor dem Zugriff auf Ziel und Zugangsdaten abgewiesen.
2. **Aufträge warten statt zu verfallen.** Ein betroffener Auftrag bleibt wiederaufnehmbar, verbraucht keinen Versuch
   und wartet je Runde die Höchstwartezeit. Er geht nicht in Quarantäne: Sonst bräuchte nach der Rückkehr jeder Entzug
   eine eigene Entscheidung.
3. **Rückkehr.** Mit gleicher `connectorId` und `connectorVersion` laufen die Aufträge ohne neue Freigabe weiter, weil
   die Freigabe genau dieser Umsetzung nie endete. Mit anderer Identität oder Version greift bei der Initialisierung die
   Versionssperre nach [ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md) mit neuer Vorlage und
   Freigabe.
4. **Vorrang.** Die gespeicherten Sperrgründe gehen vor, in ihrer Reihenfolge: `BINDING_OVERLAP`, `BINDING_NOT_ACTIVE`,
   `CONNECTOR_VERSION_CHANGED`. Der Befund `PORT_NOT_CONFIGURED` steht daneben und beendet keinen von ihnen.
5. **Entzüge.** Jeder betroffene Entzug wird als unerledigt gemeldet, eine Schutzmaßnahme zusätzlich mit
   `PROTECTIVE_MEASURE_BLOCKED`, wie bei der Versionssperre. Solange derselbe Befund am selben Auftrag fortbesteht,
   entsteht die Meldung einmal, nicht je Runde.
6. **Bericht.** Der Bericht der Initialisierung nennt jede gesperrte und jede so angehaltene Bindung aller Fachdomänen
   als Feld, ein Eintrag je Bindung mit allen Gründen.
7. **`iam` bleibt.** Dort scheitert die Initialisierung weiter (`SPEC-453` Nr. 2, `SPEC-428` Nr. 3 a)).
   [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) hält die bestehenden
   Anforderungen und Sicherheitsgrenzen der IAM-Provisionierung unverändert; ein Betrieb, in dem Austritt und Sperre in
   einem Ziel ohne Wirkung bleiben, ist dort allein mit dem ausdrücklichen Entfernen durch den Betreiber zugesagt
   ([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m)).
8. **Weiter Startfehler** sind zwei Umsetzungen desselben Paars und ein ungültiger Deskriptor
   (`CONNECTOR_CONFIGURATION_INVALID`): Hier ist unklar, welche Umsetzung gemeint ist, nicht nur, dass keine da ist.

**Durchdacht:**

- **Mandanten:** Der Befund trifft je Bindung, gleich welchen Mandanten; der Bericht geht an den Betreiber und nennt
  Mandant und `bindingId`, keine Ziel-, Zugangs- oder Feldwerte.
- **Vier-Augen:** Kein Übergang nach `ACTIVE` entsteht ohne Freigabe, weil die Bindung nie `BLOCKED` war.
- **Unbekannte Ausgänge:** Ohne Connector ist kein Abgleich möglich. Die Schreibsperre bleibt mit ihrem Aufrufkontext
  bestehen und endet nur nach `SPEC-677` Nr. 3.
- **Restore:** Der Befund steht nicht in der Datenhaltung, also stellt ihn kein Restore her und hebt ihn keiner auf.
  Restore-Sperre und Befund wirken nebeneinander.
- **Gleichzeitige Instanzen:** Eine Instanz ohne Connector ändert die Bindung nicht. Übernimmt sie einen Auftrag,
  verzögert sie ihn um die Höchstwartezeit; ein gespeicherter Sperrzustand hielte ihn bis zu einer neuen Freigabe an.
  Die Pflicht zu gleicher Komposition aller Instanzen (`SPEC-675` Nr. 3 c)) bleibt.
- **Dauerhaftes Fehlen:** Soll eine Bindung bis zu einer Entscheidung sicher nicht schreiben, sperrt die Fachdomäne sie
  mit `blockBinding`; danach braucht die Rückkehr `BINDING_REOPEN`. Die Betreiberanleitung nennt beides.

## Entschiedene Frage

**Entschieden am 2026-12-23 durch den Operator: ja.** Die Installation startet, wenn einer aktiven Bindung außerhalb der
Fachdomäne `iam` der Connector fehlt; für `iam` scheitert die Initialisierung weiter. Vorgelegt war:

Darf die Installation starten, wenn allein einer Bindung außerhalb der Fachdomäne `iam` der Connector fehlt? Das ist die
Auslegung von
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(„ohne einen verlangten Port“) zusammen mit
[LH-FA-26](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries).

**Empfehlung: ja.** Kein Schutz entfällt, weil jeder Schreibaufruf die Umsetzung prüft, und die Entzüge aller übrigen
Ziele laufen weiter. Mit der Annahme dieser ADR ist die Auslegung bestätigt. Bei Nein bleibt das Scheitern der
Initialisierung, und Alternative A gilt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern: Initialisierung scheitert | Ein vergessener Connector fällt sofort auf | Ein Ziel einer Fachdomäne hält alle Fachdomänen samt Entzügen an; die Folge steht in keinem Verhältnis zum Schutz, den die Prüfung am Schreibaufruf schon gibt |
| B — Bindung beim Start mit `BLOCKED` und `PORT_NOT_CONFIGURED` speichern, Sperre beim Start mit gleicher Version selbst aufheben | Der Zustand steht im Bestand | Ein vierter gespeicherter Sperrgrund mit Rangfolge; ein Übergang nach `ACTIVE` ohne Freigabe; eine Instanz ohne Connector sperrt die Bindung für alle anderen |
| C — Wie B, aber jede Rückkehr verlangt eine neue Freigabe | Einheitlich mit der Versionssperre | Vier-Augen-Vorgang, obwohl sich an der freigegebenen Umsetzung nichts geändert hat; Entzüge warten länger |
| D — Start nur, wenn der Betreiber das Fehlen in der Komposition ausdrücklich erklärt | Vergessen und Absicht sind unterscheidbar | Die Fachdomäne weist den Connector erst beim Start ab und kann die Erklärung nicht vorab haben; ohne Erklärung bliebe der heutige Ausfall |
| **E — Befund der Instanz ohne gespeicherte Sperre (gewählt)** | Nutzt die vorhandene Prüfung; kein neuer Zustand, Code oder Port; Rückkehr ohne Sonderregel; keine Wirkung auf andere Instanzen | Ein vergessener Connector stoppt den Start nicht mehr; er ist im Bericht, im Log und im Audit zu sehen und muss dort gelesen werden |

## Konsequenzen

- Positiv: Der Ausfall bleibt auf die betroffenen Bindungen begrenzt; `iam` und andere Fachdomänen entziehen weiter.
- Negativ: Die Betreiberin muss den Bericht auswerten. Eine Anwendung, die bei angehaltener Bindung nicht starten will,
  prüft das Feld und beendet sich selbst.
- Folgepflicht: Feld im Bericht (Signaturstand von `blf-api`), Fälle `PRV-CT-72` und `PRV-CT-73`, Abschnitt der
  Betreiberanleitung. Die Zeile „fehlt sie bei einer aktiven Bindung, scheitert die Initialisierung“ entfällt für
  Fachdomänen außer `iam`.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-72`, `PRV-CT-73`; `PRV-CT-28`, `PRV-CT-29`, `PRV-CT-31`, `PRV-CT-33` und `PRV-CT-35` bleiben | `make test` |
| Signaturstand | `InitializationReport.bindingFindings`, `InitializationParticipant.checkBindings` in `blf-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Dabei nennt auch die Liste der
auditierten Vorgänge in `SPEC-679` Nr. 2 den Befund nach `SPEC-675` Nr. 3 b). Das Berichtsfeld `bindingFindings[] {
tenantId, domainId, bindingId, state, version, codes[] }` und die Operation `checkBindings` des Teilnehmers, die es
füllt, gehören zum Entwurf der Lesesichten auf Zielbindungen: Die Spezifikation verlangt die Sichtbarkeit einer
gesperrten Bindung im Bericht schon heute. Wird diese ADR vor jenem Entwurf umgesetzt, bringt sie Feld und Operation in
dieser Form mit.

**SPEC-675 Nr. 3 b),** statt „Fehlt die Umsetzung, gilt `PORT_NOT_CONFIGURED`; fehlt sie bei einer aktiven Bindung,
scheitert die Initialisierung. Für `iam` gilt die Betreiberübernahme nach SPEC-674 Nr. 4 e).“:

> Fehlt die Umsetzung, gilt `PORT_NOT_CONFIGURED`. Bei einer Bindung einer Fachdomäne außer `iam` ist das ein Befund der
> laufenden Instanz und kein gespeicherter Sperrgrund: Die Initialisierung scheitert nicht, `state`, `version` und
> Sperrgründe der Bindung bleiben unverändert, und sie schreibt nicht (SPEC-677 Nr. 2 a)). Besteht daneben ein
> gespeicherter Sperrgrund, bleibt er der maßgebliche `blockedCode`. Je solcher Bindung schreibt die Initialisierung ein
> Audit-Ereignis und einen Logeintrag der Stufe `WARN` mit `tenant_id`, Fachdomäne und `bindingId`; der Bericht nennt
> sie (SPEC-428 Nr. 1). Ist die Umsetzung bei einer späteren Initialisierung eingebunden, gilt der Vergleich nach dem
> vorigen Absatz: Bei gleicher Identität und Version schreibt die Bindung ohne neue Freigabe weiter, sonst entsteht die
> Versionssperre. Für `iam` gilt die Betreiberübernahme nach SPEC-674 Nr. 4 e); eine fehlende Umsetzung lässt dort die
> Initialisierung scheitern (SPEC-453 Nr. 2).

**SPEC-677 Nr. 2 a),** Ziffer 4 bleibt. Nach „Endet der Versuch allein durch die Versionsabweichung …“ kommt hinzu:

> Fehlt die Umsetzung (`PORT_NOT_CONFIGURED`), verbraucht der Versuch ebenso keinen Versuch. Der Auftrag geht nach
> `RETRYABLE` und wartet die Höchstwartezeit nach SPEC-166, nie nach `QUARANTINED`; Teilwirkungen und unbekannte
> Ausgänge folgen Nr. 3 und 4. Trägt der Auftrag diesen Code schon aus seinem letzten Versuch, entstehen weder
> Audit-Ereignis noch Meldung erneut, auch nicht `PROTECTIVE_MEASURE_BLOCKED`.

**SPEC-678 Nr. 1,** nach „Fehlt die Umsetzung, gilt `PORT_NOT_CONFIGURED`; eine Bindung dieses Paars kann nicht zum
Schreiben freigegeben werden.“:

> Eine schon freigegebene schreibt nicht (SPEC-675 Nr. 3 b)). `TargetConnector` gehört für keine Fachdomäne zu den
> Namen aus `requiredPorts` (SPEC-428 Nr. 1); für `iam` prüft SPEC-453 Nr. 2 die Umsetzung je `targetType`.

**SPEC-428 Nr. 3 a),** nach „die nicht gebundene Implementierung ist `PORT_NOT_CONFIGURED` (SPEC-453 Nr. 2)“:

> ; das gilt für die Ziele der Fachdomäne `iam`, für die anderen SPEC-675 Nr. 3 b)

**SPEC-120, Zeile `PORT_NOT_CONFIGURED`,** Auslöser zusätzlich:

> ; ohne `TargetConnector` einer Fachdomäne außer `iam` kein Bootstrap-Fehler, sondern Befund der Bindung und Code ihrer
> Aufträge (SPEC-675 Nr. 3 b), SPEC-677 Nr. 2 a))

**SPEC-129,** nach der Aufzählung der Bootstrap-Fehler:

> `PORT_NOT_CONFIGURED` ist außerdem Befund einer Zielbindung (SPEC-675 Nr. 3 b)).

**SPEC-681,** Einleitung, zusätzlicher Satz nach der Liste der daneben geltenden Codes:

> `PORT_NOT_CONFIGURED` am Auftrag heißt, dass die Umsetzung in der Instanz fehlt (SPEC-677 Nr. 2 a)).

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-72` | e), i) | Zwei Fachdomänen mit je einer `ACTIVE`-Bindung und offenem Entzug, allein die erste ohne Umsetzung: `READY`; `bindingFindings` nennt genau die erste mit `ACTIVE` und `PORT_NOT_CONFIGURED`; der Entzug der zweiten ist `VERIFIED`. Auftrag der ersten: kein Zugriff auf Ziel oder Zugangsdaten, `RETRYABLE` mit `PORT_NOT_CONFIGURED`, `attempts` unverändert, nächster Versuch nach der Höchstwartezeit. Je angehaltener Bindung genau ein Audit-Ereignis und ein `WARN`-Eintrag mit `tenant_id`, Fachdomäne und `bindingId`, für die zweite Fachdomäne keiner. Mit einer Schutzmaßnahme und gestellter Uhr über drei Runden: genau ein `PROTECTIVE_MEASURE_BLOCKED` und eine Abweisung im Audit. Dieselbe Lage für `iam`: Die Initialisierung scheitert mit `PORT_NOT_CONFIGURED` |
| `PRV-CT-73` | e), i), j) | Fortsetzung von `PRV-CT-72`, je eigener Lauf: gleiche Identität und Version wieder gebunden, die Bindung hat dieselbe `version`, der Entzug läuft ohne Freigabe; andere Version, Versionssperre nach `PRV-CT-28`; daneben manuelle Sperre bzw. `BINDING_OVERLAP`, Auftragscode `BINDING_NOT_ACTIVE`, `blockedCode` unverändert, der Bericht nennt beide Gründe; Schreibsperre aus einem unbekannten Ausgang besteht nach der Rückkehr fort; zwei Instanzen, eine ohne Umsetzung übernimmt den Auftrag zuerst: Die andere führt ihn nach gestellter Uhr aus |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Abschnitt „Auftrag der Provisionierungsbibliothek“, ein
Satz: „Fehlt die Umsetzung einer Zielbindung einer anderen Fachdomäne als `iam`, schreibt allein diese Bindung nicht;
die Installation startet und nennt sie im Bericht.“ [ARC-103](../../../spec/architecture.md#arc-103): Der Bericht nennt
gesperrte und angehaltene Zielbindungen.

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Start trotz fehlender Umsetzung | Initialisierung wirft `PORT_NOT_CONFIGURED` | `PRV-CT-72` |
| Keine gespeicherte Sperre | Initialisierung setzt `BLOCKED` | `PRV-CT-73`, zweite Instanz und unveränderte `version` |
| Kein Versuchsverbrauch, keine Quarantäne | Versuch zählt oder Zustand `QUARANTINED` | `PRV-CT-72` |
| Meldung einmal | Ereignis je Runde | `PRV-CT-72` |
| Audit und Log beim Start | Audit-Ereignis fehlt; `WARN`-Eintrag fehlt; Eintrag auch für die unauffällige Bindung | `PRV-CT-72` |
| Vorrang | Befund vor manueller Sperre | `PRV-CT-73` |
| `iam` | Ausnahme gilt auch für `iam` | `PRV-CT-72` |

**Gesucht nach** `PORT_NOT_CONFIGURED`, `TargetConnector`, `requiredPorts`, „scheitert die Initialisierung“,
`InitializationReport`. Gelesen und mit ihrem Ausgang: `SPEC-428` Nr. 1, 3 a), 3 c) (Broker: Ausfall eines Randsystems
stoppt den Start nicht, gleiche Linie) — ergänzt; `SPEC-453` Nr. 2 — bleibt, gilt für `iam`; `SPEC-674` Nr. 3
(`ProvisioningAuthority` ohne Umsetzung `DENY`) und Nr. 4 e) — bleibt; `SPEC-675` Nr. 3 b), `SPEC-677` Nr. 2 a),
`SPEC-678` Nr. 1, `SPEC-120`, `SPEC-129`, `SPEC-681` — geändert; `PRV-CT-31` (fehlende Umsetzung lässt die Freigabe aus)
— bleibt, betrifft die Freigabe; `LIB-E2E-003` (erforderliche Port-Implementierung) — bleibt, `TargetConnector` ist kein
solcher Port. Die übrigen Fundstellen von `PORT_NOT_CONFIGURED` betreffen Ports des Kerns und der IAM-Module.

## Re-Evaluierungs-Trigger

Eine Betreiberin meldet einen Produktivbetrieb, in dem ein versehentlich nicht gebundener Connector trotz Bericht,
Logeintrag und Audit unbemerkt blieb und ein Entzug dadurch ausfiel, festgehalten als Beobachtung im
Beobachtungs-Register; oder das Lastenheft erlaubt der IAM-Provisionierung einen Betrieb ohne Connector eines Ziels.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | unabhängig entscheidbar von [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) |
| 2026-12-23 | Accepted durch den Operator, samt der Auslegung zu [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) und [LH-FA-26](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | „Entschiedene Frage“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
