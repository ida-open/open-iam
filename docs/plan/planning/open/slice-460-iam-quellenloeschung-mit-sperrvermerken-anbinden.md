# Slice slice-460: IAM-Quellenlöschung mit Sperrvermerken anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und j) ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) ·
[ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md).

**Berührte Spec-Stellen:** `SPEC-125` e) bis i) · `SPEC-337` Nr. 4 und Nr. 7 · `SPEC-341` Nr. 1 c), Nr. 7, Nr. 9,
Nr. 10 d) und Nr. 11 b) · `SPEC-388` Nr. 1 b) · `SPEC-440` Nr. 5 g) und Nr. 6 i) ·
`SPEC-362` Nr. 1 bis Nr. 7 ·
`SPEC-340` Nr. 6 · `SPEC-366` Nr. 1 · `SPEC-386` Nr. 6 · `SPEC-411` Nr. 1, Nr. 8 und Nr. 10 · `SPEC-428` Nr. 3 f).

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die produktive IAM-Identitätslöschung bindet alle zuständigen Modulteilnehmer. Ein Quellenlauf lehnt
zum verbleibenden Sperrvermerk passende Datensätze auch nach der Wiederanwendung aus Löschprotokoll und
Vermerkarchiv als gesperrt ab.

**Übernimmt:** Aus
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
G1 den produktiven Verknüpfungs- und Vermerkschreiber sowie die Bindung der vollständigen IAM-Identitätslöschung
mit Ablage, Restore und anschließendem Quellenlauf. G3 steuert die Erhöhung der betroffenen
`assignmentRevision` vor den Prüfungen in der produktiven Löschung und ihrer Wiederanwendung bei.

**Abgrenzung**

- Die isolierte Teilnehmer- und Zählerprobe trägt slice-416. Hier zählt der tatsächliche Aufruf des Teilnehmers in
  der Löschung und ihrer Wiederanwendung.
- Der Archivrahmen der Kernkomposition liegt bei
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) und seine explizite
  Abschaltung bei
  [slice-316](../in-progress/slice-316-explizite-archivabschaltung-anbinden.md).
  Dieser Slice bindet daran die IAM-Quellenteilnehmer
  und ihre Vermerke. Die beiden Einzelschreiber, W4-Vermerkspeicher und tatsächliche Archivwiederanwendung
  samt zugehöriger Herkunfts- und Architekturbelege kommen bereits aus 315. Dieser Slice übernimmt dieselben
  Speicher und Schreiber für seine vollständigen regulären IAM-Quellen- und Identitätslöschwege; alle
  ursprünglich zugeordneten eigenen Aufrufstellen und Wirkungsbelege in §2 bleiben fällig. Der reguläre
  ausstehende Eintragstransport mit Bestätigung/Rückstand/Retry entsteht bereits in 315; die neuen
  Quellen- und Identitätslöschwege benutzen seinen tatsächlich ausgelieferten Vertrag und belegen ihre
  eigene fachliche Wirkung einschließlich der Nachholung bei Wiederanlauf.
- Quellenkonfiguration, Freigabe und allgemeine Quellenlaufregeln gehören zu den Quellenpfaden der IAM-Welle.
  Dieser Slice bindet am vorhandenen Lauf die Verknüpfungsschreibung und die Schutzwirkung der Quellenvermerke.
- Die einfache Objektlöschung belegt [slice-456](slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md).
  Den vollständigen Löschlauf eines Mandanten belegt [slice-458](slice-458-mandantenloeschlauf-im-e2e-belegen.md).

