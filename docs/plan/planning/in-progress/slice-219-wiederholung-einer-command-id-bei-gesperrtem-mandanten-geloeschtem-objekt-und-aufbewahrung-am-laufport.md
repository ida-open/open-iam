# Slice slice-219: Wiederholung einer `commandId` bei gesperrtem Mandanten, gelöschtem Objekt, Aufbewahrung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-443` Nr. 4 und Nr. 7 · `SPEC-300` Nr. 3 b) · `SPEC-484`

**Verantwortlich:** Codex, Zweig slice-219

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-6), Review- und Verifikationsbericht von `slice-167`
(F-1).

**Ziel:** Die Wiederholung einer `commandId` bei gesperrtem Mandanten (`SPEC-443` Nr. 4, erster Schritt) an
`ReidentificationPort` und `PseudonymizationRunPort`, bei einem nicht mehr vorhandenen Objekt (Nr. 4, Frage auf
Typebene) und die Aufbewahrung der Kennung am Laufport (Nr. 7) haben Fälle. Die Fixtures erhalten Mandantenzustand,
Löschen und eine steuerbare Uhr am Laufport.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Rand der Aufbewahrung (Gleichheit am Ablauf) — Lücke der Spezifikation, `slice-216` (`G-167-2`).
- Die Wiederholung selbst mit Berechtigung und Principal-Trennung — gebaut in `slice-167` (`PSEUDO-E2E-006.18`,
  `009.9`).
- Löschen und Mandantenzustand im Kern — `wave-004-kern`; hier die Mittel der Fixtures gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Beide Fixtures stellen den Mandantenzustand her (gesperrt, wieder freigegeben); die Fixture des Laufports hat
      eine Uhr; die Fixture der Rückführung löscht ein Objekt.
