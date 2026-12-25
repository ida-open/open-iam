# Slice slice-794: Fremde Zeilen in den IAM-Modulen verwerfen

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

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und 6 · `SPEC-441` Nr. 1 b), Nr. 4 a) und c) · `SPEC-225` Nr. 2 — gelesen,
nicht geändert.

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

**Ziel:** Liefert ein Speicher den IAM-Modulen für Zugriff, Identitäten und Provisionierung eine Zeile eines anderen
Mandanten, verwerfen sie sie, bevor etwas daraus entsteht. Fehlt zu einer Zuweisung die Rolle oder die Identität,
scheitert der Versuch, statt mit weniger Berechtigungen weiterzugehen. Das Abschalten eines Kontos, bei
Austritt, Löschung oder Sperre, scheitert daran nie.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md), F-1 bis F-3): aus
[slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md), der die Prüfung nach `blf-model`
umzieht. Dieser Slice berührt andere Dateien als er.

**Ist, gelesen am 2026-12-25:** `ProvisioningMutationParticipant` prüft den Mandanten und bricht ab, statt die Zeile zu
verwerfen; die übrigen Aufrufer unten prüfen ihn nicht. Eine zugewiesene Rolle ohne Objekt gilt im Sollzustand als leer,
eine fehlende Identität wird übergangen. Am mitgelieferten PostgreSQL-Speicher entsteht beides regulär nur in einem
Wettlauf mit einer gleichzeitigen Löschung.

**Offene Frage an den Architect:** Welche Zuordnungen trägt der Auftrag, wenn ein Konto wegen `SECURITY_HOLD` oder
`TEMPORARY_ABSENCE` abzuschalten ist und zu einer Zuweisung die Rolle fehlt? `SPEC-225` Nr. 2 erhält dort die
Berechtigungen, `SPEC-441` Nr. 1 b) verlangt `CONFLICT`; das Abschalten soll daran nicht scheitern. Empfehlung: Der
Auftrag schaltet das Konto ab und nennt allein die Berechtigungen der vorhandenen Rollen; das Aufheben der Sperre endet
wie bei `ACTIVE` als `CONFLICT`, bis der Bestand bereinigt ist.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Hülle, kein Prozess und keine Sicherheit —
  [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md).
- Keine Lesesicht der Policy — [slice-762](slice-762-fremde-zeilen-in-der-policy-verwerfen.md).
- Keine Antwort ohne Mandant (`typeOf`, `Record`, Zählungen) — nicht erkennbar, Grenze in `SPEC-300` Nr. 5.
- Keine geänderte Sperrfolge und keine Mandantensperre an Aufträgen —
  [slice-785](slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
  [slice-788](slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Fremde Zeilen:** Zuweisung, Verantwortung, Konto und Sollzustand verwenden keine fremde Zeile (I1 bis I6, I7 a),
      I8 a)).
- [ ] **Fehlendes Ende:** Fehlt Rolle oder Identität einer Zuweisung, endet der Versuch als `CONFLICT`; das Abschalten
      eines Kontos gelingt dennoch (I7 b) bis e), I8 b)).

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
| `AssignmentGate.kt`, `RoleResponsibilities.kt`, `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt` (`open-iam-access`) | update | Lesen und Schreiben über die Hülle |
| `RecordIdentityDirectory.kt` (`open-iam-identity`) | update | Beziehungen über die Hülle |
| `Accounts.kt`, `DesiredStateRecorder.kt`, `ProvisioningMutationParticipant.kt` (`open-iam-provisioning`) | update | Lesen und Schreiben über die Hülle; Rolle ohne Objekt nach `SPEC-441` Nr. 1 b) |
| Tests in den drei IAM-Modulen | neu / update | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `FehlerwegeKontoTest.kt`, `KontoTest.kt` | update | Rollen der zusätzlichen Zuweisungen als Objekte anlegen; der Fall zur unbekannten Rolle erhält Namen und Erwartung aus I7, mit Zeile unter „Fall → Ziel“ |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 15 Kotlin-Dateien, davon 8 im Hauptcode (Schätzung).

