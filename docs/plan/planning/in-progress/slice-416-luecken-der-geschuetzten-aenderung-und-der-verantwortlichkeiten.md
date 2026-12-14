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

**Verantwortlich:** Codex (Implementer, Zweig `slice-416-umsetzung`).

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

- G1 (Teilnehmervertrag): Bei der Identitätslöschung muss `iam_source_revision` nach dem Zuordnungszähler und vor
  `assignmentRevision` ausschließlich erworben und einmal erhöht werden (`SPEC-362` Nr. 4). Der Teilnehmer hält
  den Quellenzähler heute geteilt. Die isolierte Probe belegt die Erhöhung und ihre Stellung in der Sperrfolge
  zusammen mit G3.
- G2: `IdentityMutationParticipant.rejected` weist eine Transaktion eines anderen Mandanten mit `ScopeViolation` ab.
  `SPEC-341` Nr. 1 c) bindet diese Prüfung an die Audit-Umformung des Identitätsmoduls vor jedem Speicherzugriff
  und vor der Rückgabe des Entwurfs. Fälle für verwaltete und gewöhnliche Typen prüfen diese Grenze.
- G3: Der gebundene Wurzelanlagepfad erhöht den Organisationszähler nach Rechten und Ledger vor dem ersten
  fachlichen Lesen. Der eindeutige Löschanlass im IAM-Teilnehmer erhöht vor dem Lesen Organisations- und
  Zuordnungszähler sowie den Quellenzähler. Die vorhandene Relationsplanung unterscheidet reine Attributänderung
  und einen erneut gewünschten vorhandenen Bezug anhand der Endpunktsperren und des Deltas. Die Produktfälle
  mit `OrganisationPort`, `IdentityPort` und Identitätslöschung tragen die in §3 verankerten IAM-Slices.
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
- G8: Beim verwalteten Schreibversuch auf eine Relation darf der Audit-Entwurf deren bekannte `relationTypeId`
  tragen. Bei einer Einheit fehlt das Relationsfeld. `SPEC-341` Nr. 3 b) begrenzt die Kennungen auf den Audit-Anlass.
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
- Den produktiven Quellenlöschpfad einschließlich Verknüpfung, Sperrvermerk, Ablage und Restore trägt
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) in der geplanten IAM-Welle.
  Der lokale Teilnehmerfall liefert den Beleg für die drei frühen Zählererhöhungen und ihre Sperrfolge.
- Die produktiven Organisationsbefehle und die Identitätsanlage mit Organisations- oder Verantwortungsbezug
  benötigen den tatsächlichen Fachschreiber für wirksame Deltas. Sie liegen bei
  [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) und
  [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md).
- Die Punkte E1 bis E8 der Identitätssicht — Träger ist
  [slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md).

## 2. Definition of Done

- [ ] Zähler und Schreibreihenfolge (verbleibender Teil von G1 und G3, G4, G7). Die gebundene Wurzelanlage erhöht
      ausschließlich den Organisationszähler, genau einmal nach Rechten und Ledger und vor dem ersten Fachlesen.
      Der eindeutige Identitätslöschanlass im Teilnehmer erhöht ausschließlich Organisations-, Zuordnungs- und
      Quellenzähler in dieser Reihenfolge jeweils einmal vor dem Fachlesen, auch bei einer neuen Quellenzählerzeile.
      `applied` erhöht diese Zähler kein zweites Mal. Abweisung, Rollback und Replay ohne neue Wirkung lassen
      die Zählerstände unverändert. Die Attributänderung umgeht Endpunktsperren. Beim erneut gewünschten Bezug
      beobachtet der Fall die Endpunktsperren und das leere Delta. G7 prüft `advance` separat und einmal je
      betroffener Identität in vorzeichenloser UUID-Ordnung.
- [ ] Grenzen von Teilnehmer und Wächter (G2, G8, G9, G10, G13). Die Fälle prüfen den fremden Geltungsraum vor
      Portzugriff, das zulässige Audit-Feld, den Ruheeintrag für registrierte unverwaltete Relationen und die
      Zustände der pseudonymisierten Gleichheit einschließlich des ausbleibenden Effekts bei technischem Fehler.
- [ ] Zugriffssicht (G5, G6, G11, G12). Die Rollen- und Vormerkungsquellen halten die vollständigen Beiträge
      mit und ohne Governance, unterscheiden ungültige Owner oder fehlende Rollenverweise im Lesestand von
      fachlicher Abwesenheit und wahren die Formgrenze vor dem Rollen-Speicherzugriff.
