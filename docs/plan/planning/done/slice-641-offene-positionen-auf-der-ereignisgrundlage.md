# Slice slice-641: Offene Positionen auf der Ereignisgrundlage behandeln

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
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (5), c), d), f) und g) · `SPEC-123` · `SPEC-124` · `SPEC-386` Nr. 6 —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-641)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich ein Wert auf der Ereignisgrundlage O nicht mehr bilden, weil jemand anderes eine Eingabe
gelöscht oder verändert hat, gilt die Position als offen. Der gesperrte Stand N wirkt dann, wenn er entzieht oder
niemand Hinzugekommenes betroffen ist. Sonst endet die Instanz ohne Wirkung, und eine Folgeinstanz prüft neu.

**Ist:** Nach [slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) endet
jede Instanz
mit nicht mehr lesbarer Eingabe mit `PROVENANCE_MISSING`, auch wenn N nur entziehen würde.

**Schnitt** (2026-12-25): Die Eingaben und Schreibungen einer Activity (früher O7 und O15) gehen an
[slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md).
Sie brauchen eine ausführbare Activity; der
Rest wartet darauf nicht.

Die pseudonymisierten Werte (O2 bis O4, O6, O14) gehen nach dem
[Planreview](../../../reviews/2026-12-25-slice-641-plan-review.md) (F-1) an
[slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine pseudonymisierten Werte auf O (O2 bis O4, O6, O14) —
  [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md);
  sie brauchen den Vergleich aus
  [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
  Bis dahin ist ein solcher Vergleich
  `EVALUATION_ERROR` und die Position offen.
- Kein Beleg einer Schreibung über `execute` —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) (B7).
- Keine Activity als Eingabe —
  [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md).
  Bis dahin endet eine Position mit einer
  solchen Herkunft wie heute mit `PROVENANCE_MISSING`.
- Kein Entzug aus einem möglichen Weg von O —
  [slice-648](../open/slice-648-entzug-im-zweifel.md); bis dahin endet dieser
  Fall wie der dritte Ausgang, also ohne Wirkung.
- Keine berechneten Attribute auf O, auch kein getilgter berechneter Wert —
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Erkennen:** Eine nicht mehr gleich lesbare Eingabe und eine gescheiterte Auswertung machen die Position
      offen; ohne fremde Änderung ist keine offen. Eine fehlende Herkunft gilt nicht als offen (O17).
- [x] **Ausgang:** N wirkt in den Fällen aus (5); sonst `FAILED` mit `PROVENANCE_MISSING` und, wenn eine
      hinzugekommene Identität betroffen ist, mit Folgeinstanz.
- [x] **Übernommene Angaben:** `adoptedCauses` zählt bei der Frage, wer hinzugekommen ist, und nur dort.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessStandwahl.kt`, `ProcessVersionHistory.kt`, `CheckedProcessCandidate.kt`, `OpenRoutes.kt` | update / neu | offen getrennt von fehlender Herkunft, Wahl, Suche |
| `OriginalStateRecording.kt`, `OriginalStateValues.kt` | update | `open` im Eintrag (O5, O16) |
| `ProcessCommandStep.kt`, `ProcessKernel.kt` | update | `FAILED` mit Folgeinstanz; das Anlegen liegt außerhalb von `ProcessKernel`, um die Größe des Kerns zu begrenzen |
| `ProcessOpenPositionTest.kt` | neu | Zellen der Stufe Unit |
| `StandwahlFixture.kt` | update | Korrelationen vor der Instanz in der Sperrfolge beobachten |
| `ProcessOriginalStateRecordingTest.kt` | update | geänderter Ausgang bei offener Position |
| `ProzessEreignisgrundlageDurchstichTest.kt` | update | Zellen der Stufe E2E, statt in `ProzessStandwahlPostgresTest.kt` |
| `docs/user/auftraege-und-warteschlangen.md`, `docs/user/regelpakete.md` | update | Prozesse, die mit `PROVENANCE_MISSING` enden, und ihre Folgeinstanz |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 13 Kotlin-Dateien; Hauptcode in 8.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | über einen Pfad gelesenes Objekt gelöscht | offen | Unit, E2E | O behält den alten Wert oder liest „fehlt“ |
| O5 | erneute Auswertung scheitert; benötigte Eingabe ist selbst offen: N schreibt aus der offenen Position weiter, ein dritter Schritt liest die Kopie | offen; der Eintrag der Kopie nennt `open` | Unit | Fehler beendet den Schritt; Offenheit geht über den Eintrag verloren |
| O8 | offen, N ist `END_ASSIGNMENT` bzw. `DELETE_RELATION` | N wirkt | Unit, E2E | Instanz hält |
| O9 | offen, weder N noch ein möglicher nächster Befehl von O betrifft eine hinzugekommene Identität; der mögliche Befehl liegt je hinter `BRANCH`, Warteschritt und `EMIT_EVENT`; Gegenprobe: Er betrifft eine | N wirkt mit `FOREIGN_CHANGE`; Gegenprobe wie O11 | Unit, E2E | nur der Befehl von N wird geprüft; nur ein Ziel des `BRANCH`; Suche endet am `EMIT_EVENT` |
| O10 | wie O9, aber a) der N-Zweig ist nach e) gesperrt; b) das Feld mit der Identität liest die offene Position, und es gibt eine hinzugekommene | N wirkt nicht; a) ohne, b) mit Folgeinstanz, sonst wie O11 | Unit | Sperre entfällt; Identität gilt als nicht betroffen |
| O11 | offen, eine hinzugekommene Identität ist betroffen: a) Auslöser belegt, b) nicht belegt, c) Vorbereitung weist N mit `OWN_ADVANTAGE_REJECTED` ab, d) zu diesem Ereignis besteht schon eine Folgeinstanz | `FAILED` mit `PROVENANCE_MISSING`, keine Wirkung; a) und c) genau eine Folgeinstanz im selben Commit, vom Audit genannt, Korrelationen vor der Instanz gesperrt; b) keine; d) keine zweite | Unit; a) auch E2E | N wirkt; Rückgriff auf O; Folgeinstanz fehlt, entsteht doppelt oder in eigenem Commit |
| O12 | U ändert `s`, der Prozess kopiert `s` nach `c`; dasselbe, wenn ein Dritter `c` vorher setzt und die Schreibung ohne Wirkung bleibt; ein Schritt liest `c` | U zählt beide Male als hinzugekommen, die Rolle endet; `adoptedCauses` geht nicht in die Prüfung auf eigene Vorteile ein | Unit, E2E | Feld wird nicht gelesen; es zählt auch für O |
| O13 | keine fremde Änderung nach dem Ereignis | keine Position offen, O und N gleich | Unit | jede Eingabe über einen Pfad gilt als offen |
| O16 | N führt einen `UPDATE_OBJECT` aus, und offen ist, was O schrieb: a) O erreicht ihn nur bei einem der möglichen Werte; b) das Feld mit dem Objekt liest eine offene Position; c) wie a), aber O trägt den Wert dort schon; d) O erreicht den Schritt auf beiden Wegen, sein Feld liest mit `coalesce` ein `result`, das nur einer ausführt. Ein späterer Schritt liest die Position | a), b) und d) Eintrag `open`, Position offen; c) Eintrag mit Wert, nicht offen, kein Entzug im Zweifel; a) und c) mit den Urhebern beider Wege. An einem pseudonymisierten Attribut gilt c) erst mit [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md); bis dahin ist die Position offen | Unit | Eintrag ohne Wert; O liest den Wert des Ereignisses; c) gilt als offen; Urheber eines Wegs fehlen; Wert des zuerst besuchten Wegs |
| O17 | eigene Version ohne Eintrag; Eintrag außerhalb der belegten Versionen; N wäre `END_ASSIGNMENT` | `FAILED` mit `PROVENANCE_MISSING`, die Rolle bleibt, keine Folgeinstanz | Unit | fehlender Beleg gilt als offen |
| O18 | a) viele aufeinanderfolgende `BRANCH`, die von der offenen Position abhängen und jeweils wieder zusammenlaufen; b) ein Befehl, dessen Identität je Weg verschieden ist, eine davon hinzugekommen; c) ein Feld liest ein `result`, das kein möglicher Weg ausführt | a) jeder Schritt höchstens einmal besucht, jeder mögliche nächste Befehl gefunden; b) gilt als betroffen, N wirkt nicht; c) das Resultat fehlt und ist nicht offen | Unit | Suche je Weg; allein der erste Weg zählt; ein nie ausgeführtes Resultat gilt als offen |

O16 d) und O18 c): Die Auswertung ist gestellt, solange
[slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md)
nicht auf `main` liegt. Wer von beiden als Zweiter auf `main` geht, ergänzt O16 d) mit der echten Engine.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) Satz 1: ohne fremde Änderung keine offene Position | O13 |
| (5): fremd ist, was nicht diese Instanz schrieb | O12; Schreibung einer Activity: Ausnahme, [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) |
| (5): Neuberechnung, Aktivierung, Feststellung an berechneten Attributen | Ausnahme: [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| (5): über eine eigene Schreibung übernommene Änderungen samt Weg, auch bei `NO_EFFECT` | O12 |
| (5) „Offen“: gelöscht, Eingabe selbst offen, Auswertung scheitert | O1, O5, O16 |
| (5) „Offen“: offener Weg, offenes Objekt, gleicher Wert | O16 |
| (5) „Mögliche Wege“: einmaliger Besuch, Regelresultat nur auf einem Weg | O9 und O18 für die Betroffenheit auch über `EMIT_EVENT` hinweg, O16 d) für das Regelresultat; allein die Suche nach einem Entzug hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`: Ausnahme, [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| `SPEC-124`: `value` bei offenem Weg | O16 |
| (5) „Offen“: pseudonymisiert, Schlüssel vernichtet; `PSEUDONYMIZATION_UNAVAILABLE` | Ausnahme: [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) (O2 bis O4) |
| (5) „Offen“: berechnetes Attribut aus einer offenen Position | Ausnahme: [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) (C17) |
| (5): Suche nach möglichen Wegen | O9, O18 |
| (1) und g): fehlender Beleg ist nicht offen | O17 |
| (5) „Offen“: getilgter berechneter Wert | Ausnahme: [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); Tilgung baut [slice-584](../open/slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) |
| (5) „Activity“ | Ausnahme: [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) |
| `SPEC-441` Nr. 4 f) (3): `processWrite` bei `execute` | Ausnahme: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) (B7, B10) |
| (5) erster Ausgang | O8, O9, O10 |
| (5) zweiter Ausgang | Ausnahme: [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| (5) dritter Ausgang, auch nach Abweisung; Folgeinstanz mit dem Commit von `FAILED` | O11 |
| (2) letzter Satz; `PSEUDO-E2E-024` (f) | Ausnahme: [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) (O6, O14) |
| `SPEC-123`: `followUpInstanceId` am Commit von `FAILED` | O11 |
| `SPEC-124`: `adoptedCauses` zählt allein für c) | O12 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht, getilgt, pseudonymisiert …“ (`make test`, `make e2e-embedded`) | O1, O5, O8, O9, O11; „pseudonymisiert“ [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md); Activity [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md); Ausgang „möglicher Entzug von O“ [slice-648](../open/slice-648-entzug-im-zweifel.md); „getilgt“ [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „U ändert `s` nach dem Auslöser …“ | O12 bei direkter Lesung; über ein berechnetes Attribut [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| DoD Erkennen / Ausgang / Übernommene Angaben | O1, O5, O13, O16 bis O18 / O8 bis O11, O18 / O12 |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessOriginalStateRecordingTest` „eine eigene Version ohne Eintrag und ein Eintrag nach dem gesperrten Stand sind offen“ | `ProcessOriginalStateRecordingTest` „eine eigene Version ohne Eintrag und ein Eintrag nach dem gesperrten Stand bleiben unbelegt“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) liegt in `done/`.
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) und
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) liegen auf `main`. Der
Text des Architects zu O16 und O18 (`SPEC-401` Nr. 4 a) (5), `SPEC-124`) steht seit dem 2026-12-25 auf `main`. Kein
Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die
Pläne in `in-progress/`), namentlich [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-648](../open/slice-648-entzug-im-zweifel.md),
[slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) und
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md). Das
[Planreview](../../../reviews/2026-12-25-slice-641-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die übernommenen Angaben (O12) gehen als eigener Slice danach, vor
  [slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md).
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die (5) nicht nennt; der Architect entscheidet.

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

- Die Suche nach möglichen nächsten Befehlen wächst mit der Zahl der `BRANCH`. Die Rückprüfung nennt die Zahl der
  Schritte im größten zulässigen Prozess — **Ausgang:** entfallen. Die Prozessdefinition legt keine eigene Höchstzahl
  fest. O18 a) prüft 74 Schritte mit 18 Verzweigungen und 36 verschiedenen Regeln auf den beiden Zweigen.
  Jede dieser Regeln wird beim Zusammenlauf genau einmal ausgewertet.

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

**2026-12-27** · [Review](../../../reviews/2026-12-27-slice-641.md) F-1 zur direkten Endkante,
[Nachschau](../../../reviews/2026-12-27-slice-641-nachschau.md) mit bestätigter Korrektur,
[Verifikation](../../../reviews/2026-12-27-slice-641-verifikation.md) und
[Validierung](../../../reviews/2026-12-27-slice-641-validierung.md). Die Validierung belegt den Betreiberweg
durch Anleitung und Durchstich. Die persönliche Betreiberabnahme steht aus.

**Läufe** · Auf `9c0f40b6a` bestanden die sechs Fälle der Ereignisgrundlage vor der Übergabe.
Die Verifikation nennt 25 rote Unit-Protokolle und die Gegenproben im Durchstich. Auf `eac172d8b` liefen
`make e2e-embedded`, `make keycloak-e2e-embedded` und `make stempel-check` nacheinander mit jeweils Exit 0.
Alle sechs Fälle liefen. Auf `main` endete `make gates` mit Exit 0.

`make e2e-report` endete auf `eac172d8b` mit Exit 2 bei unveränderter Matrix. Die Verifikation nennt
49 fehlende Szenarionachweise bei 63 Anforderungen, 324 Fälle ohne Szenario und zwei als unausgeführt geführte
Fälle der Auftragssperrfolge. Die sechs Fälle der Ereignisgrundlage tragen technische Kennungen.

**Lerneintrag** · Bei O12 muss der Dritte das Ziel nach der Änderung der Quelle auf den gleichen Wert setzen.
Die Objektversion unterscheidet die wirkungslose Kopie von der wirksamen. Vor der Verarbeitung des Kindes
belegt der Zustand beider Instanzen die Auswahl. Allein V steht am Literal. Die leere Rollenzuordnung belegt
anschließend den Entzug.

Bei O16 darf eine direkte Kante zu `END` beim Bilden der Nachfolger nicht verlorengehen. Sie belegt,
dass ein Weg die Schreibung überspringt. Die Gegenprobe erhält den gleichen Wert auf O und öffnet allein
den abweichenden Wert. [Beleg](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-641.md)
zu `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` für O12.
Die [Gegenprobe](../../../reviews/2026-12-27-slice-641-nachschau.md) zu F-1 belegt die direkte Endkante.
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` bleibt beim Abgleich der ergänzenden Matrix sichtbar.
Die drei Paarungen prüft die Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