- [x] Fälle: Wiederholung bei gesperrtem Mandanten an beiden Ports, bei gelöschtem Objekt an `ReidentificationPort`,
      Aufbewahrung davor und einen Tag nach dem Ablauf (nicht auf der Grenze, `G-167-2`) am Laufport; je rot gegen ein
      Double mit Verletzung.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main` `TenantStateFixture` | neu | Teil-Interface mit `setTenantState(tenantId, TenantState)`; `ReidentificationFixture` führt zehn Funktionen, die elfte ist `deleteObject`, die zwölfte hätte `SPEC-181` (11) gebrochen |
| `blf/testing/blf-testing/src/main` `ReidentificationFixture` | update | erbt `TenantStateFixture`; `deleteObject(objectRef)` |
| `blf/testing/blf-testing/src/main` `PseudonymizationRunFixture` | update | erbt `TenantStateFixture`; `commandIdRetention` und `advance` (die Uhr des Laufports) |
| `blf/testing/blf-testing/src/main` `ReidentificationRepetitionScenarios` | neu | `PSEUDO-E2E-006.21` (Mandantenzustand) und `.22` (gelöschtes Objekt); `ReidentificationScenarios` hängt die Liste an |
| `blf/testing/blf-testing/src/main` `PseudonymizationRunRepetitionScenarios` | neu | `PSEUDO-E2E-009.10` (Mandantenzustand) und `.11` (Aufbewahrung); `PseudonymizationRunScenarios` hängt die Liste an, `run(number, status)` wird `internal` |
| `blf/testing/blf-testing/src/main` `ReidentificationCodeScenarios`, `PseudonymizationRunScenarios` | update | der Teil-Vermerk `NOT_BUILT` von `006.18` und `009.9` nennt nach dem Slice allein die Gleichheit am Ablauf (`G-167-2`) |
| `blf/testing/blf-testing/src/test` `RepetitionDefect` | neu | die Verletzungen zu Mandantenzustand, gelöschtem Objekt und Aufbewahrung; `PseudonymDefect` (597 Zeilen) bleibt unverändert |
| `blf/testing/blf-testing/src/test` `TenantStates` | neu | Mandantenzustand beider Doubles an einer Stelle, mit den Einbauten der Stelle und der Reihenfolge |
| `blf/testing/blf-testing/src/test` `ReidentificationObjects` | neu | die Objekte der Fixture (`Stored` samt `tokenizedObject` bis `makeNotReidentifiable`, die Lesart von `rejectsAsStable`) aus `MemoryReidentification` herausgelöst, dazu das Löschen; `MemoryReidentification` behält die Prüfung der Freigaben |
| `blf/testing/blf-testing/src/test` `ReidentificationPeople` | update | trägt die Bedingung entscheidender Handlungen (`requireCondition`, aus `MemoryReidentification` herausgelöst), gleiche Prüfung und gleiche Verletzungen |
| `blf/testing/blf-testing/src/test` `MemoryReidentification`, `MemoryPseudonymizationRuns` | update | Zustand des Mandanten vor Berechtigung, Zeitpunkt der Aufzeichnung und ihr Ablauf (Laufport), Wirkung des Löschens auf die Wiederholung |
| `blf/testing/blf-testing/src/test` `RepetitionViolations`, `PseudonymViolationTest`, `PseudonymContracts` | neu / update | der Katalog je Verletzung mit den Fällen, die rot werden müssen; die Weiche der Kataloge in `PseudonymContracts.run`; die Fixture-Kennungen `006.1` bis `.22`, `009.1` bis `.11` |
| `docs/plan/planning/open/slice-168-*.md` | update | Fixture-Pflicht in §1 und DoD: `setTenantState`, `deleteObject`, `advance` und `commandIdRetention` des Laufports, dazu `G-219-1` |
| `docs/plan/planning/open/slice-216-*.md` | update | Punkt 2 (`G-167-2`) nennt `009.11` neben `006.18`; das Risiko „Festlegung am Port nicht sichtbar“ nennt kein Beispiel mehr, das die Uhr des Laufports widerlegt |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Sensor-Bindung der Wiederholungsfälle und öffentliche Fixture-Erweiterungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gemessen vor dem Code (Bestand auf `main`):** Beide Fixtures kennen keinen Mandantenzustand; kein Double prüft ihn.
`PseudonymizationRunFixture` hat `seed`, `principal` und `setReady`, keine Uhr; `MemoryPseudonymizationRuns` zeichnet
`(Mandant, Aussteller, Principal, Kennung)` ohne Zeitpunkt auf, die Aufzeichnung läuft nie ab. `ReidentificationFixture`
hat Uhr und `commandIdRetention`, aber kein Löschen; `006.18` prüft die Aufbewahrung davor und lange danach an
`request`. Muster für den Mandantenzustand: `RecalculationJobFixture.setTenantState` und
`RecalculationJobScenarios.refusesInASuspendedTenant` (Zustände `SUSPENDED`, `DELETION_PENDING`, `DELETED`).
`PseudonymDefect` hat 597 Zeilen, `MemoryReidentification` 585, `PseudonymViolationTest` 397: Verletzungen und Einbauten
stehen in neuen Dateien.

**Spezifikation, Wortlaut (nicht der Plan):** `SPEC-443` Nr. 4: Die Wiederholung prüft in dieser Reihenfolge
Mandantenzustand und Identität, Vergleich des Inhalts, dann die Berechtigung; ein nicht mehr vorhandenes Objekt wird auf
Typebene gefragt; ohne Erlaubnis ist das Ergebnis die Abweisung der Operation; Version, Existenz, Zustand, Schema,
Vier-Augen-Regel werden nicht erneut geprüft. `SPEC-300` Nr. 3 b): unbekannter oder gelöschter Mandant
`TENANT_UNKNOWN`, `SUSPENDED` und `DELETION_PENDING` `TENANT_SUSPENDED`; d): beide ohne Wirkung. `SPEC-443` Nr. 5: ein
Fehler zeichnet nichts auf. `SPEC-443` Nr. 7: Die Aufzeichnung gilt `COMMAND_ID_RETENTION` (`SPEC-444`, 7 Tage, ganze
Tage, mindestens 1) ab ihrem Entstehen, „danach gilt die Kennung als neu“; das Löschen entfernt den Digest jeder
Aufzeichnung, in deren Inhalt **Werte** des Objekts eingegangen sind. **Lesart:** Der Inhalt von `request` besteht aus
`typeId`, `objectId`, `attributeIds` und `purpose`, also aus Kennungen, nicht aus Werten des Objekts (`SPEC-443` Nr. 3:
Werte eines pseudonymisierten Attributs gehen als MAC ein, hier geht keiner ein); das Löschen lässt den Digest von
`request` stehen, und eine Wiederholung mit anderem Inhalt bleibt `COMMAND_ID_CONFLICT`. Der Satz zur Wiederholung des
Löschens (Nr. 4, letzter Satz) betrifft das Löschen am `ObjectCommandPort`, keine Operation dieser Ports.

**Aufbau, Schritt für Schritt (Zustand nach jedem Schritt).** Alle Fälle laufen mit gültiger `commandId`; die Stelle der
Form gegenüber der Berechtigung bleibt `G-167-1`. Jeder Fall ruft den Principal mit Berechtigung auf, wenn nicht der
Fall selbst die Berechtigung nimmt.

- **`006.21`** (Mandant A, Principal `requester` mit Anfordern und Lesen, `approver` mit Freigeben, ein Objekt): (1)
  `request` mit `rep.s` → Freigabe `g1`, Aufzeichnung `(requester, request, rep.s)`; (2) `request` (Kennung aus
  `Actors`) → `g2`, `decide(approver, g2, APPROVE, dec.s)` → `g2` `APPROVED`, Aufzeichnung; (3) `request` → `g3`
  `REQUESTED`; (4) Mandant B: Objekt, Principal, `request` mit `b.rep`. Je Zustand `SUSPENDED` und `DELETION_PENDING`:
  Zustand setzen; Wiederholung von `request` mit gleichem Inhalt, mit anderem Inhalt und ohne Berechtigung, Wiederholung
  von `decide` mit gleichem Inhalt, anderer Entscheidung und ohne Berechtigung: je `TENANT_SUSPENDED` (nicht das
  Ergebnis, nicht `COMMAND_ID_CONFLICT`, nicht `ACCESS_DENIED`); je ein erster Aufruf von `request` (`new.s`), `decide`
  (`new.d` auf `g3`), `read` und `execute` (`g2`): `TENANT_SUSPENDED`; die Wiederholung von `b.rep` in B liefert weiter
  die Freigabe von B. Zustand `ACTIVE`: die Wiederholung von `rep.s` liefert `g1`, mit anderem Inhalt
  `COMMAND_ID_CONFLICT`; `dec.s` wiederholt ohne Fehler, `g2` bleibt `APPROVED`; `request` mit `new.s` und anderem
  Inhalt als der abgewiesene gelingt (der abgewiesene Aufruf hat nichts aufgezeichnet); `decide(g3, REJECT, new.d)`
  gelingt, `g3` ist `REJECTED` (der abgewiesene `APPROVE` hat nichts bewirkt); `execute(g2)` liefert den Klartext (der
  abgewiesene Aufruf hat die Freigabe nicht benutzt). Zustand `DELETED`: Wiederholung von `request` und `decide` und
  `read`: `TENANT_UNKNOWN`.
- **`006.22`** (Mandant A, `ACTIVE`): (1) `request` mit `del.id` → `g1`; (2) `request` → `g2`, `decide(g2, APPROVE,
  del.d)`; (3) `deleteObject`; ein neues `request` mit Leserecht auf Typebene ist `OBJECT_NOT_FOUND` (SPEC-126).
  Wiederholung von `request` (`del.id`) mit gleichem Inhalt → `g1` (Frage auf Typebene,
  der Principal hat das Leserecht für alle Objekte); mit anderem Inhalt `COMMAND_ID_CONFLICT`; ohne Berechtigung
  `ACCESS_DENIED`; mit Berechtigung zum Anfordern, ohne Leserecht `ACCESS_DENIED`; Wiederholung von `decide` (`del.d`)
  ohne Fehler, `g2` bleibt `APPROVED`; ohne Berechtigung `ACCESS_DENIED`.
- **`009.10`** (Mandant A, Läufe 1 bis 4 `QUARANTINED`, B ein Lauf): `resume(run1, rep.s)` → Lauf 1 `PENDING`; B:
  `resume` mit `b.rep`. Je Zustand `SUSPENDED` und `DELETION_PENDING`: `resume` wiederholt (gleicher Inhalt, anderer
  Lauf, ohne Berechtigung), erster `resume` (`run3`, `new.s`), `list`, `read`: `TENANT_SUSPENDED`; die Wiederholung in B
  liefert weiter. Direkt nach `ACTIVE` sind Lauf 2 bis 4 weiter `QUARANTINED`. Wiederholung von `rep.s` ohne Fehler,
  mit `run2` `COMMAND_ID_CONFLICT`; `resume(run4, new.s)` gelingt und setzt Lauf 4 auf `PENDING`. Der andere Inhalt
  mit gleicher Kennung prüft, dass der abgewiesene Aufruf nichts aufzeichnete. `DELETED`:
  `TENANT_UNKNOWN` an `resume`, `list`, `read`.
- **`009.11`** (Mandant A, Läufe 1 bis 3 `QUARANTINED`, Principals `p1` und `p2`, Aufbewahrung `ret`): (1) `p1`:
  `resume(run1, ret.id)` → Lauf 1 `PENDING`, Aufzeichnung `R1` zu `t0`; (2) sechs Stunden vor Ablauf von `R1`
  wiederholt `p1` `resume(run1, ret.id)` ohne Fehler (kein erneutes Prüfen des Zustands), mit `run2` ist es
  `COMMAND_ID_CONFLICT`; `p2` zeichnet mit `resume(run2, ret.id)` den jüngeren Aufruf auf; (3) sechs Stunden nach
  Ablauf ist `resume(run1, ret.id)` für `p1` `PSEUDONYMIZATION_RUN_STATE_INVALID`; der Zustand wird erneut geprüft. Der
  Fehler zeichnet nichts auf. `p2` wiederholt `resume(run2, ret.id)` erfolgreich, weil die jüngere Aufzeichnung noch
  gilt, auch bei `ret = 1 Tag`. (4) Einen Tag nach Ablauf gelingt `p1` `resume(run3, ret.id)`; die neue Aufzeichnung
  erzwingt `COMMAND_ID_CONFLICT` bei `resume(run1, ret.id)`. Der Fixture-Aufbau hält den Worker beider Laufportfälle an,
  damit der nach `resume` gesetzte Zustand `PENDING` lesbar ist. Die Mindestfrist von einem Tag läuft gegen das
  intakte Double und gegen `RUN_RETENTION_FROM_REPEAT`.

| Zusage | Stelle | Fall | Einbau, der ihn rot färbt (`RepetitionDefect`) |
|---|---|---|---|
| Mandantenzustand vor Inhaltsvergleich und Berechtigung bei der Wiederholung | `SPEC-443` Nr. 4 | `006.21`, `009.10` | `REPEAT_STATE_UNCHECKED` (die Wiederholung prüft den Zustand nicht), `REPEAT_STATE_AFTER_CONTENT`, `REPEAT_STATE_AFTER_PERMISSION` |
| `SUSPENDED` und `DELETION_PENDING` sind `TENANT_SUSPENDED`, `DELETED` ist `TENANT_UNKNOWN` | `SPEC-300` Nr. 3 b) | `006.21`, `009.10` | `SUSPENDED_ACTIVE`, `DELETION_PENDING_ACTIVE`, `DELETED_AS_SUSPENDED`, `SUSPENDED_WRONG_CODE` |
| je Operation (`request`, `decide`, `read`, `execute`; `list`, `read`, `resume`) | `SPEC-300` Nr. 3 | `006.21`, `009.10` | `REQUEST_STATE_UNCHECKED`, `DECIDE_STATE_UNCHECKED`, `READ_STATE_UNCHECKED`, `EXECUTE_STATE_UNCHECKED`, `LIST_STATE_UNCHECKED`, `RESUME_STATE_UNCHECKED` |
| nur der Mandant des Aufrufs | `SPEC-300` Nr. 3 b) | `006.21`, `009.10` (zweiter Mandant) | `SUSPENSION_ALL_TENANTS` |
| die Sperre löscht keine Aufzeichnung | `SPEC-443` Nr. 7 (Aufzeichnung entfällt mit dem Mandanten, nicht mit der Sperre) | `006.21`, `009.10` (nach `ACTIVE`) | `SUSPENSION_DROPS_RECORDS` |
| die Abweisung hat keine Wirkung und zeichnet nichts auf | `SPEC-300` Nr. 3 d), `SPEC-443` Nr. 5 | `006.21`, `009.10` (nach `ACTIVE`) | `REFUSAL_RECORDED`, `REFUSED_DECIDE_APPLIES`, `REFUSED_EXECUTE_USES`, `REFUSED_RESUME_APPLIES`, `REFUSED_RESUME_APPLIES_AND_RECORDS` |
| gelöschtes Objekt: neues autorisiertes `request` belegt das Löschen | `SPEC-126`, `SPEC-484` Nr. 1 | `006.22` | `DELETE_KEEPS_OBJECT` |
| gelöschtes Objekt: Wiederholung von `request` und `decide` liefert das Ergebnis, ohne Existenz zu prüfen | `SPEC-443` Nr. 4 | `006.22` | `REQUEST_REPEAT_NEEDS_OBJECT`, `DECIDE_REPEAT_NEEDS_OBJECT` |
| gelöschtes Objekt: Berechtigung und Leserecht der Wiederholung gelten weiter (Typebene) | `SPEC-443` Nr. 4 | `006.22` | `REPEAT_AFTER_DELETE_SKIPS_PERMISSION`, `REPEAT_AFTER_DELETE_SKIPS_READ` |
| Löschen lässt Aufzeichnung und Digest von `request` stehen (keine Werte des Objekts) | `SPEC-443` Nr. 7 | `006.22` | `DELETE_DROPS_RECORD`, `DELETE_DROPS_DIGEST` |
| Aufbewahrung davor: Wiederholung liefert das Ergebnis; danach gilt die Kennung als neu | `SPEC-443` Nr. 7 | `009.11` | `RUN_RETENTION_IGNORED`, `RUN_RETENTION_TOO_SHORT`, `RUN_RETENTION_TOO_LONG` |
| die Frist läuft ab dem Entstehen der Aufzeichnung, je Aufzeichnung | `SPEC-443` Nr. 7 | `009.11` | `RUN_RETENTION_FROM_REPEAT` (die Wiederholung verlängert), `RUN_RETENTION_FROM_FIRST` (die Frist der ältesten Aufzeichnung gilt für alle), `RUN_RETENTION_PURGES_ALL` |

Der Prüfpfad der Testdoubles liest die Aufzeichnung erst nach der Zulassung des Mandanten. Die Verletzungen, die die
Mandantenprüfung gezielt verzögern oder auslassen, erkennen Wiederholungen vor der Zulassung. Das uneingeschränkte
Leserecht des Rückführungs-Principals deckt die Typebene ab. Deshalb erwartet `006.9` bei unbekanntem oder fremdem
Objekt `OBJECT_NOT_FOUND` und ohne Leserecht weiter `ACCESS_DENIED` (`SPEC-126`, `SPEC-239` Nr. 1).

**Benannt statt gebaut (die DoD sagt es nicht zu).** Je Punkt: Lücke der Spezifikation (Architect) oder Aufbau nicht
herstellbar oder am Port nicht sichtbar; jeder hat einen Träger:

- **`G-167-2`, Lücke der Spezifikation, Träger `slice-216`** (Punkt 2): Die Gleichheit am Ablauf der Aufbewahrung
  (`SPEC-443` Nr. 7); `009.11` ruft vor und nach dem Ablauf auf, nie auf der Grenze; die
  Teil-Vermerke von `006.18`, `009.9` und `009.11` nennen es.
- **`G-219-1`, Aufbau nicht herstellbar, Träger `slice-168`:** Die Wiederholung von `request` nach dem Löschen für einen
  Principal, dessen Leserecht auf einzelne Objekte des Typs beschränkt ist, ist `ACCESS_DENIED` (`SPEC-443` Nr. 4: Frage
  auf Typebene, `SPEC-126`: `ALL_OF_TYPE`); `principal` kennt das Leserecht nur als Gesamtrecht (`canRead`).
  Vorschlagstext für die DoD von `slice-168` (Zeile zu `principal`): „`principal` nimmt das Leserecht je Objekt; die
  Wiederholung von `request` nach dem Löschen endet für einen Principal mit Leserecht allein an einem anderen Objekt
  mit `ACCESS_DENIED`; `006.22` bekommt den Fall samt Verletzung `REPEAT_AFTER_DELETE_OBJECT_LEVEL`.“ Teil-Vermerk in
  `006.22`.
- **`G-219-2`, am Port nicht sichtbar, Träger `slice-168`:** Ein abgewiesenes `request` im gesperrten Mandanten legt
  keine Freigabe an (`SPEC-300` Nr. 3 d)); der Port zählt keine Freigaben, und `read` braucht eine `grantId`. Der Kern
  prüft es an der Tabelle der Freigaben (Zeile in der DoD von `slice-168`). Teil-Vermerk in `006.21`.

**Kopplungen der Verletzungen (Begründung der Mengen):** Die Verletzungen von `RepetitionDefect` wirken allein, wo der
Mandant nicht `ACTIVE` ist, ein Objekt gelöscht ist oder die Uhr vorgestellt wird; sie färben nur den Fall ihrer Zusage
(`RepetitionViolations`). Bestehende Verletzungen färben die neuen Fälle, wo ihre Wirkung im Aufbau vorkommt; die Mengen
in `PseudonymViolationTest` wachsen um diese Fälle, je aus der Wirkung abgeleitet:

- `REID_COMMAND_ID_IGNORED`, `REID_COMMAND_CONFLICT_IGNORED` und `REID_REPEAT_REVALIDATES_STATE` färben `006.21` und
  `006.22`: beide Fälle erwarten von der Wiederholung von `request` und `decide` das Ergebnis der Aufzeichnung, bei
  anderem Inhalt `COMMAND_ID_CONFLICT` und keine erneute Prüfung des Zustands (`g2` ist bei der Wiederholung
  `APPROVED`).
- `REID_IDENTITY_CHECKED_UNBOUND` färbt `006.21` und `006.22`, weil beide ohne Zuordnung freigeben (die Menge wächst
  mit jedem Szenario, das so freigibt, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`).
