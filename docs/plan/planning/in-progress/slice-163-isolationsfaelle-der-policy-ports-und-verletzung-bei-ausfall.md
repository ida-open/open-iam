# Slice slice-163: Isolationsfälle `ISO-*` der Policy-Ports und Verletzung nur bei Ausfall der Sicht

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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 · `SPEC-388` Nr. 1 · `SPEC-382` Nr. 8 · `SPEC-500`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-163

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Isolationsfälle `ISO-*` aus `SPEC-304` Nr. 1 laufen im Gerüst von `slice-134` je Port der Policy —
`PolicyPort`, `PolicyDataSource`, `SystemRoleProvider` und `CursorKeyProvider` — in zwei Mandanten A und B, grün gegen
ein vertragskonformes Testdouble und rot gegen eines, das Mandanten vermischt. Dazu gehört die Schärfung der Verletzung
`endsUnavailable` von [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md): Sie lässt
bisher jede `RuntimeException` im ganzen Aufruf als „nicht auswertbar“ gelten.

**Herkunft:** [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md), §3 „Benannt statt gebaut“
(`ISO-*`) und Verifikation V-4. Weder `slice-142` noch `slice-143` noch `slice-147` führen einen dieser Fälle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Isolationsfälle der Persistenz-Ports (`ISO-01` bis `ISO-07` dort) — `slice-134` bis `slice-143`; die der Driving
  Adapter (`ISO-08`, `ISO-09`) — `slice-152`; hier stehen allein die Ports der Policy.
- Der Persistenzadapter von `PolicyDataSource` und die ausgelieferte Policy — `wave-003-persistenz` bzw. `slice-073`;
  die Fälle laufen gegen Doubles.
- Ein Fall, dessen Orakel `SPEC-304` für einen dieser Ports nicht ableiten lässt — er steht als Lücke beim Architect,
  nicht als erfundener Fall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Port der Policy sind die anwendbaren Fälle `ISO-*` benannt (welche, mit Begründung gegen `SPEC-304` Nr. 1 und
      `SPEC-388` Nr. 1) und laufen grün gegen ein vertragskonformes Double und rot gegen eines mit Verletzung; die Fälle
      stehen in der Soll-Liste von `ContractGateTest`.
- [x] `endsUnavailable` im Kontrakt (`PolicyContract`, Fälle `POL-CT-02` und `-18`) fasst allein `FAILED` mit
      `POLICY_UNAVAILABLE` und die Ausnahme von Sicht oder Port (`SPEC-382` Nr. 1 b), `SPEC-385` Nr. 6); ein
      `java.lang.Error`, eine Ausnahme der Transaktion und ein Fehler im Aufbau des Falls enden nicht als bestandener
      Fall. `SRP-CT-03` und `CKP-CT-03` bleiben dabei ausgenommen (§3 „Benannt statt gebaut“).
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
| `blf-testing` (`main`: `PolicyContract`, `PolicyEntryCases`, `PolicyShapeCases`) | update | `endsUnavailable` wird zu Aufrufen, die allein die Antwort oder die Ausnahme des Ports fassen (`tryDecide`, `tryDecideBatch`, `tryDecideInstallation`); Sicht, Transaktion und Auswertung des Falls liegen außerhalb |
| `blf-testing` (`main`: neu `PolicyIsolationCases`) | neu | `ISO-01` und `ISO-03` von `PolicyPort`; eigene Datei, die `PolicyContract` führt |
| `blf-testing` (`main`: `PolicyDataSourceContract`, `SystemRoleContract`, `CursorKeyContract`) | update | je Einstieg die Fälle `ISO-*` des Ports in der Liste `cases` |
| `blf-testing` (`test`: `PolicyDefect`, `MemoryPolicy`, `MemoryPolicyData`, `MemoryAccess`, `MemoryPolicySystem`) | update | Verletzungen je Fall, die Mandanten vermischen, und zwei Verletzungen des Ausfalls (Fehler der Laufzeit, Ausfall der Sicht) |
| `blf-testing` (`test`: `PolicyViolationTest`) | update | je Verletzung die Menge der Fälle, die rot werden; neue Verletzungen eingetragen |
| `blf-testing` (`test`: `ContractGateTest`) | update | Soll-Liste je Port führt die `ISO-*`; additiv in den vier Zeilen der Policy-Ports |
| `harness/README.md` | update | Bindung der Zeile `make contract-test` (`AGENTS.md` §4): [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) kommt hinzu |

