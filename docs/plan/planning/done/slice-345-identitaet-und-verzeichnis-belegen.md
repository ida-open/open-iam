# Slice slice-345: Identität und Verzeichnis belegen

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
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) ·
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-224` (Lebenszyklus) · `SPEC-338` · `SPEC-340` (ruhende Beziehungen) · `SPEC-341` ·
`SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-345`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Identität, Verzeichnissicht und ruhende Beziehungen in `open-iam-identity` sind mit Unit-Tests zu `SPEC-224`,
`SPEC-338` und `SPEC-340` belegt.

**Ist und Ziel:** `open-iam-identity` 9,7 % (37 von 382 Zeilen, Untergrenze 5) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 219 Zeilen. Ziel: `open-iam-identity` hebt seine Untergrenze nach der
Sperrklinke; 80 % erreicht es mit
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md). Gemessen wird allein
`make test`; die Läufe mit Testumgebung zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zu geschützter Änderung und Revisionen der Identität — die trägt
  [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md);
  `open-iam-identity` erreicht das Ziel mit ihm.
- Keine neuen Anwendungsfälle von `open-iam-identity` — die baut `wave-005-iam`; hier bekommt der vorhandene Code seine
  Fälle.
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

- [x] Identität: `RecordPrincipalIdentity`, `PrincipalRecords`, `PrincipalKeys`, `PersonCreation` und
      `OrganisationRootCreation` haben Fälle zu `SPEC-224`, `SPEC-338`,
      [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
      [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten).
- [x] Verzeichnis und Ruhe: `RecordIdentityDirectory`, `RecordDormancy`, `RecordSourceAttributes` und
      `ActorMembershipView` haben Fälle zu `SPEC-340`, `SPEC-341` und
      [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte).
- [x] Untergrenze: Die Zeilen von `open-iam-identity` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach
      der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:
      größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in
      der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `iam/application/open-iam-identity/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein die Testnähte aus §3.
- [x] `make gates` grün. E2E-Targets fährt die Closure nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) nur, wenn der Diff nach dem letzten Merge
      von `main` einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ändert; §7 nennt den Befund.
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
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |
| [`docs/plan/planning/open/slice-413-…`](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) | neu | Träger der Abweichung E1, der Zellen ohne Festlegung (E2 bis E7) und der Zeile ohne Fall (E8, aus der Verifikation) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `RecordPrincipalIdentity` (49), `RecordDormancy` (42), `PrincipalRecords` mit Hilfsfunktionen (35),
  `RecordIdentityDirectory` (25), `RecordSourceAttributes` (19), `PrincipalKeys` (15), `OrganisationRootCreation` (15),
  `PersonCreation` (11), `ActorMembershipView` (8). Die Liste ist der Ausgang, nicht die Grenze: §1 hält die Abgrenzung,
  die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung über
  `make test` hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung
  der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Ruhende Beziehung zählt als wirksam; Übergang
  des Lebenszyklus ohne Prüfung des Ausgangszustands; Dienstidentität ohne Verantwortliche angelegt; in jeder
  Übergangsbedingung jedes Glied einzeln.

### Plan des Laufs (Implementer, 2026-12-13)

**Gelesen wurden:** `SPEC-224` Nr. 1 bis 3, `SPEC-337` Nr. 1 bis 3, `SPEC-338`, `SPEC-339` Nr. 2 und Nr. 3 a),
`SPEC-340`, `SPEC-341` Nr. 1 bis 3, `SPEC-346` Nr. 1 bis 4, `SPEC-348` Nr. 1 bis 7, `SPEC-356` Nr. 1 und Nr. 7,
`SPEC-382` Nr. 1 c), `SPEC-440` Nr. 6, `SPEC-231`, `SPEC-537` Anm. 8, `SPEC-539`, `SPEC-545` Anm. 12;
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Ruhende Beziehungen“ und „Zeitzone“,
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b), c);
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1,
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Ist beim Start:** 37 von 382 Zeilen (9,7 %, Untergrenze 5) nach §1; die Zahl beim Closure-Stand misst
`make gates`. **Ist nach den Fällen:** 268 von 390 Zeilen (68,7 %), Zweige 188 von 386, im Bericht von
`make coverage-check` aus `make gates` auf dem Stand der Fälle; die Untergrenze nach der Regel ist 65. Gegenstand nach
Klassen wie oben; `IdentityMutationParticipant`, `IdentityMutationGuard`,
`IdentityRevisions` und `IdentityLifecycleRecorder` gehören
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md).

