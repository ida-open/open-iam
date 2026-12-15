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

**Ziel:** Der Slice prüft dreizehn Nachweispunkte (G1 bis G13) aus der Fallmatrix von
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) §3. Sie betreffen die Zähler, den Teilnehmer
und den Wächter in `open-iam-identity` sowie die Rollen-, Verantwortlichkeits- und Vormerkungssicht in
`open-iam-access`. §3 bindet die Festlegungen an die einzelnen Fallorakel.

- G1: Der IAM-Teilnehmer erwirbt und erhöht `iam_source_revision` beim eindeutigen Identitätslöschanlass
  ausschließlich, nach dem Zuordnungszähler und vor `assignmentRevision` (`SPEC-362` Nr. 4). Der Teilnehmerfall
  beobachtet den Zugriff vor dem Lesen des Identitätsobjekts.
- G2: `IdentityMutationParticipant.rejected` weist eine Transaktion eines anderen Mandanten mit `ScopeViolation` ab.
  `SPEC-341` Nr. 1 c) bindet diese Prüfung an die Audit-Umformung des Identitätsmoduls vor jedem Speicherzugriff
  und vor der Rückgabe des Entwurfs. Fälle für verwaltete und gewöhnliche Typen prüfen diese Grenze.
- G3: Der Objektportfall beobachtet bei der Wurzelanlage Rechtezähler und Ledger vor dem testgebundenen
  Teilnehmer und das Einfügen der Einheit danach. Der IAM-Teilnehmerfall beobachtet die ausschließliche,
  einmalige Organisationszählerschreibung in `lock` bei unveränderten übrigen Zählern. Der bestehende Referenzfall
  prüft Berechtigung, Revision und Replay in der gebundenen Komposition. Beim erneut gewünschten bestehenden
  Relationsbezug beobachtet der Objektportfall den Endpunkthook für beide Referenzen vor dem Relationslesen.
  Getrennte IAM-Teilnehmerfälle prüfen die exklusiven Zählersperren und unveränderte Zähler beim leeren Delta.
  Weitere Produktfälle mit `OrganisationPort`, `IdentityPort` und Identitätslöschung tragen die in §3 verankerten
  IAM-Slices.
- G4: Bei gewöhnlicher Änderung einer vorhandenen Identität sperrt der Teilnehmer Zuordnungs- und Quellenzähler
  geteilt vor dem Lesen der Schutzvorgaben. Der Fall beobachtet die Anlage ohne diese beiden Sperraufrufe.
  Nach Erhöhung des Quellenzählers des Mandanten liest die Probe die geänderte Konfiguration derselben Quelle.
- G5: Fehlende oder leere `owners` sowie ungültige Owner-Einträge führen zu `POLICY_UNAVAILABLE`. Ein gültiger
  Principal ohne zugeordnete Identität trägt kein Paar bei (`SPEC-388` Nr. 1 e) (3)).
- G6: `ownersOf` beantwortet eine Rollenkennung außerhalb der kanonischen UUID-Textform mit `count = 0` und
  leerer Liste vor dem Rollen-Speicherzugriff (`SPEC-388` Nr. 1 e) (4)).
- G7: Die kanonische UUID-Textform ordnet die Zähler wie die vorzeichenlose Bytefolge. Die getrennten Proben prüfen
  den Sperrerwerb und die Zählerschreibung je Identität in dieser Ordnung (`SPEC-341` Nr. 9 und Nr. 11 b)).
- G8: Beim verwalteten Schreibversuch auf eine Relation darf der Audit-Entwurf deren bekannte `relationTypeId`
  tragen. Bei einer Einheit fehlt das Relationsfeld. `SPEC-341` Nr. 3 b) begrenzt die Kennungen auf den Audit-Anlass.
- G9: `IdentityMutationGuard.check` weist einen fremden Tenant-Kontext oder einen Installationskontext mit
  `ScopeViolation` ab. Die Prüfung liegt vor fachlicher Verzweigung und Speicherzugriff (`SPEC-366` Nr. 1 a)).
- G10: Der Fall prüft den Ruheeintrag für eine neu hinzukommende, deklarierte unverwaltete Relation zu einer
  bereits ausgetretenen Identität. Systemgeführte und im Katalog fehlende Relationen ergeben im Aufbau keinen Eintrag.
- G11: Eine fehlende oder fremde Rolle zu einer beizutragenden Zuweisung oder offenen Anfrage führt bei
  `effective` bzw. `unended` zu `POLICY_UNAVAILABLE` ohne Teilantwort (`SPEC-388` Nr. 1 e) (1)).
- G12: Die Rollen- und Vormerkungsquellen liefern gespeicherte Beiträge auch ohne gebundenen Anfrageport.
  Mit Port prüfen die Fälle den Zusammenfluss mit den vom Double bereits als offen gelieferten Beiträgen
  (`SPEC-388` Nr. 1 e) (1) und (2)).
- G13: Bei einem geführten, pseudonymisiert gespeicherten Attribut unterscheidet der Wächter gespeicherte
  Gleichheit, nachgewiesene Ungleichheit, Entfernung und neuen Text ohne nutzbares Vergleichsergebnis
  (`SPEC-356` Nr. 7). Der generische Objektportfall beobachtet den technischen Ausfall des gebundenen
  Vergleichsports und den Abbruch ohne Schreibwirkung. Die Träger der Gleichheitsformen stehen in §3.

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