**Zustandsraum:** Lesung (Kennung, Seite) × Zeile (eigene, fremde, fehlende) × Stelle (allein, neben eigenen, volle
Seite fremder); beim Sollzustand dazu der Zustand der Identität.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I1 | `ASSIGN_ROLE` und `END_ASSIGNMENT`: Identität bzw. Rolle ist fremd | `OBJECT_NOT_FOUND` wie bei einer unbenutzten Kennung; keine Zuweisung, keine Beziehung | Unit | fremde Rolle zugewiesen |
| I2 | wirksame Rollen, offene Zuweisungen und vorgemerkte Zugriffe einer Identität, deren Objekt fremd ist; Rolle der Zuweisung fremd | leer; bei fremder Rolle `POLICY_UNAVAILABLE` wie bei fehlender | Unit | Berechtigungen der fremden Rolle |
| I3 | Verantwortliche einer Rolle und Rollen einer Person: eine Seite nennt eine Rolle, deren Zeile fremd ist, daneben eigene | die fremde ist kein Kandidat, die eigenen stehen vollständig in der Antwort | Unit | Abbruch mit `POLICY_UNAVAILABLE`; fremde Rolle genannt |
| I4 | Dienstidentität: Vor der eigenen Beziehung zur verantwortlichen Person steht eine fremde, `limit` 1 | die eigene Person | Unit | fremde Person; keine Person |
| I5 | Mitglieder einer Person: volle erste Seite fremder Beziehungen, danach eine eigene | die eigene ist genannt | Unit | Ende nach der ersten Seite |
| I6 | Konto: gespeichertes `account` fremd; Beziehung `account_of` fremd | wie ohne Konto; die fremde Beziehung belegt nichts und wird nicht entfernt | Unit | Eigentum aus der fremden Zeile |
| I7 | Sollzustand: a) Zuweisungen fremd, auch mehr als die Grenze; b) eigene Zuweisung, deren Rolle fremd oder nicht vorhanden ist, Identität `ACTIVE`; c) wie b), Identität `DISABLED` mit `LEFT` bzw. `DELETED`; d) wie b), die Rolle fehlt nur beim ersten Versuch; e) wie b), Identität `DISABLED` mit `SECURITY_HOLD` bzw. `TEMPORARY_ABSENCE` | a) fremde zählen nicht, auch nicht gegen die Grenze; b) `CONFLICT`, kein Auftrag mit weniger Berechtigungen; c) Auftrag mit `DISABLED` ohne Zuordnung, die Rollen werden nicht gelesen; d) der zweite Versuch gelingt; e) Auftrag mit `DISABLED`, kein `CONFLICT`; die Zuordnungen nach der Antwort des Architects (§1) | Unit | fremde Berechtigung im Auftrag; Rolle ohne Objekt gilt als leer; Berechtigungen auch bei `LEFT` gelesen; die Sperre scheitert an der fehlenden Rolle |
| I8 | Mitwirkung der Provisionierung: a) Löschung, fremde Beziehung neben eigenen; b) geänderte Rolle, deren Zuweisung zu einer fremden oder fehlenden Identität führt | a) allein die eigenen, kein `ScopeViolation`; b) `CONFLICT` | Unit | Abbruch; fremde übernommen; fehlende Identität still übergangen |

**Aufrufer** (Suche am 2026-12-25 auf `main` und den Zweigen von slice-280, slice-296, slice-434 und slice-775; beim
Start zu wiederholen):

| Aufrufer | Ausgang |
|---|---|
| `AssignmentGate.kt`: `find` an vier Stellen; `insert` und `delete` der Beziehung | I1; Codes nach `SPEC-441` Nr. 4 c) über die Hülle, [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H2 |
| `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt`, `AccessReadStore.kt`: `find` | I2 |
| `RoleResponsibilities.kt`: `find`, `page` | I3 |
| `RecordIdentityDirectory.kt`: `bySource` an zwei Stellen; `byTarget` | I4; I5 |
| `Accounts.kt`, gebaut in `OrderProcessor.kt`: `find`, `bySource`; `insert`, `update`, `delete` | I6; Codes über die Hülle, [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H2 |
| `DesiredStateRecorder.kt`: `find` an zwei Stellen, `byTarget` | I7 |
| `ProvisioningMutationParticipant.kt`: `bySource`, `byTarget` | I8 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | I1 bis I8 |
| Nr. 5: nach Kennung wie eine unbenutzte Kennung, Nr. 6 | I1, I2, I6 |
| Nr. 5: Bestand, Seite, Höchstzahl | I3, I4, I5, I7 a), I8 a) |
| Nr. 5: Log; `SPEC-441` Nr. 1 a): vertragswidrige Antwort | Ausnahme: [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H1, H2 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| `SPEC-441` Nr. 1 b): Relation ohne Ende | I7 b) bis e), I8 b); `account_of` und `identity_responsible`: Ausnahme, die Module lesen dort allein die Kennung bzw. den Datensatz des Lebenszyklus, nicht das Objekt am Ende |
| `SPEC-225` Nr. 2: Sollzustand bei `LEFT` und `DELETED`; bei `SECURITY_HOLD` und `TEMPORARY_ABSENCE` | I7 c); I7 e) |
| DoD Fremde Zeilen / Fehlendes Ende | I1 bis I6, I7 a), I8 a) / I7 b) bis e), I8 b) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Eine Nachschau zum [Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md)
liegt vor; sie liest I7, I8 und die Satztabelle. Die Frage aus §1 ist beantwortet, und ein nötiger Satz steht auf
`main`.

**Start** (`next` → `in-progress`): [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 eine der Hauptcode-Dateien aus §3 (Ort: die Pläne in
`in-progress/`), namentlich
[slice-785](slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md). Der Nutzer gibt den Bau
eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Provisionierung (I6 bis I8) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Der Wettlauf in I7 d) lässt sich nicht wiederholen, ohne die Meldung zu ändern;
  der Architect entscheidet.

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
  scheitert der Versuch (I7). Mit einem Speicher, der `SPEC-441` Nr. 4 c) hält, entsteht das nur durch eine
  gleichzeitige Löschung, und die Wiederholung gelingt. Bei einem anderen scheitern Zuweisung und Entzug für diese
  Identität, bis der Bestand bereinigt ist; das Abschalten nicht. — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-access`,
`open-iam-identity` und `open-iam-provisioning`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
