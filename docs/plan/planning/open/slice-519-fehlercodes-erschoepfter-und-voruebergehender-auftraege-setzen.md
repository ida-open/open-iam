# Slice slice-519: Fehlercodes erschöpfter und vorübergehender Aufträge setzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-007](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-013](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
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

**Ziel:** Ein Recalculation-Auftrag, der `MAX_RECALC_ATTEMPTS` erschöpft, geht in Quarantäne mit dem Code
`RECALCULATION_ATTEMPTS_EXHAUSTED`; Auftrag und Lesesicht der Aufträge führen den Code. Ein Provisionierungsauftrag
nach einem vorübergehenden Zielsystemfehler trägt im Zustand `RETRYABLE` den Code `CONNECTOR_RETRYABLE`, wie die
Spezifikation ihn als Zustand und Fehlercode eines Auftrags führt. Heute setzt `RecalculationRunner` allein
`QUARANTINED`, und `lastErrorCode` eines Provisionierungsauftrags trägt allein `CONNECTOR_PERMANENT_FAILURE`.

**Herkunft:**
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Wiederholungs- und Backoff-Regeln — sie sind gebaut; der Slice setzt nur die Codes.
- Keine Transportabbildung auf HTTP — beide Codes erreichen keinen Client des REST-Adapters.
- Keine Änderung der Spezifikation — ein Satz, den der Bau nicht trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Ein Recalculation-Auftrag nach dem achten gescheiterten Versuch steht in Quarantäne mit
      `RECALCULATION_ATTEMPTS_EXHAUSTED`; Auftrag, Persistenz und Lesesicht führen den Code (`SPEC-007`).
- [ ] Ein Provisionierungsauftrag nach einem vorübergehenden Fehler steht in `RETRYABLE` mit dem gespeicherten Code
      `CONNECTOR_RETRYABLE`, nach erschöpften Wiederholungen in `QUARANTINED` mit `RETRIES_EXHAUSTED` (`SPEC-013`);
      `lastErrorCode` trägt dann den Code des letzten Versuchs (`SPEC-139`, Tabelle der Ursachencodes).
- [ ] Jede Position aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      führt keine von ihnen mehr unter „Ohne Nachweis“. Gemeint sind die Positionen, die dieser Slice nach der
      Zuordnung in slice-491 trägt; die ADRs in **Bezug** sind keine Positionen.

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
| `RecalculationRunner`, `RecalculationJob` (`blf-engine`) | update | Code bei Quarantäne setzen |
| `RecalculationJobView` (`blf-api`) und die Persistenz der Aufträge | update | Code lesen und speichern |
| `OrderStateMachine`, `OrderProcessor` (`open-iam-provisioning`) | update | `CONNECTOR_RETRYABLE` im Zustand `RETRYABLE` |
| Testquellen der Module | update | Fälle mit Tag je Position |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` neu erzeugt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) liegt in `done/`, und kein Slice in
`in-progress/` ändert `RecalculationRunner` oder `OrderStateMachine`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das neue Feld der Aufträge braucht eine Schemaänderung mit
  Upgrade-Pfad; der Planner teilt dann je Auftragsart.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation legt nicht fest, wo der Code eines
  Recalculation-Auftrags steht; §6 nennt die Frage, und der Slice wartet auf den Architect.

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

- Die Lesesicht der Recalculation-Aufträge (`SPEC-489`) führt kein Feld für den Code; ihre Erweiterung berührt einen
  veröffentlichten Port. — **Ausgang:** bei der Closure.
- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) zieht die Zustandsmaschine der
  Aufträge aus `open-iam-provisioning` in `blf-provisioning` (`SPEC-674`); die Zeile `OrderStateMachine`,
  `OrderProcessor` in §3 nennt danach andere Pfade. Der Planner zieht §3 vor dem Übergang nach `next/` nach.
  — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Produkt- und
Testquellen von Kern und Provisionierung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17, ohne Treffer für die Codes der Aufträge.

Alle berührten Sub-Areas GF.
