# Slice slice-376: Fehlerausgänge beim Laden des Modellstands angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-041` d), e) und i) · `SPEC-382` Nr. 1 b).

**Verantwortlich:** Claude · Zweig `slice-376`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `TenantModelPolicy` meldet jedes Scheitern beim Laden eines Stands so, wie `SPEC-382` Nr. 1 b) es sagt. Ein
Stand, dessen Inhalt nicht zu seinem `digest` passt, ergibt `FAILED` mit `rejectedStand`, damit das Audit-Ereignis nach
`SPEC-041` i) entsteht. Ein Ausfall beim Lesen durch die Sicht ergibt `FAILED` mit `POLICY_UNAVAILABLE`, auch wenn die
Sicht eine `BlfException` mit `POLICY_LIMIT_EXCEEDED` wirft. Zuerst legt ein **Architect-Durchgang** fest, ob der
Abgleich von `packageId`, `version` und kanonischer Form zur Prüfung beim Laden nach `SPEC-041` d) zählt und
`rejectedStand` trägt; der Wortlaut nennt `digest`, `installationId`, `scope` und die Unterschriften.

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation
r6, Auflage A-2), zwei Abweichungen und eine Lücke. Der Digest war eine Lücke, bis die Nachschau zum Code-Review ihn als
Abweichung einordnete (F-4). Heute ergibt ein falscher Digest `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`;
die Sicht mit `POLICY_LIMIT_EXCEEDED` ergibt diesen Code statt `POLICY_UNAVAILABLE`. Der Fall `Inhalt eines anderen
Stands wird nicht ausgewertet` prüft `rejectedStand` nicht.

**Zustandsraum:** Die Prüfungen beim Laden (`digest`, `packageId`, `version`, kanonische Form) je mit dem Stand
„passt“ und „passt nicht“; der Ausfall der Sicht mit den Kennungen `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und
einer weiteren. Je Zelle sind Ergebnis, Kennung und `rejectedStand` erwartet; „passt“ ist die Kontrolle.

**Bündelung:** Alle drei Punkte sind Fehlerausgänge von `TenantModelPolicy` unter derselben Stelle `SPEC-382` Nr. 1 b).
Die Lücke entscheidet, ob die Angleichung für den Digest drei weitere Prüfungen mitnimmt. Getrennt bauten zwei Slices
denselben Ausgang zweimal.
[slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) passt nicht: Er legt den Bericht von
`checkCandidate`
fest, nicht das Laden für `decide`.

**Planänderung 2026-12-17** (Implementer, nach der Festlegung des Architects in §3), Grund: Lücke im selben Slice
schließen. Zwei Punkte kommen hinzu, je eine Bedingung und ein Fall:

- `ProcessKernel.definitions` (`blf-process`) vergleicht `packageId` und `version` des gelesenen Inhalts mit dem Stand
  (`SPEC-041` d) beim Laden); eine Abweichung ist `RejectedRulePackageLoad` wie beim Digest.
- `ModelRightsChangeGuard.outcome` behält `POLICY_LIMIT_EXCEEDED` und `OWN_ADVANTAGE_REJECTED` allein aus den eigenen
  Grenzen, dem Vorteil und der Vorschau mit `LimitExceeded`; eine Ausnahme der Sicht oder der übrigen Verträge ist
  `Reject(POLICY_UNAVAILABLE)` (`SPEC-388` Nr. 1 a) und d)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bericht von `checkCandidate` bei nicht passendem `PackageRef` —
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- Keine Änderung am Weg des Audit-Ereignisses — der Slice liefert die Angabe `rejectedStand`, aus der es nach
  `SPEC-041` i) entsteht.
- Keine Prüfung der Unterschriften, von `installationId` oder `scope` — sie nennt `SPEC-041` d) ausdrücklich, und die
  Fälle von slice-330 belegen sie nicht als abweichend.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Festlegung: Eine Entscheidung des Architects legt in `SPEC-041` d) oder `SPEC-382` Nr. 1 b) fest, ob `packageId`,
      `version` und kanonische Form zur Prüfung beim Laden zählen und `rejectedStand` tragen, mit Zeile in der
      Historie; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit der Stelle in `Schärft:`.
- [x] Laden: Fälle in `TenantModelPolicyTest` je Prüfung der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): „passt“
      wertet aus, „passt nicht“ ergibt `FAILED` mit der Kennung nach `SPEC-382` Nr. 1 b) und `rejectedStand` (der
      `digest` immer, die übrigen nach der Festlegung). Der Code folgt.
- [x] Ausfall der Sicht: Fälle je Kennung der Matrix ergeben `FAILED` mit `POLICY_UNAVAILABLE`; die Probe aus
      slice-330 §6 ist rot, jedes Glied der geänderten Bedingung ist einzeln mutiert in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-041` d) oder `SPEC-382` Nr. 1 b), Historie) | update | Festlegung des Architects |
| `blf/core/blf-policy/src/main/` (`TenantModelPolicy`) | update | `rejectedStand` und Kennung beim Ausfall der Sicht |
| `blf/core/blf-policy/src/main/` (`ModelEvaluation`, `ModelPath`, `ExpressionValues`) | update | Ausnahme der Grenze |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard`, `MutationModelComparison`) | update | eigene Ausnahmen für Grenze und Vorteil (Planänderung 2026-12-17) |
| `blf/core/blf-process/src/main/` (`ProcessKernel`) | update | `packageId` und `version` beim Laden (Planänderung 2026-12-17) |
| `blf/core/blf-policy/src/test/` (`TenantModelPolicyTest`, `RightsChangeGuardTest`) | update | Fälle je Zelle der Matrix |
| `blf/core/blf-process/src/test/` | update | Fall für `packageId` und `version` beim Laden |
| `blf/domain/blf-model/src/main/` (`PackageFormatException`, `RulePackageReader`), `blf/core/blf-engine/src/main/` (`RuleStands`), `blf/core/blf-process/src/main/` (`ProcessKernel`), `blf/core/blf-catalog/src/main/` (`PackageContentReader`, `RulePackageCatalog`), `blf/core/blf-policy/src/main/` (`TenantModelPolicy`, `ModelViolations`) | update | Operation beim Laden mit Audit, übrige Abweisung des Lesers nicht ladbar, Form an jeder Ladestelle (Festlegung zu F-4, Nacharbeit 4) |
| `blf/core/blf-engine/src/test/`, `blf/core/blf-process/src/test/`, `blf/core/blf-policy/src/test/` | update | Fälle (O), (U) und (F) der Nacharbeit 4 |
| `blf/domain/blf-model/src/main/` (`PackageLoad`) | neu | Umschlag, Abgleich und Kennzeichen an einer Stelle für die drei Ladestellen der Regelpakete (Nacharbeit 4 Punkt 2) |
| `blf/testing/blf-testing/src/test/` (`RuleActivationRejectionTest`) | update | (O) und (U) am Katalog über `activationStand`: Der Fall braucht einen regulär signierten Beleg, den das Modul `blf-testing` stellt; `blf-catalog` hat dafür keine Hilfe |
| `blf/core/blf-policy/src/main/` (`TenantModelPolicy`, `ModelRightsChangeGuard`, `MutationModelComparison`), `blf/core/blf-process/src/main/` (`ProcessKernel`) | update | Review F-1: Stand und Code allein aus der eigenen Quelle; Review F-3 und F-5 |
| `blf/domain/blf-model/src/main/` (`RulePackageReader`, `PackageLoad`), `blf/core/blf-policy/src/main/` (`TenantModelPolicy`) | update | Nachschau N-1: nicht zugelassene Operation unabhängig von der Reihenfolge der Prüfungen |
| `blf/core/blf-catalog/src/main/` (`PackageContentReader`, `PackageApprovals`, `RulePackageCatalog`), `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard`) | update | Nachschau N-3: Stand allein aus der Prüfung beim Laden; jede Ausnahme in `open` ist `POLICY_UNAVAILABLE` |
| `blf/core/blf-catalog/src/test/` (`CatalogFixture`, `FreigabenachweisTest`), `blf/core/blf-policy/src/test/` (`GuardFixture`, `RightsChangeGuardTest`, `TenantModelPolicyTest`), `blf/core/blf-engine/src/test/`, `blf/core/blf-process/src/test/`, `blf/testing/blf-testing/src/test/` | update | Fälle zu N-1 und N-3 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix mit der Erwartung je Zelle und ihrer Spec-Stelle.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

### Messung vor dem Code (Implementer, 2026-12-17)

Gelesen wurden: `SPEC-041` a) bis i), `SPEC-382` Nr. 1 a), b) und Nr. 3, `SPEC-385` Nr. 2, 5, 6 und 10, `SPEC-388`
Nr. 1, `SPEC-463` Nr. 1 bis 7, der Vertrag `CatalogView.activeModel` und `RuleStandContent` in `blf-api`
(`Catalog.kt`: „der Leser prüft den Digest“), `RulePackageCatalog.activeModel` in `blf-catalog`,
`PostgresPolicyDataSource.View`, [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) und §6 von slice-330 (Archiv der
Welle `wave-011-testabdeckung`).

Stand des Codes in `TenantModelPolicy`:

- `checkedActive` prüft `packageId`, `version`, `digest` und kanonische Form in einer Bedingung (`checkedEnvelope`) und
  wirft für jede eine `PackageFormatException`. `attempt` macht daraus `FAILED` mit `POLICY_UNAVAILABLE` ohne
  `rejectedStand`. `checkedActive` dient auch `activeReadReferences` (Neuberechnung) und `mutationModel` (Mutation);
  ihre Aufrufer in `blf-engine` fangen `RejectedModelLoad` und auditieren nach `SPEC-041` i).
- `attempt` übernimmt von jeder `BlfException` den Code `POLICY_LIMIT_EXCEEDED`, gleich ob die Auswertung ihn wirft
  (`ModelEvaluation.step`, `ModelPath` Tiefe, `ExpressionValues.checkValueBytes`) oder die Sicht, ihr Budget-Aufruf
  `withinPolicyBudget` oder der Katalog.

**Weg.** (1) In `checkedActive` wird vor den übrigen Abgleichen der Digest des gelesenen Inhalts gegen den `digest` des
Stands geprüft; weicht er ab, wirft der Weg `RejectedModelLoad` mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED`
(`SPEC-041` e)). Das gilt damit für `decide`, `activeReadReferences` und `mutationModel` gleich (`SPEC-041` i) nennt
Entscheidung, Neuberechnung und Mutation). `checkCandidate` bleibt unverändert (§1, slice-360). (2) Die drei Grenzen der
Auswertung werfen die interne Ausnahme `PolicyLimitExceeded` (Code `POLICY_LIMIT_EXCEEDED`); `attempt` behält den Code
allein für sie, jede andere `BlfException` ist `POLICY_UNAVAILABLE`. Eine Grenze außerhalb der Auswertung kennt
`SPEC-382` Nr. 1 b) nicht: Sicht, Budget-Aufruf und Katalog sind „Ausfall beim Bilden der Lesesicht oder beim Lesen
durch diese“ bzw. „nicht auswertbar“. Die Code-Prüfung von `ModelRightsChangeGuard` (`SPEC-388` Nr. 1 a)) folgt
demselben Weg (Planänderung 2026-12-17): Aufwand, Vorschau mit `LimitExceeded` (`SPEC-388` Nr. 1 d)) und Vorteil werfen
eigene interne Typen, und allein sie behalten ihren Code.

