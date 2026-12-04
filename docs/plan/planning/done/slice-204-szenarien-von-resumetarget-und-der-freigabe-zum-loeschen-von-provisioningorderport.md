# Slice slice-204: Szenarien von resumeTarget, releasableTargets und confirmAccountRelease von ProvisioningOrderPort

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`).

**Berührte Spec-Stellen:** `SPEC-483` · `SPEC-119` · `SPEC-125` · `SPEC-126` · `SPEC-348` · `SPEC-443` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-204`)

**Autor:** Claude Code (Maschine w3). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien der Operationen von `ProvisioningOrderPort`, die `slice-195` benannt statt gebaut hat
(`resumeTarget`, `releasableTargets` und `confirmAccountRelease`), in `open-iam-testing`. Sie laufen gegen ein
vertragskonformes Testdouble und werden unter eingespielter Verletzung rot, in der Form von `slice-195` (Fixture-Kennung
`<KÜRZEL>-SC-nn`, `portId` je Port, Katalog der Verletzungen je Zusage). Kennungen und Formen, die die Spezifikation
nicht festlegt, wählt der Plan nicht, er nennt sie als Lücke an den Architect. `InventoryPort` (Lauf, Bericht, Vorschau
und Zuordnen, Ausnehmen, Aufheben) braucht einen eigenen Aufbau für Konten und Läufe; der Lauf trägt ihn nicht, ihn
trägt `slice-220`.

**Übernimmt:** `slice-195` (Punkt „Benannt statt gebaut“ in dessen §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien von `read`, `list` und `decide` von `ProvisioningOrderPort` sowie von `TargetMappingPort` und
  `TargetAdoptionPort` — `slice-195`; sie liegen gebaut vor, ihre Fixture ist der Aufbau, den dieser Slice erweitert.
- Die Architect-Fragen aus `slice-195` §3 — Träger offen, Trigger: seine Antwort; dieser Slice wählt keine Antwort und
  prüft nur, was die Spezifikation schon festlegt.
- `InventoryPort` — `slice-220` (Rückführung nach §4); der Aufbau (Ziele mit
  freigegebener Abbildung, Konten im Ziel, Läufe, Berichte, Ausnehmungen) ist ein eigener Gegenstand, den der Lauf nicht
  trägt.
- Fehlercodes, die `ErrorCode` nicht führt (`ACCOUNT_RELEASE_INVALID`, `PROVISIONING_RESUME_REJECTED`) — `slice-205`
  (Architect-Entscheid) und `wave-005-iam`; ein Szenario prüft die Abweisung ohne Zustandsänderung, keinen Code.
- Umsetzung der Ports in `open-iam-provisioning` — `wave-005-iam`; die Szenarien laufen gegen Doubles des Testkits.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [x] Sammel-Wiederaufnahme: `resumeTarget` von `ProvisioningOrderPort` mit Fixture-Kennung `POR-SC-nn` (Tabelle in §3),
      grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Zusage mindestens eine, die
      genau ihre Szenarien färbt); was ein Szenario nicht prüft, steht als Teil-Vermerk im Bericht.
- [x] Freigabe zum Löschen: `releasableTargets` und `confirmAccountRelease` ebenso.
- Nicht Gegenstand dieses Laufs, deshalb ohne Kästchen: `InventoryPort` (Rückführung nach §4; §3 „Benannt statt
  gebaut“).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | neu und update | Szenarien `POR-SC-07` bis `POR-SC-16` (`resumeTarget`, `releasableTargets`, `confirmAccountRelease`); `ProvisioningOrderFixture` um gespeicherte Abbildung, Löschzustand, Paare und Freigaben; der Ablauf `OrderRun` zieht aus `ProvisioningOrderContract` um |
| `iam/testing/open-iam-testing/src/test` | neu und update | Testdoubles `MemoryOrderBatch`, `MemoryAccountRelease`; Katalog der Verletzungen; `ContractGateTest`, `MemoryContracts`, `ViolationTests` nehmen die Szenarien auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Operationen ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8), samt Berichtsdateien neben dem Stempel |

### Gebaut

**Aufbau.** `ProvisioningOrderFixture` legt zusätzlich im Mandanten A an: eine gespeicherte Abbildung je Ziel
(`storedMapping`, `SPEC-483` Nr. 6 a)), die Berechtigung am Quellobjekt je Auftrag (`OrderSeed.decidable`, Nr. 1), eine
Identität in `DELETED` (`deleted`) und das Paar aus Identität und Ziel in mehreren Formen (`PairKind`, `SPEC-125`
i)); sie liest die Freigabe zum Löschen (`release`, Nr. 9 d)). Alle neuen Szenarien teilen `portId`
`provisioning-order` und das Kürzel `POR-SC`; die Zeilen 01 bis 06 bleiben, wie `slice-195` sie baute.

