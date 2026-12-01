# Slice slice-040: Eigene Regel berechnet ein Attribut; dauerhafte Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-004` · `SPEC-027` · `SPEC-213` · `SPEC-460` · `SPEC-461` · `SPEC-463`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-040`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine deklarative Regel aus einem eigenen Regelpaket der Referenzanwendung berechnet ein Attribut der
Identität, und jede Änderung, die es betrifft, rechnet es über einen dauerhaften Auftrag neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zuweisung und Entzug der Rolle — `slice-042`. Eine Regel weist keine Rolle zu: Ihre Wirkungen sind abschließend, und
  `REQUEST_ACTION` führt nichts aus (`SPEC-186` Nr. 4, `SPEC-461` Nr. 4); eine Zuweisung mit Herkunft `RULE` entsteht
  allein aus einem Prozess desselben Pakets (`SPEC-225` Nr. 7 a), `SPEC-309` Nr. 4, `SPEC-401`).
- Prozesse — `slice-042` für den dünnen Weg, `wave-004-kern` für den Rest.
- Skalierungsmessung — `slice-043`; sie misst die Warteschlange dieses Slice.
- Unterschrift und Freigabe von Regelpaketen — `wave-004-kern`; auf dem Weg eine benannte Grenze (§3).
- Provisionierung der Rolle — `slice-041`.
- Neuberechnung mit Messaging-Adapter — `wave-006-adapter`; ohne Broker entstehen die Aufträge im Commit der Mutation.
- Nachholen ohne Ereignis aus den offenen Urhebern (`SPEC-386` Nr. 8 e)) — `wave-004-kern`; die offenen Urheber gehören
  zu den Zählern, die schon `slice-039` benannt statt gebaut hat.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Das Regelpaket der Referenzanwendung wird übergeben, nach Form, Typen und Zyklen geprüft und aktiviert; ein
      fehlerhaftes Paket wird abgewiesen, ohne dass etwas gespeichert wird; durch Tests belegt
      ([LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).
- [ ] Anlage und Änderung einer Identität legen im Commit der Mutation einen deduplizierbaren Neuberechnungsauftrag an;
      ein Worker im Prozess der Anwendung schreibt den Wert als versionierten Command mit Glied der Audit-Kette zurück,
      und die Änderung eines gelesenen Attributs rechnet neu. Nachweis über `make durchstich`
      ([LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).
- [ ] Ein abgebrochener Auftrag wird nach Ablauf seiner Lease erneut verarbeitet, ohne doppelte wirksame Änderung,
      auch wenn zwei Worker dieselbe Warteschlange verarbeiten; durch Tests belegt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Regel- und Auswertungsmodule des Kerns (`blf-rules`, `blf-catalog`, `blf-engine`) | neu / update | Paket, Ausdrücke, Regel und Neuberechnung — der Weg, so dünn wie möglich |
| Regelpaket der Referenzanwendung | neu | Eigene Regel eines Anwenders |
| Schema der Referenzanwendung, `tools/repo/durchstich.sh` | update | Paket, Aufträge, berechnetes Attribut |
| `spec/specification.md` | update | Was der Code zeigt |
| Tests | neu | Paket, Neuberechnung und Wiederholung nach [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |

Ansatz:

- Die Regel steht ausschließlich deklarativ im Paket; Code des Anwenders läuft nicht im Kern.
- Das Paket führt zunächst die Regel des berechneten Attributs; `slice-042` ergänzt in einem späteren Stand die Regel
  `DECIDE` und die Prozesse.
- Die Warteschlange ist die, die `slice-043` misst: dauerhaft, deduplizierbar, mit Lease und Versuchszähler (`SPEC-004`,
  `SPEC-213`); mehrere Worker-Replikate auf einer Datenbank sind ihr Normalfall. Was `SPEC-004` b) offen lässt, etwa
  ob Übernahme und Abschluss gebündelt committen, wählt der Lauf und nennt es in §7 als Wahl, nicht als Vorgabe; die
  Wahl bestimmt die Quote der Messung.
- Benannt statt gebaut, vor dem ersten Code bekannt: Unterschriften und Freigabe des Pakets (`SPEC-041`, `SPEC-463`
  Nr. 6 und 7); Pfade über Relationen (`SPEC-186` Nr. 3), weil der Weg keine Relationen hat; der Aktivierungsauftrag
  für schon bestehende Objekte; Quarantäne und Wiederaufnahme über `RecalculationJobPort` (`SPEC-489`). Der Lauf ergänzt
  die Liste in Schritt 4 Nummer für Nummer gegen `SPEC-004`, `SPEC-461` und `SPEC-463`, bevor Code entsteht.
- Erprobt die vorgeschlagenen [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
  [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md); sie sind keine Vorbedingung.
  [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) erprobt der Weg nicht, weil er ohne
  Unterschriften läuft.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-039` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Regelweg und Messung passen nicht in einen Lauf; die Messung wird ein eigener Slice.
  **Grund des Übergangs:** eingetreten, und mehr als benannt: Der Plan war nicht baubar, weil eine Regel keine Rolle
  zuweist und §1 Prozesse ausschloss. Die Messung ist `slice-043`, Zuweisung und Entzug sind `slice-042`.
- `in-progress` → `next`: Paket und dauerhafte Neuberechnung passen nicht in einen Lauf; das Laden des Pakets wird ein
  eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Die Regelform der Spezifikation trägt das berechnete Attribut nicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Skalierungszusage hält auch mit mehreren Mandanten nicht — **Ausgang:** entfallen: Die Messung ist nicht mehr
  Gegenstand dieses Slice; das Risiko steht wortgleich in `slice-043` §6.
- Die Regelsprache der Spezifikation reicht für die Zuweisung nicht — **Ausgang:** entfallen: Die Spezifikation trägt
  die Zuweisung, über einen Prozess desselben Pakets statt über die Regel (`SPEC-401`, `SPEC-464`); der Fehler lag im
  Plan, der Prozesse ausschloss. Die Zuweisung ist Gegenstand von `slice-042`.
- Was der Weg von Paket und Neuberechnung auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** bei Closure.
- Eine Wahl dieses Laufs an der Warteschlange wird zur Vorgabe der Messung in `slice-043`
  (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) — **Ausgang:** bei Closure.
- Der Neuschnitt verliert eine in diesem Plan festgehaltene Entscheidung (`BEO-ALL/umschnitt-verliert-entschiedenes`)
  — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/auslassung-ohne-benennung` (1×),
`BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (1×) und `BEO-ALL/umschnitt-verliert-entschiedenes` (1×), je als
Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
