# Slice slice-761: Bestandsaufnahme im E2E belegen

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
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-QA-38](../../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten)

**Berührte Spec-Stellen:** `SPEC-367` (Szenarien in §3) · `SPEC-363` · `SPEC-364` · `SPEC-365` · `SPEC-366` Nr. 11 —
gelesen, nicht geändert.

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

**Ziel:** Dreizehn Szenarien zu Bericht, Zuordnung, Ausnehmung und Erstübernahme laufen vollständig in der
Basiskomposition, die mit Zielwirkung gegen Keycloak.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) baut
die Bestandsaufnahme neben zwei anderen Gegenständen und wird vor dem Bau zerlegt; die Szenarien trügen den Teil über
ein Review hinaus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Entfernen eines Ziels (`BES-E2E-009`) und keine Vergleichskennung (`BES-E2E-007`) —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) und
  [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md).
- Kein Tilgen berechneter Werte (`BES-E2E-010`) —
  [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Einstufung und Bericht:** `BES-E2E-001`, `BES-E2E-002`, `BES-E2E-004`, `BES-E2E-014`, `BES-E2E-051`,
      `BES-E2E-052`, `BES-E2E-053` laufen vollständig.
- [ ] **Zuordnen und Ausnehmen:** `BES-E2E-003`, `BES-E2E-005`, `BES-E2E-006`, `BES-E2E-008` laufen vollständig.
- [ ] **Erstübernahme und Merkmal:** `BES-E2E-011`, `BES-E2E-013` laufen vollständig.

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
- [ ] **Security-Fall:** `SEC-44` (`SPEC-057`) läuft vollständig in `make e2e-embedded` oder, mit Zielwirkung, in `make
      keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die
      Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | zwei neue Testklassen für `make e2e-embedded`, eine für `make keycloak-e2e-embedded`, mit den Fixtures dazu |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** zwei neue Testklassen für `make e2e-embedded`, eine für `make keycloak-e2e-embedded`, keine Datei im
Hauptcode.

**Schon belegt:** B-1 bis B-5 und L-1 bis L-7 aus
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) decken Teile von `BES-E2E-006` und
des Löschens. Beim Zerlegen (§4) sucht der Planner vorhandene Fälle. Deckt einer einen Teilfall ganz, bleibt er, wo er
ist, und bekommt allein das Tag des Szenarios.

**Matrix je Szenario.** Eine Zeile nennt den Kern eines Szenarios; maßgeblich ist sein Wortlaut in der Spezifikation.
Vor `next` zerlegt der Planner jede Zeile in ihre Teilfälle (§4).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `BES-E2E-001`: verwaltetes, zuordenbares und verwaistes Konto von der Anforderung bis zur Zuordnung | Einstufung richtig, zugeordnetes im Sollzustand | E2E, `make keycloak-e2e-embedded` | verwaistes wird übernommen |
| S2 | `BES-E2E-002`: mehrdeutige, technische und nicht zuordenbare Konten über mehrere Seiten | je Konto die Einstufung; Zuordnen `ADOPTION_NOT_ALLOWED` | E2E, `make e2e-embedded` | allein die erste Seite gelesen |
| S3 | `BES-E2E-004`: wiederholte Aufnahme und Seitenfehler | kein schreibender Aufruf; früherer Bericht bleibt bei `FAILED` | E2E, `make e2e-embedded` | Teilbericht ersetzt den früheren |
| S4 | `BES-E2E-014`: Abbruch des Workers nach der zweiten Seite | Wiederanlauf ab der ersten Seite, zweite Anforderung abgewiesen | E2E, `make e2e-embedded` | Fortsetzen mitten im Bestand |
| S5 | `BES-E2E-051`: Ausnahme der Maskierung für Kontonamen und Distinguished Name | allein diese im Klartext | E2E, `make e2e-embedded` | jedes pseudonymisierte Feld im Klartext |
| S6 | `BES-E2E-052`: Lesen mit und ohne Leserecht am Attribut | ohne Recht `masked`, Kontoname im Klartext | E2E, `make e2e-embedded` | Leserecht am Bericht genügt |
| S7 | `BES-E2E-053`: Bericht und Ausnehmungen am Port | ohne Lauf `OBJECT_NOT_FOUND`; beendete Ausnehmungen genannt | E2E, `make e2e-embedded` | beendete fehlen |
| S8 | `BES-E2E-003`: befristete Ausnehmung, Frist im Ausfall | genau einmal beendet, Konto unverändert | E2E, `make e2e-embedded` | Ende übernimmt das Konto |
| S9 | `BES-E2E-005`: gemeinsame Bestätigung mit geändertem Konto oder Digest | ganze Anfrage abgewiesen | E2E, `make keycloak-e2e-embedded` | übrige Konten zugeordnet |
| S10 | `BES-E2E-006`: eigene Identität und fehlende Rechte | abgewiesen und auditiert, `objectRef` nach `SPEC-366` Nr. 3 c) | E2E, `make e2e-embedded` | Dienstidentität nicht der Person zugerechnet |
| S11 | `BES-E2E-008`: Ziel eines anderen Mandanten | wie nicht vorhanden | E2E, `make e2e-embedded` | Ziel ohne Mandant gesucht |
| S12 | `BES-E2E-011`: vorhandenes privilegiertes Konto mit und ohne `autoAdopt`; Änderungen je mit Leserecht an Objekt und Attribut | ohne Einstellung unverändert und `SCOPE_VIOLATION` | E2E, `make keycloak-e2e-embedded` | Treffer genügt zur Übernahme |
| S13 | `BES-E2E-013`: berechnetes Abgleichsmerkmal, eigene Eingabe mit Leserecht an Objekt und Attribut, unbestimmt | Eingabe geschützt; unbestimmt `AMBIGUOUS` | E2E, `make e2e-embedded` | allein das Merkmal selbst geschützt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Einstufung und Bericht | S1 bis S7 |
| DoD Zuordnen und Ausnehmen | S8 bis S11 |
| DoD Erstübernahme und Merkmal | S12 bis S13 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und der Teil von
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Bestandsaufnahme und
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) liegen in `done/`.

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

- `BES-E2E-014` braucht einen Abbruch des Workers zwischen zwei Seiten — **Ausgang:** bei der Closure.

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
