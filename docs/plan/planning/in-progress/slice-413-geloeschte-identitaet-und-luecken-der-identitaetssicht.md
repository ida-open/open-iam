# Slice slice-413: Gelöschte Identität und Lücken der Identitätssicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-346` Nr. 2, Nr. 3 und Nr. 10 · `SPEC-348` Nr. 5 bis 7 · `SPEC-339` Nr. 2 · `SPEC-356`
Nr. 7 · `SPEC-386` Nr. 6 · `SPEC-440` Nr. 6.

**Verantwortlich:** Claude (Zweig `slice-413`).

**Autor:** Claude (Implementer, aus
[slice-345](../done/slice-345-identitaet-und-verzeichnis-belegen.md) §3); E8 Claude (Planner, aus der
Verifikation von slice-345, V-1). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Identitätssicht in `open-iam-identity` tut an sieben Stellen (E1 bis E7) etwas, das die Spezifikation
nicht oder anders festlegt. Die Punkte stammen aus der Matrix der Stände von slice-345; dort hält kein Fall ein Ist zu
ihnen fest.
Je Punkt entscheidet der Architect, ob die Spezifikation einen Satz bekommt oder der Code nachzieht, und danach
bekommt der Punkt einen Fall.

- E1 (Abweichung): `RecordIdentityDirectory` behandelt eine Identität in `DELETED` als nicht vorhanden. Damit endet
  `resolve` für einen Principal einer solchen Identität mit `ACCESS_DENIED`, statt sie als nicht aktiv zu liefern
  (`SPEC-346` Nr. 3 d), `SPEC-382` Nr. 1 c) und Nr. 5 a), d)); `assignedIdentity` liefert sie nicht; ihre Person
  fehlt in `samePerson`, `belongsTo` und `identitiesOfActors`, auch als Verantwortliche einer Dienstidentität und als
  Dienstidentität einer Person. Nach `SPEC-224` Nr. 2 entfernt erst das Löschen den Datensatz; `SPEC-338` Nr. 4 und
  `SPEC-340` Nr. 5 a) nennen eine Identität in `DELETED` vorhanden, und ihre Person ist nach `SPEC-348` Nr. 5 sie
  selbst.
- E2: Fehlt die Zeitzone des Mandanten oder ist sie unbekannt, endet die Auflösung mit `PERSISTENCE_UNAVAILABLE`;
  `SPEC-339` Nr. 2 nennt die je Mandant erfasste Zone, nicht den Ausgang ohne sie.
- E3: Liefert der Port einen `mac` mit einer anderen Länge als 32 Bytes, endet die Operation mit
  `PRINCIPAL_KEY_UNAVAILABLE`; `SPEC-346` Nr. 2 b) nennt den nicht verfügbaren Port und die nicht lesbare `keyId`.
- E4: Ein Principal, dessen `issuer` oder `principalId` keine UTF-8-Form hat (einzelnes Surrogat), endet im
  Suchschlüssel mit `ACCESS_DENIED`, im Paar der Zeile mit `IllegalArgumentException`; `SPEC-346` Nr. 1 a) und Nr. 2
  nennen Länge und Kodierung, nicht diesen Ausgang.
- E5: Eine zweite Bindung der Anlage einer Person oder einer Einheit endet mit `IllegalStateException`, und die Namen
  der Operationen (`IdentityPort.create`, `OrganisationPort.createUnit`) stehen allein im Code; `SPEC-440` Nr. 6 nennt
  die Bindung des führenden Moduls nicht.
- E6: Führt eine verknüpfte Identität eine Quelle, die fehlt, `REMOVED` ist, keine wirksame Version hat oder deren
  Abbildung sich nicht lesen lässt, endet das Lesen der geführten Attribute mit `PERSISTENCE_UNAVAILABLE`; `SPEC-356`
  Nr. 1 und Nr. 7 nennen diesen Ausgang nicht.
