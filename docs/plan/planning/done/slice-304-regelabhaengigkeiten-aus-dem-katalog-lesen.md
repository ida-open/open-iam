# Slice slice-304: Regelprüfung und Simulation an der Laufzeit anbinden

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
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4

**Berührte Spec-Stellen:** `SPEC-001` · `SPEC-025` · `SPEC-029` · `SPEC-033` · `SPEC-041` i) · `SPEC-042` h) ·
`SPEC-238` Nr. 1 b) und c), Nr. 3 e) · `SPEC-126` · `SPEC-428` Nr. 2 · `SPEC-440` Nr. 2 ·
`SPEC-456` Nr. 1 bis Nr. 7 · `SPEC-460` · `SPEC-461` Nr. 3 bis Nr. 5 · `SPEC-466` (`REG-E2E-012`) · `SPEC-085`
(`E2E-019`, `E2E-039`) · `SPEC-057` (`SEC-79`) · `SPEC-542` Anm. 10 Nr. 6 und 7 — gelesen, nicht geändert.
Träger der Lastenheft-Positionen in §2 nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md), von
`SPEC-025`, `SPEC-029` und `SPEC-033` nach
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
und von `SPEC-456` nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md).

**Verantwortlich:** Codex (slice-304)

**Autor:** Codex (Planner). **Datum:** 2026-12-09; neu geschnitten am 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `validate` und `evaluate` samt Simulation antworten in der Basiskomposition über `BusinessLogicRuntime`. Der
Port ist damit mit allen vier Operationen gebunden; `analyzeDependencies` und `findByAttribute` liegen als Komponenten
vor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht `analyzeDependencies` — [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md)
  baut die Komponente; hier wird
  sie gebunden.
- Nicht `findByAttribute` und nicht der Gegenstand von
  [slice-305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md) —
  [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md); hier wird die Komponente gebunden.
- Nicht `E2E-020` und nicht `E2E-010` —
  [slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md)
  und, für die Gleichheitsauswahl, [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md).
- Nicht die Einstellung der Grenzen einer Auswertung —
  [slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).
- Nicht `processBasis` und nicht die gespeicherte Entscheidung (`SPEC-456` Nr. 5 a)): Sie entstehen im Prozess,
  [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Nicht die weitere Komposition —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Prüfung:** `validate` liefert Schema- und Regelbefunde nach `SPEC-456` Nr. 2, ohne zu schreiben (E1 bis E4, E9,
      E11, V1, V4).
- [x] **Auswertung und Simulation:** `evaluate` liefert Trace, Wirkungen und betroffene Objekte, ohne zu schreiben und
      ohne Aussage über nicht lesbare Werte (E5 bis E10, E12, V2 bis V6, P1 bis P4).
- [x] **Bindung:** `BusinessLogicRuntime` antwortet in der Basiskomposition mit allen vier Operationen, und
      `RuntimeScenarios.run` besteht ganz gegen sie mit PostgreSQL (L1, N1, B1).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Wegen der Portbindung in `referenzanwendung/` fährt der Implementer vor dem Review zusätzlich
      `make e2e-embedded`. Die Closure fährt alle bestehenden E2E-Targets nacheinander auf dem Stand für `main`
      (`SPEC-542` Anm. 10 Nr. 6 b) und 7). §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig
      laufende Targets, Wartezeit und Laufzeit.
