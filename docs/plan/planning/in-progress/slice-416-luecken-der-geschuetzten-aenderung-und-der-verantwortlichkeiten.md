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
`SPEC-388` Nr. 1 e). Abgleich: `SPEC-235` Nr. 4 · `SPEC-236` Nr. 5 · `SPEC-308` Nr. 1 b) und Nr. 4 ·
`SPEC-314` Nr. 1 · `SPEC-441` Nr. 4 e) · `SPEC-446` Nr. 3 f).

**Verantwortlich:** Codex (Architect, Zweig `slice-416`).

**Autor:** Claude (Implementer, aus
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) §3; G7 bis G13 aus der Nacharbeit zu
dessen Review). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

**Ziel:** `RecordAssignmentRevision`, `IdentityMutationParticipant` und `IdentityMutationGuard` in `open-iam-identity`
und `RoleResponsibilities`, `AccessReadStore`, `RecordEffectiveRoles` und `RecordPlannedAccess` in `open-iam-access`
tragen dreizehn offene Nachweispunkte (G1 bis G13) aus der Matrix der Stände von slice-333. Für den nicht
kanonischen Owner-Eintrag in G5 gibt es bereits einen Fall. Der Architect ordnet je Punkt zu, ob eine
Festlegung trägt, die Spezifikation ergänzt wird oder der Code nachzieht. Darauf folgt der Fall.

- G1 (Abweichung): Das Löschen einer Identität erhöht `iam_source_revision` nicht; `lock` nimmt den Zähler allein mit
  gemeinsamer Sperre. `SPEC-362` Nr. 4 verlangt, dass das Löschen einer Identität zuerst den Zähler erhöht, nach dem
  Zähler der Zuordnungen und vor `assignmentRevision`. Die Sperrvermerke beim Löschen einer verknüpften Identität
  (`SPEC-362` Nr. 4 b)) sind nicht gebaut; der Punkt kann mit ihnen gehen.
- G2: `rejected` weist eine Transaktion eines anderen Mandanten mit `ScopeViolation` ab, ohne dass ein Speicher gerufen
  würde. `SPEC-341` Nr. 1 c) und Nr. 3 b) nennen für `rejected` keine Prüfung des Mandanten; wegen der Mutation
  „Prüfung entfernt“ bleibt der Ausgang ohne Fall.
- G3: Zeitpunkt und Anlass der Erhöhung. `SPEC-337` Nr. 4 lässt den Organisationszähler „vor dem ersten Lesen von
  Objekten und Relationen“ erhöhen, `SPEC-341` Nr. 1 c) nennt die Erhöhung von `assignmentRevision` in `lock`. Der
  Teilnehmer erhöht bei der Anlage einer Einheit bereits in `lock`. Bei der Löschung einer Einheit oder Identität
  und bei Organisationsrelationen sperrt er dort ausschließlich und erhöht in `applied`. Lesart in slice-333:
  gleichwertig, weil die Sperre ab `lock` bis zum Commit hält. Ob eine Änderung einer
  Einheit oder einer Identität ohne Löschen einen der Zähler erhöht, legt keine der Stellen fest; die Listen in
  `SPEC-337` Nr. 4, `SPEC-346` Nr. 10 und `SPEC-341` Nr. 9 nennen, was erhöht, nicht, was es nicht tut.
- G4: Bei Anlage und Änderung einer Identität sperrt `lock` den Zähler der Zuordnungen und den Quellenzähler bei
  Änderung gemeinsam, bei Anlage nicht. `SPEC-341` Nr. 9, `SPEC-346` Nr. 10 und `SPEC-362` Nr. 4 legen die erhöhenden
  Übergänge fest, keine Lesesperre.