**Doubles:** allein die gebundenen aus den `testFixtures` von `blf-testing` (`MemoryUnitOfWork`, `MemoryRecordStore`
mit der Schemaressource des Moduls, `MemoryRelationStore`, `MemoryLookupKeys`). Beobachtung und Fehlereinspielung
über Delegation an das gebundene Double: eine Sicht von `LookupKeyProvider`, die die Eingabe von `mac` festhält, und
eine Sicht von `RecordStore`, deren `update` einen verlorenen Compare-and-Set meldet. Der gebundene Eingang
`BoundObjectCreator` der Anlage ist ein Funktionstyp; der Fall gibt ihm ein Lambda, das Aufruf und Ergebnis festhält.

**Stufe:** alle neuen Fälle Unit nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a) im
Quellsatz `test` von `open-iam-identity`. **Testnähte:** keine. **Fall → Ziel:** kein Fall entfällt oder zieht um.
**Tags:** jeder neue Fall trägt `@spec` nach `SPEC-545` Anm. 12 Nr. 1 an Klasse oder Fall.

**Neue Testquellen** (`iam/application/open-iam-identity/src/test/kotlin/…/iam/identity/`): `IdentityWelt` (Aufbau
von Mandant, Identität, Zuordnung und Ruheeintrag über die Doubles), `PrincipalResolutionTest` (I-Zellen),
`PrincipalLookupTest` (S-Zellen), `SamePersonTest` (P-Zellen), `ModuleCreationTest` (A-Zellen), `DormancyTest`
(R-Zellen), `RecordSourceAttributesTest` (Q-Zellen); `RecordIdentityDirectoryTest` bekommt V-Zellen.

#### Matrix der Stände

Erwartung je Zelle aus der genannten Stelle. **F** neuer Fall, **V** vorhandener Fall, **K** keine Festlegung, Träger
[slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md)
(E-Nummer), **A** nach der
Spezifikation nicht erreichbarer Stand, mit Grund.

Liefer-Punkt 1 — Auflösung und Bedingung (`resolve`, `requireDecisive`, `actorRecord`, `assignedIdentity`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| I1 | Principal mit `issuer = "system"`, mit Zeile | `ACCESS_DENIED` | `SPEC-346` Nr. 1 a), Nr. 3 | F |
| I2 | ohne Zeile, ohne Angabe | keine Identität; `requireDecisive` `IDENTITY_CONTEXT_MISSING` | `SPEC-346` Nr. 3 d), `SPEC-348` Nr. 2 | F |
| I3 | ohne Zeile, mit Angabe | `IDENTITY_CONTEXT_MISMATCH` | `SPEC-346` Nr. 3 b) | F |
| I4 | Zeile auf aktive Person, Angabe gleich bzw. fehlend | Identität, Art `PERSON`, aktiv; Bedingung erfüllt | `SPEC-346` Nr. 3 d), `SPEC-348` Nr. 2 | F |
| I5 | Zeile auf aktive Person, Angabe einer anderen | `IDENTITY_CONTEXT_MISMATCH` | `SPEC-346` Nr. 3 b) | F |
| I6 | Zeile auf eine Identität ohne Datensatz, Angabe einer anderen | `IDENTITY_CONTEXT_MISMATCH` vor c) | `SPEC-346` Nr. 3 Satz 3 | F |
| I7 | Zeile auf eine Identität ohne Datensatz | `ACCESS_DENIED`, auch `requireDecisive` | `SPEC-346` Nr. 3 c) | F |
| I8 | Zeile ohne Aussteller und Kennung (nach dem Löschen) | `ACCESS_DENIED` | `SPEC-346` Nr. 1 c), Nr. 3 a), c) | F |
| I9 | Person `PLANNED`, `DISABLED` je Grund, mit fälligem Austritt | nicht aktiv; `requireDecisive` `ACCESS_DENIED` | `SPEC-382` Nr. 1 c), `SPEC-348` Nr. 2 | F |
| I10 | Dienstidentität `ACTIVE` | Art `SERVICE`, aktiv; `requireDecisive` `ACCESS_DENIED` | `SPEC-338` Nr. 9, `SPEC-348` Nr. 2 | F |
| I11 | Person `DELETED` | `requireDecisive` `ACCESS_DENIED` | `SPEC-348` Nr. 2 | F; `resolve` und Person: K E1 |
| I12 | Austritt in der Zone des Mandanten (`Europe/Berlin`), eine Nanosekunde vor und am Beginn des Folgetags | aktiv bzw. nicht aktiv | `SPEC-339` Nr. 2, Nr. 3 a), `SPEC-231` | F |
| I13 | `actorRecord`: Zeile auf Dienstidentität mit Verantwortlicher; ohne Zeile | Identität und Person der Verantwortlichen; ohne beide | `SPEC-348` Nr. 4, Nr. 5 | F |
| I14 | `assignedIdentity`: Zeile auf `DISABLED`, ohne Zeile, Zeile nach dem Löschen, ohne Datensatz | die Identität; dreimal keine | `SPEC-346` Nr. 1 c), `SPEC-340` Nr. 3 c) | F; `DELETED`: K E1 |
| I15 | Zeitzone des Mandanten fehlt oder ist unbekannt | — | — | V (fehlt), K E2 |

