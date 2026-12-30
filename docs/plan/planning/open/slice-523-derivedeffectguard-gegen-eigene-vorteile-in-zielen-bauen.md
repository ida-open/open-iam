# Slice slice-523: DerivedEffectGuard gegen eigene Vorteile in Zielen bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[SPEC-404](../../../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-123` („Ausgewertete Regeln“) · `SPEC-386` Nr. 3 · `SPEC-388` · `SPEC-402` Nr. 9 ·
`SPEC-425` Nr. 3 — gelesen, nicht geändert; eine Änderung ist ein eigener Schritt des Architects.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `DerivedEffectGuard` bekommt eine Umsetzung in `open-iam-provisioning`: Er vergleicht je auslösender
Identität und Ziel den Sollzustand vor und nach einer Änderung auf allen Wegen nach `SPEC-404` Nr. 2 und weist
einen Gewinn an Konto oder Zuordnung ab. Die Basiskomposition bindet ihn statt `PORT_NOT_CONFIGURED`.
Vorgemerkte Zugriffe liest er über `planned` mit dem Prüfzeitpunkt, den `check` einmal je Aufruf aus `Clock` liest
(`SPEC-404` Nr. 3 a), `SPEC-388` Nr. 1 e) (2)); die Signatur mit `at` baut
[slice-446](../done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
Nr. 9.

**Herkunft:**
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund mit dem gelesenen Pfad.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Wege selbst (Rollenänderung, Anfragen und Zugriffe, Quellen und Lebenszyklus) — sie bauen
  [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md),
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (Quellen) und
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (Lebenszyklus); dieser
  Slice prüft sie.
- Kein REST-Zugang — den baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] `DerivedEffectGuard` hat eine Umsetzung in `src/main`, die die Basiskomposition bindet; jeder Weg aus
      `SPEC-404` Nr. 2 ruft ihn, die dort ausgenommenen nicht.
- [ ] Vergleich und Aufwand nach `SPEC-404` Nr. 3 und 4 sind gebaut, mit `POLICY_LIMIT_EXCEEDED` über der Grenze, bei
      einer Neuberechnung mit unbekannten Urhebern gegen jede Identität (Nr. 4 letzter Satz; die Prüfung der Rechte baut
      [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), der
      Vertrag führt
      `unknown` als Pflichtangabe nach `SPEC-404` Nr. 7). `POL-E2E-057` G, H und (c) laufen hier.
- [ ] Jede `SPEC-*` aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren
      Wortlaut prüft; die neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von
      ihnen mehr unter „Ohne Nachweis“. [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) in
      **Bezug** bindet dieser Slice nur mit den Positionen, die er nach den Zuordnungstabellen von slice-490 und
      slice-492 trägt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` je Position aus **Bezug** den Zustandsraum aus dem
      Wortlaut und jeden Satz mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Security-Fall:** `SEC-56` (`SPEC-057`) läuft vollständig in `make e2e-embedded` oder, mit Zielwirkung, in `make
      keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die
      Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/` (Umsetzung von `DerivedEffectGuard`) | neu | `SPEC-404` |
| `Basiskomposition` (`referenzanwendung`) | update | Bindung statt `PORT_NOT_CONFIGURED` |
| Testquellen von `open-iam-provisioning` und der Referenzanwendung | update | Fälle mit Tag |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` neu erzeugt |

**Zustandsraum und Satztabelle.** Vor dem Start trägt §3 je Position aus **Bezug** die Matrix des Zustandsraums, den
der Wortlaut aufspannt, und die Satztabelle mit dem Ausgang jedes Satzes.

Zwei Zellen stehen schon fest, V4 aus
[slice-789](../in-progress/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)
und V5 aus [slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V4 | `account` registriert: dieselbe Regel in der Prüfung der Rechte und der Konten; ohne aktives Modell allein in der zweiten | je ein Eintrag in `evaluations`; ohne Modell keines genannt | Unit | je Prüfung ein Eintrag; Stände von `DerivedEffectGuard` fehlen |
| V5 | Vorschau berechneter Werte endet mit `TimedOut` | `POLICY_UNAVAILABLE`, die Änderung entsteht nicht | Unit | das Zeitende gilt als „kein Vorteil“ |

| Satz | Ausgang |
|---|---|
| `SPEC-123` a): einmal, in wie vielen Prüfungen auch immer; `SPEC-404` Nr. 7: `evaluations` an beiden Antworten | V4 |
| `SPEC-388` Nr. 1 d) zu `EVALUATION_TIMEOUT` an der Prüfung nach `SPEC-404` | V5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-446, slice-507, slice-508, slice-510 und slice-623 liegen in `done/`, und §3
trägt Matrix und Satztabelle je Position.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Wege nach Nr. 2 brauchen je eigene Anbindung, die
  sich nicht in einem Diff prüfen lässt; der Planner teilt dann nach Wegen.
- `in-progress` → `open` (blockiert — Carveout?): Ein Weg aus Nr. 2 hat noch keinen Hauptcode; §6 nennt ihn.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine `SPEC-*` aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Weg ruft den Guard nicht, und kein Fall merkt es. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Hauptcode in
`iam/application/` und in der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: kein Eintrag betrifft diesen Guard.

Alle berührten Sub-Areas GF.
