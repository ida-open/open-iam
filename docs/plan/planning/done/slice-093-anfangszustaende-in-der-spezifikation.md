# Slice slice-093-anfangszustaende-in-der-spezifikation: Anfangszustände in der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

**Berührte Spec-Stellen:** `SPEC-004` · `SPEC-124` · `SPEC-239` Nr. 3 · `SPEC-454` Nr. 3 und Nr. 7 ·
`SPEC-462` Nr. 6 · `ARC-003` · `ARC-004` · `ARC-061`

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-093.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation nennt den Zustand, mit dem ein Neuberechnungsauftrag, eine Prozessinstanz und die Freigabe
einer Rückführung entstehen und ob ein vorgemerktes Ereignis eine wartende Instanz ohne Prozess-Adapter vor `nextRunAt`
fällig macht; die Zustandsdiagramme der Sicht tragen danach die Kante vom Anfang zu diesem Zustand, und der Hinweis der
Sicht zur offenen Frage entfällt.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke: `SPEC-004`, `SPEC-124` und `SPEC-239` Nr. 3 legen Zustandsmenge und Übergänge fest, aber nicht den Zustand, in
dem das Objekt entsteht. Die Diagramme tragen deshalb keine Anfangskante. Das Review des Slice fand außerdem: `SPEC-454`
Nr. 3 d), Nr. 7 und `SPEC-462` Nr. 6 sagen nicht, ob ein vorgemerktes Ereignis die Instanz ohne Prozess-Adapter früher
fällig macht als `nextRunAt`; die Sicht nennt die Frage als offen (`docs/reviews/2026-12-02-slice-076.md`, F-2).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Zustände oder Übergänge — der Slice ergänzt den Anfangszustand, den die Abläufe der Spezifikation schon
  voraussetzen; eine Änderung der Menge ist eine eigene Entscheidung.
- Änderungen am Lastenheft — die Festlegung ist technisch und gehört in die fortschreibbare Spezifikation.
- Anfangszustände anderer Zustandsmaschinen — sie stehen in `slice-088` bis `slice-091` und in der Spezifikation, wo
  sie genannt sind.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Spezifikation.** `SPEC-004`, `SPEC-124` und `SPEC-239` Nr. 3 nennen je den Zustand, in dem Auftrag, Instanz
  bzw. Freigabe entstehen, mit der Stelle des Abschnitts, die ihn setzt.
- [x] **Wartende Instanz.** `SPEC-454` Nr. 7 oder `SPEC-462` Nr. 6 legen fest, ob ein vorgemerktes Ereignis die
  Instanz ohne Prozess-Adapter vor `nextRunAt` fällig macht; die Sequenz an `ARC-004` zeigt die Festlegung statt des
  Hinweises auf die offene Frage.
- [x] **Sicht.** Die drei Zustandsdiagramme der Sicht (`ARC-003`, `ARC-004`, `ARC-061`) tragen die Kante vom Anfang zu
  diesem Zustand.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/` — nicht anwendbar, begründet in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Anfangszustand in drei Abschnitten; Fälligkeit bei vorgemerktem Ereignis |
| `spec/architecture.md` | update | Anfangskante in drei Diagrammen; Hinweis zur offenen Frage ersetzt |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Der Anfangszustand folgt aus dem Verhalten, das die Abschnitte und ihre Nachweise schon beschreiben; wo das
  Verhalten zwei Lesarten zulässt, geht der Slice zurück zum Planner.

**Stand der Umsetzung (2026-12-03).**

- Geliefert in `spec/specification.md`: Anfangszustand von `SPEC-004` (neuer Punkt k), `SPEC-124` (`RUNNING`, erster
  Schritt, `stepAttempts` 0, sofort fälliges `nextRunAt` nach `SPEC-454` Nr. 11) und `SPEC-239` Nr. 3 (neuer Punkt f),
  `REQUESTED`), je mit der Stelle, die ihn setzt. `SPEC-454` Nr. 7 legt fest: Das Vormerken eines zählenden Ereignisses
  setzt `nextRunAt` in derselben Transaktion auf `now`, allein bei einer Instanz, die an einem `WAIT_FOR_EVENT`
  auf den Typ wartet (Backoff und `WAIT_FOR_TIMER` behalten es), auch ohne Prozess-Adapter; mit Adapter führt der
  Worker nichts aus,
  das Setzen bleibt. `SPEC-004` k) nennt alle Anlagepfade und `nextRunAt`, `leaseVersion` und `leaseUntil` der Anlage,
  `SPEC-239` Nr. 3 f) `expiresAt`. Je Festlegung eine Historie-Zeile.
- Geliefert in `spec/architecture.md`: Die Zustandsdiagramme zu `ARC-003`, `ARC-004` und `ARC-061` tragen die Kante
  `[*] --> PENDING`, `[*] --> RUNNING` bzw. `[*] --> REQUESTED`, die Prosa verlinkt `SPEC-004` k), `SPEC-124` und
  `SPEC-239` Nr. 3 f); die Sequenz zu `ARC-004` nennt die Festlegung von `SPEC-454` Nr. 7 statt des Hinweises auf die
  offene Frage. `Letzte Änderung` steht auf 2026-12-03.
- Benannt statt gebaut, Träger `wave-004-kern` (Roadmap): Pflichtfälle zu `SPEC-454` Nr. 7 — Vormerken ohne wartende
  Instanz setzt nichts; eine Instanz in anderem Zustand als wartend wird nicht vorgezogen; die wartende Instanz
  wird mit und ohne Adapter auf `now` gesetzt.
- Gelesen wurden: `spec/specification.md` (`SPEC-004`, `SPEC-026`, `SPEC-124`, `SPEC-239`, `SPEC-440` Nr. 6 h),
  `SPEC-454`, `SPEC-462`, `SPEC-005` Nr. 4), `spec/lastenheft.md` (Warten auf ein Ereignis, Fortsetzung durch einen
  Prozess-Adapter), `spec/architecture.md` (Zustandsdiagramme und Sequenz zu `ARC-004`),
  `docs/reviews/2026-12-02-slice-076.md` (F-2).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` liegt in