**Gelesen wurden** (nicht geändert): `SPEC-304` Nr. 1 (Tabelle `ISO-01` bis `ISO-09`), `SPEC-388` Nr. 1 und Nr. 7,
`SPEC-382` Nr. 1 b) und Nr. 3 und Nr. 8, `SPEC-387` Nr. 7 c), `SPEC-500` (`CKP-CT`, `SRP-CT`),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), c) und f),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).

**Lesart von `endsUnavailable` (DoD Zeile 2).** Die Prüfung liegt im Kontrakt (`PolicyContract.kt`), nicht im Double.
`SPEC-382` Nr. 1 b) nennt als „nicht auswertbar“ eine `FAILED`-Antwort mit `POLICY_UNAVAILABLE` und eine Ausnahme des
Adapters (`java.lang.Exception`); ein `java.lang.Error` ist keine. `SPEC-385` Nr. 6 nennt eine nicht lesbare
Datenhaltung `POLICY_UNAVAILABLE`. Der Fall zählt deshalb eine Ausnahme beim Bilden der Sicht, in einem Lesen der Sicht
oder im Port als nicht auswertbar (`setAvailable(false)` trifft Festlegungen oder Datenhaltung unter der Sicht). Die
Transaktion der `UnitOfWork`, ein `java.lang.Error` und das Auswerten des Falls selbst liegen außerhalb: Sie verlassen
den Fall als rot bzw. `ERROR`. Bisher zählte jede `RuntimeException` im ganzen Aufruf, auch die der Transaktion und
das `single()` des Falls selbst. Der konforme Weg „Port wirft“ und „Sicht wirft“ hat je ein Double ohne roten Fall
(`POLICY_THROWS_ON_OUTAGE`, `POLICY_VIEW_THROWS_ON_OUTAGE`); rot werden `POLICY_UNAVAILABLE_AS_ERROR`, eine
Ausnahme der Transaktion (`POLICY_TRANSACTION_FAILS_ON_OUTAGE`) und ein Stapel mit zu wenigen oder zu vielen Antworten
(`POLICY_BATCH_TOO_FEW_ON_OUTAGE`, `POLICY_BATCH_TOO_MANY_ON_OUTAGE`). Ein `view.find`, das bei Ausfall wirft, hat kein
Double: `POL-CT-02` und `-18` fragen ohne Bedingung an einem Wert und lesen die Sicht nicht (§6).

**Anwendbarkeit der `ISO-*` je Port** (Tabelle `SPEC-304` Nr. 1; Fälle des Bestands in Klammern, sie bleiben):

- `PolicyDataSource` — gebaut: `ISO-01`, Lesen und Blättern in zwei Mandanten mit gleichen Kennungen, Kennung und
  Beziehung nur in B, `after` mit einer Kennung nur in B, Zählung (`PDS-CT-01` und `-02` halten die Kennung nur in B
  und die Seiten). Nicht anwendbar: `ISO-02` (die Sicht kennt keine Auswahl nach Wert), `ISO-03` bis `ISO-05` (die
  Sicht schreibt nicht), `ISO-06` (kein Hintergrundbestand), `ISO-07` bis `ISO-09` (andere Ports).
- `PolicyPort` — gebaut: `ISO-01`, die Entscheidung liest allein die Sicht des Mandanten der Anfrage, auch im Stapel;
  `ISO-03`, Entzug unter A und `deleteTenant` von A ohne Festlegungen, bei Festlegungen gleichen Inhalts in A und B
  (`POL-CT-04` und `-11` halten den Fall ohne Gleichheit der Inhalte). Nicht anwendbar: `ISO-02` (die Policy fragt
  keinen Wert aus), `ISO-04` und `ISO-05` (kein Schreiben von Datensätzen), `ISO-06` (kein Hintergrundbestand),
  `ISO-07` bis `ISO-09`.
- `SystemRoleProvider` — gebaut: `ISO-01`, Zuteilung nur in B, derselbe Principal in beiden Mandanten, anderer
  Aussteller; `ISO-03`, Entzug unter A mit Zuteilung auch in B und mit einer, die nur B trägt (`SRP-CT-01` hält die
  Richtung A nach B). Nicht anwendbar: `ISO-02`, `ISO-04` und `ISO-05` (keine Auswahl, kein Datensatz mit
  Eindeutigkeit oder Relation), `ISO-06` (keine Kette, kein Auftrag), `ISO-07` bis `ISO-09`.
