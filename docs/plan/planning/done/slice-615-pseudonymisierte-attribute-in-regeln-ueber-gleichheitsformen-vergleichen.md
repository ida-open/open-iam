# Slice slice-615: Pseudonymisierte Attribute in Regeln über Gleichheitsformen vergleichen, auch über Relationspfade

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln)
· [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 1, 2, 5, 6 und 7) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md)

**Berührte Spec-Stellen:** `SPEC-238` Nr. 1 a), b), d), e) und f) · `SPEC-235` Nr. 3 und Nr. 7 b) · `SPEC-237` Nr. 4 ·
`SPEC-388` Nr. 1 b), 1 d) und 7 · `SPEC-385` Nr. 4 a) und 8 c) · `SPEC-242` (`PSEUDO-E2E-005`) · `SPEC-460` Nr.
10 und 11 · `SPEC-043` ·
`SPEC-461` Nr. 6 · `SPEC-004` d) bis f) · `SPEC-173` — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-615)

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Berechnete Attribute vergleichen Werte eines pseudonymisierten Attributs richtig, auch zwischen zwei
Objekten und über einen Schlüsselwechsel. Regeln dürfen den Vergleich dafür über Relationspfade nennen. Die Vorschau
rechnet mit demselben Vergleich.

**Ist:** `Evaluator` vergleicht die Formen im Objektzustand. Zwei gleiche Werte unter verschiedenen Schlüsseln gelten
als ungleich, und nach der Vernichtung eines Schlüssels kommt kein Fehler. `RuleChecker.attrType` sperrt deshalb jeden
Pfad zu einem pseudonymisierten Attribut. Es gibt noch kein Release.

**Warum Vergleich und Pfad zusammen:** Ohne Pfad vergleicht eine Regel einen Wert nur mit sich selbst. Der Pfad ohne
den neuen Vergleich ergäbe falsche Ergebnisse.

