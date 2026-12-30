# Slice slice-648: Entzug im Zweifel ausführen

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
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1, 4 und 5

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 a) bis c), e), Nr. 4 a) (3), (5), d) bis f), h) dritter Fall und i) ·
`SPEC-402` Nr. 7 d), e) · `SPEC-457` Nr. 6 · `SPEC-124` (`results`) · `SPEC-462` Nr. 3 · `SPEC-441`
Nr. 4 f) · `SPEC-123` (`REVOKED_IN_DOUBT`) · `SPEC-542` Anm. 10 Nr. 7 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-648)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Greift der Vorrang von N bei offener Position nicht und hätte die Ereignisgrundlage O bei
irgendeinem Wert der offenen Position zu einem Entzug geführt, entzieht
der Prozess, statt zu enden. Eine Person kann einen fälligen Entzug damit nicht verhindern, indem sie danach eine
Eingabe löscht oder ändert. Das Audit nennt den Grund `REVOKED_IN_DOUBT`.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-648-plan-review.md), F-1): Den Entzug
neben einem unbestimmten Attribut trägt
[slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine anderen Befehle im Zweifel: Ein `UPDATE_OBJECT` wirkt nicht im Zweifel, auch wenn es etwas einschränkt
  (`SPEC-401` Nr. 4 a) (5)).
- Keine offenen berechneten Attribute —
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md);
  hier entsteht die offene Position aus einer direkten Eingabe.
- Kein unbestimmtes Attribut auf N, auch nicht am `EVALUATE_RULE` —
  [slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md); ob O das Attribut aus der
  Ereignisversion trägt, sagt erst die Abfrage aus
  [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).
- Den Vergleich gleicher Werte an einem pseudonymisierten Attribut trägt
  [slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md).
- Kein Halt vor `INVOKE_ACTIVITY` im Test —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) führt
  den Schritt ein und ergänzt die Zelle.
