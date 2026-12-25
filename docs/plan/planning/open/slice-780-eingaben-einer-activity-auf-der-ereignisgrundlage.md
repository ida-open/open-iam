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

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 b), Nr. 4 a) (5) „Activity“ und Nr. 4 b) · `SPEC-441` Nr. 4 f) (3) ·
`SPEC-124` — im Slice nicht geändert; zwei Sätze legt der Architect vorher fest (§4).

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

**Schnitt** (2026-12-25): die Zellen O7 und O15 aus
[slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md), das nicht auf die Ausführung von Activities
warten soll.

**Ist:** Den Beleg an der Version schreibt `execute` mit
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B7), der auch die Schreibung einer anderen Instanz
als fremd liest. An der eigenen verlangen beide Kandidaten einen Feldbeleg; eine solche Position endet mit
`PROVENANCE_MISSING`.

**Offene Fragen an den Architect** ([Planreview](../../../reviews/2026-12-25-slice-780-plan-review.md), F-1 und F-2;
Startbedingung):

1. Woraus bestimmt der Kern die Eingänge einer Activity, und wann ist eine Änderung nicht feststellbar? Empfehlung: aus
   der gebundenen Definition und den Versionen, ohne neuen Speicher; eine Lesung über eine Relation ist nicht
   feststellbar.
2. Was gilt, wenn der Befehl einer Activity ohne Wirkung bleibt? Empfehlung: ein Eintrag in `originalState` mit `open`,
   allein wenn O an der Position nicht den Wert der gesperrten Version trägt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ausführung von Activities und kein Schreiben des Belegs —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- Keine anderen offenen Positionen und keine Ausgänge —
  [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und [slice-648](slice-648-entzug-im-zweifel.md).
- Keine Feststellung an berechneten Attributen —
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md). Bis dahin gilt ein Parameter, der eines
  liest, als nicht feststellbar.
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

- [ ] **Eingaben:** Ohne fremde Änderung an Position, Parametern und Weg lesen beide Kandidaten den Wert der Activity;
      mit einer ist die Position offen, ohne Feststellung fehlt die Herkunft (A2 bis A6, A8, A9).
