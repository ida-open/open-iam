# Slice slice-217: Person je Zuordnung in der Fixture der Rückführung: dieselbe Person und `IDENTITY_CONTEXT_MISMATCH`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-348` Nr. 5 · `SPEC-346` Nr. 3 b) · `SPEC-239` Nr. 3 c) · `SPEC-348` Nr. 2 und Nr. 4 ·
`SPEC-346` Nr. 3 e) und f) · `SPEC-350` · `SPEC-428` Nr. 2 a) · `SPEC-443` Nr. 5

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-217

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-5), Review- und Verifikationsbericht von `slice-167`
**Herkunft:** (F-1).

**Ziel:** Die Fixture von `ReidentificationScenarios` ordnet einem Principal eine Zuordnung zu (`assign`), keine
Person. Zwei Fälle, die die Spezifikation schon festlegt, sind deshalb nicht ausdrückbar: die Freigabe durch einen
zweiten Principal derselben Person bei eingebundener Identitätsverwaltung (`SPEC-348` Nr. 5:
`REIDENTIFICATION_DENIED`) und `IDENTITY_CONTEXT_MISMATCH` (`SPEC-346` Nr. 3 b)). `assign` bekommt die Person, die
Szenarien und je eine Verletzung folgen. Die Spezifikation entscheidet; es fehlt die Fixture.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Fall Selbst-`REJECT` durch den Anfordernden — die Spezifikation ist dort offen (`G-167-3`), Träger ist
  `slice-216`; hier steht allein die Fixture mit Person.
- Die Umsetzung der Fixture-Mittel im Kern (`bindIdentityManagement`, `assign` mit Person) — `slice-168` setzt sie
  gegen den Kern um; liegt `slice-168` vor diesem Slice, zieht dieser Slice die Person dort nach (DoD).
- Ereignisse und Audit (`IDENTITY_CONTEXT_REJECTED`) — am Port nicht sichtbar, `slice-168`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `assign` der Fixture von `ReidentificationScenarios` trägt eine Person; zwei Principals derselben Person und
      einer anderer Personen sind herstellbar.
- [x] Ein Szenario zu `SPEC-348` Nr. 5 (zwei Principals einer Person: `REIDENTIFICATION_DENIED`, zwei Personen:
      gelingt) und eines zu `IDENTITY_CONTEXT_MISMATCH` (`SPEC-346` Nr. 3 b)), je rot gegen ein Double mit Verletzung;
      Teil-Vermerk von `PSEUDO-E2E-006.15` nachgezogen.
