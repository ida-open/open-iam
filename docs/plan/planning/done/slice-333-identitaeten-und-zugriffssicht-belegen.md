# Slice slice-333: Identitäten und Zugriffssicht belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-539` (Untergrenzen, Historie); geprüft, nicht geändert: `SPEC-341` · `SPEC-337` ·
`SPEC-340` · `SPEC-346` · `SPEC-356` · `SPEC-253` · `SPEC-388` · `SPEC-345` · `SPEC-308` · `SPEC-424`.

**Verantwortlich:** Claude (Zweig `slice-333`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die geschützte Änderung der Identität in `open-iam-identity` und die Lesesicht der Zugriffe in
`open-iam-access` sind mit Unit-Tests zu `SPEC-341`, `SPEC-345`, `SPEC-308` und `SPEC-424` belegt.

**Ist und Ziel:** `open-iam-identity` 9,7 % (37 von 382 Zeilen, Untergrenze 5); `open-iam-access` 59,4 % (155 von 261
Zeilen, Untergrenze 55) im Bericht von `make coverage-check` auf `main` am 2026-12-10; ungedeckt im Gegenstand rund 224
Zeilen. Das Ist beim Start misst der Lauf neu, weil ein Slice derselben Module davor liegt. Ziel: `open-iam-identity`
erreicht mit diesem Slice mindestens 80 % der Zeilen aus `make test`; `open-iam-access` erreicht mit diesem Slice
mindestens 80 % der Zeilen aus `make test`. Gemessen wird allein `make test`; die Läufe mit Testumgebung zählen nicht
(Folge-ADR aus [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zu Identität, Verzeichnis und Ruhe — die trägt
  [slice-345](../done/slice-345-identitaet-und-verzeichnis-belegen.md).
- Keine neuen Anwendungsfälle von `open-iam-identity` und `open-iam-access` — die baut `wave-005-iam`; hier bekommt der
  vorhandene Code seine Fälle.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Geschützte Änderung: `IdentityMutationParticipant`, `IdentityMutationGuard`, `IdentityRevisions` und
      `RecordAssignmentRevision` haben Fälle zu `SPEC-341` und
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), mit jedem
      Fehlercode nach `SPEC-345`.
- [x] Zugriffssicht: `RecordEffectiveRoles`, `RoleResponsibilities`, `RecordPlannedAccess` und `AccessReadStore` haben
      Fälle zu `SPEC-308`, `SPEC-424` und [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
      darunter ein gespeicherter Eintrag in `owners`, aus dem `RoleOwnerPrincipal.read` keinen Principal liest: Der
      Fall prüft die Folge in `RoleResponsibilities` gegen die Spezifikation und wird rot, wenn `read` statt `null` zu
      liefern wirft (Mutation R07, Grenze der Äquivalenz aus
      [slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) §7); sagt
      die Spezifikation dazu nichts, nennt §7 die Spec-Lücke mit Träger.
- [x] Untergrenze: Die Zeilen von `open-iam-identity` und `open-iam-access` in `tools/repo/coverage/untergrenzen.txt`
      und `SPEC-539` sind nach der Sperrklinke
      ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes Vielfaches
      von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der Historie der
      Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
      `open-iam-identity` und `open-iam-access` liegen bei mindestens 80 % und Untergrenze 80, oder §7 nennt die
      Spec-Lücke mit Träger, die es verhindert.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `iam/application/open-iam-identity/src/test/`, `iam/application/open-iam-access/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
- [x] `make gates` grün. Die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), parallel zum Review. Der Diff hat keinen
      Auslöser nach `SPEC-542` Anm. 10 Nr. 7; die Closure fährt kein E2E (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `iam/application/open-iam-access/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |
| [`docs/plan/planning/open/slice-416-…`](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) | neu | Träger der Abweichung G1 und der Zellen ohne Festlegung (G2 bis G6) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `IdentityMutationParticipant` (71), `IdentityMutationGuard` (26), `RecordAssignmentRevision` (14),
  `IdentityRevisions` (11); `RecordEffectiveRoles` (35), `RoleResponsibilities` (32), `AccessReadStore` (18),
  `RecordPlannedAccess` (17). Die Liste ist der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der
  Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung über
  `make test` hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung
  der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Revision nicht erhöht; Wächter lässt eine
  Änderung über die Grenze des Mandanten zu; wirksame Rolle ohne Prüfung der Gültigkeit; in jeder Bedingung des Wächters
  jedes Glied einzeln.

### Plan des Laufs (Implementer, 2026-12-13)

**Gelesen wurden:** `SPEC-125` b), `SPEC-224` Nr. 1 und 2, `SPEC-253` Nr. 10 a) und d), `SPEC-337` Nr. 4 und 7,
`SPEC-338` Nr. 2, `SPEC-340` Nr. 1 bis 3, `SPEC-341` Nr. 1 c), Nr. 3 b), Nr. 5, Nr. 9 und Nr. 11, `SPEC-345`,
`SPEC-346` Nr. 10, `SPEC-356` Nr. 7, `SPEC-362` Nr. 4, `SPEC-386` Nr. 6, `SPEC-388` Nr. 1 e), `SPEC-308` Nr. 1,
`SPEC-424` Nr. 1, `SPEC-441` Nr. 2 e) und g), `SPEC-539`, `SPEC-545` Anm. 12, die Zeile `PSEUDONYMIZATION_UNAVAILABLE`
der Fehlercodes; [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Ruhende Beziehungen“;
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1,
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Ist beim Start** (Messdateien unter `stempel/` auf dem Startcommit, ausgewertet mit JaCoCo je Klasse):
`open-iam-identity` 268 von 390 Zeilen (68,7 %, Untergrenze 65), ungedeckt `IdentityMutationParticipant` (68),
`IdentityMutationGuard` (25), `IdentityRevisions` mit `RecordAssignmentRevision` (25), Rest 4 (darunter E8 von
[slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md)
); `open-iam-access` 272 von
313 Zeilen (86,9 %, Untergrenze 55), ungedeckt `RoleResponsibilities` (23), `AssignmentPeople` (10, nicht Gegenstand),
`AssignmentGate` (4), `AccessReadStore` (2), `RecordEffectiveRoles` und `RecordPlannedAccess` (je 1, Konstruktor mit
Voreinstellung). Die Zahlen aus §1 und die Klassenliste darüber sind damit überholt: `RecordEffectiveRoles`,
`RecordPlannedAccess` und die Seiten von `AccessReadStore` belegen schon die ISO-01-Kataloge in
`AccessSourcesContractTest`.

**Ist nach den Fällen** (Bericht von `make coverage-check` aus `make gates` auf dem Stand der Fälle):
`open-iam-identity` 385 von 390 Zeilen (98,7 %), Zweige 335 von 386, Untergrenze nach der Regel 95;
`open-iam-access` 295 von 313 Zeilen (94,2 %), Zweige 127 von 160, Untergrenze nach der Regel 90. Beide Werte stehen
in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`.
Nach der Nacharbeit zum Review: `open-iam-identity` 384 von 390 Zeilen (98,4 %, die Zeile zu
`PSEUDONYMIZATION_UNAVAILABLE` trägt kein Fall mehr, K G13), Zweige 335 von 386; `open-iam-access` 295 von 313
Zeilen (94,2 %), Zweige 128 von 160. Beide Untergrenzen halten.

**Doubles:** allein die gebundenen aus den `testFixtures` von `blf-testing` (`MemoryUnitOfWork`, `MemoryRecordStore`
mit der Schemaressource des Moduls, `MemoryRelationStore`, `MemoryObjectStore`), über `IdentityWelt` bzw.
`AccessMemory`. Beobachtung und Fehlereinspielung über Delegation an das gebundene Double: `RecordSicht` hält jeden
Aufruf an `RecordStore` mit Tabelle, Schlüssel und Sperrart fest, bevor sie weiterreicht, und meldet auf Wunsch ein
verlorenes Compare-and-Set; `AccessMemory` zählt jeden Aufruf an Satz- und Objektspeicher. `CatalogView`, der Zugang
der Relationsports und `RoleOwnerSource` sind Funktionstypen bzw. schmale Schnittstellen; der Fall gibt ihnen eine
Tabelle.

**Stufe:** alle neuen Fälle Unit nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a) im
Quellsatz `test` der beiden Module. **Testnähte:** keine. **Fall → Ziel:** kein Fall auf `main` entfällt oder zieht um;
der Fall W4 dieses Zweigs entfiel vor dem Merge (K G13).
**Tags:** jeder neue Fall trägt `@spec` nach `SPEC-545` Anm. 12 Nr. 1 am Fall, nicht an der Klasse; ein Tag steht
allein an einem Fall, der die genannte Stelle prüft, ein `LH-*`-Tag als Baustein ohne Kriterium. Eine Stelle, die der
Fall nur voraussetzt, nennt das KDoc ohne Tag.

**Neue Testquellen:** in `open-iam-identity` `RecordSicht`, `AssignmentRevisionTest` (Z-Zellen),
`MutationParticipantTest` (T-Zellen), `MutationGuardTest` (W-Zellen); in `open-iam-access`
`RoleResponsibilitiesContractTest` (V1 bis V4), dazu `AccessMemory.replaceObject`; `AccessSourcesContractTest` bekommt
V8.

#### Matrix der Stände

Erwartung je Zelle aus der genannten Stelle. **F** neuer Fall, **V** vorhandener Fall, **K** keine Festlegung, Träger
[slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
(G-Nummer), **A**
nach der Spezifikation nicht erreichbarer oder gleichwertiger Stand, mit Grund. Ein Zähler „erhöht“ heißt: nach den
Änderungen des Falls höher als vorher; wie oft und in welcher Phase, legen die Stellen außer für `advance` nicht fest
(G3).

Liefer-Punkt 1 — Zähler `assignmentRevision` (`RecordAssignmentRevision`, `advanceRevision`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| Z1 | erster und zweiter `advance`, eine Identität doppelt genannt | ohne Zeile 0, je genannter Identität um 1 | `SPEC-341` Nr. 11 b) | F |
| Z2 | drei Identitäten in ungeordneter Folge | ausschließliche Sperre je Identität, aufsteigend | `SPEC-341` Nr. 11 b) | F; welche Ordnung der UUID „aufsteigend“ meint: K G7 |
| Z3 | Compare-and-Set nicht gewährt, beim Anlegen und beim Erhöhen | `TransactionFailed` `CONFLICT`, kein Zähler geändert | `SPEC-341` Nr. 11 b), `SPEC-441` Nr. 2 e) | F |
| Z4 | Transaktion eines anderen Mandanten | `ScopeViolation`, kein Zähler | `SPEC-441` Nr. 2 g) | F |

Liefer-Punkt 1 — Teilnehmer (`IdentityMutationParticipant`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| T1 | Anlage einer Einheit, `lock` | Organisationszähler ausschließlich gesperrt und erhöht | `SPEC-337` Nr. 4, `SPEC-341` Nr. 5 | F |
| T2 | Löschen einer Einheit | in `lock` ausschließlich gesperrt, danach erhöht; kein `assignmentRevision` für die Einheit | `SPEC-337` Nr. 4, `SPEC-341` Nr. 9 | F |
| T3 | Löschen einer Identität | Organisationszähler und Zähler der Zuordnungen ausschließlich, danach Quellenzähler; erhöht beide und `assignmentRevision` | `SPEC-337` Nr. 4, `SPEC-346` Nr. 10, `SPEC-341` Nr. 9, `SPEC-386` Nr. 6 | F; Quellenzähler nicht erhöht: G1 (Abweichung) |
| T4 | Relation der Organisation angelegt, entfernt | Organisationszähler gesperrt und je Änderung erhöht; `assignmentRevision` der Enden, die Identitäten sind | `SPEC-337` Nr. 4, `SPEC-341` Nr. 9 | F |
| T5 | Benennung einer Verantwortlichen | Zähler der Zuordnungen ausschließlich gesperrt und erhöht; `assignmentRevision` beider Enden | `SPEC-346` Nr. 10, `SPEC-341` Nr. 9 | F |
| T6 | `lockBeforeObjects` mit Einheit und doppelt genannter Identität | je Identität einmal ausschließlich, aufsteigend; Einheit ohne Zähler | `SPEC-341` Nr. 11 b), `SPEC-386` Nr. 6 | F |
| T7 | Anlage von Identität und Einheit | Datensatz des Lebenszyklus allein für die Identität | `SPEC-224` Nr. 2, `SPEC-338` Nr. 2 | F |
| T8 | Anlage und Änderung einer Identität, Löschen einer Einheit: Sperren über T1 bis T3 hinaus | — | — | K G4 |
| T9 | Erhöhung in `applied` statt in `lock`; Erhöhung bei Änderung ohne Löschen | — | `SPEC-337` Nr. 4, `SPEC-341` Nr. 1 c) | K G3 (Lesart: gleichwertig, die Sperre hält ab `lock`) |
| T10 | Relation zu Identität in `DISABLED`/`LEFT`, `DELETED`, `ACTIVE`, `PLANNED`, `DISABLED`/`SECURITY_HOLD`, `DISABLED`/`TEMPORARY_ABSENCE`; entfernte Relation; `role_assignment`, `account_of` | Ruheeintrag mit Personen der beteiligten Identitäten und Zeitpunkt der Uhr allein für die ersten beiden | `SPEC-340` Nr. 1, Nr. 2 | F |
| T11 | `identity_unit`, `identity_manager`, andere verwaltete Relation, `identity_responsible` mit ausgetretener Dienstidentität | Eintrag für die ersten beiden und je ausgetretene beteiligte Identität, keiner für die verwaltete, bei der Verantwortlichen allein für sie mit ihrer Person | `SPEC-340` Nr. 1 a), d) | F |
| T12 | `rejected` je verwaltetem Typ und für einen fremden Typ | `ORGANISATION_CHANGE` bzw. `RESPONSIBLE_CHANGE` mit `MANAGED_WRITE`, ohne Felder des angestrebten Stands, sonst unverändert; fremder Typ unverändert | `SPEC-341` Nr. 3 b) | F; `relationTypeId` im Ereignis: K G8 |
| T13 | `rejected` in Transaktion eines anderen Mandanten | — | — | K G2 |
| T14 | Relation, zu der die Relationsports keinen Zugang nennen, beim Ruheeintrag | — | — | K G10 |
| T15 | Relation ohne Eintrag im Katalog; beteiligte Identität ohne Datensatz des Lebenszyklus | — | — | A: eine Relation entsteht allein mit registrierter Art (`SPEC-125` a)), jede Identität hat ihren Datensatz (`SPEC-224` Nr. 2) |

Liefer-Punkt 1 — Wächter (`IdentityMutationGuard`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| W1 | Anlage, Änderung, Löschen einer Einheit; Anlage und Entfernen jeder verwalteten Relation; nicht verwaltete Relation angelegt und entfernt | über `OBJECT_COMMAND` `MANAGED_TYPE_WRITE_REJECTED`, über `LEADING_MODULE` zulässig; nicht verwaltete zulässig | `SPEC-253` Nr. 10 d) | F |
| W2 | Löschen einer Identität mit ausgehender `identity_unit` und eingehender `identity_manager` | zulässig | `SPEC-125` b), `SPEC-337` Nr. 7 | F |
| W3 | verknüpfte Identität: geführtes Attribut geändert, entfernt, pseudonymisiert verglichen und ungleich, pseudonymisiert entfernt; nicht geführtes geändert; ohne Verknüpfung; Anlage; Löschen; anderer Typ mit derselben Kennung | `ATTRIBUTE_SOURCE_MANAGED` für die ersten vier, sonst zulässig | `SPEC-356` Nr. 7; das Löschen setzt `SPEC-362` Nr. 4 voraus, ohne Tag | F |
| W4 | pseudonymisiertes geführtes Attribut, Gleichheit nicht geprüft | — | `SPEC-356` Nr. 7 nennt keinen Code | K G13 |
| W5 | `isSourceManaged`: geführt, nicht geführt, anderer Typ, ohne Verknüpfung | allein das erste | `SPEC-356` Nr. 7 | F |
| W7 | `check` in Transaktion eines anderen Mandanten | — | `SPEC-366` Nr. 1 a) nennt keine Prüfung | K G9 |
| W6 | Fehlercodes nach `SPEC-345` | — | `SPEC-345` | A: keine der vier Klassen wirft einen Code aus `SPEC-345`; sie entstehen in den Use Cases (etwa `ORGANISATION_CYCLE`, `SPEC-337` Nr. 4). Die Codes des Wächters stehen in W1, W3, W4 |

Liefer-Punkt 2 — Zugriffssicht (`RoleResponsibilities`, `AccessReadStore`, `RecordEffectiveRoles`,
`RecordPlannedAccess`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| V1 | ISO-01 `responsibility-source` über die Doubles: Paare je Mandant, mehrere Principals eines Paars, unbekannte und mandantenfremde Kennung, abweichender Mandant | `dormant` genau dann, wenn alle ruhen; `count` je Paar; leer mit `count = 0`; `ScopeViolation` vor jedem Aufruf an den Objektspeicher | `SPEC-388` Nr. 1 e) (3), (4), Nr. 1, `SPEC-304` Nr. 1 | F |
| V2 | `rolesOf` über 101 Rollen | jede Rolle | `SPEC-388` Nr. 1 („Listen sind vollständig“) | F |
| V3 | Owner-Principal ohne zugeordnete Identität | kein Paar | `SPEC-388` Nr. 1 e) (3) | F |
| V4 | Rollenkennung ohne Form einer UUID | unbekannte Rolle, leer mit `count = 0` | `SPEC-388` Nr. 1 e) (4) | F |
| V5 | Eintrag in `owners`, den `RoleOwnerPrincipal.read` nicht liest (R07); Rolle ohne `owners` | — | — | K G5; der vorhandene Fall in `RoleResponsibilitiesTest` hält das Ist für die nicht kanonische Schreibweise |
| V6 | Rollenkennung in nicht kanonischer Schreibweise einer UUID | — | — | K G6 |
| V7 | Rollen- und Vormerkungsquelle: ISO-01, Gültigkeit am Beginn und Ende, unbekannte Identität, Zustandsfilter | nach dem Katalog | `SPEC-388` Nr. 1 e) (1), (2), (4) | V (`AccessSourcesContractTest`) |
| V8 | 101 Zuweisungen bzw. Vormerkungen einer Identität | `effective`, `unended` und `planned` je vollständig | `SPEC-388` Nr. 1, Nr. 1 e) (1), (2) | F |
| V9 | Zuweisung oder offene Anfrage auf eine Rolle, die im Lesestand fehlt | — | — | K G11 |
| V10 | Rollen- oder Vormerkungsquelle ohne gebundene Antragsverwaltung | — | — | K G12 |

#### Mutationen

Je tragender Bedingung jeder Teil, im Wegwerf-Arbeitsbaum des committeten Stands (4d240ba37) mit
`:open-iam-identity:test` bzw. `:open-iam-access:test`; die Spalte „Lauf“ nennt das beobachtete Ergebnis. Ein Lauf je
Mutation; M46 für `after == null` ein zweiter, weil die erste Form nicht kompilierte. Nach dem Review M59 bis M96 und
erneut M44 bis M49 auf dem Stand a7f0db594, in dem die Fälle zu Seiten (V8) und zum Wächter nachgearbeitet sind.

| Nr. | Stelle | Mutation | erwartet rot | Lauf |
|---|---|---|---|---|
| M1 | `RecordAssignmentRevision.advance` | `distinct` entfernt | Z1 | rot: Z1, T6 |
| M2 | `ordered` | Reihenfolge der Eingabe statt aufsteigend | Z2 | rot: Z2, T6 |
| M3 | `advanceRevision` | Sperre `SHARED` statt `EXCLUSIVE` | Z2 | rot: Z2, T1 |
| M4 | `advanceRevision` | Startwert 1 statt 0 | Z1 | rot: Z1, Z3 |
| M5 | `advanceRevision` | Schritt 2 statt 1 | Z1 | rot: Z1, Z3 |
| M6 | `advanceRevision` | verlorenes Compare-and-Set nicht gemeldet | Z3 | rot: Z3 |
| M7 | `advanceRevision` | `identity_id` beim Anlegen weggelassen | Z1 | rot: Z1, Z2, Z3, T3, T4, T5, T10, T11 |
| M8 | `advance` | `requireIdentityScope` entfernt | A: der Speicher weist ab (`SPEC-441` Nr. 2 g)) | grün, wie erwartet |
| M9 | `RecordAssignmentRevision.lock` | Sperre `SHARED` statt `EXCLUSIVE` | T6 | rot: T6 |
| M10 | `lockBeforeObjects` | Filter auf `identity` entfernt | T6 | rot: T6 |
| M11 | `lock` | Glied `deletesObject` in `deletesIdentity` entfernt | K G4 | grün, wie erwartet |
| M12 | `lock` | Glied `objectTypeId == IDENTITY` in `deletesIdentity` entfernt | K G4 | grün, wie erwartet |
| M13 | `lock` | Glied `createsObject` der Anlage einer Einheit entfernt | K G3 | grün, wie erwartet |
| M14 | `lock` | Glied `ORG_UNIT` der Anlage einer Einheit entfernt | K G3 | grün, wie erwartet |
| M15 | `lock` | Glied `ORG_UNIT` der Sperre des Organisationszählers entfernt | T2 | rot: T2 |
| M16 | `lock` | Glied `deletesIdentity` der Sperre des Organisationszählers entfernt | T3 | rot: T3 |
| M17 | `lock` | Glied der Relationen der Organisation entfernt | T4 | rot: T4 |
| M18 | `lock` | Glied `deletesIdentity` der ausschließlichen Sperre der Zuordnungen entfernt | T3 | rot: T3 |
| M19 | `lock` | Glied `identity_responsible` der ausschließlichen Sperre der Zuordnungen entfernt | T5 | rot: T5 |
| M20 | `lock` | gemeinsame Sperre der Zuordnungen bei Änderung entfernt | K G4 | grün, wie erwartet |
| M21 | `lock` | Sperre des Quellenzählers entfernt | T3 | rot: T3 |
| M22 | `applied` | Glied `typeId == IDENTITY` der gelöschten Identitäten entfernt | T2 | rot: T2, T4 |
| M23 | `applied` | Glied `after == null` der gelöschten Identitäten entfernt | K G3 | grün, wie erwartet |
| M24 | `applied` | Glied `after == null` der gelöschten Einheit entfernt | K G3 | grün, wie erwartet |
| M25 | `applied` | Glied `org_unit` der gelöschten Einheit entfernt | K G3 | grün, wie erwartet |
| M26 | `applied` | Glied der Relationen der Organisation entfernt | T4 | rot: T4 |
| M27 | `applied` | Glied gelöschte Identität beim Organisationszähler entfernt | T3 | rot: T3 |
| M28 | `applied` | je Glied des Zählers der Zuordnungen entfernt: gelöschte Identität, `identity_responsible` | T3, T5 | je Glied rot: gelöschte Identität T3; `identity_responsible` T5 |
| M29 | `applied` | je Teil von `advance` entfernt: Enden der Relationen, gelöschte Identitäten | T4, T3 | je Teil rot: Enden T4, T5; gelöschte Identitäten T3 |
| M30 | `applied` | Ruheeintrag auch für entfernte Relationen | T10 | rot: T10 |
| M31 | `recordDormancy` | Ausschluss `role_assignment`, `account_of` entfernt | A: beide sind verwaltet und keine Relation mit Ruheeintrag (`SPEC-253` Nr. 10 a), `SPEC-340` Nr. 1 a)), der Ausschluss der verwalteten greift | grün, wie erwartet |
| M32 | `recordDormancy` | je Glied des Ausschlusses verwalteter Relationen entfernt | T11 | je Glied rot: `managed` T10 (die nicht verwaltete Relation verliert ihren Eintrag); Ruhe-Relationen T11 |
| M33 | `recordDormancy` | Verantwortliche nicht allein: alle beteiligten Identitäten | T11 | rot: T11 |
| M34 | `recordDormancy` | Glied `DELETED` entfernt | T10 | rot: T10 |
| M35 | `recordDormancy` | Glied `DISABLED` entfernt | A: `LEFT` steht allein bei `DISABLED` und `DELETED` (`SPEC-224` Nr. 1) | grün, wie erwartet |
| M36 | `recordDormancy` | Glied `LEFT` entfernt | T10 | rot: T10 |
| M37 | `recordDormancy` | Personen allein der betroffenen Identität | T10 | rot: T10 |
| M38 | `recordDormancy` | fester Zeitpunkt statt Uhr | T10 | rot: T10 |
| M39 | `identities` | je Filter entfernt: Quelle, Ziel | T10, T2 | je Filter rot: Quelle T10; Ziel T4 (statt T2: die gelöschte Einheit des Falls T2 hat keine Relation) |
| M40 | `rejected` | je Zweig vertauscht bzw. entfernt: `identity_responsible`, Organisation, fremder Typ; `transition` | T12 | je Teil rot: T12 |
| M41 | `rejected` | `requireIdentityScope` entfernt | K G2 | grün, wie erwartet |
| M42 | `lock` | `requireIdentityScope` entfernt | A: der Speicher weist ab (`SPEC-441` Nr. 2 g)) | grün, wie erwartet |
| M43 | `check` | Glied `OBJECT_COMMAND` entfernt | W1 | rot: W1 |
| M44 | `touchesManagedData` | je Teil entfernt: Einheit, angelegte, entfernte Relation | W1 | je Teil rot: W1 |
| M45 | `touchesManagedData` | je Glied der Kaskade entfernt: Quelle, Ziel | W2 | je Glied rot: W2 |
| M46 | `check` | je Glied des Übergehens entfernt: `before == null`, `after == null`, Typ | W3 | je Glied rot: `before == null` W1, W3; `after == null` W2, W3 (als Abbruch ohne Nachher, die bloße Streichung kompiliert nicht); Typ W3 |
| M47 | `check` | Vergleich `former == proposed` entfernt | W3 | rot: W3, W4; nach der Nacharbeit rot: W3 |
| M48 | `check` | je Glied der Pseudonym-Bedingung entfernt: `PseudonymizedValue`, `proposed != null`, `!in compared` | W3 | je Glied rot: `PseudonymizedValue` W3; `proposed != null` W4, nach der Nacharbeit W3; `!in compared` W3 |
| M49 | `isSourceManaged` | Glied des Typs entfernt | W5 | rot: W5 |
| M50 | `RoleResponsibilities` | `requireAccessScope` je Operation entfernt | V1 | je Operation rot: V1 |
| M51 | `rolesOf` | Prüfung `hasIdentity` entfernt | A: das Ergebnis ist ohne sie gleich, keine Rolle nennt die Identität | grün, wie erwartet |
| M52 | `roles` | Seitenbedingung `==` durch `>` | V2 | rot: V2 |
| M53 | `owners` | `dormant` mit `any` statt `all` | V1 | rot: V1 |
| M54 | `owners` | Paare nicht je Identität zusammengefasst | V1 | rot: V1 |
| M55 | `owners` | Principal ohne Identität als Fehler | V3 | rot: V3 |
| M56 | `RoleOwnerPrincipal.read` | wirft statt `null` (R07) | K G5; rot durch den vorhandenen Fall in `RoleResponsibilitiesTest` | je Form: Parsefehler wirft grün (kein Fall liest einen unlesbaren Eintrag); `null` wirft rot durch den vorhandenen Fall |
| M57 | `AccessReadStore.role` | `IllegalArgumentException` nicht abgefangen | V4 | rot: V4 |
| M58 | `AccessReadStore.role` | Vergleich der kanonischen Schreibweise entfernt | K G6 | grün, wie erwartet |
| M59 | `accessRows` | allein die erste Seite (`after = null`) | V8 | rot: V8 (`effective`, `unended`, `planned`) |
| M60 | `accessRows` | Abfrage ohne Kennung der Identität | V7 | rot: V7 |
| M61 | `hasIdentity` | Vergleich umgekehrt | V7 | rot: V7, V8 |
| M62 | `effective` | `validFrom <= at` durch `<` | V7 | rot: V7 |
| M63 | `effective` | `at < validTo` durch `<=` | V7 | rot: V7 |
| M64 | `effective` | unbefristete Zuweisung ausgeschlossen | V7 | rot: V7, V8 |
| M65 | `effective` | Glied `validFrom` entfernt | V7 | rot: V7 |
| M66 | `effective` | Glied `validTo` entfernt | V7 | rot: V7 |
| M67 | `effective` | Prüfung `hasIdentity` entfernt | A: ohne Identität keine Zeilen; das Ergebnis ist gleich | grün, wie erwartet |
| M68 | `unended` | Prüfung `hasIdentity` entfernt | A: wie M67, offene Anfragen nennen allein Identitäten des Mandanten | grün, wie erwartet |
| M69 | `entries` | Filter `ENDED` entfernt | V | rot: V („Rollenquelle übergeht beendete Zuweisungen“) |
| M70 | `unended` | offene Anfragen weggelassen | V7 | rot: V7 |
| M71 | `effective` | `requireAccessScope` entfernt | V7 | rot: V7 |
| M72 | `unended` | `requireAccessScope` entfernt | V7 | rot: V7 |
| M73 | `effective` | Berechtigungen der Rolle nicht übernommen | V7 | rot: V7, V |
| M74 | `planned` | `requireAccessScope` entfernt | V7 | rot: V7 |
| M75 | `planned` | Prüfung `hasIdentity` entfernt | A: wie M67 | grün, wie erwartet |
| M76 | `planned` | Filter `SCHEDULED` durch „nicht `ENDED`“ | V | rot: V („Vormerkungsquelle liefert allein geplante …“) |
| M77 | `planned` | `at < validTo` durch `<=` | V | rot: V |
| M78 | `planned` | ohne Ende ausgeschlossen | V | rot: V, V7, V8 |
| M79 | `planned` | `distinct` entfernt | V7 | rot: V7 |
| M80 | `planned` | offene Anfragen weggelassen | V7 | rot: V7 |
| M81 | `planned` | `excludedRequestId` nicht weitergereicht | V7 | rot: V7 |
| M82 | `owners` | unlesbarer Eintrag übergangen statt Fehler | K G5 | rot durch den vorhandenen Fall in `RoleResponsibilitiesTest`, dessen Erwartung keine Stelle trägt |
| M83 | `rolesOf` | Paar einer anderen Identität | V1 | rot: V1 |
| M84 | `ordered` | `sorted()` statt Textform | K G7 | grün, wie erwartet |
| M85 | `rejected` | `relationTypeId` auf `null` | K G8 | grün, wie erwartet |
| M86 | `check` | `requireIdentityScope` entfernt | K G9 | grün, wie erwartet |
| M87 | `isSourceManaged` | `requireIdentityScope` entfernt | A: der Speicher weist ab (`SPEC-441` Nr. 2 g)) | grün, wie erwartet |
| M88 | `touchesManagedData` | Glied der verwalteten Art bei entfernten Relationen entfernt | W1 | rot: W1 |
| M89 | `check` | verglichene Attribute unter falschem Objektbezug gelesen | W3 | rot: W3 |
| M90 | `RecordAssignmentRevision.lock` | `requireIdentityScope` entfernt | A: der Speicher weist ab | grün, wie erwartet |
| M91 | `advanceRevision` | ohne Zeile nie anlegen | Z1 | rot: Z1, Z2, Z3 |
| M92 | `advanceRevision` | Compare-and-Set mit dem neuen statt dem alten Wert | Z1 | rot: Z1, T3 |
| M93 | `applied` | `super.applied` entfernt (kein Datensatz des Lebenszyklus) | T7 | rot: T7 |
| M94 | `recordDormancy` | Relation ohne Katalogeintrag als Fehler | A: T15 | grün, wie erwartet |
| M95 | `recordDormancy` | ohne Zugang der Relationsports als verwaltet | K G10 | grün, wie erwartet |
| M96 | `check` | `ATTRIBUTE_SOURCE_MANAGED` statt `PSEUDONYMIZATION_UNAVAILABLE` | K G13 | grün, wie erwartet |

#### Zeilen und Zweige ohne Fall

Je nicht gedeckter Zeile oder nicht genommenem Zweig der berührten Klassen in den Messdateien von `make test` ein Grund
(A) oder ein Träger in slice-416 (K); jede andere Zeile trägt ein Fall der Matrix.

| Klasse | Stelle | Grund |
|---|---|---|
| `RecordAssignmentRevision` | `version?.value` ohne Wert | A: eine bestehende Zeile trägt ihre Version (`SPEC-341` Nr. 11 b)) |
| `IdentityMutationParticipant` | Sperren bei Anlage und Änderung einer Identität | K G4 |
| `IdentityMutationParticipant` | Erhöhung bei Änderung ohne Löschen | K G3 |
| `IdentityMutationParticipant` | Relation ohne Katalogeintrag; Identität ohne Datensatz des Lebenszyklus | A: T15 |
| `IdentityMutationParticipant` | Relation ohne Zugang der Relationsports | K G10 |
| `IdentityMutationParticipant` | Konstanten des Begleitobjekts | A: kein Zweig, Zeile ohne Verhalten |
| `IdentityMutationGuard` | pseudonymisierter Wert ohne geprüfte Gleichheit | K G13 |
| `IdentityMutationGuard` | weder Vorher noch Nachher | A: ein `PlannedObjectChange` hat wenigstens eine Seite |
| `AccessReadStore` | Rollenkennung in nicht kanonischer Schreibweise | K G6 |
| `RecordEffectiveRoles`, `RecordPlannedAccess` | Erzeugung ohne Antragsverwaltung | K G12 |
| `RecordEffectiveRoles` | Rolle fehlt im Lesestand | K G11 |
| `RoleResponsibilities` | Rolle ohne Objekt; leere Seite | A: `rolesOf` liest allein Rollen aus dem Bestand derselben Transaktion |
| `RoleResponsibilities` | `owners` fehlt oder unlesbar | K G5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-345](../done/slice-345-identitaet-und-verzeichnis-belegen.md)
liegt in `done/`; kein anderer Slice dieser Welle hält
`in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-300 (liegt am 2026-12-10 in
`in-progress/`), slice-057, slice-246 für `open-iam-access`), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `open-iam-identity` und
`open-iam-access` mindestens 80 % der Zeilen oder §7 nennt die Spec-Lücke, die es verhindert, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang: entfallen.** `make coverage-check` meldet
  `open-iam-identity` mit 98,4 % (384/390) und `open-iam-access` mit 94,2 % (295/313); die ungedeckten Zeilen tragen
  Grund A oder einen Träger in slice-416 (K), das Ziel hing an keiner von ihnen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang: eingetreten, Träger
  [slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) G1.** Das
  Löschen einer Identität erhöht `iam_source_revision` nicht, `SPEC-362` Nr. 4 verlangt es; kein Fall hält das Ist
  fest. Das Modul erreichte das Ziel, ohne dass G1 entschieden ist.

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

