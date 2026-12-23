# Slice slice-628: Vermerk beenden und Beiträge ablösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 b), Nr. 9 a) (1) „Ablösen“ (ohne die Bedingung zu Zwischenwerten), (2),
(3), (5), Nr. 9 c) · `SPEC-402` Nr. 8 · `POL-E2E-058`, `POL-E2E-061` (h), (i), (j), `POL-E2E-047` (letzter Teil) —
gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein wegen eines Vorteils unbestimmter Wert wird wieder bestimmt, sobald Unbeteiligte die abgewiesenen
Stellen neu geschrieben haben. Wer eine Stelle zuletzt geändert hat, zählt dort allein.

**Vorsichtige Regel für Zwischenwerte:** Liest das Attribut ein anderes berechnetes Attribut, auch mittelbar,
entfernt dieser Slice keinen abgelösten Beitrag; alle zählen weiter mit. Wann er dort entfallen darf, baut
[slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md). So bleibt höchstens zu viel unbestimmt.

**Reihenfolge der Beiträge:** Ein Beitrag mit höherer `revision` löst den mit niedrigerer an derselben Stelle ab,
gleich in welcher Folge sie eintreffen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ablösen über berechnete Eingaben und kein Warten der Aufgabe des Vermerks —
  [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md).
- Kein Vermerk für ein unbestimmtes Ergebnis ohne bestehenden Vermerk und kein Wechsel des Modells —
  [slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md). Hier gilt nur: Ein unbestimmtes
  Ergebnis beendet keinen Vermerk.
- Keine Teilfälle mit Bestätigen (`POL-E2E-058` (d), (e)) —
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Keine Teilfälle mit Verwerfen und Wiederaufnehmen im Hauptcode (`POL-E2E-058` (k), (p)) —
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).
- Nicht das ganze Szenario `POL-E2E-047` — Kampagne und Austritt entstehen später,
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ablösen:** Der jüngere Beitrag löst den älteren derselben Stelle ab; ein gelöschtes Objekt löst seine Stellen
      ab. Entfernt wird allein durch eine Berechnung.
- [ ] **Ende:** Ein Vermerk endet nach der Tabelle in `SPEC-386` Nr. 9 a) (2) und (3): mit `baseline` oder wenn kein
      Beitrag `rejected` ist und die Prüfung besteht. Ein Vorteil setzt alle Beiträge auf `rejected`.