- Kein Wiederherstellen einer im Zweifel entzogenen Rolle: Das macht die Folgeinstanz, wenn die Regel sie ergibt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Entzug:** Ohne Vorrang von N wirkt der erste mögliche `END_ASSIGNMENT` oder `DELETE_RELATION` mit bestehendem
      Ziel, auch hinter Warteschritten, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`. Vorbereitung,
      Wegwechsel und
      Folgeinstanz folgen `SPEC-401` Nr. 4 d) bis f).
- [x] **Audit:** Jeder Commit, der diesen Weg wählt oder ausführt, nennt `REVOKED_IN_DOUBT` vor jedem anderen Grund.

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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, die Suche nach möglichen Befehlen aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) | update | zweiter Ausgang |
| `ProcessWegwechsel.kt`, `ProcessCommandStep.kt`, `ProcessKernel.kt`, `OpenRoutes.kt` (`blf-process`) | update | Weg zum Warteschritt, Ausführung, Grund |
| `OpenRevocations.kt` (`blf-process`) | neu | Entzugswege, Reihenfolge und Belege |
| `RouteConditions.kt` (`blf-process`) | neu | Z16 b), Bedingungen aller Wege beim Zusammenlauf und erste passende Wahl |
| `ProcessFieldEvidence.kt` (`blf-process`) | update | Beleg `NOT_EVALUATED` (Z2) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditProcessSelection.kt`, `tools/repo/ports/signaturstand.txt` | update | neuer Grund |
| `ProcessReadCauses.kt` (`blf-api`), `ProcessStepEvaluation.kt`, `Evaluator.kt` (`blf-engine`) | update | Z8, neueste Träger auch bei offener Bedingung im selben Aufruf |
| `ProcessStepReadCausesTest.kt` (`blf-testing`) | update | Z8, direkte Eingabe und Relationspfad in der Engine |
| `StandwahlFixture.kt`, `ProcessCommandStepTest.kt`, `ProcessRevocationTest.kt`, `AuditProcessSelectionSupplementTest.kt`, `AuditProcessSelectionTest.kt`, `ProcessOriginalPseudonymTest.kt`, `ProcessResultKernelTest.kt` | update / neu | Zellen der Stufe Unit |
| `ProzessEreignisgrundlageDurchstichTest.kt`, `ProzessUrheberFixture.kt` | update | Z1, wie slice-641 |
| `docs/user/betrieb-audit.md`, `docs/user/auftraege-und-warteschlangen.md`, `docs/user/regelpakete.md` | update | Bedeutung des Grunds und was zu prüfen ist |
| `tools/repo/process-proof/JvmProofPolicy.java`, `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Abgleich vor Code (2026-12-30).** `OpenRoutes.search` aus slice-641 führt beide Wege auch über
`EMIT_EVENT` für die Betroffenheit. Für den Entzug hält die Suche jede Kantenmenge einmal fest.
Die Kanten tragen die möglichen Belegungen der offenen Verzweigungen in einem reduzierten geordneten
binären Entscheidungsdiagramm. Für jedes Ziel gilt die erste Belegung in der Reihenfolge `then`, `otherwise`.
Die festgestellten Regelresultate und der gelaufene Anfang binden den Weg vor jeder bestätigten Wirkung.
`ProcessCommandStep.candidate` bindet die Vorbereitung an Schritt und Transaktion. Die
Vorrangprüfung für N bleibt vor dem Entzug. Z15 hat deshalb einen gesperrten oder abgewiesenen N-Zweig.
`ProcessStepAudit` sammelt bereits alle Entwürfe. Der Fehlerabschluss in `ProcessKernel.fail` schreibt zusätzlich
zum Auswahlereignis die vom Handler mitgegebene Abweisung. Das Testkit prüft die offene Position vor dem
Pseudonymschutz aus slice-787 mit und ohne möglichen Entzug.
Die Prüfung hinter einem `INVOKE_ACTIVITY` bleibt bei slice-297.

**Gelesen wurden** außerdem `SPEC-401` Nr. 4 g) und `SPEC-457` Nr. 5 b).

**Benannt statt gebaut.** Aus den Boundary- und Negative-Kriterien des Bezugs hält dieser Weg den Schutz vor
eigenen Vorteilen beim Entzug (Z8) und die spätere Änderung am Pfad zum Entzug (Z1). Die übrigen Verbote und Grenzen
für Veröffentlichung, Wiederholung, Nachrichten, Broker und Fristen sowie für Policy-Auswertung, Rechteverwaltung,
Zielsysteme und andere Prozessbefehle liegen außerhalb der Wahl nach `SPEC-401` Nr. 4 a) (5), zweiter Ausgang.
Das Weiterlaufen bei einem gescheiterten Schritt nach k) trägt
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md).
Die Liefer-Punkte gelten für die in §1 genannten direkten Eingaben.

**Bestehendes Ziel:** Der Schritt bereitet die gefundenen Entzüge in ihrer Reihenfolge mit `prepare` vor, nach der
Instanzsperre und mit den Urhebern von O und N. `NO_EFFECT` heißt: Das Ziel besteht nicht, der nächste folgt. Eine
Abweisung heißt: Es besteht, und der dritte Ausgang gilt. Liegt der Entzug hinter einem Warteschritt, verwirft der
Schritt die Vorbereitung und setzt den Weg fest. `apply` folgt allein am fälligen Befehl.

**Abgleich mit slice-312.** Das nur auf einem Weg vorhandene Regelresultat macht den daraus geschriebenen Wert
auf O offen. `ProcessResultKernelTest` prüft den Eintrag und anschließend Z1 mit Entzug und Z6 mit
Schreibbefehl. Die feste Verzweigung überspringt den Regelschritt weiterhin auf allen Wegen.

**Zusammenläufe und Eingaben der offenen Bedingung.** Z17 prüft auch den gelaufenen Weg vor einer bestätigten
Schreibung oder Meldung sowie eine nur auf einem Weg ausgewertete Regel vor dem nächsten Branch. Z7 schließt
entgegengesetzte Ergebnisse derselben Regel auf einem Weg aus. Z8 nennt den Urheber einer weiteren direkten
Eingabe der offenen Bedingung, einmal bei einem bekannten Wert und einmal bei zwei offenen Eingaben.
Gegenproben verwerfen am Zusammenlauf die Unterscheidung nach dem gelaufenen Anfang, erlauben bei fehlendem
Resultat auch `then`, lösen die Bindung der ersten Verzweigung oder berücksichtigen allein den ersten offenen
Eingang der Bedingung.

**Offene Rollenkennung.** Z5 nutzt in beiden Zweigen des kopierenden Ausdrucks eine UUID. Die Lesung auf O
stammt aus einem gelöschten Pfadziel. Der Test prüft den offenen Wert des Eintrags und die gültige UUID
der Rolle am gesperrten Stand. Die Gegenprobe liest die Befehlsfelder am gesperrten Stand und bereitet
den Entzug dieser Rolle vor. Die Handler des Kernfalls sind Doubles. Der Fall prüft die Auswahl vor
der Handlerwirkung und ersetzt keine Typprüfung eines Pakets.

**Getrennte Wege.** Z17 prüft auch den Wegwechsel bis zum Entzug, wenn eine zutreffende Regel allein
auf dem getrennten Weg zur Vergabe liegt. Ohne diese Regel folgt die Verzweigung `otherwise`. Ein Vergleich
mit der direkten Ausführung für beide Antworten der offenen Regel prüft die Menge erreichbarer Befehle,
den ersten Entzugsweg und die am fälligen Befehl sichtbaren Ergebnisse. Er variiert die Richtung des
ersten Sprungs, den Zusammenlauf vor der zweiten Verzweigung, die Bezugsregel, ihr Ergebnis und die
Richtung zum Entzug. Eine gemeinsame Kantenwahl bestimmt aus den Ankünften die möglichen Befehle.
Für den Entzug gilt zusätzlich die Bedingung, dass keine frühere Wirkung aussteht. Gegenproben verwenden
ein fremdes positives Ergebnis, lassen eine widersprüchliche Wahl zu oder übernehmen am fälligen Befehl
das Ergebnis eines getrennten Zweigs. Die JVM-Form von `OriginalStateRecording.inputs` bindet beide
JDKs an den Zugriff auf die sichtbaren Ergebnisse über `OpenRoutes.getResults` und `Map.get`.

**Gleiches Ziel.** Z3 prüft eine erste Verzweigung mit demselben Ziel für beide Antworten, danach eine
zweite offene Regel und eine erneute Verzweigung zur ersten Regel. Die Reihenfolge `then` vor `otherwise` gilt
ab der ersten Wahl. Gegen die direkte Ausführung beider Regeln steht die Relation vor der Zuweisung. Der
Prozess löst die Relation genau einmal. Eine Gegenprobe bindet die erste Antwort erst beim späteren Sprung
zu verschiedenen Zielen.

**Träger und Kantenmengen.** Z8 prüft außerdem eine zweite offene Bedingung nur auf O. Dort stammt ein
Urheber allein aus dem neuesten Stand der gelesenen Position. Die Auswertung liest auch nach der ersten
offenen Eingabe die übrigen Positionen. Dieselbe Auswertung meldet die Urheber über `OpenConditionReads`
am internen Abbruch. Z8 prüft in der Engine die direkte Lesung und die Kantenmenge samt Pfadziel vor
oder nach der offenen Position. Z16 b) zählt in einer kurzen Reihe von Zusammenläufen die Übernahme der
Kantenmengen. Wiederholte Abfragen hinter dem nächsten Befehl erzeugen davor keine weiteren Wege im Speicher.
Nach den Zusammenläufen prüft Z16 b) die Auswahl selbst vor bereits bestätigter Schreibung oder Meldung,
auf dem jeweils letzten möglichen Weg. Eine widersprüchliche Verzweigung lässt kein Ziel übrig. Die Auswahl
greift dabei höchstens einmal auf den beobachteten Eintrag der Schrittliste zu. Die Prüfung auf ein erstes
Ziel und die Vorbereitung verwenden denselben Iterator. Gegenproben lassen die Träger weg, übernehmen dieselbe
Kantenmenge mehrfach oder durchsuchen den Schritt nach dem Zusammenlauf wiederholt.

**Z2 am folgenden Schreibschritt.** Die offene Position stammt aus der Kopie über das gelöschte Pfadziel
(`SPEC-401` Nr. 4 a) (5)). Beim Wegwechsel und beim Entzug fehlt dem Resultat die Entscheidung. Am folgenden
`UPDATE_OBJECT` prüft der Fall für diesen festgehaltenen Weg direkt mit `ProcessFieldEvidence`, dass im
Feldbeleg sowohl `decisions` als auch `branches` für die offene Regel `NOT_EVALUATED` ohne Kennung tragen.
Der Aufruf des Schreibschritts selbst wertet die Regel auf O und N neu aus und endet hier ohne Schreibung
(`SPEC-401` Nr. 4 a) (5), kein Entzug mehr möglich). Ein unbestimmtes Attribut nach (7) kommt im Fall nicht vor.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | Fall drittens aus Nr. 4 h): Pfadobjekt gelöscht, N entzieht nichts mehr, O könnte entziehen | Rolle endet, `REVOKED_IN_DOUBT`, eine Folgeinstanz | Unit, E2E | Instanz hält |
| Z2 | möglicher Entzug hinter einem Warteschritt, der Weg weicht vom gelaufenen ab | Weg zum Warteschritt mit diesem Grund; das Resultat der offenen Regel steht ohne `decisionId` und `processBasis`, mit den Urhebern des Wegs; nach dem Ereignis Entzug mit diesem Grund, genau einmal; der Feld- und Wegbeleg des festgehaltenen Resultats beim späteren `UPDATE_OBJECT` nennt `NOT_EVALUATED`, der Aufruf wählt neu | Unit | nur der unmittelbar nächste Befehl zählt; Grund fehlt beim zweiten Commit; eine Kennung wird erzeugt; Resultat gilt als fehlende Herkunft |
| Z3 | zwei mögliche Entzüge, je `END_ASSIGNMENT` und `DELETE_RELATION`, der erste ohne bestehendes Ziel; beide mit Ziel | der zweite; der aus `then`; der andere bleibt; der Rechtezähler steigt genau einmal | Unit | erster ohne Prüfung; `otherwise` zuerst; verworfene Vorbereitung wirkt |
| Z4 | kein möglicher Entzug mit bestehendem Ziel | `FAILED` mit `PROVENANCE_MISSING` | Unit | `REVOKED_IN_DOUBT` ohne Wirkung |
| Z5 | `roleId` des Entzugs liest die offene Position, heutiger Wert ist eine UUID | `FAILED` ohne Vorbereitung | Unit | Ziel wird aus dem heutigen Wert gebildet |
| Z6 | möglicher Befehl ist `UPDATE_OBJECT`, auch nach abgewiesener Vergabe ohne Betroffenheit | `FAILED`, keine Vorbereitung der Schreibung | Unit | jeder einschränkende Befehl wirkt |
| Z7 | `BRANCH`, der nicht von der offenen Position abhängt, führt vom Entzug weg | kein Entzug | Unit | jeder `BRANCH` nimmt beide Ziele |
| Z8 | Entzug hebt ein Verbot zu Gunsten eines Urhebers von O bzw. allein von N auf | `FAILED`, keine Wirkung, die Abweisung im Audit | Unit | Prüfung entfällt; nur Urheber von O zählen |
| Z9 | Auditereignis zu Z1 und Z2 | `candidate` ist O, kein Wert, keine Urheberliste; Hashes bestehender Ereignisse unverändert | Unit | Grund nach c) steht darin; Wert steht darin |
| Z13 | wie Z1, der einzige mögliche Entzug liegt hinter `EMIT_EVENT`; das Ziel besteht | `FAILED` mit `PROVENANCE_MISSING`; kein Entzug, kein Ereignis | Unit | die Suche läuft über `EMIT_EVENT` hinweg |
| Z14 | N betrifft niemand Hinzugekommenen, wirkt aber nicht: a) Vorbereitung mit `OWN_ADVANTAGE_REJECTED`; b) N-Zweig nach e) gesperrt; je mit und ohne möglichen Entzug | Entzug im Zweifel; ohne einen `FAILED` mit `PROVENANCE_MISSING` | Unit | Rückgriff auf O ohne Suche; gesperrter Zweig wirkt; `FAILED` trotz möglichem Entzug |
| Z15 | wie Z1, die fremde Änderung stammt allein von einem nicht betroffenen Dritten, N ist gesperrt oder abgewiesen | Rolle endet, `REVOKED_IN_DOUBT`, keine Folgeinstanz | Unit | Folgeinstanz bei jedem Entzug im Zweifel; hinzugekommene Person wird verlangt |
| Z16 | a) beide möglichen Wege ergeben an der Position denselben Wert (O16 c) aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)); b) mehrere zusammenlaufende `BRANCH` vor dem möglichen Entzug (O18 dort) | a) kein Entzug im Zweifel; b) der Entzug wird gefunden und wirkt genau einmal | Unit | a) Position gilt als offen; b) Suche je Weg |
| Z17 | ein Entzug, zu dem `then` über `EMIT_EVENT` und `otherwise` unmittelbar führt; Gegenprobe: beide Wege führen über `EMIT_EVENT` | `REVOKED_IN_DOUBT`; Gegenprobe: kein Entzug im Zweifel | Unit | der erste Besuch entscheidet |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) „Entzug im Zweifel“ Satz 1: bei irgendeinem Wert, auch über Warteschritte, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`, kein Feld liest eine offene Position | Z1, Z2, Z5, Z13, Z17; Teil `INVOKE_ACTIVITY`: Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) (V6) |
| (5): der erste zutreffende Punkt | Z14 |
| Satz 2: abhängiger `BRANCH` nimmt beide Ziele, jeder andere folgt O | Z1, Z7 |
| Satz 3 und 4: Reihenfolge und bestehendes Ziel; ohne Ziel der nächste Punkt | Z3, Z4 |
| Satz 5: Vorbereitung, Wegwechsel, Folgeinstanz; Grund im Audit | Z1, Z2, Z8, Z9 |
| Satz 5: Folgeinstanz nach f) | Z1, Z15 |
| Satz 6: Urheber von O und N | Z8 |
| dritter Ausgang: `UPDATE_OBJECT` wirkt nicht im Zweifel; Abweisung nach d) | Z6, Z8 |
| `SPEC-402` Nr. 7 d), e) und `SPEC-457` Nr. 6, neueste Träger aller Eingänge im selben Aufruf | Z8 |
| `SPEC-462` Nr. 3, fehlendes Ergebnis führt auch auf getrennten Wegen nach `otherwise`, gleiche Regel ergibt dieselbe Richtung | Z7, Z17 |
| `SPEC-401` Nr. 4 a) (5): beide Wege mit demselben Wert sind nicht offen; Suche je Schritt höchstens einmal, ohne einen Weg zu verlieren | Z16, Z17 |
| `SPEC-401` Nr. 4 h), drittens, letzter Satz | Z1 |
| (7), alle Sätze; `SPEC-401` Nr. 4 h), zwölftens; `SPEC-462` Nr. 3 und 4 | Ausnahme: [slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md), [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| `SPEC-124`: Resultat im Zweifel; `SPEC-441` Nr. 4 f): `NOT_EVALUATED` | Z2 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“ | Ausnahme: [slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md) |
| `SPEC-123`: Grund an jedem Commit, Vorrang, keine Werte, bestehende Hashes | Z2, Z9 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Möglicher Entzug hinter einem Warteschritt …“ (`make test`) | Z2, Z3, Z5, Z6 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Entzug im Zweifel hebt ein Verbot … auf“ (`make test`) | Z8 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht …“, Ausgang „möglicher Entzug von O“ (`make test`, `make e2e-embedded`) | Z1 |
| DoD Entzug / Audit | Z1 bis Z8, Z13 bis Z17 / Z1, Z2, Z9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) liegt in
`done/`; [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) ist erfüllt.
Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort:
die Pläne in `in-progress/`), namentlich [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) und
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md). Das
[Planreview](../../../reviews/2026-12-25-slice-648-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-641.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Z2 geht als eigener Slice zum Warteschritt, vor
  [slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md).
- `in-progress` → `open` (blockiert): Der Prozessnachweis (`make process-proof-check`) lässt den Weg von O nicht zu,
  ohne eine festgelegte Form zu ändern.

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

- Ein Entzug im Zweifel nimmt eine Rolle, die bei sofortiger Verarbeitung geblieben wäre. Das ist so entschieden; der
  Re-Evaluierungs-Trigger der
  [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) beobachtet es —
  **Ausgang:** weiter offen. Die
  [Beobachtung](../observations/BEO-ALL/entzug-im-zweifel-mit-manueller-wiedervergabe/observation.md)
  trägt das Risiko. Die Welle prüft den Auslöser, wenn nach dem Entzug eine Zuweisung von Hand wieder angelegt wird.
- `SPEC-123` ließ zwei Lesarten zu, welcher Grund an einem `EVALUATE_RULE` steht, wenn erst der spätere Entzug eine
  hinzugekommene Identität betrifft (Review von slice-651, F-4). Seit dem 2026-12-24 legt `SPEC-123` es fest:
  `UNDETERMINED_ATTRIBUTE` am `EVALUATE_RULE`, `ADDED_IDENTITY` am Befehl; gebaut ist es so. Dieser Slice baut
  `REVOKED_IN_DOUBT` in dieselbe Rangfolge — **Ausgang:** entfallen, der Satz ist klargestellt.

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** Z1 belegt den Entzug nach Löschung des Pfadziels. Beim Wechsel des Wegs besteht
die Zuweisung noch, und genau eine Folgeinstanz läuft an. Am nächsten Schritt endet die Zuweisung. Beide
Auswahlereignisse nennen `REVOKED_IN_DOUBT` und O. Z2 belegt den Wechsel über den Warteschritt und die
erneute Prüfung am Befehl. Z5 verhindert den Rückgriff auf die heutige Rollenkennung. Z8 belegt die
Abweisung des eigenen Vorteils auch bei einem Urheber, den allein O im neuesten Stand einer Position liest.
Die [Validierung](../../../reviews/2026-12-30-slice-648-validierung.md) bestätigt den Bedarf für die direkten
Eingaben aus §1. Die Folgeinstanz garantiert keine Wiedervergabe.

**Review und Nacharbeit.** Auf die [Übergabe](../../../reviews/2026-12-30-slice-648-uebergabe.md)
folgten das [Review](../../../reviews/2026-12-30-slice-648-review.md) und die folgenden Prüfungen.

| Nacharbeit | Bestätigter Ausgang |
|---|---|
| [Wege und Eingaben](../../../reviews/2026-12-30-slice-648-korrekturen.md) | [Erste Nachschau](../../../reviews/2026-12-30-slice-648-nachschau.md) schließt F-1 bis F-3, F-5 und F-6. |
| [Urheber und Speicher](../../../reviews/2026-12-30-slice-648-korrekturen-2.md) | [Zweite Nachschau](../../../reviews/2026-12-30-slice-648-nachschau-2.md) schließt F-4. |
| [Einmalige Auswahl](../../../reviews/2026-12-30-slice-648-korrekturen-3.md) | [Dritte Nachschau](../../../reviews/2026-12-30-slice-648-nachschau-3.md) schließt F-7 und F-8. |
| [Getrennte Wege und gleiche Ziele](../../../reviews/2026-12-30-slice-648-korrekturen-4.md) | [Vierte Nachschau](../../../reviews/2026-12-30-slice-648-nachschau-4.md) schließt F-9. |

Die [Verifikation](../../../reviews/2026-12-30-slice-648-verifikation.md) benennt V-1 und V-2.
Nach der [Korrektur](../../../reviews/2026-12-30-slice-648-z5.md) mit gültigen UUIDs und der angepassten
Dateitabelle bestätigt die [Nachverifikation](../../../reviews/2026-12-30-slice-648-nachverifikation.md)
beide Lieferpunkte und die Abnahmematrix. Die Anzahl der Bedingungen im Entscheidungsdiagramm hängt von
ihren Abhängigkeiten ab. Der einmalige Schrittbesuch belegt keine allgemeine lineare Speichergrenze.

**Lerneintrag für den Steering Loop.** Bei Verzweigungen über ein früheres Regelresultat prüft der
Vergleich mit der direkten Ausführung die sichtbaren Ergebnisse je Weg, die erreichbaren Befehle und
deren Reihenfolge. Dazu gehören getrennte Wege, Zusammenläufe und dasselbe Ziel für beide Antworten.
Z3 zeigt, warum auch die Reihenfolge zählt. Bei gleichem Sprungziel entscheidet die erste Antwort,
welcher Entzug bei einer späteren Abfrage derselben Regel zuerst wirkt.

**Register und Risiken.** Die [Welle](../wave-004-kern.md) prüft die drei Paarungen, die manuelle
Wiedervergabe aus §6 und T3 nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).
Die beiden E2E-Läufe dauerten ohne Wartezeit 1977 s. Das überschreitet die Schwelle von 1200 s.

