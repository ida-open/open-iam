# Slice slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie: Zustandsmaschinen, Abläufe, Telemetrie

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
Sicht zur Pseudonymisierung und die Sequenzdiagramme der Sicht.

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-076`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustandsmaschinen der Neuberechnung, der Prozesse und der Rückführung, den Ablauf der
Zustellung ohne Messaging-Adapter, die Hintergrundarbeit und den Weg der Telemetrie als Diagramme und verweist auf die
Abschnitte, die sie festlegen; für die übrigen Abläufe der Spezifikation steht fest, welche ein Sequenzdiagramm haben.

**Übernimmt:** `slice-024`, `slice-025`, `slice-026`, `slice-027`. Den Gegenstand von `slice-025`, die Verlinkung der
Kennungen, gibt dieser Slice an `slice-077-sicht-verlinkung-der-kennungen` weiter (§3, Herkunft der Liefer-Punkte).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet.
- Das Verwerfen von Neuberechnungsaufträgen — Gegenstand von `slice-020`.
- Zustandsmaschinen über die in §2 genannten hinaus — kein Träger; ein Review-Befund legt dafür einen eigenen Slice an.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen der Sicht — Gegenstand von
  `slice-077-sicht-verlinkung-der-kennungen`; sie läuft nach den Diagrammen, weil danach keines mehr Zeilen ändert.
  Die Diagramme nennen ihre Abschnitte als Kennung.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Zustandsmaschinen.** Die Sicht führt
  - a) **Auftragsarten:** Zustandsdiagramme beider Auftragsarten, an `ARC-003` nach `SPEC-004` und an `ARC-043` nach
    `SPEC-119` Nr. 3;
  - b) **Prozessinstanz:** an `ARC-004` ein Zustandsdiagramm der Prozessinstanz und ein Ablaufdiagramm für Start, Warten
    und Wecken, mit Verweis auf `SPEC-005`, `SPEC-124`, `SPEC-454` und `SPEC-491`;
  - c) **Rückführung:** ein Zustandsdiagramm der Rückführung, das mit `SPEC-239` übereinstimmt.
- [ ] **Abläufe.** Die Sicht führt
  - a) **Zustellung:** ein Sequenzdiagramm der Zustellung ohne Messaging-Adapter nach `SPEC-492`, mit beiden
    Hintergrundarbeiten und dem Broker-Merkmal; die Diagramme zur Outbox nennen `SPEC-026`;
  - b) **Hintergrundarbeit:** ein Diagramm nach `SPEC-486`: welcher Worker oder Adapter welche Arbeit auslöst;
  - c) **Abgleich:** in §3 steht jede Zustandsmaschine und jeder Ablauf der Spezifikation gegen die Diagramme der
    Sicht; jede Lücke ist geschlossen oder führt einen Slice in `open/`.
- [ ] **Telemetrie.** Ein Diagramm an `ARC-058` zeigt den Weg der Telemetrie vom Kern über den Observability-Port und
  den OTLP-Adapter zum Collector nach `SPEC-455`, auch ohne gebundenen Adapter.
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

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Reihenfolge: zuerst der Abgleich (Abläufe, Abgleich), dann die Diagramme. Die Verlinkung folgt als `slice-077`, erst
  wenn dieser Slice in `done/` liegt: Sie erfasst die neuen Diagramme und ihre Verweise in einem Lauf, und nach ihr
  ändert kein Diagramm mehr Zeilen.
- Vor den Diagrammen steht in diesem Abschnitt ein vollständiger Abgleich: jede Zustandsmaschine der Spezifikation
  gegen die Diagramme der Sicht, auch die nicht in der Schreibweise `A → B` beschriebenen; dazu jeder Ablauf der
  Spezifikation gegen die Sequenzdiagramme der Sicht.
- Der Dateiname behält „verlinkung“: Die vier übernommenen Pläne und die Closure-Notiz von
  `wave-001-geruest-und-gates` nennen den Slice über ihn.

**Herkunft der Liefer-Punkte** — jede Zeile der Definition of Done der vier übernommenen Slices geht in den Punkt, den
die dritte Spalte nennt; nichts fällt weg. Die Punkte der DoD heißen nach ihrem Fett-Titel und dem Kurzbezeichner.

| Übernommen von | Liefer-Punkt dort | Hier |
|---|---|---|
| `slice-024` | Zustandsdiagramme beider Auftragsarten (`ARC-003`, `ARC-043`) | Zustandsmaschinen · Auftragsarten |
| `slice-024` | `ARC-004`: Prozessinstanz und Ablauf Start, Warten, Wecken | Zustandsmaschinen · Prozessinstanz |
| `slice-024` | Zustandsdiagramm der Rückführung | Zustandsmaschinen · Rückführung |
| `slice-026` | Sequenzdiagramm der Zustellung ohne Messaging-Adapter, Outbox nennt `SPEC-026` | Abläufe · Zustellung |
| `slice-026` | Diagramm der Hintergrundarbeit nach `SPEC-486` | Abläufe · Hintergrundarbeit |
| `slice-026` | Abgleich der Abläufe gegen die Sequenzdiagramme (mit dem aus `slice-024`) | Abläufe · Abgleich |
| `slice-027` | Diagramm an `ARC-058` nach `SPEC-455` | Telemetrie |
| `slice-025` | Links der `SPEC-*`-Nennungen und unter den Diagrammen | `slice-077` · Spezifikations-Kennungen |
| `slice-025` | Sprungmarken und Links der `ARC-*`-Kennungen | `slice-077` · Sicht-Kennungen |
| `slice-025` | Das Doku-Gate erzwingt beides, oder die Notiz begründet | `slice-077` · Auflösung der Links |

Die übrigen Zeilen der DoD der vier Geber sind weder Liefer-Punkt noch Closure-Pflicht; sie stehen hier wie dort:

| Zeile in den vier Gebern | Einordnung hier |
|---|---|
| `make gates` grün | Gate-Lauf, zählt nicht mit; steht unverändert in §2 |
| Review durchgeführt | Pflicht des Nehmers; der Bericht zur Übernahme prüft den Plan, nicht die Lieferung |
| Doku-Update in `docs/user/` | Die Sicht liegt in `spec/`; die Closure hakt die Zeile mit diesem Grund ab |

Das Risiko der Verlinkung (Zeilenlängen-Gate zählt Linkziele) gehört zu `slice-025` und steht jetzt in §6 von
`slice-077-sicht-verlinkung-der-kennungen`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/` (erfüllt), oder der Nutzer zieht den Slice
vor; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Abgleich findet weitere fehlende Diagramme oder mehr
  Lücken, als ein Slice trägt; ein Diagramm verlangt Änderungen an der Spezifikation; der Diff ist nicht in *einer*
  Review-Sitzung prüfbar. Der Schnitt dann nach Lieferwert: Zustandsmaschinen, Abläufe und Telemetrie je ein Slice.
- `in-progress` → `open` (blockiert — Carveout?): Ein Abschnitt widerspricht sich zu einem Zustand, Übergang oder
  Ablauf; `SPEC-455` widerspricht der Sicht.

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
- Der Slice trägt sieben Zusagen aus drei Slices in drei Liefer-Punkten und rund acht neue Diagramme; die Zählung der
  Größenregel zeigt weniger, als ein Lauf zu prüfen hat. Es ist eine Datei, aber ein großer Diff. — **Ausgang:** bei
  Closure; die Rückführung in §4 benennt den Schnitt.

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
Slice entsteht durch einen Umschnitt und gibt einen Teil davon weiter. Die Tabelle *Herkunft der Liefer-Punkte* in §3
führt je übernommene Zeile der Definition of Done ihren Platz, auch den Weg an `slice-077`; ein Verlust zeigt sich dort.
Das Review des Umschnitts fand einen Verweis, den er nicht nachzog (F-3 in
`docs/reviews/2026-12-02-umschnitt-sicht-slices.md`). Die Closure trägt das Ergebnis ins Register ein.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
