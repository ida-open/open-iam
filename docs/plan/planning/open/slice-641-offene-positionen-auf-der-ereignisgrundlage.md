# Slice slice-641: Offene Positionen auf der Ereignisgrundlage behandeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (5), c), d), f) und g) · `SPEC-441` Nr. 4 f) (3) · `SPEC-124` ·
`SPEC-238` Nr. 1 c) ·
`SPEC-242` (`PSEUDO-E2E-024` (f)) — gelesen, nicht geändert.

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

**Ziel:** Lässt sich ein Wert auf der Ereignisgrundlage O nicht mehr bilden, weil jemand anderes eine Eingabe
gelöscht oder verändert hat, gilt die Position als offen. Der gesperrte Stand N wirkt dann, wenn er entzieht oder
niemand Hinzugekommenes betroffen ist. Sonst endet die Instanz ohne Wirkung, und eine Folgeinstanz prüft neu.

**Ist:** Nach [slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) endet
jede Instanz
mit nicht mehr lesbarer Eingabe mit `PROVENANCE_MISSING`, auch wenn N nur entziehen würde.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Entzug aus einem möglichen Weg von O — [slice-648](slice-648-entzug-im-zweifel.md); bis dahin endet dieser
  Fall wie der dritte Ausgang, also ohne Wirkung.
- Keine berechneten Attribute auf O, auch kein getilgter berechneter Wert —
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).
- Keine Wiederholungsregel bei Ausfall der Schlüsselverwaltung — sie baut
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md);
  hier wird
  sie aus der Standwahl erreicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Erkennen:** Eine nicht mehr gleich lesbare Eingabe, eine gescheiterte Auswertung und eine fremd geänderte
      Eingabe einer Activity machen die Position offen; ohne fremde Änderung ist keine offen.
- [ ] **Ausgang:** N wirkt in den Fällen aus (5); sonst `FAILED` mit `PROVENANCE_MISSING` und, wenn eine
      hinzugekommene Identität betroffen ist, mit Folgeinstanz.