- `CursorKeyProvider` — gebaut: `ISO-01`, dieselbe `keyId` in A und B mit verschiedenem Schlüssel, `current` je
  Mandant, Mandant ohne Schlüssel; `ISO-03`, Wechsel unter A lässt B unverändert (`CKP-CT-02` hält eine fremde `keyId`
  mit verschiedenen Kennungen). Nicht anwendbar: `ISO-02`, `ISO-04`, `ISO-05`, `ISO-06` (die Schlüssel der Cursor sind
  kein Schlüsselsatz der Pseudonymisierung und kein Tresor; „nicht auffindbar“ trägt `ISO-01`), `ISO-07` bis `ISO-09`.

**Kriterien der Anforderungen gegen den Weg:**

- [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  c) „wie ein nicht vorhandenes Objekt“ und f) „liefert nichts, ändert nichts, gibt nichts preis“: `ISO-01` hält für
  das Objekt nur in B und die Kennung, die nirgends besteht, dasselbe `outcome`; die übrigen Felder von
  `PolicyDecision` (`code`, `model`) hält kein Orakel, `SPEC-382` nennt sie für `DENY` nicht. `ISO-03` hält „ändert
  nichts“.
- [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
  „Antwort gleicht der auf ein nicht vorhandenes Objekt“: derselbe Fall.
- Je Port ein Fall, dessen Verletzung in `PolicyViolationTest` rot wird; die Zeilen stehen dort.

**Mit dem Bestand baubar und gebaut:** `ISO-01` und `ISO-03` für `PolicyPort`, `SystemRoleProvider`,
`CursorKeyProvider`; `ISO-01` für `PolicyDataSource`; die Schärfung von `endsUnavailable`.

**Benannt statt gebaut (die DoD sagt es nicht zu).**

Je Posten ein Vorschlag für den Träger; die Slices legt der Planner an.

- Isolationsfälle der Verträge mit Daten nach `SPEC-388` Nr. 1, die im Code nicht stehen (`RightsChangeGuard`,
  `PolicyModelCompiler`, `CalculatedValuePreview`, `EffectiveRoleSource`, `PlannedRelationSource`,
  `ResponsibilitySource`): Ein Slice in `open/` führt Deklaration und `ISO-*` je Vertrag mit Daten; Vorschlag
  `slice-073` (Umsetzung in `blf-policy`) oder ein eigener Slice vor ihm. Kein bestehender Slice nennt die sechs.
- Isolationsfälle von `PolicyQueryPort`: Der Port steht weder in der Liste von `SPEC-304` Nr. 1 noch in der Tabelle von
  `SPEC-388` Nr. 1. Die Negativtests der Erklärungen, Stapel und Listen aus
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) sind kein Vertragsfall dieses Slice.
  `slice-177` nennt „Isolationsfälle der Policy-Ports“ und zeigt damit auf diesen Slice; Vorschlag: `slice-177`
  ersetzt die Zeile durch „Negativtests der Abfragen über die Mandantengrenze“ und führt sie als Szenarien von
  `PolicyQueryPort`.
- `POL-CT-20` (`SPEC-382` Nr. 8, Ausfall von `SystemRoleProvider` am Autorisierungsschritt) und die Zeitüberschreitung
  `POLICY_MAX_DURATION` als „nicht auswertbar“: Beides braucht den Autorisierungsschritt mit dem Aufruf von
  `SystemRoleProvider`; Vorschlag: `slice-160` (Schritt: Identität, Systemrollen, vorbehaltene Aktionen) führt
  `POL-CT-20` namentlich. Dieser Slice baut keinen davon.
- `refuses` und `expectFailure` in `SRP-CT-03` und `CKP-CT-03` fassen jedes `Throwable`, auch einen `java.lang.Error`;
  die DoD nimmt beide Fälle aus. Vorschlag: ein Slice, der die Fälle der beiden Ports auf `Exception` einengt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md) liegt in
