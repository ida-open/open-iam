# Slice slice-642: Urheber über berechnete Attribute zählen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (vierter Bauschritt,
erster Teil)

**Berührte Spec-Stellen:** Ergänzt am 2027-01-01 für §3 B: `SPEC-457` Nr. 2 (Verweis auf den Vorrang der offenen
Position), Nr. 6 a) und i) · `SPEC-401` Nr. 4 a) (3) (nicht ladbarer Stand) und (5) (Vorrang der offenen Position) ·
`SPEC-124` (nicht ladbarer Stand, auch der eines anderen Pakets) · `SPEC-454` Nr. 3 c) · `SPEC-004` h) (Zählung und
Wartezeit ohne Versuch) und j) (Prüfung des letzten Versuchs).
Gelesen, nicht geändert: `SPEC-401` Nr. 4 a) (4) und h) · `SPEC-128` · `SPEC-166` · `SPEC-1000` · `SPEC-461` Nr. 2 a)
und b) · `SPEC-542` Anm. 10 Nr. 7 · `SPEC-041` d) und i) · `SPEC-442` Nr. 1 c) · `SPEC-684`.

**Verantwortlich:** Codex (slice-642)

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wessen Angabe allein in einen Eintrag von O einging, erhält auch über ein daraus berechnetes Attribut keine
Rolle. Und eine Neuberechnung, die ohne Versuch wiederholt wird, ist sichtbar.

**Ist, gelesen am 2027-01-01 auf `a6d4a8a20`.**
`RecordedCauses` in `OriginalStateValues.kt` zählt allein die Urheber der Positionen,
die der Leser unmittelbar liest; `OpenRoutes.kt` und `OpenRevocations.kt` filtern die Einträge an offenen Positionen
daneben selbst nach derselben Regel. `RecalculationRunner` zählt einen Durchlauf ohne Versuch nicht. Er erhält
`ObservabilityPort` schon im Konstruktor, und beide Kompositionen binden ihn.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-642-plan-review.md)): Das Warten auf
die Neuberechnung baut [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
den letzten Ausgang eines
Auftrags speichert vorher [slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md).
Dieser Teil braucht keine und schließt die Sicherheitslücke zuerst: Niemand erhält eine Rolle aus eigener Angabe, auch
ohne Warten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Warten und kein `RECALCULATION_PENDING` —
  [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md).
- Kein eigener Wert berechneter Attribute auf O —
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), weil er die Quellmengen aus
  [slice-581](../open/slice-581-quellmengen-berechneter-werte-fuehren.md) braucht.
  Der Schutz vor einer Rolle aus eigener Angabe
  hängt nicht daran und ist hier vollständig.
- Keine Ausnahme nach zwei Unterschriften — die Auswahl nach `SPEC-402` Nr. 9 baut
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md);
  die Zelle dazu steht dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Urheber:** Die Urheber eines Eintrags zählen für O auch dann, wenn O allein ein daraus berechnetes Attribut
      liest, über jede Stufe (V1 bis V5, W8, W9).