**Schnitt:** Die frühere Fassung dieses Slice trug auch Speicher, Lesesicht, Start, Prozessschritt und Szenarien. Sie
liegen jetzt in [slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) bis
[slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Vergleich im Prozessschritt und keine Pfade in Prozessfeldern und `when` von `DECIDE` —
  [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
  Bis dahin vergleicht der
  Schritt wie
  heute, und die Sperre dort bleibt.
- Kein `REJECT` und keine Formen gesetzter Werte (`SPEC-238` Nr. 1 c)) —
  [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet die Validierungen an
  diesen Vergleich. Bis dahin bleibt die Sperre der Pfade dort.
- Kein `validate` und `evaluate` mit vorgegebenen Werten —
  [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- Kein Regelteil von `PSEUDO-E2E-005` (Pakete, Vergleich ohne gemeinsamen lesbaren Schlüssel) —
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) führt ihn gegen
  PostgreSQL; hier
  liegen die Teile zu Typdeklaration und Policy-Port.
- Keine Änderung am Vergleich der Policy (`SPEC-385` Nr. 4 a)) — gebaut; sein Ausgang „unbekannt“ gilt in Regeln nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Vergleich:** Die Engine vergleicht zwei `DETERMINISTIC`-Werte über `valueEqualityForms` und zwei
      `TOKENIZED`-Werte über ihre Form. Ein nicht entscheidbarer Vergleich ist `EVALUATION_ERROR`, ein Ausfall
      `PSEUDONYMIZATION_UNAVAILABLE`, beides ohne Mutation.
- [x] **Wege:** Neuberechnung und Vorschau benutzen ihn; die Komposition übergibt der Engine die Quelle im Dekorator,
      mit und ohne `blf-policy`.
- [x] **Übergabe:** Im Ausdruck eines berechneten Attributs sind `exists`, `isNull` und `eq`/`ne` desselben Attributs
      auch über Relationspfade zulässig; jede andere Verwendung bleibt abgewiesen.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] **E2E-Szenarien:** Die Teile von `PSEUDO-E2E-005` zu Typdeklaration und Policy-Port laufen in
      `make e2e-embedded`. Jeder ihrer Teilfälle hat einen Fall mit roter Mutation (§3, Zellen Y1, Y2 und P1 bis P7);
      sein `@spec`-Tag nennt die Kennung. Den Regelteil trägt
      [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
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
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Sperre des Pfads im Ausdruck von `SET_CALCULATED` durch die Prüfung aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) ersetzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (`ProtectedEquality.kt`, `RuleStands.kt`) | neu | Eine Stelle für Lesen, Entscheiden und Fehler. Sie schreibt bei beschädigter Form das Log mit Typ, Objekt und Attribut über `System.Logger`; [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) und [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) benutzen sie |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | prüfen / update | `eq`/`ne` kennen Typ, Objekt, Attribut und Form jedes geschützten Werts |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPreparation.kt`, `RecalculationRunner.kt`, `RuleGraphCalculationPreview.kt` | update | Sicht in der Vorbereitung desselben Auftrags, Überlagerung je Vorschaubild, Fehlercodes |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | `PolicyQuellen.evaluation` an `RecalculationRunner` reichen; slice-634 bindet sie schon, im Dekorator und auch ohne `blf-policy`. Dazu ein Parameter für eine eigene Umsetzung von `PolicyPort`, ohne Angabe gilt `GrantPolicy(grants)` (P1 bis P3). Eine eigene Policy zusammen mit der ausgelieferten weist die Komposition vor der Datenhaltung ab (C3) |
| `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/PseudonymizedAttributeUseTest.kt` | update | U1 bis U5; Zelle R8 aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) wird aufgeteilt |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RuleGraphCalculationPreviewTest.kt` | update | Gemeinsame Sicht auf offene Aufträge für die Vorschau |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/TabellenDatenbank.kt`, `TabellenSql.kt` | update | Anweisungen für Übernahme und Abschluss eines Auftrags und für das Lesen der Beziehungen, soweit C1 und C2 sie brauchen |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/ProtectedCalculationTest.kt` | neu | V1 bis V9, S1 und S2, W1 bis W4 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/GeschuetzteBerechnungTest.kt` | neu | C1 bis C3 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PseudonymRegelDurchstichTest.kt` | neu | V1, V3, Y1, Y2 und P1 bis P3 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PseudonymPolicyDurchstichTest.kt` | neu | P4 bis P7 |
| `tools/repo/process-proof/soll.tsv` | update | Führt heute Formen aus `Basiskomposition.kt` und `RuleChecker.kt`; nachziehen, soweit `make process-proof-check` sie nennt |
| `docs/user/regelpakete.md` | update | Zulässige Vergleiche über Relationen, Fehler nach der Vernichtung eines Schlüssels |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Nachtrag beim Bau.** `ProtectedCalculationTest.kt` verwendet einen eigenen Schreiber mit demselben
Katalog wie die Auswertung. `RuleGraphCalculationPreviewTest.kt` liefert die leere Sicht der Aufträge auch dafür.
`TabellenDatenbank.kt` bindet Zeitparameter und führt den Abschluss eines Auftrags aus. `TabellenSql.kt` vergleicht
die Fälligkeitspositionen. Die bestehenden Übersichten der verbrauchten Auswertungsgrenzen bleiben Gegenproben.
Das JDBC-Doppel hat für die Berechnung `GeschuetzteBerechnungTest.kt` mit der Komposition und dem Worker.
`PseudonymRegelDurchstichTest.kt` und `PseudonymPolicyDurchstichTest.kt` fahren die übrigen Proben mit PostgreSQL.

**Träger.** Der Vergleich in `ProtectedEquality.kt` verwendet eine Lesung je gespeicherter Position im
Ausdruck. `MutationReadView.kt` trennt gesetzte Gleichheitsformen von den unverändert gespeicherten.
`RecalculationFixture.kt` trägt den Weg mit eigener Quelle. Die Bedienhinweise in `docs/user/regelpakete.md`
nennen die geöffneten Pfade. Das Bedienbeispiel löst Befehle und Abfragen über Ports und den Worker aus.

**Größe:** etwa 22 Kotlin-Dateien, davon etwa 8 im Hauptcode.

**Gemeinsame Dateien und Reihenfolge.** Eine fachliche Abhängigkeit besteht zu keinem der beiden ersten:

| Slice | Gemeinsame Dateien |
|---|---|
| [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) | `Basiskomposition.kt`, `RuleChecker.kt`, `tools/repo/process-proof/soll.tsv`, `docs/user/regelpakete.md`, `harness/sensors/test.md` und `durchstich.md`; er ändert außerdem `ProcessStepEvaluation.kt`, einen Aufrufer von `Evaluator` |
| [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) | `Basiskomposition.kt`, `soll.tsv`, `harness/sensors/durchstich.md` |
| [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) | `Evaluator.kt`, `RelationExpressionReads.kt`, `RuleChecker.kt`, `Basiskomposition.kt`; beide übernehmen diesen Stand |

Auf `main` geht zuerst slice-735, dann slice-296, dann dieser Slice, danach slice-704 und slice-635. Die Aufrufe von
`Evaluator` in `ProcessStepEvaluation.kt` und `ValidationRules.kt` bleiben unverändert: Der Vergleich kommt als
Angabe mit Voreinstellung hinzu. `soll.tsv` erzeugt der Slice auf dem Stand nach dem letzten Einmischen von `main`
neu und mischt es nicht von Hand.

**Grundlage auf `4eea5bca1` nach
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).**
Die Grenzen gelten für beide Rechenwege. slice-735 und slice-296 liegen auf `main`.

| Stelle | Heute | Folge |
|---|---|---|
| `PolicyQuellen.evaluation` | gebunden und im Dekorator, ohne Leser; `null`, wenn kein Typ `DETERMINISTIC` führt und die ausgelieferte Policy fehlt | Übergabe an `RecalculationRunner`; ohne Quelle rechnet die Engine weiter (C2) |
| `ReadableEqualityForms.valueEqualityForms` | filtert nach lesbaren `MAC`-Schlüsseln, `null` bleibt `null`, Ausfall `POLICY_UNAVAILABLE` | unverändert; die Engine setzt den Code um (V8) |
| `RecalculationRunner.countsAttempt` | zählt bei `POLICY_UNAVAILABLE` keinen Versuch | Ohne Umsetzung des Codes wartete der Auftrag ohne Ende (W2) |
| `RecalculationRunner.retryConflicts` | wiederholt bei `TransactionFailed` mit `CONFLICT` | `null` aus der Quelle ergibt diese Ausnahme, keinen `ErrorCode` (V9) |
| `RuleGraphCalculationPreview` | wertet auf Vorher- und Nachherbild aus; `MutationReadView.equalityForms` überlagert die Änderung, `valueEqualityForms` delegiert an die gespeicherte Sicht | Der Vergleich erhält je Bild die Änderung für W3 und W4. Die Vorschau besteht allein mit ausgelieferter Policy und liest `PolicyQuellen.preview` |
| `RuleChecker.attributeValueType` | sperrt jeden Pfad zu einem pseudonymisierten Attribut, für alle Arten von Ausdrücken | Die Freigabe gilt allein für `SET_CALCULATED`; der Aufrufer nennt die Art (U5) |
| `PDS-CT-06`, `PDS-CT-07` | belegen Double und PostgreSQL ohne Dekorator und ohne Engine | bleiben unverändert; dieser Slice stützt sich auf sie und ergänzt keinen Vertragsfall |
| Integration | Keine Integrationseinheit kennt die Engine: `blf-persistence-postgresql` hängt nicht von `blf-engine` ab, die Referenzanwendung hat keine | V1 und V3 mit PostgreSQL liegen in `make e2e-embedded` statt in der Integration |
| Eigene Policy in der Basiskomposition | nicht einsetzbar, sie bindet fest `GrantPolicy` oder die ausgelieferte | neuer Parameter (P1 bis P3, C3) |
| Typdeklarationen | `TypeRegistryInvalidTest` belegt beide Fälle als Unit, allein für `TOKENIZED` | Y1 und Y2 je mit beiden Arten |
| `RuleChecker.resultType` | `validation` trennt allein Validierungen von den übrigen Aufrufern | Pfade nur für `Effect.SetCalculated.value` freigeben. Die Freigabe durch `typeOf` bis zur Attributprüfung reichen. Zieltyp, Attribut, Mehrfachheit und Lesepfade des Graphen erhalten (U1 bis U5) |
| `RelationExpressionReads.resolve` | liest Objekte je Pfad vor, trägt Eingabebytes und Fehler im Pfadbild, setzt bei Fehler das Vorlesebudget zurück | Die Formen erst in `eq` und `ne` lesen. `Evaluator.readAttribute` belastet weiter die Pfadbytes und wirft den Pfadfehler am Zugriff. Das Einzelziel liefert die Objektkennung (V7, S2) |
| `Evaluator.evaluatedCall` | erhält die ausgewerteten Argumente in Reihenfolge, kennt fehlende und unbestimmte Werte | Position aus lokalem Objekt oder Einzelziel und Attribut am Operanden mitführen. Fehlende Werte vor dem Formenlesen behandeln. `exists` und `isNull` brauchen keine Formen. Die API von `evaluateStep` und die öffentliche Überladung bleiben erhalten |
| `RecalculationPreparation` | `stands.limits.budget()` je Berechnung. `prepare` und `complete` laufen in verschiedenen Transaktionen | Sicht verzögert je `prepare` an dessen `tx` und Mandanten ohne `restricted` binden. Bei Wiederholung neu binden. Keine Sicht in `Prepared` halten (S1, V8, V9) |
| `RuleGraphCalculationPreview.PreviewImage` | Beide Bilder teilen die Sicht und `PreviewEffort`. Jede Berechnung ruft `stands.limits.budget(budget::step)` auf | Gemeinsamen Schrittzähler erhalten. Im Nachherbild geänderte Werte nach W3/W4 überlagern, unveränderte Attribute desselben Objekts weiter über die Sicht lesen. Die bestehende Behandlung von Auswertungsfehlern und Zeitüberschreitungen getrennt prüfen |
| `ExpressionBudget` in `Evaluator.kt` | `start` und `finish` summieren die Zeit bereits über mehrere Felder, `subject` zählt das Objekt einmal | S2 setzt die Zeitmessung allein um die Lesung der Formen aus. Bis dahin verbrauchte Zeit beibehalten, auch im Fehlerfall. Aufrufe, Eingabe- und Wertbytes der Ausdrücke bleiben gezählt |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | `exists`, `isNull` über einfachen und mehrfachen Pfad | angenommen; Graph nennt Pfad und Attribut | Unit | Sperre bleibt |
| U2 | `eq`/`ne`: ohne Pfad gegen Pfad, zwei verschiedene Pfade zum selben Attribut, je `DETERMINISTIC` und `TOKENIZED` | angenommen | Unit | nur gleiche Pfade gelten als dasselbe Attribut |
| U3 | Pfad zu gleichnamigem Attribut eines anderen Typs; Literal; Ordnung; je Familie eine Funktion; Ergebnis von `SET_CALCULATED` | `RULE_PACKAGE_REJECTED` mit Ausdruckspfad | Unit | Vergleich allein über `attributeId`; Pfadlesung ungeprüft |
| U4 | `eq` mit Mehrfachpfad; `size`, `distinct`, `containsItem` über Mehrfachpfad | abgewiesen | Unit | Sammlung gilt als Einzelwert |
| U5 | Pfad in einem Prozessfeld und im `when` von `DECIDE` und `REJECT` | abgewiesen wie bisher | Unit | Sperre fällt überall; die Zelle wechselt mit [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md), für `REJECT` mit [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) |
| V1 | gleicher Klartext unter demselben Schlüssel; unter zwei aktiven Schlüsseln mit gemeinsamem lesbarem | `eq` wahr, `ne` falsch | Unit und E2E | Vergleich der Form im Objektzustand |
| V2 | verschiedener Klartext mit gemeinsamem lesbarem Schlüssel | `eq` falsch, `ne` wahr | Unit | fehlende gleiche Form gilt als Fehler |
| V3 | kein gemeinsamer lesbarer Schlüssel; gemeinsamer nur vernichtet, Formen noch gespeichert; leere Liste | `EVALUATION_ERROR` ohne Mutation | Unit und E2E | ergibt „ungleich“; unlesbarer Schlüssel zählt |
| V4 | eine oder beide Seiten ohne Wert, auch bei Ausfall von `keys` | Ergebnis fehlt nach `SPEC-460` Nr. 10 a); keine Lesung der Formen | Unit | Fehler aus V3 geht vor |
| V5 | `TOKENIZED` gegen `TOKENIZED`; `D1` neben `T1`; Wert ohne Form (im Objektzustand kein `PseudonymizedValue`) | gleich genau bei gleicher Form, ohne Lesung; die übrigen `EVALUATION_ERROR` | Unit | Weg über Gleichheitsformen; „ungleich“ statt Fehler |
| V6 | `eq(a, a)` und `ne(a, a)` am selben Objekt: mit und ohne Form unter einem lesbaren Schlüssel | mit Form wahr bzw. falsch; ohne Form `EVALUATION_ERROR` | Unit | dieselbe Position gilt ohne Formen als gleich |
| V7 | V3 im nicht gewählten Zweig von `if` und neben `false` in `and`; V3 hinter einem fehlgeschlagenen Pfad | `EVALUATION_ERROR`; im letzten Fall der frühere Fehler des Pfads | Unit | Kurzschluss; Formen werden vorab gelesen |
| V8 | `keys` wirft bzw. überschreitet die Frist; Fehler der Datenhaltung beim Lesen; Regel ohne Vergleich bei Ausfall | `PSEUDONYMIZATION_UNAVAILABLE`; `TransactionFailed` unverändert; die letzte rechnet | Unit | `POLICY_UNAVAILABLE` wird durchgereicht; Ausfall als leere Menge; Lesung vor der Auswertung |
| V9 | beschädigte Form (`PseudonymizedValue`, dessen Text keiner Form nach `SPEC-235` Nr. 3 entspricht); `valueEqualityForms` liefert `null` | `PSEUDONYMIZATION_UNAVAILABLE`, Log mit Objekt und Attribut ohne Form; `TransactionFailed` mit `CONFLICT` | Unit | `EVALUATION_ERROR`; Form im Log |
| S1 | aufzeichnende Quelle: zwei Vergleiche in einer Auswertung, mehrere Regeln in einem `work` | allein `valueEqualityForms`, Mandant und Transaktion der Auswertung, ohne `restricted`, höchstens eine Sicht je `work` | Unit | `find` an der Sicht; eigene Transaktion; Sicht je Vergleich |
| S2 | Vergleich an den Grenzen von Schritten, `maxInputBytes` und `ENGINE_MAX_DURATION` (Gegenproben unten); Fehlertext, Log und Trace | Lesen der Formen zählt nicht; Form und `keyId` stehen nirgends | Unit | Lesen zählt als Schritt oder Zeit; Form in der Meldung |
| W1 | V1 und V3 in der Neuberechnung | Wert geschrieben bzw. nichts geschrieben, Versuch gezählt | Unit | Weg vergleicht noch die Form |
| W2 | V8 in der Neuberechnung bis zur Höchstzahl, danach Behebung und Wiederaufnahme | jeder Durchlauf zählt einen Versuch; bei der Höchstzahl `QUARANTINED`, nichts geschrieben; nach Behebung und Wiederaufnahme gerechnet. Den Code `PSEUDONYMIZATION_UNAVAILABLE` belegt V8 am Vergleich | Unit | Wiederholung ohne Versuch wie bei `POLICY_UNAVAILABLE` |
| W3 | Vorschau: V1; Änderung setzt den verglichenen Wert, mit Formen in `afterEqualityForms`; dasselbe an einem in der Änderung angelegten Objekt | Nachher mit den Formen der Änderung: `afterEqualityForms` geht `valueEqualityForms` vor, das über `MutationReadView` nur Gespeichertes liest (leere Liste, am angelegten Objekt `null`); Vorher mit den gespeicherten | Unit | Formen des vorherigen Werts im Nachher; `valueEqualityForms` zuerst gefragt (`EVALUATION_ERROR` bzw. `CONFLICT`) |
| W4 | Vorschau: gesetzter Wert ohne Formen; V3; Ausfall von `keys`; beschädigte Form | bisheriger Wert nach `SPEC-386` Nr. 4 f); Ausfall `POLICY_UNAVAILABLE`; beschädigte Form: kein bisheriger Wert, die Prüfung auf eigene Vorteile endet mit `POLICY_UNAVAILABLE` | Unit | „ungleich“; `PSEUDONYMIZATION_UNAVAILABLE` in der Vorschau; beschädigte Form gilt als Auswertungsfehler |
| C1 | gebaute Komposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, Regel mit `eq` über einen Pfad | Auftrag `PENDING`, `attempts` 1, Objekt unverändert. Gegenprobe im selben Aufbau mit lesbarem Schlüssel: `COMPLETED`, Wert geschrieben. Den Code belegt V3 | Unit (`make test`) | Quelle ohne Dekorator an die Engine |
| C2 | gebaute Komposition ohne `blf-policy`, Typen allein mit `TOKENIZED`, ohne Quelle: Regel mit `eq` über einen Pfad | Auftrag `COMPLETED`, Wert wahr bei gleicher Form | Unit (`make test`) | Engine verlangt die Quelle bei jedem Vergleich |
| C3 | eigene Policy zusammen mit der ausgelieferten | Bau endet mit `IllegalArgumentException` vor der ersten Verbindung; die Prüfung steht im `init`-Block vor den übrigen Startprüfungen | Unit (`make test`) | Prüfung entfernt; die eigene Policy bleibt ungefragt |

Die Gegenprobe in C1 ist Pflicht: Ohne sie unterscheidet der Fall den Auswertungsfehler nicht von einer Anweisung, die
`TabellenDatenbank` nicht kennt.

**API und Anschluss.** Die Quelle an `RecalculationRunner` erhält einen optionalen Parameter am Ende,
damit bestehende Aufrufe mit Positionsargumenten gültig bleiben. Die vorhandene öffentliche
`Evaluator.evaluate`-Signatur und die Ports bleiben bestehen. Die interne Überladung für Berechnung und
Vorschau erhält den Vergleich. Die Vorschau verwendet die bereits gebundene Sicht mit ihrer bestehenden
Einschränkung. S1 prüft `restricted = null` am Leseweg der Neuberechnung. C1 bis C3 prüfen die Startverdrahtung
auch gegen die Fälle in `PolicyQuellenTest`.

**Gegenproben nach slice-290.** S2 verwendet `EngineLimits` mit steuerbarer Uhr. Für denselben Ausdruck
sind Schrittzahl und Eingabebytes jeweils exakt zugelassen und um eins unterschritten. Eine lange Lesung allein
lässt die Rechnung abschließen. Zwei einzeln zulässige Zeitanteile vor und nach der Lesung überschreiten zusammen
die Frist und ergeben `EVALUATION_TIMEOUT`. Rot unter „Lesung setzt verstrichene Zeit zurück“ und „Pfadbytes frei“.
W3 prüft zusätzlich am geänderten Objekt ein unverändertes Vergleichsattribut. W4 trennt den bisherigen Wert
von `PreviewResult.TimedOut` bei einer Zeitüberschreitung der Rechnung. S1 beobachtet Transaktion und Sicht über
alle Regeln des
Auftrags. Für V8 und V9 müssen die Testdoubles `valueEqualityForms` mit dem tatsächlich gelesenen Wert prüfen.

**Zellen zu `PSEUDO-E2E-005`** (Typdeklaration und Policy-Port), alle in `make e2e-embedded`:

| Zelle | Teilfall | Erwartung | Rote Mutation |
|---|---|---|---|
| Y1 | Typdeklaration mit Datentyp Zahl, je `DETERMINISTIC` und `TOKENIZED` | Registrierung endet mit `TYPE_REGISTRATION_INVALID`, die Meldung nennt `typeId.attributeId`; keine Komposition entsteht | `AttributeReader`: Prüfung des Datentyps entfernt |
| Y2 | nullbares Textattribut mit `@Calculated`, je `DETERMINISTIC` und `TOKENIZED` | wie Y1 | ebenda: `@Calculated` allein am Pflichtattribut geprüft |
| P1 | eigene, aufzeichnende Policy; Anlage mit Wert eines `DETERMINISTIC`-Attributs | Anlage gelingt. Jede aufgezeichnete Anfrage zur Anlage nennt das Attribut in `proposedProtected`; keine trägt an irgendeiner Stelle Klartext oder Form, die Form gelesen am gespeicherten Objekt | `ObjectComponent.create`: `proposed` ohne Abzug der geschützten Attribute |
| P2 | wie P1 mit `TOKENIZED` | wie P1 | `protectedAttributes` nennt allein `DETERMINISTIC` |
| P3 | Wiederholung der Anlagen aus P1 und P2 unter derselben `commandId` | gleiches Ergebnis; die erneuten Anfragen tragen weder Klartext noch Form und nennen das Attribut | `ObjectCommandLedger.replay`: `proposed` ohne Abzug |
| P4 | ausgelieferte Policy, eigener Typ mit `DETERMINISTIC`-Attribut `x`, handelnde Person ohne verknüpfte Identität; eine Erlaubnis ohne Bedingung und ein Verbot mit `not(eq(x, x))`, beide für `object.create` und `object.read`; Anlage mit Wert für `x` | `ACCESS_DENIED`, kein Objekt, keine Form. Gegenprobe unter demselben Modell: Ein gespeichertes Objekt mit Wert für `x` ist lesbar | `ModelEvaluation.matches`: Eine unbekannte Bedingung eines Verbots gilt als nicht erfüllt |
| P5 | wie P4 mit `TOKENIZED` | wie P4, kein Tresoreintrag | wie P4 |
| P6 | wie P4, statt beider Regeln allein eine Erlaubnis mit `eq(x, x)` für `object.create` und `object.read` | `ACCESS_DENIED`, kein Objekt, keine Form. Gegenprobe unter demselben Modell: Ein gespeichertes Objekt mit Wert für `x` ist lesbar | `ModelEvaluation.matches`: Eine unbekannte Bedingung einer Erlaubnis gilt als erfüllt |
| P7 | wie P6 mit `TOKENIZED` | wie P6, kein Tresoreintrag | wie P6 |

Ein tatsächlicher Vergleich ergäbe in P4 bis P7 das Gegenteil, weil `x` sich selbst
gleich ist. Das gespeicherte Objekt der Gegenprobe entsteht mit seinen Gleichheitsformen am Objektspeicher. Alle Zellen
benutzen einen eigenen Typ ohne IAM-Bezug; `identity` und `role` sind allein registriert, weil die Basiskomposition sie
mit der ausgelieferten Policy verlangt. Y1 und Y2 enden vor jeder Verbindung zur Datenhaltung; sie laufen im E2E-Target,
weil das Szenario dort steht.

**Sensorbindung.** Die Zeilen für `make test` und `make e2e-embedded` in `harness/README.md` sowie
`harness/sensors/test.md` und `harness/sensors/durchstich.md` folgen den Fällen im selben Commit.
Die geänderte Verdrahtung verlangt den zusätzlichen Lauf vor dem Review nach §2. An der Closure laufen
`make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für `main`.

