# Slice slice-069: Eine Feldmenge für die Berichte der Gates

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) (Scope);
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-081` · `SPEC-111` · `SPEC-074` · `SPEC-079`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-069`)

**Autor:** Claude Code (Planner, Closure von wave-001-geruest-und-gates). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation nennt für die JSON-Berichte von `make solid-check`, `make contract-test` und
`make api-compatibility-check` genau eine Feldmenge. Heute verlangt `SPEC-081` Regel-/Fixture-ID, Komponente, Ergebnis
und Ausnahme-ID, `SPEC-111` für dieselben Berichte Rule-ID, Fixture-ID, Modul, Status, Ausnahme und Artefaktversion
(Review von `slice-005`, F-12). Der Bericht von `make solid-check` folgt der Feldmenge, die danach gilt.

Dazu N-M-2 der Nachschau zu `slice-031`, dieselbe Lücke an zwei weiteren Berichten: `SPEC-498` Nr. 5 und `SPEC-090`
verlangen von `api-compatibility-check` `approvalAnchorDigest`, `approvalMode`, `approvals[]`, `commit` und
`artifactDigest`; `ApiCompatibilityReport` (`SPEC-079`) führt keines davon, `SupplyChainGateResult` (`SPEC-074`) hat die
Genehmigungsfelder, aber weder `commit` noch `artifactDigest`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Berichte von `make contract-test` und `make api-compatibility-check` — beide Targets gibt es noch nicht; sie
  entstehen in `wave-002-ports` bzw. `wave-008-release` und bauen die Feldmenge, die dieser Slice festlegt.
- Der Bericht von `make architecture-check` — er ist nach beiden Stellen Text, nicht JSON; daran ändert die Feldmenge
  nichts.
- Eine Änderung am Lastenheft —
  [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
  nennt kein Feld des Berichts; die Lücke liegt allein in der Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `SPEC-081` und `SPEC-111` nennen für die JSON-Berichte dieselbe Feldmenge, eine der beiden Stellen durch Verweis
      auf die andere; `SPEC-079` und `SPEC-074` führen die Felder, die `SPEC-498` Nr. 5 und `SPEC-090`
      verlangen (N-M-2); eigener, reviewter Commit an `spec/`.
- [x] Der JSON-Bericht von `make solid-check` führt jedes Feld dieser Menge; ein Fall in `make solid-fixtures` wird
      rot, wenn ein Feld fehlt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `harness/sensors/solid-check.md` nennt die Felder des Berichts.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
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
| `spec/specification.md` (`SPEC-081`, `SPEC-111`, `SPEC-074`, `SPEC-079`) | update | eine Feldmenge; die Wahl der Menge steht unter Entscheidung (§3) |
| `tools/repo/solid-check.sh` | update | Kopfkommentar nennt die Felder des Berichts; der Bericht führt sie schon |
| `tools/repo/solid-fixtures.sh` | update | Fall für ein fehlendes Feld: Vorkommen je Schlüssel in `solid-check.json` |
| `harness/sensors/solid-check.md`, `harness/README.md` (§Sensors) | update | Felder des Berichts; Zeile von `solid-fixtures` |
| `tools/repo/environment-inventory.txt` | update | Zeile `grep`: Die Zählung braucht `-o` |

**Plan-Ausgabe (Schritt 4).** Die Menge, die `SPEC-081` führt und `SPEC-111` per Verweis übernimmt: `gate`, `status`
und `befunde[]`, je Befund `ruleId`, `modul`, `ergebnis`, `exceptionId`; `datei` und `zeile` je Befund im Quelltext.
Die Artefaktversion entfällt aus der Menge, `ApiCompatibilityReport` führt die Versionen. Der Bericht von `solid-check`
trägt damit schon jedes Feld; der Code ändert sich nicht, die Prüfung kommt neu. `SPEC-079` und `SPEC-074` führen
`commit`, `artifactDigest` und, bei `SPEC-079`, die Angaben nach `SPEC-498` Nr. 5.

**Entscheidung (Architect, 2026-12-02).** Die Menge der Plan-Ausgabe gilt, nicht mehr als Vorlage an den Menschen:
Sie entspricht dem Bericht von `solid-check`, wie er ist; die Artefaktversion gehört nicht zur Menge, `SPEC-079` führt
die Versionen. Aus dem Review: Berichte eines Gates, das der Release-Nachweis ausweist, tragen zusätzlich `commit` und
`artifactDigest` (`SPEC-081`; `SPEC-090` nennt `SPEC-081` als Quelle), und `breakingChanges` heißt im JSON-Bericht
`befunde[]` (`SPEC-079`), damit es je Frage eine Lesart gibt. Der Mensch kann die Entscheidung ändern: eigener
Spec-Commit und die Liste `felder_befund` in `tools/repo/solid-fixtures.sh`.

**Benannt statt gebaut:** `make solid-fixtures` zählt je Schlüssel die Vorkommen im ganzen Bericht des Falls `FAIL`; es
ordnet keines einem Befund zu und prüft weder Werte, Typen noch den Aufbau des JSON (Grenze mit Trigger in
`harness/sensors/solid-check.md`). Die Berichte von `contract-test` und `api-compatibility-check` entstehen mit ihren
Targets. Der Bericht von `solid-check` trägt `commit` und `artifactDigest` nicht: `solid-check` steht nicht in der
Release-Zeile von `SPEC-088`, und `SPEC-081` verlangt die Zusatzfelder allein für Gates im Release-Nachweis.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): frei; spätestens vor dem ersten Slice, der `make contract-test` baut
(`wave-002-ports`), damit dessen Bericht nicht gegen eine der beiden Mengen entsteht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Artefaktversion braucht eine Quelle, die der Build noch
  nicht liefert; dann geht der Teil Bericht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Mensch ändert die Feldmenge der Entscheidung in §3; sie braucht dann einen
  neuen Spec-Commit.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, die Spec-Änderung liegt auf `main`, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Artefaktversion aus `SPEC-111` hat für einen Lauf am Arbeitsbaum keinen Wert (kein Release). Die Wahl zwischen
  „Feld entfällt“ und „Feld mit dem Stand des Arbeitsbaums“ ist eine Festlegung der Spezifikation, keine des Codes.
  — **Ausgang:** entfallen. Die Entscheidung in §3 streicht die Artefaktversion aus der Menge; `SPEC-079` führt die
  Versionen, und `SPEC-081` sagt, dass die Artefaktversion die Menge nicht trägt.