- [x] Die Positionen
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
      Happy,
  [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
      Happy, [LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) sowie die Stellen
      `SPEC-025`, `SPEC-029`, `SPEC-033` und `SPEC-456` tragen je mindestens
      einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren Wortlaut prüft; die
      mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht
      mehr unter „Ohne Nachweis“.
- [x] `REG-E2E-012`, `E2E-019` und `SEC-79` laufen vollständig in `make e2e-embedded`; dazu `E2E-039` an `validate` und
      `evaluate`.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` mit `RuleRuntime.kt`, `RuntimeAccess.kt`, `RuntimeImage.kt` und `RuntimeChange.kt` | neu | vier Operationen; `validate`, `evaluate` und Simulation |
| ebenda, `ObjectValidations.kt`, `ValidationRules.kt`, `RuleGraphCalculationPreview.kt`, `Evaluator.kt`, `ProtectedEquality.kt`, `AttributeSelection.kt`, `PreviewTargets.kt`, `RelationExpressionReads.kt`, `CalculatedChange.kt`, `ObjectSnapshotValidation.kt` | update | gemeinsamer Kern für Port und Objektbefehl; Wirkungen; betroffene Objekte |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: `BlfModelComposition.kt`, `Basiskomposition.kt`, `RuntimeBinding.kt` | update, neu | Port gebunden, auch vor der Freigabe aufrufbar |
| `blf-engine`, `src/test/` mit `ObjectValidationFixture.kt`, `RuleRuntimeFixture.kt`, `RuleRuntimeTest.kt`, `RuntimeSimulationTest.kt` und `blf-testing`, `LocalRuntimeTest.kt`, `RuntimeBoundaryTest.kt` sowie Umzug laut Tabelle | neu, update | Zellen der Stufe Unit |
| `blf/testing/blf-testing`: `MemoryRuntime.kt`, `RuntimeScenarios.kt`, `RuntimeSupport.kt`, `RuntimeReadScenarios.kt`, `RuntimeFixture.kt`, Verbraucher `BeispielLaufzeit.kt` | update | unbekannte `ruleId` (E6) in Double und Vertragsfall, zulässige Paket- und Korrelationsdaten |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (`RuntimePostgresTest.kt`, `RuntimeDatabase.kt`, `RuntimeContractPostgresTest.kt`, `ProtectedValuesFixture.kt`) | neu, update | Zellen der Stufe E2E; `RuntimeScenarios.run` ganz |
| `docs/user/regelpakete.md`, `tools/repo/process-proof/soll.tsv`, `harness/sensors/process-proof-check.md` | update | Anleitung zur Prüfung und Simulation, Sollform der beiden Konstruktoren |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `harness/sensors/contract-test.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** Engine, Testkit und Referenzanwendung. Die Zellen folgen unten.
**Abgleich vor Code auf `56f985663`.** §4 erneut geprüft. Die drei gemeinsamen Engine-Dateien fehlen in beiden
Diffs und §3 der laufenden Geschwister. Prüfung, Auswertung und Bindung nutzen die drei Komponenten aus §1.
Die Übernahme nach §4 ist gegen beide Git-Blobs geprüft. Der Sollwert für `OriginalStateRecording.inputs`
aus 648 bleibt erhalten. Der Auswerter führt `invalid` neben `rule` und `open`.
In der Basiskomposition ist der Konstruktor selbst der Start.
Eine vom Aufrufer vorab erzeugbare Bindung antwortet vor dem Start mit `NOT_INITIALIZED` und übernimmt
beim Start einmalig den Port der Instanz. Im anderen Einstieg hat der Aufrufer den Port vor `initialize`.
Die gemeinsame E2E-Fixture ergänzt optionale Eigenschaften für die Datentypen von E5 und die Bindung der
Prozessausführung zur Beobachtung von Folgeaktionen (V5).
In den Vorgängern bleibt keine offene Lieferzusage dieser drei Punkte.
`RuntimeSupport` erhält eine UUID als Korrelation, zulässige REJECT-Codes und die Typkennung `contract_type`.
BLR-SC-03 verlangt die Abweisung der unbekannten Regelkennung auf beiden JDKs auch im Beispieladapter.
Die Berechnung schreibt NOTE. Der Schreibtest setzt und entfernt REF.
Die Bedingung FLAG_SET hat für ein fehlendes Flag den Wert falsch. Der PostgreSQL-Aufbau setzt die Regeln so um.

**Gelesen wurden** dazu `SPEC-126`, `SPEC-440`, `SPEC-441`, `SPEC-442` und `SPEC-463`.
Die Prüfung und die Simulation teilen das Bild der geplanten Relation und die Auswertung der Validierungen mit dem
Objektbefehl. Die Leserechte folgen den aufgelösten Pfaden vor der Auswertung. Bei einem Typbefund markiert der
Auswerter den betroffenen Teilbaum und prüft unabhängige Argumente weiter. Die Simulation bestimmt betroffene
Berechnungen über `PreviewTargets`. Ein Prüfaufbau in der Engine registriert einen eigenen Typ und wertet sein
veröffentlichtes Paket lokal zweimal aus (L1 zusätzlich Unit, Mutation: wechselnde Wirkung).

**Benannt statt gebaut.** Zu den Boundary- und Negative-Kriterien aus dem Bezug gelten die Grenzen von §1.
Bei FA-09 hält L1 den Aufruf vor Initialisierung. API-Wechsel, verbotene Abhängigkeiten, fehlende Ports und
Restore bleiben außerhalb. Bei FA-12 halten E6 und V3 die Standwahl. Gleichzeitige Veröffentlichung, Entzug,
Zurückschreiben und Abweisung verbotener Pakete und Adapter liegen außerhalb. Bei FA-21 hält E6 die Fehlersemantik
der Regelwahl, außerhalb bleiben Release, ABI und fremde Adapter. Bei FA-33 halten E9, E12 und P3/P4 Vergleich und
Abweisung ohne Abfragerecht. Klartextgrenzen beim Anlegen, Paketannahme, Abfragearten und Adresse, Umstellung,
Schlüsselwechsel, -verlust und -vernichtung, konkurrierende Anlage, Policy bei Anlage, Abbildung, Rückführung
und Löschen liegen außerhalb. QA-07 und QA-11 gelten hier für den lokalen Laufzeitaufruf (E4, P1 bis P4, E7, V5).


**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | Port vor READY, danach alle vier Operationen | `NOT_INITIALIZED` je Operation; danach Antwort je Operation | E2E | Port vor READY benutzbar |
| E1 | je Schritt der Vorbedingungen zwei Fehler zugleich; unbekannter und gesperrter Mandant, je `validate` und `evaluate` | Rechte vor Version vor Existenz; `TENANT_UNKNOWN` und `TENANT_SUSPENDED` vor den Rechten | Unit | Existenz vor Recht |
| E2 | `validate` mit Typfehler, fehlender Pflichtangabe, Kardinalität, falschem Relationsziel und zwei Regeln `REJECT` | alle Befunde zugleich in der Ordnung nach `SPEC-456` Nr. 2 | Unit, E2E | Abbruch beim ersten Befund |
| E3 | eine Validierung scheitert in der Auswertung, eine zweite trifft zu | Fehler der Auswertung für den ganzen Aufruf, ohne `ValidationResult` (`SPEC-456` Nr. 2 b)) | Unit | die Abweisung der zweiten wird geliefert |
| E3a | `TYPE_MISMATCH` an einem Attribut, das eine Validierung liest; eine zweite Validierung weist ab; eigener Lauf: ein davon unabhängiger Teilausdruck der ersten scheitert | Typbefund und allein die Abweisung der zweiten; eigener Lauf: Fehler ohne `ValidationResult` | Unit | der gespeicherte Wert ersetzt den falschen; die betroffene Regel weist ab |
| E4 | Regel liest ein Attribut ohne Leserecht, am Objekt und über einen Pfad; mit `simulate` ein neu berechnetes Attribut mit einer nicht lesbaren Eingabe; Policy nicht auswertbar und über ihrer Grenze; Ausfall der Datenhaltung | `ACCESS_DENIED` ohne Auswertung und ohne Namen des Werts; `ACCESS_DENIED`; `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED`; `PERSISTENCE_UNAVAILABLE`, je ohne Teilergebnis | Unit; die ersten beiden auch E2E | Pfad nicht geprüft; allein das berechnete Attribut wird geprüft |
| E5 | Simulation mit `change` je Datentyp, auch Liste und `null`, mit Relation; ohne `change`; je eigener Lauf mit unbekanntem Attribut, berechnetem Attribut, falschem Typ, `PseudonymizedValue` und `UndeterminedValue` | Ergebnis am gedachten Stand, `null` entfernt den Wert, `persisted = false`; die letzten fünf `SCHEMA_VALIDATION_FAILED` ohne Auswertung; Bestand, Version, Outbox und Aufträge gleich | Unit, E2E | Auswertung am gespeicherten Stand; Schreiben; falscher Typ wird ausgewertet; `null` lässt den Wert stehen; berechnetes Attribut wird überschrieben; die gespeicherte Form gilt als Klartext |
| E6 | ohne `ruleId`, mit `ruleId`; mit einer `ruleId`, die der Stand nicht als Regel `DECIDE` oder `REQUEST_ACTION` zum Typ führt, mit und ohne Leserecht, dazu mit einem pseudonymisierten Wert in `change`; aktiver und früherer Stand | nach `SPEC-456` Nr. 3; `SCHEMA_VALIDATION_FAILED` ohne Auswertung, ohne Leserecht `ACCESS_DENIED`; mit pseudonymisiertem Wert kein `PSEUDONYM_QUERY` | Unit | `ruleId` ohne Wirkung; unbekannte `ruleId` ergibt leere Listen; `ruleId` vor dem Recht geprüft; Ereignis entsteht |
| E7 | je Wirkung eine zutreffende und eine nicht zutreffende Regel, Regelkennungen nicht in Paketreihenfolge; ein zweites Paket mit zutreffender Regel | `matchedRuleIds` und `effects` in der Reihenfolge des Arrays `rules`, allein aus dem gewählten Paket, eigene `decisionId`, kein Wert | Unit, E2E | Wirkung einer nicht zutreffenden Regel; Ordnung nach Regelkennung; Regel des zweiten Pakets erscheint |
| E8 | Simulation mit abhängigen Berechnungen an lesbaren und nicht lesbaren Objekten | `affectedObjects` allein die lesbaren, `restrictedToReadable` wahr | E2E | nicht lesbares Objekt genannt |
| E9 | pseudonymisierter Wert in `change` bzw. `validate`: gleich einem gespeicherten; `TOKENIZED` ohne Eintrag; ohne `pseudonym.query` | Vergleich über die Formen des vorgegebenen Werts, kein Tresoreintrag; sich selbst gleich; `ACCESS_DENIED` | Unit, E2E | Formen des gespeicherten Werts; `EVALUATION_ERROR`; Recht nicht geprüft |
| E10 | Laden scheitert an der Integrität, je `validate` und `evaluate` | Fehler und genau ein `RULE_PACKAGE_CHANGE` mit `REJECTED` und `transition: LOADED`, ohne Autor und Freigebende, mit der Korrelation des Aufrufs | E2E | Audit fehlt bei einer Operation |
| E11 | Validierung über den Port und derselbe Befehl am Objektport | gleiche Regeln, gleicher Code | E2E | eigener Kern im Port |
| E12 | Simulation, fehlendes Recht und unpassender Wert zugleich: ohne Leserecht an einem gelesenen Attribut; ohne `pseudonym.query` am pseudonymisierten Attribut; Gegenprobe mit allen Rechten am pseudonymisierten Attribut | `ACCESS_DENIED`; `ACCESS_DENIED`; Gegenprobe `SCHEMA_VALIDATION_FAILED` und ein `PSEUDONYM_QUERY` `REJECTED` mit diesem Code | Unit | Typprüfung vor den Rechten; Audit der Gegenprobe fehlt |
| V1 | `REG-E2E-012`, `validate`: neues und vorhandenes Objekt, je verletzend und gültig | `rejections` bzw. `valid`; Objekte, Versionen, Outbox und Aufträge gleich | E2E | vorhandenes Objekt wird als neues geprüft |
| V2 | `REG-E2E-012`, `evaluate` mit Änderung: ohne und mit `simulate` | `SCHEMA_VALIDATION_FAILED`; Trace, `affectedObjects`, `persisted = false` | E2E | Änderung ohne `simulate` wird übergangen |
| V3 | `REG-E2E-012`: frühere und nie aktivierte `rulePackageVersion`; dazu eine Kennung in unzulässiger Form und eine `ruleId`, die der Stand nicht führt | gelingt am früheren Stand; `RULE_SNAPSHOT_UNAVAILABLE`; `SCHEMA_VALIDATION_FAILED`; ebenso, ohne Ergebnis | E2E | aktiver Stand statt des genannten; nicht geführte `ruleId` ergibt leere Listen |
| V4 | `REG-E2E-012`: abweichende `schemaVersion`, je an `validate` und an `evaluate` | je `UNSUPPORTED_CONTRACT_VERSION` ohne Ergebnis | E2E | allein eine Operation prüft |
| V5 | `E2E-019`: Paket mit Abhängigkeiten, berechtigter Principal simuliert | betroffene Objekte, `rulePackageVersion`, Trace mit `persisted = false`, Folgeaktionen in `effects`; Objekte, Versionen, Outbox, Aufträge gleich, Effektjournal leer | E2E | Folgeaktion wird ausgelöst; abhängiges Objekt fehlt |
| V6 | `E2E-019`: dieselbe Simulation ohne Leseberechtigung | `ACCESS_DENIED` ohne Ergebnis | E2E | Recht allein ohne `simulate` geprüft |
| P1 | `SEC-79`: ohne `attribute.read` am geschützten Attribut G. Eine Regel vergleicht G mit einem anderen, vom Aufruf vorgebbaren Attribut K. `validate` und `evaluate` mit `simulate`: je zwei Werte für K, einer gleich G; `evaluate` ohne `simulate`: zwei Objekte, eines mit K gleich G | je `ACCESS_DENIED`, für beide Fälle gleich, ohne Regelkennung, Abweisung und Trace | E2E | Prüfung allein bei erreichtem Zweig; Antwort nennt die Regel |
| P2 | `SEC-79`: ohne `object.read` am verbundenen Objekt; dazu eine umgehängte Relation auf ein nicht lesbares Objekt; `validate` und `evaluate` mit `simulate` | wie P1 | E2E | allein die gespeicherte Relation wird geprüft |
| P3 | `SEC-79`: Leserechte ohne `pseudonym.query`, Kandidat gleich und ungleich dem gespeicherten Wert, je `validate` und `evaluate` mit `simulate`; ohne `simulate` gibt der Aufruf keinen Wert vor | je `ACCESS_DENIED`, gleich für beide; je Aufruf ein `PSEUDONYM_QUERY` `REJECTED` | E2E | Recht nicht geprüft; Audit fehlt |
| P4 | `SEC-79`: P1 bis P3 mit den Rechten; dazu Ausfall des Audits bei P3 | gelingt, bei P3 ein `PSEUDONYM_QUERY` `EXECUTED` vor der Antwort; beim Ausfall kein Ergebnis | E2E | Antwort vor dem Audit |
| N1 | `E2E-039` an `validate` und `evaluate`: Kennungen wie in Q12 von [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), je im Kontext und in der Eingabe | `SCHEMA_VALIDATION_FAILED` ohne Audit, der Wert steht in keinem Log | E2E | Kennung allein im Kontext geprüft |
| B1 | eingestellte, kleinere Grenze, je `validate` und `evaluate` | der Port wertet mit den eingestellten Grenzen aus | Unit | Vorgabe |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-456` Nr. 1: Kontext, `tenantId`; schreibt nichts | E1, N1, `BLR-SC-02`; E5, V1, V5 |
| Nr. 1: `schemaVersion`; Recht vor Version vor Existenz | V4; E1 |
| Nr. 2: neues und vorhandenes Objekt; geprüft werden Schema, Kardinalität, Ziele, Validierungen | V1; E2 |
| Nr. 2: nicht die Eindeutigkeit; `decisions` leer | E2, je als eigene Zusicherung |
| Nr. 2: Gleichheitsformen ohne Tresoreintrag | E9 |
| Nr. 2: Berechtigung | E1 |
| Nr. 2 a) | E2 |
| Nr. 2 b) | E3, E3a |
| Nr. 3: Stand, Versionskennung | E6, V3 |
| Nr. 3: Regeln ohne `ruleId`; Reihenfolge; `effects` | E6; E7 |
| Nr. 3 a), b); b) auch Wertform, `null`, unbekanntes Attribut und falscher Typ | V2; E5, E8, E12, V5 |
| Nr. 4: Fehler | E1, E3, E4, E10, E12, L1, V2 bis V4, P1 bis P4 |
| Nr. 5: `persisted` falsch, kein eigener Datensatz, kein `processBasis` | E5, V2 |
| Nr. 5: festgehaltene Entscheidung; a) | Ausnahme: [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| Nr. 6 a), b): Leserechte, auch über Pfade, nicht erreichte Zweige und Eingaben neu berechneter Attribute; Ausfall der Policy | E4, E12, P1, P2; E4 |
| Nr. 6 c) | E9, E12, P3, P4 |
| Nr. 6 d) | Ausnahme: nennt, was nicht verborgen bleibt |
| `SPEC-238` Nr. 1 b) / c) | E4, P3 / E9 |
| `SPEC-461` Nr. 5 | E7 |
| `SPEC-041` i) | E10 |
| `SPEC-025`: Simulation; Wertform von `change` / `SPEC-029` / `SPEC-033` | V5; E5 / E7, V5 / L1 |
| Grenzen der Auswertung | B1; Ausnahme: [slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) |
| `REG-E2E-012` / `E2E-019` / `SEC-79` | V1 bis V4 / V5, V6 / P1 bis P4 |
| `E2E-039` | N1; Gleichheitsauswahl: [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q12 |
| DoD Prüfung / Auswertung und Simulation / Bindung | E1 bis E4, E9, E11, V1, V4 / E5 bis E10, E12, V2 bis V6, P1 bis P4 / L1, N1, B1 |

**Fitness Functions der Entscheidungen im Bezug.** Die Zeilen nennen die Stufe und den Bezug zur Portbindung.
Die Prüfungen der übrigen Komponenten bleiben bei ihren Trägern.

| Entscheidung | Prüfung und Stufe | Bezug |
|---|---|---|
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) | Regel-E2E 003 bis 007 und 014 in beiden Kompositionen | Bestehende Regelwege. Der neue Weg ist 012 (V1 bis V4). |
| ebenda | Paketprüfung vor Veröffentlichung und Sicherheitsnegativtest zu ungültigen Paketen und Ressourcen | Außerhalb der Portbindung. B1 prüft die Grenze am Aufruf. |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) | Persistenz-Vertragsfälle und Vertragsfälle der Driving Ports der IAM-Module | Keine neue Umsetzung dieser Ports. Der Laufzeitvertrag läuft mit dem Double und in L1 mit PostgreSQL. |
| ebenda | E2E 031 bis 034 in beiden Kompositionen | Bestehende Wege, kein Ersatz für V1 bis V6. |
| ebenda | Architekturprüfung der Importe von Driving Adaptern, Persistenzadaptern, Kern und IAM-Modulen | `make architecture-check` prüft auch den Kern der Laufzeit. |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) | Architekturprüfung und Beispiele für `keys` | `make architecture-check`, `make architecture-fixtures` |
| ebenda | Unit an Komposition und Start mit vernichtetem Schlüssel bzw. fehlender Quelle | Bestehende Startfälle bei der Bindung erhalten. |
| ebenda | Unit der Engine zu Werten, Sicht, früherer Version und Ausfall | E9 ergänzt den vorgegebenen Wert am Port. Frühere Objektversionen gehören zum Prozess. |
| ebenda | Unit des Prozesskerns zu Wiederholung und Frist | Kein Prozessschritt im Aufruf. |
| ebenda | Vertragsfall `PDS-CT-07` und Integration mit PostgreSQL | Keine Änderung der Persistenz. |
| ebenda | E2E der Pseudonymisierung 011, 014 und 023 | P1 bis P4 ergänzen die Leserechte am Port. |
| [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) | Selbsttest mit gestellten Bäumen und Mutationen, Erzeuger über dem Bestand und Prüfmodus | `make spec-abdeckung` schreibt die Matrix. `make gates` prüft Form, Aktualität und Selbsttests. |
| ebenda | Review der Tags und der Zuordnung fehlender Nachweise | Jede Position aus §2 gegen den Fall lesen. |

### Korrekturen aus dem Review

Der Abgleich des gemeinsamen Stands zeigt im Testaufbau von `RuleRuntimeFixture` Doubles ohne Vertragslauf.
Die Unit-Fälle liegen deshalb bei `EngineWorld` in `blf-testing` und nutzen die in `MemoryContracts` geprüften
Speicherports nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
und [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).
Die Getter in `ObjectValidationFixture` entfallen.
Die Laufzeit dokumentiert die gemeinsame Transaktion. Die E2E-Fälle tragen die Zuordnung zum Kriterium
nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
Die Zeilen in `AttributeSelection`, `RuntimeReadScenarios` und `RuntimeSupport` halten die Quellform.

| Zelle | Ergänzung | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| E8 | gleiche und ungleiche Vorgabe ohne Recht am Altwert, mit und ohne Sicht auf das abhängige Objekt | immer `ACCESS_DENIED`, mit Recht nur tatsächliche Änderungen | E2E | Vergleich ohne Leserecht |
| E4 | fehlender Altwert, Entfernen, reine Vorgabe ohne Altwertvergleich | Recht vor der Auswahl weiterer Eingaben, reine Vorgabe frei | Unit | Recht erst bei Änderung oder auch für reine Vorgabe |
| E4, E9 | verweigertes Ziel unter und über dem Eingabebudget, auch mit Gleichheitsabfrage | gleicher Fehler und gleiches Ablehnungsaudit, mit Recht Budgetfehler | Unit | Budget vor Rechten |
| E5 | berechneter Dezimalwert innerhalb und außerhalb der Stellenzahl | Wirkung bzw. `EVALUATION_ERROR` | Unit | berechneter Wert ungeprüft |
| E5 | abweichende Zwischenergebnisse wegen einer ruhenden Kante | `EVALUATION_BASIS_DORMANT` trotz gleicher Bedingung für Entscheidung und Folgeaktion | Unit | nur Endergebnis verglichen |
| N1, P2 | Zustandsbild bei ungültiger Korrelation und gesperrtes Pfadziel auch ohne Simulation | keine Änderung, `ACCESS_DENIED` bei gesperrtem Ziel | E2E | Schreibwirkung oder Recht nur in Simulation |
| E2 | fehlendes und mit `DENY` verweigertes Relationsziel | gleicher Befund | Unit | Kardinalität zählt gesperrtes Ziel |

### Korrekturen aus der Nachschau

Der Abgleich von `RelationExpressionReads` mit der Rechteprüfung zeigt, dass die Schritt- und Tiefengrenze
beim Vorablesen vor den erreichten Attributen liegen. Für die Laufzeit wird die betroffene Grenze am Pfad
vermerkt. Die Rechteprüfung behält die Identitäten und verfolgt die verbleibenden Relationsschritte bis zum Ziel.
Die Rechnung selbst bleibt begrenzt. `RuntimeBoundaryTest` und `RuleRuntimeFixture` stellen im Testkit
die mehrfach erreichbaren Ziele bereit. Die Zeile zu `make test` und die Sensorbeschreibung folgen den Fällen.

| Zelle | Ergänzung | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| E4, E9 | gesperrtes Attribut am ersten oder zweiten Pfadziel, Überschreiten von `maxSteps` | `ACCESS_DENIED` auch mit weiterem Ziel, mit Recht Budgetfehler, je korrektes Audit beim Vergleich | Unit | Pfadziele beim zweiten Ziel verwerfen |
| E4, E9 | gesperrtes Pfadziel nach Senken von `maxDepth` | `ACCESS_DENIED`, mit Recht Budgetfehler, je korrektes Audit beim Vergleich | Unit | Auflösen vor dem ersten Ziel abbrechen |

### Eingabegröße am Laufzeitport

Aus `SPEC-043` a) bis c), `SPEC-186` Nr. 3 und `SPEC-456` Nr. 6 folgt für die Umsetzung am Laufzeitport
die folgende Zählweise. Je Regelauswertung und Durchlauf zählen am Ausgangsobjekt die direkt gelesenen Namen
einmal. Für jeden Pfad zählt an jedem erreichten Ziel die Menge der dort gelesenen Namen einmal je Weg.
Unterschiedliche Wege zu demselben Objekt zählen getrennt. Reine Zwischenstationen tragen bei der Größe
null Byte bei. Schritte und Tiefe zählen weiterhin. Jede neu berechnete Regel hat ihr eigenes Budget.
Die Folgeregel zählt den gelesenen berechneten Wert als Eingabe. Ein Feld, das diese Regel nicht liest,
entscheidet selbst an der Grenze weder über die Wirkung noch über eine Abweisung oder das Audit.

Die Engine ergänzt `RuntimeInputs.kt` und passt `RuntimeImage.kt`, `RelationExpressionReads.kt`,
`ValidationRules.kt` und `Evaluator.kt` an. Das Testkit ergänzt `RuntimeInputSizeTest.kt` am Aufbau von
`RuleRuntimeFixture`. Zeile und Sensor zu `make test` nennen die Eingabegrenze.

| Zelle | Ergänzung | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| B1, E4 | 128 und 129 Byte direkt und am Ziel, verborgenes Nebenfeld fehlt, ist wahr oder falsch | bis zur Grenze Erfolg, darüber Budgetfehler. Beim Lesen des gesperrten Nebenfelds stets `ACCESS_DENIED` | Unit | gesamtes Objekt oder kein Ziel zählt |
| B1, E9 | Gleichheitsvergleich mit Vorgabe und verborgenem Nebenfeld | Audit allein abhängig von gelesenen Eingaben und Rechten | Unit | gesamtes Ziel zählt |
| B1, E5 | Wiederholung, getrennte Wege und neu berechneter Wert | je Weg und Regel nur gelesene Namen zählen | Unit | Pfad doppelt oder Ergebnis ungeprüft |

### Fall → Ziel

Die Fälle wechseln aus `blf-engine` nach `blf-testing`, jeweils im Quellsatz `test`.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `RuleRuntimeTest` „die erste verletzte Vorbedingung entscheidet an beiden Operationen“ | `RuleRuntimeTest` „die erste verletzte Vorbedingung entscheidet an beiden Operationen“ | Ziel hält alles |
| `RuleRuntimeTest` „Schema und alle Regeln melden ihre Befunde nebeneinander“ | `RuleRuntimeTest` „Schema und alle Regeln melden ihre Befunde nebeneinander“ | Ziel hält alles |
| `RuleRuntimeTest` „ein fehlendes und ein verborgenes neues Ziel ergeben denselben Befund“ | `RuleRuntimeTest` „ein fehlendes und ein verborgenes neues Ziel ergeben denselben Befund“ | Ziel hält alles |
| `RuleRuntimeTest` „falscher Typ ersetzt weder einen Wert noch den Fehler eines anderen Arguments“ | `RuleRuntimeTest` „falscher Typ ersetzt weder einen Wert noch den Fehler eines anderen Arguments“ | Ziel hält alles |
| `RuleRuntimeTest` „auch ein entfernter gesperrter Wert geht dem Fehler des ersten Ausdrucks vor“ | `RuleRuntimeTest` „auch ein entfernter gesperrter Wert geht dem Fehler des ersten Ausdrucks vor“ | Ziel hält alles |
| `RuleRuntimeTest` „die Leseberechtigung des Ergebnisses genügt nicht für die Eingabe“ | `RuleRuntimeTest` „die Leseberechtigung des Ergebnisses genügt nicht für die Eingabe“ | Ziel hält alles |
| `RuleRuntimeTest` „beide Operationen nutzen das vorgegebene Schrittbudget“ | `RuleRuntimeTest` „beide Operationen nutzen das vorgegebene Schrittbudget“ | Ziel hält alles |
| `RuleRuntimeTest` „Paket und Regel wählen die zutreffenden Wirkungen in Paketfolge“ | `RuleRuntimeTest` „Paket und Regel wählen die zutreffenden Wirkungen in Paketfolge“ | Ziel hält alles |
| `RuntimeSimulationTest` „alle Wertformen und die Relation gelten allein für die Simulation“ | `RuntimeSimulationTest` „alle Wertformen und die Relation gelten allein für die Simulation“ | Ziel hält alles |
| `RuntimeSimulationTest` „ungültige Änderung erreicht den Ausdruck nicht“ | `RuntimeSimulationTest` „ungültige Änderung erreicht den Ausdruck nicht“ | Ziel hält alles |
| `RuntimeSimulationTest` „der Vergleich liest die Formen des Vorschlags und des Gegenübers“ | `RuntimeSimulationTest` „der Vergleich liest die Formen des Vorschlags und des Gegenübers“ | Ziel hält alles |
| `RuntimeSimulationTest` „der unabhängige Vergleich neben dem Typbefund verlangt das Recht und liest die Formen“ | `RuntimeSimulationTest` „der unabhängige Vergleich neben dem Typbefund verlangt das Recht und liest die Formen“ | Ziel hält alles |
| `RuntimeSimulationTest` „eine unzulässige Vorgabe verlangt das Abfragerecht vor der Typprüfung“ | `RuntimeSimulationTest` „eine unzulässige Vorgabe verlangt das Abfragerecht vor der Typprüfung“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle:

1. [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
   [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
   [slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
   [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md) und
   [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) liegen in `done/`.
2. Der Text zu `SPEC-025` und `SPEC-456` Nr. 3, nach dem `ProposedChange` dieselbe Wertform trägt wie das Objekt
   (`ObjectValue`), liegt auf `main`; der Nutzer hat ihn am 2026-12-25 angenommen.
3. Der Satz zur nicht geführten `ruleId` in `SPEC-456` Nr. 3 und `REG-E2E-012` liegt auf `main`; der Nutzer
   hat ihn am 2026-12-25 angenommen.
4. Kein Zweig eines Slice in `in-progress/` ändert gegenüber `main` `ObjectValidations.kt`, `ValidationRules.kt` oder
   `RuleGraphCalculationPreview.kt` (`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3.

Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Startabgleich am 2026-12-30 auf `main` (`7075c365e`).** Alle fünf Vorgänger liegen in `done/`.
`SPEC-025` verweist für die Eingaben auf `SPEC-456`. Dort trägt `ProposedChange` je Attribut `ObjectValue?`.
Nr. 3 und `REG-E2E-012` verlangen für die nicht geführte `ruleId` den Fehler `SCHEMA_VALIDATION_FAILED`.
Die Diffs `git diff --name-only main...slice-316` und `git diff --name-only main...slice-648` und jeweils §3
der beiden laufenden Pläne enthalten keine der drei Dateien aus Nr. 4.

