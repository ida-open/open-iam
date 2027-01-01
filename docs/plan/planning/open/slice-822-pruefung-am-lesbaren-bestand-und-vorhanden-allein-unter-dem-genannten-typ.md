# Slice slice-822: Prüfung am lesbaren Bestand und „vorhanden“ allein unter dem genannten Typ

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
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) ·
[ADR-0244](../../adr/0244-leserecht-vor-dem-aendern.md) ·
[ADR-0246](../../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md)

**Berührte Spec-Stellen:** `SPEC-126` (Existenzaussagen) · `SPEC-235` Nr. 4 · `SPEC-383` Nr. 4 b) und f) · `SPEC-440`
Nr. 2 b) und Nr. 4 c) · `SPEC-456` Nr. 1, Nr. 2 a), Nr. 3 und Nr. 6 a) und d) bis g) · `SPEC-010` · `SPEC-025` ·
`SPEC-057` (`SEC-133`, `SEC-134`) ·
`REG-E2E-012` · THR-048. Der Slice baut die Texte und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Architect). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Keine Antwort der Objekt- und Relationsports und der Laufzeit zeigt ein Objekt eines anderen Typs oder einen
Schemaverstoß an etwas, das der Aufrufer nicht lesen darf, und keine Antwort der Laufzeit hängt an Verborgenem. Es
bleiben allein die Ausnahmen, die `THR-048` und `SPEC-456` Nr. 6 d) nennen.

**Bestand** am Stand `ec2af1723`:

- `ObjectComponent.createRelation` und `ObjectListings.listRelations` suchen das Objekt mit `typeOf` und fragen das
  Leserecht am gefundenen Typ. Ein Objekt eines anderen Typs antwortet deshalb anders als eine Kennung, die es nicht
  gibt (`RELATION_INVALID` bzw. leere Seite oder `ACCESS_DENIED`). Gelesen, nicht mit einem Lauf belegt.
- `RuntimeChange` prüft den ganzen Stand nach der Änderung und nennt Befunde an nicht genannten Attributen; `plan()`
  zählt Relationen zu nicht lesbaren Zielen mit. `RuntimeImage` weist `evaluate` mit diesen Befunden ab, auch ohne
  `simulate`. Mit einer Unit-Probe belegt.
- `RuntimeImage` setzt den Hinweis nur, wenn ein betroffenes Objekt verborgen ist; ein verborgenes neues Ziel bleibt im
  geprüften Stand; an einem genannten berechneten oder nicht deklarierten Attribut erscheint ein zweiter Befund zum
  gespeicherten Wert. Mit der Probe des Reviews belegt. Das Kennzeichen `readableViaObjectPorts` kennt die Laufzeit
  nicht (gelesen).
- `EngineObjectWriter.checkObjectWriteValues` nennt im Fehlertext jedes verletzte Attribut, auch ein nicht genanntes.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung daran, dass ein ändernder Aufruf am verborgenen Bestand scheitert:
  [ADR-0246](../../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) Nr. 8 akzeptiert diese Restauskunft.
  Ein Audit dafür gibt es nicht; so hat der Nutzer entschieden (§3 „Entscheidungen des Nutzers“).
- Keine Frage an das Leserecht des Moduls bei Relationsarten mit ausgeschlossenem Lesen: Sie braucht einen neuen Vertrag
  und eine eigene Entscheidung und liegt in
  [slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md).
- Kein Umbau des Prozessbefehls `CREATE_RELATION`: Kein Aufrufer erhält seine Antwort, und die Prozesssicht trägt keinen
  Fehlercode. `RELATION_INVALID` bleibt dort (`SPEC-440` Nr. 2 b)).
- Keine Berechtigungsabfragen: Sie sind im Kern nicht gebaut. Der Satz in `SPEC-126` bindet sie beim Bau in
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md).
- Keine weitere Komposition: `SEC-133` und `SEC-134` laufen dort mit
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Angleichung der Antwortzeit: `THR-048` benennt sie als Rest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Vorhanden allein unter dem genannten Typ:** `createRelation` und `listRelations` suchen und fragen allein mit
      dem Typ, den die Relationsart verlangt (T1 bis T6).
- [ ] **Befunde am lesbaren Bestand:** `validate` und `evaluate` nennen und werten allein lesbare Befunde, `validate`
      sagt es mit `restrictedToReadable`, und kein Fehlertext nennt ein nicht genanntes Attribut (B1 bis B23).
- [ ] **Vertrag und Anleitung:** `OCP-SC-08`, `OQP-SC-06`, `BLR-SC-07` und `BLR-SC-08` prüfen das Verhalten an Double
      und Kern; die Anleitung nennt Feld und Grenze (V1 bis V4).
- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot. Die Mutationen
      laufen in Wegwerfkopien des committeten Stands; der Beleg nennt je Mutation Fall und Meldung.
- [ ] `SEC-133` und `SEC-134` laufen vollständig in `make e2e-embedded`. Neue Fälle tragen `@spec`, die
      [Matrix](../../../developer/spec-abdeckung.md) ist neu erzeugt.
- [ ] `make port-signaturen-schreiben` hat den Stand neu geschrieben; seine Differenz ist allein das Feld in
      `ValidationResult`.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel, sonst fährt die
      Closure `make integration-test`. Jedes E2E-Target läuft einmal auf dem Stand, der nach `main` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder in §7 festgehalten, dass keine
      Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

`engine/` steht für `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`, `testing/` für
`blf/testing/blf-testing/src/`, `ref/` für `referenzanwendung/src/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `engine/ObjectComponent.kt` · `createRelation` | ändern | Suche, Sperre und Fragen mit dem Quelltyp der Relationsart statt mit `typeOf` (T1, T2, T5) |
| `engine/ObjectListings.kt` · `listRelations` | ändern | Frage und Suche mit dem Typ des genannten Endes (T3, T4) |
| `engine/RuntimeChange.kt`, `RuntimeAccess.kt` | ändern | Fragen nach `SPEC-456` Nr. 6 e), Filter der Befunde, Zählung nach Lesbarkeit, Hinweis, genannte Relationen nach f) |
| `engine/RuntimeImage.kt`, `RuleRuntime.kt`, `PreviewTargets.kt` | ändern | `evaluate` ohne Befunde an nicht genannten Werten; Hinweis in beiden Ergebnissen; genannte betroffene Objekte nach g). Welche Werte neu gerechnet werden, bestimmt weiter die ganze Menge |
| `engine/EngineObjectWriter.kt` · `checkObjectWriteValues`, `engine/ObjectSnapshotValidation.kt` | ändern | Fehlertext nennt allein Attribute des Aufrufs (B10) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Runtime.kt`, `tools/repo/ports/signaturstand.txt` | ändern | Feld `restrictedToReadable` in `ValidationResult` |
| `testing/main/…/ObjectRelationWriteScenarios.kt`, `RelationQueryScenarios.kt`, `RuntimeScenarios.kt` | ändern | V1 bis V3; `refusesWrongTypes` erwartet für die Quelle künftig `OBJECT_NOT_FOUND`, `listRelations` mit unbekannter Art `ACCESS_DENIED` |
| `testing/testFixtures/…/memory/MemoryObjectCommands.kt`, `MemoryObjectQueries.kt`, `MemoryRuntime.kt`, `ObjectPortDefect.kt` | ändern | Double nach dem Text, je Mutation eine Verletzung |
| `testing/test/…/ObjectPortViolationTest.kt`, `RuleRuntimeTest.kt`, `RuntimeSimulationTest.kt` | ändern | B1 bis B9 und B11 bis B23 am Kern; Zuordnung der Verletzungen |
| `blf/core/blf-engine/src/test/` (`ObjectReadRightsBeforeChangeTest`, `ObjectListingsTenantTest`, `ObjectAttributeChecksTest`) | ändern | T1 bis T6, B10 |
| `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielLaufzeit.kt` | ändern | neues Feld am eigenen Double |
| `ref/durchstich/…` (je eine Klasse zu `SEC-133` und `SEC-134`) | neu | beide Fälle an der Basiskomposition |
| `docs/user/regelpakete.md` §Prüfen, was Regeln zu einer Änderung sagen | ändern | V4 |
| `docs/user/eigenen-adapter-schreiben.md` (Tabelle der Ports, Zeile `BusinessLogicRuntime`) | ändern | wer `ValidationResult` selbst baut, gibt `restrictedToReadable` an (§6) |
| `harness/README.md` §Sensors, `harness/sensors/test.md`, `contract-test.md`, `durchstich.md` | ergänzen | neue Fälle im Commit, der sie bringt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugen | allein durch ihre Läufe |
| [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | ergänzt | nennt `SEC-133` und `SEC-134` |

### Aufzählung: woran jede Angabe der Laufzeit hängt

Erfasst sind alle Felder von `ValidationResult`, `EvaluationResult` und `DecisionTrace` und alle Codes nach `SPEC-456`
Nr. 4 und `SPEC-457` Nr. 2, gelesen gegen `Runtime.kt`, `RuleRuntime.kt`, `RuntimeImage.kt` und `RuntimeChange.kt`. „v“
ist `validate`, „e“ `evaluate` ohne, „s“ mit `simulate`. Die dritte Spalte gilt nach dem Text, für jemanden, der das
Objekt lesen darf, aber nicht alles daran.

| Angabe | Hängt an | Schluss auf Verborgenes | Stelle in `SPEC-456` Nr. 6 | Zelle |
|---|---|---|---|---|
| v `schemaViolations`: genanntes Attribut (Pfad, Code, Anzahl) | Angabe des Aufrufs, Schema | keiner; genau ein Befund | e) (1) | B12, B17 |
| v `schemaViolations`: nicht genanntes Attribut | gespeicherter Wert, nur mit Leserecht | keiner | e) (1) | B1 bis B3, B18 |
| v `schemaViolations`: `addRelations[i]` | Ziel vorhanden und lesbar | keiner; verborgen wie fehlend | f) (2) | B14 |
| v `schemaViolations`: `removeRelations[i]` | Relation besteht hier, Ziel lesbar | keiner; verborgen wie nicht vorhanden | f) (2) | B20 |
| v `schemaViolations`: `relations.<Art>` | Zahl der lesbaren Relationen | keiner | e) (2), f) (1) | B6 bis B8, B15, B16 |
| v `valid` | Befunde und `rejections` | keiner über diese hinaus | e) (3) | B1, B3 |
| v und s `rejections` | Ergebnis der Validierungen, alles Gelesene lesbar | Relation mit ausgeschlossenem Lesen zwischen lesbaren Objekten | a), b), d) (3) | B22 |
| v `decisions` | immer leer | keiner | Nr. 2 | — |
| v und s `restrictedToReadable` | Rechte, Deklaration, aktive Regeln | keiner | e) (3), g) (2) | B2, B11, B13 |
| e `restrictedToReadable`, `rejections`, `affectedObjects` | fest: falsch, leer, leer | keiner | e) (3) | B9 |
| s `affectedObjects` | Relationen auf Wegen, die ganz lesbar sind | keiner | g) (1) | B13, B21 |
| e und s `trace`: Paket, Version, `correlationId`, `decisionId`, `persisted` | Aufruf, Paketstand, Zufall | keiner | — | — |
| e und s `trace.inputObjectVersion` | Version des lesbaren Objekts | dass sich an ihm etwas geändert hat; `get` zeigt dasselbe | — | — |
| e und s `trace.matchedRuleIds`, `effects` | Ergebnis der Regeln, alles Gelesene lesbar | wie `rejections` | a), b), d) (3) | B22 |
| `ACCESS_DENIED` | Rechte, Deklaration, Pfade der Regeln | dass eine Regel Verborgenes liest oder zu ihm führt, auch dass ein verborgenes Objekt an dem geprüften hängt, über das ein gelesener Wert neu gerechnet wird | d) (2), f) (1) | B15, B22, B23 |
| `SCHEMA_VALIDATION_FAILED` | Aufruf, Schema, lesbare Relationen | keiner | Nr. 3, e) (2), f) (2) | B6, B9, B14 |
| `OBJECT_NOT_FOUND`, `UNSUPPORTED_CONTRACT_VERSION` | Typ uneingeschränkt lesbar bzw. Leserecht | keiner | `SPEC-126` | T1, T2 |
| `RULE_SNAPSHOT_UNAVAILABLE`, `RULE_PACKAGE_INTEGRITY_FAILED` | Paketstände | ob das Paket die Regel führt | d) (1) | — |
| `EVALUATION_ERROR` | lesbare Werte | keiner über lesbare Werte hinaus | a), d) (3) | B9 |
| `EVALUATION_BASIS_DORMANT` | Ruhen gelesener Relationen, unbestimmtes Attribut | dass eine Relation zwischen lesbaren Objekten ruht | d) (3) | B22 |
| `EVALUATION_BUDGET_EXCEEDED`, `EVALUATION_TIMEOUT` | Umfang des lesbar Gelesenen, Last | dass das Gelesene die Grenze überschreitet | d) (3) | — |
| `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` | Policy am vorhandenen Objekt | vorhanden oder nicht | `SPEC-126`, THR-048 | B5, B19 |
| `PSEUDONYMIZATION_UNAVAILABLE`, `PERSISTENCE_UNAVAILABLE`, `NOT_INITIALIZED`, Codes des Mandanten | Betriebszustand | keiner | — | — |
| Fehlertexte | Code; kein Wert, keine Regel, kein nicht genanntes Attribut | keiner über den Code hinaus | b) | B10, `SEC-134` |
| Ereignis `PSEUDONYM_QUERY` | vorgegebener Wert an einem geschützten Attribut | keiner; es steht im Audit, nicht in der Antwort | c) | — |
| Vergleich eines vorgegebenen Werts mit dem gespeicherten | verlangt `attribute.read` am Attribut | keiner | a) | B21 |
| Antwortzeit | auch Verborgenes | nicht angeglichen | THR-048 | — |

