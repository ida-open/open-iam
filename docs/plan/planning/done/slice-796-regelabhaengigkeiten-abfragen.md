# Slice slice-796: Regelabhängigkeiten abfragen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-456` Nr. 1, Nr. 4 und Nr. 7 · `SPEC-027` · `SPEC-041` i) · `SPEC-042` h) · `SPEC-442` ·
`SPEC-466` (`REG-E2E-017`) · `SPEC-057` (`SEC-93`) · `SPEC-085` (`E2E-020`) · `SPEC-300` — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-796)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer `schema.read` hat, erfährt in der Basiskomposition mit PostgreSQL je Regel, welche Attribute sie über
welchen Pfad liest und welches sie schreibt. Das ist die Operation `analyzeDependencies`.

**Bindung:** `BusinessLogicRuntime` ist nach diesem Slice noch nicht gebunden. Die Komponente ist über die
Basiskomposition erreichbar; den Port bindet
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md),
wenn
alle vier Operationen gebaut sind.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Bindung von `BusinessLogicRuntime`, nicht `validate` und `evaluate` —
  [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- Nicht `findByAttribute` — [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md).
- Aus `SEC-93` nur der Teil mit `schema.read`: Die Teile zu `process.read` und `recalculation.resume` gehören zu anderen
  Ports.
- Nicht die weitere Komposition —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Abfrage:** Die Komponente liefert die Regeln aktiver, gewählter und früherer Stände mit Lesewegen und
      geschriebenem Attribut (A1, A2, A4).
- [x] **Schutz und Fehler:** Recht, Mandant und Integrität sind geprüft, und die Abfrage liest keine Objekte (A3, A5 bis
      A7).
- [x] **Nachweis:** `REG-E2E-017`, der Teil von `SEC-93` mit `schema.read` und aus `E2E-020` der Aufruf mit zwei
      verschiedenen Mandanten laufen in `make e2e-embedded`; `BLR-SC-09`
      läuft gegen die Komponente.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (neue Komponente) | neu | Prüfung, Auswahl der Stände, geordnete Projektion |
| ebenda, `RuleStands.kt` | update | Lesewege und Schreibziel je Regel am geladenen Stand |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Lesewege von `DECIDE` und `REJECT` neben dem Berechnungsgraphen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: `Basiskomposition.kt` | update | Komponente erreichbar |
| neue Klasse in `blf-engine`, `src/test/` | neu | Zellen der Stufe Unit; `BLR-SC-09` über einen Testaufbau, der allein diese Operation durchreicht |
| `referenzanwendung/src/test/` (Vertragsaufbau) | neu | Abfrage durch die Engine im Laufzeitvertrag |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Klasse) | neu | Zellen der Stufe E2E |
| `ProtectedValuesDurchstichTest.kt` | update | vorhandene Aufzeichnung von Log und Ausgaben gemeinsam nutzen |
| `MutationRightsFixture.kt` in der Referenzanwendung | update | Leserecht am Aufbau und SQL-Beobachtung |
| `harness/sensors/test.md` | update | Umfang des Vertragsaufbaus |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen, falls der Lauf sie nennt; das Delta wird vorher gelesen |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |


**Abgleich vor Code:** Ein Pfad je Zugriff kommt bei der Typprüfung aus `RuleChecker.resultType`.
Der Berechnungsgraph bleibt auf berechnende Regeln begrenzt. `RuleStands` liest aus dem Katalog in der
Transaktion der Abfrage. Zwei neue Fälle in der Engine prüfen die Projektion und den Lesezugang.
Das Vertragskit nutzt Test-Fixtures, die in der Referenzanwendung vorliegen.