Liefer-Punkt 1 — Suchschlüssel und Zeile (`PrincipalKeys`, `PrincipalRecords`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| S1 | Suchschlüssel eines Principals | `mac` unter `keyId` über `["principal-link", tenantId, issuer, principalId]` | `SPEC-346` Nr. 2 | F |
| S2 | Zeile mit (`issuer`, `principalId`) und Zeilen ohne Aussteller unter nicht lesbarer `keyId` | die Zeile, ohne Schlüssel | `SPEC-346` Nr. 3 a) | F |
| S3 | ohne Zeile, ohne Zeilen ohne Aussteller, Port nicht erreichbar | keine Identität | `SPEC-346` Nr. 2 b), Nr. 3 a) | F |
| S4 | ohne Zeile, Zeile ohne Aussteller unter nicht lesbarer `keyId` | `PRINCIPAL_KEY_UNAVAILABLE` | `SPEC-346` Nr. 2 b) | F |
| S5 | ohne Zeile, Zeile ohne Aussteller, Port nicht erreichbar | `PRINCIPAL_KEY_UNAVAILABLE` | `SPEC-346` Nr. 2 b) | F |
| S6 | Zeile ohne Aussteller unter der älteren von zwei lesbaren `keyId` | gefunden über ihren Schlüssel | `SPEC-346` Nr. 3 a) | F |
| S7 | Zeile, deren Suchwert dem Principal gleicht, mit anderem Paar | nicht seine Zeile | `SPEC-346` Nr. 1 a), Nr. 3 a) | F |
| S8 | 100 Zeilen ohne Aussteller unter lesbarer, eine weitere unter nicht lesbarer `keyId` | `PRINCIPAL_KEY_UNAVAILABLE` | `SPEC-346` Nr. 2 b) | F |
| S9 | `mac` mit anderer Länge als 32 Bytes; Principal ohne UTF-8-Form | — | — | K E3, E4 |

Liefer-Punkt 1 — dieselbe Person (`samePerson`, `belongsTo`, `identitiesOfActors`, `ActorMembershipView`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| P1 | derselbe Principal, ohne Zeile | dieselbe Person | `SPEC-348` Nr. 5 | F |
| P2 | zwei Principals desselben Ausstellers, verschiedene Personen | nicht dieselbe | `SPEC-348` Nr. 5 | F |
| P3 | Principal der Dienstidentität und Principal ihrer Verantwortlichen | dieselbe | `SPEC-348` Nr. 5, `SPEC-338` Nr. 9 | F |
| P4 | je Glied der Personen eines `ActorRecord` (`personId`, heutige Person von `identityId`, Zeile, Zeile nach dem Löschen) | dieselbe über genau dieses Glied | `SPEC-348` Nr. 5 | F |
| P5 | Dienstidentität ohne Verantwortliche | nicht dieselbe wie eine andere Person | `SPEC-348` Nr. 5 | F |
| P6 | `belongsTo` über heutige Person, über früheren Stand, über keinen | wahr, wahr, falsch | `SPEC-348` Nr. 6 | F |
| P7 | `identitiesOfActors` ohne Änderung | vorher gleich nachher, Person → Identitäten | `SPEC-348` Nr. 7 a) | F |
| P8 | Änderung der Person einer Identität; Identität nachher ohne Person | nachher ohne bzw. bei der neuen Person | `SPEC-348` Nr. 7 a) | F |
| P9 | Änderung der Zuordnung eines Principals | vorher leer, nachher die Person | `SPEC-348` Nr. 7 a) | F |
| P10 | `personId` ohne geführte Identität; mehrere Handelnde | leere Gruppe; Reihenfolge der Handelnden | `SPEC-348` Nr. 7 a) | F |
| P11 | Person mit 101 Dienstidentitäten | alle 101 und sie selbst | `SPEC-348` Nr. 5, Nr. 7 a) | F |
| P12 | Transaktion eines anderen Mandanten | `ScopeViolation` vor jedem Aufruf eines Speichers oder des Ports | `SPEC-348` Nr. 7 a) | F |

