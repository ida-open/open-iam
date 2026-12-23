# Slice slice-359: Aufwandsgrenze bei großen Änderungen ohne Vorteil messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet); die Messung geht dem Bau der
Organisationsbefehle voraus.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 5 (Ergebnis an der Grenze) · `SPEC-392` (`POLICY_CHANGE_CHECK_EFFORT`).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Gemessen ist, ab welcher Größe eine Änderung ohne Vorteil an `POLICY_CHANGE_CHECK_EFFORT` (`SPEC-392`, 100000)
mit `POLICY_LIMIT_EXCEEDED` endet, für die zwei Formen großer Reichweite am Objektpfad: das Löschen eines Objekts mit
vielen Relationen auf Wegen des Modells und eine Relation an einem Knoten, unter dem viele Objekte liegen. Die Messung
entscheidet, ob die Abweisung bei Beständen realistischer Größe eintritt.

Herkunft: `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` erreicht mit
[slice-321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) 3×. Das Risiko
stand in slice-001 und slice-036 und in slice-321 §6 (Code-Review F-8) und ist nie gemessen. Seit slice-321 geht beim
Löschen jede entfernte Relation in das Delta der Prüfung (`SPEC-440` Nr. 5 k)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung von `POLICY_CHANGE_CHECK_EFFORT` oder der Zählweise — eine Senkung oder Hebung der Grenze ist eine
  Festlegung des Architects in `SPEC-392` bzw. `SPEC-386` Nr. 5; dieser Slice liefert die Messung, auf der sie beruht.
  Verlangt die Messung eine Änderung, nennt §7 sie als Spec-Lücke mit Träger.
- Kein `POL-E2E-035` mit Organisationsbefehlen — die Organisationsbefehle entstehen in `wave-005-iam`, ihr Träger ist
  die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (Code-Review von slice-321, F-3).
- Keine Berechnung mit unbekannten Urhebern — ihre Suche über alle Identitäten misst
  [slice-620](slice-620-aufwand-der-suche-bei-unbekannten-urhebern-messen.md), auch die Zeit unter der Sperre.
- Keine Laufzeitmessung in Sekunden — die Grenze zählt Beziehungen und Ausdrucksknoten (`SPEC-386` Nr. 5), nicht Zeit;
  Laufzeit gehört zu `make skalierungsmessung`
  ([LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Löschen: Für ein Objekt mit `n` Relationen auf einem Weg des Modells, ohne Weg zum Handelnden, nennt §3 den
      gezählten Aufwand je `n` und das kleinste `n`, ab dem `delete` mit `POLICY_LIMIT_EXCEEDED` endet. Ein Fall in
      `make test` hält das Ergebnis knapp unter und knapp über diesem `n`: zulässig bzw. abgewiesen ohne Teilmutation,
      mit Audit `REJECTED` (`SPEC-386` Nr. 5).
- [ ] Relation an einem Knoten: Dasselbe für `createRelation` an einem Knoten mit `m` Objekten darunter, durch eine
      unbeteiligte Person.
- [ ] Ausgang in §7: Entweder liegt die Grenze über den Größen, die das Lastenheft und die Spezifikation für einen
      Mandanten nennen, dann ist die Beobachtung mit Begründung `gestrichen`; oder §7 nennt die Spec-Lücke mit Träger
      (Slice in `open/` mit Architect-Durchgang).
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` (`ObjectMutationCommandRightsTest` oder ein eigener Test) | update | Liefer-Punkte 1 und 2 |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

Die Messung legt der Implementer vor dem Code fest: wie der Aufwand je Änderung abgelesen wird (`MutationEffort` in
`ModelRightsChangeGuard`, ohne neue Schnittstelle im Hauptcode) und welche Größen `n` und `m` gemessen werden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Lauf oder ein Betreiber meldet `POLICY_LIMIT_EXCEEDED` für eine Änderung ohne
Vorteil, spätestens beim Start von `wave-005-iam`. Die Welle baut die Organisationsbefehle mit großer Reichweite.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Aufwand lässt sich ohne neue Schnittstelle im Hauptcode
  nicht ablesen; dann trägt ein vorgelagerter Slice die Schnittstelle mit Festlegung.
- `in-progress` → `open` (blockiert): Die Spezifikation legt nicht fest, was als geprüfte Beziehung zählt; dann
  entscheidet der Architect zuerst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Größen, an denen gemessen wird, haben im Lastenheft keine Zahl; dann misst der Slice bis zur Grenze, und §7
  nennt die fehlende Größe als Spec-Lücke mit Träger.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt in den Tests von
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (geplant, dieser Slice);
`BEO-ALL/messung-unter-fremdlast` (verkörpert) — gezählter Aufwand statt Zeit hängt nicht an der Last.

Alle berührten Sub-Areas GF.