Offen bleiben damit allein die in `SPEC-456` Nr. 6 d) und THR-048 genannten Auskünfte.

### Zellen: genannter Typ

„Fehlend“ ist eine Kennung, die es nicht gibt; „fremd“ ein vorhandenes Objekt eines anderen Typs.

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | `createRelation`, Quelle fehlend und fremd, Quelltyp uneingeschränkt lesbar; der fremde Typ einmal lesbar, einmal nicht | je `OBJECT_NOT_FOUND`, gleiche Fragen, keine nennt den fremden Typ | Unit, E2E | Frage am gefundenen Typ; `RELATION_INVALID` bei fremder Quelle |
| T2 | wie T1 ohne uneingeschränktes Leserecht am Quelltyp | je `ACCESS_DENIED` | Unit, E2E | fremdes, lesbares Objekt öffnet den Aufruf |
| T3 | `listRelations` über `sourceId` und `targetId`, fehlend und fremd, Typ des Endes uneingeschränkt lesbar | je leere Seite ohne `nextCursor` | Unit, E2E | Frage am gefundenen Typ |
| T4 | wie T3 ohne uneingeschränktes Leserecht | je `ACCESS_DENIED` | Unit, E2E | leere Seite für ein lesbares fremdes Objekt |
| T5 | `createRelation` und `listRelations` mit nicht deklarierter Art, Kennung vorhanden und fehlend, Policy weist die Typfrage ab; dazu eine eigene, die sie erlaubt | abgewiesen `ACCESS_DENIED`; erlaubt ist `listRelations` `SCHEMA_VALIDATION_FAILED`, `createRelation` `ACCESS_DENIED`; je Paar gleich | Unit, E2E | Frage am gefundenen Typ bei vorhandener Kennung |
| T6 | Ziel von `createRelation` fehlend und fremd | je `RELATION_INVALID` | Unit, E2E | fremdes Ziel wird angenommen |