- [x] Zähler und Schreibreihenfolge (verbleibender Teil von G1 und G3, G4, G7). Bei der Wurzelanlage beobachtet
      der Objektportfall Rechtezähler und Ledger vor dem testgebundenen Teilnehmer sowie das Einfügen danach.
      Der IAM-Teilnehmerfall beobachtet die ausschließliche, einmalige Organisationszählerschreibung in `lock`
      und unveränderte übrige Zähler. Der bestehende Referenzfall prüft Berechtigung, Revision und Replay.
      Beim eindeutigen Identitätslöschanlass beobachtet der Teilnehmerfall die ausschließliche, einmalige
      Erhöhung von Organisations-, Zuordnungs- und Quellenzähler in dieser Reihenfolge vor dem Lesen. Das gilt
      auch für eine neue Quellenzählerzeile. `applied` lässt diese Stände bestehen. Das getrennte isolierte
      Testskript mit Befehlsspeicher prüft Abweisung, Rollback und Wiederholung ohne neue Zählerwirkung.
      Der Objektportfall beobachtet bei einer Attributänderung den ausbleibenden Endpunkthook. Bei erneut
      gewünschtem Bezug beobachtet er den Hook für beide Referenzen vor dem Relationslesen und das leere
      Delta. Getrennte IAM-Teilnehmerfälle prüfen exklusive Endpunktsperren und unveränderte Zähler bei
      vorgegebenem leerem Delta. G4 prüft die geteilten Zählersperren vor dem Lesen der Schutzvorgaben sowie
      die geänderte Konfiguration derselben Quelle nach Erhöhung des Quellenzählers des Mandanten.
      G7 prüft `advance` separat und einmal je betroffener Identität in vorzeichenloser UUID-Ordnung.
- [x] Grenzen von Teilnehmer und Wächter (G2, G8, G9, G10, G13). Die Fälle prüfen den fremden Geltungsraum vor
      Portzugriff, die zulässigen Audit-Felder und den Ruheeintrag einer neu hinzukommenden, deklarierten
      unverwalteten Relation zu einer bereits ausgetretenen Identität. Wächter und Objektport halten die
      Zustände der pseudonymisierten Gleichheit sowie den Abbruch bei technischem Ausfall des Vergleichsports.
- [x] Zugriffssicht (G5, G6, G11, G12). Die Rollen- und Vormerkungsquellen liefern gespeicherte Beiträge
      mit und ohne gebundenen Anfrageport. Mit Port nehmen sie die bereits als offen gelieferten Beiträge auf.
      Die Fälle unterscheiden ungültige Owner oder fehlende Rollenverweise im Lesestand von fachlicher
      Abwesenheit und wahren die Formgrenze vor dem Rollen-Speicherzugriff.
- [x] Für die in §3 zugeordneten Fälle bestehen getaggte Unit-Nachweise und einzeln rot gesehene Mutationen
      im getrennten Arbeitsbaum des committeten Stands. Die aus der Satztabelle erforderlichen Fortschreibungen
      behalten je eine Historienzeile. Jede Probe hält den Wortlaut ihrer Festlegung.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün. `make stempel-check` weist gültige Stempel für Integrations- und Generator-Einheiten aus.
      E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), wenn der Diff einen
      Auslöser ändert.
- [x] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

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
| G12 | `RecordEffectiveRoles.unended` und `RecordPlannedAccess.planned`: gespeicherte Beiträge mit und ohne gebundenen Anfrageport. |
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
Im Architect-Ausgangsstand hielt `IdentityMutationParticipant.lock` den Quellenzähler geteilt. Die
Teilnehmerprobe beobachtet den exklusiven Erwerb und die Erhöhung vor dem Lesen. Das getrennte isolierte
Testskript mit Befehlsspeicher beobachtet unveränderte Zählerstände bei Abweisung, Rollback und Wiederholung
ohne neue Wirkung. Der Vollpfad muss den Teilnehmer beim tatsächlichen Löschen einschließlich der
Wiederanwendung nach Restore aufrufen.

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

**G3 und tatsächliche Phase.** Der Objektportfall zur Wurzelanlage beobachtet Rechtezähler und Ledger vor
dem Aufruf des testgebundenen Teilnehmers sowie das Einfügen der Einheit danach. Sein Zählerzeuge prüft
Rücknahme bei Abweisung und Auditfehler sowie die Wiederholung am Ledger. `MutationParticipantTest`
beobachtet die ausschließliche und einmalige Organisationszählerschreibung in `lock` und unveränderte
übrige Zähler. Der bestehende `PrincipalIdentityDurchstichTest` führt die echte Komposition aus und prüft
Berechtigung, Organisationsrevision und Replay.

Der Teilnehmerfall für den eindeutigen Identitätslöschanlass führt `lock`, den ersten fachlichen Lesezugriff
und `applied` in derselben Transaktion aus. Ausschließlicher Erwerb und Erhöhung folgen in der Reihenfolge
Organisationszähler, Zuordnungszähler (`PrincipalState.revision`), Quellenzähler. Für jede Zeile gilt einmal +1,
auch bei erstmaliger Anlage. `applied` lässt diese Stände bestehen. Abweisung, Rollback und Replay erfasst
das getrennte isolierte Testskript mit Befehlsspeicher. G1 trägt daran den exklusiven Quellenzugriff.