**Matrix der Stände** (Zelle: Stand → Erwartung, Spec-Stelle; „passt“ ist die Kontrolle):

- L0: Inhalt passt in allen vier Abgleichen → Auswertung, `model` gesetzt, kein `rejectedStand`; `SPEC-041` d),
  `SPEC-382` Nr. 1.
- L1: `digest` des Stands passt nicht zum Inhalt → `FAILED`, `POLICY_UNAVAILABLE`, `rejectedStand` mit `packageId`,
  `version` und `digest` des Stands; `decideForAuthorization` wirft `RejectedModelLoad` mit
  `RULE_PACKAGE_INTEGRITY_FAILED`; `SPEC-041` d), e), i), `SPEC-382` Nr. 1 b).
- L1a: Inhalt eines anderen Stands (anderes `packageId`, damit anderer Digest) → wie L1.
- L1b: wie L1 über `mutationModel` und `activeReadReferences` → `RejectedModelLoad` mit
  `RULE_PACKAGE_INTEGRITY_FAILED` und dem Stand; `SPEC-041` i).
- L2: `packageId` passt nicht, `digest` passt → `FAILED`, `POLICY_UNAVAILABLE`; `rejectedStand` wie L1 mit
  `RULE_PACKAGE_INTEGRITY_FAILED` (Festlegung des Architects unten); `SPEC-041` d), `SPEC-382` Nr. 1 b).
- L3: `version` passt nicht, `digest` passt → wie L2.
- L4: gespeicherte Form nicht kanonisch, Digest der kanonischen Form passt → wie L2; `SPEC-463` Nr. 3 und 4.
- L5: gespeicherter Inhalt nicht lesbar (kein Objekt, `formatVersion`) → wie L2, der Digest lässt sich nicht bilden;
  `SPEC-463` Nr. 1 und 4.
- S1: Sicht wirft beim Lesen eines Objekts `BlfException` mit `POLICY_UNAVAILABLE` → `FAILED`, `POLICY_UNAVAILABLE`;
  `SPEC-382` Nr. 1 b).
- S2: wie S1 mit `POLICY_LIMIT_EXCEEDED` → `FAILED`, `POLICY_UNAVAILABLE` (Probe aus slice-330 §6).
- S3: wie S1 mit `EVALUATION_ERROR` und mit `IllegalStateException` → `FAILED`, `POLICY_UNAVAILABLE`.
- S4: Sicht wirft `POLICY_LIMIT_EXCEEDED` beim Zählen und beim Lesen von Beziehungen eines Wegs → `FAILED`,
  `POLICY_UNAVAILABLE`; `SPEC-382` Nr. 1 b), `SPEC-385` Nr. 5.
- S5: Budget-Aufruf der Sicht wirft `POLICY_LIMIT_EXCEEDED` → `FAILED`, `POLICY_UNAVAILABLE`; `SPEC-382` Nr. 1 b)
  („beim Bilden der Lesesicht“).
- S0: Grenze der Auswertung (Aufwand, Tiefe, Wertgröße) → `FAILED`, `POLICY_LIMIT_EXCEEDED`; bestehende Fälle in
  `ModelPathDecisionTest` und `MutationConditionMatrixTest`; `SPEC-385` Nr. 5 und 6.

### Fall → Ziel

Der Fall wird nach den Zellen geteilt: L1 und L1a prüfen `rejectedStand`, L2 bis L5 nach der Festlegung
ebenso.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `TenantModelPolicyTest` „Inhalt eines anderen Stands wird nicht ausgewertet“ | `TenantModelPolicyTest` „Paket Version Form und unlesbarer Inhalt werden nicht ausgewertet“ | `TenantModelPolicyTest` „Digest der nicht zum Inhalt passt ergibt FAILED mit rejectedStand“ |

**Festgelegt (DoD Punkt 1):** L2 bis L5 tragen `rejectedStand`; L5 gehört zur selben Frage wie die Form. Siehe
„Festlegung des Architects“ unten.

**Gebaut nach der Planänderung 2026-12-17:** die Code-Prüfung in `ModelRightsChangeGuard` bei einer Sicht, die
`POLICY_LIMIT_EXCEEDED` wirft (`SPEC-388` Nr. 1 a)), und `packageId` und `version` in `ProcessKernel.definitions`.

- G1: Sicht des Guards wirft `BlfException` mit `POLICY_LIMIT_EXCEEDED` bzw. `OWN_ADVANTAGE_REJECTED` →
  `Reject(POLICY_UNAVAILABLE)`; `SPEC-388` Nr. 1 a).
- G0: eigener Aufwand über der Grenze und Vorschau mit `LimitExceeded` → `Reject(POLICY_LIMIT_EXCEEDED)`; Vorteil →
  `Reject(OWN_ADVANTAGE_REJECTED)`; bestehende Fälle; `SPEC-388` Nr. 1 a) und d).