- Offen nach dem Review, in der Spezifikation zu klären, bevor `wave-008-release` den Bericht von
  `api-compatibility-check` baut: `approvedBy?` und `approvals?` führen dieselbe Aussage; `approvalMode?`,
  `approvalAnchorDigest?` und `approvals?` sind optional, ab wann sie Pflicht sind, sagt die Spezifikation nicht; wie
  ein `artifactDigest` über mehrere Artefakte eines Release entsteht, sagt sie nicht. — **Ausgang:** weiter offen,
  Träger [`wave-008-release`](../in-progress/roadmap.md) (die Zeile der Roadmap nennt die drei Fragen).
- Der Bericht von `solid-check` trägt `commit` und `artifactDigest` nicht (Verifikation V-1); heute folgenlos, weil kein
  Release-Nachweis `solid-check` ausweist. — **Ausgang:** weiter offen, Träger
  [`wave-008-release`](../in-progress/roadmap.md): Der Nachweis entscheidet, ob er
  `solid-check` ausweist; dann trägt der Bericht beide Felder.
- `make solid-fixtures` liest allein den Bericht des Falls `FAIL`; ein Bericht mit Status `PASS` oder `ERROR` hat keinen
  Fall. — **Ausgang:** entfallen als Risiko der Lieferung; die Grenze mit ihrem Trigger steht in
  `harness/sensors/solid-check.md` §Grenze.
- Der Ein-Personen-Betrieb liest den Bericht heute nicht maschinell; ein Feld ohne Leser driftet. — **Ausgang:** weiter
  offen, im Register: [`BEO-ALL/feld-ohne-leser`](../observations/BEO-ALL/feld-ohne-leser/observation.md).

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

- **Was hat funktioniert:** Die Zählung je Schlüssel fängt Umbenennen, Wegfall und Doppelung eines Feldes; von acht
  Mutationen der
  [Verifikation](../../../reviews/2026-12-02-slice-069-verifikation.md) sind fünf rot, die drei grünen liegen alle
  auf der benannten Grenze. `make gates` und die drei Durchstiche enden mit Exit 0 (Stand `29032d9`). Der Bau
  ist auf einer Maschine (w1), Review und Verifikation sind auf zwei anderen (w2, w3) gelaufen.