## 2. Definition of Done


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der produktive Quellenlauf schreibt die mandantengebundene Verknüpfung mit der Suchwertform nach
      `SPEC-362` Nr. 2. Der Quellenport erzeugt für berechtigtes Entknüpfen die Sperre `UNLINKED` und hebt
      Sperre oder Vermerk mit `CLEAR` und `ClosedMark` auditiert auf. Ein fehlender Schlüssel oder
      nicht verfügbarer Port stoppt den Lauf mit `SOURCE_BLOCK_UNVERIFIABLE` ohne Wirkung. Der Quellenlauf
      (Anlage und Verknüpfung) und `SourcePort.unlink` geben ihr `CauseSet` an den einzigen Schreiber von
      `iam_source_link` aus [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md); dieser
      Slice erweitert ihn um seine Wege. Die Lesung von `Link` im Prozessbefehl steht aus
      [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md).
  Der Schreiber vereinigt in derselben
      Transaktion in `Link`. Je Weg prüft ein Einheitsfall die Urheber und wird beim Auslassen der Vereinigung rot.
      SEC-53 (k) endet nach dem produktiven Entknüpfen mit `OWN_ADVANTAGE_REJECTED`. Die beiden Gegenproben aus
      [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) zu Vereinigung und Lesung
      von
      `Link` werden im Durchstich rot.
- [ ] Die produktive Identitätslöschung ruft den Zählerteilnehmer und die nach `SPEC-125` h) und i) zuständigen
      Teilnehmer in derselben Transaktion auf. Die organisatorischen und IAM-Teilnehmer halten die Sperrfolge
      und erhöhen die tatsächlich betroffenen `assignmentRevision` in vorzeichenloser UUID-Reihenfolge pro
      Identität einmal vor den einschlägigen fachlichen Prüfungen. Die Löschung entfernt eine Quellverknüpfung
      und schreibt den Sperrvermerk
      `DELETED` oder wandelt eine bestehende Sperre in ihn um. Dieselbe Transaktion speichert den ausstehenden
      Archiveintrag. Abweisung und Rollback lassen die Bestände unverändert. Ohne Quellverknüpfung oder Sperre
      entsteht kein Quellenvermerk. Ein Einheitsfall am produktiven Löschaufruf belegt die Vereinigung der
      Urheber in `Link` für die entfernte Verknüpfung und wird beim Auslassen der Vereinigung rot.
      Beim Löschen der Identität enden auch ihre Zugriffe (`SPEC-424` Nr. 6 b)). Der Weg schreibt über den
      Einzelschreiber von `iam_access_grant` mit `CauseSet`; ein Fall ist rot unter „Weg vereinigt nicht“.
      Dieselbe Löschung ruft den Teilnehmer der Provisionierung aus
      [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) auf: Nach dem Commit
      nennt keine Aufzeichnung über eine Zuordnung eines Kontos die Identität, offen wie vollzogen (Zeile in §3).
      Sie ruft außerdem die Bereinigung der Aufträge nach `SPEC-125` e), die
      [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) für die Wiederanwendung
      gebaut hat, in derselben Transaktion (Zeile in §3); eine zweite Umsetzung entsteht nicht.
      Ruheeinträge zu Beziehungen des gelöschten Objekts enden in derselben Transaktion (RL-1 bis RL-4, jede unter ihrer
      Mutation rot). `ObjectCommandPort.delete` löscht eine Identität: Die Object-Komponente ruft
      `MutationParticipant.removing`, verarbeitet die Wirkungen und weist wegen `participantRequired` nicht mehr ab
      (LO-1 bis LO-12, jede unter ihrer Mutation rot).
- [ ] Nach Commit übernimmt die externe Ablage die ausstehenden `SET`- und `CLEAR`-Einträge wiederholbar.
      Initialisierung und Quellenlauf wenden die Reihenfolge Löschprotokoll vor Vermerken an. Der
      Wiederanlauf hält bei erneut wirksamer Löschung dieselbe Zählerfolge und die Idempotenz bei Wiederholung.
      Er belegt `CLEAR` vor `SET`, `DELETED` vor `UNLINKED` und verhindert Neuanlage und
      Neuverknüpfung zum gesperrten Datensatz. Bei unlesbarer Ablage werden keine Anfragen bedient.
      Klartext des synthetischen Korrelationsmerkmals erscheint weder in den Vermerken noch in Logs,
      Audit, Berichten oder Archivnutzlast. Die Fälle prüfen die Beschränkung auf den betroffenen Mandanten.
      Beim Anwenden eines Quellenvermerks nach Restore prüft der Einheitsfall am Aufrufer, dass der einzige
      Schreiber in derselben Transaktion `unknown` in `Link` vereinigt und dessen Entstehen zählt. Dieser Fall
      wird beim Auslassen der Vereinigung rot. Den entsprechenden Fall für `SourcePort.remove` trägt 510.
