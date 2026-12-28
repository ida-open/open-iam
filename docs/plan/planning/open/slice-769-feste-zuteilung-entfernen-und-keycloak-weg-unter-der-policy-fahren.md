# Slice slice-769: Feste Zuteilung entfernen und Keycloak-Weg unter der Policy fahren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4 ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) Nr. 1

**Berührte Spec-Stellen:** `SPEC-384` Nr. 7 · `SPEC-388` Nr. 1 · `SPEC-341` Nr. 1 i) · `SPEC-404` — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Komposition der Referenzanwendung entscheidet über die ausgelieferte Policy. `GrantPolicy` und die Angabe
`grants` entfallen, und der Weg vom Relationswechsel über die Rolle bis zum Konto in Keycloak läuft unter einem aktiven
Modell. Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-32 auf.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md)): Teil aus
[slice-073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
  Er braucht `role` und `account` im Betrieb
([slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md),
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md)), `DerivedEffectGuard`
([slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md)) und das Ende des Aufbaus ohne
Typregister ([slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md)).

**Ist, aus dem Planreview:** Ohne übergebene Registry laufen 36 von 84 Aufrufen der Komposition im Quellsatz
`durchstich`, 14 von 35 in `src/test` und die Messung mit `GrantPolicy`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Registrierung von `role`, `access_offer` und `account` —
  [slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md) und
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md).
- Kein `DerivedEffectGuard` — [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md).
- Kein Modell der Installation — [slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md).
- Kein Startweg mit Rechten: Tests aktivieren ihr Modell über `RuleCatalogPort`, wie
  [slice-073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) es festlegt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Umstellung:** Jede Komposition, auch die der Tests und der Messung, bindet die ausgelieferte Policy; Fälle, die
      eine Erlaubnis brauchen, aktivieren ein Modell. Kein Fall ändert dabei seine fachliche Erwartung.
- [ ] **Keycloak:** Zuweisung und Entzug der Rolle laufen in `make keycloak-e2e-embedded` unter aktivem Modell bis zum
      Ziel.
- [ ] **Entfernt:** `GrantPolicy`, `Grant` und `grants` stehen nicht mehr im Hauptquelltext; CO-008 R-32 ist aufgelöst.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Anwenderdokumentation und die Anleitung zur Komposition nennen `grants` nicht mehr.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/GrantPolicy.kt` und seine Tests | entfernen | Feste Zuteilung |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | `grants` entfällt; die Policy ist fest gebunden |
| `referenzanwendung/src/durchstich/`, `referenzanwendung/src/test/`, Messung | update | Kompositionen ohne Rolle auf Registry und Modell umgestellt; Keycloak-Weg unter der Policy |
| `docs/user/`, `docs/developer/`, soweit sie `grants` nennen | update | Bedienung |
| `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md`, `docs/plan/carveouts/README.md` | update | R-32 aufgelöst |
| `tools/repo/process-proof/soll.tsv`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Sollform, Matrix, Beschreibung der Läufe, Stempel |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G-1 | Start mit den Typen des Betriebs ohne aktives Modell; ein Principal mit `iam-admin` legt an | `ACCESS_DENIED`, kein Objekt, kein Auftrag | E2E (`make e2e-embedded`) | Rückfall auf eine feste Zuteilung |
| G-2 | Relationswechsel einer anderen Person unter aktivem Modell | berechneter Wert, Zuweisung, Entscheid `ALLOW`, Konto und Rolle in Keycloak | E2E (`make keycloak-e2e-embedded`) | Auftrag entsteht nicht; Policy vor dem Commit gefragt |
| G-3 | danach der Wechsel zurück | Zuweisung beendet, Entscheid `DENY`, Rolle in Keycloak entzogen | E2E (`make keycloak-e2e-embedded`) | Entzug bleibt aus |
| G-4 | wie G-2, auslösend ist die begünstigte Person | keine Zuweisung, `OWN_ADVANTAGE_REJECTED` im Audit, kein Auftrag, in Keycloak nichts geändert | E2E (`make keycloak-e2e-embedded`) | Prüfung allein an der Zuweisung, nicht am Ziel |
| G-5 | wie G-2 ohne aktives Modell | keine Zuweisung, kein Auftrag | E2E (`make keycloak-e2e-embedded`) | Prozess umgeht die Policy |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4: ausgelieferte Policy, ohne Modell keine Rechte | G-1, G-5 |
| [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) Nr. 1: eine Umsetzung des Policy-Ports je Komposition | G-1; Suche nach `GrantPolicy` im Hauptquelltext, Review |
| `SPEC-384` Nr. 7 | G-1; kein Startweg: Bestand aus [slice-073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) |
| `SPEC-388` Nr. 1, `SPEC-341` Nr. 1 i): Pflichtports mit `account` | Ausnahme: [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) |
| `SPEC-404`: Gewinn an Konto oder Zuordnung | G-4; übrige Wege: Ausnahme, [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-32 | G-1 bis G-5 |
| DoD Umstellung / Keycloak / Entfernt | G-1 und der umgestellte Bestand / G-2 bis G-5 / G-1, Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) ist eröffnet.
[slice-073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md),
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) und
[slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md) liegen in `done/`;
[slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) geht slice-609 voraus. Kein Slice in
`in-progress/` nennt in §3 `Basiskomposition.kt`. Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist
eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt: Die weitere Komposition
entsteht ohne feste Zuteilung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Umstellung der Tests geht als eigener Slice voraus; `GrantPolicy` bleibt bis
  dahin.
- `in-progress` → `open` (blockiert): Ein Fall lässt sich unter der Policy nur mit einer Aktion ausdrücken, die das
  Modell nicht kennt; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zahl der umzustellenden Fälle wächst bis zum Start; der Planner zählt sie vor `next` neu und schneidet, wenn ein
  Review sie nicht trägt. — **Ausgang:** bei der Closure.
- Die Messung läuft danach mit Modell; ihre Werte sind mit älteren nicht vergleichbar. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-policy` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