**Lieferung.** Fälle zu `SPEC-341`, `SPEC-345`, `SPEC-308` und `SPEC-424` in den Quellsätzen `test` von
`open-iam-identity` und `open-iam-access`; kein Hauptcode, keine Testnaht. `make coverage-check` auf dem Stand vor dem
Merge von `main` (Lauf des Verifiers): `open-iam-identity` 98,4 % Zeilen (384/390), Untergrenze nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 95; `open-iam-access`
94,2 % (295/313), Untergrenze 90; `SPEC-539`, die Zeile in `tools/repo/coverage/untergrenzen.txt` und die Historie
tragen sie. Der Merge von `main` ändert weder `src/main` noch `src/test` der beiden Module (V-2 der Verifikation), die
Messwerte bleiben.

**Reiner Test-Slice.** `git diff --stat` vom Startstand `d2ffa4f1c` bis zum Kopf vor dem Merge (`4b4e281ed`), ohne
`stempel/`: 13 Dateien, 1638 Zeilen hinzu, 4 weg; darunter sieben Testquellen unter `src/test/` der beiden Module
(`AccessMemory`, `AccessSourcesContractTest`, `RoleResponsibilitiesContractTest`, `AssignmentRevisionTest`,
`MutationGuardTest`, `MutationParticipantTest`, `RecordSicht`), `spec/specification.md` (3 Zeilen: `SPEC-539` und
Historie), `tools/repo/coverage/untergrenzen.txt` (2 Zeilen), Plan, `slice-416`, Review und Verifikation; `stempel/`
trägt die Stempel und Messdateien von `make test`. Kein Pfad unter `src/main`.