Liefer-Punkt 1 — Anlage (`PersonCreation`, `OrganisationRootCreation`):

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| A1 | Anlage einer Person | Typ `identity`, Werte unverändert an die Objektkomponente, Kennung und Version zurück | `SPEC-338` Nr. 2 | F |
| A2 | Anlage einer Einheit ohne übergeordnete | Typ `org_unit`, `name`, Berechtigung `organisation.manage`, Ergebnis | `SPEC-337` Nr. 1 bis 3 | F |
| A3 | Audit der Anlage, ausgeführt bzw. abgewiesen | nach Erfolg `ORGANISATION_CHANGE`, `CREATE_UNIT`, `unitId`, ohne `parentUnitId`; abgewiesen — | `SPEC-341` Nr. 3 (allein Erfolg) | F (Erfolg); abgewiesen: K E7 |
| A4 | zweite Bindung; Name der Operation | — | — | K E5 |

Liefer-Punkt 2 — Verzeichnis, Ruhe und Quelle:

| Zelle | Stand | Erwartung | Stelle | Ausgang |
|---|---|---|---|---|
| V1 | Zustand, Grund, Art, `everActive`, wirksame Verantwortliche | wie gespeichert; wirksam nur bei `ACTIVE` ohne fälligen Austritt | `SPEC-224` Nr. 1, `SPEC-338` Nr. 3 | V; `lost`: Träger `wave-005-iam` (Roadmap, aus slice-142) |
| R1 | `restricted` je Merkmal verschieden (Art, Quelle, Ziel), Reihenfolge, leere Liste | wahr allein bei gleichen drei Merkmalen; Reihenfolge der Anfrage | `SPEC-340` Nr. 2, `SPEC-341` Nr. 1 f) | F, V (Reihenfolge) |
| R2 | Stellung je anderer Art bzw. anderer `ref` | nicht ruhend | `SPEC-340` Nr. 2, Nr. 3 c) | F |
| R3 | Stellung, Principal ohne Zuordnung | ruhend | `SPEC-340` Nr. 3 c) | F |
| R4 | keine Einträge der Stellung, Port nicht erreichbar | nicht ruhend, ohne Fehler | `SPEC-346` Nr. 2 b) | F |
| R5 | 101 Einträge der Stellung, der passende auf der zweiten Seite | ruhend | `SPEC-340` Nr. 3 c) | F |
| R6 | Ruheeintrag einer Relation anlegen, erneuern, für eine zweite Identität | `version` 1, dann 2 mit neuen Personen ohne Doppel; ein Eintrag je Identität und Beziehung | `SPEC-340` Nr. 1, Nr. 2 | F |
| R7 | Erneuern bei verlorenem Compare-and-Set | `TransactionFailed` `CONFLICT` | `SPEC-441` Nr. 2 c) | F |
| Q1 | ohne Verknüpfung; mit Verknüpfung, wirksamer Version und `led` gemischt | leer; genau die geführten der wirksamen Version | `SPEC-356` Nr. 1, Nr. 7 | F |
| Q2 | Quelle fehlt, `REMOVED`, ohne wirksame Version, Abbildung nicht lesbar | — | — | K E6 |

**Abweichung:** `RecordIdentityDirectory` behandelt eine Identität in `DELETED` als nicht vorhanden (`present`). Nach
`SPEC-224` Nr. 2 entfernt erst das Löschen den Datensatz, und die Spezifikation nennt eine Identität in `DELETED`
vorhanden (`SPEC-338` Nr. 4, `SPEC-340` Nr. 5 a)); ihre Person ist nach `SPEC-348` Nr. 5 sie selbst. Kein Fall hält
das Ist fest; die Frage, ob Code oder Spezifikation nachzieht, trägt slice-413 als E1.

#### Nacharbeit des Reviews

[Review-Report](../../../reviews/2026-12-13-slice-345-review.md). Ein Kriterium von
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) oder
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) steht an keinem Fall, der allein
einen Baustein prüft: R1 und R2/R3 tragen
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) mit Freitext, I10 und P3/P5
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) mit Freitext, die Klasse
`DormancyTest` keine `LH-*`-Kennung, A1 allein `SPEC-338` Nr. 2. Geprüft sind alle `LH-*`-Tags des Diffs:
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) an Q1,
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) an A2 und
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) an I12 tragen kein Kriterium und nennen
den Gegenstand des Falls. A3 prüft allein die erfolgreich erfasste Anlage (Abweisung: slice-413 E7). I14 nennt im Namen
`DISABLED`. P12 belegt mit Sichten, die jeden Aufruf festhalten, dass vor der Abweisung kein Speicher und nicht der Port
gerufen wird. Die Umbenennungen betreffen Fälle, die es auf `main` nicht gibt; kein Fall entfällt oder zieht um.

#### Fall je Zelle

Die KDoc der Fälle nennen keine Zellen; die Zuordnung steht hier.