**Reihenfolge der Bindung.** Zuerst entstehen die Laufzeit im Kern, das Double und die Vertragsfälle.
§4 von [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md) schließt gleichzeitige
Änderungen an `Basiskomposition.kt` aus. Das gilt auch für beide Konstruktoren in `tools/repo/process-proof/soll.tsv`.
316 hat beide Stellen ausdrücklich und exklusiv an 304 übergeben. Eine weitere Änderung durch 316 setzt die
ausdrückliche Rückgabe durch 304 voraus. Bis zur erneuten Übergabe ruht dann die Arbeit von 304 an diesen Stellen.

Vor der ersten Änderung übernimmt 304 den übergebenen Zweigstand von 316 mit den Änderungen von 648 in seinen Zweig.
Ausgehend von `main` bei `fd878a861` sind die beiden Dateien im übergebenen Stand an ihren Git-Blobs erkennbar.
304 prüft beide vor der Bindung. Bei Abweichung bleibt die Bindung bis zur Klärung gesperrt.

| Datei | Git-Blob |
|---|---|
| `Basiskomposition.kt` | `a6ad35df1c3466a3f4f638998fdd9648e5bae81b` |
| `tools/repo/process-proof/soll.tsv` | `796d07f65848b918202f25ea2679ffbc159c1ab0` |