- P1: Prozessstand, dessen Inhalt ein anderes `packageId` bzw. eine andere `version` trägt als der Stand, Digest passt
  → `RejectedRulePackageLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und dem Stand; `SPEC-041` d), e).
- L6: Digest passt, `reader.read` weist den Inhalt ab (Typ fehlt im Snapshot) → `FAILED`, `POLICY_UNAVAILABLE`, kein
  `rejectedStand`; `SPEC-041` d) letzter Satz, `SPEC-382` Nr. 1 b).

**Boundary und Negative der Bezüge:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), je Kriterium:

- Negative, „nach Freigabe manipuliert“ beim Laden: L1 bis L5 und (F) je ein Fall, rot, wenn der Stand ausgewertet
  würde oder ohne Stand abgewiesen.
- Negative, „enthält einen nicht zugelassenen Operator“ beim Laden: (O) an den vier Stellen.
- Negative, „nicht freigegeben“ beim Laden, und das Negative bei der Veröffentlichung: Unterschriften und Hash der
  gespeicherten Bytes prüft `PackageContentReader.canonical`. Code und Ergebnis dieser Prüfung bleiben, der Slice
  ändert dort allein den Typ der Abweisung zu `LoadCheckFailed` (Nachschau N-3).
- Happy Path, Boundary, Boundary (Freigabeschlüssel), Negative (Freigabeschlüssel), Negative (Unterschriften),
  Negative (früherer Stand) und Negative (anderer Mandant): Sie betreffen Entgegennahme, Aktivierung und die Liste der
  Schlüssel, nicht das Laden eines gespeicherten Stands. Code und Ergebnis dieser Wege bleiben; geändert sind allein
  der Typ der Abweisung beim Laden (`LoadCheckFailed`) und das Lesen der Schlüssel (`keys`, Nachschau N-3). Es gibt
  keinen Fall dazu.

[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (sicherer Fehler statt Erlaubnis): S1 bis S5
je ein Fall, rot, wenn der Code nicht `POLICY_UNAVAILABLE` ist.

### Festlegung des Architects (2026-12-17)

**Entscheidung:** L2 bis L5 gehören zur Prüfung beim Laden. `SPEC-041` d) nennt sie jetzt als Teil der Prüfung des
`digest`: kanonische Form, ein Digest nach `SPEC-463` Nr. 4, gültige `formatVersion`, `packageId` und `version`, und
`packageId` und `version` sind die des Stands. Ein Verstoß ist ein falscher `digest`: `RULE_PACKAGE_INTEGRITY_FAILED`
nach e), Audit nach i), `rejectedStand` nach `SPEC-382` Nr. 1 b). Der Wortlaut von d) sagt das nicht ausdrücklich,
deshalb steht die Festlegung als Lesart zu
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) da. Gründe am
Wortlaut:

- [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  Beschreibung: „nur freigegebene, unveränderliche Pakete mit nachgewiesenem Digest“. Ein Inhalt, aus dem sich
  kein Digest bilden lässt (L5), hat keinen nachgewiesenen Digest. Ein gespeicherter Inhalt, der nicht kanonisch ist
  (L4), ist nicht die Bytefolge, die die Entgegennahme gespeichert hat (`SPEC-463` Nr. 4).
- [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  Negative: Ein „nach Freigabe manipuliertes“ Paket wird beim Laden „vor jeder fachlichen Wirkung abgelehnt
  … und der Vorfall wird auditiert“. L2 und L3 kann die Entgegennahme nicht erzeugen, denn sie weist ab, wenn
  `packageId` oder `version` von der Datei abweichen (`SPEC-463` Nr. 7). Ein solcher Stand ist also nach der Freigabe
  verändert. Ihn nur abzulehnen und nicht zu auditieren erfüllt die Hälfte des Kriteriums.
- Gleiche Form im Bestand: Die Regelpakete behandeln dieselben Abweichungen schon als Prüfung beim Laden mit
  `RULE_PACKAGE_INTEGRITY_FAILED` und Abweisung mit Stand (`RuleStands.verify`, `PackageContentReader.regular`).
  Allein der Modellpfad weicht ab.
- [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) bleibt gewahrt:
  `decide` ergibt weiterhin `FAILED` mit `POLICY_UNAVAILABLE` und verweigert. Hinzu kommt allein die Angabe des Stands.

Nicht dazu gehören die übrige Prüfung des Inhalts und die der Typen (`SPEC-463` Nr. 5). Ist der Digest nachgewiesen,
ist der Inhalt der freigegebene. Scheitert danach `reader.read`, liegt das am Umfeld, etwa an geänderten Snapshots,
nicht an einer Veränderung. Das bleibt `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`.

**Keine ADR:** Die Entscheidung bringt keinen neuen Port und keinen neuen Typ (`RejectedModelLoad` und
`rejectedStand` gibt es schon) und weicht von keiner Accepted-ADR ab.
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) sagt nichts über das Laden.

**Geschlossene Menge, gegen den Bestand gehalten** (jede Stelle, an der ein gespeicherter Stand geladen wird):

| Stelle | L2 bis L5 heute | gespeicherter Text gleich kanonischer Form heute | nicht zugelassene Operation bei passendem `digest` heute | übrige Prüfung und Typen bei passendem `digest` heute (L6) | Ausgang |
|---|---|---|---|---|---|
| `PackageContentReader.canonical` (Katalog: `activeModel`, `modelCandidate`, `standContent`) | Hash der gespeicherten Bytes gegen `digest`, Unterschriften | hält die Form über den Hash der gespeicherten Bytes | liest nicht | liest nicht | passt; Kopf und Kennungen prüft der Leser (`RuleStandContent`: „der Leser prüft den Digest“) |
| `PackageContentReader.regular` (Aktivierung, `activationStand`, Abhängigkeitsgraph) | Lesbarkeit, `digest`, `packageId`, `version` → `RULE_PACKAGE_INTEGRITY_FAILED` | über `canonical` | `RULE_PACKAGE_INTEGRITY_FAILED`, über `checkedLoad` mit Audit | wie Operation, mit Audit | L2 bis L5, Form und Operation passt; übrige Prüfung **Nacharbeit 4**, allein ohne `activating` |
| `RuleStands.verify` (Regelpakete in `blf-engine`) | Lesbarkeit, `digest`, `packageId`, `version` → `RejectedRulePackageLoad` | nein, allein `read.digest` (Verifikation F-1) | `RejectedRulePackageLoad` mit Audit | wie Operation, mit Audit; Typen `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand | L2 bis L5 und Operation passt; Form und übrige Prüfung **Nacharbeit 4** |
| `ProcessKernel.definitions` (`blf-process`) | Lesbarkeit und `digest` mit Stand; `packageId` und `version` nach Nacharbeit 2 | nein, allein `read.digest` (Verifikation F-1) | `RejectedRulePackageLoad` mit Audit | wie Operation, mit Audit | L2 bis L5 **Nacharbeit 2**; Operation passt; Form und übrige Prüfung **Nacharbeit 4** |
| `TenantModelPolicy.checkedActive` (`decide`, `activeReadReferences`, `mutationModel`, `ModelRightsChangeGuard.open`) | L2 bis L5 mit Stand nach Nacharbeit 1 | ja, `checkedEnvelope` | `PackageFormatException` ohne Stand | ohne Stand | L2 bis L5 **Nacharbeit 1**; Form und übrige Prüfung passt; Operation **Nacharbeit 4** |
| `TenantModelPolicy.checkCandidate` | Prüfung vor der Aktivierung, nicht beim Laden | — | — | — | außerhalb (§1, slice-360) |

„Umschlag“ ist, was `PackageEnvelope.read` prüft, dazu der Abgleich von `digest`, `packageId`, `version` und Form. Die
Spalten zu Form, Operation und L6 tragen F-4 des Code-Reviews und F-1 der Verifikation.

**Nacharbeit für den Implementer:**

1. `checkedActive`: Jedes Scheitern von `PackageEnvelope.read` und jede Abweichung in `checkedEnvelope` wird zu
   `RejectedModelLoad` mit `RejectedStand(packageId, version, digest)` des Stands und
   `RULE_PACKAGE_INTEGRITY_FAILED`. Nur auf diesem Weg: `checkCandidate` nutzt `checkedEnvelope` weiter mit
   `PackageFormatException` und bleibt, wie er ist. Ein Scheitern von `reader.read` bleibt `PackageFormatException`.
2. Fälle: Die Zellen **L2, L3, L4 und L5** prüfen jetzt wie L1 `FAILED`, `POLICY_UNAVAILABLE` und `rejectedStand`
   mit `packageId`, `version` und `digest` des Stands. Über `decideForAuthorization` prüfen sie `RejectedModelLoad` mit
   `RULE_PACKAGE_INTEGRITY_FAILED`. L5 hat zwei Fälle, „kein Objekt“ und „`formatVersion`“. Dazu kommt ein Fall für
   die Grenze nach unten: ein Inhalt, dessen Digest passt, den aber `reader.read` abweist, etwa wegen eines fehlenden
   Typs im Snapshot. Er ergibt `FAILED` mit `POLICY_UNAVAILABLE` **ohne** `rejectedStand`. Wie L1b genügt für L2 bis
   L5 ein Fall über `mutationModel` oder `activeReadReferences`, weil derselbe Weg greift.