- G5: `RoleResponsibilities` meldet `POLICY_UNAVAILABLE`, wenn das Feld `owners` fehlt oder ein Eintrag
  unlesbar ist. Eine vorhandene leere Liste liefert keine Paare. `SPEC-388` Nr. 1 e) (3) und (4) unterscheiden die
  Fälle nicht. Der vorhandene Fall „Owner-Paare verlangen die kanonische Schreibweise“ in `RoleResponsibilitiesTest`
  prüft einen nicht kanonischen Eintrag.
- G6: Eine Rollenkennung in nicht kanonischer Schreibweise einer UUID (etwa Großbuchstaben) nennt für
  `AccessReadStore.role` keine Rolle. Ob sie dieselbe Rolle nennt oder vor dem Lesen abgewiesen wird
  (`AGENTS.md` §3.9), legt `SPEC-388` Nr. 1 e) nicht fest.
- G7: `RecordAssignmentRevision` ordnet die Zähler nach der Textform der `identityId`. `SPEC-341` Nr. 9 und Nr. 11 b)
  sagen „aufsteigend nach `identityId`“. `SPEC-441` Nr. 4 e) und `SPEC-446` Nr. 3 f) verwenden die
  vorzeichenlose Bytefolge bei Speicherabfragen. Der Architect prüft deren Übernahme für mehrere Zählersperren.
  `DesiredStateRecorder` in `open-iam-provisioning` ordnet UUIDs vorzeichenbehaftet. Er liest Identitätsobjekte
  ohne Schreibsperre und sperrt Schlüssel der Zielpaare statt Zählerzeilen der Identität. Die Probe steht in §3.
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
  Die Anfragen in `SPEC-388` Nr. 1 e) (1) und (2) sind in einer Komposition ohne `open-iam-governance` nach
  `SPEC-314` Nr. 1 leer. Die Bindung einer Komposition mit Governance ist ein eigener Zustand.
- G13: Ist ein geführtes Attribut pseudonymisiert gespeichert und liegt für den neuen Wert keine geprüfte Gleichheit
  vor, endet der Wächter mit `PSEUDONYMIZATION_UNAVAILABLE`. `SPEC-356` Nr. 7 bestimmt „unverändert“ über die
  Gleichheitsformen. `SPEC-235` Nr. 4 und `SPEC-236` Nr. 5 tragen die Fehlerfolge bei nicht verfügbarer
  Pseudonymisierung. Der Architect grenzt diesen Fehler vom Fehlen des Vergleichs im Wächter und vom fachlich
  ungleichen Wert ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation oder den Code; eine Lesart, die das
  Lastenheft berührt, geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-333 belegt — sie liegen dort.
- Die Punkte E1 bis E8 der Identitätssicht — Träger ist
  [slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md).

## 2. Definition of Done

- [ ] Je G1 bis G13 eine Zuordnung zur geltenden Festlegung oder eine Entscheidung über die offene Aussage.
      Eine erforderliche Fortschreibung trägt eine Zeile in der Historie ohne ADR und Slice. Eine Codeänderung folgt
      der geltenden Spezifikation. Vor Code stehen Zustandsmatrix und Satztabelle mit Fall, Träger oder begründeter
      Ausnahme je Satz in §3.
- [ ] Je Punkt ein Fall im Quellsatz `test` des Moduls mit Tag `@spec` und eine rot gesehene Mutation im
      Wegwerf-Arbeitsbaum des committeten Stands.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün. `make stempel-check` weist gültige Stempel für Integrations- und Generator-Einheiten aus.
      E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), wenn der Diff einen
      Auslöser ändert.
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

### Bestandsabgleich vor der Architect-Übergabe

Stand `565b9e0c4`, gelesen gegen die Fallmatrix von
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) §3. Die Tabelle hält die
Prüfgrenzen für den Architect fest. Die fachlichen Entscheidungen und Fallorakel folgen in der Satztabelle.

