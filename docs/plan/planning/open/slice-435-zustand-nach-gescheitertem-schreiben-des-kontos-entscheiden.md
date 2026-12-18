# Slice slice-435: Zustand nach gescheitertem Schreiben des Kontos entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 c) (Satz „Scheitert sie …, bleibt der Auftrag vor `VERIFIED` im Zustand
`RECONCILING`“) · je nach Lesart `SPEC-451`.

**Verantwortlich:** —

**Autor:** Claude (Implementer, Befund des Reviews von slice-423). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation und der Code sagen verschiedenes über den Zustand eines Auftrags, dessen Schreiben des
`account` beim Übergang nach `VERIFIED` scheitert. `SPEC-253` Nr. 10 c): Der Auftrag „bleibt vor `VERIFIED` im Zustand
`RECONCILING`“, die Wiederholung liest erneut und zählt gegen `PROVISIONING_MAX_READ_RETRIES`. Der Code setzt
`RETRYABLE` (`OrderProcessor.verifiedNotWritten`, dann `OrderStateMachine.readFailed`), und fünf Fälle erwarten das:

- `KontoTest`: „scheitert das Schreiben des Kontos, bleibt der Übergang nach VERIFIED nicht bestehen“.
- `FehlerwegeKontoTest`: „eine andere Ausnahme als TransactionFailed beim Schreiben des Kontos zählt als lesende
  Wiederholung …“, „eine IllegalArgumentException beim Schreiben von VERIFIED zählt …“, „eine ClassCastException beim
  Schreiben von VERIFIED zählt …“, „ein dauerhafter Fehler beim Schreiben des Kontos endet nach den lesenden
  Wiederholungen in der Quarantäne“.

Der Slice zieht die Entscheidung nach. **Festgelegt** (slice-558 §3, F43, 2026-12-18): Lesart 1 in `SPEC-119` Nr. 3
und `SPEC-253` Nr. 10 c). Scheitert die Transaktion des Übergangs nach `VERIFIED`, bleibt ein Auftrag aus
`RECONCILING` dort; aus `IN_PROGRESS` geht er nach einem schreibenden Aufruf nach `RECONCILING`, ohne ihn nach
`RETRYABLE`. Jede dieser Wiederholungen zählt gegen `PROVISIONING_MAX_READ_RETRIES`, danach `QUARANTINED` mit
`RETRIES_EXHAUSTED`. Lesart 2 ist verworfen, weil
der Versuch Zielwirkung hatte, Lesart 3, weil weder Zustand noch Kante neu ist. Die Lesarten bei Aufnahme:

1. **Spezifikation gilt:** Code und die fünf Fälle ändern sich auf `RECONCILING` (oder den Zustand, den der Architect
   nennt).
2. **Code gilt:** `SPEC-253` Nr. 10 c) nennt den Zustand, den der Code setzt; die Fälle bleiben, der Satz ist
   Fortschreibung der Spezifikation.
3. **Entscheidung mit Architektur-Wirkung:** Berührt die Wahl die Zustandsmaschine über diesen Satz hinaus (Übergänge
   nach `RECONCILING`, Sicht der Betreiber), steht sie in einer ADR, und die Spezifikation folgt ihr.

Bis zur Entscheidung tragen die fünf Fälle bei `SPEC-253` Nr. 10 c) allein den Teil, den ihr Freitext nennt (Konto und
Übergang in einer Transaktion, Zählung der lesenden Wiederholungen); sie belegen den Zustand nicht gegen den Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung des Lastenhefts — [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) nennt den
  Zustand nicht; ein Widerspruch dort wäre ein Change Request.
- Keine anderen Fälle von `SPEC-253` Nr. 10 c) — die übrigen Fälle (Atomarität, Lease-Verlust) tragen den Satz ohne
  Zustand und stehen nicht im Widerspruch.
- Kein Tag-Umbau der Testquellen — die Tags stehen seit slice-423; dieser Slice ändert sie nur, wenn die Entscheidung es
  verlangt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Angleichung: Code und die fünf Fälle (oder allein die Spezifikation bei Lesart 2) stimmen mit der Entscheidung
  überein; je Lesart wird die Mutation „anderer Zustand nach gescheitertem Schreiben“ in einem eigenen Arbeitsbaum rot
  gesehen.
- [ ] `make gates` grün; die Stempel sind committet.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `spec/specification.md` (`SPEC-119` Nr. 3, `SPEC-253` Nr. 10 c)) | gelesen | festgelegt (Lesart 1) |
| `iam/application/open-iam-provisioning/src/main/` (`OrderProcessor`, `OrderStateMachine`) | update | `verifiedNotWritten` nach Lesart 1 |
| `iam/application/open-iam-provisioning/src/test/` (`KontoTest`, `FehlerwegeKontoTest`) | update | die fünf Fälle (Zustand) nach Lesart 1, ein Fall ohne schreibenden Aufruf (`RETRYABLE`) |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: die Mutation „anderer Zustand nach gescheitertem Schreiben“ je Weg (mit und ohne schreibenden Aufruf).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-423` ist geschlossen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Lesart 3 verlangt eine ADR mit weiterer Zustandsmaschine-Wirkung; dann trennt der
  Planner die ADR ab.
- `in-progress` → `open` (blockiert): Die Lesart verlangt eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`SPEC-253` Nr. 10 c) und der Code nennen denselben Zustand, die Fälle belegen ihn, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Widerspruch liegt seit dem Slice, der den Satz einführte, im Bestand und trägt die Matrix von `SPEC-253` (26
  bestandene Fälle) ohne Abweichung; bis zur Entscheidung zählt der Nachweis des Zustands nicht.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `durchstich`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.