- [ ] Für die in §3 zugeordneten Fälle bestehen getaggte Unit-Nachweise und einzeln rot gesehene Mutationen
      im getrennten Arbeitsbaum des committeten Stands. Die aus der Satztabelle erforderlichen Fortschreibungen
      behalten je eine Historienzeile. Jede Probe hält den Wortlaut ihrer Festlegung.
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
| `spec/specification.md` | update | Technische Präzisierungen der Teilnehmer- und Zugriffsverträge aus der Satztabelle |
| `iam/application/open-iam-identity/src/` | update | Teilnehmer, Zähler und Wächter samt Fällen für G1 bis G4 sowie G7 bis G10 und G13 |
| `iam/application/open-iam-access/src/` | update | Rollen-/Vormerkungsquelle und Verantwortlichkeiten samt Fällen für G5, G6, G11 und G12 |
| `blf/testing/blf-testing/src/test/` | update | `ObjectPortMutationBoundaryTest` und sein Kernel-Aufbau beobachten die gebundene Anlage, Relationsplanung und den Fehler des Vergleichsports |
| `harness/README.md`, `harness/sensors/test.md` | update | Testbindung der neuen Objekt- und IAM-Fälle |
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

G1 teilt sich in die isolierte Zählerabnahme hier und die produktive Abnahme in
[slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Der produktive
Verknüpfungs- und Vermerkschreiber gehört zu dessen IAM-Quellenpfad nach `SPEC-366` Nr. 1.

`SPEC-308` Nr. 1 b) verlangt mindestens einen kanonisch eingetragenen Owner. Nr. 4 schützt Rollen mit aktiver
oder geplanter Zuweisung oder offener Anfrage vor der Löschung. Bei G5 und G11 ist deshalb zwischen zulässigem
Bestand und einem Fehler im Lesestand zu unterscheiden. Der Fall aus `RoleResponsibilitiesTest` deckt einen
nicht kanonischen Eintrag ab, der Vertragslauf einen gültigen Principal ohne zugeordnete Identität.

Der Neuschnitt bündelt drei Lieferpunkte. Zähler und Teilnehmer teilen die Transaktionsproben des
Schreibvertrags. Die Zugriffssicht verwendet die Fälle ihrer vorhandenen Vertragsquellen. Die
Zustands- und Satztabelle unten legt die Fälle und die Gegenproben vor dem Code fest. Träger des Nachtaggens ist
[slice-421](../open/slice-421-testkommentare-von-blf-engine-in-tag-form-bringen.md)
ab der Closure der betroffenen Pläne.

### Architect-Abgleich und Schnittgrenze

Gelesen auf `7a8e195b7`: Mandantentrennung, geführte Attribute, Löschen nach Restore,
Organisationsstruktur und vollständige Berechtigungsabfragen im Lastenheft. Die Entkopplung des Kerns,
die Transaktionsführung und die Serialisierung bleiben im Rahmen von
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) und
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md). Die Entscheidung erfordert keine Folge-ADR.

**G1 und Rückführung.** `SPEC-362` Nr. 4 verlangt die Quellenzählererhöhung für jede Identitätslöschung.
`IdentityMutationParticipant.lock` hält den Quellenzähler geteilt; `applied` erhöht ihn nicht. Der Zähler und
seine Vorordnung sind als eigener Teilnehmervertrag lieferbar. Die Probe erfasst in derselben Transaktion
Organisationszähler, Zuordnungszähler, Quellenzähler und das erste fachliche Lesen.
Eine erfolgreiche Löschung erhöht den Quellenzähler genau einmal; Abweisung, Rollback und Wiederholung ohne neue
Wirkung lassen den Zähler unverändert. Ein Teilnehmerfall prüft diese Zusage am Übergang. Der Vollpfad
muss den Teilnehmer im tatsächlichen Löschen einschließlich der Wiederanwendung nach Restore aufrufen.

`SPEC-362` Nr. 4 b), Nr. 5 und Nr. 6 verlangen zusätzlich bei einer verknüpften oder gesperrten Identität die atomare
Entknüpfung bzw. Umwandlung zu `DELETED`, den ausstehenden Archiveintrag und die Wirkung vor dem nächsten Quellenlauf.
Die Sicht `RecordSourceAttributes` liest `iam_source_link`. Die belegten Schreibstellen für diese Zeilen in diesem
Stand sind Testaufbauten. `ObjectComponent.delete` weist einen teilnehmerpflichtigen Typ mit `POLICY_UNAVAILABLE`
ab. Der registrierte Typ `identity` ist teilnehmerpflichtig; ein produktiver Aufrufer des vollständigen
Identitätslöschvertrags ist im Bestand nicht gebunden. Der Quellenpfad der geplanten IAM-Welle trägt deshalb die
Abnahme für verknüpfte und gesperrte Identitäten, einschließlich der Wiederanwendung aus dem Löschprotokoll nach
`SPEC-125` g) und der Ablage nach
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
i) und j). Eine Fixture mit vorgegebenen Verknüpfungs- oder Vermerkszeilen belegt diesen Pfad nicht.