| Punkte | Stelle und Prüfgrenze |
|---|---|
| G1 | `IdentityMutationParticipant.lock` und `applied`: Sperre und Erhöhung von `iam_source_revision` getrennt prüfen. |
| G2, G9 | `IdentityMutationParticipant.rejected` und `IdentityMutationGuard.check`: fremder Geltungsraum vor Portaufruf. |
| G3, G4 | `IdentityMutationParticipant`: Anlage, Änderung, Löschung und Relationsanlass nach Phase und Sperrart. |
| G5 | `RoleResponsibilities.owners`: fehlendes Feld, leere Liste, unlesbarer Eintrag und gültiger Principal ohne Identität getrennt halten. |
| G6, G11 | `AccessReadStore.role` und `RecordEffectiveRoles`: Form der Kennung, unbekannte Rolle und fehlender Rollenstand einer gespeicherten Zuweisung oder Anfrage auseinanderhalten. |
| G7 | `RecordAssignmentRevision` sperrt bzw. erhöht Zählerzeilen. Die Probe braucht gültige UUIDs beiderseits der Grenze `0x7f` / `0x80`. |
| G8, G10 | `IdentityMutationParticipant.rejected` und `recordDormancy`: fachliches Ereignisfeld sowie verwaltete Relation, Vertrag ohne Zugang und fehlender Katalogeintrag. |
| G12 | `RecordEffectiveRoles.unended` und `RecordPlannedAccess.planned`: gespeicherte Beiträge mit und ohne gebundene Antragsverwaltung. |
| G13 | `IdentityMutationGuard.check`: nachgewiesene Gleichheit, nachgewiesene Ungleichheit, Entfernung und neuer Wert ohne Vergleichsnachweis. |

Die Quelle besitzt nach `SPEC-366` Nr. 1 ihren Driving Port in `open-iam-identity`. Ein produktiver Schreiber
der Verknüpfungen und Sperrvermerke wurde im Standabgleich nicht gefunden. G1 hat zwei Abnahmegrenzen.
`SPEC-362` Nr. 4 verlangt die Erhöhung für jede Identitätslöschung, Nr. 4 b) verlangt bei verknüpften oder
gesperrten Identitäten die atomare Fortschreibung der Vermerke und Verknüpfung. Benötigt die Entscheidung
den zweiten Teil im selben Schnitt, gilt die Rückführung in §4.

`SPEC-308` Nr. 1 b) verlangt mindestens einen kanonisch eingetragenen Owner. Nr. 4 schützt Rollen mit aktiver
oder geplanter Zuweisung oder offener Anfrage vor der Löschung. Bei G5 und G11 ist deshalb zwischen zulässigem
Bestand und einem Fehler im Lesestand zu unterscheiden. Der Fall aus `RoleResponsibilitiesTest` deckt einen
nicht kanonischen Eintrag ab, der Vertragslauf einen gültigen Principal ohne zugeordnete Identität.

Der Schnitt bleibt einzeln prüfbar, wenn die Abnahme auf die beiden bestehenden Verträge der geschützten
Mutation und der Zugriffssicht passt. Überschreitet die Satztabelle danach eine Review-Sitzung, sind diese
beiden Verträge unabhängig lieferbare Schnitte. Die Quellenlöschung hat bei benötigten Vermerkschreibern
eine eigene Abnahme nach der Rückführung in §4. Der Träger für das Nachtaggen ist
[slice-421](../open/slice-421-testkommentare-von-blf-engine-in-tag-form-bringen.md) ab der Closure der betroffenen Pläne.

## 4. Trigger

**Start** (`next` → `in-progress`): [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) liegt
in `done/`, oder ein Slice baut die Sperrvermerke beim Löschen einer verknüpften Identität (`SPEC-362` Nr. 4 b)).
Der WIP-Platz nach [§5 der Welle](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: G1 verlangt einen produktiven Vermerkschreiber oder den Quellenlauf. Der Planner ordnet G1
  dem Schnitt zu, der die atomare Quellenlöschung trägt.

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