Die Integration auf `main` folgt 648 → 316 → 304 → 562. Nach der Integration von 316 übernimmt 304 den
Hauptzweig, gleicht die übergebenen Stellen samt eigener Bindung ab und prüft den gemeinsamen Stand erneut mit
`make gates`. Der zusätzliche Lauf vor dem Review und alle E2E-Läufe an der Closure nach §2 bleiben Pflicht.

**Berührung:** [slice-312](../done/slice-312-produktive-prozessausdruecke-anbinden.md) und
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)
ändern gemeinsame Dateien und laufen
nicht daneben; sie sind keine Vorgänger.
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)
liegt in `done/`. B1 prüft seine Grenzen an beiden neuen Wegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `validate` mit `SEC-79` und `E2E-019` geht als eigener Slice voraus.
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

- Die Simulation könnte ein Objekt nennen, das der Aufrufer nicht lesen darf (E8).
  **Ausgang:** entfallen. E8 prüft die Liste und `restrictedToReadable` getrennt. Auch mit gesetztem Hinweis
  fällt die zusätzliche Kennung des verborgenen Ziels in der Gegenprobe auf.
- Eine Wirkung im Ergebnis könnte neben der Antwort eine Fachwirkung auslösen (V5).
  **Ausgang:** entfallen. V5 und E5 vergleichen Effektjournal und Tabellen. Ein geweckter Prozess und eine
  Änderung am Objekt färben die Fälle rot. Das vorgeschriebene Abfrageaudit bleibt erhalten.
