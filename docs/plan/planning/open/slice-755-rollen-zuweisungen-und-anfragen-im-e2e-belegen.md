# Slice slice-755: Rollen, Zuweisungen und Anfragen im E2E belegen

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
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) ·
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) ·
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)

**Berührte Spec-Stellen:** `SPEC-317` · `SPEC-344` (Szenarien in §3) · `SPEC-308` · `SPEC-309` · `SPEC-310` · `SPEC-315`
· `SPEC-412` — gelesen, nicht geändert.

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

**Ziel:** Vierzehn Szenarien zu Rollenpflege, Zuweisung, Genehmigungsstufen und Vertretung laufen vollständig in der
Basiskomposition.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) und
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) bauen Rollenpflege und Anfragen mit
je drei Liefer-Punkten; mit den Szenarien wären sie für ein Review zu groß.

**Anschluss:** Die Prüffälle zu Antrag, Genehmigung und Befristung behalten hier ihren Träger.
[slice-814](slice-814-befristete-rolle-am-laufenden-dienst-belegen.md) nutzt diese Prüfungen für den Betreiberweg.
Der Dienstlauf ergänzt den Nachweis. Die Fachfälle warten beim Bau auf keinen REST-Adapter.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Keine Zugriffsangebote — [slice-756](slice-756-zugriffsangebote-im-e2e-belegen.md).
- Keine Funktionstrennung und keine Kampagnen —
  [slice-757](slice-757-funktionstrennung-rezertifizierung-und-berichte-im-e2e-belegen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Rollen und Zuweisung:** `GOV-E2E-001`, `GOV-E2E-053`, `GOV-E2E-024`, `GOV-E2E-009` laufen vollständig.
- [ ] **Anfrage und Stufen:** `GOV-E2E-003`, `GOV-E2E-005`, `GOV-E2E-015`, `GOV-E2E-025`, `IDN-E2E-001`, `IDN-E2E-003`,
      `IDN-E2E-004`, `IDN-E2E-005`, `IDN-E2E-013` laufen vollständig.
- [ ] **Vertretung:** `GOV-E2E-034` läuft vollständig.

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
- [ ] **Security-Fälle:** `SEC-35`, `SEC-37`, `SEC-62`, `SEC-63` (`SPEC-057`) laufen vollständig in `make e2e-embedded`
      oder, mit Zielwirkung, in `make keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter
      Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/`
      geht.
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | drei neue Testklassen für `make e2e-embedded`, eine für `make keycloak-e2e-embedded`, mit den Fixtures dazu |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** drei neue Testklassen für `make e2e-embedded`, eine für `make keycloak-e2e-embedded`, keine Datei im
Hauptcode.

**Schon belegt:** Beim Zerlegen (§4) sucht der Planner vorhandene Fälle. Deckt einer einen Teilfall ganz, bleibt er, wo
er ist, und bekommt allein das Tag des Szenarios.

**Matrix je Szenario.** Eine Zeile nennt den Kern eines Szenarios; maßgeblich ist sein Wortlaut in der Spezifikation.
Vor `next` zerlegt der Planner jede Zeile in ihre Teilfälle (§4).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `GOV-E2E-001`: Rolle anlegen, ändern und löschen mit zweiter Person | erst die Freigabe wirkt; Voreinstellungen gesetzt | E2E, `make e2e-embedded` | Vorschlag wirkt sofort |
| S2 | `GOV-E2E-053`: Freigabe einer Rolle gleichzeitig mit Zuweisung an die Freigebende | wie eine der beiden seriellen Reihenfolgen | E2E, `make e2e-embedded` | Prüfung ohne Sperre der Zuweisungslage |
| S3 | `GOV-E2E-024`: Selbstzuweisung, auch an die verantwortete Dienstidentität | `FOUR_EYES_VIOLATION`; an andere gelingt sie | E2E, `make e2e-embedded` | Dienstidentität nicht der Person zugerechnet |
| S4 | `GOV-E2E-009`: Befristung mit Höchstdauer, Beginn, Ende und Verlängerung | Wirkung genau im Zeitraum, Entzug im Ziel gelesen | E2E, `make keycloak-e2e-embedded` | Höchstdauer um einen Tag verschoben |
| S5 | `GOV-E2E-003`: zwei Zustimmungen in einer Stufe | erst zwei verschiedene Personen genehmigen | E2E, `make e2e-embedded` | dieselbe Zustimmung zählt doppelt |
| S6 | `GOV-E2E-005`: Entscheiden und Lesen ohne Recht, direkte Wege an der Genehmigung vorbei | abgewiesen und auditiert, Anfrage bleibt offen | E2E, `make e2e-embedded` | Verantwortliche ohne Festlegung der Policy zugelassen |
| S7 | `GOV-E2E-015`: Zustimmende wird vor der Ausführung gesperrt | Zustimmung entfällt und lebt nicht auf | E2E, `make e2e-embedded` | Ausführung zählt die alte Zustimmung |
| S8 | `GOV-E2E-025`: drei Stufen, Reihenfolge, Ablehnung, geänderte Rolle | erst die letzte Stufe genehmigt; jede Person zählt einmal | E2E, `make e2e-embedded` | spätere Stufe entscheidet vor der früheren |
| S9 | `IDN-E2E-001`: Stufe `MANAGER` mit Vorgesetzter | ausgeführt; Audit nennt nur Kennungen | E2E, `make e2e-embedded` | Name der Einheit im Audit |
| S10 | `IDN-E2E-003`: Stufen kombiniert und ungültig definiert | je Definition der festgelegte Ausgang | E2E, `make e2e-embedded` | Zustimmung derselben Person in zwei Stufen |
| S11 | `IDN-E2E-004`: Vorgesetzte wechselt, tritt aus oder fehlt | allein die aktuelle entscheidet; ohne sie `MANAGER_MISSING` | E2E, `make e2e-embedded` | frühere Vorgesetzte entscheidet weiter |
| S12 | `IDN-E2E-005`: abgewiesene Entscheidungen von Beteiligten und Setzenden der Vorgesetzten | je Fall abgewiesen und auditiert | E2E, `make e2e-embedded` | wer die Vorgesetzte setzte, entscheidet mit |
| S13 | `IDN-E2E-013`: Antrag für eine Dienstidentität, Vorgesetzte der Verantwortlichen stimmt zu | ausgeführt; Bericht nennt Art und Verantwortliche | E2E, `make e2e-embedded` | Verantwortliche selbst als `MANAGER` |
| S14 | `GOV-E2E-034`: Höchstdauer der Vertretung und ihre Konfiguration | bis zur Grenze angelegt, darüber `DEPUTYSHIP_INVALID` | E2E, `make e2e-embedded` | Grenze um eins verschoben |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Rollen und Zuweisung | S1 bis S4 |
| DoD Anfrage und Stufen | S5 bis S13 |
| DoD Vertretung | S14 |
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
[slice-461](slice-461-organisationsport-mit-zaehlern-anbinden.md) und
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md) liegen in `done/`.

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

- Der Bericht in `IDN-E2E-013` entsteht mit slice-509; liegt er noch nicht in `done/`, geht dieser Teilfall an
  [slice-757](slice-757-funktionstrennung-rezertifizierung-und-berichte-im-e2e-belegen.md) — **Ausgang:** bei der
  Closure.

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