`done/`, und kein Slice in `in-progress/` ändert `PolicyDefect` oder die Doubles der Policy.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Orakel eines `ISO-*` für `SystemRoleProvider` oder
  `CursorKeyProvider` ist offen; der Slice schneidet diese Ports ab und führt sie in einem Folge-Slice mit der
  Festlegung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-304` Nr. 1 ändert Aufbau oder Orakel der Fälle.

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

- `SPEC-304` Nr. 1 nennt die Policy-Ports in der Liste, die Fälle sind aber für Datensätze geschrieben; für einen Port
  ohne Datensatz (`CursorKeyProvider`) ist die Anwendung offen — **Ausgang:** eingetreten: `ISO-01` und `ISO-03` sind
  gebaut, ihr Orakel ruht für `SystemRoleProvider`, `CursorKeyProvider` und `PolicyPort` auf Mitteln des Aufrufers
  (`assign`, `put`, `revoke`), nicht auf einer Operation des Ports (Review F-5, Verifikation V-4: eine Lesart); die
  Probe auf einen Mandanten ohne Schlüssel setzt kein Orakel und geht als G-163-1 an `slice-193`.
- Eine Verletzung des Doubles ist nach Lesung äquivalent zu einer anderen (`BEO-ALL/fitness-mutation-wirkungslos`) —
  **Ausgang:** entfallen: Review F-6 hat keine äquivalente gefunden, der Katalog führt je Verletzung eine genaue Menge
  roter Fälle, und die Mutationen der Verifikation färbten genau die erwarteten Fälle.
- Der Katalog der Verletzungen wächst über die Liste hinaus, die `slice-137` führt, und `PolicyDefect` wird zur
  gemeinsamen Stelle zweier Läufe — **Ausgang:** entfallen: der Merge mit `origin/main` (mit `slice-177` und
  `slice-170`) war in `PolicyDefect` und den Doubles der Policy textuell konfliktfrei; Konflikt allein in einer Zelle
  von `harness/README.md`, Wortmerge mit beiden Kennungen.
- Eine Ausnahme von `view.find` bei Ausfall zählt als nicht auswertbar (`viaPort` fängt sie im selben `try`), hat aber
  keinen Fall: Die Fragen von `POL-CT-02` und `-18` lesen keinen Wert der Sicht — **Ausgang:** weiter offen: Die Lesart
  ist mit `SPEC-385` Nr. 6 begründet, aber vom Architect nicht bestätigt (G-163-2); das Double und der Fall folgen
  mit `slice-193` (Verifikation V-2).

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Der Review fand kein HIGH, drei MEDIUM (F-1 bis F-3), ein LOW und zwei INFO, die Verifikation kein HIGH, zwei MEDIUM
  (V-1, V-3), ein LOW (V-2) und INFO; die Mutationen M1 bis M3 der Verifikation färbten die erwarteten Fälle rot, M4
  und M5 (Transaktion, Antwortzahl) blieben grün und gaben V-1. Beleg auf dem Stand mit `origin/main` (`74ae9833`,
  zweiter Merge): `make gates` Exit 0 auf `731dc996` (`contract-test`: 306 Fälle `PASS`, 0 `FAIL`; Stempel von dem
  Lauf); die Durchstiche `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf
  demselben Stand, dem mit allem Code (die Closure ändert danach allein Markdown unter `docs/` und Stempel), weil mit
  `origin/main` Code hereinkam. Der erste Merge (`2c541381`) war ohne die Anpassung der Kontrakte (Commit `b7957c35`)
  nicht übersetzbar (siehe unten). Der Beleg gilt für den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** DoD Zeile 2 und §3 trugen Zusagen, die allein die Lage eines `try` hielt (Transaktion
  der `UnitOfWork`, Fehler im Aufbau des Falls, Antwortzahl im Stapel): behoben mit den Fällen
  `POLICY_TRANSACTION_FAILS_ON_OUTAGE`, `POLICY_BATCH_TOO_FEW_ON_OUTAGE` und `POLICY_BATCH_TOO_MANY_ON_OUTAGE` (V-1),
  das KDoc der Sicht auf die Lesart gebracht (F-1), Zeile 2 an §3 angeglichen (F-3), der konforme Weg „Port wirft“ mit
  Double ergänzt (F-4). V-2: ein `view.find`, das bei Ausfall wirft, hat kein Double; der Befund ist als Restrisiko in
  §6 geführt, das Double folgt mit `slice-193`. Der Merge mit `origin/main` brachte `slice-170` mit: `ObjectInstance`
  führt `tenantId` und `id`; `PolicyDataSourceContract` und `PolicyIsolationCases` übersetzten nicht, und `ISO-01` von
  `PolicyDataSource` war rot, bis die Objekte von B den Mandanten B trugen (Commit `b7957c35`). **Nacharbeit ohne
  zweiten Review-Lauf:** Der Review sah den Stand `5a258f1e`; die Nacharbeit (neue Doubles, Verletzungen, Fälle,
  Wortlaut von §3) haben allein der Bauer und der Verifier gelesen (V-5), und die Anpassung nach dem Merge allein der
  Bauer; eine Lücke, die ein zweiter Review-Lauf fände, ist damit nicht ausgeschlossen. Berichte:
  [Review](../../../reviews/2026-12-04-slice-163-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-163-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Ein Satz in KDoc oder
  DoD, der eine **Grenze** zusagt („die Transaktion liegt außerhalb“, „ein Fehler im Aufbau endet nicht als bestanden“),
  braucht einen Fall, der unter ihrem Bruch rot wird, sonst ist er eine Behauptung, die allein die Lage einer
  Anweisung hält (V-1); und wo der Plan eine Lesart einer Spezifikation trägt, die zwei Sätze verbindet (`SPEC-385`
  Nr. 6 und `SPEC-382` Nr. 1 b): Sicht und Port), steht sie als Lesart im Plan und im KDoc, mit dem Satz, der sie
  nicht entscheidet (F-1). Benannte Spec-Lücken dieses Slice: G-163-1 (`current` ohne Schlüssel), G-163-2 (Linie
  zwischen Sicht und Port bei Ausfall, Lesart nach `SPEC-385` Nr. 6) und G-163-3 (`code` und `model` bei `DENY`),
  Träger `slice-193`. Die Closure ersetzte „Vorschlag für einen Träger“ in §3 durch angelegte Slices (siehe
  Folge-Slices). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-163.md` in
  `BEO-ALL/tragende-stelle-ohne-fall` (F-4, V-1, V-2), `BEO-ALL/dod-sagt-ungebautes-zu` (F-3, V-1),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-2, V-3), `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (V-5) und
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-1, V-1); kein Eintrag neu angelegt. Nicht angefallen:
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (Review: keine neue Zeile über 120 Zeichen; die Anpassung nach dem Merge
  ändert keine Zeile darüber).