Bei einer Attributänderung ohne Relationsangabe bleibt der Endpunkthook im Objektportfall aus. Für den erneut
gewünschten bestehenden Bezug beobachtet der Fall den Hook für beide Referenzen vor dem Relationslesen und
das leere Delta. Zwei IAM-Teilnehmerfälle prüfen die exklusive Sperrung der Identitätszähler und die unveränderten
Zählerstände bei vorgegebenem leerem Delta. Die separate G7-Probe beobachtet die tatsächliche Zählerschreibung
in `advance` für eine bekannte betroffene Menge.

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
| G1/G3 · `SPEC-362` Nr. 4 Satz nach d), `SPEC-386` Nr. 6, `SPEC-341` Nr. 9, `SPEC-346` Nr. 10 | Teilnehmerfall für den eindeutigen Löschanlass. In derselben Transaktion vor Lesen des Identitätsobjekts Organisationszähler → Zuordnungszähler → Quellenzähler exklusiv und jeweils genau +1, mit unverändertem Stand in `applied`. | Vorhandene und neue Zählerzeile. Eine ausgelassene, doppelte, zu späte oder geteilte Zählererhöhung bricht die passende Probe. Das getrennte isolierte Testskript mit Befehlsspeicher prüft Abweisung, Rollback und Replay. |
| G1 · `SPEC-362` Nr. 4 b), Nr. 5 und Nr. 6, `SPEC-125` g) und h) | Träger [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) §2 und §3. Dessen Abnahme hält atomare Entknüpfung, Umwandlung zu `DELETED`, dauerhafte Ablage und Wiederanwendung aus dem Löschprotokoll. | Ohne Verknüpfung oder Sperre kein erfundener Vermerk. Verknüpft und gesperrt: Löschung oder Wiederanwendung, Rollback, anschließender Quellenlauf. Weglassen eines Vermerks, der Entknüpfung oder der ausstehenden Ablage macht die jeweilige Probe rot. |
| G2 · `SPEC-341` Nr. 1 c) und Nr. 3 b), Mandantenbindung nach Nr. 6 | Die technische Grenze von `IdentityMutationParticipant.rejected` präzisieren: Tenant-Transaktion des Aufrufs, `ScopeViolation` bei Widerspruch vor Zugriff oder Rückgabe des Entwurfs. Form des Aufruferfehlers nach `SPEC-441` Nr. 2 g). | Eigener Mandant, fremder Tenant-Kontext und `INSTALLATION`. Verwalteter und anderer Typ. Entfernt die Implementierung die Eingangskontrolle, wird die Probe am speicherlosen Rückgabepfad rot. |
| G3 · `SPEC-440` Nr. 5, `SPEC-337` Nr. 2 und Nr. 4, `SPEC-386` Nr. 6 | Objektportfall mit Rechtezähler und Ledger vor testgebundenem Teilnehmer, danach Einfügen der Einheit. IAM-Teilnehmerfall mit exklusiver, einmaliger Organisationszählerschreibung in `lock` und unveränderten übrigen Zählern. Referenzfall mit Berechtigung, Revision und Replay in der realen Komposition. | Teilnehmeraufruf vor Ledger oder vor Rechtezähler bricht die Spur im Objektportfall. Eine bloße Sperre anstelle der Zählerschreibung bricht den IAM-Teilnehmerfall. |
| G3 · `SPEC-440` Nr. 2 d) und e), `SPEC-341` Nr. 1 c) | Die reine Attributänderung am generischen Objektport umgeht den Endpunkthook. Beim bestehenden Bezug beobachtet der Fall den Hook für beide Referenzen vor dem Relationslesen und das leere Delta. Zwei IAM-Teilnehmerfälle prüfen exklusive Sperren und unveränderte Zähler bei vorgegebenem leerem Delta. | Attributänderung ohne Relationsangabe sowie erneut gewünschter vorhandener Bezug. Frühes Erhöhen allein beim Endpunkthook bricht den IAM-Fall. Produktive Fachbefehle und deren `advance`-Aufrufe belegen die nachfolgenden Träger. |
| G3 · `SPEC-337` Nr. 2 und Nr. 4 bis Nr. 7, `SPEC-338` Nr. 2 und Nr. 4, `SPEC-341` Nr. 7, Nr. 9 und Nr. 11 b) | Produktive Deltas und frühe Erhöhung vor den Prüfungen: [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) für Organisationsbefehle, [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) für Anlage und Verantwortung über `IdentityPort`, [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) für produktive Identitätslöschung und Restore. | Die Träger prüfen wirksame und wirkungslose Aufträge, Abweisung, Rollback und Replay im jeweiligen Produktpfad. |
| G4 · `SPEC-341` Nr. 1 c), `SPEC-386` Nr. 6, `SPEC-346` Nr. 10, `SPEC-362` Nr. 4, `SPEC-356` Nr. 7 | Die Sperre beim Lesen der Schutzvorgaben einer vorhandenen Identität ist geteilt. Die exklusiven Anlässe liegen bei G1/G3. Die reine Anlage ohne beteiligte Zuordnung benötigt die beiden geteilten Zählersperren des Änderungswegs nicht. | Die Probe erfasst Reihenfolge und Modus vor der Quellenabfrage. Zwischen den Abfragen erhöht der Aufbau den Quellenzähler des Mandanten und ändert die Schutzkonfiguration derselben Quelle von `mail` auf `name`. Auslassen einer Sperre oder zusätzlicher Sperrerwerb bei Anlage macht den Fall rot. |
| G5 · `SPEC-388` Nr. 1 e) (3) und (4), `SPEC-308` Nr. 1 b) | In der Zugriffssicht bleibt eine ungültige Owner-Definition leseseitig ein Fehler `POLICY_UNAVAILABLE`. Code zieht bei explizit leerem `owners` nach; der Fehler gilt auch bei fehlendem Feld oder nicht kanonischem Eintrag. Ein gültiger Owner ohne zugeordnete Identität trägt kein Paar. Die technische Unterscheidung ist im Zugriffsvertrag zu präzisieren. | Fehlend, leer, unlesbar, kanonischer Owner ohne Identität sowie zugeordnet. Vorhandenes kanonisch ungültiges Beispiel aus `RoleResponsibilitiesTest` übernimmt den Nachweis, eigener Leerlistenfall fängt das Übergehen der ungültigen Definition; der Vertragsfall behält die gültige Abwesenheit. |
| G6 · `SPEC-314` Nr. 8 b), `SPEC-388` Nr. 1 e) (4) | Die interne Rollenkennungsform der Zugriffssicht ist kanonischer UUID-Text. Eine nicht kanonische Eingabe an `ownersOf` ist vor dem Rollen-Speicherzugriff ungültig und liefert eine leere Antwort mit `count = 0`. Gespeicherte fehlerhafte Verweise fallen unter G11. | Kanonisches Pendant findet im selben Mandanten tatsächlich ein Paar. Die Großbuchstabenform und eine syntaktisch ungültige Form liefern leer ohne Rollen-Speicheraufruf. Eine Mutation akzeptiert die alternative Kodierung und lässt die Probe rot werden. |
| G7 · `SPEC-341` Nr. 9 und Nr. 11 b), Ordnungsvergleich `SPEC-441` Nr. 4 e) und `SPEC-446` Nr. 3 f) | Aufsteigend meint vorzeichenlose UUID-Bytefolge. Die Sortierung des kanonischen Texts hat dieselbe Ordnung; im Spec-Satz für den Zähler präzisieren. `DesiredStateRecorder` sortiert bei anderen Sperrmengen. Sein Pfad ist von der Entscheidung unberührt. | UUIDs beiderseits `7f…`/`80…`, Dublette und vertauschte Eingabe. `lockBeforeObjects` belegt den Sperrerwerb. `advance` belegt separat die Erhöhung der betroffenen Zähler in vorzeichenloser Reihenfolge, jede Zeile einmal. Wechsel zu vorzeichenbehafteter natürlicher UUID-Ordnung bzw. fehlende Deduplizierung machen die Probe rot. |
| G8 · `SPEC-341` Nr. 3 b), `SPEC-337` Nr. 3 und Nr. 7, `SPEC-300` Nr. 6 | Der Audit-Entwurf darf bei Abweisung eines Schreibversuchs auf eine bekannte verwaltete Relation deren `relationTypeId` tragen. Für `org_unit` fehlt das Relationsfeld. Eine angegebene Einheitskennung entspricht dem bekannten Objektbezug. | Bekannte Organisationsrelation, `identity_responsible`, `org_unit` und ein anderer Typ. Eine angestrebte Kennung oder ein Relationsfeld an einer Einheit bricht die Probe. |
| G9 · `SPEC-366` Nr. 1 a), `SPEC-341` Nr. 6, `SPEC-300` Nr. 5 und Nr. 6 | Für den `MutationGuard` dieselbe technische Scope-Grenze wie G2 festlegen. Ein widersprüchlicher Aufruf endet vor den fachlichen Verzweigungen und vor Quellenzugriff. | Eigener Mandant behält die fachliche Abweisung des verwalteten Typs. In fremdem Tenant oder `INSTALLATION` wirft derselbe Aufruf `ScopeViolation` ohne Speicherzugriff. Entfernen der Eingangskontrolle macht die Probe auch am speicherlosen Pfad rot. |
| G10 · `SPEC-340` Nr. 1 a), `SPEC-253` Nr. 12 d) | Im gebundenen Registry-Paar ist ein registrierter Typ ohne `managed`-Kennzeichnung als nicht verwaltet markiert. Fehlende Relationsdeklaration erzeugt keinen Ruheeintrag. Die Kombination aus registrierter Relation und fehlendem Zugriffseintrag ist kein Zustand dieser Bindung und begründet keine negative fachliche Erlaubnis. | Eine neu hinzukommende, deklarierte unverwaltete Relation zu einer bereits ausgetretenen Identität erhält den Ruheeintrag. Die systemgeführte bleibt ausgenommen, die nicht deklarierte erzeugt keinen Eintrag. Der Mutant behandelt die normale Relation als verwaltet oder schreibt ohne Deklaration. Ein isoliert fehlender Registry-Eintrag einer sonst registrierten Relation gehört nicht zur Abnahme. |
| G11 · `SPEC-388` Nr. 1 e) (1) und (4), `SPEC-308` Nr. 4 | In der Zugriffssicht ist der fehlende Rollenstand zu einer beizutragenden Zuweisung bzw. offenen Rolle-`ASSIGN`-Anfrage ein inkonsistenter Lesestand. `effective` und `unended` scheitern mit `POLICY_UNAVAILABLE`, ohne Teilmenge. Eine unbekannte abgefragte Identität liefert weiter leer; einen Speicherfehler propagiert die Quelle nach Nr. 1. | Vollständiger Bestand, Einzelreferenz fehlt, gültiger Beitrag neben fehlender Referenz, Anfrage auf fehlende Rolle, unbekannte Identität sowie echter Speicherfehler. Eine fehlende oder fremde erforderliche Referenz bleibt ununterscheidbar. Fall für leise Filterung muss bei korrekten übrigen Einträgen rot werden. |
| G12 · `SPEC-314` Nr. 1, `SPEC-388` Nr. 1 e) (1) und (2) | Beide Quellen liefern gespeicherte Beiträge auch ohne gebundenen Anfrageport. Mit Port vereinigen sie diese mit den bereits als offen gelieferten Beiträgen. | Gespeicherte und gelieferte Beiträge getrennt und überlagernd, bei beiden Quellen mit und ohne Anfrageport-Double. Die Vormerkungsquelle schließt genau eine Anfrage vor der Vereinigung aus. Auslassen eines gespeicherten oder gelieferten Beitrags bricht die Probe. |
| G13 · `SPEC-356` Nr. 7, `SPEC-235` Nr. 4, `SPEC-236` Nr. 5 und Nr. 8 | Im Quellschutz sind gespeicherte Gleichheit oder eine passende Gleichheitsform ohne Änderungswirkung zulässig. Entfernung und nachgewiesene Ungleichheit ergeben `ATTRIBUTE_SOURCE_MANAGED`. Liegt zu einem neuen Text auf einem gespeicherten Pseudonym kein nutzbares Vergleichsergebnis vor, scheitert der Schutz mit `PSEUDONYMIZATION_UNAVAILABLE`. Ein echter Ausfall des Vergleichsports ist derselbe Fehler im aufrufenden Mutationspfad; die Probe am Wächter allein belegt den Portausfall nicht. | Gleichheitsform eines anderen lesbaren Schlüssels, geprüft ungleich, Entfernen, neuer Text ohne durchgeführten Vergleich, Fehler des Vergleichsports. Die ersten Vergleichszustände folgen dem Quellschutz; der Ausfall führt zu keiner Änderung, keiner ausgehenden Wirkung und keinem Wert im Fehler. Eine Mutation des Markers für durchgeführten Vergleich muss die Fälle fehlender und nachgewiesener Ungleichheit unterscheiden. |