### Zellen: Befunde

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | `validate` für ein gespeichertes Objekt, nicht genanntes Attribut verborgen (`HIDE`, `DENY`); gespeichert gültig, außerhalb der Grenze, fehlend trotz Pflicht | gleiche Antwort ohne Befund, `valid` und Hinweis wahr | Unit; E2E nach `SEC-134` | Befund ohne Frage; `HIDE` beendet den Aufruf |
| B2 | wie B1 bei gültigem Wert | Hinweis wahr | Unit, E2E | Hinweis nur bei entfallenem Befund |
| B3 | wie B1 mit Leserecht | Befund mit Pfad und Code, `valid` und Hinweis falsch | Unit, E2E | Befunde an nicht genannten Attributen entfallen stets |
| B4 | Fragen zu B1 | je nicht genanntem Attribut eine, auch für berechnete, aufsteigend nach `attributeId`, nach denen der Regeln; keine für genannte | Unit | Frage nur bei Befund; berechnetes ausgelassen |
| B5 | Frage endet mit `FAILED` | `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED`, kein Teilergebnis | Unit | `FAILED` gilt als verborgen |
| B6 | `validate` und `evaluate` mit `simulate`: lesbare Relation kommt zu einer verborgenen, `max` 1 | kein Befund bzw. Erfolg, Hinweis wahr; mit vollem Leserecht Befund bzw. `SCHEMA_VALIDATION_FAILED` | Unit, E2E | verborgene Relation zählt mit |
| B7 | `validate` und `evaluate` mit `simulate`: zwei lesbare Relationen, `max` 1, Zieltyp eingeschränkt lesbar | Befund bzw. `SCHEMA_VALIDATION_FAILED` | Unit | Kardinalität entfällt bei eingeschränktem Recht |
| B8 | letzte lesbare Relation entfernt, `min` 1, ohne und mit verborgener weiterer | gleiche Antwort ohne Befund, Hinweis wahr | Unit, E2E für `validate` | `min`-Befund nach lesbarer Zahl |
| B9 | `evaluate` ohne und mit `simulate`, nicht genannter gespeicherter Wert ungültig; einmal liest ihn keine Regel, einmal eine | ohne Leser Erfolg; mit Leser der Fehler der Auswertung nach `SPEC-456` Nr. 4 | Unit, E2E ohne Leser | Abweisung mit `SCHEMA_VALIDATION_FAILED` ohne Leser |
| B10 | `update` eines Attributs, ein nicht genanntes gespeichertes ist ungültig, lesbar und verborgen; dazu ein ungültiger genannter Wert | `SCHEMA_VALIDATION_FAILED`; Text nennt allein genannte Attribute, nie einen Wert und zum nicht genannten weder Code noch Grund; fehlend und außerhalb der Grenze gleicher Text | Unit, E2E | Text nennt jeden Befund; Text trägt den Code des verborgenen Befunds |
| B11 | `validate` ohne `objectId`; dazu eine nicht genannte Relationsart mit `min` 1 | Hinweis falsch, keine Frage nach `SPEC-456` Nr. 6 e) (1); `RELATION_INVALID` an der nicht genannten Art | Unit | Hinweis wahr bei neuem Objekt; Zählung nur genannter Arten beim neuen Objekt |
| B12 | `validate` mit ungültigem Wert für ein verborgenes Attribut | Befund steht in der Antwort | Unit, E2E | Filter trifft auch genannte Attribute |
| B13 | `evaluate` mit `simulate`, `change` nennt ein Attribut, das ein berechnetes an D liest: kein D, D verborgen, D verborgen mit lesbarem X dahinter; D-Typ eingeschränkt lesbar | gleiche Antwort: allein das Objekt, Hinweis wahr; mit vollem Leserecht D und X, Hinweis falsch; ohne lesende Berechnung keine Frage, Hinweis falsch | Unit, E2E | Hinweis nur bei entfallenem Objekt; X wird genannt; Hinweis stets wahr |
| B14 | neues Ziel fehlend und verborgen, Validierung und Regel folgen der Art; `validate` mit und ohne `objectId`, `evaluate` mit `simulate`; auch wenn die lesbare Zahl `max` schon überschreitet | je Paar gleiche Antwort: `RELATION_INVALID` an `addRelations[0]`, dazu gegebenenfalls `relations.<Art>`; `evaluate` `SCHEMA_VALIDATION_FAILED` | Unit, E2E | verborgenes Ziel bleibt im Stand; Zählung nur bei gültigem Ziel |
| B15 | `addRelations` bzw. `removeRelations` mit ausgeschlossener Relationsart, Bestand leer und belegt, mit vollem und eingeschränktem Leserecht | je `ACCESS_DENIED`, keine Frage nach `SPEC-456` Nr. 6 a), c), e) | Unit, E2E | Kennzeichen nicht gelesen; Abweisung nur bei Bestand |
| B16 | `validate`, `create` und `update` mit einer Relationsart, die allein ein anderer Typ deklariert; dazu eine, die kein Typ deklariert | `validate` je `RELATION_INVALID` ohne Typfrage; `create` und `update` `RELATION_INVALID` bzw. `SCHEMA_VALIDATION_FAILED` | Unit | Frage nach fehlendem Zieltyp; beide Arten gleich beantwortet |
| B17 | `validate` nennt ein berechnetes bzw. nicht deklariertes Attribut, gespeichert leer, gültig, ungültig | je genau ein Befund, gleiche Antwort | Unit; E2E für das berechnete | zweiter Befund am gespeicherten Wert |
| B18 | gespeichertes, nicht deklariertes Attribut, nicht genannt, ohne und mit Leserecht | ohne: kein Befund, Hinweis wie ohne das Attribut; mit: `UNKNOWN_ATTRIBUTE` | Unit | Hinweis wird dadurch wahr |
| B19 | `FAILED` an der Typfrage und an der Frage zum Ziel einer gespeicherten Relation nach e) (2), an der Typfrage nach g) (2) | `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED`, kein Teilergebnis | Unit | `FAILED` gilt als verborgen |
| B20 | `removeRelations` mit unbekannter Kennung und mit verborgenem Ziel | gleiche Antwort: `RELATION_INVALID` an `removeRelations[0]` | Unit | verborgene Relation wird entfernt und mitgezählt |
| B21 | `evaluate` mit `simulate`, ein berechnetes Attribut liest das genannte, das der Aufrufer nicht lesen darf; Wert gleich und verschieden vom gespeicherten | je `ACCESS_DENIED`; mit Leserecht nennt allein der verschiedene die abhängigen Objekte | Unit | Vergleich ohne Frage |
| B22 | ausgewertete Regel folgt einer ausgeschlossenen Relationsart, Ziel lesbar und verborgen; eine Relation auf dem Pfad ruht, ihr Ziel verborgen | lesbar: Ergebnis; verborgen, auch allein über die ruhende: `ACCESS_DENIED` | Unit | Ruhende Relation ohne Frage |
| B23 | `evaluate` mit `simulate`, `change` nennt T an O; eine Regel liest an einem lesbaren X ein lesbares berechnetes Attribut, das über ein verborgenes D rechnet; D hängt an O bzw. an einem anderen Objekt; dazu D lesbar | D an O und verborgen: `ACCESS_DENIED`; D am anderen Objekt: Ergebnis mit dem gespeicherten Wert; D an O und lesbar: Ergebnis mit dem neu gerechneten | Unit | Wert wird ohne Frage nach D neu gerechnet; der gespeicherte gilt trotz Abhängigkeit von O |