3. `ProcessKernel.definitions`: Zur Bedingung kommen `read.content.packageId != packageId` und
   `read.content.version != version`, mit `RejectedRulePackageLoad` wie beim Digest, dazu ein Fall. Das ist eine
   Planänderung über §1 hinaus (Modul `blf-process`). Die Zeile in der Tabelle oben und die Begründung trägt der
   Implementer nach. Mit dem ausgelieferten Katalog ist der Fall nicht erreichbar: Die Unterschriften decken
   `packageId`, `version` und `digest`, und die Entgegennahme weist eine Abweichung ab. Die Abweichung vom Wortlaut
   bleibt trotzdem, und sie zu schließen kostet eine Bedingung. Hält der Planner sie draußen, ist sie mit diesem Grund
   ein akzeptiertes Negativ und steht so in §7.

**Umsetzung der Nacharbeit (Implementer, 2026-12-17):** `checkedActive` fängt die `PackageFormatException` aus
`checkedEnvelope` und wirft `RejectedModelLoad` mit dem Stand; `checkCandidate` und `reader.read` sind unverändert.
Fälle je Zelle:

- L2 bis L5: `TenantModelPolicyTest` „Paket Version Form und unlesbarer Inhalt werden nicht ausgewertet“, je Zelle
  `decide`, `decideForAuthorization` und `mutationModel`; L5 mit „kein Objekt“ und `formatVersion`.
- L6: `TenantModelPolicyTest` „Inhalt mit fehlendem Typ besteht die Pruefung beim Laden und wird nicht ausgewertet“.
- G1: `RightsChangeGuardTest` „Grenz- und Vorteilscode aus Sicht oder Rollen ist POLICY_UNAVAILABLE“.
- P1: `ProcessKernelTest` „ein Stand mit anderem Paket oder anderer Version als sein Inhalt wird beim Laden
  abgewiesen“.

Gesehen rot, je Mutation am committeten Stand in einer Wegwerfkopie, jede rot:

- `checkedActive` wirft die `PackageFormatException` weiter → L1, L1b und L2 bis L5.
- Abgleich von `packageId` fehlt → L2. Abgleich von `version` fehlt → L3. Abgleich der Form fehlt → L4.
- Scheitern von `reader.read` mit Stand → L6.
- `outcome` nach dem Code der `BlfException` statt nach dem Typ → G1.
- Fang von `PolicyLimitExceeded` fehlt → W8 und drei Fälle von `GuardPreviewTest`.
- Fang von `OwnAdvantageRejected` fehlt → W1 und sechs weitere Fälle des Vorteils.
- Vorschau mit `LimitExceeded` wirft allgemeine `BlfException` → `GuardPreviewTest` „LimitExceeded der Vorschau ist
  POLICY_LIMIT_EXCEEDED“.
- Aufwand des Guards wirft allgemeine `BlfException` → W8 und zwei Fälle von `GuardPreviewTest`.
- In `ProcessKernel.definitions` fehlt der Abgleich von `packageId` bzw. von `version` → P1, je für sich.

### Festlegung des Architects zu F-4 (2026-12-17, nach der Verifikation neu gefasst)

**Befund:** Die Lesart in `SPEC-041` d) nimmt die übrige Prüfung des Inhalts aus der Prüfung beim Laden heraus, und
der Modellpfad folgt ihr (L6). Die drei Stellen der Regelpakete machen dagegen aus jeder `PackageFormatException` von
`RulePackageReader.read` eine Abweisung mit `RULE_PACKAGE_INTEGRITY_FAILED` und Audit, auch bei nachgewiesenem
`digest`. Die Verifikation hielt die erste Fassung dieser Festlegung gegen das Negative des Lastenhefts. Danach wäre ein
nicht zugelassener Operator bei passendem `digest` ohne Audit geblieben.

**Entscheidung: Teilung.** Am Wortlaut von
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete):

- Das Negative nennt beim Laden drei Fälle mit Ablehnung und Audit: „nach Freigabe manipuliert“, „nicht freigegeben“
  und „enthält einen nicht zugelassenen Operator“. Für einen Operator stellt das Kriterium keine Bedingung an den
  `digest`. Eine Fassung, die einen solchen Inhalt bei nachgewiesenem `digest` ohne Audit abweist, verengt das
  Lastenheft. Deshalb gehört zur Prüfung beim Laden jetzt auch, dass jede Operation (`op`) eines Ausdrucks an ihrer
  Stelle zugelassen ist (`SPEC-186` Nr. 2 und Nr. 3, `SPEC-460`). Ein Verstoß wird wie ein falscher `digest` behandelt:
  `RULE_PACKAGE_INTEGRITY_FAILED` mit Stand und Audit, beim Modell `rejectedStand`. Das ist Ausführung des Wortlauts
  und keine Lesart.
- Die Beschreibung nennt Syntax, Typen, Operatoren, Abhängigkeiten und Berechtigungen als Prüfung „vor Aktivierung“.
  Für das Laden nennt kein Kriterium die übrige Syntax, die Typen oder die Deklarationen der Komposition. Bei
  nachgewiesenem `digest` scheitern sie am Umfeld, an Snapshot, Komposition oder Leser. Für sie bleibt der Ausgang
  der ersten Fassung: nicht ladbar, `RULE_SNAPSHOT_UNAVAILABLE` wie nach `SPEC-463` Nr. 5 und `SPEC-005` Nr. 3, beim
  Modell `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`, kein Audit. Abgewiesen wird in jedem Fall, und das
  Lastenheft verlangt hier kein Audit.
- Die übrigen Kriterien der Anforderung (Happy Path, die Boundaries, Negative zu Freigabeschlüsseln, Unterschriften und
  früherem Stand) betreffen Entgegennahme und Aktivierung, nicht das Laden. Sie berührt die Teilung nicht.

**Kein Change Request:** Das Lastenheft ist hier nicht falsch, es verlangt nur mehr als die erste Fassung.

**Keine ADR:** Es gibt keinen neuen Port und keinen neuen Fehlercode, und keine Accepted-ADR widerspricht.
`RULE_PACKAGE_INTEGRITY_FAILED` für einen Operator beim Laden ist der Code, den die Regelpakete heute schon führen.

**Nacharbeit 4 für den Implementer** (Planänderung über §1 hinaus: `blf-engine`, `blf-catalog` und `blf-model`; Zeilen
in der Datei-Tabelle oben):

1. **Kennzeichen der Operation:** `PackageFormatException` bekommt ein Kennzeichen für eine nicht zugelassene
   Operation, gesetzt an den Würfen in `RulePackageReader` für eine unbekannte und eine auf diesem Weg nicht
   unterstützte Operation. Vorbild ist `processDefinition`. Die Ausdrücke des Modells laufen über
   `readPolicyExpressionParts`. Wirft dieser Weg die Operation an anderer Stelle, bekommt sie das Kennzeichen dort.
   `ModelViolations` hält das Kennzeichen fest.
2. **Regelpakete** (`RuleStands.verify`, `ProcessKernel.definitions`, `PackageContentReader.regular` ohne
   `activating`): zuerst `PackageEnvelope.read` und der Abgleich von `digest`, `packageId`, `version` **und der Form**:
   Der gespeicherte Text ist gleich `envelope.canonical`, wie in `checkedEnvelope` (Verifikation F-1). Ein Verstoß
   bleibt `RULE_PACKAGE_INTEGRITY_FAILED` mit Stand. Danach `RulePackageReader.read(envelope, declarations)`. Eine
   `PackageFormatException` mit dem Kennzeichen bleibt `RULE_PACKAGE_INTEGRITY_FAILED` mit Stand und Audit. Jede andere
   wird `BlfException(RULE_SNAPSHOT_UNAVAILABLE)` ohne Stand. `RulePackageCatalog.checkedLoad` reicht
   `RULE_SNAPSHOT_UNAVAILABLE` unverändert durch, und der Katalog wirft den Code sonst nirgends. Mit `activating` bleibt
   `regular`, wie es ist.