| Szenario | Zusage (Quelle) | Gegenbeispiel im Fall |
|---|---|---|
| `POR-SC-07` `resumeTarget` Menge und Wirkung | Aufträge des Ziels in `QUARANTINED` mit `RETRIES_EXHAUSTED`: `RECONCILING`, beide Zähler 0; überholter Auftrag `REJECTED` und unverändert; leere Menge ohne Fehler (`SPEC-483` Nr. 6, `SPEC-119` Nr. 3 d)) | anderes Ziel, fünf andere Ursachencodes, jeder andere Zustand mit `RETRIES_EXHAUSTED` |
| 08 Berechtigung | Berechtigung und Abbildung zuerst, auch bei leerer Menge; je Auftrag; für keinen erteilt `ACCESS_DENIED`; `items` nur lesbare, sonst `restrictedToReadable` (Nr. 6 a), b), c), e)) | ohne `decide`, `read` allein, Ziel ohne Abbildung, unbekanntes Ziel, Mandant B (auch mit eigener Abbildung desselben Ziels), alle Aufträge ohne Berechtigung, gemischte Menge, nicht lesbarer Auftrag |
| 09 Bedingung und eigene Person | nach der Berechtigung `IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED`; allein eigene Person: `FOUR_EYES_VIOLATION` ohne Änderung, sonst je Auftrag `REJECTED` mit Code; Bedingung vor Person, Person vor Ursache (Nr. 6 d), f), `SPEC-119` Nr. 3 b), e)) | ohne Identität, Art `SERVICE`, `LEFT`, nie `ACTIVE`, anderer Principal derselben Identität, überholter eigener Auftrag, eigener Auftrag ohne Berechtigung, gemischte Menge |
| 10 `commandId` | Form, Wiederholung liefert das erste Ergebnis, anderer Inhalt `COMMAND_ID_CONFLICT`, Berechtigung nach Vergleich, je Principal und Operation (`SPEC-443` Nr. 1 bis 4) | Wiederholung nach neuem Auftrag, anderes Ziel, ohne Berechtigung, anderer Principal, `decide` mit derselben Kennung |
| 11 `releasableTargets` Liste | genau die Ziele nach Nr. 9 b) mit Grundlage, aufsteigend nach `targetId`; für eine Identität ohne `DELETED` leer; ändert nichts (Nr. 10) | je andere Form des Paars (fünf), `REMOVED` allein bei entferntem und nie verwaltetem Ziel, `ACTIVE`, `LEFT`, andere Identität, Text- statt Zahlenordnung |
| 12 `releasableTargets` Zugriff | Berechtigung vor Existenz, Mandant B, keine entscheidende Handlung (Nr. 10, `SPEC-126`) | ohne Berechtigung, Berechtigungen der Aufträge, unbekannte Kennung mit und ohne Berechtigung, Mandant B, ohne Identität, Art `SERVICE`, eigene Person |
| 13 `confirmAccountRelease` Wirkung | je Ziel eine Freigabe mit Grundlage, Bestätigendem und Zeitpunkt; ändert keinen Auftrag (Nr. 9 d), e)); dass Ziele und `account` unverändert bleiben, trägt kein Fall (Frage 21) | Ziele ohne Grundlage ohne Freigabe, andere Identität mit einem Paar zu einem genannten Ziel, Auftrag unverändert |
| 14 `confirmAccountRelease` Zielliste | `targetIds` nennt genau die Ziele, die Identität ist `DELETED`; vor Bedingung und Person (Nr. 9 b), c)) | je ein Ziel weniger, je Form eine mehr, unbekanntes Ziel, leere Liste, nur bestätigtes Ziel, `ACTIVE`, `LEFT`, eigene Person und fehlende Identität mit falschen Zielen |
| 15 `confirmAccountRelease` Berechtigung, Bedingung, Person | Berechtigung, Existenz, Bedingung, Person der Identität und der `subjectPersonIds` genannter Paare (Nr. 9 a), c)) | ohne Berechtigung, unbekannte Kennung, Mandant B, ohne Identität, drei Arten der Identität, anderer Principal derselben Person, Auftrag zu einer Person, nicht genanntes Paar mit dieser Person |
| 16 `confirmAccountRelease` `commandId` | wie 10; die Wiederholung wertet die Ziele nicht neu aus (`SPEC-443` Nr. 4) | Wiederholung nach Änderung des Paars, anderer Inhalt, umgestellte Liste der Ziele, ohne Berechtigung, anderer Principal, `resumeTarget` mit derselben Kennung |

