# Slice slice-196: Fehlercodes der Mandantenmehrdeutigkeit und der Gleichheitsauswahl in `blf-api`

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-302` · `SPEC-292` · `SPEC-238` · `SPEC-300` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-196`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ErrorCode` in `blf-api` führt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und
`PSEUDONYM_QUERY_UNSUPPORTED`, und die Szenarien von `BusinessLogicRuntime` in `blf-testing` prüfen, was ein Adapter
mit ihnen tut. Die Spezifikation legt die drei Codes fest (`SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3 und die
Fehlertabelle); es fehlt der Eintrag im Enum, nicht eine Entscheidung. Quelle: Verifikation von `slice-171` (V-1) zu
`G-171-7`, den der Plan von `slice-171` als „Architect-Frage, Träger offen“ führte; `grep` über `docs/plan` findet die
Codes außerhalb von `slice-171` nirgends, auch nicht in `slice-167`, `slice-173` und `slice-185`. Wo ein Code an der
Eingabe des Ports nicht auslösbar ist, steht er als Teil-Vermerk mit Träger statt als Fall.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung, die die Codes wirft (Mandantenkontext, Gleichheitsauswahl, Pseudonymabfragen) — `wave-004-kern`; die
  Szenarien laufen gegen Doubles des Testkits.
- Fehlercodes anderer Bereiche, die `ErrorCode` nicht führt (Governance, Zielkonfiguration, Bestandsaufnahme,
  Aufträge, Rollen, Zuweisungen) — `wave-005-iam`; die Zeile der Welle trägt sie mit Trigger, und kein Fall, der einen
  solchen Code nennt, steht vor dem Eintrag.
- Eine Änderung der Spezifikation — nicht nötig, sie entscheidet die drei Codes schon; findet der Lauf einen
  Widerspruch (Status, Auslöser, Prüfreihenfolge), nennt er ihn als Frage an den Architect statt zu wählen.
- Die übrigen Lücken aus dem Plan von `slice-171` (`G-171-1` bis `G-171-6`, `G-171-8`) — `slice-198` und `slice-243`.

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `ErrorCode` führt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED`
      mit KDoc, das die Stelle der Spezifikation nennt (`SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3); der Signaturstand
      nach `slice-147` führt sie, und liegt er schon, ist er nachgezogen.
