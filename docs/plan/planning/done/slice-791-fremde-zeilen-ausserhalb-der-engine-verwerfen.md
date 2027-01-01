# Slice slice-791: Fremde Zeilen außerhalb der Engine verwerfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)

**Berührte Spec-Stellen:** `SPEC-241` Nr. 2 b) · `SPEC-300` Nr. 5 bis 7 · `SPEC-401` Nr. 4 a) (5) und g) ·
`SPEC-441` Nr. 1 a) und b), Nr. 4 a), c) und f), Nr. 7 a) und Nr. 8 · `SPEC-443` Nr. 2 und 6 · `SPEC-465` Nr. 4 ·
`SPEC-480` Nr. 6 f) · `SPEC-542` Anm. 10 — gelesen, nicht geändert.

**Verantwortlich:** Claude (slice-791)

**Autor:** Claude (Planner). **Datum:** 2026-12-25. Parallelstart geplant von Codex am 2026-12-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert ein Speicher `blf-process` oder `blf-security` eine Zeile eines anderen Mandanten, verwerfen sie
sie, bevor etwas daraus entsteht. Sie lesen über dieselbe Prüfung wie die Objektpfade.

**Herkunft:** Befund F-2 des Reviews zu
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) vom 2026-12-25:
Dort ist die Prüfung allein in `blf-engine` sichtbar.

**Bestand auf `main` bei `c329ab525`.** Von den
Aufrufern unten prüfen den Mandanten `ProvisioningMutationParticipant`, der abbricht, `ProcessVersionHistory` für die
Versionen nach dem Ereignis und die unten genannten Leser des Tresors und der Ablage.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md), F-3): Die
IAM-Module trägt [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md). Am mitgelieferten
PostgreSQL-Speicher ist das eine zweite Verteidigungslinie; einen Verstoß dort sieht die Prüfung nicht.

**Ort der Prüfung:** `CheckedStores.kt` aus slice-434 zieht von `blf-engine` nach `blf-model` und wird öffentlich. Die
Klassen brauchen allein Typen aus `blf-api`. Jedes betroffene Modul erreicht `blf-model` schon, über seine Build-Datei
oder über `open-iam-api`; es entsteht keine neue Projektkante.
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) legt `TenantRun` und
`FrameworkLog` ebenso dort ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine IAM-Module — [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md), direkt danach; er
  braucht die Hülle aus diesem Slice.
- Keine Objektpfade und keine Relationspfade in `blf-engine` —
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Keine Lesesicht der Policy — [slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md), auch für
  `BlfObjectPolicyData` der Referenzanwendung und `ReadableEqualityForms` in `blf-security`: Sie liefern die Sicht, die
  die Policy prüft.
- Keine Aufträge, Vermerke und offenen Urheber der Neuberechnung —
  [slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md).
- Keine Antwort ohne Mandant (`typeOf`, `ObjectEntry`, `Record`, Urhebermengen aus `StandCauseStore`, Zählungen) — nicht
  erkennbar, Grenze in `SPEC-300` Nr. 5; die Isolationsfälle halten sie.
- Keine Änderung an der Prüfung der Audit-Kette — sie soll einen fremden Eintrag melden, nicht verschweigen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Eine Prüfung:** `CheckedStores.kt` liegt in `blf-model`, prüft auch Lesungen der Versionsherkunft und wirkt in
      `blf-engine` wie zuvor (H1, H2).
- [x] **Prozess und Sicherheit:** Prozessschritt, Kommando-Aufzeichnung, Schlüsselnachweis, Rückführung und
      Tresorumstellung verwenden keine fremde Zeile (V1 bis V4, S1 bis S4).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      Kein Auslöser: Der Diff berührt keine der dort genannten Dateien (§7).
- [x] Bei einem Auslöser nennt §7 je E2E-Lauf auch Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit ab
      erster Anfrage und Laufzeit nach `SPEC-542` Anm. 10 Nr. 6 b). Ohne Nachweis der Parallelität laufen die
      Targets seriell. Kein Auslöser, keine Angaben.
- [x] `make gates` grün. Unabhängige Verifikation der DoD liegt vor.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### A. Kommando-Aufzeichnung und Schlüsselnachweis

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultCommandLedger.kt` | ändern | S1 in `lookup` unmittelbar nach `lock`, vor Frist, Digest und Wiedergabe |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/audit/chain/AuditIssuerKeyRecord.kt` | ändern | S2 in `search`. Zuerst Größe der gelieferten Seite und Fortschritt über alle bisher gelesenen Seiten prüfen, dann vor `matches` auf die angeforderte Kette filtern und jede ihrer Kennungen gegen eigene Ereignisse und alle verwendeten Cursor prüfen. |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ForeignCommandRecordTest.kt` | neu | S1 am echten Ledger über `MemoryUnitOfWork` und `MemoryCommandStore` | <!-- d-check:ignore (geplanter Test) -->
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/AuditIssuerKeyRecordTest.kt` | ergänzen | S2 an `isRecorded` mit der Seitenprobe und der gebundenen Kette `MemoryAuditChainStore`. In `Pages` die Wiederholung eines eigenen Eintrags getrennt vom Mandantenwechsel der ersten Antwort aufbauen. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Nur die eigenen S1- und S2-Angaben bei `make test` im Fall-Commit |

