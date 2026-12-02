# Slice slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie: Diagramme, Telemetrie, Verlinkung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz).

**Berührte Spec-Stellen:** `SPEC-004`, `SPEC-005`, `SPEC-026`, `SPEC-119`, `SPEC-124`, `SPEC-239`, `SPEC-454`,
`SPEC-455`, `SPEC-486`, `SPEC-491`, `SPEC-492`; `ARC-003`, `ARC-004`, `ARC-043`, `ARC-057`, `ARC-058`, die Stellen der
Sicht zur Pseudonymisierung und die Sequenzdiagramme der Sicht; die Verlinkung berührt `spec/architecture.md` im
Ganzen.

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustandsmaschinen (Neuberechnung, Prozesse, Rückführung), die Abläufe (Zustellung
ohne Messaging-Adapter, Hintergrundarbeit) und den Weg der Telemetrie als Diagramme und verweist auf die Abschnitte, die
sie festlegen; jede `SPEC-*`- und `ARC-*`-Nennung der Sicht außerhalb der Diagramme führt als Link zu ihrer Definition.

**Übernimmt:** `slice-024`, `slice-025`, `slice-026`, `slice-027`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet.
- Das Verwerfen von Neuberechnungsaufträgen — Gegenstand von `slice-020`.
- Zustandsmaschinen über die in §2 genannten hinaus — Gegenstand von `slice-015`.
- Die Verlinkung innerhalb von `spec/specification.md` — der Diff träfe jeden laufenden Review-Slice.
- Kennungen in Mermaid-Diagrammen — sie tragen keine Links.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — die Verlinkung ändert keine Aussage;
  anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Zustandsmaschinen und Abläufe als Diagramme.** Die Sicht führt
  - a) Zustandsdiagramme beider Auftragsarten: an `ARC-003` nach `SPEC-004` und an `ARC-043` nach `SPEC-119` Nr. 3;
  - b) an `ARC-004` ein Zustandsdiagramm der Prozessinstanz und ein Ablaufdiagramm für Start, Warten und Wecken, mit
    Verweis auf `SPEC-005`, `SPEC-124`, `SPEC-454` und `SPEC-491`;
  - c) ein Zustandsdiagramm der Rückführung, das mit `SPEC-239` übereinstimmt;
  - d) ein Sequenzdiagramm der Zustellung ohne Messaging-Adapter nach `SPEC-492`, mit beiden Hintergrundarbeiten und
    dem Broker-Merkmal; die Diagramme zur Outbox nennen `SPEC-026`;
  - e) ein Diagramm der Hintergrundarbeit nach `SPEC-486`: welcher Worker oder Adapter welche Arbeit auslöst;
  - f) einen Abgleich in §3: jede Zustandsmaschine und jeder Ablauf der Spezifikation gegen die Diagramme der Sicht;
    jede Lücke ist geschlossen oder führt einen Slice in `open/`.
- [ ] **Weg der Telemetrie.** Ein Diagramm an `ARC-058` zeigt den Weg der Telemetrie vom Kern über den
  Observability-Port und den OTLP-Adapter zum Collector nach `SPEC-455`, auch ohne gebundenen Adapter.
- [ ] **Verlinkung der Kennungen.**
  - a) Jede `SPEC-*`-Nennung der Sicht außerhalb der Diagramme ist auf ihren Abschnitt der Spezifikation verlinkt, und
    unter jedem Diagramm stehen die Abschnitte, die es zeigt, als Links;
  - b) jede `ARC-*`-Definition der Sicht hat eine Sprungmarke, und jede Nennung außerhalb der Diagramme verlinkt sie;
  - c) das Doku-Gate erzwingt a) und b) für die Sicht, oder die Closure-Notiz begründet, warum es das nicht kann.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Zustands-, Ablauf-, Sequenz- und Telemetrie-Diagramme samt Verweisen |
| `spec/architecture.md`, `.d-check.yml` | update | Links und Sprungmarken, per Skript erzeugt, nach den Diagrammen |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Reihenfolge: zuerst der Abgleich (Punkt 1 f), dann die Diagramme, dann die Verlinkung — sie erfasst die neuen
  Diagramme und ihre Verweise in einem Lauf; nach ihr ändert kein Diagramm mehr Zeilen.
