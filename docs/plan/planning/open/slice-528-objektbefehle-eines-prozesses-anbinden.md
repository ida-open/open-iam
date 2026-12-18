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

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess führt `CREATE_OBJECT` und `UPDATE_OBJECT` aus SPEC-401 Nr. 1 über die Objektkomponente aus,
nachdem der Architect festgelegt hat, wie `properties` deklariert, typisiert, übergeben und ausgewertet wird.
SPEC-401 Nr. 3 b) sagt, die Objektkomponente stelle „die Objekt- und Relationsbefehle“; nach
[slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) sind die
Relationsbefehle gebunden, die Objektbefehle nicht, und ein Regelpaket mit ihnen weist schon das Lesen ab
(`RulePackage.commandStep`).
[`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) nennt
beide Befehle als verfügbar; der Slice macht diese Zusage wahr.

Herkunft: [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) §1 und §6
(Rückführung „zu groß“ beim Abgleich vor dem Code). Der dortige Eintrag in §6 beschreibt die offene Frage mit den
Teilen a) bis e) und nennt diesen Slice als Träger; die DoD unten übernimmt sie Punkt für Punkt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objektbefehle aus einer Activity (`ProcessCommands`) —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) bindet den Weg der Activity. Die Entscheidung
  zu b) legt die Übergabeform für Activities mit fest, damit slice-297 sie nicht neu erfindet; gebaut und belegt wird
  hier allein `APPLY_COMMAND`.
- Standwahl über Kandidaten (`ProcessCandidateCommandHandler`, SPEC-401 Nr. 4) —
  [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md) baut sie; die Positions- und Wegbelege einer
  Prozessschreibung und ihre Aufnahme in die Ereignisgrundlage baut
  [slice-545](slice-545-eigenaenderungen-mit-positionsbelegen.md), der die Antwort zu d) als Eingang nimmt und erst
  nach diesem Slice startet. Dieser Slice entscheidet nach d) nur, ob ein Attribut ein eigenes Feld ist, und
  deklariert `fieldDependencies` danach. Liegt slice-543 noch nicht in `done/`, nutzt der Kern `execute`; sonst stellen
  die Handler `prepare` und `apply` nach SPEC-401 Nr. 3 b) wie die Relationsbefehle, und ein späterer Befehl derselben
  Instanz nach einer eigenen Schreibung am auslösenden Objekt endet bis slice-545 nach SPEC-401 Nr. 4 g).
- Pseudonymisierte Attribute produktiv schreiben —
  [slice-317](slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) baut den Writer. Hier fällt nur die
  Entscheidung nach c), wie ein Objektbefehl mit einem pseudonymisierten Attribut endet, und ihr Fall am Port-Double.
- Operationen der Regelsprache auf Datum, Zeit und Sammlungen —
  [slice-309](slice-309-datums-regelausdruecke-anbinden.md) und
  [slice-308](slice-308-sammlungs-regelausdruecke-anbinden.md). Dieser Slice führt die Werttypen nach b) durch
  Deklaration, Übergabe und Schreiben, nicht ihre Operatoren.
- Validierungsregeln am Objektpfad — [slice-302](slice-302-validierungsregeln-am-objektpfad-anbinden.md); der
  Objektbefehl geht durch den Objektpfad, den slice-302 erweitert, und hängt nicht von ihm ab.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md), wie bei den Relationsbefehlen.
- Formaler Bericht zu E2E-055 im E2E-Katalog —
  [slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) schneidet die formalen Nachweise
  der Prozessfälle zu. Dieser Slice löst nach e) nur den Widerspruch zwischen E2E-055 und SPEC-462 Nr. 4 in der
  Spezifikation und belegt die Abweisung `OBJECT_NOT_FOUND` in `make test`.
- Änderungen am Lastenheft — die Entscheidung präzisiert Spezifikation und Architektur; braucht sie eine neue
  Zusage, geht sie als Change Request nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) und der Slice nach `open/` (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entscheidung des Architects vor dem Code**, festgehalten in der Spezifikation; eine ADR mit `Schärft:` dort, wo
      die Antwort Architektur-Wirkung hat (etwa ein Zugriff von `blf-catalog` auf das Schema oder neue Varianten des
      öffentlichen `TypedValue`). Beantwortet ist jede der fünf Fragen aus §6 von
      [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md):
      a) wie ein Handler das typabhängige `properties` in `ProcessDeclarations` und `ProcessCommandHandler.fields`
      deklariert, woher `blf-catalog` bei Übergabe und Aktivierung Attribute und Typen von `typeId` nimmt
      (SPEC-457 Nr. 3, SPEC-253), und was gilt, wenn sich das Schema zwischen Aktivierung und Ausführung ändert;
      b) die Werttypen `DECIMAL`, `DATE`, `DATETIME`, `ENUM` und `LIST` in `FieldDeclaration`, `AttributeType` und
      `TypedValue` (SPEC-460) und die Übergabeform in `StepInputs.values` und in `ProcessCommand.fields` einer
      Activity; c) der Abgleich mit SPEC-440 Nr. 2: Entfernen eines Werts mit `null` (c)), berechnete Attribute in
      `properties` (g)), pseudonymisierte Attribute und `NO_EFFECT` (d)), `expectedVersion` und `schemaVersion` in der
      Tabelle von SPEC-401 Nr. 1, die Wertsemantik je Typ für `NO_EFFECT` (`AGENTS.md` §3.9); d) ob ein Attribut von
      `properties` ein eigenes Feld nach SPEC-401 Nr. 4 und in `fieldDependencies` (SPEC-457 Nr. 5) ist; e) der
      Widerspruch zwischen E2E-055 (`title` neben `typeId`) und SPEC-462 Nr. 4 (`title` unter `properties`), aufgelöst
      an der Stelle, die nach der Entscheidung falsch ist. Je Frage nennt die Entscheidung die verworfene Alternative
      mit Grund. Die Stellen SPEC-401 Nr. 1, 3 und 4, SPEC-457 Nr. 1, 3 und 5, SPEC-460, SPEC-462 Nr. 4, SPEC-440
      Nr. 2, SPEC-253 und E2E-055 widersprechen einander danach nicht mehr.
- [ ] **Handler und Fälle in `make test`.** Die Objektkomponente stellt Handler für `CREATE_OBJECT` und `UPDATE_OBJECT`
      (SPEC-401 Nr. 1, Nr. 3 b)) in einer eigenen Klasse neben `ObjectProcessRelationCommands`; `ObjectComponent` gibt
      nur weiter (§6, Grenze `LargeClass`). Die Referenzkomposition bindet sie, ein Regelpaket mit beiden Befehlen
      wird gelesen, geprüft und aktiviert, und eines mit einem Attribut, das `typeId` nicht hat oder dessen Typ nicht
      passt, wird mit `PROCESS_DEFINITION_INVALID` abgewiesen. Die Fälle folgen aus der Matrix in §3: je Befehl
      Wirkung, `NO_EFFECT` nach der Tabelle in SPEC-401 Nr. 1 je Werttyp mit zwei zulässigen Kodierungen desselben
      Werts (`AGENTS.md` §3.9), verwalteter Typ (`MANAGED_TYPE_WRITE_REJECTED`), `objectId` nicht zu `typeId`
      (`OBJECT_NOT_FOUND`), fehlender Wert (`EVALUATION_ERROR` ohne Wirkung), die Fälle der Entscheidung zu c); dazu
      die Prüfung nach SPEC-401 Nr. 2 mit den Urhebern der Instanz: Begünstigter ist die Person eines auslösenden
      Urhebers (`OWN_ADVANTAGE_REJECTED`, Instanz nach `FAILED` ohne Wiederholung, Audit `REJECTED`, kein Objekt
      bzw. keine Änderung) oder eine andere Person (Wirkung, Audit `EXECUTED`).
- [ ] **Durchstich.** Ein Fall in `make e2e-embedded` hält
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ für
      einen Prozess, der mit `UPDATE_OBJECT` ein rechtewirksames Attribut ändert: zugunsten einer anderen Person wirkt
      er, zugunsten der auslösenden wird er abgewiesen und auditiert. Ein zweiter Schritt legt mit `CREATE_OBJECT` ein
      Objekt an, das danach in PostgreSQL steht. Der Fall nutzt den Aufbau von `MutationRightsBackgroundPostgresTest`
      ohne eigene Datenbank, und §3 nennt seine Dauer mit Stand. Übernommen aus
      [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md): Die Fallback-Probe nach SPEC-401
      Nr. 4 h) letzter Satz mit `UPDATE_OBJECT` zeigt, dass der Commit bei den Tresorreferenzen der alleinigen
      Ausführung von O entspricht. Schreibt ein Objektbefehl nach der Entscheidung zu c) kein pseudonymisiertes
      Attribut, nennt §3 diese Entscheidung als Grund, dass kein Prozessbefehl Tresorreferenzen schreibt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Entscheidung und vor dem ersten Code-Commit je Befehl und
      je Werttyp den Zustandsraum aus dem Wortlaut der entschiedenen Stellen (Stände je Feld und Attribut, Paare, wo
      die Spezifikation eine Rangfolge setzt) und jeden Satz dieser Stellen mit Fall, Probe mit Träger oder Ausnahme
      mit Grund.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) beschreibt
      `properties` nach der Entscheidung, das Beispiel `UPDATE_OBJECT` dort wird gelesen und aktiviert (Fall in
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

Reihenfolge: erst die Entscheidung (Liefer-Punkt 1) als eigener Commit, dann Matrix und Satztabelle hier, dann Code.
Die Tabelle nennt die Dateien nach dem Stand der Frage; die Entscheidung kann Zeilen streichen oder ergänzen, und das
ist eine Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Entscheidung zu a) bis e) an SPEC-401, SPEC-457, SPEC-460, SPEC-462, SPEC-440, SPEC-253 und E2E-055 in SPEC-085; Historie-Zeile |
| `docs/plan/adr/` | neu, falls nötig | ADR mit `Schärft:` für den Weg mit Architektur-Wirkung (a) Schemazugriff, b) öffentliche Werttypen) |
| `blf/ports/blf-api/…/Process.kt`, `Catalog.kt`, `Objects.kt` | update | Deklaration von `properties` (a)), Werttypen in `FieldDeclaration`, `AttributeType`, `TypedValue` (b)) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand nach geänderter `blf-api` (`make port-signaturen-schreiben`) |
| `blf/domain/blf-model/…/RulePackage.kt` | update | `commandStep` liest `CREATE_OBJECT` und `UPDATE_OBJECT` |
| `blf/core/blf-rules/…/RuleChecker.kt` | update | Übergabeprüfung von `properties` gegen Attribute und Typen von `typeId` (SPEC-401 Nr. 1 a)) |
| `blf/core/blf-catalog/…/RulePackageCatalog.kt` | update | Prüfung bei Aktivierung gegen das Schema nach der Entscheidung zu a) |
| `blf/core/blf-engine/…/ObjectProcessObjectCommands.kt` | neu | Handler `CREATE_OBJECT` und `UPDATE_OBJECT` mit der Prüfung nach SPEC-401 Nr. 2, Muster `ObjectProcessRelationCommands` |
| `blf/core/blf-engine/…/ObjectComponent.kt` | update | allein Weitergabe an die neue Klasse (Grenze `LargeClass`, §6) |
| `blf/core/blf-process/…/ProcessKernel.kt` | update | Übergabe der Werte in `StepInputs` nach b), Rechtezähler für den Objektbefehl |
| `referenzanwendung/…/komposition/Basiskomposition.kt` | update | bindet die Handler |
| `blf/core/blf-engine/src/test/…/ObjectProcessObjectCommandsTest.kt` | neu | Fälle aus der Matrix, Liefer-Punkt 2 ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) |
| `blf/core/blf-rules/src/test/…/RuleCheckerTest.kt`, `blf/core/blf-catalog/src/test/…/RulePackageCatalogTest.kt`, `blf/testing/blf-testing/src/test/…/RuleActivationRejectionTest.kt`, `blf/core/blf-process/src/test/…/ProcessKernelTest.kt` | update | Übergabe, Aktivierung und Abweisung mit `PROCESS_DEFINITION_INVALID`, Werte in `StepInputs` |
| `referenzanwendung/src/durchstich/…/MutationRightsBackgroundPostgresTest.kt` samt Fixture und Modell | update | Liefer-Punkt 3 |
| `docs/user/regelpakete.md`, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md` | update | Nutzerdoku, Grenze des Durchstichs, Matrix |

Neue Varianten von `TypedValue` und `AttributeType` treffen jedes erschöpfende `when` über diese Typen; der Bestand
wird vor dem Code mit `grep -rln 'is TypedValue\.\|AttributeType\.' --include=*.kt blf iam referenzanwendung` gemessen
und hier als Gruppe nachgetragen, nicht je Datei begründet.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) liegt in `done/` (er
liefert `ObjectProcessRelationCommands`, die Bindung in `Basiskomposition` und den Aufbau des Durchstichs, auf denen
dieser Slice aufsetzt), und kein Slice in `in-progress/` ändert `ObjectComponent.kt`, `RuleChecker.kt` oder die
Dateien von `blf-api` aus §3.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung zu b) verlangt neue Varianten von
  `TypedValue` oder `AttributeType`, und die Messung aus §3 zeigt erschöpfende Fallunterscheidungen außerhalb von
  `blf-api`, `blf-rules`, `blf-catalog`, `blf-engine` und `blf-process`; dann schneidet der Planner die Werttypen als
  eigenen Slice vor diesem ab.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Zusage, die das Lastenheft nicht trägt (etwa eine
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
- Neue Werttypen in `blf-api` ändern einen öffentlichen Vertrag und den Signaturstand
  ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); ihr Umfang ist erst nach
  der Entscheidung zu b) messbar (Rückführung in §4).
- Ändert sich das Schema zwischen Aktivierung und Ausführung (a)), kann ein aktiviertes Paket bei der Ausführung auf
  ein fehlendes Attribut treffen; die Entscheidung legt den Ausgang fest, und die Matrix in §3 führt ihn als Zelle.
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
Fälle zu `NO_EFFECT` je Werttyp in Liefer-Punkt 2; `BEO-ALL/spec-luecke-ohne-traeger` (verkörpert) — die Lücke aus
slice-380 hat mit diesem Slice ihren Träger. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