- [Manuelle Wiedervergabe](../observations/BEO-ALL/entzug-im-zweifel-mit-manueller-wiedervergabe/evidence/slice-648.md)
- [Getrennte Wege](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-648.md)
- [Anforderungsbezug von Z1](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-648.md)
- [Länge der Kotlin-Zeilen](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-648.md)
- [Aussage des Klassenkommentars](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-648.md)
- [Rollenkennung in Z5](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-648.md)
- [Änderungsart im Plan](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-648.md)
- [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-648.md)

**Prüfstand.** Nach Einbindung von `main` auf `f83995433` bestand auf `06cf5d80f`
`make -k solid-check docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates`.
Der geprüfte Baum `ece6f0a1bf47d3f6d96c6a66278b7bf62ec45ccb` entspricht einschließlich der Stempel
`1526f438a`. Die 637 Vertragsfälle bestanden. Die [Matrix](../../../developer/spec-abdeckung.md)
enthält 4871 Fälle mit Kennung und 576 Festlegungen ohne Nachweis. Die Prüfung meldete keinen Befund.
`make stempel-check` bestätigte an der Closure erneut alle drei Integrations- und beide Generatorstempel.

### E2E-Läufe der Closure

Die Änderungen am Durchstich der Referenzanwendung lösen nach `SPEC-542` Anm. 10 Nr. 6 b) und 7 beide
Targets aus. Die [Laufbelege](../../../reviews/2026-12-30-slice-648-e2e.md) gelten für den sauberen Stand
`1526f438a4bc355700d51607b8f436bbc289b85f`. Danach ändert die Closure ausschließlich Markdown unter `docs/`.

