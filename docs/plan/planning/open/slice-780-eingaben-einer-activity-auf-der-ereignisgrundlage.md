# Slice slice-780: Eingaben einer Activity auf der Ereignisgrundlage

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice liegt vor dem
ersten Release in `done/`; `wave-004-kern` schließt ohne ihn, und er wartet nicht auf deren Closure.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 b), Nr. 4 a) (1), (4) und (5), Nr. 4 b) und k) (5) · `SPEC-441` Nr. 4 f) (3)
· `SPEC-124` · `SPEC-456` Nr. 5 a) — gelesen, nicht geändert.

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
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md),
das nicht auf die Ausführung von Activities
warten soll.

**Ist:** Den Beleg an der Version schreibt `execute` mit
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B7), der auch die Schreibung einer anderen Instanz
als fremd liest. An der eigenen verlangen beide Kandidaten einen Feldbeleg; eine solche Position endet mit
`PROVENANCE_MISSING`. Lässt ein Befehl der Activity eine genannte Position unverändert, hinterlässt er keine Spur, und O
behält den Wert davor.

**Entscheidungen des Architects** (zum [Planreview](../../../reviews/2026-12-25-slice-780-plan-review.md), F-1 und
F-2; der Text steht in der Spezifikation, sein [Review](../../../reviews/2026-12-25-spec-401-activity-review.md) ist
eingearbeitet):

1. **Eingänge:** Was Parameter und Weg lasen, folgt aus der gebundenen Definition, ohne neuen Speicher. Zum Weg zählen
   alle Regeln, über deren Resultat ein `BRANCH` verzweigt, von dem ein Weg zur Activity führt, auch nach einem
   Wegwechsel. Eine Lesung über eine Relation ist nicht feststellbar.
2. **Zeitraum:** Es zählen fremde Änderungen nach dem Ereignis und vor dem Befehl. Ändert jemand `s` danach, bleibt `s`
   auf O bekannt und trägt den Wert nach dem Befehl der Activity; sonst würde im Zweifel ein Recht entzogen, das bei
   sofortiger Verarbeitung bliebe.
3. **Befehl ohne Änderung:** Jede genannte, unveränderte Position erhält einen Eintrag in `originalState`, auch wenn
   derselbe Befehl ein anderes Attribut ändert. Er nennt die Version; ob die Position offen ist, bestimmt der lesende
   Schritt.