- [x] **Sichtbar:** Eine ohne Versuch wiederholte Neuberechnung zählt in `blf.recalculation.deferred` und schreibt einen
      Logeintrag (W7).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Ändert der Bau entgegen §3 B den Start oder die Verdrahtung einer Komposition, fährt der Implementer
      `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der
      Closure bleiben in jedem Fall geschuldet. Entfällt: Start und Verdrahtung beider Kompositionen stehen nicht im
      Diff (Verifikation).
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, parallele Targets,
      Wartezeit ab erster Anfrage und Laufzeit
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

### A. Eingänge der gelesenen Attribute im aktiven Berechnungsgraphen

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ActiveCalculationInputs.kt` | neu | Modulinterne Abfrage für W8, A1 bis A4 |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/ActiveCalculationInputsTest.kt` | neu | Die produktive Abfrage mit geladenen Regelpaketen auf beiden JDKs prüfen |
| `RuleStands.kt`, `RecalculationPreparation.kt` und `InMemory.kt` in `blf-engine` | lesen | Aktive Stände, transitive Suche, vorhandener `StubCatalog` |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Angaben zu den eigenen Fällen von `make test` im Fall-Commit |

Die Abfrage erhält die Transaktion des Aufrufers, den Mandanten, den Typ des auslösenden Objekts und
die daran gelesenen Attributkennungen. Sie bildet daraus typisierte Startpositionen. Sie lädt mit
`RuleStands.active` die Stände des Mandanten und übergibt den gemeinsamen Graphen an
`readDependencies`. Erst aus dessen Ergebnis wählt sie die Kennungen am Auslösertyp aus.
Die gelesenen Positionen selbst bleiben enthalten. Die Abfrage liest weder Objektwerte noch Aufträge.
Sie berechnet keine Werte und fällt keine Entscheidung über Rechte.

Der Unit-Test nutzt je Lesung ein `Transaction`-Objekt mit `TransactionScope.Tenant`.
Er bindet keinen `UnitOfWork`-Port. Die Prüfung umfasst die Auswahl der Eingänge in diesem
Geltungsraum. Gelesen wurden dazu `SPEC-299` Nr. 6 und `SPEC-542` Anm. 10 Nr. 1 a).
Der Test lädt über `StubCatalog.activate` typprüfbare Pakete mit passenden Snapshots und
Relationen. Er vergleicht die vollständige Menge mit vorgegebenen Kennungen. Für den Wechsel
des aktiven Stands löst der Test den alten Stand im Katalog ab, der Lader bleibt derselbe.

| Zelle | Unit-Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| A1 | Typ T, `k` aus `s`, unabhängiges `z` aus `w`. Gelesen werden `k` und das einfache `d`, dann allein `d`. | Genau `k, s, d` bzw. `d`. | Nur gelesene Attribute, nur berechnete Attribute oder alle Eingänge des Graphen liefern. |
| A2 | T.k aus T.m und T.m aus T.s, je im selben und in zwei aktiven Paketen. Zwei Pakete auch in umgekehrter Ladefolge. | Für T.k genau `k, m, s`. | Nur eine Stufe oder nur das erste Paket verfolgen. |
| A3 | T.k liest über eine Relation F.m, F.m über eine weitere T.s. T.m gleichen Namens liest T.w. | Für T.k genau `k, s`. | Fremdtypen vor der Suche ausschließen, nur nach Kennung verbinden oder F.m als T.m zurückgeben. |
| A4 | Zwei Mandanten mit verschiedenen Eingängen für T.k. Beim ersten wechselt der aktive Stand von T.s auf T.w. Im zweiten bleibt T.d der Eingang. | Für T.k je genau `k` mit `s`, `w` bzw. `d`. Erneute Abfrage beim ersten liefert weiter `k, w`. | Erste Eingänge am Lader über den Standwechsel oder die Mandantengrenze hinweg wiederverwenden. |

A belegt die Auswahl der Eingänge für W8. B nutzt dieselbe Abfrage bei der Zusammenführung mit
den Einträgen für O und belegt die Rechtewirkung mit W8 und W9. Für die Zählung der Urheber
übergibt B die Lesungen am auslösenden Objekt mit passendem Typ und passender Objektkennung.
Direkte Lesungen und Regelergebnisse bleiben in B getrennt zu prüfen.
Einen zweiten Graphdurchlauf mit eigener Fachlogik gibt es nicht.

**Benannt statt gebaut in A.** A1 bis A4 prüfen allein die Auswahl der Attributkennungen
nach `SPEC-401` Nr. 4 a) (4) und `SPEC-461` Nr. 2 a) und b). Den Ausschluss der auslösenden
Person bei der Rollenzuweisung aus g) belegt erst W8, die Abgrenzung zu N erst W9.
Die Signale liegen bei W7. Für das von 617, 633 und 651 übergebene Warten gilt der Schnitt in §1.
Die Abfrage prüft keine Veröffentlichung (Zyklen, unbekannte Schritte und Ereignisse,
unzulässige Aktionen, Freigabe), keine doppelte Zustellung oder Fortsetzung nach Absturz,
keinen Instanzabbruch bei Standwechsel, keine Ereignisgrenze (Inhalt, Echtheit, Frist,
Mandantensperre, Zeitpunkt vor Aktivierung) und keine Brokerbedingung (Kopien, Erreichbarkeit,
Knotenausfall). Ablauf, Entzug, Anfrage, Abgleichsmerkmal, Aktivierung und Ausnahmen von g)
bleiben außerhalb der Graphabfrage. Beide Lieferpunkte bleiben für B offen.

**Teilnachweis A.** Prüfstand ist `0f15f1203913a5bf643a4fea94456ff870751e39` auf `main`
mit dem Abgleich in §3 und §4 dieses Plans, den beiden neuen Dateien und beiden Sensorangaben aus §3 A.
`ActiveCalculationInputs.kt` · `ActiveCalculationInputs.forReads` übergibt die typisierten
Lesungen mit dem gemeinsamen Graphen aus `RuleStands.active` an `readDependencies` und schränkt
dessen Ergebnis auf den Auslösertyp ein. Die Berichte von `make test` für `blf-engine`
(`test`, `testJdk25`) führen die Fälle von `ActiveCalculationInputsTest` auf beiden JDKs grün.

Im eigenen Prüfbaum liefen die Varianten je unter einem eigenen Klassennamen. Nach Rückbenennung
sind die Testquellen bytegleich, die Kontrollklasse ebenfalls. Die übrigen Klassen weichen
je um den genannten Eingriff ab. Die Kontrolle ist auf beiden JDKs grün. Die Tabelle nennt
die maßgeblichen roten Assertions aus der Testdatei und die beobachteten Mengen auf beiden JDKs.

| Zelle | Variante und Eingriff | Zeile und Istmenge |
|---|---|---|
| A1 | `Direct` leerer Graph, `Computed` nur berechnete Positionen, `All` alle Eingänge | 30 · `k,d` bzw. `k` bzw. `k,d,s,w` |
| A2 | `SingleStep` nur Regeln mit unmittelbar gelesenem Ausgang | 37, 47, 57 · jeweils `k,m` |
| A2 | `FirstPackage` nur erster Stand | 47 · `k,m` und 57 · `k` |
| A3 | `EarlyFilter` nur Ausgänge am Auslösertyp, `NameOnly` alle Typen gleichgesetzt, `Foreign` Ergebnis ohne Typfilter | 67 · `k` bzw. `k,m,s,w` bzw. `k,m,s` |
| A4 | `Stale` erste Stände je Mandant festhalten, `Shared` Stände je Paket und Version über Mandantengrenzen teilen | 80 · `k,s` und 81 · `k,s` |

### B. Anschluss der Abfrage, Prozess und Signale

**Vertrag zwischen den Modulen** (Architect, 2027-01-01). `ProcessCandidateCauseEvaluation` in `blf-api` erhält eine
dritte Operation, festgelegt in `SPEC-457` Nr. 6 i):

```kotlin
fun calculationInputs(tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>): Set<String>
```

- **Ohne Vorgabe im Interface:** Eine Umsetzung, die sie nicht führt, übersetzt nicht. Eine Vorgabe, die
  `attributeIds` zurückgibt, ließe die Urheber über berechnete Attribute still wieder aus.
- **Umsetzung:** `ProcessStepEvaluation` hält `RuleStands` schon und reicht an
  `ActiveCalculationInputs.forReads` weiter.
- **Aufrufer:** `ProcessStandwahl` hält den Vertrag schon. `StandwahlPorts`, `ProcessKernel` und beide Kompositionen
  bleiben unverändert.
- **Kein eigener Port:** Er brächte eine weitere Bindung in Prozesskern und Kompositionen für dieselbe Umsetzung. Ein
  Interface in `blf-process`, das die Komposition füllt, widerspricht `SPEC-457`: `blf-process` erreicht `blf-engine`
  allein über Verträge in `blf-api`.
- **Keine ADR:** Die Bindung der internen Verträge entscheidet
  [ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md); sie gilt unverändert. Modulkanten,
  Ports und Zusagen ändern sich nicht.
- **Testkit:** Der Vertrag ist intern (`SPEC-457` Nr. 6 a)) und hat kein Double und keinen Fall im ausgelieferten
  Testkit. V1 und V2 binden die Umsetzung in `blf-engine`, V3 bis V5 den Kern. Die Doubles der eigenen Tests
  ziehen nach:
  `CauseEvaluations.kt` (`blf-process`), `ProcessWorld.kt` (`blf-testing`) und
  `ProzessHerkunftSpeicherTest.kt` (Referenzanwendung); wer delegiert, erbt die Operation.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ProcessReadCauses.kt`, `tools/repo/ports/signaturstand.txt` | update | Operation `calculationInputs` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | Umsetzung über `ActiveCalculationInputs`; bei offener Position nichts rechnen, alle Eingänge lesen und ihre Urheber nennen (W8 d), e)) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | Ausdruck ohne eigene Behandlung offener Positionen; Aufwand ohne Grenze für die Lesung der Eingänge (W8 e)) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RelationExpressionReads.kt` | update | Pfade vollständig lesen, ohne Aufwandsgrenze und Prüfung der Kantenzahl (W8 e)) |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/OriginalStateValues.kt` (`RecordedCauses`) | update | Urheber der Einträge über die Eingänge, je Stufe; einzige Stelle dieser Regel |
