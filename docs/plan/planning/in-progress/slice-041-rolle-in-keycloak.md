# Slice slice-041: Rolle in Keycloak anlegen und entziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-093` · `SPEC-220` · `SPEC-450`

**Verantwortlich:** Claude Code auf open-iam-w1 (Zweig `slice-041`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die zugewiesene Rolle erscheint in Keycloak und verschwindet beim Entzug wieder.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Weitere Ziele — `wave-006-adapter`.
- Bestandsaufnahme und Übernahme vorhandener Konten — `wave-005-iam`.
- Führende Quellen — der Weg beginnt bei der Anwendung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die zugewiesene Rolle wird über `ProvisioningTarget` in Keycloak angelegt; der Auftrag gilt erst nach dem
      Zurücklesen als verifiziert ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
      [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)).
- [ ] Der Entzug entfernt sie, durch Zurücklesen belegt.
- [ ] Wiederholung ist wirkungsgleich, und nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach; Nachweis über
      ein `make`-Target
      ([LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning`, `open-iam-connector-keycloak` | neu | Auftrag und Adapter |
| Compose-Datei für Keycloak mit Digest-Pin | neu | [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4 |
| `repo.mk`, `harness/README.md` | update | Target für den ganzen Weg der Welle |
| Tests | neu | Anlegen, Entziehen, Wiederholung, Ausfall nach [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |

Ansatz:

- Bis `slice-040` in `done/` liegt, weisen die Tests die Rolle direkt zu; die Regel kommt erst mit dem Target für den
  ganzen Weg dazu.
- Erprobt die vorgeschlagenen [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0039](../../adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-039` liegt in `done/`; `slice-041` läuft neben `slice-040`.

**Rückführungen:**

- `in-progress` → `next`: Anlegen, Entzug und Wiederanlauf passen nicht in einen Lauf.
- Zurück nach `open` (aus `in-progress`): Der Port-Vertrag lässt sich gegen Keycloak nicht halten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag. Dazu liegt
`slice-040` in `done/`, und das Target für den ganzen Weg weist die Rolle über dessen Regel zu.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Vertrag von `ProvisioningTarget` verlangt eine Garantie, die Keycloak nicht gibt — **Ausgang:** bei Closure.
- Eine zugesagte Grenze ist nur ein verstellbarer Default (`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`) —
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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (2×), als Risiko in
§6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