**Benannt statt gebaut:** Die Freigabe von `REQUEST_ACTION` trägt
[slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
`RulePackageReader` weist diese Wirkung ab. Der Vertragsaufbau bildet die bedingungslose Aktion
der Fixture als Regel ohne Lese- und Schreibzugriff ab. Er belegt die Projektion dieses leeren Eintrags.
Der Durchstich prüft die drei vom Leser angenommenen Wirkungen. Die Bindung des Ports trägt 304.
Der Schutz umfasst die isolierte Lesung nach A2, A3 und A5. Schreibende Operationen bleiben bei ihren Ports.

**Größe:** etwa sechs Kotlin-Dateien (Schätzung), sieben Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | aktive Pakete ohne Angabe; gewählter aktiver, früherer und nie aktivierter Stand | die Graphen, geordnet nach `packageId` und `ruleId`; nie aktivierter Stand `RULE_SNAPSHOT_UNAVAILABLE` | Unit, E2E | früherer Stand fehlt; nie aktivierter gilt |
| A2 | `rulePackageVersion` ohne `packageId`; unzulässige Kennung; ohne Mandanten; Kontext und Eingabe nennen verschiedene Mandanten, in beiden Richtungen und auch ohne `schema.read`; unbekannter und gesperrter Mandant | je `SCHEMA_VALIDATION_FAILED` für die ersten zwei, danach `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`, `TENANT_UNKNOWN`, `TENANT_SUSPENDED`; ohne Audit, und eine unzulässige Kennung steht in keinem Log; alle außer den letzten beiden vor jedem Datenzugriff, die letzten beiden lesen allein, was `SPEC-300` Nr. 3 d) nennt | Unit, E2E | Prüfung nach dem Laden; Mandant der Eingabe gilt |
| A3 | ohne `schema.read`; zugleich eine unbekannte Version | `ACCESS_DENIED`, auch für die unbekannte Version | Unit, E2E | Version vor Recht geprüft |
| A4 | zwei Pfade zum gleichen Attribut; Regel je Wirkung | beide Pfade getrennt; `writes` allein bei `SET_CALCULATED_ATTRIBUTE` | Unit, E2E | Pfade fallen zusammen; `writes` an `DECIDE` |
| A5 | zweiter Mandant mit gleichem `packageId` | allein der eigene Stand | E2E | Mandant fehlt in der Auswahl |
| A6 | Laden scheitert an der Integrität | `RULE_PACKAGE_INTEGRITY_FAILED` ohne Graph; genau ein `RULE_PACKAGE_CHANGE` mit `REJECTED`, `reasonCode`, `transition: LOADED`, Version und Prüfsumme, ohne Autor und Freigebende, Handelnder `{system, catalog}`, mit der Korrelation des Aufrufs | E2E | Audit fehlt oder rollt zurück |
| A7 | Aufruf mit Bestand | keine Lesung an Objekten; Objekte, Outbox und Aufträge gleich; kein Ausdruck, kein Wert | E2E | Objektspeicher wird gelesen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-456` Nr. 1: Sicherheitskontext, `tenantId` | A2 |
| Nr. 1: schreibt nichts; Audit allein beim gescheiterten Laden | A7; A6 |
| Nr. 1: `schemaVersion`; Existenzprüfung | Ausnahme: `DependencyRequest` hat weder Schemaversion noch Objekt |
| Nr. 7: `schema.read` | A3 |
| Nr. 7: ohne Paket, mit Paket, mit Version; nie aktiviert | A1 |
| Nr. 7: `rulePackageVersion` ohne `packageId` | A2 |
| Nr. 7: je Regel Attribut, Typ, Pfad; `writes`; Reihenfolge | A4; A1 |
| Nr. 7: ohne Werte und Ausdrücke; liest keine Objekte | A7 |
| Nr. 7: Fehler | A2, A3, A6; `NOT_INITIALIZED` am Port: Ausnahme, [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), L1; `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE`: A3 und A6 in Unit je mit dem gestellten Ausfall |
| `SPEC-041` i) am Weg `analyzeDependencies`; `SPEC-442` am lesenden Aufruf | A6 |
| `SPEC-042` h) | A2 |
| `REG-E2E-017`: ohne Paket, ein Paket, frühere, nie aktivierte Version | A1 |
| `REG-E2E-017`: Regel über einen Pfad und berechnende Regel | A4 |
| `REG-E2E-017`: ohne `schema.read`; zweiter Mandant; nichts geändert | A3; A5; A7 |
| `SEC-93`: `schema.read` | A3 |
| `E2E-020`: Kontext und Eingabe nennen verschiedene Mandanten | A2; übrige Aufrufe: Ausnahme, [slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) |
| DoD Abfrage / Schutz und Fehler / Nachweis | A1, A2, A4 / A3, A5 bis A7 / A1 bis A7 in E2E |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein fachlicher Vorgänger. Kein Zweig eines Slice in `in-progress/` ändert gegenüber
`main` `RuleChecker.kt`, `RuleStands.kt` oder `Basiskomposition.kt` (`git diff --name-only main...<zweig>`), und kein
Plan dort nennt sie in §3. Der Nutzer hat den Bau
nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Berührung:** [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
[slice-312](../done/slice-312-produktive-prozessausdruecke-anbinden.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md),
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
[slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) und
[slice-738](../done/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md)
ändern `RuleChecker.kt`;
keiner läuft
daneben. [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) ändert `RuleChecker.kt` und
`Basiskomposition.kt`, [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
`Basiskomposition.kt`; beide liegen beim Start auf `main`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Lesewege in `RuleChecker.kt` (A4) gehen als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Eine Startbedingung erweist sich als nicht erfüllt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bei einem mehrstufigen Pfad könnte die Projektion den Typ der Regel statt den Typ des Pfadziels nennen (A4) —
  **Ausgang:** entfallen. A4 prüft den Zieltyp je Leseweg.
- Ein beschädigter Stand könnte einen unvollständigen Graphen liefern (A6) —
  **Ausgang:** entfallen. A6 prüft die Integrität auch bei Cachetreffern.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**2026-12-28** · Modellverantwortliche können in der Basiskomposition die Abhängigkeiten je Paketstand ermitteln.
Der Graph trennt die Pfade von Entscheidung und Ablehnung. Nur berechnende Regeln nennen ein Schreibziel.
Die Abfrage verlangt `schema.read` und bleibt beim Mandanten der Anfrage. Ein beschädigter Stand führt zur
Ablehnung der gesamten Abfrage mit Auditbeleg.

Das [Review](../../../reviews/2026-12-28-slice-796.md) fand drei Lücken in den Tests.
Die [Nachschau](../../../reviews/2026-12-28-slice-796-nachschau.md) schließt F-1 bis F-3.
Die [Prüfung des Aufbaus](../../../reviews/2026-12-28-slice-796-nachschau-aufbau.md) bestätigt die getrennten Ziele
der PostgreSQL-Proben. Die [Verifikation](../../../reviews/2026-12-28-slice-796-verifikation.md)
belegt A1 bis A7 mit 27 Gegenproben im Unitlauf und 17 gegen PostgreSQL.
Die [Validierung](../../../reviews/2026-12-28-slice-796-validierung.md) bestätigt den Nutzen für die Modellpflege.
Die persönliche Abnahme steht aus.

**Grenze** · `BLR-SC-09` belegt für die bedingungslose Aktion der Fixture den leeren Eintrag.
[slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md)
öffnet den Paketleser für `REQUEST_ACTION`.
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
bindet die Abfrage an den öffentlichen Port.

**Läufe** · `make stempel-check` meldete auf `dae769deb` gültige Stempel für alle Integrations- und
Generatoreinheiten. `make gates` lief auf `main` grün.

| E2E-Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded` | `dae769deb` | 0 |
| `make keycloak-e2e-embedded` | `dae769deb` | 0 |

**Lerneintrag** · Für die Zuordnung von Lesewegen zu Regeln braucht jede Wirkung einen unterscheidbaren
Pfad. Gleiche Lesemengen lassen die Vertauschung von Entscheidung und Ablehnung durch. Bei einer Abweisung
prüft A2 die erlaubten SQL-Anweisungen je Aufruf und sucht den Marker auch in den Logs und Ausgabeströmen.
So fällt bereits eine zusätzliche Lesung vor der Mandantenprüfung auf.

**Register** · Der Eintrag zu F-1 bis F-3 ergänzt die vorhandene Klasse.
[Registerbeleg](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-796.md).
Die Wellen-Closure prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-rules`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, gegen das
[Register](../observations/README.md) auf `b0a2f04ea` geprüft: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`,
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