3. **Modell** (`TenantModelPolicy.checkedActive`): Weist `reader.read` ab und trägt eine Verletzung das Kennzeichen,
   ist das `RejectedModelLoad` mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED`. Ohne Kennzeichen bleibt es wie L6.
4. **Fälle**, alle mit einem Stand, dessen `digest` zum Inhalt passt:
   - (O) Eine Operation außerhalb der zugelassenen Menge, etwa eine aus `NOT_SUPPORTED`, ergibt an jeder der vier
     Stellen die Abweisung mit Stand und `RULE_PACKAGE_INTEGRITY_FAILED`, beim Modell `rejectedStand`.
   - (U) Ein Ereignistyp, den die `ProcessDeclarations` des ladenden Bausteins nicht führen, ergibt an den drei
     Stellen der Regelpakete `RULE_SNAPSHOT_UNAVAILABLE` ohne `RejectedRulePackageLoad`. Beim Modell gilt L6.
   - (F) Nicht kanonischer Text, dessen kanonische Form den `digest` hat, ergibt an `RuleStands.verify` und
     `ProcessKernel.definitions` über einen eigenen `CatalogView` die Abweisung mit Stand, wie L4.

   (U) und (F) sind unter dem alten Verhalten rot. (O) ist es beim Modell. Bei den Regelpaketen hält (O) das alte
   Verhalten und wird durch die Mutation unten rot. Tags: `@spec SPEC-041 d)`, für (U) auch `@spec SPEC-463 Nr. 5`.
5. **Mutationen** je Stelle in einer Wegwerfkopie, jede rot:
   - Das Kennzeichen wird nicht ausgewertet → (O).
   - Jede Abweisung des Inhaltslesers wird wieder Abweisung mit Stand → (U).
   - Der Abgleich der Form fehlt → (F).

   Ein bestehender Fall, der für (U) `RULE_PACKAGE_INTEGRITY_FAILED` erwartet, folgt der neuen Fassung. Sein Umzug
   steht in „Fall → Ziel“.

### Umsetzung der Nacharbeit 4 und der Befunde aus Review und Verifikation (Implementer, 2026-12-17)

**Nacharbeit 4.** `PackageFormatException.operation` wird an beiden Würfen für eine Operation in
`RulePackageReader.expr` gesetzt; `invalidProcess` gibt es weiter. Die Ausdrücke des Modells laufen über dieselbe
Stelle (`readPolicyExpressionParts`); einen anderen Wurf für eine Operation hat dieser Weg nicht. `ModelViolation` führt
das Kennzeichen. Die drei Ladestellen der Regelpakete rufen `PackageLoad.read`: Umschlag, Abgleich von `digest`,
`packageId`, `version` und Form, danach der Leser. Mit Kennzeichen folgt `RejectedRulePackageLoad` mit Stand, sonst
`RULE_SNAPSHOT_UNAVAILABLE`. `checkedLoad` reicht diesen Code durch. `checkedActive` wirft bei einer Verletzung mit
Kennzeichen `RejectedModelLoad` mit Stand. Kein bestehender Fall erwartete für (U) `RULE_PACKAGE_INTEGRITY_FAILED`:
Die Fälle der Module `blf-model-tests`, `blf-engine`, `blf-catalog`, `blf-process`, `blf-policy` und `blf-testing` sind
unverändert grün, kein Fall zieht um und keiner fällt weg.

**Review F-1, die Klasse.** Gefragt ist jede Stelle in diesem Slice, an der eine `BlfException` eines fremden Vertrags
einen fachlichen Code oder einen Stand in das Ergebnis bringt:

| Stelle | fremde Quelle | Weg |
|---|---|---|
| `TenantModelPolicy.attempt` (`decide`, `decideForAuthorization`, `evaluate`) | Sicht, `withinPolicyBudget` | `RejectedModelLoad` verlässt `attempt` allein aus `checkedActive`, verpackt in `decideFromActive`. Aus Sicht und Budget ist sie `POLICY_UNAVAILABLE` ohne Stand (`SPEC-382` Nr. 1 b)). Den Code `POLICY_LIMIT_EXCEEDED` behält allein `PolicyLimitExceeded` |
| `ModelRightsChangeGuard.open` | `lockAssignments`, `PolicyDataSource.view` | jede Ausnahme ist `POLICY_UNAVAILABLE` (`SPEC-388` Nr. 1 a)); `TransactionFailed` und `ScopeViolation` bleiben (Nachschau N-3) |
| `RulePackageCatalog.checkedLoad` und `activeModel` | `RecordStore`, Schlüssel aus Allowlist oder Anwendung | den Stand trägt allein `LoadCheckFailed`, die Abweisung der Prüfung beim Laden (Digest, Bindung, Unterschriften, Nachweis, Inhalt vorhanden, `PackageLoad`); jede andere Ausnahme bleibt ohne Stand, auch `IllegalArgumentException`; eine fremde `RejectedRulePackageLoad` oder `RejectedModelLoad` verliert ihn (Nachschau N-3, NV-3) |
| `PackageApprovals` (Lesen der Schlüssel) | Allowlist, `legacyKeys` | eine Ladeabweisung daraus ist `BlfException` mit ihrem Code ohne Stand; sonst erfasste `Rejection.unless` sie bei der Aktivierung als Ladevorgang eines fremden Stands (Nachschau N-3) |
| `ModelRightsChangeGuard.check` und `outcome` | Sicht, Rollen, Vorschau, vorgemerkte Beziehungen | nach Typ, schon gebaut (G1) |
| `ProcessKernel.step` und `finishStepFailure` | Datensätze, Ledger, Zähler, Mandanten, Audit | Ladeabweisung, Abweisungsereignis und Code allein aus Definition, Auswertung und Befehl (`stepSource`). Eine Ausnahme eines anderen Vertrags zählt als Versuch ohne Code und ohne Stand |
| `ProcessClaimPlanner` | — | im Block allein `definitions` und Auswertung, keine fremde Quelle |

Grenze (Nachschau N-2): `ProcessKernel` wertet einen Code aus `stepSource` weiter nach dem Code aus. `SPEC-401` Nr. 3 e)
trägt das für `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` ((3): kein Versuch, Wiederholung ohne Höchstzahl). Eine
`BlfException` mit `OWN_ADVANTAGE_REJECTED`, die ein Befehl durchreicht, ist nach dem Wortlaut keine Abweisung, sondern
eine andere Ausnahme und damit ein gescheiterter Versuch; `ProcessKernel` beendet den Schritt dennoch. Das ist nicht
getragen. Träger: slice-530, der die Auswahl der auslösenden Einträge anlegt und mit der Closure von slice-380 angelegt
wird.

**Fälle der Nacharbeit 4 und der Befunde**, alle mit einem Stand, dessen `digest` zum Inhalt passt:

- (O) Modell: `TenantModelPolicyTest` „nicht zugelassene Operation wird beim Laden mit Stand abgewiesen“ (`dateAdd`,
  unbekannte Operation; `decide`, `decideForAuthorization`, `mutationModel`).
- (O) Regelpakete: `RuleStandsLoadCheckTest` „nicht zugelassene Operation wird beim Laden mit Stand abgewiesen“ (aktiv
  und referenziert), `ProcessKernelTest` „eine nicht zugelassene Operation wird beim Laden mit Stand abgewiesen“,
  `RuleActivationRejectionTest` „nicht zugelassene Operation eines gespeicherten Stands wird beim Laden mit Stand
  abgewiesen“.
- (U): `RuleStandsLoadCheckTest` „Ereignistyp ohne Deklaration macht den Stand nicht ladbar“, `ProcessKernelTest` „ein
  Ereignistyp ohne Deklaration macht den Stand nicht ladbar“, `RuleActivationRejectionTest` „Ereignistyp ohne
  Deklaration macht einen gespeicherten Stand nicht ladbar“. Beim Modell gilt L6.
- (F): `RuleStandsLoadCheckTest` „gespeicherter Text ausser kanonischer Form wird beim Laden mit Stand abgewiesen“,
  `ProcessKernelTest` „ein gespeicherter Text ausser kanonischer Form wird beim Laden mit Stand abgewiesen“. Am Katalog
  hält der Hash der gespeicherten Bytes in `canonical` die Form.
- F-1: `TenantModelPolicyTest` „Ladeabweisung aus Sicht oder Budget ist ein Ausfall ohne Stand“, `RightsChangeGuardTest`
  „Ausnahme beim Bilden der Sicht ist POLICY_UNAVAILABLE ohne Stand“, `ProcessKernelTest` „Stand oder Code aus einem
  fremden Vertrag entscheiden den Schritt nicht“.
- F-2: Die Zellen L5 tragen einen Stand mit dem Digest des geänderten Inhalts.

Gesehen rot, je Mutation an `b9e85cf1e` in einer Wegwerfkopie, jede rot:

- `PackageLoad` wertet das Kennzeichen nicht aus → (O) an `RuleStands`, `ProcessKernel` und am Katalog.
- `PackageLoad` macht jede Abweisung des Lesers zur Abweisung mit Stand → (U) an den drei Stellen.
- `PackageLoad` ohne Abgleich der Form → (F) an `RuleStands` und `ProcessKernel`.
- `checkedLoad` reicht `RULE_SNAPSHOT_UNAVAILABLE` nicht durch → (U) am Katalog.
- `checkedActive` wertet das Kennzeichen nicht aus → (O) am Modell.
- `attempt` lässt jede `RejectedModelLoad` durch → F-1 „Ladeabweisung aus Sicht oder Budget ist ein Ausfall ohne
  Stand“.
- `open` reicht die Ausnahme der Sicht durch → F-1 „Ausnahme beim Bilden der Sicht ist POLICY_UNAVAILABLE ohne Stand“.
- `finishStepFailure` nimmt Stand und Code aus jeder Ausnahme → F-1 „Stand oder Code aus einem fremden Vertrag
  entscheiden den Schritt nicht“.
- `PackageEnvelope.read` ohne Prüfung von `formatVersion` → L5 `formatVersion` (F-2).
- Probe aus slice-330 §6, `attempt` übernimmt `POLICY_LIMIT_EXCEEDED` nach dem Code jeder `BlfException` → S2, S4 und
  S5.
- Die drei Wurfstellen der Auswertung werfen eine allgemeine `BlfException` mit `POLICY_LIMIT_EXCEEDED`:
  `ModelEvaluation.step` (Aufwand) → sieben Fälle von `ModelPathDecisionTest` und einer von
  `TypeQuestionPrecedenceTest`; `ExpressionValues.checkValueBytes` (Wertgröße) → zwei Fälle von
  `ModelPathDecisionTest` und einer von `ModelConditionNestingTest`; `ModelPath` (Tiefe) → vier Fälle von
  `ModelPathDecisionTest`.

### Nachschau N-1 und N-3 (Implementer, 2026-12-17)

**N-1.** Ob eine nicht zugelassene Operation den Stand mit Audit abweist, hängt nicht mehr davon ab, welchen Verstoß
der Leser zuerst meldet. `RulePackageReader.containsForeignOperation` durchsucht `rules` und `processes` nach einem
Knoten mit `op` außerhalb von `literal`, `attr` und den zugelassenen Operationen; den Wert eines Literals liest sie
nicht. `PackageLoad` weist mit Stand ab, wenn das Kennzeichen gesetzt ist oder die Suche anschlägt.
`containsForeignPolicyOperation` tut dasselbe für `policyModel.rules` mit den Operationen der Policy, und
`checkedActive` wertet sie neben dem Kennzeichen aus.

**N-3.** `checkedLoad` und `activeModel` geben den Stand allein `LoadCheckFailed` mit, dem internen Typ der Prüfung
beim Laden, über dieselbe Hilfsfunktion `checked`. Jede andere Ausnahme bleibt ohne Stand, auch eine
`IllegalArgumentException` aus `RecordStore` oder der Allowlist (Nachverifikation NV-3). Eine fremde
`RejectedRulePackageLoad` oder `RejectedModelLoad` verliert an beiden Stellen ihren Stand und behält ihren Code.
`ScopeViolation` bleibt unverändert. Das Lesen der Schlüssel in `PackageApprovals` macht eine Ladeabweisung zur
`BlfException` mit ihrem Code. `ModelRightsChangeGuard.open` macht jede Ausnahme aus `lockAssignments` und `view` zu
`POLICY_UNAVAILABLE`, außer `TransactionFailed` und `ScopeViolation`.

Fälle, je mit einem Stand, dessen `digest` zum Inhalt passt, und beiden Reihenfolgen. Bei „davor“ weist der Leser einen
anderen Verstoß vor der Operation ab, bei „danach“ steht die Operation zuerst:

- N-1, Regelpakete: Bei „davor“ führt der Schritt den Befehl `FREMD`, den die Komposition nicht kennt, mit `dateAdd` im
  Feldausdruck. Bei „danach“ steht vor diesem Prozess eine Regel mit `dateAdd` in `when`. Die Fälle heißen
  `RuleStandsLoadCheckTest` „nicht zugelassene Operation neben anderem Verstoss wird mit Stand abgewiesen“ (aktiv und
  referenziert), `ProcessKernelTest` „eine nicht zugelassene Operation neben anderem Verstoss wird mit Stand
  abgewiesen“ und `RuleActivationRejectionTest` „nicht zugelassene Operation neben anderem Verstoss wird beim Laden mit
  Stand abgewiesen“. Ohne Operation ist derselbe Befehl nicht ladbar (Kontrolle in den ersten beiden Fällen). Ein
  Literal, dessen Wert die Form einer Operation hat, ist nicht ladbar (`RuleStandsLoadCheckTest`).
- N-1, Modell: Bei „davor“ hat das Ziel einer Regel ohne Relationsfrage die Bedingung `dateAdd`. Bei „danach“ steht die
  Regel mit `dateAdd` vor einer Regel mit nicht registriertem Typ. Fall `TenantModelPolicyTest` „nicht zugelassene
  Operation neben anderem Verstoss wird mit Stand abgewiesen“, mit `decide` und `mutationModel`.
- N-3 und NV-3, Katalog: Das Lesen der Schlüssel wirft `PERSISTENCE_UNAVAILABLE`, eine Ladeabweisung eines fremden
  Stands oder eine `IllegalArgumentException`. `standContent` meldet dann den Code bzw. die Ausnahme ohne Stand, und
  die Aktivierung des Nachfolgers erfasst keinen Ladevorgang. Fall
  `FreigabenachweisTest` „Ausnahme eines anderen Vertrags beim Laden traegt keinen Stand“.
- N-3, Guard: `lockAssignments` und `view` werfen je `RejectedModelLoad`, `OWN_ADVANTAGE_REJECTED` und
  `IllegalStateException`, dazu `TransactionFailed` und `ScopeViolation`. Fall `RightsChangeGuardTest` „Ausnahme beim
  Bilden der Sicht ist POLICY_UNAVAILABLE ohne Stand“.

Der Fall im `RightsChangeGuardTest` ist erweitert. Kein Fall zieht um und keiner fällt weg.

Gesehen rot, je Mutation an `d1b4e7821` in einer Wegwerfkopie, jede rot. Die Mutation am Literal lief
mit dem Literal-Fall des Folge-Commits:

- Erster Verstoß entscheidet bei den Regelpaketen (`PackageLoad` ohne Suche) → N-1 an `RuleStands`, `ProcessKernel`
  und am Katalog.
- Erster Verstoß entscheidet beim Modell (`checkedActive` ohne Suche) → N-1 am Modell.
- Suche allein in `rules` → N-1 an den drei Stellen der Regelpakete.
- Suche liest auch den Wert eines Literals → Literal-Fall in `RuleStandsLoadCheckTest`.
- `checkedLoad` gibt jeder `BlfException` den Stand → N-3 am Katalog.
- Lesen der Schlüssel reicht eine Ladeabweisung durch → N-3 am Katalog.
- `open` ruft `lockAssignments` ungeschützt, `open` fängt nur `BlfException`, `open` verschluckt
  `TransactionFailed` → N-3 am Guard.
- An `81d97eb9b`: `checked` gibt einer `IllegalArgumentException` den Stand → N-3 und NV-3 am Katalog
  (`FreigabenachweisTest`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält slice-331 nicht `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Angabe `rejectedStand` braucht eine Änderung am Typ des
  Ergebnisses von `PolicyPort` in `blf-api`, die über einen kleinen Vertragsschnitt hinausgeht; dann teilt der Planner.