Die Proben verändern gezielt die Antwort von `lock` oder `records` am delegierenden Testzugang,
ohne Änderung am gebundenen Double. Bei S2 die Kennung der gelieferten Position erhalten und nur
den Mandanten des Eintrags tauschen. Der interne Lesezeiger kann so hinter der gelieferten Seite
fortfahren. Die gefilterte Länge entscheidet nicht über das Ende. Die Suche liefert ein Boolean.
Das Log meldet den Verstoß ohne Werte oder Kennungen. Die Prüfung bleibt am jeweiligen Leser, bis
B den gemeinsamen Helfer zugänglich macht. Die Kette bleibt in `audit/chain/`.

Gelesen wurden für den Aufbau der Systemanfragen `SPEC-401` Nr. 3 c) und `SPEC-359` Nr. 7.
S1a bildet die Prozesskennung aus Instanz, Schritt und Wegwechselzahl zur Operation `ProcessCommands.execute`.
Die Kennung der Quelle besteht im Test aus Lauf, Eintrag und Phase. Der Test prüft die Antwort des Ledgers.
Die Bildung der Schlüssel durch die aufrufenden Module liegt außerhalb dieser Probe.

Für den Eintrag in der Fallliste gilt `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 3 a).
Der Tag der Wiedergabe mit wertgleicher Kopie nennt die Schlüsselgeltung und die Ausnahme für Systemaufrufer
zusammen. Im positiven Gegenfall von S2d bildet die eigene Kette die Folge 1 bis 100. Vor dem Ende 99
der vollen ersten Seite steht eine zusätzliche fremde 100. Auf `after=99` folgt die eigene 100 als Treffer.

A belegt S1 und S2 mit `make test` im Bericht von `blf-testing` und roten Mutationen in Wegwerfkopien
des committeten Stands. Die Erzeugnisse bleiben dort. In B laufen die Fälle nach der Bindung an
`StoreAnswers` erneut, einschließlich der Mutationen. `CheckedStores.kt` bleibt bis dahin unverändert.

### B. Gemeinsame Prüfung und übrige Lesungen nach der Übergabe

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `CheckedStores.kt` (`blf-engine` → `blf-model`) | Move, danach update | öffentlich; dazu eine Hülle um `ObjectVersionProvenanceStore`. Der Move steht in einem eigenen Commit |
| `AttributeSelection.kt`, `CalculationBrokerRole.kt`, `EngineObjectWriter.kt`, `MutationReadView.kt`, `ObjectComponent.kt`, `ProcessStepEvaluation.kt`, `RecalculationRunner.kt`, `RecalculationScheduler.kt`, `RuleActivationWork.kt`, `RuleRuntime.kt`, `CheckedRecalculationStore.kt` und `RecalculationCatchup.kt` | Importe | Die Hülle um `RecalculationStore` bleibt in `blf-engine` und nutzt `StoreAnswers` aus `blf-model`. |
| `ProcessStandwahl.kt`, `OriginalStateValues.kt`, `ProcessEventStep.kt` (`blf-process`) | update | Lesen über die Hülle; die Antwort von `LockedObjects` wird geprüft |
| `DefaultCommandLedger.kt`, `AuditIssuerKeyRecord.kt` aus A | anbinden | Gemeinsame Prüfung und Log statt doppelter Prüfungen, ohne Hülle für `AuditChainStore` in `blf-model` |
| `GrantRights.kt` und `RekeyVault.kt` in `blf-security`, `ReidentificationKernelContractTest.kt` und `RekeyEntriesTest.kt` in `blf-testing` | ergänzen | S3 und S4 an den seit dem [Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md) hinzugekommenen Lesungen |
| Tests in `blf-model-tests`, `blf-process`, `blf-engine` und `blf-testing` | neu / update | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut; die Tests der Hülle bleiben in `blf-engine` |
| `tools/repo/process-proof/soll.tsv` | update, soweit nötig | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Importstellen in Hauptcode und Tests ergeben sich aus
`git grep -nE 'StoreAnswers|\.checked\(|\.follows\(' -- 'blf/core/blf-engine/*.kt'`.
Vor dem Move die Aufrufer erneut erheben und die betroffenen Testdateien mit der Übergabe abgleichen.
Reine Aufrufe der Hülle um `RecalculationStore` brauchen keinen geänderten Import. Das gilt für
`InitialCalculationProof.kt`, `RecalculationRightCheck.kt` und `RuleGraphCalculationPreview.kt`.

**Gebauter Zuschnitt von B:**

- `StoreAnswers.ownObject` prüft eine Antwort zu Kennung und Typ. Die Hülle um `ObjectStoreReads` und die Sperre über
  `LockedObjects` nutzen es gemeinsam. Für `LockedObjects` entsteht keine eigene Hülle: Der Port hat einen Aufrufer.
- `ProcessStandwahl` umhüllt den Speicher der Versionsherkunft einmal und reicht ihn an `OriginalStateValues` weiter.
  `ProcessEventStep`, `GrantRights` und `RekeyVault` umhüllen ihren Objektspeicher beim Aufbau. Kein Konstruktor
  ändert sich; die Komposition bleibt unberührt.
- S1 und S2 nennen im Log die Texte aus `StoreAnswers`: `FOREIGN_ROW` für eine verworfene Zeile, `BROKEN` für eine
  vertragswidrige Antwort. Der Logger heißt `io.github.pt9912.openiam.blf.model.StoreAnswers`; danach richtet sich
  auch der Testhelfer `ForeignRows.kt` in `blf-policy`.
- `RekeyVault` prüft über die Hülle auch die Seite aus `page` und die Folge aus `versions`; ein Verstoß dort endet mit
  `PERSISTENCE_UNAVAILABLE`. S4 trägt dafür einen eigenen Fall.
- Neue Testdateien: `CheckedProvenanceStoreTest.kt` in `blf-model-tests` (H1, H2 zum Aufruf aus einem anderen Modul)
  und `ProcessForeignRowsTest.kt` in `blf-process` (V1 bis V3). V4 steht in
  `ProcessEmitForeignObjectTest.kt` in `blf-testing`. Die Meldungen liest je ein Helfer
  `StoreMessages.kt` in `blf-process` und `blf-testing`.
- S3 führt neben den vier Zugängen auch `execute`, das über `request` liest.
- `soll.tsv` bleibt unverändert: `make process-proof-check` meldet nach dem Bau keinen Befund.

**Zustandsraum:** Lesung (Kennung, Seite, Versionen) × Zeile (eigene, fremde, vertragswidrige) × Stelle (allein, neben
eigenen, volle Seite fremder).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| H1 | Versionsherkunft: fremde Version allein und neben eigenen; Version eines anderen Objekts, Version außerhalb des Bereichs, falsche Ordnung | fremde fehlt; vertragswidrige endet mit `PERSISTENCE_UNAVAILABLE`; ein Logeintrag ohne Wert, Kennung und Mandant | Unit | Durchreichen; Eintrag nennt die Kennung |
| H2 | die Fälle aus slice-434 zur Hülle | unverändert grün; Aufruf aus einem anderen Modul übersetzt | Unit | Hülle prüft nach dem Umzug nicht |
| V1 | Standwahl: Die Sperre des auslösenden Objekts liefert ein fremdes | wie bei fehlendem Objekt, keine Wahl, keine Wirkung | Unit | fremdes Objekt als Stand N |
| V2 | Standwahl: Die Ereignisversion ist fremd; eine Version dazwischen ist fremd | wie bei fehlender Version; kein Befehl aus dem fremden Wert | Unit | fremde Version als Grundlage O |
| V3 | gespeicherte Eingabe verweist auf eine Position, die Lesung liefert eine fremde Version | nicht lesbar, wie bei einem gelöschten Objekt | Unit | fremder Wert geht in die Auswertung ein |
| V1a bis V4a | Sperre, Versionsherkunft und Lesung des Subjekts liefern eine eigene Zeile mit anderer Kennung | `PERSISTENCE_UNAVAILABLE`: gescheiterter Versuch ohne Wirkung | Unit | Zeile ohne Prüfung der Kennung verwenden |
| V4 | `EMIT_EVENT`: Die Lesung des Subjekts liefert ein fremdes Objekt | Ereignis wie ohne vorhandenes Objekt; weder Typ noch Version des fremden | Unit | `aggregateVersion` aus der fremden Zeile |
| S1 | Kommando-Aufzeichnung a) eines anderen Mandanten zur selben Kennung, b) desselben Mandanten mit anderem Aufrufer, anderer Operation oder anderer Kennung | a) keine Wiedergabe, das Kommando läuft als neues; b) `PERSISTENCE_UNAVAILABLE` | Unit | fremde Antwort wiedergegeben; nur der Mandant verglichen |
| S1a | Principal, Prozess mit und ohne Wegwechsel und Quellenlauf in APPLY und MANAGER. Fremder Mandant auch mit zusätzlich falscher Kennung. Eigener Schlüssel als wertgleiche Kopie. | Fremd wie fehlend, kein Digest-Aufruf. Eigene gültige Aufzeichnung gibt die Antwort wieder, für Systemaufrufer ohne Digest. | Unit | Mandantenprüfung je Systemschlüssel auslassen, Kennung vor Mandant prüfen, Schlüssel nach Referenz vergleichen, Bestand immer verwerfen, Digest beim Systemaufrufer verlangen |
| S2 | a) Der einzige passende Eintrag trägt einen anderen Mandanten. b) Volle Seite mit einem fremden Eintrag, passender eigener auf der nächsten. c) Ganze Seite fremd, letzter Eintrag fremd, weiterer eigener Treffer bzw. kein Treffer. | a) Nicht aufgezeichnet. b) und c) Suche über die Seitengrenze bis Treffer oder Ende, allein eigener Treffer zählt. | Unit | Fremden als Treffer zählen, gefilterte Länge oder letzte eigene Zeile als Fortschritt verwenden, nach voller fremder Seite abbrechen |
| S2b | Volle fremde Seiten mit direkter Wiederholung A → A sowie im Kreis A → B → A → B mit verschiedenen Endkennungen von A und B. Auch eine kurze Folgeseite mit eigenem Treffer vor der wiederholten Endkennung. Die Probe lässt den Zugriff nach der ersten Wiederkehr sofort rot werden. | Bei Wiederkehr des Cursors von A `PERSISTENCE_UNAVAILABLE` nach zwei bzw. drei Lesungen, kein weiterer Zugriff | Unit | Fortschrittsprüfung entfernen, nur mit dem letzten Cursor vergleichen oder erst nach dem Treffer prüfen |
| S2c | Die erste Seite enthält genau `PAGE_SIZE` bzw. `PAGE_SIZE + 1` Einträge, jeweils einen fremden und einen eigenen Treffer vor der Seitengrenze. | Innerhalb der Grenze zählt der eigene Treffer. Bei Überlänge `PERSISTENCE_UNAVAILABLE` ohne Treffer und ohne weitere Lesung. | Unit | Grenze weglassen, Gleichheit abweisen, erst nach Filterung oder Treffer prüfen |
| S2d | Doppelte eigene Kennung innerhalb einer Seite, eigener Cursor auf der Folgeseite und frühere Innenposition auf einer späteren Seite. Als `after` verwendete Kennung einer fremden Zeile kehrt als eigene vor, nach oder als Treffer auf der zweiten oder dritten Seite wieder. Gleiche Kennung bei eigenem und fremdem Ereignis ohne Cursorbezug. | Bei eigener Wiederholung oder Wiederkehr eines Cursors als eigenes Ereignis `PERSISTENCE_UNAVAILABLE` auch mit frühem oder späterem Treffer. Andere fremde Kennungen sperren keinen eigenen Treffer. | Unit | Nur Endpositionen, nur die aktuelle Seite, nur den letzten Cursor oder erst nach dem Treffer prüfen. Bei `after` nur eigene Zeilen berücksichtigen. Alle fremden Kennungen mitzählen. |
| S1b und S2a | Verstoß mit Prüfwerten für Kennung, Mandant und Nutzdaten | Meldung ohne diese Werte und ohne Kennungen | Unit | Meldung weglassen, Schlüssel oder Eintrag ausgeben |
| S3 | `GrantRights` erhält in `request`, `replay`, `approve` und `read` jeweils fremdes, fehlendes oder eigenes Objekt | Fragen und Wirkung bei fremdem Objekt wie bei fehlendem, kein fremder Wert. Eigenes Objekt bleibt Gegenstand der Prüfung. | Unit | Einen der vier Zugänge ungeprüft lassen |
| S3a | Dieselben vier Zugänge erhalten ein eigenes Objekt anderer Kennung | `PERSISTENCE_UNAVAILABLE` | Unit | Kennung ungeprüft lassen |
| S4 | `RekeyVault.migrate` erhält fremde Version allein und neben eigenen | Verlauf wie ohne fremde Version, kein Tresorzugriff und keine Änderung der Zählung aus der fremden Zeile | Unit | Fremde Version zur Tokenwahl verwenden, mit der fremden auch eigene Versionen verwerfen |
| S4a | `page` liefert dieselbe Kennung zweimal, `versions` eine Version eines anderen Objekts | Der Lauf endet mit `PERSISTENCE_UNAVAILABLE`, ohne Tresorzugriff | Unit | Antwort ungeprüft verwenden |

**Aufrufer außerhalb von `blf-engine` und `blf-policy`;** die der IAM-Module stehen in
[slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md)
(Suche nach den Speicheraufrufen auf `main` bei
`c329ab525`, vor dem Bau gegen die laufenden Zweige und bei jeder Übergabe zu wiederholen; bei `7dfc922c7` erneut
erhoben, ohne neuen Aufrufer):

| Aufrufer | Ausgang |
|---|---|
| `ProcessStandwahl.kt`: `LockedObjects.lock` | V1 |
| `ProcessStandwahl.kt`: `ObjectVersionProvenanceStore.read` | V2 |
| `OriginalStateValues.kt`: `ObjectVersionProvenanceStore.read` | V3 |
| `ProcessEventStep.kt`: `find`; `typeOf` | V4; Ausnahme: ohne Mandant |
| `ProcessInstanceQueries.kt`: `typeOf` | Ausnahme: ohne Mandant |
| `DefaultCommandLedger.kt`: `lock` | S1 |
| `AuditIssuerKeyRecord.kt`: `records` | S2 |
| `GrantRights.kt`: `ObjectStore.find` | S3 |
| `RekeyVault.kt`: `versions`, `page`, `getForUpdate` | S4, `ObjectEntry` ohne Mandant, Tresoreintrag mit falschem Kontext bricht ab |
| `StoredAuditVerifier.kt`, `StoredAuditRecovery.kt`, `RestoredChain.kt`, `AuditCheckpointCreation.kt`: Kette und Prüfpunkte | Ausnahme: Prüfung der Kette (§1) |
| `PseudonymEqualityForms.kt`, `PseudonymWriteForms.kt`, `GrantVault.kt`: `PseudonymVault.find`, `get`, `getForUpdate` | Ausnahme: Ein Eintrag mit anderem Kontext bricht ab; bei der Wahl eines neuen Tokens gilt es allein als vergeben. Kein Wert daraus wird verwendet |
| `SourceMarkArchiveReplay.kt`, `AccountExemptionArchiveReplay.kt`: `DurableMarkArchive.list` | Ausnahme: Ablage außerhalb der Datenhaltung; ein fremder Vermerk bricht den Start ab |
| `StandCauseUpgradePlan.kt` | Ausnahme: reicht den Speicher an das Einrichtungswerkzeug durch |
| `TenantRegistry.find` und `list` in allen Modulen | Ausnahme: Verzeichnis der Installation, keine Zeile im Bestand eines Mandanten |
| Referenzanwendung, `Basiskomposition.kt` (nur gelesen) | `find` für `LockedObjects` reicht das Objekt durch, V1 prüft es am Empfänger. Für `RecalculationCatchup` liefert allein die Schnittstelle `objectType` der Engine den Typ ohne Mandant. Mit Register nutzt der Aufrufer `typeOf`. Ohne Register liest er zuvor über `find` eine `ObjectInstance` samt Mandant. `ObjectPersistence.of` bindet dabei `LegacyRoleObjectStore` über `PostgresObjectStore` fest. An diesem Zugang kann kein eigener Speicher eine Antwort einstreuen. |
| Referenzanwendung, `LegacyRoleObjectStore.kt`, `ReplaySubjectBinding.kt` | Ausnahme: reicht Antworten durch; `typeOf` ohne Mandant |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | V1 bis V4, S1 bis S4 einschließlich S1a, S1b und S2a bis S2d; IAM-Module: Ausnahme, [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md) |
| Nr. 5: nach Kennung wie eine unbenutzte Kennung, Nr. 6 | V1, V4, S1, S1a, S3 |
| Nr. 5: Bestand, Seite, Höchstzahl | S2, S4; übrige Seiten: Ausnahme, [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md) |
| Nr. 5: Log | H1, H2, S1b und S2a |
| Nr. 7: Eindeutigkeit je Mandant | S2d |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| `SPEC-441` Nr. 1 a): vertragswidrige Antwort | H1, H2, V1a bis V4a, S1, S2b bis S2d, S3a, S4a |
| `SPEC-441` Nr. 1 b): Relation ohne Ende | Ausnahme: [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md) |
| `SPEC-441` Nr. 8 und `SPEC-443` Nr. 2 und 6, Schlüssel und Wiedergabe ohne Inhaltsvergleich für Systemaufrufer | S1 und S1a |
| `SPEC-441` Nr. 4 f) (1): Versionsherkunft allein im verlangten Bereich und in aufsteigender Folge | H1 |
| `SPEC-401` Nr. 4 a) (5): Eine Position, deren gespeicherte Eingabe nicht mehr lesbar ist, ist auf O offen | V3; übrige Lagen von (5): Ausnahme, der Slice ändert allein die Lesung |
| `SPEC-401` Nr. 4 g): Schritt ohne erforderliche Ereignis- oder Zwischenversion | V2; Lagen mit eigener Version ohne Herkunftsbeleg: Ausnahme, unverändertes Verhalten |
| `SPEC-465` Nr. 4: `aggregateVersion` und `typeId` eines deklarierten Ereignisses ohne bestehendes Objekt | V4 |
| `SPEC-241` Nr. 2 b): `REKEY_VAULT` öffnet und siegelt die Einträge der eigenen Versionen | S4; Suchschlüssel, Schlüsselwahl und fehlender Eintrag: Ausnahme, unverändertes Verhalten |
| `SPEC-441` Nr. 7 a) und `SPEC-480` Nr. 6 f), Kette des genannten Mandanten | S2 und S2a bis S2d |
| DoD Eine Prüfung / Prozess und Sicherheit | H1, H2 / V1 bis V4 samt V1a bis V4a, S1 bis S4 einschließlich S1a, S1b, S2a bis S2d, S3a und S4a |
| Fitness Function [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | Unit ohne Docker und Schemaableitung mit `make test`, Adapterkanten mit `make architecture-check`, Klassenpfad, DDL und Fallmenge der Integration gegen den Vertragsbericht in den bestehenden Integrationseinheiten. Stempelprüfung und E2E samt Matrix nach §2. Stufenzuordnung im Review, Belege der Slice-Closure in der Verifikation, Wellenprüfung bei der Wellen-Closure. |
| Fitness Function [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Beispiele und Mutationen mit `make spec-abdeckung-selbsttest`, Bestand mit `make spec-abdeckung`, Tag gegen Testrumpf im Review |
| Fitness Function [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | E2E-Belege nach §2 und §7 bei der Closure. Die Verifikation wiederholt die Läufe nicht. Die Wellen-Closure prüft den Beleg. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegen in `done/`. Für B darf kein anderer Lauf
`CheckedStores.kt` oder eine der Hauptcode-Dateien aus §3 beanspruchen oder ändern,
namentlich [slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md),
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md),
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md),
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) und
[slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md). Das
[Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-434 und slice-296.

**Start von A.** Neben 562, 699, 572, 799 und 567 gilt die Freigabe ausschließlich für §3 A.
Vor dem Anspruch liegen das unabhängige Planreview zum Parallelstart ohne blockierenden
Befund und der erneute Pfadabgleich vor. Der Planner prüft §3 und §4 aller laufenden Pläne auf `main`
und den Zweigen, `git diff --name-only main...<zweig>` und `git status --short --untracked-files=all`
in allen Arbeitsbäumen einschließlich der Prüfbäume und hält das Ergebnis hier fest. Die Kotlin-Pfade
und die vorausgesetzten Verträge aus §3 A sind frei. Der Anspruch liegt vor dem Bau auf `main`.
Ein eigener Implementer übernimmt den Slice in eigenem Zweig und Arbeitsbaum und wiederholt den Abgleich
vor dem ersten Code.

**Anspruch für A.** Nach dem [Planreview](../../../reviews/2026-12-30-slice-791-plan-review-parallel.md)
und der [Nachschau](../../../reviews/2026-12-30-slice-791-plan-review-parallel-r2.md) ohne offenen Befund
hat der Planner bei `e59fb2719` die Pläne auf `main` und in den Arbeitsbäumen von 562, 699, 572 und 799,
ihre Zweigdiffs, die Prüfbäume von 699 und die Kopien beider Planreviews erneut abgeglichen.
Die Änderungen an Standwahl und Prozessfortsetzung in 699 belegen keinen der Kotlin-Pfade aus A.
Alle vier Pfade sind frei. 567 A berührt keinen davon. Die Verträge beider Speicher sind unverändert.
Auf den beiden Sensorpfaden gilt die Begrenzung auf die Angaben der eigenen Fälle.

**Sperre bis zur Übergabe.** A darf neben dem eigenen Plan allein die Dateien aus §3 A ändern.
In `harness/README.md` und `harness/sensors/test.md` gilt das nur für die eigenen Angaben im Fall-Commit.
Alle späteren Pfade sind benannt und bleiben ohne Anspruch. Gesperrt bleiben insbesondere gemeinsame Tests
und Fixtures, Ports, Signaturen, Komposition, JVM-Sollformen, gemeinsame Sensorfassung, Matrix und Stempel.
Kein Teil geht vorab auf `main`.

**Übergaben.** Vor jeder weiteren Etappe hält der Implementer hier die ausdrückliche Übergabe durch die
Koordination mit integriertem Hauptzweig-Commit und übergebenen Pfaden fest. Er übernimmt diesen Stand
in den eigenen Zweig und wiederholt den Abgleich für alle betroffenen Pfade einschließlich der Nachweise.
Bei fehlender Übergabe, geändertem Vertrag oder weiterer Überschneidung meldet er das vor der Änderung.
Die betroffene Arbeit ruht bis zur Klärung und zum erneuten Abgleich.

**Abgleich am 2026-12-30.** Bei `c329ab525` liegen 434, 296, 783 und 641 in `done/`. In den
Plänen, Zweigdiffs und Arbeitsbäumen von 562, 699, 572 und 799 sind die vier Kotlin-Pfade aus A frei.
Die Bestätigung in `MemoryDatabase.kt` aus 562 ändert den Vertrag von `CommandStore`, `AuditChainStore`
und `UnitOfWork` nicht. 699 belegt eigene Auditfälle und die Prozesspfade. 572 und 799 bauen in A
an Transaktionen mit eigenen Tests.
[slice-567](../done/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
A bleibt bei `TenantRun` und dessen Fällen. Die Sensorangaben der anderen Läufe bleiben erhalten.

**Start von B.** 562, 699, 572 und 799 liegen auf `main` in `done/`. Die Übergabe umfasst die
Prozessauswertung und Testaufbauten aus 562, die Standwahl und die Prozessfälle aus 699 sowie die
Objektkomponente mit der Prüfung aus 799 auf der Komposition aus 572. Der Abgleich erfasst alle
Importe in Hauptcode und Tests, auch `ObjectValidationFixture.kt`. Für `RecalculationRunner.kt`
vergibt die Koordination den Zugriff an 567 und 791 nacheinander. Der zweite übernimmt vor der
Änderung den integrierten Stand des ersten. Beide führen die gemeinsamen Nachweise nach der
Übernahme erneut zusammen. Vorher belegt keiner durch seine Planung den Pfad für den anderen.

**Übergabe von B am 2026-12-31.** Der Koordinator hat den Zweig nach dem Abschluss von
[slice-798](../done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) mit `7dfc922c7`
zur Fertigstellung übergeben. 434, 562, 567, 572, 699, 798, 799 und
[slice-821](../done/slice-821-freigabe-fuer-zwei-embedded-gruppen-an-startumgebung-binden.md)
liegen dort in `done/`; der Zweig enthält diesen Stand. Die Zweige zu 568, 642 und 776 und ihre Arbeitsbäume
berühren keinen Kotlin-Pfad aus §3 B. Gemeinsam sind `harness/README.md`, `harness/sensors/test.md`, Matrix und
Stempel; der spätere der Läufe führt sie zusammen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md)
beginnt und bevor `wave-004-kern` schließt, damit
vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Sicherheit (S1, S2) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Der Umzug nach `blf-model` verletzt eine Regel von `make architecture-check`; der
  Architect legt den Ort fest.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Umzug der Hülle ändert die Sichtbarkeit nach außen: Sie wird Teil der öffentlichen Typen von `blf-model` —
  **Ausgang:** eingetreten und begrenzt. Öffentlich sind `StoreAnswers` und die Zugänge zu den Hüllen, die Hüllen
  selbst bleiben `private`. Die Klassen brauchen allein Typen aus `blf-api`, keine Projektkante kam hinzu, und
  `make architecture-check` meldet keinen Befund.
- **Aufwand beim Nachlesen.** Hinter verworfenen Zeilen hängt die Laufzeit vom weiteren Fortschritt
  des Adapters ab. S2 prüft volle fremde Seiten und den Übergang zum eigenen Treffer oder Ende.
  S2b prüft direkte Wiederholung und Wechsel zweier Endkennungen.
  S2c hält die Grenze an der gelieferten Seite vor der Filterung.
  S2d prüft jede eigene Ereigniskennung gegen eigene Ereignisse und verwendete Cursor.
  Der Speicherbedarf wächst mit der Zahl der gelesenen eigenen Ereignisse und Seiten.
  **Ausgang:** entfallen. Kehrt ein Cursor wieder, endet die Suche sofort, ebenso bei zu großer Seite und
  doppelter eigener Kennung (S2b bis S2d). Der mitgelieferte PostgreSQL-Speicher fragt allein die Kette
  des genannten Mandanten ab. Aufwand hinter verworfenen Zeilen entsteht nur bei einem Speicher, der seinen Vertrag
  verletzt; gemessen ist er nicht.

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

**Geliefert.** Die Prüfung der Speicherantworten liegt in `blf-model` und umfasst die Versionsherkunft. Prozessschritt,
Kommando-Aufzeichnung, Schlüsselnachweis, Rückführung und Tresorumstellung lesen darüber oder prüfen mit denselben
Texten: Eine Zeile eines anderen Mandanten wirkt wie eine fehlende, eine vertragswidrige eigene endet mit
`PERSISTENCE_UNAVAILABLE`. Kein Konstruktor und keine Komposition ändert sich.

### Läufe am 31.12.2026

| Lauf | Commit | Exit und Ergebnis |
|---|---|---|
| `make gates`, bis 22:12 | `a26f4f8a3` | Exit 0. `make stempel-check` nannte danach Integrationseinheiten mit ungültigem Stempel. |
| `make integration-test`, 22:12 bis 22:17 | `a26f4f8a3` | Exit 0. Fünf Einheiten `PASS`. |
| `make spec-abdeckung`, danach `make stempel-check` | `a26f4f8a3` mit den neuen Stempeln | Exit 0. Matrix und Stempel stehen in `693f69653`. |
| `make gates`, 22:19 bis 22:22 | `693f69653` | Exit 0, 637 Vertragsfälle bestanden. |
| `make gates`, 22:48 bis 22:57 | `20d9ba399` | Exit 0. `make stempel-check` nannte danach drei Integrationseinheiten mit ungültigem Stempel. |
| `make integration-test`, 22:57 bis 23:02 | `20d9ba399` | Exit 0. Archiv, Persistenz und Keycloak-Connector liefen neu, die beiden Generator-Einheiten sind übernommen. |
| `make spec-abdeckung`, danach `make stempel-check`, bis 23:03 | `20d9ba399` mit den neuen Stempeln | Exit 0. Kein ungültiger Integrationsstempel, die Matrix bleibt gleich. Die Stempel stehen in `b121cdaa4`. |
| `make gates`, 23:03 bis 23:06 | `b121cdaa4` | Exit 0, 637 Vertragsfälle bestanden, kein ungültiger Stempel. |

- **E2E:** kein Lauf, weil kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 vorliegt. Der Diff ändert Kotlin-Dateien unter
  `blf/`, dazu `docs/`, `harness/` und `stempel/`. Er berührt weder `referenzanwendung/` noch eine Build-Datei oder ein
  Skript. Nach `b121cdaa4` ändern sich nur Dokumente unter `docs/`. Start und Verdrahtung der Komposition
  bleiben gleich, ein Zusatzlauf vor dem Review war nicht verlangt.
- **Mutationen:** Zu jeder Zelle aus §3 ist die genannte Mutation rot; Review und Verifikation haben eigene Proben
  ergänzt. Zur Behebung von F-1 liefen auf `20d9ba399` acht Mutationen an Text, Ursache und Klasse der Ausnahme, alle
  rot. Zu S1b und S2a hatte die Verifikation die Meldung nur gelesen. Bei der Closure liefen dafür auf `b121cdaa4` drei
  Mutationen in einer Wegwerfkopie: Meldung zur fremden Zeile entfernt, dieselbe Meldung mit der gelieferten Zeile,
  Meldung zum Ausfall entfernt. Jede macht `ForeignCommandRecordTest` und `AuditIssuerKeyRecordTest` rot, die Basis ist
  grün.
- **Prüfung:** [Review](../../../reviews/2026-12-31-slice-791-review.md),
  [Nachschau](../../../reviews/2026-12-31-slice-791-review-r2.md) und
  [Verifikation](../../../reviews/2026-12-31-slice-791-verifikation.md). F-1 ist mit `20d9ba399` behoben, V-1 mit den
  neuen Zeilen der Satztabelle, V-2 mit den Läufen oben. Die Verifikation galt `693f69653`; danach ändern sich
  Testquellen, Sensor-Beschreibung, Stempel und Dokumente, kein Hauptcode.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Der Umzug der Hülle kam ohne neue Projektkante aus. S1 und S2 entstanden vorab neben den
  laufenden Slices und wurden in B an die gemeinsame Prüfung gebunden.
- **Was ging anders als geplant:**
  - Der erste Entwurf erfasste auch die IAM-Module. Das Planreview trennte sie ab; sie liegen in slice-794.
  - `RekeyVault` prüft über die Hülle auch Seite und Folge der Versionen. Dafür kam S4a hinzu.
  - Für S2 reichte der Vergleich mit dem letzten Cursor nicht. S2b bis S2d entstanden in mehreren Schritten.
- **Neuer Sensor:** Die Fälle zu fremden und vertragswidrigen Zeilen in Prozess, Sicherheit und Versionsherkunft laufen
  in `make test`, liegt in `harness/sensors/test.md`.
- **Gelernt:** Wer fremde Zeilen verwirft und dahinter weiterliest, braucht eine eigene Bedingung für das Ende: jeder
  verwendete Cursor zählt, auch der aus einer verworfenen Zeile, und die Seitengröße gilt vor der Filterung. Und der
  Vergleich einer Abweisung gehört in einen gemeinsamen Helfer, der Code, Text, Ursache und Klasse prüft. Dann fehlt an
  keiner Abweisung ein Teil; dieselbe Lücke stand schon in slice-798.

### Register und Folgen

- **Finding-Klassen:** „Abweisung nur am Code verglichen“ (F-1), „Satz mit Fall fehlt in der Satztabelle“ (V-1) und
  „Stempel nach Nacharbeit ungültig“ (V-2).
- **Wieder aufgetreten:** `BEO-ALL/tragende-stelle-ohne-fall` (F-1),
  `BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle` (V-1) und `BEO-ALL/weiterlesen-ohne-eigene-grenze`
  (F-2 des Planreviews zum Parallelstart).
- **Ohne neuen Beleg:** V-2 ist die vorgesehene Wirkung der Stempel, die Einheiten liefen neu. Die übrigen Befunde der
  Planreviews waren vor dem Bau erledigt. Zu `BEO-ALL/benannt-statt-gebaut-ohne-traeger` trat nichts auf: Jede Ausnahme
  der Satztabelle nennt ihren Träger oder ihren Grund.
- **Folge-Slices:** keine neuen. [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md) nutzt die
  Prüfung für die IAM-Module und kann nach seiner Startbedingung folgen.
- **Wartende Pläne:** In den Plänen zu slice-776, slice-568 und slice-642 ist 791 als Vorgänger ihres Teils B mit
  diesem Abschluss erledigt. Ihre übrigen Bedingungen bleiben.
- **Risiken aus §6:** eines eingetreten und begrenzt, eines entfallen. Keines bleibt offen.
- **Paarungen:** Der Zielort trägt `seit slice-791`, der Folge-Slice liegt in `open/`, die Kennungen haben ihren Beleg
  im Register. Das Kästchen in §2 setzt die Closure der Welle.
- **Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-model`, `blf-engine`,
`blf-process` und `blf-security`.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2026-12-30
erneut gesichtet. `BEO-ALL/weiterlesen-ohne-eigene-grenze` betrifft S2 und §6. Die verkörperte
Regel `BEO-ALL/benannt-statt-gebaut-ohne-traeger` gilt für jede Ausnahme in der Satztabelle.

Alle berührten Sub-Areas GF.
