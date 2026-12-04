# Slice slice-177: Szenarien der Policy-Abfragen ohne Fall und Vollständigkeit der Rechterelevanz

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
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 1, Nr. 2, Nr. 4, Nr. 6, Nr. 7, Nr. 9 und Nr. 10 · `SPEC-385` · `SPEC-386` Nr.
1 · `SPEC-299` Nr. 2 b) · `SPEC-078`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-177`)

**Autor:** Claude Code (Architect, Folge des Reviews von `slice-162`). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Operationen `check`, `explain`, `objects` und `identities` von `PolicyQueryPort` führen Szenarien im
Testkit `blf-testing`, die gegen ein Testdouble laufen und unter Mutation rot werden, und `checkModel` nennt
`rightsRelevant` vollständig nach `SPEC-386` Nr. 1.

`SPEC-299` Nr. 2 b) verlangt Szenarien für jeden Driving Port;
[`slice-162`](../done/slice-162-policy-abfragen-modell-pruefen-simulieren-grenzen-und-pfade.md) baut sie für
`checkModel` und `simulate` (`PQP-SC-01` bis `PQP-SC-13`) und führt die übrigen vier Operationen mit `limits`, `path`,
`unconsidered` und `policy.query` als „benannt statt gebaut“. Der Architect hat die Formen und Lesarten in `SPEC-387`
Nr. 9 und Nr. 10 festgelegt; der Slice leitet daraus die Szenarien ab (Fixture-Kennung `PQP-SC-nn`, fortlaufend nach
`slice-162`, `portId` `policy-query`, Katalog der Verletzungen je Zusage im Muster von `slice-162`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Abfragen in `blf-policy` — `wave-004-kern`; hier stehen Fixture, Szenarien und Double.
- Isolationsfälle der Policy-Ports —
  [`slice-163`](../in-progress/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md).
- Die Lesbarkeit von Werten und Objekten (`SPEC-387` Nr. 5, Nr. 8 Satz 3) und die Offenlegung in `matched`
  (`undisclosed`): Das Szenario hat keine Datenhaltung, der Lesestand ist ohne sie nicht beobachtbar; die Szenarien
  tragen den Teil-Vermerk.
- Der Cursor (`SPEC-387` Nr. 7 c)): Schlüssel und Authentisierung hängen am Driven Port `CursorKeyProvider`, den ein
  Fall eigener Art prüft; die Seiten und `nextCursor` laufen im Szenario, die Authentisierung nicht.
- `limits` bei einem anderen `FAILED` als `POLICY_LIMIT_EXCEEDED` wegen `POLICY_MAX_DEPTH` oder `POLICY_MAX_EFFORT`:
  `SPEC-387` Nr. 10 g) legt sie nicht fest, das Szenario fragt sie nicht ab.
- Die Rückwärts-Auflösung des Wegs (`SPEC-385` Nr. 5, welche Seite zuerst): Sie ist am Port nur über `limits.effort`
  sichtbar und gehört zur Umsetzung.
- `path` einer Regel mit leerem Weg: Ob eine Regel einen leeren Weg haben kann, steht in der Spezifikation nicht; kein
  Szenario liest den Fall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `check` und `explain` führen Szenarien nach `SPEC-387` Nr. 2 bis Nr. 6, Nr. 9 d), e) und Nr. 10 e) bis g) —
      Entscheidung des Handelnden und der Abwesenden (`POSSIBLE`, `unconsidered`, `outcome` `DENY` bei allein
      unberücksichtigter Erlaubnis, `complete`), `policy.query` je Eintrag (`ACCESS_DENIED`), Stapel und leere Liste,
      `limits` und `path` — im Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble und rot gegen eines
      mit Verletzung (je Szenario mindestens eine, die es und nur die Szenarien färbt, die dieselbe Zusage prüfen).
- [ ] `objects` und `identities` führen Szenarien nach `SPEC-387` Nr. 4, Nr. 7 und Nr. 9 f) — Kandidaten aufsteigend,
      `restrictedToReadable`, `complete`, `nextCursor` auch bei leerer Seite, Abbruch mit `FAILED` ohne Teilergebnis,
      `model` fehlt ohne aktives Modell — mit derselben Prüfung unter Verletzung; ein Teil, den die Szenarien nicht
      prüfen, steht als Teil-Vermerk.
- [ ] `rightsRelevant` von `checkModel` nennt die Menge nach `SPEC-386` Nr. 1 und `SPEC-387` Nr. 10 i): `owners` und
      `roleOwner`, `reviewer`, die transitive Hülle berechneter Attribute laut `dependencyGraph`; die Fixture führt
      dafür die Angaben der Modelle, `PQP-SC-01` liest sie, und das Double ohne die Hülle färbt es rot.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/testing/blf-testing/src/main` (Fixture, Einstieg, Szenario-Dateien von `PolicyQuery`) | update | Szenarien zu `check`, `explain`, `objects`, `identities`; Angaben der Modelle um `roleOwner`, `reviewer` und berechnete Attribute |
| `blf/testing/blf-testing/src/test` (Double `MemoryPolicyQuery`, `PolicyQueryDefect`, Verletzungstest, `ContractGateTest`) | update | die vier Operationen im Double statt `UnsupportedOperationException`; Verletzungen je Zusage; Bericht führt die Kennungen |
| `docs/developer/bauen-und-testen.md` | update | die Zeile von `make contract-test` nennt die Operationen, die der Port führt, ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Szenario-Tabelle (Kennung, Gegenstand, Wächter) nach seiner Lesung von `SPEC-387` Nr. 2 bis
Nr. 10; Kennungen und Aufbau, die die Spezifikation nicht festlegt, wählt er und nennt sie als Lücke.