- `in-progress` → `open` (blockiert): [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) hält
  `in-progress/` und ändert dieselbe Prüfung des Stands; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zählt die Festlegung `packageId`, `version` und Form nicht zur Prüfung beim Laden, bleibt ein solcher Stand ohne
  Audit-Ereignis; die Entscheidung nennt das ausdrücklich, statt es dem Code zu überlassen.
- Der Implementer-Lauf vom 2026-12-17 fand die Festlegung nicht vor (`SPEC-041` d) nennt weiterhin `digest`,
  `installationId`, `scope` und die Unterschriften). Gebaut sind die Zellen, die der Wortlaut trägt (L1, S1 bis S5);
  L2 bis L5 warten auf den Architect. Fällt die Festlegung für „zählt dazu“, baut der Weg in `checkedActive` dort
  ebenfalls `RejectedModelLoad`; die Fälle L2 bis L5 prüfen dann `rejectedStand`.
- `make gates` endete auf `3ac96efe8` und `c9c13e44f` in `make coverage-check` mit `fremde-kennung` für
  `PostgresOutboxStore` (Messdatei `d4fd3b3faa317bc5`, übersetzte Klasse `68ad8e6dd5aa6348`), auch nach Löschen des
  Build-Verzeichnisses von `blf-persistence-postgresql`. Der Diff berührt das Modul nicht; die frisch übersetzte Klasse
  ist in den Worktrees von slice-380 und slice-454 bytegleich. Träger der Ursache:
  [slice-486](../open/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md).
  Stand nach dem Merge von `main` (`64eaa31d3`, Commit `b9313fe50`): Stempel und Messdatei von
  `test-blf-persistence-postgresql-jdk21` waren die von `main`. Die Nacharbeit 4 ändert `blf-model` und damit den
  Eingang der Einheit; `make gates` auf `4bc474b50` fuhr sie mit `PASS` und schrieb Stempel und Messdatei (Commit
  `7acaa8783`), `make coverage-check` ohne `fremde-kennung`. Ausgang: entfallen.
