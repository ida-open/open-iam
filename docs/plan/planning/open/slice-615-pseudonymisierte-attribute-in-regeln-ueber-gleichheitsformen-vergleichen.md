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
`SPEC-388` Nr. 1 b), 1 d) und 7 · `SPEC-460` Nr. 10 · `SPEC-461` Nr. 6 · `SPEC-004` d) bis f) · `SPEC-173` — gelesen,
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
[slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Vergleich im Prozessschritt und keine Pfade in Prozessfeldern und `when` von `DECIDE` —
  [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md). Bis dahin vergleicht der Schritt wie
  heute, und die Sperre dort bleibt.
- Kein `REJECT` und keine Formen gesetzter Werte (`SPEC-238` Nr. 1 c)) —
  [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet die Validierungen an
  diesen Vergleich. Bis dahin bleibt die Sperre der Pfade dort.
- Kein `validate` und `evaluate` mit vorgegebenen Werten —
  [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- Keine Änderung am Vergleich der Policy (`SPEC-385` Nr. 4 a)) — gebaut; sein Ausgang „unbekannt“ gilt in Regeln nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vergleich:** Die Engine vergleicht zwei `DETERMINISTIC`-Werte über `valueEqualityForms` und zwei
      `TOKENIZED`-Werte über ihre Form. Ein nicht entscheidbarer Vergleich ist `EVALUATION_ERROR`, ein Ausfall
      `PSEUDONYMIZATION_UNAVAILABLE`, beides ohne Mutation.
- [ ] **Wege:** Neuberechnung und Vorschau benutzen ihn; die Komposition übergibt der Engine die Quelle im Dekorator,
      mit und ohne `blf-policy`.
- [ ] **Übergabe:** Im Ausdruck eines berechneten Attributs sind `exists`, `isNull` und `eq`/`ne` desselben Attributs
      auch über Relationspfade zulässig; jede andere Verwendung bleibt abgewiesen.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `PSEUDO-E2E-005` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat
      einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht. Hier liegen die Teile zu Typdeklaration und Policy-Port; den Regelteil trägt
      [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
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
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Sperre des Pfads im Ausdruck von `SET_CALCULATED` durch die Prüfung aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) ersetzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (neue Klasse für den Vergleich) | neu | Eine Stelle für Lesen, Entscheiden und Fehler; [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) und [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) benutzen sie |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt`, `RelationExpressionReads.kt` | update | `eq`/`ne` kennen Typ, Objekt, Attribut und Form jedes geschützten Werts |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPreparation.kt`, `RecalculationRunner.kt`, `RuleGraphCalculationPreview.kt` | update | Leseweg je Weg, Fehlercodes |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `PolicyQuellen.kt` | update | `PolicyQuellen.evaluation` an die Engine reichen; slice-634 bindet sie schon, im Dekorator und auch ohne `blf-policy` |
| `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/PseudonymizedAttributeUseTest.kt` | update | U1 bis U4; Zelle R8 aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) wird aufgeteilt |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/` (neue Klasse), `RecalculationTest.kt`, `RuleGraphCalculationPreviewTest.kt`, `RecalculationFixture.kt`, `InMemory.kt` | neu / update | V1 bis V9, S1, W1 bis W4 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (neue Klasse) | neu | C1 |
| neuer Integrationsfall der Referenzanwendung bzw. in `ObjektUndRelationsspeicherIntegrationTest.kt` | neu | V1 und V3 mit PostgreSQL |
| `tools/repo/process-proof/` | update | Sollform der geänderten Dateien, soweit `make process-proof-check` sie nennt |
| `docs/user/regelpakete.md` | update | Zulässige Vergleiche über Relationen, Fehler nach der Vernichtung eines Schlüssels |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 18 Kotlin-Dateien. **Gemeinsame Dateien:** `Evaluator.kt`, `RelationExpressionReads.kt` und
`RuleChecker.kt` auch mit
[slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), der diesen Stand übernimmt;
`Basiskomposition.kt` mit [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | `exists`, `isNull` über einfachen und mehrfachen Pfad | angenommen; Graph nennt Pfad und Attribut | Unit | Sperre bleibt |
| U2 | `eq`/`ne`: ohne Pfad gegen Pfad, zwei verschiedene Pfade zum selben Attribut, je `DETERMINISTIC` und `TOKENIZED` | angenommen | Unit | nur gleiche Pfade gelten als dasselbe Attribut |
| U3 | Pfad zu gleichnamigem Attribut eines anderen Typs; Literal; Ordnung; je Familie eine Funktion; Ergebnis von `SET_CALCULATED` | `RULE_PACKAGE_REJECTED` mit Ausdruckspfad | Unit | Vergleich allein über `attributeId`; Pfadlesung ungeprüft |
| U4 | `eq` mit Mehrfachpfad; `size`, `distinct`, `containsItem` über Mehrfachpfad | abgewiesen | Unit | Sammlung gilt als Einzelwert |
| U5 | Pfad in einem Prozessfeld und im `when` von `DECIDE` und `REJECT` | abgewiesen wie bisher | Unit | Sperre fällt überall; die Zelle wechselt mit [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md), für `REJECT` mit [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) |
| V1 | gleicher Klartext unter demselben Schlüssel; unter zwei aktiven Schlüsseln mit gemeinsamem lesbarem | `eq` wahr, `ne` falsch | Unit und Integration | Vergleich der Form im Objektzustand |
| V2 | verschiedener Klartext mit gemeinsamem lesbarem Schlüssel | `eq` falsch, `ne` wahr | Unit | fehlende gleiche Form gilt als Fehler |
| V3 | kein gemeinsamer lesbarer Schlüssel; gemeinsamer nur vernichtet, Formen noch gespeichert; leere Liste | `EVALUATION_ERROR` ohne Mutation | Unit und Integration | ergibt „ungleich“; unlesbarer Schlüssel zählt |
| V4 | eine oder beide Seiten ohne Wert, auch bei Ausfall von `keys` | Ergebnis fehlt nach `SPEC-460` Nr. 10 a); keine Lesung der Formen | Unit | Fehler aus V3 geht vor |
| V5 | `TOKENIZED` gegen `TOKENIZED`; `D1` neben `T1`; Wert ohne Form | gleich genau bei gleicher Form, ohne Lesung; die übrigen `EVALUATION_ERROR` | Unit | Weg über Gleichheitsformen; „ungleich“ statt Fehler |
| V6 | `eq(a, a)` und `ne(a, a)` am selben Objekt: mit und ohne Form unter einem lesbaren Schlüssel | mit Form wahr bzw. falsch; ohne Form `EVALUATION_ERROR` | Unit | dieselbe Position gilt ohne Formen als gleich |
| V7 | V3 im nicht gewählten Zweig von `if` und neben `false` in `and`; V3 hinter einem fehlgeschlagenen Pfad | `EVALUATION_ERROR`; im letzten Fall der frühere Fehler des Pfads | Unit | Kurzschluss; Formen werden vorab gelesen |
| V8 | `keys` wirft bzw. überschreitet die Frist; Fehler der Datenhaltung beim Lesen; Regel ohne Vergleich bei Ausfall | `PSEUDONYMIZATION_UNAVAILABLE`; `TransactionFailed` unverändert; die letzte rechnet | Unit | `POLICY_UNAVAILABLE` wird durchgereicht; Ausfall als leere Menge; Lesung vor der Auswertung |
| V9 | beschädigte Form; `valueEqualityForms` liefert `null` | `PSEUDONYMIZATION_UNAVAILABLE`, Log mit Objekt und Attribut ohne Form; `CONFLICT` | Unit | `EVALUATION_ERROR`; Form im Log |
| S1 | aufzeichnende Quelle: zwei Vergleiche in einer Auswertung, mehrere Regeln in einem `work` | allein `valueEqualityForms`, Mandant und Transaktion der Auswertung, ohne `restricted`, höchstens eine Sicht je `work` | Unit | `find` an der Sicht; eigene Transaktion; Sicht je Vergleich |
| S2 | Vergleich an den Grenzen von Schritten, `maxInputBytes` und `ENGINE_MAX_DURATION`; Fehlertext, Log und Trace | Lesen der Formen zählt nicht; Form und `keyId` stehen nirgends | Unit | Lesen zählt als Schritt oder Zeit; Form in der Meldung |
| W1 | V1 und V3 in der Neuberechnung | Wert geschrieben bzw. nichts geschrieben, Versuch gezählt | Unit | Weg vergleicht noch die Form |
| W2 | V8 in der Neuberechnung bis zur Höchstzahl, danach Behebung und Wiederaufnahme | `QUARANTINED` mit `PSEUDONYMIZATION_UNAVAILABLE`; danach gerechnet | Unit | Wiederholung ohne Versuch wie bei `POLICY_UNAVAILABLE` |
| W3 | Vorschau: V1; Änderung setzt den verglichenen Wert, mit Formen in `afterEqualityForms`; dasselbe an einem in der Änderung angelegten Objekt | Nachher mit den Formen der Änderung: `afterEqualityForms` geht `valueEqualityForms` vor, das über `MutationReadView` nur Gespeichertes liest (leere Liste, am angelegten Objekt `null`); Vorher mit den gespeicherten | Unit | Formen des vorherigen Werts im Nachher; `valueEqualityForms` zuerst gefragt (`EVALUATION_ERROR` bzw. `CONFLICT`) |
| W4 | Vorschau: gesetzter Wert ohne Formen; V3; Ausfall von `keys` | bisheriger Wert nach `SPEC-386` Nr. 4 f); Ausfall `POLICY_UNAVAILABLE` | Unit | „ungleich“; `PSEUDONYMIZATION_UNAVAILABLE` in der Vorschau |
| C1 | gebaute Komposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, Regel mit `eq` über einen Pfad | `EVALUATION_ERROR` | Unit (`make test`) | Quelle ohne Dekorator an die Engine |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1 Satz 1: zulässige Formen über Pfade; jede andere abgewiesen | U1 bis U4 |
| Satz 2: gleich, ungleich, nicht entscheidbar | V1, V2, V3 |
| „Zwei Formen `T1` sind genau bei gleicher Form gleich“ | V5 |
| a) Leseweg, Sicht, Mandant, Transaktion, nie `keys`, nie der Port der Policy | S1, C1; `keys` mit [slice-634](../in-progress/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) |
| b) nur Werte, die die Regel nennt; nichts in der Ausgabe | S1, S2; Pfade bleiben im Mandanten, bestehende Fälle |
| b) Leserechte und `pseudonym.query` des Aufrufs | Ausnahme: gilt für `validate` und `evaluate` — [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) gesetzte Werte | Vorschau W3; `REJECT` mit [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md); `validate` und `change` mit [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| d) Formen des gelesenen Werts, frühere Version | V1 am geltenden Stand; frühere Version mit [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| d) Objekt inzwischen gelöscht | V9 |
| e) nicht entscheidbar; fehlender Wert geht vor | V3, V4, V5, V6 |
| f) Ausfall, Datenhaltung, erst beim Vergleich, Grenzen | V7, V8, S2 |
| f) Neuberechnung nach `SPEC-004` d) bis f) | W2 |
| Vorschau: Überlagerung und Fehler nach `SPEC-388` Nr. 1 d) | W3, W4 |
| `SPEC-235` Nr. 3: beschädigte Form | V9 |
| `SPEC-460` Nr. 10 b): kein Kurzschluss; `SPEC-461` Nr. 6 | V7 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function: Komposition; Werte; Sicht; Ausfall | C1; V1, V5; S1; V8. „Gesetzter Wert“ mit [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md), „frühere Version“ mit [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function: ungültige Ausdrücke vor der Veröffentlichung abgelehnt | U3, U4 |
| `PSEUDO-E2E-005`, `-011`, `-014` | [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| DoD Vergleich / Wege / Übergabe | V1 bis V9, S1, S2 / W1 bis W4, C1 / U1 bis U5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md),
[slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) und
[slice-634](../in-progress/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) liegen in `done/`.
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) muss nicht fertig sein: Die
Fälle schreiben Objekte mit Formen am Objektspeicher.
[slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet `REJECT` erst nach diesem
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

- Bis [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) vergleicht der Prozessschritt
  noch die Formen: Nach der Vernichtung eines Schlüssels ergibt `eq(a, a)` dort „wahr“ statt eines Fehlers. Dasselbe
  gilt bis [slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) für Validierungen. Über Pfade
  bleiben beide gesperrt — **Ausgang:** bei der Closure.
- Eine zusätzliche Lesung je verglichenem Objekt kann die Neuberechnung großer Mengen verlangsamen — **Ausgang:** bei
  der Closure.
- Übernommen aus §6 von
  [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md): `GuardFixture` und
  `DecisionFixture` in `blf-policy` stellen `equalityForms`, reichen `valueEqualityForms` aber an die innere Sicht
  weiter. Eine Testsicht, die ein Fall dieses Slice benutzt, setzt beide Operationen selbst um; sonst kann sie einen
  Fehler verdecken — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-rules`, `blf-engine`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (Vergleich über
die Form im Objektzustand).

Alle berührten Sub-Areas GF.
