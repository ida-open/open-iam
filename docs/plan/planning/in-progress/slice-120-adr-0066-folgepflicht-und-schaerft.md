# Slice slice-120: ADR-0066 nennt Folgepflicht gegenüber ADR-0018 und ADR-0026 und schärft vollständig

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md).

**Berührte Spec-Stellen:** — (nur gelesen; `Schärft:` der ADR zeigt auf `SPEC-505` bis `SPEC-509`, `SPEC-358`,
`SPEC-225`, `SPEC-452`)

**Verantwortlich:** w3 (Zweig slice-120)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`) trägt die Folgepflicht, die
ihre Annahme auslöst: Welche Nummern von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (Nr. 1,
Nr. 31) und [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) (Nr. 2, 4, 8) sie für das Ziel `successfactors`
qualifiziert, und dass dies bei einer vorher angenommenen ADR durch Folge-ADR geschieht. Ihr `Schärft:`-Feld nennt
jede Stelle der Spezifikation, die die ADR festlegt.
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) nennt die Pflicht heute allein von ihrer Seite.

Befunde: Nachverifikation `slice-037` I-3; Review `docs/reviews/2026-12-02-adr-paket-iam.md` I-4. Rolle: Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Annahme von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) — sie hängt an der Entscheidung E1
  des Menschen (Inventur `docs/reviews/2026-12-03-nacharbeit-inventur.md`); der Status bleibt `Proposed`.
- Die Rücknahme oder Bestätigung der Abschwächungen von
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) — E1, Änderung des Lastenhefts.
- Eine Änderung des Wortlauts von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) oder
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) — sie nennen die Ausnahmen nicht und treffen sie nicht;
  ein Wortlaut ändert sich nach der Annahme allein durch Folge-ADR.
- Spec-Befunde der SuccessFactors-Stellen — `slice-102`.

## 2. Definition of Done

- [x] Die Konsequenzen von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) nennen die Folgepflicht
      gegenüber [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und
      [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) mit den Nummern oben und sagen, was bei Annahme vor
      oder nach den beiden zu tun ist.
- [ ] `Schärft:` von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) stimmt mit den Stellen der
      Spezifikation überein, die die Entscheidungen Nr. 1 bis Nr. n festlegen; ein Abgleich in der Closure-Notiz nennt
      je Stelle den Beleg.
- [x] Der ADR-Index (`docs/plan/adr/README.md`) bleibt stimmig.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` | update | Konsequenzen und `Schärft:`; Status `Proposed`, Wortlaut änderbar |
| `docs/plan/adr/README.md` | keine Änderung | Zeile 0066 (Titel, Status, Bezug) bleibt stimmig |
| `docs/reviews/<datum>-slice-120-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Gelesen und festgestellt (Architect):**

| Punkt | Ergebnis | Ort |
|---|---|---|
| Status [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) | beide `Proposed`; [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) `Proposed`; keine Hard-Rule-Wirkung heute | Kopf der drei ADRs |
| Zeiger in [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) | nennen Pflicht und Nummern schon ([ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1, 31; [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) Nr. 2, 4, 8), keine Änderung nötig | [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) §Kontext, [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) §Kontext |
| Folgepflicht in [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) | Nummern mit je einem Satz und Regel „vorher angenommen: Folge-ADR“ ergänzt | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) §Konsequenzen |
| `Schärft:` ergänzt | SPEC-450 Nr. 1, 2 (`writtenFields`, `runDate`), SPEC-359 Nr. 8 (`runDate` des Laufs), SPEC-125 i) (4) (Löschen) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-231 | nicht aufgenommen: [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) legt keine Zeitzone fest, sie nennt allein den Tag des Laufs und des Versuchs | — |
| `Schärft:` ergänzt, zweite Runde | [SPEC-137](../../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10 (Zeile SuccessFactors: ändern, nie löschen, zuordnen, entziehen = Nr. 4 und 5 der ADR), [SPEC-451](../../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 4 (Ausnahme hängt allein am `targetType` des Paars = Nr. 5 der ADR) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-138 Nr. 1, gelesen, nicht aufgenommen | `personIdExternal` steht dort als Verweis auf SPEC-507 Nr. 4, die Stelle ist schon geschärft; SPEC-138 legt es nicht fest | — |
| SPEC-453 Nr. 2, gelesen, nicht aufgenommen | Vorbehalt der `targetType` der ausgelieferten Connectoren ist eine allgemeine Regel; [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) setzt sie voraus | — |
| SPEC-121 Nr. 5 a), gelesen, nicht aufgenommen | Die geschlossene Menge der Zielkennungen legt nicht [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) fest; sie liefert nur ein Ziel dazu | — |

## 4. Trigger

**Start** (`next` → `in-progress`): [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) steht auf
`Proposed` (beobachtbar im Kopf der ADR); wäre sie angenommen, gilt die Hard Rule (`AGENTS.md` §3.5), und der Punkt
wird Folge-ADR.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Die ADR wird vor dem Start angenommen — der Nachzug braucht eine Folge-ADR,
  nicht diesen Slice.
- `in-progress` → `next` (zu groß): Der Abgleich von `Schärft:` ergibt mehr als drei fehlende Stellen — der Rest
  wird ein eigener Slice.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Die Entscheidung E1 fällt gegen die Abschwächungen, und die Folgepflicht entfällt — **Ausgang:** bei Closure;
  der Nachzug sagt dann, dass keine Qualifikation nötig ist.
- Weitere Stellen der Spezifikation tragen das Ziel `successfactors` — **Ausgang:** entfallen: Zwei (SPEC-137,
  SPEC-451) sind aufgenommen, drei mit Grund nicht (§3); der Rest-Slice entfällt.
- Der Abgleich von `Schärft:` findet eine Stelle, die die ADR nicht festlegt — **Ausgang:** bei Closure; sie wird
  nicht aufgenommen.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` trifft den Gegenstand;
der Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