| `ProcessStandwahl.kt`, `OpenRoutes.kt`, `OpenRevocations.kt` in `blf-process` | update | `RecordedCauses` mit der Abfrage bilden; die eigenen Filter an offenen Positionen durch `RecordedCauses` ersetzen; ein Ladefehler der Frage verlässt den Kandidaten O und gilt nicht als dessen Auswertungsfehler |
| `ProcessStepSource.kt` in `blf-process` | update | Einordnung des Ladefehlers der Frage: Allein die beiden Ladecodes gelten als „ohne Antwort“, jeder andere Fehler geht unverändert weiter |
| `StepFailure.kt` in `blf-process` | update | Ladefehler dieser Frage als Durchlauf ohne Versuch mit Code und, wo verlangt, Ereignis; Ladefehler anderer Quellen behalten ihre Folge |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt`, neue Klasse für die Signale daneben | update, neu | Wartezeit des Aufschubs aus `leaseVersion`; Zähler und Logeintrag nach dem Commit, auch nach `writeCompared`; Muster ist `StepDeferralSignals.kt` in `blf-process` |
| neue Testklassen: V1, V2 (Vertrag) und W7 in `blf-engine`; V3 bis V5, W8 und W9 mit `CalculationInputsFixture.kt` in `blf-process`; W8 e) mit `ProcessOpenPrecedenceTest.kt` in `blf-testing` | neu | Zellen der Stufe Unit |
| `CauseEvaluations.kt`, `ProcessWorld.kt`, `ProzessHerkunftSpeicherTest.kt`, `StandwahlFixture.kt`, `ProcessRevocationTest.kt` | update | Doubles setzen die Operation um, die Fixtures stellen die Antwort und die Urheber offener Befehle, `OpenRoutes` erhält `RecordedCauses` |
| `ProcessStepReadCausesTest.kt`, `ProcessOriginalPseudonymTest.kt` und `ProcessPseudonymKernelWorld.kt` in `blf-testing` | update | W8 d) und e) mit der echten Auswertung; der Testaufbau stellt Ereigniswerte, Grenzen und Urheber |
| `ProcessWorkerTest.kt` in `blf-process` | update | Zweites Entfernen am Signal statt am Wettlauf der Fäden messen |
| `ProzessUrheberDurchstichTest.kt` und `ProzessUrheberFixture.kt` in `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | update | W8 in der Stufe E2E; das Attribut der ersten Stufe im Testtyp |
| `docs/user/auftraege-und-warteschlangen.md` | update | `blf.recalculation.deferred`, seine `code` und was hilft; beim Prozessschritt: Auch ein nicht ladbarer aktiver Stand eines anderen Pakets kann ihn aufhalten |
| `tools/repo/process-proof/soll.tsv` | update, falls das Gate es verlangt | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe.** Zwei neue Kotlin-Dateien in A. `ProcessStandwahl` liegt nahe der Grenze der Klassengröße (`SPEC-180`): Die
Auswahl der Urheber steht in `RecordedCauses`, nicht in der Standwahl. `ProcessKernel` wächst nicht; das Herauslösen
eines Teils ist hier nicht geschuldet.

**Wofür gefragt wird.** O trägt seine Urheber in mehreren Mengen: je Regelresultat eine und eine für den Befehl. Der
Kern stellt die Frage nach `SPEC-457` Nr. 6 i) (1) je Menge: Gelesen sind die Positionen der Regel bzw. aller Felder
des Befehls, und verglichen wird mit den Urhebern der Instanz und der Einträge an genau diesen Positionen. Ein Eintrag,
den allein der Befehl liest, kann so nicht verdecken, dass er auch in ein Attribut der Regel eingeht.

**Offene Position** (W8 d) und e)). Liest eine Regel oder ein Feld eines Befehls auf O eine offene Position, rechnet die
Auswertung für den Schritt nichts. Sie prüft zuerst alle direkten Lesestellen; ist eine offen, liest sie die Stände
aller Eingänge ohne Aufwandsgrenze, nennt ihre Urheber und endet mit der offenen Position. Damit ist der Vorrang vor
einem Auswertungsfehler festgelegt (`SPEC-401` Nr. 4 a) (5)). Das Ziel eines Pfads kommt aus dem Speicher, auch wenn er
zum auslösenden Objekt zurückführt, und ist nie offen.

**Nicht ladbarer aktiver Stand.** Der Kern fragt allein, wenn ein Eintrag an einer nicht gelesenen Position die Menge
von O änderte. Bleibt die Antwort aus, fällt keine Wahl, und der Schritt wird ohne Versuch wiederholt
(`SPEC-457` Nr. 6 i) (2)). Abgewogen:

| Weg | Folge |
|---|---|
| Gezählter Versuch | Nach erschöpften Versuchen endet die Instanz, und ein Entzug bleibt für immer aus |
| Jeder Schritt läuft mit den Urhebern aller Einträge weiter | Eine Zuweisung scheitert endgültig an jemandem, der nichts beitrug; das widerspricht [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) („Urheber, vollständig“) |
| Allein Entzüge laufen so weiter | Der Entzug wirkt sofort. Seine Urheber gehen aber in die Zuweisungslage ein (`SPEC-402` Nr. 7 b) und c) (3)), und diese Menge wächst nur: Wer nichts beitrug, erhielte die Rolle auch nach der Reparatur aus keinem Prozess mehr. Derselbe Widerspruch; der Weg braucht eine Folge-ADR |
| **Ohne Versuch wiederholen** (gewählt) | Nichts Falsches wird festgehalten, und nach der Reparatur entscheidet die genaue Menge. Der Preis: Ein Entzug wartet, solange der Stand nicht lädt und die Menge offen ist, wie bei `PSEUDONYMIZATION_UNAVAILABLE` (`SPEC-124`) |

**Entscheidung des Nutzers vom 2027-01-01,** nach Angabe des Koordinators: Ein fälliger Entzug wartet, solange die
Frage nach den Eingängen keine Antwort bekommt (`SPEC-457` Nr. 6 i) wie im Text). Damit gehören V4 und V5 zum Umfang.

