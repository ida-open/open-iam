# Slice slice-125: Eigentumsnachweis bei vorhandenem `account`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) (Eigentumsnachweis).
Herkunft: Bedrohung F-14 aus Review und Verifikation von
[slice-060](../done/slice-060-konto-und-sollzustand-der-provisionierung.md), Grenzen in
[slice-114](../done/slice-114-nacharbeit-zu-konto-und-sollzustand.md) §3 und §6.

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 c) · `SPEC-365` Nr. 3 d) · `SPEC-451` Nr. 4 — festgelegt (Architect);
`SPEC-253` Nr. 10 d) (`MANAGED_TYPE_WRITE_REJECTED`) · `SPEC-138` Nr. 8 · `SPEC-450` Nr. 2 — gelesen, nicht geändert.
Grenze der Bedrohung: `ARC-095` (Eigentumsnachweis) und `ARC-049` (Provisionierungs-Port).
**Bedrohung:** `THR-085` im Bedrohungsregister der Spezifikation; Pflichtfall `SEC-103`.

**Verantwortlich:** w2 (Claude Code), Zweig slice-125

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Auftrag führt kein `account` als verwaltet, das das System nicht angelegt hat und nicht nachweist.
Bedrohung, im Wortlaut: *Ein `account`-Objekt mit einer fremden `external_id` — geschrieben von einem Weg, der `account`
schreiben darf — würde der Auftrag als verwaltet führen; er läse, deaktivierte oder entzöge dann ein Konto, das dem
System nicht gehört.* Gebaut wird Weg 2 (Wahl und Lesart unten); Weg 1 ist kein Gegenstand dieses Slice:

1. `MANAGED_TYPE_WRITE_REJECTED` (`SPEC-253` Nr. 10 d)): Ein Weg schreibt kein Objekt der verwalteten Typen `account`
   und `account_of`; oder
2. der Fund über `EXTERNAL_ID` zählt nur mit `account_of` zu einer Identität des Mandanten und dem Kennzeichen des
   Paars, nicht schon mit `everManaged`.

**Wahl (Architect): Weg 2.** *Lesart von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k):* Der
Satz nennt drei Nachweise des Eigentums — die gelieferte Kennung, die vorab gewählte Kennung, das Kennzeichen am
Objekt — und zählt eine Übereinstimmung der Daten nie dazu. Ein Objekt `account` ist keiner der drei, auch kein
Nachweis aus dem eigenen System; es spiegelt, was das Paar festhält. Weg 2 hält den Wortlaut von k), Weg 1 ist keine
Lesart von k), sondern eine Zugriffsregel des Typs, die allein in der Spezifikation steht. Weg 1 steht schon in
`SPEC-253` Nr. 10 d) und ist dort nicht zur Wahl: Ein Weg, der `account` schreibt, verletzt die Spezifikation, er ist
kein Zustand, auf den der Slice wartet. Er ist die erste Linie, Weg 2 die zweite, die auch hält, wenn die erste einen
fremden Stand hinterlässt. Das „Kennzeichen des Paars“ aus Weg 2 ist die Kennung, die das Paar festhält. Den Fall (a)
von `SEC-103` (kein Weg schreibt `account`) trägt die Zeile `wave-007-kompositionen` der Roadmap.

**Festlegung (Spezifikation, Architect):**

- `SPEC-365` Nr. 3 d): Das `account` ist kein Nachweis. Der Auftrag führt das Zielobjekt über die Kennung des Paars; die
  `externalId` des `account` zählt nur bei `everManaged`, `account_of` auf die Identität des Auftrags im selben
  Mandanten und gleicher Kennung (und `stableId`) wie das Paar; sonst bleibt es unbeachtet.
- `SPEC-451` Nr. 4: `externalId` und `stableId` des Paars bleiben die Quelle und werden mit jedem `VERIFIED`
  nachgeführt, das ein anderes Zielobjekt verifiziert; das `account` spiegelt sie.
- `SPEC-253` Nr. 10 c): Ein vorhandenes `account` ohne `everManaged` schreibt die Provisioning-Komponente beim
  `VERIFIED` neu (`account_of` auf die Identität des Auftrags) und macht das Paar `everManaged`; das verifizierte
  Zielobjekt ist verwaltet, weil es die Regeln für verwaltete Zielobjekte erfüllt, nicht weil das Objekt bestand.

**Bedrohung `THR-085`, Ausgang: gemindert.** Stufe `Hoch` (gleiche Folge wie `THR-059`: Entzug und Deaktivierung am
fremden Konto). Herstellbarer Aufbau und Gegenprobe: `SEC-103`. Die Minderung hält, wenn (b) bis (e) gelten; (d) ist die
Gegenprobe. Das Register führt weder eine Risikoakzeptanz noch ein „Nicht verhindert“: Der Schreibzugriff auf den
Datenspeicher selbst ist aus dem Eintrag ausgenommen (dort schreibt auch das Paar); ob das eine Aussage des Security
Owners braucht, entscheidet er (§6, `LF-125-1`).

Gebaut ist heute allein die Prüfung auf `everManaged` (`Accounts.externalId`); sie mindert den Fund ohne verwaltetes
Paar (`slice-114`). Zwei Grenzen bleiben bis zu diesem Slice, beide heute nicht erreichbar, weil kein Weg `account`
schreibt (die Referenzanwendung gibt allein `identity` frei):

- Ein geänderter `external_id` eines `account` bei einem Paar mit `everManaged` wird befolgt; der Fund über
  `EXTERNAL_ID` gilt als verwaltet, ohne Kennzeichen.