- [ ] **Nachweis:** `POL-E2E-058` ohne (d), (e), (k), (p) sowie `POL-E2E-061` (h), (i) und (j) bestehen. In
      `make e2e-embedded` werden B, D, E und F aus `POL-E2E-047` nach dem Neuschreiben bestimmt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRightCheck.kt` | update | Prüfung mit den nicht abgelösten Beiträgen, `rejected`, Ende |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt` | update | ablösen, entfernen, beenden |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt` | update | Ausgänge nach Nr. 9 a) (3) |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest.kt`, `RecalculationRightCheckUnknownTest.kt`), `blf/testing/blf-testing/src/test/` (`RecalculationBlockBaselineTest.kt`, `RecalculationBlockJobsTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen; die Szenarien laufen im Testkit |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `referenzanwendung/src/durchstich/` | update | Zellen S1 und D1, D2 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | Gleiche Stelle, höhere `revision` durch Unbeteiligten; durch denselben Urheber; niedrigere trifft später ein | älterer entfernt; älterer entfernt, neuer nennt ihn; jüngerer gilt | der zuletzt eingetroffene Beitrag gilt; nur ein anderer Urheber löst ab | U |
| A2 | Gleiche Stelle, gleiche `revision`, einer `rejected` | Urheber vereinigt, `rejected` bleibt | `rejected` geht verloren | U |
| A3 | Neuer Beitrag an einer Stelle mit `rejected` | neuer beginnt mit `rejected` falsch | `rejected` wird übernommen | U |
| A6 | Pseudonymisiertes Attribut S, K vergleicht es, U abgewiesen: C schreibt denselben Klartext; danach C einen anderen | Vermerk bleibt, Beitrag von U `rejected`, C mit `sameValue` daneben, U ohne Recht; beide abgelöst | der Beitrag von C löst den von U ab | U |
| A7 | Zwei Beiträge mit `sameValue` an einer Stelle, einer `rejected`; dazwischenliegende echte Änderung von V trifft später ein; gleiche `revision` mit einer echten | einer, höchste `revision`, Urheber vereinigt, `rejected` bleibt; V löst U ab, nicht den vereinigten; gilt als echte | je Schreiben ein weiterer Beitrag; `rejected` geht verloren; V löst alle ab | U |
| A4 | Objekt einer Stelle gelöscht; Ziel einer Relation gelöscht | abgelöst; nicht abgelöst | je eine: umgekehrt behandelt | U |
| A5 | Abgelöster Beitrag, bevor eine Berechnung lief; A liest ein berechnetes Attribut | bleibt am Vermerk; bleibt auch nach der Berechnung | Transaktion entfernt ihn; Entfernen trotz Zwischenwert | U |
| P1 | Urheber der Prüfung: Auftrag, gelesene Einträge, Beiträge aller Vermerke des Objekts ohne die abgelösten und entfernten | genau diese (`POL-E2E-058` (o)) | abgelöster Beitrag zählt in der Prüfung; Vermerk eines anderen Attributs fehlt | U |
| T1 | Kein Beitrag `rejected`, Prüfung besteht | Wert geschrieben, Vermerk entfernt | Ende allein mit `baseline` | U |
| T2 | Ein Beitrag `rejected`, Ergebnis für sich ohne Vorteil | zurückgehalten, Vermerk bleibt, `COMPLETED` mit Audit `REJECTED` | Ende trotz `rejected`; `rejected` durch bloßes Zurückhalten (a) | U |
| T3 | Vorteil | jeder Beitrag `rejected`, `COMPLETED` mit Audit | allein die Beiträge dieses Auftrags (b) | U |
| T4 | Vorteil, während ein abgelöster Beitrag noch am Vermerk steht | `rejected` unverändert | abgelöster Beitrag zählt als Feststellung | U |
| T5 | Grenze überschritten, Wiederholung besteht | `rejected` unverändert, Auftrag wiederholt, danach beendet (i) | Grenze setzt `rejected` | U |
| T6 | `baseline`, mit und ohne `rejected` | beendet | Ende allein ohne `rejected` | U |
| T7 | Ergebnis unbestimmt, Vermerk besteht, mit und ohne `rejected` | bleibt, `COMPLETED` ohne das Audit | unbestimmtes Ergebnis besteht und beendet ihn | U |
| T8 | Policy nicht erreichbar (`POL-E2E-061` (h)) | nichts geschrieben, Eintrag bleibt, Wiederholung prüft mit U | Auftrag endet | U |
| T9 | Ergebnis „nicht gesetzt“ | wie ein bestimmter Wert: endet nach T1 oder T6 | fehlender Wert gilt als unbestimmt | U |
| T10 | Berechnung ohne Änderung am Vermerk | weder Vermerk noch Urhebermenge geschrieben | `version` steigt bei jeder Berechnung | U |
| T11 | `unknown`: Stelle durch Unbeteiligten neu geschrieben (n); Urhebermenge danach | beendet; Urhebermenge behält `unknown` | `unknown` bleibt am Vermerk; Ende entfernt es aus der Urhebermenge | U |
| T12 | Weiterer Wert derselben Berechnung neben einem zurückgehaltenen | geprüft mit dem zurückgehaltenen als `UndeterminedValue` | Prüfung mit dem vorgesehenen Wert | U |
| Z1 | `POL-E2E-058` (a), (b), (c), (f), (g), (h), (i), (j), (l), (m), (n), (o), (q), (r), je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| Z2 | `POL-E2E-061` (i) und (j): Vermerk ohne `contributions` aus einem Vorteil und aus einem Verwerfen, der zweite ohne Identitätsverwaltung | wie dort | wie dort | U |
| S1 | Ende und gleichzeitiger neuer Beitrag, zwei Verbindungen | kein Beitrag geht verloren; Konflikt und neuer Versuch | Entfernen ohne Vergleich der `version` | I |
| D1 | B, D, E und F aus `POL-E2E-047`, alle Eingaben neu geschrieben | bestimmt, kein Vermerk; Urhebermenge behält `unknown` | wie T1 | D |
| D2 | `POL-E2E-058` (b) und (g) über Befehle und Worker | wie dort | wie Z1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Nr. 8 b): Urheber jedes Beitrags in den Vermerken ihrer Attribute, ohne die abgelösten und entfernten | P1 |
| (1) Ablösen: gleiche `revision` vereinigt, `rejected` bleibt; höhere löst ab, gleich in welcher Folge; beginnt mit `rejected` falsch | A1 bis A3 |
| (1) `sameValue` löst nicht ab, wird vereinigt und von einer echten Änderung abgelöst | A6, A7 |
| (1) gelöschtes Objekt löst ab, gelöschtes Ziel nicht | A4 |
| (1) Entfernen allein durch eine Berechnung; Bedingung der Zwischenwerte | A5; die genaue Bedingung: Ausnahme, [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| (2) Ende allein mit bestimmtem Ergebnis: `baseline` oder ohne `rejected` und bestanden | T1, T2, T6, T9 |
| (2) unbestimmtes Ergebnis beendet nicht; es legt einen Vermerk an | T7; anlegen: Ausnahme, [slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md) |
| (2) `rejected` hält, gleich ob rechterelevant und ob ein Modell aktiv ist | T2; Wechsel des Modells: Ausnahme, [slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md) |
| (2) zurückgehaltener Wert gilt für die übrigen als `UndeterminedValue` | T12 |
| (2) Vorteil setzt alle auf `rejected`; Grenze und abgelöster Beitrag nicht | T3, T4, T5 |
| (2) `unknown` prüft gegen jede Identität und entfällt mit dem Beitrag | T11; Prüfung gegen jede Identität: gebaut mit [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) |
| (2) Eine Berechnung ohne Änderung schreibt weder Vermerk noch Urhebermenge | T10 |
| (3) Zustand des Auftrags je Ausgang | T2, T3, T5, T7, T8; warten auf Zwischenwerte: Ausnahme, [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| (4) Vermerk des Verwerfens | Ausnahme: [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md); die Form ohne `rejected`: Z2 |
| (5) Bestand ohne Beiträge endet mit der nächsten Berechnung, die besteht | Z2 |
| Nr. 9 c): Rückweg über das Neuschreiben, auch ohne Identitätsverwaltung; Bestehen, Relation zu gelöschtem Ziel und Regel sind nicht neu zu schreiben | T1, A4, Z2; über berechnete Eingaben: [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function `POL-E2E-058` | Z1; (d), (e): [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md); (k), (p): [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| DoD Ablösen / Ende / Nachweis | A1 bis A7, S1 / P1, T1 bis T12 / Z1, Z2, D1, D2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) liegt in `done/`, und kein Slice in
`in-progress/` nennt in §3 `RecalculationRunner.kt` oder `RecalculationRightCheck.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) beginnt; dort läuft `POL-E2E-047` als
Ganzes.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ablösen und Ende gehen nicht in ein Review; dann zuerst das Ende (T1 bis T12) mit
  allen Beiträgen, danach das Ablösen.
- `in-progress` → `open` (blockiert): Eine Reihenfolge zweier Ausgänge ergibt nach dem Wortlaut zwei verschiedene
  Endzustände.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Beitrag zu wenig beendet einen Vermerk zu früh und gibt ein Recht. A5, P1 und T2 halten das — **Ausgang:** bei
  der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit, `blf-persistence-postgresql` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle P1).

Alle berührten Sub-Areas GF.