Dass ein Entzug ein Verbot beendet, braucht keine eigene Regel: Er wartet wie jeder andere Befehl, und danach prüft ihn
die genaue Menge. Sichtbar ist ein dauerhaft defekter Stand je Durchlauf in `blf.process.step.deferred`, im Logeintrag
und, wo `SPEC-041` i) es verlangt, im Audit. Das Backoff wächst bis zur Höchstwartezeit von 300 s (`SPEC-166`); eine
weitere Begrenzung der Ereignisse wäre eine Ausnahme von „je abgewiesenem Vorgang“ und entsteht hier nicht.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | `calculationInputs` an `ProcessStepEvaluation`, gerufen über den Typ `ProcessCandidateCauseEvaluation`: `k` aus `s` im Stand 1, danach Stand 2 mit `k` aus `w` aktiv; `k` zweistufig über ein Attribut eines anderen Typs; ein gelesenes Attribut ohne Regel; ein zweiter Typ und ein zweiter Mandant führen `k` mit anderen Eingängen | Genau die gelesenen Attribute und ihre Eingänge nach dem aktiven Stand; kein Zugriff auf Objekt-, Relations- und Urheberspeicher | Unit | allein `attributeIds` zurückgeben; Eingänge des ersten Stands festhalten; Typ oder Mandant vertauscht weitergeben |
| V2 | wie V1, ein aktiver Stand eines fremden Pakets, in diesem Lauf noch nicht geladen: a) Inhalt fehlt, b) Inhalt weicht vom `digest` ab, c) Inhalt ist gegen die Typen nicht prüfbar | a) und c) `RULE_SNAPSHOT_UNAVAILABLE`, b) `RULE_PACKAGE_INTEGRITY_FAILED`; nie eine kleinere Menge | Unit | den Stand auslassen; allein die gelesenen Attribute zurückgeben |
| V3 | Kern mit einer Auswertung, deren `calculationInputs` jeden Aufruf scheitern lässt: a) Instanz mit leerem `originalState`, b) ohne `originalState`, c) mit Einträgen, O liest kein Attribut des auslösenden Objekts, d) alle Einträge an gelesenen Positionen, e) ein Eintrag an einer nicht gelesenen Position mit Urhebern, die schon an der Instanz oder einer gelesenen Position stehen; Gegenproben f) wie e), der Eintrag nennt U zusätzlich, g) ebenso mit `unknown`; h) wie f), Fehler ist `TransactionFailed` | a) bis e) Ergebnis wie ohne die Abfrage, kein Aufruf; f) und g) Aufruf; h) der Fehler behält seine Folge, keine Wirkung | Unit | bei jedem Schritt fragen; bei jedem Eintrag fragen; allein bekannte Personen vergleichen; jeden Fehler wie einen Ladefehler behandeln |
| V4 | wie V3 f), die Frage endet mit a) bis c) aus V2. Der Schritt ist `ASSIGN_ROLE` für U, deren Eintrag nicht eingeht; `END_ASSIGNMENT`; `END_ASSIGNMENT`, das ein Verbot gegen U beendet; `DELETE_RELATION`; `UPDATE_OBJECT`; `EVALUATE_RULE`; O und N mit gleichem und mit verschiedenem Befehl; O auf einem anderen Weg; die Voraussetzungen von `SPEC-401` Nr. 4 k) liegen vor; je auch mit offener Position über `OpenRoutes` und `OpenRevocations`; mehr Durchläufe als `MAX_ATTEMPTS`; Gegenprobe: der gebundene Stand lädt nicht | `WAIT`; `stepAttempts` unverändert, `stepDeferrals` um 1 höher, Wartezeit wächst bis zur Höchstwartezeit; kein Regelresultat, Eintrag, Wegwechsel, Auslassen und keine Urhebermenge geschrieben; die Instanz bleibt `RUNNING`; `blf.process.step.deferred` um 1 mit dem Code; Ereignis mit `LOADED` bei a) und b) genau eines je Durchlauf, bei c) keines; die Gegenprobe behält ihre Folge | Unit | allein die Ladeabweisung fangen; als Versuch zählen; endgültig abweisen; als Auswertungsfehler von O behandeln; mit den Urhebern aller Einträge weiterlaufen; Entzug ausnehmen; Ereignis fehlt oder entsteht doppelt; Zähler fehlt; jeden Ladefehler so behandeln |
| V5 | V4, danach lädt der Stand wieder, ebenso: ein anderer Stand ist an seiner Stelle aktiv | U erhält die Rolle, wenn ihr Eintrag nicht eingeht, und keine, wenn er eingeht; der Entzug wirkt genau einmal, ohne Urheber, die nicht eingehen; das Verbot gegen U endet, wenn ihr Eintrag nicht eingeht; eine spätere Zuweisung derselben Rolle an U scheitert nicht an V4; `stepDeferrals` beginnt beim nächsten Schritt bei 0 | Unit | Menge aller Einträge aus dem Durchlauf ohne Antwort behalten; die gescheiterte Frage merken |
| W7 | Neuberechnung endet wiederholt mit `POLICY_UNAVAILABLE`, auch weil das Berechtigungsmodell nicht lädt (`RejectedModelLoad`, `code` ist auch dann `POLICY_UNAVAILABLE`); ebenso mit `POLICY_LIMIT_EXCEEDED`, auch wenn derselbe Commit das Attribut unbestimmt setzt; Gegenprobe: ein gezählter Versuch; Lease vor der Buchung verloren; Mandant inzwischen gesperrt; Prüfung einer abgelaufenen letzten Lease, die den Auftrag unverändert lässt: nichts davon zählt; der Port wirft oder fehlt; mehr als neun Aufschübe hintereinander, je mit `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED`, auch nach `writeCompared` und nach der Prüfung der letzten Lease, danach ein gezählter Versuch | `blf.recalculation.deferred` je Durchlauf 1 mit `code`, Logeintrag mit `job_id` und `code`, ohne Kennung am Zähler; die Gegenprobe zählt dort nicht; wirft oder fehlt der Port, bleiben Ausgang und Buchung unverändert, und ohne Port geht der Eintrag an den Logger des JDK; `nextRunAt` wächst mit festem Jitter wie 2 s, 4 s, 8 s bis 300 s und bleibt dort, `attempts` unverändert, je Durchlauf ein Signal; der gezählte Versuch wartet nach `attempts` | Unit | Ausnahme des Ports erreicht den Lauf; ohne Port kein Logeintrag; Signal fehlt; jeder Fehler zählt; Signal vor dem Commit; zählt ohne Buchung; Code der Ladeabweisung am Zähler; Wartezeit des Aufschubs aus `attempts`; Wartezeit des gezählten Versuchs aus `leaseVersion` |
| W8 | allein O las die Angabe von U; ein daraus berechnetes Attribut liest a) ein Befehlsfeld, b) die Regel eines `BRANCH`, c) ein Feld, dessen Ergebnis als weiterer Eintrag in die Zuweisung eingeht; je ein- und zweistufig, die zweite Stufe auch über ein Attribut eines anderen Objekts (am Vertrag, V1); Neuberechnung offen bzw. fertig; a) und b) auch, wenn eine weitere Position auf O offen ist, mit der Wahl über `OpenRoutes` und `OpenRevocations` | U erhält keine Rolle | Unit; E2E für a) zweistufig | nur die Urheber des berechneten Attributs zählen; nur eine Stufe; allein Befehlsfelder zählen; allein Regeln zählen; Zwischenattribute eines anderen Typs übergangen; an offenen Positionen weiter nur die unmittelbare Position zählen |
| W8 d) | ein eigenes `UPDATE_OBJECT` schreibt mehrere Felder aus verschiedenen Positionen, auf O ist eine davon offen und eine bekannt, je in beiden Reihenfolgen der Felder; die bekannte Position trägt eine Angabe von U, in der Gegenprobe die offene; ein späterer Befehl liest a) das Feld aus der bekannten, b) das aus der offenen Position, c) ein daraus berechnetes Attribut | Der Eintrag jedes Felds trägt die Urheber aller direkt gelesenen Positionen, auch wenn eine davon offen ist; U erhält keine Rolle | Unit | bei einer offenen Position die Urheber der übrigen Felder auslassen; die der offenen auslassen; Urheber allein des eigenen Felds eintragen |
| W8 e) | auf O ist eine Position eines Befehlsfelds bzw. einer Regel offen, ein anderes Feld bzw. ein anderer Teil der Bedingung endet für sich mit a) `EVALUATION_BUDGET_EXCEEDED`, b) `EVALUATION_TIMEOUT`, c) `EVALUATION_ERROR`, d) `EVALUATION_BASIS_DORMANT`; je in beiden Reihenfolgen; N wählt `END_ASSIGNMENT`, in einem zweiten Lauf führt allein O möglicherweise zu einem Entzug; das scheiternde Feld liest eine Angabe von U; Gegenproben: dieselben Fehler ohne offene Position; `TransactionFailed` beim Lesen | Der Entzug wirkt, kein Versuch zählt, die Urheber nennen U; ohne offene Position scheitert der Versuch wie bisher; `TransactionFailed` behält seine Folge | Unit (Vertrag und Kern mit der echten Auswertung, in `blf-testing`) | späterer Fehler geht vor; früherer Fehler geht vor; Urheber des scheiternden Felds fehlen; jeder Fehler gilt als offene Position |
| W9 | wie W8, N liest dasselbe Attribut; auch nach Durchläufen ohne Antwort (V4) | Urheber von N unverändert | Unit | Urheber des Eintrags zählen auch für N |

