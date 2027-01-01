# Slice slice-757: Funktionstrennung, Rezertifizierung und Berichte im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) ·
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) ·
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)

**Berührte Spec-Stellen:** `SPEC-317` · `SPEC-344` (`IDN-E2E-052`) · `SPEC-311` · `SPEC-312` · `SPEC-313` · `SPEC-314` ·
`SPEC-125` h) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Elf Szenarien zu Funktionstrennung, Kampagnen und Berichten laufen vollständig in der Basiskomposition mit
steuerbarer Uhr.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) baut alle
drei Gegenstände und nennt nur den Rahmen der Pflichtfälle; mit den Szenarien wäre er für ein Review zu groß.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Start mit `autoRevoke` und zweiter Person —
  [slice-230](slice-230-vertragsfaelle-zweite-person-beim-kampagnenstart.md) trägt `GOV-E2E-011` und `GOV-E2E-040`.
- Keine Person und keine Principals im Bericht —
  [slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Funktionstrennung:** `GOV-E2E-007`, `GOV-E2E-008`, `GOV-E2E-037`, `GOV-E2E-054` laufen vollständig.
- [ ] **Rezertifizierung:** `GOV-E2E-010`, `GOV-E2E-041`, `IDN-E2E-052` laufen vollständig.
- [ ] **Berichte:** `GOV-E2E-012`, `GOV-E2E-051`, `GOV-E2E-055`, `GOV-E2E-052` laufen vollständig.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Security-Fälle:** `SEC-33`, `SEC-75` (`SPEC-057`) laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht.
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | drei neue Testklassen, mit den Fixtures dazu |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** drei neue Testklassen, keine Datei im Hauptcode.

**Schon belegt:** Beim Zerlegen (§4) sucht der Planner vorhandene Fälle. Deckt einer einen Teilfall ganz, bleibt er, wo
er ist, und bekommt allein das Tag des Szenarios.

**Matrix je Szenario.** Eine Zeile nennt den Kern eines Szenarios; maßgeblich ist sein Wortlaut in der Spezifikation.
Vor `next` zerlegt der Planner jede Zeile in ihre Teilfälle (§4).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `GOV-E2E-007`: Konflikt an allen sechs Prüfpunkten, auch gleichzeitig | je Prüfpunkt `SOD_CONFLICT`; höchstens eine gelingt | E2E, `make e2e-embedded` | ein Prüfpunkt prüft nicht |
| S2 | `GOV-E2E-008`: Ausnahme genehmigen, begrenzen und ablaufen lassen | höchstens 90 Tage, andere Person als die der Anfrage | E2E, `make e2e-embedded` | dieselbe Person genehmigt beides |
| S3 | `GOV-E2E-037`: Konflikt über Person und Dienstidentität | gilt je Person, auch beim Benennen | E2E, `make e2e-embedded` | Prüfung je Identität |
| S4 | `GOV-E2E-054`: Voreinstellungen der Rolle und Liste der Konflikte am Port | Voreinstellungen ausgewiesen; Konflikte folgen Ausnahme und Ablauf | E2E, `make e2e-embedded` | abgelaufene Ausnahme deckt weiter |
| S5 | `GOV-E2E-010`: Kampagne ohne `autoRevoke` von Anlage bis Eskalation | Entscheidungen wirken, offene genau einmal überfällig | E2E, `make e2e-embedded` | entfallene Position gilt als überfällig |
| S6 | `GOV-E2E-041`: Frist während Sperre oder Löschfrist des Mandanten | dort kein automatischer Entzug, sonst schon | E2E, `make e2e-embedded` | Entzug nach dem Aufheben nachgeholt |
| S7 | `IDN-E2E-052`: Dienstidentität als Prüfende benennen | je Fall der festgelegte Code in seiner Reihenfolge | E2E, `make e2e-embedded` | Prüfung der Erlaubnis vor der Selbstbenennung |
| S8 | `GOV-E2E-012`: Bericht nach Identität, Rolle und Export | alle Sichten gleich mit Herkunft, nur Pseudonyme | E2E, `make e2e-embedded` | Export ohne Prüfung der Berechtigung |
| S9 | `GOV-E2E-051`: Leserecht je Attribut in vier Sichten, je mit `HIDE`, `DENY` und ohne `object.read` | nicht lesbares Attribut fehlt in jeder Sicht, der Bericht gelingt | E2E, `make e2e-embedded` | eine Sicht zeigt es; `access.report.read` gilt als Leserecht; ein `DENY` weist den Bericht ab |
| S10 | `GOV-E2E-055`: Versionen an Position und Bericht | veraltete Version `OBJECT_VERSION_CONFLICT` | E2E, `make e2e-embedded` | Version der Kampagne statt der Position |
| S11 | `GOV-E2E-052`: Löschen einer Identität mit Begründungen | ihre Begründungen entfernt, fremde bleiben | E2E, `make e2e-embedded` | Ausnahme mit `personId` übergangen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Funktionstrennung | S1 bis S4 |
| DoD Rezertifizierung | S5 bis S7 |
| DoD Berichte | S8 bis S11 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) und
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) liegen in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Liefer-Punkt geht nicht mit den anderen in einem Review durch; er wird ein
  eigener Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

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

- `GOV-E2E-052` braucht das produktive Löschen der Identität und bestimmt den Start mit — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