### Prüffälle und Messstellen des Implementer-Laufs

| Punkt | Aufbau und Orakel im tatsächlichen Pfad | Einzelne Gegenprobe |
|---|---|---|
| G1/G3 · Identitätslöschanlass | `MutationParticipantTest` beobachtet in einer Tenant-Transaktion den exklusiven Erwerb und +1 für Organisation, Principal und Quelle vor dem Lesen des Identitätsobjekts. `applied` lässt diese Zähler auch bei mitgelieferten entfernten Organisations- und Verantwortungsrelationen bestehen. Das getrennte isolierte Testskript nutzt den Befehlsspeicher vor der Sperre für Replay und erzwingt je einen Abbruch nach früher Erhöhung und nach dem Delta. | Quellenzeile nur geteilt lesen, Quelle weglassen, Organisation später erhöhen oder Principal erneut im Delta erhöhen. |
| G2/G8/G9 | `MutationParticipantTest` und `MutationGuardTest` beobachten Tenant und Installation am gebundenen Speicher. Der Aufruf mit verwaltetem und anderem Typ wird vor Zugriff und fachlicher Rückgabe abgewiesen. Das Audit-Orakel prüft die Aktion und den erhaltenen Objektbezug. Ist das optionale Relationsfeld vorhanden, muss es zur Relation gehören. Bei `org_unit` fehlt es. | Jeweils die Eingangskontrolle entfernen oder ein Relationsfeld an einer Einheit einsetzen. |
| G3 · Wurzelanlage | `ObjectPortMutationBoundaryTest` bindet eine führende Anlage mit der Form `org_unit`, `OrganisationPort.createUnit` und `organisation.manage` an die Objektkomponente. Die Spur zeigt Rechtezähler, Ledger, testgebundenen Teilnehmer und anschließend das Einfügen in derselben Transaktion. Der Zählerzeuge prüft Abweisung, Rücknahme bei Auditfehler und Wiederholung. `MutationParticipantTest` beobachtet die ausschließliche Organisationszählerschreibung in `lock`, die unveränderten übrigen Zähler und den Stand nach `applied`. `ModuleCreationTest` prüft die Bindungsform von `OrganisationRootCreation`. Der bestehende `PrincipalIdentityDurchstichTest` prüft im echten Kompositionsaufbau Berechtigung, Revision und Replay. | Teilnehmer vor Ledger oder vor Rechtezähler aufrufen. Die IAM-Zählerschreibung in eine bloße Sperre ändern. |
| G3 · Relationsplanung | `ObjectPortMutationBoundaryTest` beobachtet den ausbleibenden Endpunkthook bei reiner Attributänderung. Bei bestehender Zielangabe beobachtet er den Hook für beide Referenzen vor dem Relationslesen, das leere Delta und unveränderte Version sowie Speicherstände. `MutationParticipantTest` prüft exklusive Zählersperren der Identitäts-Endpunkte und unveränderte Zähler nach vorgegebenem leerem Delta in getrennten Fällen. | Endpunkthook für reine Attributänderungen ausführen, für vorhandenen Bezug eine Wirkung melden oder im Hook schon den Zähler erhöhen. |
| G4/G7 | `MutationParticipantTest` vergleicht die geteilten Zählersperren vor `RecordSourceAttributes.led` mit der Anlage ohne diese Sperren. Nach Erhöhung des Quellenzählers des Mandanten liefert die Konfiguration derselben Quelle bei der zweiten Abfrage `name` anstelle von `mail`. Die Sperr- und Schreibproben für `assignmentRevision` verwenden UUIDs um die Vorzeichengrenze mit Dublette und prüfen die gespeicherten Werte und die Aufrufreihenfolge separat. | Beim Update eine geteilte Sperre weglassen oder bei Anlage vorziehen. UUIDs nach natürlicher Ordnung sortieren oder die Dublette erneut erhöhen. |
| G5/G6/G11/G12 | `RoleResponsibilitiesTest` und der bestehende Owner-Vertragsfall prüfen Bestand und UUID-Form über `AccessMemory` samt Zugriffszähler. `AccessSourcesContractTest` enthält gültige sowie fehlende oder fremde Rollen in beizutragenden Zeilen und prüft den technischen Speicherfehler. Rollenbeiträge und Vormerkungen werden ohne gebundenen Anfrageport und mit bereits als offen gelieferten Beiträgen des Port-Doubles vollständig verglichen. | Leere Owner-Liste erlauben, Großschreibung durchlassen, fehlende Rolle übergehen, gespeicherten oder gelieferten offenen Beitrag auslassen. |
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
| [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Boundary (Löschen), Negative (Zyklen und Mandant) | G3/G4 halten die Aufrufspur der Wurzelanlage, die getrennte Zählerschreibung und den Teilnehmervertrag. Die Lösch-, Zyklus- und Referenzfälle am Organisationsport trägt slice-461. |
| [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Boundary (Seiten und Stand), Negative (Mandant) | G5/G6/G11/G12 halten die Beiträge im Lesestand, die leere fachliche Antwort auf eine ungeeignete Rollenkennung bzw. unbekannte Identität und den Fehler bei einem fehlenden oder fremden Rollenverweis. Die öffentliche Entscheidung samt Seitenbildung und Aufwand gehören zur Berechtigungsabfrage. |

**Gates.** Vorgesehen sind `make test`, getrennte Mutationsproben, `make spec-abdeckung`, `make stempel-check`,
`make docs-check-host` bei Dokumentationsänderungen und `make gates`. `make integration-test` folgt bei fehlenden
oder ungültigen Integrations- oder Generator-Stempeln. Änderungen in den beiden IAM-Modulen und in der
Spezifikation liegen außerhalb der E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Ändert ein Folgeschnitt die
Referenzkomposition, deren Fixtures oder einen dort genannten Skripteingang, gelten die E2E-Läufe aus §2.

### Beobachtete Implementer-Nachweise

Die erste rote Serie lief je Variante mit `make test` im abgetrennten Arbeitsbaum von `2c0681963`.
Die ergänzenden Proben verwenden `e22e03448`. Die Review-Gegenproben liefen auf `c087f87ef`.

| Punkte | Rot beobachteter Eingriff und Fallgrenze |
|---|---|
| G1 | Bloß geteiltes Lesen lässt den Quellenzähler vor dem Fachlesen fehlen. Eine tatsächlich geschriebene Quellenzeile unter geteilter statt ausschließlicher Sperre bricht die Aufrufspur. Die nachgeschobene Erhöhung im Löschdelta ergibt `[2, 2, 1]` statt `[1, 1, 1]`. |
| G2 und G9 | Entfernen der jeweiligen Scope-Kontrolle lässt den ersten verwalteten Aufruf im fremden Kontext ohne `ScopeViolation` zurückkehren. |
| G3 | Die bloße Wurzelsperre schreibt keine Zählerzeile. Gemeinsame Objektkomponente mit Teilnehmer vor Ledger oder mit zusätzlichem Teilnehmer vor dem Rechtezähler bricht die Spur. Endpunktsperren bei reiner Attributänderung oder ein angekündigtes Delta für den vorhandenen Bezug bricht den Relationsfall. |
| G4 und G7 | Auslassen der geteilten Quellsperre verändert die Spur vor der Quellenabfrage. Natürliche UUID-Ordnung schreibt `80…` vor `7f…` und bricht die `advance`-Probe. |
| G5 und G6 | Eine erlaubte leere Owner-Liste liefert eine fachliche Antwort auf falschen Bestand. Der kanonische Lookup mit erlaubter Großschrift liefert das Paar auch für die ungültige Form. |
| G8 und G10 | Ein Relationsfeld an einer Einheit bricht die Audit-Feldprüfung. Das optionale Relationsfeld darf bei einer Relationsabweisung fehlen. Die Behandlung der registrierten unverwalteten Relation als verwaltet lässt den erwarteten Ruheeintrag für die neu hinzukommende Relation fehlen. |
| G11 und G12 | Die leise ausgefilterte Rollenzuweisung löst den erwarteten Fachfehler nicht aus. Fällt ohne Anfrageport der gespeicherte Vormerkungsbeitrag weg, geht das einzige erwartete Tripel verloren. |
| G13 | Ein ignorierter Vergleichsmarker liefert bei nachgewiesener Ungleichheit den falschen Code. Der als fehlendes Ergebnis fortgeführte technische Vergleichsausfall erreicht den Wächter entgegen der gemessenen Abbruchgrenze. |

`make integration-test` meldete auf `bf17bc568` Exit 0. Die Adapter-Einheiten Archiv, Persistenz und Keycloak
liefen erneut mit PASS. Beide Generatorbelege waren gültig, davon einer als Stichprobe. `ebac2eed9` trägt die
vom Lauf erzeugten Integrationsstempel. `make contract-test`, `make spec-abdeckung`, `make docs-check-host`
und `make stempel-check` meldeten auf `c087f87ef` Exit 0. Der Vertragsbericht nennt 558 bestandene Fälle und die
Matrix keine Formbefunde. Das Vollgate auf `52da825f2` meldete Exit 0 und gültige Integrations- und
Generatorbelege. Der Diff gegen `feb527fe6` enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

### Fall → Ziel

Der Name des Sperrtests benennt die beobachteten exklusiven Zählersperren im Endpunkthook des
Identity-Teilnehmers. Der getrennte Objektportfall beobachtet bei erneut gewünschter bestehender Relationskante
den Endpunkthook für beide Referenzen vor dem Relationslesen.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `MutationParticipantTest` „vor den Objektzeilen sperrt der Teilnehmer allein die Zähler der Identitäten, aufsteigend“ | `MutationParticipantTest` „der Endpunkthook sperrt allein die Zähler der Identitäten in vorzeichenloser Reihenfolge“ | Ziel hält alles |

## 4. Trigger

**Start** (`next` → `in-progress`): [slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md) liegt
in `done/` und der WIP-Platz nach [§5 der Welle](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.
Der isolierte Teilnehmerfall nutzt den vorhandenen Mutations- und Speichervertrag. Die bestehende Komposition
enthält den Wurzelanlage-Einstieg. Für G13 sind Quellwächter und technischer Abbruch am Vergleichsport getrennt
prüfbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein für G2 bis G13 erforderlicher Produktpfad lässt sich nicht im geplanten
  Teilnehmer-, Wächter- oder Lesevertrag belegen. §3 benennt den fehlenden Aufrufer und seine Abnahmegrenze.
- **Rückführungsbeleg:** Der produktive Quellenpfad löste die Rückführung aus. Schnitt und Träger stehen in §3.

- **Rückführungsbeleg G3:** Für die Wurzelanlage tragen die Objektport-, IAM-Teilnehmer- und Referenzfälle
  die in §3 benannten Orakel. Beim erneut gewünschten vorhandenen Bezug beobachtet der generische Objektportfall
  den Endpunkthook für beide Referenzen vor dem Relationslesen. Die exklusiven Sperren und die
  unveränderten Zähler bei vorgegebenem leerem Delta beobachten zwei getrennte IAM-Teilnehmerfälle. Die wirksamen Deltas
  und ihre Erhöhungsanlässe belegen die in §3 verankerten IAM-Träger.

## 5. Closure-Trigger

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

- G1/G3 berühren die Sperrfolge und den Zeitpunkt der Zählererhöhung. **Ausgang:** entfallen für die in §3
  beobachteten Grenzen. Der Löschanlass prüft die Zählerschreibung vor dem Lesen. Das getrennte isolierte
  Testskript mit Befehlsspeicher prüft Abweisung, Rollback und Replay. Zur Wurzelanlage belegen getrennte
  Fälle die Aufrufspur bis zum Einfügen, die Organisationszählerschreibung und den Referenzpfad.
- Für die wirksamen Produktdeltas fehlen Aufrufer. **Ausgang:** eingetreten. Die Produktabnahme liegt bei
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md),
  [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) und
  [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md).

## 7. Closure-Notiz

### Lieferung und unabhängige Prüfung

- **Zähler und Schreibreihenfolge (G1, G3, G4, G7):** Die Wurzelanlage hat getrennte Belege für die Aufrufspur
  vor dem Einfügen, die Organisationszählerschreibung und Berechtigung, Revision und Replay in der
  Referenzkomposition. Der isolierte Löschanlass hält die drei Erhöhungen vor dem Lesen und ihre Reihenfolge.
  Getrennte Proben halten Rücknahme und Replay, den Endpunkthook vor dem Relationslesen, die exklusive Zählersperre
  und unveränderte Zähler beim leeren Delta. Weitere Proben prüfen die gewöhnliche Quellabfrage und die
  vorzeichenlose Folge der Zählererhöhungen in `advance`.
- **Teilnehmer und Wächter (G2, G8, G9, G10, G13):** Die Proben halten die Mandantengrenze, die bekannten
  optionalen Audit-Kennungen, den Ruheeintrag einer hinzukommenden Relation zu einer ausgetretenen Identität,
  die Ausgänge des Pseudonymvergleichs und den Abbruch bei technischem Ausfall.
- **Zugriffssicht (G5, G6, G11, G12):** Getrennte Bestände prüfen fehlende und leere Owner. Die Quellen trennen
  ungültige Owner und Rollenverweise von fachlicher Abwesenheit und verbinden gespeicherte Beiträge mit den
  vom gebundenen Anfrageport als offen gelieferten Beiträgen. Die UUID-Formgrenze liegt vor dem Speicherzugriff.
- **Rollenbelege:** [Review](../../../reviews/2026-12-14-slice-416-review.md) in `202b5eedf`,
  [Nachschau](../../../reviews/2026-12-14-slice-416-nachreview.md) in `f45793cec` und
  [Verifikation](../../../reviews/2026-12-14-slice-416-verifikation.md) in `9e86a8c60`.
  F-1 bis F-6 und N-1 sind behoben. Der Verifier bestätigt die drei Lieferpunkte auf `a5063b392`.
  Die Korrektur von N-1 ordnet die Wurzelanlage und die weiteren zusammengesetzten Nachweise ihrem jeweiligen
  Prüfpfad zu. Den Bestandsbefund N-2/V-1 nennt §1 (d) von
  [slice-437](../in-progress/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md).

### Laufbelege

- **Schnitt:** `feb527fe6..a5063b392` umfasst Teilnehmer-, Wächter- und Zugriffssicht in den IAM-Modulen,
  gebundene Testproben in `blf-testing`, die technischen Festlegungen, Test-Sensor, Spec-Matrix und Stempel.
  Der integrierte Stand mit den drei Prüfberichten ist `eeb63eba8`.
- **Vertrag und Matrix:** `make contract-test` auf `c087f87ef` ergab 558 bestandene Fälle. Der Verifier beobachtete
  auf `f45793cec` mit `make spec-abdeckung` 1.977 Fälle mit Kennung, null Formbefunde und eine bytegleiche Matrix.
  `make umzugsbilanz` ordnete dem umbenannten Endpunktsperren-Fall einen Zielfall zu.
- **Mutationsbelege:** 13 rote Varianten auf `2c0681963`, 19 auf `e22e03448`, danach fünf rote und vier grüne
  Zielfälle auf `c087f87ef`. Die Nacharbeit lässt zulässige optionale Audit-Felder und ein leeres Mitschreibdelta
  als Gegenproben passieren. Die [Verifikation](../../../reviews/2026-12-14-slice-416-verifikation.md#laufbelege)
  ordnet die beobachteten Varianten ihrem jeweiligen Stand zu.
- **Integration:** `make integration-test` auf `bf17bc568` ergab fünf gültige Einheiten. Archiv, Persistenz und
  Keycloak liefen neu, eine der beiden Generator-Einheiten lief in der Stichprobe. `ebac2eed9` trägt die erneuerten
  Integrationsstempel. Der Verifier bestätigte auf `f45793cec` mit `make stempel-check` alle fünf Stempel.
- **Hauptzweig-Gates:** `make -j2 gates` auf `main` bei `eeb63eba8` ergab Exit 0 nach 320 s.
  Vertragsbericht und Stempelprüfung waren grün. `make coverage-check` maß für `open-iam-access` 95,1 % Zeilen
  bei Untergrenze 90 % und für `open-iam-identity` 99,7 % bei Untergrenze 95 %. Der Sensor weist für Access
  auf 95 % als rechnerische Untergrenze hin.
- **E2E-Kriterium:** Der Pfad- und Inhaltsabgleich zum Lieferdiff ergibt nach `SPEC-542` Anm. 10 Nr. 7 keinen
  Auslöser. Die Verifikation ordnet den Referenzfall zur Wurzelanlage dem vorhandenen `make e2e-embedded`-Lauf
  auf `1c8e678cf` zu. Der Lauf steht in
  [slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).
  Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und offene Produktbelege

- **Steering-Loop-Eintrag:** Plan, Tag und Fallorakel nennen denselben beobachteten Pfad. Ein testgebundener
  Teilnehmerzeuge trägt die Aufrufphase, der IAM-Teilnehmerfall die tatsächliche Zählerschreibung und der
  Referenzfall den gebundenen Fachpfad. Die Gegenproben unterscheiden zulässige Varianten optionaler Felder und
  leerer Deltas von fachlicher Wirkung. Die zutreffende Festlegung bleibt an der engsten beobachteten Stelle.
- **Beobachtungs-Register:**
  [`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-416.md)
  und [`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-416.md).
- **Folge-Slices:** [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) trägt
  den produktiven Lösch- und Quellenpfad mit Sperrvermerk, Ablage und Restore einschließlich früher
  Identitätsrevisionen. [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) trägt
  die produktiven Organisationsbefehle.
  [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) trägt die Identitätsanlage
  mit Organisations- oder Verantwortungsbezug. Die feste Phasenliste des Bestandsfalls trägt
  [slice-437](../in-progress/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md).
- **Risiken aus §6:** Die beobachteten Ablaufgrenzen sind belegt. Der eingetretene fehlende Produktaufruf liegt
  bei den drei dort genannten IAM-Slices.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation und
Quellen von `open-iam-identity` und `open-iam-access`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