- Port und Objektbefehl könnten verschieden prüfen (E11).
  **Ausgang:** entfallen. E11 vergleicht die Abweisungen der gemeinsamen Validierungen. Die Gegenprobe
  verliert eine der beiden Abweisungen beim Befehl. Eindeutigkeit prüft erst der Schreibbefehl.

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** Die Basiskomposition bindet alle vier Operationen von `BusinessLogicRuntime`.
`validate` meldet Schema- und Regelbefunde. `evaluate` erklärt die Entscheidung und nennt in der Simulation
die Wirkungen und die lesbaren betroffenen Objekte. [Anleitung](../../../user/regelpakete.md) und
[Übergabe](../../../reviews/2026-12-30-slice-304-uebergabe.md) beschreiben den Zugriff und die Prüfungen.

**Was funktioniert hat.** `RuntimeScenarios.run` bestand vollständig mit PostgreSQL. Die zehn Fälle von
`RuntimePostgresTest` und der Vertragslauf belegen mit der Gleichheitsauswahl aus slice-797
`REG-E2E-012`, `E2E-019`, `SEC-79` und den Anteil von `E2E-039` an beiden Operationen. Die
[Verifikation](../../../reviews/2026-12-30-slice-304-verifikation.md) bestätigt alle drei Lieferpunkte.
Die [ergänzenden Gegenproben](../../../reviews/2026-12-30-slice-304-gegenproben.md) erreichen auch
die Prüfung der Liste, wenn ein anderer Fehler den kombinierten Versuch schon vorher beendet.

