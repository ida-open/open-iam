# Slice slice-753: Lebenszyklus der Identität im E2E belegen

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
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)

**Berührte Spec-Stellen:** `SPEC-234` · `SPEC-224` · `SPEC-225` · `SPEC-226` — gelesen, nicht geändert.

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

**Ziel:** Zehn Szenarien des Lebenszyklus laufen vollständig in der Basiskomposition mit steuerbarer Uhr, die mit
Zielwirkung gegen Keycloak.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md)
baut Übergänge, Datierung und Ruheeinträge mit drei Liefer-Punkten und trägt schon vier Szenarien; mit diesen wäre er
für ein Review zu groß.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Austritt bis zur Löschung und keine Rückkehr nach Löschung (`LC-E2E-001`, `LC-E2E-003`) — sie brauchen das
  Löschen im Ziel aus [slice-554](slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md).
- Keine anderen Ziele als Keycloak — jeder Connector fährt die Szenarien, die der Katalog je Ziel verlangt, selbst
  ([slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md)).
- Keine Prüfung der Konfiguration (`LC-E2E-012`) —
  [slice-754](slice-754-datierung-und-dienstidentitaeten-im-e2e-belegen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Abwesenheit und Rückkehr:** `LC-E2E-002`, `LC-E2E-004`, `LC-E2E-005`, `LC-E2E-008` laufen vollständig.
- [ ] **Sperre und Grund:** `LC-E2E-006`, `LC-E2E-007`, `LC-E2E-013` laufen vollständig.
- [ ] **Rand und Ausfall:** `LC-E2E-009`, `LC-E2E-010`, `LC-E2E-011` laufen vollständig.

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
- [ ] **Security-Fälle:** `SEC-20`, `SEC-21`, `SEC-22` (`SPEC-057`) laufen vollständig in `make e2e-embedded` oder, mit
      Zielwirkung, in `make keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein
      `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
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

**Schon belegt:** Beim Zerlegen (§4) sucht der Planner vorhandene Fälle. Deckt einer einen Teilfall ganz, bleibt er, wo
er ist, und bekommt allein das Tag des Szenarios.

**Matrix je Szenario.** Eine Zeile nennt den Kern eines Szenarios; maßgeblich ist sein Wortlaut in der Spezifikation.
Vor `next` zerlegt der Planner jede Zeile in ihre Teilfälle (§4).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `LC-E2E-002`: Austritt, Rückkehr vor Fristablauf | dasselbe Konto wieder aktiv, entzogene Zuweisungen bleiben entzogen | E2E, `make keycloak-e2e-embedded` | Rückkehr legt ein zweites Konto an |
| S2 | `LC-E2E-004`: Beurlaubung mit Rückkehrdatum | Konto deaktiviert, Zuordnungen erhalten; Rückkehr genau zum Beginn des Tages | E2E, `make keycloak-e2e-embedded` | Rückkehr einen Tag versetzt |
| S3 | `LC-E2E-005`: Rückkehrdatum ändern und entfernen, ohne Berechtigung zum Reaktivieren | letzter Stand gilt; ungültiges Datum `LIFECYCLE_RETURN_DATE_INVALID` | E2E, `make e2e-embedded` | entferntes Datum wirkt weiter |
| S4 | `LC-E2E-008`: Wiederaktivieren nach Datum und von Hand | Zielzustand `ACTIVE` mit derselben Kennung | E2E, `make keycloak-e2e-embedded` | Konto bleibt deaktiviert |
| S5 | `LC-E2E-006`: Sicherheitssperre, Aufheben durch Auslösende, ohne Berechtigung und durch andere Person | allein die andere berechtigte Person hebt auf | E2E, `make keycloak-e2e-embedded` | Vergleich des Principals statt der Person |
| S6 | `LC-E2E-007`: zulässige und unzulässige Wechsel des Grundes | zulässige mit ihren Folgen, übrige abgewiesen | E2E, `make e2e-embedded` | `returnDate` überlebt den Wechsel nach `LEFT` |
| S7 | `LC-E2E-013`: Wechsel von der Abwesenheit in die Sperre | Rückkehrdatum entfällt, zum früheren Datum geschieht nichts | E2E, `make keycloak-e2e-embedded` | `RETURN_DUE` hebt die Sperre auf |
| S8 | `LC-E2E-009`: Ziel ohne Löschen, Frist abgelaufen | Identität `DELETED`, kein Löschauftrag, Ziel in `deleteSkippedTargets` | E2E, `make keycloak-e2e-embedded` | Löschauftrag trotz `allowDelete = false` |
| S9 | `LC-E2E-010`: Fälligkeiten im Ausfall und nach einem Restore | je genau einmal nachgeholt, nach dem Restore erst nach der Frist | E2E, `make e2e-embedded` | Übergang doppelt; Löschung sofort nach dem Restore |
| S10 | `LC-E2E-011`: ungültige Argumente und Übergänge | je der festgelegte Code, Zustand unverändert | E2E, `make e2e-embedded` | Freitext als Grund angenommen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Abwesenheit und Rückkehr | S1 bis S4 |
| DoD Sperre und Grund | S5 bis S7 |
| DoD Rand und Ausfall | S8 bis S10 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) liegt in `done/`.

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

- Zwei parallele Worker aus `LC-E2E-010` verlangt der Katalog in der weiteren Komposition; hier laufen Ausfall und
  Restore — **Ausgang:** bei der Closure.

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
