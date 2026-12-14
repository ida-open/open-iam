# Slice slice-416: Lücken der geschützten Änderung und der Verantwortlichkeiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) ·
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).

**Berührte Spec-Stellen:** `SPEC-337` Nr. 4 · `SPEC-340` Nr. 1 a) · `SPEC-341` Nr. 1 c), Nr. 3 b), Nr. 9 und
Nr. 11 b) · `SPEC-346` Nr. 10 · `SPEC-356` Nr. 7 · `SPEC-362` Nr. 4 · `SPEC-366` Nr. 1 a) · `SPEC-386` Nr. 6 ·
`SPEC-388` Nr. 1 e).

**Verantwortlich:** —

**Autor:** Claude (Implementer, aus
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) §3; G7 bis G13 aus der Nacharbeit zu
dessen Review). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

**Ziel:** `RecordAssignmentRevision`, `IdentityMutationParticipant` und `IdentityMutationGuard` in `open-iam-identity`
und `RoleResponsibilities`, `AccessReadStore`, `RecordEffectiveRoles` und `RecordPlannedAccess` in `open-iam-access`
tun an dreizehn Stellen (G1 bis G13) etwas, das die Spezifikation nicht oder anders festlegt. Die Punkte
stammen aus der Matrix der Stände von slice-333; dort hält kein Fall ein Ist zu ihnen fest, und ihre Mutationen
bleiben dort grün. Je Punkt entscheidet der Architect, ob die Spezifikation einen Satz bekommt oder der Code nachzieht,
und danach bekommt der Punkt einen Fall.

- G1 (Abweichung): Das Löschen einer Identität erhöht `iam_source_revision` nicht; `lock` nimmt den Zähler allein mit
  gemeinsamer Sperre. `SPEC-362` Nr. 4 verlangt, dass das Löschen einer Identität zuerst den Zähler erhöht, nach dem
  Zähler der Zuordnungen und vor `assignmentRevision`. Die Sperrvermerke beim Löschen einer verknüpften Identität
  (`SPEC-362` Nr. 4 b)) sind nicht gebaut; der Punkt kann mit ihnen gehen.
- G2: `rejected` weist eine Transaktion eines anderen Mandanten mit `ScopeViolation` ab, ohne dass ein Speicher gerufen
  würde. `SPEC-341` Nr. 1 c) und Nr. 3 b) nennen für `rejected` keine Prüfung des Mandanten; wegen der Mutation
  „Prüfung entfernt“ bleibt der Ausgang ohne Fall.
- G3: Zeitpunkt und Anlass der Erhöhung. `SPEC-337` Nr. 4 lässt den Organisationszähler „vor dem ersten Lesen von
  Objekten und Relationen“ erhöhen, `SPEC-341` Nr. 1 c) nennt die Erhöhung von `assignmentRevision` in `lock`. Der
  Teilnehmer sperrt dort ausschließlich und erhöht beim Löschen einer Einheit oder Identität und bei Relationen erst in
  `applied`. Lesart in slice-333: gleichwertig, weil die Sperre ab `lock` bis zum Commit hält. Ob eine Änderung einer
  Einheit oder einer Identität ohne Löschen einen der Zähler erhöht, legt keine der Stellen fest; die Listen in
  `SPEC-337` Nr. 4, `SPEC-346` Nr. 10 und `SPEC-341` Nr. 9 nennen, was erhöht, nicht, was es nicht tut.
- G4: Bei Anlage und Änderung einer Identität sperrt `lock` den Zähler der Zuordnungen und den Quellenzähler bei
  Änderung gemeinsam, bei Anlage nicht. `SPEC-341` Nr. 9, `SPEC-346` Nr. 10 und `SPEC-362` Nr. 4 legen die erhöhenden
  Übergänge fest, keine Lesesperre.
- G5: Ein Eintrag in `owners`, aus dem `RoleOwnerPrincipal.read` keinen Principal liest, und eine Rolle ohne
  `owners`: `RoleResponsibilities` endet mit `POLICY_UNAVAILABLE`. `SPEC-388` Nr. 1 e) (3) und (4) nennen diesen
  Ausgang nicht; der vorhandene Fall „Owner-Paare verlangen die kanonische Schreibweise“ in `RoleResponsibilitiesTest`
  hält das Ist für eine nicht kanonische Schreibweise fest und wird mit der Mutation R07 (`read` wirft statt `null`)
  rot.
- G6: Eine Rollenkennung in nicht kanonischer Schreibweise einer UUID (etwa Großbuchstaben) nennt für
  `AccessReadStore.role` keine Rolle. Ob sie dieselbe Rolle nennt oder vor dem Lesen abgewiesen wird
  (`AGENTS.md` §3.9), legt `SPEC-388` Nr. 1 e) nicht fest.
