# Slice slice-836: Nicht lesbare Zeile einer fälligen Einheit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Ausgang ist noch
festzulegen; `wave-004-kern` schließt ohne ihn.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-004` j) · `SPEC-124` · `SPEC-486` Nr. 1 b) und Nr. 5 f). Die Texte ändert der Architect
vor dem Start; der Slice baut sie.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich die gespeicherte Zeile eines fälligen Auftrags oder einer fälligen Prozessinstanz nicht lesen, hält
sie die übrigen fälligen Einheiten ihres Mandanten nicht auf, und der Betreiber erfährt, welche Zeile es ist.

**Heutiges Verhalten:** Eine nicht lesbare Zeile ist ein Scheitern des Mandanten (`SPEC-124`). Jeder Aufruf trifft
wieder auf sie; spätere fällige Einheiten laufen nicht, auch keine, die etwas entziehen soll. `SPEC-004` j) verlangt für
Aufträge, dass keiner einen später fälligen aufhält.

**Warum ein eigener Slice:** `SPEC-486` Nr. 5 f) beendet eine Einheit nur, wenn ihre `leaseVersion` und ihr Zustand
unverändert sind. Beide fehlen, wenn die Zeile nicht lesbar ist. Der Ausgang von
[slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md) passt deshalb nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ausnahmen nach dem Lesen der Zeile — slice-833 und slice-837.
- Ein Ausfall der Datenhaltung — er trifft nicht eine Zeile und bleibt ein Scheitern des Mandanten.
- Das Reparieren der Zeile — dafür ist der Betreiber zuständig.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übrige Einheiten:** Neuberechnung und Prozessschritt bearbeiten die lesbaren fälligen Einheiten neben einer
      nicht lesbaren (NZ-1, NZ-2).
- [ ] **Sichtbarkeit:** Die nicht lesbare Zeile ist gemeldet, ohne ihren Inhalt zu nennen (NZ-3).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | update, vor dem Start | Ausgang der nicht lesbaren Zeile |
| `blf/core/blf-engine/src/main/` (`RecalculationRunner.kt`), `blf/core/blf-process/src/main/` (`ProcessKernel.kt`, `ProcessClaimPlanner.kt`) | update | Auswahl der fälligen Einheiten |
| `blf/ports/blf-api/src/main/` (`Persistence.kt`), Speicher in `blf-persistence-postgresql` und Testkit | update, wenn nötig | Lesen der fälligen Einheiten, falls der Port die nicht lesbare nennen muss |
| Testquellen der genannten Module, `blf-testing` | create, update | NZ-1 bis NZ-4 |
| `docs/user/auftraege-und-warteschlangen.md` | update | Erkennen und Beheben |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

**Vorab zu klären** (Architect): Welchen Ausgang die Zeile bekommt, woran er gebunden ist, ob andere Arbeiten mit
Einheiten je Zeile dieselbe Regel brauchen und was mit einem Entzug geschieht, den die Zeile selbst trägt.

**Zellen** (vorläufig, endgültig nach der Spezifikation):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| NZ-1 | drei fällige Aufträge, die Zeile des ersten ist nicht lesbar | die zwei übrigen im selben Aufruf bearbeitet | Lesefehler beendet die Gruppe | Unit, Integration |
| NZ-2 | wie NZ-1 mit Prozessinstanzen, eine übrige mit `END_ASSIGNMENT` | wie NZ-1, die Zuweisung endet genau einmal | wie NZ-1 | Unit, Integration |
| NZ-3 | NZ-1 und NZ-2 über mehrere Läufe | jede nicht lesbare Zeile gemeldet, ohne Inhalt, in begrenzter Zahl | Zeile still übergangen | Unit |
| NZ-4 | Gegenfall: `TransactionFailed` beim Lesen | Mandant gescheitert wie im Bestand | Ausfall wie eine nicht lesbare Zeile behandelt | Unit |

**Satztabelle:** Sie entsteht mit den Texten des Architects vor `next` → `in-progress`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist noch nicht freigegeben; der Nutzer gibt ihn frei.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md) liegt in `done/`; er baut die
  Prüfung auf demselben Übernahmeweg. Ihm gehen slice-833 und slice-774 voraus.
- Der Architect hat den Ausgang festgelegt; die Sätze liegen gegengelesen auf `main`, und §3 trägt Zellen und
  Satztabelle danach.
- `wave-014-nachtraege-am-kern` ist eröffnet.
- Kein anderer laufender Slice ändert `RecalculationRunner.kt` oder `ProcessKernel.kt`.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Der Port der Speicher braucht eine neue Operation; dann geht sie mit ihrem Vertragsfall
  voraus.
- `in-progress` → `open`: Eine Zeile lässt sich nicht übergehen, ohne dass ein Entzug verloren geht; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine übergangene Zeile trägt selbst einen Entzug, der dann ausbleibt. Der Architect legt den Ausgang fest, NZ-3 macht
  sie sichtbar. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-engine`, `blf-process`, gegebenenfalls Port und Speicher, und eine Seite der Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