- E7: Das Audit einer abgewiesenen Anlage einer Einheit trägt `ORGANISATION_CHANGE` mit `CREATE_UNIT` und keine
  `unitId`; `SPEC-341` Nr. 3 legt die Felder allein für eine erfolgreich erfasste Änderung fest.

Dazu ein Punkt ohne Abweichung, der allein einen Fall braucht:

- E8 (ohne Fall): `RecordPrincipalIdentity.lockAssignments` ist die einzige Zeile des Gegenstands von slice-345, die
  unter `make test` kein Fall erreicht; gerufen wird sie allein aus der Komposition der Referenzanwendung für
  `ModelRightsChangeGuard` und `AssignmentPeople`. Die Zusage steht: Eine Transaktion mit Bedingung oder Vergleich
  nimmt zuvor den Zähler der Zuordnungen (`SPEC-348` Nr. 7 Satz 3 mit `SPEC-346` Nr. 10), die Prüfung einer
  rechterelevanten Änderung ebenso (`SPEC-386` Nr. 6, Sperrreihenfolge), und die Abweisung einer Transaktion eines
  anderen Mandanten geht jedem Zugriff voraus, wie P12 in slice-345 sie für `PrincipalRecords.lock` belegt. Eine
  Entscheidung braucht E8 nur, wenn der Fall zeigt, dass die Stellen die Sperre nicht festlegen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation oder den Code; eine Lesart, die das
  Lastenheft berührt, geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-345 belegt — sie liegen dort.
- `responsibility.lost` im Datensatz und in der wirksamen Verantwortlichen — Träger ist die Zeile von `wave-005-iam` in
  der Roadmap (Operationen von `IdentityDirectory` nach `SPEC-341` Nr. 1 a), aus slice-142).

## 2. Definition of Done

- [x] Je E1 bis E7 eine Entscheidung: ein Satz in der genannten Stelle der Spezifikation mit Zeile in der Historie ohne
      ADR und Slice, oder eine Änderung am Code, die der Spezifikation folgt.
- [x] Je Punkt ein Fall im Quellsatz `test` von `open-iam-identity` mit Tag `@spec` und eine rot gesehene Mutation im
      Wegwerf-Arbeitsbaum des committeten Stands.
- [x] E8: Ein Fall belegt, dass `lockAssignments` den Zähler der Zuordnungen geteilt sperrt und eine Transaktion eines
      anderen Mandanten vor jedem Zugriff mit `ScopeViolation` abweist; die Mutationen „Sperre entfernt“ und
      „Prüfung des Mandanten entfernt“ sind je rot gesehen.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün im Zweig (Läufe in §7); E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), wenn
      der Diff einen Auslöser ändert; der Diff ändert keinen (§7), kein E2E-Lauf. „Auf `main` grün“ belegt der Merge
      (§5), nicht diese Closure.
- [x] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Sätze zu E2 bis E7 und eine Historienzeile stehen (Architect); E1 braucht keinen Satz |
| `iam/application/open-iam-identity/src/main/` | update | E1: `RecordIdentityDirectory` (`present` entfällt); E4: `PrincipalRecords.find` (Prüfung der UTF-8-Form vor dem Paar); sonst nichts in `src/main` |
| `iam/application/open-iam-identity/src/test/` | update | Fälle zu E1 bis E7, je mit `@spec` und rot gesehener Mutation (Tabelle unten): neu `DeletedIdentityTest` und `IdentityViewGapsTest`, erweitert `ModuleCreationTest` und `RecordSourceAttributesTest` |
| `iam/application/open-iam-identity/src/test/` | update | E8: Fall zu `RecordPrincipalIdentity.lockAssignments` über die gebundenen Doubles, mit einer Sicht von `RecordStore`, die Sperrart und Aufrufe festhält (wie P12 in slice-345) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-14** (Implementer, nach dem Review): Die Stelle der Sperre bei E8 heißt `SPEC-386` Nr. 6
  (Kopf, §1) statt Nr. 1; der Fall zu E8 trägt zusätzlich `SPEC-441` Nr. 2 g); `columns` überlebt wie `source_id`;
  der Ausgang für `isDormant` und den Personenvergleich steht als Ist ohne Festlegung in §3.

