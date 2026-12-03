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
`SPEC-225`, `SPEC-452`, `SPEC-450`, `SPEC-359`,
`SPEC-125`, `SPEC-137`, `SPEC-451`, `SPEC-212`, `ARC-113`, `ARC-114`)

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
      Spezifikation überein, die die Entscheidungen Nr. 1 bis Nr. 7 festlegen (Maßstab: die Stelle sagt, was eine Nummer
      der ADR bestimmt; eine Stelle, die nur auf die Festlegung verweist, sie aufzählt oder aus ihr folgt, zählt
      nicht); ein Abgleich in der Closure-Notiz nennt je Stelle den Beleg.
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
| `Schärft:` ergänzt | SPEC-450 Nr. 1 und 3 (`writtenFields`), Nr. 2 (`runDate`), SPEC-359 Nr. 8 (`runDate` des Laufs), SPEC-125 i) (4) (Löschen) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-231 | nicht aufgenommen: [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) legt keine Zeitzone fest, sie nennt allein den Tag des Laufs und des Versuchs | — |
| `Schärft:` ergänzt, zweite Runde | [SPEC-137](../../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10 (Zeile SuccessFactors: allein ändern, nie löschen, nie aktivieren oder deaktivieren = Nr. 4 der ADR; „zuordnen“ und das Anlegen eines fehlenden Satzes trägt [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), nicht die ADR), [SPEC-451](../../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 4 (Ausnahme hängt allein am `targetType` des Paars = Nr. 5 der ADR) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| `Schärft:` ergänzt, dritte Runde | [SPEC-212](../../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers) Zeile SuccessFactors (Pflichtkonfiguration „OAuth-Client an die technische Identität binden“ und Ansichtsrecht auf `hiringNotCompleted` = Nr. 2 und Konsequenzen der ADR; die Stelle trägt keine eigene Nr. 4, die Tabelle ist gemeint) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-138 Nr. 1, gelesen, nicht aufgenommen | `personIdExternal` steht dort als Verweis auf SPEC-507 Nr. 4, die Stelle ist schon geschärft; SPEC-138 legt es nicht fest | — |
| SPEC-453 Nr. 2, gelesen, nicht aufgenommen | Vorbehalt der `targetType` der ausgelieferten Connectoren ist eine allgemeine Regel; [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) setzt sie voraus | — |
| SPEC-121 Nr. 5 a), gelesen, nicht aufgenommen | Die geschlossene Menge der Zielkennungen legt nicht [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) fest; sie liefert nur ein Ziel dazu | — |
| SPEC-365 Nr. 3, gelesen, nicht aufgenommen | `ownershipMarker = NONE` für SuccessFactors folgt aus „keine Anlage“ (Nr. 4 der ADR); die ADR legt den Eigentumsnachweis nicht fest | — |
| SPEC-363 Nr. 4, gelesen, nicht aufgenommen | Gegenstand der Bestandsaufnahme verweist auf SPEC-506 Nr. 3 (schon geschärft); die ADR nennt die Grundmenge nur für Lesen und Schreiben | — |
| SPEC-239 Nr. 2 d), gelesen, nicht aufgenommen | verweist auf SPEC-225 Nr. 8 (schon geschärft); eigene Festlegung zum Tresor, nicht von der ADR | — |
| SPEC-359 Nr. 7 a), gelesen, nicht aufgenommen | Austritt trotz Validierung bei einem Datensatz mit `defect` regelt den Lauf; die ADR legt nur das Feld `defect` fest (SPEC-358, schon geschärft); Nr. 8 steht drin, weil dort der Tag des Laufs (`runDate`) gilt, den die ADR festlegt | — |

**Gegenprobe zu §6 (grep „successfactors“, `SF-E2E`, `personIdExternal` in `spec/specification.md` und
`spec/architecture.md`, jede Fundstelle einem Abschnitt zugeordnet).**

- Aufgenommen: SPEC-505 bis SPEC-509, SPEC-358, SPEC-225, SPEC-452, SPEC-450, SPEC-359, SPEC-125, SPEC-137, SPEC-451,
  SPEC-212; ARC-113, ARC-114.
- Gelesen, nicht aufgenommen, oben begründet: SPEC-231, SPEC-138, SPEC-453, SPEC-121, SPEC-365, SPEC-363, SPEC-239.
- Gelesen, nicht aufgenommen, Aufzählung oder Verweis ohne eigene Festlegung: SPEC-057 (Prüffälle SEC-84, SEC-85),
  SPEC-113 (Risikoregister), SPEC-110 (Artefaktmatrix), SPEC-150 (Artefaktliste), SPEC-155, SPEC-234, SPEC-242,
  SPEC-279, SPEC-280 (Rückverfolgung), SPEC-307, SPEC-357 (`location`, Verweis auf SPEC-506), SPEC-141, SPEC-500
  (Vertragsfall `SRC-CT-02`) und die Verfeinerungen zu
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) und
  [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), die auf SPEC-505
  bis SPEC-509 verweisen.
- `spec/architecture.md`: ARC-113 und ARC-114 sind aufgenommen; ARC-017, ARC-099 und die Diagramme nennen
  SuccessFactors in einer Aufzählung.
- Die Abschnitte der Historie (Nr. 19) nennen SuccessFactors als Protokoll und sind keine Stelle.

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
- Weitere Stellen der Spezifikation tragen das Ziel `successfactors` — **Ausgang:** entfallen: Die Gegenprobe in §3
  nennt jede Fundstelle; aufgenommen sind die Stellen in `Schärft:`, alle übrigen
  mit Grund nicht; der Rest-Slice entfällt.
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