- [x] Je Code ein Szenario oder eine Schärfung eines Szenarios in `blf-testing` (`BLR-SC-02` für den Mandanten,
      `BLR-SC-12` für die Gleichheitsauswahl), grün gegen das vertragskonforme Double und rot gegen eine Verletzung, die
      es und nur die Szenarien färbt, die dieselbe Zusage prüfen oder deren Aufbau die Operation ruft;
      `PSEUDONYM_QUERY_UNSUPPORTED`
      hat keinen Fall (die Welt der Fixture führt kein pseudonymisiertes Attribut, der Port könnte ihn über
      `addressUse` auslösen) und steht namentlich im Teil-Vermerk mit Träger; `TENANT_CONTEXT_AMBIGUOUS` bei einem
      Mandantenclaim mit mehreren Werten löst der Port nicht aus und steht ebenso im Teil-Vermerk.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | drei Einträge in `ErrorCode` nach `SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3 |
| `blf/testing/blf-testing/src/main` | update | `BLR-SC-02` (Mandant mehrdeutig) und `BLR-SC-12` (Gleichheitsauswahl); Teil-Vermerk des Ports |
| `blf/testing/blf-testing/src/test` | update | je Code eine Verletzung im Katalog `DrivingDefect`, Mengengleichheit in `DrivingViolationTest` |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche weitere Datei den Enum liest (Zuordnung zu einem Status, Vollständigkeitsprüfung gegen die Fehlertabelle),
ergänzt der Implementer nach `grep` auf `ErrorCode`; die Spezifikation führt die Zuordnung der drei Codes (400 bzw. 422)
in ihrer Fehlertabelle.

**Gemessen vor dem Code:** Der Slice liegt in `in-progress/` (Anspruch auf `main`), `slice-171` in `done/`;
`slice-173` und `slice-198` liegen nicht in `in-progress/`. `grep` auf `ErrorCode.entries` und `ErrorCode.values` findet
allein `ErrorCodeTest`; keine Stelle bildet den Enum auf einen Status ab oder zählt ihn.
Einen Signaturstand führt das Repo nicht (`slice-147` liegt nicht in `done/`), nachzuziehen ist nichts.
`AttributeQuery` trägt `tenantId`, `addressUse`, `cursor`, `limit` und den Wert; `from`, `to`, `prefix`, `contains`,
`pattern` und `sort` (`SPEC-238` Nr. 3 b)) kennt der Port nicht. Die Welt der Fixture (`RuntimeWorld`) führt
`KEY` (`@Unique`, `@Indexed`), `REF` (`@Indexed`), `NOTE` (ohne Index) und `FLAG`; ein pseudonymisiertes Attribut führt
sie nicht.

**Gebaut — `blf-api`:** `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED` in
`ErrorCode` mit KDoc und Stelle der Spezifikation; `ErrorCodeTest` führt die drei Namen in der Menge, im Wert nach
außen (`valueOf`) und in der Meldung ohne Text, nach dem Muster der vier `SOURCE_*`-Codes.

**Gebaut — Szenarien (`portId` `business-logic-runtime`):**

| Code | Szenario | Fall (Spezifikation) |
|---|---|---|
| `TENANT_CONTEXT_AMBIGUOUS` | `BLR-SC-02` | je Operation (`validate`, `evaluate`, `analyzeDependencies`, `findByAttribute`) Kontext A und Eingabe B, dann Kontext B und Eingabe A (`SPEC-300` Nr. 2 a), `SPEC-456` Nr. 1); je Operation ein Principal ohne jedes Recht mit anderem Mandanten: `TENANT_CONTEXT_AMBIGUOUS`, nicht `ACCESS_DENIED` (`SPEC-300` Nr. 3 a) vor c)) |
| `QUERY_ATTRIBUTE_NOT_INDEXED` | `BLR-SC-12` | `NOTE` ohne Index ergibt den Code, auch mit `limit` 0, `limit` 1001, Cursor ohne Kennung und Wert falschen Typs (Schritt (4) vor der Eingabe, `SPEC-238` Nr. 3 c)); ein Principal ohne Leseberechtigung für den Typ erhält `ACCESS_DENIED` (Schritt (1) vor (4)); das nicht deklarierte Attribut bleibt `ACCESS_DENIED` (Schritt (2), Fall besteht) |

Je Zusage eine Verletzung im Katalog `DrivingDefect`, die allein das Szenario färbt, das sie prüft
(`DrivingViolationTest` hält die Mengengleichheit): je Operation eine, die verschiedene Mandanten annimmt
(`RT_VALIDATE_`, `RT_EVALUATE_`, `RT_ANALYZE_`, `RT_FIND_TENANT_MISMATCH_ACCEPTED`), eine, die `TENANT_CONTEXT_MISSING`
meldet (`RT_TENANT_MISMATCH_AS_MISSING`), eine mit der Berechtigung vor dem Mandanten
(`RT_TENANT_MISMATCH_AFTER_ACCESS`); für den Index eine, die ihn nicht prüft (`RT_FIND_NOT_INDEXED_ACCEPTED`), eine mit
falschem Code (`RT_FIND_NOT_INDEXED_AS_INVALID`), je eine mit dem Index vor der Leseberechtigung für den Typ
(`RT_FIND_INDEX_BEFORE_TYPE_READ`), vor der Deklaration (`RT_FIND_INDEX_BEFORE_DECLARATION`) und nach `limit`, Cursor
und Typ des Werts (`RT_FIND_INDEX_AFTER_LIMIT`, `_AFTER_CURSOR`, `_AFTER_VALUE_TYPE`). Das Testdouble `MemoryRuntime`
führt `NOTE` und `FLAG` ohne Index, `KEY` und `REF` mit.

**Mutationsprobe (Wegwerf-Kopie des Stands, nicht im Arbeitsbaum):** Je Lauf entfiel in der Kopie eine Stelle der
Szenarien oder wurde entschärft; `DrivingViolationTest` und `ErrorCodeTest` liefen danach. Ohne Mutation: beide grün
(`ErrorCodeTest` mit den drei neuen Namen gefahren). Rot wurden genau die Verletzungen der Spalte „Rot“, jede andere
blieb grün. Die Zeilen sind die Läufe; fünf Verletzungen teilen sich einen Lauf, weil mehrere Fälle sie färben.

| Mutation | Rot (Verletzung, deren Färbung verloren ging) |
|---|---|
| `BLR-SC-02`: Operation `validate` aus der Liste der Aufrufe | `RT_VALIDATE_TENANT_MISMATCH_ACCEPTED` |
| dasselbe mit `evaluate` | `RT_EVALUATE_TENANT_MISMATCH_ACCEPTED` |
| dasselbe mit `analyzeDependencies` | `RT_ANALYZE_TENANT_MISMATCH_ACCEPTED` |
| dasselbe mit `findByAttribute` | `RT_FIND_TENANT_MISMATCH_ACCEPTED` |
| `BLR-SC-02`: beide Schleifen prüfen statt des Codes nur eine Ausnahme | `RT_TENANT_MISMATCH_AS_MISSING`, `RT_TENANT_MISMATCH_AFTER_ACCESS` |
| `BLR-SC-02`: Schleife über den Principal ohne Recht entfällt | `RT_TENANT_MISMATCH_AFTER_ACCESS` |
| `BLR-SC-12`: alle fünf Fälle mit `NOTE` und dem vollen Principal entfallen | `RT_FIND_NOT_INDEXED_ACCEPTED`, `RT_FIND_NOT_INDEXED_AS_INVALID`, `RT_FIND_INDEX_AFTER_LIMIT`, `_AFTER_CURSOR`, `_AFTER_VALUE_TYPE` |
| `BLR-SC-12`: nur der Fall mit Cursor ohne Kennung entfällt | `RT_FIND_INDEX_AFTER_CURSOR` |
| `BLR-SC-12`: nur der Fall mit Wert falschen Typs entfällt | `RT_FIND_INDEX_AFTER_VALUE_TYPE` |
| `BLR-SC-12`: beide Fälle mit `limit` (0 und 1001) entfallen | `RT_FIND_INDEX_AFTER_LIMIT` |
| `BLR-SC-12`: der Fall mit `NOTE` und dem Principal ohne Leseberechtigung für den Typ entfällt | `RT_FIND_INDEX_BEFORE_TYPE_READ` |
| `BLR-SC-12`: die Zeile mit dem nicht deklarierten Attribut entfällt (Zeile aus `slice-171`) | `RT_FIND_INDEX_BEFORE_DECLARATION`, `RT_FIND_UNDECLARED_ATTRIBUTE_ALLOWED` |
| `ErrorCode`: Eintrag `PSEUDONYM_QUERY_UNSUPPORTED` entfällt | zwei Fälle von `ErrorCodeTest` |

Beobachtet: Entfällt allein der Fall mit `limit` 0, bleibt `RT_FIND_INDEX_AFTER_LIMIT` rot, weil `limit` 1001 dieselbe
Verletzung färbt; die beiden Ränder sind für diese Zusage nicht unterscheidend. `RT_FIND_INDEX_BEFORE_DECLARATION` färbt
die Zeile aus `slice-171`, keinen Fall dieses Slice. `RT_TENANT_MISMATCH_AS_MISSING` und `_AFTER_ACCESS` hängen am Code
der beiden Schleifen: Prüfen sie keinen Code, bleiben beide grün. Die Indexmenge des Doubles steht an einem Ort
(`Declared` in `MemoryRuntime`, neben der Art des Attributs).

**Benannt statt gebaut:**

- `PSEUDONYM_QUERY_UNSUPPORTED` hat keinen Fall. Der Port kann ihn auslösen (`addressUse` `VALUE` oder `OTHER` auf einem
  pseudonymisierten Attribut, `SPEC-238` Nr. 3 a)), aber die Welt der Fixture führt kein pseudonymisiertes Attribut, und
  seine Gleichheitsauswahl verlangt die Berechtigung `pseudonym.query` (Schritt (2a)) und das Audit (Nr. 3 e)); beides
  trägt die Fixture heute nicht. Die Bereichs-, Teiltext-, Muster- und Sortierabfrage (Nr. 3 b)) hat am Port keine
  Eingabe. Träger: `wave-004-kern`, der Slice, der die Pseudonymabfrage umsetzt und die Fixture um ein
  pseudonymisiertes Attribut erweitert; Trigger: sein Start. Der Teil-Vermerk der zwölf Szenarien nennt es.
- `TENANT_CONTEXT_AMBIGUOUS` für einen Mandantenclaim mit mehreren Werten (`SPEC-300` Nr. 2 c)): Der Wert entsteht im
  Driving Adapter vor dem Port; am Port ist er nicht auslösbar. Träger: der Slice, der den OIDC-Adapter
  (`blf-security-oidc`) baut; Trigger: sein Start.
- Die Reihenfolge von `addressUse` `OTHER` (`SCHEMA_VALIDATION_FAILED` bei einem nicht pseudonymisierten Attribut)
  gegen `QUERY_ATTRIBUTE_NOT_INDEXED`: kein Fall (Lücke G-196-1).
- Die Reihenfolge von `NOT_INITIALIZED` gegen `TENANT_CONTEXT_AMBIGUOUS` und gegen `TENANT_CONTEXT_MISSING` bei einem
  nicht initialisierten Port: kein Fall (Lücke G-196-2).

**Spec-Lücken (Architect-Frage, Träger offen, Trigger: seine Antwort; kein Fall setzt eine als Wahrheit):**

- G-196-1 `SPEC-238` Nr. 3 a) und c): Die Prüfreihenfolge nennt `addressUse` `OTHER` für ein nicht pseudonymisiertes
  Attribut (`SCHEMA_VALIDATION_FAILED`) nicht; Schritt (4) nennt `QUERY_ATTRIBUTE_NOT_INDEXED` vor „`value`, `cursor`,
  `limit`“. Bei `NOTE` mit `OTHER` ist offen, welcher Code gilt; kein Fall nennt die Kombination.
  Architect-Frage, Träger offen, Trigger: seine Antwort.
- G-196-2 `SPEC-300` Nr. 3: Die Prüfung am Driving Port nennt `NOT_INITIALIZED` nicht; `BLR-SC-01` prüft allein
  `NOT_INITIALIZED` vor `READY`, `BLR-SC-02` allein den Mandanten bei `READY`.
  Architect-Frage, Träger offen, Trigger: seine Antwort.

**Gelesen wurden (nicht geändert):** `SPEC-025`, `SPEC-238` Nr. 2 und 3, `SPEC-253` Nr. 3, `SPEC-292`, `SPEC-300`
Nr. 2 und 3, `SPEC-302`, `SPEC-456` Nr. 1. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-171` liegt in `done/` (er ändert in `blf-testing` dieselben Szenarien und
denselben Katalog), und kein Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert (`slice-173`,
`slice-198`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand die drei Codes
führt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Codes verlangen am Port Eingaben, Typen oder
  Signaturen, die über `Errors.kt` hinausgehen; der Slice teilt sich dann in den Enum und die Fälle.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich bei einem der drei Codes
  (Status, Auslöser, Prüfreihenfolge); der Lauf nennt die Frage dem Architect, statt zu wählen.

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

- `PSEUDONYM_QUERY_UNSUPPORTED` hat keinen Fall, `TENANT_CONTEXT_AMBIGUOUS` bei einem Mandantenclaim mit mehreren
  Werten lässt sich am Port nicht auslösen; beide stehen als Teil-Vermerk statt als Fall — **Ausgang:** weiter offen;
  Träger: Halbsatz der Roadmap-Zeilen `wave-004-kern` (erster Slice mit Gleichheitsauswahl über ein pseudonymisiertes
  Attribut) und `wave-006-adapter` (Start von `blf-security-oidc`); Trigger: Start des jeweiligen Slice.
- Eine Stelle, die jeden `ErrorCode` abbildet oder zählt (Zuordnung zu einem Status, Vollständigkeitsprüfung), kennt die
  drei Einträge nicht — **Ausgang:** entfallen; `make gates` und die Tests von `blf-api` sind grün, keine solche
  Stelle fand sich.
- `G-196-1` (Prüfreihenfolge von `addressUse` `OTHER` gegen `QUERY_ATTRIBUTE_NOT_INDEXED`) und `G-196-2`
  (`NOT_INITIALIZED` am Driving Port) — **Ausgang:** weiter offen; Träger: `slice-243`; Trigger: Start des
  Laufzeit-Falllaufs, bei G-196-2 nach `SPEC-428` Nr. 2 a) und b).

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