### Entscheidungen E1 bis E7

Entschieden vom Architect am 2026-12-14 gegen `spec/specification.md`. Die Sätze stehen dort; der Plan wiederholt
sie nicht. Das Lastenheft berührt keine der Lesarten.

| Punkt | Entscheidung | Spec-Stelle oder Codeänderung | Fall und rot zu sehende Mutation |
|---|---|---|---|
| E1 | **b** | Code folgt: `RecordIdentityDirectory` liest über `stored`; `present` entfällt | siehe unten |
| E2 | **a** | `SPEC-339` Nr. 2, neuer Satz nach „jede Transaktion liest sie dort“ | siehe unten |
| E3 | **a** | `SPEC-346` Nr. 2 b), neuer Schlusssatz | siehe unten |
| E4 | **b** | `SPEC-346` Nr. 3 g); Code: Prüfung in `PrincipalRecords.find` | siehe unten |
| E5 | **a** | `SPEC-440` Nr. 6 j) | siehe unten |
| E6 | **a** | `SPEC-356` Nr. 7, neuer Schlusssatz | siehe unten |
| E7 | **a** | `SPEC-341` Nr. 3 b), neuer Schlusssatz | siehe unten |

**E1 (b) — die Zusage geht dem Ist vor.** Das Ist widerspricht: `SPEC-224` Nr. 1 führt `DELETED` als Zustand eines
vorhandenen Datensatzes, und der Datensatz entfällt erst mit dem Löschen der Identität (Nr. 2). `SPEC-338` Nr. 3 und
`SPEC-346` Nr. 3 d) trennen „`DELETED`“ von „nicht vorhanden“, ebenso `POL-E2E-007`; nach `SPEC-340` Nr. 1 und Nr. 5 a)
ist eine Identität in `DELETED` Beteiligte von Beziehungen und Bestätigungen, und `SPEC-348` Nr. 5 gibt ihr eine Person
(sie selbst). Eine Identität in `DELETED` ist vorhanden, nicht `ACTIVE`, und ihre Person zählt.

- **Code (nur `open-iam-identity`):** In `RecordIdentityDirectory` liest `callerIdentity`, `includes` und
  `presentPerson` den Datensatz über `stored`; `present` entfällt. Sollverhalten: `resolve` liefert für den Principal
  einer Person in `DELETED` die Identität mit Art `PERSON` und `active = false` und wirft nicht; `assignedIdentity`
  liefert die Identität; `samePerson`, `belongsTo` und `identitiesOfActors` zählen die Person und ihre Dienstidentitäten
  in `DELETED` mit (`members`).
- **Keine Rückführung nach §4.** `DefaultAuthorizationStep.authorize` weist ein `identity.active == false` vor jeder
  Frage mit `ACCESS_DENIED` ab, auch ohne Fragen; `IdentityReadAuthorization.completeMutation` reicht die Identität
  durch. Der Pfad ist der der Identität in `DISABLED`; Autorisierungsschritt und Kompositionen bleiben unverändert.
  `requireDecisive` weist `active = false` schon heute mit `ACCESS_DENIED` ab (Fall I11 bleibt).
- **Wirkung, die der Implementer sieht:** Die Abweisung einer Person in `DELETED` erfasst nicht mehr
  `IDENTITY_CONTEXT_REJECTED` (Nr. 3 e) kennt allein b) und c)), sondern die Abweisung der Operation nach `SPEC-382`
  Nr. 2 c). `RoleResponsibilities` in der Referenzanwendung erhält über `assignedIdentity` für eine Person in `DELETED`
  eine Verantwortliche statt keiner; ihr Ruheeintrag (`SPEC-340` Nr. 3 c)) hält sie wirkungslos. Ein roter Fall in
  `open-iam-access` oder der Referenzanwendung, der das alte Verhalten festhielt, folgt der Spezifikation (Plan hier
  nachziehen, nicht den Code zurücknehmen); die Läufe hat der Implementer vor dem Handoff zu fahren (`make test`; E2E
  nach `SPEC-542` Anm. 10 Nr. 7, wenn der Diff einen Auslöser berührt).