- Nach einer Änderung des Abgleichsmerkmals legt der Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an,
  das erste bleibt aktiv und verwaist. Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account`
  nicht fest; der Zweig `existing != null` von `Accounts.verified` setzt weder `everManaged` noch `account_of`
  (`slice-114`, Fälle R-4, R-4b).

**Start-Trigger:** entfällt. Er hing an Weg 1; ein Weg, der `account` schreibt, ist ein Fehler an `SPEC-253` Nr. 10 d),
kein Zustand, auf den der Slice wartet. Die Festlegung steht in der Spezifikation; der Code folgt ihr.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Prüfung der Form von `permissions` beim Schreiben der Rolle und die Obergrenze der Zuweisungen** — eine Grenze der
  Zusage, kein Ausgang der Bedrohung; Träger bleibt die Zeile `wave-005-iam` der Roadmap, Trigger „ein Betreiber meldet
  einen blockierten Entzug“.
- **`lockShared` gemeinsamer Zielobjekte** — `wave-006-adapter` (R-6b in CO-008); eine andere Grenze.
- **`allowDelete` und das Löschen von `account`** (R-37) — Zeile `wave-005-iam`, ein eigener Gegenstand.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Schutz nach der Festlegung:** Die Festlegung steht in der Spezifikation (`SPEC-365` Nr. 3 d), `SPEC-451`
      Nr. 4, `SPEC-253` Nr. 10 c)); gebaut ist sie: Das Paar führt die Kennung und wird mit jedem `VERIFIED`
      nachgeführt; die Kennung des `account` zählt nur mit gleicher Kennung, `account_of` auf die Identität und
      `everManaged`; ein vorhandenes `account` ohne `everManaged` schreibt `verified` neu. Ein Fall je Zusage, je Fall
      eine Mutation, rot.
- [ ] **(2) Die beiden Grenzen (`SEC-103` (b) bis (e)):** Ein Fall hält je Grenze, dass der Zustand nach der Minderung
      gilt: ein `account` mit fremder `external_id` führt den Auftrag nicht auf das fremde Objekt, auch bei einem Paar
      mit `everManaged` (b), (c); nach einer Änderung des Abgleichsmerkmals entsteht kein zweites Zielobjekt neben einem
      aktiven ersten (e); die Gegenprobe (d) bleibt grün.
- [x] **(3) Bedrohungsregister:** Das Register in der Spezifikation führt die Bedrohung als `THR-085` mit dem
      Pflichtfall `SEC-103` (Beleg: Zeile `THR-085` und `SEC-103` in `spec/specification.md`, `make docs-check-host`
      grün); der Kopf nennt sie.
- [ ] `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Stand des Plans: nach der Festlegung des Architect; der Lauf schreibt die Zeilen fort.

| Datei / Komponente | Änderungs-Art | Begründung und roter Fall |
|---|---|---|
| `Accounts.kt` (`externalId`) | update | Punkt 1 und 2: Kennung aus dem `account` nur mit `everManaged`, `account_of` auf die Identität und gleicher Kennung wie das Paar; roter Fall: ein `account` mit fremder `external_id` bei Paar mit `everManaged` (`SEC-103` (b), (c)) |
| `Accounts.kt` (`verified`), `OrderProcessor.kt` (Paar) | update | Zweig `existing != null` schreibt das `account` neu, setzt `account_of` und `everManaged`; das Paar führt `external_id` mit jedem `VERIFIED` (heute schreibt es nur `account`); roter Fall: vorhandenes `account` ohne `everManaged`, danach geänderte Abgleichsmerkmal (`SEC-103` (e)) |
| `KontoEigentumTest` (Fälle `Grenze bis …`) | update | Die Fälle, die heute die Grenzen pinnen (R-4, R-4b, `Grenze bis MANAGED_TYPE_WRITE_REJECTED …`), werden zu Fällen der Minderung; (d) ist die Gegenprobe |
| `docs/reviews/<datum>-slice-125-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Benannt statt gebaut:** die Prüfung der Form von `permissions` beim Schreiben der Rolle (Zeile `wave-005-iam`).

## 4. Trigger

**Start** (`open` → `next`): Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account` fest — erfüllt
(Festlegung des Architect, siehe §1). Kein anderer Slice in `in-progress/` ändert `Accounts.kt`.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Minderung verlangt einen neuen Zustand des Auftrags oder einen neuen Port.
- `in-progress` → `open` (blockiert): Die Festlegung berührt einen Lastenheft-Satz — Change Request zuerst.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Start-Trigger „ein Weg kann `account` schreiben“ — **Ausgang:** entfallen. Er hing an Weg 1, der schon in
  `SPEC-253` Nr. 10 d) steht; den Fall (a) von `SEC-103` trägt die Zeile `wave-007-kompositionen` der Roadmap.
- Die Festlegung des Eigentumsnachweises fehlte in der Spezifikation — **Ausgang:** entfallen, festgelegt (`SPEC-365`
  Nr. 3 d), `SPEC-451` Nr. 4, `SPEC-253` Nr. 10 c)).
- **Bedrohung `THR-085`** — **Ausgang:** gemindert (§1), Beleg beim Bau: `SEC-103` (b) bis (e), je Zusage eine Mutation.
- **`LF-125-1`** (Lesart-Frage an den Operator zu
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) und
  [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling)): ob ein Schreibzugriff auf
  den Datenspeicher (Paar und `account` zugleich) zu dieser Bedrohung gehört; dann stünde dort „Nicht verhindert“, und
  die Stufe `Hoch` verlangte eine befristete Risikoakzeptanz des Security Owners. Das Register nimmt die Entscheidung
  nicht vorweg: Es führt die Bedrohung ohne diesen Weg. — **Ausgang:** weiter offen, Träger Operator-Entscheidung
  (Trigger: Antwort des Operators); die Antwort steht in der Closure-Notiz oder als Änderung des Registers.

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
