# Slice slice-587: Berechnete Werte gelöschter Objekte in Aufträgen und Bericht tilgen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary und Negative
(Löschumfang) · [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 4

**Berührte Spec-Stellen:** `SPEC-999` Nr. 2, Nr. 3, Nr. 5, Nr. 6 und Nr. 8 · `SPEC-998` Nr. 6 · `SPEC-119` Nr. 3, auch
„Nicht lesbarer Auftrag“ f) ·
`SPEC-365` Nr. 3 a) · `SPEC-363` Nr. 9 · `SPEC-450` Nr. 2 d) · `SPEC-451` Nr. 1 und Nr. 8 c) · `SPEC-155`
(`PROV-E2E-011`, `PROV-E2E-023`) · `SPEC-367` (`BES-E2E-010`) · `SPEC-682` (`PRV-CT-229` (10)) — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Mit dem Ende der Neuberechnung verschwindet der berechnete Wert eines gelöschten Objekts auch aus den
Provisionierungsaufträgen und dem vorhandenen Bericht der Bestandsaufnahme zu anderen Objekten. In einem Auftrag
bleibt er allein, solange ein Entzug ihn noch senden muss.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md), Lastenheft
0.115.0 (Aufträge) und 0.117.0 (Bericht).

**Warum ein eigener Slice:** Er setzt den Aufruf aus
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md), das Mitsenden aus
[slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) und den Bericht aus
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) voraus. Den Bericht trägt er mit,
weil derselbe Aufruf in derselben Transaktion beide Kopien tilgt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Löschen im Zielsystem — der Wert steht dort, bis ein anderer geschrieben ist (`SPEC-999` Nr. 8).
- Keine Einträge der gelöschten Identität selbst — die entfernt
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); `BES-E2E-010` läuft hier
  vollständig, weil erst jetzt beide Teile stehen.
- Kein Kontoname und kein Distinguished Name im Bericht — das Lastenheft nimmt sie aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Aufträge:** `open-iam-provisioning` setzt `DerivedValueParticipant` um. `erased` tilgt nach `SPEC-999` Nr. 2
      und Nr. 3, `VERIFIED` führt gehaltene Werte fort oder beendet sie (Nr. 5). `PROV-E2E-011` prüft zusätzlich
      `heldFields`. Ein nicht lesbarer Auftrag hält die Tilgung nicht auf (NP-12).
- [ ] **Laufender Auftrag:** Eine Tilgung in `IN_PROGRESS` oder `RECONCILING` beendet die Lease; der frühere Worker
      sendet keinen schreibenden Aufruf mehr und hält allein die gelieferte Kennung einer Anlage fest. `PROV-E2E-023`
      läuft mit allen Läufen (1) bis (11); (10) und (11) halten den Worker an den dort genannten Stellen an.
- [ ] **Bericht:** Jede Tilgung, auch die allein früherer Versionen, macht das Feld am Konto des anderen Objekts
      `masked`. `BES-E2E-010` läuft mit den Läufen (1) bis (5) und seinen roten Mutationen.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich
      vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `iam/application/open-iam-provisioning/src/main/` | update | Teilnehmer, Aufträge, Lease, Bericht; Pfade nach [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) neu lesen |
| `iam/testing/open-iam-testing/` | update | Zwei Ziele nach `SPEC-205`, Haltepunkte |
| `referenzanwendung/` | update | Bindung des Teilnehmers, Fälle |
| `docs/user/betrieb-restore.md`, `docs/user/ziele-und-quellen.md` | update | Was nach einer Löschung im Auftrag und im Ziel bleibt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Nicht lesbarer Auftrag** (`PRV-CT-229` (10)), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md):

| Zelle | Aufbau | Erwartung | Rote Mutation | Träger, Stufe |
|---|---|---|---|---|
| NP-12 | `PRV-CT-229` (10): Tilgung eines berechneten Werts in Aufträgen eines anderen Objekts | `erased` gelingt, Wert in keiner Zeile, `VERIFIED` bleibt, der neue Auftrag entzieht | a) Transaktion scheitert; b) Zeile übergangen; c) kein neuer Auftrag, Entzug fehlt; d) lesbare Angaben mit geleert | 587, PostgreSQL |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Planner hat das `make`-Target festgelegt, in dem `PROV-E2E-023` läuft; die
Spezifikation nennt den Target-Fake-Rahmen, und die ADR das Target der Familie nach `SPEC-155`.

**Start** (`next` → `in-progress`): [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) und
[slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) liegen in `done/`, dazu der Teil
von [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Bestandsaufnahme, und
kein Slice in `in-progress/` ändert den Auftragsfluss von `open-iam-provisioning`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `PROV-E2E-023` und `BES-E2E-010` gehen nicht in einem Review
  durch; dann bekommt der Bericht einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Ziel verlangt für einen Entzug einen Wert, den `carriedFields` nicht nennt
  und den die Tilgung schon entfernt hat. Ausgenommen ist ein nicht lesbarer Auftrag, den die Tilgung ganz leert: Sein
  Wert war schon vorher nicht lesbar, und ein gescheiterter Entzug ist gemeldet.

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

- Lauf (9) von `PROV-E2E-023` braucht ein freigeschaltetes Feld (`SPEC-452` Nr. 2 l)); der Träger ist nach
  [slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) §6 zu klären. — **Ausgang:**
  bei der Closure.
- Mit einem getilgten Abgleichswert lässt sich ein verschwundenes Konto bis zum nächsten verifizierten Auftrag nicht
  ablösen; das ist eine angenommene Folge der ADR und gehört in die Anleitung. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/verhalten-erst-im-ganzen-weg` und
`BEO-ALL/zusage-ohne-prueffall`.

Alle berührten Sub-Areas GF.