Die produktive Abnahme erhält
[slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Slice 416 hält die
Teilnehmersperre und Zählererhöhung mit G3 im vorhandenen Schreibvertrag der Identität und die Nachweise
der Zugriffssicht. Die Satztabelle bindet den isolierten Zählerfall und den separaten Produktträger.

**G3 und tatsächliche Phase.** Die registrierte Wurzelanlage läuft über `OrganisationRootCreation` und
`ObjectComponent`. Der Fall beobachtet Rechte und Ledger vor der ausschließlichen Erhöhung des Organisationszählers,
das erste fachliche Lesen danach und die ausbleibende Erhöhung der übrigen Zähler. Erfolgreicher Replay verwendet den
vorhandenen Ledgereintrag. Abweisung und erzwungene Rücknahme nach begonnener Arbeit lassen die Zählerstände bestehen.

Der Teilnehmerfall führt nach einem eindeutig feststehenden Identitätslöschanlass `lock`, den ersten fachlichen
Lesezugriff und `applied` im selben Transaktionsablauf aus. Ausschließlicher Erwerb und Erhöhung folgen in der
Reihenfolge Organisationszähler, Zuordnungszähler (`PrincipalState.revision`), Quellenzähler. Für jede Zeile
gilt einmal +1, auch wenn sie in diesem Lauf erstmals angelegt wird. Der Fall schließt eine zweite Erhöhung in
`applied` aus und beobachtet Rollback und Replay. G1 trägt daran den exklusiven Quellenzugriff.

Eine gewöhnliche Attributänderung ohne Relationsangabe umgeht die Endpunktsperren der Relationsplanung. Fordert
ein Aufruf einen bestehenden Bezug erneut an, nimmt die Planung die Endpunktsperren vor dem Deltaabgleich und
ermittelt ein leeres Relationsdelta. Die Endpunkte stehen beim Sperren fest, ihre wirksame Änderung erst nach dem
Abgleich. Ein frühes `lockBeforeObjects` dient der Sperrung. Ein pauschales frühes `assignmentRevision` würde
wirkungslose Aufrufe mitzählen. Die separate G7-Probe beobachtet die tatsächliche Zählerschreibung in `advance`
für eine bekannte betroffene Menge.

Die Produktabnahme für wirksame Befehle trägt [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md)
für die Organisationsbefehle einschließlich Löschung einer Einheit und
[slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) für die Anlage und Benennung einer
Verantwortlichen über `IdentityPort`. [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md)
beobachtet die frühe Erhöhung der tatsächlich betroffenen `assignmentRevision` bei produktiver
Identitätslöschung und ihrer Wiederanwendung. Die Sperrordnung folgt `SPEC-386` Nr. 6, `SPEC-341` Nr. 1 c),
Nr. 9 und Nr. 11 b) sowie `SPEC-362` Nr. 4.

### Zustands- und Satztabelle