**Fälle und Mutationen** (der Implementer schreibt je Zeile einen Fall mit `@spec` der genannten Stelle):

| Punkt | Fall | Mutation, die rot werden muss |
|---|---|---|
| E1 | `resolve` einer Person in `DELETED` liefert `active = false`; `assignedIdentity` liefert sie; zwei Principals derselben Person (einer an einer Identität in `DELETED`) sind `samePerson`; `belongsTo` über die Identität in `DELETED`; `identitiesOfActors` nennt sie unter ihrer Person, auch die Dienstidentität in `DELETED` | `callerIdentity` und `presentPerson` über `present` (`takeUnless DELETED`) lesen; je Mutation mindestens ein Fall rot |
| E2 | `resolve` einer Person mit Zeile, Mandant ohne Zeile in `iam_tenant_time_zone`, und mit Zone `Nirgendwo/Stadt`: `PERSISTENCE_UNAVAILABLE` | `zone` fällt bei fehlender oder unbekannter Zone auf `UTC` zurück |
| E3 | Zeile ohne Aussteller und Kennung, Principal ohne direkte Zeile, `mac` mit 31 und mit 33 Bytes: `PRINCIPAL_KEY_UNAVAILABLE` | `check(mac.size == 32)` entfällt |
| E4 | `issuer` bzw. `principalId` mit einzelnem Surrogat: `resolve` und `assignedIdentity` enden mit `ACCESS_DENIED`, `mac` und Speicher werden nicht gerufen; `PrincipalKeys.key` ebenso | Prüfung in `find` entfällt (dann `IllegalArgumentException`); Prüfung in `key` entfällt |
| E5 | `PersonCreation.binding()` trägt `identity` und `IdentityPort.create`, `OrganisationRootCreation.binding()` `org_unit` und `OrganisationPort.createUnit`; zweites `bind` je Bindung: `IllegalStateException` | Operationsname geändert; `check(!::creator.isInitialized)` entfällt |
| E6 | verknüpfte Identität; Quelle fehlt, `REMOVED`, ohne `effective_version`, Konfiguration fehlt, Abbildung kein Array bzw. Eintrag ohne `attributeId` oder `led`: je `PERSISTENCE_UNAVAILABLE` | `unavailable()` liefert `emptySet()`; je Zweig eine Mutation |
| E7 | `auditDraft` der Anlage einer Einheit: Ereignis `REJECTED` trägt `ORGANISATION_CHANGE`, `CREATE_UNIT`, keine `unitId`; `EXECUTED` trägt sie | `takeIf { outcome == "EXECUTED" }` entfällt |

**Prüfung der Mengen gegen den Bestand (Mengen der Sätze):**

- E5 nennt die Bindungen des führenden Moduls: `open-iam-identity` bindet zwei (`PersonCreation`,
  `OrganisationRootCreation`), beide im Satz. Die dritte Stelle im Bestand (`ObjectAttributeChecksTest` in `blf-engine`)
  ist ein Test der Object-Komponente, keine Bindung eines führenden Moduls.
- E3: Verbraucher von `LookupKeyProvider.mac` im Bestand: `PrincipalKeys.key`. Die zweite Stelle mit `mac`
  (`PseudonymEqualityForms`) gehört zu `PseudonymKeyProvider` (anderer Port) und bleibt vom Satz unberührt.
