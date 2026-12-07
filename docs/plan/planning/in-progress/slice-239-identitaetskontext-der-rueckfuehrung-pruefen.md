# Slice slice-239: Identitätskontext der Rückführung prüfen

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
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-300` Nr. 3 · `SPEC-346` Nr. 3 · `SPEC-382` Nr. 2 · `SPEC-484` Nr. 5

**Verantwortlich:** Codex (Zweig `slice-239`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Rückführungsfälle unterscheiden eine abweichend genannte Identität von einer fehlenden oder inaktiven
zugeordneten Identität und belegen den vorgelagerten Mandantenkontext.

**Übernimmt:** `G-217-1` und `G-217-4` aus `slice-216` §1 (Herkunft `slice-217`).

- `G-217-1`: `SPEC-346` Nr. 3 prüft b) vor c) und d). Je ein Aufbau mit fehlender und inaktiver zugeordneter
  Identität zeigt `IDENTITY_CONTEXT_MISMATCH` bei abweichender Angabe und den Zustandsfehler bei passender Angabe.
- `G-217-4`: `ReidentificationPort` verlangt einen Mandanten. Der Aufruf mit `tenantId = null` belegt
  `TENANT_CONTEXT_MISSING` bei vorgelagerter Kontextprüfung. Der echte Verwaltungspfad gehört zur Mandantenverwaltung
  in `wave-005-iam` und steht im Teil-Vermerk.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Selbst-`REJECT`, Zustand der Freigabe und `ActorRecord` ohne Identitätsverwaltung — `slice-240`.
- `commandId`-Form und Aufbewahrung — `slice-216`.
- Produktive Identitätsauflösung und Test am echten Verwaltungspfad — `wave-005-iam`.

**Spec-Beleg:** Geprüfter Textstand `58888604`. `make gates` endete mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-216-spec-review-g4-g5.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `PSEUDO-E2E-006.20` und sein Double prüfen getrennte passende und abweichende Angaben gegenüber fehlender
      sowie inaktiver Zuordnung. Gegenproben benennen die exakt betroffenen Fälle.
- [ ] Der Rückführungsport belegt den fehlenden Mandanten. Teil-Vermerk und Roadmap nennen den Nachweis am
      Verwaltungspfad beim Bau der Mandantenverwaltung.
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
| Rückführungsszenario und Memory-Identitätsauflösung | update | `PSEUDO-E2E-006.20`, je eigener Zustand |
| Mutationskatalog und Teil-Vermerk | update | Kontextgrenze und gezielte Gegenproben |
| `stempel/` | update | Der Prüflauf schreibt gültige Belege |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-217` liegt in `done/`. Die Reihenfolge aus `SPEC-346` Nr. 3 steht auf `main`.
Kein anderer Slice ändert gleichzeitig dieselben Dateien in `blf-testing`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Fall braucht eine zweite eigenständige Portfamilie.
- `in-progress` → `open`: Eine in §1 genannte Festlegung wird vor dem Nachweis wieder geöffnet.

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

- Ein Fixture-Aufbau soll einen Verwaltungskontext am mandantengebundenen Port behaupten — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` trägt
die Prüfung der Fallorakel gegen §1. `BEO-ALL/spec-luecke-ohne-traeger` trägt den offenen Nachweis.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
