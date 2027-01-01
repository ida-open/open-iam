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
[ADR-0246](../../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) (`Proposed`)

**Berührte Spec-Stellen:** `SPEC-126` (Existenzaussagen) · `SPEC-235` Nr. 4 · `SPEC-383` Nr. 4 b) und f) · `SPEC-440`
Nr. 2 b) und Nr. 4 c) · `SPEC-456` Nr. 1, Nr. 2 a), Nr. 3 und Nr. 6 d) und e) · `SPEC-057` (`SEC-133`, `SEC-134`) ·
`REG-E2E-012` · THR-048. Die Texte liegen auf dem Zweig `folge-820`; der Slice baut sie und ändert sie nicht.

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
Schemaverstoß an etwas, das der Aufrufer nicht lesen darf; die in `THR-048` genannten Ausnahmen bleiben.

**Bestand** am Stand `ec2af1723`:

- `ObjectComponent.createRelation` und `ObjectListings.listRelations` suchen das Objekt mit `typeOf` und fragen das
  Leserecht am gefundenen Typ. Ein Objekt eines anderen Typs antwortet deshalb anders als eine Kennung, die es nicht
  gibt (`RELATION_INVALID` bzw. leere Seite oder `ACCESS_DENIED`). Gelesen, nicht mit einem Lauf belegt.
- `RuntimeChange` prüft den ganzen Stand nach der Änderung und nennt Befunde an nicht genannten Attributen; `plan()`
  zählt Relationen zu nicht lesbaren Zielen mit. `RuntimeImage` weist `evaluate` mit diesen Befunden ab, auch ohne
  `simulate`. Mit einer Unit-Probe belegt.