**Rote Mutationen zu Teil B am 2027-01-01,** in einem eigenen Klon des committeten Stands; vor und nach jeder Mutation
sind Commit und Menge der geänderten Dateien geprüft. Die Kontrollen ohne Mutation sind grün. Stand ist `b988530a5`,
für V5, W8 mit offener Position und die mit 1 bezeichneten `93079e8a6`. slice-568 ändert keine Datei, an der eine
Mutation liegt. Alle Mutationen zu V1, V2, W7, W8 d) und W8 e) und die mit 1 bezeichneten zu W8 liefen auf
`6503a490b`, mit dem Vorrang der offenen Position und der Wartezeit ohne Versuch.

| Zelle | Mutationen, je mit mindestens einem roten Fall der Zelle |
|---|---|
| V1 | allein `attributeIds`; Eingänge des ersten Stands festhalten (1); Typ vertauscht; Mandant vertauscht |
| V2 | nicht ladbaren Stand auslassen; allein die gelesenen Attribute |
| V3 | bei jedem Schritt fragen; bei jedem ungelesenen Eintrag fragen; ohne Lesung fragen; allein bekannte Personen vergleichen; jeder Fehler wie ein Ladefehler |
| V4 | allein die Ladeabweisung fangen; als Versuch zählen; endgültig abweisen; als Auswertungsfehler von O; mit allen Einträgen weiterlaufen; Entzug ausnehmen; Ereignis fehlt (1); Ereignis doppelt; Zähler fehlt; jeden Ladefehler so behandeln |
| V5 | Menge aller Einträge behalten; gescheiterte Frage merken |
| W7 | Ausnahme des Ports erreicht den Lauf; ohne Port kein Logeintrag; Signal fehlt am Fehlerweg, nach dem Vergleich und nach der Prüfung der Lease; jeder Fehler zählt; Signal vor dem Commit; zählt ohne Buchung; Code der Ladeabweisung am Zähler; Wartezeit des Aufschubs aus `attempts`; Wartezeit des gezählten Versuchs aus `leaseVersion` |
| W8 | nur die direkte Position; allein Befehlsfelder; allein Regeln; bei offener Position nur direkt: Feld, bekannte und offene Regel am Entzug, Feld, bekannte und offene Regel am Eintrag; nur eine Stufe (1) und Zwischentyp übergangen (1), beide am Vertrag in `blf-engine` |
| W8 d) | Auswertung endet am ersten offenen Feld; übrige Eingänge fehlen; Stände des offenen Befehls fehlen; nur Einträge der offenen Position; Einträge der offenen Position fehlen; Urheber allein des eigenen Felds |
| W8 e) | früherer Fehler geht vor; späterer Fehler geht vor; Urheber des scheiternden Felds fehlen; Urheber der Felder ohne offene Position fehlen; Kantenzahl geprüft; Regelresultate fehlen; Fehler der Datenhaltung übergangen; anderer Abbruch beim Lesen übergangen; jeder Fehler gilt als offene Position |
| W9 | N zählt Einträge |

Auf `b988530a5` überlebten vier Mutationen zu W8 mit offener Position: die offene Regel am Entzug und die drei lesenden
Stellen am Eintrag. `93079e8a6` ergänzt die Fälle, dort sind alle vier rot. Der Prozesskern bekommt die Antwort der
Abfrage im Unit-Test gestellt und kennt weder Stufen noch Zwischentypen. Beide belegen deshalb die Fälle am Vertrag, die
Wirkung jeder genannten Position die Fälle im Kern. Den ganzen Weg über zwei Stufen am auslösenden Typ belegt der
E2E-Fall; den Weg über einen anderen Typ belegt allein der Vertrag.