| Zellen | Klasse | Fall |
|---|---|---|
| I1 | `PrincipalResolutionTest` | „ein Principal des Ausstellers system wird mit ACCESS_DENIED abgewiesen“ |
| I2, I3 | `PrincipalResolutionTest` | „ohne Zeile keine Identität, mit Angabe IDENTITY_CONTEXT_MISMATCH“ |
| I4, I5 | `PrincipalResolutionTest` | „die Zeile bestimmt die Identität, eine andere Angabe ist IDENTITY_CONTEXT_MISMATCH“ |
| I6, I7 | `PrincipalResolutionTest` | „eine Zeile ohne geführte Identität ergibt ACCESS_DENIED, die abweichende Angabe davor MISMATCH“ |
| I8 | `PrincipalResolutionTest` | „die Zeile nach dem Löschen der Identität ergibt ACCESS_DENIED“ |
| I9 | `PrincipalResolutionTest` | „eine Person außer ACTIVE ist nicht aktiv und erfüllt die Bedingung nicht“ |
| I10 | `PrincipalResolutionTest` | „ein Principal einer Dienstidentität führt keine entscheidende Handlung aus“ |
| I11 | `PrincipalResolutionTest` | „eine Person in DELETED erfüllt die Bedingung nicht“ |
| I12 | `PrincipalResolutionTest` | „der Austritt wird am Beginn des Folgetags in der Zone des Mandanten fällig“ |
| I13 | `PrincipalResolutionTest` | „der Stand einer Handlung hält Identität und Person des Principals“ |
| I14 | `PrincipalResolutionTest` | „die Zuordnung für Stellungen folgt der Zeile, auch bei einer Identität in DISABLED“ |
| S1 | `PrincipalLookupTest` | „der Suchschlüssel ist der mac über das kanonische Array aus Zweck, Mandant, Aussteller und Kennung“ |
| S2 | `PrincipalLookupTest` | „die Zeile mit Aussteller und Kennung gilt zuerst, ohne Schlüssel“ |
| S3 | `PrincipalLookupTest` | „ohne Zeilen ohne Aussteller braucht die Auflösung den Port nicht“ |
| S4, S5 | `PrincipalLookupTest` | „eine nicht lesbare keyId oder ein nicht erreichbarer Port ergibt PRINCIPAL_KEY_UNAVAILABLE“ |
| S6 | `PrincipalLookupTest` | „die Zeile ohne Aussteller wird unter jeder genannten keyId gesucht“ |
| S7 | `PrincipalLookupTest` | „eine Zeile mit gleichem Suchwert und anderem Paar ist nicht die des Principals“ |
| S8 | `PrincipalLookupTest` | „eine nicht lesbare keyId hinter der ersten Seite ergibt PRINCIPAL_KEY_UNAVAILABLE“ |
| P1, P2 | `SamePersonTest` | „derselbe Principal ist dieselbe Person, ein anderer desselben Ausstellers nicht“ |
| P3, P5 | `SamePersonTest` | „Dienstidentität und Verantwortliche sind dieselbe Person, ohne Verantwortliche nicht“ |
| P4 | `SamePersonTest` | „jedes Glied der Personen eines ActorRecord trägt den Vergleich“ |
| P6 | `SamePersonTest` | „die Zugehörigkeit zum Betroffenen gilt über heutige und frühere Person“ |
| P7, P10 | `SamePersonTest` | „ohne Änderung gilt der Stand der Transaktion in beiden Sichten“ |
| P8 | `SamePersonTest` | „die Änderung der Person einer Identität gilt allein in der Nachher-Sicht“ |
| P9 | `SamePersonTest` | „die Änderung der Zuordnung eines Principals gilt allein in der Nachher-Sicht“ |
| P11 | `SamePersonTest` | „die Identitäten einer Person werden über alle Seiten gelesen“ |
| P12 | `SamePersonTest` | „eine fremde Mandantenkennung wird vor jedem Zugriff mit ScopeViolation abgewiesen“ |
| A1 | `ModuleCreationTest` | „die Anlage einer Person geht mit unveränderten Werten an die Objektkomponente“ |
| A2 | `ModuleCreationTest` | „die Anlage einer Einheit schreibt org_unit mit name und verlangt organisation_manage“ |
| A3 | `ModuleCreationTest` | „das Audit einer erfolgreichen Anlage ist CREATE_UNIT mit der Einheit als unitId“ |
| R1 | `DormancyTest` | „eine Relation ruht allein bei gleicher Art, Quelle und Ziel“ |
| R2, R3 | `DormancyTest` | „eine Stellung ruht je Art und ref, gleich ob dem Principal eine Identität zugeordnet ist“ |
| R4 | `DormancyTest` | „ohne Eintrag ruht die Stellung nicht, auch ohne erreichbaren Port“ |
| R5 | `DormancyTest` | „der Eintrag des Principals auf der zweiten Seite zählt“ |
| R6 | `DormancyTest` | „je Identität und Beziehung ein Eintrag, erneut geschrieben mit höherer Version“ |
| R7 | `DormancyTest` | „ein verlorenes Compare-and-Set beim Erneuern ist CONFLICT“ |
| Q1 | `RecordSourceAttributesTest` | „geführt sind genau die Spalten mit led der wirksamen Version der verknüpften Quelle“ |