**E2E.** Kein Lauf. Die DoD-Zeile „Die Closure fährt die bestehenden E2E-Targets“ sagt mehr zu, als `SPEC-542` Anm. 10
Nr. 7 verlangt (V-1 der Verifikation): Der Diff, der nach `main` geht (`git diff --name-only main..HEAD` nach dem Merge
von `main`), ändert nichts unter `referenzanwendung/`, keine Datei unter `tools/repo/` außer der Datendatei
`tools/repo/coverage/untergrenzen.txt`, die kein E2E-Target ruft, und keinen Rahmen nach `SPEC-513` Anm. 6 Satz 3;
`src/test/` eines Moduls löst nach Nr. 7 nichts aus. Kein Auslöser, also kein E2E auf dem Stand, der nach `main` geht.
Die Stempel der Integrations- und Generator-Einheiten sind gültig (`make stempel-check` auf dem Stand nach dem Merge:
Exit 0).

**Spec-Lücken mit Träger.** Dreizehn Stellen, an denen der Code etwas tut, das die Spezifikation nicht oder anders
festlegt, stehen in
[slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
(G1 bis G13), je mit Bezug, Fallzeile und Entscheidung des Architects. G1 ist eine Abweichung (das Löschen einer
Identität erhöht den Quellenzähler nicht, `SPEC-362` Nr. 4), G2 bis G13 sind Zellen ohne Festlegung. Zu den
Zusagen der DoD: G5 trägt die Mutation R07 aus der DoD (ein Eintrag in `owners`, aus dem `RoleOwnerPrincipal.read`
keinen Principal liest): `SPEC-388` Nr. 1 e) nennt die Folge nicht, die DoD lässt dann die Spec-Lücke mit Träger zu;
M56 und M82 werden durch den vorhandenen Fall in `RoleResponsibilitiesTest` rot, dessen Erwartung keine Stelle trägt
(V-3 der Verifikation). G7 (Ordnung der Zähler nach Textform oder anderer Ordnung der UUID; Verhältnis zur Sperrfolge
von `DesiredStateRecorder` in `open-iam-provisioning`) und G13 (`PSEUDONYMIZATION_UNAVAILABLE` oder
`ATTRIBUTE_SOURCE_MANAGED` bei fehlender geprüfter Gleichheit eines pseudonymisierten Werts, `SPEC-356` Nr. 7) stammen
aus der Nacharbeit zum Review und haben ihren Träger in slice-416; G7 trägt nach dem Quelltext kein Risiko einer
Verklemmung (Nachschau des Reviews).