- `EngineObjectWriter.checkObjectWriteValues` nennt im Fehlertext jedes verletzte Attribut, auch ein nicht genanntes.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung daran, dass ein ändernder Aufruf am verborgenen Bestand scheitert:
  [ADR-0246](../../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) Nr. 5 akzeptiert diese Restauskunft.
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
      sagt es mit `restrictedToReadable`, und kein Fehlertext nennt ein nicht genanntes Attribut (B1 bis B12).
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
- [ ] Spezifikation, ADR, Plan und Code gehen mit einer Übernahme gemeinsam auf `main`.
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
| `engine/RuntimeChange.kt`, `RuntimeAccess.kt` | ändern | Fragen nach `SPEC-456` Nr. 6 e), Filter der Befunde, Zählung nach Lesbarkeit, Hinweis |
| `engine/RuntimeImage.kt`, `RuleRuntime.kt` | ändern | `evaluate` ohne Befunde an nicht genannten Werten; Hinweis in beiden Ergebnissen |
| `engine/EngineObjectWriter.kt` · `checkObjectWriteValues`, `engine/ObjectSnapshotValidation.kt` | ändern | Fehlertext nennt allein Attribute des Aufrufs (B10) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Runtime.kt`, `tools/repo/ports/signaturstand.txt` | ändern | Feld `restrictedToReadable` in `ValidationResult` |
| `testing/main/…/ObjectRelationWriteScenarios.kt`, `RelationQueryScenarios.kt`, `RuntimeScenarios.kt` | ändern | V1 bis V3; `refusesWrongTypes` erwartet für die Quelle künftig `OBJECT_NOT_FOUND`, `listRelations` mit unbekannter Art `ACCESS_DENIED` |
| `testing/testFixtures/…/memory/MemoryObjectCommands.kt`, `MemoryObjectQueries.kt`, `MemoryRuntime.kt`, `ObjectPortDefect.kt` | ändern | Double nach dem Text, je Mutation eine Verletzung |
| `testing/test/…/ObjectPortViolationTest.kt`, `RuleRuntimeTest.kt`, `RuntimeSimulationTest.kt` | ändern | B1 bis B9, B11, B12 am Kern; Zuordnung der Verletzungen |
| `blf/core/blf-engine/src/test/` (`ObjectReadRightsBeforeChangeTest`, `ObjectListingsTenantTest`, `ObjectAttributeChecksTest`) | ändern | T1 bis T6, B10 |
| `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielLaufzeit.kt` | ändern | neues Feld am eigenen Double |
| `ref/durchstich/…` (je eine Klasse zu `SEC-133` und `SEC-134`) | neu | beide Fälle an der Basiskomposition |
| `docs/user/regelpakete.md` §Prüfen, was Regeln zu einer Änderung sagen | ändern | V4 |
| `harness/README.md` §Sensors, `harness/sensors/test.md`, `contract-test.md`, `durchstich.md` | ergänzen | neue Fälle im Commit, der sie bringt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugen | allein durch ihre Läufe |
| [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | ergänzt | nennt `SEC-133` und `SEC-134` |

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
| B10 | `update` eines Attributs, ein nicht genanntes gespeichertes ist ungültig, lesbar und verborgen; dazu ein ungültiger genannter Wert | `SCHEMA_VALIDATION_FAILED`; Text nennt allein genannte Attribute, nie einen Wert | Unit, E2E | Text nennt jeden Befund |
| B11 | `validate` ohne `objectId` | Hinweis falsch, keine Frage nach `SPEC-456` Nr. 6 e) (1) | Unit | Hinweis wahr bei neuem Objekt |
| B12 | `validate` mit ungültigem Wert für ein verborgenes Attribut | Befund steht in der Antwort | Unit, E2E | Filter trifft auch genannte Attribute |

### Zellen: Vertrag und Anleitung

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | `OCP-SC-08`: Quelle anderen Typs und fehlende Quelle | je `OBJECT_NOT_FOUND` an Double und Kern | Contract | Double antwortet `RELATION_INVALID` |
| V2 | `OQP-SC-06`: Ende anderen Typs; nicht deklarierte Art bei lesbarem Ende | leere Seite; `ACCESS_DENIED` | Contract | Double fragt den gefundenen Typ |
| V3 | `BLR-SC-07`, `BLR-SC-08`: `validate` mit eingeschränktem Leserecht, beide Stände aus B1 | gleiche Antwort, Hinweis wahr | Contract | Hinweis stets falsch; Befund am verborgenen Attribut |
| V4 | Anleitung zu `validate` und `evaluate` | nennt Hinweis, Bedeutung von `valid`, Mindest- und Höchstzahl, das mögliche Scheitern beim Schreiben und dass der Fehlertext allein genannte Attribute führt | Review | — |

### Geschlossene Mengen gegen den Bestand

**Aufrufe von `typeOf` und Entscheidungen am gefundenen Typ:** `createRelation` und `listRelations` ändern sich.
`get`, `update`, `delete`, `getRelation`, `deleteRelation`, die Ziele von Relationen und die Gleichheitsauswahl suchen
schon mit dem genannten Typ. `ProcessInstanceQueries.canRead` antwortet für fehlend und verborgen gleich.
`ProcessEventStep`, `ArchivedObjectDeletion`, `ReplaySubjectBinding`, `Basiskomposition` und
`ObjectProcessRelationCommands` geben ihr Ergebnis keinem Aufrufer.

**Aussagen über den gespeicherten Bestand bei einer Prüfung:** Attributbefunde und Kardinalität in `validate` (B1 bis
B8), dieselben in `evaluate` (B6, B7, B9), Fehlertext von `update` (B10), Code von `update`, `createRelation` und
`deleteRelation` (`SPEC-383` Nr. 4 f)), betroffene Objekte und Regelpfade (schon `SPEC-456` Nr. 3 b), Nr. 6 a) und d)),
Vorschau nach `SPEC-994` Nr. 4 (verlangt alle Leserechte), eigener Vorteil (Abweisung verlangt das Lastenheft).

**Kennungen:** `SEC-133` und `SEC-134` stehen in der Tabelle von `SPEC-057`, der Aufzählung je Komposition, der
Nachverfolgung zur Berechtigungsisolation (`SEC-133` auch zu Governance) und bei THR-048. Neue Fehlercodes, Aktionen und
Audit-Ereignisse gibt es nicht. Die ADR-Nummer 0245 ist auf dem Zweig `a-check-bewertung` vergeben.

### Historie-Zeile der Spezifikation

Sie kommt mit der Annahme, mit deren Datum:

> Genannter Typ und Befunde am lesbaren Bestand: Ein Objekt gilt allein unter dem genannten oder von der Relationsart
> verlangten Typ als vorhanden, und bei einer nicht deklarierten Relationsart entscheidet immer die Typebene (SPEC-126,
> SPEC-383 Nr. 4 b), SPEC-440 Nr. 2 b) und Nr. 4 c)); `validate` nennt Befunde am gespeicherten Stand nur mit Leserecht
> und trägt `restrictedToReadable`, `evaluate` scheitert nicht mehr an nicht genannten Werten (SPEC-456); was die
> Schemaprüfung eines ändernden Aufrufs zeigt, steht in SPEC-383 Nr. 4 f) und THR-048; neu SEC-133 und SEC-134

### Reihenfolge

T1 bis T6 mit V1 und V2, dann das Feld und B1 bis B12 mit V3, dann E2E, zuletzt V4 und die Sensorangaben; je Teil ein
Commit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):

- Der Nutzer hat die vorgeschlagene ADR (Kopf) und die Texte der Spezifikation angenommen; zuvor hat ein Review beide
  gemeinsam gelesen.
- [slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) liegt auf `main`, und der
  Zweig enthält diesen Stand.
- Die Koordination hat `ObjectComponent.kt` und die Doubles der Objektbefehle übergeben.

**Reihenfolge zu laufenden Slices**, geprüft an ihren Zweigen (`24a8f809b`, `67f5ff9c2`, `d29777db9`):

- **slice-776 zuerst.** Er ändert `ObjectComponent.kt`, auch am Anfang von `createRelation`, sowie
  `MemoryObjectCommands.kt` und `ObjectWorld.kt`, und er ist in der Verifikation. `ObjectListings.kt`,
  `RuntimeChange.kt` und die übrigen Laufzeitdateien ändert er nicht.
- **Dann dieser Slice, dann Teil B von**
  [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md). Gemeinsam sind
  `ObjectComponent.kt` (`createRelation`) und `EngineObjectWriter.kt`. Teil B wartet ohnehin auf slice-776, und dieser
  Slice schließt eine Lücke im veröffentlichten Stand.
- **[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) daneben.** Er ändert in
  `blf-engine` `ActiveCalculationInputs.kt` und `RecalculationRunner.kt`. Gemeinsam ist allein
  `tools/repo/ports/signaturstand.txt`; wer später integriert, schreibt ihn neu.

**Ort des Anspruchs.** Der Zweig bleibt bis zur Übernahme lokal, weil das Repo öffentlich ist und die Lücken auf `main`
offen sind. Roadmap und Wellenplan nennen den Slice allein auf dem Zweig; den Anspruch gibt die Koordination den
laufenden Slices bekannt. Mit dem gemeinsamen Push endet die Abweichung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Diff ist nicht mehr in einem Review lesbar. Geteilt wird auf demselben lokalen Zweig nach
  den beiden ersten Liefer-Punkten.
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
  damit niemand den Hinweis vergisst; die Hinweise zur Version nennen es. **Ausgang:** bei Closure.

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