**Hingenommen:** Ändert jemand einen Eingang nach dem Start und vor dem Abschluss, gilt die Position als offen, obwohl
die Activity den früheren Wert las. Folge ist höchstens ein Entzug im Zweifel oder ein Halt, nie ein Recht. Der Halt bei
einem Wert über eine Relation bleibt; der Ausweg steht in der Anwenderdokumentation (§3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ausführung von Activities und kein Schreiben des Belegs —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- Keine anderen offenen Positionen und keine Ausgänge —
  [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)
  und [slice-648](../done/slice-648-entzug-im-zweifel.md).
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
      mit einer ist die Position offen, ohne Feststellung fehlt die Herkunft (A2 bis A6, A8, A9, A11 bis A14,
      A16; A15 und A17 mit dem Träger aus §3). Die Anwenderdokumentation nennt den Halt und den Ausweg.
- [ ] **Ohne Änderung:** Eine genannte Position, die der Befehl unverändert ließ, steht mit ihrer Version in
      `originalState` und folgt derselben Regel wie eine geänderte (A7).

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
| `ProcessDecisionBasis.kt` | update | `ownOverlays` nennt die Position mit der Version nach dem Befehl (A13) |
| Klasse des Abschlusses aus [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md), `OriginalStateRecording.kt` | update | Eintrag je genannter, unveränderter Position (A7) |
| neue Testklasse in `blf-process` | neu | Zellen der Stufe Unit |
| `ProzessEreignisgrundlageDurchstichTest.kt` (aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)) | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/auftraege-und-warteschlangen.md` | update | Halt mit `PROVENANCE_MISSING` und Ausweg, Wortlaut unten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 5 Kotlin-Dateien im Hauptquelltext (Schätzung).

**Text für die Anwenderdokumentation**, den dieser Slice liefert:

> Liest ein Parameter einer Activity einen Wert über eine Relation oder ein berechnetes Attribut, oder verzweigt der
> Prozess vorher über eine Regel, die das tut, kann ein späterer Schritt eine Angabe, die diese Activity geschrieben
> hat, unter Umständen nicht verwenden: Die Instanz endet dann mit `FAILED`, und ein Entzug in diesem Schritt bleibt
> aus. Übernehmen Sie den Wert vorher mit `APPLY_COMMAND` in ein Attribut des auslösenden Objekts, und lesen Sie dieses
> im Parameter und in der Regel.

**Matrix nach Klassen** (`ObjectChanged.v2`; Regelschritt r1 über `p`, Activity mit Parameter `q`, sie schreibt `s`;
danach liest ein Schritt `s`; U ist die betroffene Person, X unbeteiligt). A1 trägt
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) als B10, A10 (ein berechnetes Attribut liest `s`)
trägt [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) als C20. Dieser Slice ersetzt die
Erwartung der Gegenprobe zu B10 „die eigene Activity schrieb die Position“ durch A2 bis A8: Ohne fremde Änderung ist die
Position dort bekannt. A11 liegt hier, wenn
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
vorher in `done/` liegt; sonst trägt
er A11.

A15 und A17 brauchen das Auslassen und gehen mit A11: Sie trägt der Slice, der von diesem und
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) als Zweiter baut.
A15 braucht
außerdem den Vergleich ausgerechneter Werte aus
[slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md);
liegt der noch nicht in `done/`, trägt
slice-787 die Zelle. A16 bleibt hier. In den Zellen zum Vergleich ist `s` `DETERMINISTIC`, K1 der ältere, K2 der
neuere `MAC`-Schlüssel; der lesende Schritt verwendet `exists(s)`, nicht `eq`, sofern die Zelle nichts anderes nennt.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A2 | keine fremde Änderung; eine an einem Attribut, das niemand las | O und N gleich, O trägt den Wert der Activity mit deren Version; kein `PROVENANCE_MISSING` | Unit, E2E | leeres `fields` gilt als fehlende Herkunft; jede fremde Version zählt |
| A3 | U ändert nach dem Ereignis und vor dem Befehl je einzeln: `q`, auch hin und zurück; `p`, auch mit gleichem Regelresultat; `s`; nächster Befehl `END_ASSIGNMENT`, eigener Lauf mit `ASSIGN_ROLE` für U; weiterer Lauf: U ändert `p`, r1 läuft, ein eigener Schritt setzt `p` auf ein Literal, danach verzweigt `BRANCH` über r1 zur Activity | `s` auf O offen, U hinzugekommen; der Entzug wirkt, keine Rolle für U; im weiteren Lauf `s` offen | Unit; `q` auch E2E | nur die Position zählt; Weg zählt nicht; allein der Wertvergleich zählt; O liest den Wert des Ereignisses; allein die Version vor dem Befehl zählt |
| A4 | U ändert a) `q` nach dem Start und vor dem Abschluss; b) `q` nach dem Abschluss; c) `s` nach dem Abschluss, je einmal mit einem Wert der Activity, nach dem der Entzug eintritt und nach dem er ausbleibt; d) ohne fremde Änderung setzt ein eigener `APPLY_COMMAND` `q` nach dem Abschluss auf einen anderen Wert | a) offen; b) bekannt; c) bekannt, der Entzug tritt allein im ersten Fall ein und ohne `REVOKED_IN_DOUBT`; d) `s` bekannt, O und N gleich | Unit; `s` auch E2E | Grenze am Start; Grenze an der gesperrten Version; `s` gilt als offen; O liest `s` am gesperrten Stand; O von heute statt O vor dem Befehl |
| A5 | wie A3 mit X; der nächste Befehl betrifft U nicht als hinzugekommen | N wirkt mit `FOREIGN_CHANGE`, die Urheber der Änderung stehen an der Wirkung | Unit | N verlangt einen Feldbeleg; Urheber fehlen |
| A6 | `q` hat ein eigener `APPLY_COMMAND` geschrieben: auf O bekannt, auf O offen; `q` hat eine frühere Activity geschrieben, mit und ohne fremde Änderung an deren Parameter | bekannt: wie A2; sonst offen, über beide Stufen | Unit | Offenheit endet an der Activity; nur eine Stufe |
| A7 | a) X setzt `s` vorher auf den Wert, den die Activity schreibt; b) `s` unverändert, U ändert `q`, und die Activity schreibt deshalb den alten Wert; c) wie b), derselbe Befehl ändert ein anderes Attribut; d) keine fremde Änderung | je ein Eintrag mit `commandId`, Version nach dem Befehl und den Urhebern der Wirkung, ohne `adoptedCauses`; a) bis c) offen, in b) und c) wirkt der Entzug; d) O und N gleich | Unit; b) auch E2E | kein Eintrag; Eintrag allein bei `NO_EFFECT`; Eintrag allein bei abweichendem Wert; Eintrag gilt ohne Prüfung der Eingänge |
| A8 | kein Beleg einer fremden Änderung, und a) ein Parameter liest über eine Relation, b) die Bedingung von r1, c) ein berechnetes Attribut; d) wie a), aber U hat `s` geändert | a) bis c) `FAILED` mit `PROVENANCE_MISSING`, die Rolle bleibt; d) offen | Unit | gilt als „keine Änderung“; gilt als offen; Relation geht vor festgestellter Änderung |
| A9 | danach schreibt ein `APPLY_COMMAND` `s`; zwei Befehle derselben Activity schreiben `s`; Folgeinstanz liest `s` der Elterninstanz; Bestandsinstanz ohne `originalState` | der Eintrag gilt; der zweite Wert gilt; fremd; `PROVENANCE_MISSING` wie bisher | Unit | Activity überdeckt den Eintrag; erster Wert; Elterninstanz gilt als eigen |
| A11 | ein früherer Schritt ließ `s` aus (`omitted`), danach schreibt eine Activity `s`, `q` unverändert | die Auslassung gilt für `s` nicht mehr; `s` ist offen, wenn O dort vorher einen anderen Wert trug | Unit | letzter Eintrag `omitted` gilt weiter |
| A12 | die Definition verzweigt vor der Activity über r1 und r2; U ändert die Angabe von r2; r2 liegt a) auf einem Weg zur Activity, b) hinter ihr | a) offen; b) bekannt | Unit | allein die gelaufenen Regeln zählen; jede Regel der Definition zählt |
| A13 | eine Regel liest `s` von O | `processBasis.ownOverlays` nennt `s` mit der Version nach dem Befehl | Unit | allein Einträge stehen darin |
| A14 | `APPLY_COMMAND` übernimmt einen Wert über eine Relation nach `q`, die Activity liest `q` und schreibt `s`; keine fremde Änderung | `s` ist bekannt, der nächste Schritt wirkt | Unit, E2E | die Relation hinter `q` macht `s` nicht feststellbar |
| A15 | wie A11, U ändert die Quelle von `s`, ein früherer Schritt lässt `s` aus; O trägt den ausgerechneten Wert, das Objekt den der Ereignisversion; danach schreibt die Activity `s`, ihre übrigen Eingänge sind unverändert; der Schlüssel der gespeicherten Form ist zwischen Ereignis und Lesen vernichtet | `s` offen | Unit | nicht entscheidbar gilt als gleich |
| A16 | niemand schreibt vor dem Befehl `s` oder einen anderen Eingang; der Schlüssel von `s` ist vernichtet; U ändert allein `p`, das der lesende `BRANCH` neben `s` liest | `s` bekannt, O wirkt nach c); kein `REVOKED_IN_DOUBT`, kein `PROVENANCE_MISSING` | Unit | der Vergleich läuft auch bei derselben Version |
| A17 | O und N sind gleich, der Schritt schriebe `s` zum eigenen Vorteil von U, der das Ereignis auslöste, und wird ausgelassen; niemand ändert danach etwas; die Activity schreibt `s`; der nächste Befehl liest `s` und nennt U ohne Vorteil und ist kein Entzug; ein Entzug steht dahinter noch aus | `s` offen, U nicht hinzugekommen; N wirkt, kein `FAILED` | Unit | der Unterschied zählt nicht, O wirkt; die Urheber des Ereignisses gelten als hinzugekommen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (1): Eintrag aus dem Abschluss | A7 |
| (4): Position aus einer Activity | Ausnahme: [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) (C20) |
| (5) „Activity“: Eingänge; ohne fremde Änderung | A2, A14 |
| ebenda, Was Parameter und Weg lasen | A3, A12 |
| ebenda, Zeitraum | A4 |
| ebenda, Fremd geändert | A3, A4 d), A6 |
| ebenda, Nicht feststellbar | A8; berechnetes Attribut als Eingang, Feststellung: Ausnahme, [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) (C19) |
| ebenda, Kandidat N; Urheber für c) | A2, A5 |
| (5): fremd ist, was nicht diese Instanz schrieb | A3, A9; andere Instanz über `execute`: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B10) |
| b): Urheber über eigene Zwischenschreibungen | A5 |
| (6): Bestand | A9 |
| k) (5): Befehl einer Activity nach dem Auslassen | A11 |
| `SPEC-124`: Eintrag einer Activity | A7 |
| `SPEC-456` Nr. 5 a) | A13 |
| `SPEC-441` Nr. 4 f) (3): Beleg bei `execute`; Schreibung einer anderen Instanz | Ausnahme: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) B7; B10 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht …“, Teil Activity | A3, A5 |
| `SPEC-401` Nr. 4 a) (8) an „Fremd geändert“: dieselbe Version; nicht entscheidbar | A16; A15 |
| (5) Satz 1 und 2: ausgelassener Befehl ohne fremde Änderung | A17 |
| DoD Eingaben / Ohne Änderung | A2 bis A6, A8, A9, A11 bis A14, A16; A15 und A17 mit ihrem Träger / A7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) und
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)
liegen in `done/`. Die Texte des Architects zu
`SPEC-401` Nr. 4 a) (1), (4), (5) und k) (5), `SPEC-124`, `SPEC-441` Nr. 4 f) (3) und `SPEC-456` Nr. 5 a) stehen auf
`main`; erfüllt am 2026-12-25. Der Text zum Vergleich zweier Werte (`SPEC-401` Nr. 4 a) (8)) steht auf `main`. Kein
Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessVersionHistory.kt` oder `OriginalStateRecording.kt`
(Ort: die Pläne in `in-progress/`). Das [Planreview](../../../reviews/2026-12-25-slice-780-plan-review.md) ist
eingearbeitet, und der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-297 und
slice-641. [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) ist kein Vorgänger.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor das erste Release erscheint, und bevor
[slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Eintrag ohne Änderung (A7) geht als eigener Slice direkt danach.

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

- Ein Eingang der Activity ist ein pseudonymisiertes Attribut, und der Vergleich zwischen O und der Objektversion vor
  dem Befehl ist nicht entscheidbar (`SPEC-238` Nr. 1), etwa weil ein Schlüssel vernichtet ist. — **Ausgang:**
  entschieden, `SPEC-401` Nr. 4 a) (8); Zellen A15 und A16.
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
