# Slice slice-528: Objektbefehle eines Prozesses anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** [SPEC-401](../../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 1, 3, 4
· [SPEC-457](../../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) Nr. 1,
3, 5 · [SPEC-460](../../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen) ·
[SPEC-462](../../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 4 · [SPEC-440](../../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 c), d), g) ·
[SPEC-253](../../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) ·
[SPEC-085](../../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog) E2E-055

**Verantwortlich:** Claude (Implementer), Zweig slice-528

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess führt `CREATE_OBJECT` und `UPDATE_OBJECT` aus SPEC-401 Nr. 1 über die Objektkomponente aus, mit
`properties` nach SPEC-401 Nr. 1 e).
SPEC-401 Nr. 3 b) sagt, die Objektkomponente stelle „die Objekt- und Relationsbefehle“; nach
[slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) sind die
Relationsbefehle gebunden, die Objektbefehle nicht, und ein Regelpaket mit ihnen weist schon das Lesen ab
(`RulePackage.commandStep`).
[`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) nennt
beide Befehle als verfügbar; der Slice macht diese Zusage wahr.

Herkunft: [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) §1 und §6
(Rückführung „zu groß“ beim Abgleich vor dem Code). Der dortige Eintrag in §6 beschreibt die offene Frage mit den
Teilen a) bis e) und nennt diesen Slice als Träger; die DoD unten übernimmt sie Punkt für Punkt.

Mitgenommen aus dem Review: Auch der Relationshandler aus slice-380 reicht die Abweisungen seines Ports beim Schreiben
(`RELATION_INVALID` beim Einfügen, `OBJECT_VERSION_CONFLICT` beim Entfernen) als `CommandRejected` ohne Ereignis
(SPEC-401 Nr. 3 e), SPEC-123 e)). `AssignmentGate` schreibt nicht über Objekt- oder
Relationsport; an ihm ändert sich allein der Typ der Felder (§3, Gruppe der Nutzer), nicht die Abweisungen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objektbefehle aus einer Activity (`ProcessCommands`) —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) bindet den Weg der Activity. Die
  Übergabeform nach b) gilt auch für Activities, damit slice-297 sie nicht neu erfindet; gebaut und belegt wird hier
  allein `APPLY_COMMAND`.
- Standwahl über Kandidaten (`ProcessCandidateCommandHandler`, SPEC-401 Nr. 4) —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md) baut sie; die Positions- und Wegbelege einer
  Prozessschreibung und ihre Aufnahme in die Ereignisgrundlage baut
  [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md), der die Antwort zu d) als Eingang nimmt und
  erst nach diesem Slice startet. Nach d) ist jedes Attribut ein eigenes Feld; dieser Slice deklariert
  `fieldDependencies` danach. Liegt slice-543 noch nicht in `done/`, nutzt der Kern `execute`; sonst stellen
  die Handler `prepare` und `apply` nach SPEC-401 Nr. 3 b) wie die Relationsbefehle, und ein späterer Befehl derselben
  Instanz nach einer eigenen Schreibung am auslösenden Objekt endet bis slice-545 nach SPEC-401 Nr. 4 g).
- Pseudonymisierte Attribute produktiv schreiben —
  [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) baut den Writer. Hier liegt nur der
  Fall nach c) am Port-Double: ein pseudonymisiertes Attribut ist zulässig und nie `NO_EFFECT`.
- Operationen der Regelsprache auf Datum, Zeit und Sammlungen —
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md), der den Gegenstand von
  [slice-309](../done/slice-309-datums-regelausdruecke-anbinden.md) übernommen hat. Dieser Slice führt die Werttypen
  nach b) durch
  Deklaration, Übergabe und Schreiben, nicht ihre Operatoren.
- Validierungsregeln am Objektpfad — [slice-302](../open/slice-302-validierungsregeln-am-objektpfad-anbinden.md); der
  Objektbefehl geht durch den Objektpfad, den slice-302 erweitert, und hängt nicht von ihm ab.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) (Träger und Einrichtung) und
  [slice-566](../open/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
  (Lesungen des Schritts), wie bei den Relationsbefehlen. slice-566 trägt auch die Vereinigung der Stände, die ein
  Objektbefehl vor der Wirkung prüft (`$id` des Zielobjekts, SPEC-402 Nr. 7 f)), mit den Urhebern der Wirkung; bis
  dahin tragen Objektereignis und Audit die `causes` der Instanz nach SPEC-402 Nr. 7 e).
- Formaler Bericht zu E2E-055 im E2E-Katalog —
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) schneidet die formalen
  Nachweise der Prozessfälle zu. E2E-055 nennt nach e) `title` unter `properties`; dieser Slice belegt die Abweisung
  `OBJECT_NOT_FOUND` in `make test`.
- Änderungen am Lastenheft — der Slice baut gegen festgelegte Stellen; braucht der Bau eine neue Zusage, geht sie als
  Change Request nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) und der Slice nach `open/` (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

**Festgelegt vor dem Code**
([slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, 2026-12-18; die
verworfenen Alternativen stehen dort) zu den fünf Fragen aus §6 von
[slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md):

- a) SPEC-401 Nr. 1 e): Der Handler deklariert in `fields` allein `typeId` und, bei `UPDATE_OBJECT`, `objectId`;
  `properties` ist Teil der Form der beiden Befehlsarten, Pflicht und mit mindestens einem Attribut (sonst
  `PROCESS_DEFINITION_INVALID` bei der Übergabe). `blf-catalog` prüft es mit `blf-rules` gegen den Snapshot, den die
  Typprüfung schon liest (kein neuer Schemazugriff, keine ADR); Schemawechsel nach SPEC-463 Nr. 5
  (`RULE_SNAPSHOT_UNAVAILABLE`).
- b) Übergabeform: `properties.<attributeId>` als eigenes Feld in `StepInputs.values` und `ProcessCommand.fields`
  (SPEC-401 Nr. 1 e) (4)). Werttypen (festgelegt 2026-12-19, slice-558 §3 F25): SPEC-401 Nr. 1 e) (5); der Wert ist
  ein `ObjectValue` in der Form nach SPEC-001 für den Datentyp des Attributs, `StepInputs.values` und
  `ProcessCommand.fields` sind `Map<name, ObjectValue>`, `TypedValue.Integer` für `DECIMAL` gilt als derselbe
  Zahlenwert, `FieldDeclaration` und `AttributeType` bleiben. Fälle: ein `PseudonymizedValue` aus `StepInputs` an
  `UPDATE_OBJECT` eines anderen Attributs und ein `UndeterminedValue` sind abgewiesen, rot unter „als Wert annehmen“;
  `TypedValue.Integer(2)` für ein `DECIMAL` ist gegen einen gespeicherten `2.0` `NO_EFFECT`, rot unter „`Integer` für
  `DECIMAL` abweisen“.
- c) SPEC-401 Nr. 1 e) (1) bis (3): kein Entfernen, fehlender Wert `EVALUATION_ERROR`; berechnetes Attribut
  `PROCESS_DEFINITION_INVALID`; pseudonymisiert zulässig und nie `NO_EFFECT`; `expectedVersion` unter der
  Objektsperre, `schemaVersion` des Snapshots; Wertgleichheit des Typs.
- d) SPEC-401 Nr. 1 e) (4): jedes Attribut ein eigenes Feld, auch in `fieldDependencies`.
- e) E2E-055 nennt `title` unter `properties`; SPEC-462 Nr. 4 bleibt.

### Liefer-Punkte

- [ ] **Handler und Fälle in `make test`.** Die Objektkomponente stellt Handler für `CREATE_OBJECT` und `UPDATE_OBJECT`
      (SPEC-401 Nr. 1, Nr. 3 b)) in einer eigenen Klasse neben `ObjectProcessRelationCommands`; `ObjectComponent` gibt
      nur weiter (§6, Grenze `LargeClass`). Die Referenzkomposition bindet sie, ein Regelpaket mit beiden Befehlen
      wird gelesen, geprüft und aktiviert, und eines mit einem Attribut, das `typeId` nicht hat oder dessen Typ nicht
      passt, wird mit `PROCESS_DEFINITION_INVALID` abgewiesen. Die Fälle folgen aus der Matrix in §3: je Befehl
      Wirkung, `NO_EFFECT` nach der Tabelle in SPEC-401 Nr. 1 je Werttyp mit zwei zulässigen Kodierungen desselben
      Werts (`AGENTS.md` §3.9), verwalteter Typ (`MANAGED_TYPE_WRITE_REJECTED`), `objectId` nicht zu `typeId`
      (`OBJECT_NOT_FOUND`), fehlender Wert (`EVALUATION_ERROR` ohne Wirkung), fehlendes oder leeres `properties`
      (`PROCESS_DEFINITION_INVALID`), die Fälle zu c); dazu
      die Prüfung nach SPEC-401 Nr. 2 mit den Urhebern der Instanz: Begünstigter ist die Person eines auslösenden
      Urhebers (`OWN_ADVANTAGE_REJECTED`, Instanz nach `FAILED` ohne Wiederholung, Audit `REJECTED`, kein Objekt
      bzw. keine Änderung) oder eine andere Person (Wirkung, Audit `EXECUTED`).
- [ ] **Durchstich.** Ein Fall in `make e2e-embedded` hält
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ für
      einen Prozess, der mit `UPDATE_OBJECT` ein rechtewirksames Attribut ändert: zugunsten einer anderen Person wirkt
      er, zugunsten der auslösenden wird er abgewiesen und auditiert. Ein zweiter Schritt legt mit `CREATE_OBJECT` ein
      Objekt an, das danach in PostgreSQL steht. Der Fall nutzt den Aufbau von `MutationRightsBackgroundPostgresTest`
      ohne eigene Datenbank, und §3 nennt seine Dauer mit Stand. Übernommen aus
      [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md): Die Fallback-Probe nach SPEC-401
      Nr. 4 h) (Satz zur Fallback-Probe, Form mit Objektbefehl) mit `UPDATE_OBJECT` zeigt, dass der Commit
      bei den Tresorreferenzen der alleinigen Ausführung von O entspricht; die Probe schreibt ein pseudonymisiertes
      Attribut, das nach SPEC-401 Nr. 1 e) (2) zulässig ist.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit je Befehl und
      je Werttyp den Zustandsraum aus dem Wortlaut der entschiedenen Stellen (Stände je Feld und Attribut, Paare, wo
      die Spezifikation eine Rangfolge setzt) und jeden Satz dieser Stellen mit Fall, Probe mit Träger oder Ausnahme
      mit Grund.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) beschreibt
      `properties` nach SPEC-401 Nr. 1 e), das Beispiel `UPDATE_OBJECT` dort wird gelesen und aktiviert (Fall in
      `make test`), und `harness/sensors/durchstich.md` §Grenze nennt die Objektbefehle als gebunden.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (mit der Referenzkomposition und dem Durchstich
      ist das erwartet), fährt die Closure jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target
      Exit und Commit ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (`blf-api`, Signaturstand nach
      [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Reihenfolge: erst Matrix und Satztabelle hier gegen die festgelegten Stellen, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (SPEC-401 Nr. 1 e), SPEC-401 Nr. 3 e), SPEC-457 Nr. 1 und 5, SPEC-463 Nr. 5, E2E-055) | read | Constraint; der Slice ändert sie nicht, SPEC-401 Nr. 4 h) schärft der Architect auf diesem Zweig |
| `blf/ports/blf-api/…/Process.kt`, `ProcessCandidates.kt` | update | `StepInputs.values` und die Felder von `execute` und `prepare` als `Map<name, ObjectValue>` (b), SPEC-401 Nr. 1 e) (5)); `FieldDeclaration`, `AttributeType` und `TypedValue` bleiben |
| Nutzer der Felder eines Befehls (Gruppe, ein Grund): `blf-process` `ProcessCommandStep.kt`, `ProcessStandwahl.kt` samt `ProcessCommandStepTest.kt`, `ProcessKernelFixture.kt`, `StandwahlFixture.kt`; `blf-api` `CauseSetTest.kt`; `blf-testing` `ProcessWorld.kt` (Test-Task); `iam/application/open-iam-access` `AssignmentGate.kt` | update | Typ der Felder folgt b); die bestehenden Felder bleiben `TypedValue`, das als `ObjectValue` gilt, kein Verhalten ändert sich |
| `blf/core/blf-engine/…/ObjectProcessRelationCommands.kt` samt `ObjectProcessRelationCommandsTest.kt` | update | Typ der Felder folgt b); Vorbereiten und Schreiben laufen durch dieselbe Übersetzung der Abweisungen, `RELATION_INVALID`, `UNIQUENESS_VIOLATED` und `OBJECT_VERSION_CONFLICT` des Ports werden `CommandRejected` ohne Ereignis (H23 bis H25) |
| `blf/core/blf-engine/…/ObjectRelationWriter.kt` | update | `apply` übersetzt neben `RELATION_INVALID` auch `UNIQUENESS_VIOLATED` aus `RelationStore.insert` (SPEC-401 Nr. 3 e), SPEC-441 Nr. 4 c)); der Objektport nennt den Code für `create` und `update` schon (SPEC-440 Nr. 3); kein bestehender Vertragsfall des Ports belegte ihn aus `RelationStore.insert`, der neue `ObjectRelationUniquenessTest.kt` trägt den Fall (H26) |
| `blf/core/blf-engine/…/ProcessStepEvaluation.kt` samt `blf-testing` `ProcessStepEvaluationTest.kt` (Test-Task) | update | gibt einem Feld `properties.<attributeId>` jeden Wert, jedem anderen Feld allein ein `TypedValue` ohne unbestimmten oder pseudonymisierten Wert, sonst `EVALUATION_ERROR` (SPEC-401 Nr. 1 e) (5), SPEC-462 Nr. 4) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand nach geänderter `blf-api` (`make port-signaturen-schreiben`) |
| `blf/domain/blf-model/…/RulePackage.kt` | update | `commandStep` liest `CREATE_OBJECT` und `UPDATE_OBJECT` |
| `blf/core/blf-rules/…/RuleChecker.kt` | update | Übergabeprüfung von `properties` gegen Attribute und Typen von `typeId` (SPEC-401 Nr. 1 a)) |
| `blf/core/blf-catalog/…/RulePackageCatalog.kt` | read | prüft bei Aktivierung schon mit `blf-rules` gegen die Snapshots aus `schemaRefs` (SPEC-401 Nr. 1 e)); U13 belegt es |
| `blf/core/blf-engine/…/ObjectProcessObjectCommands.kt` | neu | Handler `CREATE_OBJECT` und `UPDATE_OBJECT` mit der Prüfung nach SPEC-401 Nr. 2, Muster `ObjectProcessRelationCommands` |
| `blf/core/blf-engine/…/ObjectComponent.kt` | update | allein Weitergabe an die neue Klasse (Grenze `LargeClass`, §6) |
| `blf/core/blf-engine/…/ObjectProcessCommands.kt` samt `ObjectProcessRelationCommandsTest.kt` | neu | hält Relations- und Objektbefehle; `ObjectComponent` führt eine Eigenschaft statt zweier und bleibt unter `LargeClass` |
| `blf/core/blf-engine/…/ProcessCommandChecks.kt` | neu | Prüfungen, die Relations- und Objektbefehle teilen (auslösende Urheber, aktives Modell, Ziel einer auditierten Abweisung, Ereignisse), aus `ObjectProcessRelationCommands.kt` herausgelöst |
| `blf/core/blf-engine/…/EngineObjectWriter.kt` | update | ein pseudonymisiertes Attribut eines Prozessbefehls ist stets eine Änderung (SPEC-401 Nr. 1 e) (2)) |
| `blf/core/blf-process/…/ProcessKernel.kt` | update | Übergabe der Werte in `StepInputs` nach b), Rechtezähler für den Objektbefehl |
| `referenzanwendung/…/komposition/Basiskomposition.kt` | update | bindet die Handler |
| `referenzanwendung/src/test/…/ProzessBefehleKompositionTest.kt`, `blf/core/blf-engine/src/test/…/InMemory.kt` | update | K2; Aktivierung im Double mit Deklarationen für U12 |
| `blf/core/blf-engine/src/test/…/ObjectProcessObjectCommandsTest.kt` | neu | Fälle aus der Matrix, Liefer-Punkt „Handler und Fälle“ ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) |
| `blf/core/blf-rules/src/test/…/ObjectCommandCheckTest.kt` (neu), `blf/core/blf-catalog/src/test/…/RulePackageCatalogTest.kt`, `blf/testing/blf-testing/src/test/…/RuleActivationRejectionTest.kt`, `blf/core/blf-process/src/test/…/ProcessKernelTest.kt` | update | Übergabe, Aktivierung und Abweisung mit `PROCESS_DEFINITION_INVALID`, Werte in `StepInputs` |
| `referenzanwendung/src/durchstich/…/MutationRightsBackgroundPostgresTest.kt` samt Fixture und Modell | update | Liefer-Punkt „Durchstich“ |
| `referenzanwendung/src/durchstich/…/ProzessStandwahlPostgresTest.kt`, `ObjektFallbackFixture.kt` | update, neu | Fallback-Probe mit `UPDATE_OBJECT` (Liefer-Punkt „Durchstich“) |
| `docs/user/regelpakete.md`, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Nutzerdoku, Grenze des Durchstichs, Matrix; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

Die Gruppe der Nutzer ist beim Start (2026-12-19, `main` f19065cf5) gemessen, dazu `ProcessStandwahl.kt` (reicht die
Felder weiter), mit

```bash
git grep -lE 'Process(Candidate)?CommandHandler|PreparedProcessCommand|StepInputs|ProcessCommandContext' -- '*.kt'
```

Neue Varianten von `TypedValue` oder `AttributeType` verlangt b) nicht; kein erschöpfendes `when` über diese Typen ist
berührt.

### Matrix der Stände

Gelesen wurden SPEC-401 Nr. 1 a), e) (1) bis (5), Nr. 2, Nr. 3 b), e), Nr. 4 d), SPEC-457 Nr. 1, 3, 5, SPEC-460 Nr. 5,
SPEC-461 Nr. 2, SPEC-462 Nr. 1 a), Nr. 4, SPEC-463 Nr. 1 b), Nr. 2, Nr. 5, SPEC-440 Nr. 2 c), d), g), SPEC-123 e),
SPEC-001 und SPEC-402 Nr. 8. Zeilen U gelten für Lesen und Typprüfung eines Pakets (Übergabe, Aktivierung, Laden),
Zeilen A für die Auswertung eines Schritts, Zeilen H für den Handler je Befehl (C `CREATE_OBJECT`, U `UPDATE_OBJECT`),
Zeilen K für Kern und Komposition. „Audit“ heißt ein Ereignis der Aktion (`OBJECT_CREATE` bzw. `OBJECT_UPDATE`) mit
`REJECTED` und dem Code, Handelnder `system`/`process`.

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| U1 | `properties` fehlt, C und U | `PROCESS_DEFINITION_INVALID` | SPEC-401 Nr. 1 e) |
| U2 | `properties` leer, C und U | `PROCESS_DEFINITION_INVALID` | SPEC-401 Nr. 1 e) |
| U3 | `properties` an einem anderen Befehl | `PROCESS_DEFINITION_INVALID` | SPEC-462 Nr. 4 („genau die Felder“) |
| U4 | Attribut nicht am Typ `typeId` | `PROCESS_DEFINITION_INVALID` | SPEC-401 Nr. 1 a), e) |
| U5 | Attribut berechnet | `PROCESS_DEFINITION_INVALID` | SPEC-401 Nr. 1 e), e) (3) |
| U6 | Typ des Ausdrucks passt nicht (`TEXT` an `INTEGER`) | `PROCESS_DEFINITION_INVALID` | SPEC-401 Nr. 1 e), SPEC-461 Nr. 2 |
| U7 | `INTEGER`-Ausdruck an `DECIMAL`; `DECIMAL`, `UUID`, `BOOLEAN` je an ihrem Typ; `LIST<TEXT>` aus einem gelesenen Attribut | zulässig | SPEC-461 Nr. 2, SPEC-460 Nr. 5 |
| U8 | `typeId` kein Literal `TEXT` | `PROCESS_DEFINITION_INVALID` | SPEC-462 Nr. 4, SPEC-401 Nr. 1 e) |
| U9 | `typeId` nicht in `schemaRefs`; in `schemaRefs`, aber nicht registriert | `PROCESS_DEFINITION_INVALID`; `RULE_PACKAGE_REJECTED` am Paket vor der Prozessprüfung | SPEC-401 Nr. 1 e), SPEC-463 Nr. 1 b) |
| U10 | pseudonymisiertes Attribut | zulässig | SPEC-401 Nr. 1 e) (2) |
| U11 | Deklaration der Handler | `fields` allein `typeId` bzw. `typeId`, `objectId`; `candidate` | SPEC-401 Nr. 1 e), Nr. 3 b) |
| U12 | Snapshot ohne das Attribut nach der Aktivierung | Laden `RULE_SNAPSHOT_UNAVAILABLE` | SPEC-463 Nr. 5 |
| U13 | Beispiel `UPDATE_OBJECT` aus der Nutzerdoku | gelesen und aktiviert | DoD |
| A1 | Auswertung `APPLY_COMMAND` | je Attribut `properties.<attributeId>` in `values`, `DECIMAL` als `ObjectValue.Decimal` | SPEC-401 Nr. 1 e) (4), (5), SPEC-457 Nr. 1 |
| A2 | Kandidatenauswertung | `fieldDependencies` je `properties.<attributeId>` | SPEC-401 Nr. 1 e) (4), SPEC-457 Nr. 5 |
| A3 | Wert eines Attributs fehlt | `EVALUATION_ERROR` | SPEC-401 Nr. 1 e) (1), SPEC-462 Nr. 4 |
| A4 | Feld außerhalb von `properties` (`roleId`) unbestimmt, pseudonymisiert oder in Listenform; gespeichertes Objekt und Kandidat | `EVALUATION_ERROR`; derselbe Wert in `properties.<attributeId>` bleibt unverändert | SPEC-401 Nr. 1 e) (5), SPEC-462 Nr. 4, SPEC-457 Nr. 5 |
| H1 | C wirkt | Objekt Version 1 mit `schemaVersion` des Snapshots, `ObjectChanged.v2` `CREATED`, Audit `EXECUTED`, Ergebnis `APPLIED` mit Kennung | SPEC-401 Nr. 1, e) (3) |
| H2 | U wirkt | Version + 1, nicht genannte Attribute bleiben, `UPDATED`, `EXECUTED`, Ergebnis mit `objectId` | SPEC-401 Nr. 1, SPEC-440 Nr. 2 c) |
| H3 | U, Werte gleich den gespeicherten | `NO_EFFECT` ohne Version, Ereignis und Audit | SPEC-401 Nr. 1, SPEC-440 Nr. 2 d) |
| H4 | je Werttyp `TEXT`, `INTEGER`, `DECIMAL`, `BOOLEAN`, `DATE`, `DATETIME`, `UUID`, `ENUM`, `LIST<TEXT>`, `LIST<INTEGER>`, `LIST<DECIMAL>` | U mit gleichem Wert `NO_EFFECT`, mit anderem Wirkung; zwei Kodierungen desselben Werts: `DECIMAL` `2.0`/`2.00`, `TypedValue.Integer(2)`/`2.0`, `LIST<DECIMAL>` `[1.0]`/`[1.00]` | SPEC-401 Nr. 1 e) (3), (5), `AGENTS.md` §3.9 |
| H5 | unzulässige Form: `Text` mit Großbuchstaben an `UUID`, `Text("2")` an `INTEGER`, `Text` an `DATE`, `ENUM` außerhalb der Werteliste, `IntegerList` an `LIST<DECIMAL>` | `SCHEMA_VALIDATION_FAILED` ohne Wirkung und ohne Audit | SPEC-401 Nr. 1 e) (5), Nr. 3 e) |
| H6 | `PseudonymizedValue` an ein anderes Attribut, `UndeterminedValue` | `SCHEMA_VALIDATION_FAILED` ohne Wirkung | SPEC-401 Nr. 1 e) (5) |
| H7 | U nennt ein pseudonymisiertes Attribut mit gleichem Wert | `APPLIED`, neue Version mit gespeicherter Form, nie `NO_EFFECT` | SPEC-401 Nr. 1 e) (2), SPEC-440 Nr. 2 d) |
| H8 | U nennt ein pseudonymisiertes Attribut mit neuem Wert | `CommandRejected` `PSEUDONYMIZATION_UNAVAILABLE` ohne Ereignis und ohne Wirkung (Writer: slice-317) | SPEC-401 Nr. 1 e) (2), Nr. 3 e) |
| H21 | Wert eines eindeutigen Attributs ist an einem anderen Objekt vergeben, C und U | `CommandRejected` `UNIQUENESS_VIOLATED` ohne Ereignis und ohne Wirkung; am Objekt, das ihn trägt, wirkt U | SPEC-401 Nr. 3 e), SPEC-440 Nr. 3 |
| H22 | U, der Objektspeicher meldet beim Schreiben einen Versionskonflikt (Double; unter der Sperre real nicht) | `CommandRejected` `OBJECT_VERSION_CONFLICT` ohne Ereignis und ohne Wirkung | SPEC-401 Nr. 3 e), SPEC-440 Nr. 3, SPEC-123 e) |
| H23 | `CREATE_RELATION` und `REPLACE_RELATION` ohne bisherige Relation, der Relationsspeicher meldet beim Einfügen eine Verletzung (Double) | `CommandRejected` `RELATION_INVALID` ohne Ereignis und ohne Wirkung | SPEC-401 Nr. 3 e), SPEC-440 Nr. 3, SPEC-123 e) |
| H24 | `DELETE_RELATION`, der Relationsspeicher meldet beim Entfernen einen Versionskonflikt (Double) | `CommandRejected` `OBJECT_VERSION_CONFLICT` ohne Ereignis, die Relation bleibt | SPEC-401 Nr. 3 e), SPEC-440 Nr. 3, SPEC-123 e) |
| H25 | `CREATE_RELATION`, der Relationsspeicher meldet beim Einfügen `UNIQUENESS_VIOLATED` (dieselbe `relationId`, Double) | `CommandRejected` `UNIQUENESS_VIOLATED` ohne Ereignis und ohne Wirkung | SPEC-401 Nr. 3 e), SPEC-441 Nr. 4 c), SPEC-123 e) |
| H26 | Portweg: `createRelation`, `update` mit hinzugefügter und `create` mit eingebetteter Relation, der Relationsspeicher meldet beim Einfügen `UNIQUENESS_VIOLATED` (Double) | Fehlercode `UNIQUENESS_VIOLATED` des Objektports; Relationen, Objekte, Outbox und Befehlsaufzeichnung unverändert | SPEC-440 Nr. 3, SPEC-441 Nr. 4 c) |
| H9 | verwalteter Typ, C und U | `MANAGED_TYPE_WRITE_REJECTED` mit Audit, ohne Wirkung | SPEC-401 Nr. 2, SPEC-123 e) |
| H10 | U, `objectId` fehlt oder gehört zu einem anderen Typ | `OBJECT_NOT_FOUND` mit Audit | SPEC-401 Nr. 1 a), SPEC-123 e) |
| H11 | unbekannter `typeId`; unbekanntes oder berechnetes Attribut | `SCHEMA_VALIDATION_FAILED` mit Audit | SPEC-401 Nr. 1 e), SPEC-123 e) |
| H12 | Feld außer `typeId`, `objectId` (allein U) und `properties.*`; kein `properties.*`; `typeId` außerhalb der Form | `SCHEMA_VALIDATION_FAILED` ohne Audit, nie `NO_EFFECT` | SPEC-401 Nr. 1 e) |
| H13 | U, Version unter der Sperre | `expectedVersion` ist die gesperrte Version | SPEC-401 Nr. 1 e) (3) |
| H14 | Begünstigter ist die Person eines auslösenden Urhebers, C und U | `OWN_ADVANTAGE_REJECTED` mit Audit, kein Objekt bzw. keine Änderung | SPEC-401 Nr. 2, Nr. 3 e) |
| H15 | Begünstigter ist eine andere Person | Wirkung, Audit `EXECUTED` | SPEC-401 Nr. 2 |
| H16 | Prüfung auf Vorteile bei U ohne Änderung | die Prüfung läuft vor `NO_EFFECT` | SPEC-401 Nr. 4 d) |
| H17 | Urheber `unknown` | `CAUSES_MISSING` mit Audit, wie bei den Relationsbefehlen | SPEC-402 Nr. 8 |
| H18 | `MutationGuard` weist ab | Code des Guards mit Audit | SPEC-401 Nr. 2 |
| H19 | aktives Modell ohne gebundene Prüfung | `POLICY_UNAVAILABLE` bei einer Änderung; U ohne Änderung bleibt `NO_EFFECT` | SPEC-401 Nr. 2, SPEC-386 Nr. 5, Nr. 4 |
| H20 | `prepare` und `apply` | `prepare` schreibt nichts, `apply` schreibt; `execute` ist beides | SPEC-401 Nr. 3 b) |
| K1 | Sperrwahl des Rechtezählers | `ADVANCE` bei gezähltem Attribut, sonst `SHARED`, fremde Befehlsart ohne Angabe | SPEC-386 Nr. 6 |
| K2 | Komposition | beide Handler gebunden, Deklaration im Kern und in `PROZESS_DEKLARATIONEN` | SPEC-401 Nr. 3 b) |
| K3 | Kern reicht `ObjectValue` an den Handler | `DECIMAL` erreicht den Handler unverändert | SPEC-457 Nr. 1 |
| K4 | `OWN_ADVANTAGE_REJECTED` am Kern | Instanz `FAILED` ohne Wiederholung | SPEC-401 Nr. 3 e) (3) |

`DATE`, `DATETIME` und `ENUM` erreicht ein Ausdruck der gelesenen Teilmenge nicht, Listen allein über ein gelesenes
Attribut (U7); H4 und H5 belegen alle Werttypen am Handler,
die Operatoren trägt [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md).

### Sätze ohne Fall in diesem Slice

| Satz | Ausgang |
|---|---|
| SPEC-401 Nr. 1 e) Prüfung eines Objektbefehls aus einer Activity | Träger [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md); der Handler prüft dieselben Felder (H5, H6, H11, H12) |
| SPEC-401 Nr. 1 e) (4) Position nach Nr. 4 | Träger [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md) |
| SPEC-440 Nr. 2 d) Gleichheitsformen neu bilden, neuer Wert eines pseudonymisierten Attributs | Träger [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) |
| SPEC-401 Nr. 2 Frage an den Port nach SPEC-382 Nr. 5 f), Prüfung nach SPEC-404 | wie bei den Relationsbefehlen nicht gebaut; Träger die Zeile `wave-005-iam` der [Roadmap](roadmap.md), wie in [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) §3 |
| E2E-055 formaler Bericht | Träger [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) |

Das Beispiel der Nutzerdoku steht wortgleich im Fall zu U13; die Gleichheit hält das Review, kein Gate.

Durchstich: zwei Fälle in `MutationRightsBackgroundPostgresTest` (`UPDATE_OBJECT` zugunsten einer anderen Person mit
folgendem `CREATE_OBJECT`, `UPDATE_OBJECT` zugunsten der auslösenden Person). Der Implementer-Lauf übersetzt sie, fährt
sie nicht; ihre Dauer misst die Closure mit `make e2e-embedded`.

### Durchstich mit Objektbefehlen, Schritt für Schritt

Beide Fälle in `MutationRightsBackgroundPostgresTest` messen den Zuwachs gegen den Bestand nach dem Aufbau (`name` je
Objekt des Prüftyps `rights_probe`, Audits `OBJECT_UPDATE` und `OBJECT_CREATE`), nicht den ganzen Mandanten. Die Uhr
der Komposition steht fest; die Reihenfolge der Audits bei gleicher Uhrzeit ist offen, also vergleichen die Fälle den
Zuwachs als Multimenge. Aufbau (`MutationRightsFixture`):

| Schritt | Zustand danach | Stelle |
|---|---|---|
| `seed()` | über den Objektport fünf Objekte: Identitäten des Handelnden (`own`), `other`, `employee`, `service` mit `x_department` `gesperrt`, dazu `resource` vom Prüftyp mit `name` `vorher`; fünfmal `OBJECT_CREATE` `EXECUTED`, kein `OBJECT_UPDATE` | SPEC-123 e) |
| `prepareObjectBackground(linked)` | Rolle `team` (Berechtigung des Modells) aktiv für `own` und `other`, Principal von `other`; Prüfobjekt P am Port vorbei mit `name` `vorher` und `LINK` auf `linked`, ohne Audit; Modell mit Bedingung auf `name`, Paket `background-object` aktiv | — |
| Bestand vorher | `name`: `resource` und P je `vorher`; `OBJECT_UPDATE` leer; `OBJECT_CREATE` fünfmal `EXECUTED` | — |

Fall `other` (`linked` = `other`):

| Schritt | Zustand danach | Stelle |
|---|---|---|
| Handelnder setzt `other.x_department = berichte` | `OBJECT_UPDATE` 1; Instanz 1 liest `x_display_name` ohne Wert, `in_team` falsch, `COMPLETED` | SPEC-462 Nr. 2 |
| Neuberechnung | `other.x_display_name = berichte`, Rückschreiben `OBJECT_UPDATE` 2; Instanz 2 mit dem Handelnden als Urheber | SPEC-402 Nr. 7 c) (2) |
| Instanz 2 `UPDATE_OBJECT` P | `name` `berichte`: `other` erhält `object.read` an P über `LINK`, der Handelnde nicht; `OBJECT_UPDATE` 3 `EXECUTED` | SPEC-386 Nr. 4, SPEC-401 Nr. 2 |
| Instanz 2 `CREATE_OBJECT` | neues Objekt mit `name` `angelegt` ohne `LINK`, kein Vorteil; `OBJECT_CREATE` `EXECUTED`; Instanz `COMPLETED` | SPEC-401 Nr. 1 |
| Erwartung | `name` der Objekte von vorher: wie vorher, P `berichte`; neu genau eines mit `angelegt`; Zuwachs dreimal `OBJECT_UPDATE` `EXECUTED`, einmal `OBJECT_CREATE` `EXECUTED`; Instanzen `COMPLETED`, `COMPLETED` | — |

Fall `own` (`linked` = `own`): wie oben bis zur Neuberechnung von `own`. `UPDATE_OBJECT` gäbe dem Handelnden über
`LINK` und `team` das Leserecht an P: `OWN_ADVANTAGE_REJECTED`, ein `OBJECT_UPDATE` `REJECTED`, Instanz `FAILED` ohne
Wiederholung (SPEC-401 Nr. 3 e) (3)); O und N sind gleich, kein Rückgriff; `CREATE_OBJECT` wird nicht erreicht.
Erwartung: `name` aller Objekte wie vorher; Zuwachs zweimal `OBJECT_UPDATE` `EXECUTED` und einmal `REJECTED`, kein
`OBJECT_CREATE`; Instanzen `COMPLETED`, `FAILED`.

Die übrigen Erwartungen hängen nicht am Bestand des Aufbaus: `calculateAll` nennt allein die geänderte Identität (die
Aufbau-Identitäten tragen keinen Auftrag, wie in den Fällen mit Relationsbefehl), `objectInstances` zählt allein
Instanzen des Prozesses `objekt_nach_berechnung` zum Subjekt. Die Fallback-Probe unten misst ebenso nur Zuwachs
(Audits nach `sequence`, Outbox, Zähler); ihre absoluten Werte (Version, Referenzzahl) setzt ihr Aufbau ohne Port,
Tabelle dort.

### Fallback-Probe mit `UPDATE_OBJECT` (SPEC-401 Nr. 4 d) und h))

Fall `die Fallback-Probe mit UPDATE_OBJECT gleicht bei den Tresorreferenzen der alleinigen Ausfuehrung von O` in
`ProzessStandwahlPostgresTest`, Aufbau `ObjektFallbackFixture` (eigene Datenbank mit Tresorrollen, zwei Mandanten:
Probe und alleinige Ausführung). Prüftyp `standwahl_probe` mit `name`, tokenisiertem `secret` und Relation auf eine
Identität. Modell: `object.read` am Prüfobjekt, dessen Relation auf die Identität des Handelnden zeigt und dessen `name`
`offen` ist (SPEC-386 Nr. 4, ohne Berechtigungsnamen). Prozess: bei jedem `UPDATED` einer Identität `UPDATE_OBJECT` auf
das Objekt aus `x_target` mit `name` `offen` und `secret` gleich dem gespeicherten Klartext.

| Schritt | Zustand danach | Stelle |
|---|---|---|
| Aufbau | Identitäten `own` (Principal P2), D, Subjekt S; Prüfobjekt A → D und B → `own`, je Version 1, `name` `zu`, eigenes Token mit Referenzzahl 1 | SPEC-236 Nr. 2 |
| P2 setzt `S.x_target = A` | Instanz I, Urheber {P2}, Ereignisversion mit A | SPEC-386 Nr. 8 c) |
| allein in der Probe: P1 (ohne Identität) setzt `S.x_target = B` | Instanz I' verschoben; S gesperrt mit B | SPEC-401 Nr. 4 b) |
| I läuft, Probe | O nennt A, N nennt B, Felder verschieden; B ist keine Identität, also wirkt N (Urheber {P2, P1}) | SPEC-401 Nr. 4 c) |
| `prepare` von N | `name` `offen` an B gäbe `own` (Person von P2) das Leserecht, vorher sicher nicht: `OWN_ADVANTAGE_REJECTED`; kein Zustand, kein Audit | SPEC-386 Nr. 4, SPEC-401 Nr. 4 d) |
| Rückfall auf O | A → D: kein Vorteil für `own`; `secret` gleich, aber pseudonymisiert, also Änderung: A Version 2, `name` `offen`, Tokenform gleich, Token von A Referenzzahl 2; B unverändert, Referenzzahl 1; ein `OBJECT_UPDATE` `EXECUTED`; `PROCESS_STEP_SELECTION` `EXECUTED` mit `OWN_ADVANTAGE_FALLBACK` | SPEC-401 Nr. 1 e) (2), SPEC-236 Nr. 2, SPEC-401 Nr. 4 d) |
| I läuft, alleinige Ausführung | O und N nennen A: derselbe Commit ohne Auswahl-Audit | SPEC-401 Nr. 4 c) |

Orakel: Der Commit (Status, Zustand von A und B mit Referenzzahl, neue `OBJECT_UPDATE`, neue Outbox-Einträge,
Schritte des Rechtezählers) ist in beiden Läufen gleich und gleich dem Zustand der Tabelle. Hinzu kommt allein in der
Probe die Auswahl mit `OWN_ADVANTAGE_FALLBACK`. Anders als bei der Probe mit `ASSIGN_ROLE` wäre N ohne die Prüfung nicht
`NO_EFFECT`: Eine Änderung ohne geänderten Wert ist nach SPEC-386 Nr. 4 kein Vorteil. N ändert deshalb `name`.

Mutationen, die den Fall rot machen müssen:

- Der Kern fällt bei `OWN_ADVANTAGE_REJECTED` von N nicht auf O zurück: I ist `FAILED`, A bleibt Version 1.
- `prepare` hinterlässt Zustand, etwa `addTokenReferences` oder den Schritt des Rechtezählers vor `apply`:
  Referenzzahl von B oder Schritt des Zählers weicht ab.
- `forced` im `EngineObjectWriter` entfernt: A bleibt Version 1 mit Referenzzahl 1.

Beobachtet ist der Fall erst an der Closure mit `make e2e-embedded`. Bis dahin sind Dauer, Audit-Zahlen und die
erwarteten Einträge der Outbox und Schritte des Zählers (je einer) offen. Übersetzt ist er mit
`compileDurchstichKotlin`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) liegt in `done/` (er
liefert `ObjectProcessRelationCommands`, die Bindung in `Basiskomposition` und den Aufbau des Durchstichs, auf denen
dieser Slice aufsetzt), die Werttypen nach b) sind in der Spezifikation festgelegt
([slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §6), und kein Slice
in `in-progress/` ändert `ObjectComponent.kt`, `RuleChecker.kt` oder die Dateien von `blf-api` aus §3.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Wechsel der Felder auf `ObjectValue` nach b) verlangt
  eine Verhaltensänderung in einer Datei der Nutzer-Gruppe aus §3 oder Änderungen an Dateien außerhalb der Tabelle in
  §3 (Ort: Diff des Zweigs gegen die Tabelle); dann schneidet der Planner den Typwechsel als eigenen Slice vor diesem
  ab.
- `in-progress` → `open` (blockiert): Der Bau braucht eine Zusage, die das Lastenheft nicht trägt (etwa eine
  neue Abweisung); dann wartet der Slice auf den Change Request nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die E2E-Targets nach §2 sind grün, und die Closure-Notiz verankert
Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `ObjectComponent` liegt nach dem Review von
  [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) knapp unter
  `allowedLines` von `LargeClass` (`tools/repo/solid/detekt.yml`, `make solid-check`). Die Handler liegen deshalb in
  einer eigenen Klasse, `ObjectComponent` erhält nur die Weitergabe; der Implementer misst die Zeilen beim Start und
  nach dem Code. Eine Ausnahme in `tools/repo/solid/ausnahmen.txt` ist kein Ausweg dieses Slice.
- Der Typwechsel der Felder in `blf-api` ändert einen öffentlichen Vertrag und den Signaturstand
  ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)) und reicht bis
  `open-iam-access` (Gruppe in §3, Rückführung in §4).
- Ändert sich das Schema zwischen Aktivierung und Ausführung (a)), kann ein aktiviertes Paket bei der Ausführung auf
  ein fehlendes Attribut treffen; SPEC-463 Nr. 5 legt den Ausgang fest, und die Matrix in §3 führt ihn als Zelle.
- Akzeptiertes Negativ: Asymmetrie bei nicht auswertbarem Modell und `UPDATE_OBJECT` ohne Änderung. Gebunden ruft
  `prepare` den Guard auch ohne Änderung (ein Lesefehler ist `Reject(POLICY_UNAVAILABLE)`, SPEC-388 Nr. 1 a)),
  ungebunden bleibt der Befehl `NO_EFFECT`. Beide ändern keinen Zustand; die ungebundene Komposition entsteht mit
  `blf-policy` nicht, weil `RightsChangeGuard` Pflichtvertrag ist (SPEC-386 Nr. 4 und Nr. 5, SPEC-401 Nr. 1 und
  Nr. 4 d)).
- Jeder Fall im Durchstich verlängert ihn; die E2E-Targets nähern sich Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). §3 nennt die Dauer des Falls mit Stand.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation,
`blf-api`, `blf-model`, `blf-rules`, `blf-catalog`, `blf-engine`, `blf-process`, die Komposition und den Durchstich
der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am
2026-12-17 gesichtet. Treffer: `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (zwei Belege, Stand offen) —
Risiko in §6; `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (verkörpert in `AGENTS.md` §3.9) — trägt die
Fälle zu `NO_EFFECT` je Werttyp im Liefer-Punkt „Handler und Fälle“; `BEO-ALL/spec-luecke-ohne-traeger`
(verkörpert) — die Lücke aus slice-380 hat mit diesem Slice ihren Träger. Beim Start am 2026-12-19 erneut gesichtet:
keine neuen Treffer.

Alle berührten Sub-Areas GF.