| Punkt und Festlegung | Entscheidung für den Träger | Zustände und rote Gegenprobe |
|---|---|---|
| G1/G3 · `SPEC-362` Nr. 4 Satz nach d), `SPEC-386` Nr. 6, `SPEC-341` Nr. 9, `SPEC-346` Nr. 10 | Eindeutiger Löschanlass im Teilnehmer. In derselben Transaktion vor erstem Fachlesen Organisationszähler → Zuordnungszähler → Quellenzähler exklusiv und jeweils genau +1. `applied` erhöht diese Zähler kein zweites Mal. | Vorhandene und neue Zählerzeile, Rollback und Replay. Eine ausgelassene, doppelte, zu späte oder geteilte Zählererhöhung bricht die passende Probe. |
| G1 · `SPEC-362` Nr. 4 b), Nr. 5 und Nr. 6, `SPEC-125` g) und h) | Träger [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) §2 und §3. Dessen Abnahme hält atomare Entknüpfung, Umwandlung zu `DELETED`, dauerhafte Ablage und Wiederanwendung aus dem Löschprotokoll. | Ohne Verknüpfung oder Sperre kein erfundener Vermerk. Verknüpft und gesperrt: Löschung oder Wiederanwendung, Rollback, anschließender Quellenlauf. Weglassen eines Vermerks, der Entknüpfung oder der ausstehenden Ablage macht die jeweilige Probe rot. |
| G2 · `SPEC-341` Nr. 1 c) und Nr. 3 b), Mandantenbindung nach Nr. 6 | Die technische Grenze von `IdentityMutationParticipant.rejected` präzisieren: Tenant-Transaktion des Aufrufs, `ScopeViolation` bei Widerspruch vor Zugriff oder Rückgabe des Entwurfs. Form des Aufruferfehlers nach `SPEC-441` Nr. 2 g). | Eigener Mandant, fremder Tenant-Kontext und `INSTALLATION`. Verwalteter und anderer Typ. Entfernt die Implementierung die Eingangskontrolle, wird die Probe am speicherlosen Rückgabepfad rot. |
| G3 · `SPEC-337` Nr. 2 und Nr. 4, `SPEC-386` Nr. 6 | Die gebundene Wurzelanlage erhöht ausschließlich den Organisationszähler genau einmal zwischen Rechten/Ledger und dem ersten Fachlesen. | Erfolg, Abweisung, Rollback nach der Erhöhung und Replay. Verspätete Erhöhung oder ein weiterer Zähler brechen den Fall. |
| G3 · `SPEC-440` Nr. 2 d) und e), `SPEC-341` Nr. 1 c) | Die reine Attributänderung am generischen Objektport umgeht Endpunktsperren. Beim erneut gewünschten vorhandenen Bezug stehen die Endpunktsperren vor dem Lesen. Das Delta bleibt leer. Der getrennte IAM-Teilnehmerfall beobachtet Sperren und unveränderte Zähler nach vorgegebenem leerem Delta. | Attributänderung ohne Relationsangabe sowie erneut gewünschter vorhandener Bezug. Frühes Erhöhen allein beim Endpunkthook bricht den IAM-Fall. Produktive Fachbefehle und deren `advance`-Aufrufe belegen die nachfolgenden Träger. |
| G3 · `SPEC-337` Nr. 2 und Nr. 4 bis Nr. 7, `SPEC-338` Nr. 2 und Nr. 4, `SPEC-341` Nr. 7, Nr. 9 und Nr. 11 b) | Produktive Deltas und frühe Erhöhung vor den Prüfungen: [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) für Organisationsbefehle, [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) für Anlage und Verantwortung über `IdentityPort`, [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) für produktive Identitätslöschung und Restore. | Die Träger prüfen wirksame und wirkungslose Aufträge, Abweisung, Rollback und Replay im jeweiligen Produktpfad. |
| G4 · `SPEC-386` Nr. 6, `SPEC-346` Nr. 10, `SPEC-362` Nr. 4, `SPEC-356` Nr. 7 | Die Sperre beim Lesen der Schutzvorgaben einer vorhandenen Identität als geteilte Sperre für den gewöhnlichen Änderungsweg präzisieren. Die exklusiven Anlässe bleiben bei G1/G3. Die reine Anlage ohne beteiligte Zuordnung hat keine bestehende Quellenbindung zu lesen. | Anlage ohne Zuordnung, gewöhnliches Update, Löschung als Sonderfall. Die Probe erfasst pro Zähler Reihenfolge und Modus vor der Quellenabfrage, einschließlich Quellenwechsel unter demselben Zähler. Mutation lässt eine Sperre weg bzw. fordert sie im Anlagenfall ohne Anlass an. |
| G5 · `SPEC-388` Nr. 1 e) (3) und (4), `SPEC-308` Nr. 1 b) | In der Zugriffssicht bleibt eine ungültige Owner-Definition leseseitig ein Fehler `POLICY_UNAVAILABLE`. Code zieht bei explizit leerem `owners` nach; der Fehler gilt auch bei fehlendem Feld oder nicht kanonischem Eintrag. Ein gültiger Owner ohne zugeordnete Identität trägt kein Paar. Die technische Unterscheidung ist im Zugriffsvertrag zu präzisieren. | Fehlend, leer, unlesbar, kanonischer Owner ohne Identität sowie zugeordnet. Vorhandenes kanonisch ungültiges Beispiel aus `RoleResponsibilitiesTest` übernimmt den Nachweis, eigener Leerlistenfall fängt das Übergehen der ungültigen Definition; der Vertragsfall behält die gültige Abwesenheit. |
| G6 · `SPEC-314` Nr. 8 b), `SPEC-388` Nr. 1 e) (4) | Die interne Rollenkennungsform der Zugriffssicht ist kanonischer UUID-Text. Eine nicht kanonische Eingabe an `ownersOf` ist vor dem Rollen-Speicherzugriff ungültig und liefert eine leere Antwort mit `count = 0`. Gespeicherte fehlerhafte Verweise fallen unter G11. | Kanonisches Pendant findet im selben Mandanten tatsächlich ein Paar. Die Großbuchstabenform und eine syntaktisch ungültige Form liefern leer ohne Rollen-Speicheraufruf. Eine Mutation akzeptiert die alternative Kodierung und lässt die Probe rot werden. |
| G7 · `SPEC-341` Nr. 9 und Nr. 11 b), Ordnungsvergleich `SPEC-441` Nr. 4 e) und `SPEC-446` Nr. 3 f) | Aufsteigend meint vorzeichenlose UUID-Bytefolge. Die Sortierung des kanonischen Texts hat dieselbe Ordnung; im Spec-Satz für den Zähler präzisieren. `DesiredStateRecorder` sortiert bei anderen Sperrmengen. Sein Pfad ist von der Entscheidung unberührt. | UUIDs beiderseits `7f…`/`80…`, Dublette und vertauschte Eingabe. `lock` belegt den Sperrerwerb; `advance` belegt separat die Erhöhung der betroffenen Zähler in vorzeichenloser Reihenfolge, jede Zeile einmal. Wechsel zu vorzeichenbehafteter natürlicher UUID-Ordnung bzw. fehlende Deduplizierung machen die Probe rot. |
| G8 · `SPEC-341` Nr. 3 b), `SPEC-337` Nr. 3 und Nr. 7, `SPEC-300` Nr. 6 | Der Audit-Entwurf darf bei Abweisung eines Schreibversuchs auf eine bekannte verwaltete Relation deren `relationTypeId` tragen. Für `org_unit` fehlt das Relationsfeld. Eine angegebene Einheitskennung entspricht dem bekannten Objektbezug. | Bekannte Organisationsrelation, `identity_responsible`, `org_unit` und ein anderer Typ. Eine angestrebte Kennung oder ein Relationsfeld an einer Einheit bricht die Probe. |
| G9 · `SPEC-366` Nr. 1 a), `SPEC-341` Nr. 6, `SPEC-300` Nr. 5 und Nr. 6 | Für den `MutationGuard` dieselbe technische Scope-Grenze wie G2 festlegen. Ein widersprüchlicher Aufruf endet vor den fachlichen Verzweigungen und vor Quellenzugriff. | Eigener Mandant behält die fachliche Abweisung des verwalteten Typs. In fremdem Tenant oder `INSTALLATION` wirft derselbe Aufruf `ScopeViolation` ohne Speicherzugriff. Entfernen der Eingangskontrolle macht die Probe auch am speicherlosen Pfad rot. |
| G10 · `SPEC-340` Nr. 1 a), `SPEC-253` Nr. 12 d) | Im gebundenen Registry-Paar ist ein registrierter Typ ohne `managed`-Kennzeichnung als nicht verwaltet markiert. Fehlende Relationsdeklaration erzeugt keinen Ruheeintrag. Die Kombination aus registrierter Relation und fehlendem Zugriffseintrag ist kein Zustand dieser Bindung und begründet keine negative fachliche Erlaubnis. | Eine neu hinzukommende, deklarierte unverwaltete Relation zu einer bereits ausgetretenen Identität erhält den Ruheeintrag. Die systemgeführte bleibt ausgenommen, die nicht deklarierte erzeugt keinen Eintrag. Der Mutant behandelt die normale Relation als verwaltet oder schreibt ohne Deklaration. Ein isoliert fehlender Registry-Eintrag einer sonst registrierten Relation gehört nicht zur Abnahme. |
| G11 · `SPEC-388` Nr. 1 e) (1) und (4), `SPEC-308` Nr. 4 | In der Zugriffssicht ist der fehlende Rollenstand zu einer beizutragenden Zuweisung bzw. offenen Rolle-`ASSIGN`-Anfrage ein inkonsistenter Lesestand. `effective` und `unended` scheitern mit `POLICY_UNAVAILABLE`, ohne Teilmenge. Eine unbekannte abgefragte Identität liefert weiter leer; einen Speicherfehler propagiert die Quelle nach Nr. 1. | Vollständiger Bestand, Einzelreferenz fehlt, gültiger Beitrag neben fehlender Referenz, Anfrage auf fehlende Rolle, unbekannte Identität sowie echter Speicherfehler. Eine fehlende oder fremde erforderliche Referenz bleibt ununterscheidbar. Fall für leise Filterung muss bei korrekten übrigen Einträgen rot werden. |
| G12 · `SPEC-314` Nr. 1, `SPEC-388` Nr. 1 e) (1) und (2) | Vorhandene Festlegung belegen. Ohne eingebundene Governance fehlen nur die Anfragebeiträge. Mit gebundener Anfragequelle kommen die offenen Beiträge nach den bestehenden Regeln hinzu. | Gespeicherte und offene Beiträge getrennt und überlagernd, bei beiden Quellen mit/ohne gebundene Governance; bei der Vormerkungsquelle auch Ausschluss genau einer Anfrage vor Vereinigung. Mutation verliert ohne Governance den gespeicherten Beitrag oder ignoriert einen gebundenen Beitrag. |
| G13 · `SPEC-356` Nr. 7, `SPEC-235` Nr. 4, `SPEC-236` Nr. 5 und Nr. 8 | Im Quellschutz sind gespeicherte Gleichheit oder eine passende Gleichheitsform ohne Änderungswirkung zulässig. Entfernung und nachgewiesene Ungleichheit ergeben `ATTRIBUTE_SOURCE_MANAGED`. Liegt zu einem neuen Text auf einem gespeicherten Pseudonym kein nutzbares Vergleichsergebnis vor, scheitert der Schutz mit `PSEUDONYMIZATION_UNAVAILABLE`. Ein echter Ausfall des Vergleichsports ist derselbe Fehler im aufrufenden Mutationspfad; die Probe am Wächter allein belegt den Portausfall nicht. | Gleichheitsform eines anderen lesbaren Schlüssels, geprüft ungleich, Entfernen, neuer Text ohne durchgeführten Vergleich, Fehler des Vergleichsports. Die ersten Vergleichszustände folgen dem Quellschutz; der Ausfall führt zu keiner Änderung, keiner ausgehenden Wirkung und keinem Wert im Fehler. Eine Mutation des Markers für durchgeführten Vergleich muss die Fälle fehlender und nachgewiesener Ungleichheit unterscheiden. |