**Szenarien (Plan des Implementers).** Die Fixture führt zusätzlich Objekte und Identitäten eines Mandanten, Beziehungen
zwischen Knoten und je Regel die Angaben: liest `call.*` oder `principal.*`, trifft nur auf bestimmte Objekte bzw.
Identitäten zu, nennt einen Beziehungsweg, scheitert an einer Grenze. Je Szenario die Zusage; die Verletzungen je
Zusage stehen in `PolicyQueryDefect` und in der Menge je Szenario des Verletzungstests.

| Kennung | Operation | Zusage |
|---|---|---|
| `PQP-SC-14` | `check` | Handelnder: `ALLOW`, `DENY`, `HIDE` mit `complete`, `model`; `SELF` gleich eigene Identität; Reihenfolge |
| `PQP-SC-15` | `check` | Abwesender: `POSSIBLE`, `unconsidered` (aufsteigend, ohne Doppel, nur Aktion und Typ der Frage), `DENY` bei allein unberücksichtigter Erlaubnis |
| `PQP-SC-16` | `check` | `policy.query` je Eintrag: `DENY` mit `ACCESS_DENIED` für den Eintrag, `SELF` und eigene Identität ohne |
| `PQP-SC-17` | `check` | Stapel: leere Liste, `POLICY_BATCH_MAX`, einer darüber |
| `PQP-SC-18` | `check`, `explain` | nicht aktive Identität: `DENY`; Erklärung allein mit `identityStatus` |
| `PQP-SC-19` | `explain` | `matched` nennt jede zutreffende Regel; `NO_PERMIT` allein bei `DENY` ohne Verbot |
| `PQP-SC-20` | `explain` | Abwesender wie `check`; `policy.query` ist `ACCESS_DENIED` |
| `PQP-SC-21` | `explain` | `limits`: Tiefe ohne und mit Weg, bei `POLICY_MAX_DEPTH` und `POLICY_MAX_EFFORT` |
| `PQP-SC-22` | `explain` | `path`: Schritte, Richtung, Kennungen vom Objekt zur Identität; ohne Weg keiner |
| `PQP-SC-23` bis `-27`, `-28` bis `-32` | `objects`, `identities` | je fünf: Kandidaten, Abwesender, Seiten, Abbruch, Form und `policy.query` |
| `PQP-SC-33` | beide | ohne aktives Modell: leere Liste, ohne `model` |

**Benannt statt gebaut (Teil-Vermerk der Szenarien):** `SPEC-387` Nr. 3 ohne vorbehaltene Aktion, Systemrolle und
Bedingung entscheidender Handlungen; Nr. 2 ohne die Gültigkeit der Rollen zum Zeitpunkt des Abrufs; Nr. 5 und Nr. 8
ohne Lesbarkeit von Werten und Objekten je Bestandteil (Lesbarkeit der Kandidaten allein über `object.read` je
Objekt); Nr. 6 ohne den gemeinsamen Lesestand; Nr. 7 c) ohne Authentisierung des Cursors.

**Lücken der Spezifikation, die der Lauf antraf:** (1) `POSSIBLE` und `complete` einer abwesenden Identität, wenn
keine Regel `call.*` oder `principal.*` liest (Nr. 2 sagt „`complete` ist falsch, statt `ALLOW` steht `POSSIBLE`“,
Nr. 7 a) „`complete` allein, ob alle Regeln berücksichtigt sind“): kein Szenario liest den Fall. (2) `unconsidered`
einer Liste über mehrere Kandidaten: Szenarien führen nur Kandidaten eines Typs, an dem die Menge gleich ist.
(3) `matched.permission` und die Reihenfolge von `matched`: kein Szenario liest sie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-162`](../done/slice-162-policy-abfragen-modell-pruefen-simulieren-grenzen-und-pfade.md) liegt in `done/`
(Fixture, Einstieg und Double, auf denen der Slice aufbaut), und kein Slice, der dieselben Dateien in `blf-testing`
ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make contract-test` führt dann jede Operation der
Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fixture für berechnete Attribute wächst zu einem eigenen
  Modell (Ausdrücke, `dependencyGraph`); der dritte Liefer-Punkt trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Operationen wird in Name, Operation oder
  Typ geändert.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil vier Operationen und die Fixture für berechnete Attribute
  zusammenkommen — **Ausgang:** bei Closure.
- Eine Zusage der Operationen lässt sich ohne Datenhaltung nicht beobachten; das Szenario wäre eine Erfindung —
  **Ausgang:** bei Closure (Teil-Vermerk statt Szenario).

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
jede DoD-Zeile gegen die Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder
Sicherung ein Fall, der unter ihrem Bruch rot wird, auch für den Verbot-Zweig und die Ränder der Entscheidungsfolge;
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` (offen): jeder Teil, den der Slice nicht baut, hat oben seinen Grund oder
einen Träger; `BEO-ALL/eingabepruefung-vor-berechtigung` (offen): ein Fall je Operation mit verletzter Berechtigung und
verletzter Form (`SPEC-387` Nr. 10 a)).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