**Was anders lief.** Das [Review](../../../reviews/2026-12-30-slice-304-review.md) fand unter anderem
eine Auskunft über den gespeicherten Wert. Die
[Auslegung zum Altwert](../../../reviews/2026-12-30-slice-304-auslegung-altwert.md)
verlangt Leserecht vor einem Vergleich, von dem die Liste der Betroffenen abhängt. Nach der
[Korrektur](../../../reviews/2026-12-30-slice-304-korrekturen.md) sah die
[Nachschau](../../../reviews/2026-12-30-slice-304-nachschau.md) F-3 an der Schrittgrenze erneut und F-11
an einem verborgenen Nebenfeld. Die
[Auslegung zur Eingabegröße](../../../reviews/2026-12-30-slice-304-auslegung-eingabegroesse.md)
zählt am Port je Regel und Weg die gelesenen Werte. Die
[zweite Korrektur](../../../reviews/2026-12-30-slice-304-korrekturen-2.md) erhält außerdem die Ziele
für die Rechteprüfung. Mit der [zweiten Nachschau](../../../reviews/2026-12-30-slice-304-nachschau-2.md)
sind F-1 bis F-11 geschlossen. Die Laufzeit der Rechteprüfung über alle erreichbaren Ziele wurde nicht gemessen.