**Stand der Prüfung:** Planreview bestanden, mit Nachschau
([Bericht](../../../reviews/2026-12-24-slice-615-plan-review.md)); F-1 bis F-8 sind eingearbeitet.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Boundary (Regeln)“ | U1 bis U4; Veröffentlichung mit [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| ebenda „Negative (Wert für die Policy)“ | P1 bis P7 |
| [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung): Änderung am Pfadende stößt die Neuberechnung an | U1 (Graph nennt Pfad und Attribut); Auslösung unverändert, bestehende Fälle |
| `SPEC-238` Nr. 1 Satz 1: zulässige Formen über Pfade; jede andere abgewiesen | U1 bis U4 |
| Satz 2: gleich, ungleich, nicht entscheidbar | V1, V2, V3 |
| „Zwei Formen `T1` sind genau bei gleicher Form gleich“ | V5 |
| a) Leseweg, Sicht, Mandant, Transaktion, nie `keys`, nie der Port der Policy | S1, C1; `keys` mit [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) |
| b) nur Werte, die die Regel nennt; nichts in der Ausgabe | S1, S2; Pfade bleiben im Mandanten, bestehende Fälle |
| b) Leserechte und `pseudonym.query` des Aufrufs | Ausnahme: gilt für `validate` und `evaluate` — [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) gesetzte Werte | Vorschau W3; `REJECT` mit [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md); `validate` und `change` mit [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| d) Formen des gelesenen Werts, frühere Version | V1 am geltenden Stand; frühere Version mit [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| d) Objekt inzwischen gelöscht | V9 |
| e) nicht entscheidbar; fehlender Wert geht vor | V3, V4, V5, V6 |
| f) Ausfall, Datenhaltung, erst beim Vergleich, Grenzen | V7, V8, S2 |
| f) Neuberechnung nach `SPEC-004` d) bis f) | W2 |
| Vorschau: Überlagerung und Fehler nach `SPEC-388` Nr. 1 d) | W3, W4 |
| `SPEC-235` Nr. 3: beschädigte Form | V9, W4 |
| `SPEC-043` und `SPEC-460` Nr. 11: Grenzen je Regel und Objekt | S2, bestehende Fälle in `RecalculationLimitsTest`; gemeinsames Budget der Prozessfelder mit slice-290 |
| `SPEC-460` Nr. 10 b): kein Kurzschluss; `SPEC-461` Nr. 6 | V7 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function: Komposition; Werte; Sicht; Ausfall | C1 mit V3 für den Code; V1, V5; S1; V8. „Gesetzter Wert“ mit [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), „frühere Version“ mit [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| `SPEC-388` Nr. 1: Quelle der Engine Pflicht allein bei `DETERMINISTIC` oder mit `blf-policy` | C2; Start mit [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md), der zwei `D1`-Werte ohne gebundene Quelle ausschließt |
| `SPEC-388` Nr. 1, `SPEC-101`: eigene Umsetzung des Policy-Ports | P1 bis P3, C3 |
| `SPEC-235` Nr. 1: nur Text, nicht berechnet, `TYPE_REGISTRATION_INVALID` mit Feldpfad | Y1, Y2 |
| `SPEC-385` Nr. 4 a) und 8 c): vorgeschlagener Wert ist unbekannt | P4 bis P7 |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function: ungültige Ausdrücke vor der Veröffentlichung abgelehnt | U3, U4 |
| `PSEUDO-E2E-005`: Typdeklaration mit Zahl, mit `@Calculated` | Y1, Y2 |
| `PSEUDO-E2E-005`: Anlage bei eigener, aufzeichnender Policy, beide Arten; keine Anfrage mit Klartext oder Form; `proposedProtected` | P1, P2, P3 |
| `PSEUDO-E2E-005`: Anlage bei der ausgelieferten mit Verbot bzw. allein Erlaubnis, beide Arten; `ACCESS_DENIED` | P4, P5 / P6, P7 |
| `PSEUDO-E2E-005`: Pakete, Vergleich ohne gemeinsamen lesbaren Schlüssel; `-011`, `-014` | [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| DoD Vergleich / Wege / Übergabe | V1 bis V9, S1, S2 / W1 bis W4, C1 bis C3 / U1 bis U5 |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PseudonymizedAttributeUseTest` „ueber einen Relationspfad ist jede Verwendung abgewiesen“ | `PseudonymizedAttributeUseTest` „einfache Pfade zum selben geschuetzten Attribut tragen den Vergleich und den Lesegraphen“ | `PseudonymizedAttributeUseTest` „ein Pfad gibt weder fremde Attribute noch Sammlungen oder Ausdruecke frei“ · `PseudonymizedAttributeUseTest` „der Vergleich am Pfad bleibt in Bedingungen und Befehlen gesperrt“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Abgleich nach slice-641:** Auf `e8d49ac0f` liegt slice-641 in `done/`. Die Hauptdateien in §3 stimmen
mit dem geprüften Stand nach slice-290 überein. Das [Planreview](../../../reviews/2026-12-27-slice-615-abgleich.md)
nennt den Abgleich als Startbedingung.
Die Stempel, `soll.tsv`, die Matrix und die Sensoren beruhen auf dem Stand nach der Closure von slice-641.
Der bisherige Prozessweg über `Evaluator.evaluateStep` behält seine Regeln und das gemeinsame Budget der Felder.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-24 freigegeben, sobald slice-735 und slice-296 auf `main` liegen.

**Einplanung** (`open` → `next`): Planreview bestanden
([Bericht](../../../reviews/2026-12-24-slice-615-plan-review.md)).

**Start** (`next` → `in-progress`):
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) und
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegen auf `main` (gemeinsame
Dateien, §3), und kein Slice in `in-progress/` nennt in §3 `Evaluator.kt` oder `RuleChecker.kt`. Der Abgleich in §3 ist
gegen diesen Stand wiederholt. Fachliche Vorgänger, erfüllt:
[slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md),
[slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) und
[slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) liegen in `done/`.
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) muss nicht fertig sein: Die
Fälle schreiben Objekte mit Formen am Objektspeicher.
[slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet `REJECT`
erst nach diesem
Slice an; [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) ist kein
Vorgänger.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Vorschau geht mit W3 und W4 in einen eigenen Slice davor. Die Sperre der Pfade
  fällt erst, wenn Neuberechnung und Vorschau umgestellt sind.
- `in-progress` → `open` (blockiert): Die Quelle ist in der Neuberechnung nicht in derselben Transaktion bindbar.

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

- Bis [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) vergleicht der
  Prozessschritt
  noch die Formen: Nach der Vernichtung eines Schlüssels ergibt `eq(a, a)` dort „wahr“ statt eines Fehlers. Dasselbe
  gilt bis [slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) für Validierungen.
  Über Pfade bleiben beide gesperrt — **Ausgang:** eingetreten.
  P2 in slice-635 und R3 in slice-704 prüfen den Vergleich nach der Schlüsselvernichtung.
- Eine zusätzliche Lesung je verglichenem Objekt kann die Neuberechnung großer Mengen verlangsamen — **Ausgang:** weiter
  offen. S1 belegt die gemeinsame Sicht. Die Dauer für große Mengen bleibt ungemessen, siehe
  [Register](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-615.md).
- Übernommen aus §6 von
  [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md): `GuardFixture` und
  `DecisionFixture` stellen `equalityForms`, reichen `valueEqualityForms` aber an die innere Sicht weiter. Nach dem
  Abgleich benutzt sie allein der Testquellsatz von `blf-policy`, und die Policy ruft `valueEqualityForms` nicht; die
  Fälle dieses Slice liegen in `blf-engine` und der Referenzanwendung. Dort besteht dieselbe Gefahr an der Sicht in
  `RuleGraphCalculationPreviewTest.kt`: Sie nennt zu jedem Objekt die leere Liste, und W3 und W4 sähen allein den
  bisherigen Wert. Diese Fälle stellen eine Sicht mit Formen je Wert — **Ausgang:** entfallen.
  W3 prüft gesetzte und unveränderte Attribute getrennt.
  W4 prüft den Ausfall der Quelle. Beide Gegenproben nennt die Verifikation in §7.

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

**2026-12-27** · Das [Review](../../../reviews/2026-12-27-slice-615.md) fand zwei Lücken in S1 und S2.
Die [Nachschau](../../../reviews/2026-12-27-slice-615-nachschau.md) schließt F-1 und F-2.
Die [Verifikation](../../../reviews/2026-12-27-slice-615-verifikation.md) bestätigt die drei Lieferpunkte
und die getrennten Gegenproben der Regelprüfung, der Engine und der Policy.
Die [Validierung](../../../reviews/2026-12-27-slice-615-validierung.md) belegt am PostgreSQL-Durchstich,
dass der Vergleich nach dem Schlüsselwechsel gelingt und der Auftrag nach Verlust des letzten gemeinsamen
lesbaren Schlüssels zur Wiederholung ansteht. Das Objekt behält seinen Stand.
Die persönliche Betreiberabnahme steht aus.

**Läufe** · Vor dem Review endete `make e2e-embedded` auf `1444e02a9` mit Exit 0.
`make gates` bestand auf `1ebccb01d`. Auf `a8a91e024` liefen an der Closure `make e2e-embedded` und
`make keycloak-e2e-embedded` nacheinander mit jeweils Exit 0.
`make stempel-check` meldete auf diesem Stand
keine ungültige Einheit. Auf `main` bestand `make gates`.

**Lerneintrag** · Für eine Zeitgrenze über eine Lesepause muss jeder Abschnitt einzeln unter der Grenze bleiben.
S2 belastet die Auswertung vor der Pause mit 600 000 ns und danach mit 400 000 oder 400 001 ns. Erst die Summe
trennt die zulässige Millisekunde von ihrer Überschreitung. S1 vergleicht die Transaktion beim Öffnen der Sicht
mit der Transaktion der Objektlesung nach Identität. Die Gegenprobe wechselt allein die Transaktion im selben
Mandanten. Bei Schleifen braucht jeder Teilfall seinen eigenen Fehlernachweis, weil der erste Fehler den Lauf
der folgenden Varianten abbrechen kann.

**Register** · [S1 und S2](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-615.md)
gehören zu `BEO-ALL/test-belegt-nicht-was-sein-name-sagt`. Der
[Leseaufwand](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-615.md)
bleibt bei `BEO-ALL/aufwand-der-formen-je-wert-ungemessen`. Die drei Paarungen prüft die Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-rules`, `blf-engine`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, gegen das
[Register](../observations/README.md) am Stand `4eea5bca1` wiederholt:
`BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (Vergleich über
die Form im Objektzustand).

Alle berührten Sub-Areas GF.
