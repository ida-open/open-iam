# Slice slice-582: Neuberechnung mit unbekannten Urhebern gegen jede Identität prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l) und m) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Löschen nach Restore) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 3, Nr. 5 und Nr. 9 a) · `SPEC-402` Nr. 8 · `SPEC-404` Nr. 4 · `SPEC-441` Nr.
6 d), f) und i) · `SPEC-399` (`POL-E2E-047`, Anteil der Berechnung) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Trägt eine Neuberechnung unbekannte Urheber, gilt ihr Ergebnis nur, wenn es für keine Identität des
Mandanten zu Gunsten wirkt. Sonst, und bei überschrittener Grenze, wird der Wert unbestimmt. Der Vermerk hält je
Auftrag fest, mit welchen Urhebern er beitrug, und verliert keinen.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) hat mit dem Anwenden des
Löschprotokolls den ersten Erzeuger unbekannter Urheber nach `main` gebracht. Nach dem Lesen des Codes gibt
`RecalculationRightCheck` dem Guard allein die bekannten Urheber; ein Ergebnis mit allein unbekannten Urhebern prüft
damit niemand auf Vorteile. Eine Probe dazu gibt es noch nicht; sie ist der erste Fall dieses Slice.

**Warum ein eigener Slice:** Er schützt Rechte nach jedem Restore und braucht weder Quellmenge noch Tilgung. Deshalb
liegt er in `wave-004-kern` vor den übrigen Slices zu
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bestätigen durch Personen — die Stände bestätigt
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md), den Wert
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Keine Prozessbefehle mit unbekannten Urhebern — sie trägt
  [slice-354](slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) (`SPEC-402` Nr. 8, Teil zu
  `END_ASSIGNMENT` und `DELETE_RELATION`).
- Nicht das ganze Szenario `POL-E2E-047` — Kampagne, Austrittsdatum und Ausnehmung entstehen in `wave-005-iam`; den
  ganzen Lauf trägt [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md). Hier laufen die
  Zellen B bis F mit einem Auftrag, dessen Urheber unbekannt sind.
- Kein `baselineErased` am Vermerk — es entsteht erst mit der Tilgung in
  [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfung gegen jede Identität:** Bei unbekannten Urhebern prüft die Neuberechnung nach `SPEC-386` Nr. 3 gegen
      jede Identität, die das geänderte Objekt ist oder über einen Weg erreicht, und bei einer Regel ohne Weg gegen
      jede, für die ihre übrigen Teile nicht sicher falsch sind. Der Aufwand zählt zur Grenze nach Nr. 5.
- [ ] **Vermerk:** `jobs` führt je Auftrag seine Urheber. Ein neuer Auftrag, neue Urheber desselben Auftrags und eine
      Wiederholung ohne Änderung wirken nach `SPEC-386` Nr. 9 a) (2) und (3), in beiden Persistenzadaptern und mit
      einem Weg für vorhandene Vermerke.
- [ ] **Nachweis:** Die Zellen B bis F aus `POL-E2E-047` laufen in `make e2e-embedded`, dazu ein Restore mit erneut
      angewendeter Löschung, dessen neuer Wert einmal keiner und einmal einer unbeteiligten Identität ein Recht gibt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-engine/src/main/` (`RecalculationRightCheck.kt`, `RecalculationBlockAccess.kt`) | update | Unbekannte Urheber an die Prüfung geben, Vermerk führen |
| `blf/ports/blf-api/src/main/` (`RightsChange`, `PortableRecalculationBlocks.kt`) | update | Angabe „Urheber unbekannt“, `jobs` mit Urhebern; Signaturstand |
| `blf/core/blf-policy/src/main/` | update | Suche der Identitäten, auch für Regeln ohne Weg |
| `blf/adapters/driven/blf-persistence-postgresql/`, `blf/testing/blf-testing/` | update | Form des Vermerks, Vertragsfälle |
| `referenzanwendung/src/durchstich/` | neu | Zellen B bis F und der Lauf mit Restore |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Planner hat mit
[slice-354](slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) abgeglichen, wie
`RightsChange` unbekannte Urheber trägt; beide Slices ändern denselben Vertrag, und nur einer führt die Angabe ein.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `RecalculationRightCheck.kt`, den Vermerk der
Neuberechnung oder den Guard in `blf-policy`.
[slice-571](slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md) liegt in `done/`: Er ändert ebenfalls den
Vertrag des `RecalculationStore` mit seinem Double, `Defect` und die DDL-Fixtures der Persistenz. Dieser Slice setzt auf
dessen Stand auf und erzeugt Fixtures und Signaturstand darauf neu.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) und
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vermerk und Prüfung gehen nicht in einem Review durch; dann
  zuerst die Prüfung.
- `in-progress` → `open` (blockiert): Die Suche nach Identitäten ohne Weg ist mit dem Vertrag von `RightsChangeGuard`
  nicht ausdrückbar; der Architect entscheidet über den Vertrag.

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

- In großen Mandanten kann die Prüfung ihre Grenze überschreiten; wie oft, ist nicht gemessen.
  [slice-359](slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md) misst den Aufwand großer
  Änderungen, nicht diesen Fall. — **Ausgang:** bei der Closure.
- [slice-568](slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) prüft Urheber an einem
  bestehenden Vermerk nach `SPEC-386` Nr. 9 a) (2); der Satz hat sich mit dem Lastenheft 0.115.0 geändert. Wer zuerst
  baut, prüft den geltenden Wortlaut. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`,
`blf-policy`, `blf-api` und die Persistenz.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/urheberregeln-oeffnen-ketten` und
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`.

Alle berührten Sub-Areas GF.
