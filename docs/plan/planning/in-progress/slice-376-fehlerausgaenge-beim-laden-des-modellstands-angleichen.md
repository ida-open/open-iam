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

- [ ] Festlegung: Eine Entscheidung des Architects legt in `SPEC-041` d) oder `SPEC-382` Nr. 1 b) fest, ob `packageId`,
      `version` und kanonische Form zur Prüfung beim Laden zählen und `rejectedStand` tragen, mit Zeile in der
      Historie; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit der Stelle in `Schärft:`.
- [ ] Laden: Fälle in `TenantModelPolicyTest` je Prüfung der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): „passt“
      wertet aus, „passt nicht“ ergibt `FAILED` mit der Kennung nach `SPEC-382` Nr. 1 b) und `rejectedStand` (der
      `digest` immer, die übrigen nach der Festlegung). Der Code folgt.
- [ ] Ausfall der Sicht: Fälle je Kennung der Matrix ergeben `FAILED` mit `POLICY_UNAVAILABLE`; die Probe aus
      slice-330 §6 ist rot, jedes Glied der geänderten Bedingung ist einzeln mutiert in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `blf/core/blf-engine/src/main/` (`RuleStands`), `blf/core/blf-process/src/main/` (`ProcessKernel`), `blf/core/blf-catalog/src/main/` (`PackageContentReader`, `RulePackageCatalog`) | update | Abweisung des Lesers nach dem Umschlag ist nicht ladbar, ohne Audit (Festlegung zu F-4, Nacharbeit 4) |
| `blf/core/blf-engine/src/test/`, `blf/core/blf-process/src/test/`, `blf/core/blf-catalog/src/test/` | update | je ein Fall der Festlegung zu F-4 |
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
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
(ein manipulierter Stand wird nicht ausgewertet): L1 bis L5 je ein Fall, rot, wenn der Stand ausgewertet würde.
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