#### Mutationen

Je tragender Bedingung jeder Teil, im Wegwerf-Arbeitsbaum des committeten Stands mit `:open-iam-identity:test`;
die Spalte „Lauf“ nennt das beobachtete Ergebnis. Ein Lauf zu jeder Mutation auf dem Stand der Fälle, ein zweiter
für M12, M14, M19, M21 und M28 nach der Schärfung von P8 und S8, ein dritter für M33 bis M35 nach der Nacharbeit
des Reviews.

| Nr. | Stelle | Mutation | erwartet rot | Lauf |
|---|---|---|---|---|
| M1 | `resolve` | Prüfung `issuer == "system"` entfernt | I1 | rot: I1 |
| M2 | `resolve` | Glied `claimedIdentityId != null` entfernt | I4 | rot: I4 (dazu S2, I12, I13) |
| M3 | `resolve` | Glied `claimed != link.identityId` entfernt | I5 | rot: I5, I6 |
| M4 | `resolve` | `takeIf { formerPersonId == null }` entfernt | A: die Zeile nach dem Löschen zeigt auf keinen Datensatz (`SPEC-224` Nr. 2) | grün, wie erwartet |
| M5 | `requireDecisive` | Glied `kind != PERSON` entfernt | I10 | rot: I10 |
| M6 | `requireDecisive` | Glied `!active` entfernt | I9 | rot: I9 (dazu I12) |
| M7 | `assignedIdentity` | `directory.includes` entfernt | I14 | rot: I14 |
| M8 | `samePerson` | Kurzschluss desselben Principals entfernt | P1 | rot: P1 |
| M9 | `samePerson` | Glied `principalId` im Kurzschluss entfernt | P2 | rot: P2 (dazu P3, P4) |
| M10 | `PrincipalMembership.people` | je Glied entfernt: `personId`, `identityId`, Zeile, `formerPersonId` | P4 | je Glied rot: `personId` P4, P6, P8, P11; `identityId` P4; Zeile P3, P4, P6, P9, S6; `formerPersonId` P4, S6 |
| M11 | `belongsTo` | je Glied entfernt: `previousPersonId`, heutige Person | P6 | je Glied rot: P6 |
| M12 | `ActorMembershipView.person` | Änderung nicht angewandt | P8 | grün im ersten Lauf; nach Schärfung von P8 (Handelnder allein mit `identityId`) rot: P8 |
| M13 | `ActorMembershipView.link` | Änderung nicht angewandt | P9 | rot: P9 |
| M14 | `ActorMembershipView.members` | je Glied entfernt: `- people.keys`, `+ filterValues` | P8 | je Glied rot: P8 |
| M15 | `members` | Bedingung `presentPerson(personId) == personId` entfernt | P10 | rot: P10 |
| M16 | `members` | Seitenbedingung `==` durch `>` | P11 | rot: P11 |
| M17 | `PrincipalRecords.find` | Vergleich des Paars entfernt | S7 | rot: S7 |
| M18 | `detached` | Abbruch ohne Zeilen ohne Aussteller entfernt | S3 | rot: S3 |
| M19 | `detached` | Vergleich der lesbaren `keyId` entfernt | S4 | grün im ersten Lauf (`mac` scheitert an der nicht lesbaren `keyId` ebenso); nach Schärfung von S8 (eigene Zeile unter lesbarer `keyId`) rot: S8 |
| M20 | `detached` | `takeIf { principal_pair == null }` entfernt | A: der eigene Suchschlüssel ist je Mandant eindeutig, eine Zeile mit Paar fände der erste Schritt | grün, wie erwartet |
| M21 | `pages` | allein die erste Seite | S8, R5 | rot: S8, R5 |
| M22 | `PrincipalKeys.key` | Eingabe ohne `tenantId` | S1 | rot: S1 |
| M23 | `PrincipalKeys.readable` | `check(isNotEmpty)` entfernt | A: gerufen allein mit genannten `keyId`; leer scheitert schon `containsAll` | grün, wie erwartet |
| M24 | `fromProvider` | Fehler des Ports durchgereicht | S5 | rot: S5 |
| M25 | `restricted` | je Merkmal (Art, Quelle, Ziel) durch ein anderes ersetzt | R1 | je Merkmal rot: R1 |
| M26 | `isDormant` | Abbruch ohne Einträge entfernt | R4 | rot: R4 |
| M27 | `isDormant` | Art der Stellung nicht abgefragt | R2 | rot: R2 (dazu R5, S1) |
| M28 | `recordRelation` | `version` nicht erhöht; `distinct` entfernt; immer neuer Eintrag | R6 | je Teil rot: `version` R6; `distinct` R6; immer neuer Eintrag (`existing == null ||` immer wahr) R6, R7 |
| M29 | `recordRelation` | verlorenes Compare-and-Set nicht gemeldet | R7 | rot: R7 |
| M30 | `callerIdentity` | Zone UTC statt der des Mandanten | I12 | rot: I12 |
| M31 | `assignee` | Glied `kind == SERVICE` entfernt | A: `identity_responsible` hat die Quelle `SERVICE` (`SPEC-338` Nr. 3) | grün, wie erwartet |
| M32 | `RecordSourceAttributes.led` | Filter `led` entfernt; Version nicht die wirksame | Q1 | je Teil rot: Q1 |
| M33 | `OrganisationRootCreation` | `unitId` auch bei Abweisung | A: `SPEC-341` Nr. 3 legt die Felder allein für eine erfolgreich erfasste Änderung fest; die Abweisung trägt slice-413 E7 | rot an A3, solange A3 die Abweisung prüfte; nach der Nacharbeit grün, wie erwartet |
| M34 | `PrincipalRecords.lock` | `requireIdentityScope` entfernt | P12 | rot: P12 |
| M35 | `PrincipalRecords.find` | `requireIdentityScope` entfernt | A: „vor Zugriff“ sagt `SPEC-348` Nr. 7 a) allein für `identitiesOfActors`, dort prüft `lock` zuerst; sonst weist der Speicher nach `SPEC-441` Nr. 2 g) ab | grün, wie erwartet |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md) liegt in `done/`;
kein anderer Slice dieser Welle
hält `in-progress/`; kein Slice aus `wave-004-kern` an derselben Komponente liegt in `in-progress/` (Stand 2026-12-10:
keiner bekannt). slice-342 ist keine Bedingung.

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

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang: eingetreten.** `open-iam-identity` steht bei
  68,7 %; die übrigen Zeilen gehören zu `IdentityMutationParticipant`, `IdentityMutationGuard` und `IdentityRevisions`
  (Träger [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md)) oder tragen keine Festlegung
  (Träger [slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) E2, E6, E8).
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang: eingetreten** mit E1 (`DELETED` gilt als nicht vorhanden); kein Fall hält das Ist fest,
  Träger ist [slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md).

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