### Zellen: Vertrag und Anleitung

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | `OCP-SC-08`: Quelle anderen Typs und fehlende Quelle | je `OBJECT_NOT_FOUND` an Double und Kern | Contract | Double antwortet `RELATION_INVALID` |
| V2 | `OQP-SC-06`: Ende anderen Typs; nicht deklarierte Art bei lesbarem Ende | leere Seite; `ACCESS_DENIED` | Contract | Double fragt den gefundenen Typ |
| V3 | `BLR-SC-07`, `BLR-SC-08`: `validate` mit eingeschränktem Leserecht, beide Stände aus B1 | gleiche Antwort, Hinweis wahr | Contract | Hinweis stets falsch; Befund am verborgenen Attribut |
| V4 | Anleitung zu `validate` und `evaluate` | nennt Hinweis, Bedeutung von `valid`, Mindest- und Höchstzahl, das mögliche Scheitern beim Schreiben, dass der Fehlertext allein genannte Attribute führt, dass betroffene Objekte hinter Verborgenem fehlen, dass Vorgesetzte, Verantwortliche, Einheiten und Rollenzuweisungen hier nicht prüfbar sind, dass eine Regel über Vorgesetzte, Verantwortliche, Einheiten oder Rollenzuweisungen deren Bestehen im Ergebnis zeigt und dass ein Tippfehler in der Relationsart bei `listRelations` `ACCESS_DENIED` ergibt | Review | — |

