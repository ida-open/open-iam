# Slice slice-191: Isolationsfälle `ISO-*` der Verträge mit Daten nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 · `SPEC-388` Nr. 1

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-191

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die sechs Verträge mit Daten aus `SPEC-388` Nr. 1, die im Code nicht stehen — `RightsChangeGuard`,
`PolicyModelCompiler`, `CalculatedValuePreview`, `EffectiveRoleSource`, `PlannedRelationSource` und
`ResponsibilitySource` —, sind in `blf-api` bzw. den Port-Modulen der Spezifikation deklariert, haben je ein Testdouble,
und die Isolationsfälle `ISO-*` aus `SPEC-304` Nr. 1 laufen im Gerüst von `slice-134` je Vertrag in zwei Mandanten A und
B, grün gegen ein vertragskonformes Double und rot gegen eines, das Mandanten vermischt.

**Herkunft:** [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md),
§3 „Benannt statt gebaut“, Review F-2 (a) und Verifikation V-3. `SPEC-304` Nr. 1 verlangt die Fälle für „die Verträge
nach `SPEC-388` Nr. 1“; `slice-163` führt allein die Ports der Policy (`PolicyPort`, `PolicyDataSource`,
`SystemRoleProvider`, `CursorKeyProvider`). Geprüft vor dem Schnitt: `slice-073` (ausgelieferte Policy) nennt keinen der
sechs und schließt die Vertragsfälle des Policy-Ports ausdrücklich aus; kein anderer Slice in `open/`, `next/` und
`in-progress/` nennt einen von ihnen.

Welche `ISO-*` je Vertrag anwendbar sind, bestimmt der Slice gegen `SPEC-304` Nr. 1 und `SPEC-388` Nr. 1 wie `slice-163`
es für die vier Ports getan hat: Der Fall gilt, wo der Vertrag Datensätze liest oder ändert; wo die Tabelle nichts
ableiten lässt, steht eine Lücke beim Architect, kein erfundener Fall.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Verträge in `blf-policy`, `blf-engine` und `open-iam-access` — `wave-004-kern` und `wave-005-iam`;
  hier stehen Deklaration, Double und Fälle.
- Die vier Ports der Policy —
  [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md).
- `PolicyQueryPort` — steht weder in der Liste von `SPEC-304` Nr. 1 noch in der Tabelle von `SPEC-388` Nr. 1; ob die
  Isolationsfälle ihn aufnehmen, entscheidet der Architect zu Nr. 11 von `slice-182`, dort steht auch der Träger.
- Eine Signatur, die `SPEC-388` Nr. 1 offen lässt — sie steht als Lücke beim Architect; der Slice erfindet keine.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die sechs Verträge sind mit den Operationen deklariert, die `SPEC-388` Nr. 1 nennt (`open`/`check` des
      `RightsChangeGuard`, Prüfung und Prüffälle des `PolicyModelCompiler`, Vorschau, wirksame Rollen, vorgemerkte
      Beziehungen, Verantwortliche); jede Operation trägt `tenantId`.