- `REID_READ_NOT_REQUIRED`, `REID_REPEAT_SKIPS_PERMISSION` und `REID_REPEAT_SKIPS_READ_RIGHT` färben `006.22`: der
  Fall wiederholt `request` nach dem Löschen ohne Berechtigung und ohne Leserecht.
- `RUN_COMMAND_ID_IGNORED` und `RUN_COMMAND_CONFLICT_IGNORED` färben `009.10` und `009.11` (Wiederholung und
  `COMMAND_ID_CONFLICT`); `RUN_RESUME_ANY_STATE` färbt `009.11`, weil die Kennung nach dem Ablauf als neu gilt und der
  Lauf in `PENDING` `PSEUDONYMIZATION_RUN_STATE_INVALID` ist; `RUN_COMMAND_KEY_WITHOUT_PRINCIPAL` färbt `009.11`
  (zwei Principals mit derselben Kennung); `RUN_ERROR_RECORDED` färbt `009.11` (der abgewiesene Aufruf nach dem Ablauf
  zeichnet nichts auf), nicht `009.10`: die Abweisung wegen des Mandantenzustands geht der Aufzeichnung voraus.

**Gelesen wurden (nicht geändert):** `SPEC-126` (Existenzaussagen, Typebene), `SPEC-239` Nr. 3 und 4, `SPEC-300` Nr. 3,
`SPEC-301` Nr. 1 b) und Nr. 2 (Übergänge: `RESUME` und `CANCEL_DELETION` führen nach `ACTIVE`), `SPEC-382` Nr. 2,
`SPEC-443` Nr. 1 bis 10, `SPEC-444`, `SPEC-484`. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-167` liegt in `done/`, und kein Slice, der dieselben Dateien in
`blf-testing` ändert, liegt in `in-progress/` (`slice-216` und `slice-217` ändern dieselben Fixtures: sie laufen
nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mandantenzustand und Uhr verlangen zwei Umbauten der
  Doubles; der Slice teilt sich dann nach Fixture.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-443` Nr. 4 oder Nr. 7 ändert sich vor dem Start.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Löschen eines Objekts ist an `ReidentificationPort` nicht herstellbar und steht als Teil-Vermerk —
  **Ausgang:** entfallen. `006.22` belegt das Löschen über eine neue autorisierte Anforderung mit
  `OBJECT_NOT_FOUND`. Die Gegenprobe lässt das Objekt bestehen. Die getrennte produktive Abnahme trägt `slice-168`.
