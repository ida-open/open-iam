# Slice slice-759: Quellenlauf im E2E belegen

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
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-QA-38](../../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten)

**Berührte Spec-Stellen:** `SPEC-367` (Szenarien in §3) · `SPEC-358` · `SPEC-359` · `SPEC-360` · `SPEC-361` — gelesen,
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

**Ziel:** Fünfzehn Szenarien zu Abgleich, Schwellen, Verschwinden und Wiederanlauf eines Quellenlaufs laufen vollständig
in der Basiskomposition mit `open-iam-source-csv`.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Szenarien trug kein offener
Plan.

**Warum ein eigener Slice:** [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) baut
den Quellenlauf neben zwei anderen Gegenständen und wird vor dem Bau zerlegt; die Szenarien trügen den Teil über ein
Review hinaus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Keine Freigabe, Beteiligten und Zugänge — [slice-760](slice-760-freigabe-und-schutz-der-quellen-im-e2e-belegen.md).
- Kein Entknüpfen und kein Sperrvermerk (`QUE-E2E-010`, `QUE-E2E-011`) —
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Abgleich und Bericht:** `QUE-E2E-001`, `QUE-E2E-006`, `QUE-E2E-024`, `QUE-E2E-026`, `QUE-E2E-053` laufen
      vollständig.
- [ ] **Schwellen und Verschwinden:** `QUE-E2E-002`, `QUE-E2E-003`, `QUE-E2E-004`, `QUE-E2E-005`, `QUE-E2E-019`,
      `QUE-E2E-051` laufen vollständig.
- [ ] **Zeit und Wiederanlauf:** `QUE-E2E-007`, `QUE-E2E-012`, `QUE-E2E-013`, `QUE-E2E-023` laufen vollständig.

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
| S1 | `QUE-E2E-001`: neue, geänderte, gleiche und zuzuordnende Datensätze, zweimal | je Datensatz das Ergebnis; der zweite Lauf ändert nichts | E2E, `make e2e-embedded` | unveränderte gelten als geändert |
| S2 | `QUE-E2E-006`: mehrdeutige, ungültige und verweisende Datensätze | abgewiesen mit Grund, unabhängig von der Reihenfolge | E2E, `make e2e-embedded` | erster Treffer gewinnt |
| S3 | `QUE-E2E-024`: ungültiges CSV; Austritte ohne Berechtigung des Anfordernden | `SOURCE_FORMAT_INVALID` ohne gelesenen Text | E2E, `make e2e-embedded` | Text der Zeile im Fehler |
| S4 | `QUE-E2E-026`: unbestimmtes berechnetes Korrelationsmerkmal | verknüpfte abgeglichen, neue `AMBIGUOUS` | E2E, `make e2e-embedded` | unbestimmt gilt als kein Treffer |
| S5 | `QUE-E2E-053`: Bericht und gehaltene Werte über alle Seiten | alle Ergebnisnamen mit Zahl, Seiten vollständig | E2E, `make e2e-embedded` | Zahl 0 fehlt |
| S6 | `QUE-E2E-002`: Verlustschwelle und Mindestzahl an der Grenze | an der Grenze angewandt, darüber `HELD` | E2E, `make e2e-embedded` | `≥` statt `>` |
| S7 | `QUE-E2E-003`: Änderungsschwelle an der Grenze | 20 angewandt, 21 `HELD` | E2E, `make e2e-embedded` | Anlagen zählen nicht |
| S8 | `QUE-E2E-004`: erster Lauf, leere und defekte Datei | `HELD` bzw. `FAILED`, nichts angewandt | E2E, `make e2e-embedded` | leere Datei gilt als vollständiger Bestand |
| S9 | `QUE-E2E-005`: Verschwinden mit `REPORT` und `LEAVE` | gemeldet bzw. ausgetreten; Sperre bleibt | E2E, `make e2e-embedded` | `REPORT` ändert den Zustand |
| S10 | `QUE-E2E-019`: Verluste über mehrere Läufe im Zeitfenster | Summe im Fenster hält an | E2E, `make e2e-embedded` | Zählung je Lauf |
| S11 | `QUE-E2E-051`: abgewiesener Datensatz mit Austrittsdatum | kein Austritt aus einem abgewiesenen Datensatz | E2E, `make e2e-embedded` | Austritt vor der Prüfung angewandt |
| S12 | `QUE-E2E-007`: Probelauf neben Läufen; Abbruch | Probelauf hindert nicht; Wiederanlauf ohne doppelte Wirkung | E2E, `make e2e-embedded` | Probelauf belegt die Quelle |
| S13 | `QUE-E2E-012`: angehaltener Lauf einer zeitgesteuerten Quelle | kein weiterer Lauf während des Anhaltens | E2E, `make e2e-embedded` | Zeitplan ersetzt den angehaltenen |
| S14 | `QUE-E2E-013`: Verfall an der Haltefrist, auch nach Ausfall | danach `EXPIRED`, Werte entfernt | E2E, `make e2e-embedded` | alte Freigabe wirkt nach dem Verfall |
| S15 | `QUE-E2E-023`: Mandant während `APPLYING` gesperrt | keine Änderung, danach genau einmal fortgesetzt | E2E, `make e2e-embedded` | Lauf beginnt von vorn |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Abgleich und Bericht | S1 bis S5 |
| DoD Schwellen und Verschwinden | S6 bis S11 |
| DoD Zeit und Wiederanlauf | S12 bis S15 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und der Teil von
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit dem Quellenlauf liegt in
`done/`.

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

- `QUE-E2E-007` und `QUE-E2E-023` brauchen eine Fehlerinjektion in der Planung und beim Anwenden — **Ausgang:** bei der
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