### Geschlossene Mengen gegen den Bestand

**Aufrufe von `typeOf` und Entscheidungen am gefundenen Typ:** `createRelation` und `listRelations` ändern sich.
`get`, `update`, `delete`, `getRelation`, `deleteRelation`, die Ziele von Relationen und die Gleichheitsauswahl suchen
schon mit dem genannten Typ. `ProcessInstanceQueries.canRead` antwortet für fehlend und verborgen gleich.
`ProcessEventStep`, `ArchivedObjectDeletion`, `ReplaySubjectBinding`, `Basiskomposition` und
`ObjectProcessRelationCommands` geben ihr Ergebnis keinem Aufrufer.

**Aussagen über den gespeicherten Bestand bei einer Prüfung:** Attributbefunde und Kardinalität in `validate` (B1 bis
B8, B17, B18), dieselben in `evaluate` (B6, B7, B9), betroffene Objekte und Hinweis (B13, B21), neue und entfernte
Relationen auch in Regelpfaden (B14, B15, B20, B22, B23), Fehlertext von `update` (B10), Code von `update`,
`createRelation`
und `deleteRelation` (`SPEC-383` Nr. 4 f)). Außerhalb von `validate` und `evaluate`: Vorschau nach
`SPEC-994` Nr. 4 (verlangt alle Leserechte), eigener Vorteil (Abweisung verlangt das Lastenheft).

**Kennungen:** `SEC-133` und `SEC-134` stehen in der Tabelle von `SPEC-057`, der Aufzählung je Komposition, der
Nachverfolgung zur Berechtigungsisolation (`SEC-133` auch zu Governance) und bei THR-048. Neue Fehlercodes, Aktionen und
Audit-Ereignisse gibt es nicht.

**Relationsarten mit ausgeschlossenem Lesen** (`SPEC-253` Nr. 12 d)): `org_unit_parent`, `identity_unit`,
`identity_manager`, `identity_responsible`, `role_assignment`. Alle fünf sind auch verwaltet; kein Aufruf der
Objektports ändert sie. B15 nimmt deshalb keine Prüfung, der ein erlaubter Schreibbefehl entspräche.

### Entscheidungen des Nutzers

Entschieden am 2027-01-01, in allen drei Fällen die erste Fassung. Die Tabellen halten die Abwägung fest.

**1. Audit der Abweisung beim Ändern.** Ein `update`, das an einem verborgenen Verstoß scheitert, steht nicht im Audit
und bis slice-063 auch nicht im Log (`SPEC-123` e)). Entschieden ist die erste Fassung; die zweite wäre eine eigene
Änderung von `SPEC-123` e) und der Operationen in `SPEC-440`.