**Lerneintrag für den Steering Loop.** Bei der Prüfung der Vertraulichkeit zählt auch die Wahl zwischen
Ergebnis und Fehler als Auskunft. `RuntimeInputSizeTest` hält die lesbare Eingabe bei 128 oder 129 Byte
fest und variiert ein verborgenes Nebenfeld an Quelle und Ziel. Ohne Lesung dieses Felds bleibt die
Antwort gleich. Liest die Regel es, geht die Verweigerung dem Budgetfehler vor. Für Schrittzahl und Tiefe
prüft `RuntimeBoundaryTest` den Vorrang auch mit mehreren Zielen und beim Vergleich das Abfrageaudit.

**Validierung und Folge-Slice.** Der Validator bestätigte die Vorschau einer Objektänderung unter
veröffentlichten Regeln. Die vollständige Liste enthält die Quelle und zwei Abhängige, die eingeschränkte
Liste die Quelle und einen Abhängigen. Der Beleg bleibt nach Modul 8 repo-extern. Die
[Matrix](../../../developer/spec-abdeckung.md) führt für die beiden Happy-Kriterien und
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)
je einen bestandenen Unit-Fall. Für `SPEC-025`, `SPEC-029`, `SPEC-033` und `SPEC-456` sind es 2, 2, 1 und 34.
Keine der sieben Positionen steht unter „Ohne Nachweis“.

