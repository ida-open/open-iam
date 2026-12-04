# Slice slice-166: Kennungen und Abweisungen von Rückführung, Läufen und Ablage nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-239` · `SPEC-241` · `SPEC-288` · `SPEC-346` · `SPEC-411` · `SPEC-484`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-166

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Typen der Kennungen und die Abweisungen der Driving Ports und der Ablage folgen der Festlegung der
Spezifikation für die Lücken von `slice-138`: Typ von `grantId`, `runId`, `cursor`, `markId` und `payload` (G-4, heute
`UUID`, `UUID`, `String`, `String` und kanonisches JSON als `String`), der Übergang nach `EXPIRED` (G-5), der Aufruf,
an dem ein stabiles Attribut `REIDENTIFICATION_NOT_POSSIBLE` ist (G-6), der Code der Abweisung von `execute` durch
einen anderen Principal als den Anfordernden und von `execute` in `REQUESTED` und `REJECTED` (G-9a), dazu die Ordnung
von `list` der Läufe nach `runId` auf Kennungen mit gesetztem höchsten Bit (Ordnungsform der Kennung).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Tresor und Schlüsselsatz (G-2, G-3) — `slice-165`; eigene Familie von Ports, eigene Festlegung.
- `PrincipalIdentity` (G-1) — hat ihren Träger in der Roadmap (`wave-004-kern`, Rest aus `slice-052`, Trigger: Start
  des Slice, der einen Erzeuger außer `COMMAND` baut); ein zweiter Träger hier wäre eine zweite Quelle.
- Die Läufe und die Rückführung selbst (`blf-security`) — `wave-004-kern`; hier Typen, Doubles und Szenarien am Port.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Typen von `grantId`, `runId`, `cursor`, `markId` und `payload` in `blf-api` entsprechen der Festlegung; wo
      die Form aus `slice-138` übereinstimmt, ist die Stelle belegt, wo nicht, ist sie nachgezogen (Ports, Doubles,
      Fälle).
- [ ] Die Szenarien `PSEUDO-E2E-006` und `-009` und `DLA-CT`/`DMA-CT` prüfen die festgelegten Abweisungen (G-5, G-6,
      G-9a) statt „jede Abweisung“, und die Ordnung der Läufe nach `runId` ist mit einer Kennung mit gesetztem
      höchsten Bit geprüft, grün gegen ein vertragskonformes Double, rot gegen eines mit Verletzung (Katalog
      `PseudonymDefect`).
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
| `blf/ports/blf-api/src/main` | update | Typen von `grantId`, `runId`, `cursor`, `markId`, `payload` und Ausnahmen der Driving Ports nach der Festlegung |
| `blf/testing/blf-testing/src/main` | update | Szenarien der Driving Ports und Fälle der Ablage prüfen die festgelegten Codes und die Ordnung der Läufe |
| `blf/testing/blf-testing/src/test` | update | Doubles und Katalog `PseudonymDefect`: je Festlegung ein Einbau; Kennung mit gesetztem höchsten Bit |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` legt die Lücken G-4, G-5, G-6 und G-9a von
`slice-138` und die Ordnungsform der Kennung fest (Architect hat sie geschlossen), `slice-138` liegt in `done/`, und
kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Typen und die Abweisungen wachsen auseinander; sie
  teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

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

- Die Festlegung der Ordnungsform widerspricht der Ordnung der Ablage (`entry_key` als Text, `SPEC-411` Nr. 5) —
  **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
die DoD sagt nur zu, was die Festlegung trägt; `BEO-ALL/randwert-ohne-fall` (verkörpert): der Rand der Ordnung und der
Frist hat einen Fall; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