| Fassung | Für | Gegen |
|---|---|---|
| kein neues Audit (**entschieden**) | keine zusätzliche Last; gleiche Behandlung wie jede andere ungültige Eingabe | wiederholtes Probieren fällt im Audit nicht auf |
| Audit je Abweisung wegen eines Werts oder der Kardinalität | Probieren wird sichtbar | je Abweisung eine weitere Transaktion und ein Eintrag, der am Kettenkopf wartet (`SPEC-442`); auch jeder Tippfehler steht dauerhaft im Audit; scheitert der Eintrag, lautet die Antwort `PERSISTENCE_UNAVAILABLE` |

Ein Eintrag nur bei verborgenem Verstoß scheidet aus: Seine zusätzliche Laufzeit und sein Bestehen zeigten ihn an.
Das Lastenheft verlangt das Audit nicht und schließt es nicht aus.

Den Logeintrag schreibt [slice-063](slice-063-log-der-ablehnungen.md) und nicht dieser Slice: Nach `SPEC-128` nennt er
keinen Aufrufer und zeigt also nicht, wer probiert, und slice-063 baut ihn an derselben Stelle für alle Abweisungen.

**2. Regeln über eine Relationsart mit ausgeschlossenem Lesen.** Wer beide Identitäten lesen darf, aber kein
`organisation.read` hat, kann aus dem Ergebnis einer Regel über die Vorgesetzte auf diese schließen. Entschieden ist die
erste Fassung (`SPEC-456` Nr. 6 d) (3)), bis
[slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md)
die dritte baut.

| Fassung | Für | Gegen |
|---|---|---|
| als Auskunft benannt (**entschieden**) | Prüfung und Simulation bleiben für Identitäten mit solchen Regeln nutzbar | der Schluss bleibt möglich, soweit eine von zwei Principals unterschriebene Regel ihn hergibt; enthält sie einen Vergleich, lässt sich mit eigenen Werten in `change` gezielt probieren |
| `ACCESS_DENIED`, sobald eine solche Regel ausgewertet wird | kein Schluss | niemand, auch kein voll Berechtigter, kann Objekte mit einer solchen Regel prüfen oder simulieren |
| das Modul beantwortet dem Kern sein Leserecht | kein Schluss, und Berechtigte prüfen weiter | neuer Vertrag zwischen Kern und Modulen mit eigener Entscheidung und eigenem Slice |

**3. Betroffene Objekte hinter einer ausgeschlossenen Relationsart.** Hängt ein Objekt über Vorgesetzte,
Verantwortliche, Einheiten oder Rollenzuweisungen vom geprüften ab, fehlt es in der Simulation, auch für Aufrufer mit
dem Leserecht des Moduls; auch eine geänderte Vorgesetzte lässt sich nicht mehr simulieren. Entschieden ist die erste
Fassung.

| Fassung | Für | Gegen |
|---|---|---|
| weglassen, Hinweis immer wahr; danach die dritte Fassung als eigener Slice (**entschieden**) | schließt die Lücke sofort | bis dahin sehen auch voll Berechtigte diese Objekte nicht |
| weglassen auf Dauer | kein weiterer Bau | widerspricht dem Happy Path von [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik); bräuchte eine Änderung des Lastenhefts |
| das Modul nennt dem Kern je Relationsart die verlangte Aktion, der Kern fragt sie über den Autorisierungsschritt | voll Berechtigte sehen alles, andere erfahren nichts Neues; löst auch Entscheidung 2 | neuer Vertrag in `blf-api`, Folge-ADR, eigene Zellen je Relationsart |
| nennen wie heute | nichts fehlt | zeigt ohne `organisation.read`, wer wessen Vorgesetzte ist; gegen [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |

Der Happy Path sagt einem berechtigten Anwender die betroffenen Objekte zu. Die Lesart, er meine allein die über die
Objektports erreichbaren, trägt auf Dauer nicht: Wer das Leserecht des Moduls hat, ist berechtigt. Als Zwischenstand mit
festem Folge-Slice braucht die erste Fassung keine Änderung des Lastenhefts. Der Folge-Slice ist
[slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md).

**Umfang der dritten Fassung:** Vertrag für die Angabe des Moduls, Bindung in Identity und Access, Fragen an vier
Stellen der Laufzeit (genannte Relation, Kardinalität, Regelpfad, betroffene Objekte) und für den Hinweis. Offen ist die
Aktion: `organisation.read` trägt Einheiten und Vorgesetzte, `access.report.read` Rollenzuweisungen; zur einzelnen
Verantwortlichen gibt es allein die Liste mit `identity.responsibility.read`, und `organisation.read` kennt keine Frage
auf Typebene, die der Hinweis braucht. In diesem Slice wäre das ein vierter Liefer-Punkt.

**Nachrüsten:** Ohne Bruch der Signaturen von `BusinessLogicRuntime`; ohne Angabe eines Moduls bleibt die Art
ausgeschlossen. Berechtigte erhalten mehr. Enger wird allein Entscheidung 2: Wer das Leserecht des Moduls nicht hat,
erhält bei einer Regel über eine solche Relationsart dann `ACCESS_DENIED` statt des Ergebnisses.

### Historie-Zeile der Spezifikation

Sie steht seit der Annahme am 2027-01-01 in der Spezifikation:

> Genannter Typ und Befunde am lesbaren Bestand: Ein Objekt gilt allein unter dem genannten oder von der Relationsart
> verlangten Typ als vorhanden, und bei einer nicht deklarierten Relationsart entscheidet immer die Typebene (SPEC-126,
> SPEC-383 Nr. 4 b), SPEC-440 Nr. 2 b) und Nr. 4 c)); `validate` nennt Befunde am gespeicherten Stand nur mit Leserecht
> und trägt `restrictedToReadable`, das auch bei `evaluate` allein den Rechten folgt; `evaluate` scheitert nicht mehr an
> nicht genannten Werten, ein verborgenes neues Ziel gilt als nicht vorhanden, eine Relationsart mit ausgeschlossenem
> Lesen ist `ACCESS_DENIED`, betroffene Objekte stehen nur bei lesbarem Weg (SPEC-456 Nr. 3 und Nr. 6, SPEC-025);
> Kardinalität beim Schreiben ist auch in SPEC-010 und SPEC-235 Nr. 4 `RELATION_INVALID`; was die Schemaprüfung eines
> ändernden Aufrufs zeigt, steht in SPEC-383 Nr. 4 f) und THR-048; neu SEC-133 und SEC-134