- **Folge-Slices:** Angelegt in `open/`, alle in `wave-002-ports` und vor `slice-147`: `slice-191` (Isolationsfälle
  `ISO-*` der sechs Verträge mit Daten nach `SPEC-388` Nr. 1: `RightsChangeGuard`, `PolicyModelCompiler`,
  `CalculatedValuePreview`, `EffectiveRoleSource`, `PlannedRelationSource`, `ResponsibilitySource`; `slice-073` trägt
  keinen), `slice-192` (`SRP-CT-03` und `CKP-CT-03` fassen allein `Exception`) und `slice-193` (die drei Lücken der
  Policy-Ports G-163-1 bis G-163-3, Architect-Entscheid, danach Fälle). `POL-CT-20` und `POLICY_MAX_DURATION` als „nicht
  auswertbar“ sind in `slice-160` aufgenommen (Ziel und DoD), kein eigener Slice. **Hinweis an den Lauf von
  `slice-177`:** Dessen Zeile „Isolationsfälle der Policy-Ports“ zeigt auf diesen Slice, der `PolicyQueryPort`
  ausdrücklich nicht führt (er steht weder in `SPEC-304` Nr. 1 noch in `SPEC-388` Nr. 1); die Closure hat `slice-177`
  nicht angefasst, weil er in `in-progress/` liegt. Vorschlag: die Zeile durch „Negativtests der Abfragen über die
  Mandantengrenze“ ersetzen; ob `SPEC-304` Nr. 1 den Port aufnimmt, trägt Nr. 11 von `slice-182` (auf `main`).
  `slice-193` und `slice-182` (Lücken der Policy-Abfragen) tragen verschiedene Fragen; wo sie sich berühren (Ausfall
  nach G-163-2, `code` und `model`), gilt eine Entscheidung des Architect für beide.
- **Risiken aus §6:** je ein Ausgang, siehe dort (eingetreten · entfallen · entfallen · weiter offen).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/abschliessende-liste-unvollstaendig` (offen): die Menge der Ports ist die Liste aus
`SPEC-304` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