- [ ] **Übernommene Angaben:** `adoptedCauses` zählt bei der Frage, wer hinzugekommen ist, und nur dort.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`; neue Datei für die möglichen nächsten Befehle | update / neu | offene Position, Wahl, Suche über beide Ziele eines `BRANCH` |
| `ProcessCommandStep.kt`, `ProcessInstances.kt`, `ProcessTransitions.kt` (`blf-process`) | update | `FAILED` mit Folgeinstanz |
| `ProcessStandwahlTest.kt`, `ProcessStandwahlCausesTest.kt`, `ProcessWegwechselTest.kt`; neue Klasse für O1 bis O15 | update / neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommands.kt`, `ProcessVersionHistory.kt` (`blf-process`) | update | `execute` nennt seine Instanz im Versionsbeleg; Lesen eines Belegs mit leerem `fields` |
| `docs/user/auftraege-und-warteschlangen.md` | update | Prozesse, die mit `PROVENANCE_MISSING` enden, und ihre Folgeinstanz |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 11 Kotlin-Dateien.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | über einen Pfad gelesenes Objekt gelöscht | offen | Unit, E2E | O behält den alten Wert oder liest „fehlt“ |
| O2 | Attribut einer Eingabe inzwischen pseudonymisiert | offen | Unit | Form wird mit dem Klartext verglichen |
| O3 | Schlüssel einer verglichenen Form vernichtet | offen | Unit | `EVALUATION_ERROR` beendet den Schritt |
| O4 | erneute Auswertung scheitert mit `PSEUDONYMIZATION_UNAVAILABLE`; danach behoben | keine Wahl, Wiederholung ohne Versuch; danach der Wert von O | Unit | Position gilt als offen |
| O5 | erneute Auswertung scheitert sonst; benötigte Eingabe ist selbst offen | offen | Unit | Fehler beendet den Schritt; Offenheit geht über den Eintrag verloren |
| O6 | pseudonymisiertes Attribut, auf O und N verschiedene Werte, alles lesbar | O trägt die Form des Schreibers, nicht offen | Unit | Klartext auf O |
| O7 | Activity: Eingabe ohne fremde Änderung; mit; nicht feststellbar | gesperrte Version; offen; `PROVENANCE_MISSING` | Unit, E2E | je Ausgang ein anderer; nur die Position, nicht Parameter und Weg zählen |
| O15 | `execute` aus einer Activity und unter einem anderen Auslöser schreibt eine Objektversion; danach liest ein Schritt die Position; eine andere Instanz schrieb sie so | `processWrite` mit Instanz-, Schritt- und Befehlskennung, `fields` leer; O7 gilt; die der anderen Instanz ist fremd | Unit, E2E | Beleg ohne `instanceId`; leeres `fields` gilt als Feldbeleg oder als fehlende Herkunft |
| O8 | offen, N ist `END_ASSIGNMENT` bzw. `DELETE_RELATION` | N wirkt | Unit, E2E | Instanz hält |
| O9 | offen, weder N noch ein möglicher nächster Befehl von O betrifft eine hinzugekommene Identität | N wirkt, auch hinter `BRANCH` und Warteschritt gesucht | Unit, E2E | nur der Befehl von N wird geprüft; nur ein Ziel des `BRANCH` |
| O10 | wie O9, aber der N-Zweig ist nach e) gesperrt; das Feld mit der Identität liest die offene Position | N wirkt nicht | Unit | Sperre entfällt; Identität gilt als nicht betroffen |
| O11 | offen, eine hinzugekommene Identität ist betroffen; Auslöser belegt bzw. nicht belegt; Abweisung von N nach d) | `FAILED` mit `PROVENANCE_MISSING`; Folgeinstanz genau einmal bzw. keine | Unit, E2E | N wirkt; Folgeinstanz fehlt oder entsteht doppelt |
| O12 | U ändert `s`, der Prozess kopiert `s` nach `c`; dasselbe, wenn ein Dritter `c` vorher setzt und die Schreibung ohne Wirkung bleibt; ein Schritt liest `c` | U zählt beide Male als hinzugekommen, die Rolle endet; `adoptedCauses` geht nicht in die Prüfung auf eigene Vorteile ein | Unit, E2E | Feld wird nicht gelesen; es zählt auch für O |
| O13 | keine fremde Änderung nach dem Ereignis | keine Position offen, O und N gleich | Unit | jede Eingabe über einen Pfad gilt als offen |
| O14 | `PSEUDO-E2E-024` (f): Der Prozess setzt X (`TOKENIZED`) aus einer gewöhnlichen Position S und beendet danach eine Rolle von U, wenn `ne` zwischen X des Objekts und X eines Objekts M gilt; S trägt beim Ereignis einen Klartext ohne Tresoreintrag, U ändert S vor dem ersten Schritt auf den Klartext von M | nicht offen: auf O ungleich, die Rolle endet genau einmal; der Tresor führt keinen Eintrag zum Klartext der Ereignisversion | Unit, E2E | Wert ohne Eintrag gilt als nicht entscheidbar; das Auswerten legt einen Eintrag an |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) Satz 1: ohne fremde Änderung keine offene Position | O13 |
| (5): fremd ist, was nicht diese Instanz schrieb | O7, O12 |
| (5): Neuberechnung, Aktivierung, Feststellung an berechneten Attributen | Ausnahme: [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| (5): über eine eigene Schreibung übernommene Änderungen samt Weg, auch bei `NO_EFFECT` | O12 |
| (5) „Offen“: gelöscht, pseudonymisiert, Schlüssel vernichtet, Eingabe selbst offen, Auswertung scheitert | O1 bis O3, O5 |
| (5) „Offen“: getilgter berechneter Wert | Ausnahme: [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); Tilgung baut [slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) |
| (5) „Offen“: `PSEUDONYMIZATION_UNAVAILABLE` | O4 |
| (5) „Activity“ | O7 |
| `SPEC-441` Nr. 4 f) (3): `processWrite` bei `execute` | O15 |
| (5) erster Ausgang | O8, O9, O10 |
| (5) zweiter Ausgang | Ausnahme: [slice-648](slice-648-entzug-im-zweifel.md) |
| (5) dritter Ausgang, auch nach Abweisung; Folgeinstanz mit dem Commit von `FAILED` | O11 |
| (2) letzter Satz: Form des Schreibers; das Auswerten legt keine an; Vergleich nach `SPEC-238` Nr. 1 c) | O6, O14 |
| `PSEUDO-E2E-024` (f) | O14; die übrigen Fälle [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) und [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| `SPEC-124`: `adoptedCauses` zählt allein für c) | O12 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht, getilgt, pseudonymisiert …“ (`make test`, `make e2e-embedded`) | O1 bis O3, O5, O7 bis O9, O11; Ausgang „möglicher Entzug von O“ [slice-648](slice-648-entzug-im-zweifel.md); „getilgt“ [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „U ändert `s` nach dem Auslöser …“ | O12 bei direkter Lesung; über ein berechnetes Attribut [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| DoD Erkennen / Ausgang / Übernommene Angaben | O1 bis O7, O13 bis O15 / O8 bis O11 / O12 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
[slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) liegen in `done/`: O2, O3, O6
und O14 brauchen geschriebene pseudonymisierte Werte und ihren Vergleich im Schritt; dass ein Prozess solche Werte
schreibt, liefert [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), Vorgänger
von slice-633.
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
ist Vorgänger
von [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md). Kein Slice in `in-progress/`
nennt in §3 `ProcessStandwahl.kt`. [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) liegt in
`done/`: O7 und O15 brauchen eine ausführbare Activity und ihren Herkunftsbeleg. Sonst gehen beide als eigener Slice
hinter slice-297.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): O7 und O15 gehen gemeinsam als eigener Slice zur Activity, vor
  [slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md).
- `in-progress` → `open` (blockiert): Für eine Schreibung einer Activity ist nicht gespeichert, was ihre Parameter
  lasen; der Architect entscheidet, wo es steht.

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

- Die Suche nach möglichen nächsten Befehlen wächst mit der Zahl der `BRANCH`. Die Rückprüfung nennt die Zahl der
  Schritte im größten zulässigen Prozess — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