- [ ] Neue Fälle tragen `@spec` zu ihren Festlegungen nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Die Closure
      belegt eine neu erzeugte Matrix, gültige Stempel und die erforderlichen Integrations- und E2E-Läufe
      nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Ports und der belegte Wiederanlauf sind dokumentiert, falls sich ihre Bedienung ändert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)


Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/main/` | update | Produktiver Writer für Quellenverknüpfungen und Vermerke, Einbindung von IdentityRemovalParticipant und Zählerteilnehmer, ausstehende `SOURCE_BLOCK`-Einträge und ihre Wiedergabe. |
| `iam/application/open-iam-identity/src/test/` | update | Fachliche Zustände und Mandantengrenze an vorhandenen Testverträgen halten. |
| `referenzanwendung/` | update | IAM-Teilnehmer an den vorhandenen Löschprotokoll- und Archivrahmen binden und den produktiven Ablauf mit PostgreSQL beobachten, einschließlich SEC-53 (k) am Quellenport. |
| `blf/ports/blf-api/src/main/` (`Catalog.kt` mit `MutationParticipant`, `PlannedChange.kt`) | update | Operation `removing`; `RightsChange` erhält `pending` |
| `tools/repo/ports/signaturstand.txt` | update | mit `make port-signaturen-schreiben` |
| `blf/core/blf-engine/src/main/` (`ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectMutationHooks.kt`) | update | Abweisung bei `participantRequired` entfällt an beiden Stellen; Aufruf von `removing`, Vereinigung, Entfernen, eine Prüfung, Audit. Vereinigung und Vertragsrand stehen für das Löschprotokoll in `ArchivedObjectDeletion.kt`; eine zweite Fassung entsteht nicht |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`) | update | Prüfung auf eigene Vorteile liest `pending` und nimmt das Vorher aus `before` |
| `iam/application/open-iam-identity/src/main/` (`IdentityMutationParticipant.kt`), `iam/application/open-iam-access/src/main/`, `iam/application/open-iam-provisioning/src/main/`, weitere Module mit Folgen nach `SPEC-125` h) | update | `removing` in `open-iam-identity`, `IdentityRemovalParticipant` in den übrigen, je mit Wirkung und Ereignissen |
| `blf/testing/blf-testing/src/main/`, `src/test/` (`ObjectPortMutationBoundaryTest.kt`, `ObjectPortKernelFixture.kt`) | update | Vertragsfälle LO-3 bis LO-5; der Fall „pflichtiger Modulteilnehmer lässt die Objektlöschung bis zur Löschanbindung offen“ entfällt mit der Sperre, sein Ersatz ist LO-3 |
| `referenzanwendung/src/test/` (`ProvisioningModuleStartTest.kt`) | update | L-13 erwartet nicht mehr `POLICY_UNAVAILABLE`: LO-1 und LO-2 |
| `tools/repo/process-proof/`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | soweit der Diff gehaltene Körper oder die Beschreibung der Läufe berührt |
| `docs/developer/spec-abdeckung.md` | update | Erzeugte Matrix der neuen Festlegungsbelege. |

### Trägersuche und Nachweisgrenze

Slice 315 verbindet den Archivrahmen mit den produktiven Teilnehmern der Kernwelle und weist den weiteren
IAM-Anschluss der Welle 005 zu. Slice 316 behandelt den Betriebszustand der Archivabschaltung. Slice 456 hat
ein Objekt ohne eingehende Referenzen als Gegenstand, Slice 458 den Mandantenlöschlauf. Der in der IAM-Roadmap
benannte Löschweg für teilnehmerpflichtige Typen bekommt mit Slice 460 den konkreten Träger für die Identität
an der führenden Quelle. Die übrigen Fachteilnehmer bleiben nach `SPEC-125` h) und i) an ihren Modulverträgen
gebunden. Dieser Slice verbindet sie und belegt ihre Wirkung im Löschpfad der Identität.