| Stelle | Prüft L2 bis L5 heute | Abweisung des Lesers nach dem Umschlag heute (L6, Festlegung zu F-4) | Ausgang |
|---|---|---|---|
| `PackageContentReader.canonical` (Katalog: `activeModel`, `modelCandidate`, `standContent`) | Hash der gespeicherten Bytes gegen `digest`, Unterschriften; kanonische Form folgt daraus | liest nicht | passt; Kopf und Kennungen prüft der Leser (`RuleStandContent`: „der Leser prüft den Digest“) |
| `PackageContentReader.regular` (Aktivierung, `activationStand`, Abhängigkeitsgraph) | Lesbarkeit, `digest`, `packageId`, `version` → `RULE_PACKAGE_INTEGRITY_FAILED` | `RULE_PACKAGE_INTEGRITY_FAILED`, über `checkedLoad` `RejectedRulePackageLoad` mit Audit | L2 bis L5 passt; L6 **Nacharbeit 4**, allein ohne `activating` |
| `RuleStands.verify` (Regelpakete in `blf-engine`) | Lesbarkeit, `digest`, `packageId`, `version` → `RejectedRulePackageLoad` | `RejectedRulePackageLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und Audit; Typen schon `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand | L2 bis L5 passt; L6 **Nacharbeit 4** |
| `TenantModelPolicy.checkedActive` (`decide`, `activeReadReferences`, `mutationModel`, `ModelRightsChangeGuard.open`) | nur `digest` mit Stand; L2 bis L5 als `PackageFormatException` | `PackageFormatException` ohne Stand | L2 bis L5 **Nacharbeit 1**; L6 passt |
| `ProcessKernel.definitions` (`blf-process`) | Lesbarkeit und `digest` mit Stand; `packageId` und `version` nicht | `RejectedRulePackageLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und Audit | L2 bis L5 **Nacharbeit 2**; L6 **Nacharbeit 4** |
| `TenantModelPolicy.checkCandidate` | Prüfung vor der Aktivierung, nicht beim Laden | Prüfung vor der Aktivierung | außerhalb (§1, slice-360) |

Die Spalte zu L6 trägt den Befund F-4 aus dem Code-Review; „Umschlag“ ist, was `PackageEnvelope.read` prüft, mit dem
Abgleich von `digest`, `packageId`, `version` und Form.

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

### Festlegung des Architects zu F-4 (2026-12-17)

**Befund:** Die Lesart in `SPEC-041` d) nimmt die übrige Prüfung des Inhalts aus der Prüfung beim Laden heraus, und
der Modellpfad folgt ihr (L6). Die drei Stellen der Regelpakete machen dagegen aus jeder `PackageFormatException` von
`RulePackageReader.read` eine Abweisung mit `RULE_PACKAGE_INTEGRITY_FAILED` und Audit, auch bei nachgewiesenem
`digest`.

**Entscheidung: (b), die Regelpakete folgen der Lesart.** `SPEC-041` d) nennt jetzt den Ausgang: Scheitert bei
nachgewiesenem `digest` die übrige Prüfung des Inhalts, auch gegen die registrierten Ereignistypen und Befehlsfelder,
oder die der Typen, ist der Stand nicht ladbar. Das ergibt `RULE_SNAPSHOT_UNAVAILABLE` wie nach `SPEC-463` Nr. 5, beim
Modell `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`, und kein Ereignis nach i). Das ist keine neue Lesart.
Die Lesart zu [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
bleibt, wie sie ist. Neu ist allein die technische Festlegung des Codes für den Fall, den sie ausnimmt. Gründe:

- **Lastenheft:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  Negative verlangt Abweisung und Audit für ein „nach Freigabe manipuliertes“ Paket. Bei nachgewiesenem `digest` haben
  Katalog und Unterschriften die gespeicherten Bytes als die freigegebenen belegt. Scheitert danach der Leser, hat sich
  das Umfeld geändert: Komposition, Snapshots oder Leser. Abgewiesen wird in jeder Fassung. (b) nimmt dem Audit allein
  ein Ereignis `RULE_PACKAGE_INTEGRITY_FAILED`, das eine Manipulation meldet, wo keine ist.
- **Spezifikation:** `SPEC-005` Nr. 3 trennt schon „nicht ladbar“ (`RULE_SNAPSHOT_UNAVAILABLE`) von der gescheiterten
  Prüfung beim Laden (`RULE_PACKAGE_INTEGRITY_FAILED`). `SPEC-463` Nr. 5 gibt den Typen denselben Code ohne Audit, und
  `RuleStands.verify` folgt dem für die Typen schon heute.
- **Gegen (a):** Der Modellpfad liest Form und Typen in einem Durchgang (`ModelPackageReader`), mit demselben Code
  `RULE_PACKAGE_REJECTED`. Trügen alle seine Abweisungen `rejectedStand`, würde ein geänderter Snapshot im Modell als
  Manipulation auditiert, bei den Regelpaketen aber nicht (`SPEC-463` Nr. 5). Die Ungleichheit wäre also nur
  verschoben. Sie zu vermeiden hieße, den Leser des Modells nach Form und Typen zu teilen, und das ist mehr Bestand
  als (b).
- **Gegen (c):** Es gibt keinen Unterschied in der Sache. Beide Leser hängen am Umfeld: der der Regelpakete an den
  Deklarationen der Komposition, der des Modells an den Snapshots.
- **Bestand:** (b) ändert an drei Stellen nur die Grenze. Den Umschlag prüft weiter `PackageEnvelope.read` mit dem
  Abgleich, genau wie `checkedEnvelope` im Modellpfad. Den Inhalt liest danach die vorhandene Überladung
  `RulePackageReader.read(envelope, declarations)`, und der Code ist an zwei der drei Stellen schon in Gebrauch.

**Keine ADR:** Es gibt keinen neuen Port und keinen neuen Typ, und keine Accepted-ADR widerspricht.

**Nacharbeit 4 für den Implementer** (Planänderung über §1 hinaus: `blf-engine` und `blf-catalog`; Zeilen in der
Datei-Tabelle oben):

1. `RuleStands.verify`: zuerst `PackageEnvelope.read`. Eine `PackageFormatException` daraus und eine Abweichung von
   `digest`, `packageId` oder `version` bleiben `RejectedRulePackageLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED`. Danach
   `RulePackageReader.read(envelope, declarations)`: Eine `PackageFormatException` daraus wird
   `BlfException(RULE_SNAPSHOT_UNAVAILABLE)` ohne Stand, wie beim Scheitern von `RuleChecker.check` drei Zeilen tiefer.
2. `ProcessKernel.definitions`: dieselbe Teilung. Das Lesen des Inhalts scheitert mit
   `BlfException(RULE_SNAPSHOT_UNAVAILABLE)` wie bei „Stand fehlt“, nicht mit `RejectedRulePackageLoad`.
3. `PackageContentReader.regular`: dieselbe Teilung. Ohne `activating` scheitert das Lesen des Inhalts mit
   `BlfException(RULE_SNAPSHOT_UNAVAILABLE)`. Mit `activating` bleibt es, wie es ist, denn das ist die Prüfung vor der
   Aktivierung und kein Laden. `RulePackageCatalog.checkedLoad` reicht eine `BlfException` mit
   `RULE_SNAPSHOT_UNAVAILABLE` unverändert durch, statt sie zu `RejectedRulePackageLoad` zu machen. Der Katalog wirft
   den Code an keiner anderen Stelle (`grep` über `blf-catalog/src/main`).
4. Fälle, je Stelle einer, alle mit einem Stand, dessen `digest` passt und dessen Inhalt der Leser abweist. Ein Weg
   dazu: ein Prozess mit einem Ereignistyp, den die `ProcessDeclarations` des ladenden Bausteins nicht führen.
   Erwartet wird `BlfException` mit `RULE_SNAPSHOT_UNAVAILABLE` und keine `RejectedRulePackageLoad`. Im Katalog geht
   der Fall über `activationStand` oder einen anderen Weg mit `checkedLoad`. Jeder Fall ist unter dem alten Verhalten
   rot, weil dort `RejectedRulePackageLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` kommt. Tags:
   `@spec SPEC-041 d)` und `@spec SPEC-463 Nr. 5`.
5. Mutation je Stelle in einer Wegwerfkopie: Die Abweisung des Inhaltslesers wird wieder `RejectedRulePackageLoad` mit
   `RULE_PACKAGE_INTEGRITY_FAILED`, dann ist der neue Fall rot. Dazu je Stelle die Gegenrichtung: Eine Abweisung des
   Umschlags wird `RULE_SNAPSHOT_UNAVAILABLE`, dann ist ein bestehender oder ein neuer Fall rot (unlesbarer Inhalt oder
   `formatVersion` wie L5). Ein bestehender Fall, der für einen Inhalt mit passendem `digest` und abgewiesenem Leser
   `RULE_PACKAGE_INTEGRITY_FAILED` erwartet, folgt der neuen Fassung. Sein Umzug steht in „Fall → Ziel“.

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
  [slice-486](../open/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md). Im Zweig
  sind die beiden Dateien des Stempels `test-blf-persistence-postgresql-jdk21` entfernt, damit `make gates` die Einheit
  fährt und Stempel und Messdatei aus dem Lauf schreibt (`AGENTS.md` §3.8).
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
- **F-4 aus dem Code-Review (Architect, 2026-12-17), aufgelöst durch Festlegung:** Regelpakete und Modell ordneten eine
  Abweisung des Lesers bei nachgewiesenem `digest` verschieden ein. Die Regelpakete auditierten sie als
  `RULE_PACKAGE_INTEGRITY_FAILED`, das Modell nicht. Entschieden ist (b): Die Regelpakete folgen der Lesart, und
  `SPEC-041` d) nennt den Ausgang „nicht ladbar“ mit `RULE_SNAPSHOT_UNAVAILABLE` ohne Audit, für beide gleich. Die
  Tabelle „Geschlossene Menge“ führt die drei Stellen der Regelpakete mit Nacharbeit 4. Begründung und Nacharbeit
  stehen in §3 unter „Festlegung des Architects zu F-4“. Ausgang an der Closure: eingetreten und geschlossen, wenn die
  Fälle und Mutationen aus Nacharbeit 4 belegt sind.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — der Digest war eine Zusage, die als Lücke stand; Paket,
Version und Form prüft der Architect gegen den Wortlaut, bevor sie Lücke heißen; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.