- **Was ging anders als geplant:**
  - Das [Review](../../../reviews/2026-12-02-slice-069.md) fand F-1: Die Menge von `SPEC-081` ließ `commit` und
    `artifactDigest` aus, die `SPEC-090` verlangt; F-2: `SPEC-079` verwies auf die Menge, der Typ trug sie
    nicht. Eingearbeitet in `2b72041` (Zusatzmenge für Gates im Release-Nachweis, `breakingChanges` heißt im
    Bericht `befunde[]`).
  - F-3: Kommentar und Sensor-Beschreibung sagten „je Befund einmal“, die Zählung ordnet keinen Schlüssel einem Befund
    zu; die Beschreibung nennt die Grenze jetzt vollständig (`be350c0`). F-4: Plan §3 und §4 hielten die Vorlage an
    den Menschen, die nicht stattfand (`6904be9`).
  - V-1: Dass der Bericht von `solid-check` `commit` und `artifactDigest` nicht trägt, stand nirgends; jetzt unter
    „Benannt statt gebaut“ (§3) und in §6. V-3: `environment-inventory.txt` fehlte in der Tabelle von §3, nachgezogen.
    V-4: Die Zeile von `solid-fixtures` in `harness/README.md` nannte weniger, als der Lauf fährt; nachgezogen.
  - V-2: Der Spec-Commit `2b72041` kam nach dem Review. Verifier (w3) und w2 haben ihn gelesen, ohne Widerspruch; w2
    nannte als INFO, dass „Artefaktversion trägt die Menge nicht“ unmittelbar nach dem Satz zu `commit` und
    `artifactDigest` steht und sich zweimal als Abgrenzung liest, vereinbar mit der Menge. Zweiter Leser w2, Nachricht
    2026-12-02 22:32, ohne eigenen Bericht; das Kästchen „reviewter Commit“ der DoD stützt sich darauf.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Spec-Commit,
  der nach dem Review entsteht, geht vor der Closure an einen zweiten Leser, mit eigenem Bericht oder Nachricht als
  Beleg; sonst prüft nur der Bauer, was er nachschärft (V-2; dasselbe Muster in der Closure von
  [`slice-065`](../done/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md), F-7). **Benannte Spec-Lücken:**
  `approvedBy?` gegen `approvals?`, Pflicht der Genehmigungsfelder und der `artifactDigest` über mehrere Artefakte
  (F-5, `SPEC-079`, `SPEC-074`), dazu ob der Release-Nachweis `solid-check` ausweist (V-1, `SPEC-081`), Träger
  [`wave-008-release`](../in-progress/roadmap.md). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-069.md`, kein Zähler gesetzt:
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-3: „je Befund einmal“ trägt die Zählung nicht)
  - `BEO-ALL/auslassung-ohne-benennung` (V-1: `commit` und `artifactDigest` fehlten im Bericht, ohne benannt zu sein)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-3, F-4)
  - `BEO-ALL/target-zeile-hinter-dem-inhalt` (V-4)
  - neu `BEO-ALL/spec-commit-nach-dem-review` (V-2; mit einer Datei für `slice-065`, F-7, dort ohne Klasse notiert)
  - neu `BEO-ALL/feld-ohne-leser` (zweites Risiko aus §6: weiter offen)
  - Die vier vorhandenen Klassen standen schon bei 3× oder mehr und sind `verkörpert`; die zwei neuen liegen bei
    2× und 1×, keine erreicht 3× mit diesem Slice.
- **Folge-Slices:** keine; Träger der offenen Punkte ist die Welle
  [`wave-008-release`](../in-progress/roadmap.md) (Zeile in der Roadmap). Die Berichte von `contract-test` bauen
  `wave-002-ports`, von `api-compatibility-check` `wave-008-release` auf der Feldmenge dieses Slice.
- **Carveouts:** keine.
- **Risiken aus §6:** alle fünf mit Ausgang (siehe §6): zwei entfallen, zwei weiter offen mit Träger
  `wave-008-release`, eines weiter offen im Register.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: kein Slice nötig, Träger ist
  `wave-008-release` mit Zeile in der Roadmap. Register: die Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/uebergebener-befund-ohne-traeger` (2×) ist der Anlass: F-12
ging von `slice-005` an die Closure der Welle, dieser Slice ist sein Träger. `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) als zweiter Liefer-Punkt der DoD.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