| Target | Commit | Start MEZ | Exit | Bestanden | Wartezeit ab Anfrage | Laufzeit | RAM samt Diensten |
|---|---|---|---|---|---|---|---|
| `make e2e-embedded` | `1526f438a` | 12:47:28 | 0 | 453 von 453 | 0,237 s | 1779 s | 6 GiB |
| `make keycloak-e2e-embedded` | `1526f438a` | 13:17:10 | 0 | 15 von 15 | 0,179 s | 198 s | 6,5 GiB |

Auf `legion7i16` mit 20 logischen CPUs blieben nach 2 GiB Reserve 31.215.067.136 Byte gemeinsames
RAM-Budget. Die Limits betrugen je Scope 300 % CPU und 3 GiB, für PostgreSQL 200 % und 1 GiB,
je Archiv 100 % und 512 MiB und für Keycloak 200 % und 1,5 GiB. CPU-Zeit und Drosselung im Scope
betrugen bei Embedded 719,631 s und 6,529 s, bei Keycloak 167,810 s und 5,664 s. Die Läufe trennten
Gradle-Ablagen, Arbeitsbäume, Compose-Projekte und Berichte gemäß
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Während Embedded liefen zeitweise `make e2e-embedded` von slice-304 und slice-316 sowie für beide
`make -k test contract-test integration-test spec-abdeckung stempel-check gates`, bei slice-316 zusätzlich
`make port-signaturen-schreiben` im selben Aufruf. Während Keycloak liefen zeitweise
`make e2e-embedded` von slice-316 und `make test` in der Prüfkopie von slice-304.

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

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-30 im [Register](../observations/README.md)
`BEO-ALL/tragende-stelle-ohne-fall` geprüft. Die Gegenproben betreffen auch die Reihenfolge der Ziele,
den Abbruch der Suche und die Bedingung für die Folgeinstanz.

Alle berührten Sub-Areas GF.