- **Was hat funktioniert:** Sieben neue Testdateien in `iam/application/open-iam-identity/src/test/` belegen Auflösung,
  Suchschlüssel, Personenvergleich, Anlage, Ruhe und geführte Attribute (`PrincipalResolutionTest`,
  `PrincipalLookupTest`, `SamePersonTest`, `ModuleCreationTest`, `DormancyTest`, `RecordSourceAttributesTest`, Aufbau
  `IdentityWelt`) über die gebundenen Doubles, ohne Hauptcode und ohne Testnaht. Die Matrix der Stände stand vor dem
  ersten Fall; jede Zelle ohne Festlegung ging als **K** an
  [slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md), die Abweichung bei
  `DELETED` als E1, ohne dass ein Fall das Ist festhält. `open-iam-identity` steigt von 9,7 % auf 68,7 % (268 von 390
  Zeilen, Zweige 188 von 386); die Untergrenze steigt nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 von 5 auf 65, in
  `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie.
- **Was ging anders als geplant:** Das Review fand trotz Matrix einen MEDIUM-Befund: Tags nannten Kriterien des
  Lastenhefts (`Boundary`, `Negative`) an Fällen, die allein einen Baustein prüfen, und machten sie in der Matrix der
  Abdeckung zu belegten (F-1, dazu F-3). F-2 hielt bei der abgewiesenen Anlage ein Ist fest, wo `SPEC-341` Nr. 3
  schweigt. Die Nacharbeit schloss alle vier, die Nachschau bestätigte sie. Die Verifikation fand eine Zeile ohne Fall
  und ohne Träger (V-1) und eine DoD-Zeile, die E2E-Läufe zusagte, die `SPEC-542` Anm. 10 Nr. 6 b) für diesen Diff
  ausschließt (V-2); diese DoD-Zeile ist an der Closure auf die Bedingung nach Nr. 7 umgestellt.
- **Steering-Loop-Eintrag (geschärfte Regel, im Lerneintrag benannt, nicht verkörpert):** Ein Tag `@spec` mit Kriterium
  einer `LH-FA` gehört allein an einen Fall, der das Kriterium im Wortlaut prüft. Ein Fall, der einen Baustein einer
  solchen Zusage prüft, nennt die Anforderung mit Freitext, der den Baustein benennt; die Kriteriumszeile bleibt dann
  unter *Ohne Nachweis*, bis ein Fall des ganzen Wegs sie trägt. Die Matrix eines Test-Slice weist dafür je Zelle aus,
  ob sie ein Kriterium oder einen Baustein trägt. Die Finding-Klassen dieses Slice: Kriteriums-Tag an einem
  Baustein-Fall · Fall schreibt Ist fest, wo die Spezifikation schweigt · Fallname sagt mehr als der Fall · Tragende
  Stelle ohne Fall.
- **Benannte Spec-Lücken:** E1 bis E7 aus §3 und die Zeile ohne Fall E8 (`RecordPrincipalIdentity.lockAssignments`,
  V-1), Träger
  [slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md)
  mit Ziel, DoD
  und §3; die geschützte Änderung und die Revisionen trägt
  [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md).
- **Gate-Beleg:** `main` (`cf21f1931`) in `da5ab4dad` gemergt, Konflikt allein in der Historie von
  `spec/specification.md`, beide Zeilen erhalten. `make gates` Exit 0 auf dem Stand `da5ab4dad` mit den Stempeln, die
  der Lauf schrieb (committet in `1d1b5a9e0`): `open-iam-identity` Zeilen 68,7 % (268/390), Zweige 48,7 % (188/386),
  Untergrenze 65, ohne Hinweis auf eine höhere; 22 Module, keines unter der Untergrenze. Den Lauf auf dem
  Closure-Stand belegt der Nachweis nach dem Move.
- **E2E:** keine. Der Diff gegen `main` nach dem Merge ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: nichts
  unter `referenzanwendung/`, nichts vom Rahmen nach `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets; die
  geänderten Dateien `stempel/test-referenzanwendung-*` liegen unter `stempel/`. Nach Nr. 6 b) fährt ein Diff ohne
  Auslöser keines ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).
