# Slice slice-622: Unbestimmtes Ergebnis und Modellwechsel am Vermerk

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

**Berührte Spec-Stellen:** `SPEC-386` Nr. 1, Nr. 9 a) (2) und (3) · `SPEC-004` j) · `SPEC-340` Nr. 5 c) und Nr. 7 ·
`POL-E2E-061` (c), (f), `POL-E2E-063` (a), (b), (c), (f) — gelesen, nicht geändert.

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

**Ziel:** Ein abgewiesener Wert bleibt unbestimmt, auch wenn das aktive Modell das Attribut zwischendurch nicht
liest. Und ein unbestimmtes Ergebnis merkt sich, wer daran beteiligt war.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Eine Person erhält ein Recht aus einem Wert, den die Prüfung
abgewiesen hat, weil ein Modellwechsel hin und zurück ihn ungeprüft ins Objekt bringt.

**Ablauf auf `main`:** Liest das aktive Modell X nicht, öffnet `RecalculationRunner.completeHeld` keine Prüfung, und
`writeWithoutGuard` schreibt X trotz Vermerk, sobald die Berechnung auch einen anderen Wert ändert. Kehrt das frühere
Modell zurück, ergibt jede Berechnung denselben Wert und prüft nichts mehr. Die Schritte bis zum Schreiben belegt
eine Probe der Verifikation von
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) (V-4),
der letzte ist am Code gelesen.

**Zweiter Gegenstand, dieselbe Stelle:** Ist ein Ergebnis unbestimmt, etwa wegen einer unbestimmten Eingabe oder
ruhender Beziehungen, entsteht heute kein Vermerk, und der Auftrag endet. Die Urheber gehen verloren; der nächste
bestimmte Wert wird ohne sie geprüft.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ablösen und kein neues Ende — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md).
- Keine Prüfung gespeicherter Werte beim Aktivieren eines Modells — die Aktivierung hat eigene Regeln (`SPEC-384` Nr.
  5); `POL-E2E-063` (f) hält das fest.
- Keine Teilfälle, in denen ein Auftrag verworfen wird (`POL-E2E-061` (a), (b), (d), (e), `POL-E2E-063` (e)) —
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md). Die Regeln dahinter
  belegen hier U1 bis U4 mit anders entstandenen unbestimmten Eingaben.
- Keine Teilfälle mit Bestätigen (`POL-E2E-061` (g), `POL-E2E-063` (d)) —
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Halten:** Ist ein Beitrag `rejected`, schreibt keine Berechnung den Wert, gleich ob das aktive Modell das
      Attribut liest und ob eines aktiv ist. Ohne `rejected` endet der Vermerk auch dann mit dem nächsten bestimmten
      Ergebnis.
- [ ] **Unbestimmtes Ergebnis:** Es legt einen Vermerk mit dem letzten bestimmten Wert als `baseline` an oder ergänzt
      den bestehenden, ohne `rejected` zu setzen.
- [ ] **Nachweis:** `POL-E2E-061` (c), (f) und `POL-E2E-063` (a), (b), (c), (f) bestehen, (a) auch in
      `make e2e-embedded`.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt`, `RecalculationRightCheck.kt` | update | ein Weg für Attribute mit Vermerk, mit und ohne Prüfung; Vermerk bei unbestimmtem Ergebnis |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPreparation.kt` | update (bedingt) | Grund des unbestimmten Ergebnisses weitergeben |
