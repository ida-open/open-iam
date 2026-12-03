# Slice slice-008: Offenlegung über Abweisungen und Wachstum der Installationskette

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
[ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md).

**Berührte Spec-Stellen:** `SPEC-057`, `SPEC-113`, `SPEC-126`, `SPEC-313`, `SPEC-387`; `ARC-080`, `ARC-082`, `ARC-084`.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-008-nachr`)

**Autor:** Claude Code. **Datum:** 2026-11-29, fortgeschrieben 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für die Offenlegungs- und Erschöpfungswege ohne Entscheidung steht ein Ausgang fest.

Bedrohungen an den Grenzen der Driving Ports:

- `POLICY_LIMIT_EXCEEDED`, `POLICY_UNAVAILABLE` und die Antwortzeit unterscheiden ein vorhandenes von einem nicht
  vorhandenen Objekt, auch eines, das der Aufrufer nicht lesen darf (`THR-048`).
- `POSSIBLE` wird als Erlaubnis verstanden, wenn ein Aufrufer `complete` übergeht (`THR-048`).
- Abgewiesene Aufrufe gegen nicht vorhandene Mandanten lassen die Kette der Installation unbegrenzt wachsen
  (Klasse NS2-M-1, ohne Eintrag im Bedrohungsregister). Ausgang: offen, Träger
  [`slice-028`](../in-progress/slice-028-abweisung-am-aussteller-und-laufausgang.md).
- Ein berechtigter Abrufer gibt einen Berechtigungsbericht oder Export weiter (`THR-035`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Connectoren.
- Die Offenlegungen von `validate` und `evaluate` und über das Fehlen eines Katalogeintrags —
  [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md) und
  [ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) nehmen sie hin.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice. Das Wachstum der Kette bleibt offen, Träger
      [`slice-028`](../in-progress/slice-028-abweisung-am-aussteller-und-laufausgang.md).
      **Nicht abgehakt:** Die drei hingenommenen Bedrohungen tragen ihren Ausgang in
      [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md), und die ist
      `Proposed`; „hingenommen“ gilt erst mit ihrer Annahme durch den Operator (§7).
- [x] Bedrohungsregister und Negativtests (`SPEC-113`, `SPEC-057`) entsprechen dem Ausgang.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-008-verifikation.md), Tabelle „DoD Zeile für Zeile“,
      bestätigt auf `3b849c6c`; die Nachfunde N-2 und N-3
      sind in `e77106d5` und `0b68aad0` behoben.
- [x] Anwenderdokumentation nennt, was Aufrufer beachten müssen, falls der Ausgang das verlangt.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-008-verifikation.md) (bestätigt, N-2 behoben in
      `0b68aad0`).
- [x] `make gates` grün. Beleg: im Closure-Lauf auf `0b68aad0` Exit 0 (`7 Befund(e), davon 0 FAIL`,
      `stempel-check: Selbstprobe und Stempel gueltig`); die Verifikation fuhr nur `make docs-check-host`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: [Review](../../../reviews/2026-12-03-slice-008.md) (w3). Die Einarbeitung (`ffaf1da7`, `3b849c6c`) hat kein
      Nachreview (N-4).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Anwenderdoku und ADR-Index.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (§7).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft (§7).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Verhalten bzw. Grenze und Negativtests |
| `docs/plan/adr/` | neu / update | Entscheidung je Punkt |
| `docs/user/` | update | Pflichten der Aufrufer |
| `docs/plan/planning/in-progress/slice-028-abweisung-am-aussteller-und-laufausgang.md` | update | Träger der Kette der Installation (NS2-M-1) |

**Stand:** `THR-048` (zweimal) und `THR-035` sind hingenommen in
[ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) (Proposed,
`44eeb28d`); die Spec zieht vor der Annahme der ADR nach in `957fc61c` (`SPEC-126`), `70b8bd37` und `4d3fdd2e`
(`SPEC-113`) und `86539982` (`SPEC-057`), die Anwenderdoku in `1adedbb9`. Das Wachstum der Kette ist offen und
liegt bei `slice-028`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Verantwortlicher ist benannt.

**Rückführungen:**

- `in-progress` → `next`: Die Punkte brauchen getrennte Entscheidungen verschiedener Verantwortlicher.
- `in-progress` → `open`: Ein Ausgang braucht eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Gleichbehandlung der Codes widerspricht der Diagnose von Ausfällen. — **Ausgang:** weiter offen: Ob
  [`LH-FA-51`](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) die Fehlerkennung der Policy meint,
  entscheidet der Operator als Klarstellung; Träger
  [`slice-126`](../open/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md) (Liefer-Punkt 3). Bis
  dahin trägt
  [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)
  die Gleichheit nur über die Mandantengrenze.
- Ein Nachweis des Abrufs oder eine Kennzeichnung des Exports (`THR-035`) braucht eine Zusage im Lastenheft. —
  **Ausgang:** entfallen: Die ADR wählt sie nicht (Alternative B); sie widerspricht `SPEC-313` Nr. 6, nach der Lesen
  keine Änderung ist. Der Trigger bleibt in
  [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md).
- Die Kette der Installation wächst durch abgewiesene Aufrufe gegen nicht vorhandene Mandanten (Klasse NS2-M-1). —
  **Ausgang:** weiter offen, Träger
  [`slice-028`](../in-progress/slice-028-abweisung-am-aussteller-und-laufausgang.md).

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

- **Was hat funktioniert:** Plan, Entscheidung und Spezifikation sind vor dem Code geschnitten; es gibt keinen
  Produktcode im Diff. Review ([Review](../../../reviews/2026-12-03-slice-008.md), w3) und Verifikation
  ([Verifikation](../../../reviews/2026-12-03-slice-008-verifikation.md)) liefen auf anderen
  Maschinen als der Bau (w2). Die Quellen der ADR stimmen mit dem Lastenheft überein. `make gates` ist im
  Closure-Lauf auf `0b68aad0` grün.
- **Was ging anders als geplant:**
  - Review F-1 bis F-6 (5 MEDIUM, 1 LOW): die Kette der Installation ohne Träger und mit fremder Kennung, die
    Gleichheit ohne [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g), die Annahme ohne
    Fall, die offenen Klarstellungen nicht im Plan, `SPEC-126` ohne Antwortzeit; eingearbeitet in `ffaf1da7`,
    `3b849c6c`, `f7885bb0`.
  - Verifikation N-1 (MEDIUM): „vorgelegt mit slice-126“ löste nicht auf; `45e28b48` legt den dritten Liefer-Punkt
    zu [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) in `slice-126` an. N-2 und N-3
    (LOW) behoben in `e77106d5` und `0b68aad0`.
  - **Offen geblieben:** (a)
    [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)
    ist `Proposed`; die Annahme liegt beim Operator, ihr Ausgang ist nicht hier entschieden. Das Register der
    Spezifikation führt die Grenzen schon (Review F-9, N-5); lehnt der Operator ab, stehen sie ohne ADR dort.
    (b) Die Einarbeitung des Reviews hat kein Nachreview (N-4).
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-008.md) (0 HIGH, 5 MEDIUM, 1 LOW, 4 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-008-verifikation.md) (0 HIGH, 1 MEDIUM, 2 LOW,
  4 INFO). Die Closure ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Fällt im Plan
  eine Bedrohung auf, die das Bedrohungsregister nicht führt, nennt der Plan sie im Wortlaut mit ihrem Träger und
  nicht unter der Kennung einer fremden Bedrohung (`THR-047` führte auf den Missbrauch des Berechtigungsmodells,
  F-2); und ein Ausgang „weiter offen“ nennt einen Träger, dessen Liefer-Punkt den Gegenstand wörtlich führt, sonst
  löst der Anker nicht auf (N-1, F-1). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-008.md`, kein Zähler gesetzt:
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-1, F-4, N-1: Bedrohung und Klarstellungen ohne auffindbaren
    Träger)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-5: tragende Annahme der ADR ohne Fall)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-9, N-5: Register trägt Grenzen, die allein eine
    `Proposed`-ADR deckt)
  Ein Fund ohne Klasse im Register: die Kennung einer Bedrohung führt auf einen anderen Gegenstand (F-2); einmal
  aufgetreten, keine neue Beobachtung angelegt.
- **Folge-Slices:** [slice-028](../in-progress/slice-028-abweisung-am-aussteller-und-laufausgang.md)
  (Wachstum der Kette der
  Installation, Klasse NS2-M-1);
  [slice-126](../open/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md) (Liefer-Punkt 3,
  Klarstellung zu [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g)).
- **Carveouts:** keiner.
- **Validation:** nicht nötig. Der Slice ändert Plan und Dokumente; ein Wert für End-Nutzer entsteht nicht.
- **Risiken aus §6:** (1) Gleichbehandlung der Codes gegen Diagnose von Ausfällen: weiter offen, Träger slice-126.
  (2) Nachweis oder Kennzeichnung für `THR-035`: entfallen, die ADR wählt sie nicht. (3) Wachstum der Kette: weiter
  offen, Träger slice-028.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
