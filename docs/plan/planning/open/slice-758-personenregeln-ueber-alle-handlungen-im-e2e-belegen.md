# Slice slice-758: Personenregeln über alle Handlungen im E2E belegen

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)

**Berührte Spec-Stellen:** `SPEC-317` · `SPEC-344` (Szenarien in §3) · `SPEC-340` · `SPEC-346` · `SPEC-348` — gelesen,
nicht geändert.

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

**Ziel:** Elf Szenarien, die eine Regel über alle entscheidenden Handlungen und Mandanten prüfen, laufen vollständig in
der Basiskomposition.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** Jedes Szenario reiht Handlungen aus vielen Slices aneinander; keiner davon kann es allein
fahren.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Keine Entscheidung über Aufträge als eigene Person (`GOV-E2E-039`) und keine Handlung am `ProvisioningOrderPort` in
  den übrigen Szenarien — den Port baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Person und Handlung:** `GOV-E2E-020`, `GOV-E2E-021`, `IDN-E2E-015`, `GOV-E2E-038` laufen vollständig.
- [ ] **Andere Wege und Ruhe:** `GOV-E2E-022`, `GOV-E2E-014` laufen vollständig.
- [ ] **Zuordnung, Mandant und Start:** `GOV-E2E-017`, `GOV-E2E-019`, `GOV-E2E-013`, `IDN-E2E-017`, `GOV-E2E-016` laufen
      vollständig.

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
- [ ] **Security-Fälle:** `SEC-32`, `SEC-39`, `SEC-50`, `SEC-58`, `SEC-77` (`SPEC-057`) laufen vollständig in `make
      e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung.
      §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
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
| S1 | `GOV-E2E-020`: jede entscheidende Handlung ohne aktive Personenidentität | jede abgewiesen und auditiert; Mandantenverwaltung und Aktivierung unberührt | E2E, `make e2e-embedded` | eine Handlung fehlt in der Prüfung |
| S2 | `GOV-E2E-021`: beide Handlungen durch dieselbe Person über Principal oder Dienstidentität | jede zweite abgewiesen, auch nach dem Umhängen | E2E, `make e2e-embedded` | Vergleich mit dem Stand der zweiten Handlung allein |
| S3 | `IDN-E2E-015`: Principal mit Dienstidentität und allen Erlaubnissen | keine entscheidende Handlung gelingt | E2E, `make e2e-embedded` | Erlaubnis der Policy genügt |
| S4 | `GOV-E2E-038`: Vorlegende gesperrt oder ausgetreten vor der Freigabe | Freigabe abgewiesen, Ablehnen und Zurückziehen gelingen | E2E, `make e2e-embedded` | Zustand der Vorlegenden nicht gelesen |
| S5 | `GOV-E2E-022`: verwaltete Daten über Objektport, Prozess und Regelpaket ändern, Principal mit uneingeschränktem Leserecht | jeder Versuch abgewiesen und auditiert | E2E, `make e2e-embedded` | ein Typ nicht als verwaltet geführt |
| S6 | `GOV-E2E-014`: ruhende Beziehungen nach Austritt und Rückkehr | geben bis zur Bestätigung kein Recht, auch nicht aus Verneinung | E2E, `make e2e-embedded` | ruhende Beziehung gilt als fehlend |
| S7 | `GOV-E2E-017`: Zuordnungen mit und ohne zulässige zweite Person, einzeln und als Liste | vor der zulässigen Zustimmung ändert sich nichts; die Liste wirkt ganz oder gar nicht | E2E, `make e2e-embedded` | Zustimmung durch die betroffene Person zählt |
| S8 | `GOV-E2E-019`: Identität eines Principals gelöscht, mit offener Anforderung und Restore | Zuordnung ohne Kennung, jeder Aufruf abgewiesen, auch nach dem Restore | E2E, `make e2e-embedded` | Principal gilt nach dem Löschen als ohne Identität |
| S9 | `GOV-E2E-013`: zwei Mandanten mit Governance-Daten; Sperre und Löschen des einen | der andere bleibt unberührt; Fälliges genau einmal nachgeholt | E2E, `make e2e-embedded` | Kennung ohne Mandant gesucht |
| S10 | `IDN-E2E-017`: zwei Mandanten mit Einheiten und Daten; Sperre und Restore | Grenze hält; nach dem Restore erst nach der Frist aktivierend | E2E, `make e2e-embedded` | Fälligkeit läuft in der Sperre |
| S11 | `GOV-E2E-016`: neuer Mandant vom ersten Principal bis zum ersten Quellenlauf | gelingt ohne weiteren Startweg; zweite Person beendet ihn | E2E, `make e2e-embedded` | Startzustand kehrt nach Austritt zurück |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Person und Handlung | S1 bis S4 |
| DoD Andere Wege und Ruhe | S5 bis S6 |
| DoD Zuordnung, Mandant und Start | S7 bis S11 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md),
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md),
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md),
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md),
[slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md),
[slice-749](slice-749-startzustand-durch-den-betreiber-wieder-oeffnen.md),
[slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md) und
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit allen Teilen liegen in `done/`.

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

- Eine später hinzukommende entscheidende Handlung fehlt in `GOV-E2E-020` und `GOV-E2E-021`, bis ihr Slice die Fälle
  ergänzt — **Ausgang:** bei der Closure.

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