- Festlegung (Architect, 2026-12-17): Die Zellen L2 bis L5 gehören zur Prüfung beim Laden und tragen `rejectedStand`.
  Begründung und Nacharbeit stehen in §3 unter „Festlegung des Architects“. Die beiden Punkte darüber, Audit-Lücke und
  wartende Zellen, haben damit ihren Weg. Ihren Ausgang bekommen sie an der Closure.
- **Im Slice geschlossen (Planänderung 2026-12-17, §1):** `ModelRightsChangeGuard.outcome`
  behält `POLICY_LIMIT_EXCEEDED` und
  `OWN_ADVANTAGE_REJECTED` aus **jeder** `BlfException`. `SPEC-388` Nr. 1 a) sagt aber: „Eine Ausnahme beim Lesen durch
  die Mandantensicht oder durch die übrigen Verträge der Prüfung … ergeben `Reject(POLICY_UNAVAILABLE)`, wie bei
  `decide`“. Wirft die Sicht oder ein anderer Vertrag (`EffectiveRoleSource`, `PlannedRelationSource`,
  `RestrictedRelationSource`, `CalculatedValuePreview` außer `LimitExceeded`) eine `BlfException` mit einem dieser
  Codes, behält der Guard ihn. Das ist ein Defekt gegen den Wortlaut, derselbe wie S2 bei `decide`. Seine Schwere ist
  gering:
  - Das Ergebnis bleibt `Reject`, die Prüfung schließt also sicher.
  - `SPEC-382` Nr. 7 behandelt beide Codes bei der Wiederholung gleich.
  - Im ausgelieferten Bestand wirft keine Sicht und kein Vertrag einen der beiden Codes (`grep` über die
    Hauptquellen: nur die Auswertung, der eigene Vergleich `MutationModelComparison` und der Guard selbst).

  Abweichen würden allein `reasonCode` und die Fehlerkennung bei einem anderen Adapter. Weg wie bei `decide`: Die
  eigenen Grenzen des Guards (Zeilen mit `BlfException(POLICY_LIMIT_EXCEEDED)` für Aufwand und Vorschau) und der
  Vorteil werfen eigene interne Typen, und `outcome` behält den Code allein für sie und für `PolicyLimitExceeded`.
  Diesen Weg nimmt der Slice; Zelle G1 in §3.
- **F-4 aus dem Code-Review und F-1 der Verifikation (Architect, 2026-12-17), aufgelöst durch Festlegung:**
  Regelpakete und Modell ordneten eine Abweisung des Lesers bei nachgewiesenem `digest` verschieden ein, und zwei
  Ladestellen der Regelpakete prüften die Form nicht. Entschieden ist eine Teilung am Wortlaut des Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete). Eine nicht
  zugelassene Operation wird beim Laden abgewiesen und auditiert, auch bei passendem `digest`. Die übrige Prüfung des
  Inhalts und die der Typen machen den Stand nicht ladbar, ohne Audit. Das gilt für Regelpakete und Modell gleich,
  und die Form wird an jeder Ladestelle geprüft. Die Fassung vom selben Tag, die auch die Operation ohne Audit ließ,
  verengte das Lastenheft und ist ersetzt. Ein Change Request ist nicht nötig. Begründung und Nacharbeit 4 stehen in
  §3 unter „Festlegung des Architects zu F-4“. Ausgang an der Closure: eingetreten und geschlossen, wenn die Fälle (O),
  (U) und (F) und die Mutationen belegt sind.
- **Grenze aus der Nachschau N-2:** Eine `BlfException` mit `OWN_ADVANTAGE_REJECTED`, die ein Befehl durchreicht,
  beendet den Schritt in `ProcessKernel`, obwohl `SPEC-401` Nr. 3 e) sie als gescheiterten Versuch führt (§3,
  Abschnitt zu Review F-1). Träger ist slice-530, der die Auswahl der auslösenden Einträge anlegt und mit der Closure
  von slice-380 angelegt wird. Ausgang: weiter offen, mit Träger.
- **Rest der Klasse aus der Nachschau N-3:** `Rejection.unless` im Katalog erfasst jede `RejectedRulePackageLoad` und
  `RejectedModelLoad` aus seinem Block als Ladevorgang. Den Stand bringen jetzt allein `checkedLoad`, `activeModel`
  und die Prüfung des Modells dorthin. Das Lesen der Schlüssel ist abgefangen. Im Block bleiben `RecordStore`,
  `AuditWriter` und `TenantAllowlist.ordered`. Keiner von ihnen lädt einen Stand, und kein Adapter im Bestand erzeugt
  die beiden Typen. Die Fänger derselben Typen in `blf-engine` und `blf-security` (`ObjectTransactions`,
  `RecalculationRunner`, `RuleActivationWork`, `ObjectComponent`, `DefaultAuthorizationStep`) liegen außerhalb der
  Ladestellen dieses Slices. Ausgang: weiter offen, Träger
  [slice-531](../in-progress/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md);
  die
  Closure legt ihn für dieses Fangmuster an.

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

**Belege.** Code-Review: [Report](../../../reviews/2026-12-17-slice-376-review.md) in `9bb88e858` (drei MEDIUM,
merge-blockierend), Nachschau in `a8abd5a8d` (ein MEDIUM blockierend, N-1; N-2 als Grenze, N-3 als Nacharbeit). Die
Nachschau prüft auch die Spec-Commits des Architects: `e341e915d` (Prüfung beim Laden umfasst Form, Paket und
Version, `SPEC-041` d)), `55e7374f5` (erste Festlegung zu F-4, als Verengung abgelöst) und `ce63dbbb7` (Festlegung zu
F-4 neu gefasst). Verifikation: [Bericht](../../../reviews/2026-12-17-slice-376-verifikation.md) in `11dfb052e` (zwei
MEDIUM blockierend), Nachverifikation in `fcdd78dcd` (N-1 und N-3 geschlossen, NV-1 blockierend, NV-2 bis NV-5 nicht).
Danach hat der Implementer NV-1 bis NV-4 geschlossen (`81d97eb9b` bis `8df09e51d`): NV-1 mit den Stempeln aus
`make integration-test` in `a3fce1e35`, NV-2 mit dem KDoc an `readPolicyExpression`, NV-3 im Slice mit Fall und
Mutation, NV-4 mit dem nachgezogenen Abschnitt „Boundary und Negative der Bezüge“.

**Nacharbeit nach der Nachverifikation, in der Closure gelesen.** Die Nacharbeit war klein und hat eine Mutation.
Deshalb hat der Planner sie selbst gegen die Befundtexte gelesen und keine weitere Nachschau angefordert:

- NV-2: Das KDoc „Gleiches Ausdrucksformat …“ steht in `81d97eb9b` vor `readPolicyExpression`, nicht mehr vor
  `containsForeignOperation`. Geschlossen.
- NV-3: `checkedLoad` und `activeModel` laufen über dieselbe Hilfsfunktion `checked`. Allein `LoadCheckFailed` bekommt
  den Stand. Den Fang der `IllegalArgumentException` gibt es nicht mehr, `ScopeViolation` erreicht den Aufrufer
  dadurch unverändert, und beide Stellen nehmen einer fremden `RejectedRulePackageLoad` und `RejectedModelLoad` den
  Stand. Damit ist auch der zweite Teil des Befunds geschlossen (bisher nahm jede Stelle nur eine der beiden Arten
  den Stand). Den Fall trägt `FreigabenachweisTest` „Ausnahme eines anderen Vertrags beim Laden traegt keinen Stand“,
  erweitert um eine `IllegalArgumentException` beim Lesen der Schlüssel. Der Befund schlug als Fall einen
  `RecordStore` vor, der die Ausnahme wirft. Der Fall nutzt die Allowlist, und beide liegen im selben Block von
  `checked`. Nach Lesung des Codes wandelt die Prüfung beim Laden eine unlesbare Unterschrift oder einen unlesbaren
  Nachweis selbst in `LoadCheckFailed` um (`ReceivedApproval.parse`, `verified`). Der Wegfall des Fangs nimmt also
  keinem manipulierten Stand das Audit. Mutation „`checked` gibt einer `IllegalArgumentException` den Stand“ an
  `81d97eb9b` rot (§3, Commit `eff9e4e49`). Gelesen: Unter der Mutation wirft `load(first)` eine
  `RejectedRulePackageLoad`, und `assertThrows<IllegalArgumentException>` schlägt fehl. Selbst gefahren hat der
  Planner sie nicht. Geschlossen.
