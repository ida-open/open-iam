# Slice slice-653: Stand je eigener Schreibung an der Instanz festhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 3

**Berührte Spec-Stellen:** `SPEC-124` (`startRevision`, `ownWrites`) · `SPEC-386` Nr. 6 und Nr. 9 a) (1) — gelesen,
nicht geändert.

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

**Ziel:** Eine Instanz hält fest, welchen Stand der Rechtezähler bei ihrer Anlage hatte und welche Stellen sie selbst
mit welchem Stand schrieb. Daran unterscheidet [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md)
eine fremde Änderung von der eigenen Schreibung des Prozesses.

**Warum ein eigener Slice:** Beide Felder gelten nur zusammen und nur vollständig. Fehlt die Schreibung einer Activity
in der Liste, gilt sie als fremd, und ein Entzug im Zweifel wirkt ohne Grund. Der Slice liegt deshalb nach
[slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md), der eine Activity ihrer Instanz zuordnet,
und schreibt alle Arten in einem Zug.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Spalten und keine Form der Felder —
  [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md).
- Keine Auswertung der Felder —
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md).
- Kein Nachtrag für Instanzen, die ohne die Felder begannen: `SPEC-124` ergänzt sie nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Anlage:** Jede neue Instanz, auch eine Folgeinstanz, führt `startRevision` und eine leere Liste `ownWrites`.
- [ ] **Schreibung:** Jeder Befehl der Instanz, auch der einer Activity, hält je geänderter Stelle deren Stand im selben
      Commit fest.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessCommands.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt` | update | geänderte Stellen und Stand eines Befehls, auch über `execute` |
| Ergebnis eines Prozessbefehls in `blf-api`, `tools/repo/ports/signaturstand.txt` | update | beides an den Prozesskern; bestehende Aufrufformen bleiben |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt`, `ProcessCommandStep.kt`, `ProcessTransitions.kt` | update | Anlage samt Folgeinstanz; Einträge im Commit des Schritts |
| `ObjectProcessObjectCommandsTest.kt`; neue Klasse für R1 bis R4 in `blf-process` | update / neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 10 Kotlin-Dateien, vier Zellen.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R1 | neue Instanz über Ereignis und als Folgeinstanz; danach steigt der Rechtezähler | `startRevision` ist der Stand der Transaktion, die die Instanz anlegt; `ownWrites` leer, auch wenn die der Elterninstanz es nicht ist | Unit, E2E | Stand des ersten Schritts; Stand oder Liste der Elterninstanz |
| R2 | je Befehl: `UPDATE_OBJECT` mit anderem Wert, mit `sameValue`, `NO_EFFECT` ohne Änderung; `CREATE_OBJECT`; `CREATE_RELATION`, `DELETE_RELATION`; `DELETE_OBJECT` mit zwei Relationen; auch an einem anderen Objekt | je geänderter Stelle ein Eintrag mit dem Stand der Transaktion; bei `NO_EFFECT` keiner; bei der Anlage das Bestehen und jedes nicht berechnete Attribut des Typs, auch ohne Wert; beim Löschen beide Relationen | Unit | je Art: sie fehlt; allein das auslösende Objekt zählt; Stand vor der Transaktion |
| R3 | dieselbe Stelle zweimal geschrieben; Rollback und neuer Versuch; Replay; Instanz, die ohne die Felder begann | beide Stände stehen; genau ein Eintrag je festgeschriebener Schreibung; die Felder bleiben ohne Wert | Unit | der jüngere ersetzt den älteren; Eintrag in eigener Transaktion; Bestand wird ergänzt |
| R4 | eine Activity schreibt über `execute` ein Attribut, dasselbe mit `sameValue`, und eine Relation | je Stelle ein Eintrag in `ownWrites` mit dem Stand der Transaktion | Unit | allein `APPLY_COMMAND` schreibt Einträge |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-124`: `startRevision` ist der Stand der anlegenden Transaktion; eine neue Instanz beginnt mit leerer Liste | R1 |
| `SPEC-124`: je Stelle, auch mit `sameValue`; Relation beim Löschen; Bestehen und nicht berechnete Attribute bei der Anlage; Stand der Transaktion | R2 |
| `SPEC-124`: auch aus einer Activity | R4 |
| `SPEC-124`: im selben Commit; niemand ergänzt die Felder | R3 |
| `SPEC-124`: fehlt eines, gilt der Beleg nicht; `blockWaits` | Ausnahme: [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B5, T2 |
| `SPEC-386` Nr. 9 a) (1): Form der Stelle | R2 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function | Ausnahme: Keine Zeile prüft das Schreiben allein; Speicherung [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) S7, Wirkung nach der Tabelle in §1 von [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| DoD Anlage / Schreibung | R1, R3 / R2 bis R4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet;
[slice-641](../in-progress/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
[slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) liegen in `done/`, damit auch
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) und
[slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md), und kein Slice in `in-progress/` nennt
in §3 `ObjectProcessObjectCommands.kt` oder `ProcessKernel.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) beginnt, und vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Eine Activity schreibt über einen Weg, der ihre Instanz nicht kennt; der
  Architect entscheidet, wo die Stelle festgehalten wird.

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

- Die Liste wächst mit jeder Schreibung der Instanz. Der Slice misst die größte Liste der E2E-Fälle und nennt sie in §7
  — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-process` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