- **Integration:** `make stempel-check` nannte nach dem Merge keine Integrations- oder Generator-Einheit ohne gültigen
  Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` lief
  nicht.
- **Reiner Test-Slice:** Start ist `68bb745ea` auf `main`. Der Merge `da5ab4dad` brachte `main` bis `cf21f1931` mit;
  der Anteil dieses Slice ist `git diff --stat cf21f1931 HEAD -- . ':!docs' ':!stempel'`: sieben Dateien unter
  `iam/application/open-iam-identity/src/test/` (1173 Zeilen hinzu), `spec/specification.md` (`SPEC-539`, eine Zeile
  der Historie) und `tools/repo/coverage/untergrenzen.txt`; 9 Dateien, 1176 Zeilen hinzu, 2 weg. Unter `docs/` Plan,
  slice-413, Review, Verifikation, Register und Welle; unter `stempel/` die Stempel und Messdateien von
  `open-iam-identity` und `referenzanwendung`. Kein `src/main/`, keine Testnaht.
- **Doku-Update:** keines; kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-13-slice-345-review.md), F-1 bis F-4, I-1, I-2, mit Nachschau; alle
  geschlossen, I-1 lag beim Lauf von slice-361 (dort slice-414).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-345-verifikation.md), DoD bis zur Closure
  erfüllt, kein Befund blockierend. V-1 als E8 in slice-413; V-2 in der DoD-Zeile zu `make gates` und unter *E2E*
  oben, nach dem Merge erneut geprüft; V-3 im Gate-Beleg oben (Untergrenze 65 auf dem zusammengeführten Stand, kein
  Hinweis); V-4 in §3 (Zweige 188 von 386).
- **Beobachtungs-Register:** `BEO-ALL/kriteriums-tag-an-einem-baustein-fall` (F-1, F-3; neu,
  [Beleg](../observations/BEO-ALL/kriteriums-tag-an-einem-baustein-fall/evidence/slice-345.md);
  1×) · `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (F-2;
  [Beleg](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-345.md);
  3×, Schwelle erreicht, wartet auf die Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md)) ·
  `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (F-4;
  [Beleg](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-345.md); verkörpert) ·
  `BEO-ALL/tragende-stelle-ohne-fall` (V-1;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-345.md); verkörpert). Ohne Beleg:
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` — keine Klasse des Reviews kehrte in der Verifikation wieder; I-1
  trägt `BEO-ALL/kennung-doppelt-ohne-gate` beim Lauf von slice-361.
- **Risiken aus §6:** beide eingetreten, mit Trägern slice-413 und slice-333, siehe §6.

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
