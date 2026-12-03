# Slice slice-125: Eigentumsnachweis bei vorhandenem `account`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) (Eigentumsnachweis).
Herkunft: Bedrohung F-14 aus Review und Verifikation von
[slice-060](../done/slice-060-konto-und-sollzustand-der-provisionierung.md), Grenzen in
[slice-114](../done/slice-114-nacharbeit-zu-konto-und-sollzustand.md) §3 und §6.

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 (d: `MANAGED_TYPE_WRITE_REJECTED`) · `SPEC-365` Nr. 3 · `SPEC-138` Nr. 5 ·
`SPEC-451` Nr. 6 · `SPEC-450` Nr. 2 — gelesen; die Festlegung des Eigentumsnachweises bei einem vorhandenen `account`
steht noch aus (Architect). Grenze der Bedrohung: `ARC-095` (Eigentumsnachweis) und `ARC-049` (Provisionierungs-Port).

**Verantwortlich:** w2 (Claude Code), Zweig slice-125

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Auftrag führt kein `account` als verwaltet, das das System nicht angelegt hat und nicht nachweist.
Bedrohung, im Wortlaut: *Ein `account`-Objekt mit einer fremden `external_id` — geschrieben von einem Weg, der `account`
schreiben darf — würde der Auftrag als verwaltet führen; er läse, deaktivierte oder entzöge dann ein Konto, das dem
System nicht gehört.* Gebaut wird eines von beiden, der Architect wählt vor dem Start:

1. `MANAGED_TYPE_WRITE_REJECTED` (`SPEC-253` Nr. 10 d)): Ein Weg schreibt kein Objekt der verwalteten Typen `account`
   und `account_of`; oder
2. der Fund über `EXTERNAL_ID` zählt nur mit `account_of` zu einer Identität des Mandanten und dem Kennzeichen des
   Paars, nicht schon mit `everManaged`.

Gebaut ist heute allein die Prüfung auf `everManaged` (`Accounts.externalId`); sie mindert den Fund ohne verwaltetes
Paar (`slice-114`). Zwei Grenzen bleiben bis zu diesem Slice, beide heute nicht erreichbar, weil kein Weg `account`
schreibt (die Referenzanwendung gibt allein `identity` frei):

- Ein geänderter `external_id` eines `account` bei einem Paar mit `everManaged` wird befolgt; der Fund über
  `EXTERNAL_ID` gilt als verwaltet, ohne Kennzeichen.
- Nach einer Änderung des Abgleichsmerkmals legt der Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an,
  das erste bleibt aktiv und verwaist. Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account`
  nicht fest; der Zweig `existing != null` von `Accounts.verified` setzt weder `everManaged` noch `account_of`
  (`slice-114`, Fälle R-4, R-4b).

**Start-Trigger:** ein Weg kann `account` schreiben. Bis dahin ist der Slice `open`; der Architect legt den
Eigentumsnachweis bei einem vorhandenen `account` in der Spezifikation fest, bevor der Code folgt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Prüfung der Form von `permissions` beim Schreiben der Rolle und die Obergrenze der Zuweisungen** — eine Grenze der
  Zusage, kein Ausgang der Bedrohung; Träger bleibt die Zeile `wave-005-iam` der Roadmap, Trigger „ein Betreiber meldet
  einen blockierten Entzug“.
- **`lockShared` gemeinsamer Zielobjekte** — `wave-006-adapter` (R-6b in CO-008); eine andere Grenze.
- **`allowDelete` und das Löschen von `account`** (R-37) — Zeile `wave-005-iam`, ein eigener Gegenstand.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Festlegung und Schutz:** Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account` fest
      (Architect); gebaut ist die gewählte Minderung (`MANAGED_TYPE_WRITE_REJECTED` oder Fund nur mit `account_of` und
      Kennzeichen). Ein Fall je Zusage, je Fall eine Mutation, rot.
- [ ] **(2) Die beiden Grenzen:** Ein Fall hält je Grenze, dass der Zustand nach der Minderung gilt: ein `account` mit
      fremder `external_id` führt den Auftrag nicht auf das fremde Objekt, auch bei einem Paar mit `everManaged`; nach
      einer Änderung des Abgleichsmerkmals entsteht kein zweites Zielobjekt neben einem aktiven ersten.
- [ ] **(3) Bedrohungsregister:** Das Register in der Spezifikation führt die Bedrohung unter einer Kennung (Architect);
      der Slice nennt sie im Kopf.
- [ ] `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Stand des Plans: vor dem Start; die Zeilen setzt der Lauf nach der Festlegung des Architect fort.

| Datei / Komponente | Änderungs-Art | Begründung und roter Fall |
|---|---|---|
| `Accounts.kt` (`externalId`, `verified`) | update | Punkt 1 und 2; roter Fall: ein `account` mit fremder `external_id` bei Paar mit `everManaged` |
| Schreibweg der Objekte `account`, `account_of` | update, falls Minderung 1 | `MANAGED_TYPE_WRITE_REJECTED` (`SPEC-253` Nr. 10 d)) |
| `KontoEigentumTest` (Fälle `Grenze bis …`) | update | Die Fälle, die heute die Grenzen pinnen, werden zu Fällen der Minderung |
| `docs/reviews/<datum>-slice-125-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Benannt statt gebaut:** die Prüfung der Form von `permissions` beim Schreiben der Rolle (Zeile `wave-005-iam`).

## 4. Trigger

**Start** (`open` → `next`): Ein Weg kann `account` schreiben, und die Spezifikation legt den Eigentumsnachweis bei
einem vorhandenen `account` fest. Kein anderer Slice in `in-progress/` ändert `Accounts.kt`.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Minderung verlangt einen neuen Zustand des Auftrags oder einen neuen Port.
- `in-progress` → `open` (blockiert): Die Festlegung berührt einen Lastenheft-Satz — Change Request zuerst.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Start-Trigger tritt ein, bevor der Slice läuft (ein Weg schreibt `account`, `MANAGED_TYPE_WRITE_REJECTED` ist
  nicht gebaut) — **Ausgang:** bei Closure; der Weg wird nicht freigegeben, solange der Slice nicht in `done/` liegt.
- Die Festlegung des Eigentumsnachweises fehlt in der Spezifikation — **Ausgang:** bei Closure; der Architect legt sie
  vor dem Start fest, der Code folgt ihr.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Beobachtung trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