- E2: Leser von `iam_tenant_time_zone` in `src/main`: `RecordIdentityDirectory.zone`, allein.
- E4: Stellen, die aus einem `Actor` Paar oder Schlüssel bilden: `PrincipalRecords.find` (Paar, dann `detached` mit
  Schlüssel) und `RecordDormancy` über `PrincipalKeys.key`; beide enden nach der Änderung mit `ACCESS_DENIED`.
  `PrincipalPair.records` behält `require` (Vorbedingung für Schreiber), kein Treiber in `src/main` ruft es mit einem
  ungeprüften Principal.
- E6: Der Satz nennt die Zweige von `RecordSourceAttributes.led` nach der Verknüpfung: Quelle fehlt, Zustand nicht
  `ACTIVE` (`REMOVED`), keine wirksame Version, Konfiguration der Version fehlt, Abbildung nicht lesbar; die beiden
  letzten zählt der Satz unter „Abbildung lässt sich nicht lesen“.

### Messung am Start und Fälle des Laufs

Gemessen am 2026-12-14 auf `3de76460f` mit `main` bei `251bb2ebd` (`git ls-files` über `src/main` und `src/test` von
`open-iam-identity`, `@Test` je Datei): `AssignmentRevisionTest` 4, `DormancyTest` 6, `ModuleCreationTest` 3,
`MutationGuardTest` 4, `MutationParticipantTest` 10, `PrincipalLookupTest` 7, `PrincipalReadsTest` 3,
`PrincipalResolutionTest` 11, `RecordIdentityDirectoryTest` 11, `RecordSourceAttributesTest` 1, `SamePersonTest` 9;
`IdentityWelt` und `RecordSicht` tragen keinen Fall. Die größte Datei hat 363 Zeilen, keine Klasse liegt nahe an der
Wand `MAX_LINES_PER_CLASS` von 600.

**Bestandsfälle, die E1 und E4 rot färben:** keine. Mit den Änderungen an `RecordIdentityDirectory` und
`PrincipalRecords.find` laufen `:open-iam-identity:test`, `:open-iam-access:test` und `:referenzanwendung:test`
grün; der
Fall „eine Person in DELETED erfüllt die Bedingung nicht“ (`ACCESS_DENIED` aus `requireDecisive`, nach der Änderung
über `active = false`) und `RoleResponsibilitiesTest` halten das alte Verhalten nicht fest. Kein Fall entfällt oder
zieht um; die Tabelle `Fall → Ziel` entfällt.
**Fälle des Laufs** (Tag je Fall nach dem Wortlaut der Stelle; die Sperre des Zählers der Zuordnungen steht in
`SPEC-386` Nr. 6 und `SPEC-348` Nr. 7, nicht in `SPEC-386` Nr. 1; der Fall zu E8 fährt allein die Sperre in
`lockAssignments`, nicht die Prüfung der Rechte, und trägt `SPEC-348` Nr. 7 und für den anderen Mandanten
`SPEC-441` Nr. 2 g)):