- [ ] **Ohne Wirkung:** Ein Befehl ohne Wirkung nach einer fremden Änderung hinterlässt einen offenen Eintrag (A7).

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
| `ProcessVersionHistory.kt` | update | eigene Version einer Activity als belegte Tatsache mit ihren Eingängen, für O und N |
| `ProcessStandwahl.kt` | update | Eingänge aus Parametern und Weg der gebundenen Definition |
| Klasse des Abschlusses aus [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md), `OriginalStateRecording.kt` | update | Eintrag bei `NO_EFFECT` (A7) |
| neue Testklasse in `blf-process` | neu | Zellen der Stufe Unit |
| `ProzessEreignisgrundlageDurchstichTest.kt` (aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md)) | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/auftraege-und-warteschlangen.md` | update | Halt mit `PROVENANCE_MISSING`, wenn ein Parameter über eine Relation liest |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 4 Kotlin-Dateien im Hauptquelltext (Schätzung).

**Matrix nach Klassen** (`ObjectChanged.v2`; Regelschritt r1 über `p`, Activity mit Parameter `q`, sie schreibt `s`;
danach liest ein Schritt `s`; U ist die betroffene Person, X unbeteiligt). A1 trägt
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) als B10.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A2 | keine fremde Änderung; eine an einem Attribut, das niemand las | O und N gleich, O trägt den Wert der Activity mit deren Version; kein `PROVENANCE_MISSING` | Unit, E2E | leeres `fields` gilt als fehlende Herkunft; jede fremde Version zählt |
| A3 | U ändert nach dem Ereignis je einzeln: `q`; `p`, auch mit gleichem Regelresultat; `s` vor der Activity; `s` nach ihr; der nächste Befehl ist `END_ASSIGNMENT`, eigener Lauf mit `ASSIGN_ROLE` für U | `s` auf O offen, U hinzugekommen; der Entzug wirkt, keine Rolle für U | Unit; `q` auch E2E | nur die Position zählt; Weg zählt nicht; `s` nach der Activity übersehen; O liest den Wert des Ereignisses |
| A4 | U ändert `q` nach dem Start und vor dem Abschluss; U ändert `q` nach dem Abschluss | offen; nicht offen | Unit | Grenze am Start; Grenze an der gesperrten Version |
| A5 | wie A3 mit X; der nächste Befehl betrifft U nicht als hinzugekommen | N wirkt mit `FOREIGN_CHANGE`, die Urheber der Änderung stehen an der Wirkung | Unit | N verlangt einen Feldbeleg; Urheber fehlen |
| A6 | `q` hat ein eigener `APPLY_COMMAND` geschrieben: auf O bekannt, auf O offen; `q` hat eine frühere Activity geschrieben, mit und ohne fremde Änderung an deren Parameter | bekannt: wie A2; sonst offen, über beide Stufen | Unit | Offenheit endet an der Activity; nur eine Stufe |
| A7 | X setzt `s` auf den Wert, den die Activity danach schreibt (`NO_EFFECT`); dasselbe ohne fremde Änderung | Eintrag mit `open`, `s` offen; ohne sie tragen O und N denselben Wert, kein Eintrag | Unit, E2E | kein Eintrag; Eintrag bei jedem `NO_EFFECT` |
| A8 | kein Beleg einer fremden Änderung, und a) ein Parameter liest über eine Relation, b) die Bedingung von r1, c) ein berechnetes Attribut; d) wie a), aber U hat `s` geändert | a) bis c) `FAILED` mit `PROVENANCE_MISSING`, die Rolle bleibt; d) offen | Unit | gilt als „keine Änderung“; gilt als offen; Relation geht vor festgestellter Änderung |
| A9 | danach schreibt ein `APPLY_COMMAND` `s`; zwei Befehle derselben Activity schreiben `s`; Folgeinstanz liest `s` der Elterninstanz; Bestandsinstanz ohne `originalState` | der Eintrag gilt; der zweite Wert gilt; fremd; `PROVENANCE_MISSING` wie bisher | Unit | Activity überdeckt den Eintrag; erster Wert; Elterninstanz gilt als eigen |

A2 bis A9 folgen den Empfehlungen aus §1. Weicht die Antwort des Architects ab, sind A3 bis A8 dagegen zu lesen.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) „Activity“: Eingänge, ohne, mit, nicht feststellbar | A2; A3, A4, A6; A8 |
| ebenda, neu: Definition als Quelle, Zeitraum, offener Eingang, Urheber für c) | A3 bis A6, A8 |
| ebenda: berechnetes Attribut als Eingang | A8 c); Feststellung: Ausnahme, [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| (5): fremd ist, was nicht diese Instanz schrieb | A3, A9; andere Instanz über `execute`: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B10) |
| b): Urheber über eigene Zwischenschreibungen | A5 |
| (6): Bestand | A9 |
| `SPEC-124`, neu: Eintrag ohne Wirkung | A7 |
| `SPEC-441` Nr. 4 f) (3): Beleg bei `execute` | Ausnahme: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) B7 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht …“, Teil Activity | A3, A5 |
| DoD Eingaben / Ohne Wirkung | A2 bis A6, A8, A9 / A7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) und
[slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) liegen in `done/`. Die Sätze zu
`SPEC-401` Nr. 4 a) (5) „Activity“ und `SPEC-124` (Fragen aus §1) stehen auf `main`. Kein Slice in `in-progress/` nennt
in §3 `ProcessStandwahl.kt`, `ProcessVersionHistory.kt` oder `OriginalStateRecording.kt` (Ort: die Pläne in
`in-progress/`). Das [Planreview](../../../reviews/2026-12-25-slice-780-plan-review.md) ist eingearbeitet, und der
Nutzer gibt den Bau eigens frei. [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) ist kein
Vorgänger.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, und bevor
[slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Eintrag ohne Wirkung (A7) geht als eigener Slice direkt danach.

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