### Prüffälle und Messstellen des Implementer-Laufs

| Punkt | Aufbau und Orakel im tatsächlichen Pfad | Einzelne Gegenprobe |
|---|---|---|
| G1/G3 · Identitätslöschanlass | `MutationParticipantTest` mit `IdentityWelt`, `RecordSicht` und gebundenen Speicherports. Dieselbe Tenant-Transaktion sperrt und schreibt Organisation, Principal und Quelle, liest dann das Identitätsobjekt und übernimmt das Löschdelta. Beobachtet werden das Interleaving von `get(EXCLUSIVE)` und `insertIfAbsent` bzw. `update`, je +1 vor dem Fachlesen, und das Ausbleiben späterer Erhöhungen dieser drei Zeilen auch mit entfernten Organisations- und Verantwortungsrelationen. Der isolierte Aufrufer verwendet den Befehlsspeicher für Replay vor der Sperre und erzwingt je einen Abbruch nach früher Erhöhung und nach dem Delta. | Quellenzeile nur geteilt lesen, Quelle weglassen, Organisation später erhöhen oder Principal erneut im Delta erhöhen. |
| G2/G8/G9 | `MutationParticipantTest` und `MutationGuardTest` beobachten Tenant und Installation am gebundenen Speicher. Der Aufruf mit verwaltetem und anderem Typ wird vor Zugriff und fachlicher Rückgabe abgewiesen. Das Audit-Orakel prüft die Aktion und den erhaltenen Objektbezug. Ist das optionale Relationsfeld vorhanden, muss es zur Relation gehören. Bei `org_unit` fehlt es. | Jeweils die Eingangskontrolle entfernen oder ein Relationsfeld an einer Einheit einsetzen. |
| G3 · Wurzelanlage | `ObjectPortMutationBoundaryTest` bindet eine führende Anlage mit der Form `org_unit`, `OrganisationPort.createUnit` und `organisation.manage` an die wirkliche Objektkomponente. Die instrumentierten Speicherports beobachten in derselben Transaktion Rechtezähler und Ledger vor dem Teilnehmer und diesen vor dem ersten Fachzugriff. Wurzelanlage ohne Relationen liest keine bestehende Objekt- oder Relationszeile und ihr erster Speicherzugriff ist das Einfügen. Abweisung und ein nach dem Einfügen im Audit erzwungener Abbruch lassen keine Teilnehmerwirkung stehen; Replay endet am Ledger. `MutationParticipantTest` beobachtet die tatsächliche ausschließliche Organisationszählerschreibung in `lock`, den unveränderten Stand der übrigen Zähler und das ausbleibende zweite Schreiben in `applied`. `ModuleCreationTest` belegt Signatur und Bindungsform von `OrganisationRootCreation`. Der bestehende Referenzfall `PrincipalIdentityDurchstichTest` verbindet beide Träger in der wirklichen Komposition und prüft Berechtigung, Revision und Replay. | Teilnehmeraufruf vor Ledger oder vor Rechtezähler verschieben; die echte Erhöhung in eine bloße Sperre ändern. |
| G3 · Relationsplanung | `ObjectPortMutationBoundaryTest` benutzt Objekt- und Relationsports mit beobachtetem Endpunkthook und beobachteter Rückwärtssicht. Die reine Attributänderung schreibt das Attribut ohne Endpunkthook. Die bestehende Zielangabe sperrt die beiden Endpunkte vor dem Lesen der Relation. Das geplante Delta ist leer, Version und Speicherstand bleiben unverändert. Ein Teilnehmer kann ein leeres Delta erhalten. `MutationParticipantTest` beobachtet Sperren ohne Erhöhung und ein leeres Relationsdelta ohne Zählerwirkung. | Den Endpunkthook für reine Attributänderungen ausführen, über einen passenden vorhandenen Bezug eine zweite Wirkung melden oder im Hook schon den Zähler erhöhen. |
| G4/G7 | `MutationParticipantTest` vergleicht die geteilten Zählersperren vor dem tatsächlichen `RecordSourceAttributes.led` mit der Anlage ohne Sperren. Zwei Abfragen unter jeweils gelesener Quellrevision beobachten geänderte Schutzvorgaben. Die Sperr- und Schreibproben für `assignmentRevision` verwenden UUIDs um die Vorzeichengrenze mit Dublette und prüfen die gespeicherten Werte und die Aufrufreihenfolge separat. | Beim Update eine geteilte Sperre weglassen oder bei Anlage vorziehen; nach natürlicher UUID-Ordnung sortieren oder die Dublette erneut erhöhen. |
| G5/G6/G11/G12 | `RoleResponsibilitiesTest` und bestehender Owner-Vertragsfall prüfen Bestand und UUID-Form über `AccessMemory` samt Zugriffszähler. `AccessSourcesContractTest` bindet wahlweise Governance, enthält gültige und fehlende bzw. fremde Rollen in beizutragenden Zeilen und prüft auch den technischen Speicherfehler. Rollenbeiträge und Vormerkungen werden in den Varianten aus der Satztabelle vollständig verglichen. | Leere Owner-Liste erlauben, Großschreibung durchlassen, fehlende Rolle übergehen, gespeicherten oder offenen Beitrag auslassen. |
| G10/G13 | `MutationParticipantTest` beobachtet den Ruheeintrag der neu hinzukommenden Relation zu einer bereits mit `LEFT` ausgeschiedenen Identität am gebundenen Katalog- und Zugangs-Double. `MutationGuardTest` unterscheidet die gespeicherte passende Form, ungleichen Text mit Vergleichsmarker, Entfernung und unverglichenen Text. `ObjectPortMutationBoundaryTest` bindet am generischen Objektport einen ausfallenden Vergleich und beobachtet Fehlercode, aufgerufenes Attribut sowie unveränderte Objekt-, Ledger-, Aufgaben-, Audit- und Outbox-Sicht. | Normale registrierte Relation als verwaltet behandeln, Vergleichsmarker ignorieren, Portausfall als fehlenden Vergleich behandeln. |