| Punkt | Datei | Fall | Tag | Mutation |
|---|---|---|---|---|
| E1 | `DeletedIdentityTest` (neu) | `resolve` einer Person und einer Dienstidentität in `DELETED` | `SPEC-346` Nr. 3 d), `SPEC-382` Nr. 1 c) | `callerIdentity` über `present` |
| E1 | dieselbe | `assignedIdentity` liefert die Identität in `DELETED` | `SPEC-340` Nr. 5 a) | `includes` über `present` |
| E1 | dieselbe | `samePerson`, `belongsTo`, `identitiesOfActors` mit Person und Dienstidentität in `DELETED` | `SPEC-348` Nr. 5, Nr. 6, Nr. 7 a) | `presentPerson` über `present` |
| E1 | dieselbe | Verantwortliche in `DELETED` ist nicht wirksam | `SPEC-338` Nr. 3 | `state`-Vergleich in `callerIdentity` entfällt |
| E2 | `IdentityViewGapsTest` (neu) | Zeile fehlt, Zone `Nirgendwo/Stadt`: `resolve` und `assignee` enden mit `PERSISTENCE_UNAVAILABLE` | `SPEC-339` Nr. 2 | `zone` fällt auf `UTC` zurück |
| E3 | dieselbe | `mac` mit 31 und 33 Bytes: `PRINCIPAL_KEY_UNAVAILABLE`, mit 32 keine Abweisung | `SPEC-346` Nr. 2 b) | `check(mac.size == 32)` entfällt |
| E4 | dieselbe | Principal mit Surrogat in `issuer` bzw. `principalId`: `ACCESS_DENIED` ohne `mac`, `readableKeyIds`, Zeilenzugriff | `SPEC-346` Nr. 3 g) | Prüfung in `find` entfällt; Prüfung in `key` entfällt |
| E8 | dieselbe | `lockAssignments` sperrt `iam_principal_state` geteilt; Transaktion eines anderen Mandanten: `ScopeViolation` vor jedem Zugriff | `SPEC-348` Nr. 7, `SPEC-441` Nr. 2 g) | Sperre entfernt; Prüfung des Mandanten entfernt |
| E5 | `ModuleCreationTest` | `binding()` nennt Typ und Operation, die zweite `bind` je Bindung: `IllegalStateException` | `SPEC-440` Nr. 6 j) | Name der Operation geändert; `check(!::creator.isInitialized)` entfällt |
| E6 | `RecordSourceAttributesTest` | je Zweig nach der Verknüpfung `PERSISTENCE_UNAVAILABLE` | `SPEC-356` Nr. 7 | je Zweig `?: return emptySet()` statt `?: unavailable()` |
| E7 | `ModuleCreationTest` | `auditDraft` bei `REJECTED`: `CREATE_UNIT` ohne `unitId` | `SPEC-341` Nr. 3 b) | `takeIf { outcome == "EXECUTED" }` entfällt |

**Rot gesehen** am 2026-12-14 in einer Wegwerfkopie von `98af3c0dc`: Jede Mutation der Tabelle färbt den Fall rot,
bei E3 je `>= 32` und `<= 32` und bei E6 je Zweig der Spalte „Mutation“. Eine Mutation von `source_id` der
Verknüpfung in `RecordSourceAttributes` färbt keinen Fall: Die Spalte ist im Schema `required`, der Zweig ist durch
Daten nicht erreichbar; `columns` der Konfiguration (ebenfalls `required`) überlebt dieselbe Mutation aus demselben
Grund.

**Ist ohne Festlegung** (kein Satz der Spezifikation; der Fall `ohne Festlegung ist der Ausgang …` in
`IdentityViewGapsTest` trägt keinen Tag): Die Prüfung in `PrincipalRecords.find` weist auch `samePerson`,
`belongsTo` und `identitiesOfActors` mit einem `ActorRecord` ohne UTF-8-Form mit `ACCESS_DENIED` ab (vorher
`IllegalArgumentException` im Paar), und `RecordDormancy.isDormant` endet für einen solchen Principal über
`PrincipalKeys.key` mit `ACCESS_DENIED`; `SPEC-346` Nr. 3 g) nennt allein die Auflösung, `SPEC-340` Nr. 3 und
`SPEC-346` Nr. 2 schweigen. Träger:
[slice-453](../open/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md) (Nr. 2;
Architect). `slice-416` führt `RecordAssignmentRevision`, Teilnehmer und Wächter, nicht die Ruhenssicht oder den
Personenvergleich eines Principals ohne UTF-8-Form; kein anderer offener Slice führt den Gegenstand.

**Akzeptierte Negative (einmalig und harmlos, hier entschieden):**