- NV-4: „Boundary und Negative der Bezüge“ in §3 nennt für `canonical` und die Schlüssel jetzt den geänderten Typ der
  Abweisung (`LoadCheckFailed`, `keys`). Code und Ergebnis der Prüfung bleiben. Geschlossen.
- NV-5 (INFO), *hingenommen mit Grund*: Die Suche nach fremden Operationen wertet jedes Objekt mit `op` unter `rules`
  und `processes`, auch an einer Stelle, die kein Ausdruck ist. Ein solcher Inhalt wird mit Audit abgewiesen statt als
  „nicht ladbar“. Abgewiesen wird er in beiden Fassungen. Ein Stand mit nachgewiesenem `digest` erreicht die Stelle
  nur, wenn eine spätere Fassung des Formats ein Feld wegnimmt. Die Änderung des Formats ist ein eigener Vorgang mit
  eigener Prüfung beim Laden.

**DoD.** Liefer-Punkte 1 bis 3 und der Haken „Tags“ stützen sich auf die Verifikation und die Nachverifikation, die
die Nacharbeit 4 und N-1 und N-3 als geschlossen bestätigen. Dazu kommt NV-3 oben. `make gates` endete nach dem Merge
von `main` (`b16663478`) mit Exit 0, die Stempel stehen in `72c959f49`. Auf dem Commit dieser Notiz läuft es erneut
(`.harness/state/gates-passed.head`). Offen bleibt allein die Prüfung der Paarungen durch die Wellen-Closure.

**Merge von `main`.** `b16663478` holt slice-380 und den übrigen Stand von `main` herein. Die Konflikte lagen in
`ProcessKernel.executeCommand`: Die Sperrart des Befehls aus `main` steht vor dem Befehl, und der Befehl läuft in
`stepSource` aus diesem Slice. `commandModes` bleibt außerhalb, als Vertrag ohne Code und Stand nach der Tabelle zu
Review F-1. Weitere Konflikte lagen im Testhelfer `kernel()` und in der Historie der Spezifikation (beide Seiten
behalten). Bei Stempeln und Matrix gilt die Seite von `main`, beide sind danach neu erzeugt. Mit dem Merge kam
`ObjectProcessRelationCommands.checkActiveModel` dazu, ein weiterer Fang von `RejectedModelLoad` außerhalb der
Ladestellen. Ihn trägt slice-531.

**Integration.** `make stempel-check` nannte nach dem Merge die Stempel von `integration-blf-archive-postgresql`,
`integration-blf-persistence-postgresql` und `integration-open-iam-connector-keycloak` ungültig.
`make integration-test` lief auf `72c959f49` mit Exit 0: fünf Einheiten `PASS`, drei davon gelaufen,
`ddl-blf-archive-postgresql` als Stichprobe. Die Stempel stehen in `4e9a114b6`. Danach erzeugte
`make spec-abdeckung` die Matrix mit Exit 0 und ohne Befund neu (`cae146b03`). Auf `cae146b03` nennt
`make stempel-check` keine Einheit ohne gültigen Stempel (Exit 0).

**E2E.** Der Diff gegen `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, nichts am Rahmen nach `SPEC-513` Anm. 6 Satz 3 (unter anderem Gradle-Dateien der Wurzel,
`gradle/`, `tools/repo/`, `Makefile`, `*.mk`) und keines der Skripte der E2E-Targets. Geändert sind Haupt- und
Testquellen unter `blf/` sowie Dateien unter `spec/`, `docs/` und `stempel/`.
Nach Nr. 6 b) fährt ein Diff ohne Auslöser keines.

**Ausgang der Risiken aus §6.**

- Audit-Lücke, falls `packageId`, `version` und Form nicht zur Prüfung beim Laden zählen: *entfallen*. Die Festlegung
  `e341e915d` zählt sie dazu, und L2 bis L5 tragen `rejectedStand` (Fälle in `TenantModelPolicyTest`, Mutationen in
  §3).
- Implementer-Lauf ohne Festlegung, L2 bis L5 wartend: *entfallen*. Die Festlegung kam vor dem Code dieser Zellen,
  gebaut in `64bb7f0af`.
- `fremde-kennung` in `make coverage-check`: *entfallen*, wie in §6 belegt (`7acaa8783`). Die Ursache trägt weiter
  [slice-486](../open/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md).
- Festlegung des Architects zu L2 bis L5: *eingetreten*, im Slice geschlossen (slice-376). Sie gab den beiden ersten
  Punkten ihren Weg.
- Codes von `ModelRightsChangeGuard.outcome`: *eingetreten*, im Slice geschlossen (slice-376). Zelle G1, Mutationen in
  §3.
- F-4 des Code-Reviews und F-1 der Verifikation: *eingetreten*, im Slice geschlossen (slice-376). Die Fälle (O), (U)
  und (F) und ihre Mutationen stehen in §3, dazu N-1 mit beiden Reihenfolgen.
- Grenze aus der Nachschau N-2: *weiter offen*, Träger
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md).
- Rest der Klasse aus der Nachschau N-3: *weiter offen*, Träger
  [slice-531](../in-progress/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md),
  mit
  dieser Closure angelegt und in [wave-004-kern](../wave-004-kern.md) §4 und §5 eingetragen. Er führt die sieben
  Fangstellen mit je einem Fall und einer Mutation.

**Lerneintrag.**

- *Benannte Spec-Lücke, geschlossen:* `SPEC-041` d) sagte nicht, ob `packageId`, `version`, Form und Lesbarkeit zur
  Prüfung beim Laden gehören. Der Architect hat es in `e341e915d` als Lesart zu
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) festgelegt.
- *Festlegung gegen den Wortlaut korrigiert:* Die erste Festlegung zu F-4 (`55e7374f5`) fasste die Prüfung beim Laden zu
  eng. Jede Abweisung des Inhaltslesers bei nachgewiesenem `digest` wurde „nicht ladbar ohne Audit“, auch eine nicht
  zugelassene Operation. Das Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) verlangt für
  „einen nicht zugelassenen Operator“ beim Laden Ablehnung und Audit, ohne Bedingung an den `digest`. Die
  Verifikation stellte die Frage gegen den Wortlaut. Der Architect fasste die Festlegung in `ce63dbbb7` neu: Die
  Operation wird mit Audit abgewiesen, die übrige Prüfung ohne.
  Ein Change Request war nicht nötig, denn das Lastenheft verlangte nur mehr als die erste Fassung. Die Lehre: Eine
  Lesart, die einen Ausgang des Lastenhefts an eine Bedingung knüpft, wird je Kriterium gegen dessen Wortlaut gelesen,
  bevor sie in die Spezifikation geht. Gezählt in `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein`.
  Die Klasse erreicht damit 3× und geht an die Steering-Loop-Einträge der Closure von
  [wave-004-kern](../wave-004-kern.md).
- *Wiederkehr, gezählt:* Die Klasse „Code einer fremden Ausnahme übernommen“ kehrte in drei Runden wieder (F-1, N-3,
  NV-3). Jede Runde schloss die gemeldeten Typen, nicht alle Fänge der Stelle. Die dritte Runde schloss die Klasse an
  den Ladestellen ganz. Den Rest außerhalb trägt slice-531 mit einer Matrix aller Stellen vor dem ersten Fall.

**Beobachtungs-Register.** `evidence/slice-376.md` angelegt in:

- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (Code einer fremden Ausnahme übernommen: S2, G1, F-1, N-3,
  NV-3), damit 2×;
- `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (F-1, N-3, NV-3), verkörpert;
- `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (erste Festlegung zu F-4), damit 3×;
- `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (Lesart und Bestand ordnen dieselbe Abweisung verschieden ein: F-4
  des Reviews, F-1 der Verifikation zur Form; die Tabelle „Geschlossene Menge“ führte zwei Ladestellen als „passt“),
  verkörpert.

Es gibt keine neue Klasse. Mit diesem Slice erreicht allein
`BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` 3×. Ohne eigenen Eintrag bleiben NV-1, das die
Regel seit slice-384 schon trägt (Stempel der Integration an der Closure), NV-2 und NV-4, beide behoben, und NV-5, oben
hingenommen.

**Folge-Slice:**
[slice-531](../in-progress/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md),
eingetragen in [wave-004-kern](../wave-004-kern.md) §4 und §5.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — der Digest war eine Zusage, die als Lücke stand; Paket,
Version und Form prüft der Architect gegen den Wortlaut, bevor sie Lücke heißen; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.