Quellen sind `SPEC-483` Nr. 1, 5, 6, 9, 10, `SPEC-119` Nr. 3, `SPEC-125` i), `SPEC-126`, `SPEC-348` Nr. 2, 5, 6,
`SPEC-443` und `SPEC-299` Nr. 2.

**Gelesen wurden (nicht geändert):** `SPEC-483`, `SPEC-119` Nr. 3, `SPEC-125` i), `SPEC-126`, `SPEC-348`,
`SPEC-363`, `SPEC-364`, `SPEC-366` Nr. 1, 2, 11 (für die Abgrenzung zu `InventoryPort`); das Lastenheft
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) über die
Verweise der Abschnitte.

**Gegenbeispiel je Zusage.** Der Katalog der Verletzungen (`ProvisioningOrderCatalog`) führt für `resumeTarget`
(`BatchDefect`) und für beide Freigabe-Operationen (`ReleaseDefect`) je Zusage eine Verletzung und färbt je Verletzung
genau die Szenarien rot, die ihre Zusage prüfen (Mengengleichheit, `ViolationTests`); `SHARED_BETWEEN_OPERATIONS`
färbt jetzt `POR-SC-10` und `POR-SC-16`, weil mit `resumeTarget` und `confirmAccountRelease` mehr als eine Operation
läuft. Nicht lesbar und deshalb ohne Verletzung: das Audit, der Rest der Berechtigung je `sourceTypeId`
(`ANY_OF_TYPE`) und was in den Teil-Vermerken steht. Das Orakel von `POR-SC-13` hält die Liste nach dem Bestätigen
nicht fest (Frage 16 bleibt gelesen, nicht entschieden); `POR-SC-11` nimmt Ziele mit bestehender Freigabe nicht auf.

**Mutationsprobe** (Wegwerf-Kopie des committeten Stands, `tools/repo/gradle.sh test`, danach entfernt):

| Nr. | Änderung | Ergebnis |
|---|---|---|
| M1 | Double von `resumeTarget`: der Zähler der lesenden Wiederholungen bleibt bei der Aufnahme | rot: `ContractGateTest` „jeder Fall besteht“ |
| M2 | Szenario geschwächt: `POR-SC-15` ruft `ownPerson` nicht mehr | rot: `ViolationTests` bei `OWN_PERSON_ALLOWED`, `OWN_IDENTITY_ONLY`, `PERSON_BEFORE_CONDITION` |
| M3 | Szenario geschwächt: `POR-SC-10` prüft die Wiederholung nicht mehr gegen das erste Ergebnis | grün, überlebt: die Zusage „Wiederholung liefert das erste Ergebnis“ hängt in `POR-SC-10` allein an `otherScopes`, das den zweiten Auftrag noch in `QUARANTINED` erwartet; `REPLAY_RERUNS` (nach der Probe im Katalog) färbt 10 und 16 |
| M4 | Szenario geschwächt: `POR-SC-14` ohne die Fälle „je Form ein Ziel mehr“ | rot: `ViolationTests` bei `SUPERSET_ACCEPTED`, `ANY_KIND_ACCEPTED` und den fünf `SET_`-Verletzungen |

Nacharbeit nach dem Review (Wegwerf-Kopie, je eine Änderung):

| Nr. | Änderung | Ergebnis |
|---|---|---|
| N1 | Double von `resumeTarget`: die Menge ohne Mandantenfilter | rot: `ContractGateTest` „jeder Fall besteht“ |
| N2 | Double von `resumeTarget`: eigene Person vor der Berechtigung je Auftrag | rot: `ContractGateTest` |
| N3 | Double von `confirmAccountRelease`: Freigabe für jede Identität mit einem Paar zum Ziel | rot: `ContractGateTest` |
| N4 | Double von `confirmAccountRelease`: Inhalt der `commandId` als Menge der Ziele | rot: `ContractGateTest` |
| N5 | Szenario geschwächt: `POR-SC-16` ohne den Fall „umgestellte Liste“ | rot: `ViolationTests` bei `CONTENT_AS_SET` |
| N6 | Szenario geschwächt: `POR-SC-09` ohne den Auftrag zur eigenen Person ohne Berechtigung | rot: `ContractGateTest` |