Gegenstand: Die Fälle zu `PSEUDONYM_QUERY_UNSUPPORTED` und zum Mandantenclaim mit mehreren Werten gehen an die Slices,
die die Roadmap-Zeilen `wave-004-kern` und `wave-006-adapter` nennen, die Lücken `G-196-1` und `G-196-2` an
`slice-243`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 384 Fälle PASS; die 13 neuen
  Verletzungen färben je genau ihr Szenario (Mengengleichheit in `DrivingViolationTest`), die Mutationsprobe lief auf
  alle 13, die Verifikation bestätigte vier. Beleg: Die drei Durchstich-Targets enden auf `main` (2c2b6a1b, Vorfahr
  des Closure-Stands; seither änderten sich allein Testkits, Doku und Stempel) mit Exit 0; `make gates` auf dem
  Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Die DoD nahm nur Codes aus, die der Port nicht auslösen kann;
  `PSEUDONYM_QUERY_UNSUPPORTED` ist auslösbar, aber die Fixture führt kein pseudonymisiertes Attribut, deshalb steht er
  als Teil-Vermerk; die DoD ist angeglichen. Die Träger der Reste waren erst Text und stehen jetzt in Roadmap und
  `slice-198`. Der Review fand die Mutationsprobe auf vier von dreizehn Verletzungen beschränkt und die Indexmenge im
  Double doppelt geführt; beides ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-196-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-196-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Code, den
  ein Slice im Enum nachträgt, bekommt im selben Slice einen Fall oder einen Teil-Vermerk mit namentlich genanntem Code
  und einem Träger, der in der Roadmap oder in einem Slice steht, nicht „der Slice, der X baut“. Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Review F-1, Verifikation V-1)
  trat wieder auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-198` und `slice-243`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
`G-171-7` trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): V-1 der Verifikation
von `slice-171` steht hier, nicht als „Vorschlag“; `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (offen): `G-171-7` steht
in `slice-171` als „Architect-Frage, Träger offen“ und nennt diesen Slice erst mit der Closure von `slice-171`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