- Der Kern (`slice-168`) setzt Mandantenzustand, Uhr oder Löschen nicht um und die Fälle laufen dort rot —
  **Ausgang:** weiter offen. Die produktive Fixture und die Ausführung gegen den Kern trägt
  `slice-168`. Der Registerbeleg nennt die dort zu prüfende Grenze des Testdouble-Nachweises.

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

- **Was hat funktioniert:** Die Wiederholungsfälle an Rückführungs- und Laufport decken `SUSPENDED`,
  `DELETION_PENDING` und `DELETED` ab. Beim gelöschten Objekt prüft eine frische Anforderung die
  Vorbedingung. Bei der Aufbewahrung unterscheidet der Fall die ältere und die jüngere Aufzeichnung
  auch bei der Mindestfrist von einem Tag. Die öffentliche Lauf-Fixture hält den Worker im Szenario an.
- **Was ging anders als geplant:** Eine identische Wiederholung konnte eine unzulässig aufgezeichnete
  Abweisung verdecken. Eine fehlende Löschvorbedingung und nicht überlappende Aufzeichnungen ließen weitere
  falsche Grüns zu. `057378a2` schärft Aufbau, Orakel und Fixture-Dokumentation und zieht die Sensorbindung
  nach. `7de8a9de` trennt Erstaufruf und Wiederholung auch beim Konfigurationsminimum zeitlich (F-7).