### Löschen über den Objektport

Heute endet `ObjectCommandPort.delete` für eine Identität immer mit `POLICY_UNAVAILABLE`: `ObjectComponent` weist einen
Typ mit `participantRequired` ab, und `removing` gibt es nicht. `SPEC-440` Nr. 6 i) sagt, dass die Markierung keine
Löschung abweist. Zwei Fälle halten den Zwischenstand: L-13 in `ProvisioningModuleStartTest` und „pflichtiger
Modulteilnehmer lässt die Objektlöschung bis zur Löschanbindung offen“ in `ObjectPortMutationBoundaryTest`. Sperre,
Aufruf und beide Fälle ändert dieser Slice zusammen. Wo eine Zelle ein Testdouble nennt, ist es ein Teilnehmer, dessen
Wirkung der Fall vorgibt.

| Zelle | Aufbau | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| LO-1 (ersetzt L-13) | Identität in `ACTIVE` mit offenem Auftrag, ohne `account` | `OBJECT_REFERENCED`; Objekt und Auftrag unverändert | Unit, Referenzkomposition | Abweisung mit `POLICY_UNAVAILABLE` bleibt; Teilnehmer der Provisionierung prüft `SPEC-125` i) nicht |
| LO-2 | Identität ohne Zuweisung und ohne Paar; Identität in `DELETED`, deren Paare alle nach i) nicht hindern | Löschen gelingt je über `ObjectCommandPort.delete`; Eintrag im Löschprotokoll | Unit, Referenzkomposition | Abweisung wegen der Markierung bleibt |
| LO-3 | Double an einem markierten und an einem nicht markierten Typ; falsche erwartete Version; eingehende Relation, die allein die Wirkung entfernt | `removing` einmal, nach der Version und vor der Prüfung der Referenzen; beim nicht markierten Typ und bei falscher Version nie; das Löschen gelingt | Vertrag, `make contract-test` | Aufruf fehlt; Aufruf vor der Version oder nach den Referenzen; Aufruf bei jedem Typ |
| LO-4 | `removing` wirft eine `BlfException`; Abweisung in h) nach `removing` | Code des Teilnehmers bzw. `OBJECT_REFERENCED`; Stand unverändert | Vertrag, `make contract-test` | Ausnahme übergangen; Wirkung vor der Abweisung festgeschrieben |
| LO-5 | Double nennt Konto samt `account_of`, ohne sie zu schreiben; eine Relation mit `ownAudit` | Komponente entfernt beide, je ein `ObjectChanged.v2` bzw. `RelationChanged.v2`; `OBJECT_DELETE` und `RELATION_DELETE` allein ohne `ownAudit`; `applied` nennt sie | Vertrag, `make contract-test` | Wirkung nicht entfernt; `ownAudit` übergangen; Entferntes fehlt in `applied` |
| LO-6 | Relationen in beiden Richtungen zu bestehenden Objekten, `removedWithTarget` und ausgehend | entfernt; beide Enden sind vor der Änderung gesperrt | Unit | `prepareObjectRemoval` sperrt bei markiertem Typ allein das Objekt |
| LO-7 | Principal von Person X löscht eine Identität von X in `PLANNED` mit Zuweisung in `SCHEDULED`, deren Berechtigung ein Verbot nennt | `OWN_ADVANTAGE_REJECTED`; Stand unverändert | Unit | Guard liest das Vorher aus der Lesesicht |
| LO-8 | wie LO-7, statt der Zuweisung ein vorgemerkter Zugriff in eine Gruppe, deren Mitgliedschaft ein Verbot trägt | `OWN_ADVANTAGE_REJECTED` | Unit | `pending` fehlt |
| LO-9 | der löschende Principal ist allein der gelöschten Identität zugeordnet; sie hat eine Zuweisung in `SCHEDULED` mit Verbot | `OWN_ADVANTAGE_REJECTED` | Unit | `identityMembership` fehlt |
| LO-10 | Identität in `PLANNED` mit Zuweisung in `SCHEDULED`, Zugriff aus einer Anfrage und offener Anfrage als Begünstigte, mit den Modulen statt eines Doubles | `ROLE_ASSIGNMENT_CHANGE` mit dem Principal, `ACCESS_REQUEST_CHANGE` mit `governance-scheduler`, alle mit der `correlationId` des Commands; zum Zugriff genau ein `ACCESS_GRANT_CHANGE`, kein `RELATION_DELETE`, genau ein `RelationChanged.v2` | Unit | Handelnder je Ereignis vertauscht; Ereignis doppelt; eigene `correlationId` |
| LO-11 | zwei Teilnehmer nennen dieselbe Zuweisung; einer nennt ein Objekt eines anderen Mandanten; zwei nennen dieselbe Relation | je Abbruch mit `IllegalStateException` ohne Kennungen, Stand unverändert; bei der Relation ein Eintrag | Unit | Vertragsrand nicht geprüft; Relation doppelt |
| LO-12 | Identität mit Lebenszyklus `DELETED` und bestätigt deaktiviertem Konto | Löschen gelingt, Konto samt `account_of` entfernt | E2E, `make e2e-embedded` | Teilnehmer der Provisionierung nicht gerufen |