### Reihenfolge

T1 bis T6 mit V1 und V2, dann das Feld und B1 bis B23 mit V3, dann E2E, zuletzt V4 und die Sensorangaben; je Teil ein
Commit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):

- Erfüllt am 2027-01-01: Der Nutzer hat die ADR (Kopf) und die Texte der Spezifikation angenommen; zuvor hat ein Review
  beide gemeinsam gelesen.
- [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) liegt in `done/`
  (erfüllt), ebenso [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt).
- Kein Slice in `in-progress/` nennt in §3 eine Datei, die dieser Slice ändert.

**Reihenfolge:** Dieser Slice geht vor
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) und
[slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md). Mit
[slice-832](../done/slice-832-gespeicherte-form-am-waechter-des-objektports.md) teilt er `ObjectComponent.kt` und
`EngineObjectWriter.kt`; beide laufen nacheinander, die Folge ist frei. Neben
[slice-825](../done/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md),
[slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md),
[slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md),
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) und
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) kann er laufen, solange §3 beider Pläne
keine Hauptdatei teilt.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Diff ist nicht mehr in einem Review lesbar. Geteilt wird nach den beiden ersten
  Liefer-Punkten.
- `in-progress` → `open`: Die Spezifikation trägt eine Zelle nicht. Der Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, Review und Verifikation liegen vor, `make gates` und alle E2E-Targets sind auf dem Stand
grün, der nach `main` geht. §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Aufrufer liest `valid` als Zusage für das Schreiben und übergeht den Hinweis. V4 nennt die Grenze.
  **Ausgang:** bei Closure.
- Die zusätzlichen Fragen überschreiten bei Typen mit vielen Attributen oder Relationen eine Grenze der Policy oder
  verlängern `validate` spürbar. B4 und B5 halten Zahl und Folge; Messwerte gibt es nicht. **Ausgang:** bei Closure.
- Zwei Antworten mit gleichem Code unterscheiden sich in Fragen oder Text, und kein Fall sieht es. T1 bis T5 und B1
  vergleichen Fragen und ganze Antworten. **Ausgang:** bei Closure.
- Eine fremde Umsetzung baut `ValidationResult` selbst und übersetzt nicht mehr. Das Feld steht ohne Voreinstellung,
  damit niemand den Hinweis vergisst; `docs/user/eigenen-adapter-schreiben.md` nennt es. **Ausgang:** bei Closure.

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

Bei Closure mit Läufen, Review, Verifikation, Lerneintrag, Register und Risikoausgängen ausfüllen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Kern, Testkit,
Referenzanwendung und eine Anleitung darin.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2027-01-01 gesichtet. Treffer
in `*`: `BEO-ALL/verborgener-wert-bestimmt-die-antwort` (derselbe Gegenstand; B1 bis B10),
`BEO-ALL/eingabepruefung-vor-berechtigung` (T1 bis T5) und
`BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (§6).

Alle berührten Sub-Areas GF.