- G7: `RecordAssignmentRevision` ordnet die Zähler nach der Textform der `identityId`. `SPEC-341` Nr. 9 und Nr. 11 b)
  sagen „aufsteigend nach `identityId`“, nicht, ob nach Textform (vorzeichenlose Bytefolge) oder einer anderen Ordnung
  der UUID; Kennungen mit gesetztem höchsten Bit ordnen beide verschieden. `DesiredStateRecorder` in
  `open-iam-provisioning` ordnet Kennungen mit `sorted()`, also vorzeichenbehaftet; ob beide dieselben Zeilen sperren,
  gehört zur Entscheidung, weil die Reihenfolge der Sperren Verklemmungen ausschließt (`SPEC-386` Nr. 6).
- G8: Die Abweisung eines verwalteten Schreibversuchs auf eine Relation trägt deren `relationTypeId`, auf eine Einheit
  keine. `SPEC-341` Nr. 3 b) erlaubt allein fachlich bekannte Kennungen des Anlasses und verlangt keine.
- G9: `IdentityMutationGuard.check` weist eine Transaktion eines anderen Mandanten mit `ScopeViolation` ab, bevor er
  eine Änderung an einer Einheit ohne Zugriff auf einen Speicher abweisen würde. `SPEC-366` Nr. 1 a) nennt für den
  Wächter keine Prüfung des Mandanten.
- G10: Nennen die Relationsports für eine Relation keinen Zugang, behandelt der Teilnehmer sie beim Ruheeintrag als
  nicht verwaltet. `SPEC-340` Nr. 1 a) unterscheidet verwaltete und nicht verwaltete Relationen, nicht diesen Fall.
- G11: Nennt eine Zuweisung oder offene Anfrage eine Rolle, die im Lesestand fehlt, übergehen `effective` und
  `unended` sie still. `SPEC-388` Nr. 1 e) (1) und (4) nennen den Ausgang nicht; „ein Ausfall der Datenhaltung darf
  keine leere Fachdatenantwort ergeben“ spricht für einen Fehler, wenn die Rolle fehlen kann.
- G12: Ohne gebundene Antragsverwaltung liefern Rollen- und Vormerkungsquelle allein den gespeicherten Bestand.
  `SPEC-388` Nr. 1 e) (1) und (2) nennen offene Anfragen, nicht eine Komposition ohne sie.
- G13: Ist ein geführtes Attribut pseudonymisiert gespeichert und liegt für den neuen Wert keine geprüfte Gleichheit
  vor, endet der Wächter mit `PSEUDONYMIZATION_UNAVAILABLE`. `SPEC-356` Nr. 7 bestimmt „unverändert“ über die
  Gleichheitsformen, nennt aber keinen Code, wenn sie nicht vorliegen; `ATTRIBUTE_SOURCE_MANAGED` wäre ebenso
  fail-closed.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation oder den Code; eine Lesart, die das
  Lastenheft berührt, geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-333 belegt — sie liegen dort.
- Die Punkte E1 bis E8 der Identitätssicht — Träger ist
  [slice-413](../in-progress/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md).

## 2. Definition of Done

- [ ] Je G1 bis G13 eine Entscheidung: ein Satz in der genannten Stelle der Spezifikation mit Zeile in der Historie ohne
      ADR und Slice, oder eine Änderung am Code, die der Spezifikation folgt.
- [ ] Je Punkt ein Fall im Quellsatz `test` des Moduls mit Tag `@spec` und eine rot gesehene Mutation im
      Wegwerf-Arbeitsbaum des committeten Stands.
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
| `spec/specification.md` | update | Sätze zu G1 bis G13, je nach Entscheidung |
| `iam/application/open-iam-identity/src/` | update | Fälle zu G1 bis G4 und G7 bis G10, G13; bei G1 gegebenenfalls `IdentityMutationParticipant` |
| `iam/application/open-iam-access/src/` | update | Fälle zu G5, G6, G11 und G12 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

**Start** (`next` → `in-progress`): slice-333 liegt in `done/`, oder ein Slice baut die Sperrvermerke beim Löschen
einer verknüpften Identität (`SPEC-362` Nr. 4 b)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: G1 verlangt das Modul der führenden Quellen; dann teilt der Planner, und G1 geht mit ihm.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- G1 berührt die Reihenfolge der Sperren aller Schreiber einer Identität (`SPEC-386` Nr. 6); eine Erhöhung im Teilnehmer
  kann bestehende Fälle der Referenzanwendung bewegen.

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation und
Quellen von `open-iam-identity` und `open-iam-access`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