- Vor den Diagrammen steht in diesem Abschnitt ein vollständiger Abgleich: jede Zustandsmaschine der Spezifikation
  gegen die Diagramme der Sicht, auch die nicht in der Schreibweise `A → B` beschriebenen; dazu jeder Ablauf der
  Spezifikation gegen die Sequenzdiagramme der Sicht.
- Die Verlinkung zählt vor dem Umbau, ob das Zeilenlängen-Gate Linkziele mitzählt.

**Herkunft der Liefer-Punkte** — jede Zeile der Definition of Done der vier übernommenen Slices geht in den Punkt, den
die dritte Spalte nennt; nichts fällt weg.

| Übernommen von | Liefer-Punkt dort | Hier |
|---|---|---|
| `slice-024` | Zustandsdiagramme beider Auftragsarten (`ARC-003`, `ARC-043`) | 1 a) |
| `slice-024` | `ARC-004`: Prozessinstanz und Ablauf Start, Warten, Wecken | 1 b) |
| `slice-024` | Zustandsdiagramm der Rückführung | 1 c) |
| `slice-026` | Sequenzdiagramm der Zustellung ohne Messaging-Adapter, Outbox nennt `SPEC-026` | 1 d) |
| `slice-026` | Diagramm der Hintergrundarbeit nach `SPEC-486` | 1 e) |
| `slice-026` | Abgleich der Abläufe gegen die Sequenzdiagramme (mit dem Abgleich aus `slice-024`) | 1 f) |
| `slice-027` | Diagramm an `ARC-058` nach `SPEC-455` | 2 |
| `slice-025` | Links der `SPEC-*`-Nennungen und unter den Diagrammen | 3 a) |
| `slice-025` | Sprungmarken und Links der `ARC-*`-Kennungen | 3 b) |
| `slice-025` | Das Doku-Gate erzwingt beides, oder die Notiz begründet | 3 c) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/` (erfüllt); die Reihenfolge unter den
wellenlosen Folge-Slices steht im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Abgleich findet weitere fehlende Diagramme oder mehr
  Lücken, als ein Slice trägt; ein Diagramm verlangt Änderungen an der Spezifikation; die Zeilenlänge der Sicht lässt
  sich mit Links nicht einhalten; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann nach
  Lieferwert: Diagramme einerseits, Verlinkung andererseits.
- `in-progress` → `open` (blockiert — Carveout?): Ein Abschnitt widerspricht sich zu einem Zustand, Übergang oder
  Ablauf; `SPEC-455` widerspricht der Sicht; das Gate verlangt eine Änderung, die eine Entscheidung braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Diagramme veralten, wenn sich die Zustände in der Spezifikation ändern. — **Ausgang:** bei Closure.
- Die Diagramme veralten, wenn sich Abläufe in der Spezifikation ändern. — **Ausgang:** bei Closure.
- Das Diagramm der Telemetrie veraltet mit dem Port. — **Ausgang:** bei Closure.
- Das Zeilenlängen-Gate zählt Linkziele mit; das ist vor dem Umbau zu prüfen. — **Ausgang:** bei Closure.
- Der Slice trägt zehn Zusagen aus vier Slices in drei Liefer-Punkten; die Zählung der Größenregel zeigt weniger, als
  ein Lauf zu prüfen hat. Es ist eine Datei, aber ein großer Diff. — **Ausgang:** bei Closure; die Rückführung in §4
  benennt den Schnitt.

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

**Vorgelagert — offene Beobachtungen sichten:** Treffer `BEO-ALL/umschnitt-verliert-entschiedenes` (1×): Dieser
Slice entsteht durch einen Umschnitt. Die Tabelle *Herkunft der Liefer-Punkte* in §3 führt je übernommene Zeile der
Definition of Done ihren Platz; ein Verlust zeigt sich dort. Die Closure trägt das Ergebnis ins Register ein.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
