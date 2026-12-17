# Slice slice-515: Festlegungen der Spezifikation bis SPEC-199 an gebauten Pfaden belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-003](../../../../spec/specification.md#spec-003--domain-event) ·
[SPEC-007](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-010](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-013](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-020](../../../../spec/specification.md#6-externe-verträge) ·
[SPEC-032](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-044](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-045](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-078](../../../../spec/specification.md#spec-078--port-contract-fixture) ·
[SPEC-133](../../../../spec/specification.md#6-externe-verträge) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** — (gelesen, nicht geändert; eine Änderung ist ein eigener Schritt des Architects).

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

**Ziel:** Die Festlegungen in **Bezug**, deren Pfad in `src/main` gebaut ist (Umschlag der Ereignisse, Versuchsgrenze
der Neuberechnung, Fehler-Codes der Validierung, der Wiederholung und der Regelpakete, Schlüssel von
`ObjectChanged.v2`, Vertragsfälle des Testkits, Keycloak-Connector), tragen je mindestens einen Fall mit ihrem Tag:
bestehende Fälle bekommen den Tag, wo sie den Satz prüfen, fehlende Fälle entstehen.

**Herkunft:**
[slice-491](../in-progress/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Test nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund mit dem gelesenen Produktpfad.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Produktcode — jede Position hier ist gebaut; zeigt die Satztabelle einen ungebauten Satz, geht er nach §4 zurück
  an den Planner statt in diesen Slice.
- Positionen anderer Träger — die Zuordnung in slice-491 §3 nennt sie; ein hier mitgebauter Fall einer fremden
  Position ändert ihren Träger nicht.
- Keine Änderung der Spezifikation — eine Festlegung, die kein Fall prüfen kann, geht als Spec-Lücke an den
  Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] §3 trägt vor `next` → `in-progress` je Position die Matrix des Zustandsraums aus dem Wortlaut und die Satztabelle
      (jeder Satz mit Fall, Probe mit Träger oder Ausnahme mit Grund); die Fälle folgen aus der Matrix.
- [ ] Ein bestehender Fall bekommt den Tag der Position nur, wenn er ihren Satz prüft; fehlt ein Fall, entsteht er neu.
      Ein Fall, den ein Tag mehr zusagen ließe als er prüft, bleibt ohne Tag
      ([ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 5).
- [ ] Jede Position aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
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
| Testquellen in `blf/core/` (`blf-engine`, `blf-catalog`, `blf-policy`) | update | Tag, fehlende Fälle |
| `blf/testing/blf-testing/src/test/` | update | Tag für die Vertragsfälle nach `SPEC-078` |
| `iam/application/open-iam-provisioning/src/test/` | update | Tag für die Wiederholung bis zur Quarantäne |
| Integrationsquellen des Keycloak-Connectors (`src/integration/`) | update | Tag für die Admin REST API |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Zustandsraum und Satztabelle.** Vor dem Start trägt §3 je Position aus **Bezug** die Matrix des Zustandsraums, den
der Wortlaut der Festlegung aufspannt (je Eingang seine Stände, Paare dort, wo die Festlegung eine Rangfolge setzt),
und die Satztabelle: jeder Satz der Festlegung mit seinem Ausgang — Zelle mit Fall, Probe mit Träger oder Ausnahme
mit Grund.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert eine der Testquellen aus §3, und §3 trägt Matrix
und Satztabelle je Position.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Satztabelle zeigt für mehr als eine Position einen Satz
  ohne gebauten Code; der Planner ordnet die Position dann einem Produkt-Slice zu und schreibt die Zuordnung in
  slice-491 fort.
- `in-progress` → `open` (blockiert — Carveout?): Eine Festlegung aus **Bezug** lässt sich von keinem Fall prüfen;
  §6 nennt sie, und der Slice wartet auf die Entscheidung des Architects.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein bestehender Fall prüft nur einen Teil des Satzes und bekommt doch den Tag
  (`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`). — **Ausgang:** bei der Closure.
- `SPEC-013` nennt den Code `CONNECTOR_RETRYABLE`; der Produktpfad führt die Klasse `RETRYABLE` und den Grund
  `RETRIES_EXHAUSTED`. Prüft kein Fall den Code selbst, geht die Abweichung an den Architect. — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Testquellen.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (§6).

Alle berührten Sub-Areas GF.
