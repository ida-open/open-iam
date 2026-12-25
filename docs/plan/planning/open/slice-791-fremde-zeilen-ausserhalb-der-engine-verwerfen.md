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

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und 6 · `SPEC-441` Nr. 1 a) und b), Nr. 4 a), c) und f) — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert ein Speicher `blf-process`, `blf-security` oder den IAM-Modulen für Zugriff, Identitäten und
Provisionierung eine Zeile eines anderen Mandanten, verwerfen sie sie, bevor etwas daraus entsteht. Sie lesen über
dieselbe Prüfung wie die Objektpfade.

**Herkunft:** Befund F-2 des Reviews zu
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) vom 2026-12-25:
Dort ist die Prüfung allein in `blf-engine` sichtbar.

**Ist, gelesen am 2026-12-25** auf `main` und den Zweigen von slice-280, slice-296, slice-434 und slice-775: Von den
Aufrufern unten prüft allein `ProvisioningMutationParticipant` den Mandanten; er bricht ab, statt die Zeile zu
verwerfen.

**Ort der Prüfung:** `CheckedStores.kt` aus slice-434 zieht von `blf-engine` nach `blf-model` und wird öffentlich. Die
Klassen brauchen allein Typen aus `blf-api`. Jedes betroffene Modul erreicht `blf-model` schon, über seine Build-Datei
oder über `open-iam-api`; es entsteht keine neue Projektkante.
[slice-775](../in-progress/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) legt `TenantRun` und
`FrameworkLog` ebenso dort ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Objektpfade und keine Relationspfade in `blf-engine` —
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Keine Lesesicht der Policy — [slice-762](slice-762-fremde-zeilen-in-der-policy-verwerfen.md), auch für
  `BlfObjectPolicyData` der Referenzanwendung und `ReadableEqualityForms` in `blf-security`: Sie liefern die Sicht, die
  die Policy prüft.
- Keine Aufträge, Vermerke und offenen Urheber der Neuberechnung —
  [slice-783](slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md).
- Keine Antwort ohne Mandant (`typeOf`, `ObjectEntry`, `Record`, Urhebermengen aus `StandCauseStore`, Zählungen) — nicht
  erkennbar, Grenze in `SPEC-300` Nr. 5; die Isolationsfälle halten sie.
- Keine Änderung an der Prüfung der Audit-Kette — sie soll einen fremden Eintrag melden, nicht verschweigen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Eine Prüfung:** `CheckedStores.kt` liegt in `blf-model`, prüft auch Lesungen der Versionsherkunft und wirkt in
      `blf-engine` wie zuvor (H1, H2).
- [ ] **Prozess und Sicherheit:** Prozessschritt, Kommando-Aufzeichnung und Schlüsselnachweis verwenden keine fremde
      Zeile (V1 bis V4, S1, S2).
- [ ] **IAM-Module:** Zuweisung, Verantwortung, Konto und Sollzustand verwenden keine fremde Zeile (I1 bis I8).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `CheckedStores.kt` (`blf-engine` → `blf-model`) | Move, danach update | öffentlich; dazu eine Hülle um `ObjectVersionProvenanceStore`. Der Move steht in einem eigenen Commit |
| Aufrufer der Hülle in `blf-engine` | update | Importe |
| `ProcessStandwahl.kt`, `OriginalStateValues.kt`, `ProcessEventStep.kt` (`blf-process`) | update | Lesen über die Hülle; die Antwort von `LockedObjects` wird geprüft |
| `DefaultCommandLedger.kt`, `AuditIssuerKeyRecord.kt` (`blf-security`) | update | fremde Aufzeichnung und fremder Audit-Eintrag zählen nicht |
| `AssignmentGate.kt`, `RoleResponsibilities.kt`, `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt` (`open-iam-access`) | update | Lesen und Schreiben über die Hülle |
| `RecordIdentityDirectory.kt` (`open-iam-identity`) | update | Beziehungen über die Hülle |
| `Accounts.kt`, `DesiredStateRecorder.kt`, `ProvisioningMutationParticipant.kt` (`open-iam-provisioning`) | update | Lesen und Schreiben über die Hülle; Rolle ohne Objekt nach `SPEC-441` Nr. 1 b) |
| Tests in `blf-model-tests`, `blf-process`, `blf-security` und den drei IAM-Modulen | neu / update | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `tools/repo/process-proof/soll.tsv` | update, soweit nötig | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 20 Kotlin-Dateien, davon 12 im Hauptcode mit je wenigen Zeilen.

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
| V4 | `EMIT_EVENT`: Die Lesung des Subjekts liefert ein fremdes Objekt | Ereignis wie ohne vorhandenes Objekt; weder Typ noch Version des fremden | Unit | `aggregateVersion` aus der fremden Zeile |
| S1 | Kommando-Aufzeichnung eines anderen Mandanten zur selben Kennung | keine Wiedergabe; das Kommando läuft als neues | Unit | fremde Antwort wiedergegeben |
| S2 | der einzige passende Eintrag zur Schlüssellänge trägt einen anderen Mandanten | gilt als nicht aufgezeichnet | Unit | fremder Eintrag unterdrückt die Aufzeichnung |
| I1 | `ASSIGN_ROLE` und `END_ASSIGNMENT`: Identität bzw. Rolle ist fremd | `OBJECT_NOT_FOUND` wie bei einer unbenutzten Kennung; keine Zuweisung, keine Beziehung | Unit | fremde Rolle zugewiesen |
| I2 | wirksame Rollen, offene Zuweisungen und vorgemerkte Zugriffe einer Identität, deren Objekt fremd ist; Rolle der Zuweisung fremd | leer; bei fremder Rolle `POLICY_UNAVAILABLE` wie bei fehlender | Unit | Berechtigungen der fremden Rolle |
| I3 | Verantwortliche einer Rolle und Rollen einer Person: eine Seite nennt eine Rolle, deren Zeile fremd ist, daneben eigene | die fremde ist kein Kandidat, die eigenen stehen vollständig in der Antwort | Unit | Abbruch mit `POLICY_UNAVAILABLE`; fremde Rolle genannt |
| I4 | Dienstidentität: Vor der eigenen Beziehung zur verantwortlichen Person steht eine fremde, `limit` 1 | die eigene Person | Unit | fremde Person; keine Person |
| I5 | Mitglieder einer Person: volle erste Seite fremder Beziehungen, danach eine eigene | die eigene ist genannt | Unit | Ende nach der ersten Seite |
| I6 | Konto: gespeichertes `account` fremd; Beziehung `account_of` fremd | wie ohne Konto; die fremde Beziehung belegt nichts und wird nicht entfernt | Unit | Eigentum aus der fremden Zeile |
| I7 | Sollzustand: Identität fremd; Zuweisungen fremd, auch mehr als die Grenze; eigene Zuweisung, deren Rolle fremd oder nicht vorhanden ist | kein Auftrag; fremde zählen nicht gegen die Grenze; bei fehlender Rolle endet der Versuch als `CONFLICT`, kein Auftrag mit weniger Berechtigungen | Unit | fremde Berechtigung im Auftrag; Rolle ohne Objekt gilt als leer |
| I8 | Mitwirkung der Provisionierung an einer Löschung: fremde Beziehung neben eigenen | allein die eigenen; kein `ScopeViolation` | Unit | Abbruch; fremde übernommen |