`done/`, weil erst dann die Diagramme stehen, die die Kante tragen; die Reihenfolge unter den wellenlosen Folge-Slices
steht im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Abschnitt lässt mehr als den Anfangszustand offen.
- `in-progress` → `open` (blockiert — Carveout?): Der Code oder ein Nachweis setzt einen anderen Anfangszustand, als
  die Abschnitte voraussetzen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegung weicht vom gebauten Verhalten ab, sobald der Code der Abschnitte besteht. —
  **Ausgang:** weiter offen, Träger `wave-004-kern` (Prozess, `SPEC-124`, `SPEC-454` Nr. 7) und `wave-005-iam`
  (Freigabe der Re-Identifizierung, `SPEC-239` Nr. 3 f)): Der Code der Abschnitte besteht noch nicht; der Abgleich
  steht in deren Roadmap-Zeilen.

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

- **Was hat funktioniert:** Die drei Liefer-Punkte sind in der Verifikation bestätigt: Jede Kante der Sicht hat eine
  Spec-Stütze, die Festlegung zu `SPEC-454` Nr. 7 widerspricht weder `SPEC-462` Nr. 6 a) noch `SPEC-454` Nr. 4;
  `make architecture-check` und `make docs-check-host` melden 0 Befunde. Das Review (w2) fand die zweite Lesart von
  „die auf es wartet“ vor dem Bau des Codes, nicht erst an ihm.
- **Was ging anders als geplant:** Die Festlegung zu `SPEC-454` Nr. 7 stand zuerst nur als Pflichtfall in der Roadmap
  (Review F-1, MEDIUM); sie steht nun in der Spezifikation, mit dem Verbot für Backoff und `WAIT_FOR_TIMER`. Die
  Anlagepfade, `nextRunAt`, Lease und `expiresAt` kamen nach (F-2, F-4), die Latenz-Zusage entfiel (F-3). §3 des
  Plans blieb hinter dem Stand (V-1) und ist nachgeführt; der Kopf nennt `SPEC-454` Nr. 3 und `SPEC-462` Nr. 6
  weiter, weil die DoD sie zitiert und die Festlegung gegen sie gelesen ist, geändert sind sie nicht. Die
  Roadmap-Zeile von `wave-004-kern`
  nennt jetzt auch den positiven Fall (V-4).
- **Auslegung der DoD:** „Die Sequenz an `ARC-004` zeigt die Festlegung“ ist durch die Prosa unter dem Diagramm
  erfüllt; das Diagramm ist unverändert (V-2). „Doku-Update in `docs/user/`“ ist nicht anwendbar: Spezifikation und
  Sicht ändern kein Nutzerverhalten, die Nutzerdokumentation hat nichts nachzuziehen. Am Beleg des Gates: `make gates`
  lief im Closure-Arbeitsbaum grün.
- **Steering-Loop-Eintrag:** Geschärfte Regel, nicht verkörpert: Wer nach einem Review den Diff nachführt, führt Kopf
  (Bezug, Berührte Spec-Stellen) und §3 „Stand der Umsetzung“ im selben Zug nach und gleicht beide gegen die
  geänderten Stellen ab, bevor der Slice in die Verifikation geht. Die Klasse „Kopf des Plans hinter dem Diff“ tritt
  zum dritten Mal auf (`slice-076`, `slice-088`, hier V-1); sie hat nun drei Evidence-Dateien. Der Zähler ist nicht
  gesetzt, kein Eintrag in `state.md`. Benannte Spec-Lücke: keine; die Lücke aus dem Review von `slice-076` (F-2)
  ist durch `SPEC-454` Nr. 7 geschlossen.
- **Beobachtungs-Register (`../observations/`):** zwei Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-1) und `BEO-ALL/dod-sagt-ungebautes-zu` (V-2); je eine Datei
  `evidence/slice-093.md`.
- **Folge-Slices:** keiner. V-3 (INFO): Der Beleg am Code der Freigabe einer Re-Identifizierung
  (`REIDENTIFICATION_GRANT_TTL`, `SPEC-239` Nr. 3 f)) hat Träger `wave-005-iam`, benannt in deren Roadmap-Zeile; der
  `COMPLETED`-Zweig von `ProcessKernel.start` ist für gültige Definitionen unerreichbar (`SPEC-462` Nr. 3), `SPEC-124`
  „allein `RUNNING`“ stimmt für jede zulässige Eingabe; der Beleg am Code der Instanz ist der Fall in `wave-004-kern`.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Kein Treffer auf den Gegenstand dieses Slice (die Titel der offenen
Beobachtungen sind gesichtet).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