- E4: Ob und wie das Audit der Abweisung eines Principals ohne UTF-8-Form schreibbar ist (der Principal steht im
  Ereignis als Akteur), legt der Satz nicht fest; die Komposition erfasst jede `ACCESS_DENIED` der Auflösung als
  `IDENTITY_CONTEXT_REJECTED`. Kein Fall prüft es, weil er die Datenhaltung braucht; ein solcher Principal kommt
  allein aus einem Sicherheitskontext mit einem einzelnen Surrogat in Aussteller oder Kennung.
- E1: Die Wirkung auf die Erfassung der Abweisung (oben) ist Folge der Spezifikation und bekommt keinen eigenen Träger.

## 4. Trigger

**Start** (`next` → `in-progress`): slice-345 liegt in `done/`, oder ein Slice baut die Benennung, den Wegfall oder
die Bestätigung über eine Identität in `DELETED`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: E1 verlangt eine Änderung über `open-iam-identity` hinaus (Autorisierungsschritt,
  Kompositionen); dann teilt der Planner.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- E1 berührt die Prüfung entscheidender Handlungen und der Funktionstrennung; eine Änderung am Code kann bestehende
  Fälle in `open-iam-access` und der Referenzanwendung bewegen. Der Architect hat die Stellen geprüft (§3): Die
  Änderung bleibt in `open-iam-identity`, die Rückführung entfällt; offen bleibt, welche Fälle außerhalb des Moduls
  rot werden, das zeigt erst der Lauf. **Ausgang: entfallen** — `:open-iam-identity:test`, `:open-iam-access:test` und
  `:referenzanwendung:test` laufen mit der Änderung grün (§3), und `make gates` am Kopf ist grün (§7); kein Fall
  außerhalb des Moduls wurde rot.

## 7. Closure-Notiz

- **Stand der Closure:** Kopf des Implementers `240d2d7e4` (Matrix und Stempel nach der Nacharbeit; `main` bei
  `6aab53bbe` liegt im Zweig), Review `a992527f8`, Verifikation `49bfb07f0`. Die Closure ändert weder Quelltext noch
  Spezifikation noch Matrix.
- **Gegenstand und Ergebnis:** E1 und E4 folgten im Code der Spezifikation (`RecordIdentityDirectory` liest über
  `stored`, `present` entfällt; `PrincipalRecords.find` prüft die UTF-8-Form vor dem Paar); E2, E3, E5, E6 und E7
  bekamen einen Satz des Architects in `SPEC-339` Nr. 2, `SPEC-346` Nr. 2 b), `SPEC-440` Nr. 6 j), `SPEC-356` Nr. 7 und
  `SPEC-341` Nr. 3 b); E8 trägt einen Fall zu `lockAssignments`. Fünfzehn neue Tags, je Punkt E1 bis E8 mindestens
  einer.
- **Mutationsproben** (Wegwerfkopie): alle Mutationen der Tabelle in §3 rot gesehen; das Review fuhr fünf nach (E1
  zweimal, E4, `source_id`, `columns`), die Verifikation fünf weitere (E2, E3, E7, E8 zweimal), dieselben Farben.
  `source_id` und `columns` in `RecordSourceAttributes.led` überleben: Beide Spalten sind `NOT NULL`, die Zweige durch
  Daten nicht erreichbar; neu zu entscheiden nur, wenn das Schema die Pflicht aufgibt (Hinweis in slice-453, kein
  Slice, kein Fall).
- **Review:** [Review](../../../reviews/2026-12-14-slice-413-review.md): 0 HIGH, 0 MEDIUM, 1 LOW, 4 INFO. F-1 (LOW,
  Ist von `isDormant` unter dem Tag der Auflösung): der Fall trägt keinen Tag, der Ausgang steht als Ist ohne
  Festlegung (§3). F-2 (INFO, Wirkung auf Personenvergleich und `isDormant` über die Festlegung hinaus), F-5 (INFO,
  zwei Sätze „unbekannte Zeitzone“): Träger slice-453. F-3 (INFO, Tag und Stelle der Sperre): Kopf und Tag auf
  `SPEC-386` Nr. 6 und `SPEC-348` Nr. 7 gestellt (Planänderung 2026-12-14). F-4 (INFO, nicht erreichbare Zweige): oben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-413-verifikation.md), Verdikt erfüllt mit
  Auflagen: A-1 (diese Notiz und das Register) und A-2 (Risiko aus §6: entfallen) sind mit der Closure erfüllt.