**Aufrufer außerhalb von `blf-engine` und `blf-policy`** (Suche am 2026-12-25 auf `main` und den vier Zweigen; beim
Start zu wiederholen):

| Aufrufer | Ausgang |
|---|---|
| `ProcessStandwahl.kt`: `LockedObjects.lock` | V1 |
| `ProcessStandwahl.kt`: `ObjectVersionProvenanceStore.read` | V2 |
| `OriginalStateValues.kt`: `ObjectVersionProvenanceStore.read` | V3 |
| `ProcessEventStep.kt` (Zweige von slice-296, slice-775 und slice-280): `find`; `typeOf` | V4; Ausnahme: ohne Mandant |
| `ProcessInstanceQueries.kt`: `typeOf` | Ausnahme: ohne Mandant |
| `DefaultCommandLedger.kt`: `lock` | S1 |
| `AuditIssuerKeyRecord.kt`: `records` | S2 |
| `StoredAuditVerifier.kt`, `StoredAuditRecovery.kt`, `RestoredChain.kt`, `AuditCheckpointCreation.kt`: Kette und Prüfpunkte | Ausnahme: Prüfung der Kette (§1) |
| `AssignmentGate.kt`: `find` an vier Stellen; `insert` und `delete` der Beziehung | I1; Codes nach `SPEC-441` Nr. 4 c) über die Hülle, H2 |
| `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt`, `AccessReadStore.kt`: `find` | I2 |
| `RoleResponsibilities.kt`: `find`, `page` | I3 |
| `RecordIdentityDirectory.kt`: `bySource` an zwei Stellen; `byTarget` | I4; I5 |
| `Accounts.kt`, gebaut in `OrderProcessor.kt`: `find`, `bySource`; `insert`, `update`, `delete` | I6; Codes über die Hülle, H2 |
| `DesiredStateRecorder.kt`: `find` an zwei Stellen, `byTarget` | I7 |
| `ProvisioningMutationParticipant.kt`: `bySource`, `byTarget` | I8 |
| `TenantRegistry.find` und `list` in allen Modulen | Ausnahme: Verzeichnis der Installation, keine Zeile im Bestand eines Mandanten |
| Referenzanwendung, `Basiskomposition.kt`: `find` für `LockedObjects`; `find` für den Typ in `RecalculationCatchup` | V1; Ausnahme: liefert allein den Typ, ohne Mandant |
| Referenzanwendung, `LegacyRoleObjectStore.kt`, `ReplaySubjectBinding.kt` | Ausnahme: reicht Antworten durch; `typeOf` ohne Mandant |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | V1 bis V4, S1, S2, I1 bis I8 |
| Nr. 5: nach Kennung wie eine unbenutzte Kennung, Nr. 6 | V1, V4, S1, I1, I2, I6 |
| Nr. 5: Bestand, Seite, Höchstzahl | I3, I4, I5, I7, I8 |
| Nr. 5: Log | H1, H2 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| `SPEC-441` Nr. 1 a): vertragswidrige Antwort | H1, H2 |
| `SPEC-441` Nr. 1 b): Relation ohne Ende | I7 |
| DoD Eine Prüfung / Prozess und Sicherheit / IAM-Module | H1, H2 / V1 bis V4, S1, S2 / I1 bis I8 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `CheckedStores.kt` oder eine der Hauptcode-Dateien aus §3 (Ort: die Pläne in `in-progress/`),
namentlich [slice-783](slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md),
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) und
[slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md). Ein Planreview dieses Slice liegt unter
`docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die IAM-Module (I1 bis I8) gehen als eigener Slice direkt danach.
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

- **Verhalten bei fehlender Rolle:** Heute gilt eine zugewiesene Rolle ohne Objekt im Sollzustand als leer. Künftig
  scheitert der Versuch (I7). Ein Bestand mit einer solchen Beziehung hält jede Meldung zu dieser Identität an, bis er
  bereinigt ist. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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
`blf-process`, `blf-security` und drei IAM-Module.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