- [x] Setzt `slice-168` die Fixture im Kern schon um, zieht dieser Slice die Person dort nach; sonst nennt `slice-168`
      sie in seiner Fixture-Pflicht (eine Zeile dort).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Der Review (MEDIUM F-1) prüfte den Stand vor der Nacharbeit; die Nacharbeit (`d6a1f741`, `bb8390b7`, `7c82f81f`)
      hatte keinen zweiten Review-Lauf, die Verifikation las und fuhr sie (§7); kein `-r2` (Entscheid des Leads,
      2026-12-04).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api` `ErrorCode`, `ErrorCodeTest` | update | der Code `IDENTITY_CONTEXT_MISMATCH` (Spezifikation: Fehlercodes der Zuordnung) fehlt in der Menge; ohne ihn lässt sich der Fall nicht ausdrücken; am Ende der Menge, in der Aufzählung „deklariert, ohne Umsetzung“ im Kopf |
| `blf/testing/blf-testing/src/main` `ReidentificationFixture` | update | `assign` nimmt zusätzlich die Identität der Zuordnung (`AssignedIdentity`: Kennung und Person); Vorgabe ist die eigene je Principal, die bestehenden Aufrufe bleiben gleich |
| `blf/testing/blf-testing/src/main` `AssignedIdentity` | neu | Kennung und Person einer Identität; eine `PERSON` ist ihre eigene Person, eine Dienstidentität die ihres Verantwortlichen (`SPEC-348` Nr. 5) |
| `blf/testing/blf-testing/src/main` `ReidentificationPersonScenarios` | neu | `PSEUDO-E2E-006.19` (dieselbe Person) und `.20` (`IDENTITY_CONTEXT_MISMATCH`); `ReidentificationScenarios` (499 Zeilen) hängt die Liste an, `ReidentificationCodeScenarios` nimmt beide aus dem Teil-Vermerk von `006.15` |
| `blf/testing/blf-testing/src/test` `MemoryReidentification` | update | Identität je Zuordnung (Verweis auf `ReidentificationPeople`), Stand des Handelnden, Vergleich der Personen bei `decide`, Auflösung der genannten Identität vor jeder Operation; 542 Zeilen, wächst um die Verdrahtung |
| `blf/testing/blf-testing/src/test` `ReidentificationPeople` | neu | Zuordnungen, Personen, Auflösung nach `SPEC-346` Nr. 3 b) und f), Vergleich nach `SPEC-348` Nr. 5 — mit den Einbauten |
| `blf/testing/blf-testing/src/test` `ReidentificationPersonDefect` | neu | die Verletzungen dazu; `PseudonymDefect` (597 Zeilen) bleibt unverändert |
| `blf/testing/blf-testing/src/test` `PseudonymContracts`, `PseudonymViolationTest` | update | `006.19` und `.20` in der Liste der Fälle; je Verletzung ein Eintrag; ein Lauf für Verletzungen des neuen Katalogs |
| `docs/plan/planning/open/slice-168-*.md` | update (ein Satz) | Fixture-Pflicht: `assign` mit Identität und Person, genannte Identität im Sicherheitskontext |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

`PseudonymDefect` hat 597 Zeilen, die Klassengrenze ist 600: Die neuen Einbauten stehen in
`ReidentificationPersonDefect`, nichts in `PseudonymDefect` ändert sich. `PseudonymViolationTest` (342 Zeilen)
nimmt eine zweite Liste auf.

**Gemessen vor dem Code (Bestand auf `main`):** `assign(principal, assignment)` kennt keine Identität; `ActorRecord`
(`blf-api`) trägt `identityId` und `personId` als UUID, `SecurityContext.identityId` ist Text. Das Double führt
`actor(context)` ohne beide Felder und kennt kein `IDENTITY_CONTEXT_MISMATCH`; die Menge `ErrorCode` in `blf-api`
trägt den Code nicht (die Spezifikation führt ihn), `ErrorCodeTest` prüft die Mengen der Codes je Abschnitt.
`006.15` trägt beides als Teil-Vermerk.
Kein anderer Implementierer von `ReidentificationFixture` liegt im Repo; `slice-168` nennt die Person schon im Ziel.

**Spezifikation, Wortlaut (nicht der Plan):** Zwei Handelnde sind dieselbe Person, wenn sie derselbe Principal sind oder
sich ihre Personen überschneiden; die Personen eines `ActorRecord` `r` sind `r.personId`, die heutige Person von
`r.identityId` und die heutige Person der heute dem Principal von `r` zugeordneten Identität (`SPEC-348` Nr. 5). Die
Prüfreihenfolge der Freigabe ist Berechtigung, Zustand und Frist, Bedingung, Vier-Augen-Regel (`SPEC-239` Nr. 3 c)).
Die Identität wird vor der Berechtigung bestimmt, ein genannter Identitätswert, der nicht der der Zeile ist, auch bei
einem Principal ohne Zeile und bei nicht eingebundener Identitätsverwaltung, ist `IDENTITY_CONTEXT_MISMATCH`, ohne
weitere Wirkung (`SPEC-346` Nr. 3 b), e), f)); ein Fehler zeichnet keine `commandId` auf (`SPEC-443` Nr. 5);
`NOT_INITIALIZED` ist die erste Prüfung (`SPEC-428` Nr. 2 a)).

**Aufbau, Schritt für Schritt (Zustand nach jedem Schritt):** Eine Identität hat genau eine Person; wer `assign` mit
der Kennung einer bekannten Identität und einer anderen Person ruft, wechselt die Verantwortliche dieser Dienstidentität
(für alle ihre Principals). Eine `PERSON` mit anderer Person als sie selbst ist kein Aufbau — die Fixture weist ihn ab.
Der Anfordernde hält beim Anfordern `identityId` und `personId` seiner Zuordnung fest (`SPEC-348` Nr. 4); die Person
des Freigebenden gilt zum Zeitpunkt der Freigabe.

| Zusage | Stelle | Fall | Einbau, der ihn rot färbt (`ReidentificationPersonDefect`) |
|---|---|---|---|
| Freigabe durch einen Principal derselben Person: `REIDENTIFICATION_DENIED`, Freigabe bleibt `REQUESTED`; ein dritter Principal einer anderen Person gibt sie danach frei | `SPEC-239` Nr. 3 c), `SPEC-348` Nr. 5 | `006.19`: zwei Principals derselben `PERSON`-Identität | `PERSON_UNCHECKED` (nur gleicher Principal) |
| dieselbe Person über zwei Identitäten (Dienstidentität und ihr Verantwortlicher) | `SPEC-348` Nr. 5 | `006.19`: Anfordernder auf Dienstidentität, Freigebender auf der `PERSON` | `PERSON_BY_IDENTITY` (vergleicht Identitätskennungen) |
| Person beim Anfordern festgehalten, heutige Person der festgehaltenen Identität, heutige Person der heutigen Zuordnung: je eigener Weg | `SPEC-348` Nr. 5 | `006.19`: ein Anfordernder, dessen Dienstidentität die Verantwortliche wechselt und der danach umzieht; drei Freigebende je einer Person, ein vierter einer anderen | `PERSON_NOT_RECORDED`, `PERSON_NO_IDENTITY_TODAY`, `PERSON_NO_PRINCIPAL_TODAY` |
| andere Person gelingt, auch bei Dienstidentität mit anderem Verantwortlichen | `SPEC-348` Nr. 5 | `006.19`: Anfordernder auf anderer `PERSON`; auf Dienstidentität mit anderem Verantwortlichen | `PERSON_ANY_ASSIGNED_DENIED` |
| Code der Abweisung, Reihenfolge Bedingung vor Vier-Augen | `SPEC-239` Nr. 3 c) | `006.19`: Freigebender mit nicht aktiver Identität derselben Person: `ACCESS_DENIED` | `PERSON_WRONG_CODE`, `PERSON_BEFORE_CONDITION` |
| Stand des Handelnden trägt Identität und Person | `SPEC-348` Nr. 4 | `006.19`: `requestedBy` und `approvedBy` nach `read` | `ACTOR_RECORD_PLAIN`, `ACTOR_PERSON_IS_IDENTITY` |
| genannte Identität ungleich der zugeordneten: `IDENTITY_CONTEXT_MISMATCH` an `request`, `read`, `decide`, `execute`; auch bei Principal ohne Zeile, nicht eingebundener Verwaltung und bei einer Identität derselben Person | `SPEC-346` Nr. 3 b), f) | `006.20` | `MISMATCH_UNCHECKED`, `_REQUEST_`, `_READ_`, `_DECIDE_`, `_EXECUTE_UNCHECKED`, `_UNBOUND_ACCEPTED`, `_NO_ROW_ACCEPTED`, `_BY_PERSON`, `_WRONG_CODE` |
| genannte gleich zugeordnete Identität und keine genannte gelingen | `SPEC-346` Nr. 3 d) | `006.20` | `MISMATCH_REJECTS_ASSIGNED` |
| vor der Berechtigung, nach `NOT_INITIALIZED` | `SPEC-346` Nr. 3, `SPEC-428` Nr. 2 a) | `006.20`: Principal ohne Berechtigung und ohne Zeile; nicht bereit | `MISMATCH_AFTER_PERMISSION`, `MISMATCH_BEFORE_READY` |
| ohne weitere Wirkung (Freigabe bleibt, Ausführung bleibt möglich, `commandId` nicht aufgezeichnet) | `SPEC-346` Nr. 3 e), `SPEC-443` Nr. 5 | `006.20` | `MISMATCH_DECIDE_APPLIES`, `MISMATCH_EXECUTE_USES`, `MISMATCH_REQUEST_RECORDED` |

**Benannt statt gebaut (die DoD sagt es nicht zu).** Je Punkt: Lücke der Spezifikation (Architect) oder Aufbau nicht
herstellbar; jeder hat einen Träger:

- **G-217-1, Lesart (Architect), Träger** (Punkt 5)
  [`slice-216`](../in-progress/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md)
  **:** Die Rangfolge von `SPEC-346` Nr. 3 b) gegen c) und d):
  nennt der Kontext eine fremde Identität und trägt die Zeile eine nicht geführte oder nicht aktive, folgt aus der
  Listenfolge `IDENTITY_CONTEXT_MISMATCH`, die Spezifikation sagt es nicht ausdrücklich. Kein Fall. Vorschlagstext für
  `SPEC-346` Nr. 3: „Die Schritte a) bis d) gelten in dieser Reihenfolge; ein Kontext, der eine fremde Identität nennt,
  endet nach b) mit `IDENTITY_CONTEXT_MISMATCH`, auch wenn die Identität der Zeile nach c) oder d) abzuweisen wäre.“
  Der Entscheid steht in `slice-216`, der Fall folgt ihm dort; im Teil-Vermerk von `006.20` steht der Punkt.
- **G-217-2, Aufbau nicht herstellbar, Träger** (Teil-Vermerk in `006.19`)
  [`slice-168`](../open/slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md)**:** Ohne eingebundene
  Identitätsverwaltung gibt es weder Zuordnung noch Person (`SPEC-346` Nr. 3 f)); dass die Person dort nicht zählt,
  lässt sich am Port nicht herstellen (kein Principal einer Person ohne Zuordnung);
  `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`. Der Prüfauftrag steht in der DoD von `slice-168` (Zeile zu
  `assign`), nicht nur in dessen §1.
- **G-217-3, Fall fehlt, Träger** (`slice-216`, Punkt 7)
  [`slice-216`](../in-progress/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md)
  Dass `requestedBy` und `approvedBy` ohne eingebundene Identitätsverwaltung nur Aussteller und `principalId` tragen
  (`SPEC-239` Nr. 3 c) letzter Satz, `SPEC-348` Nr. 4), hält das Double, aber weder Fall noch Verletzung prüfen es:
  Die Mutation, die den Stand auch ohne Einbindung mit Identität und Person füllt, blieb in der Verifikation grün
  (V-F-1). Die Spezifikation ist eindeutig, der Aufbau am Port herstellbar; es ist keine Lücke der Spezifikation.
  `BEO-ALL/randwert-ohne-fall`.
- **G-217-4, Double lockerer als die Spezifikation, Träger** (`slice-216`, Punkt 8): Im Verwaltungskontext (ohne
  `tenantId`) nimmt das Double eine genannte Identität an, `SPEC-346` Nr. 3 e) nennt dort `IDENTITY_CONTEXT_MISMATCH`
  (V-F-4). Lockerer, nicht enger: kein Orakel verlangt etwas, das die Spezifikation nicht sagt; es fehlt der Fall.
- **Selbst-`REJECT`, auch durch dieselbe Person:** liegt bei
  [`slice-216`](../in-progress/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md)
  (`G-167-3`, Punkt 6); das Double wendet den Vergleich
  der Personen wie den der Principals auf `APPROVE` und `REJECT` an (strenger als `SPEC-484` Nr. 1), kein Fall prüft
  `REJECT` durch dieselbe Person. Vorschlag für `slice-216`: entscheidet der Architect `REJECT` frei, fällt der
  Vergleich der Personen im Double auf `APPROVE`.
- Ereignisse und Audit (`IDENTITY_CONTEXT_REJECTED`, `REIDENTIFICATION` mit `REJECTED`): am Port nicht sichtbar,
  `slice-168`.
- `MISMATCH` bei der Wiederholung einer `commandId` (`SPEC-443` Nr. 4, erster Schritt) und mit Aussteller eines anderen
  Mandanten: Fälle der Wiederholung gehören zu `006.18` und `slice-219`; hier steht allein der erste Aufruf.

**Kopplungen der Verletzungen (Begründung der Mengen):** `PERSON_ANY_ASSIGNED_DENIED` färbt auch `006.20`, weil dort
Anfordernder und Freigebender je eine Zuordnung tragen und die Freigabe gelingen muss. `REID_IDENTITY_CHECKED_UNBOUND`
färbt 18 von 20 Szenarien, weil jedes ohne Zuordnung freigibt, auch `006.20` im Teil ohne Einbindung; die Menge wächst
mit jedem Szenario, das so freigibt (Hinweis `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`).
`REID_REQUEST_READY_UNCHECKED`, `_READ_`, `_DECIDE_` und `_EXECUTE_READY_UNCHECKED` färben `006.20`, weil es vor `READY`
an jeder Operation eine fremde Identität nennt und `NOT_INITIALIZED` erwartet; Reihenfolge vor der Berechtigung und vor
`READY` hat je Operation eine Verletzung (`MISMATCH_READ_`/`_EXECUTE_`…).
`MemoryReidentification.kt` hat 585 von 600 Zeilen; die nächste Verletzungsreihe (`slice-168`, `slice-216`) schneidet
vorher, nicht danach.

**Gelesen wurden (nicht geändert):** `SPEC-239` Nr. 3, `SPEC-300` Nr. 3, `SPEC-346` Nr. 1 und Nr. 3, `SPEC-348` Nr. 1
bis 8, `SPEC-382` Nr. 2, `SPEC-428` Nr. 2, `SPEC-443` Nr. 1 bis 5, `SPEC-484` Nr. 1. Der Diff ändert keine Stelle der
Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-167` liegt in `done/`, kein Slice, der dieselben Dateien in `blf-testing`
**Start** (`next` → `in-progress`): ändert, liegt in `in-progress/`, und `slice-168` ist entweder noch nicht begonnen
**Start** (`next` → `in-progress`): (dann nennt er die Person in seiner Fixture-Pflicht) oder liegt in `done/` (dann
**Start** (`next` → `in-progress`): zieht dieser Slice die Umsetzung im Kern nach). Die Spezifikation ist nicht zu
**Start** (`next` → `in-progress`): ändern.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Schnitt von `PseudonymDefect` verlangt mehr als eine
  Datei; er wandert in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-348` Nr. 5 oder `SPEC-346` Nr. 3 ändert sich vor dem Start.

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

- `PseudonymDefect` überschreitet 600 Zeilen und `make solid-check` bricht; der Schnitt der Datei geht dem Einbau
  voraus — **Ausgang:** entfallen; die Einbauten stehen in `ReidentificationPersonDefect`, `PseudonymDefect` bleibt
  bei 597 Zeilen, `make solid-check` meldet 0 Befunde.
- Der Kern (`slice-168`) kennt die Person nicht und die Szenarien laufen dort rot — **Ausgang:** weiter offen;
  Träger [`slice-168`](../open/slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md): Fixture-Pflicht
  in §1 und DoD (`assign` mit `AssignedIdentity`, Wechsel der Person einer Dienstidentität, genannte Identität im
  Sicherheitskontext). Kein Kern liegt vor, kein Szenario läuft dort rot.
- Die Nacharbeit zum MEDIUM des Reviews hat keinen zweiten Review-Lauf — **Ausgang:** eingetreten; der Planner
  verzichtet auf einen Lauf `-r2` (Entscheid des Leads), Begründung in §7; die Verifikation las die Nacharbeit
  Zeile für Zeile und fuhr sechs Mutationen.
- `MemoryReidentification.kt` hat 585 von 600 Zeilen; `slice-168` und `slice-216` ändern denselben Double —
  **Ausgang:** weiter offen; Träger `slice-168` und
  [`slice-216`](../in-progress/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md):
  Der Schnitt der Datei geht dem Einbau der nächsten Verletzungsreihe voraus (§3).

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Der Review fand kein HIGH, ein MEDIUM (F-1, Träger fehlen), zwei LOW und drei INFO, die Verifikation kein HIGH, kein
  MEDIUM, ein LOW (V-F-1) und vier INFO (V-F-2 bis V-F-5); von sechs Mutationen der Verifikation färbten fünf die
  erwarteten Fälle rot, eine überlebte (V-F-1), und die Erwartungsmengen von sechs Verletzungen stimmten von Hand
  nachgerechnet. Der Schnitt von `PseudonymDefect` hielt: Die Einbauten stehen in `ReidentificationPersonDefect`, die
  Datei bleibt bei 597 Zeilen. Beleg: Merge mit `origin/main` (`9b09a973`, Stand von `main` zur Zeit des Laufs, Merge
  `81a15906`, ohne Konflikt, 50 Dateien; der Zweig lag 32 Commits dahinter); `make gates` Exit 0 auf `4e6f5dae`
  (`contract-test`: 470 Fälle `PASS`, 0 `FAIL`, davon `blf-testing` 355 und `open-iam-testing` 115; `solid-check`: 0
  Befunde; `stempel-probe`: 45 Fälle, 0 anders als erwartet; Stempel des Laufs im Commit `5199954d`); `make
  docs-check-host` grün; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf
  `5199954d`, weil mit `origin/main` Code hereinkam; die Closure ändert danach allein Markdown unter `docs/`. Der
  Beleg gilt für den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Die Träger der Lücken `G-217-1` und `G-217-2` und des Vergleichs der Personen bei
  `REJECT` standen als Satz im Plan, nicht in `slice-216` und `slice-168` (Review F-1, MEDIUM); die Nacharbeit schrieb
  sie dort ein, die Verifikation fand den Kopf von `slice-216` ("vier Lücken", Spec-Stellen ohne `SPEC-346` und
  `SPEC-348`, DoD mit Verweis auf das Double von `slice-217`) und den Prüfauftrag aus `G-217-2` ohne DoD-Zeile noch
  nicht nachgezogen (V-F-2, V-F-3); die Closure zog beides nach. Zwei weitere Funde der Verifikation tragen jetzt je
  einen Punkt in `slice-216` (genannt in §3 dieses Plans unter "Benannt statt gebaut"): `G-217-3` (V-F-1, Stand des
  Handelnden ohne Einbindung hat keinen Fall; Mutation m4 überlebte) und `G-217-4` (V-F-4, das Double nimmt im
  Verwaltungskontext eine genannte Identität an, lockerer als `SPEC-346` Nr. 3 e)). Der Teil-Vermerk von `006.19` im
  Code nennt `G-217-3` noch nicht; er zieht beim Fall nach (`slice-216`), die Closure ändert keinen Code. **Nacharbeit
  ohne zweiten Review-Lauf:** Der Planner verzichtet auf einen Lauf `-r2` (Entscheid des Leads, 2026-12-04) — die
  Nacharbeit (`d6a1f741`, `bb8390b7`, `7c82f81f`) ist klein, die Verifikation las sie Zeile für Zeile und fuhr sechs
  Mutationen; eine Lücke, die ein zweiter Review-Lauf fände, ist damit nicht ausgeschlossen, und die Review-Zeile der
  DoD nennt es. Berichte: [Review](../../../reviews/2026-12-04-slice-217-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-217-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Ein Befund oder eine
  Lücke, die ein Plan "im Plan von `slice-NNN`" oder als Vorschlag benennt, steht als Datei-Text im tragenden Slice
  von `open/`, und zwar im Kopf (Berührte Spec-Stellen, Ziel), im Trigger und in einer DoD-Zeile, die ein Abschluss
  abnehmen kann — ein Absatz allein in §1 trägt nicht. Zweitens: Das Orakel eines Falls ist der Wortlaut der
  Spezifikation, nicht eine Lesart; wo das Double strenger oder lockerer ist (`REJECT` durch dieselbe Person,
  Verwaltungskontext), steht es im Vermerk des Falls, nicht nur im KDoc. Drittens: Eine Verletzung, die einen zweiten
  Fall färbt, trägt die Begründung der Kopplung im Plan und an der Zeile. Benannte Spec-Lücken: `G-217-1` (Rangfolge
  von `SPEC-346` Nr. 3 b) gegen c) und d)) und der Selbst-`REJECT` durch dieselbe Person, Träger `slice-216` Punkte 5
  und 6. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-217.md` in
  `BEO-ALL/spec-luecke-ohne-traeger` (Review F-1), `BEO-ALL/uebergebener-befund-ohne-traeger` (V-F-2, V-F-3),
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-F-2), `BEO-ALL/tragende-stelle-ohne-fall` (V-F-1),
  `BEO-ALL/randwert-ohne-fall` (Review F-3, V-F-4), `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (Review F-2) und
  `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (Review F-1, Nacharbeit); keine neue Beobachtung. Nicht angefallen:
  `BEO-ALL/plan-tabelle-neben-dem-code` (die Tabelle von §3 stimmte mit dem Diff überein),
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (keine Zeile über 120 Zeichen),
  `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (`G-217-2` bereits in §3 zitiert, kein neues Auftreten).
- **Folge-Slices:** Keiner angelegt. Die Träger liegen in `open/`:
  [`slice-216`](../in-progress/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md)
  (Punkte 5 bis 8: `G-217-1`, Selbst-`REJECT` durch dieselbe Person, `G-217-3`, `G-217-4`) und
  [`slice-168`](../open/slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) (Fixture-Pflicht mit
  Person, Prüfauftrag `G-217-2` in der DoD). Beide Köpfe, Ziele, Trigger und DoD sind nachgezogen; kein Slice ist
  verschoben.
- **Risiken aus §6:** je ein Ausgang, siehe dort (entfallen · weiter offen mit Träger `slice-168` · eingetreten ·
  weiter offen mit Träger `slice-168` und `slice-216`).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
**Vorgelagert — offene Beobachtungen sichten:** jede Lücke trägt diesen Slice als Datei;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): der Befund
**Vorgelagert — offene Beobachtungen sichten:** steht hier, nicht als „Vorschlag“;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
**Vorgelagert — offene Beobachtungen sichten:** bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