- **Folge-Slices dieser Closure:**
  [slice-453](../open/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md)
  (Architect, wave-004-kern): Fassung der zwei Sätze zur Zeitzone in `SPEC-339` Nr. 2 und Ausgang von `isDormant` und
  Personenvergleich mit einem Principal ohne UTF-8-Form. Neu angelegt, weil `slice-416` (der nächstliegende Träger)
  Zähler, Teilnehmer und Wächter führt und der Plan von slice-413 ihn ausdrücklich nicht als Träger nennt; die anderen
  offenen Architect-Slices (440, 442 bis 444, 446, 448, 450 bis 452) führen andere Module oder das Werkzeug der Matrix.
- **Risiken aus §6, Ausgang:** (1) Fälle außerhalb von `open-iam-identity` rot durch E1: entfallen; die Läufe von
  `open-iam-access` und `referenzanwendung` bleiben grün (§3), `make gates` am Kopf grün.
- **Was hat funktioniert:** Die Entscheidungstabelle mit Fall und Mutation je Punkt vor dem Code, die Prüfung „keine
  Rückführung nach §4“ vor dem Lauf und der Weg von Review zu Nacharbeit mit nur einer Runde.
- **Was ging anders als geplant:** (a) Der Kopf und §1 nannten für die Sperre `SPEC-386` Nr. 1, die Stelle ist Nr. 6
  (Review F-3, in der Nacharbeit gestellt). (b) Die Prüfung der Mengen im Plan zu E4 nannte `find` und `RecordDormancy`,
  nicht die Wirkung auf den Personenvergleich; das Review fand sie (F-2).
- **Doku-Update:** keines (kein öffentlicher Vertrag, Spezifikation durch den Architect im Lauf); Validator: n/a
  (interne Sicht, kein Nutzerverhalten).
- **Steering-Loop-Eintrag (Lerneintrag):** Keine neue Regel. Benannte Lücke: Ein Plan, der eine Prüfung an einer
  gemeinsamen Stelle einführt (hier `PrincipalRecords.find`), nennt die Wirkung auf jeden Aufrufer, nicht nur auf die
  Operation des Satzes; hier fand das Review den Personenvergleich und `isDormant` (F-1, F-2), das Ist steht nun als
  Ist ohne Festlegung mit Träger slice-453. Träger der Beobachtungen:
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (die Regel dazu steht in
  `.claude/commands/implement-slice.md` Schritt 18, „seit wave-012-teststufen“, und trifft den Fall, nicht den Plan),
  `BEO-ALL/spec-luecke-ohne-traeger` und `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`; ein weiterer Satz wäre dieselbe
  Forderung erneut, die Wellen-Closure liest die Einträge.
- **Beobachtungs-Register:** Evidence `slice-413.md` in `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`,
  `BEO-ALL/spec-luecke-ohne-traeger` und `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (elf Evidence-Dateien, die
  Wellen-Closure liest ihn). Keine neue Beobachtung.
- **Belege:** `make gates` Exit 0 am Kopf des Implementers `240d2d7e4` (Nachweis des Laufs, `gates-passed.head`);
  `make gates` Exit 0 im Zweig am Stand der Closure-Notiz (kein Stempel geändert), `make docs-check-host` 0
  Befunde. Der Diff
  berührt weder `referenzanwendung/` noch Rahmen oder Skripte der E2E-Targets, also kein Auslöser nach `SPEC-542`
  Anm. 10 Nr. 7 und kein E2E. „`make gates` auf `main`“ (§5) belegt der Koordinator nach dem Merge.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation und
Quellen von `open-iam-identity`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