### Benannt statt gebaut

| Was | Träger | Trigger |
|---|---|---|
| `InventoryPort` (`request`, `report`, `previewAssignment`, `assign`, `exempt`, `liftExemption`, `exemptions`): braucht einen eigenen Aufbau für Ziele mit freigegebener Abbildung, Konten im Ziel, Läufe, Berichte und Ausnehmungen; Liefer-Punkt 1 trägt dieser Lauf nicht | `slice-220` | Start von `slice-220` |
| Lücken der Spezifikation, die die Fragen 11 bis 22 unten nennen; Audit (`PROVISIONING_DECISION`, `ACCOUNT_RELEASE`), Ereignisse, `PROVISIONING_RESUME_REJECTED`, `ACCOUNT_RELEASE_INVALID` | `slice-205` (Architect-Entscheid, danach Fälle; w1 nimmt die Fragen 11 bis 20 dort auf) | Start von `slice-205` |
| Wirkung von `resumeTarget` auf das Ziel (zuerst lesen), Ende der Freigabe beim Übergang aus `DELETED` (`SPEC-483` Nr. 9 e)) | `wave-005-iam` | Start des ersten Slice, der die Ports in `open-iam-provisioning` umsetzt |

### Architect-Fragen (Träger `slice-205`, Nr. 11 bis 20 dort geführt, 21 und 22 neu; Trigger: Start von `slice-205`)

Die Fälle halten diese Lesarten nicht als Wahrheit fest; die Teil-Vermerke nennen sie. Die Fragen 1 bis 9 stehen in
[`slice-195`](../done/slice-195-szenarien-der-ports-von-provisionierung-und-bestandsaufnahme.md) §3.

11. `resumeTarget`: Form der Berechtigung `provisioning.order.decide` als `ANY_OF_TYPE` je `sourceTypeId` der Abbildung
    (`SPEC-483` Nr. 6 a)); `SecurityContext.permissions` ist flach, die Fälle fahren allein Ziel mit und ohne Abbildung.
12. `resumeTarget`: Die Ordnung von `items` legt Nr. 6 nicht fest.
13. `resumeTarget`: ein Principal mit `provisioning.order.decide` ohne `provisioning.order.read`, und ein Auftrag,
    den er entscheiden, aber nicht lesen darf: aufgenommen oder nicht, und ob in `items` (Nr. 6 b), e)).
14. `resumeTarget`: Bedingung nach `SPEC-348` Nr. 2 bei leerer Menge: Nr. 6 f) nennt sie nicht.
15. `resumeTarget`: `version` der aufgenommenen Aufträge (wie Frage 7 bei `decide`).
16. `releasableTargets` und `confirmAccountRelease`: Ziele mit bestehender Freigabe in der Liste; ein zweites Bestätigen
    derselben Identität mit anderer `commandId` (Nr. 9 d) „je Ziel eine Freigabe“, Nr. 10 „genau die Ziele nach Nr. 9
    b)“).
17. `targetIds` mit doppelten Kennungen, und ob die Reihenfolge der Liste zählt (Nr. 9 b) „genau die Ziele“).
18. „Aufsteigend nach `targetId`“ (Nr. 10): Bytefolge, Kollation oder Groß- und Kleinschreibung; die Fälle fahren
    kleingeschriebenes ASCII, dessen Textordnung von der Zahlenordnung abweicht.
19. `confirmAccountRelease` einer Identität in `PLANNED` oder einem anderen Zustand außer `DELETED`: der Aufbau führt
    `ACTIVE` und `DISABLED` mit `LEFT`.
20. `releasableTargets` und `confirmAccountRelease` bei auf einzelne Objekte eingeschränkter Berechtigung: `SPEC-126`
    verlangt dann `ACCESS_DENIED` statt `OBJECT_NOT_FOUND`; `SecurityContext.permissions` ist flach.
21. `confirmAccountRelease`: ob die Freigabe Ziele, Paare und `account` unverändert lässt (Nr. 9 e) „ändert nichts in
    den Zielen, an Aufträgen oder an `account`“); die Fixture liest weder Ziel noch Paar nach dem Bestätigen, kein Fall
    prüft es.