Die Simulation einer **Regeländerung vor Aktivierung** bleibt gesondert nachzuweisen. Neben dem aktiven
Stand 2 gelingt die Vorschau mit dem früheren Stand 1. Für den nie aktivierten Stand 3 verlangt
`SPEC-456` Nr. 3 ausdrücklich `RULE_SNAPSHOT_UNAVAILABLE`.
[slice-815](../open/slice-815-simulation-von-regelaenderungen-vor-aktivierung-klaeren.md)
klärt Zugang und Nachweis für den geänderten Regelentwurf. Die Gesamtanforderung bleibt insoweit offen.
Den Wechsel während einer Auswertung trägt
[slice-709](../open/slice-709-regelpaket-und-prozess-im-e2e-belegen.md) S1, die weitere Komposition slice-512.

### Prüfungen des gemeinsamen Stands

Vor dem Review bestand `make e2e-embedded` auf `1d62c3f3e`, nach den Korrekturen auf `639022cbd` und
`2746f4644` erneut. Die Verifikation prüfte den Lieferbaum von `4c04b1ffa`. Der Diff von `cee6dedbd`
bis dorthin und der von `b49f5dfac` bis `8c6d855ec` haben mit `git diff --binary` und
`git hash-object --stdin` denselben Prüfwert `ebe20f105c94337f6c5121db39ee75e78cc52ab9`.
Die Übernahme von `main` änderte ausschließlich Dokumentation zu 699 und 572.

Auf `8c6d855ec` endete `make gates stempel-check` mit Exit 0. Die Selbstprobe und 53 von 53 Einheiten
bestanden, darunter die drei Integrationen und beide Generatoren mit gültigem Stempel.
Die [Abschlussprüfungen](../../../reviews/2026-12-30-slice-304-abschluss.md) belegen beide ungefilterten
E2E-Läufe nacheinander am selben Commit. Alle 485 Fälle bestanden ohne Auslassungen.

| Target | Commit | Exit | Fälle | Wartezeit ab Anfrage | Laufzeit | Gleichzeitig laufende Prüfungen |
|---|---|---:|---:|---:|---:|---|
| `make e2e-embedded` | `8c6d855ec` | 0 | 470 | 0,281 s | 2579 s | Gates von 304, Prüfungen von 562 und 699 einschließlich zweier Embedded-Läufe, externes Gate von a-check |
| `make keycloak-e2e-embedded` | `8c6d855ec` | 0 | 14 + 1 | 0,639 s | 232 s | Zwei Embedded-Läufe von 699 und dessen PostgreSQL-Integration mit Stempelprüfung |

Auf `legion7i16` mit 20 logischen CPUs und 31 GiB RAM blieben 2 GiB Reserve. Je Lauf hatte der Scope
300 % CPU und 4 GiB, PostgreSQL 200 % und 1 GiB, jeder Archivplatz 100 % und 512 MiB. Der erste Lauf
buchte mit vier Archivplätzen 7 GiB. Der zweite buchte mit zwei Archivplätzen und exklusivem Keycloak
(200 %, 1,5 GiB) 7,5 GiB. Die Scopes nutzten 1563,065 bzw. 180,318 CPU-Sekunden bei 135,468 bzw.
5,175 Sekunden Drosselung. Dienstmessungen und Isolation stehen im Abschlussbericht nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

**Register und Risiken.** §6 schließt alle drei Risiken. Mit 2811 Sekunden ohne Wartezeit überschreiten
die Läufe die Schwelle von 1200 Sekunden. Die [Welle](../wave-004-kern.md) wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab und prüft die drei Paarungen.

- [KDoc zum Lesestand](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-304.md)
- [Doubles](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/evidence/slice-304.md)
- [Anforderungsbezug](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-304.md)
- [N1 und P2](../observations/BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle/evidence/slice-304.md)
- [Zulässige Verweigerung](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-304.md)
- [Zeilenlänge](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-304.md)
- [Verborgene Werte](../observations/BEO-ALL/verborgener-wert-bestimmt-die-antwort/evidence/slice-304.md)
- [Nachschau](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-304.md)
- [Einstieg für den Entwurf](../observations/BEO-ALL/zugesagte-handlung-ohne-port/evidence/slice-304.md)
- [Fall zur Regeländerung](../observations/BEO-ALL/zusage-ohne-prueffall/evidence/slice-304.md)
- [E2E-Laufzeit](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-304.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-30 im [Register](../observations/README.md)
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` und `BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle`
geprüft. L1 verlangt den ganzen Lauf von `RuntimeScenarios.run` mit PostgreSQL. E6 und V3 prüfen die
nicht geführte Regel, E12 den Vorrang der Rechte bei unpassendem Wert. Die Regel zu
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` gilt nach Schritt 18 der Implementer-Anleitung.

Alle berührten Sub-Areas GF.