Beim Anwenden des Löschprotokolls läuft `removing` nicht; dafür gelten die Fälle aus
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) unverändert.

### Ruheeinträge beim Löschen

Wird ein Objekt einer Beziehung gelöscht, endet ihr Ruheeintrag ohne Bestätigung (`SPEC-340` Nr. 6). Heute ruft allein
die Wiederanwendung des Löschprotokolls `DormantRelationWriter` dafür auf, das reguläre Löschen nicht. Einträge
entstehen mit [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md). Damit die
Vereinigung über den Eintrag sichtbar wird, ist die Relation vorher schon entfernt; der Eintrag bleibt dann stehen.
Alle Zellen laufen in `make test`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| RL-1 | Eintrag zu `identity_manager` von X zu I, Relation schon entfernt; I wird regulär gelöscht | Eintrag fehlt; die Kantenmenge von X enthält die `causes` der Löschung | reguläres Löschen beendet den Eintrag nicht; Eintrag ohne Schreiber entfernt, also ohne Vereinigung; allein Einträge zu bestehenden Relationen gesucht |
| RL-2 | wie RL-1, gelöscht wird das andere Objekt der Beziehung, ein Objekt eines Typmoduls am Objektport | wie RL-1 an der Quelle, die bestehen bleibt | allein das Löschen einer Identität beendet Einträge |
| RL-3 | Eintrag einer Stellung (`ROLE_OWNER`) zu I | Eintrag bleibt | jede Art endet mit der Identität |
| RL-4 | Löschen abgewiesen; Löschen zurückgenommen | Eintrag und Kantenmenge unverändert | Ende außerhalb der Löschtransaktion |

### Angriffe auf Sperre und Sperrvermerk

Die zwei Teilfälle von `SEC-43`, die Entknüpfen und Vermerke brauchen; die übrigen trägt
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), den Lauf des ganzen Katalogs in
beiden Kompositionen [slice-518](slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md). Die Zellen
laufen in `make e2e-embedded`; ihr `@spec`-Tag nennt `SEC-43`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| F-7 | Principal ohne Erlaubnis hebt eine Sperre `UNLINKED` und einen Sperrvermerk auf; danach ein Lauf mit dem Merkmal | je `ACCESS_DENIED`, auditiert; Sperre und Vermerk bleiben, der Datensatz ist `BLOCKED` | Berechtigung nicht geprüft; Vermerk trotz Abweisung entfernt |
| F-8 | Nach der Sicherung eine verknüpfte Identität löschen und eine entknüpfen, dann Restore und ein Lauf mit beiden Merkmalen | beide Datensätze `BLOCKED`; keine Identität und keine Verknüpfung entsteht | Vermerke aus der Ablage nicht vor dem Lauf angewendet; allein `DELETED` oder allein `UNLINKED` angewendet |

