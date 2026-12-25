# Slice slice-780: Eingaben einer Activity auf der Ereignisgrundlage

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
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 b) und Nr. 4 a) (5) „Activity“ · `SPEC-441` Nr. 4 f) (3) · `SPEC-124` —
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

**Ziel:** Hat eine Activity einen Wert geschrieben, den ein späterer Schritt liest, weiß die Standwahl, ob jemand
anderes ihre Eingaben geändert hat. Ohne fremde Änderung wirkt die gesperrte Version, mit einer gilt die Position als
offen.

**Schnitt** (2026-12-25): O7 und O15 aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md), das
nicht auf die Ausführung von Activities warten soll.

**Ist:** Den Beleg an der Version schreibt `execute` mit
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B7). Die Standwahl liest einen Beleg mit leerem
`fields` nicht; eine solche Position endet mit `PROVENANCE_MISSING`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ausführung von Activities und kein Schreiben des Belegs —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- Keine anderen offenen Positionen und keine Ausgänge —
  [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und [slice-648](slice-648-entzug-im-zweifel.md).
- Kein Stand je eigener Schreibung (`ownWrites`) —
  [slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) (R4).
- Kein Warten auf die Aufgabe eines Vermerks nach einer Schreibung aus einer Activity —
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) (W1).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Eigene Schreibung:** Der Beleg nennt Instanz, Schritt und Befehl; die Standwahl hält die Schreibung der eigenen
      Instanz und die einer anderen auseinander (O15).
- [ ] **Eingaben:** Die Position ist ohne fremde Änderung an Parametern und Weg die gesperrte Version, mit einer offen
      und ohne Feststellung ohne Herkunft (O7).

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
| `ProcessVersionHistory.kt`, `ProcessStandwahl.kt` in `blf-process` | update | Beleg mit leerem `fields` lesen; Parameter und Weg der Activity auf fremde Änderungen prüfen |
| `ObjectProcessObjectCommands.kt` in `blf-engine` | update, soweit nach [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) nötig | `execute` nennt seine Instanz auch unter einem anderen Auslöser |
| neue Klasse für O7 und O15 in `blf-process` (Tests) | neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 5 Kotlin-Dateien.

**Matrix nach Klassen** (Nummern aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O7 | Activity: Eingabe ohne fremde Änderung; mit; nicht feststellbar | gesperrte Version; offen; `PROVENANCE_MISSING` | Unit, E2E | je Ausgang ein anderer; nur die Position, nicht Parameter und Weg zählen |
| O15 | `execute` aus einer Activity und unter einem anderen Auslöser schreibt eine Objektversion; danach liest ein Schritt die Position; eine andere Instanz schrieb sie so | `processWrite` mit Instanz-, Schritt- und Befehlskennung, `fields` leer; O7 gilt; die der anderen Instanz ist fremd | Unit, E2E | Beleg ohne `instanceId`; leeres `fields` gilt als Feldbeleg oder als fehlende Herkunft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) „Activity“ | O7 |
| (5): fremd ist, was nicht diese Instanz schrieb | O7, O15; ohne Activity: Ausnahme, [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) O12 |
| `SPEC-441` Nr. 4 f) (3): `processWrite` bei `execute`, auch unter einem anderen Auslöser | O15; Schreiben aus der Activity: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) B7 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht, getilgt, pseudonymisiert …“ (`make test`, `make e2e-embedded`), Teil Activity | O7 |
| DoD Eigene Schreibung / Eingaben | O15 / O7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) liegen in `done/`. Kein Slice in `in-progress/`
nennt in §3 `ProcessStandwahl.kt` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses Slice liegt unter
`docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, und bevor
[slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): O15 geht als eigener Slice voraus; der Beleg ist ohne die Eingaben prüfbar.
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

- Zwischen [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) und diesem Slice endet ein Prozess,
  dessen Entzug einen von einer Activity geschriebenen Wert liest, mit `PROVENANCE_MISSING`. Kein Recht entsteht, der
  Entzug bleibt aus; kein Release liegt dazwischen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`, `blf-engine`
und die Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