- **Belege:** `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf
  `7de8a9de` mit Exit 0 (22 s, 19 s und 11 s). Die Pflicht folgt aus
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
  `make gates` endete auf `7de8a9de` mit Exit 0 in 609,02 s und übernahm 35 von 44 Einheiten.
  Architekturprüfung und SOLID meldeten keine Befunde. Das Doku-Gate prüfte 1721 Dateien ohne Befund.
  Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Beide Testkit-Berichte waren frisch und meldeten
  zusammen 500 Vertragsfälle `PASS` (369 BLF und 131 IAM). Die sechs erzeugten Stempel- und Berichtsdateien
  liegen in `1537793c`.
  Die frischen JUnit-Berichte von `PseudonymViolationTest` zeigen je 557 bestandene Fälle auf JDK 21 und 25,
  einschließlich 33 Katalognamen und 44 portspezifischen Proben. Der unabhängige Berichtabgleich bestätigte
  alle vier neuen Szenarien samt Teil-Vermerken, die sieben unveränderten Baseline-Zeilen und gleiche
  Fallidentitäten im XML. Bei eintägiger Aufbewahrung bestand der positive Fall, und die Gegenprobe zur
  Fristverlängerung schlug wie erwartet fehl.
- **Berichte:** [Code-Review](../../../reviews/2026-12-07-slice-219-code-review.md),
  [Nachreview R2](../../../reviews/2026-12-07-slice-219-code-review-r2.md),
  [Nachreview R3](../../../reviews/2026-12-07-slice-219-code-review-r3.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-219-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Ein Fall prüft nach einer
  Abweisung den Zustand vor dem nächsten erfolgreichen Aufruf. Er verwendet dieselbe Kennung mit anderem
  Inhalt, um eine unzulässige Aufzeichnung unabhängig von der unzulässigen Wirkung aufzudecken.
  Fristproben prüfen überlappende Aufzeichnungen und die Wiederholung zu einem späteren Zeitpunkt.
- **Beobachtungs-Register:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` erhält den Beleg für die
  zunächst verdeckte Aufzeichnung und den zu engen Fristaufbau.
  [Registerbeleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-219.md)
- **Folge-Slices:** `slice-168` trägt die produktiven Fixtures, `G-219-1` (Leserecht nur je Objekt) und
  `G-219-2` (keine Freigabe nach einem abgewiesenen Antrag). `slice-216` klärt die exakte Ablaufgrenze
  `G-167-2` und ergänzt die Fälle an beiden Ports.
- **Risiken aus §6:** Die Löschvorbedingung ist am Testdouble belegt. Die produktive Abnahme verbleibt
  in `slice-168`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): der Befund steht
hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel bleibt innerhalb der
Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