### Löschen unter einer Validierung

Aus [slice-646](../done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md):
Bis zu diesem Slice weist der
Objektport das Löschen einer Identität ab.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RV-1 `REG-E2E-006`, Löschen | Identität mit Vorgesetzter; danach wird eine Validierung aktiv, die eine Vorgesetzte verlangt; die Vorgesetzte wird gelöscht; Gegenprobe: eine Änderung der Identität danach | Löschen gelingt, Relation entfernt, `evaluations` ohne Validierung; Gegenprobe `VALIDATION_RULE_REJECTED` | E2E | Validierung hält das Löschen auf |

### Fall- und Satztabelle

| Festlegung | Zustände, Beleg und Gegenprobe |
|---|---|
| `SPEC-362` Nr. 1 bis Nr. 4, `SPEC-386` Nr. 6 | Der Quellenlauf legt die Verknüpfung im Mandanten an. Entknüpfen, `UNLINKED`, Aufheben und berechtigtes erneutes Verknüpfen halten die Schutzwirkung. Ein gleiches Merkmal in der anderen Quelle oder im anderen Mandanten prüft den jeweiligen Geltungsbereich der Sperre bzw. des Vermerks. Fehlende Prüfung, falsche Suchwertdomäne, Entknüpfen für die eigene Person, unberechtigtes Aufheben und Weiterarbeiten trotz fehlender Verifizierbarkeit müssen auffallen. |
| `SPEC-440` Nr. 6 i), Markierung weist keine Löschung ab; Löschen zusammen mit dem Modul | LO-1, LO-2, LO-3 |
| `SPEC-440` Nr. 5 g), `SPEC-341` Nr. 1 c): Ort und Reihenfolge von `removing`, Abbruch | LO-3, LO-4 |
| `SPEC-440` Nr. 6 i) (1) und (2): Vereinigung, Vertragsrand | LO-11 |
| `SPEC-440` Nr. 6 i) (3): Entfernen, Ereignisse, `applied` | LO-5, LO-6 |
| `SPEC-440` Nr. 6 i) (4), `SPEC-388` Nr. 1 b): eine Prüfung der ganzen Änderung, Vorher aus `before` | LO-7, LO-8, LO-9 |
| `SPEC-440` Nr. 6 i) (5) und (6): Handelnde, Audit allein durch die Komponente | LO-10 |
| `SPEC-440` Nr. 6 i): Löschprotokoll ohne `removing` | Ausnahme: belegt durch slice-315 |
| `SPEC-341` Nr. 10 d): `removeIdentity` mit `WriteContext` und Wirkung | LO-10, LO-12; die Signatur ändert [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md), Fitness Function: Port-Contract-Fall · drei Fälle zu eigenen Vorteilen · `actor` und Audit · Vertragsrand · Durchstich | LO-3 bis LO-5 · LO-7 bis LO-9 · LO-10 · LO-11 · LO-12 |
| ebenda: `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |
| `SPEC-125` f), h) und i), `SPEC-341` Nr. 7, `SPEC-362` Nr. 4 b) | Löschen ohne Quelle, mit Verknüpfung und mit bereits bestehender Sperre. Beobachtet werden das entfernte Objekt samt dem für die Identität zuständigen Modulbestand, der Quellenzähler in der richtigen Transaktionsphase, `DELETED` und der ausstehende Archiveintrag. Aktive Zuweisung oder ein nach i) hinderndes Ziel weist ab. Eine erzwungene Rücknahme nach begonnener Änderung lässt Objekt, Daten, Quelle und Archivauftrag im Vorzustand. Weglassen eines Pflichtteilnehmers, von Verknüpfungsabbau, von Vermerk oder ausstehendem Eintrag bricht die jeweilige Probe. |
| [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Negative (Löschumfang gehaltener Bestände)“ | Erster Lauf von `BES-E2E-055` über die produktive Identitätslöschung: Identität mit vollzogener und offener Zuordnung, Einträgen im Bericht und in einem angehaltenen Lauf. Danach fehlen Zuordnungen, Einträge und Werte, die Freigabe des Laufs wird abgewiesen, eine andere Identität behält ihre Zuordnung, und das Konto lässt sich neu zuordnen. Eine Abweisung oder Rücknahme lässt die Zuordnungen stehen. Rot, wenn die produktive Löschung den Teilnehmer der Provisionierung nicht ruft oder ihn außerhalb ihrer Transaktion ruft. Die Zellen am Teilnehmer selbst und den Lauf nach Restore trägt slice-510. |
| `SPEC-125` e) | Identität mit je einem Auftrag jedes Zustands, einer davon in `IN_PROGRESS`, dazu ein Auftrag einer anderen Identität. Nach der produktiven Löschung fehlen in jedem Auftrag der Identität `desired`, externe Kennungen und Einträge der Zuordnungen; allein nicht abgeschlossene sind `DISCARDED` mit `SOURCE_OBJECT_DELETED` und den Urhebern der Löschung; der laufende Worker schreibt nichts mehr zurück; der fremde Auftrag ist unverändert. Eine Rücknahme lässt alle Aufträge stehen. Rot, wenn die Löschung die Bereinigung nicht oder außerhalb ihrer Transaktion ruft, abgeschlossene Aufträge auslässt oder `leaseVersion` nicht erhöht (Unit; Rücknahme und laufender Worker auch Integration). |
| `SPEC-362` Nr. 1 bis Nr. 4, `SPEC-356` Nr. 6 | `QUE-E2E-010`: Entknüpfen, Sperre und Entfernen einer Quelle über mehrere Läufe; eine Sperre hält, bis sie aufgehoben ist, und das Entfernen beendet jede Verknüpfung und jeden Lauf. Rot unter „Entknüpfen ohne Sperre“ und „Lauf überlebt das Entfernen“ (E2E, `make e2e-embedded`). |
| `SPEC-362` Nr. 1 bis Nr. 6 | `QUE-E2E-011`: Sperrvermerk nach dem Löschen, auch in anderer Schreibweise des Merkmals, nach Restore und ohne Schlüssel; keine Identität entsteht wieder. Rot unter „Vergleich der Textform“ und „ohne Schlüssel gilt als kein Vermerk“ (E2E, `make e2e-embedded`). |
| `SPEC-362` Nr. 6 e) und f) | `QUE-E2E-055` mit allen drei Fällen über Restore und Initialisierung, auf dem Zusammenführen aus slice-510. Rot unter den Mutationen von Q-7 bis Q-9 (E2E). |
| `SPEC-466` (`REG-E2E-006`), Löschen des Ziels | RV-1 (E2E). Die übrigen Teile belegt [slice-646](../done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md). |
| `SPEC-337` Nr. 4 und Nr. 7, `SPEC-341` Nr. 7, Nr. 9 und Nr. 11 b), `SPEC-386` Nr. 6 | Die produktive Löschung und ihre wirksame Wiederanwendung erhöhen nach Organisations-, Zuordnungs- und Quellenzähler die tatsächlich betroffenen Identitätsenden einmal in vorzeichenloser UUID-Reihenfolge vor den Prüfungen. Zählererhöhungen gelten in der Löschtransaktion. Fall mit mehreren betroffenen Enden und einem unbeteiligten Ende, Abweisung, erzwungenem Rollback, serialisiertem Retry und Replay ohne neue Wirkung. Eine bloße Sperre oder eine Erhöhung erst nach den Prüfungen bricht die Probe. |
| `SPEC-125` g), `SPEC-362` Nr. 5 bis Nr. 7, `SPEC-411` Nr. 1, Nr. 8 und Nr. 10, `SPEC-428` Nr. 3 f) | Ausstehender Eintrag bei fehlender Ablage, Nachholen nach Wiederverfügbarkeit und erneute Zustellung. Nach Sicherung verknüpfte und gelöschte Identität sowie eine entknüpfte Identität bleiben nach Restore gesperrt. Ein bereits in der Sicherung vorhandenes Objekt wird erneut samt IAM-Quellenzustand entfernt. Der zweite Restore-Lauf verliert keinen Vermerk, offene Anfragen werden erst nach Wiederanwendung angenommen. `CLEAR` verhindert Wiederauferstehen, `DELETED` bleibt vor `UNLINKED`, die Quellenentfernung lässt Vermerke bestehen. Unlesbare Ablage und die umgekehrte Reihenfolge von Löschprotokoll und Vermerken sind Gegenproben. |

Die Kriterien „Negative (Sperrvermerk)“ und „Boundary (Vermerke nach Restore)“ aus
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) werden am
gebundenen Quellenlauf geprüft. Ein synthetischer Testwert wird nach der normalen Löschung und nach Restore
in Datenhaltung, Audit, Logs, Berichten und Archiv gesucht. Erlaubte Suchwertform und verbleibende
Identitätskennung im Vermerk folgen `SPEC-362`. Die normale Entknüpfung und ihr Aufheben erfordern
eine Berechtigung und halten die Sperre ohne Änderung der Identität. Allgemeine Schutzschwellen, Zeitpläne
und Probeläufe der Quelle, der Mandantenlöschlauf und die Messgrenzen des Restore-Verfahrens gehören zu den
dafür geplanten Quellen-, Mandanten- und Release-Nachweisen.

## 4. Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet.
Slice 416 hat den Zählerteilnehmer geprüft. Das aktive Archiv und die Anwendung des Löschprotokolls vor
`READY` sind nach Slice 315 gebunden. Der produktive Quellenlauf nach `SPEC-356`, `SPEC-359` und
`SPEC-361` ist in der IAM-Welle über `SourcePort` mit einer wirksamen Konfiguration und einem lesenden
Quellport aufrufbar. Die IAM-Roadmap führt diesen Lauf als Vorlauf. Der Verknüpfungs- und Vermerkschreiber
wird an diesen Lauf in Slice 460 gebunden. Die benötigten Speicher und Aufrufstellen der IAM-Fachteilnehmer sind
vor der Implementierung gegen `SPEC-125` h) und i) zu bestätigen.
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) liegt in
`done/`. Der Teil von slice-510 mit der Bestandsaufnahme
und ihrem Teilnehmer am Löschen liegt in `done/`; `BES-E2E-055` und die Festlegung dazu stehen dann in der
Spezifikation. [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) liegt in `done/`;
LO-8 und LO-10 brauchen Anfragen, vorgemerkte Zugriffe und Zuweisungen in `SCHEDULED`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein für die normale Identitätslöschung benötigter Fachteilnehmer erfordert einen
  eigenen fachlichen Pfad. Der Planner bindet den Träger und hält die gemeinsame Abnahme in §3.
- `in-progress` → `open`: Archivwiederanwendung oder produktiver Quellenlauf fehlt auf dem integrierten Stand.
  §3 nennt die fehlende Aufrufstelle und den Träger.

## 5. Closure-Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die reale Löschung und ihre Wiederanwendung verwenden die IAM-Quellenteilnehmer. Die Fälle in §3 zeigen die
Wirkung vor und nach Restore. Review, Verifikation und `make gates` sind grün. §7 hält den Laufbeleg und
den Lerneintrag fest.

## 6. Risiken und offene Punkte


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Direkte Testzeilen können einen fehlenden Produktwriter verdecken. Der Lauf erzeugt Verknüpfung und Sperre
  über die gebundenen Ports und beobachtet den Archiveintrag nach Commit.
- Fehlt ein Fachteilnehmer, kann ein isolierter Quellenvermerk den unvollständigen Löschumfang verdecken. Der
  vollständige IAM-Pfad und seine Rücknahme tragen das Orakel in §3.
- Mit LO-1 bis LO-12 ändert der Slice neben dem Quellenweg auch Kern und Policy. Der Planner prüft vor
  `open` → `next`, ob das Löschen über den Objektport ein eigener Slice davor wird.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` umfasst IAM, Referenzkomposition und ihre
gebundenen Ports.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start für produktive Teilnehmer, Archivwiederanwendung
und die Aussagegrenze von Fixtures prüfen.

Alle berührten Sub-Areas GF.