**Review und Verifikation.** Review samt Nachschau
[2026-12-13-slice-333-review](../../../reviews/2026-12-13-slice-333-review.md): kein HIGH, zwei MEDIUM (F-1, F-2) und
ein LOW (F-3), alle geschlossen, die Nachschau nicht blockierend. Verifikation
[2026-12-13-slice-333-verifikation](../../../reviews/2026-12-13-slice-333-verifikation.md): bestanden, nicht
blockierend; V-1 bis V-4 sind hier aufgenommen (E2E, Merge von `main`, G5, 98,4 statt 98,5 %). Der Validator entfällt:
interne Testabdeckung ohne Nutzerwert.

**Finding-Klassen und Lerneintrag.** Beide MEDIUM sind keine neuen Klassen. F-1 ist
`BEO-ALL/tragende-stelle-ohne-fall` (mit diesem Slice 129 Belege; die Klasse ist verkörpert): Die erste
Mutationstabelle führte Zeilen je Zelle der Matrix (M1 bis M58) und ließ Hauptcode-Stellen aus, die keine Zelle
trug (`accessRows`, `RecordEffectiveRoles`, `RecordPlannedAccess`); erst das Review mit Mutant `after = null` zeigte es,
die Nachschau trug M59 bis M96 nach. F-2 ist `BEO-ALL/kriteriums-tag-an-einem-baustein-fall` (jetzt 2 Belege, offen),
hier als Variante: Der Tag nannte eine Stelle der Spezifikation (`SPEC-362` Nr. 4 b)), keine `LH-*` mit Kriterium; die
Matrix zählte die Stelle als bestanden, obwohl der Fall allein das Zulassen des Löschens prüfte. V-1 ist
`BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` (jetzt 2 Belege, offen). Der Lerneintrag ist die **benannte
Spec-Lücke**: G1 bis G13 mit Träger slice-416; keine Regel ist mit diesem Slice neu verkörpert, kein Sensor kommt
hinzu. Für die Wellen-Closure: Die Prosa-Form für „tragende Stelle ohne Fall“ ist ausgeschöpft (Eintrag in
`BEO-ALL/tragende-stelle-ohne-fall`), ein Mutationswerkzeug als Gate ist die offene Entscheidung des Menschen; hier
hätte es F-1 und F-3 gefangen.

**Beobachtungs-Register.** Je ein Beleg `evidence/slice-333.md` in `BEO-ALL/tragende-stelle-ohne-fall` (F-1, F-3),
`BEO-ALL/kriteriums-tag-an-einem-baustein-fall` (F-2) und `BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` (V-1).
Keine neue Beobachtung.

**Welle.** [wave-011-testabdeckung](../wave-011-testabdeckung.md) führt Nr. 8 mit den Ergebnissen und slice-416 als
Folge-Slice in der Tabelle; die Prüfung der drei Paarungen ist Sache der Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