„Jeder Fehler gilt als offene Position“ (W8 e)) gilt für die Wahl und für `OpenRoutes` zugleich. Allein in der Wahl
bleibt die Mutation grün: `OpenRoutes` rechnet O erneut und endet mit demselben Fehler, der Versuch zählt also weiter.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-461` Nr. 2 a) und b), `SPEC-401` Nr. 4 a) (4), aktive Abhängigkeiten über jede Stufe | A1 bis A4 prüfen die Lesung des Graphen. Typprüfung und Prüfung auf Zyklen bleiben beim Katalog und Regelprüfer. V1 und V2 prüfen sie am Vertrag, W8 ihre Wirkung. |
| `SPEC-457` Nr. 6 i): Ergebnis, aktive Stände, reine Kataloglesung | V1 |
| `SPEC-457` Nr. 6 i): nicht ladbarer Stand, nie eine kleinere Menge; jeder andere Fehler | V2; V3 h) |
| `SPEC-457` Nr. 6 i) (1): Wann gefragt wird; welche Einträge zählen | V3, W9; W8, V5 |
| `SPEC-457` Nr. 6 i) (2), `SPEC-401` Nr. 4 a) (3) letzter Satz, `SPEC-124`, `SPEC-454` Nr. 3 c): ohne Antwort keine Wahl, kein Versuch; danach die genaue Menge | V4; V5 |
| `SPEC-457` Nr. 6 i) (3): Ereignis je Durchlauf, Abstand aus dem Backoff | V4 |
| `SPEC-401` Nr. 4 a) (3) Satz 1, `SPEC-402` Nr. 7 e), Feld- und Wegursachen eines Befehls mit mehreren Feldern | W8 d) |
| `SPEC-457` Nr. 6 i): Pfad zu einem anderen Objekt desselben Typs | A3 (die Abfrage kennt allein Typen) |
| `SPEC-401` Nr. 4 a) (5) „Vorrang der offenen Position“, `SPEC-457` Nr. 2 letzter Satz | W8 e) |
| (3) Satz 3: Urheber zählen über berechnete Attribute in jeder Stufe; N unberührt | W8, W9 |
| (4) Satz 1: kein Kandidat berechnet selbst | bestehender Fall; W8 |
| `SPEC-401` Nr. 4 h), erstens, über ein berechnetes Attribut | W8 |
| (4) „Warten“, (7) und seine Signale | Ausnahme: [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) |
| `SPEC-382` Nr. 7, `SPEC-004` h): Wartezeit ohne Versuch aus `leaseVersion`, nach einem gezählten Versuch aus `attempts` | W7 |
| `SPEC-004` h): Die Prüfung des letzten Versuchs zählt, wenn sie den Auftrag nach `PENDING` setzt; lässt sie ihn unverändert, zählt sie nicht | W7 |
| `SPEC-004` j): Lädt das Berechtigungsmodell dabei nicht, schreibt dieselbe Transaktion das geschuldete Ereignis und setzt den Auftrag ohne Versuch nach `PENDING` | `RecalculationLoadAuditTest` („abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs“); W7 |
| `SPEC-004` h), `SPEC-1000`, `SPEC-128`: Zähler und Logeintrag der Neuberechnung | W7; Aufgabe eines Vermerks zählt nicht: Ausnahme, [slice-629](../open/slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „der Leser liest allein ein daraus berechnetes Attribut“ (`make test`, `make e2e-embedded`) | W8 |
| DoD Urheber / Sichtbar | V1 bis V5, W8, W9 / W7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Vorgänger für A und B** (`next` → `in-progress`):
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) (nach
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md)),
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
und
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegen
in `done/` (erfüllt). Dazu liegen dort
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md),
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) und
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
699 liegt ebenfalls in `done/`.

**Pfadsperre für B.** Kein anderer Slice in
`in-progress/` nennt in §3 `ProcessReadCauses.kt`, `ProcessStepEvaluation.kt`, `OriginalStateValues.kt`,
`ProcessStandwahl.kt`, `OpenRoutes.kt`, `OpenRevocations.kt`, `StepFailure.kt` oder `RecalculationRunner.kt`
(Ort: die Pläne in `in-progress/`). Den Hauptquelltext von `blf-engine` ändert daneben allein
[slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) an seinen eigenen
Dateien. Das
[Planreview](../../../reviews/2026-12-25-slice-642-plan-review.md) ist mit der
[Nachschau](../../../reviews/2026-12-25-slice-642-plan-nachschau.md) bestanden; ihre Befunde sind eingearbeitet. Der
Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-296 und slice-434.

**Start von A.** Nach der Integration von 699 gelten für den Parallelstart ausschließlich
die Pfade aus §3 A. Er setzt die abgestimmten Abgrenzungen in §4 von 799, 776 und 568 auf
`main` und das unabhängige Planreview zum Parallelstart ohne offenen blockierenden Befund voraus.
Vor dem Anspruch prüft der Planner §3 und §4 aller laufenden Pläne auf `main` und den Zweigen,
`git diff --name-only main...<zweig>` sowie `git status --short --untracked-files=all` in
allen Arbeitsbäumen einschließlich der Prüfbäume und hält das Ergebnis hier fest.
Beide neuen Pfade müssen frei sein. Kein Lauf ändert die verwendeten Verträge von `RuleStands.active`,
`readDependencies` oder `StubCatalog`. Der Anspruch liegt vor dem Bau auf `main`.
Ein eigener Implementer übernimmt den Slice in eigenem Zweig und Arbeitsbaum und wiederholt
den Abgleich vor dem ersten Code.

**Anspruch für A am 2026-12-31.** Das
[Planreview zum Parallelstart](../../../reviews/2026-12-31-slice-642-plan-review-parallel.md)
ist ohne Befund. Der Planner hat nach der Übernahme der Abgrenzungen bei
`8366de8b5d4f9787c382e97549c49d9e67f94607` auf `main` die Abschnitte 3 und 4 auf dem Hauptzweig
und den Zweigen von 567, 568, 572, 776, 791, 799 und 816, die Zweigdiffs und die Arbeitsstände
einschließlich neuer Dateien und der Prüfbäume erneut abgeglichen. Die beiden neuen Kotlin-Pfade
sind frei. Die Verträge der aktiven Stände, der Abhängigkeitssuche und des Testkatalogs sind
unverändert. Für die bereits abgezweigten Pläne von 799, 776 und 568 gelten die Abgrenzungen
aus ihrem jeweiligen §4 auf `main`. 567 bearbeitet die Worker, 572 die Kompositionen.
Die Importe und Prozesslesungen bleiben bei 791, die Ausführung des Embedded-Laufs bei 816.
Die gemeinsamen Sensoren erhalten in A nur die Angaben zu A1 bis A4.

**Abgleich des Implementers vor A am 2026-12-31.** Ausgang ist
`0f15f1203913a5bf643a4fea94456ff870751e39` auf `main`. Geprüft sind §3 und §4 der laufenden
Pläne auf `main` und in den Arbeitsbäumen der Zweige von 567, 568, 572, 642, 776, 791, 799
und 816 sowie der Prüfbäume 567-b1, 567-b2, 572-b und 572-vor. In jedem Arbeitsbaum sind
`git diff --name-only main...<zweig>` und `git status --short --untracked-files=all` gegen
die Pfade aus §3 A abgeglichen. Die beiden neuen Dateien sind frei. Der Text von
`RuleStands.active`, `readDependencies` und `StubCatalog` stimmt in allen Arbeitsbäumen überein.
Für 568 und 776 gilt die Ausnahme für die neue Hauptdatei auf `main`, für 799 die Sperre
der Basiskomposition. Worker, Modulbindung, Importe und Embedded-Lauf bleiben bei 567, 572,
791 und 816. An den gemeinsamen Sensoren betrifft die Änderung nur die eigenen Fälle.

**Sperre bis B.** Neben dem eigenen Plan darf A nur die beiden neuen Kotlin-Dateien und die
eigenen Angaben in den beiden Sensoren ändern. Port, Prozess, bestehender Engine-Code, Worker,
Kompositionen, gemeinsame Tests und Fixtures, Referenzanwendung, Signaturen, Deskriptoren,
Matrix und Stempel bleiben gesperrt. Kein Teil geht vorab auf `main`.
A belegt die Fälle mit dem Bericht von `make test` in `blf-engine` und roten Mutationen in
Wegwerfkopien des committeten Stands. Die Erzeugnisse der Läufe bleiben dort.

**Start von B neben slice-568.** 572, 799, 567, 791 und 776 liegen auf `main` in `done/`, ebenso
[slice-820](../done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md) (erfüllt). Der Zweig hat
`main` beim Stand `a6d4a8a20` übernommen. B beginnt, sobald das unabhängige Review der Ergänzung in `SPEC-457` Nr. 6 und
von §3 B und §4 ohne offenen blockierenden Befund vorliegt und der Architect oder Planner diesen Abschnitt samt der
Ausnahme in §4 von 568 auf `main` gebracht hat.
Bis zur Integration dieses Slice liegen der Code aus A, sein Teilnachweis, der ausgearbeitete §3 B und die Ergänzungen
der Spezifikation auf dem Zweig `slice-642`; auf `main` stehen vorher allein dieser Abschnitt und die Abgrenzungen in
den Plänen.

**Abgleich mit 568 am 2027-01-01,** Zweigstand `833673e95`, Arbeitsbaum ohne offene Änderung. Gegen `a6d4a8a20` ändert
568 im Hauptquelltext allein `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectProcessObjectCommands.kt` und
`ObjectProcessRelationCommands.kt` in `blf-engine` und `ObjectWriter.kt` in `blf-api`. Keine dieser Dateien steht in
§3 B, und B hängt an keinem ihrer Verträge: Die Abfrage liest allein den Katalog, W8 und W9 prüfen die Wahl im
Prozesskern, W7 die Buchung des Auftrags. Der ganze Teil B kann deshalb neben 568 entstehen. Gemeinsam ändern beide nur
Sensorangaben, `signaturstand.txt`, Matrix und Stempel. `ObjectCommandsFixture.kt`, `RelationCommandsFixture.kt`,
`ProcessStepDeferralTest.kt` und `RecalculationUnknownRejectionTest.kt` gehören 568; B legt seine Fälle in eigene
Klassen und ändert sie nicht.

**Abgleich mit slice-824 und slice-574.** slice-824 ändert in `blf-api` andere Dateien und ebenfalls
`signaturstand.txt`; wer als Zweiter integriert, erzeugt den Stand mit `make port-signaturen-schreiben` neu. slice-574
berührt keinen Pfad aus §3 B.

**Zusammenführung.** Wer als Zweiter nach `main` geht, übernimmt den Stand des Ersten und testet neu. 568 liegt auf
`main` in `done/` und ist in diesen Zweig übernommen, bevor die E2E-Läufe und die Closure von B beginnen. Danach laufen
`make gates`, A1 bis A4, V1 bis V5 und W7 bis W9 erneut, dazu RC-2 aus 568, weil W7 denselben Lauf des Auftrags ändert.
Signaturstand, Matrix und Stempel entstehen auf diesem Stand neu; ein Stempel wird nie von Hand zusammengeführt. Muss B
vor 568 nach `main`, entscheidet die Koordination und dreht die Reihenfolge in beiden Plänen um.

Vor dem ersten Code gleicht der Implementer die Pfade aus §3 B gegen `main` und alle laufenden Zweige ab und nennt hier
Commit und Ergebnis. Bei Vertragsänderung oder Überschneidung ruht die betroffene Arbeit bis zur Klärung.

**Abgleich des Implementers vor B am 2027-01-01.** Ausgang ist `dc1284aa9` auf `main`, in diesen Zweig übernommen ohne
Konflikt. Geprüft sind `git diff --name-only main...<zweig>` und der Arbeitsstand der laufenden Zweige:

| Zweig und Stand | Pfade | Ergebnis gegen §3 B |
|---|---|---|
| slice-568 `5bcc519db` | im Hauptquelltext `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`, `ObjectWriter.kt`; eigene Tests und Fixtures | frei; gemeinsam allein die Sensorangaben |
| slice-824 `95e39c643` | Spezifikation und Plan; offen im Arbeitsbaum andere Dateien in `blf-api`, das Modul der Provisionierung und ihr Testkit | frei; gemeinsam `signaturstand.txt` und die Historie der Spezifikation |
| slice-574 `fdfe471d3` | Anweisung des Implementers und Skill des Reviewers | frei |
| slice-661 `0e7d88483` | Pläne | frei |

Kein Zweig ändert einen Vertrag, an dem B hängt.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) und
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): W7 geht als eigener Slice; er hängt nicht an W8 und W9.
- `in-progress` → `open` (blockiert): Die Abhängigkeit eines berechneten Attributs lässt sich über mehrere Stufen nicht
  aus den aktiven Ständen ablesen; der Architect entscheidet, wo sie steht.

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

- Bis [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md)
  entscheidet ein Schritt mit dem alten Wert,
  wenn die Neuberechnung noch läuft. Ein Recht aus eigener Angabe entsteht nicht, ein Entzug kann ausbleiben —
  **Ausgang:** eingetreten, wie in §1 geschnitten. Das Warten baut der Folge-Slice
  [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md), nach
  [slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md).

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

**2027-01-01** · Beide Liefer-Punkte sind gebaut. Das
[Review](../../../reviews/2027-01-01-slice-642-review-B.md) nennt ein LOW und ein INFO, seine Nachschau ein weiteres
LOW; alle drei sind erledigt. Die [Verifikation](../../../reviews/2027-01-01-slice-642-verifikation.md) ist bestanden,
V-1 und V-2 sind in Kopf, Satztabelle und Dateitabelle nachgetragen.

### Geliefert

- Ob die Urheber eines Eintrags für O zählen, entscheidet der Kern auch über berechnete Attribute, in jeder Stufe und
  nach den aktiven Ständen. Dafür führt der Vertrag der Kandidatenauswertung `calculationInputs`.
- Lädt ein aktiver Stand nicht und hängt die Menge davon ab, wird der Schritt ohne Versuch wiederholt. Danach
  entscheidet die genaue Menge.
- Festgelegt und gebaut ist der Vorrang der offenen Position: Liest ein Schritt auf O eine offene Position, wird dort
  nichts berechnet, und die Urheber aller Eingänge zählen (`SPEC-401` Nr. 4 a) (5)).
- Eine Neuberechnung ohne Versuch zählt je Durchlauf in `blf.recalculation.deferred` und schreibt einen Logeintrag. Ihre
  Wartezeit wächst mit `leaseVersion` bis auf 300 s.

### E2E-Läufe an der Closure

Ausgelöst nach `SPEC-542` Anm. 10 Nr. 7 durch Dateien unter `referenzanwendung/`. Beide Targets laufen nacheinander auf
`91b788614`; der Stand enthält `main` bis `a819cbe46`.

| Target | Commit | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `91b788614` | 2027-01-01, 11:43 bis 12:44 | 0 | 517 | 0,003 s | 3715 s |
| `make keycloak-e2e-embedded` | `91b788614` | 2027-01-01, 12:44 bis 12:50 | 0 | 15 | keine | 364 s |

- **Betriebsart:** `make e2e-embedded` lief seriell in einer Gruppe über den Runner (`auto --closure`), weil auf dem
  Rechner kein Freigabelauf für zwei Gruppen vorlag. Build höchstens 300 % CPU und 3 GiB, PostgreSQL 200 % und 1 GiB.
  `make keycloak-e2e-embedded` lief mit höchstens 300 % CPU und 6 GiB.
- **Rechner:** 20 CPU-Kerne, 31 GiB RAM, davon beim Start 18 GiB verfügbar.
- **Zeitgleich:** Gates, Vertrags- und Integrationstests anderer Slices in eigenen Arbeitsbäumen, kein zweites
  E2E-Target.
- **Erster Versuch, kein Beleg:** `make e2e-embedded` auf demselben Stand brach mit Exit 143 ab. Vorher war ein Fall in
  `NeuberechnungTest` mit einer `IOException` gescheitert, während die Platte des Rechners fast voll war.

Seit `91b788614` ändert die Closure allein Markdown-Dateien unter `docs/` und `harness/`. Sie fallen unter die Ausnahme
nach `SPEC-542` Anm. 10 Nr. 6.

### Weitere Belege

- **Gates:** `make gates` Exit 0 auf dem Inhalt von `6503a490b`, Stempel in `ac4ae27b8`. Danach ändern sich Plan,
  Matrix, Stempel und Dokumentation. Auf dem letzten Stand des Zweigs läuft es vor dem Übergang nach `main` noch einmal.
- **Integration:** `make integration-test` mit fünf Einheiten `PASS`, davon drei gefahren und zwei übernommen; Stempel
  in `91b788614`. `make stempel-check` nennt dort keine Integrations- oder Generator-Einheit (Verifikation).
- **Mutationen:** Jede Zelle hat ihre roten Mutationen (§3); die Verifikation fuhr neun eigene, alle rot.
- **Stufe E2E von W8:** Den Weg über zwei Stufen belegt der Lauf von `make e2e-embedded` in der Tabelle oben.
- **Plan gegen Diff:** Jede Quell- und Testdatei aus `a819cbe46..91b788614` steht jetzt in §3, die Spezifikation
  im Kopf. `OriginalStateFixture.kt` stand darin und blieb unverändert; die Zeile nennt sie nicht mehr.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Abfrage der Eingänge entstand vorab in Teil A und blieb in Teil B unverändert. Der
  Vertrag zwischen den Modulen stand vor dem Bau; Prozesskern und Kompositionen brauchten keine neue Bindung.
- **Was ging anders als geplant:**
  - Die Wartezeit ohne Versuch blieb im Code zunächst gleich, während die Anleitung sie wachsend nannte (F-1). Gebaut
    ist jetzt, was die Anleitung sagt; `SPEC-004` h) nennt die Zählung dazu.
  - Den Vorrang der offenen Position legte erst die Nacharbeit zum Review fest (F-2), mit W8 e) als Beleg.
  - Vier Mutationen zu W8 mit offener Position blieben zunächst grün; die Fälle dazu kamen hinzu.
- **Lerneintrag, neuer Sensor:** `CalculatedInputCausesTest`, `CalculationInputsUnavailableTest`,
  `ProcessOpenPrecedenceTest` und `RecalculationDeferralSignalsTest` halten in `make test` die Urheber über berechnete
  Attribute, das Warten ohne Antwort, den Vorrang der offenen Position und die Wartezeit ohne Versuch;
  liegt in: `harness/sensors/test.md` `§Vertrag` · seit slice-642
- **Gelernt:**
  - Können in einem Schritt zwei Fehler zugleich auftreten, nennt die Spezifikation, welcher gilt, und ein Fall prüft
    beide Reihenfolgen.
  - Steigt `attempts` nicht, kann es auch die Wartezeit nicht tragen. Ein Satz über eine wachsende Wartezeit braucht
    einen Fall über mehrere Durchläufe.

**Beobachtungs-Register:** neu ist `BEO-ALL/vorrang-zweier-fehler-nicht-festgelegt` (F-2). Wieder aufgetreten, je mit
Beleg:

- `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (N-1)
- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` und `BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle` (V-1)
- `BEO-ALL/plan-tabelle-neben-dem-code` (V-2)
- `BEO-ALL/tragende-stelle-ohne-fall` (vier Mutationen zu W8)
- `BEO-ALL/flackernder-fall-unter-last` (`ProcessWorkerTest`)

`BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle` ist noch offen und über der Schwelle; den Lese-Schritt macht die
Closure von [wave-004-kern](../wave-004-kern.md). Die übrigen wieder aufgetretenen sind verkörpert.

**Folge-Slices:** [slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md), danach
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) und
[slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md).
[slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
wartet noch auf die Prüfung
durch den Architect.
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) kann beginnen,
solange kein Slice in `in-progress/` den Hauptquelltext von `blf-engine` ändert; slice-774 ändert ihn ebenfalls.

**Paarungen:** Der Zielort trägt `seit slice-642`, jede Kennung des Registers hat ihren Beleg, und die genannten
Folge-Slices liegen in `open/`. Das Kästchen in §2 setzt die Closure der Welle.

**Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten.** Das [Register](../observations/README.md) wurde
am 2026-12-23 und beim Start am 2026-12-31 gesichtet. Für A gilt
`BEO-ALL/dod-vorbedingung-nicht-am-ausgangsstand-gemessen` beim Pfadabgleich auf `main`.
Die Regeln zu `BEO-ALL/uebergebener-befund-ohne-traeger`, `BEO-ALL/tragende-stelle-ohne-fall`
und `BEO-ALL/fake-eines-ports-ohne-vertragslauf` gelten bei Übergabe, Fallprüfung und Portanschluss.

Alle berührten Sub-Areas GF.
