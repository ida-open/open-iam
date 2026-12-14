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
Nr. 7 · `SPEC-386` Nr. 1 · `SPEC-440` Nr. 6.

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
  rechterelevanten Änderung ebenso (`SPEC-386` Nr. 1, Sperrreihenfolge), und die Abweisung einer Transaktion eines
  anderen Mandanten geht jedem Zugriff voraus, wie P12 in slice-345 sie für `PrincipalRecords.lock` belegt. Eine
  Entscheidung braucht E8 nur, wenn der Fall zeigt, dass die Stellen die Sperre nicht festlegen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation oder den Code; eine Lesart, die das
  Lastenheft berührt, geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-345 belegt — sie liegen dort.
- `responsibility.lost` im Datensatz und in der wirksamen Verantwortlichen — Träger ist die Zeile von `wave-005-iam` in
  der Roadmap (Operationen von `IdentityDirectory` nach `SPEC-341` Nr. 1 a), aus slice-142).

## 2. Definition of Done

- [ ] Je E1 bis E7 eine Entscheidung: ein Satz in der genannten Stelle der Spezifikation mit Zeile in der Historie ohne
      ADR und Slice, oder eine Änderung am Code, die der Spezifikation folgt.
- [ ] Je Punkt ein Fall im Quellsatz `test` von `open-iam-identity` mit Tag `@spec` und eine rot gesehene Mutation im
      Wegwerf-Arbeitsbaum des committeten Stands.
- [ ] E8: Ein Fall belegt, dass `lockAssignments` den Zähler der Zuordnungen geteilt sperrt und eine Transaktion eines
      anderen Mandanten vor jedem Zugriff mit `ScopeViolation` abweist; die Mutationen „Sperre entfernt“ und
      „Prüfung des Mandanten entfernt“ sind je rot gesehen.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), wenn
      der Diff einen Auslöser ändert.
- [ ] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Sätze zu E1 bis E7, je nach Entscheidung |
| `iam/application/open-iam-identity/src/` | update | Fälle; bei E1 gegebenenfalls `RecordIdentityDirectory` |
| `iam/application/open-iam-identity/src/test/` | update | E8: Fall zu `RecordPrincipalIdentity.lockAssignments` über die gebundenen Doubles, mit einer Sicht von `RecordStore`, die Sperrart und Aufrufe festhält (wie P12 in slice-345) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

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
  Fälle in `open-iam-access` und der Referenzanwendung bewegen.

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation und
Quellen von `open-iam-identity`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