| `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/` (`RecalculationBlockBaselineTest.kt`, `ModelRecalculationTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen, Wechsel des Modells im Aufbau |
| `referenzanwendung/src/durchstich/` | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | Ablauf aus §1 auf dem Stand vor der Änderung, vor dem ersten Umbau | §7 nennt Commit und ob U das Recht hat | —: Befund, kein Gate | U |
| H1 | Vermerk mit `rejected`; Modell liest A nicht; kein Modell aktiv; eigene Umsetzung der Policy | Wert unbestimmt, Vermerk unverändert, `COMPLETED` mit Audit `REJECTED` | halten allein bei rechterelevantem Attribut, je Fall eine | U |
| H2 | wie H1, dieselbe Berechnung ändert ein nicht rechterelevantes N; ein rechterelevantes Z | N bzw. Z geschrieben, A unbestimmt | ein gehaltenes Attribut verwirft jeden Wert; A nur auf einem der beiden Wege gehalten | U |
| H3 | wie H1, Vermerk ohne `rejected`; mit `rejected`, alle Stellen neu geschrieben; mit `baseline` | bestimmt, Vermerk entfernt, dreimal | Ende nur unter einem Modell, das das Attribut liest | U |
| H4 | Attribut ist nicht rechterelevant, aber Eingabe nach `SPEC-404` Nr. 1 | Vorteil wird geprüft | jedes nicht rechterelevante Attribut besteht | U |
| H5 | Vermerk in Mandant B, Modellwechsel und Berechnung in A | A ohne Einfluss des Vermerks | Vermerk ohne Mandant gesucht | U |
| U1 | Eingabe trägt `UndeterminedValue`; Sichten weichen ab; kein Vermerk an A | Vermerk mit `baseline` und den Beiträgen, keiner `rejected`, `UndeterminedValue`, `COMPLETED` ohne Audit `REJECTED` | unbestimmtes Ergebnis legt keinen Vermerk an, je Grund eine | U |
| U2 | wie U1, U hat E1 so geändert, dass A mit dem alten Zwischenwert U ein Recht gibt; danach wird die Eingabe wieder bestimmt | unbestimmt, kein Recht, Vermerk nennt U | Urheber gehen mit dem Auftrag verloren | U |
| U3 | wie U1 ohne Vorteil; danach wird die Eingabe bestimmt | bestimmt, Vermerk entfernt | unbestimmtes Ergebnis setzt `rejected` | U |
| U4 | A hatte vorher keinen bestimmten Wert; hatte einen; war schon unbestimmt mit Vermerk | `baseline` fehlt; ist er; bleibt die des Vermerks | `baseline` ist der unbestimmte Wert | U |
| U5 | Unbestimmtes Ergebnis an einem nicht rechterelevanten Attribut | ebenso Vermerk | Vermerk nur bei rechterelevanten | U |
| Z1 | `POL-E2E-061` (c), (f) und `POL-E2E-063` (a), (b), (c), (f), je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| D1 | `POL-E2E-063` (a) mit echter Aktivierung beider Modelle | Lesen bleibt `ACCESS_DENIED` | wie H1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (2) Ergebnis unbestimmt: Vermerk mit dem letzten bestimmten Wert, Beiträge ohne `rejected`, `UndeterminedValue` | U1, U4, U5 |
| (2) Jeder nicht abgelöste Beitrag bleibt | U2 |
| (2) Wird eine Eingabe bestimmt, ändern sich ruhende Beziehungen oder die Regel, rechnet ein Auftrag neu, und ohne `rejected` endet der Vermerk | U3, Z1 (f) |
| (2) weder rechterelevant noch Eingabe nach `SPEC-404` Nr. 1: kein Vorteil, sie besteht | H3, H4 |
| (2) `rejected` hält, gleich ob rechterelevant und ob ein Modell aktiv ist | H1, H2 |
| (3) unbestimmtes Ergebnis ohne zurückhaltenden Beitrag: `COMPLETED` ohne Audit | U1; mit zurückhaltendem: [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md), T7 |
| `SPEC-004` j): Ein unbestimmtes Ergebnis setzt `UndeterminedValue` mit Vermerk | U1 |
| `SPEC-340` Nr. 7: Ein abweichendes oder unbestimmtes Attribut trägt `UndeterminedValue` | U1; Lesen und Regeln darauf: gebaut |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function `POL-E2E-061` | Z1; (h), (i), (j): [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md); (a), (b), (d), (e): [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md); (g): [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), hingenommene Bedrohung 3 | Ausnahme: hingenommen, betrifft allein Vermerke ohne `contributions` |
| DoD Halten / Unbestimmtes Ergebnis / Nachweis | A1, H1 bis H5 / U1 bis U5 / Z1, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) liegt in `done/`, und kein Slice in `in-progress/`
nennt in §3 `RecalculationRunner.kt` oder `RecalculationRightCheck.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das unbestimmte Ergebnis (U1 bis U5) geht in einen eigenen Slice, das Halten
  bleibt hier.
- `in-progress` → `open` (blockiert): A1 zeigt einen anderen Weg zum Recht, als §1 beschreibt, und die Festlegung
  deckt ihn nicht.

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

- A1 bestätigt den letzten Schritt nicht; dann bleibt der Widerspruch zum Wortlaut, aber ohne Folge für Rechte —
  **Ausgang:** bei der Closure.
- Mehr Attribute tragen einen Vermerk, auch nicht rechterelevante; die Liste nach `SPEC-403` wird länger —
  **Ausgang:** bei der Closure.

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
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle H2).

Alle berührten Sub-Areas GF.