Bei G13 beobachtet der vorhandene Fall in `PseudonymEqualityFormsTest` die Äquivalenz zweier Textkodierungen
über den aktiven und einen früheren lesbaren Schlüssel. Der vorhandene `EngineObjectWriterTest` beobachtet die
Übernahme der gespeicherten Form und die Marker für die drei Ausgänge am Writer. Die neuen Fälle ergänzen
die IAM-Wächterentscheidung und den tatsächlichen Fehleraufruf in der Objektkomponente.

Die G5-/G6-/G11-Präzisierungen betreffen die in `SPEC-388` Nr. 1 e) bereits gebundene interne Zugriffssicht. Die
G2-/G4-/G7-/G9-Präzisierungen ergänzen die technischen Bedingungen der vorhandenen Teilnehmer- und Wächterpfade.
G8, G10 und G12 können gegen vorhandene Festlegungen geprüft werden. Die zugehörigen Lastenheftkriterien
sind in der folgenden Zuordnung begrenzt. Der produktive Löschpfad trägt seine eigenen Fälle in
[slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) §3.

| Kriterium | Beleg dieses Slice und Grenze |
|---|---|
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative (Zusatzwissen nicht verfügbar) | G13 hält den Fehler im aufrufenden Mutationspfad ohne Änderung oder Ausgabe von Werten. Vollständigen Schlüssel-Lifecycle und Rückführung tragen die Pseudonymisierungsfälle außerhalb dieses Schnitts. |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Boundary (Vertragsfälle), Negative (Mandantenkontext) und Negative (mandantenübergreifende Operation) | G2/G9 prüfen falschen Geltungsraum ohne Speicherzugriff. G11 hält fehlende und fremde erforderliche Verweise ununterscheidbar. Authentisierung, Aussteller und Driving-Adapter sind außerhalb dieses Schnitts. |
| [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) Negative (geführtes Attribut und Berechtigung), Negative (Sperrvermerk), Boundary (Vermerke nach Restore) | G13 hält den Schutz des geführten Attributs im vorhandenen Mutationspfad. Die beiden Lösch- und Archivkriterien liegen bei slice-460. |
| [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Boundary (Löschen), Negative (Zyklen und Mandant) | G3/G4 halten die Serialisierung im gebundenen Wurzelpfad und den Teilnehmervertrag. Die Lösch-, Zyklus- und Referenzfälle am Organisationsport trägt slice-461. |
| [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Boundary (Seiten und Stand), Negative (Mandant) | G5/G6/G11/G12 halten die Beiträge im Lesestand und die leere fachliche Antwort beim fremden Lookup. Die öffentliche Entscheidung samt Seitenbildung und Aufwand gehören zur Berechtigungsabfrage. |

**Gates.** Vorgesehen sind `make test`, getrennte Mutationsproben, `make spec-abdeckung`, `make stempel-check`,
`make docs-check-host` bei Dokumentationsänderungen und `make gates`. `make integration-test` folgt bei fehlenden
oder ungültigen Integrations- oder Generator-Stempeln. Änderungen in den beiden IAM-Modulen und in der
Spezifikation liegen außerhalb der E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Ändert ein Folgeschnitt die
Referenzkomposition, deren Fixtures oder einen dort genannten Skripteingang, gelten die E2E-Läufe aus §2.

### Beobachtete Implementer-Nachweise

Die erste rote Serie lief je Variante mit `make test` im abgetrennten Arbeitsbaum von `2c0681963`.
Die ergänzenden Proben verwenden `e22e03448`. Die produktiven Prüfstellen der Serien sind identisch.
Der Merge `6c33c1d5a` übernimmt Testtags im Quellsatz des Referenzdurchstichs und die Planänderungen von
`565421d11a`. Die von den Mutationen geprüften Produktions- und Unit-Testdateien sind durch den Merge unverändert.

| Punkte | Rot beobachteter Eingriff und Fallgrenze |
|---|---|
| G1 | Bloß geteiltes Lesen lässt den Quellenzähler vor dem Fachlesen fehlen. Eine tatsächlich geschriebene Quellenzeile unter geteilter statt ausschließlicher Sperre bricht die Aufrufspur. Die nachgeschobene Erhöhung im Löschdelta ergibt `[2, 2, 1]` statt `[1, 1, 1]`. |
| G2 und G9 | Entfernen der jeweiligen Scope-Kontrolle lässt den ersten verwalteten Aufruf im fremden Kontext ohne `ScopeViolation` zurückkehren. |
| G3 | Die bloße Wurzelsperre schreibt keine Zählerzeile. Gemeinsame Objektkomponente mit Teilnehmer vor Ledger oder mit zusätzlichem Teilnehmer vor dem Rechtezähler bricht die Spur. Endpunktsperren bei reiner Attributänderung oder ein angekündigtes Delta für den vorhandenen Bezug bricht den Relationsfall. |
| G4 und G7 | Auslassen der geteilten Quellsperre verändert die Spur vor der Quellenabfrage. Natürliche UUID-Ordnung schreibt `80…` vor `7f…` und bricht die `advance`-Probe. |
| G5 und G6 | Eine erlaubte leere Owner-Liste liefert eine fachliche Antwort auf falschen Bestand. Der kanonische Lookup mit erlaubter Großschrift liefert das Paar auch für die ungültige Form. |
| G8 und G10 | Ein Relationsfeld an einer Einheit bricht die Audit-Feldprüfung. Das optionale Relationsfeld darf bei einer Relationsabweisung fehlen. Die Behandlung der registrierten unverwalteten Relation als verwaltet lässt den erwarteten Ruheeintrag für die neu hinzukommende Relation fehlen. |
| G11 und G12 | Die leise ausgefilterte Rollenzuweisung löst den erwarteten Fachfehler nicht aus. Fällt ohne Governance der gespeicherte Vormerkungsbeitrag weg, geht das einzige erwartete Tripel verloren. |
| G13 | Ein ignorierter Vergleichsmarker liefert bei nachgewiesener Ungleichheit den falschen Code. Der als fehlendes Ergebnis fortgeführte technische Vergleichsausfall erreicht den Wächter entgegen der gemessenen Abbruchgrenze. |

`make integration-test` meldete auf `eed7a0cfb` Exit 0. Die drei Adapter-Einheiten Archiv, Persistenz und
Keycloak liefen neu. Die beiden Generatorbelege waren gültig, davon einer als Stichprobe. `976cbe687`
trägt die vom Lauf geschriebenen Integrationsstempel. Nach dem Merge meldeten `make contract-test`,
`make spec-abdeckung`, `make docs-check-host` und `make stempel-check` Exit 0 auf `6c33c1d5a`.
Die Matrix hatte keine Formbefunde, der Vertragsbericht 558 bestandene Fälle. `make stempel-check` meldete
keine ungültige Integrations- oder Generator-Einheit. Der Diff gegen `565421d11a` enthält keinen
E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

### Fall → Ziel

Der Name des Sperrtests benennt die beobachteten exklusiven Zählersperren im Endpunkthook. Der Objektportfall
belegt für eine bestehende Relationskante getrennt die Endpunktsperren vor dem Lesen der Relation.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `MutationParticipantTest` „vor den Objektzeilen sperrt der Teilnehmer allein die Zähler der Identitäten, aufsteigend“ | `MutationParticipantTest` „der Endpunkthook sperrt allein die Zähler der Identitäten in vorzeichenloser Reihenfolge“ | Ziel hält alles |

## 4. Trigger

**Start** (`next` → `in-progress`): [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) liegt
in `done/` und der WIP-Platz nach [§5 der Welle](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.
Der isolierte Teilnehmerfall nutzt den vorhandenen Mutations- und Speichervertrag. Wurzelanlage und G13 sind
in der bestehenden Komposition aufrufbar. Die offenen IAM-Träger liegen außerhalb der Startbedingungen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein für G2 bis G13 erforderlicher Produktpfad lässt sich nicht im geplanten
  Teilnehmer-, Wächter- oder Lesevertrag belegen. §3 benennt den fehlenden Aufrufer und seine Abnahmegrenze.
- **Rückführungsbeleg:** Der produktive Quellenpfad löste die Rückführung aus. Schnitt und Träger stehen in §3.

- **Rückführungsbeleg G3:** Die Wurzelanlage und der vorhandene Objektmutationspfad decken die lokalen Proben ab.
  Für die übrigen Organisationsbefehle gibt es den deklarierten Port. Die wirksamen Deltas und ihre
  Erhöhungsanlässe belegen die in §3 verankerten IAM-Träger. Die Sperre einer beim Deltaabgleich unveränderten
  Relationskante bleibt im lokalen Fall beobachtbar.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- G1/G3 berühren die Sperrfolge und den Zeitpunkt der Zählererhöhung. Die Transaktionsprobe aus §3 beobachtet
  beide Grenzen vor dem Lesen oder Prüfen und hält die folgenlose Wiederholung.
  **Ausgang:** entfallen für den isolierten Teilnehmer- und den beobachteten Wurzelanlagepfad.
- Für die wirksamen Produktdeltas fehlen Aufrufer. **Ausgang:** eingetreten. Die Produktabnahme liegt bei
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md),
  [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) und
  [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md).

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation und
Quellen von `open-iam-identity` und `open-iam-access`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
