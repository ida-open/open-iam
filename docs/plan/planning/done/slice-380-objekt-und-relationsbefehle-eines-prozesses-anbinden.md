# Slice slice-380: Relationsbefehle eines Prozesses anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“
· [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-401 Nr. 1 bis 3 b) und e) · SPEC-386 Nr. 4 d) und Nr. 6 · SPEC-402 Nr. 8 und Nr. 9 e),
g) · SPEC-440 Nr. 2 e) · SPEC-388 Nr. 1 a) und b)

**Verantwortlich:** Claude · Zweig `slice-380`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess führt die Relationsbefehle aus SPEC-401 Nr. 1 aus; die Objektbefehle trägt nach der
Planänderung vom 2026-12-17 (§3)
[slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md). SPEC-401 Nr. 3 b) sagt: „Die
Objektkomponente stellt die Objekt- und Relationsbefehle“; angebunden sind heute allein `ASSIGN_ROLE` und
`END_ASSIGNMENT` der Zuweisungsschranke. Ein Regelpaket mit `CREATE_RELATION` weist schon das Lesen ab („kein Befehl
dieses Wegs“, `RulePackage.commandStep`). Damit hält der Slice den Teil von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“, den
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) als Abweichung offen ließ:
einen Prozess, „der eine Beziehung anlegt“, der zugunsten einer anderen Person wirkt und zugunsten der auslösenden mit
den Urhebern der Instanz abgewiesen wird (SPEC-386 Nr. 4 d)).

Herkunft: §6 Eintrag 2 von [slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md),
Ausgang „eingetreten“ (Code-Review F-1, Nachschau N-1, Verifikation Auflage A-3). Die Objektbefehle stehen im selben
Satz von Nr. 3 b) und haben ebenfalls keinen Handler; der Plan nahm sie zunächst mit, die Rückführung nach §4 nimmt
sie heraus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `REQUEST_ASSIGNMENT` — `open-iam-governance` stellt ihn (SPEC-401 Nr. 3 b)); er gehört zum Antragsweg in
  `wave-005-iam`, nicht zur Objektkomponente.
- Befehle aus einer Activity (`ProcessCommands`) —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md); dieser Slice bindet die Handler, die
  beide
  Wege nutzen, und belegt sie über `APPLY_COMMAND`.
- Standwahl über Kandidaten (`ProcessCandidateCommandHandler`, SPEC-401 Nr. 4) —
  [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md); bis dahin nutzt der Kern
  `execute`.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md).
- `DELETE_RELATION` mit `unknown` (SPEC-402 Nr. 8) —
  [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md).
- `CREATE_OBJECT` und `UPDATE_OBJECT` — Rückführung „zu groß“ nach §4, angewandt beim Abgleich vor dem Code (§3
  „Planänderung 2026-12-17“): Das Feld `properties` braucht eine Form der Deklaration und Auswertung, die
  SPEC-401 Nr. 3 nicht festlegt. Träger:
  [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md).
- Die Frage an den Port bei einem geschützten Merkmal (SPEC-382 Nr. 5 f), SPEC-365 Nr. 4 c) und e)) — kein
  Hauptquelltext schützt heute ein Abgleichs- oder Korrelationsmerkmal, auch nicht am Port eines Principals; die
  Abbildungen der Quellen und Ziele baut die Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Objektkomponente stellt Handler für `CREATE_RELATION`, `DELETE_RELATION` und `REPLACE_RELATION` (SPEC-401
      Nr. 1, Nr. 3 b)), die Referenzkomposition bindet sie, und ein Regelpaket mit diesen Befehlen wird gelesen und
      aktiviert. Fälle in `make test` je Befehl: Wirkung, `NO_EFFECT` nach der Spalte der Tabelle in Nr. 1, verwaltete
      Relation (`MANAGED_TYPE_WRITE_REJECTED`); `REPLACE_RELATION` mit und ohne bisherige Relation. Der Prozesskern
      nimmt den Rechtezähler für einen Relationsbefehl im Modus, den die Relationsart verlangt (SPEC-386 Nr. 6).
      `CREATE_OBJECT` und `UPDATE_OBJECT` trägt
      [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md).
- [x] Die Handler prüfen nach SPEC-401 Nr. 2 mit den Urhebern der Instanz (SPEC-386 Nr. 4 d)). Zustandsraum je
      Relationsbefehl: Begünstigter ist die Person eines auslösenden Urhebers oder eine andere Person. Im ersten Stand
      endet der Befehl mit `OWN_ADVANTAGE_REJECTED`, die Instanz geht ohne Wiederholung nach `FAILED` (SPEC-401 Nr. 3
      e) (3)), Audit `REJECTED`, keine Relation; im zweiten wirkt er mit Audit `EXECUTED`.
- [x] Ein Fall im PostgreSQL-Durchstich hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      „Boundary (Hintergrundverarbeitung)“ für einen Prozess, der eine Beziehung des Objektmodells anlegt: zugunsten
      einer anderen Person wirkt er, zugunsten der auslösenden wird er abgewiesen und auditiert, mit mindestens zwei
      Verarbeitungsschritten zwischen Auslöser und Wirkung. Der Fall nutzt den Aufbau von
      `MutationRightsBackgroundPostgresTest` ohne eigene Datenbank.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.


| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine` `ObjectComponent`, neu `ObjectProcessRelationCommands` (Handler der Relationsbefehle, `ActorPersons`) | update, neu | Liefer-Punkte 1 und 2 (SPEC-401); auslösende Einträge nach SPEC-402 Nr. 9 e), g), Planänderung Review F-3 |
| `blf-engine` `ObjectMutationRights` (`check` mit Kontext und ohne auslösenden Eintrag) | update | Kontext `PROCESSING` an den Guard (SPEC-388 Nr. 1 b)); ohne auslösenden Eintrag bleiben die `causes` des Schreibens |
| `referenzanwendung` `Freigabe` (Vorgabe der Deklarationen: `PROZESS_DEKLARATIONEN`) | update | Freigabe eines Pakets mit den Relationsbefehlen im Durchstich (Liefer-Punkt 3) |
| `blf-engine` `ObjectTransactions` (`ObjectRejectionTarget`), `EngineObjectWriter` (`ObjectWriteEffects`) | update | Handelnder `system`/`process` im Audit (SPEC-348 Nr. 11) |
| `blf-process` `ProcessKernel` | update | Modus des Rechtezählers je Befehl (SPEC-386 Nr. 6), Liefer-Punkt 1; `declarations` und `commandModes` lesbar für den Kompositionsfall, Planänderung Review F-2 |
| `blf-policy` `ModelRightsChangeGuard` | update | Kontext `PROCESSING` mit Objekt- und Beziehungsdelta (SPEC-388 Nr. 1 b)), Liefer-Punkt 2; Form der Änderung vor dem Datenzugriff (SPEC-388 Nr. 1 a)), Planänderung Review F-1 |
| `blf-engine` `ObjectRelationWriter` (`plan`) | update | Wechsel auf dasselbe Ziel ohne Wirkung (SPEC-401 Nr. 1 d), SPEC-440 Nr. 2 e)), Planänderung Review F-1 |
| `blf-testing` `RightsChangeGuardContract`, `MemoryRightsGuard` | update | Vertragsfall zur Form der Änderung (SPEC-388 Nr. 1 a)), Planänderung Review F-1 |
| `referenzanwendung` `Basiskomposition` | update | Bindung der Handler mit dem Personenvergleich der Identitäten, der Sperrwahl und der Deklarationen (SPEC-401 Nr. 3 b)) |
| `referenzanwendung` neu `ProzessBefehleKompositionTest` | neu | Bindung von Handlern und Sperrwahl im Prozesskern der Komposition, Planänderung Review F-2 |
| Tests in `blf-engine` (`ObjectProcessRelationCommandsTest`), `blf-testing` (`ObjectPortMutationBoundaryTest`) und `blf-process` | neu, update | Fälle aus Liefer-Punkt 1 und 2 und der Planänderung Review |
| `blf-policy` `RightsChangeGuardTest` | update | Fall im Kontext `PROCESSING` mit Beziehungsdelta (SPEC-388 Nr. 1 b)); Fall zur Form der Änderung am `ModelRightsChangeGuard` (SPEC-388 Nr. 1 a)), Planänderung Review F-1; Tag nach Review V-3 |
| `docs/user/regelpakete.md` | update | Befehle ohne Handler in der Referenzkomposition gekennzeichnet, Beispiel mit `CREATE_RELATION` (Review F-5) |
| `docs/plan/planning/wave-004-kern.md` | update | Titel des Slice in der Tabelle (Nachschau N-3) |
| `MutationRightsModel`, `MutationRightsFixture`, `MutationRightsBackgroundPostgresTest` | update | Liefer-Punkt 3 (Boundary) |
| `harness/sensors/durchstich.md` | update | Fall und §Grenze (heute: fehlender Relationsbefehl) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

Der Abgleich vor dem Code liest SPEC-401 Nr. 1 bis 3, SPEC-386 Nr. 4 d) und Nr. 9 b) und §3 von
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) („Abgleich vor dem Code“,
„Befund beim ersten Lauf“). Die Fälle folgen dem Wortlaut der Spezifikation, nicht der Ausgabe.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-17** (Implementer, Abgleich vor dem Code auf `e4e002443`): Rückführung „zu groß“ nach §4 für
  die Objektbefehle; §1, Ziel und Liefer-Punkt 1 ziehen im selben Commit nach. Gelesen: SPEC-401 Nr. 1 a) (Felder sind
  Literale oder Ausdrücke; die Übergabe prüft bei `CREATE_OBJECT` und `UPDATE_OBJECT`, dass `properties` allein
  Attribute des Typs `typeId` nennt), Nr. 3 (`fields[] { name, type, required }`). Im Code: `FieldDeclaration.type`
  ist `AttributeType` mit `TEXT`, `BOOLEAN`, `INTEGER`, `UUID`; `RulePackage.commandStep` liest jedes Feld als einen
  Ausdruck; `RuleChecker` vergleicht den Typ jedes Felds mit dem deklarierten; `StepInputs.values` ist
  `Map<String, TypedValue>`. `properties` ist eine Abbildung Attribut → Ausdruck mit Werten auch der Typen `DECIMAL`,
  `DATE`, `DATETIME`, `ENUM` und `LIST`; wie sie deklariert, geprüft (auch bei `typeId` als Ausdruck) und ausgewertet
  wird, legt keine Stelle fest. Das ist eine Entscheidung des Architects und gehört mit den Objektbefehlen in einen
  eigenen Slice; dieser behält die Relationsbefehle.

- **Planänderung 2026-12-17** (Architect, Code-Review F-1 auf `567bd3cb4`): Die Spezifikation legt den Wechsel auf
  dasselbe Ziel fest (SPEC-401 Nr. 1 d), Lesart zu
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); SPEC-440 Nr. 2 e)) und die Form der
  Änderung am Guard (SPEC-388 Nr. 1 a), SPEC-401 Nr. 3 e) (3)). Nacharbeit des Implementers in diesem Slice:
  - Code: `ObjectRelationWriter.plan` nimmt eine Relation aus `removing`, wenn `additions` derselben Relationsart ihr
    Ziel nennt; sie bleibt in `remaining`, die Anfrage paart sich mit ihr, und Kardinalität, `changes` und das Delta an
    den Guard sehen allein den Unterschied. Eine Stelle trägt damit beide Wege: `REPLACE_RELATION` mit
    `previousTargetId` gleich `targetId` und `update` mit derselben Relation in `removeRelations` und `addRelations`.
    Die Prüfungen des genannten Entfernens (Kennung, `expectedVersion`, Berechtigung) bleiben vor `plan`.
    `ModelRightsChangeGuard` prüft in `validateScope`, also vor dem Datenzugriff, vor `handle.model` und außerhalb von
    `outcome`, dass `planned.objects`, `planned.relations` (`RelationRef`), `roles`, `assignments` und `records` je
    Kennung höchstens einmal stehen und jeder Eintrag eine Seite hat; sonst `IllegalArgumentException` ohne Kennungen.
    `MemoryRightsGuard` folgt.
  - Fälle (je mit `@spec`), rot unter dem alten Verhalten: (1) `ObjectProcessRelationCommandsTest`:
    `REPLACE_RELATION` mit `previousTargetId` gleich `targetId` bei bestehender Relation endet mit `NO_EFFECT` und der
    Kennung der bestehenden, die Relation trägt Kennung und Version wie vorher, kein Ereignis, kein Audit, `check` des
    Guard-Doubles läuft bei rechterelevanter Relationsart nicht (alt: `APPLIED`, neue Kennung); dazu ohne bestehende
    Relation `APPLIED` mit genau einer Relation. (2) Ein Fall von `ObjectComponent.update` mit derselben Relation in
    `removeRelations` und `addRelations`: Ergebnis nennt die bestehende Kennung, weder `RELATION_DELETE` noch
    `RELATION_CREATE` (alt: entfernt und neu angelegt). (3) Vertragsfall in `RightsChangeGuardContract`
    (`invalidBindings`): dasselbe `RelationRef` zweimal, mit und ohne aktives Modell, ergibt
    `IllegalArgumentException` (alt: `Reject(POLICY_UNAVAILABLE)` mit Modell, `Allow` ohne).
  - Mutationen auf committetem Stand in einer Wegwerfkopie: Netting in `plan` entfernen macht (1) und (2) rot; die
    Prüfung auf doppelte Kennung in `validateScope` entfernen oder in `outcome` verschieben macht (3) rot.
  - Geschlossene Menge „jede Kennung höchstens einmal“ (SPEC-388 Nr. 1 b)) gegen den Bestand der Erzeuger einer
    `RightsChange`: `ObjectMutationRights.check` (Objekte aus dem Aufrufer, je eines; Relationen aus `RelationPlan`, das
    nach dem Netting kein Tripel doppelt führt, `removed` ist `distinct`, `requested` `distinct`),
    `RecalculationRightCheck` (ein Objekt), `AssignmentGate` (eine Zuweisung), `MutationModelComparison.withAccess`
    (`distinct`, ohne Guard). Ein weiterer Weg zu einer doppelten Kennung besteht nicht; die Form-Prüfung des Guards
    schließt die Klasse für künftige Erzeuger, und ihr Verstoß endet im Prozess nach `retryPolicy`, nie in der
    Wiederholung ohne Höchstzahl.

- **Planänderung 2026-12-17** (Implementer, Code-Review und Verifikation auf `567bd3cb4`, Berichte unter
  `docs/reviews/2026-12-17-slice-380-*.md`): Nacharbeit im selben Slice, kein neuer Liefer-Punkt.
  - F-1 wie in der Planänderung des Architects darüber. `RightsChangeGuardContract` läuft in `make test` allein am
    Speicher-Double; den `ModelRightsChangeGuard` hält dazu ein Fall in `RightsChangeGuardTest`.
  - F-2/V-2: `ProcessKernel` macht `declarations` und `commandModes` lesbar; `ProzessBefehleKompositionTest` in
    `:referenzanwendung:test` baut die Basiskomposition ohne Datenbankzugriff und prüft, dass der Prozesskern die drei
    Deklarationen kennt und für eine Relationsart außerhalb der Form `SHARED` wählt.
  - F-3: Die Handler wählen die auslösenden Einträge nach SPEC-402 Nr. 9 e) und g) (Weg 6). Den Vergleich der
    Personen bindet die Komposition über `ActorPersons` an `PrincipalIdentity.samePerson`; ohne Identity-Profil fehlt
    er, und jeder Eintrag mit `ACTIVATION` oder `TARGET_CHANGE` zählt. Ohne auslösenden Eintrag erhält der Guard eine
    leere Liste, und `ObjectMutationRights.check` behält die `causes` des Schreibens. Heute setzt kein Hauptquelltext
    `onlyBy`; die Fälle prüfen den Handler direkt. Die Seite der Zuweisungsschranke tragen
    [slice-356](../open/slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md) und
    [slice-325](../open/slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md).
  - V-1, V-5: `MANAGED_TYPE_WRITE_REJECTED` auch für `REPLACE_RELATION`; die Fälle zu eigenen Gunsten für
    `DELETE_RELATION` und `REPLACE_RELATION` prüfen das Ereignis `REJECTED`.
  - V-3: Tags nennen nur, was der Rumpf prüft; der Rest von SPEC-402 Nr. 8 (entziehender Befehl bei einem Verbot)
    steht im KDoc mit [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md)
    als Träger.
  - V-4: ein Fall zu Enden in einem anderen Mandanten; Zeilen in „Gegen die Kriterien im Bezug“.
  - F-4, F-5: Titel und Abschnitte dieses Plans nach der Rückführung, Träger der Objektbefehle slice-528; die Welle
    zieht `main` nach. Kennzeichnung in
    `docs/user/regelpakete.md`.

**Mutationen** (je auf committetem Stand in einer Wegwerfkopie; erwartet rot):

| # | Änderung am geprüften Code | Fall, der rot werden muss |
|---|---|---|
| m1 | `unknown` lässt jeden Befehl ausführen | „mit unknown wirkt allein DELETE_RELATION“ |
| m2 | Kontext `COMMAND` statt `PROCESSING` | „CREATE_RELATION wirkt …“, „… zu eigenen Gunsten …“ |
| m3 | Rechtevergleich übersprungen | Fälle zu eigenen Gunsten je Befehl |
| m4 | Handelnder `system`/`process` nicht gesetzt | „CREATE_RELATION wirkt …“, „DELETE_RELATION entfernt …“ |
| m5 | alle Urhebereinträge auslösend | „CREATE_RELATION wirkt …“, „ein MutationGuard weist mit seinem Code ab“ |
| m6 | Entfernen nicht geplant | `DELETE_RELATION`, `REPLACE_RELATION`, `unknown` |
| m7 | Sperrwahl immer `SHARED` | „die Sperrwahl folgt der Relationsart“ |
| m8 | Kern schaltet den Modus nicht um | „ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal“ |
| m9 | Guard vergleicht im Kontext `PROCESSING` kein Beziehungsdelta | „im Kontext PROCESSING vergleicht der Guard eine neue Beziehung wie einen Befehl“ |
| m10 | `ObjectRelationWriter.plan` ohne Verrechnung des Ziels | „REPLACE_RELATION auf dasselbe Ziel …“, „update mit derselben Relation …“ |
| m11 | Formprüfung in `validateScope` entfernt | „doppelte Beziehung und Eintrag ohne Seite sind IllegalArgumentException vor dem Datenzugriff“ |
| m12 | Formprüfung nach `handle.model` in den Vergleich verschoben | wie m11 (ohne aktives Modell) |
| m13 | Formprüfung in `MemoryRightsGuard` entfernt | Vertragsfall `isolation` von `RightsChangeGuardContract` am Speicher-Double |
| m14 | `OWN_ASSIGNMENT` zählt | „ein Eintrag mit OWN_ASSIGNMENT ist nicht ausloesend“ |
| m15 | `ACTIVATION` immer ausgenommen | „Eintraege mit ACTIVATION …“ |
| m16 | `TARGET_CHANGE` nie ausgenommen | „Eintraege mit TARGET_CHANGE …“ |
| m17 | Personenvergleich übergangen (Gruppe ab zwei immer ausgenommen) | „Eintraege mit ACTIVATION …“, „Eintraege mit TARGET_CHANGE …“ |
| m18 | `ObjectMutationRights.check` baut die `causes` auch ohne auslösenden Eintrag neu | „ein Eintrag mit OWN_ASSIGNMENT ist nicht ausloesend“ |
| m19 | verwaltete Prüfung bei `REPLACE_RELATION` übersprungen | „verwaltete Relation und verwalteter Quelltyp …“ |
| m20 | Typprüfung der Ziele entfernt | „ein Ende in einem anderen Mandanten verschafft keine Beziehung“ |
| v1 | Komposition ohne `commandModes` | „der Prozesskern bindet die Relationsbefehle mit ihrer Sperrwahl“ |
| v2 | Komposition ohne die Relationshandler | wie v1 |

Gesehen: m1 bis m9 rot auf `ca689f3a7`; m10 bis m20, v1 und v2 rot auf `f050b34c8`, je mit dem genannten Fall (m10 für
den Fall in `blf-testing` in einem eigenen Lauf, weil der rote `:blf-engine:test` den folgenden Task anhielt; m13
zusätzlich mit den Verletzungsfällen der Vertragsprüfung in `blf-testing`).

- **Planänderung 2026-12-17** (Implementer, Nachschau des Code-Reviews): N-2: Der Fall am `ModelRightsChangeGuard` in
  `RightsChangeGuardTest` und der Vertragsfall `isolation` prüfen doppelte Kennung und Eintrag ohne Seite je Art
  (Objekte, Beziehungen, Rollen, Zuweisungen, Vermerke); `MemoryRightsGuard` prüft alle Arten wie der Guard. N-1 (a):
  Die Einträge tragen keine Rolle (`ActorRecord` ohne Rollenfeld, `OnlyBy.Activation` allein mit dem Paket); der
  Vergleich bleibt, KDoc von `triggering`, §3 „Benannt statt gebaut“ und §6 nennen slice-530 als Träger. N-3: Titel
  in der Wellentabelle. N-5: `docs/user/regelpakete.md` nennt bei `REPLACE_RELATION` den Wechsel auf dasselbe Ziel.

| # | Änderung am geprüften Code | Fall, der rot werden muss |
|---|---|---|
| n1 bis n5 | je eine Art (Objekte, Beziehungen, Rollen, Zuweisungen, Vermerke) fällt aus der Formprüfung in `validateScope` | „doppelte Kennung und Eintrag ohne Seite sind je Art IllegalArgumentException vor dem Datenzugriff“ |
| n6 bis n10 | dieselbe Art fällt aus `requireForm` von `MemoryRightsGuard` | Vertragsfall `isolation` am Speicher-Double |

Gesehen: n1 bis n10 rot auf `9b7ea37df`, je Art einzeln; am Speicher-Double über „jeder Fall jedes Ports besteht
gegen das vertragskonforme Testdouble“ in `ContractGateTest`.

**Gelesen wurden:** SPEC-401 Nr. 1 bis 3; SPEC-382 Nr. 5 f) und Nr. 7; SPEC-386 Nr. 2 bis 6 und Nr. 8 c), d), Nr. 9
b); SPEC-402 Nr. 8 und Nr. 9; SPEC-348 Nr. 11; SPEC-123 e); SPEC-440 Nr. 5; SPEC-388 Nr. 1 a) und b); SPEC-365 Nr. 4
c); [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“;
§3 von [slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) und §1 von
[slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md). Code: `ObjectComponent`
(`createRelation`, `deleteRelation`), `ObjectRelationWriter`, `ObjectMutationRights`, `ObjectWriteEffects`,
`AssignmentGate`, `ProcessKernel` (`applyWithRights`, `executeCommand`, `finishStepFailure`), `Basiskomposition`.

**Weg** (kleinste Änderung):

1. `ObjectProcessRelationCommands` (`blf-engine`, Konstruktor intern) baut die drei Handler aus den Teilen von
   `ObjectComponent`, das sie als `processRelations` führt; `handlers` nennt sie, `DECLARATIONS` ihre Felder
   (`relationTypeId` `TEXT`, `sourceId`, `targetId`, bei `REPLACE_RELATION` dazu `previousTargetId`, je `UUID` und
   Pflicht; die Tabelle in Nr. 1 markiert kein Feld mit `?`).
2. Ablauf eines Befehls in der Transaktion des Schritts, ohne Frage an den Port (SPEC-382 Nr. 5 f)): `CAUSES_MISSING`
   bei `unknown` außer bei `DELETE_RELATION` (SPEC-402 Nr. 8); Sperrwahl der Relationsart, `RightsChangeGuard.open`,
   Teilnehmersperre und Sperre der Enden (SPEC-440 Nr. 5 d)); Relationsart (`SCHEMA_VALIDATION_FAILED`), verwaltete
   Relation oder verwalteter Quelltyp (`MANAGED_TYPE_WRITE_REJECTED`), Quelle (`OBJECT_NOT_FOUND`), Typ der Quelle und
   des Ziels und Kardinalität (`RELATION_INVALID`); `MutationGuard` mit den Urhebern als Handelnden (SPEC-348 Nr. 11);
   ohne Änderung `NO_EFFECT`; Prüfung auf eigene Vorteile mit den Urhebern der Instanz (SPEC-386 Nr. 4 f), Nr. 8 c)),
   ohne gebundene Prüfung bei aktivem Modell `POLICY_UNAVAILABLE`; Schreiben mit Ereignissen, die `causes` der Instanz
   tragen (Nr. 8 d)), und Audit `EXECUTED`. `checked` entsteht nicht (SPEC-402 Nr. 9 c): „im Systemkontext“).
3. Jede Abweisung ist `CommandRejected` (SPEC-401 Nr. 3 e)); ein Ereignis `REJECTED` tragen die Codes nach SPEC-123
   e) (unbekannte Relationsart, verwaltete Relation, `OBJECT_NOT_FOUND`, Abweisung eines `MutationGuard`,
   rechterelevante Änderung, dazu `CAUSES_MISSING` wie bei `AssignmentGate`), mit `actor` `system`/`process`,
   `rulePackageId` und `rulePackageVersion` des Pakets der Instanz, `decisionId` und `correlationId` der Instanz.
   `RELATION_INVALID` hat kein Ereignis. `PERSISTENCE_UNAVAILABLE`, `ACCESS_DENIED` und `TransactionFailed` reichen
   unverändert durch.
4. `ProcessKernel` erhält eine Sperrwahl je Befehl (`ProcessCommandModes`): Nach der Auswertung der Felder und vor dem
   Handler vergleicht er den verlangten Modus mit dem gehaltenen; weicht er ab, beginnt der Schritt nach dem Rollback
   mit dem verlangten neu, wie beim Umschalten für `END_ASSIGNMENT`. Die Komposition bindet
   `ObjectProcessRelationCommands.mode`: `ADVANCE` bei rechterelevanter Relationsart (`ObjectMutationRights.prepare`),
   sonst `SHARED`. So erhöht die Transaktion, die eine rechterelevante Beziehung ändert, den Zähler als erste Anweisung,
   und jede andere sperrt ihn geteilt (SPEC-386 Nr. 6).
5. `Basiskomposition` bindet Handler, Sperrwahl und Deklarationen (Katalog, Regelstände, Broker); der Prozesskern
   entsteht beim ersten Zugriff, weil die Objektkomponente nach ihm steht.
6. Verfeinerung nach dem engsten Sensor (5→4): `ModelRightsChangeGuard` antwortet im Kontext `PROCESSING` heute allein
   auf das Beenden von Zuweisungen, jedes andere Delta ist `POLICY_UNAVAILABLE`. SPEC-388 Nr. 1 b): „`context`
   unterscheidet den unmittelbaren Befehl, die Verarbeitung, …“ und „Der Guard wendet den jeweils einschlägigen Zweig
   aus SPEC-402 Nr. 9 an.“ Der Guard vergleicht im Kontext `PROCESSING` ein Objekt- und Beziehungsdelta wie einen
   Befehl; die Auswahl der auslösenden Einträge (SPEC-402 Nr. 9 e), g)) trifft der Handler: `OWN_ASSIGNMENT` zählt
   nicht; `ACTIVATION` und `TARGET_CHANGE` zählen nicht, wenn mindestens zwei Einträge denselben Bezug tragen und nach
   `ActorPersons` keine zwei davon dieselbe Person sind, sonst zählen sie (Planänderung Review F-3). Rollen,
   Datensätze und Zuweisungen außer dem Beenden bleiben in diesem Kontext `POLICY_UNAVAILABLE`.

**Matrix der Stände** (Liefer-Punkt 2; Erwartung je Zelle mit Spec-Stelle; Begünstigter ist, wer nach der Änderung
über den geänderten Weg eine Erlaubnis erhält):

| Befehl | Begünstigter: Person eines auslösenden Urhebers | Begünstigter: andere Person |
|---|---|---|
| `CREATE_RELATION` | `OWN_ADVANTAGE_REJECTED`, `FAILED` ohne Wiederholung, Audit `REJECTED` `RELATION_CREATE`, keine Relation (SPEC-401 Nr. 3 e) (3), SPEC-386 Nr. 9 b)) | `APPLIED`, Relation, Audit `EXECUTED` `RELATION_CREATE` (SPEC-386 Nr. 4) |
| `DELETE_RELATION` | wie oben mit `RELATION_DELETE`, Relation bleibt; Vorteil durch Wegfall bei einem Verbot (SPEC-386 Nr. 4) | `APPLIED`, Relation entfernt, Audit `EXECUTED` `RELATION_DELETE` |
| `REPLACE_RELATION` | wie oben, beide Relationen unverändert (Nr. 2: ganz oder gar nicht) | `APPLIED`, bisherige entfernt, neue angelegt |

Im Unit-Fall steht der Begünstigte für den Guard-Double (`RightsCheck.Reject` bzw. `Allow`); die Fälle prüfen, dass der
Guard die Urheber der Instanz und das Delta erhält und der Handler die Folge zieht. Die Auswertung des Vorteils selbst
prüft der Durchstich (Liefer-Punkt 3) mit der ausgelieferten Policy für `CREATE_RELATION`.

**Durchstich** (Liefer-Punkt 3, `MutationRightsBackgroundPostgresTest`, Aufbau der Klasse ohne eigene Datenbank): ein
eigenes Regelpaket mit den Rechenregeln von `backgroundRules` und dem Prozess `link_nach_berechnung` auf
`ObjectChanged.v2` `UPDATED` der Identität: `in_team`, Verzweigung, `CREATE_RELATION` `rights_probe_identity` vom
Prüfobjekt `Z` (ohne Relation, Kennung als Literal) zur Identität. Der Handelnde `A` und die zweite Identität `O`
tragen die Rolle `team` vorab; kein Prüfobjekt zeigt auf sie. Fall 1: `A` setzt `x_department` von `O`; das
Rückschreiben (Schritt 1) startet den Prozess, die Relation `Z` → `O` entsteht (Schritt 2), Audit `EXECUTED`. Fall 2:
`A` setzt das eigene `x_department`; der Befehl `Z` → `A` wird abgewiesen: Instanz `FAILED`, Audit `REJECTED`
`OWN_ADVANTAGE_REJECTED`, keine Relation. Den Durchstich fährt die Closure (E2E einmal je Slice).

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- `CREATE_OBJECT` und `UPDATE_OBJECT` — Planänderung 2026-12-17, Träger
  [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md).
- Frage an den Port bei geschützten Merkmalen (SPEC-382 Nr. 5 f)) — §1, Träger `wave-005-iam`.
- Vorteil durch Konto oder Zuordnung in einem Ziel (SPEC-404) — die Referenzkomposition bindet `DerivedEffectGuard`
  nicht; Träger wie in [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md)
  §1 die Zeile `wave-005-iam` der Roadmap.
- `RightsChangeGuard.open` vor dem ersten Lesen von Objekten (SPEC-388 Nr. 1 a)): Der Prozesskern liest das auslösende
  Objekt für die Felder vor dem Handler, wie bei `AssignmentGate`; der Handler öffnet vor jedem eigenen Lesen.
- Auswahl der auslösenden Einträge nach Rolle (SPEC-402 Nr. 9 e)): Die Einträge tragen keine Rolle; der Handler
  vergleicht jedes Paar mit demselben Bezug, auch den Eintrag des Aktivierenden mit Ersteller und Freigebendem, und
  prüft die Zustimmenden einer Anfrage mit `OWN_ASSIGNMENT` nicht nach. Träger:
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) (Handler und
  `AssignmentGate`, alle drei Arten von `onlyBy`), angelegt bei der Closure in `open/`.

**Gegen die Kriterien im Bezug.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
„Boundary (Hintergrundverarbeitung)“: Prozess, der eine Beziehung anlegt, aktives Modell ohne Erlaubnis dafür,
auslösende Person; zugunsten einer anderen wirkt er, zugunsten der auslösenden wird er abgewiesen und auditiert, zwei
Verarbeitungsschritte dazwischen — Durchstich Fälle 1 und 2; Unit-Fälle je Befehl zu Folge und Audit. Negative:
`CREATE_RELATION` mit `unknown` wirkt nicht (`CAUSES_MISSING`, Unit-Fall). „Boundary (Wechsel durch Prozess)“, Teil
Beziehung: Eine Relation mit höchstens einem Ziel wechselt mit `REPLACE_RELATION` in einer Transaktion, ein Wechsel auf
das bestehende Ziel lässt sie unverändert (Unit-Fälle „REPLACE_RELATION wechselt …“, „… auf dasselbe Ziel …“); der
Teil Rolle und Zuweisungen gehört zu `ASSIGN_ROLE` und `END_ASSIGNMENT` der Zuweisungsschranke, nicht zu diesem Slice.
„Negative (Mandant)“: Ein Ende nur in einem anderen Mandanten verhält sich wie ein nicht vorhandenes, keine Beziehung
entsteht (Unit-Fall „ein Ende in einem anderen Mandanten …“); die Auswertung von Rechten über Mandanten hält der
Bestand der Policy.
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse): ein Befehl außerhalb der
gebundenen Handler bleibt beim Lesen abgewiesen (Bestand); die drei Relationsbefehle werden gelesen und aktiviert
(Unit-Fall über `RulePackageReader` mit den Deklarationen).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Objektbefehle brauchen mehr als die Bindung, etwa eine
  eigene Prüfung der `properties` beim Ausführen; dann gehen sie in einen eigenen Slice, und dieser behält die
  Relationsbefehle.
- `in-progress` → `open` (blockiert): Die Prüfung nach SPEC-401 Nr. 2 verlangt für Relationsbefehle aus einem Prozess
  eine Form, die die Spezifikation nicht festlegt; dann entscheidet der Architect zuerst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und `make e2e-embedded` sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Jeder Fall im Durchstich verlängert ihn; die E2E-Targets nähern sich Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). Der Plan nennt die Dauer des Falls mit Stand.
- Der `DesiredStateRecorder` der Komposition lässt Zuweisungen über einen Prozess scheitern
  ([slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md)); ein Fall, der Zuweisung und Beziehung
  verbindet, braucht den Teilnehmer `reported` der Fixture.
- Code-Review F-1 (`REPLACE_RELATION` auf dasselbe Ziel, doppeltes `RelationRef`, Wiederholung ohne Höchstzahl):
  aufgelöst durch die Architect-Entscheidung vom 2026-12-17 in der Spezifikation, keine ADR. Ausgang: Ein Wechsel auf
  dasselbe Ziel ist ohne Wirkung, die bestehende Relation bleibt mit Kennung, Version und Ruhen, der Befehl endet mit
  `NO_EFFECT` (SPEC-401 Nr. 1 d)); `update` verhält sich gleich (SPEC-440 Nr. 2 e)). Lesart zu
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), dessen Satz zur schon getragenen Rolle
  („die bestehende Zuweisung bleibt unverändert“) sie auf Beziehungen überträgt. Verworfen: eine fachliche Abweisung
  mit eigenem Code, weil sie einen neuen Code ohne Anforderung bräuchte und vom gewöhnlichen Befehlsweg abwiche, in dem
  eine bestehende Relation „ohne Wirkung“ ist; ebenso Entfernen und Neuanlegen, weil es Kennung und Ruhen der Relation
  ohne fachlichen Anlass wechselte. Allgemein: Eine Verletzung der Form der Änderung weist der Guard vor dem
  Datenzugriff als Programmfehler ab und nie mit `POLICY_UNAVAILABLE` (SPEC-388 Nr. 1 a)); im Prozess ist sie ein
  gescheiterter Versuch nach `retryPolicy` (SPEC-401 Nr. 3 e) (3)). Akzeptiertes Negativ: Andere Ausnahmen beim
  Lesen der übrigen Verträge, etwa eine fehlerhafte Umsetzung von `identitiesOfActors`, bleiben nach SPEC-388 Nr. 1
  a) `POLICY_UNAVAILABLE` und wiederholen sich ohne Höchstzahl; sie hängen am Adapter und enden mit seiner Behebung,
  nicht an einer Eingabe des Befehls. Nacharbeit: §3, Planänderung Review F-1.
- Nachschau N-1 (a) und (b): Die Auswahl der auslösenden Einträge kennt die Rolle eines Eintrags nicht (§3
  „Benannt statt gebaut“). Ausgang bei der Closure: weiter offen, Träger slice-530.
- Offene Frage für slice-528, die Objektbefehle (`CREATE_OBJECT`, `UPDATE_OBJECT`, Rückführung „zu groß“, §1),
  hier nicht entschieden. Festgelegt sind: `typeId` ist ein Literal `TEXT`, `properties` ein Objekt von `attributeId`
  zu Ausdruck, ein fehlender Wert ist `EVALUATION_ERROR` (SPEC-462 Nr. 4); die Auswertung liefert die Attribute als
  `properties.<attributeId>` (SPEC-457 Nr. 1); die Übergabe prüft, dass `properties` allein Attribute von `typeId`
  mit passendem Typ nennt (SPEC-401 Nr. 1 a)). Es fehlt:
  - a) Deklaration: `ProcessDeclarations.commands[].fields[] { name, type, required }` (SPEC-457) und
    `ProcessCommandHandler.fields` (SPEC-401 Nr. 3) kennen je Feld einen Typ; `properties` hat Schlüssel und Typen,
    die vom Typ `typeId` abhängen. Nicht festgelegt ist, wie ein Handler `properties` deklariert und woher
    `blf-catalog` bei Übergabe und Aktivierung die Attribute und Typen von `typeId` nimmt (SPEC-457 Nr. 3 prüft gegen
    `ProcessDeclarations`, die keine Objekttypen führen; Snapshot nach SPEC-253), auch nicht, was gilt, wenn sich das
    Schema zwischen Aktivierung und Ausführung ändert.
  - b) Werttypen: `FieldDeclaration.type` (`AttributeType` mit `TEXT`, `BOOLEAN`, `INTEGER`, `UUID`) und `TypedValue`
    (`Text`, `Bool`, `Integer`) tragen die Ausdruckstypen `DECIMAL`, `DATE`, `DATETIME`, `ENUM` und `LIST` nicht
    (SPEC-460). Nicht festgelegt ist die typisierte Übergabeform dieser Werte in `StepInputs.values` und in
    `ProcessCommand.fields` einer Activity (verschachteltes Objekt oder Schlüssel `properties.<attributeId>`).
  - c) Ausführung gegen SPEC-440 Nr. 2: Ein Attribut entfernen (`null`, Nr. 2 c)) ist nach SPEC-462 Nr. 4 nicht
    ausdrückbar, ohne dass eine Stelle das als gewollt nennt; ein berechnetes Attribut in `properties` (Nr. 2 g)) ist
    nicht der Übergabe oder der Ausführung zugeordnet; ein pseudonymisiertes macht `NO_EFFECT` unerreichbar (Nr. 2 d));
    `expectedVersion` und `schemaVersion` fehlen in der Tabelle von SPEC-401 Nr. 1; die Gleichheit für `NO_EFFECT` bei
    `UPDATE_OBJECT` braucht die Wertsemantik je Typ (AGENTS.md §3.9).
  - d) Standwahl: SPEC-401 Nr. 4 vergleicht „typisierte Befehlsfelder“ und führt `fieldDependencies` je Feldname
    (SPEC-457 Nr. 5); ob ein Attribut von `properties` dort ein eigenes Feld ist, sagt keine Stelle.
  - e) Widerspruch im Bestand: E2E-055 nennt bei `UPDATE_OBJECT` `title` neben `typeId` und `objectId`, SPEC-462
    Nr. 4 verlangt es unter `properties`.
  Betroffen: SPEC-401 Nr. 1 und Nr. 3, SPEC-457 Nr. 1, Nr. 3 und Nr. 5, SPEC-460, SPEC-462 Nr. 4, SPEC-440 Nr. 2 c),
  d), g), SPEC-253, E2E-055; im Code `FieldDeclaration`, `AttributeType`, `TypedValue`, `RulePackage.commandStep`,
  `RuleChecker`, `StepInputs`. Träger: [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) mit
  einer Architect-Entscheidung vor dem Code. Ausgang bei der Closure dieses Slice: weiter offen, mit slice-528 als
  Träger.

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

**Belege.** Code-Review: [Report](../../../reviews/2026-12-17-slice-380-review.md) in `cb2c84d92` (ein HIGH, drei
MEDIUM, merge-blockierend), Nachschau in `2090eb825` (nicht blockierend; N-1 verlangt einen Träger, N-2 eine Nacharbeit
im Slice), Nachreview des Spec-Commits `9f276816e` in `31953acb8` (nicht blockierend, N-4 geschlossen).
Verifikation: [Bericht](../../../reviews/2026-12-17-slice-380-verifikation.md) in `d5d6fa8db` (Liefer-Punkt 1 und Tags
nicht bestätigt, Liefer-Punkt 2 teilweise); die Nachschau bestätigt V-1 bis V-11 als geschlossen. Spec-Commits des
Architects: `908952bd9` (Wechsel auf dasselbe Ziel ohne Wirkung, `SPEC-401` Nr. 1 d), `SPEC-440` Nr. 2 e); Form der
Änderung am Guard, `SPEC-388` Nr. 1 a)), reviewt in der Nachschau; `9f276816e` (Ereignis je Versuch, `SPEC-401` Nr. 3
e) (3)), reviewt im Nachreview. Nacharbeit bis `8bd516fe7`: F-1, F-2, F-4, F-5, V-1 bis V-11, N-2, N-3 und N-5
geschlossen, Mutationen m10 bis m20, v1, v2 und n1 bis n10 rot (§3); Matrix der Festlegungen in `8bd516fe7` nach dem
letzten Merge von `main` (`80af9ba44`). Offen ist allein N-1 (Rest von F-3), mit Träger (Risiken unten).

**DoD.** Liefer-Punkte 1 und 2 und der Haken „Tags“ stützen sich auf die Verifikation mit den in der Nachschau
geschlossenen V-1 bis V-5 und V-10, Liefer-Punkt 3 auf `make e2e-embedded` unten. `make gates` endete auf `31953acb8`
mit Exit 0 und läuft auf dem Commit dieser Notiz erneut (`.harness/state/gates-passed.head`). Offen bleibt allein die
Prüfung der Paarungen durch die Wellen-Closure.

**Integration.** `make stempel-check` nannte auf `31953acb8` die Stempel von `integration-blf-archive-postgresql`,
`integration-blf-persistence-postgresql` und `integration-open-iam-connector-keycloak` ungültig. `make
integration-test` lief dort mit Exit 0 (fünf Einheiten `PASS`, drei gelaufen); die Stempel stehen in `ca00f0b61`.
Danach nennt `make stempel-check` keine Einheit ohne gültigen Stempel.

**E2E.** Der Diff gegen `main` ändert Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Dateien unter `referenzanwendung/`:
Komposition, Freigabe, Quellsatz des Durchstichs). Gefahren auf `535fcbe57`, nach dem letzten Merge von `main`
(`80af9ba44`, `main` seitdem unverändert) und nach `make gates` mit Exit 0, nacheinander, je einmal:
`make e2e-embedded` Exit 0 (278 s; `durchstichTest` 176 Fälle ohne Fehler, `MutationRightsBackgroundPostgresTest`
vier Fälle in 12,0 s), `make keycloak-e2e-embedded` Exit 0 (145 s). Was danach bis zum Merge nach `main` hinzukommt,
liegt unter `docs/` (Ausnahme nach Nr. 6).

**Ausgang der Risiken aus §6.**

- Dauer der Durchstiche: *eingetreten*. `MutationRightsBackgroundPostgresTest` braucht mit den beiden neuen Fällen
  12,0 s statt 7,99 s; der Plan nannte die Dauer des Falls entgegen §6 nicht mit Stand. Träger der Abwägung gegen T3
  von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md): die Closure von
  [wave-004-kern](../wave-004-kern.md), die `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` mit dem dritten
  Beleg liest.
- `DesiredStateRecorder` der Komposition: *entfallen*. Kein Fall dieses Slice verbindet Zuweisung und Beziehung; die
  Ursache trägt weiter [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md).
- Code-Review F-1: *eingetreten*, in diesem Slice geschlossen (slice-380): Spec-Commit `908952bd9`, Nacharbeit
  `f9a9b97fb` und `f050b34c8`, Nachschau „F-1 ja“.
- Nachschau N-1 (a) und (b): *weiter offen*, Träger
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) (Handler und
  `AssignmentGate`, alle drei Arten von `onlyBy`, dazu N-2 der Nachschau von slice-376). Unerreichbar, solange kein
  Hauptquelltext `onlyBy` setzt; der Start von slice-530 hängt am ersten Schreiber.
- Offene Frage zu den Objektbefehlen (a) bis e)): *weiter offen*, Träger
  [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md).

**Feststellungen ohne Aktion (INFO).** N-6: `ProcessKernel.declarations` und `commandModes` sind öffentlich;
`blf-process` ist kein Port-Modul, `make port-signaturen-check` Exit 0, die Erweiterung ist additiv. N-7: Die
Prüfung von Kennung und `expectedVersion` eines Entfernens bei bleibender Relation (`SPEC-440` Nr. 2 e)) hält der
Code vor `plan`; ein Fall mit veralteter Version fehlt. N-8: `fail` endet bei nicht aktivem Mandanten mit
`RESTING` und bei verlorener Lease mit `DISCARDED`, ohne das Ereignis zu schreiben; `SPEC-454` Nr. 3 a) und die
Lease-Regeln decken beides. N-9: Kein Fall zeigt, dass ein zweiter Versuch derselben Abweisung sein Ereignis erneut
erfasst; `fail` ist je Aufruf zustandslos.

**Lerneintrag.**

- *Benannte Spec-Lücke, geschlossen:* Was ein Wechsel einer Relation auf dasselbe Ziel bewirkt und wie der Guard eine
  Verletzung der Form der Änderung abweist, legte die Spezifikation nicht fest (Code-Review F-1, HIGH: Wiederholung
  ohne Höchstzahl). Der Architect hat es in `908952bd9` festgelegt; die Lesart zu
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) steht in §6.
- *Benannte Spec-Lücke mit Träger:* Die Rolle eines Urhebereintrags zum Bezug von `onlyBy` (Ersteller, Freigebender,
  Aktivierender, Antragsteller, Zustimmende) kennt weder `ActorRecord` noch die Spezifikation als Quelle einer Auswahl;
  ohne sie kann keine Auswahl SPEC-402 Nr. 9 e) halten. Träger:
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md), Architect vor dem Code.
- *Wiederkehr, gezählt:* `BEO-ALL/auslassung-ohne-benennung` in der Form „Ausnahme der Spezifikation im zweiten Pfad
  ohne Träger“, an derselben Auswahl wie bei slice-300. Ein Träger je Pfad (slice-356 für die Zuweisungsschranke)
  ließ die Art `OWN_ASSIGNMENT` und den zweiten Pfad offen; slice-530 trägt die Auswahl als eine Stelle für beide.
- *Schwelle erreicht:* `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` hat mit diesem Slice drei Belege und
  geht an die Steering-Loop-Einträge der Closure von [wave-004-kern](../wave-004-kern.md).

**Beobachtungs-Register.** `evidence/slice-380.md` angelegt in `BEO-ALL/tragende-stelle-ohne-fall` (F-2, V-1, V-2,
V-5, N-2), `BEO-ALL/auslassung-ohne-benennung` (F-3, N-1, V-4),
`BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (F-4, N-3),
`BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-5, N-5), `BEO-ALL/praezisierung-laesst-lesart-offen` (N-4),
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (V-3), `BEO-ALL/plan-tabelle-neben-dem-code` (V-6),
`BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-7), `BEO-ALL/spec-luecke-ohne-traeger` (V-8) und
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (Risiko 1). Keine neue Klasse. Mit diesem Slice erreicht allein
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` 3×; `BEO-ALL/praezisierung-laesst-lesart-offen` steht bei
zwei. Ohne Eintrag: F-1 (Spec-Lücke, oben), V-9 (Belege der Mutationen jetzt in §3).

**Folge-Slice:**
[slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md), eingetragen in
[wave-004-kern](../wave-004-kern.md) §4 und §5.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt
`blf-engine`, die Komposition und den Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten, darunter
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

Alle berührten Sub-Areas GF.