22. `confirmAccountRelease`: `confirmedBy` der Freigabe ist die `principalId` des Aufrufers (Lesart; Nr. 9 d) nennt das
    Feld ohne Inhalt, `ActorRecord` führt Issuer, `principalId` und Identität).

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-195` liegt in `done/`, und kein Slice, der dieselben Dateien in
`open-iam-testing` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `InventoryPort` braucht einen eigenen Aufbau für Konten
  und Läufe und trennt sich dann als eigener Slice (`slice-220`).
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, oder `slice-143` ändert eine Signatur nach.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst.

- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung —
  **Ausgang:** eingetreten; die Lücken stehen in §3 als Fragen 11 bis 22, kein Szenario setzt sie als Wahrheit (die
  gelesenen sind im Vermerk genannt). Träger: `slice-205` (Architect-Entscheid, danach Fälle); Trigger: Start von
  `slice-205`; **weiter offen.**
- Der Aufbau für die Freigabe zum Löschen (`PairKind`, `deleted`, `release`) und die gespeicherte Abbildung beschreiben
  Zustände, die ein Adapter mit Datenbank anders herstellt; die Formen folgen `SPEC-125` i) und `SPEC-483` Nr. 9 b),
  ihre Herstellung gegen echte Ablagen ist ungeprüft — **Ausgang:** weiter offen; Träger: `wave-006-adapter`; Trigger:
  Start des ersten Adapters, der die Szenarien fährt.
- `InventoryPort` hat keine Szenarien — **Ausgang:** weiter offen; Träger: `slice-220`; Trigger: Start von
  `slice-220`.
- Dass `confirmAccountRelease` Ziele und `account` unverändert lässt, trägt kein Fall (Mutation der Verifikation
  überlebt; Frage 21) — **Ausgang:** weiter offen; Träger: `slice-205`; Trigger: seine Antwort.
- Audit, Ereignisse, `PROVISIONING_RESUME_REJECTED` und `ACCOUNT_RELEASE_INVALID` (Codes, die `ErrorCode` nicht führt)
  sind ungeprüft — **Ausgang:** weiter offen; Träger: `slice-205` bzw. `wave-005-iam`; Trigger: Start des jeweiligen
  Slice.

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

Gegenstand: `InventoryPort` geht an `slice-220`, die Architect-Fragen 11 bis 22 an `slice-205`, die Wirkung von
`resumeTarget` auf das Ziel und die Herstellung des Aufbaus gegen echte Ablagen an `wave-005-iam` und
`wave-006-adapter`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 470 Fälle PASS
  (`open-iam-testing` 115); `ViolationTests` prüft je Verletzung die Menge der roten Szenarien als Gleichheit. Das
  Muster von `slice-195` trug: Mandant B je Operation, Berechtigung vor Existenz, Bedingung vor Person, `commandId`
  je Principal und Operation, Ordnung und Zustände haben Fälle. Die Verifikation fuhr sechs Mutationen, fünf rot, eine
  überlebte wie benannt (Frage 21). Beleg: Die drei Durchstich-Targets enden auf `main` (9b09a973, bei w1 auf
  eedf5d53) mit Exit 0; seither änderten sich allein Testkit, Doku und Stempel; `make gates` auf dem Closure-Stand mit
  Exit 0.
- **Was ging anders als geplant:** Der Plan nannte `InventoryPort` mit; er braucht einen eigenen Aufbau für Konten und
  Läufe und trennte sich nach der Rückführung in §4 als `slice-220` ab. Der Review fand sechs MEDIUM, darunter einen
  Vermerk, der gebaute Fälle verneinte, und zwei Mutationen, die der Mandantenfilter und die Freigabe für andere
  Identitäten überlebten; die Verifikation fand eine Zusage zu Zielen und Paaren ohne Fall. Dazu kamen Träger, die als
  Text standen und erst durch den Planner Dateien wurden. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-204-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-204-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Träger in
  einem Plan ist eine Datei in `open/` mit Kennung oder eine Roadmap-Zeile, nie „ein Slice, den der Planner anlegt“;
  der Lauf nennt die Kennung erst, wenn die Datei auf `main` liegt, und eine Zusage „ändert X nicht“ hat je X einen Fall
  oder einen Vermerk. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-4, F-5, Verifikation
  V-4) und `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (Review F-2, F-3) traten wieder auf; die Funde stehen als
  Dateien unter `evidence/`.
- **Folge-Slices:** `slice-205`, `slice-220`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu` als Risiko in §6; die Szenarien tragen je Zusage einen Fall mit Gegenbeispiel, und die
DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