- [ ] Je Vertrag sind die anwendbaren Fälle `ISO-*` benannt (mit Begründung gegen `SPEC-304` Nr. 1) und laufen grün
  gegen ein vertragskonformes Double und rot gegen eines mit Verletzung; sie stehen in der Soll-Liste von
  `ContractGateTest`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` (neu: `PlannedChange`, `RightsChangeGuard`, `PolicyModelCompiler`, `CalculatedValuePreview`, `AccessSources`; letztere Datei führt `EffectiveRoleSource`, `PlannedRelationSource`, `ResponsibilitySource`) | neu | Deklaration der sechs Verträge nach `SPEC-388` Nr. 1; `blf-api` führt sie (Zeile „Verträge in `blf-api`“), `blf-testing` ist damit ihr Testkit (`SPEC-299` Nr. 2) |
| `blf-testing` (`main`: je Vertrag ein Kontrakt mit Subject und Mitteln des Aufrufers, dazu `ContractEntries`) | neu | `RightsChangeGuardContract`, `PolicyModelCompilerContract`, `CalculatedValuePreviewContract`, `EffectiveRoleSourceContract`, `PlannedRelationSourceContract`, `ResponsibilitySourceContract`; je Fall `ISO-*` (siehe Anwendbarkeit); `ContractEntries` vergleicht Einträge als Menge, je einmal |
| `blf-testing` (`test`: neue Doubles `MemoryAccessSources`, `MemoryRightsGuard`, `MemoryModelCompiler`, `MemoryPreview`; `MemoryPolicySystem`, `PolicyMemoryContracts`) | neu / update | ein vertragskonformes Double je Vertrag; die Fabriken kommen additiv zu `MemoryPolicySystem`, die Einstiege additiv in die Map von `PolicyMemoryContracts` |
| `blf-testing` (`test`: `PolicyDefect`, `PolicyViolationTest`) | update | Verletzungen je Fall und die Menge der roten Fälle je Verletzung; additiv am Ende der Listen |
| `blf-testing` (`test`: `ContractGateTest`) | update | Soll-Liste je Port; eine additive Zeile je Vertrag |
| `harness/README.md` | update | Zeile `make contract-test` (`AGENTS.md` §4): Zelle „Vertrag“ nennt die Verträge nach `SPEC-388` Nr. 1; Bindung um [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Nicht berührt, obwohl der Plan es erwog: `open-iam-testing` (die Spalte „Umsetzung“ sagt, wer den Vertrag umsetzt,
`SPEC-299` Nr. 2 richtet das Testkit nach dem Modul, das den Port **deklariert**; alle sechs liegen in `blf-api`),
`.a-check.yml` (die Liste der Ports nach `SPEC-279` Nr. 1 führt die sechs nicht; sie sind Verträge, keine Ports der
Liste, ihre `portId` ist frei) und `docs/user` (siehe G-191-6).

**Gelesen wurden** (nicht geändert): `SPEC-388` Nr. 1 und Nr. 7, `SPEC-304` Nr. 1 (`ISO-01` bis `ISO-10`), `SPEC-382`
Nr. 1 b) und c), `SPEC-384` Nr. 1 bis Nr. 5, `SPEC-385` Nr. 9 und Nr. 11, `SPEC-386` Nr. 1 bis Nr. 7, `SPEC-402`
Nr. 9 j), `SPEC-404` Nr. 3, `SPEC-279` Nr. 1, `SPEC-299` Nr. 1 und Nr. 2,
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) bis f),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) und
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). `SPEC-387` Nr. 11 (Träger
`slice-182`, Fall `ISO-10`) ist nicht berührt: Die Fälle dieses Slice gelten dem Vertrag unter dem Driving Port und
sagen zu `PolicyQueryPort` nichts.

**Deklaration — alles ab hier ist Lesart.** `SPEC-388` Nr. 1 nennt je Vertrag den Inhalt, keine Signatur; die
den Inhalt der Zeile trägt:
der Zeile trägt:

- `RightsChangeGuard`: `open(tx, tenantId, change: RightsChange): RightsChangeHandle` und
  `check(tx, handle, actors: List<ActorRecord>): RightsCheck` (`Allow` oder `Reject(code)`). `RightsChange` trägt eine
  `PlannedChange` (geänderte Objekte, hinzukommende und entfallende Beziehungen) und die ausgenommenen Personen
  (`exemptPersonIds`, `SPEC-388` Nr. 1 Zeile `RightsChangeGuard`). `check` trägt die `tenantId` im Handle, wie die Zeile
  `check(handle, actors)` es nennt; DoD Zeile 1 („jede Operation trägt `tenantId`“) gilt für `check` über das Handle.
- `PolicyModelCompiler`: `check(tx, tenantId, packageRef): ModelCheckReport?` — Inhaltsfehler, Ergebnisse der Prüffälle
  und rechterelevante Kennungen des Stands `packageRef` im Geltungsraum des Mandanten; `null`, wenn es ihn dort nicht
  gibt (der Aufrufer macht daraus `SCHEMA_VALIDATION_FAILED`, `SPEC-387` Nr. 9 a)). Die Typen des Berichts bestehen.
- `CalculatedValuePreview`: `preview(tx, tenantId, change: PlannedChange): List<PreviewedValue>` — je betroffenem Objekt
  und berechnetem Attribut Wert vor und nach der Änderung nach den aktiven Regelständen, mit dem Kennzeichen einer
  ausstehenden Neuberechnung; sie schreibt nicht.
- `EffectiveRoleSource`: `effective(tx, tenantId, identityId, at)` (wirksame Rollen zu einem Zeitpunkt, Form wie
  `Subject.roles` in `SPEC-382` Nr. 1) und `unended(tx, tenantId, identityId)` (alle nicht beendeten Zuweisungen mit
  Gültigkeit und die offenen Anfragen `ASSIGN`, für `SPEC-386` Nr. 4 c)).
- `PlannedRelationSource`: `planned(tx, tenantId, identityId): List<RelationRef>`.
- `ResponsibilitySource`: `ownersOf(tx, tenantId, roleId)` und `rolesOf(tx, tenantId, identityId)`, je mit Zahl und
  Einträgen mit dem Kennzeichen ruhend (ohne Seiten: die Zeile nennt keine).

**Anwendbarkeit der `ISO-*` je Vertrag** (Tabelle `SPEC-304` Nr. 1; die Spezifikation führt die Verträge in der Liste
der Ports mit mandantengebundenen Daten, ohne je Vertrag die Fälle zu nennen):

- `EffectiveRoleSource`, `PlannedRelationSource`, `ResponsibilitySource` — gebaut: `ISO-01`: Zuweisungen, Rollen,
  vorgemerkte Zugriffe und Verantwortliche mit gleichen Kennungen in A und B, Einträge allein in B, eine Identität
  allein in B; die Antwort unter A nennt allein A, ihre Zahl ebenso, und für die Identität allein in B gleicht sie der
  für eine unbekannte ([LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): „gleicht der auf
  ein nicht vorhandenes Objekt“). Nicht anwendbar: `ISO-02` bis `ISO-06` (die Verträge lesen, kennen keine Auswahl
  nach Wert, schreiben nichts, haben keine Eindeutigkeit, keine Relation zum Anlegen, keinen Hintergrundbestand),
  `ISO-07` bis `ISO-10` (andere Ports).
- `RightsChangeGuard` — gebaut: `ISO-01`: dieselbe Änderung unter A und unter B mit je eigenem Modell und gleichen
  Kennungen von Objekt und Identität; die Entscheidung folgt allein dem Modell des Mandanten von `open`, auch wenn
  dieselbe Änderung zuvor im anderen Mandanten entschieden wurde (zwei offene Handles zweier Mandanten nebeneinander
  gibt es nicht: Eine Transaktion gehört einem Mandanten, `SPEC-441` Nr. 2 b)). Nicht anwendbar: `ISO-03` (der Vertrag
  schreibt nicht; den Rechtezähler erhöht die Transaktion, `SPEC-386` Nr. 6), `ISO-02`, `ISO-04` bis `ISO-10`.
- `PolicyModelCompiler` — gebaut: `ISO-01`: derselbe `packageId` und dieselbe Version mit verschiedenem Inhalt und
  `digest` in A und B; der Stand von B unter A und ein Stand ohne `digest` des anderen sind wie nicht vorhanden
  (derselbe Weg wie `ISO-10` für `checkModel`, `SPEC-304` Nr. 1). Nicht anwendbar: `ISO-03` (der Vertrag schreibt
  nichts), `ISO-02`, `ISO-04` bis `ISO-10`.
- `CalculatedValuePreview` — gebaut: `ISO-01`: Objekte mit gleicher Kennung und verschiedenen Regelständen in A und B;
  die Werte unter A folgen dem Stand von A. `ISO-03` als **Lesart** („Ändern“ ist hier die vorgesehene Änderung,
  `SPEC-388` Nr. 1: „ohne zu schreiben“): nach der Vorschau unter A sind die gespeicherten Werte von A und B
  unverändert. Nicht anwendbar: `ISO-02`, `ISO-04` bis `ISO-10`.

**Kriterien der Anforderungen gegen den Weg:**

- [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) „wie ein nicht
  vorhandenes Objekt“ und f) „liefert nichts, ändert nichts, gibt nichts preis“: je Vertrag hält `ISO-01` den Eintrag
  allein in B gegen die unbekannte Kennung (nur `EffectiveRoleSource`, `PlannedRelationSource`, `ResponsibilitySource`,
  `PolicyModelCompiler`; beim Guard und bei der Vorschau führt `SPEC-388` keine Antwort auf eine Kennung allein in B,
  siehe G-191-3); „ändert nichts“ trägt `ISO-03` der Vorschau, beim Guard hält es kein Fall (er schreibt nicht, siehe
  oben).
- [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) „Rechte aus Beziehungen über die
  Mandantengrenze“ ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)): `ISO-01` des Guards
  (Weg über eine Beziehungsart, die nur das Modell von B nennt) und der drei Quellen.
- [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Negative: Je Fall eine
  Verletzung in `PolicyViolationTest`, die ihn rot färbt; `PolicyViolationTest` hält je Verletzung die genaue Menge und
  einen Teil der Meldung, damit zwei Verletzungen derselben Menge nicht dieselbe Prüfung meinen.
- [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Boundary (Regelpakete
  und Ziele) „wirkt die Regel nur auf das Objekt von A“: `ISO-01` der Vorschau (aktiver Stand je Mandant). Boundary
  (Vertragsfälle) „der andere besteht nicht“: je Fall eine Verletzung, die ihn rot färbt.
- **Ungehalten, kein Fall in diesem Slice** (Kriterien von
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)):
  Boundary (Eindeutigkeit) und Negative (Relation über die Mandantengrenze) — die Verträge halten keinen Datensatz mit
  Eindeutigkeit und legen keine Relation an (`ISO-04`, `ISO-05`); Boundary (Typen) — der Typbestand gehört der
  Installation, kein Vertrag liest ihn je Mandant; Negative (Mandantenkontext, nicht ausgewiesener Mandant, Aussteller
  eines anderen Mandanten) — Driving Adapter, `ISO-08` und `ISO-09`, gebaut in `slice-152`; Negative
  (mandantenübergreifende Operation) — jede Operation der sechs Verträge trägt genau eine `tenantId`, eine Operation
  über mehrere Mandanten gibt es nicht (Signatur, kein Fall); Negative (Objekt eines anderen Mandanten) für Guard und
  Vorschau — G-191-3.

**Orakel nicht enger als die Spezifikation.** Die Fälle vergleichen Mengen (keine Reihenfolge der Einträge: `SPEC-388`
nennt keine), keine Zahl über das hinaus, was die Einträge ergeben, und keine Meldung. Wo ein Orakel eine Lesart trägt,
nennt das KDoc des Falls sie als Lesart. Die Erwartungsmengen der Verletzungen sind aus der Wirkung der Verletzung auf
die Zusage abgeleitet (welche Aussage des Falls bricht), nicht aus einem Lauf.

**Mit dem Bestand baubar und gebaut:** die sechs Deklarationen, je ein Kontrakt mit `ISO-01` (bei der Vorschau
zusätzlich `ISO-03`), je ein vertragskonformes Double, die Verletzungen je Fall.

**Benannt statt gebaut (die DoD sagt es nicht zu).** Je Posten ein Vorschlag für den Träger; die Slices legt der
Planner an.

- **G-191-1 — Signaturen der sechs Verträge** (`SPEC-388` Nr. 1 nennt Inhalt, keine Signatur): Der Architect legt die
  Operationen mit Parametern und Ergebnistypen in `SPEC-388` Nr. 1 fest; bis dahin sind die Formen oben
  Lesart. Vorschlag Slice in `open/`: „Signaturen der Verträge mit Daten in `SPEC-388` Nr. 1 festlegen, danach die
  Deklarationen und Kontrakte von `slice-191` angleichen“, in `wave-002-ports` vor `slice-147`.
- **G-191-2 — Form der Änderung und der Handelnden** beim Guard: `SPEC-388` nennt `change` und `actors` (mit
  `exemptAt`), nicht ihren Aufbau, und nicht, woher der Guard die Identitäten der Person der Handelnden nimmt
  (`SPEC-386` Nr. 3, `SPEC-348` Nr. 5); die Fälle setzen allein die Identität des `ActorRecord` ein. Träger wie
  G-191-1. Vorschlag: Aufbau von `change` und Herkunft der Identitäten je Person in `SPEC-388` Nr. 1.
- **G-191-3 — Kennung allein in B beim Guard und bei der Vorschau:** Die Antwort auf eine Änderung, die ein
  Objekt nennt, das es unter A nicht gibt, legt die Spezifikation nicht fest (der Ablauf prüft die Existenz des Ziels
  erst nach `open`, `SPEC-440` Nr. 5 d), e)); der Slice führt dafür keinen Fall. Träger wie
  G-191-1; Vorschlag: ein Satz in `SPEC-388` Nr. 1, ob Guard und Vorschau eine Kennung allein in B wie eine unbekannte
  behandeln (kein Eintrag) oder abweisen.
- **G-191-4 — Seiten und Reihenfolge von `ResponsibilitySource`:** Die Zeile nennt „Zahl und das Kennzeichen ruhend“,
  keine Seiten (anders als die Lesesicht, `SPEC-388` Nr. 7) und keine Ordnung; die Fälle vergleichen Mengen.
  Träger wie G-191-1.
- **G-191-5 — `ISO-03` für die Vorschau und `ISO-*` für den Compiler** sind Lesarten (siehe Anwendbarkeit):
  `SPEC-304` Nr. 1 führt die Verträge ohne je Vertrag zu nennen, welche Fälle gelten. Vorschlag: eine Tabelle in
  `SPEC-304` Nr. 1 oder `SPEC-388` Nr. 1 „Vertrag × Fall“; Träger wie G-191-1.
- **G-191-6 — Anwenderdokumentation der sechs Verträge:** `docs/user/eigenen-adapter-schreiben.md` führt die Ports mit
  Modul und Vertrag (`SPEC-299` Nr. 1 b), Nr. 4); die sechs stehen dort nicht, und `SPEC-299` nennt sie nicht als Ports
  der Liste. Der Slice ändert die Datei nicht. Vorschlag: der Architect entscheidet in `SPEC-299` Nr. 1 b), ob die
  Verträge zur Liste gehören; erst dann gehören `portId`, Aufnahme in `SPEC-279` Nr. 1, die Zeile im Doku-Text und
  die Liste in `.a-check.yml` in einen Slice in `open/` (Träger wie G-191-1).
- **Umsetzung der Verträge** in `blf-policy`, `blf-engine`, `open-iam-access`: `wave-004-kern` und `wave-005-iam`,
  nicht dieser Slice (§1).

**Belege des Implementers** (Zweig `slice-191`, Stand `be8b151b` mit den Merges von `origin/main` `58fdab18`,
`26ecfb8f` und `ca825f56`; der Stand liegt noch nicht auf dem Hauptzweig):

- `make gates` Exit 0 auf dem Inhalt von `be8b151b` (`contract-test`: 496 Fälle `PASS`, 0 `FAIL`; `solid-check` und
  `architecture-check` ohne Befund; `docs-check-host` ohne Befund). Vor dem dritten Merge dieselbe Prüfung grün auf
  `199b70c7`, `8d2c6cbe` und `2f25f6b8`.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf `be8b151b` (der Diff ändert
  Kotlin unter `blf/`, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- Rot gesehen: Der erste Lauf von `make test` war rot bei `PREVIEW_AFFECTED_ACROSS_TENANTS`: Die Vorprüfung „genau ein
  Eintrag je Objekt“ lag im Hilfsaufruf, den auch `ISO-03` nutzt, und färbte ihn mit. Die Erwartungsmenge aus der
  Wirkung (nur `ISO-01`) war richtig, der Fall zu breit; die Vorprüfung steht jetzt allein in `ISO-01`. Zweite Probe in
  einer Wegwerfkopie von `199b70c7`: Die Doubles nennen ihre Einträge in umgekehrter Reihenfolge; alle Fälle gegen die
  konformen Doubles bestehen (das Orakel ist nicht enger als die Spezifikation), allein die Marke von
  `OWNERS_DORMANT_FROM_OTHER_TENANT` hing an der Stelle in der Liste und ist seitdem ohne Reihenfolge (`8d2c6cbe`).
- Je Fall rot unter einer Verletzung: `PolicyViolationTest` hält je Verletzung die genaue Menge der roten Fälle und
  einen Teil der Meldung; „jeder Fall ist durch eine Verletzung gedeckt“ und „jede Verletzung ist eingespielt“ bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) liegt in
`done/`, `slice-170` (Objekt-Ports) liegt in `done/`, und kein Slice in `in-progress/` ändert `PolicyDefect` oder die
Doubles der Policy. Der Slice geht `slice-147` (Signaturstand) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die sechs Verträge teilen sich nach Modul (`blf-policy`,
  `blf-engine`, `open-iam-access`) in zwei bis drei Slices.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-388` Nr. 1 ändert die Tabelle der Verträge oder `SPEC-304`
  Nr. 1 den Aufbau der Fälle.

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

- `SPEC-388` Nr. 1 nennt Inhalt, aber keine Signatur der sechs Verträge; die Deklaration wird zur Lesart —
  **Ausgang:** bei Closure.
- Ein `ISO-*` ist für einen Vertrag ohne Datensatz (`CalculatedValuePreview` schreibt nicht) nur als Lesart anwendbar —
  **Ausgang:** bei Closure.
- Eine Verletzung des Doubles ist nach Lesung äquivalent zu einer anderen (`BEO-ALL/fitness-mutation-wirkungslos`) —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
